import { runSync } from "th-tool";

runSync(["eval", "--output", "bridge.svg", `cu.suspension()
  .span(560)
  .sag(520)
  .svg()`]);
