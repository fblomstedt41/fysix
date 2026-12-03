package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.force2dev.fysix2.format.api.CargoDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The shipped mission Budet (docs/adr/0073, the idea table of chapter 9): a fragile cargo carried
 * on the tether from one station to another, past a planet.
 */
class BudetTest {

  static final String FILE = "missions/budet.json";

  @Test
  @Krav({"FX_R09.16", "FX_R01.09"})
  void budetIsWonFromTheMenuWithTheCargoCarriedOnTheTetherPastThePlanet() {
    double[] nearest = {Double.MAX_VALUE};
    boolean[] carried = {false};
    MissionRun.Result result =
        MissionRun.fromMenu(
            FILE,
            MissionRun.script(FILE),
            180,
            session -> {
              BodyState planet = session.view().body(0);
              if (!session.view().tethers().isEmpty()) {
                carried[0] = true;
                nearest[0] =
                    Math.min(
                        nearest[0],
                        Math.hypot(
                            session.view().ship(0).x() - planet.x(),
                            session.view().ship(0).y() - planet.y()));
              }
            });
    assertTrue(result.won(), result.told());
    assertEquals("Budet: uppdraget klart", result.title());
    assertTrue(carried[0], "the cargo hung on the tether");
    BodyState planet = new MissionRun.Match(MissionRun.shipped(), FILE).view().body(0);
    assertTrue(
        nearest[0] < planet.range(),
        "carried through the planet's pull, " + nearest[0] + " from its centre at the nearest");
    assertEquals(GoalStatus.State.DONE, result.goal("budet"));
    assertEquals(
        GoalStatus.State.DONE, result.goal("helt"), "the optional goal: without a scratch");
    // The scripted pilot's run: 3 stars (41 s, 6.5 units of fuel, no damage).
    assertEquals(3, result.stars(), result.told());
    assertEquals(3, result.kept());
  }

  @Test
  @Krav("FX_R09.16")
  void theCargoIsFragileThrownAtThePlanetItBreaksAndTheMissionIsLost() {
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    LevelDef level = MissionRun.level(FILE);
    MissionDef mission = MissionRun.mission(FILE);
    CargoDef box = level.cargo().get(0);
    assertTrue(box.fragility() > 1, "more fragile than a ship's hull");
    assertTrue(MissionScripts.goal(mission, "budet").maxDamage() > 0);
    BodyState planet = match.view().body(0);
    MissionPilot script = MissionRun.script(FILE);
    // The script hooks the box; then a rough pilot dives at the planet with it at full thrust and
    // lets go of it just above the ground.
    boolean[] let = {false};
    assertTrue(
        match.fly(
            flight -> {
              boolean held = !flight.view().tethers().isEmpty();
              if (!held && !let[0]) {
                script.fly(flight);
                return;
              }
              flight.push(
                  planet.x() - flight.ship().x(), planet.y() - flight.ship().y(), Flight.ROUGH);
              if (held && flight.distanceTo(planet.x(), planet.y()) < planet.radius() + 350) {
                flight.tether();
                let[0] = true;
              }
            },
            mission.timeLimit() + 5,
            () -> match.mission().over()),
        "the mission ended");
    assertTrue(let[0], "the box was let go of above the planet, at speed");
    assertFalse(match.mission().won());
    assertEquals(GoalStatus.State.FAILED, match.goal("budet").state(), "the box took too much");
  }

  @Test
  @Krav("FX_R09.16")
  void aCargoLeftShortOfTheStationIsNotDeliveredAndCanBeFetchedAgain() {
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    MissionPilot script = MissionRun.script(FILE);
    // Hooked, carried a little way, and let go of in open space: not delivered.
    boolean[] let = {false};
    match.fly(
        flight -> {
          boolean held = !flight.view().tethers().isEmpty();
          if (held && flight.ship().x() > 1500 && !let[0]) {
            flight.tether();
            let[0] = true;
          } else if (!let[0]) {
            script.fly(flight);
          }
        },
        60,
        () -> let[0] && match.view().tethers().isEmpty());
    assertTrue(let[0] && match.view().tethers().isEmpty(), "let go of on the way");
    assertEquals(GoalStatus.State.PENDING, match.goal("budet").state());
    FreeBodyState box = MissionScripts.object(match.view(), "lådan");
    assertNotNull(box, "the box is still in the world");
    // The script fetches it where it drifts, or where it is put back, and delivers it.
    assertTrue(match.fly(script, 170, () -> match.mission().over()));
    assertTrue(match.mission().won(), "fetched again and delivered");
  }
}
