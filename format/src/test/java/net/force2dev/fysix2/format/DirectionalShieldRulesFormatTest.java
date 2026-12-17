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
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The shield in directions in rule format 2 (FX_R06.11, docs/adr/0114). */
class DirectionalShieldRulesFormatTest {

  private static final Path RULES = Path.of("..", "assets", "data", "rules");

  private static InputStream text(String json) {
    return new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
  }

  private static RuleSet shipped(String file) throws IOException {
    return Formats.readRules(text(Files.readString(RULES.resolve(file))), file);
  }

  @Test
  @Krav("FX_R06.11")
  void theShippedRulesOfTheShieldInDirectionsAreModernsWithEveryShieldInParts() throws IOException {
    RuleSet rules = shipped("riktad-skold.json");
    assertEquals(FormatVersion.RULES, rules.formatVersion());
    assertTrue(rules.shieldsInDirections());
    assertNull(rules.onlyWeapon(), "the classes' own weapons");
    assertFalse(rules.oneHit(), "shots hurt by their damage");
    assertEquals(List.of(), rules.standardFor(), "no mode's standard: the player chooses it");
    RuleSet modern = shipped("modern.json");
    assertEquals(
        modern,
        new RuleSet(
            modern.formatVersion(),
            modern.id(),
            modern.name(),
            modern.standardFor(),
            rules.lives(),
            rules.timeLimit(),
            rules.weapons(),
            rules.damageFactor(),
            rules.gravityFactor(),
            rules.fuel(),
            rules.deadlyWalls(),
            rules.slingBonus(),
            rules.softCap(),
            rules.predictedPath(),
            rules.autoZoom(),
            rules.gameSpeed(),
            rules.selfHit(),
            rules.friendlyFire(),
            rules.onlyWeapon(),
            rules.oneHit(),
            false),
        "Modern's values in all else");
  }

  @Test
  void theOtherShippedRulesKeepEveryShieldWhole() throws IOException {
    for (String file : List.of("modern.json", "klassisk.json", "bara-laser.json")) {
      assertFalse(shipped(file).shieldsInDirections(), file);
    }
  }

  @Test
  void aTimedCopyKeepsTheShieldInDirections() throws IOException {
    RuleSet rules = shipped("riktad-skold.json");
    RuleSet timed = rules.withTimeLimit(300);
    assertTrue(timed.shieldsInDirections());
    assertEquals(rules, timed.withTimeLimit(rules.timeLimit()), "and nothing else changes");
  }

  @Test
  void aRuleSetOfVersion1HasEveryShieldWholeAndOneThatNamesTheFieldIsRefused() throws IOException {
    String v1;
    try (InputStream in =
        DirectionalShieldRulesFormatTest.class.getResourceAsStream("/data/v1/rules/modern.json")) {
      assertNotNull(in, "the version 1 sample");
      v1 = new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
    assertFalse(Formats.readRules(text(v1), "v1.json").shieldsInDirections());
    String named =
        v1.replace(
            "\"friendlyFire\" : false", "\"friendlyFire\" : false, \"shieldsInDirections\" : true");
    FormatException error =
        assertThrows(FormatException.class, () -> Formats.readRules(text(named), "v1.json"));
    assertTrue(error.getMessage().contains("shieldsInDirections"), error.getMessage());
  }
}
