package net.force2dev.fysix2.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The one weapon and the one hit in rule format 2 (FX_R06.12, docs/adr/0113). */
class LaserOnlyRulesFormatTest {

  private static final Path RULES = Path.of("..", "assets", "data", "rules");

  private static InputStream text(String json) {
    return new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
  }

  private static String resource(String path) throws IOException {
    try (InputStream in = LaserOnlyRulesFormatTest.class.getResourceAsStream(path)) {
      assertNotNull(in, "the fixture " + path + " is missing");
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  private static void assertRefused(String json, String expected) {
    FormatException error =
        assertThrows(FormatException.class, () -> Formats.readRules(text(json), "r.json"));
    assertTrue(error.getMessage().contains(expected), error.getMessage());
  }

  @Test
  @Krav("FX_R06.12")
  void theShippedLaserOnlyRulesGiveEveryoneTheLaserAndLetOneHitDestroy() throws IOException {
    RuleSet rules =
        Formats.readRules(
            text(Files.readString(RULES.resolve("bara-laser.json"))), "bara-laser.json");
    assertEquals(FormatVersion.RULES, rules.formatVersion());
    assertEquals("laser", rules.onlyWeapon());
    assertTrue(rules.oneHit());
    assertTrue(rules.weapons(), "weapons can be fired");
    assertEquals(List.of(), rules.standardFor(), "no mode's standard: the player chooses it");
  }

  @Test
  void aTimedCopyKeepsTheOneWeaponAndTheOneHit() throws IOException {
    RuleSet rules =
        Formats.readRules(
            text(Files.readString(RULES.resolve("bara-laser.json"))), "bara-laser.json");
    // As a team mode is played: with a time limit (FX_R09.03).
    RuleSet timed = rules.withTimeLimit(300);
    assertEquals(300, timed.timeLimit());
    assertEquals("laser", timed.onlyWeapon());
    assertTrue(timed.oneHit());
    assertEquals(rules, timed.withTimeLimit(rules.timeLimit()), "and nothing else changes");
  }

  @Test
  void aClassArmedWithItsOwnWeaponsIsTheClassAsItWas() throws IOException {
    try (var files = Files.list(Path.of("..", "assets", "data", "ships"))) {
      for (Path file : files.filter(p -> p.toString().endsWith(".json")).sorted().toList()) {
        ShipDef ship = Formats.readShip(text(Files.readString(file)), file.toString());
        assertEquals(ship, ship.withWeapons(ship.weapons(), ship.magazines()), file.toString());
      }
    }
  }

  @Test
  void theOtherShippedRulesKeepTheClassesWeaponsAndTheirDamage() throws IOException {
    for (String file : List.of("modern.json", "klassisk.json")) {
      RuleSet rules = Formats.readRules(text(Files.readString(RULES.resolve(file))), file);
      assertNull(rules.onlyWeapon(), file);
      assertFalse(rules.oneHit(), file);
    }
  }

  @Test
  void aRuleSetOfVersion1KeepsItsWeaponsAndOneThatNamesTheNewFieldsIsRefused() throws IOException {
    String v1 = resource("/data/v1/rules/modern.json");
    RuleSet old = Formats.readRules(text(v1), "data/v1/rules/modern.json");
    assertEquals(FormatVersion.RULES, old.formatVersion());
    assertNull(old.onlyWeapon());
    assertFalse(old.oneHit());
    assertEquals("modern", old.id());
    assertRefused(
        v1.replace("\"friendlyFire\" : false", "\"friendlyFire\" : false, \"oneHit\" : true"),
        "oneHit");
    assertRefused(
        v1.replace(
            "\"friendlyFire\" : false", "\"friendlyFire\" : false, \"onlyWeapon\" : \"laser\""),
        "onlyWeapon");
  }

  @Test
  void aBlankOnlyWeaponIsRefusedAndNamed() throws IOException {
    String json = Files.readString(RULES.resolve("bara-laser.json"));
    assertRefused(
        json.replace("\"onlyWeapon\" : \"laser\"", "\"onlyWeapon\" : \" \""), "onlyWeapon");
  }
}
