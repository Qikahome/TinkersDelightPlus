# -*- coding: utf-8 -*-
"""史莱姆实体贴图换色：从 TCon sky_slime.png 按亮度映射到目标色（同 recolor_cake.py 的 apply_luma）。
- 甜蜜史莱姆 -> 粉（SWEET = MapColor.COLOR_PINK）
- 蜂蜜史莱姆 -> 琥珀金（HONEY，与刷怪蛋主色 0xFFB347 一致）
"""
import os

from PIL import Image

TC = r"C:\Users\Xuji\Documents\GitHub\TinkersConstruct\src\main\resources\assets\tconstruct"
OUT = r"c:\Users\Xuji\Documents\GitHub\TinkersDelightPlus\src\main\resources\assets\tinkers_delight_plus"

SWEET = (242, 127, 165)   # MapColor.COLOR_PINK
HONEY = (255, 179, 71)    # 琥珀金


def apply_luma(img, ref, target):
    ref_sum = ref[0] + ref[1] + ref[2]
    out = Image.new("RGBA", img.size)
    for y in range(img.height):
        for x in range(img.width):
            pr, pg, pb, pa = img.getpixel((x, y))
            if pa == 0:
                out.putpixel((x, y), (0, 0, 0, 0))
                continue
            l = (pr + pg + pb) / ref_sum
            out.putpixel((x, y), (min(255, int(l * target[0])), min(255, int(l * target[1])), min(255, int(l * target[2])), pa))
    return out


def dominant_color(img):
    """出现次数最多的不透明颜色，作为主体色"""
    counts = {}
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = img.getpixel((x, y))
            if a != 0:
                key = (r, g, b)
                counts[key] = counts.get(key, 0) + 1
    return max(counts.items(), key=lambda kv: kv[1])[0]


src = os.path.join(TC, "textures", "entity", "sky_slime.png")
img = Image.open(src).convert("RGBA")
w, h = img.size
SKY_REF = dominant_color(img)
print(f"source: {src} size={w}x{h} dominant={SKY_REF}")

dst_dir = os.path.join(OUT, "textures", "entity")
os.makedirs(dst_dir, exist_ok=True)
for name, target in [("sweet_slime", SWEET), ("honey_slime", HONEY)]:
    dst = os.path.join(dst_dir, f"{name}.png")
    apply_luma(img, SKY_REF, target).save(dst)
    out_img = Image.open(dst).convert("RGBA")
    dom = dominant_color(out_img)
    print(f"saved: {dst} size={out_img.size} dominant={dom}")
