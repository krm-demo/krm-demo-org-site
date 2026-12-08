// Checks the header kit (site/kit/v1/) of a built site: run by the workflow "check" after scripts/build.sh.
//
//   usage:  java scripts/CheckKit.java dist/kit/v1 screenshot.png
//
// 1. head.css has no @import and no address of another origin: it works copied into a self-contained folder.
// 2. screenshot.png is the demo page (index.html) taken by a headless browser with JavaScript turned off, in the
//    light system setting: the top rows must be the band of the light skin, with the wordmark drawn on it. So the
//    header shows without JavaScript.
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

import javax.imageio.ImageIO;

public class CheckKit {

    static final int BAND = 0x123a73;          // --krm-head-bg of the light skin
    static final int NAME = 0xeef4fd;          // --krm-wm-name of the light skin

    public static void main(String[] args) throws Exception {
        String css = Files.readString(Path.of(args[0], "head.css"));
        String noComments = css.replaceAll("(?s)/\\*.*?\\*/", "");
        if (noComments.contains("@import")) {
            fail("head.css has an @import");
        }
        var foreign = Pattern.compile("url\\(\\s*[\"']?(?:[a-z]+:)?//", Pattern.CASE_INSENSITIVE).matcher(noComments);
        if (foreign.find()) {
            fail("head.css takes something from another origin: " + foreign.group());
        }

        BufferedImage img = ImageIO.read(new File(args[1]));
        if (img == null) {
            fail("cannot read the screenshot " + args[1]);
        }
        int band = 0, name = 0, w = Math.min(img.getWidth(), 600);
        for (int y = 0; y < 30; y++) {
            for (int x = 0; x < w; x++) {
                int rgb = img.getRGB(x, y) & 0xffffff;
                if (close(rgb, BAND, 6)) {
                    band++;
                } else if (close(rgb, NAME, 24)) {
                    name++;
                }
            }
        }
        System.out.printf("header without JavaScript: %d px of the band, %d px of the wordmark%n", band, name);
        if (band < w * 30 / 2) {
            fail("the top of the page is not the header band (#123a73)");
        }
        if (name < 50) {
            fail("no wordmark on the header band");
        }
        System.out.println("kit OK");
    }

    static boolean close(int a, int b, int tolerance) {
        for (int s = 0; s < 24; s += 8) {
            if (Math.abs(((a >> s) & 255) - ((b >> s) & 255)) > tolerance) {
                return false;
            }
        }
        return true;
    }

    static void fail(String message) {
        System.err.println("kit check failed: " + message);
        System.exit(1);
    }
}
