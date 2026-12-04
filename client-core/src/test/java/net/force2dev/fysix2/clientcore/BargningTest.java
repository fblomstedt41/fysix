package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.force2dev.fysix2.format.api.CargoDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.TetherState;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The shipped mission Bärgning (docs/adr/0075, the idea table of chapter 9): three rescue capsules
 * fall toward a star, each on its own time, and are fetched on the tether before they fall in.
 */
class BargningTest {

  static final String FILE = "missions/bargning.json";

  private static double from(BodyState body, double x, double y) {
    return Math.hypot(x - body.x(), y - body.y());
  }

  /**
   * A capsule's fall from rest at a place, straight at the star, worked out from the star's pull
   * along the way: the seconds until it meets the ground, and its speed then.
   */
  private static double[] fall(WorldView view, BodyState star, double x, double y, double radius) {
    double far = from(star, x, y);
    double ux = (x - star.x()) / far;
    double uy = (y - star.y()) / far;
    double r = far;
    double speed = 0;
    double seconds = 0;
    double step = 1.0 / 240;
    while (r > star.radius() + radius && seconds < 600) {
      speed += view.pullFrom(0, star.x() + ux * r, star.y() + uy * r) * step;
      r -= speed * step;
      seconds += step;
    }
    return new double[] {seconds, speed};
  }

  /** Where the mission's event puts a capsule when the liner sends it out. */
  private static MissionDef.Action sentOut(MissionDef mission, String capsule) {
    for (MissionDef.Event event : mission.events()) {
      for (MissionDef.Action action : event.actions()) {
        if (action.type().equals(MissionDef.Action.MOVE) && action.object().equals(capsule)) {
          return action;
        }
      }
    }
    throw new AssertionError("no event sends out " + capsule);
  }

  @Test
  @Krav("FX_R09.16")
  void bargningIsWonFromTheMenuWithEachCapsuleHookedAsItFallsTowardTheStar() {
    Set<String> hooked = new LinkedHashSet<>();
    MissionRun.Result result =
        MissionRun.fromMenu(
            FILE,
            MissionRun.script(FILE),
            150,
            session -> {
              WorldView view = session.view();
              for (TetherState tether : view.tethers()) {
                if (view.pullFrom(0, tether.x(), tether.y()) > 0) {
                  hooked.add(tether.cargo());
                }
              }
            });
    assertTrue(result.won(), result.told());
    assertEquals("Bärgning: uppdraget klart", result.title());
    assertEquals(
        List.of("kapsel-1", "kapsel-2", "kapsel-3"),
        new ArrayList<>(hooked),
        "each hooked within the star's pull, the nearest the star first");
    assertEquals(GoalStatus.State.DONE, result.goal("kapslarna"));
    assertEquals(
        GoalStatus.State.DONE, result.goal("oskadda"), "the optional goal: no capsule hurt");
    // The scripted pilot's run: 3 stars (59 s, 30 units of fuel, no damage).
    assertEquals(3, result.stars(), result.told());
    assertEquals(3, result.kept());
  }

  @Test
  @Krav("FX_R09.16")
  void eachCapsuleFallsIntoTheStarOnItsOwnTimeAndTheLastToFallFetchedFirstLosesTheFirst() {
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    LevelDef level = MissionRun.level(FILE);
    MissionDef mission = MissionRun.mission(FILE);
    MissionDef.Goal goal = MissionScripts.goal(mission, "kapslarna");
    Point liner = MissionScripts.middle(level, "vid Aurora");
    BodyState star = match.view().body(0);
    // Worked out from the level, the mission and the tuning in force: by the liner the capsules
    // lie outside the star's pull; where they are sent out to they are within it, at rest, so each
    // falls; and each has its own time to the star's ground, in the order of their names and well
    // apart, the first in well under a minute.
    assertEquals(level.cargo().size(), goal.objects().size(), "the goal asks for every capsule");
    double before = 0;
    List<Double> times = new ArrayList<>();
    for (CargoDef capsule : level.cargo()) {
      assertEquals(
          0, match.view().pullFrom(0, capsule.x(), capsule.y()), capsule.id() + " by the liner");
      MissionDef.Action out = sentOut(mission, capsule.id());
      assertTrue(
          match.view().pullFrom(0, out.x(), out.y()) > 0, capsule.id() + " is sent into the pull");
      double[] fall = fall(match.view(), star, out.x(), out.y(), capsule.radius());
      assertTrue(
          fall[0] > before + 15,
          capsule.id() + " falls in " + fall[0] + " s, the one before it in " + before);
      assertTrue(fall[1] > 200, capsule.id() + " meets the star at " + fall[1] + " e/s");
      before = fall[0];
      times.add(fall[0]);
    }
    assertTrue(times.get(0) > 25 && times.get(0) < 45 && before < 100, "the falls: " + times);

    // Flown: a ship comes to the liner, the capsules are sent out, and then nobody fetches them.
    // The first falls in when the sum says, and the mission is lost at once.
    double[] sent = {0};
    assertTrue(
        match.fly(
            flight -> {
              FreeBodyState first = MissionScripts.object(flight.view(), "kapsel-1");
              if (sent[0] == 0 && flight.view().pullFrom(0, first.x(), first.y()) > 0) {
                sent[0] = flight.view().mission().seconds();
              }
              flight.flyTo(liner.x(), liner.y(), 300, 0);
            },
            mission.timeLimit(),
            () -> match.mission().over()),
        "the fall ends the mission");
    assertTrue(sent[0] > 0, "the capsules were sent out as the ship came");
    assertFalse(match.mission().won());
    assertEquals(
        sent[0] + times.get(0), match.mission().seconds(), 1.5, "when the first capsule fell in");

    // Flown: the script's own hands, but the capsule farthest from the star first. There is time
    // for that one, and not for the first to fall: the order is the star's, not the pilot's.
    MissionRun.Match wrong = new MissionRun.Match(MissionRun.shipped(), FILE);
    double[] sentWrong = {0};
    int[] turn = {0};
    assertTrue(
        wrong.fly(
            flight -> {
              FreeBodyState first = MissionScripts.object(flight.view(), "kapsel-1");
              if (sentWrong[0] == 0 && flight.view().pullFrom(0, first.x(), first.y()) > 0) {
                sentWrong[0] = flight.view().mission().seconds();
              }
              if (flight.flying()) {
                MissionScripts.fetch(
                    flight, level, "lasarettet", "kapslarna", star.x(), star.y(), 300, false, turn);
              }
            },
            mission.timeLimit(),
            () -> wrong.mission().over()),
        "the mission ended");
    assertFalse(wrong.mission().won(), "the last to fall fetched first");
    assertTrue(wrong.goal("kapslarna").amount() >= 1, "it did bring a capsule in");
    assertEquals(
        sentWrong[0] + times.get(0),
        wrong.mission().seconds(),
        1.5,
        "lost when the first to fall fell in");

    // Nobody comes to the liner: the capsules stay where they are, and the clock ends the mission.
    MissionRun.Match idle = new MissionRun.Match(MissionRun.shipped(), FILE);
    assertTrue(mission.timeLimit() > 0, "the mission has a clock");
    assertTrue(idle.fly(flight -> {}, mission.timeLimit() + 5, () -> idle.mission().over()));
    assertFalse(idle.mission().won());
    assertTrue(idle.mission().seconds() > mission.timeLimit() - 1, "ended by the clock");
  }

  @Test
  @Krav("FX_R09.16")
  void aCapsuleLostOverTheFieldsEdgeEndsTheMissionAtOnce() {
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    MissionPilot script = MissionRun.script(FILE);
    // The script hooks the first capsule; it is then towed out over the edge of the field.
    double[] lowest = {Double.MAX_VALUE};
    assertTrue(
        match.fly(
            flight -> {
              FreeBodyState held = MissionScripts.object(flight.view(), "kapsel-1");
              if (!flight.holds("kapsel-1")) {
                script.fly(flight);
                return;
              }
              lowest[0] = Math.min(lowest[0], held.y());
              flight.flyTo(flight.ship().x(), -400, 300, 300);
            },
            90,
            () -> match.mission().over()),
        "the mission ended");
    // The step in which it crossed the edge is the step that ended the mission.
    assertTrue(lowest[0] < 15, "the capsule was on its way out over the edge at " + lowest[0]);
    assertFalse(match.mission().won());
    assertEquals(0, match.told(SimEvent.ObjectDestroyed.class).size(), "it did not break");
    assertTrue(match.mission().seconds() < 60, "at once: after " + match.mission().seconds());
  }

  @Test
  @Krav("FX_R09.16")
  void twoCapsulesInTheSickBayAndTheThirdHeldInSafetyButNeverLeftEndsWithTheClock() {
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    LevelDef level = MissionRun.level(FILE);
    MissionDef mission = MissionRun.mission(FILE);
    ZoneDef bay = MissionScripts.zone(level, "lasarettet");
    MissionPilot script = MissionRun.script(FILE);
    // A place in open space: outside the star's pull, and not in the sick bay.
    double parkX = 1150;
    double parkY = 4500;
    assertEquals(0, match.view().pullFrom(0, parkX, parkY), "outside the pull");
    assertFalse(MissionScripts.inside(bay, parkX, parkY));
    // The script brings two capsules in and hooks the third; the third is then towed out of the
    // pull and held there on the tether for the rest of the time.
    boolean[] heldLate = {false};
    assertTrue(mission.timeLimit() > 0, "the mission has a clock");
    assertTrue(
        match.fly(
            flight -> {
              FreeBodyState held = null;
              for (CargoDef capsule : level.cargo()) {
                if (flight.holds(capsule.id())) {
                  held = MissionScripts.object(flight.view(), capsule.id());
                }
              }
              if (held == null || match.goal("kapslarna").amount() < 2) {
                script.fly(flight);
                return;
              }
              heldLate[0] |= flight.view().mission().seconds() > mission.timeLimit() - 5;
              flight.mind(held);
              flight.flyTo(parkX, parkY, 150, 0);
            },
            mission.timeLimit() + 5,
            () -> match.mission().over()),
        "the mission ended");
    assertEquals(2, match.goal("kapslarna").amount(), "two were left in the sick bay");
    assertTrue(heldLate[0], "the third was on the tether, out of the pull, to the end");
    assertEquals(0, match.told(SimEvent.ObjectDestroyed.class).size(), "none broke");
    assertFalse(match.mission().won(), "held, not left in the sick bay");
    assertTrue(match.mission().seconds() > mission.timeLimit() - 1, "ended by the clock");
  }

  @Test
  @Krav("FX_R09.16")
  void aCapsuleShotOutOfTheLinersZoneFromOutsideSendsThemAllIntoTheStarsPull() {
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    LevelDef level = MissionRun.level(FILE);
    ZoneDef liner = MissionScripts.zone(level, "vid Aurora");
    BodyState star = match.view().body(0);
    MissionPilot script = MissionRun.script(FILE);
    // The mission review's shortcut H3 (docs/adr/0077): the capsules were sent into the star's
    // pull when the ship came to the liner, and only while none had been brought in. So: round
    // the liner's zone to a place east of it, single shots west along the liner until a capsule
    // drifts, then round to the west side, where the capsule that comes out of the zone is hooked
    // and taken to the sick bay; and then the mission's own script for the other two.
    double[] zone = {
      liner.points().get(0).x(), liner.points().get(0).y(),
      liner.points().get(2).x(), liner.points().get(2).y()
    };
    double along = level.cargo().get(0).y();
    double[][] east = {{zone[2] + 180, zone[3] + 160}, {zone[2] + 76, along}};
    double[][] west = {{zone[2] + 180, zone[3] + 160}, {zone[0] - 124, zone[3] + 160}};
    double[] wait = {zone[0] - 124, along};
    int[] phase = {0};
    int[] frames = {0};
    boolean[] entered = {false};
    double[] nearestStar = {Double.MAX_VALUE};
    match.fly(
        flight -> {
          if (!flight.flying()) {
            return;
          }
          ShipState ship = flight.ship();
          FreeBodyState out = null;
          boolean holding = false;
          for (CargoDef capsule : level.cargo()) {
            FreeBodyState thing = MissionScripts.object(flight.view(), capsule.id());
            if (thing == null) {
              continue;
            }
            nearestStar[0] = Math.min(nearestStar[0], from(star, thing.x(), thing.y()));
            holding |= flight.holds(capsule.id());
            if (!MissionScripts.inside(liner, thing.x(), thing.y())) {
              out = thing;
            }
          }
          entered[0] |= out == null && MissionScripts.inside(liner, ship.x(), ship.y());
          if (holding || match.goal("kapslarna").amount() > 0 || phase[0] == 6) {
            phase[0] = 6;
            script.fly(flight);
          } else if (phase[0] < 2) {
            double[] to = east[phase[0]];
            flight.flyTo(to[0], to[1], 300, 0);
            phase[0] += flight.distanceTo(to[0], to[1]) < 20 && ship.speed() < 6 ? 1 : 0;
          } else if (phase[0] == 2) {
            // Three single shots, a second apart, with the nose west along the liner.
            boolean aimed = flight.turnTo(Math.PI) < Math.toRadians(0.8);
            if (aimed && frames[0]++ % 60 == 0) {
              flight.fire();
            }
            phase[0] += frames[0] > 150 ? 1 : 0;
          } else if (phase[0] < 5) {
            double[] to = west[phase[0] - 3];
            flight.flyTo(to[0], to[1], 300, 0);
            phase[0] += flight.distanceTo(to[0], to[1]) < 40 ? 1 : 0;
          } else if (out != null) {
            flight.hook(out, -1, 0);
          } else {
            flight.flyTo(wait[0], wait[1], 300, 0);
          }
        },
        MissionRun.mission(FILE).timeLimit() + 5,
        () -> match.mission().over());
    List<String> fired = new ArrayList<>();
    for (SimEvent.EventFired event : match.told(SimEvent.EventFired.class)) {
      if (!event.event().equals("räddad") || !fired.contains("räddad")) {
        fired.add(event.event());
      }
    }
    String told =
        (match.mission().won() ? "won" : "lost")
            + " at "
            + match.mission().seconds()
            + " s with "
            + match.mission().stars()
            + " stars, "
            + match.told(SimEvent.Fired.class).size()
            + " shots, "
            + match.goal("kapslarna").amount()
            + " capsules brought in, none ever nearer the star than "
            + Math.round(nearestStar[0])
            + " e, the events "
            + fired;
    assertFalse(entered[0], "the ship kept out of the liner's zone until a capsule was out");
    assertTrue(match.goal("kapslarna").amount() > 0 || !match.mission().won(), told);
    // However the first capsule came out of the liner's zone, all three were sent into the pull
    // before any was brought in: the star's times and its order count.
    int sent = -1;
    for (int k = 0; k < fired.size() && sent < 0; k++) {
      sent = fired.get(k).startsWith("ute") ? k : -1;
    }
    assertTrue(sent >= 0, "the capsules were never sent out: " + told);
    assertTrue(
        !fired.contains("räddad") || sent < fired.indexOf("räddad"),
        "a capsule was brought in before the capsules were sent out: " + told);
    assertTrue(nearestStar[0] < star.range() - 200, "they came into the star's pull: " + told);
  }
}
