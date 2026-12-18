# NRL Fans (Fabric, Minecraft 26.2)

Animated crowd fans for all 18 clubs in the 2027 NRL (incl. Perth Bears), plus flag and poster paintings.

## Build
1. Install JDK 25. Open this folder in IntelliJ (or use a terminal).
2. **Check `gradle.properties` + `build.gradle` against https://fabricmc.net/develop/template/ (pick 26.2).** Loom/loader/API versions move often.
3. `./gradlew build` (copy a gradle wrapper from the official template if you don't have one). Jar is in `build/libs/`.
4. Put the jar + Fabric API in your mods folder.

## Using it in your stadium
- `/nrlfans fill mixed <x1 y1 z1> <x2 y2 z2>` puts one fan on every **stair block** in the box (1 stair = 1 seat), facing the way the stair faces. Use a club id (e.g. `broncos`) instead of `mixed` for a single-team section.
- `/nrlfans mood idle|cheer|wave|sing` changes what the whole crowd does. `wave` is a stadium wave along the X axis.
- `/nrlfans clear <from> <to>` removes fans.
- Fan spawn items (one per club) are in the item registry: `/give @p nrlfans:fan_broncos`.
- `/nrlfans painting flag|poster <club>` gives you that club's painting. Or by hand, flags/posters are painting variants. Example:
  `/give @p painting[entity_data={id:"minecraft:painting",variant:"nrlfans:flag_broncos"}]`
  (flags are 3x2 blocks, posters 2x3: `poster_<club>`).

## Logos and colours
- Textures here use colour patterns + initials badges. They are **not** the real club logos.
- To use real logos (you need the rights/permission to use them): save a square transparent PNG as
  `src/main/resources/assets/nrlfans/textures/logos/<club>.png`, then run `python3 tools/gen_assets.py`
  (needs Pillow). The logo is composited onto that club's flag and poster.
- Colours/patterns/names live in `src/main/resources/data/nrlfans/teams.json`. They're approximate, so adjust them and re-run the script.

## Chants
Every club has a sound event `nrlfans:chant.<club>` that plays your file at
`src/main/resources/assets/nrlfans/sounds/chant/<club>.ogg`. The included files are just a generic stomp-clap placeholder.
Drop in your own audio (mono .ogg works best) to replace them.

## Performance
25,000 entities is heavy. Fill only the sections in camera view for filming, or film in sections.

## Build online (no installs)
1. Create a free GitHub account and a new empty repository.
2. Upload everything in this folder (including the hidden `.github` folder) to it.
3. Open the repository's **Actions** tab, click the latest "build" run, and download **nrl-fans-jar** under Artifacts.
4. Unzip it and put the `.jar` in your mods folder with Fabric API.
If the run fails, open it, copy the error text, and send it to Claude to fix.
