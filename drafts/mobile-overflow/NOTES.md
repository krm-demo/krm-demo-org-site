# Article pages wider than a phone screen

On a phone with enlarged system text (Chrome on Android), article pages scroll sideways and the header and footer
look cut off. The fix below is ready but not applied: it waits for a decision before it goes to krm-demo.org.

**Cause.** Long inline code in running text (`MissingReflectionRegistrationError`, `token.actions.githubusercontent.com`,
paths) has no break points, so it runs past the column, and Chrome then widens the whole page. The header row does not
wrap either, so with large text the skin switcher goes past the right edge.

**The fix (`site/site.css` only).**
- `article :not(pre) > code { overflow-wrap: anywhere; }` and `article { overflow-wrap: break-word; }`;
- display formulas (`.katex-display`) scroll on their own when wider than the column;
- phones: the header row wraps, so the switchers move to a second row instead of past the edge;
- home page: long titles in the list break instead of overflowing.

**How it was checked.** Headless Chrome (mobile emulation) on every page of a local build, skins light and pulp, widths
264 / 300 / 360 / 412 px (264 ≈ a 360 px phone with ~135 % text). Without the fix jackson-vs-jq, crud-benchmark,
th-tool-native, turnkey-site, visitors and the home page are wider than the screen (turnkey-site and visitors even at
360 px). With it none is, except one long inline formula in fft at 264–300 px (≈ 14 px).

**To apply it:** `git apply drafts/mobile-overflow/site-css.diff` from the repository root, then open a PR.
The original PR: [#113](https://github.com/krm-demo/krm-demo-org-site/pull/113).
