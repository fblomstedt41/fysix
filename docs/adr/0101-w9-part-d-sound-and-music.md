# 0101 W9 part D: sound and music

**Status:** in force. 2026-12-10, wave W9, part D (`0099`). Changes `format.api` (level format 9 gets the level's music; a new music format and a new file of the sound's values) and adds constants to `clientcore.api`'s `Sound` (additions as `0034` counts them; `AudioPort` is unchanged). Written in English at the customer's request. Parts A and F are built at the same time on their own branches; this part makes level format 9, which later parts of W9 add their fields to within the wave. Written once, after the part's requirements and architecture reviews (below, "The reviews"); the branch's commits were squashed into one so that the note is not changed after it stood.

## Context

W9's plan (`docs/genomforandeplan.md`) lists "Musik i lager, gravitationston" among its deliveries, and "Ljudfilerna klarar kontrollen" among its automatic proofs. `0099` gives part D these requirements:

- **FX_R15.04** (Bör): "Gravitationen ska höras: en låg ton som växer med dragningen där skeppet är."
- **FX_R15.05** (Bör): "När en tryckvåg passerar kameran ska en duns höras, och övrigt ljud ska sänkas i styrka och ton en kort stund."
- **FX_R15.06** (Bör): "Musik ska finnas i lager som följer läget: lugn, spänning, strid. Banan ska välja musik."
- **FX_R10.04.32** (Ska, W7): "Åtgärden »spela ett ljud eller byt musik« ska finnas." W7 built the action in the simulation and the mission format (`SimEvent.MissionSound`, `0067`); the game played its sounds, and its music waited for W9 (`0068`: FX_R10.04 is in progress until then).

And the sound half of **FX_R14.15** (Bör): "En lyckad slunga och fart över det mjuka taket ska synas och höras, till exempel som fartstreck och en stigande ton." The visual half is part C's.

FX_R15.07 (volumes for everything, effects, music and interface) and FX_R15.11 (effects and music made from parameter files) have been in progress since W3 for one reason: the game had no music (`docs/krav/audit-2026-12-01/chapters-15-16-19.md`). FX_R16.06's music row had nothing to act on.

`0055` left the sound's numbers (the quietest contact heard, how soon a landing is heard again, the warnings' levels) in `AudioDirector`, "They move with the sound's next change (W9)".

The engine must stay the deepest sound (FX_R15.01): `AudioTest` holds every other sound above the engine's top, 55 Hz at its highest pitch of 1.6, 88 Hz.

## Decisions

### The gravity tone (FX_R15.04)

- A sound of its own, `Sound.GRAVITY` (`sounds/gravity.json`): a sine at 110 Hz with a little noise, a loop of one second, 110 whole cycles so that it has no seam.
- In a match it runs all the time, outside the 32 voices of the effects. Its strength is the pull where a player's ship is, `WorldView.gravityAt`, as a share between a quiet pull (`gravity.quietPull`, 10 e/s²: below it nothing is heard) and a full pull (`gravity.fullPull`, 200 e/s², the fighter's thrust). Its pitch rises with the same share, from `gravity.lowPitch` 1.0 to `gravity.highPitch` 1.3; never below 1, so that it never goes deeper than the engine allows: `AudioValues` refuses a `gravity.lowPitch` or `speed.lowPitch` below 1.
- A destroyed player's ship sets no tone.
- **Several players, in split screen or shared:** one tone for all, following **the strongest pull on any living player's ship**, heard from no side. The players share one pair of speakers, so a tone per pane could not be told apart; two tones would add up and muddy the bass. The player in the deepest well is the one gravity matters to most at that moment. The customer may want it otherwise; it is one line.

### A passing wave (FX_R15.05)

- When the front of a pressure wave under way (`WorldView.wave`) passes a camera since the previous frame, `Sound.THUMP` is heard (a sine from 150 down to 95 Hz with noise, 0.6 s), from no side.
- Its strength is the wave's where it passes: the explosion's size (`GameView.size`, at most 1) times what is left of the wave's push there, `1 - distance / reach`. A wave weaker than `wave.quietStrength` (0.05) is not heard. Each camera of a split screen hears the wave pass it; a camera is where the wave is measured from, not a ship.
- **The rest of the sound ducks** (`Duck`): its volume and its pitch go down by `wave.duckVolume` (0.6) and `wave.duckPitch` (0.15) times the strength, over `wave.duckAttack` (0.03 s), stay down `wave.duckHold` (0.25 s) and come back over `wave.duckRelease` (1.0 s). The engines, the gravity and speed tones, the music, every effect playing or starting meanwhile (the sound of a wave of the mode Waves among them) and a mission's sounds duck; the thump does not.
- **The port's range.** Every play and change goes to `AudioPort` within its range, volume 0 to 1, pitch 0.5 to 2 and pan -1 to 1, in one place (`AudioDirector.send` and `change`). A sound already at the lowest pitch, such as a huge explosion, is not deepened further by the duck. `wave.duckPitch` is at most 0.5 (`AudioValues.MOST_DUCK_PITCH`): a wave takes a pitch down at most an octave. A weaker wave during a duck changes nothing; a stronger one goes down from where the duck is, without a jump.

### A sling and speed over the soft limit (FX_R14.15, the sound half)

- **A sling:** `Sound.SLING`, a sine rising from 300 to 1200 Hz in 0.6 s, from the ship, when a player's ship gets a sling's bonus (`SimEvent.SlingBonus`).
- **Speed over the soft limit:** `Sound.SPEED`, a loop of 440 Hz with noise, running in a match outside the 32 voices. It is heard as the fastest living player's ship goes over the soft limit of the rules (`speed.softCap` of the tuning, when the rule set has a soft limit), growing to full at `speed.fullOver` (400 e/s) over it, its pitch rising from `speed.lowPitch` 1.0 to `speed.highPitch` 1.8. Under rules without a soft limit it is not heard.

### The music (FX_R15.06)

**Made in code, from parameter files** (FX_R15.11), as the sounds are; no outside files. A piece is `music/<piece>.json`, **music format 1** (`MusicDef`): a tempo, a loop of a number of beats, the steps of a beat, a root tone, a loudness, and three layers, `calm`, `tension` and `battle`, in that order. A layer is a few voices; a voice plays a pattern of notes on a wave (sine, square, saw, triangle or noise), one token per step: a number of semitones above the root starts a note, `-` holds it, `.` is silence; it has an octave, a loudness, an attack, a release, a glide into each note (for drums) and a share of noise. `Formats.readMusic` refuses a value the game has no meaning for, naming it: a loop longer than 30 s, a layer missing or out of order, a pattern that does not divide the loop, an attack or a release shorter than 2 ms (a click), and so on. `MusicSynth` makes each layer one loop of the piece's length, 16 bit mono at 22 050 Hz, as the sounds are; a note that sounds past the end of the loop goes on at its start, so the loop has no seam. Only `StrictMath` and a seeded noise per voice: the same parameters give the same bytes. `./gradlew sounds` writes them to `sounds/music-<piece>-<layer>.wav`.

**Three pieces**, written for the project: `drift` (A minor, 76 beats a minute, slow and open), `orbit` (D minor, 100 a minute, the standard) and `pursuit` (E minor, 132 a minute, fast). Each layer of each is a sound of the game, `Sound.MUSIC_<PIECE>_<LAYER>`, an addition to `Sound` as `0034` counts them. `AudioPort` is unchanged: a layer is played as a looping sound of the kind `music`, so the music's volume setting is its volume. The lowest note of any layer is 110 Hz, above the engine.

**The layers are heard by the situation** (`MusicMood`, logic in `client-core` with the caller's clock):
- **calm** always, while a piece plays;
- **tension** over it while an enemy ship in play (of another team, not destroyed) is within `music.enemyNear` (900 e) of a living player's ship, and for `music.tensionHold` (4 s) after;
- **battle** over both while a shot, a turret's shot or an explosion is within `music.fightNear` (700 e) of a living player's ship, or a player's ship is hit (a hit on the computer's ship is no fight of the players'), and for `music.battleHold` (6 s) after; a fight brings the tension too;
- each layer comes in and goes out over `music.fadeSeconds` (1.5 s).
The three layers start in the same frame and are never started again while the piece plays, so that they stay together; a layer not heard plays at volume 0. They play outside the 32 voices of the effects (FX_R15.08). The window program's 48 sources hold the 32 voices, the two tones and three layers, and three more of a piece fading out.

A race's position, a mission's timer and the like do not move the layers yet. They are easy to add to `MusicMood.situation`; whether they should is for the play test.

**The level chooses the music.** **Level format 9**, one version for W9, adds `music`: one of `LevelDef.MUSIC`, which is `none`, `drift`, `orbit` and `pursuit`; `none` is silence. The level's check refuses another name. `LevelV8ToV9` holds a table of the fields W9 adds, each with what a level of version 8 gets, so that each later part adds one line; it gives a level of version 8 or older `orbit` (`LevelDef.MUSIC_DEFAULT`), so every older level plays as it did, now to Orbit; a version 8 file that names its music is refused. The version 8 samples are `format/src/test/resources/levels/v8` (W8's); a version 9 sample is `levels/v9/minimal.json`. `LevelDef` keeps its 38-field constructor of version 8, which gives `orbit`. The editor offers the field among the level's properties, with the four choices in both languages.

**The shipped levels.** The twelve mission levels and the five levels of the team modes, which were of version 8, now name their music: the team modes' levels and Belägringen `pursuit`, the other missions `drift`. The mission levels are as the editor saves them (`ShippedMissionsTest`). The levels of versions 5 and 7 (the duels, the races, the flight lab, Vågbrytaren) are unchanged files and play `orbit`.

**A mission changes the music** (FX_R10.04.32): `SimEvent.MissionSound` with `music` true and a piece's name changes to that piece: the old one fades out over `music.fadeSeconds` and stops, the new one starts at once with the layers the situation asks for; `none` silences the music; a name the game lacks changes nothing. A mission's sound (`music` false) is played once; a sound whose parameters say it loops (today the engine, the gravity and the speed tone) or a layer of music is no sound a mission plays. Which sounds loop is read from their parameter files, not kept in a list. **The mission format does not change:** its action `sound` had the option `music` since W7 (`MissionFields`), and only the game's reading of the name is new. The game refuses, at start, a mission whose music is not one of `LevelDef.MUSIC`, or whose sound is not one a mission can play (`GameData`), naming the event. The mission editor offers, for the action's name, the sounds a mission can play and then the music.

### The values in data

The sound's values are a file of their own, `data/audio.json`, **audio format 1**: named numbers as the tuning's are, read by `Formats.readAudio` into a `TuningSet` and checked by `AudioValues` (every name there, none unknown, each usable). They are not in `data/tuning.json` because parts A and C of W9 add to the tuning at the same time and its version is one for the wave; a file of its own does not collide. The three numbers `0055` left in `AudioDirector` move here, as it promised: `contact.quietSpeed` 20, `landing.againSeconds` 1, `warning.hull` 30 and `warning.fuel` 20, unchanged. The file is read when the game starts; it is not watched while the game runs, as the tuning is in the lab (FX_R01.07's "medan spelet körs" for these values is open).

### The sound check

The plan's proof "Ljudfilerna klarar kontrollen" had no check to name; the old test held each file to what its parameters make, nothing more. `SoundCheck` (in `client-core`'s tests) now checks every sound file the game has, each layer of music among them: a WAV file of 16 bit mono PCM at 22 050 samples a second; as many samples as its parameters give; a peak at most 0.95 of full scale; a mean within 0.02 of zero; for a sound played once, a first and a last sample within 0.02 of silence; for a loop, a step from its end to its start no larger than the largest step inside it. Every file passes. The peaks of the music's layers are 0.14 to 0.68 of full scale; the three layers of a piece played together at full could reach above full scale before the volume settings, which by default play the music at 0.48 (`volumeAll` 0.8 times `volumeMusic` 0.6).

### Settings

The settings format does not change. The music's volume, a row since W3, now has music to act on; the effects' volume acts on the tones and the thump, whose kind is `effect`; the volume of everything acts on the effects, the engine and the music alike.

## Tests

- `format`: `MusicFormatTest` (a level's music written and read back; version 8 played to `orbit`, a version 8 file naming music refused; an unknown piece refused; a piece read in its three layers; each wrong value of a piece refused and named; the audio file); `FormatsTest`, `TeamFormatTest` and `FormatVersionRowTest` follow the new versions; `NullsTest` walks the new files.
- `client-core`:
  - `SoundOfTheWorldTest`: the tone against the pull at four distances from the flight lab's planet Hemma, and equal to the pull's share; several players; a destroyed player's ship; the duck's envelope; a wave passing the camera, the engine and the music lowered and deepened and back, a sound started meanwhile ducked, the thump not; every other sound ducked, the two tones, an explosion already playing and the sound of a wave of the mode Waves starting meanwhile; a wave passing the second of two panes; the thump as strong as the wave where it passes; a wave too weak where it passes; a duck that would take a sound below the port's lowest pitch; the values refusing a tone below its own pitch and a duck below an octave; a sling and the speed tone over the limit and without one.
  - `MusicTest`: the layers by the situation and the caller's clock; a fight bringing the tension too; the situation from the world, a hit on the computer's ship no fight; the level's piece started in three layers together, brought in by a fight, never restarted; the music volume acting on the music only, and at once; a mission changing, silencing and not changing the music, and playing only a sound played once; a level's music chosen and played through the whole game, for `pursuit`, `none` and `drift`.
  - `SoundCheckTest`: every file passes the check; each piece three layers of one length; the check finds each fault planted.
  - `AudioTest`: every sound file what its parameters make, the music's layers among them; the engine still the deepest; the volume of everything acting on an effect, the engine and the music. Its recording sound system fails any call outside the port's range, in every test that uses it.
  - `EditorSessionTest` (the field and its choices); `MissionNamesTest` (a mission naming music the game lacks, or a loop, refused at start).

**Faults planted** in the code, one at a time, each caught by the test named.

- Before the reviews: the tone following the first player only (`withSeveralPlayers…`); the tone ignoring the pull (`theGravityToneIsLow…`); the engine not ducked, and a thump in every frame of a wave (`aPressureWavePassing…`); the layers ignoring the mood, and the music at the effects' volume (`theLevelsPiecePlays…`, `theVolumeOfTheMusic…`); a mission's change of music ignored (`aMissionChanges…`); a mission allowed to play a loop (`MissionNamesTest`); the level's music ignored by the game (`theLevelChoosesTheMusic…`); the battle not held after a fight (`theLayersFollowTheSituation…`); the speed tone ignoring the soft limit (`aSlingIsHeard…`); the duck jumping to the top of a stronger wave (`aWaveDucks…`).
- The reviews' faults that had passed, planted again after the fixes, each caught: W4b, a wave measured from the first ship and not the camera (five tests, among them `inASplitScreen…`); W7, only the first camera (`inASplitScreen…`); W8, the tones not ducked, W9b, effects already playing never ducked, and W14, the sound of a coming wave not ducked (`everyOtherSoundDucks…`); W10, the thump always at full (`theThumpIsAsStrong…`); G2, a destroyed player's ship setting the tone (`aDestroyedPlayersShip…`); M5, a fight not bringing tension (`aFightBringsTheTensionToo`); M6, any ship's hit a fight (`theSituationIsReadFromTheWorld…`); M8 and M8b, the music and the effects ignoring the volume of everything (`theVolumeOfEverythingScalesEverySound`).
- Faults of this round's own fixes, each caught: the pitch not held to the port's range (`aDuckNeverTakes…`); a tone's low pitch allowed below 1, and the duck's pitch unbounded (`theSoundsValuesCannot…`); a mission allowed to play a sound whose parameters say it loops (`MissionNamesTest`, `aMissionChanges…`).
- In the check, the planted sounds are: too loud, off zero, a loop with a seam, a click at the start and at the end, the wrong length, rate, channels and bits, and not a WAV file.

## Requirements

- `klar`: FX_R10.04.32, by the tests above as its text reads; FX_R10.04, whose last choice of the table was FX_R10.04.32 (`0068`); FX_R15.11, which waited only for the music; FX_R15.07, which waited for the music, now with the volume of everything shown on the effects, the engine and the music.
- `pågår`, with `manuell: docs/waves/W9/grindrapport.md`: FX_R15.04, FX_R15.05 and FX_R15.06. Their texts ask for a tone that is heard, a thump that is heard, and layers that are calm, tense and like battle. The tests show the signal; only a person can say it is heard as asked. The questions are written in that file, for W9's human check; each is `klar` when the customer has signed there.
- FX_R14.15 is `pågår`: its sound half is built, its visual half is part C's. FX_R16.06 stays `pågår` (resolution and language are part B's).

## The reviews

The requirements audit and the architecture review of part D (in the coordinator's scratchpad, not in the repository) found:

- **Taken:** the three heard requirements back to `pågår` with a human check (above); every other sound ducked, and every camera, with tests; tests for the destroyed player's ship, the thump's strength, a fight bringing tension, and what counts as a fight; the volume of everything on music and effects; the note written once (the squash); the port's range held in one place, checked by the test's recording port and bounded in the values; `moduler.md`'s rows; the tones' low pitch checked; the table in `LevelV8ToV9`; the loops read from the parameter files; `*.wav binary` in `.gitattributes`; `LevelV8ToV9`'s Javadoc; `README.md`'s W7 row.
- **Left, as allowed:** `MusicDef.id` is not checked against `LevelDef.MUSIC` (it only seeds the noise); the pieces fading out are not bounded, so more than about four changes of music within the fade would ask for more than 48 sources; the speed tone holds a source at volume 0 under rules without a soft limit; the mission editor offers sounds and music whatever the action's option, and the game refuses the wrong kind at start; `AudioDirector.music()` and `MusicMood.layer()` have only tests as callers; no `archtest` rule keeps `Math` out of the synthesis; a wave is recognised between frames by its centre, push and reach; the hook does not yet refuse a change to a note that stands; `sim`'s test of the action names the music `tension`, which is no piece.
- **The tests' order.** The first tests of the part were written before the code but first run after it; the planted faults stand in for the red run. In this round, each new test was seen to fail with the review's fault planted, before the fault was taken out again.

## What only a person can judge

Everything about how it sounds. The builder cannot hear. The tests show which sound plays, when, how loud and how high; not whether the gravity tone is felt or only drones, whether the thump and the duck feel like a wave passing or like a fault, whether the three pieces are music anyone wants to hear or how their layers sit together, whether a layer coming in at 900 e is too early or too late, or whether the speed tone is welcome or tiring. These go to W9's human check, "Ljud och känsla". Every value above is in `data/audio.json` or in the parameter files, and `./gradlew sounds` remakes the files.

Not tried on the window program: three looping layers started in one frame are assumed to stay together because they are of one length and one rate; the smoke run shows only that sounds start.

## Consequences

- The repository gains nine music files of 0.3 to 0.56 MB each, 4.0 MB together, and each change of a piece's parameters changes them again.
- Level format 9 is W9's and not frozen; parts after this one add their fields to it with a line of this migration, to the 17 shipped levels of version 9 and to the version 9 sample. A level saved in version 9 between parts, such as a player's own in a play test, is refused once a later part adds a field it lacks; W8's one version accepted the same (`0083`).
- A mission or a level of another game that names music a later version drops would be refused; the list grows only.
