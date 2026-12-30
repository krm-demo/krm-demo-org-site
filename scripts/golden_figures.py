"""The figures of docs/golden-frogs.<lang>.md, written as SVG into docs/figures/golden-*.svg.

    usage:  python3 scripts/golden_figures.py        (from the repository root; plain Python 3, no packages)

The same conventions as scripts/Figures.java: no words in a figure, only numbers and symbols, so one file serves every
language; colours are CSS variables with fallbacks (var(--fig-a,#1456b8)), so on the site the skin supplies them and
on GitHub the fallbacks are used. The three roles of a gap length (shortest, medium, longest) are --fig-b, --fig-c and
--fig-a; --fig-c is not defined by the skins yet, its fallback is a green that reads on light and dark skins.

The 3D bars are a painter's algorithm: the bars are sorted by the depth of their footprint (equal footprints on a
grid, so the order is exact) and the faces of each bar are drawn from back to front, so a bar behind never covers a bar
in front. The random points use a seeded generator, so the files do not change from run to run.
"""
import math
import os
import random

OUT = os.path.join("docs", "figures")
INK, GRID, BG = "var(--fig-ink,#222)", "var(--fig-grid,#ccc)", "var(--fig-bg,#fff)"
A, B, C = "var(--fig-a,#1456b8)", "var(--fig-b,#c2410c)", "var(--fig-c,#0a8f6a)"
SHORT, MEDIUM, LONG = B, C, A
ALPHA = (math.sqrt(5) - 1) / 2
FIB = [0, 1]
while len(FIB) < 40:
    FIB.append(FIB[-1] + FIB[-2])
SUP = str.maketrans("0123456789-", "⁰¹²³⁴⁵⁶⁷⁸⁹⁻")


def f1(x):
    return f"{x:.1f}"


def save(name, w, h, parts):
    with open(os.path.join(OUT, name), "w", encoding="utf-8") as f:
        f.write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {w} {h}" width="{w}" height="{h}" '
                f'font-family="system-ui, sans-serif">\n')
        f.write("\n".join(parts))
        f.write("\n</svg>\n")
    print("docs/figures/" + name)


def text(x, y, s, size=12, anchor="middle", color=INK):
    s = s.replace("&", "&amp;").replace("<", "&lt;")
    return f'<text x="{f1(x)}" y="{f1(y)}" font-size="{size}" text-anchor="{anchor}" style="fill:{color}">{s}</text>'


def line(x1, y1, x2, y2, color=INK, width=1.0, dash=None):
    d = f";stroke-dasharray:{dash}" if dash else ""
    return (f'<line x1="{f1(x1)}" y1="{f1(y1)}" x2="{f1(x2)}" y2="{f1(y2)}" '
            f'style="stroke:{color};stroke-width:{width}{d}"/>')


def poly(pts, fill, opacity=None, stroke=None):
    o = f";fill-opacity:{opacity}" if opacity is not None else ""
    s = f";stroke:{stroke};stroke-width:0.3" if stroke else ""
    return f'<polygon points="{" ".join(f1(x) + "," + f1(y) for x, y in pts)}" style="fill:{fill}{o}{s}"/>'


# ---------------------------------------------------------------------------------------------------------- the data

def golden(n):
    """GRND(n): {e: count} of the gaps alpha^e between the first n golden-ratio points; at most three e."""
    m = 2
    while FIB[m + 1] <= n:
        m += 1
    j = n - FIB[m]
    return {e: c for e, c in ((m, j), (m - 1, FIB[m - 2] + j), (m - 2, FIB[m - 1] - j)) if c > 0}


def bisection(n):
    """{e: count} of the gaps 2^-e between the first n bisection points; at most two e."""
    m = n.bit_length() - 1
    j = n - 2 ** m
    return {e: c for e, c in ((m + 1, 2 * j), (m, 2 ** m - j)) if c > 0}


def random_expected(n):
    """{e: expected count} of the gaps of n uniform random points in [alpha^(e+1/2), alpha^(e-1/2)):
    every gap is Beta(1, n-1), so P(a <= gap < b) = (1-a)^(n-1) - (1-b)^(n-1)."""
    out = {}
    for e in range(0, 40):
        a, b = ALPHA ** (e + 0.5), min(1.0, ALPHA ** (e - 0.5))
        p = (1 - a) ** (n - 1) - (1 - b) ** (n - 1)
        if p >= 0.01:
            out[e] = n * p
    return out


def role_golden(e, cnt):
    return [SHORT, MEDIUM, LONG][sorted(cnt, reverse=True).index(e)]


def role_bisection(e, cnt):
    return MEDIUM if len(cnt) == 1 else (SHORT if e == max(cnt) else LONG)


# ------------------------------------------------------------------------------------------------------- 3D, by hand

class View:
    """An orthographic camera like matplotlib's: azimuth and elevation in degrees, the box scaled to 4 : 4 : 3."""

    def __init__(self, elev, azim, xr, yr, zr):
        a, b = math.radians(azim), math.radians(elev)
        self.r = (-math.sin(a), math.cos(a), 0.0)
        self.u = (-math.sin(b) * math.cos(a), -math.sin(b) * math.sin(a), math.cos(b))
        self.d = (math.cos(b) * math.cos(a), math.cos(b) * math.sin(a), math.sin(b))
        self.xr, self.yr, self.zr = xr, yr, zr

    def norm(self, x, y, z):
        (x0, x1), (y0, y1), (z0, z1) = self.xr, self.yr, self.zr
        return ((x - x0) / (x1 - x0) - 0.5, (y - y0) / (y1 - y0) - 0.5, 0.75 * ((z - z0) / (z1 - z0) - 0.5))

    def p(self, x, y, z):
        v = self.norm(x, y, z)
        dot = lambda w: v[0] * w[0] + v[1] * w[1] + v[2] * w[2]
        return dot(self.r), -dot(self.u), dot(self.d)   # screen x, screen y (down), depth (bigger = nearer)


def bars_figure(name, rows, colour, view_args, yticks, ylog, base, size=(640, 470)):
    """rows: [(y, half depth, n, {e: count})]; one bar per (row, e), height = share of the gaps in %."""
    W, H = size
    bars = [(e, y, d, 100.0 * c / n, colour(e, cnt)) for y, d, n, cnt in rows for e, c in cnt.items()]
    es = sorted({b[0] for b in bars})
    xr, yr = (es[0] - 0.6, es[-1] + 0.6), (rows[0][0] - rows[0][1], rows[-1][0] + rows[-1][1])
    v = View(*view_args, xr, yr, (0, 100))
    corners = [v.p(x, y, z) for x in xr for y in yr for z in (0, 100)]
    sx0, sx1 = min(c[0] for c in corners), max(c[0] for c in corners)
    sy0, sy1 = min(c[1] for c in corners), max(c[1] for c in corners)
    pad = 44
    k = min((W - 2 * pad) / (sx1 - sx0), (H - 2 * pad) / (sy1 - sy0))
    ox, oy = pad + ((W - 2 * pad) - k * (sx1 - sx0)) / 2 - k * sx0, pad + ((H - 2 * pad) - k * (sy1 - sy0)) / 2 - k * sy0
    S = lambda x, y, z: (ox + k * v.p(x, y, z)[0], oy + k * v.p(x, y, z)[1])
    D = lambda x, y, z: v.p(x, y, z)[2]
    parts = []
    # the floor axes and their numbers (behind the bars)
    x_near = xr[0] if D(xr[0], 0.5 * sum(yr), 0) > D(xr[1], 0.5 * sum(yr), 0) else xr[1]
    y_near = yr[0] if D(0.5 * sum(xr), yr[0], 0) > D(0.5 * sum(xr), yr[1], 0) else yr[1]
    parts.append(line(*S(xr[0], y_near, 0), *S(xr[1], y_near, 0), INK, 1))
    parts.append(line(*S(x_near, yr[0], 0), *S(x_near, yr[1], 0), INK, 1))
    x_far = xr[1] if x_near == xr[0] else xr[0]
    y_far = yr[1] if y_near == yr[0] else yr[0]
    zaxis = [line(*S(x_far, y_near, 0), *S(x_far, y_near, 100), INK, 1)]
    for z in (0, 50, 100):
        px, py = S(x_far, y_near, z)
        zaxis.append(line(px, py, px + 5, py, INK, 1))
        zaxis.append(text(px + 9, py + 4, f"{z}%", 11, "start"))
    step = max(1, len(es) // 10)
    for e in es[::step]:
        px, py = S(e, y_near, 0)
        qx, qy = S(e, y_near + (y_near - y_far) * 0.04, 0)
        parts.append(line(px, py, qx, qy, INK, 1))
        parts.append(text(qx + (qx - px) * 2.2, qy + (qy - py) * 2.2 + 4, base + f"-{e}".translate(SUP), 10))
    for t in yticks:
        y = math.log10(t) if ylog else t
        px, py = S(x_near, y, 0)
        qx, qy = S(x_near + (x_near - x_far) * 0.03, y, 0)
        parts.append(line(px, py, qx, qy, INK, 1))
        parts.append(text(qx + (qx - px) * 2.6, qy + (qy - py) * 2.6 + 4, str(t), 10))
    W2 = 0.3
    cls = {SHORT: "gs", MEDIUM: "gm", LONG: "gl"}
    parts.insert(0, "<style>.gs{fill:%s;stroke:%s}.gm{fill:%s;stroke:%s}.gl{fill:%s;stroke:%s}"
                    ".gs,.gm,.gl{stroke-width:.3}.gd{fill:#000;fill-opacity:.36}.ge{fill:#000;fill-opacity:.18}</style>"
                 % (SHORT, SHORT, MEDIUM, MEDIUM, LONG, LONG))
    boxes = []
    for e, y, d, h, col in bars:
        x0, x1, y0, y1 = e - W2, e + W2, y - d, y + d
        xs_ = x0 if D(x0, y, 0) > D(x1, y, 0) else x1               # the side of the bar that faces the eye
        ys_ = y0 if D(e, y0, 0) > D(e, y1, 0) else y1
        faces = [([(xs_, y0, 0), (xs_, y1, 0), (xs_, y1, h), (xs_, y0, h)], "gd"),
                 ([(x0, ys_, 0), (x1, ys_, 0), (x1, ys_, h), (x0, ys_, h)], "ge"),
                 ([(x0, y0, h), (x1, y0, h), (x1, y1, h), (x0, y1, h)], None)]
        boxes.append((D(e, y, 0), cls[col], faces))
    boxes.sort(key=lambda b: b[0])                                  # far bars first, the near ones are painted over
    for _, c, faces in boxes:
        for pts, dark in faces:
            d = "M" + "L".join(f1(px) + " " + f1(py) for px, py in (S(*q) for q in pts)) + "Z"
            parts.append(f'<path class="{c}" d="{d}"/>')
            if dark:
                parts.append(f'<path class="{dark}" d="{d}"/>')
    parts += zaxis                                                  # the vertical axis on top of the bars
    save(name, W, H, parts)


# ------------------------------------------------------------------------------------------------- 2D charts, plain

def chart(name, xs, hs, cols, x0, x1, ymax, xticks, curves, notes, xlog=False, bar_w=None, size=(640, 300)):
    W, H = size
    L, R, T, Bm = 50, 16, 16, 36
    X = (lambda x: L + (math.log(x) - math.log(x0)) / (math.log(x1) - math.log(x0)) * (W - L - R)) if xlog else \
        (lambda x: L + (x - x0) / (x1 - x0) * (W - L - R))
    Y = lambda y: H - Bm - y / ymax * (H - T - Bm)
    parts = []
    for y in range(0, int(ymax) + 1, 20 if ymax > 60 else 10):
        parts.append(line(L, Y(y), W - R, Y(y), GRID, 0.6))
        parts.append(text(L - 6, Y(y) + 4, f"{y}%", 10, "end"))
    for i, (x, h) in enumerate(zip(xs, hs)):
        if xlog:
            xa, xb = X(x - 0.5), X(x + 0.5)
        else:
            w = bar_w or 0.9
            xa, xb = X(x - w / 2), X(x + w / 2)
        parts.append(f'<rect x="{f1(xa)}" y="{f1(Y(h))}" width="{f1(max(0.6, xb - xa - 0.3))}" '
                     f'height="{f1(Y(0) - Y(h))}" style="fill:{cols[i]}"/>')
    for pts, dash in curves:
        d = " ".join(("M" if i == 0 else "L") + f1(X(x)) + "," + f1(Y(y)) for i, (x, y) in enumerate(pts))
        parts.append(f'<path d="{d}" style="fill:none;stroke:{INK};stroke-width:1.4'
                     + (f';stroke-dasharray:{dash}' if dash else "") + '"/>')
    parts.append(line(L, Y(0), W - R, Y(0), INK, 1))
    for t in xticks:
        parts.append(line(X(t), Y(0), X(t), Y(0) + 4, INK, 1))
        parts.append(text(X(t), Y(0) + 17, str(t), 10))
    for x, y, s, anchor in notes:
        parts.append(text(X(x), Y(y), s, 12, anchor))
    save(name, W, H, parts)


# ------------------------------------------------------------------------------------------------------ the figures

def frog():
    """The five ways of the frog to step 4: rows of jumps of 1 or 2."""
    ways = [[1, 1, 1, 1], [2, 1, 1], [1, 2, 1], [1, 1, 2], [2, 2]]
    W, H, L, dx, dy = 640, 300, 120, 100, 54
    parts = []
    for r, w in enumerate(ways):
        y = 40 + r * dy
        for s in range(5):
            parts.append(f'<circle cx="{L + s * dx}" cy="{y}" r="4" style="fill:{INK}"/>')
        pos = 0
        for j in w:
            x1, x2 = L + pos * dx, L + (pos + j) * dx
            hgt = 16 if j == 1 else 30
            parts.append(f'<path d="M{x1},{y - 6} Q{(x1 + x2) / 2},{y - 6 - 2 * hgt} {x2},{y - 6}" '
                         f'style="fill:none;stroke:{A if j == 1 else B};stroke-width:2"/>')
            pos += j
    for s in range(5):
        parts.append(text(L + s * dx, H - 12, str(s), 12))
    parts += frog_cartoon(52, 150)
    save("golden-frog.svg", W, H, parts)


def frog_cartoon(cx, cy):
    """The frog herself, a cartoon one, sitting left of step 0 and looking at the stairs."""
    o = f"stroke:{INK};stroke-width:1.6"
    WHITE, PUPIL = "#ffffff", "#18212c"                 # the same in every skin: a frog's eyes do not change at night

    def ell(x, y, rx, ry, fill, extra=""):
        return f'<ellipse cx="{f1(cx + x)}" cy="{f1(cy + y)}" rx="{rx}" ry="{ry}" style="fill:{fill};{extra}"/>'
    parts = [ell(-29, 24, 14, 19, C, o), ell(29, 24, 14, 19, C, o),               # back legs
             ell(0, 12, 33, 30, C, o),                                           # body
             ell(0, 20, 20, 17, WHITE, "fill-opacity:0.45"),                        # belly
             ell(0, -22, 38, 25, C, o)]                                          # head
    for x in (-17, 17):                                                          # eyes, looking right
        parts += [ell(x, -46, 13, 13, C, o), ell(x, -47, 9, 9, WHITE, o),
                  ell(x + 3, -46, 4.5, 4.5, PUPIL), ell(x + 4.5, -48, 1.4, 1.4, WHITE)]
    parts += [ell(-25, -14, 5.5, 3.5, B, "fill-opacity:0.35"), ell(25, -14, 5.5, 3.5, B, "fill-opacity:0.35"),
              f'<path d="M{f1(cx - 18)},{f1(cy - 18)} Q{f1(cx)},{f1(cy - 4)} {f1(cx + 18)},{f1(cy - 18)}" '
              f'style="fill:none;stroke:{INK};stroke-width:1.8;stroke-linecap:round"/>']
    for x in (-13, 13):                                                          # front feet with three toes
        parts.append(ell(x, 40, 9, 5, C, o))
        parts += [ell(x + t, 44, 2.6, 2.6, C, o) for t in (-6, 0, 6)]
    return parts


def arc(cx, cy, r, t0, t1, colour, width):
    """The arc of the circle from t0 to t1 (turns, clockwise from the top), as a stroked path."""
    a0, a1 = 2 * math.pi * t0 - math.pi / 2, 2 * math.pi * t1 - math.pi / 2
    big = 1 if t1 - t0 > 0.5 else 0
    return (f'<path d="M{f1(cx + r * math.cos(a0))} {f1(cy + r * math.sin(a0))}A{r} {r} 0 {big} 1 '
            f'{f1(cx + r * math.cos(a1))} {f1(cy + r * math.sin(a1))}" style="fill:none;stroke:{colour};stroke-width:{width}"/>')


def golden_arcs(cx, cy, r, n, width, dot):
    """The first n golden points on a circle, every arc between neighbours in the colour of its role in the stacks."""
    cnt = golden(n)
    pts = sorted((k * ALPHA) % 1 for k in range(n))
    parts = []
    for t0, t1 in zip(pts, pts[1:] + [pts[0] + 1]):
        e = round(math.log(t1 - t0) / math.log(ALPHA))
        parts.append(arc(cx, cy, r, t0, t1, role_golden(e, cnt), width))
    for t in pts:
        a = 2 * math.pi * t - math.pi / 2
        parts.append(f'<circle cx="{f1(cx + r * math.cos(a))}" cy="{f1(cy + r * math.sin(a))}" r="{dot}" style="fill:{INK}"/>')
    return parts


def circles(n=34):
    rnd = random.Random(7)
    W, H, R = 640, 300, 120
    parts = [f'<circle cx="165" cy="150" r="{R}" style="fill:none;stroke:{GRID};stroke-width:5"/>']
    for t in [rnd.random() for _ in range(n)]:
        a = 2 * math.pi * t - math.pi / 2
        parts.append(f'<circle cx="{f1(165 + R * math.cos(a))}" cy="{f1(150 + R * math.sin(a))}" r="4" style="fill:{INK}"/>')
    parts += golden_arcs(475, 150, R, n, 5, 4)
    save("golden-circles.svg", W, H, parts)


def arcs_to_bars(first=8, last=13):
    """One circle per N from one Fibonacci number to the next, its arcs coloured by role, and under it the bars of
    that N: one bar per arc length, as tall as the share of the arcs of that length, in the same colour."""
    ns = list(range(first, last + 1))
    es = sorted({e for n in ns for e in golden(n)})
    W, H, R, CY, BASE, TALL = 640, 250, 38, 82, 214, 80
    pw = W / len(ns)
    parts = []
    for i, n in enumerate(ns):
        cx = pw * (i + 0.5)
        parts.append(text(cx, 22, f"N = {n}", 12))
        parts += golden_arcs(cx, CY, R, n, 5, 2.6)
        a = 2 * math.pi * (((n - 1) * ALPHA) % 1) - math.pi / 2       # the newest point, ringed
        parts.append(f'<circle cx="{f1(cx + R * math.cos(a))}" cy="{f1(CY + R * math.sin(a))}" r="6" '
                     f'style="fill:none;stroke:{INK};stroke-width:1.3"/>')
        cnt = golden(n)
        bw, gap = 14, 5
        x0 = cx - (len(es) * (bw + gap) - gap) / 2
        for k, e in enumerate(es):
            x = x0 + k * (bw + gap)
            if e in cnt:
                h = TALL * cnt[e] / n
                parts.append(f'<rect x="{f1(x)}" y="{f1(BASE - h)}" width="{bw}" height="{f1(h)}" '
                             f'style="fill:{role_golden(e, cnt)}"/>')
                parts.append(text(x + bw / 2, BASE - h - 4, str(cnt[e]), 10))
            parts.append(text(x + bw / 2, BASE + 14, ("φ" + f"-{e}".translate(SUP)), 9))
        parts.append(line(x0 - 3, BASE, x0 + len(es) * (bw + gap) - gap + 3, BASE, INK, 1))
    save("golden-arcs.svg", W, H, parts)


def gaps_histogram(n=12000):
    rnd = random.Random(7)
    def gaps(pts):
        s = sorted(pts)
        return [n * (b - a) for a, b in zip(s, s[1:] + [s[0] + 1])]
    def hist(g):
        h = [0] * 40
        for v in g:
            if v < 4:
                h[int(v / 0.1)] += 1
        return [100 * c / n for c in h]
    hr, hg = hist(gaps([rnd.random() for _ in range(n)])), hist(gaps([(k * ALPHA) % 1 for k in range(n)]))
    xs = [i * 0.1 + 0.05 for i in range(40)]
    W, H, L, R, T, Bm = 640, 280, 50, 16, 16, 36
    X = lambda x: L + x / 4 * (W - L - R)
    Y = lambda y: H - Bm - y / 50 * (H - T - Bm)
    parts = [line(L, Y(y), W - R, Y(y), GRID, 0.6) for y in range(0, 51, 10)]
    parts += [text(L - 6, Y(y) + 4, f"{y}%", 10, "end") for y in range(0, 51, 10)]
    for x, r, g in zip(xs, hr, hg):
        parts.append(f'<rect x="{f1(X(x - 0.045))}" y="{f1(Y(r))}" width="{f1(X(0.09) - X(0))}" height="{f1(Y(0) - Y(r))}" style="fill:{GRID}"/>')
        if g:
            parts.append(f'<rect x="{f1(X(x - 0.045))}" y="{f1(Y(g))}" width="{f1(X(0.09) - X(0))}" height="{f1(Y(0) - Y(g))}" style="fill:{A}"/>')
    parts.append(line(L, Y(0), W - R, Y(0), INK, 1))
    for t in range(5):
        parts.append(line(X(t), Y(0), X(t), Y(0) + 4, INK, 1))
        parts.append(text(X(t), Y(0) + 17, str(t), 10))
    save("golden-gaps.svg", W, H, parts)


def stacks():
    rows = [(n, 0.45, n, golden(n)) for n in range(2, 90)]
    ticks = [2, 13, 21, 34, 55, 89]
    bars_figure("golden-stacks.svg", rows, role_golden, (22, -30), ticks, False, "φ")
    bars_figure("golden-stacks-back.svg", rows, role_golden, (18, 150), ticks, False, "φ")
    rows = [(math.log10(n), 0.45 * (math.log10(n + 0.5) - math.log10(n - 0.5)), n, golden(n)) for n in range(2, 378)]
    bars_figure("golden-stacks-log.svg", rows, role_golden, (45, -65), [5, 13, 34, 89, 233, 377], True, "φ")
    rows = [(n, 0.45, n, bisection(n)) for n in range(2, 129)]
    bars_figure("golden-stacks-bisection.svg", rows, role_bisection, (22, -30), [2, 16, 32, 64, 128], False, "2")
    rows = [(n, 0.45, n, random_expected(n)) for n in range(2, 90)]
    bars_figure("golden-stacks-random.svg", rows, lambda e, c: A, (22, -30), ticks, False, "φ")


def rows():
    e = 9
    a, b, c, d = FIB[e], FIB[e + 1], FIB[e + 2], FIB[e + 3]
    xs, hs, cs = [], [], []
    for n in range(a, d + 1):
        cnt = golden(n)
        if e in cnt:
            xs.append(n); hs.append(100 * cnt[e] / n); cs.append(role_golden(e, cnt))
    up = [(n / 4, 100 * (1 - a / (n / 4))) for n in range(4 * a, 4 * c + 1)]
    down = [(n / 4, 100 * (d / (n / 4) - 1)) for n in range(4 * c, 4 * d + 1)]
    notes = [(a + 0.3 * (c - a), 100 * (1 - a / (a + 0.3 * (c - a))) + 8, f"1 − {a}/N", "end"),
             (c + 0.45 * (d - c), 100 * (d / (c + 0.45 * (d - c)) - 1) + 6, f"{d}/N − 1", "start"),
             (c, 100 * b / c + 6, f"{b}/{c} ≈ 1/φ", "middle")]
    chart("golden-row.svg", xs, hs, cs, a - 2, d + 2, 80, [a, b, c, d], [(up, "5,4"), (down, "5,4")], notes)
    # bisection: the gap 1/32, from N = 16 to 64
    e2 = 5
    a2, c2, d2 = 2 ** (e2 - 1), 2 ** e2, 2 ** (e2 + 1)
    xs, hs, cs = [], [], []
    for n in range(a2, d2 + 1):
        cnt = bisection(n)
        if e2 in cnt:
            xs.append(n); hs.append(100 * cnt[e2] / n); cs.append(role_bisection(e2, cnt))
    up = [(n / 4, 100 * (2 - c2 / (n / 4))) for n in range(4 * a2, 4 * c2 + 1)]
    down = [(n / 4, 100 * (d2 / (n / 4) - 1)) for n in range(4 * c2, 4 * d2 + 1)]
    notes = [(a2 + 0.35 * (c2 - a2), 100 * (2 - c2 / (a2 + 0.35 * (c2 - a2))) + 8, f"2 − {c2}/N", "end"),
             (c2 + 0.4 * (d2 - c2), 100 * (d2 / (c2 + 0.4 * (d2 - c2)) - 1) + 6, f"{d2}/N − 1", "start")]
    chart("golden-row-bisection.svg", xs, hs, cs, a2 - 1, d2 + 1, 100, [a2, c2, d2], [(up, "5,4"), (down, "5,4")], notes)
    # uniform random: one run and the expectation, the bin around alpha^9, N up to 400
    lo, hi = ALPHA ** 9.5, ALPHA ** 8.5
    rnd = random.Random(7)
    pts, xs, hs = [], [], []
    import bisect as bs
    for n in range(1, 401):
        bs.insort(pts, rnd.random())
        if n >= 2:
            g = [q - p for p, q in zip(pts, pts[1:])] + [pts[0] + 1 - pts[-1]]
            xs.append(n); hs.append(100 * sum(lo <= x < hi for x in g) / n)
    ex = [(n, 100 * ((1 - lo) ** (n - 1) - (1 - hi) ** (n - 1))) for n in range(2, 401)]
    chart("golden-row-random.svg", xs, hs, [GRID] * len(xs), 0, 402, 40, [2, 100, 200, 300, 400], [(ex, None)], [])


def sunflower(n=987):
    W, H = 640, 330
    parts = []
    for cx, (f1_, f2_, c1, c2) in ((165, (21, 34, SHORT, MEDIUM)), (475, (34, 55, MEDIUM, LONG))):
        p = [(cx + 4.8 * math.sqrt(k) * math.cos(2 * math.pi * k * ALPHA),
              165 + 4.8 * math.sqrt(k) * math.sin(2 * math.pi * k * ALPHA)) for k in range(n)]
        for f, c in ((f1_, c1), (f2_, c2)):
            d = "".join(f"M{f1(p[k][0])} {f1(p[k][1])}L{f1(p[k + f][0])} {f1(p[k + f][1])}"
                        for k in range(n - f) if math.sqrt(k) >= 0.35 * math.sqrt(n))
            parts.append(f'<path d="{d}" style="fill:none;stroke:{c};stroke-width:0.8"/>')
        d = "".join(f"M{f1(x - 1.6)} {f1(y)}a1.6 1.6 0 1 0 3.2 0a1.6 1.6 0 1 0 -3.2 0" for x, y in p)
        parts.append(f'<path d="{d}" style="fill:{INK}"/>')
    save("golden-sunflower.svg", W, H, parts)


def sunflower_steps(n=610, every=34):
    """Two seed heads that differ only in the step: the golden angle on the left, 13/34 of a turn on the right, where the
    seeds fall on 34 straight rays. Every 34th seed is coloured: a bent arm on the left, one ray on the right."""
    W, H, R, dot = 640, 330, 148, 2.4
    c = R / math.sqrt(n)
    parts = []
    for cx, step in ((165, 1 - ALPHA), (475, 13 / 34)):
        for colour, keep in ((INK, lambda k: k % every), (B, lambda k: k % every == 0)):
            d = ""
            for k in filter(keep, range(n)):
                r, t = c * math.sqrt(k), 2 * math.pi * k * step
                d += f"M{f1(cx + r * math.cos(t) - dot)} {f1(165 - r * math.sin(t))}a{dot} {dot} 0 1 0 {2 * dot} 0a{dot} {dot} 0 1 0 -{2 * dot} 0"
            parts.append(f'<path d="{d}" style="fill:{colour}"/>')
    save("golden-sunflower-steps.svg", W, H, parts)


def chords(n=55):
    """The chord from each golden point to the next one: all the same length, all touching one inner circle."""
    W, H, R, cx, cy = 640, 300, 130, 320, 150
    xy = lambda t: (cx + R * math.cos(2 * math.pi * t - math.pi / 2), cy + R * math.sin(2 * math.pi * t - math.pi / 2))
    pts = [(k * ALPHA) % 1 for k in range(n)]
    d = "".join(f"M{f1(xy(a)[0])} {f1(xy(a)[1])}L{f1(xy(b)[0])} {f1(xy(b)[1])}" for a, b in zip(pts, pts[1:]))
    r = R * math.cos(math.pi * (1 - ALPHA))
    parts = [f'<circle cx="{cx}" cy="{cy}" r="{R}" style="fill:none;stroke:{INK};stroke-width:1.5"/>',
             f'<path d="{d}" style="fill:none;stroke:{B};stroke-width:0.9;stroke-opacity:0.8"/>',
             f'<circle cx="{cx}" cy="{cy}" r="{f1(r)}" style="fill:none;stroke:{A};stroke-width:1.5;stroke-dasharray:5,4"/>']
    parts += [f'<circle cx="{f1(xy(t)[0])}" cy="{f1(xy(t)[1])}" r="3.2" style="fill:{A}"/>' for t in pts]
    save("golden-chords.svg", W, H, parts)


def ladder():
    """The golden ladder both ways: the Fibonacci rectangle 21 x 13 cut into squares 13, 8, ..., 1, 1 (whole numbers,
    up to 1 and no further) and the golden rectangle phi x 1 cut into squares 1, alpha, alpha^2, ... (on and on)."""
    W, H = 640, 250
    parts = []

    def cut(x, y, w, h, steps, colour, fill_by=None):
        d = []
        for i in range(steps):
            k = i % 4
            if k == 0:
                sq, sx, sy, ex, ey, rest = (x, y, h), x, y + h, x + h, y, (x + h, y, w - h, h)
            elif k == 1:
                sq, sx, sy, ex, ey, rest = (x, y, w), x, y, x + w, y + w, (x, y + w, w, h - w)
            elif k == 2:
                sq, sx, sy, ex, ey, rest = (x + w - h, y, h), x + w, y, x + w - h, y + h, (x, y, w - h, h)
            else:
                sq, sx, sy, ex, ey, rest = (x, y + h - w, w), x + w, y + h, x, y + h - w, (x, y, w, h - w)
            qx, qy, a = sq
            if a < 0.4:
                break
            f = fill_by(i) if fill_by else None
            parts.append(f'<rect x="{f1(qx)}" y="{f1(qy)}" width="{f1(a)}" height="{f1(a)}" style="fill:'
                         + (f'{f};fill-opacity:.35' if f else "none") + f';stroke:{INK};stroke-width:0.8"/>')
            d.append(f"M{f1(sx)} {f1(sy)}A{f1(a)} {f1(a)} 0 0 1 {f1(ex)} {f1(ey)}")
            x, y, w, h = rest
        parts.append(f'<path d="{"".join(d)}" style="fill:none;stroke:{colour};stroke-width:2"/>')

    u = 10.5                                                     # the Fibonacci rectangle, 21 x 13 units
    cut(25, (H - 13 * u) / 2, 21 * u, 13 * u, 7, B)
    s = 141                                                      # the golden rectangle, phi x 1
    roles = [LONG, MEDIUM, SHORT]
    cut(W - 25 - s * (1 + ALPHA), (H - s) / 2, s * (1 + ALPHA), s, 40, A, lambda i: roles[i % 3])
    save("golden-ladder.svg", W, H, parts)


def chords_anim(n=144, step=0.15, hold=3.0):
    """Three circles side by side, points added one by one with the chord from the previous point, fading: uniform
    random (left), halving (middle), golden (right). An endless SVG animation (SMIL): no script, no raster."""
    W, H, R = 640, 230, 95
    centres = [(110, 115), (320, 115), (530, 115)]
    rnd = random.Random(7)
    halve = lambda k: int(format(k, "b")[::-1], 2) / 2 ** k.bit_length() if k else 0.0
    sets = [[rnd.random() for _ in range(n)], [halve(k) for k in range(n)], [(k * ALPHA) % 1 for k in range(n)]]
    dur = n * step + hold
    at = lambda k: k * step / dur                                     # when point k appears, as a share of the loop
    fade = 14 * step / dur
    parts = []
    for (cx, cy), pts in zip(centres, sets):
        xy = lambda t: (cx + R * math.sin(2 * math.pi * t), cy - R * math.cos(2 * math.pi * t))
        parts.append(f'<circle cx="{cx}" cy="{cy}" r="{R}" style="fill:none;stroke:{GRID};stroke-width:1.5"/>')
        for k in range(1, n):
            (x1, y1), (x2, y2), a = xy(pts[k - 1]), xy(pts[k]), at(k)
            b = min(a + fade, 1.0)
            parts.append(f'<line x1="{f1(x1)}" y1="{f1(y1)}" x2="{f1(x2)}" y2="{f1(y2)}" style="stroke:{B};stroke-width:1.1" '
                         f'opacity="0"><animate attributeName="opacity" dur="{dur:g}s" repeatCount="indefinite" '
                         f'values="0;0;.9;0;0" keyTimes="0;{a:.4f};{a:.4f};{b:.4f};1"/></line>')
        for k in range(n):
            (x, y), a = xy(pts[k]), at(k)
            parts.append(f'<circle cx="{f1(x)}" cy="{f1(y)}" r="0" style="fill:{A}"><animate attributeName="r" '
                         f'dur="{dur:g}s" repeatCount="indefinite" values="0;0;4.6;2.8;2.8" '
                         f'keyTimes="0;{a:.4f};{a:.4f};{min(a + 2 * step / dur, 1):.4f};1"/></circle>')
    save("golden-chords-three.svg", W, H, parts)


if __name__ == "__main__":
    if not os.path.isdir(OUT):
        raise SystemExit("run from the repository root: no " + OUT)
    frog()
    circles()
    arcs_to_bars()
    chords()
    gaps_histogram()
    stacks()
    rows()
    sunflower()
    sunflower_steps()
    ladder()
    chords_anim()
