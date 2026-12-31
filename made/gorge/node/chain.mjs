import { runSync } from "th-tool";

runSync(["eval", "--output", "chain.svg", `cu.chain()
  .span(28)
  .rise(0)
  .length(37)
  .look('chain')
  .scene('gorge')
  .links(9)
  .parabola()
  .svg()`]);
