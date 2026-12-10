package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The abilities of W8: the jump and the shield pulse (0080). */
class JumpAndPulseTest {

  private static final PlayerInput PRESS =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_ABILITY, Float.NaN);
  private static final PlayerInput IDLE = PlayerInput.NONE;

  /** The test fighter, able to carry every piece of equipment, each weighing half a unit. */
  static ShipDef equipped() {
    ShipDef f = TestWorlds.fighter();
    Map<String, Double> equipment = new LinkedHashMap<>();
    for (String item : ShipDef.EQUIPMENT) {
      equipment.put(item, 0.5);
    }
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
        f.weapons(),
        equipment,
        Map.of());
  }

  private static Simulation duel(LevelDef level, Ability ability) {
    return Simulations.create(
        new MatchSetup(
            level,
            TestWorlds.tuning(),
            TestWorlds.modern(),
            List.of(TestWorlds.cannon()),
            List.of(new Pilot(equipped(), 0, 3, ability), new Pilot(equipped(), 1, 3)),
            0L));
  }

  private static LevelDef open(double otherX, double otherY) {
    return TestWorlds.level(100_000, 100_000)
        .spawn(10_000, 50_000, 0)
        .spawn(otherX, otherY, 180)
        .build();
  }

  @Test
  @Krav("FX_R06.04.11")
  void theJumpMovesTheShipAShortWayAlongItsNoseAtOnceAndThenTakesLongToCharge() {
    Simulation sim = duel(open(90_000, 90_000), Ability.JUMP);
    // At rest, the nose to the right: the jump goes along the nose.
    List<SimEvent> events = TestWorlds.runAll(sim, 1, List.of(PRESS, IDLE));
    SimEvent.Jumped jump =
        events.stream()
            .filter(SimEvent.Jumped.class::isInstance)
            .map(SimEvent.Jumped.class::cast)
            .findFirst()
            .orElseThrow();
    assertEquals(120, jump.toX() - jump.fromX(), 1e-6, "jump.distance along the nose");
    assertEquals(0, jump.toY() - jump.fromY(), 1e-6);
    assertEquals(10_120, sim.view().ship(0).x(), 1e-6, "the ship is there in the same step");
    assertEquals(jump.fromX(), 10_000, 1e-6);
    assertEquals(0, sim.view().ship(0).speed(), 1e-9, "it keeps its velocity");
    // A long charge: six seconds, shown in the status, before the next jump.
    assertEquals(6, sim.view().status(0).abilityCharge(), 0.01);
    TestWorlds.runAll(sim, 1, List.of(IDLE, IDLE));
    List<SimEvent> soon = new ArrayList<>();
    for (int t = 0; t < 6 * 120 - 10; t += 20) {
      soon.addAll(TestWorlds.runAll(sim, 10, List.of(PRESS, IDLE)));
      soon.addAll(TestWorlds.runAll(sim, 10, List.of(IDLE, IDLE)));
    }
    assertEquals(0, soon.stream().filter(SimEvent.Jumped.class::isInstance).count(), "charging");
    TestWorlds.runAll(sim, 20, List.of(IDLE, IDLE));
    assertEquals(0, sim.view().status(0).abilityCharge(), 1e-9);
    List<SimEvent> again = TestWorlds.runAll(sim, 1, List.of(PRESS, IDLE));
    assertEquals(1, again.stream().filter(SimEvent.Jumped.class::isInstance).count());
    assertEquals(10_240, sim.view().ship(0).x(), 1e-6);
  }

  @Test
  @Krav("FX_R06.04.11")
  void theJumpGoesAlongTheNoseWhicheverWayTheNosePoints() {
    // The nose at 120 degrees, up and to the left: the landing lies 120 e along it, not along +x.
    LevelDef turned =
        TestWorlds.level(100_000, 100_000)
            .spawn(50_000, 50_000, 120)
            .spawn(90_000, 90_000, 180)
            .build();
    Simulation sim = duel(turned, Ability.JUMP);
    double heading = sim.view().ship(0).heading();
    assertEquals(StrictMath.toRadians(120), heading, 1e-9, "the nose as the start point gives it");
    List<SimEvent> events = TestWorlds.runAll(sim, 1, List.of(PRESS, IDLE));
    SimEvent.Jumped jump =
        events.stream()
            .filter(SimEvent.Jumped.class::isInstance)
            .map(SimEvent.Jumped.class::cast)
            .findFirst()
            .orElseThrow();
    assertEquals(120 * StrictMath.cos(heading), jump.toX() - jump.fromX(), 1e-6, "along the nose");
    assertEquals(120 * StrictMath.sin(heading), jump.toY() - jump.fromY(), 1e-6, "along the nose");
    assertEquals(50_000 - 60, sim.view().ship(0).x(), 1e-6, "landed to the left");
    assertEquals(50_000 + 120 * StrictMath.sin(heading), sim.view().ship(0).y(), 1e-6, "and up");
  }

  @Test
  @Krav("FX_R06.04.11")
  void aShipMovingAcrossItsNoseJumpsAlongTheNoseNotAlongItsTravel() {
    // Thrust along +x, then turn the nose to 120 degrees and coast: the ship travels along +x
    // with its nose pointing up and to the left. The jump goes along the nose.
    Simulation sim = duel(open(90_000, 90_000), Ability.JUMP);
    float nose = (float) StrictMath.toRadians(120);
    TestWorlds.runAll(sim, 60, List.of(new PlayerInput(0f, 1f, 0, 0f), IDLE));
    TestWorlds.runAll(sim, 120, List.of(new PlayerInput(0f, 0f, 0, nose), IDLE));
    double heading = sim.view().ship(0).heading();
    assertEquals(nose, heading, 1e-6, "the nose turned to 120 degrees");
    double vx = sim.view().ship(0).velocityX();
    double vy = sim.view().ship(0).velocityY();
    assertTrue(vx > 50, "the ship travels along +x: " + vx);
    assertEquals(0, vy, 1e-6, "and only along +x");
    List<SimEvent> events =
        TestWorlds.runAll(
            sim, 1, List.of(new PlayerInput(0f, 0f, PlayerInput.BUTTON_ABILITY, nose), IDLE));
    SimEvent.Jumped jump =
        events.stream()
            .filter(SimEvent.Jumped.class::isInstance)
            .map(SimEvent.Jumped.class::cast)
            .findFirst()
            .orElseThrow();
    assertEquals(120 * StrictMath.cos(heading), jump.toX() - jump.fromX(), 1e-6, "along the nose");
    assertEquals(120 * StrictMath.sin(heading), jump.toY() - jump.fromY(), 1e-6, "along the nose");
    assertEquals(vx, sim.view().ship(0).velocityX(), 1e-6, "it keeps its velocity");
  }

  @Test
  @Krav("FX_R06.04.11")
  void theJumpStopsShortOfAWallInsteadOfPassingIt() {
    LevelDef walled =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 50_000, 0)
            .spawn(90_000, 90_000, 180)
            .box("wall", 10_060, 49_000, 10_080, 51_000)
            .build();
    Simulation sim = duel(walled, Ability.JUMP);
    TestWorlds.runAll(sim, 1, List.of(PRESS, IDLE));
    double x = sim.view().ship(0).x();
    assertTrue(x > 10_030 && x <= 10_060 - 6, "short of the wall, clear of it: " + x);
    // Against the wall's face there is no room to jump: nothing happens and nothing is spent.
    Simulation stuck =
        duel(
            TestWorlds.level(100_000, 100_000)
                .spawn(10_000, 50_000, 0)
                .spawn(90_000, 90_000, 180)
                .box("wall", 10_007, 49_000, 10_080, 51_000)
                .build(),
            Ability.JUMP);
    List<SimEvent> events = TestWorlds.runAll(stuck, 1, List.of(PRESS, IDLE));
    assertEquals(0, events.stream().filter(SimEvent.Jumped.class::isInstance).count());
    assertEquals(0, stuck.view().status(0).abilityCharge(), 1e-9);
  }

  @Test
  @Krav("FX_R06.04.12")
  void theShieldPulseEmptiesTheShieldInASmallWaveThatPushesOthersAndNotItsOwnShip() {
    // The other fighter 30 e to the right, within the share of the reach where a wave hurts.
    Simulation sim = duel(open(10_030, 50_000), Ability.SHIELD_PULSE);
    double shield = sim.view().status(0).shield();
    assertTrue(shield > 0);
    List<SimEvent> events = new ArrayList<>(TestWorlds.runAll(sim, 1, List.of(PRESS, IDLE)));
    assertEquals(0, sim.view().status(0).shield(), 1e-9, "the shield is emptied");
    SimEvent.ShieldPulsed pulse =
        events.stream()
            .filter(SimEvent.ShieldPulsed.class::isInstance)
            .map(SimEvent.ShieldPulsed.class::cast)
            .findFirst()
            .orElseThrow();
    assertEquals(shield * 15, pulse.impulse(), 1e-9, "shieldPulse.impulsePerShield per point");
    SimEvent.Exploded wave =
        events.stream()
            .filter(SimEvent.Exploded.class::isInstance)
            .map(SimEvent.Exploded.class::cast)
            .findFirst()
            .orElseThrow();
    assertEquals(160, wave.reach(), "a small wave: shieldPulse.reach");
    assertEquals(10_000, wave.x(), 1e-9);
    events.addAll(TestWorlds.runAll(sim, 60, List.of(IDLE, IDLE)));
    assertEquals(0, sim.view().ship(0).speed(), 1e-9, "its own ship is not pushed");
    assertTrue(sim.view().ship(1).velocityX() > 20, "the other is thrown away");
    double hurt =
        events.stream()
            .filter(e -> e instanceof SimEvent.Damaged d && d.slot() == 1)
            .mapToDouble(
                e -> ((SimEvent.Damaged) e).shieldLoss() + ((SimEvent.Damaged) e).hullLoss())
            .sum();
    assertTrue(hurt > 0, "and hurt a little: " + hurt);
    assertEquals(
        0,
        events.stream().filter(e -> e instanceof SimEvent.Damaged d && d.slot() == 0).count(),
        "its own ship takes nothing");
    // With the shield empty the button does nothing; it recharges after its pause.
    List<SimEvent> empty = TestWorlds.runAll(sim, 1, List.of(PRESS, IDLE));
    assertEquals(0, empty.stream().filter(SimEvent.ShieldPulsed.class::isInstance).count());
  }

  @Test
  @Krav("FX_R07.03.09")
  void theShieldPulseIsNotSentInsideAZoneThatForbidsFiringAsNoWeaponFiresThere() {
    // The flight-lab judge's case at the W8 gate (B1): the other fighter 30 e away, both inside
    // a shelter like Bastionerna's. Without the ban the same zone lets the pulse go.
    for (boolean noFire : new boolean[] {true, false}) {
      Point none = new Point(0, 0);
      LevelDef level =
          TestWorlds.level(100_000, 100_000)
              .spawn(10_000, 50_000, 0)
              .spawn(10_030, 50_000, 180)
              .zone("skydd", 9_900, 49_900, 10_100, 50_100, none, 0, none, 0, noFire)
              .build();
      Simulation sim = duel(level, Ability.SHIELD_PULSE);
      double shield = sim.view().status(0).shield();
      List<SimEvent> events = new ArrayList<>(TestWorlds.runAll(sim, 1, List.of(PRESS, IDLE)));
      events.addAll(TestWorlds.runAll(sim, 60, List.of(IDLE, IDLE)));
      long pulses = events.stream().filter(SimEvent.ShieldPulsed.class::isInstance).count();
      double hurt =
          events.stream()
              .filter(e -> e instanceof SimEvent.Damaged d && d.slot() == 1)
              .mapToDouble(
                  e -> ((SimEvent.Damaged) e).shieldLoss() + ((SimEvent.Damaged) e).hullLoss())
              .sum();
      if (noFire) {
        assertEquals(0, pulses, "no pulse where no weapon fires");
        assertEquals(shield, sim.view().status(0).shield(), 1e-9, "the shield is kept");
        assertEquals(0, sim.view().ship(1).speed(), 1e-9, "the other is not pushed");
        assertEquals(0, hurt, 1e-9, "nor hurt");
      } else {
        assertEquals(1, pulses, "a zone without the ban lets it go");
        assertTrue(sim.view().ship(1).speed() > 20, "and it pushes the other");
      }
    }
  }

  @Test
  @Krav({"FX_R06.04.11", "FX_R06.04.12"})
  void aShipWithoutTheJumpOrThePulseDoesNothingWithThem() {
    Simulation sim = duel(open(10_060, 50_000), Ability.AFTERBURNER);
    List<SimEvent> events = TestWorlds.runAll(sim, 1, List.of(PRESS, IDLE));
    assertEquals(0, events.stream().filter(SimEvent.Jumped.class::isInstance).count());
    assertEquals(0, events.stream().filter(SimEvent.ShieldPulsed.class::isInstance).count());
    assertEquals(0, sim.view().status(0).abilityCharge(), 1e-9);
  }
}
