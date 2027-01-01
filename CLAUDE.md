# Notes for Claude Code

<!-- krm-demo-rules:begin. The same block is in every repository of krm-demo: change it in all of them at once. -->
## Rules for every AI session that commits here

These rules hold for every session: local, cloud or phone, in this repository or in any other repository of
krm-demo. Several sessions often work at the same time, sometimes in one repository. The full version is the
`krm-demo-workshop` skill on claude.ai.

**Tasks**
- Tasks arrive as GitHub issues labelled `claude-code`. A PR references its issue (`Part of #N` or `Closes #N`).
  Tick the checklist of the issue as you go, and comment on the issue when something blocks you.
- Close the issue when everything is merged and CI is green; afterwards look for new `claude-code` issues.

**Branches and pull requests**
- Work on a branch, never directly on the default branch. Commit as `krm-demo <krm-demo@users.noreply.github.com>`.
- Merge only with `gh pr merge <N> --merge --delete-branch`. **Never squash or rebase**: the history stays as it is.
- Never force-push.
- Merge only a green PR: `gh pr checks <N> --watch --fail-fast && gh pr merge <N> --merge --delete-branch`. `main` is
  protected by the ruleset "protect main" (the check `build` must pass, changes only through a PR, merge commits only,
  no force-push); when a rule gets in the way, ask the owner, never get around it.
- No stale pull requests or branches: when the work ends, everything is merged (and released when that is due) or
  deleted. Do not leave a PR "for later".
- Parallel sessions: before you start, run `gh pr list`. Do not touch branches or PRs of another session. When the
  work overlaps, agree in a comment on the other PR who merges first; the second one merges the default branch
  into its own branch with a plain merge.
- Pass long PR and issue texts with `--body-file`, not on the command line.

**Releases and publishing**
- **Ask the owner before anything that publishes**: Maven Central, the Gradle Plugin Portal, krm-demo.org (tags `v*`),
  or a release of this repository that others download. Pushing to the default branch and previews are ordinary work.
- The native binaries of th-tool and their channels (th-tool-native, homebrew-native, scoop-native, linux-native) are
  updated by the GitHub App `krm-demo-release-bot`: do not run or edit their release workflows by hand.

**Safety**
- Never print secrets (tokens, keys, passwords): not in output, logs, commits or PRs.
- Do not publish the owner's email address or send it to external services.
- On the owner's machine, never run `jbang app install` or `jbang app setup`: they append PATH lines to `~/.zshrc`
  and `~/.bash_profile`.
- AWS: read-only commands only; ask the owner before changing IAM, S3, CloudFront, ACM or Route 53.
<!-- krm-demo-rules:end -->

Read `README.md` first: it explains the publishing setup (main → GitHub Pages preview, `v*` tags → AWS S3 / krm-demo.org).

- Hand-written pages and assets are under `site/`; articles are Markdown under `docs/` and become pages during the build (never commit generated pages). `dist/` is build output (git-ignored). Build locally with `scripts/install-build-deps.sh` (once) and `scripts/build.sh local`.
- Articles: keep every language version (`<name>.en.md`, `<name>.ru.md`) in step, same sections and same formulas; run listings before quoting their output; end with a short reference list.
- Articles: link the first mention of every library, tool or platform to its official page, right in the text, marked `{: .tech}` (library, platform, product) or `{: .cmd}` (command-line tool), e.g. `[jq](https://jqlang.org/){: .cmd}`. External links open in a new tab by themselves.
- Articles: every profile `docs/<name>.json` has `search` (title and description per language) that names the topic in
  plain words, however playful the heading is; private articles go without it (README "Article profiles").
- Articles: every profile has a `rank` of its own (smaller is higher, in steps of ten): it decides what the top of the home page
  recommends. Propose a number for a new article to the owner (README "Article profiles").
- Pushing to `main` updates the public preview. Pushing a `v*` tag updates the live site krm-demo.org — **ask the owner before creating or pushing any tag.**
- Cloud sessions cannot push tags. To release, after the owner agreed, write the version into `RELEASE` on a branch and merge its PR (the merge is the push to `main`); `release-request.yml` creates the tag (README "Everyday workflow"). Use a new version every time.
- AWS (account 560574854768, profile from the owner's `aws` CLI): read-only commands are fine; ask before changing IAM, S3 bucket settings, CloudFront, ACM or Route 53.
- krm-demo.org is served over HTTPS by CloudFront `E3QPJMC44SZLZV` in front of the S3 bucket; see README "How it is configured". Never delete the ACM validation CNAME records in Route 53.
- Use relative links in pages (the preview lives under `/krm-demo-org-site/`).
- In articles, link the site's own pages (e.g. `site/projects/...`) as `https://krm-demo.org/<path>`: that works on GitHub too, and the build makes it relative.
- Articles, README and other Markdown files describe only what exists now and what could be done next. No accounts of
  past discussions, considered-and-dropped options or "originally we thought" passages (history of the subject itself,
  such as a "History" section of an article, is content and stays).
- Commit messages: short imperative subject.
