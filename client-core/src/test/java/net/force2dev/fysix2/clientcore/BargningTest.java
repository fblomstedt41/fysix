package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.CargoDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.MissionStatus;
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
  void noCapsuleIsShotOutOfTheLinersZoneAndOnePushedOutOfItSendsThemAllIntoTheStarsPull() {
    LevelDef level = MissionRun.level(FILE);
    ZoneDef liner = MissionScripts.zone(level, "vid Aurora");
    // The mission review's shortcut H3 (docs/adr/0077): the capsules were sent into the star's
    // pull when the ship came to the liner, and only while none had been brought in. So: round
    // the liner's zone to a place east of it, single shots west along the liner until a capsule
    // drifts out of the zone, and that capsule brought home with the star never asked. Since the
    // second review's D3 no weapon fires in this mission: the same flight, with the fire key
    // pressed three times and the bomb's held, fires nothing, and the capsules lie where they lay.
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    BodyState star = match.view().body(0);
    double[] zone = {
      liner.points().get(0).x(), liner.points().get(0).y(),
      liner.points().get(2).x(), liner.points().get(2).y()
    };
    double along = level.cargo().get(0).y();
    double[][] east = {{zone[2] + 180, zone[3] + 160}, {zone[2] + 76, along}};
    int[] phase = {0};
    int[] frames = {0};
    boolean[] entered = {false};
    match.fly(
        flight -> {
          ShipState ship = flight.ship();
          entered[0] |= MissionScripts.inside(liner, ship.x(), ship.y());
          if (phase[0] < 2) {
            double[] to = east[phase[0]];
            flight.flyTo(to[0], to[1], 300, 0);
            phase[0] += flight.distanceTo(to[0], to[1]) < 20 && ship.speed() < 6 ? 1 : 0;
          } else {
            // Three presses of the fire key, a second apart, with the nose west along the liner.
            boolean aimed = flight.turnTo(Math.PI) < Math.toRadians(0.8);
            if (aimed && frames[0]++ % 60 == 0) {
              flight.fire();
            }
            flight.fireSecond();
          }
        },
        60,
        () -> frames[0] > 400);
    assertTrue(frames[0] > 400, "the ship came to its stand east of the liner and held its fire");
    assertFalse(entered[0], "the ship kept out of the liner's zone");
    assertEquals(0, match.told(SimEvent.Fired.class).size(), "no weapon fires in this mission");
    for (CargoDef capsule : level.cargo()) {
      FreeBodyState thing = MissionScripts.object(match.view(), capsule.id());
      assertEquals(capsule.x(), thing.x(), 0.5, capsule.id() + " lies where it lay");
      assertEquals(0, match.view().pullFrom(0, thing.x(), thing.y()), capsule.id());
    }
    assertEquals(List.of("början"), fired(match), "nothing has sent the capsules out");

    // The same ship then goes to knock a capsule out of the zone with its hull. It cannot come to
    // a capsule without coming into the liner's zone, and that sends the capsules out: they are
    // gone from the liner before the ship is near where they lay.
    double[] nearestCapsule = {Double.MAX_VALUE};
    assertTrue(
        match.fly(
            flight -> {
              for (CargoDef capsule : level.cargo()) {
                FreeBodyState thing = MissionScripts.object(flight.view(), capsule.id());
                nearestCapsule[0] =
                    Math.min(nearestCapsule[0], flight.distanceTo(thing.x(), thing.y()));
              }
              flight.flyTo(level.cargo().get(2).x(), along, 400, 400);
            },
            20,
            () -> fired(match).contains("ute")),
        "the ship came into the liner's zone");
    assertTrue(
        nearestCapsule[0] > 250, "the ship was never nearer a capsule than " + nearestCapsule[0]);
    for (CargoDef capsule : level.cargo()) {
      FreeBodyState thing = MissionScripts.object(match.view(), capsule.id());
      assertTrue(match.view().pullFrom(0, thing.x(), thing.y()) > 0, capsule.id() + " is sent out");
    }

    // What does push a capsule out of the liner's zone with the ship away is an explosion, as the
    // chaos run sets them off. Then the capsule that leaves the zone sends all three into the
    // star's pull, before any is brought in: the star's times and its order count however the
    // first capsule came out.
    MissionRun.Match pushed = new MissionRun.Match(MissionRun.shipped(), FILE);
    pushed.frame(
        flight -> {},
        List.of(new Command.Explode(level.cargo().get(2).x() + 120, along, 400, 600)));
    double[] nearestStar = {Double.MAX_VALUE};
    boolean[] shipInside = {false};
    assertTrue(
        pushed.fly(
            flight -> {
              shipInside[0] |= MissionScripts.inside(liner, flight.ship().x(), flight.ship().y());
            },
            60,
            () -> fired(pushed).stream().anyMatch(event -> event.startsWith("ute kapsel"))),
        "a capsule left the liner's zone, and that sent them out: " + fired(pushed));
    assertFalse(shipInside[0], "the ship was not at the liner");
    assertEquals(0, pushed.told(SimEvent.ObjectDestroyed.class).size(), "no capsule broke");
    for (CargoDef capsule : level.cargo()) {
      FreeBodyState thing = MissionScripts.object(pushed.view(), capsule.id());
      nearestStar[0] = Math.min(nearestStar[0], from(star, thing.x(), thing.y()));
      assertTrue(
          pushed.view().pullFrom(0, thing.x(), thing.y()) > 0,
          capsule.id() + " is in the star's pull");
    }
    assertEquals(0, pushed.goal("kapslarna").amount(), "none had been brought in");
    assertTrue(
        nearestStar[0] < star.range() - 200, "they are in the star's pull: " + nearestStar[0]);
    // And the mission goes on as it does when the ship comes to the liner: the script wins it.
    assertTrue(pushed.fly(MissionRun.script(FILE), 150, () -> pushed.mission().over()));
    assertTrue(pushed.mission().won(), "won by the script after the push: " + fired(pushed));
  }

  @Test
  @Krav("FX_R09.16")
  void theCapsulesAreSentOutOnceAndAShipBackAtTheLinerDoesNotPutThemBack() {
    LevelDef level = MissionRun.level(FILE);
    ZoneDef liner = MissionScripts.zone(level, "vid Aurora");
    Point middle = MissionScripts.middle(level, "vid Aurora");
    double east = liner.points().stream().mapToDouble(Point::x).max().orElseThrow();
    // The events that send the capsules out are kept from happening twice by a flag (H3 above).
    // To the liner, out of its zone, and back into it once the capsules have fallen a while: the
    // capsules are not put back where they were sent out from.
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    int[] leg = {0};
    Point[] sentTo = {null};
    match.fly(
        flight -> {
          boolean in = MissionScripts.inside(liner, flight.ship().x(), flight.ship().y());
          if (leg[0] == 0) {
            flight.flyTo(middle.x(), middle.y(), 300, 0);
            leg[0] += in ? 1 : 0;
          } else if (leg[0] == 1) {
            if (sentTo[0] == null) {
              FreeBodyState first = MissionScripts.object(flight.view(), "kapsel-1");
              sentTo[0] = new Point(first.x(), first.y());
            }
            flight.flyTo(east + 250, middle.y(), 300, 0);
            leg[0] += !in && match.mission().seconds() > 20 ? 1 : 0;
          } else {
            flight.flyTo(middle.x(), middle.y(), 300, 0);
            leg[0] += in ? 1 : 0;
          }
        },
        40,
        () -> leg[0] == 3);
    assertEquals(3, leg[0], "to the liner, out, and back in again");
    long sent = 0;
    for (SimEvent.EventFired event : match.told(SimEvent.EventFired.class)) {
      sent += event.event().startsWith("ute") ? 1 : 0;
    }
    assertEquals(1, sent, "the capsules were sent out once: " + fired(match));
    FreeBodyState first = MissionScripts.object(match.view(), "kapsel-1");
    assertTrue(
        Math.hypot(first.x() - sentTo[0].x(), first.y() - sentTo[0].y()) > 20,
        "kapsel-1 has fallen on from where it was sent out");
  }

  @Test
  @Krav("FX_R09.16")
  void theWeaponsAreLockedBeyondTheFieldsEdgeTooWhereTheCannonStillReachesTheStar() {
    LevelDef level = MissionRun.level(FILE);
    WeaponDef cannon = MissionRun.weapon("cannon");
    BodyDef star = MissionScripts.body(level, "Härden");
    // A shot flies 1 800 e, and the star stands 1 400 e from the field's east edge: from beyond
    // that edge, shots could push a falling capsule homeward. East past the edge, below the liner,
    // the fire key held there.
    assertTrue(
        cannon.muzzleSpeed() * cannon.life() > level.width() - star.x(),
        "a shot from the east edge reaches the star");
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    double[] beyond = {0};
    match.fly(
        flight -> {
          beyond[0] = Math.max(beyond[0], flight.ship().x() - level.width());
          flight.flyTo(level.width() + 800, 300, 450, 450);
          if (flight.ship().x() > level.width() + 20) {
            flight.fire();
          }
        },
        25,
        () -> false);
    assertTrue(beyond[0] > 60, "the ship came " + beyond[0] + " e beyond the edge");
    assertEquals(0, match.told(SimEvent.Fired.class).size(), "no shot fired beyond the edge");
  }

  /** The mission's events told of so far, in order, each once. */
  private static List<String> fired(MissionRun.Match match) {
    List<String> fired = new ArrayList<>();
    for (SimEvent.EventFired event : match.told(SimEvent.EventFired.class)) {
      if (!fired.contains(event.event())) {
        fired.add(event.event());
      }
    }
    return fired;
  }

  /** How one flight of the mission review's defect D3 ended, for a failure's message. */
  private static String told(MissionRun.Match match, double[] nearestStar) {
    return (match.mission().won() ? "won" : "lost")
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
        + " e";
  }

  @Test
  @Krav("FX_R09.16")
  void theCapsulesAreNotShotHomeInTheStarsOrderOrTheReverseNoShotIsFiredAndNoneComesHome() {
    LevelDef level = MissionRun.level(FILE);
    Point liner = MissionScripts.middle(level, "vid Aurora");
    Point bay = MissionScripts.middle(level, "lasarettet");
    WeaponDef cannon = MissionRun.weapon("cannon");
    // The second mission review's defect D3 (docs/adr/0077, addendum): a shot pushes a capsule
    // by 7.5 e/s. To the liner, so that the capsules are sent out; then, for each capsule, to a
    // stand 130 e beyond it as the sick bay sees it, and single aimed shots until it flies
    // homeward at 70 e/s; and then the mission's own script, which only has to catch them on
    // their way. Nothing is towed against the star's pull. In the star's order, the nearest the
    // star first, and in the reverse.
    List<String> won = new ArrayList<>();
    List<String> flown = new ArrayList<>();
    int shots = 0;
    double home = 0;
    for (boolean nearestFirst : new boolean[] {true, false}) {
      MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
      BodyState star = match.view().body(0);
      MissionPilot script = MissionRun.script(FILE);
      List<String> order = new ArrayList<>();
      int[] pushed = {0};
      int[] sinceShot = {0};
      double[] nearestStar = {Double.MAX_VALUE};
      match.fly(
          flight -> {
            if (!flight.flying()) {
              return;
            }
            for (CargoDef capsule : level.cargo()) {
              FreeBodyState thing = MissionScripts.object(flight.view(), capsule.id());
              if (thing != null) {
                nearestStar[0] = Math.min(nearestStar[0], from(star, thing.x(), thing.y()));
              }
            }
            FreeBodyState first = MissionScripts.object(flight.view(), "kapsel-1");
            if (order.isEmpty()
                && (first == null || flight.view().pullFrom(0, first.x(), first.y()) == 0)) {
              flight.flyTo(liner.x(), liner.y(), 300, 0);
              return;
            }
            if (order.isEmpty()) {
              List<CargoDef> capsules = new ArrayList<>(level.cargo());
              capsules.sort(
                  (a, b) -> {
                    FreeBodyState one = MissionScripts.object(flight.view(), a.id());
                    FreeBodyState other = MissionScripts.object(flight.view(), b.id());
                    return Double.compare(
                        from(star, one.x(), one.y()), from(star, other.x(), other.y()));
                  });
              for (CargoDef capsule : nearestFirst ? capsules : capsules.reversed()) {
                order.add(capsule.id());
              }
            }
            FreeBodyState capsule =
                pushed[0] < order.size()
                    ? MissionScripts.object(flight.view(), order.get(pushed[0]))
                    : null;
            if (capsule == null) {
              script.fly(flight);
              return;
            }
            double far = Math.hypot(capsule.x() - bay.x(), capsule.y() - bay.y());
            double ux = (capsule.x() - bay.x()) / far;
            double uy = (capsule.y() - bay.y()) / far;
            double homeward = -(capsule.velocityX() * ux + capsule.velocityY() * uy);
            if (homeward >= 70) {
              pushed[0]++;
              return;
            }
            double sx = capsule.x() + ux * 130;
            double sy = capsule.y() + uy * 130;
            double against =
                Math.hypot(
                    flight.ship().velocityX() - capsule.velocityX(),
                    flight.ship().velocityY() - capsule.velocityY());
            sinceShot[0]++;
            if (flight.distanceTo(sx, sy) > 30 || against > 25) {
              flight.meet(sx, sy, capsule.velocityX(), capsule.velocityY(), 300, 0);
            } else if (flight.aim(capsule.x(), capsule.y(), cannon) < capsule.radius() * 0.6
                && sinceShot[0] > 12) {
              flight.fire();
              sinceShot[0] = 0;
            }
          },
          MissionRun.mission(FILE).timeLimit() + 5,
          () -> match.mission().over());
      String told =
          (nearestFirst ? "the nearest the star first: " : "the farthest from the star first: ")
              + told(match, nearestStar);
      flown.add(told);
      if (match.mission().won()) {
        won.add(told);
      }
      shots += match.told(SimEvent.Fired.class).size();
      home += match.goal("kapslarna").amount();
    }
    assertEquals(List.of(), won, "won with the capsules shot home; the flights: " + flown);
    assertEquals(0, shots, "no weapon fires in this mission");
    assertEquals(0, home, "no capsule came home without being towed there");
  }

  /**
   * The third mission review's ramming flight: to the liner, so that the capsules are sent out;
   * then, for each capsule in turn, to a point 70 e behind it on the side away from the sick bay,
   * at its own velocity, and from there straight at it, faster than it by a speed, until it flies
   * homeward; then the mission's own script, which catches them on their way. Or, with {@code
   * hook}, each capsule hooked as soon as it was struck and towed to the sick bay before the next.
   *
   * @return the match, flown to its end
   */
  private static MissionRun.Match rammed(double faster, boolean nearestFirst, boolean hook) {
    LevelDef level = MissionRun.level(FILE);
    Point liner = MissionScripts.middle(level, "vid Aurora");
    Point bay = MissionScripts.middle(level, "lasarettet");
    ZoneDef sickBay = MissionScripts.zone(level, "lasarettet");
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    BodyState star = match.view().body(0);
    MissionPilot script = MissionRun.script(FILE);
    List<String> order = new ArrayList<>();
    // The capsule being rammed, and how far: 0 on the way behind it, 1 flying at it, 2 towing.
    int[] rammed = {0};
    int[] phase = {0};
    match.fly(
        flight -> {
          if (!flight.flying()) {
            return;
          }
          FreeBodyState first = MissionScripts.object(flight.view(), "kapsel-1");
          if (order.isEmpty()
              && (first == null || flight.view().pullFrom(0, first.x(), first.y()) == 0)) {
            flight.flyTo(liner.x(), liner.y(), 300, 0);
            return;
          }
          if (order.isEmpty()) {
            List<CargoDef> capsules = new ArrayList<>(level.cargo());
            capsules.sort(
                (a, b) -> {
                  FreeBodyState one = MissionScripts.object(flight.view(), a.id());
                  FreeBodyState other = MissionScripts.object(flight.view(), b.id());
                  return Double.compare(
                      from(star, one.x(), one.y()), from(star, other.x(), other.y()));
                });
            for (CargoDef capsule : nearestFirst ? capsules : capsules.reversed()) {
              order.add(capsule.id());
            }
          }
          FreeBodyState capsule =
              rammed[0] < order.size()
                  ? MissionScripts.object(flight.view(), order.get(rammed[0]))
                  : null;
          if (capsule == null) {
            script.fly(flight);
            return;
          }
          double far = Math.hypot(capsule.x() - bay.x(), capsule.y() - bay.y());
          double ux = (capsule.x() - bay.x()) / far;
          double uy = (capsule.y() - bay.y()) / far;
          double homeward = -(capsule.velocityX() * ux + capsule.velocityY() * uy);
          if (phase[0] == 2) {
            if (!flight.holds(capsule.id())) {
              flight.hook(capsule, ux, uy);
              return;
            }
            flight.mind(capsule);
            flight.flyTo(bay.x(), bay.y(), 300, 300);
            if (MissionScripts.deepInside(sickBay, capsule.x(), capsule.y(), 120)
                && flight.tether()) {
              phase[0] = 0;
              rammed[0]++;
            }
            return;
          }
          if (phase[0] == 1 && homeward > 30) {
            phase[0] = hook ? 2 : 0;
            rammed[0] += hook ? 0 : 1;
            return;
          }
          double bx = capsule.x() + ux * 70;
          double by = capsule.y() + uy * 70;
          double against =
              Math.hypot(
                  flight.ship().velocityX() - capsule.velocityX(),
                  flight.ship().velocityY() - capsule.velocityY());
          if (phase[0] == 0 && (flight.distanceTo(bx, by) > 15 || against > 10)) {
            flight.meet(bx, by, capsule.velocityX(), capsule.velocityY(), 300, 0);
            return;
          }
          phase[0] = 1;
          double dx = capsule.x() - flight.ship().x();
          double dy = capsule.y() - flight.ship().y();
          double d = Math.hypot(dx, dy);
          flight.steer(
              capsule.velocityX() + dx / d * faster,
              capsule.velocityY() + dy / d * faster,
              0.3,
              false);
        },
        MissionRun.mission(FILE).timeLimit() + 5,
        () -> match.mission().over());
    return match;
  }

  @Test
  @Krav("FX_R09.16")
  void capsulesRammedHomeUnhurtWinInTheStarsOrderTheFormatCannotTellThemFromTowedOnes() {
    // The third mission review's defect D4 (docs/adr/0077, third addendum): the ship's hull
    // pushes a capsule home, and a strike below about 114 e/s closing does it no harm, so no
    // limit on damage sees it. A watch, not a guard: the mission's format sees whether a capsule
    // is on the tether at a moment, not how it got its speed, and a capsule struck and hooked at
    // once is on the tether all the way out of the star's pull. This records what ramming gives
    // on the shipped files; when it changes, look again (and at 0077).
    List<String> outcomes = new ArrayList<>();
    List<String> flown = new ArrayList<>();
    for (Object[] run :
        new Object[][] {
          {50.0, true, false},
          {70.0, true, false},
          {95.0, true, false},
          {95.0, false, false},
          {95.0, true, true}
        }) {
      double faster = (Double) run[0];
      boolean nearestFirst = (Boolean) run[1];
      boolean hook = (Boolean) run[2];
      MissionRun.Match match = rammed(faster, nearestFirst, hook);
      MissionStatus end = match.mission();
      List<Long> hulls = new ArrayList<>();
      for (CargoDef capsule : MissionRun.level(FILE).cargo()) {
        FreeBodyState thing = MissionScripts.object(match.view(), capsule.id());
        hulls.add(thing == null ? -1 : Math.round(thing.hull()));
      }
      outcomes.add(end.won() ? "won, " + end.stars() + " stars" : "lost");
      flown.add(
          String.format(
              Locale.ROOT,
              "%.0f e/s faster, %s%s: %s at %.1f s with %d stars, hulls %s, %d shots",
              faster,
              nearestFirst ? "the star's order" : "the reverse",
              hook ? ", hooked at once" : "",
              end.won() ? "won" : "lost",
              end.seconds(),
              end.stars(),
              hulls,
              match.told(SimEvent.Fired.class).size()));
      if (end.won()) {
        assertEquals(List.of(100L, 100L, 100L), hulls, "no capsule hurt: " + flown.getLast());
      }
    }
    assertEquals(
        List.of("won, 3 stars", "won, 3 stars", "won, 2 stars", "lost", "won, 3 stars"),
        outcomes,
        String.join("; ", flown));
  }
}
