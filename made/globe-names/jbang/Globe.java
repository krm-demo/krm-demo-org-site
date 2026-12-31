///usr/bin/env jbang "$0" "$@" ; exit $?
//JAVA 21+
//DEPS io.github.krm-demo:core-utils:RELEASE

import org.krmdemo.core.plot.CuGlobe;
import java.nio.file.*;

class Globe {
  public static void main(String... args) throws Exception {
    Files.writeString(Path.of("globe.svg"), CuGlobe.globe()
      .place("Xi\047an", 10, 20)
      .place("L\u2019Aquila 7", -10, 20)
      .place("X", 40, 20)
      .place("new Москва \ud83c\udf0d", -40, 20)
      .center(0, 31)
      .transparent(0.5)
      .tropics()
      .rollingTube()
      .spin());
  }
}
