# W5 gate: requirement audit

**Auditor:** kravrevisor, 2026-12-02.

**Scope:** the W5 gate, at commit `e854ee2` on `main`.

- Every requirement that is `klar` in W5's section of `docs/krav/matris.md`: 25 of the 50.
- The three requirements of earlier waves that W5 set to `klar`: FX_R04.01, FX_R08.10 and FX_R08.14. With these, W5 set 28 requirements to `klar`, which is the count in the brief.
- FX_R11.07, .08, .17 and .24, which are `pågår` and gained tests after the last audit.
- FX_R07.01 and FX_R01.08.
- What the README, `docs/waves/W5/` and the ADRs claim.

This is an audit only. I changed no code, test, data file, requirement or status, and I committed nothing. The one file I wrote is this report.

## What I ran, read and looked at

### Ran (checked)

All runs were in a clone of my own, at `e854ee2`, in the session scratchpad (`kr-w5gate/repo`). I ran no Gradle task in the shared working tree.

- **`./gradlew quick`:** BUILD SUCCESSFUL in 34 s. `kravCheck: 409 requirements, 128 done, 204 cited by tests`.
- **`./gradlew kravGenerate`:** the matrix came out unchanged.
- **The requirement file.** I compared `krav.yaml` at `3d96608` (the W4 gate report) with `HEAD`. Only statuses changed: no text, priority or wave did. I listed, commit by commit, which status went to `klar` where.
- **Planted faults: 57 faults in 59 runs** (S1 and S2 ran twice), and six runs discarded.
  - Each run changed one line of production code. It then ran the suites named in the appendix, and restored the clone.
  - "Green" means every test in those suites passed. I checked in each log that the code compiled and the test tasks ran.
  - The six discarded runs: five plants that errorprone stopped from compiling, each planted again in a form that compiles, and S5, which was wrong and was replaced (appendix).
  - The full table is in the appendix.
- **One probe** (P1): a test class of my own, which printed what happened and asserted nothing. I removed it afterwards. It set up a race of four from the setup menu, once with four bots and once with four people.
- **The clone was clean** after the last run (`git status` empty). I removed one folder that fault L4 had left in the clone's `desktop/`.

### Read

- The texts of the 28 requirements, and of FX_R07.01, FX_R01.08, FX_R09.01.xx and FX_R10.08, in `krav.yaml`.
- Of the tests the matrix cites for the 28, those in these files. The rest (`CommandsTest`, `DocumentTest`, `UndoTest`, `CheckTest`, `MatchTest`, `CameraAndSceneTest`, `LabSessionTest`, the format tests of records and profiles) I judged by the faults and by the earlier audits' reading, not by reading them again:
  - `sim`: `EquipmentTest`, `LevelWorldTest`, `RaceTest`;
  - `client-core`: `GameSessionTest` (the parts cited), `GameViewTest` (the parts cited), `BestTimesTest`, `ProfilesTest`, `EditorDetailTest`, `EditorWindowTest`, `ShippedLevelsTest`;
  - `desktop`: `HomeDirectoryTest`;
  - `ai`: `GravityRolesTest`, `RaceBotTest`;
  - `format`: the FX_R07.01 and FX_R03.06 cases of `FormatsTest`;
  - `editor-core`: the ship-factor part of `AidsTest`.
- The code the faults went into. In `sim`: `Race`, `World`, `Pads`, `Ships`, `Duel`, `GravityPoints`. In `client-core`: `Radar`, `GameView`, `GameScene`, `AutoZoom`, `GameData`, `BestTimes`, `ProfileStore`, `EditorModel`, `EditorPointer`, `EditorCanvas`. In `editor-core`: `PhysicsAids`, `Checks`, `LevelDocument`. In `desktop`: `HomeDirectory`.
- The ADRs 0049, 0052–0061.
- `README.md`.
- The earlier W5 audits (`krav-editor-core.md`, `krav-editor-window.md`, `krav-editor-window-fixes.md`), and `docs/waves/W4/krav.md` and `grindrapport.md` for the faults to plant again.
- The W5 section of `docs/genomforandeplan.md`.

### Not checked

- `./gradlew check`: the render tests, `labb`, `soak` and `perf`. In particular, I did not run the render tests with faults C7b and C8 in place.
- The real window. No one drove the editor or a race with a mouse or keys.
- Anything only a person can judge: whether the radar's gate marks can be read, how the soft edge feels, and the W5 human check ("Bygg en spelbar bana på en kvart, utan hjälp").
- None of the 28 has a `manuell:` line, so there was no human check to examine.

## Verdicts on the 28 requirements set to `klar`

"Partly shown" on a `klar` requirement is a Brist. "Not shown" would be a Hinder; none of the 28 is.

| Requirement | Verdict | Evidence |
|---|---|---|
| FX_R02.12 Landed on a pad: refuelled, mended, swap equipment | **shown** | K1 caught (repair), L5 caught (swap). Refuelling is asserted to the scarce tank (`LevelWorldTest:301-320`). |
| FX_R03.05 Display shows mass and engine force over mass | **shown** | K8 caught ("Massa 12.3   Acceleration 179", `GameSessionTest:391-394`). The display reads `status.mass()` each frame (`GameView.java:694`), and that mass falls as rounds go (`EquipmentTest:118-125`). |
| FX_R03.06 Equipment and ammunition weigh | **shown** | K3 and K4 caught, in `sim` and through the menu. |
| FX_R03.07 Equipment chosen before the match, swapped on a pad | **shown** | Menu choice to the flown ship: `GameSessionTest:361-415`. Swap on a pad: L5 caught. |
| FX_R04.16 Drag 0 by default; per level and per zone; per second | **shown**, see N1 | L3b caught (level drag). The zone's drag carries the current (`LevelWorldTest:378-407`). The default of 0 is asserted only by a test tagged FX_R07.01 (S3). |
| FX_R07.03.03 Gravity point: no body; pulls or pushes; core, strength, range | **shown** | L1 caught. The core, the fall-off, the fade to the range, and nothing to hit are all asserted (`LevelWorldTest:256-286`). |
| FX_R07.03.08 Pad: fuel, repair, equipment, checkpoint; owner, services | **shown** | K1, K2, K5 and L5 caught. A pad without the equipment service does not swap (`EquipmentTest:178-186`). |
| FX_R07.03.10 Gate: a passage that counts; number, direction, **width** | **partly shown** | Number (order) and direction (L6b) are caught. **Width: S1 green** in every fast suite. Finding B2. |
| FX_R07.05 Edge: wall, wrap, or soft with a **growing** pull and a warning | **partly shown** | Wall, wrap across x, and the warning are asserted. **A constant pull passes: S2 green** in every fast suite. Wrapping in y is caught only by an FX_R01.08 test (S5b). Finding B3. |
| FX_R07.06 Wall material: bounce, friction, damage | **shown** | L2 caught. Bounce and friction are asserted against ice and rubber (`LevelWorldTest:201-213`). |
| FX_R07.08 Pads of a team or open to all | **shown** | K2 caught. |
| FX_R08.07 Least and largest zoom per level; a body too large: the camera as far as it may, the radar the rest | **shown**, see N1 | The closest view, the farthest view and the radar's planet to scale are asserted (`GameViewTest:1730-1817`). That the camera goes as far out as it may is caught only by `AutoZoomTest:137-156`, tagged FX_R08.02 (C6). |
| FX_R09.01.02 Race (**1–4**): numbered gates on time, or first to the finish | **partly shown** | Both kinds, alone and in twos, the menu, and the bot on every race level are shown; K11 caught. **No test runs three or four racers.** My probe P1 did, and it worked. Finding B5. |
| FX_R09.02 A level names its modes; only those are offered | **shown**, see N1 | The duel's offer is asserted whole (`GameSessionTest:611-633`). The race's offer is asserted only for its first entry. C9 (a duel level added last to the race list) is caught only by `StartTimeTest`, tagged FX_R19.04. The simulation refuses a race on a duel level (`RaceTest:318-324`). |
| FX_R09.03 **All modes** can have a time limit | **partly shown** | The one tagged test is a race (`RaceTest:98-157`). The duel's limit is tested under FX_R09.01.01 and FX_R09.10 (S4). Seven of the nine modes are not built yet. Finding B4. |
| FX_R09.05 Gates in order; a destroyed ship back at its last gate with a penalty; best time per level saved | **shown** | The order is asserted (`RaceTest:51-74`), and K7 caught (the penalty). The best time survives a restart (`BestTimesTest:70-88`). |
| FX_R11.02 New, open, save, save as; name, builder, description, modes, settings | **shown** | E01 (Ctrl+S does nothing) caught. The rest as the last audit found. |
| FX_R11.04 Every object placed, moved, turned, scaled, copied, deleted; one or several | **shown**, see N1 | E02–E06 caught. A zone tool that draws walls (E25) is caught only by `TextWalkTest` (FX_R16.09). The document places every kind, zones included (`CommandsTest`). |
| FX_R11.05 Undo and redo, at least 100 steps | **shown** | E07 caught (redo not forgotten after a new edit), and the control E08 (99 steps) caught. |
| FX_R11.09 Probe body with a chosen velocity; path with moving bodies | **shown** | E09 (velocity ignored) and E10 (let go at time 0) caught. |
| FX_R11.25 Escape speed, circular speed, turn of a pass at the cursor | **shown**, see N2 | E11 caught (the readings 300 e off the cursor). With the ship factor dropped from escape and circular speed (E26, E27) all tests stay green, because the tuning's factor is 1. |
| FX_R11.27 Warn when a body's path crosses a wall or another body's path | **shown** | E12b and E13b caught, in `CheckTest` and in the window. |
| FX_R13.04 Records per level and rule set; "Ändrade regler" for rules other than **the level's** standard | **partly shown** | Records per level and rule set: shown. K6 caught. The mark is shown for the reading "the **mode's** standard" (`BestTimes.java:102`), which `0057:24` itself leaves as a question for the customer. No answer is recorded. Finding B6. |
| FX_R18.14 Shipped levels from the program's package; own levels from a folder in the user's home; wherever it is started | **shown**, see N1 | K9 caught. The package: `HomeDirectoryTest:80-98`. That the folder lies under the user's home is caught only by a test tagged FX_R19.09 (L4). |
| FX_R19.10 A broken settings, profile or save file is set aside and replaced by defaults, with a message | **shown**, see N3 | K10 caught. Records and profiles: `BestTimesTest:125-140`, `ProfilesTest:169-178`. |
| FX_R04.01 (W1) Fixed step 120/s, frame-rate independent, at most 8 per frame, drawn ahead between steps | **shown** | W4's R02, R03 and R04 planted again (C1, C2, C3): **caught now**. Also caught: a turning ship not drawn turned further (C5). R01 and the session's tests stand as W4 found them. |
| FX_R08.10 (W2) Ring and arrow below 12 px; never drawn below 6 px | **shown** | W4's W01b planted again (C4): **caught now**, by `theRingsArrowPointsUpAtAShipPointingUp`. |
| FX_R08.14 (W4) Radar with bodies, walls, ships **and goals**; arrows to the **nearest goal** and the nearest enemy | **partly shown** | Bodies, walls, ships and the arrow toward the enemy are shown. **The gates on the radar removed (C7b): green. The arrow toward the next gate pointing away from it (C8): green.** Finding B1. |

**Shown: 22. Partly shown: 6** (FX_R07.03.10, FX_R07.05, FX_R08.14, FX_R09.01.02, FX_R09.03, FX_R13.04). **Not shown: 0.**

## The four editor requirements that gained tests (`pågår`)

| Requirement | Verdict | Evidence |
|---|---|---|
| FX_R11.07 Gravity field over the level; reach per source; the line where the pull equals the Fighter's acceleration | **shown whole** (logic) | Faults caught: E14 (arrows reversed), E15 (no reach circle), E16 (boundary at twice its size). AidsTest now varies the ship factor for the field and the boundary (`AidsTest:119-127`). |
| FX_R11.08 Fixed orbits of planets and moons drawn; a time slider shows where the bodies are | **shown whole** (logic) | E17 (circle round the body, not its centre) and E18 (fixed orbit's centre 300 e off) caught. Bodies are asserted at 10 s and 20 s. The slider widget only calls `editor.time` (`EditorScreen.java:162`, read; not run by a test). |
| FX_R11.17 Free pan and zoom; overview map; keys for the common tools | **shown whole** (logic) | E19 (drag pan), E20 (no walls on the map) and E21 (frame of the whole level) caught. Every tool's key is asserted. Zooming *about the mouse* is not tested (E22 green), but the text does not ask for it (N4). |
| FX_R11.24 Object list with search by name; go to the object | **shown whole** (logic) | E23 (going to an object sets x only) caught. Search is in `ObjectListTest`. |

All four meet the standard by which FX_R11.02, .04, .09 and .25 were set `klar`. In each, what is not run by a test is the `client-gdx` adapter (`EditorScreen`). The last audit's gaps (N1, N3, N4, N8) are now each caught.

## FX_R07.01 and FX_R01.08 (`pågår`)

### FX_R07.01

The text: a level states its size, edge, global gravity, global drag, fuel, allowed modes and the role of gravity.

- **The two tests tagged FX_R07.01** show five of the seven:
  - edge, drag, fuel, modes and gravity role are read and defaulted (`FormatsTest:141-158`);
  - each is refused when wrong (`FormatsTest:161-189`).
- **Size and global gravity** are shown by older tests under other tags:
  - read: `FormatsTest:86-105`, tagged FX_R11.14;
  - refused: `:228-234` (FX_R04.10, FX_R19.05) and `:270` (missing width).
- **So the whole text is shown across the tests,** but not by the tests that cite it. Tagging those two older cases with FX_R07.01 would close it.
- **The reasons `0052:33` gave for keeping it `pågår` are met:** the soft edge's warning, the camera's limits and the modes offered.

### FX_R01.08

The text: each level gives gravity a stated role, named in the level's description. **Not shown whole**, on two points.

- **Described: yes for the ten levels the game offers.** Each description names its role (`ShippedLevelsTest:58-87`), and the setup shows it (`GameSessionTest:837`).
- **The flight lab's level is not covered.** `assets/levels/flyglabb.json` has `"gravityRole": "resource"`, but its description names no role ("Flyglabbet: en landbar planet, …"). It is not in `GameData.LEVELS`, so `ShippedLevelsTest` does not read it. It is among the shipped levels the editor opens. Whether it counts as "varje bana" is for the customer.
- **Built for its role: seven of ten are tested in play** (`GravityRolesTest`): Gruvan, Bastionerna, Snålskjutsen, Runt planeten, Kanalen, Brunnen and Solvinden. Runt planeten's sling, which `banor.md` B3 questioned, is now tested.
- **Not tested in play:** Tvillingarna (sling), Grottan (obstacle) and Månringen (sling).
- **What would close it:**
  - a role in the lab level's description, or a decision that it is not a "bana";
  - either play tests for the three duel levels, or a decision that the description alone is the requirement.

## Findings

### Hinder

None.

### Brist

#### B1. FX_R08.14: the goals on the radar and the arrow toward the goal are untested.

**What:** two faults pass every `client-core` test.

- **C7b:** `Radar.java:216` skips every gate, so the radar shows no goal. Green.
- **C8:** `Radar.java:71-72` mirrors the next gate's position about the camera, so the arrow sits on the opposite edge and points away from the gate. Green.

**Where:** the tests that cite the goal do not check it.

- `GameSessionTest:702-712` and `GamePaneProbe.arrowToTheNextGate` (`GameSessionTest:815-823`) only look for a white triangle in the overlay. Their messages say "an arrow toward gate 1".
- No test looks for the gates' marks on the radar.
- The code does both things (read): `Radar.java:66-78` and `:215-225`. So does `0056:29`.

**Why it matters:**

- The goal is the half of FX_R08.14 that W4 left open for W5 (`docs/waves/W4/grindrapport.md:41`). Setting it `klar` rests on that half.
- The image reviewer notes that no image shows it either (`docs/waves/W5/bilder-lab-screen.md:69`).
- FX_R10.08 (W7) asks for mission goals on the radar, but not for an arrow toward them. With FX_R08.14 `klar`, nothing obliges W7 to point to a mission's goal.

**What would settle it:**

- An assertion that the next gate's mark lies on the radar where the gate is, larger than the others.
- An assertion that the arrow's tip lies on the line from the pane's middle toward the gate.
- A word in the gate report on how W7's goals will be held to the arrow.

#### B2. FX_R07.03.10: a gate's width has no effect on any test.

**What:** S1 makes every gate a billion e wide (`Race.java:93-94`). It is green in `sim`, `ai`, `client-core`, `lab`, `editor-core` and `desktop`.

**Where:** every gate in `RaceTest` lies on the ship's straight path, 200 e wide (`RaceTest:61-63, 84-85, 126-127, 166-167, 230-231, 269-270, 308-309`).

**Why it matters:** width is one of the three properties the text names. A ship that passes beside a gate would count it, and the tests would not notice.

**What would settle it:** one case where a ship passes just outside the gate's half-width, which does not count, and one just inside, which does.

#### B3. FX_R07.05: the soft edge's pull is not shown to grow.

**What:** S2 makes the pull beyond a soft edge constant: 100 e/s² at any depth (`World.java:436`). It is green in every fast suite.

**Where:** `LevelWorldTest:114-131` asserts only that the ship comes back before it is 2,000 e out. A pull that does not grow does that too.

**Why it matters:**

- "En växande kraft" is the point of a soft edge: a gentle nudge near the line and a strong one far out. With a fixed pull a fast ship goes far out, and a slow one is thrown back hard.
- The requirement is otherwise shown: the wall, the wrap across x, and the warning (`GameViewTest:2095-2111`).
- Wrapping in y is caught only by `GravityRolesTest.inTheWell…` (FX_R01.08); see N1.

**What would settle it:** assert that the pull at twice the depth is twice as strong, or measure the pull at two depths through `gravityAt` if it shows there.

#### B4. FX_R09.03: "all modes" is shown for the race alone.

**What:** the only test tagged FX_R09.03 is a race (`RaceTest:98-157`).

- The duel's time limit is tested under FX_R09.01.01 and FX_R09.10 (`RespawnTest:191-236`). S4 (`Duel.java:46`) is caught by that test alone.
- Seven of the nine modes do not exist yet: Vågor (W6), Uppdrag (W7), and Strid, Erövra flaggan, Samlarkamp, Boll and Håll zonen (W8). See `krav.yaml:1023-1062`.

**Why it matters:** "Alla lägen ska kunna ha tidsgräns" cannot be shown before the modes exist. With FX_R09.03 `klar`, no open requirement obliges W6–W8 to give their modes a time limit.

**What would settle it:**

- Tag `RespawnTest.whenTheTimeIsUp…` with FX_R09.03.
- Then either set FX_R09.03 back to `pågår` until W8, or ask the customer whether it may be closed for the modes that exist. Record the answer as `docs/adr/0009` requires.

#### B5. FX_R09.01.02: no test runs a race of three or four.

**What:** every race in the tests has one or two racers:

- `RaceTest`;
- `GameSessionTest:418-445, 679-713, 716-745`;
- `RaceBotTest`.

The text says "(1–4)".

**What my probe P1 showed (checked):**

- **Four bots,** from the setup menu, on Runt planeten. All four finished (35.8–36.7 s). The results said "Spelare 2 vann loppet på 35.8 s" and listed four rows.
- **Four people.** The race started with four ships and one shared pane. The display read "Port 1 av 5".
- So the logic works for four. The tests do not show it.

**Why it matters:**

- A seat count is part of the text, as "2–4" is for the duel, and the duel is tested with four (`GameViewTest:1491`).
- What only four racers meet is not tested: four start points on every race level, four rows of results, and the panes when four people race.

**What would settle it:** one test of a race of four from the menu, played to its results.

#### B6. FX_R13.04: "the level's standard" is read as "the mode's standard", and the customer has not answered.

**What:** a record is marked "Ändrade regler" when the rule set is not the standard of the mode played (`BestTimes.java:102`; `0057:17`). A level names no rule set of its own.

**Where:**

- `0057:24`: "Whether 'the level's standard' may differ from the mode's is a question for the customer."
- The requirements audit of 2026-12-01 found the same conflict with FX_R09.10 (`docs/krav/audit-2026-12-01.md:112`).
- I found no answer recorded.

**Why it matters:**

- The test (K6 caught) shows the builder's reading, not the text.
- The same kind of open question keeps FX_R11.03 ("val av material") and FX_R11.06 `pågår`. FX_R13.04 is judged by a looser standard.

**What would settle it:** the customer's answer, recorded as `docs/adr/0009` requires. Until then, `pågår`.

### Notering

#### N1. Parts of six requirements are shown by tests tagged with other requirements.

Each is shown in substance. The matrix would not tell a reader where the evidence is, and a change to the other test could take it away unseen.

| Requirement | Part | Caught only by |
|---|---|---|
| FX_R04.16 | the default of 0 (S3) | `FormatsTest` (FX_R07.01, FX_R11.14) |
| FX_R07.05 | wrapping in y (S5b) | `GravityRolesTest.inTheWell…` (FX_R01.08) |
| FX_R08.07 | the camera as far out as it may (C6) | `AutoZoomTest:137-156` (FX_R08.02) |
| FX_R09.02 | the race's list holds race levels only (C9) | `StartTimeTest` (FX_R19.04) |
| FX_R11.04 | the zone tool makes zones (E25) | `TextWalkTest` (FX_R16.09), because the zone's words go unseen |
| FX_R18.14 | own files under the user's home (L4) | `HomeDirectoryTest:21-40` (FX_R19.09) |

**What would settle it:** tag those tests with the requirement they also show, or add an assertion to a test that already cites it. For FX_R09.02, compare the whole race list with the race levels, as `GameSessionTest:632` does for the duel.

#### N2. FX_R11.25: the ship factor is not exercised in the cursor readings.

- E26 drops the factor from the escape speed (`PhysicsAids.java:214`), and E27 from the circular speed (`:234`). Both are green.
- `tuning.json:9` has `"gravity.shipFactor" : 1`.
- The field and the engine boundary now vary the factor (`AidsTest:119-127`). The readings do not.

#### N3. FX_R19.10: "sparfil" when progress comes.

- Settings, profiles and records are each set aside with a message, and each is tested.
- Progress in missions comes in W7 (`0061:24`). If "sparfil" includes the progress file, W7 must set a broken one aside with no open requirement asking for it.
- B1 and B4 have the same shape: a requirement that covers things a later wave adds, closed early.

#### N4. Zooming about the mouse is claimed but not tested.

- `0058:124` says "The wheel zooms about the mouse".
- The test puts the mouse at the canvas's middle before it turns the wheel (`EditorWindowTest:205-206`), so a zoom about the middle passes (E22).
- FX_R11.17 does not ask for it, so this is a claim in the ADR, not a gap in the requirement.

#### N5. ADR lines that are out of date.

- **`0052:37`** says the radar's part of FX_R08.07 "is not done". It was done in `13e3818`, which added no addendum.
- **`0058:81`** says "FX_R11.05 is in progress, not done". It is `klar` since `dd2c871`. Lines 131 and 145 leave statuses to the audit, but line 81 still reads as current.
- **`0049:18`** says goals come "with the missions (W5)". The missions are W7; the goals that came in W5 are the race's gates.

#### N6. The README makes no W5 claim, and it needs a W5 update at the gate.

- "Det här fungerar" has rows for W0–W3 only (`README.md:7-37`). Nothing in it claims W4 or W5 work, so there is nothing to strike.
- "Struktur" (`README.md:76-94`) does not list `editor-core`.
- Gate step 5 asks for the section to be brought up to date.

#### N7. The gate's step 2 is far from met.

21 of W5's Ska requirements are `pågår`:

- FX_R01.05, FX_R03.09, FX_R03.15;
- FX_R07.01, .02, .03.09, .04;
- FX_R09.11;
- FX_R11.01, .03, .06, .07, .08, .12, .15, .17, .24, .26;
- FX_R13.09, FX_R16.09, FX_R19.09.

By this audit, FX_R11.07, .08, .17 and .24 could be set `klar`, and FX_R07.01 could after tagging.

## Documents

- **`README.md`:** no claim beyond the evidence; see N6.
- **The ADRs:**
  - `0056:29` describes the radar's gate marks and the arrow toward the next gate. That is true in the code (read) but untested (B1).
  - `0057` states openly the question B6 rests on.
  - `0058:144` ("More tests") matches what the faults show. Going to an object now puts it in the middle both across and up (E23 caught); the probe is let go at the time shown (E10 caught); each place tool places its own kind (E06 caught). My earlier Notering 1 in `krav-editor-window-fixes.md` is settled.
  - The stale lines are in N5.
- **`docs/waves/W5/`:** these are reviewers' reports. Only one line touches a status I judged: `bilder-lab-screen.md:69` says no image shows the arrows toward gates. That agrees with B1. W5 has no gate report yet.
- **Test messages that say more than their assertions:**
  - "an arrow toward gate 1" (`GameSessionTest:712, 778`) is checked only as a white triangle (B1).
  - "zoomed in about the mouse" (`EditorWindowTest:208`) is checked with the mouse at the middle (N4).

## Summary

| Severity | Count | Findings |
|---|---|---|
| Hinder | 0 | none |
| Brist | 6 | B1 FX_R08.14, B2 FX_R07.03.10, B3 FX_R07.05, B4 FX_R09.03, B5 FX_R09.01.02, B6 FX_R13.04 |
| Notering | 7 | N1–N7 |

Of the 28 requirements W5 set to `klar`, 22 are shown whole by their tests. Six are partly shown, and should go back to `pågår` until each Brist is closed. B4 and B6 also need the customer's word.

## Appendix: the planted faults

Suites: **s** = `:sim:test`, **a** = `:ai:test`, **c** = `:client-core:test`, **e** = `:editor-core:test`, **f** = `:format:test`, **d** = `:desktop:test`, **l** = `:lab:test`.

### Simulation and format

| Id | Change | Requirement | Suites | Result |
|---|---|---|---|---|
| S1 | Gate width ignored (`Race.java:93-94`) | FX_R07.03.10 | s a; then s a c l e d | **green** |
| S2 | Soft edge pull constant (`World.java:436`) | FX_R07.05 | s; then s a c l e d | **green** |
| S3 | An old level gets drag 0.05 (`LevelV4ToV5.java:53`) | FX_R04.16 | f s e | caught by 3 `FormatsTest` cases (FX_R07.01, FX_R11.14) only |
| S4 | The duel's time limit ignored (`Duel.java:46`) | FX_R09.03 | s | caught by `RespawnTest.whenTheTimeIsUp…` (FX_R09.01.01) only |
| S5b | Ships do not wrap in y (`World.java:444`) | FX_R07.05 | s a | caught by `GravityRolesTest.inTheWell…` (FX_R01.08) only |
| K1 | Pad repair off (`World.java:331`) | FX_R02.12, FX_R07.03.08 | s | caught |
| K2 | A pad serves every team (`Pads.java:68`) | FX_R07.08 | s | caught |
| K3 | Equipment weighs nothing (`Ships.java:210`) | FX_R03.06 | s c | caught (`EquipmentTest`, `GameSessionTest`) |
| K4 | Rounds weigh nothing (`Ships.java:212`) | FX_R03.06 | s c | caught |
| K5 | Checkpoint off (`World.java:341`) | FX_R07.03.08 | s | caught |
| K7 | No penalty for a destroyed racer (`Race.java:83`) | FX_R09.05 | s | caught |
| K11 | First to the finish does not end the race (`Race.java:170`) | FX_R09.01.02 | s | caught |
| L1 | A gravity point's push becomes a pull (`GravityPoints.java:30`) | FX_R07.03.03 | s | caught |
| L2 | Wall damage factor ignored (`World.java:493`) | FX_R07.06 | s | caught |
| L3b | Level drag ignored (`World.java:162`) | FX_R04.16 | s | caught |
| L5 | A pad's swap keeps the equipment (`World.java:381`) | FX_R03.07, FX_R02.12 | s | caught |
| L6b | Gate direction ignored (`Race.java:109`) | FX_R07.03.10 | s | caught (control) |

### The game's client and desktop

| Id | Change | Requirement | Suites | Result |
|---|---|---|---|---|
| C1 | W4's R02: shared centre's y not ahead (`GameView.java:449`) | FX_R04.01 | c | **caught now** |
| C2 | W4's R03: ship's y not ahead (`GameScene.java:162`) | FX_R04.01 | c | **caught now** |
| C3 | W4's R04: shot's y not ahead (`GameScene.java:71`) | FX_R04.01 | c | **caught now** |
| C4 | W4's W01b: ring arrow's y ignores the heading (`GameScene.java:174, 176`) | FX_R08.10 | c | **caught now** |
| C5 | A turning ship not drawn turned further (`GameScene.java:158`) | FX_R04.01 | c | caught |
| C6 | A view that does not fit falls back to the closest (`AutoZoom.java:148`) | FX_R08.07 | c | caught by `AutoZoomTest` (FX_R08.02) only |
| C7b | No gates on the radar (`Radar.java:216`) | FX_R08.14 | c | **green** |
| C8 | The arrow to the next gate points away (`Radar.java:71-72`) | FX_R08.14 | c | **green** |
| C9 | The race's list gets a duel level last (`GameData.java:224-231`) | FX_R09.02 | c | caught by `StartTimeTest` (FX_R19.04) only |
| K6 | "Ändrade regler" never set (`BestTimes.java:102`) | FX_R13.04 | c | caught |
| K8 | The display shows a fixed mass (`GameView.java:694`) | FX_R03.05 | c | caught |
| K9 | Own levels not listed (`GameFlow.java:952`) | FX_R18.14 | c | caught |
| K10 | A broken settings file not set aside (`SettingsStore.java:46`) | FX_R19.10 | c | caught |
| L4 | Own files under the working directory (`HomeDirectory.java:31`) | FX_R18.14 | d | caught by `HomeDirectoryTest` (FX_R19.09) only |

### The editor

| Id | Change | Requirement | Suites | Result |
|---|---|---|---|---|
| E01 | Ctrl+S does nothing (`EditorModel.java:881`) | FX_R11.02 | c | caught |
| E02, E03 | Turn and scale act on the first object only (`EditorPointer.java:185, 190`) | FX_R11.04 | c | caught |
| E04, E05 | Copy and delete act on the first object only (`EditorModel.java:799, 350`) | FX_R11.04 | c | caught |
| E06 | The pad tool places a gate (`EditorPointer.java:227`) | FX_R11.04 | c | caught |
| E25 | The zone tool draws a wall (`EditorPointer.java:259`) | FX_R11.04 | c | caught by `TextWalkTest` (FX_R16.09) only |
| E07 | A new edit keeps what was undone (`LevelDocument.java:196`) | FX_R11.05 | e c | caught |
| E08 | 99 steps of undo (`LevelDocument.java:32`) | FX_R11.05 | e c | caught (control) |
| E09 | The probe ignores the dragged velocity (`EditorCanvas.java:230-231`) | FX_R11.09 | c | caught |
| E10 | The probe is let go at time 0 (`EditorCanvas.java:227`) | FX_R11.09 | c | caught |
| E11 | The readings 300 e right of the cursor (`EditorModel.java:1138`) | FX_R11.25 | c | caught |
| E26 | Escape speed without the ship factor (`PhysicsAids.java:214`) | FX_R11.25 | e c | **green** |
| E27 | Circular speed without the ship factor (`PhysicsAids.java:234`) | FX_R11.25 | e c | **green** |
| E12b | No warning for crossing another body's path (`Checks.java:251`) | FX_R11.27 | e c | caught |
| E13b | No warning for crossing a wall (`Checks.java:227`) | FX_R11.27 | e c | caught |
| E14 | The field's arrows reversed (`EditorCanvas.java:182-183`) | FX_R11.07 | c | caught |
| E15 | No reach circle (`EditorCanvas.java:193`) | FX_R11.07 | c | caught |
| E16 | Engine boundary at twice its size (`EditorCanvas.java:197`) | FX_R11.07 | c | caught |
| E17 | Orbit circle round the body, not its centre (`EditorCanvas.java:78-79`) | FX_R11.08 | c | caught |
| E18 | Fixed orbit's centre 300 e off (`PhysicsAids.java:157`) | FX_R11.08 | e c | caught |
| E19 | A drag with the other button does not pan (`EditorPointer.java:148-149`) | FX_R11.17 | c | caught |
| E20 | No walls on the overview map (`EditorCanvas.java:364`) | FX_R11.17 | c | caught |
| E21 | The map's frame is the whole level (`EditorCanvas.java:395-398`) | FX_R11.17 | c | caught |
| E22 | The wheel zooms about the middle (`EditorModel.java:512-513`) | FX_R11.17 | c | **green** (N4) |
| E23 | Going to an object sets x only (`EditorModel.java:605`) | FX_R11.24 | c | caught |

### Not run, or replaced

- **C7, E12, E13, L3 and L6** did not compile in their first form, because errorprone stopped them. C7b, E12b, E13b, L3b and L6b are the same faults in a form that compiles.
- **S5** was wrong: it wrapped at 10¹² e, which sends a negative y far up. It was replaced by S5b.
- **E24** was not run: its text occurs twice in the file. E23 covers the same fault.
