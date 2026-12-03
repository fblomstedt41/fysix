package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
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
  void aShipHoppingOnAMovingBodyHasLandedOnItOnceUntilItHasLeftTheBody() {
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
