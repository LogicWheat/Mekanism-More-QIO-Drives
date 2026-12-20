"""Generate copper fluid-drive and osmium chemical-drive textures from Mekanism's originals.

The casing pixels of Mekanism's QIO drive sprites are neutral grey. We keep their
exact alpha mask and positions, keep the coloured tier LEDs and golden contacts,
and recolour only the neutral casing pixels along a copper ramp sampled from
vanilla Minecraft's copper block and copper ingot textures.
"""
from __future__ import annotations

import json
import os
import shutil
from collections import Counter
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
# Sibling checkout by default; override with MEKANISM_ASSETS for another layout.
MEK = os.environ.get(
    "MEKANISM_ASSETS",
    os.path.join(os.path.dirname(ROOT), "sources", "Mekanism", "src", "main", "resources", "assets", "mekanism"),
)
OUT_ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "qio_drives")
PREVIEW = os.path.join(ROOT, "docs", "preview")
os.makedirs(PREVIEW, exist_ok=True)

# Vanilla copper palette (copper block + copper ingot highlights), ordered shadow -> highlight.
RAMP = [
    (0.00, (109, 52, 33)),   # #6d3421 copper ingot deep shadow
    (0.12, (138, 65, 41)),   # #8a4129 copper ingot shadow
    (0.28, (156, 78, 49)),   # #9c4e31 copper ingot shadow
    (0.42, (178, 98, 71)),   # #b26247 copper block
    (0.56, (200, 116, 86)),  # #c87456 copper block
    (0.70, (214, 123, 91)),  # #d67b5b copper block
    (0.82, (231, 124, 86)),  # #e77c56 copper ingot
    (0.92, (252, 153, 130)), # #fc9982 copper ingot highlight
    (1.00, (251, 195, 182)), # #fbc3b6 copper ingot specular highlight
]

TIERS = {
    "qio_drive_base.png": "qio_fluid_drive.png",
    "qio_drive_hyper_dense.png": "hyper_dense_qio_fluid_drive.png",
    "qio_drive_time_dilating.png": "time_dilating_qio_fluid_drive.png",
    "qio_drive_supermassive.png": "supermassive_qio_fluid_drive.png",
}

# Mekanism osmium ingot palette (slate/blue-grey with cyan-white highlights), shadow -> highlight.
OSMIUM_RAMP = [
    (0.00, (62, 78, 84)),    # deep osmium shadow (scaled from ingot #5d6d75)
    (0.12, (93, 109, 117)),  # #5d6d75 osmium ingot shadow
    (0.28, (104, 126, 128)), # #687e80 osmium ingot green-grey
    (0.42, (127, 148, 158)), # osmium ingot midtone
    (0.56, (169, 178, 196)), # #a9b2c4 osmium ingot body
    (0.70, (179, 194, 213)), # #b3c2d5 osmium ingot light body
    (0.82, (203, 226, 238)), # #cbe2ee osmium ingot highlight
    (0.92, (217, 243, 252)), # #d9f3fc osmium ingot bright highlight
    (1.00, (255, 255, 255)), # #ffffff osmium ingot specular
]

CHEMICAL_TIERS = {
    "qio_drive_base.png": "qio_chemical_drive.png",
    "qio_drive_hyper_dense.png": "hyper_dense_qio_chemical_drive.png",
    "qio_drive_time_dilating.png": "time_dilating_qio_chemical_drive.png",
    "qio_drive_supermassive.png": "supermassive_qio_chemical_drive.png",
}

# Source native lead sprite -> (osmium chemical sprite, radioactive composite sprite)
RADIOACTIVE_TIERS = {
    "qio_drive_base.png": ("qio_chemical_drive.png", "qio_radioactive_drive.png"),
    "qio_drive_hyper_dense.png": ("hyper_dense_qio_chemical_drive.png", "hyper_dense_qio_radioactive_drive.png"),
    "qio_drive_time_dilating.png": ("time_dilating_qio_chemical_drive.png", "time_dilating_qio_radioactive_drive.png"),
    "qio_drive_supermassive.png": ("supermassive_qio_chemical_drive.png", "supermassive_qio_radioactive_drive.png"),
}

HAZARD_YELLOW = (244, 208, 36, 255)


def ramp_color(t: float, ramp) -> tuple[int, int, int]:
    t = max(0.0, min(1.0, t))
    for (t0, c0), (t1, c1) in zip(ramp, ramp[1:]):
        if t <= t1:
            u = (t - t0) / (t1 - t0) if t1 > t0 else 0.0
            return tuple(round(a + (b - a) * u) for a, b in zip(c0, c1))
    return ramp[-1][1]


def recolor_casing(src: Image.Image, lo: float, hi: float, sat_threshold: float = 10.0, ramp=None) -> Image.Image:
    if ramp is None:
        ramp = RAMP
    out = Image.new("RGBA", src.size)
    for y in range(src.height):
        for x in range(src.width):
            r, g, b, a = src.getpixel((x, y))
            if a == 0:
                out.putpixel((x, y), (r, g, b, a))
                continue
            maxc, minc = max(r, g, b), min(r, g, b)
            lum = 0.2126 * r + 0.7152 * g + 0.0722 * b
            # Neutral pixels are casing. Saturated pixels are LEDs/tier accents/contacts and stay untouched.
            if a >= 250 and (maxc - minc) <= sat_threshold:
                out.putpixel((x, y), ramp_color((lum - lo) / (hi - lo), ramp) + (a,))
            else:
                out.putpixel((x, y), (r, g, b, a))
    return out


def generate_item_icons():
    out_dir = os.path.join(OUT_ASSETS, "textures", "item")
    os.makedirs(out_dir, exist_ok=True)
    sheet = Image.new("RGBA", (128 * 4, 128 * 2 + 16), (30, 24, 21, 255))
    for i, (src_name, dst_name) in enumerate(TIERS.items()):
        src = Image.open(os.path.join(MEK, "textures", "item", src_name)).convert("RGBA")
        assert src.size == (16, 16)
        out = recolor_casing(src, 51.0, 192.0)
        out.save(os.path.join(out_dir, dst_name))
        # Native (top) and copper (bottom), nearest-neighbour 8x for inspection.
        sheet.alpha_composite(src.resize((128, 128), Image.Resampling.NEAREST), (i * 128, 8))
        sheet.alpha_composite(out.resize((128, 128), Image.Resampling.NEAREST), (i * 128, 144))
        # Save one large reference preview too.
        out.resize((256, 256), Image.Resampling.NEAREST).save(os.path.join(PREVIEW, "copper_" + dst_name))
    sheet.save(os.path.join(PREVIEW, "copper_drive_icons_comparison.png"))

def generate_chemical_icons():
    out_dir = os.path.join(OUT_ASSETS, "textures", "item")
    os.makedirs(out_dir, exist_ok=True)
    sheet = Image.new("RGBA", (128 * 4, 128 * 2 + 16), (18, 24, 28, 255))
    for i, (src_name, dst_name) in enumerate(CHEMICAL_TIERS.items()):
        src = Image.open(os.path.join(MEK, "textures", "item", src_name)).convert("RGBA")
        assert src.size == (16, 16)
        out = recolor_casing(src, 51.0, 192.0, ramp=OSMIUM_RAMP)
        out.save(os.path.join(out_dir, dst_name))
        sheet.alpha_composite(src.resize((128, 128), Image.Resampling.NEAREST), (i * 128, 8))
        sheet.alpha_composite(out.resize((128, 128), Image.Resampling.NEAREST), (i * 128, 144))
        out.resize((256, 256), Image.Resampling.NEAREST).save(os.path.join(PREVIEW, "osmium_" + dst_name))
    sheet.save(os.path.join(PREVIEW, "osmium_drive_icons_comparison.png"))


def generate_mod_icon():
    """Stacked supermassive drives: osmium chemical drive behind upper-left, copper fluid drive in front lower-right."""
    item_dir = os.path.join(OUT_ASSETS, "textures", "item")
    chemical = Image.open(os.path.join(item_dir, "supermassive_qio_chemical_drive.png")).convert("RGBA").resize((128, 128), Image.Resampling.NEAREST)
    fluid = Image.open(os.path.join(item_dir, "supermassive_qio_fluid_drive.png")).convert("RGBA").resize((128, 128), Image.Resampling.NEAREST)
    icon = Image.new("RGBA", (128, 128), (214, 214, 214, 255))
    # Visible sprite bounds are (16,32)-(112,96) at 8x. Negative sprite offsets position the bodies.
    chemical_pos = (-12, -12)  # moved one pixel-cell (8px) down: body bounds (4,20)-(100,84)
    fluid_pos = (12, 12)       # moved one pixel-cell (8px) up: body bounds (28,44)-(124,108), drawn on top

    def layer_at(sprite, x, y):
        layer = Image.new("RGBA", (128, 128), (0, 0, 0, 0))
        layer.paste(sprite, (x, y), sprite)
        return layer

    icon = Image.alpha_composite(icon, layer_at(chemical, *chemical_pos))
    # Soft pixel-art shadow under the top fluid drive to separate the two casings.
    shadow_alpha = fluid.getchannel("A").point(lambda a: int(a * 0.45))
    shadow = Image.new("RGBA", (128, 128), (0, 0, 0, 0))
    shadow.putalpha(shadow_alpha)
    icon = Image.alpha_composite(icon, layer_at(shadow, fluid_pos[0] + 4, fluid_pos[1] + 4))
    icon = Image.alpha_composite(icon, layer_at(fluid, *fluid_pos))
    icon.save(os.path.join(ROOT, "icon.png"))
    icon.resize((256, 256), Image.Resampling.NEAREST).save(os.path.join(PREVIEW, "qio_drives_icon_preview.png"))


def radioactive_middle_bounds(y: int) -> tuple[int, int]:
    """Slanted central lead region over the 12x8 drive body, matching the supplied split diagram."""
    row = y - 4
    starts = (6, 6, 5, 5, 5, 5, 4, 4)
    ends = (11, 11, 10, 10, 10, 10, 9, 9)
    return starts[row], ends[row]


def generate_radioactive_icons():
    out_dir = os.path.join(OUT_ASSETS, "textures", "item")
    os.makedirs(out_dir, exist_ok=True)
    sheet = Image.new("RGBA", (128 * 3, 128 * 4), (24, 24, 28, 255))
    for i, (src_name, (chem_name, radio_name)) in enumerate(RADIOACTIVE_TIERS.items()):
        lead = Image.open(os.path.join(MEK, "textures", "item", src_name)).convert("RGBA")
        osmium = Image.open(os.path.join(out_dir, chem_name)).convert("RGBA")
        assert lead.size == (16, 16) and osmium.size == (16, 16)
        out = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        for y in range(4, 12):
            start, end = radioactive_middle_bounds(y)
            for x in range(2, 14):
                # Sides use the osmium chemical casing; the slanted middle strip uses native lead QIO casing.
                source = lead if start <= x <= end else osmium
                pixel = source.getpixel((x, y))
                if pixel[3] > 0:
                    out.putpixel((x, y), pixel)
        # Every tier has its rightmost gold contact at x11..12, y9..11; the block above it uses lead, not osmium.
        for y in range(4, 10):
            for x in (11, 12):
                pixel = lead.getpixel((x, y))
                if pixel[3] > 0:
                    out.putpixel((x, y), pixel)
        # The tier indicator LED occupies x2..3 at y6. Continue it with one yellow line across the lead center.
        for x in range(4, 13):
            if out.getpixel((x, 6))[3] > 0:
                out.putpixel((x, 6), HAZARD_YELLOW)
        out.save(os.path.join(out_dir, radio_name))
        out.resize((256, 256), Image.Resampling.NEAREST).save(os.path.join(PREVIEW, "radioactive_" + radio_name))
        for col, image in enumerate((lead, osmium, out)):
            sheet.alpha_composite(image.resize((128, 128), Image.Resampling.NEAREST), (col * 128, i * 128))
    sheet.save(os.path.join(PREVIEW, "radioactive_drive_icons_comparison.png"))


def generate_array_side():
    out_dir = os.path.join(OUT_ASSETS, "textures", "block", "qio_drive_array")
    os.makedirs(out_dir, exist_ok=True)
    src = Image.open(os.path.join(MEK, "textures", "block", "qio_drive_array", "side.png")).convert("RGBA")
    assert src.size == (16, 16)
    out = recolor_casing(src, 36.0, 206.0, sat_threshold=14.0)
    paint_striped_array_drive_faces(out, src, COPPER_DRIVE_TOP, COPPER_DRIVE_BOTTOM)
    out.save(os.path.join(out_dir, "copper_side.png"))
    sheet = Image.new("RGBA", (16 * 2 * 8, 16 * 8), (30, 24, 21, 255))
    sheet.alpha_composite(src.resize((128, 128), Image.Resampling.NEAREST), (0, 0))
    sheet.alpha_composite(out.resize((128, 128), Image.Resampling.NEAREST), (128, 0))
    sheet.save(os.path.join(PREVIEW, "copper_array_side_comparison.png"))
    osmium = recolor_casing(src, 36.0, 206.0, sat_threshold=14.0, ramp=OSMIUM_RAMP)
    paint_striped_array_drive_faces(osmium, src, OSMIUM_DRIVE_TOP, OSMIUM_DRIVE_BOTTOM)
    osmium.save(os.path.join(out_dir, "osmium_side.png"))
    sheet = Image.new("RGBA", (16 * 2 * 8, 16 * 8), (18, 24, 28, 255))
    sheet.alpha_composite(src.resize((128, 128), Image.Resampling.NEAREST), (0, 0))
    sheet.alpha_composite(osmium.resize((128, 128), Image.Resampling.NEAREST), (128, 0))
    sheet.save(os.path.join(PREVIEW, "osmium_array_side_comparison.png"))
    # Radioactive array casing: osmium outer regions, native lead center, one yellow line after the status LED.
    radioactive = osmium.copy()
    for y in range(16):
        center_start = 5 - round(y * 2 / 15)
        center_end = 12 - round(y * 2 / 15)
        for x in range(16):
            if center_start <= x <= center_end:
                radioactive.putpixel((x, y), src.getpixel((x, y)))
    # The array model samples x1..8, y10..12. Preserve native vertical light/dark stripes on the upper row,
    # with osmium sides and a lead center. The LED overlays the lower-left corner, so the yellow line
    # runs along the lower row immediately after it (x3..7), ending at the right osmium edge.
    top_factors = row_luma_factors(src, 11)
    bottom_factors = row_luma_factors(src, 12)
    top_face_factors = row_luma_factors(src, 10)
    for i, x in enumerate(range(2, 9)):
        osmium_side = x in (2, 3, 7, 8)
        if osmium_side:
            radioactive.putpixel((x, 11), scale_color(OSMIUM_DRIVE_TOP, top_factors[i]))
            radioactive.putpixel((x, 10), scale_color(OSMIUM_DRIVE_TOP, top_face_factors[i]))
        else:
            # Center lead pixels are copied verbatim from the ordinary QIO drive at the same positions.
            radioactive.putpixel((x, 11), src.getpixel((x, 11)))
            radioactive.putpixel((x, 10), src.getpixel((x, 10)))
    radioactive.putpixel((2, 12), scale_color(OSMIUM_DRIVE_BOTTOM, 0.85))
    for x in range(3, 8):
        radioactive.putpixel((x, 12), HAZARD_YELLOW)
    radioactive.putpixel((8, 12), scale_color(OSMIUM_DRIVE_BOTTOM, bottom_factors[6]))
    radioactive.putpixel((1, 11), OSMIUM_DRIVE_TOP)
    radioactive.putpixel((1, 12), OSMIUM_DRIVE_BOTTOM)
    radioactive.save(os.path.join(out_dir, "radioactive_side.png"))
    sheet = Image.new("RGBA", (16 * 3 * 8, 16 * 8), (18, 24, 28, 255))
    sheet.alpha_composite(src.resize((128, 128), Image.Resampling.NEAREST), (0, 0))
    sheet.alpha_composite(osmium.resize((128, 128), Image.Resampling.NEAREST), (128, 0))
    sheet.alpha_composite(radioactive.resize((128, 128), Image.Resampling.NEAREST), (256, 0))
    sheet.save(os.path.join(PREVIEW, "radioactive_array_side_comparison.png"))
    # Actual drive-model face preview: broad west/east UV [2,11,9,13] over x2..8, y11..12.
    face_sheet = Image.new("RGBA", (7 * 40 * 3, 2 * 40), (24, 24, 28, 255))
    for col, image in enumerate((out, osmium, radioactive)):
        face = image.crop((2, 11, 9, 13)).resize((7 * 40, 2 * 40), Image.Resampling.NEAREST)
        face_sheet.alpha_composite(face, (col * 7 * 40, 0))
    face_sheet.save(os.path.join(PREVIEW, "array_drive_face_comparison.png"))


# Brightened material base colors; per-column native luminance ratios are applied on top.
COPPER_DRIVE_TOP = (208, 121, 88)
COPPER_DRIVE_BOTTOM = (176, 103, 75)
OSMIUM_DRIVE_TOP = (178, 192, 212)
OSMIUM_DRIVE_BOTTOM = (154, 166, 183)


def row_luma_factors(src: Image.Image, y: int) -> list[float]:
    """Relative light/dark stripe strengths for the model-sampled columns x2..8 of a native row."""
    values = [sum(src.getpixel((x, y))[:3]) / 3.0 for x in range(2, 9)]
    mean = sum(values) / len(values)
    return [value / mean for value in values]


def scale_color(base: tuple[int, int, int], factor: float) -> tuple[int, int, int, int]:
    return tuple(max(0, min(255, round(channel * factor))) for channel in base) + (255,)


def paint_striped_array_drive_faces(texture: Image.Image, src: Image.Image,
        top_base: tuple[int, int, int], bottom_base: tuple[int, int, int]):
    """Recolor the model-sampled x1..8, y10..12 face while retaining native alternating light/dark stripes."""
    top_factors = row_luma_factors(src, 11)
    bottom_factors = row_luma_factors(src, 12)
    top_face_factors = row_luma_factors(src, 10)
    for i, x in enumerate(range(2, 9)):
        texture.putpixel((x, 10), scale_color(top_base, top_face_factors[i]))
        top_factor = top_factors[i]
        bottom_factor = bottom_factors[i]
        if i == 5:
            # Slightly separate the upper/lower lighting of the second-from-right stripe (x7), which is nearly flat natively.
            top_factor *= 1.08
            bottom_factor *= 0.90
        texture.putpixel((x, 11), scale_color(top_base, top_factor))
        texture.putpixel((x, 12), scale_color(bottom_base, bottom_factor))
    texture.putpixel((1, 11), scale_color(top_base, 1.04))
    texture.putpixel((1, 12), scale_color(bottom_base, 0.82))


def model_with_textures(texture: str) -> dict:
    return {
        "textures": {
            "6": "mekanism:block/qio_drive_array/drive_led",
            "7": texture,
        },
        "elements": [
            {
                "name": "drive",
                "from": [13, 3, 2],
                "to": [14, 5, 9],
                "faces": {
                    "north": {"uv": [1, 11, 2, 13], "texture": "#7"},
                    "east": {"uv": [9, 11, 2, 13], "texture": "#7"},
                    "west": {"uv": [2, 11, 9, 13], "texture": "#7"},
                    "up": {"uv": [2, 10, 9, 11], "rotation": 90, "texture": "#7"},
                },
            }
        ],
    }


def add_led(model: dict, uv: list[float]):
    model["elements"].append({
        "name": "drive_led",
        "from": [12.992, 3, 1.992],
        "to": [14.008, 4, 3],
        "faces": {
            "north": {"uv": uv, "texture": "#6"},
            "east": {"uv": uv, "texture": "#6"},
            "south": {"uv": uv, "texture": "#6"},
            "west": {"uv": uv, "texture": "#6"},
            "up": {"uv": uv, "texture": "#6"},
        },
        "neoforge_data": {"block_light": 15, "sky_light": 15},
    })
    return model


def generate_models():
    block_dir = os.path.join(OUT_ASSETS, "models", "block", "qio_drive")
    item_dir = os.path.join(OUT_ASSETS, "models", "item")
    os.makedirs(block_dir, exist_ok=True)
    os.makedirs(item_dir, exist_ok=True)
    copper = "qio_drives:block/qio_drive_array/copper_side"
    # Model names align with Mekanism DriveStatus ordinals (offline, empty/ready, partial, full).
    models = {
        "copper_offline.json": model_with_textures(copper),
        "copper_empty.json": add_led(model_with_textures(copper), [1, 1, 2, 2]),
        "copper_partial.json": add_led(model_with_textures(copper), [4, 1, 5, 2]),
        "copper_full.json": add_led(model_with_textures(copper), [7, 1, 8, 2]),
    }
    osmium = "qio_drives:block/qio_drive_array/osmium_side"
    models.update({
        "osmium_offline.json": model_with_textures(osmium),
        "osmium_empty.json": add_led(model_with_textures(osmium), [1, 1, 2, 2]),
        "osmium_partial.json": add_led(model_with_textures(osmium), [4, 1, 5, 2]),
        "osmium_full.json": add_led(model_with_textures(osmium), [7, 1, 8, 2]),
    })
    radioactive = "qio_drives:block/qio_drive_array/radioactive_side"
    models.update({
        "radioactive_offline.json": model_with_textures(radioactive),
        "radioactive_empty.json": add_led(model_with_textures(radioactive), [1, 1, 2, 2]),
        "radioactive_partial.json": add_led(model_with_textures(radioactive), [4, 1, 5, 2]),
        "radioactive_full.json": add_led(model_with_textures(radioactive), [7, 1, 8, 2]),
    })
    for name, model in models.items():
        with open(os.path.join(block_dir, name), "w", encoding="utf-8", newline="\n") as f:
            json.dump(model, f, indent=2)
            f.write("\n")
    for dst in list(TIERS.values()) + list(CHEMICAL_TIERS.values()) + [pair[1] for pair in RADIOACTIVE_TIERS.values()]:
        name = os.path.splitext(dst)[0]
        model = {"parent": "minecraft:item/generated", "textures": {"layer0": f"qio_drives:item/{name}"}}
        with open(os.path.join(item_dir, name + ".json"), "w", encoding="utf-8", newline="\n") as f:
            json.dump(model, f, indent=2)
            f.write("\n")


if __name__ == "__main__":
    generate_item_icons()
    generate_chemical_icons()
    generate_mod_icon()
    generate_radioactive_icons()
    generate_array_side()
    generate_models()
    print("Generated copper/osmium icons, array side textures and models under", OUT_ASSETS)
