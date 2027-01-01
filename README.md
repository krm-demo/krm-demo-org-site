# krm-demo-org-site

Sources of https://krm-demo.org.

How the articles link to each other: [the graph of the articles](ARTICLES.md).

> **⚠️ This repository is wired to publish automatically. Read this before pushing.**
>
> | You do | What happens | Where |
> |---|---|---|
> | push to `main` | **preview** is rebuilt (~1 min) | https://krm-demo.github.io/krm-demo-org-site/ |
> | push a tag `v*` (e.g. `v1.2.0`) | **AWS S3** (krm-demo.org) is updated (~2 min) | https://krm-demo.org |
>
> Nothing reaches krm-demo.org without a `v*` tag.

## Layout

- `site/` — the hand-written pages and assets: `index.html`, `error.html`, `site.css` (layout and the skins), `site.js` (skin switcher),
  `new-version.js` (an open page notices a new version), `build-site-info.js` (footer), `home.js` (category chips and search on the home page). No CSS framework is used.
- Home page sections: **Projects** (folded behind the button in the right corner of the first row, only an icon on phones: direct links to the projects with a site of their own, written by hand in `site/index.html`), **Current Exhibition** (a few entries, with a switch: Recommended, what a new reader sees, by the `rank` in the profiles, or Recently updated), **The Collection** (everything, newest first, with a search box),
  **Guestbook** (placeholder). The Exhibition and the Collection are generated from the profiles below: `site/index.html` is a [th-tool](https://github.com/krm-demo/core-utils) template, and `scripts/Home.java` gives it the lists (`cu.home`).
- `docs/*.md` — the articles. Each one also needs a profile `docs/<name>.json` (see "Article profiles"). The build turns each one into a page; the pages are not committed.
  - Translations are named `<name>.<lang>.md` (`chebyshev.en.md`, `chebyshev.ru.md`); each page links to the others.
  - A heading that starts with a number gets the same id in every language (`## 3. …` → `s3`, `### 1.4 …` → `s1-4`).
    Link to it as `[§1.4](chebyshev.en.md#s1-4)`: on the site that opens the section, on GitHub the file.
  - Math in `$...$` / `$$...$$` is rendered with KaTeX during the build; a formula that does not parse fails the build.
  - Proofs and long listings go in `<details markdown="1"><summary>Proof</summary> … </details>`; code blocks are highlighted.
  - `docs/figures/*.svg` are drawn by `scripts/Figures.java`, run by hand, results committed: `java -cp "$TH_TOOL_HOME/lib/*" scripts/Figures.java [name ...]` (Java and core-utils). Formulas in figures are SVG paths drawn by core-utils (`LaTeX`), bells are core-utils surfaces (`CuSurface`); the seeded noise and random points come from a port of NumPy's `default_rng`, so they match the articles' Python listings.
  - `docs/figures/golden-*.svg` (the article golden-frogs) are drawn by `scripts/golden_figures.py`, plain Python with no
    packages (`python3 scripts/golden_figures.py`), with the same conventions: no words, colours from the skin. The 3D bars
    there use a third colour, `--fig-c`, which the skins do not define yet: its fallback is a green.
    `golden-circles.svg` and `golden-arcs.svg` colour every arc by its role, the same colours as the stacks.
    `golden-chords-three.svg` is animated inside the SVG itself (SMIL `<animate>`, an endless loop): no script, no video.
  - `docs/figures/ropes-*.svg` (the article ropes) are drawn by `scripts/rope_figures.py`, plain Python with no packages
    (`python3 scripts/rope_figures.py`), with the same conventions; `ropes-golden.svg` is animated the same way, and
    stands still for readers who ask for less motion.
  - `docs/figures/chain-*.svg` (the article hanging-chain): the figures with forces are drawn by `scripts/chain_figures.py`,
    plain Python with no packages, with the same conventions; the scenes `chain-gorge`, `chain-suspension` and
    `chain-stayed` by `scripts/Figures.java hanging-chain` (`CuChain` of core-utils). Its photos of bridges are reduced
    copies from Wikimedia Commons in `site/projects/hanging-chain/photos/`; the caption of each one names the author,
    the licence and the source, and stays with it.
  - `docs/figures/fields-*.svg` (the article golden-fields, the sequel) are drawn by `scripts/fields_figures.py`, plain
    Python with no packages that reuses the helpers of `golden_figures.py` (`python3 scripts/fields_figures.py`); the
    figures `golden-stacks-bisection`, `golden-stacks-random`, `golden-row-bisection` and `golden-row-random` it shows
    come from `golden_figures.py`.
  - `site/projects/golden-fields/shape-*.png` and `shapes-turn-<light|dark>.mp4`, the rough surfaces of that article
    (§8), are drawn by `scripts/fields_render.py`, a small renderer in NumPy (colours of a map, a parallel light with
    shadows); the commands, `pictures` and `turn` followed by `ffmpeg`, are at its top. Its command `sizes` draws
    the sphere at five sizes (`sphere-<px>.png`) for `site/projects/golden-fields/sizes.html`, the page of §8.2 that the
    article embeds as an iframe on screens 1100 px and wider (`.wide-only` / `.narrow-only` in `site.css`).
  - `site/projects/golden-frogs/stacks-*.mp4`, the animations of that article, are drawn by `scripts/golden_animations.py`
    (Python with `cairocffi`, then `ffmpeg`; the commands are at its top), one video per family of skins (`light`, `dark`).
  - The cross-section of those stacks is drawn by three "devices" in `site/projects/golden-frogs/section-devices.js`:
    the interactive page `site/projects/golden-frogs/section.html` (tabs in a narrow window, all three side by side from
    1500px) and the videos `section-<portal|drafting|carriage>-<light|dark>.mp4`, filmed from the same script by
    `node scripts/golden_section_videos.js` (Playwright and `ffmpeg`). In the article they are three neighbouring
    animation toggles whose videos carry the class `anim-set`: `site.js` turns them into tabs, or into one row across a
    wide window that opens and plays together.
  - The full list of what an article may contain is at the top of `scripts/Article.java`.
- [`ARTICLES.md`](ARTICLES.md) — the graph of the articles: which one links to which, in the text and in "Read next". Not a page of the site;
  written by `scripts/article_graph.py` (plain Python), run by hand after a change of links, titles or articles, result committed.
- `scripts/build.sh <target>` — the build used by both workflows: copies `site/` to `dist/`, generates the article pages,
  copies KaTeX's stylesheet and fonts to `dist/vendor/katex/`, writes `dist/build-site.json`, and gives pictures, scripts and
  styles names with a fingerprint (see ["Fresh pages"](#fresh-pages)).
- Search engines: `site/robots.txt` points to `sitemap.xml`, which the th-tool template `site/sitemap.xml` becomes during the build
  (the home page, every page from `docs/*.md` and the interactive pages named in `scripts/Home.java`, `<lastmod>` from the last change of the article's files in git; not in the preview, whose
  robots.txt is not at the root of its host). Every article page has a canonical link and `hreflang` links to its
  translations, all absolute on `https://krm-demo.org/`, so the preview counts as a copy of the live site.
  A release also tells Bing, Yandex and the other engines of [IndexNow](https://www.indexnow.org/) which pages changed
  (`scripts/indexnow.sh`; the key is the public file `site/<32 hex digits>.txt`). Google does not take part: it reads the sitemap.
  Only "krm-demo" and "krm-demo.org" are public names: no personal name on any page or in any metadata. The one exception is
  the resume, `docs/resume.<lang>.md` (see ["The resume"](#the-resume)): it carries the author's name, the links to it don't.
- `scripts/th-tool.sh` — runs th-tool with `scripts/Home.java`; th-tool comes from `$TH_TOOL_HOME`, or is built from a clone
  of krm-demo/core-utils in `../core-utils` (Java 25). The workflows build it with `.github/actions/th-tool`.
- `scripts/Home.java` — the home page's lists: the profiles, sorted by their last change, with the dates from git
  (first and last change of the article's files, first `v*` tag containing it) already formatted in English and Russian;
  also the entries of `sitemap.xml`.
- `site/kit/v1/` — the header kit: the header of krm-demo.org (the wordmark `[(krm-demo)]` on the band of the skin) for
  every page of krm-demo's projects, published at https://krm-demo.org/kit/v1/ (`head.css`, the optional `head.js`, a
  demo page and a [README](site/kit/v1/README.md) with the markup to copy). The site's own pages use it too, so the
  headers stay identical; `site.css` adds only the section and the switchers. `fonts/` holds JetBrains Mono (SIL Open
  Font License, `JetBrainsMono-OFL.txt`), extra bold and medium italic, cut down to basic Latin (~11 KB each), for the
  wordmark. The workflow `check` tests that `head.css` is self-contained and that the header shows without JavaScript
  (`scripts/CheckKit.java`). A change that would break the markup of other pages goes into `kit/v2/`.
- `site/icons/`, `site/favicon.ico`, `site/manifest.json` — the site icon `[(-)]` in every skin and size (the size is in each file name).
  Drawn by `scripts/Favicons.java` (Java and core-utils: `java -cp "$TH_TOOL_HOME/lib/*" scripts/Favicons.java`; run by hand, results committed).
  `site.js` swaps the tab icon, the touch icon and `theme-color` (the phone's address bar) when the skin changes.
- Cookies (all for a year, no tracking): `skin` and `lang` (en / ru; without it, the browser's language), both for the
  whole domain `krm-demo.org`, so the last choice on any of its sites opens everywhere, and `cats-off`
  (the category chips switched off, so a new category shows up switched on) and `top-list` (`recommended` / `recent`, the switch at
  the top of the home page; without it, Recommended), both for the home page of this host only.
- Language: the EN / RU switch in the header. The home page (`<html data-i18n>`) switches in place: Russian texts sit
  in `data-ru-text` / `data-ru-placeholder` / `data-ru-label` attributes (written by hand in `index.html`, generated from
  the profiles by `scripts/Home.java`); articles only in English stay English. On an article the switch opens the
  translation, or is greyed out when there is none. The footer (`build-site-info.js`) speaks both languages.
- `scripts/install-build-deps.sh` — installs what the build needs (Node: `katex`, `highlight.js`). Run it once before a local build.
- `site/visits.html` + `site/visits-page.js` — the visits page: cards, a chart by day, a table by article (click one to see only its readers), a map, countries, cities, devices, systems, browsers, languages and site versions, different visitors, robots by name (from the access logs), and the file behind it with a downloadable JSON snapshot.
- `site/reading.html` + `site/reading-page.js` — "Where readers linger": how long each section of a page was on the screen, next to the time its text needs. The sections and those times are `reading-pages.json`, made from the built pages by `scripts/reading-pages.js`.
- `site/site-visits.js` — the footer's second line, "Site visits: N today · N last 7 days · N last 30 days · N all time".
- The numbers of these three are **ready files** of the shared visits service ([ai-sites-visits](https://github.com/krm-demo/ai-sites-visits)), counted once an hour: no reader makes the service count anything, and when it does not answer only the numbers are missing. Its scripts `visits.js` (page views) and `reading.js` (reading times) are loaded with `async`, so no page waits for them. The preview is a site of its own there: trying a page out does not raise the numbers of krm-demo.org. Its pages show the visits of krm-demo.org, and only `reading.html` shows reading times of its own.
- The footer's last line, "Pages built with core-utils" (`.site-built` in `article.html`, `index.html`, `visits.html`, `reading.html`), links the library whose th-tool builds the pages.
- `site/build-site-info.js` also shares its date wording as `window.krmTime` (`relative`, `natural`); `home.js` uses it for the
  "3 hours ago" under the category and date of each entry in Current Exhibition.
- `site/visit-badge.js` — the "Opened this week: N" line on article pages. It reads `stats.json`, which is **not** built here:
  an hourly function in AWS writes it into the site bucket from the CloudFront access logs.
- `infra/visit-counter.yaml` — the CloudFormation template for that counter (log bucket, log delivery, function, schedule).
  Deployed as stack `krm-demo-org-visit-counter` in `us-east-1`. To update it after editing the template:
  `aws cloudformation deploy --region us-east-1 --stack-name krm-demo-org-visit-counter --template-file infra/visit-counter.yaml --capabilities CAPABILITY_IAM`
- `site/projects/<name>/` — scripts, styles and pictures of an interactive project page `site/<name>.<lang>.html` (hand-written, listed through
  its profile `docs/<name>.json` like an article). None at the moment; `site/projects/torricelli/demo.html` is not a project
  of its own but the interactive drawing of the article `docs/torricelli.<lang>.md` (language from `#ru` / `#en`), linked from its text.
  With a point in the address, `#ru-G` (`G`, `I`, `H`, `O` or `T`), it opens with the lines of that point drawn, on the triangle of the article `ropes`.
  With a triangle in the address, `demo.html?sides=3,4,5&point=I` or `?angles=50,60,70`, it draws that one.
  `steiner3d.html` beside it is linked from §10 and §11: a cube and the Earth with the shortest networks inside, to turn by hand. Its globe
  shows what `-earth.svg` shows (the axis, the zero meridian, the shadows, the shafts): change the two together. The article
  itself shows `docs/figures/torricelli-cube.svg`, `-cubes.svg` and `-earth.svg`, drawn by `CubeNetwork.java` and
  `GlobeTunnels.java` of core-utils (`examples/jbang`). `torricelli-earth-smooth.svg` is the same globe
  with `--frames=360`: windows of 1200px and wider load it instead (`SMOOTH_SCREEN` in `scripts/Article.java`), phones don't. The networks and the coastline are in `steiner-data.js`, computed by
  `scripts/steiner_networks.js` (plain Node, run by hand; the commands are at its top).
  With cities in its address, `steiner3d.html?cities=Kharkiv,Mallorca,New+York&date=2026-12-30&lang=en`, the page shows
  the globe alone with these cities and lets the reader change them. With a date the Earth is seen from its orbit, from ahead,
  the Sun on the right and the axis leaning as on that day; without one the axis is upright (`my-cities.js`; the places are
  in `cities.txt`, made by `scripts/cities.js`). With `&labels=ja` the names on the globe are Japanese, one of twelve
  languages; those that the page does not speak have a file each, `cities-ja.txt`, read only when it is chosen. Such a link is easy for an AI chat to write, so its rule stands in plain
  words on the page itself (`#about`) and in `site/llms.txt`: change them together. The short form is
  `krm-demo.org/?cities=…`, `/?sides=…`, `/?bridge=…` or `/?hang=…`: a script in `site/index.html` and `site/error.html` leads from there to the page. What the pages share for that (prompts
  with a copy button, saving a file) is in `site/projects/share.js` and `share.css`.
- The code under the interactive pages ("The same picture from code": tabs with bash, JBang, Python and Node.js) is made by
  `site/projects/code-tabs.js` (+ `.css`) from what the reader sees: a page calls `showCode(lang, items)` after every change, and
  `site/projects/code-pictures.js` says each picture as one expression of th-tool. In a frame of an article there is none,
  nor under the triangle (`torricelli/demo.html`): th-tool doesn't draw it.
  `scripts/check-code-tabs.js` runs the code of every tab with the published packages (job `code` of the workflow "Check").
- `site/projects/hanging-chain/demo.html` is the interactive picture of the article `docs/hanging-chain.<lang>.md`: a chain
  between two posts that can be dragged, and two kinds of bridges. The address may name the language and the scene
  (`#ru`, `#en-stays`). With sizes in the address, `?bridge=suspension&span=1280&towers=152` or `?hang=rope&span=10&sag=1`,
  it draws that bridge or rope; the rule stands in `#about` of the page and in `site/llms.txt`. In the article it is an iframe (`iframe.demo-chain` in `site.css`) that sets its own height and
  follows the skin of the page.
- `notebooks/` — the Math articles as Jupyter notebooks: Python computes, th-tool draws every figure and formula; GitHub
  shows the saved outputs, Colab runs them. An article page links its notebook ("Jupyter", "Colab") when
  `notebooks/<name>.<lang>.ipynb` exists. Rules and the list: [notebooks/README.md](notebooks/README.md); the workflow
  `notebooks.yml` runs each one and compares its outputs (`scripts/notebooks.py`).
- `drafts/` — material being prepared; not part of the site.
- `.github/workflows/pages.yml` — preview: every push to `main` → GitHub Pages.
- `.github/workflows/release-aws-s3.yml` — release: every `v*` tag → AWS S3 bucket `krm-demo.org`, then clears the CloudFront cache.
- `.github/workflows/check.yml` — every pull request: the preview build without publishing; the pages are kept as an artifact for one day, only when it fails.
- `.github/workflows/clean-artifacts.yml` — a closed pull request: deletes the artifacts of its branch.
- `.github/workflows/check-site.yml` — manual check of HTTPS, redirects and pages through CloudFront (Actions → Run workflow).

## Projects and their sites: the words we use

- A **project** is a GitHub repository of krm-demo other than this one (`krm-demo-org-site`).
- The **site of a project** is whatever the GitHub workflow of that repository generates and publishes, to GitHub Pages
  or to AWS S3: `https://krm-demo.github.io/ai-benchmarks/`, `https://private.krm-demo.org/ai-plans-instr/`. The page of
  the repository on github.com is its sources, not its site.
- This repository has two sites of its own: krm-demo.org is the **final site**, and
  https://krm-demo.github.io/krm-demo-org-site/ is the **preview site**. The word "project" is implied for them and not used.

Where the links go:

| Link | Goes to |
|---|---|
| an entry of **Projects** on the home page | the root page of the site of the project |
| the door of an article about one part of a project (`private.url`) | the page of that part, not the root page |
| a line with the GitHub mark (`private.origin`) | the repository on github.com |

When a link or a text contradicts these rules, correct it, or change the rules here first.

## Build info in the footer

Every build writes `build-site.json` (build number, tag/branch, commit, workflow run, time, target).
The build also writes it into every page (`data-build` of `new-version.js`), and `site/build-site-info.js` fills `<span id="build-info"></span>` in the footer with it, e.g.
The version is written by `scripts/build.sh`: for a release, the tag plus the run number of the release workflow; for the preview, the latest `v*` tag marked `-preview.` plus the run number of the preview workflow. The two workflows count their runs separately.

- krm-demo.org (`aws-s3`): `<GitHub mark> v0.3.0.3 · published 2026-Nov-18 (Wed) 01:20 EST, 3 minutes ago` (release run #3 of tag v0.3.0).
- Preview (`gh-pages`): `<GitHub mark> v0.3.0-preview.47 · gh-pages · published …` (preview run #47, latest tag v0.3.0).
- Links: the GitHub mark → the sources (the tag, or `main`); the version → the workflow run that built it.
- The commit hash is not shown; it stays in `build-site.json` with everything else.

Hover the time for the exact UTC time.

- The time is in the visitor's time zone, in the "natural" format of `krm-demo/core-utils` (`yyyy-MM-dd (EEE) HH:mm`).
- "How long ago" follows the calendar: `42 seconds ago`, `12 minutes ago`, `3 hours ago`, `yesterday`, `day before yesterday`,
  `this Thursday`, `last Wednesday`, `two weeks ago`, `last month`, `4 months ago`, `last year`, `3 years ago`.
- The line never wraps. It has six variants, from the full line down to `v0.2.0 · yesterday`. The longest one that fits the width is shown, and the choice is re-checked when the width changes.

When a newer build is out, the footer adds "new version published — reload" (shortened to `↻` on narrow screens).
Served locally without a build, it shows "Local preview (no build info)".

To get it on another page: add the span, `<script src="new-version.js"></script>` and after it `<script src="build-site-info.js"></script>`
(relative paths — so not on the error page, which is served from arbitrary URLs).

## Fresh pages

No reader should be left with an old page or an old picture after a release. Two parts do that; the article
[page-refresh](docs/page-refresh.md) tells how it looks to the reader.

**An open page notices a new version** (`site/new-version.js`). It compares its own build with `build-site.json`, every 60–70 s,
in a background tab every 5–6 minutes, and asks for the headers of its own address to see whether the new page can be had
already (GitHub Pages gives the old one for up to 10 minutes after a deploy). On the screen it shows a notice with a reload link. In the background it reloads itself
and puts the reader back: place in the text, open sections, state of the drawings. A new page of `site/projects/` needs:

- at its end `<script src="../../new-version.js"></script>`;
- if the reader can change something on it, `window.krmState = { save, restore }`, with `ready` (a promise) if it starts slowly:
  `save()` returns everything as plain data, or `null` when it can't be kept (a half-typed text), and then the page only shows the
  notice. Without `krmState` a page with changed fields only shows the notice, and other changes would be lost: so say what to keep.

The pages of other krm-demo projects, also those behind a sign-in, use the same script: the build puts a copy into the kit,
`https://krm-demo.org/kit/v1/new-version.js`, and [the kit's README](site/kit/v1/README.md#fresh-pages) says how to switch it on.
So a change of `site/new-version.js` reaches them with the next release.

**Fingerprinted names** (`scripts/fingerprint.js`, the last step of the build). What a page loads gets a copy named by its content,
`x.svg` → `x.3fa9c1d2.svg`, and the page asks for that one. Only `dist/` changes: in `docs/` and `site/` write plain names, as always.

- It finds `src`, `poster`, `srcset` and `data-points` in tags, `<link rel="stylesheet">`, `url(…)` in styles, and in scripts and JSON
  every whole name of an existing file in quotes, `'cities.txt'`. A name put together from pieces (`` `sphere-${n}.png` ``) keeps
  working but stays plain: write such names whole, in a table.
- `<a href>` and absolute addresses are not touched, and the plain files stay, so every address that others have keeps working:
  the header kit, the icons, link previews, links on GitHub.
- The names of the versions before stay for 14 days (`KEEP_DAYS`): the build takes these files over from the live site.
  `fingerprints.json` on the site is the list. So a picture removed from the site stays under its fingerprinted name for up to
  14 days. To remove it at once, set `KEEP_DAYS` to 0 for that release. The photos of the resume (`resume/`) are never kept so.

## Skins

The switch in the header chooses the look: Light, Dark, Scientific or Pulp. The choice is stored in the cookie `skin` for a year,
for the whole domain `krm-demo.org`, so the project pages on its subdomains follow it too (the header kit's `head.js`);
without it the page follows the system's light or dark setting. A skin is one block of CSS variables in `site/site.css`
(`html[data-skin="…"]`; big figures drawn by core-utils get a copy for Pulp with darker labels, see `scripts/build.sh`) and one in `site/kit/v1/head.css` (the header); to add one, add both blocks, a swatch rule next
to the others, and its name in `site/site.js` and `head.js`.

## Languages

There are two languages, and they are kept apart:

- **The reader's language** (English or Russian) is the cookie `lang` of the whole domain; without it, the browser's
  language. The interactive pages under `site/projects/` follow it too, unless their address names one (`#ru`, `#en`).
  All the site's own texts follow it on every page: the header, the date line and the contents of an article, the tip
  line, the footer. The switch in the header changes it. Opening an article that exists in both languages also sets it
  (reading the Russian version means choosing Russian); an article in one language never changes it.
- **The article's language** is its file (`x.ru.md` → `x.ru.html`) and never changes; its text carries it (`lang` on
  `.article-body`). In the header, the switch opens the translation when there is one. Without one, the site's texts
  switch and a note above the article says that it exists only in English (or only in Russian).

The site's texts carry both languages (`data-en-text` / `data-ru-text`, also `-title`, `-label`, and `data-en` /
`data-ru` for links) and `site/site.js` shows the reader's; without JavaScript a page shows the article's language. Search
engines see one page per language, with canonical and `hreflang` links, as before.

## Everyday workflow

```bash
# 0. Try it locally (no commit needed)
scripts/install-build-deps.sh              # once: the Node packages for the article pages (see "Build")
scripts/build.sh local && jwebserver -d "$PWD/dist" -p 8000       # open http://localhost:8000

# 1. Preview: commit and push to main, then check the GitHub Pages URL
git commit -am "Rework header"
git push

# 2. Release: tag the commit you are happy with and push the tag
git tag v1.1.0
git push origin v1.1.0
```

Or, where only commits can be pushed (a phone, a cloud session): write the new version into the file `RELEASE`
on a branch and merge its PR (`main` is protected: no direct push). The workflow `release-request.yml` tags that commit, and the tag starts the release as usual.
A tag pushed with the built-in `GITHUB_TOKEN` would not start the release workflow, so the tag is pushed with a token
of the GitHub App `krm-demo-release-bot`, made fresh in every run by
[actions/create-github-app-token](https://github.com/actions/create-github-app-token): nothing to renew. It needs:

- the App installed on this repository with **Contents: read and write**;
- the repository secrets `RELEASE_APP_ID` (the App ID from the App's settings page) and `RELEASE_APP_PRIVATE_KEY`
  (the whole `.pem` file of a private key generated there).

Without those two secrets the workflow falls back to `RELEASE_TAG_TOKEN`, a personal access token with **Contents: read
and write**, which expires; once the App secrets are in place, delete it. The workflow never moves an existing tag. If a
request failed (e.g. a secret was wrong), fix it and repeat the request with **Actions → Release request → Run workflow**
on `main`: it tags the head of `main` with the version in `RELEASE`.

```bash
git switch -c release-v1.1.0 && echo v1.1.0 > RELEASE && git commit -am "Release v1.1.0" && git push -u origin HEAD
gh pr create --fill && gh pr checks --watch --fail-fast && gh pr merge --merge --delete-branch
```

Progress and logs of both: the repo's **Actions** tab.

### Rolling back

Re-release an older tag: **Actions → Release to AWS S3 (krm-demo.org) → Run workflow**, pick the old tag in
"Use workflow from". Or tag the old commit with a new version (`git tag v1.1.1 <old-sha> && git push origin v1.1.1`).

### Tag notes

- Use a **new** tag for every release (`v1.0.0`, `v1.0.1`, ...). The workflow listens to the pattern `v*`,
  so no fixed tag name is needed, and every release stays visible in the tag list.
- Moving an existing tag (`git tag -f v1.0.0 <sha> && git push -f origin v1.0.0`) also triggers a release,
  but loses the history of what was live when. Prefer a new tag.
- A tag can point to a commit on any branch, not only `main`.

## Things to keep in mind

- **Deletes are mirrored.** The S3 sync uses `--delete`: a file removed from `site/` disappears from krm-demo.org at the next release
  (its copy with a fingerprint 14 days later, see ["Fresh pages"](#fresh-pages)).
- **Use relative links** (`css/style.css`, not `/css/style.css`). The preview lives under `/krm-demo-org-site/`,
  so root-relative links work on krm-demo.org but break on the preview.
- **Error pages:** S3 serves `error.html`; GitHub Pages only knows `404.html`, so `pages.yml` copies `error.html` to `404.html`.
- **Caching:** the release clears CloudFront's cache, so a release is live as soon as the workflow is green. Browsers ask for a page
  every time (`max-age=0`), keep files with a fingerprint for a year and the rest (plain names) for 5 minutes. The preview
  can't choose: GitHub Pages says 10 minutes for everything, so a page there may be that old, and shows the notice when the new one can be had.
- **HTTPS everywhere:** `http://` redirects to `https://`, and `www.krm-demo.org` redirects to `krm-demo.org`.

## How it is configured (outside this repo)

These settings are not visible in the code — if something stops working, check them.

**GitHub**
- Settings → Pages → Source = **GitHub Actions** (no `gh-pages` branch is used).

**AWS (account 560574854768)**
```
browser ──https──▶ CloudFront E3QPJMC44SZLZV ──http──▶ S3 website bucket krm-demo.org
           (cert from ACM, www→apex redirect)          (index.html / error.html)
```
- S3 bucket `krm-demo.org` (us-west-2): static website hosting, index `index.html`, error `error.html`, public-read bucket policy.
  It is the **origin** for CloudFront; its own address `http://krm-demo.org.s3-website-us-west-2.amazonaws.com` still works.
- CloudFront distribution `E3QPJMC44SZLZV` (`d32q0v8m1f1zsx.cloudfront.net`): aliases `krm-demo.org`, `www.krm-demo.org`;
  viewer HTTP → HTTPS redirect; cache policy *CachingOptimized* (respects the files' `max-age`); price class 100 (NA + EU edges).
- CloudFront function `krm-demo-org-www-redirect` (viewer request): 301 from `www.krm-demo.org/...` to `https://krm-demo.org/...`.
- Cache behavior `/kit/v1/fonts/*`: the default settings plus the response headers policy *Managed-SimpleCORS*
  (`Access-Control-Allow-Origin: *`), so pages on other domains can use the header kit's fonts.
- ACM certificate (must be in **us-east-1** for CloudFront) for `krm-demo.org` + `www.krm-demo.org`, validated by DNS;
  the two `_….krm-demo.org` CNAME records in Route 53 keep it auto-renewing — **do not delete them**.
- Route 53 zone `krm-demo.org`: A + AAAA alias records for `krm-demo.org` and `www.krm-demo.org` → the CloudFront distribution.
  (Before HTTPS, the apex A alias pointed at `s3-website-us-west-2.amazonaws.com` — setting it back is the emergency rollback.)
- IAM OIDC provider `token.actions.githubusercontent.com` (audience `sts.amazonaws.com`) — lets GitHub Actions log in to AWS without stored keys.
- IAM role `krm-demo-org-site-deploy`:
  - trust: only `repo:krm-demo@149853618/krm-demo-org-site@1460801082:ref:refs/tags/v*`
    (GitHub puts the owner and repo **numeric IDs** into this claim; renaming or recreating the repo changes it and breaks the release)
  - permissions (inline policy `deploy-to-krm-demo-org-bucket`): `s3:ListBucket` on the bucket, `s3:PutObject` / `s3:DeleteObject` on its objects,
    `cloudfront:CreateInvalidation` / `cloudfront:GetInvalidation` on distribution `E3QPJMC44SZLZV`. Nothing else.
- If the release fails at **Configure AWS credentials**: CloudTrail (us-west-2) → event `AssumeRoleWithWebIdentity` shows the exact subject GitHub sent; compare it with the role's trust policy.

## Who visits: where to look

- **On the site:** the "Opened this week" line on each article and the counts in The Collection, from
  [`stats.json`](https://krm-demo.org/stats.json) (rewritten every hour). These skip anything that calls itself a robot,
  but not robots in disguise — see the article [Who drops by while nobody's home?](docs/visitors.en.md).
- **Visits and reading times:** [Who reads what](https://krm-demo.org/visits.html) and [Where readers linger](https://krm-demo.org/reading.html), once an hour.
- **CloudFront reports** (AWS login; last 60 days; times in UTC; robots included):
  [CloudFront console](https://console.aws.amazon.com/cloudfront/v4/home) → *Reports & analytics* →
  **Popular objects** (top 50 files with hits, misses, errors), **Top referrers** (sites that link here),
  **Viewers** (devices, browsers, OS, countries), **Usage**, **Cache statistics**.
  How each report is counted: [View CloudFront reports in the console](https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/reports.html).
- **CloudWatch metrics** (requests, bytes, error rates, near real time): CloudFront console → *Telemetry* / *Monitoring* → distribution `E3QPJMC44SZLZV`.
- **Raw request logs:** S3 bucket [`krm-demo-org-cf-logs-560574854768`](https://s3.console.aws.amazon.com/s3/buckets/krm-demo-org-cf-logs-560574854768)
  (us-east-1), `AWSLogs/…/CloudFront/*.gz`, one JSON line per request, nine fields, no IP address, kept 90 days.
  Field meanings: [Standard logging reference](https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/standard-logs-reference.html).

## Article profiles

Every article or project has one profile, `docs/<id>.json`, next to its Markdown (one profile per article, shared by its translations).
Projects have a profile and a `link` instead of Markdown. A bad profile stops the build.

```json
{
  "id": "fft",                       // = file name; the pages are fft.<lang>.html (or fft.html with one language)
  "kind": "article",                 // article | project
  "category": "math",                // one of docs/categories.json
  "rank": 50,                        // place among all entries, smaller is higher; every profile needs its own number, see below
  "beside": "torricelli",            // optional: the article that already links to this entry, see below
  "languages": ["en", "ru"],
  "link": "https://…",               // projects only: where the entry opens
  "linkLabel": "GitHub Pages",       // the badge of a linked entry (default "GitHub")
  "tip": { "wish": { "en": "…", "ru": "…" } },   // optional: the wish the tips form suggests for this article; "tip": false: no tip link
  "private": { "url": "https://private.krm-demo.org/<repo>/…", "repo": "<repo>" },   // optional: a private article, see below
  "title": { "en": { "full": "…", "medium": "…", "short": "…" }, "ru": { … } },
  "summary": { "en": "…", "ru": "…" },
  "search": { "en": { "title": "…", "description": "…" }, "ru": { … } },   // what search engines show, see below
  "related": ["chebyshev", "sampling"],   // optional: "Read next" under the article, ids of two or three other articles
  "icon": { "large": "icons/fft.svg", "small": "icons/fft.svg" },   // SVG in docs/icons/, stroke="currentColor"
  "badge": "bench",                  // optional: a brand icon in the corner of the article's icon (bench: the μ of the benchmarks)
  "createdAt": "2026-11-18T15:43:15-05:00",
  "updatedAt": "2026-11-18T17:37:16-05:00",   // the home page shows it for a project; an article shows the last change of its Markdown
  "stats": { "lastSeenAt": null, "visitors": null, "uniqueVisitors": null }
}
```

- `title.full` is shown in Current Exhibition, `title.medium` in The Collection; `short` is for tight places (tabs, chips).
- `summary` may contain links as in Markdown, `[words](torricelli.en.html)`, with addresses relative to the home page, and formulas in `$...$`, as in the articles (in JSON a backslash is doubled: `"$\\sqrt{2\\pi}$"`); the build
  draws them with KaTeX, and one that does not parse fails the build.
- `search` names the topic in the words people type into a search engine ("Fibonacci numbers", "Gaussian integral"), so the
  visible heading is free to joke. `title` (up to about 65 characters) becomes the page's `<title>` and `description` (one or two
  sentences, about 200 characters, no formulas) its `<meta name="description">`; both also go into the Open Graph tags and
  the schema.org data of the page (`searchHead()` in `scripts/Article.java`). Without `search` a page uses its heading and
  the start of its first paragraph. Name only what the article really covers.
- `icon.large` is drawn about 120×68, `icon.small` about 56×32; both may point to the same file until a simpler small drawing is worth making.
- **`rank` is the place of an entry among all others**, chosen by hand: a whole number, smaller is higher. The numbers go in steps
  of ten, so a new article fits between two others without renumbering (25 between 20 and 30). Readers never see the number. The top
  of the home page (Recommended) shows the four best-ranked entries among the categories switched on, so it is never empty while a
  category has entries. **Editing an article never changes its rank**: only somebody who changes the number does.
  With the switch on Recently updated the same place shows the last changed ones. The build stops when a profile has no `rank` or two share one, and names the free numbers.
  All ranks in order: `jq -r '"\(.rank)\t\(.id)"' docs/*.json | grep -v null | sort -n`.
- `beside` names the article whose summary already links to this entry: `torricelli` links to the globe, so the globe has a row
  of its own at the top only while the category of that article is off.
- Publish dates: each article page shows, in small type under the navigation, when it first reached the preview and krm-demo.org (first commit of its files, first `v*` tag containing it; `scripts/Article.java`); The Collection shows the date of the last change and when it went live ("preview only" before the first release containing it). Both builds therefore check out the full history with tags.
- Tips: every page (articles, home, visits) has the same quiet line just above the footer, "Liked it? Tip the author →",
  a link to the tips page `docs/tips.<lang>.md` with `?from=<page>`; the form is only on the tips page (`scripts/Article.java`:
  `tipLink()`, `tipForm()`; `site/index.html`, `site/visits.html`, `site/reading.html`). It is a
  plain form that opens PayPal in a new tab: the amount, the reader's wish as `item_name` (left empty: the suggested wish of
  the article, or the general one) and the page the reader came from as `item_number`. The PayPal account (its public
  Merchant ID, not an email), the amounts and the general wish are in `docs/tips/tips.json`.
  The link at the top of the tips page leads back to the page named by `?from=`, with that page's name on it: an article (to its tip
  line, in the reader's language), the visits page, the reading times, books.krm-demo.org (`books`) or the closed shelf (`bookshelf`). The
  build writes the possible addresses into the page (`tipBack()`), so the URL cannot send the reader to another site;
  anything else means Home. A new site that links to the tips page needs a line in `tipBack()`.
- **Wherever there is a link to the tips page, or the form itself, the link to the resume ("About me", «О себе») stands beside it**:
  see ["The resume"](#the-resume). The build stops when one is missing.
- `docs/categories.json` lists the category chips in order; each has `title.en`/`title.ru` and an `icon` (not used yet).
  A category without articles has no chip; it appears with its first article. The square button after them (Bootstrap Icons "check-all", MIT) switches all of them.
- `stats` is reserved. The live numbers are in `stats.json` (hourly, from the CloudFront logs) and are not committed:
  writing counters into git every hour would fill the history with noise and rebuild the preview each time.
  The Collection shows `total` from `stats.json` where it exists. `lastSeenAt` and `uniqueVisitors` need a change to the
  counter function (and, for unique visitors, a field in the logs that tells visitors apart), so they stay `null` for now.

## The resume

`docs/resume.en.md` and `docs/resume.ru.md`, the photos in `docs/resume/`: a page about the author, built like an article (skins,
languages, contents) but without a profile, so it is in no list of the home page. Readers come to it from the link "About me" / «О себе»
with the icon of a visiting card.

- **The rule:** wherever there is a link to the tips page, or the form itself, this link stands beside it. Articles get it from
  `tipLink()`, the tips page from `tipForm()` (`scripts/Article.java`); a page written by hand calls `cu.article.resumeLink('en')`
  inside its tip line, as `site/index.html` does. `scripts/check-resume.js`, the last step of the build, stops it when a page forgets.
  The resume itself asks for no tips.
- **The switch:** `docs/resume/resume.json`. With `"live": false` the resume and all links to it are only on the preview, closed to
  search engines (`noindex`, not in the sitemap), and a release to krm-demo.org is built without any trace of them, which the same
  script checks. `"live": true` puts them into the next release. Only the owner decides that.
- The author's name stands on this page only. Photos are committed without metadata (`convert -strip`) and small, for the repository
  is public. The owner put two contacts there, an email address and LinkedIn: the address stands on this page only (the same script
  checks it), and there is no phone number and no home address.

## Private articles

Some articles are only for invited readers. Their full text is a page of the private site
`https://private.krm-demo.org/<repo>/…`, which shows it only to people who sign in with GitHub and are invited to the
repository `krm-demo/<repo>` (the private site is described in its own private repository). Here and
on krm-demo.org there is only a public teaser; the full text never comes into this repository or the public bucket.

- The profile gets `"private": { "url": …, "repo": … }`; `url` may also be `{ "en": …, "ru": … }`. Optional:
  `"note"` and `"guest"` (`{ "en": …, "ru": … }`) replace the words of the closing block, and
  `"origin": { "href": "https://github.com/…" or "https://private.krm-demo.org/…", "en": …, "ru": … }` adds a line with the GitHub mark under it.
- `docs/<id>.<lang>.md` is the teaser: two or three paragraphs without the details, and the summary of the profile
  says nothing more, and there is no `search` with the real topic. The guest and the signed-in reader see the same public page, so it shows exactly what a guest sees.
- The build adds the same block at the end of every private article, "The rest of the story is for invited readers.
  Sign in with GitHub to read →", linking to `url` (`scripts/Article.java`, `privateMore()`). The home page puts a lock
  after its title.
- Any Markdown link to `https://private.krm-demo.org/…`, in any article, is a private link: a lock in front, a tooltip
  "For invited readers: sign in with GitHub", and it opens in the same tab (`privateLinks()`). So a private part inside a
  public article is just such a link.
- The words follow the sign-in hint: on sign-in the private site sets the cookie `krm_user=<login>` for the domain
  `krm-demo.org` (not secret, 8 hours) and removes it on sign-out. `site/site.js` marks `<html data-signed-in>`, and the
  block says "Open →" instead. The hint opens nothing: the private site checks only its own signed session.

## Build

Python 3, Node.js, a JDK 25, and a clone of [core-utils](https://github.com/krm-demo/core-utils) next to this one
(th-tool renders the home page).

```bash
git clone https://github.com/krm-demo/core-utils.git                # once: th-tool, next to the site
git clone https://github.com/krm-demo/krm-demo-org-site.git && cd krm-demo-org-site
scripts/install-build-deps.sh                                       # once: katex, highlight.js into node_modules
scripts/build.sh local                                              # dist/: every page, about 15 seconds
jwebserver -d "$PWD/dist" -p 8000                                   # open http://localhost:8000 (comes with the JDK)
```

More (what each part needs, targets, figures and icons, preview and release): [scripts/README.md](scripts/README.md).
