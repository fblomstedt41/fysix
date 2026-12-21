package net.force2dev.fysix2.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.ai.api.Bot;
import net.force2dev.fysix2.ai.api.Bots;
import net.force2dev.fysix2.format.api.GravityPointDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The levels of W5 give gravity the role their files state (FX_R01.08), and it shows when a ship is
 * flown there: the mine's pull is an obstacle, the bastions' shields a shelter, the planets of the
 * scarce race a sling, the well's fall a resource, the solar wind's planets an obstacle, and the
 * canal has no gravity at all. Each test places ships in a copy of the shipped level, whose walls,
 * bodies, gravity points, pads and zones are the level's own.
 */
class GravityRolesTest {

  /** A duel copy of a shipped level, with the given start points first. */
  private static LevelDef placed(LevelDef l, List<SpawnDef> first, List<GravityPointDef> points) {
    List<SpawnDef> spawns = new ArrayList<>(first);
    spawns.addAll(l.spawns());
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
        List.of("duel"),
        l.gravityRole(),
        l.minView(),
        l.maxView(),
        points,
        l.pads(),
        l.zones(),
        List.of());
  }

  private static LevelDef placed(LevelDef level, SpawnDef... first) {
    return placed(level, List.of(first), level.gravityPoints());
  }

  private static Simulation duel(LevelDef level) {
    return Simulations.create(DuelLevelsTest.setup(level, BotWorlds.modern(), 2));
  }

  private static List<SimEvent> step(Simulation sim, PlayerInput first, PlayerInput second) {
    List<SimEvent> events = new ArrayList<>();
    sim.step(new TickInput(sim.tick(), List.of(first, second), List.of()), events::add);
    return events;
  }

  @Test
  @Krav("FX_R01.08")
  void inTheMineAShipThatGivesNoGasFallsAndOneThatHoldsItsHeightBurnsFuel() throws IOException {
    LevelDef mine = DuelLevelsTest.level("levels/gruvan.json");
    assertEquals("obstacle", mine.gravityRole());
    // Two ships in the open air between the west ledge and the middle block.
    Simulation sim = duel(placed(mine, new SpawnDef(2000, 1000, 90), new SpawnDef(2400, 2000, 90)));
    double fuelBefore = sim.view().status(1).fuel();
    for (int t = 0; t < 20 * 120; t++) {
      // The second ship gives as much gas as the pull takes, and corrects toward its height.
      ShipState hover = sim.view().ship(1);
      double need = 50 + 2 * (2000 - hover.y()) - 2 * hover.velocityY();
      float gas = (float) StrictMath.max(0, StrictMath.min(1, need / 200));
      step(sim, PlayerInput.NONE, new PlayerInput(0f, gas, 0, (float) (StrictMath.PI / 2)));
    }
    ShipState fallen = sim.view().ship(0);
    assertTrue(fallen.y() < 600, "the ship without gas fell to the floor: " + fallen);
    assertEquals(sim.view().status(0).fuel(), fuelBefore, 1e-9, "and burnt nothing doing it");
    ShipState held = sim.view().ship(1);
    assertEquals(2000, held.y(), 50, "the other held its height: " + held);
    double burnt = fuelBefore - sim.view().status(1).fuel();
    assertTrue(burnt > 4, "a quarter of full gas for 20 s to stay up: " + burnt);
  }

  @Test
  @Krav("FX_R01.08")
  void inTheCaveAShipThatGivesNoGasFallsToTheFloorAndOneThatHoldsItsHeightBurnsFuel()
      throws IOException {
    LevelDef cave = DuelLevelsTest.level("levels/grottan.json");
    assertEquals("obstacle", cave.gravityRole());
    // Two ships in the open air of the cave, west and east of the pillar, below the icicles.
    Simulation sim = duel(placed(cave, new SpawnDef(2500, 2000, 90), new SpawnDef(4600, 2000, 90)));
    double fuelBefore = sim.view().status(1).fuel();
    String fellOn = "";
    for (int t = 0; t < 20 * 120; t++) {
      // The second ship gives as much gas as the pull takes, and corrects toward its height.
      ShipState hover = sim.view().ship(1);
      double need = 40 + 2 * (2000 - hover.y()) - 2 * hover.velocityY();
      float gas = (float) StrictMath.max(0, StrictMath.min(1, need / 200));
      for (SimEvent e :
          step(sim, PlayerInput.NONE, new PlayerInput(0f, gas, 0, (float) (StrictMath.PI / 2)))) {
        if (e instanceof SimEvent.Collided c
            && c.mover() == SimEvent.Mover.SHIP
            && c.moverIndex() == 0
            && fellOn.isEmpty()) {
          fellOn = c.surfaceId();
        }
      }
    }
    assertEquals("ram-nere", fellOn, "the ship without gas fell to the cave's floor");
    assertEquals(fuelBefore, sim.view().status(0).fuel(), 1e-9, "and burnt nothing doing it");
    ShipState held = sim.view().ship(1);
    assertEquals(2000, held.y(), 50, "the other held its height: " + held);
    double burnt = fuelBefore - sim.view().status(1).fuel();
    assertTrue(burnt > 3, "a fifth of full gas for 20 s to stay up: " + burnt);
  }

  @Test
  @Krav("FX_R01.08")
  void aShipOnABastionsPadIsShelteredFromShotsThatHitItWhenTheShieldIsGone() throws IOException {
    LevelDef bastions = DuelLevelsTest.level("levels/bastionerna.json");
    assertEquals("shelter", bastions.gravityRole());
    // The south-west bastion: its pad's top is 20 e above the rock at (2000, 2000).
    double cx = 2000;
    double cy = 2000;
    double[][] from = {
      {1300, 60},
      {-1300, 60},
      {1100, 1100},
      {-1100, 1100},
      {0, 1600},
      {600, 1500},
      {1500, 600},
      {1600, 300}
    };
    int sheltered = 0;
    int open = 0;
    for (boolean shield : new boolean[] {true, false}) {
      for (double[] f : from) {
        LevelDef level =
            placed(
                bastions,
                List.of(new SpawnDef(cx, cy + 27, 90), new SpawnDef(cx + f[0], cy + f[1], 0)),
                shield ? bastions.gravityPoints() : List.of());
        Simulation sim = duel(level);
        int hits = 0;
        // The first ship sits on the pad; the second aims straight at it and fires for 3 s.
        for (int t = 0; t < 6 * 120; t++) {
          ShipState target = sim.view().ship(0);
          ShipState shooter = sim.view().ship(1);
          float aim = (float) StrictMath.atan2(target.y() - shooter.y(), target.x() - shooter.x());
          int fire = t > 2 * 120 && t < 5 * 120 ? PlayerInput.BUTTON_FIRE : 0;
          for (SimEvent e : step(sim, PlayerInput.NONE, new PlayerInput(0f, 0f, fire, aim))) {
            if (e instanceof SimEvent.Damaged d && d.slot() == 0 && d.by() == 1) {
              hits++;
            }
          }
        }
        if (shield) {
          assertTrue(sim.view().ship(0).landed(), "the shield holds the first ship on the pad");
          sheltered += hits;
        } else {
          open += hits;
        }
      }
    }
    assertTrue(open >= 40, "without the shields the shots hit: " + open);
    assertTrue(sheltered * 4 <= open, "under the shield few do: " + sheltered + " against " + open);
  }

  @Test
  @Krav({"FX_R01.08", "FX_R03.09"})
  void withScarceFuelASlingRoundAPlanetGivesSpeedThatCostsNoFuel() throws IOException {
    LevelDef race = DuelLevelsTest.level("levels/snalskjutsen.json");
    assertEquals("sling", race.gravityRole());
    assertEquals(LevelDef.FUEL_SCARCE, race.fuel());
    // North-east of the western planet, pointing west: a short burn, then the engine is off.
    Simulation sim = duel(placed(race, new SpawnDef(5000, 4600, 180)));
    double fullTank = sim.view().status(0).fuel();
    double burnEnd = Double.NaN;
    double gain = 0;
    double enteredAt = Double.NaN;
    double leftAt = Double.NaN;
    double fuelAfterSling = Double.NaN;
    boolean inside = false;
    for (int t = 0; t < 15 * 120 && Double.isNaN(leftAt); t++) {
      boolean gas = t < 1.2 * 120;
      List<SimEvent> events =
          step(sim, new PlayerInput(0f, gas ? 1f : 0f, 0, Float.NaN), PlayerInput.NONE);
      if (!gas && Double.isNaN(burnEnd)) {
        burnEnd = sim.view().status(0).fuel();
      }
      ShipState ship = sim.view().ship(0);
      // The sling's near zone reaches three radii from the planet's centre.
      boolean near = StrictMath.hypot(ship.x() - 3500, ship.y() - 3500) < 3 * 450;
      if (near && !inside) {
        enteredAt = ship.speed();
      }
      for (SimEvent e : events) {
        if (e instanceof SimEvent.SlingBonus bonus && bonus.slot() == 0) {
          gain = bonus.gain();
          leftAt = ship.speed();
          fuelAfterSling = sim.view().status(0).fuel();
        }
      }
      inside = near;
    }
    assertTrue(gain > 30, "the sling gave speed: " + gain);
    assertTrue(leftAt > enteredAt + 30, "left faster than it came: " + enteredAt + " " + leftAt);
    assertEquals(burnEnd, fuelAfterSling, 1e-9, "the sling burnt no fuel");
    assertTrue(burnEnd < fullTank, "while the burn before it did");
  }

  /**
   * Flies a ship from a start point west with a burn of the given length, then without gas, until
   * it leaves a body's near zone with the sling's bonus.
   *
   * @return the bonus, or null when none came in 20 s
   */
  private static SimEvent.SlingBonus slungAfterABurn(LevelDef level, SpawnDef start, double burn) {
    Simulation sim = duel(placed(level, start));
    double burnEnd = Double.NaN;
    for (int t = 0; t < 20 * 120; t++) {
      boolean gas = t < burn * 120;
      List<SimEvent> events =
          step(sim, new PlayerInput(0f, gas ? 1f : 0f, 0, Float.NaN), PlayerInput.NONE);
      if (!gas && Double.isNaN(burnEnd)) {
        burnEnd = sim.view().status(0).fuel();
      }
      for (SimEvent e : events) {
        if (e instanceof SimEvent.SlingBonus bonus && bonus.slot() == 0) {
          assertEquals(burnEnd, sim.view().status(0).fuel(), 1e-9, "the sling burnt no fuel");
          return bonus;
        }
      }
    }
    return null;
  }

  @Test
  @Krav("FX_R01.08")
  void inTheTwinsAShipThatSwingsRoundAPlanetWithoutGasGetsTheSlingsSpeed() throws IOException {
    LevelDef twins = DuelLevelsTest.level("levels/tvillingarna.json");
    assertEquals("sling", twins.gravityRole());
    // North-east of the western planet, nose west: a short burn, then the pull swings it round.
    SimEvent.SlingBonus bonus = slungAfterABurn(twins, new SpawnDef(4300, 3800, 180), 1.2);
    assertTrue(bonus != null, "the ship was slung");
    assertEquals("väster", bonus.bodyId());
    assertTrue(bonus.gain() > 10, "a gain worth having: " + bonus.gain());
  }

  @Test
  @Krav("FX_R01.08")
  void inTheMoonRingAShipThatSwingsRoundThePlanetWithoutGasGetsTheSlingsSpeed() throws IOException {
    LevelDef ring = DuelLevelsTest.level("levels/manringen.json");
    assertEquals("sling", ring.gravityRole());
    // North-east of the planet in the middle, inside the moons' ring, nose west.
    SimEvent.SlingBonus bonus = slungAfterABurn(ring, new SpawnDef(7000, 6600, 180), 1.8);
    assertTrue(bonus != null, "the ship was slung");
    assertEquals("mitten", bonus.bodyId());
    assertTrue(bonus.gain() > 20, "a gain worth having: " + bonus.gain());
  }

  @Test
  @Krav("FX_R01.08")
  void roundThePlanetTheRacingBotGetsTheSlingBonusOnTheCourse() throws IOException {
    // The planet's reach covers the gates, so that the course itself is a sling (banor.md B3).
    LevelDef level = DuelLevelsTest.level("levels/runt-planeten.json");
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                BotWorlds.tuning(),
                BotWorlds.modern(),
                BotWorlds.weapons(),
                List.of(new Pilot(BotWorlds.fighter(), 0, 3)),
                0L,
                MatchSetup.RACE));
    Bot bot = Bots.racer();
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 180 * 120 && !sim.view().match().over(); t++) {
      sim.step(
          new TickInput(sim.tick(), List.of(bot.decide(sim.view(), 0)), List.of()), events::add);
    }
    assertTrue(sim.view().race(0).finished(), "the bot finished");
    long slings = events.stream().filter(SimEvent.SlingBonus.class::isInstance).count();
    assertTrue(slings >= 1, "slings on the way round: " + slings);
  }

  @Test
  @Krav("FX_R01.08")
  void theCanalHasNoGravityAnywhere() throws IOException {
    LevelDef canal = DuelLevelsTest.level("levels/kanalen.json");
    assertEquals("none", canal.gravityRole());
    Simulation sim = duel(placed(canal));
    for (double x = 0; x <= canal.width(); x += canal.width() / 40) {
      for (double y = 0; y <= canal.height(); y += canal.height() / 40) {
        Vec2 pull = sim.view().gravityAt(x, y);
        assertEquals(0.0, StrictMath.hypot(pull.x(), pull.y()), 0.0, "at " + x + ", " + y);
      }
    }
  }

  @Test
  @Krav("FX_R01.08")
  void inTheWellAShipThatOnlyFallsGainsSpeedForNothingAndKeepsItThroughTheBottom()
      throws IOException {
    LevelDef well = DuelLevelsTest.level("levels/brunnen.json");
    assertEquals("resource", well.gravityRole());
    assertEquals(LevelDef.EDGE_WRAP, well.edge());
    // In the western shaft, clear of the islands, nose down.
    Simulation sim = duel(placed(well, new SpawnDef(1150, 11500, -90)));
    double fuel = sim.view().status(0).fuel();
    double before = sim.view().ship(0).y();
    double speedThrough = Double.NaN;
    for (int t = 0; t < 40 * 120 && Double.isNaN(speedThrough); t++) {
      step(sim, PlayerInput.NONE, PlayerInput.NONE);
      ShipState ship = sim.view().ship(0);
      if (ship.y() > before + well.height() / 2) {
        speedThrough = ship.speed();
      }
      before = ship.y();
    }
    assertTrue(
        speedThrough > 400, "fell out at the bottom and came in at the top: " + speedThrough);
    assertEquals(fuel, sim.view().status(0).fuel(), 1e-9, "on no fuel at all");
  }

  @Test
  @Krav("FX_R01.08")
  void inTheSolarWindAShipThatTakesTheGateByAPlanetWithoutSteeringIsPulledIntoIt()
      throws IOException {
    LevelDef wind = DuelLevelsTest.level("levels/solvinden.json");
    assertEquals("obstacle", wind.gravityRole());
    // In the wind, on the line of the upper part of the gate beside the first planet.
    Simulation sim = duel(placed(wind, new SpawnDef(6000, 10700, 0)));
    String hit = "";
    for (int t = 0; t < 25 * 120 && hit.isEmpty(); t++) {
      for (SimEvent e : step(sim, PlayerInput.NONE, PlayerInput.NONE)) {
        if (e instanceof SimEvent.Collided c
            && c.mover() == SimEvent.Mover.SHIP
            && c.moverIndex() == 0) {
          hit = c.surfaceId();
        }
      }
    }
    assertEquals("glöden", hit, "carried by the wind and pulled into the planet");
  }
}
