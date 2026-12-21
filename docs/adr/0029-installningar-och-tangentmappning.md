# 0029 Inställningar och tangentmappning

**Status:** gäller. 2026-11-30. Våg W3. Nytt filformat; `InputMapper` fryses vid W3-grinden.

## Sammanhang

Alla tangenter och knappar ska gå att ändra per spelare (FX_R02.05). Två spelare ska kunna dela ett tangentbord och upp till fyra spela med handkontroller (FX_R02.06). Handkontrollen ska ge steglös gas och styra med vänster/höger eller "peka dit" (FX_R02.04). Menyerna ska visa de tangenter som gäller (FX_R02.07). Engångshandlingar ska ske en gång per tryck (FX_R02.14). Inställningarna ska ha verkan och sparas (FX_R16.06).

## Beslut

### Inställningsfilen

- `SettingsDef`, format 1: styrningen för spelare 1–4 (enhet: tangentbord eller handkontroll 1–4; styrsätt för handkontroll: sväng eller peka; en tangent per handling), volym för allt, effekter, musik och gränssnitt, helskärm, bildsynk, effektnivå, banprognos, automatisk zoom, egen zoomfaktor, delad skärm från början, språk och textstorlek. Läses lika strängt som andra filer, med fält och fil i felet.
- Förvalen ligger i `assets/data/settings.json`. Spelet sparar spelarens egna i användarens katalog; var bestämmer fönsterprogrammet.
- Förval: spelare 1 piltangenterna, punkt (`.`) skjuter, komma (`,`) är förmåga, M zoomar ut helt, K och L zoomar; spelare 2 W, A, S, D, vänster Shift skjuter, Q förmåga, E zoomar ut helt, 1 och 2 zoomar; spelare 3 och 4 handkontroll 1 och 2 som pekar. Tangenterna namnges som libGDX namnger dem, till exempel `Left` och `L-Shift`.

### Tangentmappningen

- `InputMapper` i `client-core` är ren logik: fönsterprogrammet rapporterar tangenter som går ned och upp och vad handkontrollerna säger, och får ut reglage per spelare som indatakälla.
- **En tangent som redan är nere ändrar inget** när tangentbordet upprepar den. Ett tryck rapporteras en gång, och frågan tar bort det.
- **Handkontroll:** gasen är steglös 0–1. Vid "peka dit" ger spaken en riktning när den förs minst halvvägs ut; mindre ger ingen. Vid "sväng" är spakens sidled svängen, med en död zon på 0,2.
- **Pilen nedåt för en spelare med tangentbord** vänder nosen mot färden, som i flyglabbet.
- **Menyerna** nås alltid med piltangenterna, Enter, mellanslag och Escape, oavsett inställningarna, så att ingen inställning kan stänga ute en spelare. Varje spelares egna sväng-, gas-, vänd- och skjuttangenter och varje handkontroll når dem också. Det är en precisering av FX_R02.05 som läggs fram för beställaren: de fasta menytangenterna går inte att ändra.
- En tangent som ges åt två handlingar rapporteras av `InputMapper.conflicts`, så att inställningsmenyn kan vägra den.
- Tangenttestaren (FX_R16.14) visar `heldKeys()`, alla tangenter som är nere i den ordning de gick ned.
