// Draws the figures of the articles as SVG files in docs/figures/, with core-utils (https://github.com/krm-demo/core-utils):
// formulas become SVG paths laid out like LaTeX (LaTeX), bells become shaded surfaces (CuSurface).
//
//   usage:  java -cp "$TH_TOOL_HOME/lib/*" scripts/Figures.java [name ...]     (from the repository root)
//           no names: every figure; a name: one figure, e.g. gauss-bell
//
// The SVG files are committed; the site build does not run this. Colours are CSS variables with fallbacks
// (var(--fig-a, #1456b8)): on GitHub the fallbacks are used, on the site scripts/Article.java draws the SVG into the
// page and the current skin supplies the colours. Figures carry no words, only numbers and symbols, so one file
// serves every language; the caption is in the article. The figures not yet moved here are drawn by
// scripts/make-figures.py.
import java.io.IOException;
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
        figures.put("crud-benchmark-threads", Figures::crudThreads);
        figures.put("th-tool-native-chain", Figures::nativeChain);
        figures.put("th-tool-native-startup", Figures::nativeStartup);
        figures.put("core-utils-workflows", Figures::coreUtilsWorkflows);
        List<String> names = args.length > 0 ? Arrays.asList(args) : List.copyOf(figures.keySet());
        for (String name : names) {
            Runnable r = figures.get(name);
            if (r == null) {
                throw new IllegalArgumentException("no figure " + name + "; known: " + figures.keySet());
            }
            r.run();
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

    /** The volume under the bell e^(-(x² + y²)/2), two ways: a slice x = const (left) and a cylindrical shell (right). */
    static void gaussBell() {
        double s = 34.0, hz = 130.0;
        DoubleBinaryOperator f = (x, y) -> hz * Math.exp(-(x * x + y * y) / 2);
        double x0 = 0.6;
        double[] ys = linspace(-3, 3, 61);
        List<Piece> slice = new ArrayList<>();
        for (int i = 0; i + 1 < ys.length; i++) {
            double a = ys[i], b = ys[i + 1];
            slice.add(new Piece(x0 + (a + b) / 2 + 0.01, new double[][] {{x0, a, 0}, {x0, b, 0},
                {x0, b, f.applyAsDouble(x0, b)}, {x0, a, f.applyAsDouble(x0, a)}}, B, B, 0.55, 1.2));
        }
        double r0 = 1.1;
        double[] ts = linspace(0, 2 * Math.PI, 73);
        double h0 = hz * Math.exp(-r0 * r0 / 2);
        List<Piece> shell = new ArrayList<>();
        for (int i = 0; i + 1 < ts.length; i++) {
            double a = ts[i], b = ts[i + 1];
            double ca = Math.cos(a), sa = Math.sin(a), cb = Math.cos(b), sb = Math.sin(b);
            shell.add(new Piece(r0 * (ca + sa + cb + sb) / 2 + 0.01, new double[][] {{r0 * ca, r0 * sa, 0},
                {r0 * cb, r0 * sb, 0}, {r0 * cb, r0 * sb, h0}, {r0 * ca, r0 * sa, h0}}, B, B, 0.45, 1.2));
        }
        Iso p1 = new Iso(220, 150, s), p2 = new Iso(660, 150, s);
        List<String> parts = new ArrayList<>(bellPanel(p1, slice));
        parts.addAll(bellPanel(p2, shell));
        List<Tex> tex = new ArrayList<>(List.of(
            tex(220, 312, "I^2 = \\int_{-\\infty}^{\\infty} \\Big(\\int_{-\\infty}^{\\infty} e^{-(x^2+y^2)/2}\\,dy\\Big)\\,dx = I \\cdot I",
                21, "middle", INK),
            tex(660, 312, "\\int_0^{\\infty} 2\\pi r \\cdot e^{-r^2/2}\\,dr = 2\\pi", 21, "middle", INK)));
        double[] a = p1.at(x0, 3, 0);
        tex.add(tex(a[0] - 10, a[1] + 10, "x = \\mathrm{const}", 19, "end", B));
        double[] c = p2.at(0, 0, 0), b = p2.at(r0 / Math.sqrt(2), -r0 / Math.sqrt(2), 0);
        parts.add(seg(c[0], c[1], b[0], b[1], B, 1.6, null));
        tex.add(tex(b[0] + 10, b[1] + 7, "r", 21, "start", B));
        parts.addAll(latex(tex));
        save("gauss-bell.svg", 880, 335, parts);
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
    // Run 47753846452 of krm-demo/ai-benchmarks (2026-12-07), a table of 10 000 orders, ops/s by threads K
    // (each target up to its own most: Aurora PostgreSQL 128, MongoDB Atlas 100, DynamoDB 256).

    static final double[] CRUD_K = {1, 4, 16, 64};
    static final double[] CRUD_DDB_UPDATE = {16.4, 65.4, 261.5, 1022.7, 3882.3};
    static final double[] CRUD_PG_UPDATE = {16.9, 65.8, 266.2, 845.8, 1424.5};
    static final double[] CRUD_PG_NEWEST = {8.5, 19.2, 24.6, 25.9, 26.5};
    static final double[] CRUD_ATLAS_UPDATE = {16.8, 67.1, 257.7, 898.0, 1280.9};
    static final double[] CRUD_ATLAS_NEWEST = {6.6, 19.8, 26.9, 38.4, 38.2};

    /** ops/s against threads, both axes logarithmic: the dotted line is K times one thread (Little's law), DynamoDB
     *  update (b) follows it to 256, Aurora PostgreSQL (a) and MongoDB Atlas (ink) updates bend after 64, their query
     *  over the whole table (dashed, hollow) stays flat. */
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
            new Series(new double[] {1, 256}, new double[] {16.4, 16.4 * 256}, INK, "2 6", false, false),
            new Series(withLast(CRUD_K, 256), CRUD_DDB_UPDATE, B, null, false, true),
            new Series(withLast(CRUD_K, 128), CRUD_PG_UPDATE, A, null, false, true),
            new Series(withLast(CRUD_K, 100), CRUD_ATLAS_UPDATE, INK, null, false, true),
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
    record Plot(double x0, double y0, double w, double h, double xMin, double xMax, double yMin, double yMax) {
        double px(double x) {
            return x0 + (x - xMin) / (xMax - xMin) * w;
        }

        double py(double y) {
            return y0 + h - (y - yMin) / (yMax - yMin) * h;
        }

        List<String> frame(double[] xticks, double[] yticks, String xlabel, DoubleFunctionToString xfmt,
                           DoubleFunctionToString yfmt) {
            List<String> out = new ArrayList<>();
            for (double t : yticks) {
                double y = py(t);
                out.add(seg(x0, y, x0 + w, y, GRID, 1, null));
                out.add(text(x0 - 8, y + 5, yfmt.apply(t), "end", INK, 15, false));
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
            StringBuilder pts = new StringBuilder();
            for (int i = 0; i < xs.length; i++) {
                pts.append(i > 0 ? " " : "").append(f1(px(xs[i]))).append(',').append(f1(py(ys[i])));
            }
            return "<polyline points=\"" + pts + "\" style=\"fill:none;stroke:" + color + ";stroke-width:" + n(width)
                + ";stroke-linejoin:round\"/>";
        }
    }

    interface DoubleFunctionToString {
        String apply(double v);
    }

    static String text(double x, double y, String s, String anchor, String color, double size, boolean italic) {
        return "<text x=\"" + f1(x) + "\" y=\"" + f1(y) + "\" text-anchor=\"" + anchor + "\" style=\"fill:" + color
            + ";font-size:" + n(size) + "px" + (italic ? ";font-style:italic" : "") + "\">" + s + "</text>";
    }

    static String seg(double x1, double y1, double x2, double y2, String color, double width, String dash) {
        return "<line x1=\"" + f1(x1) + "\" y1=\"" + f1(y1) + "\" x2=\"" + f1(x2) + "\" y2=\"" + f1(y2) + "\" style=\"stroke:"
            + color + ";stroke-width:" + n(width) + (dash != null ? ";stroke-dasharray:" + dash : "") + "\"/>";
    }

    static String dot(double x, double y, String color, double r, boolean hollow) {
        return "<circle cx=\"" + f1(x) + "\" cy=\"" + f1(y) + "\" r=\"" + n(r) + "\" style=\"fill:" + (hollow ? "none" : color)
            + ";stroke:" + color + ";stroke-width:1.5\"/>";
    }

    static String poly(List<double[]> pts, String stroke, double width, String fill, double opacity, String dash) {
        StringBuilder p = new StringBuilder();
        for (double[] q : pts) {
            p.append(p.isEmpty() ? "" : " ").append(f1(q[0])).append(',').append(f1(q[1]));
        }
        return "<polygon points=\"" + p + "\" style=\"fill:" + fill + ";fill-opacity:" + n(opacity) + ";stroke:" + stroke
            + ";stroke-width:" + n(width) + ";stroke-linejoin:round" + (dash != null ? ";stroke-dasharray:" + dash : "") + "\"/>";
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

    /** The shortest form of a number, without a trailing ".0": 1, 1.5, 0.16. */
    static String n(double v) {
        return v == Math.rint(v) && Math.abs(v) < 1e15 ? String.valueOf((long) v) : String.valueOf(v);
    }

    /** Six significant digits without trailing zeros (as Python's format "{:g}" for moderate numbers). */
    static String g(double v) {
        return new BigDecimal(v).round(new MathContext(6, RoundingMode.HALF_EVEN)).stripTrailingZeros().toPlainString();
    }
}
