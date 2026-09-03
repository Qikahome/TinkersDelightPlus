# -*- coding: utf-8 -*-
"""按灰度-颜色映射表生成 sweet_grass_top.png：
1. 原版 grass_overlay 是灰度草纹理：按位置建 灰度值 -> 抠出品红颜色 映射表（同灰度多位置取平均）
2. 原版 grass_top 全是灰度草：每个像素按灰度查表，精确匹配直接用；未匹配做灰度距离加权差值映射
3. alpha 保留 top 像素自己的透明度
"""
from PIL import Image

TC = r"C:\Users\Xuji\Documents\GitHub\TinkersConstruct\src\main\resources\assets\tconstruct"
OUT = r"C:\Users\Xuji\Documents\GitHub\TinkersDelightPlus\src\main\resources\assets\tinkers_delight_plus"

mask_img = Image.open(f"{TC}\\textures\\block\\slime\\dirt\\grass_overlay.png").convert("RGBA")
top_img = Image.open(f"{TC}\\textures\\block\\slime\\dirt\\grass_top.png").convert("RGBA")
sweet_overlay = Image.open(f"{OUT}\\textures\\block\\slime\\dirt\\sweet_grass_overlay.png").convert("RGBA")

assert mask_img.size == top_img.size == sweet_overlay.size, f"size mismatch: {mask_img.size}, {top_img.size}, {sweet_overlay.size}"
w, h = top_img.size

# 1) 建映射表：原版 overlay 灰度值 -> 品红颜色（同灰度多位置取平均）
sums = {}
counts = {}
for y in range(h):
    for x in range(w):
        mr, mg, mb, ma = mask_img.getpixel((x, y))
        if ma > 0:
            sr, sg, sb, sa = sweet_overlay.getpixel((x, y))
            g = mr  # 灰度：R==G==B
            s = sums.get(g, [0, 0, 0])
            s[0] += sr; s[1] += sg; s[2] += sb
            sums[g] = s
            counts[g] = counts.get(g, 0) + 1
gray_map = {g: (sums[g][0] // n, sums[g][1] // n, sums[g][2] // n) for g, n in counts.items()}
keys = sorted(gray_map.keys())
values = [gray_map[k] for k in keys]


def interpolate(gray):
    """灰度距离加权差值映射（一维）"""
    total_w = 0.0
    r = g = b = 0.0
    for k, v in zip(keys, values):
        wgt = 1.0 / (abs(gray - k) + 1.0)
        r += v[0] * wgt
        g += v[1] * wgt
        b += v[2] * wgt
        total_w += wgt
    return (int(r / total_w), int(g / total_w), int(b / total_w))


out = Image.new("RGBA", (w, h))
exact = 0
interp = 0
for y in range(h):
    for x in range(w):
        tr, tg, tb, ta = top_img.getpixel((x, y))
        v = gray_map.get(tr)
        if v is not None:
            out.putpixel((x, y), (v[0], v[1], v[2], ta))
            exact += 1
        else:
            nr, ng, nb = interpolate(tr)
            out.putpixel((x, y), (nr, ng, nb, ta))
            interp += 1

dst = f"{OUT}\\textures\\block\\slime\\dirt\\sweet_grass_top.png"
out.save(dst)
print(f"grayMapEntries={len(gray_map)} (gray range {keys[0]}-{keys[-1]}) exact={exact} interpolated={interp} size={w}x{h}")
print(f"saved: {dst}")
