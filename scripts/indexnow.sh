#!/usr/bin/env bash
# Tells the search engines of IndexNow (https://www.indexnow.org/: Bing, Yandex and others; not Google) which pages of
# krm-demo.org a release has changed, so that they come for them sooner.
#
#   usage: scripts/indexnow.sh changed > urls.txt     before the upload: pages of dist/ that differ from the live ones
#          scripts/indexnow.sh submit urls.txt        after it: send them
#
# The key is the name and the content of the file site/<32 hex digits>.txt. It is public by design: being served from
# krm-demo.org, it proves that the sender owns the site.
set -euo pipefail
cd "$(dirname "$0")/.."
SITE_URL="https://krm-demo.org/"

# A page without what every build writes anew: its build information and the fingerprints in the names of its files.
content() { sed -E -e "s/ data-build='[^']*'//" -e 's/\.[0-9a-f]{8}(\.[a-z0-9]+")/\1/g' "$1"; }

case "${1:-}" in
  changed)
    live="$(mktemp)"
    sed -n 's#.*<loc>\(.*\)</loc>.*#\1#p' dist/sitemap.xml | while read -r url; do
      page="${url#"$SITE_URL"}"
      if ! curl -fsS --max-time 20 "$url" -o "$live" 2>/dev/null || ! cmp -s <(content "$live") <(content "dist/${page:-index.html}"); then
        echo "$url"
      fi
    done
    ;;
  submit)
    if [ ! -s "${2:?a file with URLs}" ]; then echo "No changed pages."; exit 0; fi
    key="$(basename "$(find site -maxdepth 1 -name '*.txt' | grep -E '/[0-9a-f]{32}\.txt$')" .txt)"
    jq -nR --arg key "$key" --arg host "krm-demo.org" '{host: $host, key: $key, urlList: [inputs | select(. != "")]}' < "$2" \
      | curl -sS --max-time 30 -o /dev/null -w "IndexNow: HTTP %{http_code} (200 or 202: accepted)\n" \
          -H "Content-Type: application/json; charset=utf-8" --data-binary @- https://api.indexnow.org/indexnow
    cat "$2"
    ;;
  *) sed -n '2,10p' "$0" >&2; exit 2 ;;
esac
