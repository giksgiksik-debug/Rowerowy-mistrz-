#!/usr/bin/env python3
"""Render the catalog-mapped Polish road-sign SVGs into a review contact sheet."""
from pathlib import Path
import re
import xml.etree.ElementTree as ET

import cairosvg
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "app/src/main/assets"
MAPPING = ROOT / "app/src/main/java/pl/rowerowymistrz/app/domain/education/RoadSignSvgAssets.kt"
OUT = ROOT / "road-sign-contact-sheet"
CELL_W, CELL_H = 280, 230
IMAGE_W, IMAGE_H = 240, 175
COLS = 4
ROWS_PER_PAGE = 14

text = MAPPING.read_text(encoding="utf-8")
entries = re.findall(r'"([^"]+)"\\s+to\\s+"([^"]+\\.svg)"', text)
if not entries:
    raise SystemExit("No SVG mappings found in RoadSignSvgAssets.kt")

font_path = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
bold_path = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
font = ImageFont.truetype(font_path, 18)
small = ImageFont.truetype(font_path, 12)
bold = ImageFont.truetype(bold_path, 17)

OUT.mkdir(parents=True, exist_ok=True)
records = []
for code, relative in entries:
    path = ASSETS / relative
    if not path.is_file():
        records.append((code, relative, None, "MISSING FILE"))
        continue
    try:
        ET.parse(path)
        png = cairosvg.svg2png(url=str(path), output_width=IMAGE_W, output_height=IMAGE_H)
        import io
        rendered = Image.open(io.BytesIO(png)).convert("RGBA")
        records.append((code, relative, rendered, ""))
    except Exception as exc:
        records.append((code, relative, None, f"RENDER ERROR: {type(exc).__name__}: {exc}"))

for page_index in range((len(records) + COLS * ROWS_PER_PAGE - 1) // (COLS * ROWS_PER_PAGE)):
    page_records = records[page_index * COLS * ROWS_PER_PAGE:(page_index + 1) * COLS * ROWS_PER_PAGE]
    rows = (len(page_records) + COLS - 1) // COLS
    sheet = Image.new("RGB", (COLS * CELL_W, rows * CELL_H), "#e9eeeb")
    draw = ImageDraw.Draw(sheet)
    for i, (code, relative, rendered, error) in enumerate(page_records):
        x = (i % COLS) * CELL_W
        y = (i // COLS) * CELL_H
        draw.rounded_rectangle((x + 8, y + 8, x + CELL_W - 8, y + CELL_H - 8), radius=12, fill="white", outline="#c8d2cc", width=2)
        draw.text((x + 18, y + 15), code, fill="#163b2c", font=bold)
        if rendered is not None:
            bg = Image.new("RGBA", (IMAGE_W, IMAGE_H), "white")
            bg.alpha_composite(rendered, ((IMAGE_W-rendered.width)//2, (IMAGE_H-rendered.height)//2))
            sheet.paste(bg.convert("RGB"), (x + (CELL_W-IMAGE_W)//2, y + 42))
        else:
            draw.text((x + 18, y + 90), error, fill="#a32121", font=small)
        draw.text((x + 15, y + CELL_H - 26), relative, fill="#64716a", font=small)
    out_file = OUT / f"road-sign-contact-sheet-{page_index + 1:02d}.png"
    sheet.save(out_file, optimize=True)

with (OUT / "review-index.csv").open("w", encoding="utf-8") as f:
    f.write("code,asset_path,status\\n")
    for code, relative, rendered, error in records:
        status = "OK" if rendered is not None else error
        f.write('"' + code.replace('"', '""') + '","' + relative.replace('"', '""') + '","' + status.replace('"', '""') + '"\\n')

print(f"Mapped: {len(records)}; rendered: {sum(1 for r in records if r[2] is not None)}; errors: {sum(1 for r in records if r[2] is None)}")
