"""Draws the app icons (four shapes on ink) into the given folder."""
import sys
from PIL import Image, ImageDraw

def icon(size, pad):
    s = size * 4
    im = Image.new('RGBA', (s, s), '#16161d')
    d = ImageDraw.Draw(im)
    u = (s - 2 * pad * 4) / 24
    o = pad * 4
    P = lambda x, y: (o + x * u, o + y * u)
    d.ellipse([*P(2, 3), *P(10, 11)], fill='#2b59ff')
    d.rounded_rectangle([*P(13, 3), *P(21, 11)], radius=1.5 * u, fill='#d62f33')
    d.polygon([P(6, 13), P(10.5, 21), P(1.5, 21)], fill='#cf8a00')
    d.polygon([P(17, 13), P(21, 17), P(17, 21), P(13, 17)], fill='#9b3fd0')
    return im.resize((size, size), Image.LANCZOS)

out = sys.argv[1] if len(sys.argv) > 1 else 'web'
icon(192, 30).save(f'{out}/icon-192.png')
icon(512, 80).save(f'{out}/icon-512.png')
icon(512, 130).save(f'{out}/icon-maskable-512.png')
