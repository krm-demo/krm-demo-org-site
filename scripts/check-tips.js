// The way back from the tips page, checked in a finished build (workflow "Check"):   node scripts/check-tips.js dist
// Every tip line names its page (?from=), and the tips page knows where to lead back to (data-back, tipBack() in
// scripts/Article.java): a site of krm-demo.org, or a page of this build (an article: its tip line, where the reader left it).
const fs = require('fs'), path = require('path');
const dist = process.argv[2] || 'dist';
const read = f => fs.readFileSync(path.join(dist, f), 'utf8');
const plain = s => s.replace(/&quot;|&#34;/g, '"').replace(/&#39;/g, "'").replace(/&lt;/g, '<').replace(/&gt;/g, '>').replace(/&amp;/g, '&');
const fail = m => { console.log('::error::' + m); process.exitCode = 1; };

const known = {};
for (const lang of ['en', 'ru']) {
  const found = read(`tips.${lang}.html`).match(/ data-back="([^"]*)"/);
  const back = found ? JSON.parse(plain(found[1])) : {};
  if (!found) fail(`tips.${lang}.html: no data-back`);
  for (const [from, page] of Object.entries(back)) {
    known[from] = true;
    for (const [l, [href, text]] of Object.entries(page)) {
      if (!text) fail(`${from}: no name in ${l}`);
      if (/^https:\/\/[a-z]+\.krm-demo\.org\/$/.test(href)) continue;
      const [file, id] = href.split('#');
      if (!fs.existsSync(path.join(dist, file)) || (id && !read(file).includes(`id="${id}"`))) {
        fail(`${from}: nothing at ${href}`);
      }
    }
  }
}
for (const f of fs.readdirSync(dist).filter(x => x.endsWith('.html') && !x.startsWith('tips.'))) {
  const html = read(f), from = html.match(/class="tip-line"[^>]*><a href="tips\.\w+\.html\?from=([^"]+)"/);
  if (html.includes(' data-back=')) fail(`${f}: data-back belongs to the tips page only`);
  if (from && from[1] !== 'home' && !known[from[1]]) fail(`${f}: the tips page has no way back to "${from[1]}"`);
}
console.log('ways back:', Object.keys(known).join(', '));
