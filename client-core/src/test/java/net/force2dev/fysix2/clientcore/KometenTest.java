package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.clientcore.internal.ShippedMatches;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.CargoDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The shipped mission Kometen (docs/adr/0075, the idea table of chapter 9): land on a small body in
 * a fast orbit, hook the probe that rides on it, lift again and carry the probe home.
 */
class KometenTest {

  static final String FILE = "missions/kometen.json";

  private static double apart(FreeBodyState thing, BodyState body) {
    return Math.hypot(thing.x() - body.x(), thing.y() - body.y());
  }

  /** The comet's speed round its orbit, from the level. */
  private static double orbitSpeed(BodyDef comet) {
    return 2 * Math.PI * comet.orbit().radius() / Math.abs(comet.orbit().periodSeconds());
  }

  @Test
  @Krav("FX_R09.16")
  void kometenIsWonFromTheMenuByLandingOnTheMovingCometAndLiftingWithTheProbe() {
    TuningSet tuning = ShippedMatches.tuning(MissionRun.shipped());
    double[] landedAt = {0};
    boolean[] hookedLanded = {false};
    boolean[] carried = {false};
    MissionRun.Result result =
        MissionRun.fromMenu(
            FILE,
            MissionRun.script(FILE),
            240,
            session -> {
              WorldView view = session.view();
              ShipState ship = view.ship(0);
              if (ship.landed()) {
                landedAt[0] = Math.max(landedAt[0], ship.speed());
                hookedLanded[0] |= !view.tethers().isEmpty();
              } else {
                carried[0] |= !view.tethers().isEmpty();
              }
            });
    assertTrue(result.won(), result.told());
    assertEquals("Kometen: uppdraget klart", result.title());
    assertTrue(
        landedAt[0] > 2 * tuning.value("landing.maxSpeed"),
        "it stood landed on something that moved at " + landedAt[0] + " e/s");
    assertTrue(hookedLanded[0], "the probe was hooked from the ground");
    assertTrue(carried[0], "and lifted on the tether");
    assertEquals(GoalStatus.State.DONE, result.goal("landa"));
    assertEquals(GoalStatus.State.DONE, result.goal("sonden"));
    assertEquals(
        GoalStatus.State.DONE, result.goal("snabbt"), "the optional goal: landed within its time");
    // The scripted pilot's run: 3 stars (44 s, 14 units of fuel, no damage).
    assertEquals(3, result.stars(), result.told());
    assertEquals(3, result.kept());
  }

  @Test
  @Krav("FX_R09.16")
  void theCometGoesFasterThanALandingAllowsAndItsOwnPullCarriesTheProbeAlong() {
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    LevelDef level = MissionRun.level(FILE);
    MissionDef mission = MissionRun.mission(FILE);
    TuningSet tuning = ShippedMatches.tuning(MissionRun.shipped());
    BodyDef comet = MissionScripts.body(level, "Kometen");
    CargoDef probe = level.cargo().get(0);
    int index = 1;
    assertEquals(comet.id(), match.view().body(index).id());
    // Worked out from the level and the tuning in force: the comet goes round at more than twice
    // the speed a landing allows, so nothing lands on it that does not first fly as it flies.
    double speed = orbitSpeed(comet);
    assertTrue(speed > 2 * tuning.value("landing.maxSpeed"), "the comet goes at " + speed);
    // Its pull at its ground is more than what its turning asks of a thing that rides on it, so
    // it holds the probe on every side; and less than the engine gives with the probe in tow, so
    // the ship lifts from it.
    double turning = speed * speed / comet.orbit().radius();
    double mass = match.view().status(0).mass();
    double laden = match.view().status(0).acceleration() * mass / (mass + probe.mass());
    assertTrue(comet.surfaceGravity() > 2 * turning, "its turning asks " + turning + " e/s²");
    assertTrue(comet.surfaceGravity() < laden - 20, "in tow the engine gives " + laden);
    // The place to land in holds the comet's whole way round, and nothing else to land on: no
    // wall, and no other body but the star, which nothing lands on.
    ZoneDef zone = MissionScripts.zone(level, "kometens bana");
    MissionDef.Goal land = MissionScripts.goal(mission, "landa");
    assertTrue(land.land() && land.place().equals(zone.id()));
    for (int degrees = 0; degrees < 360; degrees += 10) {
      double x =
          comet.orbit().centerX() + comet.orbit().radius() * Math.cos(Math.toRadians(degrees));
      double y =
          comet.orbit().centerY() + comet.orbit().radius() * Math.sin(Math.toRadians(degrees));
      assertTrue(MissionScripts.inside(zone, x, y), "the comet's way at " + degrees + " degrees");
    }
    for (WallDef wall : level.walls()) {
      for (Point corner : wall.points()) {
        assertFalse(MissionScripts.inside(zone, corner.x(), corner.y()), wall.id());
      }
    }
    for (BodyDef body : level.bodies()) {
      assertTrue(body.equals(comet) || body.star() != null, body.id() + " cannot be landed on");
    }
    assertTrue(
        MissionScripts.goal(mission, "sonden").hidden(), "the probe comes after the landing");

    // Flown: with nobody there, the probe is not where the level put it by the time a ship could
    // be: the comet has taken it up and carries it round, on its ground.
    double tether = tuning.value("tether.length");
    double[] farthest = {0};
    int[] riding = {0};
    int[] seconds = {0};
    match.fly(
        flight -> {
          FreeBodyState thing = MissionScripts.object(flight.view(), probe.id());
          double time = flight.view().mission().seconds();
          if (thing != null && time > 5 && time >= seconds[0] + 1) {
            seconds[0]++;
            BodyState body = flight.view().body(index);
            farthest[0] = Math.max(farthest[0], apart(thing, body));
            riding[0] += Math.hypot(thing.x() - probe.x(), thing.y() - probe.y()) > tether ? 1 : 0;
          }
        },
        Math.abs(comet.orbit().periodSeconds()) * 0.75,
        () -> false);
    assertTrue(seconds[0] > 30, "looked at for " + seconds[0] + " s");
    assertEquals(seconds[0], riding[0], "out of the tether's reach of where it started");
    assertTrue(
        farthest[0] < comet.radius() + probe.radius() + 30,
        "the probe stayed on the comet: at most " + farthest[0] + " from its centre");

    // Flown: a ship that waits at rest in the comet's way, as at a pad, is run into, not landed.
    MissionRun.Match waiting = new MissionRun.Match(MissionRun.shipped(), FILE);
    double ahead = Math.toRadians(comet.orbit().phaseDegrees() + 180);
    double waitX = comet.orbit().centerX() + comet.orbit().radius() * Math.cos(ahead);
    double waitY = comet.orbit().centerY() + comet.orbit().radius() * Math.sin(ahead);
    SimEvent.Collided[] met = {null};
    int[] seen = {0};
    assertTrue(
        waiting.fly(
            flight -> {
              if (flight.distanceTo(waitX, waitY) > 3 || flight.ship().speed() > 3) {
                flight.flyTo(waitX, waitY, 400, 0);
              }
            },
            50,
            () -> {
              for (; seen[0] < waiting.events.size(); seen[0]++) {
                if (waiting.events.get(seen[0]) instanceof SimEvent.Collided one
                    && one.mover() == SimEvent.Mover.SHIP
                    && one.surfaceId().equals(comet.id())) {
                  met[0] = one;
                }
              }
              return met[0] != null;
            }),
        "the comet came");
    SimEvent.Collided hit = met[0];
    assertEquals(comet.id(), hit.surfaceId());
    assertTrue(
        hit.impactSpeed() > tuning.value("landing.maxSpeed") + 40,
        "the comet met the ship at " + hit.impactSpeed() + " e/s");
    assertEquals(List.of(), waiting.told(SimEvent.Landed.class), "no landing");
    assertEquals(GoalStatus.State.PENDING, waiting.goal("landa").state());
    assertTrue(waiting.mission().damage() > 0, "and the ship was hurt");
  }

  @Test
  @Krav("FX_R09.16")
  void aProbeFetchedWithoutLandingDoesNotCountUntilTheShipHasStoodOnTheComet() {
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    LevelDef level = MissionRun.level(FILE);
    ZoneDef drop = MissionScripts.zone(level, "lossplatsen");
    Point over = MissionScripts.middle(level, "lossplatsen");
    MissionPilot script = MissionRun.script(FILE);
    // A pilot who hooks the probe in flight, beside the comet, and carries it to the drop.
    boolean[] let = {false};
    assertTrue(
        match.fly(
            flight -> {
              FreeBodyState probe = MissionScripts.object(flight.view(), "sonden");
              if (!flight.flying() || probe == null) {
                return;
              }
              if (!flight.holds("sonden")) {
                BodyState comet = flight.body("Kometen");
                double far = Math.max(1, apart(probe, comet));
                flight.hook(probe, (probe.x() - comet.x()) / far, (probe.y() - comet.y()) / far);
                return;
              }
              flight.flyTo(over.x(), over.y(), 150, 0);
              if (MissionScripts.inside(drop, probe.x(), probe.y()) && flight.ship().speed() < 15) {
                flight.tether();
                let[0] = true;
              }
            },
            120,
            () -> let[0] && match.view().tethers().isEmpty()),
        "the probe was left at the drop");
    assertEquals(List.of(), match.told(SimEvent.Landed.class), "without a landing");
    FreeBodyState left = MissionScripts.object(match.view(), "sonden");
    assertNotNull(left);
    assertTrue(MissionScripts.inside(drop, left.x(), left.y()));
    assertFalse(match.mission().over(), "the mission goes on");
    assertEquals(GoalStatus.State.PENDING, match.goal("landa").state());
    assertFalse(match.goal("sonden").shown(), "the probe's goal is not shown yet");
    // The script lands on the comet, comes back for the probe, and leaves it properly.
    assertTrue(match.fly(script, 230, () -> match.mission().over()));
    assertTrue(match.mission().won(), "landed, and then the probe left at the drop");
    assertTrue(
        match.told(SimEvent.Landed.class).stream()
            .anyMatch(landed -> landed.surfaceId().equals("Kometen")));
  }

  @Test
  @Krav("FX_R09.16")
  void aProbeLostIsPutBackInTheCometsWayAndTakenUpAgainAndAnIdlePlayerLosesByTheClock() {
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    LevelDef level = MissionRun.level(FILE);
    MissionDef mission = MissionRun.mission(FILE);
    CargoDef start = level.cargo().get(0);
    MissionPilot script = MissionRun.script(FILE);
    // The script lands and hooks the probe; then the probe is carried out over the field's edge
    // and let go of there.
    boolean[] let = {false};
    assertTrue(
        match.fly(
            flight -> {
              if (!flight.holds("sonden") || !flight.flying()) {
                if (!let[0]) {
                  script.fly(flight);
                }
                return;
              }
              if (flight.ship().landed()) {
                script.fly(flight);
                return;
              }
              FreeBodyState probe = MissionScripts.object(flight.view(), "sonden");
              flight.flyTo(flight.ship().x(), -400, 300, 300);
              if (probe.y() < 150 && probe.velocityY() < -100) {
                flight.tether();
                let[0] = true;
              }
            },
            120,
            () -> !match.told(SimEvent.ObjectReset.class).isEmpty()),
        "the probe was lost and put back");
    SimEvent.ObjectReset back = match.told(SimEvent.ObjectReset.class).get(0);
    assertEquals("sonden", back.id());
    assertEquals(start.x(), back.x(), 1e-6);
    assertEquals(start.y(), back.y(), 1e-6);
    assertFalse(match.mission().over(), "a probe lost is not the mission lost");
    // The comet takes it up on its next lap, and the script fetches it there and brings it home.
    assertTrue(match.fly(script, mission.timeLimit(), () -> match.mission().over()));
    assertTrue(match.mission().won(), "fetched from the comet again: " + match.mission().seconds());

    // A player who does nothing loses when the time is up: the mission never hangs.
    MissionRun.Match idle = new MissionRun.Match(MissionRun.shipped(), FILE);
    assertTrue(mission.timeLimit() > 0, "the mission has a clock");
    assertTrue(idle.fly(flight -> {}, mission.timeLimit() + 5, () -> idle.mission().over()));
    assertFalse(idle.mission().won());
    assertTrue(idle.mission().seconds() > mission.timeLimit() - 1, "ended by the clock");
  }

  /** Flies a ship at a body, from where it is, at a speed against the body, until it is lost. */
  private static MissionRun.Match lostAt(String body, double speed) {
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    match.fly(
        flight -> {
          BodyState at = flight.body(body);
          double far = Math.max(1, flight.distanceTo(at.x(), at.y()));
          flight.steer(
              at.velocityX() + (at.x() - flight.ship().x()) / far * speed,
              at.velocityY() + (at.y() - flight.ship().y()) / far * speed,
              0.4,
              false);
        },
        60,
        () -> !match.told(SimEvent.Destroyed.class).isEmpty());
    return match;
  }

  @Test
  @Krav("FX_R09.16")
  void aShipLostToTheCometOrToTheStarsHeatIsToldWhatTookItAndOneLostElsewhereIsToldNoCause() {
    // The playtest leader's list (docs/adr/0077, addendum): the text for a lost ship said that
    // the comet goes faster than a landing allows, whatever took the ship. Flown at the comet
    // and at the star Glöden.
    MissionRun.Match comet = lostAt("Kometen", 350);
    assertEquals("igen", MissionRun.toldAtTheLoss(comet), "lost on the comet");
    MissionRun.Match star = lostAt("Glöden", 250);
    assertEquals("glöden", MissionRun.toldAtTheLoss(star), "lost to the star");
    assertTrue(
        star.told(SimEvent.MissionText.class).stream().anyMatch(t -> t.id().equals("hettan")),
        "the board told of the heat on the way in");
    // Outside the comet's way nothing in the level takes a ship that was found by flight (the
    // station's wall does not, struck at the engine's top speed); an explosion such as the chaos
    // run sets off does, and the text names no cause.
    MissionRun.Match home = new MissionRun.Match(MissionRun.shipped(), FILE);
    home.fly(flight -> {}, 1, () -> false);
    ShipState ship = home.view().ship(0);
    home.frame(flight -> {}, List.of(new Command.Explode(ship.x() + 20, ship.y(), 60000, 400)));
    home.fly(flight -> {}, 2, () -> !home.told(SimEvent.Destroyed.class).isEmpty());
    assertFalse(home.told(SimEvent.Destroyed.class).isEmpty(), "the explosion took the ship");
    assertEquals("förlorat", MissionRun.toldAtTheLoss(home), "lost by the station");
  }

  @Test
  @Krav("FX_R09.16")
  void aShipSetDownOnTheStationIsFlownToTheCometByTheScriptAndTheMissionWon() {
    // The second mission review's M12 (docs/adr/0077, addendum): in the chaos run's seed 5003 the
    // ship was set down on the station, and the script took a ship landed anywhere for one landed
    // on the comet, and waited for the clock with a full tank. Set down on the station's pad by
    // hand, and then the script.
    LevelDef level = MissionRun.level(FILE);
    Point pad = new Point(level.pads().get(0).x(), level.pads().get(0).y());
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    // Nothing pulls there: above the pad, a slow drift downward, and the nose turned up.
    boolean[] above = {false, false};
    assertTrue(
        match.fly(
            flight -> {
              above[0] |= flight.distanceTo(pad.x(), pad.y() + 60) < 8;
              above[1] |= above[0] && flight.ship().velocityY() < -10;
              if (!above[0]) {
                flight.flyTo(pad.x(), pad.y() + 60, 200, 0);
              } else if (!above[1]) {
                flight.steer(0, -12, 0.3, false);
              } else {
                flight.turnTo(Math.PI / 2);
              }
            },
            30,
            () -> match.view().ship(0).landed()),
        "set down on the station's pad");
    assertTrue(match.fly(MissionRun.script(FILE), 175, () -> match.mission().over()));
    assertTrue(
        match.mission().won(),
        "won by the script from the station: lost at " + match.mission().seconds() + " s");
  }
}
