package net.force2dev.fysix2.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionChecks;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.MissionFields;
import net.force2dev.fysix2.format.api.MotherShipDef;
import net.force2dev.fysix2.format.api.PartDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The mother ship in the formats (docs/adr/0084): ship format 5 holds a class's parts, motion and
 * fighters; level format 8 holds the mother ships of a level; a mission names one and its parts.
 */
class MotherShipFormatTest {

  private static final Path ASSETS = Path.of("..", "assets");

  private static InputStream text(String json) {
    return new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
  }

  private static String resource(String path) throws IOException {
    try (InputStream in = MotherShipFormatTest.class.getResourceAsStream(path)) {
      assertNotNull(in, "the fixture " + path + " is missing");
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  private static String carrier() throws IOException {
    return Files.readString(ASSETS.resolve("data/ships/enemy-carrier.json"));
  }

  private static void assertShipRefused(String json, String expected) {
    FormatException error =
        assertThrows(FormatException.class, () -> Formats.readShip(text(json), "s.json"));
    assertTrue(error.getMessage().contains(expected), error.getMessage());
  }

  @Test
  @Krav({"FX_R03.12", "FX_R07.03.17"})
  void theShippedMotherShipIsAClassOfPartsWithExactlyOneCore() throws IOException {
    ShipDef ship = Formats.readShip(text(carrier()), "data/ships/enemy-carrier.json");
    assertEquals(FormatVersion.SHIP, ship.formatVersion());
    assertNotNull(ship.mother());
    List<String> kinds = ship.mother().parts().stream().map(PartDef::kind).toList();
    for (String kind : PartDef.KINDS) {
      assertTrue(kinds.contains(kind), "the shipped mother ship has a part of each kind: " + kind);
    }
    assertEquals(1, kinds.stream().filter(PartDef.CORE::equals).count());
    assertEquals("enemy-drone", ship.mother().launchShip());
    assertTrue(ship.mother().length() > 5 * 2 * 9.5, "five times the longest class's length");
  }

  @Test
  void aShipOfVersion4IsAShipOfOnePieceAndOneThatNamesAMotherIsRefused() throws IOException {
    String v4 = resource("/data/v4/ships/scout.json");
    ShipDef old = Formats.readShip(text(v4), "data/v4/ships/scout.json");
    assertNull(old.mother());
    assertEquals(FormatVersion.SHIP, old.formatVersion());
    String named = v4.replace("\"magazines\"", "\"mother\" : null,\n  \"magazines\"");
    assertShipRefused(named, "mother");
  }

  @Test
  @Krav("FX_R03.12")
  void eachWrongValueOfAMotherShipIsRefusedAndNamed() throws IOException {
    String json = carrier();
    assertShipRefused(json.replace("\"kind\": \"core\"", "\"kind\": \"hull\""), "exactly one core");
    assertShipRefused(json.replace("\"kind\": \"engine\"", "\"kind\": \"tower\""), "kind");
    assertShipRefused(
        json.replace("\"x\": -150", "\"x\": -170"), "mother.parts[motor].x, y, radius");
    assertShipRefused(json.replace("\"hull\": 300", "\"hull\": 0"), "mother.parts[kärna].hull");
    assertShipRefused(
        json.replace("\"weapon\": \"spreader\"", "\"weapon\": \"laser\""), "weapon: must be one");
    assertShipRefused(
        json.replace("\"fieldOfViewDegrees\": 220", "\"fieldOfViewDegrees\": 400"),
        "fieldOfViewDegrees");
    assertShipRefused(
        json.replace("\"kind\": \"hangar\"", "\"kind\": \"hull\"")
            .replace("\"directionDegrees\": -90,", "\"directionDegrees\": 0,"),
        "needs a hangar");
    assertShipRefused(json.replace("\"launchMost\": 1", "\"launchMost\": 17"), "launchMost");
    assertShipRefused(json.replace("\"pullRange\": 700", "\"pullRange\": 100"), "pullRange");
    assertShipRefused(json.replace("\"maxSpeed\": 25", "\"maxSpeed\": 0"), "maxSpeed");
    assertShipRefused(json.replace("\"id\": \"babord2\"", "\"id\": \"babord1\""), "more than once");
  }

  private static final String MOTHER =
      """
      [ {
        "id" : "moder",
        "ship" : "enemy-carrier",
        "x" : 2000,
        "y" : 2000,
        "headingDegrees" : 90,
        "team" : 1,
        "behaviour" : "path",
        "path" : ""
      } ]""";

  private static String withMother(String level, String mother) {
    return level.replace("\"motherShips\" : [ ]", "\"motherShips\" : " + mother);
  }

  @Test
  @Krav("FX_R07.03.17")
  void aLevelHoldsItsMotherShipsAndWritesThemBack() throws IOException {
    String json = withMother(resource("/levels/v8/minimal.json"), MOTHER);
    LevelDef level = Formats.readLevel(text(json), "l.json");
    assertEquals(
        List.of(new MotherShipDef("moder", "enemy-carrier", 2000, 2000, 90, 1, "path", "")),
        level.motherShips());
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeLevel(level, out);
    assertEquals(level, Formats.readLevel(text(out.toString(StandardCharsets.UTF_8)), "again"));
    // The sample with everything holds one too.
    LevelDef everything =
        Formats.readLevel(text(resource("/levels/v8/everything.json")), "everything.json");
    assertEquals(1, everything.motherShips().size());
  }

  @Test
  @Krav("FX_R07.03.17")
  void eachWrongFieldOfAMotherShipInALevelIsNamed() throws IOException {
    String level = resource("/levels/v8/minimal.json");
    for (String[] wrong :
        new String[][] {
          {"\"behaviour\" : \"path\"", "\"behaviour\" : \"flee\"", "motherShips[moder].behaviour"},
          {"\"team\" : 1", "\"team\" : -1", "motherShips[moder].team"},
          {"\"ship\" : \"enemy-carrier\"", "\"ship\" : \"\"", "motherShips[moder].ship"},
          {"\"id\" : \"moder\"", "\"id\" : \"nr-1\"", "motherShips[nr-1].id"},
        }) {
      String json = withMother(level, MOTHER.replace(wrong[0], wrong[1]));
      FormatException error =
          assertThrows(FormatException.class, () -> Formats.readLevel(text(json), "l.json"));
      assertTrue(error.getMessage().contains(wrong[2]), error.getMessage());
    }
  }

  @Test
  void aLevelOfVersion7HasNoMotherShipsAndOneThatHoldsTheFieldIsRefused() throws IOException {
    String v7 = resource("/levels/v7/minimal.json");
    assertEquals(List.of(), Formats.readLevel(text(v7), "v7.json").motherShips());
    String named = v7.replaceFirst("\\{", "{\n  \"motherShips\" : [],");
    FormatException error =
        assertThrows(FormatException.class, () -> Formats.readLevel(text(named), "v7.json"));
    assertTrue(error.getMessage().contains("motherShips"), error.getMessage());
  }

  @Test
  @Krav("FX_R07.03.17")
  void aMissionNamesAMotherShipAndItsPartsAsItNamesAnyObject() throws IOException {
    LevelDef level =
        Formats.readLevel(text(withMother(resource("/levels/v8/minimal.json"), MOTHER)), "l.json");
    MissionFields.Naming destroy =
        MissionFields.naming(MissionDef.Goal.class, MissionDef.Goal.DESTROY, "objects");
    assertTrue(destroy.names(null, level).contains("moder"));
    assertTrue(MissionFields.isPart(destroy, level, "moder.kärna"));
    assertTrue(!MissionFields.isPart(destroy, level, "moder."), "a part needs its own name");
    assertTrue(!MissionFields.isPart(destroy, level, "annan.kärna"), "of a mother ship there is");
    MissionFields.Naming zone =
        MissionFields.naming(MissionDef.Trigger.class, MissionDef.Trigger.ZONE, "object");
    assertTrue(zone.names(null, level).contains("moder"), "a mother ship moves into a zone");
    assertNotNull(MissionChecks.class);
  }
}
