# Goldfish character

Open [motion-preview.html](motion-preview.html) for the animations.

- Idle floats gently.
- Winning makes two joyful upward leaps.
- Losing drifts sadly.
- Waving moves the connected pectoral fin.

The source sheet is included as `source.webp`. Install Pillow and run
`python build_goldfish_character.py` from the project root to regenerate the
transparent sprites and waving preview.

Android uses the existing `CharacterAnimation` and `CharacterMood` entry points.
