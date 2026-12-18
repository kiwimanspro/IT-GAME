"""Tekent de plaatjes voor de random events (vulkaan, bliksem, kraken, nuke, alien).
Gebruik: python3 -I teken_events.py <uitvoermap>"""
import sys, os, math, random
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', 'troepboten'))
from boatlib import *
from PIL import Image, ImageFilter, ImageDraw, ImageChops
OUTDIR = sys.argv[1] if len(sys.argv) > 1 else HERE
import numpy as np
# Schilderstijl zoals de rest van de game: textuur van een bestaand plaatje, licht van rechtsboven,
# schaduw onderaan en een lichte rand aan de bovenkant van elke vorm.
_sheet = Image.open(os.path.join(HERE, '..', '..', 'src/main/resources/textures/navy/era3.png')).convert('RGBA')
_old = _sheet.crop((1570, 0, _sheet.width, _sheet.height))
_old = _old.crop(_old.split()[3].point(lambda v: 255 if v > 90 else 0).getbbox())
_ow, _oh = _old.size
_patch = np.array(_old.crop((int(.50 * _ow), int(.79 * _oh), int(.66 * _ow), int(.86 * _oh))).convert('RGB')).astype(float).mean(2)
_patch = _patch / _patch.mean()
def painterly(img, strength=1.0, light=True):
    a = np.array(img).astype(float); h, w = a.shape[:2]
    th, tw = _patch.shape; tex = np.ones((h + th, w + tw))
    for yy in range(0, h + 1, th):
        for xx in range(0, w + 1, tw):
            tex[yy:yy + th, xx:xx + tw] = _patch[:, ::-1] if (xx // tw + yy // th) % 2 else _patch
    tex = tex[:h, :w]
    rgb = a[..., :3]; alpha = a[..., 3]
    body = (alpha > 200) & (rgb.max(2) > 45)                      # niet de donkere omlijning
    rgb[body] *= (1 + strength * .9 * (tex[body] - 1))[:, None]
    if light:
        Y, X = np.mgrid[0:h, 0:w]
        warm = np.clip(1 - Y / h * 1.5, 0, 1) * np.clip(X / w * 1.2, 0, 1)
        rgb += (warm * 34 * strength)[..., None] * np.array([1, .7, .4]) * body[..., None]
        shade = np.clip((Y / h - .5) * 1.6, 0, 1)
        rgb -= (shade * 36 * strength)[..., None] * np.array([.6, .5, .35]) * body[..., None]
        # lichte rand bovenaan elke vorm
        m = Image.fromarray((body * 255).astype('uint8'))
        down = np.array(m.transform(m.size, Image.AFFINE, (1, 0, 0, 0, 1, -3))) > 0
        rim = body & ~down
        rgb[rim] = rgb[rim] * .55 + np.array([255, 240, 215]) * .45
    a[..., :3] = np.clip(rgb, 0, 255)
    return Image.fromarray(a.astype('uint8'))
def save(img, name, paint=True, strength=1.0):
    if paint: img = painterly(img, strength)
    img.save(os.path.join(OUTDIR, name)); print(name, img.size)
def glow(img, radius, color):
    a = img.split()[3].filter(ImageFilter.GaussianBlur(radius))
    g = Image.new('RGBA', img.size, color); g.putalpha(a.point(lambda v: int(v * color[3] / 255)))
    out = Image.new('RGBA', img.size); out.alpha_composite(g); out.alpha_composite(img); return out

# ---- vuurbal (vulkaan): staart naar boven-links, bal onderaan rechts
cv = Canvas(160, 160)
rnd = random.Random(3)
for i, (col, r) in enumerate(((hexc('#ff4a1a', 140), 34), (hexc('#ff9a2a', 170), 26), (hexc('#ffd84a', 200), 16))):
    pts = [(118, 118)]
    cv.poly([(20 + i * 6, 14 + i * 6), (118 - r, 118 - r * .2), (118 + r * .2, 118 - r)], col, None, 0)
cv.ellipse(112, 112, 30, 30, hexc('#5a2a1a'), OUT, 5)                 # gloeiende steen
lay = cv.layer()
for _ in range(14):
    x, y = rnd.uniform(90, 134), rnd.uniform(90, 134)
    cv.line([(x, y), (x + rnd.uniform(-8, 8), y + rnd.uniform(-8, 8))], hexc('#ff7a1a', 230), rnd.uniform(2, 4), layer=lay)
cv.paste(lay, cv.mask([(82, 82), (142, 82), (142, 142), (82, 142)]))
cv.ellipse(104, 104, 9, 7, hexc('#ffcf5a', 230), None, 0)
save(glow(painterly(cv.result()), 6, (255, 120, 30, 200)), 'event_fireball.png', paint=False)

# ---- bliksemschicht (verticaal, van boven naar beneden)
W, H = 90, 520
cv = Canvas(W, H)
rnd = random.Random(5)
pts = [(45, 0)]
y = 0
while y < H - 10:
    y = min(H - 2, y + rnd.uniform(28, 52)); pts.append((45 + rnd.uniform(-26, 26), y))
cv.line(pts, hexc('#3a6cff', 160), 16)
cv.line(pts, hexc('#a8d8ff'), 8)
cv.line(pts, hexc('#ffffff'), 3.5)
for k in (2, 5):                                                     # zijtakken
    a = pts[k]; b = (a[0] + rnd.choice((-1, 1)) * 30, a[1] + 50)
    cv.line([a, b], hexc('#a8d8ff'), 4); cv.line([a, b], hexc('#ffffff'), 1.6)
save(glow(cv.result(), 8, (120, 180, 255, 220)), 'event_lightning.png', paint=False)

def offset(pts, w0, w1):
    L, R = [], []
    for i in range(len(pts)):
        p = pts[i]; q = pts[min(i + 1, len(pts) - 1)] if i < len(pts) - 1 else pts[i - 1]
        dx, dy = q[0] - p[0], q[1] - p[1]
        if i == len(pts) - 1: dx, dy = -dx, -dy
        n = math.hypot(dx, dy) or 1; nx, ny = -dy / n, dx / n
        w = w0 + (w1 - w0) * i / (len(pts) - 1)
        L.append((p[0] + nx * w, p[1] + ny * w)); R.append((p[0] - nx * w, p[1] - ny * w))
    return L + R[::-1]

def resample(sp, step=2.0):
    out = [sp[0]]
    for q in sp[1:]:
        p0 = out[-1]; d = math.hypot(q[0] - p0[0], q[1] - p0[1])
        n = int(d // step)
        for k in range(1, n + 1):
            out.append((p0[0] + (q[0] - p0[0]) * k / max(n, 1), p0[1] + (q[1] - p0[1]) * k / max(n, 1)))
        if n == 0: out.append(q)
    return out

def arm(sp, w0, w1, side, sucker_side=1):
    """Ronde tentakel: buis met schaduw aan de zuignapkant, glanslijn, rimpels en zuignappen in twee rijen."""
    sp = resample(sp, 1.5)
    n = len(sp)
    rad = [w0 + (w1 - w0) * i / (n - 1) for i in range(n)]
    def normal(i):
        q0 = sp[max(0, i - 1)]; q1 = sp[min(n - 1, i + 1)]
        dx, dy = q1[0] - q0[0], q1[1] - q0[1]; L = math.hypot(dx, dy) or 1
        return -dy / L * sucker_side, dx / L * sucker_side
    # omlijning en basiskleur
    for i in range(n):
        cv.ellipse(sp[i][0], sp[i][1], rad[i] + 2.6, rad[i] + 2.6, OUT, None, 0)
    m = Image.new('L', cv.img.size, 0); md = ImageDraw.Draw(m)
    for i in range(n):
        x, y, r = sp[i][0] * S, sp[i][1] * S, rad[i] * S
        md.ellipse((x - r, y - r, x + r, y + r), fill=255)
    lay = cv.layer()
    for i in range(n):
        cv.ellipse(sp[i][0], sp[i][1], rad[i], rad[i], SKIN, None, 0, layer=lay)
    for i in range(n):                                                   # schaduw aan de onderkant
        nx, ny = normal(i)
        cv.ellipse(sp[i][0] + nx * rad[i] * .45, sp[i][1] + ny * rad[i] * .45, rad[i] * .7, rad[i] * .7, hexc('#5e1c56', 255), None, 0, layer=lay)
    for i in range(n):                                                   # lichte bovenkant
        nx, ny = normal(i)
        cv.ellipse(sp[i][0] - nx * rad[i] * .45, sp[i][1] - ny * rad[i] * .45, rad[i] * .42, rad[i] * .42, hexc('#de86ba', 255), None, 0, layer=lay)
    glans = [(sp[i][0] - normal(i)[0] * rad[i] * .55, sp[i][1] - normal(i)[1] * rad[i] * .55) for i in range(0, n - 6)]
    cv.line(glans, hexc('#ffd6ec', 170), max(1.4, w0 * .14), layer=lay)
    for i in range(6, n - 6, 9):                                         # rimpels dwars over de tentakel
        nx, ny = normal(i); r = rad[i]
        a = (sp[i][0] - nx * r * .9, sp[i][1] - ny * r * .9); b = (sp[i][0] + nx * r * .2, sp[i][1] + ny * r * .2)
        cv.line([a, b], hexc('#4e1848', 110), 1.3, layer=lay)
    lay.putalpha(ImageChops.multiply(lay.split()[3], m)); cv.img.alpha_composite(lay)
    # zuignappen: twee rijen, groot bij de basis en klein bij de punt
    k = 0
    for i in range(4, n - 4, 7):
        nx, ny = normal(i); r = rad[i]
        off = .62 if k % 2 == 0 else .3
        x, y = sp[i][0] + nx * r * off, sp[i][1] + ny * r * off
        sr = max(1.6, r * .32)
        cv.ellipse(x, y, sr, sr * .85, hexc('#f6d2e4'), OUT, 1.6)
        cv.ellipse(x, y + sr * .1, sr * .55, sr * .45, hexc('#9a4a7a'), None, 0)
        cv.ellipse(x - sr * .35, y - sr * .35, sr * .22, sr * .18, hexc('#ffffff'), None, 0)
        k += 1

# ---- tentakel (van onder naar boven, gekruld bovenaan): zelfde ronde tentakel als bij de kraken
SKIN_L, SKIN, SKIN_D = hexc('#d06aa8'), hexc('#9a3c80'), hexc('#4e1848')
cv = Canvas(110, 260)
spine = bez((55, 258), (80, 180), (20, 110), (62, 40), 40) + bez((62, 40), (80, 12), (40, 6), (36, 26), 12)[1:]
arm(spine, 20, 4, 1, 1)
save(cv.result(), 'event_tentacle.png', strength=.5)

# ---- kraken: kop met ogen, daaronder het lijf met de bek en de aanzet van de tentakels
cv = Canvas(360, 400)
rnd = random.Random(11)
SKIN_L, SKIN, SKIN_D = hexc('#d06aa8'), hexc('#9a3c80'), hexc('#4e1848')
# lange tentakels achter het lijf, aan beide kanten omhoog gekruld
for side in (-1, 1):
    bx = 180 + side * 70
    sp = bez((bx, 400), (bx + side * 90, 330), (bx + side * 110, 200), (bx + side * 70, 150), 26)
    sp += bez((bx + side * 70, 150), (bx + side * 50, 120), (bx + side * 80, 100), (bx + side * 92, 120), 10)[1:]
    arm(sp, 20, 3.5, side, -side)
# twee armen uit de flanken (achter het lijf), naar buiten en dan naar beneden het water in
for side in (-1, 1):
    bx = 180 + side * 80
    sp = bez((bx, 250), (bx + side * 62, 236), (bx + side * 86, 300), (bx + side * 72, 356), 22)
    sp += bez((bx + side * 72, 356), (bx + side * 64, 388), (bx + side * 82, 398), (bx + side * 88, 382), 8)[1:]
    arm(sp, 17, 4, side, -side)
# lijf (breder onderaan) met kop
body = bez((70, 400), (48, 300), (70, 200), (82, 150), 20) + bez((82, 150), (96, 40), (150, 18), (180, 18), 24)[1:] \
     + bez((180, 18), (210, 18), (264, 40), (278, 150), 24)[1:] + bez((278, 150), (290, 200), (312, 300), (290, 400), 20)[1:]
cv.vgrad(body, SKIN_L, SKIN_D, 18, 400)
lay = cv.layer()
# rond lijf: zijkanten donkerder, midden lichter
for k in range(28):
    t = k / 27
    xl = 50 + t * 60; xr = 310 - t * 60
    a = int(200 * (1 - t) ** 1.6)
    cv.line([(xl, 0), (xl, 400)], hexc('#3a0e38', a), 2.6, layer=lay)
    cv.line([(xr, 0), (xr, 400)], hexc('#3a0e38', int(a * .7)), 2.6, layer=lay)
# lichtere buik onder de ogen
for k in range(10):
    cv.ellipse(180, 320, 74 - k * 6, 70 - k * 5, hexc('#f0a8d0', 14), None, 0, layer=lay)
# zachte, gebogen plooien bovenop de kop (in plaats van rechte strepen)
for k in range(6):
    xx = 112 + k * 27
    c = bez((xx, 44 + abs(k - 2.5) * 8), (xx - 10, 76), (xx + 8, 108), (xx - 4, 138), 18)
    cv.line(c, hexc('#4e1848', 80), 3.5, layer=lay)
    cv.line([(x + 3.5, y + 1) for x, y in c], hexc('#f6b8dc', 80), 1.8, layer=lay)
# adertjes
for _ in range(9):
    x, y = rnd.uniform(90, 270), rnd.uniform(60, 330)
    pts = [(x, y)]
    for _ in range(5):
        x += rnd.uniform(-9, 9); y += rnd.uniform(6, 14); pts.append((x, y))
    cv.line(pts, hexc('#5a1a52', 70), 1.4, layer=lay)
# vlekken met donker hart (kleurcellen), groot en klein
for _ in range(46):
    x, y = rnd.uniform(86, 274), rnd.uniform(36, 384)
    r = rnd.uniform(2.5, 8)
    cv.ellipse(x, y, r, r * .8, hexc('#eca6cc', 140), None, 0, layer=lay)
    cv.ellipse(x + r * .2, y + r * .2, r * .5, r * .4, hexc('#6e2260', 140), None, 0, layer=lay)
for _ in range(500):
    x, y = rnd.uniform(70, 290), rnd.uniform(24, 398)
    cv.ellipse(x, y, .9, .9, hexc('#2e0a2a', 70) if rnd.random() < .6 else hexc('#ffd0ea', 70), None, 0, layer=lay)
# wratjes met een glimlichtje
for _ in range(22):
    x, y = rnd.uniform(96, 264), rnd.uniform(40, 140)
    r = rnd.uniform(2.2, 4)
    cv.ellipse(x + 1, y + 1, r, r, hexc('#5e1c56', 140), None, 0, layer=lay)
    cv.ellipse(x, y, r, r, hexc('#c060a0', 255), None, 0, layer=lay)
    cv.ellipse(x - r * .35, y - r * .35, r * .35, r * .35, hexc('#ffe0f0', 230), None, 0, layer=lay)
# oude littekens
for x0, y0, x1, y1 in ((228, 86, 256, 122), (100, 230, 118, 262)):
    cv.line([(x0, y0), (x1, y1)], hexc('#f8cce4', 200), 2.4, layer=lay)
    for k in range(1, 4):
        mx, my = x0 + (x1 - x0) * k / 4, y0 + (y1 - y0) * k / 4
        cv.line([(mx - 4, my + 3), (mx + 4, my - 3)], hexc('#f8cce4', 170), 1.4, layer=lay)
# wallen onder de ogen
for ex in (132, 228):
    cv.line(bez((ex - 26, 210), (ex - 12, 222), (ex + 12, 222), (ex + 26, 210), 14), hexc('#4e1848', 150), 3, layer=lay)
    cv.line(bez((ex - 20, 218), (ex - 8, 228), (ex + 8, 228), (ex + 20, 218), 14), hexc('#f6b8dc', 110), 2, layer=lay)
# warm licht op de rand rechtsboven, glans op de kop
cv.line([(x - 5, y + 3) for x, y in body[25:60]], hexc('#ffd6ec', 150), 5, layer=lay)
cv.line(bez((106, 60), (130, 34), (180, 26), (220, 30), 20), hexc('#ffe0f0', 170), 6, layer=lay)
cv.paste(lay, cv.mask(body))
cv.line(body + [body[0]], OUT, 6)
# ogen met boze oogleden
for ex, tilt in ((132, -1), (228, 1)):
    cv.ellipse(ex, 178, 30, 26, hexc('#3a0e30'), OUT, 5)
    cv.ellipse(ex, 180, 24, 21, hexc('#ffe45a'), None, 0)
    cv.ellipse(ex + 3, 184, 15, 13, hexc('#ffb01a'), None, 0)
    cv.ellipse(ex, 181, 5, 17, hexc('#140608'), None, 0)
    cv.ellipse(ex - 8, 171, 6, 5, hexc('#ffffff'), None, 0)
    cv.ellipse(ex + 8, 190, 2.5, 2, hexc('#ffffff'), None, 0)
    lid = [(ex - 34, 166 + tilt * 8), (ex + 34, 166 - tilt * 8), (ex + 30, 150 - tilt * 6), (ex - 30, 150 + tilt * 6)]
    cv.poly(lid, SKIN, OUT, 4)
# bek (snavel) tussen de ogen en de tentakels
cv.ellipse(180, 252, 26, 20, hexc('#3a0e30'), OUT, 4)
cv.poly([(162, 240), (198, 240), (180, 272)], hexc('#2a1a14'), OUT, 3)
cv.line([(166, 244), (180, 262)], hexc('#6a5040'), 2)
# vier tentakels voor het lijf, verspreid van links naar rechts, krullen naar het water toe
# (samen met de 2 lange en de 2 flankarmen: 8 tentakels)
for i, (bx, out) in enumerate(((116, 52), (152, 22), (208, 22), (244, 52))):
    side = -1 if bx < 180 else 1
    sp = bez((bx, 282), (bx + side * 4, 330), (bx + side * out * .4, 380), (bx + side * out, 396), 18)
    sp += bez((bx + side * out, 396), (bx + side * (out + 18), 400), (bx + side * (out + 24), 386), (bx + side * (out + 14), 378), 8)[1:]
    arm(sp, 15, 4, side, -side)
save(cv.result(), 'event_kraken.png', strength=.5)

# ---- lus van een tentakel die om een troep heen zit (voorkant van de lus)
cv = Canvas(200, 90)
band = bez((8, 46), (40, 86), (160, 86), (192, 46), 30)
t = offset(band, 13, 13)
cv.vgrad(t, SKIN_L, SKIN_D, 30, 90)
cv.line(t + [t[0]], OUT, 5)
for i in range(3, len(band) - 2, 4):
    q = band[i]
    cv.ellipse(q[0], q[1] - 3, 5, 4, hexc('#f4c8dc'), OUT, 1.8)
    cv.ellipse(q[0], q[1] - 3, 2.2, 1.7, hexc('#b86a96'), None, 0)
cv.line([(x, y - 9) for x, y in band[4:-4]], hexc('#ffe0f0', 170), 2.5)
# eind van de tentakel krult omhoog
tip = bez((192, 46), (204, 30), (196, 8), (180, 14), 12)
cv.line(tip, OUT, 16); cv.line(tip, SKIN, 10)
save(cv.result(), 'event_coil.png')

# ---- atoombom (valt van boven, punt naar beneden)
cv = Canvas(90, 200)
cv.poly([(20, 40), (70, 40), (70, 8), (45, 22), (20, 8)], hexc('#5a6470'), OUT, 4)      # staartvin
bomb = bez((45, 196), (90, 170), (80, 60), (60, 40), 16) + [(30, 40)] + bez((30, 40), (10, 60), (0, 170), (45, 196), 16)[1:]
cv.vgrad(bomb, hexc('#ffd83a'), hexc('#b08a10'), 40, 196)
cv.line(bomb + [bomb[0]], OUT, 5)
cv.poly([(22, 110), (68, 110), (66, 126), (24, 126)], hexc('#1a1a1a'), None, 0)
for i in range(3):
    cv.poly([(26 + i * 14, 110), (34 + i * 14, 110), (28 + i * 14, 126), (20 + i * 14, 126)], hexc('#ffd83a'), None, 0)
cv.ellipse(45, 150, 12, 12, hexc('#1a1a1a'), None, 0)
for a in range(3):
    ang = math.radians(90 + a * 120)
    cv.poly([(45, 150), (45 + 11 * math.cos(ang - .5), 150 + 11 * math.sin(ang - .5)), (45 + 11 * math.cos(ang + .5), 150 + 11 * math.sin(ang + .5))], hexc('#ffd83a'), None, 0)
cv.ellipse(45, 150, 3, 3, hexc('#1a1a1a'), None, 0)
save(cv.result(), 'event_nuke.png')

# ---- paddenstoelwolk
cv = Canvas(420, 420)
rnd = random.Random(9)
stem = [(170, 420), (250, 420), (236, 230), (184, 230)]
cv.vgrad(stem, hexc('#ffb04a'), hexc('#c0502a'), 230, 420)
cv.line(stem + [stem[0]], OUT, 6)
cv.ellipse(210, 300, 110, 18, hexc('#ffd27a'), OUT, 5)                 # ring om de steel
for (x, y, r, c) in [(210, 150, 140, '#7a3a2a'), (130, 170, 80, '#c0502a'), (290, 170, 80, '#c0502a'),
                     (210, 110, 100, '#ff8a3a'), (150, 120, 60, '#ffb04a'), (270, 125, 60, '#ffb04a'),
                     (210, 95, 55, '#ffe08a')]:
    cv.ellipse(x, y, r, r * .72, hexc(c), OUT if r > 70 else None, 6 if r > 70 else 0)
lay = cv.layer()
for _ in range(40):
    x, y = rnd.uniform(110, 310), rnd.uniform(70, 200)
    cv.ellipse(x, y, rnd.uniform(4, 10), rnd.uniform(3, 7), hexc('#fff0b0', 90), None, 0, layer=lay)
cv.paste(lay)
save(glow(painterly(cv.result(), .8), 14, (255, 150, 60, 200)), 'event_mushroom.png', paint=False)

# ---- ufo met alien
cv = Canvas(260, 150)
cv.ellipse(130, 58, 52, 46, hexc('#bdf4ff', 200), OUT, 5)               # koepel
alien = bez((112, 96), (100, 60), (110, 30), (130, 30), 12) + bez((130, 30), (150, 30), (160, 60), (148, 96), 12)[1:]
cv.poly(alien, hexc('#7ad84a'), OUT, 4)
for ex in (119, 141):
    cv.ellipse(ex, 58, 8, 11, hexc('#101418'), None, 0); cv.ellipse(ex - 2, 54, 2.5, 3, hexc('#ffffff'), None, 0)
cv.line([(122, 34), (112, 12)], OUT, 3); cv.ellipse(112, 12, 4, 4, hexc('#ff4a8a'), OUT, 2)
cv.line([(138, 34), (148, 12)], OUT, 3); cv.ellipse(148, 12, 4, 4, hexc('#ff4a8a'), OUT, 2)
lay = cv.layer(); cv.ellipse(118, 40, 14, 10, hexc('#ffffff', 110), None, 0, layer=lay); cv.paste(lay)
disc = bez((8, 104), (40, 70), (220, 70), (252, 104), 30) + bez((252, 104), (220, 136), (40, 136), (8, 104), 30)[1:]
cv.vgrad(disc, hexc('#d8e0e8'), hexc('#5a6470'), 74, 134)
cv.line(disc + [disc[0]], OUT, 6)
cv.line([(16, 104), (244, 104)], hexc('#2a3038'), 3)
for i, x in enumerate(range(40, 230, 30)):
    cv.ellipse(x, 116, 7, 5, hexc('#5aff8a' if i % 2 else '#ffe45a'), OUT, 2)
cv.ellipse(130, 132, 30, 7, hexc('#5aff8a'), OUT, 3)
save(glow(painterly(cv.result()), 6, (120, 255, 160, 150)), 'event_ufo.png', paint=False)

# ---- wit vlak voor schermflitsen
save(Image.new('RGBA', (8, 8), (255, 255, 255, 255)), 'event_flash.png', paint=False)

# ---- vulkaan die uit de zee komt (achtergrond van de steentijd)
cv = Canvas(320, 270)
rnd = random.Random(21)
ROCK_L, ROCK, ROCK_D = hexc('#8a7666'), hexc('#5e4c42'), hexc('#2e2420')
cone = [(4, 270)] + bez((4, 270), (60, 200), (100, 110), (122, 62), 20)[1:] + [(140, 54), (160, 60), (182, 54)] \
     + bez((198, 62), (220, 110), (262, 200), (316, 270), 20)
cv.vgrad(cone, ROCK_L, ROCK_D, 54, 270)
lay = cv.layer()
for k in range(20):                                                   # rondere vorm: rechts licht, links donker
    t = k / 19
    cv.line([(10 + t * 110, 0), (10 + t * 110, 270)], hexc('#1a1210', int(120 * (1 - t) ** 1.5)), 6, layer=lay)
    cv.line([(310 - t * 90, 0), (310 - t * 90, 270)], hexc('#d8c0a8', int(70 * (1 - t) ** 1.5)), 5, layer=lay)
for _ in range(16):                                                   # rotsblokken en richels
    x, y = rnd.uniform(40, 280), rnd.uniform(100, 260)
    w = rnd.uniform(14, 30)
    cv.line(bez((x - w, y), (x - w / 2, y - 6), (x + w / 2, y - 6), (x + w, y), 8), hexc('#1e1612', 160), 2.4, layer=lay)
    cv.line(bez((x - w, y - 3), (x - w / 2, y - 9), (x + w / 2, y - 9), (x + w, y - 3), 8), hexc('#b8a090', 90), 1.6, layer=lay)
for start, end in (((140, 64), (96, 200)), ((176, 64), (236, 220)), ((158, 70), (170, 180))):   # lavastromen
    pts = [start]
    for k in range(1, 9):
        t = k / 8
        pts.append((start[0] + (end[0] - start[0]) * t + rnd.uniform(-6, 6), start[1] + (end[1] - start[1]) * t))
    cv.line(pts, hexc('#ff4a10', 220), 9, layer=lay)
    cv.line(pts, hexc('#ffb02a', 240), 4.5, layer=lay)
    cv.line(pts[:5], hexc('#fff08a', 230), 1.8, layer=lay)
for _ in range(10):                                                   # gloeiende scheuren
    x, y = rnd.uniform(70, 250), rnd.uniform(120, 250)
    pts = [(x, y)]
    for _ in range(3):
        x += rnd.uniform(-8, 8); y += rnd.uniform(5, 10); pts.append((x, y))
    cv.line(pts, hexc('#ff7a1a', 200), 2, layer=lay)
cv.paste(lay, cv.mask(cone))
cv.line(cone, OUT, 6)
cv.ellipse(160, 58, 40, 10, hexc('#ff5a12'), OUT, 4)                   # krater met lava
cv.ellipse(160, 57, 30, 6, hexc('#ffb02a'), None, 0)
cv.ellipse(154, 56, 14, 3, hexc('#fff08a'), None, 0)
save(glow(painterly(cv.result(), .8), 5, (255, 110, 30, 120)), 'event_volcano.png', paint=False)

# ---- rookwolkje (stijgt op uit de vulkaan): zacht grijs, dunne omlijning
cv = Canvas(140, 110)
for x, y, r, c in ((48, 70, 30, '#8c8580'), (92, 66, 32, '#8c8580'), (70, 44, 34, '#a29b94'), (40, 52, 22, '#b0a8a0'), (100, 44, 22, '#b0a8a0')):
    cv.ellipse(x, y, r, r * .85, hexc(c), hexc('#5a504a'), 2)
lay = cv.layer()
for x, y, r in ((62, 32, 16), (88, 34, 10), (34, 44, 9)):
    cv.ellipse(x, y, r, r * .7, hexc('#d8d2cc', 160), None, 0, layer=lay)
cv.paste(lay)
save(cv.result(), 'event_smoke.png', strength=.5)

# ==== nuke: losse delen voor een geanimeerde paddenstoelwolk ====
def billows(cv, blobs, outline=6):
    """Wolk van bollen: eerst een donkere rand om alles, dan de bollen zelf (donker -> licht)."""
    for x, y, r, c in blobs:
        cv.ellipse(x, y, r + outline * .6, r * .9 + outline * .6, OUT, None, 0)
    for x, y, r, c in blobs:
        cv.ellipse(x, y, r, r * .9, hexc(c), None, 0)

# ---- kap van de paddenstoelwolk
cv = Canvas(440, 280)
rnd = random.Random(31)
blobs = []
for i in range(9):                                                     # onderrand: donker, gloeiend rood
    x = 60 + i * 40; blobs.append((x, 200 + rnd.uniform(-8, 8), rnd.uniform(34, 44), '#8a2a14'))
for i in range(8):                                                     # midden: oranje
    x = 80 + i * 40; blobs.append((x, 150 + rnd.uniform(-10, 10), rnd.uniform(40, 50), '#d8601e'))
for i in range(6):                                                     # boven: geel-oranje
    x = 110 + i * 44; blobs.append((x, 100 + rnd.uniform(-10, 10), rnd.uniform(40, 48), '#f29a34'))
for i in range(4):
    x = 150 + i * 46; blobs.append((x, 62 + rnd.uniform(-6, 6), rnd.uniform(34, 40), '#ffc85a'))
billows(cv, blobs)
lay = cv.layer()
for x, y, r, c in blobs[-10:]:                                         # licht op de bovenste bollen (rechtsboven)
    cv.ellipse(x + r * .25, y - r * .3, r * .42, r * .3, hexc('#ffe9a8', 110), None, 0, layer=lay)
for x, y, r, c in blobs[:9]:                                           # gloed onder de kap
    cv.ellipse(x, y + r * .3, r * .6, r * .3, hexc('#ff5a1a', 90), None, 0, layer=lay)
for _ in range(60):                                                    # vonkjes en roet
    x, y = rnd.uniform(60, 380), rnd.uniform(40, 230)
    cv.ellipse(x, y, rnd.uniform(1, 2.5), rnd.uniform(1, 2.5), hexc('#fff4c0', 150) if rnd.random() < .5 else hexc('#2a1008', 110), None, 0, layer=lay)
cv.paste(lay)
save(cv.result(), 'event_cap.png', strength=.6)

# ---- steel van de paddenstoelwolk (smal in het midden, breed onderaan)
cv = Canvas(200, 420)
blobs = []
for k in range(14):
    y = 20 + k * 28
    w = 36 + (k / 13) ** 2.2 * 58
    for side in (-1, 1):
        blobs.append((100 + side * w * .45 + rnd.uniform(-4, 4), y + rnd.uniform(-4, 4), w * .55, '#b84a1c' if side < 0 else '#e0782a'))
    blobs.append((100 + rnd.uniform(-4, 4), y, w * .5, '#f6a23e'))
billows(cv, blobs, 5)
lay = cv.layer()
for k in range(14):                                                    # gloeiende kern
    y = 20 + k * 28
    cv.ellipse(100, y, 10 + k * 1.2, 14, hexc('#fff0a0', 120), None, 0, layer=lay)
cv.paste(lay)
save(cv.result(), 'event_stem.png', strength=.6)

# ---- condensring om de steel
cv = Canvas(380, 110)
for k in range(26):
    a = k / 26 * math.tau
    x = 190 + math.cos(a) * 150; y = 55 + math.sin(a) * 30
    cv.ellipse(x, y, 22, 16, hexc('#5a5a62'), None, 0)
for k in range(26):
    a = k / 26 * math.tau
    x = 190 + math.cos(a) * 150; y = 55 + math.sin(a) * 30
    cv.ellipse(x, y, 19, 13, hexc('#f2f2f4' if math.sin(a) < 0 else '#c8c8d0'), None, 0)
cv.ellipse(190, 55, 132, 20, (0, 0, 0, 0), None, 0)
save(cv.result(), 'event_ring.png', strength=.4)

# ---- schokgolf over het water (platte witte ring)
cv = Canvas(700, 80)
cv.ellipse(350, 40, 340, 34, hexc('#ffffff', 230), None, 0)
cv.ellipse(350, 40, 326, 27, hexc('#bfefff', 200), None, 0)
cv.ellipse(350, 40, 312, 21, (0, 0, 0, 0), None, 0)
save(glow(cv.result(), 6, (200, 240, 255, 180)), 'event_shock.png', paint=False)

# ---- waterkolom die omhoog spuit bij de inslag
cv = Canvas(260, 300)
col = [(30, 300)] + bez((30, 300), (70, 200), (90, 80), (110, 20), 20)[1:] + [(130, 4), (150, 20)] \
    + bez((150, 20), (170, 80), (190, 200), (230, 300), 20)[1:]
cv.vgrad(col, hexc('#ffffff'), hexc('#5ab8e0'), 0, 300)
cv.line(col, hexc('#1e5a80'), 5)
lay = cv.layer()
for _ in range(40):
    x, y = rnd.uniform(60, 200), rnd.uniform(30, 290)
    cv.line([(x, y), (x + rnd.uniform(-3, 3), y + rnd.uniform(10, 24))], hexc('#ffffff', 170), 2, layer=lay)
cv.paste(lay, cv.mask(col))
for _ in range(14):                                                    # druppels
    x, y = rnd.uniform(20, 240), rnd.uniform(10, 160)
    cv.ellipse(x, y, 5, 6, hexc('#e8f8ff'), hexc('#1e5a80'), 2)
save(cv.result(), 'event_column.png', paint=False)

# ---- atoombom (gedetailleerder)
cv = Canvas(100, 230)
cv.poly([(18, 52), (82, 52), (88, 8), (50, 26), (12, 8)], hexc('#4a525c'), OUT, 4)       # staartvinnen
cv.line([(50, 26), (50, 52)], OUT, 3)
cv.poly([(30, 46), (70, 46), (70, 60), (30, 60)], hexc('#2a3038'), OUT, 3)               # ring
bomb = bez((50, 226), (100, 196), (92, 70), (70, 56), 18) + [(30, 56)] + bez((30, 56), (8, 70), (0, 196), (50, 226), 18)[1:]
cv.vgrad(bomb, hexc('#ffe04a'), hexc('#9a7408'), 56, 226)
lay = cv.layer()
cv.line(bez((70, 70), (86, 110), (86, 170), (70, 206), 16), hexc('#fff6c0', 180), 5, layer=lay)  # glans
cv.line(bez((22, 80), (12, 120), (14, 180), (30, 210), 16), hexc('#5a4204', 120), 6, layer=lay)
for y in (90, 190):                                                                 # naden met klinknagels
    cv.line([(4, y), (96, y)], hexc('#5a4204', 200), 2.5, layer=lay)
    for x in range(14, 90, 10): cv.ellipse(x, y + 5, 1.6, 1.6, hexc('#fff0a0'), hexc('#5a4204'), 1, layer=lay)
cv.paste(lay, cv.mask(bomb))
cv.line(bomb + [bomb[0]], OUT, 5)
cv.poly([(18, 120), (82, 120), (80, 138), (20, 138)], hexc('#1a1a1a'), None, 0)          # gevarenstreep
for i in range(4):
    cv.poly([(22 + i * 16, 120), (31 + i * 16, 120), (25 + i * 16, 138), (16 + i * 16, 138)], hexc('#ffd83a'), None, 0)
cv.ellipse(50, 166, 13, 13, hexc('#1a1a1a'), None, 0)                                    # stralingsteken
for a in range(3):
    ang = math.radians(90 + a * 120)
    cv.poly([(50, 166), (50 + 12 * math.cos(ang - .5), 166 + 12 * math.sin(ang - .5)), (50 + 12 * math.cos(ang + .5), 166 + 12 * math.sin(ang + .5))], hexc('#ffd83a'), None, 0)
cv.ellipse(50, 166, 3.2, 3.2, hexc('#1a1a1a'), None, 0)
save(cv.result(), 'event_nuke.png')
