import { evaluateSync } from "th-tool";

console.log(evaluateSync(`cu.steiner({{0, 0}, {1.5, 0}, {-0.404776, 0.322593}})`).text);
