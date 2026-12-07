"""Generate Google Play Store graphics and framed promotional screenshots for XOLO.

Uses genuine screenshots captured from the live app alongside XOLO's brand
palette and character artwork. Avoids any 'AI' terminology per owner request.
"""

from __future__ import annotations

from pathlib import Path
from typing import Tuple

from PIL import Image, ImageDraw, ImageFilter, ImageFont

ROOT = Path(__file__).resolve().parent.parent
RAW_DIR = Path(
    r"C:\Users\Asus\.gemini\antigravity\brain\7971e205-84b7-4ce7-842b-b4874f645152\scratch\raw_screenshots"
)
OUT_DIR = ROOT / "play_store_assets"
SCREENSHOTS_OUT = OUT_DIR / "screenshots"

FONTS_DIR = Path(r"C:\Windows\Fonts")
FONT_BOLD = str(FONTS_DIR / "segoeuib.ttf")
FONT_SEMIBOLD = str(FONTS_DIR / "seguisb.ttf") if (FONTS_DIR / "seguisb.ttf").exists() else FONT_BOLD
FONT_REGULAR = str(FONTS_DIR / "segoeui.ttf")

# XOLO brand palette
CORAL = (255, 107, 74)
MINT = (47, 199, 165)
LILAC = (185, 167, 255)
BUTTER = (255, 209, 102)
INK = (25, 24, 39)
LAVENDER_TOP = (244, 237, 255)
LAVENDER_BOT = (228, 217, 252)


def make_vertical_gradient(
    size: Tuple[int, int],
    top: Tuple[int, int, int],
    bottom: Tuple[int, int, int],
) -> Image.Image:
    w, h = size
    base = Image.new("RGBA", (1, h))
    px = base.load()
    for y in range(h):
        t = y / max(1, h - 1)
        r = int(top[0] + (bottom[0] - top[0]) * t)
        g = int(top[1] + (bottom[1] - top[1]) * t)
        b = int(top[2] + (bottom[2] - top[2]) * t)
        px[0, y] = (r, g, b, 255)
    return base.resize((w, h), Image.Resampling.BILINEAR)


def add_radial_glow(
    canvas: Image.Image,
    center: Tuple[int, int],
    radius: int,
    color: Tuple[int, int, int],
    alpha: int,
) -> None:
    overlay = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
    draw = ImageDraw.Draw(overlay)
    cx, cy = center
    draw.ellipse((cx - radius, cy - radius, cx + radius, cy + radius), fill=(*color, alpha))
    overlay = overlay.filter(ImageFilter.GaussianBlur(radius=int(radius * 0.48)))
    canvas.alpha_composite(overlay)


def draw_ambient_xo(canvas: Image.Image, is_dark: bool) -> None:
    overlay = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
    draw = ImageDraw.Draw(overlay)
    w, h = canvas.size
    a = 38 if not is_dark else 44

    def draw_x(cx: int, cy: int, sz: int, col: Tuple[int, int, int], width: int) -> None:
        r = sz // 2
        draw.line((cx - r, cy - r, cx + r, cy + r), fill=(*col, a), width=width)
        draw.line((cx + r, cy - r, cx - r, cy + r), fill=(*col, a), width=width)

    def draw_o(cx: int, cy: int, sz: int, col: Tuple[int, int, int], width: int) -> None:
        r = sz // 2
        draw.ellipse((cx - r, cy - r, cx + r, cy + r), outline=(*col, a), width=width)

    draw_x(int(w * 0.11), int(h * 0.11), 82, CORAL, 20)
    draw_o(int(w * 0.89), int(h * 0.14), 90, MINT, 20)
    draw_o(int(w * 0.08), int(h * 0.44), 66, BUTTER, 16)
    draw_x(int(w * 0.91), int(h * 0.54), 74, LILAC, 18)
    canvas.alpha_composite(overlay)


def draw_centered_pill(
    canvas: Image.Image,
    text: str,
    y: int,
    bg_color: Tuple[int, int, int, int],
    text_color: Tuple[int, int, int],
    border_color: Tuple[int, int, int, int] | None = None,
) -> int:
    overlay = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
    draw = ImageDraw.Draw(overlay)
    font = ImageFont.truetype(FONT_BOLD, 26)
    bbox = draw.textbbox((0, 0), text, font=font)
    tw, th = bbox[2] - bbox[0], bbox[3] - bbox[1]
    pad_x, pad_y = 28, 13
    pw, ph = tw + pad_x * 2, th + pad_y * 2 + 4
    x0 = (canvas.width - pw) // 2
    rect = (x0, y, x0 + pw, y + ph)
    draw.rounded_rectangle(rect, radius=ph // 2, fill=bg_color, outline=border_color, width=2 if border_color else 0)
    tx = (canvas.width - tw) // 2 - bbox[0]
    ty = y + (ph - th) // 2 - bbox[1]
    draw.text((tx, ty), text, font=font, fill=(*text_color, 255))
    canvas.alpha_composite(overlay)
    return y + ph


def draw_centered_text(
    canvas: Image.Image,
    text: str,
    y: int,
    font_path: str,
    size: int,
    color: Tuple[int, int, int],
    line_spacing: int = 10,
) -> int:
    draw = ImageDraw.Draw(canvas)
    font = ImageFont.truetype(font_path, size)
    lines = text.split("\n")
    curr_y = y
    for line in lines:
        bbox = draw.textbbox((0, 0), line, font=font)
        tw, th = bbox[2] - bbox[0], bbox[3] - bbox[1]
        tx = (canvas.width - tw) // 2 - bbox[0]
        draw.text((tx, curr_y - bbox[1]), line, font=font, fill=(*color, 255))
        curr_y += th + line_spacing
    return curr_y


def crop_app_screen(raw_path: Path) -> Image.Image:
    """Crop away Android emulator status bar and bottom gesture pill to leave pure genuine app UI."""
    img = Image.open(raw_path).convert("RGBA")
    w, h = img.size
    return img.crop((0, 132, w, h - 62))


def create_phone_mockup(screen_img: Image.Image, target_screen_width: int, bezel_color=(28, 26, 40)) -> Image.Image:
    """Wrap a genuine screenshot in a sleek modern Android device frame with soft drop shadow."""
    sw = target_screen_width
    sh = int(sw * (screen_img.height / screen_img.width))
    resized_screen = screen_img.resize((sw, sh), Image.Resampling.LANCZOS)

    bezel = max(14, int(sw * 0.026))
    top_bezel = bezel + 10
    bot_bezel = bezel
    outer_w = sw + bezel * 2
    outer_h = sh + top_bezel + bot_bezel
    outer_radius = int(outer_w * 0.088)
    inner_radius = max(16, outer_radius - bezel)

    pad = 90
    holder = Image.new("RGBA", (outer_w + pad * 2, outer_h + pad * 2), (0, 0, 0, 0))

    shadow = Image.new("RGBA", holder.size, (0, 0, 0, 0))
    sdraw = ImageDraw.Draw(shadow)
    sdraw.rounded_rectangle(
        (pad, pad + 26, pad + outer_w, pad + outer_h + 26),
        radius=outer_radius,
        fill=(18, 14, 34, 110),
    )
    shadow = shadow.filter(ImageFilter.GaussianBlur(radius=34))
    holder.alpha_composite(shadow)

    frame = Image.new("RGBA", holder.size, (0, 0, 0, 0))
    fdraw = ImageDraw.Draw(frame)
    fdraw.rounded_rectangle(
        (pad, pad, pad + outer_w, pad + outer_h),
        radius=outer_radius,
        fill=(*bezel_color, 255),
        outline=(255, 255, 255, 78),
        width=3,
    )

    cam_r = max(5, int(sw * 0.010))
    cam_cx = pad + outer_w // 2
    cam_cy = pad + (top_bezel // 2)
    fdraw.ellipse(
        (cam_cx - cam_r, cam_cy - cam_r, cam_cx + cam_r, cam_cy + cam_r),
        fill=(12, 11, 18, 255),
        outline=(65, 62, 88, 190),
        width=2,
    )
    holder.alpha_composite(frame)

    mask = Image.new("L", (sw, sh), 0)
    mdraw = ImageDraw.Draw(mask)
    mdraw.rounded_rectangle((0, 0, sw, sh), radius=inner_radius, fill=255)
    holder.paste(resized_screen, (pad + bezel, pad + top_bezel), mask)

    return holder


def paste_sticker_badge(
    canvas: Image.Image,
    asset_path: Path,
    badge_size: int,
    pos: Tuple[int, int],
    ring_color: Tuple[int, int, int],
) -> None:
    """Render a floating circular character medallion on the canvas without blocking phone chips."""
    if not asset_path.exists():
        return
    overlay = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
    draw = ImageDraw.Draw(overlay)
    x, y = pos

    # Soft glow shadow
    shadow = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
    ImageDraw.Draw(shadow).ellipse((x, y + 10, x + badge_size, y + badge_size + 10), fill=(25, 20, 45, 75))
    shadow = shadow.filter(ImageFilter.GaussianBlur(radius=16))
    canvas.alpha_composite(shadow)

    # Frosted circle medallion
    draw.ellipse(
        (x, y, x + badge_size, y + badge_size),
        fill=(255, 253, 249, 245),
        outline=(*ring_color, 210),
        width=5,
    )
    canvas.alpha_composite(overlay)

    sticker = Image.open(asset_path).convert("RGBA")
    inner = int(badge_size * 0.84)
    sticker.thumbnail((inner, inner), Image.Resampling.LANCZOS)
    sx = x + (badge_size - sticker.width) // 2
    sy = y + (badge_size - sticker.height) // 2
    canvas.alpha_composite(sticker, dest=(sx, sy))


def build_store_icon() -> None:
    """Create 512x512 full-bleed square Play Store icon with seamless dark gradient."""
    src = Image.open(ROOT / "Glossy XOXO Tic-Tac-Toe Icon.png").convert("RGBA")
    size = 512
    canvas = Image.new("RGBA", (size, size), (*INK, 255))
    add_radial_glow(canvas, (100, 90), 230, CORAL, 45)
    add_radial_glow(canvas, (430, 420), 230, LILAC, 45)

    # Inset slightly inside rounded edge to completely eliminate white corner halo from source PNG
    w, h = src.size
    crop_pad = int(w * 0.03)
    cropped = src.crop((crop_pad, crop_pad, w - crop_pad, h - crop_pad)).resize((466, 466), Image.Resampling.LANCZOS)
    cw, ch = cropped.size
    mask = Image.new("L", (cw, ch), 0)
    ImageDraw.Draw(mask).rounded_rectangle((4, 4, cw - 4, ch - 4), radius=92, fill=255)
    canvas.paste(cropped, ((size - cw) // 2, (size - ch) // 2), mask)

    out_path = OUT_DIR / "icon_512x512.png"
    canvas.convert("RGB").save(out_path, "PNG", optimize=True)
    print("Saved:", out_path)


def build_feature_graphic() -> None:
    """Create 1024x500 Google Play Store Feature Graphic."""
    w, h = 1024, 500
    canvas = make_vertical_gradient((w, h), (34, 28, 58), (20, 17, 36))
    add_radial_glow(canvas, (180, 120), 280, LILAC, 65)
    add_radial_glow(canvas, (820, 380), 310, CORAL, 55)
    add_radial_glow(canvas, (560, 80), 220, MINT, 40)
    draw_ambient_xo(canvas, is_dark=True)

    # App icon badge on left
    icon = Image.open(OUT_DIR / "icon_512x512.png").convert("RGBA").resize((112, 112), Image.Resampling.LANCZOS)
    imask = Image.new("L", (112, 112), 0)
    ImageDraw.Draw(imask).rounded_rectangle((0, 0, 112, 112), radius=26, fill=255)
    canvas.paste(icon, (64, 62), imask)

    overlay = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    odraw = ImageDraw.Draw(overlay)
    title_font = ImageFont.truetype(FONT_BOLD, 76)
    sub_font = ImageFont.truetype(FONT_SEMIBOLD, 28)
    pill_font = ImageFont.truetype(FONT_BOLD, 21)

    odraw.text((196, 54), "XOLO", font=title_font, fill=(255, 251, 243, 255))
    odraw.text((198, 140), "A Little Game. A Lot of Play.", font=sub_font, fill=(220, 212, 242, 255))

    chips = [
        ("PLAY TOGETHER", (255, 107, 74, 46), (255, 166, 142, 255), (255, 107, 74, 185)),
        ("PLAY WITH BOT", (47, 199, 165, 44), (112, 240, 208, 255), (47, 199, 165, 185)),
        ("NO ADS • OFFLINE", (185, 167, 255, 40), (225, 216, 255, 255), (185, 167, 255, 175)),
    ]
    cx = 64
    cy = 236
    for label, fill_c, text_c, border_c in chips:
        bb = odraw.textbbox((0, 0), label, font=pill_font)
        tw, th = bb[2] - bb[0], bb[3] - bb[1]
        pw, ph = tw + 34, th + 24
        if cx + pw > 580:
            cx = 64
            cy += ph + 16
        odraw.rounded_rectangle((cx, cy, cx + pw, cy + ph), radius=ph // 2, fill=fill_c, outline=border_c, width=2)
        odraw.text((cx + 17 - bb[0], cy + (ph - th) // 2 - bb[1]), label, font=pill_font, fill=text_c)
        cx += pw + 14

    foot_font = ImageFont.truetype(FONT_REGULAR, 22)
    odraw.text((64, 412), "Tic-Tac-Toe reimagined by AksharAnvay", font=foot_font, fill=(186, 179, 214, 255))
    canvas.alpha_composite(overlay)

    screen = crop_app_screen(RAW_DIR / "raw_friend_win.png")
    phone = create_phone_mockup(screen, target_screen_width=295)
    phone_rot = phone.rotate(7, resample=Image.Resampling.BICUBIC, expand=True)
    canvas.alpha_composite(phone_rot, dest=(592, 24))

    out_path = OUT_DIR / "feature_graphic_1024x500.png"
    canvas.convert("RGB").save(out_path, "PNG", optimize=True)
    print("Saved:", out_path)


def build_screenshot_slide(
    filename: str,
    raw_screenshot: str,
    tag: str,
    headline: str,
    subtitle: str,
    bg_top: Tuple[int, int, int],
    bg_bot: Tuple[int, int, int],
    is_dark: bool = False,
    tag_color: Tuple[int, int, int] = CORAL,
    phone_y: int = 395,
    phone_screen_w: int = 735,
    sticker_path: Path | None = None,
    sticker_pos: Tuple[int, int] = (46, 370),
) -> None:
    """Create a 1080x1920 Play Store showcase image with typed header and lower-half phone frame."""
    w, h = 1080, 1920
    canvas = make_vertical_gradient((w, h), bg_top, bg_bot)

    add_radial_glow(canvas, (180, 240), 360, LILAC, 55 if not is_dark else 45)
    add_radial_glow(canvas, (890, 600), 340, CORAL if not is_dark else MINT, 42)
    add_radial_glow(canvas, (540, 1380), 460, MINT if not is_dark else LILAC, 38)
    draw_ambient_xo(canvas, is_dark=is_dark)

    if is_dark:
        pill_bg = (*tag_color, 42)
        pill_border = (*tag_color, 185)
        pill_text = (128, 244, 214)
    else:
        pill_bg = (*tag_color, 26)
        pill_border = (*tag_color, 150)
        pill_text = (
            max(0, tag_color[0] - 35),
            max(0, tag_color[1] - 35),
            max(0, tag_color[2] - 35),
        )
    next_y = draw_centered_pill(canvas, tag, 86, pill_bg, pill_text, pill_border)

    title_color = (248, 244, 238) if is_dark else INK
    sub_color = (186, 179, 210) if is_dark else (88, 81, 104)
    next_y = draw_centered_text(canvas, headline, next_y + 32, FONT_BOLD, 82, title_color, line_spacing=12)
    draw_centered_text(canvas, subtitle, next_y + 20, FONT_REGULAR, 36, sub_color, line_spacing=8)

    raw_img = crop_app_screen(RAW_DIR / raw_screenshot)
    phone = create_phone_mockup(raw_img, target_screen_width=phone_screen_w)
    phone_x = (w - phone.width) // 2
    canvas.alpha_composite(phone, dest=(phone_x, phone_y))

    if sticker_path is not None:
        paste_sticker_badge(canvas, sticker_path, badge_size=185, pos=sticker_pos, ring_color=tag_color)

    out_path = SCREENSHOTS_OUT / filename
    canvas.convert("RGB").save(out_path, "PNG", optimize=True)
    print("Saved:", out_path)


def main() -> None:
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    SCREENSHOTS_OUT.mkdir(parents=True, exist_ok=True)

    build_store_icon()
    build_feature_graphic()

    drawables = ROOT / "app" / "src" / "main" / "res" / "drawable-nodpi"

    # 1. Home Screen — Half/emergent phone below typed heading
    build_screenshot_slide(
        filename="01_choose_your_mode.png",
        raw_screenshot="raw_home.png",
        tag="XOLO • TIC TAC TOE",
        headline="Choose Your Mode",
        subtitle="Play with a friend or challenge the computer",
        bg_top=LAVENDER_TOP,
        bg_bot=LAVENDER_BOT,
        is_dark=False,
        tag_color=(112, 82, 224),
        phone_y=400,
        phone_screen_w=755,
    )

    # 2. Play Together — Winning Board (crop cleanly with full 'X takes the round.' visible!)
    build_screenshot_slide(
        filename="02_play_together.png",
        raw_screenshot="raw_friend_win.png",
        tag="2 PLAYERS • PASS & PLAY",
        headline="Play Together",
        subtitle="Nonstop matches with automatic round resets",
        bg_top=(255, 243, 236),
        bg_bot=(246, 224, 214),
        is_dark=False,
        tag_color=(217, 72, 44),
        phone_y=415,
        phone_screen_w=725,
        sticker_path=drawables / "img_vs_friend.png",
        sticker_pos=(36, 1180),
    )

    # 3. Play with Bot — Computer Match (Zero 'AI' text; character medallion clear of chips)
    build_screenshot_slide(
        filename="03_play_with_bot.png",
        raw_screenshot="raw_bot_game.png",
        tag="SOLO CHALLENGE • BOT MODE",
        headline="Play with Bot",
        subtitle="Outsmart the computer across 3 skill levels",
        bg_top=(234, 250, 245),
        bg_bot=(210, 238, 232),
        is_dark=False,
        tag_color=(22, 143, 118),
        phone_y=415,
        phone_screen_w=725,
        sticker_path=drawables / "img_vs_robot.png",
        sticker_pos=(858, 1180),
    )

    # 4. Pick Side & Difficulty
    build_screenshot_slide(
        filename="04_pick_difficulty.png",
        raw_screenshot="raw_setup_bot.png",
        tag="CUSTOM MATCH SETUP",
        headline="Pick Side & Level",
        subtitle="Play as X or O in Easy, Medium, or Hard",
        bg_top=(244, 237, 255),
        bg_bot=(225, 216, 250),
        is_dark=False,
        tag_color=(112, 82, 224),
        phone_y=400,
        phone_screen_w=755,
    )

    # 5. Sleek Dark Mode
    build_screenshot_slide(
        filename="05_dark_mode.png",
        raw_screenshot="raw_dark_game.png",
        tag="LIGHT & DARK THEMES",
        headline="Sleek Dark Mode",
        subtitle="Tactile 3D board crafted for day or night",
        bg_top=(28, 25, 44),
        bg_bot=(14, 13, 24),
        is_dark=True,
        tag_color=MINT,
        phone_y=400,
        phone_screen_w=755,
    )

    # 6. Settings & Offline-First Controls
    build_screenshot_slide(
        filename="06_settings_themes.png",
        raw_screenshot="raw_settings.png",
        tag="NO ADS • OFFLINE FIRST",
        headline="Made for Pure Play",
        subtitle="Custom sound effects, haptics & quick themes",
        bg_top=(250, 245, 235),
        bg_bot=(236, 226, 210),
        is_dark=False,
        tag_color=(172, 112, 24),
        phone_y=400,
        phone_screen_w=755,
    )


if __name__ == "__main__":
    main()
