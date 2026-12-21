# W9 image review (bildgranskare), round 3: the menus in the cockpit look

Branch `main`, commit `dadfb739` ("menus composed in the cockpit look, in panels and cards"). This round judges the 13 references that change because of it. The reasons are in `docs/adr/0125`. The customer's choice is in `docs/adr/0123`, and the chosen sketch is `docs/waves/W9/utseende-2/full/cockpit-menu.png` and `cockpit-setup.png`.

## What was done

- **Rendered myself:** `./gradlew :client-gdx:renderProbe --rerun` in a clean worktree of `dadfb739` (in the scratchpad, removed afterwards), on this Mac (macos-aarch64). Exit code 0.
- **Compared with the lead's render** (`scratchpad/render-0125/`, rendered twice by the lead): all 13 images are **byte for byte the same** as mine. The render is repeatable.
- **Compared all 56 references** with my render (`cmp`). 43 are identical. Exactly the 13 named here differ.
- **Measured where they differ.** In the three menus over a match (`game-pause`, `game-results`, `game-team-results`) every changed pixel lies left of x = 443, 695 and 643. The other half of the split screen in `game-pause` and the world right of the result panels are unchanged.
- **Looked:** at each old and new image as a whole picture, at the two sketches, and at enlarged crops:
  - the start button and the key help (`game-setup`);
  - the empty players' cards (`game-setup`);
  - the selected rows (`game-setup`, `game-tournament-setup`);
  - the end of the title's rule (`game-results`).
- **Measured contrast** of the setup's texts against the background (6, 4, 15), with the brightest pixel of each text.
- **Read:** `MenuLook.java:295` (when the arrows are drawn); `SettingsEditor.java:110` and `DuelSetup.java:1010` (rows marked `SETTING`); `TournamentMenu.java:80–103, 129–137` (the tournament setup's rows and how left and right change them); `GameFlow.java:1572`.

## The 13 renders, one line each

| Image | Verdict | Why | SHA-256 of the render |
|---|---|---|---|
| `game-menu.png` | approved | As sketch B: "FYSIX 2" in Audiowide with the rule, yellow mark and dot; eight rows in capitals in a rounded panel; "SPELA" in the lit band with the dot; key help as two keys. All text whole and inside. The world behind is unchanged. | `a7e8117c85eccda2093b80fdc3fea1a65d31fc84c6a230905acd063e37ae51c8` |
| `game-setup.png` | approved | The match panel ("MATCH", four rows, "LÄGE" lit with "◂ Duell ▸") and the description under it. Four player cards in the players' colours: 1 green and 2 yellow with lives, ship and bombs; 3 and 4 dimmed, one line, "ingen". "STARTA" is a button above the key help, with about 10 px between them. No text overlaps. "SKEPP" replaces "skepp och utrustning" as `0125` says. See N1, N2, N3. | `d069b2378b0c06acbc4e7b7b5657ea675ed7a9e1c1ab125466ca945c8e65df33` |
| `game-setup-bomber.png` | approved | As `game-setup`, with player 1's "SKEPP" lit: "◂ bombare, efterbrännare ▸" fits inside the card with the arrows, clear of the label. "MINOR 2" is in place of bombs. | `51221b48372485f9a0a939b908cd038756a0811c3eec3abd17a6f0996ddaea8b` |
| `game-team-setup.png` | approved | Seven match rows, "SKEPP ◂ 16 ▸" lit. The long description wraps evenly to the panel's width (six lines) and ends well above the button. The players' "liv" rows (no value, not chosen) are left out, as `0125` says. See N4. | `e5da1aab880af648f8240a8b1478f8a721196e45d712cfa9b33bbbef101e0b6f` |
| `game-campaign.png` | approved | The list, as `0125` says for a mission's setup: ten rows in one panel, "LÄGE ◂ Uppdrag ▸" lit, the rows that cannot be chosen grey. The campaign stands beside it, whole, and ends at x ≈ 1194. The description wraps to the panel's width. | `a84094ca3daea2021c48ecfa75fc14d06dcac14dba3402fdd1730f96a4ed6f8c` |
| `game-briefing.png` | approved | Title (wider, rule follows), one lit row "STARTA UPPDRAGET", the line below, the key help as two keys. See N7. | `c894c580b82fae30631b890b350ae4345a639f53674711f427e3b4c253f45635` |
| `game-pause.png` | approved | Over a split-screen match: the backdrop is wider (to x ≈ 420) and the menu reads clearly on it. "FORTSÄTT" lit. The right half is unchanged. | `14b5f89cb8b5b6bfd00f4eccd9bf75db0f0310764f7a9af9e5def0b60a879cac` |
| `game-results.png` | approved | Over the world: the long title is whole, two rows, "FLYG IGEN" lit. The text and the table moved down 57 px and are unchanged and inside the backdrop. See N6. | `548cedecbd48d026fe4098fad84c6a357c4957aa6ba82c8460ca580d769b8619` |
| `game-team-results.png` | approved | "RÖDA LAGET VANN 3 - 2" whole, "TILL MENYN" lit, the table moved down and unchanged, all on the backdrop. The ships under the backdrop and the blue square right of it are unchanged. | `85aec1002439c17b8d75b60a8760a3d62cc92ef1ea0c3868ce42e5154f92cded` |
| `game-ranking.png` | approved | One lit row "TILLBAKA", the line and the table moved down and unchanged. | `43dada4404b4efe5159124600f37f6883389c8a20792b78670ad92fd9f74e1f4` |
| `game-tournament.png` | approved | Three rows, the longest "TILL MENYN, TURNERINGEN SPARAS" fits in its panel; "SPELA NÄSTA MATCH" lit; the table and the line under it unchanged. | `dd5691ebdd8384e4d054739f5dfad47b139cbfdf1e3fa293410972de574058d4` |
| `game-tournament-end.png` | approved | Two rows, "AVSLUTA TURNERINGEN" lit; table and "Turneringen är slut. Ada (bot) vann." whole. | `c8ce5df167e1e29d86a9d5bdc27d01a2a8ee4f288bac46871404bb7c56742984` |
| `game-tournament-setup.png` | **rejected** | The text is whole and the chosen row clear, but the difference is not wholly the intended one: "DELTAGARE 3 Bruno (bot)" is a row whose value left and right change, and it has no arrows. See B1. | `3bf4e8f12b3bd15d75bfed42b0dc54e9ed427eacfcb682bfcb0f12a0ef86d96a` |

The approved files are the ones the lead rendered to `scratchpad/render-0125/` at `dadfb739`, which my render reproduced exactly. The 12 approved can be installed in a `golden` commit with the SHA-256 values above. `game-tournament-setup.png` waits for B1.

## Checked in all 13

- **Text whole, inside and readable:** no text is cut, none passes an edge, and none overlaps another text or a frame. The weakest text is the empty player 4's name (N2).
- **The chosen row:** in every image exactly one row stands in the lit band, with the dot and yellow text. No `">"` marker is left.
- **The cockpit look per `0125`:** every title is in capitals in Audiowide with the rule; rows are in Audiowide in a rounded panel; text under and beside the rows is in Titillium; the key help is drawn as keys. A setting's chosen value stands between arrows in `game-setup`, `game-setup-bomber`, `game-team-setup` and `game-campaign`, but not in `game-tournament-setup` (B1).
- **Players told apart:** the setup's cards are in the players' colours (`PlayerLook.COLOURS`) and named by number. There is no shape per player in a card. The shapes of FX_R14.19 are on the ships in the match, and those images are unchanged.
- **Menus over a match:** in `game-pause`, `game-results` and `game-team-results` all text and panels stand on the dark backdrop. Only the end of one rule passes it (N6).

## Findings

### B1. The tournament setup's rows change with left and right but have no arrows. **Brist**

- **What:** `game-tournament-setup.png`, the lit row "DELTAGARE 3 / Bruno (bot)" (y ≈ 265). The value has no "◂ ▸". The key help on the same screen says "VÄNSTER/HÖGER ändra".
- **Where:** `TournamentMenu.java:80, 81, 83, 100` make the rows with the three-argument `MenuRow`, so their kind is `ITEM`. `TournamentMenu.change` (`:129–137`) changes level, rules, bot level and the entrants by left and right. `MenuLook.java:295` draws the arrows only for `SETTING`. Only `SettingsEditor.java:110` and `DuelSetup.java:1010` mark rows `SETTING`.
- **Why it matters:** `0125` defines `SETTING` as a row "whose value left and right change", and says such a row's chosen value stands between two yellow arrows. FX_R16.16 asks for the same look on every screen. Here the duel setup shows the arrows and the tournament setup does not, for the same kind of row. The arrows are what tells the player that left and right change the value.
- **For the image:** the fix changes this picture. I therefore do not approve it now. Render it again after the fix and have it reviewed.

### N1. Player 2's colour is the selection's yellow. **Notering**

- **What:** in `game-setup.png` player 2's card has a yellow frame, mark and "SPELARE 2" in yellow. The lit band is also yellow. The "STARTA" button has a yellow frame too, though it is not chosen. So up to three yellow things show at once.
- **Why it matters:** the customer said it was hard to see which row is chosen. The lit band still has a fill and a dot, which neither the card nor the button has, so in these pictures the chosen row reads clearly. No picture shows a row in player 2's card lit, or "STARTA" chosen. The sketch has the same colours, so this is the customer's chosen look.

### N2. The empty player 4's name has low contrast. **Notering**

- **What:** in `game-setup.png`, `game-setup-bomber.png` and `game-team-setup.png`, "SPELARE 4" (an empty place, dimmed) is at most (70, 62, 159). That gives about 2.4 : 1 against the background. "SPELARE 3", dimmed red, is 3.1 : 1; "ingen" is 5.9 : 1; the key help is 7.2 : 1. In the old picture the row was white.
- **Why it matters:** the row can be chosen, and the player chooses it to add a fourth player. I can read it at 1:1, but it is the weakest text in the 13 images. The sketch also dims an empty card, but in grey.

### N3. The start button stands at the foot of the window, far from the rows. **Notering**

- **What:** in the three setups, "STARTA" is at y ≈ 612–656, just above the key help. In `game-setup` that is about 300 px below the match panel's description. In the sketch the button is right under the description.
- **Why it matters:** `0125` says "at the foot of the first column", and this is one reading of that. Whether the player finds it, and how up and down move to it, is for a person in play.

### N4. "SKEPP" now names two different rows on the same screen. **Notering**

- **What:** in `game-team-setup.png`, the match row "SKEPP 16" (how many ships) and each player's "SKEPP jagare, efterbrännare" (ship and loadout) read the same. Before, they were "Skepp" and "skepp och utrustning".
- **Why it matters:** the rename is decided in `0125` ("Texts"). The cards keep the two apart, but the same word means two things. This belongs to FX_R16.18's review of wording, which is a person's to judge.

### N5. The settings in groups and the list's fallback are in no picture. **Notering**

- **What:** `0125` gives the settings six panels, and a list in larger text or in the smallest window. No reference image shows the settings, a menu at 150 % text, the smallest window or English. `MenuLookTest` and `ScreenFit` cover where those texts stand, but I have not seen them drawn.

### N6. The rule under a long title passes the result's backdrop. **Notering**

- **What:** in `game-results.png` the title's rule runs to x ≈ 656, and its dot is at (663, 84). The backdrop ends at about x = 618. The last 40 px of the rule and the dot stand straight on the world.
- **Why it matters:** the rule is a line, not text, and it is clearly seen on the dark world, so FX_R16.20's text backdrop is kept. Over a bright part of a level it could be lost. `Backdrops.menu` lays the panel round texts and panels, and not round the rule.

### N7. The briefing ends in a colon. **Notering**

- **What:** `game-briefing.png` says "Här lär du dig flyga, ett steg i taget:" and nothing follows. The old reference is the same, so it is not from this change. The campaign's description of the same mission goes on ("vrida, gasa, …").

## What only a person can judge

- Whether the menus now look thought through and good, and whether they are what the customer chose in sketch B. That is the customer's call (FX_R16.04, FX_R16.16, FX_R16.18, `grindrapport.md`).
- Whether the chosen row is easy to see while moving up and down, and with player 2's yellow card and the yellow start button beside it (N1).
- Whether the empty players' dimmed names, above all player 4's, are read well enough on a real screen (N2).
- Whether the start button at the foot is found and reached naturally (N3).
- The settings' panels, larger text, the smallest window and English, which no picture shows (N5).

## Verdict

12 of the 13 new renders are approved for installation with the SHA-256 values above. The change is the intended one: the cockpit look of `0125`, with text whole, inside the picture and not overlapping. `game-tournament-setup.png` is rejected until B1 is fixed and the image is rendered and reviewed again. No Hinder.

## Re-review, 2026-12-20: commit `233c9a52` (B1 and N2)

`233c9a52` ("arrows on every row left and right change, as the review") answers B1 and N2. The reasons are in the addendum of `docs/adr/0125`. Four images change with it. The lead rendered them at `233c9a52`, twice and byte-identical, to `scratchpad/render-233c/`. I did not render them again myself.

### What was done

- **Compared** each of the four with my round-3 copy (`render-0125/`) and with its current reference. All four differ from both, as expected. The other nine images in `render-233c/` are byte-identical to the ones approved above (`cmp`).
- **Measured where they differ from round 3:**
  - In `game-setup`, `game-setup-bomber` and `game-team-setup`, every changed pixel lies in the two empty players' cards (x 434–1033, y 202–335). The match panel, players 1 and 2, the start button and the key help are unchanged.
  - In `game-tournament-setup`, every changed pixel lies round the lit row (x 335–528, y 219–317).
- **Looked** at all four new images whole, and at the tournament's lit row enlarged.
- **Measured contrast** of the empty places' names against the background, with the brightest pixel of each text.

### Verdicts

| Image | Verdict | Why | SHA-256 of the render |
|---|---|---|---|
| `game-setup.png` | approved | "SPELARE 3" and "SPELARE 4" are now dimmed white, (142, 145, 159), at 6.5 : 1 (was 3.1 and 2.4 : 1). The cards keep their dimmed red and indigo frames, so the places are still told apart by colour as well as number. Nothing else changed. | `1cdb7ca3b5b32da486e1f018741e73192840f95b1130989ec1f00063c9981d6d` |
| `game-setup-bomber.png` | approved | The same change. The lit "SKEPP ◂ bombare, efterbrännare ▸" is unchanged. | `69f3f3bf719cd92f753a0337ca25fff83592bf9fda52ac69d1b8986f91307dcc` |
| `game-team-setup.png` | approved | The same change, at 6.5 : 1. "SKEPP ◂ 16 ▸" is unchanged. | `849cc60b82ff0daf567af05a06c4811db0919bf71b3c77b6d7a12386aa277588` |
| `game-tournament-setup.png` | approved | B1 is answered: the lit "DELTAGARE 3" now has "◂ Bruno (bot) ▸", as the duel setup has. The value and its arrows fit in the band, well clear of the label, and are whole. The other rows are unchanged. | `499a15b873dc52d7194426c503af54af0f1c31b4f12f9dcd3bc18bcb0c9045ff` |

### Still open

- **B1 is closed in the pictures. N2 is closed:** the weakest text in the 13 images is now the key help's words and "ingen", at about 5.9 : 1.
- **A profile's colour, keys and looks, and the controls' device and steering**, are now `SETTING` too. No reference image shows those screens, so I have not seen their arrows. This adds to N5.
- **The other notes stand:** N1, N3, N4, N6 and N7.

### Verdict

All four renders above are approved for installation with these SHA-256 values. With the nine approved in round 3, all 13 changed references from `dadfb739` and `233c9a52` are now approved. Those nine keep their SHA-256 from the table above. Install the four from this section, not their round-3 renders. No Hinder and no Brist remain from this round.
