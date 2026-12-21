# 0121 The customer's answers of 2026-12-19: the W9b decisions before the gate

**Status:** in force. 2026-12-19, wave W9b, before the gate. Written in English at the customer's request. Changes no `api` package and no file format: ten answers keep what is built, and the eleventh is about a proof. It answers the W9b protocol's decisions C1, D4, E2, F1, G1, G4, G6, G9, H1, H3 and H5 (`docs/waves/W9b/spelprov.md`, section 9).

## Context

The W9b protocol marks eleven decisions as wanted before the gate, because each touches a format that freezes there. `0120` records the first, P2. On 2026-12-19 the customer asked the builder to put the questions in the chat, one round at a time, and to make them easy to answer. The builder put the other ten, and H5, in three rounds. Each question was the protocol's question retold in Swedish, with two to four options and a description under each. The customer chose an option, or wrote an answer of their own.

The questions and answers below are copied word for word from the chat. The description of the chosen option is copied too. This note follows `0009`:

- each question and answer is given verbatim;
- nothing is read into an answer beyond what it covers, and each answer says below what it does not decide;
- the customer is told in the chat that the answers are recorded here.

**Every answer was given without the customer's own check** (*utan egen kontroll*, `0009`). The customer had not played W9b and answered on the builder's account of what is built. Each question offered "Avgör efter spelprovet" (decide after the playtest), or for G9 "Visa tabellen först", and the customer chose to answer now. Each question was the builder's retelling, shorter than the protocol's. Where the retelling left a part of the protocol's question out, the answer does not cover that part, and the answer's entry below says so.

**None of these answers is a signature.** No human check of W9b is signed by them. No requirement is set to `klar` by them. No line "godkänt av" is written from them. The protocol's questions 1–5 (section 8), which are about the play, are not answered here.

**An answer can still be changed until the freeze.** The formats freeze when W9b's gate is signed, after W9's (`0120`). If the playtest changes the customer's mind before that, the change needs no new version.

## The answers

### C1. The shield in four parts: a rule set or a class's (`0114`)

> Q: "C1, Riktad sköld: skölden i fyra delar (fram, vänster, bak, höger) är i dag en regel man väljer för hela matchen, så att alla skepp får den. Under den regeln är skeppsklasserna inte jämna: bombaren vinner bara 17,5 % mot försvararen. Hur ska det vara?"
>
> A: "Regel, som byggt (Recommended)". The option's description: "Riktad sköld förblir en valbar regel för matchen. Balanskravet (35–65 % vinster mellan klasser) gäller bara standardreglerna, inte här."

- **Decides:** the shield in directions stays a rule set, in rule format 2. FX_R03.04's band holds under the standard rules only, not under `Riktad sköld`.
- **Does not decide:** whether the shield's parts read well in play, and their values. Those are the playtest's (question 2 b).

### D4. Which mouth leads to which (`0115`)

> Q: "D4, Maskhål: ett maskhål är ett par mynningar, in i den ena och ut ur den andra. I dag syns det inte vilka två som hör ihop, och de visas inte på kartan. Ska en bana visa vilka mynningar som hör ihop?"
>
> A: "Nej, som byggt (Recommended)". The option's description: "Inget visar paren; spelaren lär sig dem genom att flyga. Går att lägga till senare, men då som en ny version av banformatet."

- **Decides:** nothing marks a pair of mouths. Level format 10 gets no mark per mouth.
- **Does not decide:** whether mouths should be on the map. The question named it as a fact, and the options were about the pairs. It stays open.

### E2. The grain of a wall that wears (`0116`)

> Q: "E2, Väggar som nöts: en sådan vägg går sönder bit för bit av skott, explosioner och krockar. Varje bit är i dag 16 e i fyrkant. Är det rätt storlek på hålen?"
>
> A: "16 e, som byggt". The option's description: "Bitarna behåller sin storlek."

- **Decides:** a piece stays 16 e square. No tuning value for the grain is added.
- **Note:** the builder recommended "Avgör efter spelprovet" here, as the size of the holes is hard to judge unseen. The customer chose the size as built.
- **Does not decide:** how a wall wearing reads in play (question 2 d).

### F1. Who takes which post in a mother ship (`0117`)

> Q: "F1, Moderskepp för två: i dag tar lagets två första spelare posterna av sig själva, en styr och en siktar. Ska man i stället få välja i matchens uppsättning vem som styr och vem som siktar?"
>
> A: "Som byggt (Recommended)". The option's description: "De två första i laget får posterna automatiskt. Vill man byta, byter man spelarplats."

- **Decides:** the first two people of a team take the posts by themselves. `Crew` and the recording stay as built.
- **Does not decide:** whether two people can crew the ship together, and how the helm and the guns feel (question 1).

### G1. An outline's reach and corners (`0118`)

> Q: "G1, Skeppseditorn, formen: när du ritar ett eget skepp får konturen nå högst 1,5 gånger skeppets radie från mitten och ha högst 24 hörn. Radien (det som krockar) ställer du in själv, skilt från formen. Är de gränserna rätt?"
>
> A: "Som byggt (Recommended)". The option's description: "Högst 1,5 radier ut och 24 hörn. Radien sätter du själv."

- **Decides:** `ShipDef.MOST_REACH` stays 1.5 and `ShipDef.MOST_CORNERS` 24. The radius does not follow the outline.

### G4. Ranges of the editor's own (`0118`)

> Q: "G4, Skeppseditorn, styrka: i dag får ett eget skepp ha vilka värden som helst inom filformatets mycket vida gränser, så det kan göras långt starkare än spelets egna klasser. Ska editorn hålla egna skepp inom snävare gränser?"
>
> A: "Nej, fritt (Recommended)". The option's description: "Som byggt. Den som bygger får göra ett överdrivet starkt skepp; det är ett spel för några personer vid samma skärm, och de ser själva vad som väljs."

- **Decides:** the editor holds an own class to the format's bounds only. Neither the editor nor the format gets narrower ranges.

### G6. A class's name in the menus (`0118`)

> Q: "G6, Skeppseditorn, namn: ett eget skepp har ett enda namn, som också är filens namn. Det får bara ha bokstäver, siffror, '-' och '_', alltså inga mellanslag (till exempel 'min-jagare'). Det namnet visas i menyerna. Räcker det?"
>
> A: "Det räcker (Recommended)". The option's description: "Som byggt: ett namn, utan mellanslag, visas i menyerna."

- **Decides:** a class has one name. Ship format 6 gets no display name.

### G9. The format's bounds (`0118`, addendum of the W9b gate)

> Q: "G9, Skeppsfilens gränser: filformatet för skepp vägrar bara orimliga värden. Gränserna är vida (till exempel radie 2–400 e, massa 2–2 000, sväng högst 1 080 grader per sekund), och några värden för moderskepp har ingen övre gräns alls. Att vidga en gräns senare är lätt; att snäva in den kräver en ny formatversion. Får formatet frysas så?"
>
> A: "Ja, som byggt (Recommended)". The option's description: "Gränserna fryses som de är. De finns bara för att stoppa trasiga filer, inte för att hålla skeppen jämna."

- **Decides:** ship format 6 may freeze with the bounds in `0118`'s addendum, and with the values that addendum lists as not bounded left so.
- **Covers, without the customer's own check:** the whole table. The question gave three of its bounds as examples and offered to show the table first. The customer accepted the table unseen.
- **Not said in the question:** the question called the values without an upper bound "några värden för moderskepp". One of them is not a mother ship's: a side thruster's offset. The answer is taken to cover the addendum's list as written. If the customer wants that one bounded, it is a change before the freeze.

### H1. Which of the computer's ships sling and bend their shots (`0119`)

> Q: "H1, Vilka botar är listiga: på högsta nivån slungar sig duellens botar runt planeter och kröker skotten runt dem. Laglägenas namngivna motståndare kröker skotten men slungar sig inte. Datorns skepp i Vågor och i uppdragen gör ingetdera. Ska det vara så?"
>
> A: "Som byggt (Recommended)". The option's description: "Bara duellens botar gör båda. Laglägenas motståndare kröker bara skotten. Vågor och uppdrag är oförändrade, så deras svårighet är den som redan är avstämd."

- **Decides:** only the duel's bots sling and bend their shots. The team modes' named opponents bend their shots and do not sling. The computer's ships in Vågor and the missions do neither. Bots format 5 gets no flag per kind of ship.

### H3. Slinging under `Klassisk` (`0119`)

> Q: "H3, Slunga under Klassisk: regeluppsättningen Klassisk ger ingen extra fart för en slunga runt en planet. Den svåra boten slungar sig ändå där. Ska den göra det?"
>
> A: "Ja, som byggt (Recommended)". The option's description: "Boten flyger likadant under alla regler. En slunga ändrar fortfarande riktning utan bränsle, även utan bonusen."

- **Decides:** the hard bot slings under `Klassisk` too. Bots format 5 gets no flag by the rules.

### H5. The proof of curved hits, for FX_R12.05 (`0119`, question 5)

The builder gave no recommendation for this question, as it is about how strict a proof must be. The customer's first answer could be read two ways, so the builder asked again.

> Q: "H5, Beviset för krökta skott: planen kräver att boten träffar med krökta skott i en mätt serie botmatcher. Serien visar att boten träffar, men bara 2 snuddträffar runt en planet på 64 dueller, och den kan inte skilja dem från träffar som det vanliga siktet hade gett. Ett särskilt byggt test visar däremot tydliga träffar runt en planet. Vad ska krävas innan kravet om botens flygkonster (FX_R12.05) kan bli klart?"
>
> The options were "Avgör efter spelprovet", "Serien ska visa mer" and "Testet får räcka". The last one's description: "Det särskilt byggda testet gäller som bevis i stället för serien. Kravet behöver ändå ditt ja i spelprovet (fråga 4) och din underskrift."
>
> A: "det är okej"
>
> Q: "H5: du svarade "det är okej" om beviset för botens krökta skott. Vad menade du är okej?"
>
> The options were "Testet får räcka", "Avgör efter spelprovet" and "Serien ska visa mer".
>
> A: "det räcker. behöver inte visa mer."

- **Decides:** the purpose-built scene's hits round a planet (`BotTricksTest`) may stand in for curved hits in the measured series. The series need not show more before FX_R12.05 can be `klar`. This is the "yes" to H5 that the gate report's signature table asks for, and the answer is copied to its H5 row.
- **Does not decide:** FX_R12.05's status. It stays `pågår`. It still needs the playtest's question 4 with 4 b or 4 c answered "yes", and the customer's signature (`docs/waves/W9b/grindrapport.md`, "Signature").
- **Without the customer's own check:** the customer has not seen the scene, the series or the bot. The plan's proof for the wave said a measured series. This answer changes that proof for this requirement, on the customer's word.

## Consequences

- No code, value or format changes. All ten format decisions keep what is built, so ship format 6, rule format 2, level format 10 and bots format 5 can freeze as they are, at W9b's gate after W9's (`0120`).
- All eleven decisions wanted before the gate are now answered. The protocol's other decisions (P1, the A and B questions and the rest of section 9) and its questions 1–5 are still open.
- The protocol's rows for these decisions, and the gate report's "Questions for the customer", point here.
