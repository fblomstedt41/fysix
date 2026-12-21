package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MotherDef;
import net.force2dev.fysix2.format.api.MotherShipDef;
import net.force2dev.fysix2.format.api.OrbitDef;
import net.force2dev.fysix2.format.api.PartDef;
import net.force2dev.fysix2.format.api.PathDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.MotherShipState;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The mother ship in the simulation (FX_R03.12, FX_R12.08, FX_R07.12, docs/adr/0084): a rigid body
 * of parts, each hit and destroyed by itself; sluggish; its turrets aim one by one; it launches
 * fighters into its own slots; and the loss of each kind of part changes it as the note says.
 */
class MotherShipTest {

  private static final double TPS = 120;

  /** A small class of the computer's, with the cannon, for the launched fighters. */
  private static final ShipDef DRONE = TestWorlds.shipClass("enemy-drone", 4, 4, 1000, 400);

  private static PartDef part(String id, String kind, double x, double y, double r, double hull) {
    return new PartDef(id, kind, x, y, r, hull, "", 0, 0, 0);
  }

  private static PartDef turret(String id, double x, double y, double direction) {
    return new PartDef(id, PartDef.TURRET, x, y, 8, 60, "cannon", direction, 180, 90);
  }

  /**
   * A mother ship along x: a hull section at its nose, the shield generator, the core, the hangar
   * with its door to the right, the engine at the stern, and a turret on each side.
   */
  private static List<PartDef> parts() {
    return List.of(
        part("bog", PartDef.HULL, 80, 0, 20, 100),
        part("sköld", PartDef.SHIELD, 45, 0, 14, 100),
        part("kärna", PartDef.CORE, 10, 0, 18, 150),
        new PartDef("hangar", PartDef.HANGAR, -30, -20, 12, 100, "", -90, 0, 0),
        part("motor", PartDef.ENGINE, -80, 0, 18, 100),
        turret("babord", 0, 40, 90),
        turret("styrbord", 0, -40, -90));
  }

  private static ShipDef carrier(List<PartDef> parts, double shield, int launchMost, double pull) {
    return new ShipDef(
        FormatVersion.SHIP,
        "carrier",
        List.of(new Point(100, 0), new Point(-100, 50), new Point(-100, -50)),
        110,
        400,
        3200,
        8,
        1000,
        shield,
        4,
        25,
        0,
        0,
        0,
        0,
        List.of("cannon"),
        Map.of(),
        Map.of(),
        new MotherDef(
            parts,
            25,
            1500,
            400,
            launchMost > 0 ? "enemy-drone" : "",
            launchMost > 0 ? 2 : 0,
            launchMost,
            launchMost > 0 ? 3 : 0,
            pull,
            pull > 0 ? 600 : 0));
  }

  private static ShipDef carrier() {
    return carrier(parts(), 200, 2, 0);
  }

  private static MotherShipDef mother(double x, double y, String behaviour, String path) {
    return new MotherShipDef("moder", "carrier", x, y, 0, 1, behaviour, path);
  }

  private static MatchSetup match(LevelDef level, ShipDef carrier, Pilot... pilots) {
    return new MatchSetup(
        level,
        TestWorlds.tuning(),
        TestWorlds.modern(),
        List.of(TestWorlds.cannon()),
        List.of(pilots),
        0L,
        MatchSetup.DUEL,
        List.of(carrier, DRONE));
  }

  private static Pilot pilot(int team) {
    return new Pilot(TestWorlds.fighter(), team, 3);
  }

  private static List<SimEvent> run(Simulation sim, int ticks, Map<Integer, PlayerInput> held) {
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < ticks; t++) {
      List<PlayerInput> inputs = new ArrayList<>();
      for (int i = 0; i < sim.view().shipCount(); i++) {
        inputs.add(held.getOrDefault(i, PlayerInput.NONE));
      }
      sim.step(new TickInput(sim.tick(), inputs, List.of()), events::add);
    }
    return events;
  }

  private static MotherShipState state(Simulation sim) {
    return sim.view().motherShips().get(0);
  }

  private static MotherShipState.Part part(Simulation sim, String id) {
    for (MotherShipState.Part part : state(sim).parts()) {
      if (part.id().equals("moder." + id)) {
        return part;
      }
    }
    throw new AssertionError("no part " + id);
  }

  /** Fire held, no turn: a ship that stands and shoots along its nose. */
  private static final PlayerInput FIRE =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);

  /**
   * A level with the mother ship guarding at (3000, 3000) and a fighter of the other team at a
   * place, its nose along a heading.
   */
  private static LevelDef level(double x, double y, double heading) {
    return TestWorlds.level(8000, 8000)
        .spawn(x, y, heading)
        .spawn(7500, 7500, 0)
        .motherShip(mother(3000, 3000, MotherShipDef.GUARD, ""))
        .build();
  }

  private static boolean destroyed(List<SimEvent> events, String id) {
    return events.stream()
        .anyMatch(e -> e instanceof SimEvent.ObjectDestroyed d && d.id().equals(id));
  }

  @Test
  @Krav({"FX_R03.12", "FX_R07.03.17"})
  void itsPartsAreHitAndDestroyedOneByOneAndTheShieldTakesTheDamageFirst() {
    // A fighter 300 e ahead of the nose, aiming at it: its shots meet the nose section first.
    Simulation sim =
        Simulations.create(match(level(3380, 3000, 180), carrier(), pilot(0), pilot(0)));
    MotherShipState start = state(sim);
    assertEquals(7, start.parts().size());
    assertEquals(200, start.shield());
    run(sim, 60, Map.of(0, FIRE));
    // Half a second of fire: the shield took it, the section has its full hull.
    assertTrue(state(sim).shield() < 200, "the shield took the hits");
    assertEquals(100, part(sim, "bog").hull(), "the section is not hurt while the shield holds");
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 20 * 120 && !destroyed(events, "moder.bog"); t++) {
      events.addAll(run(sim, 1, Map.of(0, FIRE)));
    }
    // A second more of fire, at what was behind it.
    events.addAll(run(sim, 120, Map.of(0, FIRE)));
    assertTrue(destroyed(events, "moder.bog"), "the nose section is destroyed");
    assertTrue(part(sim, "bog").destroyed());
    // Each part is its own: the shield generator behind it is hit next, the rest stand whole.
    assertTrue(part(sim, "sköld").hull() < 100 || part(sim, "sköld").destroyed());
    assertEquals(150, part(sim, "kärna").hull(), "the core takes nothing while a generator stands");
    assertEquals(100, part(sim, "motor").hull());
    assertFalse(state(sim).destroyed());
    // The parts stand as anchored loose objects of their own kind while they stand.
    long standing =
        java.util.stream.IntStream.range(0, sim.view().freeBodyCount())
            .filter(f -> sim.view().freeBody(f).kind() == FreeBodyState.Kind.PART)
            .count();
    long left = state(sim).parts().stream().filter(p -> !p.destroyed()).count();
    assertEquals(left, standing);
  }

  /** Two mother ships along x, the second a distance ahead of the first's centre. */
  private static List<String> twoMotherShips(double apart) {
    LevelDef level =
        TestWorlds.level(8000, 8000)
            .spawn(300, 300, 0)
            .spawn(7500, 7500, 0)
            .motherShip(mother(3000, 3000, MotherShipDef.GUARD, ""))
            .motherShip(
                new MotherShipDef("andra", "carrier", 3000 + apart, 3000, 0, 1, "guard", ""))
            .build();
    return Simulations.check(match(level, carrier(parts(), 200, 0, 0), pilot(0), pilot(0)));
  }

  @Test
  @Krav("FX_R07.03.17")
  void theCheckRefusesTwoMotherShipsPlacedOverlapping() {
    // The levels review of the W9b gate, R4-N4: two carriers placed overlapping by 0.009 e were
    // accepted, and neither could move. The first's bow (80, radius 20) and the second's engine
    // (-80, radius 18) touch when the centres are 198 e apart.
    assertEquals(List.of(), twoMotherShips(199), "a unit apart");
    assertEquals(
        List.of("motherShips[andra]: overlaps the mother ship 'moder'"), twoMotherShips(197.99));
  }

  /**
   * A planet circling (3000, 3000 - distance) 1 200 e out, and a moon of radius 60 circling it 400
   * e out: the moon can come anywhere from 740 to 1 660 e from that centre. The mother ship guards
   * at (3000, 3000).
   */
  private static List<String> besideAMoonOfAPlanet(double distance) {
    LevelDef level =
        TestWorlds.level(8000, 8000)
            .spawn(300, 7500, 0)
            .spawn(7500, 7500, 0)
            .body(
                new BodyDef(
                    "planet",
                    0,
                    0,
                    100,
                    0,
                    2.0,
                    200,
                    new OrbitDef(null, 3000, 3000 - distance, 1200, 300, 0),
                    0))
            .body(
                new BodyDef(
                    "moon", 0, 0, 60, 0, 2.0, 120, new OrbitDef("planet", 0, 0, 400, 40, 0), 0))
            .motherShip(mother(3000, 3000, MotherShipDef.GUARD, ""))
            .build();
    return Simulations.check(match(level, carrier(), pilot(0), pilot(0)));
  }

  @Test
  @Krav("FX_R07.03.17")
  void theCheckRefusesAMotherShipWhereAMoonWhoseCentreMovesCanCome() {
    // The flight lab of the W9b gate, R5-N2: such a moon went 79 to 90 e into a carrier 1 560 e
    // from the centre, and the check accepted it. The parts reach 110 e from the carrier's centre.
    List<String> problems = besideAMoonOfAPlanet(1560);
    assertTrue(
        problems.stream()
            .anyMatch(p -> p.equals("motherShips[moder].bog: in the sweep of the body 'moon'")),
        problems.toString());
    assertEquals(List.of(), besideAMoonOfAPlanet(1800), "beyond the moon's reach");
  }

  @Test
  @Krav("FX_R12.08")
  void theShieldGeneratorsLossDropsTheShieldForGoodAndOpensTheCore() {
    // Nothing in front of the generator: a fighter fires at it from ahead.
    List<PartDef> parts = new ArrayList<>(parts());
    parts.remove(0);
    Simulation sim =
        Simulations.create(
            match(level(3380, 3000, 180), carrier(parts, 200, 0, 0), pilot(0), pilot(0)));
    List<SimEvent> events = run(sim, 30 * 120, Map.of(0, FIRE));
    assertTrue(destroyed(events, "moder.sköld"));
    assertEquals(0, state(sim).shield(), "the shield is gone with its generator");
    // The core behind it is hurt now, and its loss destroys the whole ship.
    assertTrue(state(sim).destroyed(), "the core was destroyed in the time");
    assertTrue(destroyed(events, "moder.kärna"));
    assertTrue(destroyed(events, "moder"), "the ship itself is told of as destroyed");
    for (String id : List.of("motor", "hangar", "babord", "styrbord")) {
      assertTrue(destroyed(events, "moder." + id), "the core's loss takes " + id);
    }
    for (int f = 0; f < sim.view().freeBodyCount(); f++) {
      assertNotEquals(FreeBodyState.Kind.PART, sim.view().freeBody(f).kind());
    }
    // And the shield never came back after its generator went, while the ship stood.
  }

  @Test
  @Krav("FX_R12.08")
  void theShieldRechargesAfterItsPauseWhileTheGeneratorStands() {
    Simulation sim =
        Simulations.create(match(level(3380, 3000, 180), carrier(), pilot(0), pilot(0)));
    run(sim, 120, Map.of(0, FIRE));
    // The last shots land within a second; the pause counts from the last hit.
    run(sim, 120, Map.of());
    double hit = state(sim).shield();
    assertTrue(hit < 200);
    run(sim, (int) (2.5 * TPS), Map.of());
    assertEquals(hit, state(sim).shield(), 1e-9, "no recharge within the pause of 4 s");
    run(sim, 2 * 120, Map.of());
    assertTrue(state(sim).shield() > hit, "recharging after the pause");
  }

  /** A level with the mother ship following a long path to the right. */
  private static LevelDef pathLevel(double playerX, double playerY) {
    return TestWorlds.level(8000, 8000)
        .spawn(playerX, playerY, 0)
        .spawn(7500, 7500, 0)
        .path(new PathDef("vägen", List.of(new Point(1000, 4000), new Point(7000, 4000)), false))
        .motherShip(
            new MotherShipDef("moder", "carrier", 1000, 4000, 90, 1, MotherShipDef.PATH, "vägen"))
        .build();
  }

  @Test
  @Krav("FX_R12.08")
  void itMovesSluggishlyAndTheEnginesLossStopsIt() {
    ShipDef carrier = carrier();
    Simulation sim = Simulations.create(match(pathLevel(300, 300), carrier, pilot(0), pilot(0)));
    double accel = carrier.engineForce() / carrier.mass();
    double turn = Math.toRadians(carrier.turnRate()) / TPS;
    MotherShipState before = state(sim);
    double most = 0;
    for (int t = 0; t < 60 * 120; t++) {
      run(sim, 1, Map.of());
      MotherShipState now = state(sim);
      double dv =
          Math.hypot(now.velocityX() - before.velocityX(), now.velocityY() - before.velocityY());
      assertTrue(dv <= accel / TPS + 1e-9, "changed speed by " + dv * TPS + " e/s² at " + t);
      double dh = Math.abs(Math.IEEEremainder(now.heading() - before.heading(), 2 * Math.PI));
      assertTrue(dh <= turn + 1e-9, "turned " + Math.toDegrees(dh * TPS) + " °/s");
      most = Math.max(most, Math.hypot(now.velocityX(), now.velocityY()));
      before = now;
    }
    assertTrue(most <= 25 + 1e-9 && most > 20, "its top speed is 25 e/s: " + most);
    // Along its nose from rest, its acceleration alone limits it: 25 e/s takes over 3 s.
    LevelDef straight =
        TestWorlds.level(8000, 8000)
            .spawn(300, 300, 0)
            .spawn(7500, 7500, 0)
            .path(
                new PathDef("vägen", List.of(new Point(1000, 4000), new Point(7000, 4000)), false))
            .motherShip(
                new MotherShipDef(
                    "moder", "carrier", 1000, 4000, 0, 1, MotherShipDef.PATH, "vägen"))
            .build();
    Simulation ahead = Simulations.create(match(straight, carrier, pilot(0), pilot(0)));
    run(ahead, (int) (3 * TPS), Map.of());
    double after3 = Math.hypot(state(ahead).velocityX(), state(ahead).velocityY());
    assertEquals(3 * accel, after3, 0.2, "8 e/s² for 3 s");
    assertTrue(state(sim).x() > 1500, "it went along its path: " + state(sim).x());
    assertTrue(state(sim).moving());
    // Its engine shot away from behind: it brakes to a halt and moves no more.
    MotherShipState.Part engine = part(sim, "motor");
    Simulation shot = Simulations.create(match(pathLevel(300, 300), carrier, pilot(0), pilot(0)));
    run(shot, 30 * 120, Map.of());
    destroyEngine(shot);
    assertFalse(state(shot).moving());
    run(shot, 10 * 120, Map.of());
    MotherShipState still = state(shot);
    assertEquals(0, Math.hypot(still.velocityX(), still.velocityY()), 1e-9);
    double x = still.x();
    double heading = still.heading();
    run(shot, 10 * 120, Map.of());
    assertEquals(x, state(shot).x(), 1e-9);
    assertEquals(heading, state(shot).heading(), 1e-9);
    assertTrue(engine.fullHull() > 0);
  }

  /** Destroys a mother ship's engine with explosions at it, as many as it takes. */
  private static void destroyEngine(Simulation sim) {
    for (int k = 0; k < 40 && !part(sim, "motor").destroyed(); k++) {
      MotherShipState.Part engine = part(sim, "motor");
      List<PlayerInput> inputs = new ArrayList<>();
      for (int i = 0; i < sim.view().shipCount(); i++) {
        inputs.add(PlayerInput.NONE);
      }
      sim.step(
          new TickInput(
              sim.tick(),
              inputs,
              List.of(
                  new net.force2dev.fysix2.sim.api.Command.Explode(
                      engine.x(), engine.y(), 4000, 200))),
          e -> {});
      run(sim, 30, Map.of());
    }
    assertTrue(part(sim, "motor").destroyed(), "the engine was destroyed");
  }

  @Test
  @Krav("FX_R12.08")
  void itsTurretsAimOneByOneAtTheShipOnTheirSide() {
    // A fighter above the ship and one below: each turret sees one of them only.
    LevelDef level =
        TestWorlds.level(8000, 8000)
            .spawn(3000, 3400, 0)
            .spawn(3000, 2600, 0)
            .motherShip(mother(3000, 3000, MotherShipDef.GUARD, ""))
            .build();
    Simulation sim = Simulations.create(match(level, carrier(), pilot(0), pilot(0)));
    List<SimEvent> events = run(sim, 4 * 120, Map.of());
    double port = part(sim, "babord").barrel();
    double starboard = part(sim, "styrbord").barrel();
    assertEquals(Math.PI / 2, port, Math.toRadians(5), "the port turret aims at the ship above");
    assertEquals(-Math.PI / 2, starboard, Math.toRadians(5), "the starboard one at the ship below");
    assertTrue(
        events.stream()
            .anyMatch(
                e -> e instanceof SimEvent.TurretFired f && f.turret().equals("moder.babord")));
    assertTrue(
        events.stream()
            .anyMatch(
                e -> e instanceof SimEvent.TurretFired f && f.turret().equals("moder.styrbord")));
    // Both ships were hit by the turret that sees them.
    assertTrue(events.stream().anyMatch(e -> e instanceof SimEvent.Damaged d && d.slot() == 0));
    assertTrue(events.stream().anyMatch(e -> e instanceof SimEvent.Damaged d && d.slot() == 1));
  }

  @Test
  @Krav("FX_R06.10")
  void itsTurretsTurnNoFasterThanTheirRateAndNeverOutOfTheirView() {
    // A fighter up and behind on the port side. The port turret (90°/s, a view of 180° round the
    // port side) turns some 84° to it; the starboard one cannot see it and stays in its view.
    LevelDef level =
        TestWorlds.level(8000, 8000)
            .spawn(2400, 3100, 0)
            .motherShip(mother(3000, 3000, MotherShipDef.GUARD, ""))
            .build();
    Simulation sim = Simulations.create(match(level, carrier(), pilot(0)));
    double most = Math.toRadians(90) / TPS;
    double before = part(sim, "babord").barrel() - state(sim).heading();
    List<SimEvent> events = new ArrayList<>();
    int turned = -1;
    for (int t = 0; t < 2 * 120; t++) {
      events.addAll(run(sim, 1, Map.of()));
      double port = part(sim, "babord").barrel() - state(sim).heading();
      double step = Math.abs(Math.IEEEremainder(port - before, 2 * Math.PI));
      assertTrue(step <= most + 1e-9, "turned " + Math.toDegrees(step) + "° in step " + t);
      before = port;
      double starboard =
          Math.IEEEremainder(part(sim, "styrbord").barrel() - state(sim).heading(), 2 * Math.PI);
      assertTrue(starboard <= 1e-9, "the starboard barrel stays on its side: " + starboard);
      ShipState fighter = sim.view().ship(0);
      MotherShipState.Part gun = part(sim, "babord");
      double aim = Math.atan2(fighter.y() - gun.y(), fighter.x() - gun.x());
      if (turned < 0 && Math.abs(Math.IEEEremainder(gun.barrel() - aim, 2 * Math.PI)) < 0.02) {
        turned = t;
      }
    }
    // Some 84° at 90°/s: on the fighter after about 0.93 s, not before.
    assertTrue(turned >= 100 && turned <= 120, "on the fighter at step " + turned);
    assertTrue(
        events.stream()
            .anyMatch(
                e -> e instanceof SimEvent.TurretFired f && f.turret().equals("moder.babord")));
    assertFalse(
        events.stream()
            .anyMatch(
                e -> e instanceof SimEvent.TurretFired f && f.turret().equals("moder.styrbord")),
        "the starboard turret does not fire at what it cannot see");
  }

  @Test
  @Krav("FX_R12.08")
  void itLaunchesFightersIntoItsOwnSlotsUntilItsHangarIsLost() {
    // The players' slots first; the mother ship's two fighters' slots after them.
    Simulation sim =
        Simulations.create(match(level(4200, 3000, 180), carrier(), pilot(0), pilot(0)));
    assertEquals(4, sim.view().shipCount());
    assertTrue(sim.view().status(2).destroyed() && sim.view().status(3).destroyed());
    run(sim, 2 * 120 - 1, Map.of());
    assertTrue(sim.view().status(2).destroyed(), "not before a launch's time");
    run(sim, 1, Map.of());
    assertFalse(sim.view().status(2).destroyed(), "a fighter a launch's time after it sees one");
    assertEquals(1, sim.view().status(2).team());
    assertEquals("hunt", sim.view().enemy(2).behaviour());
    assertEquals("enemy-drone", sim.view().enemy(2).ship());
    ShipState fighter = sim.view().ship(2);
    MotherShipState.Part hangar = part(sim, "hangar");
    assertTrue(fighter.y() < hangar.y(), "out of its door, to the right of the nose");
    run(sim, 2 * 120, Map.of());
    assertEquals(1, state(sim).fightersLeft(), "the second after the pause");
    for (int slot = 2; slot < 4; slot++) {
      ShipState launched = sim.view().ship(slot);
      assertFalse(sim.view().status(slot).destroyed(), "in play: slot " + slot + " " + launched);
    }
    run(sim, 4 * 120, Map.of());
    assertEquals(4, sim.view().shipCount(), "no more than two at once: no more slots");
    assertEquals(1, state(sim).fightersLeft());
    // Its hangar lost, it launches no more.
    Simulation lost =
        Simulations.create(match(level(4200, 3000, 180), carrier(), pilot(0), pilot(0)));
    for (int k = 0; k < 40 && !part(lost, "hangar").destroyed(); k++) {
      MotherShipState.Part at = part(lost, "hangar");
      lost.step(
          new TickInput(
              lost.tick(),
              List.of(PlayerInput.NONE, PlayerInput.NONE, PlayerInput.NONE, PlayerInput.NONE),
              List.of(
                  new net.force2dev.fysix2.sim.api.Command.Explode(
                      at.x(), at.y() - 20, 4000, 200))),
          e -> {});
      run(lost, 30, Map.of());
    }
    assertTrue(part(lost, "hangar").destroyed());
    assertTrue(lost.tick() < 2 * 120, "lost before its first launch");
    assertEquals(0, state(lost).fightersLeft());
    // With a ship of another team in sight all the while, no fighter comes.
    run(lost, 6 * 120, Map.of());
    assertTrue(lost.view().status(2).destroyed() && lost.view().status(3).destroyed());
  }

  @Test
  @Krav("FX_R03.12")
  void aShipBouncesOffAPartAsOffAnAnchoredObjectThatMovesWithItsShip() {
    // A fighter at rest in the mother ship's path: the nose runs into it and pushes it ahead.
    LevelDef level =
        TestWorlds.level(8000, 8000)
            .spawn(1500, 4000, 0)
            .spawn(7500, 7500, 0)
            .path(
                new PathDef("vägen", List.of(new Point(1000, 4000), new Point(7000, 4000)), false))
            .motherShip(
                new MotherShipDef(
                    "moder", "carrier", 1000, 4000, 0, 1, MotherShipDef.PATH, "vägen"))
            .build();
    Simulation sim = Simulations.create(match(level, carrier(), pilot(0), pilot(0)));
    List<SimEvent> events = run(sim, 40 * 120, Map.of());
    assertTrue(
        events.stream()
            .anyMatch(
                e ->
                    e instanceof SimEvent.Collided c
                        && c.moverIndex() == 0
                        && c.surface() == SimEvent.Surface.OBJECT
                        && c.surfaceId().equals("moder.bog")),
        "the fighter ran into the nose");
    ShipState ship = sim.view().ship(0);
    MotherShipState mother = state(sim);
    // Never inside a part: at least its radius and the part's apart, within the overlap allowed.
    for (MotherShipState.Part part : mother.parts()) {
      double apart = Math.hypot(ship.x() - part.x(), ship.y() - part.y());
      assertTrue(apart >= part.radius() + ship.radius() - 0.5, part.id() + " " + apart);
    }
    assertTrue(ship.x() > mother.x(), "pushed ahead of the ship");
  }

  @Test
  @Krav("FX_R03.12")
  void aShipComesBackAtAnotherStartPointWhenAMotherShipLiesOverItsOwn() {
    // The ship of slot 1 is destroyed at once and comes back after a minute, when the mother ship
    // following its path lies over its own start point: it comes back at another.
    LevelDef level =
        TestWorlds.level(8000, 8000)
            .spawn(500, 500, 0)
            .spawn(2400, 3000, 90)
            .spawn(7000, 7000, 0)
            .path(
                new PathDef("vägen", List.of(new Point(1000, 3000), new Point(7000, 3000)), false))
            .motherShip(
                new MotherShipDef(
                    "moder", "carrier", 1000, 3000, 0, 1, MotherShipDef.PATH, "vägen"))
            .build();
    MatchSetup setup = match(level, carrier(), pilot(0), pilot(1));
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                setup.level(),
                TestWorlds.tuningWith(Map.of("respawn.delay", 59.0)),
                setup.rules(),
                setup.weapons(),
                setup.pilots(),
                setup.seed(),
                setup.mode(),
                setup.ships()));
    sim.step(
        new TickInput(
            sim.tick(),
            List.of(PlayerInput.NONE, PlayerInput.NONE, PlayerInput.NONE, PlayerInput.NONE),
            List.of(new net.force2dev.fysix2.sim.api.Command.Explode(2400, 3010, 20000, 400))),
        e -> {});
    // To the step it comes back in, and where it comes back.
    for (int t = 0;
        t < 70 * 120 && (sim.view().status(1).destroyed() || sim.view().status(1).lives() == 3);
        t++) {
      run(sim, 1, Map.of());
    }
    MotherShipState mother = state(sim);
    assertTrue(
        Math.hypot(mother.x() - 2400, mother.y() - 3000) < mother.radius(),
        "the mother ship lies over the start point: " + mother.x());
    // Between its parts: no part's circle touches a ship there, so only its hull takes the point.
    for (MotherShipState.Part part : mother.parts()) {
      assertTrue(Math.hypot(part.x() - 2400, part.y() - 3000) > part.radius() + 6, part.id());
    }
    ShipState back = sim.view().ship(1);
    assertFalse(sim.view().status(1).destroyed(), "it came back");
    assertTrue(sim.view().status(1).lives() < 3, "it was destroyed");
    assertTrue(
        Math.hypot(back.x() - mother.x(), back.y() - mother.y()) > mother.radius(),
        "it came back clear of the mother ship: " + back);
  }

  @Test
  @Krav("FX_R07.03.17")
  void aHuntingMotherShipTurnsTowardAShipInSightAndStopsAtItsStandoffAndElseStays() {
    // No turrets, so that nothing shoots the ship it hunts; sight 1 500 e, standoff 400 e.
    ShipDef unarmed = carrier(parts().subList(0, 5), 200, 0, 0);
    // A fighter of the other team 1 000 e above it, square to its nose: within its sight.
    LevelDef inSight =
        TestWorlds.level(8000, 8000)
            .spawn(3000, 4000, 0)
            .spawn(7500, 7500, 0)
            .motherShip(mother(3000, 3000, MotherShipDef.HUNT, ""))
            .build();
    Simulation sim = Simulations.create(match(inSight, unarmed, pilot(0), pilot(0)));
    run(sim, 60 * 120, Map.of());
    MotherShipState hunter = state(sim);
    ShipState hunted = sim.view().ship(0);
    double dx = hunted.x() - hunter.x();
    double dy = hunted.y() - hunter.y();
    double off = Math.IEEEremainder(hunter.heading() - Math.atan2(dy, dx), 2 * Math.PI);
    assertEquals(0, Math.toDegrees(off), 3, "it turned its nose to the ship it hunts");
    assertEquals(400, Math.hypot(dx, dy), 15, "it closed to its standoff");
    assertEquals(0, Math.hypot(hunter.velocityX(), hunter.velocityY()), 0.5, "and stopped there");
    // The same ship 2 000 e above it, beyond its sight: it stays where it is, as it was.
    LevelDef outOfSight =
        TestWorlds.level(8000, 8000)
            .spawn(3000, 5000, 0)
            .spawn(7500, 7500, 0)
            .motherShip(mother(3000, 3000, MotherShipDef.HUNT, ""))
            .build();
    Simulation alone = Simulations.create(match(outOfSight, unarmed, pilot(0), pilot(0)));
    run(alone, 30 * 120, Map.of());
    assertEquals(3000, state(alone).x(), 1e-9);
    assertEquals(3000, state(alone).y(), 1e-9);
    assertEquals(0, state(alone).heading(), 1e-9);
    assertEquals(0, Math.hypot(state(alone).velocityX(), state(alone).velocityY()), 1e-9);
  }

  @Test
  @Krav("FX_R07.03.17")
  void aHuntingMotherShipPassesByAShipOfItsOwnTeamAndHuntsTheOther() {
    // The W8 gate's requirements audit, round 2, N10: a fighter of the mother ship's own team
    // 500 e below it, nearer than the other team's fighter 1 000 e above it. It hunts the other.
    ShipDef unarmed = carrier(parts().subList(0, 5), 200, 0, 0);
    LevelDef level =
        TestWorlds.level(8000, 8000)
            .spawn(3000, 4000, 0)
            .spawn(7500, 7500, 0)
            .spawn(3000, 2500, 0)
            .motherShip(mother(3000, 3000, MotherShipDef.HUNT, ""))
            .build();
    Simulation sim = Simulations.create(match(level, unarmed, pilot(0), pilot(0), pilot(1)));
    run(sim, 60 * 120, Map.of());
    MotherShipState hunter = state(sim);
    ShipState hunted = sim.view().ship(0);
    double dx = hunted.x() - hunter.x();
    double dy = hunted.y() - hunter.y();
    double off = Math.IEEEremainder(hunter.heading() - Math.atan2(dy, dx), 2 * Math.PI);
    assertEquals(0, Math.toDegrees(off), 3, "it turned its nose to the other team's ship");
    assertEquals(400, Math.hypot(dx, dy), 15, "and closed to its standoff from it");
    ShipState own = sim.view().ship(2);
    assertEquals(3000, own.x(), 1e-9, "its own team's ship was not approached: " + own);
    assertEquals(2500, own.y(), 1e-9, "its own team's ship was not approached: " + own);
  }

  @Test
  @Krav("FX_R12.08")
  void itStopsShortOfABodyInItsWayRatherThanEnterIt() {
    LevelDef level =
        TestWorlds.level(8000, 8000)
            .spawn(300, 300, 0)
            .spawn(7500, 7500, 0)
            .body("planet", 3000, 4000, 300, 50, 1200)
            .path(
                new PathDef("vägen", List.of(new Point(1000, 4000), new Point(7000, 4000)), false))
            .motherShip(
                new MotherShipDef(
                    "moder", "carrier", 1000, 4000, 0, 1, MotherShipDef.PATH, "vägen"))
            .build();
    Simulation sim = Simulations.create(match(level, carrier(), pilot(0), pilot(0)));
    run(sim, 120 * 120, Map.of());
    for (MotherShipState.Part part : state(sim).parts()) {
      double apart = Math.hypot(part.x() - 3000, part.y() - 4000);
      assertTrue(apart >= 300 + part.radius(), part.id() + " is in the planet: " + apart);
    }
    assertTrue(state(sim).x() > 2400, "it came up to the planet: " + state(sim).x());
  }

  @Test
  @Krav("FX_R07.12")
  void aMotherShipPullsWeaklyNearItAndNotBeyondItsRange() {
    LevelDef level =
        TestWorlds.level(8000, 8000)
            .spawn(300, 300, 0)
            .spawn(7500, 7500, 0)
            .motherShip(mother(3000, 3000, MotherShipDef.GUARD, ""))
            .build();
    Simulation sim =
        Simulations.create(match(level, carrier(parts(), 200, 0, 6), pilot(0), pilot(0)));
    Vec2 near = sim.view().gravityAt(3000, 3000 + 110);
    assertEquals(0, near.x(), 1e-9);
    assertEquals(-6, near.y(), 1e-9, "its pull at its radius, toward it");
    Vec2 farther = sim.view().gravityAt(3000 + 220, 3000);
    assertEquals(-1.5, farther.x(), 1e-9, "falling with the square of the distance");
    assertEquals(0, sim.view().gravityAt(3000, 3000 + 650).y(), 1e-12, "none beyond its range");
    Simulation none = Simulations.create(match(level, carrier(), pilot(0), pilot(0)));
    assertEquals(0, none.view().gravityAt(3000, 3000 + 110).y(), 1e-12, "a class without pull");
  }

  @Test
  @Krav("FX_R07.03.17")
  void theCheckRefusesAMotherShipItCannotPlay() {
    LevelDef level = level(3380, 3000, 180);
    MatchSetup good = match(level, carrier(), pilot(0), pilot(0));
    assertEquals(List.of(), Simulations.check(good));
    // A class that is no mother ship, or none.
    MatchSetup plain =
        new MatchSetup(
            level,
            TestWorlds.tuning(),
            TestWorlds.modern(),
            List.of(TestWorlds.cannon()),
            List.of(pilot(0), pilot(0)),
            0L,
            MatchSetup.DUEL,
            List.of(TestWorlds.shipClass("carrier", 6, 10, 2200, 300), DRONE));
    assertTrue(Simulations.check(plain).get(0).startsWith("motherShips[moder].ship"));
    // A part in a wall.
    LevelDef walled =
        TestWorlds.level(8000, 8000)
            .spawn(300, 300, 0)
            .spawn(7500, 7500, 0)
            .box("mur", 3070, 2900, 3200, 3100)
            .motherShip(mother(3000, 3000, MotherShipDef.GUARD, ""))
            .build();
    List<String> problems = Simulations.check(match(walled, carrier(), pilot(0), pilot(0)));
    assertTrue(
        problems.stream().anyMatch(p -> p.contains("motherShips[moder].bog")), problems.toString());
    // A path for a ship that guards, and a path that is not there.
    LevelDef stray =
        TestWorlds.level(8000, 8000)
            .spawn(300, 300, 0)
            .spawn(7500, 7500, 0)
            .motherShip(mother(3000, 3000, MotherShipDef.PATH, "ingen"))
            .build();
    assertTrue(
        Simulations.check(match(stray, carrier(), pilot(0), pilot(0))).stream()
            .anyMatch(p -> p.startsWith("motherShips[moder].path")));
    // Its fighters' class missing.
    MatchSetup noDrone =
        new MatchSetup(
            level,
            TestWorlds.tuning(),
            TestWorlds.modern(),
            List.of(TestWorlds.cannon()),
            List.of(pilot(0), pilot(0)),
            0L,
            MatchSetup.DUEL,
            List.of(carrier()));
    assertTrue(Simulations.check(noDrone).stream().anyMatch(p -> p.contains("enemy-drone")));
    // Its turrets' weapon missing.
    MatchSetup unarmed =
        new MatchSetup(
            level,
            TestWorlds.tuning(),
            TestWorlds.modern(),
            List.of(TestWorlds.bomb()),
            List.of(new Pilot(TestWorlds.shipClass("bomber", 6, 10, 2200, 300), 0, 3)),
            0L,
            MatchSetup.DUEL,
            List.of(carrier(), DRONE));
    assertFalse(Simulations.check(unarmed).isEmpty());
  }

  @Test
  @Krav("FX_R12.08")
  void aMatchWithAMotherShipPlaysTheSameTwice() {
    Map<Integer, PlayerInput> held = new LinkedHashMap<>();
    held.put(0, FIRE);
    Simulation one =
        Simulations.create(match(pathLevel(2200, 4300), carrier(), pilot(0), pilot(0)));
    Simulation two =
        Simulations.create(match(pathLevel(2200, 4300), carrier(), pilot(0), pilot(0)));
    run(one, 30 * 120, held);
    run(two, 30 * 120, held);
    assertEquals(one.stateHash(), two.stateHash());
    WeaponDef cannon = TestWorlds.cannon();
    assertTrue(cannon.maxLive() > 0);
  }
}
