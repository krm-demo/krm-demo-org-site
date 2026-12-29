# How Mr. Jackson beat Ms. jq once he moved to GraalVM (and then Go showed up)

*A story about one small Java tool, nine runtimes and a benchmark that was meant to crown Java and ended up humbling everybody, Java included. Every number below comes from [benchmark run №9](https://github.com/krm-demo/ai-benchmarks/releases/tag/json-table-bench-9) of 2026-11-20, except section 5 on th-tool (run №12); the code is in [krm-demo/ai-benchmarks, json-benchmark](https://github.com/krm-demo/ai-benchmarks/tree/main/json-benchmark), and both benchmarks of that repository are on [its site](https://krm-demo.github.io/ai-benchmarks/#json).*

**The short version.** [Jackson](https://github.com/FasterXML/jackson){: .tech}, the library most [Java](https://dev.java/){: .tech} programs use to read and write JSON, works in a [GraalVM](https://www.graalvm.org/){: .tech} native image without giving anything up, as long as you list in advance every class it has to read. Compiled that way, a small Java tool starts about 40 times faster than the same code on an ordinary JVM. It ties with [jq](https://jqlang.org/){: .cmd}, the small command-line JSON tool that most Linux systems already have, on tiny files and beats it 3 to 5 times on bigger ones. Then [Go](https://go.dev/){: .tech} walked in and was faster than everybody, at every size, on every platform. Later our own tool [th-tool](https://github.com/krm-demo/core-utils/tree/main/th-tool){: .cmd}, a template engine, joined the race: it beats ordinary Java on small files several times over, and a profiler helped to make it twice as fast.

## 1. The question

It started with a doubt. [GraalVM](https://www.graalvm.org/){: .tech}, a JDK from Oracle with an extra skill, can compile a Java program *ahead of time* into a single executable file: no JVM to start, no code to warm up, the program is simply there, like a C program. The catch is that the compiler has to see everything the program will ever use, and the whole trick of [Jackson](https://github.com/FasterXML/jackson){: .tech} is to look at your classes only at run time, through reflection. So: does Jackson survive the move, or do we have to give up half of its features?

To find out, we wrote tests that run twice, once on an ordinary JVM and once as a native executable: records, nested records, builders, polymorphic types, generic lists, [Spring Boot](https://spring.io/projects/spring-boot){: .tech}.

The answer is a guest list. A native image is a party with a strict bouncer: only the classes on the list get in. Write a class down and Jackson works exactly as on the JVM. Forget one, even a small nested type travelling as somebody's plus-one, and nothing complains while the image is built. It fails only when the program runs and meets that type for the first time. So the tests that run as a native executable are not optional. The details, with links to every test, are in [Jackson in a GraalVM native image](https://github.com/krm-demo/ai-benchmarks/blob/main/json-benchmark/docs/jackson-native-image.md).

## 2. The tool

Tests prove that something works, but not how fast it is. For that we needed a real program, small enough to rewrite in other languages. Meet [json-table](https://github.com/krm-demo/ai-benchmarks/tree/main/json-benchmark/json-table){: .cmd}: it reads a JSON array of objects and prints it as a table.

What goes in:

```json
[
  { "id": "T-1", "name": "Fix the login page", "createdAt": "2026-11-02T09:30:00Z",
    "assignee": "anna", "labels": ["bug", "ui"], "estimate": { "days": 2, "risk": "low" } },
  { "id": "T-2", "name": "Write release notes", "createdAt": "2026-11-09T14:05:00Z",
    "assignee": "boris", "done": true },
  { "id": "T-3", "name": "Upgrade to Java 25", "createdAt": "2026-11-16T08:00:00Z",
    "assignee": null, "labels": ["build"], "estimate": { "days": 5, "risk": "high" } }
]
```

What comes out:

![The output of json-table --date-only sample.json in a terminal](figures/json-table.svg)

`id`, `name` and `createdAt` are the columns the program knows about. Every other property gets a column of its own, in yellow, in the order it first appears. Nested objects are printed as small pieces of JSON inside the cell, and a missing value is simply an empty cell.

It is written in Java with [Jackson 3](https://github.com/FasterXML/jackson){: .tech} and [Picocli](https://picocli.info/){: .tech}, prints help when called without arguments, and reports every error as one polite line instead of a forty-line stack trace. Picocli, by the way, has the same bouncer problem as Jackson and solves it neatly: it writes its own guest list while the code compiles.

## 3. The race

Nine runners lined up:

| Runner | What it is |
| --- | --- |
| [Corretto 25](https://aws.amazon.com/corretto/){: .tech}, [Oracle JDK 25](https://www.oracle.com/java/technologies/downloads/){: .tech}, [Zulu 25](https://www.azul.com/downloads/){: .tech} | the same `json-table` jar on three popular JVM builds |
| GraalVM 25 (JIT) | the same jar on GraalVM used as an ordinary JVM |
| GraalVM 25 (native) | the same Java code compiled into one executable |
| [jq](https://jqlang.org/){: .cmd} + [bash](https://www.gnu.org/software/bash/){: .cmd} | the same table made by one `jq` call: an 85-line script that nobody should be proud of |
| [Go](https://go.dev/){: .tech}, [Node.js 24](https://nodejs.org/){: .tech}, [Python 3.14](https://www.python.org/){: .tech} | the same program rewritten with each language's standard library only |

The rules were strict. All runners of one race run on the same machine, one after another. Before the clock starts, every runner must print byte-for-byte the same table, so nobody wins by cutting corners. The stopwatch, [hyperfine](https://github.com/sharkdp/hyperfine){: .cmd}, times the whole process, from start to exit, and runs each one 15 times (7 on the largest file) after two warm-up laps.

The races were held by [GitHub Actions](https://docs.github.com/actions){: .tech}. One workflow with a *matrix* starts nine jobs at once: three platforms (Linux on Intel, Linux on ARM, macOS) times three input sizes (10, 1,000 and 100,000 objects; the largest file is 24 MB). A final job collects all nine results into one report and publishes it as a GitHub release, because the results of an ordinary workflow run disappear after 90 days and releases stay.

## 4. The results

Linux on Intel, mean time of one run, fastest first. The other platforms are in the [full report](https://github.com/krm-demo/ai-benchmarks/releases/tag/json-table-bench-9).

| Runner | 10 objects | 1,000 objects | 100,000 objects |
| --- | ---: | ---: | ---: |
| Go | **1.4 ms** | **7.7 ms** | **0.73 s** |
| GraalVM 25 (native) | 9.4 ms | 44 ms | 3.2 s |
| Python 3.14 | 21 ms | 48 ms | 3.4 s |
| Node.js 24 | 26 ms | 51 ms | 1.4 s |
| jq + bash | 9.5 ms | 148 ms | 16.8 s |
| Corretto, Oracle JDK, Zulu | 376–417 ms | ~750 ms | ~3.7 s |
| GraalVM 25 (JIT) | 440 ms | 741 ms | 4.2 s |

Read it from left to right.

**Ten objects: a draw.** Here only the start-up counts. An ordinary JVM spends almost 400 ms getting ready, like a car that needs to warm up its engine before driving to the corner shop. The native executable is ready in under 10 ms, 40 times sooner, and finishes neck and neck with `jq`: 9.4 ms against 9.5 ms. On ARM and on macOS `jq` is even a hair ahead. The duel at this distance ends in a draw.

**A thousand objects: Mr. Jackson wins.** Now there is real work to do, and the native Jackson needs 44 ms where `jq` needs 148. More than three times faster. This is the result the title promised.

**A hundred thousand objects: everybody grows up.** Jackson beats `jq` five times over (3.2 s against 16.8 s). In fairness to `jq`, its C parser is fine; it loses time drawing the table in its own little language, a job it was never meant for. But something else happens at this distance: the ordinary JVMs catch up with the native executable. Over three seconds the JVM's just-in-time compiler has time to turn the hot code into fast machine code, while a native image is compiled once and stays as it is. On ARM and macOS the plain JVM even overtakes the native executable on the largest file.

**And then there is Go.** Go came to the party late and left with every medal: 1.4 ms, 7.7 ms, 0.73 s, the fastest at every size on every platform. Node.js, which nobody took seriously, is twice as fast as our Java on the largest file. Our Java has not been profiled or tuned, so part of that gap is ours, not Java's. Still, it was a lesson in modesty.

**And the three JVMs?** Corretto, Oracle JDK and Zulu could not be told apart. Pick the one your company already pays for, or the one that is easiest to install.

## 5. The eleventh runner: th-tool

[th-tool](https://github.com/krm-demo/core-utils/tree/main/th-tool){: .cmd} is our own tool: [Thymeleaf](https://www.thymeleaf.org/){: .tech} templates and expressions on the command line, variables from JSON, colored output. For it the table is drawn by the template [`alt/json-table.txt.th`](https://github.com/krm-demo/ai-benchmarks/blob/main/json-benchmark/json-table/alt/json-table.txt.th), byte for byte the same as everybody else's. th-tool ran twice: as a [native binary](https://github.com/krm-demo/th-tool-native) built by the same GraalVM, and on the JVM through [JBang](https://www.jbang.dev/){: .cmd}.

This is [run №12](https://github.com/krm-demo/ai-benchmarks/releases/tag/json-table-bench-12) of 2026-12-07, Linux on Intel. GitHub gave it a different machine this time, so here are landmarks from the same run:

| Runner | 10 objects | 1,000 objects | 100,000 objects |
| --- | ---: | ---: | ---: |
| Go | **1.0 ms** | **9.2 ms** | **0.55 s** |
| GraalVM 25 (native) | 6.1 ms | 58 ms | 2.7 s |
| jq + bash | 6.9 ms | 171 ms | 13.1 s |
| **th-tool (native)** | **52 ms** | **489 ms** | 30.5 s |
| Corretto, Oracle JDK, Zulu | 332–345 ms | 796–812 ms | ~2.95 s |
| GraalVM 25 (JIT) | 376 ms | 790 ms | 3.4 s |
| th-tool (JBang) | 1.32 s | 3.0 s | 18.7 s |

**It beats ordinary Java.** On a small and a medium file the native binary of th-tool is faster than all four JVMs: 6 to 7 times on 10 objects and 1.6 times on 1,000. And the JVM runs a compiled Java program, while th-tool parses and runs a template. Linux on ARM shows the same: 44 ms against 240 ms, and 0.44 s against 0.69 s. Tens of milliseconds for a JSON of a few kilobytes is quite decent for a tool that also colors and lays out its output any way you like.

**Twice as fast in one evening.** In its first run th-tool lost to `jq` on 100,000 objects almost five times. A profiler ([JDK Flight Recorder](https://openjdk.org/jeps/328){: .tech}) showed where the time went: before every method call in an expression Thymeleaf checks whether it is forbidden, and lists all methods of the class again each time. The answer depends only on the class and the method name, so th-tool 21.41.1 remembers the allowed calls, while forbidden ones still go to Thymeleaf every time. One small wrapper, and the template became twice as fast both on the JVM and in native: the gap to `jq` on the big file shrank from 4.9 to 2.3 times.

**Where it still lags.** On 100,000 objects th-tool is the slowest, for the same reason as `jq`: a template draws the table, and every cell is a few reflective calls. Here the native binary is slower than th-tool on the JVM: in half a minute the JIT speeds up the hot calls, while a native image stays as it was built. The lesson of section 4 again. And the start: about 50 ms against 6 for json-table, because at start-up th-tool brings up its template engine and all of its helpers.

**The bouncer never sleeps.** At first the template padded the cells with `StringUtils.repeat`. On the JVM it worked, and the native binary failed at its very first run with `MissingReflectionRegistrationError`: that method was not on the guest list. Exactly the trap this article began with, this time in our own tool. The template moved to `String.repeat`, which is on the list. Once again: tests that run as a native binary are not a luxury.

The lesson for th-tool: it is for templates (reports, pages, READMEs, colored output in a terminal). There its tens of milliseconds go unnoticed, and the flexibility of a template is worth a lot. Tables of a hundred thousand rows are better drawn by a program.

## 6. So what is GraalVM for?

For programs that start often and live briefly: command-line tools, serverless functions, little helpers that a script calls a thousand times a day. There a native image turns half a second of waiting into a blink, and ships as one file that needs no Java installed.

It is not a free upgrade. The build takes a minute or two instead of seconds, every class that reflection touches has to be on the list, and the tests have to run as a native executable too. And for a long-running service the ordinary JVM is still the better runner: it warms up once and then keeps getting faster.

If you just need to turn some JSON into a table today, write it in Python or Node.js in fifty lines and go home. If you are handing a tool to other people, Go is hard to beat. And if your code and your team already speak Java, GraalVM lets them build the same kind of tool without changing language.

## 7. How it was made

The whole thing was built in conversations with [Claude](https://www.anthropic.com/claude){: .tech}, an AI assistant by Anthropic, over a few evenings. The very first session was opened in an incognito window and vanished without a trace, so for a while neither the human nor the AI could remember what the repository was for. The repository could: everything that had been pushed was still there. The lesson is old and simple, and it applies to people as much as to robots: what is not committed does not exist.

## References

- Repository: [krm-demo/ai-benchmarks, json-benchmark](https://github.com/krm-demo/ai-benchmarks/tree/main/json-benchmark), with the tool, the six other versions and the benchmark workflow; how to run it: [the README](https://github.com/krm-demo/ai-benchmarks#readme).
- [The site of ai-benchmarks](https://krm-demo.github.io/ai-benchmarks/#json): this benchmark and the CRUD benchmark on Aurora, DynamoDB, S3, MongoDB Atlas, Firestore and Spanner.
- Benchmark reports: [the latest](https://github.com/krm-demo/ai-benchmarks/releases/latest), [run №9](https://github.com/krm-demo/ai-benchmarks/releases/tag/json-table-bench-9) (sections 3 and 4) and [run №12](https://github.com/krm-demo/ai-benchmarks/releases/tag/json-table-bench-12) with th-tool (section 5).
- [th-tool](https://github.com/krm-demo/core-utils/tree/main/th-tool) and its [native binaries](https://github.com/krm-demo/th-tool-native); [JBang](https://www.jbang.dev/), [Thymeleaf](https://www.thymeleaf.org/).
- [Jackson in a GraalVM native image](https://github.com/krm-demo/ai-benchmarks/blob/main/json-benchmark/docs/jackson-native-image.md): what has to be registered, with tests.
- [GraalVM Native Image](https://www.graalvm.org/latest/reference-manual/native-image/) documentation.
- [Jackson](https://github.com/FasterXML/jackson), [Picocli](https://picocli.info/), [jq](https://jqlang.org/), [hyperfine](https://github.com/sharkdp/hyperfine).
