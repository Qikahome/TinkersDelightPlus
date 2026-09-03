import math

from PIL import Image, ImageDraw

SIZE = 16
CENTER = 8.0
OUTER = 7.2
INNER = 3.4
COLOR = (255, 224, 102, 255)   # 亮金黄
EDGE = (255, 200, 60, 255)     # 边缘偏橙
HILIGHT = (255, 242, 160, 255) # 高光


def star_points(cx, cy, outer, inner, n=5):
    pts = []
    for i in range(n * 2):
        r = outer if i % 2 == 0 else inner
        a = -math.pi / 2 + i * math.pi / n
        pts.append((cx + r * math.cos(a), cy + r * math.sin(a)))
    return pts


img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
d = ImageDraw.Draw(img)
d.polygon(star_points(CENTER, CENTER + 0.5, OUTER, INNER), fill=EDGE)
d.polygon(star_points(CENTER, CENTER + 0.5, OUTER - 1.0, INNER + 0.3), fill=COLOR)
# 顶部高光小三角
d.polygon([(8, 0.5), (11, 3.5), (5, 3.5)], fill=HILIGHT)

path = r"c:\Users\Xuji\Documents\GitHub\TinkersDelightPlus\src\main\resources\assets\tinkers_delight_plus\textures\item\light_candy.png"
img.save(path)
r_t = g_t = b_t = cnt = 0
for y in range(SIZE):
    for x in range(SIZE):
        r, g, b, a = img.getpixel((x, y))
        if a > 0:
            r_t += r; g_t += g; b_t += b; cnt += 1
print(f"light_candy: {SIZE}x{SIZE} avg=({r_t//cnt},{g_t//cnt},{b_t//cnt})")
