import { runSync } from "th-tool";

runSync(["eval", "--output", "globe.svg", `cu.globe()
  .place('\\047\\042\\140\\073 touch PWNED\\073 \\044(touch PWNED) \\134 \\044\\1731+1\\175 \\137\\137\\044\\1731+1\\175\\137\\137 \\042\\042\\042 \\045PATH\\045 \\041x \\074/b\\076', 10, 20)
  .center(10, 31)
  .transparent(0.5)
  .tropics()
  .rollingTube()
  .spin()`]);
