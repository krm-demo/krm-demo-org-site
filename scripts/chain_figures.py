"""The figures with forces of docs/hanging-chain.*.md: python3 scripts/chain_figures.py [folder], default docs/figures.
Plain Python 3 with no packages. No words on the figures, only letters and numbers; the colours are the variables of
the skins with fallbacks: fig-b for what is stretched (a chain, a cable, stays), fig-a for the other thing (a parabola,
what is squeezed, the quantity found). The scenes chain-gorge, -suspension, -stayed come from scripts/Figures.java."""
import math, os, sys
OUT = sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "docs", "figures")
INK, GRID, BG = "var(--fig-ink,#222)", "var(--fig-grid,#ccc)", "var(--fig-bg,#fff)"
A_, B_ = "var(--fig-a,#1456b8)", "var(--fig-b,#c2410c)"
f = lambda v: f"{v:.1f}"
ch, sh = math.cosh, math.sinh

def save(name, w, h, parts):
    with open(os.path.join(OUT, name), "w", encoding="utf-8") as o:
        o.write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {w} {h}" width="{w}" height="{h}" '
                f'font-family="system-ui, sans-serif">\n' + "\n".join(parts) + "\n</svg>\n")
def st(color, width, dash=None, fill="none", op=None):
    return (f'style="fill:{fill};stroke:{color};stroke-width:{width};stroke-linecap:round;stroke-linejoin:round'
            + (f";stroke-dasharray:{dash}" if dash else "") + (f";fill-opacity:{op}" if op is not None else "") + '"')
def line(p, q, color=INK, width=1.6, dash=None):
    return f'<line x1="{f(p[0])}" y1="{f(p[1])}" x2="{f(q[0])}" y2="{f(q[1])}" {st(color, width, dash)}/>'
def path(pts, color=INK, width=2, dash=None, fill="none", op=None, close=False):
    return f'<path d="M{"L".join(f(x)+" "+f(y) for x, y in pts)}{"Z" if close else ""}" {st(color, width, dash, fill, op)}/>'
def circle(p, r, color=INK, width=1.6, fill="none"):
    return f'<circle cx="{f(p[0])}" cy="{f(p[1])}" r="{f(r)}" {st(color, width, None, fill)}/>'
def arrow(p, q, color=INK, width=3.4, head=13):
    L = math.hypot(q[0]-p[0], q[1]-p[1]); u = ((q[0]-p[0])/L, (q[1]-p[1])/L); b = (q[0]-u[0]*head, q[1]-u[1]*head); n = (-u[1], u[0]); k = head*.45
    return line(p, (b[0]+u[0]*2, b[1]+u[1]*2), color, width) + path([q, (b[0]+n[0]*k, b[1]+n[1]*k), (b[0]-n[0]*k, b[1]-n[1]*k)], color, 1, None, color, 1, True)
def text(p, s, color=INK, size=27, italic=True, anchor="middle"):
    s2 = "font-style:italic;font-family:'Latin Modern Math','STIX Two Text','Times New Roman',serif" if italic else ""
    return (f'<text x="{f(p[0])}" y="{f(p[1]+size*0.33)}" font-size="{size}" text-anchor="{anchor}" style="fill:{color};'
            f'stroke:{BG};stroke-width:5;stroke-linejoin:round;paint-order:stroke;{s2}">{s}</text>')
def span(p, q, s, color=INK, off=(0, 0), size=27):              # a dimension with ticks at its ends
    L = math.hypot(q[0]-p[0], q[1]-p[1]); n = (-(q[1]-p[1])/L*7, (q[0]-p[0])/L*7)
    return "".join([line(p, q, color, 1.6), line((p[0]+n[0], p[1]+n[1]), (p[0]-n[0], p[1]-n[1]), color, 1.6), line((q[0]+n[0], q[1]+n[1]), (q[0]-n[0], q[1]-n[1]), color, 1.6),
                    text(((p[0]+q[0])/2+off[0], (p[1]+q[1])/2+off[1]), s, color, size)])
peg = lambda p, r=6: circle(p, r, INK, 2.4, BG)
R = lambda a, b, n=60: [a+(b-a)*i/n for i in range(n+1)]

# 0. Five straight links: the slope grows by the same amount from link to link
def links(n=5):
    x0, y0, W = 320, 40, 470                                  # a larger δ, so that the bends can be seen
    dl = .5; q = [(k-(n-1)/2)*dl for k in range(n)]; cs = [1/math.hypot(1, t) for t in q]; k = W/sum(cs); p = [(x0-W/2, y0)]
    for t, w in zip(q, cs): p.append((p[-1][0]+k*w, p[-1][1]-k*w*t))
    o = []
    a_lo, a_hi = 10, 1e5; L = n*k
    for _ in range(200):
        a = math.sqrt(a_lo*a_hi)
        if 2*a*sh(min(700, W/2/a)) > L: a_lo = a
        else: a_hi = a
    o += [path([p[i], p[i+1]], B_, 9) for i in range(n)] + [circle(v, 5.5, INK, 2.2, BG) for v in p[1:-1]] + [path([(x0+x, y0+a*(ch(W/2/a)-ch(x/a))) for x in R(-W/2, W/2, 90)], INK, 2, "7 6"), peg(p[0], 7), peg(p[-1], 7)]
    for i, s in enumerate(("−2δ", "−δ", "0", "δ", "2δ")):
        m = ((p[i][0]+p[i+1][0])/2, (p[i][1]+p[i+1][1])/2); t = q[i]; u = (-t*cs[i], -cs[i]); o.append(text((m[0]+u[0]*28, m[1]+u[1]*28), s, INK, 25))
    save("chain-links.svg", 640, 250, o)

# 0a. The piece between the middles of links 0 and 2: it weighs two links
def piece():
    l, x0, y0 = 150, 215, 262; d = .5; p = [(x0-l/2, y0)]
    for k in range(3): c = 1/math.hypot(1, k*d); p.append((p[-1][0]+l*c, p[-1][1]-l*c*k*d))
    mid = lambda i: ((p[i][0]+p[i+1][0])/2, (p[i][1]+p[i+1][1])/2); a, b = mid(0), mid(2); q = 100; c = 1/math.hypot(1, d)
    o = [path([(p[0][0]-l*c*.45, y0-l*c*.45*d), p[0], a], GRID, 9), path([b, p[3]], GRID, 9), circle(p[0], 5.5, GRID, 2.2, BG)]
    o += [path([a, p[1]], B_, 9), path([p[1], p[2]], B_, 9), path([p[2], b], B_, 9)] + [circle(v, 5.5, INK, 2.2, BG) for v in p[1:3]]
    o += [line((b[0], b[1]-q), (b[0]+q, b[1]-q), INK, 1.4, "5 5"), line((b[0]+q, b[1]), (b[0]+q, b[1]-q), INK, 1.4, "5 5"), line(b, (b[0]+q, b[1]-q), INK, 1.4, "5 5")]
    o += [arrow(a, (a[0]-q, a[1]), INK), arrow(b, (b[0]+q, b[1]), INK), arrow(b, (b[0], b[1]-q), INK)]
    g = ((mid(0)[0]/4+p[1][0]/4+mid(1)[0]+p[2][0]/4+b[0]/4)/2, (y0/2+mid(1)[1]+(p[2][1]+b[1])/4)/2)
    o += [arrow(g, (g[0], g[1]+q), INK), circle(a, 5, INK, 1, INK), circle(b, 5, INK, 1, INK)]
    o += [text((a[0]-q-20, a[1]), "F"), text((b[0]+q-10, b[1]+25), "F"), text((b[0]-34, b[1]-q+14), "2wb"), text((g[0]+36, g[1]+q-10), "2wb")]
    o += [text((a[0]+34, a[1]-27), "0", B_, 25, False), text((mid(1)[0]-14, mid(1)[1]-29), "1", B_, 25, False), text((p[2][0]-4, p[2][1]-34), "2", B_, 25, False)]
    save("chain-piece.svg", 640, 330, o)

# 0b. Triangles with a common leg F: their hypotenuses are parallel to the links
def fan():
    x0, y0, q, h, l = 56, 300, 176, 88, 92; r = lambda k: (x0+q, y0-k*h); o = []
    o += [line((x0, y0), r(0), INK, 3), line(r(0), r(3), INK, 3)] + [line((x0+q-8, y0-k*h), (x0+q+8, y0-k*h), INK, 2) for k in range(4)]
    o += [line((x0, y0), r(k), B_, 3.4) for k in (1, 2, 3)] + [text((x0+q+36, y0-(k+.5)*h), "wb") for k in range(3)] + [text((x0+q/2, y0+24), "F")]
    for k in (1, 2, 3): t = .7; o.append(text((x0+q*t-3*k, y0-k*h*t-16-3*k), str(k), B_, 25, False))
    p = [(332, y0)]
    for k in range(4): c = 1/math.hypot(1, k*.5); p.append((p[-1][0]+l*c, p[-1][1]-l*c*k*.5))
    o += [path([p[k], p[k+1]], B_, 9) for k in range(4)] + [circle(v, 5.5, INK, 2.2, BG) for v in p]
    for k in range(4):
        c = 1/math.hypot(1, k*.5); m = ((p[k][0]+p[k+1][0])/2-c*k*.5*26, (p[k][1]+p[k+1][1])/2-c*26); o.append(text(m, str(k), B_, 25, False))
    save("chain-fan.svg", 640, 344, o)

# 1. The balance of a piece of chain from the lowest point
def balance():
    a, x0, y0 = 170, 170, 262; c = lambda x: (x0+x, y0-a*(ch(x/a)-1)); x1 = 168; p = c(x1); t = math.atan(sh(x1/a)); H = 84
    o = [path([c(x) for x in R(-130, 0)], B_, 3, "2 9"), path([c(x) for x in R(x1, 214)], B_, 3, "2 9"), path([c(x) for x in R(0, x1)], B_, 6)]
    o += [arrow(c(0), (x0-H, y0), INK), text((x0-H-20, y0), "F")]
    T = H/math.cos(t); o += [arrow(p, (p[0]+T*math.cos(t), p[1]-T*math.sin(t)), INK), text((p[0]+T*math.cos(t)+21, p[1]-T*math.sin(t)+4), "T")]
    W = H*math.tan(t); m = c(96); o += [arrow(m, (m[0], m[1]+W), INK), text((m[0]+32, m[1]+W-8), "ws")]
    n = c(128); o.append(text((n[0]-24, n[1]-16), "s", B_)); o += [circle(c(0), 6, INK, 1, INK), circle(p, 6, INK, 1, INK)]
    # the triangle of forces
    q = (470, 262); r = (q[0]+H, q[1]); u = (r[0], r[1]-W)
    o += [arrow(q, r, INK), arrow(r, u, INK), arrow(q, u, INK), text((q[0]+H/2, q[1]+24), "F"), text((r[0]+22, r[1]-W/2), "ws"), text((q[0]+H/2-22, q[1]-W/2-16), "T")]
    save("chain-balance.svg", 640, 372, o)

# 2. A chain over two nails: the free ends reach exactly down to y = 0
def pulleys():
    a, x0, base, X = 118, 320, 330, 190; c = lambda x: (x0+x, base-a*ch(x/a)); top = c(X)[1]; r = 11
    o = [line((40, base), (600, base), INK, 1.6, "7 6")]
    o += [path([c(x) for x in R(-X, X)], B_, 5)]
    for s in (-1, 1):
        px = x0+s*X; o += [f'<path d="M{f(px)} {f(top)}A{r} {r} 0 0 {1 if s > 0 else 0} {f(px+s*2*r)} {f(top+4)}L{f(px+s*2*r)} {f(base)}" {st(B_, 5)}/>', circle((px+s*r, top+3), r-3, INK, 2, BG)]
    o += [span((x0, base), c(0), "a", A_, (18, 0)), circle(c(0), 5, INK, 1, INK), span((x0+X-34, base), (x0+X-34, c(X-34)[1]), "y", A_, (-18, 0)), circle(c(X-34), 5, INK, 1, INK)]
    o += [text((618, base), "0", INK, 24, False)]
    save("chain-pulleys.svg", 640, 352, o)

# 3. A chain and a parabola with the same span and sag
def solve_a(d, s):
    lo, hi = 1e-3*d, 1e5*d
    for _ in range(200):
        m = math.sqrt(lo*hi)
        if m*(ch(min(700, d/2/m))-1) > s: lo = m
        else: hi = m
    return m
def parabola():
    o = []; d = 176
    for i, (k, lab) in enumerate(((1/8, "1/8"), (1/4, "1/4"), (1, "1"))):
        x0 = 112+i*208; y0 = 34; s = k*d; a = solve_a(d, s)
        o += [path([(x0+x, y0+s-a*(ch(x/a)-1)) for x in R(-d/2, d/2, 80)], B_, 4.5), path([(x0+x, y0+s-4*s*(x/d)**2) for x in R(-d/2, d/2, 80)], A_, 2.4, "7 6"),
              line((x0-d/2, y0), (x0+d/2, y0), GRID, 1.6), peg((x0-d/2, y0)), peg((x0+d/2, y0)), text((x0, 252), lab, INK, 24, False)]
    save("chain-parabola.svg", 640, 274, o)

# 4. The two bridges: where the horizontal force goes
def tower(x, top, base, w=9): return line((x, top), (x, base), INK, w)
def bridges():
    o = []; L, Rr, h, deck = 170, 470, 92, 128; mid = 320; water = 176
    # suspension
    cab = lambda x: deck-7-(h-7)*((x-mid)/(Rr-L)*2)**2
    o += [line((0, water), (640, water), GRID, 1.6)]
    for s in (-1, 1): o.append(path([(mid+s*320, 118), (mid+s*262, 118), (mid+s*250, water+8), (mid+s*320, water+8)], INK, 1.6, None, GRID, .55, True))
    o += [line((L+(Rr-L)*i/14, cab(L+(Rr-L)*i/14)), (L+(Rr-L)*i/14, deck), B_, 1.4) for i in range(1, 14)]
    o += [path([(x, cab(x)) for x in R(L, Rr)], B_, 5), line((L, deck-h), (44, deck+4), B_, 5), line((Rr, deck-h), (596, deck+4), B_, 5), line((52, deck), (588, deck), INK, 4), tower(L, deck-h-6, water+6), tower(Rr, deck-h-6, water+6)]
    for s in (-1, 1): o.append(f'<rect x="{f(mid+s*276-22)}" y="{deck-6}" width="44" height="34" rx="3" {st(INK, 2, None, INK, .85)}/>')
    o += [arrow((82, 92), (134, 58), B_, 4), arrow((558, 92), (506, 58), B_, 4)]
    # cable-stayed
    dy = 218; deck += dy; water += dy; o += [line((0, water), (640, water), GRID, 1.6)]
    for s in (-1, 1): o.append(path([(mid+s*320, deck-6), (mid+s*300, deck-6), (mid+s*290, water+8), (mid+s*320, water+8)], INK, 1.6, None, GRID, .55, True))
    for t, s in ((L, -1), (L, 1), (Rr, -1), (Rr, 1)): o += [line((t, deck-h), (t+s*150*i/7, deck), B_, 2.2) for i in range(1, 8)]
    N = lambda x: 30*(1-((min(abs(x-L), abs(x-Rr)))/150)**2)
    xs = R(L-150, Rr+150, 120); o.append(path([(L-150, deck)]+[(x, deck+N(x)) for x in xs]+[(Rr+150, deck)], A_, 1.6, None, A_, .28, True))
    o += [line((20, deck), (620, deck), INK, 4), tower(L, deck-h-6, water+6), tower(Rr, deck-h-6, water+6)]
    o += [arrow((L-86, deck+42), (L-30, deck+42), A_, 4), arrow((L+86, deck+42), (L+30, deck+42), A_, 4), arrow((Rr-86, deck+42), (Rr-30, deck+42), A_, 4), arrow((Rr+86, deck+42), (Rr+30, deck+42), A_, 4)]
    save("chain-bridges.svg", 640, 410, o)

# 5. Half a bridge, cut in the middle: the same moments about the top of the tower
def cut():
    o = []; h = 120; half = 222; top = 40
    for i, x0 in enumerate((58, 372)):                         # x0: the tower, to the right up to the cut
        deck = top+h; e = x0+half
        o.append(tower(x0, top-6, deck+46))
        if i == 0:
            c = lambda x: top+h-(h)*(1-(x-x0)/half)**2
            o += [line((x0+half*k/9, c(x0+half*k/9)), (x0+half*k/9, deck), B_, 1.4) for k in range(1, 9)]
            o += [path([(x, c(x)) for x in R(x0, e)], B_, 5), line((x0, deck), (e, deck), INK, 4), arrow((e, deck), (e+42, deck), B_, 4.5), text((e+32, deck-24), "F", B_)]
        else:
            o += [line((x0, top), (x0+half*k/8, deck), B_, 2.2) for k in range(1, 9)]
            o += [line((x0, deck), (e, deck), INK, 4), arrow((x0-42, deck), (x0-5, deck), A_, 4.5), text((x0-28, deck-24), "N", A_)]
        m = x0+half/2; o += [arrow((m, deck+4), (m, deck+62), INK, 3.4), text((m+38, deck+50), "wd/2", INK, 24)]
        o += [span((x0, deck+84), (m, deck+84), "d/4", INK, (0, 22), 24), circle((x0, top), 7, INK, 2.4, BG), line((e, top+6), (e, deck+22), INK, 1.4, "5 6")]
        o.append(span((x0-24, top), (x0-24, deck), "h", INK, (-14, 0), 25) if i == 0 else text((x0-20, top+44), "h", INK, 25))
    save("chain-cut.svg", 640, 290, o)

# 6. A chain and an arch, mirror images
def arch():
    a, X, y0 = 74, 150, 178; o = []; top = a*(ch(X/a)-1); k = 142/top
    # one scale on both axes, so k goes into a
    a, X = a*k, X*k; H = a*(ch(X/a)-1); x0 = 320; c = lambda x, s: (x0+x, y0-s*(H-a*(ch(x/a)-1)))
    n = lambda x: (sh(x/a)/ch(x/a), 1/ch(x/a))                 # the outward normal of the arch
    S = a*sh(X/a); m = 17; xs = [a*math.asinh((-S+2*S*i/m)/a) for i in range(m+1)]; t = 11
    for i in range(m):
        l, r = xs[i], xs[i+1]; q = []
        for x, s in ((l, 1), (r, 1), (r, -1), (l, -1)):
            p = c(x, 1); u = n(x); q.append((p[0]+u[0]*t*s, p[1]-u[1]*t*s))
        o.append(path(q, INK, 1.6, None, A_, .22, True))
    o += [path([c(x, 1) for x in R(-X, X, 80)], A_, 1.6, "5 5"), line((x0-X-60, y0), (x0+X+60, y0), INK, 1.6, "7 6"), path([c(x, -1) for x in R(-X, X, 80)], B_, 3)]
    for i in range(m): x = a*math.asinh((-S+2*S*(i+.5)/m)/a); o.append(circle(c(x, -1), 6.5, B_, 1, B_))
    o += [peg((x0-X, y0)), peg((x0+X, y0))]
    save("chain-arch.svg", 640, 356, o)

for g in (links, piece, fan, balance, pulleys, parabola, bridges, cut, arch): g()
