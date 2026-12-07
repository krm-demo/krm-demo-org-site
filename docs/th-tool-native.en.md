# th-tool without Java: native binaries and the release chain of core-utils

*[th-tool](https://github.com/krm-demo/core-utils/tree/main/th-tool){: .cmd} renders [Thymeleaf](https://www.thymeleaf.org/){: .tech} templates from the command line. It is a Java program, and a Java program spends half a second just to start. A native binary made by [GraalVM](https://www.graalvm.org/){: .tech} answers in 41 ms and needs no Java at all. Here is how such binaries come out of every release by themselves, and get to `brew`, `scoop`, `apt` and `dnf`, and what the GitHub workflows of [core-utils](https://github.com/krm-demo/core-utils) do around them.*

**The short version.** A public release of core-utils puts th-tool on [Maven Central](https://central.sonatype.com/){: .tech}. A separate repository, [th-tool-native](https://github.com/krm-demo/th-tool-native), takes the jars from there, builds the binary for five systems, checks it with every example of the help and releases it. Three more repositories (Homebrew, Scoop, apt/dnf) take that release and publish it. Each stage is started at once by a GitHub App, and also looks for new work every 30 minutes by itself. From the release to `brew install` takes about 45 minutes, and nobody touches anything.

## 1. Why native

`th-tool eval '1 + 2'` on an M-series Mac (measured on 5 December 2026):

| How th-tool runs | Time |
|---|---|
| on the JVM (JDK 25), as [JBang](https://www.jbang.dev/){: .cmd} runs it | ~570 ms |
| GraalVM 25 as an ordinary JVM | ~590 ms |
| JDK 25 with an [AOT cache](https://openjdk.org/jeps/483){: .tech} | ~290 ms |
| **native binary** | **~41 ms** |
| for scale: a native "hello world" | 10 ms |
| for scale: `/bin/echo` | 7 ms |

![Six horizontal bars: two long ones of about 570 and 590, one of 290, a short one of 41 and two very short ones of 10 and 7](figures/th-tool-native-startup.svg)

*Fig. 1.* Start and answer of `th-tool eval '1 + 2'`, in milliseconds, top to bottom: the JVM of JDK 25, GraalVM as a JVM, JDK 25 with an AOT cache, the native binary; then a native "hello world" and `/bin/echo` for scale.

GraalVM as a JVM is no faster: the gain comes from compiling ahead of time with [native-image](https://www.graalvm.org/latest/reference-manual/native-image/){: .cmd}, not from GraalVM itself. The AOT cache of JDK 25 halves the start and keeps the JVM, but needs a training run and a JDK. The native binary is 46 MB and builds in about 50 seconds.

What remains of the 41 ms is mostly eager startup: for `1 + 2` th-tool loads 3363 classes, among them 591 of [Jackson](https://github.com/FasterXML/jackson){: .tech}, 529 of [logback](https://logback.qos.ch/){: .tech} and 256 of [flexmark](https://github.com/vsch/flexmark-java){: .tech}, although this expression needs none of them.

## 2. From a release to brew, scoop, apt and dnf

![Boxes 1 and 2 lead to a big box 3 with five rows inside; from 3 arrows fan out to boxes 4, 5 and 6, and from each of them to 7, 8 and 9. Curved arrows go from 1 to 3 and from 3 to 4; small clocks sit on 3, 4, 5 and 6](figures/th-tool-native-chain.svg)

*Fig. 2.* The chain of repositories. **1** core-utils (its workflow `release-public`), **2** Maven Central, **3** th-tool-native with its five builds, **4** [homebrew-native](https://github.com/krm-demo/homebrew-native), **5** [scoop-native](https://github.com/krm-demo/scoop-native), **6** [linux-native](https://github.com/krm-demo/linux-native); **7–9** the user's `brew`, `scoop`, `apt`/`dnf`. Straight arrows: what moves (jars, binaries, packages). Curved arrows: the GitHub App `krm-demo-release-bot` starts the next stage at once (one arrow stands for all three channels). Clocks: each stage also looks for new work every 30 minutes.

1. **`release-public`** of core-utils uploads th-tool to Maven Central and, at the end, starts `poll.yml` of th-tool-native with the new version.
2. **`poll.yml`** waits up to 30 minutes until Maven Central really serves the jar (the metadata comes some minutes before the files), then calls `build.yml`. Every 30 minutes it also reads `maven-metadata.xml` of th-tool by itself, and builds the newest version that has no release yet.
3. **`build.yml`** builds on five systems, checks every binary and creates the GitHub release with the archives, their checksums and `install.sh` (section 4).
4. Its last step starts the three channels. Each one tests an install and publishes: a formula of the Homebrew tap, a manifest of the Scoop bucket, signed apt and dnf repositories on GitHub Pages. Each channel then creates a release `th-tool-<version>` of its own, so **Watch → Custom → Releases** on the repositories gives an e-mail at every step.

The dispatches go through a GitHub App, **krm-demo-release-bot**, with the single permission "Actions: write" on these four repositories. A workflow gets a token from it that lives for an hour: there is no personal token that could expire or leak. The schedules stay as a safety net, because GitHub does not promise to run them on time. A failure of the App costs a delay, not a release.

Is everything in step? `scripts/sync-status.sh` of th-tool-native prints the newest version on Maven Central next to what th-tool-native, Homebrew, Scoop, apt and dnf serve. `sync.yml` runs it every hour and fails, which means an e-mail, when a channel is still behind three hours after the jar came to Maven Central.

**Install**, as the READMEs of the channels say:

| System | Install |
|---|---|
| macOS, Linux with [Homebrew](https://brew.sh/){: .cmd} | `brew install krm-demo/native/th-tool` |
| Windows with [Scoop](https://scoop.sh/){: .cmd} | `scoop bucket add krm-demo-native https://github.com/krm-demo/scoop-native`, then `scoop install krm-demo-native/th-tool` |
| any Linux or macOS | the script `install.sh`, below |
| on the JVM, anywhere | `jbang th-tool@krm-demo/core-utils` |

Any Linux or macOS: `install.sh` puts `th-tool` into `~/.local/bin` and checks the SHA-256 of the download:

```sh
curl -fsSL https://raw.githubusercontent.com/krm-demo/th-tool-native/main/install.sh | sh
```

Ubuntu 22.04+ and Debian 12+ ([apt](https://wiki.debian.org/Apt){: .cmd}, amd64 and arm64):

```sh
sudo install -d -m 0755 /etc/apt/keyrings
curl -fsSL https://krm-demo.github.io/linux-native/key.gpg | sudo gpg --dearmor -o /etc/apt/keyrings/krm-demo-native.gpg
sudo curl -fsSL -o /etc/apt/sources.list.d/krm-demo-native.list https://krm-demo.github.io/linux-native/krm-demo-native.list
sudo apt update && sudo apt install th-tool
```

RHEL 9, Rocky/Alma 9 and Amazon Linux 2023 ([dnf](https://github.com/rpm-software-management/dnf){: .cmd}, x86_64 and aarch64):

```sh
sudo curl -fsSL -o /etc/yum.repos.d/krm-demo-native.repo https://krm-demo.github.io/linux-native/krm-demo-native.repo
sudo dnf install th-tool     # or: sudo yum install th-tool
```

The apt `Release` file, the dnf `repomd.xml` and every `.rpm` are signed with the same key as the jars of krm-demo on Maven Central. The tests of linux-native install with `yum` on Red Hat UBI 9 and with `dnf` on Amazon Linux 2023. The Linux binaries need glibc 2.34 or newer. `th-tool --version` names, in its last line, the jars and the workflow run that built the binary.

## 3. Why GraalVM is not in core-utils

The native binaries live outside core-utils by the owner's decision ([core-utils#42](https://github.com/krm-demo/core-utils/issues/42)): **core-utils builds, tests and publishes to Maven Central, and that is all; nothing in it calls other repositories.**

- The binary is made from what users really get: the jars as Maven Central serves them, checked by SHA-256, and not from a build directory that never left the runner.
- A failed native build does not touch the release of the library. It stays red in th-tool-native, and is built again there.
- Every stage polls the stage before it, so each repository works on its own. The App only makes the chain faster.
- core-utils needs no GraalVM, no C compiler and no native-image metadata. What is left of the native world there is one fix for `java.home` and the line "native binary" in `--version`.

## 4. How a binary is built and checked

`build.yml` of th-tool-native builds with GraalVM Community 25 on five runners of [GitHub Actions](https://github.com/features/actions){: .tech}:

| Target | Runner | Notes |
|---|---|---|
| `linux-x64`, `linux-arm64` | `ubuntu-latest`, `ubuntu-24.04-arm` | inside [Red Hat UBI 9](https://catalog.redhat.com/software/base-images){: .tech}, for glibc 2.34+ |
| `macos-arm64`, `macos-x64` | `macos-latest`, `macos-15-intel` | |
| `windows-x64` | `windows-2022` | `th-tool.exe` in a `.zip` |

- **Only jars from Maven Central.** The [Gradle](https://gradle.org/){: .cmd} build of th-tool-native has a single dependency, `io.github.krm-demo:th-tool:<version>`. The release job checks that `th-tool-<version>.jar` has the same SHA-256 on Maven Central and in every one of the five builds.
- **Reflection.** A native binary can reach by reflection only what was registered when it was built, and templates do it all the time: [OGNL](https://github.com/orphan-oss/ognl){: .tech} finds the methods of their values by reflection. `ThToolFeature` registers all classes of `org.krmdemo` and the public classes of `java.lang`, `java.util`, `java.time`, `java.nio.file` and a few more. What the libraries reach (Thymeleaf, Jackson, logback, flexmark, picocli) was recorded by the tracing agent of GraalVM while th-tool ran every example of its help. Everything is under `src/main/resources/META-INF/native-image` of th-tool-native.
- **`NativeMain`** starts th-tool with `java.home` set to `(native)`: a native binary has no JDK directory (section 5).
- **`-march=compatibility`**: the binary runs on every CPU of its architecture, not only on CPUs like the runner's.
- **The check.** The tests of th-tool from the core-utils tag of the same version run every example of the help, but with the native binary in place of the JVM. Only then are the archives made.

## 5. What went wrong on the way

- **An empty configuration.** The tracing agent writes one directory of metadata per run of th-tool. `native-image-configure generate` was supposed to merge them, but gave an empty configuration. Passing the agent's directories to native-image as they were (`-H:ConfigurationFileDirectories`) worked. Today `scripts/merge-metadata.py` merges the runs into one sorted `reachability-metadata.json`, so a diff shows only what changed.
- **`cu.rt` threw a NullPointerException** in the native binary. `java.home` is not set there, and the runtime information of core-utils read it unchecked. core-utils 21.36 shows `(native)` itself, and `NativeMain` sets the same value, so that the binaries of older releases behave the same.
- **Windows.** GraalVM names newer versions of Windows by an older table, and the examples of older releases compare `os.name` with the JVM's exactly. Hence the runner `windows-2022`.
- **Repository variables are read when a run starts.** The App is switched on by a variable, `RELEASE_BOT_APP_ID`. A run that had started before the variable was set went on without the App, and the next stage waited for its schedule.
- **The schedule of a new repository** first fired about five hours after the repository was created. GitHub does not promise scheduled runs, and switches them off after 60 days without activity in a public repository. This is why the stages start each other, and the schedule is only the safety net.

## 6. The workflows of core-utils and its GitHub Pages

![Seven numbered boxes on the left, with filled dots before 1, 3, 4 and 5 and hollow dots before 6 and 7; arrows lead to boxes a to g on the right, a curved one from 7 to g](figures/core-utils-workflows.svg)

*Fig. 3.* The workflows of core-utils (left) and what they make (right). Filled dot: every push to `main` (and every pull request); hollow dot: started by hand. **1** `build`, **2** `dependabot-merge`, **3** `os-matrix` (with `os-test` and `os-matrix-macos`), **4** `main-pages`, **5** `pages`, **6** `release-internal`, **7** `release-public`. On GitHub Pages: **a** `/os-matrix/`, **b** `/main/`, **c** the release catalog, **d** `/<version>/` and `/latest/`. Elsewhere: **e** the GitHub pre-release, **f** Maven Central, **g** th-tool-native (Fig. 2). Dashed: 6 calls 5, and 7 takes the bundle of e.

| Workflow | When | What it does |
|---|---|---|
| `build` | push, pull request | compiles, runs all tests, JavaDoc and coverage |
| `dependabot-merge` | after `build` | merges a [Dependabot](https://docs.github.com/en/code-security/dependabot){: .tech} pull request once `build` is green, exactly the commit that was tested |
| `os-matrix` | push, pull request | core-utils and th-tool on Ubuntu, Red Hat UBI 9, macOS and Windows; the jars as users get them, through JBang; every example of the help in bash and zsh (and cmd.exe on Windows) |
| `os-matrix-macos` | with `os-matrix` | the macOS part in a workflow of its own: when no macOS runner starts within 10 minutes, a watchdog cancels it and `os-matrix` stays green with a warning |
| `main-pages` | push to `main` | test reports, coverage and JavaDoc of the latest build, and the badges of the README |
| `pages` | push to `main`, called by `release-internal` | the release catalog; the documentation of a new release |
| `release-internal` | by hand | builds and tests once, signs, and publishes the next internal version: GitHub Packages, a GitHub pre-release with the signed Maven Central bundle, the documentation |
| `release-public` | by hand, with an approval | uploads the bundle of an internal release to Maven Central without building again, checks it through JBang, starts th-tool-native |

How the work itself runs (tasks as GitHub issues, several sessions at once, CI decides and the owner releases) is described in [How core-utils is built](https://github.com/krm-demo/core-utils/blob/main/docs/how-it-is-built.md).

What the [GitHub Pages of core-utils](https://krm-demo.github.io/core-utils/) show:

- [`/`](https://krm-demo.github.io/core-utils/): the release catalog, rendered by th-tool itself;
- [`/latest/`](https://krm-demo.github.io/core-utils/latest/): the documentation of the newest release; `/<version>/`: JavaDoc, test report and coverage of each release;
- [`/main/`](https://krm-demo.github.io/core-utils/main/): the same for the latest commit of `main`, the badges, the test site rendered by th-tool of that commit, and the gallery of plots and formulas;
- [`/os-matrix/`](https://krm-demo.github.io/core-utils/os-matrix/): what th-tool sees on each of the four systems (environment, system properties, build and runtime information).

## 7. What could be done next

- **Start lazily.** 41 ms against 10 ms of a native "hello world" is almost all eager startup: Jackson, logback and flexmark are loaded for an expression that needs none of them. Loading them on first use would bring the binary close to the floor.
- **More tools the same way.** The tap, the bucket and the apt/dnf repositories are named `native`, not `th-tool`: another tool of core-utils could go the same way with its own builder repository.

## References

1. [krm-demo/th-tool-native](https://github.com/krm-demo/th-tool-native): the builder, its README and the [releases](https://github.com/krm-demo/th-tool-native/releases).
2. [krm-demo/homebrew-native](https://github.com/krm-demo/homebrew-native), [krm-demo/scoop-native](https://github.com/krm-demo/scoop-native), [krm-demo/linux-native](https://github.com/krm-demo/linux-native): the channels.
3. [core-utils#42](https://github.com/krm-demo/core-utils/issues/42): no GraalVM in core-utils; [core-utils#48](https://github.com/krm-demo/core-utils/issues/48): krm-demo-release-bot.
4. [How core-utils is built](https://github.com/krm-demo/core-utils/blob/main/docs/how-it-is-built.md), [the GitHub Pages of core-utils](https://krm-demo.github.io/core-utils/) and [th-tool everywhere](https://github.com/krm-demo/core-utils/blob/main/docs/th-tool-everywhere.md).
5. [GraalVM Native Image](https://www.graalvm.org/latest/reference-manual/native-image/), [reachability metadata](https://www.graalvm.org/latest/reference-manual/native-image/metadata/) and the [tracing agent](https://www.graalvm.org/latest/reference-manual/native-image/metadata/AutomaticMetadataCollection/).
6. [JEP 483: Ahead-of-Time Class Loading & Linking](https://openjdk.org/jeps/483).
7. [GitHub Apps: authenticating in a workflow](https://docs.github.com/en/apps/creating-github-apps/authenticating-with-a-github-app/making-authenticated-api-requests-with-a-github-app-in-a-github-actions-workflow).
