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
import java.util.stream.Stream;
import net.force2dev.fysix2.clientcore.api.LabSession;
import net.force2dev.fysix2.clientcore.internal.GameData;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.CampaignDef;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The levels the game ships with, as files (FX_R01.08). */
class ShippedLevelsTest {

  /**
   * The word for each role that a level's description must use, as it is said in Swedish; for an
   * obstacle, "hinder" or its definite form "hindret".
   */
  private static final Map<String, String> WORDS =
      Map.of(
          "sling", "slung",
          "shelter", "skydd",
          "obstacle", "hinder|hindret",
          "resource", "resurs",
          "none", "ingen");

  private static final Path ASSETS = Path.of(System.getProperty("fysix.assets"));

  /** The levels of the game's menus, in {@link GameData#LEVELS}. */
  private static List<LevelDef> levels() throws IOException {
    return read(GameData.LEVELS);
  }

  /**
   * Every level the game ships to be played: the menus' levels and the level each mission of the
   * game's campaigns names. The flight lab's level is the lab's, not one to play, and is left out;
   * that no other file under {@code assets/levels} is left out is asked here too.
   */
  private static List<LevelDef> shippedLevels() throws IOException {
    List<String> paths = new ArrayList<>(GameData.LEVELS);
    for (String campaign : GameData.CAMPAIGNS) {
      CampaignDef def;
      try (InputStream in = Files.newInputStream(ASSETS.resolve(campaign))) {
        def = Formats.readCampaign(in, campaign);
      }
      for (CampaignDef.Entry entry : def.missions()) {
        try (InputStream in = Files.newInputStream(ASSETS.resolve(entry.mission()))) {
          String level = Formats.readMission(in, entry.mission()).level();
          if (!paths.contains(level)) {
            paths.add(level);
          }
        }
      }
    }
    List<String> files;
    try (Stream<Path> listed = Files.list(ASSETS.resolve("levels"))) {
      files =
          listed
              .map(path -> "levels/" + path.getFileName())
              .filter(name -> name.endsWith(".json") && !name.equals(LabSession.LEVEL_FILE))
              .sorted()
              .toList();
    }
    assertEquals(files, paths.stream().sorted().toList(), "every level file is read");
    return read(paths);
  }

  private static List<LevelDef> read(List<String> paths) throws IOException {
    List<LevelDef> levels = new ArrayList<>();
    for (String path : paths) {
      try (InputStream in = Files.newInputStream(ASSETS.resolve(path))) {
        levels.add(Formats.readLevel(in, path));
      }
    }
    return levels;
  }

  /** Tells whether a text holds a word, or one of the words a {@code |} separates. */
  private static boolean says(String text, String words) {
    for (String word : words.split("\\|", -1)) {
      if (text.contains(word)) {
        return true;
      }
    }
    return false;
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
    // The menus' levels and the missions' (the W8 gate's requirements audit, round 2, D2).
    List<String> roles = new ArrayList<>();
    for (LevelDef level : shippedLevels()) {
      String role = level.gravityRole();
      String word = WORDS.get(role);
      assertTrue(word != null, level.name() + ": a role from the list, not " + role);
      assertTrue(
          says(level.description().toLowerCase(Locale.ROOT), word),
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
        // A body with the game's sling bonus, or a body in orbit, which lends a ship passing
        // behind it its own speed (Månporten, the level of the mission Slungan).
        assertTrue(
            level.bodies().stream().anyMatch(b -> b.slingBonus() > 0 || b.orbit() != null),
            level.name() + ": a body to sling round");
      }
      if (!roles.contains(role)) {
        roles.add(role);
      }
    }
    assertEquals(WORDS.size(), roles.size(), "every role is used by some level: " + roles);
  }

  @Test
  @Krav("FX_R01.08")
  void everyLevelsDescriptionNamesNoRoleForItsGravityButTheOneItsFileGives() throws IOException {
    // The W8 gate's level review, N4 (docs/adr/0091): Vågskålen's file said sling and its
    // description "både hinder och resurs", and Fyrklövern's "ett skydd och en slunga". A reader
    // is told one role, the file's. The word for none, "ingen", is a common word, and not asked.
    // Since round 2 of the gate's requirements audit (D2), the missions' levels too.
    List<String> wrong = new ArrayList<>();
    for (LevelDef level : shippedLevels()) {
      String said = level.description().toLowerCase(Locale.ROOT);
      for (Map.Entry<String, String> role : WORDS.entrySet()) {
        if (!role.getKey().equals(level.gravityRole())
            && !role.getKey().equals("none")
            && says(said, role.getValue())) {
          wrong.add(level.name() + " is " + level.gravityRole() + " and says " + role.getValue());
        }
      }
    }
    assertEquals(List.of(), wrong);
  }

  /** The ends of a gate's line across its direction. */
  private static double[] ends(net.force2dev.fysix2.format.api.GateDef gate) {
    double a = Math.toRadians(gate.directionDegrees());
    double hx = -Math.sin(a) * gate.width() / 2;
    double hy = Math.cos(a) * gate.width() / 2;
    return new double[] {gate.x() - hx, gate.y() - hy, gate.x() + hx, gate.y() + hy};
  }

  @Test
  @Krav("FX_R09.11")
  void noGateOfARaceLevelReachesIntoABody() throws IOException {
    for (LevelDef level : levels()) {
      for (var gate : level.gates()) {
        double[] e = ends(gate);
        for (BodyDef body : level.bodies()) {
          if (body.orbit() != null) {
            continue;
          }
          // The closest point of the gate's line to the body's centre.
          double dx = e[2] - e[0];
          double dy = e[3] - e[1];
          double t =
              Math.max(
                  0,
                  Math.min(
                      1, ((body.x() - e[0]) * dx + (body.y() - e[1]) * dy) / (dx * dx + dy * dy)));
          double cx = e[0] + t * dx - body.x();
          double cy = e[1] + t * dy - body.y();
          assertTrue(
              Math.hypot(cx, cy) > body.radius(),
              level.name() + ": gate " + gate.id() + " reaches into " + body.id());
        }
      }
    }
  }

  @Test
  @Krav("FX_R09.11")
  void inTheCanalEveryGateInACurrentSpansItFromBankToBank() throws IOException {
    // A current no engine can beat must not let a racer pass a gate by along the bank, for it
    // could never come back to it (docs/waves/W5/banor.md, H1).
    LevelDef canal =
        levels().stream().filter(l -> l.name().equals("Kanalen")).findFirst().orElseThrow();
    int checked = 0;
    for (var gate : canal.gates()) {
      for (ZoneDef zone : canal.zones()) {
        double low = Double.MAX_VALUE;
        double high = -Double.MAX_VALUE;
        double left = Double.MAX_VALUE;
        double right = -Double.MAX_VALUE;
        for (var p : zone.points()) {
          low = Math.min(low, p.y());
          high = Math.max(high, p.y());
          left = Math.min(left, p.x());
          right = Math.max(right, p.x());
        }
        boolean across = gate.directionDegrees() == 0 || gate.directionDegrees() == 180;
        boolean inside = gate.x() > left && gate.x() < right && gate.y() > low && gate.y() < high;
        if (!inside || (zone.current().x() == 0 && zone.current().y() == 0) || !across) {
          continue;
        }
        double[] e = ends(gate);
        assertTrue(Math.min(e[1], e[3]) <= low + 1e-6, gate.id() + " reaches the lower bank");
        assertTrue(Math.max(e[1], e[3]) >= high - 1e-6, gate.id() + " reaches the upper bank");
        checked++;
      }
    }
    assertTrue(checked >= 3, "gates in currents: " + checked);
  }

  @Test
  @Krav("FX_R09.11")
  void inTheCanalEveryGateReachesFromWallToWall() throws IOException {
    // A gate that stops short of a bank, or lies where a lane passes under it, can be flown past
    // on a line a player naturally takes (docs/waves/W5/banor-runda-3.md, B8).
    LevelDef canal =
        levels().stream().filter(l -> l.name().equals("Kanalen")).findFirst().orElseThrow();
    for (var gate : canal.gates()) {
      double[] e = ends(gate);
      for (int end = 0; end < 2; end++) {
        double x = e[end * 2];
        double y = e[end * 2 + 1];
        double nearest = Double.MAX_VALUE;
        for (var wall : canal.walls()) {
          var points = wall.points();
          for (int i = 0; i < points.size(); i++) {
            var a = points.get(i);
            var b = points.get((i + 1) % points.size());
            nearest = Math.min(nearest, segment(x, y, a.x(), a.y(), b.x(), b.y()));
          }
        }
        assertTrue(nearest <= 1, gate.id() + " ends " + nearest + " e from the nearest wall");
      }
    }
  }

  /** The distance from a point to a segment. */
  private static double segment(double px, double py, double ax, double ay, double bx, double by) {
    double dx = bx - ax;
    double dy = by - ay;
    double t = Math.max(0, Math.min(1, ((px - ax) * dx + (py - ay) * dy) / (dx * dx + dy * dy)));
    return Math.hypot(ax + t * dx - px, ay + t * dy - py);
  }
}
