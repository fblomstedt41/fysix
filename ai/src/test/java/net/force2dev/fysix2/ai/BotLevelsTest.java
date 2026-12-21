package net.force2dev.fysix2.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.ai.api.Bot;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.BotsDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The three difficulty levels (FX_R12.04) differ in reaction time, aim error, eagerness to attack
 * and whether the aim allows for gravity: in the shipped data, and in what the bots do.
 */
class BotLevelsTest {

  private static BotsDef.Level level(String id) {
    return BotWorlds.bots().level(id);
  }

  @Test
  @Krav("FX_R12.04")
  void theGameShipsThreeLevelsThatDifferInAllFourWays() {
    BotsDef bots = BotWorlds.bots();
    assertEquals(
        BotWorlds.LEVELS, bots.levels().stream().map(BotsDef.Level::id).toList(), "easiest first");
    for (int i = 0; i + 1 < BotWorlds.LEVELS.size(); i++) {
      BotsDef.Level easier = bots.levels().get(i);
      BotsDef.Level harder = bots.levels().get(i + 1);
      String step = easier.id() + " to " + harder.id();
      assertTrue(harder.reactionTime() < easier.reactionTime(), step + ": reacts faster");
      assertTrue(harder.aimError() < easier.aimError(), step + ": aims truer");
      assertTrue(harder.eagerness() > easier.eagerness(), step + ": more eager");
      assertNotEquals(easier.aim(), harder.aim(), step + ": allows more for gravity");
    }
    assertEquals(BotsDef.AIM_STRAIGHT, level("easy").aim(), "the easy aim leaves gravity out");
  }

  /** The bot in slot 0 at rest in open space; the target in slot 1, also at rest, 3 000 e east. */
  private static LevelDef range() {
    return BotWorlds.level(
        List.of(new SpawnDef(5000, 10_000, 0), new SpawnDef(8000, 10_000, 180)),
        List.of(),
        List.of(),
        new Point(0, 0));
  }

  @Test
  @Krav("FX_R12.04")
  void aBotChangesItsMindOnlyAsOftenAsItsReactionTimeAllows() {
    for (String id : BotWorlds.LEVELS) {
      Simulation sim = Simulations.create(BotWorlds.match(range(), 3, 3));
      Bot bot = BotWorlds.bot(id, 0);
      // The target flies north the whole time, so the aim at it changes all the time.
      PlayerInput north = new PlayerInput(0f, 1f, 0, (float) (StrictMath.PI / 2));
      List<Long> changes = new ArrayList<>();
      float aim = Float.NaN;
      for (int t = 0; t < 120 * 5; t++) {
        PlayerInput input = bot.decide(sim.view(), 0);
        if (Float.compare(input.aimAngle(), aim) != 0) {
          changes.add(sim.tick());
          aim = input.aimAngle();
        }
        sim.step(new TickInput(sim.tick(), List.of(input, north), List.of()), e -> {});
      }
      long steps = StrictMath.round(level(id).reactionTime() * 120);
      long shortest = Long.MAX_VALUE;
      for (int i = 1; i < changes.size(); i++) {
        shortest = StrictMath.min(shortest, changes.get(i) - changes.get(i - 1));
      }
      assertEquals(steps, shortest, id + ": the shortest time between two changes of aim");
      assertTrue(changes.size() > 600 / steps / 2, id + ": it changed its aim often");
    }
  }

  @Test
  @Krav("FX_R12.04")
  void aBotsAimIsOffByAtMostItsAimErrorAndTheEasierAimWorse() {
    double[] spread = new double[BotWorlds.LEVELS.size()];
    for (int l = 0; l < BotWorlds.LEVELS.size(); l++) {
      String id = BotWorlds.LEVELS.get(l);
      Simulation sim = Simulations.create(BotWorlds.match(range(), 3, 3));
      Bot bot = BotWorlds.bot(id, 0);
      double worst = 0;
      // While it closes in, before it is in range: the target sits still, so the aim is the
      // bearing.
      for (int t = 0; t < 120 * 4; t++) {
        PlayerInput input = bot.decide(sim.view(), 0);
        ShipState me = sim.view().ship(0);
        ShipState target = sim.view().ship(1);
        double bearing = StrictMath.atan2(target.y() - me.y(), target.x() - me.x());
        double off =
            StrictMath.abs(StrictMath.IEEEremainder(input.aimAngle() - bearing, 2 * StrictMath.PI));
        worst = StrictMath.max(worst, off);
        sim.step(new TickInput(sim.tick(), List.of(input, PlayerInput.NONE), List.of()), e -> {});
      }
      double error = level(id).aimError();
      assertTrue(worst <= error + 0.002, id + ": off by at most its error: " + worst);
      assertTrue(worst >= error / 2, id + ": and its error shows: " + worst);
      spread[l] = worst;
    }
    assertTrue(spread[0] > spread[1] && spread[1] > spread[2], "easy worst, hard best");
  }

  @Test
  @Krav("FX_R12.04")
  void aMoreEagerBotOpensFireFartherAway() {
    double[] first = new double[BotWorlds.LEVELS.size()];
    for (int l = 0; l < BotWorlds.LEVELS.size(); l++) {
      String id = BotWorlds.LEVELS.get(l);
      Simulation sim = Simulations.create(BotWorlds.match(range(), 3, 3));
      Bot bot = BotWorlds.bot(id, 0);
      first[l] = -1;
      for (int t = 0; t < 120 * 60 && first[l] < 0; t++) {
        List<SimEvent> events = new ArrayList<>();
        sim.step(
            new TickInput(
                sim.tick(), List.of(bot.decide(sim.view(), 0), PlayerInput.NONE), List.of()),
            events::add);
        if (events.stream().anyMatch(e -> e instanceof SimEvent.Fired f && f.slot() == 0)) {
          ShipState me = sim.view().ship(0);
          ShipState target = sim.view().ship(1);
          first[l] = StrictMath.hypot(target.x() - me.x(), target.y() - me.y());
        }
      }
      double range = BotWorlds.bots().behaviour().firingRange() * level(id).eagerness();
      assertTrue(
          first[l] > 0.85 * range && first[l] <= range,
          id + ": first shot at " + first[l] + " e, its range " + range);
    }
    assertTrue(first[0] < first[1] && first[1] < first[2], "easy nearest, hard farthest");
  }

  @Test
  @Krav("FX_R12.04")
  void theEasyAimLeavesGravityOutAndTheOthersAllowForIt() {
    // The target lies 1 400 e due east, level with the bot, and the shot passes 600 e over the
    // middle of a planet that pulls it down. Both are at rest, so a straight aim is due east.
    LevelDef level =
        BotWorlds.level(
            List.of(new SpawnDef(9300, 10_600, 0), new SpawnDef(10_700, 10_600, 180)),
            List.of(),
            List.of(new BodyDef("planet", 10_000, 10_000, 500, 150, 2, 6000, null, 0)),
            new Point(0, 0));
    double[] raised = new double[BotWorlds.LEVELS.size()];
    for (int l = 0; l < BotWorlds.LEVELS.size(); l++) {
      String id = BotWorlds.LEVELS.get(l);
      double sum = 0;
      int seeds = 100;
      for (int seed = 0; seed < seeds; seed++) {
        Simulation sim = Simulations.create(BotWorlds.match(level, 3, 3));
        sum += BotWorlds.bot(id, seed).decide(sim.view(), 0).aimAngle();
      }
      raised[l] = sum / seeds;
      if (BotsDef.AIM_STRAIGHT.equals(level(id).aim())) {
        assertTrue(
            StrictMath.abs(raised[l]) < 0.02, id + ": aims due east on the whole: " + raised[l]);
      } else {
        assertTrue(raised[l] > 0.04, id + ": aims above, for the pull on the shot: " + raised[l]);
      }
    }
    // The hard level follows the predicted paths: its shot meets the target, which falls too.
    Simulation sim = Simulations.create(BotWorlds.match(level, 3, 3));
    double hard = BotWorlds.bot("hard", 0).decide(sim.view(), 0).aimAngle();
    double straight = missBy(sim, 0);
    double byPath = missBy(sim, hard);
    assertTrue(byPath < 7.5, "the shot along the hard aim meets the target: misses by " + byPath);
    assertTrue(straight > 50, "a shot due east misses by " + straight);
  }

  /** How near a shot fired now from the bot at an angle passes the target, both left to gravity. */
  private static double missBy(Simulation sim, double aim) {
    double muzzle = BotWorlds.cannon().muzzleSpeed();
    ShipState me = sim.view().ship(0);
    ShipState target = sim.view().ship(1);
    int points = 3 * 120;
    List<net.force2dev.fysix2.sim.api.Vec2> shot =
        sim.view()
            .predictPath(
                me.x(),
                me.y(),
                muzzle * StrictMath.cos(aim),
                muzzle * StrictMath.sin(aim),
                3,
                points)
            .points();
    List<net.force2dev.fysix2.sim.api.Vec2> falls =
        sim.view().predictPath(target.x(), target.y(), 0, 0, 3, points).points();
    double nearest = Double.MAX_VALUE;
    for (int k = 0; k < StrictMath.min(shot.size(), falls.size()); k++) {
      nearest =
          StrictMath.min(
              nearest,
              StrictMath.hypot(
                  shot.get(k).x() - falls.get(k).x(), shot.get(k).y() - falls.get(k).y()));
    }
    return nearest;
  }
}
