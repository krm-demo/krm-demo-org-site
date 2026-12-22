# Золотые точки на плоскости и шероховатые поверхности

*Продолжение статьи [«Числа Фибоначчи: от лягушек до подсолнухов»](golden-frogs.ru.md): те же золотые точки на
квадрате, в круге и на шероховатых поверхностях. Листинги на Python с [NumPy](https://numpy.org/){: .tech}
запускались, под каждым — его вывод.*

<details markdown="1" open><summary>Анимация: восемь поверхностей вращаются под неподвижным солнцем</summary>

<video class="anim anim-light" src="projects/golden-fields/shapes-turn-light.mp4" poster="projects/golden-fields/shapes-turn-light.jpg" muted loop playsinline preload="none"></video>
<video class="anim anim-dark" src="projects/golden-fields/shapes-turn-dark.mp4" poster="projects/golden-fields/shapes-turn-dark.jpg" muted loop playsinline preload="none"></video>

Поверхности вращаются под неподвижным солнцем: тени гор ползут по склонам, блик скользит по морю. Касание
останавливает и запускает вращение. [Видео](https://krm-demo.org/projects/golden-fields/shapes-turn-light.mp4).

</details>

**Коротко.** Для квадрата нужна пара чисел: «время» $k/N$ и золотая точка $\mathrm{frac}(k\alpha)$; в круге это
подсолнух. Отклонение от среднего в клетке растёт как $\log N$, а у случайных точек — как $\sqrt N$. Шероховатую
поверхность задаёт спектр с тремя ручками: высота $\sigma$, длина корреляции $\ell$ и гладкость $\nu$. Золотое
сечение даёт частоты и фазы, и так получается поверхность на любой замкнутой форме.

## 1. Сначала на прямой: деление пополам и случайные точки

Золотые точки из [первой статьи](golden-frogs.ru.md#s6) сравним с двумя другими способами. Золотые точки и деление пополам детерминированы: при том же $N$ это всегда те же точки. Третий способ вероятностный: независимые случайные точки, равномерно распределённые на отрезке.

**Деление пополам**: номер $k$ в двоичной записи, прочитанный задом наперёд, — $0, \frac12, \frac14, \frac34, \frac18, \dots$ Длины промежутков — степени $2^{-e}$, не больше двух разных, стопочки — гиперболы $2 - \frac{2^e}{N}$ и
$\frac{2^{e+1}}{N} - 1$ с вершиной 100% при $N = 2^e$. Деление пополам пульсирует: раз в удвоение все длины равны.

![Деление пополам: стопочки для N от 2 до 128](figures/golden-stacks-bisection.svg)

$N$ от 2 до 128: оранжевый — поделённые промежутки, синий — целые, зелёный — $N = 2^e$.

![Деление пополам, одна стопочка: длина 1/32 от N = 16 до N = 64](figures/golden-row-bisection.svg)

Одна стопочка: длина $\frac1{32}$, вершина 100% при $N = 32$.

**Случайные (равномерно распределённые) точки**: длины промежутков любые, не из короткого списка. Разложим их по корзинам вокруг $\varphi^{-e}$: вместо стопочек — пологие гряды, не
выше 17,5% (у золотых 62%), а прогон скачет вокруг ожидания.

![Случайные точки: ожидаемая доля промежутков в каждой корзине](figures/golden-stacks-random.svg)

Ожидаемая доля промежутков в каждой корзине, $N$ от 2 до 89.

![Случайные точки, одна корзина: прогон и ожидание](figures/golden-row-random.svg)

Корзина вокруг $\varphi^{-9}$: серое — один прогон, линия — ожидание $(1 - a)^{N-1} - (1 - b)^{N-1}$ для
корзины $[a, b)$.

**Самый длинный промежуток.** Зная $N$ заранее, точки ставят через $\frac1N$. Но если хороши должны быть первые
$N$ точек при любом $N$, то, по Н. де Брёйну и П. Эрдёшу (1949), самый длинный промежуток бесконечно часто не меньше
$\frac{1}{N\ln 2} \approx \frac{1{,}443}{N}$. У золотых он от $\frac{1{,}17}{N}$ до $\frac{1{,}89}{N}$, у деления
пополам от $\frac1N$ до почти $\frac2N$, у случайных растёт как $\frac{\ln N}{N}$.

![Самый длинный и самый короткий промежуток для каждого N](figures/fields-maxgap.svg)

$N$ × самый длинный (сплошные) и самый короткий (пунктир) промежуток, $N$ от 2 до 12 000 в логарифмической шкале.
Синий — золото, оранжевый — деление пополам, серый — случайные точки; линия 1 — равные промежутки, точечная — $1/\ln 2$.
Применение в расписании — в [закрытой статье](https://private.krm-demo.org/ai-plans-instr/articles/golden-offset.html), §4f.

**Вывод: золотая пила глаже.** Её зубья короче (0,72 против 1) и падают в $\varphi$ раз, а не вдвое; наибольшее значение
1,89 против 2. В среднем пилы равны (1,52 и 1,50), так что золото выигрывает ровностью.

Дальше эти три способа играют те же роли: золото ровнее всех, деление пополам ровное, но с пульсом, случайные точки комковаты.

## 2. Квадрат: одна формула на обе оси

Одна золотая формула для обеих координат, $x_k = y_k = \mathrm{frac}(k\alpha)$, кладёт все точки на диагональ
(или, со сдвигом, на параллельные ей отрезки).

![377 точек на квадрате, четыре способа](figures/fields-square.svg)

377 точек: одна формула для $x$ и $y$; $R_2$; «время» $\frac{k + 1/2}{N}$ и $\mathrm{frac}(k\alpha)$; случайные точки.

Нужен второй шаг $\beta$, при котором $h_1\alpha + h_2\beta$ не целое ни для какой ненулевой целой пары; $\beta = \alpha$ не годится, $\sqrt2 - 1$ годится. Лучшая пара — из *пластического числа* $\rho \approx 1{,}3247$, корня
$x^3 = x + 1$ (у $\varphi$ это $x^2 = x + 1$): шаги $\frac1\rho$ и $\frac1{\rho^2}$, последовательность $R_2$
М. Робертса.

<details markdown="1"><summary>Доказательство: почему пара $(\alpha, \beta)$ заполняет квадрат</summary>

Критерий Вейля: точки $(x_k, y_k)$ равномерно заполняют квадрат тогда и только тогда, когда для каждой целой пары
$(h_1, h_2) \ne (0, 0)$

$$\lim_{N\to\infty}\frac1N\sum_{k<N} e^{2\pi i (h_1x_k + h_2y_k)} = 0.$$

Для $x_k = \mathrm{frac}(k\alpha)$, $y_k = \mathrm{frac}(k\beta)$ это сумма геометрической прогрессии со знаменателем
$e^{2\pi i t}$, где $t = h_1\alpha + h_2\beta$:

$$\Bigl|\sum_{k<N} e^{2\pi i k t}\Bigr| = \left|\frac{\sin \pi N t}{\sin \pi t}\right| \le \frac{1}{2\lVert t\rVert},$$

где $\lVert t\rVert$ — расстояние от $t$ до ближайшего целого. Если $t$ не целое, сумма ограничена, и предел
среднего равен нулю. Если $t$ целое при какой-то ненулевой паре, все слагаемые равны единице, среднее равно 1, и точки
сидят на прямых $h_1x + h_2y = \text{const}$. ∎

</details>

Самый ровный способ — «время» $x_k = \frac{k + 1/2}{N}$ по горизонтали и золотая точка $y_k = \mathrm{frac}(k\alpha)$
по вертикали: последовательность из [первой статьи](golden-frogs.ru.md#s4), развёрнутая во времени. Это *решётка
Фибоначчи*; при $N = F_m$ она точная решётка $\bigl(\frac{k}{F_m}, \mathrm{frac}(\frac{k F_{m-1}}{F_m})\bigr)$. Число
точек надо знать заранее, зато ровнее в квадрате не бывает.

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

## 3. Круг: полярные координаты и подсолнух

Та же ловушка: $r = \mathrm{frac}(k\alpha)$ и $\theta = 2\pi\,\mathrm{frac}(k\alpha)$ кладут точки на спираль Архимеда.

![Точки в круге четырьмя способами](figures/fields-disc.svg)

377 точек: одна формула; $R_2$ с равномерным $r$; подсолнух $r = \sqrt{(k + 1/2)/N}$, $\theta = 2\pi k\alpha$; случайные точки.

Равномерный $r$ сгущает точки в центре: площадь кольца растёт как $r$, поэтому равномерным должен быть $r^2$, $r = \sqrt u$. С этой поправкой решётка Фибоначчи становится подсолнухом Фогеля из [первой статьи](golden-frogs.ru.md#s7).
Отображение $(x, y) \mapsto (\sqrt x, 2\pi y)$ сохраняет площадь, и всё сказанное о клетках квадрата верно для колец,
разрезанных на секторы: 987 семечек в 72 клетках дают по 13–14 (у случайных точек от 7 до 21).

## 4. Пупырышки: сколько точек попало в клетку

Поставим на каждую из $10 \times 10$ клеток столбик «точек в клетке минус среднее». Случайные точки дают пупырышки высотой около
$\sqrt{16} = 4$ (от 6 до 26), решётка Фибоначчи — почти плоскость (от 15 до 18).

![Отклонения от среднего в клетках: случайные точки и решётка Фибоначчи](figures/fields-bumps.svg)

1597 точек, столбик — точек в клетке минус 15,97. Слева случайные точки, справа решётка Фибоначчи.

*Перекос* (discrepancy) — наибольшая разница между числом точек в прямоугольнике и $N \cdot$ площадь. У решётки
Фибоначчи он не больше одномерного из [первой статьи](golden-frogs.ru.md#s4), то есть растёт как $\log N$:

| $N$ | 89 | 377 | 987 | 4181 | 10 946 |
| --- | --- | --- | --- | --- | --- |
| решётка Фибоначчи | 2,5 | 2,9 | 3,0 | 3,3 | 3,7 |
| $R_2$ | 5,6 | 9,2 | 7,1 | 11,0 | 9,5 |
| случайные (среднее по 5 прогонам) | 14,4 | 29,6 | 46,5 | 93,1 | 164,9 |

Прямоугольники с углами на сетке $48 \times 48$. У случайных точек перекос растёт как $\sqrt N$, у решётки — едва заметно.

<details markdown="1"><summary>Доказательство: перекос решётки не больше одномерного</summary>

Прямоугольник $[a, b) \times [c, d)$ содержит точки решётки с номерами $k$ от $\lceil aN - \frac12\rceil$ до
$\lceil bN - \frac12\rceil - 1$, у которых $\mathrm{frac}(k\alpha) \in [c, d)$. Номера идут подряд, и если начать
счёт с первого из них, $k = k_0 + i$, то $\mathrm{frac}(k\alpha) = \mathrm{frac}(i\alpha + k_0\alpha)$: это первые
$n = (b - a)N + O(1)$ золотых точек, повёрнутые на $k_0\alpha$. Поворот переводит дугу $[c, d)$ в дугу той же длины.
Значит, точек в прямоугольнике столько же, сколько первых $n$ золотых точек на дуге длины $d - c$, а их число
отличается от $n(d - c)$ не больше, чем на одномерный перекос $D_n$. Площадь прямоугольника отличается от
$\frac nN(d - c)$ не больше чем на $\frac1N$, это добавляет к перекосу не больше 1. В
[первой статье](golden-frogs.ru.md#s4) показано, что $D_n \le 2\log_\varphi n$. ∎

</details>

Лучше по порядку нельзя: по В. Шмидту (1972) у любых $N$ точек квадрата есть прямоугольник с перекосом $\ge c\log N$.
Решётку Фибоначчи исследовал С. Заремба (1966): цепная дробь $F_{m-1}/F_m$ — одни единицы.

## 5. Спектр точек: белый шум и «чище белого»

Разложим пупырышки по частотам, как в [статье о ДПФ](fft.ru.md). Для целой частоты $h = (h_1, h_2)$

$$S(h) = \frac1N \Bigl|\sum_{k<N} e^{2\pi i (h_1x_k + h_2y_k)}\Bigr|^2.$$

— *структурный фактор*, отклик точек на волну $h$. У случайных точек сумма блуждает на $\sqrt N$, и $S(h) \approx 1$ везде:
белый шум.

![Структурный фактор: случайные точки, R2 и решётка Фибоначчи](figures/fields-spectrum.svg)

$S(h)$ при $\lvert h_1\rvert, \lvert h_2\rvert \le 40$, 987 точек, темнее — больше. Случайные точки, $R_2$, решётка Фибоначчи.

У золотых точек сумма — геометрическая прогрессия (§2), и $S(h) \le \frac{1}{4N\lVert t\rVert^2}$, $t = h_1\alpha + h_2\beta$: спектр почти пуст. У решётки из 987 точек в окне отзываются лишь шесть частот из чисел Фибоначчи,
$\pm(21, 21)$, $\pm(34, -13)$, $\pm(13, -34)$, зато с $S(h) \approx N$. Вокруг нуля пусто: набор *гиперравномерный*,
«чище белого шума».

Начало с $k_0$ вместо 0 лишь сдвигает все точки на $k_0(\alpha, \beta)$ по модулю 1, то есть по *тору* (квадрату со
склеенными сторонами). Любое окно выглядит как любое другое; белый шум стационарен только в среднем по прогонам.

## 6. Шероховатая поверхность: случайное поле

*Случайное поле* — случайная высота $f(x)$ в каждой точке. Оно *стационарно*, если статистика зависит только от
сдвига. *Ковариация* $C(d)$ — среднее произведение высот на расстоянии $d$; она падает от $\sigma^2$ до нуля, и
расстояние, где она заметно упала, — *длина корреляции* $\ell$. Белый шум (независимые высоты) неестественен: у
настоящей поверхности соседи почти на одной высоте.

Поле *марковское*, если при известных соседях высота не зависит от остального; это не то же, что стационарность.
Простейшее такое поле на сетке гауссово со средним

$$\mathbb E\bigl[f_{ij} \mid \text{соседи}\bigr] = \frac{f_{i-1,j} + f_{i+1,j} + f_{i,j-1} + f_{i,j+1}}{4 + \kappa^2},$$

(маленькое $\kappa$ — длинная корреляция; П. Уиттл, 1954).

По *теореме Винера — Хинчина* преобразование Фурье ковариации — спектральная плотность $S(\omega)$. Рецепт из
[статьи о ДПФ](fft.ru.md#s6-3):

1. Взять на каждой частоте $h$ независимое комплексное нормальное число $\xi_h$ (белый шум).
2. Умножить его на $\sqrt{S(h)}$.
3. Сделать обратное БПФ.

Вся шероховатость — в $\sqrt{S(h)}$: постоянный даёт белый шум, колокол $e^{-\lvert h\rvert^2}$ — гладенькую
поверхность, степень — настоящую шероховатость. Удобное семейство — **поле $H$** (height):

$$S_H(\omega) \propto \Bigl(1 + \ell^2\lvert\omega\rvert^2\Bigr)^{-(\nu + 1)}.$$

Три ручки: $\sigma$ — высота пупырышков, $\ell$ — их ширина, $\nu$ — гладкость (при $\nu > 1$ профиль гладкий, при
$\nu < 1$ поверхность фрактальная размерности $3 - \nu$; $\nu = \frac12$ — процесс Орнштейна — Уленбека).

![Три ручки поля H: гладкость по строкам, ширина по столбцам](figures/fields-knobs.svg)

Одни и те же случайные числа: сверху вниз $\nu = \frac12, \frac32, \frac52$, слева направо $\ell = 2, 6, 18$ клеток,
под каждым полем — профиль. Ручки независимы.

**Откуда оно.** Семейство вывел шведский лесной статистик Бертиль Матерн (1917–2007) в диссертации 1960 года, поэтому
поле $H$ называют полем Матерна (`Matern` в листингах); значение $\nu = 1$ нашёл Уиттл в 1954 году. Марковское поле на
сетке со спектром $1/(\kappa^2 + 4\sin^2\frac{\pi h_1}{n} + 4\sin^2\frac{\pi h_2}{n})$ ведёт себя на длинных волнах
как поле $H$ с $\nu = 0$.

![Четыре поля на торе 64 × 64](figures/fields-gallery.svg)

Одни и те же $\xi_h$ на торе $64 \times 64$, под каждым — профиль: белый шум; марковское поле ($\kappa = 0{,}1$); поле
$H$ с $\ell = 5$, $\nu = 1{,}5$; поле $H$ с $\ell = 16$, $\nu = 0{,}35$. Частоты целые, поэтому поля замкнуты на торе.

## 7. Квазислучайная поверхность

У $\xi_h$ две части, длина и фаза. Случайная длина (по Рэлею) делает спектр каждой поверхности пупырчатым: от почти
нуля до десятикратного заказанного.

![Мощность каждой частоты: случайные длины и постоянные](figures/fields-periodogram.svg)

Мощность частот поля $64 \times 64$ против $\lvert h\rvert$, пунктир — заказанный спектр. Слева случайные $\xi_h$,
справа постоянные длины.

Зафиксируем $\lvert\xi_h\rvert = 1$. Фазы $2\pi\,\mathrm{frac}(j\alpha)$ по номеру частоты — ловушка §2: линейная фаза
— это сдвиг, и все волны складываются в один горб. Суммы слишком ровной последовательности ограничены, а поверхности
нужны суммы порядка $\sqrt N$.

![Фазы: случайные, линейные золотые, квадратичные золотые](figures/fields-phases.svg)

Поле $H$ с $\ell = 5$, $\nu = 1{,}5$: фазы случайные, $\mathrm{frac}(j\alpha)$, $\mathrm{frac}(j^2\alpha)$.

Помогает квадрат номера, $2\pi\,\mathrm{frac}(j^2\alpha)$: по Г. Вейлю (1916) она равномерна, а суммы растут как
$\sqrt N$. Получается детерминированная поверхность с точно заказанным спектром.

![Суммы единичных стрелок: линейные золотые фазы, квадратичные, случайные](figures/fields-walks.svg)

1000 единичных стрелок под углами $2\pi\theta_j$, пунктир — радиус $\sqrt{1000}$. При $\mathrm{frac}(j\alpha)$ сумма
не уходит дальше 1,3; при $\mathrm{frac}(j^2\alpha)$ и случайных углах — примерно на 32.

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

Корреляция на расстоянии $\ell$ у поля $H$ с $\nu = 1{,}5$ равна $(1 + 1)e^{-1} = 2/e \approx 0{,}74$; обе поверхности
дают её с точностью до сотых. `np.roll` в листинге работает потому, что поле замкнуто на торе.

Цена: квазислучайная поверхность — один узор, стационарный как золотые точки в §5 (любое окно похоже на любое
другое), а не «по закону». Высоты почти гауссовы, как в [статье о ДПФ](fft.ru.md#s6-3).

## 8. Замкнутые поверхности: от квадрата до тора

У каждой формы свои волны (сферические функции, см. [статью об отсчётах](sampling.ru.md#s4); функции Бесселя), но
есть рецепт на все формы: взять стационарное поле во всём пространстве — сумму $M$ косинусов — и прочитать его в
точках поверхности:

$$f(p) = \sigma\sqrt{\frac2M}\sum_{j<M}\cos(\omega_j\cdot p + \psi_j),$$

частоты $\omega_j$ распределены по спектру $S_H$, фазы $\psi_j$ перемешаны (метод М. Шинодзуки, 1971; «случайные
признаки Фурье»). Швов нет, потому что высота — функция точки пространства; поле не меняется от поворотов и сдвигов,
которые сохраняют форму; ручки $\sigma$, $\ell$, $\nu$ те же (расстояние по прямой, что неважно, пока $\ell$ много
меньше радиуса кривизны).

Частоты берём из трёхмерной золотой последовательности с шагами $1/g, 1/g^2, 1/g^3$, $g \approx 1{,}2207$ — корень
$x^4 = x + 1$: худшая ошибка ковариации при $M = 512$ — 0,025 против 0,08 у случайных. Фазы — снова
$\mathrm{frac}(j^2\alpha)$; сделать их четвёртой золотой координатой нельзя: у начала координат высоты выходят вдвое
меньше.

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

Точки на сфере — подсолнух §3, натянутый на сферу: $z_k = 1 - \frac{2k + 1}{N}$, угол $2\pi k\alpha$ (равные полоски
по $z$ имеют равную площадь — это знал ещё Архимед).

![Тысяча точек на сфере: золотая спираль и случайные](figures/fields-sphere-points.svg)

1000 точек на сфере, передняя половина: золотая спираль и случайные точки.

Корреляция на расстоянии $\ell$ во всех 200 направлениях — заказанные $2/e \approx 0{,}74$; разброс в шапочках
(0,026–0,049 при общем 0,051) как у случайных прогонов. Для $\nu$ хватает трёх значений: $\frac12$ — камень,
$\frac32$ — холмы, $\frac52$ — гладкие волны.

### 8.1 Восемь поверхностей одной картой

Форма — *образующая поверхность*: точка $p(u, v)$ и единичная нормаль $n(u, v)$. Шероховатая поверхность —

$$q(u, v) = p(u, v) + a\,\max\bigl(f(p(u, v)),\, 0\bigr)\,n(u, v).$$

Так устроены почти все предметы: детерминированная образующая и шум со связанными соседями. Образующая — уровень моря:
ниже нуля гладкое море, глубину показывает цвет; выше — суша, поднятая вдоль нормали. Цвета карты по $f/\sigma$:
впадины ниже $-1{,}4$, мелководье, берег, леса до 1, горы до 2, снег выше. Солнце сверху слева: тени, блик, дымка.

Поле везде одно: $\ell = 0{,}14$, $\nu = 1{,}5$, 512 косинусов, $a = 0{,}05$; квадрат, круг и кольцо — куски одной
карты. Генератор — именно сумма косинусов выше, то есть частотное разложение, а не интерполяция по отсчётам: золотые
числа здесь задают не точки на поверхности, а частоты (трёхмерная золотая последовательность: модуль по спектру
$S_H$, направление по сфере) и фазы $\mathrm{frac}(j^2\alpha)$. Ядро $\frac{\sin x}{x}$ из §9 — только модель для
сравнения. $s(\theta, \varphi)$ — точка единичной сферы, $\propto$ — «направлена так же».

| Форма | Как выглядит | Точка $p$ | Нормаль $n$ |
| --- | --- | --- | --- |
| Квадрат | <img src="projects/golden-fields/shape-square.png" alt="Квадрат" width="180" height="180"> | $(u, v, 0)$, $\;u, v \in [-1, 1]$ | $(0, 0, 1)$ |
| Круг | <img src="projects/golden-fields/shape-disc.png" alt="Круг" width="180" height="180"> | $(r\cos t, r\sin t, 0)$, $\;r \in [0, 1]$, $t \in [0, 2\pi]$ | $(0, 0, 1)$ |
| Кольцо | <img src="projects/golden-fields/shape-ring.png" alt="Кольцо" width="180" height="180"> | то же, $r \in [\frac12, 1]$ | $(0, 0, 1)$ |
| Тарелка | <img src="projects/golden-fields/shape-dish.png" alt="Тарелка" width="180" height="180"> | $(r\cos t, r\sin t, k r^2)$, $\;k = 0{,}45$ | $\propto(-2kr\cos t, -2kr\sin t, 1)$ |
| Сфера | <img src="projects/golden-fields/shape-sphere.png" alt="Сфера" width="180" height="180"> | $R\,s(\theta, \varphi)$, $\;R = 0{,}9$ | $s(\theta, \varphi)$ |
| Яйцо | <img src="projects/golden-fields/shape-egg.png" alt="Яйцо" width="180" height="180"> | $(b s_x, b s_y, c s_z)$, $\;b = 0{,}75$, $c = 1{,}05$ | $\propto(s_x/b, s_y/b, s_z/c)$ |
| Цилиндр | <img src="projects/golden-fields/shape-cylinder.png" alt="Цилиндр" width="180" height="180"> | $(R\cos t, R\sin t, z)$, $\;R = 0{,}6$, $z \in [-0{,}85; 0{,}85]$ | $(\cos t, \sin t, 0)$ |
| Тор | <img src="projects/golden-fields/shape-torus.png" alt="Тор" width="180" height="180"> | $(R + r\cos v)(\cos u, \sin u, 0) + (0, 0, r\sin v)$, $\;R = 0{,}72$, $r = 0{,}3$ | $(\cos v\cos u, \cos v\sin u, \sin v)$ |

Вращение всех восьми форм показано в самом начале статьи.

**Посвящение.** Тарелка в таблице — параболическая антенна, любимая поверхность Александра Сергеевича
Мазманишвили, научного руководителя автора. Когда-то очень давно мы вместе пытались нарисовать вот такие случайные
поля на антенне, сфере, цилиндре и бублике. Эти картинки — дань уважения ему. Пупырышки на антенне — это то, что на неё
сверху уронили птички, а по таблице видно, что птички не пощадили ни одной поверхности: досталось даже бублику.

Картинки рисует [fields_render.py](https://github.com/krm-demo/krm-demo-org-site/blob/main/scripts/fields_render.py)
(только NumPy, с тенями; без 1,5% самых высоких частот, чтобы не было муара). Программы ниже рисуют те же формы проще,
в [Matplotlib](https://matplotlib.org/){: .tech}, без теней.

<details markdown="1"><summary>Python: общая часть — поле, подъём суши, раскраска</summary>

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

<details markdown="1"><summary>Python: Квадрат</summary>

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

<details markdown="1"><summary>Python: Круг</summary>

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

<details markdown="1"><summary>Python: Кольцо</summary>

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

<details markdown="1"><summary>Python: Тарелка</summary>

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

<details markdown="1"><summary>Python: Сфера</summary>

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

<details markdown="1"><summary>Python: Яйцо</summary>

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

<details markdown="1"><summary>Python: Цилиндр</summary>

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

<details markdown="1"><summary>Python: Тор</summary>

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

`seam` — разница высот на шве, $10^{-15}$: шва нет. Плоский тор §5–§7 нельзя свернуть в бублик без растяжений, поэтому
бублик берёт поле из пространства. Моря около половины, у тарелки 61%: она в другом куске пространства.

### 8.2 Одна картинка на разных экранах

<div class="wide-only">
<p>У растра постоянное число точек, а экраны просят от 180 до 1800. Сфера нарисована в пяти размерах: какой файл нужен при какой ширине и что будет с одним файлом на все экраны. Рядом вектор: у SVG разрешения нет.</p>
<iframe class="demo" src="projects/golden-fields/sizes.html?embed#ru" title="Одна картинка на разных экранах" loading="lazy"></iframe>
</div>
<p class="narrow-only">Интерактивная глава о сфере на разных экранах видна от 1100 точек в ширину; её можно <a href="projects/golden-fields/sizes.html#ru">открыть отдельно</a>.</p>

## 9. Направления: что видно на срезе под углом

*Изотропность* — статистика не зависит от направления: срез вдоль оси такой же, как под 45°.

![Пять полей и их корреляция вдоль оси и по диагонали](figures/fields-directions.svg)

Под каждым полем — корреляция до 20 клеток: сплошная вдоль оси, пунктир по диагонали.

- **Произведение** одномерных процессов, $e^{-\lvert d_x\rvert/\ell}\,e^{-\lvert d_y\rvert/\ell}$: по диагонали
  корреляция падает в $\sqrt2$ раз быстрее, на карте кресты. Изотропии нет.
- **Марковское поле на сетке** ($\kappa = 0{,}2$) почти изотропно: лапласиан не меняется от поворота.
- **Поле $H$** ($\nu = \frac12$) зависит только от $\lvert\omega\rvert$: кривые совпадают.
- **$\frac{\sin x}{x}\cdot\frac{\sin y}{y}$** пропускает квадрат частот и не изотропно; круглое ядро
  $\frac{J_1(r)}{r}$ изотропно.

Для золотых точек наклоним полосы под углом $\theta$ и найдём худшее отклонение числа точек (4181 точка).

![Худшее отклонение в полосах в зависимости от направления](figures/fields-directions-points.svg)

Круги — 10, 20 и 30 точек: случайные точки, решётка Фибоначчи, $R_2$, подсолнух.

Случайные точки: 12–34 во всех направлениях. Решётка: 1,3–2,3, но вдоль двух рядов 23,5. $R_2$: несколько лучей до 19.
Подсолнух: 5–13, почти круг, золотой угол поворачивает ряды. Чем ровнее набор, тем заметнее его выделенные
направления.

## 10. Чего не умеет ни одна из моделей

Наши поверхности дают шероховатость с заданными высотой, шириной и гладкостью, одинаковую везде. Чего они не умеют:

1. **Несимметричные высоты.** Гауссовы холмы и ямы зеркальны; у гор острые пики, у притёртого металла плато.
2. **Формы.** Хребты и трещины держатся на согласованных фазах, а мы их перемешиваем (§7).
3. **Разная шероховатость в разных местах**: ручки одни на всю поверхность.
4. **Разные масштабы**: $\nu$ одна, а у рельефа показатель меняется с масштабом.
5. **Кривизна**: при $\ell$, сравнимой с радиусом, нужна теория ковариаций на сфере (И. Шёнберг, 1942).
6. **Теоремы**: для квазислучайной поверхности §7 нет аналога $c\log N$; многомерные три расстояния (А. Хейнс,
   Й. Маркоф, 2020) сложнее стопочек.
7. **Движение**: рябь на море меняется во времени; рецепт тот же (частоты по времени), но спектр задаёт физика волн.

## 11. Что выбрать

| задача | выбор |
| --- | --- |
| $N$ точек в квадрате, $N$ известно заранее | решётка Фибоначчи $\bigl(\frac{k + 1/2}{N}, \mathrm{frac}(k\alpha)\bigr)$ |
| точки в квадрате, которые добавляются по одной | $R_2$: шаги $1/\rho$, $1/\rho^2$ |
| точки в круге | подсолнух: $r = \sqrt{(k + 1/2)/N}$, $\theta = 2\pi k\alpha$ |
| точки на сфере | золотая спираль: $z = 1 - \frac{2k + 1}{N}$, угол $2\pi k\alpha$ |
| шероховатая поверхность на торе | спектр поля $H$, обратное БПФ (§6) |
| такая же, но с точно заказанным спектром | длины 1, фазы $\mathrm{frac}(j^2\alpha)$ (§7) |
| шероховатая поверхность на любой форме | поле в пространстве из $M$ косинусов (§8) |
| одинаково во всех направлениях | спектр, зависящий только от $\lvert\omega\rvert$, а не произведение одномерных (§9) |
| точки без выделенных направлений | подсолнух, а не решётка (§9) |
| белый шум, «пупырышки» | только если именно они и нужны |

## 12. История

**Вейль, 1916**: равномерность $\mathrm{frac}(k\alpha)$, пар и троек таких чисел, критерий §2 и $\mathrm{frac}(k^2\alpha)$
для фаз §7. **Рот, 1954; Шмидт, 1972**: предел ровности $c\log N$, решётка Фибоначчи его достигает.
**Решётки**: Н. Коробов (1959), Э. Главка (1962), С. Заремба (1966). **Последовательности**: Дж. Холтон (1960),
И. Соболь (1967), М. Робертс (2018, $R_d$ из корня $x^{d+1} = x + 1$). **Случайные поля**: П. Уиттл (1954),
Б. Матерн (1960), М. Шинодзука (1971, суммы косинусов), Дж. Бесаг (1974). **Графика**: шум К. Перлина (1985,
«Оскар» 1997) — тот же степенной спектр, что у поля $H$.

## Литература

- H. Weyl. Über die Gleichverteilung von Zahlen mod. Eins. Math. Annalen 77 (1916), 313–352.
- K. F. Roth. On irregularities of distribution. Mathematika 1 (1954), 73–79.
- W. M. Schmidt. Irregularities of distribution VII. Acta Arithmetica 21 (1972), 45–50.
- S. K. Zaremba. Good lattice points, discrepancy, and numerical integration. Ann. Mat. Pura Appl. 73 (1966), 293–317.
- J. H. Halton. On the efficiency of certain quasi-random sequences of points in evaluating multi-dimensional
  integrals. Numerische Mathematik 2 (1960), 84–90.
- И. М. Соболь. О распределении точек в кубе и приближённом вычислении интегралов. ЖВМиМФ 7 (1967), 784–802.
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
