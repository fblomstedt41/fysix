# Grindrapport W2 Flyglabb B och Sandlåda

Closed by release 1.0's gate: `docs/release/1.0/grindrapport.md` (`docs/adr/0131`).

Datum: 2026-11-29. Granskad commit: `3f9da12`. Dator: Apple M1, macOS, 2560 × 1600.

**Läge: byggd och granskad i två omgångar; inget hinder kvar hos någon granskare. Den mänskliga kontrollen är obesvarad.** Bygget fortsätter med W3 enligt byggarens läsning av beställarens besked efter W1 ("bygg klart allt, detta funkar bra!"); läsningen ligger själv bland frågorna till honom. Taggen `wave-2` sätts inte förrän han har svarat; det som bara en människa kan bedöma står nedan som obekräftat.

Allt nedan är kört av den AI-agent som byggde vågen, om inget annat sägs.

## Grindsviten

Körd från en ren klon av `3f9da12`, utan byggcache (`./gradlew check labb --no-build-cache --rerun-tasks`).

| Svit | Tester | Överhoppade | Fel |
|---|---|---|---|
| `sim` | 103 | 0 | 0 |
| `client-core` | 69 | 0 | 0 |
| `client-gdx` – bildtester (`renderTest`) | 26 | 0 | 0 |
| `format` | 20 | 0 | 0 |
| `session` | 20 | 0 | 0 |
| `archtest` | 20 | 0 | 0 |
| `kravtool` | 13 | 0 | 0 |
| `lab` | 12 | 0 | 0 |
| `client-gdx` – snabba tester | 9 | 0 | 0 |
| `testkit` | 3 | 0 | 0 |
| **Summa** | **295** | **0** | **0** |

- `kravCheck`: 409 krav, 55 klara, 71 åberopade av tester.
- `./gradlew labb`: 29 av 29 kravmätningar håller; 5 av 5 riktvärden inom tolerans. Tillståndssumman efter labbets tvåminutersflygning är `0xa7557bfa3670c6d4`, samma i repot, i den rena klonen och i fysikgranskarens två körningar.
- `tools/hooks/test-hooks.sh`: 34 kontroller, alla godkända.
- Stegtid med 200 kroppar och 200 fria föremål: 0,44 ms i snitt i en lugn körning (0,25 ms vid W1), upp till 1,9 ms när annat körde samtidigt. FX_R19.02 kräver högst 4 ms vid full last och prövas i W4.
- Bildtid för ritkedjan med åtta vågfronter i 1920 × 1080: 0,62 ms.
- Fönsterprogrammet startat av byggaren 2026-11-29 och gick i 14 sekunder utan fel enligt loggen (117 bilder per sekund).

## Kravmatrisen

18 krav i vågen. Se `docs/krav/matris.md` och `omfang.md`.

| Läge | Antal | Krav |
|---|---|---|
| Klara, visade av tester | 13 | FX_R02.15, 04.14, 04.21, 04.26, 04.27, 08.03, 08.05, 08.06, 08.08, 08.09, 08.10, 09.13, 16.02 |
| Preciserat av byggaren, väntar på beställarens besked | 1 | FX_R04.15 (fartaket) |
| Större än vågen | 4 | FX_R02.11, 04.28, 08.02, 16.03 |

Därtill blev två krav från W1 klara i den här vågen: FX_R08.18 (skeppet i mitten, beställarens eget önskemål) och FX_R11.14 (en verklig äldre version av banformatet förs över). FX_R08.01 är struket och ersatt av FX_R08.18.

`kravrevisor` bedömer efter andra omgången alla 15 krav han granskade som visade, inget delvis och inget utan bevis.

## Granskarna

| Granskare | Första omgången (`1974bc3`) | Andra omgången | Rapport |
|---|---|---|---|
| `arkitekturvakt` | 0 Hinder, 4 Brister | Inte omgranskad. Bristerna är åtgärdade (avstämningsformat 2, kontroll av värden) eller beslutade i `docs/adr/0020` (frysningen av `DrawList` flyttad till W3; delningen av `World` och `LabSession` först i W3) | `arkitektur.md` |
| `kravrevisor` | 1 Hinder, 6 Brister | `b2d8862`: hindret kvar tills referensbilderna byttes (gjort i `49ab87b`), tre små brister (rättade i `5a56707`). "När H1 är stängt finns inget hinder kvar" | `krav.md` |
| `flyglabb-domare` | 0 Hinder, 2 Brister | `b2d8862`: B1 åtgärdad, B2 delvis, ny brist B3 (rättad i `3f9da12`, med granskarens eget fall som test). "Grinden kan för min del passeras" | `flyglabb.md` |
| `bildgranskare` | 0 Hinder, 4 Brister; `lab-screen.png` avslagen | `b2d8862`: alla fyra åtgärdade; `lab.png`, `lab-wide.png`, `lab-screen.png` och `lab-start.png` godkända som referenser (inlagda i `49ab87b`) | `bilder.md` |
| `spelprovsledare` | Protokoll skrivet; tre brister (slungbonusen syns inte, ingen trång gång, programmet inte startat) | Alla tre åtgärdade i `b2d8862` | `spelprov-protokoll.md` |

Andra omgången kördes på modellen Opus, eftersom användningsgränsen för Fable nåddes mitt i den. Granskarna började då utan minne av första omgången och läste sina egna rapporter.

## Öppna punkter

1. **Ingen människa har sett W2 i rörelse:** zoomen, flyghjälpen, landningen, slungbonusen, sandlådan, den trånga gången.
2. **Efter W1-beskedet sparades fem flygningar** 2026-11-28 kl. 22:20–22:21, sammanlagt cirka en minut, utan reglageändringar. Vilken version av programmet som kördes då går inte att säga säkert; W2 var inte committat än.
3. **`World` och `LabSession` delas i W3:s första commit**, innan vapen, sköld och fler skepp läggs till (`docs/adr/0020`).
4. **`DrawList`, `RenderStage` och `FrameContext` fryses vid W3-grinden** i stället för nu, när färger för spelare och lag, linjebredd per form, fylld polygon och ett lager som inte förvrängs är avgjorda.
5. **Klämning ger många händelser** (krockar, och ett skepp som släpper och landar igen upp till 540 gånger per passage) och kan rapportera `Crushed` mellan två kroppar trots att det finns plats (`flyglabb-domare` N14, N15). Det spelar roll när krockar ger skada i W3 och landning tankar i W5.
6. **Att landa på en måne i rörelse är svårare** sedan farten längs ytan räknas: utan styrning landar skeppet i 2 av 8 lägen, mot 6 av 8 förut (`flyglabb-domare` N16). Om det känns rätt kan bara en provflygning avgöra.
7. **Texten krymper inte under 720 bildpunkters höjd**, så panelen och hjälpraden kan krocka i ett mycket lågt fönster (`bildgranskare` N12).
8. **Bara macOS på Apple M1.** Ingen fjärr och inget automatiskt bygge.
9. **Taggen `wave-0`** är inte satt, och `wave-2` sätts inte förrän beställaren svarat.

## Den mänskliga kontrollen

Protokollet står i `spelprov-protokoll.md`: fyra uppdrag på fem minuter, fem frågor om flygningen och tre besked som går att ge när som helst. Start med `./gradlew run` i katalogen `fysix2`, avsluta med Esc.

| Fråga | Krav |
|---|---|
| Kändes kameran bra nära en planet, nära väggar och i den trånga gången, och var skeppet lagom stort? | FX_R08.02, 08.03, 08.05 |
| Kändes slungan runt "jätten" som en vinst? | FX_R04.14 |
| Hjälpte flyghjälpen: linjen framåt, pilarna, pil ned för att bromsa? | FX_R02.15, 16.02, 16.03 |
| Gick det att landa, och kändes det rätt att skeppet sitter fast tills du gasar? | FX_R02.11, 04.27 |
| Vad saknade du mest, eller störde dig mest på? | – |

Besked som inte kräver flygning:

| Besked | Krav |
|---|---|
| Fartaket: ska gasen i fri rymd också kunna ta skeppet över 450 en stund? (förval nej) | FX_R04.15 |
| Blev kameran som du menade: skeppet i mitten, bilden stannar vid banans ytterkant? | FX_R08.18 |
| Preciseringarna: skärmskalan, tangenttryckets fördröjning, klämda föremål, ingen slungbonus efter beröring, landning kräver låg fart längs ytan | kapitel 3, FX_R19.03, 04.18, 04.14, 02.11 |
| Byggarens läsning av "bygg klart allt": vågorna byggs vidare utan att vänta på dig vid varje grind | arbetssättet |

### Beställarens svar

*Inget svar är infört. Svaren förs in här ordagrant, med datum och var de gavs, enligt `docs/adr/0009`.*
