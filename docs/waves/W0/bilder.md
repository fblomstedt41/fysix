# Bildgranskning W0

Granskare: `bildgranskare`. Datum: 2026-11-28. Plattform: macOS, Apple M1 (`macos-aarch64`).

Två omgångar: första granskningen vid commit `ff9a285`, omgranskning vid `91ffc6b` efter att B1 rättats.

**Omdöme efter omgranskningen: 0 Hinder, 0 öppna Brister (B1 är stängd), 7 Noteringar (varav N5 är åtgärdad).**

W0 har ingen spelgrafik. Bilderna visar en provscen: ett rutnät, en triangel med nosen åt höger och, sedan `91ffc6b`, en liten kvadrat högt upp till vänster. Jag har bedömt dem som provscen och inte mot spelets utseende.

## Omdöme per bild (omgranskningen, `91ffc6b`)

| Bild | Omdöme | Skäl |
|---|---|---|
| `build/render/world.png` | **Godkänd** att läggas in som referens | Hela rutnätet från kant till kant, triangeln ovanpå rutnätet med nosen åt höger, kvadraten uppe till vänster, hela kanter, svart bakgrund utan skräp. Rättvänd åt båda håll. |
| `build/render/chain.png` | **Godkänd** att läggas in som referens | Rutnätet är böjt i ett ringband vars mitt ligger över bildens mitt, och orört på andra ställen. Triangelns nedre bakre hörn ligger på fronten och dras ut till en krok; kanterna är hela. Glöden syns, inget är utfrätt till vitt. Se N1 och N2. |
| `build/render/screen.png` | **Godkänd** att läggas in som referens | Markeringen är en ren kvadrat på 40 × 40 bildpunkter med raka kanter och en enda färg, mitt på vågfronten i höjd med frontens centrum. Allt utanför den är exakt lika med `chain.png`. Se N3. |
| `build/render/norings.png` | Inget referensärende | Bit för bit lika med `world.png`. |
| `build/render/distorted.png` | Inget referensärende | Samma som `chain.png` utan glöd. Stämmer med shaderns formel räknad på `world.png` (0 avvikande bildpunkter vid tolerans 8). |

Bilderna jag har godkänt har de här kontrollsummorna (SHA-256). Commiten av typen `golden` ska lägga in just dem:

| Bild | SHA-256 |
|---|---|
| `world.png` | `af41e511f835aefd6124e740c9291102281f0985485c3d6a332beab04a920b04` |
| `chain.png` | `075db16b0c9e2d05d6824ef4f40106918ef97c9252423d46bf264a240ba90661` |
| `screen.png` | `4ace1b6e70af0b1e4199d98ad67c6df4dba584866a023f061039d3b610da54f6` |

## Är B1 löst?

Ja. Båda delarna av bristen är rättade, och jag har prövat dem var för sig.

**Upp och ned syns nu för ögat.** Kvadraten ritas på 80 % av höjden räknat nedifrån (`ProbeScene.BEACON_Y`) och ligger i alla fem bilderna i övre vänstra delen: x 114–141, rad 58–85 uppifrån, 784 bildpunkter. Spegelplatserna (nere till vänster, uppe till höger) är svarta.

**Fel höjd på fronten syns nu för ögat.** Frontens centrum ligger på 60 % av höjden nedifrån (`RenderProbe.RING_Y` = 216, alltså rad 144 uppifrån). I bilderna går bandet från bildens överkant ned till rad 305, och markeringen i `screen.png` ligger på rad 124–163, ovanför triangelns nos. En front räknad från fel kant hade legat 72 rader längre ned.

**Testerna prövar båda.**

- `everyImageIsTheRightWayUp` kräver kvadratens färg i (128, rad 72) och förbjuder den på de två spegelplatserna, i `world.png`, `norings.png` och `screen.png`. Jag har läst av just de bildpunkterna: (89, 255, 140) respektive svart, och i `screen.png` (142, 255, 224) respektive svart. Testet faller om bilden vänds åt något håll.
- `theShockwaveBendsTheImageAroundItsOwnCentre` kräver att tyngdpunkten för de bildpunkter som skiljer `distorted.png` från `world.png` ligger inom 12 bildpunkter från (320, rad 144). Uppmätt: (318,6; rad 152,3), 8 924 ändrade bildpunkter.
- Jag räknade shaderns formel på `world.png` i ett eget program, med frontens centrum på angiven höjd och på spegelvänd höjd. Med angiven höjd blir bilden lika med `distorted.png` (0 avvikande bildpunkter vid tolerans 8). Med spegelvänd höjd avviker 5,2 % av bildpunkterna, och tyngdpunkten hamnar på rad 207,1, alltså 63 rader fel. Testet skulle då falla.
- När referenserna ligger inne fångar också referensjämförelsen en vändning: en upp och ned-vänd `world.png` avviker 5,3 % mot gränsen 0,2 %, varav kvadraten ensam står för 0,7 %.

Två småsaker i de nya testerna står som N7. De hindrar inte att B1 stängs.

## Vad jag kontrollerade i omgranskningen

**Kört:**

- `./gradlew :client-gdx:renderProbe --rerun`: uppgiften kördes och skrev sex filer.
- `./gradlew :client-gdx:renderTest`: 10 tester, 7 godkända, 3 överhoppade (de tre referensjämförelserna, eftersom referenskatalogen är tom). Inga fel.
- Egna mätprogram utanför repot (Java, `ImageIO`), bland annat en räkning av `distortion.frag` på processorn.

**Tittat på:** `world.png`, `distorted.png`, `chain.png` och `screen.png` i full storlek, samt förstoringar (3–10 gånger) av hela ringbandet, triangelns krok med och utan glöd, nosen, bildens överkant, markeringen och kvadraten.

**Mätt:**

| Vad | Resultat |
|---|---|
| Storlek, genomskinlighet | Alla fem 640 × 360, alfa 255 i varje bildpunkt. |
| `norings.png` mot `world.png` | 0 avvikande bildpunkter (samma kontrollsumma). |
| `world.png` | 4 färger. Rutnät och triangel på samma bildpunkter som i första granskningen. Kvadraten x 114–141, rad 58–85. |
| Var förvrängningen verkar | `distorted.png` mot `world.png`: inga ändrade bildpunkter närmare frontens centrum än 60 bildpunkter eller längre bort än 180. Alla 8 924 ändrade ligger däremellan, inom x 159–480, rad 0–305. |
| Triangeln | Kantens yttermått x 265–409, rad 126–233 i `world.png`; x 258–414, rad 126–245 i `chain.png`. I `chain.png` har varje rad genom triangeln minst två kantbildpunkter. I `distorted.png` har fyra rader i kroken bara en (rad 229, 231, 237, 244), se N1. |
| Kvadraten | Oförändrad i läge och form i alla bilder; den ligger utanför frontens räckvidd. |
| Glöd | Linjekärna 91 → 106 i blått, fyllning 63 → 101 i grönt, som förut. Kvadraten (89, 255, 140) → (142, 255, 224). |
| Utfrätning | Ingen bildpunkt i `chain.png` har alla tre kanaler över 200. Ingen röd eller blå kanal når 250. Grönt är 255 i kvadraten och i triangelns kant, vilket det är redan i `world.png`. |
| `screen.png` mot `chain.png` | Exakt 1 600 avvikande bildpunkter, alla inom x 420–459, rad 124–163, alla ren magenta. Ingen magenta i `chain.png`. |
| Överkanten | Fronten når bildens överkant med en förskjutning på två till tre bildpunkter (räknat). 8 ändrade bildpunkter per rad på rad 0–5. Inga streck eller skräp syns där. |
| `timing.properties` | 0,641 ms per bildruta, 8 vågfronter, 1920 × 1080, Apple M1. |

**Läst:** de ändrade filerna i `91ffc6b`: `ProbeScene.java`, `RenderProbe.java`, `RenderChainTest.java`, `bildgranskare.md`, `matris.md`.

**Inte gjort:** `./gradlew run` och `./gradlew check`. Jag har inte sett fönstret och ingen rörelse. Inga filer i repot är ändrade utom den här rapporten; inga bilder är kopierade till referenskatalogen; inga commits.

## Fynd och läge

| Fynd | Allvar | Läge efter omgranskningen |
|---|---|---|
| B1. Ingen bild kan visa om något är upp och ned | Brist | **Stängd** i `91ffc6b`. |
| N1. Tunna linjer blir ojämna längs vågfronten | Notering | Kvarstår. Syns nu också på triangelns kant. |
| N2. Glöden är mest en ljushöjning | Notering | Kvarstår. Syns nu också som färgskifte i kvadraten. |
| N3. `screen.png` visar ordning och form, inte mer | Notering | Kvarstår. |
| N4. En vågfront, ingen över bildkanten | Notering | Kvarstår i huvudsak; fronten nuddar nu överkanten. |
| N5. `renderProbe` renderar inte om | Notering | **Åtgärdad**: rolldefinitionen säger `--rerun`. |
| N6. Referenserna committades före granskning | Notering | De gamla är borttagna. Stängs när de tre godkända bilderna lagts in i en egen `golden`-commit. |
| N7. Två småsaker i de nya testerna | Notering | Ny. |

Radnummer i B1 och N1–N6 nedan gäller `ff9a285`, där fynden gjordes.

### B1. Ingen bild kan visa om något är upp och ned (Brist, stängd)

- **Vad:** Provscenen var spegelsymmetrisk kring bildens vågräta mittlinje. Rutnätet börjar en halv ruta från kanten åt båda håll, triangeln är symmetrisk kring sin längdaxel, vågfrontens centrum låg på halva höjden och markeringen var centrerad på samma linje. En bild vänd upp och ned såg för ögat likadan ut som en rättvänd. Likaså syntes det inte om vågfrontens y-koordinat räknades från fel kant.
- **Var:** `ProbeScene.java` rad 23–50; `RenderProbe.java` rad 101 och 118; `RenderChainTest.java` rad 135–146, där `worldImageIsUprightAndNotEmpty` trots namnet bara prövade vänster och höger.
- **Varför:** Kedjan vänder bilden i höjdled på fyra ställen (`FullscreenStage.java` rad 41 i två steg, `RenderPipeline.java` rad 106, och `writePNG(..., true)` i `RenderProbe.java`), och `distortion.frag` rad 19 räknar om texturkoordinater till bildpunkter. Det är där sådana fel uppstår. Jag kunde bara intyga "rättvänd" i sidled.
- **Vad som ändå skyddade:** En upp och ned-vänd `world.png` avvek 4,7 % från originalet, eftersom de vågräta linjerna hamnade en rad fel. Det var en följd av avrundning, inte av scenen, och sade inget om referensen själv.
- **Hur det gick:** Rättad i `91ffc6b` med en kvadrat uppe till vänster, frontens centrum över mitten och två nya tester. Se avsnittet "Är B1 löst?". Testet som bara prövade sidled heter nu `worldImageIsNotEmptyAndNotMirroredSideways`.

### N1. Tunna linjer blir ojämna längs vågfronten (Notering)

- **Vad:** Där förvrängningen trycker ihop bilden tappar linjer som är en bildpunkt breda ljus fläckvis. I första granskningen växlade rutnätets starkaste blå värde längs den nedre bågen mellan 22 och 102 från kolumn till kolumn, mot 106 på en opåverkad linje. I förstoring ser linjen ut som ett pärlband; i full storlek som en svagare, ojämn båge. På insidan av fronten dras linjerna i stället ut och blir breda och mjuka.
- **Omgranskningen:** Triangelns nedre bakre hörn ligger nu på fronten. Kanten i kroken växlar mellan 197 och 253 i grönt från rad till rad i `distorted.png`, och på fyra rader faller den ena av de två kanterna under 150. I förstoring ser jag en sammanhängande men knottrig kant. I `chain.png` döljer glöden det mesta.
- **Var:** `chain.png` och `distorted.png`, kroken vid x 258–285, rad 224–245; `distortion.frag` rad 30.
- **Varför:** Förvrängningen hämtar färg med ett steg på upp till 1,67 bildpunkter i källbilden (räknat ur shaderns formel med frontbredd 18 och styrka 14), och scenens linjer har ingen kantutjämning. Spelets bildstil är linjegrafik (FX_R14.19), så samma sak händer med skepp och väggar. När fronten rör sig kan det synas som flimmer. Det går inte att bedöma i en stillbild.
- **Åtgärd:** Ingen i W0. Avgör linjebredd eller utjämning senast när riktiga tryckvågor ritas (W4).

### N2. Glöden är mest en ljushöjning (Notering)

- **Vad:** Fyllda ytor blir 60 % ljusare, tunna linjer 16 % ljusare, och skenet runt en rutnätslinje är 5–15 nivåer av 255. Skenet avtar inte jämnt: tre bildpunkter från en linje är det starkare än en och två bildpunkter ifrån, vilket i förstoring syns som en svag extra kontur.
- **Omgranskningen:** Den ljusa kvadraten byter färg genom glöden, från grön (89, 255, 140) till blekt blågrön (142, 255, 224), eftersom grönt redan ligger i taket medan rött och blått höjs. Kvadraten får också en mörkare ram på tre bildpunkter. Formen är skarp och inget är vitt, så jag räknar det inte som utfrätt, men ljusa fyllda ytor behåller alltså inte sin färg.
- **Var:** `chain.png`, kvadraten vid x 114–141, rad 58–85; `glow.frag` rad 18.
- **Varför:** Referensbilden låser det här utseendet. Det är en platshållare till W9 (FX_R14.12), och ingen bör stämma av färger mot den. Färgerna ska skilja spelare och lag åt (FX_R14.19), så färgskiftet är värt att minnas när den riktiga glöden byggs.
- **Åtgärd:** Ingen i W0.

### N3. `screen.png` visar ordning och form, inte mer (Notering)

- **Vad:** Bilden presenteras i samma storlek som kedjan (640 × 360) till en minnesbild som står in för skärmen. Markeringen är ogenomskinlig, enfärgad och rätvinklig.
- **Varför:** Bilden visar att gränssnittet ritas sist och inte förvrängs, och att presentationen inte ändrar världens bild. Den visar inte skalning till annan storlek eller annat sidförhållande (`present` sträcker bilden över hela målet), inte gränssnitt med genomskinlighet, inte text, och inte det riktiga fönstret med dess bildpunktstäthet. Kommentaren i `RenderProbe.java` (rad 40 i `91ffc6b`) säger "presented at screen size", vilket lovar mer än bilden visar.
- **Åtgärd:** Ingen i W0 utöver den mänskliga kontrollen av fönstret.

### N4. En vågfront, ingen över bildkanten (Notering)

- **Vad:** `chain.png` har en front. Ingen bild visar åtta fronter samtidigt (FX_R14.04) eller fronter som överlappar. Tidmätningen körs med åtta men sparar ingen bild.
- **Omgranskningen:** Frontens yttre flank når nu bildens överkant, och jag ser inget fel där. Förskjutningen vid kanten är bara två till tre bildpunkter, så det säger lite om en front som korsar kanten med full styrka.
- **Varför:** Vid kanten hämtar förvrängningen färg utanför bilden, och hur det ser ut vid full styrka har ingen sett.
- **Åtgärd:** Spara en bild ur mätningen med åtta fronter, och lägg till en front tvärs över bildkanten, senast i W4.

### N5. `renderProbe` renderar inte om när bilderna redan finns (Notering, åtgärdad)

- **Vad:** `./gradlew :client-gdx:renderProbe` svarade `UP-TO-DATE` och ritade inget.
- **Hur det gick:** Rolldefinitionens steg 1 säger nu `--rerun` och förklarar varför.

### N6. Referenserna committades före granskning (Notering)

- **Vad:** `world.png` och `chain.png` lades in i `baaa757` innan någon `bildgranskare` sett dem (kravrevisorns N3).
- **Hur det gick:** De togs bort i `91ffc6b`, eftersom scenen ändrats. Nya referenser finns inte än.
- **Åtgärd:** Lägg in de tre godkända bilderna i en egen commit av typen `golden` som hänvisar till den här rapporten. Kontrollsummorna står överst.

### N7. Två småsaker i de nya testerna (Notering, ny)

- **Vad:** (1) `everyImageIsTheRightWayUp` prövar tre av fem bilder. `chain.png` täcks ändå, eftersom `interfaceIsDrawnLastAndIsNotDistorted` kräver att den är lika med `screen.png` utanför markeringen; `distorted.png` prövas inte för sig. (2) `theShockwaveBendsTheImageAroundItsOwnCentre` går igenom med 3,7 raders marginal: tyngdpunkten ligger på rad 152,3 och gränsen går vid 156, eftersom triangeln ligger under frontens centrum och drar ned tyngdpunkten.
- **Var:** `RenderChainTest.java` rad 171 och rad 205–209.
- **Varför:** Namnet lovar något mer än testet gör. Den snäva marginalen kan fälla testet utan fel i ritkedjan nästa gång provscenen ändras. Den släpper inte igenom något fel: en front på spegelvänd höjd ger rad 207.
- **Åtgärd:** Lägg till `chain.png` och `distorted.png` i slingan. Räkna tyngdpunkten på en del av bilden utan triangel, eller jämför mot ett uträknat värde.

## Första granskningen (`ff9a285`)

Omdömet då: 0 Hinder, 1 Brist (B1), 6 Noteringar (N1–N6).

| Bild | Omdöme då | Skäl |
|---|---|---|
| `golden/macos-aarch64/world.png` | Godkänd som referens, med förbehåll för B1 | Hela rutnätet, triangeln med nosen åt höger, hela kanter. Bit för bit lika med nyrenderad. |
| `golden/macos-aarch64/chain.png` | Godkänd som referens, med förbehåll för B1 | Rutnätet böjt i ett ringband runt mitten och orört utanför. Glöd synlig, inget utfrätt. Bit för bit lika med nyrenderad. |
| `build/render/screen.png` | Godkänd att läggas in, med förbehåll för B1 | Markeringen exakt 40 × 40 ren magenta mitt på fronten; allt annat exakt lika med `chain.png`. |

De tre bilderna gäller inte längre, eftersom scenen ändrats. De två referenserna är borttagna.

Kört då: `renderProbe` (med `--rerun`), `renderTest` (8 tester, 7 godkända, 1 överhoppat), ett eget mätprogram. Uppmätt då, utöver det som står i fynden: alla bilder 640 × 360 med alfa 255; nyrenderade bilder bit för bit lika med referenserna; triangelns kant utan luckor; rutnätet på exakt samma bildpunkter som i `world.png` närmare mitten än 80 och längre bort än 165 bildpunkter; ingen bildpunkt med alla kanaler över 200; 0,671 ms per bildruta med åtta fronter.

## Vad provscenen inte kan visa

Följande punkter på min lista går inte att bedöma förrän spelgrafik finns. Inget av dem är visat i W0.

| Punkt | Krav | Varför det inte går nu |
|---|---|---|
| Egna skeppet och dess riktning syns vid minsta zoom | FX_R08.10 | Ingen kamera, ingen zoom, ingen ring med riktningspil. Triangeln är 145 bildpunkter lång. |
| Spelare och lag skiljs åt med färg och form | FX_R14.19 | En enda triangel. Scenen har tre färger utöver svart, så gränsen på åtta grundfärger prövas inte. |
| Skepp och skott ovanpå partiklar och rök | FX_R14.17 | Inga partiklar, ingen rök, inga skott. Det enda som syns om ritordning är att triangeln och kvadraten täcker rutnätet. |
| Allt i världen förvrängs | FX_R14.03, första delen | Rutnätet och triangelns ena hörn förvrängs. Bakgrund, kroppar, väggar, skott och partiklar finns inte. |
| Gränssnittet oförvrängt | FX_R14.03, andra delen | Visat för en ogenomskinlig kvadrat. Inte för text, mätare eller halvgenomskinliga ytor. |
| Text hel, inom bild och läsbar | Kapitel 16 | Ingen text ritas. |
| Åtta fronter samtidigt | FX_R14.04 | Se N4. |
| Glöd och ljuskällor | FX_R14.12 | Platshållare, se N2. Inga ljuskällor. |
| Bakgrund, stjärnor, bakgrundsnät | FX_R14.09–14.11 | Finns inte. Provscenens rutnät är inte kravets bakgrundsnät. |
| HUD, menyer, radar, kartvy, delad skärm | Kapitel 8 och 16 | Finns inte. |
| Fönster och helskärm | FX_R16.07 | Ritprovet använder ett dolt fönster och minnesbilder. |

## Vad en människa behöver se i rörelse

Jag ser stillbilder. Det här kan bara avgöras med `./gradlew run` (`PipelineDemo`, en front som växer ut från mitten):

1. Att fönstret fylls av bilden på en skärm med hög bildpunktstäthet (den här datorn har en sådan), utan svart kant och utan att bilden ligger i ett hörn.
2. Att bilden är rättvänd i fönstret: kvadraten uppe till vänster, nosen åt höger. Bildtesterna når inte det riktiga fönstret.
3. Att fronten växer jämnt utåt utan hack, ryck eller revor, och att rutnätet återgår till rakt bakom den.
4. Om de tunna linjerna och triangelns kant flimrar eller pärlar sig när fronten passerar (N1), och om det stör.
5. Vad som syns när fronten når fönstrets kant med full styrka (N4).
6. Att bilden följer med när fönstret ändrar storlek och sidförhållande, utan att bli utdragen på ett sätt som stör.
7. Om glöden uppfattas som glöd eller bara som en ljusare bild, och om den ljusa kvadraten ser ut att ha fel färg (N2).
8. Att bildfrekvensen är jämn. Mätningen på 0,64 ms gäller en nästan tom scen.
