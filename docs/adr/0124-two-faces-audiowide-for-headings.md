# 0124 Two faces: Audiowide for headings, Titillium Web for text

**Status:** in force. 2026-12-20, wave W9, before its gate. Written in English at the customer's request. It changes `clientcore.api`'s `TextMetrics`, an addition, and the game's files: one more font and its licence. It builds the font part of the customer's choice in `0123`.

## Context

`0123` records the customer's choice: Audiowide for titles, menu rows and the display, and an easy-to-read font for long texts. `TextMetrics` (`0070`, `0103`) knew one font and one table of advances. The table was typed by hand, and `InterfaceFontTest` held it to the font file.

## Decision

- **Two faces.** `TextMetrics.Face` is `BODY` (Titillium Web SemiBold, as before) or `HEADING` (Audiowide Regular, `fonts/Audiowide-Regular.ttf`). The faces have:
  - `font(Face)`, the font file;
  - `letters(Face)` and `HEADING_LETTERS`, the letters the painters make;
  - `advance(Face, char)`, `width(Face, String)` and `fit(Face, String, double)`;
  - `rise(Face)`, how far a letter may rise above the capitals: 4 px for the body, as before, and 5 px for Audiowide, whose accents rise 4.2 px.

  The old methods without a face are the body's and keep their meaning. `EXTRA` is now public, for the tool below.
- **The tables are written by a tool.** `./gradlew :client-gdx:fontTable -Pfont=<file> [-Pdigits]` runs `FontTable` (test sources). It reads the font with FreeType, the library that draws it, and writes each letter's unhinted advance at 15 px, rounded, with 0 for a letter the font lacks. Run on Titillium, it writes exactly the table typed before. The headings' table is its output for Audiowide with `-Pdigits`.
- **Digits of one width in the headings' face** (FX_R16.17: "siffror av samma bredd i HUD:en"):
  - Audiowide's own digits differ, from 5 px for "1" to 14 px. The table gives every digit the widest digit's advance, 14 px.
  - `InterfaceFont.place` sets a narrower digit in the middle of its room, in the headings' face only, so that "100" and "111" take the same width and look even.
  - The body's placement is unchanged, so no picture drawn in the body's face changes.
- **What Audiowide lacks.** Of the letters the interface makes, Audiowide lacks only ≤ and ≥, which no text of the game uses. A new test, `everyLetterOfTheGamesTextsIsInBothFonts`, holds every letter of `assets/text/*.json` to both faces, so that a text that gains a lacking letter fails. Before, no test held the texts to the font.
- **The painters.** `InterfaceFont` is made for a face. `TextPainter.lines(…, Face)` draws in either face, and its old `lines` draws in the body's. The editor's panel keeps the body's font (`InterfaceFont.standard()`).
- **The licence.**
  - `fonts/Audiowide-OFL.txt` ships beside `fonts/TitilliumWeb-OFL.txt`. The package's `packageContent` copies both, and `packageCheck` requires both.
  - The credits (`credits.font`, both languages) name both fonts, their makers, the licence and both files.

**Nothing is drawn in Audiowide yet.** Which text is set in which face is decided when the menus, the display and the radar are built in the cockpit look (`0123`, "What follows"). This note makes the face available and holds it to its file. So no reference image changes with it.

## Tests

| Test | Shows | Planted fault caught |
|---|---|---|
| `InterfaceFontTest.bothFontsAndTheirLicencesShipWithTheGame` (FX_R16.17) | both files and both licences, each naming its maker | the Audiowide licence file renamed: `NoSuchFileException … Audiowide-OFL.txt` |
| `…everyLetterTheLogicCountsWithIsTheFontsOwnAdvance…` (both faces) | every letter of each table is the font's own advance; the headings' digits are the widest digit's | 'A' in the headings' table made 14: "HEADING 'A' 65 expected 13 but was 14" |
| `…bothFontsHaveTheSwedishLettersTheRaisedTwoAndDigitsOfOneWidth` (both faces) | å ä ö Å Ä Ö ² × − – … in both; digits of one width in both tables | — |
| `…everyLetterStandsWithinItsLineAtTheStandardSize` (both faces) | each face's rise and foot | `rise(HEADING)` set to 4: À fails at 14.64 against 14.5 |
| `…everyLetterOfTheGamesTextsIsInBothFonts` (FX_R16.17) | every letter of every text file is in both faces | — |
| `CreditsTest` (FX_R16.13, FX_R16.17) | the credits name Audiowide, Titillium Web, the licence and both files, in both languages, at every size, in both windows | — |

`CreditsTest`'s second test read the rows into the text it checks. With the longer font line, the way back, "Tillbaka", came to stand in the middle of it in the smallest window at 200 %, and the check failed. The test now reads only the text's lines; the row was never part of the text.

## Consequences

- FX_R16.17 stays `pågår`. Whether the fonts are sharp and read well at every size is still the human check's (`docs/waves/W9/grindrapport.md`).
- `docs/material.md` lists the new font and its licence.
- `docs/arkitektur/granssnitt.md`'s `TextMetrics` row names the faces.
