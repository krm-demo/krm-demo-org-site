///usr/bin/env jbang "$0" "$@" ; exit $?
//JAVA 21+
//DEPS io.github.krm-demo:core-utils:RELEASE

import org.krmdemo.core.plot.CuChain;
import java.nio.file.*;

class Chain {
  public static void main(String... args) throws Exception {
    Files.writeString(Path.of("chain.svg"), CuChain.chain()
      .span(28)
      .rise(0)
      .length(37)
      .look("chain")
      .scene("gorge")
      .links(9)
      .parabola()
      .svg());
  }
}
