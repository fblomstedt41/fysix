# 0034 Vad som fryses vid W3-grinden

**Status:** gäller. 2026-11-30. Våg W3. Efter `arkitekturvakt`s granskning av W3 (`docs/waves/W3/arkitektur.md`, B2–B4).

## Sammanhang

Planen fryser `InputMapper`, `AudioPort`, `DrawList` och `RenderStage` vid W3-grinden; `docs/adr/0031` avgjorde ritlistans form. Granskaren påpekade att det inte var sagt vad som räknas som tillägg, att två-stegs-glöden i W9 inte går att skriva som ett steg om ett steg inte får binda sitt eget mål (`docs/adr/0007`), att `GamepadState` bär handlingar fast handkontrollens knappar ska gå att byta i W9, och att en duell varken har en referenssumma eller går att spela in.

## Beslut

### Det som fryses vid W3-grinden

| Gränssnitt | Vad frysningen betyder |
|---|---|
| `DrawList` med formerna `Polyline`, `Disc`, `Dot` | Signaturerna och formernas betydelse ligger fast. **En ny form är en ändring**, inte ett tillägg: formerna är en förseglad typ, och varje ritare måste rita den. Nya konstruktorer och frågor är tillägg. |
| `Palette` | De åtta färgerna. **Ingen nionde** (FX_R14.19). Färgernas roller står i Javadoc, också spelarfärgerna. |
| `FrameContext`, `Ring` | Signaturerna; högst åtta vågfronter. |
| `RenderStage`, `RenderPipeline.InterfacePainter` | Ett steg läser föregående stegs bild och ritar i det mål kedjan har bundit; det binder aldrig ett eget. **Två-stegs-glöden i W9 skrivs som två steg**, ett vågrätt och ett lodrätt, som vart och ett läser det förra. |
| `InputMapper`, `Action`, `MenuKey` | Signaturerna. Nya handlingar (konstanter i `Action`) och nya frågor är tillägg. |
| `AudioPort` | Signaturerna. Nya ljud (konstanter i `Sound`) är tillägg. |

### Det som inte fryses

- **`GamepadState`** fryses inte. I dag bär den handlingar (skjut, förmåga) och knapparna bestäms i `GdxGamepads`. När handkontrollens knappar ska gå att byta (resten av FX_R02.05, W9) ska den bära knappar och spakar, och `InputMapper` ska koppla dem till handlingar efter inställningarna.
- **`Match`, `Replay`, `ReplayHeader` för matcher** förblir utkast till W4. En duell går inte att spela in i W3: reprishuvudet kan inte beskriva en `MatchSetup`. Inspelning av matcher kommer i W4, tillsammans med jämförelsen av tillståndssummor mellan plattformar.

### Matchens tillstånd

- **Regeluppsättningen ingår i en matchs tillståndssumma**, eftersom den avgör vad som händer härnäst, som avstämningsvärdena. Flyglabbets summa är oförändrad.
- **En referenssumma för en duell** finns nu: en minut mellan två enkla botar på Månringen under Modern (`ai`, `MatchDeterminismTest`, `0x80c01b845523e324`). En ändring som inte är menad att ändra spelet ska ge samma summa.
