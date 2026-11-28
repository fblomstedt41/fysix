# Bildgranskning W0

Granskare: `bildgranskare`. Datum: 2026-11-28. Granskad commit: `ff9a285` (rent arbetsträd). Plattform: macOS, Apple M1 (`macos-aarch64`).

**Omdöme: 0 Hinder, 1 Brist, 6 Noteringar.**

W0 har ingen spelgrafik. Bilderna visar en provscen: ett rutnät och en triangel med nosen åt höger. Jag har bedömt dem som provscen och inte mot spelets utseende.

## Omdöme per bild

| Bild | Omdöme | Skäl |
|---|---|---|
| `golden/macos-aarch64/world.png` | **Godkänd** som referens | Visar det världssteget ska ge: hela rutnätet från kant till kant, triangeln ovanpå rutnätet med nosen åt höger, hela kanter, svart bakgrund utan skräp. Bit för bit lika med nyrenderad `world.png`. Förbehåll: B1. |
| `golden/macos-aarch64/chain.png` | **Godkänd** som referens | Rutnätet är böjt i ett ringformat band runt mitten och oförändrat på andra ställen. Triangeln är hel. Linjer och fyllning är ljusare än i `world.png`, inget är utfrätt. Bit för bit lika med nyrenderad `chain.png`. Förbehåll: B1; se också N1 och N2. |
| `build/render/screen.png` | **Godkänd** att läggas in som referens | Markeringen är en ren kvadrat på 40 × 40 bildpunkter med raka kanter och en enda färg, mitt på vågfronten. Allt utanför den är exakt lika med `chain.png`. Förbehåll: B1; se också N3. |
| `build/render/norings.png` | Inget referensärende | Bit för bit lika med `world.png`, som den ska vara. |

Godkännandet gäller provscenen som den är i dag. Rättas B1 ändras alla tre bilderna, och de nya ska granskas igen. Då är det enklast att vänta med `screen.png` och byta alla tre i en commit av typen `golden`.

## Vad jag kontrollerade

**Kört:**

- `./gradlew :client-gdx:renderProbe`. Första körningen renderade inget (`UP-TO-DATE`, se N5). Körd igen med `--rerun`; uppgiften kördes då och skrev alla fem filer. Kontrollsummorna var desamma före och efter.
- `./gradlew :client-gdx:renderTest`: 8 tester, 7 godkända, 1 överhoppat (`presentedScreenMatchesItsReference`, eftersom referensen `screen.png` saknas).
- Ett eget mätprogram utanför repot (Java, `ImageIO`) som läste de fyra provbilderna och de två referenserna.

**Tittat på:** alla fyra provbilderna och båda referensbilderna i full storlek, samt förstoringar (3–12 gånger) av vågfrontens högra sida med och utan markering, bandets övre vänstra del, den nedre bågen, triangelns bakre hörn och nos, och en skillnadsbild mellan `chain.png` och `world.png`.

**Mätt:**

| Vad | Resultat |
|---|---|
| Storlek, genomskinlighet | Alla sex 640 × 360, alfa 255 i varje bildpunkt. |
| Nyrenderad mot referens | `world.png` och `chain.png`: 0 avvikande bildpunkter (samma kontrollsumma). |
| `norings.png` mot `world.png` | 0 avvikande bildpunkter. |
| `world.png` | 4 färger: svart, rutnät (25, 56, 91), fyllning (12, 63, 30), kant (89, 255, 140). 16 lodräta och 9 vågräta linjer med 40 bildpunkters delning. Kantens yttermått x 265–409, y 126–233. |
| Triangelns kant | I både `world.png` och `chain.png` har varje rad och varje kolumn genom triangeln minst två kantbildpunkter: inga luckor. Nosen ligger en bildpunkt längre ut i `chain.png` (x 410), vilket stämmer med förvrängningen där (räknat: 0,9 bildpunkter). |
| Rutnätet utanför vågfronten | Närmare mitten än 80 bildpunkter och längre bort än 165 ligger linjerna på exakt samma bildpunkter i `chain.png` som i `world.png` (0 avvikelser i 20 108 respektive 144 836 bildpunkter). Mellan 80 och 165 är de flyttade. |
| Glöd | Linjekärna 91 → 106 i blått. Fyllning 63 → 101 i grönt. Sken bredvid en linje 5–15 nivåer av 255, upp till tre bildpunkter ut. Andelen helsvarta bildpunkter sjunker från 91,7 % till 63,8 %. |
| Utfrätning | Ingen bildpunkt i `chain.png` har alla tre kanaler över 200. Högsta värden (105, 255, 171). De 394 bildpunkter som når 255 i grönt är triangelns kant, som har 255 redan i `world.png` (396 där). |
| `screen.png` mot `chain.png` | Exakt 1 600 avvikande bildpunkter, alla inom x 420–459, y 160–199, alla ren magenta (255, 0, 255). Ingen magenta någon annanstans, ingen i `chain.png`. Kvadratens mitt (x 440) ligger på vågfronten (320 + 120). |
| `timing.properties` | 0,671 ms per bildruta, 8 vågfronter, 1920 × 1080, Apple M1. Ingen bild sparas från mätningen. |

**Läst:** rolldefinitionen, ADR 0006 och 0007, `RenderProbe.java`, `RenderChainTest.java`, `ProbeScene.java`, `RenderPipeline.java`, `FullscreenStage.java`, `DistortionStage.java`, `GlowStage.java`, `WorldStage.java`, `Ring.java`, shaderfilerna, `client-gdx/build.gradle.kts`, `PipelineDemo.java`, `DesktopLauncher.java`, kapitel 8, 14 och 16 i `krav.yaml`.

**Inte gjort:** `./gradlew run` och `./gradlew check`. Jag har inte sett fönstret och ingen rörelse. Inga filer i repot är ändrade utom den här rapporten; inga bilder är kopierade till referenskatalogen.

## Fynd

### B1. Ingen bild kan visa om något är upp och ned (Brist)

- **Vad:** Provscenen är spegelsymmetrisk kring bildens vågräta mittlinje. Rutnätet börjar en halv ruta från kanten åt båda håll, triangeln är symmetrisk kring sin längdaxel, vågfrontens centrum ligger på halva höjden och markeringen är centrerad på samma linje. En bild som är vänd upp och ned ser för ögat likadan ut som en rättvänd. Likaså syns det inte om vågfrontens y-koordinat räknas från fel kant: ringen hamnar på samma ställe.
- **Var:** `ProbeScene.java` rad 23–50; `RenderProbe.java` rad 101 (ringens centrum `HEIGHT / 2f`) och rad 118 (`MARKER_Y = HEIGHT / 2 - 20`); `RenderChainTest.java` rad 135–146, där `worldImageIsUprightAndNotEmpty` trots namnet bara prövar vänster och höger.
- **Varför:** Kedjan vänder bilden i höjdled på fyra ställen (`FullscreenStage.java` rad 41 i två steg, `RenderPipeline.java` rad 106, och `writePNG(..., true)` i `RenderProbe.java` rad 161–165), och `distortion.frag` rad 19 räknar om texturkoordinater till bildpunkter. Det är just där sådana fel uppstår. "Rättvänd" står först på min lista, och jag kan bara intyga det i sidled: nosen pekar åt höger och markeringen ligger till höger om mitten. I höjdled har jag inget sett som avgör saken.
- **Vad som ändå skyddar:** Jag speglade `world.png` upp och ned och jämförde med originalet: 4,7 % av bildpunkterna avviker, eftersom de vågräta linjerna hamnar en rad fel. Referensjämförelsen (gräns 0,2 %) skulle alltså fånga en senare vändning av hela bilden. Det skyddet är en följd av avrundning, inte av scenen, och det säger inget om huruvida referensen själv är rättvänd. En ring på fel höjd fångas inte alls.
- **Åtgärd:** Gör provscenen osymmetrisk i höjdled, till exempel ett märke i ett hörn, vågfrontens centrum ovanför mittlinjen och markeringen utanför mittlinjen. Låt testet pröva upp och ned och att ringen ligger där den angavs. Referensbilderna ändras då och ska granskas på nytt.

### N1. Tunna linjer blir ojämna längs vågfronten (Notering)

- **Vad:** Där förvrängningen trycker ihop bilden tappar rutnätets linjer ljus fläckvis. Längs den nedre bågen (världens linje y = 300, som tangerar fronten) växlar linjens starkaste blå värde mellan 22 och 102 från kolumn till kolumn, mot 106 på en opåverkad linje; 25 av 177 mätta kolumner (x 230–410 utom korsningarna) ligger under 40, längst fyra i rad. Den yttre lodräta linjen till höger (x 459) går ned till 36. I förstoring ser linjen ut som ett pärlband. I full storlek läser jag den som en svagare, något ojämn båge, inte som en bruten linje. På insidan av fronten dras linjerna i stället ut och blir breda och mjuka (linjen vid x 419 är fyra bildpunkter bred vid mitten).
- **Var:** `chain.png`, tydligast vid (303, 310) och (335, 310) samt motsvarande ställen upptill; `distortion.frag` rad 30.
- **Varför:** Scenens linjer är en bildpunkt breda utan kantutjämning, och förvrängningen hämtar färg med ett steg på upp till 1,67 bildpunkter i källbilden (räknat ur shaderns formel med frontbredd 18 och styrka 14). Spelets bildstil är linjegrafik (FX_R14.19), så samma sak kommer att hända med skepp och väggar. När fronten rör sig kan det synas som flimmer. Det går inte att bedöma i en stillbild.
- **Åtgärd:** Ingen i W0. Se punkten om rörelse nedan. Avgör linjebredd eller utjämning senast när riktiga tryckvågor ritas (W4).

### N2. Glöden är mest en ljushöjning (Notering)

- **Vad:** Fyllda ytor blir 60 % ljusare (63 → 101), tunna linjer 16 % ljusare (91 → 106), och skenet runt en rutnätslinje är 5–15 nivåer av 255. Skenet syns runt triangelns kant (grönt 23–37 utanför kanten) men knappt runt rutnätet i full storlek. Skenet avtar inte jämnt: tre bildpunkter från en linje är det starkare än en och två bildpunkter ifrån (utanför kanten 37 mot 23–27, innanför 124 mot 101–105), vilket i förstoring syns som en svag extra kontur innanför triangelns kant.
- **Var:** `chain.png`, rad 150 vid x 262–268; `glow.frag` rad 18 (steg om 1,5 bildpunkter).
- **Varför:** Referensbilden låser det här utseendet. Det är en platshållare till W9 (FX_R14.12), och ingen bör stämma av färger eller ljusstyrka mot den. Glöden är synlig och inget är utfrätt, så bilden är godkänd som referens för det kedjan gör i dag.
- **Åtgärd:** Ingen i W0.

### N3. `screen.png` visar ordning och form, inte mer (Notering)

- **Vad:** Bilden presenteras i samma storlek som kedjan (640 × 360) till en minnesbild som står in för skärmen. Markeringen är ogenomskinlig, enfärgad och rätvinklig.
- **Var:** `RenderProbe.java` rad 122–147; `RenderPipeline.java` rad 100–109.
- **Varför:** Bilden visar att gränssnittet ritas sist och inte förvrängs, och att presentationen inte ändrar världens bild. Den visar inte skalning till annan storlek eller annat sidförhållande (`present` sträcker bilden över hela målet), inte gränssnitt med genomskinlighet, inte text, och inte det riktiga fönstret med dess bildpunktstäthet. Kommentaren i `RenderProbe.java` rad 39 säger "presented at screen size", vilket lovar mer än bilden visar.
- **Åtgärd:** Ingen i W0 utöver den mänskliga kontrollen av fönstret.

### N4. En vågfront, mitt i bilden (Notering)

- **Vad:** `chain.png` har en front, som inte når bildens kant. Ingen bild visar åtta fronter samtidigt (FX_R14.04), fronter som överlappar, eller en front som korsar bildkanten. Tidmätningen körs med åtta men sparar ingen bild.
- **Var:** `RenderProbe.java` rad 99–101 och 172–206.
- **Varför:** Vid kanten hämtar förvrängningen färg utanför bilden, och hur det ser ut (utdragna kantbildpunkter eller upprepning) har ingen sett. Kravrevisorn har påpekat detsamma om åtta fronter.
- **Åtgärd:** Spara en bild ur mätningen med åtta fronter, och lägg till en front över bildkanten, senast i W4. Gärna samtidigt som B1 rättas.

### N5. `renderProbe` renderar inte om när bilderna redan finns (Notering)

- **Vad:** `./gradlew :client-gdx:renderProbe` svarade `UP-TO-DATE` och ritade inget. Med `--rerun` ritades bilderna om.
- **Var:** `client-gdx/build.gradle.kts` rad 39–40; steg 1 i `.claude/agents/bildgranskare.md`.
- **Varför:** Indata (klassväg och shaderfiler) är rätt angivna, så det är inget fel i bygget. Men den som följer rolldefinitionen ordagrant tittar på äldre bilder utan att veta det, och ett byte av grafikdrivare eller system räknas inte som ändrad indata.
- **Åtgärd:** Skriv `--rerun` i rolldefinitionens steg 1, eller låt uppgiften alltid köras.

### N6. Referenserna committades före granskning (Notering)

- **Vad:** `world.png` och `chain.png` lades in i `baaa757` innan någon `bildgranskare` sett dem (kravrevisorns N3). De är nu granskade och godkända här, med förbehållet i B1.
- **Varför:** `CLAUDE.md` kräver godkännande före commit.
- **Åtgärd:** `screen.png`, eller de tre nya bilderna efter B1, läggs in i en egen commit av typen `golden` som hänvisar till den här rapporten.

## Vad provscenen inte kan visa

Följande punkter på min lista går inte att bedöma förrän spelgrafik finns. Inget av dem är visat i W0.

| Punkt | Krav | Varför det inte går nu |
|---|---|---|
| Egna skeppet och dess riktning syns vid minsta zoom | FX_R08.10 | Ingen kamera, ingen zoom, ingen ring med riktningspil. Triangeln är 145 bildpunkter lång. |
| Spelare och lag skiljs åt med färg och form | FX_R14.19 | En enda triangel. Scenen har tre färger utöver svart, så gränsen på åtta grundfärger prövas inte. |
| Skepp och skott ovanpå partiklar och rök | FX_R14.17 | Inga partiklar, ingen rök, inga skott. Det enda som syns om ritordning är att triangeln täcker rutnätet. |
| Allt i världen förvrängs | FX_R14.03, första delen | Bara rutnät och en triangel finns. Triangeln ligger innanför fronten och rubbas knappt (nosen en bildpunkt). Ingen bild visar ett föremål mitt på fronten. |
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
2. Att bilden är rättvänd i fönstret. Med dagens scen syns bara vänster och höger (nosen åt höger); se B1.
3. Att fronten växer jämnt utåt utan hack, ryck eller revor, och att rutnätet återgår till rakt bakom den.
4. Om de tunna linjerna flimrar eller pärlar sig när fronten passerar (N1), och om det stör.
5. Vad som syns när fronten når fönstrets kant (N4).
6. Att bilden följer med när fönstret ändrar storlek och sidförhållande, utan att bli utdragen på ett sätt som stör.
7. Om glöden uppfattas som glöd eller bara som en ljusare bild (N2).
8. Att bildfrekvensen är jämn. Mätningen på 0,67 ms gäller en nästan tom scen.
