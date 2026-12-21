package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.ShotState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A ship brought back on an empty tank is put at its start point in the middle of a step. It did
 * not fly there: it arrives at rest, lets go of its tether, and nothing on the straight way from
 * where it was to its start point meets it, neither what it dropped, nor a shot in flight, nor a
 * loose object (flight-lab judge W8, round 2, B2; docs/adr/0090). Nor did it pass a body: it makes
 * no aerobatics and earns no slingshot bonus on the way (round 3, N12). A team mode, a race and the
 * Waves bring a ship back the same way.
 */
class BroughtBackDryTest {

  private static final double DT = 1.0 / 120;
  private static final PlayerInput GAS = new PlayerInput(0f, 1f, 0, Float.NaN);
  private static final PlayerInput HOOK =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_TETHER, Float.NaN);
  private static final PlayerInput FIRE =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);

  /** Ship 0's start point on the open levels, facing right, the way it flies off. */
  private static final double HOME_X = 1000;

  private static final double HOME_Y = 2000;

  /** Ship 0's start point on the floor, its nose 15° right of straight up. */
  private static final double FLOOR_X = 1000;

  private static final double FLOOR_Y = 107;

  /** Steps once, with inputs for the first slots and none for the rest. */
  private static List<SimEvent> step(Simulation sim, PlayerInput... first) {
    List<PlayerInput> inputs = new ArrayList<>();
    for (int i = 0; i < sim.view().shipCount(); i++) {
      inputs.add(i < first.length ? first[i] : PlayerInput.NONE);
    }
    List<SimEvent> events = new ArrayList<>();
    sim.step(new TickInput(sim.tick(), inputs, List.of()), events::add);
    return events;
  }

  /** Full gas for ship 0 until its tank is empty. */
  private static void burnTheTank(Simulation sim) {
    for (int t = 0; t < 120 * 5 && sim.view().status(0).fuel() > 0; t++) {
      step(sim, GAS);
    }
    assertEquals(0, sim.view().status(0).fuel(), "an empty tank");
  }

  /**
   * The world just before the step in which ship 0 came back, and what happened in that step.
   *
   * @param tick the step it came back in
   * @param ship ship 0 just before it
   * @param tethers how many tethers held something just before it
   * @param loose the loose objects just before it
   * @param shots the shots in flight just before it
   * @param events what happened in it
   */
  private record Back(
      long tick,
      ShipState ship,
      int tethers,
      List<FreeBodyState> loose,
      List<ShotState> shots,
      List<SimEvent> events) {

    FreeBodyState looseBefore(String id) {
      return loose.stream().filter(f -> f.id().equals(id)).findFirst().orElseThrow();
    }
  }

  /** Steps with no input until ship 0 is brought back, at most a number of steps. */
  private static Back untilBack(Simulation sim, int most) {
    for (int t = 0; t < most; t++) {
      long tick = sim.tick();
      ShipState ship = sim.view().ship(0);
      int tethers = sim.view().tethers().size();
      List<FreeBodyState> loose = new ArrayList<>();
      for (int f = 0; f < sim.view().freeBodyCount(); f++) {
        loose.add(sim.view().freeBody(f));
      }
      List<ShotState> shots = new ArrayList<>();
      for (int s = 0; s < sim.view().shotCount(); s++) {
        shots.add(sim.view().shot(s));
      }
      List<SimEvent> events = step(sim);
      if (events.stream().anyMatch(e -> e instanceof SimEvent.Respawned r && r.slot() == 0)) {
        return new Back(tick, ship, tethers, loose, shots, events);
      }
    }
    throw new AssertionError("ship 0 never came back");
  }

  private static FreeBodyState loose(Simulation sim, String id) {
    for (int f = 0; f < sim.view().freeBodyCount(); f++) {
      if (sim.view().freeBody(f).id().equals(id)) {
        return sim.view().freeBody(f);
      }
    }
    throw new AssertionError(id + " is not in the world");
  }

  /** How far a point is from the straight way between two places. */
  private static double fromTheWay(
      double px, double py, double ax, double ay, double bx, double by) {
    double dx = bx - ax;
    double dy = by - ay;
    double s = ((px - ax) * dx + (py - ay) * dy) / (dx * dx + dy * dy);
    s = StrictMath.max(0, StrictMath.min(1, s));
    return StrictMath.hypot(px - (ax + s * dx), py - (ay + s * dy));
  }

  /**
   * Ship 0, which was far from its start point, is there and at rest after the step it came back
   * in, and met nothing in that step; and something of a radius lay across the straight way it did
   * not fly.
   */
  private static void broughtHomeAtRest(
      Simulation sim, Back back, double x, double y, double px, double py, double r, String what) {
    ShipState was = back.ship();
    assertTrue(
        StrictMath.hypot(was.x() - x, was.y() - y) > 30,
        what + ": it was far from its start point: " + was);
    assertTrue(
        fromTheWay(px, py, was.x(), was.y(), x, y) < was.radius() + r,
        what + ": it lay across the way home, at (" + px + ", " + py + "), from " + was);
    ShipState ship = sim.view().ship(0);
    assertEquals(x, ship.x(), 1e-9, what + ": at its start point: " + ship);
    assertEquals(y, ship.y(), 1e-9, what + ": at its start point: " + ship);
    assertEquals(0, ship.velocityX(), 1e-9, what + ": at rest: " + ship);
    assertEquals(0, ship.velocityY(), 1e-9, what + ": at rest: " + ship);
    assertEquals(
        List.of(),
        back.events().stream()
            .filter(
                e ->
                    e instanceof SimEvent.Collided c
                        && c.mover() == SimEvent.Mover.SHIP
                        && c.moverIndex() == 0)
            .toList(),
        what + ": it met nothing on the way it did not fly");
  }

  /** An open level with no pull: ship 0's start point facing right, ship 1's far away. */
  private static TestWorlds.Builder open(String mode) {
    return TestWorlds.level(4000, 4000)
        .fuel(LevelDef.FUEL_PLENTY)
        .modes(mode)
        .spawn(HOME_X, HOME_Y, 0, 0)
        .spawn(3500, 500, 180, 1)
        .base("a", 3500, 3500, 100, 0)
        .base("b", 500, 500, 100, 1);
  }

  /** A match of a team mode, ship 0 against ship 1, with an engine that burns as fast as given. */
  private static Simulation teamMatch(LevelDef level, String mode, double engineRate) {
    return Simulations.create(
        TestWorlds.teamMatch(
            level,
            mode,
            TestWorlds.modernFor(120),
            TestWorlds.tuning().with("fuel.engineRate", engineRate),
            0,
            0,
            1));
  }

  @Test
  @Krav("FX_R09.01.08")
  void aShipTowingTheBallBroughtBackDryArrivesHomeAtRestAndLetsTheBallGoWhereItWas() {
    // The ball hangs on the tether just behind the ship as it starts. A second of full gas tows
    // it away from the ship's start point, and the two drift on together, the ball trailing on
    // the straight way home, until the ship has had an empty tank for mode.dryTime.
    Simulation sim =
        teamMatch(
            open(LevelDef.MODE_BALL).ball("boll", HOME_X - 79, HOME_Y, 12, 40).build(),
            MatchSetup.BALL,
            100);
    step(sim, HOOK);
    assertEquals(1, sim.view().tethers().size(), "the ball is hooked");
    burnTheTank(sim);
    Back back = untilBack(sim, 120 * 12);
    assertEquals(1, back.tethers(), "it still towed the ball when it was brought back");
    FreeBodyState ball = back.looseBefore("boll");
    broughtHomeAtRest(sim, back, HOME_X, HOME_Y, ball.x(), ball.y(), ball.radius(), "ball");
    assertEquals(List.of(), sim.view().tethers(), "its tether let go of the ball");
    FreeBodyState left = loose(sim, "boll");
    // The rope hangs slack in that step: nothing else acts on the ball.
    assertEquals(ball.velocityX(), left.velocityX(), 1e-6, "the ball drifts on: " + left);
    assertEquals(ball.velocityY(), left.velocityY(), 1e-6, "the ball drifts on: " + left);
    assertEquals(ball.x() + ball.velocityX() * DT, left.x(), 1e-6, "where it was: " + left);
    assertEquals(ball.y() + ball.velocityY() * DT, left.y(), 1e-6, "where it was: " + left);
  }

  @Test
  @Krav({"FX_R09.01.05", "FX_R06.04.08"})
  void aShipBroughtBackDryLetsGoOfTheShipItTowsAndIsLetGoByTheShipThatTowsIt() {
    for (int hooker = 0; hooker < 2; hooker++) {
      // Ship 1 starts just behind ship 0, and one of them hooks the other. A second of full gas
      // takes ship 0 off with ship 1 on the rope, trailing on the straight way home, until ship 0
      // has had an empty tank for mode.dryTime.
      String what = hooker == 0 ? "towing" : "towed";
      LevelDef level =
          TestWorlds.level(4000, 4000)
              .fuel(LevelDef.FUEL_PLENTY)
              .modes(LevelDef.MODE_BATTLE)
              .spawn(HOME_X, HOME_Y, 0, 0)
              .spawn(HOME_X - 79, HOME_Y, 0, 1)
              .build();
      Simulation sim = teamMatch(level, MatchSetup.BATTLE, 100);
      step(sim, hooker == 0 ? HOOK : PlayerInput.NONE, hooker == 1 ? HOOK : PlayerInput.NONE);
      assertEquals(1, sim.view().tethers().size(), what + ": hooked");
      assertEquals(hooker, sim.view().tethers().get(0).slot(), what + ": by ship " + hooker);
      burnTheTank(sim);
      Back back = untilBack(sim, 120 * 12);
      assertEquals(1, back.tethers(), what + ": still on the rope when ship 0 was brought back");
      ShipState other = sim.view().ship(1);
      broughtHomeAtRest(sim, back, HOME_X, HOME_Y, other.x(), other.y(), other.radius(), what);
      assertEquals(List.of(), sim.view().tethers(), what + ": the tether let go");
    }
  }

  @Test
  @Krav("FX_R09.01.07")
  void aCarrierOfCrystalsBroughtBackDryIsNotHitByTheCrystalsItDropped() {
    // Two crystals by ship 0's start point, taken at once. A short burn sends the carrier off;
    // it drifts until it has had an empty tank for mode.dryTime, drops the two where it is, with
    // its velocity, and comes back home past them.
    Simulation sim =
        teamMatch(
            open(LevelDef.MODE_COLLECT)
                .crystal("k1", HOME_X, HOME_Y + 13, 5, 2)
                .crystal("k2", HOME_X, HOME_Y - 13, 5, 2)
                .build(),
            MatchSetup.COLLECT,
            1000);
    List<SimEvent> taken = step(sim);
    assertEquals(
        2,
        taken.stream().filter(e -> e instanceof SimEvent.ObjectTaken o && o.slot() == 0).count(),
        "it takes both crystals at its start point");
    burnTheTank(sim);
    Back back = untilBack(sim, 120 * 12);
    List<SimEvent.ObjectDropped> dropped =
        back.events().stream()
            .filter(e -> e instanceof SimEvent.ObjectDropped d && d.slot() == 0)
            .map(SimEvent.ObjectDropped.class::cast)
            .toList();
    assertEquals(2, dropped.size(), "it dropped both where it was");
    broughtHomeAtRest(
        sim, back, HOME_X, HOME_Y, dropped.get(0).x(), dropped.get(0).y(), 5, "collect");
    // What it dropped drifts on with the ship's velocity: nothing came back through it.
    double vx = loose(sim, "k1").velocityX() + loose(sim, "k2").velocityX();
    double vy = loose(sim, "k1").velocityY() + loose(sim, "k2").velocityY();
    assertEquals(2 * back.ship().velocityX(), vx, 1e-6, "the crystals drift on as the ship did");
    assertEquals(2 * back.ship().velocityY(), vy, 1e-6, "the crystals drift on as the ship did");
  }

  @Test
  @Krav("FX_R09.01.05")
  void aShotOnTheWayHomeOfAShipBroughtBackDryFliesOn() {
    // Ship 1 sits behind ship 0's start point, facing the way ship 0 flies off. Its one shot,
    // fired late, lies on the straight way between ship 0 and its start point when ship 0 is
    // brought back, and has not reached ship 0.
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .fuel(LevelDef.FUEL_PLENTY)
            .modes(LevelDef.MODE_BATTLE)
            .spawn(HOME_X, HOME_Y, 0, 0)
            .spawn(700, HOME_Y, 0, 1)
            .build();
    Simulation alone = teamMatch(level, MatchSetup.BATTLE, 1000);
    burnTheTank(alone);
    long backAt = untilBack(alone, 120 * 12).tick();
    Simulation sim = teamMatch(level, MatchSetup.BATTLE, 1000);
    burnTheTank(sim);
    while (sim.tick() < backAt - 70) {
      step(sim);
    }
    step(sim, PlayerInput.NONE, FIRE);
    assertEquals(1, sim.view().shotCount(), "ship 1 fired");
    Back back = untilBack(sim, 120);
    assertEquals(backAt, back.tick(), "it comes back in the same step as alone");
    ShotState shot = back.shots().get(0);
    broughtHomeAtRest(sim, back, HOME_X, HOME_Y, shot.x(), shot.y(), shot.radius(), "battle");
    assertEquals(1, sim.view().shotCount(), "the shot was not taken by the ship that came back");
    assertEquals(shot.x() + shot.velocityX() * DT, sim.view().shot(0).x(), 1e-6, "it flies on");
  }

  @Test
  @Krav("FX_R09.01.05")
  void aShotBelowAShipBroughtBackDryFromAboveItsStartFliesOn() {
    // The W8 gate's requirements audit, round 2, N4: the way home is not level. Ship 0 starts
    // facing up and drifts up; ship 1 sits 300 e below ship 0's start point, facing up. Its one
    // shot, fired late, lies on the straight way down between ship 0 and its start point when
    // ship 0 is brought back, and has not reached ship 0.
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .fuel(LevelDef.FUEL_PLENTY)
            .modes(LevelDef.MODE_BATTLE)
            .spawn(HOME_X, 1000, 90, 0)
            .spawn(HOME_X, 700, 90, 1)
            .build();
    Simulation alone = teamMatch(level, MatchSetup.BATTLE, 1000);
    burnTheTank(alone);
    long backAt = untilBack(alone, 120 * 12).tick();
    Simulation sim = teamMatch(level, MatchSetup.BATTLE, 1000);
    burnTheTank(sim);
    while (sim.tick() < backAt - 70) {
      step(sim);
    }
    step(sim, PlayerInput.NONE, FIRE);
    assertEquals(1, sim.view().shotCount(), "ship 1 fired");
    Back back = untilBack(sim, 120);
    assertEquals(backAt, back.tick(), "it comes back in the same step as alone");
    assertTrue(back.ship().y() > 1000 + 30, "it was above its start point: " + back.ship());
    ShotState shot = back.shots().get(0);
    broughtHomeAtRest(sim, back, HOME_X, 1000, shot.x(), shot.y(), shot.radius(), "from above");
    assertEquals(1, sim.view().shotCount(), "the shot was not taken by the ship that came back");
    assertEquals(shot.y() + shot.velocityY() * DT, sim.view().shot(0).y(), 1e-6, "it flies on");
  }

  @Test
  @Krav({"FX_R13.05", "FX_R04.14"})
  void aShipBroughtBackDryFromABodysNearZoneHasMadeNoStuntAndGetsNoSlingBonus() {
    // The flight lab's round 3, N12. Ship 0 burns its tank and drifts right from its start point
    // in Strid until it has had an empty tank for mode.dryTime. A body of radius 100 with almost no
    // pull lies where the ship is when it is brought back: straight ahead, the hull 5 e from the
    // surface, so that it would have struck it; or beside the way, the hull 15 e from the surface
    // and 80 e past the closest point, more than a quarter turn round the body. The body gives a
    // slingshot bonus, and the ship gives gas as it is home. Taken away from the near zone, the
    // ship has passed nothing, as a ship destroyed there.
    LevelDef plain =
        TestWorlds.level(4000, 4000)
            .fuel(LevelDef.FUEL_PLENTY)
            .modes(LevelDef.MODE_BATTLE)
            .spawn(HOME_X, HOME_Y, 0, 0)
            .spawn(3500, 500, 180, 1)
            .build();
    Simulation alone = teamMatch(plain, MatchSetup.BATTLE, 300);
    burnTheTank(alone);
    ShipState was = untilBack(alone, 120 * 12).ship();
    double radius = 100;
    double hull = radius + was.radius();
    double[][] places = {{was.x() + hull + 5, was.y()}, {was.x() - 80, was.y() + hull + 15}};
    String[] whats = {"ahead", "beside"};
    for (int p = 0; p < places.length; p++) {
      String what = whats[p];
      double bx = places[p][0];
      double by = places[p][1];
      LevelDef level =
          TestWorlds.level(4000, 4000)
              .fuel(LevelDef.FUEL_PLENTY)
              .modes(LevelDef.MODE_BATTLE)
              .spawn(HOME_X, HOME_Y, 0, 0)
              .spawn(3500, 500, 180, 1)
              .body("klot", bx, by, radius, 0.1, 400, 0.5)
              .build();
      Simulation sim = teamMatch(level, MatchSetup.BATTLE, 300);
      burnTheTank(sim);
      List<SimEvent> events = new ArrayList<>();
      Back back = null;
      double nearest = Double.MAX_VALUE;
      for (int t = 0; t < 120 * 12 && back == null; t++) {
        long tick = sim.tick();
        ShipState ship = sim.view().ship(0);
        nearest = StrictMath.min(nearest, StrictMath.hypot(ship.x() - bx, ship.y() - by) - hull);
        List<SimEvent> step = step(sim);
        events.addAll(step);
        if (step.stream().anyMatch(e -> e instanceof SimEvent.Respawned r && r.slot() == 0)) {
          back = new Back(tick, ship, 0, List.of(), List.of(), step);
        }
      }
      assertTrue(back != null, what + ": ship 0 came back");
      ShipState before = back.ship();
      assertTrue(
          StrictMath.hypot(before.x() - bx, before.y() - by) < 3 * radius,
          what + ": it was in the near zone: " + before);
      assertTrue(
          nearest > 0 && nearest <= 0.25 * radius,
          what + ": its hull came within a quarter radius of the surface: " + nearest + " e");
      events.addAll(step(sim, GAS));
      assertTrue(sim.view().ship(0).velocityX() > 0, what + ": it flies off home");
      for (int t = 0; t < 120 * 2; t++) {
        events.addAll(step(sim));
      }
      assertEquals(
          List.of(),
          events.stream()
              .filter(
                  e ->
                      (e instanceof SimEvent.Aerobatics a && a.slot() == 0)
                          || (e instanceof SimEvent.SlingBonus b && b.slot() == 0)
                          || (e instanceof SimEvent.Collided c
                              && c.mover() == SimEvent.Mover.SHIP
                              && c.moverIndex() == 0))
              .toList(),
          what + ": no stunt, no bonus and no hit for ship 0, brought back from " + before);
    }
  }

  /** A floor with a weak pull, and ship 0's start point on it, its nose 15° right of up. */
  private static TestWorlds.Builder floor() {
    return TestWorlds.level(4000, 4000)
        .box("golv", 0, 0, 4000, 100)
        .uniformGravity(0, -5)
        .fuel(LevelDef.FUEL_PLENTY)
        .spawn(FLOOR_X, FLOOR_Y, 75);
  }

  /** Ship 0 burns its tank in a short hop and lands to the right of its start point. */
  private static void hop(Simulation sim) {
    burnTheTank(sim);
    for (int t = 0; t < 120 * 15 && !sim.view().ship(0).landed(); t++) {
      step(sim);
    }
    ShipState ship = sim.view().ship(0);
    assertTrue(ship.landed() && ship.x() > FLOOR_X + 30, "landed to the right: " + ship);
  }

  /**
   * Ship 0 hops, lands dry and is brought back home; ship 1, on the floor to its left facing right,
   * fires one shot so late that the shot lies on the straight way between ship 0 and its start
   * point when ship 0 is brought back, short of ship 0. The shot flies on.
   */
  private static void aShotAlongTheFloorFliesOn(Supplier<Simulation> match, String what) {
    Simulation alone = match.get();
    hop(alone);
    long backAt = untilBack(alone, 120 * 3).tick();
    Simulation sim = match.get();
    hop(sim);
    while (sim.tick() < backAt - 25) {
      step(sim);
    }
    step(sim, PlayerInput.NONE, FIRE);
    assertEquals(1, sim.view().shotCount(), what + ": ship 1 fired");
    Back back = untilBack(sim, 40);
    assertEquals(backAt, back.tick(), what + ": it comes back in the same step as alone");
    ShotState shot = back.shots().get(0);
    broughtHomeAtRest(sim, back, FLOOR_X, FLOOR_Y, shot.x(), shot.y(), shot.radius(), what);
    assertEquals(1, sim.view().shotCount(), what + ": the shot was not taken by the ship");
    assertEquals(
        shot.x() + shot.velocityX() * DT, sim.view().shot(0).x(), 1e-6, what + ": it flies on");
  }

  @Test
  @Krav("FX_R09.05")
  void aShotOnTheWayHomeOfARacerBroughtBackDryFliesOn() {
    // The other racer starts on the floor 100 e to the left of ship 0's start point, facing right.
    LevelDef level =
        floor()
            .spawn(FLOOR_X - 100, FLOOR_Y, 0)
            .gate("ett", 1, 3000, 2000, 0, 200)
            .modes(MatchSetup.RACE)
            .build();
    aShotAlongTheFloorFliesOn(
        () ->
            Simulations.create(
                new MatchSetup(
                    level,
                    TestWorlds.tuning().with("fuel.engineRate", 1000),
                    TestWorlds.modern(),
                    List.of(TestWorlds.cannon()),
                    List.of(
                        new Pilot(TestWorlds.fighter(), 0, 3),
                        new Pilot(TestWorlds.fighter(), 1, 3)),
                    0L,
                    MatchSetup.RACE)),
        "race");
  }

  @Test
  @Krav("FX_R09.01.04")
  void aShotOnTheWayHomeOfAPlayerBroughtBackDryInTheWavesFliesOn() {
    // The wave's one enemy, a drone, comes in 100 e to the left of ship 0's start point, facing
    // right, settles on the floor and flies nothing: the match goes on.
    ShipDef drone = TestWorlds.shipClass("enemy-drone", 4, 4, 1000, 400);
    LevelDef level =
        floor()
            .enemy(
                new EnemyDef(
                    "e", "enemy-drone", FLOOR_X - 100, 120, 0, 1, EnemyDef.HUNT, "", "", "", "g"))
            .wave(0.5, "g")
            .modes(MatchSetup.WAVES)
            .build();
    aShotAlongTheFloorFliesOn(
        () ->
            Simulations.create(
                new MatchSetup(
                    level,
                    TestWorlds.tuning().with("fuel.engineRate", 1000),
                    TestWorlds.modern(),
                    List.of(TestWorlds.cannon()),
                    List.of(new Pilot(TestWorlds.fighter(), 0, 1)),
                    0L,
                    MatchSetup.WAVES,
                    List.of(drone))),
        "waves");
  }
}
