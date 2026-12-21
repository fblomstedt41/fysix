# 0135 An error in the game loop, and what the release re-audit built

**Status:** in force. 2026-12-21, release 1.0, stream C (the re-audit). Written in English, as the release's documents are. It changes the behaviour of one `api` class, `clientcore.api.GameSession`, without changing its signatures, and the radar's ship marks in `clientcore.internal.Radar`. It adds two architecture rules.

## Context

The release re-audit (`docs/release/1.0/omrevision.md`) went through the requirements still marked as in progress and asked of each what part no test shows. Three parts were missing in the code:

- **FX_R19.06** asks that an error in the game loop is logged and leads back to the menu instead of ending the program. `GameSession.frame` called the flow without a catch: a `RuntimeException` anywhere in a frame went up through `client-gdx` and ended the program.
- **FX_R03.03** asks that a ship's size decides how it shows on the radar. Every ship had the same mark, 4 reference pixels, whatever its class.
- **FX_R18.02** and **FX_R18.15** had no check: that the libGDX modules reach the platform only through libGDX, and that the editor's interface is built with scene2d.ui and VisUI.

## Decision

### An error in a frame (FX_R19.06)

`GameSession.frame(seconds)` catches a `RuntimeException` from the frame and hands it to `GameFlow.fail`. So does `GameSession.panes(width, height)`, for an error while the panes are made, and it then returns no panes. `fail`:

- logs the error at `ERROR` with the message "ett fel i spelslingan" and the exception, but not again while the same message repeats frame after frame, so that a fault that comes back each frame does not fill the log;
- stops every sound, lets go of the match, the editor and any test play;
- goes to the main menu, which tells the error among its notices with the existing text `problem.error` ("Fel: {0}" / "Error: {0}"), so no new text key is needed.

A match lost this way is not recorded and gives no results: what failed cannot be trusted to be told. An `Error` (out of memory, a stack overflow) is not caught: the program cannot be trusted to go on after one. The failure screen for a shipped file that cannot be read (FX_R07.10, FX_R19.05) is unchanged.

### The radar's ship marks (FX_R03.03)

A ship's mark on the radar grows with its size, measured from the smallest ship in play: its radius is `SHIP` (4 reference pixels) times the square root of the ship's radius over the smallest ship's radius, so that the mark's area follows the ship's, and at most `LARGEST` (2) times the smallest's. Two ships of one class keep today's marks. A mother ship keeps its own mark (`MotherMarks`).

The two numbers are interface layout, as the radar's other sizes (`MARGIN`, `ARROW`, the gates' and goals' dots) are, and stand beside them in `Radar`.

### Two architecture rules

- `ArchitectureRules.platformOnlyThroughLibGdx` (FX_R18.02): code in `client.gdx` and `desktop` depends on nothing in `java.awt`, `javax.swing`, `javafx`, `org.lwjgl`, `javax.sound` or `javax.imageio`. LWJGL is reached through libGDX's own backend classes (`com.badlogic.gdx.backends.lwjgl3`), which the rule allows. No use in the game is exempt: none was found.
- `ArchitectureRules.editorWidgetsFromVisUi` and `uiLibrariesMissing` (FX_R18.15): the editor package uses VisUI and scene2d, and makes no widget of scene2d.ui's own; scene2d.ui's `Skin`, which VisUI loads, is allowed.

Each rule is run once against planted classes in `archtest.planted.gdx` and `archtest.planted.editor`, with one planted violation per ban, reported by name, as the other rules are.

## Consequences

- `docs/arkitektur/granssnitt.md`: the row of `GameSession` names the behaviour.
- Reference images with ships of different classes on the radar change: the larger ship's mark is larger. Images with one class are unchanged.
- The tests: `GameLoopErrorTest`, `RadarShipMarkTest`, `ArchitectureTest.theLibGdxModulesReachThePlatformOnlyThroughLibGdx`, `thePlatformRuleCatchesEveryPlantedWayPastLibGdx`, `theEditorsInterfaceIsBuiltWithScene2dAndVisUi` and `theEditorRulesCatchAPlantedInterfaceBuiltWithoutVisUi`.

## Addendum, 2026-12-21: the release's fix round (stream H)

The architecture review of release 1.0 (`docs/release/1.0/arkitektur.md`, findings 1 to 3) found these gaps, mended here.

- **`GameSession.demoPanes`** has the same guard as `panes`: an error while the panes of the duel behind the main menu are made is handed to `GameFlow.fail`, and no panes are returned. Because the duel would start again on the next level and fail again, an error while it is played also stops it for the rest of the session; the main menu goes on without it.
- **What is logged, and when again.** `fail` compares the error by `toString()`, its class and message, not by the message alone, so two different errors with the same message, or with none, are both logged. The last error logged is forgotten once a frame goes through without one (`GameFlow.wentThrough`, called by `GameSession.frame`), so the same fault met again later in the session, in a later match, is logged again. A fault that comes back every frame is still logged once.
- **What the main menu says.** The notice gives the error's message, or its class when it has none, never "null".
- **`uiLibrariesMissing`** has a planted fault for each of its two parts: `planted.editor.PlainEditor` lacks VisUI, and `planted.visonlyeditor.VisOnlyEditor`, which uses a stub of VisUI's label and nothing of scene2d, lacks scene2d (`ArchitectureTest.theEditorRulesCatchAPlantedInterfaceBuiltWithoutScene2d`). The fixture's package does not begin with `editor`, because the rule takes a root by its prefix.
