# 0033 Fönsterprogrammet för spelet

**Status:** gäller. 2026-11-30. Våg W3.

## Sammanhang

Till och med W2 startade programmet flyglabbet. W3 gör spelet till det som startar: menyer, duell, ljud, handkontroller och inställningar som sparas. Planen sade att menyer och HUD skulle byggas med scene2d i `client-gdx`.

## Beslut

- **Programmet startar spelet** (`Game`). Flyglabbet är ett läge som nås från huvudmenyn; Esc i labbet går tillbaka till menyn, F växlar helskärm som förut.
- **Menyer och HUD ritas som text** (`MenuPainter`, `HudPainter`) med samma typsnitt som flyglabbet, inte med scene2d. Allt menyerna avgör finns redan som tillstånd i `client-core`, och det som återstår är att placera rader. scene2d och VisUI kommer med editorn i W5, där det behövs fält, listor och fönster. Det är en avvikelse från planen och läggs fram vid grinden.
- **Delad skärm:** varje ruta ritas genom en egen ritkedja i sin storlek och läggs på sin plats i fönstret; en ljusgrå linje skiljer rutorna, i en annan färg än väggarna så att den inte tas för en vägg. Medan en meny visas över matchen ritas ingen HUD, så att de inte täcker varandra.
- **Ljud:** `GdxAudio` laddar alla ljudfiler när spelet startar och spelar dem genom libGDX. Programmet ställer in 48 ljudkällor.
- **Handkontroller** (gdx-controllers 2.2.4): vänster spak styr, höger avtryckare är gas utan steg (axel 5 i SDL:s ordning för en standardkontroll, eller R2 som knapp), A skjuter och väljer, B är förmågan, Y zoomar ut helt, Start och Back går tillbaka och pausar. **Inte prövat med en riktig handkontroll**; det är W3:s tekniska prov och görs av en människa.
- **Inställningarna** sparas i `~/.fysix2/settings.json` när spelaren lämnar inställningsmenyn. Saknas filen eller går den inte att läsa börjar spelet med förvalen och säger varför i loggen. Helskärm och bildsynk ändras direkt när inställningen ändras.
- **Tangenter** namnges som libGDX namnger dem; punkt och komma heter `.` och `,`.
- **Ritprovet** ritar fem av spelets skärmar ur de medföljande filerna: huvudmenyn, uppställningen, en delad duell, pausen och en duell i en ruta. De jämförs med referensbilder som `bildgranskare` godkänner.
- **Röktestet** (`./gradlew :desktop:smoke`, bland testerna i `desktop`) startar det riktiga fönstret som spelaren startar det, går genom menyerna med tangenttryck till en duell mellan två botar, och låter den gå en minut med ljud och handkontroller. Rapporten (`build/smoke/rapport.md`) säger hur många bilder som ritades, hur många ljud libGDX startade, hur många handkontroller som syntes och vad som loggades; ett loggat fel fäller provet. Det ingår inte i `quick` eller `check` utan körs vid grinden. Första körningen hittade ett fel som inga andra tester hade sett: när alla skepp förstördes i samma steg blev den gemensamma kamerans vy noll, zoomen oändlig, och stjärnornas slinga tog aldrig slut.
- **Resultatet tar inga tangenter de första 1,5 s**, så att en spelare som fortfarande skjuter när matchen tar slut inte hoppar över det med eldtangenten, som också väljer i menyerna.
