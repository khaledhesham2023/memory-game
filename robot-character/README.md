# Robot character

Open [motion-preview.html](motion-preview.html) for the animations.

- Idle uses subtle servo movement.
- Winning jumps and celebrates.
- Losing sits in a low-power slump without tears.
- Waving moves the connected arm around its shoulder.

The source sheet is included as `source.webp`. Install Pillow and run
`python build_robot_character.py` from the project root to regenerate the
transparent sprites and wave preview.

Android uses the existing `CharacterAnimation` and `CharacterMood` entry points.
