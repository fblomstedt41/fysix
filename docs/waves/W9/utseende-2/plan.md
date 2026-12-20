# The approved plan for the new look, as approved

A verbatim copy, in Swedish as it was written, of the builder's plan that the customer approved on 2026-12-20 at 00:30 Swedish time (2026-12-19T23:30Z), through the chat's plan approval prompt. The approval carries no words of the customer's own. The tool answered: "User has approved your plan." Nothing below is changed. Where the work has since gone beyond it, the decision records `0123` to `0129` say so.

---

# Plan: nytt typsnitt, och menyer, HUD och minikarta som ser ut som ett spel

## Context

Beställaren startade spelet efter W9/W9b (2026-12-20) och sa "wow! snyggt!", men tre saker ska åtgärdas:

- **Typsnittet** (Titillium Web) är inte bra. Önskan: ett rymd-/sci-fi-typsnitt, "cool, lite retro", i stil med bilden Drippy Space.
- **Menyerna** är inte genomtänkta och inte snygga: bara en textlista, för mycket på en skärm, svårt att se vad som är valt.
- **HUD:en och minikartan** är inte snygga.

Beställarens svar på fyra frågor samma dag:

| Fråga | Svar |
|---|---|
| Hur väljs typsnitt? | Visa 4–5 fria kandidater som riktiga bilder ur spelet |
| Var används det? | Rubriker, menyrader och HUD. Långa texter får ett lättläst typsnitt |
| Stil för HUD och minikarta? | Skisser av två riktningar (vektor-arkad och cockpit), beställaren väljer |
| Vad stör i menyerna? | Bara en textlista. För mycket på en skärm. Svårt att se vad som är valt |

Det här är beställarens synpunkter på W9 (kraven FX_R16.16–16.18 och 16.20). Arbetet görs därför som W9:s grindrättning, på `main` i mappen `fysix2`. W9:s grind skrivs under först när det nya utseendet är klart.

## Vad kodgenomgången visade

- **Ett typsnitt för allt.** `TextMetrics.FONT` (`client-core/.../clientcore/api/TextMetrics.java:20`) pekar ut en enda fil. Bokstäverna placeras efter en handskriven breddtabell (`ADVANCE[]`, rad 38–60), som `InterfaceFontTest` håller mot filen. Det finns inget verktyg som gör tabellen.
- **Menyer och HUD är bara text.** En meny är `MenuScreen` med `MenuRow(label, value, enabled)`. HUD:en är `HudBlock` med textrader. Tabeller i resultat och turnering är strängar som radas upp med mellanslag.
- **Ritspråket är smalt.** `DrawList` har fyra former: `Polyline`, `Disc`, `Dot` och `Panel` (fylld rektangel). Det finns inga fyllda månghörn, så avfasade paneler och mätarsegment går inte att rita. `DrawList`, `Palette` (åtta färger, ingen nionde), `MenuScreen`, `HudBlock` och `ScreenLayout` är frysta gränssnitt.
- **Stilval ligger på fel ställe.** `MenuPainter`, `HudPainter` och `PaneDividers` i `client-gdx` bestämmer färg och styrka. Det hör hemma i `client-core`.
- **Mycket är låst av tester.** Cirka 53 av 56 referensbilder innehåller text. Dessutom finns passningstester (1024 × 640, svenska och engelska, 100/150/200 % text), kontrastkrav på 4,5:1 och tester som läser HUD-strängar och räknar former på radarn.
- **Tidigare beslut som ändras.** Beställaren valde "Keep Titillium Web" 2026-12-11 (`docs/adr/0107`, svar 2). Det ersätts nu av beställarens nya ord.

## Steg 1: skisser, sedan väljer beställaren

Inget i spelet ändras i det här steget. Skisserna görs på en tillfällig gren i scratchpad och ritas av spelets egen bildprob (`RenderProbe`), med glöden på, som stilförslaget i W9 gjordes (`docs/waves/W9/visual-proposal/`).

**1 a. Typsnittsblad.** 4–5 rubriktypsnitt bredvid varandra, i meny, HUD och rubrik, på svenska.

- Krav på en kandidat: fri licens som tillåter att filen följer med spelet, å ä ö, siffror, och streck som håller i glöden.
- Kandidater att pröva: Orbitron, Oxanium, Audiowide, Michroma, Turret Road, Jura, Tektur, Zen Dots. Drippy Space tas med om en licens som tillåter det går att hitta.
- Saknar ett rubriktypsnitt enstaka tecken (², ×, …) hämtas de ur brödtypsnittet.
- Brödtypsnitt för långa texter: Titillium Web behålls i den rollen. Det är redan med, lättläst och klarar alla tecken.

**1 b. Två riktningar** för samma fyra skärmar: huvudmeny, matchuppsättning, HUD (delad skärm och hel skärm) och minikarta.

- **Vektor-arkad:** tunna neonlinjer, ramar med avfasade hörn, staplar för skrov, sköld, energi och bränsle.
- **Cockpit:** bågar och runda mätare, minikartan som rund radarskärm.

Båda visar samma åtgärder mot det som stör i menyerna:

- ram och rubrikfält runt menyn;
- den valda raden som en lysande list, och pilar ◀ ▶ på rader som går att ändra;
- matchuppsättningen delad i en del för matchen och ett kort per spelare, där en spelare som är "ingen" bara tar en rad;
- en ruta till höger med förhandsbild av banan eller skeppet.

**Resultat:** bilderna läggs i `docs/waves/W9/utseende-2/` med en kort jämförelse. **Beställaren väljer typsnitt och riktning.** Valet förs in ordagrant i en ny beslutsnotering.

## Steg 2: grunden

- **Två typsnitt.** `TextMetrics` får två roller, rubrik och bröd, med var sin breddtabell. Ett litet verktyg (Gradle-uppgift i `client-gdx`) räknar fram tabellerna ur filerna, så att de inte skrivs för hand. `InterfaceFont` och `TextPainter` ritar båda rollerna. Siffror får samma bredd genom tabellen.
- **Ritspråket.** `DrawList` får det den valda riktningen behöver, sannolikt ett fyllt månghörn, och text får höger- och mittställning. Minsta möjliga tillägg.
- **Menymodellen.** `MenuScreen` och `MenuRow` får grupper med rubrik, radtyp (val, reglage, av/på, handling), tabeller med riktiga kolumner och en sidoruta.
- **Stilen flyttas** från `MenuPainter`, `HudPainter` och `PaneDividers` till en plats i `client-core`. Målarna i `client-gdx` ritar bara det de får.
- **Licensen.** Nya licensfiler i `assets/fonts/`, eftertexterna (`credits.font` i `assets/text/sv.json` och `en.json`), paketeringen (`desktop/build.gradle.kts`, tre ställen) och testerna som nämner Titillium (`InterfaceFontTest`, `CreditsTest`).

Varje ändring av ett fryst gränssnitt får sin beslutsnotering och en rad i `docs/arkitektur/granssnitt.md`, och granskas av `arkitekturvakt`.

## Steg 3: menyerna

Alla skärmar i `GameFlow.State` görs om i den valda stilen: huvudmeny, uppsättning per läge, paus, resultat, inställningar, styrning, profiler, genomgång, ranglista, turnering och eftertexter.

- **Matchuppsättningen** (`DuelSetup.rows`): matchdelen överst, spelarkort bredvid varandra. Tangenterna fungerar som i dag.
- **Inställningarna** (`SettingsEditor.rows`, 28 rader i dag): delas i grupper, till exempel Ljud, Bild, Spel och Språk. Volymer visas som staplar.
- **Resultat och turnering:** riktiga kolumner i stället för mellanslag (`GameFlow.columnEnds`, `TournamentMenu.aligned`).
- **Förhandsbilder:** banan ritas med det som kartvyn redan har (`MapView`), skeppet med klassens kontur.

Editorns panel och flyglabbet får de nya typsnitten och färgerna men byggs inte om. Säg till om de också ska göras om.

## Steg 4: HUD:en

`GameView.hud()` (`client-core/.../internal/GameView.java:1343`) lämnar i dag textrader. Den görs om till mätare i den valda stilen:

- skrov, sköld, energi och bränsle som mätare, med siffra där den behövs;
- den riktade sköldens fyra delar som fyra bågar;
- vapen med ammunition som markeringar, liv som små skepp;
- lägets uppgifter (poäng, tid, våg, port) samlade för sig;
- massa och acceleration finns kvar men mindre (FX_R03.05 kräver dem);
- en trängre variant för delad skärm med tre och fyra spelare.

Mätare skiljs åt med form och etikett, inte bara färg, så att färgseendevalet fortsätter fungera. Kameran som håller skeppen undan från HUD:en (`SharedFrame.covered`) följer de nya måtten.

## Steg 5: minikartan och kartvyn

- **Minikartan** (`Radar.java`): ram i den valda stilen, eget skepp tydligt markerat, samma innehåll som kraven säger (kroppar, väggar, skepp, mål). Plats och form avgörs av skisserna.
- **Kartvyn** (`MapView.java`): ram, rubrik och teckenförklaring.
- Pilarna mot det som ligger utanför bild får samma formspråk.

## Steg 6: bilder, tester och dokument

- **Referensbilderna** görs om i omgångar, en per steg. `bildgranskare` granskar varje omgång, och de läggs in i egna `golden`-commits.
- **Testerna** skrivs före koden, som arbetsreglerna säger. De som läser HUD-strängar, räknar former på radarn och mäter bildområden skrivs om till det nya utseendet. Passningstesterna (1024 × 640, två språk, 200 % text) och kontrastkravet behålls oförändrade.
- **Kraven.** FX_R16.01, FX_R08.14 och FX_R16.04 beskriver innehåll som finns kvar. Förslag till ändrad lydelse (till exempel "som mätare") läggs fram för beställaren och förs inte in utan besked. `kravrevisor` granskar.
- **Dokument:** beslutsnoteringar (typsnittet, ritspråket, menymodellen), `granssnitt.md`, `docs/material.md`, README.
- **Spelprovsprotokollen** för W9 och W9b kontrolleras om av `spelprovsledare`, eftersom menyvägarna ändras.

## Avstämningar med beställaren

| När | Vad beställaren gör |
|---|---|
| Efter steg 1 | Väljer typsnitt och riktning ur bilderna |
| Efter steg 3 | Startar spelet och tittar på menyerna |
| Efter steg 5 | Startar spelet och tittar på HUD och minikarta i en match |
| Efter steg 6 | Spelar W9:s spelprov på det nya utseendet |

Bygget väntar på beställarens val efter steg 1. Avstämningarna efter steg 3 och 5 stoppar inte bygget; synpunkter tas in när de kommer.

## Verifiering

- **Varje commit:** `./gradlew spotlessApply quick` genom commit-kroken.
- **Varje steg:** `./gradlew :client-gdx:renderProbe` och jämförelse mot referensbilderna; `bildgranskare`.
- **Efter steg 6, i en ren worktree i scratchpad** (utanför editorn):
  - `./gradlew check --rerun-tasks`, med bildtesterna;
  - `smoke`, som startar spelet i ett riktigt fönster;
  - `:desktop:packageCheck`, som kontrollerar att licensfilerna följer med paketet;
  - `:desktop:frameTime`, eftersom HUD:en ritar fler former per bild.
- **Det som inte går att mäta:** om det är snyggt, coolt och lätt att läsa. Det avgör beställaren vid avstämningarna. Inget krav sätts till klart på byggarens omdöme.
