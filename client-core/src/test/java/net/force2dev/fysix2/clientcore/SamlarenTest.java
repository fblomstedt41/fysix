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
    // The scripted pilot's run: 3 stars (39 s, 8 units of fuel, no damage).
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

    // Flown: a pilot who flies to a crystal to stop there, as at a pad, takes it and then sinks:
    // each crystal costs a ship, and the lives run out before the crystals do.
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
    int lost = match.told(SimEvent.Destroyed.class).size();
    assertEquals(mission.start().lives(), lost, "every life was lost to the giant");
    assertTrue(
        held(match.view(), level) < asked,
        "with " + held(match.view(), level) + " crystals of " + asked);
    assertTrue(match.mission().seconds() < mission.timeLimit() - 1, "before the clock");
  }

  @Test
  @Krav("FX_R09.16")
  void aShipLostToTheGiantComesBackWithItsCrystalsAndOneThatKeepsAwayLosesByTheClock() {
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    LevelDef level = MissionRun.level(FILE);
    MissionDef mission = MissionRun.mission(FILE);
    BodyState giant = match.view().body(0);
    MissionPilot script = MissionRun.script(FILE);
    // The script takes three crystals, and then the ship dives into the giant.
    boolean[] dive = {false};
    assertTrue(
        match.fly(
            flight -> {
              dive[0] |= held(flight.view(), level) >= 3;
              if (!dive[0]) {
                script.fly(flight);
              } else if (flight.flying()) {
                flight.push(
                    giant.x() - flight.ship().x(), giant.y() - flight.ship().y(), Flight.ROUGH);
              }
            },
            90,
            () -> !match.told(SimEvent.Destroyed.class).isEmpty()),
        "the ship was lost");
    int kept = held(match.view(), level);
    assertTrue(kept >= 3, "the crystals taken are still held: " + kept);
    assertFalse(match.mission().over(), "a life lost is not the mission lost");
    // The script goes on with the next ship, and brings the crystals home.
    assertTrue(match.fly(script, mission.timeLimit(), () -> match.mission().over()));
    assertTrue(match.mission().won(), "won with the second ship");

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
