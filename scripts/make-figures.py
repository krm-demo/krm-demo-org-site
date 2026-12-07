#!/usr/bin/env python3
"""Draws the figures of the articles as SVG files in docs/figures/.

    usage: scripts/make-figures.py          (needs numpy and scipy; formulas need Java and core-utils, see latex())

The SVG files are committed; the site build does not run this script. Colours are CSS variables with
fallbacks (var(--fig-a, #1456b8)): on GitHub the fallbacks are used, on the site scripts/md-to-html.py
draws the SVG into the page and the current skin supplies the colours. Figures carry no words, only
numbers and symbols, so one file serves every language; the caption is in the article.
"""
import os
import subprocess

import numpy as np
from numpy.polynomial import chebyshev as C
from scipy.fft import dct
from scipy.special import iv

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "docs", "figures")
INK, GRID = "var(--fig-ink,#222)", "var(--fig-grid,#ccc)"
A, B = "var(--fig-a,#1456b8)", "var(--fig-b,#c2410c)"
SUP = str.maketrans("-0123456789", "⁻⁰¹²³⁴⁵⁶⁷⁸⁹")


def num(v):
    return f"{v:.1f}".rstrip("0").rstrip(".")


def pow10(e):
    return "1" if e == 0 else "10" + str(e).translate(SUP)


def text(x, y, s, anchor="middle", color=INK, size=15, italic=False):
    style = f"fill:{color};font-size:{size}px" + (";font-style:italic" if italic else "")
    return f'<text x="{x:.1f}" y="{y:.1f}" text-anchor="{anchor}" style="{style}">{s}</text>'


def seg(x1, y1, x2, y2, color=INK, width=1, dash=None):
    d = f";stroke-dasharray:{dash}" if dash else ""
    return f'<line x1="{x1:.1f}" y1="{y1:.1f}" x2="{x2:.1f}" y2="{y2:.1f}" style="stroke:{color};stroke-width:{width}{d}"/>'


def dot(x, y, color, r=3.2, hollow=False):
    fill = "none" if hollow else color
    return f'<circle cx="{x:.1f}" cy="{y:.1f}" r="{r}" style="fill:{fill};stroke:{color};stroke-width:1.5"/>'


def latex(items):
    """Formulas as SVG paths, drawn by core-utils (scripts/LatexPaths.java): no fonts, the same in every viewer.
    items: (x, baseline y, LaTeX, size, anchor, colour). Needs Java and the core-utils classes: $CU_CLASSPATH,
    or $TH_TOOL_HOME/lib/* (see scripts/th-tool.sh)."""
    cp = os.environ.get("CU_CLASSPATH") or os.path.join(os.environ.get("TH_TOOL_HOME", ""), "lib", "*")
    src = os.path.join(os.path.dirname(os.path.abspath(__file__)), "LatexPaths.java")
    tsv = "".join(f"{x:.1f}\t{y:.1f}\t{size}\t{anchor}\t{t}\n" for x, y, t, size, anchor, _ in items)
    res = subprocess.run(["java", "-cp", cp, src], input=tsv, capture_output=True, text=True, check=True)
    return [f'<g style="fill:{c}">{p}</g>' for p, (*_, c) in zip(res.stdout.splitlines(), items)]


class Plot:
    """A rectangular plotting area inside the SVG, with linear x and linear or log10 y."""

    def __init__(self, x0, y0, w, h, xlim, ylim, ylog=False):
        self.x0, self.y0, self.w, self.h, self.xlim, self.ylog = x0, y0, w, h, xlim, ylog
        self.ylim = (np.log10(ylim[0]), np.log10(ylim[1])) if ylog else ylim

    def px(self, x):
        return self.x0 + (x - self.xlim[0]) / (self.xlim[1] - self.xlim[0]) * self.w

    def py(self, y):
        y = np.log10(y) if self.ylog else y
        return self.y0 + self.h - (y - self.ylim[0]) / (self.ylim[1] - self.ylim[0]) * self.h

    def frame(self, xticks, yticks, xlabel=None, xfmt=num, yfmt=num):
        out = []
        for t in yticks:
            y = self.py(t)
            out.append(seg(self.x0, y, self.x0 + self.w, y, GRID))
            out.append(text(self.x0 - 8, y + 5, yfmt(int(round(np.log10(t)))) if self.ylog else yfmt(t), "end"))
        for t in xticks:
            x = self.px(t)
            out.append(seg(x, self.y0 + self.h, x, self.y0 + self.h + 5))
            out.append(text(x, self.y0 + self.h + 22, xfmt(t)))
        out.append(seg(self.x0, self.y0 + self.h, self.x0 + self.w, self.y0 + self.h))
        out.append(seg(self.x0, self.y0, self.x0, self.y0 + self.h))
        if xlabel:
            out.append(text(self.x0 + self.w + 14, self.y0 + self.h + 5, xlabel, "start", italic=True))
        return out

    def line(self, xs, ys, color, width=2, dash=None):
        pts = " ".join(f"{self.px(x):.1f},{self.py(y):.1f}" for x, y in zip(xs, ys))
        d = f";stroke-dasharray:{dash}" if dash else ""
        return [f'<polyline points="{pts}" style="fill:none;stroke:{color};stroke-width:{width};stroke-linejoin:round{d}"/>']

    def dots(self, xs, ys, color, r=3.2, hollow=False):
        return [dot(self.px(x), self.py(y), color, r, hollow) for x, y in zip(xs, ys)]


def save(name, w, h, parts):
    svg = (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {w} {h}" width="{w}" height="{h}" '
           f'font-family="system-ui, sans-serif">\n' + "\n".join(parts) + "\n</svg>\n")
    os.makedirs(OUT, exist_ok=True)
    with open(os.path.join(OUT, name), "w", encoding="utf-8") as f:
        f.write(svg)
    print("wrote docs/figures/" + name)


def chebyshev_nodes():
    """Equally spaced points on a half circle and their shadows on the diameter: the Chebyshev nodes."""
    w, h, cx, cy, r, n = 640, 300, 320, 250, 230, 12
    arc = " ".join(f"{cx + r * np.cos(t):.1f},{cy - r * np.sin(t):.1f}" for t in np.linspace(0, np.pi, 121))
    parts = [f'<polyline points="{arc}" style="fill:none;stroke:{INK};stroke-width:1.5"/>',
             seg(cx - r - 20, cy, cx + r + 20, cy)]
    for i in range(n):
        t = (2 * i + 1) * np.pi / (2 * n)
        x, y = cx + r * np.cos(t), cy - r * np.sin(t)
        parts += [seg(x, y, x, cy, GRID, 1, "4 4"), dot(x, y, INK, 3, hollow=True), dot(x, cy, A, 4.2)]
    parts += [text(cx - r, cy + 24, "−1"), text(cx, cy + 24, "0"), text(cx + r, cy + 24, "1"),
              text(cx + r + 30, cy + 5, "x", "start", italic=True)]
    save("chebyshev-nodes.svg", w, h, parts)


def gibbs():
    """f(x) = x on [-1, 1] and the sum of the first 20 terms of its Fourier series."""
    p = Plot(50, 15, 550, 290, (-1, 1), (-1.35, 1.35))
    x = np.linspace(-1, 1, 1201)
    s = sum(2 * (-1) ** (k + 1) / (k * np.pi) * np.sin(k * np.pi * x) for k in range(1, 21))
    parts = p.frame([-1, -0.5, 0, 0.5, 1], [-1, 0, 1], "x")
    parts += [seg(p.px(-1), p.py(1.179), p.px(1), p.py(1.179), B, 1, "5 4"),
              seg(p.px(-1), p.py(-1.179), p.px(1), p.py(-1.179), B, 1, "5 4"),
              text(p.px(-1) + 8, p.py(1.179) - 6, "1.179", "start", B)]
    parts += p.line(x, x, INK, 1.3) + p.line(x, s, A, 2)
    save("gibbs.svg", 640, 340, parts)


def chebyshev_decay():
    """Size of the Chebyshev coefficients of exp(x) and of Runge's function, on a log scale."""
    p = Plot(62, 15, 530, 290, (0, 60), (1e-16, 10), ylog=True)
    parts = p.frame([0, 10, 20, 30, 40, 50, 60], [1, 1e-4, 1e-8, 1e-12, 1e-16], "k", yfmt=pow10)
    ke = np.arange(0, 17)
    ce = np.array([iv(0, 1)] + [2 * iv(k, 1) for k in ke[1:]])
    cr = np.abs(C.chebinterpolate(lambda t: 1 / (1 + 25 * t * t), 200))
    kr = np.arange(0, 61, 2)
    rho = 0.2 + np.sqrt(1.04)
    parts += p.line([0, 60], [1, rho ** -60.0], INK, 1, "5 4")
    parts += p.line(ke, ce, A, 1.2) + p.dots(ke, ce, A)
    parts += p.dots(kr, cr[kr], B, 3)
    parts += [text(p.px(13.5), p.py(1e-9), "eˣ", "start", A, 18, True),
              text(p.px(36), p.py(2e-2), "1/(1 + 25x²)", "start", B, 18, True)]
    save("chebyshev-decay.svg", 640, 340, parts)


def fft_spectrum():
    """A noisy signal (top) and the size of its DFT coefficients (bottom): two tones stand out."""
    fs = 1000
    t = np.arange(1000) / fs
    x = np.sin(2 * np.pi * 50 * t) + 0.5 * np.sin(2 * np.pi * 120 * t) + np.random.default_rng(1).normal(0, 1, t.size)
    amp = 2 * np.abs(np.fft.rfft(x)) / x.size
    freq = np.fft.rfftfreq(x.size, d=1 / fs)
    top = Plot(50, 12, 550, 130, (0, 0.25), (-4, 4))
    parts = top.frame([0, 0.05, 0.1, 0.15, 0.2, 0.25], [-3, 0, 3], "s", xfmt=lambda v: f"{v:.2f}")
    parts += top.line(t[:251], x[:251], INK, 1.1)
    bot = Plot(50, 195, 550, 130, (0, 250), (0, 1.2))
    parts += bot.frame([0, 50, 100, 120, 150, 200, 250], [0, 0.5, 1], "Hz", xfmt=lambda v: str(int(v)))
    for f, a in zip(freq[:251], amp[:251]):
        parts.append(seg(bot.px(f), bot.py(0), bot.px(f), bot.py(a), A, 1.6))
    save("fft-spectrum.svg", 640, 360, parts)


def dct_vs_dft():
    """Coefficients of a smooth signal that does not return to its starting value: DFT and DCT."""
    n = 64
    x = np.exp(np.arange(n) / n)
    k = np.arange(1, 32)
    xf = np.abs(np.fft.fft(x))[k] / n
    xc = np.abs(dct(x))[k] / (2 * n)
    p = Plot(62, 15, 530, 290, (0, 32), (1e-4, 1), ylog=True)
    parts = p.frame([1, 4, 8, 12, 16, 20, 24, 28, 31], [1, 1e-1, 1e-2, 1e-3, 1e-4], "k", yfmt=pow10)
    parts += p.line(k, 0.27 / k, B, 1, "5 4") + p.line(k, 0.17 / k ** 2, A, 1, "5 4")
    parts += p.dots(k, xf, B) + p.dots(k, xc, A)
    parts += [text(p.px(24), p.py(2.2e-2), "DFT", "start", B, 18), text(p.px(24), p.py(1.1e-3), "DCT", "start", A, 18)]
    save("dct-vs-dft.svg", 640, 340, parts)


def fft_gaussians():
    """A narrow bell (s = 4), its DFT (a wide bell, s = 1/4), and the bell that is its own DFT (s = 1)."""
    n_pts = 64
    n = np.arange(-n_pts // 2, n_pts // 2)
    idx = n % n_pts

    def bell(s):
        return sum(np.exp(-np.pi * s * (n + m * n_pts) ** 2 / n_pts) for m in range(-6, 7))

    narrow = bell(4.0)
    wrapped = np.zeros(n_pts)
    wrapped[idx] = narrow
    wide = (np.fft.fft(wrapped).real / np.sqrt(n_pts))[idx]
    p = Plot(50, 15, 550, 290, (-32, 32), (0, 1.08))
    parts = p.frame([-32, -16, 0, 16, 32], [0, 0.5, 1], "n", xfmt=lambda v: str(int(v)))
    parts += p.line(n, bell(1.0), INK, 1.4, "5 4")
    parts += p.line(n, wide, B, 1.6) + p.dots(n, wide, B, 2.2)
    parts += p.line(n, narrow, A, 1.6) + p.dots(n, narrow, A, 2.2)
    parts += [text(p.px(3.5), p.py(0.93), "s = 4", "start", A, 18, True),
              text(p.px(13), p.py(0.37), "s = ¼", "start", B, 18, True),
              text(p.px(-15.5), p.py(0.72), "s = 1", "end", INK, 18, True)]
    save("fft-gaussians.svg", 640, 340, parts)


def fft_bell_16():
    """N = 16 on [0, 2pi): the bell and its DFT coincide (top); the bell moved to pi gets alternating signs (bottom)."""
    n_pts = 16
    n = np.arange(n_pts)
    x = 2 * np.pi * n / n_pts
    g = sum(np.exp(-np.pi * (n + m * n_pts) ** 2 / n_pts) for m in range(-3, 4))
    fine = np.linspace(0, 2 * np.pi, 401)
    t = fine * n_pts / (2 * np.pi)
    curve = sum(np.exp(-np.pi * (t + m * n_pts) ** 2 / n_pts) for m in range(-3, 4))
    ticks = [0, np.pi / 2, np.pi, 3 * np.pi / 2, 2 * np.pi]
    labels = {0: "0", 1: "π/2", 2: "π", 3: "3π/2", 4: "2π"}
    fmt = lambda v: labels[int(round(v / (np.pi / 2)))]
    top = Plot(50, 12, 550, 130, (0, 2 * np.pi), (0, 1.1))
    parts = top.frame(ticks, [0, 0.5, 1], "x", xfmt=fmt)
    G = np.fft.fft(g).real / np.sqrt(n_pts)
    parts += top.line(fine, curve, GRID, 1.2) + top.dots(x, G, B, 6, hollow=True) + top.dots(x, g, A, 3)
    moved = np.roll(g, n_pts // 2)
    H = np.fft.fft(moved).real / np.sqrt(n_pts)
    bot = Plot(50, 195, 550, 130, (0, 2 * np.pi), (-1.1, 1.1))
    parts += bot.frame(ticks, [-1, 0, 1], "x", xfmt=fmt)
    mid = sum(np.exp(-np.pi * (t - n_pts / 2 + m * n_pts) ** 2 / n_pts) for m in range(-3, 4))
    parts += bot.line(fine, mid, GRID, 1.2)
    for xi, h in zip(x, H):
        parts.append(seg(bot.px(xi), bot.py(0), bot.px(xi), bot.py(h), B, 1.4))
    parts += bot.dots(x, H, B, 6, hollow=True) + bot.dots(x, moved, A, 3)
    save("fft-bell-16.svg", 640, 360, parts)


def fft_dice():
    """The sum of ten dice, computed by multiplying spectra, against the bell with the same mean and variance."""
    d, n_pts = 10, 64
    die = np.zeros(n_pts)
    die[1:7] = 1 / 6
    p_sum = np.fft.ifft(np.fft.fft(die) ** d).real
    mean, var = 3.5 * d, d * 35 / 12
    k = np.arange(10, 61)
    fine = np.linspace(10, 60, 501)
    bell = np.exp(-(fine - mean) ** 2 / (2 * var)) / np.sqrt(2 * np.pi * var)
    p = Plot(62, 15, 530, 290, (10, 60), (0, 0.08))
    parts = p.frame([10, 20, 30, 35, 40, 50, 60], [0, 0.02, 0.04, 0.06, 0.08], "k",
                    xfmt=lambda v: str(int(v)), yfmt=lambda v: f"{v:.2f}")
    half = 0.36 * (p.px(1) - p.px(0))
    for kk in k:
        parts.append(f'<rect x="{p.px(kk) - half:.1f}" y="{p.py(p_sum[kk]):.1f}" width="{2 * half:.1f}" '
                     f'height="{p.py(0) - p.py(p_sum[kk]):.1f}" style="fill:{A};opacity:0.75"/>')
    parts += p.line(fine, bell, B, 2)
    save("fft-dice.svg", 640, 340, parts)


def home_glyphs():
    """Prints the small drawings used beside the article titles on the home page (pasted into site/index.html)."""
    x = np.linspace(-1, 1, 81)
    t7 = C.chebval(x, [0] * 7 + [1])
    pts = " ".join(f"{6 + (v + 1) * 54:.1f},{34 - 26 * y:.1f}" for v, y in zip(x, t7))
    print("chebyshev glyph points:", pts)
    heights = [8, 14, 52, 16, 10, 9, 30, 11, 8, 7, 6, 6, 5, 5, 4, 4]
    print("fft glyph bars:", " ".join(f"M{9 + 7 * i} 62V{62 - h}" for i, h in enumerate(heights)))


def sampling_humps():
    """Seven samples of a band-limited signal, one sin(x)/x hump per sample, and their sum through every sample."""
    def sig(t):
        return 0.6 * np.sin(2 * np.pi * 0.13 * t + 0.4) + 0.35 * np.cos(2 * np.pi * 0.31 * t)
    n = np.arange(-3, 4)
    t = np.linspace(-4.5, 4.5, 901)
    p = Plot(50, 15, 550, 290, (-4.5, 4.5), (-1.0, 1.0))
    parts = p.frame([-4, -3, -2, -1, 0, 1, 2, 3, 4], [-1, -0.5, 0, 0.5, 1], "t/Δ", xfmt=lambda v: str(int(v)))
    for k in n:
        parts += p.line(t, sig(k) * np.sinc(t - k), A, 1, "4 3")
    total = sum(sig(k) * np.sinc(t - k) for k in n)
    parts += p.line(t, total, INK, 2.2) + p.dots(n, sig(n), B, 4)
    save("sampling-humps.svg", 640, 340, parts)


def sampling_lattices():
    """Copies of a round spectrum in two equal squares: on a square lattice (left) and packed hexagonally (right)."""
    r, w, h, box = 24, 640, 300, 260
    parts = []
    for k, (ox, hexa) in enumerate(((30, False), (350, True))):
        parts.append(f'<clipPath id="lat{k}"><rect x="{ox}" y="20" width="{box}" height="{box}"/></clipPath>')
        cells = []
        for i in range(-6, 9):
            for j in range(-2, 9):
                x = ox + r + (i + (0.5 * j if hexa else 0)) * 2 * r
                y = 20 + r + j * (np.sqrt(3) if hexa else 2) * r
                if ox - r <= x <= ox + box + r and 20 - r <= y <= 20 + box + r:
                    cells.append((x, y))
        g = [f'<circle cx="{x:.1f}" cy="{y:.1f}" r="{r}" style="fill:{A};fill-opacity:.12;stroke:{A};stroke-width:1.4"/>'
             + dot(x, y, INK, 2.2) for x, y in cells]
        parts.append(f'<g clip-path="url(#lat{k})">' + "".join(g) + "</g>")
        parts.append(f'<rect x="{ox}" y="20" width="{box}" height="{box}" style="fill:none;stroke:{INK};stroke-width:1.2"/>')
    save("sampling-lattices.svg", w, h, parts)


def sampling_sphere():
    """A globe with L = 8 Gauss-Legendre latitudes and 2L - 1 = 15 meridians: the 120 sampling points."""
    L, cx, cy, R, w, h = 8, 320, 170, 150, 640, 340
    tilt = np.radians(20)

    def proj(theta, phi):
        x, y, z = np.sin(theta) * np.cos(phi), np.sin(theta) * np.sin(phi), np.cos(theta)
        y2, z2 = y * np.cos(tilt) - z * np.sin(tilt), y * np.sin(tilt) + z * np.cos(tilt)
        return cx + R * x, cy - R * z2, y2           # y2 < 0: the front half

    def curve(pts):
        out, run = [], []
        for x, y, d in pts:
            if d <= 0:
                run.append(f"{x:.1f},{y:.1f}")
            elif run:
                out.append(run)
                run = []
        if run:
            out.append(run)
        return [f'<polyline points="{" ".join(r)}" style="fill:none;stroke:{GRID};stroke-width:1.2"/>' for r in out if len(r) > 1]

    parts = [f'<circle cx="{cx}" cy="{cy}" r="{R}" style="fill:none;stroke:{INK};stroke-width:1.5"/>']
    z, _ = np.polynomial.legendre.leggauss(L)
    thetas = np.arccos(z)
    phis = 2 * np.pi * np.arange(2 * L - 1) / (2 * L - 1)
    ring = np.linspace(0, 2 * np.pi, 241)
    for th in thetas:
        parts += curve([proj(th, ph) for ph in ring])
    for ph in phis:
        parts += curve([proj(th, ph) for th in np.linspace(0, np.pi, 121)])
    for th in thetas:
        for ph in phis:
            x, y, d = proj(th, ph)
            if d <= 0:
                parts.append(dot(x, y, A, 3.4))
    save("sampling-sphere.svg", w, h, parts)


def sampling_random():
    """The same globe with 120 points thrown uniformly at random: no crowding at the poles, but gaps and clusters."""
    cx, cy, R, w, h = 320, 170, 150, 640, 340
    tilt = np.radians(20)
    rng = np.random.default_rng(5)
    theta, phi = np.arccos(rng.uniform(-1, 1, 120)), rng.uniform(0, 2 * np.pi, 120)
    parts = [f'<circle cx="{cx}" cy="{cy}" r="{R}" style="fill:none;stroke:{INK};stroke-width:1.5"/>']
    for th, ph in zip(theta, phi):
        x, y, z = np.sin(th) * np.cos(ph), np.sin(th) * np.sin(ph), np.cos(th)
        y2, z2 = y * np.cos(tilt) - z * np.sin(tilt), y * np.sin(tilt) + z * np.cos(tilt)
        if y2 <= 0:
            parts.append(dot(cx + R * x, cy - R * z2, B, 3.4))
    save("sampling-random.svg", w, h, parts)


# ---- Torricelli point (docs/torricelli.*.md) -------------------------------------------------------------------

def _apex(p, q, r):
    """Apex of the equilateral triangle on pq, on the side away from r."""
    m, d = (p + q) / 2, q - p
    n = np.array([-d[1], d[0]]) * np.sqrt(3) / 2
    return m + n if np.linalg.norm(m + n - r) > np.linalg.norm(m - n - r) else m - n


def _meet(p1, p2, p3, p4):
    t = np.linalg.solve(np.array([p2 - p1, p3 - p4]).T, p3 - p1)[0]
    return p1 + t * (p2 - p1)


def _poly(pts, stroke, width=1.5, fill="none", opacity=1.0, dash=None):
    d = f";stroke-dasharray:{dash}" if dash else ""
    p = " ".join(f"{x:.1f},{y:.1f}" for x, y in pts)
    return (f'<polygon points="{p}" style="fill:{fill};fill-opacity:{opacity};stroke:{stroke};'
            f'stroke-width:{width};stroke-linejoin:round{d}"/>')


def _label(p, s, away_from, color=INK, gap=20, size=17):
    v = p - away_from
    v = v / (np.linalg.norm(v) or 1)
    return text(p[0] + gap * v[0], p[1] + gap * v[1] + 6, s, color=color, size=size, italic=True)


def _angles120(T, pts, r=24):
    out = []
    a = sorted(np.arctan2(p[1] - T[1], p[0] - T[0]) for p in pts)
    for i in range(3):
        a1, a2 = a[i], (a[i + 1] if i < 2 else a[0] + 2 * np.pi)
        out.append(f'<path d="M{T[0] + r * np.cos(a1):.1f} {T[1] + r * np.sin(a1):.1f} A{r} {r} 0 0 1 '
                   f'{T[0] + r * np.cos(a2):.1f} {T[1] + r * np.sin(a2):.1f}" style="fill:none;stroke:{B};stroke-width:1.3"/>')
        m = (a1 + a2) / 2
        out.append(text(T[0] + (r + 24) * np.cos(m), T[1] + (r + 24) * np.sin(m) + 5, "120°", color=B, size=13))
    return out


_TA, _TB, _TC = np.array([130., 330.]), np.array([450., 330.]), np.array([220., 130.])


def torricelli_construction():
    """Equilateral triangles on the sides, Simpson lines and the Torricelli point with its three 120° angles."""
    A_, B_, C_ = _TA, _TB, _TC
    ap = [_apex(B_, C_, A_), _apex(C_, A_, B_), _apex(A_, B_, C_)]
    T = _meet(A_, ap[0], B_, ap[1])
    pts = np.array([A_, B_, C_] + ap)
    shift = np.array([30, 30]) - pts.min(axis=0)
    A_, B_, C_, T = A_ + shift, B_ + shift, C_ + shift, T + shift
    ap = [a + shift for a in ap]
    w, h = (pts.max(axis=0) - pts.min(axis=0) + 60).astype(int)
    parts = []
    for (p, q), a in zip(((B_, C_), (C_, A_), (A_, B_)), ap):
        parts.append(_poly([p, q, a], A, 1, A, 0.08))
    for v, a in zip((A_, B_, C_), ap):
        parts.append(seg(*v, *a, A, 1.2, "6 5"))
    parts.append(_poly([A_, B_, C_], INK, 2.2))
    for v in (A_, B_, C_):
        parts.append(seg(*T, *v, B, 3.5))
    parts += _angles120(T, (A_, B_, C_), 30)
    g = (A_ + B_ + C_) / 3
    for v, s in zip((A_, B_, C_), "ABC"):
        parts += [dot(*v, INK, 4), _label(v, s, g)]
    for a, s, opp in zip(ap, ("A′", "B′", "C′"), (A_, B_, C_)):
        parts += [dot(*a, A, 3.5), _label(a, s, opp, A)]
    parts += [dot(*T, B, 5), text(T[0] + 14, T[1] + 22, "T", color=B, size=18, italic=True)]
    _save_wide("torricelli-construction.svg", int(w), int(h), parts)


def torricelli_forces():
    """Three equal forces at 120° and, beside them, the same vectors head to tail: a closed equilateral triangle."""
    w, h, L = 600, 260, 100
    T = np.array([150., 140.])
    dirs = [np.array([np.cos(t), np.sin(t)]) for t in np.radians([-90, 30, 150])]
    parts = []
    for d, s in zip(dirs, ("e_A", "e_B", "e_C")):
        e = T + L * d
        parts += [seg(*T, *e, B, 3), _arrow(T, e, B)]
        parts.append(text(*(T + (L + 22) * d + [0, 5]), "mg", color=B, size=15, italic=True))
    parts += _angles120(T, [T + L * d for d in dirs], 26)
    parts.append(dot(*T, INK, 4.5))
    p = np.array([380., 200.])
    for d in dirs:
        q = p + L * d
        parts += [seg(*p, *q, A, 3), _arrow(p, q, A)]
        p = q
    parts.append(text(430, 245, "Σ = 0", color=A, size=16, italic=True))
    save("torricelli-forces.svg", w, h, parts)


def _save_wide(name, w, h, parts, ratio=1.45):
    """Tall drawings are centred on a wider canvas, so that at full column width they do not fill the screen."""
    if w < ratio * h:
        pad = (ratio * h - w) / 2
        parts = [f'<g transform="translate({pad:.1f},0)">'] + parts + ["</g>"]
        w = int(ratio * h)
    save(name, w, h, parts)


def _arrow(p, q, color, size=11):
    d = (q - p) / np.linalg.norm(q - p)
    n = np.array([-d[1], d[0]])
    a, b = q - size * d + size * 0.45 * n, q - size * d - size * 0.45 * n
    return f'<polygon points="{q[0]:.1f},{q[1]:.1f} {a[0]:.1f},{a[1]:.1f} {b[0]:.1f},{b[1]:.1f}" style="fill:{color}"/>'


def torricelli_areas():
    """Lines through A, B, C perpendicular to TA, TB, TC form an equilateral triangle; distances from P to its sides."""
    A_, B_, C_ = _TA, _TB, _TC
    T = _meet(A_, _apex(B_, C_, A_), B_, _apex(C_, A_, B_))
    lines = []
    for v in (A_, B_, C_):
        d = (v - T) / np.linalg.norm(v - T)
        lines.append((v, np.array([-d[1], d[0]]), d))
    big = [_meet(lines[i][0], lines[i][0] + lines[i][1], lines[j][0], lines[j][0] + lines[j][1])
           for i, j in ((0, 1), (1, 2), (2, 0))]
    pts = np.array(big)
    shift = np.array([30, 30]) - pts.min(axis=0)
    A_, B_, C_, T = A_ + shift, B_ + shift, C_ + shift, T + shift
    big = [b + shift for b in big]
    w, h = (pts.max(axis=0) - pts.min(axis=0) + 60).astype(int)
    P = T + np.array([70., 40.])
    parts = [_poly(big, A, 1.5, A, 0.07), _poly([A_, B_, C_], INK, 2)]
    for v in (A_, B_, C_):
        parts.append(seg(*T, *v, B, 3))
    for i, j in ((0, 1), (1, 2), (2, 0)):
        p, q = big[i], big[j]
        d = (q - p) / np.linalg.norm(q - p)
        foot = p + np.dot(P - p, d) * d
        parts.append(seg(*P, *foot, A, 1.5, "5 4"))
    for v in (A_, B_, C_):
        parts.append(seg(*P, *v, GRID, 1.2))
    g = (A_ + B_ + C_) / 3
    for v, s in zip((A_, B_, C_), "ABC"):
        parts += [dot(*v, INK, 4), _label(v, s, T, gap=18)]
    parts += [dot(*T, B, 5), text(T[0] - 18, T[1] - 8, "T", color=B, size=18, italic=True),
              dot(*P, A, 4.5), text(P[0] + 10, P[1] + 22, "P", color=A, size=18, italic=True)]
    _save_wide("torricelli-areas.svg", int(w), int(h), parts)


def torricelli_rotation():
    """Rotation by 60° about B: PA + PB + PC becomes the broken line A′P′PC, never shorter than A′C."""
    A_, B_, C_ = _TA, _TB, _TC
    def rot(X, s):
        x, y = X - B_
        c, sn = np.cos(s * np.pi / 3), np.sin(s * np.pi / 3)
        return B_ + np.array([x * c - y * sn, x * sn + y * c])
    sgn = 1 if np.linalg.norm(rot(A_, 1) - C_) > np.linalg.norm(rot(A_, -1) - C_) else -1
    A2 = rot(A_, sgn)
    P = np.array([300., 290.])
    P2 = rot(P, sgn)
    pts = np.array([A_, B_, C_, A2])
    shift = np.array([30, 30]) - pts.min(axis=0)
    A_, B_, C_, A2, P, P2 = (v + shift for v in (A_, B_, C_, A2, P, P2))
    w, h = (pts.max(axis=0) - pts.min(axis=0) + 60).astype(int)
    parts = [_poly([A_, B_, A2], A, 1, A, 0.07, "5 4"), _poly([A_, B_, C_], INK, 2),
             _poly([B_, P, P2], A, 1.2), seg(*A2, *C_, GRID, 1.5, "4 4")]
    parts.append(f'<polyline points="{A2[0]:.1f},{A2[1]:.1f} {P2[0]:.1f},{P2[1]:.1f} {P[0]:.1f},{P[1]:.1f} '
                 f'{C_[0]:.1f},{C_[1]:.1f}" style="fill:none;stroke:{B};stroke-width:3;stroke-linejoin:round"/>')
    g = (A_ + B_ + C_) / 3
    for v, s in zip((A_, B_, C_), "ABC"):
        parts += [dot(*v, INK, 4), _label(v, s, g)]
    parts += [dot(*A2, A, 4), _label(A2, "A′", B_, A),
              dot(*P, B, 4.5), text(P[0] + 10, P[1] + 20, "P", color=B, size=17, italic=True),
              dot(*P2, B, 4.5), text(P2[0] - 26, P2[1] + 4, "P′", color=B, size=17, italic=True)]
    _save_wide("torricelli-rotation.svg", int(w), int(h), parts)


def torricelli_napoleon():
    """Centres of the outer equilateral triangles form an equilateral triangle; their circles meet at T."""
    A_, B_, C_ = _TA, _TB, _TC
    sides = ((B_, C_), (C_, A_), (A_, B_))
    ap = [_apex(p, q, r) for (p, q), r in zip(sides, (A_, B_, C_))]
    cen = [(p + q + a) / 3 for (p, q), a in zip(sides, ap)]
    rad = [np.linalg.norm(c - p) for c, (p, q) in zip(cen, sides)]
    T = _meet(A_, ap[0], B_, ap[1])
    lo = np.min([c - r for c, r in zip(cen, rad)], axis=0)
    hi = np.max([c + r for c, r in zip(cen, rad)], axis=0)
    shift = np.array([20, 20]) - lo
    A_, B_, C_, T = A_ + shift, B_ + shift, C_ + shift, T + shift
    ap, cen = [a + shift for a in ap], [c + shift for c in cen]
    w, h = (hi - lo + 40).astype(int)
    parts = []
    for c, r in zip(cen, rad):
        parts.append(f'<circle cx="{c[0]:.1f}" cy="{c[1]:.1f}" r="{r:.1f}" style="fill:none;stroke:{GRID};stroke-width:1.3"/>')
    for (p, q), a in zip(((B_, C_), (C_, A_), (A_, B_)), ap):
        parts.append(_poly([p, q, a], A, 1, A, 0.06))
    parts.append(_poly([A_, B_, C_], INK, 2))
    for v in (A_, B_, C_):
        parts.append(seg(*T, *v, B, 2.5))
    parts.append(_poly(cen, A, 2.6))
    parts += [dot(*c, A, 4) for c in cen]
    g = (A_ + B_ + C_) / 3
    for v, s in zip((A_, B_, C_), "ABC"):
        parts += [dot(*v, INK, 4), _label(v, s, g, gap=16)]
    parts += [dot(*T, B, 5), text(T[0] - 16, T[1] - 10, "T", color=B, size=18, italic=True)]
    _save_wide("torricelli-napoleon.svg", int(w), int(h), parts)


def _torricelli_of(A_, B_, C_):
    """Torricelli point, or the vertex with an angle of 120° or more."""
    P = (A_, B_, C_)
    for i in range(3):
        u, v = P[(i + 1) % 3] - P[i], P[(i + 2) % 3] - P[i]
        if np.dot(u, v) / (np.linalg.norm(u) * np.linalg.norm(v)) <= -0.5:
            return P[i]
    return _meet(A_, _apex(B_, C_, A_), B_, _apex(C_, A_, B_))


def _iso(x, y, z, o=(0., 0.), s=1.0):
    """Isometric-ish projection: x to the right and down, y to the left and down, z up."""
    return np.array([o[0] + s * (x - y) * 0.87, o[1] + s * ((x + y) * 0.5 - z)])


def torricelli_table():
    """The physicist's experiment in 3D: a glass table with three holes, strings tied in a knot P, equal weights below.
    The knot is drawn away from its rest point T, so that the lengths r and h of the energy formula can be read off."""
    w, h, o = 660, 640, (320., 150.)
    P = lambda x, y, z: _iso(x, y, z, o)
    L, D, th, legh = 300, 220, 14, 270
    holes3 = [np.array([70., 150.]), np.array([215., 180.]), np.array([175., 40.])]
    T2 = _torricelli_of(*holes3)
    K2 = T2 + np.array([-38., 22.])                       # the knot, pulled away from T
    r = [np.linalg.norm(K2 - q) for q in holes3]
    ell = max(r) + 150                                    # the length of one string, in table units
    hang = [ell - ri for ri in r]
    parts = []
    for x, y in ((14, 14), (L - 14, 14), (L - 14, D - 14), (14, D - 14)):          # under the glass: legs,
        leg = seg(*P(x, y, -th), *P(x, y, -th - legh), INK, 5)
        parts.append(leg.replace("stroke-width:5", "stroke-width:4;stroke-opacity:0.3") if x == y else leg)
    for (x, y), dz in zip(holes3, hang):                                          # hanging strings, weights
        parts.append(seg(*P(x, y, 0), *P(x, y, -dz), INK, 1.3))
    for (x, y), dz in zip(holes3, hang):
        c = P(x, y, -dz - 16)
        parts.append(f'<rect x="{c[0] - 13:.1f}" y="{c[1] - 16:.1f}" width="26" height="32" rx="4" '
                     f'style="fill:{A};stroke:{INK};stroke-width:1"/>')
        parts.append(seg(c[0], c[1] + 18, c[0], c[1] + 42, B, 2))
        parts.append(_arrow(np.array([c[0], c[1] + 30]), np.array([c[0], c[1] + 46]), B, 9))
    front = [P(0, D, 0), P(L, D, 0), P(L, D, -th), P(0, D, -th)]
    side = [P(L, 0, 0), P(L, D, 0), P(L, D, -th), P(L, 0, -th)]
    top = [P(0, 0, 0), P(L, 0, 0), P(L, D, 0), P(0, D, 0)]
    parts += [_poly(front, INK, 1.2, A, 0.45), _poly(side, INK, 1.2, A, 0.55), _poly(top, INK, 1.5, A, 0.22)]
    knot, rest = P(*K2, 0), P(*T2, 0)
    for x, y in holes3:
        c = P(x, y, 0)
        parts.append(f'<ellipse cx="{c[0]:.1f}" cy="{c[1]:.1f}" rx="7" ry="4" style="fill:{INK}"/>')
    for x, y in holes3:
        parts.append(seg(*knot, *P(x, y, 0), B, 3))
    parts += [dot(*rest, B, 5, hollow=True), dot(*knot, B, 5)]
    tex = []
    for (x, y), s, d in zip(holes3, "ABC", ((-16, -10), (12, -10), (12, -10))):
        c = P(x, y, 0)
        tex.append((c[0] + d[0], c[1] + d[1], s, 19, "middle", INK))
    tex += [(knot[0] - 4, knot[1] + 24, "P", 19, "middle", B), (rest[0] + 16, rest[1] + 20, "T", 19, "middle", B)]
    for (x, y), s in zip(holes3, "ABC"):                  # r on the table, along each string
        m = (knot + P(x, y, 0)) / 2
        v = P(x, y, 0) - knot
        n = np.array([v[1], -v[0]]) / np.linalg.norm(v)
        if n[1] > 0:
            n = -n
        tex.append((m[0] + 16 * n[0], m[1] + 16 * n[1] + 6, f"r_{s}", 17, "middle", B))
    for (x, y), dz, s in zip(holes3, hang, "ABC"):         # h under the table, beside each string
        c = P(x, y, -dz * 0.55)
        tex.append((c[0] + 8, c[1], f"h_{s}", 17, "start", INK) if s == "B" else (c[0] - 8, c[1], f"h_{s}", 17, "end", INK))
    for (x, y), dz in zip(holes3, hang):
        c = P(x, y, -dz - 16)
        tex.append((c[0], c[1] + 6, "m", 15, "middle", "#fff"))
        tex.append((c[0] + 9, c[1] + 46, "mg", 15, "start", B))
    tex += [(w / 2, 36, r"h_A = L - r_A, \quad h_B = L - r_B, \quad h_C = L - r_C", 19, "middle", INK),
            (w / 2, 76, r"U = -mg\,(h_A + h_B + h_C) = \mathrm{const} + mg\,(r_A + r_B + r_C)", 19, "middle", INK)]
    parts += latex(tex)
    save("torricelli-table.svg", w, h, parts)


def torricelli_projection():
    """Top view: the unit vectors of the strings at T add up to zero, and each |PX| is at least its projection."""
    w = 640
    A_, B_, C_ = np.array([70., 250.]), np.array([360., 262.]), np.array([215., 40.])
    T = _torricelli_of(A_, B_, C_)
    Pp = T + np.array([62., -58.])
    parts = [_poly([A_, B_, C_], GRID, 1, dash="4 4")]
    tex = []
    for X, s in zip((A_, B_, C_), "ABC"):
        e = (X - T) / np.linalg.norm(X - T)
        F = T + np.dot(Pp - T, e) * e                     # the foot of the perpendicular from P to the line TX
        parts.append(seg(*T, *X, B, 1.5))
        if np.dot(F - T, e) < 0:
            parts.append(seg(*F, *T, GRID, 1.5, "4 4"))
        parts.append(seg(*F, *X, A, 6))
        parts[-1] = parts[-1].replace("stroke-width:6", "stroke-width:6;stroke-opacity:0.25")
        parts.append(seg(*Pp, *F, INK, 1, "2 3"))
        n = (Pp - F) / (np.linalg.norm(Pp - F) or 1)
        q1, q2 = F + 8 * e, F + 8 * e + 8 * n
        parts.append(f'<polyline points="{q1[0]:.1f},{q1[1]:.1f} {q2[0]:.1f},{q2[1]:.1f} {F[0] + 8 * n[0]:.1f},'
                     f'{F[1] + 8 * n[1]:.1f}" style="fill:none;stroke:{INK};stroke-width:1"/>')
        parts.append(seg(*Pp, *X, A, 1.6, "6 4"))
        tip = T + 52 * e
        parts.append(seg(*T, *(tip - 6 * e), B, 3))
        parts.append(_arrow(T, tip, B, 12))
        side = np.array([-e[1], e[0]])
        if np.dot(side, Pp - T) > 0:
            side = -side
        lab = T + 40 * e + 18 * side
        tex.append((lab[0], lab[1] + 6, rf"\mathbf{{e}}_{s}", 18, "middle", B))
    g = (A_ + B_ + C_) / 3
    for X, s in zip((A_, B_, C_), "ABC"):
        parts.append(dot(*X, INK, 4))
        v = (X - g) / np.linalg.norm(X - g)
        tex.append((X[0] + 20 * v[0], X[1] + 20 * v[1] + 7, s, 19, "middle", INK))
    parts += [dot(*T, B, 5), dot(*Pp, A, 5)]
    tex += [(T[0] - 6, T[1] + 26, "T", 19, "middle", B), (Pp[0] + 14, Pp[1] - 8, "P", 19, "middle", A)]
    y0 = 320
    tex += [(w / 2, y0, r"|PA| \ge \mathbf{e}_A\cdot(A - P), \quad |PB| \ge \mathbf{e}_B\cdot(B - P), \quad "
                        r"|PC| \ge \mathbf{e}_C\cdot(C - P)", 18, "middle", INK),
            (w / 2, y0 + 40, r"\mathbf{e}_A + \mathbf{e}_B + \mathbf{e}_C = \mathbf{0}", 18, "middle", B),
            (w / 2, y0 + 80, r"|PA| + |PB| + |PC| \;\ge\; \mathbf{e}_A\cdot(A - T) + \mathbf{e}_B\cdot(B - T) + "
                             r"\mathbf{e}_C\cdot(C - T)", 18, "middle", INK),
            (w / 2, y0 + 120, r"= |TA| + |TB| + |TC|", 18, "middle", INK)]
    parts += latex(tex)
    _save_wide("torricelli-projection.svg", w, y0 + 140, parts)


def torricelli_pulleys():
    """Three rollers at A, B, C, one elastic band wound round them and threaded through a small ring at T."""
    A_, B_, C_ = np.array([90., 300.]), np.array([470., 300.]), np.array([230., 60.])
    T = _torricelli_of(A_, B_, C_)
    r, parts = 22, []
    for v in (A_, B_, C_):
        d = (v - T) / np.linalg.norm(v - T)
        n = np.array([-d[1], d[0]])
        p1, p2 = v + r * n, v - r * n
        q1, q2 = T + 5 * n, T - 5 * n
        parts += [seg(*q1, *p1, B, 2.4), seg(*q2, *p2, B, 2.4)]
        far = v + r * d
        cr = lambda u, w: u[0] * w[1] - u[1] * w[0]
        sw = 1 if cr(p1 - v, far - v) > 0 else 0
        parts.append(f'<path d="M{p1[0]:.1f} {p1[1]:.1f} A{r} {r} 0 0 {sw} {far[0]:.1f} {far[1]:.1f} '
                     f'A{r} {r} 0 0 {sw} {p2[0]:.1f} {p2[1]:.1f}" style="fill:none;stroke:{B};stroke-width:2.4"/>')
    for v, s in zip((A_, B_, C_), "ABC"):
        parts += [f'<circle cx="{v[0]:.1f}" cy="{v[1]:.1f}" r="{r - 2}" style="fill:{A};fill-opacity:.18;stroke:{INK};stroke-width:1.5"/>',
                  dot(*v, INK, 3)]
        g = (A_ + B_ + C_) / 3
        parts.append(_label(v, s, g, gap=40))
    parts += [f'<circle cx="{T[0]:.1f}" cy="{T[1]:.1f}" r="9" style="fill:none;stroke:{INK};stroke-width:3"/>',
              text(T[0] - 26, T[1] + 6, "T", color=INK, size=18, italic=True)]
    parts += _angles120(T, (A_, B_, C_), 34)
    save("torricelli-pulleys.svg", 560, 370, parts)


def torricelli_obtuse():
    """An angle of 120° or more at C: no inner point sees the sides at 120°, the best network is CA + CB."""
    A_, B_, C_ = np.array([40., 220.]), np.array([500., 220.]), np.array([300., 130.])
    parts = [_poly([A_, B_, C_], INK, 2), seg(*A_, *B_, GRID, 1.2, "5 4"),
             seg(*C_, *A_, B, 3.5), seg(*C_, *B_, B, 3.5)]
    u, v = A_ - C_, B_ - C_
    a1, a2 = np.arctan2(u[1], u[0]), np.arctan2(v[1], v[0])
    r = 30
    parts.append(f'<path d="M{C_[0] + r * np.cos(a1):.1f} {C_[1] + r * np.sin(a1):.1f} A{r} {r} 0 0 0 '
                 f'{C_[0] + r * np.cos(a2):.1f} {C_[1] + r * np.sin(a2):.1f}" style="fill:none;stroke:{B};stroke-width:1.3"/>')
    ang = np.degrees(np.arccos(np.dot(u, v) / np.linalg.norm(u) / np.linalg.norm(v)))
    parts.append(text(C_[0] - 4, C_[1] + 54, f"{ang:.0f}° ≥ 120°", color=B, size=14))
    g = (A_ + B_ + C_) / 3
    for p, s in zip((A_, B_, C_), "ABC"):
        parts += [dot(*p, INK, 4), _label(p, s, g, gap=18)]
    parts.append(text(C_[0] + 14, C_[1] - 14, "= T", color=B, size=16, italic=True, anchor="start"))
    save("torricelli-obtuse.svg", 540, 260, parts)


def _centers(A_, B_, C_):
    a, b, c = np.linalg.norm(B_ - C_), np.linalg.norm(C_ - A_), np.linalg.norm(A_ - B_)
    G = (A_ + B_ + C_) / 3
    I = (a * A_ + b * B_ + c * C_) / (a + b + c)
    d = 2 * (A_[0] * (B_[1] - C_[1]) + B_[0] * (C_[1] - A_[1]) + C_[0] * (A_[1] - B_[1]))
    sq = [p @ p for p in (A_, B_, C_)]
    O = np.array([sq[0] * (B_[1] - C_[1]) + sq[1] * (C_[1] - A_[1]) + sq[2] * (A_[1] - B_[1]),
                  sq[0] * (C_[0] - B_[0]) + sq[1] * (A_[0] - C_[0]) + sq[2] * (B_[0] - A_[0])]) / d
    H = A_ + B_ + C_ - 2 * O
    return {"G": G, "I": I, "H": H, "O": O}


def torricelli_centers():
    """Torricelli point among the classical centres: scalene obtuse, isosceles, equilateral."""
    tris = [
        [np.array([0., 230.]), np.array([300., 230.]), np.array([95., 120.])],
        [np.array([370., 230.]), np.array([510., 230.]), np.array([440., 20.])],
        [np.array([570., 230.]), np.array([760., 230.]), np.array([665., 230 - 190 * np.sqrt(3) / 2])],
    ]
    marks = {"G": lambda p: dot(*p, A, 3.5),
             "I": lambda p: dot(*p, A, 4, hollow=True),
             "H": lambda p: f'<rect x="{p[0] - 3.5:.1f}" y="{p[1] - 3.5:.1f}" width="7" height="7" style="fill:{A}"/>',
             "O": lambda p: seg(p[0] - 4, p[1] - 4, p[0] + 4, p[1] + 4, A, 2) + seg(p[0] - 4, p[1] + 4, p[0] + 4, p[1] - 4, A, 2)}
    parts, pts = [], []
    for k, (A_, B_, C_) in enumerate(tris):
        T = _torricelli_of(A_, B_, C_)
        cs = _centers(A_, B_, C_)
        pts += [A_, B_, C_] + list(cs.values())
        parts.append(_poly([A_, B_, C_], INK, 1.8))
        if k == 0:
            O = cs["O"]
            R = np.linalg.norm(A_ - O)
            parts.append(seg(*cs["H"], *O, GRID, 1, "4 4"))
        if k == 1:
            parts.append(seg(440, 10, 440, 242, GRID, 1, "4 4"))
        for v in (A_, B_, C_):
            parts.append(seg(*T, *v, B, 1.6))
        for name, p in cs.items():
            parts.append(marks[name](p))
            if k == 0:
                dv = np.array({"G": (-1, 0.4), "I": (0.2, -1), "H": (1, 0), "O": (1, 0)}[name])
                parts.append(text(p[0] + 14 * dv[0], p[1] + 14 * dv[1] + 5, name, color=A, size=14, italic=True))
        parts.append(dot(*T, B, 4.5))
        if k == 0:
            parts.append(text(T[0] - 4, T[1] + 22, "T", color=B, size=15, italic=True))
    pts = np.array(pts)
    lo, hi = pts.min(axis=0) - 25, pts.max(axis=0) + 25
    parts = [f'<g transform="translate({-lo[0]:.1f},{-lo[1]:.1f})">'] + parts + ["</g>"]
    save("torricelli-centers.svg", int(hi[0] - lo[0]), int(hi[1] - lo[1]), parts)


def torricelli_square():
    """Four networks for the corners of a square: three sides, the cross, and the two Steiner trees."""
    s, gap, y0, parts = 150, 40, 25, []
    h = s / (2 * np.sqrt(3))
    for k in range(4):
        x0 = 20 + k * (s + gap)
        Q = [np.array([x0, y0 + s]), np.array([x0 + s, y0 + s]), np.array([x0 + s, y0]), np.array([x0, y0])]
        c = (Q[0] + Q[2]) / 2
        parts.append(_poly(Q, GRID, 1, "none", 1, "4 4"))
        if k == 0:
            edges = [(Q[0], Q[1]), (Q[1], Q[2]), (Q[2], Q[3])]
        elif k == 1:
            edges = [(c, q) for q in Q]
        elif k == 2:
            S1, S2 = np.array([x0 + h, c[1]]), np.array([x0 + s - h, c[1]])
            edges = [(S1, Q[0]), (S1, Q[3]), (S1, S2), (S2, Q[1]), (S2, Q[2])]
        else:
            S1, S2 = np.array([c[0], y0 + s - h]), np.array([c[0], y0 + h])
            edges = [(S1, Q[0]), (S1, Q[1]), (S1, S2), (S2, Q[2]), (S2, Q[3])]
        col = B if k >= 2 else INK
        for p, q in edges:
            parts.append(seg(*p, *q, col, 3))
        for q in Q:
            parts.append(dot(*q, INK, 4))
        if k >= 2:
            parts += [dot(*S1, B, 4), dot(*S2, B, 4)]
        label = ["3", "2√2", "1 + √3", "1 + √3"][k]
        parts.append(text(x0 + s / 2, y0 + s + 30, label, color=col, size=16))
    save("torricelli-square.svg", 20 + 4 * s + 3 * gap + 20, y0 + s + 45, parts)


# ---- Что тебе снится, крейсер Аврора? (docs/crud-benchmark.*.md) ------------------------------------------------
# Run 47753846452 of krm-demo/ai-benchmarks (2026-12-07), a table of 10 000 orders, ops/s by threads K
# (each target up to its own most: Aurora PostgreSQL 128, MongoDB Atlas 100, DynamoDB 256).
CRUD_K = [1, 4, 16, 64]
CRUD_DDB_UPDATE = [16.4, 65.4, 261.5, 1022.7, 3882.3]
CRUD_PG_UPDATE = [16.9, 65.8, 266.2, 845.8, 1424.5]
CRUD_PG_NEWEST = [8.5, 19.2, 24.6, 25.9, 26.5]
CRUD_ATLAS_UPDATE = [16.8, 67.1, 257.7, 898.0, 1280.9]
CRUD_ATLAS_NEWEST = [6.6, 19.8, 26.9, 38.4, 38.2]


def crud_threads():
    """ops/s against threads, both axes logarithmic: the dotted line is K times one thread (Little's law),
    DynamoDB update (b) follows it to 256, Aurora PostgreSQL (a) and MongoDB Atlas (ink) updates bend after 64,
    their query over the whole table (dashed, hollow) stays flat."""
    x0, y0, w, h = 70, 20, 560, 300
    lx = lambda k: x0 + np.log2(k) / 8 * w
    ly = lambda v: y0 + h - np.log10(v) / 4 * h
    parts = []
    for e in (0, 1, 2, 3, 4):
        y = ly(10 ** e)
        parts.append(seg(x0, y, x0 + w, y, GRID))
        parts.append(text(x0 - 8, y + 5, pow10(e), "end"))
    for k in (1, 4, 16, 64, 256):
        x = lx(k)
        parts.append(seg(x, y0 + h, x, y0 + h + 5))
        parts.append(text(x, y0 + h + 22, str(k)))
    parts.append(seg(x0, y0 + h, x0 + w, y0 + h))
    parts.append(seg(x0, y0, x0, y0 + h))
    parts.append(text(x0 + w + 14, y0 + h + 5, "K", "start", italic=True))

    def series(ks, vs, color, dash=None, hollow=False, dots=True):
        pts = " ".join(f"{lx(k):.1f},{ly(v):.1f}" for k, v in zip(ks, vs))
        d = f";stroke-dasharray:{dash}" if dash else ""
        out = [f'<polyline points="{pts}" style="fill:none;stroke:{color};stroke-width:2;stroke-linejoin:round{d}"/>']
        return out + ([dot(lx(k), ly(v), color, 3.6, hollow) for k, v in zip(ks, vs)] if dots else [])

    parts += series([1, 256], [16.4, 16.4 * 256], INK, dash="2 6", dots=False)
    parts += series(CRUD_K + [256], CRUD_DDB_UPDATE, B)
    parts += series(CRUD_K + [128], CRUD_PG_UPDATE, A)
    parts += series(CRUD_K + [100], CRUD_ATLAS_UPDATE, INK)
    parts += series(CRUD_K + [128], CRUD_PG_NEWEST, A, dash="6 5", hollow=True)
    parts += series(CRUD_K + [100], CRUD_ATLAS_NEWEST, INK, dash="6 5", hollow=True)
    save("crud-benchmark-threads.svg", x0 + w + 40, y0 + h + 40, parts)


def _bell_quads(n=18, lim=3.0, hz=130.0):
    """The bell surface z = e^(-(x² + y²)/2) as quads (x, y, corners in 3D), for the painter's algorithm."""
    g = np.linspace(-lim, lim, n + 1)
    f = lambda x, y: hz * np.exp(-(x * x + y * y) / 2)
    quads = []
    for i in range(n):
        for j in range(n):
            xs, ys = (g[i], g[i + 1], g[i + 1], g[i]), (g[j], g[j], g[j + 1], g[j + 1])
            quads.append(((g[i] + g[i + 1]) / 2 + (g[j] + g[j + 1]) / 2,
                          [(x, y, f(x, y)) for x, y in zip(xs, ys)]))
    return quads, f


def _bell_panel(o, s, extra):
    """One view of the bell: the base square, then the surface and the extra pieces, from the back to the front.
    extra: (depth, 3D polygon, stroke, fill, opacity) of a slice or a shell."""
    P = lambda x, y, z: _iso(x, y, z / s, o, s)
    quads, f = _bell_quads()
    base = [P(-3, -3, 0), P(3, -3, 0), P(3, 3, 0), P(-3, 3, 0)]
    parts = [_poly(base, GRID, 1, "none", 1, "4 3")]
    items = [(d, q, A, A, 0.16, 0.4) for d, q in quads] + [(d, q, st, fi, op, 1.2) for d, q, st, fi, op in extra]
    for _, q, st, fi, op, w in sorted(items, key=lambda t: t[0]):
        parts.append(_poly([P(*c) for c in q], st, w, fi, op))
    return parts, P, f


def gauss_bell():
    """The volume under the bell e^(-(x² + y²)/2), two ways: a slice x = const (left) and a cylindrical shell (right)."""
    s, hz = 34.0, 130.0
    f = lambda x, y: hz * np.exp(-(x * x + y * y) / 2)
    x0, ys = 0.6, np.linspace(-3, 3, 61)
    slice_ = [(x0 + (a + b) / 2 + 0.01, [(x0, a, 0), (x0, b, 0), (x0, b, f(x0, b)), (x0, a, f(x0, a))], B, B, 0.55)
              for a, b in zip(ys[:-1], ys[1:])]
    r0, ts = 1.1, np.linspace(0, 2 * np.pi, 73)
    h0 = hz * np.exp(-r0 * r0 / 2)
    shell = [(r0 * (np.cos(a) + np.sin(a) + np.cos(b) + np.sin(b)) / 2 + 0.01,
              [(r0 * np.cos(a), r0 * np.sin(a), 0), (r0 * np.cos(b), r0 * np.sin(b), 0),
               (r0 * np.cos(b), r0 * np.sin(b), h0), (r0 * np.cos(a), r0 * np.sin(a), h0)], B, B, 0.45)
             for a, b in zip(ts[:-1], ts[1:])]
    left, P1, _ = _bell_panel((220., 150.), s, slice_)
    right, P2, _ = _bell_panel((660., 150.), s, shell)
    parts = left + right
    tex = [(220, 312, r"I^2 = \int_{-\infty}^{\infty} \Big(\int_{-\infty}^{\infty} e^{-(x^2+y^2)/2}\,dy\Big)\,dx = I \cdot I", 21, "middle", INK),
           (660, 312, r"\int_0^{\infty} 2\pi r \cdot e^{-r^2/2}\,dr = 2\pi", 21, "middle", INK)]
    a = P1(x0, 3, 0)
    tex.append((a[0] - 10, a[1] + 10, r"x = \mathrm{const}", 19, "end", B))
    c, b = P2(0, 0, 0), P2(r0 / np.sqrt(2), -r0 / np.sqrt(2), 0)
    parts.append(seg(*c, *b, B, 1.6))
    tex.append((b[0] + 10, b[1] + 7, r"r", 21, "start", B))
    parts += latex(tex)
    save("gauss-bell.svg", 880, 335, parts)


def gauss_binomial():
    """De Moivre's discovery: the binomial distribution for n = 20 coin tosses and the bell that fits it."""
    n = 20
    k = np.arange(n + 1)
    from math import comb
    pk = np.array([comb(n, int(i)) for i in k]) / 2 ** n
    m, sd = n / 2, np.sqrt(n) / 2
    p = Plot(60, 20, 560, 260, (-0.5, n + 0.5), (0, 0.19))
    parts = p.frame([0, 5, 10, 15, 20], [0, 0.05, 0.1, 0.15], "k", xfmt=lambda v: str(int(v)),
                    yfmt=lambda v: f"{v:.2f}")
    for i, v in zip(k, pk):
        x0, x1 = p.px(i - 0.42), p.px(i + 0.42)
        parts.append(f'<rect x="{x0:.1f}" y="{p.py(v):.1f}" width="{x1 - x0:.1f}" height="{p.py(0) - p.py(v):.1f}" '
                     f'style="fill:{A};fill-opacity:0.35;stroke:{A};stroke-width:1"/>')
    xs = np.linspace(-0.5, n + 0.5, 300)
    parts += p.line(xs, np.exp(-(xs - m) ** 2 / (2 * sd * sd)) / (sd * np.sqrt(2 * np.pi)), B, 2.2)
    parts += latex([(p.px(14.2), p.py(0.15), r"\frac{1}{\sigma\sqrt{2\pi}}\, e^{-(k-n/2)^2/(2\sigma^2)}", 19, "start", B),
                    (p.px(14.2), p.py(0.112), r"\sigma = \sqrt{n}/2", 19, "start", B),
                    (p.px(0.3), p.py(0.16), r"\frac{n!}{k!\,(n-k)!\,2^n}, \quad n = 20", 19, "start", A)])
    save("gauss-binomial.svg", 680, 330, parts)


def _mix(c1, c2, t):
    a = [int(c1[i:i + 2], 16) for i in (1, 3, 5)]
    b = [int(c2[i:i + 2], 16) for i in (1, 3, 5)]
    return "#" + "".join(f"{round(x + (y - x) * t):02x}" for x, y in zip(a, b))


def _bell3d(kind, o, s=58.0, az=np.radians(35), el=np.radians(28), hz=3.2):
    """A shaded Gaussian bell e^(-(x² + y²)/2) over a square (a cartesian grid on it) or a disc (rings and diameters).
    Painter's algorithm for the surface; the grid lines go on top, cut where a depth buffer says they are hidden.
    The shading is fixed colours (a light porcelain blue), not CSS variables: it must stay opaque in both skins."""
    from scipy.ndimage import maximum_filter
    f = lambda x, y: np.exp(-(x * x + y * y) / 2)
    c, si = np.cos(az), np.sin(az)

    def P(x, y, z):
        xr, yr = c * x - si * y, si * x + c * y
        return (o[0] + s * xr, o[1] + s * (yr * np.sin(el) - hz * z * np.cos(el))), yr * np.cos(el) + hz * z * np.sin(el)

    def shade(x, y):
        n = np.array([x * f(x, y) * hz, y * f(x, y) * hz, 1.0])
        lt = np.array([-0.5, 0.6, 0.75])
        return max(0.0, float(n @ lt) / np.linalg.norm(n) / np.linalg.norm(lt))

    cells, lines = [], []
    if kind == "square":
        n, k, lim = 40, 5, 3.0
        g = np.linspace(-lim, lim, n + 1)
        for i in range(n):
            for j in range(n):
                cells.append([(g[i], g[j]), (g[i + 1], g[j]), (g[i + 1], g[j + 1]), (g[i], g[j + 1])])
        for v in g[::k]:
            ts = np.linspace(-lim, lim, 121)
            lines += [[(v, t) for t in ts], [(t, v) for t in ts]]
        rim = [(-lim, -lim), (lim, -lim), (lim, lim), (-lim, lim), (-lim, -lim)]
        X, Y = np.meshgrid(np.linspace(-lim, lim, 900), np.linspace(-lim, lim, 900))
    else:
        R, nr, nt = 3.0 * 2 / np.sqrt(np.pi), 14, 64           # the disc of the same area as the square
        rs, ts = np.linspace(0, R, nr + 1), np.linspace(0, 2 * np.pi, nt + 1)
        pt = lambda r, t: (r * np.cos(t), r * np.sin(t))
        for i in range(nr):
            for j in range(nt):
                cells.append([pt(rs[i], ts[j]), pt(rs[i + 1], ts[j]), pt(rs[i + 1], ts[j + 1]), pt(rs[i], ts[j + 1])])
        for r in rs[2::2]:
            lines.append([pt(r, t) for t in np.linspace(0, 2 * np.pi, 181)])
        for t in ts[:-1:8]:
            lines.append([pt(r, t) for r in np.linspace(0, R, 61)])
        rim = [pt(R, t) for t in np.linspace(0, 2 * np.pi, 121)]
        rr, tt = np.meshgrid(np.linspace(0, R, 500), np.linspace(0, 2 * np.pi, 1800))
        X, Y = rr * np.cos(tt), rr * np.sin(tt)
    parts = []
    depth = lambda q: np.mean([P(x, y, f(x, y))[1] for x, y in q])
    for q in sorted(cells, key=depth):
        cx, cy = np.mean([a for a, _ in q]), np.mean([b for _, b in q])
        col = _mix("#ffffff", "#1456b8", 0.12 + 0.6 * (1 - shade(cx, cy)) ** 1.2)
        pts = " ".join(f"{a:.1f},{b:.1f}" for a, b in (P(x, y, f(x, y))[0] for x, y in q))
        parts.append(f'<polygon points="{pts}" style="fill:{col};stroke:{col};stroke-width:0.6"/>')
    W, H, SC = 1000, 500, 2                                   # depth buffer, half-pixel cells
    zb = np.full((H * SC, W * SC), -1e9)
    (px, py), dd = P(X, Y, f(X, Y))
    np.maximum.at(zb, (np.clip((py * SC).astype(int), 0, H * SC - 1), np.clip((px * SC).astype(int), 0, W * SC - 1)), dd)
    zb = maximum_filter(zb, size=5)
    ink = "#1d3a66"

    def polyline(run, width=1.0, opacity=0.85):
        pts = " ".join(f"{a:.1f},{b:.1f}" for a, b in run)
        return (f'<polyline points="{pts}" style="fill:none;stroke:{ink};stroke-width:{width};stroke-opacity:{opacity};'
                f'stroke-linejoin:round;stroke-linecap:round"/>')

    for ln in lines + [rim]:
        run = []
        for x, y in ln:
            (sx, sy), d = P(x, y, f(x, y))
            if d >= zb[min(int(sy * SC), H * SC - 1), min(int(sx * SC), W * SC - 1)] - 0.12:
                run.append((sx, sy))
            else:
                if len(run) > 1:
                    parts.append(polyline(run))
                run = []
        if len(run) > 1:
            parts.append(polyline(run))
    return parts


def gauss_bells():
    """The same bell over a square (a cartesian grid: slices x = const) and over a disc (rings of equal height and
    diameters, the lines of steepest descent)."""
    save("gauss-bells.svg", 970, 400, _bell3d("square", (250, 240)) + _bell3d("round", (720, 240)))


def gauss_tails():
    """Top view: the disc of radius R inside the square [-R, R]² inside the disc of radius R√2. The bell is positive,
    so the integrals over them are in the same order, and both discs give 2π in the limit."""
    w, h, cx, cy, u = 620, 330, 165, 165, 95
    parts = []
    big, sq, small = u * np.sqrt(2), u, u
    parts.append(f'<circle cx="{cx}" cy="{cy}" r="{big:.1f}" style="fill:{A};fill-opacity:0.10;stroke:{A};stroke-width:1.5;stroke-dasharray:5 4"/>')
    parts.append(f'<rect x="{cx - sq}" y="{cy - sq}" width="{2 * sq}" height="{2 * sq}" style="fill:{B};fill-opacity:0.18;stroke:{B};stroke-width:2"/>')
    parts.append(f'<circle cx="{cx}" cy="{cy}" r="{small}" style="fill:{A};fill-opacity:0.22;stroke:{A};stroke-width:1.5"/>')
    for r in (0.6, 1.2, 1.8):                                   # level lines of the bell, faint
        parts.append(f'<circle cx="{cx}" cy="{cy}" r="{r * u / 2:.1f}" style="fill:none;stroke:{INK};stroke-opacity:0.25;stroke-width:1"/>')
    parts.append(seg(cx, cy, cx + small, cy, A, 1.5))
    parts.append(seg(cx, cy, cx + big / np.sqrt(2), cy - big / np.sqrt(2), A, 1.5, "4 3"))
    parts.append(dot(cx, cy, INK, 2.5))
    tex = [(cx + small / 2, cy + 20, "R", 18, "middle", A),
           (cx + u + 8, cy - u - 8, r"R\sqrt{2}", 18, "start", A),
           (450, 95, r"2\pi\,(1 - e^{-R^2/2})", 20, "middle", A),
           (450, 135, r"\le \; I(R)^2 \; \le", 20, "middle", B),
           (450, 175, r"2\pi\,(1 - e^{-R^2})", 20, "middle", A),
           (450, 245, r"R \to \infty: \quad I^2 = 2\pi", 22, "middle", INK)]
    parts += latex(tex)
    save("gauss-tails.svg", w, h, parts)


# ---- Native th-tool (docs/th-tool-native.*.md) ------------------------------------------------------------------
# Figures without words: the boxes carry numbers, the captions say what they are.

def _box(x, y, w, h, n=None, color=INK, fill="none", size=17, width=1.6, dash=None):
    d = f";stroke-dasharray:{dash}" if dash else ""
    out = [f'<rect x="{x:.1f}" y="{y:.1f}" width="{w:.1f}" height="{h:.1f}" rx="7" '
           f'style="fill:{fill};stroke:{color};stroke-width:{width}{d}"/>']
    if n is not None:
        out.append(text(x + w / 2, y + h / 2 + size * 0.35, n, color=color, size=size))
    return out


def _link(p, q, color=INK, width=1.6, dash=None, bend=0.0):
    """An arrow from p to q; bend > 0 curves it to the left of the direction of travel."""
    p, q = np.array(p, float), np.array(q, float)
    d = f";stroke-dasharray:{dash}" if dash else ""
    if bend:
        m = (p + q) / 2
        t = (q - p) / np.linalg.norm(q - p)
        c = m + bend * np.array([t[1], -t[0]])
        path = f'<path d="M{p[0]:.1f},{p[1]:.1f} Q{c[0]:.1f},{c[1]:.1f} {q[0]:.1f},{q[1]:.1f}" '
        tip = _arrow(c, q, color, 10)
    else:
        path = f'<path d="M{p[0]:.1f},{p[1]:.1f} L{q[0]:.1f},{q[1]:.1f}" '
        tip = _arrow(p, q, color, 10)
    return [path + f'style="fill:none;stroke:{color};stroke-width:{width}{d}"/>', tip]


def _clock(cx, cy, r=9, color=B):
    return [f'<circle cx="{cx:.1f}" cy="{cy:.1f}" r="{r}" style="fill:var(--fig-bg,#fff);stroke:{color};stroke-width:1.6"/>',
            seg(cx, cy, cx, cy - r * 0.62, color, 1.6), seg(cx, cy, cx + r * 0.5, cy, color, 1.6)]


def native_chain():
    """The repositories from a release of core-utils to brew, scoop, apt and dnf.
    1 core-utils, 2 Maven Central, 3 th-tool-native (five builds), 4 homebrew-native, 5 scoop-native,
    6 linux-native, 7-9 the user's brew, scoop, apt/dnf. Ink: what moves (jars, binaries, packages);
    a (curved): krm-demo-release-bot starts the next stage at once; b (clocks): each stage also polls every 30 min."""
    parts = []
    parts += _box(20, 120, 90, 70, "1")
    parts += _box(170, 120, 90, 70, "2")
    parts += _box(330, 70, 130, 170)
    parts.append(text(395, 97, "3", size=17))
    for i in range(5):
        parts += _box(345, 110 + i * 24, 100, 17, width=1.2)
    chans = [(530, 40), (530, 125), (530, 210)]
    for i, (x, y) in enumerate(chans):
        parts += _box(x, y, 90, 60, str(4 + i))
        parts += _box(690, y + 8, 60, 44, str(7 + i), color=A)
        parts += _link((x + 90, y + 30), (688, y + 30))
        parts += _link((460, 155), (x - 2, y + 30))
        parts += _clock(x + 90, y)
    parts += _link((110, 155), (168, 155))
    parts += _link((260, 155), (328, 155))
    parts += _link((65, 118), (395, 68), A, bend=60)
    parts += _link((430, 68), (575, 38), A, bend=25)
    parts += _clock(460, 70)
    save("th-tool-native-chain.svg", 770, 290, parts)


def native_startup():
    """th-tool eval '1 + 2' on an M-series Mac, ms (2026-12-05), top to bottom: JDK 25, GraalVM 25 as a JVM,
    JDK 25 with an AOT cache, the native binary; for scale a native hello world and /bin/echo."""
    rows = [(570, INK), (590, INK), (290, A), (41, B), (10, GRID), (7, GRID)]
    x0, y0, step, scale = 20, 20, 38, 0.8
    parts = []
    for i, (ms, color) in enumerate(rows):
        y = y0 + i * step
        parts.append(f'<rect x="{x0}" y="{y}" width="{ms * scale:.1f}" height="24" rx="3" style="fill:{color}"/>')
        parts.append(text(x0 + ms * scale + 8, y + 18, f"{ms}", "start"))
    parts.append(seg(x0, y0 - 6, x0, y0 + len(rows) * step - 6))
    save("th-tool-native-startup.svg", 560, y0 + len(rows) * step + 4, parts)


def core_utils_workflows():
    """The workflows of core-utils (left) and what they make (right).
    Workflows: 1 build, 2 dependabot-merge, 3 os-matrix (with os-test, os-matrix-macos), 4 main-pages, 5 pages,
    6 release-internal, 7 release-public. Filled dot: every push (and pull request); hollow dot: by hand.
    Right: a /os-matrix/, b /main/, c the release catalog /, d /<version>/ and /latest/ on GitHub Pages,
    e the GitHub pre-release, f Maven Central, g th-tool-native (Fig. 1)."""
    wx, tx, w, h, step, y0 = 50, 430, 120, 30, 44, 16
    wy = lambda i: y0 + (i - 1) * step
    parts = []
    for i in range(1, 8):
        parts += _box(wx, wy(i), w, h, str(i), size=15)
        parts.append(dot(wx - 18, wy(i) + h / 2, INK, 5, hollow=i in (6, 7)) if i != 2 else "")
    targets = {"a": 3, "b": 4, "c": 5, "d": 6, "e": 6.9, "f": 7.8, "g": 8.7}
    ty = {k: y0 + (v - 1) * step for k, v in targets.items()}
    for k in targets:
        parts += _box(tx, ty[k], w, h, k, color=A if k in "abcd" else INK, size=15)
    mid = lambda y: y + h / 2
    parts += _link((wx + 60, wy(1) + h), (wx + 60, wy(2) - 2))
    parts += _link((wx + w, mid(wy(3))), (tx - 2, mid(ty["a"])))
    parts += _link((wx + w, mid(wy(4))), (tx - 2, mid(ty["b"])))
    parts += _link((wx + w, mid(wy(5))), (tx - 2, mid(ty["c"])))
    parts += _link((wx + w, mid(wy(5)) + 6), (tx - 2, mid(ty["d"])))
    parts += _link((wx + 30, wy(6)), (wx + 30, wy(5) + h + 2), dash="5 4")
    parts += _link((wx + w, mid(wy(6))), (tx - 2, mid(ty["e"])))
    parts += _link((tx, mid(ty["e"]) + 6), (wx + w + 2, mid(wy(7))), dash="5 4")
    parts += _link((wx + w, mid(wy(7)) + 6), (tx - 2, mid(ty["f"])))
    parts += _link((wx + w - 20, wy(7) + h), (tx - 2, mid(ty["g"])), A, bend=-30)
    save("core-utils-workflows.svg", tx + w + 20, int(ty["g"] + h + 16), parts)


if __name__ == "__main__":
    native_chain()
    native_startup()
    core_utils_workflows()
    gauss_bells()
    gauss_tails()
    gauss_bell()
    gauss_binomial()
    crud_threads()
    torricelli_table()
    torricelli_projection()
    torricelli_pulleys()
    torricelli_obtuse()
    torricelli_centers()
    torricelli_square()
    torricelli_construction()
    torricelli_forces()
    torricelli_areas()
    torricelli_rotation()
    torricelli_napoleon()
    chebyshev_nodes()
    gibbs()
    chebyshev_decay()
    fft_spectrum()
    dct_vs_dft()
    fft_gaussians()
    fft_bell_16()
    fft_dice()
    home_glyphs()
    sampling_humps()
    sampling_lattices()
    sampling_sphere()
    sampling_random()
