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
import net.force2dev.fysix2.format.api.PersonalitiesDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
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
 * to build/soak/rapport.md. The duels are W6's, flown by the old cannon-only bot as before, so that
 * their numbers compare with W6's and W7's; a second part plays what W8 brought with the game's own
 * named bots, every team mode on its levels and duels between the ship classes, with a line per
 * match in matcher-w8.jsonl (docs/adr/0092).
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
    List<String> w8Problems = new ArrayList<>();
    StringBuilder w8Lines = new StringBuilder();
    report.append(w8(w8Lines, w8Problems));
    Path out = Path.of(System.getProperty("fysix.soak.report", "build/soak/rapport.md"));
    Files.createDirectories(out.getParent());
    Files.writeString(out, report.toString(), StandardCharsets.UTF_8);
    Files.writeString(
        out.resolveSibling("matcher.jsonl"), perMatch.toString(), StandardCharsets.UTF_8);
    Files.writeString(
        out.resolveSibling("matcher-w8.jsonl"), w8Lines.toString(), StandardCharsets.UTF_8);
    assertEquals(List.of(), problems);
    assertEquals(List.of(), w8Problems);
    assertEquals(MATCHES, decided + draws);
    assertTrue(steps > 0);
  }

  /** The seeds of each team level, mode and size, and of each class pair and personality. */
  private static final int W8_SEEDS = Integer.getInteger("fysix.soak.w8seeds", 20);

  /** The W8 part plays side by side on this many threads; each match is its own. */
  private static final int W8_THREADS = Integer.getInteger("fysix.soak.threads", 4);

  /** A team match as the setup gives one by default: three minutes. */
  private static final double TEAM_SECONDS = 180;

  /**
   * Each team mode's limit of points as the setup gives it by default (docs/adr/0094, 0109): a copy
   * of client-core's {@code DuelSetup.GOALS} and {@code DEFAULT_GOAL}, which ai's tests cannot see.
   * client-core's {@code SoakLimitsTest} reads these lines and checks them against the setup.
   */
  static final Map<String, Integer> TEAM_LIMITS = new LinkedHashMap<>();

  static {
    TEAM_LIMITS.put(MatchSetup.BATTLE, 3);
    TEAM_LIMITS.put(MatchSetup.FLAG, 3);
    TEAM_LIMITS.put(MatchSetup.COLLECT, 20);
    TEAM_LIMITS.put(MatchSetup.BALL, 3);
    TEAM_LIMITS.put(MatchSetup.HOLD, 60);
  }

  /**
   * The team modes that are played a second time with one person's seating (docs/adr/0109): the two
   * whose tasks the bots share by personality.
   */
  private static final List<String> PERSON_MODES = List.of(MatchSetup.HOLD, MatchSetup.COLLECT);

  /** The sizes of the team matches: two against two, and four against four. */
  private static final List<Integer> TEAM_SIZES = List.of(4, 8);

  /**
   * What one W8 match came to: its line for matcher-w8.jsonl, and its row's numbers; for a team
   * match the team of its first place, the person's in one person's seating.
   */
  private record W8Match(
      String row, String line, TeamMatches.Played team, int side, List<Integer> duel) {}

  /**
   * The soak's part for W8 (docs/adr/0092): every team mode on each of its shipped levels, two
   * against two and four against four, with the game's own named bots in fighters as a team mode's
   * free places fly them, three minutes and to the mode's limit of points as the setup gives it
   * (docs/adr/0109); Håll zonen and Samlarkamp once more with one person's seating, a neutral bot
   * in the person's place; and duels between every pair of ship classes, both flown by the game's
   * bot of one named personality, for every named personality. Each match is checked as the duels
   * are, and has a line in matcher-w8.jsonl.
   */
  private static String w8(StringBuilder lines, List<String> problems) throws IOException {
    long start = System.nanoTime();
    List<java.util.concurrent.Callable<W8Match>> jobs = new ArrayList<>();
    List<PersonalitiesDef.Personality> named = GameBots.named();
    for (String path : TeamMatches.LEVELS) {
      LevelDef level = TeamMatches.level(path);
      for (String mode : level.modes()) {
        for (int ships : TEAM_SIZES) {
          for (long seed = 1; seed <= W8_SEEDS; seed++) {
            for (int order = 0; order < 2; order++) {
              long s = seed;
              int o = order;
              jobs.add(() -> teamMatch(level, mode, ships, s, o, named, false));
              if (PERSON_MODES.contains(mode)) {
                jobs.add(() -> teamMatch(level, mode, ships, s, o, named, true));
              }
            }
          }
        }
      }
    }
    List<LevelDef> duelLevels = new ArrayList<>();
    for (String path : DuelLevelsTest.DUEL_LEVELS) {
      duelLevels.add(DuelLevelsTest.level(path));
    }
    List<RuleSet> ruleSets =
        List.of(limited(BotWorlds.modern()), limited(DuelLevelsTest.classic()));
    List<String> classes = ClassBalanceTest.CLASSES;
    for (PersonalitiesDef.Personality who : named) {
      for (int a = 0; a < classes.size(); a++) {
        for (int b = a + 1; b < classes.size(); b++) {
          for (int k = 0; k < W8_SEEDS * 2; k++) {
            int ca = a;
            int cb = b;
            int slotA = k % 2;
            long seed = 9_000_000L + 10_000L * (ca * 4 + cb) + k;
            LevelDef level = duelLevels.get(k % duelLevels.size());
            RuleSet rules = ruleSets.get((k / duelLevels.size()) % 2);
            jobs.add(() -> classDuel(level, rules, classes, ca, cb, slotA, seed, who));
          }
        }
      }
    }
    java.util.concurrent.ExecutorService pool =
        java.util.concurrent.Executors.newFixedThreadPool(W8_THREADS);
    List<W8Match> done = new ArrayList<>();
    try {
      List<java.util.concurrent.Future<W8Match>> futures = pool.invokeAll(jobs);
      for (int i = 0; i < futures.size(); i++) {
        try {
          done.add(futures.get(i).get());
        } catch (java.util.concurrent.ExecutionException e) {
          problems.add("W8 match " + i + ": " + e.getCause());
        }
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IOException(e);
    } finally {
      pool.shutdown();
    }
    return w8Report(done, lines, problems, (System.nanoTime() - start) / 1e9);
  }

  private static W8Match teamMatch(
      LevelDef level,
      String mode,
      int ships,
      long seed,
      int order,
      List<PersonalitiesDef.Personality> named,
      boolean person) {
    int[] teams = new int[ships];
    List<PersonalitiesDef.Personality> who = new ArrayList<>();
    List<String> names = new ArrayList<>();
    // Not the game's seating, on purpose. In the game (client-core's DuelSetup.nameBots and
    // botNameOf, docs/adr/0096) a seat's bot is that seat's own named opponent, always the same
    // one, and the free places after the four seats take the data's team order without the seats'
    // names; so each named bot is always on the same side. Here the first place stands for a seat
    // that flies a bot, and its named bot turns with the seed, so that over the seeds every named
    // bot flies that place and plays on both sides of the team order's split, and the soak's
    // team-0 share says something about the order. The other places follow the game's rule: the
    // team order, skipping the first place's name (at most eight ships, so no name comes twice),
    // and the teams alternate by place. Nothing ties this copy to DuelSetup, which ai's tests
    // cannot see; client-core's TeamSeatsTest shows the game's own seating (gate architecture
    // review, round 3, N3).
    // With one person's seating (docs/adr/0109) the first place is the person's, flown by a neutral
    // bot that the other bots know no personality for, and the free places take the team order, as
    // DuelSetup seats one person (client-core's TeamSeatsTest).
    PersonalitiesDef.Personality first = person ? null : named.get((int) (seed % named.size()));
    List<String> free = new ArrayList<>(GameBots.personalities().teamOrder());
    if (first != null) {
      free.remove(first.name());
    }
    for (int i = 0; i < ships; i++) {
      teams[i] = (i + order) % 2;
      PersonalitiesDef.Personality p = i == 0 ? first : GameBots.named(free.get(i - 1));
      who.add(p);
      names.add("\"" + (p == null ? "person" : p.name()) + "\"");
    }
    String seating = person ? "person" : "soak";
    String where =
        level.name()
            + ", "
            + mode
            + ", "
            + ships
            + " ships, seed "
            + seed
            + ", order "
            + order
            + ", "
            + seating
            + " seating";
    TeamMatches.Played m;
    try {
      m =
          TeamMatches.playGame(
              level,
              mode,
              TEAM_SECONDS,
              TEAM_LIMITS.get(mode),
              seed,
              "medium",
              java.util.Collections.nCopies(ships, BotWorlds.fighter()),
              teams,
              who);
    } catch (RuntimeException e) {
      throw new IllegalStateException(where + ": " + e.getMessage(), e);
    }
    String line =
        String.format(
            Locale.ROOT,
            "{\"kind\":\"team\",\"seating\":\"%s\",\"level\":\"%s\",\"mode\":\"%s\","
                + "\"ships\":%d,\"limit\":%d,\"seed\":%d,\"order\":%d,\"bots\":%s,\"steps\":%d,"
                + "\"winner\":%d,"
                + "\"scores\":%s,\"atLimit\":%b,\"points\":%s,\"deaths\":%s,\"taken\":%d,"
                + "\"dropped\":%d,\"returned\":%d,\"bombs\":%d,\"mines\":%d,"
                + "\"afterburner\":%d,\"idleSpells\":%d,\"firstPoint\":%.1f,"
                + "\"longestWithoutPoint\":%.1f,\"inZone\":%.3f,\"closest\":%.1f}%n",
            seating,
            level.name(),
            mode,
            ships,
            TEAM_LIMITS.get(mode),
            seed,
            order,
            names,
            m.ticks(),
            m.winner(),
            m.scores(),
            m.atLimit(),
            json(m.pointsByKind()),
            json(m.deathsByCause()),
            m.taken(),
            m.dropped(),
            m.returned(),
            m.bombs(),
            m.mines(),
            m.bursts(),
            m.idleSpells(),
            m.firstPoint(),
            m.longestWithoutPoint(),
            m.inZone(),
            Double.isInfinite(m.closest()) ? -1 : m.closest());
    // The row's key ends with the side of the first place: the person's in one person's seating.
    return new W8Match(
        (person ? "person | " : "soak | ") + level.name() + " | " + mode + " | " + ships,
        line,
        m,
        order,
        null);
  }

  private static W8Match classDuel(
      LevelDef level,
      RuleSet rules,
      List<String> classes,
      int a,
      int b,
      int slotA,
      long seed,
      PersonalitiesDef.Personality who) {
    ShipDef shipA = ClassBalanceTest.ship(classes.get(a));
    ShipDef shipB = ClassBalanceTest.ship(classes.get(b));
    // The levels medium and hard take turns by pairs of duels, so that each meets both places.
    String difficulty = (seed / 2) % 2 == 0 ? "medium" : "hard";
    GameBots.Duel d =
        GameBots.duel(
            level,
            rules,
            slotA == 0 ? new ShipDef[] {shipA, shipB} : new ShipDef[] {shipB, shipA},
            new String[] {difficulty, difficulty},
            new PersonalitiesDef.Personality[] {who, who},
            seed);
    // A's result: 1 a win, 0 a loss, -1 a draw; whether on the clock; whether a ship crashed.
    int result = d.winner() < 0 ? -1 : d.winner() == slotA ? 1 : 0;
    int crashed = d.crashes().get(0) + d.crashes().get(1) > 0 ? 1 : 0;
    String line =
        String.format(
            Locale.ROOT,
            "{\"kind\":\"classes\",\"bot\":\"%s\",\"a\":\"%s\",\"b\":\"%s\","
                + "\"slotA\":%d,\"level\":\"%s\",\"rules\":\"%s\",\"difficulty\":\"%s\","
                + "\"seed\":%d,\"steps\":%d,\"winner\":%d,\"timeUp\":%b,\"crashes\":%s}%n",
            who.name(),
            classes.get(a),
            classes.get(b),
            slotA,
            level.name(),
            rules.id(),
            difficulty,
            seed,
            d.ticks(),
            d.winner(),
            d.timeUp(),
            d.crashes());
    return new W8Match(
        who.name() + " | " + classes.get(a) + " | " + classes.get(b),
        line,
        null,
        -1,
        List.of(result, d.timeUp() ? 1 : 0, crashed));
  }

  private static String json(Map<? extends Enum<?>, Integer> counts) {
    StringBuilder b = new StringBuilder("{");
    for (Map.Entry<? extends Enum<?>, Integer> e : counts.entrySet()) {
      b.append(b.length() > 1 ? "," : "")
          .append('"')
          .append(e.getKey().name().toLowerCase(Locale.ROOT))
          .append("\":")
          .append(e.getValue());
    }
    return b.append('}').toString();
  }

  /** The median of distances, to the whole e; "–" where ships of two teams never met in play. */
  private static String median(List<Double> values) {
    List<Double> sorted = new ArrayList<>(values);
    java.util.Collections.sort(sorted);
    int n = sorted.size();
    double m = n % 2 == 1 ? sorted.get(n / 2) : (sorted.get(n / 2 - 1) + sorted.get(n / 2)) / 2;
    return Double.isInfinite(m) ? "–" : String.format(Locale.ROOT, "%.0f", m);
  }

  private static String w8Report(
      List<W8Match> done, StringBuilder lines, List<String> problems, double seconds) {
    Map<String, List<W8Match>> teams = new LinkedHashMap<>();
    Map<String, List<List<Integer>>> duels = new LinkedHashMap<>();
    for (W8Match m : done) {
      lines.append(m.line());
      if (m.team() != null) {
        teams.computeIfAbsent(m.row(), r -> new ArrayList<>()).add(m);
      } else {
        duels.computeIfAbsent(m.row(), r -> new ArrayList<>()).add(m.duel());
      }
    }
    StringBuilder r = new StringBuilder("\n## W8: the team modes and the classes\n\n");
    int teamMatches = 0;
    for (List<W8Match> list : teams.values()) {
      teamMatches += list.size();
    }
    int duelCount = 0;
    for (List<List<Integer>> list : duels.values()) {
      duelCount += list.size();
    }
    r.append(
        String.format(
            Locale.ROOT,
            "%d team matches and %d class duels of the game's own named bots, %.0f s on %d"
                + " threads (docs/adr/0092). Team matches: every team mode on each of its levels,"
                + " %d seeds, each played with the teams in both orders, fighters, medium, %.0f s,"
                + " to the mode's limit of points as the setup gives it, %s (docs/adr/0109)."
                + " Seating \"soak\": the first place flies a named bot that turns with the seed, the"
                + " others the team order; \"person\": the first place is a person's, flown by a"
                + " neutral bot, the others the team order, as the game seats one person. The first"
                + " place's side is its team's share, a draw half: the person's side in the seating"
                + " \"person\". The nearest approach is the least distance between ships of the two"
                + " teams in a match, after the first second. A line per match in matcher-w8.jsonl."
                + " Problems: %d.%n%n",
            teamMatches,
            duelCount,
            seconds,
            W8_THREADS,
            W8_SEEDS,
            TEAM_SECONDS,
            TEAM_LIMITS,
            problems.size()));
    r.append(
        "| Seating | Level | Mode | Ships | Matches | Team 0's share | The first place's side |"
            + " Drawn | At the limit | With no point | Mean length (s) | Points a match | First"
            + " point (s) | Longest spell without a point (s) | Shot down a match | Wall or body a"
            + " match | Taken / dropped / returned a match | Bombs a match | Afterburner a match |"
            + " Idle spells a match | In a zone | Nearest approach, median (e) |\n");
    r.append(
        "|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|"
            + "---|\n");
    for (Map.Entry<String, List<W8Match>> e : teams.entrySet()) {
      List<W8Match> list = e.getValue();
      double n = list.size();
      double share = 0;
      double side = 0;
      List<Double> nearest = new ArrayList<>();
      int drawn = 0;
      int atLimit = 0;
      int none = 0;
      double length = 0;
      double points = 0;
      double first = 0;
      int firsts = 0;
      double gap = 0;
      double shot = 0;
      double crash = 0;
      double taken = 0;
      double dropped = 0;
      double returned = 0;
      double bombs = 0;
      double bursts = 0;
      double idle = 0;
      double zone = 0;
      for (W8Match w : list) {
        TeamMatches.Played m = w.team();
        share += m.winner() == 0 ? 1 : m.winner() < 0 ? 0.5 : 0;
        side += m.winner() == w.side() ? 1 : m.winner() < 0 ? 0.5 : 0;
        nearest.add(m.closest());
        drawn += m.winner() < 0 ? 1 : 0;
        atLimit += m.atLimit() ? 1 : 0;
        none += m.points() == 0 ? 1 : 0;
        length += m.ticks() / 120.0;
        points += m.points();
        if (m.firstPoint() >= 0) {
          first += m.firstPoint();
          firsts++;
        }
        gap += m.longestWithoutPoint();
        shot += m.deaths(SimEvent.DamageCause.SHOT);
        crash += m.deaths(SimEvent.DamageCause.WALL) + m.deaths(SimEvent.DamageCause.BODY);
        taken += m.taken();
        dropped += m.dropped();
        returned += m.returned();
        bombs += m.bombs();
        bursts += m.bursts();
        idle += m.idleSpells();
        zone += m.inZone();
      }
      r.append(
          String.format(
              Locale.ROOT,
              "| %s | %d | %.1f %% | %.1f %% | %d | %d | %d | %.0f | %.2f | %s | %.0f | %.2f |"
                  + " %.2f | %.1f / %.1f / %.1f | %.1f | %.1f | %.2f | %.2f | %s |%n",
              e.getKey(),
              list.size(),
              100 * share / n,
              100 * side / n,
              drawn,
              atLimit,
              none,
              length / n,
              points / n,
              firsts == 0 ? "–" : String.format(Locale.ROOT, "%.0f", first / firsts),
              gap / n,
              shot / n,
              crash / n,
              taken / n,
              dropped / n,
              returned / n,
              bombs / n,
              bursts / n,
              idle / n,
              zone / n,
              median(nearest)));
    }
    r.append(
        "\nClass duels: both sides one named personality; each pair on the five duel levels"
            + " under both rule sets, the start places and the levels medium and hard taking turns."
            + " A's share counts a draw half.\n\n");
    r.append(
        "| Personality | A | B | Duels | A's share | On the clock | With a wall or body death |\n");
    r.append("|---|---|---|---|---|---|---|\n");
    for (Map.Entry<String, List<List<Integer>>> e : duels.entrySet()) {
      double share = 0;
      int clock = 0;
      int crashes = 0;
      for (List<Integer> d : e.getValue()) {
        share += d.get(0) == 1 ? 1 : d.get(0) < 0 ? 0.5 : 0;
        clock += d.get(1);
        crashes += d.get(2);
      }
      r.append(
          String.format(
              Locale.ROOT,
              "| %s | %d | %.1f %% | %d | %d |%n",
              e.getKey(),
              e.getValue().size(),
              100 * share / e.getValue().size(),
              clock,
              crashes));
    }
    r.append("\nProblems in the W8 part:\n\n");
    for (String problem : problems) {
      r.append("- ").append(problem).append('\n');
    }
    if (problems.isEmpty()) {
      r.append("None.\n");
    }
    return r.toString();
  }
}
