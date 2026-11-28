# Grindrapport W1 Flyglabb A

Datum: 2026-11-28. Granskad commit: `f04fd19`. Dator: Apple M1, macOS, 2560 × 1600.

**Läge: byggd, granskad två gånger, inget hinder kvar. Grinden väntar på beställarens provflygning.** Ingen människa har ännu sett fönstret eller flugit skeppet. Vågens fråga, om det är roligt att flyga i ett gravitationsfält, kan bara beställaren svara på.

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

55 krav, alla Ska. Se `docs/krav/matris.md`, avsnitt W1, och `omfang.md`.

| Läge | Antal | Vad som krävs |
|---|---|---|
| Klara, visade av tester | 31 | – |
| Väntar på provflygningen | 4 | Beställarens svar på fråga 2, 3, 4 och 7 nedan |
| Preciserade av byggaren | 2 | Beställarens besked på fråga 15 |
| Större än vågen | 18 | Beställarens besked på fråga 14 |

`kravrevisor` bedömer 30 av de 31 klara som visade och ett som delvis visat (FX_R18.16, där rittiden mättes i otestad kod). Det är rättat efter revisorns rapport: mätningen görs nu av `FrameTimer`, som har test. Revisorn har inte granskat den rättningen.

Planen säger att varje Ska-krav i vågen ska vara klart vid grinden. Det är 31 av 55. De övriga 24 kan inte bli klara utan beställarens besked, och 18 av dem inte förrän i senare vågor.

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
6. Såg du tillräckligt långt framåt när det gick fort, och syntes det på stjärnorna åt vilket håll du rörde dig när ingen planet var i bild? (ja / såg för lite framåt / stjärnorna hjälpte inte)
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

*Inget svar är infört än. Svaren förs in här ordagrant, med datum och var de gavs, enligt `docs/adr/0009`: inte mer än svaret täcker, obekräftade punkter som obekräftade, och "utan egen kontroll" där beställaren godtar något på byggarens redovisning (det gäller fråga 14 om tabellen inte är läst, och punkt 15 d, som inte kan inträffa i den medföljande banan).*

Grinden är passerad när fråga 1 är besvarad med "fortsätt" och svaren är införda här. Vid "tänk om" eller tvekan byggs inget nytt förrän beställaren och byggaren har talats vid.
