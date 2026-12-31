#!/usr/bin/env python3
"""Writes ARTICLES.md: which article links to which, as Mermaid graphs (GitHub draws them) and as a table.

    python3 scripts/article_graph.py      # after a change of links between articles, a new article or a new title

Plain Python with no packages. It reads
- docs/<id>.json, the profiles: titles, categories, and "related", the list "Read next" under an article;
- docs/<id>.<lang>.md, the texts: Markdown and HTML links to another article, in any language version.
A link to an article that does not exist stops the script, and so does a "#s…" section that its page does not have.
"""

import json
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
DOCS = ROOT / "docs"
SOURCES = "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/"
LANGS = ("en", "ru")
LINK = re.compile(r'(?:\]\(|href=")(?:https://krm-demo\.org/)?([a-z0-9-]+)((?:\.(?:en|ru))?)\.(?:md|html)(?:#([^)"\s]*))?[)"\s]')
# One colour per category, a middle tone that reads on the light and on the dark page of GitHub.
COLOURS = {"math": "#3b82f6", "it": "#d97706", "projects": "#16a34a", "humor": "#db2777", "stories": "#7c3aed", "trips": "#0d9488"}


def load():
    """The articles (not the projects), in the order of the categories, then from the oldest to the newest."""
    categories = json.loads((DOCS / "categories.json").read_text("utf-8"))["categories"]
    order = [c["id"] for c in categories]
    profiles = [json.loads(f.read_text("utf-8")) for f in sorted(DOCS.glob("*.json")) if f.name != "categories.json"]
    articles = [p for p in profiles if p["kind"] == "article"]
    articles.sort(key=lambda p: (order.index(p["category"]), p["createdAt"]))
    return {c["id"]: c["title"]["en"] for c in categories}, {p["id"]: p for p in articles}


def files(article):
    """The versions of an article: [(language, file name)]; an article in one language may have no language in its name."""
    found = [(lang, f"{article}.{lang}.md") for lang in LANGS if (DOCS / f"{article}.{lang}.md").exists()]
    return found or [("en", f"{article}.md")]


def sections(name):
    """The ids that numbered headings get on the site: "## 3. …" is s3, "### 1.4 …" is s1-4."""
    text = (DOCS / name).read_text("utf-8")
    numbers = re.findall(r"^#{2,6}\s+(\d+(?:\.\d+)*)", text, re.M)
    return {"s" + n.replace(".", "-") for n in numbers} | set(re.findall(r'\bid="([^"]+)"', text)) \
        | set(re.findall(r"\{[^}\n]*#([\w-]+)[^}\n]*\}", text))


def text_links(articles):
    """{(from, to)} for the links in the texts."""
    links, errors = set(), []
    for article in articles:
        for _, name in files(article):
            for target, lang, anchor in LINK.findall((DOCS / name).read_text("utf-8")):
                if target == article or target not in articles:
                    if target not in articles and not (ROOT / "site" / f"{target}.html").exists() and target != "tips":
                        errors.append(f"docs/{name}: no article {target}{lang}")
                    continue
                page = f"{target}{lang}.md"
                if not (DOCS / page).exists():
                    errors.append(f"docs/{name}: no file docs/{page}")
                elif re.fullmatch(r"s\d+(-\d+)*", anchor) and anchor not in sections(page):
                    errors.append(f"docs/{name}: no section #{anchor} in docs/{page}")
                links.add((article, target))
    if errors:
        sys.exit("\n".join(errors))
    return links


def title(profile):
    return profile["title"]["en"]["medium"]


def graph(articles, links, categories):
    """One Mermaid flowchart: a frame for each category, an arrow for each link, a double arrow for a pair of them."""
    ids = {a: a.replace("-", "_") for a in articles}
    out = ["```mermaid", "flowchart LR"]
    for category, name in categories.items():
        members = [a for a in articles if articles[a]["category"] == category]
        if members:
            out.append(f'  subgraph {category}["{name}"]')
            out += [f'    {ids[a]}["{title(articles[a])}"]' for a in members]
            out.append("  end")
    order = list(articles)
    for a, b in sorted(links, key=lambda e: (order.index(e[0]), order.index(e[1]))):
        if (b, a) not in links:
            out.append(f"  {ids[a]} --> {ids[b]}")
        elif order.index(a) < order.index(b):
            out.append(f"  {ids[a]} <--> {ids[b]}")
    for category in categories:
        members = [ids[a] for a in articles if articles[a]["category"] == category]
        if members:
            out.append(f"  classDef {category}Node stroke:{COLOURS[category]},stroke-width:2px")
            out.append(f"  class {','.join(members)} {category}Node")
    out += [f'  click {ids[a]} href "{SOURCES}{files(a)[0][1]}" _blank' for a in articles]
    return "\n".join(out + ["```"])


def table(articles, links, related):
    def names(ids):
        return ", ".join(title(articles[a]) for a in articles if a in ids) or "–"

    rows = ["| Article | Read | Its text links to | Linked from the text of | Read next |", "|---|---|---|---|---|"]
    for a, profile in articles.items():
        versions = " · ".join(f"[{lang}](docs/{name})" for lang, name in files(a))
        rows.append(f"| {title(profile)} | {versions} | {names({t for f, t in links if f == a})} "
                    f"| {names({f for f, t in links if t == a})} | {names({t for f, t in related if f == a})} |")
    return "\n".join(rows)


def main():
    categories, articles = load()
    links = text_links(articles)
    related = {(a, b) for a, p in articles.items() for b in p.get("related") or []}
    (ROOT / "ARTICLES.md").write_text(f"""# How the articles link to each other

[← README](README.md)

<!-- Written by scripts/article_graph.py: change the script, not this file. -->

The {len(articles)} articles of https://krm-demo.org, from their sources in [`docs/`](docs). A frame is a category of the home page,
an arrow goes from the article that has the link to the article it opens, and a double arrow means that both link to
each other. A click on an article opens its source.

This page is written by [`scripts/article_graph.py`](scripts/article_graph.py). After a change of links, titles or
articles, run it and commit the result: `python3 scripts/article_graph.py`.

## Links in the text

{graph(articles, links, categories)}

## "Read next" under the articles

The two to four articles that the profile `docs/<id>.json` names in `related`.

{graph(articles, related, categories)}

## The same as a table

{table(articles, links, related)}
""", "utf-8")
    print(f"ARTICLES.md: {len(articles)} articles, {len(links)} links in the text, {len(related)} in 'Read next'")


if __name__ == "__main__":
    main()
