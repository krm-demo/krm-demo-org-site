// The cross-section of the stacks of the article golden-frogs (docs/golden-frogs.*.md), drawn by three "devices":
//   portal    a gantry on rails casts a sheet of light; a drag chain and a cable lead to a monitor
//   drafting  the section A-A of a technical drawing, with lines from the plane to the sheet below
//   carriage  a front oblique view, where the plane N = const is true to size; the display hangs under it on rods
// Every stack is a thin plate (its width means nothing: the rungs alpha^e are discrete); the marks on the trace of the
// plane and the bracket over the bars show that it cuts at most three neighbouring stacks (the three-distance theorem).
//
// Used by section.html (interactive) and scripts/golden_section_videos.js (the videos of the article):
//   SectionDevices.draw[i](ctx, N)   draws device i (0, 1, 2) on a 900 x 960 canvas for a real N in [2, 89]
//   SectionDevices.skin('light' | 'dark'), SectionDevices.thick(0.16 plates | 0.72 blocks)
//   SectionDevices.at(t)             N at the phase t in [0, 1): 2 -> 89 -> 2, slowing down at both ends
(function () {
const W = 900, H = 960, NMAX = 89, EMAX = 10, YS = 11 / 87, ZS = 6.5;
const F = [0, 1]; while (F.length < 30) F.push(F.at(-1) + F.at(-2));
const SUP = s => String(s).replace(/\d/g, d => '⁰¹²³⁴⁵⁶⁷⁸⁹'[d]);
const SUB = s => String(s).replace(/\d/g, d => '₀₁₂₃₄₅₆₇₈₉'[d]);
function grnd(n) { let m = 2; while (F[m + 1] <= n) m++; const j = n - F[m];
  return { m, g: [[m, j, 'short'], [m - 1, F[m - 2] + j, 'medium'], [m - 2, F[m - 1] - j, 'long']] }; }
const xe = e => (EMAX - e) - 5, yn = n => (NMAX - n) * YS - 5.5;
const ROWS = [];
for (let n = 2; n <= NMAX; n++) for (const [e, c, r] of grnd(n).g) if (c > 0) ROWS.push({ n, e, c, x: xe(e), y: yn(n), h: c / n * ZS, r });
const PAL = {
  light: { short: '#c2410c', medium: '#0a8f6a', long: '#1456b8', ink: '#18212c', bg: '#ffffff', floor: '#eef1f6', muted: '#6b7686', rule: '#d6dde7', steel: '#5b6573', chain: '#3d4552' },
  dark: { short: '#ffb27a', medium: '#3fcf9a', long: '#8fc1ff', ink: '#dfe5ee', bg: '#14181f', floor: '#1c222c', muted: '#8a95a6', rule: '#303a49', steel: '#9aa5b6', chain: '#6d7889' } };
const SCREEN = { short: '#ffb27a', medium: '#3fcf9a', long: '#8fc1ff', bg: '#0b0f14', grid: '#18212b', bezel: '#2a313b', text: '#e6edf3', muted: '#7d8896' };
let P = PAL.light;
const rgb = h => [1, 3, 5].map(i => parseInt(h.slice(i, i + 2), 16));
const css = (a, al = 1) => `rgba(${a.map(Math.round).join(',')},${al})`;
const shade = (h, f) => css(rgb(h).map(v => v * f));
const mix = (h, f) => { const c = rgb(h), b = rgb(P.bg); return css(c.map((v, i) => b[i] + (v - b[i]) * f)); };
const alpha = (h, a) => css(rgb(h), a);

function axo(az, el) {
  const a = az * Math.PI / 180, l = el * Math.PI / 180, ca = Math.cos(a), sa = Math.sin(a), ce = Math.cos(l), se = Math.sin(l);
  return { p: (x, y, z) => [x * ca + y * sa, z * ce + (-x * sa + y * ca) * se],
    depth: (x, y, z) => (-x * sa + y * ca) * ce - z * se, v: [sa * ce, -ca * ce, se] };
}
function oblique(k, deg) {
  const c = k * Math.cos(deg * Math.PI / 180), s = k * Math.sin(deg * Math.PI / 180);
  return { p: (x, y, z) => [x + y * c, z + y * s], depth: (x, y, z) => y - c * x - s * z, v: [c, -1, s] };
}
function fit(V, pts, r) {
  const q = pts.map(p => V.p(...p)), xs = q.map(p => p[0]), ys = q.map(p => p[1]);
  const x0 = Math.min(...xs), x1 = Math.max(...xs), y0 = Math.min(...ys), y1 = Math.max(...ys);
  const s = Math.min(r[2] / (x1 - x0), r[3] / (y1 - y0));
  const ox = r[0] + (r[2] - s * (x1 - x0)) / 2 - s * x0, oy = r[1] + (r[3] - s * (y1 - y0)) / 2 + s * y1;
  V.s = s; V.S = (x, y, z) => { const [X, Y] = V.p(x, y, z); return [ox + s * X, oy - s * Y]; };
  V.order = ROWS.slice().sort((a, b) => V.depth(b.x, b.y, 0) - V.depth(a.x, a.y, 0));
  return V;
}

function poly(g, pts) { g.beginPath(); g.moveTo(...pts[0]); for (const p of pts.slice(1)) g.lineTo(...p); g.closePath(); }
function fillPoly(g, pts, fill, stroke, lw = 1) { poly(g, pts); if (fill) { g.fillStyle = fill; g.fill(); }
  if (stroke) { g.strokeStyle = stroke; g.lineWidth = lw; g.stroke(); } }
function line(g, a, b, col, lw = 1, dash = []) { g.beginPath(); g.moveTo(...a); g.lineTo(...b); g.strokeStyle = col; g.lineWidth = lw; g.setLineDash(dash); g.stroke(); g.setLineDash([]); }
function txt(g, s, x, y, size, col, align = 'center', weight = 400, font = 'system-ui, -apple-system, "Segoe UI", "DejaVu Sans", sans-serif') {
  g.font = `${weight} ${size}px ${font}`; g.fillStyle = col; g.textAlign = align; g.textBaseline = 'alphabetic'; g.fillText(s, x, y); }
const MONO = 'ui-monospace, "SF Mono", Menlo, Consolas, "DejaVu Sans Mono", monospace';

// a box: centre x,y, from z0 to z1, half sizes hw (x) and hd (y); faces that look away from the viewer are skipped
function box(g, V, x, y, z0, z1, hw, hd, col, edge) {
  const S = V.S, sides = [[[1, 0], [x + hw, y - hd], [x + hw, y + hd], .86], [[-1, 0], [x - hw, y + hd], [x - hw, y - hd], .86],
    [[0, 1], [x + hw, y + hd], [x - hw, y + hd], .7], [[0, -1], [x - hw, y - hd], [x + hw, y - hd], .7]];
  for (const [[nx, ny], a, b, f] of sides) {
    if (nx * V.v[0] + ny * V.v[1] <= 0) continue;
    const c = shade(col, f);
    fillPoly(g, [S(a[0], a[1], z0), S(b[0], b[1], z0), S(b[0], b[1], z1), S(a[0], a[1], z1)], c, edge || c, edge ? .7 : .6);
  }
  fillPoly(g, [S(x - hw, y - hd, z1), S(x + hw, y - hd, z1), S(x + hw, y + hd, z1), S(x - hw, y + hd, z1)], col, edge || col, edge ? .7 : .6);
}
const ROLE = r => P[r];
let THICK = 0.16;

// the stacks around a plane at row n0: passed rows solid, the cut row bright, rows ahead only faint roofs
function stacks(g, V, n0, plane, afterCut) {
  const hd = YS / 2 + .002, hw = THICK / 2;
  for (const r of V.order) if (r.n < n0) box(g, V, r.x, r.y, 0, r.h, hw, hd, mix(ROLE(r.r).slice(0), .5));
  plane();
  for (const r of V.order) if (r.n === n0) box(g, V, r.x, r.y, 0, r.h, hw, hd, ROLE(r.r), alpha(P.ink, .55));
  afterCut && afterCut();
  const S = V.S;
  for (const r of V.order) if (r.n > n0) {
    fillPoly(g, [S(r.x - hw, r.y - hd, r.h), S(r.x + hw, r.y - hd, r.h), S(r.x + hw, r.y + hd, r.h), S(r.x - hw, r.y + hd, r.h)], alpha(ROLE(r.r), .3), alpha(ROLE(r.r), .35), .8);
  }
}
function floor(g, V, x0, x1, y0, y1, ticksAt, alphaAt) {
  const S = V.S;
  fillPoly(g, [S(x0, y0, 0), S(x1, y0, 0), S(x1, y1, 0), S(x0, y1, 0)], P.floor);
  for (const n of [2, 13, 34, 89]) { const [px, py] = S(ticksAt, yn(n), 0); txt(g, String(n), px, py + 5, 15, P.muted); }
  if (alphaAt != null) for (let e = 0; e <= EMAX; e++) { const [px, py] = S(xe(e), alphaAt, 0); txt(g, 'α' + SUP(e), px, py + 14, 15, P.muted); }
}
const cut = n0 => grnd(n0).g.filter(([, c]) => c > 0);
// the three-distance window: markers on the plane's trace (filled where a stack is cut, hollow where it is empty)
function trace3D(g, V, yp, n0) {
  const S = V.S, { m } = grnd(n0), hit = new Map(cut(n0).map(([e, c, r]) => [e, r]));
  for (let e = 0; e <= EMAX; e++) {
    const [x, y] = S(xe(e), yp, 0); g.beginPath(); g.arc(x, y, hit.has(e) ? 5 : 3.5, 0, 7);
    if (hit.has(e)) { g.fillStyle = P[hit.get(e)]; g.fill(); } else { g.strokeStyle = alpha(P.muted, .8); g.lineWidth = 1.2; g.stroke(); }
  }
}
const hiE = n0 => Math.max(...cut(n0).map(c => c[0])), loE = n0 => Math.min(...cut(n0).map(c => c[0]));
// a bracket over the window of three neighbouring rungs, with the number of bars cut
function bracket(g, xa, xb, y, n0, col, size = 26) {
  const k = cut(n0).length;
  line(g, [xa, y + 8], [xa, y], col, 1.6); line(g, [xa, y], [xb, y], col, 1.6); line(g, [xb, y], [xb, y + 8], col, 1.6);
  txt(g, String(k), (xa + xb) / 2, y - 8, size, col, 'center', 700);
}

// ---------------------------------------------------------------- variant 1: gantry, drag chain, monitor
function drawA(g, N) {
  const V = drawA.V || (drawA.V = fit(axo(30, 27), [[-6.6, -6.6, 0], [7.2, -6.6, 0], [7.2, 6.6, 0], [-6.6, 6.6, 0], [-6.6, 6.6, 5.3], [7, 6.6, 5.3], [-6.6, -6.6, 5.3], [7, -6.6, 5.3]], [40, 18, 820, 590]));
  const S = V.S, n0 = Math.round(N), yp = yn(N), zt = 4.75, XR = 6.15, XC = 6.85;
  floor(g, V, -6.6, 6.6, -6.4, 6.4, -7.3, -7.0);
  for (const x of [-XR, XR]) for (const d of [-.07, .07]) line(g, S(x + d, -6.6, 0), S(x + d, 6.6, 0), P.steel, 1.6);
  const leg = x => { box(g, V, x, yp, 0, .22, .26, .34, P.steel); box(g, V, x, yp, .22, zt, .12, .12, P.steel); };
  const sheet = () => {
    const a = S(-XR + .12, yp, zt), b = S(XR - .12, yp, zt), c = S(XR - .12, yp, 0), d = S(-XR + .12, yp, 0);
    const gr = g.createLinearGradient(0, a[1], 0, d[1]);
    gr.addColorStop(0, alpha(P.ink, .26)); gr.addColorStop(1, alpha(P.ink, .04));
    fillPoly(g, [a, b, c, d], gr);
  };
  stacks(g, V, n0, () => { leg(-XR); sheet(); }, () => {
    for (const [e, c] of cut(n0)) { const h = c / n0 * ZS, x = xe(e); line(g, S(x, yp, 0), S(x, yp, h), P.bg, 2.2); }
    trace3D(g, V, yp, n0);
    leg(XR);
    box(g, V, 0, yp, zt, zt + .32, XR + .16, .16, P.steel);
    box(g, V, 0, yp, zt - .12, zt, 1.2, .1, P.chain);
  });
  // drag chain in the plane x = XC: fixed end near, lower run, bend, upper run back to the gantry
  const Fy = -6.4, r = .32, z0 = .06, B = (Fy + yp) / 2 + (5.6 - Fy) / 2 + .35, pts = [];
  for (let y = Fy; y <= B; y += .1) pts.push([XC, y, z0]);
  for (let k = 0; k <= 16; k++) { const t = -Math.PI / 2 + Math.PI * k / 16; pts.push([XC, B + r * Math.cos(t), z0 + r + r * Math.sin(t)]); }
  for (let y = B; y >= yp; y -= .1) pts.push([XC, y, z0 + 2 * r]);
  pts.push([XC, yp, z0 + 2 * r]);
  line(g, S(XR + .12, yp, .9), S(XC, yp, z0 + 2 * r), P.steel, 4);
  g.beginPath(); pts.forEach((p, i) => g[i ? 'lineTo' : 'moveTo'](...S(...p)));
  g.strokeStyle = P.chain; g.lineWidth = 9; g.lineJoin = 'round'; g.stroke();
  g.strokeStyle = P.bg; g.lineWidth = 9; g.setLineDash([1.4, 5.2]); g.stroke(); g.setLineDash([]);
  box(g, V, XC, Fy, 0, .45, .26, .3, P.chain);
  txt(g, 'N = ' + n0, ...S(XR + .3, yp, zt + .9), 20, P.ink, 'left', 600);
  // monitor
  const mx = 70, my = 652, mw = 760, mh = 290, [cx, cy] = S(XC, Fy, .4);
  g.beginPath(); g.moveTo(cx, cy); g.bezierCurveTo(cx + 40, cy + 40, mx + mw - 40, my - 60, mx + mw - 60, my);
  g.strokeStyle = P.chain; g.lineWidth = 4; g.stroke();
  g.beginPath(); g.roundRect(mx, my, mw, mh, 16); g.fillStyle = SCREEN.bezel; g.fill();
  const ix = mx + 16, iy = my + 16, iw = mw - 32, ih = mh - 32;
  g.beginPath(); g.roundRect(ix, iy, iw, ih, 6); g.fillStyle = SCREEN.bg; g.fill();
  const base = iy + ih - 40, top = iy + 92, step = (iw - 60) / EMAX, bx = e => ix + 30 + (EMAX - e) * step, hs = (base - top) / .7;
  for (let k = 0; k <= 7; k++) line(g, [ix + 12, base - k * hs * .1], [ix + iw - 12, base - k * hs * .1], SCREEN.grid, 1);
  for (let e = 0; e <= EMAX; e++) { line(g, [bx(e), top - 6], [bx(e), base], SCREEN.grid, 1); txt(g, 'α' + SUP(e), bx(e), base + 26, 15, SCREEN.muted); }
  line(g, [ix + 12, base], [ix + iw - 12, base], SCREEN.muted, 1.2);
  const { m } = grnd(n0), fib = F.includes(n0);
  txt(g, 'N = ' + n0 + (fib ? ' = F' + SUB(m) : ''), ix + 18, iy + 34, 22, SCREEN.text, 'left', 500, MONO);
  g.beginPath(); g.arc(ix + iw - 22, iy + 26, 5, 0, 7); g.fillStyle = SCREEN.medium; g.fill();
  const bw = Math.max(8, THICK * 62), { m: mm } = grnd(n0);
  bracket(g, bx(hiE(n0)) - step * .42, bx(loE(n0)) + step * .42, top - 14, n0, SCREEN.text, 24);
  for (const [e, c, r] of cut(n0)) {
    const h = c / n0 * hs;
    g.fillStyle = SCREEN[r]; g.fillRect(bx(e) - bw / 2, base - h, bw, h);
    txt(g, String(c), bx(e), base - h - 9, 17, SCREEN[r], 'center', 500, MONO);
  }
}

// ---------------------------------------------------------------- variant 2: section A-A, callout lines
function drawB(g, N) {
  const V = drawB.V || (drawB.V = fit(axo(30, 27), [[-7.6, -6.6, 0], [7.4, -6.6, 0], [7.4, 6.6, 0], [-7.6, 6.6, 0], [-6.6, 6.6, 5.2], [6.6, 6.6, 5.2], [-6.6, -6.6, 5.2], [6.6, -6.6, 5.2]], [40, 18, 820, 560]));
  const S = V.S, n0 = Math.round(N), yp = yn(N), zt = 4.75, X = 6.3;
  floor(g, V, -6.3, 6.3, -6.4, 6.4, -7.0, -7.0);
  const corners = [S(-X, yp, zt), S(X, yp, zt), S(X, yp, 0), S(-X, yp, 0)];
  stacks(g, V, n0, () => fillPoly(g, corners, alpha(P.ink, .07)), () => { fillPoly(g, corners, null, alpha(P.ink, .75), 1.1); trace3D(g, V, yp, n0); });
  // section marks on the floor: thick open strokes, arrows towards the direction of view (+y), letter A
  for (const sx of [-1, 1]) {
    const a = S(sx * (X + .25), yp, 0), b = S(sx * (X + 1.25), yp, 0);
    line(g, a, b, P.ink, 4);
    const t = S(sx * (X + 1.25), yp + 1.05, 0), d = [t[0] - b[0], t[1] - b[1]], L = Math.hypot(...d), u = [d[0] / L, d[1] / L];
    line(g, b, t, P.ink, 1.4);
    fillPoly(g, [t, [t[0] - 13 * u[0] - 5 * u[1], t[1] - 13 * u[1] + 5 * u[0]], [t[0] - 13 * u[0] + 5 * u[1], t[1] - 13 * u[1] - 5 * u[0]]], P.ink);
    txt(g, 'А', t[0] + sx * 14, t[1] + 6, 20, P.ink, 'center', 600);
  }
  // the sheet A-A below
  const px = 60, py = 640, pw = 780, ph = 300, base = py + ph - 46, top = py + 86, cl = px + 40, cr = px + pw - 40;
  const hz = (base - top) / zt, sheetX = x => cl + (x + X) / (2 * X) * (cr - cl);
  const target = [[cl, top], [cr, top], [cr, base], [cl, base]];
  corners.forEach((c, i) => line(g, c, target[i], alpha(P.muted, .8), 1, [14, 4, 2, 4]));
  for (const [e, c, r] of cut(n0)) { const h = c / n0 * ZS; line(g, S(xe(e), yp, h), [sheetX(xe(e)), base - h * hz], alpha(P[r], .45), 1); }
  fillPoly(g, [[px, py], [px + pw, py], [px + pw, py + ph], [px, py + ph]], P.bg, P.ink, 1.2);
  fillPoly(g, target, null, alpha(P.muted, .5), 1);
  txt(g, 'А–А', px + pw / 2, py + 34, 22, P.ink, 'center', 600);
  txt(g, 'N = ' + n0 + (F.includes(n0) ? ' = F' + SUB(grnd(n0).m) : ''), px + pw - 20, py + 34, 17, P.muted, 'right', 500, MONO);
  const bw = Math.max(6, THICK * hz * 1.2), st = (cr - cl) / (2 * X), mB = grnd(n0).m;
  bracket(g, sheetX(xe(hiE(n0))) - st * .42, sheetX(xe(loE(n0))) + st * .42, top - 22, n0, P.ink, 22);
  for (let e = 0; e <= EMAX; e++) txt(g, 'α' + SUP(e), sheetX(xe(e)), base + 26, 15, P.muted);
  for (const [e, c, r] of cut(n0)) {
    const h = c / n0 * ZS * hz, x = sheetX(xe(e));
    g.fillStyle = P[r]; g.fillRect(x - bw / 2, base - h, bw, h);
    txt(g, String(c), x, base - h - 9, 17, P[r], 'center', 600);
  }
}

// ---------------------------------------------------------------- variant 3: oblique view, true-size section, display on a carriage
function drawC(g, N) {
  const zt = 5.0;
  const V = drawC.V || (drawC.V = fit(oblique(.5, 45), [[-7.2, -6.4, 0], [6.4, -6.4, 0], [6.4, 6.4, 0], [-7.2, 6.4, 0], [-6.2, 6.4, zt], [6.2, 6.4, zt], [6.2, -6.4, 0]], [30, 14, 840, 480]));
  const S = V.S, s = V.s, n0 = Math.round(N), yp = yn(N), X = 6.0;
  floor(g, V, -6.4, 6.4, -6.4, 6.4, -6.9, null);
  const corners = [S(-X, yp, zt), S(X, yp, zt), S(X, yp, 0), S(-X, yp, 0)];
  stacks(g, V, n0, () => fillPoly(g, corners, alpha(P.ink, .07)), () => { fillPoly(g, corners, null, alpha(P.ink, .8), 1.2); trace3D(g, V, yp, n0); });
  const pTop = 596, pL = corners[3][0], pR = corners[2][0], base = pTop + 66 + zt * s, pB = base + 38;
  // linking rods, sleeves fixed to the display
  for (const [x, y] of [corners[3], corners[2]]) {
    line(g, [x, y], [x, pTop], P.steel, 2);
    g.fillStyle = P.steel; g.fillRect(x - 4, pTop - 54, 8, 54);
  }
  // projection lines from each cut bar to its copy
  for (const [e, c, r] of cut(n0)) { const h = c / n0 * ZS, [x, y] = S(xe(e), yp, h); line(g, [x, y], [x, base - h * s], alpha(P[r], .7), 1.2, [6, 5]); }
  // guide rail
  const travel = [S(-X, yn(89), 0)[0], S(X, yn(2), 0)[0]];
  line(g, [travel[0] - 20, pB + 22], [travel[1] + 20, pB + 22], P.steel, 3);
  for (const t of [travel[0] - 20, travel[1] + 20]) { g.fillStyle = P.steel; g.fillRect(t - 3, pB + 12, 6, 20); }
  g.fillStyle = P.steel; g.fillRect((pL + pR) / 2 - 50, pB, 100, 16);
  fillPoly(g, [[pL, pTop], [pR, pTop], [pR, pB], [pL, pB]], P.bg, P.ink, 1.4);
  line(g, [pL + 10, base], [pR - 10, base], P.muted, 1);
  txt(g, 'N = ' + n0 + (F.includes(n0) ? ' = F' + SUB(grnd(n0).m) : ''), pL + 14, pTop + 26, 17, P.ink, 'left', 500, MONO);
  for (let e = 0; e <= EMAX; e++) txt(g, 'α' + SUP(e), S(xe(e), yp, 0)[0], base + 24, 14, P.muted);
  const bw = Math.max(3, THICK * s), mC = grnd(n0).m;
  bracket(g, S(xe(hiE(n0)), yp, 0)[0] - s * .42, S(xe(loE(n0)), yp, 0)[0] + s * .42, pTop + 56, n0, P.ink, 20);
  for (const [e, c, r] of cut(n0)) {
    const h = c / n0 * ZS * s, x = S(xe(e), yp, 0)[0];
    g.fillStyle = P[r]; g.fillRect(x - bw / 2, base - h, bw, h);
    txt(g, String(c), x + bw / 2 + 4, base - h + 14, 16, P[r], 'left', 600);
  }
}


window.SectionDevices = {
  W, H, NAMES: ['portal', 'drafting', 'carriage'], draw: [drawA, drawB, drawC],
  skin: s => { P = PAL[s === 'dark' ? 'dark' : 'light']; },
  thick: t => { THICK = t; },
  at: t => 2 + 87 * (1 - Math.cos(2 * Math.PI * t)) / 2,
};
})();
