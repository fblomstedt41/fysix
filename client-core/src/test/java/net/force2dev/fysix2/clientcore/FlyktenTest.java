package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.force2dev.fysix2.clientcore.internal.ShippedMatches;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The shipped mission Flykten (docs/adr/0104, the idea table of chapter 9): out over the system's
 * edge before the world wave of the exploding star Novan comes there. The star stands between the
 * ship and the edge, and only a sling past its flank, where the engine gives more than in open
 * space, gets there in time.
 */
class FlyktenTest {

  static final String FILE = "missions/flykten.json";

  /** The mission's world wave, as its file sets it off: when, where and how hard. */
  private static MissionDef.Action blast(MissionDef mission) {
    for (MissionDef.Event event : mission.events()) {
      for (MissionDef.Action action : event.actions()) {
        if (action.type().equals(MissionDef.Action.EXPLODE)) {
          return action;
        }
      }
    }
    throw new AssertionError("Flykten sets off no wave");
  }

  private static double blastSeconds(MissionDef mission) {
    for (MissionDef.Event event : mission.events()) {
      if (event.actions().stream().anyMatch(a -> a.type().equals(MissionDef.Action.EXPLODE))) {
        assertEquals(MissionDef.Trigger.TIME, event.when().type(), "set off at a time");
        return event.when().value();
      }
    }
    throw new AssertionError("Flykten sets off no wave");
  }

  /** How a run ended, in a line. */
  private static String told(String name, MissionRun.Match match) {
    return String.format(
        Locale.ROOT,
        "%s: %s at %.2f s, damage %.0f, the ship %s at %.0f, %.0f",
        name,
        match.mission().won() ? "won" : "lost",
        match.mission().seconds(),
        match.mission().damage(),
        match.view().status(0).destroyed() ? "destroyed" : "whole",
        match.view().ship(0).x(),
        match.view().ship(0).y());
  }

  @Test
  @Krav({"FX_R09.16", "FX_R14.20"})
  void flyktenIsWonFromTheMenuByASlingPastTheStarBeforeItsWaveComes() {
    MissionRun.Result result = MissionRun.fromMenu(FILE, 60);
    assertTrue(result.won(), result.told());
    assertEquals("Flykten: uppdraget klart", result.title());
    assertEquals(GoalStatus.State.DONE, result.goal("ut"));
    // The scripted pilot's run: 3 stars (7.6 s, 7.1 units of fuel, no damage), well before the wave
    // the star sets off at 10 s comes to the edge.
    assertEquals(3, result.stars(), result.told());
    assertEquals(3, result.kept());
    assertTrue(result.seconds() < blastSeconds(MissionRun.mission(FILE)), result.told());
  }

  @Test
  @Krav({"FX_R09.16", "FX_R14.20"})
  void theStarsWaveReachesTheWholeLevelAndTheEdgeOfTheSystemLiesWhereItDestroysAShip() {
    MissionDef mission = MissionRun.mission(FILE);
    LevelDef level = MissionRun.level(FILE);
    TuningSet tuning = ShippedMatches.tuning(MissionRun.shipped());
    ShipDef fighter = ShippedMatches.fighter(MissionRun.shipped());
    BodyDef star = MissionScripts.body(level, "Novan");
    MissionDef.Action blast = blast(mission);
    assertEquals(MissionDef.Action.WORLD_WAVE, blast.option(), "a world wave");
    assertEquals(star.x(), blast.x());
    assertEquals(star.y(), blast.y(), "from the star's centre");
    // Played: the wave is told as it starts, with the whole level for its reach.
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    match.fly(flight -> flight.flyTo(1000, 8500, 600, 0), 40, () -> match.mission().over());
    List<SimEvent.Exploded> waves = match.told(SimEvent.Exploded.class);
    assertEquals(1, waves.size(), waves.toString());
    double far =
        Math.hypot(
            Math.max(star.x(), level.width() - star.x()),
            Math.max(star.y(), level.height() - star.y()));
    assertEquals(far, waves.get(0).reach(), 1e-9, "to the farthest corner of the field");
    assertEquals(blastSeconds(mission) * 120, (double) waves.get(0).tick(), 1);
    // A ship it takes inside the edge of the system, with a full shield and hull, is destroyed:
    // the wave hurts within the tuning's share of its reach, falling to nothing there, and where
    // it first comes to the edge that is still more than the ship has. So no ship is thrown out
    // over the edge by the wave that takes it.
    ZoneDef edge = MissionScripts.zone(level, "systemgränsen");
    double nearest = Double.MAX_VALUE;
    for (Point corner : edge.points()) {
      nearest = Math.min(nearest, corner.x() - star.x());
    }
    double within = tuning.value("wave.damageReach") * far;
    double hurt = blast.value() * tuning.value("wave.damagePerImpulse") * (1 - nearest / within);
    assertTrue(
        hurt > fighter.hull() + fighter.shield(),
        "at the edge, " + nearest + " e out, the wave takes " + hurt);
  }

  @Test
  @Krav({"FX_R09.16", "FX_R14.20"})
  void aShipThatWaitsForTheWaveByTheEdgeIsDestroyedAndOneFarOffLosesWhenTheWaveComesThere() {
    // The shortcut of riding the wave: a ship that waits just inside the edge, for the wave to
    // throw it over. And a ship that waits far off to the north-west, where the wave does it no
    // harm: the mission is lost when the wave comes to the edge first.
    List<String> runs = new ArrayList<>();
    for (double[] at : new double[][] {{5800, 4500}, {5600, 5000}, {1000, 8500}}) {
      MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
      match.fly(
          flight -> {
            if (flight.flying()) {
              flight.flyTo(at[0], at[1], 700, 0);
            }
          },
          40,
          () -> match.mission().over());
      String told = told("waiting at " + at[0] + ", " + at[1], match);
      runs.add(told);
      assertTrue(match.mission().over(), told);
      assertFalse(match.mission().won(), told + "; all: " + runs);
      assertEquals(at[0] > 3000, match.view().status(0).destroyed(), told);
    }
    // The text on the board when the wave came to the edge first.
    MissionRun.Match far = new MissionRun.Match(MissionRun.shipped(), FILE);
    far.fly(flight -> flight.flyTo(1000, 8500, 600, 0), 40, () -> far.mission().over());
    assertTrue(
        far.told(SimEvent.MissionText.class).stream()
            .anyMatch(t -> t.text().equals("Tryckvågen nådde systemgränsen före dig.")),
        "told why");
    double comes = blastSeconds(MissionRun.mission(FILE)) + (6000 - 3000) / 800.0;
    assertEquals(comes, far.mission().seconds(), 0.05, "lost as the wave comes to the edge");
  }

  @Test
  @Krav("FX_R09.16")
  void theWayRoundOutsideTheStarsPullIsTooSlowAndOnlyTheSlingGetsOutInTime() {
    // The family of shortcuts: the engine alone, round the star outside its strong pull, at
    // three cruising speeds; and nothing at all. None gets out.
    List<String> runs = new ArrayList<>();
    for (double cruise : new double[] {500, 700, 900}) {
      boolean[] first = {true};
      MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
      double[] nearest = {Double.MAX_VALUE};
      match.fly(
          flight -> {
            if (!flight.flying()) {
              return;
            }
            nearest[0] =
                Math.min(
                    nearest[0], Math.hypot(flight.ship().x() - 3000, flight.ship().y() - 4500));
            if (first[0] && flight.distanceTo(1800, 6800) < 200) {
              first[0] = false;
            }
            if (first[0]) {
              flight.flyTo(1800, 6800, cruise, cruise);
            } else {
              flight.flyTo(6500, 4500, cruise, cruise);
            }
          },
          40,
          () -> match.mission().over());
      String told = told("round at " + cruise + " e/s", match);
      runs.add(told);
      assertTrue(nearest[0] > 1000, "round, outside the strong pull: " + told);
      assertFalse(match.mission().won(), told + "; all: " + runs);
    }
    // A pilot who does nothing falls into the star.
    MissionRun.Match idle = new MissionRun.Match(MissionRun.shipped(), FILE);
    idle.fly(flight -> {}, 40, () -> idle.mission().over());
    assertFalse(idle.mission().won(), told("idle", idle));
    assertTrue(idle.view().status(0).destroyed(), told("idle", idle));
    // And the script's sling passes the star within its strong pull, faster than the engine goes
    // in open space, and out over the edge with time to spare.
    MissionRun.Match slung = new MissionRun.Match(MissionRun.shipped(), FILE);
    double[] closest = {Double.MAX_VALUE};
    double[] fastest = {0};
    MissionPilot script = MissionRun.script(FILE);
    slung.fly(
        flight -> {
          closest[0] =
              Math.min(closest[0], Math.hypot(flight.ship().x() - 3000, flight.ship().y() - 4500));
          fastest[0] = Math.max(fastest[0], flight.ship().speed());
          script.fly(flight);
        },
        40,
        () -> slung.mission().over());
    assertTrue(slung.mission().won(), told("the sling", slung));
    assertEquals(
        "Novan",
        slung.told(SimEvent.SlingBonus.class).get(0).bodyId(),
        "round the star, which gives the game's sling bonus");
    assertTrue(closest[0] < 600, "past the star's flank: " + closest[0]);
    double softCap = ShippedMatches.tuning(MissionRun.shipped()).value("speed.softCap");
    assertTrue(fastest[0] > softCap + 300, "faster than the engine alone: " + fastest[0]);
    assertEquals(0, slung.mission().damage(), "clear of the star's heat");
  }
}
