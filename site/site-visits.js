// site-visits.js — the second line of the footer: "Site visits: 12 today · 80 last 7 days · 310 last 30 days · 1 204 all time".
// The numbers come from the shared visits API (https://github.com/krm-demo/ai-sites-visits): /stats answers with the
// daily rows of the site the page comes from (its Origin), so the same script shows nothing on the preview, which is
// not counted. Page views are sent by visits.js, loaded next to this script. English or Russian, after <html lang>.
// "Site visits" opens visits.html, the details by article, place, device and version.
(function () {
  var API = 'https://visits.krm-demo.org/stats?days=92';
  var L = {
    en: { visits: 'Site visits', today: 'today', week: 'last 7 days', month: 'last 30 days', all: 'all time', d92: 'last 92 days' },
    ru: { visits: 'Посещения сайта', today: 'сегодня', week: 'за 7 дней', month: 'за 30 дней', all: 'за всё время', d92: 'за 92 дня' }
  };
  var data = null;

  function dayOffset(today, day) {                      // whole days between two yyyy-mm-dd dates
    return Math.round((Date.parse(today) - Date.parse(day)) / 86400000);
  }

  // The line is there at once with its link, so the visits page is always one click away; the numbers follow
  // when the API answers (a blocker of "visits" addresses leaves the link alone).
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
    var html = '<a href="visits.html">' + t.visits + '</a>';
    if (data && data.rows) {
      var sum = [0, 0, 0, 0], oldest = 0;
      data.rows.forEach(function (r) {
        var age = dayOffset(data.today, r.day);
        oldest = Math.max(oldest, age);
        if (age < 1) sum[0] += r.n;
        if (age < 7) sum[1] += r.n;
        if (age < 30) sum[2] += r.n;
        sum[3] += r.n;
      });
      var num = function (n) { return n.toLocaleString(lang); };
      var item = function (n, label) { return '<span class="foot-stat"><b>' + num(n) + '</b> ' + label + '</span>'; };
      // The API keeps 92 days per answer; while the counter is younger than that, those days are all of its history.
      html += ': ' + [item(sum[0], t.today), item(sum[1], t.week), item(sum[2], t.month),
        item(sum[3], oldest < 91 ? t.all : t.d92)].join(' · ');
    }
    el.innerHTML = html;
  }

  render();
  fetch(API, { credentials: 'omit' })
    .then(function (r) { return r.ok ? r.json() : null; })
    .then(function (d) { data = d; render(); }, function () {});
  document.addEventListener('krm:lang', render);
})();
