# Turtle character

Open [motion-preview.html](motion-preview.html) for the four animations.

- Idle breathes while standing.
- Winning crouches, jumps and lands.
- Losing stays seated with looping tears.
- Waving moves the raised hand and arm.

The original sheet is included as `source.webp`. To regenerate the sprites and
wave preview, install Pillow and run `python build_turtle_character.py` from
the project root.

Android uses the existing `CharacterAnimation` and `CharacterMood` entry points.
