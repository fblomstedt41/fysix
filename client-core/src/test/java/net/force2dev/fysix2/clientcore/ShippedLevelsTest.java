package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.force2dev.fysix2.clientcore.internal.GameData;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The levels the game ships with, as files (FX_R01.08). */
class ShippedLevelsTest {

  /** The word for each role that a level's description must use, as it is said in Swedish. */
  private static final Map<String, String> WORDS =
      Map.of(
          "sling", "slung",
          "shelter", "skydd",
          "obstacle", "hinder",
          "resource", "resurs",
          "none", "ingen");

  private static List<LevelDef> levels() throws IOException {
    Path assets = Path.of(System.getProperty("fysix.assets"));
    List<LevelDef> levels = new ArrayList<>();
    for (String path : GameData.LEVELS) {
      try (InputStream in = Files.newInputStream(assets.resolve(path))) {
        levels.add(Formats.readLevel(in, path));
      }
    }
    return levels;
  }

  /** Tells whether anything on the level pulls: a body, a gravity point, a zone or the level. */
  private static boolean anyGravity(LevelDef level) {
    boolean any = level.uniformGravity().x() != 0 || level.uniformGravity().y() != 0;
    for (BodyDef body : level.bodies()) {
      any |= body.surfaceGravity() > 0;
    }
    for (ZoneDef zone : level.zones()) {
      any |= zone.gravity().x() != 0 || zone.gravity().y() != 0;
    }
    return any || level.gravityPoints().stream().anyMatch(p -> p.strength() != 0);
  }

  @Test
  @Krav("FX_R01.08")
  void everyLevelSaysWhatGravityIsForAndIsBuiltForIt() throws IOException {
    List<String> roles = new ArrayList<>();
    for (LevelDef level : levels()) {
      String role = level.gravityRole();
      String word = WORDS.get(role);
      assertTrue(word != null, level.name() + ": a role from the list, not " + role);
      assertTrue(
          level.description().toLowerCase(Locale.ROOT).contains(word),
          level.name()
              + " says in its description that gravity is "
              + word
              + ": "
              + level.description());
      if (role.equals("none")) {
        assertTrue(!anyGravity(level), level.name() + ": nothing pulls on a level without");
      } else {
        assertTrue(anyGravity(level), level.name() + ": something pulls");
      }
      if (role.equals("sling")) {
        assertTrue(
            level.bodies().stream().anyMatch(b -> b.slingBonus() > 0),
            level.name() + ": a body to sling round");
      }
      if (!roles.contains(role)) {
        roles.add(role);
      }
    }
    assertEquals(WORDS.size(), roles.size(), "every role is used by some level: " + roles);
  }
}
