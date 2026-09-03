# -*- coding: utf-8 -*-
"""临时脚本：贴图转灰度（Rec.709 亮度），输出 pot_body.png"""
from PIL import Image

src = r"c:\Users\Xuji\Documents\GitHub\TinkersDelightPlus\src\main\resources\assets\tinkers_delight_plus\textures\item\710431C47C214717DF273315E02B0DC2.png"
dst = r"c:\Users\Xuji\Documents\GitHub\TinkersDelightPlus\src\main\resources\assets\tinkers_delight_plus\textures\item\cooking_pot\pot_body.png"

img = Image.open(src).convert("RGBA")
px = img.load()
w, h = img.size
out = Image.new("RGBA", (w, h), (0, 0, 0, 0))
opx = out.load()
for y in range(h):
    for x in range(w):
        r, g, b, a = px[x, y]
        if a == 0:
            continue
        gray = int(0.299 * r + 0.587 * g + 0.114 * b)
        opx[x, y] = (gray, gray, gray, a)

import os
os.makedirs(os.path.dirname(dst), exist_ok=True)
out.save(dst)
print("saved:", dst)

# 校验输出
chk = Image.open(dst).convert("RGBA").load()
vals = sorted({chk[x, y][0] for y in range(h) for x in range(w) if chk[x, y][3]})
print("distinct gray levels:", len(vals), "min", vals[0], "max", vals[-1])
