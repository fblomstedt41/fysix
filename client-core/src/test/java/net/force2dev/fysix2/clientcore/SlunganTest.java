package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.force2dev.fysix2.clientcore.internal.ShippedMatches;
import net.force2dev.fysix2.format.api.GateDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The shipped mission Slungan (docs/adr/0073, the idea table of chapter 9): a gate that asks for
 * more speed than the engine gives, and a moon to get it from.
 */
class SlunganTest {

  static final String FILE = "missions/slungan.json";

  @Test
  @Krav({"FX_R09.16", "FX_R01.09"})
  void slunganIsWonFromTheMenuByASlingPastTheMoon() {
    MissionRun.Result result = MissionRun.fromMenu(FILE, 240);
    assertTrue(result.won(), result.told());
    assertEquals("Slungan: uppdraget klart", result.title());
    assertEquals(GoalStatus.State.DONE, result.goal("porten"));
    assertEquals(
        GoalStatus.State.DONE, result.goal("slungan"), "the optional goal: a sling past the moon");
    // The scripted pilot's run: 3 stars (22 s, 11 units of fuel, no damage).
    assertEquals(3, result.stars(), result.told());
    assertEquals(3, result.kept());
  }

  @Test
  @Krav("FX_R09.16")
  void theGateAsksForMoreSpeedThanTheEngineGivesAloneOrWithThePlanetAndTheMoonGivesIt() {
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    MissionDef mission = MissionRun.mission(FILE);
    GateDef gate = MissionScripts.gate(MissionRun.level(FILE), "fartporten");
    double asked = MissionScripts.goal(mission, "porten").minSpeed();
    double softCap = ShippedMatches.tuning(MissionRun.shipped()).value("speed.softCap");
    assertTrue(asked > softCap, "more than the engine's own top speed in open space");
    // The planet the moon circles cannot give it either: the engine can take a ship to its top
    // speed plus the escape speed where it is, and what is left of that once the ship is out of
    // the planet's pull is, at the most, this (FX_R04.15).
    BodyState planet = match.view().body(0);
    assertEquals("Fyrklotet", planet.id());
    double escape = match.view().escapeSpeedAt(planet.x() + planet.radius(), planet.y());
    double withThePlanet = Math.sqrt(softCap * softCap + 2 * softCap * escape);
    assertTrue(
        asked > withThePlanet + 15,
        "the gate asks " + asked + "; the planet's pull gives " + withThePlanet + " at the most");

    // Flown: straight for the gate at full thrust while the moon is away, past the planet.
    double[] fastest = {0};
    match.fly(
        flight -> {
          fastest[0] = Math.max(fastest[0], flight.ship().speed());
          flight.flyTo(gate.x() + 600, gate.y(), 5000, 5000);
        },
        40,
        () -> match.view().ship(0).x() > gate.x() + 50);
    ShipState through = match.view().ship(0);
    assertTrue(through.x() > gate.x() + 50, "through the gate's line");
    assertTrue(Math.abs(through.y() - gate.y()) < gate.width() / 2, "within the gate");
    assertTrue(fastest[0] >= softCap - 1 && fastest[0] < asked, "as fast as " + fastest[0]);
    assertEquals(GoalStatus.State.PENDING, match.goal("porten").state(), "too slow for the gate");
    assertFalse(match.mission().over());

    // And the script, which waits for the moon, comes through at the gate's speed.
    MissionRun.Match slung = new MissionRun.Match(MissionRun.shipped(), FILE);
    double[] best = {0};
    MissionPilot script = MissionRun.script(FILE);
    slung.fly(
        flight -> {
          best[0] = Math.max(best[0], flight.ship().speed());
          script.fly(flight);
        },
        240,
        () -> false);
    assertTrue(slung.mission().won());
    assertTrue(best[0] > asked + 40, "past the moon the ship reached " + best[0]);
  }

  @Test
  @Krav("FX_R09.16")
  void aGateMissedIsNoLockTheMoonComesRoundAgainAndTheClockEndsItOtherwise() {
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    MissionDef mission = MissionRun.mission(FILE);
    GateDef gate = MissionScripts.gate(MissionRun.level(FILE), "fartporten");
    assertTrue(mission.timeLimit() > 0, "the mission has a clock");
    // A first try too slow: straight through the gate with the moon away.
    match.fly(
        flight -> flight.flyTo(gate.x() + 600, gate.y(), 5000, 5000),
        40,
        () -> match.view().ship(0).x() > gate.x() + 50);
    assertEquals(GoalStatus.State.PENDING, match.goal("porten").state());
    // The script flies back to the start, waits for the moon's next lap, and wins.
    assertTrue(match.fly(MissionRun.script(FILE), 240, () -> match.mission().over()));
    assertTrue(match.mission().won(), "won on a later lap of the moon");

    // A player who does nothing loses when the time is up: the mission never hangs.
    MissionRun.Match idle = new MissionRun.Match(MissionRun.shipped(), FILE);
    assertTrue(idle.fly(flight -> {}, mission.timeLimit() + 5, () -> idle.mission().over()));
    assertFalse(idle.mission().won());
  }
}
