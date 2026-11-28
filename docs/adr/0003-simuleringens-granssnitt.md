# 0003 Simuleringens gränssnitt

**Status:** utkast i W0; fryses vid grinden för W1. 2026-11-28.

## Sammanhang

Granskningen av kravspecifikationen (fynd A3) visade att det saknades en väg för klienten att få veta vad som hänt i simuleringen, och att determinism krockade med att ändra värden under körning (T4). Ljud, effekter, statistik, uppdragstext, repris och nätverk behöver alla samma sak.

## Beslut

`net.force2dev.fysix2.sim.api`:

- `Simulation.step(TickInput, EventSink)` tar ett steg på 1/120 s. Det är enda vägen in.
- `TickInput` bär stegets nummer, ett `PlayerInput` per spelarplats och en lista `Command`.
- `PlayerInput` är reglagen: sväng, gas, knappar och en önskad riktning för styrningen "peka dit". Människa, bot, repris och fjärrspelare lämnar alla detta.
- `Command` är en ändring av världen som inte kommer från reglage: sandlådans åtgärder, editorns ingrepp, ändrade avstämningsvärden. Kommandon spelas in som allt annat, så simuleringen är deterministisk även medan man skruvar.
- `SimEvent` lämnas genom `EventSink` i den ordning saker hände. Tillsammans med den skrivskyddade `WorldView` är det enda vägen ut.
- `stateHash()` ger en kontrollsumma av hela tillståndet, för att visa att två körningar är lika.

Efter frysningen får nya händelsetyper och nya frågor i `WorldView` läggas till, men befintliga byter inte betydelse.

## Följder

- Inget i klienten kan ändra spelets utgång utom genom reglage och kommandon. Det gör kravet att partiklar inte påverkar utgången (FX_R05.15) sant genom typerna.
- Allt som ska höras eller synas måste finnas som händelse eller gå att läsa i vyn. Saknas något får man lägga till en händelse, inte en bakväg.
- `snapshot()` och `restore()` (för kontrollpunkter och nätverk) läggs till när de först behövs, som tillägg.
- Fabriken som skapar en simulering ur en bana kommer i W1, när banformatet finns.
