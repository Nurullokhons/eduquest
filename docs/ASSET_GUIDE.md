# EduQuest asset guide

## First scene: Alifbo / Makтаби ман
- Keep the approved 2.5D classroom art as the visual reference.
- Store each independently interactive sprite as a separate transparent PNG under `app/src/main/res/drawable-nodpi/`.
- Use `classroom_background.png` only for the room architecture/background. Foreground props and characters must be separate assets before being made tappable or animated.
- Preserve character identity, proportions, palette, camera angle and light direction when creating additional poses.

## Current limitation
The current generated background is a clean classroom backdrop, but it still includes the window, curtains, fruit picture and chalkboard. Those are visually part of the background in this first pass; later we can split them into layers if we need independent interaction.
