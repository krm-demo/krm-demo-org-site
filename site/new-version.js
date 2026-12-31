// new-version.js — an open page notices that a newer version of the site was published (docs/page-refresh.md).
//
//   <script src="new-version.js"></script>      at the end of any page, before build-site-info.js; the build adds
//                                               data-build='{…}': the build-site.json of the build that wrote the page
//
// It asks for build-site.json about once a minute, in a background tab every five minutes. When a newer build is there:
// - the reader looks at the page: nothing moves, a small notice with a "Reload" link appears in the corner;
// - the tab has been in the background for half a minute: the page reloads itself and puts the reader back: the same
//   place of the text, the same open sections, the same state of an interactive drawing (also of one inside an article).
//   Where something would be lost (a half-typed text, a selection, a film stopped in the middle), it only shows the notice.
//
// A page whose scripts keep a state of their own says how to keep it:
//   window.krmState = { save: function () { return {…} or null when it can't be kept }, restore: function (saved) {…},
//                       ready: a promise, when the page can't be restored at once };
// Other scripts read window.krmBuild (the build of this page), call window.krmReload() and hear "krm:new-version".
//
// The pages of other krm-demo projects load the same script from the kit (site/kit/v1/README.md, "Fresh pages") and name
// the build-site.json of their own project, relative to the page:
//   <script src="https://krm-demo.org/kit/v1/new-version.js" data-check="build-site.json" data-build='{"built_at":"…"}'></script>
// Behind a sign-in nobody is sent anywhere: a check that is led away to the sign-in is no news, and the page never reloads
// by itself then. The reader learns that the sign-in has ended.
(function () {
  var MINUTE = 60 * 1000, KEY = 'krm-reload';
  var me = document.currentScript, build = null;
  try { build = JSON.parse(me.getAttribute('data-build')); } catch (e) { /* served without a build */ }
  window.krmBuild = build;
  var VERSION = me.hasAttribute('data-check') ? new URL(me.getAttribute('data-check'), location.href) : new URL('build-site.json', me.src);

  // ---------- keeping the reader's place ----------

  function all(selector, where) { return Array.prototype.slice.call((where || document).querySelectorAll(selector)); }

  // The elements by what they say, "P|The first words…", because their number in the page may change with the text.
  // Equal ones are told apart by their order.
  function named(selector, words) {
    var seen = {};
    return all(selector).map(function (n) {
      var name = n.tagName + '|' + (words(n) || '').trim().slice(0, 90);
      seen[name] = (seen[name] || 0) + 1;
      return { node: n, name: name + '|' + seen[name] };
    });
  }
  function text(n) { return n.textContent; }
  function sections() {
    return named('details', function (d) { var s = d.querySelector('summary'); return s && s.textContent; })
      .filter(function (d) { return !d.node.closest('.anim-set'); });
  }
  // The blocks that scroll with the page: the contents beside an article stay in the window.
  function blocks() {
    return named('h1, h2, h3, p, li, tr, pre, figure, summary, iframe', text).filter(function (b) { return !b.node.closest('nav, header, .toc'); });
  }

  // Parts of the page with a scroll of their own: the contents beside an article, the panes of a report or of JavaDoc.
  function panes() {
    return named('body *', function (n) { return (n.id || '') + '.' + (n.getAttribute('class') || ''); });
  }

  // What stands at the top edge of the window, and how far from it.
  function place() {
    if (window.scrollY < 1) return null;
    var best = null;
    blocks().forEach(function (b) {
      var r = b.node.getBoundingClientRect();
      if (r.height > 0 && (!best || Math.abs(r.top) < Math.abs(best.top))) best = { name: b.name, top: r.top };
    });
    return { block: best, y: window.scrollY };
  }

  // Keeps that block where it was while fonts and pictures still arrive, until the reader touches the page.
  function hold(mark) {
    var found = mark.block && blocks().filter(function (b) { return b.name === mark.block.name; })[0];
    var on = true, sizes = null;
    function put() {
      if (!on) return;
      var y = found ? window.scrollY + found.node.getBoundingClientRect().top - mark.block.top : mark.y;
      if (Math.abs(y - window.scrollY) > 1) window.scrollTo({ top: y, behavior: 'instant' });
    }
    function stop() { on = false; if (sizes) sizes.disconnect(); }
    ['wheel', 'touchstart', 'mousedown', 'keydown'].forEach(function (type) { window.addEventListener(type, stop, { once: true, passive: true }); });
    if (window.ResizeObserver) { sizes = new ResizeObserver(put); sizes.observe(document.body); }
    window.addEventListener('load', function () { put(); setTimeout(put, 200); });
    put();
  }

  // Everything a reload would lose; "busy" when a part of it can't be kept.
  function save() {
    var own = window.krmState, s = { busy: false, frames: {} };
    if (own) { s.own = own.save(); s.busy = !s.own; }
    else {
      s.busy = all('input, textarea').some(function (n) {
        return n.type === 'checkbox' || n.type === 'radio' ? n.checked !== n.defaultChecked : n.type !== 'hidden' && n.value !== n.defaultValue;
      });
    }
    s.busy = s.busy || !!String(window.getSelection() || '') ||
      all('video[controls]').some(function (v) { return v.currentTime > 0 && !v.ended; });
    s.place = place();
    s.panes = {};
    panes().forEach(function (b) { if (b.node.scrollTop || b.node.scrollLeft) s.panes[b.name] = [b.node.scrollLeft, b.node.scrollTop]; });
    s.sections = sections().map(function (d) { return [d.name, d.node.open]; });
    s.tabs = all('.anim-set').map(function (set) { return all('[role="tab"]', set).findIndex(function (t) { return t.getAttribute('aria-selected') === 'true'; }); });
    s.unfolded = all('[aria-expanded="true"][id]').map(function (n) { return n.id; });
    all('iframe').forEach(function (f) {
      try {
        var w = f.contentWindow;
        if (w.location.href === 'about:blank') return;   // not loaded yet: nothing to keep
        var inner = w.krmSave();
        s.frames[w.location.pathname + w.location.search] = inner;
        s.busy = s.busy || inner.busy;
      } catch (e) { s.busy = true; }
    });
    return s;
  }

  function restore(s) {
    // Kept by the script of the version before, which may know fewer parts: those stay as after an ordinary reload.
    s = Object.assign({ frames: {}, sections: [], panes: {}, tabs: [], unfolded: [] }, s);
    window.krmKept = s.frames;   // each frame takes its part when it loads, see below
    var before = {};
    s.sections.forEach(function (d) { before[d[0]] = d[1]; });
    sections().forEach(function (d) { if (d.name in before) d.node.open = before[d.name]; });
    all('.anim-set').forEach(function (set, i) { var t = all('[role="tab"]', set)[s.tabs[i]]; if (t) t.click(); });
    s.unfolded.forEach(function (id) {
      var n = document.getElementById(id);
      if (n && n.getAttribute('aria-expanded') === 'false') n.click();
    });
    function scroll() { panes().forEach(function (b) { if (b.name in s.panes) b.node.scrollTo({ left: s.panes[b.name][0], top: s.panes[b.name][1], behavior: 'instant' }); }); }
    if (Object.keys(s.panes).length) { scroll(); window.addEventListener('load', scroll); }
    if (s.place) hold(s.place);
    var own = window.krmState;
    if (own && s.own) Promise.resolve(own.ready).then(function () { own.restore(s.own); }).catch(function () { /* as after an ordinary reload */ });
  }

  function whenReady(f) { if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', f); else f(); }

  // Inside another page of the site: that one asks and reloads, this one only keeps its state.
  if (window !== window.top) {
    window.krmSave = save;
    whenReady(function () {
      try {
        var kept = window.top.krmKept, name = location.pathname + location.search;
        if (kept && kept[name]) { restore(kept[name]); delete kept[name]; }
      } catch (e) { /* inside a page of another site */ }
    });
    return;
  }

  // sessionStorage: this tab only. "to" is the build the page was reloaded for.
  var last = null;
  try { last = JSON.parse(sessionStorage.getItem(KEY)); } catch (e) { /* storage blocked: no reload by itself */ }
  if (last && last.state) {
    var state = last.state, fresh = last.page === location.pathname + location.search && Date.now() - last.at < 5 * MINUTE;
    delete last.state;
    try { sessionStorage.setItem(KEY, JSON.stringify(last)); } catch (e) { /* the same */ }
    if (fresh) whenReady(function () { restore(state); });
  }

  if (!build) return;

  // ---------- the newer build ----------

  var latest = null, timer = null, told = false;

  function remember(state) {
    last = { to: latest ? latest.built_at : '', at: Date.now(), page: location.pathname + location.search, state: state };
    try { sessionStorage.setItem(KEY, JSON.stringify(last)); return true; } catch (e) { return false; }
  }

  // By the reader's own click: at once, and keeping what can be kept.
  window.krmReload = function () { remember(save()); location.reload(); };

  // Would a reload bring the new page already? The servers of GitHub Pages go on giving the old one for up to 10 minutes.
  // The question is the one a reload asks (cache: 'no-cache'), without the page itself, so nobody counts it as a visit.
  // A page that the new version no longer has never arrives, and the old one stays as it is.
  function arrived() {
    return fetch(location.pathname + location.search, { method: 'HEAD', cache: 'no-cache', redirect: 'manual' }).then(function (r) {
      var written = Date.parse(r.headers.get('Last-Modified') || '');
      return r.ok && !(written < Date.parse(latest.built_at));
    });
  }

  // The question was led away: the page is behind a sign-in, and that has ended. Said once, to a reader who is there.
  var ended = false;
  function signInEnded() {
    if (ended || document.hidden) return;
    ended = true;
    notice('Your sign-in has ended, this page may be out of date', 'Вход закончился, страница могла устареть');
  }

  // By itself: only in the background, only without a loss, and once for a build, so that a page can't reload again and again.
  function reloadQuietly() {
    if (!document.hidden || (last && last.to === latest.built_at)) return;
    var state = save();
    if (!state.busy && remember(state)) location.reload();
  }

  var CSS = '.new-version{position:fixed;right:1rem;bottom:1rem;z-index:10;display:flex;align-items:center;gap:12px;' +
    'max-width:calc(100vw - 2rem);padding:10px 14px;background:var(--ink,#18212c);color:var(--bg,#fff);border-radius:8px;' +
    'font-size:14px;line-height:1.4;box-shadow:0 6px 24px rgba(0,0,0,.25)}' +
    '.new-version :is(a,button){all:unset;cursor:pointer;color:inherit}.new-version a{font-weight:700;text-decoration:underline}' +
    '.new-version button{opacity:.7;padding:0 4px}.new-version button:hover{opacity:1}' +
    '.new-version :focus-visible{outline:2px solid currentColor;outline-offset:2px}@media print{.new-version{display:none}}';

  var shown = null;
  function notice(en, inRussian) {
    var ru = (document.documentElement.lang || '').indexOf('ru') === 0;
    var box = document.createElement('div'), style = document.createElement('style');
    var reload = document.createElement('a'), close = document.createElement('button');
    style.textContent = CSS;
    box.className = 'new-version';
    box.setAttribute('role', 'status');
    reload.href = '';
    reload.textContent = ru ? 'Обновить' : 'Reload';
    reload.addEventListener('click', function (e) { e.preventDefault(); window.krmReload(); });
    close.type = 'button';
    close.textContent = '×';
    close.title = ru ? 'Скрыть' : 'Dismiss';
    close.addEventListener('click', function () { box.remove(); });
    box.append(style, ru ? inRussian : en, reload, close);
    if (shown) shown.remove();
    document.body.appendChild(shown = box);
  }

  function next(ms) {   // a little at random, so that open pages don't all ask at the same moment
    clearTimeout(timer);
    timer = setTimeout(look, ms * (1 + Math.random() / 6));
  }

  function look() {
    clearTimeout(timer);
    fetch(VERSION, { cache: 'no-store', redirect: 'manual' })
      .then(function (r) { if (r.type === 'opaqueredirect') signInEnded(); if (!r.ok) throw new Error(r.status); return r.json(); })
      .then(function (b) {
        if (!(b.built_at > build.built_at)) return;   // both in UTC, "2026-12-31T04:32:07Z": the later one is greater
        latest = b;
        return arrived().then(function (yes) {
          if (!yes) return;
          if (!told) { told = true; notice('New version published', 'Опубликована новая версия'); document.dispatchEvent(new CustomEvent('krm:new-version')); }
          reloadQuietly();
        });
      })
      .catch(function () { /* offline: next time */ })
      .then(function () { next(document.hidden ? 5 * MINUTE : MINUTE); });
  }

  document.addEventListener('visibilitychange', function () { if (document.hidden) next(MINUTE / 2); else look(); });
  window.addEventListener('pageshow', function (e) { if (e.persisted) look(); });   // back from the browser's memory
  look();

  // ---------- a picture whose fingerprinted name is gone ----------
  // The names of the versions before are kept for two weeks (scripts/fingerprint.js). A page open for longer asks for its
  // picture or film by the plain name instead: x.3fa9c1d2.svg → x.svg.
  function plainName(n) {
    var src = n.getAttribute && n.getAttribute('src'), plain = src && src.replace(/\.[0-9a-f]{8}(\.\w+)$/, '$1');
    if (!plain || plain === src || !/^(IMG|VIDEO)$/.test(n.tagName)) return;
    if (n.closest('picture')) all('source', n.closest('picture')).forEach(function (s) { s.remove(); });
    n.setAttribute('src', plain);
  }
  document.addEventListener('error', function (e) { plainName(e.target); }, true);
})();
