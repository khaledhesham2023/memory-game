"""Generate original, offline game music loops and short sound effects."""
import math
import random
import struct
import wave
from pathlib import Path

RATE = 22050
OUT = Path(__file__).parent / "app/src/main/res/raw"
OUT.mkdir(parents=True, exist_ok=True)

def note(buf, start, length, midi, volume, tone=0):
    freq = 440 * 2 ** ((midi - 69) / 12)
    offset = round(start * RATE)
    count = round(length * RATE)
    for i in range(count):
        t = i / RATE
        env = min(1, t / .012) * min(1, (length - t) / .06)
        phase = 2 * math.pi * freq * t
        if tone == 0:
            sound = math.sin(phase) + .24 * math.sin(2 * phase) + .08 * math.sin(3 * phase)
        else:
            sound = math.sin(phase) + .18 * math.sin(2 * phase)
        buf[(offset + i) % len(buf)] += sound * env * volume

def save(name, buf):
    peak = max(1, max(abs(x) for x in buf))
    data = b"".join(struct.pack("<h", round(x / peak * 26000)) for x in buf)
    with wave.open(str(OUT / (name + ".wav")), "wb") as f:
        f.setparams((1, 2, RATE, 0, "NONE", "not compressed"))
        f.writeframes(data)

def loop(name, seed):
    rng = random.Random(seed)
    beat = .48 + (seed % 5) * .025
    buf = [0.0] * round(16 * beat * RATE)
    root = 48 + seed % 7
    scale = [0, 2, 3, 5, 7, 8, 10] if seed % 2 else [0, 2, 4, 5, 7, 9, 11]
    for bar, degree in enumerate([0, 3, 4, 0]):
        base = bar * 4 * beat
        for b in range(4):
            note(buf, base + b * beat, beat * .75, root + scale[degree] + (7 if b == 2 else 0), .16, 1)
        for step in range(8):
            if rng.random() < .23:
                continue
            d = (degree + rng.choice([0, 1, 2, 4, 5])) % 7
            note(buf, base + step * beat / 2, beat * .43, root + 12 + scale[d], .19)
    save(name, buf)

for seed, name in enumerate(["music_menu", "music_map", "music_desert", "music_candy",
    "music_ocean", "music_space_planets", "music_volcano_fire", "music_forest",
    "music_factories", "music_snow", "music_swamp", "music_dreams",
    "music_mountains", "music_sky_clouds"]):
    loop(name, seed)

for name, pitches in [("sfx_flip", [72, 76]), ("sfx_match", [72, 76, 79, 84])]:
    buf = [0.0] * RATE
    for i, pitch in enumerate(pitches):
        note(buf, i * .075, .17, pitch, .24)
    save(name, buf)

