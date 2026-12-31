#!/usr/bin/env bash
# Builds the site into dist/ and stamps it with build information.
#
#   usage: scripts/build.sh <target>      target = gh-pages | aws-s3 | local
#
# Used by both workflows so the preview and the release are built the same way.
# Outside GitHub Actions the GITHUB_* variables are missing and "local" values are written instead.
# Needs the packages installed by scripts/install-build-deps.sh, and th-tool (scripts/th-tool.sh).
set -euo pipefail

TARGET="${1:-local}"
cd "$(dirname "$0")/.."

# The resume (docs/resume.<lang>.md, the photos in docs/resume/) and the links to it: on the preview always, on
# krm-demo.org only when docs/resume/resume.json says "live": true. scripts/Article.java leaves the links out without RESUME=on.
RESUME=on
if [ "$TARGET" = "aws-s3" ] && [ "$(jq -r .live docs/resume/resume.json)" != "true" ]; then RESUME=off; fi
export RESUME

rm -rf dist
cp -R site dist
if [ "$RESUME" = on ]; then
  mkdir -p dist/resume
  cp docs/resume/*.jpg dist/resume/
fi
# The pages of other krm-demo projects load the check for a new version from the kit (site/kit/v1/README.md, "Fresh pages").
cp site/new-version.js dist/kit/v1/

# Articles: every docs/*.md becomes dist/<same name>.html, from the th-tool template site/article.html and
# scripts/Article.java (cu.article): a stub per article in build/pages/ names it, one th-tool run renders them all.
# Formulas are drawn here with KaTeX (scripts/node-render.js), so the pages need only its stylesheet and fonts.
KATEX_DIR="$(node -e "console.log(require('path').dirname(require.resolve('katex/package.json')))" 2>/dev/null || true)"
if [ -n "$KATEX_DIR" ]; then
  mkdir -p dist/vendor/katex/fonts
  cp "$KATEX_DIR/dist/katex.min.css" dist/vendor/katex/
  cp "$KATEX_DIR"/dist/fonts/*.woff2 dist/vendor/katex/fonts/
fi
rm -rf build/pages dist/article.html
mkdir -p build/pages
for md in docs/*.md; do
  case "$RESUME $md" in "off docs/resume."*) continue ;; esac
  echo '<th:block th:replace="~{site/article.html}"></th:block>' > "build/pages/$(basename "${md%.md}").html.th"
done
scripts/th-tool.sh process build/pages/*.html.th --output dist/

# Big figures (long animations) are not put into the page: Article.java links those over 300 KB (BIG_FIGURE)
mkdir -p dist/figures
find docs/figures -name '*.svg' -size +307200c -exec cp {} dist/figures/ \;
# The names, dots and clocks of core-utils are dark blue (LABELS in Article.java); in Pulp they get the ink of its text
# and a halo of its paper: a copy x-pulp.svg, shown by site.css in that skin only. The zero meridian of a globe (MERIDIAN
# there) turns redder in Pulp and lighter in the dark skin: a copy x-dark.svg.
for svg in $(grep -l '#12304a' dist/figures/*.svg || true); do
  if grep -q '#8e24aa' "$svg"; then sed 's/#8e24aa/#dc9cf5/g' "$svg" > "${svg%.svg}-dark.svg"; fi
  sed -E -e 's/#12304a/#1c1814/g' -e 's/#8e24aa/#8a2466/g' -e 's/(\.(name|clock)\{[^}]*stroke:)#fff/\1#f1e7cf/g' "$svg" > "${svg%.svg}-pulp.svg"
done

# Sitemap for search engines (site/robots.txt points to it): the th-tool template site/sitemap.xml, the entries from
# scripts/Home.java (cu.home.sitemap()). It lists krm-demo.org, so the preview has none.
if [ "$TARGET" = "gh-pages" ]; then
  rm dist/sitemap.xml
else
  scripts/th-tool.sh process site/sitemap.xml --output dist/sitemap.xml
fi

# Home page: site/index.html is a th-tool template; scripts/Home.java (cu.home) reads the profiles docs/<id>.json.
scripts/th-tool.sh process site/index.html --output dist/index.html
# Visits page: the numbers are drawn in the browser (site/visits-page.js); the template adds the titles of the pages.
scripts/th-tool.sh process site/visits.html --output dist/visits.html
# The report "Where readers linger" (site/reading.html): the template adds only the link to the resume; the sections of every page and the time their text needs.
scripts/th-tool.sh process site/reading.html --output dist/reading.html
node scripts/reading-pages.js dist

# Version shown in the footer.
#   release (a v* tag):  the tag plus the run number of the release workflow, e.g. v0.3.0.3
#   preview (a branch):  the latest v* tag before it, marked as a preview build,  e.g. v0.3.0-preview.47
# The two workflows count their runs separately, so the suffix says which counter the number comes from.
REF="${GITHUB_REF_NAME:-$(git rev-parse --abbrev-ref HEAD 2>/dev/null || echo unknown)}"
if [[ "$REF" =~ ^v[0-9] ]]; then
  VERSION="$REF.${GITHUB_RUN_NUMBER:-0}"
else
  # needs the tags in the checkout (pages.yml checks out with fetch-depth: 0)
  BASE_VERSION="$(git describe --tags --match 'v[0-9]*' --abbrev=0 2>/dev/null || echo v0.0.0)"
  if [ -n "${GITHUB_RUN_NUMBER:-}" ]; then
    VERSION="$BASE_VERSION-preview.$GITHUB_RUN_NUMBER"
  else
    VERSION="$BASE_VERSION-local"
  fi
fi

# Build information read by site/build-site-info.js and shown in the page footer.
jq -n \
  --arg version     "$VERSION" \
  --arg target      "$TARGET" \
  --arg repo        "${GITHUB_REPOSITORY:-}" \
  --arg ref         "$REF" \
  --arg sha         "${GITHUB_SHA:-$(git rev-parse HEAD 2>/dev/null || echo unknown)}" \
  --arg workflow    "${GITHUB_WORKFLOW:-}" \
  --arg run_id      "${GITHUB_RUN_ID:-}" \
  --arg run_number  "${GITHUB_RUN_NUMBER:-}" \
  --arg run_attempt "${GITHUB_RUN_ATTEMPT:-}" \
  --arg built_at    "$(date -u +%Y-%m-%dT%H:%M:%SZ)" \
  '{version:$version, target:$target, repo:$repo, ref:$ref, sha:$sha, workflow:$workflow,
    run_id:$run_id, run_number:$run_number, run_attempt:$run_attempt, built_at:$built_at}' \
  > dist/build-site.json

# Pictures, scripts and styles get names with a fingerprint of their content, and every page knows its own build.
# The copies that the live pages use are kept for a while: a page opened before this release may still ask for them.
case "$TARGET" in
  aws-s3)   LIVE_URL="https://krm-demo.org/" ;;
  gh-pages) LIVE_URL="https://krm-demo.github.io/krm-demo-org-site/" ;;
  *)        LIVE_URL="${LIVE_URL:-}" ;;   # none, or a site to try it with
esac
node scripts/fingerprint.js dist "$LIVE_URL"

# GitHub Pages only uses a custom error page named 404.html (S3 is configured to use error.html).
# The preview lives under /<repository name>/, so the error page's link to the home page is pointed there.
if [ "$TARGET" = "gh-pages" ] && [ -f dist/error.html ]; then
  BASE_PATH="/${GITHUB_REPOSITORY#*/}/"
  sed "s#href=\"/\"#href=\"${BASE_PATH}\"#" dist/error.html > dist/404.html
fi

# The link to the resume stands beside every link to the tips page, or nothing of the resume is in dist/ at all.
node scripts/check-resume.js dist "$RESUME"

echo "Built dist/ for target '$TARGET':"
cat dist/build-site.json
ls -la dist
