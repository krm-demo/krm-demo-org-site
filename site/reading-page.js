// reading-page.js — the report "Where readers linger" (reading.html): how long each section of a page was on the screen,
// next to the time its text needs.
//   the times:     ready files of the visits service (https://github.com/krm-demo/ai-sites-visits), counted once an hour:
//                  /ready/<site>/reading-<days>.json {counted, least, pages: [{page, lang, key, opens, median, sections: [{i, reached, median}], links}]}
//   the sections:  reading-pages.json, made by the build (scripts/reading-pages.js)
// Another page may draw its own copy of the times: <script src="reading-page.js" data-times="folder/" data-pages="reading-pages.json">.
(function () {
  var script = document.currentScript;
  var TIMES = script.getAttribute('data-times') || 'https://visits.krm-demo.org/ready/' + location.hostname.replace(/^www\./, '') + '/';
  var PAGES = script.getAttribute('data-pages') || 'reading-pages.json';
  var SITE = script.getAttribute('data-site') || '';           // where the pages are, when the report is not on their site
  var LINGER = 1.3, SHORT = 10;                                // from 1.3 times the expected time; sections under 10 s are too short to tell
  var TEXT = {
    en: { opens: 'openings with a reader', median: 'reading time, median', end: 'reached the last section', reached: 'reached',
          linger: 'readers linger', usual: 'as usual', expected: 'expected from the length of the text', longer: 'readers linger: {x} times the expected time',
          top: 'Beginning', few: 'fewer than {n} readers', nothing: 'No section holds its readers longer than its text needs yet.',
          counted: 'Counted {t}, once an hour.', fresh: 'Counted {t}.', older: 'The sections have changed since; the times are of an earlier version.',
          letter: 'A letter to the author', home: 'Home page', page: 'Page', openings: 'Openings', time: 'Median' },
    ru: { opens: 'открытий с чтением', median: 'время чтения, медиана', end: 'дошли до последнего раздела', reached: 'дошли',
          linger: 'залипают', usual: 'как обычно', expected: 'ожидаемое время по длине текста', longer: 'залипают: в {x} раза дольше ожидаемого',
          top: 'Начало', few: 'меньше {n} читателей', nothing: 'Пока ни один раздел не держит читателей дольше, чем нужно на его текст.',
          counted: 'Подсчитано {t}, обновляется раз в час.', fresh: 'Подсчитано {t}.', older: 'Разделы с тех пор изменились: времена относятся к прежней версии.',
          letter: 'Письмо автору', home: 'Главная страница', page: 'Страница', openings: 'Открытий', time: 'Медиана' }
  };
  var state = { days: 30, page: null }, cache = {}, known = {};

  function $(id) { return document.getElementById(id); }
  function lang() { return (document.documentElement.lang || 'en').slice(0, 2) === 'ru' ? 'ru' : 'en'; }
  function t() { return TEXT[lang()]; }
  function esc(s) { return String(s).replace(/[&<>"]/g, function (c) { return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]; }); }
  function num(n, digits) { return Number(n).toLocaleString(lang(), { minimumFractionDigits: digits || 0, maximumFractionDigits: digits || 0 }); }
  function clock(s) { return Math.floor(s / 60) + ':' + ('0' + s % 60).slice(-2); }
  function percent(part, whole) { return num(Math.min(100, Math.round(100 * part / whole))) + '%'; }

  /** One report per page: of several lists of sections the one of today's page, else the most read. */
  function reports(data) {
    var best = {};
    (data.pages || []).forEach(function (p) {
      var id = p.page + '|' + p.lang, page = known[p.page];
      p.current = !!page && page.key === p.key;
      var before = best[id];
      if (!before || (p.current && !before.current) || (p.current === before.current && p.opens > before.opens)) best[id] = p;
    });
    var perPage = {};
    Object.keys(best).forEach(function (id) { var p = best[id].page; perPage[p] = (perPage[p] || 0) + 1; });
    return Object.keys(best).map(function (id) {
      var p = best[id], page = known[p.page];
      return { id: id, page: p.page, opens: p.opens, median: p.median, links: p.links || [], current: p.current,
        title: name(p.page) + (perPage[p.page] > 1 || /\.(ru|en)\.html$/.test(p.page) ? ' · ' + p.lang.toUpperCase() : ''),
        sections: (p.sections || []).map(function (s) {
          var of = p.current ? page.sections[s.i] : null;
          var expected = of ? of.expected : null;
          return { title: s.i === 0 ? t().top : of ? of[lang()] : '№ ' + s.i, reached: s.reached, median: s.median, expected: expected,
            last: p.current && s.i === page.sections.length - 1,
            longer: s.median != null && expected >= SHORT && s.median >= LINGER * expected ? s.median / expected : null };
        }) };
    }).sort(function (a, b) { return b.opens - a.opens || (a.id < b.id ? -1 : 1); });
  }

  function name(path) {
    if (path === '/') return t().home;
    if (path === 'mailto') return t().letter;
    var page = known[path];
    return page && page.title && page.title[lang()] || path;
  }

  function card(value, label) { return '<div class="v-card"><b>' + value + '</b><span>' + label + '</span></div>'; }
  function longer(s) { return '<em class="r-longer">' + t().longer.replace('{x}', num(s.longer, 1)) + '</em>'; }

  function drawPage(report, least) {
    var few = t().few.replace('{n}', least);
    var end = report.sections.filter(function (s) { return s.last; })[0];
    $('r-title').innerHTML = '<a href="' + esc(SITE + (report.page.slice(1) || './')) + '">' + esc(report.title) + '</a>';
    $('r-cards').innerHTML = card(num(report.opens), t().opens) +
      card(report.median == null ? '—' : clock(report.median), report.median == null ? few : t().median) +
      (end && end.reached != null ? card(percent(end.reached, report.opens), t().end) : '');
    $('r-older').hidden = report.current || !known[report.page];
    $('r-older').textContent = t().older;
    var most = Math.max.apply(null, report.sections.map(function (s) { return Math.max(s.median || 0, s.expected || 0); }).concat([1]));
    var width = function (s) { return (100 * s / most).toFixed(1) + '%'; };
    $('r-legend').innerHTML = '<span><i class="r-bar r-linger"></i>' + t().linger + '</span><span><i class="r-bar"></i>' + t().usual +
      '</span><span><i class="r-mark"></i>' + t().expected + '</span>';
    $('r-sections').innerHTML = report.sections.map(function (s) {
      var told = s.median == null ? few : clock(s.median) + ' · ' + t().reached + ' ' + percent(s.reached, report.opens);
      return '<li' + (s.longer ? ' class="r-linger"' : '') + '><span class="r-name">' + esc(s.title) + '</span><span class="r-told">' + told + '</span>' +
        '<span class="r-track">' + (s.median == null ? '' : '<i class="r-bar" style="width:' + width(s.median) + '"></i>') +
        (s.expected == null ? '' : '<i class="r-mark" style="left:' + width(s.expected) + '" title="' + t().expected + ': ' + clock(s.expected) + '"></i>') + '</span>' +
        (s.longer ? longer(s) : '') + '</li>';
    }).join('');
    $('r-links').hidden = !report.links.length;
    $('r-links-list').innerHTML = report.links.map(function (l) {
      return '<tr><td>' + esc(name(l[0])) + '</td><td>' + num(l[1]) + '</td></tr>';
    }).join('');
  }

  function render(data) {
    var all = data ? reports(data) : [];
    $('r-empty').hidden = all.length > 0;
    $('r-report').hidden = !all.length;
    $('r-counted').textContent = data && data.counted ? (script.hasAttribute('data-times') ? t().fresh : t().counted)
      .replace('{t}', new Date(data.counted).toLocaleString(lang(), { day: 'numeric', month: 'long', hour: '2-digit', minute: '2-digit' })) : '';
    if (!all.length) return;
    var top = [];
    all.forEach(function (r) { r.sections.forEach(function (s) { if (s.longer) top.push({ r: r, s: s }); }); });
    top.sort(function (a, b) { return b.s.longer - a.s.longer; });
    $('r-top').innerHTML = top.length ? top.slice(0, 7).map(function (x) {
      return '<li><b>' + esc(x.s.title) + '</b> <a href="#' + esc(encodeURI(x.r.id)) + '">' + esc(x.r.title) + '</a><br>' + longer(x.s) + '</li>';
    }).join('') : '<li class="v-none">' + t().nothing + '</li>';

    var chosen = all.filter(function (r) { return r.id === state.page; })[0] || all[0];
    var most = all[0].opens || 1;
    $('r-pages').innerHTML = '<tr><th>' + t().page + '</th><th class="v-bar"></th><th>' + t().openings + '</th><th>' + t().time + '</th></tr>' + all.map(function (r) {
      return '<tr' + (r === chosen ? ' class="v-on"' : '') + '><td><a href="#' + esc(encodeURI(r.id)) + '">' + esc(r.title) + '</a></td><td class="v-bar"><i style="width:' +
        Math.max(2, Math.round(100 * r.opens / most)) + '%"></i></td><td>' + num(r.opens) + '</td><td>' + (r.median == null ? '—' : clock(r.median)) + '</td></tr>';
    }).join('');
    drawPage(chosen, data.least);
  }

  function json(url) { return fetch(url, { credentials: script.hasAttribute('data-times') ? 'same-origin' : 'omit' }).then(function (r) { return r.ok ? r.json() : null; }); }

  function load() {
    var days = state.days;
    if (days in cache) return render(cache[days]);
    json(TIMES + 'reading-' + days + '.json').catch(function () { return null; }).then(function (data) {
      cache[days] = data;
      if (days === state.days) render(data);
    });
  }

  // reading.html#/fft.ru.html|ru: the report of one page
  function chosen() { try { return decodeURI(location.hash.slice(1)) || null; } catch (e) { return null; } }
  window.addEventListener('hashchange', function () {
    if (location.hash.charAt(1) !== '/') return;
    if (script.hasAttribute('data-times')) setInterval(function () { if (!document.hidden) { cache = {}; load(); } }, 60000);   // fresh numbers
  state.page = chosen();
    load();
    $('r-page').scrollIntoView();
  });
  document.addEventListener('click', function (e) {
    var chip = e.target.closest('.v-controls .chip');
    if (!chip) return;
    state.days = Number(chip.getAttribute('data-days'));
    document.querySelectorAll('.v-controls .chip').forEach(function (c) { c.setAttribute('aria-pressed', String(c === chip)); });
    load();
  });
  document.addEventListener('krm:lang', function () { if (state.days in cache) render(cache[state.days]); });
  // after a reload by new-version.js the same days are chosen; the page is in the address
  window.krmState = {
    save: function () { return { days: state.days }; },
    restore: function (s) { document.querySelector('.v-controls .chip[data-days="' + s.days + '"]').click(); }
  };
  state.page = chosen();
  json(PAGES).then(function (p) { known = p || {}; }, function () {}).then(load);
})();
