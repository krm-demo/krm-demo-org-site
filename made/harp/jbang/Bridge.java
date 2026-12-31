///usr/bin/env jbang "$0" "$@" ; exit $?
//JAVA 21+
//DEPS io.github.krm-demo:core-utils:RELEASE

import org.krmdemo.core.plot.CuChain;
import java.nio.file.*;

class Bridge {
  public static void main(String... args) throws Exception {
    Files.writeString(Path.of("bridge.svg"), CuChain.cableStayed()
      .span(1120)
      .stays("harp", 12)
      .svg());
  }
}
