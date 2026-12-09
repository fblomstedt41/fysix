package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShotState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The weapons of W8: the spreader, the rocket, the homing missile and the laser (0080). */
class NewWeaponsTest {

  private static final PlayerInput FIRE = new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, 0f);
  private static final PlayerInput SECOND =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_SECONDARY, Float.NaN);
  private static final PlayerInput IDLE = PlayerInput.NONE;

  /** A fighter whose mounts carry the given weapons, with a magazine for each that takes rounds. */
  private static ShipDef carrying(WeaponDef... weapons) {
    ShipDef f = TestWorlds.fighter();
    List<String> ids = new ArrayList<>();
    java.util.Map<String, Integer> magazines = new java.util.LinkedHashMap<>();
    for (WeaponDef w : weapons) {
      ids.add(w.id());
      if (w.ammoCost() > 0) {
        magazines.put(w.id(), 6);
      }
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
        200,
        f.energyRate(),
        f.fuel(),
        f.fuelMass(),
        ids,
        f.equipment(),
        magazines);
  }

  /** Two ships: the first carries the weapons, the second is a plain fighter. */
  private static Simulation duel(LevelDef level, WeaponDef... weapons) {
    List<WeaponDef> all = new ArrayList<>(List.of(weapons));
    if (all.stream().noneMatch(w -> w.id().equals("cannon"))) {
      all.add(TestWorlds.cannon());
    }
    ShipDef armed = carrying(weapons);
    return Simulations.create(
        new MatchSetup(
            level,
            TestWorlds.tuning(),
            TestWorlds.modern(),
            all,
            List.of(
                new Pilot(armed, 0, 3, net.force2dev.fysix2.sim.api.Ability.NONE),
                new Pilot(TestWorlds.fighter(), 1, 3)),
            0L));
  }

  private static LevelDef open(double ox, double oy, double heading) {
    return TestWorlds.level(100_000, 100_000)
        .spawn(10_000, 50_000, 0)
        .spawn(10_000 + ox, 50_000 + oy, heading)
        .build();
  }

  private static double hurt(List<SimEvent> events, int slot) {
    return events.stream()
        .filter(e -> e instanceof SimEvent.Damaged d && d.slot() == slot)
        .mapToDouble(e -> ((SimEvent.Damaged) e).shieldLoss() + ((SimEvent.Damaged) e).hullLoss())
        .sum();
  }

  @Test
  @Krav("FX_R06.04.02")
  void theSpreaderFiresAFanOfShotsOnOnePressThatEndsAtAShortRange() {
    WeaponDef spreader = TestWorlds.spreader();
    Simulation sim = duel(open(50_000, 0, 0), spreader);
    double energy = sim.view().status(0).energy();
    List<SimEvent> events = TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE));
    assertEquals(5, sim.view().shotCount(), "one press, five shots");
    assertEquals(1, events.stream().filter(SimEvent.Fired.class::isInstance).count());
    assertEquals(
        energy - spreader.energyCost() + 20.0 / 120,
        sim.view().status(0).energy(),
        1e-9,
        "the volley takes its energy once");
    // Evenly over 40 degrees, centred on the nose (along x).
    List<Double> angles = fanDegrees(sim);
    assertEquals(-20, angles.get(0), 0.5);
    assertEquals(-10, angles.get(1), 0.5);
    assertEquals(0, angles.get(2), 0.5);
    assertEquals(10, angles.get(3), 0.5);
    assertEquals(20, angles.get(4), 0.5);
    // Centred on the nose whichever way it points: here at 120 degrees.
    Simulation turned =
        duel(
            TestWorlds.level(100_000, 100_000)
                .spawn(50_000, 50_000, 120)
                .spawn(90_000, 90_000, 0)
                .build(),
            spreader);
    TestWorlds.runAll(turned, 1, List.of(FIRE, IDLE));
    assertEquals(List.of(100.0, 110.0, 120.0, 130.0, 140.0), rounded(fanDegrees(turned)));
    // Short range: the shots end after their life, some 450 e out, where the cannon's reach 1 800.
    double range = spreader.muzzleSpeed() * spreader.life();
    WeaponDef cannon = TestWorlds.cannon();
    assertTrue(range <= cannon.muzzleSpeed() * cannon.life() / 4, "short: " + range);
    TestWorlds.runAll(sim, (int) (spreader.life() * 120) + 1, List.of(IDLE, IDLE));
    assertEquals(0, sim.view().shotCount(), "gone after their life");
    // The most in the air holds for the whole volley (FX_R06.03). The shipped fifteen is three
    // whole volleys, which a second's life never fills at 2.5 volleys a second; so with room for
    // twelve: two volleys fly, and the third waits for room though one more shot would fit.
    WeaponDef twelve = withMaxLive(spreader, 12);
    Simulation full = duel(open(50_000, 0, 0), twelve);
    TestWorlds.runAll(full, 110, List.of(FIRE, IDLE));
    assertEquals(10, full.view().shotCount(), "the third volley waits for room");
  }

  /** The directions of the shots in the air, in degrees, smallest first. */
  private static List<Double> fanDegrees(Simulation sim) {
    List<Double> angles = new ArrayList<>();
    for (int s = 0; s < sim.view().shotCount(); s++) {
      ShotState shot = sim.view().shot(s);
      angles.add(StrictMath.toDegrees(StrictMath.atan2(shot.velocityY(), shot.velocityX())));
    }
    angles.sort(Double::compare);
    return angles;
  }

  private static List<Double> rounded(List<Double> degrees) {
    return degrees.stream().map(d -> (double) StrictMath.round(d)).toList();
  }

  /** The weapon with another most in the air. */
  private static WeaponDef withMaxLive(WeaponDef w, int maxLive) {
    return new WeaponDef(
        w.formatVersion(),
        w.id(),
        w.muzzleSpeed(),
        w.fireRate(),
        w.shotMass(),
        w.shotRadius(),
        w.damage(),
        w.impactDamage(),
        w.life(),
        w.gravityFactor(),
        w.energyCost(),
        w.ammoCost(),
        maxLive,
        w.blastImpulse(),
        w.blastReach(),
        w.blastDamagePerImpulse(),
        w.mine(),
        w.spread(),
        w.homing(),
        w.beam());
  }

  @Test
  @Krav({"FX_R06.04.02", "FX_R06.04.03", "FX_R06.04.04", "FX_R06.04.05"})
  void theWeaponsTheseTestsFireAreTheWeaponsTheGameShips() throws IOException {
    // The tests here fire the copies in TestWorlds. What they assert of them (the spreader's fan
    // and its reach against the cannon's, the rocket's weight against the cannon's shot and its
    // wave against the bomb's, the missile's turn, the laser's cost and charge against the
    // cannon's) holds for the game only if each copy is the file the game ships.
    Map<String, WeaponDef> copies = new LinkedHashMap<>();
    copies.put("cannon", TestWorlds.cannon());
    copies.put("spreader", TestWorlds.spreader());
    copies.put("rocket", TestWorlds.rocket());
    copies.put("missile", TestWorlds.missile());
    copies.put("laser", TestWorlds.laser());
    for (Map.Entry<String, WeaponDef> copy : copies.entrySet()) {
      Path file = Path.of("..", "assets", "data", "weapons", copy.getKey() + ".json");
      try (InputStream in = Files.newInputStream(file)) {
        assertEquals(
            Formats.readWeapon(in, file.toString()),
            copy.getValue(),
            copy.getKey() + ": the copy in TestWorlds is the shipped file");
      }
    }
    // The bomb's copy takes no rounds, which the older tests lean on; its wave is the shipped one.
    Path bomb = Path.of("..", "assets", "data", "weapons", "bomb.json");
    try (InputStream in = Files.newInputStream(bomb)) {
      assertEquals(
          Formats.readWeapon(in, bomb.toString()).blastReach(), TestWorlds.bomb().blastReach());
    }
  }

  @Test
  @Krav("FX_R06.04.02")
  void theSpreadersFanHitsATargetAtCloseRangeWithSeveralShots() {
    // A fighter 30 e in front: at that range the middle three shots of the fan meet it.
    Simulation sim = duel(open(30, 0, 180), TestWorlds.spreader());
    List<SimEvent> events = new ArrayList<>(TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE)));
    events.addAll(TestWorlds.runAll(sim, 30, List.of(IDLE, IDLE)));
    long hits =
        events.stream().filter(e -> e instanceof SimEvent.Damaged d && d.slot() == 1).count();
    assertTrue(hits >= 2, "several shots hit: " + hits);
  }

  @Test
  @Krav("FX_R06.04.03")
  void theRocketFliesUnguidedAndHeavyAndExplodesWithASmallWaveWhereItHits() {
    WeaponDef rocket = TestWorlds.rocket();
    assertTrue(rocket.shotMass() >= 10 * TestWorlds.cannon().shotMass(), "heavy");
    assertTrue(rocket.blastReach() < TestWorlds.bomb().blastReach(), "a small wave");
    // The target 300 e ahead and 40 e aside: an unguided rocket keeps its line and misses it,
    // and goes off where its life ends.
    Simulation miss = duel(open(300, 40, 180), TestWorlds.cannon(), TestWorlds.rocket());
    List<SimEvent> events = new ArrayList<>(TestWorlds.runAll(miss, 1, List.of(SECOND, IDLE)));
    ShotState first = miss.view().shot(0);
    events.addAll(TestWorlds.runAll(miss, 60, List.of(IDLE, IDLE)));
    ShotState later = miss.view().shot(0);
    assertEquals(first.velocityY(), later.velocityY(), 1e-9, "no steering, no gravity here");
    assertEquals(0, hurt(events, 1), 1e-9);
    // Straight ahead it hits: the hit's damage and a small wave at the place.
    Simulation hit = duel(open(300, 0, 180), TestWorlds.cannon(), TestWorlds.rocket());
    List<SimEvent> blast = new ArrayList<>(TestWorlds.runAll(hit, 1, List.of(SECOND, IDLE)));
    blast.addAll(TestWorlds.runAll(hit, 120, List.of(IDLE, IDLE)));
    List<SimEvent.Exploded> waves =
        blast.stream()
            .filter(SimEvent.Exploded.class::isInstance)
            .map(SimEvent.Exploded.class::cast)
            .toList();
    assertEquals(1, waves.size(), blast.toString());
    assertEquals(rocket.blastImpulse(), waves.get(0).impulse());
    assertEquals(rocket.blastReach(), waves.get(0).reach());
    assertEquals(10_300 - 6, waves.get(0).x(), 8, "where it met the target");
    assertTrue(hurt(blast, 1) >= rocket.damage(), "the hit hurt it: " + hurt(blast, 1));
    // The heavy shot pushes the target far more than a cannon shot would.
    assertTrue(StrictMath.abs(hit.view().ship(1).velocityX()) > 20);
  }

  @Test
  @Krav("FX_R06.04.04")
  void theMissileTurnsTowardItsTargetNoFasterThanItsTurnRate() {
    WeaponDef missile = TestWorlds.missile();
    // The target 400 e ahead and 250 e up: well inside the cone, out of the missile's line.
    Simulation sim = duel(open(400, 250, 180), TestWorlds.cannon(), missile);
    List<SimEvent> events = new ArrayList<>(TestWorlds.runAll(sim, 1, List.of(SECOND, IDLE)));
    double before = heading(sim.view().shot(0));
    double most = StrictMath.toRadians(missile.homing().turnRate()) / 120;
    double turned = 0;
    for (int t = 0; t < 240 && sim.view().shotCount() > 0; t++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(IDLE, IDLE)));
      if (sim.view().shotCount() > 0) {
        double now = heading(sim.view().shot(0));
        double step = StrictMath.abs(StrictMath.IEEEremainder(now - before, 2 * StrictMath.PI));
        assertTrue(step <= most + 1e-9, "turned " + step + " in a step, at most " + most);
        turned += step;
        before = now;
      }
    }
    assertTrue(turned > 0.3, "it turned toward the target: " + turned);
    assertTrue(hurt(events, 1) >= missile.damage(), "and hit it: " + hurt(events, 1));
  }

  @Test
  @Krav("FX_R06.04.04")
  void theMissileFallsInGravityAndLosesItsTargetBehindABody() {
    // In a pull of 50 e/s² downward and with no one in sight, the missile falls as a shot does.
    LevelDef falling =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 50_000, 0)
            .spawn(90_000, 90_000, 0)
            .uniformGravity(0, -50)
            .build();
    Simulation sim = duel(falling, TestWorlds.cannon(), TestWorlds.missile());
    TestWorlds.runAll(sim, 1, List.of(SECOND, IDLE));
    double vy = sim.view().shot(0).velocityY();
    TestWorlds.runAll(sim, 120, List.of(IDLE, IDLE));
    assertEquals(vy - 50 * TestWorlds.missile().gravityFactor(), sim.view().shot(0).velocityY(), 1);
    // A body between the missile and its target: it does not see the target, and flies on.
    LevelDef hidden =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 50_000, 0)
            .spawn(10_700, 50_300, 180)
            .body("moon", 10_350, 50_150, 80, 0, 100)
            .build();
    Simulation led = duel(hidden, TestWorlds.cannon(), TestWorlds.missile());
    TestWorlds.runAll(led, 1, List.of(SECOND, IDLE));
    double start = heading(led.view().shot(0));
    TestWorlds.runAll(led, 30, List.of(IDLE, IDLE));
    assertEquals(start, heading(led.view().shot(0)), 1e-9, "the body hides the target");
    // Without the body it turns toward the same target.
    Simulation seen = duel(open(700, 300, 180), TestWorlds.cannon(), TestWorlds.missile());
    TestWorlds.runAll(seen, 1, List.of(SECOND, IDLE));
    double from = heading(seen.view().shot(0));
    TestWorlds.runAll(seen, 30, List.of(IDLE, IDLE));
    assertTrue(heading(seen.view().shot(0)) > from + 0.1, "it turns toward the target in sight");
  }

  private static double heading(ShotState shot) {
    return StrictMath.atan2(shot.velocityY(), shot.velocityX());
  }

  @Test
  @Krav("FX_R06.04.05")
  void theLaserHitsAtOnceAlongAStraightLineThatGravityDoesNotBend() {
    WeaponDef laser = TestWorlds.laser();
    // A strong pull across the line: a shot would fall far, the beam does not.
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 50_000, 0)
            .spawn(10_900, 50_000, 180)
            .uniformGravity(0, -200)
            .build();
    Simulation sim = duel(level, laser);
    double energy = sim.view().status(0).energy();
    List<SimEvent> events = TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE));
    assertEquals(laser.damage(), hurt(events, 1), 1e-9, "hit in the step it fired");
    SimEvent.Beamed beam =
        events.stream()
            .filter(SimEvent.Beamed.class::isInstance)
            .map(SimEvent.Beamed.class::cast)
            .findFirst()
            .orElseThrow();
    assertEquals(1, beam.hit());
    assertEquals(beam.fromY(), beam.toY(), 1e-6, "straight along the nose");
    assertEquals(10_900 - 6, beam.toX(), 1e-6, "ends on the target's circle");
    assertEquals(0, sim.view().shotCount(), "no shot flies");
    assertTrue(energy - sim.view().status(0).energy() >= laser.energyCost() - 1, "much energy");
    // Much energy and a long charge, against the cannon's: ten times its cost a shot, and ten
    // times its time between shots.
    WeaponDef cannon = TestWorlds.cannon();
    assertTrue(laser.energyCost() >= 10 * cannon.energyCost());
    assertTrue(1 / laser.fireRate() >= 10 / cannon.fireRate());
    // A long charge: held down, it fires again only after 1 / rate seconds.
    List<SimEvent> held =
        TestWorlds.runAll(sim, (int) (120 / laser.fireRate()) - 2, List.of(FIRE, IDLE));
    assertEquals(0, held.stream().filter(SimEvent.Beamed.class::isInstance).count());
    held = TestWorlds.runAll(sim, 3, List.of(FIRE, IDLE));
    assertEquals(1, held.stream().filter(SimEvent.Beamed.class::isInstance).count());
  }

  @Test
  @Krav("FX_R06.04.05")
  void theLaserStopsAtAWallAndReachesNoFartherThanItsRange() {
    LevelDef walled =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 50_000, 0)
            .spawn(10_900, 50_000, 180)
            .box("wall", 10_400, 49_000, 10_420, 51_000)
            .build();
    Simulation sim = duel(walled, TestWorlds.laser());
    List<SimEvent> events = TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE));
    SimEvent.Beamed beam =
        events.stream()
            .filter(SimEvent.Beamed.class::isInstance)
            .map(SimEvent.Beamed.class::cast)
            .findFirst()
            .orElseThrow();
    assertEquals(-1, beam.hit());
    assertEquals(10_400, beam.toX(), 1e-6, "stopped at the wall");
    assertEquals(0, hurt(events, 1), 1e-9);
    WeaponDef laser = TestWorlds.laser();
    Simulation far = duel(open(laser.beam().range() + 100, 0, 180), laser);
    events = TestWorlds.runAll(far, 1, List.of(FIRE, IDLE));
    beam =
        events.stream()
            .filter(SimEvent.Beamed.class::isInstance)
            .map(SimEvent.Beamed.class::cast)
            .findFirst()
            .orElseThrow();
    assertEquals(-1, beam.hit());
    assertEquals(10_000 + laser.beam().range(), beam.toX(), 1e-6, "out to its range");
    assertEquals(0, hurt(events, 1), 1e-9);
  }
}
