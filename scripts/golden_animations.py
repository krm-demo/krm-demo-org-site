"""The animations of the article golden-frogs: the stacks of Gamma(N) (the three gap lengths of the golden points and
their counts) for N from 2 to 89.

  turn     the whole stacks, a full turn around the vertical axis, the camera nodding a little (600 frames, 20 s)
  section  a plane N = const glides 2 -> 89 -> 2, the camera sways; what it has passed is solid, what lies ahead only
           faint roofs; below, the same section flat: never more than three bars (480 frames, 16 s)

Every movement is one period of a sine, so the last frame runs into the first without a jump. SKIN=light|dark take the
colours of the site's skins and leave out words; SKIN=private (the default) is the English version with a legend.

  pip install cairocffi
  SKIN=light python3 scripts/golden_animations.py /tmp/f turn 600
  ffmpeg -framerate 30 -i /tmp/f/f%04d.png -c:v libx264 -preset veryfast -crf 24 -pix_fmt yuv420p \\
         -movflags +faststart site/projects/golden-frogs/stacks-turn-light.mp4
"""
import math, os, sys
import cairocffi as cairo

OUT = sys.argv[1]
os.makedirs(OUT, exist_ok=True)
A = (math.sqrt(5) - 1) / 2
F = [0, 1]
while len(F) < 40:
    F.append(F[-1] + F[-2])
NMAX = 89
# SKIN: private (ai-plans-instr, words in English), light / dark (krm-demo.org: the skins' colours, no words)
SKIN = os.environ.get("SKIN", "private")
WORDS = SKIN == "private"


def hx(h):
    return tuple(int(h[i:i + 2], 16) / 255 for i in (1, 3, 5))


PAL = {
    "private": dict(short="#f47230", medium="#00b894", long="#257de0", ink="#26215c", bg="#ffffff", floor="#f3f3f7",
                    muted="#737389", rule="#e6e6ed", axis="#bfbfcc"),
    "light": dict(short="#c2410c", medium="#0a8f6a", long="#1456b8", ink="#18212c", bg="#fbfcfe", floor="#eef1f6",
                  muted="#6b7686", rule="#d6dde7", axis="#b9c3d1"),
    "dark": dict(short="#ffb27a", medium="#3fcf9a", long="#8fc1ff", ink="#dfe5ee", bg="#14181f", floor="#1c222c",
                 muted="#8a95a6", rule="#303a49", axis="#465264"),
}[SKIN]
ROLE = {r: hx(PAL[r]) for r in ("short", "medium", "long")}
INK, BG, FLOOR, MUTED, RULE, AXIS = (hx(PAL[k]) for k in ("ink", "bg", "floor", "muted", "rule", "axis"))
SUP = str.maketrans("0123456789", "⁰¹²³⁴⁵⁶⁷⁸⁹")
SUB = str.maketrans("0123456789", "₀₁₂₃₄₅₆₇₈₉")


def grnd(n):
    m = 2
    while F[m + 1] <= n:
        m += 1
    j = n - F[m]
    return m, [(e, c, r) for e, c, r in ((m, j, "short"), (m - 1, F[m - 2] + j, "medium"), (m - 2, F[m - 1] - j, "long"))]


# world: x = rung e (gap alpha^e), y = N, z = share of the gaps
EMAX = 10
XS, YS, ZS = 1.0, 11.0 / (NMAX - 2), 6.5
BW, BD = 0.36, 0.42                       # half width (x) and half depth (y, in rows) of a bar
CX, CY = EMAX / 2 * XS, (NMAX - 2) / 2 * YS
bars = []                                  # (n, e, x, y, h, role)
for n in range(2, NMAX + 1):
    for e, c, r in grnd(n)[1]:
        if c > 0:
            bars.append((n, e, e * XS - CX, (n - 2) * YS - CY, 100 * c / n / 100 * ZS, r))

W, H = 720, 1000
TOPH = 640
EL = math.radians(24)
SC = 35
CAM = [math.radians(24), 35, 720, 640 * 0.57]


def proj(x, y, z, th):
    EL, SC, W, CYS = CAM
    xr = x * math.cos(th) - y * math.sin(th)
    yr = x * math.sin(th) + y * math.cos(th)
    return W / 2 + SC * xr, CYS - SC * (z * math.cos(EL) + yr * math.sin(EL)), yr * math.cos(EL) - z * math.sin(EL)


def mix(c, f):            # towards the background
    return tuple(b + (v - b) * f for v, b in zip(c, BG))


def dark(c, f):
    return tuple(v * f for v in c)


def poly(ctx, pts):
    ctx.move_to(*pts[0][:2])
    for p in pts[1:]:
        ctx.line_to(*p[:2])
    ctx.close_path()


def box(ctx, x, y, h, col, th, alpha=1.0, outline=None, sides_too=True):
    x0, x1, y0, y1 = x - BW, x + BW, y - BD * YS, y + BD * YS
    sides = [((1, 0), [(x1, y0), (x1, y1)]), ((-1, 0), [(x0, y1), (x0, y0)]),
             ((0, 1), [(x1, y1), (x0, y1)]), ((0, -1), [(x0, y0), (x1, y0)])]
    for (nx, ny), ((ax, ay), (bx, by)) in (sides if sides_too else []):
        if nx * math.sin(th) + ny * math.cos(th) < 0:          # faces the camera
            f = 0.80 if nx else 0.66
            poly(ctx, [proj(ax, ay, 0, th), proj(bx, by, 0, th), proj(bx, by, h, th), proj(ax, ay, h, th)])
            ctx.set_source_rgba(*dark(col, f), alpha)
            ctx.fill_preserve()
            if outline:
                ctx.set_source_rgba(*outline)
                ctx.set_line_width(0.6)
                ctx.stroke()
            ctx.new_path()
    poly(ctx, [proj(x0, y0, h, th), proj(x1, y0, h, th), proj(x1, y1, h, th), proj(x0, y1, h, th)])
    ctx.set_source_rgba(*col, alpha)
    ctx.fill_preserve()
    if outline:
        ctx.set_source_rgba(*outline)
        ctx.set_line_width(0.6)
        ctx.stroke()
    ctx.new_path()


def text(ctx, s, x, y, size, col=None, anchor="c", bold=False):
    col = col or INK
    ctx.select_font_face("DejaVu Sans", 0, 1 if bold else 0)
    ctx.set_font_size(size)
    ext = ctx.text_extents(s)
    xb, _, w, *_ = ext
    dx = {"c": -w / 2 - xb, "l": 0, "r": -w - xb}[anchor]
    ctx.move_to(x + dx, y)
    ctx.set_source_rgb(*col)
    ctx.show_text(s)


def frame(i, total, mode):
    t = i / total
    if mode == "turn":                                         # the whole object, a full turn, a gentle nod
        th = math.radians(-30) + 2 * math.pi * t
        CAM[:] = [math.radians(23 + 9 * math.sin(2 * math.pi * t)), 47, W, H * 0.60]
        n0 = None
    else:                                                      # the section: the camera sways, the plane glides
        th = math.radians(146 + 24 * math.sin(2 * math.pi * t))   # small N far: solid = the N already passed
        CAM[:] = [math.radians(26), 36, W, TOPH * 0.57]
        s = (1 - math.cos(2 * math.pi * t)) / 2                # 2 -> 89 -> 2, slowing down at both ends
        n0 = 2 + round(s * (NMAX - 2))
    y0 = (n0 - 2) * YS - CY if n0 else 0
    surf = cairo.ImageSurface(cairo.FORMAT_RGB24, W, H)
    ctx = cairo.Context(surf)
    ctx.set_source_rgb(*BG)
    ctx.paint()

    # floor
    fx0, fx1, fy0, fy1 = -CX - 0.6, CX + 0.6, -CY - 0.4, CY + 0.4
    poly(ctx, [proj(fx0, fy0, 0, th), proj(fx1, fy0, 0, th), proj(fx1, fy1, 0, th), proj(fx0, fy1, 0, th)])
    ctx.set_source_rgb(*FLOOR)
    ctx.fill()
    for e in range(EMAX + 1):                                   # rung labels on the floor, at both ends of N
        for yy in [min((fy0 - 0.5, fy1 + 0.5), key=lambda v: proj(0, v, 0, th)[2])]:
            px, py, _ = proj(e * XS - CX, yy, 0, th)
            text(ctx, "α" + str(e).translate(SUP), px, py + 5, 13, MUTED)
    for nn in (2, 13, 34, 89):
        for xx in [min((fx0 - 0.5, fx1 + 0.6), key=lambda v: proj(v, 0, 0, th)[2])]:
            px, py, _ = proj(xx, (nn - 2) * YS - CY, 0, th)
            text(ctx, str(nn), px, py + 5, 12, MUTED)

    if n0 is None:
        for b in sorted(bars, key=lambda b: -proj(b[2], b[3], 0, th)[2]):
            box(ctx, b[2], b[3], b[4], mix(ROLE[b[5]], 0.88), th, 1.0, (*BG, 0.35))
        lx = W / 2 - 170
        for r in (("short", "medium", "long") if WORDS else ()):
            ctx.set_source_rgb(*ROLE[r])
            ctx.rectangle(lx, H - 34, 14, 14)
            ctx.fill()
            text(ctx, r, lx + 20, H - 22, 15, INK, "l")
            lx += 120
        surf.write_to_png(os.path.join(OUT, "f%04d.png" % i))
        return
    side = math.cos(th)                                         # rows with (y - y0) * side > 0 are behind the plane
    order = sorted(bars, key=lambda b: -proj(b[2], b[3], 0, th)[2])
    behind = [b for b in order if (b[3] - y0) * side > 1e-9]
    front = [b for b in order if (b[3] - y0) * side < -1e-9]
    cut = [b for b in order if b[0] == n0]
    for b in behind:
        box(ctx, b[2], b[3], b[4], mix(ROLE[b[5]], 0.42), th)
    # the cutting plane
    zt = ZS * 1.02
    pl = [proj(fx0, y0, 0, th), proj(fx1, y0, 0, th), proj(fx1, y0, zt, th), proj(fx0, y0, zt, th)]
    poly(ctx, pl)
    ctx.set_source_rgba(*INK, 0.10)
    ctx.fill_preserve()
    ctx.set_source_rgba(*INK, 0.55)
    ctx.set_line_width(1.2)
    ctx.stroke()
    for b in cut:
        box(ctx, b[2], b[3], b[4], ROLE[b[5]], th, 1.0, (*INK, 0.6))
    for b in front:
        box(ctx, b[2], b[3], b[4], mix(ROLE[b[5]], 0.75), th, 0.42, None, False)
    text(ctx, "N = %d" % n0, *proj(fx1 + 0.2, y0, zt, th)[:2], 15, INK, "l", True)

    # the cross-section, flat, below
    top = TOPH + 10
    ctx.set_source_rgb(*RULE)
    ctx.rectangle(30, top, W - 60, 1)
    ctx.fill()
    m, g = grnd(n0)
    isfib = n0 in F
    title = "N = %d%s" % (n0, " = F" + str(m).translate(SUB) if isfib else "")
    text(ctx, title, 40, top + 34, 22, INK, "l", True)
    k = sum(1 for e, c, r in g if c > 0)
    if WORDS:
        text(ctx, "%d bars" % k + ("  (N is a Fibonacci number)" if isfib else ""), W - 40, top + 34, 16,
             MUTED, "r")
    bx0, bx1, base, hmax = 70, W - 50, H - 70, 220
    step = (bx1 - bx0) / EMAX
    def bar_x(e):          # alpha^EMAX on the left, as in the stacks above
        return bx0 + (EMAX - e) * step
    for e in range(EMAX + 1):
        text(ctx, "α" + str(e).translate(SUP), bar_x(e), base + 24, 15, MUTED)
    ctx.set_source_rgb(*AXIS)
    ctx.rectangle(bx0 - step / 2, base, EMAX * step + step, 1.2)
    ctx.fill()
    for e, c, r in g:
        if c == 0:
            continue
        h = hmax * c / n0
        x = bar_x(e)
        ctx.set_source_rgb(*ROLE[r])
        ctx.rectangle(x - step * 0.36, base - h, step * 0.72, h)
        ctx.fill()
        text(ctx, "%d" % c, x, base - h - 8, 16, INK, "c", True)
    lx = 40
    for r in (("short", "medium", "long") if WORDS else ()):
        ctx.set_source_rgb(*ROLE[r])
        ctx.rectangle(lx, H - 30, 14, 14)
        ctx.fill()
        text(ctx, r, lx + 20, H - 18, 15, INK, "l")
        lx += 120
    if WORDS:
        text(ctx, "height: the share of the N gaps", W - 40, H - 18, 13, MUTED, "r")
    surf.write_to_png(os.path.join(OUT, "f%04d.png" % i))


MODE, TOTAL = sys.argv[2], int(sys.argv[3])
if MODE == "turn":
    W, H = 900, 760
only = sys.argv[4:] and [int(a) for a in sys.argv[4:]]
for i in (only or range(TOTAL)):
    frame(i, TOTAL, MODE)
