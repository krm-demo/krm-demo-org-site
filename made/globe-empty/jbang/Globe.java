///usr/bin/env jbang "$0" "$@" ; exit $?
//JAVA 21+
//DEPS io.github.krm-demo:core-utils:RELEASE

import org.krmdemo.core.plot.CuGlobe;
import java.nio.file.*;

class Globe {
  public static void main(String... args) throws Exception {
    Files.writeString(Path.of("globe.svg"), CuGlobe.globe()
      .fromOrbit("2027-06-21")
      .transparent(0.5)
      .tropics()
      .rollingTube()
      .spin());
  }
}
