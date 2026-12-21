# 0130 The display as marks: a narrow panel, a strip and a goal box

**Status:** in force. 2026-12-20, wave W9, before its gate. Written in English at the customer's request. It changes how `0126` lays out the display, and `0089`'s camera: it may now lower the picture, and it clears the picture at the largest view too. It changes no `api` package: `HudLook`, `SharedFrame` and `GameView` are in `clientcore.internal`.

## Context

The customer saw the display of `0126` and asked: "är HUD också med rätt font? jag upplever exemplet jag såg att det är väldigt "textuellt" kring detaljer som tex. "efterbrännare", kan vi göra bättre font/typsnitt, och visuellt snyggt? UX/Layout?"

The display was textual because the column beside the dials ("Kanon (energi)", "Efterbrännare", "Bomber", "Massa 13.5", "Acceleration 163") and the line under them ("Liv 3   Mål: …") stood in the body's face. `0126`'s addendum put them there because the headings' face runs together at small sizes.

The builder drew three sketches (`docs/waves/W9/utseende-3/`, commit `42bf5ce1`): A, icons with almost no text; B, the same column in the headings' face; C, only the dials in a narrower panel, with a strip of chips under it. All three moved the goal to a box at the top in the middle. The customer had chosen that place before the sketches: asked where the match's goal should stand, they chose "Överst i mitten".

## The customer's words

**The choice of the sketch.** The builder asked in the chat, 2026-12-20: "Vilken riktning vill du ha, A, B eller C? Du kan också blanda, till exempel A:s ikoner med C:s smalare panel."

The customer answered: "Ikonerna med den smalare panelen och listen under".

**The goal box over something in play.** The builder asked, 2026-12-20, through the chat's question tool: "Målrutan överst i mitten kan i en gemensam vy hamna över något i spelet. Exempel: på Månkarusellen ligger kristaller i en ring över hela banan, och när kameran visar hela banan kan en kristall hamna precis under rutan. Kameran kan inte alltid flytta bort den, eftersom den samtidigt håller skeppen fria från radarn längst ner. Radarn löser detta redan genom att tonas ned när något ligger under den, och ett test godkänner det för radarn. Hur ska målrutan göra?"

The options were:
- "Tonas ned som radarn (Recommended)": "När ett skepp, ett skott eller en kristall ligger under rutan tonas den ned, så att det syns igenom. Testet som i dag bara godtar radarn när den tonas ned ändras till att även godta en nedtonad målruta. Det är en ändring av en testregel, och därför frågar jag."
- "Gemensam vy: mål i panelerna": "I en gemensam vy står målet som text i panelerna, som i dag. Målrutan överst i mitten används bara när skärmen är delad. Testet ändras inte."

The customer chose "Tonas ned som radarn (Recommended)".

**Not answered.** The customer has not said whether the mass and the acceleration as numbers after a mark, with no words, are what FX_R03.05 asks ("HUD ska visa aktuell massa och förhållandet mellan motorkraft och massa, så att spelaren ser varför skeppet känns tyngre"). Nor have they seen the display in play. Both are left for the W9 play test (`docs/waves/W9/grindrapport.md`).

## Decision

### What `GameView` gives the composer

`HudBlock` and its lines stay as they are: they say what the display says, and the tests that read them read them as before. `GameView.display` gives `HudLook` a `Display` per player: the block, its `Gauges`, and a `Board`:

- **`Gauges`**, as in `0126`, but:
  - the weapon is its name alone ("Kanon"), not what it is fed by;
  - the equipment is the `Ability` it is, with `kitState`: "Redo", or a jump's seconds left;
  - the rounds are their kind (`bomb`, `mine`, `missile`).
- **`Board`**, new:
  - `lives`, or -1 when the display tells none;
  - the goal box's heading and lines, each a `Goal` with a `Mark`: `HEAD`, `STORY`, `OPEN`, `OPTIONAL`, `DONE`, `FAILED` or `MORE`;
  - `from` and `to`, the block's lines these stand for, which the panel does not write out.

`GameView` gathers the board as it writes the lines (`GameView.Told`):

| Mode | Lives | In the goal box | Stays text in the panel |
|---|---|---|---|
| Duel | from "Liv 3   Mål: …" | "Sista skepp kvar" | |
| Waves | from "Liv 3   Överlev vågorna" | "Överlev vågorna", the wave, a wave come in | |
| Mission | from "Liv 3   Tid kvar 90 s" | the time left, the latest text whole, each goal shown with its mark, "(n mål till)" | |
| Team mode | | the teams' score, the time | a player's own score, the flag, the crystals carried, the ball towed |
| Race | | | the gate and the time, which are the player's own |

A destroyed player's display keeps its board: the lives and the goal box stand while the ship waits to come back. A line that warns or counts for one player (outside the level, protected, brought back dry, a mother ship's parts, the stunts) stays text in that player's panel.

New texts, in both languages: `hud.kitReady`, `hud.kitSeconds`, `hud.box.goal`, `hud.box.lastShip`, `hud.box.waves` and `hud.box.timeLeft`. `hud.gauge.mass` and `hud.gauge.acceleration` are gone: nothing names the mass and the acceleration in words now.

### The look

**The panel** is 206 px wide at the standard size, not 280:
- the header: the name; the lives after it as small ships, nose to the right; the speed at the right. The name's room is laid out for a speed of three figures, so that the name and the lives keep their size and place as the speed changes (the image review's B4);
- the two dials with their names, as in `0126`;
- under them, as text, the lines that are the player's own.

**More than five lives** are one ship and their number; none is one faint ship. The panel is wider when the name at its least size, the lives and the speed with three figures do not fit in the header. The English "BRUNO (BOT)" beside "SPEED 180" needed that at the crowded size.

**The strip** stands under the panel, or over it in a corner at the bottom. Its chips each have a mark and are framed in the player's colour:
- the weapon's mark and its name;
- the equipment's mark (two chevrons for the afterburner, two bars for the brake, an arc for the jump, two rings for the shield's pulse) and "REDO", or a jump's seconds;
- the rounds' mark (a bomb, a mine, a missile) and a dot for each, hollow when spent, or their number above ten;
- the load: a weight's mark with the mass, an arrow's mark with the acceleration.

On the right the strip ends at the panel's right edge. It goes no further than the pane's middle when another display stands at the same edge. A strip too long for one row leaves out the weapon's name, then the equipment's word, and keeps the marks. Only then does it break into rows.

**The goal box** stands once for the pane. Lines that several displays share stand once. It has:
- the heading "MÅL";
- the headlines in the headings' face, as written: in capitals a time's "s" read as a 5 (the image review's B3, `docs/waves/W9/bilder-runda-8.md`), and their wider gaps kept;
- a mission's text and goals in the body's face, broken at words;
- before each goal a drawn mark: a box, a ring for a goal that may be left, a ticked box, a crossed box in red.

It stands at the first of these places that is clear of every panel, chip and the radar:
1. at the top, in the middle of the screen, or else of the room between the panels there;
2. under the panels and strips at the top;
3. under or over any of them, in the middle or beside one.

If none is clear, it stands at the top between the panels when it fits there, or else under them, in the pane.

**A ground of the display fades** where a ship, a shot or a team mode's object is under it, as the radar fades. This holds for a panel, a chip and the goal box. Before, a ground faded over ships and shots only (the W9 image review's D1).

### The shared camera

The goal box takes the top middle of the shared view, where before nothing stood. `SharedFrame` changes so that the camera keeps clear of it:

- **The covered rectangles** are each panel, each chip and the goal box (`HudLook.boxes`), and the radar.
- **The camera may lower the picture.** A lift under 0 shows the world as if it went on above its top edge. The views tried are unlifted, lifted half and fully as before, and lowered half and fully. Fully lowered, the top edge stands under the deepest thing the interface covers at the top.
- **The largest view is cleared too.** Before, a shared view whose ships asked for the largest view was left as it was. Then nothing stood at the top middle.
- **An object under the radar counts as clear**, since the radar fades over it. So the camera prefers to leave a crystal under the faded radar rather than under the goal box. A seat's ship under the radar still counts against a view, as before.

On Månkarusellen, whose crystals ring the whole level, a crystal can still lie under the goal box at the largest view. The box's ground then fades: the customer's answer above.

## Tests

- **`HudLookTest`**:

  | Test | Shows |
  |---|---|
  | `aShipInPlayIsReadOffTwoDialsAndAStripOfMarksNotWords` (FX_R16.16) | the header, the dials and their names, "KANON", "REDO", the bombs as dots, the mass and the acceleration as numbers; none of the column's words |
  | `thePanelIsNarrowAndItsStripStandsUnderItInChipsInThePane` (FX_R16.16) | 206 px, four chips each, under the panel, on the right ending at its edge, at the bottom over it |
  | `theMassAndTheAccelerationStandInTheStripAfterTheirMarks` (FX_R03.05) | both numbers in the load's chip, each after a mark |
  | `theLivesAreShipsAfterTheNameAndTheGoalStandsOnceInABoxAtTheTop` (FX_R16.16, FX_R16.01) | three ships after each name, the goal once, the box between the panels at the top, eight lives as one ship and "8" |
  | `theNameKeepsItsSizeAsTheSpeedGainsFigures` (FX_R16.16) | the name's size at a speed of 0 and 250 (B4) |
  | `aHeadlineKeepsItsCaseAndItsGaps` (FX_R16.16) | "Tid kvar 90 s" as written; "Våg 1 av 6   Fiender kvar 3" with its three spaces (B3) |
  | `aMissionsGoalsStandInTheBoxWithAMarkEachToldByItsShape` (FX_R10.08, FX_R16.10) | the goals without "[ ]", each mark a shape of its own |
  | `noPartOfADisplayLiesOverAnotherAndAllStandInThePane` (FX_R16.16) | one to four displays, four panes, three text sizes: no panel, chip or box over another, all in the pane |

  The other four tests are `0126`'s, read against the new look.
- **One limit is written into the test.** With four displays in the window of 1024 × 640 at 200 % text, the goal box finds no place clear of the panels and strips, and lies over one. The test leaves out only the goal box in that one case. Every panel and chip there is still held clear of the others.
- **`GameViewTest.theDrawnDisplayReadsTheShipsHullShieldEnergyFuelSpeedMassAndAcceleration`** reads the dials' numbers as the four highest, and the mass, the acceleration and "KANON" among the texts under the dials, that is in the strip. It also reads the duel's goal once.
- **The drawn display is held against the game** (the requirements auditor's round 5, B1). A test helper, `DrawnDisplay`, reads a pane's drawing as the player reads it: the small ships after a name, and the goal box's rows, each goal with the mark before it told by its shape and colour.
  - `GameViewTest.theDisplayShowsTheFuelBurntAndTheLivesLost` (FX_R16.01): three ships after "SPELARE 1" at the start, two after the ship is shot down.
  - `GoalKindsTest` (FX_R10.08): at every step of both missions, the box's goals are the mission's shown goals, each its whole text, its count while pending, and its mark for its state.
  - `MissionGameTest` (FX_R10.08): the lives as three ships, the time left once as a headline, and the first goals with their marks; the hidden goal is not in the box.
  - `TeamGameTest` (FX_R16.01): each second of a flag match, the teams' points as the match has them and the time, once each in the box.
  - Each was seen to fail with a planted fault in `GameView`: the duel's lives always 3; every goal's mark open; the teams' points left out of the box; every goal's text "?".

  These carry what `TextWalkTest` no longer asks of the lines the box and the ships tell (below).
- **`GameRenderTest`**, the split and the shared duel: the players' numbers are counted in two regions, the dials (from under the name to the panel's foot, 240 px wide) and the strip (30 px under the panel, 380 px wide), each against its own threshold, 160 and 180 white pixels. The one region and threshold of `0126` (more than 1000 in the whole panel) no panel of this look reaches: the narrow panel without its column of words holds 525 in the split duel. In the references of this look the dials hold 236 to 358 and the strip 279 to 311. A region of the same size where no display is holds 0 to 10, and about 125 where a white object lies. Each part of the display is now told from its absence on its own, where before the one count could not tell a missing strip.
- **`SharedFramingTest`**, by the customer's answer: a ground that belongs to the goal box and is faded is not counted as covering. The goal box is told by its frame, the one closed outline in the interface's colour. A ground is faded when it is under half the strongest ground's strength. Every other ground counts as before.
- **`TextWalkTest`**:
  - a line the goal box shows as a headline (the waves, the teams' score, the time) must be drawn as it is;
  - a line the lives and the goal box tell otherwise (the lives lines, a mission's lines) must not be drawn as it is, and the box's heading must be;
  - `hud.kitSeconds` joins `hud.jumpCharging` among the keys the walk does not reach, since it flies the fighter with its afterburner.

## Consequences

- Every reference image of a match changes. They are rendered again, reviewed by `bildgranskare` and committed as `golden`.
- The marks are drawn with the game's lines and circles. That a mark is told by its shape is shown in a test; whether a player reads them, and learns them, is not. A first match does not explain them.
- In the window of 1024 × 640 at 200 % text with four players in one view, the goal box lies over a panel.
- `GameView.inPlay` and the test play's separate drawing are gone. The test play's panel is laid out with the displays (`GameView.beside`), so the goal box keeps clear of it.
