// Draws the figures of the articles as SVG files in docs/figures/, with core-utils (https://github.com/krm-demo/core-utils):
// formulas become SVG paths laid out like LaTeX (LaTeX), bells become shaded surfaces (CuSurface).
//
//   usage:  java -cp "$TH_TOOL_HOME/lib/*" scripts/Figures.java [name ...]     (from the repository root)
//           no names: every figure; a name: one figure, e.g. gauss-bell
//
// The SVG files are committed; the site build does not run this. Colours are CSS variables with fallbacks
// (var(--fig-a, #1456b8)): on GitHub the fallbacks are used, on the site scripts/Article.java draws the SVG into the
// page and the current skin supplies the colours. Figures carry no words, only numbers and symbols, so one file
// serves every language; the caption is in the article.
import java.io.IOException;
import java.math.BigInteger;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;

import org.krmdemo.core.plot.CuChain;
import org.krmdemo.core.plot.CuSurface;
import org.krmdemo.core.plot.LaTeX;

public class Figures {

    static final Path OUT = Path.of("docs", "figures");
    static final String INK = "var(--fig-ink,#222)", GRID = "var(--fig-grid,#ccc)";
    static final String A = "var(--fig-a,#1456b8)", B = "var(--fig-b,#c2410c)";

    public static void main(String[] args) throws IOException {
        if (!Files.isDirectory(OUT)) {
            throw new IllegalStateException("run from the repository root: no " + OUT);
        }
        Map<String, Runnable> figures = new LinkedHashMap<>();
        figures.put("gauss-bells", Figures::gaussBells);
        figures.put("gauss-bells-spin", Figures::gaussBellsSpin);
        figures.put("gauss-tails", Figures::gaussTails);
        figures.put("gauss-bell", Figures::gaussBell);
        figures.put("gauss-binomial", Figures::gaussBinomial);
        figures.put("gauss-gamma-half", Figures::gaussGammaHalf);
        figures.put("crud-benchmark-threads", Figures::crudThreads);
        figures.put("crud-benchmark-city-3d", Figures::crudCity);
        figures.put("crud-benchmark-trips", Figures::crudTrips);
        figures.put("crud-benchmark-update-3d", Figures::crudUpdate3d);
        figures.put("crud-benchmark-newest-3d", Figures::crudNewest3d);
        figures.put("crud-benchmark-skip-locked", Figures::crudSkipLocked);
        figures.put("crud-benchmark-slot-3d", Figures::crudSlot3d);
        figures.put("crud-benchmark-sequence", Figures::crudSequence);
        figures.put("th-tool-native-chain", Figures::nativeChain);
        figures.put("th-tool-native-startup", Figures::nativeStartup);
        figures.put("core-utils-workflows", Figures::coreUtilsWorkflows);
        figures.put("torricelli-table", Figures::torricelliTable);
        figures.put("torricelli-projection", Figures::torricelliProjection);
        figures.put("torricelli-pulleys", Figures::torricelliPulleys);
        figures.put("torricelli-obtuse", Figures::torricelliObtuse);
        figures.put("torricelli-centers", Figures::torricelliCenters);
        figures.put("torricelli-square", Figures::torricelliSquare);
        figures.put("torricelli-construction", Figures::torricelliConstruction);
        figures.put("torricelli-existence", Figures::torricelliExistence);
        figures.put("torricelli-forces", Figures::torricelliForces);
        figures.put("torricelli-areas", Figures::torricelliAreas);
        figures.put("torricelli-rotation", Figures::torricelliRotation);
        figures.put("torricelli-napoleon", Figures::torricelliNapoleon);
        figures.put("chebyshev-nodes", Figures::chebyshevNodes);
        figures.put("gibbs", Figures::gibbs);
        figures.put("chebyshev-decay", Figures::chebyshevDecay);
        figures.put("fft-spectrum", Figures::fftSpectrum);
        figures.put("dct-vs-dft", Figures::dctVsDft);
        figures.put("fft-gaussians", Figures::fftGaussians);
        figures.put("fft-bell-16", Figures::fftBell16);
        figures.put("fft-dice", Figures::fftDice);
        figures.put("sampling-humps", Figures::samplingHumps);
        figures.put("sampling-lattices", Figures::samplingLattices);
        figures.put("sampling-sphere", Figures::samplingSphere);
        figures.put("sampling-random", Figures::samplingRandom);
        figures.put("hanging-chain", Figures::hangingChain);
        figures.put("home-glyphs", Figures::homeGlyphs);
        List<String> names = args.length > 0 ? Arrays.asList(args) : List.copyOf(figures.keySet());
        for (String name : names) {
            Runnable r = figures.get(name);
            if (r == null) {
                throw new IllegalArgumentException("no figure " + name + "; known: " + figures.keySet());
            }
            r.run();
        }
    }

    // ---- The hanging chain and the bridges (docs/hanging-chain.*.md) ----------------------------------------------

    /** The scenes of CuChain (core-utils): a chain over a gorge and the two kinds of bridges. The figures with the
     *  forces are drawn by scripts/chain_figures.py. */
    static void hangingChain() {
        saveScene("chain-gorge.svg", CuChain.chain().span(100).rise(30).length(140).look("chain"));
        // §9 of the article: exactly the command it shows, th-tool eval 'cu.chain()....svg()'
        saveScene("chain-agent.svg", CuChain.chain().span(100).rise(20).length(130).look("chain").scene("river").marks());
        saveScene("chain-suspension.svg", CuChain.suspension().span(100).sag(11));
        saveScene("chain-stayed.svg", CuChain.cableStayed().span(100).stays("fan", 7));
    }

    /** CuChain knows a page's light and dark theme by data-theme; this site says data-skin, and only one skin is dark. */
    static void saveScene(String name, CuChain chain) {
        String svg = chain.svg().replace(":root[data-theme=dark]", ":root[data-skin=dark]")
            .replace(":root[data-theme=light]", ":root[data-skin]:not([data-skin=dark])");
        try {
            Files.writeString(OUT.resolve(name), svg, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    // ---- The Gaussian integral (docs/gauss-integral.*.md) --------------------------------------------------------

    static final String BELL = "e^(-(x^2 + y^2)/2)";

    /** The bell over the square [-3, 3]²: a cartesian grid, slices x = const and y = const. */
    static CuSurface bellSquare() {
        return CuSurface.surface(BELL).square(-3, 3).grid(40, 5).size(470, 380).scale(54);
    }

    /** The bell over the disc of the same area as the square (R = 6/√π): rings of equal height and radii. */
    static CuSurface bellDisc() {
        return CuSurface.surface(BELL).disc(3.385).polar(7, 8).size(470, 380).scale(54);
    }

    /** The same bell over a square and over a disc (the lines of steepest descent). */
    static void gaussBells() {
        String square = oneLine(bellSquare().paths(5, 0)), disc = oneLine(bellDisc().paths(485, 0));
        save("gauss-bells.svg", 960, 385, List.of(surfaceStyle("gauss-bells", 0, 12),
            "<g class=\"gauss-bells\">" + square + disc + "</g>"));
    }

    /** The bell over the disc, turning: 24 frames shown in turn by CSS, no script; the first frame only for readers
     *  who ask for reduced motion. The turning square weighs a megabyte; the round one a tenth of it. */
    static void gaussBellsSpin() {
        int frames = 24;
        String disc = oneLine(bellDisc().spinPaths(5, 0, frames));
        save("gauss-bells-spin.svg", 480, 385, List.of(surfaceStyle("gauss-bells-spin", frames, 12),
            "<g class=\"gauss-bells-spin\">" + disc + "</g>"));
    }

    /** Top view: the disc of radius R inside the square [-R, R]² inside the disc of radius R√2. The bell is
     *  positive, so the integrals over them are in the same order, and both discs give 2π in the limit. */
    static void gaussTails() {
        int w = 620, h = 330, cx = 165, cy = 165, u = 95;
        double big = u * Math.sqrt(2);
        int sq = u, small = u;
        List<String> parts = new ArrayList<>();
        parts.add("<circle cx=\"" + cx + "\" cy=\"" + cy + "\" r=\"" + f1(big) + "\" style=\"fill:" + A
            + ";fill-opacity:0.10;stroke:" + A + ";stroke-width:1.5;stroke-dasharray:5 4\"/>");
        parts.add("<rect x=\"" + (cx - sq) + "\" y=\"" + (cy - sq) + "\" width=\"" + 2 * sq + "\" height=\"" + 2 * sq
            + "\" style=\"fill:" + B + ";fill-opacity:0.18;stroke:" + B + ";stroke-width:2\"/>");
        parts.add("<circle cx=\"" + cx + "\" cy=\"" + cy + "\" r=\"" + small + "\" style=\"fill:" + A
            + ";fill-opacity:0.22;stroke:" + A + ";stroke-width:1.5\"/>");
        for (double r : new double[] {0.6, 1.2, 1.8}) {                    // level lines of the bell, faint
            parts.add("<circle cx=\"" + cx + "\" cy=\"" + cy + "\" r=\"" + f1(r * u / 2) + "\" style=\"fill:none;stroke:"
                + INK + ";stroke-opacity:0.25;stroke-width:1\"/>");
        }
        parts.add(seg(cx, cy, cx + small, cy, A, 1.5, null));
        parts.add(seg(cx, cy, cx + big / Math.sqrt(2), cy - big / Math.sqrt(2), A, 1.5, "4 3"));
        parts.add(dot(cx, cy, INK, 2.5, false));
        parts.addAll(latex(List.of(
            tex(cx + small / 2.0, cy + 20, "R", 18, "middle", A),
            tex(cx + u + 8, cy - u - 8, "R\\sqrt{2}", 18, "start", A),
            tex(450, 95, "2\\pi\\,(1 - e^{-R^2/2})", 20, "middle", A),
            tex(450, 135, "\\le \\; I(R)^2 \\; \\le", 20, "middle", B),
            tex(450, 175, "2\\pi\\,(1 - e^{-R^2})", 20, "middle", A),
            tex(450, 245, "R \\to \\infty: \\quad I^2 = 2\\pi", 22, "middle", INK))));
        save("gauss-tails.svg", w, h, parts);
    }

    /** The volume under the bell e^(-(x² + y²)/2), two ways: a slice x = const (left) and a cylindrical shell (right).
     *  Nothing is cut away: the bell is glass. Everything is drawn from the back to the front, each piece translucent,
     *  so what is inside shows through what is in front of it, once. The faces of the bell turned to the reader are
     *  denser than those turned away, the slice and the shell are lighter still: they read as being inside. */
    static void gaussBell() {
        double hz = 130.0, x0 = 0.6, r0 = 1.1, h0 = hz * Math.exp(-r0 * r0 / 2);
        DoubleBinaryOperator f = (x, y) -> hz * Math.exp(-(x * x + y * y) / 2);
        Iso p1 = new Iso(220, 150, 34.0), p2 = new Iso(660, 150, 34.0);
        List<String> parts = new ArrayList<>();

        // left: the slice x = x0 between the bell behind it and the bell in front of it
        parts.add(poly(List.of(p1.at(-3, -3, 0), p1.at(3, -3, 0), p1.at(3, 3, 0), p1.at(-3, 3, 0)), GRID, 1, "none", 1, "4 3"));
        double[] ys = linspace(-3, 3, 19);
        for (double[][] q : byDepth(grid(linspace(-3, x0, 12), ys, f))) {
            parts.add(glass(p1, q));
        }
        List<double[]> face = new ArrayList<>(List.of(p1.at(x0, -3, 0), p1.at(x0, 3, 0)));
        for (double y : linspace(3, -3, 61)) {
            face.add(p1.at(x0, y, f.applyAsDouble(x0, y)));
        }
        parts.add(glassPoly(face, B, 0.20, B, 1, 1.8));
        for (double[][] q : byDepth(grid(linspace(x0, 3, 8), ys, f))) {
            parts.add(glass(p1, q));
        }

        // right: the thin wall of radius r0 inside the bell
        List<double[]> rim = new ArrayList<>();
        for (double t : linspace(0, 2 * Math.PI, 73)) {
            rim.add(p2.at(3 * Math.cos(t), 3 * Math.sin(t), 0));
        }
        parts.add(poly(rim, GRID, 1, "none", 1, "4 3"));
        double[] ts = linspace(0, 2 * Math.PI, 37);
        List<double[][]> dome = polar(linspace(0, r0, 5), ts, f), outerBack = new ArrayList<>(), outerFront = new ArrayList<>();
        for (double[][] q : polar(linspace(r0, 3, 9), ts, f)) {
            (facing(q) ? outerFront : outerBack).add(q);
        }
        List<double[][]> wallBack = new ArrayList<>(), wallFront = new ArrayList<>();
        for (int i = 0; i + 1 < ts.length; i++) {
            double ca = Math.cos(ts[i]), sa = Math.sin(ts[i]), cb = Math.cos(ts[i + 1]), sb = Math.sin(ts[i + 1]);
            double[][] w = {{r0 * ca, r0 * sa, 0}, {r0 * cb, r0 * sb, 0}, {r0 * cb, r0 * sb, h0}, {r0 * ca, r0 * sa, h0}};
            (facing(w) ? wallFront : wallBack).add(w);
        }
        for (double[][] q : byDepth(outerBack)) {
            parts.add(glass(p2, q));
        }
        for (double[][] w : byDepth(wallBack)) {
            parts.add(glassPoly(pts(p2, w), B, 0.16, B, 0.35, 0.5));
        }
        for (double[][] q : byDepth(dome)) {
            parts.add(glass(p2, q));
        }
        for (double[][] w : byDepth(wallFront)) {
            parts.add(glassPoly(pts(p2, w), B, 0.16, B, 0.35, 0.5));
        }
        List<double[]> top = new ArrayList<>(), bottom = new ArrayList<>();
        for (double t : ts) {
            top.add(p2.at(r0 * Math.cos(t), r0 * Math.sin(t), h0));
            bottom.add(p2.at(r0 * Math.cos(t), r0 * Math.sin(t), 0));
        }
        parts.add(glassPoly(top, "none", 0, B, 1, 1.6));                     // the edges of the thin wall
        parts.add(glassPoly(bottom, "none", 0, B, 0.6, 1.0));
        for (double[][] q : byDepth(outerFront)) {
            parts.add(glass(p2, q));
        }
        double[] c = p2.at(0, 0, h0), b = p2.at(r0 / Math.sqrt(2), -r0 / Math.sqrt(2), h0);
        parts.add(seg(c[0], c[1], b[0], b[1], B, 1.6, null));                // the radius, across the top of the shell

        List<Tex> tex = new ArrayList<>(List.of(
            tex(220, 312, "I^2 = \\int_{-\\infty}^{\\infty} \\Big(\\int_{-\\infty}^{\\infty} e^{-(x^2+y^2)/2}\\,dy\\Big)\\,dx = I \\cdot I",
                21, "middle", INK),
            tex(660, 312, "\\int_0^{\\infty} 2\\pi r \\cdot e^{-r^2/2}\\,dr = 2\\pi", 21, "middle", INK)));
        double[] a = p1.at(x0, 3, 0);
        tex.add(tex(a[0] - 10, a[1] + 10, "x = \\mathrm{const}", 19, "end", B));
        double[] e = p2.at(r0, -r0, h0);
        tex.add(tex(e[0] + 4, e[1] - 4, "r", 21, "start", B));
        parts.addAll(latex(tex));
        save("gauss-bell.svg", 880, 335, parts);
    }

    /** Quads of the surface over a rectangular grid. */
    static List<double[][]> grid(double[] xs, double[] ys, DoubleBinaryOperator f) {
        List<double[][]> quads = new ArrayList<>();
        for (int i = 0; i + 1 < xs.length; i++) {
            for (int j = 0; j + 1 < ys.length; j++) {
                double[] qx = {xs[i], xs[i + 1], xs[i + 1], xs[i]}, qy = {ys[j], ys[j], ys[j + 1], ys[j + 1]};
                double[][] q = new double[4][];
                for (int k = 0; k < 4; k++) {
                    q[k] = new double[] {qx[k], qy[k], f.applyAsDouble(qx[k], qy[k])};
                }
                quads.add(q);
            }
        }
        return quads;
    }

    /** Quads of the surface over a polar grid: rings rs, angles ts. */
    static List<double[][]> polar(double[] rs, double[] ts, DoubleBinaryOperator f) {
        List<double[][]> quads = new ArrayList<>();
        for (int i = 0; i + 1 < rs.length; i++) {
            for (int j = 0; j + 1 < ts.length; j++) {
                double[] qr = {rs[i], rs[i + 1], rs[i + 1], rs[i]}, qt = {ts[j], ts[j], ts[j + 1], ts[j + 1]};
                double[][] q = new double[4][];
                for (int k = 0; k < 4; k++) {
                    double x = qr[k] * Math.cos(qt[k]), y = qr[k] * Math.sin(qt[k]);
                    q[k] = new double[] {x, y, f.applyAsDouble(x, y)};
                }
                quads.add(q);
            }
        }
        return quads;
    }

    /** Farthest first: the reader looks from x + y large (see Iso). */
    static List<double[][]> byDepth(List<double[][]> quads) {
        List<double[][]> sorted = new ArrayList<>(quads);
        sorted.sort(Comparator.comparingDouble(q -> (q[0][0] + q[0][1] + q[2][0] + q[2][1]) / 2));
        return sorted;
    }

    /** On the reader's side of the axis. */
    static boolean facing(double[][] q) {
        return q[0][0] + q[0][1] + q[1][0] + q[1][1] + q[2][0] + q[2][1] > 1e-9;
    }

    static List<double[]> pts(Iso p, double[][] q) {
        List<double[]> out = new ArrayList<>();
        for (double[] c : q) {
            out.add(p.at(c[0], c[1], c[2]));
        }
        return out;
    }

    /** A quad of the glass bell: denser where it faces the reader, faint where it is turned away (seen through). */
    static String glass(Iso p, double[][] q) {
        double s = p.s();
        double ux = q[2][0] - q[0][0], uy = q[2][1] - q[0][1], uz = (q[2][2] - q[0][2]) / s;
        double vx = q[3][0] - q[1][0], vy = q[3][1] - q[1][1], vz = (q[3][2] - q[1][2]) / s;
        double nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx;
        if (nz < 0) {
            nx = -nx; ny = -ny; nz = -nz;
        }
        double n = Math.sqrt(nx * nx + ny * ny + nz * nz);
        double toReader = n < 1e-12 ? 1 : (0.5 * nx + 0.5 * ny + 0.7 * nz) / n;          // the reader: x + y large, above
        double light = n < 1e-12 ? 1 : Math.max(0, (-0.45 * nx - 0.25 * ny + 0.86 * nz) / n);
        return toReader > 0
            ? glassPoly(pts(p, q), A, 0.17 + 0.12 * (1 - light), A, 0.55, 0.45)
            : glassPoly(pts(p, q), A, 0.06, A, 0.18, 0.4);
    }

    static String glassPoly(List<double[]> pts, String fill, double fillOpacity, String stroke, double strokeOpacity, double width) {
        StringBuilder d = new StringBuilder();
        for (double[] c : pts) {
            d.append(d.isEmpty() ? "" : " ").append(f1(c[0])).append(',').append(f1(c[1]));
        }
        return "<polygon points=\"" + d + "\" style=\"fill:" + fill + ";fill-opacity:" + py(fillOpacity) + ";stroke:" + stroke
            + ";stroke-opacity:" + py(strokeOpacity) + ";stroke-width:" + py(width) + ";stroke-linejoin:round\"/>";
    }

    /** De Moivre's discovery: the binomial distribution for n = 20 coin tosses and the bell that fits it. */
    static void gaussBinomial() {
        int n = 20;
        double m = n / 2.0, sd = Math.sqrt(n) / 2;
        Plot p = new Plot(60, 20, 560, 260, -0.5, n + 0.5, 0, 0.19);
        List<String> parts = new ArrayList<>(p.frame(new double[] {0, 5, 10, 15, 20}, new double[] {0, 0.05, 0.1, 0.15},
            "k", v -> String.valueOf((int) v), v -> fixed(v, 2)));
        double comb = 1;                                                  // C(n, k), exact in a double
        for (int k = 0; k <= n; k++) {
            double v = comb / (1 << n);
            double xa = p.px(k - 0.42), xb = p.px(k + 0.42);
            parts.add("<rect x=\"" + f1(xa) + "\" y=\"" + f1(p.py(v)) + "\" width=\"" + f1(xb - xa) + "\" height=\""
                + f1(p.py(0) - p.py(v)) + "\" style=\"fill:" + A + ";fill-opacity:0.35;stroke:" + A + ";stroke-width:1\"/>");
            comb = comb * (n - k) / (k + 1);
        }
        double[] xs = linspace(-0.5, n + 0.5, 300);
        double[] ys = Arrays.stream(xs).map(x -> Math.exp(-(x - m) * (x - m) / (2 * sd * sd)) / (sd * Math.sqrt(2 * Math.PI)))
            .toArray();
        parts.add(p.line(xs, ys, B, 2.2));
        parts.addAll(latex(List.of(
            tex(p.px(14.2), p.py(0.15), "\\frac{1}{\\sigma\\sqrt{2\\pi}}\\, e^{-(k-n/2)^2/(2\\sigma^2)}", 19, "start", B),
            tex(p.px(14.2), p.py(0.112), "\\sigma = \\sqrt{n}/2", 19, "start", B),
            tex(p.px(0.3), p.py(0.16), "\\frac{n!}{k!\\,(n-k)!\\,2^n}, \\quad n = 20", 19, "start", A))));
        save("gauss-binomial.svg", 680, 330, parts);
    }

    /** Γ(s) in two panels, s < 0 and s > 0: the poles at 0, -1, ..., -4 as bands with their residues on top, arrows
     *  where a branch runs off to ±∞; the factorials at the integers and the multiples of √π at the half-integers. */
    static void gaussGammaHalf() {
        double yMin = -5, yMax = 7;
        Plot neg = new Plot(60, 56, 320, 300, -4.7, 0, yMin, yMax), pos = new Plot(420, 56, 300, 300, 0, 4.7, yMin, yMax);
        List<String> parts = new ArrayList<>();
        parts.add("<rect x=\"" + f1(neg.x0()) + "\" y=\"" + f1(neg.y0()) + "\" width=\"" + f1(neg.w()) + "\" height=\""
            + f1(neg.h()) + "\" style=\"fill:" + GRID + ";fill-opacity:0.18\"/>");
        parts.addAll(neg.frame(new double[] {-4, -3, -2, -1}, new double[] {-4, -2, 0, 2, 4, 6}, null, Figures::num,
            Figures::num));
        parts.addAll(pos.frame(new double[] {0, 1, 2, 3, 4}, new double[] {-4, -2, 0, 2, 4, 6}, "s", Figures::num, v -> ""));
        List<Tex> texs = new ArrayList<>();
        String[] residues = {"1", "-1", "\\tfrac12", "-\\tfrac16", "\\tfrac{1}{24}"};
        for (int k = 0; k <= 4; k++) {                    // the pole at -k: a band, a dashed axis, its residue on top
            double x = neg.px(-k);
            parts.add("<rect x=\"" + f1(x - 7) + "\" y=\"" + f1(neg.y0()) + "\" width=\"" + (k == 0 ? 7 : 14) + "\" height=\"" + f1(neg.h())
                + "\" style=\"fill:" + B + ";fill-opacity:0.10\"/>");
            parts.add(seg(x, neg.y0(), x, neg.y0() + neg.h(), B, 1.2, "6 4"));
            texs.add(tex(x, neg.y0() - 12, residues[k], 16, "middle", B));
        }
        texs.add(tex(neg.x0() - 8, neg.y0() - 12, "\\operatorname{Res}", 16, "end", B));
        double[][] branches = {{0, 4.7}, {-1, 0}, {-2, -1}, {-3, -2}, {-4, -3}, {-4.7, -4}};
        for (double[] br : branches) {                    // each branch, cut where it leaves [yMin, yMax]
            Plot p = br[0] >= 0 ? pos : neg;
            List<double[]> run = new ArrayList<>();
            for (double x : linspace(br[0], br[1], 6001)) {
                double y = x == Math.rint(x) && x <= 0 ? Double.NaN : gamma(x);
                if (y >= yMin && y <= yMax) {
                    run.add(new double[] {x, y});
                } else if (!run.isEmpty()) {
                    parts.addAll(branchRun(p, run, yMin, yMax));
                    run.clear();
                }
            }
            if (!run.isEmpty()) {
                parts.addAll(branchRun(p, run, yMin, yMax));
            }
        }
        parts.addAll(pos.dots(new double[] {1, 2, 3, 4}, new double[] {1, 1, 2, 6}, INK, 4.5, true));
        double[] hn = {-4.5, -3.5, -2.5, -1.5, -0.5}, hp = {0.5, 1.5, 2.5, 3.5};
        parts.addAll(neg.dots(hn, Arrays.stream(hn).map(Figures::gamma).toArray(), B, 5, false));
        parts.addAll(pos.dots(hp, Arrays.stream(hp).map(Figures::gamma).toArray(), B, 5, false));
        // labels: value, its s, dx, dy (px from the dot), anchor
        Object[][] labels = {
            {"\\sqrt{\\pi}", 0.5, 10.0, -8.0, "start"},
            {"\\tfrac{\\sqrt{\\pi}}{2}", 1.5, 0.0, 30.0, "middle"},
            {"\\tfrac{3\\sqrt{\\pi}}{4}", 2.5, 0.0, 32.0, "middle"},
            {"\\tfrac{15\\sqrt{\\pi}}{8}", 3.5, -10.0, -4.0, "end"},
            {"-2\\sqrt{\\pi}", -0.5, 0.0, -16.0, "middle"},
            {"\\tfrac{4\\sqrt{\\pi}}{3}", -1.5, 0.0, -24.0, "middle"},
            {"-\\tfrac{8\\sqrt{\\pi}}{15}", -2.5, 0.0, 48.0, "middle"},
            {"\\tfrac{16\\sqrt{\\pi}}{105}", -3.5, 0.0, -14.0, "middle"},
        };
        for (Object[] l : labels) {
            double x = (double) l[1];
            Plot p = x > 0 ? pos : neg;
            texs.add(tex(p.px(x) + (double) l[2], p.py(gamma(x)) + (double) l[3], (String) l[0], 17, (String) l[4], B));
        }
        texs.add(tex(pos.px(3.7), pos.py(5.6), "\\Gamma(s)", 19, "end", A));
        parts.addAll(latex(texs));
        save("gauss-gamma-half.svg", 760, 400, parts);
    }

    /** A run of a branch of Γ as a line, with an arrow at each end that leaves the plot: the branch goes on to ±∞. */
    static List<String> branchRun(Plot p, List<double[]> run, double yMin, double yMax) {
        List<String> out = new ArrayList<>();
        out.add(p.line(run.stream().mapToDouble(q -> q[0]).toArray(), run.stream().mapToDouble(q -> q[1]).toArray(), A, 2.2));
        double edge = 0.03 * (yMax - yMin);
        for (int end = 0; end < 2; end++) {
            double[] q = run.get(end == 0 ? 0 : run.size() - 1);
            if (run.size() < 30 || (q[1] < yMax - edge && q[1] > yMin + edge)) {
                continue;
            }
            double[] r = run.get(end == 0 ? 25 : run.size() - 26);
            out.add(arrow(p.px(r[0]), p.py(r[1]), p.px(q[0]), p.py(q[1]), A, 11));
        }
        return out;
    }

    /** The gamma function: Lanczos (g = 7, 9 terms) for s ≥ 1/2, the reflection formula below. */
    static double gamma(double s) {
        if (s < 0.5) {
            return Math.PI / (Math.sin(Math.PI * s) * gamma(1 - s));
        }
        double[] c = {0.99999999999980993, 676.5203681218851, -1259.1392167224028, 771.32342877765313,
            -176.61502916214059, 12.507343278686905, -0.13857109526572012, 9.9843695780195716e-6, 1.5056327351493116e-7};
        double x = s - 1, a = c[0], t = x + 7.5;
        for (int i = 1; i < 9; i++) {
            a += c[i] / (x + i);
        }
        return Math.sqrt(2 * Math.PI) * Math.pow(t, x + 0.5) * Math.exp(-t) * a;
    }

    /** A piece of a 3D view for the painter's algorithm: depth, polygon corners (x, y, z), stroke, fill, opacity, width. */
    record Piece(double depth, double[][] corners, String stroke, String fill, double opacity, double width) {}

    /** The bell surface z = e^(-(x² + y²)/2) as 18 × 18 quads over [-3, 3]², for the painter's algorithm. */
    static List<Piece> bellQuads() {
        int n = 18;
        double hz = 130.0;
        double[] g = linspace(-3, 3, n + 1);
        DoubleBinaryOperator f = (x, y) -> hz * Math.exp(-(x * x + y * y) / 2);
        List<Piece> quads = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                double[] xs = {g[i], g[i + 1], g[i + 1], g[i]}, ys = {g[j], g[j], g[j + 1], g[j + 1]};
                double[][] q = new double[4][];
                for (int k = 0; k < 4; k++) {
                    q[k] = new double[] {xs[k], ys[k], f.applyAsDouble(xs[k], ys[k])};
                }
                quads.add(new Piece((g[i] + g[i + 1]) / 2 + (g[j] + g[j + 1]) / 2, q, A, A, 0.16, 0.4));
            }
        }
        return quads;
    }

    /** One view of the bell: the base square, then the surface and the extra pieces, from the back to the front. */
    static List<String> bellPanel(Iso p, List<Piece> extra) {
        List<String> parts = new ArrayList<>();
        parts.add(poly(List.of(p.at(-3, -3, 0), p.at(3, -3, 0), p.at(3, 3, 0), p.at(-3, 3, 0)), GRID, 1, "none", 1, "4 3"));
        List<Piece> items = new ArrayList<>(bellQuads());
        items.addAll(extra);
        items.sort(Comparator.comparingDouble(Piece::depth));             // stable, like Python's sorted
        for (Piece it : items) {
            List<double[]> pts = new ArrayList<>();
            for (double[] c : it.corners()) {
                pts.add(p.at(c[0], c[1], c[2]));
            }
            parts.add(poly(pts, it.stroke(), it.width(), it.fill(), it.opacity(), null));
        }
        return parts;
    }

    /** Isometric-ish projection: x to the right and down, y to the left and down, z up (z in pixels, divided by s). */
    record Iso(double ox, double oy, double s) {
        double[] at(double x, double y, double z) {
            return new double[] {ox + s * (x - y) * 0.87, oy + s * ((x + y) * 0.5 - z / s)};
        }
    }

    // ---- Что тебе снится, крейсер Аврора? (docs/crud-benchmark.*.md) --------------------------------------------
    // Run 52305879391 of krm-demo/ai-benchmarks (2026-12-28), a table of 10 000 orders, ops/s by threads K
    // (each target up to its own most: Aurora PostgreSQL 128, MongoDB Atlas and Spanner 100, DynamoDB 256).

    static final double[] CRUD_K = {1, 4, 16, 64};
    static final double[] CRUD_DDB_UPDATE = {14.0, 56.2, 220.5, 869.8, 3305.8};
    static final double[] CRUD_PG_UPDATE = {15.0, 57.8, 226.7, 781.8, 941.4};
    static final double[] CRUD_PG_NEWEST = {8.1, 14.5, 15.9, 19.0, 17.2};
    static final double[] CRUD_ATLAS_UPDATE = {13.9, 53.2, 212.7, 811.9, 1158.8};
    static final double[] CRUD_SPANNER_UPDATE = {7.1, 27.7, 108.2, 259.7, 278.1};
    static final double[] CRUD_ATLAS_NEWEST = {5.7, 16.3, 26.3, 36.0, 35.1};

    /** ops/s against threads, both axes logarithmic: the dotted line is K times one thread (Little's law), DynamoDB
     *  update (b) follows it to 256, Aurora PostgreSQL (a) and MongoDB Atlas (ink) updates bend after 64, Spanner
     *  update (b, hollow) after 16, the query over the whole table (dashed, hollow) stays flat. */
    static void crudThreads() {
        double x0 = 70, y0 = 20, w = 560, h = 300;
        DoubleUnaryOperator lx = k -> x0 + log2(k) / 8 * w;
        DoubleUnaryOperator ly = v -> y0 + h - Math.log10(v) / 4 * h;
        List<String> parts = new ArrayList<>();
        for (int e = 0; e <= 4; e++) {
            double y = ly.applyAsDouble(Math.pow(10, e));
            parts.add(seg(x0, y, x0 + w, y, GRID, 1, null));
            parts.add(text(x0 - 8, y + 5, pow10(e), "end", INK, 15, false));
        }
        for (int k : new int[] {1, 4, 16, 64, 256}) {
            double x = lx.applyAsDouble(k);
            parts.add(seg(x, y0 + h, x, y0 + h + 5, INK, 1, null));
            parts.add(text(x, y0 + h + 22, String.valueOf(k), "middle", INK, 15, false));
        }
        parts.add(seg(x0, y0 + h, x0 + w, y0 + h, INK, 1, null));
        parts.add(seg(x0, y0, x0, y0 + h, INK, 1, null));
        parts.add(text(x0 + w + 14, y0 + h + 5, "K", "start", INK, 15, true));
        record Series(double[] ks, double[] vs, String color, String dash, boolean hollow, boolean dots) {}
        List<Series> all = List.of(
            new Series(new double[] {1, 256}, new double[] {14.0, 14.0 * 256}, INK, "2 6", false, false),
            new Series(withLast(CRUD_K, 256), CRUD_DDB_UPDATE, B, null, false, true),
            new Series(withLast(CRUD_K, 128), CRUD_PG_UPDATE, A, null, false, true),
            new Series(withLast(CRUD_K, 100), CRUD_ATLAS_UPDATE, INK, null, false, true),
            new Series(withLast(CRUD_K, 100), CRUD_SPANNER_UPDATE, B, null, true, true),
            new Series(withLast(CRUD_K, 128), CRUD_PG_NEWEST, A, "6 5", true, true),
            new Series(withLast(CRUD_K, 100), CRUD_ATLAS_NEWEST, INK, "6 5", true, true));
        for (Series s : all) {
            StringBuilder pts = new StringBuilder();
            for (int i = 0; i < s.ks().length; i++) {
                pts.append(i > 0 ? " " : "").append(f1(lx.applyAsDouble(s.ks()[i]))).append(',')
                    .append(f1(ly.applyAsDouble(s.vs()[i])));
            }
            parts.add("<polyline points=\"" + pts + "\" style=\"fill:none;stroke:" + s.color()
                + ";stroke-width:2;stroke-linejoin:round" + (s.dash() != null ? ";stroke-dasharray:" + s.dash() : "") + "\"/>");
            if (s.dots()) {
                for (int i = 0; i < s.ks().length; i++) {
                    parts.add(dot(lx.applyAsDouble(s.ks()[i]), ly.applyAsDouble(s.vs()[i]), s.color(), 3.6, s.hollow()));
                }
            }
        }
        save("crud-benchmark-threads.svg", (int) (x0 + w + 40), (int) (y0 + h + 40), parts);
    }

    static double[] withLast(double[] xs, double last) {
        double[] out = Arrays.copyOf(xs, xs.length + 1);
        out[xs.length] = last;
        return out;
    }

    // The storages by number, as in the tables and captions: 1 Aurora PostgreSQL, 2 DynamoDB, 3 MongoDB Atlas,
    // 4 Aurora MySQL, 5 Spanner, 6 Firestore, 7 S3 Express, 8 S3 Standard. The colour is the cloud: a AWS, b Google,
    // ink Atlas, which runs in AWS but is not Amazon's.

    /** An index per storage, from 1; index 0 is not used. */
    static final String[] CRUD_COLOR = {null, A, A, INK, A, B, B, A, A};
    static final double[] CRUD_MOST = {0, 128, 256, 100, 64, 100, 100, 256, 256};
    static final double[][] CRUD_UPDATE = {null,
        CRUD_PG_UPDATE, CRUD_DDB_UPDATE, CRUD_ATLAS_UPDATE, {13.0, 51.4, 202.4, 782.7}, CRUD_SPANNER_UPDATE,
        {6.8, 27.3, 104.6, 385.5, 648.1}, {7.0, 27.9, 111.3, 443.4, 1733.6}, {5.5, 19.8, 84.2, 343.5, 1293.3}};
    /** "The newest order of every owner", queries a second; not in 2, 7 and 8. */
    static final double[][] CRUD_NEWEST = {null,
        CRUD_PG_NEWEST, null, CRUD_ATLAS_NEWEST, {9.7, 25.0, 25.9, 23.0}, {6.4, 26.6, 38.4, 28.5, 21.5},
        {2.6, 10.2, 29.0, 71.5, 87.2}, null, null};
    /** p50 on one thread minus the ping, ms: create, load, update, delete, search; then one take on its own
     *  (up to ten orders, mean). NaN: no such operation. */
    static final double[][] CRUD_ABOVE_PING = {null,
        {3.6, -1.3, 1.1, 3.9, 1.6, 3}, {1.8, 0.7, 1.8, 1.5, 1.6, 3}, {2.8, 0.3, 2.9, 2.7, 0.7, 5},
        {6.6, -1.4, 6.7, 6.7, 0.7, 144}, {4.6, 0.3, 73.2, 74.4, 2.8, 72}, {8.8, 5.6, 85.1, 12.0, 13.1, 16},
        {72.5, 2.8, 72.5, 1.8, Double.NaN, 69}, {82.3, 13.8, 100.2, 7.9, Double.NaN, 111}};

    /** Flat upright graphs one behind another: x to the right, z up, every next one a step to the right and up. */
    record Shelf(double ox, double oy, double dx, double dy) {
        double[] at(double x, double depth, double z) {
            return new double[] {ox + x + depth * dx, oy - depth * dy - z};
        }
    }

    /** One upright graph of a shelf: the page behind it is dimmed, then a light fill under the line, then the line. */
    static void curtain(List<String> parts, Shelf s, double depth, double[] xs, double[] zs, String color) {
        List<double[]> area = new ArrayList<>();
        area.add(s.at(xs[0], depth, 0));
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < xs.length; i++) {
            double[] p = s.at(xs[i], depth, zs[i]);
            area.add(p);
            line.append(i > 0 ? " " : "").append(f1(p[0])).append(',').append(f1(p[1]));
        }
        area.add(s.at(xs[xs.length - 1], depth, 0));
        parts.add(poly(area, "none", 0, "var(--bg,#fff)", 0.72, null));
        parts.add(poly(area, "none", 0, color, 0.2, null));
        double[] a = area.get(0), b = area.get(area.size() - 1);
        parts.add(seg(a[0], a[1], b[0], b[1], color, 1, null));
        parts.add("<polyline points=\"" + line + "\" style=\"fill:none;stroke:" + color
            + ";stroke-width:2;stroke-linejoin:round\"/>");
    }

    /** The floor and the back wall of a shelf of n graphs: lines along x at every step of z on the wall, a line along
     *  the depth at every tick of x. */
    static void shelfGrid(List<String> parts, Shelf s, double w, double n, double[] ticksX, double[] ticksZ) {
        for (double z : ticksZ) {
            double[] a = s.at(0, n, z), b = s.at(w, n, z), c = s.at(0, -0.5, z);
            parts.add(seg(a[0], a[1], b[0], b[1], GRID, 1, null));
            parts.add(seg(c[0], c[1], a[0], a[1], GRID, 1, null));
        }
        for (double x : ticksX) {
            double[] a = s.at(x, -0.5, 0), b = s.at(x, n, 0);
            parts.add(seg(a[0], a[1], b[0], b[1], GRID, 1, null));
        }
        double[] o = s.at(0, -0.5, 0), r = s.at(w, -0.5, 0), top = s.at(0, -0.5, ticksZ[ticksZ.length - 1]);
        parts.add(seg(o[0], o[1], r[0], r[1], INK, 1, null));
        parts.add(seg(o[0], o[1], top[0], top[1], INK, 1, null));
    }

    /** ops/s against threads K (logarithmic), a graph for each storage, the lowest in front; the number of the storage
     *  at the foot of its graph, the value of the last point over it. */
    static void crudShelf(String name, double[][] series, int[] order, double top, double[] ticksZ, int maxLog) {
        double w = 60.0 * maxLog, h = 210;
        Shelf s = new Shelf(62, 34 + h + order.length * 24, 22, 24);
        List<String> parts = new ArrayList<>();
        double[] ticksX = new double[maxLog / 2 + 1];
        for (int i = 0; i < ticksX.length; i++) {
            ticksX[i] = 60.0 * 2 * i;
        }
        shelfGrid(parts, s, w, order.length - 0.5, ticksX, Arrays.stream(ticksZ).map(v -> v / top * h).toArray());
        for (int i = 0; i < ticksX.length; i++) {
            double[] p = s.at(ticksX[i], -0.5, 0);
            parts.add(text(p[0], p[1] + 20, String.valueOf(1 << 2 * i), "middle", INK, 15, false));
        }
        double[] k = s.at(w + 22, -0.5, 0);
        parts.add(text(k[0], k[1] + 20, "K", "start", INK, 15, true));
        for (double v : ticksZ) {
            double[] p = s.at(0, -0.5, v / top * h);
            parts.add(text(p[0] - 8, p[1] + 5, String.valueOf((int) v), "end", INK, 15, false));
        }
        for (int d = order.length - 1; d >= 0; d--) {
            int id = order[d];
            double[] vs = series[id], ks = vs.length == 4 ? CRUD_K : withLast(CRUD_K, CRUD_MOST[id]);
            double[] xs = Arrays.stream(ks).map(v -> 60 * log2(v)).toArray();
            double[] zs = Arrays.stream(vs).map(v -> v / top * h).toArray();
            curtain(parts, s, d, xs, zs, CRUD_COLOR[id]);
            double[] end = s.at(xs[xs.length - 1], d, zs[zs.length - 1]), foot = s.at(w, d, 0);
            parts.add(seg(s.at(xs[xs.length - 1], d, 0)[0], foot[1], foot[0], foot[1], GRID, 1, null));
            parts.add(dot(end[0], end[1], CRUD_COLOR[id], 3.6, false));
            parts.add(text(end[0] + 7, end[1] + 4, String.valueOf(Math.round(vs[vs.length - 1])), "start", INK, 13, false));
            parts.add(text(foot[0] + 8, foot[1] + 5, String.valueOf(id), "start", CRUD_COLOR[id], 15, true));
        }
        double[] far = s.at(w, order.length - 0.5, 0);
        save(name, (int) far[0] + 40, (int) s.oy() + 44, parts);
    }

    static void crudUpdate3d() {
        crudShelf("crud-benchmark-update-3d.svg", CRUD_UPDATE, new int[] {5, 6, 4, 1, 3, 8, 7, 2}, 3500,
            new double[] {1000, 2000, 3000}, 8);
    }

    static void crudNewest3d() {
        crudShelf("crud-benchmark-newest-3d.svg", CRUD_NEWEST, new int[] {1, 5, 4, 3, 6}, 90,
            new double[] {30, 60, 90}, 8);
    }

    /** What an operation adds to the ping, ms: a column for each storage (the depth, 1 in front) and operation
     *  (C create, R load, U update, D delete, Q search, T take). */
    static void crudCity() {
        String[] ops = {"C", "R", "U", "D", "Q", "T"};
        double cell = 78, bar = 30, h = 190, top = 150, thick = 0.42;
        Shelf s = new Shelf(62, 26 + h + 8 * 25, 20, 25);
        List<String> parts = new ArrayList<>();
        double w = ops.length * cell;
        double[] ticksX = new double[ops.length + 1];
        for (int i = 0; i <= ops.length; i++) {
            ticksX[i] = i * cell;
        }
        double[] ticksZ = {50, 100, 150};
        shelfGrid(parts, s, w, 7.7, ticksX, Arrays.stream(ticksZ).map(v -> v / top * h).toArray());
        for (double v : ticksZ) {
            double[] p = s.at(0, -0.5, v / top * h);
            parts.add(text(p[0] - 8, p[1] + 5, String.valueOf((int) v), "end", INK, 15, false));
        }
        for (int i = 0; i < ops.length; i++) {
            double[] p = s.at((i + 0.5) * cell, -0.5, 0);
            parts.add(text(p[0], p[1] + 21, ops[i], "middle", INK, 16, true));
        }
        for (int id = 8; id >= 1; id--) {
            double d = id - 1;
            String c = CRUD_COLOR[id];
            for (int i = 0; i < ops.length; i++) {
                double v = CRUD_ABOVE_PING[id][i];
                if (Double.isNaN(v)) {
                    continue;
                }
                double x = i * cell + (cell - bar) / 2, z = Math.max(1.5, v / top * h), back = d + thick;
                List<List<double[]>> faces = List.of(
                    List.of(s.at(x, d, 0), s.at(x + bar, d, 0), s.at(x + bar, d, z), s.at(x, d, z)),
                    List.of(s.at(x + bar, d, 0), s.at(x + bar, back, 0), s.at(x + bar, back, z), s.at(x + bar, d, z)),
                    List.of(s.at(x, d, z), s.at(x + bar, d, z), s.at(x + bar, back, z), s.at(x, back, z)));
                double[] shade = {0.55, 0.85, 0.3};
                for (int f = 0; f < 3; f++) {
                    parts.add(poly(faces.get(f), "none", 0, "var(--bg,#fff)", 1, null));
                    parts.add(poly(faces.get(f), c, 0.8, c, shade[f], null));
                }
            }
            double[] foot = s.at(w, d, 0);
            parts.add(text(foot[0] + 10, foot[1] + 4, String.valueOf(id), "start", c, 15, true));
        }
        double[] far = s.at(w, 7.7, 0);
        save("crud-benchmark-city-3d.svg", (int) far[0] + 36, (int) s.oy() + 44, parts);
    }

    /** The ping (x) and one update with the version check (y), p50 in ms, in the four runs from four regions of Azure:
     *  Virginia, Iowa, Arizona, California (runs 47711756319, 47731741070, 47753846452, 52305879391). The dotted rays
     *  are one, two times the ping. Atlas took part in two of the runs, Google's two in one;
     *  Spanner's second point is a small trial from Oregon (run 52286906936). */
    static void crudTrips() {
        double x0 = 58, y0 = 20, w = 560, h = 340, maxX = 80, maxY = 190;
        DoubleUnaryOperator px = v -> x0 + v / maxX * w;
        DoubleUnaryOperator py = v -> y0 + h - v / maxY * h;
        List<String> parts = new ArrayList<>();
        for (int v = 0; v <= 150; v += 50) {
            parts.add(seg(x0, py.applyAsDouble(v), x0 + w, py.applyAsDouble(v), v == 0 ? INK : GRID, 1, null));
            parts.add(text(x0 - 8, py.applyAsDouble(v) + 5, String.valueOf(v), "end", INK, 15, false));
        }
        for (int v = 0; v <= 80; v += 20) {
            parts.add(seg(px.applyAsDouble(v), y0 + h, px.applyAsDouble(v), y0 + h + 5, INK, 1, null));
            parts.add(text(px.applyAsDouble(v), y0 + h + 22, String.valueOf(v), "middle", INK, 15, false));
        }
        parts.add(seg(x0, y0, x0, y0 + h, INK, 1, null));
        for (int trips = 1; trips <= 2; trips++) {
            parts.add(seg(px.applyAsDouble(0), py.applyAsDouble(0), px.applyAsDouble(maxX), py.applyAsDouble(trips * maxX), INK, 1.5, "2 6"));
            parts.add(text(px.applyAsDouble(maxX) + 8, py.applyAsDouble(trips * maxX) + 5, "×" + trips, "start", INK, 16, false));
        }
        double[][][] runs = {null,
            {{5.3, 7.1}, {24.0, 25.9}, {56.1, 58.1}, {64.8, 66.0}}, {{7.9, 9.6}, {41.3, 43.3}, {59.0, 60.3}, {69.3, 71.1}},
            {{56.8, 59.6}, {68.9, 71.9}}, {{6.1, 14.3}, {24.8, 35.6}, {60.6, 74.0}, {68.1, 74.9}},
            {{66.7, 139.9}, {72.8, 152.2}}, {{62.5, 147.5}},
            {{7.0, 17.2}, {25.4, 52.7}, {58.8, 118.3}, {70.4, 142.9}}, {{16.0, 51.6}, {42.6, 117.6}, {66.1, 155.5}, {77.3, 177.5}}};
        double[][] label = {null, {-2, 19}, {9, 15}, {12, 2}, {-6, -10}, {9, -3}, {-14, -9}, {8, 14}, {-6, -11}};
        for (int id = 1; id <= 8; id++) {
            double[][] r = runs[id];
            StringBuilder pts = new StringBuilder();
            for (double[] p : r) {
                pts.append(pts.isEmpty() ? "" : " ").append(f1(px.applyAsDouble(p[0]))).append(',').append(f1(py.applyAsDouble(p[1])));
            }
            if (r.length > 1) {
                parts.add("<polyline points=\"" + pts + "\" style=\"fill:none;stroke:" + CRUD_COLOR[id] + ";stroke-width:2;stroke-linejoin:round\"/>");
            }
            for (double[] p : r) {
                parts.add(dot(px.applyAsDouble(p[0]), py.applyAsDouble(p[1]), CRUD_COLOR[id], 4, false));
            }
            double[] e = r[r.length - 1];
            parts.add(text(px.applyAsDouble(e[0]) + label[id][0], py.applyAsDouble(e[1]) + label[id][1], String.valueOf(id), "start", CRUD_COLOR[id], 15, true));
        }
        save("crud-benchmark-trips.svg", (int) (x0 + w + 44), (int) (y0 + h + 34), parts);
    }

    /** A sketch: six pollers at a full table, time to the right. Left FOR UPDATE: all want the same first rows, so one
     *  works (filled) and the others wait (dashed); right FOR UPDATE SKIP LOCKED: each takes the next free rows. */
    static void crudSkipLocked() {
        int n = 6;
        double step = 30, bar = 18, work = 42, y0 = 18, w = 285;
        List<String> parts = new ArrayList<>();
        for (int side = 0; side < 2; side++) {
            double x0 = 34 + side * 345;
            for (int i = 0; i < n; i++) {
                double y = y0 + i * step;
                parts.add(text(x0 - 10, y + 14, String.valueOf(i + 1), "end", INK, 15, false));
                int rounds = side == 0 ? 1 : 6;
                for (int r = 0; r < rounds; r++) {
                    double x = side == 0 ? x0 + i * (work + 3) : x0 + r * (work + 3);
                    if (side == 0 && i > 0) {
                        parts.add(seg(x0, y + bar / 2, x - 3, y + bar / 2, INK, 1.2, "3 4"));
                    }
                    parts.add("<rect x=\"" + f1(x) + "\" y=\"" + f1(y) + "\" width=\"" + f1(work) + "\" height=\"" + f1(bar)
                        + "\" rx=\"3\" style=\"fill:" + (side == 0 ? B : A) + ";fill-opacity:0.8\"/>");
                }
            }
            parts.addAll(link(x0, y0 + n * step + 4, x0 + w, y0 + n * step + 4, INK, null, 0));
        }
        save("crud-benchmark-skip-locked.svg", 680, (int) (y0 + n * step + 16), parts);
    }

    /** The queue in front of a throttle through a slot of two hours: 10 000 orders, the throttle passes the average flow
     *  and 5% more. From the front: golden points, halving, random points (one draw, its peak near the median of 500). */
    static void crudSlot3d() {
        int orders = 10_000, bins = 240;
        double w = 480, h = 190, top = 50;
        double[][] starts = new double[3][orders];
        java.util.Random random = new java.util.Random(32);
        for (int k = 0; k < orders; k++) {
            starts[0][k] = k * (Math.sqrt(5) - 1) / 2 % 1;
            starts[1][k] = Integer.toUnsignedLong(Integer.reverse(k)) / 4294967296.0;
            starts[2][k] = random.nextDouble();
        }
        Shelf s = new Shelf(48, 24 + h + 3 * 34, 34, 34);
        List<String> parts = new ArrayList<>();
        double[] ticksZ = {10, 20, 30, 40, 50};
        shelfGrid(parts, s, w, 2.5, new double[] {0, w / 4, w / 2, 3 * w / 4, w}, Arrays.stream(ticksZ).map(v -> v / top * h).toArray());
        for (double v : ticksZ) {
            double[] p = s.at(0, -0.5, v / top * h);
            parts.add(text(p[0] - 8, p[1] + 5, String.valueOf((int) v), "end", INK, 15, false));
        }
        String[] hours = {"0:00", "0:30", "1:00", "1:30", "2:00"};
        for (int i = 0; i < 5; i++) {
            double[] p = s.at(i * w / 4, -0.5, 0);
            parts.add(text(p[0], p[1] + 20, hours[i], "middle", INK, 15, false));
        }
        String[] colors = {A, B, INK};
        for (int d = 2; d >= 0; d--) {
            double[] at = starts[d].clone(), xs = new double[bins], zs = new double[bins];
            Arrays.sort(at);
            double queue = 0, last = 0, peak = 0;
            for (double t : at) {
                queue = Math.max(0, queue - (t - last) * orders * 1.05) + 1;
                last = t;
                peak = Math.max(peak, queue);
                int bin = Math.min(bins - 1, (int) (t * bins));
                zs[bin] = Math.max(zs[bin], queue / top * h);
            }
            for (int i = 0; i < bins; i++) {
                xs[i] = i * w / (bins - 1);
            }
            curtain(parts, s, d, xs, zs, colors[d]);
            double[] foot = s.at(w, d, 0);
            parts.add(text(foot[0] + 9, foot[1] + 5, String.valueOf(d + 1), "start", colors[d], 15, true));
            System.out.println("  peak of the queue, " + (d + 1) + ": " + f1(peak));
        }
        double[] far = s.at(w, 2.5, 0);
        save("crud-benchmark-slot-3d.svg", (int) far[0] + 34, (int) s.oy() + 44, parts);
    }

    /** One run of the workflow, time downwards. A who starts it, B the runner of GitHub, C AWS, D MongoDB Atlas, E Google
     *  Cloud, F the archive on GitHub Pages, G the AI. The steps 1-10 are in the caption; the frame is the benchmark. */
    static void crudSequence() {
        double x0 = 36, gap = 98, top = 46, step = 34;
        String[] lanes = {"A", "B", "C", "D", "E", "F", "G"};
        // from, to, row, number of the step
        double[][] calls = {{0, 1, 0, 1}, {1, 3, 1, 2}, {1, 2, 2, 3}, {1, 4, 3, 4}, {1, 2, 4.35, 5}, {1, 3, 5.05, 5}, {1, 4, 5.75, 5},
            {1, 4, 7, 6}, {1, 2, 8, 7}, {1, 3, 9, 8}, {1, 5, 10, 9}, {5, 6, 11, 10}};
        double bottom = top + 12 * step;
        List<String> parts = new ArrayList<>();
        for (int i = 0; i < lanes.length; i++) {
            double x = x0 + i * gap;
            parts.addAll(box(x - 20, 6, 40, 28, lanes[i], INK, 15, 1.4));
            parts.add(seg(x, 34, x, bottom, GRID, 1.4, "4 4"));
        }
        double b = x0 + gap;
        parts.add("<rect x=\"" + f1(b - 5) + "\" y=\"" + f1(top + 0.2 * step) + "\" width=\"10\" height=\"" + f1(10.8 * step)
            + "\" rx=\"3\" style=\"fill:" + A + ";fill-opacity:0.85\"/>");
        parts.add("<rect x=\"" + f1(b - 22) + "\" y=\"" + f1(top + 4.15 * step) + "\" width=\"" + f1(3 * gap + 44) + "\" height=\""
            + f1(2.6 * step) + "\" rx=\"6\" style=\"fill:" + B + ";fill-opacity:0.1;stroke:" + B + ";stroke-width:1.4\"/>");
        for (double[] c : calls) {
            double y = top + (c[2] + 0.5) * step, from = x0 + c[0] * gap, to = x0 + c[1] * gap;
            boolean loop = c[3] == 5;
            double start = from + (c[0] == 1 ? 6 : 0), end = to - (c[1] == 1 ? 7 : 2);
            parts.addAll(link(start, y, end, y, loop ? B : INK, null, 0));
            if (loop) {
                parts.addAll(link(end, y + 7, start + 1, y + 7, B, "4 3", 0));
            }
            if (!loop || c[2] < 5) {
                parts.add(text(from + gap / 2, y - 6, String.valueOf((int) c[3]), "middle", INK, 15, true));
            }
        }
        save("crud-benchmark-sequence.svg", (int) (x0 + 6 * gap + 36), (int) bottom + 8, parts);
    }

    // ---- Native th-tool (docs/th-tool-native.*.md) ----------------------------------------------------------------
    // Figures without words: the boxes carry numbers, the captions say what they are.

    /** The repositories from a release of core-utils to brew, scoop, apt and dnf.
     *  1 core-utils, 2 Maven Central, 3 th-tool-native (five builds), 4 homebrew-native, 5 scoop-native,
     *  6 linux-native, 7-9 the user's brew, scoop, apt/dnf. Ink: what moves (jars, binaries, packages);
     *  a (curved): krm-demo-release-bot starts the next stage at once; b (clocks): each stage also polls every 30 min. */
    static void nativeChain() {
        List<String> parts = new ArrayList<>();
        parts.addAll(box(20, 120, 90, 70, "1", INK, 17, 1.6));
        parts.addAll(box(170, 120, 90, 70, "2", INK, 17, 1.6));
        parts.addAll(box(330, 70, 130, 170, null, INK, 17, 1.6));
        parts.add(text(395, 97, "3", "middle", INK, 17, false));
        for (int i = 0; i < 5; i++) {
            parts.addAll(box(345, 110 + i * 24, 100, 17, null, INK, 17, 1.2));
        }
        int[][] chans = {{530, 40}, {530, 125}, {530, 210}};
        for (int i = 0; i < chans.length; i++) {
            int x = chans[i][0], y = chans[i][1];
            parts.addAll(box(x, y, 90, 60, String.valueOf(4 + i), INK, 17, 1.6));
            parts.addAll(box(690, y + 8, 60, 44, String.valueOf(7 + i), A, 17, 1.6));
            parts.addAll(link(x + 90, y + 30, 688, y + 30, INK, null, 0));
            parts.addAll(link(460, 155, x - 2, y + 30, INK, null, 0));
            parts.addAll(clock(x + 90, y));
        }
        parts.addAll(link(110, 155, 168, 155, INK, null, 0));
        parts.addAll(link(260, 155, 328, 155, INK, null, 0));
        parts.addAll(link(65, 118, 395, 68, A, null, 60));
        parts.addAll(link(430, 68, 575, 38, A, null, 25));
        parts.addAll(clock(460, 70));
        save("th-tool-native-chain.svg", 770, 290, parts);
    }

    /** th-tool eval '1 + 2' on an M-series Mac, ms (2026-12-05), top to bottom: JDK 25, GraalVM 25 as a JVM,
     *  JDK 25 with an AOT cache, the native binary; for scale a native hello world and /bin/echo. */
    static void nativeStartup() {
        int[] ms = {570, 590, 290, 41, 10, 7};
        String[] colors = {INK, INK, A, B, GRID, GRID};
        int x0 = 20, y0 = 20, step = 38;
        double scale = 0.8;
        List<String> parts = new ArrayList<>();
        for (int i = 0; i < ms.length; i++) {
            int y = y0 + i * step;
            parts.add("<rect x=\"" + x0 + "\" y=\"" + y + "\" width=\"" + f1(ms[i] * scale) + "\" height=\"24\" rx=\"3\" style=\"fill:"
                + colors[i] + "\"/>");
            parts.add(text(x0 + ms[i] * scale + 8, y + 18, String.valueOf(ms[i]), "start", INK, 15, false));
        }
        parts.add(seg(x0, y0 - 6, x0, y0 + ms.length * step - 6, INK, 1, null));
        save("th-tool-native-startup.svg", 560, y0 + ms.length * step + 4, parts);
    }

    /** The workflows of core-utils (left) and what they make (right).
     *  Workflows: 1 build, 2 dependabot-merge, 3 os-matrix (with os-test, os-matrix-macos), 4 main-pages, 5 pages,
     *  6 release-internal, 7 release-public. Filled dot: every push (and pull request); hollow dot: by hand.
     *  Right: a /os-matrix/, b /main/, c the release catalog /, d /<version>/ and /latest/ on GitHub Pages,
     *  e the GitHub pre-release, f Maven Central, g th-tool-native (Fig. 1). */
    static void coreUtilsWorkflows() {
        double wx = 50, tx = 430, w = 120, h = 30, step = 44, y0 = 16;
        DoubleUnaryOperator wy = i -> y0 + (i - 1) * step;
        DoubleUnaryOperator mid = y -> y + h / 2;
        List<String> parts = new ArrayList<>();
        for (int i = 1; i <= 7; i++) {
            parts.addAll(box(wx, wy.applyAsDouble(i), w, h, String.valueOf(i), INK, 15, 1.6));
            parts.add(i != 2 ? dot(wx - 18, wy.applyAsDouble(i) + h / 2, INK, 5, i == 6 || i == 7) : "");
        }
        Map<String, Double> ty = new LinkedHashMap<>();
        String[] keys = {"a", "b", "c", "d", "e", "f", "g"};
        double[] rows = {3, 4, 5, 6, 6.9, 7.8, 8.7};
        for (int i = 0; i < keys.length; i++) {
            ty.put(keys[i], y0 + (rows[i] - 1) * step);
        }
        for (String k : keys) {
            parts.addAll(box(tx, ty.get(k), w, h, k, "abcd".contains(k) ? A : INK, 15, 1.6));
        }
        parts.addAll(link(wx + 60, wy.applyAsDouble(1) + h, wx + 60, wy.applyAsDouble(2) - 2, INK, null, 0));
        parts.addAll(link(wx + w, mid.applyAsDouble(wy.applyAsDouble(3)), tx - 2, mid.applyAsDouble(ty.get("a")), INK, null, 0));
        parts.addAll(link(wx + w, mid.applyAsDouble(wy.applyAsDouble(4)), tx - 2, mid.applyAsDouble(ty.get("b")), INK, null, 0));
        parts.addAll(link(wx + w, mid.applyAsDouble(wy.applyAsDouble(5)), tx - 2, mid.applyAsDouble(ty.get("c")), INK, null, 0));
        parts.addAll(link(wx + w, mid.applyAsDouble(wy.applyAsDouble(5)) + 6, tx - 2, mid.applyAsDouble(ty.get("d")), INK, null, 0));
        parts.addAll(link(wx + 30, wy.applyAsDouble(6), wx + 30, wy.applyAsDouble(5) + h + 2, INK, "5 4", 0));
        parts.addAll(link(wx + w, mid.applyAsDouble(wy.applyAsDouble(6)), tx - 2, mid.applyAsDouble(ty.get("e")), INK, null, 0));
        parts.addAll(link(tx, mid.applyAsDouble(ty.get("e")) + 6, wx + w + 2, mid.applyAsDouble(wy.applyAsDouble(7)), INK, "5 4", 0));
        parts.addAll(link(wx + w, mid.applyAsDouble(wy.applyAsDouble(7)) + 6, tx - 2, mid.applyAsDouble(ty.get("f")), INK, null, 0));
        parts.addAll(link(wx + w - 20, wy.applyAsDouble(7) + h, tx - 2, mid.applyAsDouble(ty.get("g")), A, null, -30));
        save("core-utils-workflows.svg", (int) (tx + w + 20), (int) (ty.get("g") + h + 16), parts);
    }

    /** A rounded box, with a number or a letter in the middle. */
    static List<String> box(double x, double y, double w, double h, String label, String color, double size, double width) {
        List<String> out = new ArrayList<>();
        out.add("<rect x=\"" + f1(x) + "\" y=\"" + f1(y) + "\" width=\"" + f1(w) + "\" height=\"" + f1(h) + "\" rx=\"7\" "
            + "style=\"fill:none;stroke:" + color + ";stroke-width:" + n(width) + "\"/>");
        if (label != null) {
            out.add(text(x + w / 2, y + h / 2 + size * 0.35, label, "middle", color, size, false));
        }
        return out;
    }

    /** An arrow from p to q; bend > 0 curves it to the left of the direction of travel. */
    static List<String> link(double px, double py, double qx, double qy, String color, String dash, double bend) {
        String d = dash != null ? ";stroke-dasharray:" + dash : "";
        String path, tip;
        if (bend != 0) {
            double mx = (px + qx) / 2, my = (py + qy) / 2, len = norm(qx - px, qy - py);
            double tx = (qx - px) / len, ty = (qy - py) / len;
            double cx = mx + bend * ty, cy = my + bend * -tx;
            path = "<path d=\"M" + f1(px) + "," + f1(py) + " Q" + f1(cx) + "," + f1(cy) + " " + f1(qx) + "," + f1(qy) + "\" ";
            tip = arrow(cx, cy, qx, qy, color, 10);
        } else {
            path = "<path d=\"M" + f1(px) + "," + f1(py) + " L" + f1(qx) + "," + f1(qy) + "\" ";
            tip = arrow(px, py, qx, qy, color, 10);
        }
        return List.of(path + "style=\"fill:none;stroke:" + color + ";stroke-width:1.6" + d + "\"/>", tip);
    }

    /** The head of an arrow from p to q, at q. */
    static String arrow(double px, double py, double qx, double qy, String color, double size) {
        double len = norm(qx - px, qy - py), dx = (qx - px) / len, dy = (qy - py) / len, nx = -dy, ny = dx;
        double ax = qx - size * dx + size * 0.45 * nx, ay = qy - size * dy + size * 0.45 * ny;
        double bx = qx - size * dx - size * 0.45 * nx, by = qy - size * dy - size * 0.45 * ny;
        return "<polygon points=\"" + f1(qx) + "," + f1(qy) + " " + f1(ax) + "," + f1(ay) + " " + f1(bx) + "," + f1(by)
            + "\" style=\"fill:" + color + "\"/>";
    }

    /** A small clock: this stage also polls on a schedule. */
    static List<String> clock(double cx, double cy) {
        int r = 9;
        return List.of("<circle cx=\"" + f1(cx) + "\" cy=\"" + f1(cy) + "\" r=\"" + r + "\" style=\"fill:var(--fig-bg,#fff);stroke:"
                + B + ";stroke-width:1.6\"/>",
            seg(cx, cy, cx, cy - r * 0.62, B, 1.6, null), seg(cx, cy, cx + r * 0.5, cy, B, 1.6, null));
    }

    // ---- Torricelli point (docs/torricelli.*.md) ----------------------------------------------------------------

    /** A point or a vector of the plane; the operations go component by component, as NumPy's. */
    record V(double x, double y) {
        V plus(V o) { return new V(x + o.x, y + o.y); }
        V minus(V o) { return new V(x - o.x, y - o.y); }
        V times(double k) { return new V(x * k, y * k); }
        V div(double k) { return new V(x / k, y / k); }
        V neg() { return new V(-x, -y); }
        double dot(V o) { return x * o.x + y * o.y; }
        double norm() { return Figures.norm(x, y); }
        double[] xy() { return new double[] {x, y}; }
        static V min(List<V> vs) { return new V(vs.stream().mapToDouble(V::x).min().orElseThrow(), vs.stream().mapToDouble(V::y).min().orElseThrow()); }
        static V max(List<V> vs) { return new V(vs.stream().mapToDouble(V::x).max().orElseThrow(), vs.stream().mapToDouble(V::y).max().orElseThrow()); }
    }

    static V v(double x, double y) {
        return new V(x, y);
    }

    static final V TA = v(130, 330), TB = v(450, 330), TC = v(220, 130);
    static final String ABC = "ABC";

    /** Apex of the equilateral triangle on pq, on the side away from r. */
    static V apex(V p, V q, V r) {
        V m = p.plus(q).div(2), d = q.minus(p);
        V n = new V(-d.y() * Math.sqrt(3) / 2, d.x() * Math.sqrt(3) / 2);
        return m.plus(n).minus(r).norm() > m.minus(n).minus(r).norm() ? m.plus(n) : m.minus(n);
    }

    /** The meeting point of the lines p1p2 and p3p4 (a 2 × 2 system, LU with partial pivoting as LAPACK). */
    static V meet(V p1, V p2, V p3, V p4) {
        V c1 = p2.minus(p1), c2 = p3.minus(p4), rhs = p3.minus(p1);
        double a = c1.x(), b = c2.x(), c = c1.y(), d = c2.y(), e = rhs.x(), f = rhs.y();
        if (Math.abs(c) > Math.abs(a)) {
            double t;
            t = a; a = c; c = t;
            t = b; b = d; d = t;
            t = e; e = f; f = t;
        }
        double l = c / a, s = (f - l * e) / (d - l * b), t = (e - b * s) / a;
        return p1.plus(p2.minus(p1).times(t));
    }

    /** Torricelli point, or the vertex with an angle of 120° or more. */
    static V torricelliOf(V a, V b, V c) {
        V[] p = {a, b, c};
        for (int i = 0; i < 3; i++) {
            V u = p[(i + 1) % 3].minus(p[i]), w = p[(i + 2) % 3].minus(p[i]);
            if (u.dot(w) / (u.norm() * w.norm()) <= -0.5) {
                return p[i];
            }
        }
        return meet(a, apex(b, c, a), b, apex(c, a, b));
    }

    static List<double[]> pts(V... vs) {
        return Arrays.stream(vs).map(V::xy).toList();
    }

    static String seg(V p, V q, String color, Number width, String dash) {
        return seg(p.x(), p.y(), q.x(), q.y(), color, width, dash);
    }

    static String dot(V p, String color, Number r, boolean hollow) {
        return dot(p.x(), p.y(), color, r, hollow);
    }

    static String arrow(V p, V q, String color, double size) {
        return arrow(p.x(), p.y(), q.x(), q.y(), color, size);
    }

    static String label(V p, String s, V awayFrom, String color, double gap) {
        V w = p.minus(awayFrom);
        double len = w.norm();
        w = w.div(len != 0 ? len : 1);
        return text(p.x() + gap * w.x(), p.y() + gap * w.y() + 6, s, "middle", color, 17, true);
    }

    static List<String> angles120(V t, List<V> ps, int r) {
        List<String> out = new ArrayList<>();
        double[] a = ps.stream().mapToDouble(p -> Math.atan2(p.y() - t.y(), p.x() - t.x())).sorted().toArray();
        for (int i = 0; i < 3; i++) {
            double a1 = a[i], a2 = i < 2 ? a[i + 1] : a[0] + 2 * Math.PI;
            out.add("<path d=\"M" + f1(t.x() + r * Math.cos(a1)) + " " + f1(t.y() + r * Math.sin(a1)) + " A" + r + " " + r + " 0 0 1 "
                + f1(t.x() + r * Math.cos(a2)) + " " + f1(t.y() + r * Math.sin(a2)) + "\" style=\"fill:none;stroke:" + B
                + ";stroke-width:1.3\"/>");
            double m = (a1 + a2) / 2;
            out.add(text(t.x() + (r + 24) * Math.cos(m), t.y() + (r + 24) * Math.sin(m) + 5, "120°", "middle", B, 13, false));
        }
        return out;
    }

    /** Tall drawings are centred on a wider canvas, so that at full column width they do not fill the screen. */
    static void saveWide(String name, int w, int h, List<String> parts) {
        double ratio = 1.45;
        if (w < ratio * h) {
            double pad = (ratio * h - w) / 2;
            List<String> wrapped = new ArrayList<>();
            wrapped.add("<g transform=\"translate(" + f1(pad) + ",0)\">");
            wrapped.addAll(parts);
            wrapped.add("</g>");
            parts = wrapped;
            w = (int) (ratio * h);
        }
        save(name, w, h, parts);
    }

    /** Equilateral triangles on the sides, Simpson lines and the Torricelli point with its three 120° angles. */
    static void torricelliConstruction() {
        V a = TA, b = TB, c = TC;
        List<V> ap = List.of(apex(b, c, a), apex(c, a, b), apex(a, b, c));
        V t = meet(a, ap.get(0), b, ap.get(1));
        List<V> all = List.of(a, b, c, ap.get(0), ap.get(1), ap.get(2));
        V lo = V.min(all), hi = V.max(all), shift = v(30, 30).minus(lo);
        a = a.plus(shift); b = b.plus(shift); c = c.plus(shift); t = t.plus(shift);
        ap = ap.stream().map(p -> p.plus(shift)).toList();
        int w = (int) (hi.x() - lo.x() + 60), h = (int) (hi.y() - lo.y() + 60);
        List<V> vs = List.of(a, b, c);
        V[][] sides = {{b, c}, {c, a}, {a, b}};
        List<String> parts = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            parts.add(poly(pts(sides[i][0], sides[i][1], ap.get(i)), A, 1, A, 0.08, null));
        }
        for (int i = 0; i < 3; i++) {
            parts.add(seg(vs.get(i), ap.get(i), A, 1.2, "6 5"));
        }
        parts.add(poly(pts(a, b, c), INK, 2.2, "none", 1.0, null));
        for (V p : vs) {
            parts.add(seg(t, p, B, 3.5, null));
        }
        parts.addAll(angles120(t, vs, 30));
        V g = a.plus(b).plus(c).div(3);
        for (int i = 0; i < 3; i++) {
            parts.add(dot(vs.get(i), INK, 4, false));
            parts.add(label(vs.get(i), ABC.substring(i, i + 1), g, INK, 20));
        }
        String[] primes = {"A′", "B′", "C′"};
        for (int i = 0; i < 3; i++) {
            parts.add(dot(ap.get(i), A, 3.5, false));
            parts.add(label(ap.get(i), primes[i], vs.get(i), A, 20));
        }
        parts.add(dot(t, B, 5, false));
        parts.add(text(t.x() + 14, t.y() + 22, "T", "middle", B, 18, true));
        saveWide("torricelli-construction.svg", w, h, parts);
    }

    /** Why T exists: the circle around ABC′ meets the segment C′C, and T sees AC′ and C′B at 60° each. */
    static void torricelliExistence() {
        V a0 = TA, b0 = TB, c0 = TC, d0 = apex(a0, b0, c0), o0 = a0.plus(b0).plus(d0).div(3);
        double r = o0.minus(a0).norm();
        V lo = V.min(List.of(o0.minus(v(r, r)), c0)), hi = V.max(List.of(o0.plus(v(r, r)), c0)), shift = v(30, 30).minus(lo);
        V a = a0.plus(shift), b = b0.plus(shift), c = c0.plus(shift), d = d0.plus(shift), o = o0.plus(shift);
        V t = meet(a, apex(b, c, a), b, apex(c, a, b));
        int w = (int) (hi.x() - lo.x() + 60), h = (int) (hi.y() - lo.y() + 60);
        List<String> parts = new ArrayList<>();
        parts.add("<circle cx=\"" + f1(o.x()) + "\" cy=\"" + f1(o.y()) + "\" r=\"" + f1(r) + "\" style=\"fill:none;stroke:" + GRID + ";stroke-width:1.5\"/>");
        parts.add("<path d=\"M" + f1(a.x()) + " " + f1(a.y()) + " A" + f1(r) + " " + f1(r) + " 0 0 1 " + f1(b.x()) + " " + f1(b.y())
            + "\" style=\"fill:none;stroke:" + B + ";stroke-width:1.6;stroke-dasharray:5 4\"/>");
        parts.add(poly(pts(a, b, d), A, 1, A, 0.08, null));
        parts.add(poly(pts(a, b, c), INK, 2.2, "none", 1.0, null));
        parts.add(seg(d, c, A, 1.5, "6 5"));
        parts.add(seg(t, a, B, 3, null));
        parts.add(seg(t, b, B, 3, null));
        parts.add(seg(t, c, B, 3, null));
        for (V[] side : new V[][] {{d, a}, {b, d}}) {     // the two angles of 60° at T, clockwise on the screen
            double a1 = Math.atan2(side[0].y() - t.y(), side[0].x() - t.x()), a2 = Math.atan2(side[1].y() - t.y(), side[1].x() - t.x());
            int q = side[0] == d ? 34 : 28;
            parts.add("<path d=\"M" + f1(t.x() + q * Math.cos(a1)) + " " + f1(t.y() + q * Math.sin(a1)) + " A" + q + " " + q + " 0 0 1 "
                + f1(t.x() + q * Math.cos(a2)) + " " + f1(t.y() + q * Math.sin(a2)) + "\" style=\"fill:none;stroke:" + A + ";stroke-width:1.3\"/>");
            double m = (a1 + a2) / 2;
            parts.add(text(t.x() + (q + 18) * Math.cos(m), t.y() + (q + 18) * Math.sin(m) + 5, "60°", "middle", A, 13, false));
        }
        V g = a.plus(b).plus(c).div(3);
        List<V> vs = List.of(a, b, c);
        for (int i = 0; i < 3; i++) {
            parts.add(dot(vs.get(i), INK, 4, false));
            parts.add(label(vs.get(i), ABC.substring(i, i + 1), g, INK, 20));
        }
        parts.add(dot(d, A, 4, false));
        parts.add(label(d, "C′", g, A, 20));
        parts.add(dot(t, B, 5, false));
        parts.add(text(t.x() + 16, t.y() - 10, "T", "middle", B, 18, true));
        saveWide("torricelli-existence.svg", w, h, parts);
    }

    /** Three equal forces at 120° and, beside them, the same vectors head to tail: a closed equilateral triangle. */
    static void torricelliForces() {
        int w = 600, h = 260, len = 100;
        V t = v(150, 140);
        List<V> dirs = new ArrayList<>();
        for (double deg : new double[] {-90, 30, 150}) {
            double rad = deg * (Math.PI / 180);
            dirs.add(v(Math.cos(rad), Math.sin(rad)));
        }
        List<String> parts = new ArrayList<>();
        for (V d : dirs) {
            V e = t.plus(d.times(len));
            parts.add(seg(t, e, B, 3, null));
            parts.add(arrow(t, e, B, 11));
            V at = t.plus(d.times(len + 22)).plus(v(0, 5));
            parts.add(text(at.x(), at.y(), "mg", "middle", B, 15, true));
        }
        parts.addAll(angles120(t, dirs.stream().map(d -> t.plus(d.times(len))).toList(), 26));
        parts.add(dot(t, INK, 4.5, false));
        V p = v(380, 200);
        for (V d : dirs) {
            V q = p.plus(d.times(len));
            parts.add(seg(p, q, A, 3, null));
            parts.add(arrow(p, q, A, 11));
            p = q;
        }
        parts.add(text(430, 245, "Σ = 0", "middle", A, 16, true));
        save("torricelli-forces.svg", w, h, parts);
    }

    /** Lines through A, B, C perpendicular to TA, TB, TC form an equilateral triangle; distances from P to its sides. */
    static void torricelliAreas() {
        V a = TA, b = TB, c = TC;
        V t = meet(a, apex(b, c, a), b, apex(c, a, b));
        List<V[]> lines = new ArrayList<>();
        for (V p : List.of(a, b, c)) {
            V d = p.minus(t).div(p.minus(t).norm());
            lines.add(new V[] {p, v(-d.y(), d.x())});
        }
        int[][] ij = {{0, 1}, {1, 2}, {2, 0}};
        List<V> big = new ArrayList<>();
        for (int[] k : ij) {
            V[] li = lines.get(k[0]), lj = lines.get(k[1]);
            big.add(meet(li[0], li[0].plus(li[1]), lj[0], lj[0].plus(lj[1])));
        }
        V lo = V.min(big), hi = V.max(big), shift = v(30, 30).minus(lo);
        a = a.plus(shift); b = b.plus(shift); c = c.plus(shift); t = t.plus(shift);
        big = big.stream().map(p -> p.plus(shift)).toList();
        int w = (int) (hi.x() - lo.x() + 60), h = (int) (hi.y() - lo.y() + 60);
        V pp = t.plus(v(70, 40));
        List<V> vs = List.of(a, b, c);
        List<String> parts = new ArrayList<>();
        parts.add(poly(pts(big.toArray(V[]::new)), A, 1.5, A, 0.07, null));
        parts.add(poly(pts(a, b, c), INK, 2, "none", 1.0, null));
        for (V p : vs) {
            parts.add(seg(t, p, B, 3, null));
        }
        for (int[] k : ij) {
            V p = big.get(k[0]), q = big.get(k[1]);
            V d = q.minus(p).div(q.minus(p).norm());
            V foot = p.plus(d.times(pp.minus(p).dot(d)));
            parts.add(seg(pp, foot, A, 1.5, "5 4"));
        }
        for (V p : vs) {
            parts.add(seg(pp, p, GRID, 1.2, null));
        }
        for (int i = 0; i < 3; i++) {
            parts.add(dot(vs.get(i), INK, 4, false));
            parts.add(label(vs.get(i), ABC.substring(i, i + 1), t, INK, 18));
        }
        parts.add(dot(t, B, 5, false));
        parts.add(text(t.x() - 18, t.y() - 8, "T", "middle", B, 18, true));
        parts.add(dot(pp, A, 4.5, false));
        parts.add(text(pp.x() + 10, pp.y() + 22, "P", "middle", A, 18, true));
        saveWide("torricelli-areas.svg", w, h, parts);
    }

    /** Rotation by 60° about B: PA + PB + PC becomes the broken line C′P′PC, never shorter than C′C. */
    static void torricelliRotation() {
        V a0 = TA, b0 = TB, c0 = TC;
        java.util.function.BiFunction<V, Integer, V> rot = (x, s) -> {
            V d = x.minus(b0);
            double co = Math.cos(s * Math.PI / 3), sn = Math.sin(s * Math.PI / 3);
            return b0.plus(v(d.x() * co - d.y() * sn, d.x() * sn + d.y() * co));
        };
        int sgn = rot.apply(a0, 1).minus(c0).norm() > rot.apply(a0, -1).minus(c0).norm() ? 1 : -1;
        V a2 = rot.apply(a0, sgn), p = v(300, 290), p2 = rot.apply(p, sgn);
        List<V> all = List.of(a0, b0, c0, a2);
        V lo = V.min(all), hi = V.max(all), shift = v(30, 30).minus(lo);
        V a = a0.plus(shift), b = b0.plus(shift), c = c0.plus(shift);
        a2 = a2.plus(shift); p = p.plus(shift); p2 = p2.plus(shift);
        int w = (int) (hi.x() - lo.x() + 60), h = (int) (hi.y() - lo.y() + 60);
        List<String> parts = new ArrayList<>();
        parts.add(poly(pts(a, b, a2), A, 1, A, 0.07, "5 4"));
        parts.add(poly(pts(a, b, c), INK, 2, "none", 1.0, null));
        parts.add(poly(pts(b, p, p2), A, 1.2, "none", 1.0, null));
        parts.add(seg(a2, c, GRID, 1.5, "4 4"));
        parts.add("<polyline points=\"" + f1(a2.x()) + "," + f1(a2.y()) + " " + f1(p2.x()) + "," + f1(p2.y()) + " " + f1(p.x()) + ","
            + f1(p.y()) + " " + f1(c.x()) + "," + f1(c.y()) + "\" style=\"fill:none;stroke:" + B
            + ";stroke-width:3;stroke-linejoin:round\"/>");
        V g = a.plus(b).plus(c).div(3);
        List<V> vs = List.of(a, b, c);
        for (int i = 0; i < 3; i++) {
            parts.add(dot(vs.get(i), INK, 4, false));
            parts.add(label(vs.get(i), ABC.substring(i, i + 1), g, INK, 20));
        }
        parts.add(dot(a2, A, 4, false));
        parts.add(label(a2, "C′", b, A, 20));
        parts.add(dot(p, B, 4.5, false));
        parts.add(text(p.x() + 10, p.y() + 20, "P", "middle", B, 17, true));
        parts.add(dot(p2, B, 4.5, false));
        parts.add(text(p2.x() - 26, p2.y() + 4, "P′", "middle", B, 17, true));
        saveWide("torricelli-rotation.svg", w, h, parts);
    }

    /** Centres of the outer equilateral triangles form an equilateral triangle; their circles meet at T. */
    static void torricelliNapoleon() {
        V a = TA, b = TB, c = TC;
        V[][] sides = {{b, c}, {c, a}, {a, b}};
        V[] opp = {a, b, c};
        List<V> ap = new ArrayList<>(), cen = new ArrayList<>();
        double[] rad = new double[3];
        for (int i = 0; i < 3; i++) {
            ap.add(apex(sides[i][0], sides[i][1], opp[i]));
            cen.add(sides[i][0].plus(sides[i][1]).plus(ap.get(i)).div(3));
            rad[i] = cen.get(i).minus(sides[i][0]).norm();
        }
        V t = meet(a, ap.get(0), b, ap.get(1));
        List<V> lows = new ArrayList<>(), highs = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            lows.add(cen.get(i).minus(v(rad[i], rad[i])));
            highs.add(cen.get(i).plus(v(rad[i], rad[i])));
        }
        V lo = V.min(lows), hi = V.max(highs), shift = v(20, 20).minus(lo);
        a = a.plus(shift); b = b.plus(shift); c = c.plus(shift); t = t.plus(shift);
        List<V> aps = ap.stream().map(p -> p.plus(shift)).toList(), cens = cen.stream().map(p -> p.plus(shift)).toList();
        int w = (int) (hi.x() - lo.x() + 40), h = (int) (hi.y() - lo.y() + 40);
        List<String> parts = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            parts.add("<circle cx=\"" + f1(cens.get(i).x()) + "\" cy=\"" + f1(cens.get(i).y()) + "\" r=\"" + f1(rad[i])
                + "\" style=\"fill:none;stroke:" + GRID + ";stroke-width:1.3\"/>");
        }
        V[][] sides2 = {{b, c}, {c, a}, {a, b}};
        for (int i = 0; i < 3; i++) {
            parts.add(poly(pts(sides2[i][0], sides2[i][1], aps.get(i)), A, 1, A, 0.06, null));
        }
        parts.add(poly(pts(a, b, c), INK, 2, "none", 1.0, null));
        for (V p : List.of(a, b, c)) {
            parts.add(seg(t, p, B, 2.5, null));
        }
        parts.add(poly(pts(cens.toArray(V[]::new)), A, 2.6, "none", 1.0, null));
        for (V p : cens) {
            parts.add(dot(p, A, 4, false));
        }
        V g = a.plus(b).plus(c).div(3);
        List<V> vs = List.of(a, b, c);
        for (int i = 0; i < 3; i++) {
            parts.add(dot(vs.get(i), INK, 4, false));
            parts.add(label(vs.get(i), ABC.substring(i, i + 1), g, INK, 16));
        }
        parts.add(dot(t, B, 5, false));
        parts.add(text(t.x() - 16, t.y() - 10, "T", "middle", B, 18, true));
        saveWide("torricelli-napoleon.svg", w, h, parts);
    }

    /** The physicist's experiment in 3D: a glass table with three holes, strings tied in a knot P, equal weights below.
     *  The knot is drawn away from its rest point T, so that the lengths r and h of the energy formula can be read off. */
    static void torricelliTable() {
        int w = 660, h = 640;
        Iso p = new Iso(320, 150, 1.0);
        int len = 300, depth = 220, th = 14, legh = 270;
        List<V> holes = List.of(v(70, 150), v(215, 180), v(175, 40));
        V t2 = torricelliOf(holes.get(0), holes.get(1), holes.get(2));
        V k2 = t2.plus(v(-38, 22));                                       // the knot, pulled away from T
        double[] r = holes.stream().mapToDouble(q -> k2.minus(q).norm()).toArray();
        double ell = Arrays.stream(r).max().orElseThrow() + 150;          // the length of one string, in table units
        double[] hang = Arrays.stream(r).map(ri -> ell - ri).toArray();
        List<String> parts = new ArrayList<>();
        for (int[] xy : new int[][] {{14, 14}, {len - 14, 14}, {len - 14, depth - 14}, {14, depth - 14}}) {   // legs
            double[] u = p.at(xy[0], xy[1], -th), d = p.at(xy[0], xy[1], -th - legh);
            String leg = seg(u[0], u[1], d[0], d[1], INK, 5, null);
            parts.add(xy[0] == xy[1] ? leg.replace("stroke-width:5", "stroke-width:4;stroke-opacity:0.3") : leg);
        }
        for (int i = 0; i < 3; i++) {                                     // hanging strings, weights
            V q = holes.get(i);
            double[] u = p.at(q.x(), q.y(), 0), d = p.at(q.x(), q.y(), -hang[i]);
            parts.add(seg(u[0], u[1], d[0], d[1], INK, 1.3, null));
        }
        for (int i = 0; i < 3; i++) {
            V q = holes.get(i);
            double[] c = p.at(q.x(), q.y(), -hang[i] - 16);
            parts.add("<rect x=\"" + f1(c[0] - 13) + "\" y=\"" + f1(c[1] - 16) + "\" width=\"26\" height=\"32\" rx=\"4\" "
                + "style=\"fill:" + A + ";stroke:" + INK + ";stroke-width:1\"/>");
            parts.add(seg(c[0], c[1] + 18, c[0], c[1] + 42, B, 2, null));
            parts.add(arrow(c[0], c[1] + 30, c[0], c[1] + 46, B, 9));
        }
        List<double[]> front = List.of(p.at(0, depth, 0), p.at(len, depth, 0), p.at(len, depth, -th), p.at(0, depth, -th));
        List<double[]> side = List.of(p.at(len, 0, 0), p.at(len, depth, 0), p.at(len, depth, -th), p.at(len, 0, -th));
        List<double[]> top = List.of(p.at(0, 0, 0), p.at(len, 0, 0), p.at(len, depth, 0), p.at(0, depth, 0));
        parts.add(poly(front, INK, 1.2, A, 0.45, null));
        parts.add(poly(side, INK, 1.2, A, 0.55, null));
        parts.add(poly(top, INK, 1.5, A, 0.22, null));
        double[] kn = p.at(k2.x(), k2.y(), 0), rest = p.at(t2.x(), t2.y(), 0);
        V knot = v(kn[0], kn[1]);
        for (V q : holes) {
            double[] c = p.at(q.x(), q.y(), 0);
            parts.add("<ellipse cx=\"" + f1(c[0]) + "\" cy=\"" + f1(c[1]) + "\" rx=\"7\" ry=\"4\" style=\"fill:" + INK + "\"/>");
        }
        for (V q : holes) {
            double[] c = p.at(q.x(), q.y(), 0);
            parts.add(seg(kn[0], kn[1], c[0], c[1], B, 3, null));
        }
        parts.add(dot(rest[0], rest[1], B, 5, true));
        parts.add(dot(kn[0], kn[1], B, 5, false));
        List<Tex> tex = new ArrayList<>();
        int[][] offs = {{-16, -10}, {12, -10}, {12, -10}};
        for (int i = 0; i < 3; i++) {
            double[] c = p.at(holes.get(i).x(), holes.get(i).y(), 0);
            tex.add(tex(c[0] + offs[i][0], c[1] + offs[i][1], ABC.substring(i, i + 1), 19, "middle", INK));
        }
        tex.add(tex(kn[0] - 4, kn[1] + 24, "P", 19, "middle", B));
        tex.add(tex(rest[0] + 16, rest[1] + 20, "T", 19, "middle", B));
        for (int i = 0; i < 3; i++) {                                     // r on the table, along each string
            double[] c = p.at(holes.get(i).x(), holes.get(i).y(), 0);
            V hole = v(c[0], c[1]);
            V m = knot.plus(hole).div(2), d = hole.minus(knot);
            V n = v(d.y(), -d.x()).div(d.norm());
            if (n.y() > 0) {
                n = n.neg();
            }
            tex.add(tex(m.x() + 16 * n.x(), m.y() + 16 * n.y() + 6, "r_" + ABC.charAt(i), 17, "middle", B));
        }
        for (int i = 0; i < 3; i++) {                                     // h under the table, beside each string
            double[] c = p.at(holes.get(i).x(), holes.get(i).y(), -hang[i] * 0.55);
            tex.add(i == 1 ? tex(c[0] + 8, c[1], "h_B", 17, "start", INK) : tex(c[0] - 8, c[1], "h_" + ABC.charAt(i), 17, "end", INK));
        }
        for (int i = 0; i < 3; i++) {
            double[] c = p.at(holes.get(i).x(), holes.get(i).y(), -hang[i] - 16);
            tex.add(tex(c[0], c[1] + 6, "m", 15, "middle", "#fff"));
            tex.add(tex(c[0] + 9, c[1] + 46, "mg", 15, "start", B));
        }
        tex.add(tex(w / 2.0, 36, "h_A = L - r_A, \\quad h_B = L - r_B, \\quad h_C = L - r_C", 19, "middle", INK));
        tex.add(tex(w / 2.0, 76, "U = -mg\\,(h_A + h_B + h_C) = \\mathrm{const} + mg\\,(r_A + r_B + r_C)", 19, "middle", INK));
        parts.addAll(latex(tex));
        save("torricelli-table.svg", w, h, parts);
    }

    /** Top view: the unit vectors of the strings at T add up to zero, and each |PX| is at least its projection. */
    static void torricelliProjection() {
        int w = 640;
        V a = v(70, 250), b = v(360, 262), c = v(215, 40);
        V t = torricelliOf(a, b, c), pp = t.plus(v(62, -58));
        List<String> parts = new ArrayList<>();
        parts.add(poly(pts(a, b, c), GRID, 1, "none", 1.0, "4 4"));
        List<Tex> tex = new ArrayList<>();
        List<V> vs = List.of(a, b, c);
        for (int i = 0; i < 3; i++) {
            V x = vs.get(i);
            V e = x.minus(t).div(x.minus(t).norm());
            V f = t.plus(e.times(pp.minus(t).dot(e)));                     // the foot of the perpendicular from P to TX
            parts.add(seg(t, x, B, 1.5, null));
            if (f.minus(t).dot(e) < 0) {
                parts.add(seg(f, t, GRID, 1.5, "4 4"));
            }
            parts.add(seg(f, x, A, 6, null).replace("stroke-width:6", "stroke-width:6;stroke-opacity:0.25"));
            parts.add(seg(pp, f, INK, 1, "2 3"));
            double l = pp.minus(f).norm();
            V n = pp.minus(f).div(l != 0 ? l : 1);
            V q1 = f.plus(e.times(8)), q2 = f.plus(e.times(8)).plus(n.times(8));
            parts.add("<polyline points=\"" + f1(q1.x()) + "," + f1(q1.y()) + " " + f1(q2.x()) + "," + f1(q2.y()) + " "
                + f1(f.x() + 8 * n.x()) + "," + f1(f.y() + 8 * n.y()) + "\" style=\"fill:none;stroke:" + INK + ";stroke-width:1\"/>");
            parts.add(seg(pp, x, A, 1.6, "6 4"));
            V tip = t.plus(e.times(52));
            parts.add(seg(t, tip.minus(e.times(6)), B, 3, null));
            parts.add(arrow(t, tip, B, 12));
            V side = v(-e.y(), e.x());
            if (side.dot(pp.minus(t)) > 0) {
                side = side.neg();
            }
            V lab = t.plus(e.times(40)).plus(side.times(18));
            tex.add(tex(lab.x(), lab.y() + 6, "\\mathbf{e}_" + ABC.charAt(i), 18, "middle", B));
        }
        V g = a.plus(b).plus(c).div(3);
        for (int i = 0; i < 3; i++) {
            V x = vs.get(i);
            parts.add(dot(x, INK, 4, false));
            V u = x.minus(g).div(x.minus(g).norm());
            tex.add(tex(x.x() + 20 * u.x(), x.y() + 20 * u.y() + 7, ABC.substring(i, i + 1), 19, "middle", INK));
        }
        parts.add(dot(t, B, 5, false));
        parts.add(dot(pp, A, 5, false));
        tex.add(tex(t.x() - 6, t.y() + 26, "T", 19, "middle", B));
        tex.add(tex(pp.x() + 14, pp.y() - 8, "P", 19, "middle", A));
        int y0 = 320;
        tex.add(tex(w / 2.0, y0, "|PA| \\ge \\mathbf{e}_A\\cdot(A - P), \\quad |PB| \\ge \\mathbf{e}_B\\cdot(B - P), \\quad "
            + "|PC| \\ge \\mathbf{e}_C\\cdot(C - P)", 18, "middle", INK));
        tex.add(tex(w / 2.0, y0 + 40, "\\mathbf{e}_A + \\mathbf{e}_B + \\mathbf{e}_C = \\mathbf{0}", 18, "middle", B));
        tex.add(tex(w / 2.0, y0 + 80, "|PA| + |PB| + |PC| \\;\\ge\\; \\mathbf{e}_A\\cdot(A - T) + \\mathbf{e}_B\\cdot(B - T) + "
            + "\\mathbf{e}_C\\cdot(C - T)", 18, "middle", INK));
        tex.add(tex(w / 2.0, y0 + 120, "= |TA| + |TB| + |TC|", 18, "middle", INK));
        parts.addAll(latex(tex));
        saveWide("torricelli-projection.svg", w, y0 + 140, parts);
    }

    /** Three rollers at A, B, C, one elastic band wound round them and threaded through a small ring at T. */
    static void torricelliPulleys() {
        V a = v(90, 300), b = v(470, 300), c = v(230, 60);
        V t = torricelliOf(a, b, c);
        int r = 22;
        List<V> vs = List.of(a, b, c);
        List<String> parts = new ArrayList<>();
        for (V x : vs) {
            V d = x.minus(t).div(x.minus(t).norm()), n = v(-d.y(), d.x());
            V p1 = x.plus(n.times(r)), p2 = x.minus(n.times(r)), q1 = t.plus(n.times(5)), q2 = t.minus(n.times(5));
            parts.add(seg(q1, p1, B, 2.4, null));
            parts.add(seg(q2, p2, B, 2.4, null));
            V far = x.plus(d.times(r));
            V u = p1.minus(x), w = far.minus(x);
            int sw = u.x() * w.y() - u.y() * w.x() > 0 ? 1 : 0;
            parts.add("<path d=\"M" + f1(p1.x()) + " " + f1(p1.y()) + " A" + r + " " + r + " 0 0 " + sw + " " + f1(far.x()) + " "
                + f1(far.y()) + " A" + r + " " + r + " 0 0 " + sw + " " + f1(p2.x()) + " " + f1(p2.y()) + "\" style=\"fill:none;stroke:"
                + B + ";stroke-width:2.4\"/>");
        }
        V g = a.plus(b).plus(c).div(3);
        for (int i = 0; i < 3; i++) {
            V x = vs.get(i);
            parts.add("<circle cx=\"" + f1(x.x()) + "\" cy=\"" + f1(x.y()) + "\" r=\"" + (r - 2) + "\" style=\"fill:" + A
                + ";fill-opacity:.18;stroke:" + INK + ";stroke-width:1.5\"/>");
            parts.add(dot(x, INK, 3, false));
            parts.add(label(x, ABC.substring(i, i + 1), g, INK, 40));
        }
        parts.add("<circle cx=\"" + f1(t.x()) + "\" cy=\"" + f1(t.y()) + "\" r=\"9\" style=\"fill:none;stroke:" + INK + ";stroke-width:3\"/>");
        parts.add(text(t.x() - 26, t.y() + 6, "T", "middle", INK, 18, true));
        parts.addAll(angles120(t, vs, 34));
        save("torricelli-pulleys.svg", 560, 370, parts);
    }

    /** An angle of 120° or more at C: no inner point sees the sides at 120°, the best network is CA + CB. */
    static void torricelliObtuse() {
        V a = v(40, 220), b = v(500, 220), c = v(300, 130);
        List<String> parts = new ArrayList<>();
        parts.add(poly(pts(a, b, c), INK, 2, "none", 1.0, null));
        parts.add(seg(a, b, GRID, 1.2, "5 4"));
        parts.add(seg(c, a, B, 3.5, null));
        parts.add(seg(c, b, B, 3.5, null));
        V u = a.minus(c), w = b.minus(c);
        double a1 = Math.atan2(u.y(), u.x()), a2 = Math.atan2(w.y(), w.x());
        int r = 30;
        parts.add("<path d=\"M" + f1(c.x() + r * Math.cos(a1)) + " " + f1(c.y() + r * Math.sin(a1)) + " A" + r + " " + r + " 0 0 0 "
            + f1(c.x() + r * Math.cos(a2)) + " " + f1(c.y() + r * Math.sin(a2)) + "\" style=\"fill:none;stroke:" + B + ";stroke-width:1.3\"/>");
        double ang = Math.acos(u.dot(w) / u.norm() / w.norm()) * (180 / Math.PI);
        parts.add(text(c.x() - 4, c.y() + 54, fixed(ang, 0) + "° ≥ 120°", "middle", B, 14, false));
        V g = a.plus(b).plus(c).div(3);
        List<V> vs = List.of(a, b, c);
        for (int i = 0; i < 3; i++) {
            parts.add(dot(vs.get(i), INK, 4, false));
            parts.add(label(vs.get(i), ABC.substring(i, i + 1), g, INK, 18));
        }
        parts.add(text(c.x() + 14, c.y() - 14, "= T", "start", B, 16, true));
        save("torricelli-obtuse.svg", 540, 260, parts);
    }

    /** The centroid G, the incentre I, the orthocentre H and the circumcentre O. */
    static Map<String, V> centers(V a, V b, V c) {
        double la = b.minus(c).norm(), lb = c.minus(a).norm(), lc = a.minus(b).norm();
        V g = a.plus(b).plus(c).div(3);
        V i = a.times(la).plus(b.times(lb)).plus(c.times(lc)).div(la + lb + lc);
        double d = 2 * (a.x() * (b.y() - c.y()) + b.x() * (c.y() - a.y()) + c.x() * (a.y() - b.y()));
        double sa = a.dot(a), sb = b.dot(b), sc = c.dot(c);
        V o = v(sa * (b.y() - c.y()) + sb * (c.y() - a.y()) + sc * (a.y() - b.y()),
            sa * (c.x() - b.x()) + sb * (a.x() - c.x()) + sc * (b.x() - a.x())).div(d);
        V h = a.plus(b).plus(c).minus(o.times(2));
        Map<String, V> out = new LinkedHashMap<>();
        out.put("G", g);
        out.put("I", i);
        out.put("H", h);
        out.put("O", o);
        return out;
    }

    /** The mark of a centre: G a dot, I a narrow rhombus, H a square, O a cross. No mark may look like a letter: a ring
     *  at I would read as the letter O, which is the name of another centre. */
    static String centerMark(String name, V p, double r) {
        return switch (name) {
            case "G" -> dot(p, A, r, false);
            case "I" -> poly(pts(p.plus(v(0, -1.75 * r)), p.plus(v(1.05 * r, 0)), p.plus(v(0, 1.75 * r)), p.plus(v(-1.05 * r, 0))),
                A, 1, A, 1.0, null);
            case "H" -> "<rect x=\"" + f1(p.x() - r) + "\" y=\"" + f1(p.y() - r) + "\" width=\"" + f1(2 * r) + "\" height=\""
                + f1(2 * r) + "\" style=\"fill:" + A + "\"/>";
            default -> seg(p.plus(v(-r, -r)), p.plus(v(r, r)), A, 0.55 * r, null)
                + seg(p.plus(v(-r, r)), p.plus(v(r, -r)), A, 0.55 * r, null);
        };
    }

    /** The incircle with the centre I of a triangle whose base is horizontal, at the height base. */
    static String incircle(V i, double base) {
        return "<circle cx=\"" + f1(i.x()) + "\" cy=\"" + f1(i.y()) + "\" r=\"" + f1(base - i.y())
            + "\" style=\"fill:" + A + ";fill-opacity:0.08;stroke:" + A + ";stroke-opacity:0.6;stroke-width:1.3\"/>";
    }

    /** Torricelli point among the classical centres: a big scalene obtuse triangle with the letters,
     *  under it an isosceles and an equilateral one, each with its incircle. In the equilateral triangle all five points are one: only T is drawn. */
    static void torricelliCenters() {
        int w = 640, base = 328, bottom = 608;
        double k1 = 1.8, k2 = 1.15;
        V a = v(50, base), b = a.plus(v(300, 0).times(k1)), c = a.plus(v(75, -100).times(k1)), t = torricelliOf(a, b, c);
        Map<String, V> cs = centers(a, b, c);
        List<String> parts = new ArrayList<>();
        parts.add(incircle(cs.get("I"), base));
        parts.add(seg(cs.get("H"), cs.get("O"), INK, 1.2, "6 5"));
        parts.add(poly(pts(a, b, c), INK, 2.4, "none", 1.0, null));
        for (V x : List.of(a, b, c)) {
            parts.add(seg(t, x, B, 2.2, null));
        }
        cs.forEach((name, p) -> parts.add(centerMark(name, p, 6)));
        parts.add(dot(t, B, 7.5, false));
        V g = cs.get("G"), i = cs.get("I"), h = cs.get("H"), o = cs.get("O");
        parts.addAll(latex(List.of(
            tex(t.x() + 12, t.y() - 6, "T", 27, "start", B),
            tex(i.x() - 14, i.y() + 9, "I", 27, "end", A),
            tex(g.x() - 4, g.y() + 27, "G", 27, "end", A),
            tex(h.x() + 15, h.y() + 9, "H", 27, "start", A),
            tex(o.x() + 15, o.y() + 9, "O", 27, "start", A),
            tex(a.x() - 9, a.y() + 8, "A", 23, "end", INK),
            tex(b.x() + 9, b.y() + 8, "B", 23, "start", INK),
            tex(c.x() - 10, c.y() - 4, "C", 23, "end", INK))));

        V a2 = v(65, bottom), b2 = a2.plus(v(140, 0).times(k2)), c2 = a2.plus(v(70, -210).times(k2)), t2 = torricelliOf(a2, b2, c2);
        parts.add(incircle(centers(a2, b2, c2).get("I"), bottom));
        parts.add(seg(c2.x(), c2.y() - 12, c2.x(), bottom + 12, INK, 1, "4 4"));
        parts.add(poly(pts(a2, b2, c2), INK, 2, "none", 1.0, null));
        for (V x : List.of(a2, b2, c2)) {
            parts.add(seg(t2, x, B, 1.8, null));
        }
        centers(a2, b2, c2).forEach((name, p) -> parts.add(centerMark(name, p, 3.4)));
        parts.add(dot(t2, B, 4.3, false));

        V a3 = v(371, bottom), b3 = a3.plus(v(190, 0).times(k2)), c3 = a3.plus(v(95, -95 * Math.sqrt(3)).times(k2));
        V t3 = torricelliOf(a3, b3, c3);
        parts.add(incircle(t3, bottom));
        parts.add(poly(pts(a3, b3, c3), INK, 2, "none", 1.0, null));
        for (V x : List.of(a3, b3, c3)) {
            parts.add(seg(t3, x, B, 1.8, null));
        }
        parts.add(dot(t3, B, 5.5, false));
        save("torricelli-centers.svg", w, bottom + 16, parts);
    }

    /** Four networks for the corners of a square: three sides, the cross, and the two Steiner trees. */
    static void torricelliSquare() {
        int s = 150, gap = 40, y0 = 25;
        double h = s / (2 * Math.sqrt(3));
        String[] labels = {"3", "2√2", "1 + √3", "1 + √3"};
        List<String> parts = new ArrayList<>();
        for (int k = 0; k < 4; k++) {
            int x0 = 20 + k * (s + gap);
            List<V> q = List.of(v(x0, y0 + s), v(x0 + s, y0 + s), v(x0 + s, y0), v(x0, y0));
            V c = q.get(0).plus(q.get(2)).div(2);
            parts.add(poly(pts(q.toArray(V[]::new)), GRID, 1, "none", 1, "4 4"));
            List<V[]> edges = new ArrayList<>();
            V s1 = null, s2 = null;
            if (k == 0) {
                edges = List.of(new V[] {q.get(0), q.get(1)}, new V[] {q.get(1), q.get(2)}, new V[] {q.get(2), q.get(3)});
            } else if (k == 1) {
                for (V x : q) {
                    edges.add(new V[] {c, x});
                }
            } else {
                if (k == 2) {
                    s1 = v(x0 + h, c.y());
                    s2 = v(x0 + s - h, c.y());
                    edges = List.of(new V[] {s1, q.get(0)}, new V[] {s1, q.get(3)}, new V[] {s1, s2}, new V[] {s2, q.get(1)}, new V[] {s2, q.get(2)});
                } else {
                    s1 = v(c.x(), y0 + s - h);
                    s2 = v(c.x(), y0 + h);
                    edges = List.of(new V[] {s1, q.get(0)}, new V[] {s1, q.get(1)}, new V[] {s1, s2}, new V[] {s2, q.get(2)}, new V[] {s2, q.get(3)});
                }
            }
            String col = k >= 2 ? B : INK;
            for (V[] e : edges) {
                parts.add(seg(e[0], e[1], col, 3, null));
            }
            for (V x : q) {
                parts.add(dot(x, INK, 4, false));
            }
            if (k >= 2) {
                parts.add(dot(s1, B, 4, false));
                parts.add(dot(s2, B, 4, false));
            }
            parts.add(text(x0 + s / 2.0, y0 + s + 30, labels[k], "middle", col, 16, false));
        }
        save("torricelli-square.svg", 20 + 4 * s + 3 * gap + 20, y0 + s + 45, parts);
    }

    // ---- Chebyshev polynomials (docs/chebyshev.*.md) --------------------------------------------------------------

    /** Equally spaced points on a half circle and their shadows on the diameter: the Chebyshev nodes. */
    static void chebyshevNodes() {
        int w = 640, h = 300, cx = 320, cy = 250, r = 230, n = 12;
        StringBuilder arc = new StringBuilder();
        for (double t : linspace(0, Math.PI, 121)) {
            arc.append(arc.isEmpty() ? "" : " ").append(f1(cx + r * Math.cos(t))).append(',').append(f1(cy - r * Math.sin(t)));
        }
        List<String> parts = new ArrayList<>(List.of(
            "<polyline points=\"" + arc + "\" style=\"fill:none;stroke:" + INK + ";stroke-width:1.5\"/>",
            seg(cx - r - 20, cy, cx + r + 20, cy, INK, 1, null)));
        for (int i = 0; i < n; i++) {
            double t = (2 * i + 1) * Math.PI / (2 * n);
            double x = cx + r * Math.cos(t), y = cy - r * Math.sin(t);
            parts.add(seg(x, y, x, cy, GRID, 1, "4 4"));
            parts.add(dot(x, y, INK, 3, true));
            parts.add(dot(x, cy, A, 4.2, false));
        }
        parts.add(text(cx - r, cy + 24, "−1", "middle", INK, 15, false));
        parts.add(text(cx, cy + 24, "0", "middle", INK, 15, false));
        parts.add(text(cx + r, cy + 24, "1", "middle", INK, 15, false));
        parts.add(text(cx + r + 30, cy + 5, "x", "start", INK, 15, true));
        save("chebyshev-nodes.svg", w, h, parts);
    }

    /** f(x) = x on [-1, 1] and the sum of the first 20 terms of its Fourier series. */
    static void gibbs() {
        Plot p = new Plot(50, 15, 550, 290, -1, 1, -1.35, 1.35);
        double[] x = linspace(-1, 1, 1201), s = new double[x.length];
        for (int k = 1; k <= 20; k++) {
            double c = 2 * (k % 2 == 1 ? 1 : -1) / (k * Math.PI);
            for (int i = 0; i < x.length; i++) {
                s[i] += c * Math.sin(k * Math.PI * x[i]);
            }
        }
        List<String> parts = new ArrayList<>(p.frame(new double[] {-1, -0.5, 0, 0.5, 1}, new double[] {-1, 0, 1}, "x",
            Figures::num, Figures::num));
        parts.add(seg(p.px(-1), p.py(1.179), p.px(1), p.py(1.179), B, 1, "5 4"));
        parts.add(seg(p.px(-1), p.py(-1.179), p.px(1), p.py(-1.179), B, 1, "5 4"));
        parts.add(text(p.px(-1) + 8, p.py(1.179) - 6, "1.179", "start", B, 15, false));
        parts.add(p.line(x, x, INK, 1.3));
        parts.add(p.line(x, s, A, 2));
        save("gibbs.svg", 640, 340, parts);
    }

    /** Size of the Chebyshev coefficients of exp(x) and of Runge's function, on a log scale. */
    static void chebyshevDecay() {
        Plot p = Plot.log(62, 15, 530, 290, 0, 60, 1e-16, 10);
        List<String> parts = new ArrayList<>(p.frame(new double[] {0, 10, 20, 30, 40, 50, 60},
            new double[] {1, 1e-4, 1e-8, 1e-12, 1e-16}, "k", Figures::num, e -> pow10((int) e)));
        double[] ke = new double[17], ce = new double[17];
        for (int k = 0; k <= 16; k++) {
            ke[k] = k;
            ce[k] = k == 0 ? besselI(0, 1) : 2 * besselI(k, 1);
        }
        double[] cr = chebInterpolate(t -> 1 / (1 + 25 * t * t), 200);
        double[] kr = new double[31], crk = new double[31];
        for (int i = 0; i < 31; i++) {
            kr[i] = 2 * i;
            crk[i] = Math.abs(cr[2 * i]);
        }
        double rho = 0.2 + Math.sqrt(1.04);
        parts.add(p.line(new double[] {0, 60}, new double[] {1, Math.pow(rho, -60.0)}, INK, 1, "5 4"));
        parts.add(p.line(ke, ce, A, 1.2));
        parts.addAll(p.dots(ke, ce, A, 3.2, false));
        parts.addAll(p.dots(kr, crk, B, 3, false));
        parts.add(text(p.px(13.5), p.py(1e-9), "eˣ", "start", A, 18, true));
        parts.add(text(p.px(36), p.py(2e-2), "1/(1 + 25x²)", "start", B, 18, true));
        save("chebyshev-decay.svg", 640, 340, parts);
    }

    // ---- The fast Fourier transform (docs/fft.*.md) ---------------------------------------------------------------

    /** A noisy signal (top) and the size of its DFT coefficients (bottom): two tones stand out. The noise is NumPy's
     *  default_rng(1), as in the article's listing, so the figure shows the numbers its caption quotes. */
    static void fftSpectrum() {
        int fs = 1000, size = 1000;
        NumpyRng rng = new NumpyRng(1);
        double[] t = new double[size], x = new double[size];
        for (int i = 0; i < size; i++) {
            t[i] = i / (double) fs;
            x[i] = Math.sin(2 * Math.PI * 50 * t[i]) + 0.5 * Math.sin(2 * Math.PI * 120 * t[i]) + rng.normal(0, 1);
        }
        double[][] X = dft(x, new double[size], false);
        Plot top = new Plot(50, 12, 550, 130, 0, 0.25, -4, 4);
        List<String> parts = new ArrayList<>(top.frame(new double[] {0, 0.05, 0.1, 0.15, 0.2, 0.25},
            new double[] {-3, 0, 3}, "s", v -> fixed(v, 2), Figures::num));
        parts.add(top.line(Arrays.copyOf(t, 251), Arrays.copyOf(x, 251), INK, 1.1));
        Plot bot = new Plot(50, 195, 550, 130, 0, 250, 0, 1.2);
        parts.addAll(bot.frame(new double[] {0, 50, 100, 120, 150, 200, 250}, new double[] {0, 0.5, 1}, "Hz",
            v -> String.valueOf((long) v), Figures::num));
        for (int k = 0; k < 251; k++) {
            double f = k * 1.0, a = 2 * Math.hypot(X[0][k], X[1][k]) / size;
            parts.add(seg(bot.px(f), bot.py(0), bot.px(f), bot.py(a), A, 1.6, null));
        }
        save("fft-spectrum.svg", 640, 360, parts);
    }

    /** Coefficients of a smooth signal that does not return to its starting value: DFT and DCT. */
    static void dctVsDft() {
        int n = 64;
        double[] x = new double[n];
        for (int i = 0; i < n; i++) {
            x[i] = Math.exp(i / (double) n);
        }
        double[][] X = dft(x, new double[n], false);
        double[] c = dct2(x), k = new double[31], xf = new double[31], xc = new double[31];
        double[] l1 = new double[31], l2 = new double[31];
        for (int i = 0; i < 31; i++) {
            int kk = i + 1;
            k[i] = kk;
            xf[i] = Math.hypot(X[0][kk], X[1][kk]) / n;
            xc[i] = Math.abs(c[kk]) / (2 * n);
            l1[i] = 0.27 / kk;
            l2[i] = 0.17 / (kk * kk);
        }
        Plot p = Plot.log(62, 15, 530, 290, 0, 32, 1e-4, 1);
        List<String> parts = new ArrayList<>(p.frame(new double[] {1, 4, 8, 12, 16, 20, 24, 28, 31},
            new double[] {1, 1e-1, 1e-2, 1e-3, 1e-4}, "k", Figures::num, e -> pow10((int) e)));
        parts.add(p.line(k, l1, B, 1, "5 4"));
        parts.add(p.line(k, l2, A, 1, "5 4"));
        parts.addAll(p.dots(k, xf, B, 3.2, false));
        parts.addAll(p.dots(k, xc, A, 3.2, false));
        parts.add(text(p.px(24), p.py(2.2e-2), "DFT", "start", B, 18, false));
        parts.add(text(p.px(24), p.py(1.1e-3), "DCT", "start", A, 18, false));
        save("dct-vs-dft.svg", 640, 340, parts);
    }

    /** Σₘ e^(-π s (n + mN)² / N) for m = -reach..reach: the bell of width s, wrapped around N points. */
    static double[] wrappedBell(double[] t, double s, int nPts, int reach, double shift) {
        double[] out = new double[t.length];
        for (int m = -reach; m <= reach; m++) {
            for (int i = 0; i < t.length; i++) {
                double u = t[i] - shift + m * nPts;
                out[i] += Math.exp(-Math.PI * s * (u * u) / nPts);
            }
        }
        return out;
    }

    /** A narrow bell (s = 4), its DFT (a wide bell, s = 1/4), and the bell that is its own DFT (s = 1). */
    static void fftGaussians() {
        int nPts = 64;
        double[] n = new double[nPts];
        for (int i = 0; i < nPts; i++) {
            n[i] = i - nPts / 2;
        }
        double[] narrow = wrappedBell(n, 4.0, nPts, 6, 0), wrapped = new double[nPts];
        for (int i = 0; i < nPts; i++) {
            wrapped[Math.floorMod(i - nPts / 2, nPts)] = narrow[i];
        }
        double[][] W = dft(wrapped, new double[nPts], false);
        double[] wide = new double[nPts];
        for (int i = 0; i < nPts; i++) {
            wide[i] = W[0][Math.floorMod(i - nPts / 2, nPts)] / Math.sqrt(nPts);
        }
        Plot p = new Plot(50, 15, 550, 290, -32, 32, 0, 1.08);
        List<String> parts = new ArrayList<>(p.frame(new double[] {-32, -16, 0, 16, 32}, new double[] {0, 0.5, 1}, "n",
            v -> String.valueOf((long) v), Figures::num));
        parts.add(p.line(n, wrappedBell(n, 1.0, nPts, 6, 0), INK, 1.4, "5 4"));
        parts.add(p.line(n, wide, B, 1.6));
        parts.addAll(p.dots(n, wide, B, 2.2, false));
        parts.add(p.line(n, narrow, A, 1.6));
        parts.addAll(p.dots(n, narrow, A, 2.2, false));
        parts.add(text(p.px(3.5), p.py(0.93), "s = 4", "start", A, 18, true));
        parts.add(text(p.px(13), p.py(0.37), "s = ¼", "start", B, 18, true));
        parts.add(text(p.px(-15.5), p.py(0.72), "s = 1", "end", INK, 18, true));
        save("fft-gaussians.svg", 640, 340, parts);
    }

    /** N = 16 on [0, 2π): the bell and its DFT coincide (top); the bell moved to π gets alternating signs (bottom). */
    static void fftBell16() {
        int nPts = 16;
        double[] n = new double[nPts], x = new double[nPts];
        for (int i = 0; i < nPts; i++) {
            n[i] = i;
            x[i] = 2 * Math.PI * i / nPts;
        }
        double[] g = wrappedBell(n, 1, nPts, 3, 0);
        double[] fine = linspace(0, 2 * Math.PI, 401), t = new double[fine.length];
        for (int i = 0; i < fine.length; i++) {
            t[i] = fine[i] * nPts / (2 * Math.PI);
        }
        double[] curve = wrappedBell(t, 1, nPts, 3, 0);
        double[] ticks = {0, Math.PI / 2, Math.PI, 3 * Math.PI / 2, 2 * Math.PI};
        String[] labels = {"0", "π/2", "π", "3π/2", "2π"};
        DoubleFunctionToString fmt = v -> labels[(int) Math.rint(v / (Math.PI / 2))];
        Plot top = new Plot(50, 12, 550, 130, 0, 2 * Math.PI, 0, 1.1);
        List<String> parts = new ArrayList<>(top.frame(ticks, new double[] {0, 0.5, 1}, "x", fmt, Figures::num));
        double[] G = dft(g, new double[nPts], false)[0].clone();
        for (int i = 0; i < nPts; i++) {
            G[i] /= Math.sqrt(nPts);
        }
        parts.add(top.line(fine, curve, GRID, 1.2));
        parts.addAll(top.dots(x, G, B, 6, true));
        parts.addAll(top.dots(x, g, A, 3, false));
        double[] moved = new double[nPts];
        for (int i = 0; i < nPts; i++) {
            moved[i] = g[Math.floorMod(i - nPts / 2, nPts)];
        }
        double[] H = dft(moved, new double[nPts], false)[0].clone();
        for (int i = 0; i < nPts; i++) {
            H[i] /= Math.sqrt(nPts);
        }
        Plot bot = new Plot(50, 195, 550, 130, 0, 2 * Math.PI, -1.1, 1.1);
        parts.addAll(bot.frame(ticks, new double[] {-1, 0, 1}, "x", fmt, Figures::num));
        parts.add(bot.line(fine, wrappedBell(t, 1, nPts, 3, nPts / 2.0), GRID, 1.2));
        for (int i = 0; i < nPts; i++) {
            parts.add(seg(bot.px(x[i]), bot.py(0), bot.px(x[i]), bot.py(H[i]), B, 1.4, null));
        }
        parts.addAll(bot.dots(x, H, B, 6, true));
        parts.addAll(bot.dots(x, moved, A, 3, false));
        save("fft-bell-16.svg", 640, 360, parts);
    }

    /** The sum of ten dice, computed by multiplying spectra, against the bell with the same mean and variance. */
    static void fftDice() {
        int d = 10, nPts = 64;
        double[] die = new double[nPts];
        for (int i = 1; i <= 6; i++) {
            die[i] = 1 / 6.0;
        }
        double[][] F = dft(die, new double[nPts], false);
        double[] re = new double[nPts], im = new double[nPts];
        for (int i = 0; i < nPts; i++) {                     // F^d by repeated multiplication
            double a = 1, b = 0;
            for (int j = 0; j < d; j++) {
                double na = a * F[0][i] - b * F[1][i], nb = a * F[1][i] + b * F[0][i];
                a = na;
                b = nb;
            }
            re[i] = a;
            im[i] = b;
        }
        double[] pSum = dft(re, im, true)[0];
        double mean = 3.5 * d, var = d * 35 / 12.0;
        double[] fine = linspace(10, 60, 501), bell = new double[fine.length];
        for (int i = 0; i < fine.length; i++) {
            bell[i] = Math.exp(-(fine[i] - mean) * (fine[i] - mean) / (2 * var)) / Math.sqrt(2 * Math.PI * var);
        }
        Plot p = new Plot(62, 15, 530, 290, 10, 60, 0, 0.08);
        List<String> parts = new ArrayList<>(p.frame(new double[] {10, 20, 30, 35, 40, 50, 60},
            new double[] {0, 0.02, 0.04, 0.06, 0.08}, "k", v -> String.valueOf((long) v), v -> fixed(v, 2)));
        double half = 0.36 * (p.px(1) - p.px(0));
        for (int k = 10; k <= 60; k++) {
            parts.add("<rect x=\"" + f1(p.px(k) - half) + "\" y=\"" + f1(p.py(pSum[k])) + "\" width=\"" + f1(2 * half)
                + "\" height=\"" + f1(p.py(0) - p.py(pSum[k])) + "\" style=\"fill:" + A + ";opacity:0.75\"/>");
        }
        parts.add(p.line(fine, bell, B, 2));
        save("fft-dice.svg", 640, 340, parts);
    }

    // ---- How many dots does it take to draw the Earth? (docs/sampling.*.md) ------------------------------------------

    static double samplingSignal(double t) {
        return 0.6 * Math.sin(2 * Math.PI * 0.13 * t + 0.4) + 0.35 * Math.cos(2 * Math.PI * 0.31 * t);
    }

    /** sin(πu)/(πu), 1 at u = 0 (as NumPy's sinc). */
    static double sinc(double u) {
        double y = Math.PI * (u == 0 ? 1.0e-20 : u);
        return Math.sin(y) / y;
    }

    /** Seven samples of a band-limited signal, one sin(x)/x hump per sample, and their sum through every sample. */
    static void samplingHumps() {
        double[] t = linspace(-4.5, 4.5, 901), total = new double[t.length], ns = new double[7], ys = new double[7];
        Plot p = new Plot(50, 15, 550, 290, -4.5, 4.5, -1.0, 1.0);
        List<String> parts = new ArrayList<>(p.frame(new double[] {-4, -3, -2, -1, 0, 1, 2, 3, 4},
            new double[] {-1, -0.5, 0, 0.5, 1}, "t/Δ", v -> String.valueOf((long) v), Figures::num));
        for (int k = -3; k <= 3; k++) {
            double[] hump = new double[t.length];
            for (int i = 0; i < t.length; i++) {
                hump[i] = samplingSignal(k) * sinc(t[i] - k);
            }
            parts.add(p.line(t, hump, A, 1, "4 3"));
        }
        for (int k = -3; k <= 3; k++) {
            for (int i = 0; i < t.length; i++) {
                total[i] += samplingSignal(k) * sinc(t[i] - k);
            }
            ns[k + 3] = k;
            ys[k + 3] = samplingSignal(k);
        }
        parts.add(p.line(t, total, INK, 2.2));
        parts.addAll(p.dots(ns, ys, B, 4, false));
        save("sampling-humps.svg", 640, 340, parts);
    }

    /** Copies of a round spectrum in two equal squares: on a square lattice (left) and packed hexagonally (right). */
    static void samplingLattices() {
        int r = 24, w = 640, h = 300, box = 260;
        List<String> parts = new ArrayList<>();
        int[] oxs = {30, 350};
        for (int k = 0; k < 2; k++) {
            int ox = oxs[k];
            boolean hexa = k == 1;
            parts.add("<clipPath id=\"lat" + k + "\"><rect x=\"" + ox + "\" y=\"20\" width=\"" + box + "\" height=\"" + box
                + "\"/></clipPath>");
            StringBuilder g = new StringBuilder();
            for (int i = -6; i < 9; i++) {
                for (int j = -2; j < 9; j++) {
                    double x = ox + r + (i + (hexa ? 0.5 * j : 0)) * 2 * r;
                    double y = 20 + r + j * (hexa ? Math.sqrt(3) : 2) * r;
                    if (ox - r <= x && x <= ox + box + r && 20 - r <= y && y <= 20 + box + r) {
                        g.append("<circle cx=\"").append(f1(x)).append("\" cy=\"").append(f1(y)).append("\" r=\"").append(r)
                            .append("\" style=\"fill:").append(A).append(";fill-opacity:.12;stroke:").append(A)
                            .append(";stroke-width:1.4\"/>").append(dot(x, y, INK, 2.2, false));
                    }
                }
            }
            parts.add("<g clip-path=\"url(#lat" + k + ")\">" + g + "</g>");
            parts.add("<rect x=\"" + ox + "\" y=\"20\" width=\"" + box + "\" height=\"" + box + "\" style=\"fill:none;stroke:"
                + INK + ";stroke-width:1.2\"/>");
        }
        save("sampling-lattices.svg", w, h, parts);
    }

    static final int GLOBE_X = 320, GLOBE_Y = 170, GLOBE_R = 150;
    static final double TILT = Math.toRadians(20);

    /** A point of the unit sphere on the tilted globe: screen x, screen y, depth (≤ 0 on the front half). */
    static double[] globe(double theta, double phi) {
        double x = Math.sin(theta) * Math.cos(phi), y = Math.sin(theta) * Math.sin(phi), z = Math.cos(theta);
        double y2 = y * Math.cos(TILT) - z * Math.sin(TILT), z2 = y * Math.sin(TILT) + z * Math.cos(TILT);
        return new double[] {GLOBE_X + GLOBE_R * x, GLOBE_Y - GLOBE_R * z2, y2};
    }

    /** The front parts of a curve on the globe, as polylines. */
    static List<String> globeCurve(List<double[]> pts) {
        List<String> out = new ArrayList<>();
        List<String> run = new ArrayList<>();
        for (double[] q : pts) {
            if (q[2] <= 0) {
                run.add(f1(q[0]) + "," + f1(q[1]));
            } else if (!run.isEmpty()) {
                if (run.size() > 1) {
                    out.add(globePolyline(run));
                }
                run = new ArrayList<>();
            }
        }
        if (run.size() > 1) {
            out.add(globePolyline(run));
        }
        return out;
    }

    static String globePolyline(List<String> run) {
        return "<polyline points=\"" + String.join(" ", run) + "\" style=\"fill:none;stroke:" + GRID + ";stroke-width:1.2\"/>";
    }

    static String globeOutline() {
        return "<circle cx=\"" + GLOBE_X + "\" cy=\"" + GLOBE_Y + "\" r=\"" + GLOBE_R + "\" style=\"fill:none;stroke:" + INK
            + ";stroke-width:1.5\"/>";
    }

    /** A globe with L = 8 Gauss-Legendre latitudes and 2L - 1 = 15 meridians: the 120 sampling points. */
    static void samplingSphere() {
        int l = 8;
        double[] z = legendreNodes(l), thetas = new double[l], phis = new double[2 * l - 1];
        for (int i = 0; i < l; i++) {
            thetas[i] = Math.acos(z[i]);
        }
        for (int i = 0; i < phis.length; i++) {
            phis[i] = 2 * Math.PI * i / (2 * l - 1);
        }
        List<String> parts = new ArrayList<>(List.of(globeOutline()));
        for (double th : thetas) {
            List<double[]> pts = new ArrayList<>();
            for (double ph : linspace(0, 2 * Math.PI, 241)) {
                pts.add(globe(th, ph));
            }
            parts.addAll(globeCurve(pts));
        }
        for (double ph : phis) {
            List<double[]> pts = new ArrayList<>();
            for (double th : linspace(0, Math.PI, 121)) {
                pts.add(globe(th, ph));
            }
            parts.addAll(globeCurve(pts));
        }
        for (double th : thetas) {
            for (double ph : phis) {
                double[] q = globe(th, ph);
                if (q[2] <= 0) {
                    parts.add(dot(q[0], q[1], A, 3.4, false));
                }
            }
        }
        save("sampling-sphere.svg", 640, 340, parts);
    }

    /** The same globe with 120 points thrown uniformly at random (NumPy's default_rng(5)): no crowding at the poles,
     *  but gaps and clusters. */
    static void samplingRandom() {
        NumpyRng rng = new NumpyRng(5);
        double[] theta = new double[120], phi = new double[120];
        for (int i = 0; i < 120; i++) {
            theta[i] = Math.acos(rng.uniform(-1, 1));
        }
        for (int i = 0; i < 120; i++) {
            phi[i] = rng.uniform(0, 2 * Math.PI);
        }
        List<String> parts = new ArrayList<>(List.of(globeOutline()));
        for (int i = 0; i < 120; i++) {
            double[] q = globe(theta[i], phi[i]);
            if (q[2] <= 0) {
                parts.add(dot(q[0], q[1], B, 3.4, false));
            }
        }
        save("sampling-random.svg", 640, 340, parts);
    }

    // ---- The home page -------------------------------------------------------------------------------------------

    /** Prints the small drawings beside the article titles on the home page (pasted into docs/icons/chebyshev.svg and
     *  docs/icons/fft.svg by hand). */
    static void homeGlyphs() {
        double[] x = linspace(-1, 1, 81);
        StringBuilder pts = new StringBuilder();
        for (double v : x) {
            double t7 = chebT(7, v);
            pts.append(pts.isEmpty() ? "" : " ").append(f1(6 + (v + 1) * 54)).append(',').append(f1(34 - 26 * t7));
        }
        System.out.println("chebyshev glyph points: " + pts);
        int[] heights = {8, 14, 52, 16, 10, 9, 30, 11, 8, 7, 6, 6, 5, 5, 4, 4};
        StringBuilder bars = new StringBuilder();
        for (int i = 0; i < heights.length; i++) {
            bars.append(i > 0 ? " " : "").append("M").append(9 + 7 * i).append(" 62V").append(62 - heights[i]);
        }
        System.out.println("fft glyph bars: " + bars);
    }

    // ---- Shaded surfaces ----------------------------------------------------------------------------------------

    /** The CSS of CuSurface paths, every rule under the class scope (the SVG is drawn into the page, its <style>
     *  holds for the whole page). Fixed colours, a light porcelain blue: the bell stays opaque in every skin. */
    static String surfaceStyle(String scope, int frames, double seconds) {
        StringBuilder css = new StringBuilder("<style>");
        for (int k = 0; k < 12; k++) {
            String c = mix(0.12 + 0.6 * k / 11);
            css.append('.').append(scope).append(" .cu-s").append(k).append("{fill:").append(c).append(";stroke:").append(c)
                .append(";stroke-width:.6;stroke-linejoin:round}");
        }
        css.append('.').append(scope).append(" .cu-ln{fill:none;stroke:#1d3a66;stroke-opacity:.85;stroke-width:1;")
            .append("stroke-linejoin:round;stroke-linecap:round}");
        if (frames > 0) {
            double step = seconds / frames;
            css.append('.').append(scope).append(" .cu-f{opacity:0;animation:").append(scope).append("-turn ").append(g(seconds))
                .append("s step-end infinite}.").append(scope).append(" .cu-f0{opacity:1}@keyframes ").append(scope)
                .append("-turn{0%{opacity:1}").append(g(100.0 / frames)).append("%{opacity:0}100%{opacity:0}}");
            for (int i = 1; i < frames; i++) {
                css.append('.').append(scope).append(" .cu-f").append(i).append("{animation-delay:").append(g(i * step)).append("s}");
            }
            css.append("@media (prefers-reduced-motion: reduce){.").append(scope).append(" .cu-f{animation:none}.").append(scope)
                .append(" .cu-f0{opacity:1}}");
        }
        return css.append("</style>").toString();
    }

    /** White mixed with the site's blue #1456b8 in the share t. */
    static String mix(double t) {
        StringBuilder sb = new StringBuilder("#");
        for (int b : new int[] {0x14, 0x56, 0xb8}) {
            sb.append(String.format("%02x", (int) Math.rint(255 + (b - 255) * t)));
        }
        return sb.toString();
    }

    static String oneLine(String svg) {
        return svg.replace('\n', ' ').strip();
    }

    // ---- Formulas -----------------------------------------------------------------------------------------------

    /** A formula: x, baseline y, LaTeX, size in px, anchor (start|middle|end), colour. */
    record Tex(double x, double y, String latex, double size, String anchor, String color) {}

    static Tex tex(double x, double y, String latex, double size, String anchor, String color) {
        return new Tex(x, y, latex, size, anchor, color);
    }

    /** Formulas as SVG paths: no fonts, the same in every viewer. The position is rounded to 0.1 px first. */
    static List<String> latex(List<Tex> items) {
        List<String> out = new ArrayList<>();
        for (Tex t : items) {
            String paths = LaTeX.of(t.latex()).size(t.size())
                .paths(Double.parseDouble(f1(t.x())), Double.parseDouble(f1(t.y())), t.anchor());
            out.add("<g style=\"fill:" + t.color() + "\">" + paths + "</g>");
        }
        return out;
    }

    // ---- Plots and primitives -----------------------------------------------------------------------------------

    /** A rectangular plotting area inside the SVG, with linear axes. */
    /** A rectangular plotting area inside the SVG, with linear x and linear or log₁₀ y (for a log axis, yMin and
     *  yMax are the exponents; use {@link #log}). */
    record Plot(double x0, double y0, double w, double h, double xMin, double xMax, double yMin, double yMax, boolean ylog) {
        Plot(double x0, double y0, double w, double h, double xMin, double xMax, double yMin, double yMax) {
            this(x0, y0, w, h, xMin, xMax, yMin, yMax, false);
        }

        static Plot log(double x0, double y0, double w, double h, double xMin, double xMax, double yMin, double yMax) {
            return new Plot(x0, y0, w, h, xMin, xMax, Math.log10(yMin), Math.log10(yMax), true);
        }

        double px(double x) {
            return x0 + (x - xMin) / (xMax - xMin) * w;
        }

        double py(double y) {
            double v = ylog ? Math.log10(y) : y;
            return y0 + h - (v - yMin) / (yMax - yMin) * h;
        }

        /** Grid lines at the y ticks, marks at the x ticks, the axes; on a log axis yfmt gets the exponent. */
        List<String> frame(double[] xticks, double[] yticks, String xlabel, DoubleFunctionToString xfmt,
                           DoubleFunctionToString yfmt) {
            List<String> out = new ArrayList<>();
            for (double t : yticks) {
                double y = py(t);
                out.add(seg(x0, y, x0 + w, y, GRID, 1, null));
                out.add(text(x0 - 8, y + 5, yfmt.apply(ylog ? Math.rint(Math.log10(t)) : t), "end", INK, 15, false));
            }
            for (double t : xticks) {
                double x = px(t);
                out.add(seg(x, y0 + h, x, y0 + h + 5, INK, 1, null));
                out.add(text(x, y0 + h + 22, xfmt.apply(t), "middle", INK, 15, false));
            }
            out.add(seg(x0, y0 + h, x0 + w, y0 + h, INK, 1, null));
            out.add(seg(x0, y0, x0, y0 + h, INK, 1, null));
            if (xlabel != null) {
                out.add(text(x0 + w + 14, y0 + h + 5, xlabel, "start", INK, 15, true));
            }
            return out;
        }

        String line(double[] xs, double[] ys, String color, double width) {
            return line(xs, ys, color, width, null);
        }

        String line(double[] xs, double[] ys, String color, double width, String dash) {
            StringBuilder pts = new StringBuilder();
            for (int i = 0; i < xs.length; i++) {
                pts.append(i > 0 ? " " : "").append(f1(px(xs[i]))).append(',').append(f1(py(ys[i])));
            }
            return "<polyline points=\"" + pts + "\" style=\"fill:none;stroke:" + color + ";stroke-width:" + n(width)
                + ";stroke-linejoin:round" + (dash != null ? ";stroke-dasharray:" + dash : "") + "\"/>";
        }

        List<String> dots(double[] xs, double[] ys, String color, Number r, boolean hollow) {
            List<String> out = new ArrayList<>();
            for (int i = 0; i < xs.length; i++) {
                out.add(dot(px(xs[i]), py(ys[i]), color, r, hollow));
            }
            return out;
        }
    }

    interface DoubleFunctionToString {
        String apply(double v);
    }

    static String text(double x, double y, String s, String anchor, String color, double size, boolean italic) {
        return "<text x=\"" + f1(x) + "\" y=\"" + f1(y) + "\" text-anchor=\"" + anchor + "\" style=\"fill:" + color
            + ";font-size:" + n(size) + "px" + (italic ? ";font-style:italic" : "") + "\">" + s + "</text>";
    }

    static String seg(double x1, double y1, double x2, double y2, String color, Number width, String dash) {
        return "<line x1=\"" + f1(x1) + "\" y1=\"" + f1(y1) + "\" x2=\"" + f1(x2) + "\" y2=\"" + f1(y2) + "\" style=\"stroke:"
            + color + ";stroke-width:" + py(width) + (dash != null ? ";stroke-dasharray:" + dash : "") + "\"/>";
    }

    static String dot(double x, double y, String color, Number r, boolean hollow) {
        return "<circle cx=\"" + f1(x) + "\" cy=\"" + f1(y) + "\" r=\"" + py(r) + "\" style=\"fill:" + (hollow ? "none" : color)
            + ";stroke:" + color + ";stroke-width:1.5\"/>";
    }

    static String poly(List<double[]> pts, String stroke, Number width, String fill, Number opacity, String dash) {
        StringBuilder p = new StringBuilder();
        for (double[] q : pts) {
            p.append(p.isEmpty() ? "" : " ").append(f1(q[0])).append(',').append(f1(q[1]));
        }
        return "<polygon points=\"" + p + "\" style=\"fill:" + fill + ";fill-opacity:" + py(opacity) + ";stroke:" + stroke
            + ";stroke-width:" + py(width) + ";stroke-linejoin:round" + (dash != null ? ";stroke-dasharray:" + dash : "") + "\"/>";
    }

    static void save(String name, int w, int h, List<String> parts) {
        String svg = "<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 " + w + " " + h + "\" width=\"" + w
            + "\" height=\"" + h + "\" font-family=\"system-ui, sans-serif\">\n" + String.join("\n", parts) + "\n</svg>\n";
        try {
            Files.writeString(OUT.resolve(name), svg, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
        System.out.println("wrote docs/figures/" + name);
    }

    // ---- Numbers ------------------------------------------------------------------------------------------------

    /** A number with one decimal and no trailing zeros: 1, -0.5, 1.2. */
    static String num(double v) {
        String s = f1(v);
        s = s.replaceAll("0+$", "");
        return s.endsWith(".") ? s.substring(0, s.length() - 1) : s;
    }

    /** The discrete Fourier transform, term by term ({re, im}); inverse: e^(+i…) and divided by N. */
    static double[][] dft(double[] re, double[] im, boolean inverse) {
        int n = re.length;
        double[] cos = new double[n], sin = new double[n], outRe = new double[n], outIm = new double[n];
        for (int j = 0; j < n; j++) {
            cos[j] = Math.cos(2 * Math.PI * j / n);
            sin[j] = Math.sin(2 * Math.PI * j / n) * (inverse ? 1 : -1);
        }
        for (int k = 0; k < n; k++) {
            double sr = 0, si = 0;
            for (int j = 0; j < n; j++) {
                int w = (int) ((long) k * j % n);
                sr += re[j] * cos[w] - im[j] * sin[w];
                si += re[j] * sin[w] + im[j] * cos[w];
            }
            outRe[k] = inverse ? sr / n : sr;
            outIm[k] = inverse ? si / n : si;
        }
        return new double[][] {outRe, outIm};
    }

    /** The DCT-II without normalisation (as SciPy's dct): y_k = 2 Σ x_n cos(π k (2n + 1) / 2N). */
    static double[] dct2(double[] x) {
        int n = x.length;
        double[] y = new double[n];
        for (int k = 0; k < n; k++) {
            double s = 0;
            for (int j = 0; j < n; j++) {
                s += x[j] * Math.cos(Math.PI * k * (2 * j + 1) / (2 * n));
            }
            y[k] = 2 * s;
        }
        return y;
    }

    /** The modified Bessel function I_k(x), by its series Σ (x/2)^(2m+k) / (m! (m+k)!). */
    static double besselI(int k, double x) {
        double term = 1;
        for (int i = 1; i <= k; i++) {
            term *= x / 2 / i;
        }
        double sum = 0;
        for (int m = 0; term > 1e-300 && m < 200; m++) {
            sum += term;
            term *= (x / 2) * (x / 2) / ((m + 1.0) * (m + 1 + k));
        }
        return sum;
    }

    /** The Chebyshev polynomial T_k(x), by its recurrence. */
    static double chebT(int k, double x) {
        double a = 1, b = x;
        if (k == 0) {
            return a;
        }
        for (int i = 2; i <= k; i++) {
            double c = 2 * x * b - a;
            a = b;
            b = c;
        }
        return b;
    }

    /** Chebyshev coefficients of the polynomial of degree deg through f at the Chebyshev points of the first kind
     *  (as NumPy's chebinterpolate). */
    static double[] chebInterpolate(DoubleUnaryOperator f, int deg) {
        int order = deg + 1;
        double[] x = new double[order], y = new double[order], c = new double[order];
        for (int i = 0; i < order; i++) {
            x[i] = Math.sin(0.5 * Math.PI / order * (-order + 1 + 2 * i));
            y[i] = f.applyAsDouble(x[i]);
        }
        for (int i = 0; i < order; i++) {
            double tPrev = 1, t = x[i];
            c[0] += y[i];
            if (deg >= 1) {
                c[1] += t * y[i];
            }
            for (int k = 2; k <= deg; k++) {
                double tNext = 2 * x[i] * t - tPrev;
                tPrev = t;
                t = tNext;
                c[k] += t * y[i];
            }
        }
        c[0] /= order;
        for (int k = 1; k < order; k++) {
            c[k] /= 0.5 * order;
        }
        return c;
    }

    /** The nodes of n-point Gauss-Legendre quadrature, in increasing order: Newton's method on P_n. */
    static double[] legendreNodes(int n) {
        double[] x = new double[n];
        for (int i = 0; i < n; i++) {
            double z = Math.cos(Math.PI * (i + 0.75) / (n + 0.5));
            for (int it = 0; it < 100; it++) {
                double p0 = 1, p1 = z;
                for (int k = 2; k <= n; k++) {
                    double p2 = ((2 * k - 1) * z * p1 - (k - 1) * p0) / k;
                    p0 = p1;
                    p1 = p2;
                }
                double dp = n * (z * p1 - p0) / (z * z - 1), dz = p1 / dp;
                z -= dz;
                if (Math.abs(dz) < 1e-16) {
                    break;
                }
            }
            x[n - 1 - i] = z;
        }
        for (int i = 0; i < n / 2; i++) {                    // symmetric, as NumPy's leggauss
            double s = (x[n - 1 - i] - x[i]) / 2;
            x[i] = -s;
            x[n - 1 - i] = s;
        }
        return x;
    }

    /** num points from start to stop, the last one exactly stop (as NumPy's linspace). */
    static double[] linspace(double start, double stop, int num) {
        double step = (stop - start) / (num - 1);
        double[] out = new double[num];
        for (int i = 0; i < num; i++) {
            out[i] = i * step + start;
        }
        out[num - 1] = stop;
        return out;
    }

    /** The length of a vector, as NumPy's norm: √(x² + y²) without the scaling of Math.hypot. */
    static double norm(double x, double y) {
        return Math.sqrt(x * x + y * y);
    }

    /** log₂, exact at the powers of two. */
    static double log2(double v) {
        long k = (long) v;
        return k == v && k > 0 && Long.bitCount(k) == 1 ? Long.numberOfTrailingZeros(k) : Math.log(v) / Math.log(2);
    }

    /** 1, 10¹, 10², ... as on a logarithmic axis. */
    static String pow10(int e) {
        if (e == 0) {
            return "1";
        }
        StringBuilder sb = new StringBuilder("10");
        for (char c : String.valueOf(e).toCharArray()) {
            sb.append("⁻⁰¹²³⁴⁵⁶⁷⁸⁹".charAt(c == '-' ? 0 : c - '0' + 1));
        }
        return sb.toString();
    }

    /** One decimal, rounded half to even on the exact binary value (as Python's format "{:.1f}"). */
    static String f1(double v) {
        return fixed(v, 1);
    }

    static String fixed(double v, int digits) {
        String s = new BigDecimal(v).setScale(digits, RoundingMode.HALF_EVEN).toPlainString();
        return v < 0 && new BigDecimal(s).signum() == 0 ? "-" + s : s;
    }

    /** A number as Python prints it: an Integer as 1, a Double as 1.0 or 1.5 (the figures keep Python's int and float). */
    static String py(Number v) {
        return v instanceof Double d ? String.valueOf(d) : String.valueOf(v.longValue());
    }

    /** The shortest form of a number, without a trailing ".0": 1, 1.5, 0.16. */
    static String n(double v) {
        return v == Math.rint(v) && Math.abs(v) < 1e15 ? String.valueOf((long) v) : String.valueOf(v);
    }

    /** Six significant digits without trailing zeros (as Python's format "{:g}" for moderate numbers). */
    static String g(double v) {
        return new BigDecimal(v).round(new MathContext(6, RoundingMode.HALF_EVEN)).stripTrailingZeros().toPlainString();
    }

    /** NumPy's default_rng(seed) (SeedSequence, PCG64, uniform, the ziggurat normal), so the figures whose articles quote
     *  NumPy's seeded numbers show exactly those numbers. The ziggurat tables are computed here in double precision;
     *  NumPy's agree with them to about twelve digits. */
    static final class NumpyRng {
        static final BigInteger MASK128 = BigInteger.ONE.shiftLeft(128).subtract(BigInteger.ONE);
        static final BigInteger MULT = new BigInteger("2360ED051FC65DA44385DF649FCCF645", 16);
        BigInteger state, inc;

        NumpyRng(long seed) {
            int[] pool = new int[4];
            int[] hc = {0x43b0d7e5};
            int[] entropy = {(int) seed};
            for (int i = 0; i < 4; i++) {
                pool[i] = hashmix(i < entropy.length ? entropy[i] : 0, hc);
            }
            for (int src = 0; src < 4; src++) {
                for (int dst = 0; dst < 4; dst++) {
                    if (src != dst) {
                        pool[dst] = mix(pool[dst], hashmix(pool[src], hc));
                    }
                }
            }
            int hb = 0x8b51f9dd;
            int[] words = new int[8];
            for (int i = 0; i < 8; i++) {
                int v = pool[i % 4];
                v ^= hb;
                hb *= 0x58f38ded;
                v *= hb;
                v ^= v >>> 16;
                words[i] = v;
            }
            BigInteger[] val = new BigInteger[4];
            for (int k = 0; k < 4; k++) {
                val[k] = BigInteger.valueOf(Integer.toUnsignedLong(words[2 * k]))
                    .or(BigInteger.valueOf(Integer.toUnsignedLong(words[2 * k + 1])).shiftLeft(32));
            }
            BigInteger initState = val[0].shiftLeft(64).or(val[1]), initSeq = val[2].shiftLeft(64).or(val[3]);
            state = BigInteger.ZERO;
            inc = initSeq.shiftLeft(1).or(BigInteger.ONE).and(MASK128);
            step();
            state = state.add(initState).and(MASK128);
            step();
        }

        static int hashmix(int value, int[] hc) {
            value ^= hc[0];
            hc[0] *= 0x931e8875;
            value *= hc[0];
            value ^= value >>> 16;
            return value;
        }

        static int mix(int x, int y) {
            int r = 0xca01f9dd * x - 0x4973f715 * y;
            return r ^ (r >>> 16);
        }

        void step() {
            state = state.multiply(MULT).add(inc).and(MASK128);
        }

        long next64() {
            step();
            long hi = state.shiftRight(64).longValue(), lo = state.longValue();
            int rot = state.shiftRight(122).intValue();
            return Long.rotateRight(hi ^ lo, rot);
        }

        double nextDouble() {
            return (next64() >>> 11) * (1.0 / 9007199254740992.0);
        }

        double uniform(double low, double high) {
            return low + (high - low) * nextDouble();
        }

        // The ziggurat of Marsaglia and Tsang with 256 strips, as in NumPy's random_standard_normal.
        static final double R = 3.6541528853610088, V = 0.00492867323399, M = 4503599627370496.0;   // 2^52
        static final long[] KI = new long[256];
        static final double[] WI = new double[256], FI = new double[256];

        static {
            double dn = R, tn = dn, q = V / Math.exp(-0.5 * dn * dn);
            KI[0] = (long) ((dn / q) * M);
            KI[1] = 0;
            WI[0] = q / M;
            WI[255] = dn / M;
            FI[0] = 1.0;
            FI[255] = Math.exp(-0.5 * dn * dn);
            for (int i = 254; i >= 1; i--) {
                dn = Math.sqrt(-2.0 * Math.log(V / dn + Math.exp(-0.5 * dn * dn)));
                KI[i + 1] = (long) ((dn / tn) * M);
                tn = dn;
                FI[i] = Math.exp(-0.5 * dn * dn);
                WI[i] = dn / M;
            }
        }

        double standardNormal() {
            while (true) {
                long r = next64();
                int idx = (int) (r & 0xff);
                r >>>= 8;
                long sign = r & 1;
                long rabs = (r >>> 1) & 0x000fffffffffffffL;
                double x = rabs * WI[idx];
                if (sign == 1) {
                    x = -x;
                }
                if (rabs < KI[idx]) {
                    return x;
                }
                if (idx == 0) {
                    while (true) {
                        double xx = -(1 / R) * Math.log1p(-nextDouble());
                        double yy = -Math.log1p(-nextDouble());
                        if (yy + yy > xx * xx) {
                            return ((rabs >>> 8) & 1) == 1 ? -(R + xx) : R + xx;
                        }
                    }
                }
                if ((FI[idx - 1] - FI[idx]) * nextDouble() + FI[idx] < Math.exp(-0.5 * x * x)) {
                    return x;
                }
            }
        }

        double normal(double loc, double scale) {
            return loc + scale * standardNormal();
        }
    }
}
