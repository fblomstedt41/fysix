# 0123 The customer's choice of 2026-12-20: Audiowide and the cockpit look

**Status:** in force. 2026-12-20, wave W9, before its gate. Written in English at the customer's request. It replaces `0107`'s answer 2 ("Keep Titillium Web"). It changes no code, `api` package or file format by itself. The notes that build the choice follow it.

## Context

On 2026-12-20 the customer started the game and wrote, word for word:

> "wow! snyggt! Men... fonten är inte bra, det är ju inte så snyggt... kan vi göra en rymt/sci-fi-font som är cool, lite retro? och alla menyer är inte genomtänkta, det är inte snygga och Heads Up display (HUD), mini-map osv. är inte snygga. ta fram plan för att åtgärda, tack."

The builder asked four questions with options, and the customer chose these:

- **Font:** "Visa kandidater (Recommended)".
- **Where:** "Rubriker och menyer (Recommended)".
- **HUD style:** "Skisser av båda (Recommended)".
- **Menus**, the three things that bother the customer: "Bara en textlista", "För mycket på en skärm", "Svårt att se vad som är valt".

The customer approved the builder's plan on 2026-12-20 at 00:30 Swedish time, through the chat's plan approval prompt. The approval carries no words of the customer's own; the tool answered "User has approved your plan." The plan, word for word, is in `docs/waves/W9/utseende-2/plan.md`. It approves the plan's steps, not the look. Its first step drew sketches with the game's own render probe (`docs/waves/W9/utseende-2/`, commit `a61727af`):

- six free fonts;
- two directions for the menus, the display and the radar: A, vector arcade, and B, cockpit.

The builder ended its message with:

> "Svara gärna kort, till exempel "typsnitt 3, riktning A" eller "A men B:s radar"."

## The answer

> "typsnitt 5
> B Cockpit"

- **Decides:**
  - The heading font is Audiowide, number 5 in `docs/waves/W9/utseende-2/typsnitt.png` (SIL Open Font License 1.1, by Astigmatic). It is used for titles, menu rows and the display (the customer's "Rubriker och menyer").
  - Long texts keep an easy-to-read font. The builder keeps Titillium Web in that role; the customer has not named one.
  - The menus, the display and the radar are built in direction B, cockpit: rounded panels, dials for the display, and a round radar with rings, a scale and a sweep (`docs/waves/W9/utseende-2/README.md`).
- **Replaces:** `0107`'s answer 2. Titillium Web is no longer the only font. It stays as the font of long texts.
- **Without the customer's own check:** the customer chose from still pictures drawn in a scratch copy, with made-up values on the meters. They have not seen the look move or played with it. Whether it reads well, at every text size and in split screen, is still the playtest's.
- **Does not decide:**
  - Any status. FX_R16.16 and FX_R16.17 stay `pågår` and still wait for W9's human check.
  - The details the sketches left open: the pause menu, results, settings, tournament and the editor. The builder draws them in the same direction, and they are shown again before the gate.
  - Whether the requirements' wording changes. Any proposed change is put to the customer.

## What follows

The build follows the plan's steps 2 to 6, in this order:

1. The fonts.
2. The drawing vocabulary and the menu model.
3. The menus.
4. The display.
5. The radar and the map view.

Each change to a frozen interface gets its own decision note. Every reference image passes `bildgranskare` and goes in a `golden` commit of its own. W9's protocol is checked again before the customer plays it.

**Two notes for the font:**

- **Audiowide lacks nothing the interface's texts use.** The builder's check covers å, ä, ö, ², ×, …, –, · and é.
- **Its digits differ in width.** The game places each letter by its table (`TextMetrics`), so it can give the digits one width, as FX_R16.17 asks for the display.
