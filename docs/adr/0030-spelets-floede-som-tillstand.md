# 0030 Spelets flöde som tillstånd

**Status:** gäller. 2026-11-30. Våg W3. Tillägg till `clientcore.api`.

## Sammanhang

Menyerna ska omfatta huvudmeny, val av läge, bana, skepp och utrustning, paus och resultat (FX_R16.04); Esc ska pausa och gå tillbaka (FX_R16.05); en resultatskärm ska visas efter varje match (FX_R13.02); dueller ska kunna spelas i serie (FX_R13.03). Planen säger att menyer, HUD och resultat ska vara tillstånd i `client-core`, prövade med en skriptad körning från start till avslut.

## Beslut

- **`GameSession`** är spelet som programmet kör det, på samma sätt som `LabSession` är flyglabbet: fönsterprogrammet rapporterar tangenter till `input()`, kallar `frame(sekunder)` och ritar `menu()` och matchen. Inget i den behöver ett fönster.
- **Tillstånden** (`GameFlow` i `internal`): huvudmeny, uppställning av duellen, match, paus, resultat, inställningar, en spelares styrning, val av ny tangent, tangenttestare, och ett läge för när spelets filer inte går att läsa.
- **Huvudmenyn:** Spela, Flyglabb, Editor (inte valbar förrän W5), Inställningar, Avsluta.
- **Uppställningen:** läge (Duell), bana (de tre duellbanorna), regeluppsättning (Modern först, som standard för Duell), serie (en match, först till 2, 3 eller 5), och för var och en av fyra spelare: människa, bot eller ingen, liv 1–9 och utrustning (jagare med efterbrännare eller broms). Det krävs minst två spelare. Varje människa flyger med sina egna tangenter eller sin handkontroll; varje bot är en egen enkel bot.
- **Matchen** körs med regeluppsättningens spelhastighet. Esc pausar; i pausen står både simuleringen och allt som matchen visar still. När matchen är slut visas slutet i 2 s innan resultatet.
- **Resultatet** visar vem som vann och statistiken per spelare, och i en serie ställningen. "Nästa match" finns tills någon har vunnit serien.
- **Inställningarna** ändras med vänster och höger och gäller genast; de sparas genom programmet när spelaren lämnar menyn. En tangent som en annan handling redan har vägras med ett meddelande. Språket är svenska tills engelskan kommer i W5.
- **Spelets filer** läses en gång när spelet öppnas. Saknas en eller är den trasig visar spelet filens namn och felet och kan bara avslutas.
- Flyglabbet finns kvar och nås från huvudmenyn; fönsterprogrammet växlar till det.
