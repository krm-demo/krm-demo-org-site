// Draws shaded surfaces for scripts/make-figures.py with core-utils (https://github.com/krm-demo/core-utils, CuSurface):
// the surface cells and the grid lines with their hidden parts removed, still or as the frames of a turn.
//
//   stdin:  one surface per line, tab-separated: x, y (top left), frames (0 = still), f, base, then
//           for base "square": min, max, cells, every;  for base "disc": radius, rings, radii;
//           then width, height, scale (px per unit)
//   stdout: one line per surface: a <g> with the classes s0..s11 (shade), ln (grid lines), f0.. (frames)
//
//   usage:  java -cp "$TH_TOOL_HOME/lib/*" scripts/SurfacePaths.java < surfaces.tsv
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import org.krmdemo.core.plot.CuSurface;

public class SurfacePaths {
    public static void main(String[] args) throws Exception {
        var in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        var out = new StringBuilder();
        for (String line; (line = in.readLine()) != null; ) {
            if (line.isBlank()) {
                continue;
            }
            String[] f = line.split("\t");
            double x = Double.parseDouble(f[0]);
            double y = Double.parseDouble(f[1]);
            int frames = Integer.parseInt(f[2]);
            CuSurface s = CuSurface.surface(f[3]);
            int i = 5;
            if ("disc".equals(f[4])) {
                s.disc(Double.parseDouble(f[i++])).polar(Integer.parseInt(f[i++]), Integer.parseInt(f[i++]));
            } else {
                s.square(Double.parseDouble(f[i++]), Double.parseDouble(f[i++]))
                    .grid(Integer.parseInt(f[i++]), Integer.parseInt(f[i++]));
            }
            s.size(Integer.parseInt(f[i++]), Integer.parseInt(f[i++])).scale(Double.parseDouble(f[i]));
            String g = frames > 0 ? s.spinPaths(x, y, frames) : s.paths(x, y);
            out.append(g.replace('\n', ' ').strip()).append('\n');
        }
        System.out.print(out);
    }
}
