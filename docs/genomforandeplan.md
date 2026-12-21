# Genomförandeplan för nya Fysix

Version 1, 2026-11-28. Gäller tillsammans med `docs/krav/kravspecifikation.md` version 0.2.

## Sammanfattning

Spelet byggs i elva vågor, W0–W10. Varje våg lämnar något som går att spela och avslutas med en grind. W0–W9 ger det kompletta spelet: spela ensam och flera vid samma dator, mot botar och i lag, bygga banor och uppdrag och spela dem, med menyer, poäng, ljud och effekter. W10 lägger till nätverk.

Tre regler bär planen:

1. **Inget är klart utan bevis.** Ett krav får bara märkas klart om ett test åberopar det eller en människa har kontrollerat det och skrivit under. Bygget fallerar annars. Det som byggaren själv har kört men som väntar på underskrift står som pågår.
2. **Varje commit är testad.** En krok kör formatkontroll, snabba tester, arkitekturregler och kravkontroll före varje commit, mot exakt det innehåll som committas.
3. **Det som inte går att mäta avgörs av en människa, och det sägs öppet.** Om spelet är roligt, hur det låter och hur styrningen känns kan inget test avgöra. Varje våg har därför en mänsklig kontroll som beställaren gör och skriver under.

W0 är byggd, granskad och godkänd av beställaren i chatten 2026-11-28; taggen `wave-0` är inte satt. W1 är provflugen av beställaren och grinden passerad 2026-11-28 på beställarens besked "bygg klart allt, detta funkar bra!". W2 till W8 är byggda och granskade och väntar på beställarens spelprov. Läget står i grindrapporterna under `docs/waves/`.

## 1. Mål och avgränsning

**Komplett spel** betyder att allt i W0–W9 är klart: 382 av specifikationens 408 krav. De återstående 26 hör till nätverksvågen eller är märkta "Senare". Sedan 2026-12-11 ligger åtta av de 382, kraven med prioritet Kan som W8 inte byggde, i en egen våg W9b mellan W9 och W10 (`docs/adr/0107`).

**W1 avgör om idén håller.** Ingen av förebilderna bygger på gravitation runt kroppar, och spelanalysen fann att XPilots mest spelade kartor stängde av gravitationen. Om det inte är roligt att flyga runt en planet och en måne i W1 ska planen tänkas om innan mer byggs. Därför är W0 liten och W1 tidsbegränsad.

**Tre punkter där ett mindre spel är färdigt**, om arbetet behöver stanna:

| Efter | Vad som finns |
|---|---|
| W3 | Duell för två till fyra vid samma dator, med en enkel bot |
| W5 | Dessutom editor, lopp och egna banor |
| W9 | Det kompletta spelet |

## 2. Arbetssätt

### En skiva i taget

Arbetet görs i skivor: en liten, sammanhängande ökning av funktion som går att visa med ett test. En skiva är en commit eller några få.

1. **Välj krav.** Ta ett eller några krav ur vågen i `docs/krav/krav.yaml`. Sätt status till pågår.
2. **Skriv testet först.** Testet märks med `@Krav("FX_R…")` och ska fallera innan funktionen finns.
3. **Bygg det minsta som får testet att gå igenom.** Logik i rena moduler, libGDX bara i `client-gdx`.
4. **Kör `./gradlew quick`.** Rätta tills det är grönt.
5. **Uppdatera dokumenten i samma commit:** beslutsnotering om ett gränssnitt eller format ändrats, modulens beskrivning om ansvaret ändrats, `./gradlew kravGenerate` om krav eller tester ändrats.
6. **Sätt kravet till klart** när hela kravet är visat, inte bara en del.
7. **Committa** med meddelande enligt `typ(modul): sammanfattning` och raden `Krav:`.

### Klar per commit

- `./gradlew quick` är grön, körd av kroken mot det som committas.
- Nytt beteende har ett test märkt med sitt krav. Ett test märks bara med krav som det visar en del av.
- Ändrat gränssnitt mellan moduler eller ändrat filformat har en beslutsnotering i samma commit; kroken kräver det för filer i `api`-paket.
- Ändrat filformat har versionsbyte och en exempelfil i den gamla versionen.
- Referensfiler (bilder, tillståndssummor, ljudanrop) ändras i en egen commit av typen `golden`, efter granskning.
- Inga oanvända beroenden, ingen kod "för senare".

### Våggrinden

En våg är klar när grinden är passerad. Färdigheten `/vaggrind W<N>` kör den:

1. Hela sviten grön: `./gradlew check`, och från respektive våg även `labb`, `soak` och `perf`.
2. Kravmatrisen: varje krav med prioritet Ska i vågen har status klar.
3. Granskningsagenternas rapporter utan öppna hinder.
4. Den mänskliga kontrollen gjord och underskriven av beställaren i grindrapporten, med en rad per krav som vilar på den.
5. README:s avsnitt "Det här fungerar" uppdaterat, och taggen `wave-<N>` satt.

### Granskningsagenterna

Sju agenter i `.claude/agents/` bedömer det som bygget inte kan avgöra. De läser utan att ändra och skriver bara rapporter under `docs/waves/W<N>/`.

| Agent | Bedömer | Anropas |
|---|---|---|
| `flyglabb-domare` | Om fysiken gör det spelet behöver: kör labbscener och jämför mätvärden med kapitel 21; letar motsägelser som ingen skrivit test för | Ändring i simulering eller värden; grind från W1 |
| `bildgranskare` | Om de renderade bilderna visar det de ska; godkänner eller avslår nya referensbilder | Ändrad referensbild; varje grind |
| `arkitekturvakt` | Gränssnitt som glidit från besluten, logik på fel ställe, hot mot determinismen | Ändrat gränssnitt eller bygge; varje grind |
| `kravrevisor` | Om testet verkligen visar kravet, och om dokumenten påstår mer än bevisen | Krav sätts till klart; varje grind |
| `telemetrianalytiker` | Obalans, låsta lägen och urartat spel i data från botmatcher; lämnar frågor till spelprovet | Grind från W3; ändrad bot eller vapen |
| `ban-och-uppdragskritiker` | Per medföljande bana och uppdrag: gravitationens roll, om det går att klara, om det kan låsa sig | Ändrad bana; grind från W5 |
| `spelprovsledare` | Förbereder spelprovet och gör anteckningarna till labbscener och kravändringar | Före och efter varje spelprov |

Agenterna ersätter inte tester. Det en agent hittar som går att kontrollera maskinellt ska bli ett test eller en byggregel.

### Beställarens roll

Beställaren gör den mänskliga kontrollen vid varje grind, enligt ett protokoll som `spelprovsledare` skrivit i förväg: vad som ska provas, hur länge, vilka frågor, och vad som räknas som godkänt. Anteckningarna skrivs i `docs/waves/W<N>/spelprov-anteckningar.md`. Utan underskrift är grinden inte passerad.

## 3. Kodstruktur

### Moduler

| Modul | libGDX | Innehåll | Beror på | Skapas |
|---|---|---|---|---|
| `format` | nej | Dataklasser, JSON, versionsbyte, kontroll, egenskapsschema | – | W0 |
| `sim` | nej | Fysik, vapen, regler, uppdragslogik, händelser | format | W0 |
| `testkit` | nej | Kravmärkning; från W1 egenskapstester, simuleringsrigg och labbkörare | rena moduler | W0 |
| `kravtool` | nej | Kravspårning: matris, tabeller, kontroll | – | W0 |
| `archtest` | nej | Arkitekturregler | rena moduler | W0 |
| `client-gdx` | ja | Ritsteg, shaders, scene2d-vyer, adaptrar för ljud och handkontroll | client-core, editor-core | W0 |
| `desktop` | ja | Start, paketering | client-gdx | W0 |
| `session` | nej | Matchslinga, indatakällor, repris, telemetri | sim, ai | W1 |
| `client-core` | nej | Kamera, partiklar, ritlista, ljudstyrning, tangentmappning, menyer och HUD som tillstånd | session | W1 |
| `ai` | nej | Botar: läser världen, lämnar reglage | sim | W3 |
| `editor-core` | nej | Dokument, kommandon med ångra, verktyg | format, sim | W5 |
| `net`, `server` | nej | Protokoll, transport, fristående värd | session | W10 |

**Så hålls gränserna:**

- Rena moduler har inte libGDX på klassvägen. En import kompilerar inte.
- `archtest` förbjuder klocka, `Math` (ska vara `StrictMath`), ofröad slump, osorterade samlingar, trådar och föränderligt statiskt tillstånd i `sim` och `format`, och förbjuder andra moduler att använda en spelmoduls `internal`-paket. Varje förbud har ett planterat fel som måste rapporteras med namn.
- Varje spelmodul har ett `api`-paket; allt annat i den är internt. Verktygs- och libGDX-moduler har ingen sådan uppdelning (`docs/adr/0007`).
- Varje modul måste ange sitt slag, ren eller libGDX, och vilka moduler den får bero på står i en tabell i rotbygget. Ett beroende utanför tabellen fallerar bygget.

### Gränssnitt och när de fryses

Ett fryst gränssnitt ändras bara med en beslutsnotering och nya referensfiler.

| Gränssnitt | Modul | Syfte | Fryses |
|---|---|---|---|
| `Simulation.step(TickInput, EventSink)`, `tick()`, `stateHash()`, `view()` | sim | Enda vägen in i och ut ur simuleringen | W1 |
| `TickInput`, `PlayerInput`, `Command` | sim | Reglage och inspelade kommandon | W1 |
| `SimEvent`, `EventSink` | sim | Händelser ut: ljud, effekter, statistik, uppdragstext, repris, nätverk | W1 (nya händelsetyper får läggas till) |
| `WorldView` | sim | Skrivskyddad vy för ritning, partiklar, kamera, botar, editor | W1 (nya frågor får läggas till) |
| `LevelCodec`, `Migration`, `Validator` | format | Läsa, föra över och kontrollera banor | W1 |
| `InputSource`, `ReplayHeader` | session | Människa, bot, repris och fjärrspelare lämnar reglage på samma sätt | W1 |
| `DrawList`, `RenderStage` | client-core, client-gdx | Vad som ska ritas, och ritkedjans steg | W2 |
| `InputMapper` | client-core | Tangenter och handkontroll till reglage, med kantdetektering | W3 |
| `AudioPort` | client-core | Spela, ändra och stoppa ljud | W3 |
| `Transport` | net | Skicka och ta emot | W10 |

### Standarder

| Område | Regel |
|---|---|
| Språk | Kod, kommentarer och commit-meddelanden på engelska. Krav och dokument på svenska. |
| Format | google-java-format genom Spotless; kontrolleras vid varje commit. |
| Varningar | `-Xlint:all -Werror` och Error Prone; en varning stoppar bygget. |
| Enheter | Längd i e, tid i sekunder, vinklar i radianer moturs från x-axeln, y uppåt (`docs/adr/0004`). |
| Data | JSON i camelCase med versionsnummer. Avstämningsvärden i datafiler, aldrig i koden. |
| Namn | Paket `net.force2dev.fysix2.<modul>`; publikt i `api`, övrigt i `internal`. |
| Commit | `typ(modul): sammanfattning`, högst 72 tecken, och raden `Krav:` med ID eller `inga`. |
| Grenar | `main` är alltid grön. Skivor på korta grenar `w<N>/<skiva>`, sammanfogade utan mellansteg. Tagg `wave-<N>` vid varje grind. |

## 4. Test och verifiering

### Lager

| Lager | Hur | Körs | Från |
|---|---|---|---|
| Enhetstester | JUnit, ett påstående per beteende, märkta med krav | varje commit | W0 |
| Egenskapstester | Många slumpade fall med frö; ett fel anger fröet som återskapar det | varje commit | W1 |
| Arkitekturregler | ArchUnit i `archtest`, med planterade fel | varje commit | W0 |
| Kravkontroll | `kravCheck`: klart krav utan test, okänt krav i test, inaktuella dokument | varje commit | W0 |
| Bildtester | Ritprovet renderar fasta scener i ett dolt fönster till PNG; jämförs mot referensbilder med tolerans | varje push, grind | W0 |
| Referenstillstånd | Korta inspelade matcher; tillståndssumman vid kontrollpunkter ska vara oförändrad och lika på macOS, Linux och Windows | varje commit | W1 |
| Fysiklabb | Uppställda scener med påståenden och mätvärden: slunga, ingen tunnling, bana i tio minuter, landning på måne (`./gradlew labb`) | korta varje commit, alla vid grind | W1 |
| Ritlistor | Det som ska ritas, som data: rätt lager och ordning utan grafikkort | varje commit | W2 |
| Menyflöde | Menyerna som tillståndsmaskin; en skriptad körning från start till avslut med skärmbilder | varje commit, grind | W3 |
| Ljud | Inspelade ljudanrop: ton följer gas, sidoläge, förtur vid fullt; kontroll av ljudfilerna | varje commit, grind | W3 |
| Botmatcher | Många matcher bot mot bot med mätdata per match (`./gradlew soak`) | grind, nattlig | W3 |
| Prestanda | Stressbana: stegtid i snitt och i sämsta hundradelen, minne per steg; gräns och varning vid försämring (`./gradlew perf`) | grind, nattlig | W4 |
| Editor | Spara och läs ger samma bana; slumpade kommandon och sedan ångra allt ger originalet | varje commit | W5 |
| Uppdrag | Ett test per utlösare, villkor och åtgärd; varje medföljande uppdrag spelat igenom av skript; kaoskörning som letar låsningar | commit, grind | W7 |

`quick` ska ta under 90 sekunder. Blir den längre flyttas tester till grindsviten med en tagg för långsamma tester; uppgiften för den läggs till när den först behövs.

### Hur varje område verifieras

| Område | Automatiskt | Kräver en människa |
|---|---|---|
| Fysik | Egenskapstester, labbscener, referenstillstånd, `flyglabb-domare` | – |
| Spelidé och spelglädje | Mått ur botmatcher: matchlängd, dödsorsaker, vinstchans per startplats, hur ofta slungan används | Om det är roligt |
| Bild | Ritlistor, referensbilder, `bildgranskare` | Om det ser bra ut i rörelse |
| Ljud | Inspelade ljudanrop, filkontroll | Hur det låter |
| Styrning | Svarstid och kantdetektering i test | Hur det känns; handkontroll |
| Menyer och poäng | Tillståndsmaskin, skriptad körning, bokföringstester | Läsbarhet |
| Botar, lag, lägen | Botmatcher i mängd, symmetritester, `telemetrianalytiker` | Om botarna känns rättvisa |
| Editor och uppdrag | Spara–läs, ångra, ett test per byggsten, genomspelade uppdrag, `ban-och-uppdragskritiker` | Om det går fort och lätt att bygga |

### Bildtester har ett villkor

Ritprovet öppnar ett dolt fönster, och det kräver en inloggad skrivbordssession med vaken skärm. En sovande skärm rapporterar ingen bildskärm och provet fallerar. På macOS väcker bygget skärmen, väntar tills den rapporterar vaken och håller den vaken medan provet körs (`-Pfysix.wakeDisplay=false` stänger av det). Referensbilder förs per plattform, eftersom grafikdrivare avrundar olika. Bildtest på Linux utan skärm är inte prövat.

## 5. Dokumentation som följer koden

| Dokument | Innehåll | Hålls aktuellt genom |
|---|---|---|
| `docs/krav/krav.yaml` | Alla krav: text, prioritet, våg, ursprung, status | Enda källan; ändras för hand |
| `docs/krav/kravspecifikation.md` | Kraven med förklarande text | Tabellerna genereras; bygget fallerar om de är inaktuella |
| `docs/krav/matris.md` | Krav → tester → status | Genereras; bygget fallerar om den är inaktuell |
| `docs/adr/` | Beslutsnoteringar: sammanhang, beslut, följder | Krävs i samma commit som ett ändrat gränssnitt eller format; `arkitekturvakt` kontrollerar |
| `docs/arkitektur/` | Moduler och gränssnitt | Uppdateras med koden; `arkitekturvakt` jämför |
| `docs/waves/W<N>/` | Omfång, agentrapporter, spelprov, grindrapport | Skrivs vid grinden |
| `README.md` | Hur man bygger och kör, och "Det här fungerar" | Uppdateras vid varje grind; `kravrevisor` jämför med bevisen |
| `CLAUDE.md` | Arbetsreglerna för den som bygger | Ändras när arbetssättet ändras |
| Javadoc | Varje publik typ och metod i `api`-paketen | Granskas av `arkitekturvakt` |

## 6. Vågorna

Antal krav per våg kommer ur `krav.yaml`. Vilka de är står i `docs/krav/matris.md`.

### W0 Grund (10 krav)

**Mål.** Ett repo där allt senare kan byggas med bevis: bygge, kontroller vid commit, kravspårning, agenter, och ett prov av ritkedjan.

**Leveranser.** Gradle-bygge med Java 21. Modulerna format, sim, testkit, kravtool, archtest, client-gdx, desktop. Kravregister och genererade dokument. Krokar. Sju agenter och färdigheten `/vaggrind`. Utkast till simuleringens gränssnitt. Ritkedjan värld → förvrängning → glöd → skärm med en provscen.

**Automatiskt bevis.** Ren klon klarar `check`. Planterade fel fångas: klart krav utan test eller underskrift, okänt krav i test, klocka, `Math`, ofröad slump, osorterade samlingar och trådar i simuleringen, libGDX i en ren modul, beroende mellan moduler utanför tabellen, commit-meddelande utan krav. Provbilderna matchar referensbilderna; förvrängning utan vågor ändrar inte bilden; gränssnittet ritas sist och oförvrängt.

**Mänsklig kontroll.** `./gradlew run` öppnar ett fönster med provscenen och en våg som breder ut sig. Beställaren skriver också under de sex krav i vågen som inget test kan visa.

### W1 Flyglabb A (55 krav)

**Mål.** Svara på frågan om det är roligt att flyga i ett gravitationsfält.

**Leveranser.**

- `sim`: fast tidssteg på 120 steg per sekund; gravitationsmodellen (ytgravitation, avtagande, räckvidd med mjuk avtoning); planeter och månar i fasta banor; väggar och fasta ytor med svept krocktest och utflyttning; ett skepp med skarp rotation och trög förflyttning; fria kroppar i bana; händelseström; tillståndssumma.
- `format`: banformat version 1 med kontroll och begripliga fel; startpunkter som kontrolleras.
- `session`: matchslinga, indatakällor, inspelning och uppspelning med kontrollsummor.
- `client-core`: enkel följekamera, motorstoft och stjärnbakgrund som partiklar, ritlista.
- `client-gdx`, `desktop`: världen ritad relativt kameran genom ritkedjan; fönster och helskärm; reglagepanel för avstämningsvärden, som går in i simuleringen som kommandon; mätvärden på skärmen.
- `lab`: fysiklabbets scener och rapport; uppgiften `./gradlew labb`. (Planen lade först labbköraren i `testkit`; se `docs/adr/0012`.)
- Loggning genom ett loggbibliotek.

**Gränssnitt som fryses.** Simuleringens steg och indata; banformatet och dess läsare; indatakälla och reprishuvud. Händelser, kommandon, vyns poster och matchslingan väntar till W4 respektive W3 (`docs/adr/0013`, `0014`).

**Automatiskt bevis.** Specifikationens tester 1, 2 och 4–9: inget föremål kvar i en vägg; ingen tunnling vid högsta fart; cirkelbana inom 5 % i tio minuter; startpunkt i vägg ger fel; krocksökning över rutgränser; passage bakom en måne i bana ökar farten och förbi en stillastående kropp gör den det inte; samma indata ger samma tillståndssumma oberoende av bildfrekvens; dragningen överstiger aldrig ytgravitationen. Tillståndssumman jämförs mellan tre operativsystem när en fjärr med automatiskt bygge finns.

**Tekniska prov.** Räkna det nya fartaket (FX_R04.15) i en labbscen innan något ritas. Mät stegtid med 200 kroppar.

**Mänsklig kontroll.** Flyg i tio minuter runt en planet och en måne utan mål. Fortsätter du självmant? Skruva på reglagen tills det känns rätt; värdena förs in i kapitel 21. **Beslut: fortsätt eller tänk om.**

**Risker.** Idén håller inte: därför tidsgräns och beslutspunkt. Egen krockkod mot kroppar i rörelse är den svåraste delen av simuleringen: egenskapstester och labbscener från första dagen.

### W2 Flyglabb B och Sandlåda (18 krav)

**Mål.** Kameran, hjälpmedlen och reglerna som gör gravitationen användbar.

**Leveranser.** Automatisk zoom med intressepunkter, glapp och mjuk övergång; riktningsring när skeppet är litet. Banprognos. Pilar för fart och gravitation. Landning på fasta ytor och på kroppar i rörelse; klämning. Mjukt fartak som inte bromsar slungan; slungbonus. Läget Sandlåda, där föremål ställs ut och explosioner utlöses som kommandon.

**Gränssnitt som fryses.** Inga; `DrawList` och `RenderStage` flyttades till W3-grinden (`docs/adr/0020`).

**Automatiskt bevis.** Zoomen byter inte riktning mer än en gång när skeppet ligger på en gräns. Ett skepp landat på en måne i tio minuter tar ingen skada och rör sig inte mot ytan. En passage förbi slungkroppen bromsas inte av fartaket. Slungbonusen ges högst en gång per passage. Ritlistans lager är rätt ordnade.

**Mänsklig kontroll.** Känns kameran bra nära planeten och i trånga gångar? Känns en slunga som en vinst?

### W3 Duell och första bot (59 krav)

**Mål.** Det första färdiga lilla spelet: två till fyra vid samma dator, eller en mot en enkel bot.

**Först.** Dela `World` och `LabSession` innan något nytt läggs till (`docs/adr/0020`). Avgör färger för spelare och lag, linjebredd per form, fylld polygon och ett lager som inte förvrängs, och frys sedan `DrawList` och `RenderStage` vid W3-grinden.

**Leveranser.**

- `sim`: kanon med skott som ärver fart och faller i gravitationen; sköld, skrov, energi; skada; återuppståndelse med osårbarhet; krockar mellan skepp; jämn gravitation för grottbanor; regeluppsättningar, med Modern och Klassisk; spelhastighet; statistik.
- `ai` (ny): en enkel bot som undviker väggar och planeter och skjuter.
- `client-core`: tangentmappning med kantdetektering; menyer, HUD och resultat som tillstånd; gemensam kamera och fast delad skärm; ljudstyrning med förtur.
- `client-gdx`: menyer och HUD med scene2d; ljudadapter med 48 källor; handkontroll.
- Ljud skapade ur parameterfiler; förteckning över material.
- Minst tre duellbanor, skrivna för hand i banformatet.

**Gränssnitt som fryses.** `InputMapper`, `AudioPort`, `DrawList` och `RenderStage`.

**Automatiskt bevis.** Sköldens omladdning vid simuleringens tidssteg. Träffar, skott och nedskjutningar bokförs på rätt spelare. Paus stoppar all speltid. Menyflödet från start till avslut. Inspelade ljudanrop: motorns ton följer gasen; vid fler än 32 ljud ger det minst viktiga plats. 1 000 botmatcher utan låsta lägen (`./gradlew soak`).

**Tekniska prov.** Handkontroll på den här datorn. Tangentbord med två spelare: vilka tangenter går att hålla samtidigt.

**Mänsklig kontroll.** Två personer spelar tio matcher. Vill de spela en elfte? Hur låter det?

### W4 Allt påverkar allt (30 krav)

**Mål.** Spelets särdrag: skott, splitter, motorstråle och tryckvågor flyttar saker, och explosioner syns i hela bilden.

**Leveranser.** De tre nivåerna av föremål med tak. Rörelsemängd från skott; rekyl; motorstråle som kraftkon; splitter; asteroider; bomb. Tryckvåg som händelse i simuleringen med knuff och skada, och som förvrängning i bilden med upp till åtta vågor. Explosioner skalade efter massa. Radar och kantpilar. Skärmskak. Reglage för alla effekter. Uppgiften `./gradlew perf`.

**Automatiskt bevis.** Rörelsemängden bevaras vid träff och krock. En kanonträff ändrar en Fighters fart med minst 2 e/s. Partiklar kan inte ändra simuleringens tillstånd. Ett steg tar i snitt högst 4 ms med 200 kroppar och 2 000 lätta föremål. Referensbilder med åtta vågor; gränssnittet är bildpunkt för bildpunkt lika med och utan förvrängning.

**Tekniska prov.** Två dagars prov av nätverket: två simuleringar som utbyter reglage, för att visa att gränssnitten räcker.

**Mänsklig kontroll.** Går striden att läsa under explosioner? Är spelet lika spelbart med alla effekter på noll?

### W5 Editor och lopp (50 krav)

**Mål.** Spelaren bygger egna banor, och spelet har ett läge för en ensam spelare.

**Leveranser.**

- `editor-core` (ny): dokument, kommandon med ångra i hundra steg, verktyg, kontroll, spegling.
- `client-gdx`: editorn med scene2d och VisUI: rita väggar, placera föremål, egenskapspanel genererad ur formatets schema, föremålslista med sökning, gravitationsfält och banor med tidsreglage, provkropp, tal vid markören, provspel på under två sekunder.
- `format`: fullt banformat med ett verkligt versionsbyte; alla fält har verkan.
- `sim`: plattor, tankning, bränsle, utrustning som väger, zoner, portar, läget Lopp, rekord.
- Profiler, sparfiler i hemkatalogen, svenska och engelska.
- Fem duellbanor, varav två grottbanor, och fem loppbanor; alla öppningsbara i editorn.

**Automatiskt bevis.** Spara och läs ger samma bana. Slumpade kommandon och sedan ångra allt ger originalet. Varje fält i formatet har en beskrivning i schemat. Alla medföljande banor klarar kontrollen. En bot klarar varje loppbana. En banfil i version 1 läses in rätt.

**Tekniska prov.** En egenskapspanel med ångra i scene2d, innan resten av editorn byggs.

**Mänsklig kontroll.** Bygg en spelbar bana på en kvart, utan hjälp.

### W6 Botar och Vågor (15 krav)

**Mål.** Motståndare som går att spela mot och som banbyggaren kan styra.

**Leveranser.** Botar med prioritetsordning (undvik krock, undvik skott, tanka, uppgift, patrullera) som använder banprognosen. Tre svårighetsgrader. Fiendetyperna drönare, jaktskepp, bombare, minläggare och kanontorn. Minor, plock, explosiva behållare, stjärnor. Beteenden som väljs i editorn; verktyg för vägar och grupper. Läget Vågor.

**Automatiskt bevis.** En svårare bot slår en lättare i mer än hälften av matcherna, i varje steg. Botar dör av planeter och väggar i högst en angiven andel av matcherna. En bot skjuter inte på ett skepp med osårbarhet.

**Mänsklig kontroll.** Känns botarna rättvisa? Går det att vinna mot den lätta och förlora mot den svåra?

### W7 Uppdrag och övning (80 krav)

**Mål.** Uppdrag byggda i formulär, och en väg in för nybörjaren.

**Leveranser.** Uppdragssystemet i `sim`: nio måltyper, 14 utlösare, 6 villkor och 17 åtgärder, räknare, flaggor, tidräknare, kontrollpunkter, betyg, kampanj. Åtgärder som ändrar gravitationen och utlöser tryckvågor. Regler för förlorade föremål; egenskaperna ankrad och återställs. Vajer och last, dörrar. Formulär i editorn, händelselogg i provspelet, provspel från kontrollpunkt. Meddelandetavla. Övningsuppdrag och en kampanj på tio uppdrag ur idélistan.

**Automatiskt bevis.** Ett test per måltyp, utlösare, villkor och åtgärd (de 46 delkraven). Varje medföljande uppdrag spelas igenom av ett skript. En kaoskörning som knuffar runt allt hittar inga låsta uppdrag.

**Mänsklig kontroll.** En nybörjare klarar övningsuppdraget utan hjälp. Bygg ett eget uppdrag med tre mål och två händelser.

**Risk.** Vågen är den största. Uppdragssystemet byggs först och editorns formulär sedan, så att systemet kan testas utan gränssnitt.

### W8 Lag, lägen och skepp (40 krav)

**Mål.** Bredden: fler sätt att spela, fler skepp, fler vapen.

**Leveranser.** Lägena Strid, Erövra flaggan, Samlarkamp, Boll och Håll zonen, med lag och botar. Flaggor, kristaller och bollar som föremål med massa. Skeppsklasserna Scout, Fighter, Bomber och Defender. Vapnen spridare, raket, målsökande missil och laser; förmågorna hopp och sköldstöt. Moderskepp i delar, med kameran som zoomar ut inför det. Lokal ranglista och turnering. Minst tre banor per lagläge.

**Automatiskt bevis.** På speglade banor ligger vinstchansen per lag inom 50 ± 5 %. Dueller mellan skeppsklasser ligger inom 35–65 %. Flaggregeln ur funktionsspecifikationen. Kameran ramar in ett moderskepp inom stridsavstånd.

**Mänsklig kontroll.** Fyra personer spelar varje läge.

### W9 Finslipning och paket (25 krav)

**Mål.** Känslan, och ett spel som går att lämna ifrån sig.

**Leveranser.** Glöd i två steg, ljus, stjärnstoft som dras av gravitation, bakgrundsnät som buktar, världsvåg, partiklar som virvlar. Musik i lager, gravitationston. Dekorlager. Tillgänglighet. Skugga av bästa varv. Utseenden att låsa upp. Paket med egen Java.

**Automatiskt bevis.** Bildtiden enligt FX_R19.01 på referensdatorn. Ljudfilerna klarar kontrollen. Paketet startar och når menyn i en skriptad körning.

**Mänsklig kontroll.** Ljud och känsla. Paketet går på en annan dator. Uppdraget "Flykten" ser ut och känns som tänkt.

### W9b De åtta Kan-kraven (8 krav)

Vågen lades till 2026-12-11 på beställarens svar "Build all eight in a wave of their own" (`docs/adr/0107`, svar 8 och 9). Den skulle byggas efter W9:s grind och före W10. **Avsnittet är byggarens förslag.** Den 2026-12-17 föreslog byggaren att bygga vågen medan W9:s grind väntar på spelprovet, på en egen gren från `w9`, och beställaren svarade "ja, bygg W9b" (`docs/adr/0111`). Därför byggs den före W9:s grind och före W10. Beställaren godtog avsnittet utan egen kontroll: svaret säger inte att beställaren har läst målet, leveranserna, bevisen och den mänskliga kontrollen nedan. Svaret avgör att vågen byggs som avsnittet står; detaljer som avsnittet lämnar öppna väljer byggaren i varje dels beslutsnotering, och beställaren kan ändra dem och den mänskliga kontrollen vid W9b:s grind.

**Mål.** De åtta krav med prioritet Kan som W8 lämnade obyggda, så att det kompletta spelet har dem innan nätverket kommer.

**Leveranser.**

1. Moderskepp för två: en spelare styr, en sköter vapnen (FX_R03.13).
2. Sidomotorer vars kraft inte går genom masscentrum och därför vrider skeppet (FX_R03.14).
3. Sköld i riktningar, fram, sidor och bak, som slås ut var för sig (FX_R06.11).
4. Ett läge där alla bara har laser och en träff förstör skeppet (FX_R06.12).
5. Maskhål: par som flyttar föremål med bibehållen hastighet, med egenskaperna par och radie, i banformatet och i editorn (FX_R07.03.15).
6. Förstörbar terräng: väggar som nöts bort av skott, explosioner och skepp (FX_R07.07).
7. En editor för skeppsformer och skeppsklasser (FX_R11.20).
8. Botar som på högsta svårighetsgraden slungar sig runt kroppar och skjuter krökta skott (FX_R12.05).

Sköld i riktningar, förstörbar terräng, maskhål och sidomotorer ändrar simuleringen. Det som W8:s grind fryser ändras bara med en ny version, migration och en exempelfil i den gamla versionen.

**Automatiskt bevis, per slag.**

- **Simuleringen** (leverans 2, 3, 5 och 6): tester i `sim` som visar varje beteende, bland dem att ett maskhål behåller farten och att en nött vägg nöts lika i två körningar; flyglabbets scener för de nya föremålen, bedömda av `flyglabb-domare`; referenssummor som rör sig förklaras exakt i beslutsnoteringen.
- **Formaten** (nya fält för maskhål, nötbara väggar, sköld per riktning och skeppsformer): versionsbyte med migration och exempelfil, och editorn läser och skriver fälten.
- **Läget med bara laser** (leverans 4): en regeluppsättning som spelas i ett matchtest där en träff förstör.
- **Moderskepp för två** (leverans 1): ett test där två spelares reglage styr samma moderskepp, den ena roder och motor, den andra vapnen, och där en inspelning spelas upp till samma läge.
- **Skeppseditorn** (leverans 7): tester i `editor-core` där en form och en klass byggs, sparas, läses och flygs, och där formatets kontroll avvisar en felaktig form med namn.
- **Botarna** (leverans 8): på högsta nivån slungar sig boten runt en kropp och träffar med krökta skott i en uppmätt serie botmatcher, med frö; lägre nivåer gör det inte.
- **Bilder**: provbilder av riktad sköld, nött terräng och maskhål, godkända av `bildgranskare`.

**Mänsklig kontroll.** Två personer flyger ett moderskepp tillsammans. En spelare provar sidomotorerna, den riktade skölden, maskhålen och den förstörbara terrängen i en duell, och läget med bara laser. En skeppsform byggs i skeppseditorn och flygs. En match spelas mot botarna på högsta nivån.

### Release 1.0

Release 1.0.0 är punkten där W0 till W9b stängs, inte var för sig utan av en gemensam releasegrind, `docs/release/1.0/grindrapport.md`, som ersätter underskrifterna för W0 och W2–W9b. Varje vågs grindrapport pekar dit. Releasen lämnas ut som ett paket för macOS på Apple silicon, `Fysix2-1.0.0-macos-arm64.zip` (`./gradlew :desktop:releaseZip`), med handbok, licenser och versionsanteckningar (`docs/release/1.0/`, `docs/adr/0136`). Taggen är `v1.0.0`; inga vågtaggar sätts i efterhand.

**Efter releasen**, på beställarens beslut 2026-12-21: W10 (nätverket) och versioner för Windows och Linux. Paketet signeras och notariseras först när det finns ett utvecklarkonto hos Apple.

### W10 Nätverk (22 krav)

**Mål.** Spel över nätverk med servern som ägare av simuleringen.

**Leveranser.** `net` och `server` (nya): protokoll med versionsnummer, UDP med en tillförlitlig kanal, reglage med löpnummer, världens läge begränsat till synfältet, utjämning i klienten, serversökning i lokalt nät, fristående server, banöverföring, chatt. Därefter förutsägelse av det egna skeppet. Fördröjningssimulator. Kodeken för `sim.api`:s poster namnger fälten och förlitar sig aldrig på deras ordning, och bär `ShipState.side` (`docs/adr/0112`).

**Automatiskt bevis.** Åtta botklienter fullföljer en match vid 150 ms, 2 % tappade paket och 20 ms variation. Klient med annan protokollversion nekas med besked.

**Mänsklig kontroll.** Åtta personer på två nät.

**Förberett från början.** Fast tidssteg och determinism (W1), kroppar i banor som räknas ur tiden (W1), partiklar som inte påverkar utgången (W1), indatakällor (W1), nätverksprovet (W4).

## 7. Risker

| Risk | Följd | Motåtgärd |
|---|---|---|
| Gravitation runt kroppar är inte roligt | Hela idén | W1 är liten, tidsbegränsad och slutar med ett beslut |
| Omfånget: 408 krav | Arbetet blir aldrig klart | Varje våg är spelbar; tre punkter där ett mindre spel är färdigt |
| Dokument som påstår mer än koden, som i gamla Fysix | Falsk trygghet | Kravkontrollen i bygget; `kravrevisor` vid varje grind |
| Referensfiler godkänns slentrianmässigt | Bildtester som inte visar något | Egen commit-typ; `bildgranskare` avgör; tester som inte behöver referens |
| Egen krockkod mot kroppar i rörelse | Fel som i gamla Fysix | Egenskapstester och labbscener från W1 |
| Olika resultat på olika datorer | Repriser och nätverk fungerar inte | `StrictMath` och arkitekturregler nu; tillståndssummor mellan operativsystem från W1 |
| Bildtest kräver vaken skärm | Kontrollen kan inte köras obevakad | Bygget väcker skärmen på macOS; bildtester ligger utanför `quick` |
| Editor i scene2d blir tungrodd | W5 drar ut | Prov av egenskapspanel med ångra först |
| Ljudet går inte att bedöma av den som bygger | Dåligt ljud upptäcks sent | Mänsklig kontroll redan i W3; ljud ur parameterfiler går fort att ändra |

## 8. Det som inte går att verifiera automatiskt

Sagt en gång, tydligt:

- **Om spelet är roligt.** Botmatcher visar obalans och låsta lägen, inte glädje.
- **Hur det låter.** Testerna visar att rätt ljud spelas med rätt ton och förtur. Den som bygger kan inte höra.
- **Hur styrningen känns.** Svarstiden går att mäta; känslan i handen gör det inte.
- **Hur det ser ut i rörelse.** `bildgranskare` ser stillbilder.
- **Om en nybörjare förstår.** Det kräver en nybörjare.

Varje sådan punkt har en mänsklig kontroll i den våg där den först spelar roll.

## 9. Ej prövat när planen skrivs

- Bildtest på Linux utan skärm, och automatiskt bygge på en fjärr (ingen fjärr finns).
- Handkontroller på den här datorn, och handkontrollsbiblioteket tillsammans med libGDX 1.14.
- Att scene2d med VisUI räcker för editorn.
- Bildtid på inbyggd grafik med full last. Ritkedjan ensam, med åtta vågor i 1920 × 1080 och en nästan tom scen, mättes i W0 till under 1 ms per bildruta på Apple M1.

Var och en provas i början av den våg som behöver den.
