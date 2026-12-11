"""Maakt nieuwe troepplaatjes: het oude bootje gaat eruit, een nieuw getekend bootje komt eronder.
Gebruik: python3 -I make_boats.py <map met origEK.png> <uitvoermap>"""
import sys, math, json
import os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from boatlib import *

src, dst = sys.argv[1], sys.argv[2]
WIDEN = 1.16

# cut = waar de troep in de boot verdwijnt (deel van hoogte); erase = extra rechthoeken (x0,y0,x1,y1) om weg te halen
SPEC = {
    (2, 0): dict(cut=.72, depth=.36, erase=[(.80, .56, 1, 1)]),
    (2, 1): dict(cut=.70, depth=.38, erase=[(.80, .53, 1, 1)]),
    (2, 2): dict(cut=.70, depth=.36, erase=[(.90, .58, 1, 1)]),
}

WOOD_L, WOOD_D = hexc('#b8773a'), hexc('#6e3f1c')


# ---------------------------------------------------------------- STEENTIJD: zwaar oorlogsvlot
def log(cv, x0, x1, y, r, seed, light=hexc('#a8693a'), dark=hexc('#5c3417')):
    pts = [(x0, y - r), (x1, y - r), (x1, y + r), (x0, y + r)]
    cv.vgrad(pts, light, dark, y - r, y + r)
    cv.grain(pts, (60, 32, 14, 150), int((x1 - x0) / 9), seed, (12, 40))
    # glans
    cv.line([(x0 + 6, y - r * .55), (x1 - 8, y - r * .55)], (230, 170, 110, 120), r * .25)
    cv.line([(x0, y - r), (x1, y - r)], OUT, 4)
    cv.line([(x0, y + r), (x1, y + r)], OUT, 4)
    # kopse kanten (jaarringen)
    for cx in (x0, x1):
        cv.ellipse(cx, y, r * .55, r, hexc('#d9a466'), OUT, 4)
        cv.ellipse(cx, y, r * .35, r * .62, None, hexc('#a86f3a'), 2)
        cv.ellipse(cx, y, r * .15, r * .28, hexc('#a86f3a'), None, 0)


def rope(cv, x, y0, y1, w=13):
    cv.poly([(x - w / 2, y0), (x + w / 2, y0), (x + w / 2, y1), (x - w / 2, y1)], hexc('#d9b46a'), OUT, 3.5)
    yy = y0 + 4
    while yy < y1 - 2:
        cv.line([(x - w / 2 + 1, yy + 4), (x + w / 2 - 1, yy - 1)], hexc('#9c7536'), 2.2)
        yy += 7


def tusk(cv, bx, by, size, flip=False):
    s = -1 if flip else 1
    outer = bez((bx, by), (bx + s * size * .9, by + size * .15), (bx + s * size * 1.25, by - size * .35), (bx + s * size * 1.05, by - size * .95), 30)
    inner = bez((bx + s * size * 1.05, by - size * .95), (bx + s * size * .95, by - size * .5), (bx + s * size * .7, by - size * .2), (bx, by - size * .32), 30)
    pts = outer + inner
    cv.vgrad(pts, hexc('#fff8e6'), hexc('#d8c29a'), by - size, by + 5)
    cv.line(pts + [pts[0]], OUT, 4.5)
    for t in (.3, .5, .7):
        i = int(t * 30)
        a, b = outer[i], inner[30 - i]
        cv.line([a, ((a[0] * 2 + b[0]) / 3, (a[1] * 2 + b[1]) / 3)], hexc('#b9a27a'), 1.6)


def stone_plate(cv, x, y, w, h):
    pts = [(x, y + 4), (x + 4, y), (x + w - 4, y), (x + w, y + 4), (x + w, y + h - 4), (x + w - 4, y + h), (x + 4, y + h), (x, y + h - 4)]
    cv.vgrad(pts, hexc('#a9abaa'), hexc('#6c6f70'), y, y + h)
    cv.line(pts + [pts[0]], OUT, 4)
    cv.line([(x + 5, y + 6), (x + w * .6, y + 6)], (235, 238, 240, 150), 2.2)
    for rx, ry in ((x + 8, y + 9), (x + w - 8, y + 9), (x + 8, y + h - 9), (x + w - 8, y + h - 9)):
        cv.rivet(rx, ry, 3.6)


def stone_raft(cv, kind, top, bottom, W):
    d = bottom - top
    x0, x1 = W * .07, W * .80
    r1 = d * .2  # bovenste rij (dek)
    r2 = d * .26  # onderste dikke stammen
    # Achter: ondersteboven-stammen (donkerder), iets breder
    log(cv, x0 - W * .02, x1 + W * .02, top + r1 * 2 + r2 + 2, r2, 7 + kind, hexc('#93592c'), hexc('#4a2a12'))
    # Dek van twee stammen
    log(cv, x0 + 4, x1 - 4, top + r1, r1, 3 + kind)
    # touwen
    for fx in (.22, .5, .78):
        rope(cv, x0 + (x1 - x0) * fx, top - 2, bottom - 6)
    # slagtand voorop
    tusk(cv, x1 - r2 * .6, top + r1 * 2 + r2 * 1.2, d * (.62 if kind == 2 else .55))
    if kind == 2:
        pw = (x1 - x0) * .2
        for fx in (.33, .65):
            stone_plate(cv, x0 + (x1 - x0) * fx - pw / 2, top + r1 * 2 - 4, pw, r2 * 2 - 2)


# ---------------------------------------------------------------- VIKINGEN: langschip
def curl(cv, x, y, h, dirx, color, thick):
    """Steven: stijgt vanaf (x,y) schuin naar buiten en krult bovenaan terug naar binnen."""
    p = bez((x, y), (x + dirx * h * .18, y - h * .35), (x + dirx * h * .28, y - h * .75), (x + dirx * h * .08, y - h * .95), 30)
    ex, ey = p[-1]
    cx, cy = ex - dirx * h * .14, ey + h * .02
    r0 = math.hypot(ex - cx, ey - cy)
    a0 = math.atan2(ey - cy, ex - cx)
    sp = []
    for i in range(1, 45):
        t = i / 44
        ang = a0 - dirx * t * math.pi * 1.7
        rr = r0 * (1 - t * .7)
        sp.append((cx + math.cos(ang) * rr, cy + math.sin(ang) * rr))
    pts = p + sp
    cv.line(pts, OUT, thick + 7)
    cv.line(pts, color, thick)
    cv.line([(a[0] - dirx * thick * .2, a[1]) for a in p[3:]], (255, 225, 160, 120), thick * .25)
    cv.ellipse(cx, cy, thick * .35, thick * .35, hexc('#f2c14e'), OUT, 2)


def shield(cv, cx, cy, r, col1, col2, kind):
    cv.ellipse(cx, cy, r, r, hexc('#8a8f92'), OUT, 4.5)
    lay = cv.layer()
    d = ImageDraw.Draw(lay)
    rr = r * .86
    box = ((cx - rr) * S, (cy - rr) * S, (cx + rr) * S, (cy + rr) * S)
    d.ellipse(box, fill=col1)
    if kind == 0:  # kwarten
        d.pieslice(box, 0, 90, fill=col2); d.pieslice(box, 180, 270, fill=col2)
    elif kind == 1:  # helften
        d.pieslice(box, 90, 270, fill=col2)
    else:  # spiraal-strepen
        for a in range(0, 360, 60):
            d.pieslice(box, a, a + 30, fill=col2)
    cv.paste(lay)
    cv.ellipse(cx, cy, r * .3, r * .3, hexc('#c9ced1'), OUT, 3)
    cv.ellipse(cx - r * .08, cy - r * .08, r * .1, r * .1, (255, 255, 255, 220), None, 0)
    for i in range(8):
        a = i * math.pi / 4 + .3
        cv.rivet(cx + math.cos(a) * r * .93, cy + math.sin(a) * r * .93, 1.9)


def longship(cv, kind, top, bottom, W):
    d = bottom - top
    xs, xe = W * .08, W * .88
    mid, half = (xs + xe) / 2, (xe - xs) / 2
    rise = d * .30
    def gun(x):
        u = (x - mid) / half
        return top + d * .05 * (1 - u * u) - rise * abs(u) ** 5
    def keel(x):
        u = min(1, abs((x - mid) / half))
        return top + (bottom - top) * (1 - u ** 2.6) ** .55
    N = 60
    xsamp = [xs + (xe - xs) * i / N for i in range(N + 1)]
    upper = [(x, gun(x)) for x in xsamp]
    lower = [(x, keel(x)) for x in reversed(xsamp)]
    hull = upper + lower
    light, dark = (hexc('#c98a48'), hexc('#5e3214')) if kind != 2 else (hexc('#9a8878'), hexc('#3a2d26'))
    cv.vgrad(hull, light, dark, top - rise, bottom)
    lay = cv.layer()
    n = 5
    for i in range(1, n):
        t = i / n
        pts = [(x, gun(x) + t * (keel(x) - gun(x))) for x in xsamp]
        cv.line(pts, (35, 18, 6, 230), 3.4, layer=lay)
        cv.line([(x, y + 3.2) for x, y in pts], (255, 215, 160, 80), 2, layer=lay)
    # schaduw onderin
    cv.line([(x, keel(x) - 3) for x in xsamp], (20, 8, 2, 120), 10, layer=lay)
    cv.paste(lay, cv.mask(hull))
    cv.grain(hull, (50, 25, 10, 90), 70, 11 + kind)
    if kind == 2:
        lay = cv.layer()
        for fx in (.22, .4, .6, .78):
            x = xs + (xe - xs) * fx
            cv.line([(x, gun(x)), (x, keel(x) + 4)], hexc('#555b60'), 10, layer=lay)
            cv.line([(x - 2.5, gun(x)), (x - 2.5, keel(x) + 4)], hexc('#a7afb4'), 2.5, layer=lay)
        cv.paste(lay, cv.mask(hull))
        for fx in (.22, .4, .6, .78):
            x = xs + (xe - xs) * fx
            for t in (.55, .75, .92):
                cv.rivet(x, gun(x) + (keel(x) - gun(x)) * t, 2.8)
    cv.line(hull + [hull[0]], OUT, 5)
    # dolboord
    cv.line(upper, OUT, 14)
    cv.line(upper, hexc('#e0a35e') if kind != 2 else hexc('#b3a191'), 8)
    cv.line([(x, y - 2.2) for x, y in upper], (255, 235, 190, 160), 2.2)
    for i in range(1, 14):
        x = xs + (xe - xs) * i / 14
        cv.ellipse(x, gun(x), 2.4, 2.4, hexc('#f2c14e'), OUT, 1.6)
    stem = hexc('#b06b2f') if kind != 2 else hexc('#857565')
    curl(cv, xe, gun(xe) + 4, d * (.85 if kind == 2 else .7), 1, stem, 12)
    curl(cv, xs, gun(xs) + 4, d * .62, -1, stem, 12)
    cols = [(hexc('#c0392b'), hexc('#f3e6c8')), (hexc('#2e5c9a'), hexc('#f3e6c8')), (hexc('#e0a526'), hexc('#7a2a1d'))]
    ns = 4 if kind == 2 else 3
    r = d * (.25 if kind != 2 else .23)
    for i in range(ns):
        cx = mid + (i - (ns - 1) / 2) * r * 2.08
        c1, c2 = cols[(i + kind) % 3]
        shield(cv, cx, gun(cx) + r * .72, r, c1, c2, (i + kind) % 3)


# ---------------------------------------------------------------- PIRATEN: sloep
def crossbones(cv, cx, cy, s):
    for a in (1, -1):
        p0 = (cx - s, cy - a * s * .6); p1 = (cx + s, cy + a * s * .6)
        cv.line([p0, p1], OUT, s * .55)
        cv.line([p0, p1], hexc('#f6ecd2'), s * .3)
        for p in (p0, p1):
            for o in (-1, 1):
                cv.ellipse(p[0] + o * s * .08, p[1] + o * s * .14, s * .2, s * .2, hexc('#f6ecd2'), OUT, 2.5)
    cv.ellipse(cx, cy - s * .15, s * .5, s * .45, hexc('#f6ecd2'), OUT, 3)
    cv.ellipse(cx - s * .18, cy - s * .15, s * .13, s * .14, OUT, None, 0)
    cv.ellipse(cx + s * .18, cy - s * .15, s * .13, s * .14, OUT, None, 0)


def sloop(cv, kind, top, bottom, W):
    d = bottom - top
    xs, xe = W * .06, W * .90
    gun = lambda x: top - d * .16 * ((x - xs) / (xe - xs)) ** 3 - d * .05 * (1 - (x - xs) / (xe - xs)) ** 4
    gunline = [(xs + (xe - xs) * i / 40, gun(xs + (xe - xs) * i / 40)) for i in range(41)]
    bow = bez((xe, gun(xe)), (xe + W * .06, gun(xe) + d * .2), (xe - W * .02, bottom - d * .1), (W * .62, bottom), 30)
    keel = bez((W * .62, bottom), (W * .4, bottom + d * .02), (xs + W * .05, bottom - d * .05), (xs + W * .02, top + d * .5), 30)
    transom = [(xs, gun(xs) + d * .1)]
    hull = gunline + bow[1:] + keel[1:] + transom
    light, dark = (hexc('#9a5a2a'), hexc('#4a2410')) if kind != 2 else (hexc('#7f3b22'), hexc('#3a160a'))
    cv.vgrad(hull, light, dark, top - d * .2, bottom)
    # planken
    lay = cv.layer()
    for i in range(1, 6):
        t = i / 6
        pts = [(x, y + t * (bottom - y) * .95) for x, y in gunline]
        cv.line(pts, (30, 12, 4, 200), 2.6, layer=lay)
    # plankennaden
    for i in range(1, 6):
        for j in range(4):
            x = xs + (xe - xs) * ((j + .5 + (i % 2) * .5) / 4)
            y = gun(x) + (bottom - gun(x)) * (i / 6) * .95
            cv.line([(x, y), (x, y + (bottom - top) * .155)], (30, 12, 4, 170), 2, layer=lay)
    # geschilderde streep met goudranden
    band = [(x, y + d * .30) for x, y in gunline]
    stripe = hexc('#c23b22') if kind != 2 else hexc('#d6a63c')
    cv.line(band, hexc('#1e0d05'), d * .17, layer=lay)
    cv.line(band, stripe, d * .13, layer=lay)
    cv.line([(x, y - d * .05) for x, y in band], (255, 220, 170, 90), 2, layer=lay)
    for off in (-d * .075, d * .075):
        cv.line([(x, y + off) for x, y in band], hexc('#e8bf55'), 2.4, layer=lay)
    # donkere onderkant
    cv.line([(x, y + (bottom - y) * .98) for x, y in gunline], (15, 5, 0, 140), d * .14, layer=lay)
    cv.paste(lay, cv.mask(hull))
    cv.grain(hull, (30, 12, 4, 90), 60, 21 + kind)
    # ijzeren banden
    for fx in (.22, .78):
        x = W * fx
        lay = cv.layer()
        cv.line([(x, gun(x)), (x, bottom + 6)], hexc('#55595c'), 11, layer=lay)
        cv.line([(x - 2.5, gun(x)), (x - 2.5, bottom + 6)], hexc('#a9afb2'), 2.5, layer=lay)
        cv.paste(lay, cv.mask(hull))
        for t in (.2, .5, .8):
            cv.rivet(x, gun(x) + (bottom - gun(x)) * t, 2.8)
    if kind == 2:  # geschutpoort
        px, pw = W * .36, d * .34
        py = gun(px) + d * .42
        cv.poly([(px, py), (px + pw, py), (px + pw, py + pw * .8), (px, py + pw * .8)], hexc('#1b0e07'), hexc('#d4a548'), 4)
        cv.ellipse(px + pw / 2, py + pw * .42, pw * .26, pw * .26, hexc('#2f3337'), OUT, 3)
        cv.ellipse(px + pw / 2, py + pw * .42, pw * .14, pw * .14, hexc('#0a0a0a'), None, 0)
    crossbones(cv, W * (.62 if kind == 2 else .5), gun(W * .5) + d * .30, d * .11)
    cv.line(hull + [hull[0]], OUT, 5)
    # reling met goudrand
    cv.line(gunline, OUT, 14)
    cv.line(gunline, hexc('#6b3a1a'), 8)
    cv.line([(x, y - 2.5) for x, y in gunline], hexc('#e0b44e'), 2.6)
    # gouden krul op de boeg
    curl(cv, xe - 4, gun(xe) + 6, d * .42, 1, hexc('#d9a83e'), 8)
    # patrijspoorten
    if kind != 2:
        for fx in (.36, .64):
            x = xs + (xe - xs) * fx
            y = gun(x) + d * .62
            cv.ellipse(x, y, d * .085, d * .085, hexc('#c99a3c'), OUT, 3)
            cv.ellipse(x, y, d * .055, d * .055, hexc('#21353f'), None, 0)
            cv.ellipse(x - d * .02, y - d * .02, d * .018, d * .018, (220, 240, 255, 200), None, 0)
    # achterspiegel met lantaarn
    tx = xs
    cv.poly([(tx - 6, gun(tx) - 8), (tx + 8, gun(tx) - 8), (tx + 12, gun(tx) + d * .55), (tx - 2, gun(tx) + d * .5)], hexc('#5a2c12'), OUT, 4)
    cv.line([(tx - 4, gun(tx) - 4), (tx + 9, gun(tx) - 4)], hexc('#e0b44e'), 2.5)


# ---------------------------------------------------------------- PIRATEN: sloep zoals het piratenschip
# Stukken uit het piratenschip zelf (era2.png, laatste plaatje), als deel van breedte/hoogte.
def _base_ship():
    sheet = Image.open(f'{dst}/era2.png').convert('RGBA')
    im = sheet.crop((1540, 0, 2172, sheet.height))
    a = im.split()[3].point(lambda v: 255 if v > 90 else 0)
    return im.crop(a.getbbox())
BASE = _base_ship()
def _piece(x0, y0, x1, y1):
    w, h = BASE.size
    return BASE.crop((int(x0 * w), int(y0 * h), int(x1 * w), int(y1 * h)))
PLANKS = _piece(.645, .80, .715, .845)      # oranjebruine planken
BANNER = _piece(.715, .725, .79, .835)      # blauw vaandel met gouden knopen
PORT = _piece(.245, .775, .355, .875)       # geschutpoort met kanon
FIGURE = _piece(.84, .555, .99, .80)        # bot met schedel op de boeg
RAIL_L, RAIL_M, RAIL_D = (251, 225, 120, 255), (214, 134, 50, 255), (150, 82, 30, 255)
HULL_BLUE = (85, 73, 94, 255)


def _stamp(cv, im, x, y, h):
    """Plak een stuk van het schip met hoogte h (in bootpixels), linksboven op (x, y)."""
    w = h * im.width / im.height
    cv.img.alpha_composite(im.resize((max(1, int(w * S)), max(1, int(h * S))), Image.LANCZOS), (int(x * S), int(y * S)))
    return w


def pirate_sloop(cv, kind, top, bottom, W):
    d = bottom - top
    xs, xe = W * .06, W * .90
    gun = lambda x: top - d * .16 * ((x - xs) / (xe - xs)) ** 3 - d * .05 * (1 - (x - xs) / (xe - xs)) ** 4
    gunline = [(xs + (xe - xs) * i / 40, gun(xs + (xe - xs) * i / 40)) for i in range(41)]
    bow = bez((xe, gun(xe)), (xe + W * .06, gun(xe) + d * .2), (xe - W * .02, bottom - d * .1), (W * .62, bottom), 30)
    keel = bez((W * .62, bottom), (W * .4, bottom + d * .02), (xs + W * .05, bottom - d * .05), (xs + W * .02, top + d * .5), 30)
    transom = [(xs, gun(xs) + d * .1)]
    hull = gunline + bow[1:] + keel[1:] + transom
    mask = cv.mask(hull)
    # 1. planken van het piratenschip, herhaald over de romp
    ph = d * .30
    tile = PLANKS.resize((max(1, int(ph * PLANKS.width / PLANKS.height * S)), max(1, int(ph * S))), Image.LANCZOS)
    lay = cv.layer()
    for yy in range(int((top - d * .3) * S), int((bottom + 4) * S), tile.height):
        off = (yy // tile.height % 2) * tile.width // 2
        for xx in range(-tile.width, int(W * S) + tile.width, tile.width):
            lay.alpha_composite(tile, (xx + off, yy))
    cv.paste(lay, mask)
    # 2. donkerblauwe onderkant en de oranje lijst (zoals onderaan het schip)
    lay = cv.layer()
    cv.line([(x, y + (bottom - y) * .86) for x, y in gunline], HULL_BLUE, d * .26, layer=lay)
    wale = [(x, y + (bottom - y) * .62) for x, y in gunline]
    cv.line(wale, OUT, d * .15, layer=lay)
    cv.line(wale, RAIL_M, d * .10, layer=lay)
    cv.line([(x, y - d * .025) for x, y in wale], RAIL_L, 2.4, layer=lay)
    cv.line([(x, y + (bottom - y) * .99) for x, y in gunline], (15, 5, 0, 150), d * .10, layer=lay)
    cv.paste(lay, mask)
    # 3. ijzeren banden met klinknagels op het onderste deel
    for fx in (.24, .74):
        x = W * fx
        lay = cv.layer()
        y0 = gun(x) + (bottom - gun(x)) * .62
        cv.line([(x, y0), (x, bottom + 6)], hexc('#55595c'), 12, layer=lay)
        cv.line([(x - 3, y0), (x - 3, bottom + 6)], hexc('#b9bfc2'), 2.5, layer=lay)
        cv.paste(lay, mask)
        cv.rivet(x, y0 + (bottom - y0) * .45, 3)
    # 4. geschutpoort (kanonsloep) of blauw vaandel (andere troepen), zoals op het schip
    if kind == 2:
        _stamp(cv, PORT, W * .30, gun(W * .36) + d * .12, d * .40)
        _stamp(cv, PORT, W * .52, gun(W * .58) + d * .12, d * .40)
    cv.line(hull + [hull[0]], OUT, 5)
    # 5. dikke oranje reling, net als de rand van het schip
    cv.line(gunline, OUT, 15)
    cv.line(gunline, RAIL_M, 9)
    cv.line([(x, y - 2.5) for x, y in gunline], RAIL_L, 2.8)
    cv.line([(x, y + 3) for x, y in gunline], RAIL_D, 2)
    bx = W * (.50 if kind != 2 else .18)
    _stamp(cv, BANNER, bx, gun(bx) - d * .06, d * .58)
    # 6. achterspiegel en het bot met schedel op de boeg
    tx = xs
    cv.poly([(tx - 6, gun(tx) - 8), (tx + 8, gun(tx) - 8), (tx + 12, gun(tx) + d * .55), (tx - 2, gun(tx) + d * .5)], RAIL_D, OUT, 4)
    cv.line([(tx - 4, gun(tx) - 4), (tx + 9, gun(tx) - 4)], RAIL_L, 2.5)
    fh = d * .78
    _stamp(cv, FIGURE, xe - fh * .25, gun(xe) - fh * .55, fh)


def mini_ship(cv, kind, top, bottom, W):
    """De echte romp van het piratenschip (alles onder de rand, uit boatfront2.png), in het klein.
    Alleen de kanonsloep (kind 2) houdt de geschutpoorten; bij de anderen komen daar planken."""
    full = Image.open(f'{dst}/boatfront2.png').convert('RGBA')
    bx0, by0, bx1, by1 = full.getbbox()
    import numpy as np
    W0, H0 = full.size

    def cover(fx0, fx1):
        """Een geschutpoort dichtmaken. Elke rij krijgt de kleur van het hout er direct links en
        rechts naast (op precies dezelfde hoogte, dus de naden lopen gelijk door), met een lichte
        horizontale houtnerf. Geen gekopieerde kolommen, dus geen herhaald patroon."""
        x0p, x1p, y0p, y1p = int(fx0 * W0), int(fx1 * W0), int(.777 * H0), int(.884 * H0)
        fa = np.array(full)
        k = 18
        side = np.concatenate([fa[y0p:y1p, x0p - k:x0p], fa[y0p:y1p, x1p:x1p + k]], axis=1).astype(float)
        rgb = side[:, :, :3]
        grey = ((rgb.max(2) - rgb.min(2)) < 35) & (rgb.max(2) > 90)       # ijzer niet meetellen
        rgb_masked = np.where(grey[:, :, None], np.nan, rgb)
        row = np.nanmedian(rgb_masked, axis=1)                           # kleur per rij
        row = np.where(np.isnan(row), np.nanmedian(rgb, axis=1), row)
        w_ = x1p - x0p
        rnd = np.random.RandomState(7 + x0p)
        grain = rnd.normal(0, 1, (y1p - y0p, w_ + 40))
        kern = np.exp(-np.linspace(-2, 2, 25) ** 2); kern /= kern.sum()
        grain = np.apply_along_axis(lambda v: np.convolve(v, kern, 'same'), 1, grain)[:, 20:20 + w_]
        grain = grain / (grain.std() + 1e-6) * .05                       # +-5% lichter/donkerder
        out = np.clip(row[:, None, :] * (1 + grain[:, :, None]), 0, 255)
        fa[y0p:y1p, x0p:x1p, :3] = out.astype(np.uint8)
        fa[y0p:y1p, x0p:x1p, 3] = 255
        full.paste(Image.fromarray(fa))

    # Geschutpoorten per troep: matroos 1 (midden), musketier 2 (links en rechts), kanonsloep 3
    # precies de lijst van elke poort (niet de gebogen randen of het ijzer eronder)
    LEFT, MID, RIGHT = (.251, .367), (.389, .505), (.533, .649)
    if kind == 0:
        cover(*LEFT); cover(*RIGHT)
    elif kind == 1:
        cover(*MID)
    hull = full.crop((bx0, by0, bx1, by1))
    hw = W * .98
    hh = hw * hull.height / hull.width
    x0 = (W - hw) / 2
    y0 = top - hh * .10          # de hoge achterkant steekt iets boven de snijlijn uit
    cv.img.alpha_composite(hull.resize((int(hw * S), int(hh * S)), Image.LANCZOS), (int(x0 * S), int(y0 * S)))
    # bot met schedel op de boeg, net als bij het grote schip
    fh = hh * .62
    _stamp(cv, FIGURE, x0 + hw - fh * .55, y0 + hh * .02 - fh * .45, fh)


def pennant(cv, x, y, h, kind):
    """Eigen blauw vaandeltje met gekruiste botten, hangend aan een gouden stang."""
    w = h * .62
    blue, blue_d = hexc('#3f63b5'), hexc('#2a417f')
    pts = [(x, y), (x + w, y), (x + w, y + h * .82), (x + w * .5, y + h * .62), (x, y + h * .82)]
    cv.poly(pts, blue, OUT, 3.5)
    cv.poly([(x + w * .62, y + 2), (x + w - 2, y + 2), (x + w - 2, y + h * .78), (x + w * .62, y + h * .66)], blue_d, None, 0)
    cv.line([(x - 4, y), (x + w + 4, y)], OUT, 7)
    cv.line([(x - 4, y), (x + w + 4, y)], hexc('#e0b44e'), 3.5)
    s_ = w * .26
    for a in (1, -1):
        p0 = (x + w / 2 - s_, y + h * .36 - a * s_ * .7); p1 = (x + w / 2 + s_, y + h * .36 + a * s_ * .7)
        cv.line([p0, p1], OUT, s_ * .55)
        cv.line([p0, p1], hexc('#f6ecd2'), s_ * .3)
        for q in (p0, p1):
            cv.ellipse(q[0], q[1], s_ * .2, s_ * .2, hexc('#f6ecd2'), OUT, 2)


def gunport(cv, x, y, s):
    """Eigen geschutpoort: houten lijst, donker gat, zwarte kanonmond."""
    cv.poly([(x, y), (x + s, y), (x + s, y + s * .82), (x, y + s * .82)], hexc('#1b0e07'), OUT, 3.5)
    cv.line([(x + 1, y + 1), (x + s - 1, y + 1)], RAIL_M, 3)
    cv.line([(x + 1, y + s * .82 - 1), (x + s - 1, y + s * .82 - 1)], RAIL_D, 3)
    cv.ellipse(x + s / 2, y + s * .42, s * .30, s * .30, hexc('#4a4f55'), OUT, 3)
    cv.ellipse(x + s / 2, y + s * .42, s * .17, s * .17, hexc('#0a0a0a'), None, 0)
    cv.ellipse(x + s / 2 - s * .12, y + s * .30, s * .06, s * .06, (200, 205, 212, 220), None, 0)


def sloop_v3(cv, kind, top, bottom, W):
    """Piratensloep in de stijl van het piratenschip, maar een eigen ontwerp."""
    d = bottom - top
    xs, xe = W * .07, W * .88
    # zeeg: achter iets hoog, midden laag, voor omhoog naar de boeg
    def gun(x):
        t = (x - xs) / (xe - xs)
        return top - d * .20 * t ** 3 - d * .12 * (1 - t) ** 3
    gunline = [(xs + (xe - xs) * i / 40, gun(xs + (xe - xs) * i / 40)) for i in range(41)]
    bow = bez((xe, gun(xe)), (xe + W * .07, gun(xe) + d * .25), (xe - W * .01, bottom - d * .05), (W * .60, bottom + d * .04), 30)
    keel = bez((W * .60, bottom + d * .04), (W * .38, bottom + d * .08), (xs + W * .02, bottom - d * .02), (xs - W * .01, top + d * .45), 30)
    hull = gunline + bow[1:] + keel[1:] + [(xs - W * .01, gun(xs) + d * .1)]
    mask = cv.mask(hull)
    # planken (textuur van het schip), elke plank met een donkere naad en lichte bovenrand
    ph = d * .26
    tile = PLANKS.resize((max(1, int(ph * PLANKS.width / PLANKS.height * S)), max(1, int(ph * S))), Image.LANCZOS)
    lay = cv.layer()
    for yy in range(int((top - d * .4) * S), int((bottom + 8) * S), tile.height):
        off = (yy // tile.height % 2) * tile.width // 3
        for xx in range(-tile.width, int(W * S) + tile.width, tile.width):
            lay.alpha_composite(tile, (xx + off, yy))
    cv.paste(lay, mask)
    lay = cv.layer()
    for i in range(1, 6):
        t = i / 6
        seam = [(x, y + (bottom - y) * t) for x, y in gunline]
        cv.line(seam, (40, 16, 4, 170), 2.4, layer=lay)
        cv.line([(x, y + 2.2) for x, y in seam], (255, 200, 130, 60), 1.6, layer=lay)
    cv.paste(lay, mask)
    # schaduw onderaan en licht bovenaan, zodat de romp bol lijkt
    cv.vgrad(hull, (255, 210, 150, 0), (20, 8, 2, 110), top - d * .2, bottom + d * .1)
    # blauwe onderkant en de oranje lijst
    lay = cv.layer()
    cv.line([(x, y + (bottom - y) * .90) for x, y in gunline], HULL_BLUE, d * .30, layer=lay)
    cv.line([(x, y + (bottom - y) * .74) for x, y in gunline], OUT, 3, layer=lay)
    wale = [(x, y + (bottom - y) * .55) for x, y in gunline]
    cv.line(wale, OUT, d * .16, layer=lay)
    cv.line(wale, RAIL_M, d * .11, layer=lay)
    cv.line([(x, y - d * .03) for x, y in wale], RAIL_L, 2.6, layer=lay)
    cv.line([(x, y + d * .035) for x, y in wale], RAIL_D, 2, layer=lay)
    cv.paste(lay, mask)
    # ijzeren banden met klinknagels op het onderste deel
    for fx in (.30, .66):
        x = W * fx
        y0 = gun(x) + (bottom - gun(x)) * .55
        lay = cv.layer()
        cv.line([(x, y0), (x, bottom + 10)], hexc('#55595c'), 11, layer=lay)
        cv.line([(x - 3, y0), (x - 3, bottom + 10)], hexc('#b9bfc2'), 2.5, layer=lay)
        cv.paste(lay, mask)
        cv.rivet(x, y0 + (bottom - y0) * .5, 3)
    # geschutpoorten: per troep anders
    ports = {0: [.50], 1: [.40, .58], 2: [.30, .47, .64]}[kind]
    ps = d * .30
    for fx in ports:
        x = W * fx - ps / 2
        gunport(cv, x, gun(W * fx) + d * .14, ps)
    cv.line(hull + [hull[0]], OUT, 5)
    # klein verhoogd achterdekje met spijltjes
    sx0, sx1 = xs - W * .01, xs + W * .16
    rail_y = lambda x: gun(x) - d * .22
    cv.poly([(sx0, gun(sx0)), (sx1, gun(sx1)), (sx1, rail_y(sx1)), (sx0, rail_y(sx0))], (0, 0, 0, 0), None, 0)
    for i in range(5):
        x = sx0 + (sx1 - sx0) * i / 4
        cv.line([(x, gun(x)), (x, rail_y(x))], OUT, 6)
        cv.line([(x, gun(x)), (x, rail_y(x))], RAIL_D, 3)
    cv.line([(sx0 - 3, rail_y(sx0)), (sx1 + 3, rail_y(sx1))], OUT, 9)
    cv.line([(sx0 - 3, rail_y(sx0)), (sx1 + 3, rail_y(sx1))], RAIL_M, 5)
    cv.line([(sx0 - 3, rail_y(sx0) - 1.5), (sx1 + 3, rail_y(sx1) - 1.5)], RAIL_L, 1.8)
    # dikke oranje reling
    cv.line(gunline, OUT, 16)
    cv.line(gunline, RAIL_M, 10)
    cv.line([(x, y - 3) for x, y in gunline], RAIL_L, 3)
    cv.line([(x, y + 3.5) for x, y in gunline], RAIL_D, 2.2)
    # vaandeltje aan de achterkant
    pennant(cv, W * .14, gun(W * .14) + 2, d * .48, kind)
    # vastgebonden bot op de boeg
    bx, by = xe + W * .01, gun(xe) - d * .06
    s_ = d * .16
    p0, p1 = (bx - s_ * .6, by + s_ * .9), (bx + s_ * 1.1, by - s_ * .9)
    cv.line([p0, p1], OUT, s_ * .75)
    cv.line([p0, p1], hexc('#f6ecd2'), s_ * .45)
    for q in (p0, p1):
        for o in (-1, 1):
            cv.ellipse(q[0] + o * s_ * .14, q[1] + o * s_ * .14, s_ * .26, s_ * .26, hexc('#f6ecd2'), OUT, 2.5)
    for k_ in range(3):
        yy = by + s_ * .1 + k_ * 3.5 - 5
        cv.line([(bx - 5, yy), (bx + 7, yy - 3)], hexc('#c79a52'), 3)


def tied_bone(cv, bx, by, d):
    """Vastgebonden bot op de boeg."""
    s_ = d * .16
    p0, p1 = (bx - s_ * .6, by + s_ * .9), (bx + s_ * 1.1, by - s_ * .9)
    cv.line([p0, p1], OUT, s_ * .75)
    cv.line([p0, p1], hexc('#f6ecd2'), s_ * .45)
    for q in (p0, p1):
        for o in (-1, 1):
            cv.ellipse(q[0] + o * s_ * .14, q[1] + o * s_ * .14, s_ * .26, s_ * .26, hexc('#f6ecd2'), OUT, 2.5)
    for k_ in range(3):
        yy = by + s_ * .1 + k_ * 3.5 - 5
        cv.line([(bx - 5, yy), (bx + 7, yy - 3)], hexc('#c79a52'), 3)


def mini_ship_v2(cv, kind, top, bottom, W):
    d = bottom - top
    """Romp van het piratenschip als basis, maar een eigen bootje: zonder hoge achterkant,
    met een eigen schuine achtersteven, 2 geschutpoorten, eigen vaandeltje en een vastgebonden bot."""
    import numpy as np
    hull = Image.open(f'{dst}/boatfront2.png').convert('RGBA')
    hull = hull.crop(hull.getbbox())
    hull = hull.crop((int(hull.width * .36), 0, hull.width, hull.height))   # hoge achterkant + 1 poort eraf
    hull = hull.crop(hull.getbbox())
    # resten van de schedel op de boeg weghalen (beige botkleur, rechts)
    ha = np.array(hull); hr = ha[:, :, :3].astype(int)
    bone = (hr[:, :, 0] > 190) & (hr[:, :, 1] > 160) & (hr[:, :, 2] > 110) & (np.arange(ha.shape[1])[None, :] > ha.shape[1] * .80)
    from PIL import ImageFilter as _F
    bm = Image.fromarray((bone * 255).astype('uint8')).filter(_F.MaxFilter(9))
    ha[:, :, 3] = np.where(np.array(bm) > 0, 0, ha[:, :, 3])
    hull = Image.fromarray(ha); hull = hull.crop(hull.getbbox())
    hh = d * 1.05                                         # past precies in de hoogte van de boot
    hw = min(W * .96, hh * hull.width / hull.height * 1.15)   # iets breder getrokken: meer een sloep
    x0 = (W - hw) / 2
    y0 = top - hh * .05
    im = hull.resize((int(hw * S), int(hh * S)), Image.LANCZOS)
    # eigen achtersteven: onderaan schuin naar binnen
    a = np.array(im)
    H_, W_ = a.shape[:2]
    rows = np.arange(H_)[:, None] / H_
    cols = np.arange(W_)[None, :]
    edge = (W_ * .16) * rows ** 1.5
    a[:, :, 3] = np.where(cols < edge, 0, a[:, :, 3])
    cv.img.alpha_composite(Image.fromarray(a), (int(x0 * S), int(y0 * S)))
    stern = [(x0 + (hw * .16) * (t / 20) ** 1.5, y0 + hh * t / 20) for t in range(21)]
    cv.line(stern, OUT, 7)
    # oranje achtersteven met lichte rand
    post = [(x0 + 2, y0 - hh * .18), (x0 + 2, y0 + hh * .30)]
    cv.line(post, OUT, 13)
    cv.line(post, RAIL_M, 7)
    cv.line([(x - 2, y) for x, y in post], RAIL_L, 2)
    # eigen vaandeltje achterop en een vastgebonden bot op de boeg
    pennant(cv, x0 + hw * .03, y0 + hh * .02, hh * .42, kind)
    tied_bone(cv, x0 + hw * .90, y0 + hh * .02, hh * .9)


def mini_ship_v3(cv, kind, top, bottom, W):
    """Romp van het piratenschip als basis (zoals mini_ship), maar duidelijk een eigen bootje:
    rode vaandels i.p.v. blauwe, de middelste geschutpoort dichtgetimmerd en iets platter."""
    import numpy as np
    full = Image.open(f'{dst}/boatfront2.png').convert('RGBA')
    bx0, by0, bx1, by1 = full.getbbox()
    hull = full.crop((bx0, by0, bx1, by1))
    # middelste geschutpoort dichttimmeren met planken van het schip
    W0, H0 = full.size
    px0, px1, py0, py1 = int(.355 * W0) - bx0, int(.475 * W0) - bx0, int(.775 * H0) - by0, int(.885 * H0) - by0
    patch = PLANKS.resize((px1 - px0, py1 - py0), Image.LANCZOS)
    hull.alpha_composite(patch, (px0, py0))
    d_ = ImageDraw.Draw(hull)
    d_.rectangle((px0, py0, px1, py1), outline=OUT, width=4)
    for yy in (py0 + (py1 - py0) // 3, py0 + 2 * (py1 - py0) // 3):
        d_.line((px0 + 3, yy, px1 - 3, yy), fill=(40, 16, 4, 200), width=3)
    # blauwe vaandels rood maken (zelfde schaduw en licht)
    a = np.array(hull).astype(float)
    r, g, b_ = a[:, :, 0], a[:, :, 1], a[:, :, 2]
    blue = (b_ > r + 25) & (b_ > g + 5)
    lum = (r * .3 + g * .59 + b_ * .11)
    a[:, :, 0] = np.where(blue, np.clip(lum * 1.9, 0, 255), r)
    a[:, :, 1] = np.where(blue, np.clip(lum * .55, 0, 255), g)
    a[:, :, 2] = np.where(blue, np.clip(lum * .45, 0, 255), b_)
    hull = Image.fromarray(a.astype('uint8'))
    hw = W * .98
    hh = hw * hull.height / hull.width * .86              # iets platter dan het schip
    x0 = (W - hw) / 2
    y0 = top - hh * .10
    cv.img.alpha_composite(hull.resize((int(hw * S), int(hh * S)), Image.LANCZOS), (int(x0 * S), int(y0 * S)))
    fh = hh * .62
    _stamp(cv, FIGURE, x0 + hw - fh * .55, y0 + hh * .02 - fh * .45, fh)


DRAW = {0: stone_raft, 1: longship, 2: mini_ship}

meta = {}
for (e, k), sp in SPEC.items():
    im = Image.open(f'{src}/orig{e}{k}.png').convert('RGBA')
    W, H = im.size
    cut = int(H * sp['cut'])
    ch = im.copy()
    dr = ImageDraw.Draw(ch)
    dr.rectangle((0, cut, W, H), fill=(0, 0, 0, 0))
    for x0, y0, x1, y1 in sp['erase']:
        dr.rectangle((int(x0 * W), int(y0 * H), int(x1 * W), int(y1 * H)), fill=(0, 0, 0, 0))
    depth = int(H * sp['depth'])
    Wn = int(W * WIDEN)
    ox = (Wn - W) // 2
    lip = int(depth * .12)  # boot begint iets boven de snijlijn, zodat benen erachter verdwijnen
    Hn = cut - lip + depth + 6
    cv = Canvas(Wn, Hn)
    # character eerst (achter de boot)
    full = Image.new('RGBA', (Wn, Hn), (0, 0, 0, 0))
    full.alpha_composite(ch.crop((0, 0, W, min(H, Hn))), (ox, 0))
    DRAW[e](cv, k, cut - lip, cut - lip + depth, Wn)
    boat = cv.result()
    a = boat.split()[3].point(lambda v: 255 if v > 60 else 0).filter(ImageFilter.MaxFilter(5))
    rim = Image.new('RGBA', boat.size, OUT); rim.putalpha(a)
    rim.alpha_composite(boat); boat = rim
    full.alpha_composite(boat)
    # trim
    bb = full.split()[3].point(lambda v: 255 if v > 90 else 0).getbbox()
    full = full.crop((0, 0, Wn, bb[3]))
    # breedte-factor t.o.v. origineel (voor de game) en verschuiving
    full.save(f'{dst}/troop{e}{k}.png')
    meta[f'{e}{k}'] = dict(widen=round(Wn / W, 4))
print(json.dumps(meta))
