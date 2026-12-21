package net.force2dev.fysix2.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import net.force2dev.fysix2.format.api.BallDef;
import net.force2dev.fysix2.format.api.BaseDef;
import net.force2dev.fysix2.format.api.CrystalDef;
import net.force2dev.fysix2.format.api.FlagDef;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.HoldZoneDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Level format 8 and tuning format 8: the team modes' flags, balls, crystals, bases and zones to
 * hold, and the team of a start point (docs/adr/0081).
 */
class TeamFormatTest {

  private static String fixture(String resource) throws IOException {
    try (InputStream in = TeamFormatTest.class.getResourceAsStream(resource)) {
      assertNotNull(in, "the fixture " + resource + " is missing");
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  private static LevelDef read(String json) {
    return Formats.readLevel(
        new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), "test.json");
  }

  private static void assertRejected(String json, String... expectedInMessage) {
    FormatException error = assertThrows(FormatException.class, () -> read(json));
    for (String expected : expectedInMessage) {
      assertTrue(
          error.getMessage().contains(expected),
          "expected '" + expected + "' in: " + error.getMessage());
    }
  }

  @Test
  @Krav({"FX_R11.14", "FX_R07.03.13"})
  void aLevelWithEveryTeamObjectIsReadWithEachFieldInPlace() throws IOException {
    LevelDef level = read(fixture("/levels/v8/everything.json"));
    assertEquals(FormatVersion.LEVEL, level.formatVersion());
    assertEquals(10, FormatVersion.LEVEL);
    assertEquals(new FlagDef("flagga-a", 800, 1700, 6, 3, 0), level.flags().get(0));
    assertEquals(1, level.flags().get(1).team());
    assertEquals(List.of(new BallDef("boll", 2000, 3000, 12, 40)), level.balls());
    assertEquals(List.of(new CrystalDef("kristall", 2000, 600, 5, 2)), level.crystals());
    assertEquals(new BaseDef("bas-b", 3200, 1700, 120, 1), level.bases().get(1));
    assertEquals(List.of(new HoldZoneDef("ring", 2000, 2000, "", 100, 250)), level.holdZones());
    assertEquals(List.of(0, 1, 0, 1), level.spawns().stream().map(SpawnDef::team).toList());
    // Written and read again, it is the same level.
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeLevel(level, out);
    assertEquals(level, read(out.toString(StandardCharsets.UTF_8)));
  }

  @Test
  @Krav("FX_R11.14")
  void aLevelOfVersionSevenGetsNoTeamObjectsAndEveryStartPointIsEveryTeams() throws IOException {
    for (String sample : List.of("minimal.json", "everything.json")) {
      LevelDef old = read(fixture("/levels/v7/" + sample));
      assertEquals(FormatVersion.LEVEL, old.formatVersion(), sample);
      assertEquals(List.of(), old.flags(), sample);
      assertEquals(List.of(), old.balls(), sample);
      assertEquals(List.of(), old.crystals(), sample);
      assertEquals(List.of(), old.bases(), sample);
      assertEquals(List.of(), old.holdZones(), sample);
      for (SpawnDef spawn : old.spawns()) {
        assertEquals(SpawnDef.ANY_TEAM, spawn.team(), sample + ": every team's start point");
      }
    }
    // Everything else is exactly as the file has it: the current sample is the same level.
    String v7 = fixture("/levels/v7/minimal.json");
    assertEquals(read(fixture("/levels/v8/minimal.json")), read(v7));
    // A version 7 file that already has a field of version 8 is wrong, and so is a new mode.
    for (String list : List.of("flags", "balls", "crystals", "bases", "holdZones")) {
      assertRejected(v7.replace("\"name\"", "\"" + list + "\" : [ ], \"name\""), list, "version 7");
    }
    assertRejected(
        v7.replace("\"headingDegrees\" : 0 }", "\"headingDegrees\" : 0, \"team\" : 0 }"),
        "spawns[0].team",
        "version 7");
    for (String mode : LevelDef.TEAM_MODES) {
      assertRejected(
          v7.replace("[ \"duel\", \"race\" ]", "[ \"duel\", \"" + mode + "\" ]"),
          "modes",
          mode,
          "version 7");
    }
  }

  @Test
  @Krav({"FX_R19.05", "FX_R07.04", "FX_R07.03.13"})
  void eachFieldOfTheTeamObjectsIsCheckedAndAWrongOneIsNamed() throws IOException {
    String json = fixture("/levels/v8/everything.json");
    read(json);
    String flagA =
        "\"id\": \"flagga-a\",\n      \"x\": 800,\n      \"y\": 1700,\n      \"radius\": 6";
    assertTrue(json.contains(flagA), "the sample's flag is written as the test expects");
    assertRejected(json.replace(flagA, flagA.replace("6", "0")), "flags[flagga-a].radius");
    assertRejected(
        json.replace(flagA + ",\n      \"mass\": 3", flagA + ",\n      \"mass\": 0"),
        "flags[flagga-a].mass");
    assertRejected(
        json.replace(
            flagA + ",\n      \"mass\": 3,\n      \"team\": 0",
            flagA + ",\n      \"mass\": 3,\n      \"team\": 2"),
        "flags[flagga-a].team");
    // A flag stands in a base of its team.
    assertRejected(
        json.replace(flagA, flagA.replace("\"x\": 800", "\"x\": 1100")),
        "flags[flagga-a]",
        "base of its team");
    // One flag of each team.
    assertRejected(
        json.replace("\"mass\": 3,\n      \"team\": 1", "\"mass\": 3,\n      \"team\": 0"),
        "flags[flagga-b]",
        "base of its team");
    String ball = "\"id\": \"boll\",\n      \"x\": 2000,\n      \"y\": 3000,\n      \"radius\": 12";
    assertTrue(json.contains(ball));
    assertRejected(json.replace(ball, ball.replace("12", "0")), "balls[boll].radius");
    assertRejected(
        json.replace(ball + ",\n      \"mass\": 40", ball + ",\n      \"mass\": -1"),
        "balls[boll].mass");
    String crystal =
        "\"id\": \"kristall\",\n      \"x\": 2000,\n      \"y\": 600,\n      \"radius\": 5";
    assertTrue(json.contains(crystal));
    assertRejected(json.replace(crystal, crystal.replace("5", "0")), "crystals[kristall].radius");
    assertRejected(
        json.replace(crystal + ",\n      \"mass\": 2", crystal + ",\n      \"mass\": 0"),
        "crystals[kristall].mass");
    String base =
        "\"id\": \"bas-b\",\n      \"x\": 3200,\n      \"y\": 1700,\n      \"radius\": 120";
    assertTrue(json.contains(base));
    assertRejected(
        json.replace(base + ",\n      \"team\": 1", base + ",\n      \"team\": -2"),
        "bases[bas-b].team");
    assertRejected(json.replace(base, base.replace("120", "0")), "bases[bas-b].radius");
    assertRejected(json.replace("\"inner\": 100", "\"inner\": -1"), "holdZones[ring].inner");
    assertRejected(json.replace("\"outer\": 250", "\"outer\": 100"), "holdZones[ring].outer");
    assertRejected(json.replace("\"body\": \"\"", "\"body\": \"ingen\""), "holdZones[ring].body");
    assertRejected(
        json.replace(
            "\"team\": 1\n    },\n    {\n      \"x\": 1000",
            "\"team\": 16\n    },\n    {\n      \"x\": 1000"),
        "spawns[1].team");
    assertRejected(json.replace("\"id\": \"kristall\"", "\"id\": \"nr-7\""), "crystals[nr-7]");
    assertRejected(json.replace("\"id\": \"boll\"", "\"id\": \"ring\""), "ring", "more than once");
  }

  @Test
  @Krav({"FX_R07.04", "FX_R07.03.13"})
  void aLevelHoldsTheObjectsOfItsModesAndWhatEachModeNeeds() throws IOException {
    String json = fixture("/levels/v8/everything.json");
    String modes = "\"battle\",\n    \"flag\",\n    \"collect\",\n    \"ball\",\n    \"hold\"";
    assertTrue(json.contains(modes), "the sample names every team mode as the test expects");
    // An object of a mode the level is not for has no effect, and is refused.
    assertRejected(
        json.replace(modes, "\"battle\",\n    \"collect\",\n    \"ball\",\n    \"hold\""),
        "flags",
        "'flag'");
    assertRejected(
        json.replace(modes, "\"battle\",\n    \"flag\",\n    \"collect\",\n    \"hold\""),
        "balls",
        "'ball'");
    assertRejected(
        json.replace(modes, "\"battle\",\n    \"flag\",\n    \"ball\",\n    \"hold\""),
        "crystals",
        "'collect'");
    assertRejected(
        json.replace(modes, "\"battle\",\n    \"flag\",\n    \"collect\",\n    \"ball\""),
        "holdZones",
        "'hold'");
    // A start point has a team only where a team mode is played.
    String minimal = fixture("/levels/v8/minimal.json");
    assertRejected(
        minimal.replace("\"team\" : -1 }", "\"team\" : 0 }"), "spawns[0].team", "team mode");
    // What each mode needs.
    String bare = minimal.replace("[ \"duel\", \"race\" ]", "[ \"duel\", \"race\", \"MODE\" ]");
    assertRejected(bare.replace("MODE", "flag"), "bases", "team 0");
    assertRejected(bare.replace("MODE", "ball"), "bases", "team 0");
    assertRejected(bare.replace("MODE", "collect"), "crystals", "at least one");
    assertRejected(bare.replace("MODE", "hold"), "holdZones", "at least one");
    assertEquals(List.of(), read(bare.replace("MODE", "battle")).flags(), "Strid needs nothing");
    assertRejected(
        json.replace(
            "\"team\": 1\n    }\n  ],\n  \"holdZones\"",
            "\"team\": 0\n    }\n  ],\n  \"holdZones\""),
        "bases",
        "team 1");
  }

  @Test
  @Krav("FX_R11.14")
  void aTuningFileFromWaveSevenGetsTheTeamModesValues() throws IOException {
    TuningSet old;
    try (InputStream in = TeamFormatTest.class.getResourceAsStream("/data/v7/tuning.json")) {
      assertNotNull(in, "the version 7 tuning fixture is missing");
      old = Formats.readTuning(in, "data/v7/tuning.json");
    }
    assertEquals(FormatVersion.TUNING, old.formatVersion());
    // Version 9 added W9's glow and light (docs/adr/0100), version 10 the camera's values of
    // release 1.0 (docs/adr/0137); a file of W7 passes through 8 and 9 to it.
    assertEquals(10, FormatVersion.TUNING);
    assertEquals(4.0, old.value("mode.reach"));
    assertEquals(3.0, old.value("collect.carry"));
    assertEquals(10.0, old.value("mode.dryTime"));
    TuningSet shipped;
    try (InputStream in =
        java.nio.file.Files.newInputStream(
            java.nio.file.Path.of("..", "assets", "data", "tuning.json"))) {
      shipped = Formats.readTuning(in, "tuning.json");
    }
    assertEquals(
        OldTuning.asAnOldFileHasThem(shipped),
        old.values(),
        "a file of W7 gets the values the game ships");
  }
}
