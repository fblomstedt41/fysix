package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TetherState;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The tether (FX_R04.24, FX_R06.04.08): it hooks a cargo or another ship with its button and lets
 * go with the next press; it has a length, a stiffness and a breaking limit; the cargo swings under
 * the ship and drags it. The shipped values: 80 e long, beyond the engine's jet of 60 e, 800 per e
 * of stretch, 0.3 of the critical damping, breaking at a pull of 8 000.
 */
class TetherTest {

  private static final double LENGTH = 80;
  private static final PlayerInput TETHER =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_TETHER, Float.NaN);

  private static final PlayerInput THRUST = TestWorlds.thrust();

  /** A match of two fighters, the second idle far away in a corner. */
  private static Simulation match(TestWorlds.Builder level) {
    return Simulations.create(
        TestWorlds.match(
            level.spawn(3800, 3800, 0).build(),
            TestWorlds.modern(),
            TestWorlds.fighter(),
            TestWorlds.fighter()));
  }

  private static List<SimEvent> run(Simulation sim, int ticks, PlayerInput first) {
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < ticks; t++) {
      sim.step(new TickInput(sim.tick(), List.of(first, PlayerInput.NONE), List.of()), events::add);
    }
    return events;
  }

  private static FreeBodyState cargo(WorldView view, String id) {
    for (int i = 0; i < view.freeBodyCount(); i++) {
      if (view.freeBody(i).id().equals(id)) {
        return view.freeBody(i);
      }
    }
    throw new AssertionError("no cargo " + id);
  }

  private static double apart(WorldView view, String id) {
    FreeBodyState c = cargo(view, id);
    return Math.hypot(c.x() - view.ship(0).x(), c.y() - view.ship(0).y());
  }

  private static List<SimEvent.TetherReleased> released(List<SimEvent> events) {
    return events.stream()
        .filter(e -> e instanceof SimEvent.TetherReleased)
        .map(e -> (SimEvent.TetherReleased) e)
        .toList();
  }

  @Test
  @Krav({"FX_R06.04.08", "FX_R04.24", "FX_R07.03.12"})
  void thePlayerHooksTheNearestCargoWithinReachWithTheButtonAndLetsGoWithTheNextPress() {
    Simulation sim =
        match(
            TestWorlds.level(4000, 4000)
                .cargo("låda", 1000, 950, 6, 5, 1)
                .cargo("fjärran", 1100, 1000, 6, 5, 1)
                .spawn(1000, 1000, 90));
    assertEquals(List.of(), sim.view().tethers());
    run(sim, 1, TETHER);
    List<TetherState> held = sim.view().tethers();
    assertEquals(1, held.size());
    assertEquals("låda", held.get(0).cargo(), "the cargo within reach, not the one beyond");
    assertEquals(0, held.get(0).slot());
    assertEquals(-1, held.get(0).towed());
    assertEquals(LENGTH, held.get(0).length());
    assertEquals(100, cargo(sim.view(), "låda").hull(), "a cargo's hull is the tuning value's");
    assertEquals(FreeBodyState.Kind.CARGO, cargo(sim.view(), "låda").kind());
    // Held down, the button does nothing more; the ship flies off up and the cargo follows.
    run(sim, 120, new PlayerInput(0f, 1f, PlayerInput.BUTTON_TETHER, Float.NaN));
    assertTrue(
        cargo(sim.view(), "låda").velocityY() > 50, "dragged along: " + cargo(sim.view(), "låda"));
    assertTrue(apart(sim.view(), "låda") < LENGTH + 2, "held at the tether's length");
    run(sim, 1, PlayerInput.NONE);
    List<SimEvent> events = run(sim, 1, TETHER);
    assertEquals(1, released(events).size());
    SimEvent.TetherReleased go = released(events).get(0);
    assertEquals("låda", go.cargo());
    assertFalse(go.broke(), "let go, not broken");
    assertEquals(List.of(), sim.view().tethers());
    run(sim, 120, PlayerInput.NONE);
    assertTrue(apart(sim.view(), "låda") > LENGTH + 20, "left behind once let go");
  }

  @Test
  @Krav({"FX_R06.04.08", "FX_R04.24"})
  void ofTwoCargoWithinReachTheNearestIsHookedAndNoneBehindAWall() {
    Simulation sim =
        match(
            TestWorlds.level(4000, 4000)
                .cargo("fjärran", 1070, 1000, 6, 5, 1)
                .cargo("nära", 1000, 950, 6, 5, 1)
                .spawn(1000, 1000, 90));
    run(sim, 1, TETHER);
    assertEquals("nära", sim.view().tethers().get(0).cargo(), "50 e off before 70");
    Simulation walled =
        match(
            TestWorlds.level(4000, 4000)
                .box("mur", 1020, 900, 1030, 1100)
                .cargo("bakom", 1060, 1000, 6, 5, 1)
                .spawn(1000, 1000, 90));
    run(walled, 1, TETHER);
    assertEquals(List.of(), walled.view().tethers(), "60 e off, but behind a wall");
  }

  @Test
  @Krav({"FX_R06.04.08", "FX_R04.24"})
  void nothingBeyondTheTethersLengthIsHooked() {
    Simulation sim =
        match(TestWorlds.level(4000, 4000).cargo("låda", 1090, 1000, 6, 5, 1).spawn(1000, 1000, 0));
    run(sim, 1, TETHER);
    assertEquals(List.of(), sim.view().tethers(), "90 e away is beyond 80");
  }

  @Test
  @Krav("FX_R04.24")
  void aCargoHangsStillAtTheTethersLengthStretchedByItsWeightOverTheStiffness() {
    // The ship stands landed across a gap between two beams; the cargo, hooked through the gap
    // 70 e below it, falls and settles.
    Simulation sim =
        match(
            TestWorlds.level(4000, 4000)
                .uniformGravity(0, -80)
                .box("vänster", 1000, 1000, 1089, 1010)
                .box("höger", 1091, 1000, 1180, 1010)
                .cargo("låda", 1090, 946, 6, 5, 1)
                .spawn(1090, 1020, 90));
    run(sim, 1, TETHER);
    assertEquals(1, sim.view().tethers().size(), "hooked");
    run(sim, 600, PlayerInput.NONE);
    // The weight over the stiffness: 5 × 80 / 800 = 0.5 e.
    assertEquals(
        LENGTH + 0.5, apart(sim.view(), "låda"), 0.01, "hanging still, a little stretched");
    assertEquals(sim.view().ship(0).x(), cargo(sim.view(), "låda").x(), 1e-6, "right below");
    double share = sim.view().tethers().get(0).tension();
    assertEquals(5 * 80 / 8000.0, share, 0.001, "its weight, as a share of the breaking pull");
  }

  @Test
  @Krav("FX_R04.24")
  void aCargoSwingsUnderTheShipAsAPendulumOfTheTethersLength() {
    // The ship stands landed across a gap between two beams; the cargo, hooked to one side,
    // swings under it.
    Simulation sim =
        match(
            TestWorlds.level(4000, 4000)
                .uniformGravity(0, -80)
                .box("vänster", 1000, 1000, 1089, 1010)
                .box("höger", 1091, 1000, 1120, 1010)
                .cargo("låda", 1150, 1025, 6, 5, 1)
                .spawn(1090, 1020, 90));
    run(sim, 1, TETHER);
    assertEquals(1, sim.view().tethers().size(), "hooked");
    run(sim, 120, PlayerInput.NONE);
    double shipX = sim.view().ship(0).x();
    double most = 0;
    double lowest = Double.MAX_VALUE;
    double widest = 0;
    List<Long> crossings = new ArrayList<>();
    boolean right = cargo(sim.view(), "låda").x() > shipX;
    for (int t = 0; t < 1800; t++) {
      run(sim, 1, PlayerInput.NONE);
      FreeBodyState c = cargo(sim.view(), "låda");
      most = Math.max(most, apart(sim.view(), "låda"));
      lowest = Math.min(lowest, c.y());
      double fromBelow =
          Math.abs(Math.atan2(c.x() - sim.view().ship(0).x(), sim.view().ship(0).y() - c.y()));
      widest = Math.max(widest, fromBelow);
      boolean nowRight = c.x() > shipX;
      if (nowRight != right) {
        crossings.add(sim.tick());
        right = nowRight;
      }
    }
    assertEquals(shipX, sim.view().ship(0).x(), 1e-9, "the landed ship is held where it stands");
    assertTrue(most > LENGTH && most < LENGTH + 4, "held at its length, stretched: " + most);
    assertTrue(lowest < 1020 - LENGTH + 2, "it swung through below the ship: " + lowest);
    assertTrue(crossings.size() >= 4, "it swung from side to side: " + crossings);
    // A pendulum of 80 e under 80 e/s² swings in 2π √(80 / 80) = 6.28 s when it swings narrowly,
    // and longer the wider it swings: (1 + θ²/16 + 11θ⁴/3072) times that, for a swing of θ.
    double period = (crossings.get(3) - crossings.get(1)) / 120.0;
    double wide = 1 + widest * widest / 16 + 11 * Math.pow(widest, 4) / 3072;
    assertEquals(
        2 * Math.PI * Math.sqrt(LENGTH / 80) * wide,
        period,
        0.03 * period,
        "its period, swinging " + Math.toDegrees(widest) + "° either way");
  }

  @Test
  @Krav("FX_R04.24")
  void aSlackTetherNeitherPullsNorPushes() {
    // Hooked 20 e to the side; the ship drifts up away from it, out of its own jet's way, slack
    // until 80 e apart.
    Simulation sim =
        match(TestWorlds.level(4000, 4000).cargo("låda", 980, 1000, 6, 5, 1).spawn(1000, 1000, 90));
    run(sim, 1, TETHER);
    run(sim, 12, THRUST);
    double speed = sim.view().ship(0).velocityY();
    assertTrue(speed > 10, "drifting away at " + speed);
    for (int t = 0; t < 240 && apart(sim.view(), "låda") < LENGTH - 1; t++) {
      run(sim, 1, PlayerInput.NONE);
      assertEquals(speed, sim.view().ship(0).velocityY(), 1e-9, "nothing pulls the ship");
      assertEquals(0, cargo(sim.view(), "låda").velocityY(), 1e-9, "nor the cargo");
    }
    assertEquals(1, sim.view().tethers().size(), "still hooked");
    assertEquals(0, sim.view().tethers().get(0).tension(), "and slack");
  }

  @Test
  @Krav({"FX_R04.24", "FX_R03.02"})
  void aCargoDragsTheShipAsTheirMassesTogether() {
    Simulation alone = match(TestWorlds.level(4000, 4000).spawn(500, 1000, 0));
    Simulation laden =
        match(TestWorlds.level(4000, 4000).cargo("låda", 425, 1000, 6, 5, 1).spawn(500, 1000, 0));
    run(laden, 1, TETHER);
    double ship = laden.view().status(0).mass();
    run(alone, 240, THRUST);
    run(laden, 240, THRUST);
    double free = alone.view().ship(0).velocityX();
    double dragged = laden.view().ship(0).velocityX();
    assertEquals(
        ship / (ship + 5), dragged / free, 0.05, "the engine moves both masses: " + dragged);
    FreeBodyState c = cargo(laden.view(), "låda");
    assertEquals(dragged, c.velocityX(), 15, "the cargo comes along at the ship's speed");
  }

  @Test
  @Krav("FX_R04.24")
  void aYankBreaksTheTetherAndAGentlePullDoesNot() {
    // A cargo of 20. 65 e of slack: the ship is at 161 e/s when the tether goes taut, and the
    // stretch pulls about 161 × √(800 × 7.1) = 12 000. 2 e: at 28 e/s, about 2 100.
    for (double gap : new double[] {15, 78}) {
      Simulation sim =
          match(
              TestWorlds.level(4000, 4000)
                  .cargo("låda", 1000 - gap, 1000, 6, 20, 1)
                  .spawn(1000, 1000, 0));
      run(sim, 1, TETHER);
      List<SimEvent> events = run(sim, 120, THRUST);
      if (gap == 15) {
        assertEquals(1, released(events).size(), "the yank broke it");
        assertTrue(released(events).get(0).broke());
        assertEquals(List.of(), sim.view().tethers());
      } else {
        assertEquals(List.of(), released(events), "the gentle pull held");
        assertTrue(sim.view().tethers().get(0).tension() < 1);
        assertTrue(sim.view().tethers().get(0).tension() > 0, "it pulls");
      }
    }
  }

  @Test
  @Krav({"FX_R06.04.08", "FX_R04.24"})
  void aShipTowsAnotherShip() {
    Simulation sim =
        Simulations.create(
            TestWorlds.match(
                TestWorlds.level(4000, 4000).spawn(1000, 1000, 0).spawn(922, 1000, 0).build(),
                TestWorlds.modern(),
                TestWorlds.fighter(),
                TestWorlds.fighter()));
    run(sim, 1, TETHER);
    List<TetherState> held = sim.view().tethers();
    assertEquals(1, held.size());
    assertEquals(1, held.get(0).towed(), "the other ship");
    assertEquals("", held.get(0).cargo());
    double before = sim.view().ship(1).x();
    run(sim, 240, THRUST);
    assertTrue(sim.view().ship(1).x() > before + 100, "towed along: " + sim.view().ship(1).x());
  }

  @Test
  @Krav({"FX_R04.24", "FX_R04.03"})
  void aTethersStateIsPartOfTheStateSum() {
    Simulation hooked =
        match(TestWorlds.level(4000, 4000).cargo("låda", 1000, 950, 6, 5, 1).spawn(1000, 1000, 90));
    Simulation not =
        match(TestWorlds.level(4000, 4000).cargo("låda", 1000, 950, 6, 5, 1).spawn(1000, 1000, 90));
    run(hooked, 1, TETHER);
    run(not, 1, PlayerInput.NONE);
    assertNotEquals(hooked.stateHash(), not.stateHash());
  }
}
