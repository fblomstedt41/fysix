# Förteckning över material

Allt ljud-, bild- och textmaterial som spelet levereras med, med källa och licens (FX_R15.12). Ett test i `client-core` (`AudioTest`) fallerar om en fil under `assets/` saknas här.

## Under `assets/`

| Fil | Vad | Källa | Licens |
|---|---|---|---|
| `data/bots.json` | Hur botarna flyger, och deras tre svårighetsgrader (`docs/adr/0063`) | Skriven för projektet | Projektets egen; beställaren äger |
| `data/editor/defaults.json` | Editorns förval: en ny bana och vad placerade föremål börjar som, i banformatet (`docs/adr/0058`); since W8 also the atmosphere a body is given (its moon's, `docs/adr/0086`) | Skriven för hand i banformatet | Projektets egen; beställaren äger |
| `data/editor/mission.json` | Editorns förval för uppdrag: ett nytt uppdrag och vad dess mål, händelser, villkor och åtgärder börjar som, i uppdragsformatet (`docs/adr/0071`) | Skriven för projektet i uppdragsformatet | Projektets egen; beställaren äger |
| `data/personalities.json` | De namngivna botarna, deras personligheter (anfallslust, försiktighet) och vad dragen ändrar (`docs/adr/0082`); since `0085` the team modes' free places take their names too | Skriven för projektet | Projektets egen; beställaren äger |
| `data/rules/bara-laser.json` | Regeluppsättning | Skriven för projektet | Projektets egen; beställaren äger |
| `data/rules/riktad-skold.json` | Regeluppsättning: sköld i riktningar (`0114`) | Skriven för projektet | Projektets egen; beställaren äger |
| `data/rules/klassisk.json` | Regeluppsättning | Skriven för projektet | Projektets egen; beställaren äger |
| `data/rules/modern.json` | Regeluppsättning | Skriven för projektet | Projektets egen; beställaren äger |
| `data/settings.json` | Förvalda inställningar | Skriven för projektet | Projektets egen; beställaren äger |
| `data/standings.json` | Ranglistans regel (Elo: startbetyg, steg, spridning) och turneringens poäng för vinst och oavgjort (`docs/adr/0082`) | Skriven för projektet | Projektets egen; beställaren äger |
| `data/ships/fighter.json` | Skeppsklass: jagaren | Skriven för projektet | Projektets egen; beställaren äger |
| `data/ships/scout.json` | Skeppsklass: spanaren (`docs/adr/0080`) | Skriven för projektet | Projektets egen; beställaren äger |
| `data/ships/bomber.json` | Skeppsklass: bombaren (`docs/adr/0080`) | Skriven för projektet | Projektets egen; beställaren äger |
| `data/ships/defender.json` | Skeppsklass: försvararen (`docs/adr/0080`) | Skriven för projektet | Projektets egen; beställaren äger |
| `data/ships/enemy-drone.json` | Fiendetyp: drönaren | Skriven för projektet | Projektets egen; beställaren äger |
| `data/ships/enemy-fighter.json` | Fiendetyp: jaktskeppet | Skriven för projektet | Projektets egen; beställaren äger |
| `data/ships/enemy-bomber.json` | Fiendetyp: bombaren | Skriven för projektet | Projektets egen; beställaren äger |
| `data/ships/enemy-minelayer.json` | Fiendetyp: minläggaren | Skriven för projektet | Projektets egen; beställaren äger |
| `data/ships/enemy-carrier.json` | Moderskeppet: delar, torn, hangar (`docs/adr/0084`) | Skriven för projektet | Projektets egen; beställaren äger |
| `data/tuning.json` | Avstämningsvärden | Skriven för projektet | Projektets egen; beställaren äger |
| `data/looks.json` | What unlocks each look a profile can choose: the stars and points of aerobatics each asks (`docs/adr/0106`) | Written for the project | The project's own; the customer owns it |
| `data/audio.json` | The values that decide how the sound behaves: the gravity tone, a passing wave, the speed tone, the music's layers, which contact and landing are heard (`docs/adr/0101`), and the engine's sound and how far sound carries (`0137`) | Written for the project | The project's own; the customer owns it |
| `data/weapons/bomb.json` | Vapen: bomben | Skriven för projektet | Projektets egen; beställaren äger |
| `data/weapons/cannon.json` | Vapen: kanonen | Skriven för projektet | Projektets egen; beställaren äger |
| `data/weapons/mine.json` | Vapen: minläggarens minor | Skriven för projektet | Projektets egen; beställaren äger |
| `data/weapons/shrapnel.json` | Splitter från en explosion | Skriven för projektet | Projektets egen; beställaren äger |
| `data/weapons/spreader.json` | Vapen: spridaren (`docs/adr/0080`) | Skriven för projektet | Projektets egen; beställaren äger |
| `data/weapons/rocket.json` | Vapen: raketen (`docs/adr/0080`) | Skriven för projektet | Projektets egen; beställaren äger |
| `data/weapons/missile.json` | Vapen: den målsökande missilen (`docs/adr/0080`) | Skriven för projektet | Projektets egen; beställaren äger |
| `data/weapons/laser.json` | Vapen: lasern (`docs/adr/0080`) | Skriven för projektet | Projektets egen; beställaren äger |
| `fonts/TitilliumWeb-SemiBold.ttf` | The interface's body font, Titillium Web SemiBold: longer texts, the menus' lines and tables, the display's own lines and a mission's text and goals in its goal box (`0130`), the lab and the editor's panel (FX_R16.17, `docs/adr/0103`; since `0123` the headings are in Audiowide) | Titillium Web by the Accademia di Belle Arti di Urbino; the file from Google Fonts' repository (`github.com/google/fonts`, `ofl/titilliumweb`), fetched 2026-12-10, unchanged | SIL Open Font License 1.1 (`fonts/TitilliumWeb-OFL.txt`) |
| `fonts/TitilliumWeb-OFL.txt` | The font's licence, which ships with it (FX_R16.17) | From the same folder of Google Fonts' repository, unchanged | The licence's own text |
| `fonts/Audiowide-Regular.ttf` | The headings' font, Audiowide Regular: titles, menu rows and the display (FX_R16.17, `docs/adr/0123`, `0124`) | Audiowide by Astigmatic (Brian J. Bonislawsky); the file from Google Fonts' repository (`github.com/google/fonts`, `ofl/audiowide`), fetched 2026-12-20, unchanged | SIL Open Font License 1.1 (`fonts/Audiowide-OFL.txt`) |
| `fonts/Audiowide-OFL.txt` | The headings' font's licence, which ships with it (FX_R16.17) | From the same folder of Google Fonts' repository (`OFL.txt`), renamed, its text unchanged | The licence's own text |
| `levels/bastionerna.json` | Bana: Bastionerna (duell) | Skriven för projektet i banformatet | Projektets egen; beställaren äger |
| `levels/blyklotet.json` | Bana: Blyklotet (uppdraget Bogseringen, `docs/adr/0075`) | Skriven för projektet i banformatet, sparad som editorn skriver den | Projektets egen; beställaren äger |
| `levels/brunnen.json` | Bana: Brunnen (lopp) | Skriven för projektet i banformatet | Projektets egen; beställaren äger |
| `levels/budvagen.json` | Bana: Budvägen (uppdraget Budet, `docs/adr/0073`) | Skriven för projektet i banformatet, sparad som editorn skriver den | Projektets egen; beställaren äger |
| `levels/flyglabb.json` | Bana: Flyglabbet | Skriven för hand i banformatet | Projektets egen; beställaren äger |
| `levels/grottan.json` | Bana: Grottan | Skriven för hand i banformatet | Projektets egen; beställaren äger |
| `levels/gruvan.json` | Bana: Gruvan (duell, grotta) | Skriven för projektet i banformatet | Projektets egen; beställaren äger |
| `levels/harden.json` | Bana: Härden (uppdraget Bärgning, `docs/adr/0075`) | Skriven för projektet i banformatet, sparad som editorn skriver den | Projektets egen; beställaren äger |
| `levels/jatten.json` | Bana: Jätten (uppdraget Snålskjuts, `docs/adr/0073`) | Skriven för projektet i banformatet, sparad som editorn skriver den | Projektets egen; beställaren äger |
| `levels/kanalen.json` | Bana: Kanalen (lopp) | Skriven för projektet i banformatet | Projektets egen; beställaren äger |
| `levels/kometbanan.json` | Bana: Kometbanan (uppdraget Kometen, `docs/adr/0075`) | Skriven för projektet i banformatet, sparad som editorn skriver den | Projektets egen; beställaren äger |
| `levels/kristallringen.json` | Bana: Kristallringen (uppdraget Samlaren, `docs/adr/0075`); since W8 four start points in its base, so that Samlaren can be flown by up to four together (`docs/adr/0086`) | Skriven för projektet i banformatet, sparad som editorn skriver den | Projektets egen; beställaren äger |
| `levels/manringen.json` | Bana: Månringen | Skriven för hand i banformatet | Projektets egen; beställaren äger |
| `levels/manporten.json` | Bana: Månporten (uppdraget Slungan, `docs/adr/0073`) | Skriven för projektet i banformatet, sparad som editorn skriver den | Projektets egen; beställaren äger |
| `levels/novan.json` | Bana: Novan (uppdraget Flykten, `docs/adr/0104`) | Skriven för projektet i banformatet, sparad som editorn skriver den | Projektets egen; beställaren äger |
| `levels/runt-planeten.json` | Bana: Runt planeten (lopp) | Skriven för hand i banformatet | Projektets egen; beställaren äger |
| `levels/snalskjutsen.json` | Bana: Snålskjutsen (lopp) | Skriven för projektet i banformatet | Projektets egen; beställaren äger |
| `levels/solvinden.json` | Bana: Solvinden (lopp, 100 000 e bred) | Skriven för projektet i banformatet | Projektets egen; beställaren äger |
| `levels/tvillingarna.json` | Bana: Tvillingarna | Skriven för hand i banformatet | Projektets egen; beställaren äger |
| `levels/ovningsfaltet.json` | Bana: Övningsfältet (övningsuppdraget, `docs/adr/0073`) | Skriven för projektet i banformatet, sparad som editorn skriver den | Projektets egen; beställaren äger |
| `levels/skuggsidan.json` | Bana: Skuggsidan (uppdraget Krökta skott, `docs/adr/0076`) | Skriven för projektet i banformatet, sparad som editorn skriver den | Projektets egen; beställaren äger |
| `levels/belagringen.json` | Bana: Belägringen, med moderskeppet Härskaren (uppdraget Belägringen, `docs/adr/0084`) | Skriven för projektet i banformatet, sparad som editorn skriver den | Projektets egen; beställaren äger |
| `levels/depan.json` | Bana: Depån (uppdraget Rivningen, `docs/adr/0076`) | Skriven för projektet i banformatet, sparad som editorn skriver den | Projektets egen; beställaren äger |
| `levels/sparren.json` | Bana: Spärren (uppdraget Tjuven, `docs/adr/0076`) | Skriven för projektet i banformatet, sparad som editorn skriver den | Projektets egen; beställaren äger |
| `levels/vagbrytaren.json` | Bana: Vågbrytaren (vågor) | Skriven för projektet i banformatet | Projektets egen; beställaren äger |
| `levels/brunnarna.json` | Level: Brunnarna (Erövra flaggan, Samlarkamp, Boll; `docs/adr/0081`) | Written for the project in the level format, mirrored left to right | The project's own; the customer owns it |
| `levels/dubbelstjarnan.json` | Level: Dubbelstjärnan (Strid, Erövra flaggan, Boll; `docs/adr/0081`) | Written for the project in the level format, mirrored by a half turn | The project's own; the customer owns it |
| `levels/fyrklovern.json` | Level: Fyrklövern (Strid, Boll, Håll zonen; `docs/adr/0081`) | Written for the project in the level format, mirrored by a half turn | The project's own; the customer owns it |
| `levels/moderskeppen.json` | Level: Moderskeppen (Strid, two mother ships to crew; `docs/adr/0117`) | Written for the project in the level format | The project's own; the customer owns it |
| `levels/mankarusellen.json` | Level: Månkarusellen (Strid, Håll zonen, Samlarkamp; `docs/adr/0081`) | Written for the project in the level format, mirrored by a half turn | The project's own; the customer owns it |
| `levels/vagskalen.json` | Level: Vågskålen (Erövra flaggan, Håll zonen, Samlarkamp; `docs/adr/0081`) | Written for the project in the level format, mirrored by a half turn | The project's own; the customer owns it |
| `music/drift.json` | The parameters of the music Drift, slow and open (A minor, 76 beats a minute): three layers, calm, tension and battle (`docs/adr/0101`) | Written for the project | The project's own; the customer owns it |
| `music/orbit.json` | The parameters of the music Orbit, the standard piece, steady (D minor, 100 beats a minute): three layers, calm, tension and battle (`docs/adr/0101`) | Written for the project | The project's own; the customer owns it |
| `music/pursuit.json` | The parameters of the music Pursuit, fast (E minor, 132 beats a minute): three layers, calm, tension and battle (`docs/adr/0101`) | Written for the project | The project's own; the customer owns it |
| `missions/ovningen.json` | Uppdrag: Övningen, övningsuppdraget i sex steg, på Övningsfältet (`docs/adr/0073`) | Skriven för projektet i uppdragsformatet, sparad som editorn skriver den | Projektets egen; beställaren äger |
| `missions/slungan.json` | Uppdrag: Slungan, på Månporten (`docs/adr/0073`) | Skriven för projektet i uppdragsformatet, sparad som editorn skriver den | Projektets egen; beställaren äger |
| `missions/snalskjuts.json` | Uppdrag: Snålskjuts, på Jätten (`docs/adr/0073`) | Skriven för projektet i uppdragsformatet, sparad som editorn skriver den | Projektets egen; beställaren äger |
| `missions/budet.json` | Uppdrag: Budet, på Budvägen (`docs/adr/0073`) | Skriven för projektet i uppdragsformatet, sparad som editorn skriver den | Projektets egen; beställaren äger |
| `missions/bogseringen.json` | Uppdrag: Bogseringen, på Blyklotet (`docs/adr/0075`) | Skriven för projektet i uppdragsformatet, sparad som editorn skriver den | Projektets egen; beställaren äger |
| `missions/samlaren.json` | Uppdrag: Samlaren, på Kristallringen (`docs/adr/0075`) | Skriven för projektet i uppdragsformatet, sparad som editorn skriver den | Projektets egen; beställaren äger |
| `missions/bargning.json` | Uppdrag: Bärgning, på Härden (`docs/adr/0075`) | Skriven för projektet i uppdragsformatet, sparad som editorn skriver den | Projektets egen; beställaren äger |
| `missions/kometen.json` | Uppdrag: Kometen, på Kometbanan (`docs/adr/0075`) | Skriven för projektet i uppdragsformatet, sparad som editorn skriver den | Projektets egen; beställaren äger |
| `missions/flykten.json` | Uppdrag: Flykten, på Novan (`docs/adr/0104`) | Skriven för projektet i uppdragsformatet, sparad som editorn skriver den | Projektets egen; beställaren äger |
| `missions/krokta-skott.json` | Uppdrag: Krökta skott, på Skuggsidan (`docs/adr/0076`) | Skriven för projektet i uppdragsformatet, sparad som editorn skriver den | Projektets egen; beställaren äger |
| `missions/rivningen.json` | Uppdrag: Rivningen, på Depån (`docs/adr/0076`) | Skriven för projektet i uppdragsformatet, sparad som editorn skriver den | Projektets egen; beställaren äger |
| `missions/tjuven.json` | Uppdrag: Tjuven, på Spärren (`docs/adr/0076`) | Skriven för projektet i uppdragsformatet, sparad som editorn skriver den | Projektets egen; beställaren äger |
| `missions/belagringen.json` | Uppdrag: Belägringen, på Belägringen (`docs/adr/0084`) | Skriven för projektet i uppdragsformatet, sparad som editorn skriver den | Projektets egen; beställaren äger |
| `campaigns/stjarnvagen.json` | Kampanj: Stjärnvägen, övningen och uppdragen efter den, i två grenar efter Budet (`docs/adr/0073`, `0075`, `0076`, `0077`) | Skriven för projektet i kampanjformatet | Projektets egen; beställaren äger |
| `shaders/distortion.frag` | Skuggningsprogram för ritkedjan | Skriven för projektet | Projektets egen; beställaren äger |
| `shaders/glow-over.frag` | Shader that lays the interface's layer and its glow over the picture (`docs/adr/0103`) | Written for the project | The project's own; the customer owns it |
| `shaders/glow.frag` | Skuggningsprogram för ritkedjan | Skriven för projektet | Projektets egen; beställaren äger |
| `shaders/glow-blur.frag` | Skuggningsprogram för ritkedjan | Skriven för projektet | Projektets egen; beställaren äger |
| `shaders/glow-bright.frag` | Skuggningsprogram för ritkedjan | Skriven för projektet | Projektets egen; beställaren äger |
| `shaders/light.frag` | Skuggningsprogram för ritkedjan | Skriven för projektet | Projektets egen; beställaren äger |
| `shaders/pass.vert` | Skuggningsprogram för ritkedjan | Skriven för projektet | Projektets egen; beställaren äger |
| `sounds/bump.json` | Ljudets parametrar | Skriven för projektet | Projektets egen; beställaren äger |
| `sounds/bump.wav` | Ljudfil, 16 bit mono 22 050 Hz | Syntetiserad ur parameterfilen bredvid av `./gradlew sounds` | Projektets egen; beställaren äger |
| `sounds/contact.json` | Ljudets parametrar | Skriven för projektet | Projektets egen; beställaren äger |
| `sounds/contact.wav` | Ljudfil, 16 bit mono 22 050 Hz | Syntetiserad ur parameterfilen bredvid av `./gradlew sounds` | Projektets egen; beställaren äger |
| `sounds/engine.json` | Ljudets parametrar | Skriven för projektet | Projektets egen; beställaren äger |
| `sounds/engine.wav` | Ljudfil, 16 bit mono 22 050 Hz | Syntetiserad ur parameterfilen bredvid av `./gradlew sounds` | Projektets egen; beställaren äger |
| `sounds/explosion.json` | Ljudets parametrar | Skriven för projektet | Projektets egen; beställaren äger |
| `sounds/explosion.wav` | Ljudfil, 16 bit mono 22 050 Hz | Syntetiserad ur parameterfilen bredvid av `./gradlew sounds` | Projektets egen; beställaren äger |
| `sounds/hull-hit.json` | Ljudets parametrar | Skriven för projektet | Projektets egen; beställaren äger |
| `sounds/hull-hit.wav` | Ljudfil, 16 bit mono 22 050 Hz | Syntetiserad ur parameterfilen bredvid av `./gradlew sounds` | Projektets egen; beställaren äger |
| `sounds/landing.json` | Ljudets parametrar | Skriven för projektet | Projektets egen; beställaren äger |
| `sounds/landing.wav` | Ljudfil, 16 bit mono 22 050 Hz | Syntetiserad ur parameterfilen bredvid av `./gradlew sounds` | Projektets egen; beställaren äger |
| `sounds/menu-back.json` | Ljudets parametrar | Skriven för projektet | Projektets egen; beställaren äger |
| `sounds/menu-back.wav` | Ljudfil, 16 bit mono 22 050 Hz | Syntetiserad ur parameterfilen bredvid av `./gradlew sounds` | Projektets egen; beställaren äger |
| `sounds/menu-choose.json` | Ljudets parametrar | Skriven för projektet | Projektets egen; beställaren äger |
| `sounds/menu-choose.wav` | Ljudfil, 16 bit mono 22 050 Hz | Syntetiserad ur parameterfilen bredvid av `./gradlew sounds` | Projektets egen; beställaren äger |
| `sounds/menu-move.json` | Ljudets parametrar | Skriven för projektet | Projektets egen; beställaren äger |
| `sounds/menu-move.wav` | Ljudfil, 16 bit mono 22 050 Hz | Syntetiserad ur parameterfilen bredvid av `./gradlew sounds` | Projektets egen; beställaren äger |
| `sounds/respawn.json` | Ljudets parametrar | Skriven för projektet | Projektets egen; beställaren äger |
| `sounds/respawn.wav` | Ljudfil, 16 bit mono 22 050 Hz | Syntetiserad ur parameterfilen bredvid av `./gradlew sounds` | Projektets egen; beställaren äger |
| `sounds/shield-hit.json` | Ljudets parametrar | Skriven för projektet | Projektets egen; beställaren äger |
| `sounds/shield-hit.wav` | Ljudfil, 16 bit mono 22 050 Hz | Syntetiserad ur parameterfilen bredvid av `./gradlew sounds` | Projektets egen; beställaren äger |
| `sounds/shot.json` | Ljudets parametrar | Skriven för projektet | Projektets egen; beställaren äger |
| `sounds/shot.wav` | Ljudfil, 16 bit mono 22 050 Hz | Syntetiserad ur parameterfilen bredvid av `./gradlew sounds` | Projektets egen; beställaren äger |
| `sounds/type.json` | Ljudets parametrar | Skriven för projektet | Projektets egen; beställaren äger |
| `sounds/type.wav` | Ljudfil, 16 bit mono 22 050 Hz | Syntetiserad ur parameterfilen bredvid av `./gradlew sounds` | Projektets egen; beställaren äger |
| `sounds/warning-fuel.json` | Ljudets parametrar | Skriven för projektet | Projektets egen; beställaren äger |
| `sounds/warning-fuel.wav` | Ljudfil, 16 bit mono 22 050 Hz | Syntetiserad ur parameterfilen bredvid av `./gradlew sounds` | Projektets egen; beställaren äger |
| `sounds/warning-hull.json` | Ljudets parametrar | Skriven för projektet | Projektets egen; beställaren äger |
| `sounds/warning-hull.wav` | Ljudfil, 16 bit mono 22 050 Hz | Syntetiserad ur parameterfilen bredvid av `./gradlew sounds` | Projektets egen; beställaren äger |
| `sounds/wave.json` | Ljudets parametrar | Skriven för projektet | Projektets egen; beställaren äger |
| `sounds/wave.wav` | Ljudfil, 16 bit mono 22 050 Hz | Syntetiserad ur parameterfilen bredvid av `./gradlew sounds` | Projektets egen; beställaren äger |
| `sounds/gravity.json` | The gravity tone: the sound's parameters (`docs/adr/0101`) | Written for the project | The project's own; the customer owns it |
| `sounds/gravity.wav` | Sound file, 16 bit mono 22 050 Hz | Synthesised from the parameter file beside it by `./gradlew sounds` | The project's own; the customer owns it |
| `sounds/sling.json` | The rising tone of a sling: the sound's parameters (`docs/adr/0101`) | Written for the project | The project's own; the customer owns it |
| `sounds/sling.wav` | Sound file, 16 bit mono 22 050 Hz | Synthesised from the parameter file beside it by `./gradlew sounds` | The project's own; the customer owns it |
| `sounds/speed.json` | The tone of speed over the soft limit: the sound's parameters (`docs/adr/0101`) | Written for the project | The project's own; the customer owns it |
| `sounds/speed.wav` | Sound file, 16 bit mono 22 050 Hz | Synthesised from the parameter file beside it by `./gradlew sounds` | The project's own; the customer owns it |
| `sounds/thump.json` | The thump of a passing pressure wave: the sound's parameters (`docs/adr/0101`) | Written for the project | The project's own; the customer owns it |
| `sounds/thump.wav` | Sound file, 16 bit mono 22 050 Hz | Synthesised from the parameter file beside it by `./gradlew sounds` | The project's own; the customer owns it |
| `sounds/pickup.json` | A ship taking a pickup: the sound's parameters (`docs/adr/0134`) | Written for the project | The project's own; the customer owns it |
| `sounds/pickup.wav` | Sound file, 16 bit mono 22 050 Hz | Synthesised from the parameter file beside it by `./gradlew sounds` | The project's own; the customer owns it |
| `sounds/refuel.json` | The tone of a tank filling on a pad: the sound's parameters (`docs/adr/0134`) | Written for the project | The project's own; the customer owns it |
| `sounds/refuel.wav` | Sound file, 16 bit mono 22 050 Hz | Synthesised from the parameter file beside it by `./gradlew sounds` | The project's own; the customer owns it |
| `sounds/flight-missile.json` | A homing missile seeking in flight: the sound's parameters (`docs/adr/0134`) | Written for the project | The project's own; the customer owns it |
| `sounds/flight-missile.wav` | Sound file, 16 bit mono 22 050 Hz | Synthesised from the parameter file beside it by `./gradlew sounds` | The project's own; the customer owns it |
| `sounds/shot-spreader.json` | The spreader's shot: the sound's parameters (`docs/adr/0134`) | Written for the project | The project's own; the customer owns it |
| `sounds/shot-spreader.wav` | Sound file, 16 bit mono 22 050 Hz | Synthesised from the parameter file beside it by `./gradlew sounds` | The project's own; the customer owns it |
| `sounds/shot-rocket.json` | The rocket's shot: the sound's parameters (`docs/adr/0134`) | Written for the project | The project's own; the customer owns it |
| `sounds/shot-rocket.wav` | Sound file, 16 bit mono 22 050 Hz | Synthesised from the parameter file beside it by `./gradlew sounds` | The project's own; the customer owns it |
| `sounds/shot-missile.json` | The homing missile's launch: the sound's parameters (`docs/adr/0134`) | Written for the project | The project's own; the customer owns it |
| `sounds/shot-missile.wav` | Sound file, 16 bit mono 22 050 Hz | Synthesised from the parameter file beside it by `./gradlew sounds` | The project's own; the customer owns it |
| `sounds/shot-laser.json` | The laser's beam: the sound's parameters (`docs/adr/0134`) | Written for the project | The project's own; the customer owns it |
| `sounds/shot-laser.wav` | Sound file, 16 bit mono 22 050 Hz | Synthesised from the parameter file beside it by `./gradlew sounds` | The project's own; the customer owns it |
| `sounds/shot-bomb.json` | A bomb dropped: the sound's parameters (`docs/adr/0134`) | Written for the project | The project's own; the customer owns it |
| `sounds/shot-bomb.wav` | Sound file, 16 bit mono 22 050 Hz | Synthesised from the parameter file beside it by `./gradlew sounds` | The project's own; the customer owns it |
| `sounds/shot-mine.json` | A mine laid: the sound's parameters (`docs/adr/0134`) | Written for the project | The project's own; the customer owns it |
| `sounds/shot-mine.wav` | Sound file, 16 bit mono 22 050 Hz | Synthesised from the parameter file beside it by `./gradlew sounds` | The project's own; the customer owns it |
| `sounds/music-drift-calm.wav` | The calm layer of the music Drift, one loop, as long as the piece's other layers | Synthesised from `music/drift.json` by `./gradlew sounds` | The project's own; the customer owns it |
| `sounds/music-drift-tension.wav` | The tension layer of the music Drift, one loop, as long as the piece's other layers | Synthesised from `music/drift.json` by `./gradlew sounds` | The project's own; the customer owns it |
| `sounds/music-drift-battle.wav` | The battle layer of the music Drift, one loop, as long as the piece's other layers | Synthesised from `music/drift.json` by `./gradlew sounds` | The project's own; the customer owns it |
| `sounds/music-orbit-calm.wav` | The calm layer of the music Orbit, one loop, as long as the piece's other layers | Synthesised from `music/orbit.json` by `./gradlew sounds` | The project's own; the customer owns it |
| `sounds/music-orbit-tension.wav` | The tension layer of the music Orbit, one loop, as long as the piece's other layers | Synthesised from `music/orbit.json` by `./gradlew sounds` | The project's own; the customer owns it |
| `sounds/music-orbit-battle.wav` | The battle layer of the music Orbit, one loop, as long as the piece's other layers | Synthesised from `music/orbit.json` by `./gradlew sounds` | The project's own; the customer owns it |
| `sounds/music-pursuit-calm.wav` | The calm layer of the music Pursuit, one loop, as long as the piece's other layers | Synthesised from `music/pursuit.json` by `./gradlew sounds` | The project's own; the customer owns it |
| `sounds/music-pursuit-tension.wav` | The tension layer of the music Pursuit, one loop, as long as the piece's other layers | Synthesised from `music/pursuit.json` by `./gradlew sounds` | The project's own; the customer owns it |
| `sounds/music-pursuit-battle.wav` | The battle layer of the music Pursuit, one loop, as long as the piece's other layers | Synthesised from `music/pursuit.json` by `./gradlew sounds` | The project's own; the customer owns it |
| `stress/level.json` | The stress level of FX_R19.01, for measuring the frame time: four start points, 196 rocks, a planet with a moon, walls (`docs/adr/0102`). Not in any menu | Made once by a seeded script in the level format, kept as data | The project's own; the customer owns it |
| `stress/sprayer.json` | The stress level's ship: the fighter with the spray and a hull that does not run out (`docs/adr/0102`) | Written for the project | The project's own; the customer owns it |
| `stress/spray.json` | The stress level's weapon: a fan of 12 shots, 60 times a second (`docs/adr/0102`) | Written for the project | The project's own; the customer owns it |
| `text/names/en.json` | The English names of the shipped levels and rule sets, by the names their files give them (FX_R16.09, `docs/adr/0103`) | Written for the project | The project's own; the customer owns it |
| `text/en.json` | Gränssnittets texter på engelska (FX_R16.09) | Skriven för projektet | Projektets egen; beställaren äger |
| `text/sv.json` | Gränssnittets texter på svenska (FX_R16.09) | Skriven för projektet | Projektets egen; beställaren äger |

## Utanför `assets/`

| Material | Vad | Källa | Licens |
|---|---|---|---|
| Typsnittet i libGDX | Not drawn by the game since W9: Titillium Web and, since `0123`, Audiowide draw all its text, the menus, displays, results, the lab and the editor's panel (`docs/adr/0103`; VisUI's own font definitions are taken out of the editor's skin; no `new BitmapFont()` without a font file in `client-gdx` or `desktop`, checked 2026-12-21). The files `lsans-15.fnt` and `lsans-15.png` ("LSans", 15 px) still ship inside libGDX 1.14.2's jar in the package `com.badlogic.gdx.utils`, unused | Följer med libGDX 1.14.2. libGDX's source names it: "the default 15pt Liberation Sans font included in the libgdx JAR file" (`BitmapFont`'s Javadoc in `gdx-1.14.2-sources.jar`); it replaced the earlier `arial-15` in libGDX 1.11.0 (libGDX's `CHANGES`) | **Kontrollerad 2026-12-21 (FX_R15.12).** Liberation Sans: SIL Open Font License 1.1 from version 2.00, GPLv2 with the font exception before it. libGDX names no version and ships no separate licence for the two files; both licences let it ship unchanged inside libGDX's jar, but the OFL asks that a copy carry the font's copyright notice and licence, and the jar carries neither. The game does not draw it. **Left out of the package** since release 1.0: the package's copy of libGDX's jar is made without the two files, and `packageCheck` fails if either is in the package (`desktop/build.gradle.kts`, `unusedEntries`; `docs/adr/0136`, addendum). No library the game uses calls `new BitmapFont()` (libGDX, its LWJGL 3 backend, gdx-freetype and VisUI 1.5.9 checked in their sources, 2026-12-21). |

## Third-party software in the package

What `Fysix2.app` actually carries, found by building it (`./gradlew :desktop:appImage`, 2026-12-21, at `693c59f2` with release stream D's changes) and listing its jars, its native libraries and the strings in them; and the licence each ships under (`docs/adr/0136`). Every licence text is in `desktop/licenses/`, which the package carries as `Contents/licenses/` and the release zip as `Licenses/`, with an index, `README.txt`. `packageCheck` fails when one is missing. The credits (`credits.libraries`, `credits.freetype`, `credits.copyright`) name each part. This settles question 12.8 of W9's playtest (`docs/waves/W9/spelprov.md`) by fact: the review's assumed list was right, and incomplete.

| Part | What in the package | Licence | Text |
|---|---|---|---|
| libGDX 1.14.2 | `gdx`, `gdx-backend-lwjgl3`, `gdx-freetype`, `gdx-jnigen-loader` 2.5.2, the natives `libgdxarm64.dylib` | Apache 2.0 | `Apache-2.0.txt` |
| gdx-controllers 2.2.4 | `gdx-controllers-core`, `gdx-controllers-desktop` | Apache 2.0 | `Apache-2.0.txt` |
| Jamepad 2.26.5.0 | `jamepad`, with the native `libjamepadarm64.dylib` | Apache 2.0 | `Apache-2.0.txt` |
| SDL 2.26.5 | inside `libjamepadarm64.dylib` (its version string reads `SDL-2.26.5`) | zlib | `SDL2-zlib.txt` |
| SDL_GameControllerDB | `gamecontrollerdb.txt` in `gdx-controllers-desktop` | zlib | `SDL_GameControllerDB-zlib.txt` |
| VisUI 1.5.9 | `vis-ui` | Apache 2.0 | `Apache-2.0.txt` |
| Jackson 2.23 | `jackson-core`, `-databind`, `-annotations`, each with its licence and notice inside | Apache 2.0, with the notice | `Apache-2.0.txt`, `Jackson-NOTICE.txt` |
| FastDoubleParser, Schubfach | shaded inside `jackson-core` | MIT; parts of FastDoubleParser under Boost 1.0 | `FastDoubleParser-MIT.txt`, `FastDoubleParser-ThirdParty.txt`, `Schubfach-MIT.txt` |
| LWJGL 3.3.3 | `lwjgl`, `-glfw`, `-openal`, `-opengl`, `-jemalloc`, `-stb`, and their macOS arm64 natives | BSD 3-Clause | `LWJGL-BSD-3-Clause.txt` |
| GLFW 3.4 | `libglfw.dylib` through LWJGL | zlib | `GLFW-zlib.txt` |
| OpenAL Soft 1.23.1 | `libopenal.dylib` through LWJGL, loaded as a separate library | GNU LGPL 2 (Library GPL); parts BSD 3-Clause | `OpenAL-Soft-LGPL-2.0.txt`, `OpenAL-Soft-BSD-3-Clause.txt` |
| jemalloc 5.3.0 | `libjemalloc.dylib` through LWJGL | BSD 2-Clause | `jemalloc-BSD-2-Clause.txt` |
| stb | `liblwjgl_stb.dylib` through LWJGL | MIT or public domain | `stb-MIT-or-public-domain.txt` |
| FreeType | inside `libgdx-freetypearm64.dylib` | FreeType License (FTL), with its acknowledgement in the credits | `FreeType-FTL.txt` |
| JLayer 1.0.1 (libGDX's build) | `jlayer`, a separate jar | GNU LGPL 2.1 | `LGPL-2.1.txt` |
| JOrbis 0.0.17 | `jorbis`, a separate jar | GNU LGPL 2.1 | `LGPL-2.1.txt` |
| The Java runtime 21.0.11 (Eclipse Temurin), by jlink | `Contents/runtime` | GNU GPL 2 with the Classpath Exception | the runtime's own `legal/` folder, one per module, kept by jlink; `packageCheck` requires `legal/java.base/LICENSE` |
| The fonts | Audiowide and Titillium Web, above | SIL Open Font License 1.1 | `Contents/fonts/` (`docs/adr/0124`) |

The texts were taken unchanged from each project's own repository at the version shipped, or from the jar itself (Jackson's), on 2026-12-21. The LGPL parts are separate, unchanged files the player can replace; where their source is, is in `README.txt`. JLayer and JOrbis decode MP3 and Ogg, which the game does not use (its sounds are WAV); they come with libGDX's backend and are shipped as they are.
