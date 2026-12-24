#!/usr/bin/env node
// The shortest networks in space for docs/torricelli.*.md §10 and §11: the corners of a cube, and ten cities joined by
// straight tunnels inside the Earth. Writes site/projects/torricelli/steiner-data.js, read by steiner3d.html there.
// Plain Node, no packages; run by hand, the result is committed:
//
//   npm pack world-atlas@2.0.2 && tar xzf world-atlas-2.0.2.tgz      # the coastline: Natural Earth 1:110m, public domain
//   node scripts/steiner_networks.js package/land-110m.json
//
// How: every full network of n points is grown one point at a time, by splitting an edge with a new junction (Smith,
// 1992): 3 points have one, n points (2n-5)!! of them. For a fixed scheme the length is a convex function of the
// junctions, so the best positions are found by iteration. Adding a point never shortens the best network of a scheme,
// so a scheme longer than the best complete network is dropped with everything that grows from it.
'use strict';
const fs = require('fs'), path = require('path');

const R = 6371;            // km, the Earth as a ball
const MARGIN = 1.01;       // a partial scheme is dropped only when it is 1% too long: its length is found approximately
const dist = (a, b) => Math.hypot(a[0] - b[0], a[1] - b[1], a[2] - b[2]);
const total = (pts, edges) => edges.reduce((s, [a, b]) => s + dist(pts[a], pts[b]), 0);

/** The minimum spanning tree (Prim): the best network without junctions. */
function spanningTree(P) {
  const seen = [0], edges = [];
  while (seen.length < P.length) {
    let best = [Infinity];
    for (const i of seen) for (let j = 0; j < P.length; j++)
      if (!seen.includes(j) && dist(P[i], P[j]) < best[0]) best = [dist(P[i], P[j]), i, j];
    seen.push(best[2]);
    edges.push([best[1], best[2]]);
  }
  return edges;
}

/**
 * Moves the junctions pts[n..] of a fixed scheme to their best places and returns its length. Each step solves the
 * weighted-average equations of all junctions together (Weiszfeld's iteration for a tree); eps smooths 1/length.
 */
function relax(pts, edges, n, tol) {
  const m = pts.length - n;
  let len = total(pts, edges), eps = 0.1;
  for (let it = 0; it < 3000; it++) {
    const A = Array.from({ length: m }, () => new Float64Array(m + 3));
    for (const [a, b] of edges) {
      const w = 1 / Math.sqrt(dist(pts[a], pts[b]) ** 2 + eps * eps);
      for (const [i, j] of [[a, b], [b, a]]) if (i >= n) {
        A[i - n][i - n] += w;
        if (j >= n) A[i - n][j - n] -= w;
        else for (let k = 0; k < 3; k++) A[i - n][m + k] += w * pts[j][k];
      }
    }
    for (let i = 0; i < m; i++) for (let r = 0; r < m; r++) if (r !== i) {
      const f = A[r][i] / A[i][i];
      if (f) for (let k = i; k < m + 3; k++) A[r][k] -= f * A[i][k];
    }
    for (let i = 0; i < m; i++) pts[n + i] = [0, 1, 2].map(k => A[i][m + k] / A[i][i]);
    const now = total(pts, edges);
    if (eps <= 1e-7 && Math.abs(len - now) < tol) return now;
    len = now;
    eps = Math.max(1e-7, eps * 0.6);
  }
  return len;
}

/** All shortest networks of the points P: [{ length, pts, edges }], pts = P and then the junctions. */
function shortest(P) {
  const n = P.length, order = [0];
  while (order.length < n) {          // the farthest point next: long partial networks are dropped early
    const gap = P.map((p, j) => order.includes(j) ? -1 : Math.min(...order.map(i => dist(P[i], p))));
    order.push(gap.indexOf(Math.max(...gap)));
  }
  const T = order.map(i => P[i]), found = [];
  let best = total(P, spanningTree(P)), schemes = 0;
  (function grow(k, edges, pts) {
    schemes++;
    if (k === n) {
      const q = pts.slice(), length = relax(q, edges, n, 1e-11);
      best = Math.min(best, length);
      found.push({ length, pts: q, edges });
      return;
    }
    const s = n + k - 2, next = [];
    edges.forEach(([a, b], i) => {
      const e = edges.filter((_, j) => j !== i).concat([[a, s], [b, s], [k, s]]), q = pts.slice();
      q[s] = [0, 1, 2].map(c => (q[a][c] + q[b][c] + q[k][c]) / 3);
      const length = relax(q, e, n, 1e-5);
      if (length < best * MARGIN) next.push({ length, e, q });
    });
    next.sort((x, y) => x.length - y.length)
      .forEach(x => { if (x.length < best * MARGIN) grow(k + 1, x.e, x.q); });
  })(3, [[0, n], [1, n], [2, n]], [...T, [0, 1, 2].map(c => (T[0][c] + T[1][c] + T[2][c]) / 3)]);
  return {
    schemes,
    networks: found.filter(f => f.length < best * (1 + 1e-7)).map(f => ({
      length: f.length,
      pts: [...P, ...f.pts.slice(n)],
      edges: f.edges.map(e => e.map(i => i < n ? order[i] : i)),
    })),
  };
}

/** The drawn network: junctions that sit on a point are merged with it. */
function merged({ length, pts, edges }, n, eps = 1e-3) {
  const id = pts.map((_, i) => i), root = i => id[i] === i ? i : root(id[i]);
  for (const [a, b] of edges) if (dist(pts[a], pts[b]) < eps) {
    const x = root(a), y = root(b);
    if (x !== y) id[Math.max(x, y)] = Math.min(x, y);
  }
  const e = edges.map(p => p.map(root)).filter(([a, b]) => a !== b);
  const keep = pts.map((_, i) => i).filter(i => i < n || e.some(p => p.includes(i)));
  return { length, pts: keep.map(i => pts[i]), edges: e.map(p => p.map(i => keep.indexOf(i))) };
}

const round = (x, d) => Number(x.toFixed(d)) + 0;
const shape = (net, d) => ({ pts: net.pts.map(p => p.map(x => round(x, d))), edges: net.edges });

// ---- The cube --------------------------------------------------------------------------------------------------------
const corners = Array.from({ length: 8 }, (_, i) => [i & 1, i >> 1 & 1, i >> 2 & 1]);
const cube = shortest(corners);
const key = net => net.edges.map(e => e.map(i => net.pts[i].map(x => round(x, 3)).join()).sort().join('|')).sort().join(';');
/** The network that looks like the square's from above (all junctions at half the height) comes first. */
const flat = net => net.pts.slice(8).every(p => Math.abs(p[2] - 0.5) < 1e-3);
const cubes = [...new Map(cube.networks.map(s => merged(s, 8)).map(s => [key(s), s])).entries()]
  .map(e => e[1]).sort((a, b) => flat(b) - flat(a));
console.log('cube: spanning tree', total(corners, spanningTree(corners)), 'shortest', cubes[0].length,
  '1+3√3 =', 1 + 3 * Math.sqrt(3), 'networks', cubes.length, 'schemes looked at', cube.schemes);

// ---- The Earth -------------------------------------------------------------------------------------------------------
const CITIES = [   // latitude, longitude, ru, en
  [55.76, 37.62, 'Москва', 'Moscow'], [40.71, -74.01, 'Нью-Йорк', 'New York'], [39.90, 116.41, 'Пекин', 'Beijing'],
  [28.61, 77.21, 'Дели', 'Delhi'], [-26.20, 28.05, 'Йоханнесбург', 'Johannesburg'], [51.51, -0.13, 'Лондон', 'London'],
  [41.01, 28.98, 'Стамбул', 'Istanbul'], [-22.91, -43.17, 'Рио-де-Жанейро', 'Rio de Janeiro'],
  [-33.87, 151.21, 'Сидней', 'Sydney'], [21.31, -157.86, 'Гонолулу', 'Honolulu'],
];
const xyz = (lat, lon) => {
  const a = lat * Math.PI / 180, o = lon * Math.PI / 180;
  return [Math.cos(a) * Math.cos(o), Math.cos(a) * Math.sin(o), Math.sin(a)];
};
const places = CITIES.map(c => xyz(c[0], c[1]));
const ball = shortest(places), net = merged(ball.networks[0], places.length);
const straight = spanningTree(places);
/** The smallest distance from the Earth's centre to a tunnel. */
const nearest = (a, b) => {
  const d = a.map((x, k) => b[k] - x), t = -a.reduce((s, x, k) => s + x * d[k], 0) / d.reduce((s, x) => s + x * x, 0);
  return Math.hypot(...a.map((x, k) => x + Math.min(1, Math.max(0, t)) * d[k]));
};
const name = i => i < CITIES.length ? CITIES[i][3] : 'junction ' + (i - CITIES.length + 1);
console.log('Earth: spanning tree', total(places, straight) * R, 'km, shortest', net.length * R, 'km, schemes looked at', ball.schemes);
net.edges.forEach(([a, b]) => console.log(`  ${name(a)} – ${name(b)}: ${(dist(net.pts[a], net.pts[b]) * R).toFixed(0)} km,`
  + ` down to ${((1 - nearest(net.pts[a], net.pts[b])) * R).toFixed(0)} km`));
net.pts.slice(CITIES.length).forEach((p, i) => {
  const r = Math.hypot(...p), nb = net.edges.filter(e => e.includes(CITIES.length + i)).map(e => net.pts[e[0] === CITIES.length + i ? e[1] : e[0]]);
  const u = nb.map(q => q.map((x, k) => (x - p[k]) / dist(p, q)));
  const angles = u.map((v, k) => Math.acos(v.reduce((s, x, c) => s + x * u[(k + 1) % 3][c], 0)) * 180 / Math.PI);
  console.log(`  junction ${i + 1}: ${(Math.asin(p[2] / r) * 180 / Math.PI).toFixed(1)}, ${(Math.atan2(p[1], p[0]) * 180 / Math.PI).toFixed(1)},`
    + ` depth ${((1 - r) * R).toFixed(0)} km, angles ${angles.map(a => a.toFixed(2)).join(' ')}`);
});

// ---- The coastline: TopoJSON to rings of tenths of a degree [lon, lat, lon, lat, ...] ----------------------------------
const topo = JSON.parse(fs.readFileSync(process.argv[2], 'utf8')), { scale, translate } = topo.transform;
const arcs = topo.arcs.map(arc => {
  let x = 0, y = 0;
  return arc.map(([dx, dy]) => [(x += dx) * scale[0] + translate[0], (y += dy) * scale[1] + translate[1]]);
});
const land = topo.objects.land.geometries.flatMap(g => g.type === 'Polygon' ? [g.arcs] : g.arcs)
  .flatMap(polygon => polygon.map(ring => ring.flatMap((i, k) => {
    const arc = i < 0 ? arcs[~i].slice().reverse() : arcs[i];
    return k ? arc.slice(1) : arc;
  }).flatMap(([lon, lat]) => [Math.round(lon * 10), Math.round(lat * 10)])));

const out = path.join(__dirname, '../site/projects/torricelli/steiner-data.js');
fs.writeFileSync(out, `// Written by scripts/steiner_networks.js. Coastline: Natural Earth 1:110m (public domain).
window.STEINER = ${JSON.stringify({
    cube: cubes.map(s => shape(s, 4)),
    earth: { cities: CITIES.map(c => ({ ru: c[2], en: c[3] })), ...shape(net, 5) },
    land,
  }).replace(/"(\w+)":/g, '$1:')};
`);
console.log(path.relative(process.cwd(), out), fs.statSync(out).size, 'bytes');
