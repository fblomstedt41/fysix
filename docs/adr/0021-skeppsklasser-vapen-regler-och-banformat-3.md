# 0021 Skeppsklasser, vapen, regeluppsättningar och banformat 3

**Status:** gäller. 2026-11-29. Våg W3. Andra versionsbytet av det frysta banformatet; första av skeppsformatet.

## Sammanhang

W3 gör flyglabbet till en duell. Då behövs det som skiljer ett skepp från ett annat (FX_R03.01–03.03), ett vapen som beskrivs i en datafil (FX_R06.02), regler för en match som sparas under ett namn (FX_R09.10) med de två medföljande uppsättningarna Modern och Klassisk (FX_R09.14), och banor med jämn gravitation och dödliga väggar (FX_R04.10, FX_R02.09). Hittills beskrev skeppsfilen bara formen; hur skeppet flög stod i avstämningsfilen.

## Beslut

### Skeppsformat version 2: skeppsklassen

- `ShipDef` har form, kollisionsradie, massa utan bränsle, motorkraft, rotationsfart, skrov, sköld med paus och laddning, energi med laddning, bränsle, bränslets massa per enhet och vapnen på fästena, det första som huvudvapen.
- **Massor är i en egen enhet** som bara betyder något i förhållande till andra massor. Accelerationen är motorkraften delad med totalmassan, som är klassens massa plus bränslet gånger bränslets massa (FX_R03.02). Ammunition och last har ingen massa än, eftersom inget skepp bär dem.
- Jagaren (`fighter.json`) har massan 10, 100 enheter bränsle à 0,01 och motorkraften 2 200. Med full tank accelererar den 200 e/s², som skeppet i avstämningsfilen; med tom tank 220.
- En fil i version 1 förs över av `ShipV1ToV2` med jagarens värden. Det är så version 1-skeppet flög: avstämningsfilen gav varje skepp radien 6, 200 e/s² och 300 grader per sekund.
- Värden spelet inte har någon mening för avvisas med fält och fil: radie, massa och skrov måste vara positiva, resten får inte vara negativa, och ett vapen måste ha ett namn.

### Vapenformat version 1

- `WeaponDef` har mynningsfart, eldhastighet, skottets massa och radie, grundskada, skada per enhet rörelseenergi i träffen (FX_R06.06), livstid, gravitationsfaktor 0–2, energikostnad, ammunitionskostnad och högsta antal levande skott.
- **Ammunitionskostnaden måste vara 0** tills ett skepp kan bära ammunition. Fältet finns eftersom FX_R06.02 räknar upp det; ett vapen som kräver ammunition avvisas hellre än att det skjuter gratis.
- Kanonen (`cannon.json`): 600 e/s, 6 skott per sekund, massa 0,05, skada 10, livstid 3 s, full gravitation, 4 energi per skott, högst 12 i luften (FX_R06.03).

### Regeluppsättningar, version 1

- `RuleSet` har ett id (filnamnet), ett namn som visas, de lägen den är standard för, liv, tidsgräns, vapen av eller på, skadefaktor 0–10, gravitationsfaktor 0–2, bränsle, dödliga väggar, slungbonus, mjukt fartak, banprognos, automatisk zoom, spelhastighet 0,5–1,5, egna träffar och skada mellan lagkamrater.
- Simuleringen använder spelreglerna; klienten använder dem som gäller bilden (banprognos och automatisk zoom).
- **Modern** är standard för Duell: banprognos, väggar som studsar och skadar över en tröskel, automatisk zoom, banans slungbonus, mjukt fartak. **Klassisk**: dödliga väggar, fast skala, ingen banprognos, ingen slungbonus, inget mjukt fartak. Båda har tre liv och vanlig spelhastighet.

### Banformat version 3

- `LevelDef` har fått `uniformGravity`, en dragning i fast riktning i e/s² över hela fältet för grottbanor (FX_R04.10), högst 1 000; och `deadlyWalls`, som gör att all väggkontakt förstör skeppet (FX_R02.09).
- En bana i version 2 förs över av `LevelV2ToV3` med ingen sådan dragning och vanliga väggar, och spelas som förut. Ett fält från version 3 i en version 2-fil avvisas.
- Dödliga väggar kan alltså komma från banan eller från regeluppsättningen; de gäller om någon av dem säger det.

### Avstämningsfilen och skeppsklassen

Flyglabbet är ett verktyg för att ställa in hur det känns att flyga, och panelen ändrar avstämningsvärden medan man flyger. Därför flyger labbet fortfarande ett skepp som byggs ur avstämningsvärdena `ship.radius`, `ship.thrustAccel` och `ship.turnRate`, medan en match flyger skeppsklasserna. Att de två inte glider isär prövas av ett test som jämför jagaren med avstämningsfilen; det läggs till med den första matchen i simuleringen.

## Följder

- `FormatVersion`: bana 3, avstämning 2, skepp 2, vapen 1, regler 1.
- Exempelfiler i gamla versioner ligger bland testerna: banan i version 1 och 2, skeppet i version 1. Bildprovets frysta filer är i äldre versioner och läses genom versionsbytena.
- Den medföljande banan och jagaren är skrivna i de nya versionerna.
- Simuleringen använder inte de nya fälten än; det kommer i följande skivor av W3.
