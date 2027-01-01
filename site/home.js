// home.js — the category chips, the "All" checkbox, the two lists at the top and the search box on the home page.
// The lists themselves are written at build time (site/index.html is a th-tool template); this only hides and shows their rows.
//
// Chips work like checkboxes: each one switches its category on or off, any number at once.
// The square "all" button is pressed when every chip is on, half-pressed (aria-pressed="mixed", dashed outline)
// when some are, and not pressed when none are; clicking it switches every chip on, or every chip off when all were on.
//
// The top of the page shows a few entries (data-shown) among the categories switched on: "Recommended", by the rank in
// their profiles (docs/<id>.json), or "Recently updated", the last changed first. A new reader gets Recommended; the choice is kept
// for a year in the cookie "top-list". The rows of every entry are in the page, so no category ever leaves the list empty.
//
// The chips are kept for a year in the cookie "cats-off": the categories switched OFF, comma-separated,
// so that a category added later shows up switched on. Where stats.json exists, The Collection also
// shows how many times each page was opened (the same numbers as the badge on the articles).
(function () {
  var chips = Array.prototype.slice.call(document.querySelectorAll('.chip'));
  var all = document.getElementById('all-categories');
  var search = document.getElementById('collection-search');
  if (!all) return;

  function on(chip) { return chip.getAttribute('aria-pressed') === 'true'; }

  function readOff() {
    var m = document.cookie.match(/(?:^|; )cats-off=([^;]*)/);
    return m ? decodeURIComponent(m[1]).split(',').filter(Boolean) : [];
  }

  function saveOff() {
    var off = chips.filter(function (c) { return !on(c); }).map(function (c) { return c.getAttribute('data-category'); });
    document.cookie = 'cats-off=' + encodeURIComponent(off.join(',')) + '; Max-Age=31536000; Path=/; SameSite=Lax';
  }

  var off = readOff();
  chips.forEach(function (c) {
    if (off.indexOf(c.getAttribute('data-category')) >= 0) c.setAttribute('aria-pressed', 'false');
  });

  function chosen() {
    var set = {};
    chips.forEach(function (c) { if (on(c)) set[c.getAttribute('data-category')] = true; });
    return set;
  }

  // ---------- the top of the page: Recommended or Recently updated ----------

  var top = document.getElementById('exhibition-list');
  var ranked = top ? Array.prototype.slice.call(top.children) : [];   // as built: the best first
  var recent = ranked.slice().sort(function (a, b) {
    return new Date(b.getAttribute('data-changed')) - new Date(a.getAttribute('data-changed'));
  });
  var mode = /(?:^|; )top-list=recent(?:;|$)/.test(document.cookie) ? 'recent' : 'recommended';

  // Is the row's article, whose summary links to it, in a category that is on? Then the row does not stand beside it.
  function inItsArticle(row, cats) {
    var id = row.getAttribute('data-beside');
    return !!id && ranked.some(function (r) { return r.getAttribute('data-id') === id && cats[r.getAttribute('data-category')]; });
  }

  function applyTop(cats) {
    if (!top) return;
    var left = Number(top.getAttribute('data-shown'));
    (mode === 'recent' ? recent : ranked).forEach(function (row) {
      var ok = left > 0 && !!cats[row.getAttribute('data-category')] && !inItsArticle(row, cats);
      if (ok) left--;
      row.hidden = !ok;
      top.appendChild(row);   // puts the rows in the order of the list
    });
    var section = top.parentNode;
    section.querySelectorAll('[data-list]').forEach(function (n) { n.hidden = n.getAttribute('data-list') !== mode; });
    section.querySelectorAll('[data-list-option]').forEach(function (b) {
      b.setAttribute('aria-pressed', String(b.getAttribute('data-list-option') === mode));
    });
    document.documentElement.classList.remove('top-waits');
  }

  document.querySelectorAll('[data-list-option]').forEach(function (b) {
    b.addEventListener('click', function () {
      mode = b.getAttribute('data-list-option');
      document.cookie = 'top-list=' + mode + '; Max-Age=31536000; Path=/; SameSite=Lax';
      applyTop(chosen());
    });
  });

  // ---------- the chips, the search and both lists together ----------

  function apply() {
    var cats = chosen();
    var count = chips.filter(on).length;
    all.setAttribute('aria-pressed', count === chips.length ? 'true' : count > 0 ? 'mixed' : 'false');
    var home = document.querySelector('main.home');
    if (home) home.classList.toggle('no-categories', count === 0);
    if (search) search.disabled = count === 0;

    applyTop(cats);
    var words = (search && search.value || '').toLowerCase().split(/\s+/).filter(Boolean);
    [['#exhibition-list', false], ['#collection-list', true]].forEach(function (pair) {
      var list = document.querySelector(pair[0]);
      if (!list) return;
      var shown = 0;
      Array.prototype.forEach.call(list.children, function (row) {
        var ok = pair[1] ? !!cats[row.getAttribute('data-category')] : !row.hidden;   // the top list is already picked
        if (ok && pair[1] && words.length) {
          var text = row.getAttribute('data-search') || '';
          ok = words.every(function (w) { return text.indexOf(w) >= 0; });
        }
        row.hidden = !ok;
        if (ok) shown++;
      });
      var note = list.parentNode.querySelector('.empty-note');
      if (note) note.hidden = shown > 0;
      // An empty section keeps its place, but its heading fades (see .is-empty in site.css).
      list.parentNode.classList.toggle('is-empty', shown === 0);
    });
  }

  chips.forEach(function (chip) {
    chip.addEventListener('click', function () {
      chip.setAttribute('aria-pressed', String(!on(chip)));
      saveOff();
      apply();
    });
  });
  all.addEventListener('click', function () {
    var everyOn = chips.every(on);
    chips.forEach(function (c) { c.setAttribute('aria-pressed', String(!everyOn)); });
    saveOff();
    apply();
  });
  if (search) search.addEventListener('input', apply);
  apply();

  // "Projects" in the right corner of the first row opens and folds the list of projects; a link to #projects opens it.
  var projects = document.getElementById('projects-toggle');
  if (projects) {
    if (location.hash === '#projects') projects.setAttribute('aria-expanded', 'true');
    projects.addEventListener('click', function () {
      projects.setAttribute('aria-expanded', String(projects.getAttribute('aria-expanded') !== 'true'));
    });
  }

  // Visit counts in The Collection, when stats.json is there (production only).
  // Russian: 1 открытие, 2–4 открытия, 5+ открытий (11–14 also "открытий").
  function opened(n) {
    if ((document.documentElement.lang || '').indexOf('ru') !== 0) return n + ' opened';
    var d = n % 10, h = n % 100;
    var word = d === 1 && h !== 11 ? 'открытие' : d >= 2 && d <= 4 && (h < 12 || h > 14) ? 'открытия' : 'открытий';
    return n + ' ' + word;
  }

  var stats = null;
  function showVisits() {
    if (!stats) return;
    document.querySelectorAll('#collection-list .item').forEach(function (row) {
      var page = row.getAttribute('data-page');
      var p = page && stats.pages && stats.pages[page];
      var slot = row.querySelector('.item-visits');
      if (p && slot) slot.textContent = ' · ' + opened(p.total);
    });
  }
  document.addEventListener('krm:lang', showVisits);

  // "3 hours ago" next to the entries of Current Exhibition, with the site's own calendar wording (krmTime in
  // build-site-info.js, loaded before this script); the date itself stays in the line above. Re-checked every minute.
  function showAges() {
    if (!window.krmTime) return;
    var now = new Date();
    document.querySelectorAll('.rel-time[data-at]').forEach(function (n) {
      var at = new Date(n.getAttribute('data-at'));
      if (!isNaN(at)) { n.textContent = window.krmTime.relative(at, now); n.title = window.krmTime.natural(at); }
    });
  }
  showAges();
  setInterval(showAges, 60 * 1000);
  document.addEventListener('krm:lang', showAges);

  fetch('stats.json', { cache: 'no-cache' })
    .then(function (r) { if (!r.ok) throw new Error(r.status); return r.json(); })
    .then(function (s) { stats = s; showVisits(); })
    .catch(function () { /* no numbers here: show nothing */ });
})();
