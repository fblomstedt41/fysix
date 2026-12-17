package net.force2dev.fysix2.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SideThrustersDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The side thrusters in ship format 6 (FX_R03.14, docs/adr/0112). */
class SideThrustersFormatTest {

  private static final Path ASSETS = Path.of("..", "assets");

  private static InputStream text(String json) {
    return new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
  }

  private static String resource(String path) throws IOException {
    try (InputStream in = SideThrustersFormatTest.class.getResourceAsStream(path)) {
      assertNotNull(in, "the fixture " + path + " is missing");
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  private static String scout() throws IOException {
    return Files.readString(ASSETS.resolve("data/ships/scout.json"));
  }

  private static void assertShipRefused(String json, String expected) {
    FormatException error =
        assertThrows(FormatException.class, () -> Formats.readShip(text(json), "s.json"));
    assertTrue(error.getMessage().contains(expected), error.getMessage());
  }

  @Test
  @Krav("FX_R03.14")
  void theShippedScoutHasSideThrustersThatActAheadOfItsCentre() throws IOException {
    ShipDef scout = Formats.readShip(text(scout()), "data/ships/scout.json");
    assertEquals(FormatVersion.SHIP, scout.formatVersion());
    SideThrustersDef side = scout.sideThrusters();
    assertNotNull(side);
    assertEquals(650, side.force());
    assertEquals(1, side.offset());
    assertEquals(0.5, side.settle());
    assertNull(scout.mother());
  }

  @Test
  void aShipOfVersion5HasNoSideThrustersAndOneThatNamesThemIsRefused() throws IOException {
    String v5 = resource("/data/v5/ships/enemy-carrier.json");
    ShipDef old = Formats.readShip(text(v5), "data/v5/ships/enemy-carrier.json");
    assertNull(old.sideThrusters());
    assertNotNull(old.mother());
    assertEquals(FormatVersion.SHIP, old.formatVersion());
    String named = v5.replace("\"mother\":", "\"sideThrusters\": null,\n  \"mother\":");
    assertShipRefused(named, "sideThrusters");
  }

  @Test
  @Krav("FX_R03.14")
  void eachWrongValueOfSideThrustersIsRefusedAndNamed() throws IOException {
    String json = scout();
    assertShipRefused(json.replace("\"force\" : 650", "\"force\" : 0"), "sideThrusters.force");
    assertShipRefused(json.replace("\"offset\" : 1", "\"offset\" : 5.5"), "sideThrusters.offset");
    assertShipRefused(json.replace("\"offset\" : 1", "\"offset\" : -6"), "sideThrusters.offset");
    assertShipRefused(json.replace("\"settle\" : 0.5", "\"settle\" : 0"), "sideThrusters.settle");
    String mother = Files.readString(ASSETS.resolve("data/ships/enemy-carrier.json"));
    assertShipRefused(
        mother
            .replace("\"formatVersion\": 5", "\"formatVersion\": 6")
            .replace(
                "\"mother\":",
                """
                "sideThrusters": { "force": 10, "offset": 0, "settle": 1 },
                  "directionalShield": false,
                  "mother":"""),
        "a mother ship has none");
  }
}
