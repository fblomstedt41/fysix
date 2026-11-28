# 0007 Preciseringar efter granskningen av W0

**Status:** gäller. 2026-11-28. Preciserar 0002, 0003, 0005 och 0006.

## Sammanhang

Agenterna `kravrevisor` och `arkitekturvakt` granskade W0 (`docs/waves/W0/krav.md`, `arkitektur.md`) och fann att reglerna var svagare än dokumenten sade, och att några formuleringar lovade mer än som gällde.

## Beslut

**Vilka moduler reglerna gäller (preciserar 0002).**

- *Spelmoduler* är de rena moduler som ingår i spelet: `format` och `sim`, senare `ai`, `session`, `client-core` och `editor-core`. För dem gäller: ingen grafik- eller ljudkod, determinismreglerna där de anges, och uppdelningen i `api` och `internal`.
- *Verktygsmoduler* (`testkit`, `kravtool`, `archtest`) är rena men ingår inte i spelet och har ingen `api`/`internal`-uppdelning. `testkit` får inte heller använda grafik- eller ljudkod; bildjämförelsen ligger därför bland bildtesterna i `client-gdx`.
- *libGDX-moduler* (`client-gdx`, `desktop`) har ingen `api`/`internal`-uppdelning. `archtest` är en ren modul och kan inte se dem; att de hålls tunna bedöms av `arkitekturvakt`.
- Varje modul måste ange sitt slag (`fysix.pure-module` eller `fysix.gdx-module`); rotbygget fallerar annars.

**Determinismreglerna är utökade.** Utöver klocka, `Math`, `Random` och hashordnade samlingar förbjuds nu i `sim` och `format`: metodreferenser till klockan, `Date`, `Calendar`, `new SplittableRandom()` utan frö, `Collections.shuffle` utan slumpkälla, `Set.of`, `Map.of`, `copyOf`, samlare som ger osorterade mängder och avbildningar, trådar och allt i `java.util.concurrent`, samt statiska fält som inte är `final`. Varje planterat fel måste rapporteras med namn, så ett test kan inte bli grönt för att fixturen försvunnit.

Reglerna ser användning, inte beteende. Ett `final` statiskt fält av en föränderlig typ, eller flyttal som räknas i olika ordning i två grenar, går igenom och får bedömas vid granskning.

**Kravspårningen (preciserar 0005).**

- Testernas märkning läses som Java: märkningar i kommentarer, strängar och textblock räknas inte, medan `@Krav("X")` och `@Krav(value = {...})` räknas var de än står. (0005 sade att bara märkningar som börjar en rad räknas; det gäller inte längre.)
- En noterad kontroll (`manuell:`) måste nämna kravets ID i dokumentet den pekar på.
- Ett test märks bara med ett krav om det visar en del av kravets beteende. Märkning "i förväg" är inte tillåten.
- Kroken `pre-commit` kräver en beslutsnotering i samma commit när en fil i ett `api`-paket ändras.
- Meddelanden som börjar med "Merge" godtas bara under en pågående sammanslagning.

**Ritkedjan (preciserar 0006).**

- `RenderPipeline.standard(...)` är den kedja programmet använder, och bildtesterna ritar genom samma kedja.
- `present(...)` kopierar bilden till målet och låter sedan gränssnittet rita. Ett test visar att gränssnittet ritas sist och är oförvrängt även mitt på en vågfront.
- Antalet vågfronter (8) står på ett ställe, `FrameContext.MAX_RINGS`, och ges till shadern när den kompileras.

## Att avgöra före frysning

Fynd som inte rättas nu men måste avgöras innan gränssnitten fryses.

*Före grinden för W1 (`sim.api`):*

- När `EventSink` anropas (under steget eller efter), och om mottagaren får spara händelserna.
- Vad som händer vid fel stegnummer i `TickInput` och vid ett okänt kommando.
- `Command` och `SimEvent` är öppna, tomma gränssnitt och går inte att spela in som de är. De bör bli förseglade typer med känd form på disk.
- Poster (`record`) går inte att bygga ut utan att ändra sin konstruktor; bestäm hur `PlayerInput` och `TickInput` får växa.
- `aimAngle` använder NaN för "ingen riktning", och JSON har inget NaN.

*Före grinden för W2 (`RenderStage`):*

- En rak kedja med en inbild, där steget inte får binda egna mål, kan inte uttrycka glöd i två steg (W9). libGDX `FrameBuffer.end()` binder alltid skärmens buffert.
- Stegen läcker resurser om en konstruktor kastar, och det saknas `resize`, så programmet kompilerar om alla shaders vid varje storleksändring.
- `FrameContext` och `Ring` är ren Java och ska flytta till `client-core` när den modulen skapas i W1.

## Följder

- Den strängare kroken gör att även en ändrad kommentar i ett `api`-paket kräver att en beslutsnotering följer med. Före frysningen räcker det att uppdatera utkastet 0003.
- `gateTest` (långsamma tester) finns i bygget utan att något test är märkt `slow` än. Det behålls, eftersom ett test märkt `slow` annars aldrig skulle köras.
- `testkit.Props` används ännu bara av sitt eget test. Det behålls för W1.
