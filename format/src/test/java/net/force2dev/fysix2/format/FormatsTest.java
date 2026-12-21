package net.force2dev.fysix2.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.ContainerDef;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.GravityPointDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MineDef;
import net.force2dev.fysix2.format.api.PathDef;
import net.force2dev.fysix2.format.api.PickupDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.StarDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.TurretDef;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.format.api.WaveDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.format.api.WormholeDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

class FormatsTest {

  private static final Path ASSETS = Path.of("..", "assets");

  /** The example level in the current version of the format. */
  private static String minimal() throws IOException {
    return fixture("/levels/v10/minimal.json");
  }

  /**
   * The same level as it was written in version 6, at W6's gate (docs/adr/0069), before doors,
   * cargo, anchored and reset objects and the mode Mission.
   */
  private static String minimalV6() throws IOException {
    return fixture("/levels/v6/minimal.json");
  }

  /** The same level as it was written in version 5, before stars, turrets and mines. */
  private static String minimalV5() throws IOException {
    return fixture("/levels/v5/minimal.json");
  }

  /** The same level as it was written in version 4, before it said how its world behaves. */
  private static String minimalV4() throws IOException {
    return fixture("/levels/v4/minimal.json");
  }

  /** The same level as it was written in version 3, before a loose object had a hull. */
  private static String minimalV3() throws IOException {
    return fixture("/levels/v3/minimal.json");
  }

  /** The same level as it was written in version 2, before a level could pull in one direction. */
  private static String minimalV2() throws IOException {
    return fixture("/levels/v2/minimal.json");
  }

  /** The same level as it was written in version 1, before bodies had a slingshot bonus. */
  private static String minimalV1() throws IOException {
    return fixture("/levels/v1/minimal.json");
  }

  private static String fixture(String resource) throws IOException {
    try (InputStream in = FormatsTest.class.getResourceAsStream(resource)) {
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
    assertTrue(error.getMessage().startsWith("test.json: "), error.getMessage());
    for (String expected : expectedInMessage) {
      assertTrue(
          error.getMessage().contains(expected),
          "expected '" + expected + "' in: " + error.getMessage());
    }
  }

  @Test
  @Krav({"FX_R11.14", "FX_R07.01"})
  void aLevelOfTheCurrentVersionIsReadWithEveryFieldInPlace() throws IOException {
    LevelDef level = read(minimal());
    assertEquals(10, level.formatVersion());
    assertEquals(
        List.of(
            new WormholeDef("in", 150, 400, 30, "ut"), new WormholeDef("ut", 600, 300, 20, "in")),
        level.wormholes());
    assertEquals("orbit", level.music());
    assertEquals(new StarDef(10, 120), level.bodies().get(0).star());
    assertNull(level.bodies().get(1).star());
    assertEquals(
        List.of(new TurretDef("torn", 300, 40, -1, "cannon", 90, 120, 90, 40)), level.turrets());
    assertEquals(
        List.of(new PickupDef("tank", 700, 200, 30, 0, "bomb", 2, 1, 1.5)), level.pickups());
    assertEquals(
        List.of(new ContainerDef("fat", 200, 600, 8, 20, 10, 1500, false, true)),
        level.containers());
    assertEquals(List.of(new MineDef("mina", 900, 300, true, -1, 40, 800)), level.mines());
    assertEquals("En liten bana", level.description());
    assertEquals("Provet", level.builder());
    assertEquals(LevelDef.EDGE_SOFT, level.edge());
    assertEquals(0.05, level.drag());
    assertEquals(LevelDef.FUEL_SCARCE, level.fuel());
    assertEquals(List.of("duel", "race"), level.modes());
    assertEquals("sling", level.gravityRole());
    assertEquals(200.0, level.minView());
    assertEquals(3000.0, level.maxView());
    assertEquals(new WallDef.Material(1.5, 0, 3, 25), level.walls().get(0).material());
    assertEquals(
        List.of(new GravityPointDef("virvel", 800, 600, 20, -60, 200)), level.gravityPoints());
    assertEquals("Minimal", level.name());
    assertEquals(new Point(0, -40), level.uniformGravity());
    assertTrue(level.deadlyWalls());
    assertEquals(1000.0, level.width());
    assertEquals(800.0, level.height());
    assertEquals(4, level.walls().get(0).points().size());
    assertEquals(2, level.bodies().size());
    assertEquals(0.15, level.bodies().get(0).slingBonus());
    assertEquals("planet", level.bodies().get(1).orbit().around());
    assertEquals(30.0, level.bodies().get(1).orbit().periodSeconds());
    assertEquals(60.0, level.freeBodies().get(0).velocityX());
    assertEquals(100.0, level.spawns().get(0).x());
  }

  @Test
  @Krav({"FX_R11.14", "FX_R04.14"})
  void aLevelWrittenInVersionOneIsReadAndBroughtUpToTheCurrentVersion() throws IOException {
    // Version 1 had no slingshot bonus. Read today, the level says version 3, every body has a
    // bonus of zero, and everything else is exactly as in the file.
    LevelDef old = read(minimalV1());
    assertEquals(FormatVersion.LEVEL, old.formatVersion());
    for (BodyDef body : old.bodies()) {
      assertEquals(0.0, body.slingBonus(), body.id());
    }
    LevelDef current =
        read(ordinary(minimal()).replace("\"slingBonus\" : 0.15", "\"slingBonus\" : 0"));
    assertEquals(current, old);
    // Written again it is a file of the current version, which reads back the same.
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeLevel(old, out);
    String written = out.toString(StandardCharsets.UTF_8);
    assertTrue(written.contains("\"formatVersion\" : 10"), written);
    assertTrue(written.contains("\"hull\""), written);
    assertTrue(written.contains("\"slingBonus\""), written);
    assertEquals(old, read(written));
    // A version 1 file with a field that only version 2 knows is still wrong where it is wrong:
    // an unknown field is not forgiven because the file is old.
    assertRejected(minimalV1().replace("\"name\"", "\"colour\" : \"red\", \"name\""), "colour");
  }

  @Test
  @Krav({"FX_R07.01", "FX_R11.14"})
  void aLevelOfVersionFourGetsAWallAtTheEdgeNoDragAFullTankAndTheDuel() throws IOException {
    LevelDef old = read(minimalV4());
    assertEquals(FormatVersion.LEVEL, old.formatVersion());
    assertEquals(
        read(ordinary(minimal())).walls(), old.walls(), "the walls as they were, of the standard");
    assertEquals(WallDef.Material.STANDARD, old.walls().get(0).material());
    assertEquals(LevelDef.EDGE_WALL, old.edge());
    assertEquals(0.0, old.drag());
    assertEquals(LevelDef.FUEL_PLENTY, old.fuel());
    assertEquals(List.of("duel"), old.modes());
    assertEquals("none", old.gravityRole());
    assertEquals("", old.description());
    assertEquals(LevelDef.DEFAULT_MIN_VIEW, old.minView());
    assertEquals(LevelDef.DEFAULT_MAX_VIEW, old.maxView());
    // A version 4 file that already has a field of version 5 is wrong.
    assertRejected(minimalV4().replace("\"name\"", "\"edge\" : \"wall\", \"name\""), "edge");
  }

  @Test
  @Krav({"FX_R07.01", "FX_R19.05"})
  void eachWorldSettingOfALevelIsCheckedAndAWrongOneIsNamed() throws IOException {
    String json = minimal();
    assertRejected(json.replace("\"edge\" : \"soft\"", "\"edge\" : \"rubber\""), "edge");
    assertRejected(json.replace("\"fuel\" : \"scarce\"", "\"fuel\" : \"lots\""), "fuel");
    assertRejected(json.replace("\"drag\" : 0.05", "\"drag\" : -1"), "drag");
    assertRejected(json.replace("\"drag\" : 0.05", "\"drag\" : 1.5"), "drag");
    assertRejected(json.replace("\"modes\" : [ \"duel\", \"race\" ]", "\"modes\" : [ ]"), "modes");
    assertRejected(
        json.replace("\"modes\" : [ \"duel\", \"race\" ]", "\"modes\" : [ \"golf\" ]"), "golf");
    assertRejected(
        json.replace("\"gravityRole\" : \"sling\"", "\"gravityRole\" : \"decor\""), "gravityRole");
    assertRejected(json.replace("\"minView\" : 200", "\"minView\" : 4000"), "minView");
    assertRejected(json.replace("\"minView\" : 200", "\"minView\" : 0"), "minView");
    assertRejected(
        json.replace("\"bounce\" : 1.5", "\"bounce\" : -1"), "walls[golv].material.bounce");
    assertRejected(
        json.replace("\"damage\" : 3", "\"damage\" : -3"), "walls[golv].material.damage");
    assertRejected(
        json.replace("\"coreRadius\" : 20", "\"coreRadius\" : 0"),
        "gravityPoints[virvel].coreRadius");
    assertRejected(
        json.replace("\"strength\" : -60", "\"strength\" : -6000"),
        "gravityPoints[virvel].strength");
    assertRejected(
        json.replace("\"range\" : 200 }", "\"range\" : 10 }"), "gravityPoints[virvel].range");
  }

  /** The example level without the pull in one direction and with ordinary walls. */
  private static String ordinary(String level) {
    return level
        .replace(
            "\"uniformGravity\" : { \"x\" : 0, \"y\" : -40 }",
            "\"uniformGravity\" : { \"x\" : 0, \"y\" : 0 }")
        .replace("\"deadlyWalls\" : true", "\"deadlyWalls\" : false")
        .replace("\"description\" : \"En liten bana\"", "\"description\" : \"\"")
        .replace("\"builder\" : \"Provet\"", "\"builder\" : \"\"")
        .replace("\"edge\" : \"soft\"", "\"edge\" : \"wall\"")
        .replace("\"drag\" : 0.05", "\"drag\" : 0")
        .replace("\"fuel\" : \"scarce\"", "\"fuel\" : \"plenty\"")
        .replace("\"modes\" : [ \"duel\", \"race\" ]", "\"modes\" : [ \"duel\" ]")
        .replace("\"gravityRole\" : \"sling\"", "\"gravityRole\" : \"none\"")
        .replace("\"minView\" : 200", "\"minView\" : 160")
        .replace("\"maxView\" : 3000", "\"maxView\" : 2400")
        .replace(
            "\"material\" : { \"bounce\" : 1.5, \"friction\" : 0, \"damage\" : 3, \"toughness\" : 25 }",
            "\"material\" : { \"bounce\" : 1, \"friction\" : 1, \"damage\" : 1, \"toughness\" : 0 }")
        .replaceAll("\"gravityPoints\" : \\[[^\\]]*\\]", "\"gravityPoints\" : [ ]")
        .replaceAll("\"wormholes\" : \\[[^\\]]*\\]", "\"wormholes\" : [ ]")
        .replaceAll("\"gates\" : \\[[^\\]]*\\]", "\"gates\" : [ ]")
        .replace(STAR, ", \"star\" : null")
        .replaceAll("\"turrets\" : \\[[^\\]]*\\]", "\"turrets\" : [ ]")
        .replaceAll("\"pickups\" : \\[[^\\]]*\\]", "\"pickups\" : [ ]")
        .replaceAll("\"containers\" : \\[[^\\]]*\\]", "\"containers\" : [ ]")
        .replaceAll("\"mines\" : \\[[^\\]]*\\]", "\"mines\" : [ ]")
        .replaceAll(ENEMIES, "\"enemies\" : [ ],")
        .replaceAll(PATHS, "\"paths\" : [ ],");
  }

  /** The computer ships of the example level, on one line. */
  private static final String ENEMIES = "\"enemies\" : \\[[^\\n]*\\],";

  /** The paths of the example level, on one line. */
  private static final String PATHS = "\"paths\" : \\[[^\\n]*\\],";

  /** The planet of the example level is a star; this is how the file says so. */
  private static final String STAR = ",\n      \"star\" : { \"heat\" : 10, \"reach\" : 120 }";

  /**
   * The given level without what version 10 adds: the wormholes (docs/adr/0115), and walls that
   * wear (docs/adr/0116).
   */
  private static String withoutVersionTen(String level) {
    return level
        .replaceAll("\"wormholes\" : \\[[^\\]]*\\]", "\"wormholes\" : [ ]")
        .replace("\"toughness\" : 25", "\"toughness\" : 0");
  }

  /** The example level of the current version without the objects that version 6 added. */
  private static String withoutVersionSix(String level) {
    return level
        .replace(STAR, ", \"star\" : null")
        .replaceAll("\"turrets\" : \\[[^\\]]*\\]", "\"turrets\" : [ ]")
        .replaceAll("\"pickups\" : \\[[^\\]]*\\]", "\"pickups\" : [ ]")
        .replaceAll("\"containers\" : \\[[^\\]]*\\]", "\"containers\" : [ ]")
        .replaceAll("\"mines\" : \\[[^\\]]*\\]", "\"mines\" : [ ]")
        .replaceAll(ENEMIES, "\"enemies\" : [ ],")
        .replaceAll(PATHS, "\"paths\" : [ ],");
  }

  @Test
  @Krav({"FX_R11.14", "FX_R07.03.02", "FX_R07.03.07", "FX_R07.03.11", "FX_R07.03.14"})
  void aLevelOfVersionFiveGetsNoStarsTurretsPickupsContainersOrMines() throws IOException {
    LevelDef old = read(minimalV5());
    assertEquals(FormatVersion.LEVEL, old.formatVersion());
    for (BodyDef body : old.bodies()) {
      assertNull(body.star(), body.id() + " stays a planet or moon");
    }
    assertTrue(old.turrets().isEmpty());
    assertTrue(old.pickups().isEmpty());
    assertTrue(old.containers().isEmpty());
    assertTrue(old.mines().isEmpty());
    assertTrue(old.enemies().isEmpty());
    assertTrue(old.paths().isEmpty());
    assertTrue(old.waves().isEmpty());
    // Everything else is exactly as the file has it.
    assertEquals(read(withoutVersionSix(withoutVersionTen(minimal()))), old);
    // A version 5 file that already has a field of version 6 is wrong.
    assertRejected(minimalV5().replace("\"name\"", "\"mines\" : [ ], \"name\""), "mines");
    assertRejected(minimalV5().replace("\"name\"", "\"enemies\" : [ ], \"name\""), "enemies");
    assertRejected(minimalV5().replace("\"name\"", "\"waves\" : [ ], \"name\""), "waves");
    assertRejected(
        minimalV5().replace("\"slingBonus\" : 0.15", "\"slingBonus\" : 0.15, \"star\" : null"),
        "star",
        "version 5");
  }

  @Test
  @Krav("FX_R11.14")
  void aLevelOfVersionSixGetsNoDoorsNorCargoAndNothingAnchoredOrPutBack() throws IOException {
    // Each sample of version 6, as W6's gate froze it (docs/adr/0069, 0072).
    int loose = 0;
    int containers = 0;
    for (String sample : List.of("minimal.json", "everything.json")) {
      LevelDef old = read(fixture("/levels/v6/" + sample));
      assertEquals(FormatVersion.LEVEL, old.formatVersion(), sample);
      assertEquals(List.of(), old.doors(), sample + ": no doors");
      assertEquals(List.of(), old.cargo(), sample + ": no cargo");
      for (FreeBodyDef free : old.freeBodies()) {
        assertFalse(free.anchored(), sample + " " + free.id() + " is not anchored");
        assertFalse(free.resets(), sample + " " + free.id() + " is not put back");
        loose++;
      }
      for (ContainerDef container : old.containers()) {
        assertFalse(container.anchored(), sample + " " + container.id() + " is not anchored");
        assertFalse(container.resets(), sample + " " + container.id() + " is not put back");
        containers++;
      }
    }
    assertTrue(
        loose > 0 && containers > 0, loose + " loose objects, " + containers + " containers");
    // Everything else is exactly as the file has it: the current sample is the same level, with a
    // container that is put back.
    assertEquals(
        read(withoutVersionTen(minimal()).replace("\"resets\" : true", "\"resets\" : false")),
        read(minimalV6()));
    // A version 6 file that already has a field of version 7 is wrong, and so is the mode Mission.
    assertRejected(
        minimalV6().replace("\"name\"", "\"doors\" : [ ], \"name\""), "doors", "version 6");
    assertRejected(
        minimalV6().replace("\"name\"", "\"cargo\" : [ ], \"name\""), "cargo", "version 6");
    assertRejected(
        minimalV6().replace("\"shape\" : []", "\"shape\" : [], \"anchored\" : false"),
        "freeBodies[0].anchored",
        "version 6");
    assertRejected(
        minimalV6().replace("\"strength\" : 1500", "\"strength\" : 1500, \"resets\" : false"),
        "containers[0].resets",
        "version 6");
    assertRejected(
        minimalV6().replace("[ \"duel\", \"race\" ]", "[ \"duel\", \"mission\" ]"),
        "modes",
        "mission",
        "version 6");
  }

  @Test
  @Krav({
    "FX_R07.04",
    "FX_R19.05",
    "FX_R07.03.02",
    "FX_R07.03.07",
    "FX_R07.03.11",
    "FX_R07.03.14",
    "FX_R06.04.06"
  })
  void eachFieldOfTheNewObjectsIsCheckedAndAWrongOneIsNamed() throws IOException {
    String json = minimal();
    assertRejected(json.replace("\"heat\" : 10", "\"heat\" : 0"), "bodies[planet].star.heat");
    assertRejected(json.replace("\"reach\" : 120", "\"reach\" : 40"), "bodies[planet].star.reach");
    String turret = "\"team\" : -1, \"weapon\" : \"cannon\"";
    assertRejected(
        json.replace(turret, "\"team\" : -2, \"weapon\" : \"cannon\""), "turrets[torn].team");
    assertRejected(
        json.replace(turret, "\"team\" : -1, \"weapon\" : \"\""), "turrets[torn].weapon");
    assertRejected(
        json.replace("\"directionDegrees\" : 90", "\"directionDegrees\" : \"up\""),
        "turrets[0].directionDegrees");
    assertRejected(
        json.replace("\"fieldOfViewDegrees\" : 120", "\"fieldOfViewDegrees\" : 0"),
        "turrets[torn].fieldOfViewDegrees");
    assertRejected(
        json.replace("\"fieldOfViewDegrees\" : 120", "\"fieldOfViewDegrees\" : 400"),
        "turrets[torn].fieldOfViewDegrees");
    assertRejected(json.replace("\"turnRate\" : 90", "\"turnRate\" : 0"), "turrets[torn].turnRate");
    assertRejected(json.replace("\"hull\" : 40", "\"hull\" : -1"), "turrets[torn].hull");
    assertRejected(json.replace("\"id\" : \"torn\"", "\"id\" : \"nr-2\""), "turrets[nr-2]");
    assertRejected(json.replace("\"fuel\" : 30", "\"fuel\" : -1"), "pickups[tank].fuel");
    assertRejected(json.replace("\"energy\" : 0", "\"energy\" : -1"), "pickups[tank].energy");
    assertRejected(json.replace("\"rounds\" : 2", "\"rounds\" : -1"), "pickups[tank].rounds");
    assertRejected(json.replace("\"rounds\" : 2", "\"rounds\" : 0"), "pickups[tank].weapon");
    assertRejected(
        json.replace("\"weapon\" : \"bomb\"", "\"weapon\" : \"\""), "pickups[tank].weapon");
    assertRejected(json.replace("\"mass\" : 1,", "\"mass\" : 0,"), "pickups[tank].mass");
    assertRejected(json.replace("\"mass\" : 1,", "\"mass\" : 5,"), "pickups[tank].mass");
    assertRejected(json.replace("\"size\" : 1.5", "\"size\" : 0.1"), "pickups[tank].size");
    assertRejected(json.replace("\"size\" : 1.5", "\"size\" : 3"), "pickups[tank].size");
    assertRejected(
        json.replace(
            "\"fuel\" : 30, \"energy\" : 0, \"weapon\" : \"bomb\", \"rounds\" : 2,"
                + " \"mass\" : 1, \"size\" : 1.5",
            "\"fuel\" : 0, \"energy\" : 0, \"weapon\" : \"\", \"rounds\" : 0, \"mass\" : 1,"
                + " \"size\" : 1"),
        "pickups[tank]",
        "must give something");
    assertRejected(json.replace("\"radius\" : 8", "\"radius\" : 0"), "containers[fat].radius");
    assertRejected(json.replace("\"mass\" : 20", "\"mass\" : 0"), "containers[fat].mass");
    assertRejected(json.replace("\"hull\" : 10", "\"hull\" : 0"), "containers[fat].hull");
    assertRejected(
        json.replace("\"strength\" : 1500", "\"strength\" : 0"), "containers[fat].strength");
    assertRejected(
        json.replace("\"strength\" : 1500", "\"strength\" : 90000"), "containers[fat].strength");
    assertRejected(json.replace("\"id\" : \"fat\"", "\"id\" : \"nr-3\""), "containers[nr-3]");
    assertRejected(
        json.replace("\"team\" : -1, \"trigger\"", "\"team\" : -5, \"trigger\""),
        "mines[mina].team");
    assertRejected(json.replace("\"trigger\" : 40", "\"trigger\" : 0"), "mines[mina].trigger");
    assertRejected(json.replace("\"trigger\" : 40", "\"trigger\" : 5000"), "mines[mina].trigger");
    assertRejected(json.replace("\"strength\" : 800", "\"strength\" : -1"), "mines[mina].strength");
    assertRejected(json.replace("\"id\" : \"mina\"", "\"id\" : \"nr-4\""), "mines[nr-4]");
    assertRejected(json.replace("\"id\" : \"mina\"", "\"id\" : \"fat\""), "fat", "more than once");
    assertRejected(
        json.replace("\"anchored\" : true", "\"anchored\" : \"yes\""), "mines[0].anchored");
  }

  /** The example level made for the mode Waves: its ship on a path comes in with a group. */
  private static String forWaves(String level) {
    return level
        .replace("\"modes\" : [ \"duel\", \"race\" ]", "\"modes\" : [ \"duel\", \"waves\" ]")
        .replaceAll("\"gates\" : \\[[^\\]]*\\]", "\"gates\" : [ ]")
        .replace(
            "\"behaviour\" : \"hunt\", \"path\" : \"\", \"zone\" : \"\", \"escort\" : \"\", \"group\" : \"\"",
            "\"behaviour\" : \"hunt\", \"path\" : \"\", \"zone\" : \"\", \"escort\" : \"\", \"group\" : \"forsta\"")
        .replace("\"waves\" : [ ]", WAVES);
  }

  private static final String WAVES =
      "\"waves\" : [ { \"groups\" : [ \"forsta\" ], \"pause\" : 3 },"
          + " { \"groups\" : [ \"forsta\", \"forsta\" ], \"pause\" : 5 } ]";

  @Test
  @Krav({"FX_R12.07", "FX_R09.01.04", "FX_R11.14"})
  void aLevelHoldsComputerShipsWithABehaviourTheirPathsAndTheWavesThatSendThemIn()
      throws IOException {
    LevelDef level = read(minimal());
    assertEquals(
        new EnemyDef("vakt", "enemy-fighter", 800, 650, 180, 1, "path", "runda", "", "", ""),
        level.enemies().get(0));
    assertEquals("escort", level.enemies().get(2).behaviour());
    assertEquals("bombare", level.enemies().get(2).escort());
    assertEquals(
        List.of(
            new PathDef(
                "runda",
                List.of(new Point(800, 650), new Point(200, 650), new Point(200, 150)),
                true)),
        level.paths());
    assertTrue(level.waves().isEmpty());
    LevelDef waves = read(forWaves(minimal()));
    assertEquals(
        List.of(new WaveDef(List.of("forsta"), 3), new WaveDef(List.of("forsta", "forsta"), 5)),
        waves.waves());
    assertEquals("forsta", waves.enemies().get(1).group());
    assertTrue(LevelDef.MODES.contains(LevelDef.MODE_WAVES));
  }

  @Test
  @Krav({"FX_R07.04", "FX_R19.05", "FX_R12.07", "FX_R09.01.04"})
  void eachFieldOfAComputerShipAPathAndAWaveIsCheckedAndAWrongOneIsNamed() throws IOException {
    String json = minimal();
    String ship = "\"ship\" : \"enemy-fighter\"";
    assertRejected(json.replace(ship, "\"ship\" : \"\""), "enemies[vakt].ship");
    assertRejected(
        json.replace(
            "\"team\" : 1, \"behaviour\" : \"path\"", "\"team\" : -1, \"behaviour\" : \"path\""),
        "enemies[vakt].team");
    assertRejected(
        json.replace("\"behaviour\" : \"path\"", "\"behaviour\" : \"dance\""),
        "enemies[vakt].behaviour");
    assertRejected(
        json.replace("\"behaviour\" : \"path\"", "\"behaviour\" : null"),
        "enemies[0].behaviour: must not be null");
    // What a ship names is the simulation's to check (ComputerShipTest); the file may name nothing
    // yet, so that the editor can hold a ship whose path is still to be drawn.
    read(json.replace("\"path\" : \"runda\"", "\"path\" : \"\""));
    assertRejected(
        json.replace("\"escort\" : \"bombare\"", "\"escort\" : null"),
        "enemies[2].escort: must not be null");
    assertRejected(json.replace("\"id\" : \"vakt\"", "\"id\" : \"fat\""), "fat", "more than once");
    assertRejected(
        json.replace("\"id\" : \"runda\"", "\"id\" : \"mina\""), "mina", "more than once");
    assertRejected(
        json.replace(", { \"x\" : 200, \"y\" : 650 }, { \"x\" : 200, \"y\" : 150 } ]", " ]"),
        "paths[runda].points");
    // Waves only on a level for the mode, and a level for it has some.
    String waves = forWaves(json);
    read(waves);
    assertRejected(waves.replace(WAVES, "\"waves\" : [ ]"), "waves", "at least one");
    assertRejected(
        waves.replace("\"modes\" : [ \"duel\", \"waves\" ]", "\"modes\" : [ \"duel\" ]"),
        "waves",
        "only a level for the mode waves");
    assertRejected(waves.replace("\"pause\" : 3", "\"pause\" : -1"), "waves[0].pause");
    assertRejected(
        waves.replace("\"groups\" : [ \"forsta\" ]", "\"groups\" : [ ]"), "waves[0].groups");
  }

  @Test
  @Krav({"FX_R11.14", "FX_R04.10", "FX_R02.09"})
  void aLevelWrittenInVersionTwoGetsNoPullInOneDirectionAndOrdinaryWalls() throws IOException {
    LevelDef old = read(minimalV2());
    assertEquals(FormatVersion.LEVEL, old.formatVersion());
    assertEquals(new Point(0, 0), old.uniformGravity());
    assertFalse(old.deadlyWalls());
    assertEquals(read(ordinary(minimal())), old);
    // A version 2 file with a field that came in version 3 is wrong, not half-new.
    String last = "\"spawns\" : [";
    assertRejected(
        minimalV2().replace(last, "\"deadlyWalls\" : true, " + last), "deadlyWalls", "version 2");
  }

  @Test
  @Krav({"FX_R04.10", "FX_R19.05", "FX_R07.01"})
  void aPullInOneDirectionStrongerThanAnyLevelNeedsIsRejected() throws IOException {
    assertRejected(minimal().replace("\"y\" : -40 }", "\"y\" : -4000 }"), "uniformGravity", "1000");
    String withoutWalls = minimal().replace(",\n  \"deadlyWalls\" : true", "");
    assertFalse(withoutWalls.contains("deadlyWalls"));
    assertRejected(withoutWalls, "deadlyWalls");
  }

  @Test
  @Krav({"FX_R11.14", "FX_R04.14"})
  void aSlingshotBonusOutsideZeroToAHalfIsRejected() throws IOException {
    assertRejected(
        minimal().replace("\"slingBonus\" : 0.15", "\"slingBonus\" : 0.6"),
        "bodies[planet].slingBonus");
    assertRejected(
        minimal().replace("\"slingBonus\" : 0.15", "\"slingBonus\" : -0.1"),
        "bodies[planet].slingBonus");
    assertRejected(minimal().replace(", \"slingBonus\" : 0.15", ""), "slingBonus");
  }

  @Test
  @Krav("FX_R11.14")
  void aLevelSurvivesBeingWrittenAndReadBack() throws IOException {
    LevelDef original = read(minimal());
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeLevel(original, out);
    String written = out.toString(StandardCharsets.UTF_8);
    assertTrue(written.contains("\n"), "the file should be readable, one field per line");
    assertEquals(original, read(written));
  }

  @Test
  @Krav({"FX_R11.14", "FX_R19.05"})
  void anUnknownFieldIsAnErrorThatNamesTheField() throws IOException {
    assertRejected(minimal().replace("\"name\"", "\"colour\" : \"red\", \"name\""), "colour");
    assertRejected(
        minimal().replace("\"radius\" : 50", "\"radius\" : 50, \"moons\" : 2"), "moons", "bodies");
  }

  @Test
  @Krav("FX_R19.05")
  void aMissingOrMistypedFieldIsAnErrorThatNamesTheField() throws IOException {
    assertRejected(minimal().replace("\"width\" : 1000.0,", ""), "width");
    assertRejected(
        minimal().replace("\"surfaceGravity\" : 80", "\"surfaceGravity\" : \"strong\""),
        "bodies[0].surfaceGravity");
    assertRejected(minimal().replace("\"x\" : 100,", ""), "spawns[0]", "x");
  }

  @Test
  @Krav("FX_R11.14")
  void aFileFromANewerGameIsRejectedWithBothVersions() throws IOException {
    assertRejected(
        minimal().replace("\"formatVersion\" : 10", "\"formatVersion\" : 11"),
        "formatVersion",
        "version 11",
        "up to version 10");
    assertRejected(minimal().replace("\"formatVersion\" : 10,", ""), "formatVersion");
    assertRejected(minimal().replace("\"formatVersion\" : 10", "\"formatVersion\" : 0"), "0");
  }

  @Test
  @Krav("FX_R19.05")
  void brokenJsonIsAnErrorNotACrash() {
    assertRejected("{ \"formatVersion\" : 1, ", "not valid JSON");
    assertRejected("[1, 2, 3]", "JSON object");
    assertRejected("", "JSON object");
  }

  @Test
  @Krav("FX_R19.05")
  void aFileWhoseBytesAreNoTextIsRefusedNamingTheFileInEveryReader() {
    // Four bytes that begin like UTF-32, then a character beyond Unicode: the library's decoder
    // threw an I/O error of its own, which escaped the readers (architecture review W6, round 2).
    byte[] garbled = {0, 0, 0, '{', 0, 0, 0, '"', -1, -1, -1, -1};
    List<java.util.function.BiFunction<InputStream, String, Object>> readers =
        List.of(
            Formats::readLevel,
            Formats::readTuning,
            Formats::readShip,
            Formats::readWeapon,
            Formats::readRules,
            Formats::readSettings,
            Formats::readRecords,
            Formats::readTexts,
            Formats::readProfiles,
            Formats::readBots,
            Formats::readSound);
    for (var reader : readers) {
      FormatException error =
          assertThrows(
              FormatException.class,
              () -> reader.apply(new java.io.ByteArrayInputStream(garbled), "trasig.json"));
      assertTrue(
          error.getMessage().startsWith("trasig.json: not valid text: "), error.getMessage());
    }
  }

  @Test
  @Krav({"FX_R19.05", "FX_R04.05"})
  void malformedLevelsAreRejectedWithTheOffendingEntry() throws IOException {
    String json = minimal();
    assertRejected(
        json.replace(", { \"x\" : 1000, \"y\" : 20 }, { \"x\" : 0, \"y\" : 20 }", ""),
        "walls[golv].points");
    assertRejected(
        json.replace("\"id\" : \"måne\"", "\"id\" : \"planet\""), "planet", "more than once");
    assertRejected(json.replace("\"around\" : \"planet\"", "\"around\" : \"sol\""), "sol");
    assertRejected(json.replace("\"range\" : 300", "\"range\" : 40"), "bodies[planet].range");
    assertRejected(
        json.replace("\"falloff\" : 2, \"range\" : 80", "\"falloff\" : 4, \"range\" : 80"),
        "falloff");
    assertRejected(
        json.replace("\"falloff\" : 2, \"range\" : 80", "\"falloff\" : -0.5, \"range\" : 80"),
        "falloff");
    assertRejected(
        json.replace("\"periodSeconds\" : 30", "\"periodSeconds\" : 0"), "periodSeconds");
    assertRejected(
        json.replace("{ \"x\" : 100, \"y\" : 400, \"headingDegrees\" : 0, \"team\" : -1 }", ""),
        "spawns");
    assertRejected(json.replace("\"mass\" : 50", "\"mass\" : 0"), "freeBodies[sten].mass");
  }

  @Test
  @Krav("FX_R19.05")
  void bodiesThatCircleEachOtherAreRejected() throws IOException {
    String json =
        minimal()
            .replace(
                "\"range\" : 300, \"orbit\" : null",
                "\"range\" : 300, \"orbit\" : { \"around\" : \"måne\", \"centerX\" : 0,"
                    + " \"centerY\" : 0, \"radius\" : 200, \"periodSeconds\" : 30,"
                    + " \"phaseDegrees\" : 0 }");
    assertRejected(json, "circle each other");
  }

  @Test
  @Krav("FX_R18.07")
  void theShippedDataFilesAreValid() throws IOException {
    try (InputStream in = Files.newInputStream(ASSETS.resolve("levels/flyglabb.json"))) {
      LevelDef level = Formats.readLevel(in, "flyglabb.json");
      assertEquals("Flyglabbet", level.name());
      assertEquals(3, level.bodies().size());
    }
    // Every level the game ships passes the format's checks, not only the flight lab's.
    List<Path> levels;
    try (java.util.stream.Stream<Path> files = Files.list(ASSETS.resolve("levels"))) {
      levels = files.filter(f -> f.toString().endsWith(".json")).sorted().toList();
    }
    assertTrue(levels.size() >= 11, "the flight lab's level and ten for the game: " + levels);
    for (Path file : levels) {
      try (InputStream in = Files.newInputStream(file)) {
        LevelDef level = Formats.readLevel(in, file.getFileName().toString());
        assertEquals(FormatVersion.LEVEL, level.formatVersion(), file.toString());
      }
    }
    try (InputStream in = Files.newInputStream(ASSETS.resolve("data/tuning.json"))) {
      TuningSet tuning = Formats.readTuning(in, "tuning.json");
      assertEquals(200.0, tuning.value("ship.thrustAccel"));
      assertEquals("ship.radius", tuning.values().keySet().iterator().next());
    }
    try (InputStream in = Files.newInputStream(ASSETS.resolve("data/ships/fighter.json"))) {
      ShipDef ship = Formats.readShip(in, "fighter.json");
      assertEquals(4, ship.shape().size());
      assertEquals(FormatVersion.SHIP, ship.formatVersion());
    }
    try (InputStream in = Files.newInputStream(ASSETS.resolve("data/weapons/cannon.json"))) {
      assertEquals("cannon", Formats.readWeapon(in, "cannon.json").id());
    }
    for (String id : new String[] {"modern", "klassisk"}) {
      try (InputStream in = Files.newInputStream(ASSETS.resolve("data/rules/" + id + ".json"))) {
        assertEquals(id, Formats.readRules(in, id + ".json").id());
      }
    }
  }

  private static ShipDef shippedFighter() throws IOException {
    try (InputStream in = Files.newInputStream(ASSETS.resolve("data/ships/fighter.json"))) {
      return Formats.readShip(in, "fighter.json");
    }
  }

  private static RuleSet shippedRules(String id) throws IOException {
    try (InputStream in = Files.newInputStream(ASSETS.resolve("data/rules/" + id + ".json"))) {
      return Formats.readRules(in, id + ".json");
    }
  }

  @Test
  @Krav({"FX_R03.01", "FX_R03.02"})
  void aShipClassFileHoldsEverythingTheClassIsMadeOf() throws IOException {
    ShipDef fighter = shippedFighter();
    assertEquals("fighter", fighter.id());
    assertEquals(6.0, fighter.radius());
    assertEquals(10.0, fighter.mass());
    assertEquals(2200.0, fighter.engineForce());
    assertEquals(300.0, fighter.turnRate());
    assertEquals(100.0, fighter.hull());
    assertEquals(50.0, fighter.shield());
    assertEquals(100.0, fighter.energy());
    assertEquals(100.0, fighter.fuel());
    assertEquals(java.util.List.of("cannon", "bomb"), fighter.weapons(), "and a bomb since W4");
    // The total mass is the hull with its equipment and the fuel in the tank; with a full tank the
    // fighter accelerates as the ship of the tuning values did, 200 e/s².
    assertEquals(11.0, fighter.totalMass(fighter.fuel()), 1e-12);
    assertEquals(200.0, fighter.engineForce() / fighter.totalMass(fighter.fuel()), 1e-9);
    assertEquals(220.0, fighter.engineForce() / fighter.totalMass(0), 1e-9);
  }

  @Test
  @Krav({"FX_R11.14", "FX_R03.01"})
  void aShipFileOfVersionOneGetsTheClassValuesOfTheFighter() throws IOException {
    ShipDef old;
    try (InputStream in = FormatsTest.class.getResourceAsStream("/data/v1/ships/fighter.json")) {
      assertNotNull(in, "the version 1 ship fixture is missing");
      old = Formats.readShip(in, "data/v1/ships/fighter.json");
    }
    // Version 1 knew of the cannon only; the bomb came with W4 in the class file, not the format.
    ShipDef shipped = shippedFighter();
    assertEquals(java.util.List.of("cannon"), old.weapons());
    assertEquals(
        new ShipDef(
            shipped.formatVersion(),
            shipped.id(),
            shipped.shape(),
            shipped.radius(),
            shipped.mass(),
            shipped.engineForce(),
            shipped.turnRate(),
            shipped.hull(),
            shipped.shield(),
            shipped.shieldDelay(),
            shipped.shieldRate(),
            shipped.energy(),
            shipped.energyRate(),
            shipped.fuel(),
            shipped.fuelMass(),
            java.util.List.of("cannon")),
        old);
    FormatException mixed =
        assertThrows(
            FormatException.class,
            () ->
                Formats.readShip(
                    text(
                        "{ \"formatVersion\" : 1, \"id\" : \"x\", \"hull\" : 5, \"shape\" :"
                            + " [ { \"x\" : 0, \"y\" : 0 }, { \"x\" : 1, \"y\" : 0 },"
                            + " { \"x\" : 0, \"y\" : 1 } ] }"),
                    "x.json"));
    assertTrue(mixed.getMessage().contains("hull"), mixed.getMessage());
  }

  @Test
  @Krav({"FX_R03.01", "FX_R19.05"})
  void aShipClassWithValuesTheGameHasNoMeaningForIsRejected() throws IOException {
    String fighter = Files.readString(ASSETS.resolve("data/ships/fighter.json"));
    for (String[] bad :
        new String[][] {
          {"\"radius\" : 6", "\"radius\" : 0", "radius"},
          {"\"mass\" : 10", "\"mass\" : -1", "mass"},
          {"\"hull\" : 100", "\"hull\" : 0", "hull"},
          {"\"shieldRate\" : 10", "\"shieldRate\" : -2", "shieldRate"},
          {"\"weapons\" : [ \"cannon\", \"bomb\" ]", "\"weapons\" : [ \"\" ]", "weapons"},
          {"\"brake\" : 0.3", "\"shield\" : 0.3", "equipment: 'shield'"},
          {"\"brake\" : 0.3", "\"brake\" : -0.3", "equipment.brake"},
          {"\"bomb\" : 4", "\"mine\" : 4", "magazines: 'mine'"},
          {"\"bomb\" : 4", "\"bomb\" : 0", "magazines.bomb"}
        }) {
      assertTrue(fighter.contains(bad[0]), bad[0]);
      FormatException error =
          assertThrows(
              FormatException.class,
              () -> Formats.readShip(text(fighter.replace(bad[0], bad[1])), "f.json"));
      assertTrue(error.getMessage().contains(bad[2]), error.getMessage());
    }
  }

  @Test
  @Krav({"FX_R11.14", "FX_R03.06"})
  void aShipFileOfVersionTwoCarriesBothPiecesOfEquipmentWeightlessAndNoAmmunition()
      throws IOException {
    ShipDef old;
    try (InputStream in = FormatsTest.class.getResourceAsStream("/data/v2/ships/fighter.json")) {
      assertNotNull(in, "the version 2 ship fixture is missing");
      old = Formats.readShip(in, "data/v2/ships/fighter.json");
    }
    assertEquals(FormatVersion.SHIP, old.formatVersion());
    assertEquals(java.util.Map.of("afterburner", 0.0, "brake", 0.0), old.equipment());
    assertEquals(java.util.Map.of(), old.magazines());
    assertEquals(0, old.magazine("bomb"), "no weapon took ammunition in version 2");
    ShipDef shipped = shippedFighter();
    assertEquals(shipped.mass(), old.mass(), "the hull is the same");
    // The shipped fighter carries what weighs: equipment, and four bombs that each take a round.
    // Since W8 it may carry the jump and the shield pulse too, after the two it had (0080).
    assertEquals(
        java.util.List.of("afterburner", "brake", "jump", "shieldPulse"),
        java.util.List.copyOf(shipped.equipment().keySet()));
    assertTrue(shipped.equipment().get("afterburner") > 0 && shipped.equipment().get("brake") > 0);
    assertEquals(4, shipped.magazine("bomb"));
    assertEquals(0, shipped.magazine("cannon"));
  }

  @Test
  @Krav({"FX_R18.07", "FX_R01.07"})
  void aTuningFileFromWaveTwoGetsTheValuesOfWaveThree() throws IOException {
    TuningSet old;
    try (InputStream in = FormatsTest.class.getResourceAsStream("/data/v2/tuning.json")) {
      assertNotNull(in, "the version 2 tuning fixture is missing");
      old = Formats.readTuning(in, "data/v2/tuning.json");
    }
    assertEquals(FormatVersion.TUNING, old.formatVersion());
    assertEquals(0.5, old.value("weapon.selfHitDelay"));
    assertEquals(450.0, old.value("speed.softCap"));
    try (InputStream in = Files.newInputStream(ASSETS.resolve("data/tuning.json"))) {
      assertEquals(Formats.readTuning(in, "tuning.json").values().keySet(), old.values().keySet());
    }
  }

  @Test
  @Krav("FX_R11.14")
  void aTuningFileFromWaveFiveGetsTheValuesOfWaveSix() throws IOException {
    TuningSet old;
    try (InputStream in = FormatsTest.class.getResourceAsStream("/data/v5/tuning.json")) {
      assertNotNull(in, "the version 5 tuning fixture is missing");
      old = Formats.readTuning(in, "data/v5/tuning.json");
    }
    assertEquals(FormatVersion.TUNING, old.formatVersion());
    assertEquals(5.0, old.value("mine.radius"));
    assertEquals(300.0, old.value("explosive.waveTrigger"));
    TuningSet shipped;
    try (InputStream in = Files.newInputStream(ASSETS.resolve("data/tuning.json"))) {
      shipped = Formats.readTuning(in, "tuning.json");
    }
    assertEquals(shipped.values().keySet(), old.values().keySet());
    assertEquals(
        OldTuning.asAnOldFileHasThem(shipped),
        old.values(),
        "a file of W5 gets the values the game ships");
  }

  @Test
  @Krav("FX_R11.14")
  void aTuningFileFromWaveSixGetsTheTethersAndTheCargosValues() throws IOException {
    TuningSet old;
    try (InputStream in = FormatsTest.class.getResourceAsStream("/data/v6/tuning.json")) {
      assertNotNull(in, "the version 6 tuning fixture is missing");
      old = Formats.readTuning(in, "data/v6/tuning.json");
    }
    assertEquals(FormatVersion.TUNING, old.formatVersion());
    assertEquals(80.0, old.value("tether.length"));
    assertEquals(8000.0, old.value("tether.breakForce"));
    TuningSet shipped;
    try (InputStream in = Files.newInputStream(ASSETS.resolve("data/tuning.json"))) {
      shipped = Formats.readTuning(in, "tuning.json");
    }
    assertEquals(
        OldTuning.asAnOldFileHasThem(shipped),
        old.values(),
        "a file of W6 gets the values the game ships");
  }

  @Test
  @Krav("FX_R14.01")
  void aTuningFileFromWaveThreeGetsTheShockwaveValuesOfWaveFour() throws IOException {
    TuningSet old;
    try (InputStream in = FormatsTest.class.getResourceAsStream("/data/v3/tuning.json")) {
      assertNotNull(in, "the version 3 tuning fixture is missing");
      old = Formats.readTuning(in, "data/v3/tuning.json");
    }
    assertEquals(FormatVersion.TUNING, old.formatVersion());
    assertEquals(800.0, old.value("wave.frontSpeed"));
    assertEquals(4000.0, old.value("wave.largeRadius"));
    try (InputStream in = Files.newInputStream(ASSETS.resolve("data/tuning.json"))) {
      assertEquals(Formats.readTuning(in, "tuning.json").values().keySet(), old.values().keySet());
    }
  }

  @Test
  @Krav({"FX_R06.02", "FX_R06.03", "FX_R06.04.01"})
  void theCannonIsAWeaponFileWithEveryValueAWeaponHas() throws IOException {
    WeaponDef cannon;
    try (InputStream in = Files.newInputStream(ASSETS.resolve("data/weapons/cannon.json"))) {
      cannon = Formats.readWeapon(in, "cannon.json");
    }
    assertEquals(600.0, cannon.muzzleSpeed());
    assertEquals(6.0, cannon.fireRate());
    assertEquals(0.05, cannon.shotMass());
    assertEquals(10.0, cannon.damage());
    assertEquals(3.0, cannon.life());
    assertEquals(1.0, cannon.gravityFactor());
    assertEquals(4.0, cannon.energyCost());
    assertEquals(0.0, cannon.ammoCost());
    assertEquals(12, cannon.maxLive());
    String text = Files.readString(ASSETS.resolve("data/weapons/cannon.json"));
    for (String[] bad :
        new String[][] {
          {"\"ammoCost\" : 0", "\"ammoCost\" : 0.5", "ammoCost"},
          {"\"ammoCost\" : 0", "\"ammoCost\" : -1", "ammoCost"},
          {"\"gravityFactor\" : 1", "\"gravityFactor\" : 3", "gravityFactor"},
          {"\"maxLive\" : 12", "\"maxLive\" : 0", "maxLive"},
          {"\"fireRate\" : 6", "\"fireRate\" : 0", "fireRate"},
          {"  \"life\" : 3,\n", "", "life"}
        }) {
      assertTrue(text.contains(bad[0]), bad[0]);
      String broken = text.replace(bad[0], bad[1]);
      FormatException error =
          assertThrows(FormatException.class, () -> Formats.readWeapon(text(broken), "c.json"));
      assertTrue(error.getMessage().contains(bad[2]), error.getMessage());
    }
  }

  @Test
  @Krav({"FX_R09.10", "FX_R09.14"})
  void modernAndClassicShipAsNamedRuleSetsAndModernIsTheStandardForDuelAndRace()
      throws IOException {
    RuleSet modern = shippedRules("modern");
    RuleSet classic = shippedRules("klassisk");
    assertEquals("Modern", modern.name());
    assertEquals("Klassisk", classic.name());
    assertEquals(java.util.List.of("duel", "race"), modern.standardFor());
    assertEquals(java.util.List.of(), classic.standardFor());
    // Modern: predicted path, forgiving walls, automatic zoom, the level's slingshot bonus.
    assertTrue(modern.predictedPath());
    assertFalse(modern.deadlyWalls());
    assertTrue(modern.autoZoom());
    assertTrue(modern.slingBonus());
    assertTrue(modern.softCap());
    // Classic: deadly walls, fixed scale, no predicted path, no slingshot bonus, no soft cap.
    assertTrue(classic.deadlyWalls());
    assertFalse(classic.autoZoom());
    assertFalse(classic.predictedPath());
    assertFalse(classic.slingBonus());
    assertFalse(classic.softCap());
  }

  @Test
  @Krav({"FX_R09.10", "FX_R09.15", "FX_R19.05"})
  void aRuleSetWithValuesOutsideTheirRangeIsRejected() throws IOException {
    String text = Files.readString(ASSETS.resolve("data/rules/modern.json"));
    for (String[] bad :
        new String[][] {
          {"\"gameSpeed\" : 1", "\"gameSpeed\" : 1.6", "gameSpeed"},
          {"\"gameSpeed\" : 1", "\"gameSpeed\" : 0.4", "gameSpeed"},
          {"\"lives\" : 3", "\"lives\" : 0", "lives"},
          {"\"gravityFactor\" : 1", "\"gravityFactor\" : 2.5", "gravityFactor"},
          {"\"timeLimit\" : 0", "\"timeLimit\" : -5", "timeLimit"}
        }) {
      assertTrue(text.contains(bad[0]), bad[0]);
      FormatException error =
          assertThrows(
              FormatException.class,
              () -> Formats.readRules(text(text.replace(bad[0], bad[1])), "m.json"));
      assertTrue(error.getMessage().contains(bad[2]), error.getMessage());
    }
    // The two ends of the game speed are allowed.
    assertEquals(
        0.5,
        Formats.readRules(text(text.replace("\"gameSpeed\" : 1", "\"gameSpeed\" : 0.5")), "m")
            .gameSpeed());
    assertEquals(
        1.5,
        Formats.readRules(text(text.replace("\"gameSpeed\" : 1", "\"gameSpeed\" : 1.5")), "m")
            .gameSpeed());
  }

  @Test
  @Krav("FX_R01.07")
  void tuningValuesAreLookedUpByNameAndAMissingNameIsAnError() {
    TuningSet tuning =
        Formats.readTuning(
            new ByteArrayInputStream(
                "{ \"formatVersion\" : 1, \"values\" : { \"a\" : 1.5, \"b\" : 2 } }"
                    .getBytes(StandardCharsets.UTF_8)),
            "tuning.json");
    assertEquals(1.5, tuning.value("a"));
    assertEquals(3.0, tuning.with("b", 3).value("b"));
    assertEquals(2.0, tuning.value("b"), "with() must not change the original");
    FormatException error = assertThrows(FormatException.class, () -> tuning.value("c"));
    assertTrue(error.getMessage().contains("'c'"), error.getMessage());
  }

  private static ByteArrayInputStream text(String json) {
    return new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
  }

  @Test
  @Krav("FX_R19.05")
  void aBrokenTuningFileIsAnErrorThatNamesTheFileAndTheField() {
    FormatException unknown =
        assertThrows(
            FormatException.class,
            () ->
                Formats.readTuning(
                    text("{ \"formatVersion\" : 1, \"values\" : {}, \"extra\" : 1 }"),
                    "data/tuning.json"));
    assertTrue(unknown.getMessage().startsWith("data/tuning.json: "), unknown.getMessage());
    assertTrue(unknown.getMessage().contains("extra"), unknown.getMessage());
    FormatException mistyped =
        assertThrows(
            FormatException.class,
            () ->
                Formats.readTuning(
                    text("{ \"formatVersion\" : 1, \"values\" : { \"a\" : \"fast\" } }"),
                    "data/tuning.json"));
    assertTrue(mistyped.getMessage().startsWith("data/tuning.json: "), mistyped.getMessage());
    assertTrue(mistyped.getMessage().contains("values"), mistyped.getMessage());
    assertThrows(
        FormatException.class, () -> Formats.readTuning(text("{ \"values\" : {} }"), "t.json"));
  }

  @Test
  @Krav("FX_R19.05")
  void aBrokenShipFileIsAnErrorThatNamesTheFileAndTheField() {
    FormatException tooFew =
        assertThrows(
            FormatException.class,
            () ->
                Formats.readShip(
                    text(
                        "{ \"formatVersion\" : 1, \"id\" : \"x\", \"shape\" :"
                            + " [ { \"x\" : 0, \"y\" : 0 }, { \"x\" : 1, \"y\" : 0 } ] }"),
                    "data/ships/x.json"));
    assertTrue(tooFew.getMessage().startsWith("data/ships/x.json: shape"), tooFew.getMessage());
    FormatException missing =
        assertThrows(
            FormatException.class,
            () ->
                Formats.readShip(
                    text("{ \"formatVersion\" : 1, \"id\" : \"x\" }"), "data/ships/x.json"));
    assertTrue(missing.getMessage().contains("shape"), missing.getMessage());
    assertThrows(FormatException.class, () -> Formats.readShip(text("not json"), "x.json"));
  }

  @Test
  @Krav("FX_R11.14")
  void aLevelIsOnlyWrittenInTheCurrentVersionAndAnOldFileMayNotHoldNewFields() throws IOException {
    LevelDef level = read(minimal());
    LevelDef stale =
        new LevelDef(
            1,
            level.name(),
            level.width(),
            level.height(),
            level.walls(),
            level.bodies(),
            level.freeBodies(),
            level.spawns(),
            level.uniformGravity(),
            level.deadlyWalls());
    assertThrows(
        IllegalArgumentException.class,
        () -> Formats.writeLevel(stale, new ByteArrayOutputStream()));
    // A version 1 file with the field that came in version 2 is wrong, not half-new.
    assertRejected(
        minimalV1().replace("\"orbit\" : null }", "\"orbit\" : null, \"slingBonus\" : 0.2 }"),
        "slingBonus",
        "version 1");
  }

  @Test
  @Krav("FX_R19.05")
  void aBodyWithAnAbsurdRangeAndANameKeptForTheGameAreRejected() throws IOException {
    assertRejected(
        minimal().replace("\"range\" : 300", "\"range\" : 3000000000"), "bodies[planet].range");
    assertRejected(minimal().replace("\"id\" : \"sten\"", "\"id\" : \"nr-1\""), "nr-");
  }

  @Test
  @Krav({"FX_R18.07", "FX_R01.07"})
  void aTuningFileFromBeforeWaveTwoIsBroughtUpWithTheValuesThatWaveAdded() throws IOException {
    TuningSet old;
    try (InputStream in = FormatsTest.class.getResourceAsStream("/data/v1/tuning.json")) {
      assertNotNull(in, "the version 1 tuning fixture is missing");
      old = Formats.readTuning(in, "data/v1/tuning.json");
    }
    assertEquals(FormatVersion.TUNING, old.formatVersion());
    // What the old file had is kept; what it lacked has the values of the migration.
    assertEquals(200.0, old.value("ship.thrustAccel"));
    assertEquals(1.0, old.value("camera.zoom"));
    assertEquals(450.0, old.value("speed.softCap"));
    assertEquals(20.0, old.value("landing.maxSlide"));
    assertEquals(160.0, old.value("camera.baseView"));
    // Wave W2 added the client's front speed; since W4 the client draws the simulation's waves.
    assertFalse(old.values().containsKey("blast.frontSpeed"));
    // The shipped file is of the current version and holds exactly the same names. Its values may
    // be tuned later; the migration's values are the ones shipped when wave W2 closed.
    try (InputStream in = Files.newInputStream(ASSETS.resolve("data/tuning.json"))) {
      TuningSet shipped = Formats.readTuning(in, "tuning.json");
      assertEquals(FormatVersion.TUNING, shipped.formatVersion());
      assertEquals(shipped.values().keySet(), old.values().keySet());
      // What the old file had is kept as it was there, whatever the shipped file says today.
      assertEquals(6.0, old.value("ship.radius"));
      assertEquals(1500.0, old.value("speed.hardCap"));
      assertEquals(0.6, old.value("exhaust.life"));
    }
  }

  @Test
  @Krav({"FX_R16.06", "FX_R02.05", "FX_R19.05"})
  void theSettingsAreReadWrittenAndCheckedLikeEveryOtherFile() throws IOException {
    String text = Files.readString(ASSETS.resolve("data/settings.json"));
    SettingsDef settings = Formats.readSettings(text(text), "settings.json");
    assertEquals(4, settings.players().size());
    assertEquals(".", settings.players().get(0).keys().get("FIRE"));
    assertEquals("gamepad1", settings.players().get(2).device());
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeSettings(settings, out);
    assertEquals(settings, Formats.readSettings(text(out.toString(StandardCharsets.UTF_8)), "s"));
    for (String[] bad :
        new String[][] {
          {"\"volumeAll\" : 0.8", "\"volumeAll\" : 1.5", "volumeAll"},
          {"\"textScale\" : 1.0", "\"textScale\" : 3", "textScale"},
          {"\"device\" : \"gamepad2\"", "\"device\" : \"joystick\"", "players[3].device"},
          {"\"steering\" : \"point\"", "\"steering\" : \"wobble\"", "steering"},
          {"\"zoom\" : 1.0", "\"zoom\" : 9", "zoom"}
        }) {
      assertTrue(text.contains(bad[0]), bad[0]);
      FormatException error =
          assertThrows(
              FormatException.class,
              () -> Formats.readSettings(text(text.replace(bad[0], bad[1])), "s.json"));
      assertTrue(error.getMessage().contains(bad[2]), error.getMessage());
    }
  }

  @Test
  @Krav({"FX_R14.16", "FX_R19.05"})
  void aVersionOneSettingsFileGivesEachEffectTheShareItHadAndEachIsCheckedOnItsOwn()
      throws IOException {
    SettingsDef old;
    try (InputStream in = FormatsTest.class.getResourceAsStream("/data/v1/settings.json")) {
      assertNotNull(in, "the version 1 settings fixture is missing");
      old = Formats.readSettings(in, "data/v1/settings.json");
    }
    assertEquals(FormatVersion.SETTINGS, old.formatVersion());
    assertEquals(0.5, old.distortion());
    assertEquals(0.5, old.shake());
    assertEquals(0.5, old.flashes());
    assertEquals(0.5, old.particles());
    String text = Files.readString(ASSETS.resolve("data/settings.json"));
    SettingsDef settings = Formats.readSettings(text(text), "settings.json");
    for (String field : new String[] {"distortion", "shake", "flashes", "particles"}) {
      String line = "\"" + field + "\" : 1.0";
      assertTrue(text.contains(line), line);
      // Each share is set on its own: changing one leaves the others where they were.
      SettingsDef one =
          Formats.readSettings(text(text.replace(line, "\"" + field + "\" : 0.0")), "s.json");
      assertEquals(0.0, share(one, field), field);
      for (String other : new String[] {"distortion", "shake", "flashes", "particles"}) {
        if (!other.equals(field)) {
          assertEquals(share(settings, other), share(one, other), field + " moved " + other);
        }
      }
      FormatException error =
          assertThrows(
              FormatException.class,
              () ->
                  Formats.readSettings(
                      text(text.replace(line, "\"" + field + "\" : 1.5")), "s.json"));
      assertTrue(error.getMessage().contains(field), error.getMessage());
    }
  }

  private static double share(SettingsDef settings, String field) {
    return switch (field) {
      case "distortion" -> settings.distortion();
      case "shake" -> settings.shake();
      case "flashes" -> settings.flashes();
      default -> settings.particles();
    };
  }

  @Test
  @Krav({"FX_R15.10", "FX_R19.05"})
  void everyShippedSoundIsAParameterFileAndAWrongValueNamesTheFileAndTheField() throws IOException {
    try (var files = Files.list(ASSETS.resolve("sounds"))) {
      long read =
          files
              .filter(p -> p.toString().endsWith(".json"))
              .peek(
                  p -> {
                    try (InputStream in = Files.newInputStream(p)) {
                      assertNotNull(Formats.readSound(in, p.toString()));
                    } catch (IOException e) {
                      throw new java.io.UncheckedIOException(e);
                    }
                  })
              .count();
      assertTrue(read >= 14, "the shipped sounds: " + read);
    }
    String text = Files.readString(ASSETS.resolve("sounds/engine.json"));
    for (String[] bad :
        new String[][] {
          {"\"priority\": 4", "\"priority\": 0", "priority"},
          {"\"priority\": 4", "\"priority\": 11", "priority"},
          {"\"category\": \"effect\"", "\"category\": \"noise\"", "category"},
          {"\"wave\": \"saw\"", "\"wave\": \"triangle\"", "wave"},
          {"\"frequency\": 55", "\"frequency\": 0", "frequency"},
          {"\"noise\": 0.3", "\"noise\": 1.5", "noise"}
        }) {
      assertTrue(text.contains(bad[0]), bad[0]);
      FormatException error =
          assertThrows(
              FormatException.class,
              () -> Formats.readSound(text(text.replace(bad[0], bad[1])), "sounds/engine.json"));
      assertTrue(
          error.getMessage().contains("sounds/engine.json") && error.getMessage().contains(bad[2]),
          error.getMessage());
    }
    // The two ends of the priority are allowed.
    assertEquals(
        1,
        Formats.readSound(text(text.replace("\"priority\": 4", "\"priority\": 1")), "e")
            .priority());
    assertEquals(
        10,
        Formats.readSound(text(text.replace("\"priority\": 4", "\"priority\": 10")), "e")
            .priority());
  }

  @Test
  @Krav({"FX_R07.03.04", "FX_R11.14"})
  void aLevelWrittenInVersionThreeGetsLooseObjectsThatCannotBeDestroyed() throws IOException {
    LevelDef old = read(minimalV3());
    assertEquals(FormatVersion.LEVEL, old.formatVersion());
    for (FreeBodyDef free : old.freeBodies()) {
      assertEquals(0.0, free.hull(), free.id());
      assertTrue(free.shape().isEmpty(), "round");
    }
    // A version 3 file may not hold the new fields.
    String withHull = minimalV3().replace("\"mass\" : 50", "\"mass\" : 50, \"hull\" : 5");
    assertRejected(withHull, "hull", "version 3");
  }

  @Test
  @Krav("FX_R07.03.04")
  void anAsteroidHasAHullAndAnOutlineAndWrongOnesAreRejected() throws IOException {
    String asteroid =
        minimal()
            .replace(
                "\"hull\" : 0, \"shape\" : []",
                "\"hull\" : 40, \"shape\" : [ { \"x\" : 5, \"y\" : 0 }, { \"x\" : -3, \"y\" : 4 },"
                    + " { \"x\" : -3, \"y\" : -4 } ]");
    FreeBodyDef rock = read(asteroid).freeBodies().get(0);
    assertEquals(40.0, rock.hull());
    assertEquals(3, rock.shape().size());
    assertEquals(new Point(-3, 4), rock.shape().get(1));
    assertRejected(minimal().replace("\"hull\" : 0", "\"hull\" : -1"), "freeBodies[sten].hull");
    assertRejected(
        minimal()
            .replace(
                "\"shape\" : []",
                "\"shape\" : [ { \"x\" : 5, \"y\" : 0 }, { \"x\" : -3, \"y\" : 4 } ]"),
        "freeBodies[sten].shape");
  }

  @Test
  @Krav({"FX_R06.04.07", "FX_R11.14"})
  void aWeaponFromVersionOneDoesNotExplodeAndTheBombDoes() throws IOException {
    WeaponDef old;
    try (InputStream in = FormatsTest.class.getResourceAsStream("/data/v1/weapons/cannon.json")) {
      assertNotNull(in, "the version 1 weapon fixture is missing");
      old = Formats.readWeapon(in, "data/v1/weapons/cannon.json");
    }
    assertEquals(FormatVersion.WEAPON, old.formatVersion());
    assertFalse(old.explodes());
    WeaponDef bomb;
    try (InputStream in = Files.newInputStream(ASSETS.resolve("data/weapons/bomb.json"))) {
      bomb = Formats.readWeapon(in, "data/weapons/bomb.json");
    }
    assertTrue(bomb.explodes());
    assertTrue(bomb.blastReach() > 0);
    String text = Files.readString(ASSETS.resolve("data/weapons/bomb.json"));
    FormatException error =
        assertThrows(
            FormatException.class,
            () ->
                Formats.readWeapon(
                    text(text.replace("\"blastReach\" : 250", "\"blastReach\" : 0")), "b.json"));
    assertTrue(error.getMessage().contains("blastReach"), error.getMessage());
  }

  @Test
  @Krav("FX_R19.05")
  void aWeaponWithoutANameIsRefusedNamingItsId() throws IOException {
    // Read, a weapon with a null id made the match's check throw (architecture review W6, N5).
    String cannon = Files.readString(ASSETS.resolve("data/weapons/cannon.json"));
    for (String id : new String[] {"null", "\"\"", "\"  \""}) {
      FormatException error =
          assertThrows(
              FormatException.class,
              () ->
                  Formats.readWeapon(
                      text(cannon.replace("\"id\" : \"cannon\"", "\"id\" : " + id)), "c.json"),
              id);
      assertTrue(error.getMessage().startsWith("c.json: id: "), error.getMessage());
    }
  }

  @Test
  @Krav("FX_R19.05")
  void aListOrAnEntryOfOneGivenAsNullIsRefusedNamingIt() throws IOException {
    // The library's own words named the record and not the field (architecture review W6, N5).
    com.fasterxml.jackson.databind.ObjectMapper json =
        new com.fasterxml.jackson.databind.ObjectMapper();
    com.fasterxml.jackson.databind.node.ObjectNode level =
        (com.fasterxml.jackson.databind.node.ObjectNode) json.readTree(minimal());
    List<String> lists = new java.util.ArrayList<>();
    level.properties().forEach(f -> lists.add(f.getValue().isArray() ? f.getKey() : null));
    for (String name : lists) {
      if (name != null) {
        com.fasterxml.jackson.databind.node.ObjectNode copy = level.deepCopy();
        copy.putNull(name);
        assertRejected(json.writeValueAsString(copy), "test.json: " + name + ": must be a list");
      }
    }
    com.fasterxml.jackson.databind.node.ObjectNode inner = level.deepCopy();
    ((com.fasterxml.jackson.databind.node.ObjectNode) inner.get("paths").get(0)).putNull("points");
    assertRejected(json.writeValueAsString(inner), "test.json: paths[0].points: must be a list");
    com.fasterxml.jackson.databind.node.ObjectNode entry = level.deepCopy();
    ((com.fasterxml.jackson.databind.node.ArrayNode) entry.get("paths").get(0).get("points"))
        .insertNull(1);
    assertRejected(
        json.writeValueAsString(entry), "test.json: paths[0].points[1]: must not be null");
    com.fasterxml.jackson.databind.node.ObjectNode mode = level.deepCopy();
    ((com.fasterxml.jackson.databind.node.ArrayNode) mode.get("modes")).insertNull(0);
    assertRejected(json.writeValueAsString(mode), "test.json: modes[0]: must not be null");
  }

  @Test
  @Krav({"FX_R06.04.06", "FX_R11.14", "FX_R19.05"})
  void aWeaponFromVersionTwoFiresShotsAndTheMinelayersWeaponLaysMines() throws IOException {
    WeaponDef old;
    try (InputStream in = FormatsTest.class.getResourceAsStream("/data/v2/weapons/cannon.json")) {
      assertNotNull(in, "the version 2 weapon fixture is missing");
      old = Formats.readWeapon(in, "data/v2/weapons/cannon.json");
    }
    assertEquals(FormatVersion.WEAPON, old.formatVersion());
    assertFalse(old.laysMines());
    assertNull(old.mine());
    String text = Files.readString(ASSETS.resolve("data/weapons/mine.json"));
    WeaponDef mine = Formats.readWeapon(text(text), "data/weapons/mine.json");
    assertTrue(mine.laysMines());
    assertFalse(mine.explodes(), "a mine explodes as a mine, not where a shot ends");
    assertTrue(mine.mine().trigger() > 0);
    for (String[] bad :
        new String[][] {
          {"\"trigger\" : 40", "\"trigger\" : 0", "mine.trigger"},
          {"\"trigger\" : 40", "\"trigger\" : 5000", "mine.trigger"},
          {"\"arming\" : 1", "\"arming\" : -1", "mine.arming"},
          {"\"damage\" : 0,", "\"damage\" : 5,", "damage"},
          {"\"blastImpulse\" : 1200", "\"blastImpulse\" : 0", "blastImpulse"},
        }) {
      FormatException error =
          assertThrows(
              FormatException.class,
              () -> Formats.readWeapon(text(text.replace(bad[0], bad[1])), "m.json"),
              bad[1]);
      assertTrue(error.getMessage().contains(bad[2]), error.getMessage());
    }
    // A file of version 2 may not hold the field of version 3.
    String v2 = text.replace("\"formatVersion\" : 3", "\"formatVersion\" : 2");
    FormatException error =
        assertThrows(FormatException.class, () -> Formats.readWeapon(text(v2), "m.json"));
    assertTrue(error.getMessage().contains("mine"), error.getMessage());
  }
}
