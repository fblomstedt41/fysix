# W9b gate: image review (bildgranskare)

Commit `02a1e42a` (detached worktree), w9b with parts A–H merged. Merge base with `w9`: `f6249d33`.

## Verdict

**Passed for the images. No Hinder and no Brist.**

- The merged wave renders exactly what each part's approved image showed.
- `renderTest` passes: 82 tests, 0 failures, 0 skipped.
- All 56 reference images are byte-identical to the fresh renders of the merged wave. That includes the 13 that W9b added or changed.
- No part has spoiled another part's image.
  - D and G both changed the seven editor images. The installed versions carry both changes and nothing else.
  - The parts without an image change (A, B and H, the last one merged) left every reference unchanged.

What a still cannot show is listed at the end. It belongs in the W9b human check.

## What I checked

- **The changed references.** `git diff --name-status $(git merge-base 02a1e42a w9) 02a1e42a -- client-gdx/src/test/resources/golden` gives 6 added images and 7 changed ones. They came in five `golden` commits. Each commit holds only PNG files and names its part's review:

  | Commit | Images | Part review |
  |---|---|---|
  | `165a3aa0` | `game-shield.png`, `game-shield-parts.png` | `bild-c.md`, round 2 |
  | `4860f461` | `game-wormhole.png` and 7 editor images | `bild-d.md` |
  | `1523d242` | `game-worn.png` | `bild-e.md` |
  | `bf3854c2` | `game-crew.png` | `bild-f.md` |
  | `b819537b` | `editor-ship.png` and the same 7 editor images | `bild-g.md` |

  Each of the six new images was committed once and has not been touched since.

- **The tests.** I ran `./gradlew :client-gdx:renderTest`. It ran `renderProbe` first. Every file in `client-gdx/build/render` was written between 14:38:09 and 14:38:46, during this run, so none of them is stale. The results in `build/test-results/renderTest` are:

  | Test class | Tests |
  |---|---|
  | `GameRenderTest` | 48 |
  | `FlightLabRenderTest` | 16 |
  | `RenderChainTest` | 11 |
  | `GlowAndLightRenderTest` | 5 |
  | `ColoursRenderTest` | 1 |
  | `EditorLayoutRenderTest` | 1 |

  All passed. The machine was loaded (load average about 8) and the run took 1 min 4 s.

- **Byte for byte.** I compared every reference in `golden/macos-aarch64/` with its fresh render using `cmp`. All 56 are identical, and none is missing. This is stricter than the test, which allows 0.00005 of the pixels to differ in `GameRenderTest`.

- **New probe images.** The probe images added in W9b are `game-shield`, `game-shield-parts`, `game-wormhole`, `game-worn`, `game-crew` and `editor-ship`. Each one has an `assertMatchesReference` test. `game-classes.png` is unchanged from the merge base: part C's round 2 withdrew its round-1 change.

- **Editor images across D and G.** I measured each of the seven images three times, per pixel: base → after D, after D → final, and base → final.
  - The changed pixels lie in only two places: toolbar row 3 (y 87–111) and the key help (y 677–711).
  - D's change is the `Maskhål` button after `Dekor fram för`, plus `. maskhål` in the help.
  - G's change starts right after D's row: the `Skepp` button (x 849–905), plus `, skepp` in help line 2 (y 679–692, x 763–1259).
  - So G was drawn on top of D, and neither change undoes the other. Every other pixel is identical to the merge base.

- **By eye.** I opened all 13 images at 1:1 (they are identical to the renders) and checked each against the description its part review approved.

## Per image

| Image | Part | Verdict | What I saw |
|---|---|---|---|
| `game-shield.png` (new) | C | **approved** | Every ship has four arcs. The scout's front is faint, as its HUD line `Sköld F 10 V 50 B 50 H 50` says. The rest of the picture is as in `game-classes.png`: the laser, the shots and the minimap. All four HUD panels are whole and inside the picture, and the arrows reach past the arcs. |
| `game-shield-parts.png` (new) | C | **approved** | The scout (`F 0 V 50 B 50 H 0`) has two open sides. The defender (`F 4 V 85 B 85 H 71`) has a faint front. The arcs sit outside the location rings, and the arrows read. The text is whole. |
| `game-wormhole.png` (new) | D | **approved** | Two mouths, each three white rings. There is a warm flash on the lower edge of the entry mouth and a smaller one at the exit. Player 1 (green) is drawn over the exit pair, and player 2 has no flash. Both arrows point up. Both HUDs are whole. |
| `game-worn.png` (new) | E | **approved** | The `nötbar` wall has a notch on each side at the players' height. It has faint grain dots and red and grey dust in the notches. The `klippa` block above it has no dots. The radar shows the notched wall. The picture is upright and complete. |
| `game-crew.png` (new) | F | **approved** | Västra (left) has a green outline and Östra (right) a red one. A pink aim line rises from Västra, and turret shots climb above it. The displays read "Rorsman på Västra, fart 16" and "Skytt på Västra". Bruno's display is on the right. All text is whole. Part H's change to the bots did not alter this image. |
| `editor-ship.png` (new) | G | **approved** | `[Skepp]` is the chosen tool, at the end of row 3 after `Maskhål`. The canvas shows the bomber's outline, the radius and reach circles, the centre cross and the nose arrow. It has eight corner marks, with the yellow one at the nose. The panel shows `Skepp: mitt-skepp` down to `Hörn 1: x 11`, and the title reads "inte sparat (ändrat)". The text is whole. |
| `editor.png` (changed) | D, G | **approved** | Row 3 now ends `… Dekor fram för, Maskhål, Byggblock, … Provspela här, Skepp`. The help line has `. maskhål` and `, skepp`. Nothing else changed. |
| `editor-atmosphere.png` (changed) | D, G | **approved** | Same two changes. The atmosphere fields in the panel are unchanged. |
| `editor-campaign.png` (changed) | D, G | **approved** | Same two changes. `[Kampanj]` is still the marked tool. |
| `editor-campaign-long.png` (changed) | D, G | **approved** | Same two changes. `[Kampanj]` is marked, and the long names are still cut with "…" inside the panel. |
| `editor-mission.png` (changed) | D, G | **approved** | Same two changes. `[Uppdrag]` is marked. |
| `editor-mother.png` (changed) | D, G | **approved** | Same two changes. `[Välj]` is marked, and Härskaren is chosen in the list. |
| `editor-team.png` (changed) | D, G | **approved** | Same two changes. The error line "Fel: balls: …" is unchanged. |

In every changed editor image, row 3 now ends at x 894–905. That is left of the panel's right edge and above it, since the panel starts at y 113. Help line 2 ends at x 1259 of 1280. The help wraps by itself (`editor.help` in `assets/text/sv.json` is a single string), so a new key will go to the next line rather than be cut.

## Findings

**N1 (Notering). Part A's side exhaust is in no image.**
- What: `Particles.emitSideExhaust`, called from `GameView` line 479, draws exhaust from the side thrusters. No probe fires them, so no reference shows it.
- Evidence: every reference is byte-identical to the merge base except the 13 above. `docs/waves/W9b/arkitektur-a.md` line 112 also lists "images of the side exhaust" as not checked.
- Why it matters: whether the exhaust comes out of the right side and stays under the ship (FX_R14.17) is shown only at the draw-list level (`ParticlesTest`).
- What to do: look at it in play during the human check.

**N2 (Notering). Part H's bots are in no image.**
- What: H changed only `assets/data/bots.json` among the files that affect the picture (format 5, `slings`, the `curved` aim for `hard`).
- Evidence: every image with bots, `game-crew.png` among them, is byte-identical to the one approved before H. The probes that name a level use `medium` (`RenderProbe.java` lines 2054 and 2129).
- Why it matters: there is nothing wrong in the picture. But no image shows a hard bot's curved shots or slingshot path. Those are for the lab and for the human check.

**N3 (Notering). The part reviews' open remarks still apply, unchanged by the merge.**
- What: each part's remarks about the picture were made on that part's own branch.
- Evidence: the merged wave draws the same pixels as each branch did, so none of these remarks is made worse or resolved by the merge.
- Where they are:
  - `bild-c.md`: A2, A3, A4, A5, A7, A8
  - `bild-d.md`: 2–8
  - `bild-e.md`: 2–8
  - `bild-f.md`: 1–7
  - `bild-g.md`: 1–6
- What to do: carry them into the W9b human check.

Not verified by me:
- **Whether each installed image is the very render that part's reviewer approved.** The golden commits say so, but I did not have the reviewers' renders to compare with. What I saw matches each part review's description, and the editor images' pixel bands match what D and G describe. So I take it as very likely, not as checked.

## What a still cannot show (for the W9b human check)

- Whether the shield arcs (C) turn with the ship without shaking, and whether worn, almost spent and open sides can be told apart at speed when every ship carries arcs.
- Whether a pass through a wormhole (D) reads as one passage, and whether the exit flash draws the eye.
- Whether a worn wall (E) can be found at far zoom, where its grain disappears. How a blast crater looks.
- Whether the crew (F) can tell their own turret fire and their own ship on the radar from the enemy's.
- Whether the long ship page (G) is comfortable to work in, below the fold.
- The side thrusters' exhaust (A, N1), and hard bots slinging and curving their shots (H, N2).
