# The area under the bell curve, through the volume of a bell

*Why the area under $e^{-x^2/2}$ is $\sqrt{2\pi}$ although the function has no elementary antiderivative: square the integral and compute the volume of a bell in two ways. Along the way: where de Moivre found the bell, who really evaluated the integral first, why every country calls it by a different name, and what the Gaussian bell sounds like. The rigorous bounds are hidden under "Proof".*

**In short.** Let $I = \int_{-\infty}^{\infty} e^{-x^2/2}\,dx$. Then $I^2$ is the volume under the surface $z = e^{-(x^2+y^2)/2}$. Cut the bell by planes $x = \mathrm{const}$, and the volume is $I \cdot I$. Cut it into thin cylindrical walls around the axis, and each wall gives $2\pi r\,e^{-r^2/2}\,dr$, which integrates in one line: the volume is $2\pi$. So $I = \sqrt{2\pi}$, and $\frac{1}{\sqrt{2\pi}}\,e^{-x^2/2}$ is a probability density: the area under it is one.

## 0. The problem and the answer

The Gaussian $e^{-x^2/2}$ is in the normal distribution, in the de Moivre–Laplace theorem and in the central limit theorem. To make it a probability density, the area under it has to be normalised, so we need

$$
I = \int_{-\infty}^{\infty} e^{-x^2/2}\,dx .
$$

The usual road through an antiderivative is closed here. Liouville proved that the antiderivative of $e^{-x^2}$ is not an elementary function: it got a name of its own, the error function $\mathrm{erf}$. Still, the integral over the whole line can be computed exactly.

> **Answer.**
> $$\int_{-\infty}^{\infty} e^{-x^2/2}\,dx = \sqrt{2\pi}, \qquad \frac{1}{\sqrt{2\pi}}\int_{-\infty}^{\infty} e^{-x^2/2}\,dx = 1 .$$
> An equivalent form: $\int_{-\infty}^{\infty} e^{-x^2}\,dx = \sqrt{\pi}$. In Russia it is called the Euler–Poisson integral (§6).

## 1. The volume of the bell, two ways

Put a bell of height $z = e^{-(x^2+y^2)/2}$ over the $(x, y)$ plane and compute its volume $V$. The bell is round: the height depends only on the distance $r = \sqrt{x^2+y^2}$ from the axis.

![Left: the bell cut by a plane x = const; right: the same bell and a thin cylindrical wall of radius r](figures/gauss-bell.svg)

Left: a slice by the plane $x = \mathrm{const}$; right: a cylindrical wall of radius $r$. The same volume is made of slices or of walls. The bell is glass: the slice and the wall show through it, nothing is cut away.

**Slices.** The height factors into a product: $e^{-(x^2+y^2)/2} = e^{-x^2/2}\cdot e^{-y^2/2}$. So the area of the slice at a fixed $x$ is

$$
\int_{-\infty}^{\infty} e^{-x^2/2}\,e^{-y^2/2}\,dy = e^{-x^2/2}\cdot I ,
$$

and the slices add up to

$$
V = \int_{-\infty}^{\infty} e^{-x^2/2}\cdot I\,dx = I^2 .
$$

**Walls.** A thin wall of radius $r$ and thickness $dr$ has the height $e^{-r^2/2}$, the circumference $2\pi r$ and the volume $2\pi r\,e^{-r^2/2}\,dr$. The factor $r$ is exactly what was missing: $r\,e^{-r^2/2}$ does have an antiderivative, $-e^{-r^2/2}$. Therefore

$$
V = \int_0^{\infty} 2\pi r\,e^{-r^2/2}\,dr = 2\pi\Big[-e^{-r^2/2}\Big]_0^{\infty} = 2\pi .
$$

**Result.** $I^2 = 2\pi$ and $I > 0$, so $I = \sqrt{2\pi}$.

Textbooks write the same with polar coordinates $x = r\cos\varphi$, $y = r\sin\varphi$ and the Jacobian $dx\,dy = r\,dr\,d\varphi$:

$$
I^2 = \iint_{\mathbb{R}^2} e^{-(x^2+y^2)/2}\,dx\,dy = \int_0^{2\pi} d\varphi \int_0^{\infty} e^{-r^2/2}\,r\,dr = 2\pi .
$$

The volume of the bell explains where the $r$ comes from: the circumference of a circle of radius $r$ is proportional to $r$.

![The same bell over a square with a cartesian grid and over a disc with rings and diameters](figures/gauss-bells.svg)

Left: the bell over a square; right: over a disc of the same area. On the square bell the grid lines are the slices $x = \mathrm{const}$ and $y = \mathrm{const}$, and each slice is a Gaussian again, only lower: $e^{-x^2/2}\cdot e^{-y^2/2}$. On the round bell the rings are lines of equal height and the diameters are the lines of steepest descent. The first grid is good for splitting the integral into a product, the second for computing it. Both bells can be turned [on the interactive page](https://krm-demo.org/projects/gauss-integral/demo.html#en).

![The bell over the disc, turning: only the radii move](figures/gauss-bells-spin.svg)

The round bell turning. Only the radii move: the bell itself looks the same from every side, because its height $e^{-r^2/2}$ depends on $r$ alone. That is the symmetry the polar coordinates use: nothing depends on $\varphi$, so the integral over $\varphi$ is simply $2\pi$.

**A square base and a round base.** The computation above silently replaces the square $[-R, R]^2$ by a disc. That is legitimate because the tails of the bell decay like $e^{-r^2/2}$, and everything farther than $R$ from the centre contributes less and less. The square is squeezed between the disc of radius $R$ and the disc of radius $R\sqrt2$, and the integrals over both discs tend to the same number $2\pi$. So as $R \to \infty$ the square base and the round base give the same volume, and going to polar coordinates loses nothing.

![The disc of radius R inside the square, the square inside the disc of radius R√2, and the bounds of the integral](figures/gauss-tails.svg)

The square (orange) lies between two discs (blue). The bell is positive, so the integrals are in the same order, and both bounds tend to $2\pi$.

<details markdown="1">
<summary>Proof: why the limits can be exchanged</summary>

The integrals are improper, so let us check the computation on finite regions. Let $I(R) = \int_{-R}^{R} e^{-x^2/2}\,dx$. Then $I(R)^2$ is the integral of $e^{-(x^2+y^2)/2} > 0$ over the square $[-R, R]^2$. The square contains the disc of radius $R$ and lies in the disc of radius $R\sqrt2$. The integral over a disc of radius $\rho$ is computed by walls: $2\pi\,(1 - e^{-\rho^2/2})$. The function is positive, so a larger region gives a larger integral:

$$
2\pi\,\big(1 - e^{-R^2/2}\big) \le I(R)^2 \le 2\pi\,\big(1 - e^{-R^2}\big).
$$

Both bounds have the same limit:

$$
\lim_{R\to\infty} 2\pi\,\big(1 - e^{-R^2/2}\big) = \lim_{R\to\infty} 2\pi\,\big(1 - e^{-R^2}\big) = 2\pi .
$$

The square is squeezed between them, so

$$
\lim_{R\to\infty} I(R)^2 = 2\pi, \qquad I = \lim_{R\to\infty} I(R) = \sqrt{2\pi} .
$$
</details>

## 2. Normalisation and relatives

**Any $\mu$ and $\sigma$.** The substitution $t = (x - \mu)/\sigma$ reduces the general case to the one computed:

$$
\int_{-\infty}^{\infty} e^{-(x-\mu)^2/(2\sigma^2)}\,dx = \sigma\int_{-\infty}^{\infty} e^{-t^2/2}\,dt = \sigma\sqrt{2\pi} .
$$

Hence the factor in the density of the normal distribution: $\frac{1}{\sigma\sqrt{2\pi}}\,e^{-(x-\mu)^2/(2\sigma^2)}$.

**Without the half in the exponent.** The substitution $x = \sqrt2\,t$ gives $\int_{-\infty}^{\infty} e^{-t^2}\,dt = \sqrt{\pi}$. Physicists and analysts meet the integral more often in this form.

**The gamma function.** The substitution $u = t^2$ turns half of this integral into $\frac12\Gamma(\frac12)$, where $\Gamma(s) = \int_0^\infty u^{s-1}e^{-u}\,du$. So $\Gamma(\frac12) = \sqrt{\pi}$ and $\Gamma(\frac32) = \frac12\sqrt{\pi}$. This is the form in which the answer first appeared, in Euler's work (§4, §5).

## 3. Where the bell came from: de Moivre's coins

Toss a coin $n$ times. The probability of exactly $k$ heads is $\binom{n}{k}2^{-n}$. For large $n$, computing binomial coefficients by hand is hopeless, and in 1733 Abraham de Moivre found an approximation: the bars of the histogram lie on a bell.

![The bars of the binomial distribution for 20 tosses and the Gaussian that fits them](figures/gauss-binomial.svg)

The blue bars are the probabilities of $k$ heads in $n = 20$ tosses. The orange curve is the Gaussian centred at $n/2$ with $\sigma = \sqrt{n}/2$. Even at twenty tosses the difference is hard to see.

Today this is the **de Moivre–Laplace theorem**: as $n \to \infty$,

$$
\binom{n}{k}p^k(1-p)^{n-k} \approx \frac{1}{\sqrt{2\pi np(1-p)}}\,e^{-(k-np)^2/(2np(1-p))} .
$$

The factor $\sqrt{2\pi}$ is there for a reason: all the probabilities add up to one, so the area under the bell has to be one as well. De Moivre knew this constant numerically, and James Stirling showed its exact value $\sqrt{2\pi}$. De Moivre did not write about the integral as such. Laplace later extended the result to any $p$, and the theorem carries both names.

There is nothing special about a coin: the sum of ten dice lies on the same bell. Why this happens for almost any independent terms is explained by the central limit theorem, in the article [DFT and FFT](fft.en.md#s6-3).

## 4. Who evaluated the integral first

| Year | Who | What |
| --- | --- | --- |
| 1729 | Euler | interpolates the factorial in a letter to Goldbach and finds $\Gamma(\frac32) = \frac12\sqrt{\pi}$: the same integral in disguise |
| 1733 | de Moivre | *Approximatio ad summam terminorum binomii*: the bell as an approximation of the binomial distribution |
| 1772 | Euler | proves $\int_0^1 (\ln\frac1x)^{-1/2}\,dx = \sqrt{\pi}$; the substitution $x = e^{-t^2}$ turns it into our integral |
| 1774 | Laplace | the memoir on inverse probability: evaluates the integral, referring to "the integral calculus of M. Euler" |
| 1809 | Gauss | *Theoria motus*: the normal law of errors of observations; Gauss credits the value of the integral to Laplace |
| 1812 | Laplace | *Théorie analytique des probabilités*: a new proof |
| 19th century | Poisson | the trick of squaring the integral and going to polar coordinates; Sturm brought it into textbooks (*Cours d'analyse*) |

The irony is that none of the three famous candidates was first. Gauss himself referred to Laplace. Laplace referred to Euler. Poisson owns the beautiful method, not the result: the trick with the square and polar coordinates went into every textbook, which is why the Russian tradition often calls the integral "the Poisson integral".

## 5. Euler's way: the gamma function

**Why Euler took it up.** In Russian a musical scale is called a *gamma*, so a Russian reader is tempted to imagine Euler practising the C-major scale on a harpsichord until the function came to him, the way the apple came to Newton. Euler did write a book on the theory of music, the *Tentamen novae theoriae musicae* (1739), but the gamma function came from elsewhere. In the late 1720s Daniel Bernoulli and Christian Goldbach were turning over a question that sounds like a puzzle: the factorials $1, 2, 6, 24, 120, \dots$ are defined only at whole numbers; what is a smooth curve through them, and what is, say, $(\frac12)!$? And the letter $\Gamma$ is not Euler's at all: Legendre gave the function its name and its letter in the early nineteenth century.

**Euler's answer.** In letters to Goldbach of 1729–1730 Euler first wrote an infinite product, then an integral, $n! = \int_0^1 (-\ln x)^n\,dx$. With $x = e^{-t}$ it becomes today's [gamma function](https://en.wikipedia.org/wiki/Gamma_function):

$$
\Gamma(s) = \int_0^\infty t^{s-1}e^{-t}\,dt, \qquad \Gamma(s+1) = s\,\Gamma(s), \qquad \Gamma(n+1) = n! .
$$

The middle identity is one integration by parts, and with $\Gamma(1) = 1$ it gives the factorial at every non-negative integer.

**A half factorial and a semicircle.** To find $(\frac12)!$, Euler used the integral that is now called the [beta function](https://en.wikipedia.org/wiki/Beta_function), $B(x, y) = \int_0^1 t^{x-1}(1-t)^{y-1}\,dt = \frac{\Gamma(x)\Gamma(y)}{\Gamma(x+y)}$. At $x = y = \frac32$ the integrand is $\sqrt{t - t^2}$, the upper half of the circle of diameter 1 around $t = \frac12$, so the integral is the area of that half-disc:

$$
\frac{\Gamma(\frac32)^2}{\Gamma(3)} = \int_0^1 \sqrt{t - t^2}\,dt = \frac{\pi}{8}, \qquad \Gamma(\tfrac32) = \sqrt{\frac{2\pi}{8}} = \frac{\sqrt{\pi}}{2} .
$$

So $(\frac12)! = \frac{\sqrt\pi}{2}$, and by §2 that is our integral: $\int_{-\infty}^{\infty} e^{-x^2}\,dx = 2\int_0^\infty e^{-x^2}\,dx = \Gamma(\frac12) = 2\,\Gamma(\frac32) = \sqrt{\pi}$. The circle appears again, this time as a half-disc instead of polar coordinates. (The identity between $B$ and $\Gamma$ is itself proved with a double integral: the idea of §1 in a different suit.) Euler's [reflection formula](https://en.wikipedia.org/wiki/Reflection_formula) $\Gamma(s)\,\Gamma(1-s) = \frac{\pi}{\sin \pi s}$ gives the same at once: at $s = \frac12$ it says $\Gamma(\frac12)^2 = \pi$.

**At the negative integers.** The rule $\Gamma(s) = \Gamma(s+1)/s$ carries the function to the whole complex plane except $0, -1, -2, \dots$, where it has simple poles. Near $s = -n$, $\Gamma(s) = \frac{\Gamma(s+n+1)}{s(s+1)\cdots(s+n)}$, and the [residue](https://en.wikipedia.org/wiki/Residue_(complex_analysis)) is

$$
\mathrm{Res}_{s=-n}\Gamma(s) = \frac{1}{2\pi i}\oint_{|s+n| = \varepsilon} \Gamma(s)\,ds = \frac{(-1)^n}{n!} , \qquad n = 0, 1, 2, \dots
$$

The factorials come back, this time upside down: the same numbers that $\Gamma$ takes at the positive integers stand, inverted and with alternating signs, at the poles on the negative side.

<details markdown="1"><summary>The gamma function at the half-integers: everything comes down to √π</summary>

Shift the integer axis by a half: $s = \pm\frac12, \pm\frac32, \pm\frac52, \dots$ There are no poles there, and the rule $\Gamma(s+1) = s\,\Gamma(s)$ brings every value, step by step, back to $\Gamma(\frac12) = \sqrt{\pi}$, that is, to the Poisson integral. Going up the axis, the factors $\frac12, \frac32, \frac52, \dots$ add up to the double factorial of the odd numbers $(2n-1)!! = 1\cdot 3\cdot 5 \cdots (2n-1)$:

$$
\Gamma\!\left(n+\tfrac12\right) = \frac{1}{2}\cdot\frac{3}{2}\cdots\frac{2n-1}{2}\,\sqrt{\pi} = \frac{(2n-1)!!}{2^n}\,\sqrt{\pi} = \frac{(2n)!}{4^n\,n!}\,\sqrt{\pi} .
$$

The last equality is $(2n)! = (2n-1)!!\cdot 2^n n!$: the even factors of the factorial give $2\cdot 4\cdots 2n = 2^n n!$. Going down the axis we divide, $\Gamma(s) = \Gamma(s+1)/s$, and every divisor is negative, so the signs alternate:

$$
\Gamma\!\left(\tfrac12-n\right) = \frac{(-2)^n}{(2n-1)!!}\,\sqrt{\pi} = \frac{(-4)^n\,n!}{(2n)!}\,\sqrt{\pi} .
$$

| $s$ | $-\frac72$ | $-\frac52$ | $-\frac32$ | $-\frac12$ | $\frac12$ | $\frac32$ | $\frac52$ | $\frac72$ | $\frac92$ |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| $\Gamma(s)/\sqrt{\pi}$ | $\frac{16}{105}$ | $-\frac{8}{15}$ | $\frac43$ | $-2$ | $1$ | $\frac12$ | $\frac34$ | $\frac{15}{8}$ | $\frac{105}{16}$ |
| $\Gamma(s)$ | $0.2701$ | $-0.9453$ | $2.3633$ | $-3.5449$ | $1.7725$ | $0.8862$ | $1.3293$ | $3.3234$ | $11.6317$ |

The reflection formula ties the two together: at $s = \frac12 + n$ the sine is $\sin(\frac{\pi}{2} + \pi n) = (-1)^n$, so $\Gamma(\frac12+n)\,\Gamma(\frac12-n) = (-1)^n\pi$. The values at two points symmetric about $\frac12$ always multiply to $\pm\pi$: for example, $\Gamma(\frac32)\,\Gamma(-\frac12) = \frac{\sqrt\pi}{2}\cdot(-2\sqrt\pi) = -\pi$.

![The gamma function in two panels, for negative and for positive s; the poles at the non-positive integers with their residues above them; the values at the half-integers, multiples of √π, are marked](figures/gauss-gamma-half.svg)

Left, $s < 0$; right, $s > 0$; both on one vertical scale. The blue curve is $\Gamma(s)$, and the arrows show where a branch runs off to infinity. The poles at $0, -1, -2, \dots$ are marked by bands, each with its residue $\frac{(-1)^n}{n!}$ on top: the residue decides on which side the branch goes up and on which it goes down. The hollow circles are the factorials at the integers, the orange dots are the values at the half-integers, each a rational number times $\sqrt{\pi}$. Left of zero every arc between two poles passes through one half-integer point, the arcs open down and up in turn, and the further left, the closer the points come to the axis: $|\Gamma(\frac12-n)| = \pi/\Gamma(\frac12+n)$.

**The area of a sphere in any dimension.** Take the bell $e^{-|x|^2}$ in $n$-dimensional space and compute its "volume" two ways, as in §1. By slices it is $\left(\int e^{-t^2}dt\right)^n = \pi^{n/2}$. By cylindrical walls, here spherical shells of radius $r$, it is $S_{n-1}\int_0^\infty r^{n-1}e^{-r^2}\,dr = S_{n-1}\cdot\frac12\Gamma(\frac{n}{2})$, where $S_{n-1}$ is the area of the unit sphere. Hence

$$
S_{n-1} = \frac{2\pi^{n/2}}{\Gamma(\frac{n}{2})}, \qquad V_n = \frac{\pi^{n/2}}{\Gamma(\frac{n}{2}+1)} .
$$

In an odd dimension these are half-integer values of the gamma function, and their $\sqrt\pi$ cancels against $\pi^{n/2}$: at $n = 3$ we get $S_2 = 2\pi^{3/2}/\frac{\sqrt\pi}{2} = 4\pi$ and $V_3 = \pi^{3/2}/\frac{3\sqrt\pi}{4} = \frac43\pi$.

**A draw at heads or tails.** The probability of exactly $n$ heads in $2n$ tosses of a coin (§3) is a half-integer value too:

$$
\binom{2n}{n}\frac{1}{4^n} = \frac{(2n)!}{4^n\,n!\,n!} = \frac{\Gamma(n+\frac12)}{\sqrt\pi\;\Gamma(n+1)} \approx \frac{1}{\sqrt{\pi n}} .
$$

The approximation on the right is de Moivre's bell again, at its top: $\frac{1}{\sigma\sqrt{2\pi}}$ with $\sigma = \sqrt{2n}/2$.

</details>

## 6. What it is called in different countries

The same formula travels under different names, and almost none of them points at the discoverer.

- **Russia.** "The Euler–Poisson integral" or simply "the Poisson integral"; the distribution is "normal" or "Gaussian". The double name is unusually fair: Euler gave the value, Poisson the method.
- **English.** *Gaussian integral* or *probability integral*; the distribution is *normal* or *Gaussian*.
- **France.** *Loi de Laplace–Gauss*, and the curve is the *courbe en cloche*, the bell curve. The French encyclopedia Larousse notes that Laplace found the law in 1780, when Gauss was three years old.
- **"Normal".** The word took hold at the end of the 19th century: Galton writes systematically about the "normal curve" in *Natural Inheritance* (1889). Karl Pearson recalled in 1920 that he had called the Laplace–Gaussian curve normal to avoid an international question of priority. The funny part is that one of the main themes of Pearson's own work was that real data often do not follow this distribution.

All of this is a case of **Stigler's law**: no scientific discovery is named after its original discoverer. Stephen Stigler stated it in 1980 and at once credited it to the sociologist Robert Merton, so the law became an example of itself. The normal distribution, named after Gauss and discovered by de Moivre, is a textbook example of the law.

## 7. A formula as a picture: core-utils and the clipboard

Every formula in the figures of this article is drawn by [core-utils](https://github.com/krm-demo/core-utils){: .tech}: each letter becomes an SVG outline laid out by LaTeX's rules, so a figure needs neither fonts nor [KaTeX](https://katex.org/){: .tech}. The formulas in the text are typeset by KaTeX when the site is built.

The same derivation is an example in the core-utils gallery: every step is a LaTeX string in a JSON file, a template draws a card from them, and the [th-tool](https://github.com/krm-demo/core-utils/tree/main/th-tool){: .cmd} utility puts the card on the clipboard with one command, as an SVG image together with its source, ready to paste into a document or an editor with no file in between. The example, with the commands and how it works, is in the section ["The area under the bell curve"](https://github.com/krm-demo/core-utils/blob/main/examples/th-tool/gallery/rendered/README.md#the-area-under-the-bell-curve) of the core-utils gallery.

## 8. What the Gaussian bell sounds like

The "Gaussian bell" also has a meaning in sound, but there it is an envelope, not a shape. A pure tone that swells and fades like $e^{-t^2/(2\sigma^2)}$ was called a quantum of sound by Dennis Gabor in 1946: of all signals it has the smallest product of duration and spectral width, because the Fourier transform of a Gaussian is a Gaussian again ([proof](fft.en.md#s5-1)). It sounds like a soft "boom" with no overtones.

A real bell sounds quite different: a sharp strike and a long tail of many decaying frequencies, the partials. Their set is given by the profile of the bell, the thickness of its wall and the alloy. The [interactive page](https://krm-demo.org/projects/gauss-integral/demo.html#en) has both buttons: "Gabor quantum" and "Bell", synthesized from a few decaying partials with the frequency ratios of a classical bell. Compare them by ear.

## References

- [Gaussian integral](https://en.wikipedia.org/wiki/Gaussian_integral) — Wikipedia: several proofs, including the rigorous one with squares and discs.
- [Gamma function](https://en.wikipedia.org/wiki/Gamma_function), [Beta function](https://en.wikipedia.org/wiki/Beta_function) — Wikipedia: Euler's integrals, the reflection formula, the poles and residues.
- P. J. Davis. Leonhard Euler's Integral: A Historical Profile of the Gamma Function. The American Mathematical Monthly 66 (10), 1959.
- [The probability integral](https://www.york.ac.uk/depts/maths/histstat/normal_history.pdf) — the history of the integral from de Moivre to Poisson and Sturm; from the history of statistics collection of the University of York.
- [A correction of the historiographical record on the probability integral](https://arxiv.org/abs/1910.08791) — arXiv:1910.08791; Euler in 1772, Laplace in 1774 and Gauss's note.
- S. M. Stigler. [Laplace's 1774 Memoir on Inverse Probability](https://projecteuclid.org/euclid.ss/1177013620). Statistical Science 1 (3), 1986.
- S. M. Stigler. The History of Statistics: The Measurement of Uncertainty before 1900. Harvard University Press, 1986.
- W. E. Deming. [De Moivre's "Miscellanea Analytica", and the Origin of the Normal Curve](https://www.nature.com/articles/132713a0). Nature 132, 713 (1933).
- [Earliest Known Uses of Some of the Words of Mathematics: Normal](https://condor.depaul.edu/ntiourir/NormalOrigin.htm) — Galton, Pearson and the word "normal".
- B. V. Gnedenko. The Theory of Probability. §22: the Poisson integral.
- D. Gabor. Theory of communication. Journal of the IEE, 93 (26), 1946: the Gaussian "quantum" of a signal.
