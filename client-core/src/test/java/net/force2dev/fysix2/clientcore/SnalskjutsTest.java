package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.ShipState;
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
}
