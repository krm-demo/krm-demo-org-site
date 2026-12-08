# Drafts

Material that is being prepared for the site but is **not part of it**: `scripts/build.sh` copies only `site/`, so nothing here is published to the preview or to krm-demo.org. The repository is public, though, so these files can be read on GitHub.

When a draft is ready, it becomes an article: Markdown in `docs/`, its page generated during the build (`site/article.html`, `scripts/Article.java`), and a link from the home page.

| Folder | What | Source |
| --- | --- | --- |
| `chebyshev/` | «От МНК до Фурье-продолжения: полиномы Чебышёва и аппроксимация на кольце» — now published as `docs/chebyshev.en.md` / `docs/chebyshev.ru.md` | E-mail written with Gemini, sent 2026-11-18. `email.html` is its HTML part as-is (only an `<html>` wrapper added); `email.txt` is its plain-text part, a slightly different and more detailed variant. `NOTES.md`: what was corrected and what still needs checking. |
| `swept-amount-math/` | «Cash sweep math»: interactive piecewise graph of `sweptAmount` vs `currentBalance` (τ thresholds, ν nominals, σ sweep caps) — now published as "Balances Equilibrium", `site/swept-amount-math.html` (code in `site/projects/swept-amount-math/`) | Restored 2026-11-20 from Google Drive, where an unsaved Claude session left it. `prototype.html` is the single-file prototype as-is (KaTeX from a CDN); `NOTES.md`: the model, visual rules, interaction and the planned file layout. |
| `tips/` | Tips via PayPal: a block under every article and a `tips` page, with a preset wish (issue #64) | Planned with Claude on 2026-12-08. `NOTES.md`: PayPal integration levels, the Business account and bank, US tax notes, next steps. |
