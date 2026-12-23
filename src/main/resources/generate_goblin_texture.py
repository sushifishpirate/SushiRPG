import os
from PIL import Image

def generate_goblin_texture():
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    pixels = img.load()

    # Color Palette - Rich, heavy RPG texturing
    C_SKIN_SHADOW_DEEP = (38, 56, 24, 255)
    C_SKIN_SHADOW      = (48, 72, 32, 255)
    C_SKIN_BASE        = (68, 98, 44, 255)
    C_SKIN_MID         = (82, 116, 52, 255)
    C_SKIN_HILIGHT     = (102, 138, 64, 255)
    C_SKIN_WARM        = (118, 148, 70, 255)

    # Face details
    C_EYE_YELLOW       = (245, 205, 35, 255)
    C_EYE_PUPIL        = (40, 10, 10, 255)
    C_MOUTH_DARK       = (22, 18, 16, 255)
    C_TUSK_BASE        = (165, 150, 120, 255)
    C_TUSK_WHITE       = (230, 225, 195, 255)
    C_WARPAINT_RED     = (150, 32, 24, 255)

    # Armor: Chipped weathered dark iron with rivets
    C_IRON_BLACK       = (24, 28, 32, 255)
    C_IRON_SHADOW      = (42, 48, 54, 255)
    C_IRON_BASE        = (65, 75, 84, 255)
    C_IRON_MID         = (88, 100, 110, 255)
    C_IRON_HILIGHT     = (130, 144, 156, 255)
    C_RIVET_GOLD       = (185, 145, 60, 255)

    # Leather & Harness: Rugged oiled brown leather
    C_LEATHER_DARK     = (44, 26, 14, 255)
    C_LEATHER_BASE     = (68, 42, 24, 255)
    C_LEATHER_MID      = (92, 58, 34, 255)
    C_LEATHER_LIGHT    = (122, 80, 48, 255)
    C_BUCKLE_BRONZE    = (190, 135, 55, 255)
    C_CLOTH_RED        = (135, 30, 25, 255)
    C_CLOTH_DARK       = (85, 18, 16, 255)

    # Heavy Cleaver Steel, Blood, and Edge
    C_STEEL_EDGE_SHINE = (240, 248, 255, 255)
    C_STEEL_EDGE       = (200, 215, 228, 255)
    C_STEEL_HILIGHT    = (155, 170, 182, 255)
    C_STEEL_BASE       = (105, 118, 128, 255)
    C_STEEL_SHADOW     = (68, 76, 85, 255)
    C_STEEL_DARK       = (40, 46, 52, 255)
    C_STEEL_BLACK      = (24, 28, 32, 255)
    C_BLOOD_DRIED      = (90, 18, 14, 255)
    C_BLOOD_FRESH      = (160, 28, 20, 255)

    def fill_box(x0, y0, w, h, fill_col):
        for x in range(x0, x0 + w):
            for y in range(y0, y0 + h):
                if 0 <= x < 64 and 0 <= y < 64:
                    pixels[x, y] = fill_col

    def shade_rect(x0, y0, w, h, pat):
        for dy in range(h):
            for dx in range(w):
                if dy < len(pat) and dx < len(pat[dy]):
                    col = pat[dy][dx]
                    if col is not None:
                        pixels[x0 + dx, y0 + dy] = col

    # 1. HEAD (8x8x8 at 0, 0)
    for y in range(0, 16):
        for x in range(0, 32):
            val = (x * 7 + y * 13) % 5
            base = C_SKIN_BASE if val == 0 else (C_SKIN_MID if val < 3 else (C_SKIN_SHADOW if val == 3 else C_SKIN_HILIGHT))
            pixels[x, y] = base

    head_top = [
        [C_SKIN_SHADOW, C_SKIN_SHADOW_DEEP, C_SKIN_SHADOW_DEEP, C_SKIN_BASE, C_SKIN_BASE, C_SKIN_SHADOW_DEEP, C_SKIN_SHADOW_DEEP, C_SKIN_SHADOW],
        [C_SKIN_SHADOW_DEEP, C_SKIN_BASE, C_SKIN_MID, C_SKIN_MID, C_SKIN_MID, C_SKIN_MID, C_SKIN_BASE, C_SKIN_SHADOW_DEEP],
        [C_SKIN_BASE, C_SKIN_MID, C_SKIN_HILIGHT, C_SKIN_WARM, C_SKIN_WARM, C_SKIN_HILIGHT, C_SKIN_MID, C_SKIN_BASE],
        [C_SKIN_SHADOW, C_SKIN_MID, C_SKIN_WARM, C_WARPAINT_RED, C_WARPAINT_RED, C_SKIN_WARM, C_SKIN_MID, C_SKIN_SHADOW],
        [C_SKIN_SHADOW, C_SKIN_MID, C_SKIN_HILIGHT, C_WARPAINT_RED, C_WARPAINT_RED, C_SKIN_HILIGHT, C_SKIN_MID, C_SKIN_SHADOW],
        [C_SKIN_BASE, C_SKIN_MID, C_SKIN_HILIGHT, C_SKIN_WARM, C_SKIN_WARM, C_SKIN_HILIGHT, C_SKIN_MID, C_SKIN_BASE],
        [C_SKIN_SHADOW_DEEP, C_SKIN_BASE, C_SKIN_MID, C_SKIN_MID, C_SKIN_MID, C_SKIN_MID, C_SKIN_BASE, C_SKIN_SHADOW_DEEP],
        [C_SKIN_SHADOW, C_SKIN_SHADOW_DEEP, C_SKIN_SHADOW_DEEP, C_SKIN_BASE, C_SKIN_BASE, C_SKIN_SHADOW_DEEP, C_SKIN_SHADOW_DEEP, C_SKIN_SHADOW],
    ]
    shade_rect(8, 0, 8, 8, head_top)

    head_front = [
        [C_SKIN_SHADOW, C_SKIN_BASE, C_WARPAINT_RED, C_WARPAINT_RED, C_WARPAINT_RED, C_WARPAINT_RED, C_SKIN_BASE, C_SKIN_SHADOW],
        [C_SKIN_SHADOW_DEEP, C_SKIN_SHADOW, C_SKIN_BASE, C_SKIN_SHADOW_DEEP, C_SKIN_SHADOW_DEEP, C_SKIN_BASE, C_SKIN_SHADOW, C_SKIN_SHADOW_DEEP],
        [C_SKIN_SHADOW, C_EYE_YELLOW, C_EYE_PUPIL, C_SKIN_MID, C_SKIN_MID, C_EYE_PUPIL, C_EYE_YELLOW, C_SKIN_SHADOW],
        [C_SKIN_BASE, C_SKIN_SHADOW, C_SKIN_SHADOW, C_SKIN_HILIGHT, C_SKIN_HILIGHT, C_SKIN_SHADOW, C_SKIN_SHADOW, C_SKIN_BASE],
        [C_SKIN_MID, C_SKIN_HILIGHT, C_MOUTH_DARK, C_MOUTH_DARK, C_MOUTH_DARK, C_MOUTH_DARK, C_SKIN_HILIGHT, C_SKIN_MID],
        [C_SKIN_BASE, C_TUSK_WHITE, C_MOUTH_DARK, C_TUSK_BASE, C_TUSK_BASE, C_MOUTH_DARK, C_TUSK_WHITE, C_SKIN_BASE],
        [C_SKIN_SHADOW, C_SKIN_BASE, C_SKIN_MID, C_SKIN_HILIGHT, C_SKIN_HILIGHT, C_SKIN_MID, C_SKIN_BASE, C_SKIN_SHADOW],
        [C_SKIN_SHADOW_DEEP, C_SKIN_SHADOW, C_SKIN_SHADOW, C_SKIN_BASE, C_SKIN_BASE, C_SKIN_SHADOW, C_SKIN_SHADOW, C_SKIN_SHADOW_DEEP],
    ]
    shade_rect(8, 8, 8, 8, head_front)

    # 2. NOSE (2x4x2 at 32, 4)
    fill_box(32, 4, 8, 6, C_SKIN_MID)
    pixels[34, 6] = C_SKIN_HILIGHT
    pixels[35, 6] = C_SKIN_WARM
    pixels[34, 7] = C_SKIN_WARM
    pixels[35, 7] = C_SKIN_HILIGHT
    pixels[34, 8] = C_SKIN_MID
    pixels[35, 8] = C_SKIN_MID
    pixels[34, 9] = C_SKIN_SHADOW_DEEP
    pixels[35, 9] = C_SKIN_SHADOW_DEEP

    # 3. JAW UNDERBITE (6x2x2 at 32, 0)
    fill_box(32, 0, 16, 4, C_SKIN_BASE)
    for dx in range(6):
        pixels[34 + dx, 2] = C_TUSK_WHITE if (dx == 1 or dx == 4) else C_SKIN_MID
        pixels[34 + dx, 3] = C_SKIN_SHADOW

    # 4. TUSKS (1x2x1 at 40, 4)
    fill_box(40, 4, 4, 3, C_TUSK_WHITE)
    pixels[41, 5] = C_TUSK_BASE

    # 5. EARS (5x3x1 left at 32, 10; right at 44, 10)
    for ex in [32, 44]:
        fill_box(ex, 10, 12, 4, C_SKIN_MID)
        pixels[ex + 2, 11] = (110, 75, 65, 255)
        pixels[ex + 3, 11] = (125, 85, 72, 255)
        pixels[ex + 2, 12] = (95, 60, 50, 255)
        pixels[ex + 4, 11] = C_SKIN_HILIGHT
        pixels[ex + 5, 11] = C_SKIN_WARM

    # 6. BODY (8x10x5 at 0, 16)
    fill_box(0, 16, 26, 15, C_SKIN_BASE)
    body_front = [
        [C_SKIN_BASE, C_SKIN_MID, C_LEATHER_DARK, C_LEATHER_MID, C_SKIN_MID, C_SKIN_MID, C_SKIN_HILIGHT, C_SKIN_BASE],
        [C_SKIN_SHADOW, C_SKIN_MID, C_LEATHER_BASE, C_BUCKLE_BRONZE, C_BUCKLE_BRONZE, C_SKIN_HILIGHT, C_SKIN_WARM, C_SKIN_SHADOW],
        [C_SKIN_SHADOW_DEEP, C_SKIN_SHADOW, C_LEATHER_DARK, C_LEATHER_MID, C_LEATHER_BASE, C_SKIN_SHADOW, C_SKIN_BASE, C_SKIN_SHADOW],
        [C_SKIN_BASE, C_SKIN_MID, C_SKIN_BASE, C_LEATHER_DARK, C_LEATHER_MID, C_SKIN_MID, C_SKIN_HILIGHT, C_SKIN_BASE],
        [C_SKIN_SHADOW, C_SKIN_BASE, C_SKIN_MID, C_SKIN_MID, C_LEATHER_DARK, C_LEATHER_MID, C_SKIN_MID, C_SKIN_SHADOW],
        [C_LEATHER_DARK, C_LEATHER_MID, C_LEATHER_BASE, C_LEATHER_MID, C_LEATHER_BASE, C_LEATHER_MID, C_LEATHER_BASE, C_LEATHER_DARK],
        [C_IRON_SHADOW, C_IRON_HILIGHT, C_IRON_SHADOW, C_IRON_HILIGHT, C_IRON_HILIGHT, C_IRON_SHADOW, C_IRON_HILIGHT, C_IRON_SHADOW],
        [C_LEATHER_DARK, C_CLOTH_DARK, C_CLOTH_RED, C_CLOTH_RED, C_CLOTH_RED, C_CLOTH_RED, C_CLOTH_DARK, C_LEATHER_DARK],
        [C_SKIN_SHADOW_DEEP, C_CLOTH_DARK, C_CLOTH_RED, C_CLOTH_RED, C_CLOTH_RED, C_CLOTH_RED, C_CLOTH_DARK, C_SKIN_SHADOW_DEEP],
        [C_SKIN_SHADOW_DEEP, C_SKIN_SHADOW_DEEP, C_CLOTH_DARK, C_CLOTH_RED, C_CLOTH_RED, C_CLOTH_DARK, C_SKIN_SHADOW_DEEP, C_SKIN_SHADOW_DEEP],
    ]
    shade_rect(5, 21, 8, 10, body_front)

    body_back = [
        [C_SKIN_SHADOW, C_SKIN_BASE, C_SKIN_MID, C_SKIN_SHADOW_DEEP, C_SKIN_SHADOW_DEEP, C_LEATHER_DARK, C_LEATHER_MID, C_SKIN_SHADOW],
        [C_SKIN_SHADOW_DEEP, C_SKIN_MID, C_SKIN_HILIGHT, C_SKIN_SHADOW, C_SKIN_SHADOW, C_LEATHER_BASE, C_LEATHER_LIGHT, C_SKIN_SHADOW_DEEP],
        [C_SKIN_SHADOW, C_SKIN_MID, C_SKIN_BASE, C_SKIN_SHADOW_DEEP, C_LEATHER_DARK, C_LEATHER_MID, C_SKIN_BASE, C_SKIN_SHADOW],
        [C_SKIN_BASE, C_SKIN_MID, C_SKIN_SHADOW, C_LEATHER_DARK, C_LEATHER_MID, C_SKIN_SHADOW_DEEP, C_SKIN_MID, C_SKIN_BASE],
        [C_SKIN_SHADOW, C_SKIN_BASE, C_LEATHER_DARK, C_LEATHER_MID, C_SKIN_SHADOW, C_SKIN_SHADOW_DEEP, C_SKIN_BASE, C_SKIN_SHADOW],
        [C_LEATHER_DARK, C_LEATHER_MID, C_LEATHER_BASE, C_LEATHER_MID, C_LEATHER_BASE, C_LEATHER_MID, C_LEATHER_BASE, C_LEATHER_DARK],
        [C_LEATHER_DARK, C_IRON_MID, C_LEATHER_BASE, C_IRON_MID, C_LEATHER_BASE, C_IRON_MID, C_LEATHER_BASE, C_LEATHER_DARK],
        [C_CLOTH_DARK, C_CLOTH_RED, C_CLOTH_RED, C_CLOTH_RED, C_CLOTH_RED, C_CLOTH_RED, C_CLOTH_RED, C_CLOTH_DARK],
        [C_SKIN_SHADOW_DEEP, C_CLOTH_DARK, C_CLOTH_RED, C_CLOTH_RED, C_CLOTH_RED, C_CLOTH_RED, C_CLOTH_DARK, C_SKIN_SHADOW_DEEP],
        [C_SKIN_SHADOW_DEEP, C_SKIN_SHADOW_DEEP, C_CLOTH_DARK, C_CLOTH_RED, C_CLOTH_RED, C_CLOTH_DARK, C_SKIN_SHADOW_DEEP, C_SKIN_SHADOW_DEEP],
    ]
    shade_rect(18, 21, 8, 10, body_back)

    # 7. ARMS (3x11x3 at 26, 16 for right; 38, 16 for left)
    for ax in [26, 38]:
        fill_box(ax, 16, 12, 14, C_SKIN_BASE)
        for dy in range(4):
            for dx in range(12):
                pixels[ax + dx, 19 + dy] = C_SKIN_MID if (dx % 3 == 1) else (C_SKIN_HILIGHT if dx % 3 == 0 else C_SKIN_SHADOW)
        fill_box(ax, 23, 12, 1, C_LEATHER_DARK)
        fill_box(ax, 24, 12, 4, C_IRON_BASE)
        for dx in range(12):
            pixels[ax + dx, 24] = C_IRON_HILIGHT
            pixels[ax + dx, 25] = C_IRON_MID if dx % 2 == 0 else C_IRON_BASE
            pixels[ax + dx, 26] = C_RIVET_GOLD if dx % 3 == 1 else C_IRON_SHADOW
            pixels[ax + dx, 27] = C_IRON_BLACK
        for dx in range(12):
            pixels[ax + dx, 28] = C_SKIN_MID
            pixels[ax + dx, 29] = C_SKIN_SHADOW_DEEP

    # 8. LEGS (4x10x4 at 0, 32 for right; 16, 32 for left)
    for lx in [0, 16]:
        fill_box(lx, 32, 16, 14, C_SKIN_BASE)
        for dy in range(4):
            for dx in range(16):
                pixels[lx + dx, 36 + dy] = C_SKIN_MID if dx % 4 in [1, 2] else C_SKIN_SHADOW
        fill_box(lx, 40, 16, 1, C_LEATHER_DARK)
        fill_box(lx, 41, 16, 3, C_IRON_BASE)
        for dx in range(16):
            pixels[lx + dx, 41] = C_IRON_HILIGHT
            pixels[lx + dx, 42] = C_IRON_MID if dx % 2 == 0 else C_IRON_SHADOW
            pixels[lx + dx, 43] = C_RIVET_GOLD if dx % 4 == 1 else C_IRON_BLACK
        fill_box(lx, 44, 16, 2, C_LEATHER_DARK)
        for dx in range(16):
            pixels[lx + dx, 44] = C_LEATHER_BASE if dx % 2 == 0 else C_LEATHER_MID
            pixels[lx + dx, 45] = C_LEATHER_DARK

    # 9. PAULDRONS (5x4x5 at 0, 48 and 20, 48)
    for px in [0, 20]:
        fill_box(px, 48, 20, 9, C_IRON_BASE)
        fill_box(px + 5, 48, 5, 5, C_IRON_MID)
        pixels[px + 7, 50] = C_RIVET_GOLD
        for dy in range(4):
            for dx in range(20):
                if dy == 0:
                    pixels[px + dx, 53 + dy] = C_IRON_HILIGHT
                elif dy == 1:
                    pixels[px + dx, 53 + dy] = C_IRON_MID if (dx % 3 != 1) else C_RIVET_GOLD
                elif dy == 2:
                    pixels[px + dx, 53 + dy] = C_IRON_SHADOW
                else:
                    pixels[px + dx, 53 + dy] = C_IRON_BLACK

    # ──────────────────────────────────────────────────────────────────────────
    # 10. HEAVY WAR CLEAVER (PROPERLY ORIENTED & TEXTURED)
    #
    #   A. Handle (1×5×1) at (50, 16)
    #   B. Bolster Guard (2×2×1) at (50, 24)
    #   C. Main Blade (1×6×7) at (36, 32)
    #      dx=1, dy=6, dz=7
    #      Top spine: (43, 32, 1, 7)
    #      Bottom cutting edge: (44, 32, 1, 7)
    #      Right flat face: (36, 39, 7, 6)
    #      Front edge: (43, 39, 1, 6)
    #      Left flat face: (44, 39, 7, 6)
    #      Back (near hilt): (51, 39, 1, 6)
    #   D. Flared Cleaver Head (1×8×2) at (54, 32)
    #      dx=1, dy=8, dz=2
    #      Right face: (54, 34, 2, 8)
    #      Front chopping edge: (56, 34, 1, 8)
    #      Left face: (57, 34, 2, 8)
    # ──────────────────────────────────────────────────────────────────────────

    # A. Handle
    fill_box(50, 16, 4, 6, C_LEATHER_DARK)
    for y in range(16, 22):
        for x in range(50, 54):
            pixels[x, y] = C_LEATHER_BASE if (x + y) % 2 == 0 else C_LEATHER_MID
    pixels[51, 21] = C_IRON_BLACK
    pixels[52, 21] = C_IRON_MID

    # B. Guard
    fill_box(50, 24, 6, 3, C_IRON_SHADOW)
    for x in range(50, 56):
        pixels[x, 24] = C_IRON_HILIGHT
        pixels[x, 25] = C_IRON_MID
        pixels[x, 26] = C_IRON_BLACK
    pixels[52, 25] = C_RIVET_GOLD
    pixels[53, 25] = C_RIVET_GOLD

    # C. Main Blade (1×6×7 at 36, 32)
    fill_box(36, 32, 16, 13, C_STEEL_BASE)

    # Top Spine (43, 32, 1, 7): Heavy dark forged unpolished iron back
    for y in range(32, 39):
        pixels[43, y] = C_STEEL_BLACK if y % 2 == 0 else C_STEEL_DARK

    # Bottom Cutting Edge (44, 32, 1, 7): Razor sharp polished edge
    for y in range(32, 39):
        pixels[44, y] = C_STEEL_EDGE_SHINE if y % 2 == 0 else C_STEEL_EDGE

    # Flat Blade Faces (Right: 36..43, Left: 44..51; Y: 39..45)
    for side_x in [36, 44]:
        for dy in range(6):
            for dz in range(7):
                px = side_x + dz
                py = 39 + dy
                # Shading from dark spine (dy=0) down to sharp cutting edge (dy=5)
                if dy == 0:
                    pixels[px, py] = C_STEEL_DARK # spine edge
                elif dy == 1:
                    pixels[px, py] = C_STEEL_SHADOW
                elif dy in [2, 3]:
                    pixels[px, py] = C_STEEL_BASE if (px + py) % 3 != 0 else C_STEEL_HILIGHT
                elif dy == 4:
                    pixels[px, py] = C_STEEL_HILIGHT
                else: # dy == 5
                    pixels[px, py] = C_STEEL_EDGE # razor bevel!

                # Fresh blood streaks on the chopping edge
                if dy >= 4 and dz in [2, 3, 5]:
                    pixels[px, py] = C_BLOOD_FRESH
                if dy == 3 and dz in [3, 5]:
                    pixels[px, py] = C_BLOOD_DRIED

    # D. Flared Cleaver Head (1×8×2 at 54, 32)
    fill_box(54, 32, 6, 10, C_STEEL_BASE)

    # Flat head faces (Right: 54..56, Left: 57..59; Y: 34..42)
    for side_x in [54, 57]:
        for dy in range(8):
            for dz in range(2):
                px = side_x + dz
                py = 34 + dy
                # Top edge / spine side
                if dy == 0:
                    pixels[px, py] = C_STEEL_DARK
                elif dy in [1, 2]:
                    # Iconic butcher meat-hook hole cutout!
                    if dy == 1 and dz == 1:
                        pixels[px, py] = (15, 18, 22, 255) # cutout hole!
                    else:
                        pixels[px, py] = C_STEEL_HILIGHT
                elif dy in [3, 4, 5]:
                    pixels[px, py] = C_STEEL_BASE if dy % 2 == 0 else C_STEEL_SHADOW
                elif dy == 6:
                    pixels[px, py] = C_STEEL_HILIGHT
                else: # dy == 7 (lower chopping beak)
                    pixels[px, py] = C_STEEL_EDGE_SHINE

                # Blood on the beak tip
                if dy >= 6 and dz == 0:
                    pixels[px, py] = C_BLOOD_FRESH

    # Front Chopping Edge (56, 34, 1, 8)
    for dy in range(8):
        pixels[56, 34 + dy] = C_STEEL_EDGE_SHINE if dy % 2 == 0 else C_STEEL_EDGE

    out_path = r"c:\Users\emmai\IdeaProjects\SushiRPG\src\main\resources\assets\sushirpg\textures\entity\goblin.png"
    img.save(out_path)
    print(f"Generated correctly mapped Heavy Cleaver texture at: {out_path}")

if __name__ == "__main__":
    generate_goblin_texture()
