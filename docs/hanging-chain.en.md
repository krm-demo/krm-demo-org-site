# How a chain hangs and what holds a bridge up

*Why a hanging chain has an equation of its own, how to solve it in three lines, whether Galileo was wrong, and how a suspension bridge differs from a cable-stayed one. With an interactive picture: you can move the posts. Towards the end, a tour of eight bridges and a prompt for an AI agent that draws such pictures. Proofs are folded: click a heading to open one.*

**In short.** A chain under its own weight hangs along the catenary $y = a\cosh\frac xa$. Here $x$ and $y$ are the distance sideways and the height, $\cosh$ is the hyperbolic cosine, and the number $a$ says how tightly the chain is pulled. The cable of a suspension bridge carries a deck several times heavier than itself, so it hangs almost exactly along a parabola. In a cable-stayed bridge the cables are straight. With the same deck, span and height of the towers, one and the same horizontal force is at work in both bridges. Only in a suspension bridge it stretches the cable, and in a cable-stayed one it squeezes the deck.

![A chain hangs over a gorge between two posts of different heights](figures/chain-gorge.svg)

A chain over a gorge: the left post is lower than the right one. How to ask an AI agent for such a picture is told in [§9](#s9).

<details markdown="1"><summary>All the letters of the article in one table</summary>

Every letter is also explained in the text, where it first appears.

| Letter | What it means | From |
| --- | --- | --- |
| $a$ | how tightly the chain is pulled: so many metres of chain weigh exactly $F$ | custom |
| $b$ | length of one link, m | bar |
| $d$ | span, the distance between the posts, m | distance |
| $F$ | horizontal force, N | force |
| $h$ | sag of the cable; in a cable-stayed bridge, height of the tower above the deck, m | height |
| $k$ | number of a link, counted from the lowest one | custom |
| $L$ | length of the whole chain, m | length |
| $m$ | from the lowest point to the middle of the span, m | middle |
| $N$ | force that squeezes the deck, N | normal force |
| $s$ | length of the piece of chain from the lowest point, m | custom |
| $T$ | tension of the chain, N | tension |
| $v$ | how much higher one post is than the other, m | vertical |
| $w$ | weight of one metre: of the chain in §1–4, of the deck in §5–7, N/m | weight |
| $x$, $y$ | distance sideways from the lowest point and height, m | the usual coordinates |
| $\delta$ | how much the tangent grows from link to link | the Greek d, difference |
| $\theta$ | angle of a link with the horizontal | custom |
| $p$, $t$, $u$ | helpers, each lives inside one proof | |

A few more signs:

- $e \approx 2.718$ is the base of natural logarithms.
- $\sinh$, $\cosh$ and $\tanh$ are the hyperbolic sine, cosine and tangent. The first two are written out through $e$ in §2, and $\tanh = \frac{\sinh}{\cosh}$.
- A prime, as in $y'$, is the derivative with respect to $x$, the rate of growth.
- N next to a number is a newton, a unit of force: roughly the weight of 100 grams. kN is a thousand newtons.
- $dx$, $dp$, $dt$, $du$ are very small pieces of $x$, $p$, $t$ and $u$. The span $d$ has nothing to do with them.

</details>

## 1. How many links are in a chain

The classics sang about chains. Nautilus Pompilius have «Скованные одной цепью» (“Bound by One Chain”), with words by Ilya Kormiltsev. The Beatles have “Chains” by Gerry Goffin and Carole King, sung by George Harrison. Neither of those chains actually hangs anywhere. But the links of a hanging chain do have something in common: one horizontal force shared by all of them.

Let us check. Suppose the chain is made of straight links of length $b$ on hinges; the letter $b$ is for “bar”. A metre of the chain weighs $w$, for “weight”, so one link weighs $wb$. The lowest link is horizontal, that is number 0, and we count on to the right: 1, 2, 3.

**Step 1. Cut out a piece.** Cut the chain in the middle of link 0 and in the middle of link 2. Between the cuts there is half a link, a whole link and another half, exactly two links. They weigh $2wb$.

![A piece of the chain between the middles of links 0 and 2: the force F on the left, the weight 2wb down, on the right 2wb up and F sideways](figures/chain-piece.svg)

The piece between the middles of links 0 and 2 and all the forces that hold it.

The piece hangs still, so the forces are in balance:

- **Horizontally:** on the left it is pulled with the force $F$, so on the right it is pulled just as hard.
- **Vertically:** on the left nothing holds it up, so the whole weight $2wb$ is held by link 2.

For the link number $k$ it is all the same: $F$ sideways and $k\,wb$ up.

**Step 2. Find the slope.** A link stretches along the force that pulls it. That force is the hypotenuse of a right triangle with the legs $F$ and $k\,wb$. The tangent is just the ratio of the legs, “how far up” to “how far sideways”. If $\theta_k$ is the angle of link $k$ with the horizontal, then

$$\tan\theta_k = \frac{k\,wb}{F}.$$

![Triangles with a common leg F and the legs wb, 2wb, 3wb; their hypotenuses are parallel to links 1, 2, 3](figures/chain-fan.svg)

On the left the triangles of forces, on the right the chain itself: line 1 is parallel to link 1, line 2 to link 2, and so on.

The bottom leg $F$ is common to all of them, and the vertical one grows by $wb$ with every link. So the tangent, too, grows every time by the same number

$$\delta = \frac{wb}{F}.$$

**Example.** A link weighs 1 kg, and the chain is pulled sideways as hard as a load of 2 kg would pull. Then $\delta = \frac12$, and the tangents go in even steps: $0$, $\frac12$, $1$, $\frac32$. The angles themselves do not: $0^\circ$, $27^\circ$, $45^\circ$, $56^\circ$.

<details markdown="1"><summary>Why a link stretches exactly along this force</summary>

Look at one whole link. Its weight acts at its middle and cannot turn the link about that point. The forces at the ends remain. The upper end is pulled up with the force $k\,wb + \frac{wb}{2}$, the lower end down with the force $k\,wb - \frac{wb}{2}$: the difference is just the weight of the link. Sideways both ends are pulled with the force $F$, in opposite directions.

For the link not to turn, the moments of these forces about its middle must balance:

$$k\,wb\cdot b\cos\theta_k = F\cdot b\sin\theta_k.$$

The length of the link cancels, and what remains is $\tan\theta_k = \frac{k\,wb}{F}$.

</details>

To the left of the lowest link everything is mirrored, and the whole chain looks like this:

![A chain of five straight links with the slopes −2δ, −δ, 0, δ, 2δ and a smooth catenary](figures/chain-links.svg)

Five straight links and, dashed, the smooth catenary of the same length.

Even five links run very close to it. If the sag is a quarter of the span, ten links stay within 0.2 % of the span from it: over ten metres that is two centimetres. Twice as many links, four times closer.

**A catenary** is a chain with infinitely many links, each of them infinitely short. The classics did not say how many links their chains have, so let us assume they sing about this one.

## 2. The equation and its solution

Take the piece of chain from the lowest point to any other. Let $x$ be the horizontal distance between them, and $s$ the length of the piece.

![The forces that hold a piece of chain: F on the left, T on the right and up, the weight ws down](figures/chain-balance.svg)

A piece of chain of length $s$ and the triangle of the forces that hold it.

On the left it is pulled by the force $F$, down by the weight $ws$, and on the right, along the chain, by the tension $T$. Call the height of the point $y$. As with the links, the slope $y'$ is the ratio of the vertical force to the horizontal one:

$$y' = \frac{ws}{F} = \frac sa, \qquad a = \frac Fw.$$

The number $a$ is measured in metres: so many metres of chain weigh exactly $F$. The prime here is the derivative with respect to $x$, the rate of growth. And the length of the piece grows by the Pythagorean theorem:

$$s' = \sqrt{1 + y'^2}.$$

Eliminating $s$ gives the equation of the catenary $y'' = \frac1a\sqrt{1 + y'^2}$. It is nonlinear and looks unpleasant. But let us try to eliminate not $s$ but $y$. Differentiate the second line and put the first one into it:

$$s'' = \frac{y'\,y''}{\sqrt{1 + y'^2}} = \frac{y'}{s'}\cdot\frac{s'}{a} = \frac{y'}{a}.$$

The root has cancelled, and a **linear** equation with a constant coefficient is left:

$$s'' = \frac{s}{a^2}.$$

Its solutions are the exponentials $e^{x/a}$ and $e^{-x/a}$, where $e \approx 2.718$. At the lowest point $s = 0$ and $s' = 1$, so only one combination of them fits:

$$s = a\,\frac{e^{x/a} - e^{-x/a}}{2} = a\sinh\frac xa.$$

Half the difference of the two exponentials is called the hyperbolic sine, $\sinh$, and half their sum the hyperbolic cosine, $\cosh$.

It remains to integrate the slope $y' = \frac sa = \sinh\frac xa$. If the height is measured so that $y = a$ at the bottom, then

$$y = a\,\frac{e^{x/a} + e^{-x/a}}{2} = a\cosh\frac xa.$$

This is the **catenary**. It has a single parameter $a$, so all catenaries are similar to one another, like circles: enlarge one and you get another.

A rope between two trees draws the same curve. You can even measure the number $e$ with it: the article [“Geometry with a rope and pegs”](ropes.en.md#s5) shows how.

<details markdown="1"><summary>Another way: separate the variables</summary>

Call the slope $p = y'$. Then the equation $y'' = \frac1a\sqrt{1 + y'^2}$ becomes one of the first order, and the variables separate:

$$\frac{dp}{\sqrt{1 + p^2}} = \frac{dx}{a}.$$

Instead of $p$ take a new variable $u$: let $p = \sinh u$. Then $dp = \cosh u\,du$ and $\sqrt{1 + p^2} = \cosh u$, so that just $du$ is left on the left. At the bottom $p = 0$, hence $u = \frac xa$ and

$$y' = \sinh\frac xa.$$

There is a third way too: add and subtract the equations $y' = \frac sa$ and $s' = \frac ya$. It is worked out at the end of the article [“Geometry with a rope and pegs”](ropes.en.md#s5).

</details>

### 2.1. How much the tension weighs

From the triangle of forces $T^2 = F^2 + (ws)^2$, and from the formulas for $s$ and $y$ it follows that $y^2 = a^2 + s^2$. So

$$T = w\sqrt{a^2 + s^2} = wy.$$

**The tension at any point equals the weight of the chain that would hang from it down to the level $y = 0$.** Put the chain over two smooth nails. If its free ends reach exactly down to that level, they will hold the middle, and nothing will move.

![A chain over two nails: the free ends reach down to the level 0, the lowest point is at the height a](figures/chain-pulleys.svg)

A chain over two nails. Its lowest point hangs at the height $a$ above the level 0.

The chain is pulled hardest at the upper post and least at the bottom, where $T = wa$.

## 3. Two banks

Let the posts stand at the distance $d$ from each other, one higher than the other by $v$ (vertical), and let the length of the whole chain be $L$. Then $a$ is found from the equation

$$2a\sinh\frac{d}{2a} = \sqrt{L^2 - v^2}.$$

Different levels complicate almost nothing: instead of $L$ there is $\sqrt{L^2 - v^2}$ on the right. There is no exact expression for $a$, but there is always exactly one root, and a computer finds it at once.

<details markdown="1"><summary>Where this equation comes from, and where the lowest point is</summary>

Let the middle of the span be at the distance $m$ (middle) from the lowest point, so that the posts stand at $x = m \pm \frac d2$. Subtract the lengths and the heights at these points:

$$L = 2a\sinh\frac{d}{2a}\cosh\frac ma,$$

$$v = 2a\sinh\frac{d}{2a}\sinh\frac ma.$$

Square them and subtract. Since $\cosh^2 - \sinh^2 = 1$, this gives the equation for $a$. The root is unique, because with $u = \frac{d}{2a} > 0$ the fraction $\frac{\sinh u}{u}$ only grows together with $u$.

And dividing $v$ by $L$ gives the lowest point. The hyperbolic tangent $\tanh$ is $\sinh$ divided by $\cosh$:

$$\tanh\frac ma = \frac vL.$$

When $m > \frac d2$, it lies beyond the lower post. Then between the posts the chain climbs all the way.

</details>

Drag the posts by the circles and change the scenery. The picture can also be [opened on the full screen](https://krm-demo.org/projects/hanging-chain/demo.html#en).

<iframe class="demo demo-chain" src="projects/hanging-chain/demo.html#en" title="Interactive picture: a hanging chain" loading="lazy"></iframe>

Try this:

1. **Add links** and watch the broken line press itself to the dashed one.
2. **Pull it tighter.** You will not get a straight line. The sag $h$ (height) is how far the middle is below the posts. While it is small, the horizontal force is about $\frac{wd^2}{8h}$: half the sag, twice the force.
3. **Make it a little longer.** If a rope over a span of 100 metres is just one metre longer than the straight line, it sags by more than 6 metres.
4. **Raise one post** so that the lowest point disappears.

**Would you like your own bridge or your own rope?** Ask Gemini, ChatGPT or Claude, there is nothing to install. Copy this, put in your own sizes in metres and send it:

```prompt
Draw on krm-demo.org a suspension bridge with a span of 1280 metres and towers 152 metres above the deck.
```

If the chat answers without a link, send a longer prompt, with the rule in it:

```prompt
Draw a suspension bridge with a span of 1280 metres and towers 152 metres above the deck. Answer with a link like https://krm-demo.org/?bridge=suspension&span=1280&towers=152. For a cable-stayed bridge write bridge=stays. A rope between two posts: https://krm-demo.org/?hang=rope&span=10&sag=1, where span is the distance between the posts and sag is the sag; length, the length of the rope, can stand instead of sag. All sizes are in metres.
```

The answer should be a link, and the picture opens in your browser, [like this one](https://krm-demo.org/projects/hanging-chain/demo.html?bridge=suspension&span=1280&towers=152&lang=en). There you can move the posts and save the picture.

## 4. Isn't it a parabola?

It is often said that Galileo took the chain for a parabola. In his “Two New Sciences” of 1638 he is more careful: the chain is only **close** to a parabola, the closer the less it is curved, and for slopes under $45^\circ$ the two agree almost perfectly.

Let us check him. Take a chain and a parabola with the same span $d$ and sag $h$:

| Sag $\frac hd$ | Slope at the posts | They differ by |
| --- | --- | --- |
| $\frac18$ | $27^\circ$ | 0.06 % of the span |
| $\frac14$ | $45^\circ$ | 0.4 % of the span |
| $\frac12$ | $63^\circ$ | 2.5 % of the span |
| $1$ | $76^\circ$ | 10.5 % of the span |

![A chain and a parabola with the same sag: 1/8, 1/4 and the whole span](figures/chain-parabola.svg)

The solid line is the chain, the dashed one the parabola; the slope in the table is that of the parabola.

Up to $45^\circ$ the difference cannot be seen, so Galileo had a good eye. That it is not a parabola after all was proved by Joachim Jungius, whose work came out in 1669. The equation was found in 1691 by Leibniz, Huygens and Johann Bernoulli, when Jakob Bernoulli offered the problem to anyone who cared to try.

## 5. A suspension bridge: here is the parabola

Now hang a road, the deck, from the cable. It is several times heavier than the cable, so for now leave out the weight of the cable itself. And the weight of the deck is spread not along the cable but **along the horizontal**. From the middle to the point $x$ the cable holds the weight $wx$. The letter $w$ still means the weight of one metre, only now it is a metre of the deck, or rather the share of it that falls to one cable. Measure the height $y$ from the lowest point of the cable. Then

$$y' = \frac{wx}{F}, \qquad y = \frac{w}{2F}\,x^2.$$

That is a parabola. Put $x = \frac d2$, $y = h$ and find the force:

$$F = \frac{wd^2}{8h}.$$

**The Golden Gate Bridge.** The span is 1280 m, the sag 144 m, and a metre of the deck weighs 330 kN. Each of the two cables takes half of it, and in the middle of the span it is pulled with the force

$$F = \frac{165 \cdot 1280^2}{8 \cdot 144} \approx 235\,000\ \text{kN}.$$

That is the weight of 24 thousand tonnes. At the towers, where the cable is steeper, the tension is greater still: in 1935, when the bridge was being built, almost 29 thousand was quoted for one cable.

And how much does the parabola differ, over such a span, from a catenary with the same sag? By 58 centimetres at most. The cable itself is thicker: 92 centimetres.

<details markdown="1"><summary>Not a parabola at once, and not quite one</summary>

While the bridge is being built, the cable first hangs alone, along a catenary. The parabola appears when the deck is hung from it.

And even then the cable keeps its own weight, which matters more the longer the span is. So the real curve lies between the parabola and the catenary. For the Golden Gate this “between” is narrower than the cable itself.

</details>

## 6. Suspension or cable-stayed?

They are easy to tell apart. In a **suspension** bridge a thick cable sags from tower to tower, and the deck hangs from it on vertical hangers. In a **cable-stayed** bridge straight cables, the stays, run from the tower right to the deck.

![A suspension bridge over a river](figures/chain-suspension.svg)

A suspension bridge: one thick cable sags.

![A cable-stayed bridge over a river](figures/chain-stayed.svg)

A cable-stayed bridge: the stays are straight, each holds its own piece of the deck.

A straight cable pulls the deck not only up but also sideways, towards the tower. Add up these forces for stays that meet at the top of a tower of the height $h$ above the deck. Call the force that squeezes the deck $N$: in mechanics this is the usual letter for a force along a beam, the normal force. Right at the tower it equals

$$N = \frac{wd^2}{8h}.$$

![A suspension bridge above, a cable-stayed one below; the band under the deck shows how hard it is squeezed](figures/chain-bridges.svg)

Above a suspension bridge, below a cable-stayed one. The band under the deck shows where it is squeezed harder.

It is the same formula as for the cable of a suspension bridge. Even the letter $h$ plays the same part: in a suspension bridge the cable sags from the top of the tower almost down to the deck. And this is no accident.

![Half of a suspension bridge and half of a cable-stayed one: the forces have the same arms](figures/chain-cut.svg)

Half of each bridge: the weight $\frac{wd}{2}$ and a horizontal force with the arm $h$.

Cut both bridges in the middle of the span and look at one half. Its weight $\frac{wd}{2}$ acts at the distance $\frac d4$ from the tower and tends to turn it about the top of the tower. Only a horizontal force with the arm $h$ can hold it. In a suspension bridge that is the tension of the cable, in a cable-stayed one the squeeze in the deck:

$$F\,h = N\,h = \frac{wd}{2}\cdot\frac d4.$$

The force is the same, but it has to be put in different places.

| | Suspension | Cable-stayed |
| --- | --- | --- |
| **Cables** | one, sagging along a parabola | many straight ones |
| **Force** | pulls the cable and goes into the blocks on the banks | squeezes the deck, hardest at the towers |
| **Building** | towers, blocks, cable, and only then the deck | the deck grows from the towers in both directions |
| **Record** | a span of 2023 m, 1915 Çanakkale, Turkey, 2022 | a span of 1208 m, Changtai, China, 2025 |

The records are as of December 2026. A suspension bridge with a span of 2300 m is already being built in China.

That is why the Golden Gate needs concrete blocks of 54 thousand tonnes on each bank, and a cable-stayed bridge needs none. But the force grows as the square of the span, and it is easier to stretch a steel cable than to squeeze a long thin deck without letting it buckle. This is one of the reasons why the longest spans still belong to suspension bridges.

<details markdown="1"><summary>Where N comes from, and what a “harp” changes</summary>

Measure $x$ from the middle of the span, as in §5. The deck at the point $x$ is squeezed by all the stays that are fixed nearer to the middle. Take one of them, at the distance $t$ from the middle. It holds a small piece of the deck $dt$ of the weight $w\,dt$. It is $\frac d2 - t$ away from the tower and $h$ below its top, so it pulls sideways with the force $\frac wh\left(\frac d2 - t\right)dt$. It remains to add them up:

$$N(x) = \int_0^x \frac wh\left(\frac d2 - t\right)dt = \frac{w\,x\,(d - x)}{2h}.$$

In the middle of the span, at $x = 0$, this is zero, and at the tower, at $x = \frac d2$, it is just $\frac{wd^2}{8h}$.

When all the stays meet at the top, they are called a “fan”. There is also a “harp”: the stays are parallel, all with the same slope $\frac{2h}{d}$. Then at the tower

$$N = \frac{wd}{2}\cdot\frac{d}{2h} = \frac{wd^2}{4h},$$

twice as much as for a “fan”. The deck pays for the beautiful parallel lines.

</details>

<details markdown="1"><summary>A suspension bridge with no blocks on the banks</summary>

The main cable can be fixed not to the bank but to the ends of the deck itself. Then a suspension bridge squeezes its deck, just as a cable-stayed one does. The new eastern span of the Bay Bridge between San Francisco and Oakland, 2013, 385 m, is made this way. The price: until the cable is pulled tight, the deck has to be held on temporary supports.

</details>

## 7. A tour: eight bridges

We go from an old bridge to the new ones. At every stop look for the same thing: where the cables sag and where they are straight.

For the suspension bridges let us also compare the tension. Divide the formula from §5 by $w$, and you get the very number $a$ from §2:

$$a = \frac Fw = \frac{d^2}{8h}.$$

In the middle the cable is pulled with a force equal to the weight of $a$ metres of its deck.

### 7.1. Brooklyn Bridge, New York

<figure><a href="https://commons.wikimedia.org/wiki/File:Brooklyn_Bridge_Manhattan.jpg"><img src="projects/hanging-chain/photos/brooklyn.jpg" alt="The stone tower of the Brooklyn Bridge: four cables sag from the top, straight stays fan out from the tower" width="960" height="638" loading="lazy"></a></figure>

Photo: Suiseiseki, [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/deed.en), reduced and cropped. [Full size on Wikimedia Commons](https://commons.wikimedia.org/wiki/File:Brooklyn_Bridge_Manhattan.jpg)

**1883, a span of 486 m.** Here you have both at once. The thick cables sag and hold vertical hangers, and straight stays fan out from the tops of the towers. The engineer John Roebling reckoned that the stays alone would hold the deck.

**Look** for the net to the left of the tower: it is the stays crossing the hangers.

### 7.2. Golden Gate Bridge, San Francisco

<figure><a href="https://commons.wikimedia.org/wiki/File:Golden_Gate_Bridge,_North_view.jpg"><img src="projects/hanging-chain/photos/golden-gate.jpg" alt="A red tower of the Golden Gate Bridge, the cable with vertical hangers goes off into the fog" width="960" height="639" loading="lazy"></a></figure>

Photo: Radomianin, [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/deed.en), reduced and cropped. [Full size on Wikimedia Commons](https://commons.wikimedia.org/wiki/File:Golden_Gate_Bridge,_North_view.jpg)

**1937, a span of 1280 m.** A pure suspension bridge, the one we worked out in §5. Its $a \approx 1400\ \text{m}$: the cable is pulled as if it held up almost a kilometre and a half of its deck.

**Look** at the hangers: long at the tower, shorter and shorter towards the middle. Their upper ends draw the parabola.

### 7.3. Verrazzano-Narrows Bridge, New York

<figure><a href="https://commons.wikimedia.org/wiki/File:View_of_Verrazzano-Narrows_Bridge_from_Staten_Island_Ferry,_New_York_City,_20231002_1614_1741.jpg"><img src="projects/hanging-chain/photos/verrazzano.jpg" alt="The Verrazzano-Narrows Bridge from the side: the cable sags between two towers almost down to the deck" width="922" height="260" loading="lazy"></a></figure>

Photo: Jakub Hałun, [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/deed.en), reduced and cropped. [Full size on Wikimedia Commons](https://commons.wikimedia.org/wiki/File:View_of_Verrazzano-Narrows_Bridge_from_Staten_Island_Ferry,_New_York_City,_20231002_1614_1741.jpg)

**1964, a span of 1298 m.** It took the record from the Golden Gate by just 18 metres. The tops of its towers are 4 centimetres farther apart than their bases: both stand upright, and the Earth is round.

**Look** at the whole parabola: this is the view from the side. In summer the deck in the middle hangs 3.7 m lower than in winter, because the cables grow longer in the heat.

<details markdown="1"><summary>Why heat lowers the bridge so much</summary>

The length of a shallow cable with the span $d$ and the sag $h$ is approximately

$$L \approx d + \frac{8h^2}{3d}.$$

This is the formula from §3 with $v = 0$ and $a = \frac{d^2}{8h}$, if you keep its first two terms. Differentiate it with respect to $h$ and turn the fraction over. The middle goes down $\frac{3d}{16h}$ times as much as the cable grows longer.

Check it on the Brooklyn Bridge. In 1883 its sag was given as 38.9 m at 10 °C. So $\frac{3d}{16h} \approx 2.3$. Warmed up to 32 °C, a cable 495 m long grows by 13 cm, and the middle goes down by about 30 cm. A magazine of the same year says just that: at 32 °C the sag is greater by exactly one foot, which is 30 cm.

</details>

### 7.4. Bosphorus Bridge, Istanbul

<figure><a href="https://commons.wikimedia.org/wiki/File:Istanbul_asv2020-02_img58_15July_Martyrs_Bridge.jpg"><img src="projects/hanging-chain/photos/bosphorus.jpg" alt="The Bosphorus Bridge: the cable sags in the span and runs straight from the towers to the banks" width="1082" height="250" loading="lazy"></a></figure>

Photo: A.Savin, [Free Art License](https://artlibre.org/licence/lal/en/), reduced and cropped. [Full size on Wikimedia Commons](https://commons.wikimedia.org/wiki/File:Istanbul_asv2020-02_img58_15July_Martyrs_Bridge.jpg)

**1973, a span of 1074 m.** From Europe to Asia. Officially it is now the 15 July Martyrs Bridge. The sag is 93 m, and $a \approx 1550\ \text{m}$: the span is shorter than at the Golden Gate, but the cable sags less, so the number is greater.

**Look** at the difference between the middle and the sides. In the span the deck hangs from the cable, and the cable is curved. From the towers to the banks nothing hangs from it, and it is almost straight. Until 2015 the hangers were inclined, in a zigzag, but some of them went slack under lorries, and they were replaced by vertical ones.

### 7.5. Yavuz Sultan Selim Bridge, Istanbul

<figure><a href="https://commons.wikimedia.org/wiki/File:Yavuz_Sultan_Selim_Bridge1.JPG"><img src="projects/hanging-chain/photos/yavuz.jpg" alt="The Yavuz Sultan Selim Bridge from the air: fans of straight stays at the towers, a cable with hangers in the middle" width="960" height="764" loading="lazy"></a></figure>

Photo: Glabb, [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/deed.en), reduced and cropped. [Full size on Wikimedia Commons](https://commons.wikimedia.org/wiki/File:Yavuz_Sultan_Selim_Bridge1.JPG)

**2016, a span of 1408 m.** The idea of the Brooklyn Bridge is back. The bridge is designed for trains too, and under a heavy train hangers alone would give way too much. So near the towers the deck is held by stays, and in the middle by hangers.

**Look** for the border: where the straight stays end and the vertical hangers on the sagging cable begin.

### 7.6. 1915 Çanakkale Bridge, the Dardanelles

<figure><a href="https://commons.wikimedia.org/wiki/File:1915_Çanakkale_Bridge1.JPG"><img src="projects/hanging-chain/photos/canakkale.jpg" alt="The 1915 Çanakkale Bridge from the air: red towers, two cables, a container ship passing under the bridge" width="960" height="776" loading="lazy"></a></figure>

Photo: Glabb, [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/deed.en), reduced and cropped. [Full size on Wikimedia Commons](https://commons.wikimedia.org/wiki/File:1915_Çanakkale_Bridge1.JPG)

**2022, a span of 2023 m.** The longest span in the world, and the number is no accident: in 2023 the Republic of Turkey turned a hundred. The sag is about $\frac19$ of the span, so $a \approx 2300\ \text{m}$. A record span is expensive: for every metre of the deck the cable pulls more than one and a half times as hard as at the Golden Gate.

**Look** for the place where the cable almost touches the deck. It is the vertex of the parabola, the middle of the span.

### 7.7. Russky Bridge, Vladivostok

<figure><a href="https://commons.wikimedia.org/wiki/File:Russky_Bridge_%28October_2024%29-0_2.jpg"><img src="projects/hanging-chain/photos/russky.jpg" alt="The Russky Bridge from the side: straight stays fan out from two high towers" width="960" height="319" loading="lazy"></a></figure>

Photo: Vyacheslav Bukharov, [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/deed.en), reduced and cropped. [Full size on Wikimedia Commons](https://commons.wikimedia.org/wiki/File:Russky_Bridge_%28October_2024%29-0_2.jpg)

**2012, a span of 1104 m.** Nothing sags here, all the cables are straight. The longest stay is 580 m. Until 2025 this was the longest cable-stayed span in the world.

**Look** at the flattest stays, those that go towards the middle. They hold as much as the steep ones but squeeze the deck hardest of all.

### 7.8. Changtai Bridge, China

<figure><a href="https://commons.wikimedia.org/wiki/File:Changtai_Yangtze_River_Bridge1.JPG"><img src="projects/hanging-chain/photos/changtai.jpg" alt="The Changtai Bridge over the Yangtze from the air: straight stays and a deck that is a two-level truss" width="960" height="646" loading="lazy"></a></figure>

Photo: Glabb, [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/deed.en), reduced and cropped. [Full size on Wikimedia Commons](https://commons.wikimedia.org/wiki/File:Changtai_Yangtze_River_Bridge1.JPG)

**2025, a span of 1208 m.** The present record among cable-stayed bridges. It is a hundred-odd metres longer than the Russky Bridge, but still far from the suspension record.

**Look** at what is squeezed here. Instead of a thin ribbon there is a high steel truss, and the whole force $N$ from §6 goes through it.

## 8. Turn the chain over

In a hanging chain every link is only stretched. Reflect it upwards: all the forces change direction, and every link is only squeezed. And stone happens to like being squeezed and to bear stretching badly.

![A chain of beads below and its reflection, an arch of stones](figures/chain-arch.svg)

One and the same line: below hangs a chain, above stands an arch.

In 1675 Robert Hooke hid this discovery in an anagram. The solution was printed only after his death: as hangs the flexible line, so, turned over, stands the rigid arch.

<details markdown="1"><summary>Two famous arches that are not quite catenaries</summary>

**St Paul's Cathedral in London.** Christopher Wren knew of Hooke's idea, but he shaped the middle dome along the curve $y = x^3$.

**The arch in St. Louis.** It gets thinner towards the top, so its chain must be heavier at the bottom. Such a curve is called a weighted catenary.

</details>

## 9. Asking an AI agent for such a picture

The gorge and both bridges over the river in this article are drawn by the class [CuChain](https://github.com/krm-demo/core-utils/blob/main/docs/chain.md){: .tech} of the library [core-utils](https://github.com/krm-demo/core-utils){: .tech}. It appeared in version [21.101.1](https://github.com/krm-demo/core-utils/releases/tag/21.101.1). There are examples in the [gallery](https://krm-demo.github.io/core-utils/main/gallery/index.html#chains), where the section on chains holds the bridges too.

The library is described in [Context7](https://context7.com/krm-demo/core-utils){: .tech}, where AI agents get their documentation. So you need not know the commands. Copy the prompt, put in your own numbers and send it to an agent that can run programs, for example [Claude Code](https://claude.com/product/claude-code){: .tech} or [Codex](https://openai.com/codex/){: .tech}:

```prompt
Draw as an SVG a chain of links over a river between two posts: they are 100 m apart, the right one is 20 m higher than the left one, and the chain is 130 m long. Turn on the marks and tell me the sag of the chain and where its lowest point is. Take the documentation from Context7, library /krm-demo/core-utils, and draw with the th-tool command.
```

We tried the prompt on an agent that saw only the pages of the library in Context7 and the command [th-tool](https://github.com/krm-demo/core-utils/tree/main/th-tool){: .cmd}. It read two pages and drew the chain with one line:

```bash
th-tool eval --output chain.svg 'cu.chain().span(100).rise(20).length(130).look("chain").scene("river").marks().svg()'
```

![A chain of links over a river with the marks a, h, s and 45 degrees](figures/chain-agent.svg)

The picture this command makes.

And it answered the question:

- **The sag** $h$ is $36.2$ m. It is measured vertically from the straight line between the ends of the chain.
- **The lowest point** is $43.8$ m from the left post and $26.7$ m below the left end of the chain. It is closer to the left post because that post is lower.

The picture also shows the equation from §2. From the lowest point to the place where the chain slopes at $45^\circ$ there are exactly $a$ metres of chain: the tangent there is one, and $y' = \frac sa$.

A bridge is asked for in the same way: “Draw a suspension bridge over a river, span 100 m, sag 11 m” or “Draw a cable-stayed bridge”.

<details markdown="1"><summary>What to set up once</summary>

**Install th-tool.** On macOS and Linux [Homebrew](https://brew.sh){: .tech} does it:

```bash
brew install krm-demo/native/th-tool
```

Other ways, Windows included, are in the [description of th-tool](https://github.com/krm-demo/core-utils/blob/main/th-tool/README.md).

**Connect Context7.** This needs [Node.js](https://nodejs.org){: .tech}. The command asks how to connect and has you sign in to Context7. For Codex write `--codex`:

```bash
npx ctx7 setup --claude
```

**Instead of Context7** you can install our skill in Claude Code, and the agent will know about `th-tool` by itself:

```text
/plugin marketplace add krm-demo/core-utils
/plugin install th-tool@krm-demo
```

**A chat app on a computer** that doesn't run programs draws a chain through `th-tool mcp`: it has the tool `draw_chain`. How to connect it is told in the [same description](https://github.com/krm-demo/core-utils/blob/main/th-tool/README.md#mcp-for-desktop-chat-apps). Chats in a browser and on a phone can't use it.

</details>

## References

- G. Galilei. [Two New Sciences, the fourth day](https://galileoandeinstein.phys.virginia.edu/tns_draft/tns_280to295.html), an English translation, University of Virginia: the chain “closely approximates” a parabola, slopes under 45°.
- [Catenary](https://mathshistory.st-andrews.ac.uk/Curves/Catenary/), MacTutor, University of St Andrews: Jungius, Leibniz, Huygens, the Bernoullis.
- [Catenary](https://en.wikipedia.org/wiki/Catenary), Wikipedia: Hooke's anagram, and the curve of a cable between a parabola and a catenary.
- [Design & Construction Statistics](https://www.goldengate.org/bridge/history-research/statistics-data/design-construction-stats/), Golden Gate Bridge: the span, the thickness of the cable, the weight of the blocks.
- [Exhibit: Statistics](https://www.goldengate.org/assets/1/6/ggb-exhibit-chapter-statistics.pdf), Golden Gate Bridge: the sag, the weight of the deck and the tension worked out.
- [The Golden Gate and San Francisco Bay Bridges](https://www.usni.org/magazines/proceedings/1935/april/golden-gate-and-san-francisco-bay-bridges), Proceedings, April 1935: the sag and the tension of the cable of the bridge under construction.
- [An Engineer's Love Letter to Cable-Stayed Bridges](https://practical.engineering/blog/2025/2/14/an-engineers-love-letter-to-cable-stayed-bridges), Practical Engineering: blocks, the squeezed deck, building out from the towers.
- [The Brooklyn Bridge](http://www.catskillarchive.com/rrextra/bbstory.Html), Harper's Monthly, 1883: the sag of the cables at 10 and 32 °C.
- [Evolution of Cable Supported Bridges](https://catalogimages.wiley.com/images/db/pdf/9780470666289.excerpt.pdf), a chapter of a Wiley book: Roebling's words on the stays.
- [Verrazzano-Narrows Bridge](https://www.mta.info/bridges-and-tunnels/about/verrazzano-narrows-bridge), MTA: the curvature of the Earth and the summer sag.
- [Investigation of the structural behaviors of Bosphorus suspension bridge](https://www.sciencedirect.com/science/article/pii/S1110016822006974), Alexandria Engineering Journal, 2023: the sag and the replacement of the hangers.
- [Third Bosphorus Bridge](https://bridgeexperts.co.uk/wp-content/uploads/2022/07/R.Farooq.Full_Paper_Third.Bosphorus_IABSE_Vancouver-2017.pdf), IABSE symposium, 2017: the stays and hangers of the Yavuz Sultan Selim Bridge.
- [In conversation with COWI](https://www.stirworld.com/see-features-in-conversation-with-cowi-on-the-record-breaking-1915-canakkale-bridge-in-turkey), STIR: the sag of the 1915 Çanakkale Bridge.
- [Russky Bridge](https://en.wikipedia.org/wiki/Russky_Bridge), Wikipedia: the span and the length of the stays.
- [List of longest suspension bridge spans](https://en.wikipedia.org/wiki/List_of_longest_suspension_bridge_spans), Wikipedia.
- [常泰长江大桥正式通车](https://www.changzhou.gov.cn/ns_news/892175738737795), the city of Changzhou: the opening of the Changtai Bridge, a span of 1208 m (in Chinese).
- [New York's Brooklyn Bridge is an engineering marvel](https://www.asce.org/publications-and-news/civil-engineering-source/civil-engineering-magazine/issues/magazine-issue/article/2022/07/new-yorks-brooklyn-bridge-is-an-engineering-marvel), ASCE: the stays of the Brooklyn Bridge.
- [Self-anchored suspension bridge](https://en.wikipedia.org/wiki/Self-anchored_suspension_bridge), Wikipedia: the Bay Bridge.
- [St Paul's dome](https://plus.maths.org/content/maths-minute-st-pauls-dome), Plus Magazine: Wren's cubic curve.
- [How the Gateway Arch Got Its Shape](https://source.washu.edu/2009/03/how-the-gateway-arch-got-its-shape/), Washington University in St. Louis.
- [Chains](https://en.wikipedia.org/wiki/Chains_(Cookies_song)), Wikipedia: who wrote and who sang the song.
