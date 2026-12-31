# Are we there yet? How this site notices a new version

*As of 2026-12-31.*

## The rules

- **A page in a background tab reloads itself** within about 6 minutes of a release, and is back at the same place. A phone may put such a tab to sleep; then the notice is there when the reader returns.
- **A page on the screen never moves by itself.** Within about a minute and a half it shows a small notice, and the reader decides when to reload.
- **Nothing is lost.** With half-typed text, a selection, or a film stopped in the middle, even a background tab only shows the notice.
- **Pages are never kept without asking.** The browser checks its copy every time.
- **Pictures, scripts and styles are kept for a year,** because a changed file gets a new name. The old names work for two more weeks.
- **Plain addresses,** the ones other sites link to, are kept for 5 minutes, and `build-site.json`, which announces a release, for 10 seconds.

These are the times on [krm-demo.org](https://krm-demo.org/). On the preview everything may be 10 minutes older. The rest of this page explains how it works and why.

## How it works

Both environments are plain static files. An open page learns about a new build by polling a small JSON file, with no backend to run. A reader who is looking at the page gets a notice within about a minute or two; a page left in a background tab reloads itself and waits at the same place. And a new page never shows an old picture, because every picture, script and style has a name made from its content. For content that changes every few minutes or hours, polling is enough. Push (SSE, WebSockets) only pays off for live, dashboard-like pages.

## Production and staging at a glance

|  | Production — [krm-demo.org](https://krm-demo.org/) | Staging — [GitHub Pages preview](https://krm-demo.github.io/krm-demo-org-site/) |
| --- | --- | --- |
| Published by | Pushing a `v*` tag → workflow `release-aws-s3.yml` | Pushing to `main` → workflow `pages.yml` |
| How it goes live | [S3](https://aws.amazon.com/s3/){: .tech} sync, then [CloudFront](https://aws.amazon.com/cloudfront/){: .tech} invalidation of `/*`; the workflow waits until it completes | GitHub Pages deploy, about 25 s per run |
| Caching | Pages: the browser asks every time (`max-age=0`), CloudFront keeps them for 5 minutes; files with a [fingerprint](#names-with-a-fingerprint): a year; `build-site.json`: `max-age=10`; the rest: `max-age=300` | Fixed `max-age=600` on every file, no custom headers possible ([GitHub discussion](https://github.com/orgs/community/discussions/54257)) |
| Footer shows | GitHub mark, version, publish time | The same, plus `gh-pages` |
| New-build check | `build-site.json` every 60–70 s, in a background tab every 5–6 minutes | Same |
| Delay an open page sees | Up to ~80 s after the release is announced (poll + 10 s edge cache); up to ~6 minutes in a background tab | From about a minute up to ~11 minutes: the servers may keep the old page for 10 |

The page always asks for `build-site.json` with `cache: 'no-store'`, so the browser never answers from its own cache. On production, CloudFront may keep a copy for 10 seconds.

`build-site.json` is the last file of a release: it goes up only when CloudFront has dropped the old pages. So whoever hears of the new version and reloads gets it.

Staging has no such order: after a deploy the servers of GitHub Pages may hand out the new `build-site.json` and still the old page, for up to 10 minutes. So before a page tells the reader anything, it asks for its own headers (a `HEAD` request) and compares `Last-Modified` with the time of the new build. While the old copy is there, it waits for the next check.

## What the reader sees

Every page carries the build it came from, written into it by the build itself. `new-version.js` compares that with `build-site.json`. When the site is newer than the page, it depends on whether anybody is looking.

- **The page is on the screen.** Nothing moves. A small notice with a Reload link appears in the corner, and the footer says the same. Reloading under the eyes of a reader is the one thing this script never does.
- **The page has been in a background tab for half a minute.** It reloads itself. After that the same paragraph stands at the same height of the window, even if the new version has more text above it, and the same sections are open. An interactive drawing stands as it was left: the globe with its cities, day and angle, the triangle with its corners, the chain with its posts, also when it is a part of an article.
- **Something would be lost.** With half-typed text, a selection, or a film stopped in the middle, the page doesn't reload by itself and only shows the notice.

A page reloads itself once for a new version. If it still gets an old copy from somewhere on the way, it shows the notice and doesn't try again, so it can't fall into a loop. A page that the new version no longer has stays as it is, without a notice.

Phones put background tabs to sleep, and then no script runs. Such a page asks as soon as the reader comes back, and shows the notice.

## Names with a fingerprint

A page and its pictures are separate files, and each has its own time in the browser's cache. So a fresh page could show a picture from before the release for some minutes. The cure is an old one: the name of a file says what is in it. The build turns `globe.svg` into `globe.3fa9c1d2.svg`, where the eight characters are the start of the SHA-256 of the content, and writes that name into the page. A changed picture has another name, and nobody has an old copy under it.

It also makes the site faster. What never changes can be kept for a year (`max-age=31536000, immutable`), and a returning reader downloads only what is new.

- **The plain names stay** beside the new ones, for links from other sites, GitHub and link previews. The sources know only the plain names; the build does the rest.
- **The old names stay for two weeks.** A page opened before a release may still ask for the pictures further down. Each build takes over the files that the live site has and the new pages no longer use. After two weeks such a page gets the picture by its plain name.
- **The pages themselves have no fingerprint,** because their addresses must not change. The browser asks every time whether its copy is still good, and usually gets a short "304 Not Modified". GitHub Pages allows no such rule: there a page can be up to 10 minutes old, and the notice appears once the new one has arrived.

## Other projects, and pages behind a sign-in

The pages of the other krm-demo projects can follow the same rules. They load the same script from this site, and each project has its own `build-site.json`. Two things may differ there:

- **Pictures without a fingerprint** are treated like the pages: the browser asks every time whether its copy is still good.
- **A sign-in that has ended.** A page for invited readers can't ask for news any more when the reader's sign-in is over. Then it stays as it is, never jumps to a sign-in page by itself, and says "Your sign-in has ended, this page may be out of date" to a reader who comes back to it. The Reload link leads through the sign-in and back to the same page.

## The footer

The footer is filled by `build-site-info.js` with the build of the page itself: the data of `build-site.json` (build number, tag or branch, commit, workflow run, time, target), which every build writes into its pages too.

- **Version.** In production it is the release tag plus the run number of the release workflow: `v0.3.0.3`. On the preview it is the latest tag plus the run number of the preview workflow, marked as such: `v0.3.0-preview.47`. The two workflows count their runs separately, so the numbers cannot be compared. The version links to the workflow run that built it; the GitHub mark before it links to the sources (the tag, or `main`).
- **Production:** `v0.3.0.3 · published 2026-Nov-18 (Wed) 01:20 EST, 3 minutes ago`.
- **Staging:** `v0.3.0-preview.47 · gh-pages · published 2026-Nov-18 (Wed) 01:20 EST, 3 minutes ago`.
- The commit hash is not shown; `build-site.json` keeps it with the rest of the build information.
- **Time** is in the visitor's time zone, in the format of `krm-demo/core-utils` (`yyyy-MM-dd (EEE) HH:mm`) but with a three-letter month: `2026-Nov-17 (Tue) 23:05`. The words around it ("published", "5 minutes ago") are dimmer and in italics. Hover it for the exact UTC time.
- **"How long ago"** follows the calendar: `42 seconds ago`, `12 minutes ago`, `3 hours ago`, `yesterday`, `day before yesterday`, `this Thursday`, `last Wednesday`, `two weeks ago`, `last month`, `4 months ago`, `last year`.
- **Never wraps:** six variants, from the full line down to `v0.3.0 · yesterday`. The longest one that fits is shown, and the choice is re-checked when the width changes.
- **Place.** The footer sits after the content, or at the bottom edge of the window on a short page. It never covers the text.
- **Links** have no underline; they change colour on hover.
- **Skins.** The switch in the header chooses between Light, Dark, Scientific and Pulp. The choice is kept in a cookie for a year; without one, the page follows the system's light or dark setting.
- **New build:** when a newer build appears while the page is open, the footer adds "new version published — reload", shortened to `↻` on narrow screens.

## How it could get faster

Each step cuts the delay between a change and what a visitor sees. Steps 0–2 need nothing beyond S3 + CloudFront or GitHub Pages; steps 3–5 need a service that can push.

| Step | Kind of change | Behaviour of the web page | Comfort for the user | Amount of change and cost | Typical delay | On staging (GitHub Pages) |
| --- | --- | --- | --- | --- | --- | --- |
| 0. Today | Poll `build-site.json` every 60–70 s | A notice with a reload link; a background tab reloads itself | Good: a page left open is fresh when the reader comes back; on the screen it waits for a click | None | ~10–80 s, in the background up to ~6 min | Same, but up to 10 min longer |
| 1. Silent content refresh | The Phase 2 generator writes a content version; the page swaps only the changed section (plain `fetch`, or htmx `hx-trigger="every 30s"`) | Updated section appears in place; scroll position kept; reload link only for code changes | Good: fresh without any action | Part of the Phase 2 generator plus a small script; CloudFront request charges, pennies at this traffic | ~15–60 s | Same; a good place to try the generator before a release |
| 2. Faster polling | Poll every 5–10 s with ETag, so unchanged answers are empty `304`s | As step 1, quicker | Good; feels near-live for slow-moving data | Config only; requests grow with visitors × frequency | ~5–20 s | Works; GitHub Pages has a soft bandwidth limit, so keep heavy polling for production |
| 3. Managed push signal | [AWS AppSync](https://aws.amazon.com/appsync/){: .tech} Events (or Pusher, Ably): the release publishes "changed" (from the workflow, or from the S3 upload of `build-site.json` through EventBridge); pages subscribe and refetch through CloudFront | Updates land about a second after publishing; no polling | Very good: feels live | New AWS service, auth, an [IAM](https://aws.amazon.com/iam/){: .tech} permission for the deploy role, ~50 lines of client code; pay per message and connection-minute | ~1 s | Works with a separate channel and its own credential (the AWS role trusts `v*` tags only) |
| 4. Own SSE stream | A server holds connections open and streams events ([Lambda](https://aws.amazon.com/lambda/){: .tech} response streaming, or a small container) | As step 3; data can come in the event itself | Very good | Compute you run and pay for monthly; reconnects and missed events to handle | < 1 s | Not on Pages: the stream must come from another host |
| 5. Live dashboard | Two-way WebSockets with server-side state | Every value updates in place; visitors can also send actions | Best for trains, alerts, trading-style screens | Largest: stateful backend, scaling, monitoring; highest running cost | ~100 ms | Not on Pages; only the page itself can live there |

CloudFront itself never pushes; it makes steps 0–2 cheap by answering polls from the edge. A service worker (instant load from cache, update in the background) and Web Push (alerts while the tab is closed) can be added to any step.

## Who saw which version

Every page also reports its version (the `version` of `build-site.json`) to the shared visits service [ai-sites-visits](https://github.com/krm-demo/ai-sites-visits){: .tech}, together with the reader's approximate city and device type. Its daily counters are kept per version, so after a release they show how many readers, and which, already see it and how many are still on an open older page. A page that reloads itself in the background is counted once more. No cookie and no IP address are involved; see [Counting visits](visit-counter.md#s6).

## A short history of asking again

The web was built to be asked. A browser requests a page, the server answers, and the conversation is over. Nothing in the original design lets the server speak first, so every way of keeping a page fresh is a way around that.

The first way was simply to ask again. Pages reloaded themselves on a timer; later, scripts did the asking quietly in the background. HTTP/1.1 (1997) made asking cheap with the entity tag: the browser shows the label of the copy it already has, and the server answers "304 Not Modified", with no body, when nothing has changed. This site still works that way.

The second way was never quite to finish answering. If the server holds a request open and replies only when something happens, the browser learns of it at once. In March 2006 Alex Russell gave this family of tricks a name, Comet, a joke on Ajax: both are household cleaners. The same year the Opera browser shipped the first implementation of server-sent events, which made the trick a standard: one long response carrying a stream of small text messages.

The third way was to stop pretending. WebSocket, proposed in 2008 and standardised as RFC 6455 in December 2011, turns the HTTP connection into a two-way channel that either side may use at any moment.

Each step bought speed and paid for it with a server that must remember who is connected. That trade is the whole table above, and a site whose content changes a few times a week belongs on its first row.

## Recommended next steps

- With Phase 2 (pages generated from recent GitHub activity): step 1, ideally Thymeleaf-rendered fragments swapped by htmx.
- Only if near-instant updates become a requirement: step 3 (AppSync Events), which keeps the site serverless. The same release event can also record each publication (version, time, commit) in the visits service, so its statistics can mark releases.
- Steps 4–5 are for a real-time product, not a content site.

## References

- R. Fielding, M. Nottingham, J. Reschke (eds.), [*HTTP Caching*, RFC 9111](https://www.rfc-editor.org/rfc/rfc9111), 2022. Freshness, validation with entity tags, and `Cache-Control`.
- P. McManus, [*HTTP Immutable Responses*, RFC 8246](https://www.rfc-editor.org/rfc/rfc8246), 2017. `immutable`, for files that never change under their name.
- WHATWG, [*HTML Living Standard*: Server-sent events](https://html.spec.whatwg.org/multipage/server-sent-events.html).
- I. Fette, A. Melnikov, [*The WebSocket Protocol*, RFC 6455](https://www.rfc-editor.org/rfc/rfc6455), 2011.
- S. Loreto, P. Saint-Andre, S. Salsano, G. Wilkins, [*Known Issues and Best Practices for the Use of Long Polling and Streaming in Bidirectional HTTP*, RFC 6202](https://www.rfc-editor.org/rfc/rfc6202), 2011.
