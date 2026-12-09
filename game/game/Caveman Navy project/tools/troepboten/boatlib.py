"""Kleine tekenbibliotheek voor cartoon-boten met dikke contouren (supersampled)."""
import math, random
from PIL import Image, ImageDraw, ImageFilter, ImageChops

S = 3  # supersampling

OUT = (38, 22, 12, 255)


def hexc(h, a=255):
    h = h.lstrip('#')
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


def mix(c1, c2, t):
    return tuple(int(round(c1[i] + (c2[i] - c1[i]) * t)) for i in range(4))


def bez(p0, p1, p2, p3, n=40):
    pts = []
    for i in range(n + 1):
        t = i / n
        a = (1 - t) ** 3; b = 3 * (1 - t) ** 2 * t; c = 3 * (1 - t) * t * t; d = t ** 3
        pts.append((a * p0[0] + b * p1[0] + c * p2[0] + d * p3[0], a * p0[1] + b * p1[1] + c * p2[1] + d * p3[1]))
    return pts


class Canvas:
    def __init__(self, w, h):
        self.w, self.h = w, h
        self.img = Image.new('RGBA', (w * S, h * S), (0, 0, 0, 0))

    def sc(self, pts):
        return [(x * S, y * S) for x, y in pts]

    def layer(self):
        return Image.new('RGBA', self.img.size, (0, 0, 0, 0))

    def mask(self, pts):
        m = Image.new('L', self.img.size, 0)
        ImageDraw.Draw(m).polygon(self.sc(pts), fill=255)
        return m

    def paste(self, lay, mask=None):
        if mask is not None:
            a = ImageChops.multiply(lay.split()[3], mask)
            lay = lay.copy(); lay.putalpha(a)
        self.img.alpha_composite(lay)

    def poly(self, pts, fill, outline=OUT, width=5):
        d = ImageDraw.Draw(self.img)
        d.polygon(self.sc(pts), fill=fill)
        if outline and width:
            self.line(pts + [pts[0]], outline, width)

    def line(self, pts, color, width, layer=None):
        img = layer if layer is not None else self.img
        d = ImageDraw.Draw(img)
        w = int(width * S)
        sp = self.sc(pts)
        d.line(sp, fill=color, width=w, joint='curve')
        r = w / 2
        for x, y in (sp[0], sp[-1]):
            d.ellipse((x - r, y - r, x + r, y + r), fill=color)

    def ellipse(self, cx, cy, rx, ry, fill, outline=OUT, width=4, layer=None):
        img = layer if layer is not None else self.img
        d = ImageDraw.Draw(img)
        box = ((cx - rx) * S, (cy - ry) * S, (cx + rx) * S, (cy + ry) * S)
        if outline and width:
            o = width * S / 2
            d.ellipse((box[0] - o, box[1] - o, box[2] + o, box[3] + o), fill=outline)
        d.ellipse(box, fill=fill)

    def vgrad(self, pts, top, bottom, y0, y1):
        """Vul polygoon met verticaal verloop."""
        lay = self.layer()
        d = ImageDraw.Draw(lay)
        for yy in range(int(y0 * S), int(y1 * S) + 1):
            t = min(1, max(0, (yy / S - y0) / max(1, (y1 - y0))))
            d.line([(0, yy), (lay.width, yy)], fill=mix(top, bottom, t))
        self.paste(lay, self.mask(pts))

    def grain(self, pts, color, n, seed=1, length=(10, 30)):
        rnd = random.Random(seed)
        lay = self.layer()
        xs = [p[0] for p in pts]; ys = [p[1] for p in pts]
        for _ in range(n):
            x = rnd.uniform(min(xs), max(xs)); y = rnd.uniform(min(ys), max(ys))
            l = rnd.uniform(*length)
            self.line([(x, y), (x + l, y + rnd.uniform(-1, 1))], color, 1.4, layer=lay)
        self.paste(lay, self.mask(pts))

    def rivet(self, x, y, r=3.2):
        self.ellipse(x, y, r, r, hexc('#9aa3a8'), OUT, 2)
        self.ellipse(x - r * .3, y - r * .3, r * .35, r * .35, hexc('#e6ecef'), None, 0)

    def result(self):
        return self.img.resize((self.w, self.h), Image.LANCZOS)


def outline_only(cv, pts, width=5):
    cv.line(pts + [pts[0]], OUT, width)
