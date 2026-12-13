# krm-demo icons: the &#91;( )] logo for every place

Drawn by [th-tool](https://github.com/krm-demo/core-utils/tree/main/th-tool#readme) from one Thymeleaf template;
**generated: edit [`brand.json`](brand.json) or the templates and run `brand/make-icons.sh`, don't edit this file.**
The files are in [`site/brand/`](../site/brand/), published as a page:
[preview](https://krm-demo.github.io/krm-demo-org-site/brand/index.html) ·
[krm-demo.org](https://krm-demo.org/brand/index.html).

![All the icons, each with the name of its files](../site/brand/matrix.svg)

| Icon | rounded | circle | square | Where |
|---|---|---|---|---|
| `icon-github` | <img src="../site/brand/icon-github-rounded.svg" height="48" alt="icon-github-rounded"> | <img src="../site/brand/icon-github-circle.svg" height="48" alt="icon-github-circle"> | <img src="../site/brand/icon-github-square.svg" height="48" alt="icon-github-square"> | GitHub profile of krm-demo; the favicon of krm-demo.org |
| `icon-pypi` | <img src="../site/brand/icon-pypi-rounded.svg" height="48" alt="icon-pypi-rounded"> | <img src="../site/brand/icon-pypi-circle.svg" height="48" alt="icon-pypi-circle"> | <img src="../site/brand/icon-pypi-square.svg" height="48" alt="icon-pypi-square"> | Gravatar of the PyPI e-mail (PyPI shows it) |
| `icon-npm` | <img src="../site/brand/icon-npm-rounded.svg" height="48" alt="icon-npm-rounded"> | <img src="../site/brand/icon-npm-circle.svg" height="48" alt="icon-npm-circle"> | <img src="../site/brand/icon-npm-square.svg" height="48" alt="icon-npm-square"> | Gravatar of the npm e-mail (npm shows it) |
| `icon-bot` | <img src="../site/brand/icon-bot-rounded.svg" height="48" alt="icon-bot-rounded"> | <img src="../site/brand/icon-bot-circle.svg" height="48" alt="icon-bot-circle"> | <img src="../site/brand/icon-bot-square.svg" height="48" alt="icon-bot-square"> | GitHub App krm-demo-release-bot |
| `icon-prompt` | <img src="../site/brand/icon-prompt-rounded.svg" height="48" alt="icon-prompt-rounded"> | <img src="../site/brand/icon-prompt-circle.svg" height="48" alt="icon-prompt-circle"> | <img src="../site/brand/icon-prompt-square.svg" height="48" alt="icon-prompt-square"> | spare: the th-tool command |
| `icon-cu` | <img src="../site/brand/icon-cu-rounded.svg" height="48" alt="icon-cu-rounded"> | <img src="../site/brand/icon-cu-circle.svg" height="48" alt="icon-cu-circle"> | <img src="../site/brand/icon-cu-square.svg" height="48" alt="icon-cu-square"> | core-utils as a small icon |
| `icon-tips` | <img src="../site/brand/icon-tips-rounded.svg" height="48" alt="icon-tips-rounded"> | <img src="../site/brand/icon-tips-circle.svg" height="48" alt="icon-tips-circle"> | <img src="../site/brand/icon-tips-square.svg" height="48" alt="icon-tips-square"> | krm-demo-org-tips: README and social preview |
| `icon-bench` | <img src="../site/brand/icon-bench-rounded.svg" height="48" alt="icon-bench-rounded"> | <img src="../site/brand/icon-bench-circle.svg" height="48" alt="icon-bench-circle"> | <img src="../site/brand/icon-bench-square.svg" height="48" alt="icon-bench-square"> | ai-benchmarks: README and social preview |
| `icon-krm-demo` | <img src="../site/brand/icon-krm-demo-rounded.svg" height="48" alt="icon-krm-demo-rounded"> |  | <img src="../site/brand/icon-krm-demo-square.svg" height="48" alt="icon-krm-demo-square"> | social preview: krm-demo.org and the krm-demo repositories |
| `icon-th-tool` | <img src="../site/brand/icon-th-tool-rounded.svg" height="48" alt="icon-th-tool-rounded"> |  | <img src="../site/brand/icon-th-tool-square.svg" height="48" alt="icon-th-tool-square"> | social preview: th-tool-native and the channel repositories |
| `icon-core-utils` | <img src="../site/brand/icon-core-utils-rounded.svg" height="48" alt="icon-core-utils-rounded"> |  | <img src="../site/brand/icon-core-utils-square.svg" height="48" alt="icon-core-utils-square"> | social preview: core-utils |
| `icon-krm-demo-org-tips` | <img src="../site/brand/icon-krm-demo-org-tips-rounded.svg" height="48" alt="icon-krm-demo-org-tips-rounded"> |  | <img src="../site/brand/icon-krm-demo-org-tips-square.svg" height="48" alt="icon-krm-demo-org-tips-square"> | social preview: krm-demo-org-tips |
| `icon-ai-benchmarks` | <img src="../site/brand/icon-ai-benchmarks-rounded.svg" height="48" alt="icon-ai-benchmarks-rounded"> |  | <img src="../site/brand/icon-ai-benchmarks-square.svg" height="48" alt="icon-ai-benchmarks-square"> | social preview: ai-benchmarks |

## Files of each icon

- `icon-NAME-SHAPE.svg`: the drawing (512 × 512; the wide ones 1024 × 512)
- `icon-NAME-SHAPE-SIZE.png`: 32, 64, 256, 512, 1024 px (the wide ones 640×320 and 1280×640)
- `icon-NAME-SHAPE.ico`: 16, 32 and 48 px in one file (not for the wide ones)
- `icons.svg`: all of them as `<symbol id="icon-NAME-SHAPE">`; `matrix.svg`, `matrix.png`: all on one page
- `index.html`: the page with every file

## How it is made

| File | What it is |
|---|---|
| [`brand.json`](brand.json) | colors, shapes, sizes, and every place: a sign (`dash`, `tilde`, `plus`, `star`, `prompt`) or a word |
| [`icon.svg.th`](icon.svg.th) | the logo as a Thymeleaf fragment; a natural template: opened as it is, it shows the plain `&#91;( - )]` |
| [`one.svg.th`](one.svg.th), [`icons.svg.th`](icons.svg.th), [`matrix.svg.th`](matrix.svg.th), [`index.html.th`](index.html.th), [`README.md.th`](README.md.th) | one icon, the sprite, the matrix, the page, this file |
| [`make-icons.sh`](make-icons.sh) | runs th-tool for all of them (`BG=none` for a transparent background, for one run) |

The colors are those of the site's light skin ([`scripts/Favicons.java`](../scripts/Favicons.java)): `icon-github`
and the favicon of krm-demo.org are the same picture.
