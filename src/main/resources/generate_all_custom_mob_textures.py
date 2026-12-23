import os
from PIL import Image

OUT_DIR = r"c:\Users\emmai\IdeaProjects\SushiRPG\src\main\resources\assets\sushirpg\textures\entity"
os.makedirs(OUT_DIR, exist_ok=True)

def fill_rect(pixels, x0, y0, w, h, col):
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h):
            pixels[x, y] = col

# ─────────────────────────────────────────────────────────────────────────────
# 1. RAT (48x32)
# ─────────────────────────────────────────────────────────────────────────────
def gen_rat():
    img = Image.new("RGBA", (48, 32), (0, 0, 0, 0))
    p = img.load()
    FUR_DARK = (45, 38, 32, 255)
    FUR_MID  = (70, 60, 52, 255)
    FUR_LIGHT= (95, 82, 72, 255)
    PINK     = (210, 140, 145, 255)
    RED_EYE  = (220, 25, 25, 255)

    # Body (0,0, 6x5x10) -> width 32, height 15
    fill_rect(p, 0, 0, 32, 15, FUR_MID)
    for x in range(32):
        for y in range(15):
            if (x + y) % 3 == 0: p[x, y] = FUR_DARK
            elif (x + y) % 4 == 0: p[x, y] = FUR_LIGHT

    # Head (22, 0, 4x4x4)
    fill_rect(p, 22, 0, 16, 8, FUR_MID)
    # Eyes
    p[24, 4] = RED_EYE
    p[27, 4] = RED_EYE
    # Snout (0, 15, 2x2x3)
    fill_rect(p, 0, 15, 10, 5, FUR_DARK)
    p[2, 17] = PINK # Pink nose!

    # Ears (10, 15, 2x2x1)
    fill_rect(p, 10, 15, 6, 3, PINK)

    # Tail (0, 20, 1x1x10)
    fill_rect(p, 0, 20, 22, 3, PINK)

    # Paws (22, 9, 2x3x2)
    fill_rect(p, 22, 9, 8, 5, PINK)

    img.save(os.path.join(OUT_DIR, "rat.png"))
    print("Saved rat.png")

# ─────────────────────────────────────────────────────────────────────────────
# 2. SNAKE (48x32)
# ─────────────────────────────────────────────────────────────────────────────
def gen_snake():
    img = Image.new("RGBA", (48, 32), (0, 0, 0, 0))
    p = img.load()
    SCALE_DARK = (28, 65, 24, 255)
    SCALE_BASE = (42, 95, 36, 255)
    SCALE_LGT  = (75, 145, 55, 255)
    BELLY      = (195, 185, 95, 255)
    YELLOW_EYE = (245, 215, 30, 255)
    PUPIL      = (20, 20, 20, 255)
    TONGUE     = (220, 30, 40, 255)

    # Fill all with diamondback scaled pattern
    for x in range(48):
        for y in range(32):
            if (x + y) % 2 == 0: p[x, y] = SCALE_BASE
            elif (x * y) % 3 == 0: p[x, y] = SCALE_DARK
            else: p[x, y] = SCALE_LGT

    # Head (18, 0, 4x3x5) -> eyes
    p[20, 2] = YELLOW_EYE; p[20, 3] = PUPIL
    p[23, 2] = YELLOW_EYE; p[23, 3] = PUPIL

    # Tongue (0, 11, 2x0x3)
    fill_rect(p, 0, 11, 5, 2, TONGUE)

    img.save(os.path.join(OUT_DIR, "snake.png"))
    print("Saved snake.png")

# ─────────────────────────────────────────────────────────────────────────────
# 3. JRPG PUDDING SLIMES (64x48) - Green, Red, Blue
# ─────────────────────────────────────────────────────────────────────────────
def gen_slimes():
    configs = [
        ("green_slime.png", (45, 195, 80, 220), (25, 140, 50, 240), (80, 230, 120, 255), (15, 85, 30, 255)),
        ("red_slime.png",   (235, 60, 50, 220), (170, 30, 25, 240), (255, 115, 95, 255), (95, 15, 12, 255)),
        ("blue_slime.png",  (60, 175, 245, 220), (35, 125, 200, 240), (120, 215, 255, 255), (20, 75, 140, 255)),
    ]

    for fname, j_base, j_dark, j_light, core_col in configs:
        img = Image.new("RGBA", (64, 48), (0, 0, 0, 0))
        p = img.load()

        # Fill jelly body tiers
        for y in range(36):
            for x in range(36):
                # Gradient highlights matching the user's uploaded images
                if y < 8: p[x, y] = j_light
                elif (x + y) % 4 == 0: p[x, y] = j_dark
                else: p[x, y] = j_base

        # Cute face on base front: `> <` angry/cute anime eyes + sweet blush!
        # Eyes at (14..22, 10..14)
        EYE_COL = (20, 30, 45, 255)
        BLUSH   = (255, 140, 170, 220)
        # Left eye: angled slit `>`
        p[14, 11] = EYE_COL; p[15, 12] = EYE_COL; p[14, 13] = EYE_COL
        # Right eye: angled slit `<`
        p[21, 11] = EYE_COL; p[20, 12] = EYE_COL; p[21, 13] = EYE_COL
        # Cheeks blush
        p[13, 14] = BLUSH; p[14, 14] = BLUSH
        p[21, 14] = BLUSH; p[22, 14] = BLUSH

        # Inner Floating Core Nucleus (36, 0, 5x5x5)
        for y in range(16):
            for x in range(36, 56):
                p[x, y] = core_col

        img.save(os.path.join(OUT_DIR, fname))
        print(f"Saved {fname}")

# ─────────────────────────────────────────────────────────────────────────────
# 4. WILD WOLF (64x48)
# ─────────────────────────────────────────────────────────────────────────────
def gen_wild_wolf():
    img = Image.new("RGBA", (64, 48), (0, 0, 0, 0))
    p = img.load()
    FUR_BLACK = (32, 34, 38, 255)
    FUR_GREY  = (58, 62, 68, 255)
    FUR_LGT   = (95, 100, 110, 255)
    RED_EYE   = (230, 40, 30, 255)
    BLOOD     = (160, 25, 20, 255)
    FANGS     = (235, 235, 220, 255)

    for x in range(64):
        for y in range(48):
            if (x + y) % 2 == 0: p[x, y] = FUR_GREY
            elif (x + y) % 5 == 0: p[x, y] = FUR_BLACK
            else: p[x, y] = FUR_LGT

    # Head (0, 15, 6x6x4) -> glowing red eyes & bared fangs
    p[2, 17] = RED_EYE; p[4, 17] = RED_EYE
    p[2, 19] = FANGS;   p[4, 19] = FANGS
    p[3, 19] = BLOOD

    img.save(os.path.join(OUT_DIR, "wild_wolf.png"))
    print("Saved wild_wolf.png")

# ─────────────────────────────────────────────────────────────────────────────
# 5. BANDIT (64x48)
# ─────────────────────────────────────────────────────────────────────────────
def gen_bandit():
    img = Image.new("RGBA", (64, 48), (0, 0, 0, 0))
    p = img.load()
    HOOD_DARK  = (30, 32, 38, 255)
    HOOD_MID   = (48, 52, 60, 255)
    LEATHER    = (75, 48, 28, 255)
    LEATHER_DK = (50, 30, 18, 255)
    STEEL      = (180, 195, 205, 255)
    GLOW_EYE   = (240, 220, 80, 255)

    # Base fill: dark rogue garments
    fill_rect(p, 0, 0, 64, 48, HOOD_MID)
    for x in range(64):
        for y in range(48):
            if (x + y) % 3 == 0: p[x, y] = HOOD_DARK

    # Head (0, 0) - Glowing eyes peering out of shadow
    p[2, 3] = GLOW_EYE; p[5, 3] = GLOW_EYE

    # Torso (16, 16, 8x12x4) -> leather brigandine
    fill_rect(p, 16, 16, 24, 16, LEATHER)
    for x in range(16, 40):
        for y in range(16, 32):
            if (x + y) % 2 == 0: p[x, y] = LEATHER_DK

    # Daggers (0, 24, 1x2x7)
    fill_rect(p, 0, 24, 16, 8, STEEL)

    img.save(os.path.join(OUT_DIR, "bandit.png"))
    print("Saved bandit.png")

# ─────────────────────────────────────────────────────────────────────────────
# 6. ZOMBIE (64x32)
# ─────────────────────────────────────────────────────────────────────────────
def gen_zombie():
    img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    p = img.load()
    SKIN_ROT1 = (60, 85, 55, 255)
    SKIN_ROT2 = (42, 65, 38, 255)
    SKIN_PALE = (85, 115, 80, 255)
    BLOOD_RIB = (140, 28, 20, 255)
    BONE      = (215, 210, 185, 255)
    PANTS     = (35, 45, 60, 255)

    fill_rect(p, 0, 0, 64, 32, SKIN_ROT1)
    for x in range(64):
        for y in range(32):
            if (x + y) % 2 == 0: p[x, y] = SKIN_ROT2
            elif (x + y) % 5 == 0: p[x, y] = SKIN_PALE

    # Head eyes: sunken black sockets
    p[2, 3] = (15, 18, 15, 255); p[5, 3] = (15, 18, 15, 255)

    # Exposed ribs on chest (16, 16, 8x12x4)
    p[20, 20] = BLOOD_RIB; p[21, 20] = BONE; p[22, 20] = BLOOD_RIB
    p[20, 22] = BLOOD_RIB; p[21, 22] = BONE; p[22, 22] = BLOOD_RIB

    # Ripped pants on legs (0, 16)
    fill_rect(p, 0, 22, 16, 10, PANTS)

    img.save(os.path.join(OUT_DIR, "zombie.png"))
    print("Saved zombie.png")

# ─────────────────────────────────────────────────────────────────────────────
# 7. SKELETON (64x32)
# ─────────────────────────────────────────────────────────────────────────────
def gen_skeleton():
    img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    p = img.load()
    BONE_BASE = (195, 190, 175, 255)
    BONE_SHAD = (145, 140, 125, 255)
    BONE_CRK  = (85, 80, 70, 255)
    SOUL_BLUE = (80, 220, 255, 255)

    fill_rect(p, 0, 0, 64, 32, BONE_BASE)
    for x in range(64):
        for y in range(32):
            if (x + y) % 2 == 0: p[x, y] = BONE_SHAD
            elif (x + y) % 7 == 0: p[x, y] = BONE_CRK

    # Glowing soul-fire eyes
    p[2, 3] = SOUL_BLUE; p[5, 3] = SOUL_BLUE

    # Spear shaft (48, 0)
    fill_rect(p, 48, 0, 6, 32, (110, 85, 60, 255))
    fill_rect(p, 52, 0, 4, 10, (220, 220, 210, 255))

    img.save(os.path.join(OUT_DIR, "skeleton.png"))
    print("Saved skeleton.png")

# ─────────────────────────────────────────────────────────────────────────────
# 8. SPIDER (64x32)
# ─────────────────────────────────────────────────────────────────────────────
def gen_spider():
    img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    p = img.load()
    CHITIN_DK = (25, 22, 24, 255)
    CHITIN_MD = (45, 38, 42, 255)
    CHITIN_CR = (90, 25, 35, 255)
    RUBY_EYE  = (240, 30, 30, 255)
    VENOM     = (85, 230, 75, 255)

    fill_rect(p, 0, 0, 64, 32, CHITIN_DK)
    for x in range(64):
        for y in range(32):
            if (x + y) % 3 == 0: p[x, y] = CHITIN_MD
            elif (x + y) % 7 == 0: p[x, y] = CHITIN_CR

    # 6 Glowing ruby eyes
    p[1, 2] = RUBY_EYE; p[2, 2] = RUBY_EYE; p[3, 2] = RUBY_EYE
    p[1, 3] = RUBY_EYE; p[2, 3] = RUBY_EYE; p[3, 3] = RUBY_EYE

    # Venom dripping on mandibles (24, 0)
    p[25, 2] = VENOM; p[26, 2] = VENOM

    img.save(os.path.join(OUT_DIR, "spider.png"))
    print("Saved spider.png")

if __name__ == "__main__":
    gen_rat()
    gen_snake()
    gen_slimes()
    gen_wild_wolf()
    gen_bandit()
    gen_zombie()
    gen_skeleton()
    gen_spider()
    print("ALL CUSTOM MOB TEXTURES GENERATED SUCCESSFULLY!")
