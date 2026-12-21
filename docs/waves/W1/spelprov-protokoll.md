# Provflygning W1: är det roligt att flyga i gravitation?

En person provar: du. Det tar ungefär tio minuter, plus så länge du själv har lust. Du behöver inte läsa något annat än den här sidan, fram till strecket. Svara i chatten med numret och ditt svar, till exempel "1 fortsätt, 2 ja, 3 ja".

**Bestämt i förväg.** Svarar du *fortsätt* på fråga 1 byggs nästa våg. Svarar du *tänk om*, eller är tveksam, byggs inget nytt förrän vi har pratat om vad som ska ändras.

## 1. Så startar du och styr

Sitt vid datorn med skärmen tänd, och kör i katalogen `fysix2`:

```
./gradlew run
```

| Tangent | Gör |
|---|---|
| Vänster och höger pil | Svänger |
| Upp-pil | Gasar |
| Z och X | Zoomar in och ut, så länge du håller tangenten |
| Tab | Öppnar och stänger reglagen. W och S väljer rad, A och D ändrar värdet 5 % per tryck |
| R | Börjar om på startplatsen. Dina reglagevärden och din zoom ligger kvar |
| F | Helskärm av och på |
| Esc | Avslutar |

Skeppet är den gröna pilen. Planeter är sandfärgade cirklar; den svaga, större ringen runt en planet visar hur långt dess dragning når. Väggar är blå linjer. Uppe till vänster står din fart och hur hårt gravitationen drar just nu. Zoomar du långt ut blir skeppet mycket litet; helt utzoomat visas det som en grön punkt.

Det finns inga vapen, ingen skada, inga motståndare och inget ljud än. Bilden zoomar inte själv än.

**Du behöver inte skriva upp något.** Varje gång du trycker R eller Esc sparas flygningen och de värden du hade, i mappen `fysix2/flygningar`. Avsluta därför med Esc, inte genom att stänga terminalen. Skulle det stå "Flyglabbet stannade:" i rött: tryck R och berätta det efteråt.

## 2. Prova det här, i tur och ordning

1. **Lyft och känn på skeppet (1 min).** Du står på planeten "hemma" med nosen uppåt. Känns skeppet för litet: håll Z så zoomar du in. Håll upp-pil en halv sekund och släpp: du lyfter en bit och faller tillbaka. Lyft igen, sväng och ge ett kort tryck gas: skeppet glider vidare åt det håll det redan rör sig.
2. **Landa (2 min).** Fall tillbaka mot "hemma" och bromsa med gasen så att du sätter ner skeppet mjukt och blir liggande. Slår du i hårt studsar du.
3. **Gå i bana (2 min).** Håll X en kort stund, tills du ser hela planeten. Den grå ringen som cirklar runt den är en sten som redan ligger i bana, med farten 110: gör som den. Korta tryck räcker: ett uppåt, sväng en kvarts varv, ett till. Håller du gasen inne längre än en sekund lämnar du planeten. Stenen går rakt igenom skeppet än så länge.
4. **Skruva på reglagen (1 min).** Tryck Tab och välj rad med W och S. Prova `ship.thrustAccel` (motorns styrka), `ship.turnRate` (hur fort skeppet svänger) och `gravity.shipFactor` (hur hårt gravitationen drar i skeppet; uppåt tar det stopp vid 1,98). Ändra annat om du vill, och fortsätt gärna skruva under resten av flygningen.
5. **Till "jätten" (1 min).** Flyg åt höger från "hemma". Efter en stund kommer två blå block. Öppningen mitt emellan dem pekar rakt på "jätten", en större planet: flyg hellre över det övre blocket eller under det nedre. "Jätten" drar hårdare än motorn orkar rakt upp. Blir du liggande på den: lägg nosen längs ytan och håll gasen inne, så tar skeppet fart längs marken och lättar efter ett par sekunder. Går det inte, tryck R.
6. **Slunga förbi månen (2 min).** En måne går runt "jätten", moturs, ett varv på knappt en och en halv minut. Zooma ut med X så att du ser den. Läs av farten när du passerar blocken, släpp gasen, och passera tätt bakom månen, på sidan den kommer ifrån. Läs av farten igen när du är ute ur "jättens" svaga ring. Bakom månen ska ge fart, framför ska ta fart. Det är svårt, och vinsten är liten i den här vågen, som mest ungefär 60. Slungan förstärks i nästa våg; ett par försök räcker.
7. **Väggar, helskärm, fönster (1 min).** Flyg in i en blå vägg: du ska studsa eller glida längs den, inte fastna och inte åka igenom. Tryck F, och F igen. Dra sedan i fönstrets hörn så att det blir större och mindre.

**Nu är uppdragen slut.** Flyg vidare om du har lust, och sluta när du inte har det. Lägg märke till om du fortsatte, och ungefär hur länge. Avsluta med Esc.

## 3. Frågorna

1. **Den avgörande.** När uppdragen var slut: flög du vidare för att du ville, och är det roligt att flyga i gravitationen? Ditt besked: **fortsätt** eller **tänk om**.
2. Svarade skeppet direkt när du svängde, och gled det lagom trögt när du släppte gasen? (ja / nej, svängen / nej, trögheten)
3. Märktes gravitationen tydligt, och kunde du använda den: falla, landa, gå i bana, byta kurs runt en planet, få fart av månen? (ja / märktes men gick inte att använda / märktes knappt)
4. Kändes det som ett spel eller som en simulator? (spel / simulator / mittemellan)
5. Var skeppet lagom stort i bild, med den zoom du trivdes bäst med? (lagom / för stort / för litet)
6. Stod skeppet mitt i bilden som du ville, och stannade bilden vid banans ytterkant så att skeppet fick gå ut mot kanten? Syntes det på stjärnorna åt vilket håll du rörde dig när ingen planet var i bild? (ja / kameran gjorde inte så / stjärnorna hjälpte inte)
7. Gick det att byta mellan fönster och helskärm med F, utan att skärmen blev svart en stund eller bytte upplösning? (ja / nej / tangenten gjorde något annat)
8. Flöt bilden jämnt hela tiden, utan ryck? (ja / nej, det ryckte när …)
9. Vad saknade du mest, eller störde dig mest på? (en mening räcker)
10. Är värdena du hade när du slutade de du tyckte var bäst? (ja / nej, en tidigare flygning var bättre: säg ungefär vilken)

## 4. Tre frågor som blev över från förra gången

Förra gången fick vi inte ditt uttryckliga svar på tre saker om fönstret.

11. Fyller bilden hela fönstret, utan svarta kanter? (ja / nej)
12. När du ändrade fönstrets storlek: följde bilden med och fyllde det nya fönstret? (ja / nej)
13. Stängde Esc programmet? (ja / nej)

## 5. Två beslut om kraven

**Krav som är större än vågen.** Arton av vågens krav rymmer mer än den här vågen bygger: kravet om väggar säger till exempel också att de ska kunna gå sönder, och väggarna finns nu medan det andra byggs i en senare våg. Förslaget är att de arton står kvar som påbörjade, inte klara, när den här vågen stängs, och att resten av vart och ett byggs senare enligt tabellen i `omfang.md`, där du kan se dem krav för krav.

14. Är det okej att resten av de arton kraven följer med till senare vågor enligt tabellen? (ja / nej)

**Tre ställen där det byggda skiljer sig från kravets ord.** Punkt (a), om kameran, är besvarad 2026-11-28: beställaren ville ha skeppet mitt i bilden, och kameran är ombyggd så (`docs/adr/0015`). Kvar är tre: (b) Zoom 1 betyder att 720 enheter av världen ryms på höjden på alla skärmar, i stället för en enhet per bildpunkt. (c) Ett tangenttryck börjar verka inom en sextiondels sekund i stället för en hundratjugondel, eftersom tangenterna läses en gång per bildruta. (d) Ett föremål som ligger mot en vägg när en måne i rörelse kommer emot det blir överkört: det ligger inne i månen tills den har passerat. Det trycks aldrig genom väggen, och vad som ska hända med klämda föremål bestäms i nästa våg.

15. Är det okej att kraven skrivs om så att de säger det som är byggt? (ja / nej: säg vilken av b, c och d)

## 6. Inför nästa våg

*Den här frågan avgör inte den här grinden. Svaret behövs innan nästa våg börjar.*

Nästa våg bygger ett tak för farten: kravet säger att fart över 450 bromsas ned. I dag finns inget tak; 450 når du efter drygt två sekunders gas, om du vill känna efter.

16. Vilket ska gälla?
    - **A. 450 är högsta farten i fri rymd.** Du kommer aldrig märkbart över 450 ute i rymden, hur du än gasar eller slungar.
    - **B. 450 är farten skeppet sakta faller tillbaka till.** Fart du har vunnit på en slunga eller med gasen nära en planet får du behålla en stund, också över 450, innan den sjunker tillbaka.

    Väljer du B kommer en följdfråga: om gasen i botten ute i fri rymd också ska kunna ta dig över 450.

---

*Du som provflyger behöver inte läsa längre än hit. Här står inga svar och ingen underskrift: de är dina, och förs in ordagrant i grindrapporten först när du har gett dem.*

## 7. Spårbarhet

Vilken fråga som hör till vilket krav. "Väntar" betyder att kravet inte kan bli klart utan beställarens svar. "Test" betyder att kravet står som klart på tester och att svaret är ett intryck utöver det.

| Fråga | Krav | Läge |
|---|---|---|
| 1 | Planens beslut för W1: fortsätt eller tänk om. Stöd för FX_R01.02 | Beslut |
| 2 | FX_R01.01 (rotation, dragkraft, tröghet) | Väntar |
| 2 | FX_R02.01 (direkt rotation), FX_R02.02 (gas läggs till farten). `kravrevisor` N6 ber om intrycket för FX_R02.01 | Test |
| 3 | FX_R01.02 (gravitationen påverkar mest och går att utnyttja) | Väntar |
| 3 | FX_R04.13 (slunga), FX_R04.23 (bana) | Test |
| 3 | FX_R04.11 (studs mot kropp och vila på den; landning som tillstånd återstår) | Pågår, se fråga 14 |
| 4 | FX_R01.06 (spelkänsla före korrekthet) | Väntar |
| 5 | Underlag till W2: FX_R08.02, FX_R08.03, FX_R08.10. Frågan noterades i W0:s grindrapport, avsnitt Mänsklig kontroll, punkt 1. `bildgranskare` N1 | Planerade |
| 6 | FX_R08.18 (skeppet mitt i bilden; bilden stannar vid banans kant), beställarens besked 2026-11-28, `docs/adr/0015` | Test; beställaren ser själv om det blev som han menade |
| 6 | FX_R14.09 (stjärnbakgrunden visar fart och riktning). `kravrevisor` N6 | Test |
| 7 | FX_R16.07 (fönster och helskärm utan byte av upplösning) | Väntar |
| 8 | FX_R04.01 (utjämnad ritning mellan stegen), FX_R18.16 (mätvärden visas) | Test |
| 8 | W0:s grindrapport, öppen punkt 12: jämn rörelse | Obekräftat sedan W0 |
| 9 | Öppen fråga, inget krav i förväg. Fångar också uppdrag 7, väggarna: FX_R04.18, FX_R04.19 | – |
| 10 | FX_R01.07, FX_R18.20 (pågår); FX_R16.11, FX_R18.09 (test); startvärdena i kapitel 21. Underlaget är filerna i `flygningar/` | Underlag |
| 11, 12, 13 | W0:s grindrapport, öppen punkt 12: fönstret fylls, storleken går att ändra, Esc stänger. Fråga 12 stöder också FX_R16.07 | Obekräftat sedan W0 |
| 14 | FX_R01.07, FX_R04.03, FX_R04.07, FX_R04.11, FX_R04.17, FX_R04.19, FX_R05.06, FX_R07.03.01, FX_R07.03.05, FX_R07.03.16, FX_R07.10, FX_R11.14, FX_R14.19, FX_R18.07, FX_R18.08, FX_R18.19, FX_R18.20, FX_R19.06 | Pågår; tabellen "Större än vågen" i `omfang.md` |
| 15 | (a) besvarad, se fråga 6; (b) enheterna i kapitel 3 och `docs/adr/0011`; (c) FX_R19.03 | Pågår; tabellen "Preciserade av byggaren" i `omfang.md` |
| 15 | (d) FX_R04.18 (inget passerar genom en vägg eller en fast kropp), med undantaget för klämda föremål; vad klämning ska betyda avgörs av FX_R04.28 i W2. `docs/adr/0014`, Klämning | Står som klart på tester; undantaget väntar på beskedet |
| 16 | FX_R04.15 (mjukt fartak, W2). Underlag: `flyglabb.md`, avsnitt 5 | Planerat; avgör inte W1 |

Så läses svaren:

- FX_R01.01, FX_R01.02, FX_R01.06 och FX_R16.07 är bekräftade bara om svaret på fråga 2, 3, 4 respektive 7 är "ja" (fråga 4: "spel"). Alla andra svar, och uteblivna svar, betyder obekräftat.
- Fråga 3 räknar upp fem saker. Svarar beställaren något annat än "ja" behöver byggaren fråga vilken av dem som inte gick. `flyglabb-domare` har mätt att månens tillskott är litet i W1 (N2) och avråder från att döma slungan slutgiltigt nu.
- Ett "ja" på fråga 14 täcker principen och tabellen som helhet. Har beställaren inte läst tabellen ska det stå "utan egen kontroll" där svaret förs in (`docs/adr/0009`). `kravrevisor` har bett om besked krav för krav; det ger den här frågan inte.
- Ett "ja" på fråga 15 täcker de fyra punkterna som de står i frågan, inte andra ändringar av samma krav. Punkt (d) kan inte inträffa i den medföljande banan (`omfang.md`: månens väg går som närmast 718 e från en vägg), så beställaren kan inte ha sett den; ett "ja" till den ges utan egen kontroll och ska föras in så.
- Fråga 16 har två alternativ, medan `flyglabb-domare` ställde två frågor. Enligt domarens räkning ger kravets nuvarande lydelse ungefär 1 050 e/s i fri rymd med gasen i botten. Alternativ B säger inget om gas i fri rymd; väljs B ställer byggaren följdfrågan som står under alternativen, och svaret på den förs in för sig.
- Ett allmänt "ja på allt" täcker frågorna som de står här, inte mer.

## 8. Det byggaren inte kan avgöra

- Hur styrningen känns: om skeppet är trögt på rätt sätt och svarar direkt i svängen.
- Hur det ser ut i rörelse: om bilden flyter, om skeppet är lagom stort, om man ser det man behöver se.
- Om gravitationen går att läsa och använda med ögat, utan mätvärden.
- Om det är roligt, och om man vill fortsätta.
- Vilka reglagevärden som känns rätt.
- Hur helskärm beter sig på beställarens skärm, och om tangenterna F, Z och X gör det de ska i fönstret. Ingen har prövat tangenterna i fönstret (`omfang.md`).

Byggaren har startat programmet och sett i loggen att det gick i 13 sekunder utan fel, men har inte sett fönstret (`omfang.md`). Den som skrev det här protokollet har läst koden och banan och kört flyglabbets logik utan fönster, men har varken startat programmet eller flugit. Det som sägs ovan om vad som syns på skärmen är räknat ur koden och datafilerna, inte sett.

## 9. Till byggaren: vad som är kontrollerat, och fynd

Kontrollerat 2026-11-28 mot commit `eaad823`, och justerat samma dag mot commit `f04fd19`: raderna om "jätten", panelens gräns och panelens steg nedan är körda på nytt mot den. Inget i repot är ändrat utom den här filen, som ersatte `spelprov.md`.

**Kört**, med ett eget program mot de byggda klasserna (`LabSession` med de medföljande filerna, 60 bildrutor i sekunden, utanför repot):

| Påstående i protokollet | Utfall |
|---|---|
| Skeppet står på "hemma" med nosen uppåt | Start i (2500, 4306), 90°, fart 0; orört i 60 s står det kvar |
| Varje rad i panelen går att ändra, 5 % per tryck | 20 rader; A och D på var och en utan att labbet stannar. 40 tryck på A på `ship.turnStop` ger 0,007, inte noll |
| W, A, S, D med stängd panel glöms | Fem tryck med stängd panel; när panelen öppnas står markören på första raden med oförändrat värde |
| Z och X zoomar medan de hålls | X i 0,6 s: 1,0 till 0,5. Gränserna 0,05 och 16 håller |
| R sparar flygningen och behåller värdena | En flygning lämnas vid R och en vid stängning; värdefilens rader märker ändrade värden med startvärdet; zoomen ligger kvar efter R |
| En halv sekund gas lyfter och skeppet faller tillbaka | 53 e över ytan som högst; efter 40 s ligger det still på startplatsen |
| Mer än en sekund gas lämnar planeten | 1,2 s gas rakt upp: ute ur fältet efter 19 s, med farten 31 e/s kvar |
| Höger pil svänger åt höger | Från nosen upp till nosen åt höger |
| På "jätten" kommer man loss längs ytan, inte rakt upp; R finns kvar | Skeppet blev liggande. Gas längs ytan: lättar efter 2,3 s, ute ur fältet efter 6,3 s. Gas 45° upp från ytan: 2,2 s och 7,8 s. Gas 70° upp (inom 2°) och rakt upp: lättar inte på 30 s. R gav startplatsen och en sparad flygning |
| `gravity.shipFactor` tar stopp vid 1,98 | 40 tryck på D ger 1,980 och labbet går vidare |
| Lika många tryck ned som upp ger samma tal | `ship.turnStop` och `ship.thrustAccel`: 40 tryck åt ena hållet och 40 tillbaka ger startvärdet, och värdefilen märker dem inte som ändrade. Tryck som panelen avvisar vid en gräns räknas inte |

**Läst, inte kört:** tangenterna (`desktop/.../Keys.java`), hjälpraden och mätvärdena (`client-core/.../internal/LabHud.java`), färger och vad som ritas (`SceneBuilder.java`, `Palette.java`), punkten som märker ut skeppet när zoomen är under ungefär 0,17 (`SceneBuilder.java`, `SHIP_MARKER`), helskärm (`FlightLab.toggleFullscreen`), att filerna skrivs till `flygningar/` (`FlightFiles.java`, `desktop/build.gradle.kts`), banans mått (`assets/levels/flyglabb.json`).

**Från `flyglabb-domare`, inte kört av mig:** att det går att lyfta från månen, att mittporten är krockkurs, månens tillskott på högst cirka 64 e/s vid 250 e/s, 450 e/s efter 2,25 s gas, och råden om korta tryck för att gå i bana. Domaren har kört om sina prov mot commit `eaad823` (`flyglabb.md`, Omgranskning) och skriver att steg 1, 2, 3 och 6 stämmer med körningarna. De två rättningarna av krockmodellen därefter (`docs/adr/0014`) har domaren inte granskat i den rapporten.

Inga hinder och inga brister funna den här gången. Noteringar:

| Nr | Allvar | Vad | Var | Varför det spelar roll |
|---|---|---|---|---|
| 1 | Notering | Äldre dokument hänvisar till `docs/waves/W1/spelprov.md`, som nu heter `spelprov-protokoll.md` | `docs/adr/0013-efter-granskningen-av-w1.md` rad 7; `arkitektur.md` rad 39; `krav.md` rad 249; `flyglabb.md` rad 91, 166 och 216 | `docs/adr/0014` säger att filen bytt namn, så hänvisningarna går att följa. Den första versionens fynd finns i git-historiken (commit `eaad823`) |
| 2 | Notering | Gränsen för att komma loss från "jätten" ligger nära 70° upp från ytan: i min körning lättade skeppet inte på 30 s med gasen 70° upp (inom 2°), medan domaren anger att det går upp till 70° | Körningen ovan; `flyglabb.md` N15 | Protokollet säger därför "längs ytan" och inte en vinkel, och hänvisar till R om det inte går |
| 3 | Notering | Värdefilen visar värdena när flygningen tog slut, inte hur de var under den. Varje ändring finns i loggen och som kommando i inspelningen | `LabSession.java`, metoderna `finishFlight` och `tuningLines` | Svarar beställaren på fråga 10 att en tidigare flygning var bättre är det den flygningens fil som gäller; skruvade han vidare efter det bästa läget i samma flygning behöver loggen läsas |
| 4 | Notering | Flygningen sparas inte om programmet avbryts från terminalen | `docs/adr/0013`, Följder; `FlightLab.dispose` | Protokollet ber honom avsluta med Esc |
| 5 | Notering | Mellan zoom ungefär 0,5 och 0,17 är skeppet 6 till 2 bildpunkter i ett fönster som är 720 högt, utan märke; under 0,17 ritas en grön punkt på 3 bildpunkter (läst och räknat, inte sett) | `SceneBuilder.java`, `SHIP_MARKER`; `bilder.md` N1 | Ringen i FX_R08.10 kommer i W2. Fråga 5 fångar intrycket |
| 6 | Notering | Uppdrag 6 ber om något som domaren mätt som svårt: vid 250 e/s slutar 46 % av passagerna utan gas i "jätten", och 4,4 % av de rena ger mer än 20 e/s | `flyglabb.md` N2 | Ett "nej" om slungan säger mer om W1:s värden än om idén. Protokollet säger att vinsten är liten och att slungan förstärks i W2 |
| 7 | Notering | Avsnitt 3 har tio frågor, inte åtta. FX_R01.06 behöver en egen fråga, `kravrevisor` N6 bad om intrycken i fråga 6, och fråga 10 ersätter att skriva upp värdena | Avsnitt 3 | Vill man korta: fråga 6 gäller krav som redan står som klara på tester |
