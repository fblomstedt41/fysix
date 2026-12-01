# 0045 How many objects, and how fast

**Status:** in force. 2026-12-01. Wave W4. Replaces the rule in `0023` that a weapon does not fire while the world holds as many shots as it can. Adds the caps to `SimConstants` in `sim.api`, frozen since the W1 gate; adding constants counts as an addition (`0034`). Written in English at the customer's request.

## Context

Chapter 5 sorts objects into three levels:
- **level A:** ships, cargo, asteroids, mines and ship parts, at most 200;
- **level B:** shots, missiles, scrap and shrapnel, at most 2,000;
- **level C:** exhaust, sparks, smoke and dust, at most 20,000 (FX_R05.01).

When level B is full the oldest should end early. When level A is full, new objects should be refused and logged (FX_R05.16). A full particle store should drop its oldest first, and nothing in A or B may be removed to save time (FX_R05.14). A step should take at most 4 ms on average under that load (FX_R19.02). Until now a world held 1,024 shots and refused a new one when full, and 400 loose objects.

## Decisions

- **Level A** (`SimConstants.MAX_LEVEL_A`) is 200: ships and loose objects together.
  - A sandbox command that would add one more is refused, and the flight lab logs it.
  - A level whose loose objects and ships come to more than 200 cannot be played.
- **Level B** (`MAX_SHOTS`) is 2,048. When it is full, the oldest shot or piece of shrapnel ends to make room for the new one, so a weapon always fires.
- **The client's particle store drops the oldest particle first,** by age. It used to drop the one nearest the end of its life. The store holds 20,000.
- **`./gradlew perf`** runs the tests tagged `perf` and writes `build/perf/rapport.md`; `quick` and `check` leave them out, as they do `soak`.
  - The test fills a 40,000 e level with 4 ships and 196 loose objects, a planet, a moon in orbit and walls.
  - The ships spray shots until level B is full, then the steps are timed.
  - On the builder's Apple M1, a step takes **0.97 ms** on average, against the 4 ms allowed.

## Consequences

- **The collision search still uses a grid for walls only.** Ships against ships and shots against ships and loose objects check every pair. Under full load this is still a quarter of the time allowed. FX_R04.22, which asks for a grid with neighbour cells, stays `pågår`: the customer may reword it, or ask for the grid.
- **The 60 frames a second of FX_R05.01** include drawing, which only the real window can show. The simulation's share is shown here; the rest is for the human check.
- **A hole in the commit check.**
  - The bomb's commit (`3cc3265`) was made with three `format` tests failing: they expected the fighter to carry the cannon alone.
  - The tests read the shipped files, but those files were not inputs of their test task. Gradle took the task for up to date and the hook passed on an old result.
  - Every test task now has `assets` as an input (`fysix.java-base`), and the three tests are corrected. Nothing else in that commit depended on them.

## Addendum, 2026-12-01: level C

`./gradlew perf` also runs `ParticleTimeTest` in `client-core`: a frame of 20,000 particles in the gravity of the twin planets, moved and turned into shapes, must take at most 4 ms on average. It writes `build/perf/partiklar.md`. Drawing them on the graphics card is not measured; whether the game keeps 60 frames a second with them is for the human check in the real window, as for levels A and B.

## Addendum, 2026-12-01: memory per step (FX_R18.17)

`StepTimeTest` also measures the bytes a step allocates, with the JVM's count for the thread: four ships alone, and the same with 196 rocks and some 2,000 shots. At `b7e5f3a` the step allocates 983 and 1,513 bytes, 0.24 bytes per extra object and step; that is the events of shots fired and hits, not the objects moved. The test fails above 1 byte per object and step, and writes `build/perf/minne.md`. A planted copy of each loose object's definition every step gave 7.2 bytes and was caught. An allocation that the JIT removes, because it never leaves the method, does not count; that is "where measurement shows it matters".
