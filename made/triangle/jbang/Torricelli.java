///usr/bin/env jbang "$0" "$@" ; exit $?
//JAVA 21+
//DEPS io.github.krm-demo:core-utils:RELEASE

import org.krmdemo.core.math.CuSteiner;
import java.util.List;

class Torricelli {
  public static void main(String... args) throws Exception {
    System.out.println(CuSteiner.steiner(List.of(List.of(0, 0), List.of(5, 0), List.of(3.2, 2.4))));
  }
}
