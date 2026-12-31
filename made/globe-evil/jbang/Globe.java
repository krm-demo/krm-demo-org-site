///usr/bin/env jbang "$0" "$@" ; exit $?
//JAVA 21+
//DEPS io.github.krm-demo:core-utils:RELEASE

import org.krmdemo.core.plot.CuGlobe;
import java.nio.file.*;

class Globe {
  public static void main(String... args) throws Exception {
    Files.writeString(Path.of("globe.svg"), CuGlobe.globe()
      .place("\047\042\140\073 touch PWNED\073 \044(touch PWNED) \134 \044\1731+1\175 \137\137\044\1731+1\175\137\137 \042\042\042 \045PATH\045 \041x \074/b\076", 10, 20)
      .center(10, 31)
      .transparent(0.5)
      .tropics()
      .rollingTube()
      .spin());
  }
}
