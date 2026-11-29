# 0019 Banformat version 2 och slungbonus

**Status:** gäller. 2026-11-29. Våg W2. Första versionsbytet av ett fryst filformat.

## Sammanhang

FX_R04.14 ger varje kropp en slungbonus, ett tal per kropp. Banformat version 1 frystes vid W1-grinden och har inget sådant fält. FX_R11.14 kräver att äldre versioner läses in och förs över, och den delen var hittills bara prövad med en påhittad version.

## Beslut

### Banformat version 2

- `BodyDef` har fått `slingBonus`, 0 till 0,5. Fältet är obligatoriskt i version 2, som alla fält.
- En bana i version 1 läses in och förs över av `LevelV1ToV2`: varje kropp får bonusen 0, så att banan spelas precis som förut. Efter versionsbytet säger dokumentet version 2.
- Fel i en gammal fil är fortfarande fel: ett okänt fält i en version 1-fil avvisas som i en version 2-fil.
- **Varje slags fil har sin egen version** (`FormatVersion.LEVEL` 2, `TUNING` 1, `SHIP` 1). Förut fanns ett gemensamt nummer, och då hade varje ändring av banor gjort alla skepps- och avstämningsfiler gamla.
- Exempelfilen i version 1 ligger kvar bland testerna (`levels/v1/minimal.json`), bredvid en i version 2. Bildprovets frysta banor är också i version 1 och läses genom versionsbytet varje gång bildtesterna körs.
- Den medföljande banan är skriven i version 2, med bonusen 0,15 på "jätten" (kapitel 21) och 0 på de övriga.

### Slungbonusen (FX_R04.14)

- En kropps närzon når två ytradier ut från ytan, alltså tre radier från mitten.
- Simuleringen följer varje skepps passage genom närzonen: hur fort det kom in, mätt mot kroppen, och hur långt runt kroppen det gått.
- När skeppet lämnar zonen får det bonusen: kroppens tal gånger skeppets fart, gånger andelen av ett halvt varv som passagen svepte (högst ett halvt varv), i färdriktningen.
- Villkor: skeppet kom in i minst halva kroppens flykthastighet vid ytan, och rörde inte kroppen under passagen. Ett landat skepp får ingen.
- En gång per passage, eftersom den delas ut när zonen lämnas. Händelsen `SlingBonus` säger hur mycket och hur långt runt.
- Bonusen gäller skepp, inte fria föremål.

Banprognosen räknar inte med bonusen: den visar banan under gravitation. Bonusen märks alltså som en knuff utöver den linje man såg.

## Följder

- Tillståndssummans referensvärde är nytt, eftersom passagernas läge ingår i tillståndet.
- Regeluppsättningen Klassisk ska kunna slå av bonusen (kapitel 9); det kommer med regeluppsättningarna i W3.
- FX_R11.14 är nu visat med en verklig äldre version och står som klart.
