package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MotherDef;
import net.force2dev.fysix2.format.api.MotherShipDef;
import net.force2dev.fysix2.format.api.PartDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WeaponDef;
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

  /** A turret seeing 180 degrees round its side, turning at a rate in degrees a second. */
  private static PartDef turret(String id, double x, double y, double direction, double rate) {
    return new PartDef(id, PartDef.TURRET, x, y, 8, 60, "cannon", direction, 180, rate);
  }

  /** A mother ship along x, as MotherShipTest's, that launches no fighters. */
  private static ShipDef carrier() {
    return carrier(true);
  }

  /** The same, with its shield's generator or without, when a cannon can break it up. */
  private static ShipDef carrier(boolean shielded) {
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
                part(
                    shielded ? "sköld" : "lastrum",
                    shielded ? PartDef.SHIELD : PartDef.HULL,
                    45,
                    0,
                    14,
                    100),
                part("kärna", PartDef.CORE, 10, 0, 18, 150),
                part("motor", PartDef.ENGINE, -80, 0, 18, 100),
                // The port turret the faster: a gunner's aim turns at the fastest's rate.
                turret("babord", 0, 40, 90, 90),
                turret("styrbord", 0, -40, -90, 45)),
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
    return crewed(crew, true);
  }

  /** The same, the mother ship with its shield's generator or without. */
  private static MatchSetup crewed(Crew crew, boolean shielded) {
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
            List.of(carrier(shielded)))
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
      if (t == 119) {
        // A turn to the right turns the aim clockwise: a quarter turn in a second.
        assertEquals(-Math.PI / 2, now.aim(), 1e-9, "the aim turned right");
      }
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
      assertEquals(3000, sim.view().ship(slot).x(), 1e-9, "put where the mother ship was");
    }
    // They wait the respawn delay of 2 s, as a ship destroyed does, from the break-up.
    long broke =
        events.stream()
            .filter(e -> e instanceof SimEvent.Destroyed d && d.slot() == 0)
            .findFirst()
            .orElseThrow()
            .tick();
    for (long t = sim.tick(); t < broke + 2 * 120 - 1; t++) {
      events.addAll(step(sim, PlayerInput.NONE, PlayerInput.NONE));
      assertTrue(sim.view().status(0).destroyed(), "not back before the delay: step " + t);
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

  /**
   * Strid on the crewed level, player 3 of team 0 300 e below the mother ship of team 1, whose
   * shield's generator is left out when a cannon is to break it up.
   */
  private static MatchSetup battle(List<Crew> crews, boolean shielded) {
    LevelDef level =
        TestWorlds.level(8000, 8000)
            .modes(LevelDef.MODE_BATTLE)
            .spawn(1000, 1000, 0, 1)
            .spawn(1200, 1000, 0, 1)
            .spawn(3000, 2700, 90, 0)
            .motherShip(new MotherShipDef("moder", "carrier", 3000, 3000, 0, 1, "guard", ""))
            .build();
    MatchSetup setup =
        new MatchSetup(
                level,
                TestWorlds.tuning(),
                TestWorlds.modernFor(600),
                List.of(TestWorlds.cannon()),
                List.of(pilot(1), pilot(1), pilot(0)),
                0L,
                MatchSetup.BATTLE,
                List.of(carrier(shielded)),
                null,
                net.force2dev.fysix2.format.api.MissionDef.MEDIUM,
                0)
            .withCrews(crews);
    assertEquals(List.of(), Simulations.check(setup));
    return setup;
  }

  /**
   * Player 3 faces the mother ship and fires at it until it breaks up; the teams' points after,
   * with the ship crewed by players 1 and 2 or not.
   */
  private static List<Integer> pointsForBreakingIt(List<Crew> crews) {
    Simulation sim = Simulations.create(battle(crews, false));
    for (int t = 0; t < 120 * 300 && !ship(sim).destroyed(); t++) {
      sim.step(
          new TickInput(sim.tick(), List.of(PlayerInput.NONE, PlayerInput.NONE, FIRE), List.of()),
          e -> {});
    }
    assertTrue(ship(sim).destroyed(), "player 3 broke the mother ship up: " + ship(sim));
    return sim.view().teams().scores();
  }

  @Test
  @Krav("FX_R03.13")
  void inStridBreakingUpACrewedMotherShipScoresAPointForEachOfItsCrew() {
    assertEquals(
        List.of(2, 0),
        pointsForBreakingIt(List.of(new Crew(0, 0, 1))),
        "a point to team 0 for each of the crew, as for their own ships");
    assertEquals(
        List.of(1, 0),
        pointsForBreakingIt(List.of(new Crew(0, 0, Crew.NONE))),
        "one for a helm alone");
    assertEquals(List.of(0, 0), pointsForBreakingIt(List.of()), "and none for the computer's");
  }

  @Test
  @Krav("FX_R03.13")
  void inStridAShipTheGunnersTurretsDestroyScoresForTheGunnersTeam() {
    Simulation sim = Simulations.create(battle(List.of(new Crew(0, 0, 1)), true));
    PlayerInput down = new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, (float) (-Math.PI / 2));
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 120 * 30 && sim.view().teams().scores().get(1) == 0; t++) {
      sim.step(
          new TickInput(sim.tick(), List.of(PlayerInput.NONE, down, PlayerInput.NONE), List.of()),
          events::add);
    }
    assertTrue(
        events.stream().anyMatch(e -> e instanceof SimEvent.Destroyed d && d.slot() == 2),
        "the turrets destroyed player 3");
    assertTrue(
        events.stream()
            .anyMatch(e -> e instanceof SimEvent.Destroyed d && d.slot() == 2 && d.by() == 1),
        "booked on the gunner");
    assertEquals(List.of(0, 1), sim.view().teams().scores(), "a point to the gunner's team");
  }

  @Test
  @Krav("FX_R03.13")
  void theHelmPointsAtItsClasssRateThrottlesAndBrakesAndSteersNothingWithoutAnEngine() {
    // Pointing up: it turns at 8 degrees a second, no faster, and stops on the point.
    Simulation sim = Simulations.create(crewed(new Crew(0, 0, 1)));
    PlayerInput up = new PlayerInput(0f, 0f, 0, (float) (Math.PI / 2));
    double before = ship(sim).heading();
    for (int t = 0; t < 120 * 12; t++) {
      step(sim, up, PlayerInput.NONE);
      double turned = ship(sim).heading() - before;
      assertTrue(turned >= 0 && turned <= Math.toRadians(TURN) * DT + 1e-12, "turned " + turned);
      before = ship(sim).heading();
    }
    assertEquals(Math.PI / 2, ship(sim).heading(), 1e-6, "on the point after 11.25 s");
    assertEquals(3000, ship(sim).x(), 1e-9, "without throttle it stays");
    // Full throttle two seconds, then let go: it slows by its acceleration a second to a halt.
    PlayerInput full = new PlayerInput(0f, 1f, 0, Float.NaN);
    for (int t = 0; t < 240; t++) {
      step(sim, full, PlayerInput.NONE);
    }
    double speed = Math.hypot(ship(sim).velocityX(), ship(sim).velocityY());
    assertEquals(2 * ACCEL, speed, 1e-6, "speeding up by its acceleration");
    for (int t = 0; t < 120; t++) {
      step(sim, PlayerInput.NONE, PlayerInput.NONE);
    }
    assertEquals(
        ACCEL, Math.hypot(ship(sim).velocityX(), ship(sim).velocityY()), 1e-6, "slowed by one");
    // Its engine part shot off, the helm neither turns nor speeds it.
    Simulation lame = Simulations.create(crewed(new Crew(0, 0, 1)));
    for (int k = 0; k < 80 && !part(lame, "motor").destroyed(); k++) {
      MotherShipState.Part engine = part(lame, "motor");
      lame.step(
          new TickInput(
              lame.tick(),
              List.of(PlayerInput.NONE, PlayerInput.NONE, PlayerInput.NONE),
              List.of(new Command.Explode(engine.x() - 25, engine.y(), 4000, 200))),
          e -> {});
      for (int t = 0; t < 30; t++) {
        step(lame, PlayerInput.NONE, PlayerInput.NONE);
      }
    }
    assertTrue(part(lame, "motor").destroyed());
    assertFalse(ship(lame).destroyed());
    double heading = ship(lame).heading();
    PlayerInput everything = new PlayerInput(-1f, 1f, 0, Float.NaN);
    double was = Math.hypot(ship(lame).velocityX(), ship(lame).velocityY());
    for (int t = 0; t < 240; t++) {
      step(lame, everything, PlayerInput.NONE);
      double now = Math.hypot(ship(lame).velocityX(), ship(lame).velocityY());
      assertTrue(now <= was + 1e-9, "no faster without its engine: " + now);
      was = now;
    }
    assertEquals(heading, ship(lame).heading(), 1e-12, "nor turned");
  }

  /**
   * The crewed mother ship of {@link #crewed} put at a place with a heading, in a field of 4000 by
   * 4000 e, the players' start points far from it.
   */
  private static MatchSetup crewedAt(double x, double y, double heading) {
    return crewedAt(x, y, heading, b -> b);
  }

  /** The same, with walls or bodies added to the level. */
  private static MatchSetup crewedAt(
      double x,
      double y,
      double heading,
      java.util.function.UnaryOperator<TestWorlds.Builder> more) {
    LevelDef level =
        more.apply(
                TestWorlds.level(4000, 4000)
                    .spawn(2000, 1800, 0)
                    .spawn(2200, 1800, 0)
                    .spawn(2000, 2200, 90)
                    .motherShip(
                        new MotherShipDef("moder", "carrier", x, y, heading, 1, "guard", "")))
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
        .withCrews(List.of(new Crew(0, 0, 1)));
  }

  /**
   * Drives the crewed mother ship nose first along a heading at full throttle for a minute, until
   * it stands against what stops it; then steers it with a control for at most a minute. Returns
   * how far its centre got from where it stood, at the farthest, and how far it turned from its
   * heading there.
   */
  private static double[] outOfTheCorner(double x, double y, double heading, PlayerInput control) {
    Simulation sim = Simulations.create(crewedAt(x, y, heading));
    PlayerInput into = new PlayerInput(0f, 1f, 0, (float) Math.toRadians(heading));
    for (int t = 0; t < 120 * 60; t++) {
      step(sim, into, PlayerInput.NONE);
    }
    MotherShipState stuck = ship(sim);
    for (int t = 0; t < 120 * 5; t++) {
      step(sim, into, PlayerInput.NONE);
    }
    // Held where it was stopped. Its nose's heading, a float, may leave a millionth of an e/s of
    // its speed along the edge, which it slides at.
    assertEquals(stuck.x(), ship(sim).x(), 1e-3, "it stands where it was stopped: " + ship(sim));
    assertEquals(stuck.y(), ship(sim).y(), 1e-3);
    assertTrue(Math.hypot(stuck.x() - x, stuck.y() - y) > 150, "it drove there: " + stuck);
    double farthest = 0;
    double turned = 0;
    for (int t = 0; t < 120 * 60; t++) {
      step(sim, control, PlayerInput.NONE);
      MotherShipState now = ship(sim);
      farthest = Math.max(farthest, Math.hypot(now.x() - stuck.x(), now.y() - stuck.y()));
      turned =
          Math.max(
              turned, Math.abs(Math.IEEEremainder(now.heading() - stuck.heading(), 2 * Math.PI)));
    }
    return new double[] {farthest, turned};
  }

  @Test
  @Krav("FX_R03.13")
  void theHelmGetsTheShipOutOfACornerOfTheFieldItWasDrivenInto() {
    // Into the south-west corner, then pointing at the middle with full throttle: within a minute
    // it has turned round and flown well away (gate review W9b, B1). A half turn at 8 degrees a
    // second takes 22.5 s; the rest of the minute it flies at up to 25 e/s.
    PlayerInput middle = new PlayerInput(0f, 1f, 0, (float) Math.toRadians(45));
    double[] southWest = outOfTheCorner(400, 400, -135, middle);
    assertTrue(southWest[0] > 300, "out of the south-west corner: " + southWest[0] + " e");
    assertTrue(southWest[1] > Math.toRadians(170), "turned round: " + southWest[1]);
    // The north-east corner the same, pointing at the middle.
    PlayerInput back = new PlayerInput(0f, 1f, 0, (float) Math.toRadians(-135));
    double[] northEast = outOfTheCorner(3600, 3600, 45, back);
    assertTrue(northEast[0] > 300, "out of the north-east corner: " + northEast[0] + " e");
    // A full turn to the right or the left with full throttle, and one without throttle: each
    // turns it round, and the throttle takes it away.
    List<PlayerInput> turns =
        List.of(
            new PlayerInput(1f, 1f, 0, Float.NaN),
            new PlayerInput(-1f, 1f, 0, Float.NaN),
            new PlayerInput(1f, 0f, 0, Float.NaN));
    for (PlayerInput turn : turns) {
      double[] out = outOfTheCorner(400, 400, -135, turn);
      assertTrue(
          out[1] > Math.toRadians(170), turn + " turned it " + Math.toDegrees(out[1]) + " degrees");
      assertTrue(out[0] > 200 || turn.thrust() == 0, turn + " moved it " + out[0] + " e");
    }
    // A ship that starts nearer the west edge than it reaches, so without the room to turn round,
    // driven down against the south edge: turning right swings its bow into the west edge, and
    // the helm backs it away to make room for the turn.
    for (PlayerInput turn : List.of(turns.get(0), turns.get(2))) {
      double[] out = outOfTheCorner(90, 300, -90, turn);
      assertTrue(
          out[1] > Math.toRadians(170),
          "from the edge, " + turn + " turned it " + Math.toDegrees(out[1]) + " degrees");
    }
  }

  /** How far a mother ship's standing parts reach from its centre. */
  private static double reach(MotherShipState m) {
    double reach = 0;
    for (MotherShipState.Part p : m.parts()) {
      if (!p.destroyed()) {
        reach = Math.max(reach, Math.hypot(p.x() - m.x(), p.y() - m.y()) + p.radius());
      }
    }
    return reach;
  }

  /** How near a mother ship's centre is to the edge of a field of a width and a height. */
  private static double toTheEdge(MotherShipState m, double width, double height) {
    return Math.min(Math.min(m.x(), m.y()), Math.min(width - m.x(), height - m.y()));
  }

  /** A class as the game ships it. */
  private static ShipDef shipped(String name) throws IOException {
    Path file = Path.of("..", "assets", "data", "ships", name + ".json");
    try (InputStream in = Files.newInputStream(file)) {
      return Formats.readShip(in, file.toString());
    }
  }

  /** A weapon as the game ships it. */
  private static WeaponDef shippedWeapon(String name) throws IOException {
    Path file = Path.of("..", "assets", "data", "weapons", name + ".json");
    try (InputStream in = Files.newInputStream(file)) {
      return Formats.readWeapon(in, file.toString());
    }
  }

  /** A step of a match whose slots past the three players' are the mother ship's fighters. */
  private static void stepAll(Simulation sim, PlayerInput helm) {
    List<PlayerInput> in = new ArrayList<>(List.of(helm, PlayerInput.NONE, PlayerInput.NONE));
    while (in.size() < sim.view().shipCount()) {
      in.add(PlayerInput.NONE);
    }
    sim.step(new TickInput(sim.tick(), in, List.of()), e -> {});
  }

  private static PlayerInput pointAt(Simulation sim, double x, double y) {
    MotherShipState m = ship(sim);
    return new PlayerInput(0f, 1f, 0, (float) Math.atan2(y - m.y(), x - m.x()));
  }

  @Test
  @Krav("FX_R03.13")
  void theGamesCarrierDrivenIntoACornerAtAnAngleKeepsItsRoomAndGetsOut() throws IOException {
    // Moderskeppen's field and planet, the game's carrier crewed on Västra's line from its start
    // into the north-east corner, 24.4 degrees off the long edge: where the gate's first round
    // found it wedged, bow on one edge and side on the other, and where without its room to turn
    // round it wedges again (gate review W9b, round 2).
    LevelDef level =
        TestWorlds.level(6000, 4000)
            .body("mitten", 3000, 2000, 220, 60, 1100)
            .spawn(500, 1500, 0)
            .spawn(500, 2500, 0)
            .spawn(5500, 2500, 180)
            .motherShip(
                new MotherShipDef(
                    "moder",
                    "enemy-carrier",
                    4800,
                    2000 + 2000 * 3200 / 4400.0,
                    Math.toDegrees(Math.atan2(2000, 4400)),
                    0,
                    "guard",
                    ""))
            .build();
    MatchSetup setup =
        new MatchSetup(
                level,
                TestWorlds.tuning(),
                TestWorlds.modern(),
                List.of(TestWorlds.cannon(), shippedWeapon("spreader")),
                List.of(pilot(0), pilot(0), pilot(1)),
                0L,
                MatchSetup.DUEL,
                List.of(shipped("enemy-carrier"), shipped("enemy-drone")))
            .withCrews(List.of(new Crew(0, 0, 1)));
    List<PlayerInput> controls =
        List.of(
            new PlayerInput(0f, 1f, 0, Float.NaN), // replaced by pointing at the middle
            new PlayerInput(1f, 1f, 0, Float.NaN),
            new PlayerInput(-1f, 1f, 0, Float.NaN),
            new PlayerInput(1f, 0f, 0, Float.NaN));
    for (int c = 0; c < controls.size(); c++) {
      Simulation sim = Simulations.create(setup);
      double reach = reach(ship(sim));
      for (int t = 0; t < 120 * 90; t++) {
        stepAll(sim, pointAt(sim, 6000, 4000));
        assertTrue(
            toTheEdge(ship(sim), 6000, 4000) >= reach - 1e-9,
            "driven in, it keeps its room to turn from the edge: " + ship(sim));
      }
      MotherShipState stuck = ship(sim);
      assertTrue(
          stuck.x() > 5800 && stuck.y() > 3800, "it slid along the edge into the corner: " + stuck);
      double farthest = 0;
      double turned = 0;
      for (int t = 0; t < 120 * 60; t++) {
        stepAll(sim, c == 0 ? pointAt(sim, 3000, 2000) : controls.get(c));
        MotherShipState now = ship(sim);
        assertTrue(toTheEdge(now, 6000, 4000) >= reach - 1e-9, "it keeps its room to turn: " + now);
        farthest = Math.max(farthest, Math.hypot(now.x() - stuck.x(), now.y() - stuck.y()));
        turned =
            Math.max(
                turned, Math.abs(Math.IEEEremainder(now.heading() - stuck.heading(), 2 * Math.PI)));
      }
      String control = c == 0 ? "pointing at the middle" : controls.get(c).toString();
      assertTrue(
          turned > Math.toRadians(150), control + " turned it " + Math.toDegrees(turned) + " deg");
      assertTrue(
          farthest > 300 || controls.get(c).thrust() == 0,
          control + " took it " + farthest + " e from the corner");
    }
  }

  @Test
  @Krav("FX_R03.13")
  void atTheHelmTheShipSlidesAlongAWallOrTheEdgeItLeansToward() {
    // Driven nose first against a wall's face, or the field's edge, and then steered along a
    // heading that leans toward it by 10, 30 or 60 degrees from along it (80, 60 or 30 from
    // straight at it): it slides along the face at the part of its speed that runs along it,
    // keeping its room to turn from the face (gate review W9b, round 2). With the room kept and no
    // slide it stood still, its step into the face refused; before the room it went on until a
    // part touched, and stopped there.
    for (double lean : new double[] {10, 30, 60}) {
      // At least half of what its top speed, 25 e/s, along the face would take it in 30 s.
      double least = 0.5 * 25 * Math.cos(Math.toRadians(lean)) * 30;
      // The face of a wall to the east, at x = 3000; along it is south, -90 degrees.
      Simulation wall =
          Simulations.create(crewedAt(2500, 3000, 0, b -> b.box("wall", 3000, 500, 3400, 3500)));
      double[] east = slide(wall, 0, -90 + lean, m -> 3000 - m.x());
      assertTrue(east[0] > least, "along the wall, leaning " + lean + ": " + east[0] + " e");
      assertTrue(east[1] >= east[2] - 1e-9, "its room kept from the wall: " + east[1]);
      // The field's west edge; along it is south again, -90 degrees.
      Simulation edge = Simulations.create(crewedAt(600, 3000, 180));
      double[] west = slide(edge, 180, -90 - lean, MotherShipState::x);
      assertTrue(west[0] > least, "along the edge, leaning " + lean + ": " + west[0] + " e");
      assertTrue(west[1] >= west[2] - 1e-9, "its room kept from the edge: " + west[1]);
    }
  }

  @Test
  @Krav("FX_R03.13")
  void atTheHelmTheGamesCarrierSlidesAlongASlantedFaceAndRoundABodyEitherWay() throws IOException {
    // The game's carrier against a face that runs along neither axis, and against Moderskeppen's
    // planet: steered along them, leaning toward them, either way, it slides as along a wall along
    // an axis (gate review W9b, round 3, R3-B1). When the step along x or y alone came first, it
    // was taken whenever it fitted, and the part of the velocity along the face was lost: the
    // carrier moved about a metre a minute along a 45-degree face, and a few metres round the
    // planet's south side.
    double r = Math.sqrt(0.5);
    for (double lean : new double[] {30, 60}) {
      double least = 0.5 * 25 * Math.cos(Math.toRadians(lean)) * 30;
      for (int way : new int[] {1, -1}) {
        // A face from (1586, 1586) to (4414, 4414), x = y, with the wall to its south-east; the
        // carrier is driven at it from the north-west, -45 degrees, and then steered along it.
        Simulation slanted =
            Simulations.create(
                shippedCarrierAt(
                    TestWorlds.level(6000, 6000)
                        .wall("face", 1586, 1586, 4414, 4414, 4697, 4131, 1869, 1303),
                    3000 - 600 * r,
                    3000 + 600 * r,
                    -45));
        double along = way > 0 ? 45 : -135;
        double[] face = slide(slanted, -45, along - way * lean, m -> (m.y() - m.x()) * r);
        String which = (way > 0 ? "north-east" : "south-west") + ", leaning " + lean;
        assertTrue(face[0] > least, "along the slanted face, " + which + ": " + face[0] + " e");
        assertTrue(face[1] >= face[2] - 1e-9, "its room kept from the face: " + face[1]);
        // Moderskeppen's planet, radius 220 at (3000, 2000); the carrier is driven at it from the
        // west, and then steered north or south along it, leaning toward it.
        Simulation planet =
            Simulations.create(
                shippedCarrierAt(
                    TestWorlds.level(6000, 4000).body("mitten", 3000, 2000, 220, 60, 1100),
                    2200,
                    2000,
                    0));
        double[] round =
            slide(planet, 0, way * (90 - lean), m -> Math.hypot(m.x() - 3000, m.y() - 2000) - 220);
        String side = (way > 0 ? "north" : "south") + ", leaning " + lean;
        assertTrue(round[0] > least, "round the planet, " + side + ": " + round[0] + " e");
        assertTrue(round[1] >= round[2] - 1e-9, "its room kept from the planet: " + round[1]);
      }
    }
  }

  /** The game's carrier crewed, helm in seat 1 and guns in seat 2, at a place on a level. */
  private static MatchSetup shippedCarrierAt(
      TestWorlds.Builder level, double x, double y, double heading) throws IOException {
    return new MatchSetup(
            level
                .spawn(100, 100, 0)
                .spawn(100, 300, 0)
                .spawn(300, 100, 0)
                .motherShip(
                    new MotherShipDef("moder", "enemy-carrier", x, y, heading, 0, "guard", ""))
                .build(),
            TestWorlds.tuning(),
            TestWorlds.modern(),
            List.of(TestWorlds.cannon(), shippedWeapon("spreader")),
            List.of(pilot(0), pilot(0), pilot(1)),
            0L,
            MatchSetup.DUEL,
            List.of(shipped("enemy-carrier"), shipped("enemy-drone")))
        .withCrews(List.of(new Crew(0, 0, 1)));
  }

  /**
   * Drives the crewed mother ship along a heading, in degrees, for 30 s, against what stops it;
   * then steers it along another for 30 s. Returns how far it went the second time, the least gap
   * from its centre to the face, and its reach.
   */
  private static double[] slide(
      Simulation sim,
      double into,
      double along,
      java.util.function.ToDoubleFunction<MotherShipState> gap) {
    PlayerInput driving = new PlayerInput(0f, 1f, 0, (float) Math.toRadians(into));
    for (int t = 0; t < 120 * 30; t++) {
      stepAll(sim, driving);
    }
    MotherShipState stopped = ship(sim);
    double least = gap.applyAsDouble(stopped);
    PlayerInput steering = new PlayerInput(0f, 1f, 0, (float) Math.toRadians(along));
    for (int t = 0; t < 120 * 30; t++) {
      stepAll(sim, steering);
      least = Math.min(least, gap.applyAsDouble(ship(sim)));
    }
    MotherShipState now = ship(sim);
    return new double[] {
      Math.hypot(now.x() - stopped.x(), now.y() - stopped.y()), least, reach(stopped)
    };
  }

  @Test
  @Krav("FX_R03.13")
  void twoCarriersAtTheHelmHeldSideOnByEachOtherGetApartByEitherHelmAlone() throws IOException {
    // Moderskeppen's two carriers, both crewed, where the gate's third round left them after one
    // was turned against the other: Västra's fore port turret wedged between Östra's fore port
    // turret and the hull section behind Östra's bow, each carrier inside the other's room to turn
    // round. There every control of either helm alone, the other idle, moved its carrier 0.03 e at
    // most and turned it not at all for 30 s (gate review W9b, round 3, R3-B2). Now a full turn to
    // the right with throttle draws either one apart, turns it round and takes it away, and one
    // without throttle turns it round where it is; the parts never lie in the other's.
    PlayerInput rightAway = new PlayerInput(1f, 1f, 0, Float.NaN);
    PlayerInput right = new PlayerInput(1f, 0f, 0, Float.NaN);
    for (int helm = 0; helm < 2; helm++) {
      String who = helm == 0 ? "Västra" : "Östra";
      double[] away = apart(Simulations.create(heldSideOn()), helm, rightAway);
      assertTrue(away[0] > 300, who + " turning right with throttle went " + away[0] + " e");
      assertTrue(away[1] > Math.toRadians(150), who + " turned " + Math.toDegrees(away[1]));
      assertTrue(away[2] > 300, who + " left the other " + away[2] + " e apart");
      double[] round = apart(Simulations.create(heldSideOn()), helm, right);
      assertTrue(
          round[1] > Math.toRadians(150),
          who + " turning right in place turned " + Math.toDegrees(round[1]) + " degrees");
    }
  }

  @Test
  @Krav("FX_R03.13")
  void aCarrierPressedAgainstTheEdgeByTheOtherStaysInTheFieldWhateverItsHelmDoes()
      throws IOException {
    // Västra along the north edge, 0.01 e from it, and Östra along its south side, the other way,
    // 0.01 e from it, their starboard turrets each against the other's hull. Straight away from
    // Östra is across the edge: turning either way, with throttle or without, Västra's helm keeps
    // it in the field and out of Östra's parts. Drawing apart without asking whether the step fits
    // took it 0.67 e past the edge. It stays held there while Östra's helm keeps Östra where it
    // is (gate review W9b, round 3, R3-N2).
    for (PlayerInput control :
        List.of(
            new PlayerInput(1f, 1f, 0, Float.NaN),
            new PlayerInput(-1f, 0f, 0, Float.NaN),
            new PlayerInput(0f, 1f, 0, (float) Math.PI))) {
      apart(Simulations.create(carriers(3000, 3907.99, 0, 3000, 3747.0463, 180)), 0, control);
    }
  }

  @Test
  @Krav("FX_R03.13")
  void aCarrierWedgedAgainstThePlanetGetsAwayByItsHelmAlone() throws IOException {
    // Östra where the gate's fourth round found it wedged: its centre 300.23 e from the centre of
    // Moderskeppen's planet, heading 197.3 degrees, its hangar and its fore starboard turret each
    // 0.01 e from the planet, inside the planet's room to turn round; Västra far off at its
    // start, idle. Each move along its nose or tail and each turn drove one of the two parts into
    // the planet, and nothing stepped it straight away from a body: every control of Östra's helm
    // moved it 0.06 e and turned it not at all (levels review R4-B1). Now each control draws it
    // apart from the planet and gets it away, over 50 e, turning it over 60 degrees in 30 s (it
    // went 98-483 e and turned 89.6-180 degrees); it never lies in the planet or Västra.
    double[] at = wedgedAgainstThePlanet(197.3, 0.01);
    double middle = Math.atan2(2000 - at[1], 3000 - at[0]);
    double home = Math.atan2(2000 - at[1], 4400 - at[0]);
    for (PlayerInput control :
        List.of(
            new PlayerInput(0f, 1f, 0, (float) middle),
            new PlayerInput(1f, 1f, 0, Float.NaN),
            new PlayerInput(-1f, 1f, 0, Float.NaN),
            new PlayerInput(1f, 0f, 0, Float.NaN),
            new PlayerInput(-1f, 0f, 0, Float.NaN),
            new PlayerInput(0f, 1f, 0, (float) home),
            new PlayerInput(0f, 1f, 0, 0f))) {
      double[] away =
          apart(Simulations.create(carriers(1600, 2000, 0, at[0], at[1], 197.3)), 1, control);
      String moved =
          control + " moved it " + away[0] + " e and turned it " + Math.toDegrees(away[1]) + " deg";
      assertTrue(away[0] > 50 && away[1] > Math.toRadians(60), moved);
    }
  }

  @Test
  @Krav("FX_R03.13")
  void aCarrierPressedAgainstThePlanetByTheOtherGetsAwayByItsHelmAloneOnceTheOtherIsIdle()
      throws IOException {
    // Östra 420 e east of Moderskeppen's planet, heading south, its starboard side toward it;
    // Västra 260 e farther east, pointing at Östra's centre at full throttle, pressing it, while
    // Östra's helm steers 45 degrees in from along the planet, for 40 s. With Västra within its
    // room to turn round, Östra keeps no room from the planet and comes in against it, 357.7 e from
    // its centre, Västra against its other side. Then Västra's helm goes idle. Before the gate's
    // fourth round each of the four turns of Östra's helm, with throttle or without, then moved it
    // 0.0 e in 30 s (levels review R4-B1: pressed together, the two carriers take one inside the
    // planet's room, where it wedges). Now each takes it over 40 e and turns it over 45 degrees
    // (46-369 e, 54-180 degrees).
    for (PlayerInput control :
        List.of(
            new PlayerInput(1f, 1f, 0, Float.NaN),
            new PlayerInput(-1f, 1f, 0, Float.NaN),
            new PlayerInput(1f, 0f, 0, Float.NaN),
            new PlayerInput(-1f, 0f, 0, Float.NaN))) {
      Simulation sim = Simulations.create(carriers(3680, 2000, 180, 3420, 2000, -90));
      for (int t = 0; t < 120 * 40; t++) {
        MotherShipState west = sim.view().motherShips().get(0);
        MotherShipState east = sim.view().motherShips().get(1);
        double toPlanet = Math.atan2(2000 - east.y(), 3000 - east.x());
        List<PlayerInput> in =
            new ArrayList<>(
                List.of(
                    new PlayerInput(
                        0f, 1f, 0, (float) Math.atan2(east.y() - west.y(), east.x() - west.x())),
                    new PlayerInput(0f, 1f, 0, (float) (toPlanet + Math.toRadians(45))),
                    PlayerInput.NONE,
                    PlayerInput.NONE));
        while (in.size() < sim.view().shipCount()) {
          in.add(PlayerInput.NONE);
        }
        sim.step(new TickInput(sim.tick(), in, List.of()), e -> {});
        assertTrue(nearest(sim) >= -1e-9, "pressed, they overlap at tick " + t);
        assertTrue(toThePlanet(sim.view().motherShips().get(1)) >= -1e-9, "in the planet: " + t);
      }
      MotherShipState pressed = sim.view().motherShips().get(1);
      double[] away = apart(sim, 1, control);
      String moved =
          control
              + " moved it "
              + away[0]
              + " e and turned it "
              + Math.toDegrees(away[1])
              + " deg from "
              + Math.hypot(pressed.x() - 3000, pressed.y() - 2000)
              + " e from the planet's centre";
      assertTrue(away[0] > 40 && away[1] > Math.toRadians(45), moved);
    }
  }

  @Test
  @Krav("FX_R03.13")
  void aCarrierWedgedInACornerOrAgainstAPathOrAnAnchoredObjectGetsAwayByItsHelmAlone()
      throws IOException {
    // The game's carrier where it has no room to turn round, wedged by two parts, each 0.01 e from
    // what holds it: across a corner of the field, heading 135 degrees, its foremost starboard hull
    // section on the north edge and its aftmost on the east edge; across the same corner made by
    // two walls; and against the path of a moon circling a still point, or an anchored object, as
    // R4-B1's Östra against the planet. A field whose edge is a wall has walls round it, so the
    // corner is tried in a soft-edged field, where only the field's bounds hold the carrier. Every
    // move along its nose or tail and every turn drives a part into what holds it: each turn of its
    // helm moved it 0.01-0.06 e and turned it not at all (levels review of the W9b gate, R4-B1).
    // Each turn, with throttle or without, now draws it apart and gets it away, over 40 e, and
    // turns it over 120 degrees in 30 s (51-398 e, 144-180 degrees), never into what holds it.
    double[] corner = intoTheCorner(135, 6000, 4000, 0.01);
    double[] round = wedgedAgainstThePlanet(197.3, 0.01);
    java.util.function.ToDoubleFunction<MotherShipState.Part> inCorner =
        p -> Math.min(6000 - p.x(), 4000 - p.y()) - p.radius();
    java.util.function.ToDoubleFunction<MotherShipState.Part> outOfTheRound =
        p -> Math.hypot(p.x() - 3000, p.y() - 2000) - 220 - p.radius();
    List<String> holders =
        List.of("a soft field's corner", "two walls", "a moon's path", "an anchored object");
    for (int h = 0; h < holders.size(); h++) {
      for (PlayerInput control :
          List.of(
              new PlayerInput(1f, 1f, 0, Float.NaN),
              new PlayerInput(-1f, 1f, 0, Float.NaN),
              new PlayerInput(1f, 0f, 0, Float.NaN),
              new PlayerInput(-1f, 0f, 0, Float.NaN))) {
        MatchSetup setup =
            switch (h) {
              case 0 ->
                  shippedCarrierAt(
                      TestWorlds.level(6000, 4000).edge(LevelDef.EDGE_SOFT),
                      corner[0],
                      corner[1],
                      135);
              case 1 ->
                  shippedCarrierAt(
                      TestWorlds.level(8000, 6000)
                          .box("öster", 6000, 0, 8000, 6000)
                          .box("norr", 0, 4000, 6000, 6000),
                      corner[0],
                      corner[1],
                      135);
              case 2 ->
                  shippedCarrierAt(
                      TestWorlds.level(6000, 4000)
                          .orbiting("måne", 100, 0, 300, 3000, 2000, 120, 60, 0),
                      round[0],
                      round[1],
                      197.3);
              default ->
                  shippedCarrierAt(
                      TestWorlds.level(6000, 4000)
                          .free(
                              new FreeBodyDef(
                                  "klippa", 3000, 2000, 0, 0, 220, 1000, 0, List.of(), true,
                                  false)),
                      round[0],
                      round[1],
                      197.3);
            };
        double[] away = freed(Simulations.create(setup), control, h < 2 ? inCorner : outOfTheRound);
        String moved =
            holders.get(h)
                + ", "
                + control
                + " moved it "
                + away[0]
                + " e and turned it "
                + Math.toDegrees(away[1])
                + " deg";
        assertTrue(away[0] > 40 && away[1] > Math.toRadians(120), moved);
      }
    }
  }

  /**
   * Where the game's carrier stands, with a heading in degrees, across the north-east corner of a
   * field of a width and a height, its standing parts that reach farthest east and north each a gap
   * from the edge.
   */
  private static double[] intoTheCorner(double heading, double width, double height, double gap)
      throws IOException {
    double h = Math.toRadians(heading);
    double east = Double.NEGATIVE_INFINITY;
    double north = Double.NEGATIVE_INFINITY;
    for (PartDef p : shipped("enemy-carrier").mother().parts()) {
      east = Math.max(east, Math.cos(h) * p.x() - Math.sin(h) * p.y() + p.radius());
      north = Math.max(north, Math.sin(h) * p.x() + Math.cos(h) * p.y() + p.radius());
    }
    return new double[] {width - east - gap, height - north - gap};
  }

  /**
   * Steers the one crewed mother ship of a match with a control for 30 s, and checks each step that
   * every standing part keeps a gap of at least none from what holds it, and that its speed grows
   * by no more than its class's acceleration allows in a step and passes not its top speed. Returns
   * how far its centre got from where it stood, at the farthest, and how far it turned.
   */
  private static double[] freed(
      Simulation sim,
      PlayerInput control,
      java.util.function.ToDoubleFunction<MotherShipState.Part> gap)
      throws IOException {
    ShipDef carrier = shipped("enemy-carrier");
    double most = carrier.engineForce() / carrier.mass() / 120;
    double top = carrier.mother().maxSpeed();
    MotherShipState start = ship(sim);
    double farthest = 0;
    double turned = 0;
    for (int t = 0; t < 120 * 30; t++) {
      MotherShipState was = ship(sim);
      stepAll(sim, control);
      MotherShipState now = ship(sim);
      for (MotherShipState.Part p : now.parts()) {
        assertTrue(
            p.destroyed() || gap.applyAsDouble(p) >= -1e-9,
            p.id() + " lay " + -gap.applyAsDouble(p) + " e in what holds it at tick " + t);
      }
      double speed = Math.hypot(now.velocityX(), now.velocityY());
      double grew = speed - Math.hypot(was.velocityX(), was.velocityY());
      assertTrue(grew <= most + 1e-9, "its speed grew by " + grew + " e/s at tick " + t);
      assertTrue(speed <= top + 1e-9, "it went " + speed + " e/s at tick " + t);
      farthest = Math.max(farthest, Math.hypot(now.x() - start.x(), now.y() - start.y()));
      turned =
          Math.max(
              turned, Math.abs(Math.IEEEremainder(now.heading() - start.heading(), 2 * Math.PI)));
    }
    return new double[] {farthest, turned};
  }

  /**
   * Moderskeppen's two carriers crewed, placed side on 0.015 e apart at their nearest parts, where
   * the gate's third round found them held.
   */
  private static MatchSetup heldSideOn() throws IOException {
    return carriers(2107.1, 2604.9, 45.9, 2060.17, 2832.34, -110.7);
  }

  /**
   * Moderskeppen's field and planet, its two carriers crewed, Västra's helm in seat 1 and Östra's
   * in seat 2, Västra and Östra placed each at a place with a heading in degrees.
   */
  private static MatchSetup carriers(
      double westX, double westY, double west, double eastX, double eastY, double east)
      throws IOException {
    LevelDef level =
        TestWorlds.level(6000, 4000)
            .body("mitten", 3000, 2000, 220, 60, 1100)
            .spawn(500, 1500, 0)
            .spawn(5500, 2500, 180)
            .spawn(500, 2500, 0)
            .spawn(5500, 1500, 180)
            .motherShip(
                new MotherShipDef("Västra", "enemy-carrier", westX, westY, west, 0, "guard", ""))
            .motherShip(
                new MotherShipDef("Östra", "enemy-carrier", eastX, eastY, east, 1, "guard", ""))
            .build();
    return new MatchSetup(
            level,
            TestWorlds.tuning(),
            TestWorlds.modern(),
            List.of(TestWorlds.cannon(), shippedWeapon("spreader")),
            List.of(pilot(0), pilot(1), pilot(0), pilot(1)),
            0L,
            MatchSetup.DUEL,
            List.of(shipped("enemy-carrier"), shipped("enemy-drone")))
        .withCrews(List.of(new Crew(0, 0, 2), new Crew(1, 1, 3)));
  }

  /**
   * Steers one of the two carriers with a control for 30 s, the other's helm idle, and checks each
   * step that every standing part of either lies in the field, out of the planet (gate round 4,
   * R4-B1) and none in one of the other's, and that neither carrier's speed grows by more than its
   * class's acceleration allows in a step nor passes its top speed (flight lab, gate round 4,
   * R4-N3). Returns how far the steered one's centre got from where it stood, at the farthest, how
   * far it turned, and how far apart their nearest parts are at the end.
   */
  private static double[] apart(Simulation sim, int helm, PlayerInput control) throws IOException {
    ShipDef carrier = shipped("enemy-carrier");
    double most = carrier.engineForce() / carrier.mass() / 120;
    double top = carrier.mother().maxSpeed();
    MotherShipState start = sim.view().motherShips().get(helm);
    double farthest = 0;
    double turned = 0;
    for (int t = 0; t < 120 * 30; t++) {
      List<MotherShipState> before = sim.view().motherShips();
      List<PlayerInput> in =
          new ArrayList<>(List.of(PlayerInput.NONE, PlayerInput.NONE, PlayerInput.NONE));
      in.add(helm, control);
      while (in.size() < sim.view().shipCount()) {
        in.add(PlayerInput.NONE);
      }
      sim.step(new TickInput(sim.tick(), in, List.of()), e -> {});
      assertTrue(
          nearest(sim) >= -1e-9, "their parts overlap by " + -nearest(sim) + " e at tick " + t);
      for (int k = 0; k < 2; k++) {
        MotherShipState m = sim.view().motherShips().get(k);
        assertTrue(inTheField(m), m.id() + " left the field at tick " + t);
        assertTrue(
            toThePlanet(m) >= -1e-9,
            m.id() + " lay " + -toThePlanet(m) + " e in the planet at tick " + t);
        MotherShipState was = before.get(k);
        double speed = Math.hypot(m.velocityX(), m.velocityY());
        double grew = speed - Math.hypot(was.velocityX(), was.velocityY());
        assertTrue(
            grew <= most + 1e-9,
            m.id() + "'s speed grew by " + grew + " e/s at tick " + t + ", at most " + most);
        assertTrue(speed <= top + 1e-9, m.id() + " went " + speed + " e/s at tick " + t);
      }
      MotherShipState now = sim.view().motherShips().get(helm);
      farthest = Math.max(farthest, Math.hypot(now.x() - start.x(), now.y() - start.y()));
      turned =
          Math.max(
              turned, Math.abs(Math.IEEEremainder(now.heading() - start.heading(), 2 * Math.PI)));
    }
    return new double[] {farthest, turned, nearest(sim)};
  }

  /**
   * Where the game's carrier stands, with a heading in degrees, when its hangar and its fore
   * starboard turret each lie a gap from Moderskeppen's planet, its centre outside the planet.
   */
  private static double[] wedgedAgainstThePlanet(double heading, double gap) {
    double h = Math.toRadians(heading);
    double cos = Math.cos(h);
    double sin = Math.sin(h);
    // The two parts' centres from the carrier's: the hangar (-40, -66) and the turret (75, -82).
    double ax = 3000 - (cos * -40 - sin * -66);
    double ay = 2000 - (sin * -40 + cos * -66);
    double ra = 220 + 18 + gap;
    double bx = 3000 - (cos * 75 - sin * -82);
    double by = 2000 - (sin * 75 + cos * -82);
    double rb = 220 + 10 + gap;
    double dx = bx - ax;
    double dy = by - ay;
    double d = Math.hypot(dx, dy);
    double along = (ra * ra - rb * rb + d * d) / (2 * d);
    double across = Math.sqrt(ra * ra - along * along);
    // Of the two places, the one where the carrier lies outside the planet: the far one.
    double mx = ax + along * dx / d;
    double my = ay + along * dy / d;
    double x1 = mx - across * dy / d;
    double y1 = my + across * dx / d;
    double x2 = mx + across * dy / d;
    double y2 = my - across * dx / d;
    return Math.hypot(x1 - 3000, y1 - 2000) > Math.hypot(x2 - 3000, y2 - 2000)
        ? new double[] {x1, y1}
        : new double[] {x2, y2};
  }

  /** How far a mother ship's nearest standing part lies from Moderskeppen's planet, in e. */
  private static double toThePlanet(MotherShipState m) {
    double least = Double.POSITIVE_INFINITY;
    for (MotherShipState.Part p : m.parts()) {
      if (!p.destroyed()) {
        least = Math.min(least, Math.hypot(p.x() - 3000, p.y() - 2000) - 220 - p.radius());
      }
    }
    return least;
  }

  /** Whether every standing part of a mother ship lies in Moderskeppen's field. */
  private static boolean inTheField(MotherShipState m) {
    return m.parts().stream()
        .allMatch(
            p ->
                p.destroyed()
                    || (p.x() - p.radius() >= -1e-9
                        && p.y() - p.radius() >= -1e-9
                        && p.x() + p.radius() <= 6000 + 1e-9
                        && p.y() + p.radius() <= 4000 + 1e-9));
  }

  /** How far apart the nearest standing parts of the match's two mother ships are, in e. */
  private static double nearest(Simulation sim) {
    double least = Double.POSITIVE_INFINITY;
    for (MotherShipState.Part a : sim.view().motherShips().get(0).parts()) {
      for (MotherShipState.Part b : sim.view().motherShips().get(1).parts()) {
        if (!a.destroyed() && !b.destroyed()) {
          double gap = Math.hypot(a.x() - b.x(), a.y() - b.y()) - a.radius() - b.radius();
          least = Math.min(least, gap);
        }
      }
    }
    return least;
  }

  /**
   * Strid on the crewed level under "Bara laser", one hit destroying a ship, and with the shield in
   * directions or not: the cannon and the laser in the match.
   */
  private static MatchSetup laserOnly(boolean shielded, boolean shieldsInDirections) {
    MatchSetup base = battle(List.of(new Crew(0, 0, 1)), shielded);
    RuleSet m = base.rules();
    RuleSet rules =
        new RuleSet(
            m.formatVersion(),
            "bara-laser",
            "Bara laser",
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
            "laser",
            true,
            shieldsInDirections);
    return new MatchSetup(
            base.level(),
            base.tuning(),
            rules,
            List.of(TestWorlds.cannon(), TestWorlds.laser()),
            base.pilots(),
            0L,
            MatchSetup.BATTLE,
            base.ships(),
            null,
            net.force2dev.fysix2.format.api.MissionDef.MEDIUM,
            0)
        .withCrews(base.crews());
  }

  /** Player 3 fires its laser up at the mother ship once; the events of the steps until it did. */
  private static List<SimEvent> laserOnce(Simulation sim) {
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 120 * 3; t++) {
      List<SimEvent> now = new ArrayList<>();
      sim.step(
          new TickInput(sim.tick(), List.of(PlayerInput.NONE, PlayerInput.NONE, FIRE), List.of()),
          now::add);
      events.addAll(now);
      if (now.stream().anyMatch(e -> e instanceof SimEvent.Fired f && f.slot() == 2)) {
        return events;
      }
    }
    throw new AssertionError("player 3 never fired: " + events);
  }

  @Test
  @Krav("FX_R03.13")
  void underTheRuleSetsAMotherShipKeepsItsTurretsWeaponsItsPartsHullsAndItsOneShield() {
    // The builder's choice (docs/adr/0117, addendum of the W9b gate): a mother ship is the
    // level's. Under "Bara laser" its turrets keep their own weapons, one hit does not destroy its
    // parts, and its shield is one shield whatever the rules give the ships.
    Simulation sim = Simulations.create(laserOnly(false, false));
    List<SimEvent> fired = laserOnce(sim);
    assertTrue(
        fired.stream()
            .anyMatch(
                e ->
                    e instanceof SimEvent.Fired f && f.slot() == 2 && f.weaponId().equals("laser")),
        "player 3 fires the laser: " + fired);
    MotherShipState.Part hit = part(sim, "styrbord");
    assertEquals(
        60 - TestWorlds.laser().damage(), hit.hull(), 1e-9, "the laser hurts the part it hits");
    assertFalse(hit.destroyed(), "one hit does not destroy a mother ship's part");
    assertTrue(ship(sim).parts().stream().noneMatch(MotherShipState.Part::destroyed));
    assertFalse(ship(sim).destroyed());
    // The gunner fires down at player 3: the starboard turret fires its own cannon, not the
    // laser, and one hit of it destroys player 3's ship, as one hit destroys any ship.
    PlayerInput down = new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, (float) (-Math.PI / 2));
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 120 * 3 && !sim.view().status(2).destroyed(); t++) {
      sim.step(
          new TickInput(sim.tick(), List.of(PlayerInput.NONE, down, PlayerInput.NONE), List.of()),
          events::add);
    }
    assertTrue(
        events.stream()
            .anyMatch(
                e ->
                    e instanceof SimEvent.TurretFired f
                        && f.turret().equals("moder.styrbord")
                        && f.weaponId().equals("cannon")),
        "the turret fires its own weapon: " + events);
    assertTrue(
        events.stream()
            .noneMatch(e -> e instanceof SimEvent.TurretFired f && f.weaponId().equals("laser")));
    assertTrue(sim.view().status(2).destroyed(), "it destroyed player 3's ship");
    assertTrue(
        events.stream().filter(e -> e instanceof SimEvent.Damaged d && d.slot() == 2).count() <= 1,
        "by one hit of a cannon that hurts by 10: " + events);
    // With the shield in directions as well, the mother ship's one shield takes the laser whole.
    Simulation shielded = Simulations.create(laserOnly(true, true));
    double full = ship(shielded).shield();
    laserOnce(shielded);
    assertEquals(full - TestWorlds.laser().damage(), ship(shielded).shield(), 1e-9);
    assertEquals(60, part(shielded, "styrbord").hull(), 1e-9, "the shield took it");
  }

  @Test
  @Krav("FX_R03.13")
  void aGunnersTurretFiresNoMoreShotsAtOnceThanItsWeaponAllows() {
    Simulation sim = Simulations.create(crewed(new Crew(0, 0, 1)));
    PlayerInput up = new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, (float) (Math.PI / 2));
    int most = 0;
    for (int t = 0; t < 120 * 4; t++) {
      step(sim, PlayerInput.NONE, up);
      int live = 0;
      for (int k = 0; k < sim.view().shotCount(); k++) {
        live += sim.view().shot(k).owner() == -1 ? 1 : 0;
      }
      most = Math.max(most, live);
    }
    // The port turret alone bears; at 6 a second and 3 s each, it would keep 18 in the air.
    assertEquals(TestWorlds.cannon().maxLive(), most);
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
    // The posts are in the sum by themselves: the same two players at the posts the other way
    // round, holding nothing, leave the world the same and the sum not.
    Simulation one = Simulations.create(crewed(new Crew(0, 0, 1)));
    Simulation swapped = Simulations.create(crewed(new Crew(0, 1, 0)));
    for (int t = 0; t < 120; t++) {
      step(one, PlayerInput.NONE, PlayerInput.NONE);
      step(swapped, PlayerInput.NONE, PlayerInput.NONE);
    }
    assertEquals(ship(one).heading(), ship(swapped).heading());
    assertEquals(ship(one).aim(), ship(swapped).aim());
    assertFalse(one.stateHash() == swapped.stateHash(), "the posts are summed");
  }

  @Test
  @Krav("FX_R03.13")
  void theGunnersAimIsInTheSumByItself() {
    // Both turrets shot off, the gunner's aim moves nothing: turned left in one run and right in
    // the other, the world is the same and the sums are not.
    List<Simulation> runs = new ArrayList<>();
    for (int run = 0; run < 2; run++) {
      Simulation sim = Simulations.create(crewed(new Crew(0, 0, 1), false));
      for (String turret : List.of("babord", "styrbord")) {
        for (int k = 0; k < 40 && !part(sim, turret).destroyed(); k++) {
          MotherShipState.Part at = part(sim, turret);
          double out = at.y() > ship(sim).y() ? 25 : -25;
          sim.step(
              new TickInput(
                  sim.tick(),
                  List.of(PlayerInput.NONE, PlayerInput.NONE, PlayerInput.NONE),
                  List.of(new Command.Explode(at.x(), at.y() + out, 4000, 200))),
              e -> {});
          for (int t = 0; t < 30; t++) {
            step(sim, PlayerInput.NONE, PlayerInput.NONE);
          }
        }
        assertTrue(part(sim, turret).destroyed(), turret + " shot off");
      }
      assertFalse(ship(sim).destroyed());
      PlayerInput turn = new PlayerInput(run == 0 ? -1f : 1f, 0f, 0, Float.NaN);
      for (int t = 0; t < 60; t++) {
        step(sim, PlayerInput.NONE, turn);
      }
      runs.add(sim);
    }
    MotherShipState a = ship(runs.get(0));
    MotherShipState b = ship(runs.get(1));
    assertEquals(a.parts(), b.parts());
    assertEquals(a.x(), b.x());
    assertEquals(a.heading(), b.heading());
    assertFalse(a.aim() == b.aim(), "the aims differ: " + a.aim() + ", " + b.aim());
    assertFalse(runs.get(0).stateHash() == runs.get(1).stateHash(), "the aim is summed");
  }

  @Test
  void aMatchWithoutCrewsSumsAsBeforeThem() {
    // A mother ship that hunts, without crews, and two ships flown by a fixed script: the sum is
    // the one the parent of part F gave, so a match without crews adds nothing of theirs to it.
    LevelDef level =
        TestWorlds.level(8000, 8000)
            .spawn(1000, 1000, 0)
            .spawn(1200, 1000, 0)
            .spawn(3000, 2700, 90)
            .motherShip(new MotherShipDef("moder", "carrier", 3000, 3000, 0, 1, "hunt", ""))
            .build();
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                TestWorlds.tuning(),
                TestWorlds.modern(),
                List.of(TestWorlds.cannon()),
                List.of(pilot(1), pilot(1), pilot(0)),
                0L,
                MatchSetup.DUEL,
                List.of(carrier())));
    for (int t = 0; t < 1200; t++) {
      float turn = (float) StrictMath.sin(t / 40.0);
      PlayerInput a =
          new PlayerInput(
              turn, t % 90 < 50 ? 1f : 0f, t % 20 < 10 ? PlayerInput.BUTTON_FIRE : 0, Float.NaN);
      sim.step(new TickInput(sim.tick(), List.of(a, PlayerInput.NONE, a), List.of()), e -> {});
    }
    assertEquals(0x3f354362c124d271L, sim.stateHash());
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
        List.of(
            "crews[0]: one player at both the helm and the guns",
            "crews[0]: the player 2 is not on the mother ship's team 1"),
        Simulations.check(crewed(new Crew(0, 2, 2))),
        "a player at both posts is judged once");
    assertEquals(
        List.of("crews[0]: the player 2 is not on the mother ship's team 1"),
        Simulations.check(crewed(new Crew(0, 0, 2))));
    MatchSetup twice =
        crewed(null).withCrews(List.of(new Crew(0, 0, Crew.NONE), new Crew(0, 1, Crew.NONE)));
    assertEquals(List.of("crews[1]: the mother ship 0 has another crew"), Simulations.check(twice));
    // A second mother ship of the same team, far off: one player cannot be aboard both.
    MatchSetup base = crewed(null);
    LevelDef two =
        TestWorlds.level(8000, 8000)
            .spawn(1000, 1000, 0)
            .spawn(1200, 1000, 0)
            .spawn(3000, 2700, 90)
            .motherShip(new MotherShipDef("moder", "carrier", 3000, 3000, 0, 1, "guard", ""))
            .motherShip(new MotherShipDef("syster", "carrier", 6000, 6000, 0, 1, "guard", ""))
            .build();
    MatchSetup both =
        new MatchSetup(
                two,
                base.tuning(),
                base.rules(),
                base.weapons(),
                base.pilots(),
                0L,
                MatchSetup.DUEL,
                base.ships())
            .withCrews(List.of(new Crew(0, 0, Crew.NONE), new Crew(1, Crew.NONE, 0)));
    assertEquals(
        List.of("crews[1]: the player 0 is aboard another mother ship"), Simulations.check(both));
  }
}
