# Granskning av kravspecifikationen ur fem roller

Granskad fil: `KRAVSPECIFIKATION.md` version 0.1. Datum: 2026-11-28.

## Sammanfattning

Specifikationen håller som helhet: spelidén är tydlig, arkitekturen är rätt tänkt, och varje önskemål går att spåra till krav. Granskningen hittade 55 fynd. Fyra av dem bör rättas innan något byggs:

1. **Det mjuka fartaket motverkar slungan.** Med startvärdena passerar ett skepp slungkroppen i cirka 560 e/s, över taket på 450. Bromsen som då slår till tar fart ur skeppet mitt i passagen, så man kommer ut långsammare än man kom in. Två av specifikationens egna krav säger emot varandra.
2. **Landning och krock mot kroppar som rör sig är inte beskrivet.** Planeter och månar går i banor, och ett uppdrag bygger på att landa på en komet, men inget krav säger hur ett skepp står kvar på en yta som rör sig.
3. **Omfånget är för stort för att prioriteringen ska betyda något.** 201 av 271 krav är "Ska", och 177 ska vara klara redan till och med M2. Gamla Fysix fick 2025 fler färdigförklarade funktioner i dokumenten än i koden.
4. **Nybörjaren och veteranen saknar var sin ingång.** Övningsuppdrag och sandlåda saknas eller kommer sent för den yngre spelaren; ett färdigt klassiskt läge med grottbanor saknas för den äldre.

Rollerna drar åt olika håll på tre punkter (hjälpmedel, effekter, omfång), och samma lösning räcker för alla tre: färdiga regeluppsättningar, "Modern" och "Klassisk", som slår på eller av hjälpen i ett svep.

Sist i dokumentet finns tolv föreslagna ändringar i prioritetsordning.

## Om granskningen

Jag skrev specifikationen själv, så det här är en egen granskning i fem roller och inte en oberoende läsning. Varje roll har läst mot det underlag som rollen bryr sig om: kodanalysen (`ANALYS.md`), spelanalysen (`reports/Turboraketti Gravity Force XPilot analys.md`) och funktionsspecifikationen från 2007. Siffror om antal krav är räknade med skript ur filen.

Allvar anges som **Hög** (rätta före M0), **Medel** (rätta före den milstolpe kravet hör till) eller **Låg** (förbättring).

---

## 1. Arkitekten

*Tittar på: håller delarna ihop, går det att bygga, var sitter riskerna.*

**Bedömning.** Grunden är sund. Simulering i ren Java med fast tidssteg, kroppar vars läge är en funktion av tiden, och tester som låser gamla Fysix fel är rätt beslut och svåra att lägga till i efterhand. Luckorna finns i gränserna mellan delarna och i några regler som inte är färdigtänkta.

**A1. Det mjuka fartaket motverkar slungan (Hög).** Slungkroppen i kapitel 21 har flykthastighet 500 e/s. Ett skepp som kommer in i 250 e/s är nere vid ytan uppe i ungefär 560 e/s, över taket på 450. Motståndet enligt FX_R04.15 bromsar då under själva passagen, och skeppet lämnar kroppen långsammare än det kom. Det strider mot FX_R04.13 och mot hela idén med slungan. *Förslag:* låt taket gälla fart utöver den som gravitationen själv ger på platsen (till exempel fart över den lokala flykthastigheten), eller stäng av motståndet inom en kropps räckvidd. Ange också vilka föremål taket gäller; skott föds i 450 plus skeppets fart och ligger över taket från början.

**A2. Kontakt med kroppar som rör sig saknas (Hög).** FX_R04.12 låter kroppar gå i banor, FX_R02.11 tillåter landning på fasta ytor, och uppdraget "Kometen" kräver landning på en rörlig kropp. Inget krav säger att krock och studs ska räknas mot ytans egen hastighet, eller att ett landat skepp följer med kroppen. Utan det knuffar månen till det landade skeppet varje steg. Det saknas också regler för vad som händer när en kropps bana går genom en vägg eller en annan kropp, och när ett föremål kläms mellan en kropp och en vägg. *Förslag:* nya krav för relativ hastighet vid kontakt, för "landat" som ett tillstånd där skeppet sitter fast på kroppen, och en kontroll i editorn av banor som korsar väggar.

**A3. Det saknas en händelseström mellan simulering och klient (Hög).** Ljud, effekter, kamerarörelser i uppdrag (FX_R08.13), uppdragsåtgärder som "spela ett ljud" och statistik måste alla få veta vad som hände i simuleringen. Specifikationen säger att simuleringen inte får känna till grafik och ljud (FX_R18.03) men inte hur klienten får reda på en explosion. Nätverket och reprisen behöver samma sak. *Förslag:* ett krav att simuleringen efter varje steg lämnar en lista av händelser (föremål skapat, träff, explosion, mål uppfyllt, text att visa), och att det är den enda vägen ut.

**A4. Determinismen är otydligt avgränsad (Medel).** FX_R04.03 säger "samma programversion" men inte om det gäller mellan olika datorer och operativsystem. Det avgör om en repris kan delas, och om FX_R17.09 fungerar: skott som räknas på både server och klient glider isär om räkningen inte är identisk, och inget krav säger hur klienten rättas. Dessutom får datafiler ändras under körning (FX_R18.07), vilket gör en inspelad match ogiltig. *Förslag:* säg uttryckligen att determinismen ska gälla mellan plattformar, lägg en kontrollsumma för datafilerna i repriser och rekord, och lägg till att servern kan rätta och ta bort klientens skott.

**A5. Slungbonusen går inte att bygga som den står (Medel).** FX_R04.14 talar om "närzon" och "svept vinkel" utan att bestämma dem. Som den står ger tio varv i bana tio gånger bonusen. *Förslag:* definiera närzonen i ytradier, sätt tak på vinkeln (180°), kräv en lägsta fart in, och ge bonusen högst en gång per passage.

**A6. Det är inte bestämt vad som händer när taket för föremål nås (Medel).** FX_R05.14 förbjuder att föremål i nivå A och B tas bort av prestandaskäl, men FX_R05.01 sätter tak på 200 och 2 000. Vad händer med skott nummer 2 001? *Förslag:* bestäm det: vapnet vägrar skjuta, eller det äldsta skottet dör i förtid.

**A7. Delad skärm gånger ritkedjan är dyrare än budgeten räknar med (Medel).** Varje ruta i en delad bild behöver sitt eget varv genom ritkedjan (värld, förvrängning, glöd). Fyra spelare ger fyra varv, och prestandamålet i FX_R19.01 gäller en vy. Rutor som delas och går ihop av sig själva (FX_R08.12) är dessutom ett eget, svårt delproblem. *Förslag:* fast delning först, den självdelande som "Bör" senare, och ett prestandamål per antal vyer.

**A8. Nätverkskraven har tre luckor (Medel).** Reglage "varje steg" (FX_R17.03) betyder 120 paket i sekunden per klient; 30–60 räcker. Målet för M6, åtta spelare på två olika nät, kräver att spelare bakom hemroutrar kan nå varandra, och inget krav behandlar det. Och förutsägelsen av det egna skeppet (FX_R17.06) kommer att slå fel varje gång en tryckvåg eller ett annat skepp knuffar, vilket spelet är byggt för att göra ofta. *Förslag:* sänk sändtakten, lägg till ett krav om anslutning över internet (öppnad port eller mellanserver), och håll förutsägelsen som "Bör" tills den är provad.

**A9. Mindre luckor (Låg).** Partiklarnas uppdateringstakt och var de räknas är inte sagt; de behöver kunna fråga simuleringen om fältet och väggarna. Positioner lagras med dubbel precision (FX_R04.04), men det står inte att ritningen ska räknas relativt kameran, vilket krävs för att det ska hjälpa. Axlar, vinklar och nollriktning är inte definierade.

## 2. Utvecklingsledaren

*Tittar på: går det att genomföra, i vilken ordning, vad kostar det, vad kan gå snett.*

**Bedömning.** Byggordningen är rätt i sak: flygkänslan först, motståndaren sedan, nätverket sist. Men lasten per milstolpe är ojämn, och specifikationen beskriver ett spel för ett litet lag i flera år utan att säga vad som är det minsta färdiga.

| Milstolpe | Krav som först ska vara uppfyllda | Varav "Ska" | Ackumulerat |
|---|---|---|---|
| M0 | 61 | 57 | 61 |
| M1 | 68 | 59 | 129 |
| M2 | 48 | 40 | 177 |
| M3 | 36 | 25 | 213 |
| M4 | 19 | 2 | 232 |
| M5 | 18 | 5 | 250 |
| M6 | 17 | 13 | 267 |

**D1. Prioriteringen skiljer inte ut något (Hög).** 201 av 271 krav är "Ska" (74 %). Kodanalysen visade att gamla Fysix hade 4 350 rader dokument mot 6 500 rader kod, med funktioner som beskrevs som klara utan att fungera, och funktionsspecifikationen från 2007 fick aldrig sin kravspecifikation. Risken att det upprepas är den största i projektet. *Förslag:* märk ut ett minsta färdigt spel (flyglabb, duell, en handfull banor) som en egen delmängd på högst 80 krav, och gör resten till "Bör" tills delmängden är spelbar.

**D2. M0 är för stor för att vara ett labb (Hög).** 61 krav, däribland ritkedja, automatisk zoom med alla regler, banprognos, kroppar i banor, reglagepanel och tio tester. Labbet ska svara på en fråga: är det roligt att flyga? *Förslag:* dela i M0a (ett skepp, en planet, en måne, väggar, enkel kamera, reglagepanel) och M0b (banor, zoomregler, ritkedja, prognos), och sätt en tidsgräns på M0a.

**D3. M1 och M3 är överlastade (Medel).** M1 har 68 krav, men målet "två personer vill spela en elfte match" behöver bara skepp, kanon, sköld, väggar och en planet. Motorstråle, rekyl, splitter, asteroider, delad kamera och förvrängning kan komma efter. M3 rymmer datorstyrda skepp, moderskepp, hela uppdragssystemet, formulären i editorn, kampanj, vajer, minor, plock, dörrar, torn och övningsuppdrag. *Förslag:* dela M3 i datorstyrda skepp med läget Vågor, och uppdrag med editor.

**D4. Banformatet behövs från första dagen men ligger i M2 (Medel).** FX_R07.01, FX_R11.14 och FX_R18.14 är satta till M2, men redan flyglabbet måste läsa en bana någonstans ifrån. *Förslag:* modulen format med versionsnummer i M0; editorn i M2.

**D5. Innehållet har ingen budget och ingen källa (Medel).** FX_R09.11 kräver 13 banor och 10 uppdrag. Kapitel 15 kräver ljud för ett femtontal händelser och musik i lager. Inget krav säger vem som gör ljud och musik eller under vilken licens köpt eller hämtat material får användas. *Förslag:* ett krav om tillåtna källor och licenser, och en förteckning över material i projektet.

**D6. Fyra tekniska antaganden bör provas innan de blir krav (Medel).** Jag har inte kontrollerat dem mot libGDX dokumentation:

- att förvrängning över hela bilden med åtta vågor går i 60 bildrutor per sekund på inbyggd grafik;
- att ljudet kan "dämpas" när en tryckvåg passerar (FX_R15.05); libGDX ljud ger så vitt jag vet styrka, tonhöjd och sidoläge men inget filter, så det blir troligen en sänkning av styrkan;
- att 32 samtidiga ljud (FX_R15.08) går att få; förvalet är lägre och måste ställas in;
- att scene2d.ui räcker för en editor med formulär, ångra och egenskapspaneler (FX_R18.15).

*Förslag:* fyra korta prov i M0, och krav som formuleras om efter utfallet.

**D7. Automatiskt bygge och repris är "Bör" men bär kvalitetsidén (Medel).** FX_R18.13 och FX_R18.09. Reprisen är också testarens bästa verktyg och grunden för skuggan i lopp. *Förslag:* båda till "Ska", bygget i M0 och reprisen i M1.

**D8. Målen för milstolparna är omdömen (Medel).** "Det är roligt att flyga", "vill spela en elfte". De är rätt som mål men behöver ett mätbart sällskap och någon som avgör. Se testarens T8.

**D9. Femtio obekräftade förslag är "Ska" (Medel).** 90 krav har ursprung "Förslag", och 50 av dem är "Ska". De är mina ifyllnader och har inte godkänts av dig. *Förslag:* gå igenom de 50 innan M0; kapitel 22 täcker bara de 13 största.

**D10. Det står inte vad som lyfts över från gamla Fysix (Låg).** Projektformen är "nytt projekt med Fysix som referens", men ingen lista säger vad som återanvänds: zoomlogiken, chockvågens form, banformatet, testkörningarna ur kodanalysen.

## 3. Testaren

*Tittar på: går varje krav att godkänna eller underkänna, vad säger emot vad, vilka fall saknas.*

**Bedömning.** Ovanligt testbart för ett spel: tio namngivna tester från start, determinism som krav, och ursprung på varje rad. Svagheterna är krav som gömmer många krav, ord som inte går att mäta, och felfall som inte finns med.

**T1. Sex krav gömmer ungefär 87 (Hög).** FX_R05.01, 06.04, 07.03, 09.01, 10.02 och 10.04 säger "enligt tabellen". Bakom dem ligger 3 nivåer, 12 vapen och förmågor, 18 föremål, 9 lägen, 9 måltyper och 36 delar av händelser. Inget av dem kan godkännas förrän allt i tabellen är klart, och ett fel i en mina underkänner alla vapen. *Förslag:* ge varje tabellrad ett eget ID.

**T2. Tio krav har flera milstolpar (Medel).** Till exempel FX_R01.04 (M1, M3, M6) och FX_R11.04 (M2, M3). Det går inte att säga när de är godkända. *Förslag:* dela dem.

**T3. Sexton krav använder ord som inte går att mäta (Medel).** Exempel: "märkbart olika flygkänsla" (FX_R03.04), "synbart knuffa" (FX_R05.03), "igenkännligt ljud" (FX_R15.02), "ungefär 0,4 s" (FX_R08.08), "begripligt besked" (FX_R17.15). *Förslag:* ersätt med tal där det går. Kapitel 21 har redan ett: en träff ska ändra en Fighters fart med minst 2 e/s.

**T4. Fyra motsägelser (Hög för den första, annars Låg).**

- FX_R04.15 mot FX_R04.13: fartaket mot slungan, se A1.
- Testlistan "från M0" innehåller sköldtestet, men skölden kommer i M1.
- FX_R08.10 ritar skeppet minst 6 bildpunkter stort. I minsta zoom är det då större på skärmen än sin träffyta, och skott ser ut att träffa utan att göra det.
- FX_R04.03 kräver determinism medan FX_R18.07 låter värden ändras under körning.

**T5. Felfall som saknas (Hög).** Eftersom allt kan knuffas kan spelet hamna i lägen som kraven inte täcker:

- en flagga, en last eller ett uppdragsföremål faller in i en stjärna eller knuffas ut ur banan;
- två skepp återuppstår på samma startpunkt, eller startpunkten är upptagen av en asteroid;
- taket för antal föremål nås (se A6);
- en spelare tappar anslutningen mitt i en match, eller någon pausar i nätverksspel;
- en sparfil eller profil är trasig.

*Förslag:* ett krav per fall. För det första: föremål som ett läge eller uppdrag behöver ska återställas till sin utgångsplats när de förstörs eller lämnar banan.

**T6. Prestandakraven saknar mätmetod (Medel).** FX_R19.01 nämner "en bärbar dator från omkring 2020". *Förslag:* namnge en dator, bygg en stressbana med exakt den last kravet anger, och säg hur länge och hur det mäts (till exempel sämsta hundradelen av bildrutorna under en minut).

**T7. Nätverkskraven saknar villkor (Medel).** "Spelbart vid 150 ms" (FX_R17.07) säger inget om tappade paket eller ojämn fördröjning, och inget verktyg finns för att framkalla dem. *Förslag:* ange villkoren (till exempel 150 ms, 2 % förlust, 20 ms variation) och kräv en inbyggd fördröjningssimulator i utvecklingsläget.

**T8. "Roligt" behöver ett provprotokoll (Medel).** Målen för M0 och M1 avgörs av spelprov. *Förslag:* bestäm i förväg hur många som provar, hur länge, och vad som räknas: till exempel att minst fyra av fem fortsätter flyga självmant efter tio minuter, och vad de svarar på tre fasta frågor.

**T9. Editorn kan inte avgöra om ett mål går att uppfylla (Låg).** FX_R11.12 lovar det. Det går bara att kontrollera det som syns utan att spela: att målets föremål finns, att zonen inte ligger i en vägg. *Förslag:* skriv om till de kontroller som går att göra.

**T10. Två slags tester saknas i listan (Låg).** Banfiler i äldre versioner som läses in rätt (FX_R11.14), och ett test per utlösare, villkor och åtgärd i uppdragssystemet.

## 4. Slutspelarna

### Den yngre spelaren

*Omkring 10–14 år. Van vid spel som är roliga inom en minut, som går att spela med kompisar på nätet och där man låser upp och bygger saker.*

**Bedömning.** Explosioner som får hela världen att bukta, att allt går att knuffa och en editor är precis rätt. Men vägen in är brant och belöningarna få.

**Y1. Första minuten är för svår (Hög).** Rotera och gasa är genrens kända tröskel; spelanalysen visar att moderna efterföljare mjukar upp styrningen. Här är övningsuppdraget "Bör" i M3 (FX_R02.16) och styrningen "peka dit" "Bör" (FX_R02.04). Den första upplevelsen blir en duell i M1 mot någon som redan kan. *Förslag:* båda till "Ska", och ett kort flygpass före första duellen.

**Y2. Det finns ingen sandlåda (Hög).** "Allt påverkar allt" är en leksak i sig: släpp hundra asteroider, spräng dem, se vågen. Flyglabbet i M0 är nästan det läget men försvinner sedan. *Förslag:* behåll det som ett spelläge, Sandlåda, där man kan ställa ut föremål och utlösa explosioner medan man flyger.

**Y3. Det finns nästan inget att låsa upp eller göra till sitt (Medel).** Profilen har namn och färg (FX_R13.09). Skepp och vapen är öppna från början i flerspelarlägen (FX_R13.10), vilket är rättvist, men inget annat tar belöningens plats. *Förslag:* utseenden som inte påverkar spelet (skeppsformer, motorflammans färg, explosionsstil) som låses upp av stjärnor och flygkonst.

**Y4. Ingen att öva mot förrän sent (Medel).** Duellen i M1 kräver en människa till. Datorstyrda skepp kommer i M3 och som motståndare i duell först i M5 (FX_R09.09). *Förslag:* en enkel datorstyrd motståndare i duell redan i M1 eller M2.

**Y5. Att spela med kompisar på nätet kommer sist och är krångligt (Medel).** M6, och då genom att skriva in en adress (FX_R17.11). Det är realistiskt för projektet, men det ska sägas tydligt att spelet fram till dess är ett spel för samma rum.

**Y6. Banprognosens förval är inte bestämt (Medel).** FX_R16.03 låter regeluppsättningen avgöra. Utan linjen är planeten bara något man dör i. *Förslag:* på som förval överallt utom i klassiska regler.

**Y7. Det finns ingen värld (Låg).** Vem är jag, varför flyger jag, vilka är fienderna? Uppdragen har text på en meddelandetavla men ingen ton eller berättelse är bestämd, och långa texter läses inte. *Förslag:* en mening om världen i kapitel 1, och korta uppdragstexter med bild eller symbol.

**Y8. Banor delas som filer (Låg).** FX_R11.15. En yngre spelare väntar sig en lista i spelet. *Förslag:* notera det som en senare möjlighet, tillsammans med nätverket.

### Den äldre spelaren

*Omkring 40–55 år. Spelade Turboraketti och Gravity Force på Amiga eller XPilot i datorsalen. Har ont om tid, spelar gärna mot en vän eller sina barn, och bryr sig mest om hur skeppet känns.*

**Bedömning.** Styrkänslan är rätt beskriven, vikt mot eldkraft finns med, och duell i samma rum kommer tidigt. Oron gäller att hjälpmedel och effekter ska späda ut det som gjorde originalen bra.

**Ä1. Det finns inget färdigt klassiskt läge (Hög).** Delarna finns: dödliga väggar (FX_R02.09), jämn gravitation nedåt (FX_R04.10), last som väger (FX_R03.06). Men ingen regeluppsättning samlar dem, och de medföljande banorna (FX_R09.11) lovar inga grottbanor. *Förslag:* regeluppsättningen "Klassisk" och minst två grottbanor med jämn gravitation bland de medföljande.

**Ä2. Automatisk zoom förstör siktet (Medel).** I förebilderna är skalan fast, och avstånd och skottfart lärs in i händerna. När kameran ändrar skala hela tiden ser samma skott olika snabbt ut. Det går att stänga av (FX_R08.11), men förvalet i duell är inte bestämt. *Förslag:* fast skala som förval i "Klassisk", och ett krav att zoomen inte ändras medan spelaren skjuter, eller ändras långsammare då.

**Ä3. Hjälp som ändrar fysiken ska synas (Medel).** Slungbonus och mjukt fartak ändrar vad en skicklig manöver är värd. *Förslag:* båda ska höra till regeluppsättningen och märka rekord på samma sätt som andra ändrade regler (FX_R13.04).

**Ä4. Två på ett tangentbord fungerar ofta dåligt (Medel).** Många tangentbord släpper inte igenom mer än några få tangenter samtidigt, och vilka som krockar beror på tangentbordet. FX_R02.06 förutsätter att det fungerar. *Förslag:* rekommendera handkontroller för duell, välj förvalda tangenter som brukar gå att kombinera, och lägg en tangenttestare i inställningarna.

**Ä5. Den bestående rankningen mellan vänner saknas (Medel).** Turborakettis TurboRANKING, en ranglista på disketten som levde mellan kvällarna, gav varje match en insats. Här finns statistik per match, serier och en turnering (FX_R13.01, 13.03, 13.07) men ingen lista som består. *Förslag:* en lokal ranglista mellan profiler; den är billig att bygga.

**Ä6. Spelhastigheten går inte att ställa in (Medel).** Gravity Power hade reglage för det mesta och XPilot lät servern välja tempo. För den som spelar med barn, eller har långsammare reflexer, är en ratt för hela spelets hastighet det enklaste handikappet. *Förslag:* spelhastighet 50–150 % i regeluppsättningen.

**Ä7. Läsbarhet kommer för sent (Låg).** Textstorlek och färgval är "Bör" i M4 (FX_R16.10). Reglagen för effekter finns från M1 (FX_R14.16), vilket är bra. *Förslag:* textstorlek till M1.

**Ä8. Gravitation runt kroppar är obevisad (Låg, men viktig).** Spelanalysen fann att XPilots mest spelade kartor stängde av gravitationen. Veteranen tror på idén först när den känns bra. Specifikationen säger det själv om M0 och tillåter banor utan planeter. Inget att ändra, men M0 får inte hoppas över.

## 5. Banbyggaren

*Den som ska sitta i editorn och bygga banor och uppdrag utan att programmera.*

**Bedömning.** Editorns viktigaste idé, att göra gravitationen synlig, är rätt. Formulär för mål och händelser räcker för alla sexton uppdragsidéerna. Det som saknas är verktygen runt omkring: att felsöka, att hitta, att börja från något.

**B1. Det går inte att se varför ett uppdrag inte fungerar (Hög).** Händelser som inte utlöses är det vanligaste felet i alla sådana system. Provspelet (FX_R11.01, 11.16) visar tid och bränsle men inte vilka händelser som utlösts, vad räknarna står på eller vilka mål som är uppfyllda. *Förslag:* en logg och en panel i provspelet, och möjlighet att utlösa en händelse för hand.

**B2. Skeppsgrupper och vägar nämns men kan inte ritas (Hög).** Åtgärden "skicka in en grupp skepp" (FX_R10.04) och beteendet "följ en väg" (FX_R12.07) förutsätter att man kan bygga en grupp och rita en väg. Kapitel 11 har inga verktyg för det. *Förslag:* två nya krav i kapitel 11.

**B3. Villkoren är inte färdigbestämda (Medel).** FX_R10.04 säger "om ett villkor gäller". Kan en händelse ha flera villkor, och gäller då alla eller något? *Förslag:* flera villkor som alla ska gälla; "något av" löses med två händelser.

**B4. Allt kan knuffas, så uppdrag kan låsa sig (Medel).** En last som knuffas in i en stjärna eller en dörrnyckel som driver ut ur banan gör uppdraget omöjligt utan att det märks. *Förslag:* egenskaperna "ankrad" och "återställs", och en färdig händelse för "föremålet är förlorat". Samma fynd som T5.

**B5. Gravitationen kräver huvudräkning (Medel).** Tumregeln om flykthastighet står i specifikationen, inte i editorn. FX_R11.07–11.09 visar fält och provbana. *Förslag:* visa också tal vid markören: flykthastighet, fart för cirkelbana på den höjden, och hur mycket en passage i en viss fart svänger.

**B6. Stora banor går inte att hitta i (Medel).** En bana kan vara 100 000 e bred (FX_R07.02). Editorn har panorering och översiktskarta (FX_R11.17) men ingen lista över föremål och ingen sökning på namn. Eftersom uppdrag pekar på föremål med namn (FX_R10.12) behövs det. *Förslag:* en föremålslista med sökning och "gå till".

**B7. Man börjar från ett tomt blad (Medel).** Byggblock är "Bör" i M4 (FX_R11.13) och mallar finns inte. *Förslag:* varje medföljande bana och uppdrag ska gå att öppna och spara som eget, och en mall per uppdragsidé.

**B8. Provspel från valfri plats ger fel uppdragsläge (Låg).** FX_R11.01 låter provspelet börja var som helst, men uppdragets räknare och mål står då på noll. *Förslag:* provspel från en kontrollpunkt med dess sparade läge.

**B9. Bara cirkelbanor, och bara för kroppar (Låg).** FX_R04.12 anger radie och omloppstid. Ovala banor, och väggar och plattor som rör sig längs en väg, saknas. *Förslag:* ovala banor som "Bör"; rörliga väggar som "Kan".

**B10. Delade banor saknar det mottagaren behöver (Låg).** Miniatyrbild, vilken spelversion banan gjordes i, och om byggblocken följer med i filen. Egna uppdragstexter finns bara på byggarens språk, vilket är rimligt men bör sägas.

---

## Där rollerna är överens och oense

**Överens.** Flera roller pekar på samma tre saker: flyglabbet M0 är avgörande och måste hållas litet (arkitekten, utvecklingsledaren, den äldre spelaren); föremål som kan knuffas bort behöver regler (testaren, banbyggaren, arkitekten); reprisen är värd mer än sin prioritet (utvecklingsledaren, testaren).

**Oense.**

| Fråga | Ena sidan | Andra sidan | Lösning |
|---|---|---|---|
| Hjälpmedel | Den yngre vill ha banprognos, mjuk styrning och förlåtande regler som förval | Den äldre vill ha ren fysik, fast skala och dödliga väggar | Två medföljande regeluppsättningar, "Modern" och "Klassisk"; rekord förs var för sig |
| Effekter | Den yngre vill ha större vågor och mer skak | Den äldre och testaren vill kunna läsa striden | Finns redan (FX_R14.16); lägg förvalen i regeluppsättningarna |
| Omfång | Spelarna och banbyggaren ber om mer: sandlåda, utseenden, ranglista, felsökning | Utvecklingsledaren ber om mindre | Ta in det billiga som ger mest (sandlåda, ranglista, händelselogg) och betala med att skjuta dyrt som få bad om (självdelande skärm, moderskepp för två, förutsägelse i nätverket) |
| Automatisk zoom | Ditt önskemål, och rätt nära planeter och stora skepp | Den äldre spelarens sikte | Zooma för överblick, men inte medan man skjuter; fast skala i "Klassisk" |

## Föreslagna ändringar i prioritetsordning

| Nr | Ändring | Löser | När |
|---|---|---|---|
| 1 | Skriv om fartaket så att det inte bromsar under en passage, och ange vilka föremål det gäller | A1, T4 | Före M0 |
| 2 | Lägg till krav för kontakt med och landning på kroppar som rör sig, och för banor som korsar väggar | A2 | Före M0 |
| 3 | Lägg till kravet om en händelseström ut ur simuleringen | A3 | Före M0 |
| 4 | Märk ut ett minsta färdigt spel på högst 80 krav; dela M0 i två och M3 i två | D1, D2, D3 | Före M0 |
| 5 | Gå igenom de 50 "Förslag" som är "Ska" och bekräfta eller sänk dem | D9 | Före M0 |
| 6 | Ge tabellraderna egna ID, dela krav med flera milstolpar, byt omätbara ord mot tal | T1, T2, T3 | Före M0 |
| 7 | Lägg till regeluppsättningarna "Modern" och "Klassisk" med grottbanor, och låt slungbonus, fartak, banprognos, zoom och spelhastighet höra dit | Y6, Ä1, Ä2, Ä3, Ä6 | Före M1 |
| 8 | Lägg till Sandlåda som läge; gör övningsuppdrag och "peka dit" till "Ska"; en enkel datorstyrd motståndare tidigt | Y1, Y2, Y4 | Före M1 |
| 9 | Lägg till regler för förlorade föremål, upptagna startpunkter, fullt föremålstak, tappad anslutning och trasiga filer | T5, A6, B4 | Före M1 |
| 10 | Flytta banformatet till M0; gör automatiskt bygge och repris till "Ska"; prova de fyra tekniska antagandena | D4, D6, D7 | I M0 |
| 11 | Lägg till editorverktyg för grupper, vägar, händelselogg, föremålslista och tal vid markören | B1, B2, B5, B6 | Före M3 |
| 12 | Bestäm determinismens räckvidd, slungbonusens regler, mätmetod för prestanda och villkor för nätverk | A4, A5, T6, T7 | Före respektive milstolpe |
