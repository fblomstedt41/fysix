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
import java.util.List;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The ship format 4, the weapon format 4 and the tuning format 8 of wave W8 (docs/adr/0080). */
class ShipsAndWeaponsFormatTest {

  private static final Path ASSETS = Path.of("..", "assets");

  private static InputStream text(String json) {
    return new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
  }

  private static String resource(String path) throws IOException {
    try (InputStream in = ShipsAndWeaponsFormatTest.class.getResourceAsStream(path)) {
      assertNotNull(in, "the fixture " + path + " is missing");
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  private static void assertRefused(String json, String expected) {
    FormatException error =
        assertThrows(FormatException.class, () -> Formats.readWeapon(text(json), "w.json"));
    assertTrue(error.getMessage().contains(expected), error.getMessage());
  }

  /** A weapon of version 4 that fires one shot at a time, to add a kind to. */
  private static String plain(String kind) {
    return """
        {
          "formatVersion" : 4,
          "id" : "test",
          "muzzleSpeed" : 400,
          "fireRate" : 2,
          "shotMass" : 0.1,
          "shotRadius" : 2,
          "damage" : 10,
          "impactDamage" : 0,
          "life" : 2,
          "gravityFactor" : 1,
          "energyCost" : 5,
          "ammoCost" : 0,
          "maxLive" : 8,
          "blastImpulse" : 0,
          "blastReach" : 0,
          "blastDamagePerImpulse" : 0,
          "mine" : null,
          %s
        }
        """
        .formatted(kind);
  }

  @Test
  @Krav("FX_R11.14")
  void aWeaponOfVersionThreeFiresOneShotThatFliesWhereItIsFiredOrLaysMines() throws IOException {
    String v3 = resource("/data/v3/weapons/mine.json");
    WeaponDef old = Formats.readWeapon(text(v3), "data/v3/weapons/mine.json");
    assertEquals(FormatVersion.WEAPON, old.formatVersion());
    assertTrue(old.laysMines(), "the minelayer's weapon of version 3 still lays mines");
    assertNull(old.spread());
    assertNull(old.homing());
    assertNull(old.beam());
    assertEquals(1, old.volley());
    // A file of version 3 may not hold a field of version 4.
    for (String field : List.of("spread", "homing", "beam")) {
      String bad = v3.replace("\"mine\" : {", "\"" + field + "\" : null,\n  \"mine\" : {");
      FormatException error =
          assertThrows(FormatException.class, () -> Formats.readWeapon(text(bad), "m.json"));
      assertTrue(error.getMessage().contains(field), error.getMessage());
    }
  }

  @Test
  @Krav("FX_R11.14")
  void aShipOfVersionThreeCarriesWhatItDidAndMayNotNameTheJumpOrTheShieldPulse()
      throws IOException {
    String v3 = resource("/data/v3/ships/fighter.json");
    ShipDef old = Formats.readShip(text(v3), "data/v3/ships/fighter.json");
    assertEquals(FormatVersion.SHIP, old.formatVersion());
    assertEquals(List.of("afterburner", "brake"), List.copyOf(old.equipment().keySet()));
    for (String item : List.of("jump", "shieldPulse")) {
      String bad = v3.replace("\"brake\" : 0.3", "\"brake\" : 0.3,\n    \"" + item + "\" : 0.5");
      FormatException error =
          assertThrows(FormatException.class, () -> Formats.readShip(text(bad), "f.json"));
      assertTrue(error.getMessage().contains(item), error.getMessage());
      // In version 4 the same class may carry it.
      ShipDef now =
          Formats.readShip(text(bad.replace("\"formatVersion\" : 3", "\"formatVersion\" : 4")), "");
      assertEquals(0.5, now.equipment().get(item));
    }
  }

  @Test
  @Krav("FX_R11.14")
  void aTuningFileFromWaveSevenGetsTheJumpsAndTheShieldPulsesValues() throws IOException {
    TuningSet old =
        Formats.readTuning(text(resource("/data/v7/tuning.json")), "data/v7/tuning.json");
    assertEquals(FormatVersion.TUNING, old.formatVersion());
    TuningSet shipped;
    try (InputStream in = Files.newInputStream(ASSETS.resolve("data/tuning.json"))) {
      shipped = Formats.readTuning(in, "tuning.json");
    }
    for (String name :
        List.of(
            "jump.distance",
            "jump.charge",
            "shieldPulse.impulsePerShield",
            "shieldPulse.reach",
            "shieldPulse.damagePerImpulse")) {
      assertEquals(shipped.value(name), old.value(name), name);
    }
    assertEquals(
        OldTuning.asAnOldFileHasThem(shipped),
        old.values(),
        "a file of W7 gets the values the game ships");
  }

  @Test
  @Krav("FX_R11.14")
  void aWeaponOfVersionFourIsAFanASeekingShotOrABeamAndIsCheckedAsOne() {
    WeaponDef fan =
        Formats.readWeapon(
            text(
                plain(
                    """
                    "spread" : { "count" : 5, "angle" : 40 },
                    "homing" : null,
                    "beam" : null""")),
            "w.json");
    assertEquals(5, fan.volley());
    WeaponDef seeking =
        Formats.readWeapon(
            text(
                plain(
                    """
                    "spread" : null,
                    "homing" : { "turnRate" : 120, "seek" : 800, "cone" : 90 },
                    "beam" : null""")),
            "w.json");
    assertTrue(seeking.seeks());
    WeaponDef beam =
        Formats.readWeapon(
            text(
                plain(
                    """
                    "spread" : null,
                    "homing" : null,
                    "beam" : { "range" : 1200 }""")),
            "w.json");
    assertTrue(beam.firesBeam());
    assertRefused(
        plain(
            """
            "spread" : { "count" : 1, "angle" : 40 },
            "homing" : null,
            "beam" : null"""),
        "spread.count");
    assertRefused(
        plain(
            """
            "spread" : { "count" : 5, "angle" : 0 },
            "homing" : null,
            "beam" : null"""),
        "spread.angle");
    assertRefused(
        plain(
            """
            "spread" : null,
            "homing" : { "turnRate" : 0, "seek" : 800, "cone" : 90 },
            "beam" : null"""),
        "homing.turnRate");
    assertRefused(
        plain(
            """
            "spread" : null,
            "homing" : { "turnRate" : 120, "seek" : 800, "cone" : 200 },
            "beam" : null"""),
        "homing.cone");
    assertRefused(
        plain(
            """
            "spread" : null,
            "homing" : null,
            "beam" : { "range" : 0 }"""),
        "beam.range");
    assertRefused(
        plain(
            """
            "spread" : { "count" : 5, "angle" : 40 },
            "homing" : null,
            "beam" : { "range" : 1200 }"""),
        "at most one");
    assertRefused(
        plain(
                """
                "spread" : null,
                "homing" : null,
                "beam" : { "range" : 1200 }""")
            .replace("\"blastImpulse\" : 0", "\"blastImpulse\" : 100")
            .replace("\"blastReach\" : 0", "\"blastReach\" : 50"),
        "a beam does not explode");
    // Every field of version 4 must be there, as null when the weapon is not of its kind.
    assertRefused(
        plain(
            """
            "spread" : null,
            "homing" : null"""),
        "beam");
  }

  @Test
  @Krav("FX_R06.04")
  void theShippedClassesAndWeaponsOfWaveEightReadAsTheirKinds() throws IOException {
    // Chapter 6's table: each weapon a file of the game's, and the four pieces of equipment; the
    // tether has a key of its own (0068).
    for (String id : List.of("cannon", "spreader", "rocket", "missile", "laser", "mine", "bomb")) {
      assertEquals(id, weapon(id).id());
    }
    assertEquals(List.of("afterburner", "brake", "jump", "shieldPulse"), ShipDef.EQUIPMENT);
    for (String id : List.of("scout", "fighter", "bomber", "defender")) {
      try (InputStream in = Files.newInputStream(ASSETS.resolve("data/ships/" + id + ".json"))) {
        ShipDef ship = Formats.readShip(in, id);
        assertEquals(id, ship.id());
        assertEquals(ShipDef.EQUIPMENT, List.copyOf(ship.equipment().keySet()), id);
      }
    }
    WeaponDef spreader = weapon("spreader");
    assertTrue(spreader.volley() > 1);
    WeaponDef rocket = weapon("rocket");
    assertTrue(rocket.explodes() && rocket.homing() == null && rocket.spread() == null);
    assertTrue(weapon("missile").seeks());
    assertTrue(weapon("laser").firesBeam());
  }

  private static WeaponDef weapon(String id) throws IOException {
    try (InputStream in = Files.newInputStream(ASSETS.resolve("data/weapons/" + id + ".json"))) {
      return Formats.readWeapon(in, id);
    }
  }
}
