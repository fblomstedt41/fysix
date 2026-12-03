package net.force2dev.fysix2.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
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
import net.force2dev.fysix2.ai.api.Bots;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * The enemy types at the three difficulty levels (FX_R12.04, FX_R12.06), measured as W6's plan
 * asks: a harder enemy beats an easier one in more than half the matches at each step, and enemy
 * ships die of planets and walls in at most a stated share. Two measurements, written to
 * build/bots/fiender.md in this module:
 *
 * <ul>
 *   <li><b>Waves:</b> the shipped level for the mode, four duel bots at medium as the players, the
 *       computer's ships at each level, the same seeds for each. The enemies' score in a match is
 *       the players' lives they took and ten for each wave not beaten; the harder must score more
 *       than the easier in more than half of the seeds, at each step. Every enemy type flies here.
 *   <li><b>Duels:</b> the enemy types that fight with a gun alone, the drone and the fighter, flown
 *       as the duel bot flies them, against their own type at the next level, on the five duel
 *       levels under both rule sets, from both start places, with two seeds: 40 matches a step. The
 *       bomber and the minelayer fight with what does not duel; their ladder is the waves'.
 * </ul>
 *
 * Too long for every commit: it runs in {@code check}.
 */
@Tag("slow")
class EnemyLadderTest {

  /**
   * A waves match is stopped here at the latest. It is played under the shipped rule set, which has
   * no time limit, so a match still on here is neither won nor lost: it is counted apart, so that a
   * match that cannot end is seen (level review W6, N7). The level review's second round played
   * these matches on to this limit and saw the last end at 442 s; one still on here has locked, and
   * fails the test that every match ends (requirements review W6 round 2, N5).
   */
  private static final double WAVES_LIMIT = 3600;

  /** A duel ends here at the latest; one that does is a draw. */
  private static final double DUEL_LIMIT = 180;

  /** The players of the waves: four duel bots at the middle level, together. */
  private static final int PLAYERS = 4;

  /** The seeds of the waves at each enemy level. */
  private static final int WAVE_SEEDS = 8;

  /** The seeds of each step of the duels on each level, rule set and start place. */
  private static final int DUEL_SEEDS = 2;

  /**
   * The largest share of the computer's ships that came into play in the waves that may die of a
   * planet or a wall, whoever pushed them: one in forty. A match of the waves sends in some thirty
   * ships, so a share of matches would count nearly every match with one such death; the share of
   * ships is what can be held to a bound. The duels' bound, 7.5 % of matches of two ships, allows
   * up to about 3.75 % of ships; this one holds the enemies below that.
   */
  static final double MOST_SHIP_CRASHES = 0.025;

  /**
   * What the waves at one enemy level came to: the players won by beating the last wave, lost when
   * none of them was left, and the seeds of the matches still on at the limit.
   */
  record WavesRun(
      String level,
      List<Integer> scores,
      int beaten,
      int won,
      int lost,
      List<Integer> undecided,
      int ships,
      int crashes) {}

  /** What one step of the duels of an enemy type came to. */
  record Step(String type, String harder, String easier, int matches, int wins, int losses) {}

  private static final List<WavesRun> WAVES = new ArrayList<>();
  private static final List<Step> STEPS = new ArrayList<>();
  private static final Map<String, int[]> DUEL_CRASHES = new LinkedHashMap<>();
  private static final StringBuilder CRASH_LIST = new StringBuilder();

  private static synchronized void play() throws IOException {
    if (!WAVES.isEmpty()) {
      return;
    }
    playWaves();
    playDuels();
    write();
  }

  private static LevelDef breakwater() throws IOException {
    try (InputStream in =
        Files.newInputStream(Path.of("..", "assets", "levels", "vagbrytaren.json"))) {
      return Formats.readLevel(in, "levels/vagbrytaren.json");
    }
  }

  private static void playWaves() throws IOException {
    LevelDef level = breakwater();
    RuleSet rules = BotWorlds.modern();
    long limit = StrictMath.round(WAVES_LIMIT * 120);
    for (String difficulty : BotWorlds.LEVELS) {
      List<Integer> scores = new ArrayList<>();
      int beaten = 0;
      int won = 0;
      int lost = 0;
      List<Integer> undecided = new ArrayList<>();
      int ships = 0;
      int crashes = 0;
      for (int s = 0; s < WAVE_SEEDS; s++) {
        List<Pilot> pilots = new ArrayList<>();
        for (int k = 0; k < PLAYERS; k++) {
          pilots.add(new Pilot(BotWorlds.fighter(), 0, 3));
        }
        Simulation sim =
            Simulations.create(
                new MatchSetup(
                    level,
                    BotWorlds.tuning(),
                    rules,
                    BotWorlds.weapons(),
                    pilots,
                    0L,
                    MatchSetup.WAVES,
                    BotWorlds.enemyShips()));
        List<Bot> bots = new ArrayList<>();
        for (int k = 0; k < PLAYERS; k++) {
          bots.add(BotWorlds.bot("medium", s * 10L + k));
        }
        for (int slot = PLAYERS; slot < sim.view().shipCount(); slot++) {
          bots.add(BotWorlds.computer(level, difficulty, s * 1000L + slot));
        }
        SplittableRandom random = new SplittableRandom(s);
        int livesTaken = 0;
        while (!sim.view().match().over() && sim.tick() < limit) {
          List<PlayerInput> inputs = new ArrayList<>();
          for (int k = 0; k < sim.view().shipCount(); k++) {
            // The players' first second drawn from the seed, as in the soak.
            inputs.add(
                k < PLAYERS && sim.tick() < 120
                    ? new PlayerInput(
                        (float) random.nextDouble(-1, 1), (float) random.nextDouble(), 0, Float.NaN)
                    : bots.get(k).decide(sim.view(), k));
          }
          List<SimEvent> events = new ArrayList<>();
          sim.step(new TickInput(sim.tick(), inputs, List.of()), events::add);
          for (SimEvent event : events) {
            if (event instanceof SimEvent.WaveBegan w) {
              ships += w.ships();
            } else if (event instanceof SimEvent.Destroyed d && d.slot() < PLAYERS) {
              livesTaken++;
            } else if (event instanceof SimEvent.Destroyed d && crash(d)) {
              crashes++;
              CRASH_LIST.append(
                  String.format(
                      Locale.ROOT,
                      "- Vågor, %s, frö %d: %s, %s, vid %.1f s%n",
                      difficulty,
                      s,
                      sim.view().enemy(d.slot()).ship(),
                      d.cause(),
                      sim.tick() / 120.0));
            }
          }
        }
        int beatenHere = sim.view().waves().beaten();
        beaten += beatenHere;
        if (!sim.view().match().over()) {
          undecided.add(s);
        } else if (sim.view().match().winner() >= 0) {
          won++;
        } else {
          lost++;
        }
        scores.add(livesTaken + 10 * (sim.view().waves().waves() - beatenHere));
      }
      WAVES.add(new WavesRun(difficulty, scores, beaten, won, lost, undecided, ships, crashes));
    }
  }

  private static boolean crash(SimEvent.Destroyed d) {
    return d.cause() == SimEvent.DamageCause.BODY
        || d.cause() == SimEvent.DamageCause.WALL
        || d.cause() == SimEvent.DamageCause.STAR;
  }

  private static void playDuels() throws IOException {
    List<LevelDef> levels = new ArrayList<>();
    for (String path : DuelLevelsTest.DUEL_LEVELS) {
      levels.add(DuelLevelsTest.level(path));
    }
    List<RuleSet> rules =
        List.of(
            SoakTest.limited(BotWorlds.modern(), DUEL_LIMIT),
            SoakTest.limited(DuelLevelsTest.classic(), DUEL_LIMIT));
    List<String> ids = BotWorlds.LEVELS;
    long seed = 0;
    for (ShipDef type : BotWorlds.enemyShips()) {
      if (!List.of("enemy-drone", "enemy-fighter").contains(type.id())) {
        continue;
      }
      WeaponDef gun = BotWorlds.cannon();
      DUEL_CRASHES.put(type.id(), new int[2]);
      for (int i = 0; i + 1 < ids.size(); i++) {
        String easier = ids.get(i);
        String harder = ids.get(i + 1);
        int wins = 0;
        int losses = 0;
        int matches = 0;
        for (LevelDef level : levels) {
          for (RuleSet rule : rules) {
            for (int slotHarder = 0; slotHarder < 2; slotHarder++) {
              for (int s = 0; s < DUEL_SEEDS; s++) {
                seed++;
                String[] flies =
                    slotHarder == 0 ? new String[] {harder, easier} : new String[] {easier, harder};
                List<Pilot> pilots =
                    List.of(new Pilot(type, 0, rule.lives()), new Pilot(type, 1, rule.lives()));
                Simulation sim =
                    Simulations.create(
                        new MatchSetup(
                            level, BotWorlds.tuning(), rule, BotWorlds.weapons(), pilots, 0L));
                Bot[] bots = {
                  Bots.duel(BotWorlds.bots(), flies[0], type, gun, seed * 2),
                  Bots.duel(BotWorlds.bots(), flies[1], type, gun, seed * 2 + 1)
                };
                SplittableRandom random = new SplittableRandom(seed);
                boolean crashed = false;
                while (!sim.view().match().over()) {
                  List<PlayerInput> inputs = new ArrayList<>();
                  for (int k = 0; k < 2; k++) {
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
                    if (event instanceof SimEvent.Destroyed d && crash(d)) {
                      crashed = true;
                      CRASH_LIST.append(
                          String.format(
                              Locale.ROOT,
                              "- Duell, %s, %s, %s, frö %d: %s, plats %d (%s), vid %.1f s%n",
                              type.id(),
                              level.name(),
                              rule.id(),
                              seed,
                              d.cause(),
                              d.slot(),
                              flies[d.slot()],
                              sim.tick() / 120.0));
                    }
                  }
                }
                matches++;
                int winner = sim.view().match().winner();
                wins += winner == slotHarder ? 1 : 0;
                losses += winner >= 0 && winner != slotHarder ? 1 : 0;
                DUEL_CRASHES.get(type.id())[0]++;
                DUEL_CRASHES.get(type.id())[1] += crashed ? 1 : 0;
              }
            }
          }
        }
        STEPS.add(new Step(type.id(), harder, easier, matches, wins, losses));
      }
    }
  }

  private static void write() throws IOException {
    StringBuilder report = new StringBuilder("# Fiendernas stege\n\n## Vågor\n\n");
    report.append(
        "Vågbrytaren, fyra duellbotar på medel som spelare med tre liv var, "
            + WAVE_SEEDS
            + " frön per nivå, högst "
            + (int) WAVES_LIMIT
            + " s, under Modern utan tidsgräns. Fiendernas poäng: tagna liv och tio för varje våg"
            + " som inte slogs. Spelarna vann när sista vågen slogs och förlorade när ingen av dem"
            + " var kvar; en match som pågick vid gränsen är oavgjord, med fröet.\n\n");
    report.append(
        "| Fiender | Poäng per frö | Slagna vågor | Spelarna vann | Spelarna förlorade |"
            + " Oavgjorda vid gränsen (frön) | Skepp in | Döda mot kropp eller vägg |\n");
    report.append("|---|---|---|---|---|---|---|---|\n");
    for (WavesRun run : WAVES) {
      report.append(
          String.format(
              Locale.ROOT,
              "| %s | %s | %d | %d | %d | %d %s | %d | %d (%.1f %%) |%n",
              run.level(),
              run.scores(),
              run.beaten(),
              run.won(),
              run.lost(),
              run.undecided().size(),
              run.undecided(),
              run.ships(),
              run.crashes(),
              100.0 * run.crashes() / StrictMath.max(1, run.ships())));
    }
    report.append(
        "\n## Dueller\n\n| Typ | Svårare | Lättare | Matcher | Svårare vann | Lättare vann |\n");
    report.append("|---|---|---|---|---|---|\n");
    for (Step step : STEPS) {
      report.append(
          String.format(
              Locale.ROOT,
              "| %s | %s | %s | %d | %d | %d |%n",
              step.type(),
              step.harder(),
              step.easier(),
              step.matches(),
              step.wins(),
              step.losses()));
    }
    report.append("\nDueller där ett skepp dog mot en kropp eller vägg:\n\n");
    for (Map.Entry<String, int[]> entry : DUEL_CRASHES.entrySet()) {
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
    Path out = Path.of("build", "bots", "fiender.md");
    Files.createDirectories(out.getParent());
    Files.writeString(out, report.toString(), StandardCharsets.UTF_8);
  }

  @Test
  @Krav("FX_R09.01.04")
  void everyMatchOfTheWavesEndsWonOrLostWellBeforeTheLimit() throws IOException {
    play();
    for (WavesRun run : WAVES) {
      assertTrue(
          run.undecided().isEmpty(),
          run.level()
              + " enemies: still on at "
              + (int) WAVES_LIMIT
              + " s with the seeds "
              + run.undecided());
      assertEquals(WAVE_SEEDS, run.won() + run.lost(), run.level() + ": won and lost");
    }
  }

  @Test
  @Krav({"FX_R12.04", "FX_R12.06", "FX_R09.01.04"})
  void harderEnemiesTakeMoreFromThePlayersOfTheWavesThanEasierOnesAtEachStep() throws IOException {
    play();
    for (int step = 0; step + 1 < WAVES.size(); step++) {
      WavesRun easier = WAVES.get(step);
      WavesRun harder = WAVES.get(step + 1);
      int more = 0;
      for (int s = 0; s < WAVE_SEEDS; s++) {
        more += harder.scores().get(s) > easier.scores().get(s) ? 1 : 0;
      }
      assertTrue(
          more * 2 > WAVE_SEEDS,
          harder.level() + " over " + easier.level() + ": more in " + more + " of " + WAVE_SEEDS);
    }
  }

  @Test
  @Krav({"FX_R12.04", "FX_R12.06"})
  void aHarderDroneOrFighterBeatsAnEasierOneInMoreThanHalfTheDuelsAtEachStep() throws IOException {
    play();
    for (Step step : STEPS) {
      assertTrue(
          step.wins() * 2 > step.matches(),
          step.type()
              + ": "
              + step.harder()
              + " won "
              + step.wins()
              + " of "
              + step.matches()
              + " against "
              + step.easier());
    }
  }

  @Test
  @Krav({"FX_R12.03", "FX_R12.06"})
  void enemyShipsDieOfPlanetsAndWallsInAtMostTheStatedShare() throws IOException {
    play();
    for (WavesRun run : WAVES) {
      assertTrue(
          run.crashes() <= MOST_SHIP_CRASHES * run.ships(),
          run.level() + ": " + run.crashes() + " of " + run.ships() + " ships in the waves");
    }
    for (Map.Entry<String, int[]> entry : DUEL_CRASHES.entrySet()) {
      int[] c = entry.getValue();
      assertTrue(
          c[1] <= BotLadderTest.MOST_CRASHES * c[0],
          entry.getKey() + ": " + c[1] + " of " + c[0] + " duels");
    }
  }
}
