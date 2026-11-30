# The Torricelli point: the shortest road between three towns

*A problem Fermat sent to Torricelli in a letter around 1640, and three solutions: one from physics, one with areas, one by rotating the plane. Along the way: what Napoleon has to do with it, and where it all leads when there are more than three towns. Proofs are folded under "Proof".*

**In short.** Join three points $A$, $B$, $C$ by a road network of the least total length. If every angle of the triangle is less than $120^\circ$, there is a point $T$ inside from which each side is seen at $120^\circ$, and the best network is the three segments $TA$, $TB$, $TC$. If one angle is $120^\circ$ or more, the two sides meeting at that vertex are enough. Below are three solutions: weights on strings, an equilateral triangle and areas, a rotation by $60^\circ$. You can drag the vertices on the [interactive drawing](projects/torricelli/demo.html#en): the point $T$ and the lengths follow along.

## 0. The problem and the answer

Three points are given in the plane. Build roads so that every point can be reached from every other, with the least total length.

A shortest network has no cycles: a piece of any cycle can be thrown away. So it is a tree. For three points a tree is either two sides of the triangle, or a "star" of three segments with a common centre $P$. What remains is to minimise

$$
f(P) = |PA| + |PB| + |PC| .
$$

> **Answer.** If every angle of triangle $ABC$ is less than $120^\circ$, the minimum of $f$ is reached at a single point $T$ with
> $\angle ATB = \angle BTC = \angle CTA = 120^\circ$: the **Fermat point**, or **Torricelli point**.
> If $\angle C \ge 120^\circ$, the minimum is at the vertex $C$, and the shortest network is the sides $CA$ and $CB$.

![Equilateral triangles on the sides, the Simpson lines and the point T](figures/torricelli-construction.svg)

An equilateral triangle is built outward on each side. The dashed lines $AA'$, $BB'$, $CC'$ meet at $T$, which sees every side at $120^\circ$. The red star $TA + TB + TC$ is the shortest network.

## 1. A letter that went round

Around 1640 Pierre de Fermat, a lawyer in Toulouse and a mathematician by vocation, put this problem to Evangelista Torricelli. Fermat often sent colleagues problems and results without the solutions.

Torricelli had been Galileo's pupil and secretary and is remembered as the inventor of the mercury barometer. He solved the problem, in several ways, one of them "mechanical". He never published it: he died in 1647, before he turned forty. The story went on like this:

| Year | Who | What |
| --- | --- | --- |
| c. 1640 | Fermat | poses the problem in a letter to Torricelli |
| c. 1645 | Torricelli | $T$ is the common point of the circles around the equilateral triangles on the sides |
| 1647 | Cavalieri | in *Exercitationes geometricae* shows that $T$ sees the sides at $120^\circ$ |
| 1659 | Viviani | publishes the solution of his teacher Torricelli |
| 1750 | Simpson | the lines $AA'$, $BB'$, $CC'$ pass through $T$ |
| 1834 | Heinen | $AA' = BB' = CC' = TA + TB + TC$; the case of an angle $\ge 120^\circ$ |
| 1934 | Jarník and Kössler | the same problem for any number of points |

The key fact behind Torricelli's solution is known today as **Viviani's theorem** (§3).

## 2. Physics

Potential energy and the resultant of forces.

Take a horizontal table and drill three holes at $A$, $B$, $C$. Tie three strings of length $\ell$ in a knot $P$ on the table, pass the free ends through the holes and hang an equal weight of mass $m$ on each. Ignore friction.

**Energy.** A length $f(P)$ of string lies on the table and $3\ell - f(P)$ hangs below it. The shorter the string on the table, the lower the weights:

$$
U(P) = -mg\,\bigl(3\ell - f(P)\bigr) = \text{const} + mg\,f(P).
$$

Stable equilibrium is the minimum of $U$, which is exactly the minimum of $f$. The knot "finds" the point $T$ by itself.

**Forces.** Three tensions act on the knot, each equal to $mg$ and pointing to its hole. In equilibrium they add up to zero:

$$
mg\,\vec e_A + mg\,\vec e_B + mg\,\vec e_C = \vec 0 .
$$

Three vectors of equal length with zero sum, put head to tail, close into an equilateral triangle. Hence the angle between any two of them is $120^\circ$.

![Three equal forces at 120° and the same vectors put head to tail](figures/torricelli-forces.svg)

Left: the forces acting on the knot. Right: the same vectors head to tail; the triangle closes, so the sum is zero.

**An obtuse angle.** If $\angle C \ge 120^\circ$, the resultant of the two forces pulling towards $A$ and $B$ is at most $mg$. The third weight wins and the knot slips into the hole $C$. That is the second case of the answer.

A soap film between two clear plates with three pins does the same experiment. Surface tension shrinks the film's area, that is, the length of the network, and the films always meet three at a time at $120^\circ$.

## 3. Applied math

Areas and an equilateral triangle drawn around ours. Here we do not look for $T$; we check directly that it beats every other point.

> **Lemma (Viviani).** For every point $P$ inside an equilateral triangle of height $h$, the distances from $P$ to its three sides add up to $h$.

<details markdown="1">
<summary>Proof</summary>

Cut the triangle with side $a$ into three triangles with the common vertex $P$. Their heights are the distances $d_1$, $d_2$, $d_3$ from $P$ to the sides:

$$
\tfrac12 a h = S = \tfrac12 a d_1 + \tfrac12 a d_2 + \tfrac12 a d_3
\quad\Longrightarrow\quad d_1 + d_2 + d_3 = h .
$$

For a point outside the triangle the same equality holds with signed distances: negative for a side that has $P$ on its far side.
</details>

**Construction.** Through $A$, $B$, $C$ draw the lines perpendicular to $TA$, $TB$, $TC$. Two such lines meet at $180^\circ - 120^\circ = 60^\circ$. So they form an **equilateral triangle $\Delta$ around $ABC$**, and $TA$, $TB$, $TC$ are the distances from $T$ to its sides.

![The equilateral triangle around ABC and the distances from a point P to its sides](figures/torricelli-areas.svg)

Red: the distances from $T$ to the sides of the large triangle, which are also the roads. Blue dashes: the distances from an arbitrary point $P$ to the same sides.

**The estimate.** The distance from $P$ to the vertex $A$ is at least the distance from $P$ to the line through $A$. Adding up and applying the lemma to $P$ and to $T$ gives, for every point $P$,

$$
PA + PB + PC \;\ge\; d_1(P) + d_2(P) + d_3(P) \;=\; h \;=\; TA + TB + TC .
$$

Equality needs each of $PA$, $PB$, $PC$ to be perpendicular to its side of $\Delta$, that is, $P = T$. This is the Torricelli–Viviani proof.

**The same answer by calculus.** The gradient of $|PA|$ is the unit vector pointing from $A$ to $P$. The condition $\nabla f = 0$ says that three unit vectors add up to zero, so the angles are $120^\circ$ again, as for the forces in §2. The function $f$ is convex, so this point is the global minimum. On a computer, $T$ is found by Weiszfeld's iteration: each step is the average of $A$, $B$, $C$ with weights $1/|PA|$, $1/|PB|$, $1/|PC|$.

## 4. Pure geometry

No physics and no areas: just a rotation by $60^\circ$. The idea: turn part of the path so that the sum of three segments becomes the length of one broken line, and a broken line is never shorter than a straight one.

Rotate the plane by $60^\circ$ about $B$ so that $A$ goes to a point $A'$ on the other side of $AB$ from $C$. Let $P$ go to $P'$. Triangle $BPP'$ is isosceles with a $60^\circ$ apex angle, hence equilateral, so $PB = PP'$. A rotation keeps lengths, so $PA = P'A'$. Therefore

$$
PA + PB + PC = A'P' + P'P + PC \;\ge\; A'C .
$$

![A rotation by 60° about B turns the sum of distances into the broken line A′P′PC](figures/torricelli-rotation.svg)

The red broken line $A'P'PC$ has length $PA + PB + PC$ and is no shorter than the grey dashed segment $A'C$, which does not depend on $P$.

Equality holds when $A'$, $P'$, $P$, $C$ lie on one line. Then $\angle BPC = 180^\circ - \angle BPP' = 120^\circ$, and likewise $\angle BP'A' = 120^\circ$, that is, $\angle BPA = 120^\circ$. This is the point $T$, and it lies on the segment $A'C$, a Simpson line.

> **Pompeiu's theorem.** For an equilateral triangle $ABC$ and any point $M$ of the plane, $MA + MB \ge MC$, with equality when $M$ lies on the arc $AB$ of the circumcircle, that is, when $\angle AMB = 120^\circ$.

It is proved by the same $60^\circ$ rotation about a vertex. This solution is worked through in V. Yu. Protasov's lecture where all of this started (see the references).

## 5. How to construct it and how long it is

**With compass and ruler.** Build equilateral triangles $ABC'$ and $BCA'$ outward on $AB$ and $BC$. The lines $CC'$ and $AA'$ meet at $T$. Or intersect the circles around those triangles, as Torricelli did.

**The length of the network.** By §4 it equals $A'C$. The law of cosines then gives, for a triangle with sides $a$, $b$, $c$ and area $S$,

$$
(TA + TB + TC)^2 = \frac{a^2 + b^2 + c^2}{2} + 2\sqrt3\,S .
$$

<details markdown="1">
<summary>Proof</summary>

In triangle $A'BC$ the sides are $BA' = BA = c$ and $BC = a$, and the angle at $B$ is $\angle B + 60^\circ$. By the law of cosines

$$
A'C^2 = a^2 + c^2 - 2ac\cos(B + 60^\circ) = a^2 + c^2 - ac\cos B + \sqrt3\,ac\sin B .
$$

Substitute $2ac\cos B = a^2 + c^2 - b^2$ and $ac\sin B = 2S$:
$A'C^2 = a^2 + c^2 - \tfrac12(a^2 + c^2 - b^2) + 2\sqrt3\,S = \tfrac12(a^2+b^2+c^2) + 2\sqrt3\,S$.
</details>

**What the point $T$ saves.** For an equilateral triangle with side 1 the formula gives $\tfrac32 + 2\sqrt3\cdot\tfrac{\sqrt3}{4} = 3$, so the length is $\sqrt3 \approx 1.732$. Without $T$ two sides would be needed, length 2. The saving is $1 - \sqrt3/2 \approx 13.4\%$, and for three points it is never larger. The flatter the triangle, the smaller the saving; at an angle of $120^\circ$ it drops to zero.

## 6. What Napoleon has to do with it

> **Napoleon's theorem.** If equilateral triangles are built outward on the sides of any triangle, their centres form an equilateral triangle.

![Torricelli's circles through T and the Napoleon triangle of their centres](figures/torricelli-napoleon.svg)

The grey circles go around the outer equilateral triangles and all pass through $T$. The blue triangle with vertices at their centres is equilateral.

The theorem is tied directly to the Torricelli point. The centres of the outer triangles are the centres of Torricelli's circles, and all three circles pass through $T$: from every point of each arc the side is seen at $120^\circ$. Two of these circles meet at $T$ and at a shared vertex, say $C$, and the line of their centres is perpendicular to the common chord $TC$. So the sides of the Napoleon triangle are perpendicular to $TA$, $TB$, $TC$ and meet at $180^\circ - 120^\circ = 60^\circ$. It is the picture of §3 again, only smaller.

**Did Napoleon prove it?** Probably not. Napoleon did love geometry and knew Laplace and Lagrange well. Laplace is said to have told him in 1797: "We expect all things from you, General, except a lesson in geometry." But the earliest known appearance of the theorem in print is a question by William Rutherford in the English almanac *The Ladies' Diary* for 1825, four years after the emperor's death, and Napoleon's name is not there. Similar problems were set in a University of Dublin examination in 1820. The earliest known attribution to Napoleon is in Faifofer's Italian school geometry of 1911.

## 7. More than three points: Steiner networks

For $n$ points the shortest network is again a tree, but with extra junctions, the **Steiner points**. Exactly three roads meet at each of them, at $120^\circ$, so locally it is always our problem. There are at most $n - 2$ Steiner points.

The hard part is elsewhere: there are so many ways to join the points by a tree that the general problem is NP-hard. It comes up in planning roads, pipelines and power grids and in routing microchips. Jarník and Kössler stated it for any number of points in 1934; the name "Steiner problem" stuck thanks to Courant and Robbins' book *What Is Mathematics?*.

How much shorter can a Steiner network be than the minimum spanning tree, the network without extra junctions? The Gilbert–Pollak conjecture (1968) says: by no more than the same $13.4\%$ as for the equilateral triangle. A proof published in 1990 turned out to have a gap, so in general the question is considered open.

## References

- V. Yu. Protasov. [Algorithms for choosing roads and networks. Steiner networks](https://habr.com/ru/companies/yandex/articles/215931/) — a lecture at Yandex; article and video on Habr (in Russian).
- [The Torricelli Point](https://demonstrations.wolfram.com/TheTorricelliPoint/) — Wolfram Demonstrations Project: Torricelli, Cavalieri, Simpson, Heinen.
- J. Krarup, K. Roos. [On the Fermat point of a triangle](https://www.nieuwarchief.nl/serie5/pdf/naw5-2017-18-4-280.pdf). Nieuw Archief voor Wiskunde, 2017.
- [Viviani Polytopes and Fermat Points](https://arxiv.org/abs/1008.1236) — arXiv:1008.1236; what exactly Viviani proved.
- [Napoleon's Theorem](https://mathpages.com/home/kmath270/kmath270.htm) — MathPages; the theorem's history, Rutherford and Faifofer.
- R. Courant, H. Robbins. What Is Mathematics? Ch. VII, §5: Steiner's problem.
