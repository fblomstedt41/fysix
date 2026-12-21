package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.List;
import net.force2dev.fysix2.clientcore.MemoryHome;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.RecordsDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.sim.api.RaceStatus;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The best time on each level, kept in the player's own files (W5). */
class BestTimesTest {

  private static final String LEVEL = "levels/runt-planeten.json";
  private static final System.Logger LOG = System.getLogger("test");

  /** The results in the game's first language. */
  private static final Texts SWEDISH =
      Texts.read(
              path -> {
                try {
                  return java.nio.file.Files.readAllBytes(
                      java.nio.file.Path.of(System.getProperty("fysix.assets")).resolve(path));
                } catch (java.io.IOException e) {
                  throw new java.io.UncheckedIOException(e);
                }
              })
          .get("sv");

  private static RuleSet rules(String id, String name, List<String> standardFor) {
    return new RuleSet(
        FormatVersion.RULES,
        id,
        name,
        standardFor,
        3,
        0,
        true,
        1,
        1,
        true,
        false,
        true,
        true,
        true,
        true,
        1,
        false,
        false);
  }

  private static final RuleSet MODERN = rules("modern", "Modern", List.of("duel", "race"));
  private static final RuleSet CLASSIC = rules("klassisk", "Klassisk", List.of());

  private static RaceStatus done(double seconds) {
    return new RaceStatus(0, 5, true, seconds);
  }

  private static List<String> race(BestTimes times, RuleSet rules, double seconds) {
    return times.afterRace(
        LEVEL,
        "race",
        rules,
        List.of(done(seconds)),
        List.of(false),
        List.of(),
        List.of(),
        SWEDISH);
  }

  @Test
  @Krav({"FX_R09.05", "FX_R13.04", "FX_R19.09"})
  void aFasterTimeIsKeptPerLevelAndRuleSetAndSurvivesARestart() {
    MemoryHome home = new MemoryHome();
    BestTimes times = new BestTimes(home, LOG);
    assertEquals(
        List.of("Bästa tid på banan med Modern: 42.5 s  Nytt rekord!"), race(times, MODERN, 42.5));
    assertEquals(
        List.of("Bästa tid på banan med Modern: 42.5 s"),
        race(times, MODERN, 50),
        "a slower time is no record");
    assertEquals(
        List.of("Bästa tid på banan med Modern: 40.0 s  Nytt rekord!"), race(times, MODERN, 40));
    // The game is started again: the best time was saved in the player's own files.
    BestTimes again = new BestTimes(home, LOG);
    assertEquals(40, again.best(LEVEL, "race", "modern").seconds());
    assertNull(again.best(LEVEL, "race", "klassisk"), "each rule set has its own");
    assertNull(again.best("levels/annan.json", "race", "modern"), "and each level");
  }

  @Test
  @Krav("FX_R13.04")
  void aTimeSetWithOtherRulesThanTheModesStandardIsMarkedAsChangedRules() {
    MemoryHome home = new MemoryHome();
    BestTimes times = new BestTimes(home, LOG);
    assertEquals(
        List.of("Bästa tid på banan med Klassisk: 61.0 s  (Ändrade regler)  Nytt rekord!"),
        race(times, CLASSIC, 61));
    assertTrue(
        new BestTimes(home, LOG).best(LEVEL, "race", "klassisk").changedRules(), "on file too");
    race(times, MODERN, 70);
    assertFalse(times.best(LEVEL, "race", "modern").changedRules(), "the standard is not marked");
  }

  @Test
  @Krav("FX_R09.05")
  void aBotsTimeAndAnUnfinishedRaceAreNoRecord() {
    MemoryHome home = new MemoryHome();
    BestTimes times = new BestTimes(home, LOG);
    assertEquals(
        List.of(),
        times.afterRace(
            LEVEL,
            "race",
            MODERN,
            List.of(done(30), new RaceStatus(3, 5, false, 90)),
            List.of(true, false),
            List.of(),
            List.of(),
            SWEDISH));
    assertTrue(home.files.isEmpty(), "nothing written");
    // The fastest of two players is the one kept.
    times.afterRace(
        LEVEL,
        "race",
        MODERN,
        List.of(done(55), done(48)),
        List.of(false, false),
        List.of(),
        List.of(),
        SWEDISH);
    assertEquals(48, times.best(LEVEL, "race", "modern").seconds());
  }

  @Test
  @Krav("FX_R19.10")
  void aBrokenRecordsFileIsSetAsideAndTheGameStartsWithoutBestTimes() {
    MemoryHome home = new MemoryHome();
    byte[] broken = "{ \"formatVersion\": 1, \"records\": [ {".getBytes(StandardCharsets.UTF_8);
    home.files.put(BestTimes.FILE, broken);
    BestTimes times = new BestTimes(home, LOG);
    assertEquals(
        "Rekorden gick inte att läsa och är sparade som rekord.json.trasig.",
        times.notice(SWEDISH));
    assertArrayEquals(broken, home.files.get("rekord.json.trasig"), "kept for the player");
    assertNull(home.files.get(BestTimes.FILE));
    assertEquals(
        List.of("Bästa tid på banan med Modern: 50.0 s  Nytt rekord!"), race(times, MODERN, 50));
    assertEquals("", new BestTimes(home, LOG).notice(SWEDISH), "the new file reads");
  }

  @Test
  @Krav("FX_R16.09")
  void theBestTimeAndABrokenFileAreToldInTheLanguageInForce() {
    Texts english =
        Texts.read(
                path -> {
                  try {
                    return java.nio.file.Files.readAllBytes(
                        java.nio.file.Path.of(System.getProperty("fysix.assets")).resolve(path));
                  } catch (java.io.IOException e) {
                    throw new java.io.UncheckedIOException(e);
                  }
                })
            .get("en")
            // The game tells the texts the key of each shipped rule set's name (docs/adr/0103).
            .naming(java.util.Map.of("Klassisk", "rules.klassisk"));
    MemoryHome home = new MemoryHome();
    home.files.put(BestTimes.FILE, "{".getBytes(StandardCharsets.UTF_8));
    BestTimes times = new BestTimes(home, LOG);
    assertEquals(
        "Your best times could not be read and were saved as rekord.json.trasig.",
        times.notice(english));
    assertEquals(
        List.of("Best time on this level (Classic): 61.0 s  (modified rules)  New record!"),
        times.afterRace(
            LEVEL,
            "race",
            CLASSIC,
            List.of(done(61)),
            List.of(false),
            List.of(),
            List.of(),
            english));
  }

  @Test
  @Krav("FX_R09.06")
  void eachProfileKeepsTheGhostOfItsOwnBestLapAndASlowerOneLeavesIt() {
    MemoryHome home = new MemoryHome();
    BestTimes times = new BestTimes(home, LOG);
    List<RecordsDef.Sample> ada = List.of(new RecordsDef.Sample(0, 1, 1, 0));
    List<RecordsDef.Sample> bo = List.of(new RecordsDef.Sample(0, 2, 2, 0));
    List<RecordsDef.Sample> guest = List.of(new RecordsDef.Sample(0, 4, 4, 0));
    List<RecordsDef.Sample> bot = List.of(new RecordsDef.Sample(0, 3, 3, 0));
    times.afterRace(
        LEVEL,
        "race",
        MODERN,
        List.of(done(55), done(48), done(50), done(30)),
        List.of(false, false, false, true),
        List.of("Ada", "Bo", "", ""),
        List.of(ada, bo, guest, bot),
        SWEDISH);
    // The best time is the fastest person's, Bo's; each profile keeps its own lap.
    assertEquals(48, times.best(LEVEL, "race", "modern").seconds());
    assertEquals(ada, times.ghost("Ada", LEVEL, "race", "modern"), "Ada's own, though slower");
    assertEquals(bo, times.ghost("Bo", LEVEL, "race", "modern"));
    assertEquals(guest, times.ghost("", LEVEL, "race", "modern"), "a person without a profile");
    assertEquals(List.of(), times.ghost("Cleo", LEVEL, "race", "modern"), "none flown");
    // Kept in the file, and read again in the next run.
    assertEquals(ada, new BestTimes(home, LOG).ghost("Ada", LEVEL, "race", "modern"));
    // A slower lap leaves a profile's ghost; a faster one, though no best time, replaces it.
    List<RecordsDef.Sample> adaFaster = List.of(new RecordsDef.Sample(0, 5, 5, 0));
    times.afterRace(
        LEVEL,
        "race",
        MODERN,
        List.of(done(60), done(52)),
        List.of(false, false),
        List.of("Bo", "Ada"),
        List.of(ada, adaFaster),
        SWEDISH);
    assertEquals(bo, times.ghost("Bo", LEVEL, "race", "modern"), "a slower lap leaves it");
    assertEquals(adaFaster, times.ghost("Ada", LEVEL, "race", "modern"));
    assertEquals(48, times.best(LEVEL, "race", "modern").seconds());
    assertEquals(adaFaster, new BestTimes(home, LOG).ghost("Ada", LEVEL, "race", "modern"));
  }
}
