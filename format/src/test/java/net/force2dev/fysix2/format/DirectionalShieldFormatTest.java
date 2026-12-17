package net.force2dev.fysix2.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The shield in directions in ship format 6 (FX_R06.11, docs/adr/0114). */
class DirectionalShieldFormatTest {

  private static final Path SHIPS = Path.of("..", "assets", "data", "ships");

  private static InputStream text(String json) {
    return new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
  }

  private static String resource(String path) throws IOException {
    try (InputStream in = DirectionalShieldFormatTest.class.getResourceAsStream(path)) {
      assertNotNull(in, "the fixture " + path + " is missing");
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  private static ShipDef shipped(String file) throws IOException {
    return Formats.readShip(text(Files.readString(SHIPS.resolve(file))), file);
  }

  private static void assertRefused(String json, String expected) {
    FormatException error =
        assertThrows(FormatException.class, () -> Formats.readShip(text(json), "s.json"));
    assertTrue(error.getMessage().contains(expected), error.getMessage());
  }

  @Test
  @Krav("FX_R06.11")
  void theShippedDefenderHasItsShieldInDirectionsAndNoOtherClassHas() throws IOException {
    ShipDef defender = shipped("defender.json");
    assertEquals(FormatVersion.SHIP, defender.formatVersion());
    assertTrue(defender.directionalShield());
    assertEquals(85, defender.shield(), "85 in each part");
    for (String other :
        List.of("fighter.json", "scout.json", "bomber.json", "enemy-fighter.json")) {
      assertFalse(shipped(other).directionalShield(), other);
    }
  }

  @Test
  void aShipOfVersion5HasAShieldThatIsOneWholeAndOneThatNamesTheFieldIsRefused()
      throws IOException {
    String v5 = resource("/data/v5/ships/enemy-carrier.json");
    assertFalse(Formats.readShip(text(v5), "v5.json").directionalShield());
    assertRefused(
        v5.replace("\"mother\":", "\"directionalShield\": true,\n  \"mother\":"),
        "directionalShield");
  }

  @Test
  void aShieldInDirectionsIsRefusedOnAMotherShipAndOnAClassWithoutAShield() throws IOException {
    String defender = Files.readString(SHIPS.resolve("defender.json"));
    assertRefused(defender.replace("\"shield\" : 85", "\"shield\" : 0"), "directionalShield");
    String carrier = Files.readString(SHIPS.resolve("enemy-carrier.json"));
    assertRefused(
        carrier
            .replace("\"formatVersion\": 5", "\"formatVersion\": 6")
            .replace(
                "\"mother\":",
                """
                "sideThrusters": null,
                  "directionalShield": true,
                  "mother":"""),
        "a mother ship's shield is its own");
  }
}
