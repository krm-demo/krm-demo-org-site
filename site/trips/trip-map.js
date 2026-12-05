// A map of a trip story: every photo of the article is a round pin at the place where it was taken.
// Markup: <div class="trip-map" data-points="trips/<id>/map.json" data-lang="en"></div>
// map.json: {"en": [{lat, lon, src, pin, alt, day}, ...], "ru": [...]}; "day" is the text of the photo's heading.
(function () {
  var TEXT = {
    en: { show: 'Show in the story', loading: 'Loading the map…' },
    ru: { show: 'Показать в рассказе', loading: 'Загружаю карту…' }
  };
  var LEAFLET = 'https://unpkg.com/leaflet@1.9.4/dist/';

  function loadLeaflet(done) {
    if (window.L && window.L.map) { done(); return; }
    var css = document.createElement('link');
    css.rel = 'stylesheet'; css.href = LEAFLET + 'leaflet.css'; css.crossOrigin = '';
    document.head.appendChild(css);
    var js = document.createElement('script');
    js.src = LEAFLET + 'leaflet.js'; js.crossOrigin = ''; js.onload = done;
    document.head.appendChild(js);
  }

  function esc(s) {
    return String(s).replace(/[&<>"]/g, function (c) { return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]; });
  }

  // The <img> of the article with the same picture, to scroll to it from a pin.
  function photoInStory(src) {
    var imgs = document.querySelectorAll('article img');
    for (var i = 0; i < imgs.length; i++) {
      if (imgs[i].getAttribute('src') === src && !imgs[i].closest('.trip-map')) return imgs[i];
    }
    return null;
  }

  function draw(box, points, text) {
    var map = L.map(box, { scrollWheelZoom: false });
    map.attributionControl.setPrefix('<a href="https://leafletjs.com">Leaflet</a>');
    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 18, attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
    }).addTo(map);
    var near = [];
    points.forEach(function (p, i) {
      var icon = L.divIcon({ className: 'trip-pin', html: '<img src="' + esc(p.pin) + '" alt="">', iconSize: [40, 40], iconAnchor: [20, 20] });
      var popup = '<figure class="trip-pop"><img src="' + esc(p.src) + '" alt="' + esc(p.alt) + '">' +
        '<figcaption><b>' + esc(p.day) + '</b><br>' + esc(p.alt) + '<br>' +
        '<a href="#" data-i="' + i + '">' + text.show + ' ↓</a></figcaption></figure>';
      L.marker([p.lat, p.lon], { icon: icon, title: p.alt, riseOnHover: true }).addTo(map)
        .bindPopup(popup, { maxWidth: 260, minWidth: 220 });
      if (p.lon > -30) near.push([p.lat, p.lon]);   // the first view: Europe, not the whole Atlantic
    });
    map.fitBounds(near.length ? near : points.map(function (p) { return [p.lat, p.lon]; }), { padding: [20, 20] });
    box.addEventListener('click', function (e) {
      var a = e.target.closest('a[data-i]');
      if (!a) return;
      e.preventDefault();
      var img = photoInStory(points[+a.getAttribute('data-i')].src);
      if (img) img.scrollIntoView({ behavior: 'smooth', block: 'center' });
    });
  }

  function init() {
    document.querySelectorAll('.trip-map[data-points]').forEach(function (box) {
      var lang = box.getAttribute('data-lang') || document.documentElement.lang || 'en';
      var text = TEXT[lang] || TEXT.en;
      box.textContent = text.loading;
      fetch(box.getAttribute('data-points'))
        .then(function (r) { return r.json(); })
        .then(function (data) {
          loadLeaflet(function () { box.textContent = ''; draw(box, data[lang] || data.en, text); });
        })
        .catch(function () { box.style.display = 'none'; });
    });
  }

  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', init); else init();
})();
