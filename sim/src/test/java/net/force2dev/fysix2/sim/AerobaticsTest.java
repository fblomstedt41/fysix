package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Aerobatics the simulation recognises, for the game to give points for (FX_R13.05): a sling, a
 * near pass, a whole lap round a body, a hit with a shot gravity has bent, and a landing on a body
 * that moves.
 */
class AerobaticsTest {

  private static final PlayerInput UP = TestWorlds.thrust();
  private static final PlayerInput FIRE =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);

  private static List<SimEvent.Aerobatics> stunts(List<SimEvent> events) {
    List<SimEvent.Aerobatics> found = new ArrayList<>();
    for (SimEvent event : events) {
      if (event instanceof SimEvent.Aerobatics stunt) {
        found.add(stunt);
      }
    }
    return found;
  }

  private static long count(List<SimEvent> events, SimEvent.Stunt stunt) {
    return stunts(events).stream().filter(s -> s.stunt() == stunt).count();
  }

  /**
   * A planet of radius 100 at (1000, 1000), with almost no pull, and a ship that flies straight up
   * past its left side from (x, 600).
   */
  private static Simulation pastAPlanet(double x) {
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .body("planet", 1000, 1000, 100, 1, 1000)
            .spawn(x, 600, 90)
            .build();
    return Simulations.create(level, TestWorlds.tuning(), 1);
  }

  @Test
  @Krav("FX_R13.05")
  void aSlingAndANearPassAreRecognisedWhenTheShipLeavesTheNearZoneUntouched() {
    // Its hull passes 20 e from the surface, its centre 26 e: a quarter of a radius is 25 e, so the
    // pass is near, measured from the hull; and it goes more than a quarter of a turn round the
    // planet within three radii: a sling.
    Simulation close = pastAPlanet(1000 - 100 - 6 - 20);
    List<SimEvent> events = new ArrayList<>(TestWorlds.run(close, 120, UP));
    events.addAll(TestWorlds.coast(close, 60));
    assertEquals(List.of(), stunts(events), "still in the near zone, nothing yet");
    events.addAll(TestWorlds.coast(close, 400));
    assertEquals(1, count(events, SimEvent.Stunt.SLING), events.toString());
    assertEquals(1, count(events, SimEvent.Stunt.NEAR_PASS));
    SimEvent.Aerobatics sling = stunts(events).get(0);
    assertEquals(0, sling.slot());
    assertEquals("planet", sling.body());
    // 60 e from the surface the pass is not near, though still a sling.
    Simulation wide = pastAPlanet(1000 - 100 - 6 - 60);
    List<SimEvent> far = new ArrayList<>(TestWorlds.run(wide, 120, UP));
    far.addAll(TestWorlds.coast(wide, 460));
    assertEquals(1, count(far, SimEvent.Stunt.SLING));
    assertEquals(0, count(far, SimEvent.Stunt.NEAR_PASS));
    // Through the planet's edge: touched, and neither.
    Simulation grazing = pastAPlanet(1000 - 100);
    List<SimEvent> touched = new ArrayList<>(TestWorlds.run(grazing, 120, UP));
    touched.addAll(TestWorlds.coast(grazing, 460));
    assertEquals(List.of(), stunts(touched));
  }

  @Test
  @Krav("FX_R13.05")
  void aWholeLapRoundABodyIsRecognisedOnceForEachLap() {
    // A moon circles the ship's start point every two seconds, so the ship goes round the moon.
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .orbiting("moon", 10, 0.5, 2000, 2000, 2000, 400, 2, 0)
            .spawn(2000, 2000, 90)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    List<SimEvent> events = new ArrayList<>(TestWorlds.coast(sim, 230));
    assertEquals(0, count(events, SimEvent.Stunt.LAP), "not yet round");
    events.addAll(TestWorlds.coast(sim, 30));
    assertEquals(1, count(events, SimEvent.Stunt.LAP));
    events.addAll(TestWorlds.coast(sim, 240));
    assertEquals(2, count(events, SimEvent.Stunt.LAP));
    assertEquals("moon", stunts(events).get(0).body());
  }

  @Test
  @Krav("FX_R13.05")
  void aPassThroughTheNearZoneOfLessThanAQuarterTurnIsNoSling() {
    // Straight past the planet 260 e from its centre: within the near zone of three radii, 300 e,
    // it goes 60 degrees round the planet. A quarter of a turn is 90.
    Simulation sim = pastAPlanet(1000 - 260);
    List<SimEvent> events = new ArrayList<>();
    double nearest = Double.MAX_VALUE;
    for (int t = 0; t < 580; t++) {
      events.addAll(TestWorlds.run(sim, 1, t < 120 ? UP : PlayerInput.NONE));
      nearest =
          Math.min(
              nearest, Math.hypot(sim.view().ship(0).x() - 1000, sim.view().ship(0).y() - 1000));
    }
    assertTrue(nearest > 255 && nearest < 265, "through the near zone's edge: " + nearest);
    assertTrue(sim.view().ship(0).y() > 1300, "and out of it again: " + sim.view().ship(0).y());
    assertEquals(List.of(), stunts(events));
  }

  @Test
  @Krav("FX_R13.05")
  void goingRoundABodyOutsideItsRangeIsNoLap() {
    // The moon of the lap's test, circling the ship's start point 400 e out, with a range of 300 e:
    // the ship goes round it twice and is never within its range.
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .orbiting("moon", 10, 0.5, 300, 2000, 2000, 400, 2, 0)
            .spawn(2000, 2000, 90)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    List<SimEvent> events = new ArrayList<>(TestWorlds.coast(sim, 500));
    double away =
        Math.hypot(
            sim.view().ship(0).x() - sim.view().body(0).x(),
            sim.view().ship(0).y() - sim.view().body(0).y());
    assertTrue(away > 390 && away < 410, "the ship stayed 400 e from the moon: " + away);
    assertEquals(0, count(events, SimEvent.Stunt.LAP), events.toString());
  }

  @Test
  @Krav("FX_R13.05")
  void goingRoundAPlanetLandedOnItsMoonIsNoLap() {
    // The moon of chapter 21 circles a planet in 84 s, the ship landed on it: once round the
    // planet,
    // but not flown.
    double period = 2 * Math.PI * 1600 / 120;
    LevelDef level =
        TestWorlds.level(12_000, 12_000)
            .orbiting("moon", 150, 200, 900, 6000, 6000, 1600, period, 0)
            .body("planet", 6000, 6000, 300, 1, 3000)
            .spawn(7600 + 156, 6000, 0)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    List<SimEvent> events = noseOut(sim, 120 * 25);
    assertTrue(sim.view().ship(0).landed(), "landed on the moon");
    events.addAll(TestWorlds.coast(sim, (int) (120 * period)));
    assertTrue(sim.view().ship(0).landed(), "still landed");
    assertEquals(0, count(events, SimEvent.Stunt.LAP), events.toString());
  }

  /**
   * Two fighters 300 e apart, the first pointing east, in a pull down that ships feel a tenth of
   * and shots in full: the second lies as much lower as the shot falls more in its half second.
   */
  private static Simulation sideBySide(double pull) {
    double drop = 0.5 * pull * 0.9 * 0.25;
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .uniformGravity(0, -pull)
            .spawn(10_000, 50_000, 0)
            .spawn(10_300, 50_000 - drop, 180)
            .build();
    List<Pilot> pilots =
        List.of(new Pilot(TestWorlds.fighter(), 0, 3), new Pilot(TestWorlds.fighter(), 1, 3));
    return Simulations.create(
        new MatchSetup(
            level,
            TestWorlds.tuning().with("gravity.shipFactor", 0.1),
            TestWorlds.modern(),
            List.of(TestWorlds.cannon()),
            pilots,
            0L));
  }

  private static List<SimEvent> shoot(Simulation sim) {
    List<SimEvent> events =
        new ArrayList<>(TestWorlds.runAll(sim, 1, List.of(FIRE, PlayerInput.NONE)));
    for (int t = 0; t < 120; t++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(PlayerInput.NONE, PlayerInput.NONE)));
    }
    return events;
  }

  @Test
  @Krav("FX_R13.05")
  void aHitWithAShotThatGravityBentIsRecognisedForTheOneWhoFired() {
    // A pull of 1000 e/s² turns the shot 40° down by the time it reaches the other ship, which
    // falls as fast and is hit: more than the 30° that make it curved.
    List<SimEvent> bent = shoot(sideBySide(1000));
    assertTrue(
        bent.stream().anyMatch(e -> e instanceof SimEvent.Damaged d && d.slot() == 1), "a hit");
    assertEquals(1, count(bent, SimEvent.Stunt.CURVED_SHOT), bent.toString());
    SimEvent.Aerobatics curved =
        stunts(bent).stream()
            .filter(s -> s.stunt() == SimEvent.Stunt.CURVED_SHOT)
            .findFirst()
            .get();
    assertEquals(0, curved.slot(), "the one who fired");
    // A pull of 200 e/s² turns it 9°: a hit, but straight.
    List<SimEvent> straight = shoot(sideBySide(200));
    assertTrue(straight.stream().anyMatch(e -> e instanceof SimEvent.Damaged d && d.slot() == 1));
    assertEquals(0, count(straight, SimEvent.Stunt.CURVED_SHOT));
  }

  @Test
  @Krav("FX_R13.05")
  void aLandingOnABodyThatMovesIsRecognisedAndOnOneThatStandsStillNot() {
    // The moon of chapter 21 at 120 e/s, with the ship at rest on its outer side: friction carries
    // it along until it lands, measured against the moon (LandingTest).
    double period = 2 * Math.PI * 1600 / 120;
    LevelDef moving =
        TestWorlds.level(12_000, 12_000)
            .orbiting("moon", 150, 200, 900, 6000, 6000, 1600, period, 0)
            .spawn(7600 + 156, 6000, 0)
            .build();
    Simulation sim = Simulations.create(moving, TestWorlds.tuning(), 1);
    List<SimEvent> events = noseOut(sim, 120 * 25);
    assertTrue(events.stream().anyMatch(e -> e instanceof SimEvent.Landed), "it landed");
    assertEquals(1, count(events, SimEvent.Stunt.MOVING_LANDING), events.toString());
    assertEquals("moon", stunts(events).get(0).body());
    // The same moon standing still.
    LevelDef still =
        TestWorlds.level(12_000, 12_000)
            .body("moon", 7600, 6000, 150, 200, 900)
            .spawn(7600 + 156, 6000, 0)
            .build();
    Simulation resting = Simulations.create(still, TestWorlds.tuning(), 1);
    List<SimEvent> quiet = noseOut(resting, 120 * 5);
    assertTrue(quiet.stream().anyMatch(e -> e instanceof SimEvent.Landed), "it landed");
    assertEquals(0, count(quiet, SimEvent.Stunt.MOVING_LANDING));
  }

  @Test
  @Krav("FX_R13.05")
  void aShipHoppingOnAMovingBodyWithoutLeavingItHasLandedOnItOnce() {
    // The same moon and ship as above. Once landed, the pilot gives the engine a step whenever the
    // ship stands, so that it lifts a hair and lands again, over and over (flyglabb W7, B1).
    double period = 2 * Math.PI * 1600 / 120;
    LevelDef moving =
        TestWorlds.level(12_000, 12_000)
            .orbiting("moon", 150, 200, 900, 6000, 6000, 1600, period, 0)
            .spawn(7600 + 156, 6000, 0)
            .build();
    Simulation sim = Simulations.create(moving, TestWorlds.tuning(), 1);
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 120 * 60; t++) {
      double out =
          Math.atan2(
              sim.view().ship(0).y() - sim.view().body(0).y(),
              sim.view().ship(0).x() - sim.view().body(0).x());
      float engine = sim.view().ship(0).landed() ? 1f : 0f;
      events.addAll(TestWorlds.run(sim, 1, new PlayerInput(0f, engine, 0, (float) out)));
    }
    long landings = events.stream().filter(e -> e instanceof SimEvent.Landed).count();
    assertTrue(landings > 20, "it landed again and again: " + landings);
    assertEquals(1, count(events, SimEvent.Stunt.MOVING_LANDING), "and that is one landing");
  }

  // A small moon the engine beats: 20 e/s² at its surface of radius 100, against the fighter's
  // 200, going 10 e/s round an orbit of 1600 e. Its near zone is three radii, 300 e from its
  // middle.
  private static final double SLOW = 2 * Math.PI * 1600 / 10;
  private static final double NEAR = 3 * 100;

  private static TestWorlds.Builder withASmallMoon(String id, double phaseDegrees) {
    return TestWorlds.level(12_000, 12_000)
        .orbiting(id, 100, 20, 900, 6000, 6000, 1600, SLOW, phaseDegrees);
  }

  private static double from(Simulation sim, int body) {
    return Math.hypot(
        sim.view().ship(0).x() - sim.view().body(body).x(),
        sim.view().ship(0).y() - sim.view().body(body).y());
  }

  /** How fast the ship goes away from a body, measured against the body's own motion, in e/s. */
  private static double leaving(Simulation sim, int body) {
    ShipState ship = sim.view().ship(0);
    BodyState b = sim.view().body(body);
    double dx = ship.x() - b.x();
    double dy = ship.y() - b.y();
    return ((ship.velocityX() - b.velocityX()) * dx + (ship.velocityY() - b.velocityY()) * dy)
        / Math.hypot(dx, dy);
  }

  /** One step with the nose held out from a body, the engine on or off, and commands. */
  private static List<SimEvent> noseOutFrom(
      Simulation sim, int body, boolean engine, Command... commands) {
    double out =
        Math.atan2(
            sim.view().ship(0).y() - sim.view().body(body).y(),
            sim.view().ship(0).x() - sim.view().body(body).x());
    List<SimEvent> events = new ArrayList<>();
    sim.step(
        new TickInput(
            sim.tick(),
            List.of(new PlayerInput(0f, engine ? 1f : 0f, 0, (float) out)),
            List.of(commands)),
        events::add);
    return events;
  }

  /**
   * Comes down on a body until the ship stands landed, at most a minute: the nose out, the engine
   * holding the fall at 25 e/s and off for the last few e, so that it touches down softly.
   *
   * @return the events, and in {@code farthest[0]} how far from the body's middle the ship got
   */
  private static List<SimEvent> landOn(Simulation sim, int body, double[] farthest) {
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 120 * 60 && !sim.view().ship(0).landed(); t++) {
      boolean brake = leaving(sim, body) < -25 && from(sim, body) > 100 + 6 + 5;
      events.addAll(noseOutFrom(sim, body, brake));
      farthest[0] = Math.max(farthest[0], from(sim, body));
    }
    return events;
  }

  @Test
  @Krav("FX_R13.05")
  void aShipThatHasLeftAMovingBodysNearZoneAndLandsOnItAgainHasMadeTheStuntAgain() {
    LevelDef level = withASmallMoon("moon", 0).spawn(7600 + 106, 6000, 0).build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    List<SimEvent> events = new ArrayList<>(landOn(sim, 0, new double[1]));
    assertTrue(sim.view().ship(0).landed(), "landed on the moon");
    assertEquals(1, count(events, SimEvent.Stunt.MOVING_LANDING));
    // Up and out of the near zone, slowly enough for the moon to take the ship back.
    for (int t = 0; t < 120 * 60 && from(sim, 0) < NEAR + 20; t++) {
      events.addAll(noseOutFrom(sim, 0, leaving(sim, 0) < 12));
    }
    assertTrue(from(sim, 0) >= NEAR + 20, "out of the near zone: " + from(sim, 0));
    assertEquals(1, count(events, SimEvent.Stunt.MOVING_LANDING), "leaving is no landing");
    events.addAll(landOn(sim, 0, new double[1]));
    assertTrue(sim.view().ship(0).landed(), "landed on the moon again");
    assertEquals(2, count(events, SimEvent.Stunt.MOVING_LANDING), events.toString());
  }

  @Test
  @Krav("FX_R13.05")
  void aShipLostAndComeBackThatLandsOnTheMovingBodyAgainHasMadeTheStuntAgain() {
    // The ship's start point lies against the moon, which has gone 30 e on when the ship comes
    // back: it comes back inside the near zone and never leaves it.
    LevelDef level = withASmallMoon("moon", 0).spawn(7600 + 106, 6000, 0).build();
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                TestWorlds.tuning(),
                TestWorlds.modern(),
                List.of(TestWorlds.cannon()),
                List.of(new Pilot(TestWorlds.fighter(), 0, 3)),
                0L));
    List<SimEvent> events = new ArrayList<>(landOn(sim, 0, new double[1]));
    assertTrue(sim.view().ship(0).landed(), "landed on the moon");
    assertEquals(1, count(events, SimEvent.Stunt.MOVING_LANDING));
    // A blast 5 e beside the ship, far stronger than its shield and hull.
    ShipState ship = sim.view().ship(0);
    events.addAll(
        noseOutFrom(sim, 0, false, new Command.Explode(ship.x() + 5, ship.y(), 100_000, 400)));
    assertTrue(sim.view().status(0).destroyed(), "the ship is lost");
    for (int t = 0; t < 120 * 10 && sim.view().status(0).destroyed(); t++) {
      events.addAll(noseOutFrom(sim, 0, false));
    }
    assertTrue(!sim.view().status(0).destroyed(), "and has come back");
    double[] farthest = {from(sim, 0)};
    events.addAll(landOn(sim, 0, farthest));
    assertTrue(sim.view().ship(0).landed(), "landed on the moon again");
    assertTrue(farthest[0] < NEAR, "without having been out of the near zone: " + farthest[0]);
    assertEquals(2, count(events, SimEvent.Stunt.MOVING_LANDING), events.toString());
  }

  @Test
  @Krav("FX_R13.05")
  void aLandingOnOneMovingBodyIsNotALandingOnAnotherInItsNearZone() {
    // Two small moons side by side, going round the same point in the same time, the second 250 e
    // farther out: the gap between them is 50 e, and all of it lies in the near zone of both. The
    // ship starts against the first, on the side that faces the second.
    LevelDef level =
        withASmallMoon("first", 0)
            .orbiting("second", 100, 20, 900, 6000, 6000, 1600 + 250, SLOW, 0)
            .spawn(7600 + 106, 6000, 0)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    double[] farthest = new double[1];
    List<SimEvent> events = new ArrayList<>(landOn(sim, 0, farthest));
    assertTrue(sim.view().ship(0).landed(), "landed on the first moon");
    assertEquals(1, count(events, SimEvent.Stunt.MOVING_LANDING));
    assertEquals("first", stunts(events).get(0).body());
    // A push off toward the second moon, then the nose out from that one, and down on it.
    for (int t = 0; t < 120 && leaving(sim, 0) < 20; t++) {
      events.addAll(noseOutFrom(sim, 0, true));
    }
    for (int t = 0; t < 120 * 60 && !sim.view().ship(0).landed(); t++) {
      events.addAll(noseOutFrom(sim, 1, false));
      farthest[0] = Math.max(farthest[0], from(sim, 0));
    }
    assertTrue(sim.view().ship(0).landed(), "landed");
    assertTrue(from(sim, 1) < 100 + 6 + 1e-6, "on the second moon: " + from(sim, 1));
    assertTrue(farthest[0] < NEAR, "never out of the first moon's near zone: " + farthest[0]);
    assertEquals(2, count(events, SimEvent.Stunt.MOVING_LANDING), events.toString());
    assertEquals("second", stunts(events).get(1).body());
  }

  /** Coasts, the pilot keeping the nose pointing out from the moon, the first body. */
  private static List<SimEvent> noseOut(Simulation sim, int ticks) {
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < ticks; t++) {
      double out =
          Math.atan2(
              sim.view().ship(0).y() - sim.view().body(0).y(),
              sim.view().ship(0).x() - sim.view().body(0).x());
      events.addAll(TestWorlds.run(sim, 1, new PlayerInput(0f, 0f, 0, (float) out)));
    }
    return events;
  }
}
