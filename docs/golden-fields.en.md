# Golden points in the plane and rough surfaces

*A sequel to [The golden ratio for frogs and sunflowers](golden-frogs.en.md): the same golden points in a square,
in a disc and on rough surfaces. The Python listings with [NumPy](https://numpy.org/){: .tech} were run, and each
shows its output.*

<details markdown="1" open><summary>Animation: the eight surfaces turn under a fixed sun</summary>

<video class="anim anim-light" src="projects/golden-fields/shapes-turn-light.mp4" poster="projects/golden-fields/shapes-turn-light.jpg" muted loop playsinline preload="none"></video>
<video class="anim anim-dark" src="projects/golden-fields/shapes-turn-dark.mp4" poster="projects/golden-fields/shapes-turn-dark.jpg" muted loop playsinline preload="none"></video>

The surfaces turn under a fixed sun: mountain shadows creep over the slopes, the glint slides over the sea. A tap
stops and restarts the turning. [Video](https://krm-demo.org/projects/golden-fields/shapes-turn-light.mp4).

</details>

**In short.** A square needs a pair of numbers: the "time" $k/N$ and the golden point $\mathrm{frac}(k\alpha)$; in a
disc this is the sunflower. The deviation from the mean in a cell grows like $\log N$, for random points like
$\sqrt N$. A rough surface is set by a spectrum with three knobs: height $\sigma$, correlation length $\ell$ and
smoothness $\nu$. The golden ratio gives the frequencies and the phases, and so a surface on any closed shape.

## 1. First on a line: halving and random points

Let us compare the golden points of [the first article](golden-frogs.en.md#s6) with two other ways. Golden points and halving are deterministic: for the same $N$ they are always the same points. The third way is probabilistic: independent random points, uniformly distributed on the segment.

**Halving**: the number $k$ in binary, read backwards, gives $0, \frac12, \frac14, \frac34, \frac18, \dots$ The
gap lengths are powers $2^{-e}$, at most two different ones, and the stacks are the hyperbolas $2 - \frac{2^e}{N}$ and
$\frac{2^{e+1}}{N} - 1$ with a top of 100% at $N = 2^e$. Halving pulses: once per doubling all lengths are equal.

![Halving: the stacks for N from 2 to 128](figures/golden-stacks-bisection.svg)

$N$ from 2 to 128: orange the halved gaps, blue the whole ones, green $N = 2^e$.

![Halving, one stack: the length 1/32 from N = 16 to N = 64](figures/golden-row-bisection.svg)

One stack: the length $\frac1{32}$, the top 100% at $N = 32$.

**Random (uniformly distributed) points**: the gap lengths can be anything, not from a short list. Sort them into bins around $\varphi^{-e}$: instead of stacks there are gentle ridges,
no higher than 17.5% (62% for golden ones), and a run jumps around the expectation.

![Random points: the expected share of the gaps in each bin](figures/golden-stacks-random.svg)

The expected share of the gaps in each bin, $N$ from 2 to 89.

![Random points, one bin: a run and the expectation](figures/golden-row-random.svg)

The bin around $\varphi^{-9}$: grey one run, the line the expectation $(1 - a)^{N-1} - (1 - b)^{N-1}$ for the bin
$[a, b)$.

**The longest gap.** Knowing $N$ in advance, one spaces the points $\frac1N$ apart. But if the first $N$ points
must be good for every $N$, then by N. de Bruijn and P. Erdős (1949) the longest gap is infinitely often at least
$\frac{1}{N\ln 2} \approx \frac{1.443}{N}$. Golden points keep it between $\frac{1.17}{N}$ and $\frac{1.89}{N}$,
halving between $\frac1N$ and almost $\frac2N$, random points let it grow like $\frac{\ln N}{N}$.

![The longest and the shortest gap for every N](figures/fields-maxgap.svg)

$N$ times the longest (solid) and the shortest (dashed) gap, $N$ from 2 to 12 000 on a log scale. Blue gold, orange
halving, grey random points; the line 1 is even spacing, the dotted one $1/\ln 2$. Use in a schedule: [the private
article](https://private.krm-demo.org/ai-plans-instr/articles/golden-offset.html), §4f.

**So the golden saw is smoother.** Its teeth are shorter (0.72 against 1) and drop by $\varphi$, not by half; the
largest value is 1.89 against 2. On average the saws are equal (1.52 and 1.50), so gold wins on evenness.

Below, the three ways keep these roles: gold the most even, halving even but pulsing, random points lumpy.

## 2. A square: one formula for both axes

One golden formula for both coordinates, $x_k = y_k = \mathrm{frac}(k\alpha)$, puts all points on the diagonal (or,
shifted, on segments parallel to it).

![377 points in a square, four ways](figures/fields-square.svg)

377 points: one formula for $x$ and $y$; $R_2$; the "time" $\frac{k + 1/2}{N}$ and $\mathrm{frac}(k\alpha)$; random points.

A second step $\beta$ is needed such that $h_1\alpha + h_2\beta$ is not an integer for any non-zero integer pair;
$\beta = \alpha$ fails, $\sqrt2 - 1$ works. The best pair comes from the *plastic number* $\rho \approx 1.3247$, the
root of $x^3 = x + 1$ (for $\varphi$ it is $x^2 = x + 1$): steps $\frac1\rho$ and $\frac1{\rho^2}$, M. Roberts'
sequence $R_2$.

<details markdown="1"><summary>Proof: why the pair $(\alpha, \beta)$ fills the square</summary>

Weyl's criterion: the points $(x_k, y_k)$ fill the square evenly if and only if for every integer pair
$(h_1, h_2) \ne (0, 0)$

$$\lim_{N\to\infty}\frac1N\sum_{k<N} e^{2\pi i (h_1x_k + h_2y_k)} = 0.$$

For $x_k = \mathrm{frac}(k\alpha)$, $y_k = \mathrm{frac}(k\beta)$ it is a geometric series with ratio
$e^{2\pi i t}$, where $t = h_1\alpha + h_2\beta$:

$$\Bigl|\sum_{k<N} e^{2\pi i k t}\Bigr| = \left|\frac{\sin \pi N t}{\sin \pi t}\right| \le \frac{1}{2\lVert t\rVert},$$

where $\lVert t\rVert$ is the distance from $t$ to the nearest integer. If $t$ is not an integer, the sum is bounded
and the limit of the average is zero. If $t$ is an integer for some non-zero pair, every term is 1, the average is 1,
and the points sit on the lines $h_1x + h_2y = \text{const}$. ∎

</details>

The most even way is the "time" $x_k = \frac{k + 1/2}{N}$ across and the golden point $y_k = \mathrm{frac}(k\alpha)$
up: the sequence of [the first article](golden-frogs.en.md#s4) unrolled in time. This is the *Fibonacci lattice*; at
$N = F_m$ it is the exact lattice $\bigl(\frac{k}{F_m}, \mathrm{frac}(\frac{k F_{m-1}}{F_m})\bigr)$. The number of
points must be known in advance, but nothing in a square is more even.

```python
import numpy as np

N, m = 1597, 10                                  # 1597 points, 10 x 10 cells
k = np.arange(N)
alpha = (np.sqrt(5) - 1) / 2
rho = 1.324717957244746                          # the plastic number: rho^3 = rho + 1
rng = np.random.default_rng(1)

sets = {
    "same":    (k * alpha % 1, k * alpha % 1),             # one formula for both axes
    "random":  (rng.random(N), rng.random(N)),
    "R2":      ((0.5 + k / rho) % 1, (0.5 + k / rho**2) % 1),
    "lattice": ((k + 0.5) / N, k * alpha % 1),             # time across, the golden point up
}
for name, (x, y) in sets.items():
    H, _, _ = np.histogram2d(x, y, bins=m, range=[[0, 1], [0, 1]])
    print(f"{name:8} cells from {int(H.min()):2} to {int(H.max()):3}, mean {N / m**2:.2f}")
```

```text
same     cells from  0 to 160, mean 15.97
random   cells from  6 to  26, mean 15.97
R2       cells from 13 to  19, mean 15.97
lattice  cells from 15 to  18, mean 15.97
```

## 3. A disc: polar coordinates and the sunflower

The same trap: $r = \mathrm{frac}(k\alpha)$ and $\theta = 2\pi\,\mathrm{frac}(k\alpha)$ put the points on an
Archimedean spiral.

![Points in a disc, four ways](figures/fields-disc.svg)

377 points: one formula; $R_2$ with a uniform $r$; the sunflower $r = \sqrt{(k + 1/2)/N}$, $\theta = 2\pi k\alpha$;
random points.

A uniform $r$ crowds the points in the centre: the area of a ring grows like $r$, so $r^2$ must be uniform, $r = \sqrt u$. With this fix the Fibonacci lattice becomes Vogel's sunflower of [the first article](golden-frogs.en.md#s7).
The map $(x, y) \mapsto (\sqrt x, 2\pi y)$ keeps areas, so everything said about the cells of a square holds for rings
cut into sectors: 987 seeds in 72 cells give 13–14 each (random points give 7 to 21).

## 4. Bumps: how many points fell into a cell

Put on each of the $10 \times 10$ cells a bar "points in the cell minus the mean". Random points give bumps about
$\sqrt{16} = 4$ high (6 to 26), the Fibonacci lattice almost a plane (15 to 18).

![Deviations from the average in the cells: random points and the Fibonacci lattice](figures/fields-bumps.svg)

1597 points, a bar is the points in a cell minus 15.97. Left random points, right the Fibonacci lattice.

The *discrepancy* is the largest difference between the number of points in a rectangle and $N \cdot$ its area. For
the Fibonacci lattice it is no bigger than the one-dimensional one of [the first article](golden-frogs.en.md#s4), so
it grows like $\log N$:

| $N$ | 89 | 377 | 987 | 4181 | 10 946 |
| --- | --- | --- | --- | --- | --- |
| Fibonacci lattice | 2.5 | 2.9 | 3.0 | 3.3 | 3.7 |
| $R_2$ | 5.6 | 9.2 | 7.1 | 11.0 | 9.5 |
| random (average of 5 runs) | 14.4 | 29.6 | 46.5 | 93.1 | 164.9 |

Rectangles with corners on a $48 \times 48$ grid. For random points the discrepancy grows like $\sqrt N$, for the lattice barely at all.

<details markdown="1"><summary>Proof: the lattice's discrepancy is at most the one-dimensional one</summary>

The rectangle $[a, b) \times [c, d)$ holds the lattice points with numbers $k$ from $\lceil aN - \frac12\rceil$ to
$\lceil bN - \frac12\rceil - 1$ for which $\mathrm{frac}(k\alpha) \in [c, d)$. The numbers are consecutive, and
counting from the first of them, $k = k_0 + i$, we get $\mathrm{frac}(k\alpha) = \mathrm{frac}(i\alpha + k_0\alpha)$:
the first $n = (b - a)N + O(1)$ golden points, turned by $k_0\alpha$. The turn takes the arc $[c, d)$ to an arc of the
same length. So the rectangle holds as many points as the first $n$ golden points have on an arc of length $d - c$,
and that number differs from $n(d - c)$ by at most the one-dimensional discrepancy $D_n$. The area of the rectangle
differs from $\frac nN(d - c)$ by at most $\frac1N$, which adds at most 1. [The first article](golden-frogs.en.md#s4)
shows that $D_n \le 2\log_\varphi n$. ∎

</details>

The order cannot be better: by W. Schmidt (1972) any $N$ points of a square have a rectangle with discrepancy $\ge c\log N$. The Fibonacci lattice was studied by S. Zaremba (1966): the continued fraction of $F_{m-1}/F_m$ is all ones.

## 5. The spectrum of points: white noise and "cleaner than white"

Split the bumps into frequencies, as in [the DFT article](fft.en.md). For an integer frequency $h = (h_1, h_2)$

$$S(h) = \frac1N \Bigl|\sum_{k<N} e^{2\pi i (h_1x_k + h_2y_k)}\Bigr|^2.$$

is the *structure factor*, the points' response to the wave $h$. For random points the sum wanders off by $\sqrt N$, and
$S(h) \approx 1$ everywhere: white noise.

![The structure factor: random points, R2 and the Fibonacci lattice](figures/fields-spectrum.svg)

$S(h)$ for $\lvert h_1\rvert, \lvert h_2\rvert \le 40$, 987 points, darker is bigger. Random points, $R_2$, the Fibonacci
lattice.

For golden points the sum is a geometric series (§2), and $S(h) \le \frac{1}{4N\lVert t\rVert^2}$, $t = h_1\alpha + h_2\beta$: the spectrum is almost empty. For the lattice of 987 points only six frequencies in the window respond, all
from Fibonacci numbers, $\pm(21, 21)$, $\pm(34, -13)$, $\pm(13, -34)$, but with $S(h) \approx N$. Around zero it is
empty: the set is *hyperuniform*, "cleaner than white noise".

Starting at $k_0$ instead of 0 only shifts every point by $k_0(\alpha, \beta)$ modulo 1, that is, along a *torus* (a
square with glued sides). Every window looks like every other; white noise is stationary only on average over runs.

## 6. A rough surface: a random field

A *random field* is a random height $f(x)$ at every point. It is *stationary* if its statistics depend only on the
shift. The *covariance* $C(d)$ is the mean product of heights at distance $d$; it falls from $\sigma^2$ to zero, and
where it has clearly fallen is the *correlation length* $\ell$. White noise (independent heights) looks unnatural:
on a real surface neighbours are at almost the same height.

A field is *Markov* if, given the neighbours, the height does not depend on the rest; that is not the same as
stationary. The simplest such field on a grid is Gaussian with the mean

$$\mathbb E\bigl[f_{ij} \mid \text{neighbours}\bigr] = \frac{f_{i-1,j} + f_{i+1,j} + f_{i,j-1} + f_{i,j+1}}{4 + \kappa^2},$$

(a small $\kappa$ means a long correlation; P. Whittle, 1954).

By the *Wiener–Khinchin theorem* the Fourier transform of the covariance is the spectral density $S(\omega)$. The
recipe from [the DFT article](fft.en.md#s6-3):

1. At every frequency $h$ take an independent complex normal number $\xi_h$ (white noise).
2. Multiply it by $\sqrt{S(h)}$.
3. Take the inverse FFT.

All the roughness is in $\sqrt{S(h)}$: a constant gives white noise, a bell $e^{-\lvert h\rvert^2}$ a smooth surface,
a power real roughness. A handy family is **the field $H$** (for height):

$$S_H(\omega) \propto \Bigl(1 + \ell^2\lvert\omega\rvert^2\Bigr)^{-(\nu + 1)}.$$

Three knobs: $\sigma$ the height of the bumps, $\ell$ their width, $\nu$ the smoothness (for $\nu > 1$ the profile is
smooth, for $\nu < 1$ the surface is a fractal of dimension $3 - \nu$; $\nu = \frac12$ is the Ornstein–Uhlenbeck
process).

![The three knobs of the field H: smoothness by rows, width by columns](figures/fields-knobs.svg)

The same random numbers: top to bottom $\nu = \frac12, \frac32, \frac52$, left to right $\ell = 2, 6, 18$ cells,
under each field its profile. The knobs are independent.

**Where it comes from.** The family was derived by the Swedish forest statistician Bertil Matérn (1917–2007) in his
1960 thesis, so the field $H$ is called the Matérn field (`Matern` in the listings); the case $\nu = 1$ was found by
Whittle in 1954. The Markov field on a grid with the spectrum $1/(\kappa^2 + 4\sin^2\frac{\pi h_1}{n} + 4\sin^2\frac{\pi h_2}{n})$ behaves on long waves like the field $H$ with $\nu = 0$.

![Four fields on a 64 × 64 torus](figures/fields-gallery.svg)

The same $\xi_h$ on a $64 \times 64$ torus, each with its profile: white noise; a Markov field ($\kappa = 0.1$); the
field $H$ with $\ell = 5$, $\nu = 1.5$; the field $H$ with $\ell = 16$, $\nu = 0.35$. The frequencies are integers,
so the fields close up on the torus.

## 7. A quasi-random surface

$\xi_h$ has two parts, a length and a phase. A random length (Rayleigh) makes the spectrum of each surface bumpy: from
almost zero to ten times the ordered one.

![The power of each frequency: random lengths and constant ones](figures/fields-periodogram.svg)

The power of the frequencies of a $64 \times 64$ field against $\lvert h\rvert$, dashed the ordered spectrum. Left
random $\xi_h$, right fixed lengths.

Fix $\lvert\xi_h\rvert = 1$. Phases $2\pi\,\mathrm{frac}(j\alpha)$ by the frequency's number are the trap of §2: a
linear phase is a shift, and all waves add up into one hump. The sums of a too even sequence are bounded, and a
surface needs sums of order $\sqrt N$.

![Phases: random, linear golden, quadratic golden](figures/fields-phases.svg)

The field $H$ with $\ell = 5$, $\nu = 1.5$: random phases, $\mathrm{frac}(j\alpha)$, $\mathrm{frac}(j^2\alpha)$.

The square of the number helps, $2\pi\,\mathrm{frac}(j^2\alpha)$: by H. Weyl (1916) it is uniform, yet its sums grow
like $\sqrt N$. The result is a deterministic surface with exactly the ordered spectrum.

![Sums of unit arrows: linear golden phases, quadratic ones, random ones](figures/fields-walks.svg)

1000 unit arrows at angles $2\pi\theta_j$, dashed the radius $\sqrt{1000}$. With $\mathrm{frac}(j\alpha)$ the sum
never goes beyond 1.3; with $\mathrm{frac}(j^2\alpha)$ and random angles it goes about 32 away.

```python
import numpy as np

def rough_torus(n, sigma, ell, nu, golden=False, seed=1):
    """A stationary field on an n x n torus: height sigma, correlation length ell (cells), smoothness nu."""
    hx, hy = np.fft.fftfreq(n) * n, np.fft.rfftfreq(n) * n        # half of the frequencies: the field is real
    r = np.hypot(*np.meshgrid(hx, hy, indexing="ij"))
    S = (1 + (2 * np.pi * r * ell / n) ** 2) ** -(nu + 1)        # the Matern spectrum
    S[0, 0] = 0
    if golden:                                                    # fixed amplitudes, phases frac(alpha * j^2)
        j = np.arange(S.size, dtype=np.float64).reshape(S.shape)
        Z = np.exp(2j * np.pi * (((np.sqrt(5) - 1) / 2 * j * j) % 1))
    else:                                                         # complex white noise
        rng = np.random.default_rng(seed)
        Z = rng.normal(size=S.shape) + 1j * rng.normal(size=S.shape)
    for c in (0, n // 2):                                         # these two columns pair up among themselves
        Z[n // 2 + 1:, c] = np.conj(Z[n // 2 - 1:0:-1, c])
        Z[[0, n // 2], c] = np.abs(Z[[0, n // 2], c])             # and these four are their own pairs
    f = np.fft.irfft2(np.sqrt(S) * Z, s=(n, n))
    f *= sigma / f.std()
    P = np.abs(np.fft.rfft2(f)) ** 2                              # what came out, frequency by frequency
    ratio = P[S > 0] / S[S > 0]
    return f, ratio / ratio.mean()

for golden in (False, True):
    f, ratio = rough_torus(256, sigma=1.0, ell=8, nu=1.5, golden=golden)
    c = np.mean(f * np.roll(f, 8, axis=0))                        # correlation 8 cells apart
    print(f"golden={golden!s:5}  std {f.std():.2f}  corr(8) {c:.2f} (Matern {2 / np.e:.2f})  "
          f"output/spectrum from {ratio.min():.3f} to {ratio.max():.2f}")
```

```text
golden=False  std 1.00  corr(8) 0.71 (Matern 0.74)  output/spectrum from 0.000 to 10.16
golden=True   std 1.00  corr(8) 0.73 (Matern 0.74)  output/spectrum from 1.000 to 1.00
```

The correlation at distance $\ell$ for the field $H$ with $\nu = 1.5$ is $(1 + 1)e^{-1} = 2/e \approx 0.74$; both surfaces
give it to within hundredths. `np.roll` works in the listing because the field closes up on the torus.

The price: the quasi-random surface is one pattern, stationary like the golden points of §5 (every window looks like
every other), not "by law". The heights are almost Gaussian, as in [the DFT article](fft.en.md#s6-3).

## 8. Closed surfaces: from a square to a torus

Each shape has its own waves (spherical harmonics, see [the sampling article](sampling.en.md#s4); Bessel functions),
but one recipe fits every shape: take a stationary field in the whole of space, a sum of $M$ cosines, and read it
at the points of the surface:

$$f(p) = \sigma\sqrt{\frac2M}\sum_{j<M}\cos(\omega_j\cdot p + \psi_j),$$

the frequencies $\omega_j$ follow the spectrum $S_H$, the phases $\psi_j$ are shuffled (M. Shinozuka's method,
1971; "random Fourier features"). There are no seams, since the height is a function of a point of space; the field
does not change under the turns and shifts that keep the shape; the knobs $\sigma$, $\ell$, $\nu$ are the same
(distance in a straight line, which does not matter while $\ell$ is much smaller than the radius of curvature).

The frequencies come from the three-dimensional golden sequence with steps $1/g, 1/g^2, 1/g^3$, $g \approx 1.2207$
the root of $x^4 = x + 1$: the worst covariance error at $M = 512$ is 0.025 against 0.08 for random ones. The phases
are $\mathrm{frac}(j^2\alpha)$ again; making them a fourth golden coordinate fails: near the origin the heights come
out half as large.

```python
import numpy as np

def golden_root(d):                               # x^(d+1) = x + 1: phi for d = 1, the plastic number for d = 2
    g = 1.0
    for _ in range(100):
        g = (1 + g) ** (1 / (d + 1))
    return g

def rough_space(sigma, ell, nu, M=512):
    """A Matern field in space, a sum of M cosines: returns height(points) for points of shape (..., 3), and W."""
    j = np.arange(M, dtype=np.float64)
    U = (0.5 + np.outer(j, golden_root(3) ** -np.arange(1.0, 4.0))) % 1   # 3-d golden points: the frequencies
    t = np.linspace(0, np.pi / 2, 4001)[1:-1]                    # |w| = tan(t) / ell, t with density sin^2 cos^(2nu-1)
    cdf = np.cumsum(np.sin(t) ** 2 * np.cos(t) ** (2 * nu - 1))
    w = np.tan(np.interp(U[:, 0], cdf / cdf[-1], t)) / ell
    z, a = 1 - 2 * U[:, 1], 2 * np.pi * U[:, 2]                  # direction: an even point on the sphere
    W = w[:, None] * np.stack([np.sqrt(1 - z * z) * np.cos(a), np.sqrt(1 - z * z) * np.sin(a), z], axis=1)
    phase = 2 * np.pi * (((np.sqrt(5) - 1) / 2 * j * j) % 1)    # phases frac(alpha j^2): nothing cancels
    return (lambda p: sigma * np.sqrt(2 / M) * np.cos(p @ W.T + phase).sum(axis=-1)), W

height, W = rough_space(sigma=0.05, ell=0.15, nu=1.5)

# the unit sphere, 20 000 points on the golden spiral, pushed out along the normal by the height
k = np.arange(20000)
z, a = 1 - 2 * (k + 0.5) / k.size, 2 * np.pi * k * (np.sqrt(5) - 1) / 2
P = np.stack([np.sqrt(1 - z * z) * np.cos(a), np.sqrt(1 - z * z) * np.sin(a), z], axis=1)
h = height(P)
surface = P * (1 + h)[:, None]
print(f"heights: mean {h.mean():+.4f}, std {h.std():.4f}")

# the same roughness everywhere: 12 caps around random centres
C = np.random.default_rng(3).normal(size=(12, 3))
C /= np.linalg.norm(C, axis=1)[:, None]
caps = [h[P @ c > 0.8].std() for c in C]
print(f"12 caps: std from {min(caps):.4f} to {max(caps):.4f}")

# the correlation the sum carries, at distance ell = 0.15 in 200 directions, against the Matern formula
D = np.random.default_rng(1).normal(size=(200, 3))
D /= np.linalg.norm(D, axis=1)[:, None]
c = np.cos(0.15 * D @ W.T).mean(axis=1)
print(f"corr(0.15) from {c.min():.3f} to {c.max():.3f}, Matern {2 / np.e:.3f}")
```

```text
heights: mean -0.0040, std 0.0512
12 caps: std from 0.0256 to 0.0494
corr(0.15) from 0.727 to 0.743, Matern 0.736
```

The points on the sphere are the sunflower of §3 pulled over the sphere: $z_k = 1 - \frac{2k + 1}{N}$, the angle
$2\pi k\alpha$ (equal strips in $z$ have equal areas, as Archimedes knew).

![A thousand points on a sphere: the golden spiral and random ones](figures/fields-sphere-points.svg)

1000 points on a sphere, the front half: the golden spiral and random points.

The correlation at distance $\ell$ in all 200 directions is the ordered $2/e \approx 0.74$; the spread in the caps
(0.026–0.049 against 0.051 overall) is like that of random runs. Three values of $\nu$ are enough: $\frac12$ stone,
$\frac32$ hills, $\frac52$ smooth waves.

### 8.1 Eight surfaces as one map

A shape is a *base surface*: a point $p(u, v)$ and the unit normal $n(u, v)$. The rough surface is

$$q(u, v) = p(u, v) + a\,\max\bigl(f(p(u, v)),\, 0\bigr)\,n(u, v).$$

Almost every object is made this way: a deterministic base surface and noise with linked neighbours. The base
surface is the sea level: below zero a smooth sea, its depth shown by colour; above, land raised along the normal. Map
colours by $f/\sigma$: deeps below $-1.4$, shallows, shore, forests up to 1, mountains up to 2, snow above. The sun
from the upper left: shadows, a glint, haze.

One field everywhere: $\ell = 0.14$, $\nu = 1.5$, 512 cosines, $a = 0.05$; the square, the disc and the ring are
pieces of one map. The generator is the sum of cosines above, a frequency decomposition, not interpolation from
samples: the golden numbers set not points on the surface but the frequencies (the three-dimensional golden sequence:
the length by the spectrum $S_H$, the direction over the sphere) and the phases $\mathrm{frac}(j^2\alpha)$. The kernel
$\frac{\sin x}{x}$ of §9 is only a model for comparison. $s(\theta, \varphi)$ is a point of the unit sphere, $\propto$ means "points the same way".

| Shape | What it looks like | Point $p$ | Normal $n$ |
| --- | --- | --- | --- |
| Square | <img src="projects/golden-fields/shape-square.png" alt="Square" width="180" height="180"> | $(u, v, 0)$, $\;u, v \in [-1, 1]$ | $(0, 0, 1)$ |
| Disc | <img src="projects/golden-fields/shape-disc.png" alt="Disc" width="180" height="180"> | $(r\cos t, r\sin t, 0)$, $\;r \in [0, 1]$, $t \in [0, 2\pi]$ | $(0, 0, 1)$ |
| Ring | <img src="projects/golden-fields/shape-ring.png" alt="Ring" width="180" height="180"> | the same, $r \in [\frac12, 1]$ | $(0, 0, 1)$ |
| Dish | <img src="projects/golden-fields/shape-dish.png" alt="Dish" width="180" height="180"> | $(r\cos t, r\sin t, k r^2)$, $\;k = 0.45$ | $\propto(-2kr\cos t, -2kr\sin t, 1)$ |
| Sphere | <img src="projects/golden-fields/shape-sphere.png" alt="Sphere" width="180" height="180"> | $R\,s(\theta, \varphi)$, $\;R = 0.9$ | $s(\theta, \varphi)$ |
| Egg | <img src="projects/golden-fields/shape-egg.png" alt="Egg" width="180" height="180"> | $(b s_x, b s_y, c s_z)$, $\;b = 0.75$, $c = 1.05$ | $\propto(s_x/b, s_y/b, s_z/c)$ |
| Cylinder | <img src="projects/golden-fields/shape-cylinder.png" alt="Cylinder" width="180" height="180"> | $(R\cos t, R\sin t, z)$, $\;R = 0.6$, $z \in [-0.85, 0.85]$ | $(\cos t, \sin t, 0)$ |
| Torus | <img src="projects/golden-fields/shape-torus.png" alt="Torus" width="180" height="180"> | $(R + r\cos v)(\cos u, \sin u, 0) + (0, 0, r\sin v)$, $\;R = 0.72$, $r = 0.3$ | $(\cos v\cos u, \cos v\sin u, \sin v)$ |

All eight shapes turning are shown at the very top of the article.

**Dedication.** The dish in the table is a parabolic antenna, the favourite surface of Alexander Sergeyevich
Mazmanishvili, the author's scientific supervisor. A very long time ago we tried together to draw random fields like
these on the antenna, the sphere, the cylinder and the doughnut. These pictures are a tribute to him. The bumps on
the antenna are what the birds dropped on it from above, and as the table shows, the birds spared no surface, not even the doughnut.

The pictures are drawn by [fields_render.py](https://github.com/krm-demo/krm-demo-org-site/blob/main/scripts/fields_render.py)
(NumPy only, with shadows; without the top 1.5% of the frequencies, to avoid moiré). The programs below draw the same
shapes more simply, in [Matplotlib](https://matplotlib.org/){: .tech}, without shadows.

<details markdown="1"><summary>Python: the common part — the field, raising the land, the colours</summary>

```python
import matplotlib.pyplot as plt
from matplotlib.colors import LinearSegmentedColormap

height, W = rough_space(sigma=1.0, ell=0.14, nu=1.5)          # rough_space: the listing above

# colours of a map by the height (in sigma): deep sea, sea, shallows, shore, lowland, forest, hills, rocks, snow
STOPS = [(-2.6, "#0e265c"), (-1.4, "#184ea0"), (-0.45, "#3e8ccd"), (-0.05, "#96c8e1"), (0.05, "#dece96"),
         (0.35, "#7ab260"), (0.95, "#388046"), (1.45, "#967a50"), (1.9, "#786048"), (2.3, "#eef0f4")]
MAP = LinearSegmentedColormap.from_list("map", [((h + 2.6) / 4.9, c) for h, c in STOPS])
LIGHT = np.array([-0.5, -0.6, 0.65]) / np.linalg.norm([-0.5, -0.6, 0.65])

def show(name, P, N, amp=0.05):
    """P, N: points and unit normals of a shape on a grid (nu, nv, 3); draws the rough shape into <name>.png."""
    h = height(P)                                                 # the field at the points of the shape
    S = P + amp * np.maximum(h, 0)[..., None] * N                 # the land rises along the normal, the sea stays flat
    n = np.cross(np.gradient(S, axis=0), np.gradient(S, axis=1))  # the normals of the rough surface
    n /= np.linalg.norm(n, axis=-1, keepdims=True) + 1e-12
    n = np.where((n * N).sum(-1, keepdims=True) < 0, -n, n)
    rgb = MAP((h + 2.6) / 4.9)[..., :3] * (0.35 + 0.65 * np.clip(n @ LIGHT, 0, None))[..., None]
    ax = plt.figure(figsize=(5, 5)).add_subplot(projection="3d")
    ax.plot_surface(*S.transpose(2, 0, 1), facecolors=rgb, rstride=1, cstride=1, linewidth=0, shade=False)
    lim = np.abs(S).max()
    ax.set(xlim=(-lim, lim), ylim=(-lim, lim), zlim=(-lim, lim))
    ax.set_box_aspect((1, 1, 1), zoom=1.3)
    ax.set_axis_off()
    plt.savefig(f"{name}.png", transparent=True, bbox_inches="tight")
    plt.close()
    # a seam: a side of the grid that meets its opposite side; the heights there are the same points' heights
    seams = [np.abs(h.take(0, a) - h.take(-1, a)).max() for a in (0, 1) if np.allclose(P.take(0, a), P.take(-1, a))]
    print(f"{name}: {h.size} points, sea {np.mean(h < 0):.0%}, peaks {amp * h.max():.3f}"
          + "".join(f", seam {s:.0e}" for s in seams))
```

</details>

<details markdown="1"><summary>Python: Square</summary>

```python
# square: p = (u, v, 0), n = (0, 0, 1)
u, v = np.meshgrid(np.linspace(-1, 1, 201), np.linspace(-1, 1, 201), indexing="ij")
P = np.stack([u, v, 0 * u], -1)
show("square", P, np.broadcast_to([0.0, 0.0, 1.0], P.shape))
```

```text
square: 40401 points, sea 49%, peaks 0.179
```

</details>

<details markdown="1"><summary>Python: Disc</summary>

```python
# disc: p = (r cos t, r sin t, 0), n = (0, 0, 1)
r, t = np.meshgrid(np.linspace(0, 1, 101), np.linspace(0, 2 * np.pi, 361), indexing="ij")
P = np.stack([r * np.cos(t), r * np.sin(t), 0 * r], -1)
show("disc", P, np.broadcast_to([0.0, 0.0, 1.0], P.shape))
```

```text
disc: 36461 points, sea 51%, peaks 0.179, seam 3e-15
```

</details>

<details markdown="1"><summary>Python: Ring</summary>

```python
# ring: the disc with r from 1/2 to 1
r, t = np.meshgrid(np.linspace(0.5, 1, 51), np.linspace(0, 2 * np.pi, 361), indexing="ij")
P = np.stack([r * np.cos(t), r * np.sin(t), 0 * r], -1)
show("ring", P, np.broadcast_to([0.0, 0.0, 1.0], P.shape))
```

```text
ring: 18411 points, sea 45%, peaks 0.179, seam 3e-15
```

</details>

<details markdown="1"><summary>Python: Dish</summary>

```python
# dish: p = (r cos t, r sin t, c r^2), n ~ (-2cr cos t, -2cr sin t, 1)
c = 0.45
r, t = np.meshgrid(np.linspace(0, 1, 101), np.linspace(0, 2 * np.pi, 361), indexing="ij")
P = np.stack([r * np.cos(t), r * np.sin(t), c * r * r], -1)
N = np.stack([-2 * c * r * np.cos(t), -2 * c * r * np.sin(t), np.ones_like(r)], -1)
show("dish", P, N / np.linalg.norm(N, axis=-1, keepdims=True))
```

```text
dish: 36461 points, sea 61%, peaks 0.151, seam 5e-15
```

</details>

<details markdown="1"><summary>Python: Sphere</summary>

```python
# sphere: p = R s, n = s, s = (sin th cos ph, sin th sin ph, cos th)
th, ph = np.meshgrid(np.linspace(0, np.pi, 181), np.linspace(0, 2 * np.pi, 361), indexing="ij")
s = np.stack([np.sin(th) * np.cos(ph), np.sin(th) * np.sin(ph), np.cos(th)], -1)
show("sphere", 0.9 * s, s)
```

```text
sphere: 65341 points, sea 46%, peaks 0.148, seam 4e-15
```

</details>

<details markdown="1"><summary>Python: Egg</summary>

```python
# egg (an ellipsoid): p = (a s_x, a s_y, c s_z), n ~ (s_x / a, s_y / a, s_z / c)
a, c = 0.75, 1.05
th, ph = np.meshgrid(np.linspace(0, np.pi, 181), np.linspace(0, 2 * np.pi, 361), indexing="ij")
s = np.stack([np.sin(th) * np.cos(ph), np.sin(th) * np.sin(ph), np.cos(th)], -1)
N = s / [a, a, c]
show("egg", s * [a, a, c], N / np.linalg.norm(N, axis=-1, keepdims=True))
```

```text
egg: 65341 points, sea 47%, peaks 0.175, seam 4e-15
```

</details>

<details markdown="1"><summary>Python: Cylinder</summary>

```python
# cylinder: p = (R cos t, R sin t, z), n = (cos t, sin t, 0)
R = 0.6
t, z = np.meshgrid(np.linspace(0, 2 * np.pi, 361), np.linspace(-0.85, 0.85, 171), indexing="ij")
N = np.stack([np.cos(t), np.sin(t), 0 * t], -1)
show("cylinder", R * N + np.stack([0 * t, 0 * t, z], -1), N)
```

```text
cylinder: 61731 points, sea 55%, peaks 0.141, seam 3e-15
```

</details>

<details markdown="1"><summary>Python: Torus</summary>

```python
# torus: p = (R + r cos v)(cos u, sin u, 0) + (0, 0, r sin v), n = (cos v cos u, cos v sin u, sin v)
R, r = 0.72, 0.3
u, v = np.meshgrid(np.linspace(0, 2 * np.pi, 361), np.linspace(0, 2 * np.pi, 181), indexing="ij")
N = np.stack([np.cos(v) * np.cos(u), np.cos(v) * np.sin(u), np.sin(v)], -1)
show("torus", N * r + np.stack([R * np.cos(u), R * np.sin(u), 0 * u], -1), N)
```

```text
torus: 65341 points, sea 52%, peaks 0.160, seam 4e-15, seam 2e-15
```

</details>

`seam` is the height difference across the seam, $10^{-15}$: there is no seam. The flat torus of §5–§7 cannot be
rolled into a doughnut without stretching, so the doughnut takes its field from space. About half is sea, the dish
61%: it lies in another piece of space.

### 8.2 One picture on screens of different sizes

<div class="wide-only">
<p>A raster has a fixed number of pixels, while screens ask for 180 to 1800. The sphere is drawn at five sizes: which file each width needs, and what one file for all screens does. Next to it a vector: SVG has no resolution.</p>
<iframe class="demo" src="projects/golden-fields/sizes.html?embed#en" title="One picture on screens of different sizes" loading="lazy"></iframe>
</div>
<p class="narrow-only">An interactive chapter on the sphere on different screens shows from 1100 pixels wide; it can be <a href="projects/golden-fields/sizes.html#en">opened on its own</a>.</p>

## 9. Directions: what a slice at an angle shows

*Isotropy* means the statistics do not depend on direction: a cut along an axis looks like one at 45°.

![Five fields and their correlation along an axis and along the diagonal](figures/fields-directions.svg)

Under each field its correlation up to 20 cells: solid along an axis, dashed along the diagonal.

- **A product** of one-dimensional processes, $e^{-\lvert d_x\rvert/\ell}\,e^{-\lvert d_y\rvert/\ell}$: along the
  diagonal the correlation falls $\sqrt2$ times faster, the map shows crosses. No isotropy.
- **A Markov field on a grid** ($\kappa = 0.2$) is almost isotropic: the Laplacian does not change under rotation.
- **The field $H$** ($\nu = \frac12$) depends only on $\lvert\omega\rvert$: the curves coincide.
- **$\frac{\sin x}{x}\cdot\frac{\sin y}{y}$** passes a square of frequencies and is not isotropic; the round kernel
  $\frac{J_1(r)}{r}$ is.

For golden points, tilt strips at an angle $\theta$ and find the worst deviation of the number of points (4181
points).

![The worst deviation in strips against the direction](figures/fields-directions-points.svg)

Circles at 10, 20 and 30 points: random points, the Fibonacci lattice, $R_2$, the sunflower.

Random points: 12–34 in every direction. The lattice: 1.3–2.3, but 23.5 along two rows. $R_2$: a few rays up to 19. The
sunflower: 5–13, almost a circle, as the golden angle keeps turning its rows. The more even a set, the more its
preferred directions show.

## 10. What none of the models can do

Our surfaces give roughness with a set height, width and smoothness, the same everywhere. What they cannot do:

1. **Asymmetric heights.** Gaussian hills and pits are mirror images; mountains have sharp peaks, lapped metal
   plateaus.
2. **Shapes.** Ridges and cracks rest on coordinated phases, and we shuffle them (§7).
3. **Different roughness in different places**: one set of knobs for the whole surface.
4. **Different scales**: one $\nu$, while the exponent of real relief changes with scale.
5. **Curvature**: with $\ell$ comparable to the radius one needs the theory of covariances on a sphere (I. Schoenberg,
   1942).
6. **Theorems**: the quasi-random surface of §7 has no analogue of $c\log N$; the higher-dimensional three distances
   (A. Haynes, J. Marklof, 2020) are harder than the stacks.
7. **Motion**: ripples on the sea change in time; the recipe is the same (frequencies in time), but the spectrum is set
   by the physics of waves.

## 11. What to choose

| task | choice |
| --- | --- |
| $N$ points in a square, $N$ known in advance | the Fibonacci lattice $\bigl(\frac{k + 1/2}{N}, \mathrm{frac}(k\alpha)\bigr)$ |
| points in a square added one at a time | $R_2$: steps $1/\rho$, $1/\rho^2$ |
| points in a disc | the sunflower: $r = \sqrt{(k + 1/2)/N}$, $\theta = 2\pi k\alpha$ |
| points on a sphere | the golden spiral: $z = 1 - \frac{2k + 1}{N}$, angle $2\pi k\alpha$ |
| a rough surface on a torus | the spectrum of the field $H$, inverse FFT (§6) |
| the same, with exactly the ordered spectrum | lengths 1, phases $\mathrm{frac}(j^2\alpha)$ (§7) |
| a rough surface on any shape | a field in space from $M$ cosines (§8) |
| the same in every direction | a spectrum depending only on $\lvert\omega\rvert$, not a product of one-dimensional ones (§9) |
| points with no special directions | the sunflower, not the lattice (§9) |
| white noise, "bumps" | only when they are what you need |

## 12. History

**Weyl, 1916**: uniformity of $\mathrm{frac}(k\alpha)$, of pairs and triples of such numbers, the criterion of §2 and
$\mathrm{frac}(k^2\alpha)$ for the phases of §7. **Roth, 1954; Schmidt, 1972**: the limit of evenness $c\log N$,
reached by the Fibonacci lattice. **Lattices**: N. Korobov (1959), E. Hlawka (1962), S. Zaremba (1966). **Sequences**:
J. Halton (1960), I. Sobol (1967), M. Roberts (2018, $R_d$ from the root of $x^{d+1} = x + 1$). **Random fields**:
P. Whittle (1954), B. Matérn (1960), M. Shinozuka (1971, sums of cosines), J. Besag (1974). **Graphics**: K. Perlin's
noise (1985, an Oscar in 1997) has the same power spectrum as the field $H$.

## References

- H. Weyl. Über die Gleichverteilung von Zahlen mod. Eins. Math. Annalen 77 (1916), 313–352.
- K. F. Roth. On irregularities of distribution. Mathematika 1 (1954), 73–79.
- W. M. Schmidt. Irregularities of distribution VII. Acta Arithmetica 21 (1972), 45–50.
- S. K. Zaremba. Good lattice points, discrepancy, and numerical integration. Ann. Mat. Pura Appl. 73 (1966), 293–317.
- J. H. Halton. On the efficiency of certain quasi-random sequences of points in evaluating multi-dimensional
  integrals. Numerische Mathematik 2 (1960), 84–90.
- I. M. Sobol. On the distribution of points in a cube and the approximate evaluation of integrals. USSR Comput.
  Math. Math. Phys. 7 (1967), 86–112.
- M. Roberts. The unreasonable effectiveness of quasirandom sequences (2018),
  [extremelearning.com.au](https://extremelearning.com.au/unreasonable-effectiveness-of-quasirandom-sequences/).
- P. Whittle. On stationary processes in the plane. Biometrika 41 (1954), 434–449.
- B. Matérn. Spatial variation. Meddelanden från Statens Skogsforskningsinstitut 49 (1960).
- M. Shinozuka. Simulation of multivariate and multidimensional random processes. J. Acoust. Soc. Am. 49 (1971),
  357–368.
- J. Besag. Spatial interaction and the statistical analysis of lattice systems. J. Royal Stat. Soc. B 36 (1974),
  192–236.
- K. Perlin. An image synthesizer. SIGGRAPH '85, Computer Graphics 19 (1985), 287–296.
- A. Rahimi, B. Recht. Random features for large-scale kernel machines. NIPS 2007.
- L. Kuipers, H. Niederreiter. Uniform Distribution of Sequences. Wiley, 1974.
- I. J. Schoenberg. Positive definite functions on spheres. Duke Math. J. 9 (1942), 96–108.
- A. Haynes, J. Marklof. Higher dimensional Steinhaus and Slater problems via homogeneous dynamics. Ann. Sci. ÉNS 53
  (2020), 537–557.
- N. G. de Bruijn, P. Erdős. Sequences of points on a circle. Proc. Akad. Wet. Amsterdam 51 (1949), 46–49.
