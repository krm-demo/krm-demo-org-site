import { runSync } from "th-tool";

runSync(["eval", "--output", "globe.svg", `cu.globe()
  .place('Осло', 59.91, 10.75)
  .place('Нью-Йорк', 40.71, -74.01)
  .fromOrbit('2027-06-21T09:00')
  .transparent(0.5)
  .tropics()
  .rollingTube()
  .spin()`]);
