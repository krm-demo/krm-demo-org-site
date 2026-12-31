///usr/bin/env jbang "$0" "$@" ; exit $?
//JAVA 21+
//DEPS io.github.krm-demo:core-utils:RELEASE

import org.krmdemo.core.plot.CuSpace;
import java.nio.file.*;

class Cube {
  public static void main(String... args) throws Exception {
    Files.writeString(Path.of("cube.svg"), CuSpace.space()
      .cube()
      .network()
      .spin());
  }
}
