package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.PadDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** How a level's world behaves: drag, its edge, and its fuel (W5, FX_R07.01). */
class LevelWorldTest {

  private static final List<PlayerInput> IDLE = List.of(PlayerInput.NONE);
  private static final List<PlayerInput> GAS = List.of(TestWorlds.thrust());

  /** The fighter's tank, and the fuel its engine burns per second at full gas. */
  private static final double TANK = 100;

  /** The tank a level with scarce fuel gives: fuel.scarceShare 0.3 of it. */
  private static final double SCARCE = TANK * 0.3;

  private static final double ENGINE_RATE = 1;

  private static Simulation one(TestWorlds.Builder level) {
    return Simulations.create(
        new MatchSetup(
            level.build(),
            TestWorlds.tuning(),
            TestWorlds.modern(),
            List.of(TestWorlds.cannon()),
            List.of(new Pilot(TestWorlds.fighter(), 0, 3)),
            0L));
  }

  private static List<SimEvent> run(Simulation sim, int ticks, List<PlayerInput> inputs) {
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < ticks; t++) {
      events.addAll(TestWorlds.runAll(sim, 1, inputs));
    }
    return events;
  }

  @Test
  @Krav({"FX_R04.16", "FX_R05.02"})
  void dragSlowsEverythingInFlightByItsSharePerSecondAndNoneMeansNone() {
    for (double drag : new double[] {0, 0.5}) {
      Simulation sim =
          one(
              TestWorlds.level(100_000, 100_000)
                  .spawn(10_000, 10_000, 0)
                  .free(new FreeBodyDef("sten", 50_000, 50_000, 200, 0, 10, 50))
                  .drag(drag));
      run(sim, 1, List.of(new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN)));
      double shot = sim.view().shot(0).velocityX();
      run(sim, 120, IDLE);
      // The stone has felt the drag in all 121 steps.
      double keep = Math.exp(-drag * 121 / 120);
      assertEquals(200 * keep, sim.view().freeBody(0).velocityX(), 1e-6, "the stone at " + drag);
      // The shot was slowed for every step after the one it was fired in.
      assertEquals(
          shot * Math.exp(-drag * 120.0 / 120),
          sim.view().shot(0).velocityX(),
          1e-6,
          "the shot at " + drag);
    }
  }

  @Test
  @Krav("FX_R07.05")
  void anEdgeThatIsAWallStopsAShipAtTheEdgeOfTheField() {
    // A ship drifting left at 300 e/s, 100 e from the left edge, in a field with no walls of its
    // own.
    Simulation sim =
        one(TestWorlds.level(5000, 5000).spawn(100, 2500, 180).edge(LevelDef.EDGE_WALL));
    List<SimEvent> events = run(sim, 240, GAS);
    assertTrue(
        events.stream()
            .anyMatch(
                e ->
                    e instanceof SimEvent.Collided c
                        && c.surface() == SimEvent.Surface.WALL
                        && c.surfaceId().equals("kant-vänster")),
        "it hit the wall at the edge");
    assertTrue(sim.view().ship(0).x() > 0, "and stayed in the field: " + sim.view().ship(0).x());
    assertEquals(4, sim.view().walls().size(), "the four walls round the field are walls");
  }

  @Test
  @Krav("FX_R07.05")
  void anEdgeThatWrapsLetsAShipOutOnOneSideAndInOnTheOther() {
    Simulation sim =
        one(TestWorlds.level(5000, 5000).spawn(100, 2500, 180).edge(LevelDef.EDGE_WRAP));
    double before = sim.view().ship(0).y();
    run(sim, 120, GAS);
    double x = sim.view().ship(0).x();
    assertTrue(x > 4000 && x < 5000, "it came in on the right: " + x);
    assertEquals(before, sim.view().ship(0).y(), 1e-9, "at the same height");
    assertTrue(sim.view().ship(0).velocityX() < 0, "still flying left");
    assertEquals(0, sim.view().walls().size(), "no walls round the field");
  }

  @Test
  @Krav({"FX_R04.19", "FX_R07.05"})
  void whatWouldWrapIntoAWallIsHeldBackAtTheEdgeInstead() {
    // A floor on the bottom edge, and a ceiling 7 e below the top edge, straight above it: the
    // seam check passes for a ship (closed on both sides), but a stone in the thin band above the
    // ceiling, rising, would come in inside the floor (flight lab W5, round 2, D1).
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .edge(LevelDef.EDGE_WRAP)
            .box("golv", 1000, 0, 2000, 300)
            .box("tak", 1000, 3700, 2000, 3993)
            .spawn(3000, 2000, 0)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    sim.step(
        new TickInput(
            sim.tick(),
            List.of(PlayerInput.NONE),
            List.of(new Command.SpawnFreeBody(1500, 3998, 0, 60, 2, 1))),
        event -> {});
    for (int t = 0; t < 120; t++) {
      sim.step(new TickInput(sim.tick(), List.of(PlayerInput.NONE), List.of()), event -> {});
      FreeBodyState stone = sim.view().freeBody(0);
      assertTrue(stone.y() > 3990, "held on its own side of the edge, not wrapped: " + stone);
    }
    assertTrue(sim.view().freeBody(0).velocityY() <= 0, "turned back at the edge");
  }

  @Test
  @Krav("FX_R07.05")
  void beyondASoftEdgeAGrowingPullBringsTheShipBack() {
    Simulation sim =
        one(TestWorlds.level(5000, 5000).spawn(100, 2500, 180).edge(LevelDef.EDGE_SOFT));
    // Out at full gas for a second, then hands off.
    run(sim, 120, GAS);
    double out = sim.view().ship(0).x();
    assertTrue(out < 0, "it went beyond the edge: " + out);
    double deepest = out;
    for (int t = 0; t < 120 * 20 && sim.view().ship(0).x() < 0; t++) {
      run(sim, 1, IDLE);
      deepest = Math.min(deepest, sim.view().ship(0).x());
    }
    assertTrue(sim.view().ship(0).x() >= 0, "the pull brought it back in");
    assertTrue(deepest > -2000, "before it went far: " + deepest);
    assertEquals(0, sim.view().walls().size(), "no walls round the field");
  }

  @Test
  @Krav("FX_R07.05")
  void beyondASoftEdgeThePullGrowsWithTheDistanceOut() {
    Simulation sim =
        one(TestWorlds.level(5000, 5000).spawn(100, 2500, 180).edge(LevelDef.EDGE_SOFT));
    run(sim, 120, GAS);
    double push = TestWorlds.tuning().value("edge.softPush");
    double dt = 1.0 / SimConstants.TICKS_PER_SECOND;
    // Coasting out and back: each step's change of speed over the depth is the same everywhere,
    // edge.softPush, so the pull at twice the depth is twice as strong.
    double shallow = Double.NaN;
    double deep = Double.NaN;
    for (int t = 0; t < 120 * 20 && sim.view().ship(0).x() < 0; t++) {
      double vx = sim.view().ship(0).velocityX();
      run(sim, 1, IDLE);
      double depth = -sim.view().ship(0).x();
      if (depth > 10) {
        double pull = (sim.view().ship(0).velocityX() - vx) / dt;
        assertEquals(push * depth, pull, push * depth * 1e-9, "at " + depth + " e out");
        shallow = Double.isNaN(shallow) || depth < shallow ? depth : shallow;
        deep = Double.isNaN(deep) || depth > deep ? depth : deep;
      }
    }
    assertTrue(deep > 2 * shallow, "measured from " + shallow + " to " + deep + " e out");
  }

  @Test
  @Krav({"FX_R03.15", "FX_R03.09"})
  void theEngineBurnsFuelByItsGasAndADryEngineGivesNothing() {
    Simulation sim =
        one(TestWorlds.level(100_000, 100_000).spawn(10_000, 50_000, 0).fuel(LevelDef.FUEL_PLENTY));
    assertEquals(TANK, sim.view().status(0).fuel());
    run(sim, 120, GAS);
    assertEquals(TANK - ENGINE_RATE, sim.view().status(0).fuel(), 1e-9, "a second at full gas");
    run(sim, 120, List.of(new PlayerInput(0f, 0.5f, 0, Float.NaN)));
    assertEquals(TANK - 1.5 * ENGINE_RATE, sim.view().status(0).fuel(), 1e-9, "a second at half");
    run(sim, 120, IDLE);
    assertEquals(TANK - 1.5 * ENGINE_RATE, sim.view().status(0).fuel(), 1e-9, "none without gas");
    // Burn the rest, then the gas does nothing.
    run(sim, (int) (120 * (TANK - 1.5)) + 2, GAS);
    assertEquals(0, sim.view().status(0).fuel(), 1e-9);
    double speed = sim.view().ship(0).velocityX();
    run(sim, 120, GAS);
    assertEquals(speed, sim.view().ship(0).velocityX(), 1e-9, "a dry engine pushes nothing");
    assertEquals(0f, sim.view().ship(0).thrust(), "and gives no exhaust");
  }

  @Test
  @Krav("FX_R03.09")
  void unlimitedFuelNeverRunsOutAndScarceFuelIsAShareOfTheTank() {
    Simulation unlimited =
        one(
            TestWorlds.level(100_000, 100_000)
                .spawn(10_000, 50_000, 0)
                .fuel(LevelDef.FUEL_UNLIMITED));
    run(unlimited, 120 * 5, GAS);
    assertEquals(TANK, unlimited.view().status(0).fuel(), "unlimited: never burnt");
    Simulation scarce =
        one(TestWorlds.level(100_000, 100_000).spawn(10_000, 50_000, 0).fuel(LevelDef.FUEL_SCARCE));
    // fuel.scarceShare 0.3 of the tank.
    assertEquals(0.3 * TANK, scarce.view().status(0).fuel(), 1e-9, "scarce");
  }

  @Test
  @Krav("FX_R03.09")
  void aShipComesBackWithTheShareOfATankItStartedWith() {
    // Scarce fuel, and a deadly wall right in front: the ship dies at once and comes back.
    Simulation sim =
        one(
            TestWorlds.level(100_000, 100_000)
                .spawn(10_000, 50_000, 0)
                .wall("w", 10_020, 49_000, 10_100, 49_000, 10_100, 51_000, 10_020, 51_000)
                .deadlyWalls()
                .fuel(LevelDef.FUEL_SCARCE));
    run(sim, 60, GAS);
    assertTrue(sim.view().status(0).destroyed(), "into the wall");
    for (int t = 0; t < 120 * 5 && sim.view().status(0).destroyed(); t++) {
      run(sim, 1, IDLE);
    }
    assertEquals(0.3 * TANK, sim.view().status(0).fuel(), 1e-9, "back with the scarce share");
  }

  /** A stone flying at a tall wall to its right, at an angle: what comes back off the wall. */
  private static double[] offWall(WallDef.Material material) {
    Simulation sim =
        one(
            TestWorlds.level(100_000, 100_000)
                .spawn(10_000, 10_000, 0)
                .wall("w", material, 50_100, 40_000, 50_200, 40_000, 50_200, 60_000, 50_100, 60_000)
                .free(new FreeBodyDef("sten", 50_000, 50_000, 200, 100, 10, 50)));
    run(sim, 120, IDLE);
    return new double[] {sim.view().freeBody(0).velocityX(), sim.view().freeBody(0).velocityY()};
  }

  @Test
  @Krav({"FX_R07.06", "FX_R07.03.05", "FX_R04.19"})
  void aWallsMaterialSetsHowMuchBouncesBackAndHowMuchItRubsOff() {
    double[] standard = offWall(WallDef.Material.STANDARD);
    double[] rubber = offWall(new WallDef.Material(1.8, 1, 1));
    double[] ice = offWall(new WallDef.Material(1, 0, 1));
    // wall.restitution 0.5: half of the 200 e/s toward the wall comes back; rubber 0.9 of it.
    assertEquals(-100, standard[0], 1e-6, "standard");
    assertEquals(-180, rubber[0], 1e-6, "rubber");
    // Ice takes nothing of the 100 e/s along it; the standard wall takes some.
    assertEquals(100, ice[1], 1e-6, "ice keeps the speed along the wall");
    assertTrue(standard[1] < 100, "the standard wall rubs some off: " + standard[1]);
  }

  @Test
  @Krav({"FX_R07.06", "FX_R07.03.05"})
  void aWallsMaterialSetsHowMuchAHardContactHurts() {
    double[] hurt = new double[2];
    // Twice as hurtful: still within the ship's 150 of shield and hull.
    double[] factors = {1, 2};
    for (int k = 0; k < 2; k++) {
      // The ship drifts at 180 e/s into a wall 100 e ahead: 100 e/s over the threshold of 80.
      Simulation sim =
          one(
              TestWorlds.level(100_000, 100_000)
                  .spawn(10_000, 50_000, 0)
                  .wall(
                      "w",
                      new WallDef.Material(1, 1, factors[k]),
                      10_106,
                      49_000,
                      10_200,
                      49_000,
                      10_200,
                      51_000,
                      10_106,
                      51_000));
      // Give the ship its speed with the engine, then let it drift.
      List<SimEvent> events = new ArrayList<>();
      for (int t = 0;
          t < 240 && events.stream().noneMatch(SimEvent.Damaged.class::isInstance);
          t++) {
        events.addAll(TestWorlds.runAll(sim, 1, sim.view().ship(0).speed() < 180 ? GAS : IDLE));
      }
      SimEvent.Damaged damaged =
          events.stream()
              .filter(SimEvent.Damaged.class::isInstance)
              .map(SimEvent.Damaged.class::cast)
              .findFirst()
              .orElseThrow();
      hurt[k] = damaged.shieldLoss() + damaged.hullLoss();
    }
    assertEquals(2 * hurt[0], hurt[1], 1e-6, "twice the damage: " + hurt[0] + ", " + hurt[1]);
  }

  @Test
  @Krav({"FX_R07.03.03", "FX_R04.07"})
  void aGravityPointPullsOrPushesWithoutABodyAndFadesToNothingAtItsRange() {
    Simulation sim =
        one(
            TestWorlds.level(100_000, 100_000)
                .spawn(10_000, 10_000, 0)
                .point("drar", 50_000, 50_000, 100, 50, 2000)
                .point("stöter", 80_000, 50_000, 100, -50, 2000)
                .free(new FreeBodyDef("sten", 49_500, 50_000, 300, 0, 5, 10)));
    var view = sim.view();
    // Within the core the full strength, toward the point; beyond it the square of the distance.
    assertEquals(50, view.gravityAt(49_950, 50_000).x(), 1e-9, "in the core");
    assertEquals(50 * (100.0 / 300) * (100.0 / 300), view.gravityAt(49_700, 50_000).x(), 1e-9);
    assertEquals(0, view.gravityAt(49_700, 50_000).y(), 1e-9);
    // A negative strength pushes away.
    assertEquals(-50, view.gravityAt(79_950, 50_000).x(), 1e-9, "pushed away, to the left");
    // Over the last fifth of the range it fades smoothly: at 1900 e, a quarter of the way in.
    double fade = 0.25 * 0.25 * (3 - 2 * 0.25);
    assertEquals(
        50 * (100.0 / 1900) * (100.0 / 1900) * fade,
        view.gravityAt(48_100, 50_000).x(),
        1e-12,
        "fading");
    // Nothing at and beyond the range.
    assertEquals(0, view.gravityAt(47_900, 50_000).x(), 1e-12);
    // There is nothing to hit: a stone flies straight through the point and out the other side.
    List<SimEvent> events = run(sim, 120 * 4, IDLE);
    assertTrue(sim.view().freeBody(0).x() > 50_200, "through: " + sim.view().freeBody(0).x());
    assertTrue(events.stream().noneMatch(SimEvent.Collided.class::isInstance), "no contact");
  }

  /**
   * A fighter dropped from 500 e onto a pad in a pull of 40 e/s² downward: it hits at 200 e/s,
   * loses its shield and 10 of its hull, bounces and comes to rest on the pad.
   */
  private static Simulation onPad(int team, String... services) {
    return one(
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 50_506, 90)
            .uniformGravity(0, -40)
            .pad("platta", 10_000, 50_000, 200, team, services)
            .fuel(LevelDef.FUEL_SCARCE));
  }

  @Test
  @Krav({"FX_R02.12", "FX_R07.03.08", "FX_R07.08", "FX_R03.15", "FX_R03.08"})
  void aShipLandedOnAPadOfItsTeamIsFilledUpAndMended() {
    Simulation sim = onPad(0, PadDef.FUEL, PadDef.REPAIR);
    for (int t = 0; t < 120 * 20 && !sim.view().ship(0).landed(); t++) {
      run(sim, 1, IDLE);
    }
    assertTrue(sim.view().ship(0).landed(), "it came to rest on the pad");
    double fuel = sim.view().status(0).fuel();
    double hull = sim.view().status(0).hull();
    assertTrue(hull < 100, "the drop hurt the hull: " + hull);
    run(sim, 120, IDLE);
    // pad.fuelRate 25 and pad.repairRate 20 per second.
    assertEquals(StrictMath.min(SCARCE, fuel + 25), sim.view().status(0).fuel(), 1e-6, "filled");
    assertEquals(StrictMath.min(100, hull + 20), sim.view().status(0).hull(), 1e-6, "mended");
    run(sim, 120 * 10, IDLE);
    // On a level with scarce fuel the pad fills the scarce tank, not the class's (banor.md B4).
    assertEquals(SCARCE, sim.view().status(0).fuel(), 1e-9, "the level's tank and no more");
    assertEquals(100, sim.view().status(0).hull(), 1e-9, "a whole hull and no more");
  }

  @Test
  @Krav({"FX_R07.08", "FX_R07.03.08", "FX_R03.15"})
  void aPadOfAnotherTeamServesNothingAndAPadOpenToAllServesEveryone() {
    for (int team : new int[] {1, -1}) {
      Simulation sim = onPad(team, PadDef.FUEL);
      // A quarter second of gas on the way, so that the scarce tank has room to be filled.
      run(sim, 30, GAS);
      // The fuel just before it touches down: an open pad starts filling in that very step.
      double fuel = sim.view().status(0).fuel();
      for (int t = 0; t < 120 * 20 && !sim.view().ship(0).landed(); t++) {
        fuel = sim.view().status(0).fuel();
        run(sim, 1, IDLE);
      }
      assertTrue(SCARCE - fuel > 0.2, "room in the tank: " + fuel);
      run(sim, 120, IDLE);
      double gained = sim.view().status(0).fuel() - fuel;
      assertEquals(team < 0 ? SCARCE - fuel : 0, gained, 1e-6, "team " + team);
    }
  }

  @Test
  @Krav({"FX_R07.03.08", "FX_R02.10"})
  void aShipComesBackOnTheCheckpointPadItLastLandedOn() {
    Simulation sim =
        one(
            TestWorlds.level(100_000, 100_000)
                .spawn(10_000, 50_020, 90)
                .uniformGravity(0, -40)
                .pad("kontroll", 10_000, 50_000, 200, -1, PadDef.CHECKPOINT)
                .wall("w", 10_150, 49_950, 10_250, 49_950, 10_250, 50_400, 10_150, 50_400)
                .deadlyWalls());
    for (int t = 0; t < 120 * 5 && !sim.view().ship(0).landed(); t++) {
      run(sim, 1, IDLE);
    }
    assertTrue(sim.view().ship(0).landed(), "on the checkpoint");
    run(sim, 2, IDLE);
    // Off to the deadly wall just to the right, at full gas, nose up and to the right.
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 120 * 10 && !sim.view().status(0).destroyed(); t++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(new PlayerInput(0f, 1f, 0, 0.6f))));
    }
    assertTrue(sim.view().status(0).destroyed(), "into the deadly wall");
    for (int t = 0; t < 120 * 5 && sim.view().status(0).destroyed(); t++) {
      events.addAll(TestWorlds.runAll(sim, 1, IDLE));
    }
    SimEvent.Respawned back =
        events.stream()
            .filter(SimEvent.Respawned.class::isInstance)
            .map(SimEvent.Respawned.class::cast)
            .findFirst()
            .orElseThrow();
    assertEquals(-1, back.spawn(), "not at a start point");
    assertEquals(10_000, back.x(), 1e-9, "on the pad");
    assertTrue(back.y() > 50_000 && back.y() < 50_010, "just above its top: " + back.y());
  }

  @Test
  @Krav({"FX_R07.03.09", "FX_R04.16", "FX_R05.02"})
  void aZonePullsAndCarriesWhatIsInsideItAndNothingOutside() {
    Simulation sim =
        one(
            TestWorlds.level(100_000, 100_000)
                .spawn(10_000, 10_000, 0)
                .zone(
                    "ström",
                    40_000,
                    40_000,
                    60_000,
                    60_000,
                    new Point(0, -30),
                    1,
                    new Point(100, 0),
                    0,
                    false)
                .free(new FreeBodyDef("i", 50_000, 50_000, 0, 0, 5, 10))
                .free(new FreeBodyDef("ute", 30_000, 50_000, 0, 0, 5, 10)));
    assertEquals(-30, sim.view().gravityAt(50_000, 50_000).y(), 1e-9, "the zone's pull inside");
    assertEquals(0, sim.view().gravityAt(30_000, 50_000).y(), 1e-9, "none outside");
    run(sim, 240, IDLE);
    // Two seconds of drag 1 toward a current of 100 e/s: 100 (1 - e^-2) along it.
    assertEquals(100 * (1 - Math.exp(-2)), sim.view().freeBody(0).velocityX(), 0.5, "carried");
    assertEquals(0, sim.view().freeBody(1).velocityX(), 1e-12, "outside, nothing");
    // Pulled down by 30 e/s² through a drag of 1: falling toward 30 e/s, 26 after two seconds.
    double down = sim.view().freeBody(0).velocityY();
    assertTrue(down < -20 && down > -30, "and pulled down: " + down);
  }

  @Test
  @Krav("FX_R07.03.09")
  void aZoneHurtsAShipInsideItAndCanForbidFiring() {
    Point none = new Point(0, 0);
    Simulation sim =
        one(
            TestWorlds.level(100_000, 100_000)
                .spawn(10_000, 10_000, 0)
                .zone("syra", 9_000, 9_000, 11_000, 11_000, none, 0, none, 10, true));
    List<SimEvent> events =
        run(sim, 120, List.of(new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN)));
    double lost =
        events.stream()
            .filter(e -> e instanceof SimEvent.Damaged d && d.cause() == SimEvent.DamageCause.ZONE)
            .mapToDouble(
                e -> ((SimEvent.Damaged) e).shieldLoss() + ((SimEvent.Damaged) e).hullLoss())
            .sum();
    assertEquals(10, lost, 1e-6, "ten a second");
    assertEquals(0, events.stream().filter(SimEvent.Fired.class::isInstance).count(), "no shot");
  }
}
