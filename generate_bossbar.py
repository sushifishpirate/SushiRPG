
import PIL.Image as Image, PIL.ImageDraw as ImageDraw
import math, random, os

LW, LH = 270, 88
scale = 4

frame = Image.new('RGBA', (LW, LH), (0, 0, 0, 0))
center_x = LW // 2 # 135

C_OUTLINE = (20, 14, 14, 255)
C_DARK_PLATE = (34, 22, 20, 255)
C_MID_PLATE = (55, 36, 32, 255)
C_GOLD_DARK = (155, 88, 18, 255)
C_GOLD_MID = (215, 150, 28, 255)
C_GOLD_BRIGHT = (255, 215, 70, 255)
C_GOLD_HIGHLIGHT = (255, 248, 185, 255)

C_BANNER_BG = (40, 25, 22, 255)
C_BANNER_BORDER = (82, 44, 34, 255)
C_BANNER_INNER = (52, 32, 28, 255)
C_TEXT_WARM = (248, 232, 210, 255)
C_TEXT_SHADOW = (30, 14, 10, 255)

WING_COLORS = [
    (135, 18, 10, 255),
    (195, 42, 14, 255),
    (240, 95, 20, 255),
    (255, 168, 32, 255),
    (255, 228, 85, 255),
    (255, 252, 175, 255)
]

FONT_5X7 = {
    'A': ['01110', '10001', '10001', '11111', '10001', '10001', '10001'],
    'B': ['11110', '10001', '10001', '11110', '10001', '10001', '11110'],
    'C': ['01111', '10000', '10000', '10000', '10000', '10000', '01111'],
    'D': ['11110', '10001', '10001', '10001', '10001', '10001', '11110'],
    'E': ['11111', '10000', '10000', '11110', '10000', '10000', '11111'],
    'F': ['11111', '10000', '10000', '11110', '10000', '10000', '10000'],
    'G': ['01111', '10000', '10000', '10011', '10001', '10001', '01111'],
    'H': ['10001', '10001', '10001', '11111', '10001', '10001', '10001'],
    'I': ['11111', '00100', '00100', '00100', '00100', '00100', '11111'],
    'J': ['00111', '00010', '00010', '00010', '00010', '10010', '01100'],
    'K': ['10001', '10010', '10100', '11000', '10100', '10010', '10001'],
    'L': ['10000', '10000', '10000', '10000', '10000', '10000', '11111'],
    'M': ['10001', '11011', '10101', '10001', '10001', '10001', '10001'],
    'N': ['10001', '11001', '10101', '10011', '10001', '10001', '10001'],
    'O': ['01110', '10001', '10001', '10001', '10001', '10001', '01110'],
    'P': ['11110', '10001', '10001', '11110', '10000', '10000', '10000'],
    'Q': ['01110', '10001', '10001', '10001', '10101', '10011', '01111'],
    'R': ['11110', '10001', '10001', '11110', '10100', '10010', '10001'],
    'S': ['01111', '10000', '10000', '01110', '00001', '00001', '11110'],
    'T': ['11111', '00100', '00100', '00100', '00100', '00100', '00100'],
    'U': ['10001', '10001', '10001', '10001', '10001', '10001', '01110'],
    'V': ['10001', '10001', '10001', '10001', '10001', '01010', '00100'],
    'W': ['10001', '10001', '10001', '10101', '10101', '11011', '10001'],
    'X': ['10001', '10001', '01010', '00100', '01010', '10001', '10001'],
    'Y': ['10001', '10001', '01010', '00100', '00100', '00100', '00100'],
    'Z': ['11111', '00001', '00010', '00100', '01000', '10000', '11111'],
    ' ': ['000', '000', '000', '000', '000', '000', '000'],
    ',': ['000', '000', '000', '000', '000', '010', '100']
}

def measure_text(text):
    w = 0
    for ch in text.upper():
        if ch in FONT_5X7:
            w += len(FONT_5X7[ch][0]) + 1
        else:
            w += 4
    return max(0, w - 1)

def draw_pixel_text(img, text, x, y, color, shadow_color=None):
    if shadow_color:
        draw_pixel_text(img, text, x + 1, y + 1, shadow_color)
    cx = x
    for ch in text.upper():
        if ch in FONT_5X7:
            matrix = FONT_5X7[ch]
            char_w = len(matrix[0])
            for r, row in enumerate(matrix):
                for c, val in enumerate(row):
                    if val == '1':
                        img.putpixel((cx + c, y + r), color)
            cx += char_w + 1
        else:
            cx += 4

def draw_feather(img, start_x, start_y, angle_deg, length, base_thick, is_flipped=False):
    rad = math.radians(angle_deg)
    pts = []
    for step in range(length):
        t = step / length
        curve = math.sin(t * math.pi) * (length * 0.16)
        px = -math.sin(rad) * curve
        py = math.cos(rad) * curve
        fx = start_x + math.cos(rad) * step + (px if not is_flipped else -px)
        fy = start_y + math.sin(rad) * step + py
        pts.append((fx, fy, t))
        
    for fx, fy, t in pts:
        thick = max(1, int(base_thick * (1.0 - t * 0.82)))
        col_idx = min(len(WING_COLORS) - 1, int(t * len(WING_COLORS)))
        col = WING_COLORS[col_idx]
        ix, iy = int(round(fx)), int(round(fy))
        for dt in range(-thick, thick + 1):
            py_off = iy + dt
            if 0 <= ix < LW and 0 <= py_off < LH:
                if dt in [-thick, thick] or t > 0.94:
                    img.putpixel((ix, py_off), (45, 16, 12, 255))
                else:
                    img.putpixel((ix, py_off), col)

# 1. Articulated Majestic Blazing Wings
feathers_upper = [
    (-26, 32, 150, 72, 5),
    (-30, 35, 160, 66, 5),
    (-36, 38, 170, 58, 4),
    (-42, 42, 180, 50, 4),
    (-48, 46, 190, 42, 3),
    (-54, 50, 200, 34, 3),
]
for ox, oy, ang, length, th in feathers_upper:
    draw_feather(frame, center_x + ox, oy, ang, length, th, is_flipped=False)
    draw_feather(frame, center_x - ox, oy, 180 - ang, length, th, is_flipped=True)

feathers_lower = [
    (-28, 44, 200, 56, 4),
    (-34, 48, 210, 48, 4),
    (-40, 52, 220, 40, 3),
    (-46, 56, 230, 32, 3),
    (-52, 60, 240, 24, 2),
]
for ox, oy, ang, length, th in feathers_lower:
    draw_feather(frame, center_x + ox, oy, ang, length, th, is_flipped=False)
    draw_feather(frame, center_x - ox, oy, 180 - ang, length, th, is_flipped=True)

# Floating embers & cinder shards drifting around wings
rnd = random.Random(1337)
for _ in range(60):
    ex = center_x + rnd.randint(-125, 125)
    ey = rnd.randint(15, 75)
    col = rnd.choice([(255, 60, 20, 255), (255, 140, 30, 255), (255, 230, 60, 255), (80, 230, 255, 255)])
    if 0 <= ex < LW and 0 <= ey < LH:
        frame.putpixel((ex, ey), col)

# 2. Floating Netherite Shield Plates on Flanks
wf = Image.open('src/main/resources/assets/sushirpg/textures/entity/wildfire_boss.png')
shield = wf.crop((37, 44, 49, 64))
shield_l = shield.resize((10, 16), Image.NEAREST)
shield_r = shield_l.transpose(Image.FLIP_LEFT_RIGHT)
frame.paste(shield_l, (center_x - 116, 32), shield_l)
frame.paste(shield_r, (center_x + 106, 32), shield_r)

# 3. Flanking Fire Eye Runes
def draw_fire_eye(img, x, y):
    eye_draw = ImageDraw.Draw(img)
    eye_draw.polygon([(x, y-4), (x+6, y), (x, y+4), (x-6, y)], fill=C_OUTLINE)
    eye_draw.polygon([(x, y-3), (x+5, y), (x, y+3), (x-5, y)], fill=(210, 35, 15, 255))
    eye_draw.polygon([(x, y-2), (x+3, y), (x, y+2), (x-3, y)], fill=(255, 215, 45, 255))
    img.putpixel((x, y), C_GOLD_HIGHLIGHT)

draw_fire_eye(frame, center_x - 124, 26)
draw_fire_eye(frame, center_x - 126, 42)
draw_fire_eye(frame, center_x + 124, 26)
draw_fire_eye(frame, center_x + 126, 42)

# 4. Boss Health Bar (Center Tray & Ornate Borders)
bx0, by0 = center_x - 96, 37
bx1, by1 = center_x + 96, 43
f_draw = ImageDraw.Draw(frame)

# Outline
f_draw.rectangle([bx0 - 2, by0 - 2, bx1 + 2, by1 + 2], fill=C_OUTLINE)
f_draw.rectangle([bx0 - 1, by0 - 1, bx1 + 1, by1 + 1], fill=C_GOLD_DARK)
f_draw.rectangle([bx0, by0, bx1, by1], fill=C_DARK_PLATE)

# Bracket corners
for dx in [-2, -1, bx1-bx0+1, bx1-bx0+2]:
    frame.putpixel((bx0 + dx, by0 - 2), C_GOLD_BRIGHT)
    frame.putpixel((bx0 + dx, by1 + 2), C_GOLD_BRIGHT)

# 5. Top Banner: WILDFIRE
def draw_banner(img, text, center_x, top_y):
    t_width = measure_text(text)
    pad_x = 8
    b_w = t_width + pad_x * 2
    b_h = 13
    x0 = center_x - b_w // 2
    y0 = top_y
    x1 = x0 + b_w - 1
    y1 = y0 + b_h - 1

    # Ribbon notch tails
    for dy in range(2, 11):
        cut = 2 if (dy in [5, 6]) else (1 if (dy in [4, 7]) else 0)
        for dx in range(-6 + cut, 0):
            img.putpixel((x0 + dx, y0 + dy), C_OUTLINE if (dx == -6 + cut or dy in [2, 10]) else C_BANNER_BG)
        for dx in range(1, 7 - cut):
            img.putpixel((x1 + dx, y0 + dy), C_OUTLINE if (dx == 6 - cut or dy in [2, 10]) else C_BANNER_BG)

    b_draw = ImageDraw.Draw(img)
    b_draw.rectangle([x0 - 1, y0 - 1, x1 + 1, y1 + 1], fill=C_OUTLINE)
    b_draw.rectangle([x0, y0, x1, y1], fill=C_BANNER_BG)
    b_draw.rectangle([x0 + 1, y0 + 1, x1 - 1, y1 - 1], fill=C_BANNER_INNER)
    for x in range(x0 + 2, x1 - 1):
        img.putpixel((x, y0 + 1), C_GOLD_DARK)
        img.putpixel((x, y1 - 1), C_GOLD_DARK)
    draw_pixel_text(img, text, x0 + pad_x, y0 + 3, C_TEXT_WARM, C_TEXT_SHADOW)

draw_banner(frame, 'WILDFIRE', center_x, 8)
draw_banner(frame, 'THE INFERNAL SOVEREIGN', center_x, 60)

# 6. Central Boss Head Portrait
head = wf.crop((8, 8, 16, 16))
helmet = wf.crop((8, 24, 16, 32))
underbite = wf.crop((8, 40, 16, 49))
horns = wf.crop((32, 0, 48, 12))

boss_face = Image.new('RGBA', (20, 22), (0, 0, 0, 0))
boss_face.paste(horns, (2, 0), horns)
boss_face.paste(head, (6, 6), head)
boss_face.paste(helmet, (6, 6), helmet)
boss_face.paste(underbite, (6, 6), underbite)

head_x = center_x - boss_face.width // 2
head_y = 28

# Dark backing alcove
for hx in range(head_x - 3, head_x + boss_face.width + 3):
    for hy in range(head_y - 3, head_y + boss_face.height + 3):
        if (hx - center_x)**2 + (hy - (head_y + 11))**2 <= 14**2:
            frame.putpixel((hx, hy), C_OUTLINE)
# Gold halo ring
for angle in range(0, 360, 12):
    rad = math.radians(angle)
    rx = int(center_x + math.cos(rad) * 14)
    ry = int(head_y + 11 + math.sin(rad) * 14)
    if 0 <= rx < LW and 0 <= ry < LH:
        frame.putpixel((rx, ry), C_GOLD_MID)

frame.paste(boss_face, (head_x, head_y), boss_face)

# Save frame assets
os.makedirs('src/main/resources/assets/sushirpg/textures/gui/bossbar', exist_ok=True)
frame_4x = frame.resize((LW * scale, LH * scale), Image.NEAREST)
frame_4x.save('src/main/resources/assets/sushirpg/textures/gui/bossbar/wildfire_bossbar_frame.png')

# Health Fill Texture
bar_w = bx1 - bx0 + 1
bar_h = by1 - by0 + 1
fill = Image.new('RGBA', (bar_w, bar_h), (0, 0, 0, 0))
for x in range(bar_w):
    for y in range(bar_h):
        wave = math.sin(x * 0.12) * 0.5 + math.cos(y * 0.6) * 0.5
        if y == 0:
            c = C_GOLD_HIGHLIGHT
        elif y == 1:
            c = (255, 235, 75, 255)
        elif y < bar_h - 1:
            c = (255, 130, 20, 255) if wave > 0 else (220, 45, 15, 255)
        else:
            c = (175, 25, 12, 255)
        fill.putpixel((x, y), c)

fill_4x = fill.resize((bar_w * scale, bar_h * scale), Image.NEAREST)
fill_4x.save('src/main/resources/assets/sushirpg/textures/gui/bossbar/wildfire_bossbar_fill.png')

# Composite Showcase Preview Image (checkerboard background like the reference images!)
sq = 32 # checker size
showcase = Image.new('RGBA', (LW * scale, LH * scale), (0, 0, 0, 0))
s_draw = ImageDraw.Draw(showcase)
for cx in range(0, showcase.width, sq):
    for cy in range(0, showcase.height, sq):
        bg_col = (128, 128, 128, 255) if ((cx // sq + cy // sq) % 2 == 0) else (98, 98, 98, 255)
        s_draw.rectangle([cx, cy, cx + sq, cy + sq], fill=bg_col)

# Fill at 70%
f_w = int(bar_w * 0.70)
c_fill = fill.crop((0, 0, f_w, bar_h))

frame_composite = frame.copy()
frame_composite.paste(c_fill, (bx0, by0), c_fill)
frame_composite.paste(boss_face, (head_x, head_y), boss_face)

composite_4x = frame_composite.resize((LW * scale, LH * scale), Image.NEAREST)
showcase.paste(composite_4x, (0, 0), composite_4x)

# Save showcase image for user
showcase.save('C:/Users/emmai/.gemini/antigravity/brain/bf43131f-d2e4-4054-9519-4de709049a46/wildfire_bossbar_showcase.png')
print('Finished master boss bar generation!')
