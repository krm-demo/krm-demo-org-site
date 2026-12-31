// site-visits.js — the second line of the footer: "Site visits: 12 today · 80 last 7 days · 310 last 30 days · 1 204 all time".
// The numbers are a ready file of the shared visits service (https://github.com/krm-demo/ai-sites-visits), counted once an
// hour: a page never waits for them, and many readers cost the service nothing. The preview shows the same numbers. Page
// views are sent by visits.js, loaded next to this script. English or Russian, after <html lang>.
// "Site visits" opens visits.html, the details by article, place, device and version; the last link reading.html.
(function () {
  var TOTALS = 'https://visits.krm-demo.org/ready/krm-demo.org/totals.json';   // on the preview too: it has no readers of its own
  var L = {
    en: { visits: 'Site visits', today: 'today', week: 'last 7 days', month: 'last 30 days', all: 'all time', linger: 'where readers linger', counted: 'Counted once an hour, last at ' },
    ru: { visits: 'Посещения сайта', today: 'сегодня', week: 'за 7 дней', month: 'за 30 дней', all: 'за всё время', linger: 'где залипают', counted: 'Считается раз в час, последний раз в ' }
  };
  var data = null;

  // The line is there at once with its links, so the visits page is always one click away; the numbers follow
  // when the file comes (a blocker of "visits" addresses leaves the links alone).
  function render() {
    var foot = document.querySelector('.site-foot .wrap');
    if (!foot) return;
    var lang = (document.documentElement.lang || 'en').slice(0, 2);
    var t = L[lang] || L.en;
    var el = document.getElementById('site-visits');
    if (!el) {
      el = document.createElement('div');
      el.id = 'site-visits';
      foot.insertBefore(el, foot.querySelector('.site-built'));   // the line about core-utils stays last
    }
    var html = '<a href="visits.html">' + t.visits + '</a>', v = data && data.views;
    if (v) {
      var item = function (n, label) { return '<span class="foot-stat"><b>' + n.toLocaleString(lang) + '</b> ' + label + '</span>'; };
      html += ': ' + [item(v.today, t.today), item(v.days7, t.week), item(v.days30, t.month), item(v.all, t.all)].join(' · ');
      el.title = t.counted + new Date(data.counted).toLocaleTimeString(lang, { hour: '2-digit', minute: '2-digit' });
    }
    el.innerHTML = html + ' · <a href="reading.html">' + t.linger + '</a>';
  }

  render();
  fetch(TOTALS, { credentials: 'omit' })
    .then(function (r) { return r.ok ? r.json() : null; })
    .then(function (d) { data = d; render(); }, function () {});
  document.addEventListener('krm:lang', render);
})();
