package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.force2dev.fysix2.clientcore.internal.ShippedMatches;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.PickupDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The shipped mission Samlaren (docs/adr/0075, the idea table of chapter 9): crystals in a ring
 * close round a gas giant, where it pulls harder than the engine gives. Only an orbit holds the
 * ship up there.
 */
class SamlarenTest {

  static final String FILE = "missions/samlaren.json";

  /** The crystals the ship holds: those gone from where the level put them. */
  private static int held(WorldView view, LevelDef level) {
    return level.pickups().size() - view.pickups().size();
  }

  /** What last hurt the player's ship. */
  private static SimEvent.DamageCause lastDamage(MissionRun.Match match) {
    SimEvent.DamageCause cause = null;
    for (SimEvent.Damaged damage : match.told(SimEvent.Damaged.class)) {
      cause = damage.slot() == 0 ? damage.cause() : cause;
    }
    return cause;
  }

  @Test
  @Krav("FX_R09.16")
  void samlarenIsWonFromTheMenuByAnOrbitThroughTheRingOfCrystals() {
    double softCap = ShippedMatches.tuning(MissionRun.shipped()).value("speed.softCap");
    LevelDef level = MissionRun.level(FILE);
    double[] fastest = {0};
    double[] deepest = {Double.MAX_VALUE};
    int[] most = {0};
    MissionRun.Result result =
        MissionRun.fromMenu(
            FILE,
            MissionRun.script(FILE),
            180,
            session -> {
              WorldView view = session.view();
              BodyState giant = view.body(0);
              ShipState ship = view.ship(0);
              fastest[0] = Math.max(fastest[0], ship.speed());
              deepest[0] =
                  Math.min(deepest[0], Math.hypot(ship.x() - giant.x(), ship.y() - giant.y()));
              most[0] = Math.max(most[0], held(view, level));
            });
    assertTrue(result.won(), result.told());
    assertEquals("Samlaren: uppdraget klart", result.title());
    assertEquals(GoalStatus.State.DONE, result.goal("kristallerna"));
    assertEquals(
        GoalStatus.State.DONE, result.goal("varvet"), "the optional goal: a lap round the giant");
    MissionDef.Goal asked = MissionScripts.goal(MissionRun.mission(FILE), "kristallerna");
    assertTrue(most[0] >= asked.count(), "it held " + most[0] + " crystals");
    assertTrue(fastest[0] > softCap + 20, "faster than the engine gives alone: " + fastest[0]);
    BodyDef giant = MissionScripts.body(level, "Dimjätten");
    double top = 0;
    for (Point corner : MissionScripts.zone(level, "atmosfären").points()) {
      top = Math.max(top, Math.hypot(corner.x() - giant.x(), corner.y() - giant.y()));
    }
    assertTrue(top > giant.radius(), "the atmosphere lies over the ground");
    assertTrue(deepest[0] > top, "and never down in the atmosphere: " + deepest[0]);
    // The scripted pilot's run: 3 stars (41 s, 8.5 units of fuel, no damage).
    assertEquals(3, result.stars(), result.told());
    assertEquals(3, result.kept());
  }

  @Test
  @Krav("FX_R09.16")
  void atTheRingTheGiantPullsHarderThanTheEngineGivesAndStoppingForACrystalCostsTheShip() {
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    LevelDef level = MissionRun.level(FILE);
    MissionDef mission = MissionRun.mission(FILE);
    BodyState giant = match.view().body(0);
    double softCap = ShippedMatches.tuning(MissionRun.shipped()).value("speed.softCap");
    double engine = match.view().status(0).acceleration();
    int asked = MissionScripts.goal(mission, "kristallerna").count();
    // Worked out from the level and the tuning in force, for every crystal: where it lies the
    // giant pulls harder than the engine gives, so no ship can stop or hover there; and the speed
    // that the pull bends into a circle there is more than the engine reaches in open space.
    for (PickupDef crystal : level.pickups()) {
      double pull = match.view().pullFrom(0, crystal.x(), crystal.y());
      double radius = Math.hypot(crystal.x() - giant.x(), crystal.y() - giant.y());
      assertTrue(
          pull > engine + 10,
          crystal.id() + ": the giant pulls " + pull + " and the engine gives " + engine);
      assertTrue(
          Math.sqrt(pull * radius) > softCap,
          crystal.id() + ": the orbit there goes at " + Math.sqrt(pull * radius));
    }
    assertTrue(level.pickups().size() >= asked + 4, "more crystals than the goal asks for");
    assertTrue(mission.start().lives() < asked, "fewer lives than crystals to fetch");
    // The base is where the ship can stay: the pull there is a fraction of the engine.
    ZoneDef base = MissionScripts.zone(level, "basen");
    assertTrue(
        match.view().pullFrom(0, base.points().get(0).x(), base.points().get(0).y()) < engine / 4);

    // Flown: a pilot who flies to a crystal to stop there, as at a pad, takes it and then sinks,
    // and a ship lost with a crystal on board is the mission lost.
    assertTrue(
        match.fly(
            flight -> {
              PickupDef nearest = null;
              for (PickupDef crystal : flight.view().pickups()) {
                if (nearest == null
                    || flight.distanceTo(crystal.x(), crystal.y())
                        < flight.distanceTo(nearest.x(), nearest.y())) {
                  nearest = crystal;
                }
              }
              if (flight.flying() && nearest != null) {
                flight.flyTo(nearest.x(), nearest.y(), 300, 0);
              }
            },
            mission.timeLimit() + 5,
            () -> match.mission().over()),
        "the mission ended");
    assertFalse(match.mission().won());
    assertEquals(1, match.told(SimEvent.Destroyed.class).size(), "the ship was lost to the giant");
    assertEquals(SimEvent.DamageCause.ZONE, lastDamage(match), "in its atmosphere");
    assertTrue(
        held(match.view(), level) > 0 && held(match.view(), level) < asked,
        "with " + held(match.view(), level) + " crystals of " + asked);
    assertTrue(match.mission().seconds() < mission.timeLimit() - 1, "before the clock");
  }

  @Test
  @Krav("FX_R09.16")
  void aShipTakenByTheGiantWithTheCrystalsOnBoardIsNoWayHomeTheMissionIsLost() {
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    LevelDef level = MissionRun.level(FILE);
    int asked = MissionScripts.goal(MissionRun.mission(FILE), "kristallerna").count();
    MissionPilot script = MissionRun.script(FILE);
    // The mission review's defect B2 (docs/adr/0077): a ship that was lost came back at the base
    // with what it had taken, so the way out of the ring, the hardest part, could be left out.
    // The script's orbit until the ship holds what the goal asks for, and then the brake's key
    // and nothing else: the ship sinks into the giant.
    boolean[] full = {false};
    assertTrue(
        match.fly(
            flight -> {
              full[0] |= held(flight.view(), level) >= asked;
              if (!full[0]) {
                script.fly(flight);
              } else {
                flight.brake();
              }
            },
            90,
            () -> match.mission().over()),
        "the mission ended");
    String told =
        (match.mission().won() ? "won" : "lost")
            + " at "
            + match.mission().seconds()
            + " s with "
            + match.mission().stars()
            + " stars, "
            + held(match.view(), level)
            + " crystals taken, "
            + match.told(SimEvent.Destroyed.class).size()
            + " ships lost, "
            + match.view().status(0).lives()
            + " lives left";
    assertTrue(full[0], "the ship held the crystals: " + told);
    assertEquals(1, match.told(SimEvent.Destroyed.class).size(), told);
    assertFalse(match.mission().won(), "won by a ship the giant took: " + told);
    assertEquals(GoalStatus.State.PENDING, match.goal("kristallerna").state(), told);
    assertTrue(match.mission().over(), "the mission is over: " + told);
    // What the player is told then is the summary (the second mission review's M11, docs/adr/0077,
    // addendum): it names the rule that lost the mission. The briefing no longer says that a ship
    // that stops at the ring stays in the atmosphere: the atmosphere takes it.
    MissionDef mission = MissionRun.mission(FILE);
    assertTrue(mission.summaryLost().contains("kristaller ombord"), mission.summaryLost());
    assertFalse(mission.briefing().contains("blir kvar"), mission.briefing());
  }

  @Test
  @Krav("FX_R09.16")
  void anEmptyShipLostComesBackOneLostWithCrystalsEndsItAndOneThatKeepsAwayLosesByTheClock() {
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    LevelDef level = MissionRun.level(FILE);
    MissionDef mission = MissionRun.mission(FILE);
    BodyState giant = match.view().body(0);
    MissionPilot script = MissionRun.script(FILE);
    // A ship with nothing on board dives into the giant, between two crystals of the ring: a life
    // lost, and the mission goes on.
    double gap = Math.toRadians(168.75);
    double fromX = giant.x() + Math.cos(gap) * 2500;
    double fromY = giant.y() + Math.sin(gap) * 2500;
    boolean[] there = {false};
    assertTrue(
        match.fly(
            flight -> {
              there[0] |= flight.distanceTo(fromX, fromY) < 20 && flight.ship().speed() < 6;
              if (!there[0]) {
                flight.flyTo(fromX, fromY, 300, 0);
              } else if (flight.flying()) {
                flight.push(
                    giant.x() - flight.ship().x(), giant.y() - flight.ship().y(), Flight.EXACT);
              }
            },
            90,
            () -> !match.told(SimEvent.Destroyed.class).isEmpty()),
        "the ship was lost");
    assertEquals(0, held(match.view(), level), "it had taken nothing");
    assertFalse(match.mission().over(), "a life lost is not the mission lost");
    assertEquals(mission.start().lives() - 1, match.view().status(0).lives());
    // The script goes on with the next ship, and brings the crystals home.
    assertTrue(match.fly(script, mission.timeLimit(), () -> match.mission().over()));
    assertTrue(match.mission().won(), "won with the second ship");

    // The script takes three crystals, and then the ship dives into the giant: lost with crystals
    // on board, which ends the mission, with lives left.
    MissionRun.Match laden = new MissionRun.Match(MissionRun.shipped(), FILE);
    MissionPilot second = MissionRun.script(FILE);
    boolean[] dive = {false};
    assertTrue(
        laden.fly(
            flight -> {
              dive[0] |= held(flight.view(), level) >= 3;
              if (!dive[0]) {
                second.fly(flight);
              } else if (flight.flying()) {
                flight.push(
                    giant.x() - flight.ship().x(), giant.y() - flight.ship().y(), Flight.ROUGH);
              }
            },
            90,
            () -> laden.mission().over()),
        "the mission ended");
    assertEquals(1, laden.told(SimEvent.Destroyed.class).size(), "the ship was lost");
    assertFalse(laden.mission().won());
    assertTrue(laden.view().status(0).lives() > 0, "ended by the crystals lost, not by the lives");

    // A ship that has brought its crystals home and is lost on the next trip, empty, costs a
    // life only: what is at the base is safe.
    MissionRun.Match twice = new MissionRun.Match(MissionRun.shipped(), FILE);
    Point home = MissionScripts.middle(level, "basen");
    int[] trip = {0};
    twice.fly(
        flight -> {
          if (!flight.flying()) {
            return;
          }
          boolean atHome = flight.distanceTo(home.x(), home.y()) < 150;
          if (trip[0] == 0 && held(flight.view(), level) < 2) {
            flight.orbit(giant.id(), 1125);
          } else if (trip[0] == 0) {
            trip[0] = 1;
          } else if (trip[0] == 1) {
            // Out of the ring the way the script goes, and home with what is on board.
            if (flight.view().pullFrom(0, flight.ship().x(), flight.ship().y())
                > 0.5 * flight.engine()) {
              flight.orbit(giant.id(), flight.distanceTo(giant.x(), giant.y()) + 400);
            } else {
              flight.flyTo(home.x(), home.y(), 300, 0);
            }
            trip[0] = atHome ? 2 : 1;
          } else {
            flight.push(giant.x() - flight.ship().x(), giant.y() - flight.ship().y(), Flight.ROUGH);
          }
        },
        120,
        () -> twice.mission().over() || !twice.told(SimEvent.Destroyed.class).isEmpty());
    assertEquals(2, trip[0], "two crystals were brought home");
    assertTrue(twice.goal("kristallerna").amount() >= 2, "and count as brought");
    assertEquals(1, twice.told(SimEvent.Destroyed.class).size(), "the ship was lost after that");
    assertFalse(twice.mission().over(), "empty, so the mission goes on");

    // A pilot who keeps to a wide orbit, far above the ring, is never lost and fetches nothing:
    // the clock ends the mission, so it never hangs.
    MissionRun.Match wide = new MissionRun.Match(MissionRun.shipped(), FILE);
    assertTrue(mission.timeLimit() > 0, "the mission has a clock");
    assertTrue(
        wide.fly(
            flight -> flight.orbit(giant.id(), giant.range() * 0.6),
            mission.timeLimit() + 5,
            () -> wide.mission().over()));
    assertFalse(wide.mission().won());
    assertEquals(0, wide.told(SimEvent.Destroyed.class).size(), "no ship was lost");
    assertTrue(wide.mission().seconds() > mission.timeLimit() - 1, "ended by the clock");
  }
}
