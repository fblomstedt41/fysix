package net.force2dev.fysix2.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import net.force2dev.fysix2.ai.api.Bots;
import net.force2dev.fysix2.ai.internal.ComputerBot;
import net.force2dev.fysix2.ai.internal.DuelBot;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.BotsDef;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The tricks of the hardest level (FX_R12.05, docs/adr/0119): the duel bot of the game, at the
 * level whose data lets it, slings itself round a planet that stands between it and its target, and
 * hits with shots that gravity bends round a planet in the way; the lower levels never choose to
 * sling or search for a bent shot. And the bounded cost of the search. Each scene is flown with
 * four seeds, which move the two ships' start places. And two hard bots that face each other across
 * a planet meet, rather than chase each other round it.
 */
class BotTricksTest {

  /** The seeds each scene is flown with. */
  private static final int SEEDS = 4;

  /** What a bot did in a scene: see {@link #fly}. */
  record Flown(
      String level,
      long seed,
      int slings,
      int slingTicks,
      int slingStunts,
      int slingBonuses,
      int curveSearches,
      int curvedAims,
      int curvedHits,
      int bentFired,
      int bentHits,
      int roundHits,
      int slingPushes,
      int hits,
      int crashed,
      int mostPaths) {}

  /** A planet as Tvillingarna's two, with their sling bonus. */
  private static final BodyDef TWIN =
      new BodyDef("tvilling", 10_000, 10_000, 320, 120, 2, 2600, null, 0.1);

  /**
   * A small heavy planet as Skuggsidan's, whose pull is felt only near it: farther than
   * Skuggsidan's, so that a shot can bend round it onto a target that rests beyond its pull, as no
   * ship rests within it.
   */
  private static final BodyDef HEAVY =
      new BodyDef("svartklotet", 10_000, 10_000, 150, 700, 2, 850, null, 0);

  /**
   * The sling scene: the bot 2 800 e west of a planet as Tvillingarna's, beyond its pull, and its
   * target, which does nothing, as far east of it; each a little off the line through the centre,
   * by the seed.
   */
  private static Flown slingScene(String difficulty, long seed) {
    SplittableRandom random = new SplittableRandom(seed);
    double y0 = 10_000 + random.nextDouble(-250, 250);
    double y1 = 10_000 + random.nextDouble(-250, 250);
    return fly(
        difficulty,
        seed,
        TWIN,
        new SpawnDef(7_100, y0, random.nextDouble(-30, 30)),
        new SpawnDef(12_900, y1, 180),
        40);
  }

  /** How far up or down the seed moves the ships of the bent-shot scene, at most. */
  private static final double CURVE_JITTER = 40;

  /**
   * The bent-shot scene: the bot 870 e west of a small heavy planet and its target, which does
   * nothing, as far east, both just beyond its pull; the planet hides each from the other, and the
   * bot's gun reaches the target. The seed moves both a little up or down.
   */
  private static Flown curveScene(String difficulty, long seed) {
    SplittableRandom random = new SplittableRandom(seed);
    double y0 = 10_000 + random.nextDouble(-CURVE_JITTER, CURVE_JITTER);
    double y1 = 10_000 + random.nextDouble(-CURVE_JITTER, CURVE_JITTER);
    return fly(
        difficulty, seed, HEAVY, new SpawnDef(9_130, y0, 0), new SpawnDef(10_870, y1, 180), 30);
  }

  /**
   * Flies the game's duel bot of a level, the fighter with all its kit, against a ship that does
   * nothing, and counts what it did: the slings it chose and the steps it flew them, the slings and
   * sling bonuses the simulation gave it while it did, its curve searches and the aims they found,
   * the shots it fired along those and their hits, its hits with a shot gravity turned by 30° or
   * more, all its hits, its crashes, and the most paths one decision had the world predict.
   */
  private static Flown fly(
      String difficulty, long seed, BodyDef body, SpawnDef bot, SpawnDef target, int seconds) {
    LevelDef level =
        BotWorlds.level(List.of(bot, target), List.of(), List.of(body), new Point(0, 0));
    List<Pilot> pilots =
        List.of(
            GameBots.pilot(BotWorlds.fighter(), 0, 3), GameBots.pilot(BotWorlds.fighter(), 1, 3));
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level, BotWorlds.tuning(), BotWorlds.modern(), GameBots.weapons(), pilots, 0L));
    DuelBot duel =
        (DuelBot)
            Bots.duel(BotWorlds.bots(), difficulty, BotWorlds.fighter(), GameBots.weapons(), seed);
    int[] paths = new int[1];
    WorldView counted = counting(sim.view(), paths);
    int[] c = new int[7];
    BentShots bent = new BentShots(BotWorlds.fighter().weapons().get(0), duel);
    int most = 0;
    for (int t = 0; t < 120 * seconds; t++) {
      paths[0] = 0;
      PlayerInput mine = duel.decide(counted, 0);
      most = StrictMath.max(most, paths[0]);
      boolean slinging = duel.doing() == DuelBot.Doing.SLING;
      c[0] += slinging ? 1 : 0;
      // A step of the sling in which it gives gas: it steers for the pass, not only coasts.
      c[6] += slinging && mine.thrust() > 0 ? 1 : 0;
      bent.beforeStep(sim.view());
      sim.step(
          new TickInput(sim.tick(), List.of(mine, PlayerInput.NONE), List.of()),
          event -> {
            bent.accept(event);
            if (event instanceof SimEvent.Aerobatics a && a.slot() == 0) {
              c[1] += a.stunt() == SimEvent.Stunt.SLING && slinging ? 1 : 0;
              c[3] += a.stunt() == SimEvent.Stunt.CURVED_SHOT ? 1 : 0;
            } else if (event instanceof SimEvent.SlingBonus b && b.slot() == 0 && slinging) {
              c[2]++;
            } else if (event instanceof SimEvent.Damaged d
                && d.slot() == 1
                && d.cause() == SimEvent.DamageCause.SHOT) {
              c[4]++;
            } else if (event instanceof SimEvent.Destroyed d
                && d.slot() == 0
                && d.cause() != SimEvent.DamageCause.SHOT) {
              c[5]++;
            }
          });
    }
    return new Flown(
        difficulty,
        seed,
        duel.slings(),
        c[0],
        c[1],
        c[2],
        duel.curveSearches(),
        duel.curvedAims(),
        c[3],
        bent.fired(0),
        bent.hits(0),
        bent.roundHits(0),
        c[6],
        c[4],
        c[5],
        most);
  }

  /** The world, counting the paths a bot has it predict. */
  private static WorldView counting(WorldView world, int[] paths) {
    InvocationHandler handler =
        (proxy, method, args) -> {
          if (method.getName().equals("predictPath")) {
            paths[0]++;
          }
          try {
            return method.invoke(world, args);
          } catch (InvocationTargetException e) {
            throw e.getCause();
          }
        };
    return (WorldView)
        Proxy.newProxyInstance(
            WorldView.class.getClassLoader(), new Class<?>[] {WorldView.class}, handler);
  }

  private static List<Flown> flown(String difficulty, boolean sling) {
    List<Flown> all = new ArrayList<>();
    for (long seed = 0; seed < SEEDS; seed++) {
      all.add(sling ? slingScene(difficulty, seed) : curveScene(difficulty, seed));
    }
    return all;
  }

  /** Each level's flights of both scenes, flown once for all the tests of a run. */
  private static List<List<Flown>> slings;

  private static List<List<Flown>> curves;

  private static synchronized void fly() {
    if (slings != null) {
      return;
    }
    slings = new ArrayList<>();
    curves = new ArrayList<>();
    for (String difficulty : BotWorlds.LEVELS) {
      slings.add(flown(difficulty, true));
      curves.add(flown(difficulty, false));
    }
  }

  /** The hardest level: the last. */
  private static final int HARD = BotWorlds.LEVELS.size() - 1;

  @Test
  @Krav("FX_R12.05")
  void theHardestLevelSlingsRoundAPlanetBetweenItAndItsTarget() {
    fly();
    int slung = 0;
    for (Flown f : slings.get(HARD)) {
      assertEquals(0, f.crashed(), "it did not crash: " + f);
      // A sling the simulation recognises, a quarter turn and more in the near zone without
      // touching, with its bonus, while the bot flew the sling it chose, steering for its pass.
      if (f.slings() >= 1 && f.slingPushes() > 0 && f.slingStunts() >= 1 && f.slingBonuses() >= 1) {
        slung++;
      }
    }
    assertTrue(slung >= SEEDS - 1, "slung round the planet in " + slung + ": " + slings.get(HARD));
  }

  @Test
  @Krav("FX_R12.05")
  void theHardestLevelHitsWithShotsBentRoundAPlanetInTheWay() {
    // The seeds move the ships no farther off the line through the planet's centre than this: the
    // straight line from the bot to its target goes through the planet at the start.
    assertTrue(CURVE_JITTER < HEAVY.radius());
    fly();
    int bent = 0;
    for (Flown f : curves.get(HARD)) {
      assertEquals(0, f.crashed(), "it did not crash: " + f);
      // Hits whose straight line from the muzzle goes through the planet: no straight shot
      // could make them.
      if (f.curveSearches() > 0 && f.curvedAims() > 0 && f.roundHits() >= 2) {
        bent++;
      }
    }
    assertTrue(bent >= SEEDS - 1, "hit with bent shots in " + bent + ": " + curves.get(HARD));
  }

  @Test
  @Krav("FX_R12.05")
  void theLowerLevelsNeverChooseToSlingNorSearchForABentShot() {
    fly();
    for (int l = 0; l < HARD; l++) {
      List<Flown> both = new ArrayList<>(slings.get(l));
      both.addAll(curves.get(l));
      for (Flown f : both) {
        assertEquals(0, f.slings(), f.toString());
        assertEquals(0, f.slingTicks(), f.toString());
        assertEquals(0, f.curveSearches(), f.toString());
        assertEquals(0, f.bentFired(), f.toString());
      }
    }
    BotsDef bots = BotWorlds.bots();
    for (int l = 0; l < HARD; l++) {
      BotsDef.Level level = bots.level(BotWorlds.LEVELS.get(l));
      assertTrue(!level.slings() && !BotsDef.AIM_CURVED.equals(level.aim()), level.toString());
    }
  }

  /**
   * The paths a decision of the lower levels may follow: one for keeping out of a crash, three for
   * the aim by the path, three for a bomb.
   */
  private static final int WITHOUT_TRICKS = 7;

  @Test
  @Krav("FX_R12.05")
  void aDecisionOfTheHardestLevelFollowsABoundedNumberOfPaths() {
    fly();
    BotsDef.Behaviour values = BotWorlds.bots().behaviour();
    // Besides those: one for the sling's pass, and for the curved aim the shot it checks, the
    // target's path and its search.
    int bound =
        WITHOUT_TRICKS + 1 + 2 + (int) values.curveHeadings() + 2 * (int) values.curveNarrow();
    int most = 0;
    for (int l = 0; l <= HARD; l++) {
      List<Flown> both = new ArrayList<>(slings.get(l));
      both.addAll(curves.get(l));
      for (Flown f : both) {
        assertTrue(f.mostPaths() <= (l == HARD ? bound : WITHOUT_TRICKS), f.toString());
        most = StrictMath.max(most, l == HARD ? f.mostPaths() : 0);
      }
    }
    assertTrue(most > WITHOUT_TRICKS, "the search was flown: " + most);
  }

  /**
   * The most time two hard bots on Månringen may take to come within reach of each other: it was
   * 16.2 s when this test was written (docs/adr/0119); before the rule that a bot slings only round
   * a body nearer to it than to its target, they circled the planet apart for the whole 120 s.
   */
  private static final double MEET_WITHIN = 30;

  /** How near two ships come to be within each other's reach: the hard bot's firing range. */
  private static final double REACH = 1_000;

  @Test
  @Krav("FX_R12.05")
  void twoHardBotsFacingEachOtherAcrossAPlanetMeetRatherThanChaseEachOtherRoundIt()
      throws IOException {
    // Månringen under the rule set Bara laser, as a player plays it: the two start places face
    // each other across the big planet, each as far from it as the other.
    LevelDef level = DuelLevelsTest.level("levels/manringen.json");
    RuleSet rules;
    try (InputStream in =
        Files.newInputStream(Path.of("..", "assets", "data", "rules", "bara-laser.json"))) {
      rules = Formats.readRules(in, "bara-laser.json");
    }
    for (long seed = 0; seed < 2; seed++) {
      List<Pilot> pilots = new ArrayList<>();
      DuelBot[] bots = new DuelBot[2];
      for (int k = 0; k < 2; k++) {
        Pilot pilot = GameBots.pilot(BotWorlds.fighter(), k, rules.lives()).armedBy(rules);
        pilots.add(pilot);
        bots[k] =
            (DuelBot)
                Bots.duel(BotWorlds.bots(), "hard", pilot.ship(), GameBots.weapons(), seed * 2 + k);
      }
      Simulation sim =
          Simulations.create(
              new MatchSetup(level, BotWorlds.tuning(), rules, GameBots.weapons(), pilots, 0L));
      long met = -1;
      for (int t = 0; t < 120 * MEET_WITHIN && met < 0; t++) {
        WorldView view = sim.view();
        if (inReach(view, view.ship(0), view.ship(1))) {
          met = t;
        }
        List<PlayerInput> inputs = List.of(bots[0].decide(view, 0), bots[1].decide(view, 1));
        sim.step(new TickInput(sim.tick(), inputs, List.of()), event -> {});
      }
      assertTrue(
          met >= 0,
          "seed "
              + seed
              + ": not within reach of each other in "
              + MEET_WITHIN
              + " s; slings "
              + bots[0].slings()
              + " and "
              + bots[1].slings());
    }
  }

  /** Tells whether two ships are within each other's reach, with no body between them. */
  private static boolean inReach(WorldView view, ShipState a, ShipState b) {
    double dx = b.x() - a.x();
    double dy = b.y() - a.y();
    double length2 = dx * dx + dy * dy;
    if (length2 >= REACH * REACH) {
      return false;
    }
    for (int k = 0; k < view.bodyCount(); k++) {
      BodyState body = view.body(k);
      double u = ((body.x() - a.x()) * dx + (body.y() - a.y()) * dy) / length2;
      u = StrictMath.max(0, StrictMath.min(1, u));
      if (StrictMath.hypot(a.x() + u * dx - body.x(), a.y() + u * dy - body.y()) < body.radius()) {
        return false;
      }
    }
    return true;
  }

  /**
   * The computer's ship of the hardest level in a scene: a fighter of the computer that hunts,
   * where the bot of the scene stood, and the player's ship, which does nothing, where its target
   * stood. Tells whether its pilot ever chose a sling or searched for a bent shot.
   */
  private static boolean computerTricks(BodyDef body, double x0, double x1, int seconds) {
    LevelDef level =
        ComputerShipsTest.level(
            List.of(new SpawnDef(x1, 10_000, 180)),
            List.of(body),
            List.of(),
            List.of(),
            List.of(
                new EnemyDef(
                    "jakt", "enemy-fighter", x0, 10_000, 0, 1, EnemyDef.HUNT, "", "", "", "")),
            List.of());
    ComputerShipsTest.Run run = new ComputerShipsTest.Run(level, MatchSetup.DUEL, "hard", 3);
    for (int t = 0; t < 120 * seconds && !run.sim.view().match().over(); t++) {
      run.step();
      DuelBot pilot = ((ComputerBot) run.bots.get(0)).pilot();
      if (pilot != null
          && (pilot.doing() == DuelBot.Doing.SLING
              || pilot.slings() > 0
              || pilot.curveSearches() > 0)) {
        return true;
      }
    }
    return false;
  }

  @Test
  @Krav("FX_R12.05")
  void aComputerShipOfTheHardestLevelNeitherSlingsNorBendsItsShots() {
    // The hardest level's data slings and aims curved; the computer's ships fly by it all the
    // same, and only the duel's bots do the tricks (docs/adr/0119).
    BotsDef.Level hard = BotWorlds.bots().level("hard");
    assertTrue(hard.slings() && BotsDef.AIM_CURVED.equals(hard.aim()), hard.toString());
    assertTrue(!computerTricks(TWIN, 7_100, 12_900, 40), "slung round the planet");
    assertTrue(!computerTricks(HEAVY, 9_130, 10_870, 30), "searched for a bent shot");
  }
}
