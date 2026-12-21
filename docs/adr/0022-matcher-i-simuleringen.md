# 0022 Matcher i simuleringen

**Status:** gäller. 2026-11-30. Våg W3. Tillägg till `sim.api`; inget fryst ändras.

## Sammanhang

Till och med W2 skapades en simulering av en bana, avstämningsvärden, ett antal spelarplatser och ett frö, och alla skepp var likadana. En duell behöver skeppsklasser per spelare, lag, liv och en regeluppsättning (`docs/adr/0021`).

## Beslut

- **`MatchSetup`** är allt en match börjar från: bana, avstämningsvärden, regeluppsättning, de vapen som finns i matchen, en `Pilot` per spelarplats och frö. `Pilot` är skeppsklass, lag och liv; liven får skilja sig mellan platser som handikapp (FX_R09.04).
- **`Simulations.create(MatchSetup)`** och **`Simulations.check(MatchSetup)`** finns bredvid de gamla. Kontrollen prövar varje startpunkt mot det största skeppet och den svagaste motorn bland klasserna, eftersom ett skepp kan komma tillbaka vid vilken startpunkt som helst, och avvisar en klass som bär ett vapen matchen inte har.
- **Den gamla `create(bana, värden, spelare, frö)` skapar flyglabbets värld** och beter sig som förut: skepp av avstämningsvärdena, inga regler utöver banans. Labbets tillståndssumma är oförändrad, eftersom ett skepp av avstämningsvärdena inte har någon tank; resurserna läggs bara till summan för skepp av en klass.
- Skeppet av en klass har klassens radie, rotationsfart och acceleration, där accelerationen är motorkraften delad med totalmassan med bränslet (FX_R03.02). Svängens upptrappning och stopp är gemensamma avstämningsvärden.
- **Gravitationen** är kropparnas dragning plus banans dragning i fast riktning (FX_R04.10), gånger regeluppsättningens gravitationsfaktor. Skeppens och de fria föremålens egna faktorer gäller ovanpå. `WorldView.gravityAt` och banprognosen räknar med samma sak som steget.
- **Regeluppsättningen styr** i den här skivan gravitationsfaktorn, det mjuka fartaket (av i Klassisk: motorn hålls inte tillbaka och farten faller inte tillbaka, bara det hårda taket gäller) och slungbonusen (av i Klassisk). Resten av reglerna får verkan i de skivor som bygger det de gäller.
- Banprognosen räknar med radien hos skeppet på plats 0. Den dag flera spelare har var sin prognos får vyn en fråga per plats.

## Följder

- Att jagaren och labbets skepp är samma skepp med full tank visas av ett test som flyger båda på den medföljande banan med samma reglage och jämför tillståndet efter varje del.
