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
import java.nio.file.Files;
import java.nio.file.Path;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

class FormatsTest {

  private static final Path ASSETS = Path.of("..", "assets");

  private static String minimal() throws IOException {
    try (InputStream in = FormatsTest.class.getResourceAsStream("/levels/v1/minimal.json")) {
      assertNotNull(in, "the version 1 fixture is missing");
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
  @Krav("FX_R11.14")
  void aVersionOneLevelIsReadWithEveryFieldInPlace() throws IOException {
    LevelDef level = read(minimal());
    assertEquals(1, level.formatVersion());
    assertEquals("Minimal", level.name());
    assertEquals(1000.0, level.width());
    assertEquals(4, level.walls().get(0).points().size());
    assertEquals(2, level.bodies().size());
    assertEquals("planet", level.bodies().get(1).orbit().around());
    assertEquals(30.0, level.bodies().get(1).orbit().periodSeconds());
    assertEquals(60.0, level.freeBodies().get(0).velocityX());
    assertEquals(100.0, level.spawns().get(0).x());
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
        minimal().replace("\"formatVersion\" : 1", "\"formatVersion\" : 2"),
        "formatVersion",
        "version 2",
        "up to version 1");
    assertRejected(minimal().replace("\"formatVersion\" : 1,", ""), "formatVersion");
    assertRejected(minimal().replace("\"formatVersion\" : 1", "\"formatVersion\" : 0"), "0");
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
        json.replace("\"periodSeconds\" : 30", "\"periodSeconds\" : 0"), "periodSeconds");
    assertRejected(
        json.replace("{ \"x\" : 100, \"y\" : 400, \"headingDegrees\" : 0 }", ""), "spawns");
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
    try (InputStream in = Files.newInputStream(ASSETS.resolve("data/tuning.json"))) {
      TuningSet tuning = Formats.readTuning(in, "tuning.json");
      assertEquals(200.0, tuning.value("ship.thrustAccel"));
      assertEquals("ship.radius", tuning.values().keySet().iterator().next());
    }
    try (InputStream in = Files.newInputStream(ASSETS.resolve("data/ships/fighter.json"))) {
      ShipDef ship = Formats.readShip(in, "fighter.json");
      assertEquals(4, ship.shape().size());
    }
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
}
