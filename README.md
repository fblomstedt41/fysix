# Fysix 2

Ett 2D-spel där man flyger ett skepp med rotation och dragkraft i en värld av planeter, månar och väggar, med gravitationen som huvudmekanik. Skrivet i Java 21 med libGDX. Efterföljare till Fysix från 2007–2010.

Spelet byggdes i vågor, W0 till W9b, och lämnas nu ut som **release 1.0.0**. Vågorna stängs inte var för sig utan av en gemensam releasegrind, `docs/release/1.0/grindrapport.md`, där beställaren spelar releasens paket och skriver under. Releasen är ett paket för macOS på Apple silicon, `Fysix2-1.0.0-macos-arm64.zip`, med spelet, en handbok på svenska och engelska (`docs/handbok/`), licenserna och versionsanteckningarna (`docs/release/1.0/versionsanteckningar.md`). Paketet är signerat ad hoc men inte med ett utvecklarcertifikat och inte notariserat; handboken visar hur man öppnar det första gången. Nätverksspel (W10) och versioner för Windows och Linux kommer efter releasen, på beställarens beslut 2026-12-21. Ingen handkontroll är prövad med riktig hårdvara.

<!-- INTEGRATÖREN: skriv releasens slutliga läge på raden nedan (grindens utfall, underskriften, taggen v1.0.0, zip-filens SHA-256). -->
**Releasens slutliga läge:** _fylls i vid releasegrinden._


## Det här fungerar

Bara sådant som en testkörning eller en människa har visat står här. Bevisen finns i `docs/krav/matris.md` och `docs/waves/`. Genomgången av alla krav 2026-12-01 (`docs/krav/audit-2026-12-01.md`) fann luckor i bevisen för 40 krav som stod som klara. Efter rättningarna och kravrevisorns omgranskningar var 36 av dem visade igen vid W4:s granskning; fyra är `pågår` (FX_R04.18, FX_R04.22, FX_R08.03, FX_R18.11). Vid W4-grindens granskning (`docs/waves/W4/krav.md`) gick 18 krav tillbaka till `pågår` för att deras bevis var ofullständiga; några är visade igen efter nya tester, resten står i `docs/waves/W4/grindrapport.md`. Vid W5-grindens granskning (`docs/waves/W5/krav.md`) fann kravrevisorn sex klara krav bara delvis visade; fyra är visade efter nya tester och två är `pågår` i väntan på beställarens svar. Raderna nedan är rättade där de sade för mycket.

| Våg | Vad | Bevis |
|---|---|---|
| W0 | Bygget, kontrollerna vid varje commit och kravspårningen | `./gradlew check`; `tools/hooks/test-hooks.sh` |
| W0 | Ritkedjan: värld, förvrängning och glöd till en bild i minnet, som sedan presenteras med gränssnittet ritat sist och oförvrängt | Bildtesterna i `client-gdx` (`./gradlew check`) |
| W0 | Ett fönster med provscenen och en tryckvåg som breder ut sig | `./gradlew run`; sett och godkänt av beställaren 2026-11-28 |
| W1 | Simuleringen: gravitation, kroppar i banor, krockar utan tunnling, skeppets styrning, samma förlopp vid samma indata. Undantag: ett föremål som en måne i rörelse trycker mot en vägg hamnar inne i månen (W1-fråga 15 d, obesvarad) | Testerna i `sim` (`./gradlew quick`) |
| W1 | Banor och avstämningsvärden i JSON, med fel som anger fil och fält. | Testerna i `format` |
| W1, W4 | Matchslinga i fast takt; inspelning av flyglabbets flygningar och av dueller, som spelas upp till samma slut och vägrar en annan programversion, bana eller data. Programversionen är releaseversionen och den commit bygget gjordes från, till exempel `1.0.0+693c59f25e5f`, och eftertexterna visar den (`docs/adr/0136`) | Testerna i `session`, `client-core` och `desktop` |
| W1, W5 | Fysiken mätt i 17 uppställda scener mot startvärdena i kapitel 21 (nio sedan W1, fler i varje våg sedan): alla mätningar som rör krav håller; avvikelser från riktvärden redovisas | `./gradlew labb` skriver `build/labb/rapport.md` |
| W1 | Flyglabbets logik utan fönster: kamera, motorstoft, stjärnbakgrund, reglagepanel där varje rad går att ändra, fel som stoppar labbet med filens namn, inspelning av varje flygning | Testerna i `client-core`, mot de medföljande filerna |
| W1 | Samma logik ritad genom ritkedjan till bilder | Bildtesterna i `client-gdx` (`./gradlew check`) |
| W1 | Flyglabbet i fönster: flugit av beställaren 2026-11-28 | `docs/waves/W1/grindrapport.md`; hur det kändes är till största delen obesvarat |
| W2 | Landning, mjukt fartak, banprognos, slungbonus, klämning, sandlådans kommandon | Testerna i `sim`; `./gradlew labb` |
| W2 | Automatisk zoom, riktningsring, flyghjälp, sandlåda i flyglabbet | Testerna i `client-core`; bildtesterna i `client-gdx` |
| W2 | Banformat version 2 och avstämningsformat version 2; filer i version 1 läses in och förs över | Testerna i `format` |
| W3 | Skeppsklasser, vapen, regeluppsättningar (Modern, Klassisk), banformat 3 och inställningar som datafiler. Att spelet använder varje värde i vapnets och skeppsklassens filer är inte visat | Testerna i `format` |
| W3 | Kanon, skott i gravitationen, sköld, skrov, energi, skada av skott, väggar och krockar, dödliga väggar, återuppståndelse med skydd, liv, duellens slut, efterbrännare, broms | Testerna i `sim` |
| W3 | Krockar mellan skepp: ett skepp som trycker ett annat flyttar båda, skepp i rad eller i en hög mot en vägg sjunker inte in i varandra, och inget skjuts genom en vägg | Testerna i `sim` (`DamageTest`) |
| W3 | Paus, spelhastighet, statistik per spelare, serier | Testerna i `session` |
| W3 | En enkel bot som undvek kroppar och sköt, ersatt i W6 av duellboten nedan; tre duellbanor; 1 000 botmatcher där inget tal blir ogiltigt, inget skepp hamnar i en vägg och varje match slutar senast vid sin tidsgräns | Testerna i `ai`; `./gradlew soak` skriver `build/soak/rapport.md` |
| W3 | Menyer, uppställning, paus, resultat, inställningar, tangentval per spelare på tangentbord, tangenttestare, delad och gemensam kamera, HUD, ljudstyrning | Testerna i `client-core`, genom en skriptad körning från huvudmenyn genom en duell och tillbaka. Att fönstret avslutas när spelaren väljer Avsluta är inte prövat genom fönstret |
| W3 | Spelets skärmar ritade: meny, uppställning, delad duell, paus, duell i en ruta | Bildtesterna i `client-gdx`, mot referenser godkända av `bildgranskare` |
| W3 | En duell mellan två botar i det riktiga fönstret med ljud i en minut, utan loggade fel | `./gradlew :desktop:smoke` skriver `build/smoke/rapport.md` |
| W4 | Tryckvågor, explosioner med splitter, motorstrålen, asteroider, bomben, krockar med lösa föremål, och taken för nivå A och B, med en stegtid under 4 ms | Testerna i `sim`; `./gradlew perf` |
| W4 | Vågornas ringar, explosionernas blixt och rök, skärmskak, sköldmärken, radar och kantpilar. Att åtta ringar böjer bilden samtidigt visar ingen bild | Testerna i `client-core`; bildtesterna i `client-gdx` |
| W5 | Banans värld: kant (vägg, runtgång, mjuk gräns), motstånd, bränsle, lägen och gravitationens roll; väggmaterial; gravitationspunkter, plattor, zoner och portar. Banformatet vägrar tal som spelet inte kan hålla, och simuleringens kontroll en runtgång eller port som skulle föra ett skepp in i en vägg | Testerna i `format` och `sim` |
| W5 | Loppet på tid och först i mål, för en till fyra: portar i ordning, ett förstört, torrt eller vilset skepp tillbaka vid senaste porten med tidstillägg, bästa tider per bana och regeluppsättning | Testerna i `sim` och `client-core` |
| W5 | Utrustning och ammunition väger, och lasten väljs i menyn | Testerna i `sim` och `client-core` |
| W5 | Spelarens egna filer i hemkatalogen: inställningar, rekord, profiler och egna banor; en trasig fil flyttas undan eller nämns, och spelet startar ändå | Testerna i `client-core` och `desktop` |
| W5 | Gränssnittets texter på svenska och engelska. Sedan W9 har de medföljande banorna och regeluppsättningarna engelska namn på engelska; uppdragens namn och genomgångar är svenska (`docs/adr/0103`) | Testerna i `client-core` och `archtest` |
| W5 | Tio banor: fem duellbanor, två av dem grottor, och fem loppbanor, en av dem 100 000 e bred. Alla klarar kontrollen, öppnas i editorn, och loppboten tar sig i mål på alla fem | Testerna i `client-core`, `ai` och `editor-core` |
| W5 | Editorns logik: dokument med 500 steg ångra, varje fälts beskrivning, enhet och förval, kontrollen, spegeln, gravitationsfältet och banprognosen, föremålslistan; och fönstrets logik: verktyg, paneler, översiktskarta, tangenter, provspel | Testerna i `editor-core` och `client-core`. Om en bana kan byggas på en kvart utan hjälp är inte prövat av någon människa |
| W6 | Stjärnor, kanontorn som siktar och leder sitt skott, plock, explosiva behållare och minor som utlöser varandra | Testerna i `sim`; `./gradlew labb` |
| W6 | Botar med prioritetsordning (undvik krock, undvik skott, tanka och laga, uppgift eller anfall, patrullera) i tre svårighetsgrader: den svårare slår den lättare i mer än hälften av matcherna, och ingen skjuter på ett skyddat skepp | Testerna i `ai`; `./gradlew :ai:slowTest` |
| W6 | Datorstyrda skepp i banan med beteende (följ väg, vakta zon, eskortera, jaga, fly), fiendetyperna drönare, jaktskepp, bombare och minläggare, och läget Vågor med banan Vågbrytaren. En spelare som strandat utan bränsle kommer tillbaka, och alla 24 vågmatcher i fiendernas stege slutar, vunna eller förlorade. Om Vågor är roligt är inte prövat av någon människa | Testerna i `format`, `sim`, `ai` och `client-core`; `./gradlew :ai:slowTest` |
| W6 | Editorns verktyg för vägar, grupper och vågor, och ett skepps beteende valt med det det nämner | Testerna i `editor-core` och `client-core`. Att verktygen går att förstå utan hjälp är inte prövat av någon människa |
| W7 | Uppdrag: mål, händelser med utlösare, villkor och åtgärder (den som byter musik kom med W9, `docs/adr/0101`), räknare, flaggor, tidräknare, kontrollpunkter (var skeppet börjar från en är beställarens fråga), vinst och förlust; stjärnor efter tid, bränsle och skada; kampanjer som öppnar uppdrag, och framsteg per spelare | Testerna i `sim`, `format`, `session` och `client-core` |
| W7 | Dörrar som ett uppdrags händelser öppnar och stänger, föremål som är ankrade eller ställs tillbaka, last och vajer | Testerna i `sim`; `./gradlew labb` |
| W7 | Övningsuppdraget och kampanjen Stjärnvägen med tio uppdrag i två grenar efter Budet. Varje uppdrag vinns av en skriptad pilot med tre stjärnor, genvägarna som granskningarna hittat är stängda och prövade utom de som `docs/adr/0077` säger bevakas, och en kaoskörning finner inget uppdrag som låser sig. Att en människa klarar dem, och att övningen lär ut, är inte prövat | Testerna i `client-core`; `./gradlew :client-core:slowTest` |
| W7 | Uppdragseditorn och kampanjverktyget: formulär, kontrollen, provspel med panel, en händelse utlöst för hand, provspel från en kontrollpunkt. Att en människa bygger ett uppdrag i fönstret är inte prövat | Testerna i `editor-core` och `client-core`; bildtesterna i `client-gdx` |
| W7 | Meddelandetavlan, kartan, flygkonst, ett uppdrags menyer (börja om, försök igen, nästa uppdrag), stjärnornas gränser, och listor som får plats i fönstret från 1024 × 640 | Testerna i `client-core`; bildtesterna i `client-gdx` |
| W8 | Lagspelen Strid, Erövra flaggan, Samlarkamp, Boll och Håll zonen, för två till sexton (Samlarkamp och Håll zonen till åtta), med tidsgräns, poänggräns per läge och lag; lediga platser fyllda av namngivna botar. Ett skepp som blir torrt i ett lagspel kommer tillbaka och släpper sin last | Testerna i `sim`, `ai` och `client-core`; `./gradlew soak` spelar 1 200 lagmatcher utan problem. Om lägena är roliga, och om botarnas lag är jämna mot en människa, är inte prövat av någon människa |
| W8 | Skeppsklasserna Scout, Fighter, Bomber och Defender, minst 25 % isär i acceleration eller vridfart; vapnen spridare, raket, målsökande robot och laser; förmågorna hopp och sköldpuls. Varje par av klasser vinner 35–65 % av sina dueller med spelets neutrala bot; för varje namngiven bot gäller det inte | Testerna i `sim` och `ai`; `./gradlew :ai:slowTest`; `./gradlew labb` |
| W8 | Moderskeppet med delar som slås ut var för sig, torn och hangar; uppdrag för två till fyra spelare; atmosfär runt en kropp | Testerna i `sim`, `format` och `client-core`; bildtesterna i `client-gdx` |
| W8 | Ranglista, turnering och botarnas personligheter; en handkontroll når varje handling en spelare på tangentbordet har. Handkontroller är inte prövade med riktig hårdvara | Testerna i `format`, `ai` och `client-core` |
| W9 | Spelet som paket med egen Java för macOS: `Fysix2.app`, cirka 65 MB, varav Java 51 MB, och som zip cirka 47 MB (`docs/waves/W9/grindrapport.md`, tillägget 2026-12-19; `docs/adr/0102`). Paketet startar från en tom katalog och når huvudmenyn utan loggade fel, senast 2,95 s efter starten på `76fffde8` (FX_R19.04: högst 5 s); första starten efter ett nytt bygge och en hårt belastad dator kan ge mer. Med release 1.0 har paketet en egen ikon, versionen 1.0.0, tredjepartslicenserna och en logg och inspelningar i `~/.fysix2` (`docs/adr/0136`). Signerat ad hoc, inte notariserat. Bara byggt och startat på byggarens Mac; att det går på en annan dator är releasegrindens kontroll, och Windows och Linux är varken byggda eller körda | `./gradlew :desktop:packageCheck`; `./gradlew :desktop:releaseZip` |
| W9 | Bildtiden i stressbanan i 1920 × 1080: inom gränsen, 0,04 % av bildrutorna över 16,7 ms (högst 1 %), 4 av 10 174 bildrutor på en minut, 169,5 bilder per sekund utan bildsynk; mätt på byggarens M1 2026-12-19 på `76fffde8`, med W9:s glöd, ljus, stjärnstoft och nät, en körning med editorn öppen (`docs/waves/W9/grindrapport.md`, tillägget 2026-12-19). En mätning, inte ett test | `./gradlew :desktop:frameTime`; `docs/adr/0102` |
| W9 | En världsvåg som ett uppdrag utlöser och som når hela banan; en tryckvågs knuff dämpas bakom väggar och kroppar; lösa föremål roterar och får vridning av krockar. Uppdraget Flykten sist i Stjärnvägens vajergren: stjärnan exploderar efter 6,5 sekunder och vågen jagar skeppet ut; vunnet av en skriptad pilot med tre stjärnor, och vägen runt utanför stjärnans drag, att vänta och att rida på vågen är prövade och förlorar. Hur vågen ser ut och om Flykten är rättvis och begriplig för en människa är inte prövat | Testerna i `sim` och `client-core`; `docs/adr/0104` |
| W9 | Det nya utseendet efter beställarens val 2026-12-20 (typsnitt 5 och skiss B, cockpit, `docs/adr/0123`): Audiowide i rubriker, menyrader och visningen, Titillium Web i längre text; menyer i paneler med den valda raden tydligt upplyst (`0125`); visningen med runda mätare för skrov, sköld, energi och bränsle (`0126`), sedan en smal panel med livet som små skepp, en list med ikoner under den och målet en gång i en ruta överst i mitten (`0130`); radarn som rund skärm med svep och kartvyn med ram och teckenförklaring (`0127`); resultat, turnering och ranglista i riktiga kolumner (`0128`); en bild av banan eller skeppet bredvid uppställningen (`0129`). Fit-testet går igenom skärmarna i 1280 × 720 och 1024 × 640 på svenska och engelska vid 100, 150 och 200 % text och finner inget som inte får plats. Med fyra spelare i en gemensam vy i 1024 × 640 vid 200 % text ligger målrutan över en panel (`0130`). Om det är snyggt och lättläst har ingen människa avgjort | Testerna i `client-core`; bildtesterna i `client-gdx`, mot referenser godkända av `bildgranskare` (`docs/waves/W9/bilder-runda-3.md` till `-8.md`) |
| W9b | Sidomotorer som skjuter skeppet åt sidan och vrider det som bieffekt (spanaren har dem); regeluppsättningen `Riktad sköld` med sköld i fyra delar som slås ut var för sig; regeluppsättningen `Bara laser` där varje spelares eget skepp bara har laser och en träff förstör det; ett moderskepp och dess torn följer inte regeluppsättningen (`docs/adr/0117`) | Testerna i `format`, `sim` och `client-core`; bildtesterna i `client-gdx`. Hur det känns och syns i spel är inte prövat av någon människa |
| W9b | Maskhål i par som flyttar föremål till den andra öppningen med bibehållen fart, och väggar som nöts bort bit för bit av skott, explosioner och skepp, i banformat 10 och i banornas editor. Ingen medföljande bana har dem än | Testerna i `format`, `sim`, `editor-core` och `client-core`; `./gradlew labb`; bildtesterna i `client-gdx`. Ingen människa har flugit dem |
| W9b | Moderskepp för två i Strid på banan Moderskeppen: en styr, en sköter tornen; motståndarlagets botar går på ett bemannat moderskepp; en inspelning spelas upp till samma läge | Testerna i `sim`, `ai` och `client-core`. Om två personer kan och vill flyga det ihop är inte prövat |
| W9b | En editor för egna skeppsklasser: form, värden och gränser i skeppsformat 6; en egen klass sparas, läses och flygs | Testerna i `format`, `editor-core` och `client-core`. Att en människa bygger en klass i fönstret är inte prövat |
| W9b | Botar som på svåraste nivån slungar sig runt kroppar och siktar förbi eller runt en planet; lägre nivåer gör det inte | Testerna i `ai`, med en uppmätt serie i `./gradlew :ai:slowTest`. Träffar med krökta skott visas bara i en uppställd scen, inte i serien (`docs/waves/W9b/grindrapport.md`). Ingen människa har sett boten slunga sig eller sikta runt en planet |

W2 i fönster är startat av byggaren 2026-11-29 och gick i 14 sekunder utan fel enligt loggen; det avbröts utifrån, så ingen flygning sparades. W3 i fönster är startat av byggaren 2026-11-30 och stod i huvudmenyn i knappt 30 sekunder utan fel; röktestet gick igen efter grindens rättningar (`58efdfd`) utan fel. W4 och W5 i fönster: röktestet körde en duell mellan två botar i en minut utan loggade fel, senast vid W5-grinden (`6f4bf51`: huvudmenyn efter 2,3 s, duellen 0,04 s efter tangenten). Editorns fönster och loppen är bara ritade till bilder och prövade genom logiken, inte spelade i fönstret. Ingen har sett det eller hört ljudet, och ingen handkontroll är prövad. Hur zoomen, flyghjälpen, sandlådan, duellen och ljuden känns och låter står därför inte i tabellen.

Allt är prövat på macOS med Apple M1. Windows och Linux är inte prövade.

## Bygga och köra

Kräver en Java-installation som Gradle kan starta med (prövat med Java 24); Java 21 för själva bygget hämtas automatiskt om den saknas.

```
./gradlew run            starta spelet. Menyerna: pilarna, Enter, Esc. I duellen flyger
                         spelare 1 med pilarna, punkt skjuter, minus fäller bomb, komma är
                         efterbrännare; spelare 2 med W A S D, vänster Shift skjuter, R fäller
                         bomb, Q efterbrännare. (På ett svenskt tangentbord kan minus ligga på
                         tangenten märkt +; det är inte prövat.)
                         Esc pausar. Tangenterna går att ändra under Inställningar.
                         Flyglabbet nås från huvudmenyn: pilar, Z/X zoomar, H flyghjälp,
                         1 föremål, 2 explosion, Tab reglagen, R börjar om, F helskärm,
                         Esc tillbaka till menyn. Varje flygning sparas i flygningar/
                         (från paketet i ~/.fysix2/flygningar/, med loggen i ~/.fysix2/logs/)
./gradlew labb           kör fysiklabbet; rapport och diagram i build/labb/
./gradlew :desktop:appImage      bygg spelet med egen Java för det här systemet i
                         desktop/build/package/image (på macOS Fysix2.app); osignerat
./gradlew :desktop:packageCheck  starta paketet och kontrollera att huvudmenyn nås inom 5 s
                         utan loggade fel; rapport i build/package-check/report.md (vaken skärm)
./gradlew :desktop:releaseZip    gör releasen: desktop/build/release/Fysix2-1.0.0-macos-arm64.zip
                         med paketet, handboken, licenserna och versionsanteckningarna, och
                         dess SHA-256 bredvid; packar upp den och startar spelet ur den (vaken skärm)
./gradlew :desktop:frameTime     mät bildtiden i stressbanan (FX_R19.01) i 1920 × 1080 en minut;
                         rapport i build/frame-time/report.md (vaken skärm, inget annat igång)
./gradlew soak           1 000 botmatcher; rapport i build/soak/rapport.md
./gradlew sounds         gör ljudfilerna ur parameterfilerna i assets/sounds/
./gradlew quick          det varje commit måste klara: format, snabba tester, arkitektur, krav
./gradlew check          quick + långsamma tester + bildtester (kräver vaken skärm)
./gradlew spotlessApply  formatera koden
./gradlew kravGenerate   uppdatera kravmatrisen och tabellerna i kravspecifikationen
tools/hooks/install.sh   slå på commit-krokarna (en gång efter kloning)
tools/hooks/test-hooks.sh  visa att krokarna avvisar det de ska
```

## Hitta rätt

| Vill du | Läs |
|---|---|
| veta vad spelet ska bli | `docs/krav/kravspecifikation.md` |
| veta i vilken ordning det byggs och hur det verifieras | `docs/genomforandeplan.md` |
| se vilka krav som är klara och vilka tester som visar dem | `docs/krav/matris.md` |
| förstå modulerna och gränssnitten | `docs/arkitektur/` |
| veta varför något är som det är | `docs/adr/` |
| se vad som hände i en våg | `docs/waves/W<N>/` |
| spela spelet, eller se vad release 1.0 innehåller | `docs/handbok/`, `docs/release/1.0/` |
| arbeta i repot | `CLAUDE.md` |

## Struktur

```
format/      dataformat (ren Java)
sim/         simuleringen (ren Java)
ai/          botar (ren Java)
session/     matchslinga, repris, statistik (ren Java)
client-core/ spelets flöde, menyer, kamera, HUD, reglage, ljudstyrning, editorns fönster som logik (ren Java)
editor-core/ banredigerarens logik utan fönster (ren Java)
testkit/     testhjälp: kravmärkning
kravtool/    kravspårning: matris och kontroll
lab/         fysiklabbet: scener som mäter simuleringen
archtest/    arkitekturregler
client-gdx/  ritkedja, ritning av ritlistan, text, ljud, handkontroller, editorns fönster i scene2d (libGDX)
desktop/     programmets fönster (libGDX)
assets/      shaders, data, banor och ljud
docs/        krav, plan, beslut, arkitektur, vågrapporter, underlag
tools/hooks/ commit-krokar
.claude/     granskningsagenter och färdigheten /vaggrind
```

Fler moduler tillkommer i den våg som först behöver dem; se genomförandeplanen.
