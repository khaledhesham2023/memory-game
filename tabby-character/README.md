# Orange tabby character

Open [motion-preview.html](motion-preview.html) for the four animations.

- Idle breathes while seated.
- Winning crouches, jumps and lands.
- Losing stays seated with looping tears.
- Waving rotates the separated paw around its wrist.

The source sheet is included as `source.webp`. To regenerate the transparent
sprites, install Pillow and run `python build_tabby_character.py` from the project
root on Windows.

Android uses the existing `CharacterAnimation` and `CharacterMood` entry points.
