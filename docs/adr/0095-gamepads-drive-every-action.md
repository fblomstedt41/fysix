# 0095 Gamepads drive every action

**Status:** in force. 2026-12-10, wave W8, the gate. Written in English at the customer's request. Changes `clientcore.api`: `GamepadState` carries the pad's stick, triggers and buttons instead of actions (new components), the enum `PadControl` is new, `InputMapper.gamepadControls` and `InputMapper.heldPadControls` are new, and `InputMapper.gamepadDrives` is now true for every action of a player on a gamepad. Adds fifteen texts to the interface's text files (`assets/text/sv.json`, `en.json`; the format stays version 1). No other file format changes. **The layout is the builder's choice, open to the customer.**

## Context

Preparing W8's play test, the play-test leader found (protocol of the gate, section 14, N1, a Defect) that a gamepad drove only six of the twelve actions of `Action`: the left stick turned, the right trigger gave gas, A or RB fired, B or LB was the ability, Y zoomed out fully, and Start or Back paused. `GdxGamepads` chose those buttons and filled a `GamepadState` of actions (`fire`, `ability`, `zoomFull`, `confirm`, `back`); `InputMapper.gamepad` passed on only those three, and its list `GAMEPAD_ACTIONS` named no `RETRO`, `SECONDARY`, `TETHER`, `ZOOM_IN`, `ZOOM_OUT` or `MAP`. So a player on a gamepad could not fire the second weapon (the Scout's missiles, the Bomber's mines, the Fighter's and the Defender's bombs), hook the ball in Boll or carry cargo, turn the nose against the travel, zoom step by step or see the map. The shipped settings put players 3 and 4 on gamepads, so four people at one computer, the plan's check for W8, could not play every mode fully (FX_R02.06, FX_R13.10).

`0034` had already said that `GamepadState` was not frozen, and that it should carry the pad's buttons and sticks, with `InputMapper` tying them to actions, once the buttons were to be changeable (the rest of FX_R02.05, W9). This note makes the first half of that now; the second half, buttons chosen in the settings, is not done.

## Decision

### The layout

For a standard gamepad as libGDX's `ControllerMapping` names it (an Xbox pad's names; on a PlayStation pad A is Cross, B Circle, X Square, Y Triangle, LB and RB L1 and R1, LT and RT L2 and R2, Back is Share or Select):

| Action | Gamepad | Before |
|---|---|---|
| Turn left and right (`Sväng vänster`, `Sväng höger`) | left stick: sideways when turning, the direction when pointing | the same |
| Thrust (`Gas`) | right trigger (RT), without steps | the same |
| Nose against the travel (`Vänd mot färden`) | press the left stick (L3), while it is at rest | none |
| Fire (`Skjut`) | A or RB | the same |
| Ability (`Förmåga`) | B or LB | the same |
| Second weapon (`Andra vapnet`) | X | none |
| Tether (`Vajer`) | left trigger (LT), pulled past half | none |
| Zoom out fully (`Zooma ut helt`) | Y | the same |
| Zoom in (`Zooma in`) | d-pad up | none |
| Zoom out (`Zooma ut`) | d-pad down | none |
| Map, while held (`Karta`) | Back | Back paused |
| Pause in a match; back in the menus | Start | Start or Back |
| Choose in the menus | A | the same |
| Step through the menus | left stick | the same |

Why this layout:

- **Nothing a gamepad player had moves**, except Back. The stick, the throttle, A/RB, B/LB, Y, A in the menus and Start are as before.
- **X for the second weapon:** the face button beside A. With the thumb on X the first weapon is still on RB, so both can be fired at once.
- **LT for the tether:** the one trigger that was free, opposite the throttle, so a ship can give gas and hook a load or let it go at once (towing needs both). The tether hooks on a press and lets go on the next (`Tethers`), so a trigger read as a button, past half, does what the key does.
- **The left stick's press for the turn against the travel:** no face button or bumper was free, and the turn belongs to the steering stick. It acts only while the stick is at rest: when turning, a turn of the stick wins, as a turn key wins over the retro key on the keyboard; when pointing (the shipped steering for players 3 and 4), a direction of the stick wins. Not the stick pulled down: when pointing, down is a direction.
- **The d-pad up and down for the zoom steps:** up is nearer. The d-pad does nothing else in a match or in the menus.
- **Back for the map:** the map is shown while held, and Back was the one button left near the middle. Pause needed only one of the two buttons it had; Start keeps it. Back no longer goes back in the menus or pauses; Start does both.

Not chosen: the second weapon on LT and the tether on X (the second weapon is fired more often than the tether is pressed, and the face button is nearer the thumb on A); the tether on B or LB (they are the ability's); the menus on the d-pad as well (not needed for the fix; can be added).

### Where the logic lives

`GdxGamepads` only reads: the left stick, the two triggers (SDL's axes 4 and 5, or the L2 and R2 buttons where a pad gives those as buttons), and eleven buttons, into `GamepadState(stickX, stickY, leftTrigger, rightTrigger, buttons)`. `GamepadState` refuses a button set that names the stick or a trigger, which the numbers give. `InputMapper` holds the layout (one table from action to controls, either of which drives it), the menus' use (A chooses, Start goes back, the stick steps), and what counts as down (a button held; LT past half; RT and the stick past the dead zone of 0.2 for the key tester). `InputMapper.gamepadControls(player, action)` gives the controls of a player's gamepad for an action, empty for a keyboard player; `heldPadControls(pad)` gives what is down on a gamepad. `gamepadDrives` stays, now true for every action of a gamepad player. The turn against the travel is one helper for the keyboard and the gamepad, as the keyboard had it.

### Where the controls are shown

- **The controls menu** (`Inställningar`, `Styrning, spelare n`) shows, for a player on a gamepad, each action's controls by name, such as `A / RB`, `RT`, `tryck vänster spak`, `LT`, `styrkors upp`, `Back` (FX_R02.07). Before, it showed `handkontroll 1` for the six actions a gamepad drove and `–` for the rest.
- **The key tester** (`Tangenttestare`) shows, under the keys held, one line per gamepad with something held, such as `Handkontroll 1: vänster spak  LT  X`: the stick when tilted, a trigger when pulled, the buttons held. Start leaves the tester, so it is never shown held.
- The names are texts (`pad.*`, `keyTest.pad`) in both languages; the Swedish ones are `vänster spak`, `tryck vänster spak`, `styrkors upp`, `styrkors ned`, and the pad's own letters (`A`, `RB`, `LT`, `Back`, `Start` …).
- **Not changed:** the menus' help lines name the keyboard's keys (`Enter väljer`, `Esc tillbaka`) and do not name Start or A. Changing them would move every reference image of a menu; it is left for W9's menu and text pass.

## Tests

In `client-core`, fast:

- `InputMapperTest.everyActionAKeyboardPlayerHasReachesTheShipFromAGamepad` (FX_R02.06): for each of the twelve actions, a gamepad player (player 3, turning) presses its control and the action reaches what the match asks for: the turn, the thrust, the nose straight back against a moving ship's travel, the fire, ability, second-weapon and tether bits of `PlayerInput`, and the view's actions held and pressed; no other action of that player and nothing of the other players is held, and let go, the input is idle. Then RB and LB, the second buttons; Back does not pause; and for player 4, pointing, the stick's press turns the nose back while the stick is at rest and the stick's direction wins. The loop runs over `Action.values()` with an exhaustive switch, so a new action does not compile until the test says how a gamepad drives it. It was run before the new mappings were added and failed at `RETRO`.
- `GameSessionTest.aPlayerWithAGamepadIsShownTheControlOfItsGamepadForEveryAction` (FX_R02.07), replacing `aPlayerWithAGamepadIsShownItsGamepadForWhatItDrivesAndNothingForTheRest`: the controls menu of player 3 names each action's control. Run before the menu was changed: it failed (`handkontroll 1`).
- `GameSessionTest.theKeyTesterListsTheControlsHeldOnEachGamepad` (no requirement: FX_R16.14 is about the keyboard's keys): the tester's line for gamepad 2. Run before the tester was changed: it failed.
- Changed: the gamepad tests of `InputMapperTest` build the new `GamepadState`; `aGamepadsBackButtonHeldDownPausesOnce` is `aGamepadsStartButtonHeldDownPausesOnce`; the menus' test presses Start; `everyKeyCanBeChangedPerPlayerAndTheMenusShowTheKeysInForce` asserts that a gamepad drives the retro. `TextWalkTest` presses a gamepad button in the key tester, so the walk reaches `keyTest.pad`; `pad.start` is listed as not reached (above).

### Faults planted

Each alone on the finished code, from a copy of the file put back after, with `InputMapperTest` and the two `GameSessionTest` tests run:

| Fault | Failed |
|---|---|
| no control for `TETHER` | every-action test (`TETHER`), the menu test (`LT` / `–`) |
| no control for `SECONDARY` | every-action test, the menu test |
| no control for `MAP` | every-action test (not held), the menu test |
| no control for `ZOOM_IN` | every-action test, the menu test |
| no control for `RETRO` | every-action test, the menu test, `everyKeyCanBeChanged…` |
| the retro ignored when pointing | every-action test ("pointing, the stick at rest") |
| Back pauses instead of Start | every-action test ("Back shows the map"), the menus' test, `aGamepadsStartButtonHeldDownPausesOnce` |
| RB no longer fires | every-action test, the menu test (`A`) |
| the menu shows the device again | the menu test (`handkontroll 1`) |
| the key tester leaves out the gamepads | the key tester test |

## Requirements

- **FX_R02.06** ("Två spelare ska kunna dela ett tangentbord, och upp till fyra ska kunna spela lokalt med handkontroller") stays `pågår`. The new test shows a part: every action is reachable from a gamepad through the mapper. That four people can play with real gamepads on this computer is for the play test.
- **FX_R02.07** (`klar`): the menu test is the requirement's for a gamepad player.
- **FX_R13.10** (`klar`) is not re-tagged: its tests show the ships and weapons offered in the setup. This fix removes the gap the play-test leader found for gamepad players; that it holds in play is for the play test.

## Reference images

No reference image should move, and none was rendered. No render probe opens `Inställningar`, a player's controls or the key tester, and none feeds a gamepad (`GdxGamepads` is called only by the desktop program). The text files only gained keys. The keyboard's turn against the travel is the same rule moved into a helper.

## Consequences

- **Back no longer pauses or goes back in the menus;** Start does both. A player who paused with Back sees the map instead.
- The gamepad's buttons cannot yet be changed in the settings (the rest of FX_R02.05, `0034`); the settings format has no buttons. The layout is one table in `InputMapper`.
- The play test's protocol (part 1, the table of the four seats' controls, and N1) describes the old layout and should be brought up to date before the play test.
- A pad whose standard mapping libGDX does not know (`ControllerMapping` gives a button as undefined) gives that button as never pressed.

## What a person must check with a real gamepad

The protocol's part 1, with this layout:

1. In `Inställningar`, `Styrning, spelare 3`: does every row name a control, and are the names the ones on your pad? (On a PlayStation or Nintendo pad they differ; say whether the Xbox names are clear enough.)
2. In `Tangenttestare`, hold A, X, LB, LT and the stick at once: does the line `Handkontroll 1: …` show each?
3. In a match, each action once on a gamepad: fire with A and with RB, the ability with B and LB, the second weapon with X (a Scout's missile, a Bomber's mine, a Fighter's or Defender's bomb), the tether with LT in Boll (hook the ball, pull again to let go) and on a mission with cargo, the map on Back while held, the zoom steps on the d-pad, full zoom on Y, and the nose against the travel by pressing the left stick while it is at rest, both when turning and when pointing.
4. Start pauses and resumes; Back does not pause.
5. How it feels: does pressing the stick for the retro turn the ship by mistake, or come by mistake when the stick is pushed hard? Is LT for the tether easy to find in Boll? Would you choose other buttons?

I have no gamepad here and pressed none of this. The left trigger is read from SDL's axis 4, next to the right trigger's axis 5 that the code already read; the buttons from libGDX's desktop mapping (`JamepadMapping`, read in its class file, where L2 and R2 are undefined because the triggers are axes). None of it was seen on a pad.

## Checks run

`./gradlew spotlessApply kravGenerate quick`, and `client-core`'s tests `InputMapperTest`, `GameSessionTest`, `TextWalkTest`, `LanguageTest`, `ListsFitTest`, `ProfilesTest`. No `check`, no slow test, no render test.
