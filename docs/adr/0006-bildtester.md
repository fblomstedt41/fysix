# 0006 Bildtester

**Status:** gäller. 2026-11-28.

## Sammanhang

Tryckvågen som förvränger hela bilden är spelets signatureffekt, och fel i ritkedjan syns inte i tester av logik. Det behövdes ett sätt att testa vad som faktiskt ritas. Provet i W0 gjordes på Apple M1.

## Beslut

1. **Ett fristående program, ritprovet** (`RenderProbe`), renderar fasta scener genom den riktiga ritkedjan i ett dolt fönster och skriver PNG-filer. Det körs som en egen process av uppgiften `renderProbe`, eftersom fönstersystemet på macOS kräver programmets första tråd.
2. **Vanliga tester med taggen `render`** jämför filerna mot referensbilder med tolerans: högst 8 nivåer per färgkanal och högst 0,2 % avvikande bildpunkter.
3. **Referensbilder förs per plattform** (`golden/macos-aarch64/`), eftersom grafikdrivare avrundar olika. Saknas referens för plattformen hoppas jämförelsen över med ett meddelande.
4. **Tester som inte behöver referens** finns alltid: förvrängning utan vågor ändrar inte bilden; en våg ändrar den; bilden är inte tom.
5. **Bildtesterna ligger utanför `quick`** och körs i `check`.

## Följder

- **Skärmen måste vara vaken.** En sovande skärm rapporterar ingen bildskärm och provet fallerar. På macOS väcker bygget skärmen (`caffeinate -u`); det går att stänga av med `-Pfysix.wakeDisplay=false`. Det upptäcktes i W0, när provet fallerade mitt i natten.
- En referensbild visar bara att bilden är som förut. Att den var rätt från början avgör agenten `bildgranskare`, och referensbilder byts i en egen commit.
- Linux utan skärm är inte prövat.
- Mätt i W0: hela kedjan med åtta vågor i 1920 × 1080, med en nästan tom scen, tar 0,65 ms per bildruta på Apple M1. Mätningen säger att förvrängningen i sig är billig, inte att en full scen klarar 60 bildrutor per sekund.
