# Grindrapport W1 Flyglabb A

Its open questions are closed by release 1.0's gate: `docs/release/1.0/grindrapport.md` (`docs/adr/0131`).

Datum: 2026-11-28. Granskad commit: `f04fd19`; därefter är kameran ombyggd efter beställarens besked (se "Beställarens svar"). Dator: Apple M1, macOS, 2560 × 1600.

**Läge: grinden är passerad 2026-11-28 på beställarens besked "bygg klart allt, detta funkar bra!" (se "Beställarens svar"). Fyra krav som bara en människa kan bedöma, tre preciseringar och en följdfråga står kvar som obekräftade.** Ingen människa har ännu sett fönstret eller flugit skeppet. Vågens fråga, om det är roligt att flyga i ett gravitationsfält, kan bara beställaren svara på.

Allt nedan är kört av den AI-agent som byggde vågen, om inget annat sägs.

## Grindsviten

Körd från en ren klon av `f04fd19`, utan byggcache (`./gradlew check labb --no-build-cache --rerun-tasks`).

| Svit | Tester | Överhoppade | Fel |
|---|---|---|---|
| `sim` – simuleringen | 68 | 0 | 0 |
| `client-core` – flyglabbets logik, kamera, partiklar, panel | 46 | 0 | 0 |
| `client-gdx` – bildtester (`renderTest`) | 23 | 0 | 0 |
| `archtest` – arkitekturregler | 20 | 0 | 0 |
| `session` – matchslinga och repris | 19 | 0 | 0 |
| `format` – filformat | 17 | 0 | 0 |
| `kravtool` – kravspårning | 13 | 0 | 0 |
| `lab` – fysiklabbet | 12 | 0 | 0 |
| `client-gdx` – snabba tester | 9 | 0 | 0 |
| `testkit` | 3 | 0 | 0 |
| **Summa** | **230** | **0** | **0** |

- `kravCheck`: 408 krav, 40 klara, 53 åberopade av tester.
- `./gradlew labb`: 25 av 25 mätningar som rör krav håller; 9 av 10 riktvärden ur kapitel 21 inom tolerans. Avvikelsen gäller fartaket i nästa våg (se "Inför W2").
- `tools/hooks/test-hooks.sh`: 34 kontroller, alla godkända.
- Tillståndssumman efter labbets tvåminutersflygning: `0x279e5d8e59fe0180`, samma i två körningar och i den rena klonen. Den är inte jämförd på Windows eller Linux.
- Bildtid för ritkedjan med åtta vågfronter i 1920 × 1080 och en nästan tom scen: 0,68 ms.
- Stegtid med 200 kroppar och 200 fria föremål: 0,25 ms i snitt (labbet; varierar mellan körningar).

Programmet (`./gradlew run`) är startat av byggaren två gånger och gick 13–14 sekunder utan fel; loggraden med mätvärden skrevs. Byggaren kan inte se fönstret.

## Kravmatrisen för vågen

56 krav, alla Ska, varav ett struket. Se `docs/krav/matris.md`, avsnitt W1, och `omfang.md`.

| Läge | Antal | Vad som krävs |
|---|---|---|
| Klara, visade av tester | 32 | – |
| Väntar på provflygningen | 4 | Beställarens svar på fråga 2, 3, 4 och 7 nedan |
| Preciserat av byggaren | 1 | Beställarens besked på fråga 15 c |
| Större än vågen | 18 | Beställaren har svarat ja på fråga 14; de står kvar som påbörjade |
| Struket | 1 | FX_R08.01, ersatt av FX_R08.18 på beställarens besked |

Efter granskningarna har kameran byggts om (FX_R08.18, `docs/adr/0015`); det kravet är visat av tre tester och har inte gåtts igenom av `kravrevisor`.

`kravrevisor` bedömer 30 av de 31 klara som visade och ett som delvis visat (FX_R18.16, där rittiden mättes i otestad kod). Det är rättat efter revisorns rapport: mätningen görs nu av `FrameTimer`, som har test. Revisorn har inte granskat den rättningen.

Planen säger att varje Ska-krav i vågen ska vara klart vid grinden. Det är 32 av 55 som gäller. Fem väntar på beställarens provflygning och besked, och 18 kan inte bli klara förrän i senare vågor.

## Granskarna

Varje granskare har gått igenom vågen två gånger: först commit `2845ef6`, sedan rättningarna i `eaad823`. Bristerna från andra omgången är rättade i `524154c`.

| Granskare | Första omgången | Andra omgången | Efter sista rättningen | Rapport |
|---|---|---|---|---|
| `arkitekturvakt` | 1 Hinder, 9 Brister | 0 Hinder, 2 Brister. "Grinden kan passeras för min del" när de två är rättade | Båda rättade (panelens gräns; texterna i det som fryses). Inte omgranskat | `arkitektur.md` |
| `kravrevisor` | 1 Hinder, 8 Brister | 0 Hinder, 2 Brister. "Grinden kan för min del gå vidare till beställarens kontroll" | Båda rättade (panelens gräns; rittiden). Inte omgranskat | `krav.md` |
| `flyglabb-domare` | 0 Hinder, 5 Brister | 0 Hinder, 2 Brister. "Grinden kan för min del gå vidare till provflygningen" | Slutkontroll av `f04fd19`: 0 Hinder, 0 Brister, båda åtgärdade, en ny notering | `flyglabb.md` |
| `bildgranskare` | 0 Hinder, 5 Brister | 0 Hinder, 3 Brister. Tre referensbilder godkända | Alla tre rättade (referenser inlagda; planettestet; startvyn som provbild). Inte omgranskat | `bilder.md` |
| `spelprovsledare` | 2 saker som hindrade provflygningen | Inga hinder eller brister | Protokollet justerat efter sista rättningen | `spelprov-protokoll.md` |

Hindret i första omgången var detsamma hos tre granskare: reglagepanelens översta rad, `ship.mass`, stoppade flyglabbet. Felet satt i fönsterprogrammet, som saknade tester. Det som gjordes åt det, och åt de övriga fynden, står i `docs/adr/0013` och `0014`.

**Slutkontroll av krockmodellen.** De två sista rättningarna i simuleringen (glidning längs runda ytor; klämning mot vägg) gjordes efter domarens andra omgång, och domaren har kontrollerat dem i `f04fd19` (sist i `flyglabb.md`):

- Glidning: 0 steg utan förflyttning av 494 (förut 17 av 491); inga hopp och inga falska krockhändelser på en måne i bana.
- Klämning: 480 uppställningar med 41 föremål vardera och sex slumpprov gav inget föremål i eller genom en vägg.
- Ny notering: ett föremål som ligger an mot en vägg blir överkört av en måne som kommer emot det, också när det hade fri väg längs väggen. Det ligger då inne i månen i ungefär en och en halv sekund. `docs/adr/0014` säger "det föremål som inte får plats"; det som händer är alltså något mer än så. Frågan till beställaren (15 d) är formulerad efter det som händer.

## Öppna punkter

Inget av detta hindrar provflygningen. Det står här för att inte glömmas.

1. **Inte prövat i fönstret av någon:** tangenterna, helskärm, att flygningar sparas när programmet stängs med Esc, hur bilden ser ut i rörelse. `FlightFiles` och `LabSession.close` är prövade var för sig i tester.
2. **Bara macOS på Apple M1.** Tillståndssumman och bilderna är inte jämförda på annat system. Det finns ingen fjärr och inget automatiskt bygge.
3. **Rättningarna efter andra granskningsomgången** är inte omgranskade av `arkitekturvakt`, `kravrevisor` och `bildgranskare`. De är små och har tester, och varje granskare hade sagt att grinden kunde gå vidare.
4. **`LabSession` gör mycket för en klass** och delas före sandlådan i W2 (`arkitekturvakt`).
5. **Fria föremål krockar inte med varandra eller med skeppet.** Det hör till W3.
6. **Arkitekturreglerna ser inte** om en klass i `desktop` börjar anropa simuleringen direkt.
7. **Skeppet är litet i startvyn:** 13 bildpunkter högt i ett fönster på 720 (det dubbla på beställarens skärm). Z zoomar in. Om startvärdet bör vara ett annat avgör provflygningen.
8. **Vid zoom mellan ungefär 0,5 och 0,17** är skeppet 6 till 2 bildpunkter utan särskild markering; under det ritas en punkt. Riktningsringen i kapitel 21 kommer i W2.
9. **Taggen `wave-0`** är inte satt. Den är beställarens egen bekräftelse av W0 och kan sättas när som helst (`git tag wave-0`).
10. **FX_R11.14** (en verklig äldre banversion som förs över) hör till de arton och föreslås till W5, då formatet ändras första gången.
11. **Ett föremål vid en vägg blir överkört av en måne i rörelse** i stället för skjutet längs väggen (domarens notering N17). Det hör till W2, där FX_R04.28 avgör vad klämning betyder. I den medföljande banan kan det inte hända: månens väg går som närmast 718 e från en vägg.

## Inför W2

Fysiklabbets tekniska prov av det mjuka fartaket (FX_R04.15) visar att kravets ordalydelse behöver ett besked innan det byggs:

- Förbi en kropp som står still bromsar taket aldrig under passagen, om man kommer in i högst 450 e/s.
- Förbi månen i rörelse går hälften av passagerna i 450 e/s över gränsen redan inne i fältet, och den fart slungan gav över 450 tas sedan tillbaka med tidskonstanten 3 s. Slungan ger alltså bestående fart bara under ungefär 415 e/s.
- Med gasen i botten i fri rymd blir jämviktsfarten enligt kravets ordalydelse ungefär 1 050 e/s, inte 450 (domarens räkning).

Frågan till beställaren är fråga 16.

## Den mänskliga kontrollen

Protokollet står i `spelprov-protokoll.md`: sju uppdrag på ungefär tio minuter, sedan frågorna. Starta med `./gradlew run` i katalogen `fysix2`, med skärmen vaken, och avsluta med Esc.

Frågorna, som de står i protokollet:

**Provflygningen**

1. **Den avgörande.** När uppdragen var slut: flög du vidare för att du ville, och är det roligt att flyga i gravitationen? Ditt besked: **fortsätt** eller **tänk om**.
2. Svarade skeppet direkt när du svängde, och gled det lagom trögt när du släppte gasen? (ja / nej, svängen / nej, trögheten)
3. Märktes gravitationen tydligt, och kunde du använda den: falla, landa, gå i bana, byta kurs runt en planet, få fart av månen? (ja / märktes men gick inte att använda / märktes knappt)
4. Kändes det som ett spel eller som en simulator? (spel / simulator / mittemellan)
5. Var skeppet lagom stort i bild, med den zoom du trivdes bäst med? (lagom / för stort / för litet)
6. Stod skeppet mitt i bilden som du ville, och stannade bilden vid banans ytterkant så att skeppet fick gå ut mot kanten? Syntes det på stjärnorna åt vilket håll du rörde dig när ingen planet var i bild? (ja / kameran gjorde inte så / stjärnorna hjälpte inte) *Omformulerad 2026-11-28, när kameran byggts om efter svaret på 15 a. Förut: "Såg du tillräckligt långt framåt när det gick fort, och syntes det på stjärnorna …"*
7. Gick det att byta mellan fönster och helskärm med F, utan att skärmen blev svart en stund eller bytte upplösning? (ja / nej / tangenten gjorde något annat)
8. Flöt bilden jämnt hela tiden, utan ryck? (ja / nej, det ryckte när …)
9. Vad saknade du mest, eller störde dig mest på? (en mening räcker)
10. Är värdena du hade när du slutade de du tyckte var bäst? (ja / nej, en tidigare flygning var bättre: säg ungefär vilken)

**Kvar från W0**

11. Fyller bilden hela fönstret, utan svarta kanter? (ja / nej)
12. När du ändrade fönstrets storlek: följde bilden med och fyllde det nya fönstret? (ja / nej)
13. Stängde Esc programmet? (ja / nej)

**Två beslut om kraven**

14. Är det okej att resten av de arton kraven som är större än vågen följer med till senare vågor enligt tabellen i `omfang.md`? (ja / nej)
15. Fyra ställen där det byggda skiljer sig från kravets ord: (a) bilden flyttas framåt i färdriktningen med farten, men bara upp till en gräns, så att skeppet aldrig hamnar utanför bilden; (b) zoom 1 betyder att 720 enheter av världen ryms på höjden på alla skärmar; (c) ett tangenttryck börjar verka inom en sextiondels sekund i stället för en hundratjugondel; (d) ett föremål som ligger mot en vägg när en måne i rörelse kommer emot det blir överkört: det ligger inne i månen tills den har passerat, och trycks aldrig genom väggen; vad som ska hända med klämda föremål bestäms i nästa våg. Är det okej att kraven skrivs om så att de säger det som är byggt? (ja / nej: säg vilken av a, b, c och d)

**Inför nästa våg** (avgör inte den här grinden)

16. Fartaket: **A.** 450 är högsta farten i fri rymd. **B.** 450 är farten skeppet sakta faller tillbaka till; fart man vunnit på en slunga eller med gasen nära en planet får man behålla en stund. Väljs B kommer en följdfråga om gas i fri rymd.

### Beställarens svar

Införda av byggaren enligt `docs/adr/0009`. Frågorna ställdes i chatten 2026-11-28 med samma ord som ovan, utom fråga 14 och 15, som löd så här:

> 14. Arton av vågens krav rymmer mer än den här vågen bygger. Kravet om väggar säger till exempel också att de ska kunna gå sönder. Är det okej att resten av dem följer med till senare vågor? Tabellen står i `docs/waves/W1/omfang.md`.
>
> 15. På fyra ställen skiljer sig det byggda från kravets ord. Är det okej att kraven skrivs om efter det byggda? Svara ja, eller säg vilken punkt du inte godtar: a) Bilden flyttas framåt med farten bara upp till en gräns, så att skeppet aldrig hamnar utanför bilden. b) Zoom 1 visar 720 enheter på höjden på alla skärmar. c) Ett tangenttryck verkar inom en sextiondels sekund i stället för en hundratjugondel. d) Ett föremål som ligger mot en vägg när månen kommer emot det blir överkört och ligger inne i månen tills den passerat. Det trycks aldrig genom väggen. Det kan inte hända i den här banan, så du kan inte se det själv.

**Svar 2026-11-28, i chatten, ordagrant:**

> 14. Ja, om det exploderar, eller mycket skott så ska det kunna gå sönder.
> 15. a) Om man är i en "rymd" som skeppet kan förflytta sig inom så ska skeppet alltid vara centrerat. Om man kommer mot en "kant" där skeppet inte kan åka igenom så kan man "frysa" kanten i ytterkant av skärmen och skeppet kan åka mot skärmen, om man åker åt andra hållet så appliceras "centreringen". Förstår du?
> 16.B
>
> Är det okej svar, eller är jag otydlig?

Vad svaren täcker, och vad de inte täcker:

| Fråga | Läge | Anmärkning |
|---|---|---|
| 1–13 | **Obesvarade.** | Provflygningen är inte gjord, såvitt byggaren vet. |
| 14 | **Ja.** | Beställaren har inte sagt om han läst tabellen i `omfang.md`; svaret räknas som givet utan egen kontroll av tabellen. Tillägget säger att väggar ska kunna gå sönder av explosioner och av många skott. Det är den del av FX_R07.03.05 som återstår; explosioner byggs i W4 och förstörbara väggar i W5 enligt planen. |
| 15 a | **Besvarad med ett annat beteende än det byggda.** | Skeppet ska stå mitt i bilden, och bilden ska stanna vid en kant skeppet inte kan passera. Byggaren har tolkat kanten som banans ytterkant och byggt om kameran (`docs/adr/0015`): FX_R08.01 är struket och FX_R08.18 har beställarens beteende. Om tolkningen är rätt ser beställaren i provflygningen (fråga 6). |
| 15 b, c, d | **Obesvarade.** | Skärmskalan, tangenttryckets fördröjning och undantaget för klämda föremål. |
| 16 | **B.** | 450 är farten skeppet sakta faller tillbaka till. Följdfrågan om gas i fri rymd är inte ställd än. Avgör inte den här grinden. |

**Svar 2026-11-28, senare samma dag, i chatten.** Byggaren hade då skrivit att kameraändringen var committad, att det gick att provflyga, och att tre saker återstod: fråga 1–13 efter flygningen ("Viktigast är fråga 1: fortsätt eller tänk om"), 15 b, c och d, och följdfrågan till 16 B; samt "Jag bygger ingenting nytt förrän jag har ditt svar på fråga 1." Beställaren svarade, ordagrant:

> jättebra, perfekt, bygg klart allt, detta funkar bra!

Vad svaret täcker, och vad det inte täcker:

| Fråga | Läge | Anmärkning |
|---|---|---|
| 1 | **Fortsätt.** | "bygg klart allt" är beskedet att bygga vidare. Beställaren säger inte uttryckligen att han har flugit, men det har han: `flygningar/` innehåller fyra flygningar sparade 22:05–22:06 samma kväll, se "Vad inspelningarna visar" nedan. |
| 2–13 | **Obesvarade.** | Styrning, gravitation, spel eller simulator, skeppets storlek, kameran, helskärm, jämn bild, vad som saknas, reglagevärden, och de tre fönsterfrågorna från W0. De fyra krav som vilar på fråga 2, 3, 4 och 7 (FX_R01.01, FX_R01.02, FX_R01.06, FX_R16.07) står därför kvar som påbörjade, inte klara. |
| 15 b, c, d | **Obesvarade.** | Byggaren bygger vidare på det som är byggt. FX_R19.03 står kvar som påbörjat. |
| Följdfråga till 16 B | **Obesvarad.** | Byggaren väljer ett förval för W2 och redovisar det i W2:s beslutsnotering, så att beställaren kan ändra det. |

**Vad inspelningarna visar** (lästa av byggaren ur `flygningar/`, som ligger utanför git):

| Flygning | Längd | Steg med gas | Steg med sväng | Ändrade värden när den tog slut |
|---|---|---|---|---|
| 22:05:58, nr 1 | 78 s | 1 007 | 441 | `camera.zoom` 2,03 (inzoomat med Z); `ship.radius` 5,714 (ett steg ned i panelen) |
| 22:06:02, nr 2 | 4 s | 80 | 0 | samma |
| 22:06:50, nr 1 | 18 s | 764 | 276 | inga |
| 22:06:56, nr 2 | 5 s | 0 | 0 | inga |

Det är sammanlagt knappt två minuter i luften, inte protokollets tio, och ingen av dem prövar reglagen mer än ett steg. Inspelningarna säger inte vad beställaren tyckte; det gör bara hans ord. Att han zoomade in till det dubbla i den längsta flygningen talar för att skeppet är för litet i startvyn (fråga 5), och tas med till den automatiska zoomen i W2.

Beskedet "bygg klart allt" läser byggaren också som att de kommande vågorna ska byggas utan att vänta på beställaren vid varje grind. Det som bara en människa kan bedöma samlas i varje vågs grindrapport som obekräftat, och inget sådant krav sätts till klart utan beställarens uttryckliga ord om just det.

