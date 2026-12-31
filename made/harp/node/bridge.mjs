import { runSync } from "th-tool";

runSync(["eval", "--output", "bridge.svg", `cu.cableStayed()
  .span(1120)
  .stays('harp', 12)
  .svg()`]);
