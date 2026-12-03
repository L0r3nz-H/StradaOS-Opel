#!/usr/bin/env python3
"""Render the geometric 24dp white car silhouette as legacy notification PNGs.

No Android SDK or imaging dependencies required. Geometry is in dp, with 4x4
coverage sampling for rounded edges. Every visible pixel is white; alpha carries
edge coverage. Checked-in PNGs are the assets Android actually loads.
"""
from pathlib import Path
import struct
import zlib

ROOT = Path(__file__).resolve().parents[2] / 'app/src/main/res'
DENSITIES = {'ldpi': 18, 'mdpi': 24, 'hdpi': 36, 'xhdpi': 48, 'xxhdpi': 72, 'xxxhdpi': 96}
RECTS = ((5, 5, 19, 14, 3), (2, 10, 22, 19, 2),
         (4, 17, 8, 22, 1), (16, 17, 20, 22, 1))


def inside(x, y):
    for left, top, right, bottom, radius in RECTS:
        if not (left <= x <= right and top <= y <= bottom):
            continue
        cx = min(max(x, left + radius), right - radius)
        cy = min(max(y, top + radius), bottom - radius)
        if (x - cx) ** 2 + (y - cy) ** 2 <= radius ** 2:
            return True
    return False


def chunk(kind, data):
    return (struct.pack('>I', len(data)) + kind + data +
            struct.pack('>I', zlib.crc32(kind + data) & 0xFFFFFFFF))


def render(size):
    rows = bytearray()
    for y in range(size):
        rows.append(0)  # PNG filter: none.
        for x in range(size):
            covered = sum(inside((x + (sx + .5) / 4) * 24 / size,
                                 (y + (sy + .5) / 4) * 24 / size)
                          for sy in range(4) for sx in range(4))
            rows.extend((255, 255, 255, round(255 * covered / 16)))
    return (b'\x89PNG\r\n\x1a\n' +
            chunk(b'IHDR', struct.pack('>IIBBBBB', size, size, 8, 6, 0, 0, 0)) +
            chunk(b'IDAT', zlib.compress(bytes(rows), 9)) + chunk(b'IEND', b''))


if __name__ == '__main__':
    for density, size in DENSITIES.items():
        path = ROOT / ('drawable-' + density) / 'ic_obd_notification.png'
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(render(size))
