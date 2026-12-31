// visits-page.js — the visits page (visits.html): one request to the shared visits API, drawn as cards, a chart by day,
// a table by article, a map of places and lists of devices, systems, browsers, languages and site versions.
// API: https://github.com/krm-demo/ai-sites-visits — GET /stats?days=N answers the daily rows of the site the page comes
// from (its Origin): {site, zone, today, days, rows: [{day, country, region, city, device, os, browser, lang, version, page, n, lat, lon}]}.
// The build adds the list of the site's pages and their titles (script#v-pages-data), so rows can be grouped by article.
(function () {
  var API = 'https://visits.krm-demo.org/stats';
  var TEXT = {
    en: { total: 'page views', today: 'today', countries: 'countries', cities: 'cities', articles: 'pages read',
          before: '(before pages were counted)', all: 'everyone', only: 'Only', clear: 'show everyone', views: 'views',
          rows: 'rows', none: '—' },
    ru: { total: 'просмотров', today: 'сегодня', countries: 'стран', cities: 'городов', articles: 'страниц прочитано',
          before: '(до учёта страниц)', all: 'все', only: 'Только', clear: 'показать всех', views: 'просмотров',
          rows: 'строк', none: '—' }
  };
  var pages = {};
  try { pages = JSON.parse(document.getElementById('v-pages-data').textContent || '{}'); } catch (e) {}
  var cache = {}, state = { days: 30, page: null };

  function lang() { return (document.documentElement.lang || 'en').slice(0, 2) === 'ru' ? 'ru' : 'en'; }
  function t() { return TEXT[lang()]; }
  function esc(s) { return String(s).replace(/[&<>"]/g, function (c) { return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]; }); }
  function num(n) { return Number(n).toLocaleString(lang()); }
  function $(id) { return document.getElementById(id); }

  // A page path as an article: its title in the current language, or the path itself.
  function article(path) {
    if (!path || path === '-') return { key: '-', title: t().before, href: null };
    var p = pages[path];
    return p ? { key: path, title: p[lang()] + (p.lang ? ' · ' + p.lang.toUpperCase() : ''), href: path.slice(1) || './' }
             : { key: path, title: path, href: null };
  }

  function group(rows, keyOf) {
    var m = {};
    rows.forEach(function (r) { var k = keyOf(r); m[k] = (m[k] || 0) + r.n; });
    return Object.keys(m).map(function (k) { return { key: k, n: m[k] }; })
      .sort(function (a, b) { return b.n - a.n || (a.key < b.key ? -1 : 1); });
  }

  function bars(items, label, limit) {
    if (!items.length) return '<p class="v-none">' + t().none + '</p>';
    var max = items[0].n;
    return '<ul class="v-bars">' + items.slice(0, limit || 12).map(function (it) {
      return '<li><span class="v-bar-label">' + label(it.key) + '</span><span class="v-bar"><i style="width:' +
        Math.max(2, Math.round(100 * it.n / max)) + '%"></i></span><b>' + num(it.n) + '</b></li>';
    }).join('') + '</ul>';
  }

  function flag(cc) {
    return /^[A-Z]{2}$/.test(cc) ? String.fromCodePoint.apply(null, cc.split('').map(function (c) { return 0x1F1A5 + c.charCodeAt(0); })) : '';
  }
  function country(cc) {
    try { return flag(cc) + ' ' + new Intl.DisplayNames([lang()], { type: 'region' }).of(cc); } catch (e) { return cc; }
  }

  function chart(rows, data) {
    var byDay = {};
    rows.forEach(function (r) { byDay[r.day] = (byDay[r.day] || 0) + r.n; });
    var days = [], end = Date.parse(data.today);
    for (var i = data.days - 1; i >= 0; i--) days.push(new Date(end - i * 86400000).toISOString().slice(0, 10));
    var max = Math.max.apply(null, days.map(function (d) { return byDay[d] || 0; }).concat([1]));
    var w = 100 / days.length;
    var svg = '<svg viewBox="0 0 100 40" preserveAspectRatio="none" role="img" aria-label="' + t().total + '">';
    days.forEach(function (d, i) {
      var h = 36 * (byDay[d] || 0) / max;
      svg += '<rect x="' + (i * w + w * 0.15).toFixed(2) + '" y="' + (38 - h).toFixed(2) + '" width="' + (w * 0.7).toFixed(2) +
        '" height="' + h.toFixed(2) + '" fill="var(--fig-a)"><title>' + d + ': ' + num(byDay[d] || 0) + '</title></rect>';
    });
    svg += '<line x1="0" y1="38" x2="100" y2="38" stroke="var(--fig-grid)" stroke-width="0.3"/></svg>';
    return svg + '<div class="v-axis"><span>' + days[0] + '</span><span>' + num(max) + ' max</span><span>' + days[days.length - 1] + '</span></div>';
  }

  // The map: OpenStreetMap tiles through Leaflet, one round pin per city with its number of views (sized by the
  // logarithm, so one big city does not hide the rest); a click shows the city, the country and the views.
  // Without Leaflet (its CDN blocked) the map shows the dots on a plain grid instead.
  var lmap = null, layer = null;
  function places(rows) {
    var cities = {};
    rows.forEach(function (r) {
      if (r.lat == null || r.lon == null) return;
      var k = r.country + '|' + r.city;
      var c = cities[k] || (cities[k] = { n: 0, lat: 0, lon: 0, city: r.city, country: r.country });
      c.n += r.n; c.lat += r.lat * r.n; c.lon += r.lon * r.n;
    });
    return Object.keys(cities).map(function (k) {
      var c = cities[k];
      return { n: c.n, lat: c.lat / c.n, lon: c.lon / c.n, name: (c.city !== '-' ? c.city + ', ' : '') + country(c.country) };
    });
  }
  function drawMap(rows) {
    var pts = places(rows);
    if (!window.L) {
      var svg = '<svg viewBox="0 0 360 180" role="img" aria-label="map">';
      for (var x = 0; x <= 360; x += 30) svg += '<line x1="' + x + '" y1="0" x2="' + x + '" y2="180" stroke="var(--fig-grid)" stroke-width="0.4"/>';
      for (var y = 0; y <= 180; y += 30) svg += '<line x1="0" y1="' + y + '" x2="360" y2="' + y + '" stroke="var(--fig-grid)" stroke-width="0.4"/>';
      pts.forEach(function (p) {
        svg += '<circle cx="' + (p.lon + 180).toFixed(2) + '" cy="' + (90 - p.lat).toFixed(2) + '" r="' + (1.5 + Math.sqrt(p.n)).toFixed(2) +
          '" fill="var(--fig-b)" fill-opacity="0.6"><title>' + esc(p.name) + ': ' + num(p.n) + '</title></circle>';
      });
      $('v-map').innerHTML = svg + '</svg>';
      return;
    }
    if (!lmap) {
      lmap = L.map('v-map', { scrollWheelZoom: false, worldCopyJump: true }).setView([45, 0], 2);
      // Credit line: Leaflet and OpenStreetMap as plain links, no icons.
      lmap.attributionControl.setPrefix('<a href="https://leafletjs.com">Leaflet</a>');
      L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
        maxZoom: 12, attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
      }).addTo(lmap);
    }
    if (layer) layer.remove();
    layer = L.layerGroup().addTo(lmap);
    var ll = pts.map(function (p) {
      var size = Math.round(28 + 8 * Math.log10(p.n));
      L.marker([p.lat, p.lon], {
        title: p.name,
        icon: L.divIcon({ className: 'v-pin', iconSize: [size, size], html: '<span>' + num(p.n) + '</span>' })
      }).bindPopup('<b>' + esc(p.name) + '</b><br>' + num(p.n) + ' ' + t().views).addTo(layer);
      return [p.lat, p.lon];
    });
    if (ll.length === 1) lmap.setView(ll[0], 6);
    else if (ll.length) lmap.fitBounds(ll, { padding: [40, 40], maxZoom: 7 });
  }

  function render(data) {
    if (!data || !data.today) {   // no answer (the preview is not counted): an empty period ending today
      data = { site: location.hostname, today: new Date().toISOString().slice(0, 10), days: state.days, rows: [] };
    }
    var all = data.rows || [];
    $('v-empty').hidden = all.length > 0;
    var rows = state.page ? all.filter(function (r) { return article(r.page).key === state.page; }) : all;
    var total = rows.reduce(function (s, r) { return s + r.n; }, 0);
    var today = rows.filter(function (r) { return r.day === data.today; }).reduce(function (s, r) { return s + r.n; }, 0);
    var card = function (n, label) { return '<div class="v-card"><b>' + num(n) + '</b><span>' + label + '</span></div>'; };
    var known = function (k) { return k && k !== '-'; };
    $('v-cards').innerHTML = card(total, t().total) + card(today, t().today) +
      card(group(rows, function (r) { return r.country; }).filter(function (g) { return known(g.key); }).length, t().countries) +
      card(group(rows, function (r) { return r.city + '|' + r.country; }).filter(function (g) { return known(g.key.split('|')[0]); }).length, t().cities) +
      card(group(rows, function (r) { return r.page; }).filter(function (g) { return known(g.key); }).length, t().articles);

    var f = $('v-filter');
    f.hidden = !state.page;
    if (state.page) f.innerHTML = t().only + ': <b>' + esc(article(state.page).title) + '</b> · <a href="#" id="v-clear">' + t().clear + '</a>';

    $('v-chart').innerHTML = chart(rows, data);

    var byPage = group(all, function (r) { return article(r.page).key; });
    var max = byPage.length ? byPage[0].n : 1;
    $('v-pages').innerHTML = byPage.map(function (g) {
      var a = article(g.key);
      var name = a.href ? '<a href="' + esc(a.href) + '">' + esc(a.title) + '</a>' : esc(a.title);
      return '<tr data-page="' + esc(g.key) + '"' + (state.page === g.key ? ' class="v-on"' : '') + '><td>' + name +
        '</td><td class="v-bar"><i style="width:' + Math.max(2, Math.round(100 * g.n / max)) + '%"></i></td><td>' + num(g.n) + '</td></tr>';
    }).join('');

    drawMap(rows);
    $('v-countries').innerHTML = bars(group(rows, function (r) { return r.country; }), function (k) { return known(k) ? esc(country(k)) : '?'; });
    $('v-cities').innerHTML = bars(group(rows, function (r) { return [r.city, r.region, r.country].join('|'); }), function (k) {
      var p = k.split('|');
      return known(p[0]) ? esc(p[0] + (known(p[1]) && p[1] !== p[0] ? ', ' + p[1] : '') + ' ' + flag(p[2])) : '?';
    }, 15);
    ['device', 'os', 'browser', 'lang', 'version'].forEach(function (dim) {
      $('v-' + dim).innerHTML = bars(group(rows, function (r) { return r[dim]; }), function (k) {
        return known(k) ? esc(dim === 'lang' ? k.toUpperCase() : k) : '?';
      }, 8);
    });

    var url = API + '?days=' + state.days;
    $('v-request').textContent = 'GET ' + url + '\nOrigin: ' + location.origin + '\n\n' +
      "curl -s -H 'Origin: " + location.origin + "' '" + url + "'";
    var json = JSON.stringify(data || {}, null, 2);
    var dl = $('v-download');
    if (dl.href.indexOf('blob:') === 0) URL.revokeObjectURL(dl.href);
    dl.href = URL.createObjectURL(new Blob([json], { type: 'application/json' }));
    dl.setAttribute('download', 'visits-' + (data && data.site || 'site') + '-' + (data && data.today || '') + '-' + state.days + 'd.json');
    var sample = Object.assign({}, data || {}, { rows: all.slice(0, 2) });
    $('v-sample').textContent = JSON.stringify(sample, null, 2) + (all.length > 2 ? '\n… ' + num(all.length) + ' ' + t().rows : '');
  }

  function load() {
    var days = state.days;
    var done = function (d) { cache[days] = d; if (days === state.days) render(d); };
    if (cache[days]) return render(cache[days]);
    fetch(API + '?days=' + days, { credentials: 'omit' })
      .then(function (r) { return r.ok ? r.json() : { rows: [] }; })
      .then(done, function () { done({ rows: [] }); });
  }

  // "Back": to the page the reader came from on this site (an article), otherwise to the home page.
  function back() {
    var link = $('v-back');
    var from = document.referrer;
    if (!link || !from || from.indexOf(location.origin) !== 0 || /visits\.html/.test(from)) return;
    link.href = from;
    link.textContent = lang() === 'ru' ? '← Назад' : '← Back';
    link.removeAttribute('data-ru-text');
  }
  back();
  document.addEventListener('krm:lang', back);

  document.addEventListener('click', function (e) {
    var chip = e.target.closest('.v-controls .chip');
    if (chip) {
      state.days = Number(chip.getAttribute('data-days'));
      document.querySelectorAll('.v-controls .chip').forEach(function (c) { c.setAttribute('aria-pressed', String(c === chip)); });
      return load();
    }
    var row = e.target.closest('#v-pages tr');
    if (row && !e.target.closest('a')) {
      var key = row.getAttribute('data-page');
      state.page = state.page === key ? null : key;
      return load();
    }
    if (e.target.id === 'v-clear') { e.preventDefault(); state.page = null; load(); }
  });
  document.addEventListener('krm:lang', function () { if (cache[state.days]) render(cache[state.days]); });
  // after a reload by new-version.js the same days and the same article are chosen
  window.krmState = {
    save: function () { return state; },
    restore: function (s) {
      state.page = s.page;
      document.querySelector('.v-controls .chip[data-days="' + s.days + '"]').click();
    }
  };
  load();
})();
