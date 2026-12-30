# The golden ratio for frogs and sunflowers

A frog hops up a staircase, a scheduler spreads tasks over time, a sunflower spreads its seeds around a circle. All
three arrive at the same number, the golden ratio $\varphi = \frac{1 + \sqrt5}{2} \approx 1.618$. This article walks
from the first problem to the last one, and stops at the pictures that turn up on the way.

## 1. The frog on the stairs

A frog sits at the foot of a staircase and hops up: one step at a time or two steps at once. In how many ways can it
reach step number $N$?

![The five ways to reach the fourth step](figures/golden-frog.svg)

The five ways to reach the fourth step: blue arcs are hops of one step, orange arcs hops of two.

There is no need to list the paths. The last hop to step $N$ starts either from step $N - 1$ or from step $N - 2$,
and there is no other way. So the number of ways $W(N)$ is the sum of the two before it:

$$W(N) = W(N - 1) + W(N - 2), \qquad W(1) = 1, \quad W(2) = 2.$$

These are the Fibonacci numbers, $1, 2, 3, 5, 8, 13, 21, \dots$: $W(N) = F_{N+1}$ with $F_1 = F_2 = 1$.

The problem is simple, but it has a catch for anyone who has not met dynamic programming. Written straight as a
recursion, the function computes the same values again and again: about $\varphi^N$ calls, and at $N = 100$ the answer
never comes. Dynamic programming keeps the last two answers and goes from the bottom up: $N$ steps and two numbers in
memory.

```python
def ways_naive(n):                 # about φ^n calls: fine for 25, hopeless for 100
    return 1 if n < 2 else ways_naive(n - 1) + ways_naive(n - 2)

def ways(n):                       # dynamic programming: n steps, two numbers in memory
    a, b = 1, 1                    # the ways to reach the steps n-2 and n-1
    for _ in range(n - 1):
        a, b = b, a + b
    return b

print([ways(n) for n in range(1, 11)])
print(ways_naive(25), ways(25))
print(ways(100))
print(ways(41) / ways(40))
```

```text
[1, 2, 3, 5, 8, 13, 21, 34, 55, 89]
121393 121393
573147844013817084101
1.618033988749895
```

The last line is the ratio of two neighbouring answers. It already agrees with $\varphi$ in every digit
[Python](https://www.python.org/){: .tech} prints.

## 2. The golden ratio: a number whose fractional part is its reciprocal

Why does the ratio of neighbouring Fibonacci numbers tend to $\varphi$? Write the limit of this ratio as

$$x = \lim_{n\to\infty}\frac{F_{n+1}}{F_n}$$

(that it exists is proved in [§3](#s3)). Then $F_{n+1} = F_n + F_{n-1}$ gives $x = 1 + \frac1x$, that is

$$x^2 = x + 1, \qquad \varphi = \frac{1 + \sqrt5}{2} \approx 1.6180339887.$$

Divide $\varphi^2 = \varphi + 1$ by $\varphi$ and you get $\varphi = 1 + \frac1\varphi$. The fractional part of
$\varphi$ is its own reciprocal:

$$\frac1\varphi = \varphi - 1 \approx 0.6180339887.$$

It is the only positive number with this property. This is the number the rest of the article uses, written
$\alpha = \frac1\varphi = \frac{\sqrt5 - 1}{2}$. Stepping by $\varphi$ or by $\alpha$ around a circle gives the same
points, because the two steps differ by exactly one full turn.

**The golden ladder, both ways.** The powers of $\varphi$ make a ladder
$\dots, \alpha^2, \alpha, 1, \varphi, \varphi^2, \dots$, and every rung is the sum of the two rungs below it:
$\varphi^{n+1} = \varphi^n + \varphi^{n-1}$. Upwards it is climbed by the Fibonacci squares: next to two squares of 1
put a square of 2, then 3, 5, 8, 13, and the arcs in the squares join into the *golden spiral*, which grows $\varphi$
times in a quarter turn. Downwards it is climbed by the *golden rectangle* with sides $\varphi$ and 1: cut a square off
it, and what is left is the same rectangle, only $\varphi$ times smaller. Keep cutting, and the sides of the squares go
down the rungs $1, \alpha, \alpha^2, \dots$ without end.

![The golden ladder up and down](figures/golden-ladder.svg)

Left a $21 \times 13$ rectangle cut into the Fibonacci squares 13, 8, 5, 3, 2, 1, 1: the whole numbers reach 1 and
stop. Right the golden rectangle: the squares $1, \alpha, \alpha^2, \dots$ go inwards for ever, and every three
neighbours are coloured like the three distances of [§5](#s5).

The whole article is a walk along this ladder. Upwards it grows: the Fibonacci numbers, the spiral, the frog that gets
$\varphi$ times more paths with every step. Downwards it splits: the golden points on a circle, the golden angle between
neighbours, the three distances and the *golden stacks*. Both ways the proportion is the same, and nothing sticks out:
every rung is made of its two neighbours with nothing left over.

## 3. How fast the Fibonacci numbers grow

Every Fibonacci number is about $\varphi$ times the one before it, and the further you go, the more exactly:

$$\frac{F_{n+1}}{F_n} = \varphi + \frac{(-\alpha)^n}{F_n}, \qquad \lim_{n\to\infty}\frac{F_{n+1}}{F_n} = \varphi.$$

The term added to $\varphi$ tends to zero because $0 < \alpha < 1$ and $F_n \ge 1$:

$$\left|\frac{(-\alpha)^n}{F_n}\right| \le \alpha^n, \qquad \lim_{n\to\infty}\alpha^n = 0.$$

For example, $\frac{F_{11}}{F_{10}} = \frac{89}{55} \approx 1.61818$, which differs from $\varphi$ by
$\alpha^{10}/55 \approx 0.00015$.

<details markdown="1"><summary>Proof</summary>

Let $d_n = F_{n+1} - \varphi F_n$ and $F_0 = 0$. Substitute $F_{n+1} = F_n + F_{n-1}$ and recall that
$1 - \varphi = -\alpha$ and $\alpha\varphi = 1$:

$$d_n = F_n + F_{n-1} - \varphi F_n = F_{n-1} - \alpha F_n = -\alpha\,(F_n - \varphi F_{n-1}) = -\alpha\, d_{n-1}.$$

Every step multiplies $d_n$ by $-\alpha$, and $d_0 = F_1 - \varphi F_0 = 1$, so $d_n = (-\alpha)^n$. Divide
$F_{n+1} - \varphi F_n = (-\alpha)^n$ by $F_n$ to get the formula; the limit follows from the bound above. ∎

</details>

The Fibonacci numbers themselves are squeezed between neighbouring powers of $\varphi$:

$$\varphi^{n-2} \le F_n \le \varphi^{n-1} \qquad (n \ge 1).$$

For $n = 1$ and $n = 2$ this is plain, and from there on add two neighbouring inequalities, because
$\varphi^{n-2} + \varphi^{n-1} = \varphi^n$. This is also where the roughly $\varphi^N$ calls of the
naive recursion come from: their number grows like the Fibonacci numbers themselves.

## 4. How to spread tasks over time without peaks

Now a problem from our own work. A scheduler places runs into two-hour slots. Every run calls an outside service
through a throttle that passes only so many calls a minute; whatever comes on top waits in a queue. Say a slot holds
12,000 runs and the throttle is sized for the average flow with 5% to spare. We want the runs to come evenly at every
moment while the slot fills, with no peaks.

The first idea is to put each run at a random moment of the slot. But random points **clump by chance**: some stretch
always gets more than the average. The worst excess grows like $\sqrt N$: about 130 extra runs at $N = 12{,}000$. The
queue at the throttle reaches 46 calls, that is 26 seconds of waiting.

It is better to do what the frog does: put every next run one step $\alpha$ further around the circle,

$$x_k = \mathrm{frac}(k\alpha),$$

where $\mathrm{frac}$ is the fractional part, "go around and start again", and $k$ is the number of the run in
the slot. Such points are called quasi-random: nothing in them is random, and so there are no random clumps. We call them
*golden points*, and the rule $x_k = \mathrm{frac}(k\alpha)$ the generator of golden points.

![Thirty-four points on a circle: random and golden](figures/golden-circles.svg)

The slot as a circle, 34 points. On the left random ones: crowded here, empty there. On the right
$\mathrm{frac}(k\alpha)$: almost the marks of a ruler. The arcs between neighbouring golden points are coloured like the bricks of the golden
stacks in [§6](#s6); at $N = 34$ there are only two lengths, green and orange.

Join each point to the next one with a chord. All the chords come out the same length: each one spans the same golden
angle $360° \cdot (1 - \alpha) \approx 137.5°$. So all of them touch one inner circle, of radius

$$r = R\cos\frac{\pi}{\varphi^2} \approx 0.362\,R.$$

![The chords from each golden point to the next one, and the circle they touch](figures/golden-chords.svg)

55 points and the chords between neighbouring numbers. Dashed: the circle that every chord touches.

And $\frac{\pi}{\varphi^2} = 1.19998\ldots$ is almost exactly 1.2 radians. The number 12 has turned up on this site
before: at [the Torricelli point](torricelli.en.md) three roads meet at 120°. A coincidence, of course.

![Three ways on a circle: random points, halving and golden ones, with chords](figures/golden-chords-three.svg)

The points appear one by one, and a fading chord runs from the previous point to the new one. Left random ones: the
chords go anywhere, the points clump. Middle halving, $0, \frac12, \frac14, \frac34, \frac18, \dots$ (more in
[the sequel](golden-fields.en.md#s1)): every second chord is a diameter, because a point with an odd
number lands exactly opposite the one before it. Right golden ones: all chords have the same length and wrap an empty
inner circle. This is a plain SVG with the animation inside it, no script and no video.

<details markdown="1"><summary>The longest gap: the golden saw is smoother</summary>

How evenly the points cut the circle shows in the longest arc. Times $N$, it is exactly 1 for points evenly spaced;
for the golden points and for halving it is a saw.

![The longest and the shortest gap for every N](figures/fields-maxgap.svg)

$N$ times the longest arc (solid lines) and times the shortest (dashed), for $N$ from 2 to 12 000; $N$ on a log scale.
Blue golden points, orange halving, grey random ones (the longest arc goes off the chart). The dashed line 1 is points
evenly spaced.

The teeth of the golden saw are shorter and less sharp. A golden tooth rises from 1.17 to 1.89 and drops by a factor
$\varphi$; a halving tooth rises from 1 to almost 2 and drops by half. The worst case is 1.89 against 2, the swing 0.72
against 1, and the golden teeth come more often. On average the two saws are almost the same (1.52 and 1.50), so the
golden cut of the circle beats halving not on average but on smoothness: for every $N$ the circle is cut almost
equally evenly. More in [the sequel](golden-fields.en.md#s1).

</details>

For the golden points the worst excess grows like a logarithm: at most $2\log_\varphi N$ (12 at $N = 12{,}000$, in fact
4.4). The queue at the same throttle stays under one and a half calls. Nothing can do better in order: W. Schmidt
proved in 1972 that for every sequence the excess reaches $c \cdot \log N$ somewhere.

<details markdown="1"><summary>Why the queue is at most the excess</summary>

Say every stretch of the slot from $a$ to $b$ holds at most $N(b - a) + D$ runs, and the throttle passes $c \ge N$
calls a slot. Take any moment $b$ and the last moment $a$ before it when the queue was empty. Since then the throttle
has worked without a pause and passed $c(b - a)$ calls, while at most $N(b - a) + D$ came in. So the queue holds at
most $D$. ∎

</details>

Why $\alpha$ in particular? The step $\frac12$ puts all points on two places, the step $0.62 = \frac{31}{50}$ on 50,
the step $\pi - 3$ crowds them near 113 places for a long time, because $\pi \approx \frac{355}{113}$. The step has to
be the number that fractions approximate worst. That is $\alpha$: its continued fraction is all ones.

How it works in a real scheduler (the code, the tests, the queue at the throttle, the comparison with halving and the
longest gap for every $N$) is in [the private article on spreading runs over a slot](https://private.krm-demo.org/ai-plans-instr/articles/golden-offset.html). The sequel to this
article, [golden points in the plane and rough surfaces](golden-fields.en.md), takes the same generator to two and
three dimensions.

## 5. Three distances

The golden points have a property no one expects. For every $N$ the distances between neighbours on the circle take
**at most three values**. This is the three-distance theorem: H. Steinhaus conjectured it, and V. T. Sós, J. Surányi
and S. Świerczkowski proved it in 1957–58. For the golden step the three values are known exactly. Let
$F_m \le N \le F_{m+1}$ and $N = F_m + j$:

| length | how many gaps |
| --- | --- |
| <span class="g-short">■</span> $\alpha^{m}$ (the shortest) | $j$ |
| <span class="g-medium">■</span> $\alpha^{m-1}$ (the medium) | $F_{m-2} + j$ |
| <span class="g-long">■</span> $\alpha^{m-2} = \alpha^{m-1} + \alpha^{m}$ (the longest) | $F_{m-1} - j$ |

Call this triple, the three lengths with their counts, $\Gamma(N)$ (for *gaps*). Its parts keep their colours
in every figure below: <span class="g-short">■</span> the shortest, <span class="g-medium">■</span> the medium, <span class="g-long">■</span> the longest.

For example, $N = 1000 = 987 + 13$ gives 13 gaps of $\alpha^{16}$, 390 of $\alpha^{15}$ and 597 of $\alpha^{14}$. The
longest gap is always exactly $\varphi^2 \approx 2.62$ times the shortest. Random points spread their gaps along the
exponential law: some almost zero, some $\ln N$ times the average.

![The distances between neighbours: random and golden points](figures/golden-gaps.svg)

12,000 points, the distance to the neighbour in units of the average. Grey bars are random points, blue ones golden
points: three vertical lines, 0.49, 0.79 and 1.28.

<details markdown="1"><summary>Proof</summary>

Two facts are needed. First: a step of $F_h$ in number moves a point by exactly $\alpha^h$, because
$F_h\alpha - F_{h-1} = (-1)^{h+1}\alpha^h$ (induction on $h$ from $\alpha^2 + \alpha = 1$). Second:
$\alpha^{m-1} + \alpha^{m} = \alpha^{m-2}$.

Induction on $N$, and the claim says not only the table but also who is whose neighbour. Call one direction around
the circle "forward", so that a step of $F_m$ in number moves a point forward; then steps of $-F_{m-1}$ and of
$F_{m-2}$ move it forward too. The claim: the next point forward from point $i$ is point $i + F_m$, at $\alpha^m$, if
$i < j$; otherwise point $i - F_{m-1}$, at $\alpha^{m-1}$, if $i \ge F_{m-1}$; otherwise (for $j \le i < F_{m-1}$)
point $i + F_{m-2}$, at $\alpha^{m-2}$. These three cases are the three rows of the table.

At $N = 1$ there is one point, and its gap is the whole circle, $1 = \alpha^0$. The step from $N$ to $N + 1$: the new
point $N = F_m + j$ is exactly $\alpha^m$ ahead of point $j$ (the first fact). Point $j$ is in the third case, the long
gap $\alpha^{m-2}$ follows it, and the new point falls inside that gap. It cuts it into $\alpha^m$ and
$\alpha^{m-2} - \alpha^m = \alpha^{m-1}$ (the second fact): one long gap becomes a short one and a medium one,
nothing else changes, and the claim for $N + 1$ follows case by case. When $N$ reaches $F_{m+1}$, the third case is
empty and everything starts again, one power lower. ∎

</details>

## 6. The golden ladder and the golden stacks

As a point of the segment $[0, 1]$ no length of $\Gamma(N)$ ever moves. All of them are rungs of the same **golden ladder** as in [§2](#s2)
$1, \frac1\varphi, \frac1{\varphi^2}, \dots$, each rung $\varphi$ times shorter than the one before. $\Gamma(N)$ is a window
of three neighbouring rungs that slides one rung down at every Fibonacci number. Only the counts change.

For every $N$ draw a row of bars: one bar per rung, its height the share of the gaps of that length. The colour is the
role of the length at that $N$: orange the shortest, green the medium, blue the longest.

Where the bricks come from shows on the circle. Colour every arc between neighbouring points by its role, and put the
bars under the circle: one bar per length, its height the share of the arcs of that length, the number above it how
many there are.

![Circles from N = 8 to N = 13: the arcs in the colours of their roles and the bars under them](figures/golden-arcs.svg)

From $N = 8$ to $N = 13$, the newest point ringed. Every new point cuts one blue arc into a green and an orange one:
one blue fewer, one green and one orange more. At $N = 8$ and $N = 13$ there is no blue, only two lengths. Put such
rows of bars for every $N$ one behind the other, and you get the stacks.

![The share of the gaps of each length for every N from 2 to 89](figures/golden-stacks.svg)

$N$ from 2 to 89, seen from the small $N$. Along each rung the bars pile up into a stack.

The row of bars of one length $\alpha^e$ over all $N$ we call a *golden stack* (or a Fibonacci stack). Each of its bars
is the arcs of the circle of one length. A new point always cuts the longest arc, a blue one, into an orange one and a
green one. When the last blue one is cut (that happens at a Fibonacci number), the green ones become blue, the orange
ones green, and everything starts again one rung lower. That is why a bar changes colour: the length stays, only its
role changes. Only the height and the colour of a brick mean something; its width we chose ourselves, to make it
visible.

![The same from the opposite side](figures/golden-stacks-back.svg)

The same from the opposite side: from here the blue slopes show.

<details markdown="1"><summary>Animation: the whole stacks, a full turn</summary>

<video class="anim anim-light" src="projects/golden-frogs/stacks-turn-light.mp4" muted loop playsinline preload="none"></video>
<video class="anim anim-dark" src="projects/golden-frogs/stacks-turn-dark.mp4" muted loop playsinline preload="none"></video>

The stacks for $N$ from 2 to 89 turn around the vertical axis. [The video](https://krm-demo.org/projects/golden-frogs/stacks-turn-light.mp4).

</details>

A cross-section is the plane $N = \text{const}$ going from 2 to 89 and back. It touches at most three neighbouring
stacks, and two when $N$ is a Fibonacci number: the three-distance theorem of [§5](golden-frogs.en.md#s5), seen with
the eyes. Below, three devices show the same section. The stacks in them are thin plates: a bar has only a height and a
colour, and along the axis of the rungs stand only whole powers $\alpha^e$. Eleven marks sit on the trace of the plane,
filled only where it touches a stack, and a bracket on the display counts the bars it cuts. What the plane has passed
is solid, what lies ahead only faint roofs. The plane stops at any $N$ on the [interactive page](https://krm-demo.org/projects/golden-frogs/section.html#en).

<details markdown="1"><summary>Cross-section: a gantry on rails</summary>

<video class="anim anim-light anim-set" src="projects/golden-frogs/section-portal-light.mp4" muted loop playsinline preload="none"></video>
<video class="anim anim-dark anim-set" src="projects/golden-frogs/section-portal-dark.mp4" muted loop playsinline preload="none"></video>

A gantry runs on rails along the axis $N$ and lowers a sheet of light from its beam; where the sheet meets a plate, a
strip lights up. A drag chain follows the gantry, as on a CNC machine, and a cable leads to a monitor showing $\Gamma(N)$.
[The video](https://krm-demo.org/projects/golden-frogs/section-portal-light.mp4).

</details>

<details markdown="1"><summary>Cross-section: section A–A, as on a drawing</summary>

<video class="anim anim-light anim-set" src="projects/golden-frogs/section-drafting-light.mp4" muted loop playsinline preload="none"></video>
<video class="anim anim-dark anim-set" src="projects/golden-frogs/section-drafting-dark.mp4" muted loop playsinline preload="none"></video>

The plane is marked the way a technical drawing marks a section: thick strokes along its trace, arrows and the letters
A. Below lies the sheet A–A; dash-dotted lines lead to its corners from the corners of the plane, and a thin line from
every cut bar to its copy. [The video](https://krm-demo.org/projects/golden-frogs/section-drafting-light.mp4).

</details>

<details markdown="1"><summary>Cross-section: true size</summary>

<video class="anim anim-light anim-set" src="projects/golden-frogs/section-carriage-light.mp4" muted loop playsinline preload="none"></video>
<video class="anim anim-dark anim-set" src="projects/golden-frogs/section-carriage-dark.mp4" muted loop playsinline preload="none"></video>

In a front oblique view (depth at 45°, halved) the plane $N = \text{const}$ keeps its true shape, so the bars on it and
on the display have the same height. The display hangs under the plane on rods and runs on its own rail, and the
projection lines drop from every bar straight into its copy.
[The video](https://krm-demo.org/projects/golden-frogs/section-carriage-light.mp4).

</details>

Every stack is built the same way. The number of gaps of length $\alpha^e$ first grows by exactly 1 with every new
point, then falls by exactly 1:

$$c_e(N) = \begin{cases} N - F_e, & F_e \le N \le F_{e+2},\\ F_{e+3} - N, & F_{e+2} \le N \le F_{e+3}. \end{cases}$$

The height of a bar is the share $c_e(N)/N$, so the roof of a stack is two hyperbolas:

$$\frac{c_e(N)}{N} = 1 - \frac{F_e}{N} \quad\text{on the way up}, \qquad \frac{c_e(N)}{N} = \frac{F_{e+3}}{N} - 1 \quad\text{on the way down}.$$

Every stack has a blue cap. The top is always at $N = F_{e+2}$, at exactly the moment the length becomes the longest.
Its height $\frac{F_{e+1}}{F_{e+2}}$ tends to $\frac1\varphi \approx 61.8\%$. Orange turns green at $N = F_{e+1}$, at a
height of about $\frac1{\varphi^2} \approx 38.2\%$.

![One stack: the length φ⁻⁹ from N = 34 to N = 144](figures/golden-row.svg)

A slice through one stack: the length $\alpha^9$ at every $N$ from 34 to 144. Dashed: the two hyperbolas of its roof.

On a log scale of $N$ all stacks are the same. The way up takes two Fibonacci steps, the way down one, and every stack
is the one before it, moved one rung.

![The same stacks on a log scale of N](figures/golden-stacks-log.svg)

$N$ from 2 to 377 on a log scale, every $N$ its own plate.

## 7. Sunflowers and shells

The golden points on a circle are a flattened sunflower. To unfold it, H. Vogel (1979) moved seed number
$k = 0, 1, 2, \dots$ to the distance $\sqrt k$ from the centre and turned every next one by the same angle:

$$r_k = \sqrt k, \qquad \theta_k = 2\pi k\,(1 - \alpha),$$

$$x_k = \sqrt k\,\cos\theta_k, \qquad y_k = \sqrt k\,\sin\theta_k.$$

The step $2\pi(1 - \alpha)$, or $360° \cdot (1 - \alpha) \approx 137.5°$, is the "golden angle". Our step $\alpha$
completes it to a full turn, so these are the same golden points, only the circle is walked the other way round.

The root keeps the density even: a disc of radius $R$ holds the seeds with $k \le R^2$, so their number is proportional
to the area of the disc.

<details markdown="1"><summary>Can the golden angle be constructed with compass and straightedge?</summary>

Not exactly, although the golden section of a segment is easy to construct.

The golden angle is $2\pi(1 - \alpha) = \frac{2\pi}{\varphi^2} = \pi(3 - \sqrt5)$. If it could be constructed, so could
the point of the unit circle

$$e^{i\pi(3 - \sqrt5)} = (-1)^{3 - \sqrt5}.$$

Compass and straightedge give only points with algebraic coordinates. But by the Gelfond–Schneider theorem an algebraic
number other than 0 and 1, raised to an algebraic irrational power, is transcendental. So this point cannot be
constructed.

It can be approached as closely as we like, though. The most elegant way comes from the Fibonacci numbers:
$\frac{13}{34}$ of a circle is $137.647°$ instead of $137.508°$. The regular 34-gon can be constructed, because
$34 = 2 \cdot 17$, and Gauss proved that the 17-gon can.

And the whole sunflower? With the step of $\frac{13}{34}$ of a turn it can be constructed seed by seed: the 34-gon gives
the angles, and $\sqrt k$ is the hypotenuse of a right triangle with legs $\sqrt{k-1}$ and 1. But it comes out as a star,
as in the figure below. In the golden sunflower only the centre and the first seed, from which the angles are counted,
can be constructed exactly: the same theorem forbids the rest.

</details>

**Why the golden angle?** Let the step be an irreducible fraction $\frac pq$ of a turn. In $q$ steps it makes exactly $p$
turns, and seed $k + q$ falls on the same ray as seed $k$. The sunflower becomes a star of $q$ rays; the star shows when
there are many more than $\frac{q^2}{4\pi}$ seeds, which is 92 for 34 rays.

![A sunflower with the golden angle as its step and one with 13/34 of a turn](figures/golden-sunflower-steps.svg)

On the left the step is the golden angle, on the right $\frac{13}{34}$ of a turn, only $0.14°$ more. Both sunflowers have
610 seeds, and every 34th one is coloured.

Being irrational is not enough. With a step of $\pi$ turns 7 curved rays show first, because $\pi \approx \frac{22}{7}$,
and then 113 almost straight ones, because $\pi \approx \frac{355}{113}$. Fractions approximate the golden ratio worse
than any other number, and its seeds never gather into rays, however many there are.

![Vogel's sunflower: 987 seeds and their spirals](figures/golden-sunflower.svg)

987 seeds of Vogel's sunflower. On the left the seeds whose numbers differ by 21 and by 34 are joined, on the right
by 34 and by 55: 21 and 34 spirals, 34 and 55 spirals.

Instead of rays there are spirals, and these are the three distances of section 5. Seeds $k$ and $k + F_m$ are almost on
one ray, because $F_m\alpha$ is almost an integer, so they line up into $F_m$ spirals. From the centre
out the sunflower switches from the pair 21 and 34 to 34 and 55, then to 55 and 89, at the same Fibonacci numbers where
our stacks change.

Why does the plant choose $\alpha$? A new primordium appears in the largest free gap at the edge of the bud
(Hofmeister's rule). S. Douady and Y. Couder reproduced it in 1992 with drops of a ferrofluid: at the right rate of
growth the angle settles at 137.5° by itself. The reason is ours: this step cuts the largest gap in the ratio
$\varphi : 1$ and never makes clumps. The scales of pine cones and pineapples sit the same way.

And the shells? The shell of the nautilus is a true logarithmic spiral, but not a golden one, despite a popular
legend. C. Falbo measured shells in 2005: a quarter turn makes the spiral grow about 1.33 times, not
$\varphi \approx 1.618$ times, as the golden spiral of [§2](#s2) does. That takes nothing away from its beauty.

How the same points fill a square, a disc and a sphere, and how to make a rough surface of any shape out of them, is told in [the sequel](golden-fields.en.md).

## 8. History: from Indian verse to sunflowers

**Euclid, around 300 BC.** The *Elements* (Book VI, Definition 3) cut a segment "in extreme and mean ratio": the whole
is to the larger part as the larger part is to the smaller. That ratio is $\varphi$. Book XIII uses it to build the
regular pentagon and the icosahedron: the diagonals of a pentagon cut each other in exactly this way.

**Indian poets, 7th–12th centuries.** Sanskrit verse is measured in beats: a short syllable takes one beat, a long one
two. In how many ways can a line of $N$ beats be filled? In exactly as many ways as the frog of [§1](#s1) gets to step
$N$: a short syllable is a hop of one step, a long one a hop of two. The rule "the sum of the two before" for these
numbers was known to Virahanka, Gopala (around 1135) and Hemachandra (around 1150), half a century before Fibonacci.

**Fibonacci, 1202.** Leonardo of Pisa wrote the *Liber Abaci*, the textbook that brought the Hindu–Arabic numerals to
Europe. Among its exercises is the rabbit problem: a pair of rabbits, from the second month of its life, brings a new
pair every month; how many pairs are there after a year? The answer, 377, comes from adding the two months before. The
sequence had no name then.

**Pacioli, 1509.** Luca Pacioli published *On the Divine Proportion*, with drawings of polyhedra by Leonardo da Vinci.
The ratio Euclid had named so modestly became "divine".

**Kepler, 1597–1611.** In 1597 Michael Maestlin, in a letter to Kepler, gave the first known decimal value
$\frac1\varphi \approx 0.6180340$. In 1609 Kepler wrote that the ratios of neighbours in the sequence 1, 1, 2, 3, 5, 8,
13, … come closer and closer to the divine proportion, and in 1611, in his treatise on the six-cornered snowflake, he
linked the sequence to five-petalled flowers.

**Simson, 1753.** Robert Simson proved that the ratio of neighbours tends to $\varphi$; a short proof is in
[§3](#s3).

**Names, 1835–1914.** The words "golden section" (der goldene Schnitt) first appear in print in 1835, in a textbook by
Martin Ohm. In 1854 Adolf Zeising declared the golden section the law of all nature and art, and people have searched
for it everywhere ever since. Édouard Lucas named the sequence the Fibonacci numbers in the 1870s and studied its
relative 2, 1, 3, 4, 7, 11, … (the Lucas numbers). The letter $\varphi$, after the sculptor Phidias, was proposed
around 1909 by the American engineer Mark Barr.

**Botanists, 1830–1868.** Karl Schimper and Alexander Braun noticed in the 1830s that the spirals on cones and flower
heads count in Fibonacci numbers. The brothers Auguste and Louis Bravais measured the angle between neighbouring leaves
in 1837: about 137.5°, the golden angle of [§4](#s4). Wilhelm Hofmeister stated in 1868 the rule [§7](#s7) talks
about: a new bud appears where there is most room.

**The 20th century.** Édouard Zeckendorf noticed that every natural number is, in exactly one way, a sum of
non-neighbouring Fibonacci numbers. In 1963 the first issue of The Fibonacci Quarterly came out. In 1970 Yuri
Matiyasevich used the Fibonacci numbers to show that even exponentiation is given by a Diophantine equation, and so
settled Hilbert's tenth problem: there is no algorithm
that solves every Diophantine equation. For a programmer the Fibonacci numbers are Knuth's Fibonacci hashing and the
Fibonacci heaps of Fredman and Tarjan (1984).

**Legends.** Many "golden" proportions in architecture and painting are later stretches. The dimensions of the
Parthenon, the pyramids or the Mona Lisa fit $\varphi \approx 1.618$ about as well as they fit 1.6 or 1.65, and the
shell of the nautilus, as we saw, does not grow by the golden rule. The real golden ratio is not in the proportions of
buildings but in what frogs, schedulers and sunflowers do: in the number that fractions approximate worst of all.

## References

- V. T. Sós. On the distribution mod 1 of the sequence $n\alpha$. Ann. Univ. Sci. Budapest, Eötvös Sect. Math. 1
  (1958), 127–134.
- S. Świerczkowski. On successive settings of an arc on the circumference of a circle. Fund. Math. 46 (1958), 187–189.
- W. M. Schmidt. Irregularities of distribution VII. Acta Arithmetica 21 (1972), 45–50.
- L. Kuipers, H. Niederreiter. Uniform Distribution of Sequences. Wiley, 1974.
- D. E. Knuth. The Art of Computer Programming, vol. 3: Sorting and Searching, §6.4 (the three-distance theorem and
  Fibonacci hashing). Addison-Wesley.
- H. Vogel. A better way to construct the sunflower head. Mathematical Biosciences 44 (1979), 179–189.
- S. Douady, Y. Couder. Phyllotaxis as a physical self-organized growth process. Physical Review Letters 68 (1992),
  2098–2101.
- C. Falbo. The golden ratio: a contrary viewpoint. The College Mathematics Journal 36 (2005), 123–134.
- P. Singh. The so-called Fibonacci numbers in ancient and medieval India. Historia Mathematica 12 (1985), 229–244.
- R. Herz-Fischler. A Mathematical History of the Golden Number. Dover, 1998.
- L. E. Sigler. Fibonacci's Liber Abaci: A Translation into Modern English. Springer, 2002.
- M. Livio. The Golden Ratio: The Story of Phi, the World's Most Astonishing Number. Broadway Books, 2002.
