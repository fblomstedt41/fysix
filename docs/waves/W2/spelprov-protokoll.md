# Provflygning W2: kameran, flyghjälpen och slungan

En person provar: du. Högst fem minuter i luften och fem frågor. **Allt här är frivilligt.** Bygget fortsätter oavsett, och det du inte svarar på står kvar som obekräftat tills du säger något. Svara i chatten när och om du vill, till exempel "1 ja, 2 märkte den inte".

**Bestämt i förväg.** "Ja" på fråga 1 och 2 bekräftar det den här vågen ville ha en människas ord på. Andra svar blir förslag till ändringar. Inget svar stoppar bygget.

## 1. Starta och styr

Kör i katalogen `fysix2`, med skärmen tänd: `./gradlew run`

| Tangent | Gör |
|---|---|
| Vänster och höger pil, upp-pil | Svänger, gasar |
| Pil ned | Vänder nosen bakåt mot färdriktningen, så att gasen bromsar |
| Z och X | Närmare och längre bort: din egen zoom ovanpå kamerans |
| H | Flyghjälpen av och på |
| 1 och 2 | Ställer ut ett föremål framför nosen; utlöser en explosion där |
| R, F, Esc | Börjar om; helskärm; avslutar |

Kameran zoomar nu själv: nära en planet visar den hela planeten, och nära en vägg går den närmare. Skeppet är därför ofta litet och har då en grön ring med en pil åt nosens håll. **Håll Z om du vill ha det större.** Flyghjälpen är en svag linje som visar vart du är på väg de närmaste sekunderna, med en ring där den slår i en planet, en ljus pil för farten och en brun pil för gravitationen.

Flygningen sparas av sig själv i `fysix2/flygningar` när du trycker R eller Esc. Avsluta med Esc.

## 2. Prova det här (fem minuter)

1. **Lyft och landa (1 min).** Du står landad på planeten "hemma". Ge ett kort tryck gas och släpp. Fall tillbaka med nosen ut från planeten och utan gas: du studsar kanske ett par gånger, och sedan sitter skeppet fast tills du gasar igen.
2. **Fart, broms och kant (1 min).** Lyft och flyg åt vänster med gasen i botten. Farten stannar strax över 450 och sjunker mot 450 när du är ute ur planetens svaga ring: det är fartaket. Håll pil ned så vänder nosen bakåt, och gasa för att bromsa. Fortsätt till banans vänstra kant: bilden ska stanna där, och skeppet går ut från mitten mot kanten. På vägen, strax nedanför "hemma" till vänster, finns en trång gång mellan två väggar: flyg igenom den och se om kameran går närmare.
3. **Slunga runt "jätten" (2 min).** Flyg åt höger, förbi de blå blocken, mot den stora planeten. Styr så att linjen framför skeppet går tätt förbi "jätten" och inte in i den. Släpp gasen och låt planeten svänga dig runt, gärna ett halvt varv. När du lämnar den får du en knuff framåt: farten uppe till vänster hoppar upp, med som mest 15 %. Ju längre runt du svängde, desto större knuff; rör du ytan blir det ingen. Hamnar du på "jätten": lägg nosen längs ytan och håll gasen inne, eller tryck R.
4. **Sandlådan (1 min).** Tryck 1: en grå ring dyker upp framför nosen och följer med dig. Tryck sedan 2: en explosion där knuffar iväg den, och dig själv bakåt, och en våg går genom bilden. Tryck dem efter varandra, inte samtidigt.

Har du lust till mer: landa på månen som går runt "jätten". Kom ned på den, vänd nosen ut från ytan och släpp gasen. Efter ett par studsar sitter du fast och åker med.

## 3. Fem frågor om flygningen

1. Kändes kameran bra nära en planet och nära väggar: såg du det du behövde, och var skeppet lagom stort? (ja / skeppet för litet / annat: säg vad)
2. Kändes slungan runt "jätten" som en vinst? (ja / märkte knuffen men den var för liten / märkte den inte)
3. Hjälpte flyghjälpen dig: linjen som visar vart du är på väg, pilarna för fart och gravitation, och pil ned för att bromsa? (ja / delvis: säg vad som inte hjälpte / nej)
4. Gick det att landa, och kändes det rätt att skeppet sitter fast tills du gasar? (ja / för svårt att landa / märkte inte när jag hade landat)
5. Vad saknade du mest, eller störde dig mest på? (en mening räcker)

## 4. Tre besked som du kan ge när som helst

De här behöver ingen flygning. Tills du svarar gäller det som står som byggt.

- **A. Fartaket** (följdfrågan till ditt svar B). Som det är byggt tar motorn dig inte över 450 ute i fri rymd. En slunga eller gas nära en planet kan göra det, och då sjunker farten tillbaka mot 450 först när du är ute i fri rymd igen. Ska gasen i fri rymd också kunna ta skeppet över 450 en stund? (nej, behåll som det är / ja)
- **B. Kameran.** Du bad om skeppet mitt i bilden, och att bilden stannar vid en kant. Byggaren har tolkat "kant" som banans ytterkant, inte väggar inne i banan. Blev det som du menade? (ja / nej: säg hur)
- **C. Tre ställen där det byggda skiljer sig från kravets ord**, kvar från förra gången. (1) Lika mycket av världen syns på alla skärmar, oavsett hur många bildpunkter skärmen har. (2) Ett tangenttryck börjar verka inom en sextiondels sekund i stället för en hundratjugondel. (3) Ett föremål som kläms mellan en måne och en vägg flyttas längs väggen dit det finns plats; finns ingen plats blir det kvar inne i månen, och det trycks aldrig genom väggen. Är det okej? (ja / nej: säg vilken)

---

*Du som provflyger behöver inte läsa längre än hit. Här står inga svar och ingen underskrift: de är dina, och förs in ordagrant i grindrapporten först när du har gett dem.*

## 5. Spårbarhet

"Test" betyder att kravet står som klart på tester och att svaret är ett intryck utöver det. "Pågår" betyder att kravet inte är klart.

| Fråga | Krav | Läge |
|---|---|---|
| 1 | Planens fråga för W2: känns kameran bra nära planeten och i trånga gångar? | Väntar på en människa |
| 1 | FX_R08.03, FX_R08.05, FX_R08.06, FX_R08.08, FX_R08.09, FX_R08.10 | Test |
| 1 | FX_R08.02 (automatisk zoom; fiendeskepp, låst mål och uppdragspunkter återstår) | Pågår |
| 1 | Skeppets storlek: W1 fråga 5, obesvarad; beställaren zoomade in till det dubbla i W1 (`docs/waves/W1/grindrapport.md`, Vad inspelningarna visar) | Obekräftat sedan W1 |
| 2 | Planens fråga för W2: känns en slunga som en vinst? | Väntar på en människa |
| 2 | FX_R04.14 (slungbonus) | Test |
| 2 | FX_R01.02 (gravitationen går att utnyttja för att vinna fart), från W1 | Pågår; stöd, inte bekräftelse |
| 3 | FX_R02.15 (flyghjälp och bromstangent), FX_R16.02 (pilar), FX_R04.21 (banprognos) | Test |
| 3 | FX_R16.03 (banprognosen som linje; regeluppsättningen återstår) | Pågår |
| 4 | FX_R02.11 (landning; plattor och skada återstår) | Pågår |
| 4 | FX_R04.26, FX_R04.27 (landning på kropp i rörelse) | Test |
| 5 | Öppen fråga. Fångar också sandlådan, FX_R09.13 (test) | – |
| A | FX_R04.15 (mjukt fartak), preciserat av byggaren; `docs/adr/0016`; `omfang.md`, "Preciserat av byggaren" | Pågår |
| B | FX_R08.18 (skeppet i mitten, bilden stannar vid banans ytterkant); `docs/adr/0015` | Test; tolkningen av "kant" obekräftad |
| C | (1) enheterna i kapitel 3 och `docs/adr/0011`; (2) FX_R19.03; (3) FX_R04.28 och undantaget från FX_R04.18 (`docs/adr/0016`, Klämning) | (2) och FX_R04.28 pågår; W1 fråga 15 b, c och d, obesvarade |

Så läses svaren:

- Planens två frågor är bekräftade bara om svaret på fråga 1 respektive 2 är "ja". Alla andra svar, och uteblivna svar, betyder obekräftat.
- Banan fick en trång gång (140 e) efter att protokollet skrevs (fynd 2 nedan, rättat i commit b2d8862, `docs/adr/0020`). Ett "ja" på fråga 1 täcker då också kameran i en trång gång.
- Besked A: "nej, behåll som det är" bekräftar både förvalet och det byggda fartaket som frågan beskriver det. "Ja" betyder att FX_R04.15 byggs om.
- Besked C, punkt 3, kan inte inträffa i den medföljande banan, så beställaren kan inte ha sett den. Ett "ja" till den ges utan egen kontroll och ska föras in så (`docs/adr/0009`). Punkt 1 är omformulerad från W1 ("zoom 1 betyder 720 enheter på höjden"), eftersom zoomen inte längre är fast; saken är densamma.
- Frågorna 2–13 från W1 ställs inte om här. FX_R01.01, FX_R01.02, FX_R01.06 och FX_R16.07 står kvar som obekräftade.
- De fyra krav som är större än W2 (`omfang.md`) har ingen fråga här. Beställarens "ja" på W1 fråga 14 gällde de arton kraven då.
- Ett allmänt "ja" eller "bygg vidare" täcker inte frågorna.

## 6. Det byggaren inte kan avgöra

- Om kameran visar det man behöver se, och om den zoomar lagom fort och lagom långt.
- Om skeppet är för litet när hela planeten ska synas.
- Om slungans knuff märks och känns som en vinst.
- Om linjen och pilarna hjälper eller stör.
- Om landningen känns rätt, och om man märker att man har landat.
- Hur explosionens våg ser ut.
- Om programmet alls ser rätt ut i fönstret: ingen har startat det efter W1 (`omfang.md`, Inte gjort).

Den som skrev det här protokollet har läst koden och banan och kört flyglabbets logik och simuleringen utan fönster, men har varken startat programmet eller flugit. Det som sägs om vad som syns på skärmen är läst och räknat ur koden, inte sett.

## 7. Till byggaren: vad som är kontrollerat, och fynd

Kontrollerat 2026-11-29 mot commit `1974bc3`. Inget i repot är ändrat utom att den här filen är ny.

**Kört**, med egna program mot de byggda klasserna, utanför repot (`LabSession` i 60 bildrutor per sekund, och simuleringen direkt för att kunna läsa händelserna):

| Påstående i protokollet | Utfall |
|---|---|
| Skeppet står landat på "hemma" | Start i (2500, 4306), nosen upp; orört i 5 s står det kvar och `landed` är sant |
| Kort gas, fall tillbaka, landad efter ett par studsar | 0,5 s gas: första nedslaget 79 e/s, två studsar, landad efter 3,4 s. 1,0 s gas: 160 e/s, två studsar, landad efter 14 s |
| Nosen ska peka ut från planeten | 15° snett: landar. 30° och 60° snett: blir liggande utan att landa. Vänds nosen sedan rätt landar skeppet där det ligger |
| Farten stannar strax över 450 och sjunker mot 450 | Gasen i botten från "hemma": 518 e/s inne i planetens räckvidd; i fri rymd med gasen kvar 512 → 477 e/s på 2,5 s |
| Pil ned vänder nosen bakåt | Färdriktning 14°, nosen −166° efter 1 s. Pil ned och gas: från 192 till under 15 e/s på 0,8 s |
| Knuff från "jätten" | Lyft, över övre blocket, kurs satt, gasen släppt. Vid 250 e/s: +19 till +45 e/s (77° till 180° runt). Vid 350: +13 till +56. Vid 450: +25 till +69, ut ur ringen i 523–530 och 477–479 tre sekunder senare. Kursfönstret mellan krock och ingen knuff är 15–20° brett |
| Loss från "jätten" längs ytan, eller R | Landad på "jätten": gas längs ytan lättar efter 2,4 s, 45° upp efter 2,6 s, rakt upp aldrig på 30 s |
| 1 ställer ut ett föremål, 2 knuffar det | I luften: föremålet 91 → 390 e/s framåt, skeppet 92 → −167 e/s. I samma bildruta: föremålet knuffas inte. 30 föremål och 12 explosioner: labbet går vidare |
| Landa på månen | Släppt 40 e över månen med 120 e/s i sidled mot den: med nosen ut från ytan landad efter 1,8 s och två studsar; sitter kvar efter 20 s; 2 s gas rakt ut lyfter 80–130 e. Med nosen 30° snett eller utan reglage: blir liggande utan att landa |
| Z och X; R och stängning sparar | Z i 0,6 s: 1,0 till 2,0; gränser 0,25 och 8; faktorn ligger kvar efter R. En flygning lämnas vid R och en vid stängning |

**Läst, inte kört:** tangenterna (`desktop/.../Keys.java`), hjälpraden (`client-core/.../internal/LabHud.java`), linjen, pilarnas färger och ringen (`SceneBuilder.java`), att bilden stannar vid banans kant (`Camera.java`), explosionens våg (`LabSession.rings`), att filerna skrivs till `flygningar/`.

**Räknat ur `AutoZoom.java` och `assets/data/tuning.json`:** skeppets längd på skärmen i ett fönster som är 720 högt.

| Nr | Allvar | Vad | Var | Varför det spelar roll |
|---|---|---|---|---|
| 1 | **Brist** | Slungans knuff syns bara som ett hopp i siffran för farten. Inget på skärmen säger att den gavs eller hur stor den var. Den är +13 till +69 e/s i mina passager, det motorn ger på 0,07 till 0,35 s, och över 450 sjunker den undan i fri rymd | `LabSession.noted` (rad 352–356) tar bara emot explosioner; händelsen `SlingBonus` används inte i `client-core`, `client-gdx` eller `desktop` | Planens fråga är om slungan känns som en vinst. Risken är svaret "märkte den inte". Förslag: en rad på skärmen när knuffen ges. Om storleken räcker kan bara beställaren säga |
| 2 | **Brist** | Banan har ingen trång gång. Den smalaste öppningen är porten, 600 e, och kameran börjar gå närmare först inom 320 e från en vägg | `assets/levels/flyglabb.json`; `AutoZoom.wanted` (`camera.openView` 480 delat med 1,5) | Halva planens fråga för W2 ("i trånga gångar") går inte att pröva i den här banan. Protokollet frågar om "nära väggar" och säger att trånga gångar står kvar som obekräftat. Förslag: en gång i labbanan, eller frågan flyttad till den våg som har sådana banor |
| 3 | **Brist** | Programmet är inte startat efter W1 (`omfang.md`, Inte gjort). Fönsterprogrammet har fått nya tangenter och skickar explosionernas fronter till ritkedjan | `desktop/.../Keys.java`; `FlightLab.java` rad 90 | Går det inte att starta är det beställaren som upptäcker det. Förslag: starta det en gång och läs loggen, som inför W1 |
| 4 | Notering | Skeppet är litet i nästan alla lägen: 6 bildpunkter stående på "hemma" (vyn 1 394 e hög), 8 i öppen rymd, 16 intill en vägg, och under 6 nära "jätten", där konturen hålls vid 6 och ringen ritas. I W1 zoomade beställaren in till det dubbla när skeppet var 13 | `AutoZoom.java`; `camera.baseView` 240, `camera.openView` 480, `camera.maxView` 2 400; `docs/adr/0017`, Följder | Det är kapitel 8:s avsikt och noteringen säger det själv. Protokollet sätter Z i fetstil och fråga 1 har svaret "skeppet för litet" |
| 5 | Notering | Inget visar att skeppet har landat. Skillnaden mot att ligga still är att linjen framåt försvinner och att skeppet sitter fast. Ett skepp som kommit till vila med nosen mer än 20° snett ligger olandat tills nosen vänds rätt | `LabSession.scene` (landat skepp har ingen prognos); händelsen `Landed` används inte i klienten | Fråga 4 har svaret "märkte inte när jag hade landat" |
| 6 | Notering | Explosionen når 1 000 e och knuffar allt där, också stenen som går i bana runt "hemma" (kört: stenens fart ändrades från 109 till 242 e/s) och det egna skeppet, som får cirka 255 e/s bakåt | `assets/data/tuning.json`: `blast.radius` 1000, `blast.push` 300, `sandbox.distance` 150 | Efter en explosion vid "hemma" ligger stenen inte längre i bana. R ställer tillbaka den |
| 7 | Notering | Trycks 1 och 2 i samma bildruta knuffas inte det nya föremålet | `LabSession.frame` rad 306–311: båda kommandona går in i samma steg | Protokollet säger "efter varandra" |
| 8 | Notering | Beskeden A–C och frågorna 2–13 från W1 ställs inte som grindfrågor. De fyra krav som är större än W2 har ingen fråga alls | Avsnitt 5 | Vill byggaren ha ett uttryckligt ja till dem behöver det frågas särskilt |
