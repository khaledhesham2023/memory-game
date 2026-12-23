# Memory Game: 7-Day Delivery Plan

## Goal

Build a usable Android memory game in seven days with a level map, playable board, results screen, and Firebase-backed levels and progress. The project uses Kotlin, Jetpack Compose, and Material 3.

## Architecture

Use a lightweight Clean Architecture structure, keeping the MVP easy to follow:

- `domain`: game models, repository contracts, and game rules/use cases; no Android or Firebase dependencies.
- `data`: repository implementations and Firebase/local data sources; maps external data to domain models.
- `presentation`: Compose screens and ViewModels; calls domain operations and renders UI state.
- Keep dependencies flowing inward: presentation can use domain, and data can implement domain contracts. Domain must not depend on either outer layer.
- Add abstractions where they support these boundaries; avoid creating extra layers or one-use wrappers without a clear responsibility.

## Current starting point

- `MainActivity` still shows a placeholder greeting.
- Google Services is applied and `app/google-services.json` exists.
- Firebase Analytics is the only Firebase product currently declared. Firestore (and likely anonymous Firebase Auth) must be added for remote game data.

## MVP assumptions

- “Map” means a level-selection map/list with locked, available, and completed levels; no geographic map.
- One player on one device; no multiplayer, social sign-in, purchases, or leaderboard.
- Firestore stores level definitions and per-player results. Prefer Firebase Anonymous Auth for a stable player ID.
- Bundle a few fallback levels and card assets so the game remains playable when Firebase is unavailable.
- Aim for a working MVP, not a fully polished production launch.

## Agreed game design

- Create 240 sequentially unlocked levels across 12 environments, with 20 levels per environment. Each environment introduces its own shapes and color theme.
- Environment IDs and themes: `desert` (yellow), `candy` (pink), `ocean` (blue), `space_planets` (black), `volcano_fire` (red), `forest` (green), `factories` (orange), `snow` (white), `swamp` (brown), `dreams` (purple), `mountains` (grey), and `sky_clouds` (light blue).
- Within each environment, use 10 pairs for levels 1–5, 13 pairs for levels 6–10, 16 pairs for levels 11–15, and 20 pairs for levels 16–19.
- Make level 20 a special round with a random 10–20 pairs, using shapes collected from earlier levels in that environment.
- Score completed levels with up to three stars: 3 for meeting both the turn and time targets, 2 for meeting either target, and 1 for completing the level.
- Use stable level IDs (for example, `level_001`). Record results with the anonymous player ID, level ID, completion timestamp, turns, elapsed seconds, and stars.

## Day 1 decisions and handoff

- Screen flow: level map → game board → results → level map or replay. The map shows locked, available, and completed levels.
- `Level` domain model: `id: String`, `number: Int`, `environmentId: String`, `title: String`, `pairCount: Int`, `turnTarget: Int`, and `timeTargetSeconds: Int`.
- `LevelResult` domain model: `playerId: String`, `levelId: String`, `completedAtEpochMillis: Long`, `turns: Int`, `elapsedSeconds: Int`, and `stars: Int`.
- `Environment` domain model: `id`, `name`, and `themeColorKey`, all strings. The presentation layer maps the color key to a Compose color.
- Player identity: Firebase Anonymous Auth. The Android application ID and the package in `app/google-services.json` both match `com.khaledamin.memorygame`; the configured Firebase project is `portoqala-b049a`.
- Firebase Console work for Day 2: enable Anonymous Authentication, create/enable Cloud Firestore, and configure security rules for per-player result writes.
- Day 1 completion check: Android Studio Make Project succeeded after adding the three domain models.

## How we will work across chats

Use one chat for each day. Start it with **“Day N of the Memory Game plan. Guide me step by step.”** I should inspect the current project and this plan, then give one focused action at a time, explain the relevant file or Firebase Console step, and wait for your result before continuing through dependent work. Keep the app buildable at each day's stopping point. At the end of each chat, summarize what works, what changed, any blockers, and the precise starting point for the next day's chat. Continue from the actual project state if work differs from this plan; do not redo completed steps.

Finish each day's completion check before starting the next day. Resolve blockers before layering on more features.

## Day 1 — Define the MVP and structure

1. Confirm the MVP assumptions and choose the player identity approach (anonymous Firebase Auth is recommended for cloud progress).
2. Decide initial levels, difficulty progression, scoring, and unlock rules.
3. Sketch the screens and flow: map → game board → results → map or replay.
4. Define level and result fields, stable IDs, and timestamps.
5. Confirm Firebase project/package pairing and list any Console setup needed.
6. Create only the initial Clean Architecture packages and domain models required by this design.

**Done when:** screen flow, rules, data model, identity, and Firebase setup needs are recorded, and the starter app still builds.

## Day 2 — Firebase data foundation

1. Add Firebase BoM and Firestore dependencies through the version catalog; add Auth if anonymous identity is selected.
2. Confirm Firebase Console project and Android app settings; verify `google-services.json` matches the application ID.
3. Define domain repository contracts, initialize Firebase, and implement repository operations for reading levels and writing results in the data layer.
4. Create the Firestore schema and a small set of starter levels.
5. Configure and review security rules for the selected identity; reject unauthorized writes.
6. Add bundled sample levels plus loading, empty, and network/error handling.

**Done when:** a verification path can read a Firestore level and write a result under the intended player ID, while bundled content remains usable offline.

## Day 3 — Navigation and level map

1. Replace the greeting with the app shell and Compose navigation.
2. Build the map screen and a reusable level item.
3. Show level name, difficulty, completed status, and locked/available state from app models.
4. Load levels and progress through a ViewModel using domain operations; show loading, error, empty, and retry states.
5. Connect an available level to a placeholder game screen and support back navigation.

**Done when:** users can browse levels, see progress and locked states, launch an available level, and return to the map.

## Day 4 — Board and game rules

1. Build the card grid from level configuration and adapt columns to screen width.
2. Model cards and round state in the domain layer; keep game rules separate from composable UI.
3. Implement shuffle and initial hidden-card state.
4. Implement reveal, pair match, mismatch delay, and tap locking during mismatch resolution.
5. Track turns and detect completion exactly once.
6. Keep state in a ViewModel so recomposition does not reset a round; add accessibility labels and usable tap targets.

**Done when:** a full round can be replayed, pair matching and mismatch behavior work correctly, turns are counted, and completion fires once.

## Day 5 — Results and progress

1. Build results with completion status, turns, elapsed time, and the agreed score/stars.
2. Pass one completed-round result through navigation and prevent duplicate submissions.
3. Save results and update progress/unlocks through the repository.
4. Add retry and return-to-map actions; retain the result locally if saving fails.
5. Log level-started and level-completed Analytics events without personal data.

**Done when:** completing a round opens results, saves one result, and returning to the map shows updated progress; failed saves can be retried.

## Day 6 — Integration and usability

1. Walk through map → game → results → map on an emulator or device.
2. Check back navigation, duplicate taps, app pause/resume, and a fresh install.
3. Check Firebase success, permission denied, no network, and empty data; confirm offline fallback.
4. Fix layouts on small and large screens; refine copy, colors, and feedback within MVP scope.
5. Review logs and analytics payloads for personal or unnecessary data.

**Done when:** the full flow works from a clean install and common network/error cases have clear behavior, with no known release blocker.

## Day 7 — Themes, colors, and packaging

### Theme palette and imagery

Use each environment's palette throughout its map cards and game screen. The following motifs are starting points for the artwork.

| Environment | Main color | Example imagery |
| --- | --- | --- |
| Desert | Yellow | Dunes, cactus, sun |
| Candies | Pink | Lollipops, cupcakes, sweets |
| Oceans | Blue | Waves, shells, fish |
| Space | Black | Stars, planets, rockets |
| Volcanoes | Red | Lava, craters, flames |
| Forest | Green | Trees, leaves, mushrooms |
| Factories | Orange | Gears, pipes, machinery |
| Snow | White | Snowflakes, snowmen, ice |
| Swamp | Brown | Reeds, frogs, muddy water |
| Dreams | Purple | Moons, clouds, magical stars |
| Mountains | Grey | Peaks, rocks, hiking trails |
| Sky | Light blue | Clouds, birds, balloons |

Use the existing environment IDs in the agreed game design to select artwork and colors. Keep theme resources in the presentation layer so game rules remain independent of Compose.

### Steps

1. Collect or create themed card images and backgrounds for all 12 environments. Store drawable resources with consistent names and sizes.
2. Replace numbers on revealed cards with images from the selected environment. Both cards in a pair must show the same image. For the special round, use images collected from earlier levels in that environment.
3. Replace the `?` on face down cards with a themed card back image. Use the same back for every card in a round so it does not reveal the pair.
4. Apply the selected environment's background image or illustration to the game screen. Keep card faces, controls, and status text readable over it.
5. Give each map item card a background matching its environment color and imagery. Preserve clear locked, available, and completed indicators.
6. Check image scaling, contrast, accessibility labels, and layouts across screen sizes for all themes.
7. Fix remaining release blockers and confirm Firestore rules match the schema.
8. Verify debug and release builds, app label/icon, and Firebase configuration.
9. Run the acceptance checklist below on the final candidate and record limitations.
10. Document Firebase Console setup, schema, and build steps.
11. Produce a shareable APK or handoff build if Android signing is available.

**Done when:** acceptance checks are complete, setup/build notes are usable by another person, and a release candidate is available (or the signing requirement is clearly recorded).

## Acceptance checklist

- [ ] App opens to the level map and shows available, locked, and completed levels.
- [ ] A level can be started, played through, and restarted.
- [ ] Matching, mismatch delay, turn count, and completion behavior are correct.
- [ ] Revealed cards show matching images for the selected environment instead of numbers.
- [ ] Face down cards show a themed image instead of `?` and do not reveal their pairs.
- [ ] The game screen background matches the selected environment and remains readable.
- [ ] Each map item card uses its environment color and imagery with clear progress indicators.
- [ ] Results show agreed metrics and provide replay/map actions.
- [ ] Progress persists and is reflected after returning to the map or relaunching.
- [ ] Firebase failures are clear to the user; bundled levels keep play usable offline.
- [ ] Security rules restrict result writes to the intended player identity.
- [ ] Analytics events contain no personal data.
- [ ] A release build can be produced with the configured Firebase project.

## Scope controls

If time gets tight, protect the end-to-end flow and reliable game rules first. Defer visual polish, extra level packs, sound, leaderboards, extra sign-in providers, and cloud-synced settings. Resolve Firebase identity and security rules early because they shape safe result storage.
