import { runSync } from "th-tool";

runSync(["eval", "--output", "bridge.svg", `cu.suspension()
  .span(1360)
  .sag(100)
  .parabola()
  .svg()`]);
