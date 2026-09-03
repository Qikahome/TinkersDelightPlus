"""将 TCon slimy_roots 贴图按亮度映射染成甜蜜粉(SWEET #F27FA5)，生成 sweet_slime_roots 贴图。

与 recolor_cake.py 同一思路：factor = 像素亮度 / 源主色亮度，逐通道乘目标色轴，
阴影随之变深粉，避免直接乘色残留源色相。
"""
from collections import Counter

from PIL import Image

SRC_DIR = r"C:\Users\Xuji\Documents\GitHub\TinkersConstruct\src\main\resources\assets\tconstruct\textures\block\wood\enderbark"
DST_DIR = r"C:\Users\Xuji\Documents\GitHub\TinkersDelightPlus\src\main\resources\assets\tinkers_delight_plus\textures\block"
TARGET = (242, 127, 165)  # SWEET 粉


def luminance(px):
    return 0.299 * px[0] + 0.587 * px[1] + 0.114 * px[2]


def modal_color(img):
    """非透明像素中出现最多的颜色，作为"主色/基准亮度"的参考。"""
    counts = Counter()
    for px in img.getdata():
        if px[3] > 0:
            counts[px[:3]] += 1
    return counts.most_common(1)[0][0]


def recolor(name):
    src = Image.open(f"{SRC_DIR}\\{name}.png").convert("RGBA")
    ref = modal_color(src)
    ref_lum = luminance(ref)
    out = Image.new("RGBA", src.size)
    src_px = src.load()
    out_px = out.load()
    for y in range(src.height):
        for x in range(src.width):
            p = src_px[x, y]
            if p[3] == 0:
                out_px[x, y] = (0, 0, 0, 0)
            else:
                f = luminance(p) / ref_lum
                out_px[x, y] = (
                    min(255, round(TARGET[0] * f)),
                    min(255, round(TARGET[1] * f)),
                    min(255, round(TARGET[2] * f)),
                    p[3],
                )
    out.save(f"{DST_DIR}\\sweet_slime_roots{'_top' if '_top' in name else ''}.png")


recolor("slimy_roots")
recolor("slimy_roots_top")
print("done")
