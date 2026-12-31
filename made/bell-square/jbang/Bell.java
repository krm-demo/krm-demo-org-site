///usr/bin/env jbang "$0" "$@" ; exit $?
//JAVA 21+
//DEPS io.github.krm-demo:core-utils:RELEASE

import org.krmdemo.core.plot.CuSurface;
import java.nio.file.*;

class Bell {
  public static void main(String... args) throws Exception {
    Files.writeString(Path.of("bell.svg"), CuSurface.surface("e^(-(x^2+y^2)/2)")
      .square(-3, 3)
      .spin());
  }
}
