package net.force2dev.fysix2.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.ai.api.Bot;
import net.force2dev.fysix2.ai.internal.DuelBot;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * How the bot flies when it has no one to fight (FX_R12.03): it hovers and holds an orbit. And two
 * bots that touch part and fight on (telemetry W4, B1).
 */
class BotFlightTest {

  @Test
  @Krav("FX_R12.03")
  void aBotOfEveryLevelWithNoOneToFightHoversWhereItIs() {
    // Alone, at rest, in a pull of 50 e/s² straight down, with nothing below for 10 000 e.
    LevelDef level =
        BotWorlds.level(
            List.of(new SpawnDef(10_000, 10_000, 90)), List.of(), List.of(), new Point(0, -50));
    for (String difficulty : BotWorlds.LEVELS) {
      Simulation sim = Simulations.create(BotWorlds.match(level, 3));
      DuelBot bot = (DuelBot) BotWorlds.bot(difficulty, 0);
      double farthest = 0;
      int patrolling = 0;
      for (int t = 0; t < 120 * 30; t++) {
        sim.step(new TickInput(sim.tick(), List.of(bot.decide(sim.view(), 0)), List.of()), e -> {});
        patrolling += bot.doing() == DuelBot.Doing.PATROL ? 1 : 0;
        ShipState ship = sim.view().ship(0);
        farthest = StrictMath.max(farthest, StrictMath.hypot(ship.x() - 10_000, ship.y() - 10_000));
      }
      assertEquals(120 * 30, patrolling, difficulty + ": it patrolled the whole time");
      assertTrue(farthest < 40, difficulty + ": it stayed within 40 e, at most " + farthest);
    }
    // Left alone, the ship falls 22 500 e in the same time.
    Simulation idle = Simulations.create(BotWorlds.match(level, 3));
    for (int t = 0; t < 120 * 5; t++) {
      idle.step(new TickInput(idle.tick(), List.of(PlayerInput.NONE), List.of()), e -> {});
    }
    assertTrue(idle.view().ship(0).y() < 10_000 - 500, "without the bot it falls");
  }

  @Test
  @Krav("FX_R12.03")
  void aBotOfEveryLevelWithNoOneToFightHoldsAnOrbitRoundAPlanet() {
    // Alone, at rest, 1 200 e from the centre of a planet of radius 500.
    LevelDef level =
        BotWorlds.level(
            List.of(new SpawnDef(10_000, 11_200, 0)),
            List.of(),
            List.of(new BodyDef("planet", 10_000, 10_000, 500, 150, 2, 6000, null, 0)),
            new Point(0, 0));
    for (String difficulty : BotWorlds.LEVELS) {
      Simulation sim = Simulations.create(BotWorlds.match(level, 3));
      Bot bot = BotWorlds.bot(difficulty, 0);
      List<SimEvent> events = new ArrayList<>();
      double nearest = Double.MAX_VALUE;
      double farthest = 0;
      double swept = 0;
      double before = StrictMath.PI / 2;
      for (int t = 0; t < 120 * 90; t++) {
        sim.step(
            new TickInput(sim.tick(), List.of(bot.decide(sim.view(), 0)), List.of()), events::add);
        ShipState ship = sim.view().ship(0);
        double angle = StrictMath.atan2(ship.y() - 10_000, ship.x() - 10_000);
        swept += StrictMath.IEEEremainder(angle - before, 2 * StrictMath.PI);
        before = angle;
        if (t > 120 * 10) {
          double r = StrictMath.hypot(ship.x() - 10_000, ship.y() - 10_000);
          nearest = StrictMath.min(nearest, r);
          farthest = StrictMath.max(farthest, r);
        }
      }
      assertEquals(
          List.of(),
          events.stream().filter(e -> e instanceof SimEvent.Collided).toList(),
          difficulty + ": it never touched the planet");
      assertTrue(
          nearest > 1200 * 0.85 && farthest < 1200 * 1.15,
          difficulty + ": it kept within 15 % of 1 200 e: " + nearest + " to " + farthest);
      assertTrue(
          StrictMath.abs(swept) > 2 * StrictMath.PI,
          difficulty + ": it went round at least once: " + swept + " radians");
    }
    // Left alone, the ship falls onto the planet.
    Simulation idle = Simulations.create(BotWorlds.match(level, 3));
    List<SimEvent> fell = new ArrayList<>();
    for (int t = 0; t < 120 * 30; t++) {
      idle.step(new TickInput(idle.tick(), List.of(PlayerInput.NONE), List.of()), fell::add);
    }
    assertTrue(fell.stream().anyMatch(e -> e instanceof SimEvent.Collided));
  }

  @Test
  @Krav("FX_R12.02")
  void twoBotsTouchingAboveTheCaveFloorPullApartAndFightOn() throws IOException {
    // The telemetry analyst's B1 at W4: two bots that crashed together just above Grottan's floor,
    // under Klassisk, stayed touching for a quarter of an hour without a shot. Here they start
    // touching, 12 e apart, at a few places along the floor.
    LevelDef cave = DuelLevelsTest.level("levels/grottan.json");
    for (String difficulty : BotWorlds.LEVELS) {
      for (double x : new double[] {1000, 2500, 5000}) {
        LevelDef level =
            withSpawns(cave, List.of(new SpawnDef(x, 190, 90), new SpawnDef(x + 12, 190, 90)));
        Simulation sim =
            Simulations.create(DuelLevelsTest.setup(level, DuelLevelsTest.classic(), 2));
        Bot a = BotWorlds.bot(difficulty, 0);
        Bot b = BotWorlds.bot(difficulty, 1);
        long parted = -1;
        long firstKill = -1;
        List<SimEvent> events = new ArrayList<>();
        for (int t = 0; t < 120 * 60 && firstKill < 0; t++) {
          List<PlayerInput> inputs = List.of(a.decide(sim.view(), 0), b.decide(sim.view(), 1));
          sim.step(new TickInput(sim.tick(), inputs, List.of()), events::add);
          ShipState one = sim.view().ship(0);
          ShipState two = sim.view().ship(1);
          if (parted < 0 && StrictMath.hypot(one.x() - two.x(), one.y() - two.y()) >= 14) {
            parted = t;
          }
          // A shot by the other bot: under Klassisk the floor kills too, and that is no fight.
          if (events.stream()
              .anyMatch(
                  e ->
                      e instanceof SimEvent.Destroyed d
                          && d.cause() == SimEvent.DamageCause.SHOT
                          && d.by() == 1 - d.slot())) {
            firstKill = t;
          }
        }
        String where = difficulty + " at x " + x;
        assertTrue(
            parted >= 0 && parted < 120, where + ": they parted within a second: step " + parted);
        assertTrue(firstKill >= 0, where + ": one shot the other down within a minute");
      }
    }
  }

  @Test
  @Krav("FX_R12.02")
  void aBotLowOnFuelLandsOnAPadThatStandsOnAPlanetAndFillsUp() throws IOException {
    // Vågbrytaren's pad stands 15 e above its planet, so the path of a bot sinking onto it ends on
    // the planet: its crash avoidance lifted it off every time, and it ran dry above the pad
    // (level review W6, B1; telemetry W6, D1). Here it duels an idle ship on the far side, with a
    // burn rate ten times the shipped one, so that it needs the pad within seconds.
    LevelDef waves = DuelLevelsTest.level("levels/vagbrytaren.json");
    LevelDef level = asDuel(waves);
    double full = BotWorlds.fighter().fuel();
    for (String difficulty : BotWorlds.LEVELS) {
      MatchSetup plain = DuelLevelsTest.setup(level, BotWorlds.modern(), 2);
      MatchSetup setup =
          new MatchSetup(
              level,
              BotWorlds.tuning().with("fuel.engineRate", 10),
              plain.rules(),
              plain.weapons(),
              List.of(plain.pilots().get(0), new Pilot(BotWorlds.fighter(), 1, 3)),
              0L);
      Simulation sim = Simulations.create(setup);
      Bot bot = BotWorlds.bot(difficulty, 0);
      double lowest = full;
      boolean filled = false;
      for (int t = 0; t < 120 * 60 && !filled; t++) {
        List<PlayerInput> inputs = List.of(bot.decide(sim.view(), 0), PlayerInput.NONE);
        sim.step(new TickInput(sim.tick(), inputs, List.of()), e -> {});
        double fuel = sim.view().status(0).fuel();
        lowest = StrictMath.min(lowest, fuel);
        filled = lowest < 0.25 * full && fuel > 0.9 * full && sim.view().ship(0).landed();
      }
      assertTrue(lowest < 0.25 * full, difficulty + ": it ran low: " + lowest);
      assertTrue(filled, difficulty + ": it filled up on the pad");
    }
  }

  /** A level of the Waves made a duel's: the same field, without the computer's ships. */
  private static LevelDef asDuel(LevelDef l) {
    return new LevelDef(
        l.formatVersion(),
        l.name(),
        l.width(),
        l.height(),
        l.walls(),
        l.bodies(),
        l.freeBodies(),
        l.spawns(),
        l.uniformGravity(),
        l.deadlyWalls(),
        l.description(),
        l.builder(),
        l.edge(),
        l.drag(),
        l.fuel(),
        List.of(MatchSetup.DUEL),
        l.gravityRole(),
        l.minView(),
        l.maxView(),
        l.gravityPoints(),
        l.pads(),
        l.zones(),
        l.gates(),
        l.turrets(),
        l.pickups(),
        l.containers(),
        l.mines(),
        List.of(),
        List.of(),
        List.of());
  }

  static LevelDef withSpawns(LevelDef l, List<SpawnDef> spawns) {
    return new LevelDef(
        l.formatVersion(),
        l.name(),
        l.width(),
        l.height(),
        l.walls(),
        l.bodies(),
        l.freeBodies(),
        spawns,
        l.uniformGravity(),
        l.deadlyWalls(),
        l.description(),
        l.builder(),
        l.edge(),
        l.drag(),
        l.fuel(),
        l.modes(),
        l.gravityRole(),
        l.minView(),
        l.maxView(),
        l.gravityPoints(),
        l.pads(),
        l.zones(),
        l.gates());
  }
}
