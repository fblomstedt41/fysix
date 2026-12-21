package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.format.api.AtmosphereDef;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.OrbitDef;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A body's atmosphere (FX_R04.30, docs/adr/0086): a shell of air from the surface to a height above
 * it, which slows a ship, a shot, a loose object and a cargo moving through it against the body, by
 * its drag, and nothing outside it.
 */
class AtmosphereTest {

  private static final double X = 10_000;
  private static final double Y = 10_000;
  private static final double RADIUS = 200;
  private static final double HEIGHT = 300;
  private static final double DRAG = 0.8;

  /** A body without pull, so that only the air acts, with a shell of air or none. */
  private static BodyDef body(AtmosphereDef air) {
    return new BodyDef("klotet", X, Y, RADIUS, 0, 2, 3000, null, 0, null, air);
  }

  private static double speed(FreeBodyState object) {
    return Math.hypot(object.velocityX(), object.velocityY());
  }

  private static double steps(double seconds) {
    return Math.round(seconds * SimConstants.TICKS_PER_SECOND);
  }

  @Test
  @Krav({"FX_R04.30", "FX_R07.03.01"})
  void aLooseObjectInTheShellLosesSpeedByTheDragAndOneOutsideItNone() {
    // One stone flies along the shell, 100 e above the surface; another the same way far outside.
    LevelDef level =
        TestWorlds.level(20_000, 20_000)
            .body(body(new AtmosphereDef(HEIGHT, DRAG)))
            .free("inne", X - 40, Y + RADIUS + 100, 100, 0, 5)
            .free("ute", X - 40, Y + RADIUS + HEIGHT + 200, 100, 0, 5)
            .spawn(1000, 1000, 0)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    TestWorlds.coast(sim, (int) steps(0.5));
    double inside = speed(sim.view().freeBody(0));
    double outside = speed(sim.view().freeBody(1));
    assertEquals(100 * Math.exp(-DRAG * 0.5), inside, 0.05, "slowed by e^(-drag·t)");
    assertEquals(100, outside, 1e-9, "beyond the shell's top nothing slows it");
    // The same world with no air: the stone in the shell keeps its speed.
    LevelDef bare =
        TestWorlds.level(20_000, 20_000)
            .body(body(null))
            .free("inne", X - 40, Y + RADIUS + 100, 100, 0, 5)
            .spawn(1000, 1000, 0)
            .build();
    Simulation without = Simulations.create(bare, TestWorlds.tuning(), 1);
    TestWorlds.coast(without, (int) steps(0.5));
    assertEquals(100, speed(without.view().freeBody(0)), 1e-9);
  }

  @Test
  @Krav("FX_R04.30")
  void aShipAShotAndACargoAreSlowedInTheShell() {
    // The fighter flies right through the shell with the engine off; its shot goes on ahead.
    LevelDef level =
        TestWorlds.level(20_000, 20_000)
            .body(body(new AtmosphereDef(HEIGHT, DRAG)))
            .cargo("lasten", X + 150, Y - RADIUS - 60, 8, 20, 0)
            .spawn(X - 200, Y + RADIUS + 150, 0)
            .build();
    LevelDef bare =
        TestWorlds.level(20_000, 20_000)
            .body(body(null))
            .cargo("lasten", X + 150, Y - RADIUS - 60, 8, 20, 0)
            .spawn(X - 200, Y + RADIUS + 150, 0)
            .build();
    double[] withAir = flyThrough(level);
    double[] withoutAir = flyThrough(bare);
    assertTrue(
        withAir[0] < withoutAir[0] * 0.9,
        "the ship is slowed: " + withAir[0] + " against " + withoutAir[0]);
    assertTrue(
        withAir[1] < withoutAir[1] * 0.9,
        "the shot is slowed: " + withAir[1] + " against " + withoutAir[1]);
    assertTrue(withoutAir[2] > 10, "the blast pushes the cargo: " + withoutAir[2]);
    assertTrue(
        withAir[2] < withoutAir[2] * 0.9,
        "the cargo, pushed the same way, is slowed: " + withAir[2] + " against " + withoutAir[2]);
  }

  /**
   * A fighter sped along the shell's middle, a shot fired, then the engine off; and a cargo under
   * the body given a push by a blast, far from the ship. Returns the ship's, the shot's and the
   * cargo's speeds half a second later.
   */
  private static double[] flyThrough(LevelDef level) {
    Simulation sim =
        Simulations.create(TestWorlds.match(level, TestWorlds.modern(), TestWorlds.fighter()));
    PlayerInput burn = new PlayerInput(0f, 1f, 0, Float.NaN);
    for (int i = 0; i < steps(0.3); i++) {
      sim.step(new TickInput(sim.tick(), List.of(burn), List.of()), event -> {});
    }
    PlayerInput fire = new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);
    sim.step(new TickInput(sim.tick(), List.of(fire), List.of()), event -> {});
    // The cargo is given a velocity of its own, the same in both worlds, by the sandbox's push.
    sim.step(
        new TickInput(
            sim.tick(),
            List.of(PlayerInput.NONE),
            List.of(new Command.Explode(X + 90, Y - RADIUS - 60, 2000, 120))),
        event -> {});
    TestWorlds.coast(sim, (int) steps(0.5));
    assertEquals(1, sim.view().shotCount(), "the shot still flies");
    double shot = Math.hypot(sim.view().shot(0).velocityX(), sim.view().shot(0).velocityY());
    double cargo = 0;
    for (int i = 0; i < sim.view().freeBodyCount(); i++) {
      if (sim.view().freeBody(i).kind() == FreeBodyState.Kind.CARGO) {
        cargo = speed(sim.view().freeBody(i));
      }
    }
    return new double[] {sim.view().ship(0).speed(), shot, cargo};
  }

  @Test
  @Krav("FX_R04.30")
  void theAirGoesRoundWithItsBodyAndDragsWhatStandsStillInIt() {
    // A moon on a circle; a stone at rest in its shell, beside the moon and out of its way, is
    // carried along toward the moon's velocity.
    BodyDef moon =
        new BodyDef(
            "månen",
            0,
            0,
            RADIUS,
            0,
            2,
            3000,
            new OrbitDef(null, X, Y, 2000, 60, 0),
            0,
            null,
            new AtmosphereDef(HEIGHT, DRAG));
    LevelDef level =
        TestWorlds.level(20_000, 20_000)
            .body(moon)
            .free("sten", X + 2000 + RADIUS + 50, Y, 0, 0, 5)
            .spawn(1000, 1000, 0)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    double moonSpeed = 2 * Math.PI * 2000 / 60;
    TestWorlds.coast(sim, (int) steps(0.5));
    FreeBodyState stone = sim.view().freeBody(0);
    // The moon at phase 0 moves straight up; the air takes the stone that way.
    double expected = moonSpeed * (1 - Math.exp(-DRAG * 0.5));
    assertEquals(expected, stone.velocityY(), expected * 0.05, "carried along with the air");
    assertEquals(0, stone.velocityX(), expected * 0.2);
  }

  @Test
  @Krav({"FX_R04.30", "FX_R04.21"})
  void thePredictedPathFollowsAMovingBodysAir() {
    // A moon without pull on a slow circle, its shell so deep that the ship stays in it.
    BodyDef moon =
        new BodyDef(
            "månen",
            0,
            0,
            100,
            0,
            2,
            3000,
            new OrbitDef(null, X, Y, 1000, 200, 0),
            0,
            null,
            new AtmosphereDef(4000, 0.3));
    LevelDef level =
        TestWorlds.level(20_000, 20_000).body(moon).spawn(X + 1000, Y - 1500, 30).build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    TestWorlds.run(sim, 240, TestWorlds.thrust());
    var start = sim.view().ship(0);
    var path =
        sim.view().predictPath(start.x(), start.y(), start.velocityX(), start.velocityY(), 8.0, 32);
    for (int i = 0; i < path.points().size(); i++) {
      TestWorlds.coast(sim, 30);
      var now = sim.view().ship(0);
      assertEquals(path.points().get(i).x(), now.x(), 1e-6, "point " + i);
      assertEquals(path.points().get(i).y(), now.y(), 1e-6, "point " + i);
    }
    double straight = Math.hypot(start.velocityX(), start.velocityY()) * 8;
    double flown =
        Math.hypot(sim.view().ship(0).x() - start.x(), sim.view().ship(0).y() - start.y());
    assertTrue(flown < straight * 0.7, "the air slowed it: " + flown + " of " + straight);
  }

  @Test
  @Krav("FX_R04.30")
  void theViewTellsTheShellsReachAndDrag() {
    LevelDef level =
        TestWorlds.level(20_000, 20_000)
            .body(body(new AtmosphereDef(HEIGHT, DRAG)))
            .body("bar", 3000, 3000, 100, 50, 800)
            .spawn(1000, 1000, 0)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    assertEquals(RADIUS + HEIGHT, sim.view().body(0).atmosphereReach());
    assertEquals(DRAG, sim.view().body(0).atmosphereDrag());
    assertEquals(0, sim.view().body(1).atmosphereReach());
    assertEquals(0, sim.view().body(1).atmosphereDrag());
  }
}
