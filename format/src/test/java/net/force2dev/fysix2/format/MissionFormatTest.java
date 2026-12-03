package net.force2dev.fysix2.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionChecks;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The mission format, version 1 (docs/adr/0067). */
class MissionFormatTest {

  private static final String FILE = "missions/every-kind.json";

  private static String text(String resource) throws IOException {
    try (InputStream in = MissionFormatTest.class.getResourceAsStream("/" + resource)) {
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  private static MissionDef read(String json) {
    return Formats.readMission(
        new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), "every-kind.json");
  }

  private static LevelDef level() throws IOException {
    try (InputStream in = MissionFormatTest.class.getResourceAsStream("/missions/level.json")) {
      return Formats.readLevel(in, "missions/level.json");
    }
  }

  /** Replaces the first {@code old} after {@code anchor}, which must both be there. */
  private static String after(String json, String anchor, String old, String replacement) {
    int at = json.indexOf(anchor);
    assertTrue(at >= 0, anchor);
    int from = json.indexOf(old, at);
    assertTrue(from >= 0, old + " after " + anchor);
    return json.substring(0, from) + replacement + json.substring(from + old.length());
  }

  private static void assertRefused(String json, String... words) {
    FormatException error = assertThrows(FormatException.class, () -> read(json));
    assertTrue(error.getMessage().startsWith("every-kind.json: "), error.getMessage());
    for (String word : words) {
      assertTrue(error.getMessage().contains(word), error.getMessage() + " lacks " + word);
    }
  }

  @Test
  @Krav("FX_R10.01")
  void aMissionHoldsItsLevelGoalsEventsStartingEquipmentAndTexts() throws IOException {
    MissionDef mission = read(text(FILE));
    assertEquals(FormatVersion.MISSION, mission.formatVersion());
    assertEquals("levels/uppdragsprov.json", mission.level());
    assertEquals("fighter", mission.start().ship());
    assertEquals("afterburner", mission.start().ability());
    assertEquals(List.of(), mission.start().rounds());
    assertEquals(3, mission.start().lives());
    assertEquals(10, mission.goals().size());
    assertEquals(16, mission.events().size());
    assertEquals(List.of("välkommen", "larm"), mission.texts().stream().map(t -> t.id()).toList());
    assertEquals("Välkommen!", mission.texts().get(0).text());
    assertTrue(mission.briefing().startsWith("Ett uppdrag"));
    assertEquals(List.of("fångster"), mission.counters());
    assertEquals(List.of("larm"), mission.flags());
    assertEquals(List.of("nedräkning"), mission.timers());
  }

  @Test
  @Krav({"FX_R10.02", "FX_R10.04", "FX_R10.14"})
  void everyGoalTriggerConditionAndActionOfThisVersionIsFilledInNotProgrammed() throws IOException {
    MissionDef mission = read(text(FILE));
    List<String> goals = new ArrayList<>();
    List<String> triggers = new ArrayList<>();
    List<String> conditions = new ArrayList<>();
    List<String> actions = new ArrayList<>();
    for (MissionDef.Goal goal : mission.goals()) {
      add(goals, goal.type());
    }
    for (MissionDef.Event event : mission.events()) {
      add(triggers, event.when().type());
      event.conditions().forEach(c -> add(conditions, c.type()));
      event.actions().forEach(a -> add(actions, a.type()));
    }
    assertEquals(sorted(MissionDef.Goal.TYPES), sorted(goals));
    assertEquals(sorted(MissionDef.Trigger.TYPES), sorted(triggers));
    assertEquals(sorted(MissionDef.Condition.TYPES), sorted(conditions));
    assertEquals(sorted(MissionDef.Action.TYPES), sorted(actions));
    // The nine goals, the thirteen triggers of the table and the one of FX_R10.04.37, the six
    // conditions and the seventeen actions.
    assertEquals(9, MissionDef.Goal.TYPES.size());
    assertEquals(14, MissionDef.Trigger.TYPES.size());
    assertEquals(6, MissionDef.Condition.TYPES.size());
    assertEquals(18, MissionDef.Action.TYPES.size());
  }

  private static void add(List<String> list, String value) {
    if (!list.contains(value)) {
      list.add(value);
    }
  }

  private static List<String> sorted(List<String> list) {
    return list.stream().sorted().toList();
  }

  @Test
  @Krav({"FX_R10.01", "FX_R19.05"})
  void aValueWithNoMeaningIsNamedWithTheFileAndTheField() throws IOException {
    String json = text(FILE);
    String[][] cases = {
      {"\"formatVersion\"", "1", "2", "formatVersion"},
      {"\"start\"", "\"lives\": 3", "\"lives\": 0", "start.lives"},
      {"\"start\"", "\"afterburner\"", "\"shield\"", "start.ability"},
      {"\"id\": \"överlev\"", "\"survive\"", "\"carry\"", "goals[överlev].type"},
      {
        "\"id\": \"leverera\"",
        "\"maxDamage\": 20",
        "\"maxDamage\": -1",
        "goals[leverera].maxDamage"
      },
      {"\"id\": \"leverera\"", "\"place\": \"basen\"", "\"place\": \"\"", "goals[leverera].place"},
      {"\"id\": \"överlev\"", "\"seconds\": 60", "\"seconds\": -1", "goals[överlev].seconds"},
      {
        "\"id\": \"osedd\"",
        "\"engineSight\": 400",
        "\"engineSight\": 100",
        "goals[osedd].engineSight"
      },
      {"\"id\": \"flygkonst\"", "\"count\": 2", "\"count\": 0", "goals[flygkonst].body, count"},
      {"\"id\": \"död\"", "\"playerDestroyed\"", "\"cargo\"", "events[död].when.type"},
      {"\"id\": \"in\"", "\"enter\"", "\"into\"", "events[in].when.option"},
      {"\"id\": \"räknare\"", "\">=\"", "\"=>\"", "events[räknare].conditions[0].compare"},
      {"\"id\": \"räknare\"", "\"value\": 3", "\"value\": 3.5", "events[räknare].when.value"},
      {"\"id\": \"fart\"", "\"hard\"", "\"nightmare\"", "events[fart].conditions[0].name"},
      {"\"id\": \"asteroiden-ut\"", "\"toggle\"", "\"flip\"", "events[asteroiden-ut].actions[0]"},
      {"\"id\": \"skrov\"", "\"turret\"", "\"teleport\"", "events[skrov].actions[0].type"},
      {
        "\"id\": \"förlorad\"",
        "\"reach\": 500",
        "\"reach\": 0",
        "events[förlorad].actions[0].reach"
      },
      {"\"id\": \"våg\"", "\"delay\": 2", "\"delay\": -2", "events[våg].delay"},
      {"\"id\": \"början\"", "\"välkommen\"", "\"hej\"", "no text named 'hej'"},
      {"\"id\": \"plock\"", "\"nedräkning\"", "\"klockan\"", "no timer named 'klockan'"},
      {"\"briefing\"", "\"timeLimit\": 600", "\"timeLimit\": 1e7", "timeLimit"},
      {"\"id\": \"förlorad\"", "\"x\": 800", "\"x\": 0.0000001", "events[förlorad].actions[0].x"},
    };
    for (String[] bad : cases) {
      assertRefused(after(json, bad[0], bad[1], bad[2]), bad[3]);
    }
    // A field the file lacks, one it should not have, and one given twice.
    assertRefused(after(json, "\"id\": \"flygkonst\"", "\"sling\": \"måne\",", ""), "sling");
    assertRefused(
        json.replace("\"timeLimit\": 600,", "\"timeLimit\": 600, \"stars\": 3,"), "stars");
    assertRefused(
        json.replace("\"timeLimit\": 600,", "\"timeLimit\": 600, \"timeLimit\": 5,"), "twice");
  }

  @Test
  @Krav("FX_R10.14")
  void aFieldItsTypeDoesNotUseIsRefusedSoThatEveryFieldWrittenHasAnEffect() throws IOException {
    String json = text(FILE);
    assertRefused(
        after(json, "\"id\": \"överlev\"", "\"place\": \"\"", "\"place\": \"basen\""),
        "goals[överlev].place",
        "not used");
    assertRefused(
        after(json, "\"id\": \"början\"", "\"zone\": \"\"", "\"zone\": \"basen\""),
        "events[början].when.zone",
        "not used");
    assertRefused(
        after(json, "\"name\": \"välkommen\"", "\"value\": 0", "\"value\": 2"),
        "events[början].actions[0].value",
        "not used");
  }

  @Test
  @Krav("FX_R10.03")
  void aMissionThatCanNeverBeWonIsRefused() throws IOException {
    MissionDef mission = read(text(FILE));
    List<MissionDef.Goal> keep =
        mission.goals().stream()
            .filter(goal -> goal.type().equals(MissionDef.Goal.PROTECT))
            .toList();
    MissionDef onlyProtect = withGoals(mission, 0, keep);
    FormatException error =
        assertThrows(FormatException.class, () -> MissionChecks.structure(onlyProtect, "m.json"));
    assertTrue(error.getMessage().contains("never be won"), error.getMessage());
    // With a time limit it ends: won if the container is kept.
    MissionChecks.structure(withGoals(mission, 60, keep), "m.json");
  }

  private static MissionDef withGoals(
      MissionDef mission, double limit, List<MissionDef.Goal> goals) {
    return new MissionDef(
        1,
        "x",
        "levels/x.json",
        "",
        mission.start(),
        limit,
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        goals,
        List.of(),
        List.of(),
        "",
        "");
  }

  @Test
  @Krav("FX_R10.03")
  void aRequiredGoalHiddenAndNeverShownIsRefused() throws IOException {
    String json = text(FILE);
    String noShow = after(json, "\"id\": \"in\"", "\"show\"", "\"hide\"");
    assertRefused(noShow, "goals[samla].hidden", "never judged");
  }

  @Test
  @Krav("FX_R10.12")
  void whatTheMissionNamesIsFoundInItsLevelByNameAndKind() throws IOException {
    LevelDef level = level();
    String json = text(FILE);
    assertEquals(List.of(), MissionChecks.references(read(json), level));
    String[][] cases = {
      {
        "\"id\": \"nå-målet\"",
        "\"målet\"",
        "\"sten\"",
        "goals[nå-målet].place",
        "zone, gate or pad"
      },
      {"\"id\": \"förstör\"", "\"torn\"", "\"sten\"", "goals[förstör].objects", "destroyed"},
      {"\"id\": \"förstör\"", "\"anfall\"", "\"försvar\"", "goals[förstör].group", "försvar"},
      {"\"id\": \"osedd\"", "\"vakt\"", "\"torn\"", "goals[osedd].objects", "computer ship"},
      {"\"id\": \"flygkonst\"", "\"planet\"", "\"virvel\"", "goals[flygkonst].body", "body"},
      {"\"id\": \"landat\"", "\"platta\"", "\"basen\"", "events[landat].when.object", "pad, wall"},
      {"\"id\": \"plock\"", "\"nyckel\"", "\"tank2\"", "events[plock].when.object", "pickup"},
      {"\"id\": \"förstörd\"", "\"anfall\"", "\"försvar\"", "events[förstörd].actions[0]", "group"},
      {"\"id\": \"fart\"", "\"måne\"", "\"planet\"", "events[fart].actions[0].object", "orbit"},
      {"\"id\": \"våg\"", "\"sten\"", "\"torn\"", "events[våg].actions[0].object", "loose object"},
      {"\"id\": \"in\"", "\"basen\"", "\"baser\"", "events[in].when.zone", "zone"},
      {"\"id\": \"död\"", "\"virvel\"", "\"porten\"", "events[död].actions[0].object", "gravity"},
      {"\"id\": \"skrov\"", "\"sluss\"", "\"torn\"", "events[skrov].actions[1].object", "door"},
      {"\"id\": \"leverera\"", "\"låda\"", "\"sten\"", "goals[leverera].objects", "cargo"},
      {"\"id\": \"leverera\"", "\"basen\"", "\"porten\"", "goals[leverera].place", "zone"},
      {"\"id\": \"lämnad\"", "\"låda\"", "\"sten\"", "events[lämnad].when.object", "cargo"},
      {
        "\"id\": \"lämnad\"",
        "\"object\": \"låda\",\n          \"compare\"",
        "\"object\": \"sten\",\n          \"compare\"",
        "events[lämnad].conditions[0].object",
        "pickup or cargo"
      },
    };
    for (String[] bad : cases) {
      List<String> problems =
          MissionChecks.references(read(after(json, bad[0], bad[1], bad[2])), level);
      assertEquals(1, problems.size(), problems.toString());
      assertTrue(problems.get(0).startsWith(bad[3]), problems.get(0));
      assertTrue(problems.get(0).contains(bad[4]), problems.get(0));
    }
  }

  @Test
  @Krav("FX_R10.12")
  void theCheckOfNamesNeverThrows() throws IOException {
    MissionDef broken =
        new MissionDef(
            1, null, null, null, null, 0, null, null, null, null, null, null, null, null, null);
    List<String> problems = MissionChecks.references(broken, level());
    assertEquals(1, problems.size());
    assertTrue(problems.get(0).contains("name"), problems.toString());
    List<String> noLevel = MissionChecks.references(read(text(FILE)), null);
    assertEquals(1, noLevel.size(), noLevel.toString());
  }

  @Test
  @Krav("FX_R10.10")
  void theBuilderGivesLimitsOfTimeFuelAndDamageForOneToThreeStars() throws IOException {
    MissionDef mission = read(text(FILE));
    assertEquals(
        List.of(
            new MissionDef.Star(0, 0, 0),
            new MissionDef.Star(300, 0, 50),
            new MissionDef.Star(180, 60, 20)),
        mission.stars());
    // None is a mission that gives no stars; a fourth is refused.
    String none =
        text(FILE)
            .replaceFirst(
                "(?s)\"stars\": \\[.*?\\],\n  \"summaryLost\"",
                "\"stars\": [],\n  \"summaryLost\"");
    assertEquals(List.of(), read(none).stars());
    String four =
        after(
            text(FILE),
            "\"stars\"",
            "{ \"seconds\": 0, \"fuel\": 0, \"damage\": 0 },",
            "{ \"seconds\": 0, \"fuel\": 0, \"damage\": 0 }, "
                + "{ \"seconds\": 0, \"fuel\": 0, \"damage\": 0 },");
    assertRefused(four, "stars", "at most 3");
  }

  @Test
  @Krav("FX_R10.10")
  void aStarAsksNoLessThanTheOneBeforeItAndNoLimitIsNegative() throws IOException {
    String json = text(FILE);
    // The third star asks 180 s; the second's 300 s cannot be beaten by asking 400.
    assertRefused(
        after(json, "\"stars\"", "\"seconds\": 180", "\"seconds\": 400"),
        "stars[2].seconds",
        "no less than the star before");
    // The second asks 50 damage at most; the third may not drop the limit.
    assertRefused(
        after(json, "\"stars\"", "\"damage\": 20", "\"damage\": 0"),
        "stars[2].damage",
        "no less than the star before");
    // The fuel too: with 40 units asked by the second, the third can neither ask 60 nor none.
    String fuelBefore =
        after(json, "\"stars\"", "\"seconds\": 300, \"fuel\": 0", "\"seconds\": 300, \"fuel\": 40");
    assertRefused(fuelBefore, "stars[2].fuel", "no less than the star before");
    assertRefused(
        after(fuelBefore, "\"stars\"", "\"fuel\": 60", "\"fuel\": 0"),
        "stars[2].fuel",
        "no less than the star before");
    assertEquals(
        new MissionDef.Star(180, 40, 20),
        read(after(fuelBefore, "\"stars\"", "\"fuel\": 60", "\"fuel\": 40")).stars().get(2));
    assertRefused(
        after(json, "\"stars\"", "\"fuel\": 60", "\"fuel\": -5"),
        "stars[2].fuel",
        "must not be negative");
    // The seconds and the damage too, also where the star before asks nothing and the limit would
    // otherwise be read.
    String noneBefore =
        after(
            json,
            "\"stars\"",
            "\"seconds\": 300, \"fuel\": 0, \"damage\": 50",
            "\"seconds\": 0, \"fuel\": 0, \"damage\": 0");
    assertRefused(
        after(noneBefore, "\"stars\"", "\"seconds\": 180", "\"seconds\": -1"),
        "stars[2].seconds",
        "0 for any");
    assertRefused(
        after(noneBefore, "\"stars\"", "\"damage\": 20", "\"damage\": -5"),
        "stars[2].damage",
        "must not be negative");
    assertEquals(new MissionDef.Star(180, 60, 20), read(noneBefore).stars().get(2));
  }

  @Test
  @Krav("FX_R10.07")
  void aMissionHasASummaryForAWinAndOneForALoss() throws IOException {
    MissionDef mission = read(text(FILE));
    assertEquals("Väl flugit.", mission.summaryWon());
    assertEquals("Försök igen.", mission.summaryLost());
    assertRefused(text(FILE).replace("\"summaryLost\": \"Försök igen.\",\n", ""), "summaryLost");
  }

  @Test
  @Krav({"FX_R09.02", "FX_R09.01.03"})
  void aLevelCanBeMadeForMissions() throws IOException {
    assertTrue(LevelDef.MODES.contains(LevelDef.MODE_MISSION));
    assertEquals(List.of("mission"), level().modes());
  }
}
