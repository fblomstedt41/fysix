package net.force2dev.fysix2.ai;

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
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Duels between bots of every pair of levels, on every shipped duel level under both rule sets,
 * from both start places, with two seeds each: 40 matches a pair. They show that a harder bot beats
 * an easier one (FX_R12.04), and how often a bot dies of a planet or a wall (FX_R12.03). Too long
 * for every commit: it runs in {@code check}. The numbers go to build/bots/stege.md in this module.
 */
@Tag("slow")
class BotLadderTest {

  /** A match ends here at the latest; one that does is a draw. */
  private static final double TIME_LIMIT = 180;

  /** The seeds of each pairing on each level, rule set and start place. */
  private static final int SEEDS = 2;

  /**
   * The largest share of a level's matches in which one of its ships may die of a planet or a wall,
   * whoever pushed it there. The W3 bot came to about one in thirteen: 77 such deaths in the
   * thousand soak matches at the W4 gate (docs/waves/W4/telemetri.md). The bots of W6 should do
   * better than that, at every level.
   */
  static final double MOST_CRASHES = 0.075;

  /** What a pairing came to. */
  record Pairing(String a, String b, int matches, int winsA, int winsB, int draws, int timeUps) {}

  /** For each level: the matches it played in, and those in which a ship of it crashed. */
  private static final Map<String, int[]> CRASHES = new LinkedHashMap<>();

  private static final List<Pairing> PAIRINGS = new ArrayList<>();

  private static final StringBuilder CRASH_LIST = new StringBuilder();

  private static synchronized void play() throws IOException {
    if (!PAIRINGS.isEmpty()) {
      return;
    }
    List<LevelDef> levels = new ArrayList<>();
    for (String path : DuelLevelsTest.DUEL_LEVELS) {
      levels.add(DuelLevelsTest.level(path));
    }
    List<RuleSet> rules =
        List.of(
            SoakTest.limited(BotWorlds.modern(), TIME_LIMIT),
            SoakTest.limited(DuelLevelsTest.classic(), TIME_LIMIT));
    List<String> ids = BotWorlds.LEVELS;
    for (String id : ids) {
      CRASHES.put(id, new int[2]);
    }
    long seed = 0;
    for (int i = 0; i < ids.size(); i++) {
      for (int j = i; j < ids.size(); j++) {
        String a = ids.get(j);
        String b = ids.get(i);
        int winsA = 0;
        int winsB = 0;
        int draws = 0;
        int timeUps = 0;
        int matches = 0;
        for (LevelDef level : levels) {
          for (RuleSet rule : rules) {
            for (int slotA = 0; slotA < 2; slotA++) {
              for (int s = 0; s < SEEDS; s++) {
                seed++;
                String[] flies = slotA == 0 ? new String[] {a, b} : new String[] {b, a};
                Simulation sim = Simulations.create(DuelLevelsTest.setup(level, rule, 2));
                Bot[] bots = {
                  BotWorlds.bot(flies[0], seed * 2), BotWorlds.bot(flies[1], seed * 2 + 1)
                };
                SplittableRandom random = new SplittableRandom(seed);
                boolean[] crashed = new boolean[2];
                while (!sim.view().match().over()) {
                  List<PlayerInput> inputs = new ArrayList<>();
                  for (int k = 0; k < 2; k++) {
                    // A second of controls drawn from the match's own seed, as in the soak, so
                    // that no two matches play alike.
                    inputs.add(
                        sim.tick() < 120
                            ? new PlayerInput(
                                (float) random.nextDouble(-1, 1),
                                (float) random.nextDouble(),
                                random.nextBoolean() ? PlayerInput.BUTTON_FIRE : 0,
                                Float.NaN)
                            : bots[k].decide(sim.view(), k));
                  }
                  List<SimEvent> events = new ArrayList<>();
                  sim.step(new TickInput(sim.tick(), inputs, List.of()), events::add);
                  for (SimEvent event : events) {
                    if (event instanceof SimEvent.Destroyed d
                        && (d.cause() == SimEvent.DamageCause.BODY
                            || d.cause() == SimEvent.DamageCause.WALL)) {
                      crashed[d.slot()] = true;
                      CRASH_LIST.append(
                          String.format(
                              Locale.ROOT,
                              "- %s, %s, frö %d: %s, plats %d (%s), vid %.1f s%n",
                              level.name(),
                              rule.id(),
                              seed,
                              d.cause() == SimEvent.DamageCause.BODY ? "kropp" : "vägg",
                              d.slot(),
                              flies[d.slot()],
                              sim.tick() / 120.0));
                    }
                  }
                }
                matches++;
                int winner = sim.view().match().winner();
                timeUps += sim.tick() >= TIME_LIMIT * 120 ? 1 : 0;
                if (winner < 0) {
                  draws++;
                } else if (winner == slotA) {
                  winsA++;
                } else {
                  winsB++;
                }
                // A level that flies both ships counts the match once.
                for (String id : a.equals(b) ? new String[] {a} : new String[] {a, b}) {
                  CRASHES.get(id)[0]++;
                  boolean any = false;
                  for (int k = 0; k < 2; k++) {
                    any |= crashed[k] && flies[k].equals(id);
                  }
                  CRASHES.get(id)[1] += any ? 1 : 0;
                }
              }
            }
          }
        }
        PAIRINGS.add(new Pairing(a, b, matches, winsA, winsB, draws, timeUps));
      }
    }
    write();
  }

  private static void write() throws IOException {
    StringBuilder report = new StringBuilder("# Botarnas stege\n\n");
    report.append(
        "Varje par: fem duellbanor, två regeluppsättningar, båda startplatserna, två frön; "
            + "matchen slutar senast efter "
            + (int) TIME_LIMIT
            + " s, och då oavgjort.\n\n");
    report.append("| A | B | Matcher | A vann | B vann | Oavgjort | Slut på tid |\n");
    report.append("|---|---|---|---|---|---|---|\n");
    for (Pairing p : PAIRINGS) {
      report.append(
          String.format(
              Locale.ROOT,
              "| %s | %s | %d | %d | %d | %d | %d |%n",
              p.a(),
              p.b(),
              p.matches(),
              p.winsA(),
              p.winsB(),
              p.draws(),
              p.timeUps()));
    }
    report.append("\nMatcher där ett skepp av nivån dog mot en kropp eller vägg:\n\n");
    for (Map.Entry<String, int[]> entry : CRASHES.entrySet()) {
      int[] c = entry.getValue();
      report.append(
          String.format(
              Locale.ROOT,
              "- %s: %d av %d (%.1f %%)%n",
              entry.getKey(),
              c[1],
              c[0],
              100.0 * c[1] / c[0]));
    }
    report.append("\nVarje sådan död:\n\n").append(CRASH_LIST);
    Path out = Path.of("build", "bots", "stege.md");
    Files.createDirectories(out.getParent());
    Files.writeString(out, report.toString(), StandardCharsets.UTF_8);
  }

  private static Pairing pairing(String a, String b) {
    for (Pairing p : PAIRINGS) {
      if (p.a().equals(a) && p.b().equals(b)) {
        return p;
      }
    }
    throw new AssertionError("no pairing " + a + " against " + b);
  }

  @Test
  @Krav("FX_R12.04")
  void aHarderBotBeatsAnEasierOneInMoreThanHalfTheMatchesAtEachStep() throws IOException {
    play();
    for (String[] step : new String[][] {{"medium", "easy"}, {"hard", "medium"}}) {
      Pairing p = pairing(step[0], step[1]);
      assertTrue(
          2 * p.winsA() > p.matches(),
          step[0] + " won " + p.winsA() + " of " + p.matches() + " against " + step[1]);
    }
  }

  @Test
  @Krav("FX_R12.03")
  void botsOfEveryLevelDieOfPlanetsAndWallsInFewMatches() throws IOException {
    play();
    for (Map.Entry<String, int[]> entry : CRASHES.entrySet()) {
      int[] c = entry.getValue();
      assertTrue(
          c[1] <= MOST_CRASHES * c[0],
          entry.getKey() + ": a ship died of a planet or a wall in " + c[1] + " of " + c[0]);
    }
  }
}
