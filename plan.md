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
7. Fix remaining app issues and verify debug builds, app label/icon, and Firebase configuration.
8. Run the MVP acceptance checklist below and record limitations. Reserve final candidate verification for the last day.

**Done when:** MVP theme and usability checks are complete and remaining limitations are recorded.

### Additional Day 7 learning task — Shared list padding

1. Learn how Jetpack Compose `CompositionLocal`, `CompositionLocalProvider`, and `Scaffold` inner padding work before changing the layout.
2. Explore passing `Scaffold` content padding through a composition local on the Level Map / level selection screen.
3. Apply the shared padding to the level list and verify that content stays clear of system bars and scaffold bars.
4. Once the approach is understood and verified, reuse it on other list screens where appropriate. Check for duplicate padding.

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

## Day 8 — Characters, timed stages, menus and sound

### Planned work

1. **Characters** — Use the character images supplied later to create a Lottie or Rive animation for each character in thinking, winning and losing poses. Choose the format after reviewing the source images.
2. **Stage timer** — Add a countdown per stage to increase difficulty. Calculate stars using the time remaining. When time runs out, stop gameplay and automatically show a dialog with the character in its losing pose and a **Try again** button below it. Define stage durations and star thresholds before implementation.
3. **Splash screen** — Add a splash screen with a loading progress bar. The background image will be provided later. Decide which startup work the bar represents.
4. **Start screen** — Add a screen before the Level Map with **Start Game** and **Leaderboard** actions. Place a music toggle icon at the top right to mute or enable music. Define leaderboard ranking and its destination when implementing it.
5. **Font** — Choose a playful, child-friendly font and apply it consistently while keeping text readable.
6. **Music** — Add music for the main menu, level map and each environment. Respect the music toggle and handle screen changes and app pause/resume.
7. **Locked levels** — When a locked level is tapped, show a top-positioned toast with the exact text “Complete previous stage to unlock the selected level.” Keep the level locked.
8. **Fixed colors** — Use explicit game and environment colors so the game palette stays consistent regardless of Material 3 or device dynamic colors.
9. **System UI** — Check status bars, navigation bars and display cutouts on phones. Apply appropriate insets so controls and text remain usable without hardware or system UI overlap.
10. **Player data and progress** — Explain the current retrieval and saving workflow using the notes below. Verify it against the implementation as the new screens are added.
11. **Transitions** — Add environment-specific transitions between the level map and stage. Examples will be provided when this task begins.
12. **Board overlay** — Add an overlay between the environment background and cards so the cards stand out. Check contrast across all environments.
13. **Sound effects and matches** — Add card-flip and match sounds. Make matched cards disappear instead of staying revealed, while preserving pair counts and round completion. Further details will be discussed when this task begins.

14. **App icon** — Create and add a custom game launcher icon. Check its appearance on the phone launcher and in circular and adaptive icon previews. Icon artwork can be supplied or designed later.

### Current player data and progress workflow

1. The map requests levels through `GetLevelsUseCase` and `FirebaseGameRepository`. The repository reads Firestore's `levels` collection, ordered by `number`, and falls back to bundled levels when the remote list is empty or loading fails.
2. `GetLevelCompletedStarsUseCase` reads locally pending results and requests completed stars from the repository. `FirebaseAuthDataSource` reuses the current Firebase user ID or signs in anonymously to obtain one.
3. `FirestoreResultDataSource` reads `players/{playerId}/results`, groups results by level ID and keeps the highest star count for each level. The use case merges these with pending local results, keeping the higher value. If the remote request fails or times out, it uses the local pending results.
4. `LevelMapViewModel` exposes levels and completed stars to the map. `LevelMapScreen` uses completed level IDs to determine which stages are unlocked and calculates the progress count.
5. After a round, `ResultsViewModel` stores a pending result locally, obtains the player ID and saves the result through `SaveResultUseCase` to Firestore. The pending copy is removed after a successful save. Pending results can be retried through the existing retry flow.

The current anonymous identity is associated with the app installation. Cross-device account recovery and leaderboard behavior are not established by this workflow.

### Day 8 completion check

- [ ] Character poses play at the appropriate moments, including timeout.
- [ ] Countdown, retry and time-based stars behave correctly.
- [ ] Splash and start screens lead to the map and the leaderboard action works.
- [ ] Font, fixed colors, music toggle and environment audio are consistent.
- [ ] Locked taps show the requested top toast and never open the stage.
- [ ] Layouts respect system insets and remain usable across screen sizes.
- [ ] Transitions and overlays work with all environment backgrounds.
- [ ] Flip and match sounds play as intended, and disappearing matches still count toward completion.
- [ ] Progress retrieval and saving are checked and documented.
- [ ] The custom app icon displays correctly on the launcher.

Asset-dependent tasks remain pending until the supplied images, transition examples and audio decisions are available.

## Day 9 — Final verification and handoff

1. Resolve remaining release blockers and confirm Firebase configuration and schema match the app.
2. Run the final acceptance checklist, including Day 8 features, and record limitations.
3. Verify debug and release builds, app label/icon, and Firebase configuration.
4. Document Firebase Console setup, schema, and build steps so another person can reproduce the setup and build.
5. Produce a shareable signed APK if Android signing is available. Otherwise, record the signing requirement and provide the available handoff build.

**Done when:** final acceptance results and setup/build instructions are recorded, the release build is verified, and the signed APK is available or the signing blocker is documented.
