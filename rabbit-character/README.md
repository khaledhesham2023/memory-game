# Rabbit character

Open [motion-preview.html](motion-preview.html) to view idle, winning, losing and waving.

Idle gently breathes. Winning alternates a standing celebration and a jump.
Losing loops the curled-up pose. Waving rotates the raised arm outward around
the shoulder while keeping the body anchored.

The original sheet is in source.webp. With Pillow installed, run
`python build_rabbit_character.py` and `python render_rabbit_wave.py` from the
project root to regenerate the transparent sprites and wave preview.
Android uses CharacterAnimation and CharacterMood.
