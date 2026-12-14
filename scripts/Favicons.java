// Draws the site icon [(-)] in the colours of each skin and renders every size the browsers and phones ask for,
// with core-utils (https://github.com/krm-demo/core-utils): SvgRaster draws the PNGs, Png.ico packs favicon.ico.
//
//   usage:  java -cp "$TH_TOOL_HOME/lib/*" scripts/Favicons.java      (from the repository root; run by hand,
//           the results are committed, like the figures)
//
// Writes into site/icons/:
//
//   favicon-<skin>.svg                      the drawing itself, for 32 px and up
//   favicon-<skin>-16x16.svg                a pixel-aligned version for 16 px, where thin curves would blur
//   favicon-<skin>-16x16.png                browser tab, normal screens
//   favicon-<skin>-32x32.png                browser tab, high-density screens; taskbar
//   favicon-<skin>-48x48.png                Windows site tiles, some bookmark lists
//   apple-touch-icon-<skin>-180x180.png     iPhone / iPad home screen (iOS rounds the corners itself)
//   icon-<skin>-192x192.png                 Android home screen (manifest.json)
//   icon-<skin>-512x512.png                 Android splash screen, install dialogs
//
// and site/favicon.ico (16, 32, 48; light skin) for programs that only look at /favicon.ico.
// site.js swaps the tab icon, the touch icon and the address-bar colour (theme-color) when the skin changes.
// The home-screen icon in manifest.json stays light: a phone reads it once, when the site is added.
//
// The light skin is the brand icon icon-github-rounded of brand/ (krm-demo.org/brand/): the same colours and the
// same drawing at 1/8 of its size (the glyph at 0.9 in the rounded tile, full size in the full-bleed touch icons). Change both together: brand/brand.json and brand/icon.svg.th, then
// brand/make-icons.sh; the other skins only recolour the same drawing for the site's themes.
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.krmdemo.core.plot.Png;
import org.krmdemo.core.plot.SvgRaster;

public class Favicons {

    static final Path OUT = Path.of("site", "icons");

    /** Colours follow site.css: the tile is the header, the brackets are its text, the dash is the accent.
     *  The numbers are kept as written (a border of "2", not "2.0"), so the SVG files read the same. */
    record Skin(String name, String tile, String ink, String dash, int radius, String stroke, String border, String borderWidth) {
        Skin touch() {                    // phones put their own mask on the icon: a full-bleed square without a border
            return new Skin(name, tile, ink, dash, 0, stroke, null, null);
        }
    }

    static final List<Skin> SKINS = List.of(
        new Skin("light", "#123a73", "#ffffff", "#8fc1ff", 14, "4.5", null, null),
        new Skin("dark", "#0e1116", "#dfe5ee", "#8fc1ff", 14, "4.5", "#303a49", "1.5"),
        new Skin("scientific", "#ffffff", "#111111", "#7a1f2b", 4, "3.6", "#111111", "2"),
        new Skin("pulp", "#efb81f", "#1c1814", "#c62a1d", 10, "5.5", "#1c1814", "3"));

    /** [(-)] on a 64-unit square, symmetric about x = 32. */
    static final String GLYPH = String.join(" ",
        "M15 14H9V50H15",                 // [
        "M24 16Q16.5 32 24 48",           // (
        "M40 16Q47.5 32 40 48",           // )
        "M49 14H55V50H49");               // ]
    static final String DASH = "M28.5 32H35.5";

    static String svgLarge(Skin c) {
        String border = "", inset = "0", size = "64";
        if (c.border() != null) {
            double w = Double.parseDouble(c.borderWidth());
            border = " stroke=\"" + c.border() + "\" stroke-width=\"" + c.borderWidth() + "\"";
            inset = String.valueOf(w / 2);
            size = String.valueOf(64 - w);
        }
        return """
            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 64 64">
                <rect x="%s" y="%s" width="%s" height="%s" rx="%d" fill="%s"%s/>
                <g fill="none" stroke-width="%s" stroke-linecap="round" stroke-linejoin="round"%s>
                    <path stroke="%s" d="%s"/>
                    <path stroke="%s" d="%s"/>
                </g>
            </svg>
            """.formatted(inset, inset, size, size, c.radius(), c.tile(), border, c.stroke(), glyphScale(c), c.ink(), GLYPH, c.dash(), DASH);
    }

    /** A rounded tile draws the glyph at 0.9 (brand/: the shape "rounded"); a full-bleed tile at full size ("square"). */
    static String glyphScale(Skin c) {
        return c.radius() > 0 ? " transform=\"translate(32 32) scale(0.9) translate(-32 -32)\"" : "";
    }

    /** 16 px: drawn on the pixel grid. Brackets 2 px wide, parentheses 1 px, the dash a 2 × 2 block. */
    static final int[][] PIXELS_INK = {
        {1, 3, 2, 10}, {3, 3, 1, 2}, {3, 11, 1, 2},           // [
        {6, 4, 1, 2}, {5, 6, 1, 4}, {6, 10, 1, 2},            // (
        {9, 4, 1, 2}, {10, 6, 1, 4}, {9, 10, 1, 2},           // )
        {13, 3, 2, 10}, {12, 3, 1, 2}, {12, 11, 1, 2}};       // ]
    static final int[][] PIXELS_DASH = {{7, 7, 2, 2}};

    static String svgSmall(Skin c) {
        // No border at this size: there is no pixel to spare between it and the brackets.
        int radius = c.radius() < 8 ? 1 : 3;
        return """
            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 16 16" shape-rendering="crispEdges">
                <rect width="16" height="16" rx="%d" fill="%s"/>
                <g fill="%s">%s</g>
                <g fill="%s">%s</g>
            </svg>
            """.formatted(radius, c.tile(), c.ink(), rects(PIXELS_INK), c.dash(), rects(PIXELS_DASH));
    }

    static String rects(int[][] rs) {
        StringBuilder sb = new StringBuilder();
        for (int[] r : rs) {
            sb.append("<rect x=\"%d\" y=\"%d\" width=\"%d\" height=\"%d\"/>".formatted(r[0], r[1], r[2], r[3]));
        }
        return sb.toString();
    }

    /** The SVG as a square PNG of the given size, on a transparent background. */
    static byte[] png(String svg, int viewBox, int size) {
        return SvgRaster.png(svg, (double) size / viewBox, SvgRaster.Background.TRANSPARENT);
    }

    public static void main(String[] args) throws IOException {
        if (!Files.isDirectory(OUT)) {
            throw new IllegalStateException("run from the repository root: no " + OUT);
        }
        List<byte[]> ico = new ArrayList<>();
        for (Skin c : SKINS) {
            String large = svgLarge(c), small = svgSmall(c), full = svgLarge(c.touch());
            Files.writeString(OUT.resolve("favicon-" + c.name() + ".svg"), large, StandardCharsets.UTF_8);
            Files.writeString(OUT.resolve("favicon-" + c.name() + "-16x16.svg"), small, StandardCharsets.UTF_8);
            byte[] p16 = png(small, 16, 16), p32 = png(large, 64, 32), p48 = png(large, 64, 48);
            Files.write(OUT.resolve("favicon-" + c.name() + "-16x16.png"), p16);
            Files.write(OUT.resolve("favicon-" + c.name() + "-32x32.png"), p32);
            Files.write(OUT.resolve("favicon-" + c.name() + "-48x48.png"), p48);
            Files.write(OUT.resolve("apple-touch-icon-" + c.name() + "-180x180.png"), png(full, 64, 180));
            for (int size : new int[] {192, 512}) {
                Files.write(OUT.resolve("icon-" + c.name() + "-" + size + "x" + size + ".png"), png(full, 64, size));
            }
            if (c.name().equals("light")) {
                ico.addAll(List.of(p16, p32, p48));
            }
        }
        Files.write(OUT.resolve("..").resolve("favicon.ico").normalize(), Png.ico(ico));
        System.out.println("icons written to " + OUT + " and site/favicon.ico");
    }
}
