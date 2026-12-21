"""The surfaces of docs/golden-fields.<lang>.md, §8: one rough field H in space on eight shapes, coloured like a map
(sea depths, shores, lowlands, mountains, snow), lit by a parallel light with shadows.

  pictures   site/projects/golden-fields/shape-<name>.png, transparent, one per shape
  sizes      the sphere drawn natively at 96, 192, 384, 768 and 1152 pixels: sphere-<px>.png, for sizes.html
  turn       frames of all eight shapes turning about the vertical axis, for site/projects/golden-fields/shapes-turn-<skin>.mp4
             (skin: light or dark, the two backgrounds of the site)

  python3 scripts/fields_render.py pictures
  python3 scripts/fields_render.py sizes
  python3 scripts/fields_render.py turn /tmp/f 120
  ffmpeg -framerate 24 -i /tmp/f/light/f%04d.png -c:v libx264 -preset veryfast -crf 24 -pix_fmt yuv420p \\
         -movflags +faststart site/projects/golden-fields/shapes-turn-light.mp4
  ffmpeg -ss 0 -i site/projects/golden-fields/shapes-turn-light.mp4 -frames:v 1 -q:v 4 \\
         site/projects/golden-fields/shapes-turn-light.jpg      (the poster: the first frame; the same for dark)

Needs NumPy only. The renderer is a point splatter: every shape is a dense grid of points with normals; the points are
projected orthographically, and for each pixel the nearest point wins (a z-buffer built by sorting). Shadows come from
the same splatter run from the light: a point is in shadow when something nearer to the light covers its pixel there.
Every picture is drawn at twice its size and averaged down. The field is the one of the article's listing in §8: 512
cosines, frequencies from the 3-dimensional golden sequence, phases frac(alpha j^2).
"""
import os
import sys
import zlib
import struct

import numpy as np

OUT = os.path.join("site", "projects", "golden-fields")
ALPHA = (np.sqrt(5) - 1) / 2


# ------------------------------------------------------------------------------------------------------ the field H

def golden_root(d):
    g = 1.0
    for _ in range(100):
        g = (1 + g) ** (1 / (d + 1))
    return g


def rough_space(ell, nu, M=512, top=0.985):
    """The listing of §8, with one change for pictures: the frequencies are taken from the lower 98.5% of the
    spectrum, since the few highest ones make ripples finer than a pixel (moire stripes) and add 1% of the height."""
    j = np.arange(M, dtype=np.float64)
    U = (0.5 + np.outer(j, golden_root(3) ** -np.arange(1.0, 4.0))) % 1
    U[:, 0] *= top
    t = np.linspace(0, np.pi / 2, 4001)[1:-1]
    cdf = np.cumsum(np.sin(t) ** 2 * np.cos(t) ** (2 * nu - 1))
    w = np.tan(np.interp(U[:, 0], cdf / cdf[-1], t)) / ell
    z, a = 1 - 2 * U[:, 1], 2 * np.pi * U[:, 2]
    W = w[:, None] * np.stack([np.sqrt(1 - z * z) * np.cos(a), np.sqrt(1 - z * z) * np.sin(a), z], axis=1)
    phase = 2 * np.pi * ((ALPHA * j * j) % 1)

    def height(p):
        out = np.empty(p.shape[:-1])
        flat, res = p.reshape(-1, 3), out.reshape(-1)
        for s in range(0, len(flat), 20000):
            res[s:s + 20000] = np.sqrt(2 / M) * np.cos(flat[s:s + 20000] @ W.T + phase).sum(axis=-1)
        return out
    return height


# ------------------------------------------------------------------------------------------------------ the shapes

def grid(nu, nv, u0=0.0, u1=1.0, v0=0.0, v1=1.0, wrap=(False, False)):
    """A grid of parameters; an axis that wraps around (an angle) leaves out its last value, the same as its first."""
    return np.meshgrid(np.linspace(u0, u1, nu, endpoint=not wrap[0]), np.linspace(v0, v1, nv, endpoint=not wrap[1]),
                       indexing="ij")


def square(n=900):
    u, v = grid(n, n, -1, 1, -1, 1)
    p = np.stack([u, v, 0 * u], -1)
    return p, np.broadcast_to([0.0, 0.0, 1.0], p.shape).copy()


def disc(n=500):
    r, t = grid(n, 4 * n, 0, 1, 0, 2 * np.pi, (False, True))
    p = np.stack([r * np.cos(t), r * np.sin(t), 0 * r], -1)
    return p, np.broadcast_to([0.0, 0.0, 1.0], p.shape).copy()


def ring(n=300):
    r, t = grid(n, 1800, 0.5, 1, 0, 2 * np.pi, (False, True))
    p = np.stack([r * np.cos(t), r * np.sin(t), 0 * r], -1)
    return p, np.broadcast_to([0.0, 0.0, 1.0], p.shape).copy()


def dish(n=500, c=0.45):
    r, t = grid(n, 4 * n, 0, 1, 0, 2 * np.pi, (False, True))
    p = np.stack([r * np.cos(t), r * np.sin(t), c * r * r], -1)
    nrm = np.stack([-2 * c * r * np.cos(t), -2 * c * r * np.sin(t), np.ones_like(r)], -1)
    return p, nrm / np.linalg.norm(nrm, axis=-1, keepdims=True)


def sphere(n=950):
    th, ph = grid(n, 2 * n, 0, np.pi, 0, 2 * np.pi, (False, True))
    nrm = np.stack([np.sin(th) * np.cos(ph), np.sin(th) * np.sin(ph), np.cos(th)], -1)
    return 0.9 * nrm, nrm


def egg(n=950, a=0.75, c=1.05):
    th, ph = grid(n, 2 * n, 0, np.pi, 0, 2 * np.pi, (False, True))
    s = np.stack([np.sin(th) * np.cos(ph), np.sin(th) * np.sin(ph), np.cos(th)], -1)
    p = s * [a, a, c]
    nrm = s / [a, a, c]
    return p, nrm / np.linalg.norm(nrm, axis=-1, keepdims=True)


def cylinder(n=600, R=0.6, H=1.7):
    t, z = grid(4 * n, n, 0, 2 * np.pi, -H / 2, H / 2, (True, False))
    nrm = np.stack([np.cos(t), np.sin(t), 0 * t], -1)
    return nrm * [R, R, 0] + np.stack([0 * t, 0 * t, z], -1), nrm


def torus(n=650, R=0.72, r=0.3):
    u, v = grid(4 * n, 2 * n, 0, 2 * np.pi, 0, 2 * np.pi, (True, True))
    nrm = np.stack([np.cos(u) * np.cos(v), np.sin(u) * np.cos(v), np.sin(v)], -1)
    centre = np.stack([R * np.cos(u), R * np.sin(u), 0 * u], -1)
    return centre + r * nrm, nrm


SHAPES = [("square", square), ("disc", disc), ("ring", ring), ("dish", dish),
          ("sphere", sphere), ("egg", egg), ("cylinder", cylinder), ("torus", torus)]
WRAP = {"disc": (False, True), "ring": (False, True), "dish": (False, True), "sphere": (False, True),
        "egg": (False, True), "cylinder": (True, False), "torus": (True, True)}
CLOSED = {"sphere", "egg", "torus"}           # a closed surface: the side turned away is never seen


def diff(q, axis, wrap):
    return (np.roll(q, -1, axis) - np.roll(q, 1, axis)) / 2 if wrap else np.gradient(q, axis=axis)


def displaced(shape, height, amp, sea=True, wrap=(False, False), detail=1.0):
    """The shape pushed along its normal by amp * height; the normals of the result from the grid's differences.
    With sea=True the heights below zero stay at zero: a flat sea, whose depth only the colour shows."""
    p, n = shape(round(shape.__defaults__[0] * detail))
    h = height(p)
    q = p + amp * (np.maximum(h, 0) if sea else h)[..., None] * n
    du = diff(q, 0, wrap[0])
    dv = diff(q, 1, wrap[1])
    m = np.cross(du, dv)
    ln = np.linalg.norm(m, axis=-1, keepdims=True)
    m = np.where(ln > 1e-12, m / np.maximum(ln, 1e-12), n)
    m = np.where((m * n).sum(-1, keepdims=True) < 0, -m, m)          # keep the side the shape's own normal points to
    return q.reshape(-1, 3), m.reshape(-1, 3), h.reshape(-1)


# ---------------------------------------------------------------------------------------------- colours like a map

STOPS = [(-2.6, (14, 38, 92)), (-1.4, (24, 78, 160)), (-0.45, (62, 140, 205)), (-0.05, (150, 200, 225)),
         (0.05, (222, 206, 150)), (0.35, (122, 178, 96)), (0.95, (56, 128, 70)), (1.45, (150, 122, 80)),
         (1.9, (120, 96, 72)), (2.3, (238, 240, 244))]


def hypsometric(h):
    xs = np.array([s[0] for s in STOPS])
    cs = np.array([s[1] for s in STOPS], dtype=np.float64) / 255
    return np.stack([np.interp(h, xs, cs[:, k]) for k in range(3)], -1)


# --------------------------------------------------------------------------------------------------- the splatter

def rot(yaw, pitch):
    cy, sy, cp, sp = np.cos(yaw), np.sin(yaw), np.cos(pitch), np.sin(pitch)
    Rz = np.array([[cy, -sy, 0], [sy, cy, 0], [0, 0, 1]])
    Rx = np.array([[1, 0, 0], [0, cp, -sp], [0, sp, cp]])
    # world z is up; the camera looks along -y' after tilting: screen x = x, screen y = z, depth = -y
    return Rx @ Rz


def zbuffer(sx, sy, depth, W, H):
    """For each pixel, the index of the nearest point (-1 where none). Each point covers the 2 x 2 pixels around it,
    so that the grid of points leaves no holes where it is sparser than the pixels."""
    n = len(sx)
    bx, by = np.floor(sx - 0.5).astype(np.int64), np.floor(sy - 0.5).astype(np.int64)
    ix = np.concatenate([bx, bx + 1, bx, bx + 1])
    iy = np.concatenate([by, by, by + 1, by + 1])
    depth = np.tile(depth, 4)
    ok = (ix >= 0) & (ix < W) & (iy >= 0) & (iy < H)
    idx = np.nonzero(ok)[0]
    pix = iy[idx] * W + ix[idx]
    order = np.lexsort((-depth[idx], pix))
    pix_s, first = np.unique(pix[order], return_index=True)
    buf = np.full(W * H, -1, dtype=np.int64)
    buf[pix_s] = idx[order][first] % n
    return buf


def render(P, N, h, size, yaw, pitch, scale, light_cam, bg=None, closed=False):
    """An RGBA picture size x size (drawn at twice the size): the points P with normals N and heights h."""
    S = 2 * size
    R = rot(yaw, pitch)
    Q, M = P @ R.T, N @ R.T                         # camera space: x right, z up, y away from the eye
    sx = S / 2 + Q[:, 0] * scale * S / 2
    sy = S / 2 - Q[:, 2] * scale * S / 2
    depth = -Q[:, 1]
    if closed:                                          # the far side of a closed surface: never in front
        depth = np.where(M[:, 1] > 0.05, -np.inf, depth)
    buf = zbuffer(sx, sy, depth, S, S)
    buf[buf >= 0] = np.where(np.isfinite(depth[buf[buf >= 0]]), buf[buf >= 0], -1)
    # shadows: splat again from the light, on a coarser grid; in shadow when a point nearer to the light covers it
    L = np.asarray(light_cam, dtype=np.float64)
    L /= np.linalg.norm(L)
    up = np.array([0.0, 0.0, 1.0]) if abs(L[2]) < 0.9 else np.array([1.0, 0.0, 0.0])
    e1 = np.cross(up, L)
    e1 /= np.linalg.norm(e1)
    e2 = np.cross(L, e1)
    SL = S
    lx = SL / 2 + (Q @ e1) * scale * SL / 2
    ly = SL / 2 - (Q @ e2) * scale * SL / 2
    ld = Q @ L
    lb = zbuffer(lx, ly, ld, SL, SL)
    nearest = np.full(SL * SL, -np.inf)
    hit = lb >= 0
    nearest[hit] = ld[lb[hit]]
    vis = buf >= 0
    k = buf[vis]
    lix = np.clip(lx[k].astype(np.int64), 0, SL - 1)
    liy = np.clip(ly[k].astype(np.int64), 0, SL - 1)
    # the light's nearest depth over a 3 x 3 neighbourhood, so that a surface does not shadow itself
    best = np.full(len(k), -np.inf)
    for dx in (-1, 0, 1):
        for dy in (-1, 0, 1):
            best = np.maximum(best, nearest[np.clip(liy + dy, 0, SL - 1) * SL + np.clip(lix + dx, 0, SL - 1)])
    shadow = (best - ld[k]) > SHADOW_BIAS
    n = M[k]
    facing = n[:, 1] < 0                               # normals in camera space: y points away from the eye
    n = np.where(facing[:, None], n, -n)               # the inside of a tube or a bowl seen from within
    diff = np.clip(n @ L, 0, None) * (~shadow)
    view = np.array([0.0, -1.0, 0.0])
    half = (L + view) / np.linalg.norm(L + view)
    wet = h[k] < 0
    spec = np.clip(n @ half, 0, None) ** 60 * (0.35 * wet + 0.05) * (~shadow)
    base = hypsometric(h[k])
    ambient = 0.32 + 0.12 * np.clip(-n[:, 1], 0, 1)
    col = base * (ambient + 0.78 * diff)[:, None] + spec[:, None]
    # depth cue: the far side fades a little towards a hazy blue
    d = depth[k]
    far = np.clip((d.max() - d) / max(1e-9, d.max() - d.min()), 0, 1) ** 1.2
    col = col * (1 - 0.35 * far[:, None]) + np.array([0.55, 0.62, 0.72]) * 0.35 * far[:, None] * 0.6
    img = np.zeros((S * S, 4))
    if bg is not None:
        img[:, :3] = bg
        img[:, 3] = 1
    img[np.nonzero(vis)[0], :3] = np.clip(col, 0, 1)
    img[np.nonzero(vis)[0], 3] = 1
    img = img.reshape(S, S, 4)
    # fill single-pixel holes from the neighbours, then average 2 x 2 down
    holes = img[:, :, 3] == 0
    cov = (~holes).astype(np.float64)
    for _ in range(2):
        hole = cov == 0
        colsum = sum(np.roll(img[:, :, :3] * cov[:, :, None], s, a) for s in (1, -1) for a in (0, 1))
        cnt = sum(np.roll(cov, s, a) for s in (1, -1) for a in (0, 1))
        fill = hole & (cnt >= 3)
        img[fill, :3] = colsum[fill] / cnt[fill, None]
        img[fill, 3] = 1
        cov[fill] = 1
    img = img.reshape(size, 2, size, 2, 4).mean(axis=(1, 3))
    # premultiplied colour back to straight colour
    a = img[:, :, 3:4]
    img[:, :, :3] = np.where(a > 0, img[:, :, :3] / np.maximum(a, 1e-9), 0) if bg is None else img[:, :, :3]
    return img


def save_png(path, img):
    h, w, c = img.shape
    data = (np.clip(img, 0, 1) * 255 + 0.5).astype(np.uint8)
    raw = b"".join(b"\x00" + data[y].tobytes() for y in range(h))
    ct = 6 if c == 4 else 2

    def chunk(t, d):
        return struct.pack(">I", len(d)) + t + d + struct.pack(">I", zlib.crc32(t + d))
    with open(path, "wb") as f:
        f.write(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, ct, 0, 0, 0))
                + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))


# ---------------------------------------------------------------------------------------------------------- the work

ELL, NU, AMP = 0.14, 1.5, 0.05
SHADOW_BIAS = 0.05
LIGHT = (-0.55, -0.6, 0.75)            # in camera space: from the upper left, a little in front
PITCH = {"square": 0.62, "disc": 0.62, "ring": 0.62, "dish": 0.7}
SCALE = {"square": 0.62, "disc": 0.86, "ring": 0.86, "dish": 0.86, "sphere": 0.9, "egg": 0.84, "cylinder": 0.92,
         "torus": 0.92}


def surfaces(detail=1.0):
    """The eight shapes; detail < 1 takes fewer points, for the small pictures of the animation."""
    height = rough_space(ELL, NU)
    out = {}
    for name, fn in SHAPES:
        P, N, h = displaced(fn, height, AMP, wrap=WRAP.get(name, (False, False)), detail=detail)
        P[:, 2] -= (P[:, 2].max() + P[:, 2].min()) / 2       # the middle of the shape at the middle of the picture
        out[name] = P, N, h
    return out


def pictures(size=360):
    os.makedirs(OUT, exist_ok=True)
    for name, (P, N, h) in surfaces().items():
        img = render(P, N, h, size, yaw=-0.6, pitch=PITCH.get(name, 0.38), scale=SCALE[name], light_cam=LIGHT, closed=name in CLOSED)
        path = os.path.join(OUT, f"shape-{name}.png")
        save_png(path, img)
        print(path, f"h from {h.min():.2f} to {h.max():.2f}")


def sizes(widths=(96, 192, 384, 768, 1152)):
    """The sphere at several sizes, each drawn at its own size (not scaled), with as many points as it needs."""
    os.makedirs(OUT, exist_ok=True)
    height = rough_space(ELL, NU)
    for w in widths:
        P, N, h = displaced(sphere, height, AMP, wrap=WRAP["sphere"], detail=max(w / 360, 0.4))
        img = render(P, N, h, w, yaw=-0.6, pitch=PITCH.get("sphere", 0.38), scale=SCALE["sphere"], light_cam=LIGHT,
                     closed=True)
        path = os.path.join(OUT, f"sphere-{w}.png")
        save_png(path, img)
        print(path, os.path.getsize(path), "bytes")


def turn(folder, frames, cell=240):
    """Frames of the eight shapes turning under a fixed light, on the light and the dark background of the site:
    <folder>/light/f0000.png ... and <folder>/dark/f0000.png ..."""
    skins = {"light": np.array((0xfb, 0xfc, 0xfe)) / 255, "dark": np.array((0x14, 0x18, 0x1f)) / 255}
    for skin in skins:
        os.makedirs(os.path.join(folder, skin), exist_ok=True)
    surf = surfaces(detail=cell / 360 * 0.8)
    names = [n for n, _ in SHAPES]
    for f in range(frames):
        yaw = -0.6 + 2 * np.pi * f / frames
        frame = np.zeros((2 * cell, 4 * cell, 4))
        for i, name in enumerate(names):
            P, N, h = surf[name]
            img = render(P, N, h, cell, yaw=yaw, pitch=PITCH.get(name, 0.38), scale=SCALE[name], light_cam=LIGHT,
                         closed=name in CLOSED)
            r, c = divmod(i, 4)
            frame[r * cell:(r + 1) * cell, c * cell:(c + 1) * cell] = img
        a = frame[:, :, 3:4]
        for skin, bg in skins.items():
            save_png(os.path.join(folder, skin, f"f{f:04d}.png"), frame[:, :, :3] * a + bg * (1 - a))
        print(f, end=" ", flush=True)
    print()


if __name__ == "__main__":
    if not os.path.isdir("site"):
        raise SystemExit("run from the repository root")
    if sys.argv[1] == "pictures":
        pictures()
    elif sys.argv[1] == "sizes":
        sizes()
    else:
        turn(sys.argv[2], int(sys.argv[3]))
