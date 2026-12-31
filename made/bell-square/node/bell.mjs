import { runSync } from "th-tool";

runSync(["eval", "--output", "bell.svg", `cu.surface('e^(-(x^2+y^2)/2)')
  .square(-3, 3)
  .spin()`]);
