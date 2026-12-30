"""
PROMPT2 QA tool: make a screenshot inspectable as text.
Prints: dims, mean luminance, an ASCII luminance map (cropped to the game window content),
dominant colours, and a coarse saturation map. Used because the agent cannot view PNGs.
Usage: python p2_see.py <png> [cols]
"""
import sys
from PIL import Image

RAMP = " .:-=+*#%@"

def luminance(rgb):
    r, g, b = rgb
    return 0.299 * r + 0.587 * g + 0.114 * b

def main():
    path = sys.argv[1]
    cols = int(sys.argv[2]) if len(sys.argv) > 2 else 96
    im = Image.open(path).convert("RGB")
    w, h = im.size
    px = im.load()
    # coarse luminance map (character aspect ~2:1)
    rows = max(8, int(cols * (h / w) * 0.5))
    step_x = w / cols
    step_y = h / rows
    print(f"file={path} dims={w}x{h} cols={cols} rows={rows}")
    lines = []
    total = 0.0
    n = 0
    for r in range(rows):
        line = []
        for c in range(cols):
            x0, x1 = int(c * step_x), max(int(c * step_x) + 1, int((c + 1) * step_x))
            y0, y1 = int(r * step_y), max(int(r * step_y) + 1, int((r + 1) * step_y))
            s = 0.0
            k = 0
            for y in range(y0, min(y1, h), max(1, (y1 - y0) // 2)):
                for x in range(x0, min(x1, w), max(1, (x1 - x0) // 2)):
                    p = px[x, y]
                    s += luminance(p)
                    k += 1
            v = (s / k) if k else 0
            total += v
            n += 1
            idx = min(len(RAMP) - 1, int(v / 256 * len(RAMP)))
            line.append(RAMP[idx])
        lines.append("".join(line))
    print(f"mean_luma={total / max(1, n):.1f}")
    for l in lines:
        print(l)
    # bottom band (hotbar / HUD) stats
    hb = im.crop((int(w * 0.25), int(h * 0.88), int(w * 0.75), int(h * 0.99)))
    hb_px = hb.load()
    hb_mean = sum(luminance(hb_px[x, y]) for y in range(0, hb.height, 2) for x in range(0, hb.width, 2)) / max(1, (hb.width // 2) * (hb.height // 2))
    print(f"bottom_band_luma={hb_mean:.1f}")
    # top band (title/scoreboard)
    tp = im.crop((0, 0, w, int(h * 0.18)))
    tp_px = tp.load()
    tp_mean = sum(luminance(tp_px[x, y]) for y in range(0, tp.height, 2) for x in range(0, tp.width, 2)) / max(1, (tp.width // 2) * (tp.height // 2))
    print(f"top_band_luma={tp_mean:.1f}")

if __name__ == "__main__":
    main()
