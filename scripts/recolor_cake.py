# -*- coding: utf-8 -*-
"""蛋糕贴图换色（仿 gen_top.py：颜色查表 + 距离加权插值）。

1. 血蛋糕片（分析映射）：用 原版蛋糕贴图 RGB -> 血蛋糕贴图 RGB 建映射表（同 RGB 多位置取平均），
   应用到 FD 蛋糕片 -> slice_of_blood_cake.png
2. 甜蜜蛋糕（从 TCon earth 转色，保留黏液蛋糕质感）：
   - 方块四面贴图：earth_cake_{top,side,inner,bottom} 按亮度映射到 SWEET -> sweet_cake_*.png
   - 物品图标：earth_cake.png（TCon 2D 蛋糕图标）同上 -> item/sweet_cake.png
   - 蛋糕片：FD cake_slice × (SWEET/255)，白点与方块一致
   注意：earth 贴图阴影像素是纯绿色（0,61,0），逐通道乘比例会残留绿色，
   所以用亮度映射（像素亮度 / EARTH_REF 亮度）缩放到 SWEET 色轴上。
3. alpha 保留输入贴图自身透明度
"""
import io
import os
import zipfile

from PIL import Image

CLIENT_JAR = r"C:\Users\Xuji\.gradle\caches\forge_gradle\minecraft_repo\versions\1.20.1\client.jar"
FD_JAR = r"c:\Users\Xuji\Documents\GitHub\TinkersDelightPlus\lib\f-d.jar"
TC = r"C:\Users\Xuji\Documents\GitHub\TinkersConstruct\src\main\resources\assets\tconstruct"
OUT = r"c:\Users\Xuji\Documents\GitHub\TinkersDelightPlus\src\main\resources\assets\tinkers_delight_plus"

# 甜蜜颜色：mod 的 SWEET_COLOR = MapColor.COLOR_PINK = (242,127,165)
SWEET = (242, 127, 165)
# earth 蛋糕糖霜白点（earth_cake_top 主色）
EARTH_REF = (102, 228, 87)
RATIO = tuple(SWEET[i] / EARTH_REF[i] for i in range(3))


def apply_luma(img, ref, target):
    """亮度映射：pixel 相对 ref 的亮度 × target，整幅贴图落在 target 色轴上"""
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


def read_zip(jar, path):
    with zipfile.ZipFile(jar) as z:
        return Image.open(io.BytesIO(z.read(path))).convert("RGBA")


def convert_color(c, ratio):
    return (min(255, int(c[0] * ratio[0])), min(255, int(c[1] * ratio[1])), min(255, int(c[2] * ratio[2])))


def apply_convert(img, ratio):
    out = Image.new("RGBA", img.size)
    for y in range(img.height):
        for x in range(img.width):
            pr, pg, pb, pa = img.getpixel((x, y))
            if pa == 0:
                out.putpixel((x, y), (0, 0, 0, 0))
                continue
            out.putpixel((x, y), convert_color((pr, pg, pb), ratio) + (pa,))
    return out


# ---------- 1) 血蛋糕片：原版蛋糕 RGB -> 血蛋糕 RGB 映射表 ----------
PAIRS = [
    ("assets/minecraft/textures/block/cake_top.png", f"{TC}\\textures\\block\\slime\\cake\\blood_top.png"),
    ("assets/minecraft/textures/block/cake_side.png", f"{TC}\\textures\\block\\slime\\cake\\blood_side.png"),
    ("assets/minecraft/textures/block/cake_inner.png", f"{TC}\\textures\\block\\slime\\cake\\blood_inner.png"),
    ("assets/minecraft/textures/block/cake_bottom.png", f"{TC}\\textures\\block\\slime\\cake\\blood_bottom.png"),
]
sums = {}
counts = {}
for vanilla_path, blood_path in PAIRS:
    vanilla = read_zip(CLIENT_JAR, vanilla_path)
    blood = Image.open(blood_path).convert("RGBA")
    assert vanilla.size == blood.size, f"size mismatch: {vanilla_path} {vanilla.size} vs {blood_path} {blood.size}"
    w, h = vanilla.size
    for y in range(h):
        for x in range(w):
            vr, vg, vb, va = vanilla.getpixel((x, y))
            if va == 0:
                continue
            br, bg, bb, _ = blood.getpixel((x, y))
            key = (vr, vg, vb)
            s = sums.get(key, [0, 0, 0])
            s[0] += br
            s[1] += bg
            s[2] += bb
            sums[key] = s
            counts[key] = counts.get(key, 0) + 1
color_map = {k: (sums[k][0] // n, sums[k][1] // n, sums[k][2] // n) for k, n in counts.items()}
keys = list(color_map.keys())
values = [color_map[k] for k in keys]
print(f"bloodMapEntries={len(color_map)}")


def map_color(c):
    """查表：精确匹配直接用；未匹配按 RGB 距离加权差值映射"""
    v = color_map.get(c)
    if v is not None:
        return v, True
    total = 0.0
    r = g = b = 0.0
    for k, val in zip(keys, values):
        d = (k[0] - c[0]) ** 2 + (k[1] - c[1]) ** 2 + (k[2] - c[2]) ** 2
        wgt = 1.0 / (d + 1.0)
        r += val[0] * wgt
        g += val[1] * wgt
        b += val[2] * wgt
        total += wgt
    return (int(r / total), int(g / total), int(b / total)), False


def apply_map(img):
    out = Image.new("RGBA", img.size)
    exact = interp = 0
    for y in range(img.height):
        for x in range(img.width):
            pr, pg, pb, pa = img.getpixel((x, y))
            if pa == 0:
                out.putpixel((x, y), (0, 0, 0, 0))
                continue
            (nr, ng, nb), ok = map_color((pr, pg, pb))
            if ok:
                exact += 1
            else:
                interp += 1
            out.putpixel((x, y), (nr, ng, nb, pa))
    return out, exact, interp


# ---------- 3) 输出 ----------
fd_slice = read_zip(FD_JAR, "assets/farmersdelight/textures/item/cake_slice.png")

# 血蛋糕片：应用分析出的原版->血 映射
blood_slice, e, i = apply_map(fd_slice)
dst = os.path.join(OUT, "textures", "item", "slice_of_blood_cake.png")
blood_slice.save(dst)
print(f"blood slice: exact={e} interpolated={i} saved={dst}")

# 甜蜜蛋糕方块四面贴图：从 TCon earth 蛋糕按亮度映射到甜蜜色
for name in ["top", "side", "inner", "bottom"]:
    img = Image.open(f"{TC}\\textures\\block\\slime\\cake\\earth_{name}.png").convert("RGBA")
    dst = os.path.join(OUT, "textures", "block", f"sweet_cake_{name}.png")
    apply_luma(img, EARTH_REF, SWEET).save(dst)
    print(f"saved: {dst}")

# 甜蜜蛋糕物品图标：从 TCon earth 2D 蛋糕图标按亮度映射
img = Image.open(f"{TC}\\textures\\item\\food\\earth_cake.png").convert("RGBA")
dst = os.path.join(OUT, "textures", "item", "sweet_cake.png")
apply_luma(img, EARTH_REF, SWEET).save(dst)
print(f"saved: {dst}")

# 甜蜜蛋糕片：白点与方块一致（直接用甜蜜颜色染色）
dst = os.path.join(OUT, "textures", "item", "slice_of_sweet_cake.png")
apply_convert(fd_slice, tuple(SWEET[i] / 255 for i in range(3))).save(dst)
print(f"saved: {dst}")
