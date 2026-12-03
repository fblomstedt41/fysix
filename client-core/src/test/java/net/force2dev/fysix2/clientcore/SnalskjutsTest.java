package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.PredictedPath;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The shipped mission Snålskjuts (docs/adr/0073, the idea table of chapter 9): into the lane at a
 * speed, on almost no fuel. The same fuel gives more speed burnt near the giant than far from it.
 */
class SnalskjutsTest {

  static final String FILE = "missions/snalskjuts.json";

  @Test
  @Krav({"FX_R09.16", "FX_R01.09"})
  void snalskjutsIsWonFromTheMenuOnTheFuelItAllows() {
    MissionRun.Result result = MissionRun.fromMenu(FILE, 150);
    assertTrue(result.won(), result.told());
    assertEquals("Snålskjuts: uppdraget klart", result.title());
    MissionDef.Goal lane = MissionScripts.goal(MissionRun.mission(FILE), "leden");
    assertTrue(result.fuel() <= lane.fuelLimit(), result.told());
    assertEquals(
        GoalStatus.State.DONE, result.goal("svängen"), "the optional goal: round the giant");
    // The scripted pilot's run: 3 stars (35 s, 2.4 units of fuel, no damage).
    assertEquals(3, result.stars(), result.told());
    assertEquals(3, result.kept());
  }

  @Test
  @Krav("FX_R09.16")
  void allTheFuelBurntStraightForTheLaneComesThereTooSlowAndTheMissionEndsLost() {
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    MissionDef mission = MissionRun.mission(FILE);
    LevelDef level = MissionRun.level(FILE);
    MissionDef.Goal lane = MissionScripts.goal(mission, "leden");
    ZoneDef zone = MissionScripts.zone(level, "fyrleden");
    // What the goal lets the ship burn gives less speed than the lane asks for, wherever it is
    // burnt with nothing to help it.
    double gives = lane.fuelLimit() * match.view().status(0).acceleration();
    assertTrue(gives < lane.minSpeed(), "the fuel gives " + gives + " of " + lane.minSpeed());

    // Flown: the nose at the lane, and the engine on until the fuel allowed is nearly burnt.
    match.fly(
        flight -> {
          if (flight.turnTo(Math.PI / 2) < Flight.EXACT
              && flight.view().mission().fuel() < lane.fuelLimit() - 0.1) {
            flight.push(0, flight.engine(), Flight.EXACT);
          }
        },
        mission.timeLimit(),
        () -> MissionScripts.inside(zone, match.view().ship(0).x(), match.view().ship(0).y()));
    ShipState there = match.view().ship(0);
    if (MissionScripts.inside(zone, there.x(), there.y())) {
      assertTrue(there.speed() < lane.minSpeed(), "in the lane at " + there.speed());
    }
    assertEquals(GoalStatus.State.PENDING, match.goal("leden").state(), "too slow for the lane");
    // No lock: the clock ends the mission, lost.
    assertTrue(mission.timeLimit() > 0);
    assertTrue(match.fly(flight -> {}, mission.timeLimit() + 5, () -> match.mission().over()));
    assertFalse(match.mission().won());
  }

  @Test
  @Krav("FX_R09.16")
  void burningMoreThanTheGoalAllowsLosesTheMission() {
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    MissionDef.Goal lane = MissionScripts.goal(MissionRun.mission(FILE), "leden");
    assertTrue(
        match.fly(
            flight -> flight.push(0, flight.engine(), Flight.ROUGH),
            30,
            () -> match.mission().over()));
    assertFalse(match.mission().won());
    assertEquals(GoalStatus.State.FAILED, match.goal("leden").state());
    assertTrue(
        match.mission().fuel() > lane.fuelLimit()
            && match.mission().fuel() < lane.fuelLimit() + 0.1,
        "lost as the fuel allowed ran out: " + match.mission().fuel());
  }

  @Test
  @Krav("FX_R09.16")
  void theCannonsRecoilIsNoWayRoundTheFuelLimitWithTheFuelBurntFirstOrWithNoneBurntAtAll() {
    MissionDef mission = MissionRun.mission(FILE);
    MissionDef.Goal lane = MissionScripts.goal(mission, "leden");
    // The mission review's shortcut H1 (docs/adr/0077): a shot pushes the ship back, burns no
    // fuel, and is not the engine, so nothing held it to the engine's top speed. First: all the
    // fuel allowed burnt straight for the lane, then the nose against the flight and the fire
    // key held all the way.
    MissionRun.Match burnt = new MissionRun.Match(MissionRun.shipped(), FILE);
    double[] fastest = {0};
    burnt.fly(
        flight -> {
          ShipState ship = flight.ship();
          fastest[0] = Math.max(fastest[0], ship.speed());
          if (flight.view().mission().fuel() < lane.fuelLimit() - 0.1) {
            if (flight.turnTo(Math.PI / 2) < Flight.EXACT) {
              flight.push(0, flight.engine(), Flight.EXACT);
            }
          } else if (ship.speed() > 1) {
            flight.turnTo(Math.atan2(-ship.velocityY(), -ship.velocityX()));
            flight.fire();
          }
        },
        mission.timeLimit() + 5,
        () -> burnt.mission().over());
    String first =
        told(burnt) + ", as fast as " + Math.round(fastest[0]) + " e/s, the fuel burnt first";

    // And with no fuel burnt at all: the fire key held with the nose north until the path ahead
    // clears the giant by half its radius, then the nose against the flight and the key held.
    MissionRun.Match dry = new MissionRun.Match(MissionRun.shipped(), FILE);
    boolean[] clear = {false};
    dry.fly(
        flight -> {
          ShipState ship = flight.ship();
          BodyState giant = flight.body("Jätten");
          if (!clear[0]) {
            PredictedPath path =
                flight
                    .view()
                    .predictPath(ship.x(), ship.y(), ship.velocityX(), ship.velocityY(), 45, 450);
            double nearest = path.endsOn().isEmpty() ? Double.MAX_VALUE : 0;
            for (Vec2 point : path.points()) {
              nearest = Math.min(nearest, Math.hypot(point.x() - giant.x(), point.y() - giant.y()));
            }
            clear[0] = nearest > giant.radius() * 1.5;
            flight.turnTo(Math.PI / 2);
          } else if (ship.speed() > 1) {
            flight.turnTo(Math.atan2(-ship.velocityY(), -ship.velocityX()));
          }
          flight.fire();
        },
        mission.timeLimit() + 5,
        () -> dry.mission().over());
    String second = told(dry) + ", no fuel burnt";
    assertEquals(
        List.of(false, false),
        List.of(burnt.mission().won(), dry.mission().won()),
        "won on the cannon's recoil: " + first + "; " + second);
    assertEquals(List.of(), burnt.told(SimEvent.Fired.class), "no weapon fires on this level");
    assertEquals(List.of(), dry.told(SimEvent.Fired.class), "no weapon fires on this level");
  }

  /** How a match stands, in a line. */
  private static String told(MissionRun.Match match) {
    return String.format(
        Locale.ROOT,
        "%s at %.1f s with %d stars, fuel %.2f, %d shots",
        match.mission().won() ? "won" : match.mission().over() ? "lost" : "going on",
        match.mission().seconds(),
        match.mission().stars(),
        match.mission().fuel(),
        match.told(SimEvent.Fired.class).size());
  }
}
