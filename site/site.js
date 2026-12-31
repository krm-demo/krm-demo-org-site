// site.js — the skin and language switchers and a few small page behaviours.
// Loaded in <head> (not deferred) so the skin and the language are applied before the page is painted.
//
// Language: the reader's language is the cookie "lang"; without it, the browser's language (Russian if it is set to
// Russian, English otherwise). Only the reader changes it: with the switch, or by opening an article that exists in both
// languages (reading its Russian version means choosing Russian). An article in one language never changes it.
// - Pages marked <html data-i18n> (all of them) show the site's texts in the reader's language, switching in place:
//   every element with data-ru-text gets that text
//   in Russian (the English is kept in data-en-text), data-ru-placeholder / data-ru-label / data-ru-title do the same
//   for the placeholder, aria-label and title, data-ru-html for a text with drawn formulas (written by the build), and a
//   link's data-ru replaces its href. Other scripts hear the change through
//   the "krm:lang" event on document and read the language from <html lang>.
// - An article keeps its own language (<html data-article-lang>, lang on .article-body). The switch means the same as on
//   the home page, "my language": it opens the translation when there is one (<link rel="alternate" hreflang>);
//   without one, the site's texts switch and a note above the article says which language it is in (.lang-note).
(function () {
  var SKINS = ['light', 'dark', 'scientific', 'pulp'];
  var NAMES = {
    en: { light: 'Light', dark: 'Dark', scientific: 'Scientific', pulp: 'Pulp', group: 'Skin' },
    ru: { light: 'Светлая', dark: 'Тёмная', scientific: 'Научная', pulp: 'Чтиво', group: 'Оформление' }
  };
  var LANGS = ['en', 'ru'];
  var LANG_NAMES = { en: 'English', ru: 'Русский' };
  var root = document.documentElement;
  root.classList.add('js');   // scripts run: the header has its switchers, so site.css hides their static copies
  var inPlace = root.hasAttribute('data-i18n');
  var articleLang = root.getAttribute('data-article-lang');
  var translated = !!document.querySelector('link[rel="alternate"][hreflang="en"], link[rel="alternate"][hreflang="ru"]');

  // ---------- skin: cookie "skin", kept for a year; without it, follow the system's light/dark setting ----------

  function readCookie(name) {
    var m = document.cookie.match(new RegExp('(?:^|; )' + name + '=([^;]*)'));
    return m ? decodeURIComponent(m[1]) : null;
  }

  // On krm-demo.org the cookie belongs to the whole domain, so the pages of the projects on its subdomains
  // (private.krm-demo.org, books.krm-demo.org, ...) see the reader's skin and language too (the header kit,
  // kit/v1/head.js), and a choice made there counts here. An older cookie of this host alone would hide the shared one,
  // so it is removed; the shared one is always the later choice, and without it the older one becomes shared.
  var SHARED = /(^|\.)krm-demo\.org$/.test(location.hostname) ? '; Domain=krm-demo.org' : '';

  // ---------- sign-in hint: is the reader signed in to private.krm-demo.org? ----------
  // On sign-in the private site sets krm_user=<login> for the whole domain krm-demo.org and removes it on sign-out. It is
  // only a hint for the words of links (the private site checks its own signed session), so a forged one opens nothing.
  // "View as guest" (sessionStorage "krm-as-guest") ignores it in this tab.
  var user = readCookie('krm_user');
  try { if (sessionStorage.getItem('krm-as-guest')) user = null; } catch (e) { /* storage blocked: keep the hint */ }
  if (user) root.setAttribute('data-signed-in', user);

  // Tooltips of the links to the private site (.private-link) for a signed-in reader.
  function markPrivateLinks() {
    if (!user) return;
    var links = document.querySelectorAll('a.private-link');
    for (var i = 0; i < links.length; i++) {
      links[i].setAttribute('data-en-title', 'Signed in as ' + user);
      links[i].setAttribute('data-ru-title', 'Вы вошли как ' + user);
      links[i].title = (root.lang || 'en').slice(0, 2) === 'ru' ? 'Вы вошли как ' + user : 'Signed in as ' + user;
    }
  }

  function writeCookie(name, value) {
    if (SHARED) document.cookie = name + '=; Max-Age=0; Path=/; SameSite=Lax';
    document.cookie = name + '=' + encodeURIComponent(value) + '; Max-Age=31536000; Path=/; SameSite=Lax' + SHARED;
  }

  // The reader's last choice on any site of krm-demo.org, or null; reading it keeps it for another year.
  function savedChoice(name, allowed) {
    var saved = readCookie(name);
    if (SHARED && saved !== null) {
      document.cookie = name + '=; Max-Age=0; Path=/; SameSite=Lax';
      saved = readCookie(name) || saved;
    }
    if (allowed.indexOf(saved) < 0) return null;
    if (SHARED) writeCookie(name, saved);
    return saved;
  }

  function initialSkin() {
    var saved = savedChoice('skin', SKINS);
    if (saved) return saved;
    return window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light';
  }

  // The tab icon, the touch icon and the phone's address-bar colour follow the skin as well.
  var THEME_COLOR = { light: '#123a73', dark: '#0e1116', scientific: '#ffffff', pulp: '#efb81f' };

  function applyIcons(next) {
    var links = document.querySelectorAll('link[rel~="icon"], link[rel="apple-touch-icon"]');
    for (var i = 0; i < links.length; i++) {
      links[i].href = links[i].getAttribute('href').replace(/-(light|dark|scientific|pulp)-/, '-' + next + '-');
    }
    var meta = document.querySelector('meta[name="theme-color"]');
    if (meta) meta.setAttribute('content', THEME_COLOR[next]);
  }

  // ---------- language: cookie "lang" ----------

  function initialLang() {
    if (articleLang && translated && LANGS.indexOf(articleLang) >= 0) {   // reading a version is choosing its language
      writeCookie('lang', articleLang);
      return articleLang;
    }
    var saved = savedChoice('lang', LANGS);
    if (saved) return saved;
    return (navigator.language || '').toLowerCase().indexOf('ru') === 0 ? 'ru' : 'en';
  }

  var lang = initialLang();
  if (inPlace) root.lang = lang;

  function pageLang() { return (root.lang || 'en').slice(0, 2); }

  // Swaps the texts of a data-i18n page between English and Russian.
  function translatePage() {
    var ru = lang === 'ru';
    var swap = function (sel, ruAttr, enAttr, get, set) {
      var nodes = document.querySelectorAll(sel);
      for (var i = 0; i < nodes.length; i++) {
        var n = nodes[i];
        if (!n.hasAttribute(enAttr)) n.setAttribute(enAttr, get(n));
        set(n, n.getAttribute(ru ? ruAttr : enAttr));
      }
    };
    swap('[data-ru-text]', 'data-ru-text', 'data-en-text',
      function (n) { return n.textContent; }, function (n, v) { n.textContent = v; });
    swap('[data-ru-html]', 'data-ru-html', 'data-en-html',
      function (n) { return n.innerHTML; }, function (n, v) { n.innerHTML = v; });
    swap('[data-ru-placeholder]', 'data-ru-placeholder', 'data-en-placeholder',
      function (n) { return n.placeholder; }, function (n, v) { n.placeholder = v; });
    swap('[data-ru-label]', 'data-ru-label', 'data-en-label',
      function (n) { return n.getAttribute('aria-label'); }, function (n, v) { n.setAttribute('aria-label', v); });
    swap('[data-ru-title]', 'data-ru-title', 'data-en-title',
      function (n) { return n.title; }, function (n, v) { n.title = v; });
    swap('a[data-ru]', 'data-ru', 'data-en',
      function (n) { return n.getAttribute('href'); }, function (n, v) { n.setAttribute('href', v); });
    var title = document.querySelector('title');
    if (title && title.hasAttribute('data-ru-text')) document.title = title.textContent;
  }

  function setLang(next) {
    var alt = next !== articleLang && document.querySelector('link[rel="alternate"][hreflang="' + next + '"]');
    if (inPlace && !alt) {
      lang = next;
      writeCookie('lang', next);
      root.lang = next;
      translatePage();
      labelSkins();
      markLangs();
      markLangNote();
      document.dispatchEvent(new CustomEvent('krm:lang', { detail: next }));
      return;
    }
    if (!alt) return;
    writeCookie('lang', next);
    // the alternate links name krm-demo.org (for search engines): open the translation next to this page instead, so
    // the preview stays in the preview; keep the query (the tips page's ?from=) and the section
    var file = alt.getAttribute('href').split('#')[0].split('?')[0].split('/').pop();
    location.href = file + location.search + location.hash;
  }

  // Put <div id="lang-switch"></div> in the header.
  function buildLangSwitch() {
    var host = document.getElementById('lang-switch');
    if (!host) return;
    host.className = 'lang-switch-head';
    host.setAttribute('role', 'radiogroup');
    host.setAttribute('aria-label', 'Language / Язык');
    LANGS.forEach(function (code) {
      var b = document.createElement('button');
      b.type = 'button';
      b.setAttribute('role', 'radio');
      b.setAttribute('data-lang-option', code);
      b.lang = code;
      b.textContent = code.toUpperCase();
      b.addEventListener('click', function () { setLang(code); });
      host.appendChild(b);
    });
    markLangs();
  }

  // The note above an article in one language: shown when the reader's language is another one.
  function markLangNote() {
    var note = document.querySelector('.lang-note');
    if (note) note.hidden = !articleLang || pageLang() === articleLang;
  }

  function markLangs() {
    var current = inPlace ? lang : pageLang();
    var buttons = document.querySelectorAll('.lang-switch-head button');
    for (var i = 0; i < buttons.length; i++) {
      var code = buttons[i].getAttribute('data-lang-option');
      var available = inPlace || code === current ||
        !!document.querySelector('link[rel="alternate"][hreflang="' + code + '"]');
      buttons[i].setAttribute('aria-checked', String(code === current));
      buttons[i].disabled = !available;
      buttons[i].title = LANG_NAMES[code];
    }
  }

  var skin = initialSkin();
  root.setAttribute('data-skin', skin);
  applyIcons(skin);

  function setSkin(next) {
    skin = next;
    root.setAttribute('data-skin', next);
    applyIcons(next);
    writeCookie('skin', next);
    var buttons = document.querySelectorAll('.skin-switch button');
    for (var i = 0; i < buttons.length; i++) {
      buttons[i].setAttribute('aria-checked', String(buttons[i].getAttribute('data-skin-option') === next));
    }
  }

  // Put <div id="skin-switch"></div> where the switcher should appear.
  function buildSwitcher() {
    var host = document.getElementById('skin-switch');
    if (!host) return;
    host.className = 'skin-switch';
    host.setAttribute('role', 'radiogroup');
    SKINS.forEach(function (s) {
      var b = document.createElement('button');
      b.type = 'button';
      b.setAttribute('role', 'radio');
      b.setAttribute('data-skin-option', s);
      b.setAttribute('aria-checked', String(s === skin));
      var swatch = document.createElement('span');
      swatch.className = 'swatch';
      var label = document.createElement('span');
      label.className = 'skin-name';
      b.appendChild(swatch);
      b.appendChild(label);
      b.addEventListener('click', function () { setSkin(s); });
      host.appendChild(b);
    });
    labelSkins();
  }

  function labelSkins() {
    var names = NAMES[pageLang()] || NAMES.en;
    var host = document.getElementById('skin-switch');
    if (host) host.setAttribute('aria-label', names.group);
    var buttons = document.querySelectorAll('.skin-switch button');
    for (var i = 0; i < buttons.length; i++) {
      var s = buttons[i].getAttribute('data-skin-option');
      buttons[i].title = names[s];
      buttons[i].querySelector('.skin-name').textContent = names[s];
    }
  }

  // ---------- small behaviours ----------

  function onReady() {
    buildLangSwitch();
    buildSwitcher();
    markPrivateLinks();
    initTipBack();
    if (inPlace) translatePage();
    markLangNote();
    copyPrompts();

    // Section ids are the same in every language, so switching language can stay at the same section.
    var badges = document.querySelectorAll('.article-nav a.lang-badge');
    for (var i = 0; i < badges.length; i++) {
      badges[i].addEventListener('click', function () {
        this.href = this.getAttribute('href').split('#')[0].split('?')[0] + location.search + location.hash;
      });
    }

    // Remember the language when a reader opens a translation from an article's own EN / RU badges.
    var own = document.querySelectorAll('.article-nav a.lang-badge[hreflang]');
    for (var k = 0; k < own.length; k++) {
      own[k].addEventListener('click', function () { writeCookie('lang', this.getAttribute('hreflang')); });
    }
  }

  // A prompt for an AI chat (a fenced block ```prompt in an article) gets a button that copies it; where copying is not
  // allowed, the text gets selected.
  function copyPrompts() {
    document.querySelectorAll('pre > code.language-prompt').forEach(function (code) {
      var ru = pageLang() === 'ru', b = document.createElement('button');
      b.type = 'button';
      b.className = 'copy-prompt';
      b.textContent = ru ? 'Скопировать' : 'Copy';
      b.addEventListener('click', function () {
        var select = function () { getSelection().selectAllChildren(code); };
        if (!navigator.clipboard) return select();
        navigator.clipboard.writeText(code.textContent.trim()).then(function () { b.textContent = ru ? 'Скопировано' : 'Copied'; }, select);
      });
      code.parentNode.classList.add('prompt');
      code.parentNode.appendChild(b);
    });
  }

  // The link at the top of the tips page leads back to the page the reader came from. ?from= only picks one of the
  // addresses the build has put into data-back (scripts/Article.java, tipBack()): no address is taken from the URL, so
  // nobody can make this link lead to another site. Without a known ?from= it stays "Home". The reader's language picks
  // the address and the words (translatePage()), and switching it keeps ?from=.
  // The library has thousands of pages: its tip link lets the browser name the exact one (document.referrer), and that
  // page is used, for this tab only, when it really is a page of the library. The closed shelf names nothing.
  var LIBRARY = 'https://books.krm-demo.org';

  function initTipBack() {
    var link = document.querySelector('.article-nav a[data-back]');
    if (!link) return;
    var from = new URLSearchParams(location.search).get('from') || '';
    var pages = JSON.parse(link.getAttribute('data-back'));
    if (!Object.prototype.hasOwnProperty.call(pages, from)) return;
    var page = pages[from], exact = from === 'books' ? libraryPage() : null;
    var words = link.querySelector('span');
    ['en', 'ru'].forEach(function (code) {
      link.setAttribute('data-' + code, exact || page[code][0]);
      words.setAttribute('data-' + code + '-text', page[code][1]);
    });
  }

  // The page of the library the reader came from, or null. Switching the language opens the tips page again, with the
  // tips page itself as the referrer: the library's page is then the one remembered in this tab.
  function libraryPage() {
    var KEY = 'krm-tips-back', url = null;
    try { url = new URL(document.referrer); } catch (e) { /* no referrer */ }
    var again = url && url.origin === location.origin && url.pathname.split('/').pop().indexOf('tips.') === 0;
    var exact = url && url.origin === LIBRARY ? LIBRARY + url.pathname + url.search + '#tip' : null;
    try {
      if (again) exact = sessionStorage.getItem(KEY);
      else if (exact) sessionStorage.setItem(KEY, exact);
      else sessionStorage.removeItem(KEY);
    } catch (e) { /* storage blocked: only the language switch forgets the page */ }
    return exact;
  }

  // The tip form of the tips page (scripts/Article.java, tipForm()). ?from=<page> names the page the reader came from:
  // its wish becomes the suggestion and the page goes to PayPal as item_number.
  function initTipForm() {
    var form = document.querySelector('.tip-form');
    if (!form) return;
    var from = new URLSearchParams(location.search).get('from') || '';
    if (!/^[a-z0-9-]{1,40}$/.test(from)) return;
    form.elements.item_number.value = from;
    var wishes = JSON.parse(form.getAttribute('data-wishes') || '{}');
    if (wishes[from]) form.elements.item_name.placeholder = wishes[from];
  }

  // Animations in an article sit in a <details>: the one for the current skin plays while it is open, and only then
  // is it fetched (preload="none"). Readers who ask for less motion start it themselves, with a tap.
  document.addEventListener('toggle', function (e) {
    var d = e.target;
    if (!d.querySelectorAll) return;
    var still = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    var vs = d.querySelectorAll('video.anim');
    for (var i = 0; i < vs.length; i++) {
      if (d.open && !still && vs[i].offsetParent !== null) { var p = vs[i].play(); if (p) p.catch(function () {}); }
      else vs[i].pause();
    }
  }, true);
  // No player controls (they would cover the lower part of the picture): a tap pauses or resumes, in a wide set of
  // animations all of them at once.
  document.addEventListener('click', function (e) {
    var v = e.target;
    if (!v.matches || !v.matches('video.anim')) return;
    var set = v.closest('.anim-set'), vs = set && WIDE.matches ? visibleVideos(set) : [v], play = v.paused;
    for (var i = 0; i < vs.length; i++) {
      if (play) { var p = vs[i].play(); if (p) p.catch(function () {}); } else vs[i].pause();
    }
  });

  // A set of animations: neighbouring <details> whose videos carry the class anim-set. On GitHub they stay a list of
  // toggles. Here a narrow window shows them as tabs, one at a time; a window 1500px or wider shows them side by side
  // across its whole width, opened and closed together and playing in step.
  var WIDE = window.matchMedia ? window.matchMedia('(min-width: 1500px)') : { matches: false };
  function visibleVideos(set) {
    return Array.prototype.filter.call(set.querySelectorAll('video.anim'), function (v) { return v.offsetParent !== null; });
  }
  function initAnimSets() {
    var all = document.querySelectorAll('article details'), groups = [], cur = null;
    for (var i = 0; i < all.length; i++) {
      var d = all[i];
      if (!d.querySelector('video.anim-set')) continue;
      if (cur && cur[cur.length - 1].nextElementSibling === d) cur.push(d); else groups.push(cur = [d]);
    }
    groups.forEach(function (g) {
      if (g.length < 2) return;
      var set = document.createElement('div'), tabs = document.createElement('div');
      set.className = 'anim-set'; tabs.className = 'anim-tabs'; tabs.setAttribute('role', 'tablist');
      g[0].parentNode.insertBefore(set, g[0]);
      set.appendChild(tabs);
      function mark() {
        for (var k = 0; k < g.length; k++) tabs.children[k].setAttribute('aria-selected', String(g[k].classList.contains('current') && g[k].open));
      }
      g.forEach(function (d) {
        set.appendChild(d);
        var b = document.createElement('button'), s = d.querySelector('summary').textContent;
        b.type = 'button'; b.setAttribute('role', 'tab');
        s = s.slice(s.indexOf(':') + 1).trim();
        b.textContent = s.charAt(0).toUpperCase() + s.slice(1);
        b.addEventListener('click', function () {
          var open = !(d.open && d.classList.contains('current'));
          g.forEach(function (x) { x.classList.remove('current'); if (x !== d) x.open = false; });
          d.classList.add('current'); d.open = open; mark();
        });
        tabs.appendChild(b);
        d.addEventListener('toggle', function () {
          if (WIDE.matches) {
            if (d.open) visibleVideos(set).forEach(function (v) { if (v.paused) v.currentTime = 0; });
            g.forEach(function (x) { x.open = d.open; });
          }
          mark();
        });
      });
      g[0].classList.add('current');
      mark();
      // in step: a video that starts later joins the one already playing
      set.addEventListener('playing', function (e) {
        if (!WIDE.matches) return;
        var vs = visibleVideos(set);
        for (var k = 0; k < vs.length; k++) {
          var o = vs[k];
          if (o !== e.target && !o.paused && o.currentTime > 0) {
            if (Math.abs(o.currentTime - e.target.currentTime) > 0.2) e.target.currentTime = o.currentTime;
            return;
          }
        }
      }, true);
      function layout() {
        set.style.width = ''; set.style.marginLeft = '';
        if (!WIDE.matches) {
          g.forEach(function (x) { if (!x.classList.contains('current')) x.open = false; });
          return;
        }
        var w = Math.min(window.innerWidth - 48, 2600);
        set.style.width = w + 'px';
        set.style.marginLeft = ((window.innerWidth - w) / 2 - set.getBoundingClientRect().left) + 'px';
      }
      layout();
      window.addEventListener('resize', layout);
      if (WIDE.addEventListener) WIDE.addEventListener('change', layout);
    });
  }

  // Tip form, "More…": the reader's own amount goes to PayPal; without one PayPal asks.
  document.addEventListener('change', function (e) {
    var t = e.target;
    if (t.name === 'amount' && t.value === '' && t.closest('.tip-form')) {
      var other = t.closest('.tip-amounts').querySelector('.tip-other');
      if (other) other.focus();
    }
  });
  document.addEventListener('submit', function (e) {
    var form = e.target;
    if (!form.classList || !form.classList.contains('tip-form')) return;
    var wish = form.elements.item_name;
    var typed = wish.value;
    if (!typed.trim()) wish.value = wish.placeholder;      // no text of their own: the suggested wish
    setTimeout(function () { wish.value = typed; }, 0);
    var more = form.querySelector('input[name="amount"]:checked');
    if (!more || more.value !== '') return;
    var own = Math.round(Number(form.querySelector('.tip-other').value));
    if (own >= 1) more.value = String(own);
    else more.disabled = true;                            // no amount at all: PayPal asks for one
    // the form opens PayPal in a new tab and this page stays: put the choice back once the form data is taken
    setTimeout(function () { more.value = ''; more.disabled = false; }, 0);
  });

  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', onReady);
  else onReady();
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', initTipForm);
  else initTipForm();
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', initAnimSets);
  else initAnimSets();
})();
