import { runSync } from "th-tool";

runSync(["eval", "--output", "cube.svg", `cu.space()
  .cube()
  .network()
  .spin()`]);
