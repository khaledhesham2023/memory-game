# Character animations

The source sheet is included as `source.webp`. The extracted transparent frames are in
`app/src/main/res/drawable-nodpi`. Animated WebP previews are `idle.webp`, `win.webp`
and `lose.webp` in this folder.

Idle loops continuously. Winning and losing play once and hold their final pose.
The Compose entry point is `CharacterAnimation(CharacterMood, modifier)`.

To regenerate frames and previews, install Pillow and run
`python build_sprite_animations.py` from the project root.
