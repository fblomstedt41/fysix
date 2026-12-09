# 0086 Missions for several players, and atmospheres

**Status:** in force. 2026-12-09. Wave W8, part E. Changes `format.api` (level format 8 gets a body's atmosphere), `sim.api` (missions for one to four players, the view of a body's air), `editorcore.api` (the editor's default atmosphere) and the recording's setup line of a mission. Written in English at the customer's request. Part C (the mother ship, `0084`) is built at the same time on its own branch; both add to level format 8, which is W8's and not frozen, and both touch the mission scripts' tests, so a merge is expected there.

## Context

Part E brings two requirements of W8 (`docs/genomforandeplan.md`, W8) and looks at a third:

- **FX_R09.12** (Bör): "Uppdrag ska kunna spelas av 2–4 spelare tillsammans", with what remained of **FX_R09.01.03** (Ska, in progress since W7: "Läget Uppdrag ska finnas (1, senare 2–4 tillsammans)").
- **FX_R04.30** (Bör): "Kroppar ska kunna ha en atmosfär: ett skal med motstånd som bromsar."
- **FX_R06.12** (Kan): "Ett läge där alla bara har laser och en träff förstör skeppet", only if cheap.

W7's freeze (`0079`) said what FX_R09.12 touches: the one-player rule and the check's refusal of more; the players' slots stay first; a slot word for each player in a mission's setup line is an addition to the recording; and whether `MissionStatus.held`, `fuel` and `damage` become the players' together or each player's is W8's own decision. Samlaren's "atmosphere" (a zone that hurts, `kristallringen.json`) is left as it is.

## Decisions

### Missions for two to four players (FX_R09.12, FX_R09.01.03)

**Who plays.** A mission is flown by one to four players together. Their slots come first, in seat order, each at its own start point (slot *i* at start point *i*, as before); they share one team, the first player's; the computer's slots follow as `0079` froze them. Each player flies what the mission starts the players with: the same class, equipment, rounds and lives.

**How many a mission takes.** Every mission takes as many players as its level has start points, at most four. The mission does not say it in its own file: that would have been mission format 2, and the number of start points is already the level's answer to "how many ships can start here" (FX_R07.09 checks each). So **the check refuses** a mission's match of no player or more than four ("a mission is flown by one to four players together"), more players than the level has start points (the level's own check, as for every mode), a player on another team than the first ("the players of a mission share one team"), and a player who does not fly what the mission starts the players with (`pilots[i]: …`). Of the eleven shipped missions, Samlaren's level, Kristallringen, now has four start points in its base; the others keep their one and are for one player. Which of them should take more is a question below.

**"The player" in a goal, trigger, condition or action means any of the players** (the players together), decided so because the players are on one team against the mission, and a mission written for one must stay playable and winnable by several without a word changed:

- **Reach, Hold, Collect, Aerobatics:** reached when any player meets it. Hold counts the seconds some player was in the zone (a step with two there counts once). Aerobatics: each part may be flown by any player, but a lap and a sling are each one player's (a lap is not two halves by two ships).
- **Collect** counts the pickups the players hold together (`MissionStatus.held` is theirs together); **a pickup is brought home by the player who holds it**, being in the base: a ship cannot bring home what another carries.
- **Survive:** while any player is in the match. **Protect, Destroy, Deliver:** as before; a cargo let go by any player is delivered.
- **Unseen:** a guard that sees any player has seen the players.
- **Triggers:** the zone, speed, pickup, landed, player destroyed, delivered and hull triggers of "the player" are set off by any player. A zone trigger of the player sees the players as one: "enter" when the first goes in, "leave" when the last comes out. The hull of the player is the weakest hull of the players in play.
- **Conditions:** "has" holds when any player holds the pickup or tows the cargo.
- **Actions:** a pickup given goes to the first player still in the match; a checkpoint is every player's place to come back at.

**Lives and the end.** Each player has its own lives, as in Vågor. The mission is lost when a required goal fails, when an event ends it lost, or when **no player is left** (every player out of lives); a player out of lives watches the others go on. It is won as before; `MatchOver` names the players' team.

**The status fields and the stars.** `MissionStatus` keeps its shape; it is the players' together: one clock (`seconds`), one set of goals, counters, flags and timers; `held` the pickups the players hold or brought home; **`fuel` the sum of the fuel the players burnt, `damage` the sum of the damage their ships took**. A star's limit on time is the mission's time; **its limits on fuel and damage are the mission's times the number of players.** Decided so because a sum is what the team spent, and the limit grows with the team so that each player has, on average, the budget the mission gives one: two players who each burn what one would are held to the same star. With one player every sum and limit is what it was. The setup's star limits and the results' "next star" show the limits as they apply, times the players.

**Progress** of a mission flown together is the first seat's, whose campaign the setup shows (`0070`), as before.

**The setup.** The mode Mission gets a row **"Spelare" / "Players"** after the difficulty: how many of the seats that play fly the mission together, from one to the most the mission takes; it cannot be changed for a mission of one start point. With more than one, a seat that does not play may be chosen on its row while fewer play than the row asks. Each seat flies with its own keys (`InputMapper`, the seat's), a person or a bot (a bot seat flies the racing bot, as in W7). The screen is shared while the ships are near each other and split when they part, as in every match of several people (FX_R08.12); each person has a block of the display. The row's default is one, so a mission started as before is played exactly as before.

**The recording.** A mission's setup line is W7's, `mission <path> <rules> <difficulty> <slot>`, with **one slot word more for each player after the first**, each `lives:ABILITY:rounds:who`. A line of one slot is read as before. The playback refuses a line of more than four slots, and one whose players the mission's level cannot take, with a `ReplayException`.

**What is in the state sum.** Nothing new for a mission of one player: each player's lap and sling under way and each player's fuel are summed in slot order, the first player's first, which for one player is the order and the values W7 summed; who holds each pickup is summed only when there are two players or more. **No reference sum moved** (below).

### Atmospheres (FX_R04.30)

**The format.** `BodyDef` gets `atmosphere`, last: an `AtmosphereDef(height, drag)` or null for a body without air. `height` is how far the shell reaches above the surface, in e (positive; the shell's top not beyond 100 000 e from the centre); `drag` is how hard the air slows, per second (above 0, at most 10, as a zone's drag). The field is in level format 8 (W8's, not frozen): `LevelV7ToV8` gives every body of a version 7 file `atmosphere: null` and refuses a version 7 file that names it; every version 8 file names it, null or not. `BodyDef` keeps its constructors of nine and ten fields.

**The simulation.** Inside the shell, from the surface to its top, a ship that flies (not one landed), a shot, and a loose object that is not anchored (a stone, a container, a mine, a cargo, a flag, a ball, a crystal) keeps `e^(-drag·Δt)` of its velocity against the body each step. **The air goes round with its body:** what moves with the body is not slowed, and what stands still in the shell of a moving body is carried along. The drag is the same at every height of the shell (decided for a shell a player can learn and the lab can measure; thinning with height is a question below). It acts after the level's drag and a zone's, in the same place of the step; the predicted path follows it as the step does (`PredictedPath`). A body's air is no state: nothing is added to the state sum, and a level without air steps as before, bit for bit, since the step looks for air only when a body has some. A turret's lead does not reckon with air, as it does not with a zone's drag.

**The view.** `BodyState` gets `atmosphereReach` (the shell's top from the centre) and `atmosphereDrag`, 0 for none, and `atmosphere()`; it keeps its ten-field constructor.

**Shown in the world** as a faint shell: a pale disc to the shell's top, filled at 7 % and edged at 22 %, under the body, so the stars shine through the air and the body hides the shell's middle. The editor draws it the same way.

**The editor.** A body's fields get "Atmosfär" (a flag that gives the body the defaults' shell or takes it away), "Atmosfärens höjd" and "Luftmotstånd", in both languages; a body scaled has its shell's height scaled and its drag kept; the editor's check names a wrong height or drag as the format does. `data/editor/defaults.json` holds the shell a body is given (its moon: 40 e, 0.6 per second; `EditorDefaults.atmosphere()`).

**The lab** has a fifteenth scene, `atmosfar` (below).

### FX_R06.12, the laser and one hit: not built

Part A judged that it needs a field of the rule set, so rule format 2 with a migration and a version 1 sample. Looked at again, it is not cheap: besides the format, a ship's weapons would have to be set by the rule set over its class's mounts (the class, the pickups and the equipment pads all assume a class's own weapons), one hit would need a path of its own through the damage, a third shipped rule set would join every list of rule sets the game, the editor's check and the tests walk (each shipped level and mission is judged under every rule set), and the bots would have to be taught a laser-only match. It stays `planerad`. A cheaper form is a question below.

## Format changes

- **Level format 8:** `BodyDef.atmosphere` (`AtmosphereDef(height, drag)` or null). Samples: `format/src/test/resources/levels/v8/everything.json` has a body with air, `minimal.json` and every version 8 file the game ships name `atmosphere: null`; the version 7 samples are unchanged and read with no air. `JsonCodec` allows null for this field (as for `star`).
- **Kristallringen** (`assets/levels/kristallringen.json`) has four start points, three added in its base beside the first.
- **The recording's setup line of a mission:** a slot word for each player; recording format 2 keeps its version (an addition, as `0079` foresaw).
- No other format changes. The mission, campaign and progress formats are unchanged.
