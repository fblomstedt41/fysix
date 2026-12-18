package net.force2dev.fysix2.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;
import java.util.stream.IntStream;
import net.force2dev.fysix2.ai.internal.DuelBot;
import net.force2dev.fysix2.ai.internal.Personalities;
import net.force2dev.fysix2.ai.internal.RivalBot;
import net.force2dev.fysix2.format.api.BotsDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.PersonalitiesDef;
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
 * A measured series of bot duels with seeds (FX_R12.05, docs/adr/0119): the game's bots, named
 * opponents in fighters with all their kit, each difficulty level against itself, on the shipped
 * duel levels Tvillingarna and Månringen under the modern rules, whose planets give a sling bonus,
 * from both start places with four seeds each. It counts, for each level, the slings it chose and
 * the slings round a body the simulation recognised while it flew them, the curved aims it searched
 * and found, the shots it fired along such an aim and their hits, and the hits with a shot that
 * gravity turned by at least the game's 30° (the aerobatics {@code CURVED_SHOT}), with the slings
 * flown by chance. Too long for every commit: it runs in {@code check}. The numbers go to
 * build/bots/slungor.md in this module.
 */
@Tag("slow")
class BotTricksSeriesTest {

  /** A duel ends here at the latest. */
  private static final double TIME_LIMIT = 180;

  /** The seeds of each level on each map and start place. */
  private static final int SEEDS = 4;

  /** The shipped duel levels with planets that give a sling bonus. */
  static final List<String> MAPS = List.of("levels/tvillingarna.json", "levels/manringen.json");

  /** What one difficulty level came to on one map, both its ships of every duel counted. */
  record Count(
      String level,
      String map,
      int ships,
      int slingsChosen,
      int slingStunts,
      int slingBonuses,
      int chanceStunts,
      int chanceBonuses,
      int curveSearches,
      int curvedAims,
      int bentFired,
      int bentHits,
      int curvedHits,
      int hits,
      int crashedDuels,
      int duels) {}

  private static List<Count> counts;

  private static synchronized List<Count> play() throws IOException {
    if (counts != null) {
      return counts;
    }
    long start = System.nanoTime();
    List<String[]> runs = new ArrayList<>();
    for (String map : MAPS) {
      for (String level : BotWorlds.LEVELS) {
        runs.add(new String[] {level, map});
      }
    }
    counts =
        IntStream.range(0, runs.size())
            .parallel()
            .mapToObj(i -> series(runs.get(i)[0], runs.get(i)[1]))
            .toList();
    write(counts, (System.nanoTime() - start) / 1e9);
    return counts;
  }

  /** A level against itself on a map: both start places, the seeds, every ship counted. */
  static Count series(String botLevel, String map) {
    LevelDef level;
    try {
      level = DuelLevelsTest.level(map);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    RuleSet rules = SoakTest.limited(BotWorlds.modern(), TIME_LIMIT);
    ShipDef fighter = BotWorlds.fighter();
    List<WeaponDef> weapons = GameBots.weapons();
    BotsDef bots = BotWorlds.bots();
    PersonalitiesDef data = GameBots.personalities();
    // slings chosen; stunts and bonuses while slinging, and otherwise; curved hits; crashed duels;
    // hits with a shot
    int[] c = new int[8];
    int searches = 0;
    int bentFired = 0;
    int bentHits = 0;
    int found = 0;
    int duels = 0;
    long seed = 0;
    for (int start = 0; start < 2; start++) {
      for (int s = 0; s < SEEDS; s++) {
        seed++;
        List<Pilot> pilots = new ArrayList<>();
        for (int k = 0; k < 2; k++) {
          pilots.add(GameBots.pilot(fighter, k, rules.lives()));
        }
        Simulation sim =
            Simulations.create(
                new MatchSetup(level, BotWorlds.tuning(), rules, weapons, pilots, 0L));
        DuelBot[] duel = new DuelBot[2];
        RivalBot[] two = new RivalBot[2];
        for (int k = 0; k < 2; k++) {
          // The named opponents in turn, by the seed; from the other start place each flies the
          // other's ship.
          PersonalitiesDef.Personality who =
              data.bots().get((int) ((seed * 2 + (k ^ start)) % data.bots().size()));
          duel[k] =
              new DuelBot(
                  Personalities.behaviour(bots.behaviour(), data.effects(), who),
                  Personalities.level(bots.level(botLevel), data.effects(), who),
                  fighter,
                  weapons,
                  seed * 2 + (k ^ start));
          two[k] = new RivalBot(who, data.keepAway(who), duel[k]);
        }
        SplittableRandom random = new SplittableRandom(seed);
        boolean[] crashed = new boolean[2];
        boolean[] slinging = new boolean[2];
        BentShots bent = new BentShots(duel);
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
                    : two[k].decide(sim.view(), k));
            slinging[k] = duel[k].doing() == DuelBot.Doing.SLING;
          }
          bent.beforeStep(sim.view());
          sim.step(
              new TickInput(sim.tick(), inputs, List.of()),
              event -> {
                two[0].accept(event);
                two[1].accept(event);
                bent.accept(event);
                count(event, slinging, crashed, c);
              });
        }
        for (int k = 0; k < 2; k++) {
          c[0] += duel[k].slings();
          searches += duel[k].curveSearches();
          found += duel[k].curvedAims();
          bentFired += bent.fired(k);
          bentHits += bent.hits(k);
        }
        c[6] += crashed[0] || crashed[1] ? 1 : 0;
        duels++;
      }
    }
    return new Count(
        botLevel, map, 2 * duels, c[0], c[1], c[2], c[3], c[4], searches, found, bentFired,
        bentHits, c[5], c[7], c[6], duels);
  }

  /** Counts one event of a duel. */
  private static void count(SimEvent event, boolean[] slinging, boolean[] crashed, int[] c) {
    if (event instanceof SimEvent.Aerobatics a && a.slot() < 2) {
      if (a.stunt() == SimEvent.Stunt.SLING) {
        c[slinging[a.slot()] ? 1 : 3]++;
      } else if (a.stunt() == SimEvent.Stunt.CURVED_SHOT) {
        c[5]++;
      }
    } else if (event instanceof SimEvent.SlingBonus b && b.slot() < 2) {
      c[slinging[b.slot()] ? 2 : 4]++;
    } else if (event instanceof SimEvent.Damaged d
        && d.cause() == SimEvent.DamageCause.SHOT
        && d.by() >= 0
        && d.by() < 2
        && d.by() != d.slot()) {
      c[7]++;
    } else if (event instanceof SimEvent.Destroyed d
        && d.slot() < 2
        && (d.cause() == SimEvent.DamageCause.BODY || d.cause() == SimEvent.DamageCause.WALL)) {
      crashed[d.slot()] = true;
    }
  }

  private static void write(List<Count> counts, double seconds) throws IOException {
    StringBuilder report = new StringBuilder("# Slings and curved shots\n\n");
    report.append(
        String.format(
            Locale.ROOT,
            "Each level against itself, named opponents in fighters with all their kit, modern"
                + " rules, both start places, %d seeds; a duel ends after %d s at the latest."
                + " %.0f s.%n%n",
            SEEDS,
            (int) TIME_LIMIT,
            seconds));
    report.append(
        "| Level | Map | Ships | Slings chosen | Sling stunts while slinging | Bonuses while"
            + " slinging | Sling stunts otherwise | Bonuses otherwise | Curve searches | Curved"
            + " aims found | Shots along a curved aim | Their hits | Curved hits (≥ 30°) | All hits"
            + " | Duels with a crash |\n");
    report.append("|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|\n");
    for (Count c : counts) {
      report.append(
          String.format(
              Locale.ROOT,
              "| %s | %s | %d | %d | %d | %d | %d | %d | %d | %d | %d | %d | %d | %d | %d of %d |%n",
              c.level(),
              c.map(),
              c.ships(),
              c.slingsChosen(),
              c.slingStunts(),
              c.slingBonuses(),
              c.chanceStunts(),
              c.chanceBonuses(),
              c.curveSearches(),
              c.curvedAims(),
              c.bentFired(),
              c.bentHits(),
              c.curvedHits(),
              c.hits(),
              c.crashedDuels(),
              c.duels()));
    }
    Path out = Path.of("build", "bots", "slungor.md");
    Files.createDirectories(out.getParent());
    Files.writeString(out, report.toString(), StandardCharsets.UTF_8);
  }

  /** The hardest level, which alone slings and aims curved. */
  private static final String HARD = "hard";

  /**
   * The fewest slings round a body the simulation must recognise for the hardest level while it
   * flies the slings it chose, both maps together, counted as stunts and as bonuses: about half of
   * the 38 stunts and 37 bonuses measured when this test was written (docs/adr/0119).
   */
  static final int LEAST_SLINGS = 20;

  /**
   * The fewest hits the hardest level must make with shots fired along an aim its curved aim found
   * round a body, both maps together: a little over half of the 7 measured when this test was
   * written (docs/adr/0119).
   */
  static final int LEAST_BENT_HITS = 4;

  private static List<Count> of(String level) throws IOException {
    return play().stream().filter(c -> c.level().equals(level)).toList();
  }

  @Test
  @Krav("FX_R12.05")
  void theHardestLevelSlingsRoundAPlanetInTheMeasuredSeries() throws IOException {
    int stunts = 0;
    int bonuses = 0;
    for (Count c : of(HARD)) {
      stunts += c.slingStunts();
      bonuses += c.slingBonuses();
    }
    assertTrue(stunts >= LEAST_SLINGS, "slings while slinging: " + stunts + " " + of(HARD));
    assertTrue(bonuses >= LEAST_SLINGS, "sling bonuses while slinging: " + bonuses);
  }

  @Test
  @Krav("FX_R12.05")
  void theHardestLevelHitsWithShotsBentRoundABodyInTheMeasuredSeries() throws IOException {
    int hits = 0;
    for (Count c : of(HARD)) {
      hits += c.bentHits();
    }
    assertTrue(hits >= LEAST_BENT_HITS, "hits with bent shots: " + hits + " " + of(HARD));
  }

  @Test
  @Krav("FX_R12.05")
  void theLowerLevelsNeverChooseASlingNorSearchForABentShotInTheMeasuredSeries()
      throws IOException {
    for (String level : BotWorlds.LEVELS) {
      if (level.equals(HARD)) {
        continue;
      }
      for (Count c : of(level)) {
        assertEquals(0, c.slingsChosen(), c.toString());
        assertEquals(0, c.slingStunts(), c.toString());
        assertEquals(0, c.curveSearches(), c.toString());
        assertEquals(0, c.bentFired(), c.toString());
      }
    }
  }

  @Test
  @Krav("FX_R12.05")
  void theHardestLevelDiesOfAPlanetOrAWallNoMoreOftenThanTheLadderAllows() throws IOException {
    int crashed = 0;
    int duels = 0;
    for (Count c : of(HARD)) {
      crashed += c.crashedDuels();
      duels += c.duels();
    }
    assertTrue(
        crashed <= BotLadderTest.MOST_CRASHES * duels,
        crashed + " of " + duels + " duels with a crash");
  }
}
