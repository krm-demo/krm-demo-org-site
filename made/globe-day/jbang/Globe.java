///usr/bin/env jbang "$0" "$@" ; exit $?
//JAVA 21+
//DEPS io.github.krm-demo:core-utils:RELEASE

import org.krmdemo.core.plot.CuGlobe;
import java.nio.file.*;

class Globe {
  public static void main(String... args) throws Exception {
    Files.writeString(Path.of("globe.svg"), CuGlobe.globe()
      .place("Осло", 59.91, 10.75)
      .place("Нью-Йорк", 40.71, -74.01)
      .fromOrbit("2027-06-21T09:00")
      .transparent(0.5)
      .tropics()
      .rollingTube()
      .spin());
  }
}
