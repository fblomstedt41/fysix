package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.force2dev.fysix2.format.api.CargoDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The shipped mission Bogseringen (docs/adr/0075, the idea table of chapter 9): a wreck heavier
 * than the ship, falling toward a planet, towed on the tether to a yard before it is too deep.
 */
class BogseringenTest {

  static final String FILE = "missions/bogseringen.json";

  /** How far a point is from a body's centre. */
  private static double from(BodyState body, double x, double y) {
    return Math.hypot(x - body.x(), y - body.y());
  }

  /** What the engine gives the ship with the wreck on its tether, in e/s². */
  private static double laden(WorldView view, CargoDef wreck) {
    double mass = view.status(0).mass();
    return view.status(0).acceleration() * mass / (mass + wreck.mass());
  }

  /** The distance from the planet's centre within which it pulls harder than an acceleration. */
  private static double line(WorldView view, BodyState planet, double acceleration) {
    double r = planet.radius();
    while (view.pullFrom(0, planet.x() + r, planet.y()) > acceleration) {
      r += 1;
    }
    return r;
  }

  @Test
  @Krav("FX_R09.16")
  void bogseringenIsWonFromTheMenuWithTheWreckTowedOutOfThePlanetsPull() {
    boolean[] towed = {false};
    double[] pulled = {0, 0, 0};
    CargoDef def = MissionRun.level(FILE).cargo().get(0);
    MissionRun.Result result =
        MissionRun.fromMenu(
            FILE,
            MissionRun.script(FILE),
            180,
            session -> {
              WorldView view = session.view();
              FreeBodyState wreck = MissionScripts.object(view, def.id());
              if (!view.tethers().isEmpty() && wreck != null) {
                double pull = view.pullFrom(0, wreck.x(), wreck.y());
                if (!towed[0]) {
                  pulled[0] = pull;
                  pulled[2] = view.mission().seconds();
                }
                towed[0] = true;
                pulled[1] = Math.max(pulled[1], pull);
              }
            });
    assertTrue(result.won(), result.told());
    assertEquals("Bogseringen: uppdraget klart", result.title());
    assertTrue(towed[0], "the wreck hung on the tether");
    // The mission review's defect B5 (docs/adr/0077): a pilot who went at once hooked the wreck
    // where the planet hardly pulled, 2.3 e/s² of the 51 the engine gives in tow. Now the pull on
    // the wreck where it is hooked is a real share of that.
    double inTow = laden(new MissionRun.Match(MissionRun.shipped(), FILE).view(), def);
    assertTrue(
        pulled[0] > 0.15 * inTow,
        "hooked at "
            + pulled[2]
            + " s where the planet pulls at the wreck with "
            + pulled[0]
            + " e/s², and at the most "
            + pulled[1]
            + " while in tow, of the "
            + inTow
            + " the engine gives in tow");
    assertEquals(GoalStatus.State.DONE, result.goal("vraket"));
    assertEquals(
        GoalStatus.State.DONE, result.goal("helt"), "the optional goal: never struck, not hurt");
    // The scripted pilot's run: 3 stars (32 s, 14 units of fuel, no damage).
    assertEquals(3, result.stars(), result.told());
    assertEquals(3, result.kept());
  }

  @Test
  @Krav("FX_R09.16")
  void withTheWreckOnTheTetherTheEngineIsTooWeakNearThePlanetAndAPilotWhoWaitsCannotStopIt() {
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    LevelDef level = MissionRun.level(FILE);
    MissionDef mission = MissionRun.mission(FILE);
    CargoDef wreck = level.cargo().get(0);
    BodyState planet = match.view().body(0);
    // Worked out from the level and the tuning in force: the ship alone lifts from anywhere on the
    // planet, so it is never stuck; with the wreck in tow the engine gives less than a third, and
    // that is less than the planet's pull within a line well above the ground.
    double alone = match.view().status(0).acceleration();
    double laden = laden(match.view(), wreck);
    double ground = match.view().pullFrom(0, planet.x() + planet.radius(), planet.y());
    assertTrue(alone > ground + 30, "the ship alone lifts: " + alone + " against " + ground);
    assertTrue(laden < alone / 3, "the wreck is more than twice the ship: " + laden);
    assertTrue(laden < ground - 30, "in tow the engine gives " + laden + " against " + ground);
    double line = line(match.view(), planet, laden);
    assertTrue(line > planet.radius() + 100, "the tow cannot hold the wreck up within " + line);
    assertTrue(from(planet, wreck.x(), wreck.y()) > line + 1000, "the wreck starts far above it");
    assertTrue(match.view().pullFrom(0, wreck.x(), wreck.y()) > 0, "and within the pull: it falls");

    // Flown: left alone, the wreck falls past the line and strikes the planet. It is then put
    // back where it started, the optional goal is failed, and the mission goes on.
    double[] crossed = {0};
    boolean[] back = {false};
    assertTrue(
        match.fly(
            flight -> {
              FreeBodyState falling = MissionScripts.object(flight.view(), wreck.id());
              if (crossed[0] == 0 && from(planet, falling.x(), falling.y()) < line) {
                crossed[0] = flight.view().mission().seconds();
              }
              back[0] =
                  crossed[0] > 0
                      && Math.hypot(falling.x() - wreck.x(), falling.y() - wreck.y()) < 1;
            },
            mission.timeLimit() / 3,
            () -> back[0]),
        "the wreck struck the planet and was put back");
    assertTrue(crossed[0] > 20, "past the line after " + crossed[0] + " s");
    assertEquals(GoalStatus.State.PENDING, match.goal("vraket").state());
    assertEquals(GoalStatus.State.FAILED, match.goal("helt").state(), "it did strike the planet");
    assertFalse(match.mission().over(), "a wreck lost is put back; the mission goes on");
    // And so on, with nobody there, until the clock ends the mission: it never hangs.
    assertTrue(mission.timeLimit() > 0, "the mission has a clock");
    assertTrue(match.fly(flight -> {}, mission.timeLimit() + 5, () -> match.mission().over()));
    assertFalse(match.mission().won());
    assertTrue(match.mission().seconds() > mission.timeLimit() - 1, "ended by the clock");

    // Flown: a pilot who keeps beside the wreck as it falls, hooks it first when it is near the
    // line, and then pulls straight out from the planet at full thrust, minding the rope, cannot
    // stop it: the engine in tow is too weak there.
    MissionRun.Match late = new MissionRun.Match(MissionRun.shipped(), FILE);
    boolean[] held = {false};
    double[] deepest = {Double.MAX_VALUE};
    boolean[] struck = {false};
    assertTrue(
        late.fly(
            flight -> {
              FreeBodyState falling = MissionScripts.object(flight.view(), wreck.id());
              double far = from(planet, falling.x(), falling.y());
              double ux = (falling.x() - planet.x()) / far;
              double uy = (falling.y() - planet.y()) / far;
              struck[0] =
                  held[0] && Math.hypot(falling.x() - wreck.x(), falling.y() - wreck.y()) < 1;
              if (flight.holds(wreck.id())) {
                held[0] = true;
                deepest[0] = Math.min(deepest[0], far);
                flight.mind(falling);
                flight.push(ux, uy, Flight.ROUGH);
              } else if (far < line + 200) {
                flight.hook(falling, ux, uy);
              } else if (!held[0]) {
                flight.meet(
                    falling.x() + ux * 48,
                    falling.y() + uy * 48,
                    falling.velocityX(),
                    falling.velocityY(),
                    250,
                    0);
              }
            },
            mission.timeLimit() / 2,
            () -> struck[0]),
        "the wreck struck the planet all the same, and was put back");
    assertTrue(held[0], "the wreck was hooked on its way down");
    assertTrue(deepest[0] < line, "and went on down past the line in tow: " + deepest[0]);
    assertEquals(GoalStatus.State.PENDING, late.goal("vraket").state());
    assertEquals(GoalStatus.State.FAILED, late.goal("helt").state());
    // No lock: the script fetches the wreck from where it was put back, in time, and wins.
    assertTrue(late.fly(MissionRun.script(FILE), mission.timeLimit(), () -> late.mission().over()));
    assertTrue(late.mission().won(), "fetched early the second time, and towed to the yard");
  }

  @Test
  @Krav("FX_R09.16")
  void hookedInPassingAtSpeedTheRopeBreaksOnTheHeavyWreckWhichIsThenFetchedAgain() {
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    CargoDef wreck = MissionRun.level(FILE).cargo().get(0);
    // A pilot who does not come alongside first: past the wreck at speed, the tether's key as it
    // comes within reach, and on. The rope comes taut with a mass on it that it cannot yank along.
    boolean[] hooked = {false};
    double[] passing = {0};
    assertTrue(
        match.fly(
            flight -> {
              FreeBodyState falling = MissionScripts.object(flight.view(), wreck.id());
              if (falling == null) {
                return;
              }
              if (flight.holds(wreck.id()) && !hooked[0]) {
                hooked[0] = true;
                passing[0] =
                    Math.hypot(
                        flight.ship().velocityX() - falling.velocityX(),
                        flight.ship().velocityY() - falling.velocityY());
              }
              flight.flyTo(falling.x(), falling.y() + 40, 250, 250);
              if (!hooked[0] && flight.distanceTo(falling.x(), falling.y()) < 70) {
                flight.tether();
              }
            },
            40,
            () -> hooked[0] && match.view().tethers().isEmpty()),
        "hooked, and then no longer held");
    assertTrue(passing[0] > 150, "hooked while passing at " + passing[0] + " e/s");
    SimEvent.TetherReleased released = match.told(SimEvent.TetherReleased.class).get(0);
    assertTrue(released.broke(), "the rope broke; it was not let go of");
    assertEquals(wreck.id(), released.cargo());
    assertEquals(GoalStatus.State.PENDING, match.goal("vraket").state());
    assertNotNull(MissionScripts.object(match.view(), wreck.id()), "the wreck is still there");
    // The script, which comes alongside and minds the rope, hooks it again and tows it home.
    assertTrue(match.fly(MissionRun.script(FILE), 170, () -> match.mission().over()));
    assertTrue(match.mission().won(), "hooked again and towed to the yard");
    assertEquals(
        1,
        match.told(SimEvent.TetherReleased.class).stream().filter(r -> r.broke()).count(),
        "the rope broke that once");
  }

  @Test
  @Krav("FX_R09.16")
  void aWreckTowedToSafetyButNeverLeftInTheYardEndsWithTheClock() {
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    MissionDef mission = MissionRun.mission(FILE);
    LevelDef level = MissionRun.level(FILE);
    ZoneDef yard = MissionScripts.zone(level, "varvet");
    BodyState planet = match.view().body(0);
    MissionPilot script = MissionRun.script(FILE);
    // A place in open space: outside the planet's pull, and short of the yard.
    double parkX = 1700;
    double parkY = 3900;
    assertEquals(0, match.view().pullFrom(0, parkX, parkY), "outside the pull");
    assertFalse(MissionScripts.inside(yard, parkX, parkY));
    assertTrue(from(planet, parkX, parkY) > planet.range());
    // Hooked as the script hooks it, towed there, and held there for the rest of the time.
    boolean[] heldLate = {false};
    assertTrue(mission.timeLimit() > 0, "the mission has a clock");
    assertTrue(
        match.fly(
            flight -> {
              FreeBodyState wreck = MissionScripts.object(flight.view(), "vraket");
              if (wreck == null || !flight.holds("vraket")) {
                script.fly(flight);
                return;
              }
              heldLate[0] |= flight.view().mission().seconds() > mission.timeLimit() - 5;
              flight.mind(wreck);
              flight.flyTo(parkX, parkY, 100, 0);
            },
            mission.timeLimit() + 5,
            () -> match.mission().over()),
        "the mission ended");
    assertTrue(heldLate[0], "the wreck was on the tether, safe, to the end");
    assertFalse(match.mission().won(), "held, not left in the yard");
    assertTrue(match.mission().seconds() > mission.timeLimit() - 1, "ended by the clock");
  }
}
