#!/usr/bin/env bash
# Installs the Node packages scripts/build.sh needs (scripts/node-render.js):
#   katex         the formulas, drawn at build time; also the source of the stylesheet and fonts
#   highlight.js  the code, highlighted at build time
# The rest is Java and th-tool (scripts/th-tool.sh). No Python.
# Both workflows run this before the build. Run it once on your own machine before "scripts/build.sh local".
set -euo pipefail
cd "$(dirname "$0")/.."

# Installed into ./node_modules (git-ignored); no package.json is kept in the repository.
npm install --no-save --no-package-lock --no-audit --no-fund --silent katex@0.16.47 highlight.js@11.11.1
