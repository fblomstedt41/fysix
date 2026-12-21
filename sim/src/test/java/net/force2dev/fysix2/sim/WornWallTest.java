package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.sim.api.WornWall;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Walls that wear (FX_R07.07, docs/adr/0116): shots, blasts and ships wear a wall whose material
 * has a toughness, piece by piece, and what is worn away is open.
 */
class WornWallTest {

  /** Hull of each piece of the walls that wear here: two and a half cannon shots. */
  private static final double TOUGH = 25;

  private static final WallDef.Material WEARS = new WallDef.Material(1, 1, 1, TOUGH);

  private static final PlayerInput FIRE =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);

  /**
   * A wall 64 e wide and 160 high, on the squares of its pieces, whose left face is at x 704, ahead
   * of player 1, who points at it from x 500 along y 1000; player 2 is far away.
   */
  private static TestWorlds.Builder ahead(WallDef.Material material) {
    return TestWorlds.level(4000, 4000)
        .wall("klippa", material, 704, 912, 768, 912, 768, 1072, 704, 1072)
        .spawn(500, 1000, 0)
        .spawn(3800, 300, 180);
  }

  private static Simulation match(LevelDef level) {
    return Simulations.create(
        TestWorlds.match(level, TestWorlds.modern(), TestWorlds.fighter(), TestWorlds.fighter()));
  }

  private static List<SimEvent> run(Simulation sim, int ticks, PlayerInput first) {
    return TestWorlds.runAll(sim, ticks, List.of(first, PlayerInput.NONE));
  }

  private static List<SimEvent.BrokeOff> brokeOff(List<SimEvent> events) {
    return events.stream()
        .filter(SimEvent.BrokeOff.class::isInstance)
        .map(SimEvent.BrokeOff.class::cast)
        .toList();
  }

  @Test
  @Krav({"FX_R07.07", "FX_R07.03.05"})
  void shotsWearThePieceTheyStrikeUntilItBreaksOffAndThenTheOneBehind() {
    Simulation sim = match(ahead(WEARS).build());
    WornWall whole = sim.view().wornWalls().get(0);
    assertEquals(4 * 10, whole.pieces().size(), "16 e squares: four across, ten up");
    List<SimEvent> events = run(sim, 240, FIRE);
    List<SimEvent.BrokeOff> broken = brokeOff(events);
    assertTrue(broken.size() >= 2, "two seconds of fire: " + broken);
    // The piece struck first, then the one behind it, on the line of fire.
    assertEquals(
        new SimEvent.BrokeOff(broken.get(0).tick(), "klippa", 712, 1000, 16), broken.get(0));
    assertEquals(728, broken.get(1).x(), 1e-9);
    assertEquals(1000, broken.get(1).y(), 1e-9);
    // Three shots of ten break a piece of 25: none breaks before the third has struck.
    long shotsBefore =
        events.stream()
            .filter(e -> e instanceof SimEvent.Fired f && f.tick() < broken.get(0).tick())
            .count();
    assertTrue(shotsBefore >= 3, shotsBefore + " shots before the first piece broke off");
    WornWall worn = sim.view().wornWalls().get(0);
    assertEquals(40 - broken.size(), worn.pieces().size());
    assertEquals(0, worn.wall());
  }

  /** Fires until the match has fired that many more shots, then lets them all land. */
  private static List<SimEvent> fireShots(Simulation sim, int shots) {
    List<SimEvent> events = new ArrayList<>();
    while (events.stream().filter(SimEvent.Fired.class::isInstance).count() < shots) {
      events.addAll(run(sim, 1, FIRE));
    }
    events.addAll(run(sim, 120, PlayerInput.NONE));
    return events;
  }

  @Test
  @Krav("FX_R07.07")
  void twoShotsOfTenLeaveAPieceOf25StandingAndTheThirdBreaksIt() {
    Simulation sim = match(ahead(WEARS).build());
    assertEquals(List.of(), brokeOff(fireShots(sim, 2)), "20 of 25 worn");
    List<SimEvent.BrokeOff> third = brokeOff(fireShots(sim, 1));
    assertEquals(1, third.size(), "the third shot: " + third);
    assertEquals(712, third.get(0).x(), 1e-9);
    // A piece of 20 is worn to nothing by the second shot, and that breaks it.
    Simulation even = match(ahead(new WallDef.Material(1, 1, 1, 20)).build());
    assertEquals(List.of(), brokeOff(fireShots(even, 1)), "10 of 20 worn");
    assertEquals(1, brokeOff(fireShots(even, 1)).size(), "20 of 20 worn");
  }

  @Test
  @Krav("FX_R07.07")
  void aShotStoppedByABodyBeforeTheWallDoesNotWearIt() {
    // A small moon just before the face of a wall one shot breaks, nearer it than a shot goes in
    // a step (5 e): from places 0.4 e apart over a step, some shot meets moon and wall in the
    // same step.
    for (int k = 0; k < 13; k++) {
      LevelDef level =
          TestWorlds.level(4000, 4000)
              .wall(
                  "klippa",
                  new WallDef.Material(1, 1, 1, 5),
                  704,
                  912,
                  768,
                  912,
                  768,
                  1072,
                  704,
                  1072)
              .body("måne", 702, 1000, 1, 0, 2)
              .spawn(500 + 0.4 * k, 1000, 0)
              .spawn(3800, 300, 180)
              .build();
      Simulation sim = match(level);
      assertEquals(List.of(), brokeOff(fireShots(sim, 4)), "from x " + (500 + 0.4 * k));
    }
  }

  @Test
  @Krav("FX_R07.07")
  void aWornWallWearsTheSameInTwoRuns() {
    List<List<SimEvent.BrokeOff>> runs = new ArrayList<>();
    List<Long> sums = new ArrayList<>();
    for (int run = 0; run < 2; run++) {
      Simulation sim = match(ahead(WEARS).build());
      List<SimEvent> events = new ArrayList<>(run(sim, 120, FIRE));
      sim.step(
          new TickInput(
              sim.tick(),
              List.of(PlayerInput.NONE, PlayerInput.NONE),
              List.of(new Command.Explode(700, 960, 2500, 250))),
          events::add);
      events.addAll(run(sim, 120, TestWorlds.thrust()));
      runs.add(brokeOff(events));
      sums.add(sim.stateHash());
    }
    assertTrue(runs.get(0).size() > 3, runs.get(0).toString());
    assertEquals(runs.get(0), runs.get(1));
    assertEquals(sums.get(0), sums.get(1));
  }

  @Test
  @Krav("FX_R07.07")
  void aBlastWearsThePiecesWithinTheReachItHurtsIn() {
    Simulation sim = match(ahead(WEARS).build());
    List<SimEvent> events = new ArrayList<>();
    // Push 2500 at the wall's face: 50 at the centre, falling to nothing at a quarter of 250 e.
    sim.step(
        new TickInput(
            sim.tick(),
            List.of(PlayerInput.NONE, PlayerInput.NONE),
            List.of(new Command.Explode(704, 1000, 2500, 250))),
        events::add);
    List<SimEvent.BrokeOff> broken = brokeOff(events);
    assertFalse(broken.isEmpty());
    // Exactly the pieces whose square's nearest point lies within the half of 62.5 e where 50
    // falls to 25; among them some whose middle lies beyond it.
    List<String> expected = new ArrayList<>();
    for (int x = 712; x < 768; x += 16) {
      for (int y = 920; y < 1072; y += 16) {
        double dx = Math.max(0, Math.abs(x - 704) - 8);
        double dy = Math.max(0, Math.abs(y - 1000) - 8);
        if (Math.hypot(dx, dy) < 31.25) {
          expected.add(x + "," + y);
        }
      }
    }
    assertEquals(
        expected.stream().sorted().toList(),
        broken.stream().map(p -> (int) p.x() + "," + (int) p.y()).sorted().toList());
    assertTrue(
        broken.stream().anyMatch(p -> Math.hypot(p.x() - 704, p.y() - 1000) > 31.25),
        "a piece whose middle lies beyond the reach");
    assertTrue(
        broken.stream().anyMatch(p -> p.x() == 712 && p.y() == 1000), "the piece at the centre");
    assertEquals(40 - broken.size(), sim.view().wornWalls().get(0).pieces().size());
  }

  @Test
  @Krav("FX_R07.07")
  void aShipThatHitsAWallHardWearsIt() {
    Simulation sim = match(ahead(WEARS).build());
    // A second and a half at full thrust: well over the speed at which a wall hurts.
    List<SimEvent> events = run(sim, 240, TestWorlds.thrust());
    List<SimEvent.BrokeOff> broken = brokeOff(events);
    assertFalse(broken.isEmpty(), "the ship's crash broke a piece off");
    assertEquals(712, broken.get(0).x(), 1e-9);
    // A wall that does not wear is not worn by the same crash.
    Simulation hard = match(ahead(WallDef.Material.STANDARD).build());
    assertEquals(List.of(), brokeOff(run(hard, 240, TestWorlds.thrust())));
    assertEquals(List.of(), hard.view().wornWalls());
  }

  @Test
  @Krav("FX_R07.07")
  void whatIsWornAwayIsOpenAndTheShipFliesThroughTheHole() {
    // A wall one piece thick across the ship's way: it shoots a piece out, then flies through.
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .wall("skiva", WEARS, 704, 800, 720, 800, 720, 1200, 704, 1200)
            .spawn(500, 1000, 0)
            .spawn(3800, 300, 180)
            .build();
    Simulation sim = match(level);
    List<SimEvent.BrokeOff> broken = brokeOff(run(sim, 120, FIRE));
    assertEquals(1, broken.size(), "one piece on the line of fire: " + broken);
    assertEquals(24, sim.view().wornWalls().get(0).pieces().size());
    List<SimEvent> events = run(sim, 240, TestWorlds.thrust());
    assertTrue(sim.view().ship(0).x() > 760, "through the hole: " + sim.view().ship(0));
    assertTrue(
        events.stream()
            .noneMatch(
                e -> e instanceof SimEvent.Collided c && c.surface() == SimEvent.Surface.WALL),
        "it touched no wall on the way");
    // Without the hole it would have crashed into the wall.
    Simulation whole = match(level);
    run(whole, 240, TestWorlds.thrust());
    assertTrue(whole.view().ship(0).x() < 704, "stopped by the wall: " + whole.view().ship(0));
  }

  /**
   * Player 1 lands on a pillar of two pieces, beside a wall of rock that stands that far from it;
   * player 2, on a shelf below, shoots the pillar away from under it.
   */
  private static Simulation pillar(double besideGap) {
    double side = 1006 + besideGap;
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .uniformGravity(0, -100)
            .wall("pelare", WEARS, 992, 944, 1008, 944, 1008, 976, 992, 976)
            .wall("hylla", WallDef.Material.STANDARD, 980, 784, 1020, 784, 1020, 800, 980, 800)
            .wall(
                "sida",
                WallDef.Material.STANDARD,
                side,
                977,
                side + 40,
                977,
                side + 40,
                1100,
                side,
                1100)
            .spawn(1000, 983, 90)
            .spawn(1000, 807, 90)
            .build();
    Simulation sim = match(level);
    TestWorlds.runAll(sim, 120, List.of(PlayerInput.NONE, PlayerInput.NONE));
    assertTrue(sim.view().ship(0).landed(), "landed on the pillar: " + sim.view().ship(0));
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 600 && brokeOff(events).size() < 2; t++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(PlayerInput.NONE, FIRE)));
    }
    assertEquals(2, brokeOff(events).size(), "both pieces shot away: " + events.size());
    TestWorlds.runAll(sim, 60, List.of(PlayerInput.NONE, PlayerInput.NONE));
    return sim;
  }

  @Test
  @Krav("FX_R07.07")
  void aShipLandedOnAPieceThatBreaksOffFalls() {
    // With the rock beside it far off, and half an e beside it: a wall beside it holds it not up.
    for (double gap : new double[] {200, 0.5}) {
      Simulation sim = pillar(gap);
      assertFalse(sim.view().ship(0).landed(), gap + ": nothing under it: " + sim.view().ship(0));
      assertTrue(sim.view().ship(0).y() < 972, gap + ": it falls: " + sim.view().ship(0));
      assertTrue(sim.view().ship(1).landed(), "the other on its shelf: " + sim.view().ship(1));
    }
  }

  @Test
  @Krav("FX_R07.07")
  void aWallThatWearsPlaysAsItsOutlineUntilAPieceIsGone() {
    // A stone too slow to wear it bounces off the wall, across the line between two pieces, as
    // off a wall that does not wear, to the last bit.
    List<double[]> paths = new ArrayList<>();
    for (WallDef.Material material :
        List.of(WallDef.Material.STANDARD, new WallDef.Material(1, 1, 1, 1e5))) {
      Simulation sim =
          Simulations.create(
              ahead(material).free("sten", 650, 1008, 60, 0, 3, 2).build(), TestWorlds.tuning(), 1);
      double[] path = new double[600];
      for (int t = 0; t < 300; t++) {
        TestWorlds.step(sim);
        path[2 * t] = sim.view().freeBody(0).x();
        path[2 * t + 1] = sim.view().freeBody(0).y();
      }
      paths.add(path);
    }
    assertTrue(paths.get(0)[0] < paths.get(0)[598], "it went on");
    for (int i = 0; i < 600; i++) {
      assertEquals(paths.get(0)[i], paths.get(1)[i], 0, "at " + i);
    }
  }

  @Test
  void wallsThatWearOverTooManySquaresAreAnError() {
    // 128 by 128 squares of 16 e is the most; one more row is too many.
    String problem =
        "the walls that wear cover 16512 squares of 16 e; at most 16384 are followed: make them"
            + " smaller or give fewer of them a toughness";
    LevelDef most =
        TestWorlds.level(4000, 4000)
            .wall("stor", WEARS, 1024, 1024, 3071, 1024, 3071, 3071, 1024, 3071)
            .spawn(500, 500, 0)
            .build();
    assertEquals(List.of(), Simulations.check(most, TestWorlds.tuning(), 1));
    LevelDef over =
        TestWorlds.level(4000, 4000)
            .wall("stor", WEARS, 1024, 1024, 3071, 1024, 3071, 3087, 1024, 3087)
            .spawn(500, 500, 0)
            .build();
    assertTrue(
        Simulations.check(over, TestWorlds.tuning(), 1).contains(problem),
        Simulations.check(over, TestWorlds.tuning(), 1).toString());
  }

  @Test
  @Krav("FX_R07.07")
  void aBeamWearsTheWallItEndsOnAndAStoneThatHitsItHardDoesToo() {
    // A laser of 40 breaks a piece of 25 with one beam.
    ShipDef fighter = TestWorlds.fighter();
    ShipDef lasered =
        new ShipDef(
            fighter.formatVersion(),
            fighter.id(),
            fighter.shape(),
            fighter.radius(),
            fighter.mass(),
            fighter.engineForce(),
            fighter.turnRate(),
            fighter.hull(),
            fighter.shield(),
            fighter.shieldDelay(),
            fighter.shieldRate(),
            200,
            fighter.energyRate(),
            fighter.fuel(),
            fighter.fuelMass(),
            List.of("laser"),
            fighter.equipment(),
            java.util.Map.of());
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                ahead(WEARS).build(),
                TestWorlds.tuning(),
                TestWorlds.modern(),
                List.of(TestWorlds.cannon(), TestWorlds.laser()),
                List.of(new Pilot(lasered, 0, 3, Ability.NONE), new Pilot(fighter, 1, 3)),
                0L));
    List<SimEvent> events = run(sim, 1, FIRE);
    assertTrue(events.stream().anyMatch(SimEvent.Beamed.class::isInstance));
    assertEquals(List.of(712.0), brokeOff(events).stream().map(SimEvent.BrokeOff::x).toList());
    // A stone at 400 e/s: 320 over the threshold, 160 of harm, as a ship would take it.
    Simulation stone =
        Simulations.create(
            ahead(WEARS).free("sten", 600, 1000, 400, 0, 5, 50).build(), TestWorlds.tuning(), 1);
    List<SimEvent.BrokeOff> broken = brokeOff(TestWorlds.coast(stone, 60));
    assertEquals(1, broken.size(), broken.toString());
    assertEquals(712, broken.get(0).x(), 1e-9);
    // At 70 e/s, under the speed at which a wall hurts, it wears nothing.
    Simulation soft =
        Simulations.create(
            ahead(WEARS).free("sten", 600, 1000, 70, 0, 5, 50).build(), TestWorlds.tuning(), 1);
    List<SimEvent> touched = TestWorlds.coast(soft, 240);
    assertTrue(touched.stream().anyMatch(SimEvent.Collided.class::isInstance), "it hit the wall");
    assertEquals(List.of(), brokeOff(touched));
  }

  @Test
  @Krav("FX_R07.07")
  void theHullLeftInAWallIsPartOfTheStateSum() {
    // One shot that wears a piece without breaking it, into two walls that wear and differ only by
    // one point of toughness: the shot is spent the same way, and what tells the two worlds apart
    // is the hull left in the piece it hit.
    List<Long> sums = new ArrayList<>();
    for (WallDef.Material material : List.of(WEARS, new WallDef.Material(1, 1, 1, TOUGH + 1))) {
      Simulation sim = match(ahead(material).build());
      run(sim, 1, FIRE);
      List<SimEvent> events = run(sim, 120, PlayerInput.NONE);
      assertEquals(List.of(), brokeOff(events));
      sums.add(sim.stateHash());
    }
    assertNotEquals(sums.get(0), sums.get(1));
  }
}
