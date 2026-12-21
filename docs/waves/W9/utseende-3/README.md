# W9: three sketches of a less textual display

2026-12-20. Written in English at the customer's request; the game's texts in the pictures are Swedish.

**Nothing here is in the game.** These are sketches for the customer to choose from.

## The customer's words and answers

The customer, on the display as built in `0126`: "är HUD också med rätt font? jag upplever exemplet jag såg att det är väldigt "textuellt" kring detaljer som tex. "efterbrännare", kan vi göra bättre font/typsnitt, och visuellt snyggt? UX/Layout?"

Asked which direction the sketches should show, the customer chose all three offered: "Ikoner, nästan ingen text", "Allt i Audiowide, korta ord" and "Bara mätare i panelen". Asked where the match's goal should stand, the customer chose "Överst i mitten".

## Why the display reads as text today

The name, the speed, the dials' numbers and their names are in Audiowide. The column beside the dials, "Kanon (energi)", "Efterbrännare", "Bomber", "Massa", "Acceleration", and the row under them, "Liv 3   Mål: …", are in Titillium Web. `0126` chose the body's face there, because Audiowide's small letters run together at small sizes. So a cockpit panel ends in a short list of text.

## The pictures

Each `jamfor-*.png` shows the top of one screen four times: today, A, B and C. Full screens are in `full/`.

| File | Scene |
|---|---|
| `jamfor-split.png` | a duel in a split screen |
| `jamfor-shared.png` | a duel in one shared view |
| `jamfor-battle.png` | a team match: the score and the time in the goal box |
| `jamfor-mission-together.png` | a mission flown by two: the story, the time and the goals |

**In all three:** the goal and the mode's numbers leave the panels for one box at the top, in the middle of the room between the panels, headed "MÅL".
- A mission's goals stand as a list with a drawn box, a ring for one that may be left, a tick when done and a cross when failed, in place of "[ ]", "( )", "[x]" and "[!]".
- The mission's story stays in Titillium Web, the face for long text.
- In a split screen each player's half has its own box.

**A, icons, almost no text.**
- The weapon is a mark and its name small: "KANON".
- The equipment is a mark: two chevrons for the afterburner, two bars for the brake. "REDO" is beside it, or a jump's seconds left.
- The rounds are a bomb's mark and a dot for each.
- The mass and the acceleration are a weight's mark and an arrow's, each with its number.
- The lives are small ships after the name, nose to the right as the ships fly.

**B, all in Audiowide, short words.**
- The same column as today, in Audiowide capitals: "KANON", "EFTERBRÄNNARE", "BOMBER ●●●●", "MASSA 13.5", "ACC 163".
- "LIV 3" stands under the dials.
- What the weapon is fed by, "(energi)", is left out, as in A and C.

**C, only dials in the panel.**
- The panel is narrower: the name, the lives as ships, the speed and the two dials.
- Under it, a strip of small chips: the weapon with its name, the equipment's mark, the rounds, and the mass and acceleration with their marks.
- For a player on the right, the strip stands under the panel's right edge.

## Limits of the sketches

- **The scenes are the render probe's,** the same as the reference images. Every ship is full; nothing was played.
- **The marks are a first draw** with the game's lines and circles. They are not tested for size at 150 and 200 % text, in three or four players' panes, or in colour-vision modes. A mark is told by its shape, so FX_R16.10 should hold, but that is not shown.
- **What a mark means must be learned.** A first match could show what each mark stands for. That is not sketched.
- **The goal box** is placed by the panels at the top. Where they leave too little room, as with four players, it would need another place. That is not sketched.
- **"ACC"** in B is short for "Acceleration". In C the strip can cover a pointer at the edge of the picture (`full/C-battle.png`, at player 2's strip).
- **Requirements.** FX_R03.05 asks for the mass and the acceleration to be shown. A and C show them as numbers after marks, with no words. Whether that is "shown" is for the customer to say, with requirement proposal 1 in `docs/waves/W9/kravforslag-utseende.md`.

## How they were made

The game's own render probe drew every picture at 1280 × 720, with the glow on, in a scratch copy of `main` at `eac064f4`. The sketch's code was never committed. It changed only `HudLook`: a switch between A, B and C, the marks, the strip, and the goal box.
