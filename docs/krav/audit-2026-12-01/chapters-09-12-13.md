# Chapters FX_R09, R12, R13

Audited at commit `c8a08f5` in a private clone (`scratchpad/audit/clone-5`). 2026-12-01. Method: `.claude/agents/kravrevisor.md`, with the report location and `quick` left out as instructed.

**Summary.** These chapters hold 51 requirements: 11 `klar`, 1 `pågår` and 39 `planerad`. None is `struken`.

- Of the 11 `klar` requirements, **8 are shown, 3 are partly shown and none is not shown**. The partly shown ones are FX_R09.04, FX_R09.10 and FX_R13.01.
- **0 blockers, 4 flaws, 9 notes.**
- I planted 15 faults, one at a time, and restored the clone after each. Tests caught 6 of them. Of the 9 that passed, 5 break a `klar` requirement in normal play.
- No requirement in these chapters rests on a human check (`manuell:`), and no "godkänt av" line covers any of them.

How I ran things (checked): one Gradle test task per fault, `./gradlew :<module>:test --console=plain`, judged from the console (`FAILED`, `BUILD SUCCESSFUL`, test names). For each run I confirmed that the test task actually executed (fresh result files, or a `> Task :x:test` line that was not UP-TO-DATE). I did not run an untouched baseline on its own. But every run with an uncaught fault passed the whole module (`client-core` 113 tests, `session` 27, `ai` 12). In the one `sim` run (157 tests), only the expected test failed. So these modules are green at `c8a08f5` as far as these runs show.

## Requirements

Faults are written as `file:line: change → result`. All paths are under the module's `src/main/java/net/force2dev/fysix2/…`.

| ID | Prio | Wave | Status | Verdict | Evidence |
|---|---|---|---|---|---|
| FX_R09.01 | Ska | W8 | planerad | partly built | Duell (W3) and Sandbox (W2, in the flight lab) exist; no other mode. The text's "i de milstolpar som anges" points at a table that has no milestone column (note 11). |
| FX_R09.01.01 | Ska | W3 | klar | **shown** | Tests: `DuelLevelsTest.everyDuelLevelCanBePlayedByTwoToFourUnderBothRuleSets` (2–4 players on every level under both rule sets); `RespawnTest` ×5 (lives, last one wins, draw, three players, the lab never ends); `GameSessionTest.theMenusLead…` (a local duel through the menus). **F1** `clientcore/internal/DuelSetup.java:77`: `players().size() >= 2` → `>= 1`, so a one-player duel can start → **not caught** (`:client-core:test` green). The lower bound of "2–4" is not tested; note 5. The previous auditor's P14 (ends when the first team is out) is caught by `withThreePlayersTheDuelGoesOnUntilOnlyOneIsLeft` (read, not re-run). |
| FX_R09.01.02 | Ska | W5 | planerad | not started | No gates, race mode or race levels. |
| FX_R09.01.03 | Ska | W7 | planerad | not started | |
| FX_R09.01.04 | Ska | W6 | planerad | not started | |
| FX_R09.01.05 | Ska | W8 | planerad | not started | The simulation already has teams (`Pilot` team, `friendlyFire` in the rule set, `Duel` counts teams); there is no mode and no points. |
| FX_R09.01.06 | Ska | W8 | planerad | not started | |
| FX_R09.01.07 | Ska | W8 | planerad | not started | |
| FX_R09.01.08 | Ska | W8 | planerad | not started | |
| FX_R09.01.09 | Ska | W8 | planerad | not started | |
| FX_R09.02 | Ska | W5 | planerad | not started | `LevelDef` has no list of modes; the duel levels are a fixed list in `clientcore/internal/GameData.java:26-27`. |
| FX_R09.03 | Ska | W5 | planerad | partly built | `RuleSet.timeLimit`, and `sim/internal/Duel.java:46-47` ends a duel at the time limit (tested in `RespawnTest` and `GameSessionTest.theRuleSetChosenInTheSetupIsTheMatchsRuleSet`). Only Duel exists, and the limit can't be set in the menus. |
| FX_R09.04 | Ska | W3 | klar | **partly shown** | Tests: `GameSessionTest.theLivesSetPerPlayerAreTheLivesInTheMatch` (players 1 and 2: 1 and 3 lives), `choosingARuleSetGivesEveryPlayerItsLivesAndAHandicapIsSetAfter` (`DuelSetup` rows only), `RespawnTest.livesCanDifferAsAHandicap…`. **F2** `clientcore/internal/GameMatch.java:52`: `setup.lives[player]` → `setup.lives[slot]` → **not caught** (`:client-core:test` green). With seats 1 and 3 taken and seat 2 empty, player 3 would get seat 2's lives, not the handicap set for player 3. Every test seats players 1 and 2, where slot and player are the same. Flaw 3. |
| FX_R09.05 | Ska | W5 | planerad | not started | |
| FX_R09.06 | Bör | W9 | planerad | not started | |
| FX_R09.07 | Ska | W8 | planerad | not started | |
| FX_R09.08 | Ska | W8 | planerad | not started | Loose objects with mass exist (sandbox), but no flag, crystal or ball, and nothing carried. Ships do not push loose objects until W4 (`docs/adr/0023`, `omfang.md`). |
| FX_R09.09 | Ska | W8 | planerad | partly built | In Duel, any seat can be set to "bot" by hand (`DuelSetup.Seat.BOT`); empty seats are not filled by themselves. |
| FX_R09.10 | Ska | W3 | klar | **partly shown** | Tests: `FormatsTest` ×2, `CannonTest` ×2 (weapons, damage), `MatchTest` (gravity), `RespawnTest` (time), `GameSessionTest` ×3, `MatchDeterminismTest.theRuleSetIsPartOfTheStateFromTheStart`. **F3b** `clientcore/internal/DuelSetup.java:56`: `fill(lives, ruleLives.get(0))` → `fill(lives, 3)` → **not caught**. **F3** `clientcore/internal/GameData.java:105`: `lives.add(set.lives())` → `lives.add(Math.min(set.lives(), 3))` → **not caught**. **F4** `sim/internal/Rules.java:62`: `set != null && set.fuel()` → `set != null` → caught, but only by `AbilityTest.withoutFuelTheAfterburnerDoesNotLightAndWithoutTheFuelRuleItTakesNone`, which is tagged FX_R06.04.09, not FX_R09.10. "Standard per läge" is a fixed order in code, not read from the file (note 8). Flaws 2 and 4. |
| FX_R09.11 | Ska | W5 | planerad | partly built | 3 duel levels (Tvillingarna, Grottan, Månringen), 1 cave with uniform gravity (Grottan, 40 e/s²), 0 race levels, no editor. |
| FX_R09.12 | Bör | W8 | planerad | not started | |
| FX_R09.13 | Ska | W2 | klar | **shown** | Tests: `SandboxTest` ×6 (placing, refusals, the limit, push straight away from the centre, a landed ship blown off, bad explosions), `LabSessionTest` ×3, `FlightLabRenderTest` ×2 (render tests, not run by me). **F5** `clientcore/internal/SandboxActions.java:48`: the object's `ship.velocityY()` → `0.0` → caught by `LabSessionTest.inTheSandboxAnObjectCanBePutOutAndAnExplosionSetOffWhileFlying`. The tuning values (`sandbox.*`, `blast.*`, front speed 800) match chapter 21 where it gives them. Note 10 (chapter 9 says 1–4 players). |
| FX_R09.14 | Ska | W3 | klar | **shown** | Tests: `FormatsTest.modernAndClassicShip…` (all ten properties in the shipped files; I read both files, and they agree with the text), `GameViewTest.thePredictedPathIsDrawn…`, `DamageTest.aDeadlyWall…`, `MatchTest` ×2 (soft cap, slingshot bonus). **F6** `clientcore/internal/GameView.java:95`: `rules.autoZoom() && settings.autoZoom()` → `settings.autoZoom()`, so Klassisk gets automatic zoom → caught, but only by `GameViewTest.aKeyZoomsAllTheWayOut…`, which is tagged FX_R08.11 only. Flaw 4. |
| FX_R09.15 | Bör | W3 | klar | **shown** | Tests: `FormatsTest.aRuleSetWithValuesOutsideTheirRangeIsRejected` (0.5 and 1.5 accepted; 0.4 and 1.6 refused), `DuelSessionTest.theGameSpeedChanges…` (0.5 → 60 steps and 1.5 → 180 steps per second, same course of the game), `GameSessionTest.theRuleSetsGameSpeedIsTheMatchsSpeed` (0.5 through the menus). **F7** `session/api/Match.java:148`: `* speed` → `* StrictMath.min(speed, 1.0)` → caught by `DuelSessionTest.theGameSpeedChangesHowManyStepsASecondHoldsButNotTheCourseOfTheGame`. |
| FX_R09.16 | Ska | W7 | planerad | not started | |
| FX_R09.17 | Ska | W8 | planerad | not started | |
| FX_R12.01 | Ska | W3 | klar | **shown** | Tests: `SimpleBotTest.theBotActsOnlyThroughTheControlsAPlayerHas` (the bot's recorded controls replay to the same state; same world, same controls), `MatchDeterminismTest.aMinuteOfABotDuel…`, `SimpleBotTest.theBotHuntsDown…`. Read: the simulation and `session` know nothing of bots (grep: only `session/api/BotInput.java`); `Bot.decide` returns a `PlayerInput`, whose constructor refuses turn, thrust or buttons out of range (`sim/api/PlayerInput.java:41-55`). **F8** `ai/internal/SimpleBot.java:102`: escape thrust `1f` → `1.5f` → caught. Six `ai` tests fail with "thrust must be within [0, 1]", among them `MatchDeterminismTest.aMinuteOfABotDuelEndsInTheRecordedState`. Note 12. |
| FX_R12.02 | Ska | W6 | planerad | partly built | `SimpleBot.think`: escape danger first, then attack, else nothing (`SimpleBot.java:94-132`). No dodging shots, refuelling, repair or patrol. |
| FX_R12.03 | Ska | W6 | planerad | partly built | `SimpleBot.escape` uses `view.predictPath` (the predicted path of FX_R04.21) to keep off bodies, walls and the edge (`SimpleBot.java:286-313`). It does not hover or hold an orbit. |
| FX_R12.04 | Ska | W6 | planerad | not started | One bot. Its lead allows for gravity only against a landed target (`SimpleBot.java:274-277`). |
| FX_R12.05 | Kan | W8 | planerad | not started | |
| FX_R12.06 | Ska | W6 | planerad | not started | |
| FX_R12.07 | Ska | W6 | planerad | not started | The editor comes in W5. |
| FX_R12.08 | Ska | W8 | planerad | not started | |
| FX_R12.09 | Bör | W8 | planerad | not started | The results show "Spelare N bot", with no name. |
| FX_R12.10 | Ska | W3 | klar | **shown** | Test: `SimpleBotTest.theBotDoesNotFireAtAShipThatIsProtectedAfterComingBack` (at least 480 protected steps without fire, and fire afterwards). **F9** `ai/internal/SimpleBot.java:86` and `:129`: both checks for protection disabled (`> 0` → `> 1e9`, `<= 0` → `<= 1e9`) → caught by that test. Read: either check alone is enough, so taking out one is not a fault. Protection 2 s and the 2 s wait match chapter 21 (`assets/data/tuning.json:27-28`). Tested with one target only. |
| FX_R12.11 | Kan | Senare | planerad | not started | |
| FX_R12.12 | Kan | Senare | planerad | not started | |
| FX_R12.13 | Ska | W3 | klar | **shown** | Tests: `GameSessionTest.theMenusLead…` (player 2 set to "bot" in the setup; it wins against a still player), `SimpleBotTest` ×5, `DuelLevelsTest` ×2. **F10b** `clientcore/internal/GameMatch.java:53`: `seats[player]` → `seats[slot]` → **not caught**. A bot chosen for seat 3 behind an empty seat 2 would not fly; that is the same seat-mapping gap as F2 (flaw 3). **F10** `ai/internal/SimpleBot.java:302`: `nearest[2] < reach` → `< 0`, so the wall margin is gone → **not caught** (`:ai:test` green); note 7. |
| FX_R13.01 | Ska | W3 | klar | **partly shown** | Tests: `DuelSessionTest` ×4 (shots, hits, kills, losses and own crashes for both slots; flight time without time destroyed or landed; fuel 10 for one burst; top speed ≥ 400; slings fed in by hand). **F11** `session/api/MatchStats.java:91`: `status.fuel() < lastFuel[i]` → `!=`, so the full tank after a respawn is counted as negative use → **not caught** (`:session:test :client-core:test` green). **F11b** `session/api/MatchStats.java:89`: `ship.speed()` → `StrictMath.abs(ship.velocityX())` → **not caught**. Flaw 1. |
| FX_R13.02 | Ska | W3 | pågår | consistent | Built: a results screen after every duel, with the nine numbers per player and the series standing (`GameFlow.java:460-506`). Missing: after missions. That matches the `omfang.md` row ("Efter uppdrag", W7). The two tags (`GameSessionTest.theMenusLead…`, `aPlayerStillFiringWhenTheMatchEndsDoesNotSkipTheResults`) each show part of it; neither is premature. |
| FX_R13.03 | Bör | W3 | klar | **shown** | Tests: `DuelSessionTest.aSeriesIsWonByTheFirstToTheWinsNeededAndDrawsCountForNoOne`, `GameSessionTest.aSeriesGoesOnUntilSomeoneHasTheWinsNeeded`. **F12** `clientcore/internal/GameFlow.java:193`: `series.matchEnded(winner)` → `matchEnded(Math.max(0, winner))`, so a draw counts as player 1's win → **not caught**; note 6. |
| FX_R13.04 | Ska | W5 | planerad | text unclear | "Banans standard" (the level's standard rule set) against FX_R09.10's "en standard per läge" (per mode); note 9. Not started. |
| FX_R13.05 | Bör | W7 | planerad | not started | Slingshot bonuses are counted in the statistics; there are no points or recognition. |
| FX_R13.06 | Bör | W7 | planerad | not started | |
| FX_R13.07 | Bör | W8 | planerad | not started | `Series` is first-to-N, not round robin. |
| FX_R13.08 | Bör | W10 | planerad | not started | |
| FX_R13.09 | Ska | W5 | planerad | partly built | Keys per player are saved in `settings.json` (`SettingsDef.players`). There is no profile, name, colour choice (colours are fixed per seat, `docs/adr/0031`:13), progress or saved statistics. |
| FX_R13.10 | Ska | W8 | planerad | not started | True for now by default: one ship class, one weapon. |
| FX_R13.11 | Ska | W8 | planerad | not started | |
| FX_R13.12 | Bör | W9 | planerad | not started | |

**Verdict counts.** `klar`: 8 shown, 3 partly shown, 0 not shown. `pågår`: 1, consistent with `omfang.md`. `planerad`: 31 not started, 7 partly built, 1 text unclear, 0 contradicted. `struken`: none in these chapters.

### Planted faults

| # | Requirement | File:line, change | Task | Result |
|---|---|---|---|---|
| F1 | FX_R09.01.01 | `DuelSetup.java:77` `>= 2` → `>= 1` | `:client-core:test` | not caught |
| F2 | FX_R09.04 | `GameMatch.java:52` `lives[player]` → `lives[slot]` | `:client-core:test` | not caught |
| F3 | FX_R09.10 | `GameData.java:105` `set.lives()` → `Math.min(set.lives(), 3)` | `:client-core:test` | not caught |
| F3b | FX_R09.10 | `DuelSetup.java:56` `ruleLives.get(0)` → `3` | `:client-core:test` | not caught |
| F4 | FX_R09.10 | `sim/internal/Rules.java:62` drop `&& set.fuel()` | `:sim:test` | caught by `AbilityTest.withoutFuel…` (tagged FX_R06.04.09) |
| F5 | FX_R09.13 | `SandboxActions.java:48` `ship.velocityY()` → `0.0` | `:client-core:test` | caught by `LabSessionTest.inTheSandbox…` |
| F6 | FX_R09.14 | `GameView.java:95` drop `rules.autoZoom() &&` | `:client-core:test` | caught by `GameViewTest.aKeyZooms…` (tagged FX_R08.11) |
| F7 | FX_R09.15 | `session/api/Match.java:148` `speed` → `StrictMath.min(speed, 1.0)` | `:session:test` | caught by `DuelSessionTest.theGameSpeedChanges…` |
| F8 | FX_R12.01 | `SimpleBot.java:102` thrust `1f` → `1.5f` | `:ai:test` | caught (6 tests, `IllegalArgumentException` from `PlayerInput`) |
| F9 | FX_R12.10 | `SimpleBot.java:86` and `:129` protection ignored | `:ai:test` | caught by `SimpleBotTest.theBotDoesNotFireAtAShipThatIsProtected…` |
| F10 | (FX_R12.13, README) | `SimpleBot.java:302` `< reach` → `< 0` | `:ai:test` | not caught |
| F10b | FX_R12.13 | `GameMatch.java:53` `seats[player]` → `seats[slot]` | `:client-core:test` | not caught |
| F11 | FX_R13.01 | `MatchStats.java:91` `<` → `!=` | `:session:test :client-core:test` | not caught |
| F11b | FX_R13.01 | `MatchStats.java:89` `speed()` → `abs(velocityX())` | `:session:test :client-core:test` | not caught |
| F12 | FX_R13.03 | `GameFlow.java:193` `winner` → `Math.max(0, winner)` | `:client-core:test` | not caught |

## Findings

1. **Flaw: FX_R13.01 is partly shown. The fuel and top-speed statistics can be wrong without a test noticing.**
   - **What:** Two faults pass `session` and `client-core`:
     - F11: a refill on respawn is subtracted from the fuel used. After one afterburner burst, a death and a respawn, the fuel reads 0, not 10.
     - F11b: top speed counts only the x component.
   - **Where:** `session/src/main/java/net/force2dev/fysix2/session/api/MatchStats.java:89-94`. In `DuelSessionTest.everyShotHitAndKillIsBookedOnThePlayerWhoMadeIt` (`session/src/test/.../DuelSessionTest.java:214-222`), the loop stops at the first loss, before any respawn. Top speed is checked only as `>= 400`, after a burst straight left, where x speed equals the whole speed.
   - **Why it matters:**
     - The results screen shows both numbers (`GameFlow.java:472-491`).
     - `omfang.md` defines fuel as "det som tagits ur tanken".
     - README's row "Paus, spelhastighet, statistik per spelare, serier | Testerna i session" claims it.
     - Respawns are normal: a duel has three lives.
   - **How found:** F11 and F11b, run by me.
   - **Action:** Add a test with a burst, then a loss, then a respawn (fuel used stays 10), and a test where the top speed is reached in a diagonal or vertical direction.

2. **Flaw: FX_R09.10 is partly shown. Nothing shows that a rule set's lives reach the duel.**
   - **What:** Two faults pass `client-core`:
     - F3b: the setup starts with 3 lives whatever the standard rule set says.
     - F3: `GameData` caps the rule set's lives at 3.
   - **Where:** `client-core/.../internal/DuelSetup.java:40` holds the starting array `{3, 3, 3, 3}`, and line 56 fills it from the first rule set. `GameData.java:102-108`. The only test of this path, `GameSessionTest.choosingARuleSetGivesEveryPlayerItsLivesAndAHandicapIsSetAfter` (`GameSessionTest.java:294-307`), builds a `DuelSetup` by hand with lives (3, 5). It checks the starting value "3", which is the same as the hard-coded array. Both shipped rule sets have 3 lives, so tests on the shipped files can't tell either.
   - **Why it matters:**
     - "liv" is the first item the requirement lists.
     - The bug the tests miss already happened once: commit `caf260f` ("liven följer regeluppsättningen") fixed exactly this.
     - The fuel item rests on a test tagged with another requirement (finding 4).
   - **How found:** F3, F3b and F4, run by me. The `GameData` path I found by reading.
   - **Action:** Add a `GameSessionTest` in which `modern.json` has 5 lives. Check that the setup shows 5 and that `view().status(i).lives()` is 5 in the match. Then do the same after choosing Klassisk with another value.

3. **Flaw: FX_R09.04 is partly shown. Seat-to-slot mapping is untested when a seat is left empty.**
   - **What:** `GameMatch` packs the seats that play into slots. In every test, players 1 and 2 play, so slot equals player. Reading lives or seat by slot instead of by player passes all tests:
     - F2 (lives);
     - F10b (whether the seat is a bot), which also touches FX_R12.13.
   - **Where:** `client-core/.../internal/GameMatch.java:50-58`. The present code is correct by my reading.
   - **Why it matters:** With seats 1 and 3 taken, player 3's handicap, or player 3's bot, would go wrong without any test failing. The requirement says lives per player, which includes players 3 and 4.
   - **How found:** F2 and F10b, run by me.
   - **Action:** Add a duel with seat 1 a person with 1 life, seat 2 "ingen", and seat 3 a bot with 4 lives. Check the lives per slot and that slot 1 is flown by the bot.

4. **Flaw: two clauses of `klar` requirements are shown only by tests not tagged with them, so the matrix does not show the evidence.**
   - **What:**
     - FX_R09.14, "automatisk zoom / fast skala": F6 is caught only by `GameViewTest.aKeyZoomsAllTheWayOutKeysZoomByHandAndTheAutomaticZoomCanBeOff`, tagged `FX_R08.11` (`client-core/src/test/.../GameViewTest.java:204`, Klassisk at lines 218-220). The tests tagged FX_R09.14 check this property only as a flag in the file.
     - FX_R09.10, "bränsle": F4 is caught only by `AbilityTest.withoutFuel…`, tagged `FX_R06.04.09` (`sim/src/test/.../AbilityTest.java:85`).
   - **Why it matters:** CLAUDE.md rule 1 asks for tests tagged with the requirement that show the whole of it. Both tests do show part of these requirements, so tagging them is allowed and would close the gap.
   - **How found:** F4 and F6, run by me, read against `matris.md` lines 159-160.

5. **Note: FX_R09.01.01, nothing tests that a duel needs at least two players.** F1 (`DuelSetup.java:77`, `>= 1`) passes. With one player, `Duel.check` never ends the match until that player loses every life (`sim/internal/Duel.java:44`). Players 2, 3 and 4 are shown to work. The upper bound holds by construction: there are four seats.

6. **Note: FX_R13.03, a draw inside a series is tested only in `Series`, not through the game.**
   - F12 makes a draw count as player 1's win, and `client-core` stays green.
   - Draws are common: 384 of 1,000 soak matches (`grindrapport.md`), and two in three bot duels (`telemetri.md` N1).
   - `GameFlow` passes the winner straight through, and `Series` is tested for draws, so the risk is small.
   - Possible test: a series in Grottan between two bots, which `telemetri.md` N2 says nearly always draw.

7. **Note: README's "En enkel bot som undviker väggar och kroppar och skjuter" is only partly backed.**
   - F10 removes the bot's 40 e margin to walls and the field's edge (`SimpleBot.java:298-310`), and `:ai:test` stays green, including the recorded state sum of `MatchDeterminismTest`.
   - Only a coasting path that goes inside a wall is caught (`SimpleBotTest.theBotKeepsOffTheFloorOfACave`).
   - The text of FX_R12.13 doesn't ask for the margin, so this is not a flaw against the requirement.

8. **Note: FX_R09.10, the standard per mode is in the file but the game does not read it.**
   - `standardFor` is checked by `FormatsTest`, but no production code reads it.
   - The standard offered first is whichever comes first in the fixed list `GameData.RULE_SETS` (`client-core/.../GameData.java:29-31`).
   - A file that names Klassisk the standard would change nothing in the game, and nothing would report the mismatch.

9. **Note: FX_R13.04 (planned) is unclear against FX_R09.10.**
   - FX_R13.04 marks a record set "med andra regler än banans standard", which reads as each level having its own standard rule set.
   - FX_R09.10 and the files give a standard per mode (`standardFor: ["duel"]`), and `LevelDef` has no rule-set field.
   - Chapter 9's row "Passar: Banor med planeter / Grottbanor med jämn gravitation" points toward a standard per level.
   - Worth settling before W5.

10. **Note: FX_R09.13, chapter 9's table gives Sandlåda 1–4 players.**
    - Only the one-player flight lab has the sandbox. It is reached through "Flyglabb", not as a mode in the setup, whose "Läge" row offers only "Duell" (`DuelSetup.java:93`).
    - The requirement text names no number of players, so `klar` stands on the text. The prose and the build differ.

11. **Note: FX_R09.01's text is unclear.** "i de milstolpar som anges" refers to the chapter 9 table, which has no milestone column. The waves exist only as `vag` in the sub-requirements.

12. **Note: FX_R12.01, the bot uses only "point" steering.**
    - The bot always steers with `aimAngle` and never with `turn` (`SimpleBot.java:102, 117, 131, 173`).
    - Pointing is a real player control (gamepad steering "point", `SettingsDef` steering). But a keyboard player only turns, so the bot always flies like a player in gamepad pointing mode.
    - This is not against the requirement. It is a point for the playtest's question about fairness.

13. **Note: FX_R13.02 (`pågår`) is consistent.** What is built, what remains (after missions, W7) and the two tags agree with the `omfang.md` table and the matrix. None of the planned requirements in these chapters has a tagged test.

## Not checked

- **Human judgement:** whether the bot feels fair, too hard or too easy; whether the duel and the sandbox are fun; how the results screen reads; anything about sound or feel. I can't judge these, and no human check covers them yet: the W3 protocol is unsigned.
- **Render tests:** `FlightLabRenderTest.anObjectPutOutInTheSandboxIsDrawnInFrontOfTheShip` and `anExplosionInTheSandboxBendsTheImageAlongItsFront` (FX_R09.13). Assumed green from the gate report's `check --rerun-tasks` at `58efdfd`; `c8a08f5` changes only docs.
- **`./gradlew soak`, `labb` and `:desktop:smoke`:** not run. No requirement in these chapters cites them in the matrix. The soak figures quoted in notes 6 and 7 come from `grindrapport.md` and `telemetri.md` (read, not re-run).
- **A separate untouched baseline run:** not done. Inferred green from the fault runs, as described at the top.
- **Earlier auditor results:** P14, P7, P16 and P17 are recorded as caught at `974ce11`/`58efdfd` in `docs/waves/W3/krav.md` and `grindrapport.md`. I re-planted none of them. I planted different faults next to them.
- **Determinism rules in `ai` and `session`:** these belong to chapter 18's auditor. I only noted that `SimpleBot` uses `StrictMath`.
- **Balance as a player feels it,** the bot's behaviour with three or four players, and platforms other than macOS.
- **Checked vs assumed:** every "caught" or "not caught" above is from my own run. Every line number is from my own reading at `c8a08f5`. Anything else is marked "read", "assumed" or "from the report".
