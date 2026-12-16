"""Tekent de moderne onderzeeer (base3.png) en zijn voorgrond (subfront3.png) voor de Onderzeeertijd.
Gebruik: python3 teken_onderzeeer.py  (schrijft de plaatjes naast dit script; kopieer ze naar textures/navy)."""
import sys, math
import os
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', 'troepboten'))
from boatlib import *
from PIL import Image, ImageDraw, ImageFont
W, H = 640, 420
cv = Canvas(W, H)
STEEL_L, STEEL, STEEL_D = hexc('#7d8b99'), hexc('#4b5866'), hexc('#2b333d')
RED, RED_D = hexc('#9b3a2f'), hexc('#5e1f19')
WL = 294            # waterlijn (30% van onder)
top, bot = 206, 356
cy = (top + bot) / 2
# ---- romp: lange capsule, achter taps
def hull_pts():
    pts = []
    # bovenkant van achter (x=40) naar voor
    pts += bez((40, cy - 8), (70, top + 10), (120, top), (170, top), 20)
    pts += [(170 + (520 - 170) * i / 20, top) for i in range(1, 21)]
    pts += bez((520, top), (600, top), (628, cy - 30), (628, cy + 5), 20)[1:]
    pts += bez((628, cy + 5), (628, bot - 10), (590, bot), (520, bot), 20)[1:]
    pts += [(520 - (520 - 170) * i / 20, bot) for i in range(1, 21)]
    pts += bez((170, bot), (120, bot), (70, bot - 12), (40, cy + 8), 20)[1:]
    return pts
hull = hull_pts()
# staartvin (achter) en roer, achter de romp
cv.poly([(70, cy - 10), (96, 150), (130, 150), (128, top + 6)], STEEL, OUT, 5)
cv.poly([(70, cy + 10), (96, 410), (130, 410), (128, bot - 6)], STEEL_D, OUT, 5)
# schroef-mantel (pump-jet)
cv.poly([(14, cy - 26), (48, cy - 34), (48, cy + 34), (14, cy + 26)], hexc('#2f3740'), OUT, 5)
cv.line([(22, cy - 24), (22, cy + 24)], hexc('#59646f'), 3)
cv.line([(34, cy - 28), (34, cy + 28)], hexc('#59646f'), 3)
# romp met verloop
cv.vgrad(hull, STEEL_L, STEEL_D, top, bot)
lay = cv.layer()
# rode onderkant onder de waterlijn
cv.line([(0, WL + 40), (W, WL + 40)], RED, 80, layer=lay)
cv.line([(0, WL + 1), (W, WL + 1)], RED_D, 4, layer=lay)
# lichte glimlijn bovenop
cv.line([(150, top + 14), (560, top + 14)], (190, 205, 220, 150), 5, layer=lay)
# paneelnaden
for x in (200, 290, 420, 500):
    cv.line([(x, top + 22), (x, WL - 4)], (20, 26, 32, 120), 2, layer=lay)
cv.line([(120, cy - 6), (600, cy - 6)], (20, 26, 32, 90), 2, layer=lay)
# diepgangsmerkjes bij de boeg
for i in range(4):
    yy = WL - 10 - i * 14
    cv.line([(586, yy), (598, yy)], (235, 240, 245, 230), 3, layer=lay)
# ---- extra details op de romp
import random
rnd = random.Random(7)
# rubberen tegels (zoals op een echte onderzeeer): zacht raster
for ty in range(top + 34, WL - 8, 13):
    off = 0 if ((ty - top) // 13) % 2 else 9
    for tx in range(60 + off, 625, 18):
        v = rnd.randint(0, 22)
        cv.line([(tx, ty), (tx + 17, ty)], (18, 24, 30, 50), 1.2, layer=lay)
        cv.line([(tx, ty), (tx, ty + 12)], (18, 24, 30, 40), 1.2, layer=lay)
        cv.line([(tx + 1, ty + 1.6), (tx + 16, ty + 1.6)], (220, 230, 240, 22 + v), 1, layer=lay)
# zwarte band rond de waterlijn met een dun wit lijntje
cv.line([(0, WL - 4), (W, WL - 4)], (22, 24, 28, 235), 7, layer=lay)
cv.line([(0, WL - 8.5), (W, WL - 8.5)], (210, 216, 222, 150), 1.6, layer=lay)
# klinknagels langs de naden
for x in (200, 290, 420, 500):
    for yy in range(top + 30, WL - 14, 11):
        cv.ellipse(x - 5, yy, 1.5, 1.5, (26, 30, 36, 220), None, 0, layer=lay)
        cv.ellipse(x - 5.5, yy - .5, .7, .7, (215, 224, 232, 220), None, 0, layer=lay)
# vuil- en roestsporen onder de spatgaten
for x in range(180, 520, 26):
    ln = rnd.randint(14, 40)
    col = (110, 62, 34, 80) if rnd.random() < .45 else (20, 24, 30, 75)
    cv.line([(x + 6, top + 31), (x + 6 + rnd.uniform(-1.5, 1.5), top + 31 + ln)], col, rnd.uniform(2, 4), layer=lay)
# torpedobuisdeuren bij de boeg
for ty in (cy - 16, cy + 10):
    cv.ellipse(598, ty, 9, 6, (30, 36, 44, 255), None, 0, layer=lay)
    cv.ellipse(597, ty - 1, 6.5, 3.8, (78, 88, 100, 255), None, 0, layer=lay)
cv.line([(560, top + 20), (604, top + 24)], (24, 30, 38, 120), 2, layer=lay)
# zeepokken en algen net onder de waterlijn
for _ in range(110):
    x = rnd.uniform(60, 620); y = rnd.uniform(WL + 2, WL + 20)
    col = (60, 96, 50, rnd.randint(110, 180)) if rnd.random() < .6 else (196, 186, 164, 160)
    cv.ellipse(x, y, rnd.uniform(.8, 2.2), rnd.uniform(.6, 1.6), col, None, 0, layer=lay)
cv.paste(lay, cv.mask(hull))
cv.line(hull + [hull[0]], OUT, 6)
# voorste duikroer bij de boeg
cv.poly([(522, top + 40), (572, top + 36), (578, top + 44), (522, top + 50)], STEEL, OUT, 4)
cv.line([(528, top + 42), (568, top + 39)], (200, 214, 228, 170), 2)
# ---- loopdek bovenop met reling
deck = [(160, top - 10), (540, top - 10), (548, top + 2), (152, top + 2)]
cv.poly(deck, hexc('#66737f'), OUT, 4)
for x in range(170, 535, 14):
    cv.line([(x, top - 8), (x + 5, top)], (40, 48, 56, 170), 2)
# spatgaten in de romp (modern detail)
for x in range(180, 520, 26):
    cv.poly([(x, top + 26), (x + 12, top + 26), (x + 12, top + 31), (x, top + 31)], hexc('#1c2228'), None, 0)
# reling: paaltjes met staaldraad
for x in range(170, 290, 30):
    cv.line([(x, top - 10), (x, top - 30)], OUT, 4); cv.line([(x, top - 10), (x, top - 30)], hexc('#c9d1d8'), 2)
cv.line([(170, top - 30), (290, top - 30)], hexc('#c9d1d8'), 2)
for x in range(440, 541, 30):
    cv.line([(x, top - 10), (x, top - 30)], OUT, 4); cv.line([(x, top - 10), (x, top - 30)], hexc('#c9d1d8'), 2)
cv.line([(440, top - 30), (530, top - 30)], hexc('#c9d1d8'), 2)
# ---- commandotoren (sail)
sx0, sx1, sy = 300, 392, 96
sail = bez((sx0, top - 8), (sx0 - 4, sy + 40), (sx0 + 6, sy), (sx0 + 30, sy), 16) + \
       [(sx1 - 14, sy)] + bez((sx1 - 14, sy), (sx1 + 2, sy), (sx1 + 6, sy + 30), (sx1 + 10, top - 8), 16)[1:]
cv.vgrad(sail, STEEL_L, STEEL, sy, top)
lay = cv.layer()
cv.line([(sx0 + 8, sy + 10), (sx1 - 4, sy + 10)], (200, 214, 228, 150), 4, layer=lay)
cv.paste(lay, cv.mask(sail))
cv.line(sail, OUT, 6)
# brugramen
for i in range(3):
    x = sx1 - 30 + i * 9
    cv.poly([(x, sy + 14), (x + 7, sy + 14), (x + 7, sy + 22), (x, sy + 22)], hexc('#9fe3f5'), OUT, 2)
# torenroeren (fairwater planes)
cv.poly([(sx0 + 24, sy + 52), (sx1 + 34, sy + 48), (sx1 + 36, sy + 58), (sx0 + 24, sy + 62)], STEEL, OUT, 5)
# wit nummer
num = Canvas(1, 1)
font = None
for f in ['/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf', '/usr/share/fonts/dejavu/DejaVuSans-Bold.ttf']:
    try: font = ImageFont.truetype(f, 30 * S); break
    except Exception: pass
d = ImageDraw.Draw(cv.img)
if font:
    d.text(((sx0 + 20) * S, (sy + 72) * S), "07", fill=(240, 244, 248, 255), font=font, stroke_width=2 * S, stroke_fill=OUT)
# masten op de toren: periscoop, antenne, radarkoepel
cv.line([(sx0 + 30, sy), (sx0 + 30, sy - 46)], OUT, 8); cv.line([(sx0 + 30, sy), (sx0 + 30, sy - 46)], hexc('#8a96a3'), 4)
cv.poly([(sx0 + 24, sy - 46), (sx0 + 46, sy - 46), (sx0 + 46, sy - 34), (sx0 + 24, sy - 34)], hexc('#59646f'), OUT, 3)
cv.ellipse(sx0 + 44, sy - 40, 3, 3, hexc('#9fe3f5'), OUT, 1.5)
cv.line([(sx0 + 56, sy), (sx0 + 56, sy - 70)], OUT, 5); cv.line([(sx0 + 56, sy), (sx0 + 56, sy - 70)], hexc('#c9d1d8'), 2.5)
cv.ellipse(sx0 + 56, sy - 72, 4, 4, hexc('#ff5a3a'), OUT, 2)
cv.line([(sx1 - 16, sy), (sx1 - 16, sy - 20)], OUT, 6); cv.line([(sx1 - 16, sy), (sx1 - 16, sy - 20)], hexc('#8a96a3'), 3)
cv.ellipse(sx1 - 16, sy - 28, 11, 9, hexc('#e8edf2'), OUT, 3)
cv.line([(sx1 - 24, sy - 30), (sx1 - 8, sy - 30)], (150, 165, 180, 255), 1.5)
# oranje teamvlaggetje met bot aan de antenne (zoals de andere tijdperken)
fx, fy = sx0 + 58, sy - 66
cv.poly([(fx, fy), (fx + 34, fy + 3), (fx + 30, fy + 11), (fx + 34, fy + 19), (fx, fy + 18)], hexc('#f07a2a'), OUT, 3)
cv.line([(fx + 8, fy + 9), (fx + 24, fy + 10)], hexc('#f6ecd2'), 3)
for p in ((fx + 8, fy + 9), (fx + 24, fy + 10)):
    for o in (-1, 1): cv.ellipse(p[0], p[1] + o * 2.2, 2.2, 2.2, hexc('#f6ecd2'), None, 0)
# schaduw onder het loopdek
lay = cv.layer(); cv.line([(158, top + 6), (544, top + 6)], (10, 14, 18, 110), 6, layer=lay); cv.paste(lay, cv.mask(hull))
# glimrand bovenop de romp (licht van de zon)
lay = cv.layer()
cv.line([(x, y + 4) for x, y in hull_pts()[:62]], (230, 238, 246, 120), 4, layer=lay)
cv.paste(lay, cv.mask(hull))
# luik op het dek
cv.ellipse(230, top - 12, 14, 5, hexc('#5b6672'), OUT, 3)
cv.ellipse(480, top - 12, 12, 4.5, hexc('#5b6672'), OUT, 3)
# ladder op de toren
for i in range(5):
    yy = sy + 40 + i * 12
    cv.line([(sx1 - 6, yy), (sx1 + 2, yy)], hexc('#c9d1d8'), 2.5)
cv.line([(sx1 - 6, sy + 36), (sx1 - 6, top - 10)], OUT, 2.5)
# oranje reddingsboei aan de toren
cv.ellipse(sx1 - 24, sy + 40, 10, 10, hexc('#f07a2a'), OUT, 3)
cv.ellipse(sx1 - 24, sy + 40, 4.5, 4.5, STEEL, OUT, 2)
for ang in (45, 135, 225, 315):
    xx = sx1 - 24 + 7 * math.cos(math.radians(ang)); yy = sy + 40 + 7 * math.sin(math.radians(ang))
    cv.ellipse(xx, yy, 2.4, 2.4, hexc('#f6f6f6'), None, 0)
# staartvin: glans, naad, klinknagels en een witte punt
cv.line([(100, 156), (124, 156)], (200, 214, 228, 200), 3)
cv.line([(84, 180), (128, 180)], (24, 30, 38, 150), 2)
for x in range(92, 126, 8): cv.ellipse(x, 186, 1.6, 1.6, (214, 222, 230, 255), (26, 30, 36, 255), 1)
cv.poly([(97, 151), (129, 151), (129, 158), (99, 158)], hexc('#e9edf1'), OUT, 2)
# pump-jet: ribben en glans
for yy in range(int(cy - 20), int(cy + 22), 8):
    cv.line([(16, yy), (46, yy - 1)], (90, 102, 114, 200), 1.5)
cv.line([(18, cy - 22), (44, cy - 29)], (190, 202, 214, 160), 2)
# toren: naden, klinknagels, glans, navigatielichten en een deurtje
lay = cv.layer()
for yy in (sy + 34, sy + 66):
    cv.line([(sx0, yy), (sx1 + 6, yy)], (22, 28, 34, 130), 2, layer=lay)
    for x in range(sx0 + 6, sx1, 9):
        cv.ellipse(x, yy + 4, 1.3, 1.3, (214, 222, 230, 220), None, 0, layer=lay)
cv.line([(sx0 + 10, sy + 8), (sx0 + 10, top - 12)], (230, 238, 246, 70), 3, layer=lay)
for x in range(sx0 + 14, sx1, 22):
    cv.line([(x, sy + 70), (x + rnd.uniform(-1, 1), sy + 70 + rnd.randint(10, 24))], (100, 58, 34, 70), 2.5, layer=lay)
cv.paste(lay, cv.mask(sail))
cv.ellipse(sx0 + 6, sy + 30, 3, 3, hexc('#ff4b3a'), OUT, 1.5)
cv.ellipse(sx1 + 3, sy + 30, 3, 3, hexc('#3dff8a'), OUT, 1.5)
# klampen op het dek
for x in (200, 470, 520):
    cv.poly([(x - 6, top - 13), (x + 6, top - 13), (x + 4, top - 10), (x - 4, top - 10)], hexc('#9aa6b1'), OUT, 1.5)
# antislip-streepjes op het dek
lay = cv.layer()
for x in range(166, 540, 6):
    cv.line([(x, top - 6), (x + 3, top - 3)], (190, 200, 210, 60), 1, layer=lay)
cv.paste(lay, cv.mask(deck))
img = cv.result()

# ---- schilderstijl zoals de rest van de game: metaaltextuur van de oude onderzeeer,
#      warm zonlicht van rechtsboven en koele schaduw onderaan
import numpy as np
sheet = Image.open(os.path.join(HERE, '..', '..', 'src/main/resources/textures/navy/era3.png')).convert('RGBA')
old = sheet.crop((1570, 0, sheet.width, sheet.height)); old = old.crop(old.split()[3].point(lambda v: 255 if v > 90 else 0).getbbox())
ow, oh = old.size
patch = old.crop((int(.50 * ow), int(.79 * oh), int(.66 * ow), int(.86 * oh))).convert('RGB')
tex = np.array(patch).astype(float).mean(2)
tex = tex / tex.mean()
th, tw = tex.shape
full = np.ones((img.height + th, img.width + tw))
for yy in range(0, img.height + 1, th):
    for xx in range(0, img.width + 1, tw):
        t_ = tex[:, ::-1] if (xx // tw + yy // th) % 2 else tex
        full[yy:yy + th, xx:xx + tw] = t_
full = full[:img.height, :img.width]
arr = np.array(img).astype(float)
rgb = arr[:, :, :3]
sat = rgb.max(2) - rgb.min(2)
steel = (sat < 45) & (rgb.max(2) > 40) & (arr[:, :, 3] > 0)
k = 1 + 1.1 * (full - 1)                                    # textuur iets sterker dan het origineel
rgb[steel] *= k[steel][:, None]
# zonlicht (warm) van rechtsboven, schaduw (koel) onderaan
yy, xx = np.mgrid[0:img.height, 0:img.width]
light = np.clip(1 - yy / img.height * 1.4, 0, 1) * np.clip(xx / img.width, 0, 1)
rgb += (light * 38)[:, :, None] * np.array([1.0, .62, .32])[None, None, :] * steel[:, :, None]
shade = np.clip((yy / img.height - .45) * 1.6, 0, 1)
rgb -= (shade * 40)[:, :, None] * np.array([.55, .45, .25])[None, None, :] * steel[:, :, None]
arr[:, :, :3] = np.clip(rgb, 0, 255)
img = Image.fromarray(arr.astype('uint8'))
a = img.split()[3].point(lambda v: 255 if v > 90 else 0); img = img.crop(a.getbbox())
bb = a.getbbox()
img.save(os.path.join(HERE, 'base3.png')); print('size', img.size, 'bbox', bb)
# voorgrond: alles onder de bovenkant van het loopdek (daar verdwijnen de turretpalen achter)
deck_y = (top + 2) - bb[1]
import numpy as np
UNDER = .38   # deel van de hoogte onder water (moet gelijk zijn aan TextureArt.SUB_UNDER)
water_y = int(img.height * (1 - UNDER))
fa = np.array(img); fa[:deck_y, :, 3] = 0; fa[water_y:, :, 3] = 0
Image.fromarray(fa).save(os.path.join(HERE, 'subfront3.png'))
print('deck fraction', deck_y / img.height, 'post bottom', (deck_y + 10) / img.height)
print('sail x fraction', (300 - bb[0]) / img.width, (392 - bb[0]) / img.width)
bg = Image.open(os.path.join(HERE, '..', '..', 'src/main/resources/textures/navy/background3.png')).convert('RGBA').resize((1280, 720))
w = 210; h = int(w * img.height / img.width)
sub = img.resize((w, h), Image.LANCZOS)
# zoals submerged(): onderste 30% blauwig en doorschijnend
import numpy as np
under = int(h * .38)
water_y = 720 - (235 - 4)
tint = np.array(sub).astype(float); tint[:, :, 0] *= .35; tint[:, :, 1] *= .6; tint[:, :, 2] *= .75; tint[:, :, 3] *= .45
bg.alpha_composite(Image.fromarray(tint.astype('uint8')), (8, water_y - (h - under)))
bg.alpha_composite(sub.crop((0, 0, w, h - under)), (8, water_y - (h - under)))
bg.crop((0, 250, 420, 560)).resize((840, 620)).save(os.path.join(HERE, 'voorbeeld.png'))
