import os
from PIL import Image, ImageDraw

widget_dir = 'src/main/resources/assets/minecraft/textures/gui/sprites/widget'
gui_dir = 'src/main/resources/assets/minecraft/textures/gui'
os.makedirs(widget_dir, exist_ok=True)
os.makedirs(gui_dir, exist_ok=True)

def hex_to_rgba(hex_str):
    hex_str = hex_str.lstrip('#')
    if len(hex_str) == 6:
        return tuple(int(hex_str[i:i+2], 16) for i in (0, 2, 4)) + (255,)
    elif len(hex_str) == 8:
        return tuple(int(hex_str[i:i+2], 16) for i in (0, 2, 4, 6))
    return (0, 0, 0, 255)

# --- 1. BUTTON SPRITES (200 x 20) ---
def make_widget_button(w, h, hover=False, disabled=False):
    img = Image.new('RGBA', (w, h), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    
    if disabled:
        border_dark = '#120808'
        border_gold = '#4E3B20'
        corner_col = '#6D5432'
        bg_bright = '#251C1C'
        bg_mid = '#1D1414'
        bg_dark = '#160E0E'
    elif hover:
        border_dark = '#2A0808'
        border_gold = '#FFF59D'
        corner_col = '#FFF9C4'
        bg_bright = '#C62828'
        bg_mid = '#A71D1D'
        bg_dark = '#750F0F'
    else:
        border_dark = '#180404'
        border_gold = '#C5A059'
        corner_col = '#FFE082'
        bg_bright = '#8E1818'
        bg_mid = '#6D1212'
        bg_dark = '#4E0A0A'
        
    # Outer dark border
    d.rectangle([1, 1, w - 2, h - 2], fill=None, outline=border_dark)
    # Inner gold border
    d.rectangle([2, 2, w - 3, h - 3], fill=None, outline=border_gold)
    
    # Core lacquer
    for y in range(3, h - 3):
        for x in range(3, w - 3):
            # Horizontal sheen gradient
            if y <= 5:
                c = bg_bright
            elif y >= h - 6:
                c = bg_dark
            elif (x + y * 2) % 12 < 3:
                c = bg_bright
            else:
                c = bg_mid
            img.putpixel((x, y), hex_to_rgba(c))
            
    # Corner tabs (4x4)
    for cx, cy in [(2, 2), (w - 6, 2), (2, h - 6), (w - 6, h - 6)]:
        d.rectangle([cx, cy, cx + 3, cy + 3], fill=corner_col, outline=border_dark)
        
    # Hover glow outline
    if hover:
        for x in range(w):
            img.putpixel((x, 0), hex_to_rgba('#FFE08266'))
            img.putpixel((x, h - 1), hex_to_rgba('#FFE08266'))
            
    return img

btn_norm = make_widget_button(200, 20, False, False)
btn_hover = make_widget_button(200, 20, True, False)
btn_dis = make_widget_button(200, 20, False, True)

btn_norm.save(os.path.join(widget_dir, 'button.png'))
btn_hover.save(os.path.join(widget_dir, 'button_highlighted.png'))
btn_dis.save(os.path.join(widget_dir, 'button_disabled.png'))

btn_mcmeta = '{\n    "gui": {\n        "scaling": {\n            "type": "nine_slice",\n            "width": 200,\n            "height": 20,\n            "border": 4\n        }\n    }\n}\n'

for name in ['button.png.mcmeta', 'button_highlighted.png.mcmeta', 'button_disabled.png.mcmeta']:
    with open(os.path.join(widget_dir, name), 'w', encoding='utf-8') as f:
        f.write(btn_mcmeta)

print('Button sprites and mcmeta created')

# --- 2. SLIDER SPRITES ---
def make_slider_track(w, h, hover=False):
    img = Image.new('RGBA', (w, h), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    border = '#A77C2E' if hover else '#5D3B18'
    bg = '#140606' if hover else '#0D0404'
    d.rectangle([0, 0, w - 1, h - 1], fill=bg, outline='#180404')
    d.rectangle([1, 1, w - 2, h - 2], fill=None, outline=border)
    # Inner track line
    d.line([(4, h//2), (w - 5, h//2)], fill='#2A0C0C')
    return img

make_slider_track(200, 20, False).save(os.path.join(widget_dir, 'slider.png'))
make_slider_track(200, 20, True).save(os.path.join(widget_dir, 'slider_highlighted.png'))

slider_mcmeta = '{\n    "gui": {\n        "scaling": {\n            "type": "nine_slice",\n            "width": 200,\n            "height": 20,\n            "border": 2\n        }\n    }\n}\n'
with open(os.path.join(widget_dir, 'slider.png.mcmeta'), 'w', encoding='utf-8') as f:
    f.write(slider_mcmeta)
with open(os.path.join(widget_dir, 'slider_highlighted.png.mcmeta'), 'w', encoding='utf-8') as f:
    f.write(slider_mcmeta)

def make_slider_handle(w, h, hover=False):
    img = Image.new('RGBA', (w, h), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    gold = '#FFF59D' if hover else '#C5A059'
    dark = '#2A0808'
    red = '#D32F2F' if hover else '#8E1818'
    d.rectangle([0, 0, w - 1, h - 1], fill=red, outline=dark)
    d.rectangle([1, 1, w - 2, h - 2], fill=None, outline=gold)
    d.line([(w//2, 3), (w//2, h - 4)], fill='#FFE082')
    return img

make_slider_handle(8, 20, False).save(os.path.join(widget_dir, 'slider_handle.png'))
make_slider_handle(8, 20, True).save(os.path.join(widget_dir, 'slider_handle_highlighted.png'))

handle_mcmeta = '{\n    "gui": {\n        "scaling": {\n            "type": "nine_slice",\n            "width": 8,\n            "height": 20,\n            "border": 2\n        }\n    }\n}\n'
with open(os.path.join(widget_dir, 'slider_handle.png.mcmeta'), 'w', encoding='utf-8') as f:
    f.write(handle_mcmeta)
with open(os.path.join(widget_dir, 'slider_handle_highlighted.png.mcmeta'), 'w', encoding='utf-8') as f:
    f.write(handle_mcmeta)

print('Slider sprites created')

# --- 3. SEPARATORS & LIST BACKGROUNDS ---
sep = Image.new('RGBA', (32, 2), (0, 0, 0, 0))
for x in range(32):
    dist = abs(x - 16) / 16.0
    if dist < 0.2:
        top_c = '#FFF59D'
        bot_c = '#D4AF37'
    else:
        top_c = '#D4AF37'
        bot_c = '#4A2E00'
    sep.putpixel((x, 0), hex_to_rgba(top_c))
    sep.putpixel((x, 1), hex_to_rgba(bot_c))

for name in ['header_separator.png', 'footer_separator.png', 'inworld_header_separator.png', 'inworld_footer_separator.png']:
    sep.save(os.path.join(gui_dir, name))

# List background: Dark obsidian velvet with fine texture
list_bg = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
for y in range(16):
    for x in range(16):
        c = '#121622' if (x + y) % 4 == 0 else '#0E111C'
        list_bg.putpixel((x, y), hex_to_rgba(c))

for name in ['menu_list_background.png', 'inworld_menu_list_background.png']:
    list_bg.save(os.path.join(gui_dir, name))

print('Separators and list backgrounds created')
