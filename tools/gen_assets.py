#!/usr/bin/env python3
"""Generates every texture/model/lang/painting/sound file from teams.json.
Run from the project root:  python3 tools/gen_assets.py
Needs: pip install pillow ; ffmpeg on PATH (only for the placeholder chant sounds).
Logos: drop your own PNG at src/main/resources/assets/nrlfans/textures/logos/<team_id>.png
(square, transparent background, ~256px) and re-run; it is composited onto the flag/poster/jersey.
"""
import json, math, os, random, subprocess, struct, wave
from PIL import Image, ImageDraw, ImageFont

R = "src/main/resources"
A = f"{R}/assets/nrlfans"
D = f"{R}/data/nrlfans"
teams = json.load(open(f"{D}/teams.json"))

def rgb(h): h = h.lstrip("#"); return tuple(int(h[i:i+2], 16) for i in (0, 2, 4))
def font(sz):
    for p in ("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf",):
        if os.path.exists(p): return ImageFont.truetype(p, sz)
    return ImageFont.load_default()

def pattern(img, t, box=None):
    """Paint the team's colour pattern over the whole image (or box)."""
    d = ImageDraw.Draw(img); w, h = img.size
    x0, y0, x1, y1 = box or (0, 0, w, h)
    p, s, c = rgb(t["primary"]), rgb(t["secondary"]), rgb(t["tertiary"])
    d.rectangle([x0, y0, x1 - 1, y1 - 1], fill=p)
    bw, bh = x1 - x0, y1 - y0
    k = t["pattern"]
    if k == "hoops":
        n = 6
        for i in range(1, n, 2): d.rectangle([x0, y0 + bh*i//n, x1 - 1, y0 + bh*(i+1)//n - 1], fill=s)
    elif k == "vstripe":
        n = 7
        for i in range(1, n, 2): d.rectangle([x0 + bw*i//n, y0, x0 + bw*(i+1)//n - 1, y1 - 1], fill=s)
    elif k == "vhalf":
        d.rectangle([x0 + bw//2, y0, x1 - 1, y1 - 1], fill=s)
    elif k == "chevron":
        for off, col in ((0, c), (bh*0.18, s)):
            pts = [(x0, y0 + off + bh*0.15), (x0 + bw/2, y0 + off + bh*0.62), (x1, y0 + off + bh*0.15),
                   (x1, y0 + off + bh*0.32), (x0 + bw/2, y0 + off + bh*0.79), (x0, y0 + off + bh*0.32)]
            d.polygon(pts, fill=col)
    return img

def logo_or_badge(t, size):
    path = f"{A}/textures/logos/{t['id']}.png"
    if os.path.exists(path):
        return Image.open(path).convert("RGBA").resize((size, size), Image.LANCZOS)
    # placeholder badge with initials -- NOT a real logo
    im = Image.new("RGBA", (size, size), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    d.ellipse([2, 2, size-3, size-3], fill=rgb(t["tertiary"]) + (255,), outline=rgb(t["secondary"]) + (255,), width=max(2, size//20))
    ini = "".join(w[0] for w in t["name"].split() if w[0].isupper())[:3]
    f = font(size // 3); bb = d.textbbox((0, 0), ini, font=f)
    d.text(((size - bb[2] - bb[0]) / 2, (size - bb[3] - bb[1]) / 2), ini, font=f, fill=rgb(t["primary"]) + (255,))
    return im

def frame(img, t):
    d = ImageDraw.Draw(img); w, h = img.size; b = max(3, w // 40)
    d.rectangle([0, 0, w-1, h-1], outline=(20, 20, 20), width=b)

def make_flag(t, bw=3, bh=2, ppb=64):
    img = pattern(Image.new("RGB", (bw*ppb, bh*ppb)), t).convert("RGBA")
    lg = logo_or_badge(t, int(bh*ppb*0.55)); img.alpha_composite(lg, ((img.width-lg.width)//2, (img.height-lg.height)//2))
    frame(img, t); return img

def make_poster(t, bw=2, bh=3, ppb=64):
    img = Image.new("RGB", (bw*ppb, bh*ppb), rgb(t["primary"])); d = ImageDraw.Draw(img)
    pattern(img, t, (0, 0, bw*ppb, bh*ppb//2))
    d.rectangle([0, bh*ppb//2, bw*ppb, bh*ppb], fill=rgb(t["tertiary"]) if t["tertiary"] != t["primary"] else rgb(t["secondary"]))
    img = img.convert("RGBA")
    lg = logo_or_badge(t, int(bw*ppb*0.7)); img.alpha_composite(lg, ((img.width-lg.width)//2, int(bh*ppb*0.12)))
    d = ImageDraw.Draw(img); f = font(ppb//4)
    nm = t["name"].upper().split(); y = int(bh*ppb*0.62)
    line = ""; lines = []
    for wd in nm:
        if d.textlength(line + " " + wd, font=f) > bw*ppb - 12 and line: lines.append(line); line = wd
        else: line = (line + " " + wd).strip()
    lines.append(line)
    for ln in lines:
        d.text(((img.width - d.textlength(ln, font=f)) / 2, y), ln, font=f, fill=rgb(t["primary"])); y += ppb//4 + 4
    frame(img, t); return img

def make_skin(t):
    """64x64 humanoid skin: jersey, shorts, socks. Layout = vanilla zombie/steve UV."""
    skin = (232, 190, 160); hair = random.choice([(40,30,20),(90,60,30),(20,20,20),(150,110,50),(200,170,90)])
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
    p, s = rgb(t["primary"]), rgb(t["secondary"])
    d.rectangle([0, 0, 31, 15], fill=skin); d.rectangle([8, 0, 23, 7], fill=hair); d.rectangle([0, 8, 31, 10], fill=hair)
    for x in (10, 18): d.rectangle([x, 12, x+1, 12], fill=(30, 30, 30))            # eyes (front face is x8-15)
    d.rectangle([16, 16, 39, 31], fill=p)                                          # torso block (sides/top)
    torso = Image.new("RGB", (64, 64)); pattern(torso, t, (20, 20, 28, 32)); pattern(torso, t, (32, 20, 40, 32))
    for bx in ((20, 20, 28, 32), (32, 20, 40, 32)): img.paste(torso.crop(bx), bx[:2])   # front/back get the pattern
    for box in ((40, 16, 56, 32), (32, 48, 48, 64)):                               # arms: sleeves + skin
        d.rectangle(box, fill=skin); d.rectangle([box[0], box[1], box[2]-1, box[1]+7], fill=p)
        d.rectangle([box[0], box[1]+6, box[2]-1, box[1]+7], fill=s)
    for box in ((0, 16, 16, 32), (16, 48, 32, 64)):                                # legs: shorts + socks
        d.rectangle(box, fill=s); d.rectangle([box[0], box[1], box[2]-1, box[1]+5], fill=p if t["primary"] != "#111111" else s)
        d.rectangle([box[0], box[1]+10, box[2]-1, box[3]-1], fill=p)
    return img

def jersey_icon(t):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); body = pattern(Image.new("RGB", (10, 10)), t)
    im.paste(body, (3, 4)); d = ImageDraw.Draw(im)
    d.rectangle([1, 4, 3, 7], fill=rgb(t["primary"])); d.rectangle([12, 4, 14, 7], fill=rgb(t["primary"]))
    d.rectangle([6, 3, 9, 4], fill=(232, 190, 160)); return im

def placeholder_chant(path):
    """Generic stomp-stomp-clap crowd rhythm so the sound events resolve. REPLACE with your own audio."""
    sr = 22050; dur = 4.0; n = int(sr*dur); data = [0.0]*n; rnd = random.Random(1)
    def hit(t0, freq, noise, ln):
        for i in range(int(ln*sr)):
            j = int(t0*sr) + i
            if j >= n: break
            e = math.exp(-i/(sr*ln/4)); data[j] += e*((math.sin(2*math.pi*freq*i/sr) if freq else 0)*0.8 + (rnd.uniform(-1, 1) if noise else 0)*0.5)
    for beat in range(8):
        t0 = beat*0.5
        if beat % 4 in (0, 1): hit(t0, 70, False, 0.18)
        else: hit(t0, 0, True, 0.08)
    wav = path.replace(".ogg", ".wav")
    with wave.open(wav, "w") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(sr)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, v*0.6))*32000)) for v in data))
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", wav, "-c:a", "libvorbis", path], check=True); os.remove(wav)

random.seed(7)
lang = {"entity.nrlfans.fan": "NRL Fan", "itemGroup.nrlfans": "NRL Fans"}
sounds = {}; placeable = []
generic = f"{A}/sounds/chant/_placeholder.ogg"
if not os.path.exists(generic):
    try: placeholder_chant(generic)
    except Exception as e: print("ffmpeg/vorbis unavailable, skipping placeholder chant:", e)
for t in teams:
    i = t["id"]
    make_skin(t).save(f"{A}/textures/entity/fan/{i}.png")
    make_flag(t).save(f"{A}/textures/painting/flag_{i}.png")
    make_poster(t).save(f"{A}/textures/painting/poster_{i}.png")
    jersey_icon(t).save(f"{A}/textures/item/fan_{i}.png")
    json.dump({"model": {"type": "minecraft:model", "model": f"nrlfans:item/fan_{i}"}}, open(f"{A}/items/fan_{i}.json", "w"))
    json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": f"nrlfans:item/fan_{i}"}}, open(f"{A}/models/item/fan_{i}.json", "w"))
    lang[f"item.nrlfans.fan_{i}"] = f"{t['name']} Fan"
    for kind, (w, h) in (("flag", (3, 2)), ("poster", (2, 3))):
        pid = f"{kind}_{i}"; placeable.append(f"nrlfans:{pid}")
        json.dump({"asset_id": f"nrlfans:{pid}", "width": w, "height": h,
                   "title": {"text": f"{t['name']} {kind.title()}"}, "author": {"text": "NRL Fans mod"}},
                  open(f"{D}/painting_variant/{pid}.json", "w") if os.path.isdir(f"{D}/painting_variant") else open(os.makedirs(f"{D}/painting_variant") or f"{D}/painting_variant/{pid}.json", "w"))
    sounds[f"chant.{i}"] = {"sounds": [{"name": f"nrlfans:chant/{i}", "stream": False}]}
    if not os.path.exists(f"{A}/sounds/chant/{i}.ogg") and os.path.exists(generic):
        open(f"{A}/sounds/chant/{i}.ogg", "wb").write(open(generic, "rb").read())
json.dump(lang, open(f"{A}/lang/en_us.json", "w"), indent=1)
json.dump(sounds, open(f"{A}/sounds.json", "w"), indent=1)
json.dump({"replace": False, "values": placeable}, open(f"{R}/data/minecraft/tags/painting_variant/placeable.json", "w"), indent=1)
print("generated", len(teams), "teams")
