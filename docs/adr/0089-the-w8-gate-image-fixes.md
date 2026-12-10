# 0089 The W8 gate's image fixes

**Status:** in force. 2026-12-10. Wave W8. Answers the image review of W8's gate (`bildgranskare`, the probe images at `a67ae68`). Changes no `api` package and no file format. Changes production code in `client-core`'s `internal` package (`GameScene`, `GameView`, `TeamMarks`, `Radar`, `GameFlow` and the new `SharedFrame`) and the editor's help in `assets/text/sv.json` and `en.json`; the rest is tests and the render probe. Installs no reference image. Written in English at the customer's request.

## Context

The image review rejected two of W8's new images, `game-flag.png` and `game-ball.png`, and found four Defects:

- **D1.** In a team mode's shared view, the players' displays and the radar lay over what matters: player 2's own ship under its display (`game-battle.png`), the only flag in view and its carrier in the radar's square (`game-flag.png`), and the ball at its home, Brunnarna's bottom middle, under the radar (`game-ball.png`).
- **D2.** A mother ship, a carried flag and the teams' rings were drawn with the level's marks, before the particles, so smoke and sparks lay over them. FX_R14.17 (`klar`) asks that ships and shots are never hidden by effects, and a mother ship is a ship (FX_R12.08).
- **D3.** No image showed W8's objects in the editor.
- **D4.** No image showed W8's new menu pages.

And two of its Notes: the editor's help named none of the new keys 2 to 7 (**N9**), and `RenderProbe` called W8's images "not a reference" (**N15**).

## Decisions

### D2: what is on a ship is drawn over the effects

`GameScene.build` has a second hook, drawn after the particles, the flashes, the shots and the beams and just before the small ships. `MotherMarks.add` and the new `TeamMarks.addCarried` (a carried flag, a carrier's crystals, the ring of each ship's team) draw there. A team mode's bases and zones stay with the level's marks, under all that flies: they are ground, not ships.

The test that holds FX_R14.17 is now `GameViewTest.shipsShotsMotherShipsTeamRingsAndCarriedFlagsAreDrawnAfterEveryEffect`. Besides the duel it had, it blows up smoke over the bow of the shipped mother ship and over a red ship carrying the blue flag on Dubbelstjärnan, and asks that every part of the mother ship, the carried flag's pennant and every team ring come after the last spark, puff of smoke and flash. Before the fix it failed on the mother ship's parts (a part at shape 157, an effect at 588) and, with that check left out, on the carried flag (172 against 578).

### D1: the shared camera frames what matters in a safe area (the builder's choice)

**The rule.** When the shared camera frames two seats or more, it aims for a view in which these lie in the *safe area*, the pane less the rectangles the displays and the radar take:

- each seat's ship, by its ring and arrow (FX_R08.10), and in the picture;
- in a team mode, each flag, the ball and each crystal in play, by twice its drawn size (a flag's pennant reaches out); a carried flag, by four times its drawn size round its carrier;
- in a team mode, the middle of each base and zone. A base or a zone is a ring that may be wider than the room between the displays when the view is close, so only its middle is held clear.

The rectangles come from the layout that places them (`SharedFrame.covered`): a display's from `ScreenLayout.Hud` (its corner, its lines' height, and as wide as a display's block or its widest line if that is wider), the radar's from `Radar.square`, which the radar itself now draws by. They are laid out at every step from the displays as they stand, in the pane size of the latest frame drawn (the window the game opens with before any), so the framing does not depend on a frame being drawn (the render probe steps without drawing).

**How.** `SharedFrame.clear` tries views from the one the ships ask for up to the level's largest, 2 % larger each time, each first as it is and then with the picture raised by half and by all of the radar's height and a ring: raised, what lies along the bottom comes up over the radar, and where the camera is stopped at the world's bottom edge, the edge stands that high, over empty space. The first view that clears everything is the target. When none does, it takes the view that leaves the fewest seats' ships under the interface or out of the picture, then the fewest of the mode's objects. The view moves to the target as the zoom does (FX_R08.08: out within 0.5 s, in within 2 s); it is widened, never narrowed below what the ships ask, and never beyond the largest view, so the rule never splits the screen by itself. The radar now fades over a team mode's object under it, as it has faded over a ship since the W4 image review: that is what is left when no view clears everything.

**Where.** Every shared view of two seats or more: the team modes, the duel, the race, the waves and the missions flown together. Not a view of one seat: that is the ship's own camera, which FX_R08.18 keeps on the ship and stops with the world's edge along the screen's edge. Not a split pane, whose camera keeps its own ship in its middle. Of the objects, only the team modes' are framed; a race's gates, a mission's goals and cargo and a level's other objects are not.

**Why.** It answers all three cases in the camera, without moving or hiding the interface, and without splitting a screen that the ships themselves do not split. It keeps the displays and the radar where the players know them. It costs room: the view zooms further out than the ships ask, and raised, a strip below the floor is shown empty.

**Tests.** `SharedFramingTest` (`client-core`, FX_R08.12). Bots fly every slot of a match, and the first two slots' views are drawn at 1280 × 720 and at 1024 × 640, the window the game opens with and the smallest the interface is laid out for. Every two seconds, once the shared view has come to rest on the world standing still, the test lays out each display from the pane's own lines and the radar from its backdrop, and asks that no seat's ship, flag, ball, crystal, base's middle or zone's middle in the picture lies under a display, or under the radar while the radar does not fade.

- `whatTheSharedCameraFramesIsNeverUnderADisplayNorUnderTheRadarUnlessItFades` (fast, 4 s): each team mode on the level the gate's images show it on, a duel of two in the cave and a duel of four on the bastions, sixteen seconds each.
- `onEveryShippedTeamLevelWhatTheSharedCameraFramesIsClearOfTheInterface` (`slow`, 7 s): every team mode on every shipped level of its own.

Before the camera changed, the fast test found ships, a zone's middle, crystals and bases under the interface on Dubbelstjärnan and Månkarusellen in both windows. With the safe area alone, a crystal near Månkarusellen's bottom middle stayed under the radar while the two seats were at the level's top and bottom: no view up to the largest frames all of it clear. That is why the statement says "unless it fades", and why the radar fades over a mode's object.

### Alternatives, a question for the customer

The rule is the builder's choice; the customer has not chosen. Recorded as a question for the gate's sign-off:

> In a shared view the displays and the radar lay over an own ship, the flag and the ball. I have made the camera zoom out, and if need be raise the picture, until the ships and the mode's objects lie clear of them; where nothing clears everything, the radar fades over what is under it. Is that what you want, or would you rather:
> 1. keep the camera as it was and let the **radar step aside** (to a corner without a display) or **fade** over anything under it;
> 2. **split the screen** in the team modes whenever the people are on different teams;
> 3. make the interface take less room (narrower displays, a smaller radar), and keep the camera as it was; or
> 4. something else?

What a person should judge in play, which I cannot: whether the extra zoom-out (in `game-battle.png` the view went out to the whole of Fyrklövern to free player 2's ship) and the raised picture (Brunnarna's floor over empty space in `game-ball.png`) read as help or as a jolt, and whether the radar fading over a crystal is enough.

### D3: W8's objects in the editor

Three probe images, each laid out at both window sizes in `layout.txt`:

- `editor-team.png`: Vågskålen, whose flags, bases for each team and for every team, crystals and zone to hold are drawn in the canvas, with a ball placed by the ball's tool; the zone chosen, its panel showing its name, place, body and inner and outer radius. Placing the ball makes the level wrong for its modes, and the problem list says so.
- `editor-mother.png`: the mission Belägringen, whose level places the shipped mother ship Härskaren; the mother ship chosen, its outline and parts drawn where it stands and its panel showing its class, place, heading, team, behaviour and path.
- `editor-atmosphere.png`: Tvillingarna's western planet given air 320 e high, the shell drawn round it in the canvas and the air's height and drag in the panel.

### D4: W8's menu pages

Five probe images: `game-team-setup.png` (Strid on Fyrklövern with sixteen ships), `game-team-results.png` (a two-minute match of Strid played to its end by two idle people and two bots), `game-setup-bomber.png` (the duel's setup with player 1 in the bomber), `game-tournament-setup.png` (a new tournament with a profile, a guest and a named bot) and `game-tournament-end.png` (a tournament of three played to its end).

Making them found a fault: a team mode's setup was titled "Lopp", the race's title, since the title was the race's for every mode but the duel, the waves and the mission. A team mode's setup is now titled by its mode (`TeamGameTest.aTeamModesSetupIsTitledByItsModeAndARacesByTheRace`, FX_R16.04, seen failing first).

### N9 and N15

The editor's help names the keys 2 to 7 (flag, ball, crystal, base, hold zone, mother ship) in both languages (`EditorSessionTest.theHelpLineNamesTheKeyOfEveryToolInBothLanguages`, which asks that every tool's key is in the help, seen failing first). The help is still three lines at 1280 × 720. `RenderProbe` no longer calls W8's images "not a reference", and lists the new ones.

### A reference test for each W8 image

`GameRenderTest` has a test for each of the twenty W8 images, named for what the image must show: the gate's twelve and the eight above. A test without a reference is skipped (`RenderChainTest` assumes the reference is there), so they are skipped in `renderTest` until the image review approves a reference and it is installed in a `golden` commit. They cite no requirement: until a reference is approved they show nothing. The `golden` commit may tag them.

## The images

Rendered at `75bc149` with `./gradlew :client-gdx:renderProbe --rerun` and compared byte by byte with the gate's renders at `a67ae68`. `layout.txt` has fourteen lines, all "nothing cut": seven editor windows at both sizes. `renderTest`: 69 tests, 7 failed and 20 skipped. The seven are the gate's seven changed images, approved and not yet installed; the twenty are the W8 tests above.

**Moved:**

| Image | Why | Pixels (no tolerance) |
|---|---|---|
| `editor.png`, `editor-mission.png`, `editor-campaign.png`, `editor-campaign-long.png` | N9: the help's three lines, rows 663 to 713, name the keys 2 to 7. Nothing else | 16 717 each |
| `game-battle.png` | D1: the view went out to the whole of Fyrklövern, so player 2's ship, at about (1020, 177), is clear of its display | 174 121 |
| `game-flag.png` | D1: the view went out, so the carrier and the red flag, at about (541, 640), are left of the radar | 66 679 |
| `game-ball.png` | D1: the picture is raised, so the floor is at about row 532 and the ball, at about (635, 529), is above the radar, which stands over empty space | 149 816 |
| `game-mother-combat.png` | D2: the lost bow section's faint ring and cross are drawn over the smoke | 180, in columns 421 to 452 and rows 459 to 474 |

**New:** `editor-team.png`, `editor-mother.png`, `editor-atmosphere.png`, `game-team-setup.png`, `game-team-results.png`, `game-setup-bomber.png`, `game-tournament-setup.png`, `game-tournament-end.png`.

**Unchanged:** every other image, among them all the older references (the shared and split duels too) and eight of the gate's twelve W8 images (`game-classes.png`, `game-collect.png`, `game-hold.png`, `game-mother.png`, `game-atmosphere.png`, `game-mission-together.png`, `game-ranking.png` and `game-tournament.png`), which are byte for byte the ones the review approved.

## Consequences, and what was not done

- No reference image is installed or changed. The moved and the new images go back to the image review; `game-flag.png` and `game-ball.png` may then be approved or not.
- `game-flag.png` shows the carried flag clear of the radar, but still no base with its flag at home: the review asked for a frame with both. The probe's scene was not moved; whether to add a frame of a flag at home is the review's call.
- In `game-mother-combat.png` the lost section's cross, drawn at 0.3 of full strength, is now over the smoke but still faint against it: how a lost part looks is W9's (the visual direction).
- Seen while making the images, not changed: a match's results title reads "Röda lag vann  3 - 0", where Swedish would say "Röda laget"; and the editor's problem list shows the format check's own English ("balls: the level is not for the mode 'ball'") in the Swedish interface.
- A split pane is not framed by the safe area, and neither are a race's gates, a mission's goals and cargo, nor any object outside a team mode.
- The review's other Notes (N1 to N8, N10 to N14) are not touched.
- I cannot see how the camera's new moves feel in play. That is for the human check.
