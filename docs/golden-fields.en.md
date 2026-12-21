# Golden points in the plane and rough surfaces

*A sequel to [The golden ratio for frogs and sunflowers](golden-frogs.en.md). There the golden ratio spread points
around a circle as evenly as anything can. Here the same points move to a square and into a disc, and then they turn
into rough surfaces: on a square, a disc, a ring, a dish, a sphere, an egg, a cylinder and a torus. Proofs are hidden under "Proof",
every listing was run (Python with [NumPy](https://numpy.org/){: .tech}), and under each one is what it printed.*

<details markdown="1" open><summary>Animation: the eight surfaces turn under a fixed sun</summary>

<video class="anim anim-light" src="projects/golden-fields/shapes-turn-light.mp4" poster="projects/golden-fields/shapes-turn-light.jpg" muted loop playsinline preload="none"></video>
<video class="anim anim-dark" src="projects/golden-fields/shapes-turn-dark.mp4" poster="projects/golden-fields/shapes-turn-dark.jpg" muted loop playsinline preload="none"></video>

The surfaces turn about the vertical axis while the light stays put: the shadows of the mountains creep over the
slopes, the glint slides over the sea, the inner side of the torus goes into shadow. A tap on the picture stops and restarts the turning. [Video](https://krm-demo.org/projects/golden-fields/shapes-turn-light.mp4).

</details>

**In short.** Put the golden formula into both coordinates and all points land on the diagonal: a square needs two
numbers, not one. The best pair is "time" $k/N$ along one axis and the golden point $\mathrm{frac}(k\alpha)$ along the
other; in a disc that is the sunflower. Then every cell holds almost exactly the average number of points, and the
error grows like $\log N$, while for random points it grows like $\sqrt N$. A rough surface is set not by a set of
points but by a spectrum: how much height each frequency gets. Two parameters, the height $\sigma$ and the correlation
length $\ell$, plus a third, the smoothness $\nu$, set the roughness, and the golden ratio helps twice: with the
frequencies and with the phases. That gives a surface on any closed shape, equally rough everywhere.

## 1. First on a line: halving and chance

In [the first article](golden-frogs.en.md#s6) the golden points $\mathrm{frac}(k\alpha)$ on a circle left at most three
distances between neighbours, and for every $N$ these distances piled up into golden stacks. Two other ways are worth a
comparison.

The first one is quasi-random too: halve the gaps. The number $k$ is written in binary and read backwards after the
point: $0, \frac12, \frac14, \frac34, \frac18, \dots$ It has a ladder of its own, $2^{-e}$, and at most two lengths at
a time. Its *binary stacks* are two hyperbolas too, $2 - \frac{2^e}{N}$ and $\frac{2^{e+1}}{N} - 1$, but their top is 100%: at
$N = 2^e$ all gaps are equal. Halving pulses: once per doubling of $N$ everything comes together into one length, then
falls apart into two again.

![Halving: the stacks for N from 2 to 128](figures/golden-stacks-bisection.svg)

Halving, every $N$ from 2 to 128: orange the gaps already split, blue the ones not split yet, green the moment
$N = 2^e$ when there is one length.

![Halving, one stack: the length 1/32 from N = 16 to N = 64](figures/golden-row-bisection.svg)

A slice through one stack of halving: the length $\frac1{32}$ from $N = 16$ to $N = 64$, its top 100% at $N = 32$.

The second way is chance. Random points have no ladder: their lengths are continuous. Put them into bins around the
rungs $\varphi^{-e}$ and draw the expected share. Instead of stacks there are low, wide ridges: a bin never gets more
than about 17.5% of the gaps (62% for the golden points), and a real random run also jumps around the expectation.

![Random points: the expected share of the gaps in each bin](figures/golden-stacks-random.svg)

Random points: the expected share of the gaps in each bin for $N$ from 2 to 89.

![Random points, one bin: a run and the expectation](figures/golden-row-random.svg)

One bin, around $\varphi^{-9}$, up to $N = 400$: grey bars are one random run, the line is the expectation
$(1 - a)^{N-1} - (1 - b)^{N-1}$, where $[a, b)$ are the edges of the bin.

**The longest gap.** If $N$ is known in advance, the best is to space the points evenly, every gap exactly $\frac1N$.
But the points arrive one by one, and the first $N$ of them must be good for every $N$. Then no sequence keeps exactly
$\frac1N$: N. de Bruijn and P. Erdős (1949) proved that for infinitely many $N$ the longest gap is at least
$\frac{1}{N\ln 2} \approx \frac{1.443}{N}$. Golden points keep it between $\frac{1.17}{N}$ and $\frac{1.89}{N}$
for every $N$: one and the same sawtooth, repeating at every factor $\varphi$. Halving gives exactly $\frac1N$ at the
powers of two and almost $\frac2N$ just before them. For random points the longest gap grows like $\frac{\ln N}{N}$.

![The longest and the shortest gap for every N](figures/fields-maxgap.svg)

$N$ times the longest gap (solid lines) and times the shortest gap (dashed), for every $N$ from 2 to 12 000; $N$ on a
log scale. Blue golden points, orange halving, grey random ones (the longest gap goes off the chart). The dashed line
1 is points evenly spaced, the dotted one the bound $1/\ln 2$. How this works in a real schedule, with the tests and
the queue at the throttle, is in [the private article on spreading runs over a slot](https://private.krm-demo.org/ai-plans-instr/articles/golden-offset.html), §4f.

**So the golden saw is smoother.** Its teeth are shorter and less sharp. A golden tooth rises from 1.17 to 1.89 and
drops by a factor $\varphi \approx 1.62$; a halving tooth rises from 1 to almost 2 and drops by half. The worst case is
1.89 for gold against 2, the swing 0.72 against 1. The golden teeth also come more often: a new one starts each time
$N$ grows $\varphi$ times, not twice, so each tooth is shorter along $N$ as well. On average
the two saws are almost the same (1.52 and 1.50 for $N$ from 16 to 4096), so gold wins not on average but on evenness:
for every $N$ the cover stays closer to the same, and the jumps are smaller.

These three ways, gold, halving and chance, come back below in the plane, in the spectrum and on surfaces, and every
time in the same roles: gold is the most even, halving is even but pulses, chance is lumpy.

## 2. A square: one formula for both axes

A point of a square has two coordinates. The simplest thing is the same golden formula for both:
$x_k = y_k = \mathrm{frac}(k\alpha)$. Each coordinate on its own is spread perfectly, but together they are always
equal, and all points land on the diagonal. Shifting one of them by a constant changes nothing: the points land on
segments parallel to the diagonal.

![377 points in a square, four ways](figures/fields-square.svg)

377 points in a square. From left to right: the same formula for $x$ and $y$; a pair of steps from the plastic
number; "time" $\frac{k + 1/2}{N}$ across and the golden point $\mathrm{frac}(k\alpha)$ up; random points.

So the second axis needs another step $\beta$, and such that no combination $h_1\alpha + h_2\beta$ with integers
$h_1, h_2$, not both zero, is an integer. With $\beta = \alpha$ this fails at once: $1\cdot\alpha - 1\cdot\beta = 0$.
For example, $\beta = \sqrt2 - 1$ works. But a pair made for two dimensions is better. The golden ratio has relatives:
the positive root of $x^{d+1} = x + 1$. For $d = 1$ that is $x^2 = x + 1$, that is $\varphi$, and for $d = 2$ it is
$x^3 = x + 1$, the *plastic number* $\rho \approx 1.3247$. The steps $\frac1\rho$ and $\frac1{\rho^2}$ give the
sequence M. Roberts called $R_2$ (the second picture).

<details markdown="1"><summary>Proof: why the pair $(\alpha, \beta)$ fills the square</summary>

Weyl's criterion: the points $(x_k, y_k)$ fill the square evenly if and only if for every integer pair
$(h_1, h_2) \ne (0, 0)$ the average $\frac1N\sum_{k<N} e^{2\pi i (h_1x_k + h_2y_k)}$ tends to zero. For
$x_k = \mathrm{frac}(k\alpha)$, $y_k = \mathrm{frac}(k\beta)$ it is a geometric series with ratio $e^{2\pi i t}$, where
$t = h_1\alpha + h_2\beta$:

$$\Bigl|\sum_{k<N} e^{2\pi i k t}\Bigr| = \left|\frac{\sin \pi N t}{\sin \pi t}\right| \le \frac{1}{2\lVert t\rVert},$$

where $\lVert t\rVert$ is the distance from $t$ to the nearest integer. If $t$ is not an integer, the sum is bounded
and the average tends to zero. If $t$ is an integer for some non-zero pair, every term is 1, the average is 1, and the
points sit on the lines $h_1x + h_2y = \text{const}$. ∎

</details>

There is a third way, the most even one, and we have met it already. Let "time" run across,
$x_k = \frac{k + 1/2}{N}$, and the golden point up, $y_k = \mathrm{frac}(k\alpha)$ (the third picture). It is the same
sequence as in [the first article](golden-frogs.en.md#s4), unrolled in time: the column of the square from $x = a$ to
$x = b$ holds the points numbered from $aN$ to $bN$. It is almost a lattice, the *Fibonacci lattice*: for $N = F_m$ it
is often written as $\bigl(\frac{k}{F_m}, \mathrm{frac}(\frac{k F_{m-1}}{F_m})\bigr)$, and that is a true lattice. The
number of points has to be known in advance, but nothing in a square is more even, as we will see.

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

In a disc a point has a radius $r$ and an angle $\theta$. The same trap: take $r = \mathrm{frac}(k\alpha)$ and
$\theta = 2\pi\,\mathrm{frac}(k\alpha)$, then $r = \frac{\theta}{2\pi}$, and all points land on one turn of an
Archimedean spiral (the first picture).

![Points in a disc, four ways](figures/fields-disc.svg)

377 points in a disc. From left to right: one formula for the radius and the angle; independent radius and angle from
$R_2$, but the radius uniform; the radius $\sqrt{(k + 1/2)/N}$ and the angle $2\pi k\alpha$, the sunflower; random
points with the right density.

The second trap is subtler. Take the radius and the angle independent, from the pair $R_2$, but the radius uniform on
$[0, 1]$. The points crowd in the centre: a ring of width $dr$ gets the same number of points, while its area
$2\pi r\,dr$ grows with $r$. For the points to follow the area, not $r$ but $r^2$ must be uniform: $r = \sqrt u$.

With this fix the Fibonacci lattice of §2 turns into the sunflower: $r_k = \sqrt{(k + 1/2)/N}$,
$\theta_k = 2\pi k\alpha$. That is Vogel's model from [the first article](golden-frogs.en.md#s7), only scaled to the
unit disc. The map $(x, y) \mapsto (r = \sqrt x, \theta = 2\pi y)$ keeps areas, so everything proved below about the
cells of a square holds for the "cells" of a disc too: rings of equal area cut into equal sectors. For example, the
987 seeds of a sunflower in 72 such cells (6 rings of 12 sectors, 13.7 on average) give 13 or 14 seeds in every cell.
Random points with the same density give from 7 to 21.

## 4. Bumps: how many points fell into a cell

Cut the square into $10 \times 10$ cells and stand a bar on each: "how many points fell here, minus the average". A
perfectly even set gives a plane. Random points give a bumpy surface with pits and hills of about $\sqrt{16} = 4$: the
cells hold from 6 to 26 points with an average of 16. The Fibonacci lattice gives almost a plane: from 15 to 18.

![Deviations from the average in the cells: random points and the Fibonacci lattice](figures/fields-bumps.svg)

1597 points, $10 \times 10$ cells, each bar the number of points in the cell minus 15.97 (blue up, orange down). Left
random points, right the Fibonacci lattice, on the same scale.

The height of these bumps is bounded by the very limit proved in [the first article](golden-frogs.en.md#s4). Take any
rectangle with sides along the axes, not necessarily a cell, and count by how much the number of points in it differs
from $N \cdot$ its area. That number is called the *discrepancy*. For the Fibonacci lattice the discrepancy of any
rectangle is at most that of the one-dimensional golden points, so it grows like $\log N$:

| $N$ | 89 | 377 | 987 | 4181 | 10 946 |
| --- | --- | --- | --- | --- | --- |
| Fibonacci lattice | 2.5 | 2.9 | 3.0 | 3.3 | 3.7 |
| $R_2$ | 5.6 | 9.2 | 7.1 | 11.0 | 9.5 |
| random (average of 5 runs) | 14.4 | 29.6 | 46.5 | 93.1 | 164.9 |

The largest discrepancy over all rectangles with corners on a $48 \times 48$ grid. For random points it grows like
$\sqrt N$ (120 times more points, 11 times the discrepancy), for the Fibonacci lattice barely at all.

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

The order cannot be better. W. Schmidt proved in 1972 that for any $N$ points in a square some rectangle has a
discrepancy of at least $c\log N$ (the same theorem the first article mentions: for sequences on a segment and for
sets in a square it is one and the same). S. Zaremba studied the Fibonacci lattice as a set with discrepancy of order
$\log N$ in 1966; the reason is the same as for the one-dimensional points: the continued fraction of $F_{m-1}/F_m$ is
all ones.

## 5. The spectrum of points: white noise and "cleaner than white"

The bumps are easy to split into frequencies, like a signal in [the DFT article](fft.en.md). For every integer
frequency $h = (h_1, h_2)$ compute

$$S(h) = \frac1N \Bigl|\sum_{k<N} e^{2\pi i (h_1x_k + h_2y_k)}\Bigr|^2.$$

This is the *structure factor*: how strongly the points "answer" a wave of frequency $h$. For random points the terms
are independent random turns, their sum wanders like a drunkard and gets about $\sqrt N$ away, so $S(h) \approx 1$ at
every frequency. That is white noise: all frequencies alike.

![The structure factor: random points, R2 and the Fibonacci lattice](figures/fields-spectrum.svg)

$S(h)$ for $\lvert h_1\rvert, \lvert h_2\rvert \le 40$, 987 points; the darker, the larger (black is 2 and more), the
circle is the centre, $h = 0$. Left random points, middle $R_2$, right the Fibonacci lattice.

For the golden points the sum is a geometric series (the proof in §2), it never gets further than
$\frac{1}{2\lVert t\rVert}$, and $S(h) \le \frac{1}{4N\lVert t\rVert^2}$, where $t = h_1\alpha + h_2\beta$. At almost
every frequency that is tiny, and the spectrum is almost empty. Only the few frequencies where $t$ is almost an integer
answer, and then strongly. The Fibonacci lattice of 987 points has just six of them in the window of the picture, and
all six are made of Fibonacci numbers: $\pm(21, 21)$, $\pm(34, -13)$ and $\pm(13, -34)$. There all 987 waves add up in
phase, and $S(h) \approx N$. Around zero is an empty disc: at long wavelengths the points show no unevenness at all.
Such sets are called *hyperuniform*; that is the exact meaning of "cleaner than white noise".

Stationarity shows here too. Start the golden sequence not at $k = 0$ but at $k_0$, and all points move by the same
vector $k_0(\alpha, \beta)$ modulo 1: the same picture, only shifted. A shift modulo 1 is a shift on a *torus*: a
square whose right side is glued to its left side and its top to its bottom. On the torus the golden set has no edge
and no special place, and any window looks like any other. White noise is stationary too, but only on average over all
runs; any single picture of it has its own random clumps.

## 6. A rough surface: a random field

The bumps of §4 are a surface that came out by chance. Now let us build a surface on purpose: a height $f(x)$ at every
point of a square, a disc or a sphere. A random function of a point is called a *random field*.

A field is *stationary* if its statistics do not depend on the place: the mean height, the spread of heights and the
link between the heights of two points depend only on the shift between the points. That link is the *covariance*
$C(d)$: the average product of the heights of two points at distance $d$. Neighbours have similar heights, distant
points do not, so $C(d)$ falls from $\sigma^2$ at $d = 0$ to zero. The distance at which it drops noticeably is the
*correlation length* $\ell$.

Two different kinds of independence are easy to confuse here. For a set of points (§2) the *coordinates* $x$ and $y$
of one point must not be linked, or the points land on a line. For a surface what matters is the link between the
*heights* of neighbouring points. White noise, heights independent in every cell, looks unnatural exactly because it
has no such link: on a real surface neighbouring points are at almost the same height.

Another word often confused with stationarity is a *Markov field*. A field is Markov if the height at a point, given
the heights of its neighbours, does not depend on anything else. This is about how far the direct link reaches, not
about whether everything is alike in different places: there are stationary fields that are not Markov, and Markov
fields that are not stationary. The simplest stationary Markov field on a grid: given the four neighbours, the height
at a point is Gaussian, with a constant spread and the mean

$$\mathbb E\bigl[f_{ij} \mid \text{neighbours}\bigr] = \frac{f_{i-1,j} + f_{i+1,j} + f_{i,j-1} + f_{i,j+1}}{4 + \kappa^2},$$

that is, a little below the neighbours' average; a small $\kappa$ means a long correlation. P. Whittle showed in 1954
how such fields relate to continuous ones.

A stationary field is best described by its spectrum. The *Wiener–Khinchin theorem*: the Fourier transform of the
covariance $C(d)$ is the spectral density $S(\omega)$, how much of the variance sits at each frequency. Hence a recipe
that [the DFT article](fft.en.md#s6-3) had almost ready:

1. At every frequency $h$ take an independent complex normal number $\xi_h$ (white noise).
2. Multiply it by $\sqrt{S(h)}$.
3. Take the inverse FFT.

The result is a stationary Gaussian field with spectrum $S$ and covariance $C$. All the roughness sits in the factor
$\sqrt{S(h)}$. If it is constant, the result is white noise. If it falls like a bell, $e^{-\lvert h\rvert^2}$, the
surface is infinitely smooth: the bell crushes all high frequencies, and the picture comes out smooth. If it falls like a power, real roughness appears.

In practice one family of spectra is enough. A field with this spectrum we call **the field $H$** (for height):

$$S_H(\omega) \propto \Bigl(1 + \ell^2\lvert\omega\rvert^2\Bigr)^{-(\nu + 1)}.$$

It has exactly the three knobs one needs:

- $\sigma$, the spread of heights (the typical height of a bump);
- $\ell$, the correlation length (the typical width of a bump);
- $\nu$, the smoothness. For $\nu > 1$ the profile is smooth and can be differentiated; for $\nu < 1$ the surface is a
  fractal of dimension $3 - \nu$, and the smaller $\nu$, the more fine ripple. The profile for $\nu = \frac12$ is the
  Ornstein–Uhlenbeck process.

![The three knobs of the field H: smoothness by rows, width by columns](figures/fields-knobs.svg)

The same random numbers, nine fields $H$. Top to bottom the smoothness $\nu = \frac12, \frac32, \frac52$, left to
right the width $\ell = 2, 6, 18$ cells; under each field is its profile. Downwards the fine ripple goes away while the
big hills stay in place; to the right the hills grow while the ripple stays the same. The knobs are independent, and
each one does its own job.

**Where it comes from.** The Swedish statistician Bertil Matérn (1917–2007) worked at the Forestry Research Institute
and studied how alike neighbouring plots of forest are: how many trees and how much timber they hold. In his 1960
thesis "Spatial variation" he derived this family, and in the literature the field $H$ is called the Matérn field (in
the listings below, `Matern`). The special case $\nu = 1$ had been found by Whittle in 1954.

The Markov field on a grid belongs to this family too: its spectrum
$1/(\kappa^2 + 4\sin^2\frac{\pi h_1}{n} + 4\sin^2\frac{\pi h_2}{n})$ behaves at long wavelengths like the field $H$ with $\nu = 0$, the roughest one there is. Whittle showed that the field $H$ with $\nu = 1$ in the plane is Markov too, only its
"neighbours" are the neighbours of neighbours.

![Four fields on a 64 × 64 torus](figures/fields-gallery.svg)

Four fields with the same $\sigma$ and the same random numbers $\xi_h$, on a $64 \times 64$ torus; more colour means
higher. Under each is the profile along the middle row (dashed). From left to right: white noise; the Markov field
($\kappa = 0.1$); the field $H$ with $\ell = 5$, $\nu = 1.5$; with $\ell = 16$, $\nu = 0.35$, big hills covered with fine ripple.

Since the frequencies are integers, all these fields close up by themselves: the right edge of the square runs into the
left one, the top into the bottom. A square with such fields is a torus, the same one as in §5.

## 7. A quasi-random surface

In the recipe of §6 the chance sits in the numbers $\xi_h$, and each has two parts: a length and a phase. The length
$\lvert\xi_h\rvert$ follows Rayleigh's distribution, and because of it the spectrum of each single surface does not
match the one ordered: it is bumpy, just like the cells of random points in §4. At each frequency the power comes out
anywhere from almost zero to ten times the ordered one and more.

![The power of each frequency: random lengths and constant ones](figures/fields-periodogram.svg)

The power of each frequency of a $64 \times 64$ field against the size of the frequency $\lvert h\rvert$; dashed is the
ordered spectrum of the field $H$. Left $\xi_h$ random, right the lengths constant: every point lies on the dashed line.

The length can simply be fixed: $\lvert\xi_h\rvert = 1$. That leaves the phases, and here the golden ratio needs care.
Number the frequencies row by row, $j = 0, 1, 2, \dots$, and take the phase $2\pi\,\mathrm{frac}(j\alpha)$. That is
exactly the trap of §2 in a new guise: the phase is a linear function of the frequency, and a linear phase is a shift.
All waves add up at one point into a huge hump; instead of a surface there is one peak copied over the torus. A
sequence that is too even cancels itself: its sums are bounded (§2), while a surface needs sums of order $\sqrt N$,
like those of random numbers.

![Phases: random, linear golden, quadratic golden](figures/fields-phases.svg)

The same lengths, the field $H$ with $\ell = 5$, $\nu = 1.5$. Left random phases; middle $\mathrm{frac}(j\alpha)$, the whole surface
gathered into a few patterns; right $\mathrm{frac}(j^2\alpha)$.

The square of the number helps: the phase $2\pi\,\mathrm{frac}(j^2\alpha)$. H. Weyl proved in 1916 that
$\mathrm{frac}(j^2\alpha)$ fills a segment evenly too, but its sums grow roughly like $\sqrt N$, like those of random
numbers, and the surface looks natural. The result is a deterministic surface whose spectrum is exactly the one
ordered, not the one ordered on average.

![Sums of unit arrows: linear golden phases, quadratic ones, random ones](figures/fields-walks.svg)

Add up, one after another, 1000 arrows of length 1 turned by the angles $2\pi\theta_j$; the orange dot is where the sum
ends, the dashed circle has radius $\sqrt{1000}$. Left $\theta_j = \mathrm{frac}(j\alpha)$: the arrows go round the
circle so evenly that the sum never gets further than 1.3 from the start, and the whole line has shrunk into a dot.
Middle $\mathrm{frac}(j^2\alpha)$, right random angles: both sums wander like a drunkard and get about
$\sqrt{1000} \approx 32$ away. A surface needs exactly this kind of spread.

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

What it costs. A random field is stationary "in law": among all its runs no place is special. A quasi-random surface is
one single pattern, and it is stationary in the same sense as the golden points of §5: any window of it is
statistically like any other. Its heights are almost Gaussian, for the same reason as in
[the DFT article](fft.en.md#s6-3): the height at a point is a sum of thousands of waves with "shuffled" phases.

## 8. Closed surfaces: from a square to a torus

Each shape has waves of its own: sines on a torus, spherical harmonics on a sphere (see [the sampling
article](sampling.en.md#s4)), Bessel functions in a disc. But one recipe fits every shape.

Take a stationary field not on the surface but in the whole of space, and simply look at its values at the points of
the surface. A field in space is easy to build as a sum of $M$ cosines:

$$f(p) = \sigma\sqrt{\frac2M}\sum_{j<M}\cos(\omega_j\cdot p + \psi_j),$$

where the frequencies $\omega_j$ are points spread through space with the density of the spectrum $S_H$, and the
phases $\psi_j$ are shuffled. On average such a field has the covariance of the field $H$ (M. Shinozuka's method, 1971; in
machine learning, "random Fourier features"). The rest comes by itself:

- **closed**: the height is a function of a point of space, so the surface has no seams, wherever it closes up;
- **stationary**: on a sphere the field does not change under rotations, on a cylinder under rotations about the axis
  and shifts along it, on flat pieces under shifts; on a dish the roughness is the same in terms of distances in space;
- **the parameters** are the same: $\sigma$, $\ell$, $\nu$. The distance here is the straight one, not the one along the
  surface, but while $\ell$ is much smaller than the radius of curvature, the difference does not show.

The golden ratio helps twice. The frequencies are points in three dimensions, and it pays to take them from the
three-dimensional golden sequence: the steps $1/g, 1/g^2, 1/g^3$, where $g \approx 1.2207$ is the root of
$x^4 = x + 1$. The first coordinate sets the size of the frequency, the other two its direction, even on the sphere.
The covariance the sum carries is then more accurate than with random frequencies: the worst deviation from the formula is 0.05 against 0.12 on average for random ones at $M = 256$, and 0.025 against 0.08 at $M = 512$. The phases
are quadratic again, $\mathrm{frac}(j^2\alpha)$. If the phases were the fourth coordinate of the same golden sequence,
the sum would approximate not the field but its mean, that is zero: near the origin the heights come out almost half
of those ordered, and the roughness builds up only far away.

Here is the field in code, with a check on the unit sphere:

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

The points on the sphere are golden too: $z_k = 1 - \frac{2k + 1}{N}$ and the angle $2\pi k\alpha$. That is the
sunflower of §3, pulled over the sphere by the same area-keeping map: equal strips in $z$ have equal areas on a sphere
(Archimedes knew that).

![A thousand points on a sphere: the golden spiral and random ones](figures/fields-sphere-points.svg)

1000 points on a sphere, the front half visible. Left the golden spiral: the points go in even rows of spirals, like the
seeds of a sunflower. Right random ones: clumps and bald patches, like random points in a square.

The correlation of heights at distance $\ell$ is
the ordered one in all 200 directions: $2/e \approx 0.74$. The spread of heights within the caps (from 0.026 to 0.049
against 0.051 overall) is of the same size as for random runs: a cap holds only a few dozen bumps, and some caps come
out smoother than others.

A surface "to order" means choosing three numbers: $\sigma$ (how high), $\ell$ (how wide) and $\nu$ (how smooth). Three
values of $\nu$ are enough: $\frac12$ for rough stone, $\frac32$ for hills, $\frac52$ and more for smooth waves.

### 8.1 Eight surfaces as one map

One recipe fits every shape. A shape is a *base surface*: a smooth point $p(u, v)$ given by a formula, and the unit
normal $n(u, v)$ there. Noise is laid onto the base surface: the height is the value of the field $f$ at that point of
space, and the rough surface is

$$q(u, v) = p(u, v) + a\,\max\bigl(f(p(u, v)),\, 0\bigr)\,n(u, v).$$

Almost every object around us is made this way: a deterministic base surface and noise laid onto it, whose
neighbouring points are tied to each other (here by the covariance of the field $H$). The base surface is the mean line
of the noise, the sea level. Where the field is below zero there is sea: the surface stays smooth, and only the colour shows the depth. Where it is
above, there is land: the point rises along the normal. The colours are those of a map, by the height $f$ in units of
$\sigma$: dark blue deeps below $-1.4$, light blue shallows, a yellow shore at zero, green lowlands and forests up to
$1$, brown mountains up to $2$ and snow above. The light is parallel, from the upper left, like sunlight: mountains cast
shadows, the sea has a glint, and the far side of a shape sinks a little into haze.

The field is the same everywhere: $\ell = 0.14$, $\nu = 1.5$, 512 cosines, the land raised by $af$ with $a = 0.05$.
So the square, the disc and the ring are pieces of one map: they share the snowy mountain on the left. For the sphere
and the egg $s(\theta, \varphi) = (\sin\theta\cos\varphi, \sin\theta\sin\varphi, \cos\theta)$ is a point of the unit
sphere, and $\propto$ means "points the same way": the normal after dividing by its length.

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
the antenna are what the birds dropped on it from above, and as the table shows, the birds spared no one.

The pictures are drawn by the program [fields_render.py](https://github.com/krm-demo/krm-demo-org-site/blob/main/scripts/fields_render.py)
(NumPy only: its own shadows, glints and haze; the sum leaves out the highest one and a half per cent of the frequencies, since ripples finer than a pixel draw moiré). The programs below build the same surfaces from the formulas of the
table and draw them more simply, with [Matplotlib](https://matplotlib.org/){: .tech}: with the colours and the light,
but without shadows. The common part is one, and each shape keeps three to five lines.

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

The line `seam` checks the closing up. The grid of an angle starts and ends at the same point, and the heights there
agree to $10^{-15}$, that is up to rounding: there is no seam, because the height is a function of a point of space,
not of the parameters $u, v$. A torus has two such "seams", along both angles. The torus is here for a reason: the square with glued sides of
[§5](golden-fields.en.md#s5)–§7 is the same torus, only flat. It cannot be rolled into a doughnut in ordinary space
without stretching, so the doughnut gets its field by the common recipe, from space, not as sines with the period of the
square. The share of sea is about one half, as
it should be for a field with mean 0; the dish has 61%: it lies in another piece of space, and there is more sea
there.

### 8.2 One picture on screens of different sizes

<div class="wide-only">
<p>The pictures of this chapter are raster: a file has a fixed number of pixels. On a phone the sphere takes about 180 pixels across, on a large monitor it could take 600, and a screen of density 2× or 3× asks for two or three times as many pixels of the file. Below, the sphere of the table is drawn five times, each time anew at its own size. You can see which file each width needs and what happens with one file for all screens. Next to it, for comparison, a vector picture: SVG has no resolution at all, which is why the charts of this article are made that way.</p>
<iframe class="demo" src="projects/golden-fields/sizes.html?embed#en" title="One picture on screens of different sizes" loading="lazy"></iframe>
</div>
<p class="narrow-only">Here is a chapter with an interactive picture: how one sphere looks on screens of different widths and densities, raster against vector. It is shown on screens at least 1100 pixels wide, that is on a laptop or a monitor; it can also be <a href="projects/golden-fields/sizes.html#en">opened on its own</a>.</p>

## 9. Directions: what a slice at an angle shows

Stationarity means that the statistics do not depend on the place. There is a second property, *isotropy*: the
statistics do not depend on the direction, and a slice of the surface along an axis looks like a slice at 45°. Many
simple models lack it.

![Five fields and their correlation along an axis and along the diagonal](figures/fields-directions.svg)

Five fields from the same random numbers. Under each is the correlation of heights at distances up to 20 cells: solid
along an axis, dashed along the diagonal, thin dashed the level $\frac12$. From left to right: the product of two
one-dimensional Markov processes; the Markov field on a grid ($\kappa = 0.2$); the field $H$ with $\nu = \frac12$;
white noise smoothed by the two-dimensional $\frac{\sin x}{x}$; the same with a round kernel.

- **The product.** The simplest way to make a field out of a one-dimensional process is to multiply two of them: the
  covariance $e^{-\lvert d_x\rvert/\ell}\,e^{-\lvert d_y\rvert/\ell}$. A slice along an axis gives the original
  one-dimensional process with all its properties, while along the diagonal the correlation falls $\sqrt2$ times
  faster, $e^{-\sqrt2\,r/\ell}$. The lines of equal correlation are diamonds, and the map shows crosses along the axes.
  No isotropy.
- **The Markov field on a grid** is almost isotropic. It approximates an equation with the Laplacian, and the Laplacian
  does not change under rotations. The axis differs from the diagonal only at a distance of one or two cells (the step
  at the start of the curve).
- **The field $H$** depends only on the length of the frequency $\lvert\omega\rvert$, so the curves coincide.
- **$\frac{\sin x}{x}$ in the plane.** Samples of white noise multiplied by $\frac{\sin x}{x}\cdot\frac{\sin y}{y}$, as
  in the sampling theorem, give a field with a square band of frequencies. Along the diagonal the square lets through
  waves $\sqrt2$ times more frequent than along the axes, and the side lobes of the correlation on the axis and on the
  diagonal differ. Its round relative, $\frac{J_1(r)}{r}$ (the shape of the spot of light behind a round lens), lets
  through a disc of frequencies and is isotropic.

And the golden points? Take 4181 points, tilt strips as wide as the mean spacing by an angle $\theta$, and find the
worst deviation of the number of points in a strip from the expected one.

![The worst deviation in strips against the direction](figures/fields-directions-points.svg)

The deviation in strips against the direction, in polar coordinates; the circles are 10, 20 and 30 points. From left to
right: random points, the Fibonacci lattice, $R_2$, the sunflower.

Random points deviate by 12 to 34 in every direction. The Fibonacci lattice gives 1.3 to 2.3 almost everywhere, but
23.5 in two directions: the lattice points stand in rows, and a strip along a row is either full of points or empty.
$R_2$ has a few such rays, up to 19. The sunflower is the most even over directions: 5 to 13, almost a circle, because
the golden angle keeps turning its rows. So the golden points are even in almost every direction, but not in all, and
the more even the set, the more visible its special directions: a lattice is still a lattice.

## 10. What none of the models can do

All the surfaces of this article are good at one thing: roughness of a given height, width and smoothness, the same
everywhere and in every direction. Real surfaces are more complex, and here is what none of our models achieved.

1. **Asymmetric heights.** All fields here are Gaussian, their hills and pits are mirror images. Mountains have sharp
   peaks and gentle valleys, lapped metal the opposite: flat plateaus and rare scratches. The spectrum does not set the
   skew of the heights.
2. **Shapes.** The spectrum sets only the covariance. Ridges, river beds, cracks and edges rest on phases that agree,
   and we shuffle them (§7). Two surfaces with one spectrum can look quite different.
3. **Different roughness in different places.** Our knobs are the same over the whole surface. A real mountain has
   smooth valleys and rough slopes, and the Earth itself is not stationary.
4. **Different scales.** Our smoothness $\nu$ is one for all scales, while the exponent of real terrain changes with
   the scale and even with the height.
5. **Curvature.** On the sphere and the dish the distances were measured in straight lines. When $\ell$ is comparable
   to the radius, that is another model, and which covariances are allowed on a sphere at all is decided by a theory of
   its own (I. Schoenberg, 1942).
6. **Theorems for quasi-random surfaces.** For points we have a theorem: the discrepancy is at most $c\log N$. For the
   quasi-random surface of §7 there is no such theorem: we only checked that the spectrum is exact and the caps are
   alike. How even a deterministic surface with a given spectrum can be is an open question for us. There are also
   higher-dimensional generalisations of the three-distance theorem (A. Haynes and J. Marklof, 2020), but they are
   built in a more complex way than the golden stacks.
7. **Motion.** Ripples on the sea are noise that changes continuously in time, and neighbouring moments are tied just
   as neighbouring points are. All our fields are frozen. A field in space and time is built by the same recipe
   (frequencies in time join the frequencies in space), but its spectrum is decided by the physics of waves, not by
   statistics.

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

**Weyl, 1916.** Hermann Weyl proved that $\mathrm{frac}(k\alpha)$ fills a segment evenly for any irrational $\alpha$,
and pairs and triples of such numbers fill a square and a cube when the steps are independent over the rationals. The
same paper has Weyl's criterion from §2 and the evenness of $\mathrm{frac}(k^2\alpha)$, on which the phases of §7 rest.

**Roth, 1954; Schmidt, 1972.** Klaus Roth showed that no $N$ points in a square can be more even than a certain limit;
Wolfgang Schmidt sharpened the limit to $c\log N$, and the Fibonacci lattice reaches it.

**Lattices, 1959–1966.** Nikolai Korobov (1959) and Edmund Hlawka (1962) proposed computing integrals over "good
lattices" instead of random points. Stanisław Zaremba showed in 1966 that the Fibonacci lattice in a square is one of
the best.

**Sequences, 1960–1967.** John Halton (1960) extended the halving of §1 to several axes with different bases, Ilya
Sobol (1967) built sequences that are still the standard of quasi-Monte Carlo. In 2018 Martin Roberts noticed that $d$
dimensions need just one number, the root of $x^{d+1} = x + 1$, and called the resulting sequence $R_d$.

**Random fields, 1954–1974.** Peter Whittle (1954) studied stationary processes in the plane and linked Markov fields
on a grid with continuous ones. Bertil Matérn, in his 1960 thesis on forest plots, proposed a family of covariances with
three parameters. Masanobu Shinozuka (1971) built random surfaces as sums of cosines for strength calculations, and
Julian Besag (1974) gave a general theory of Markov fields on a grid.

**Computer graphics, 1985.** Ken Perlin invented the noise that still draws clouds, marble and mountains; it won him a
technical Academy Award in 1997. A sum of several copies of Perlin noise at different scales has the same power-law
spectrum as the field $H$.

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
