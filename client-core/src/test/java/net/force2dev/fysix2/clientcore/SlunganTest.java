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

  @Test
  @Krav("FX_R09.16")
  void theClockGivesThreePassesOfTheMoonAScriptHeldBackPastTheSecondStillWinsOnTheThird() {
    MissionDef mission = MissionRun.mission(FILE);
    // The second mission review's M2 (docs/adr/0077, addendum): the clock allowed exactly two
    // passes of the moon, 9.2 s before it ran out; one mistake, and the second was the clock.
    // The script held back, with no key, until it takes the first pass, the second or the third.
    List<String> runs = new ArrayList<>();
    double before = -60;
    int stars = MissionDef.MOST_STARS;
    for (double held : new double[] {0, 40, 110}) {
      MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
      MissionPilot script = MissionRun.script(FILE);
      match.fly(
          flight -> {
            if (match.mission().seconds() >= held) {
              script.fly(flight);
            }
          },
          mission.timeLimit() + 5,
          () -> match.mission().over());
      String told =
          String.format(
              Locale.ROOT,
              "held back %.0f s: %s at %.1f s with %d stars",
              held,
              match.mission().won() ? "won" : "lost",
              match.mission().seconds(),
              match.mission().stars());
      runs.add(told);
      assertTrue(match.mission().won(), told + "; all: " + runs);
      assertTrue(match.mission().seconds() > before + 60, "a later pass: " + runs);
      assertTrue(match.mission().stars() <= stars, "no more stars for a later pass: " + runs);
      before = match.mission().seconds();
      stars = match.mission().stars();
    }
    assertTrue(before < mission.timeLimit() - 5, "the third pass is inside the clock: " + runs);
  }

  @Test
  @Krav("FX_R09.16")
  void aShipStandingOnTheMoonIsToldThatTheAfterburnerLiftsItAndItDoes() {
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    // The second mission review's M1: a ship landed on the moon, without the afterburner, stood
    // to the clock, and only the briefing said how to get off. Landed on the moon's near side.
    assertTrue(
        match.fly(
            flight -> {
              BodyState moon = flight.body("Månen");
              flight.land(
                  moon.id(),
                  Math.atan2(flight.ship().y() - moon.y(), flight.ship().x() - moon.x()));
            },
            60,
            () -> match.view().ship(0).landed()),
        "landed on the moon");
    long landed = match.simulation.tick();
    // A few seconds of no key: the ship stands, and the board tells it how to get off.
    assertTrue(
        match.fly(
            flight -> {},
            6,
            () ->
                match.told(SimEvent.MissionText.class).stream()
                    .anyMatch(text -> text.id().equals("månen"))),
        "the board told of the afterburner; the texts told: "
            + match.told(SimEvent.MissionText.class).stream()
                .map(SimEvent.MissionText::id)
                .toList());
    SimEvent.MissionText told =
        match.told(SimEvent.MissionText.class).stream()
            .filter(text -> text.id().equals("månen"))
            .findFirst()
            .orElseThrow();
    double after = (told.tick() - landed) / 120.0;
    assertTrue(after >= 2.5 && after <= 4, "told " + after + " s after the landing");
    assertTrue(match.view().ship(0).landed(), "the ship still stands on the moon");
    assertTrue(told.text().contains("efterbrännaren"), told.text());
    // As the text says: the afterburner, pressed anew for each burst, lifts it off.
    double start = match.mission().seconds();
    assertTrue(
        match.fly(
            flight -> {
              BodyState moon = flight.body("Månen");
              double out = Math.atan2(flight.ship().y() - moon.y(), flight.ship().x() - moon.x());
              if (flight.turnTo(out) < Flight.ROUGH) {
                flight.thrust();
                flight.afterburner();
              }
            },
            10,
            () -> {
              BodyState moon = match.view().body(1);
              return Math.hypot(
                      match.view().ship(0).x() - moon.x(), match.view().ship(0).y() - moon.y())
                  > moon.range();
            }),
        "out of the moon's pull on the afterburner");
    assertTrue(match.mission().seconds() - start < 5, "in " + (match.mission().seconds() - start));
  }

  @Test
  @Krav("FX_R09.16")
  void aPilotWhoTapsTheEngineOnTheMoonSeesTheMoonsTextTypedOutWholeOnTheBoard() {
    // The third mission review's D5 (docs/adr/0077, third addendum): the engine lets a landed ship
    // go, and it lands again when the engine stops, so each tap of the engine on the moon was a
    // new landing, and the moon's text was started again at each and never typed out. From the
    // menu: landed on the moon, then the engine pressed outward for a third of each second for
    // 25 s, the board read every frame; then off the moon on the afterburner, and the script.
    String moonText =
        MissionRun.mission(FILE).texts().stream()
            .filter(text -> text.id().equals("månen"))
            .findFirst()
            .orElseThrow()
            .text();
    int[] frames = {0, 0};
    int[] phase = {0};
    MissionPilot script = MissionRun.script(FILE);
    MissionPilot pilot =
        flight -> {
          if (!flight.flying()) {
            return;
          }
          BodyState moon = flight.body("Månen");
          double out = Math.atan2(flight.ship().y() - moon.y(), flight.ship().x() - moon.x());
          if (phase[0] == 0 && flight.land(moon.id(), out)) {
            phase[0] = 1;
          }
          if (phase[0] == 1) {
            frames[0]++;
            if (frames[0] % 60 < 20) {
              flight.turnTo(out);
              flight.thrust();
            }
            if (frames[0] >= 25 * 60) {
              phase[0] = 2;
            }
          } else if (phase[0] == 2) {
            if (Math.hypot(flight.ship().x() - moon.x(), flight.ship().y() - moon.y())
                > moon.range()) {
              phase[0] = 3;
            } else if (flight.turnTo(out) < Flight.ROUGH) {
              flight.thrust();
              flight.afterburner();
            }
          } else if (phase[0] == 3) {
            script.fly(flight);
          }
        };
    int[] landings = {0};
    boolean[] standing = {false};
    int[] whole = {0};
    List<String> begun = new ArrayList<>();
    MissionRun.fromMenu(
        FILE,
        pilot,
        200,
        session -> {
          boolean landed = session.view().ship(0).landed();
          if (phase[0] == 1 && landed && !standing[0]) {
            landings[0]++;
          }
          standing[0] = landed;
          String shown = MissionRun.board(session);
          if (phase[0] >= 1 && phase[0] <= 2 && moonText.startsWith(shown) && !shown.isEmpty()) {
            if (shown.equals(moonText)) {
              whole[0]++;
            } else if (begun.isEmpty() || shown.length() < begun.getLast().length()) {
              begun.add(shown);
            } else {
              begun.set(begun.size() - 1, shown);
            }
          }
        });
    assertTrue(landings[0] >= 20, "the taps land the ship again and again: " + landings[0]);
    assertTrue(
        whole[0] >= 10 * 60,
        String.format(
            Locale.ROOT,
            "the moon's text stood whole on the board for %.2f s of the %d landings; it was begun"
                + " %d times, the longest part shown: %s",
            whole[0] / 60.0,
            landings[0],
            begun.size(),
            begun.stream().max((a, b) -> a.length() - b.length()).orElse("")));
  }
}
