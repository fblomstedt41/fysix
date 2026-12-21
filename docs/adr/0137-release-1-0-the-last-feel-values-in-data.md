# 0137 Release 1.0: the last feel values move from the code to the data files

**Status:** in force. 2026-12-21. Release 1.0, stream G. Changes the audio format (`data/audio.json`, version 1 to 2). No `api` package changes. Written in English at the customer's request.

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
- **The explosion's shake is not the sound.** `GameView` shook each camera by the same rule as the sound, reusing `AudioDirector.reach`. The shake keeps the rule with a number of its own, `GameView.SHAKE_FADE_VIEWS`, 2, so that changing how far sound carries does not change the shake; that number is a feel value too, and moves to the tuning with the camera's values.

## Consequences

- Five more values for the customer to tune by ear, without compiling; the file is still read when the game starts (`0101`).
- An audio file of version 2 written by hand without the five names is refused, as one without any other name is.
- What the engine sounds like, and how far sound should carry, the builder cannot hear; the human check of the sound (`0101`) covers them.

## Tests

- `format`: `FeelValuesFormatTest.anAudioFileOfVersionOneGetsTheEnginesAndTheHearingsValuesTheGameShips`; `MusicFormatTest` and `FormatVersionRowTest` follow the new version; `NullsTest` walks the version 1 sample.
- `client-core`: `SoundValuesInDataTest`: an idle engine sounds at the file's volume and pitch; the throttle and the afterburner raise it by the file's pitches; a sound carries as far beyond the view as the file says; a file without one of the five names, or with an unusable value, is refused.
