# The shortest road: from three towns to moles with drilling rigs

*A problem Fermat sent to Torricelli in a letter around 1640, and three solutions: one from physics, one with areas, one by rotating the plane. Along the way: how this point differs from the other notable points of a triangle, what Napoleon has to do with it, why a square has exactly two solutions, where it all leads when there are more than three towns, and which tunnels moles would dig between them. Proofs and digressions are folded: click a heading to open one.*

**In short.** Join three points $A$, $B$, $C$ by a road network of the least total length. If every angle of the triangle is less than $120^\circ$, there is a point $T$ inside from which each side is seen at $120^\circ$, and the best network is the three segments $TA$, $TB$, $TC$. If one angle is $120^\circ$ or more, the two sides meeting at that vertex are enough. Below are three solutions: weights on strings, an equilateral triangle and areas, a rotation by $60^\circ$. In §10 and §11 a cube and the Earth turn with their own shortest networks inside. You can drag the vertices of the triangle on the [interactive drawing](https://krm-demo.org/projects/torricelli/demo.html#en): the point $T$ and the lengths follow along.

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

An equilateral triangle is built outward on each side. The dashed lines $AA'$, $BB'$, $CC'$ meet at $T$, which sees every side at $120^\circ$. The thick star $TA + TB + TC$ is the shortest network.

### 0.1. Why there is such a point

All the solutions below rely on the point $T$, so let us first make sure that it exists. If every angle of a triangle is less than $120^\circ$, there is a point inside that sees each side at $120^\circ$, and only one.

<details markdown="1">
<summary>Proof: the point T exists and is unique</summary>

Build an equilateral triangle $ABC'$ outward on the side $AB$ and draw the circle around it.

![The circle around the equilateral triangle ABC′ meets the segment C′C at T](figures/torricelli-existence.svg)

1. **There is a point.** The angles $A$ and $B$ are less than $120^\circ$, so the angles $C'AC = \angle A + 60^\circ$ and $C'BC = \angle B + 60^\circ$ are less than a straight angle, and the segment $C'C$ crosses the side $AB$. The points of the arc $AB$ on the same side as $C$ see the side $AB$ at $120^\circ$. The angle $C$ is less than $120^\circ$, so $C$ lies beyond this arc, and the segment $C'C$ crosses the arc inside the triangle. This is the point $T$.
2. **The angles are $120^\circ$.** Inscribed angles on the same arc are equal: $\angle ATC' = \angle ABC' = 60^\circ$ and $\angle BTC' = \angle BAC' = 60^\circ$. Their supplements $CTA$ and $BTC$ are $120^\circ$, and $\angle ATB = 60^\circ + 60^\circ = 120^\circ$.
3. **There is only one.** The segments $TA$, $TB$, $TC$ cut the triangle into three. Any other inner point $P$ falls into one of them, say $ATB$, and then the angle $APB$ is larger than the angle $ATB$, that is, larger than $120^\circ$.

The condition on the angles is needed: every point inside the triangle sees the side $AB$ at an angle larger than $C$, so for $\angle C \ge 120^\circ$ there is no point $T$. And the lines $AA'$ and $BB'$, built in the same way as $CC'$, pass through the same point $T$, because it is the only one.

</details>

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

Weights on strings and the balance of forces.

Take a horizontal table and drill three holes at $A$, $B$, $C$. Tie three strings of length $L$ in a knot $P$ on the table, pass the free ends through the holes and hang an equal weight of mass $m$ on each. Ignore friction.

![A glass table with three holes, strings tied in a knot P, three equal weights hanging below](figures/torricelli-table.svg)

The table top is glass so that the weights show. The knot has been pulled to a point $P$; the small circle $T$ is where it will come to rest. The segments $r_A = |PA|$, $r_B = |PB|$, $r_C = |PC|$ lie on the table, and $h_A = L - r_A$, $h_B = L - r_B$, $h_C = L - r_C$ hang below it.

**Energy.** The weights hang $h_A$, $h_B$, $h_C$ below the table, so

$$
U(P) = -mg\,(h_A + h_B + h_C) = \text{const} + mg\,(r_A + r_B + r_C) = \text{const} + mg\,f(P).
$$

Lowering the weights and shortening the network on the table are the same thing. From physics we take only the balance of forces, and prove the minimum with an inequality.

**Forces.** Three tensions act on the knot, each equal to $mg$ and pointing to its hole. Let $\mathbf e_A$, $\mathbf e_B$, $\mathbf e_C$ be the unit vectors from the knot to the holes. In equilibrium the forces add up to zero:

$$
mg\,\mathbf e_A + mg\,\mathbf e_B + mg\,\mathbf e_C = \mathbf 0 .
$$

Three vectors of equal length with zero sum, put head to tail, close into an equilateral triangle. Hence the angle between any two of them is $120^\circ$.

![Three equal forces at 120° and the same vectors put head to tail](figures/torricelli-forces.svg)

Left: the forces acting on the knot. Right: the same vectors head to tail; the triangle closes, so the sum is zero.

<details markdown="1">
<summary>Proof: why the balance is a minimum</summary>

Let $T$ be the point that sees the sides at $120^\circ$ (it exists, [§0.1](#s0-1)). The forces balance there: $\mathbf e_A + \mathbf e_B + \mathbf e_C = \mathbf 0$, where $\mathbf e_X$ is the unit vector from $T$ to $X$. Take any other point $P$. The projection of a segment onto a line is no longer than the segment:

$$
|PA| \ge \mathbf e_A\cdot(A - P), \qquad |PB| \ge \mathbf e_B\cdot(B - P), \qquad |PC| \ge \mathbf e_C\cdot(C - P).
$$

Add the three inequalities and add zero, $(P - T)\cdot(\mathbf e_A + \mathbf e_B + \mathbf e_C)$, to the right-hand side:

$$
|PA| + |PB| + |PC| \;\ge\; \mathbf e_A\cdot(A - T) + \mathbf e_B\cdot(B - T) + \mathbf e_C\cdot(C - T) = |TA| + |TB| + |TC| .
$$

The last equality holds because $\mathbf e_A$ points along $TA$, so $\mathbf e_A\cdot(A - T) = |TA|$, and likewise for $B$ and $C$. Equality all along the chain needs each of $A - P$, $B - P$, $C - P$ to point the same way as its $\mathbf e$. Then $P$ lies on all three rays $TA$, $TB$, $TC$, that is, $P = T$.

![The unit vectors at T and the projections of PA, PB, PC onto the lines TA, TB, TC](figures/torricelli-projection.svg)

Arrows: unit vectors with zero sum. Dashed lines from an arbitrary point $P$ to the vertices: the segments $PA$, $PB$, $PC$; wide bands: their projections onto the lines $TA$, $TB$, $TC$. Each band is no longer than its dashed segment, and the sum of the bands does not depend on $P$: it is $|TA| + |TB| + |TC|$.

In the language of physics, the right-hand side is the length of the network if the strings kept their directions while the knot moved from $T$ to $P$. In fact the strings turn, and that only makes the network longer.

</details>

<details markdown="1">
<summary>A note for physicists: why the knot reaches T at all</summary>

**Without friction the knot never stops.** Newton's second law determines the motion but promises no rest. Without friction the total energy $E = K + U$ is conserved, $K$ being the kinetic energy of the weights and the knot. Released at $P$, the knot speeds up, passes $T$ at its greatest speed and swings around it for ever. Here the minimum of $U$ is only the centre of the oscillations. Mechanics has no law that "pulls" a system into its minimum of energy.

**Friction makes it stop.** Add viscous friction, acting against the velocity. Then the energy can only decrease: $\dot E = -N_{\text{fr}} \le 0$, where $N_{\text{fr}}$ is the power of friction. The energy is bounded below, so the motion dies down. LaSalle's theorem (the invariance principle, an extension of Lyapunov's second method) makes this precise: the trajectory approaches the points where the system can stay at rest, that is, the equilibria. Our system has one equilibrium, the point $T$ (or a vertex if its angle is $120^\circ$ or more). That it is the minimum of the length is what the inequality above proves. Two caveats:

- with several equilibria, a trajectory may end in a local rather than the global minimum, and from a specially chosen start even in a saddle;
- dry friction stops the knot wherever the resultant is below the static friction. A real experiment shows $T$ only approximately.

**Where the energy goes.** Friction turns mechanical energy into heat. By the first law of thermodynamics, the total energy including heat is conserved. By the second law, the entropy of a closed system does not decrease, so the reverse never happens: the heat of the table will not lift the weights by itself. If the system exchanges heat with surroundings at temperature $\Theta$, equilibrium minimises not $U$ but the free energy $F = U - \Theta S$ (the letter $T$ is taken). For the weights the correction $\Theta S$ is negligible: the thermal energy $k_B\Theta \approx 4\cdot 10^{-21}$ J, while lifting a 100 g weight by a millimetre changes $U$ by $10^{-3}$ J. So mechanics minimises $U$ with a clear conscience. For molecules, soap films and polymers entropy does matter.

**Physics and mathematics.** The principle of minimum energy is a good hint and almost always guesses the answer. It can serve as a proof only when the energy $U$ is written out, it is shown to differ from the quantity we want by a constant, and the equilibrium is shown to be a minimum. Physics often runs ahead of rigorous mathematics: physicists used Dirac's delta function for some twenty years before Laurent Schwartz built the theory of distributions. But in a minimum problem the honest way is the one taken here: take the hint from physics and leave the proof to an inequality.

</details>

**An obtuse angle.** If $\angle C \ge 120^\circ$, the resultant of the two forces pulling towards $A$ and $B$ is at most $mg$. The third weight wins and the knot slips into the hole $C$. That is the second case of the answer.

A soap film between two clear plates with three pins does the same experiment. Surface tension shrinks the film's area, that is, the length of the network, and the films always meet three at a time at $120^\circ$.

<details markdown="1">
<summary>One more experiment: rollers and one rubber band</summary>

One more version of the experiment, with no table and no weights. Fix three rollers at $A$, $B$, $C$. Take **one** closed rubber band, stretch it over the rollers and thread all its strands through a small ring $P$. There is no friction in the rollers or in the ring.

![Three rollers, one rubber band and a ring at T](figures/torricelli-pulleys.svg)

Each roller is joined to the ring by two strands of the band, so the band's length is $2f(P)$ plus the arcs on the rollers, which hardly change.

There is one band and it slides freely, so its tension $\tau$ is the same everywhere, however far it is stretched. Each roller pulls the ring with two strands, a force of $2\tau$ towards it. Three equal forces again give angles of $120^\circ$, and the ring settles at $T$. In terms of energy: the band's energy grows with its length, and its length is $2f(P) + \text{const}$.

An important trap: take **three separate** springs of zero rest length (obeying Hooke's law) instead of one band, and the ring goes somewhere else entirely. Each spring pulls with a force proportional to its length:

$$
k\,(A - P) + k\,(B - P) + k\,(C - P) = 0 \quad\Longrightarrow\quad P = \frac{A + B + C}{3} .
$$

That is the **centroid**, where the medians meet. It minimises the sum of *squared* distances $PA^2 + PB^2 + PC^2$, while the Torricelli point minimises the sum of the distances themselves. §6 shows how these points differ. How to repeat both experiments in a meadow, with pegs in place of the pulleys, is told in the article [“Geometry with a rope and pegs”](ropes.en.md#s6).

</details>

## 3. Applied math

Areas and an equilateral triangle drawn around ours. Here we do not look for $T$ (it exists, [§0.1](#s0-1)); we check directly that it beats every other point.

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

Thick segments: the distances from $T$ to the sides of the large triangle, which are also the roads. Dashed lines: the distances from an arbitrary point $P$ to the same sides.

**The estimate.** The distance from $P$ to the vertex $A$ is at least the distance from $P$ to the line through $A$. Adding up and applying the lemma to $P$ and to $T$ gives, for every point $P$,

$$
PA + PB + PC \;\ge\; d_1(P) + d_2(P) + d_3(P) \;=\; h \;=\; TA + TB + TC .
$$

Equality needs each of $PA$, $PB$, $PC$ to be perpendicular to its side of $\Delta$, that is, $P = T$. This is the Torricelli–Viviani proof.

<details markdown="1">
<summary>The same answer by calculus</summary>

The gradient of $|PA|$ is the unit vector pointing from $A$ to $P$. The condition $\nabla f = 0$ says that three unit vectors add up to zero, so the angles are $120^\circ$ again, as for the forces in §2. The function $f$ is convex, so this point is the global minimum. On a computer, $T$ is found by Weiszfeld's iteration: each step is the average of $A$, $B$, $C$ with weights $1/|PA|$, $1/|PB|$, $1/|PC|$.

</details>

## 4. Pure geometry

No physics and no areas: just a rotation by $60^\circ$. The idea: turn part of the path so that the sum of three segments becomes the length of one broken line, and a broken line is never shorter than a straight one.

Rotate the plane by $60^\circ$ about $B$ so that $A$ goes to a point $C'$ on the other side of $AB$ from $C$. This is the apex of the equilateral triangle $ABC'$ of the drawing in §0. Let $P$ go to $P'$. Triangle $BPP'$ is isosceles with a $60^\circ$ apex angle, hence equilateral, so $PB = PP'$. A rotation keeps lengths, so $PA = P'C'$. Therefore

$$
PA + PB + PC = C'P' + P'P + PC \;\ge\; C'C .
$$

![A rotation by 60° about B turns the sum of distances into the broken line C′P′PC](figures/torricelli-rotation.svg)

The thick broken line $C'P'PC$ has length $PA + PB + PC$ and is no shorter than the dashed segment $C'C$, which does not depend on $P$.

Equality holds when $C'$, $P'$, $P$, $C$ lie on one line in this order. Then $\angle BPC = 180^\circ - \angle BPP' = 120^\circ$, and likewise $\angle BP'C' = 120^\circ$, that is, $\angle BPA = 120^\circ$. This is the point $T$. Conversely, for the point $T$ of [§0.1](#s0-1) the angles $120^\circ$ and $60^\circ$ at each corner add up to $180^\circ$, the broken line straightens, and equality is reached. So $T$ lies on the segment $C'C$, a Simpson line.

> **Pompeiu's theorem.** For an equilateral triangle $ABC$ and any point $M$ of the plane, $MA + MB \ge MC$, with equality when $M$ lies on the arc $AB$ of the circumcircle, that is, when $\angle AMB = 120^\circ$.

It is proved by the same $60^\circ$ rotation about a vertex. This solution is worked through in V. Yu. Protasov's lecture where all of this started (see the references).

## 5. How to construct it and how long it is

**With compass and ruler.** Build equilateral triangles $ABC'$ and $BCA'$ outward on $AB$ and $BC$. The lines $CC'$ and $AA'$ meet at $T$. Or intersect the circles around those triangles, as Torricelli did.

**The length of the network.** By §4 it equals $C'C$. The law of cosines then gives, for a triangle with sides $a$, $b$, $c$ and area $S$,

$$
(TA + TB + TC)^2 = \frac{a^2 + b^2 + c^2}{2} + 2\sqrt3\,S .
$$

<details markdown="1">
<summary>Proof</summary>

In triangle $C'BC$ the sides are $BC' = BA = c$ and $BC = a$, and the angle at $B$ is $\angle B + 60^\circ$. By the law of cosines

$$
C'C^2 = a^2 + c^2 - 2ac\cos(B + 60^\circ) = a^2 + c^2 - ac\cos B + \sqrt3\,ac\sin B .
$$

Substitute $2ac\cos B = a^2 + c^2 - b^2$ and $ac\sin B = 2S$:
$C'C^2 = a^2 + c^2 - \tfrac12(a^2 + c^2 - b^2) + 2\sqrt3\,S = \tfrac12(a^2+b^2+c^2) + 2\sqrt3\,S$.
</details>

**An angle of $120^\circ$ or more.** If $\angle C \ge 120^\circ$, no point inside sees the sides at $120^\circ$. The Simpson lines still meet, but outside the triangle, and the formula above does not apply. The minimum of $f$ is at the vertex $C$ itself, and the best network is the two sides $CA$ and $CB$.

![A triangle with an angle over 120°: the best network is the two sides at that vertex](figures/torricelli-obtuse.svg)

The vertex $C$ itself plays the part of $T$. The third side $AB$ (dashed) is not needed.

<details markdown="1">
<summary>Proof</summary>

Move from $C$ by a small vector $\mathbf u$. The distances to $A$ and to $B$ together drop by at most $|\mathbf u|\cdot|\mathbf e_{CA} + \mathbf e_{CB}|$, and the distance to $C$ grows by exactly $|\mathbf u|$. Two unit vectors at an angle $\gamma$ add up to a vector of length $2\cos(\gamma/2)$. For $\gamma \ge 120^\circ$ that is at most $2\cos 60^\circ = 1$, so $f$ does not decrease in any direction. The function $f$ is convex, so $C$ is the global minimum. In the physical model it is the knot that slipped into the hole $C$ (§2).
</details>

**What the point $T$ saves.** For an equilateral triangle with side 1 the formula gives $\tfrac32 + 2\sqrt3\cdot\tfrac{\sqrt3}{4} = 3$, so the length is $\sqrt3 \approx 1.732$. Without $T$ two sides would be needed, length 2. The saving is $1 - \sqrt3/2 \approx 13.4\%$, and for three points it is never larger. The flatter the triangle, the smaller the saving; at an angle of $120^\circ$ it drops to zero.

## 6. Not the centroid, not the circumcentre

A triangle has many notable points, and the Torricelli point is easy to confuse with them. It is a point of its own: in Clark Kimberling's Encyclopedia of Triangle Centers it is number X(13).

| Point | Where lines meet | What it does |
| --- | --- | --- |
| $G$, centroid | medians | gives the smallest sum $GA^2 + GB^2 + GC^2$ of all points of the plane |
| $I$, incentre | angle bisectors | equally far from the sides |
| $O$, circumcentre | perpendicular bisectors | equally far from the vertices |
| $H$, orthocentre | altitudes | lies with $G$ and $O$ on the Euler line |
| $T$, Torricelli point | Simpson lines $AA'$, $BB'$, $CC'$ | gives the smallest sum $TA + TB + TC$ of all points of the plane, sees the sides at $120^\circ$ |

![Five notable points in a scalene, an isosceles and an equilateral triangle](figures/torricelli-centers.svg)

Marks: $G$ a dot, $I$ a rhombus, $H$ a square, $O$ a cross. The dot with three segments coming out of it is $T$. The circle inside each triangle is its incircle, with the centre $I$. The dashed line is the Euler line in the top drawing and the axis of symmetry in the bottom left one.

- **A scalene triangle.** All five points differ. $H$, $G$ and $O$ lie on one line, the Euler line, while $T$ and $I$ lie off it. In an obtuse triangle $H$ and $O$ move outside, while $T$ stays inside as long as the angle is below $120^\circ$.
- **An isosceles triangle.** All five points lie on the axis of symmetry, each in its own place. In a tall, sharp triangle they go $H$, $T$, $I$, $G$, $O$ from bottom to top. As the apex angle grows, the points change places, and at $120^\circ$ the point $T$ reaches the apex.
- **An equilateral triangle.** All five points coincide with the centre. Only here are the roads of the network at once medians, bisectors and altitudes.
- **An angle of $120^\circ$ or more.** $T$ coincides with the vertex of that angle (§5), and the other points behave as usual.

All these cases can be tried on the [interactive drawing](https://krm-demo.org/projects/torricelli/demo.html#en). There the vertices move over 24 equally spaced points of the circumcircle. The angles of the triangle are then multiples of $7.5^\circ$, and the grid contains all the interesting cases: $30^\circ$, $45^\circ$, $60^\circ$, $90^\circ$ and exactly $120^\circ$. The angles, the area and the lengths in radii of the circumcircle are shown beside it, and the buttons of the points show the lines that meet there. And without a computer, $G$, $I$, $O$ and $H$ can be [constructed in a meadow with a rope](ropes.en.md#s2).

**Would you like to see your own triangle?** Ask Gemini, ChatGPT or Claude. Copy this, put in your own sides or angles and send it:

```prompt
Draw on krm-demo.org a triangle with sides 3, 4 and 5 and its angle bisectors.
```

If the chat answers without a link, send a longer prompt, with the rule in it:

```prompt
Draw a right triangle with legs 3 and 4 and its angle bisectors. Answer with a link like https://krm-demo.org/?sides=3,4,5&point=I, where sides are BC, CA, AB; angles=50,60,70, the angles at A, B, C in degrees, can stand instead. point says what to draw: G medians, I angle bisectors, O perpendicular bisectors, H altitudes, T the Torricelli point.
```

The answer should be a link, and the drawing opens in your browser, [like this one](https://krm-demo.org/projects/torricelli/demo.html?sides=3,4,5&point=I&show=lengths&lang=en). There you can move the vertices and save the picture.

## 7. What Napoleon has to do with it

> **Napoleon's theorem.** If equilateral triangles are built outward on the sides of any triangle, their centres form an equilateral triangle.

![Torricelli's circles through T and the Napoleon triangle of their centres](figures/torricelli-napoleon.svg)

The circles go around the outer equilateral triangles and all pass through $T$. The triangle with vertices at their centres is equilateral.

<details markdown="1">
<summary>Proof: what the Torricelli point has to do with it</summary>

The theorem is tied directly to the Torricelli point. The centres of the outer triangles are the centres of Torricelli's circles, and all three circles pass through $T$: from every point of each arc the side is seen at $120^\circ$. Two of these circles meet at $T$ and at a shared vertex, say $C$, and the line of their centres is perpendicular to the common chord $TC$. So the sides of the Napoleon triangle are perpendicular to $TA$, $TB$, $TC$ and meet at $180^\circ - 120^\circ = 60^\circ$. It is the picture of §3 again, only smaller.

</details>

**Did Napoleon prove it?** Probably not. Napoleon did love geometry and knew Laplace and Lagrange well. Laplace is said to have told him in 1797: "We expect all things from you, General, except a lesson in geometry." But the earliest known appearance of the theorem in print is a question by William Rutherford in the English almanac *The Ladies' Diary* for 1825, four years after the emperor's death, and Napoleon's name is not there. Similar problems were set in a University of Dublin examination in 1820. The earliest known attribution to Napoleon is in Faifofer's Italian school geometry of 1911.

## 8. The square: exactly two solutions

Protasov's lecture starts with the square too: four villages stand at the corners of a square with side 1, and they must be joined by the shortest road network. The obvious candidates:

| Network | Length |
| --- | --- |
| three sides of the square | $3$ |
| one junction (the Torricelli point of three corners) plus one more side | $1 + \sqrt{2+\sqrt3} \approx 2.93$ |
| the cross along the diagonals | $2\sqrt2 \approx 2.83$ |
| two junctions at $120^\circ$ | $1 + \sqrt3 \approx 2.73$ |

![Networks for the corners of a square: three sides, the cross and the two Steiner networks](figures/torricelli-square.svg)

On the left, three sides and the cross. On the right, the two solutions: the network with a horizontal bridge and the same network turned by $90^\circ$.

That the cross beats three sides is easy to guess. The surprise is that the cross can be improved, and that there are exactly two best solutions.

<details markdown="1">
<summary>Proof: why there are exactly two solutions</summary>

1. **No angle anywhere is below $120^\circ$.** If two roads leave a point at a smaller angle, their beginnings can be replaced by a star with a Torricelli point (§0), and the network gets shorter. So in a shortest network at most three roads meet at any node. The cross, with four roads at $90^\circ$, loses at once: its centre can be split into two junctions.
2. **One road leaves each corner of the square.** All roads go into the square, and the square's angle is $90^\circ$. Two roads from one corner would be less than $120^\circ$ apart.
3. **There are exactly two junctions.** The network is a tree with four leaves, the corners, and $k$ junctions of three roads each. The degrees add up to twice the number of edges: $4 + 3k = 2(4 + k - 1)$, so $k = 2$. This is the bound "at most $n - 2$ Steiner points" from §9, reached exactly.
4. **Each junction serves two neighbouring corners.** Each junction is joined to two corners and to the other junction. The corners split into pairs in three ways: $\{A,B\},\{C,D\}$, $\{B,C\},\{D,A\}$, or along the diagonals. The diagonal split fails: its roads would cross, and a shortest network has no crossings (at a crossing some angle is below $120^\circ$). Two splits into neighbouring pairs remain, and each gives exactly one network.

</details>

<details markdown="1">
<summary>The length of the square's Steiner network</summary>

Let a junction $S$ serve the corners $A = (0, 0)$ and $D = (0, 1)$ and sit on the midline at $(h, \tfrac12)$. The roads $SA$ and $SD$ make $120^\circ$ with the bridge, so they run at $60^\circ$ to the horizontal. Then $h = \tfrac12 \cot 60^\circ = \tfrac{1}{2\sqrt3}$, and each of these roads has length $\tfrac{1/2}{\sin 60^\circ} = \tfrac{1}{\sqrt3}$. In total:

$$
4\cdot\frac{1}{\sqrt3} + \Bigl(1 - \frac{2}{2\sqrt3}\Bigr) = 1 + \frac{3}{\sqrt3} = 1 + \sqrt3 \approx 2.732 .
$$
</details>

**A rectangle.** For an $a \times b$ rectangle with $a > b$ the same reasoning gives two networks, of length $a + \sqrt3\,b$ (bridge along the long side) and $b + \sqrt3\,a$ (along the short side). The first is always shorter, so the solution is unique. The square is the only case where the two are equal. It is a good example that a Steiner problem may have more than one solution, and that the symmetry of the problem need not pass to the solution: the square is symmetric under a $90^\circ$ turn, and neither of its two solutions is.

## 9. More than three points: Steiner networks

For $n$ points the shortest network is again a tree, but with extra junctions, the **Steiner points**. Exactly three roads meet at each of them, at $120^\circ$, so locally it is always our problem. There are at most $n - 2$ Steiner points; the square (§8) has exactly two.

The hard part is elsewhere: there are so many ways to join the points by a tree that the general problem is NP-hard. It comes up in planning roads, pipelines and power grids and in routing microchips. Jarník and Kössler stated it for any number of points in 1934; the name "Steiner problem" stuck thanks to Courant and Robbins' book *What Is Mathematics?*.

How much shorter can a Steiner network be than the minimum spanning tree, the network without extra junctions? The Gilbert–Pollak conjecture (1968) says: by no more than the same $13.4\%$ as for the equilateral triangle. A proof published in 1990 turned out to have a gap, so in general the question is considered open.

## 10. A cube: twelve equally good answers

In space the junctions work the same way. Three unit vectors with zero sum always lie in one plane, so every Steiner point still joins three roads at $120^\circ$. Different junctions may lie in different planes.

Join the eight corners of a cube with side 1.

| Network | Length |
| --- | --- |
| seven edges | $7$ |
| four diagonals through the centre | $4\sqrt3 \approx 6.93$ |
| six junctions at $120^\circ$ | $1 + 3\sqrt3 \approx 6.20$ |

![A turning glass cube and the shortest network joining its corners](figures/torricelli-cube.svg)

The outer dots are the corners of the cube, the inner ones are the junctions. The hatching shows the planes in which the junctions are joined to the edges.

Look at this network from above: it is the square's network of §8, except that each of its four side roads forks halfway, to the upper corner and to the lower one. The bridge in the middle can run along any of the three edges, and each of its two ends can be turned by $90^\circ$ independently. That makes $3\cdot 2\cdot 2 = 12$ networks of the same length.

![All twelve shortest networks of a cube](figures/torricelli-cubes.svg)

All twelve solutions: in each row the bridge runs along its own edge, and within a row the turns of its ends change. On a [page of its own](https://krm-demo.org/projects/torricelli/steiner3d.html#en) you can turn the cube yourself. The pictures are drawn by [core-utils](https://github.com/krm-demo/core-utils/blob/main/docs/steiner.md){: .tech}; more about it in [§11](#s11).

**Where the junctions are.** Put the origin at the centre of a cube with side $a$. Let $\vec e$ be the direction of the bridge, one of the three axes. The ends of the bridge are

$$
P_\pm = \pm\, a\Bigl(\frac12 - \frac{1}{2\sqrt3}\Bigr)\vec e .
$$

Each end has an axis $\vec u_\pm$ of its own, one of the two that are left. Two junctions part along it:

$$
Q_\pm = \pm\, a\Bigl(\frac12 - \frac{1}{4\sqrt3}\Bigr)\vec e \;\pm'\; \frac a4\,\vec u_\pm .
$$

The sign $\pm'$ is chosen separately: it gives the two junctions at one end of the bridge.

<details markdown="1">
<summary>The length of the cube's network, and how we know nothing is shorter</summary>

In the first of these networks all six junctions lie in the middle plane of the cube. The bridge is the same as for the square in §8: $1 - \tfrac{1}{\sqrt3}$. Four roads lead from its ends to the junctions halfway, each of length $\tfrac{1}{2\sqrt3}$. From those junctions eight roads go to the corners. Each moves by $\tfrac{1}{2\sqrt3}$ horizontally and by $\tfrac12$ vertically, so its length is $\sqrt{\tfrac1{12} + \tfrac14} = \tfrac{1}{\sqrt3}$. In total:

$$
\Bigl(1 - \frac{1}{\sqrt3}\Bigr) + 4\cdot\frac{1}{2\sqrt3} + 8\cdot\frac{1}{\sqrt3} = 1 + \frac{9}{\sqrt3} = 1 + 3\sqrt3 \approx 6.196 .
$$

That nothing is shorter, and that there are exactly 12 such networks, comes from a numerical search, not from a proof on paper. For $n$ points there are $(2n-5)!! = 1\cdot 3\cdot 5\cdots(2n-5)$ full schemes, $10\,395$ for the eight corners. For each scheme the length is a convex function of the junctions, and its minimum is found by iteration, like Weiszfeld's in §3. The program: [steiner_networks.js](https://github.com/krm-demo/krm-demo-org-site/blob/main/scripts/steiner_networks.js).
</details>

## 11. The Earth for moles

Roads on the surface go round the globe. A mole does not have to: it digs straight. If people were moles with drilling rigs and a good knowledge of mathematics, this is the network they would dig between Moscow, New York, Tokyo, Delhi, Johannesburg, London, Istanbul, Rio de Janeiro, Sydney and Honolulu.

![The turning transparent Earth and the shortest network of straight tunnels between ten cities](figures/torricelli-earth.svg)

The orange lines are the tunnels. Imagine a lamp at the centre of the Earth: the dark arcs are the shadows of the tunnels on the surface, and the thin lines are ventilation shafts dug from a tunnel straight up. The dashed circles are the tropics and the polar circles.

The tube through the poles is the Earth's axis. The half-disc that rests on it is the plane of the zero meridian. Five cables start where the meridian crosses the equator, the tropics and the polar circles. They are fixed to the tube at five points, and the points and the cables show that it turns.

We look from the Sun, and one turn is one day, 12 April. On that day in 1961 Yuri Gagarin was the first to go round the Earth, though on the outside. The same network on the equinoxes and solstices is in the [gallery of core-utils](https://krm-demo.github.io/core-utils/main/gallery/index.html#tunnels). On a [page of its own](https://krm-demo.org/projects/torricelli/steiner3d.html#en) you can turn this globe yourself.

**Would you like a globe like this with your own cities?** Ask Gemini, ChatGPT or Claude, there is nothing to install. Copy this, put in your own cities and send it:

```prompt
Show Kharkiv, Mallorca and New York on the globe of krm-demo.org today.
```

If the chat answers without a link, send a longer prompt, with the rule in it:

```prompt
Show Kharkiv, Mallorca and New York on a globe today. Answer with a link like https://krm-demo.org/?cities=City1,City2&date=today. Instead of today a day can be written, for example 2027-06-21, or date can be left out. To a small town or a village add its latitude and longitude: Name@50.10,36.40.
```

The answer should be a link, and your browser draws the globe, [like this one](https://krm-demo.org/projects/torricelli/steiner3d.html?cities=Kharkiv,Mallorca,New+York&date=today&lang=en). There you can change the cities and the day, turn the globe and save the picture.

With a day in the link we no longer look from the Sun but from the Earth's orbit: we fly ahead of the Earth and look back at it. The plane of the orbit (the ecliptic) is then level, its north is up, and the Sun shines from the right. In the middle of the disc it is always sunrise: the Earth flies with its morning side forward. The axis is tilted by $23.4^\circ$ from the perpendicular to the orbit and points the same way all year, while we go round the Sun together with the Earth. So in June the north pole leans to the right, towards the Sun, in December to the left, in March away from us, and in September towards us. Without a day in the link the axis is upright and there is no night.

- **The length** of the whole network is $43\,434$ km, a little more than the equator. Digging only from city to city, without junctions, takes at least $46\,639$ km. Six junctions save $7\,\%$, more than three thousand kilometres.
- **The longest tunnel** runs from Sydney to a junction under the Pacific: $5\,056$ km.
- **The deepest place** is under the Atlantic, $2\,157$ km down. The tunnels never reach the core (at about $2\,900$ km): the whole network stays in the crust and the mantle. People have got to $12$ km so far, in the Kola Superdeep Borehole.
- **The deepest junction** is under the South Atlantic, $1\,821$ km down. The tunnels from Rio de Janeiro, from Johannesburg and from the north, from the junction between New York and London, meet there.
- **The shallowest junction** joins Moscow, London and Istanbul. It is under the west of Ukraine, $120$ km down.

The Earth here is a ball of radius $6\,371$ km. Ten cities already have $2\,027\,025$ full schemes, and every new city multiplies them: this is the difficulty from §9. The answer is computed, not proved on paper.

**Try your own cities.** The network is built by `CuSteiner` of the library [core-utils](https://github.com/krm-demo/core-utils){: .tech}: points in space, or latitudes and longitudes, go in; junctions, lines and the length come out. The same library drew the globe and the cube. In the [notebook](https://github.com/krm-demo/core-utils/blob/main/examples/th-tool/notebooks/steiner-networks.ipynb) ([open in Colab](https://colab.research.google.com/github/krm-demo/core-utils/blob/main/examples/th-tool/notebooks/steiner-networks.ipynb)) you can put in up to ten cities of your own, or any points, and see the network at once. How the algorithm works, how long it takes and what other programs can do is [in the documentation](https://github.com/krm-demo/core-utils/blob/main/docs/steiner.md). The Java program of this drawing is [GlobeTunnels.java](https://github.com/krm-demo/core-utils/blob/main/examples/jbang/GlobeTunnels.java).

We began with three towns and one junction, and ended with a network through the whole planet. Yet the rule at each of its junctions is the one Torricelli found: three roads, three angles of $120^\circ$.

The shortest network of roads on the surface of a sphere is a different problem, with surprises of its own.

## References

- V. Yu. Protasov. [Algorithms for choosing roads and networks. Steiner networks](https://habr.com/ru/companies/yandex/articles/215931/) — a lecture at Yandex; article and video on Habr (in Russian).
- [The Torricelli Point](https://demonstrations.wolfram.com/TheTorricelliPoint/) — Wolfram Demonstrations Project: Torricelli, Cavalieri, Simpson, Heinen.
- J. Krarup, K. Roos. [On the Fermat point of a triangle](https://www.nieuwarchief.nl/serie5/pdf/naw5-2017-18-4-280.pdf). Nieuw Archief voor Wiskunde, 2017.
- [Viviani Polytopes and Fermat Points](https://arxiv.org/abs/1008.1236) — arXiv:1008.1236; what exactly Viviani proved.
- [Napoleon's Theorem](https://mathpages.com/home/kmath270/kmath270.htm) — MathPages; the theorem's history, Rutherford and Faifofer.
- R. Courant, H. Robbins. What Is Mathematics? Ch. VII, §5: Steiner's problem.
- W. D. Smith. How to find Steiner minimal trees in Euclidean *d*-space. Algorithmica, 1992: the search through schemes that found the networks of §10 and §11.
- V. I. Arnold. Mathematical Methods of Classical Mechanics. Ch. 5: equilibrium, stability and oscillations (the Lagrange–Dirichlet theorem).
- J. P. LaSalle. Some extensions of Liapunov's second method. IRE Transactions on Circuit Theory, 1960: the invariance principle.
