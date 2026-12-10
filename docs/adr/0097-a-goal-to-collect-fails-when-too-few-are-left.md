# 0097 A goal to collect fails when too few pickups are left

**Status:** in force. 2026-12-10. Wave W8, the gate's fix round. Answers the full check at `f7ac6c5`, whose slow chaos run of missions found a mission locked. Completes the rule of `0091`'s D1 (a pickup a player's ship holds is lost with that ship). No `api` type and no file format change; one rule of the simulation (`sim.internal.Mission`) and the Javadoc of `format.api.MissionDef.Goal.COLLECT`. Written in English at the customer's request.

## Context

`./gradlew check` at `f7ac6c5` failed one test, `sim`'s slow `MissionChaosTest.missionsPushedAboutAtRandomForLongNeverLock` (FX_R10.03): seed 7002, case 3 of 40, "locked after 13234 steps: the required goal crystals can no longer be reached: 5 to collect, 4 lying and 0 carried".

The mission is the chaos run's own first mission, `hunt`, not a shipped one: no time limit, 99 lives, a required goal `crystals` to bring five crystals home to the zone `base`, and the level has exactly five. Played alone with the seed (a test method left out of the commit), the player's ship took `crystal4` at step 12 901, and at step 13 233, with the random controls, struck the wall at the level's west edge (x 7, y 2 150) while holding it, and was destroyed. By `0091`'s rule the crystal was lost with the ship. Four were left, the goal asked for five, and nothing could end the mission any more: no time limit to run out, no goal to fail, lives enough to fly on. Neither won nor lost: locked.

Before `0091` the crystal stayed held when the ship was lost and came home with it, so the run could not lock this way. `0091` said that only Samlaren among the shipped missions has pickups and gave Samlaren an event (`lasten förlorad`) that ends it when a load is lost; it did not ask what the rule does to a goal to collect that needs every pickup of its level and has no such event.

## Decision

**A goal to collect fails when fewer of the level's pickups than it asks for can still count** (`Mission.collectedOrShort`). A pickup lost with the ship that held it can never count again (`0091`); every other pickup still can, lying, held, or home. So when the pickups not lost are fewer than the goal's count, the goal is settled as failed, in the step the load is lost (or when a hidden goal is first shown). A required goal failed loses the mission, as any does (FX_R10.03); an optional one is failed and the mission goes on.

**Why a rule and not data.** The alternative was an event like Samlaren's in each mission that needs it. That needs every author of a mission with a goal to collect to know of `0091`'s rule and write the event, and the editor would not catch one who did not; the next mission would lock the same way. The rule is exact (it fails the goal when, and only when, it can no longer be reached), sits where the holder of each pickup is known, and covers every mission, shipped or made in the editor.

**What the player is told.** No new text. The failed goal is told as every failed goal is: `GoalChanged` with the state failed, shown on the board as "[!] *the goal's text*: failed" (`hud.goalFailed`) and in the results' list of goals under "*mission*: mission failed", with the mission's own summary for a loss. This is how a goal to protect or to deliver that can no longer be met is told.

**Not changed.**
- **A mission with spare pickups is not ended early.** While at least as many pickups as the goal asks for are not lost, it stays pending.
- **Samlaren** asks six of 16 crystals. Its event `lasten förlorad` ends it at the first load lost, long before 11 are lost, so it plays as before; the event still tells why.
- **No shipped mission plays differently:** Samlaren is the only shipped mission with a goal to collect.

## The tests

- **New** (`sim`, in `quick`): `MissionPlayersTest.aGoalToCollectThatALostLoadLeavesShortFailsAndOnlyThen` (FX_R10.02.05, FX_R10.03). A player takes the level's only crystal, which a goal asks for, and climbs into the deadly ceiling with it: the goal fails and the mission is over and lost, with a `GoalChanged` to failed that is shown. The same flight with a spare crystal far off: the goal stays pending and the mission goes on. **Before the rule** (the test run on the code of `f7ac6c5`): the spare case passed, and the other failed with the goal still pending ("none is left ==> expected: <FAILED> but was: <PENDING>"): the lock.
- **Changed:** `MissionPlayersTest.whatAShipHoldsIsLostWithItAndOnlyItsOwnLoadIsLost` (from `0091`) ended by asking that a goal for the level's one crystal stays pending after that crystal is lost and the mission goes on: the lock itself. Its level now has a spare crystal far out of the way, so that what it shows, that a lost load does not come home, is shown with a goal that can still be reached.
- **The chaos run** (`./gradlew :sim:slowTest --tests '*MissionChaosTest*'`): all 40 cases pass, in 101.4 s (the task 1 min 43 s, at a load average of 3 to 14). Seed 7002 alone, run by a test method kept out of the commit, failed as the full check did before the rule.

## Consequences

- Reference sums unchanged: `DeterminismTest` `0xf4e9a937045e0a77` and `MatchDeterminismTest` `0x67babce9189b0f90` pass in `quick`, and the flight lab's state sum after 120 s is `0x3109249f7b185a09` (`./gradlew labb`). None of them is a mission. There are no recorded replays of missions; the mission tests of `sim` and `client-core` (among them `ShippedMissionsTest`, `SamlarenTest`, `SamlarenTogetherTest` and the quick `ShippedMissionChaosTest`) pass unchanged. `./gradlew spotlessApply kravGenerate quick`: 83 s.
- A goal to collect whose count is above the level's pickups from the start, which `MissionChecks` does not refuse, now fails at once when it is shown, where it was never reached before. The editor does not warn of it; that is left as it was.
- `granssnitt.md`'s row of `MatchSetup` says the rule. `0091`'s status line points here.

## What only a person can judge

Whether a player who loses the last crystal a goal needs understands the failed goal on the board without a text of the mission's own saying why.
