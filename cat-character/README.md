# Cat character

The supplied sprite sheet is included as `source.webp`.

- Idle breathes while seated.
- Winning crouches, jumps and lands.
- Losing stays seated with looping tears.
- Waving moves the raised paw.

Open [motion-preview.html](motion-preview.html) for the four animations.
Android uses `CharacterAnimation` and the existing `CharacterMood` values.

To regenerate the transparent sprites, install Pillow and run
`python build_cat_character.py` from the project root.
