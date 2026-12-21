# W3 Duell och första bot: omfång

Mål: det första färdiga lilla spelet. Två till fyra vid samma dator, eller en mot en enkel bot.

## Det som byggdes

| Del | Modul | Commit | Beslut |
|---|---|---|---|
| `World` och `LabSession` delade i sina delar, utan ändrat beteende | `sim`, `client-core` | 3ba01aa, d3d760f | `docs/adr/0020` |
| Skeppsklasser, vapen och regeluppsättningar som datafiler; banformat 3 med jämn gravitation och dödliga väggar | `format` | 5ee267f | `0021` |
| Matcher med skeppsklass, lag och liv per spelare och en regeluppsättning; jämn gravitation; Klassisk stänger av fartaket och slungbonusen | `sim` | 8270b7e | `0022` |
| Kanonen: skott som ärver farten och faller i gravitationen; sköld, skrov och energi; skada av skott | `sim` | 0257647 | `0023` |
| Skada av väggar och kroppar; dödliga väggar; krockar mellan skepp efter massa | `sim` | 382ec27, 20d8f8d | `0023` |
| Återuppståndelse med skydd; liv; duellens slut | `sim` | 1992d0a | `0024` |
| Efterbrännare och broms | `sim` | 212c9be | `0025` |
| Paus, spelhastighet, statistik och serier | `session` | 118cd4e | `0026` |
| Den nya modulen `ai` och den enkla boten | `ai`, `session` | eeb7428 | `0027` |
| Tre duellbanor; långkörning av 1 000 botmatcher (`./gradlew soak`) | `assets`, `ai` | df82e12 | `0028` |
| Inställningsfil och tangentmappning för fyra spelare, handkontroll, tangenttestare | `format`, `client-core` | e22745d | `0029` |
| Spelets flöde: huvudmeny, uppställning, match, paus, resultat, inställningar | `client-core` | 1165e30 | `0030` |
| Duellen på skärmen: delad och gemensam kamera, spelarnas färger och märken, HUD | `client-core` | 0577440 | `0031` |
| Ljud ur parameterfiler och ljudstyrning med förtur; förteckning över material | `format`, `client-core`, `assets` | 6049846 | `0032` |
| Fönsterprogrammet: menyer och HUD som text, rutor, ljud, handkontroller, inställningarna sparas; flyglabbet nås från menyn | `client-gdx`, `desktop` | 20788ee | `0033` |
| Inställningen för effekter får verkan; liven följer regeluppsättningen; bilden går på speltid | `client-core` | caf260f | – |

## Kraven i vågen

59 krav. Aktuell status och tester står i `docs/krav/matris.md`, avsnitt W3. Därtill har W3 gjort tre krav från andra vågor klara eller nästan: FX_R02.08 (W3, väggskada), FX_R02.09 (dödliga väggar) och FX_R05.12 (krockar mellan skepp).

**Klara.** Vid granskningen bedömde `kravrevisor` 15 av de 42 då klara kraven som bara delvis visade, och planterade fel som testerna inte såg (`krav.md`). Efter granskningen har varje sådant krav antingen fått ett test för den saknade delen, prövat mot det planterade felet, eller satts tillbaka till pågår med resten i tabellen nedan. Aktuellt antal står i matrisen.

**Större än vågen (21).** Den del som hör till W3 är byggd; resten kommer i den våg som anges.

| Krav | Byggt i W3 | Återstår | Kommer |
|---|---|---|---|
| FX_R02.04 | Steglös gas, sväng eller peka dit, i logiken | Prövat med en riktig handkontroll | W3 (människa) |
| FX_R02.05 | Alla tangenter per spelare går att ändra | Handkontrollens knappar går inte att byta | W9 |
| FX_R02.06 | Två på ett tangentbord; fyra handkontroller i logiken | Prövat med riktiga handkontroller | W3 (människa) |
| FX_R02.10 | Tillbaka efter 2 s vid basen, skyddad 2 s tills skeppet skjuter | Kontrollpunkter | W5, W7 |
| FX_R02.13 | Pausen stoppar simuleringen, och bilden står still med den | Musik och andra tidräknare som kommer | W9 |
| FX_R03.02 | Motorkraft delad med massa med bränsle | Ammunition och last har ingen massa än | W4, W7 |
| FX_R03.03 | Storleken avgör träffyta, krockform och kamerans ring | Radarn | W4 |
| FX_R03.08 | Skrov, sköld som laddas efter en paus, energi som laddas | Skrovet lagas på en platta | W5 |
| FX_R04.20 | Skepp krockar efter massa | Fria föremål krockar med skepp och varandra | W4 |
| FX_R06.08 | Egna skott efter 0,5 s; reglerna kan stänga av egna träffar och lagskada | En bana kan stänga av dem | W5 |
| FX_R07.14 | Nästa lediga startpunkt; annars knuffas det som står i vägen | Startpunkter per lag | W8 |
| FX_R13.02 | Resultat efter varje match | Efter uppdrag | W7 |
| FX_R15.02 | Ett eget ljud för varje händelse som finns i W3 | Plock, tankning, målsökning, explosioner i fler storlekar | W4–W8 |
| FX_R16.04 | Huvudmeny, läge, bana, utrustning, paus, resultat | Val av skepp (en klass finns) | W8 |
| FX_R16.06 | Fönster eller helskärm, bildsynk, effekter, ljud, styrning, flyghjälp, textstorlek | Upplösning i fönster; språk (bara svenska) | W5, W9 |
| FX_R16.15 | Textstorleken ställs in och används när menyer och HUD ritas | Ingen bild prövar en annan storlek | W3 (människa) |
| FX_R01.04 | Två spelare på ett tangentbord och fyra med handkontroller, i logiken; en duell för två till fyra | Det tekniska provet: vilka tangenter två spelare kan hålla samtidigt på den här datorn | W3 (människa) |
| FX_R15.07 | Volym för allt, effekter, musik och gränssnitt; allt, effekter och gränssnitt är prövade | Musiken finns inte | W9 |
| FX_R15.11 | Ljudeffekterna skapas ur parameterfiler | Musiken | W9 |
| FX_R15.12 | Förteckningen över material, prövad mot filerna under `assets/` | Typsnittets licens är inte kontrollerad mot libGDX:s källa | W3 |
| FX_R18.02 | Bild, ljud, tangenter, handkontroller och fönster går genom libGDX i fönsterprogrammet | Inget test visar att inget annat används; `arkitekturvakt` bedömer | W3 (granskning) |

## Preciseringar som läggs fram för beställaren

- **Menytangenterna** (pilarna, Enter, mellanslag, Escape) går inte att ändra, så att ingen inställning kan stänga ute en spelare (`docs/adr/0029`). Kravet säger att alla tangenter ska gå att ändra.
- **Menyer och HUD ritas som text**, inte med scene2d som planen sade (`docs/adr/0033`).
- **Fria föremål stoppar skott men knuffas inte** (`docs/adr/0023`); det kommer med W4.
- **Bromsen tar inget bränsle**; kravet säger inte att den ska.
- **Utan automatisk zoom** är skalan fast, 600 e från mitten till överkanten (`docs/adr/0031`).
- **Spelarnas färger** är fyra av de åtta grundfärgerna, och varje skepp bär ett märke (`docs/adr/0031`).
- **Ammunitionskostnaden måste vara 0** tills ett skepp kan bära ammunition (`docs/adr/0021`).
- **Vapenfästena** är en lista över vapen; det första är huvudvapnet (`docs/adr/0021`).
- **I HUD** kommer vapnets namn ur datan; målet är fast text för Duell ("sista skepp kvar").
- **Flygtid** räknas som tid i spel och inte landad; **bränsle** som det som tagits ur tanken (`docs/adr/0026`).
- **Musik** finns inte än; den kommer i W9.
- **Skott har ett eget hårt tak**, det hårda taket plus vapnets mynningsfart (2 100 e/s för kanonen), så att ett skott alltid lämnar ett skepp i taket (`docs/adr/0035`). Kravet säger att ett hårt tak ska gälla alla föremål; här är skottens tak högre än skeppens. Följden: i Klassisk kan ett skott framifrån, när båda skeppen är nära taket, förstöra en jagare i ett slag (från 3 347 e/s i mötesfart).
- **Värdena för skada och kanon avviker från kapitel 21:** väggskada 0,5 i stället för 0,2 per e/s; jagarens sköld 50 i stället för 100, som laddar 10 i stället för 15 per sekund efter 3 i stället för 2 s; kanonen 600 e/s, 6 skott per sekund, 3 s livstid, skottmassa 0,05 och skada 10 plus en del för rörelseenergin, i stället för 450 e/s, 8 skott per sekund, 2 s, 0,5 och 8; jämn gravitation 40 i stället för 35 i Grottan; duellbanorna 7 000–11 000 e breda i stället för 3 000–6 000; kameran zoomar ut på 0,5 och in på 2,0 s i stället för 0,4 och 1,5 s (från W2); jagarens massa 10, med bränslet 11, i stället för 100, så att en kanonträff knuffar ungefär lika mycket som med kapitel 21:s värden (2,7 mot 2,25 e/s). Skälen är inte nedskrivna. Med de byggda värdena dör en jagare i en väggkrock från 380 e/s; med kapitel 21:s klarar den upp till 1 080 e/s (`docs/adr/0035`).

## Det som bara en människa kan avgöra

Se `spelprov-protokoll.md`: om två personer vill spela en elfte match, hur ljuden låter, om handkontrollen fungerar på den här datorn, vilka tangenter två spelare kan hålla samtidigt, och om boten känns rättvis.
