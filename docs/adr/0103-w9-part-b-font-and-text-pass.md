# 0103 W9 part B: the font and the text pass

**Status:** being written on branch `w9-b`; in force when part B is merged into `w9`. 2026-12-10, wave W9, part B (`0099`). Written in English at the customer's request. Changes `clientcore.api`'s `TextMetrics` (the font's file, size, letters and advances). Grows with the part's commits.

## Context

`0099` gives part B the menu and text pass the customer asked for on 2026-12-09, and the font the customer wrote of the same day ("JAg vill också att vi använder en lämplig font för text"). The five requirements of the pass are proposals the customer has not confirmed (origin `Obekräftat`): FX_R16.16 to FX_R16.20. Until now every text was drawn in libGDX's built-in `lsans-15`, scaled up for larger windows and text sizes: blurry when scaled, and without `²`, which the painters wrote as a plain 2.

## Decisions

### The font (FX_R16.17)

**Titillium Web SemiBold**, under the SIL Open Font License 1.1. The builder's choice, open to the customer, who named no font.

**How it was chosen.** Eleven files of eight free families were fetched from Google Fonts' repository on GitHub (`github.com/google/fonts`, folder `ofl/`) and one family from its own (`github.com/sevmeyer/oxanium`): Titillium Web, Oxanium, Share Tech, Exo 2, Chakra Petch, Electrolize, Aldrich and Rajdhani, each with its OFL text. Each was checked for the letters the game's texts use (å, ä, ö, `²`, ×, −, –, …) and for digits of one width in its default figures, which FreeType draws (it applies no OpenType features, so a font's tabular figures behind a feature do not count):

| Font | Missing | Digits of one width |
|---|---|---|
| Titillium Web (Regular, SemiBold) | only the soft hyphen | yes |
| Oxanium (Medium) | none | yes |
| Share Tech | none | yes |
| Exo 2, Chakra Petch, Electrolize, Aldrich | `…` (Electrolize), else none | no |
| Rajdhani | `²` and other raised digits | no |

The four with tabular digits, Titillium Web Regular and SemiBold, Oxanium Medium and Share Tech, were set side by side in style B's colours on its ground, as a menu, a display of four players and a line of the letters, at 16 and 24 pixels, with and without a rough glow (`docs/waves/W9/font-samples/fonts-plain.png` and `fonts-glow.png`, made outside the game with Java's own text drawing; the sizes are the fonts' em, so Titillium Web, whose capitals are tall for its em, stands larger than the others). Titillium Web SemiBold was chosen: open shapes that read at the smallest size, strokes heavy enough to keep their shape under the glow, a slightly square, technical cut that suits B's vector look without the squared letters of Oxanium, which read less easily in the long lines of a briefing or a field's help, and Share Tech, which is narrow and small at the same size. Titillium Web was made at the Accademia di Belle Arti di Urbino.

**It ships with the game:** `assets/fonts/TitilliumWeb-SemiBold.ttf` and its licence `assets/fonts/TitilliumWeb-OFL.txt`, unchanged, both listed in `docs/material.md`. The licence allows the font to be bundled with software and sold with it, as long as the licence travels with it and the font is not sold alone.

**How it is drawn.** libGDX's FreeType extension (`gdx-freetype`, the same version as libGDX, with its native code for Windows, Linux and macOS in `gdx-freetype-platform:natives-desktop`) makes the font from its file at each whole pixel size the interface is drawn at (`InterfaceFont`), so that each size is drawn sharp at one texture pixel per screen pixel, not a small font scaled up. The standard size is 15 pixels (`TextMetrics.SIZE`), the size of the old font, so that lines keep their length; a line is 18 pixels high, as before. The eight sizes used last are kept made.

**What the logic counts is what is drawn.** `TextMetrics` holds each letter's advance: the font's own, unhinted, at 15 pixels, rounded to a whole pixel. The painters place each letter by these advances times the text size (`InterfaceFont.place`), not by the font's own hinted advances at the size drawn, and round each letter to a whole pixel. So a text's width at any size is its width in `TextMetrics` times the size, to within a pixel; the editor's panel, which VisUI lays out by the font's own numbers, gets the font at the standard size with these advances (`InterfaceFont.standard`). Pairs of letters are not kerned. The letters made are those of Latin-1 the font has and fourteen more the texts use or may use: dashes, quotes, the bullet, the ellipsis, the minus, the euro and three signs of comparison (`TextMetrics.LETTERS`); a letter outside them is drawn as the font's mark for a missing letter and counted as wide.

`²` is now drawn as `²`: the stand-in that wrote it as a plain 2 is gone from the painters and the editor.

## Tests

`InterfaceFontTest` in `client-gdx` reads the font file with FreeType, without a window (FX_R16.17):

- the font and its licence are under `assets/fonts`, and the licence is the OFL naming the font's makers;
- every letter of `TextMetrics.LETTERS` is in the font, and its advance in `TextMetrics` is the font's own unhinted advance at 15 pixels, rounded; a letter the font lacks counts as the font's mark for one;
- the font has å, ä, ö, Å, Ä, Ö, `²`, ×, −, – and …, and its ten digits have one advance;
- every letter stands within its line: no higher than four pixels above the capitals, no lower than a line height below them.

| Fault planted | Caught by |
|---|---|
| `a` one pixel wider | `everyLetterTheLogicCountsWith…` |
| the line 12 pixels high | `everyLetterStandsWithinItsLine…` |
| the missing mark 11 pixels wide (the old font's) | `everyLetterTheLogicCountsWith…` |
| `1` one pixel narrower | `everyLetterTheLogicCountsWith…`, `theFontHasTheSwedishLetters…` |

A line 14 pixels high was planted too and not caught: every letter of the font stands within 14 pixels, so the test does not hold the line to 18; 18 is a choice of spacing, not the font's.

Every other test of the client logic passed with the new numbers unchanged: the new font's letters at 15 pixels are within a pixel or two of the old font's.
