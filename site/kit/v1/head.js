// The krm-demo header kit, version 1 (README.md beside it). Optional: applies the skin chosen on krm-demo.org.
// krm-demo.org keeps the reader's skin in the cookie "skin" for the whole domain (krm-demo.org and its subdomains);
// this script copies it into <html data-skin="...">, which head.css follows. Load it in <head>, not deferred, so the
// header is painted in the right skin at once. Without it (or on another domain) the header follows the system's
// light or dark setting.
(function () {
  var m = document.cookie.match(/(?:^|;\s*)skin=([^;]*)/);
  var skin = m && decodeURIComponent(m[1]);
  if (/^(light|dark|scientific|pulp)$/.test(skin || '')) {
    document.documentElement.setAttribute('data-skin', skin);
  }
})();
