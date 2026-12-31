# krm-demo-org-site: how to build it

[← README](../README.md)

The site is built into `dist/` by [`build.sh`](build.sh), the same script both workflows run: the preview
(`pages.yml`, GitHub Pages) and the release (`release-aws-s3.yml`, krm-demo.org). A local build is the preview
without publishing it.

## What you need

- **Node.js** with `katex` and `highlight.js`, which draw the formulas and highlight the code at build time
  ([`node-render.js`](node-render.js)); `katex` also supplies its stylesheet and fonts.
- **A JDK 25 and th-tool**, which render the home page (`site/index.html`, a template, with
  [`Home.java`](Home.java)), the article pages (`site/article.html`, with [`Article.java`](Article.java)) and
  the sitemap. [`th-tool.sh`](th-tool.sh) takes th-tool from `$TH_TOOL_HOME` (an installed
  distribution, with `lib/*.jar`), or builds it with Gradle from a clone of
  [krm-demo/core-utils](https://github.com/krm-demo/core-utils) next to this one (`../core-utils`, or wherever
  `$CORE_UTILS_DIR` points).
- **git with the full history and tags.** The footer shows the latest `v*` tag, and the pages show when each article
  was first published. A clone with `--depth 1` builds, but its dates and version are wrong.

## Once

```bash
git clone https://github.com/krm-demo/core-utils.git                # th-tool, next to the site
git clone https://github.com/krm-demo/krm-demo-org-site.git && cd krm-demo-org-site
scripts/install-build-deps.sh                                       # katex, highlight.js into node_modules
```

## Every time

```bash
scripts/build.sh local                                  # dist/: every page, about 15 seconds
jwebserver -d "$PWD/dist" -p 8000                       # open http://localhost:8000 (comes with the JDK)
```

`build.sh` takes a target: `local`, `gh-pages` (the preview) or `aws-s3` (the release). The target changes the
build information in the footer (`dist/build-site.json`), and for `gh-pages` it also copies `error.html` to
`404.html`. The last step, [`fingerprint.js`](fingerprint.js), gives pictures, scripts and styles names made from their
content and takes over the ones that the live site still needs; `LIVE_URL=http://localhost:8000/ scripts/build.sh local`
tries that with a site of your own. The rules for new pages: "Fresh pages" in the [README](../README.md#fresh-pages).

If KaTeX can't parse a formula, the build stops and KaTeX's message shows the formula. Without `katex` (no
`node_modules`), the formulas are left to the browser, so a broken formula only shows on the page.

## Run by hand, results committed

These are not part of the build. Run them after changing what they draw, then commit the results:

```bash
java -cp "$TH_TOOL_HOME/lib/*" scripts/Figures.java   # docs/figures/*.svg; "home-glyphs" prints the drawings of docs/icons/chebyshev.svg and fft.svg
java -cp "$TH_TOOL_HOME/lib/*" scripts/Favicons.java  # site/icons/, site/favicon.ico
python3 scripts/article_graph.py                       # ARTICLES.md, the graph of links between the articles
```

## Preview and release

Push to `main` for the preview at https://krm-demo.github.io/krm-demo-org-site/. Push a new `v*` tag, or write
the version into `RELEASE`, for krm-demo.org. See "Everyday workflow" in the [README](../README.md#everyday-workflow).
Every pull request runs the same build in the workflow `check` and compares the text of the home page with the
preview.
