# Blue-bow character

The four animations use the supplied sprite sheet in `source.webp`.

- Idle breathes continuously.
- Winning anticipates, jumps twice and lands.
- Losing starts seated and loops with tears.
- Waving bends the raised arm smoothly.

Open [motion-preview.html](motion-preview.html) to preview them.
The Android entry point is `CharacterAnimation` with `CharacterMood` values
`Idle`, `Winning`, `Losing` and `Waving`.

To regenerate the transparent sprites, install Pillow and run
`python build_blue_character.py` from the project root.
