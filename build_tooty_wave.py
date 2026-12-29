import json
from pathlib import Path

raw = Path("app/src/main/res/raw")
animation = json.loads(
    (raw / "character_idle.json").read_text(encoding="utf-8-sig")
)

animation["nm"] = "Tooty Waving"

for layer in animation["layers"]:
    if layer["nm"] == "rightArm":
        angles = [-12, 8, -12, 8, -12]
        layer["ks"]["r"] = {
            "a": 1,
            "k": [
                {
                    "t": i * 15,
                    "s": [angle],
                    **({
                        "e": [angles[i + 1]],
                        "i": {"x": [0.67], "y": [1]},
                        "o": {"x": [0.33], "y": [0]}
                    } if i < 4 else {})
                }
                for i, angle in enumerate(angles)
            ]
        }

    # Reduce empty space around the vector character.
    if layer["nm"] == "body":
        for frame in layer["ks"]["p"]["k"]:
            for key in ("s", "e"):
                if key in frame:
                    frame[key][0] -= 80
                    frame[key][1] -= 55

animation["w"] = 250
animation["h"] = 430

(raw / "tooty_wave.json").write_text(
    json.dumps(animation, separators=(",", ":")),
    encoding="utf-8"
)