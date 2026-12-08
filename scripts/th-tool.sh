#!/usr/bin/env bash
# Runs th-tool (https://github.com/krm-demo/core-utils) with the site's own template utilities:
#   scripts/Home.java -> cu.home (the lists of the home page, the sitemap)
#   scripts/Article.java -> cu.article (the article pages, site/article.html)
#
#   usage: scripts/th-tool.sh <th-tool arguments>      e.g. process site/index.html --output dist/index.html
#
# th-tool is taken from $TH_TOOL_HOME (an installed distribution with lib/*.jar), or built with Gradle from the
# core-utils sources in $CORE_UTILS_DIR (default: ../core-utils, a clone next to this repository). Needs Java 25.
set -euo pipefail
cd "$(dirname "$0")/.."

if [ -z "${TH_TOOL_HOME:-}" ]; then
  CORE_UTILS_DIR="${CORE_UTILS_DIR:-../core-utils}"
  if [ ! -x "$CORE_UTILS_DIR/gradlew" ]; then
    echo "th-tool: clone https://github.com/krm-demo/core-utils into $CORE_UTILS_DIR or set TH_TOOL_HOME" >&2
    exit 1
  fi
  (cd "$CORE_UTILS_DIR" && ./gradlew -q :th-tool:installDist)
  TH_TOOL_HOME="$CORE_UTILS_DIR/th-tool/build/install/th-tool"
fi

mkdir -p build/cu
javac -nowarn -d build/cu -cp "$TH_TOOL_HOME/lib/*" scripts/Home.java scripts/Article.java
exec java -cp "build/cu:$TH_TOOL_HOME/lib/*" org.krmdemo.thtool.ThymeleafTool --cu home=Home --cu article=Article "$@"
