#!/usr/bin/env python3
"""
build_epic_textures.py
======================
Procedural, UV-layout-aware texture painter for the Sushi RPG custom mobs.

The painter does not invent a new atlas: every box below mirrors the exact
`texOffs(...)`, width, height and depth used by the matching Java model.  That
keeps the texture sheets locked to the geometry while adding the layered,
clustered shading of high-end Minecraft RPG mob packs:

  * four-to-six tone material ramps instead of flat fills
  * top/front/side/bottom face lighting derived from the model face normal
  * clustered grime, fur strokes, scale lattices, cloth weave and metal brushing
  * hand-placed decals (soul-fire eyes, war paint, rivets, stitches, runes,
    venom, blood, scars, gem cores, etc.)
  * clean transparent padding between UV islands

Run:
    python build_epic_textures.py

Outputs all 11 entity textures into assets/sushirpg/textures/entity/.
"""

import math
import os
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "assets", "sushirpg", "textures", "entity")
os.makedirs(OUT, exist_ok=True)

FACES = ("top", "bottom", "right", "front", "left", "back")
FACE_LIGHT = {
    "top": 1.16,
    "front": 1.00,
    "right": 0.91,
    "left": 0.88,
    "back": 0.80,
    "bottom": 0.66,
}


# ─────────────────────────────────────────────────────────────────────────────
# Colour helpers
# ─────────────────────────────────────────────────────────────────────────────
def clamp8(v):
    return 0 if v < 0 else (255 if v > 255 else int(v))


def shade(col, k):
    r, g, b, a = col
    return (clamp8(r * k), clamp8(g * k), clamp8(b * k), a)


def blend(c1, c2, t):
    return tuple(clamp8(c1[i] + (c2[i] - c1[i]) * t) for i in range(4))


def H(seed, x, y):
    """Deterministic 0..1 hash for clustered pixel noise."""
    n = (x * 374761393 + y * 668265263 + seed * 1442695041) & 0xFFFFFFFF
    n = (n ^ (n >> 13)) * 1274126177 & 0xFFFFFFFF
    return ((n ^ (n >> 16)) & 0xFFFFFFFF) / 4294967295.0


# ─────────────────────────────────────────────────────────────────────────────
# Palette ramps (dark -> light)
# ─────────────────────────────────────────────────────────────────────────────
P = {
    "goblin_skin":     [(38, 58, 22, 255), (55, 82, 30, 255), (76, 112, 42, 255), (100, 144, 58, 255), (130, 172, 78, 255)],
    "goblin_skin_dk":  [(28, 44, 16, 255), (40, 62, 24, 255), (54, 80, 32, 255), (72, 102, 42, 255), (92, 124, 54, 255)],
    "goblin_leather":  [(38, 22, 12, 255), (58, 35, 18, 255), (82, 51, 27, 255), (108, 71, 38, 255), (138, 94, 54, 255)],
    "goblin_cloth":    [(64, 12, 12, 255), (96, 20, 17, 255), (132, 30, 23, 255), (166, 44, 32, 255), (198, 66, 46, 255)],
    "iron":            [(26, 30, 36, 255), (45, 51, 59, 255), (68, 76, 86, 255), (96, 106, 118, 255), (136, 148, 160, 255)],
    "steel":           [(42, 47, 54, 255), (68, 75, 84, 255), (100, 109, 120, 255), (144, 155, 168, 255), (200, 212, 225, 255)],
    "bronze":          [(80, 49, 18, 255), (118, 76, 28, 255), (158, 108, 42, 255), (200, 148, 66, 255), (238, 194, 110, 255)],
    "bone":            [(128, 119, 102, 255), (164, 155, 135, 255), (198, 190, 170, 255), (226, 219, 199, 255), (248, 243, 227, 255)],
    "ivory":           [(166, 158, 132, 255), (200, 192, 164, 255), (228, 221, 194, 255), (246, 240, 216, 255), (255, 253, 240, 255)],
    "rat_fur":         [(38, 28, 22, 255), (56, 42, 32, 255), (78, 59, 44, 255), (102, 80, 60, 255), (132, 108, 84, 255)],
    "rat_belly":       [(92, 72, 58, 255), (118, 96, 76, 255), (146, 122, 98, 255), (176, 152, 124, 255)],
    "pink":            [(130, 66, 72, 255), (170, 94, 100, 255), (206, 128, 132, 255), (234, 164, 166, 255), (252, 200, 200, 255)],
    "snake_scale":     [(18, 52, 18, 255), (30, 78, 26, 255), (46, 108, 36, 255), (68, 142, 48, 255), (100, 178, 66, 255)],
    "snake_dark":      [(12, 36, 12, 255), (20, 52, 17, 255), (30, 72, 24, 255), (44, 96, 32, 255)],
    "snake_belly":     [(118, 128, 70, 255), (148, 158, 94, 255), (180, 190, 122, 255), (212, 220, 154, 255)],
    "slime_green":     [(20, 105, 38, 255), (32, 154, 54, 255), (54, 198, 78, 255), (104, 238, 120, 255), (172, 255, 186, 255)],
    "slime_red":       [(120, 14, 14, 255), (172, 26, 24, 255), (218, 48, 42, 255), (250, 105, 94, 255), (255, 172, 162, 255)],
    "slime_blue":      [(16, 66, 146, 255), (26, 108, 202, 255), (48, 156, 238, 255), (102, 210, 255, 255), (174, 242, 255, 255)],
    "slime_core_g":    [(24, 84, 26, 255), (56, 142, 38, 255), (122, 204, 62, 255), (208, 246, 118, 255), (255, 255, 196, 255)],
    "slime_core_r":    [(92, 10, 10, 255), (156, 28, 18, 255), (224, 82, 34, 255), (255, 164, 68, 255), (255, 240, 170, 255)],
    "slime_core_b":    [(12, 42, 112, 255), (28, 82, 186, 255), (70, 150, 246, 255), (146, 220, 255, 255), (236, 255, 255, 255)],
    "wolf_fur":        [(30, 33, 39, 255), (48, 52, 60, 255), (70, 75, 84, 255), (96, 102, 114, 255), (130, 138, 150, 255), (172, 180, 190, 255)],
    "wolf_belly":      [(92, 95, 102, 255), (120, 124, 132, 255), (150, 155, 164, 255), (184, 190, 198, 255)],
    "bandit_cloth":    [(22, 24, 30, 255), (36, 39, 48, 255), (52, 56, 68, 255), (74, 79, 94, 255), (102, 108, 126, 255)],
    "bandit_leather":  [(44, 28, 16, 255), (66, 43, 24, 255), (92, 61, 34, 255), (120, 84, 48, 255), (152, 112, 70, 255)],
    "bandit_skin":     [(112, 76, 50, 255), (144, 102, 68, 255), (176, 132, 92, 255), (204, 164, 120, 255), (230, 194, 154, 255)],
    "zombie_skin":     [(40, 58, 34, 255), (56, 78, 46, 255), (74, 102, 60, 255), (96, 128, 78, 255), (122, 158, 98, 255)],
    "zombie_rot":      [(46, 34, 24, 255), (64, 48, 34, 255), (86, 66, 48, 255), (112, 88, 66, 255)],
    "zombie_cloth":    [(28, 31, 40, 255), (42, 47, 58, 255), (60, 66, 80, 255), (82, 90, 108, 255)],
    "blood":           [(58, 8, 8, 255), (88, 12, 10, 255), (124, 20, 14, 255), (162, 32, 22, 255), (198, 52, 34, 255)],
    "spider_chitin":   [(18, 14, 20, 255), (32, 26, 34, 255), (50, 42, 52, 255), (74, 62, 76, 255), (104, 88, 108, 255)],
    "spider_crimson":  [(74, 10, 20, 255), (110, 16, 28, 255), (150, 26, 38, 255), (190, 44, 52, 255), (224, 76, 72, 255)],
    "wood":            [(44, 29, 18, 255), (66, 45, 26, 255), (92, 64, 36, 255), (120, 88, 50, 255), (152, 116, 70, 255)],
    "soul":            [(18, 104, 126, 255), (34, 168, 192, 255), (72, 226, 240, 255), (148, 252, 255, 255), (224, 255, 255, 255)],
    "venom":           [(44, 118, 20, 255), (78, 170, 30, 255), (126, 220, 52, 255), (188, 252, 92, 255)],
}


# ─────────────────────────────────────────────────────────────────────────────
# Texture canvas
# ─────────────────────────────────────────────────────────────────────────────
class Tex:
    def __init__(self, w, h, seed=1):
        self.w, self.h = w, h
        self.seed = seed
        self.img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
        self.px = self.img.load()

    def set(self, x, y, col):
        if 0 <= x < self.w and 0 <= y < self.h and col is not None:
            self.px[x, y] = col

    def get(self, x, y):
        if 0 <= x < self.w and 0 <= y < self.h:
            return self.px[x, y]
        return (0, 0, 0, 0)

    def rect(self, x0, y0, w, h, col):
        for y in range(int(y0), int(y0 + h)):
            for x in range(int(x0), int(x0 + w)):
                self.set(x, y, col)

    def line(self, x0, y0, x1, y1, col):
        x0, y0, x1, y1 = int(x0), int(y0), int(x1), int(y1)
        dx, dy = abs(x1 - x0), -abs(y1 - y0)
        sx = 1 if x0 < x1 else -1
        sy = 1 if y0 < y1 else -1
        err = dx + dy
        while True:
            self.set(x0, y0, col)
            if x0 == x1 and y0 == y1:
                break
            e2 = 2 * err
            if e2 >= dy:
                err += dy
                x0 += sx
            if e2 <= dx:
                err += dx
                y0 += sy

    def outline(self, x0, y0, w, h, col, inset=0):
        x0, y0, w, h = int(x0 + inset), int(y0 + inset), int(w - 2 * inset), int(h - 2 * inset)
        if w <= 0 or h <= 0:
            return
        self.line(x0, y0, x0 + w - 1, y0, col)
        self.line(x0, y0 + h - 1, x0 + w - 1, y0 + h - 1, col)
        self.line(x0, y0, x0, y0 + h - 1, col)
        self.line(x0 + w - 1, y0, x0 + w - 1, y0 + h - 1, col)

    def face_rect(self, u, v, w, h, d, face):
        if face == "top":
            return (u + d, v, w, d)
        if face == "bottom":
            return (u + d + w, v, w, d)
        if face == "right":
            return (u, v + d, d, h)
        if face == "front":
            return (u + d, v + d, w, h)
        if face == "left":
            return (u + d + w, v + d, d, h)
        return (u + d + w + d, v + d, w, h)

    def face(self, u, v, w, h, d, face):
        x, y, fw, fh = self.face_rect(u, v, w, h, d, face)
        return int(round(x)), int(round(y)), max(1, int(round(fw))), max(1, int(round(fh)))

    def save(self, name, bleed_passes=2):
        """Save with an opaque padding bleed so fractional UV edges never
        sample transparent texels."""
        img = self.img
        if bleed_passes:
            for _ in range(bleed_passes):
                src = img.load()
                dst = img.copy()
                dpx = dst.load()
                w, h = img.size
                for y in range(h):
                    for x in range(w):
                        if src[x, y][3] != 0:
                            continue
                        acc_r = acc_g = acc_b = 0
                        n = 0
                        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                            nx, ny = x + dx, y + dy
                            if 0 <= nx < w and 0 <= ny < h:
                                col = src[nx, ny]
                                if col[3] != 0:
                                    acc_r += col[0]
                                    acc_g += col[1]
                                    acc_b += col[2]
                                    n += 1
                        if n:
                            dpx[x, y] = (acc_r // n, acc_g // n, acc_b // n, 255)
                img = dst
            self.img = img
            self.px = img.load()
        img.save(os.path.join(OUT, name))


# ─────────────────────────────────────────────────────────────────────────────
# Material painter
# ─────────────────────────────────────────────────────────────────────────────
def _pick(pal, idx):
    return pal[max(0, min(len(pal) - 1, idx))]


def paint_face(t, rect, pal, style, face, seed, vein=None):
    """Paint one UV face with a clustered material ramp."""
    if isinstance(pal[0], int):
        pal = [pal]
    x, y, w, h = rect
    if w <= 0 or h <= 0:
        return
    light = FACE_LIGHT[face]
    seed = (seed * 131 + x * 17 + y * 31) & 0x7FFFFFFF
    ncol = len(pal)

    for yy in range(h):
        for xx in range(w):
            gx, gy = x + xx, y + yy
            n = H(seed, gx, gy)
            cn = H(seed + 13, gx // 3, gy // 3)
            fin = H(seed + 29, gx, gy)
            idx = ncol // 2

            if style == "skin":
                if cn < 0.22:
                    idx = max(0, idx - 1)
                elif cn > 0.80:
                    idx = min(ncol - 1, idx + 1)
                if fin < 0.075:
                    idx = max(0, idx - 1)
                elif fin > 0.955:
                    idx = min(ncol - 1, idx + 1)
                # pores and old scars
                if H(seed + 41, (gx // 2), gy) < 0.035:
                    idx = max(0, idx - 1)
            elif style == "fur":
                if (gx + gy * 2) % 7 == 0 and fin < 0.55:
                    idx = max(0, idx - 1)
                if H(seed + 3, gx // 2, gy) < 0.22:
                    idx = max(0, idx - 1)
                elif H(seed + 5, gx // 2, gy) > 0.85:
                    idx = min(ncol - 1, idx + 1)
                if fin < 0.03:
                    idx = min(ncol - 1, idx + 1)
            elif style == "scale":
                row = gy // 2
                ox = (row % 2) * 2
                cx = (gx + ox) % 4
                cy = gy % 4
                if (cx == 0 or cx == 3) and (cy == 0 or cy == 3):
                    idx = max(0, idx - 2)
                elif cx == 1 and cy == 1:
                    idx = min(ncol - 1, idx + 2)
                elif cx == 2 and cy == 2:
                    idx = min(ncol - 1, idx + 1)
                if fin > 0.92:
                    idx = min(ncol - 1, idx + 1)
                elif fin < 0.08:
                    idx = max(0, idx - 1)
            elif style == "belly":
                if gy % 2 == 0:
                    idx = max(0, idx - 1)
                if fin > 0.84:
                    idx = min(ncol - 1, idx + 1)
            elif style == "cloth":
                if (gx // 2 + gy // 2) % 2 == 0:
                    idx = max(0, idx - 1)
                if H(seed + 7, gx // 4, gy) < 0.18:
                    idx = max(0, idx - 1)
                if gy % 5 == 0 and fin < 0.45:
                    idx = max(0, idx - 1)
                if fin > 0.94:
                    idx = min(ncol - 1, idx + 1)
            elif style == "leather":
                if H(seed + 11, gx // 2, gy // 2) < 0.24:
                    idx = max(0, idx - 1)
                if gy % 6 == 0 and fin < 0.5:
                    idx = max(0, idx - 1)
                if fin > 0.93:
                    idx = min(ncol - 1, idx + 1)
                # subtle grain holes
                if H(seed + 19, gx, gy // 2) < 0.035:
                    idx = max(0, idx - 2)
            elif style == "metal":
                idx = min(ncol - 1, idx + (1 if cn > 0.55 else 0))
                if gy % 4 == 0 and fin < 0.35:
                    idx = max(0, idx - 1)
                if gy % 7 == 3:
                    idx = min(ncol - 1, idx + 1)
                if fin < 0.035:
                    idx = max(0, idx - 2)
                elif fin > 0.97:
                    idx = min(ncol - 1, idx + 2)
            elif style == "bone":
                if H(seed + 23, gx // 2, gy // 3) < 0.15:
                    idx = max(0, idx - 1)
                if fin > 0.91:
                    idx = min(ncol - 1, idx + 1)
                if H(seed + 31, gx, gy) < 0.045:
                    idx = max(0, idx - 2)
                if (gx * 3 + gy * 5 + seed) % 23 == 0:
                    idx = max(0, idx - 2)
            elif style == "chitin":
                if gy % 3 == 0:
                    idx = max(0, idx - 1)
                if gy % 6 == 2:
                    idx = min(ncol - 1, idx + 1)
                if fin < 0.06:
                    idx = max(0, idx - 1)
                elif fin > 0.96:
                    idx = min(ncol - 1, idx + 2)
            elif style == "gore":
                if cn < 0.30:
                    idx = max(0, idx - 1)
                elif cn > 0.72:
                    idx = min(ncol - 1, idx + 1)
                if fin < 0.08:
                    idx = max(0, idx - 1)
            elif style == "wood":
                if gx % 3 == 0:
                    idx = max(0, idx - 1)
                if H(seed + 37, gx, gy // 3) < 0.10:
                    idx = max(0, idx - 1)
                if fin > 0.90:
                    idx = min(ncol - 1, idx + 1)
            else:  # plain
                if cn < 0.28:
                    idx = max(0, idx - 1)
                elif cn > 0.74:
                    idx = min(ncol - 1, idx + 1)

            # vertical face gradient (ambient occlusion towards the bottom)
            vy = yy / max(1, h - 1)
            k = light * (1.10 - 0.18 * vy)
            col = shade(_pick(pal, idx), k)
            t.set(gx, gy, col)

    # Edge bevel: bright top/left, dark bottom/right
    if w > 2 and h > 2:
        top = shade(_pick(pal, ncol - 1), light * 1.16)
        left = shade(_pick(pal, ncol - 2), light * 1.08)
        bot = shade(_pick(pal, 0), light * 0.82)
        right = shade(_pick(pal, 0), light * 0.88)
        for xx in range(w):
            t.set(x + xx, y, top)
            t.set(x + xx, y + h - 1, bot)
        for yy in range(h):
            t.set(x, y + yy, left)
            t.set(x + w - 1, y + yy, right)

    # style specific post passes
    if style == "metal":
        for yy in range(y + 3, y + h - 1, 4):
            for xx in range(x + 2, x + w - 1, 5):
                if H(seed + 43, xx, yy) > 0.55:
                    t.set(xx, yy, shade(_pick(pal, min(ncol - 1, 4)), light))
    elif style == "leather":
        # stitches along top and bottom
        if w >= 6:
            for xx in range(x + 2, x + w - 2, 3):
                t.set(xx, y + 1, shade(_pick(pal, 3), light * 1.12))
                t.set(xx, y + h - 2, shade(_pick(pal, 1), light * 0.9))
    elif style == "cloth":
        # little thread highlights
        for xx in range(x + 2, x + w - 1, 4):
            if H(seed + 47, xx, y) > 0.55:
                t.set(xx, y + min(2, h - 1), shade(_pick(pal, 4), light * 1.08))
    elif style == "bone":
        # pale end grain on top
        if face == "top" and w > 3:
            for xx in range(x + 2, x + w - 1, 3):
                t.set(xx, y + 1, _pick(pal, 4))
    elif style == "skin" and vein:
        # battle scarring / war paint veins
        for i in range(max(1, w // 3)):
            xx = x + 2 + int(H(seed + 61, i, 0) * max(1, w - 4))
            yy = y + 2 + int(H(seed + 67, i, 1) * max(1, h - 4))
            col = _pick(vein, 2)
            t.set(xx, yy, col)
            if H(seed + 71, i, 2) > 0.45:
                t.set(xx + 1, yy, shade(col, 0.85))


def box(t, u, v, w, h, d, pal, style, seed, vein=None):
    for face in FACES:
        rect = t.face(u, v, w, h, d, face)
        paint_face(t, rect, pal, style, face, seed, vein)


def face_rect(t, u, v, w, h, d, face):
    return t.face(u, v, w, h, d, face)


def paint_rect(t, rect, pal, style, face, seed, vein=None):
    paint_face(t, rect, pal, style, face, seed, vein)


def paint_front(t, u, v, w, h, d, pal, style, seed, vein=None):
    paint_face(t, t.face(u, v, w, h, d, "front"), pal, style, "front", seed, vein)


def rivets(t, rect, cols=(-1,), rows=(1,), col=None):
    x, y, w, h = rect
    if col is None:
        col = P["bronze"][3]
    for yy in rows:
        for xx in cols:
            px = x + (xx if xx >= 0 else w + xx)
            py = y + (yy if yy >= 0 else h + yy)
            t.set(px, py, col)
            if px + 1 < x + w:
                t.set(px + 1, py, shade(col, 0.65))


def eyes(t, x, y, socket, iris, pupil, glow=None, spacing=3, w=2, h=2):
    """Two compact eyes: dark socket ring, coloured iris, one pupil pixel."""
    for ex in (x, x + spacing):
        for yy in range(h):
            for xx in range(w):
                t.set(ex + xx, y + yy, socket)
        if w >= 2 and h >= 2:
            for yy in range(h):
                for xx in range(w):
                    t.set(ex + xx, y + yy, iris)
            t.set(ex + w - 1, y + h - 1, pupil)
        else:
            t.set(ex, y, iris)
        if glow:
            t.set(ex, y - 1, glow)


def big_eyes(t, x, y, socket, iris, pupil, glow=None, spacing=4):
    """Large heroic/RPG eyes: 3x3 socket, 2x2 iris, 1x2 pupil."""
    for ex in (x, x + spacing):
        t.rect(ex - 1, y, 3, 3, socket)
        t.rect(ex, y + 1, 2, 2, iris)
        t.rect(ex, y + 1, 1, 2, pupil)
        if glow:
            t.set(ex, y + 1, glow)


def teeth(t, x, y, w, col):
    for xx in range(x, x + w, 2):
        t.set(xx, y, col)
        t.set(xx, y + 1, shade(col, 0.8))


# ─────────────────────────────────────────────────────────────────────────────
# 1. GOBLIN RAIDER (64x64)
# ─────────────────────────────────────────────────────────────────────────────
def gen_goblin():
    t = Tex(64, 64, 11)

    # Torso: ragged leather with crimson tabard
    box(t, 0, 16, 8, 10, 5, P["goblin_leather"], "leather", 101)
    fx, fy, fw, fh = t.face(0, 16, 8, 10, 5, "front")
    paint_face(t, (fx, fy, fw, fh), P["goblin_cloth"], "cloth", "front", 103)
    # belt + buckle
    t.rect(fx + 1, fy + 6, 6, 1, P["goblin_leather"][0])
    t.rect(fx + 3, fy + 6, 2, 1, P["bronze"][3])
    t.set(fx + 3, fy + 6, P["bronze"][4])
    # harness straps
    t.line(fx + 1, fy + 1, fx + 5, fy + 5, P["goblin_leather"][0])
    t.line(fx + 6, fy + 1, fx + 2, fy + 5, P["goblin_leather"][0])
    # emblems
    t.set(fx + 4, fy + 3, P["bronze"][2])
    t.set(fx + 3, fy + 4, P["bronze"][2])
    t.set(fx + 5, fy + 4, P["bronze"][2])
    # ragged hem
    for xx in range(fw):
        if H(104, xx, 0) > 0.55:
            t.set(fx + xx, fy + fh - 1, P["goblin_cloth"][0])
    # back strap + stitches
    bx, by, bw, bh = t.face(0, 16, 8, 10, 5, "back")
    t.rect(bx + 1, by + 2, bw - 2, 1, P["goblin_leather"][0])

    # Head + 3D features
    box(t, 0, 0, 8, 8, 8, P["goblin_skin"], "skin", 111)
    hx, hy, hw, hh = t.face(0, 0, 8, 8, 8, "front")
    # deep eye sockets, yellow eyes, heavy brow shadow
    t.rect(hx + 1, hy, hw - 2, 1, P["goblin_skin_dk"][0])
    big_eyes(t, hx + 2, hy + 1, (20, 14, 8, 255), (246, 198, 28, 255), (24, 8, 8, 255),
             (255, 242, 122, 255), spacing=4)
    # red war paint slash across the right cheek
    t.line(hx + 6, hy + 1, hx + 7, hy + 3, P["goblin_cloth"][2])
    t.line(hx + 5, hy + 2, hx + 6, hy + 4, P["goblin_cloth"][1])
    # mouth line and underbite
    t.line(hx + 2, hy + 6, hx + 5, hy + 6, (26, 16, 12, 255))
    t.set(hx + 2, hy + 5, P["ivory"][3])
    t.set(hx + 5, hy + 5, P["ivory"][3])
    # cheek scars
    t.set(hx + 1, hy + 5, P["goblin_skin_dk"][1])
    t.set(hx + 6, hy + 5, P["goblin_skin_dk"][1])

    # brow ridge, jaw, nose, tusks, ears
    box(t, 0, 57, 8, 1.5, 1.5, P["goblin_skin_dk"], "skin", 113)
    box(t, 32, 0, 6, 2, 2.5, P["goblin_skin"], "skin", 115)
    box(t, 32, 5, 2, 4, 2.5, P["goblin_skin"], "skin", 117)
    box(t, 42, 5, 1, 2.2, 1, P["ivory"], "bone", 119)
    box(t, 52, 0, 5, 3, 1, P["goblin_skin"], "skin", 121)
    box(t, 52, 4, 5, 3, 1, P["goblin_skin"], "skin", 123)
    # ear inner folds
    for u, v in ((52, 0), (52, 4)):
        ex, ey, ew, eh = t.face(u, v, 5, 3, 1, "front")
        t.rect(ex + 2, ey + 1, max(1, ew - 4), 1, P["pink"][2])

    # Arms
    for u in (26, 38):
        box(t, u, 16, 3, 11, 3, P["goblin_skin"], "skin", 131 + u)
        ax, ay, aw, ah = t.face(u, 16, 3, 11, 3, "front")
        # leather bracer with iron stud
        t.rect(ax, ay + 7, aw, 3, P["goblin_leather"][1])
        t.rect(ax, ay + 8, aw, 1, P["goblin_leather"][0])
        t.set(ax + 1, ay + 8, P["iron"][3])
        # clawed knuckles
        t.set(ax, ay + ah - 1, P["goblin_skin_dk"][0])
        t.set(ax + aw - 1, ay + ah - 1, P["goblin_skin_dk"][0])

    # Pauldrons: layered iron with bronze trim
    for u, seed in ((0, 141), (20, 143)):
        box(t, u, 48, 5, 3.5, 5, P["iron"], "metal", seed)
        for f in ("top", "front", "back"):
            rx, ry, rw, rh = t.face(u, 48, 5, 3.5, 5, f)
            t.rect(rx, ry, rw, 1, P["bronze"][2])
            rivets(t, (rx, ry, rw, rh), cols=(1, rw - 3), rows=(max(1, rh - 2),))
        # scratch
        t.line(u + 2, 50, u + 8, 53, P["iron"][0])

    # Cleaver
    box(t, 58, 24, 2, 2, 1, P["bronze"], "metal", 151)
    box(t, 54, 16, 1, 1, 4, P["goblin_leather"], "leather", 153)
    box(t, 50, 24, 2.5, 2.5, 1, P["iron"], "metal", 155)
    box(t, 36, 32, 1, 5.5, 7, P["steel"], "metal", 157)
    box(t, 52, 32, 1, 7.5, 2, P["steel"], "metal", 159)
    # bright cutting edge and blood on the cleaver
    for f, u, v, w, h, d in (("right", 36, 32, 1, 5.5, 7), ("right", 52, 32, 1, 7.5, 2)):
        ex, ey, ew, eh = t.face(u, v, w, h, d, f)
        for yy in range(eh):
            t.set(ex + ew - 1, ey + yy, P["steel"][4])
            if H(161, yy, 0) > 0.65:
                t.set(ex + ew - 2, ey + yy, P["steel"][3])
        for i in range(3):
            yy = ey + 2 + i * 2
            t.set(ex, yy, P["blood"][2])
            t.set(ex + 1, yy, P["blood"][1])
            t.set(ex, yy + 1, P["blood"][3])

    # Legs: dark leather trousers and iron knee guards
    for u, seed in ((0, 171), (16, 173)):
        box(t, u, 32, 4, 10, 4, P["goblin_leather"], "leather", seed)
        lx, ly, lw, lh = t.face(u, 32, 4, 10, 4, "front")
        # wrapped shin bindings
        t.rect(lx, ly + 5, lw, 4, P["goblin_leather"][0])
        for yy in (6, 8):
            t.rect(lx, ly + yy, lw, 1, P["goblin_leather"][2])
        # iron toe cap
        t.rect(lx, ly + lh - 1, lw, 1, P["iron"][2])
    # iron knee guard: paint the whole box, then add the bronze top trim
    box(t, 40, 48, 3, 2.5, 1, P["iron"], "metal", 175)
    kx, ky, kw, kh = t.face(40, 48, 3, 2.5, 1, "front")
    t.rect(kx, ky, kw, 1, P["bronze"][2])
    t.set(kx, ky + 1, P["bronze"][3])
    t.set(kx + kw - 1, ky + 1, P["bronze"][3])

    t.save("goblin.png")
    print("goblin.png")


# ─────────────────────────────────────────────────────────────────────────────
# 2. CAVE RAT (48x32)
# ─────────────────────────────────────────────────────────────────────────────
def gen_rat():
    t = Tex(48, 32, 21)

    box(t, 0, 0, 6, 5.5, 5.5, P["rat_fur"], "fur", 201)
    box(t, 24, 0, 5, 4.5, 5, P["rat_fur"], "fur", 203)
    # lighter belly on the underside
    for u, v, w, h, d in ((0, 0, 6, 5.5, 5.5), (24, 0, 5, 4.5, 5)):
        bx, by, bw, bh = t.face(u, v, w, h, d, "bottom")
        paint_face(t, (bx, by, bw, bh), P["rat_belly"], "belly", "bottom", 205)
        fx, fy, fw, fh = t.face(u, v, w, h, d, "front")
        t.rect(fx, fy + fh - 1, fw, 1, P["rat_belly"][1])

    # head, snout, jaw
    box(t, 0, 12, 4, 3.5, 4, P["rat_fur"], "fur", 211)
    box(t, 16, 12, 3, 2, 3, P["rat_fur"], "fur", 213)
    box(t, 28, 12, 2, 1, 2.5, (46, 30, 28, 255), "plain", 215)
    hx, hy, hw, hh = t.face(0, 12, 4, 3.5, 4, "front")
    # red cave-rat eyes
    eyes(t, hx, hy + 1, (22, 10, 10, 255), (230, 34, 30, 255), (255, 130, 120, 255), None, spacing=2, w=1, h=1)
    t.set(hx + 1, hy + 2, (255, 190, 180, 255))
    t.set(hx + 3, hy + 2, (255, 190, 180, 255))
    # whisker pores
    for xx in (hx, hx + hw - 1):
        t.set(xx, hy + hh - 1, P["pink"][1])
    # snout nose
    sx, sy, sw, sh = t.face(16, 12, 3, 2, 3, "front")
    t.rect(sx + 1, sy, 1, 1, P["pink"][4])
    t.set(sx, sy, P["pink"][2])
    t.set(sx + 2, sy, P["pink"][2])

    # ears: full fur box, then pink inner membrane on both faces
    box(t, 28, 16, 3, 3, 1, P["rat_fur"], "fur", 221)
    for f in ("front", "back"):
        ex, ey, ew, eh = t.face(28, 16, 3, 3, 1, f)
        t.rect(ex + 1, ey + 1, max(1, ew - 2), 2, P["pink"][2])
        t.set(ex + 1, ey + 1, P["pink"][3])
        t.set(ex + 1, ey + 2, P["pink"][1])

    # articulated tail: fleshy pink with rings
    for u, v, w, h, d, seed in ((0, 20, 1, 1, 4.5, 231), (12, 20, 1, 1, 4.5, 233), (24, 20, 1, 1, 3.5, 235)):
        box(t, u, v, w, h, d, P["pink"], "plain", seed)
        for f in ("top", "front", "back", "right", "left"):
            rx, ry, rw, rh = t.face(u, v, w, h, d, f)
            for yy in range(ry + 1, ry + rh, 2):
                for xx in range(rx, rx + rw):
                    t.set(xx, yy, P["pink"][1])
        # pale tip
        tipx, tipy, tipw, tiph = t.face(u, v, w, h, d, "top")
        t.rect(tipx + tipw - 1, tipy, 1, min(2, tiph), P["pink"][4])

    # front paws: full pink box with darker toe tips
    box(t, 16, 26, 2, 4, 2, P["pink"], "plain", 241)
    bx, by, bw, bh = t.face(16, 26, 2, 4, 2, "front")
    for xx in range(bx, bx + bw):
        t.set(xx, by + bh - 1, P["pink"][0])
    t.rect(bx, by + bh - 1, bw, 1, P["pink"][1])
    for f in ("top", "bottom", "right", "left"):
        ux, uy, uw, uh = t.face(16, 26, 2, 4, 2, f)
        t.rect(ux, uy + uh - 1, uw, 1, P["pink"][1])

    for u, seed in ((38, 251),):
        box(t, u, 20, 2, 4, 3, P["rat_fur"], "fur", seed)
        lx, ly, lw, lh = t.face(u, 20, 2, 4, 3, "front")
        t.rect(lx, ly + lh - 1, lw, 1, P["pink"][1])
    # rear paws: full pink box
    box(t, 0, 26, 2, 1.5, 4, P["pink"], "plain", 253)
    for f in ("front", "back"):
        fx, fy, fw, fh = t.face(0, 26, 2, 1.5, 4, f)
        t.rect(fx, fy + fh - 1, fw, 1, P["pink"][0])

    # scars across the rump
    bx, by, bw, bh = t.face(0, 0, 6, 5.5, 5.5, "top")
    t.line(bx + 1, by + 2, bx + 4, by + 3, (120, 100, 82, 255))
    t.line(bx + 2, by + 3, bx + 5, by + 4, (96, 78, 64, 255))

    t.save("rat.png")
    print("rat.png")


# ─────────────────────────────────────────────────────────────────────────────
# 3. FOREST VIPER / SNAKE (48x32)
# ─────────────────────────────────────────────────────────────────────────────
def gen_snake():
    t = Tex(48, 32, 31)

    # neck + hood
    box(t, 0, 0, 5, 7, 4, P["snake_scale"], "scale", 301)
    box(t, 36, 0, 2.5, 6, 1, P["snake_scale"], "scale", 303)
    # hood flap inner membrane (front/back faces of the two flaps)
    for f in ("front", "back"):
        rx, ry, rw, rh = t.face(36, 0, 2.5, 6, 1, f)
        for yy in range(ry + 1, ry + rh - 1):
            t.set(rx, yy, P["snake_dark"][2])
            t.set(rx + rw - 1, yy, P["snake_dark"][1])
    # neck belly
    for f in ("bottom", "front"):
        rx, ry, rw, rh = t.face(0, 0, 5, 7, 4, f)
        t.rect(rx + 1, ry + 1, max(1, rw - 2), max(1, rh - 2), P["snake_belly"][2])

    # head, jaw, fangs, tongue
    box(t, 18, 0, 4, 2.5, 5, P["snake_scale"], "scale", 311)
    box(t, 30, 25, 3, 1, 4.5, P["snake_belly"], "belly", 313)
    box(t, 44, 0, 0.5, 1.2, 0.5, P["ivory"], "bone", 315)
    box(t, 0, 11, 2, 0, 3, P["blood"], "plain", 317)

    hx, hy, hw, hh = t.face(18, 0, 4, 2.5, 5, "front")
    # yellow serpent eyes with vertical slit pupils
    for ex in (hx, hx + 2):
        t.rect(ex, hy, 2, 2, (36, 24, 8, 255))
        t.set(ex, hy, (244, 208, 42, 255))
        t.set(ex + 1, hy, (250, 228, 90, 255))
        t.set(ex, hy + 1, (190, 145, 20, 255))
        t.set(ex + 1, hy + 1, (24, 16, 8, 255))
    # nostril pits and brow scales
    t.set(hx + 1, hy + 2, P["snake_dark"][0])
    t.set(hx + 2, hy + 2, P["snake_dark"][0])
    t.line(hx, hy, hx + 3, hy, P["snake_dark"][1])
    # jaw interior
    jx, jy, jw, jh = t.face(30, 25, 3, 1, 4.5, "front")
    t.rect(jx, jy, jw, jh, (110, 50, 54, 255))
    t.set(jx + 1, jy, P["pink"][3])
    # tongue flick
    tx, ty, tw, th = t.face(0, 11, 2, 1, 3, "front")
    t.rect(tx, ty, tw, 1, P["blood"][3])

    # body segments with dorsal diamond pattern
    body_boxes = ((0, 15, 5, 4, 6, 321), (22, 15, 4, 3, 6, 323), (0, 24, 3, 2, 5, 325), (16, 25, 2, 2, 5, 327))
    for i, (u, v, w, h, d, seed) in enumerate(body_boxes):
        box(t, u, v, w, h, d, P["snake_scale"], "scale", seed)
        # lighter belly scale plates
        for f in ("bottom", "front"):
            bx, by, bw, bh = t.face(u, v, w, h, d, f)
            t.rect(bx, by, bw, bh, P["snake_belly"][1])
            for yy in range(by, by + bh, 2):
                t.rect(bx, yy, bw, 1, P["snake_belly"][2])
        # dark dorsal diamonds on top
        dx, dy, dw, dh = t.face(u, v, w, h, d, "top")
        if dw >= 3 and dh >= 2:
            cx = dx + dw // 2
            for step in range(min(dh // 2, 3)):
                for xx in range(max(dx, cx - step), min(dx + dw, cx + step + 1)):
                    t.set(xx, dy + step, P["snake_dark"][1])
                for xx in range(max(dx, cx - step), min(dx + dw, cx + step + 1)):
                    t.set(xx, dy + dh - 1 - step, P["snake_dark"][0])
        # side blotches
        for f in ("left", "right"):
            sx, sy, sw, sh = t.face(u, v, w, h, d, f)
            for yy in range(sy + 1, sy + sh - 1, 2):
                t.set(sx + (1 if f == "left" else sw - 2), yy, P["snake_dark"][1])

    t.save("snake.png")
    print("snake.png")


# ─────────────────────────────────────────────────────────────────────────────
# 4. SLIMES (64x48, three variants)
# ─────────────────────────────────────────────────────────────────────────────
def gen_slime_variant(filename, body_pal, core_pal, seed, face_tint):
    t = Tex(64, 48, seed)
    boxes = ((0, 0, 12, 6, 12), (0, 18, 10, 3, 10), (0, 31, 7, 2, 7), (0, 40, 3, 2, 3), (12, 40, 1, 1, 1))
    # jelly body: owner paints each face with its own gradient
    for bi, (u, v, w, h, d) in enumerate(boxes):
        for f in FACES:
            x, y, fw, fh = t.face(u, v, w, h, d, f)
            base_light = 1.18 if f == "top" else (0.72 if f in ("bottom", "back") else 1.0)
            for yy in range(fh):
                vy = yy / max(1, fh - 1)
                for xx in range(fw):
                    n = H(seed + bi * 17, x + xx, y + yy)
                    cn = H(seed + 41, (x + xx) // 3, (y + yy) // 3)
                    idx = 2
                    if bi == 2 or bi == 3:
                        idx = 3
                    if vy < 0.28:
                        idx = min(4, idx + 1)
                    elif vy > 0.78:
                        idx = max(0, idx - 1)
                    if cn < 0.20:
                        idx = max(0, idx - 1)
                    elif cn > 0.82:
                        idx = min(4, idx + 1)
                    if n > 0.965:
                        idx = min(4, idx + 1)
                    k = base_light * (1.10 - 0.20 * vy)
                    t.set(x + xx, y + yy, shade(body_pal[idx], k))
            # glossy top edge
            if f in ("top", "front", "right", "left"):
                for xx in range(1, max(1, fw - 1)):
                    if H(seed + 7, x + xx, y) > 0.35:
                        t.set(x + xx, y + min(1, fh - 1), body_pal[4])
            # big soft highlight blob on front/top
            if f in ("front", "top") and fw > 4 and fh > 2:
                hx = x + max(1, fw // 5)
                hy = y + max(1, fh // 6)
                for yy in range(2):
                    for xx in range(max(2, fw // 4)):
                        if H(seed + 11, xx, yy) > 0.2:
                            t.set(hx + xx, hy + yy, body_pal[min(4, 4 - yy)])

    # internal bubbles on all body faces
    for u, v, w, h, d in boxes[:3]:
        for f in ("front", "side"):
            if f == "side":
                faces = ("right", "left")
            else:
                faces = ("front",)
            for ff in faces:
                x, y, fw, fh = t.face(u, v, w, h, d, ff)
                for i in range(3):
                    bx = x + 2 + int(H(seed + 13 + i, 1, 0) * max(1, fw - 4))
                    by = y + 2 + int(H(seed + 17 + i, 2, 0) * max(1, fh - 4))
                    col = body_pal[4]
                    t.set(bx, by, col)
                    t.set(bx + 1, by, col)
                    t.set(bx, by + 1, shade(col, 0.8))

    # face on the base front
    fx, fy, fw, fh = t.face(0, 0, 12, 6, 12, "front")
    # eyes
    for ex in (fx + 3, fx + 7):
        t.set(ex, fy + 2, (18, 28, 28, 255))
        t.set(ex + 1, fy + 2, (18, 28, 28, 255))
        t.set(ex, fy + 3, (18, 28, 28, 255))
        t.set(ex + 1, fy + 3, (18, 28, 28, 255))
        t.set(ex + (0 if ex < fx + 5 else 1), fy + 2, (250, 250, 240, 255))
    # angry brows
    t.line(fx + 2, fy + 1, fx + 4, fy + 2, (10, 20, 18, 255))
    t.line(fx + 8, fy + 1, fx + 6, fy + 2, (10, 20, 18, 255))
    # mouth
    t.set(fx + 5, fy + 4, (18, 28, 28, 255))
    t.set(fx + 6, fy + 4, (18, 28, 28, 255))
    # blush
    for ex in (fx + 1, fx + 10):
        t.set(ex, fy + 3, face_tint)
        t.set(ex + 1, fy + 3, shade(face_tint, 0.9))
    # specular glints on the jelly dome
    for xx, yy in ((fx + 2, fy + 1), (fx + 3, fy + 1), (fx + 2, fy + 2)):
        t.set(xx, yy, (255, 255, 255, 235))

    # middle / top faces get a subtle rim
    for u, v, w, h, d in boxes[1:3]:
        for f in ("front", "right", "left"):
            x, y, fw, fh = t.face(u, v, w, h, d, f)
            for xx in range(x, x + fw):
                t.set(xx, y + fh - 1, shade(body_pal[0], 1.15))

    # core nucleus
    box(t, 40, 18, 5, 5, 5, core_pal, "plain", seed + 51)
    cx, cy, cw, ch = t.face(40, 18, 5, 5, 5, "front")
    t.rect(cx + 1, cy + 1, 3, 3, core_pal[3])
    t.rect(cx + 2, cy + 2, 1, 1, core_pal[4])
    t.set(cx, cy, core_pal[2])
    t.set(cx + 4, cy + 4, core_pal[1])

    t.save(filename)
    print(filename)


def gen_slimes():
    gen_slime_variant("green_slime.png", P["slime_green"], P["slime_core_g"], 401, (255, 150, 170, 255))
    gen_slime_variant("red_slime.png", P["slime_red"], P["slime_core_r"], 403, (255, 180, 190, 255))
    gen_slime_variant("blue_slime.png", P["slime_blue"], P["slime_core_b"], 405, (190, 170, 255, 255))


# ─────────────────────────────────────────────────────────────────────────────
# 5. SAVAGE WILD WOLF (64x48)
# ─────────────────────────────────────────────────────────────────────────────
def gen_wild_wolf():
    t = Tex(64, 48, 51)

    # mane / chest, dorsal fur, shoulder tufts
    box(t, 27, 0, 7, 7.5, 6.5, P["wolf_fur"], "fur", 501)
    box(t, 21, 14, 4, 2, 5.5, P["wolf_fur"], "fur", 503)
    box(t, 40, 14, 1.5, 5, 4, P["wolf_fur"], "fur", 505)
    # spiky dorsal crest highlights
    dx, dy, dw, dh = t.face(21, 14, 4, 2, 5.5, "top")
    for xx in range(dx, dx + dw, 2):
        t.set(xx, dy, P["wolf_fur"][5])
        t.set(xx + 1, dy + 1, P["wolf_fur"][3])

    # body and underside
    box(t, 0, 0, 5.5, 6, 8, P["wolf_fur"], "fur", 511)
    for f in ("bottom", "front"):
        bx, by, bw, bh = t.face(0, 0, 5.5, 6, 8, f)
        t.rect(bx, by + max(0, bh - 2), bw, min(2, bh), P["wolf_belly"][1])

    # head, brow, snout, jaw, fangs, ears
    box(t, 0, 15, 6, 5.5, 4, P["wolf_fur"], "fur", 521)
    box(t, 25, 28, 6, 1.5, 2.5, P["wolf_fur"], "fur", 523)
    box(t, 0, 25, 3, 2.5, 4, P["wolf_fur"], "fur", 525)
    box(t, 14, 25, 2, 1.2, 3.5, (50, 34, 32, 255), "plain", 527)
    box(t, 26, 25, 0.8, 1.4, 0.8, P["ivory"], "bone", 529)
    box(t, 52, 15, 2, 3.5, 1, P["wolf_fur"], "fur", 531)
    # ear inner
    ex, ey, ew, eh = t.face(52, 15, 2, 3.5, 1, "front")
    t.rect(ex, ey + 1, ew, max(1, eh - 2), P["pink"][1])
    t.set(ex, ey, P["wolf_fur"][1])
    # face
    hx, hy, hw, hh = t.face(0, 15, 6, 5.5, 4, "front")
    t.rect(hx, hy, hw, 1, P["wolf_fur"][1])
    eyes(t, hx + 1, hy + 1, (16, 14, 16, 255), (240, 46, 34, 255), (255, 190, 160, 255), (255, 90, 60, 255), spacing=3, w=2, h=2)
    # snarl lines and muzzle
    t.line(hx + 1, hy + 4, hx + 4, hy + 4, (24, 20, 20, 255))
    t.set(hx + 2, hy + 3, P["ivory"][3])
    t.set(hx + 3, hy + 3, P["ivory"][3])
    # snout nose
    nx, ny, nw, nh = t.face(0, 25, 3, 2.5, 4, "front")
    t.rect(nx + 1, ny, 1, 1, (18, 16, 18, 255))
    t.set(nx, ny, (30, 28, 30, 255))
    t.set(nx + 2, ny, (30, 28, 30, 255))
    t.set(nx + 1, ny + 1, P["pink"][0])
    # fangs in the separate jaw box
    jx, jy, jw, jh = t.face(14, 25, 2, 1.2, 3.5, "front")
    t.rect(jx, jy, jw, jh, (90, 28, 28, 255))
    t.set(jx, jy, P["ivory"][4])
    t.set(jx + jw - 1, jy, P["ivory"][4])
    t.set(jx, jy + 1, P["blood"][3])

    # tails: bushy, with frosted tip
    for u, v, w, h, d, seed in ((0, 34, 2, 2.5, 5, 541), (14, 34, 2, 2, 4.5, 543)):
        box(t, u, v, w, h, d, P["wolf_fur"], "fur", seed)
        tx, ty, tw, th = t.face(u, v, w, h, d, "top")
        t.rect(tx, ty, tw, max(1, th - 2), P["wolf_fur"][3])
        if u == 14:
            ex2, ey2, ew2, eh2 = t.face(u, v, w, h, d, "back")
            t.rect(ex2, ey2, ew2, eh2, P["wolf_fur"][4])

    # legs
    for u, seed in ((28, 551), (36, 553)):
        box(t, u, 34, 2, 8, 2 if u == 28 else 2.5, P["wolf_fur"], "fur", seed)
        lx, ly, lw, lh = t.face(u, 34, 2, 8, 2 if u == 28 else 2.5, "front")
        t.rect(lx, ly + lh - 2, lw, 2, P["wolf_fur"][0])
        for xx in range(lx, lx + lw):
            t.set(xx, ly + lh - 1, P["wolf_fur"][1])

    # scars over the mane
    mx, my, mw, mh = t.face(21, 0, 7, 7.5, 6.5, "front")
    t.line(mx + 1, my + 2, mx + 4, my + 4, (156, 148, 140, 255))
    t.line(mx + 2, my + 3, mx + 5, my + 5, (110, 104, 98, 255))

    t.save("wild_wolf.png")
    print("wild_wolf.png")


# ─────────────────────────────────────────────────────────────────────────────
# 6. ROGUE BANDIT (64x48)
# ─────────────────────────────────────────────────────────────────────────────
def gen_bandit():
    t = Tex(64, 48, 61)

    # head skin under hood
    box(t, 0, 0, 8, 8, 8, P["bandit_skin"], "skin", 601)
    hx, hy, hw, hh = t.face(0, 0, 8, 8, 8, "front")
    # dark scarf shadow and amber eyes
    t.rect(hx, hy, hw, 2, (60, 40, 28, 255))
    big_eyes(t, hx + 2, hy + 2, (30, 20, 16, 255), (246, 206, 62, 255), (30, 18, 6, 255),
             (255, 238, 130, 255), spacing=4)
    # scar on cheek
    t.line(hx + 5, hy + 2, hx + 6, hy + 4, (110, 60, 40, 255))
    # stubble
    for xx in range(hx + 1, hx + hw - 1, 2):
        t.set(xx, hy + 5, (90, 58, 40, 255))

    # hood rim around the face (painted on the back head face)
    bx, by, bw, bh = t.face(0, 0, 8, 8, 8, "back")
    t.rect(bx, by, bw, bh, P["bandit_cloth"][1])
    t.rect(bx + 1, by + 1, bw - 2, bh - 2, P["bandit_cloth"][2])

    # lower-face mask
    box(t, 0, 16, 6, 3, 1, P["bandit_cloth"], "cloth", 611)
    mx, my, mw, mh = t.face(0, 16, 6, 3, 1, "front")
    t.rect(mx, my, mw, mh, P["bandit_cloth"][1])
    t.line(mx, my + 1, mx + mw - 1, my + 1, P["bandit_cloth"][3])
    t.set(mx + 2, my + 1, P["bandit_cloth"][4])
    t.set(mx + 3, my + 1, P["bandit_cloth"][4])

    # torso: dark leather brigandine
    box(t, 16, 16, 8, 12, 4, P["bandit_leather"], "leather", 621)
    fx, fy, fw, fh = t.face(16, 16, 8, 12, 4, "front")
    paint_face(t, (fx, fy, fw, fh), P["bandit_cloth"], "cloth", "front", 623)
    # cross-belts
    t.line(fx + 1, fy + 1, fx + 6, fy + 9, P["bandit_leather"][0])
    t.line(fx + 2, fy + 1, fx + 7, fy + 9, P["bandit_leather"][2])
    t.line(fx + 6, fy + 1, fx + 1, fy + 9, P["bandit_leather"][0])
    # belt + silver buckle
    t.rect(fx, fy + 8, fw, 1, P["bandit_leather"][0])
    t.rect(fx + 3, fy + 8, 2, 1, (190, 198, 210, 255))
    t.set(fx + 4, fy + 8, (240, 246, 255, 255))
    # chest studs
    for xx, yy in ((fx + 2, fy + 3), (fx + 5, fy + 3), (fx + 2, fy + 6), (fx + 5, fy + 6)):
        t.set(xx, yy, P["bronze"][3])
    # ragged hem
    for xx in range(fw):
        if H(625, xx, 0) > 0.5:
            t.set(fx + xx, fy + fh - 1, P["bandit_cloth"][0])

    # shoulder mantle
    box(t, 36, 32, 9, 3, 5, P["bandit_cloth"], "cloth", 631)
    mx2, my2, mw2, mh2 = t.face(36, 32, 9, 3, 5, "front")
    t.rect(mx2, my2, mw2, 1, P["bandit_leather"][2])
    for xx in range(mx2 + 1, mx2 + mw2 - 1, 2):
        t.set(xx, my2 + 2, P["bandit_leather"][0])

    # hip pouch
    box(t, 0, 20, 1, 3, 2.5, P["bandit_leather"], "leather", 641)
    px, py, pw, ph = t.face(0, 20, 1, 3, 2.5, "front")
    t.set(px, py + 1, P["bronze"][2])

    # arms and daggers
    for u, seed in ((40, 651),):
        box(t, u, 16, 3, 12, 3, P["bandit_cloth"], "cloth", seed)
        ax, ay, aw, ah = t.face(u, 16, 3, 12, 3, "front")
        # leather bracer + glove
        t.rect(ax, ay + 7, aw, 3, P["bandit_leather"][1])
        t.rect(ax, ay + 8, aw, 1, P["bandit_leather"][0])
        t.set(ax + 1, ay + 8, P["iron"][3])
        t.rect(ax, ay + ah - 2, aw, 2, P["bandit_leather"][0])
    # pauldron (reused UV for both sides)
    box(t, 16, 40, 4, 3, 4, P["bandit_leather"], "leather", 661)
    px2, py2, pw2, ph2 = t.face(16, 40, 4, 3, 4, "front")
    t.rect(px2, py2, pw2, 1, P["iron"][2])
    rivets(t, (px2, py2, pw2, ph2), cols=(1, pw2 - 3), rows=(1,))

    # daggers: hilt, guard, blade
    for u, v, w, h, d in ((52, 40, 1, 1, 3), (54, 44, 2, 2, 1), (36, 40, 1, 1.5, 6)):
        if w == 2:
            box(t, u, v, w, h, d, P["bronze"], "metal", 671)
        elif h == 1:
            box(t, u, v, w, h, d, P["bandit_leather"], "leather", 673)
        else:
            box(t, u, v, w, h, d, P["steel"], "metal", 675)
            bx2, by2, bw2, bh2 = t.face(u, v, w, h, d, "front")
            for yy in range(by2, by2 + bh2):
                t.set(bx2, yy, P["steel"][4])
            t.set(bx2 + 1, by2 + bh2 - 1, P["blood"][2])

    # legs and boot cuffs
    box(t, 0, 32, 4, 12, 4, P["bandit_cloth"], "cloth", 681)
    for u, seed in ((0, 683),):
        lx, ly, lw, lh = t.face(u, 32, 4, 12, 4, "front")
        t.rect(lx, ly + 8, lw, 4, P["bandit_leather"][1])
        t.rect(lx, ly + lh - 2, lw, 2, P["bandit_leather"][0])
        t.set(lx + 1, ly + 9, P["bronze"][2])
    box(t, 16, 32, 5, 2, 5, P["bandit_leather"], "leather", 691)
    cx, cy, cw, ch = t.face(16, 32, 5, 2, 5, "front")
    t.rect(cx, cy, cw, 1, P["bandit_leather"][3])
    t.rect(cx, cy + 1, cw, 1, P["bandit_leather"][1])

    # hood pieces painted last so their visible faces win over the torso/arms
    box(t, 32, 0, 8, 2.5, 8, P["bandit_cloth"], "cloth", 603)
    box(t, 32, 11, 1, 6, 8.5, P["bandit_cloth"], "cloth", 605)
    box(t, 46, 11, 8, 6, 1, P["bandit_cloth"], "cloth", 607)
    # cloth fold highlights
    for u, v, w, h, d in ((32, 0, 8, 2.5, 8), (32, 11, 1, 6, 8.5), (46, 11, 8, 6, 1)):
        rx, ry, rw, rh = t.face(u, v, w, h, d, "front")
        t.rect(rx, ry, rw, 1, P["bandit_cloth"][3])
        t.line(rx + 1, ry + 1, rx + max(1, rw - 2), ry + max(1, rh - 2), P["bandit_cloth"][1])

    t.save("bandit.png")
    print("bandit.png")


# ─────────────────────────────────────────────────────────────────────────────
# 7. DECAYING ZOMBIE (64x32)
# ─────────────────────────────────────────────────────────────────────────────
def gen_zombie():
    t = Tex(64, 32, 71)

    # head
    box(t, 0, 0, 8, 8, 8, P["zombie_skin"], "skin", 701)
    hx, hy, hw, hh = t.face(0, 0, 8, 8, 8, "front")
    # sunken sockets, one milky eye, one ember eye
    for ex in (hx + 1, hx + 5):
        t.rect(ex, hy + 1, 2, 2, (16, 18, 14, 255))
        t.rect(ex, hy + 2, 2, 1, (28, 24, 20, 255))
    t.rect(hx + 2, hy + 1, 1, 2, (226, 228, 202, 255))
    t.rect(hx + 6, hy + 1, 1, 2, (240, 100, 60, 255))
    t.set(hx + 6, hy + 1, (255, 190, 120, 255))
    # nose hole and torn cheek
    t.set(hx + 4, hy + 3, (30, 26, 22, 255))
    t.set(hx + 1, hy + 4, (92, 46, 36, 255))
    t.rect(hx + 1, hy + 5, 2, 1, (120, 40, 32, 255))
    # exposed teeth / jaw hinge
    t.line(hx + 2, hy + 6, hx + 5, hy + 6, (24, 18, 16, 255))
    t.set(hx + 2, hy + 5, (218, 210, 182, 255))
    t.set(hx + 5, hy + 5, (218, 210, 182, 255))
    # head wounds
    t.line(hx + 6, hy, hx + 7, hy + 2, (84, 42, 34, 255))
    t.set(hx + 7, hy + 2, (128, 34, 26, 255))

    # brow and slack jaw
    box(t, 32, 5, 8, 1.5, 1.2, P["zombie_rot"], "skin", 703)
    box(t, 32, 0, 6, 2, 3, (64, 36, 32, 255), "plain", 705)
    jx, jy, jw, jh = t.face(32, 0, 6, 2, 3, "front")
    t.rect(jx, jy, jw, jh, (70, 30, 30, 255))
    teeth(t, jx + 1, jy, 4, (222, 214, 188, 255))

    # torso: ruined shirt
    box(t, 16, 16, 8, 12, 4, P["zombie_cloth"], "cloth", 711)
    fx, fy, fw, fh = t.face(16, 16, 8, 12, 4, "front")
    # torn open chest, gore and ribs
    t.rect(fx + 1, fy + 2, 5, 4, (74, 36, 30, 255))
    t.rect(fx + 1, fy + 2, 5, 1, P["blood"][2])
    for yy in range(fy + 3, fy + 6, 2):
        t.rect(fx + 1, yy, 5, 1, (200, 190, 168, 255))
    t.set(fx + 2, fy + 6, P["blood"][3])
    t.set(fx + 4, fy + 6, P["blood"][1])
    # hanging shirt tatters
    for xx in range(fw):
        if H(713, xx, 0) > 0.45:
            t.set(fx + xx, fy + fh - 1, P["zombie_cloth"][0])
            if H(715, xx, 1) > 0.6:
                t.set(fx + xx, fy + fh - 2, P["zombie_cloth"][1])
    # belt scraps
    t.rect(fx, fy + 8, fw, 1, (60, 42, 30, 255))
    t.set(fx + 4, fy + 8, P["bronze"][2])

    # protruding ribs piece
    box(t, 56, 25, 3, 4.5, 1, P["bone"], "bone", 721)
    rx, ry, rw, rh = t.face(56, 25, 3, 4.5, 1, "front")
    for yy in range(ry, ry + rh, 2):
        t.rect(rx, yy, rw, 1, P["bone"][1])
        t.rect(rx, yy + 1, rw, 1, P["blood"][1])

    # arms: shared UV, lower arms are rotten flesh with bone claws
    box(t, 40, 16, 4, 12, 4, P["zombie_skin"], "skin", 731)
    ax, ay, aw, ah = t.face(40, 16, 4, 12, 4, "front")
    t.rect(ax, ay, aw, 5, P["zombie_cloth"][1])
    for xx in range(ax, ax + aw):
        if H(733, xx, 0) > 0.5:
            t.set(xx, ay + 5, P["zombie_cloth"][0])
    # exposed forearm bone
    t.rect(ax + 1, ay + 8, 2, 3, P["bone"][1])
    t.set(ax + 1, ay + 9, P["blood"][2])
    # claws
    box(t, 48, 6, 3, 2, 2, P["bone"], "bone", 735)
    cx, cy, cw, ch = t.face(48, 6, 3, 2, 2, "front")
    t.rect(cx, cy, cw, 1, P["bone"][4])
    t.rect(cx, cy + 1, cw, 1, (80, 70, 60, 255))

    # sleeve cuff (torn cloth)
    box(t, 32, 9, 4, 2.5, 4, P["zombie_cloth"], "cloth", 741)
    sx, sy, sw, sh = t.face(32, 9, 4, 2.5, 4, "front")
    for xx in range(sw):
        if H(743, xx, 0) > 0.45:
            t.set(sx + xx, sy + sh - 1, P["zombie_cloth"][0])
    t.set(sx + 2, sy + 1, P["blood"][1])

    # legs: torn trousers with one exposed shin
    box(t, 0, 16, 4, 12, 4, P["zombie_cloth"], "cloth", 751)
    lx, ly, lw, lh = t.face(0, 16, 4, 12, 4, "front")
    t.rect(lx, ly + 6, lw, 1, (54, 40, 30, 255))
    t.rect(lx + 1, ly + 8, 2, 2, P["zombie_skin"][2])
    t.set(lx + 1, ly + 9, P["blood"][2])
    for xx in range(lw):
        if H(753, xx, 0) > 0.5:
            t.set(lx + xx, ly + lh - 1, P["zombie_cloth"][0])

    # pant cuff
    box(t, 48, 10, 4, 2, 4, P["zombie_cloth"], "cloth", 761)
    px, py, pw, ph = t.face(48, 10, 4, 2, 4, "front")
    t.rect(px, py, pw, 1, P["zombie_cloth"][2])
    t.set(px + 1, py + 1, P["blood"][1])

    t.save("zombie.png")
    print("zombie.png")


# ─────────────────────────────────────────────────────────────────────────────
# 8. CRYPT SKELETON (64x32)
# ─────────────────────────────────────────────────────────────────────────────
def gen_skeleton():
    t = Tex(64, 32, 81)

    # skull
    box(t, 0, 0, 8, 8, 8, P["bone"], "bone", 801)
    hx, hy, hw, hh = t.face(0, 0, 8, 8, 8, "front")
    # cracked cranium
    t.line(hx + 4, hy, hx + 5, hy + 3, P["bone"][0])
    t.line(hx + 5, hy + 2, hx + 7, hy + 4, P["bone"][0])
    # deep eye sockets with soul fire
    for ex in (hx + 1, hx + 5):
        t.rect(ex, hy + 1, 2, 2, (12, 18, 18, 255))
        t.rect(ex, hy + 2, 2, 1, (8, 12, 12, 255))
    t.set(hx + 1, hy + 1, P["soul"][3])
    t.set(hx + 2, hy + 1, P["soul"][2])
    t.set(hx + 5, hy + 1, P["soul"][3])
    t.set(hx + 6, hy + 1, P["soul"][2])
    t.set(hx + 1, hy + 2, P["soul"][1])
    t.set(hx + 6, hy + 2, P["soul"][1])
    # nasal cavity
    t.set(hx + 3, hy + 3, (28, 32, 30, 255))
    t.set(hx + 4, hy + 3, (28, 32, 30, 255))
    t.set(hx + 3, hy + 4, (28, 32, 30, 255))
    t.set(hx + 4, hy + 4, (28, 32, 30, 255))
    # jaw teeth
    t.rect(hx + 1, hy + 6, 6, 1, P["bone"][1])
    teeth(t, hx + 1, hy + 6, 6, P["bone"][4])
    t.line(hx + 1, hy + 7, hx + 6, hy + 7, P["bone"][0])
    # cheekbone highlights
    t.set(hx + 1, hy + 3, P["bone"][4])
    t.set(hx + 6, hy + 3, P["bone"][4])

    # brow and cheeks
    box(t, 32, 0, 8, 1.5, 1.5, P["bone"], "bone", 803)
    box(t, 32, 4, 7, 2, 1, P["bone"], "bone", 805)

    # spine, clavicle, ribs, pelvis
    box(t, 16, 16, 2, 12, 2, P["bone"], "bone", 811)
    box(t, 24, 16, 8, 1.5, 3, P["bone"], "bone", 813)
    for seed in (815, 817, 819):
        pass
    box(t, 24, 21, 7.5, 1.5, 4, P["bone"], "bone", 815)
    box(t, 24, 21, 8, 1.5, 4, P["bone"], "bone", 817)
    box(t, 24, 27, 7, 1.5, 3.5, P["bone"], "bone", 819)
    box(t, 45, 26, 6.5, 2, 3, P["bone"], "bone", 821)
    # rib shadows and marrow
    for u, v, w, h, d, seed in ((24, 21, 7.5, 1.5, 4, 831), (24, 21, 8, 1.5, 4, 833), (24, 27, 7, 1.5, 3.5, 835)):
        fx, fy, fw, fh = t.face(u, v, w, h, d, "front")
        t.rect(fx, fy + fh - 1, fw, 1, P["bone"][0])
        for xx in range(fx + 1, fx + fw, 3):
            t.set(xx, fy, P["bone"][4])
    # clavicle cracks
    cx, cy, cw, ch = t.face(24, 16, 8, 1.5, 3, "front")
    t.line(cx + 1, cy, cx + 4, cy + 1, P["bone"][0])
    # pelvis joints
    px, py, pw, ph = t.face(45, 26, 6.5, 2, 3, "front")
    t.set(px + 1, py + 1, P["bone"][0])
    t.set(px + pw - 2, py + 1, P["bone"][0])

    # arms and legs (bone shafts with dark joints)
    for u, v, w, h, d, seed in ((54, 7, 2, 12, 2, 841), (0, 16, 2, 12, 2, 843)):
        box(t, u, v, w, h, d, P["bone"], "bone", seed)
        ax, ay, aw, ah = t.face(u, v, w, h, d, "front")
        t.rect(ax, ay, aw, 1, P["bone"][0])
        t.rect(ax, ay + ah - 2, aw, 2, P["bone"][0])
        t.set(ax, ay + ah - 1, P["bone"][4])
        t.line(ax, ay + 3, ax + aw - 1, ay + 5, P["bone"][0])

    # spear: dark shaft, leather wrap, barbed bone head
    box(t, 48, 0, 1, 24, 1, P["wood"], "wood", 851)
    box(t, 54, 21, 2, 3, 2, P["goblin_leather"], "leather", 853)
    box(t, 52, 0, 3, 6, 1, P["bone"], "bone", 855)
    sx, sy, sw, sh = t.face(52, 0, 3, 6, 1, "front")
    # barbed edges
    for yy in range(sy + 1, sy + sh - 1, 2):
        t.set(sx, yy, P["bone"][4])
        t.set(sx + sw - 1, yy, P["bone"][0])
    t.set(sx + 1, sy, (18, 34, 34, 255))
    t.set(sx + 1, sy + 1, P["soul"][2])
    t.set(sx + 1, sy + 2, P["soul"][1])

    t.save("skeleton.png")
    print("skeleton.png")


# ─────────────────────────────────────────────────────────────────────────────
# 9. CRYPT SPIDER (64x32)
# ─────────────────────────────────────────────────────────────────────────────
def gen_spider():
    t = Tex(64, 32, 91)

    # cephalothorax
    box(t, 0, 0, 6, 5, 6, P["spider_chitin"], "chitin", 901)
    hx, hy, hw, hh = t.face(0, 0, 6, 5, 6, "front")
    # red eye cluster on the face
    for xx, yy in ((hx + 1, hy), (hx + 4, hy), (hx + 1, hy + 2), (hx + 4, hy + 2), (hx + 2, hy + 1), (hx + 3, hy + 1)):
        t.set(xx, yy, P["spider_crimson"][4])
    for xx, yy in ((hx + 1, hy), (hx + 4, hy), (hx + 2, hy + 1), (hx + 3, hy + 1)):
        t.set(xx, yy - 0, (255, 130, 110, 255))
    t.set(hx + 2, hy + 2, (60, 16, 20, 255))
    t.set(hx + 3, hy + 2, (60, 16, 20, 255))
    # mandible highlights
    t.line(hx + 1, hy + 3, hx + 4, hy + 3, P["spider_chitin"][4])

    # eye turret and pedipalps
    box(t, 32, 0, 5, 1.2, 3.5, P["spider_chitin"], "chitin", 903)
    tx, ty, tw, th = t.face(32, 0, 5, 1.2, 3.5, "front")
    for xx in range(tx, tx + tw):
        t.set(xx, ty, P["spider_crimson"][4] if (xx - tx) % 2 == 0 else (30, 22, 26, 255))
    box(t, 32, 5, 1, 1.2, 2.5, P["spider_chitin"], "chitin", 905)
    px, py, pw, ph = t.face(32, 5, 1, 1.2, 2.5, "front")
    t.set(px, py, P["venom"][1])

    # fangs with venom
    box(t, 24, 0, 1.6, 2.2, 2.5, P["spider_chitin"], "chitin", 907)
    fx, fy, fw, fh = t.face(24, 0, 1.6, 2.2, 2.5, "front")
    t.rect(fx, fy + 1, fw, 1, (16, 14, 18, 255))
    t.set(fx, fy, P["venom"][2])
    t.set(fx + 1, fy + 1, P["venom"][1])

    # abdomen with crimson hourglass
    box(t, 0, 11, 8, 7, 10, P["spider_chitin"], "chitin", 911)
    ax, ay, aw, ah = t.face(0, 11, 8, 7, 10, "top")
    # top plate with a red marking
    for xx in range(ax, ax + aw):
        for yy in range(ay, ay + ah):
            if H(913, xx, yy) < 0.10:
                t.set(xx, yy, P["spider_chitin"][1])
    # hourglass centered on the top
    if aw >= 6 and ah >= 6:
        cx = ax + aw // 2
        cy = ay + ah // 2
        for i in range(2):
            t.set(cx - 1 - i, cy - 2 + i, P["spider_crimson"][2])
            t.set(cx + i, cy - 2 + i, P["spider_crimson"][2])
            t.set(cx - 1 - i, cy + 2 - i, P["spider_crimson"][2])
            t.set(cx + i, cy + 2 - i, P["spider_crimson"][2])
        t.set(cx, cy, P["spider_crimson"][4])
        t.set(cx - 1, cy, P["spider_crimson"][3])
        t.set(cx + 1, cy, P["spider_crimson"][3])
    # back plate marking
    bx, by, bw, bh = t.face(0, 11, 8, 7, 10, "back")
    for i in range(3):
        t.set(bx + bw // 2 - 1 + i, by + 2 + i, P["spider_crimson"][2])

    # spinnerets
    box(t, 41, 9, 3, 1.5, 1.5, P["spider_chitin"], "chitin", 921)
    sx, sy, sw, sh = t.face(41, 9, 3, 1.5, 1.5, "front")
    t.rect(sx, sy, sw, 1, P["spider_crimson"][1])

    # 8 legs (same UV repeated) with joints and gloss
    for i in range(8):
        box(t, 41, 14, 7, 1.5, 1.5, P["spider_chitin"], "chitin", 931 + i)
        box(t, 41, 18, 8, 1.2, 1.2, P["spider_chitin"], "chitin", 951 + i)
    # joints and claw tips on the femur/tibia sheets
    fx, fy, fw, fh = t.face(41, 14, 7, 1.5, 1.5, "front")
    for xx in range(fx + 1, fx + fw, 2):
        t.set(xx, fy, P["spider_chitin"][4])
    tx, ty, tw, th = t.face(41, 18, 8, 1.2, 1.2, "front")
    for xx in range(tx, tx + tw, 2):
        t.set(xx, ty, P["spider_chitin"][3])
    t.set(tx + tw - 1, ty, P["venom"][1])

    t.save("spider.png")
    print("spider.png")


# ─────────────────────────────────────────────────────────────────────────────
# Main
# ─────────────────────────────────────────────────────────────────────────────
if __name__ == "__main__":
    gen_goblin()
    gen_rat()
    gen_snake()
    gen_slimes()
    gen_wild_wolf()
    gen_bandit()
    gen_zombie()
    gen_skeleton()
    gen_spider()
    print("All epic mob textures rebuilt.")
