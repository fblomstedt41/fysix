package net.force2dev.fysix2.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.force2dev.fysix2.format.api.BotsDef;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The bots' data file, {@code data/bots.json} (docs/adr/0063). */
class BotsFormatTest {

  private static final Path FILE = Path.of("..", "assets", "data", "bots.json");

  private static BotsDef read(String json) {
    return Formats.readBots(
        new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), "bots.json");
  }

  @Test
  @Krav({"FX_R12.04", "FX_R18.07"})
  void theShippedFileHoldsHowBotsFlyAndThreeLevels() throws IOException {
    BotsDef bots = read(Files.readString(FILE));
    assertEquals(FormatVersion.BOTS, bots.formatVersion());
    assertEquals(
        List.of("easy", "medium", "hard"), bots.levels().stream().map(BotsDef.Level::id).toList());
    assertEquals(BotsDef.AIM_CURVED, bots.level("hard").aim());
    // Only the hardest level slings and bends its shots (FX_R12.05).
    assertEquals(
        List.of(false, false, true), bots.levels().stream().map(BotsDef.Level::slings).toList());
    assertTrue(bots.behaviour().firingRange() > 0);
  }

  @Test
  @Krav({"FX_R11.14", "FX_R12.07"})
  void aFileOfVersionOneGetsWhatTheComputersShipsNeedAsTheGameShipsIt() throws IOException {
    BotsDef old;
    try (var in = BotsFormatTest.class.getResourceAsStream("/data/v1/bots.json")) {
      old = Formats.readBots(in, "data/v1/bots.json");
    }
    BotsDef shipped = read(Files.readString(FILE));
    assertEquals(FormatVersion.BOTS, old.formatVersion());
    assertEquals(shipped.behaviour(), old.behaviour());
    assertEquals(asInVersionFour(shipped.levels()), old.levels());
    // A file of version 1 may not hold a field of version 2.
    String v1 = Files.readString(FILE).replace("\"formatVersion\" : 5", "\"formatVersion\" : 1");
    FormatException error = assertThrows(FormatException.class, () -> read(v1));
    assertTrue(error.getMessage().contains("notice"), error.getMessage());
  }

  @Test
  @Krav("FX_R18.07")
  void aFileOfVersionTwoGetsTheTeamModesValuesAsTheGameShipsThem() throws IOException {
    // Version 3 moved how the bots share the team modes' tasks from their code into the file
    // (docs/adr/0088); a file of version 2, the one the game shipped before, flies as it did.
    BotsDef old;
    try (var in = BotsFormatTest.class.getResourceAsStream("/data/v2/bots.json")) {
      old = Formats.readBots(in, "data/v2/bots.json");
    }
    BotsDef shipped = read(Files.readString(FILE));
    assertEquals(FormatVersion.BOTS, old.formatVersion());
    assertEquals(shipped.behaviour(), old.behaviour());
    assertEquals(asInVersionFour(shipped.levels()), old.levels());
    assertEquals(3, shipped.behaviour().defendEvery());
    assertEquals(0.7, shipped.behaviour().ballWait());
    assertEquals(0.3, shipped.behaviour().ballGuard());
    assertEquals(0.97, shipped.behaviour().hookReach());
    // A file of version 2 may not hold a field of version 3.
    String v2 = Files.readString(FILE).replace("\"formatVersion\" : 5", "\"formatVersion\" : 2");
    FormatException error = assertThrows(FormatException.class, () -> read(v2));
    assertTrue(error.getMessage().contains("defendEvery"), error.getMessage());
  }

  @Test
  @Krav("FX_R18.07")
  void aFileOfVersionThreeGetsTheAfterburnersShareAsTheGameShipsIt() throws IOException {
    // Version 4 moved how full a tank a duel bot lights its afterburner from out of its code
    // (docs/adr/0092); a file of version 3, the one the game shipped before, flies as the game
    // now does.
    BotsDef old;
    try (var in = BotsFormatTest.class.getResourceAsStream("/data/v3/bots.json")) {
      old = Formats.readBots(in, "data/v3/bots.json");
    }
    BotsDef shipped = read(Files.readString(FILE));
    assertEquals(FormatVersion.BOTS, old.formatVersion());
    assertEquals(shipped.behaviour(), old.behaviour());
    assertEquals(asInVersionFour(shipped.levels()), old.levels());
    assertEquals(0.8, shipped.behaviour().burstAbove());
    // A file of version 3 may not hold a field of version 4.
    String v3 = Files.readString(FILE).replace("\"formatVersion\" : 5", "\"formatVersion\" : 3");
    FormatException error = assertThrows(FormatException.class, () -> read(v3));
    assertTrue(error.getMessage().contains("burstAbove"), error.getMessage());
  }

  /**
   * The shipped levels as a file of version 4 or older reads: none slings, and the hard level aims
   * by the path, as it did before version 5 (docs/adr/0119).
   */
  private static List<BotsDef.Level> asInVersionFour(List<BotsDef.Level> levels) {
    return levels.stream()
        .map(
            l ->
                new BotsDef.Level(
                    l.id(),
                    l.reactionTime(),
                    l.aimError(),
                    l.eagerness(),
                    BotsDef.AIM_CURVED.equals(l.aim()) ? BotsDef.AIM_PATH : l.aim()))
        .toList();
  }

  @Test
  @Krav("FX_R18.07")
  void aFileOfVersionFourGetsTheTricksValuesAndFliesExactlyAsBefore() throws IOException {
    // Version 5 added how a duel bot slings and aims curved, and the levels that do (FX_R12.05,
    // docs/adr/0119); a file of version 4, the one the game shipped before, flies as it flew: no
    // level of it slings, and its hard level aims by the path.
    BotsDef old;
    try (var in = BotsFormatTest.class.getResourceAsStream("/data/v4/bots.json")) {
      old = Formats.readBots(in, "data/v4/bots.json");
    }
    BotsDef shipped = read(Files.readString(FILE));
    assertEquals(FormatVersion.BOTS, old.formatVersion());
    assertEquals(shipped.behaviour(), old.behaviour());
    assertEquals(asInVersionFour(shipped.levels()), old.levels());
    assertEquals(BotsDef.AIM_PATH, old.level("hard").aim());
    assertTrue(old.levels().stream().noneMatch(BotsDef.Level::slings));
    String v4 = Files.readString(FILE).replace("\"formatVersion\" : 5", "\"formatVersion\" : 4");
    // A file of version 4 may not hold a field of version 5,
    FormatException error = assertThrows(FormatException.class, () -> read(v4));
    assertTrue(error.getMessage().contains("slingPass"), error.getMessage());
    // nor the aim that came with it.
    String sample =
        Files.readString(Path.of("src", "test", "resources", "data", "v4", "bots.json"));
    FormatException curved =
        assertThrows(
            FormatException.class,
            () -> read(sample.replace("\"aim\" : \"path\"", "\"aim\" : \"curved\"")));
    assertTrue(curved.getMessage().contains("levels[2].aim"), curved.getMessage());
  }

  @Test
  @Krav("FX_R19.05")
  void aValueTheBotsHaveNoMeaningForIsNamed() throws IOException {
    String text = Files.readString(FILE);
    for (String[] bad :
        new String[][] {
          {"\"id\" : \"hard\"", "\"id\" : \"medium\"", "given twice"},
          {"\"id\" : \"hard\"", "\"id\" : \"Svår\"", "levels[2].id"},
          {"\"aim\" : \"curved\"", "\"aim\" : \"bent\"", "levels[2].aim"},
          {"\"aim\" : \"curved\"", "\"aim\" : null", "levels[2].aim"},
          {",\n    \"slings\" : true", "", "slings"},
          {"\"slingPass\" : 2.0", "\"slingPass\" : 1", "behaviour.slingPass"},
          {"\"slingPass\" : 2.0", "\"slingPass\" : 3", "behaviour.slingPass"},
          {"\"slingEntry\" : 0.6", "\"slingEntry\" : 0", "behaviour.slingEntry"},
          {"\"slingLook\" : 4", "\"slingLook\" : 60", "behaviour.slingLook"},
          {"\"slingGiveUp\" : 15", "\"slingGiveUp\" : -1", "behaviour.slingGiveUp"},
          {"\"slingRest\" : 10", "\"slingRest\" : 0", "behaviour.slingRest"},
          {"\"curveSpan\" : 1.3", "\"curveSpan\" : 4", "behaviour.curveSpan"},
          {"\"curveHeadings\" : 24", "\"curveHeadings\" : 1", "behaviour.curveHeadings"},
          {"\"curveHeadings\" : 24", "\"curveHeadings\" : 24.5", "behaviour.curveHeadings"},
          {"\"curveHeadings\" : 24", "\"curveHeadings\" : 1000", "behaviour.curveHeadings"},
          {"\"curveNarrow\" : 6", "\"curveNarrow\" : -1", "behaviour.curveNarrow"},
          {"\"curveNarrow\" : 6", "\"curveNarrow\" : 100", "behaviour.curveNarrow"},
          {"\"curveMiss\" : 4", "\"curveMiss\" : 0", "behaviour.curveMiss"},
          {"\"curveAimed\" : 0.02", "\"curveAimed\" : 0", "behaviour.curveAimed"},
          {"\"lookAhead\" : 1.5,", "\"lookAhead\" : 1e12,", "behaviour.lookAhead"},
          {"\"eagerness\" : 1,", "\"eagerness\" : 0,", "levels[2].eagerness"},
          {"\"eagerness\" : 1,", "\"eagerness\" : 1.5,", "levels[2].eagerness"},
          {"\"reactionTime\" : 0.05,", "\"reactionTime\" : 0,", "levels[2].reactionTime"},
          {"\"reactionTime\" : 0.05,", "\"reactionTime\" : 3,", "levels[2].reactionTime"},
          {"\"aimError\" : 0,", "\"aimError\" : -0.1,", "levels[2].aimError"},
          {"\"aimError\" : 0,", "\"aimError\" : 1,", "levels[2].aimError"},
          {"\"margin\" : 55,", "\"margin\" : 0,", "behaviour.margin"},
          {"\"notice\" : 600,", "\"notice\" : 0,", "behaviour.notice"},
          {"\"bombMiss\" : 50", "\"bombMiss\" : -1", "behaviour.bombMiss"},
          {"\"defendEvery\" : 3", "\"defendEvery\" : 2.5", "behaviour.defendEvery"},
          {"\"defendEvery\" : 3", "\"defendEvery\" : 1", "behaviour.defendEvery"},
          {"\"ballWait\" : 0.7", "\"ballWait\" : 0", "behaviour.ballWait"},
          {"\"ballGuard\" : 0.3", "\"ballGuard\" : 1.5", "behaviour.ballGuard"},
          {"\"hookReach\" : 0.97", "\"hookReach\" : 1.2", "behaviour.hookReach"},
          {"\"burstAbove\" : 0.8", "\"burstAbove\" : 0", "behaviour.burstAbove"},
          {"\"burstAbove\" : 0.8", "\"burstAbove\" : 1.5", "behaviour.burstAbove"},
          {"\"serviceUntil\" : 0.95,", "\"serviceUntil\" : 0.2,", "behaviour.serviceUntil"},
          {"\"closeIn\" : 0.6,", "\"closeIn\" : 1.2,", "behaviour.closeIn"},
          {"\"detourSteps\" : [ 800, 1600 ]", "\"detourSteps\" : [ 800, -1 ]", "detourSteps"},
          {"\"margin\" : 55,", "\"margin\" : 55, \"courage\" : 1,", "courage"},
          {"\"margin\" : 55,", "", "margin"},
          {"\"formatVersion\" : 5", "\"formatVersion\" : 6", "newer game"},
        }) {
      assertTrue(text.contains(bad[0]), bad[0]);
      FormatException error =
          assertThrows(FormatException.class, () -> read(text.replace(bad[0], bad[1])), bad[1]);
      assertTrue(error.getMessage().contains("bots.json"), error.getMessage());
      assertTrue(error.getMessage().contains(bad[2]), bad[1] + ": " + error.getMessage());
    }
  }

  /**
   * Each name in {@link BotsDef#WHOLE_VALUES} is a number of the bots' behaviour, and the file is
   * refused with that name when it gives a fraction there: the list that keeps a personality from
   * scaling a whole number names only values the reading holds whole (docs/adr/0119).
   */
  @Test
  @Krav("FX_R19.05")
  void everyWholeValueIsANumberOfTheBehaviourThatTheFileMustGiveWhole() throws IOException {
    String text = Files.readString(FILE);
    for (String name : BotsDef.WHOLE_VALUES) {
      assertTrue(
          Arrays.stream(BotsDef.Behaviour.class.getRecordComponents())
              .anyMatch(c -> c.getName().equals(name) && c.getType() == double.class),
          name + " is a number of the behaviour");
      Matcher given = Pattern.compile("\"" + name + "\" : (\\d+)").matcher(text);
      assertTrue(given.find(), name + " in the shipped file");
      String fraction = text.replace(given.group(), "\"" + name + "\" : " + given.group(1) + ".5");
      FormatException error = assertThrows(FormatException.class, () -> read(fraction), name);
      assertTrue(error.getMessage().contains("behaviour." + name), error.getMessage());
    }
  }

  @Test
  @Krav({"FX_R12.04", "FX_R19.05"})
  void aFileWithFewerThanThreeLevelsIsRefused() throws IOException {
    String text = Files.readString(FILE);
    int hard = text.indexOf(", {\n    \"id\" : \"hard\"");
    assertTrue(hard > 0, "the hard level in the file");
    String two = text.substring(0, hard) + " ]\n}\n";
    FormatException error = assertThrows(FormatException.class, () -> read(two));
    assertTrue(error.getMessage().contains("at least 3"), error.getMessage());
  }
}
