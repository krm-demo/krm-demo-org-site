import { runSync } from "th-tool";

runSync(["eval", "--output", "chain.svg", `cu.chain()
  .span(28)
  .rise(10)
  .length(29.75)
  .look('chain')
  .scene('gorge')
  .links(41)
  .svg()`]);
