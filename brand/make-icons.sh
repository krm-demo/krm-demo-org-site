#!/usr/bin/env bash
# Draws every icon of brand.json with th-tool into site/brand/ (published at krm-demo.org/brand/), and brand/README.md.
#
#   brand/make-icons.sh                    # after changing brand.json or a template
#   BG=none brand/make-icons.sh            # no tile at all, for one run (the PNG corners are always transparent)
#   BG='#0e1116' FG='#dfe5ee' brand/make-icons.sh
#
# Files (see README.md): icon-NAME-SHAPE.svg, icon-NAME-SHAPE-SIZE.png, icon-NAME-SHAPE.ico, icons.svg (all of them
# as <symbol>), matrix.svg / matrix.png (all on one page), index.html (the page). The results are committed.
# Needs th-tool (brew install krm-demo/native/th-tool, pip install th-tool, ...). It draws PNGs at twice the size of
# the SVG, so a PNG of N px comes from an SVG of N/2.
set -euo pipefail
cd "$(dirname "$0")"
OUT=../site/brand
command -v th-tool >/dev/null || { echo "th-tool is missing: brew install krm-demo/native/th-tool (or pip install th-tool)" >&2; exit 1; }
OVER="$(mktemp -d)/over.json"; trap 'rm -rf "$(dirname "$OVER")"' EXIT
printf '{"bg": %s, "fg": %s}\n' "${BG:+\"$BG\"}" "${FG:+\"$FG\"}" | sed 's/: ,/: null,/; s/: }/: null}/' > "$OVER"
VARS=(--var-file brand=brand.json --var-file over="$OVER")
q() { th-tool eval "$1" "${VARS[@]}"; }
q "brand.variants.size()" >/dev/null   # stops here, before any file is removed, when brand.json is broken
mkdir -p "$OUT"
rm -f "$OUT"/icon-*

one() {  # one NAME SHAPE PX FILE
  printf '{"name": "%s", "shape": "%s", "px": %s}' "$1" "$2" "$3" \
    | th-tool process one.svg.th "${VARS[@]}" --var-file pick=- --png-background=transparent -o "$4" >/dev/null
}

n=0
for name in $(q "#strings.listJoin(brand.variants.{name}, ' ')"); do
  wide=$(q "#strings.listJoin(brand.variants.{wide == true ? name : ''}, ' ')" | tr ' ' '\n' | grep -qx "$name" && echo yes || echo no)
  if [[ $wide == yes ]]; then
    for shape in rounded square; do
      base="$OUT/icon-$name-$shape"
      one "$name" "$shape" 1024 "$base.svg"
      one "$name" "$shape" 320 "$base-640x320.png"
      one "$name" "$shape" 640 "$base-1280x640.png"
      n=$((n + 3))
    done
  else
    for shape in $(q "#strings.listJoin(brand.shapes, ' ')"); do
      base="$OUT/icon-$name-$shape"
      one "$name" "$shape" 512 "$base.svg"
      one "$name" "$shape" 512 "$base.ico"
      for size in $(q "#strings.listJoin(brand.sizes, ' ')"); do
        one "$name" "$shape" $((size / 2)) "$base-$size.png"
      done
      n=$((n + 2 + $(q "brand.sizes.size()")))
    done
  fi
done
for name in $(q "#strings.listJoin(brand.badges, ' ')"); do
  printf '{"name": "%s"}' "$name" | th-tool process badge.svg.th "${VARS[@]}" --var-file pick=- -o "$OUT/badge-$name.svg" >/dev/null
done
th-tool process icons.svg.th "${VARS[@]}" -o "$OUT/icons.svg" >/dev/null
th-tool process matrix.svg.th "${VARS[@]}" -o "$OUT/matrix.svg" >/dev/null
th-tool process matrix.svg.th "${VARS[@]}" -o "$OUT/matrix.png" >/dev/null
th-tool process index.html.th "${VARS[@]}" -o "$OUT/index.html" >/dev/null
th-tool process README.md.th "${VARS[@]}" -o README.md >/dev/null
echo "$n icon files, icons.svg, matrix.svg, matrix.png and index.html in site/brand/; brand/README.md"
