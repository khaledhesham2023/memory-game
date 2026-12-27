# Character animations

The three animations are vector interpretations of the supplied character, with transparent backgrounds. Each runs at 30 fps for two seconds. Idle loops; winning and losing can play once.

Open `preview.html` to view the animated SVG previews. The JSON files are Lottie assets. Android copies live in `app/src/main/res/raw/` as `character_idle`, `character_win`, and `character_lose`.

In Compose, use `CharacterAnimation(CharacterMood.Idle, Modifier.height(180.dp))` or select `Winning` or `Losing`. The results screen uses the winning animation. The character component is available for other game states.

To regenerate the previews and JSON from the vector source, run `python build_character_lottie.py` from the project root, then copy the three JSON files to the Android resources using the names above.
