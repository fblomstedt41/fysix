package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.force2dev.fysix2.clientcore.internal.ShippedMatches;
import net.force2dev.fysix2.format.api.GateDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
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

  @Test
  @Krav("FX_R09.16")
  void aBombsBlastBehindTheShipIsNoMoonTheGateIsNotPassedOnIt() {
    GateDef gate = MissionScripts.gate(MissionRun.level(FILE), "fartporten");
    double asked = MissionScripts.goal(MissionRun.mission(FILE), "porten").minSpeed();
    // The mission review's shortcut H5 (docs/adr/0077): a bomb's blast pushes a ship, and that
    // push is not the engine's. The ship waits before the gate until the moon is on the far side
    // of its planet, starts for the gate, lets a bomb go ahead at low speed with the nose a little
    // off the line, burns past it at full thrust, and is thrown through the gate when the bomb
    // bursts behind it two seconds later.
    List<String> won = new ArrayList<>();
    int released = 0;
    for (double off : new double[] {4, 6, 8}) {
      for (double speed : new double[] {100, 120}) {
        MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
        double heading = Math.toRadians(off);
        int[] phase = {0};
        double[] nearest = {Double.MAX_VALUE};
        match.fly(
            flight -> {
              ShipState ship = flight.ship();
              BodyState moon = flight.body("Månen");
              nearest[0] = Math.min(nearest[0], flight.distanceTo(moon.x(), moon.y()));
              if (phase[0] == 0) {
                flight.flyTo(gate.x() - 800, gate.y(), 300, 0);
                boolean there = flight.distanceTo(gate.x() - 800, gate.y()) < 30;
                if (there && ship.speed() < 5 && moon.x() < 2000) {
                  phase[0] = 1;
                }
              } else if (phase[0] == 1) {
                if (flight.turnTo(0) < Math.toRadians(1)) {
                  flight.thrust();
                }
                phase[0] = ship.speed() >= speed ? 2 : 1;
              } else if (phase[0] == 2) {
                if (flight.turnTo(heading) < Math.toRadians(1)) {
                  flight.fireSecond();
                  phase[0] = 3;
                }
              } else {
                flight.turnTo(0);
                flight.thrust();
              }
            },
            120,
            () -> match.view().ship(0).x() > gate.x() + 50);
        released += match.told(SimEvent.Fired.class).size();
        if (match.mission().won()) {
          won.add(
              String.format(
                  Locale.ROOT,
                  "nose %.0f° off, bomb let go at %.0f e/s: through the gate at %.0f e/s, the moon"
                      + " never nearer than %.0f e",
                  off,
                  speed,
                  match.view().ship(0).speed(),
                  nearest[0]));
        } else {
          assertEquals(GoalStatus.State.PENDING, match.goal("porten").state());
          assertTrue(match.view().ship(0).speed() < asked, "too slow for the gate");
        }
      }
    }
    assertEquals(List.of(), won, "won on a bomb's blast, with the moon away");
    assertEquals(0, released, "the mission's ship carries no bomb to let go");
  }

  @Test
  @Krav("FX_R09.16")
  void neitherTheCannonsRecoilNorTheAfterburnerTakesTheShipThroughTheGateWithTheMoonAway() {
    GateDef gate = MissionScripts.gate(MissionRun.level(FILE), "fartporten");
    double asked = MissionScripts.goal(MissionRun.mission(FILE), "porten").minSpeed();
    double softCap = ShippedMatches.tuning(MissionRun.shipped()).value("speed.softCap");
    // Recoil: up to the engine's top speed straight for the gate with the moon away, then the
    // nose turned backward and the fire key held all the way through. A shot's push is not held
    // by the engine's limit, but in open space what is above it falls back.
    MissionRun.Match recoil = new MissionRun.Match(MissionRun.shipped(), FILE);
    boolean[] turned = {false};
    recoil.fly(
        flight -> {
          ShipState ship = flight.ship();
          turned[0] |= ship.speed() > softCap - 2;
          if (!turned[0]) {
            flight.flyTo(gate.x() + 600, gate.y(), 5000, 5000);
          } else {
            flight.turnTo(Math.atan2(-ship.velocityY(), -ship.velocityX()));
            flight.fire();
          }
        },
        40,
        () -> recoil.view().ship(0).x() > gate.x() + 50);
    ShipState through = recoil.view().ship(0);
    assertTrue(through.x() > gate.x() + 50 && Math.abs(through.y() - gate.y()) < gate.width() / 2);
    assertTrue(recoil.told(SimEvent.Fired.class).size() > 20, "the cannon fired all the way");
    assertTrue(
        through.speed() > softCap && through.speed() < asked - 30,
        "on the cannon's recoil the ship came through at " + through.speed());
    assertEquals(GoalStatus.State.PENDING, recoil.goal("porten").state());

    // The afterburner: pressed anew for burst after burst, straight for the gate. It is the
    // engine doubled, and the engine's limit holds it.
    MissionRun.Match burner = new MissionRun.Match(MissionRun.shipped(), FILE);
    double[] fastest = {0};
    int[] bursts = {0};
    burner.fly(
        flight -> {
          fastest[0] = Math.max(fastest[0], flight.ship().speed());
          bursts[0] += flight.view().status(0).afterburner() ? 1 : 0;
          flight.flyTo(gate.x() + 600, gate.y(), 5000, 5000);
          flight.afterburner();
        },
        40,
        () -> burner.view().ship(0).x() > gate.x() + 50);
    assertTrue(burner.view().ship(0).x() > gate.x() + 50, "through the gate's line");
    assertTrue(bursts[0] > 300, "the afterburner burned for " + bursts[0] + " frames");
    assertTrue(fastest[0] < asked - 30, "with the afterburner as fast as " + fastest[0]);
    assertEquals(GoalStatus.State.PENDING, burner.goal("porten").state());
  }
}
