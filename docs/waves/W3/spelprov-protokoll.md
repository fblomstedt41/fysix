# Spelprov W3: duell och första bot

Två personer vid samma dator, eller du ensam mot boten. Ungefär 20 minuter. **Allt här är frivilligt.** Bygget fortsätter oavsett, och det du inte svarar på står kvar som obekräftat tills du säger något. Svara i chatten när och om du vill, till exempel "1 ja båda, 2 okej, T1 alla syntes", eller skriv i `docs/waves/W3/spelprov-anteckningar.md`.

**W2 i samma omgång?** W2:s provflygning (`docs/waves/W2/spelprov-protokoll.md`, fem minuter) är fortfarande obesvarad och kan göras först. Den gäller som den står, med en skillnad: spelet startar nu i en huvudmeny. Välj **Flyglabb** (pil ned, Enter). Esc i flyglabbet sparar flygningen och går tillbaka till menyn i stället för att avsluta.

**Bestämt i förväg.**

- Spelar två personer och svarar båda "ja" på fråga 1, är planens fråga för W3 besvarad med ja. Spelar du ensam är ditt svar ett underlag, och planens fråga om två personer står kvar som obekräftad.
- "Bra" eller "okej" på fråga 2 tar ljuden som de är. "Stör" blir förslag på ändrade ljud.
- "Ja" på T1, T2 och T3 avslutar vågens tekniska prov. Andra svar blir rättelser.
- Inget svar stoppar bygget.

## 1. Starta och styr

Kör i katalogen `fysix2`, med skärmen tänd och ljudet på: `./gradlew run`. Anslut handkontrollen först, om du har en.

Spelet öppnar huvudmenyn: Spela, Flyglabb, Editor (går inte att välja än), Inställningar, Avsluta. Menyerna styrs med pilarna, Enter och Esc. Programmet avslutas med **Avsluta** (pil upp från Spela, Enter); Esc i huvudmenyn gör ingenting.

| | Spelare 1 | Spelare 2 |
|---|---|---|
| Svänger | vänster och höger pil | A och D |
| Gasar | upp-pil | W |
| Vänder nosen mot färden, så att gasen bromsar | ned-pil | S |
| Skjuter | punkt | vänster Shift |
| Efterbrännare, en kort stöt | komma | Q |
| Zoomar ut helt medan den hålls; zoomar in och ut | M; L och K | E; 2 och 1 |
| Pausar | Esc | Esc |

Spelare 1 är grön, spelare 2 gul med en prick i mitten. Var och en har sin text i ett hörn: skrov, sköld, energi, bränsle, fart och liv. Bilden delas i två när ni är långt isär och går ihop när ni närmar er. Ett förstört skepp kommer tillbaka efter 2 s och blinkar medan det är skyddat. Bränslet går bara åt till efterbrännaren i den här vågen.

**Släpp skjuttangenten när matchen tar slut.** Skjuttangenten väljer också i menyerna, så ett nytt tryck när resultatet visas hoppar förbi det.

## 2. Tangentbordet och textstorleken (3 min)

1. **T1 Tangenttestaren.** Inställningar (pil ned två gånger, Enter), sedan Tangenttestare (pil upp tre gånger, Enter). Spelare 1 håller upp-pil, vänster pil och punkt; spelare 2 samtidigt W, A och vänster Shift. Står alla sex på raden "Nere just nu"? Släpp, och prova upp-pil, höger pil och punkt med W, D och vänster Shift. Lägg sist till komma och Q. Är du ensam: använd båda händerna. Esc tillbaka.
2. **T3 Textstorleken.** Gå ned till Textstorlek och tryck höger två gånger, till 150 %. Blir texten större? Ställ tillbaka till 100 % med vänster. Esc till huvudmenyn; inställningarna sparas då.

## 3. Tio matcher (15 min)

**Två personer:** Enter på Spela, pil upp en gång (till Starta), Enter. Det ger banan Tvillingarna, reglerna Modern, en match i taget, och er båda som människor med tre liv.

**Ensam:** Enter på Spela, pil ned till Spelare 2 (sju steg), höger så att det står "bot", gå ned till Starta, Enter. Du är spelare 1.

- **Efter varje match:** Enter. Hamnar ni i huvudmenyn: Enter, pil upp, Enter startar nästa. Efter oavgjort startar Enter nästa match direkt.
- **Banorna:** match 1–4 Tvillingarna, 5–7 Månringen, 8–10 Grottan. Byt i Duell: pil ned en gång till Bana, höger, pil upp två gånger till Starta, Enter. I Grottan drar gravitationen rakt nedåt.
- **Lyssna** efter motorn, skotten, träffar på sköld och på skrov, väggar, krockar mellan skeppen, explosionen, landningen (Grottans golv), återkomsten och två varningar: skrov under 30, och bränsle under 20 (efterbrännaren nio gånger i samma liv). Volymen ställs under Inställningar. Musik finns inte än.
- Drar en match ut så länge att det blir tråkigt: Esc, Avbryt matchen, och säg det i svaret.
- **Efter den tionde:** svara på fråga 1 innan ni bestämmer er för en elfte.

## 4. Handkontrollen (3 min, om du har en)

**T2.** Enter på Spela. Ställ Spelare 1 på "ingen" (gå till raden, vänster), Spelare 2 på "bot" och Spelare 3 på "människa" (höger). Spelare 3 är handkontroll 1. Gå ned till Starta, Enter.

Vänster spak pekar ut riktningen: skeppet vänder nosen dit när spaken förs minst halvvägs ut. Höger avtryckare är gas, utan steg. A (eller R1) skjuter, B (eller L1) är efterbrännaren, Y zoomar ut helt medan den hålls, Start eller Back pausar. I menyerna flyttar spaken och A väljer.

Prova lite och mycket gas, peka åt olika håll, skjut, efterbrännaren och paus. Har du en minut till: Esc, Avbryt matchen. Under Inställningar, Enter på "Styrning, spelare 3", pil ned till "Styrsätt med handkontroll" och höger till "sväng". Esc två gånger, och starta som förut; uppställningen ligger kvar. Nu svänger spakens sidled skeppet. Ställ gärna tillbaka till "peka dit" efteråt.

## 5. Frågor

1. **Den avgörande.** Efter tio matcher: ville ni spela en elfte? (ja, båda / en av oss / nej). Ensam: ville du?
2. Hur låter det? (bra / okej / stör: säg vilket ljud)
3. Hade varje händelse ett eget ljud som gick att känna igen, och följde motorns ljud gasen? (ja / nej: säg vilka som lät lika, saknades eller inte följde)
4. Såg ni vem som var vem och vad som hände: färgerna och pricken, skotten, texten i hörnen, när bilden delades och gick ihop? (ja / delvis: säg vad / nej)
5. Kändes matcherna rättvisa: banorna, startplatserna och, om du mötte den, boten? (ja / boten för lätt / boten för svår / annat: säg vad)
6. Vad saknade ni mest, eller störde er mest på? (en mening räcker)

De tekniska proven:

- **T1.** Syntes alla tangenter ni höll i tangenttestaren? (ja, alla / nej: säg vilka ni höll och vilka som saknades)
- **T2.** Vilken handkontroll (märke, med sladd eller trådlös), och fungerade den: menyerna, gasen utan steg, peka dit, skjut, efterbrännaren, paus? Prövade du "sväng"? (ja / delvis: säg vad / syntes inte alls / har ingen handkontroll)
- **T3.** Blev texten större vid 150 %, och gick den att läsa? (ja / nej)

## 6. Sex besked som du kan ge när som helst

De här behöver ingen match. Tills du svarar gäller det som står som byggt. W2:s besked A–C och frågan om "bygg klart allt" står kvar i `docs/waves/W2/grindrapport.md`.

- **A. Menytangenterna.** Pilarna, Enter, mellanslag och Esc styr alltid menyerna och går inte att ändra, så att ingen inställning kan stänga ute en spelare. Varje spelares egna tangenter når menyerna också. Kravet säger att alla tangenter ska gå att ändra. Är det okej? (ja / nej: de ska gå att ändra)
- **B. Menyerna och texten i hörnen** är ritade som text med flyglabbets typsnitt, inte med det verktyg för fönster och knappar (scene2d) som planen sade. Verktyget kommer med editorn i W5. Är det okej? (ja / nej)
- **C. Fria föremål** stoppar skott men knuffas inte av dem förrän i W4. Duellbanorna har inga fria föremål, så det syns inte i spelet. Är det okej? (ja / nej)
- **D. Bromsen** (välj "broms" under skepp och utrustning, i stället för efterbrännare) tar inget bränsle. Kravet säger inget om bränsle. Är det okej? (ja / nej: den ska dra bränsle)
- **E. Utan automatisk zoom**, med reglerna Klassisk eller om zoomen är avstängd, är skalan fast: 600 e från mitten till överkanten. Är det okej? (ja / nej: närmare / längre ut)
- **F. Spelarnas färger och märken.** Spelare 1 grön utan märke, 2 gul med en prick, 3 vit med ett tvärstreck, 4 orange med en svans: fyra av spelets åtta färger. Är det okej? (ja / nej: säg vad)

---

*Du som spelar behöver inte läsa längre än hit. Här står inga svar och ingen underskrift: de är dina, och förs in ordagrant först när du har gett dem.*

## 7. Spårbarhet

"Test" betyder att kravet står som klart på tester och att svaret är ett intryck utöver det. "Pågår" betyder att kravet inte är klart.

| Fråga | Krav | Läge |
|---|---|---|
| 1 | Planens fråga för W3: två personer spelar tio matcher; vill de spela en elfte? | Väntar på en människa |
| 1 | FX_R01.04 (flera spelare vid samma dator); ensam: FX_R12.13 (en enkel bot i Duell) | Test |
| 2 | Planens fråga för W3: hur låter det? | Väntar på en människa |
| 2 | FX_R15.01 (motorn), FX_R15.03 (sidled och avstånd), FX_R15.07 (volymer), FX_R15.08 (32 ljud med förtur) | Test |
| 3 | FX_R15.02 (eget ljud per händelse; plock, tankning, målsökning och fler explosionsstorlekar återstår) | Pågår |
| 3 | FX_R15.01 (motorn följer gasen) | Test |
| 4 | FX_R14.19 (färg och form) | Pågår sedan W1 |
| 4 | FX_R08.12 (gemensam kamera, delad skärm), FX_R16.01 (HUD), FX_R08.10 (ring med pil), FX_R08.11 (zooma ut helt) | Test |
| 5 | FX_R12.01, FX_R12.10, FX_R12.13 (boten) | Test |
| 5 | FX_R07.14 (startpunkter) | Pågår |
| 6 | Öppen. Fångar också menyerna och resultatet: FX_R16.04, FX_R13.02 (pågår); FX_R16.05, FX_R13.03 (test) | – |
| T1 | Planens tekniska prov: vilka tangenter två spelare kan hålla samtidigt. FX_R02.06 (två på ett tangentbord) | Pågår |
| T1 | FX_R16.14 (tangenttestaren) | Test |
| T2 | Planens tekniska prov: handkontroll på den här datorn. FX_R02.04 (steglös gas, sväng eller peka dit), FX_R02.06 (handkontroller); `docs/adr/0033` | Pågår; "W3 (människa)" i `omfang.md` |
| T3 | FX_R16.15 (textstorlek) | Pågår; "W3 (människa)" i `omfang.md` |
| A | FX_R02.05; `docs/adr/0029` | Pågår |
| B | Planens leverans för `client-gdx` (menyer och HUD med scene2d); FX_R16.04; `docs/adr/0033` | Avvikelse från planen |
| C | FX_R04.20; FX_R01.03 (W4); `docs/adr/0023` | Pågår |
| D | FX_R06.04.10; `docs/adr/0025` | Test; preciserat av byggaren |
| E | FX_R09.14 (fast skala i Klassisk), FX_R08.11 (zoomen kan stängas av); `docs/adr/0031` | Test; talet 600 e är byggarens |
| F | FX_R14.19; `docs/adr/0031` | Pågår |

Så läses svaren:

- Planens fråga 1 är bekräftad bara om två personer har spelat och båda svarat "ja". "En av oss", "nej", svar från en ensam spelare och uteblivet svar betyder obekräftat.
- Planens ljudfråga är bekräftad vid "bra" eller "okej" på fråga 2. "Ja" på fråga 3 täcker de händelser som finns i W3, inte de som återstår i FX_R15.02.
- T2 räcker för FX_R02.04 bara om båda styrsätten är prövade; svaret ska säga om "sväng" prövades. För FX_R02.06 täcker T2 det antal handkontroller som faktiskt prövats; fyra samtidigt prövas inte här. Utan handkontroll står FX_R02.04 och FX_R02.06 kvar som pågående.
- Besked C kan inte ses i spelet. Ett "ja" ges utan egen kontroll och ska föras in så (`docs/adr/0009`). D, E och F kan ses: D med broms vald, E med reglerna Klassisk, F i varje match (spelare 3 och 4 bara med fler spelare).
- De 17 krav som är större än vågen (`omfang.md`) har ingen fråga här, som i W2.
- Ett allmänt "ja" eller "bygg vidare" täcker inte frågorna.

## 8. Det byggaren inte kan avgöra

- Om duellen är rolig nog för en elfte match.
- Hur ljuden låter, var för sig och tillsammans, och om de går att skilja åt.
- Om handkontrollen alls hittas på den här datorn, och om knapparna sitter där koden tror (`GdxGamepads.java` antar SDL:s ordning för en standardkontroll).
- Vilka tangenter tangentbordet klarar samtidigt.
- Om man ser vem som är vem när skeppen är små, och om delningen av bilden stör.
- Om boten och banorna känns rättvisa.

Den som skrev det här protokollet har läst koden och kört spelets logik utan fönster (avsnitt 9), men har inte startat programmet, inte sett skärmen och inte hört något. Enligt `README.md` har fönstret stått i huvudmenyn i knappt 30 sekunder utan fel; ingen match har spelats i fönstret.

## 9. Till byggaren: vad som är kontrollerat, och fynd

Kontrollerat 2026-11-30 mot commit `dc3eca1`. Koden är densamma som i `6509662`; `dc3eca1` lägger bara till referensbilder och `bilder.md`. Inget i repot är ändrat av mig utom att den här filen är ny. (`docs/waves/W3/bilder.md` var ändrad av någon annan när jag började; ändringen committades i `dc3eca1`.)

**`./gradlew quick`** i en ren klon av `dc3eca1` i en egen katalog: BUILD SUCCESSFUL. I arbetskatalogen föll först `:client-gdx:test` (`EOFException`) och `:lab:test` (`NoSuchFileException` för `in-progress-results-generic.bin`), medan andra Gradle-körningar använde samma byggkatalog; se N6.

**Kört**, med ett eget testprogram mot `GameSession` och de medföljande filerna, i klonen och inte i repot. 60 bildrutor per sekund; tangenterna rapporteras med de namn fönsterprogrammet ger dem.

| Påstående i protokollet | Utfall |
|---|---|
| Huvudmenyn; Avsluta med pil upp; Esc gör inget | "Fysix 2": Spela, Flyglabb, Editor ("kommer senare", går inte att välja), Inställningar, Avsluta. Esc: oförändrat. Pil upp från Spela: Avsluta; Enter avslutar. Flyglabb och Enter begär labbet |
| Två personer: Spela, pil upp, Enter | Duell med Tvillingarna, Modern, en match, spelare 1 och 2 människa, 3 liv, jagare med efterbrännare. Pil upp från översta raden: Starta. Enter: matchen, med två rutor |
| Tangenterna för spelare 1 och 2 | Upp-pil och W i 1,5 s: båda 300 e/s. Punkt och vänster Shift i 1 s: energin 100 → 96 för båda. Komma och Q: bränslet 100 → 90, farten 301 → 487. Vänster pil och A i 0,5 s: båda svänger 140° åt vänster |
| Esc pausar; Fortsätt; Avbryt matchen | "Paus" med Fortsätt och Avbryt matchen. Inget rör sig på 2 s. Esc fortsätter. Avbryt matchen leder till huvudmenyn, och uppställningen ligger kvar |
| Ensam: Spelare 2 efter sju steg, höger ger "bot"; Starta efter fem steg till | Ja |
| Efter varje match | Vinst i en enstaka match: bara "Till menyn". Enter, Enter, pil upp, Enter: ny match. Oavgjort: "Nästa match" först |
| Byta bana: pil ned, höger, pil upp två gånger | Bana Grottan, sedan Starta; matchen startar. Banorna: Tvillingarna, Grottan, Månringen. Regler: Modern, Klassisk. Serie: en match, först till 2, 3, 5 |
| Hur lång en match är | Spelare 1 stilla mot boten: Tvillingarna 66 s, Månringen 57 s, Grottan inte slut efter 600 s (B1). Två spelande människor: inte prövat; kvarten för tio matcher är en uppskattning |
| Ljuden | En match mot boten i Tvillingarna gav motor, skott, sköldträff, skrovträff, explosion, återkomst och varning för lågt skrov; Grottan gav också kontakt och landning; menyerna sina ljud. Krock mellan skepp och varning för lite bränsle kom inte upp i de här körningarna |
| Släpp skjuttangenten | Ett tryck på punkt när resultatet visas: huvudmenyn direkt (N1) |
| Inställningar: pil ned två gånger; Tangenttestare: pil upp tre gånger | Ja. Med åtta tangenter nere: "Nere just nu (8): Up  Left  .  W  A  L-Shift  ,  Q". Esc: tillbaka till Inställningar |
| Textstorlek | Elva steg ned. Höger två gånger: 150 %; vänster två gånger: 100 %. Esc ur Inställningar sparar inställningarna en gång |
| Handkontroll 1 som spelare 3 | Spelare 1 vänster: "ingen"; Spelare 3 höger: "människa". Spaken upp och halv gas i 1 s: nosen 90°, 96 e/s. Spaken höger och full gas i 1 s: nosen 0°, 211 e/s. A: skott. B: bränslet 100 → 90. Start/Back: Paus; igen: fortsätter. I pausen: spaken ned väljer Avbryt matchen, A går till huvudmenyn |
| Styrsätt | Styrning spelare 3: Enhet "handkontroll 1", Styrsätt "peka dit", höger ger "sväng", vänster tillbaka. Styrning spelare 1 visar Left, Right, Up, Down, `.`, `,`, M, L, K |
| Klassisk i Grottan | Två stilla spelare faller till det dödliga golvet på 3,5 s, båda samtidigt, tre gånger: "Oavgjort" efter 14 s (N3) |

**Läst, inte kört:** `desktop/.../Game.java` (tangenterna går till `InputMapper` med libGDX namn; när labbet lämnas töms trycken, så Esc når inte menyn), `LabMode.java` och `LabSession.close` (Esc i labbet sparar flygningen och går till menyn), `DesktopLauncher.java` (fönster 1 280 × 720), `GdxGamepads.java` (knapparna), `Abilities.java` rad 36–41 (bara efterbrännaren tar bränsle, 10 per stöt), `assets/data/settings.json` (förvalen), duellbanorna (inga fria föremål), `build/soak/rapport.md`. `~/.fysix2/settings.json` finns inte på den här datorn i dag, så spelet startar med förvalen.

**Antaget:** att punkt och komma heter `.` och `,` också med svensk tangentbordslayout. libGDX namnger tangenterna efter deras plats, och på svensk layout ligger punkt och komma på samma plats som på amerikansk.

Inga hinder. Fynd:

| Nr | Allvar | Vad | Var | Varför det spelar roll |
|---|---|---|---|---|
| B1 | **Brist** | Boten avslutar inte en match i Grottan mot ett skepp som har landat och står still. Efter 600 s hade spelare 1 två liv kvar; ljudanropen visar 102 skott, 42 sköldträffar och 14 skrovträffar. Boten svävar nära, 80–120 e ovanför. I Tvillingarna tog samma sak 66 s och i Månringen 57 s. Modern har ingen tidsgräns | Körningen ovan; `assets/levels/grottan.json`; `assets/data/rules/modern.json` (`timeLimit` 0). Långkörningen: Grottan, Modern, två botar: 49 av 56 oavgjorda (`build/soak/rapport.md`, läst) | En ensam spelare kan få en match som inte tar slut av sig själv, och svaret på fråga 5 kan bero mest på Grottan. Planens bevis "utan låsta lägen" prövar bara bot mot bot. Förslag: `telemetrianalytiker` tittar på Grottan, och en labbscen med ett landat skepp mot boten där. Protokollet säger hur en match avbryts |
| B2 | **Brist** | Ingen match har körts i fönstret. Enligt README stod programmet i huvudmenyn knappt 30 s. Ljudet har aldrig spelats genom `GdxAudio`, handkontrollbiblioteket har inte läst någon kontroll, och rutornas egna ritkedjor har bara körts i ritprovet | `README.md` rad 33 | Går en match inte att spela i fönstret är det beställaren som upptäcker det. Förslag: starta en match bot mot bot i fönstret (Spelare 1 och 2 "bot") i en minut och läs loggen, som inför W1 och W2 |
| N1 | Notering | Skjuttangenten väljer i menyerna (`docs/adr/0029`). Ett nytt tryck på punkt, vänster Shift eller A när resultatet visas väljer första raden direkt | `InputMapper.menuAlias`; `GameFlow.frame` | Den som skjuter i slutet ser kanske aldrig resultatet. Protokollet säger "släpp skjuttangenten" |
| N2 | Notering | Efter oavgjort i en enstaka match står "Nästa match" först; efter vinst bara "Till menyn" | `GameFlow.rows`, resultatet | Protokollet tar höjd för båda |
| N3 | Notering | Med Klassisk i Grottan faller ett skepp som inte gasar till det dödliga golvet på 3,5 s, efter att skyddet på 2 s har tagit slut | Körningen ovan | Protokollet spelar Modern. Den som provar Klassisk i Grottan behöver gasa direkt |
| N4 | Notering | Gasen tar inget bränsle i W3, bara efterbrännaren. Varningen för lite bränsle kommer först vid nionde stöten i samma liv | `Abilities.java` rad 36–41; FX_R03.15 (W5) | Den som ser "Bränsle 100" stå still kan tro att det är fel. Protokollet säger det |
| N5 | Notering | W2:s protokoll säger att `./gradlew run` öppnar flyglabbet och att Esc avslutar. Nu öppnar det huvudmenyn, och Esc i labbet går tillbaka dit | `docs/waves/W2/spelprov-protokoll.md` rad 9 och 22; `Game.java`, `LabMode.java` | Protokollet för W3 säger hur W2 nås |
| N6 | Notering | `./gradlew quick` i arbetskatalogen föll när andra Gradle-körningar samtidigt skrev till samma byggkatalog; i en ren klon gick det igenom | `:client-gdx:test`, `:lab:test` | Commit-kroken kan falla av samma skäl när flera agenter bygger samtidigt |
| N7 | Notering | Långkörningen visar vinster per startplats 136, 333, 96 och 49, och 386 oavgjorda av 1 000. Rapporten skrevs 00:49, två minuter före commit `df82e12`; jag har inte kört om den. Inga frågor från `telemetrianalytiker` eller `flyglabb-domare` finns i `docs/waves/W3/` än | `build/soak/rapport.md` | Hör till `telemetrianalytiker`. Fråga 5 frågar om startplatserna; kommer det fler frågor kan de läggas till |

## 10. Svar

*Inget svar är infört.* Svaren förs in ordagrant i W3:s grindrapport, avsnittet "Beställarens svar", enligt `docs/adr/0009`: med frågan och svaret ordagrant, datum och var de gavs. Inget förs in utöver vad svaret täcker, och obekräftade punkter skrivs som obekräftade. Där beställaren godtar något han inte har sett (besked C) står "utan egen kontroll". Beställaren får veta att svaret är infört och var.
