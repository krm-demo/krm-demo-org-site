// visits-page.js — the visits page (visits.html): one ready file of the shared visits service, drawn as cards, a chart by day,
// a table by article, a map of places and lists of devices, systems, browsers, languages and site versions.
// Service: https://github.com/krm-demo/ai-sites-visits — /ready/<site>/summary-<days>.json, counted once an hour: {site, zone,
// today, counted, days, total, by_day: {day: n}, pages, countries, cities, page: [[path, n]], country: [[code, n]], city: [{city, region,
// country, n, lat, lon}], device, os, browser, lang, version: [[name, n]]}. pages-<days>.json holds the same for each article: {apart: {path: …}}.
// robots-<days>.json: {networks, robots: [{name, kind, n, pages, last, checked}], tools, disguised}, from the access logs.
// The build adds the list of the site's pages and their titles (script#v-pages-data).
(function () {
  var own = document.currentScript.getAttribute('data-ready');   // another page may draw numbers of its own from this folder
  var READY = own || 'https://visits.krm-demo.org/ready/krm-demo.org/';   // on the preview too: it has no readers of its own
  var TEXT = {
    en: { total: 'page views', today: 'today', countries: 'countries', cities: 'cities', articles: 'pages read',
          before: '(before pages were counted)', all: 'everyone', only: 'Only', clear: 'show everyone', views: 'views',
          counted: 'Counted {t}, once an hour.', fresh: 'Counted {t}.', more: '…', none: '—', visitors: 'different visitors a day, added up',
          tools: 'Other programs', disguised: 'Posing as a browser', pagesOf: 'pages', last: 'last on',
          checked: 'A robot’s name is easy to borrow. ✓ marks those whose requests came from the network of its owner.' },
    ru: { total: 'просмотров', today: 'сегодня', countries: 'стран', cities: 'городов', articles: 'страниц прочитано',
          before: '(до учёта страниц)', all: 'все', only: 'Только', clear: 'показать всех', views: 'просмотров',
          counted: 'Подсчитано {t}, обновляется раз в час.', fresh: 'Подсчитано {t}.', more: '…', none: '—', visitors: 'разных посетителей по дням, в сумме',
          tools: 'Прочие программы', disguised: 'Под видом браузера', pagesOf: 'страниц', last: 'последний раз',
          checked: 'Именем робота легко прикрыться. Галочка ✓ стоит у тех, чьи запросы пришли из сети его владельца.' }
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

  function bars(items, label, limit) {
    if (!items.length) return '<p class="v-none">' + t().none + '</p>';
    var max = items[0][1];
    return '<ul class="v-bars">' + items.slice(0, limit || 12).map(function (it) {
      return '<li><span class="v-bar-label">' + label(it[0]) + '</span><span class="v-bar"><i style="width:' +
        Math.max(2, Math.round(100 * it[1] / max)) + '%"></i></span><b>' + num(it[1]) + '</b></li>';
    }).join('') + '</ul>';
  }

  function flag(cc) {
    return /^[A-Z]{2}$/.test(cc) ? String.fromCodePoint.apply(null, cc.split('').map(function (c) { return 0x1F1A5 + c.charCodeAt(0); })) : '';
  }
  function country(cc) {
    try { return flag(cc) + ' ' + new Intl.DisplayNames([lang()], { type: 'region' }).of(cc); } catch (e) { return cc; }
  }

  function chart(byDay, data) {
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
  function places(cities) {
    return cities.filter(function (c) { return c.lat != null && c.lon != null; }).map(function (c) {
      return { n: c.n, lat: c.lat, lon: c.lon, name: (c.city !== '-' ? c.city + ', ' : '') + country(c.country) };
    });
  }
  function drawMap(cities) {
    var pts = places(cities);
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

  function render(data, apart) {
    if (!data || !data.today) {   // no file yet: an empty period ending today
      data = { site: 'krm-demo.org', today: new Date().toISOString().slice(0, 10), days: state.days, total: 0 };
    }
    $('v-empty').hidden = data.total > 0;
    var d = state.page && apart && apart[state.page] || data;
    if (d === data) state.page = null;
    var list = function (name) { return d[name] || []; };
    var card = function (n, label) { return '<div class="v-card"><b>' + num(n || 0) + '</b><span>' + label + '</span></div>'; };
    var known = function (k) { return k && k !== '-'; };
    $('v-cards').innerHTML = card(d.total, t().total) + card((d.by_day || {})[data.today], t().today) +
      (d.visitors && d.visitors.since ? card(d.visitors.total, t().visitors) : '') +
      card(d.countries, t().countries) + card(d.cities, t().cities) +
      (state.page ? '' : card(list('page').filter(function (p) { return known(p[0]); }).length, t().articles));
    $('v-counted').textContent = !data.counted ? '' : (own ? t().fresh : t().counted).replace('{t}',
      new Date(data.counted).toLocaleString(lang(), { day: 'numeric', month: 'long', hour: '2-digit', minute: '2-digit' }));

    var f = $('v-filter');
    f.hidden = !state.page;
    if (state.page) f.innerHTML = t().only + ': <b>' + esc(article(state.page).title) + '</b> · <a href="#" id="v-clear">' + t().clear + '</a>';

    $('v-chart').innerHTML = chart(d.by_day || {}, data);

    var byPage = data.page || [];
    var max = byPage.length ? byPage[0][1] : 1;
    $('v-pages').innerHTML = byPage.map(function (p) {
      var a = article(p[0]);
      var name = a.href ? '<a href="' + esc(a.href) + '">' + esc(a.title) + '</a>' : esc(a.title);
      return '<tr data-page="' + esc(p[0]) + '"' + (state.page === p[0] ? ' class="v-on"' : '') + '><td>' + name +
        '</td><td class="v-bar"><i style="width:' + Math.max(2, Math.round(100 * p[1] / max)) + '%"></i></td><td>' + num(p[1]) + '</td></tr>';
    }).join('');

    drawMap(list('city'));
    $('v-countries').innerHTML = bars(list('country'), function (k) { return known(k) ? esc(country(k)) : '?'; });
    $('v-cities').innerHTML = bars(list('city').map(function (c) { return [c, c.n]; }), function (c) {
      return known(c.city) ? esc(c.city + (known(c.region) && c.region !== c.city ? ', ' + c.region : '') + ' ' + flag(c.country)) : '?';
    }, 15);
    ['device', 'os', 'browser', 'lang', 'version'].forEach(function (dim) {
      $('v-' + dim).innerHTML = bars(list(dim), function (k) {
        return known(k) ? esc(dim === 'lang' ? k.toUpperCase() : k) : '?';
      }, 8);
    });

    var url = READY + (state.page ? 'pages-' : 'summary-') + state.days + '.json';
    $('v-request').textContent = "curl -s '" + url + "'" + (state.page ? " | jq '.apart[\"" + state.page + "\"]'" : '');
    var dl = $('v-download');
    if (dl.href.indexOf('blob:') === 0) URL.revokeObjectURL(dl.href);
    dl.href = URL.createObjectURL(new Blob([JSON.stringify(d, null, 2)], { type: 'application/json' }));
    dl.setAttribute('download', 'visits-' + data.site + '-' + data.today + '-' + state.days + 'd.json');
    var sample = {};
    Object.keys(d).forEach(function (k) {
      sample[k] = Array.isArray(d[k]) ? d[k].slice(0, 1).concat(d[k].length > 1 ? [t().more] : []) : k === 'by_day' ? t().more : d[k];
    });
    $('v-sample').textContent = JSON.stringify(sample, null, 2);
  }

  function drawRobots(data) {
    $('v-robots-part').hidden = !data || !(data.robots.length || data.tools);
    if (!data) return;
    ['search', 'ai', 'preview', 'other'].forEach(function (kind) {
      var items = data.robots.filter(function (r) { return r.kind === kind; }).map(function (r) { return [r, r.n]; });
      if (kind === 'other') items = items.concat([[{ name: t().tools }, data.tools], [{ name: t().disguised }, data.disguised]]
        .filter(function (i) { return i[1]; })).sort(function (a, b) { return b[1] - a[1]; });
      $('v-' + kind).innerHTML = bars(items, function (r) {
        return '<span title="' + esc(r.name + (r.pages ? ' · ' + num(r.pages) + ' ' + t().pagesOf + ' · ' + t().last + ' ' + r.last : '')) + '">' +
          esc(r.name) + (r.checked >= 0.9 ? ' ✓' : '') + '</span>';
      });
    });
    $('v-checked').textContent = data.networks ? t().checked : '';
  }

  /** A ready file, asked for once. */
  function file(name) {
    return cache[name] || (cache[name] = fetch(READY + name, { credentials: own ? 'same-origin' : 'omit' })
      .then(function (r) { return r.ok ? r.json() : null; }).catch(function () { return null; }));
  }

  // The numbers of single articles are a file of their own, loaded when an article is chosen.
  function load() {
    var days = state.days, page = state.page;
    Promise.all([file('summary-' + days + '.json'), page ? file('pages-' + days + '.json') : null]).then(function (got) {
      if (days === state.days && page === state.page) render(got[0], got[1] && got[1].apart);
    });
    file('robots-' + days + '.json').then(function (robots) { if (days === state.days) drawRobots(robots); });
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
  document.addEventListener('krm:lang', load);
  // after a reload by new-version.js the same days and the same article are chosen
  window.krmState = {
    save: function () { return state; },
    restore: function (s) {
      state.page = s.page;
      document.querySelector('.v-controls .chip[data-days="' + s.days + '"]').click();
    }
  };
  if (own) setInterval(function () { if (!document.hidden) { cache = {}; load(); } }, 60000);
  load();
})();
