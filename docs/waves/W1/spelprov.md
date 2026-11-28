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
| Tab | Öppnar och stänger reglagen. W och S väljer rad, A och D ändrar värdet. Ett tryck är ett steg |
| R | Börjar om från start. Dina reglagevärden ligger kvar |
| F11 | Helskärm av och på. På din MacBook: håll fn, så visas F11 på raden ovanför tangenterna |
| Esc | Avslutar. Reglagevärdena sparas inte |

Skeppet är den gröna pilen. Planeter är sandfärgade cirklar; den svaga, större cirkeln runt en planet visar hur långt dess dragning når. Väggar är blå linjer. Uppe till vänster står din fart och hur hårt gravitationen drar just nu.

Det finns inga vapen, ingen skada, inga motståndare och inget ljud än: skeppet studsar bara. Bilden zoomar inte själv än. Du ställer den för hand med reglaget `camera.zoom`.

**Känt just nu, så att du slipper råka ut för det:**

- Ändra inte den översta raden i reglagen, `ship.mass`. Då stannar programmet och du får starta om. Tryck S en gång innan du trycker A eller D.
- Tryck inte W, A, S eller D medan reglagen är stängda. Trycken sparas och utförs när du öppnar dem.
- macOS använder själv F11 till "Visa skrivbordet". Visas skrivbordet i stället för helskärm: säg det, det är också ett svar.

## 2. Prova det här, i tur och ordning

1. **Känn på skeppet (1 min).** Håll upp-pil en sekund och släpp: skeppet glider vidare. Sväng runt och gasa emot tills farten är nära noll.
2. **Fall mot "hemma" (2 min).** I början ser du bara skeppet och stjärnor. Gasa rakt fram, åt höger. Efter några sekunder dyker en planet upp. Släpp gasen och låt dig falla. Du studsar mot ytan (riktig landning byggs senare). Lyft igen.
3. **Gå i bana (2 min).** Flyg runt "hemma" utan att röra ytan och med så lite gas som möjligt. Den grå ringen som cirklar runt planeten är en sten som redan ligger i bana, med farten 110: gör som den. Stenen går rakt igenom skeppet än så länge.
4. **Skruva på reglagen (1 min).** Tryck Tab och sedan S tills markören `>` står på `camera.zoom`. Tryck A ett tiotal gånger, tills du ser hela planeten. Prova sedan `ship.thrustAccel` (motorns styrka), `ship.turnRate` (hur fort skeppet svänger) och `gravity.shipFactor` (hur hårt gravitationen drar i skeppet). Ändra annat om du vill.
5. **Till "jätten" (1 min).** Flyg rakt åt höger från "hemma". Du passerar en port, två blå block med en öppning emellan, och kommer till en större planet. Nära ytan drar den hårdare än motorn orkar. Fastnar du där eller på månen: tryck R, eller höj `ship.thrustAccel`.
6. **Slunga förbi månen (2 min).** En måne går runt "jätten", moturs, ett varv på knappt en och en halv minut. Passera tätt bakom den, på sidan den kommer ifrån, utan att gasa. Jämför farten före och efter. Prova sedan framför den. Bakom ska ge fart, framför ska ta fart.
7. **Väggar, helskärm, fönster (1 min).** Flyg in i en blå vägg: du ska studsa, inte fastna och inte åka igenom. Tryck F11, och F11 igen. Dra sedan i fönstrets hörn så att det blir större och mindre.

**Nu är uppdragen slut.** Flyg vidare om du har lust, och sluta när du inte har det. Lägg märke till om du fortsatte, och ungefär hur länge.

**Innan du trycker Esc:** öppna reglagen och skriv upp de värden du har ändrat. Ett foto av skärmen går bra. De försvinner när programmet stängs.

## 3. Frågorna

1. **Den avgörande.** När uppdragen var slut: flög du vidare för att du ville, och är det roligt att flyga i gravitationen? Ditt besked: **fortsätt** eller **tänk om**.
2. Svarade skeppet direkt när du svängde, och gled det lagom trögt när du släppte gasen? (ja / nej, svängen / nej, trögheten)
3. Märktes gravitationen tydligt, och kunde du använda den: falla, gå i bana, få fart av månen? (ja / märktes men gick inte att använda / märktes knappt)
4. Kändes det som ett spel eller som en simulator? (spel / simulator / mittemellan)
5. Var skeppet lagom stort i bild? (lagom / för stort / för litet) Säg gärna vilket värde på `camera.zoom` du hamnade på.
6. Gick det att byta mellan fönster och helskärm med F11, utan att skärmen blev svart en stund eller bytte upplösning? (ja / nej / tangenten gjorde något annat)
7. Flöt bilden jämnt hela tiden, utan ryck? (ja / nej, det ryckte när …)
8. Vad saknade du mest, eller störde dig mest på? (en mening räcker)

Skicka också med de reglagevärden du tyckte blev bäst, med namn och tal. De är underlaget för spelets nya startvärden.

## 4. Tre frågor som blev över från förra gången

Förra gången fick vi inte ditt uttryckliga svar på tre saker om fönstret.

9. Fyller bilden hela fönstret, utan svarta kanter? (ja / nej)
10. När du ändrade fönstrets storlek: följde bilden med och fyllde det nya fönstret? (ja / nej)
11. Stängde Esc programmet? (ja / nej)

## 5. Ett beslut om kraven

Arton av vågens krav rymmer mer än den här vågen bygger: kravet om krockar säger till exempel också "landning", och krock och studs är klara nu medan landningen byggs i nästa våg. Förslaget är att de arton står kvar som påbörjade, inte klara, när den här vågen stängs, och att resten av vart och ett byggs senare enligt tabellen i `omfang.md`.

12. Är det okej att resten av de arton kraven följer med till senare vågor enligt tabellen? (ja / nej)

---

*Du som provflyger behöver inte läsa längre än hit. Här står inga svar och ingen underskrift: de är dina, och förs in ordagrant i grindrapporten först när du har gett dem.*

## 6. Spårbarhet

Vilken fråga som hör till vilket krav. "Väntar" betyder att kravet inte kan bli klart utan beställarens svar. "Test" betyder att kravet redan är visat med test och att svaret är ett intryck utöver det.

| Fråga | Krav | Läge |
|---|---|---|
| 1 | Planens beslut för W1: fortsätt eller tänk om. Stöd för FX_R01.02 | Beslut |
| 2 | FX_R01.01 (rotation, dragkraft, tröghet) | Väntar |
| 2 | FX_R02.01 (direkt rotation), FX_R02.02 (gas läggs till farten) | Test |
| 3 | FX_R01.02 (gravitationen påverkar mest och går att utnyttja) | Väntar |
| 3 | FX_R04.13 (slunga), FX_R04.23 (bana) | Test |
| 3 | FX_R04.11 (studs mot kropp; landning återstår) | Pågår, se fråga 12 |
| 4 | FX_R01.06 (spelkänsla före korrekthet) | Väntar |
| 5 | FX_R08.01 (kameran följer och ser framåt) | Test |
| 5 | Underlag till W2: FX_R08.02, FX_R08.03, FX_R08.10. Frågan noterades i W0:s grindrapport, avsnitt Mänsklig kontroll, punkt 1 | Planerade |
| 6 | FX_R16.07 (fönster och helskärm utan byte av upplösning) | Väntar |
| 7 | FX_R04.01 (utjämnad ritning mellan stegen), FX_R18.16 (mätvärden visas) | Test |
| 7 | W0:s grindrapport, öppen punkt 12: jämn rörelse | Obekräftat sedan W0 |
| 8 | Öppen fråga, inget krav i förväg. Fångar också uppdrag 7, väggarna: FX_R04.18, FX_R04.19 | – |
| Reglagevärdena | FX_R01.07, FX_R18.20 (pågår); FX_R16.11 (test); startvärdena i kapitel 21 | Underlag |
| 9, 10, 11 | W0:s grindrapport, öppen punkt 12: fönstret fylls, storleken går att ändra, Esc stänger. Fråga 10 stöder också FX_R16.07 | Obekräftat sedan W0 |
| 12 | FX_R01.07, FX_R04.03, FX_R04.07, FX_R04.11, FX_R04.17, FX_R04.19, FX_R05.06, FX_R07.03.01, FX_R07.03.05, FX_R07.03.16, FX_R07.10, FX_R11.14, FX_R14.19, FX_R18.07, FX_R18.08, FX_R18.19, FX_R18.20, FX_R19.06 | Pågår; tabellen står i `omfang.md` |

Så läses svaren:

- FX_R01.01, FX_R01.02, FX_R01.06 och FX_R16.07 är bekräftade bara om svaret på fråga 2, 3, 4 respektive 6 är "ja" (fråga 4: "spel"). Alla andra svar, och uteblivna svar, betyder obekräftat.
- Ett "ja" på fråga 12 täcker principen och tabellen som helhet. Har beställaren inte läst tabellen ska det stå "utan egen kontroll" där svaret förs in (`docs/adr/0009`).
- Ett allmänt "ja på allt" täcker frågorna som de står här, inte mer.

## 7. Det byggaren inte kan avgöra

- Hur styrningen känns: om skeppet är trögt på rätt sätt och svarar direkt i svängen.
- Hur det ser ut i rörelse: om bilden flyter, om skeppet är lagom stort, om man ser det man behöver se.
- Om gravitationen går att läsa och använda med ögat, utan mätvärden.
- Om det är roligt, och om man vill fortsätta.
- Vilka reglagevärden som känns rätt.
- Hur helskärm beter sig på beställarens skärm, och om F11 når programmet.

Byggaren har startat programmet och sett i loggen att det gick i 14 sekunder utan fel, men har inte sett fönstret (`omfang.md`). Den som skrev det här protokollet har läst koden och banan men varken startat programmet eller flugit. Det som sägs ovan om vad som syns på skärmen är räknat ur koden och datafilerna, inte sett.

## 8. Till byggaren: fynd inför provflygningen

Kontrollerat 2026-11-28 mot commit `2845ef6`: `FlightLab.java`, `Keys.java`, `LabHud.java`, `LabInterface.java`, `Camera.java`, `SceneBuilder.java`, `TuningPanel.java`, `ClientTuning.java`, `Controls.java`, `World.java`, `Tuning.java`, `Bodies.java`, `Match.java`, `assets/levels/flyglabb.json`, `assets/data/tuning.json`, `assets/data/ships/fighter.json` och `build/labb/rapport.md`. "Kört" betyder ett eget litet program mot de byggda klasserna, utanför repot. Inget i repot är ändrat utom den här filen.

| Nr | Allvar | Vad | Var | Varför det spelar roll |
|---|---|---|---|---|
| 1 | **Hinder** | Ett tryck på A eller D på reglagens översta rad, `ship.mass`, kastar `IllegalArgumentException: unknown tuning value 'ship.mass'` i simuleringens steg. Flyglabbet ersätts av felskärmen och kommer inte tillbaka; bara Esc fungerar. Kört: av panelens 21 rader är det bara den raden som kastar. | `FlightLab.java` 195–199 skickar varje värde som klienten inte känner till simuleringen; `World.java` 104–108 avvisar namn som `Tuning.java` inte har; `ship.mass` står först i `assets/data/tuning.json` och är raden som är vald när panelen öppnas | Det första naturliga trycket i panelen avslutar provflygningen, och alla inställda värden går förlorade. Protokollet varnar för det, men en varning är inte en rättning |
| 2 | **Hinder** för fråga 6 | På beställarens dator är macOS kortkommando "Visa skrivbordet" påslaget och bundet till F11 (kontrollerat: `defaults read com.apple.symbolichotkeys`, post 36 och 37, tangentkod 103). Datorn är en MacBook Pro med Touch Bar, där F11 bara nås med fn. Antaget, inte prövat: att macOS då tar tangenten innan programmet får den | `Keys.java` 23: helskärm ligger bara på F11 | FX_R16.07 väntar på beställarens svar. Når tangenten inte programmet kan han inte svara. Förslag: en tangent till för helskärm, eller be honom stänga av kortkommandot |
| 3 | **Brist** | W, A, S och D som trycks medan panelen är stängd ligger kvar som väntande tryck och utförs när panelen öppnas (kört mot `Controls`: `takePress` ger `true` långt efter att tangenten släppts). Tillsammans med fynd 1 räcker ett tidigare tryck på A eller D för att Tab ska ge felskärmen | `Controls.java`, metoden `set`; `FlightLab.java` 160–173 frågar bara efter trycken när panelen är öppen | Den som provar WASD för att styra får ett värde ändrat utan att se det, eller felskärmen |
| 4 | **Brist** | Med startvärdet `camera.zoom` 2,0 visar bilden 640 × 360 e på varje skärm. "Hemma" är 600 e tvärs över, portens öppning 600 e, "jätten" 1 000 e, månens bana 3 200 e. Vid start ligger planetens yta 1 100 e bort, så bilden visar bara skepp, stjärnor och en svag båge. Zoom 1,0 kräver 14 tryck på A (kört) | `Camera.java` (`REFERENCE_HEIGHT` 720, `pixelsPerUnit`); `assets/data/tuning.json`; `assets/levels/flyglabb.json` | Automatisk zoom kommer i W2. Risken är att den avgörande frågan besvaras om kameran och inte om gravitationen. Hur det känns kan jag inte avgöra; måtten är räknade, inte sedda. Förslag att överväga: ett lägre startvärde för provflygningen, eller egna tangenter för zoom |
| 5 | **Brist** | Panelens steg är 5 % bara för värden över 1. Under 1 är steget 0,05: `ship.turnStop` (0,05) blir 0 på ett tryck, `ship.turnRamp` (0,1) på två, och nästa tryck ger negativa värden. Inga gränser finns: `camera.zoom` når 0 efter 34 tryck (kört). Vad som händer vid noll och negativa värden är inte prövat | `TuningPanel.java`, metoden `adjust` | Planen vill ha värdena skruvade "tills det känns rätt" och införda i kapitel 21. Svängens tillslag och stopp, som fråga 2 gäller, går inte att finjustera |
| 6 | Notering | Ändrade värden sparas inte och loggas inte; Esc tappar dem. Protokollet ber beställaren skriva upp dem för hand | `FlightLab.java`, metoden `apply` | En loggrad per ändring, eller alla värden vid avslut, skulle göra svaret säkrare |
| 7 | Notering | Felskärmen säger "Flyglabbet kan inte startas:" också när felet kommer mitt i flygningen | `LabHud.java` 110 | Missvisande för den som just flög |
| 8 | Notering | Teckensnittet som följer med libGDX saknar tecknet "²" (kontrollerat i `lsans-15.fnt`: tecken 178 finns inte; å, ä och ö finns). Antaget: raden visar då "e/s" i stället för "e/s²" | `LabHud.java` 39 | Enheten för gravitation ser ut som en fart |
| 9 | Notering | Månens ytgravitation är lika med motorns kraft (1,00 i fysiklabbets rapport), "jättens" är 1,25 gånger. Protokollet hänvisar till R | `assets/levels/flyglabb.json`; `build/labb/rapport.md`, avsnittet Den medföljande banan | Ett skepp som blir liggande på månen kommer inte loss med motorn ensam. Om det är avsett vet jag inte |
| 10 | Notering | Skepp och fria föremål krockar inte med varandra; stenen går igenom skeppet | `World.java`, metoden `step`: fria föremål prövas bara mot väggar och kroppar | Protokollet säger det, så att det inte rapporteras som fel |
| 11 | Notering | Rolldefinitionen och `docs/playtest/README.md` kallar filen `spelprov-protokoll.md`; uppdraget angav `spelprov.md` | `.claude/agents/spelprovsledare.md` 14; `docs/playtest/README.md` 7 | Namnen bör stämma med varandra |
| 12 | Notering | Inga frågor från `flyglabb-domare` eller `telemetrianalytiker` finns under `docs/waves/W1/`. Jag läste `build/labb/rapport.md` i stället (25 av 25 krav, 8 av 10 riktvärden) och körde inte om labbet. De två avvikelserna, svängen vid 250 e/s och det mjuka fartakets marginal vid 600 e/s, går inte att bedöma med ögat och har inte blivit frågor | `build/labb/rapport.md` | Lämnar domaren frågor före provflygningen ska de läggas till här |

Rättas fynd 1–3 ska de tre punkterna under "Känt just nu" i avsnitt 1 tas bort, och raden om F11 i tangenttabellen och fråga 6 ändras om helskärm får en annan tangent.
