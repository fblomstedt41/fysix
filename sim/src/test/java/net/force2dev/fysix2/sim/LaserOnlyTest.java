package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Rules that give every player the laser alone, and let one hit destroy a ship (FX_R06.12,
 * docs/adr/0113).
 */
class LaserOnlyTest {

  private static final PlayerInput FIRE =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);
  private static final PlayerInput SECOND =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_SECONDARY, Float.NaN);
  private static final PlayerInput IDLE = PlayerInput.NONE;

  /** Modern, with the one weapon and the one hit as given. */
  private static RuleSet rules(String onlyWeapon, boolean oneHit) {
    RuleSet m = TestWorlds.modern();
    return new RuleSet(
        m.formatVersion(),
        "test",
        "Test",
        m.standardFor(),
        m.lives(),
        m.timeLimit(),
        m.weapons(),
        m.damageFactor(),
        m.gravityFactor(),
        m.fuel(),
        m.deadlyWalls(),
        m.slingBonus(),
        m.softCap(),
        m.predictedPath(),
        m.autoZoom(),
        m.gameSpeed(),
        m.selfHit(),
        m.friendlyFire(),
        onlyWeapon,
        oneHit);
  }

  /** The fighter with the cannon in its first mount and the bomb in its second. */
  private static ShipDef cannonAndBomb() {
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
        List.of("cannon", "bomb"),
        f.equipment(),
        f.magazines());
  }

  /** Two fighters with the cannon and the bomb, 300 e apart, nose to nose, in open space. */
  private static MatchSetup duel(RuleSet rules, List<WeaponDef> weapons) {
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 50_000, 0)
            .spawn(10_300, 50_000, 180)
            .build();
    return new MatchSetup(
        level,
        TestWorlds.tuning(),
        rules,
        weapons,
        List.of(new Pilot(cannonAndBomb(), 0, 3), new Pilot(cannonAndBomb(), 1, 3)),
        0L);
  }

  private static final List<WeaponDef> BOTH =
      List.of(TestWorlds.cannon(), TestWorlds.bomb(), TestWorlds.laser());

  private static List<SimEvent> fire(Simulation sim, PlayerInput input) {
    return TestWorlds.runAll(sim, 1, List.of(input, IDLE));
  }

  @Test
  @Krav("FX_R06.12")
  void underLaserOnlyEveryShipFiresTheLaserAndOneHitDestroysAShipWithItsShieldAndHullFull() {
    Simulation sim = Simulations.create(duel(rules("laser", true), BOTH));
    assertEquals(TestWorlds.fighter().shield(), sim.view().status(1).shield());
    assertEquals(TestWorlds.fighter().hull(), sim.view().status(1).hull());
    List<SimEvent> events = fire(sim, FIRE);
    assertTrue(
        events.stream()
            .anyMatch(
                e ->
                    e instanceof SimEvent.Fired f && f.slot() == 0 && f.weaponId().equals("laser")),
        "the fighter, whose class carries the cannon and the bomb, fires the laser: " + events);
    assertTrue(
        events.stream()
            .anyMatch(
                e ->
                    e instanceof SimEvent.Destroyed d
                        && d.slot() == 1
                        && d.by() == 0
                        && d.cause() == SimEvent.DamageCause.SHOT),
        "one hit destroys: " + events);
    // The other way round as well: every ship has the laser alone.
    Simulation back = Simulations.create(duel(rules("laser", true), BOTH));
    List<SimEvent> other = TestWorlds.runAll(back, 1, List.of(IDLE, FIRE));
    assertTrue(other.stream().anyMatch(e -> e instanceof SimEvent.Destroyed d && d.slot() == 0));
  }

  @Test
  @Krav("FX_R06.12")
  void underLaserOnlyTheSecondMountFiresNothing() {
    Simulation sim = Simulations.create(duel(rules("laser", true), BOTH));
    for (int t = 0; t < 120; t++) {
      List<SimEvent> events = fire(sim, SECOND);
      assertFalse(events.stream().anyMatch(e -> e instanceof SimEvent.Fired), "step " + t);
    }
    assertFalse(sim.view().status(1).destroyed());
  }

  @Test
  void theLaserAloneHurtsByItsDamageWithoutTheOneHit() {
    Simulation sim = Simulations.create(duel(rules("laser", false), BOTH));
    List<SimEvent> events = fire(sim, FIRE);
    double hurt =
        events.stream()
            .filter(e -> e instanceof SimEvent.Damaged d && d.slot() == 1)
            .mapToDouble(
                e -> ((SimEvent.Damaged) e).shieldLoss() + ((SimEvent.Damaged) e).hullLoss())
            .sum();
    assertEquals(TestWorlds.laser().damage(), hurt, 1e-9);
    assertFalse(sim.view().status(1).destroyed());
  }

  @Test
  void theOneHitDestroysByTheClassesOwnWeaponTooButNotByAnythingButAShot() {
    Simulation sim = Simulations.create(duel(rules(null, true), BOTH));
    List<SimEvent> events = TestWorlds.runAll(sim, 120, List.of(FIRE, IDLE));
    assertTrue(
        events.stream()
            .anyMatch(e -> e instanceof SimEvent.Fired f && f.weaponId().equals("cannon")));
    assertTrue(events.stream().anyMatch(e -> e instanceof SimEvent.Destroyed d && d.slot() == 1));
    // Ramming the other ship is no shot: it hurts as before.
    Simulation ram = Simulations.create(duel(rules("laser", true), BOTH));
    List<SimEvent> crash = TestWorlds.runAll(ram, 120 * 3, List.of(TestWorlds.thrust(), IDLE));
    assertTrue(
        crash.stream()
            .anyMatch(
                e ->
                    e instanceof SimEvent.Damaged d
                        && d.cause() == SimEvent.DamageCause.SHIP
                        && d.hullLoss() + d.shieldLoss() > 0),
        "the ships met: " + crash);
    // The first blow of the ramming takes what its damage takes, not all of the shield and hull.
    SimEvent.Damaged first =
        crash.stream()
            .filter(e -> e instanceof SimEvent.Damaged d && d.cause() == SimEvent.DamageCause.SHIP)
            .map(e -> (SimEvent.Damaged) e)
            .findFirst()
            .orElseThrow();
    double full = TestWorlds.fighter().shield() + TestWorlds.fighter().hull();
    assertTrue(
        first.shieldLoss() + first.hullLoss() < full, "a ramming hurts by its damage: " + first);
    assertFalse(
        crash.stream()
            .anyMatch(
                e -> e instanceof SimEvent.Destroyed d && d.cause() == SimEvent.DamageCause.SHOT));
  }

  @Test
  void aWrecksShrapnelHurtsByItsDamageAndDestroysNoOneByOneHit() {
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 50_000, 0)
            .spawn(10_300, 50_000, 180)
            .spawn(10_300, 50_020, 180)
            .build();
    WeaponDef shrapnel =
        new WeaponDef(
            FormatVersion.WEAPON, "shrapnel", 300, 1, 0.02, 1, 4, 0.0005, 1.5, 1, 0, 0, 64);
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                TestWorlds.tuning(),
                rules("laser", true),
                List.of(TestWorlds.cannon(), TestWorlds.bomb(), TestWorlds.laser(), shrapnel),
                List.of(
                    new Pilot(cannonAndBomb(), 0, 3),
                    new Pilot(cannonAndBomb(), 1, 3),
                    new Pilot(cannonAndBomb(), 2, 3)),
                0L));
    List<SimEvent> events = TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE, IDLE));
    assertTrue(events.stream().anyMatch(e -> e instanceof SimEvent.Destroyed d && d.slot() == 1));
    events.addAll(TestWorlds.runAll(sim, 240, List.of(IDLE, IDLE, IDLE)));
    assertTrue(
        events.stream()
            .anyMatch(
                e ->
                    e instanceof SimEvent.Damaged d
                        && d.slot() == 2
                        && d.by() == 1
                        && d.cause() == SimEvent.DamageCause.SHOT),
        "the wreck's shrapnel hit the ship beside it: " + events);
    assertFalse(
        events.stream().anyMatch(e -> e instanceof SimEvent.Destroyed d && d.slot() == 2),
        "and did not destroy it");
  }

  @Test
  void theOneWeaponAndTheOneHitEnterTheStateSumOnlyWhenSet() {
    long modern = Simulations.create(duel(TestWorlds.modern(), BOTH)).stateHash();
    long neither = Simulations.create(duel(rules(null, false), BOTH)).stateHash();
    long hit = Simulations.create(duel(rules(null, true), BOTH)).stateHash();
    long laser = Simulations.create(duel(rules("laser", false), BOTH)).stateHash();
    long both = Simulations.create(duel(rules("laser", true), BOTH)).stateHash();
    assertEquals(modern, neither, "rules without them sum as before");
    assertEquals(4, java.util.stream.LongStream.of(neither, hit, laser, both).distinct().count());
    // A ship that carries the one weapon alone already is not changed by the arming: the rules'
    // own part of the sum tells the two apart.
    MatchSetup plain = duel(rules(null, false), BOTH);
    MatchSetup cannonOnly = duel(rules("cannon", false), BOTH);
    List<Pilot> fighters =
        List.of(new Pilot(TestWorlds.fighter(), 0, 3), new Pilot(TestWorlds.fighter(), 1, 3));
    long without = Simulations.create(withPilots(plain, fighters)).stateHash();
    long with = Simulations.create(withPilots(cannonOnly, fighters)).stateHash();
    assertTrue(without != with, "the one weapon is in the sum");
  }

  private static MatchSetup withPilots(MatchSetup setup, List<Pilot> pilots) {
    return new MatchSetup(
        setup.level(), setup.tuning(), setup.rules(), setup.weapons(), pilots, setup.seed());
  }

  @Test
  void aMatchWhoseOnlyWeaponItDoesNotHaveIsRefused() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            Simulations.create(
                duel(rules("laser", true), List.of(TestWorlds.cannon(), TestWorlds.bomb()))));
  }
}
