# 0137 Release 1.0: the last feel values move from the code to the data files

**Status:** in force. 2026-12-21. Release 1.0, stream G. Changes the audio format (`data/audio.json`, version 1 to 2) and the tuning format (`data/tuning.json`, version 9 to 10). No `api` package changes. Written in English at the customer's request.

## Context

FX_R01.07: "Varje värde som påverkar spelkänslan ska ligga i datafiler och gå att ändra utan omkompilering." The release's re-audit (`docs/release/1.0/omrevision.md`, "FX_R01.07: the feel values still in code") found six feel values still written as numbers in `client-core`:

| Where | Value |
|---|---|
| `AudioDirector.engines` | the engine's volume `0.25 + 0.75 × throttle` |
| `AudioDirector.engines` | the engine's pitch `0.8 + 0.5 × throttle`, `+ 0.3` with the afterburner |
| `AudioDirector.reach` | a sound beyond a camera's view fades to nothing over `2 ×` the view's half width |
| `GameView.MARGIN` | 1.2, the room the shared camera leaves round the ships |
| `GameView.ZOOM_DOUBLING_SECONDS` | 0.6, how fast the zoom keys zoom |
| `GameView.fixedHalf` | `camera.openView × 2`, the Classic rules' fixed view |

Stream C left them, as the sound's file and the tuning were edited by other streams at the same time. All streams are now merged.

## Decisions

### The sound's values: audio format 2

- **Five names in `data/audio.json`**, read by `AudioValues` with the others:

  | Name | Shipped | Meaning |
  |---|---|---|
  | `engine.idleVolume` | 0.25 | the share of its full volume an engine has at idle; the throttle opens it to full, so the volume is `idle + (1 − idle) × throttle` |
  | `engine.idlePitch` | 0.8 | the engine's pitch at idle |
  | `engine.throttlePitch` | 0.5 | the pitch the full throttle adds |
  | `engine.afterburnerPitch` | 0.3 | the pitch a burning afterburner adds on top of the full throttle |
  | `hearing.fadeViews` | 2 | a sound beyond a camera's view fades to nothing over this many half widths of the view (FX_R15.03): full within the view, nothing at three times as far |

  The shipped values are the numbers the code had (`0.75` was `1 − 0.25`), so nothing heard changes.
- **The checks** (`AudioValues.of`), as for the file's other values: every name is required, and a file without one is refused naming it; `engine.idleVolume` is a share, 0 to 1; `engine.idlePitch` is a pitch, 0.5 to 2; `hearing.fadeViews` must be greater than zero; none is negative; and the engine's highest pitch, idle, throttle and afterburner together, may not be above 2, the sound system's highest, where the afterburner would no longer be heard. The rule that keeps the engine the deepest sound (`gravity.lowPitch` and `speed.lowPitch` at least 1, FX_R15.01) is unchanged.
- **Audio format 2**, with `AudioV1ToV2`: a version 1 file gets the five values the game ships, and keeps its own. The version 1 sample is `format/src/test/resources/data/v1/audio.json`, the file as it shipped before this change. Before this the audio format had no migrations.
- **`AudioDirector.reachOf`** takes the number of half widths, so the test probe passes the file's.
- **The explosion's shake is not the sound.** `GameView` shook each camera by the same rule as the sound, reusing `AudioDirector.reach`. The shake keeps the rule with a number of its own, `shake.fadeViews` in the tuning (below), so that changing how far sound carries does not change the shake.

### The camera's values: tuning format 10

- **Six client names in `data/tuning.json`**, read by `ClientTuning` with the camera's others, changed by the lab's panel while it runs as every client value is:

  | Name | Shipped | Meaning | Was |
  |---|---|---|---|
  | `camera.sharedMargin` | 1.2 | the room the shared camera leaves round the ships: their spread is multiplied by it (FX_R08.12) | `GameView.MARGIN` |
  | `camera.zoomKeySeconds` | 0.6 | the zoom keys double or halve the zoom in this many seconds (FX_R08.11), in the game and in the lab | `GameView.ZOOM_DOUBLING_SECONDS` and the same number in `LabTuning` |
  | `camera.classicFactor` | 2 | the fixed view of the rules without the automatic zoom, Classic's, as a multiple of `camera.openView` | `fixedHalf`'s `× 2` |
  | `shake.fadeViews` | 2 | an explosion shakes a camera fully within its view, fading beyond it to nothing over this many half widths of the view (FX_R08.15) | the sound's rule (`AudioDirector.reach`) |
  | `camera.ownMargin` | 1.15 | the room a player's own automatic zoom leaves round what it must show: the view it asks for is multiplied by it (FX_R08.02) | `AutoZoom.MARGIN` |
  | `camera.wallViewPerFree` | 1.5 | the automatic zoom's view grows by this many e for every e of free space to the nearest wall, between `camera.baseView` and `camera.openView` (FX_R08.05) | `AutoZoom.WALL_VIEW` |

  The last two were not in the re-audit's list; stream G found them while looking for what was left, and the integrator decided on 2026-12-21 to move them in the same version. The shipped values are the numbers the code had, so nothing shown changes and no reference image changes.
- **`camera.classicFactor` is a multiple of the open view, not a view of its own**, so that Classic's view follows `camera.openView` as it did.
- **The checks:** each must be in the file and greater than zero (`ClientTuning.problem`), as the camera's other values. None has a ceiling, so the lab's panel steps them as it does any other, and back exactly. `camera.sharedMargin` below 1 would let the ships reach the edge of the shared view; the check allows it, as a value to try in the lab.
- **Tuning format 10**, with `TuningV9ToV10`: a version 9 file gets the six values the game ships, and keeps its own. The version 9 sample is `format/src/test/resources/data/v9/tuning.json`, the file as it shipped at release 1.0 before this change.

## Consequences

- Five more values for the customer to tune by ear, without compiling; the file is still read when the game starts (`0101`). Six more for the eye, which the lab changes while it runs.
- A tuning file of version 10 without the six names is refused, as one without any other name is (`ClientTuning.check`).
- An audio file of version 2 written by hand without the five names is refused, as one without any other name is.
- What the engine sounds like, and how far sound should carry, the builder cannot hear; the human check of the sound (`0101`) covers them.
- Other numbers in `client-core` were looked at and left: the requirements' own numbers (FX_R08.03's three radii, FX_R08.04's five times, FX_R08.16's half speed, FX_R05.01.03's 20,000 particles, FX_R15.08's 32 voices), the ranges of a setting (the player's zoom 0.25 to 8; the sound system's pitch 0.5 to 2), drawing geometry (marks, arrows, the radar's frame) and numerical limits. `AutoZoom.LEAVE_FARTHER` (1.25) and `LEAVE_WEAKER` (0.8) stay in the code: they are FX_R08.09's rule that the limits for starting and stopping to count a body lie at least 20 % apart, not a value to tune by feel. The racing bot's numbers (`RacingBot`: its cruising speed, correction and lead) stay too: it is the test pilot that shows every race level can be finished (FX_R09.01.02), not an opponent whose flying is part of the game's feel.

## Tests

- `format`: `FeelValuesFormatTest.anAudioFileOfVersionOneGetsTheEnginesAndTheHearingsValuesTheGameShips` and `aTuningFileOfVersionNineGetsTheCamerasValuesTheGameShips`; `MusicFormatTest`, `LookTuningFormatTest`, `TeamFormatTest` and `FormatVersionRowTest` follow the new versions; `NullsTest` walks the version 1 audio sample and the version 9 tuning sample.
- `client-core`: `SoundValuesInDataTest`: an idle engine sounds at the file's volume and pitch; the throttle and the afterburner raise it by the file's pitches; a sound carries as far beyond the view as the file says; a file without one of the five names, or with an unusable value, is refused. `CameraValuesInDataTest`: the shared camera leaves as much room round the ships as the file says; the zoom keys zoom as fast as the file says, in the game and in the lab; Classic's fixed view is the file's multiple of the open view; an explosion shakes a camera as far beyond its view as the file says; the six names must be in the file and greater than zero. `AutoZoomTest.theOwnViewsMarginAndItsGrowthWithRoomToTheWallFollowTheFile`: the own view's margin and its growth with room to the wall follow the file.
