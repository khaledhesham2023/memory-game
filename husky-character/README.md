# Husky character

Open [motion-preview.html](motion-preview.html) for all four animations.

- Idle breathes while standing.
- Winning crouches, jumps and lands.
- Losing stays seated with looping tears.
- Waving smoothly deforms the intact raised foreleg outward and back.

The original sheet is included as `source.webp`. To regenerate the transparent
sprites, install Pillow and run `python build_husky_character.py` from the
project root on Windows.

Android uses the existing `CharacterAnimation` and `CharacterMood` entry points.

