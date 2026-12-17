package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipStatus;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A shield in directions: four parts, to the front, the left, the back and the right, each taking
 * what hits its side and knocked out on its own (FX_R06.11, docs/adr/0114).
 */
class DirectionalShieldTest {

  private static final PlayerInput FIRE =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);
  private static final PlayerInput IDLE = PlayerInput.NONE;

  /** The laser's fire rate, one shot each two seconds, in steps. */
  private static final int RELOAD = 240;

  /** The fighter (hull 100, shield 50, energy 100) with the laser, and a shield as given. */
  private static ShipDef fighter(boolean directional) {
    ShipDef f = TestWorlds.fighter();
    return new ShipDef(
        f.formatVersion(),
        f.id(),
        f.shape(),
        f.radius(),
        f.mass(),
        f.engineForce(),
        f.turnRate(),
        f.hull(),
        f.shield(),
        f.shieldDelay(),
        f.shieldRate(),
        f.energy(),
        f.energyRate(),
        f.fuel(),
        f.fuelMass(),
        List.of("laser"),
        f.equipment(),
        f.magazines(),
        null,
        null,
        directional);
  }

  /**
   * A shooter pointing along x, and 300 e ahead of it a target whose shield is in directions,
   * pointing as given: 180 turns its front to the shooter.
   */
  private static Simulation target(double heading) {
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 50_000, 0)
            .spawn(10_300, 50_000, heading)
            .build();
    return Simulations.create(
        new MatchSetup(
            level,
            TestWorlds.tuning(),
            TestWorlds.modern(),
            List.of(TestWorlds.cannon(), TestWorlds.laser()),
            List.of(new Pilot(fighter(false), 0, 3), new Pilot(fighter(true), 1, 3)),
            0L));
  }

  private static void shoot(Simulation sim) {
    TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE));
    TestWorlds.runAll(sim, RELOAD - 1, List.of(IDLE, IDLE));
  }

  @Test
  @Krav("FX_R06.11")
  void eachPartOfTheShieldTakesWhatHitsItsSideAndTheOthersKeepTheirs() {
    // Front, left, back, right: the side the target turns to the shooter.
    double[] headings = {180, 90, 0, -90};
    for (int part = 0; part < 4; part++) {
      Simulation sim = target(headings[part]);
      ShipStatus whole = sim.view().status(1);
      assertEquals(List.of(50.0, 50.0, 50.0, 50.0), whole.sectors(), "full to begin with");
      assertEquals(200, whole.shield(), "the shield is the sum of its parts");
      TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE));
      ShipStatus hit = sim.view().status(1);
      for (int s = 0; s < 4; s++) {
        assertEquals(
            s == part ? 10.0 : 50.0, hit.sectors().get(s), 1e-9, "part " + part + ", side " + s);
      }
      assertEquals(160, hit.shield(), 1e-9);
      assertEquals(100, hit.hull(), "the hull is untouched");
    }
  }

  @Test
  @Krav("FX_R06.11")
  void aPartKnockedOutLetsItsSidesHitsThroughWhileTheOtherPartsStillHold() {
    Simulation front = target(180);
    shoot(front);
    shoot(front);
    ShipStatus out = front.view().status(1);
    assertEquals(0, out.sectors().get(0), 1e-9, "the front is knocked out");
    assertEquals(70, out.hull(), 1e-9, "and the hit went 30 into the hull");
    assertEquals(List.of(50.0, 50.0, 50.0), out.sectors().subList(1, 4), "the others hold");

    // Knocked out at the front, the ship turns its back to the shooter: the back takes the hit.
    Simulation turned = target(180);
    shoot(turned);
    shoot(turned);
    double hull = turned.view().status(1).hull();
    // The shooter fires before the shield can recharge; the target turns half round meanwhile.
    TestWorlds.runAll(turned, 120, List.of(IDLE, new PlayerInput(0f, 0f, 0, 0f)));
    assertEquals(0, turned.view().ship(1).heading(), 0.05, "its back to the shooter");
    TestWorlds.runAll(turned, 1, List.of(FIRE, IDLE));
    ShipStatus back = turned.view().status(1);
    assertEquals(hull, back.hull(), 1e-9, "the back took it all");
    assertEquals(10, back.sectors().get(2), 1e-9, "the back: " + back.sectors());
  }

  @Test
  @Krav("FX_R06.11")
  void damageFromNoSideIsSharedByTheFourParts() {
    // A zone that hurts ten a second, around a ship whose shield is in directions.
    Point none = new Point(0, 0);
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 10_000, 0)
            .zone("syra", 9_000, 9_000, 11_000, 11_000, none, 0, none, 10, false)
            .build();
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                TestWorlds.tuning(),
                TestWorlds.modern(),
                List.of(TestWorlds.cannon(), TestWorlds.laser()),
                List.of(new Pilot(fighter(true), 0, 3)),
                0L));
    TestWorlds.run(sim, 120, IDLE);
    ShipStatus status = sim.view().status(0);
    for (int s = 0; s < 4; s++) {
      assertEquals(47.5, status.sectors().get(s), 1e-6, "part " + s + ": " + status.sectors());
    }
    assertEquals(100, status.hull(), 1e-9, "the hull is untouched");
  }

  @Test
  void aFullShieldInDirectionsPulsesAsHardAsTheClassesShieldAndEmptiesEveryPart() {
    ShipDef e = JumpAndPulseTest.equipped();
    ShipDef pulsing =
        new ShipDef(
            e.formatVersion(),
            e.id(),
            e.shape(),
            e.radius(),
            e.mass(),
            e.engineForce(),
            e.turnRate(),
            e.hull(),
            e.shield(),
            e.shieldDelay(),
            e.shieldRate(),
            e.energy(),
            e.energyRate(),
            e.fuel(),
            e.fuelMass(),
            e.weapons(),
            e.equipment(),
            e.magazines(),
            null,
            null,
            true);
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 50_000, 0)
            .spawn(90_000, 90_000, 180)
            .build();
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                TestWorlds.tuning(),
                TestWorlds.modern(),
                List.of(TestWorlds.cannon()),
                List.of(
                    new Pilot(pulsing, 0, 3, Ability.SHIELD_PULSE),
                    new Pilot(TestWorlds.fighter(), 1, 3)),
                0L));
    List<SimEvent> events =
        TestWorlds.runAll(
            sim, 1, List.of(new PlayerInput(0f, 0f, PlayerInput.BUTTON_ABILITY, Float.NaN), IDLE));
    SimEvent.ShieldPulsed pulse =
        events.stream()
            .filter(SimEvent.ShieldPulsed.class::isInstance)
            .map(SimEvent.ShieldPulsed.class::cast)
            .findFirst()
            .orElseThrow();
    assertEquals(50 * 15, pulse.impulse(), 1e-9, "the class's shield, not the sum of its parts");
    assertEquals(List.of(0.0, 0.0, 0.0, 0.0), sim.view().status(0).sectors(), "every part empty");
  }

  @Test
  void aKnockedOutPartComesBackFirstOnceTheShieldRecharges() {
    Simulation sim = target(180);
    shoot(sim);
    shoot(sim);
    assertEquals(0, sim.view().status(1).sectors().get(0), 1e-9);
    TestWorlds.runAll(sim, 120 * 4, List.of(IDLE, IDLE));
    List<Double> parts = sim.view().status(1).sectors();
    assertTrue(parts.get(0) > 0, "the front comes back: " + parts);
    assertEquals(List.of(50.0, 50.0, 50.0), parts.subList(1, 4), "the others were full");
    assertEquals(
        parts.stream().mapToDouble(Double::doubleValue).sum(), sim.view().status(1).shield(), 1e-9);
  }

  @Test
  void aShieldThatIsOneWholeHasNoPartsAndTakesAHitFromAnySide() {
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 50_000, 0)
            .spawn(10_300, 50_000, 0)
            .build();
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                TestWorlds.tuning(),
                TestWorlds.modern(),
                List.of(TestWorlds.cannon(), TestWorlds.laser()),
                List.of(new Pilot(fighter(false), 0, 3), new Pilot(fighter(false), 1, 3)),
                0L));
    assertEquals(List.of(), sim.view().status(1).sectors());
    TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE));
    assertEquals(10, sim.view().status(1).shield(), 1e-9);
  }
}
