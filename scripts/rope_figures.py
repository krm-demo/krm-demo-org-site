"""The figures of docs/ropes.<lang>.md (geometry with a rope and pegs), written as SVG into docs/figures/ropes-*.svg.

    usage:  python3 scripts/rope_figures.py                  (from the repository root; plain Python 3, no packages)
            python3 scripts/rope_figures.py <folder> 5 12.8  (frames of the animation at these seconds, to look at)

The same conventions as scripts/golden_figures.py: no words in a figure, only letters and numbers, so one file serves
every language; colours are CSS variables with fallbacks, so on the site the skin supplies them.

ropes-golden.svg is animated inside the SVG itself (SMIL <animate>, an endless loop of 18 s): no script, no video.
Readers who ask for less motion (prefers-reduced-motion) see its last frame, standing still.
"""
import math, os, sys
OUT = sys.argv[1] if len(sys.argv) > 1 else os.path.join("docs", "figures")
INK, GRID, BG = "var(--fig-ink,#222)", "var(--fig-grid,#ccc)", "var(--bg,#fff)"
A_, B_ = "var(--fig-a,#1456b8)", "var(--fig-b,#c2410c)"
f = lambda v: f"{v:.1f}"

def save(name, w, h, parts):
    with open(os.path.join(OUT, name), "w", encoding="utf-8") as o:
        o.write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {w} {h}" width="{w}" height="{h}" '
                f'font-family="system-ui, sans-serif">\n' + "\n".join(parts) + "\n</svg>\n")

def line(p, q, color=INK, width=1.6, dash=None):
    d = f";stroke-dasharray:{dash}" if dash else ""
    return (f'<line x1="{f(p[0])}" y1="{f(p[1])}" x2="{f(q[0])}" y2="{f(q[1])}" '
            f'style="stroke:{color};stroke-width:{width};stroke-linecap:round{d}"/>')
def rope(p, q, color=B_, width=4): return line(p, q, color, width)
def poly(pts, color=INK, width=2.2, fill="none", op=1, dash=None):
    d = f";stroke-dasharray:{dash}" if dash else ""
    return (f'<polygon points="{" ".join(f(x)+","+f(y) for x, y in pts)}" style="fill:{fill};fill-opacity:{op};'
            f'stroke:{color};stroke-width:{width};stroke-linejoin:round{d}"/>')
def circle(p, r, color=INK, width=1.6, fill="none", op=1, dash=None):
    d = f";stroke-dasharray:{dash}" if dash else ""
    return (f'<circle cx="{f(p[0])}" cy="{f(p[1])}" r="{f(r)}" style="fill:{fill};fill-opacity:{op};stroke:{color};'
            f'stroke-width:{width}{d}"/>')
def peg(p, r=6): return circle(p, r, INK, 2.4, BG)          # a peg
def hit(p, r=8): return circle(p, r, A_, 1.5, A_)           # the point found
def arc(c, r, t0, t1, color=INK, width=1.6, dash=None):     # degrees, counterclockwise on the screen
    p = lambda t: (c[0] + r*math.cos(math.radians(t)), c[1] - r*math.sin(math.radians(t)))
    a, b = p(t0), p(t1); big = 1 if abs(t1-t0) > 180 else 0; sw = 0 if t1 > t0 else 1
    d = f";stroke-dasharray:{dash}" if dash else ""
    return (f'<path d="M{f(a[0])} {f(a[1])}A{f(r)} {f(r)} 0 {big} {sw} {f(b[0])} {f(b[1])}" '
            f'style="fill:none;stroke:{color};stroke-width:{width};stroke-linecap:round{d}"/>')
def text(p, s, color=INK, size=27, italic=True, weight=400):
    st = "font-style:italic;font-family:'Latin Modern Math','STIX Two Text','Times New Roman',serif" if italic else ""
    return (f'<text x="{f(p[0])}" y="{f(p[1]+size*0.33)}" font-size="{size}" text-anchor="middle" style="fill:{color};'
            f'font-weight:{weight};stroke:{BG};stroke-width:5;stroke-linejoin:round;paint-order:stroke;{st}">{s}</text>')
def sub(p, q): return (p[0]-q[0], p[1]-q[1])
def add(p, q, k=1): return (p[0]+k*q[0], p[1]+k*q[1])
def lerp(p, q, t): return (p[0]+t*(q[0]-p[0]), p[1]+t*(q[1]-p[1]))
def dist(p, q): return math.hypot(p[0]-q[0], p[1]-q[1])
def unit(p, q): d = dist(p, q); return ((q[0]-p[0])/d, (q[1]-p[1])/d)
def ticks(p, q, n=1, color=INK, size=9, t=0.5):             # ticks of equal lengths
    u = unit(p, q); v = (-u[1], u[0]); m = lerp(p, q, t); out = []
    for i in range(n):
        c = add(m, u, (i-(n-1)/2)*6); out.append(line(add(c, v, size), add(c, v, -size), color, 2.2))
    return "".join(out)
def right(p, a, b, s=15):                                   # a right angle at p
    u, v = unit(p, a), unit(p, b); q = add(p, u, s); r = add(p, v, s)
    return f'<path d="M{f(q[0])} {f(q[1])}L{f(q[0]+v[0]*s)} {f(q[1]+v[1]*s)}L{f(r[0])} {f(r[1])}" style="fill:none;stroke:{INK};stroke-width:1.6"/>'
def ang(p, q): return math.degrees(math.atan2(-(q[1]-p[1]), q[0]-p[0]))
def foot(v, p, q): u = unit(p, q); d = sub(v, p); return add(p, u, d[0]*u[0]+d[1]*u[1])
def cross(p, q, r, s):
    d, e = sub(q, p), sub(s, r); w = sub(r, p); k = (w[0]*e[1]-w[1]*e[0])/(d[0]*e[1]-d[1]*e[0]); return add(p, d, k)

# --- 1. four moves
def moves():
    o = []; W = 320; H = 235
    def num(i, x, y): return circle((x, y), 15, INK, 1.4, "none") + text((x, y), str(i), size=19, italic=False)
    # 1 the midpoint: the rope from A to B folded in half
    a, b = (45, 120), (275, 120); m = lerp(a, b, .5)
    o += [num(1, 24, 26), rope(a, b), ticks(a, b, 1, t=.25), ticks(a, b, 1, t=.75),
          f'<path d="M{b[0]} {b[1]-14}C{b[0]-10} 45 {a[0]+80} 40 {a[0]+4} {a[1]-16}" style="fill:none;stroke:{INK};stroke-width:1.5;stroke-dasharray:5 5"/>',
          f'<path d="M{a[0]+4} {a[1]-16}l4 -13M{a[0]+4} {a[1]-16}l12 -6" style="stroke:{INK};stroke-width:1.8;stroke-linecap:round"/>',
          peg(a), peg(b), hit(m), text((a[0], 155), "A"), text((b[0], 155), "B")]
    # 2 pull by the middle
    dx = W; a, b = (dx+60, 120), (dx+260, 120); m = lerp(a, b, .5); p, q = (m[0], 45), (m[0], 195)
    o += [num(2, dx+24, 26), line(a, b), rope(a, p), rope(p, b), rope(a, q), rope(q, b), ticks(a, p), ticks(p, b), ticks(a, q), ticks(q, b),
          line((m[0], 14), (m[0], 226), A_, 2.6, "8 6"), right(m, b, p), peg(a), peg(b), peg(p), peg(q), text((a[0]-22, 120), "A"), text((b[0]+22, 120), "B")]
    # 3 drop a perpendicular
    dy = H+10; p = (160, dy+45); y = dy+175; a, b = (62, y), (258, y); m = (160, y)
    o += [num(3, 24, dy+26), line((20, y), (300, y), INK, 2.2), rope(p, a), rope(p, b), ticks(p, a), ticks(p, b),
          line(p, m, A_, 2.6, "8 6"), right(m, b, p), ticks(a, m, 2), ticks(m, b, 2), peg(p), peg(a), peg(b), hit(m), text((p[0]+24, p[1]-8), "P")]
    # 4 the bisector
    v = (dx+40, dy+185); t = 185; k = lambda d, r: (v[0]+r*math.cos(math.radians(d)), v[1]-r*math.sin(math.radians(d)))
    a, b = k(2, t), k(60, t); m = lerp(a, b, .5)
    o += [num(4, dx+24, dy+26), line(v, k(2, 262), INK, 2.2), line(v, k(60, 208), INK, 2.2), rope(v, a), rope(v, b), ticks(v, a), ticks(v, b),
          line(a, b, INK, 1.6), ticks(a, m, 2), ticks(m, b, 2), line(v, k(31, 262), A_, 2.6, "8 6"),
          peg(v), peg(a), peg(b), hit(m), text((v[0]-4, v[1]+28), "A")]
    save("ropes-moves.svg", 640, 2*H+10, o)

# --- 2. the triangle in the meadow: sides 7, 6.53 and 4.65 m
S = 74
def tri(x0=61, base=360): return (x0, base), (x0+7*S, base), (x0+2*S, base-4.2*S)
def names(a, b, c): return [text((a[0]-24, a[1]+10), "A"), text((b[0]+24, b[1]+10), "B"), text((c[0], c[1]-26), "C")]

def fig_g():
    a, b, c = tri(); g = ((a[0]+b[0]+c[0])/3, (a[1]+b[1]+c[1])/3); m, n = lerp(b, c, .5), lerp(a, c, .5)
    o = [poly([a, b, g], "none", 0, A_, .10), poly([b, c, g], "none", 0, A_, .20), poly([c, a, g], "none", 0, A_, .04),
         line(g, c, INK, 1.4, "5 5"),
         poly([a, b, c]), rope(a, m), rope(b, n)]
    o += [ticks(b, m, 1), ticks(m, c, 1), ticks(a, n, 2), ticks(n, c, 2)]
    o.append(circle(lerp(a, m, 1/3), 5, INK, 1, INK))
    o += [peg(p) for p in (a, b, c, m, n)] + [hit(g)] + names(a, b, c) + [text((g[0]+4, g[1]+31), "G", A_), text((m[0]+24, m[1]-14), "M"), text((n[0]-26, n[1]-8), "N")]
    save("ropes-g.svg", 640, 400, o)

def incentre(a, b, c):
    x, y, z = dist(b, c), dist(a, c), dist(a, b); p = x+y+z
    return ((x*a[0]+y*b[0]+z*c[0])/p, (x*a[1]+y*b[1]+z*c[1])/p)

def fig_i():
    a, b, c = tri(); i = incentre(a, b, c); k = foot(i, a, b); r = dist(i, k); o = [circle(i, r, A_, 2.6, A_, .10)]
    o.append(poly([a, b, c]))
    for v, w, n in ((a, b, 1), (b, a, 2)):                  # the length vc measured from v along the side vw
        s = add(v, unit(v, w), dist(v, c)); m = lerp(s, c, .5)
        o += [line(s, c, INK, 1.5, "6 5"), rope(v, add(v, unit(v, m), max(dist(v, m), dist(v, i))+16)), ticks(v, c, n, t=.4),
              ticks(v, s, n, t=.4 if n == 1 else .3), peg(s, 6), circle(m, 5, INK, 1, INK)]
    o += [rope(i, k, A_, 3), right(k, b, i, 13)] + [peg(p) for p in (a, b, c)] + [hit(i)] + names(a, b, c) + [text((i[0]+2, i[1]-28), "I", A_), text((k[0]+16, (k[1]+i[1])/2+8), "r", A_, 25)]
    save("ropes-i.svg", 640, 400, o)

def circumcentre(a, b, c):
    m, n = lerp(a, b, .5), lerp(a, c, .5); u, w = sub(b, a), sub(c, a)
    return cross(m, (m[0]-u[1], m[1]+u[0]), n, (n[0]-w[1], n[1]+w[0]))

def fig_o():
    a, b, c = tri(base=400); q = circumcentre(a, b, c); r = dist(q, a); o = [circle(q, r, A_, 2.4, "none", 1, "9 7"), poly([a, b, c])]
    for p, s, n in ((a, c, 1), (b, c, 2)):
        m = lerp(p, s, .5); u = unit(p, s); v = (-u[1], u[0]); h = 62; e, d = add(m, v, h), add(m, v, -h)
        sgn = 1 if (sub(q, m)[0]*v[0]+sub(q, m)[1]*v[1]) > 0 else -1
        o += [line(add(m, v, -sgn*(h+14)), add(q, v, sgn*34), INK, 1.5, "6 5"), rope(p, e, B_, 3), rope(e, s, B_, 3), rope(p, d, B_, 3), rope(d, s, B_, 3), ticks(p, m, n), ticks(m, s, n), right(m, s, q, 12), peg(e, 5), peg(d, 5)]
    for p in (a, b, c): o.append(rope(q, p, A_, 2.6))
    o += [peg(p) for p in (a, b, c)] + [hit(q)] + [text((a[0]-26, a[1]+18), "A"), text((b[0]+26, b[1]+18), "B"), text((c[0]-8, c[1]-28), "C"), text((q[0]+2, q[1]+32), "O", A_), text((lerp(q, b, .55)[0], lerp(q, b, .55)[1]-20), "R", A_, 25)]
    save("ropes-o.svg", 640, 640, o)

def fig_h():
    a, b, c = tri(); d, e, g = foot(a, b, c), foot(b, a, c), foot(c, a, b); h = cross(a, d, b, e)
    o = [poly([d, e, g], A_, 3, A_, .12), poly([a, b, c]), rope(a, d), rope(b, e), line(c, g, INK, 1.5, "6 5"), right(d, c, a, 13), right(e, a, b, 13), right(g, b, c, 13)]
    o += [peg(p) for p in (a, b, c)] + [circle(p, 6, A_, 2.4, BG) for p in (d, e, g)] + [hit(h)] + names(a, b, c)
    o += [text((h[0]+29, h[1]-1), "H", A_), text((d[0]+20, d[1]-20), "D"), text((e[0]-24, e[1]-8), "E"), text((g[0], g[1]+28), "F")]
    save("ropes-h.svg", 640, 400, o)

def fig_euler():
    a, b, c = tri(); d, e = foot(a, b, c), foot(b, a, c); h = cross(a, d, b, e); q = circumcentre(a, b, c); g = lerp(q, h, 1/3); i = incentre(a, b, c)
    u = unit(q, h); o = [poly([a, b, c]), line(add(q, u, -70), add(h, u, 70), INK, 1.6, "6 5"), rope(q, h)]
    m = lerp(q, h, 2/3)
    o += [ticks(q, g), ticks(g, m), ticks(m, h), circle(m, 4, INK, 1, INK), circle(i, 7, INK, 2.2, BG)] + [peg(p) for p in (a, b, c)] + [hit(p) for p in (q, g, h)] + names(a, b, c)
    o += [text((q[0]+8, q[1]+30), "O", A_), text((g[0]+18, g[1]-24), "G", A_), text((h[0]-8, h[1]-30), "H", A_), text((i[0]-24, i[1]+16), "I")]
    save("ropes-euler.svg", 640, 400, o)

# --- 3. the golden angle
PHI = (1+5**.5)/2
def fig_golden(frames=None):
    """The rope is taken off the circle, divided in the golden ratio and put back; frames: one moment, in seconds."""
    H = 425; a, b, c = (50, 372), (590, 372), (590, 102); L = 540; z = (128, 145); r = L/2/math.pi; T = 18.0; ga = 360/PHI**2
    d = add(c, unit(c, a), L/2); e = (a[0]+L/PHI, a[1]); beta = ang(a, c); jo = (z[0], z[1]-r)
    ej = (z[0]+r*math.cos(math.radians(90-ga)), z[1]-r*math.sin(math.radians(90-ga)))
    def curve(u, s0, s1, n=8):
        """The rope bent evenly, with curvature u/r (its length stays): the part from s0 to s1 (shares of it), as cubics.
        Its middle moves from the lowest point of the circle to the middle of AB."""
        k = u/r; m = (z[0]*u+(a[0]+L/2)*(1-u), (z[1]+r)*u+a[1]*(1-u)); q = lambda x: (m[0]+(math.sin(k*x)/k if k > 1e-6 else x), m[1]-((1-math.cos(k*x))/k if k > 1e-6 else 0))
        t = lambda x: (math.cos(k*x), -math.sin(k*x)); x0, x1 = (s0-.5)*L, (s1-.5)*L; h = (x1-x0)/n
        g = 4/3*math.tan(k*h/4)/k if k > 1e-6 else h/3; p = q(x0); out = [f"M{f(p[0])} {f(p[1])}C"]
        for i in range(n):
            y, w = x0+i*h, x0+(i+1)*h; p1, p2, p3 = add(q(y), t(y), g), add(q(w), t(w), -g), q(w)
            out.append(" ".join(f(v) for v in (*p1, *p2, *p3)))
        return out[0]+" ".join(out[1:])
    sm = lambda t, t0, t1: (lambda x: x*x*(3-2*x))(min(1, max(0, (t-t0)/(t1-t0))))      # from 0 to 1, smoothly
    u = lambda t: 1-sm(t, 1, 3.6)+sm(t, 11.2, 13.8)
    vis = lambda t0, t1=99, w=.4: (lambda t: f"{sm(t, t0, t0+w)*(1-sm(t, t1, t1+w)):.2f}")
    end = lambda p, l, a0, a1, t0, t1: ((lambda t: f(p[0]+l*math.cos(math.radians(a0+(a1-a0)*sm(t, t0, t1))))), (lambda t: f(p[1]-l*math.sin(math.radians(a0+(a1-a0)*sm(t, t0, t1))))))
    N = int(T*20)
    def el(tag, style, st, an, body=""):
        """An element: st are its constant attributes, an is {attribute: function of time}."""
        at = lambda dic: " ".join(f'{k}="{v}"' for k, v in dic.items())
        if frames is not None: return f'<{tag} {at(st)} {at({k: g(frames) for k, g in an.items()})} style="{style}">{body}</{tag}>'
        o = []
        for k, g in an.items():
            v = [g(i*T/N) for i in range(N+1)]; keep = [i for i in range(N+1) if i in (0, N) or not (v[i-1] == v[i] == v[i+1])]
            if k in ("d",): keep = [i for n_, i in enumerate(keep) if i in (0, N) or v[i-1] == v[i] or v[i] == v[i+1] or i % 2 == 0]
            if len(set(v)) == 1: st = {**st, k: v[0]}; continue
            o.append(f'<animate attributeName="{k}" dur="{T:g}s" repeatCount="indefinite" values="{";".join(v[i] for i in keep)}" keyTimes="{";".join(f"{i/N:.4f}".rstrip("0").rstrip(".") or "0" for i in keep)}"/>')
        return f'<{tag} {at(st)} style="{style}">{body}{"".join(o)}</{tag}>'
    grp = lambda parts, v: el("g", "", {}, {"opacity": v}, "".join(parts))
    st = lambda col, w: f"fill:none;stroke:{col};stroke-width:{w};stroke-linecap:round"
    def seg(p, l, a0, a1, t0, t1, v, col, w):
        x, y = end(p, l, a0, a1, t0, t1); return el("line", st(col, w), {"x1": f(p[0]), "y1": f(p[1])}, {"x2": x, "y2": y, "opacity": v})
    stump = circle(z, r-4, GRID, 1, GRID, .35)
    arcC = arc(c, L/2, 270, ang(c, a) % 360, INK, 1.4, "5 5"); arcA = arc(a, L/PHI, 0, beta, INK, 1.4, "5 5")
    ang_part = [line(z, jo, INK, 2), line(z, ej, INK, 2), arc(z, 18, 90-ga, 90, INK, 1.8), peg(z, 5), peg(jo), peg(ej), text((z[0]+49, z[1]-9), "137½°", INK, 21, False),
                text((jo[0], jo[1]-24), "A=B"), text((ej[0]+22, ej[1]+12), "E")]
    let = lambda k: {"A": text((a[0]-4, a[1]+32), "A"), "B": text((b[0]+4, b[1]+32), "B"), "C": text((c[0]+4, c[1]-28), "C"), "D": text((d[0]-8, d[1]-24), "D"), "E": text((e[0], e[1]+32), "E")}[k]
    tri_part = [line(b, c, INK, 2.2), line(a, c, INK, 2.2), right(b, a, c, 16), arcC, arcA, ticks(b, c), ticks(c, d)]
    still = [stump, *tri_part, rope(a, e, A_, 6), rope(e, b, B_, 6), arc(z, r, 90, 90+360/PHI, A_, 6), arc(z, r, 90-ga, 90, B_, 6), *ang_part, *[peg(p) for p in (a, b, c, e)], circle(d, 5, INK, 1, INK), *map(let, "ABCDE")]
    def num(i, t0, t1): return grp([circle((330, 40), 17, INK, 1.5, "none"), text((330, 40), str(i), size=21, italic=False)], vis(t0, t1, .25))
    move = [stump, *[num(i+1, t0, t1) for i, (t0, t1) in enumerate(((.2, 3.9), (4.2, 5.9), (6.2, 8.6), (8.9, 10.9), (11.2, 17.6)))],
            grp([right(b, a, c, 16), ticks(b, c), let("C")], vis(5.5)),
            grp([rope(a, e, A_, 3), rope(e, b, B_, 3)], lambda t: f"{.45*sm(t, 11.2, 11.8):.2f}"),
            el("path", st(B_, 6), {}, {"d": lambda t: curve(u(t), 0, 1)}),
            el("path", st(A_, 6), {}, {"d": lambda t: curve(u(t), 0, 1/PHI, 5), "opacity": vis(10.2)}),
            seg(b, L/2, 180, 90, 4.2, 5.5, vis(4.1, 99, .1), INK, 3),
            el("line", st(INK, 2.2), {"x1": f(a[0]), "y1": f(a[1])}, {"x2": lambda t: f(lerp(a, c, sm(t, 6.2, 7))[0]), "y2": lambda t: f(lerp(a, c, sm(t, 6.2, 7))[1]), "opacity": vis(6.1, 99, .1)}),
            seg(c, L/2, 270, ang(c, a) % 360, 7.2, 8.5, vis(7.1, 99, .1), INK, 3), grp([arcC, circle(d, 5, INK, 1, INK), ticks(c, d), let("D")], vis(8.4)),
            seg(a, L/PHI, beta, 0, 8.9, 10.2, vis(8.8, 11, .1), A_, 4), grp([arcA, let("E")], vis(10.1)),
            grp([let("A"), let("B")], vis(3.5)), grp([peg(a), peg(b)], vis(3.5)), grp([peg(c)], vis(5.4)), grp([peg(e)], vis(10.1)), grp(ang_part, vis(13.8))]
    if frames is not None: return save(f"golden-{frames:05.2f}.svg", 640, H, move)
    css = "<style>.rg-still{display:none}@media (prefers-reduced-motion:reduce){.rg-still{display:inline}.rg-move{display:none}}</style>"
    save("ropes-golden.svg", 640, H, [css, '<g class="rg-move">', *move, '</g>', '<g class="rg-still">', *still, '</g>'])

def fig_bed():
    z = (320, 320); m = 165; o = [circle(z, m, GRID, 3)]
    p = lambda t, r: (z[0]+r*math.cos(math.radians(t)), z[1]-r*math.sin(math.radians(t)))
    st = 360/21; t0 = 0
    o += [line(p(t0, 0), p(t0, m), B_, 3), line(p(t0+8*st, 0), p(t0+8*st, m), B_, 3), arc(z, m, t0, t0+8*st, B_, 5)]
    for i in range(21): o.append(line(p(t0+i*st, m-10), p(t0+i*st, m+10), INK, 2.2))
    for k in range(35):
        q = p(t0+(k-1)*8*st, .3*165*math.sqrt(k)); o += [circle(q, 17, A_, 2, BG), text((q[0], q[1]), str(k), INK, 20, False)]
    save("ropes-bed.svg", 640, 640, o)

# --- 4. the lake
def fig_width():
    a, b, c = (95, 95), (545, 95), (330, 335); m, n = lerp(c, a, .5), lerp(c, b, .5)
    o = [f'<path d="M112 92C125 30 240 18 330 30C430 14 525 35 528 90C522 118 480 138 440 148C400 158 380 144 330 150C290 156 240 158 200 144C160 130 118 118 112 92Z" style="fill:{A_};fill-opacity:.16;stroke:{A_};stroke-width:2"/>',
         line(a, b, INK, 2, "7 6"), line(a, c, INK, 2), line(b, c, INK, 2), ticks(c, m), ticks(m, a), ticks(c, n, 2), ticks(n, b, 2), rope(m, n)]
    o += [peg(p) for p in (a, b, c, m, n)] + [text((a[0]-26, a[1]), "A"), text((b[0]+26, b[1]), "B"), text((c[0], c[1]+30), "C"), text((m[0]-26, m[1]+8), "M"), text((n[0]+26, n[1]+8), "N")]
    save("ropes-lake-width.svg", 640, 390, o)

def fig_radius():
    z = (320, 560); r = 470; h = 190; y = z[1]-math.sqrt(r*r-h*h); a, b = (320-h, y), (320+h, y); m = (320, y); t = (320, z[1]-r)
    p = lambda d: (z[0]+r*math.cos(math.radians(d)), z[1]-r*math.sin(math.radians(d)))
    s, e = p(49), p(131)
    o = [f'<path d="M{f(s[0])} {f(s[1])}A{r} {r} 0 0 0 {f(e[0])} {f(e[1])}L{f(e[0])} 262L{f(s[0])} 262Z" style="fill:{A_};fill-opacity:.16"/>', arc(z, r, 49, 131, A_, 2.4),
         rope(a, b), rope(t, m, INK, 3.4), right(m, b, t, 13), ticks(a, m), ticks(m, b), peg(a), peg(b), peg(t), circle(m, 5, INK, 1, INK),
         text((a[0]-14, a[1]-26), "A"), text((b[0]+14, b[1]-26), "B"), text((298, (t[1]+m[1])/2+3), "s", INK, 26), text((320, m[1]+72), "c", B_, 26),
         line((a[0], y+46), (b[0], y+46), INK, 1.4), line((a[0], y+38), (a[0], y+54), INK, 1.4), line((b[0], y+38), (b[0], y+54), INK, 1.4)]
    save("ropes-lake-radius.svg", 640, 262, o)

def fig_catenary():
    """A hanging rope y = a cosh(x/a): slope 45 degrees at the length a; at the distance a, the rise h and the length s."""
    a = 158; z = (320, 300); q = lambda x: (z[0]+x, z[1]-a*(math.cosh(x/a)-1)); W = 232
    def curve(x0, x1, col, w, n=12):
        h = (x1-x0)/n; o = f"M{f(q(x0)[0])} {f(q(x0)[1])}"
        for i in range(n):
            x, y = x0+i*h, x0+(i+1)*h; p, r = q(x), q(y)
            o += f"C{f(p[0]+h/3)} {f(p[1]-math.sinh(x/a)*h/3)} {f(r[0]-h/3)} {f(r[1]+math.sinh(y/a)*h/3)} {f(r[0])} {f(r[1])}"
        return f'<path d="{o}" style="fill:none;stroke:{col};stroke-width:{w};stroke-linecap:round"/>'
    k = q(a*math.asinh(1)); p = q(a); b = (p[0], z[1]); m = q(-a*math.asinh(1)); t = 62
    o = [line((z[0]-W, 40), (z[0]-W, 345), GRID, 14), line((z[0]+W, 40), (z[0]+W, 345), GRID, 14),
         curve(-W, W, B_, 4), curve(-a*math.asinh(1), 0, A_, 5), curve(0, a, INK, 5),
         line(add(m, (-t, -t)), add(m, (t*.7, t*.7)), INK, 1.5, "6 5"), line(m, (m[0]-66, m[1]), INK, 1.5, "6 5"), arc(m, 34, 135, 180, INK, 1.6),
         line(z, b, INK, 1.6, "6 5"), line(b, p, INK, 2.2), right(b, z, p, 13),
         peg(q(-W)), peg(q(W)), circle(m, 5, INK, 1, INK), hit(z, 6), circle(p, 5, INK, 1, INK),
         text((m[0]-52, m[1]-21), "45°", INK, 20, False), text((z[0]-66, z[1]+4), "a", A_, 26), text((z[0]+a/2, z[1]+22), "a", INK, 26),
         text((b[0]+20, (b[1]+p[1])/2), "h", INK, 26), text((z[0]+84, z[1]-58), "s", INK, 26)]
    save("ropes-catenary.svg", 640, 350, o)

# --- 5. a rubber band
def between(p, q, r, rad, n=1, color=INK):                  # n nested arcs of the angle qpr
    s, t = ang(p, q), ang(p, r); d = (t-s+180) % 360-180
    return "".join(arc(p, rad+5*i, s, s+d, color, 1.6) for i in range(n))

def torricelli(a, b, c):                                    # all angles are less than 120 degrees
    def apex(p, q, r):
        m, d = lerp(p, q, .5), sub(q, p); return max((add(m, (-d[1], d[0]), k*3**.5/2) for k in (1, -1)), key=lambda x: dist(x, r))
    return cross(c, apex(a, b, c), a, apex(b, c, a))

def fig_band_t():
    """One band: from the ring round a peg and back, three times."""
    a, b, c = tri(); t = torricelli(a, b, c); o = [poly([a, b, c], INK, 1.8)]
    for v in (a, b, c):
        u = unit(t, v); n = (-u[1], u[0]); p, q, r, e = add(add(t, u, 9), n, 4), add(v, n, 9), add(v, n, -9), add(add(t, u, 9), n, -4)
        o.append(f'<path d="M{f(p[0])} {f(p[1])}L{f(q[0])} {f(q[1])}A9 9 0 0 0 {f(r[0])} {f(r[1])}L{f(e[0])} {f(e[1])}" style="fill:none;stroke:{B_};stroke-width:3;stroke-linejoin:round"/>')
    o += [between(t, a, b, 32), between(t, b, c, 32), between(t, c, a, 32), circle(t, 10, A_, 3.4, BG)] + [peg(p, 5) for p in (a, b, c)]
    o += names((a[0]-6, a[1]+4), (b[0]+6, b[1]+4), (c[0], c[1]-4)) + [text((t[0]+8, t[1]+54), "120°", INK, 20, False), text((t[0]+46, t[1]-32), "T", A_)]
    save("ropes-band-t.svg", 640, 400, o)

def fig_band_marks():
    """The mark stays at the same share of the band, however long the band is: on a line and round a circle."""
    o = []; ga = 360/PHI**2
    for y, x1 in ((40, 235), (108, 590)):
        a, b = (50, y), (x1, y); e = lerp(a, b, 1/PHI); o += [rope(a, e, A_, 6), rope(e, b, B_, 6), peg(a), peg(b), peg(e)]
    o += [text((50, 142), "A"), text((590, 142), "B"), text((e[0], 142), "E")]
    for z, r in (((150, 300), 62), ((430, 290), 104)):
        q = lambda d: (z[0]+r*math.cos(math.radians(d)), z[1]-r*math.sin(math.radians(d)))
        j, k = q(90), q(90-ga)
        o += [circle(z, r-4, GRID, 1, GRID, .35), arc(z, r, 90, 90+360/PHI, A_, 6), arc(z, r, 90-ga, 90, B_, 6), line(z, j, INK, 1.8), line(z, k, INK, 1.8),
              arc(z, 16, 90-ga, 90, INK, 1.8), peg(z, 4), peg(j), peg(k)]
        if r > 80: o.append(text((z[0]+50, z[1]-10), "137½°", INK, 21, False))
    save("ropes-band-marks.svg", 640, 410, o)

def fig_band_tour():
    """A band through three rings that slide along the sides comes to rest at the feet of the altitudes."""
    a, b, c = tri(); d, e, g = foot(a, b, c), foot(b, a, c), foot(c, a, b); o = [poly([a, b, c], INK, 3), poly([d, e, g], B_, 4)]
    for p, (v, x), (w, y), n in ((d, (b, g), (c, e), 1), (e, (c, d), (a, g), 2), (g, (a, e), (b, d), 3)):
        o += [between(p, v, x, 24, n), between(p, w, y, 24, n)]
    o += [circle(p, 8, A_, 3.4, BG) for p in (d, e, g)] + [peg(p) for p in (a, b, c)] + names(a, b, c)
    o += [text((d[0]+22, d[1]-20), "D"), text((e[0]-26, e[1]-8), "E"), text((g[0], g[1]+30), "F")]
    save("ropes-band-tour.svg", 640, 400, o)

if len(sys.argv) > 2: [fig_golden(float(t)) for t in sys.argv[2:]]; raise SystemExit
for g in (fig_catenary, moves, fig_g, fig_i, fig_o, fig_h, fig_euler, fig_golden, fig_bed, fig_width, fig_radius, fig_band_t, fig_band_marks, fig_band_tour): g()
