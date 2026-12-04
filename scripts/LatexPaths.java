// Draws formulas for scripts/make-figures.py with core-utils (https://github.com/krm-demo/core-utils):
// every letter becomes an SVG path, laid out like LaTeX, so a figure needs no fonts and no KaTeX.
//
//   stdin:  one formula per line, tab-separated: x, y (baseline), size in px, anchor (start|middle|end), LaTeX
//   stdout: one line of <path> elements per formula, in the same order
//
//   usage:  java -cp "$TH_TOOL_HOME/lib/*" scripts/LatexPaths.java < formulas.tsv
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import org.krmdemo.core.plot.LaTeX;

public class LatexPaths {
    public static void main(String[] args) throws Exception {
        var in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        var out = new StringBuilder();
        for (String line; (line = in.readLine()) != null; ) {
            if (line.isBlank()) {
                continue;
            }
            String[] f = line.split("\t", 5);
            LaTeX tex = LaTeX.of(f[4]).size(Double.parseDouble(f[2]));
            out.append(tex.paths(Double.parseDouble(f[0]), Double.parseDouble(f[1]), f[3])).append('\n');
        }
        System.out.print(out);
    }
}
