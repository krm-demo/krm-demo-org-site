///usr/bin/env jbang "$0" "$@" ; exit $?
//JAVA 21+
//DEPS io.github.krm-demo:core-utils:RELEASE

import org.krmdemo.core.plot.CuGlobe;
import java.nio.file.*;

class Tunnels {
  public static void main(String... args) throws Exception {
    Files.writeString(Path.of("tunnels.svg"), CuGlobe.globe()
      .place("Осло", 59.91, 10.75)
      .place("Tokyo", 35.68, 139.69)
      .place("Sydney", -33.87, 151.21)
      .place("Rio", -22.91, -43.17)
      .network()
      .shadows()
      .center(25, -20)
      .transparent(0.75)
      .tropics()
      .rollingTube()
      .zeroMeridian()
      .spin());
  }
}
