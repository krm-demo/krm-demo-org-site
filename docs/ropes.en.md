# Geometry with a rope and pegs

*For anyone who misses mathematics while out in nature. How to construct four remarkable points of a triangle and the golden angle in a meadow, and what they might be good for in a forest or on the shore of a lake. The proofs are folded: click a heading to open one.*

**In short.** A taut rope is a ruler, and a rope looped over a peg is a compass. So whatever can be constructed on paper can be constructed in a meadow. And a little more: a rope can be wrapped round a circle, and that is exactly how the golden angle comes out, which compass and straightedge cannot construct. The same trick divides any angle into equal parts and measures the thickness of a tree. And with a rubber band added, the band finds the Torricelli point and the shortest round trip by itself.

## 1. The kit and four moves

You need about fifteen metres of rope that hardly stretches, ten pegs or so, and a few clothes pegs or coloured threads to mark places on the rope.

![Four moves: a midpoint, a perpendicular bisector, a perpendicular from a point, an angle bisector](figures/ropes-moves.svg)

Thick lines are rope, circles are pegs, matching ticks are equal lengths. The filled dot and the thick dashes are the result.

1. **Midpoint.** Stretch the rope from $A$ to $B$ and fold that piece in half.
2. **Perpendicular bisector.** Take a rope longer than $AB$, mark its middle and fix its ends at $A$ and $B$. Pull the mark to one side, then to the other, and drive in a peg each time. The line through these two pegs is perpendicular to $AB$ and cuts it in half.
3. **Perpendicular from a point $P$ to a line.** Fix the rope at $P$ and, with one and the same length, reach the line on the left and on the right. The midpoint between the two pegs is the foot of the perpendicular.
4. **Bisector of the angle $A$.** Measure the same length from the vertex along both sides. The bisector passes through the midpoint between the two pegs.

One theorem stands behind all four moves: in an isosceles triangle, the median to the base is also the altitude and the angle bisector.

<details markdown="1"><summary>A right angle from a single rope: how altars were built in ancient India</summary>

Rules for the rope are collected in the Śulba-sūtras, Indian manuals for building altars; the oldest of them are dated to about 800–500 BCE. One of the recipes goes like this. The ends of a rope 54 units long are fixed to pegs 36 units apart, and a mark is made 15 units from one end. Pull on the mark, and you get a triangle with sides 15, 36 and 39 whose angle at the nearer peg is a right one:

$$15^2 + 36^2 = 225 + 1296 = 1521 = 39^2.$$

With a rope of 12 equal steps, the triple $3, 4, 5$ does the job.

</details>

## 2. Four points of a triangle

Drive in three pegs $A$, $B$, $C$: in the figures $AB$, $BC$ and $AC$ are about 7, 6.5 and 4.7 metres. From here on, $a$, $b$ and $c$ are the lengths of the sides opposite the vertices $A$, $B$ and $C$, and $S$ is the area of the triangle. This triangle has a Torricelli point, the shortest road to all three vertices, and there is [a separate article](torricelli.en.md) about it; a rubber band helps to find it in [§6](#s6). Here are [the other four](torricelli.en.md#s6).

### 2.1. Point G: balance

![Two medians meet at the point G](figures/ropes-g.svg)

$M$ and $N$ are midpoints of sides. Thirds are marked on the median $AM$: $G$ is the second mark. The three parts of the meadow around $G$ have equal areas.

1. Find the midpoint $M$ of the side $BC$ and stretch the rope from $A$ to $M$.
2. Fold it in three. The point $G$ is the second mark from the vertex:

$$AG = \tfrac23\,AM.$$

**Check:** a rope from $B$ to the midpoint $N$ of the side $AC$ passes through the same point.

$G$ is the centre of mass. Ropes from $G$ to the three pegs divide the meadow into three parts of equal area. [See the medians in the interactive drawing](https://krm-demo.org/projects/torricelli/demo.html#en-G).

### 2.2. Point I: the largest circle

![Two angle bisectors, the point I and the inscribed circle](figures/ropes-i.svg)

The length $AC$ is measured from $A$, the length $BC$ from $B$. The dashes lead from the new pegs to $C$, and their midpoints lie on the bisectors.

1. On the side $AB$, measure the length $AC$ from $A$. The midpoint between the new peg and $C$ lies on the bisector of the angle $A$.
2. On the same side, measure the length $BC$ from $B$ and find the bisector of the angle $B$ in the same way.
3. The bisectors meet at the point $I$.

**Check:** drop a perpendicular from $I$ to one side and walk a circle with a rope of that length. It touches all three sides. Its radius $r$ is twice the area divided by the perimeter:

$$r = \frac{2S}{a + b + c}.$$

No larger circle fits into the triangle. [See the bisectors](https://krm-demo.org/projects/torricelli/demo.html#en-I).

<details markdown="1"><summary>Why no larger one fits</summary>

Let a circle of radius $\rho$ (the Greek letter rho) lie inside. Its centre is at least $\rho$ away from every side. The segments from the centre to the vertices cut the triangle into three, and the sum of their areas is

$$S \ge \tfrac12 a\rho + \tfrac12 b\rho + \tfrac12 c\rho = \tfrac12(a + b + c)\,\rho,$$

so $\rho \le r$. Equality is possible only when the centre is exactly $r$ away from all three sides, and that is the point $I$.

</details>

### 2.3. Point O: equally far from all the vertices

![Two perpendicular bisectors, the point O and the circumscribed circle](figures/ropes-o.svg)

A rope fixed at the ends of a side is pulled by its middle to both sides. The dashed lines meet at $O$, and the circle passes through all three vertices.

1. Construct the perpendicular bisector of the side $AC$ (move 2).
2. Construct the one of the side $BC$ in the same way.
3. They meet at the point $O$.

**Check:** a rope from $O$ to $A$ reaches $B$ and $C$ without retying. Its length $R$ is the radius of the circumscribed circle:

$$R = \frac{abc}{4S}.$$

If the triangle has an obtuse angle, $O$ ends up outside, beyond the longest side. [See the perpendicular bisectors](https://krm-demo.org/projects/torricelli/demo.html#en-O).

### 2.4. Point H: three altitudes

![The altitudes, the point H and the triangle of the feet of the altitudes](figures/ropes-h.svg)

$D$, $E$ and $F$ are the feet of the altitudes, the vertices of the shaded triangle.

1. Drop a perpendicular from $A$ to $BC$ (move 3); its foot is $D$.
2. Drop a perpendicular from $B$ to $AC$; its foot is $E$.
3. The ropes $AD$ and $BE$ meet at the point $H$.

**Check:** the line $CH$ meets $AB$ at a right angle, at the point $F$. [See the altitudes](https://krm-demo.org/projects/torricelli/demo.html#en-H).

The shaded triangle $DEF$ will come in handy in [§4](#s4). In an obtuse triangle $H$ goes outside, and in a right triangle it coincides with the vertex of the right angle.

### 2.5. An exam for the rope

![The points O, G and H on one line](figures/ropes-euler.svg)

Three equal pieces on the rope from $O$ to $H$. The circle beside it is the point $I$.

Stretch a rope from $O$ to $H$. The point $G$ has to lie on it, exactly a third of the way along:

$$OH = 3\,OG.$$

This is the Euler line, and it checks all the constructions at once. $I$ in general lies off it.

**How accurate will it be?** If every peg is off by about a centimetre, then in a triangle like this all four points shift by about a centimetre too. But put your marks far from the vertices: if you measure only a metre and a half for the bisector, the point $I$ goes off by 4–5 cm.

## 3. The golden angle

The golden angle divides a full turn in the golden ratio, denoted by the Greek letter phi: $\varphi = \frac{1 + \sqrt5}{2} \approx 1.618$, and the smaller part is

$$\frac{360^\circ}{\varphi^2} \approx 137.5^\circ.$$

This is the angle by which each next [seed of a sunflower](golden-frogs.en.md#s7) is turned.

### 3.1. Exactly: wrap the rope round a circle

An even round stump will do, or a bucket, or a circle drawn with a rope and a peg.

![A rope is taken off a circle, divided in the golden ratio and put back on the circle](figures/ropes-golden.svg)

The rope is taken off the circle, divided in the golden ratio and put back. The number at the top is the step in the list below.

1. Wrap the rope once round the circle, mark the length $L$ and stretch it on the ground: $AB = L$.
2. At the point $B$, put up the perpendicular $BC = \frac L2$: that is the rope folded in half.
3. Stretch a rope from $C$ to $A$ and measure $CD = CB$ on it.
4. Carry the rest over to $AB$: $AE = AD$. The point $E$ divides the rope in the golden ratio.
5. Put the rope back on the circle. The short part $EB$ takes up an arc of exactly one golden angle, seen from the centre.

<details markdown="1"><summary>Proof</summary>

By Pythagoras' theorem

$$AC = \sqrt{L^2 + \tfrac{L^2}{4}} = \tfrac{\sqrt5}{2}L,$$

$$AE = AD = \tfrac{\sqrt5 - 1}{2}\,L = \frac L\varphi.$$

What remains is

$$EB = L - \frac L\varphi = \frac{L}{\varphi^2},$$

because $1 = \frac1\varphi + \frac1{\varphi^2}$. The whole rope is a full turn, so $EB$ is $\frac{360^\circ}{\varphi^2}$.

The thickness of the rope does no harm: the rope goes back to the very circle it came from. If it stretches a little, that is fine too, as long as you pull equally hard every time: only the ratio matters.

</details>

<details markdown="1"><summary>Why compass and straightedge are not enough</summary>

If the golden angle could be constructed, so could this point of the unit circle:

$$e^{2\pi i/\varphi^2} = (-1)^{3 - \sqrt5},$$

where $e \approx 2.718$ is the base of natural logarithms and $i$ is the imaginary unit, $i^2 = -1$.

Compass and straightedge give only points with algebraic coordinates. But by the Gelfond–Schneider theorem, an algebraic number other than 0 and 1 raised to an algebraic irrational power is transcendental.

The rope gets round the ban because it straightens a circle: it turns an arc into a segment and back. Compass and straightedge cannot do that.

</details>

### 3.2. Quickly: count to eight

Ratios of Fibonacci numbers are almost golden. Tie knots at 21 equal steps along the rope, close it into a ring and count off 8 steps. The shift in the table is how far the peg moves on a circle of radius 1 metre.

| Part | Angle | Error | Shift |
| --- | --- | --- | --- |
| $\frac{3}{8}$ | $135^\circ$ | $-2.5^\circ$ | 4.4 cm |
| $\frac{5}{13}$ | $138.5^\circ$ | $+1.0^\circ$ | 1.7 cm |
| $\frac{8}{21}$ | $137.1^\circ$ | $-0.4^\circ$ | 0.6 cm |
| $\frac{13}{34}$ | $137.6^\circ$ | $+0.1^\circ$ | 0.2 cm |

The shift for $\frac{8}{21}$ is less than a centimetre, smaller than the error of a crooked peg. For a meadow it is the golden angle, and the exact way is for the soul.

And a lucky coincidence: with steps of 30 cm, a ring of 21 steps is a circle of almost exactly 1 metre in radius.

## 4. What it is for, in the forest and by the lake

| Point | Where it helps |
| --- | --- |
| $G$ | Divide a triangular meadow fairly among three people. Hang a triangular table top on a single rope so that it stays level. |
| $I$ | Find the place for a tent that is farthest from three paths around it. Mark out the largest round clearing. |
| $O$ | Hang a lantern equally far from three trees: three equal ropes will do. Find the centre of a round meadow from three pegs on its edge. |
| $H$ | The point itself is for the soul, but the feet of the altitudes give the shortest round trip to three paths. |
| $T$ | Tread the shortest paths that connect a tent, a campfire and a spring. |
| Golden angle | Seat guests without knowing how many will come. Lay out a sunflower bed. |

If three tents form an obtuse triangle, the point $O$ is outside and far away. Then the middle of the longest side is a better place for a common campfire: from there the farthest tent is as near as it can be.

### 4.1. The shortest round trip

Three straight paths form an acute triangle. What is the shortest closed walk that visits each of them? It goes through the feet of the altitudes $D$, $E$ and $F$, along the sides of the shaded triangle from [§2.4](#s2-4). Its length is

$$DE + EF + FD = \frac{2S}{R}.$$

In our meadow that is 8.1 metres instead of 18.2 round the edge.

<details markdown="1"><summary>Proof</summary>

This is Fagnano's problem of 1775. Take any point $X$ on the side $BC$ and reflect it, as in a mirror, in $AB$ and in $AC$ to get the points $X_1$ and $X_2$. The round trip $X \to Y \to Z \to X$, with $Y$ on $AB$ and $Z$ on $AC$, is as long as the broken line $X_1YZX_2$, and no shorter than the segment $X_1X_2$.

In the triangle $X_1AX_2$ the sides are $AX_1 = AX_2 = AX$, and the angle between them is $2\angle A$. So $X_1X_2 = 2\,AX\sin A$. The shorter $AX$, the smaller this is, and the shortest segment $AX$ is the altitude to the side $a$; call its length $h_a$. It remains to put in $h_a = \frac{2S}{a}$ and $\sin A = \frac{a}{2R}$:

$$2\,h_a\sin A = 2\cdot\frac{2S}{a}\cdot\frac{a}{2R} = \frac{2S}{R}.$$

Only one point $X$ gives the best trip, the foot of the altitude. The same holds for the other two sides, so the best trip goes through $D$, $E$ and $F$.

</details>

### 4.2. The width of a lake without getting your feet wet

![The midline of a triangle is half as long as the distance across the lake](figures/ropes-lake-width.svg)

$M$ is the middle of the path $CA$, and $N$ the middle of the path $CB$.

Choose a place $C$ on the shore from which you can walk straight both to $A$ and to $B$. Find the middles $M$ and $N$ of these paths. The midline is half as long as the base:

$$AB = 2\,MN.$$

If there is water between $M$ and $N$ as well, take the points a quarter of the way from $C$. Then $AB = 4\,MN$. The long distances $CA$ and $CB$ can be paced out.

### 4.3. The radius of a round lake

![A chord c and its sagitta s at the shore of a round lake](figures/ropes-lake-radius.svg)

A rope of length $c$ is stretched between the pegs $A$ and $B$ at the water's edge, and $s$ is the distance from its middle to the shore.

You cannot wade to the centre of a round lake, but you don't have to. At the shore, stretch a rope of length $c$ between two pegs at the water's edge and measure how far the shore bulges from its middle; call that $s$. Then the radius of the lake is

$$R = \frac{c^2}{8s} + \frac s2.$$

For example, $c = 20$ m and $s = 1$ m give $R = 50.5$ m. Measure $s$ with care: an error of 5 cm moves the answer by about 2.5 m.

<details markdown="1"><summary>Where the formula comes from</summary>

The centre, the middle of the rope and its end are the vertices of a right triangle with legs $R - s$ and $\frac c2$ and hypotenuse $R$:

$$R^2 = (R - s)^2 + \frac{c^2}{4}.$$

Expand the brackets, and $2Rs = s^2 + \frac{c^2}{4}$ remains.

</details>

### 4.4. Guests round the campfire

The guests arrive one by one, nobody knows how many there will be, and you don't want to ask anyone to move. Let each newcomer sit one golden angle on from the previous one. Then the widest gap between neighbours is never more than $\varphi^2 \approx 2.6$ times the narrowest: this is the [three-distance theorem](golden-frogs.en.md#s5).

With a ring of 21 steps it is even simpler: everyone sits 8 marks on from the previous guest. Only the twenty-second guest comes to a mark that is taken, and twenty-one sit perfectly evenly.

If you know the number of guests in advance, you don't need the golden angle: divide the circle evenly. The same goes for the guy ropes of a round tent.

### 4.5. A sunflower bed

![34 plants along a spiral with a ring of 21 marks](figures/ropes-bed.svg)

The numbers are the order of planting, 0 is the peg in the centre. From plant 1 to plant 2 there are 8 marks of the ring.

Lay a ring of 21 steps round a peg. Put each next plant on the ray 8 marks on from the previous one, at the distance $r_k$ from the centre, where $k$ is the number of the plant:

$$r_k = 30\ \text{cm}\cdot\sqrt k.$$

That is 30, 42, 52, 60, 67, 73 cm and so on. The square root gives every plant the same area. 34 plants fill a circle of radius 1.75 m, and the nearest neighbour is nowhere closer than 46 cm. For a big bed, up to a hundred plants, take 34 steps and count 13 at a time.

Flowers are not the only ones to profit. In 2012, researchers from the Massachusetts Institute of Technology and from Aachen worked out a similar spiral layout for the mirrors of a solar power plant: it took up 20% less land than the layout of the working plant PS10.

### 4.6. And pick up a pine cone

Count the spirals on it one way and the other. On a black pine there are nearly always 8 and 13: so it was with 5838 cones out of 6000 collected from one tree. They are the same Fibonacci numbers as on our rope.

## 5. While we are at it: the number π and any angle

### 5.1. The thickness of a tree

A rope wrapped round a circle gives the number $\pi \approx 3.14$ at once: divide its length by the diameter. In a forest the other way round is handier. Wrapping a tree is easy, while a ruler won't go through the trunk. If the rope round the trunk is $L$ long, the diameter $d$ of the trunk is

$$d = \frac L\pi.$$

Foresters have a special tape for this, with its marks already stretched $\pi$ times: you wrap the trunk and read the diameter.

### 5.2. Any angle in equal parts

Lay the rope along the arc, fold it in three and put it back: the angle is divided into three equal parts. In general, compass and straightedge cannot do this. In the same way the rope divides a circle into seven parts, if there are seven guests round the campfire.

And if you do not stretch the rope but simply hang it between two trees, it draws a curve all by itself. Which one, and what bridges have to do with it, is told in the article [“How a chain hangs and what holds a bridge up”](hanging-chain.en.md).

<details markdown="1"><summary>No longer geometry: where the number e hides in a rope</summary>

**A hanging rope.** Hang a rope between two trees. Let $x$ be the horizontal distance from its lowest point, $s$ the length of the rope from the same point, and $y$ the height. A prime means the derivative with respect to $x$: $y'$ is the slope of the rope. What curve does it draw?

**Balance.** The horizontal pull is the same everywhere; call it $F$. The vertical pull carries the weight of the piece $s$, which is $ws$, where $w$ is the weight of one metre of rope. The rope runs along the pull, so

$$y' = \frac{ws}{F} = \frac sa, \qquad a = \frac Fw.$$

The number $a$ says how tight the rope is: that many metres of rope weigh exactly $F$.

**Length.** By Pythagoras' theorem

$$s' = \sqrt{1 + y'^2} = \frac{\sqrt{a^2 + s^2}}{a}.$$

The derivative of $\sqrt{a^2 + s^2}$ with respect to $x$ is $\frac sa$ too, just like $y'$. Let us measure the height so that $y = a$ at the lowest point. Then $y = \sqrt{a^2 + s^2}$ and

$$s' = \frac ya.$$

**Add and subtract** the equations $y' = \frac sa$ and $s' = \frac ya$:

$$(y + s)' = \frac{y + s}{a}, \qquad (y - s)' = -\frac{y - s}{a}.$$

The first quantity grows in proportion to itself, the second one shrinks in the same way, and at the lowest point both are equal to $a$. This is where the number $e \approx 2.718$ comes from:

$$y + s = a\,e^{x/a}, \qquad y - s = a\,e^{-x/a}.$$

Half their sum is the **catenary**:

$$y = a\,\frac{e^{x/a} + e^{-x/a}}{2}.$$

How it differs from a parabola, and what line the cables of bridges follow, is the subject of the article [“How a chain hangs and what holds a bridge up”](hanging-chain.en.md).

![A hanging rope: the length a up to the slope of 45°, the rise h and the length s at the distance a](figures/ropes-catenary.svg)

From the lowest point to the place where the slope is $45^\circ$, the rope is $a$ long. At the distance $a$ from the lowest point, the rise $h$ and the length $s$ are measured.

**How to measure e.** Where the slope is exactly $45^\circ$, $s = a$: so the rope itself shows the length $a$. Go the distance $a$ horizontally from the lowest point and measure the rise $h$ and the length $s$ from the same point. There $y + s = ae$ and $y = a + h$, so

$$e = 1 + \frac{h + s}{a}.$$

At the trees the rope must be steeper than $50^\circ$, or it will not reach that place. An error of $2^\circ$ in the angle gives about 2.8 instead of 2.718.

**A boat at a post.** A rope wound round a post obeys the same kind of equation. On every little bit of turn, friction adds to the pull $T$ a share proportional to the pull itself:

$$T' = \mu T, \qquad T = T_0\,e^{\mu\theta}.$$

Here $\theta$ is the angle of wrap in radians, the prime is the derivative with respect to it, $T_0$ is the pull of your hand, and $\mu$ is the coefficient of friction between the rope and the post. With $\mu = 0.3$ one turn holds 6.6 times as much, and two turns 43 times, so a small boat can be held with one hand. Friction depends a lot on the rope and the post: for a dry hemp rope on wood a handbook gives $\mu \approx 0.5$, while a wet or smooth one slips more easily.

**Careful:** do not wrap the rope round your hand, and keep your fingers away from the post. If the boat jerks, the rope will press them against it.

</details>

## 6. And if you bring a rubber band too

A rope keeps its length, while a rubber band always tries to get shorter. So we construct with the rope, and the band searches by itself. Let it slide over pegs and rings without friction. A real one catches a little: wiggle the ring until it stops creeping to a new place.

### 6.1. Point T: the ring finds it by itself

![One band runs from the ring at the point T round each peg and back](figures/ropes-band-t.svg)

From the ring to each peg the band runs there and back. At the point $T$ its three branches part at angles of $120^\circ$.

The Torricelli point $T$ is the one with the smallest sum of distances to the three vertices.

1. Pass the band through the ring, take it round $A$ and back through the ring. Do the same round $B$ and round $C$, and tie the ends together.
2. Let the ring go. When it is at a point $P$, the length of the band is

$$2\,(PA + PB + PC).$$

The band shortens as long as it can and stops the ring where this sum is smallest, that is, at $T$. [See the point T](https://krm-demo.org/projects/torricelli/demo.html#en-T).

**Check with a rope.** With two ropes of length $AB$, from $A$ and from $B$, find the point $C'$ on the other side from $C$: the triangle $ABC'$ is equilateral. A rope from $C$ to $C'$ passes through $T$, and its length is

$$CC' = TA + TB + TC.$$

In our meadow that is 10.4 metres. And if you stretch one more rope like this from $A$, the two cross at $T$, and no band is needed.

If one of the angles of the triangle is $120^\circ$ or more, the ring moves to its vertex.

And with more than three places, the shortest network of paths has several junctions. Such a network is found by [core-utils](https://github.com/krm-demo/core-utils/blob/main/docs/steiner.md){: .tech}: with its help ten cities are joined by tunnels [through the Earth](torricelli.en.md#s11).

<details markdown="1"><summary>Why exactly 120°</summary>

The band slides freely, so its tension $F$ is the same everywhere, and each double branch pulls the ring with the force $2F$. Three equal forces balance only if their arrows, laid head to tail, close into an equilateral triangle. So the branches are $120^\circ$ apart. How exactly the band stretches does not matter: it is enough that the tension is the same everywhere. Other proofs are in [the article on the Torricelli point](torricelli.en.md).

</details>

### 6.2. Three bands and a knot: the points G and I

Now take three separate equal bands, one from each peg, and tie their other ends in a knot. It seems that the result should be the same, but the knot settles not at $T$ but at $G$. A long band pulls harder than a short one, and the knot $P$ looks for the smallest sum not of the distances but of their squares:

$$PA^2 + PB^2 + PC^2.$$

It is smallest at the centre of mass $G$. This is exact for an ideal band: it pulls with a force proportional to its length, and with no load it shrinks almost to a point. With real ones, take them short and stretch them a lot.

If the stiffnesses of the bands to $A$, $B$ and $C$ are in the ratio $a : b : c$, the knot settles at $I$. The stiffness is easy to make up by putting several equal bands together. In our meadow 3, 2 and 3 bands are enough: the knot misses $I$ by 7 cm.

<details markdown="1"><summary>Why G and why I</summary>

Let the stiffnesses be $k_A$, $k_B$ and $k_C$. The knot $P$ stays in place when the forces add up to zero:

$$k_A\overrightarrow{PA} + k_B\overrightarrow{PB} + k_C\overrightarrow{PC} = 0.$$

So $P$ is the centre of mass of three weights $k_A$, $k_B$ and $k_C$ at the vertices. Equal weights give $G$. With the weights $a$, $b$ and $c$, the centre of mass of the pair $B$, $C$ divides the side $BC$, counting from $B$, in the ratio $c : b$. The bisector of the angle $A$ divides it in the same way, in the ratio of the adjacent sides. So $P$ lies on this bisector, and for the same reason on the other two: it is $I$.

</details>

### 6.3. A golden mark for every occasion

![A mark divides the band in the golden ratio on a line and on circles of different size](figures/ropes-band-marks.svg)

One and the same band: almost loose, stretched, and put on two different circles. The point $E$ is always in its place.

An even band stretches the same way all along, so a mark on it keeps its share. Mark the golden division $E$ on it once, as in [§3.1](#s3-1), and you have a tool:

- stretched from $A$ to $B$, it divides any segment in the golden ratio;
- tied into a ring and put on a round stump, it shows the golden angle, and there is no need to measure the stump.

With marks at equal intervals the band divides any segment, any arc and any circle into equal parts. Seven marks on a ring, and a regular heptagon is ready, though compass and straightedge cannot construct it. On a stump, roll a pencil round the circle under the band so that it stretches evenly.

### 6.4. The shortest round trip by itself

![A band passed through three rings on the sides of a triangle](figures/ropes-band-tour.svg)

The rings slide along the taut sides. Matching arcs mark equal angles.

Stretch a rope along the sides of an acute triangle, put a ring on each side and pass a closed band through the rings. It shortens to the shortest round trip of [§4.1](#s4-1), and the rings settle at the feet of the altitudes $D$, $E$ and $F$ by themselves. At each ring the band leaves the rope at equal angles, like a ray of light from a mirror.

A single ring is even more useful. Stretch a rope along a straight shore, put a ring on it and pass a band through it from the tent to the campfire. The ring shows where to scoop up water so that the way is shortest.

<details markdown="1"><summary>And how does a rubber band hang</summary>

A rope hangs in a catenary, while an ideal rubber band hangs in a parabola. Let $u$ be the mass of the piece of band from the lowest point to the one we look at, $x$ and $y$ its horizontal and vertical distance from the lowest point, $F$ the horizontal pull, and $g$ the acceleration of free fall. An ideal band pulls harder the more it is stretched, that is, the more length there is per unit of mass. Denote the stiffness by the Greek letter $\kappa$ (kappa) and write down the forces, horizontal and vertical:

$$\kappa\,\frac{dx}{du} = F, \qquad \kappa\,\frac{dy}{du} = gu.$$

Hence $x = \frac{Fu}{\kappa}$ and $y = \frac{gu^2}{2\kappa}$, and without $u$

$$y = \frac{\kappa g}{2F^2}\,x^2.$$

A rope is the same at the bottom and at the pegs, while a band is stretched more at the pegs, and each metre of it is lighter there. That is why the curve is different.

</details>

## References

- [Ancient Indian Rope Geometry in the Classroom](https://www.maa.org/book/export/html/672547) — Mathematical Association of America: the rope of 54 units and other constructions of the Śulba-sūtras.
- [Fagnano's Problem](https://www.cut-the-knot.org/triangle/Fagnano.shtml) — Cut the Knot: the shortest triangle inscribed in an acute one.
- H. Vogel. A better way to construct the sunflower head. Mathematical Biosciences, 1979: the spiral of the sunflower.
- [Here comes the sun](https://news.mit.edu/2012/sunflower-concentrated-solar-0111.html) — MIT News, 2012: the mirrors of a power plant along the spiral of a sunflower.
- V. Fierz. [Aberrant phyllotactic patterns in cones of some conifers](https://agro.icm.edu.pl/agro/element/bwmeta1.element.agro-4d7b7f2a-dafe-4381-afd5-b51fc33de3f4/c/4689-11788-1-PB_261_265.pdf). Acta Societatis Botanicorum Poloniae, 2015: counting the spirals of 6000 cones of a black pine.
- [Instruments for Measuring Tree Diameter](https://openoregon.pressbooks.pub/forestmeasurements/chapter/3-3-instruments-for-measuring-tree-diameter/) — Open Oregon: the foresters' tape.
- [Friction Coefficients](https://engineeringtoolbox.com/friction-coefficients-d_778.html) — The Engineering ToolBox: hemp rope on wood.
- [Docking](https://www.oregon.gov/osmb/boater-info/Pages/Docking.aspx) — Oregon State Marine Board: how to look after your hands at a dock.
