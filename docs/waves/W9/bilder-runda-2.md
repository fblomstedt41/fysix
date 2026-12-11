# W9 image review (bildgranskare), gate round 2

Branch `w9`, commit `96cea239`, worktree `fysix2-w9`. This round judges the six references that change because of `0d54d50e` ("the two teams' marks differ in shape and stand clear"). That commit answers B1 of round 1 (`docs/waves/W9/bilder.md`). The reasons are in `docs/adr/0100`, in the addendum of 2026-12-11.

## What was done

- **Rendered:** the lead's render was in `client-gdx/build/render/` at 11:27–11:28. The commit is from 11:26. I copied the six images aside and ran `./gradlew :client-gdx:renderProbe --rerun` again myself at 11:31, on this Mac (macos-aarch64), with the screen awake and a clean worktree. All six came out **byte for byte the same** as the lead's render, with the same SHA-256. The render is repeatable. The audio errors in the log come from the hidden window having no sound device. They do not affect the pictures.
- **Compared all 50 references** with my render (`cmp`). 44 are identical. Exactly the six named here differ.
- **Measured the differences.** I decoded each old and new PNG and took the difference per pixel. I grouped the strong changes (more than 16 of 255 in some channel) and counted every changed pixel by its distance from those groups.
- **Looked:** at each of the six new renders as a whole picture. I also looked at every changed group as an old / new / difference crop, enlarged 8 times (19 crops in all).
- **Measured the marks:** colour profiles straight through the centre of ships of both teams, in the old and the new picture.
- **Read:** `TeamMarks.java` and `GameViewTest` in `0d54d50e`, `SceneBuilder.java:34–41, 140–158` (the player's ring and arrow), and the ADR addendum.

## What changed, and nothing else

In five of the six images every changed pixel lies within 60 px of a ship's mark. Beyond that the difference is 0. Within 20–60 px of a mark only the glow's tail changes, by 1–2 of 255. The display text, the radar, the map, the bases, the flags, the ball, the zone, the crystals, the planets, the walls, the exhaust and the sparks are unchanged.

`game-team-results.png` also changes at (400–520, 458–539), by up to 15 of 255. That area lies under the result panel. The change is two red-team ships in the dimmed world behind the panel: each now has its wider red circle. That is the same change, only dimmed. The panel's text and table are unchanged.

## The six renders, one line each

| Image | Verdict | Why | SHA-256 of the approved render |
|---|---|---|---|
| `game-ball.png` | approved | Four ships, all small with player ring and arrow. Red team: player 1 (107, 528) and a red bot (523, 487), each a red circle round its ring. Blue team: the ball-carrying red bot (605, 494) and player 2 (1173, 528), each a blue square. The tether and the ball are unchanged. | `f0601c0f284967669fb959c33b45e21b04508f2c9d99d468a4e31b2145507c7a` |
| `game-battle.png` | approved | Player 1 (259, 542) and a red bot (260, 472) have red circles. Player 2 (1020, 176) and the red bot by player 1 (237, 540) have blue squares. Where the two ships nearly touch, the square and the circle overlap but still read as a square and a circle (N2). Ships remain over the sparks. | `703370a501bdb84d19a5dc361e7f9dec5eb2c5f8e816ca6762110018e76cb772` |
| `game-collect.png` | approved | Player 1 (300, 660): red circle. Player 2 (980, 59): blue square. The red bot cut by the top edge (535, 0) shows a blue square. The red bot cut by the bottom edge (743, 715) shows a red circle. Crystals and planets unchanged. | `eda0551a5e76c360250d3dfb4d599c7062013274fe6387ba12329c6c48c72592` |
| `game-flag.png` | approved | Player 1 (265, 157) and the red bot (990, 338) have red circles. The flag-carrying red bot (369, 357) and player 2 (1053, 365), inside the blue base, have blue squares. The flags, the bases and the two "Er flagga …" lines are unchanged. | `ec27a6779f6ac5cae941ca9dc4dfd32ec46a0a1437407a5ec05dbe318bc655be` |
| `game-hold.png` | approved | Player 1 (107, 440) and the red bot (723, 236) have red circles. The red bot (525, 286) and player 2 (1173, 279) have blue squares. The zone's two white rings are unchanged. | `84a2dc4a0e8415d38402aba2d86e1629f3e22dc9edd99e117d16c0c1d11036c1` |
| `game-team-results.png` | approved | Player 2 (1015, 178): blue square, right of the panel. Two dimmed red circles lie under the panel. "Röda laget vann 3 - 2", the table and the help line are unchanged and whole. | `46a7b7efb65c88fb358f2f0649cf33a367c367b0139784e1510c1dc500c7fe62` |

The approved files are the ones in `client-gdx/build/render/` at `96cea239`. The SHA-256 values above are the ones to install. My re-render reproduced them exactly.

## B1 of round 1: answered in the pictures

- **Shape as well as colour:** in all six images, every ship of the red team has a red circle and every ship of the blue team has a blue square. That holds for players and for bots, and also for red bots on the blue team, where only the square shows the team. A red ship with a square and a red ship with a double circle are told apart by shape alone.
- **Clear of the player's ring:** I measured profiles through the centres.

  | Image, ship | Player's ring | Team mark | Background between them |
  |---|---|---|---|
  | `game-battle`, player 2 | ±9.5–10.5 px | square sides at ±13.5–14.5 px | 2–3 px |
  | `game-flag`, player 2 | ±9.5–10.5 px | square sides at ±13.5–14.5 px | 2–3 px |
  | `game-team-results`, player 2 | ±9.5–10.5 px | square sides at ±13.5–14.5 px | 2–3 px |
  | `game-hold`, player 1 | 10 px | red circle 14–15 px (the old one was 8–9 px, inside) | 2–3 px |
  | `game-ball`, player 1 | 9–10 px | red circle 13–14 px (the old one was 7–8 px) | 2–3 px |

  This matches the code: `RING_RADIUS` 10 + `TEAM_GAP` 4 = 14 px at the reference height. In every enlarged crop, and at 1:1 in the whole picture, the player's ring and the team mark read as two marks.
- **For the requirement:** the image half of B1 is closed. FX_R14.19 rightly stays `pågår`. Whether the marks can be told apart at play zoom, in motion, under the glow, is still the gate report's question for a person (`grindrapport.md:29`).

## Findings

No Hinder and no Brist. Notes:

### N1. The direction arrow now crosses the team mark (FX_R08.10). **Notering**

- **What:** the player's arrow runs from the ring at 10 px out to 19 px (`SceneBuilder.java:36, 41, 147–157`). The team mark now stands at 14 px, so it crosses the arrow's shaft or the base of its head. The square's corners lie at about 19.8 px, the same distance as the arrow's tip. An arrow pointing at a corner therefore ends on the corner.
- **Where:**
  - `game-battle.png` player 2 (1020, 176), arrow left: the square's left side cuts across the arrow's head.
  - `game-collect.png` player 2 (980, 59), arrow down-left: the arrowhead sits in the square's lower-left corner.
  - `game-flag.png` red bot (369, 357), the same.
  - `game-hold.png` red bot (723, 236), red arrow over red circle.
- **Why it matters:** the ship's heading is what FX_R08.10 asks to be seen. In every crop the arrowhead is still clearly seen and its direction can be read. Old and new crops side by side show the arrow as clear as before, but no longer standing free.
- **For the person in play:** whether the heading still reads at a glance while turning.

### N2. Two ships close together overlap their marks. **Notering**

- **What:** the marks are now 28 px across.
- **Where:** in `game-battle.png`, player 1 (259, 542) and a blue-team red bot (237, 540) are about 22 px apart. The square and the circle overlap. Each still reads by its shape, and the arrows and the ships are seen.
- **For the person in play:** a crowded fight.

### N3. A blue square on the blue base has less contrast. **Notering**

- **What:** in `game-flag.png`, player 2 (1053, 365) is inside the blue base. The square's line is about (38, 106, 158) against the base's fill of about (15–21, 29–43, 59–74). It is seen, but more weakly than on open ground. A red circle on the red base is likely the same (assumed: no such case is in these pictures).

### N4. The red team's mark is the same shape as the player's ring. **Notering**

- **What:** a red-team ship shows two concentric circles, and a blue-team ship shows a circle inside a square. That is a difference in shape, and it answers FX_R14.19. On a red bot both circles are red (`game-hold.png` (723, 236), `game-ball.png` (523, 487)), so its team is read as "double ring". This is the builder's choice, and the ADR says the customer has not been asked.

### N5. A large ship's team mark is not in any picture. **Notering**

- **What:** for a ship big enough to get no player ring, the mark stays at 1.8 × its radius (ADR addendum). Every ship in the six images is small. I have not seen how a square looks round a large ship.

### N6. The gate report still asks about "the team's ring". **Notering**

- **What:** `docs/waves/W9/grindrapport.md:29` asks whether teams are told apart by "each player's mark, and the team's ring". The blue team's mark is now a square.
- **Why it matters:** the question should name what the person is to look for: a red circle or a blue square.

### N7. The new test allows a 3 px gap where the ADR says 4. **Notering**

- **What:** `GameViewTest.theTwoTeamsMarksDifferInShapeAsWellAsColourAndStandClearOfThePlayersRing` asserts `halfSide - ring.radius() >= 3` and `>= 3` for the circles. The addendum and the code (`TEAM_GAP = 4`) say 4. The pictures show 4 (centre to centre).
- **Why it matters:** a later change to a gap of 3 would pass the test unnoticed. This is not for the image review to decide. It is noted for `kravrevisor` and the lead.

## What only a person in play can judge

- Whether a circle and a square can be told apart at play zoom, in motion, under the glow and with the sparks: for four ships, and in a crowd (N2).
- Whether the heading arrow still reads at a glance now that the team mark crosses it (N1).
- Whether a blue square inside the blue base, and a red circle inside the red base, are seen (N3).
- Whether the "double ring" of the red team reads as a team mark, and not as the ship's shield or a pulse (N4).

These belong to the gate report's question on FX_R14.19, which the person signs.

## Verdict

All six new renders are approved for installation, with the SHA-256 values above: B1 is answered in the pictures (circle against square, 4 px clear of the player's ring), and nothing else changed.
