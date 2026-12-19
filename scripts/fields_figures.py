"""The figures of docs/golden-fields.<lang>.md, written as SVG into docs/figures/fields-*.svg.

    usage:  python3 scripts/fields_figures.py        (from the repository root; plain Python 3, no packages)

The conventions of scripts/golden_figures.py (whose helpers are imported): no words in a figure, colours from the skin
through CSS variables with fallbacks. Shading is a black overlay of varying opacity on the skin's colour, so it darkens
on light and dark skins alike. The random points and the random fields use seeded generators, so the files do not
change from run to run. The rough surfaces of §8 are pictures, not figures: scripts/fields_render.py draws them.
"""
import cmath
import math
import os
import random

from golden_figures import ALPHA, A, B, C, INK, GRID, save, text, line, f1

N_SQ = 377                           # points in the square and disc panels


def root(d):
    """The generalised golden ratio for dimension d: the positive root of x^(d+1) = x + 1 (d = 1 gives phi)."""
    g = 1.0
    for _ in range(200):
        g = (1 + g) ** (1 / (d + 1))
    return g


PLASTIC = root(2)                    # 1.3247..., x^3 = x + 1


def r2(k):
    return (0.5 + k / PLASTIC) % 1, (0.5 + k / PLASTIC ** 2) % 1


def dots(pts, r=1.6, color=INK):
    d = "".join(f"M{f1(x - r)} {f1(y)}a{r} {r} 0 1 0 {2 * r} 0a{r} {r} 0 1 0 {-2 * r} 0" for x, y in pts)
    return f'<path d="{d}" style="fill:{color}"/>'


def frame(x, y, s):
    return f'<rect x="{f1(x)}" y="{f1(y)}" width="{f1(s)}" height="{f1(s)}" style="fill:none;stroke:{GRID};stroke-width:1"/>'


# --------------------------------------------------------------------------------------------- points: square, disc

def square():
    W, H, s, gap = 640, 176, 140, 20
    x0 = (W - 4 * s - 3 * gap) / 2
    rnd = random.Random(3)
    sets = [[((k * ALPHA) % 1, (k * ALPHA) % 1) for k in range(N_SQ)],
            [r2(k) for k in range(N_SQ)],
            [((k + 0.5) / N_SQ, (k * ALPHA) % 1) for k in range(N_SQ)],
            [(rnd.random(), rnd.random()) for _ in range(N_SQ)]]
    parts = []
    for i, pts in enumerate(sets):
        px, py = x0 + i * (s + gap), 18
        parts.append(frame(px, py, s))
        parts.append(dots([(px + x * s, py + (1 - y) * s) for x, y in pts], 1.3, A if i < 3 else INK))
    save("fields-square.svg", W, H, parts)


def disc():
    W, H, s, gap = 640, 176, 140, 20
    x0 = (W - 4 * s - 3 * gap) / 2
    rnd = random.Random(4)
    pol = [[((k * ALPHA) % 1, (k * ALPHA) % 1) for k in range(N_SQ)],
           [r2(k) for k in range(N_SQ)],
           [(math.sqrt((k + 0.5) / N_SQ), (k * ALPHA) % 1) for k in range(N_SQ)],
           [(math.sqrt(rnd.random()), rnd.random()) for _ in range(N_SQ)]]
    parts = []
    for i, pts in enumerate(pol):
        cx, cy, R = x0 + i * (s + gap) + s / 2, 18 + s / 2, s / 2
        parts.append(f'<circle cx="{f1(cx)}" cy="{f1(cy)}" r="{f1(R)}" style="fill:none;stroke:{GRID};stroke-width:1"/>')
        xy = [(cx + R * r * math.cos(2 * math.pi * t), cy - R * r * math.sin(2 * math.pi * t)) for r, t in pts]
        parts.append(dots(xy, 1.3, A if i < 3 else INK))
    save("fields-disc.svg", W, H, parts)


# ------------------------------------------------------------------------------------------- the bumps: 3D bar grid

def bars_grid(parts, dev, ox, oy, scale, hz):
    """Bars of dev[i][j] (up or down from the floor) in an oblique view: column i to the right, row j to the back."""
    m = len(dev)
    ex, ey, sk = scale, scale * 0.42, 0.9
    P = lambda i, j, z: (ox + i * ex + j * ey * sk, oy - j * ey - z * hz)
    q = [P(0, 0, 0), P(m, 0, 0), P(m, m, 0), P(0, m, 0)]
    parts.append(f'<path d="M{"L".join(f1(x) + " " + f1(y) for x, y in q)}Z" style="fill:{GRID};fill-opacity:.35;'
                 f'stroke:{INK};stroke-width:0.6"/>')
    w = 0.18
    for j in reversed(range(m)):                         # back rows first, left to right: the right faces show
        for i in range(m):
            h = dev[i][j]
            a0, a1, b0, b1 = i + w, i + 1 - w, j + w, j + 1 - w
            top = [P(a0, b0, h), P(a1, b0, h), P(a1, b1, h), P(a0, b1, h)]
            fr = [P(a0, b0, 0), P(a1, b0, 0), P(a1, b0, h), P(a0, b0, h)]
            rs = [P(a1, b0, 0), P(a1, b1, 0), P(a1, b1, h), P(a1, b0, h)]
            up = "u" if h >= 0 else "d"
            faces = ((fr, "f"), (rs, "s"), (top, "t")) if h >= 0 else ((top, "t"), (rs, "s"), (fr, "f"))
            for poly_, cls in faces:
                parts.append(f'<path class="b{up}{cls}" d="M{"L".join(f1(x) + " " + f1(y) for x, y in poly_)}Z"/>')


def bumps():
    n, m = 1597, 10
    rnd = random.Random(11)
    sets = [[(rnd.random(), rnd.random()) for _ in range(n)],
            [((k + 0.5) / n, (k * ALPHA) % 1) for k in range(n)]]
    W, H = 640, 250
    parts = [f"<style>.but,.buf,.bus{{fill:{A}}}.bdt,.bdf,.bds{{fill:{B}}}"
             ".buf,.bus,.bdf,.bds{stroke:#000;stroke-opacity:.2;stroke-width:.3}"
             ".buf,.bdf{fill-opacity:.8}.bus,.bds{fill-opacity:.6}</style>"]
    for s, pts in enumerate(sets):
        cnt = [[0] * m for _ in range(m)]
        for x, y in pts:
            cnt[min(m - 1, int(x * m))][min(m - 1, int(y * m))] += 1
        print("  counts", ["random", "golden"][s], min(map(min, cnt)), max(map(max, cnt)))
        mean = n / m / m
        bars_grid(parts, [[c - mean for c in col] for col in cnt], 25 + s * 320, 175, 20, 3.2)
    save("fields-bumps.svg", W, H, parts)


# ---------------------------------------------------------------------------------- the spectrum of a point pattern

def spectrum():
    n, K, cell = 987, 40, 2.2
    rnd = random.Random(5)
    sets = [[(rnd.random(), rnd.random()) for _ in range(n)],
            [r2(k) for k in range(n)],
            [((k + 0.5) / n, (k * ALPHA) % 1) for k in range(n)]]
    W, H = 640, 200
    side = (2 * K + 1) * cell
    gap = (W - 3 * side) / 4
    parts = []
    for p, pts in enumerate(sets):
        ox, oy = gap + p * (side + gap), (H - side) / 2
        # e^{2 pi i h x} for all h from the powers of e^{2 pi i x}
        ex = [cmath.exp(2j * math.pi * x) for x, _ in pts]
        ey = [cmath.exp(2j * math.pi * y) for _, y in pts]
        levels = {}
        for h1 in range(-K, K + 1):
            px = [e ** h1 for e in ex]
            for h2 in range(-K, K + 1):
                if h1 == 0 and h2 == 0:
                    continue
                s = sum(a * b ** h2 for a, b in zip(px, ey))
                S = abs(s) ** 2 / n
                lev = min(8, int(round(S / 2 * 8)))
                if lev:
                    levels.setdefault(lev, []).append((h1, h2))
        parts.append(f'<rect x="{f1(ox)}" y="{f1(oy)}" width="{f1(side)}" height="{f1(side)}" '
                     f'style="fill:none;stroke:{GRID};stroke-width:1"/>')
        for lev, hs in sorted(levels.items()):
            d = "".join(f"M{f1(ox + (h1 + K) * cell)} {f1(oy + (K - h2) * cell)}h{cell}v{cell}h-{cell}Z" for h1, h2 in hs)
            parts.append(f'<path d="{d}" style="fill:{INK};fill-opacity:{lev / 8:.3f}"/>')
        cx, cy = ox + (K + 0.5) * cell, oy + (K + 0.5) * cell
        parts.append(f'<circle cx="{f1(cx)}" cy="{f1(cy)}" r="{f1(cell * 0.9)}" style="fill:none;stroke:{B};stroke-width:1.2"/>')
    save("fields-spectrum.svg", W, H, parts)


# ----------------------------------------------------------------------------------------- fields on a 64 x 64 torus

NT = 64


def dft_rows(a, sign):
    n = len(a)
    w = [cmath.exp(sign * 2j * math.pi * k / n) for k in range(n)]
    return [[sum(row[j] * w[(j * k) % n] for j in range(n)) for k in range(n)] for row in a]


def idft2(z):
    t = dft_rows(z, 1)
    t = [list(c) for c in zip(*t)]
    t = dft_rows(t, 1)
    return [list(c) for c in zip(*t)]


def freq(i):
    return i if i <= NT // 2 else i - NT


def spectrum_of(kind, ell=6.0, nu=1.5, kappa=0.25):
    S = [[0.0] * NT for _ in range(NT)]
    for i in range(NT):
        for j in range(NT):
            if i == 0 and j == 0:
                continue
            r = math.hypot(freq(i), freq(j))
            if kind == "white":
                S[i][j] = 1.0
            elif kind == "markov":
                S[i][j] = 1 / (kappa ** 2 + 4 * math.sin(math.pi * i / NT) ** 2 + 4 * math.sin(math.pi * j / NT) ** 2)
            elif kind == "product":                                # two 1D Markov chains multiplied: exp(-|dx| - |dy|)
                one = lambda h: 1 / (1 + (2 * math.pi * h * ell / NT) ** 2)
                S[i][j] = one(freq(i)) * one(freq(j))
            elif kind == "square":                                 # white noise through the 2D sin(x)/x: a square band
                S[i][j] = 1.0 if abs(freq(i)) <= ell and abs(freq(j)) <= ell else 0.0
            elif kind == "disc":                                   # ... through its round cousin: a disc band
                S[i][j] = 1.0 if r <= ell else 0.0
            else:
                S[i][j] = (1 + (2 * math.pi * r * ell / NT) ** 2) ** (-(nu + 1))
    return S


def half(i, j):
    """One frequency of each pair (h, -h): the upper half plane and half of the axis."""
    fi, fj = freq(i), freq(j)
    return fj > 0 or (fj == 0 and fi > 0) or (fj == NT // 2 and fi < 0) or (fi == NT // 2 and fj == 0)


def synth(S, phases, amps=None):
    """A real field from the spectrum S: Z(h) = sqrt(S) * amp * e^{i phase} on one half, its conjugate on the other."""
    z = [[0j] * NT for _ in range(NT)]
    for i in range(NT):
        for j in range(NT):
            if half(i, j):
                a = math.sqrt(S[i][j]) * (amps[i][j] if amps else 1.0)
                v = a * cmath.exp(1j * phases[i][j])
                z[i][j] = v
                z[(-i) % NT][(-j) % NT] = v.conjugate()
    f = [[v.real for v in row] for row in idft2(z)]
    m = sum(map(sum, f)) / NT ** 2
    sd = math.sqrt(sum((v - m) ** 2 for row in f for v in row) / NT ** 2)
    return [[(v - m) / sd for v in row] for row in f], z


def random_phases(seed):
    rnd = random.Random(seed)
    ph = [[2 * math.pi * rnd.random() for _ in range(NT)] for _ in range(NT)]
    am = [[math.sqrt(-math.log(1 - rnd.random())) for _ in range(NT)] for _ in range(NT)]   # Rayleigh: |complex normal|
    return ph, am


def golden_phases(power):
    """2 pi frac(alpha * j^power), j = the frequency's number row by row."""
    return [[2 * math.pi * ((ALPHA * ((i * NT + j) ** power)) % 1) for j in range(NT)] for i in range(NT)]


def heightmap(parts, f, ox, oy, size, color=A, profile=True):
    """The field as a map (more colour = higher) and, under it, the profile along the middle row.
    Neighbouring cells of one level in a column are drawn as one rectangle."""
    n = len(f)
    c = size / n
    levels = {}
    for i in range(n):
        j = 0
        while j < n:
            lev = max(0, min(9, int((f[i][j] + 2.5) / 5 * 10)))
            j1 = j
            while j1 + 1 < n and max(0, min(9, int((f[i][j1 + 1] + 2.5) / 5 * 10))) == lev:
                j1 += 1
            levels.setdefault(lev, []).append((i, j, j1 - j + 1))
            j = j1 + 1
    for lev, cells in sorted(levels.items()):
        R = lambda v: int(round(v))                                # whole pixels: no seams between the cells
        d = "".join(f"M{R(ox + i * c)} {R(oy + j * c)}H{R(ox + (i + 1) * c)}V{R(oy + (j + k) * c)}H{R(ox + i * c)}Z"
                    for i, j, k in cells)
        parts.append(f'<path d="{d}" style="fill:{color};fill-opacity:{0.08 + 0.92 * lev / 9:.2f};shape-rendering:crispEdges"/>')
    if profile:
        row = n // 2
        parts.append(line(ox, oy + row * c + c / 2, ox + size, oy + row * c + c / 2, B, 0.8, "3,2"))
        y0 = oy + size + 34
        d = " ".join(("M" if i == 0 else "L") + f1(ox + (i + 0.5) * c) + "," + f1(y0 - 9 * f[i][row]) for i in range(n))
        parts.append(line(ox, y0, ox + size, y0, GRID, 0.6))
        parts.append(f'<path d="{d}" style="fill:none;stroke:{B};stroke-width:1.1"/>')


def knobs():
    """The three knobs: rows nu = 0.5, 1.5, 2.5 (top to bottom), columns ell = 2, 6, 18 cells; the same random numbers."""
    W, H, size, gx, gy = 640, 600, 150, 40, 48
    x0 = (W - 3 * size - 2 * gx) / 2
    ph, am = random_phases(23)
    parts = []
    for r, nu in enumerate((0.5, 1.5, 2.5)):
        for c, ell in enumerate((2, 6, 18)):
            f, _ = synth(spectrum_of("matern", ell=ell, nu=nu), ph, am)
            heightmap(parts, f, x0 + c * (size + gx), 6 + r * (size + gy), size, profile=False)
            # the profile of the middle row, under the map
            n = len(f)
            y0 = 6 + r * (size + gy) + size + 24
            ox = x0 + c * (size + gx)
            d = " ".join(("M" if i == 0 else "L") + f1(ox + (i + 0.5) * size / n) + "," + f1(y0 - 6 * f[i][n // 2])
                         for i in range(n))
            parts.append(f'<path d="{d}" style="fill:none;stroke:{B};stroke-width:1"/>')
    save("fields-knobs.svg", W, H, parts)


def walks():
    """The partial sums of e^{2 pi i theta_j}, j < 1000, as walks in the plane: linear golden, quadratic golden, random."""
    W, H, M = 640, 230, 1000
    rnd = random.Random(8)
    thetas = [[(ALPHA * j) % 1 for j in range(M)], [(ALPHA * j * j) % 1 for j in range(M)],
              [rnd.random() for _ in range(M)]]
    parts = []
    scale = 2.2
    for p, th in enumerate(thetas):
        cx, cy = 110 + p * 210, H / 2
        parts.append(f'<circle cx="{cx}" cy="{cy}" r="{f1(scale * math.sqrt(M))}" '
                     f'style="fill:none;stroke:{GRID};stroke-width:1;stroke-dasharray:4,3"/>')
        z, pts = 0j, [(cx, cy)]
        for t in th:
            z += cmath.exp(2j * math.pi * t)
            pts.append((cx + scale * z.real, cy - scale * z.imag))
        d = "M" + "L".join(f1(x) + " " + f1(y) for x, y in pts)
        parts.append(f'<path d="{d}" style="fill:none;stroke:{A if p < 2 else INK};stroke-width:0.7"/>')
        parts.append(f'<circle cx="{f1(pts[-1][0])}" cy="{f1(pts[-1][1])}" r="3" style="fill:{B}"/>')
    save("fields-walks.svg", W, H, parts)


def sphere_points():
    """1000 points on a sphere, the front half seen from the side: the golden spiral and random points."""
    W, H, R, n = 640, 280, 120, 1000
    rnd = random.Random(9)
    sets = []
    gold = []
    for k in range(n):
        z = 1 - (2 * k + 1) / n
        a = 2 * math.pi * k * ALPHA
        gold.append((math.sqrt(1 - z * z) * math.cos(a), math.sqrt(1 - z * z) * math.sin(a), z))
    rand = []
    for _ in range(n):
        z = 2 * rnd.random() - 1
        a = 2 * math.pi * rnd.random()
        rand.append((math.sqrt(1 - z * z) * math.cos(a), math.sqrt(1 - z * z) * math.sin(a), z))
    parts = []
    tilt = math.radians(20)
    for p, pts in enumerate((gold, rand)):
        cx, cy = 170 + p * 300, H / 2
        parts.append(f'<circle cx="{cx}" cy="{cy}" r="{R}" style="fill:none;stroke:{GRID};stroke-width:1"/>')
        front = []
        for x, y, z in pts:
            y2, z2 = y * math.cos(tilt) - z * math.sin(tilt), y * math.sin(tilt) + z * math.cos(tilt)
            if x > 0:
                front.append((cx + R * y2, cy - R * z2, 0.8 + 1.0 * x))
        for rr in (1.0, 1.4, 1.8):
            sel = [(u, v) for u, v, r_ in front if abs(r_ - rr) <= 0.2]
            parts.append(dots(sel, rr, A if p == 0 else INK))
    save("fields-sphere-points.svg", W, H, parts)


def gallery():
    W, H, size, gap = 640, 228, 140, 20
    x0 = (W - 4 * size - 3 * gap) / 2
    ph, am = random_phases(21)
    parts = []
    for p, (kind, kw) in enumerate((("white", {}), ("markov", {"kappa": 0.1}), ("matern", {"ell": 5, "nu": 1.5}),
                                    ("matern", {"ell": 16, "nu": 0.35}))):
        f, _ = synth(spectrum_of(kind, **kw), ph, am)
        heightmap(parts, f, x0 + p * (size + gap), 8, size)
    save("fields-gallery.svg", W, H, parts)


def phases():
    W, H, size, gap = 640, 190, 160, 40
    x0 = (W - 3 * size - 2 * gap) / 2
    S = spectrum_of("matern", ell=5, nu=1.5)
    ph, _ = random_phases(22)
    parts = []
    for p, P in enumerate((ph, golden_phases(1), golden_phases(2))):
        f, _ = synth(S, P)
        heightmap(parts, f, x0 + p * (size + gap), 15, size, profile=False)
    save("fields-phases.svg", W, H, parts)


def periodogram():
    """|Z(h)|^2 against |h|: a random field scatters around the spectrum, the golden one lies on it."""
    W, H = 640, 260
    S = spectrum_of("matern", ell=5, nu=1.5)
    ph, am = random_phases(21)
    tot = sum(map(sum, S))
    parts = []
    L, T, w, h = 50, 14, 260, 200
    lo, hi = -9.0, -2.0                                           # log10 of S / sum S
    for p, amps in enumerate((am, None)):
        ox = L + p * (w + 60)
        Y = lambda v: T + (hi - v) / (hi - lo) * h
        X = lambda r: ox + r / 32 * w
        for e in range(int(lo), int(hi) + 1):
            parts.append(line(ox, Y(e), ox + w, Y(e), GRID, 0.5))
            parts.append(text(ox - 6, Y(e) + 4, f"10{str(e).translate(str.maketrans('0123456789-', '⁰¹²³⁴⁵⁶⁷⁸⁹⁻'))}", 10, "end"))
        pts = []
        for i in range(NT):
            for j in range(NT):
                if half(i, j):
                    r = math.hypot(freq(i), freq(j))
                    if 0 < r <= 32:
                        v = S[i][j] / tot * (amps[i][j] ** 2 if amps else 1.0)
                        v = max(lo, min(hi, math.log10(v)))
                        pts.append((X(r), Y(v)))
        parts.append(dots(pts, 0.9, INK if amps else A))
        curve = [(X(r / 4), Y(math.log10((1 + (2 * math.pi * r / 4 * 5 / NT) ** 2) ** -2.5 / tot))) for r in range(1, 129)]
        parts.append('<path d="' + " ".join(("M" if k == 0 else "L") + f1(x) + "," + f1(y) for k, (x, y) in enumerate(curve))
                     + f'" style="fill:none;stroke:{B};stroke-width:1.2;stroke-dasharray:5,3"/>')
        parts.append(line(ox, T + h, ox + w, T + h, INK, 1))
        for t in (0, 8, 16, 24, 32):
            parts.append(line(X(t), T + h, X(t), T + h + 4, INK, 1))
            parts.append(text(X(t), T + h + 17, str(t), 10))
    save("fields-periodogram.svg", W, H, parts)


def corr_along(S, deg, rs):
    """The correlation of the field with spectrum S at the distances rs along the direction deg."""
    tot = sum(map(sum, S))
    c, sn = math.cos(math.radians(deg)), math.sin(math.radians(deg))
    out = []
    for r in rs:
        dx, dy = r * c, r * sn
        out.append(sum(S[i][j] * math.cos(2 * math.pi * (freq(i) * dx + freq(j) * dy) / NT)
                       for i in range(NT) for j in range(NT) if S[i][j]) / tot)
    return out


def directions_fields():
    """Five fields and, under each, the correlation along an axis (solid) and along the diagonal (dashed)."""
    W, H, size, gap = 640, 250, 112, 10
    x0 = (W - 5 * size - 4 * gap) / 2
    ph, am = random_phases(24)
    models = [("product", {"ell": 4}), ("markov", {"kappa": 0.2}), ("matern", {"ell": 4, "nu": 0.5}),
              ("square", {"ell": 7}), ("disc", {"ell": 8})]
    rs = [k * 0.25 for k in range(0, 81)]
    parts = []
    for p, (kind, kw) in enumerate(models):
        S = spectrum_of(kind, **kw)
        f, _ = synth(S, ph, am)
        ox = x0 + p * (size + gap)
        heightmap(parts, f, ox, 6, size, profile=False)
        y0, hh = 6 + size + 14 + 100, 100
        parts.append(line(ox, y0, ox + size, y0, GRID, 0.6))
        parts.append(line(ox, y0 - hh * 0.5, ox + size, y0 - hh * 0.5, GRID, 0.4, "2,2"))
        for deg, dash in ((0, None), (45, "4,3")):
            c = corr_along(S, deg, rs)
            d = " ".join(("M" if k == 0 else "L") + f1(ox + r / 20 * size) + "," + f1(y0 - hh * 0.8 * v)
                         for k, (r, v) in enumerate(zip(rs, c)))
            parts.append(f'<path d="{d}" style="fill:none;stroke:{B};stroke-width:1.3'
                         + (f';stroke-dasharray:{dash}' if dash else "") + '"/>')
    save("fields-directions.svg", W, H, parts)


def directions_points():
    """For 4181 points, the worst error of the count in strips as wide as the mean spacing, against the direction:
    a polar rose for random points, the Fibonacci lattice, R2 and the sunflower; all inside one central disc."""
    n = 4181
    rnd = random.Random(12)
    sets = [[(rnd.random(), rnd.random()) for _ in range(n)],
            [((k + 0.5) / n, (k * ALPHA) % 1) for k in range(n)],
            [r2(k) for k in range(n)]]
    sun = []
    for k in range(n):
        r, t = 0.45 * math.sqrt((k + 0.5) / n), 2 * math.pi * k * ALPHA
        sun.append((0.5 + r * math.cos(t), 0.5 + r * math.sin(t)))
    sets.append(sun)
    dens = [n, n, n, n / (math.pi * 0.45 ** 2)]
    w, R0 = 1 / math.sqrt(n), 0.45
    nb = int(2 * R0 / w)
    W, H, rad, gap = 640, 190, 70, 10
    x0 = (W - 4 * 2 * rad - 3 * gap * 2) / 2
    parts = []
    for p, pts in enumerate(sets):
        inside = [(x - 0.5, y - 0.5) for x, y in pts if (x - 0.5) ** 2 + (y - 0.5) ** 2 < R0 ** 2]
        devs = []
        for deg in range(180):
            c, sn = math.cos(math.radians(deg)), math.sin(math.radians(deg))
            cnt = [0] * nb
            for x, y in inside:
                b = int((x * c + y * sn + R0) / w)
                if 0 <= b < nb:
                    cnt[b] += 1
            worst = 0.0
            for b in range(nb):
                mid = -R0 + (b + 0.5) * w
                chord = 2 * math.sqrt(max(R0 * R0 - mid * mid, 0))
                worst = max(worst, abs(cnt[b] - chord * w * dens[p]))
            devs.append(worst)
        cx, cy = x0 + rad + p * (2 * rad + 2 * gap), H / 2
        for ref in (10, 20, 30):
            parts.append(f'<circle cx="{f1(cx)}" cy="{f1(cy)}" r="{f1(rad * ref / 30)}" '
                         f'style="fill:none;stroke:{GRID};stroke-width:0.8"/>')
        pts2 = []
        for deg in range(360):
            v = min(devs[deg % 180], 30)
            a = math.radians(deg)
            pts2.append((cx + rad * v / 30 * math.cos(a), cy - rad * v / 30 * math.sin(a)))
        parts.append('<path d="M' + "L".join(f1(x) + " " + f1(y) for x, y in pts2) + f'Z" style="fill:{A if p else INK};'
                     f'fill-opacity:.25;stroke:{A if p else INK};stroke-width:1.2"/>')
        print("  strips", ["random", "lattice", "R2", "sunflower"][p], round(min(devs), 1), round(sorted(devs)[90], 1),
              round(max(devs), 1))
    save("fields-directions-points.svg", W, H, parts)


def maxgap():
    """N times the longest gap (solid) and the shortest gap (dashed) for every N up to 12 000: golden, bisection,
    random; the line 1 is N points evenly spaced, the dotted line 1/ln 2 the bound no sequence beats."""
    import bisect as bs
    NM = 12000

    def halve(k):
        return int(format(k, "b")[::-1], 2) / 2 ** k.bit_length() if k else 0.0

    def run(f):
        pts, gaps, out = [f(0)], [1.0], []
        for k in range(1, NM):
            x = f(k)
            i = bs.bisect(pts, x)
            a = pts[i - 1] if i > 0 else pts[-1] - 1
            b = pts[i] if i < len(pts) else pts[0] + 1
            del gaps[bs.bisect_left(gaps, b - a - 1e-12)]          # the gap just cut, up to rounding
            bs.insort(gaps, x - a)
            bs.insort(gaps, b - x)
            pts.insert(i, x)
            out.append((k + 1, (k + 1) * gaps[-1], (k + 1) * gaps[0]))
        return out

    rnd = random.Random(7)
    W, H, L, R, T, BOT = 640, 260, 34, 12, 10, 26
    pw, ph, ymax = W - L - R, H - T - BOT, 2.4
    X = lambda n: L + pw * math.log(n / 2) / math.log(NM / 2)
    Y = lambda v: T + ph * (1 - min(v, ymax + 0.05) / ymax)

    def poly(points, color, width, dash=None):
        cols = {}
        for n, v in points:
            c = int(X(n))
            lo, hi = cols.get(c, ((n, v), (n, v)))
            cols[c] = (min(lo, (n, v), key=lambda t: t[1]), max(hi, (n, v), key=lambda t: t[1]))
        pts = [p for c in sorted(cols) for p in sorted(set(cols[c]))]
        d = "M" + "L".join(f1(X(n)) + " " + f1(Y(v)) for n, v in pts)
        da = f";stroke-dasharray:{dash}" if dash else ""
        return f'<path d="{d}" style="fill:none;stroke:{color};stroke-width:{width}{da};stroke-linejoin:round"/>'

    parts = [f'<clipPath id="mg"><rect x="{L}" y="{T}" width="{pw}" height="{ph + 2}"/></clipPath>']
    for v in (0.5, 1.5, 2):
        parts.append(line(L, Y(v), W - R, Y(v), GRID, 0.5))
    for v in (0, 0.5, 1, 1.5, 2):
        parts.append(text(L - 5, Y(v) + 4, f"{v:g}", 11, "end"))
    parts.append(line(L, Y(1), W - R, Y(1), INK, 0.8, "5 4"))
    parts.append(line(L, Y(1 / math.log(2)), W - R, Y(1 / math.log(2)), C, 1.2, "2 3"))
    parts.append('<g clip-path="url(#mg)">')
    for f, col, w in ((lambda k: rnd.random(), GRID, 1.2), (halve, B, 1.3), (lambda k: (k * ALPHA) % 1, A, 1.7)):
        s = run(f)
        parts.append(poly([(n, hi) for n, hi, lo in s], col, w))
        parts.append(poly([(n, lo) for n, hi, lo in s], col, w, "4 3"))
    parts.append('</g>')
    parts.append(line(L, Y(0), W - R, Y(0), INK, 0.8))
    for n in (2, 10, 100, 1000, 10000):
        parts.append(line(X(n), Y(0), X(n), Y(0) + 4, INK, 0.8))
        parts.append(text(X(n), Y(0) + 17, f"{n:,}".replace(",", "\u202f"), 11))
    save("fields-maxgap.svg", W, H, parts)


if __name__ == "__main__":
    if not os.path.isdir(os.path.join("docs", "figures")):
        raise SystemExit("run from the repository root: no docs/figures")
    square()
    disc()
    bumps()
    spectrum()
    gallery()
    phases()
    periodogram()
    knobs()
    walks()
    sphere_points()
    directions_fields()
    directions_points()
    maxgap()
