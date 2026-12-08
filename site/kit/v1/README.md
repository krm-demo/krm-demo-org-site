# The krm-demo header kit, version 1

The header of [krm-demo.org](https://krm-demo.org/) for every page of krm-demo's projects: the wordmark
`[( project / page )]` on the colour band of the reader's skin. Demo: https://krm-demo.org/kit/v1/ (every skin; it
works with JavaScript turned off as well).

| File | What it is |
| --- | --- |
| `head.css` | the whole look: the band, the wordmark, the four skins (light, dark, scientific, pulp), phones |
| `head.js` | optional: applies the skin chosen on krm-demo.org (cookie `skin`) |
| `fonts/` | the wordmark font, JetBrains Mono (SIL Open Font License, `fonts/JetBrainsMono-OFL.txt`), Latin only |

The header is **static HTML written when the page is built** (a template, a script, a report writer): it shows without
JavaScript. Without `head.js`, or where the cookie cannot reach, the header follows the system's light or dark
setting (CSS only).

## The markup

```html
<header class="krm-head">
  <div class="krm-head-row">
    <span class="krm-brand">
      <a class="krm-br" href="https://krm-demo.org/" aria-label="krm-demo.org">[(</a>
      <a class="krm-name" href="https://krm-demo.github.io/ai-plans-instr/">plans-instr</a>
      <span class="krm-sep" aria-hidden="true">/</span>
      <a class="krm-page" href="./">functional tests</a>
      <a class="krm-br" href="https://krm-demo.org/" aria-hidden="true" tabindex="-1">)]</a>
    </span>
  </div>
</header>
```

- The brackets lead to krm-demo.org, the project's name to the project's home, the page to the page itself.
- The shared libraries go under the umbrella of core-utils: `core-utils` as the name, `th-tool` as the page.
- Without a page: leave out `krm-sep` and `krm-page`.
- Whatever follows the `krm-brand` inside `krm-head-row` sits on the same row (krm-demo.org puts its switchers there).
- **`krm-aside`**, after the `krm-brand`: at the right end of the row, smaller and lighter, for the rest of what
  identifies the page (a version, a build, a date) or the way back to it:
  `<a class="krm-aside" href="../article.html">← Back to the article</a>` or `<span class="krm-aside">21.45.1 · 2026-12-08</span>`.
  On a narrow screen the page name in the wordmark is cut first.

**The page does not repeat its header.** Right under the header, the page starts with its content: no heading with the
same name as the page in the wordmark, no second project name or version line, no second copy of a switch the header
already has. What the wordmark cannot hold goes into `krm-aside`.
- The row is as wide as krm-demo.org's (72rem); a page sets `--krm-head-width` on `.krm-head` for another width.
- A forced skin: `<header class="krm-head" data-skin="pulp">`.

## Two ways to use it

**An online page** links the kit on krm-demo.org, so one change reaches every page:

```html
<link rel="stylesheet" href="https://krm-demo.org/kit/v1/head.css">
<script src="https://krm-demo.org/kit/v1/head.js"></script>   <!-- optional, in <head>, not deferred -->
```

A release of krm-demo.org replaces each file at once (S3 and CloudFront), so a page never sees half a kit. The
version is in the path: a change that would break the markup above goes into `kit/v2/`, and `v1` stays.

**A self-contained folder** (test reports, Jenkins artifacts, whose Content-Security-Policy forbids scripts and
stylesheets of other origins) gets `head.css` (and `fonts/`, if fonts are allowed there) **copied next to its pages**
and links it by a relative path, without `head.js`.

## What it guarantees

- No `@import` and no address of another origin in `head.css`.
- Every class starts with `krm-`, and the rules set what a host page might change on links and headers, so the header
  looks the same inside JavaDoc, a test report or any page.
- The font is optional. krm-demo.org serves `fonts/` with `Access-Control-Allow-Origin: *`, so pages on other domains
  get it too; under a strict Content-Security-Policy that does not allow krm-demo.org, a system monospace font takes its place.
- The skin cookie `skin` is written by krm-demo.org for the domain `krm-demo.org`, so `*.krm-demo.org` see it;
  `krm-demo.github.io` is another domain and follows the system's light or dark setting.
