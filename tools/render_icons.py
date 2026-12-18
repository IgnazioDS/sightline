"""Render Sightline's original icons from the bird outline in domain/Bird.kt.

Run from the repo root: python3 tools/render_icons.py

Pure standard library: scanline fill with vertical anti-aliasing, PNG written with zlib.
"""
import struct
import zlib
from pathlib import Path

REPO = Path(__file__).resolve().parent.parent / "app/src/main/res"

# Same points as BIRD_OUTLINE in domain/Bird.kt (wall units, u right, v up).
BIRD = [
    (0.46, -0.13), (0.32, -0.07), (0.26, 0.03), (0.14, 0.01),
    (0.06, -0.03), (-0.10, 0.09), (-0.36, 0.27), (-0.26, 0.13),
    (-0.14, 0.01), (-0.12, -0.09), (-0.30, -0.13), (-0.46, -0.17),
    (-0.36, -0.20), (-0.42, -0.27), (-0.16, -0.25), (0.02, -0.27),
    (0.18, -0.25), (0.30, -0.21), (0.34, -0.17),
]
BIRD_WIDTH_UNITS = 0.92  # u from -0.46 to 0.46

GOLD = (255, 204, 102)       # matches the SOLVED colour in LevelScene
BACKDROP = (10, 13, 20)      # matches BACKDROP_COLOR in LevelScene
WHITE = (255, 255, 255)
SUBSAMPLES = 4


def bird_alpha(size, frac):
    """Return rows of coverage values (0..1) for the bird centred on a square canvas."""
    k = size * frac / BIRD_WIDTH_UNITS
    pts = [(size / 2 + u * k, size / 2 - v * k) for u, v in BIRD]
    edges = [(pts[i], pts[(i + 1) % len(pts)]) for i in range(len(pts))]
    rows = []
    for y in range(size):
        cov = [0.0] * size
        for s in range(SUBSAMPLES):
            sy = y + (s + 0.5) / SUBSAMPLES
            xs = []
            for (x1, y1), (x2, y2) in edges:
                if (y1 > sy) != (y2 > sy):
                    xs.append(x1 + (sy - y1) * (x2 - x1) / (y2 - y1))
            xs.sort()
            for i in range(0, len(xs) - 1, 2):
                a = max(0.0, min(size, xs[i]))
                b = max(0.0, min(size, xs[i + 1]))
                ia, ib = int(a), int(b)
                if ia == ib:
                    cov[ia] += (b - a) / SUBSAMPLES
                    continue
                cov[ia] += (ia + 1 - a) / SUBSAMPLES
                for x in range(ia + 1, ib):
                    cov[x] += 1 / SUBSAMPLES
                if ib < size:
                    cov[ib] += (b - ib) / SUBSAMPLES
        rows.append([min(1.0, c) for c in cov])
    return rows


def write_png(path, size, pixel_rgba):
    """pixel_rgba(x, y) -> (r, g, b, a) with 0..255 ints."""
    raw = bytearray()
    for y in range(size):
        raw.append(0)
        for x in range(size):
            raw.extend(pixel_rgba(x, y))
    def chunk(tag, data):
        body = tag + data
        return struct.pack(">I", len(data)) + body + struct.pack(">I", zlib.crc32(body) & 0xFFFFFFFF)
    header = struct.pack(">IIBBBBB", size, size, 8, 6, 0, 0, 0)
    png = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", header) + chunk(b"IDAT", zlib.compress(bytes(raw), 9)) + chunk(b"IEND", b"")
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(png)
    print("wrote", path, len(png), "bytes")


def solid_rgba(color, alpha=255):
    return lambda x, y: (color[0], color[1], color[2], alpha)


def bird_over(alpha_rows, fg, bg=None):
    """Bird colour over an optional opaque background, or transparent when bg is None."""
    def px(x, y):
        a = alpha_rows[y][x]
        if bg is None:
            return (fg[0], fg[1], fg[2], int(round(a * 255)))
        r = int(round(bg[0] * (1 - a) + fg[0] * a))
        g = int(round(bg[1] * (1 - a) + fg[1] * a))
        b = int(round(bg[2] * (1 - a) + fg[2] * a))
        return (r, g, b, 255)
    return px


def alpha_only(alpha_rows, color):
    return lambda x, y: (color[0], color[1], color[2], int(round(alpha_rows[y][x] * 255)))


def main():
    res = REPO
    size = 1024
    bird62 = bird_alpha(size, 0.62)
    write_png(res / "drawable/icon_3d_layer_0.png", size, solid_rgba(BACKDROP))
    write_png(res / "drawable/icon_3d_layer_1.png", size, bird_over(bird62, GOLD))
    write_png(res / "drawable/icon_3d_sdf_0.png", size, solid_rgba(WHITE))
    write_png(res / "drawable/icon_3d_sdf_1.png", size, alpha_only(bird62, WHITE))
    write_png(res / "mipmap-xxxhdpi/ic_spatial_launcher.png", size, bird_over(bird62, GOLD, BACKDROP))
    fg = 1424
    write_png(res / "drawable/ic_launcher_foreground.png", fg, bird_over(bird_alpha(fg, 0.5), GOLD))


if __name__ == "__main__":
    main()
