# 0039 Shots carry momentum

**Status:** in force. 2026-12-01. Wave W4. Changes the duel's reference sum in `0036`. No interface or file format changes. Written in English at the customer's request.

## Context

W4 makes "everything affects everything" (chapter 5). The first part is a shot: a hit must pass the shot's momentum on, and with the start values a cannon hit must move a Fighter by at least 2 e/s (FX_R05.03). A ship that fires should recoil (FX_R05.04). Until now a shot did damage only, and a shot that hit a loose object just ended.

## Decisions

- **A hit passes on the shot's momentum relative to what it hits:** the target's velocity changes by the shot's mass times the difference in velocity, over the target's mass. This holds for ships (FX_R05.03) and loose objects (FX_R05.13).
- **The gun recoils** by the shot's mass times the muzzle speed, over the ship's mass, once the shot has left (FX_R05.04). The shot still leaves at the ship's velocity before the recoil plus the muzzle speed.
- **A landed ship is held by the surface**, so neither a hit nor recoil moves it (FX_R04.27).
- **No momentum is made or lost.** Two ships at rest in empty space have zero momentum together after one has fired and hit the other.
- **The values stay as they ship.** The cannon's 0.05 at 600 e/s moves a Fighter of mass 11 by 2.7 e/s per hit. Chapter 21's 0.5 at 450 e/s was meant for a mass of 100 (`0035`).
- **The duel's reference sum** (`MatchDeterminismTest`) is now `0x9ce14e658f9ea3fb`, in place of `0x67d26a5ea75034a6` (`0036`). The game was changed on purpose.

## Consequences

- A ship that fires a long burst drifts backwards: about 2.7 e/s for each shot. One respawn test assumed the shooter stayed on its start point; it now places a stone there instead.
- The bot does not know about recoil. Whether that matters is for the telemetry analyst at the W4 gate.
- The flight lab has no weapons, so its state sum is unchanged.
