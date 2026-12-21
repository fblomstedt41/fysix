package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipStatus;
import net.force2dev.fysix2.sim.api.ShotState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The cannon, its shots, and the damage they do (W3). */
class CannonTest {

  private static final PlayerInput FIRE =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);
  private static final PlayerInput IDLE = PlayerInput.NONE;

  /** A shooter at (10 000, 10 000) pointing right, and a target a given distance to its right. */
  private static LevelDef range(double distance) {
    return TestWorlds.level(100_000, 100_000)
        .spawn(10_000, 10_000, 0)
        .spawn(10_000 + distance, 10_000, 180)
        .build();
  }

  private static MatchSetup setup(LevelDef level, RuleSet rules, WeaponDef weapon, int... teams) {
    ShipDef ship = shipWith(weapon.id());
    List<Pilot> pilots = new ArrayList<>();
    for (int i = 0; i < level.spawns().size(); i++) {
      pilots.add(new Pilot(ship, teams.length > i ? teams[i] : i, 3));
    }
    return new MatchSetup(level, TestWorlds.tuning(), rules, List.of(weapon), pilots, 0L);
  }

  private static ShipDef shipWith(String weapon) {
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
        List.of(weapon));
  }

  private static WeaponDef weapon(double muzzleSpeed, double life, double gravityFactor) {
    WeaponDef c = TestWorlds.cannon();
    return new WeaponDef(
        FormatVersion.WEAPON,
        "test",
        muzzleSpeed,
        c.fireRate(),
        c.shotMass(),
        c.shotRadius(),
        c.damage(),
        c.impactDamage(),
        life,
        gravityFactor,
        c.energyCost(),
        0,
        c.maxLive());
  }

  private static Simulation duel(double distance) {
    return Simulations.create(setup(range(distance), TestWorlds.modern(), TestWorlds.cannon()));
  }

  private static <T extends SimEvent> List<T> only(List<SimEvent> events, Class<T> type) {
    List<T> found = new ArrayList<>();
    for (SimEvent event : events) {
      if (type.isInstance(event)) {
        found.add(type.cast(event));
      }
    }
    return found;
  }

  @Test
  @Krav({"FX_R06.01", "FX_R06.04.01", "FX_R18.19"})
  void aShotLeavesWithTheShipsVelocityPlusTheMuzzleSpeedAlongTheNose() {
    Simulation sim = duel(5000);
    // Half a second of thrust to the right: 100 e/s. Then point up and wait until the nose is
    // there.
    TestWorlds.runAll(sim, 60, List.of(TestWorlds.thrust(), IDLE));
    PlayerInput up = new PlayerInput(0f, 0f, 0, (float) (Math.PI / 2));
    TestWorlds.runAll(sim, 120, List.of(up, IDLE));
    assertEquals(Math.PI / 2, sim.view().ship(0).heading(), 1e-6);
    List<SimEvent> events =
        TestWorlds.runAll(
            sim,
            1,
            List.of(new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, (float) (Math.PI / 2)), IDLE));
    assertEquals(1, only(events, SimEvent.Fired.class).size());
    assertEquals(0, only(events, SimEvent.Fired.class).get(0).slot());
    assertEquals("cannon", only(events, SimEvent.Fired.class).get(0).weaponId());
    ShotState shot = sim.view().shot(0);
    // The aim is given in single precision, so the nose is up to a ten-millionth of a radian off.
    assertEquals(100.0, shot.velocityX(), 1e-3, "the ship's motion is kept");
    assertEquals(600.0, shot.velocityY(), 1e-3, "plus the muzzle speed along the nose");
    assertEquals(0, shot.owner());
  }

  @Test
  @Krav({"FX_R05.11", "FX_R05.02"})
  void shotsFallInGravityAndCanCircleABodyUntilTheirLifeIsOver() {
    // A body that pulls 60 e/s² at 1500 e from its centre: a shot at 300 e/s there goes around it.
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .body("planet", 50_000, 50_000, 500, 540, 20_000)
            .spawn(50_000, 51_500, 0)
            .spawn(10_000, 10_000, 0)
            .build();
    WeaponDef orbiting = weapon(300, 3, 1);
    Simulation sim = Simulations.create(setup(level, TestWorlds.modern(), orbiting));
    TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE));
    assertEquals(1, sim.view().shotCount());
    double nearest = Double.MAX_VALUE;
    double farthest = 0;
    for (int t = 0; t < 120 * 3 - 2; t++) {
      TestWorlds.runAll(sim, 1, List.of(IDLE, IDLE));
      ShotState shot = sim.view().shot(0);
      double r = Math.hypot(shot.x() - 50_000, shot.y() - 50_000);
      nearest = Math.min(nearest, r);
      farthest = Math.max(farthest, r);
    }
    assertTrue(nearest > 1500 * 0.97 && farthest < 1500 * 1.03, nearest + " to " + farthest);
    ShotState last = sim.view().shot(0);
    assertTrue(last.velocityY() < -50, "it has turned around the body: " + last);
    TestWorlds.runAll(sim, 3, List.of(IDLE, IDLE));
    assertEquals(0, sim.view().shotCount(), "gone when its three seconds are over");
    // Without gravity the same shot goes straight.
    Simulation straight = Simulations.create(setup(level, TestWorlds.modern(), weapon(300, 3, 0)));
    TestWorlds.runAll(straight, 1, List.of(FIRE, IDLE));
    ShotState first = straight.view().shot(0);
    TestWorlds.runAll(straight, 119, List.of(IDLE, IDLE));
    assertEquals(first.velocityX(), straight.view().shot(0).velocityX(), 0.0);
    assertEquals(first.velocityY(), straight.view().shot(0).velocityY(), 0.0);
  }

  @Test
  @Krav({"FX_R06.03", "FX_R06.02", "FX_R06.04.01"})
  void theCannonFiresSixTimesASecondAndNeverHasMoreThanTwelveInTheAir() {
    Simulation sim = duel(50_000);
    List<SimEvent> events = new ArrayList<>();
    int most = 0;
    for (int t = 0; t < 120 * 3; t++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE)));
      most = Math.max(most, sim.view().shotCount());
    }
    List<SimEvent.Fired> fired = only(events, SimEvent.Fired.class);
    assertEquals(12, most, "at most twelve in the air, and twelve are reached");
    // Six a second for two seconds; then the twelfth is in the air and no more leave until the
    // first one's three seconds are over.
    assertEquals(20, fired.get(1).tick() - fired.get(0).tick(), "a sixth of a second apart");
    assertEquals(12, fired.size(), "no thirteenth before the first one's three seconds are over");
  }

  @Test
  @Krav({"FX_R03.08", "FX_R06.02"})
  void everyShotCostsEnergyAndTheEnergyRechargesItself() {
    Simulation sim = duel(50_000);
    TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE));
    // 100 to start, 4 for the shot, and a 120th of 20 back in the same step.
    assertEquals(100 - 4 + 20.0 / 120, sim.view().status(0).energy(), 1e-9);
    TestWorlds.runAll(sim, 120, List.of(IDLE, IDLE));
    assertEquals(100.0, sim.view().status(0).energy(), 1e-9, "full again, and no more than full");
    // A weapon that costs more than the ship has does not fire.
    WeaponDef greedy =
        new WeaponDef(FormatVersion.WEAPON, "greedy", 600, 6, 0.05, 1.5, 10, 0, 3, 1, 101, 0, 12);
    Simulation broke = Simulations.create(setup(range(50_000), TestWorlds.modern(), greedy));
    assertEquals(
        List.of(), only(TestWorlds.runAll(broke, 120, List.of(FIRE, IDLE)), SimEvent.Fired.class));
  }

  @Test
  @Krav({"FX_R06.05", "FX_R06.06", "FX_R03.08", "FX_R18.08", "FX_R18.19"})
  void theShieldTakesTheDamageFirstAndRechargesAfterAPause() {
    Simulation sim = duel(300);
    List<SimEvent> events = new ArrayList<>();
    // One shot: 300 e at 600 e/s, so it arrives after about half a second.
    events.addAll(TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE)));
    events.addAll(TestWorlds.runAll(sim, 70, List.of(IDLE, IDLE)));
    List<SimEvent.Damaged> hits = only(events, SimEvent.Damaged.class);
    assertEquals(1, hits.size());
    SimEvent.Damaged hit = hits.get(0);
    // The cannon's 10, and 0.0005 per unit of kinetic energy: half of 0.05 times 600² is 9000.
    assertEquals(10 + 0.0005 * 9000, hit.shieldLoss(), 1e-6);
    assertEquals(0.0, hit.hullLoss());
    assertEquals(1, hit.slot());
    assertEquals(0, hit.by());
    assertEquals(50 - 14.5, sim.view().status(1).shield(), 1e-6);
    // Fire for a second more: the shield is gone and the hull takes what the shield cannot.
    for (int t = 0; t < 120; t++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE)));
    }
    events.addAll(TestWorlds.runAll(sim, 120, List.of(IDLE, IDLE)));
    hits = only(events, SimEvent.Damaged.class);
    assertEquals(7, hits.size());
    boolean shieldGone = false;
    for (SimEvent.Damaged h : hits) {
      if (h.hullLoss() > 0) {
        shieldGone = true;
      } else {
        assertFalse(shieldGone, "once the hull is hurt the shield takes nothing: " + h);
      }
    }
    assertTrue(shieldGone);
    ShipStatus hurt = sim.view().status(1);
    assertTrue(hurt.hull() < 100);
    assertEquals(0.0, hurt.shield());
    // Three seconds without damage, then 10 points a second, counted in decimals.
    long lastHit = hits.get(hits.size() - 1).tick();
    runUntil(sim, lastHit + 350);
    assertEquals(0.0, sim.view().status(1).shield(), "nothing before three seconds");
    runUntil(sim, lastHit + 400);
    double started = sim.view().status(1).shield();
    assertTrue(started > 0, "recharging after three seconds");
    TestWorlds.runAll(sim, 120, List.of(IDLE, IDLE));
    assertEquals(10.0, sim.view().status(1).shield() - started, 1e-6, "10 points in a second");
    assertEquals(hurt.hull(), sim.view().status(1).hull(), "the hull does not mend itself");
  }

  @Test
  @Krav("FX_R03.08")
  void theShieldRechargesOnTheShipsEnergy() {
    Simulation sim = duel(300);
    List<SimEvent> events = new ArrayList<>(TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE)));
    events.addAll(TestWorlds.runAll(sim, 70, List.of(IDLE, IDLE)));
    long hit = only(events, SimEvent.Damaged.class).get(0).tick();
    assertEquals(100.0, sim.view().status(1).energy(), 1e-9, "the target never fired");
    // Three seconds after the hit the shield fills by 10 a second, and each step the energy pays
    // for it: the energy's own 20 a second cannot top it up past full, so it stands lower by the
    // shield's 10 a second.
    runUntil(sim, hit + 400);
    assertTrue(sim.view().status(1).shield() < 50, "still filling");
    assertEquals(100 - 10.0 / 120, sim.view().status(1).energy(), 1e-9, "the shield's draw");
    // Once the shield is full, the energy is full again.
    TestWorlds.runAll(sim, 240, List.of(IDLE, IDLE));
    assertEquals(50.0, sim.view().status(1).shield(), 1e-9);
    assertEquals(100.0, sim.view().status(1).energy(), 1e-9);
  }

  private static void runUntil(Simulation sim, long tick) {
    while (sim.tick() < tick) {
      TestWorlds.runAll(sim, 1, List.of(IDLE, IDLE));
    }
  }

  @Test
  @Krav("FX_R06.06")
  void aFasterHitDoesMoreDamage() {
    // The same shot against a target coming toward it at 200 e/s: 800 e/s relative.
    Simulation sim = duel(2000);
    List<SimEvent> events = new ArrayList<>();
    events.addAll(TestWorlds.runAll(sim, 120, List.of(IDLE, TestWorlds.thrust())));
    double closing = -sim.view().ship(1).velocityX();
    assertEquals(200.0, closing, 1e-6);
    events.addAll(TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE)));
    for (int t = 0; t < 600 && only(events, SimEvent.Damaged.class).isEmpty(); t++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(IDLE, IDLE)));
    }
    SimEvent.Damaged hit = only(events, SimEvent.Damaged.class).get(0);
    assertEquals(10 + 0.0005 * 0.5 * 0.05 * 800 * 800, hit.shieldLoss(), 1e-6);
  }

  @Test
  @Krav({"FX_R06.09", "FX_R06.05"})
  void hitsShotsAndTheShipDestroyedAreBookedOnTheRightPlayer() {
    Simulation sim = duel(300);
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 120 * 6 && !sim.view().status(1).destroyed(); t++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE)));
    }
    List<SimEvent.Destroyed> destroyed = only(events, SimEvent.Destroyed.class);
    assertEquals(1, destroyed.size());
    assertEquals(1, destroyed.get(0).slot());
    assertEquals(0, destroyed.get(0).by());
    assertEquals(SimEvent.DamageCause.SHOT, destroyed.get(0).cause());
    assertTrue(only(events, SimEvent.Fired.class).stream().allMatch(f -> f.slot() == 0));
    List<SimEvent.Damaged> hits = only(events, SimEvent.Damaged.class);
    assertTrue(hits.stream().allMatch(h -> h.slot() == 1 && h.by() == 0));
    double total = hits.stream().mapToDouble(h -> h.shieldLoss() + h.hullLoss()).sum();
    assertEquals(150.0, total, 1e-6, "shield and hull, and not a point more");
    ShipStatus status = sim.view().status(1);
    assertEquals(0.0, status.hull());
    assertTrue(status.destroyed());
    // A destroyed ship is out of play: it is not hit and does not move.
    double x = sim.view().ship(1).x();
    List<SimEvent> after = TestWorlds.runAll(sim, 120, List.of(FIRE, TestWorlds.thrust()));
    assertEquals(List.of(), only(after, SimEvent.Damaged.class));
    assertEquals(x, sim.view().ship(1).x());
  }

  @Test
  @Krav("FX_R06.08")
  void aShipsOwnShotsCanHitItAfterHalfASecondUnlessTheRulesSayNo() {
    // A shot without muzzle speed stays with the ship that fired it.
    WeaponDef dud = weapon(0, 3, 1);
    LevelDef level = range(5000);
    Simulation sim = Simulations.create(setup(level, TestWorlds.modern(), dud));
    List<SimEvent> events = new ArrayList<>(TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE)));
    events.addAll(TestWorlds.runAll(sim, 120, List.of(IDLE, IDLE)));
    List<SimEvent.Damaged> hits = only(events, SimEvent.Damaged.class);
    assertEquals(1, hits.size());
    assertEquals(0, hits.get(0).slot());
    assertEquals(0, hits.get(0).by());
    // Fired in step 0, it moves from step 1; it is half a second old after 60 steps of flight.
    assertEquals(61, hits.get(0).tick());
    RuleSet noSelfHit = withSelfHitAndFriendlyFire(false, false);
    Simulation safe = Simulations.create(setup(level, noSelfHit, dud));
    List<SimEvent> none = new ArrayList<>(TestWorlds.runAll(safe, 1, List.of(FIRE, IDLE)));
    none.addAll(TestWorlds.runAll(safe, 120, List.of(IDLE, IDLE)));
    assertEquals(List.of(), only(none, SimEvent.Damaged.class));
  }

  @Test
  @Krav("FX_R06.08")
  void shotsHurtATeammateOnlyWhenTheRulesAllowIt() {
    LevelDef level = range(300);
    WeaponDef cannon = TestWorlds.cannon();
    Simulation friends = Simulations.create(setup(level, TestWorlds.modern(), cannon, 0, 0));
    List<SimEvent> events = new ArrayList<>(TestWorlds.runAll(friends, 1, List.of(FIRE, IDLE)));
    events.addAll(TestWorlds.runAll(friends, 120, List.of(IDLE, IDLE)));
    assertEquals(List.of(), only(events, SimEvent.Damaged.class), "the shot passes the teammate");
    Simulation rough =
        Simulations.create(setup(level, withSelfHitAndFriendlyFire(true, true), cannon, 0, 0));
    List<SimEvent> hurt = new ArrayList<>(TestWorlds.runAll(rough, 1, List.of(FIRE, IDLE)));
    hurt.addAll(TestWorlds.runAll(rough, 120, List.of(IDLE, IDLE)));
    assertEquals(1, only(hurt, SimEvent.Damaged.class).size());
  }

  private static RuleSet withSelfHitAndFriendlyFire(boolean selfHit, boolean friendlyFire) {
    RuleSet m = TestWorlds.modern();
    return new RuleSet(
        m.formatVersion(),
        "test",
        "Test",
        List.of(),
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
        selfHit,
        friendlyFire);
  }

  @Test
  void aShotEndsAtTheFirstWallOrBodyItMeetsEvenAThinOne() {
    // A wall 1 e thick between the ships: a shot covers 5 e a step and must not pass it.
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .wall("thin", 10_150, 9_000, 10_151, 9_000, 10_151, 11_000, 10_150, 11_000)
            .body("moon", 10_000, 10_600, 100, 10, 300)
            .spawn(10_000, 10_000, 0)
            .spawn(10_300, 10_000, 180)
            .build();
    Simulation sim = Simulations.create(setup(level, TestWorlds.modern(), TestWorlds.cannon()));
    List<SimEvent> events = new ArrayList<>(TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE)));
    events.addAll(TestWorlds.runAll(sim, 60, List.of(IDLE, IDLE)));
    assertEquals(0, sim.view().shotCount());
    assertEquals(List.of(), only(events, SimEvent.Damaged.class));
    // Fired straight up, the next shot ends on the moon above.
    PlayerInput up = new PlayerInput(0f, 0f, 0, (float) (Math.PI / 2));
    TestWorlds.runAll(sim, 120, List.of(up, IDLE));
    TestWorlds.runAll(
        sim,
        1,
        List.of(new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, (float) (Math.PI / 2)), IDLE));
    assertEquals(1, sim.view().shotCount());
    TestWorlds.runAll(sim, 120, List.of(up, IDLE));
    assertEquals(0, sim.view().shotCount(), "ended on the moon long before its life was over");
  }

  @Test
  @Krav("FX_R09.10")
  void withoutWeaponsInTheRulesNothingFiresAndTheFlightLabHasNoWeapons() {
    RuleSet m = TestWorlds.modern();
    RuleSet unarmed =
        new RuleSet(
            m.formatVersion(),
            "unarmed",
            "Unarmed",
            List.of(),
            3,
            0,
            false,
            1,
            1,
            true,
            false,
            true,
            true,
            true,
            true,
            1,
            true,
            false);
    Simulation sim = Simulations.create(setup(range(300), unarmed, TestWorlds.cannon()));
    assertEquals(
        List.of(), only(TestWorlds.runAll(sim, 120, List.of(FIRE, FIRE)), SimEvent.Fired.class));
    Simulation lab = Simulations.create(range(300), TestWorlds.tuning(), 2);
    assertEquals(
        List.of(), only(TestWorlds.runAll(lab, 120, List.of(FIRE, FIRE)), SimEvent.Fired.class));
    assertEquals(
        new ShipStatus(
            0, 0, 0, 0, false, 1, 0, 0, 0, false, false, Ability.NONE, List.of(), 0, 0, 1, 1, 0),
        lab.view().status(1));
  }

  @Test
  @Krav("FX_R06.03")
  void theLimitOfShotsInTheAirIsForEachShipOnItsOwn() {
    Simulation sim = duel(50_000);
    TestWorlds.runAll(sim, 120 * 3 - 10, List.of(FIRE, FIRE));
    int[] live = new int[2];
    for (int i = 0; i < sim.view().shotCount(); i++) {
      live[sim.view().shot(i).owner()]++;
    }
    assertEquals(12, live[0]);
    assertEquals(12, live[1], "the second ship has twelve of its own");
  }

  @Test
  @Krav("FX_R06.09")
  void hitsAndTheShipDestroyedAreBookedOnTheSecondPlayerWhenItShoots() {
    Simulation sim = duel(300);
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 120 * 6 && !sim.view().status(0).destroyed(); t++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(IDLE, FIRE)));
    }
    assertTrue(only(events, SimEvent.Fired.class).stream().allMatch(f -> f.slot() == 1));
    List<SimEvent.Damaged> hits = only(events, SimEvent.Damaged.class);
    assertTrue(!hits.isEmpty());
    assertTrue(hits.stream().allMatch(h -> h.slot() == 0 && h.by() == 1), hits.toString());
    SimEvent.Destroyed destroyed = only(events, SimEvent.Destroyed.class).get(0);
    assertEquals(0, destroyed.slot());
    assertEquals(1, destroyed.by());
  }

  @Test
  @Krav("FX_R09.10")
  void theRuleSetsDamageFactorScalesTheDamage() {
    RuleSet m = TestWorlds.modern();
    RuleSet hard =
        new RuleSet(
            m.formatVersion(),
            "hard",
            "Hard",
            List.of(),
            3,
            0,
            true,
            2,
            1,
            true,
            false,
            true,
            true,
            true,
            true,
            1,
            true,
            false);
    Simulation sim = Simulations.create(setup(range(300), hard, TestWorlds.cannon()));
    List<SimEvent> events = new ArrayList<>(TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE)));
    events.addAll(TestWorlds.runAll(sim, 70, List.of(IDLE, IDLE)));
    assertEquals(2 * 14.5, only(events, SimEvent.Damaged.class).get(0).shieldLoss(), 1e-6);
  }

  @Test
  @Krav({"FX_R06.01", "FX_R04.15"})
  void aShotLeavesAShipThatIsAtTheHardCap() {
    // Under Klassisk the engine is not held back: after ten seconds the ship is at 1500 e/s.
    LevelDef open =
        TestWorlds.level(200_000, 100_000)
            .spawn(10_000, 50_000, 0)
            .spawn(10_000, 90_000, 0)
            .build();
    Simulation sim = Simulations.create(setup(open, TestWorlds.classic(), TestWorlds.cannon()));
    TestWorlds.runAll(sim, 120 * 10, List.of(TestWorlds.thrust(), IDLE));
    assertEquals(1500.0, sim.view().ship(0).speed(), 1e-6);
    List<SimEvent> events =
        new ArrayList<>(
            TestWorlds.runAll(
                sim,
                1,
                List.of(new PlayerInput(0f, 1f, PlayerInput.BUTTON_FIRE, Float.NaN), IDLE)));
    events.addAll(TestWorlds.runAll(sim, 240, List.of(TestWorlds.thrust(), IDLE)));
    assertEquals(List.of(), only(events, SimEvent.Damaged.class), "it does not hit its own ship");
    ShotState shot = sim.view().shot(0);
    assertTrue(shot.x() - sim.view().ship(0).x() > 500, "the shot is well ahead: " + shot);
    // A shot's hard cap is the hard cap plus its muzzle speed, 1500 + 600 e/s: it flies faster
    // than the hard cap of everything else.
    double speed = Math.hypot(shot.velocityX(), shot.velocityY());
    assertTrue(speed > 2000 && speed <= 2100 + 1e-9, "its speed: " + speed);
  }

  @Test
  @Krav("FX_R04.15")
  void aShotFallingTowardABodyGoesNoFasterThanTheHardCapPlusItsMuzzleSpeed() {
    // The hard cap set to 100 e/s: a cannon shot, 600 e/s from a ship that stands still, may go
    // 700 e/s. It falls toward a strong body ahead, which would bring it to some 850 e/s.
    LevelDef level =
        TestWorlds.level(40_000, 20_000)
            .spawn(10_000, 10_000, 0)
            .spawn(30_000, 18_000, 0)
            .body("heavy", 12_400, 10_000, 300, 2000, 6000)
            .build();
    MatchSetup base = setup(level, TestWorlds.modern(), TestWorlds.cannon());
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                TestWorlds.tuning().with("speed.hardCap", 100.0),
                base.rules(),
                base.weapons(),
                base.pilots(),
                0L));
    TestWorlds.runAll(
        sim, 1, List.of(new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN), IDLE));
    double fastest = 0;
    for (int t = 0; t < 240 && sim.view().shotCount() > 0; t++) {
      ShotState shot = sim.view().shot(0);
      fastest = Math.max(fastest, Math.hypot(shot.velocityX(), shot.velocityY()));
      TestWorlds.runAll(sim, 1, List.of(IDLE, IDLE));
    }
    assertEquals(700.0, fastest, 1e-6, "pulled up to the shot's cap and no faster");
  }

  @Test
  @Krav("FX_R04.15")
  void aShotFasterThanTheSoftCapKeepsItsSpeedInOpenSpace() {
    // Level B has no soft cap: a shot at 700 e/s, above the soft cap of 450, keeps its speed for
    // two seconds where nothing pulls.
    Simulation sim =
        Simulations.create(setup(range(20_000), TestWorlds.modern(), weapon(700, 3, 1)));
    TestWorlds.runAll(
        sim, 1, List.of(new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN), IDLE));
    TestWorlds.runAll(sim, 240, List.of(IDLE, IDLE));
    ShotState shot = sim.view().shot(0);
    assertEquals(700.0, Math.hypot(shot.velocityX(), shot.velocityY()), 1e-9, "after 2 s");
  }

  /** A weapon with the cannon's values, apart from those given. */
  private static WeaponDef unlike(
      double fireRate, double shotMass, double damage, double life, int maxLive) {
    WeaponDef c = TestWorlds.cannon();
    return new WeaponDef(
        FormatVersion.WEAPON,
        "test",
        c.muzzleSpeed(),
        fireRate,
        shotMass,
        c.shotRadius(),
        damage,
        c.impactDamage(),
        life,
        c.gravityFactor(),
        c.energyCost(),
        0,
        maxLive);
  }

  /**
   * Holds the trigger for a number of steps far from anything; the shots fired, and most in air.
   */
  private static int[] holdFire(WeaponDef weapon, int steps) {
    Simulation sim = Simulations.create(setup(range(50_000), TestWorlds.modern(), weapon));
    int fired = 0;
    int most = 0;
    for (int t = 0; t < steps; t++) {
      fired += only(TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE)), SimEvent.Fired.class).size();
      most = Math.max(most, sim.view().shotCount());
    }
    return new int[] {fired, most};
  }

  /** The shooter's energy after one shot far from anything. */
  private static double energyAfterOneShot(WeaponDef weapon) {
    Simulation sim = Simulations.create(setup(range(50_000), TestWorlds.modern(), weapon));
    TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE));
    return sim.view().status(0).energy();
  }

  /** One shot at a target 300 e away: what the target loses. */
  private static double hit(WeaponDef weapon) {
    Simulation sim = Simulations.create(setup(range(300), TestWorlds.modern(), weapon));
    List<SimEvent> events = new ArrayList<>(TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE)));
    for (int t = 0; t < 120 && only(events, SimEvent.Damaged.class).isEmpty(); t++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(IDLE, IDLE)));
    }
    List<SimEvent.Damaged> hurt = only(events, SimEvent.Damaged.class);
    assertEquals(1, hurt.size(), events.toString());
    return hurt.get(0).shieldLoss() + hurt.get(0).hullLoss();
  }

  @Test
  @Krav("FX_R06.02")
  void aWeaponUnlikeTheCannonFiresByTheValuesInItsOwnFile() {
    // Every value differs from the cannon's, so a value the simulation took from elsewhere shows.
    // Three shots a second for two seconds: six, where the cannon fires twelve.
    assertEquals(6, holdFire(unlike(3, 0.05, 10, 3, 12), 240)[0], "the fire rate");
    // At most two in the air, each living three seconds: two fired in two seconds.
    int[] capped = holdFire(unlike(6, 0.05, 10, 3, 2), 240);
    assertEquals(2, capped[0], "the cap on shots in the air");
    assertEquals(2, capped[1]);
    // A shot that lives half a second.
    Simulation sim =
        Simulations.create(setup(range(50_000), TestWorlds.modern(), unlike(6, 0.05, 10, 0.5, 12)));
    TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE));
    int alive = 0;
    while (sim.view().shotCount() > 0 && alive < 1000) {
      TestWorlds.runAll(sim, 1, List.of(IDLE, IDLE));
      alive++;
    }
    assertEquals(60, alive, 1, "half a second: the shot's life");
    // The damage, and the shot's mass, which enters through the energy of the hit: 0.0005 per unit
    // of kinetic energy, at 600 e/s against a ship at rest.
    double cannon = hit(unlike(6, 0.05, 10, 3, 12));
    double harder = hit(unlike(6, 0.05, 25, 3, 12));
    double heavier = hit(unlike(6, 0.2, 10, 3, 12));
    assertEquals(15.0, harder - cannon, 1e-9, "the damage");
    assertEquals(0.0005 * 0.5 * (0.2 - 0.05) * 600 * 600, heavier - cannon, 1e-6, "the mass");
    // The energy a shot costs: 25 where the cannon's costs 4.
    WeaponDef c = TestWorlds.cannon();
    WeaponDef costly =
        new WeaponDef(
            FormatVersion.WEAPON,
            "test",
            c.muzzleSpeed(),
            c.fireRate(),
            c.shotMass(),
            c.shotRadius(),
            c.damage(),
            c.impactDamage(),
            c.life(),
            c.gravityFactor(),
            25,
            0,
            c.maxLive());
    assertEquals(25.0 - c.energyCost(), energyAfterOneShot(c) - energyAfterOneShot(costly), 1e-9);
  }

  @Test
  @Krav("FX_R04.02")
  void aShotMovesWithTheVelocityItHasAfterTheStepsGravity() {
    // A pull straight down of 100 e/s², and a shot fired upwards.
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .uniformGravity(0, -100)
            .spawn(10_000, 10_000, 90)
            .spawn(60_000, 10_000, 0)
            .build();
    Simulation sim = Simulations.create(setup(level, TestWorlds.modern(), TestWorlds.cannon()));
    TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE));
    double dt = 1.0 / 120;
    for (int t = 0; t < 30; t++) {
      ShotState before = sim.view().shot(0);
      TestWorlds.runAll(sim, 1, List.of(IDLE, IDLE));
      ShotState after = sim.view().shot(0);
      assertEquals(before.velocityY() - 100 * dt, after.velocityY(), 1e-9, "gravity first");
      assertEquals(after.velocityX() * dt, after.x() - before.x(), 1e-9, "then the new velocity");
      assertEquals(after.velocityY() * dt, after.y() - before.y(), 1e-9, "step " + t);
    }
  }

  @Test
  @Krav({"FX_R05.03", "FX_R05.04", "FX_R01.03"})
  void aHitPassesTheShotsMomentumOnAndTheGunRecoilsSoNoneIsMadeOrLost() {
    // Two fighters at rest, 300 e apart, in empty space: whatever momentum there is afterwards was
    // made by the shot.
    Simulation sim = duel(300);
    double shooterMass = 10 + 100 * 0.01;
    double targetMass = shooterMass;
    double shotMass = TestWorlds.cannon().shotMass();
    TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE));
    // The gun recoils by the shot's momentum relative to the ship.
    assertEquals(-shotMass * 600 / shooterMass, sim.view().ship(0).velocityX(), 1e-9, "recoil");
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 120 && only(events, SimEvent.Damaged.class).isEmpty(); t++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(IDLE, IDLE)));
    }
    assertEquals(1, only(events, SimEvent.Damaged.class).size(), "the shot hit");
    double push = sim.view().ship(1).velocityX();
    assertEquals(shotMass * 600 / targetMass, push, 1e-9, "the shot's momentum, over the mass");
    assertTrue(push >= 2, "a cannon hit moves a fighter by at least 2 e/s: " + push);
    double momentum =
        shooterMass * sim.view().ship(0).velocityX() + targetMass * sim.view().ship(1).velocityX();
    assertEquals(0.0, momentum, 1e-9, "no momentum made or lost");
  }

  @Test
  @Krav({"FX_R05.03", "FX_R05.13"})
  void aShotMovesALooseObjectItHitsByItsMomentum() {
    // A stone of mass 100 at rest, 300 e in front of the gun.
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 10_000, 0)
            .spawn(60_000, 60_000, 0)
            .free("stone", 10_300, 10_000, 0, 0, 10, 100)
            .build();
    Simulation sim = Simulations.create(setup(level, TestWorlds.modern(), TestWorlds.cannon()));
    TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE));
    for (int t = 0; t < 120 && sim.view().shotCount() > 0; t++) {
      TestWorlds.runAll(sim, 1, List.of(IDLE, IDLE));
    }
    assertEquals(0, sim.view().shotCount(), "the shot ended on the stone");
    assertEquals(0.05 * 600 / 100, sim.view().freeBody(0).velocityX(), 1e-9);
  }

  @Test
  @Krav("FX_R06.09")
  void aShotKeepsItsOwnerWhenAnotherShotEndsBeforeIt() {
    // Two shooters fire in the same step. The first one's shot ends at once in a wall; the
    // second one's goes on and hits a third ship, and the hit is the second shooter's.
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .box("wall", 10_040, 9_000, 10_080, 11_000)
            .spawn(10_000, 10_000, 0)
            .spawn(10_000, 20_000, 0)
            .spawn(10_300, 20_000, 180)
            .build();
    Simulation sim = Simulations.create(setup(level, TestWorlds.modern(), TestWorlds.cannon()));
    List<SimEvent> events = new ArrayList<>(TestWorlds.runAll(sim, 1, List.of(FIRE, FIRE, IDLE)));
    for (int t = 0; t < 120 && only(events, SimEvent.Damaged.class).isEmpty(); t++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(IDLE, IDLE, IDLE)));
    }
    List<SimEvent.Damaged> hits = only(events, SimEvent.Damaged.class);
    assertEquals(1, hits.size(), events.toString());
    assertEquals(2, hits.get(0).slot());
    assertEquals(1, hits.get(0).by(), "the second shooter's shot");
  }
}
