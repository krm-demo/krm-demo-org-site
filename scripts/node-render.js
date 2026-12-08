// node-render.js — draws the formulas and highlights the code of one article page for scripts/Article.java.
//   stdin:  {"math": [{tex, display}], "code": [{lang, text}]}
//   stdout: {"math": [html] (null when the "katex" package is missing: the browser draws them then),
//            "code": [html, or null for no language, an unknown one, or no "highlight.js" package]}
// Exit code 1: a formula could not be parsed; the message names it.
// The packages come from scripts/install-build-deps.sh (./node_modules, git-ignored).
function optional(name) {
  try {
    return require(name);
  } catch (e) {
    return null;
  }
}
const katex = optional('katex');
const hljs = optional('highlight.js/lib/common');

let input = '';
process.stdin.setEncoding('utf8');
process.stdin.on('data', (chunk) => { input += chunk; });
process.stdin.on('end', () => {
  const req = JSON.parse(input);
  const out = { math: null, code: [] };
  if (katex) {
    out.math = [];
    for (const item of req.math || []) {
      try {
        out.math.push(katex.renderToString(item.tex, { displayMode: item.display, throwOnError: true }));
      } catch (e) {
        console.error(e.message + '\n  in: ' + item.tex);
        process.exit(1);
      }
    }
  }
  for (const item of req.code || []) {
    const ok = hljs && item.lang && hljs.getLanguage(item.lang);
    out.code.push(ok ? hljs.highlight(item.text, { language: item.lang, ignoreIllegals: true }).value : null);
  }
  process.stdout.write(JSON.stringify(out));
});
