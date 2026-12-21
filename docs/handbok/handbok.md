# Fysix 2 – handbok

Fysix 2 är ett rymdspel där du flyger ett skepp med rotation och dragkraft under tröghet, i en värld av planeter, månar och väggar. Gravitationen är både hinder och verktyg. Upp till fyra spelar vid samma dator, mot varandra, tillsammans eller mot datorn.

## Innan du börjar

- **Dator:** en Mac med Apple-processor (M1 eller senare). Spelet går inte på en Mac med Intel-processor, och det finns ännu ingen version för Windows eller Linux.
- **Java behövs inte.** Spelet har sin egen Java-miljö inbyggd.
- **Handkontroll** stöds, men ingen handkontroll är prövad med riktig hårdvara. Tangentbordet är det säkra valet.

## Starta spelet första gången

1. Packa upp zip-filen (dubbelklicka på den). Flytta gärna `Fysix2.app` till mappen Program.
2. Dubbelklicka på `Fysix2.app`.

Spelet är inte signerat med ett utvecklarcertifikat från Apple och inte granskat (notariserat) av Apple. Första gången säger macOS därför att den inte kan kontrollera att appen är fri från skadlig kod, och öppnar den inte. Så öppnar du den ändå, en gång:

1. Försök öppna `Fysix2.app` och klicka **Klar** (eller **OK**) i rutan som kommer upp.
2. Öppna **Systeminställningar → Integritet och säkerhet**.
3. Längst ned står att "Fysix2" blockerades. Klicka **Öppna ändå** och bekräfta med ditt lösenord eller Touch ID.

På macOS 14 och äldre går det också att högerklicka (eller Ctrl-klicka) på appen, välja **Öppna** och sedan **Öppna** i rutan. Efter första gången startar spelet som vanligt.

## Menyerna

Menyerna styrs med **pilarna**, **Enter** väljer och **Esc** går tillbaka. Raden längst ned på skärmen säger vilka tangenter som gäller just där. Med en handkontroll: vänster spak väljer, **A** väljer och **Start** går tillbaka.

Huvudmenyn: **Spela**, **Turnering**, **Flyglabb**, **Editor**, **Inställningar**, **Profiler**, **Eftertexter** och **Avsluta**. Bakom den flyger två botar en duell, nedtonad och tyst.

## Tangenterna

Spelare 1 och 2 delar tangentbordet. Allt går att ändra under **Inställningar → Styrning**, där det också finns en tangenttestare som visar vilka tangenter som fungerar samtidigt.

| Handling | Spelare 1 | Spelare 2 |
|---|---|---|
| Sväng vänster / höger | ← / → | A / D |
| Gas | ↑ | W |
| Vänd mot färden | ↓ | S |
| Skjut | . (punkt) | vänster Shift |
| Andra vapnet (bomb) | - (minus) | R |
| Förmåga (efterbrännare) | , (komma) | Q |
| Vajer | Enter | F |
| Sidomotor vänster / höger | O / P | Z / C |
| Zooma in / ut | L / K | 2 / 1 |
| Zooma ut helt | M | E |
| Karta | N | Tab |

**Esc** pausar en match. På ett svenskt tangentbord kan minus ligga på tangenten märkt +; det är inte prövat. Spelare 3 och 4 har var sin handkontroll som förval.

## Spela

Under **Spela** väljer du **Läge**, bana, regeluppsättning, spelare (människa, bot eller ingen) och skepp med last, och sedan **Starta**.

- **Duell:** två till fyra skepp mot varandra, med liv och serier ("först till …").
- **Lopp** och **Lopp, först i mål:** flyg genom portarna i ordning, på tid eller mot de andra. Bästa tiderna sparas per bana och regeluppsättning.
- **Vågor:** håll ut mot datorns skepp som kommer i vågor.
- **Uppdrag:** se nedan.
- **Lagspel:** **Strid**, **Erövra flaggan**, **Samlarkamp**, **Boll** och **Håll zonen**, för två till sexton skepp (Samlarkamp och Håll zonen till åtta), där botar fyller lediga platser.

Skeppsklasserna är spanare, jagare, bombare och försvarare, med olika fart, vridning, vapen och förmågor. Regeluppsättningarna ändrar villkoren, till exempel **Klassisk**, **Riktad sköld** och **Bara laser**.

## Uppdrag och kampanj

Välj läget **Uppdrag** under **Spela**. Kampanjen **Stjärnvägen** har tretton uppdrag, med **Övningen** först; ett uppdrag öppnas när det före det är vunnet. Varje uppdrag ger upp till tre stjärnor efter tid, bränsle och skada, och en genomgång före start berättar vad som ska göras. Pausmenyn kan börja om uppdraget. Framstegen sparas per profil.

## Turnering och profiler

**Turnering** spelar en omgång där alla möter alla en gång, med tabell. Under **Profiler** gör du en profil med namn och färg; den samlar statistik, stjärnor och flygkonst, öppnar nya utseenden för skeppet och har en plats på **Ranglistan**.

## Flyglabbet

**Flyglabb** är en plats att prova att flyga och känna på fysiken. Pilarna styr, **Z/X** zoomar, **H** slår på flyghjälpen, **1** släpper ett föremål, **2** gör en explosion, **Tab** visar reglagen för fysikens värden, **R** börjar om, **F** växlar helskärm och **Esc** går tillbaka till menyn.

## Editorn

I **Editor** bygger du egna banor, uppdrag, kampanjer och skeppsklasser. Raden längst ned listar verktygen och deras tangenter, till exempel **W** vägg, **B** planet, **S** start och **F5** provspela. **Ctrl+Z** ångrar och **Ctrl+Y** gör om. En egen bana som är fri från fel finns sedan att välja under **Spela**.

## Inställningar

Under **Inställningar** finns **Ljud** (volymer), **Bild** (fönstrets storlek, helskärm, bildsynk, förvrängning, skak, blixtar, partiklar), **Kamera** (banprognos, automatisk zoom, egen zoom, delad skärm från början), **Läsbarhet och språk** (textstorlek, färgseende, färre blixtar, svenska eller engelska), **Spel** (gas och förmåga som håll eller växla, skugga i lopp, bakgrundsnät) och **Styrning** för varje spelare, både tangenter och handkontrollens knappar.

## Var dina filer ligger

Spelet sparar allt ditt i mappen `.fysix2` i din hemkatalog (`~/.fysix2`): inställningar, profiler, bästa tider, framsteg, ranglista, egna banor, uppdrag, kampanjer, skepp och byggblock. Där finns också:

- `flygningar/`: en inspelning av varje match och flygning i flyglabbet;
- `logs/`: spelets logg, `fysix2.0.log` för den senaste starten och de närmast föregående i `fysix2.1.log` och framåt.

En fil som inte går att läsa flyttas undan med ändelsen `.trasig`, och spelet säger det i huvudmenyn.

Mappen syns inte i Finder som förval. Välj **Gå → Gå till mapp…** (Skift-Cmd-G) och skriv `~/.fysix2`.

**Börja om från början:** avsluta spelet och flytta mappen `~/.fysix2` till papperskorgen. Nästa gång spelet startar är allt som första gången. Att ta bort `Fysix2.app` tar inte bort dina filer.

## Om något går fel

Starta spelet igen. Om fönstret aldrig öppnas: är skärmen i viloläge? Väck den och försök igen. Loggen i `~/.fysix2/logs/` säger vad som hände.
