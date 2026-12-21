# 0009 Godkännanden i chatt, och preciseringar efter slutgranskningen av W0

**Status:** gäller. 2026-11-28. Ersätter delar av 0008.

## Sammanhang

Beställaren bad om att få den mänskliga kontrollen förklarad enklare och svarade sedan på tre frågor i chatten med byggaren. Byggaren förde in svaren i grindrapporten som underskrifter och ändrade i samma commit regeln som sade att bara en människa skriver sådana rader. `kravrevisor` anmärkte på det (`docs/waves/W0/krav.md`, Slutlig omgranskning): inget i repot visar att godkännandet är beställarens eget, och regeln ändrades av den som drog nytta av ändringen. `arkitekturvakt` fann samtidigt några återstående luckor i reglerna.

## Beslut

**Ett godkännande får ges i chatt och föras in av byggaren, på fem villkor.** (0008 sade att byggaren aldrig skriver en sådan rad.)

1. Frågan som beställaren svarade på återges ordagrant i dokumentet, tillsammans med svaret.
2. Det som förs in täcker inte mer än svaret. Punkter som inte uttryckligen bekräftats skrivs som obekräftade.
3. Om beställaren godtar något utan att själv ha kontrollerat det, står det på raden.
4. Beställaren får veta att det är infört och var, och kan invända.
5. Regeln om bevis (regel 1 i `CLAUDE.md`) ändras bara efter beställarens besked, som återges.

Repot kan inte visa vem som skrev en rad; alla commits har samma avsändare. Vill beställaren sätta sin egen prägel på en grind kan han sätta vågens tagg själv.

**Vågens skelett är inte "kod i förväg".** `FormatVersion` och utkastet till `sim.api` används ännu bara av sina egna tester. De är gränssnitt som nästa våg ska fylla och som behöver finnas för att kunna granskas före frysning. Regeln "inget i förväg" gäller hjälpklasser, uppgifter och beroenden, inte överenskomna gränssnitt.

**Determinismreglerna är utökade igen:** `parallelStream`, `parallel`, `Arrays.parallel…`, paketet `java.util.random`, `UUID.randomUUID`, alla `Calendar`, `File.lastModified`, `Properties`, `System.identityHashCode` och samtidiga samlare. `kravCheck` godtar inte "inte godkänt av" som underskrift.

**Beroendetabellen skiljer på produktion och test.** Ett testhjälpmedel som beroende i produktionskod fallerar bygget.

## Följder

- Tabellen stoppar misstag, inte uppsåt: ett beroende angivet som jar-fil syns inte.
- `archtest` ser bara de moduler som står i dess byggfil. `session` och `client-core` måste läggas dit när de skapas i W1, annars vaktas inte att ingen utanför `sim` använder `sim.internal`.
- Kvar att avgöra före frysningen av `sim.api` i W1, utöver frågorna i 0007: antalet spelarplatser och hur det ändras, vad `stateHash()` lovar mellan plattformar, och tecknet på `turn`.
