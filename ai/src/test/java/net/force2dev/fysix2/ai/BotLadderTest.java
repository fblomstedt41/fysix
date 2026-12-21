package net.force2dev.fysix2.ai;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.PersonalitiesDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Duels of the bots the game fields ({@link GameBots}: the named opponents, flying the fighter with
 * all its kit), each named personality on both sides, one step of difficulty apart: medium against
 * easy and hard against medium, on every shipped duel level under both rule sets, from both start
 * places, with two seeds each: 40 duels a step. They show that a harder bot beats an easier one
 * whatever its personality (FX_R12.04), and how often a bot of each level and personality dies of a
 * planet or a wall (FX_R12.03): easy and hard fly 40 duels each, medium 80. The personalities are
 * played side by side. Too long for every commit: it runs in {@code check}. The numbers go to
 * build/bots/stege.md in this module.
 */
@Tag("slow")
class BotLadderTest {

  /** A match ends here at the latest; one that does is a draw. */
  private static final double TIME_LIMIT = 180;

  /** The seeds of each step on each level, rule set and start place. */
  private static final int SEEDS = 2;

  /**
   * The largest share of a level's duels in which one of its ships may die of a planet or a wall,
   * whoever pushed it there. The W3 bot came to about one in thirteen: 77 such deaths in the
   * thousand soak matches at the W4 gate (docs/waves/W4/telemetri.md). The bots of W6 should do
   * better than that, at every level, and so should every personality the game fields
   * (docs/adr/0092).
   */
  static final double MOST_CRASHES = 0.075;

  /** The steps of the ladder: the harder level first. */
  private static final List<String[]> STEPS =
      List.of(new String[] {"medium", "easy"}, new String[] {"hard", "medium"});

  /** What a step came to for one personality; A is the harder. */
  record Step(
      String who, String a, String b, int matches, int winsA, int winsB, int draws, int timeUps) {}

  /**
   * For one personality and level: the duels it flew in, and those in which a ship of it crashed.
   */
  record Crashes(String who, String level, int matches, int crashed) {}

  /** What one personality's ladder came to. */
  record Ladder(List<Step> steps, List<Crashes> crashes) {}

  private static List<Ladder> ladders;

  private static synchronized List<Ladder> play() throws IOException {
    if (ladders != null) {
      return ladders;
    }
    long start = System.nanoTime();
    List<PersonalitiesDef.Personality> named = GameBots.named();
    ladders =
        IntStream.range(0, named.size()).parallel().mapToObj(p -> ladder(named.get(p))).toList();
    write(ladders, (System.nanoTime() - start) / 1e9);
    return ladders;
  }

  /** One personality's ladder: each step's duels, and the crashes of each level. */
  static Ladder ladder(PersonalitiesDef.Personality who) {
    List<LevelDef> levels = new ArrayList<>();
    try {
      for (String path : DuelLevelsTest.DUEL_LEVELS) {
        levels.add(DuelLevelsTest.level(path));
      }
      List<RuleSet> rules =
          List.of(
              SoakTest.limited(BotWorlds.modern(), TIME_LIMIT),
              SoakTest.limited(DuelLevelsTest.classic(), TIME_LIMIT));
      ShipDef fighter = BotWorlds.fighter();
      PersonalitiesDef.Personality[] both = {who, who};
      int[][] crashes = new int[BotWorlds.LEVELS.size()][2];
      List<Step> steps = new ArrayList<>();
      long seed = 0;
      for (String[] step : STEPS) {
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
                String[] flies =
                    slotA == 0 ? new String[] {step[0], step[1]} : new String[] {step[1], step[0]};
                GameBots.Duel duel =
                    GameBots.duel(level, rule, new ShipDef[] {fighter, fighter}, flies, both, seed);
                matches++;
                timeUps += duel.timeUp() ? 1 : 0;
                if (duel.winner() < 0) {
                  draws++;
                } else if (duel.winner() == slotA) {
                  winsA++;
                } else {
                  winsB++;
                }
                for (int k = 0; k < 2; k++) {
                  int[] c = crashes[BotWorlds.LEVELS.indexOf(flies[k])];
                  c[0]++;
                  c[1] += duel.crashes().get(k) > 0 ? 1 : 0;
                }
              }
            }
          }
        }
        steps.add(new Step(who.name(), step[0], step[1], matches, winsA, winsB, draws, timeUps));
      }
      List<Crashes> byLevel = new ArrayList<>();
      for (int l = 0; l < BotWorlds.LEVELS.size(); l++) {
        byLevel.add(new Crashes(who.name(), BotWorlds.LEVELS.get(l), crashes[l][0], crashes[l][1]));
      }
      return new Ladder(steps, byLevel);
    } catch (IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
  }

  private static void write(List<Ladder> ladders, double seconds) throws IOException {
    StringBuilder report = new StringBuilder("# The bots' ladder\n\n");
    report.append(
        String.format(
            Locale.ROOT,
            "The game's bots, each named personality on both sides, in fighters with all their kit;"
                + " each step: the five duel levels, both rule sets, both start places, two seeds;"
                + " a duel ends after %d s at the latest, and is then drawn. %.0f s.%n%n",
            (int) TIME_LIMIT,
            seconds));
    report.append("| Personality | A | B | Duels | A won | B won | Drawn | On the clock |\n");
    report.append("|---|---|---|---|---|---|---|---|\n");
    for (Ladder ladder : ladders) {
      for (Step p : ladder.steps()) {
        report.append(
            String.format(
                Locale.ROOT,
                "| %s | %s | %s | %d | %d | %d | %d | %d |%n",
                p.who(),
                p.a(),
                p.b(),
                p.matches(),
                p.winsA(),
                p.winsB(),
                p.draws(),
                p.timeUps()));
      }
    }
    report.append(
        "\nDuels in which a ship of the level died of a planet or a wall, whoever pushed it:\n\n");
    report.append("| Personality | Easy | Medium | Hard |\n|---|---|---|---|\n");
    for (Ladder ladder : ladders) {
      report.append("| ").append(ladder.crashes().get(0).who());
      for (Crashes c : ladder.crashes()) {
        report.append(
            String.format(
                Locale.ROOT,
                " | %d of %d (%.1f %%)",
                c.crashed(),
                c.matches(),
                100.0 * c.crashed() / c.matches()));
      }
      report.append(" |\n");
    }
    Path out = Path.of("build", "bots", "stege.md");
    Files.createDirectories(out.getParent());
    Files.writeString(out, report.toString(), StandardCharsets.UTF_8);
  }

  @Test
  @Krav("FX_R12.04")
  void aHarderBotBeatsAnEasierOneInMoreThanHalfTheDuelsAtEachStepWhateverItsPersonality()
      throws IOException {
    StringBuilder failed = new StringBuilder();
    for (Ladder ladder : play()) {
      for (Step p : ladder.steps()) {
        if (2 * p.winsA() <= p.matches()) {
          failed.append(p).append('\n');
        }
      }
    }
    assertTrue(failed.isEmpty(), "a harder bot won no more than half:\n" + failed);
  }

  @Test
  @Krav("FX_R12.03")
  void botsOfEveryLevelAndPersonalityDieOfPlanetsAndWallsInFewDuels() throws IOException {
    StringBuilder failed = new StringBuilder();
    for (Ladder ladder : play()) {
      for (Crashes c : ladder.crashes()) {
        if (c.crashed() > MOST_CRASHES * c.matches()) {
          failed.append(c).append('\n');
        }
      }
    }
    assertTrue(failed.isEmpty(), "a ship died of a planet or a wall too often:\n" + failed);
  }
}
