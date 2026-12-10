package net.force2dev.fysix2.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.SplittableRandom;
import net.force2dev.fysix2.ai.api.Bot;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * A long run of bot matches on the shipped duel levels, looking for states the game cannot get out
 * of (`./gradlew soak`). Every match begins with a second of controls drawn from its own seed, so
 * that no two play alike, and has a time limit, so that every match ends. After every step: every
 * number is a number, no ship in play is inside a wall, and the step did not fail. The report goes
 * to build/soak/rapport.md.
 */
@Tag("soak")
class SoakTest {

  private static final int MATCHES = Integer.getInteger("fysix.soak.matches", 1000);
  private static final double TIME_LIMIT = 180;

  /** A rule set with the soak's time limit. */
  private static RuleSet limited(RuleSet r) {
    return limited(r, TIME_LIMIT);
  }

  /** A rule set with a time limit, so that every match ends. */
  static RuleSet limited(RuleSet r, double limit) {
    return new RuleSet(
        r.formatVersion(),
        r.id(),
        r.name(),
        r.standardFor(),
        r.lives(),
        limit,
        r.weapons(),
        r.damageFactor(),
        r.gravityFactor(),
        r.fuel(),
        r.deadlyWalls(),
        r.slingBonus(),
        r.softCap(),
        r.predictedPath(),
        r.autoZoom(),
        r.gameSpeed(),
        r.selfHit(),
        r.friendlyFire());
  }

  /** Tells whether a place lies inside a wall, by the even-odd rule. */
  static boolean insideWall(List<WallDef> walls, double px, double py) {
    for (WallDef wall : walls) {
      boolean in = false;
      List<Point> polygon = wall.points();
      for (int i = 0, j = polygon.size() - 1; i < polygon.size(); j = i++) {
        Point a = polygon.get(i);
        Point b = polygon.get(j);
        if ((a.y() > py) != (b.y() > py)
            && px < (b.x() - a.x()) * (py - a.y()) / (b.y() - a.y()) + a.x()) {
          in = !in;
        }
      }
      if (in) {
        return true;
      }
    }
    return false;
  }

  @Test
  void aThousandBotMatchesEndWithoutAStuckOrBrokenState() throws IOException {
    List<LevelDef> levels = new ArrayList<>();
    for (String path : DuelLevelsTest.DUEL_LEVELS) {
      levels.add(DuelLevelsTest.level(path));
    }
    List<RuleSet> ruleSets =
        List.of(limited(BotWorlds.modern()), limited(DuelLevelsTest.classic()));
    Map<String, int[]> perKind = new LinkedHashMap<>();
    Map<String, Integer> causes = new LinkedHashMap<>();
    int[][] winsBySlot = new int[5][4];
    // Matches with a ship destroyed by a body or a wall, and all matches, by number of players.
    int[] crashMatches = new int[5];
    int[] matchesBy = new int[5];
    StringBuilder perMatch = new StringBuilder();
    int decided = 0;
    int draws = 0;
    int timedOut = 0;
    long steps = 0;
    List<String> problems = new ArrayList<>();
    for (int n = 0; n < MATCHES; n++) {
      LevelDef level = levels.get(n % levels.size());
      RuleSet rules = ruleSets.get((n / levels.size()) % 2);
      int players = 2 + (n / (levels.size() * 2)) % 3;
      Simulation sim = Simulations.create(DuelLevelsTest.setup(level, rules, players));
      List<Bot> bots = new ArrayList<>();
      for (int i = 0; i < players; i++) {
        // Each slot's difficulty turns with the repeats of the match's level, rules and players,
        // one step up from the slot before on even repeats and one down on odd ones: in six
        // repeats a duel meets every ordered pair of levels once, so that a start place's wins
        // are not a difficulty's (docs/adr/0063).
        int repeat = n / (levels.size() * ruleSets.size() * 3);
        int step = repeat % 2 == 0 ? 1 : 2;
        bots.add(BotWorlds.bot(BotWorlds.LEVELS.get((repeat / 2 + i * step) % 3), n * 4L + i));
      }
      SplittableRandom random = new SplittableRandom(n);
      List<SimEvent> events = new ArrayList<>();
      String where = level.name() + ", " + rules.id() + ", " + players + " spelare, frö " + n;
      try {
        while (!sim.view().match().over()) {
          List<PlayerInput> inputs = new ArrayList<>();
          for (int i = 0; i < players; i++) {
            inputs.add(
                sim.tick() < 120
                    ? new PlayerInput(
                        (float) random.nextDouble(-1, 1),
                        (float) random.nextDouble(),
                        random.nextBoolean() ? PlayerInput.BUTTON_FIRE : 0,
                        Float.NaN)
                    : bots.get(i).decide(sim.view(), i));
          }
          sim.step(new TickInput(sim.tick(), inputs, List.of()), events::add);
          for (int i = 0; i < players; i++) {
            ShipState ship = sim.view().ship(i);
            if (!Double.isFinite(ship.x() + ship.y() + ship.velocityX() + ship.velocityY())) {
              throw new IllegalStateException("ship " + i + " is not at a number: " + ship);
            }
            if (!sim.view().status(i).destroyed()
                && insideWall(level.walls(), ship.x(), ship.y())) {
              throw new IllegalStateException(
                  "ship " + i + " is inside a wall at step " + sim.tick() + ": " + ship);
            }
          }
          if (sim.tick() > TIME_LIMIT * 120 + 10) {
            throw new IllegalStateException("the match did not end at its time limit");
          }
        }
      } catch (RuntimeException e) {
        problems.add(where + ": " + e.getMessage());
        continue;
      }
      steps += sim.tick();
      int winner = sim.view().match().winner();
      boolean timeUp = sim.tick() >= TIME_LIMIT * 120;
      timedOut += timeUp ? 1 : 0;
      if (winner >= 0) {
        decided++;
        winsBySlot[players][winner]++;
      } else {
        draws++;
      }
      int shotDown = 0;
      int rammed = 0;
      int own = 0;
      int crashes = 0;
      String kind = level.name() + " / " + rules.name() + " / " + players;
      int[] row = perKind.computeIfAbsent(kind, k -> new int[4]);
      row[0]++;
      row[1] += winner >= 0 ? 1 : 0;
      row[2] += timeUp ? 1 : 0;
      row[3] += (int) sim.tick();
      for (SimEvent event : events) {
        if (event instanceof SimEvent.Destroyed destroyed) {
          crashes +=
              destroyed.cause() == SimEvent.DamageCause.BODY
                      || destroyed.cause() == SimEvent.DamageCause.WALL
                  ? 1
                  : 0;
          String cause;
          if (destroyed.by() >= 0 && destroyed.by() != destroyed.slot()) {
            boolean ram = destroyed.cause() == SimEvent.DamageCause.SHIP;
            cause = ram ? "nedkörd av annan (krock)" : "nedskjuten av annan";
            shotDown += ram ? 0 : 1;
            rammed += ram ? 1 : 0;
          } else {
            cause = destroyed.cause().name().toLowerCase(Locale.ROOT) + " (egen)";
            own++;
          }
          causes.merge(cause, 1, Integer::sum);
        }
      }
      matchesBy[players]++;
      crashMatches[players] += crashes > 0 ? 1 : 0;
      perMatch.append(
          String.format(
              Locale.ROOT,
              "{\"match\":%d,\"level\":\"%s\",\"rules\":\"%s\",\"players\":%d,\"steps\":%d,"
                  + "\"winner\":%d,\"timeUp\":%b,\"shotDown\":%d,\"rammed\":%d,\"own\":%d,"
                  + "\"crashes\":%d}%n",
              n,
              level.name(),
              rules.id(),
              players,
              sim.tick(),
              winner,
              timeUp,
              shotDown,
              rammed,
              own,
              crashes));
    }
    StringBuilder report = new StringBuilder();
    report.append("# Långkörning av botmatcher\n\n");
    report.append(
        String.format(
            Locale.ROOT,
            "%d matcher, %d steg (%.1f timmar speltid). Avgjorda %d, oavgjorda %d, slut på tid %d."
                + " Problem: %d.%n%n",
            MATCHES,
            steps,
            steps / 120.0 / 3600,
            decided,
            draws,
            timedOut,
            problems.size()));
    report.append(
        "| Bana / regler / spelare | Matcher | Avgjorda | Slut på tid | Medellängd (s) |\n");
    report.append("|---|---|---|---|---|\n");
    for (Map.Entry<String, int[]> entry : perKind.entrySet()) {
      int[] row = entry.getValue();
      report.append(
          String.format(
              Locale.ROOT,
              "| %s | %d | %d | %d | %.0f |%n",
              entry.getKey(),
              row[0],
              row[1],
              row[2],
              row[3] / 120.0 / row[0]));
    }
    report.append("\nVinster per startplats, efter antal spelare:\n\n");
    for (int players = 2; players <= 4; players++) {
      report.append("- ").append(players).append(" spelare: ");
      for (int i = 0; i < players; i++) {
        report.append(i == 0 ? "" : ", ").append(i).append(": ").append(winsBySlot[players][i]);
      }
      report.append('\n');
    }
    report.append(
        "\nMatcher där ett skepp förstördes av en kropp eller en vägg, vem som än knuffade dit det,"
            + " efter antal spelare:\n\n");
    for (int players = 2; players <= 4; players++) {
      report.append(
          String.format(
              Locale.ROOT,
              "- %d spelare: %d av %d (%.1f %%)%n",
              players,
              crashMatches[players],
              matchesBy[players],
              100.0 * crashMatches[players] / StrictMath.max(1, matchesBy[players])));
    }
    report.append("\nEn rad per match står i matcher.jsonl bredvid rapporten.\n");
    report.append("\n\nFörstörda skepp efter orsak:\n\n");
    for (Map.Entry<String, Integer> entry : causes.entrySet()) {
      report.append("- ").append(entry.getKey()).append(": ").append(entry.getValue()).append('\n');
    }
    report.append("\nProblem:\n\n");
    for (String problem : problems) {
      report.append("- ").append(problem).append('\n');
    }
    if (problems.isEmpty()) {
      report.append("Inga.\n");
    }
    Path out = Path.of(System.getProperty("fysix.soak.report", "build/soak/rapport.md"));
    Files.createDirectories(out.getParent());
    Files.writeString(out, report.toString(), StandardCharsets.UTF_8);
    Files.writeString(
        out.resolveSibling("matcher.jsonl"), perMatch.toString(), StandardCharsets.UTF_8);
    assertEquals(List.of(), problems);
    assertEquals(MATCHES, decided + draws);
    assertTrue(steps > 0);
  }
}
