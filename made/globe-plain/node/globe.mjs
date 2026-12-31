import { runSync } from "th-tool";

runSync(["eval", "--output", "globe.svg", `cu.globe()
  .place('Осло', 59.91, 10.75)
  .place('Honolulu', 21.31, -157.86)
  .center(37, -134)
  .transparent(0.5)
  .tropics()
  .rollingTube()
  .spin()`]);
