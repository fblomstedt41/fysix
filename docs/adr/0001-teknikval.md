# 0001 Teknikval

**Status:** gäller. 2026-11-28.

## Sammanhang

Spelet behöver förvrängning av hela bilden och tusentals partiklar, vilket kräver grafikkortet. Gamla Fysix använde Java AWT. Beställaren valde Java med libGDX. Versionerna kontrollerades mot Maven Central och Gradles tjänster 2026-11-28.

## Beslut

| Del | Val |
|---|---|
| Språk | Java 21, genom Gradles verktygskedja (rätt JDK hämtas vid behov) |
| Bygge | Gradle 9.9.3 med wrapper; gemensamma regler i `build-logic/` |
| Grafik, ljud, indata | libGDX 1.14.2 med LWJGL3 |
| Tester | JUnit 6.1.3 |
| Arkitekturregler | ArchUnit 1.5.1, anropat ur vanliga tester |
| Format | Spotless med google-java-format låst till 1.28.0 |
| Statisk kontroll | `-Xlint:all -Werror` och Error Prone 2.53.0 |
| Egenskapstester | Egen liten hjälpklass (`testkit.Props`) i stället för jqwik |
| Fysik | Egen kod i `sim`, inte Box2D |

## Följder

- **Egen fysik** är mer arbete men ger gravitationsmodellen, de tre nivåerna av föremål och determinism under egen kontroll.
- **jqwik valdes bort** eftersom det inte var anpassat till JUnit 6 när beslutet togs. `Props` saknar krympning av felande fall; fröet räcker för att återskapa dem.
- **google-java-format 2.0.0** fanns men var fyra veckor gammal och ändrar mer än blanktecken; 1.28.0 används tills vidare.
- **Error Prone med varningar som fel** stoppar bygget på stilfrågor ibland. Det har hittills gett bättre kod varje gång (se historiken för W0).
- På macOS måste program som öppnar fönster startas med `-XstartOnFirstThread`; bygget sätter det.
