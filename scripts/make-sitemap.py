#!/usr/bin/env python3
"""Writes the sitemap of krm-demo.org: the home page and every page built from docs/*.md.

    usage: scripts/make-sitemap.py <docs dir> <output file>

<lastmod> is the updatedAt of the profile docs/<name>.json (the home page takes the latest of them).
Translations of a page are listed with <xhtml:link rel="alternate" hreflang>, as in the pages themselves.
"""
import glob
import json
import os
import re
import sys
from datetime import datetime, timezone
from xml.sax.saxutils import escape

SITE_URL = "https://krm-demo.org/"


def split_name(path):
    base = os.path.basename(path)[:-len(".md")]
    m = re.match(r"^(.*)\.([a-z]{2})$", base)
    return (m.group(1), m.group(2)) if m else (base, None)


def utc_date(stamp):
    return datetime.fromisoformat(stamp).astimezone(timezone.utc).strftime("%Y-%m-%d")


def main(docs, out):
    pages = {}  # name -> {lang or None: url}
    for md in sorted(glob.glob(os.path.join(docs, "*.md"))):
        name, lang = split_name(md)
        page = f"{name}.{lang}.html" if lang else f"{name}.html"
        pages.setdefault(name, {})[lang] = SITE_URL + page

    updated = {}
    for name in pages:
        profile = os.path.join(docs, name + ".json")
        if os.path.exists(profile):
            with open(profile, encoding="utf-8") as f:
                stamp = json.load(f).get("updatedAt")
            if stamp:
                updated[name] = utc_date(stamp)

    entries = []

    def entry(url, lastmod, alternates=None):
        lines = [f"  <url>", f"    <loc>{escape(url)}</loc>"]
        if lastmod:
            lines.append(f"    <lastmod>{lastmod}</lastmod>")
        for code, href in (alternates or {}).items():
            lines.append(f'    <xhtml:link rel="alternate" hreflang="{code}" href="{escape(href)}"/>')
        lines.append("  </url>")
        entries.append("\n".join(lines))

    entry(SITE_URL, max(updated.values(), default=None))
    for name, versions in sorted(pages.items()):
        alternates = {}
        if len(versions) > 1:
            alternates = {code: url for code, url in sorted(versions.items())}
            alternates["x-default"] = versions.get("en") or next(iter(alternates.values()))
        for url in versions.values():
            entry(url, updated.get(name), alternates)

    with open(out, "w", encoding="utf-8") as f:
        f.write('<?xml version="1.0" encoding="UTF-8"?>\n'
                '<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9"\n'
                '        xmlns:xhtml="http://www.w3.org/1999/xhtml">\n')
        f.write("\n".join(entries) + "\n</urlset>\n")
    print(f"wrote {out}: {len(entries)} pages")


if __name__ == "__main__":
    if len(sys.argv) != 3:
        sys.exit(__doc__)
    main(sys.argv[1], sys.argv[2])
