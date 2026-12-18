package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MotherDef;
import net.force2dev.fysix2.format.api.MotherShipDef;
import net.force2dev.fysix2.format.api.PartDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.Crew;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.MotherShipState;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A mother ship flown by two players (FX_R03.13, docs/adr/0117): one at the helm flies it by its
 * engine and rudder, the other aims and fires its turrets; their own ships are out of play until it
 * is destroyed.
 */
class CrewedMotherShipTest {

  private static final double DT = 1.0 / 120;

  /** Its turn rate, in degrees a second, and its acceleration, the engine's force over its mass. */
  private static final double TURN = 8;

  private static final double ACCEL = 3200.0 / 400;

  private static PartDef part(String id, String kind, double x, double y, double r, double hull) {
    return new PartDef(id, kind, x, y, r, hull, "", 0, 0, 0);
  }

  /** A turret seeing 180 degrees round its side, turning at 90 degrees a second. */
  private static PartDef turret(String id, double x, double y, double direction) {
    return new PartDef(id, PartDef.TURRET, x, y, 8, 60, "cannon", direction, 180, 90);
  }

  /** A mother ship along x, as MotherShipTest's, that launches no fighters. */
  private static ShipDef carrier() {
    return new ShipDef(
        FormatVersion.SHIP,
        "carrier",
        List.of(new Point(100, 0), new Point(-100, 50), new Point(-100, -50)),
        110,
        400,
        3200,
        TURN,
        1000,
        200,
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
            List.of(
                part("bog", PartDef.HULL, 80, 0, 20, 100),
                part("sköld", PartDef.SHIELD, 45, 0, 14, 100),
                part("kärna", PartDef.CORE, 10, 0, 18, 150),
                part("motor", PartDef.ENGINE, -80, 0, 18, 100),
                turret("babord", 0, 40, 90),
                turret("styrbord", 0, -40, -90)),
            25,
            1500,
            400,
            "",
            0,
            0,
            0,
            0,
            0));
  }

  /**
   * Players 1 and 2 on team 1, the mother ship's, aboard it at (3000, 3000), its nose along x;
   * player 3, of team 0, 300 e below it, where its starboard turret would see it.
   */
  private static MatchSetup crewed(Crew crew) {
    LevelDef level =
        TestWorlds.level(8000, 8000)
            .spawn(1000, 1000, 0)
            .spawn(1200, 1000, 0)
            .spawn(3000, 2700, 90)
            .motherShip(new MotherShipDef("moder", "carrier", 3000, 3000, 0, 1, "guard", ""))
            .build();
    return new MatchSetup(
            level,
            TestWorlds.tuning(),
            TestWorlds.modern(),
            List.of(TestWorlds.cannon()),
            List.of(pilot(1), pilot(1), pilot(0)),
            0L,
            MatchSetup.DUEL,
            List.of(carrier()))
        .withCrews(crew == null ? List.of() : List.of(crew));
  }

  private static Pilot pilot(int team) {
    return new Pilot(TestWorlds.fighter(), team, 3);
  }

  private static List<SimEvent> step(Simulation sim, PlayerInput helm, PlayerInput gunner) {
    List<SimEvent> events = new ArrayList<>();
    sim.step(
        new TickInput(sim.tick(), List.of(helm, gunner, PlayerInput.NONE), List.of()), events::add);
    return events;
  }

  private static MotherShipState ship(Simulation sim) {
    return sim.view().motherShips().get(0);
  }

  private static MotherShipState.Part part(Simulation sim, String id) {
    return ship(sim).parts().stream()
        .filter(p -> p.id().equals("moder." + id))
        .findFirst()
        .orElseThrow();
  }

  private static List<String> turretsFired(List<SimEvent> events) {
    return events.stream()
        .filter(SimEvent.TurretFired.class::isInstance)
        .map(e -> ((SimEvent.TurretFired) e).turret())
        .distinct()
        .toList();
  }

  private static final PlayerInput FIRE =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);

  @Test
  @Krav("FX_R03.13")
  void oneAtTheHelmFliesItByEngineAndRudderAndTheOtherAimsAndFiresItsTurrets() {
    Simulation sim = Simulations.create(crewed(new Crew(0, 0, 1)));
    // The helm: full throttle and full left; the gunner: full right, the trigger not yet held.
    PlayerInput helm = new PlayerInput(-1f, 1f, PlayerInput.BUTTON_FIRE, Float.NaN);
    PlayerInput gunner = new PlayerInput(1f, 1f, 0, Float.NaN);
    List<SimEvent> events = new ArrayList<>();
    double heading = ship(sim).heading();
    double vx = 0;
    double vy = 0;
    for (int t = 0; t < 240; t++) {
      events.addAll(step(sim, helm, gunner));
      MotherShipState now = ship(sim);
      double turned = now.heading() - heading;
      assertTrue(turned > 0 && turned <= Math.toRadians(TURN) * DT + 1e-12, "turned " + turned);
      double change = Math.hypot(now.velocityX() - vx, now.velocityY() - vy);
      assertTrue(change <= ACCEL * DT + 1e-9, "speeded up by " + change);
      heading = now.heading();
      vx = now.velocityX();
      vy = now.velocityY();
      // Their own ships are out of play, with their lives kept.
      for (int slot = 0; slot < 2; slot++) {
        assertTrue(sim.view().status(slot).destroyed(), "slot " + slot + " aboard");
        assertEquals(3, sim.view().status(slot).lives());
      }
    }
    MotherShipState flown = ship(sim);
    // Two seconds: turned left by 16 degrees, at most 16 e/s along its nose, and moved.
    assertEquals(16, Math.toDegrees(flown.heading()), 1e-6);
    double speed = Math.hypot(flown.velocityX(), flown.velocityY());
    assertTrue(speed > 12 && speed <= 2 * ACCEL + 1e-9, "speed " + speed);
    assertTrue(
        Math.abs(Math.atan2(flown.velocityY(), flown.velocityX()) - flown.heading()) < 0.1,
        "along its nose");
    assertTrue(flown.x() > 3010, "it moved: " + flown.x());
    // The gunner's aim turned right at the turrets' 90 degrees a second, a half turn in two s.
    assertEquals(0, Math.cos(flown.aim() - Math.toRadians(-180)) - 1, 1e-9, "aim " + flown.aim());
    // The helm's trigger fires nothing; nor do the turrets while the gunner does not hold it, an
    // enemy in their sight or not.
    assertEquals(List.of(), turretsFired(events));
    // The gunner aims down at the enemy below and fires: the starboard turret, whose view holds
    // the aim, turns to it and fires; the port turret, which cannot bear, does not.
    List<SimEvent> fired = new ArrayList<>();
    PlayerInput down =
        new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, (float) Math.toRadians(-90));
    for (int t = 0; t < 240; t++) {
      fired.addAll(step(sim, PlayerInput.NONE, down));
    }
    assertEquals(List.of("moder.styrbord"), turretsFired(fired));
    assertEquals(-Math.PI / 2, part(sim, "styrbord").barrel(), 1e-6);
    // The helm let go: the ship brakes toward a halt, by its acceleration at most.
    assertTrue(Math.hypot(ship(sim).velocityX(), ship(sim).velocityY()) < speed);
    assertEquals(0, ship(sim).helm());
    assertEquals(1, ship(sim).gunner());
  }

  @Test
  @Krav("FX_R03.13")
  void withoutAGunnerItsTurretsAimThemselvesAndWithoutAHelmItKeepsItsBehaviour() {
    // The helm alone: the starboard turret fires by itself at the enemy below.
    Simulation helmOnly = Simulations.create(crewed(new Crew(0, 0, Crew.NONE)));
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 360; t++) {
      events.addAll(step(helmOnly, PlayerInput.NONE, FIRE));
    }
    assertEquals(List.of("moder.styrbord"), turretsFired(events));
    assertFalse(helmOnly.view().status(1).destroyed(), "the second player flies its own ship");
    assertTrue(Double.isNaN(ship(helmOnly).aim()));
    // The gunner alone: the throttle of the slot at the guns moves nothing; it guards.
    Simulation gunnerOnly = Simulations.create(crewed(new Crew(0, Crew.NONE, 1)));
    PlayerInput everything = new PlayerInput(1f, 1f, 0, Float.NaN);
    for (int t = 0; t < 240; t++) {
      step(gunnerOnly, PlayerInput.NONE, everything);
    }
    assertEquals(0, ship(gunnerOnly).velocityX());
    assertEquals(0, ship(gunnerOnly).heading());
    assertEquals(3000, ship(gunnerOnly).x());
  }

  @Test
  @Krav("FX_R03.13")
  void whenItIsDestroyedItsCrewEachLoseALifeAndComeBackInShipsOfTheirOwn() {
    Simulation sim = Simulations.create(crewed(new Crew(0, 0, 1)));
    List<SimEvent> events = new ArrayList<>();
    for (int k = 0; k < 80 && !ship(sim).destroyed(); k++) {
      MotherShipState.Part core = part(sim, "kärna");
      sim.step(
          new TickInput(
              sim.tick(),
              List.of(PlayerInput.NONE, PlayerInput.NONE, PlayerInput.NONE),
              List.of(new Command.Explode(core.x(), core.y() + 25, 4000, 200))),
          events::add);
      for (int t = 0; t < 30; t++) {
        events.addAll(step(sim, PlayerInput.NONE, PlayerInput.NONE));
      }
    }
    assertTrue(ship(sim).destroyed(), "the mother ship was destroyed: " + ship(sim));
    for (int slot = 0; slot < 2; slot++) {
      final int s = slot;
      assertTrue(
          events.stream().anyMatch(e -> e instanceof SimEvent.Destroyed d && d.slot() == s),
          "slot " + slot + " told of as destroyed");
      assertEquals(2, sim.view().status(slot).lives());
    }
    for (int t = 0; t < 600; t++) {
      events.addAll(step(sim, PlayerInput.NONE, PlayerInput.NONE));
    }
    for (int slot = 0; slot < 2; slot++) {
      final int s = slot;
      assertTrue(
          events.stream().anyMatch(e -> e instanceof SimEvent.Respawned r && r.slot() == s),
          "slot " + slot + " came back");
      assertFalse(sim.view().status(slot).destroyed());
    }
    assertEquals(Crew.NONE, ship(sim).helm());
  }

  @Test
  @Krav("FX_R03.13")
  void aCrewedMatchRunsToTheSameStateTwice() {
    List<Long> sums = new ArrayList<>();
    for (int run = 0; run < 2; run++) {
      Simulation sim = Simulations.create(crewed(new Crew(0, 0, 1)));
      for (int t = 0; t < 600; t++) {
        float turn = (float) Math.sin(t / 50.0);
        step(
            sim,
            new PlayerInput(turn, t % 200 < 120 ? 1f : 0f, 0, Float.NaN),
            new PlayerInput(-turn, 0f, t % 30 < 15 ? PlayerInput.BUTTON_FIRE : 0, Float.NaN));
      }
      sums.add(sim.stateHash());
    }
    assertEquals(sums.get(0), sums.get(1));
    // And a crew is in the sum: the same match with the gunner's aim turned the other way differs.
    Simulation other = Simulations.create(crewed(new Crew(0, 0, 1)));
    for (int t = 0; t < 600; t++) {
      float turn = (float) Math.sin(t / 50.0);
      step(
          other,
          new PlayerInput(turn, t % 200 < 120 ? 1f : 0f, 0, Float.NaN),
          new PlayerInput(turn, 0f, 0, Float.NaN));
    }
    assertFalse(sums.get(0) == other.stateHash());
  }

  @Test
  @Krav("FX_R03.13")
  void theCheckNamesEachCrewItCannotSeat() {
    assertEquals(List.of(), Simulations.check(crewed(new Crew(0, 0, 1))));
    assertEquals(
        List.of("crews[0]: the level has no mother ship 1"),
        Simulations.check(crewed(new Crew(1, 0, 1))));
    assertEquals(
        List.of("crews[0]: no one is aboard"),
        Simulations.check(crewed(new Crew(0, Crew.NONE, Crew.NONE))));
    assertEquals(
        List.of("crews[0]: one player at both the helm and the guns"),
        Simulations.check(crewed(new Crew(0, 1, 1))));
    assertEquals(
        List.of("crews[0]: no player's slot 5"), Simulations.check(crewed(new Crew(0, 0, 5))));
    assertEquals(
        List.of("crews[0]: the player 2 is not on the mother ship's team 1"),
        Simulations.check(crewed(new Crew(0, 0, 2))));
    MatchSetup twice =
        crewed(null).withCrews(List.of(new Crew(0, 0, Crew.NONE), new Crew(0, 1, Crew.NONE)));
    assertEquals(List.of("crews[1]: the mother ship 0 has another crew"), Simulations.check(twice));
  }
}
