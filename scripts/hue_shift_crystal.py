import colorsys
import os

from PIL import Image

SRC = r"c:\Users\Xuji\Documents\GitHub\TinkersConstruct\src\main\resources\assets\tconstruct\textures"
DST = r"c:\Users\Xuji\Documents\GitHub\TinkersDelightPlus\src\main\resources\assets\tinkers_delight_plus\textures"

HUE_SHIFT = 0.5833   # +210deg，绿色 -> 品红/粉
BRIGHT = 1.1


def hue_shift(img):
    img = img.convert("RGBA")
    px = img.load()
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
            h = (h + HUE_SHIFT) % 1.0
            v = min(1.0, v * BRIGHT)
            nr, ng, nb = colorsys.hsv_to_rgb(h, s, v)
            px[x, y] = (int(nr * 255), int(ng * 255), int(nb * 255), a)
    return img


FILES = [
    # (src relative, dst relative)
    ("block/geode/earth/block", "block/geode/sweet/block"),
    ("block/geode/earth/budding", "block/geode/sweet/budding"),
    ("block/geode/earth/cluster", "block/geode/sweet/cluster"),
    ("block/geode/earth/small_bud", "block/geode/sweet/small_bud"),
    ("block/geode/earth/medium_bud", "block/geode/sweet/medium_bud"),
    ("block/geode/earth/large_bud", "block/geode/sweet/large_bud"),
    ("item/materials/earth_slime_crystal", "item/materials/sweet_slime_crystal"),
]

for src_rel, dst_rel in FILES:
    src = os.path.join(SRC, src_rel + ".png")
    dst = os.path.join(DST, dst_rel + ".png")
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    img = Image.open(src)
    out = hue_shift(img)
    out.save(dst)
    # 打印尺寸和平均色供验证（禁止直接看图）
    r_t, g_t, b_t = 0, 0, 0
    cnt = 0
    for y in range(out.height):
        for x in range(out.width):
            r, g, b, a = out.getpixel((x, y))
            if a > 0:
                r_t += r; g_t += g; b_t += b; cnt += 1
    print(f"{dst_rel}: {out.width}x{out.height} avg=({r_t//cnt},{g_t//cnt},{b_t//cnt})")
