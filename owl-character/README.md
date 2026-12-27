# Owl character

Open [motion-preview.html](motion-preview.html) for the four animations.

- Idle breathes while standing.
- Winning crouches, jumps and lands.
- Losing stays seated with looping tears.
- Waving lifts and lowers the raised wing.

The original sheet is included as `source.webp`. To regenerate the transparent
sprites and animated wing preview, install Pillow and run
`python build_owl_character.py` from the project root.

Android uses the existing `CharacterAnimation` and `CharacterMood` entry points.
