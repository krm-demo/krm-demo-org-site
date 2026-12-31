// Fingerprinted names: a changed picture, script or style gets a new name, so an old copy of it can't be shown by a new
// page. The last step of scripts/build.sh:
//
//   node scripts/fingerprint.js dist [https://krm-demo.org/]
//
// - Whatever a page loads from the site (<img>, <script>, <video>, stylesheets, their fonts, the files named in scripts) gets
//   a second copy named by its content, x.svg → x.3fa9c1d2.svg, and the page asks for that one. The copy never changes, so a
//   browser may keep it for a year.
// - The plain name x.svg stays beside it, for everybody who already has its address: links to a file (<a href>), other sites,
//   GitHub, the pictures of link previews. Absolute addresses, the icons, the manifest, the header kit's demo page and
//   the catalogue brand/ are left as they are.
// - new-version.js gets data-build: build-site.json of this very build, so a page knows which build it is.
// - With the address of the live site, the copies that its pages use, and this build no longer does, are taken over for two
//   weeks: a page opened before the release may still ask for them. fingerprints.json is the list: null, a copy in use, or
//   since when it is not.
// Names in docs/ and site/ stay plain; only dist/ changes. A file named in a script must be written whole ('sphere-96.png').
const fs = require('fs'), path = require('path'), crypto = require('crypto');
const [dist, live] = process.argv.slice(2);
const KEEP_DAYS = 14, LIST = 'fingerprints.json';
const TYPES = 'css|js|json|txt|svg|png|jpe?g|gif|webp|mp4|webm|woff2?';
const HASHED = new RegExp(`\\.([0-9a-f]{8})\\.(?:${TYPES})$`);
const file = name => path.join(dist, name);
const hash = data => crypto.createHash('sha256').update(data).digest('hex').slice(0, 8);

const made = new Map();   // plain name → fingerprinted name, both from the root of the site
/** The fingerprinted name of a file, made with those of the files it names itself; null when it has to stay plain. */
function fingerprint(name) {
  if (made.has(name)) return made.get(name);
  if (/^(icons\/|build-site\.json$|manifest\.json$|\.\.)/.test(name) || HASHED.test(name) || !fs.existsSync(file(name))) return null;
  made.set(name, null);   // a file that names itself keeps that name
  let data = fs.readFileSync(file(name));
  if (/\.css$/.test(name)) data = Buffer.from(inStyle(data.toString(), name));
  if (/\.js(on)?$/.test(name)) data = Buffer.from(inScript(data.toString(), name));
  const own = name.replace(/(\.\w+)$/, `.${hash(data)}$1`);
  fs.writeFileSync(file(own), data);
  made.set(name, own);
  return own;
}
/** An address as it stands in a file, with the fingerprinted name; the same one when it leads nowhere on the site. */
function renamed(url, from) {
  const [, name, rest] = url.match(/^([^?#]*)(.*)$/s);
  if (!new RegExp(`\\.(?:${TYPES})$`).test(name) || /^([a-z]+:|\/)/i.test(name)) return url;
  const own = fingerprint(path.posix.join(path.posix.dirname(from), decodeURI(name)));
  return own ? name.slice(0, name.length - path.posix.basename(name).length) + path.posix.basename(own) + rest : url;
}
const inStyle = (css, from) => css.replace(/url\((["']?)([^"')]+)\1\)/g, (m, q, url) => `url(${q}${renamed(url, from)}${q})`);
/** Whole names in quotes, read from the place of the script or, as pages in the root do, from the root. */
const inScript = (js, from) => js.replace(new RegExp(`(["'])([\\w./-]+\\.(?:${TYPES}))\\1`, 'g'), (m, q, url) => {
  const own = renamed(url, from);
  return q + (own === url ? renamed(url, 'index.html') : own) + q;
});
const LOADED = /^(src|poster|srcset|data|data-points)$/;
function inPage(html, from, build) {
  return html
    .replace(/(<script\b(?![^>]*(?:\ssrc=|ld\+json))[^>]*>)([\s\S]*?)(<\/script>)/g, (m, a, js, b) => a + inScript(js, from) + b)
    .replace(/(<style\b[^>]*>)([\s\S]*?)(<\/style>)/g, (m, a, css, b) => a + inStyle(css, from) + b)
    .replace(/<(img|script|video|source|link|embed|object|div)\b[^>]*>/g, (tag, kind) => {
      if (kind === 'link' && !/\srel="(stylesheet|preload)"/.test(tag)) return tag;
      const stamp = kind === 'script' && /\ssrc="[^"]*\bnew-version\.js"/.test(tag);
      tag = tag.replace(/(\s)([\w-]+)="([^"]*)"/g, (m, space, key, url) =>
        LOADED.test(key) || (kind === 'link' && key === 'href') ? `${space}${key}="${renamed(url, from)}"` : m);
      return stamp ? tag.replace(/>$/, ` data-build='${build}'>`) : tag;
    });
}

/** All files under a folder of dist/, by their names from the root. */
const files = (dir = '') => fs.readdirSync(file(dir), { withFileTypes: true }).flatMap(e => {
  const name = path.posix.join(dir, e.name);
  return e.isDirectory() ? files(name) : [name];
});

async function get(url) {
  for (let left = 3; ; left--) {
    try {
      const r = await fetch(url, { signal: AbortSignal.timeout(60000) });
      if (r.ok) return Buffer.from(await r.arrayBuffer());
      if (r.status === 404 || r.status === 403) return null;
      throw new Error(`HTTP ${r.status}`);
    } catch (e) { if (left <= 1) throw e; }
  }
}

/** The copies of the versions before: from the live site into dist/. Not reaching it is no reason to fail a build. */
async function takeOver(list, now) {
  let before;
  try { before = JSON.parse(await get(live + LIST) || '{}'); } catch (e) { return console.log(`::warning::${live + LIST}: ${e.message}; no old copies are kept`); }
  const old = Object.entries(before).filter(([name]) => HASHED.test(name) && !name.split('/').includes('..') && !(name in list))
    .filter(([name]) => !name.startsWith('resume/'))   // a photo taken out of the resume is gone with the next build
    .map(([name, since]) => [name, since || now]).filter(([, since]) => Date.parse(now) - Date.parse(since) < KEEP_DAYS * 864e5);
  await Promise.all(Array.from({ length: 8 }, async () => {
    for (let next; (next = old.pop());) {
      const [name, since] = next;
      const data = await get(live + name).catch(() => null);
      if (!data || hash(data) !== name.match(HASHED)[1]) { console.log(`::warning::${name}: not on the live site as expected, left out`); continue; }
      // a build without the resume (scripts/build.sh) keeps no list or script that names it, as check-resume.js asks
      if (process.env.RESUME === 'off' && /\.(js|json|txt)$/.test(name) && /\bresume\.(en|ru)\b|resume-link/.test(data)) continue;
      fs.mkdirSync(path.dirname(file(name)), { recursive: true });
      fs.writeFileSync(file(name), data);
      list[name] = since;
    }
  }));
}

(async () => {
  const info = JSON.parse(fs.readFileSync(file('build-site.json'), 'utf8'));
  const build = JSON.stringify(info).replace(/&/g, '&amp;').replace(/'/g, '&#39;').replace(/</g, '&lt;');
  const pages = files().filter(n => n.endsWith('.html') && !/^(kit|brand)\//.test(n));
  for (const page of pages) fs.writeFileSync(file(page), inPage(fs.readFileSync(file(page), 'utf8'), page, build));
  const list = Object.fromEntries([...made.values()].filter(Boolean).sort().map(name => [name, null]));
  const current = Object.keys(list).length;
  if (live) await takeOver(list, info.built_at);
  fs.writeFileSync(file(LIST), JSON.stringify(list, null, 1) + '\n');
  console.log(`Fingerprints: ${current} files in ${pages.length} pages, ${Object.keys(list).length - current} of earlier versions kept.`);
})();
