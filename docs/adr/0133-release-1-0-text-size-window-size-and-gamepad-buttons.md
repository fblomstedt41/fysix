# 0133 Release 1.0: the text size everywhere, the window's size and the gamepad's buttons

**Status:** in force. 2026-12-21, release 1.0, stream B. Written in English, as the release's documents are. It changes `clientcore.api` (`EditorSession`, `LabSession`, `ScreenLayout`), and grows with the stream's commits.

## Context

The release closes the requirements whose part was still missing in the code (`docs/release/1.0/lage.md`). Stream B's are the player's: the text size of the settings in the editor's panel and the flight lab (FX_R16.15), the window's size in the settings (FX_R16.06), the gamepad's buttons bound anew (FX_R02.05) and a match behind the main menu (FX_R16.13).

## 1. The text size in the editor's panel and the flight lab (FX_R16.15)

The settings' text size (75 % to 200 %) held in the menus and the displays, not in the editor's panel or the lab.

- **The editor's panel.** `EditorSession.textScale()` is the settings' size when the editor was opened, at most `ScreenLayout.EDITOR_MOST_SCALE`, 1.5. `ScreenLayout.editorScale` and `editorPanelWidth` give the panel's size and width: the panel, 400 px at the standard size, grows with its text, so every row fits as it does at the standard size (`EditorPanelFitTest` stays true at every size). At 200 % the panel would take 800 of the smallest window's 1024 px and leave the canvas too little; 150 % leaves it 424 px. `client-gdx` loads VisUI's skin with the interface's font at that size (`EditorSkin.load(double)`, `InterfaceFont.standard(float)`), and makes the skin anew when the size changed since it was loaded.
- **The flight lab.** `LabSession.Environment` has the settings' text size (a constructor without it keeps the standard size), and `LabSession.drawing(width, height)` places the lab's text, the measurements, the tuning panel and the key help or, stopped, what stopped it, as `client-gdx`'s `LabInterface` placed it before, at the settings' size, as large as the window holds every line. `LabInterface.paint` draws the drawing; its old methods that placed the lines are gone. The desktop program passes the settings' size to the lab and to the editor's skin.
- **Shown by** `TextSizeEverywhereTest` in `client-core`: the editor's size follows the setting up to 150 %, the panel grows with it and leaves the canvas more than 40 % of the smallest window; the lab's text grows with the setting, and at every size, with the panel open or closed, in 1280 × 720 and 1024 × 640, no line passes the window's edge or lies over another.
- **Only in the window:** how VisUI lays the larger font out in the panel's widgets, and whether it is pleasant to read. The render probe's editor picture is drawn at the standard size and does not change.
