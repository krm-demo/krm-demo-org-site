// The sections of every page and how long it takes to read them, for the report "Where readers linger" (site/reading.html):
//
//   node scripts/reading-pages.js dist
//
// Reads the built pages that load reading.js (https://github.com/krm-demo/ai-sites-visits) and writes dist/reading-pages.json:
//   {"/fft.ru.html": {"key": "3fa9c1d2", "title": {"en": …, "ru": …}, "sections": [{"en": …, "ru": …, "expected": 74}, …]}}
// - The sections are those that reading.js finds in the browser: the headings of its data-sections, after a "top" without a
//   heading. "key" is its key of that list, so the times of an older set of sections are not taken for those of this one.
// - "expected" is in seconds: 180 words a minute, a formula on a line of its own as five words, ten seconds for a picture.
//   Folded text is not counted, only what stands on it.
const fs = require('fs'), path = require('path');
const [dist] = process.argv.slice(2);
const WORDS_A_SECOND = 180 / 60, FORMULA = 5 / WORDS_A_SECOND, PICTURE = 10;
const VOID = /^(area|base|br|col|embed|hr|img|input|link|meta|source|track|wbr)$/;
const ENTITIES = { amp: '&', lt: '<', gt: '>', quot: '"', apos: "'", nbsp: ' ', mdash: '—', ndash: '–', hellip: '…', laquo: '«', raquo: '»', minus: '−' };

const plain = text => text.replace(/&(#x[0-9a-f]+|#\d+|\w+);/gi, (m, e) => e[0] !== '#' ? ENTITIES[e] ?? m
  : String.fromCodePoint(/^#x/i.test(e) ? parseInt(e.slice(2), 16) : +e.slice(1)));
const words = text => (text.match(/[\p{L}\p{N}]+(?:[-'’.,][\p{L}\p{N}]+)*/gu) || []).length;

/** The key of a list of sections, as in reading.js (FNV-1a). */
function keyOf(ids) {
  let h = 0x811c9dc5;
  for (const c of ids.join(',')) { h ^= c.charCodeAt(0); h = Math.imul(h, 0x01000193); }
  return (h >>> 0).toString(16).padStart(8, '0');
}

/** The words of a heading in both languages: data-ru-text holds the Russian ones of a page whose texts switch in place. */
function heading(tag, inner) {
  const text = plain(inner.replace(/<a class="anchor"[\s\S]*?<\/a>/g, '').replace(/<annotation[\s\S]*?<\/annotation>/g, '')
    .replace(/<span class="katex-html"[\s\S]*$/, '').replace(/<[^>]*>/g, '')).replace(/\s+/g, ' ').trim();
  const ru = (tag + inner).match(/\sdata-ru-text="([^"]*)"/), en = tag.match(/\sdata-en-text="([^"]*)"/);
  return { en: en ? plain(en[1]) : text, ru: ru ? plain(ru[1]) : text };
}

function report(html) {
  const script = html.match(/<script\b[^>]*\/reading\.js"[^>]*>/);
  if (!script) return null;
  const inArticle = /data-sections="\.article-body h2\[id\]"/.test(script[0]);
  const title = html.match(/(<h1\b[^>]*>)([\s\S]*?)<\/h1>/);
  const main = html.slice(html.search(/<main\b/), html.indexOf('</main>')).replace(/<!--[\s\S]*?-->/g, '');
  const ids = ['top'], sections = [{ en: '', ru: '', expected: 0 }], open = [];
  const now = () => sections[sections.length - 1];
  const hidden = () => open.some(e => e.skip) || open.some((e, i) => e.name === 'details' && !e.open && open[i + 1]?.name !== 'summary');
  for (const m of main.matchAll(/<(\/?)([a-zA-Z][\w-]*)\b([^>]*)>|([^<]+)/g)) {
    const [whole, close, tagName, attributes, text] = m;
    if (text !== undefined) {
      if (!hidden()) now().expected += words(plain(text)) / WORDS_A_SECOND;
      continue;
    }
    const name = tagName.toLowerCase();
    if (close) {
      const at = open.map(e => e.name).lastIndexOf(name);
      if (at >= 0) open.length = at;
      continue;
    }
    const kind = (attributes.match(/\sclass="([^"]*)"/) || [, ''])[1].split(' ');
    const shown = !hidden();
    const id = attributes.match(/\sid="([^"]*)"/);
    if (name === 'h2' && id && (!inArticle || open.some(e => e.body)) && ids.length < 60) {
      ids.push(plain(id[1]));
      sections.push({ ...heading(whole, main.slice(m.index + whole.length, main.indexOf('</h2>', m.index))), expected: 0 });
    }
    if (shown && /^(img|svg|video|iframe)$/.test(name) && !kind.some(k => /icon|glyph|anchor/.test(k))) now().expected += name === 'svg' && !/viewBox/.test(attributes) ? 0 : PICTURE;
    if (shown && kind.includes('katex-display')) now().expected += FORMULA;
    if (shown && kind.includes('katex') && !open.some(e => e.formula)) now().expected += 1 / WORDS_A_SECOND;
    if (VOID.test(name) || /\/$/.test(attributes)) continue;
    open.push({
      name, open: /\sopen\b/.test(attributes), body: kind.includes('article-body'), formula: kind.includes('katex-display'),
      skip: /^(script|style|svg|nav|template|video|iframe|button)$/.test(name) || kind.includes('katex') || kind.includes('katex-display') || /\shidden\b/.test(attributes)
    });
  }
  sections.forEach(s => { s.expected = Math.round(s.expected); });
  return { key: keyOf(ids), title: title ? heading(title[1], title[2]) : null, sections };
}

// The short titles of the articles, in both languages, are in the visits page (cu.home.pagesJson()); other pages have their <h1>.
const titles = JSON.parse(fs.readFileSync(path.join(dist, 'visits.html'), 'utf8').match(/id="v-pages-data"[^>]*>([\s\S]*?)<\/script>/)[1]);
const pages = {};
for (const name of fs.readdirSync(dist).filter(n => n.endsWith('.html')).sort()) {
  const page = report(fs.readFileSync(path.join(dist, name), 'utf8'));
  if (!page) continue;
  const address = name === 'index.html' ? '/' : '/' + name, { en, ru } = titles[address] || {};
  if (en) page.title = { en, ru };
  pages[address] = page;
}
if (!Object.keys(pages).length) throw new Error('no page loads reading.js');
fs.writeFileSync(path.join(dist, 'reading-pages.json'), JSON.stringify(pages) + '\n');
console.log(`Reading report: ${Object.keys(pages).length} pages, ${Object.values(pages).reduce((n, p) => n + p.sections.length, 0)} sections.`);
