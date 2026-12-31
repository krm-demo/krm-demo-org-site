import { evaluateSync } from "th-tool";

console.log(evaluateSync(`cu.steiner({{0, 0}, {5, 0}, {3.2, 2.4}})`).text);
