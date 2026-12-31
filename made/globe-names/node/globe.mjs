import { runSync } from "th-tool";

runSync(["eval", "--output", "globe.svg", `cu.globe()
  .place('Xi\\047an', 10, 20)
  .place('L\\u2019Aquila 7', -10, 20)
  .place('X', 40, 20)
  .place('new Москва \\ud83c\\udf0d', -40, 20)
  .center(0, 31)
  .transparent(0.5)
  .tropics()
  .rollingTube()
  .spin()`]);
