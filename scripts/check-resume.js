// The resume and the links to it, checked in a finished build (the last step of scripts/build.sh):
//   node scripts/check-resume.js dist on|off
// on:  the link to the resume stands beside every link to the tips page and in the tips page itself, and the resume is there,
//      closed to search engines until docs/resume/resume.json says "live": true.
//      The author's email stands on the resume alone, in its text and not in its head.
// off: nothing of the resume is in the build: no page, no photo, no link, no name. A release stops here otherwise.
const fs = require('fs'), path = require('path');
const [dist, resume] = process.argv.slice(2);
const read = f => fs.readFileSync(path.join(dist, f), 'utf8');
const live = JSON.parse(fs.readFileSync(path.join(__dirname, '../docs/resume/resume.json'), 'utf8')).live === true;
const bad = [];
const files = fs.readdirSync(dist, { recursive: true }).filter(f => fs.statSync(path.join(dist, f)).isFile());
const pages = files.filter(f => f.endsWith('.html'));

if (resume === 'on') {
  for (const lang of ['en', 'ru']) {
    const page = `resume.${lang}.html`;
    if (!pages.includes(page)) { bad.push(`${page}: no such page`); continue; }
    const html = read(page);
    if (html.includes('<meta name="robots" content="noindex">') === live) bad.push(`${page}: noindex is for the time before the release`);
    for (const [, src] of html.matchAll(/<img [^>]*src="(resume\/[^"]+)"/g)) if (!files.includes(path.normalize(src))) bad.push(`${page}: no ${src}`);
  }
  const email = pages.includes('resume.en.html') && /href="mailto:([^"?]+)/.exec(read('resume.en.html'))?.[1];
  for (const f of email ? files.filter(f => /\.(html|js|json|xml|txt|webmanifest)$/.test(f)) : []) {
    const text = read(f), closed = /^resume\.\w+\.html$/.test(f) ? text.slice(0, text.indexOf('</head>')) : text;
    if (closed.includes(email)) bad.push(`${f}: the author's email belongs in the text of the resume only`);
  }
  for (const f of pages) {
    const html = read(f), asks = /href="[^"]*\btips\.\w+\.html|class="tip-form"/.test(html);
    if (asks && !/class="resume-link" href="resume\.\w+\.html"/.test(html)) bad.push(`${f}: asks for a tip without a link to the resume`);
  }
  if (files.includes('sitemap.xml') && read('sitemap.xml').includes('/resume.') !== live) bad.push('sitemap.xml: the resume belongs there only when it is live');
} else {
  for (const f of files) {
    if (/^resume\b/.test(f)) bad.push(`${f}: must not be in this build`);
    else if (/\.(html|js|json|xml|txt|webmanifest)$/.test(f) && /resume\.(en|ru)|class="resume-link"|Kurmanov|Курманов/.test(read(f))) bad.push(`${f}: names the resume or its author`);
  }
}
for (const m of bad) console.log('::error::' + m);
if (bad.length) process.exit(1);
console.log(`Resume: ${resume}, ${resume === 'on' ? (live ? 'live' : 'for the preview only') : 'nothing of it in this build'}.`);
