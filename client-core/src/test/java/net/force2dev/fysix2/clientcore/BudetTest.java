package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.force2dev.fysix2.format.api.CargoDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.SimEvent;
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

  @Test
  @Krav("FX_R09.16")
  void theWayRoundOutsideThePlanetsPullIsClosedTheBoxIsCarriedWhereThePlanetPullsAtIt() {
    LevelDef level = MissionRun.level(FILE);
    Point over = MissionScripts.middle(level, "lossplatsen");
    ZoneDef drop = MissionScripts.zone(level, "lossplatsen");
    // The mission review's defect B4 (docs/adr/0077): the planet's pull ended 400 e short of the
    // field's north and south edges, and the box was carried round outside it with three stars.
    // Hooked as the script hooks it, and then by way of the field's north side, and its south.
    List<String> won = new ArrayList<>();
    for (double y : new double[] {level.height() - 270, 270}) {
      MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
      BodyState planet = match.view().body(0);
      MissionPilot script = MissionRun.script(FILE);
      double[][] way = {{1700, y}, {4700, y}, {over.x(), over.y()}};
      int[] leg = {0};
      double[] pull = {0};
      match.fly(
          flight -> {
            FreeBodyState box = MissionScripts.object(flight.view(), "lådan");
            if (!flight.flying() || box == null || !flight.holds("lådan")) {
              script.fly(flight);
              return;
            }
            pull[0] = Math.max(pull[0], flight.view().pullFrom(0, box.x(), box.y()));
            double[] to = way[leg[0]];
            boolean last = leg[0] == way.length - 1;
            flight.flyTo(to[0], to[1], 150, last ? 0 : 150);
            if (!last && flight.distanceTo(to[0], to[1]) < 80) {
              leg[0]++;
            } else if (last
                && MissionScripts.inside(drop, box.x(), box.y())
                && flight.ship().speed() < 15
                && Math.hypot(box.velocityX(), box.velocityY()) < 40) {
              flight.tether();
            }
          },
          MissionRun.mission(FILE).timeLimit() + 5,
          () -> match.mission().over() || match.view().status(0).lives() < 3);
      String told =
          String.format(
              Locale.ROOT,
              "by y %.0f: %s at %.1f s with %d stars, the most pull on the box %.2f e/s², %d ships"
                  + " lost, leg %d",
              y,
              match.mission().won() ? "won" : "not won",
              match.mission().seconds(),
              match.mission().stars(),
              pull[0],
              match.told(SimEvent.Destroyed.class).size(),
              leg[0]);
      if (match.mission().won()) {
        won.add(told);
      } else {
        assertEquals(1, match.told(SimEvent.Destroyed.class).size(), "the belt took it: " + told);
        assertTrue(leg[0] < 2, "before it was round the planet: " + told);
      }
      assertTrue(planet.range() > 0);
    }
    assertEquals(List.of(), won, "the box carried round outside the planet's pull");

    // Worked out from the level: wherever a ship can cross from the one station's side of the
    // planet to the other's, outside the belts, the planet pulls at it, and by more than a
    // twentieth of what the engine gives with the box in tow.
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    BodyState planet = match.view().body(0);
    double mass = match.view().status(0).mass();
    double inTow =
        match.view().status(0).acceleration() * mass / (mass + level.cargo().get(0).mass());
    double least = Double.MAX_VALUE;
    int open = 0;
    // Beyond the field's soft edge its pull turns a ship back: at the fastest anything flies, it
    // comes this far out.
    var tuning =
        net.force2dev.fysix2.clientcore.internal.ShippedMatches.tuning(MissionRun.shipped());
    double beyond = tuning.value("speed.hardCap") / Math.sqrt(tuning.value("edge.softPush"));
    assertEquals(LevelDef.EDGE_SOFT, level.edge());
    for (double y = -beyond; y <= level.height() + beyond; y += 10) {
      boolean belt = false;
      for (ZoneDef zone : level.zones()) {
        belt |= zone.damage() > 0 && MissionScripts.inside(zone, planet.x(), y);
      }
      if (belt || Math.abs(y - planet.y()) < planet.radius()) {
        continue;
      }
      open++;
      least = Math.min(least, match.view().pullFrom(0, planet.x(), y));
    }
    assertTrue(open > 50, "there is a way past the planet: " + open);
    assertTrue(
        least > inTow / 20,
        "the least pull on a way past the planet is " + least + " e/s², of " + inTow + " in tow");
  }
}
