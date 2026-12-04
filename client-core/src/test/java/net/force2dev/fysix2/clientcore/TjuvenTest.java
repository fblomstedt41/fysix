package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.force2dev.fysix2.clientcore.api.Action;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The shipped mission Tjuven (docs/adr/0076, the idea table of chapter 9): a vault behind a wall,
 * guards that see a burning engine from afar and a gliding ship only close by, and a planet that
 * bends a glide round the wall's end and into the vault.
 */
class TjuvenTest {

  static final String FILE = "missions/tjuven.json";

  /** How far a guard may stand from the middle of its post: the post's corner. */
  private static double post(LevelDef level) {
    double most = 0;
    for (EnemyDef guard : level.enemies()) {
      assertEquals(EnemyDef.GUARD, guard.behaviour(), guard.id() + " guards its post");
      for (Point corner : MissionScripts.zone(level, guard.zone()).points()) {
        most = Math.max(most, Math.hypot(corner.x() - guard.x(), corner.y() - guard.y()));
      }
    }
    return most;
  }

  @Test
  @Krav({"FX_R09.16", "FX_R10.02.09"})
  void tjuvenIsWonFromTheMenuByAGlideThatThePlanetBendsIntoTheVault() {
    LevelDef level = MissionRun.level(FILE);
    MissionDef.Goal unseen = MissionScripts.goal(MissionRun.mission(FILE), "ohörd");
    MissionPilot script = MissionRun.script(FILE);
    double[] let = {Double.NaN, 0};
    double[] turned = {0};
    double[] strayed = {0};
    boolean[] burning = {false};
    MissionRun.Result result =
        MissionRun.fromMenu(
            FILE,
            flight -> {
              script.fly(flight);
              burning[0] = flight.keys().contains(Action.THRUST);
            },
            120,
            session -> {
              WorldView view = session.view();
              ShipState ship = view.ship(0);
              boolean heard = Glide.seen(view, unseen, ship.x(), ship.y(), true, 0);
              // Where a guard would hear the engine it is never on; the heading the ship came in
              // with is kept, and how far its path has turned from it since.
              assertFalse(heard && burning[0], "the engine burnt where a guard hears it");
              double way = Math.atan2(ship.velocityY(), ship.velocityX());
              if (heard && Double.isNaN(let[0])) {
                let[0] = way;
                let[1] = ship.speed();
              } else if (heard) {
                turned[0] = Math.max(turned[0], Math.abs(Flight.wrap(way - let[0])));
              }
              for (int slot = 1; slot < view.shipCount(); slot++) {
                EnemyDef guard = level.enemies().get(slot - 1);
                strayed[0] =
                    Math.max(
                        strayed[0],
                        Math.hypot(
                            view.ship(slot).x() - guard.x(), view.ship(slot).y() - guard.y()));
              }
            });
    assertTrue(result.won(), result.told());
    assertEquals("Tjuven: uppdraget klart", result.title());
    assertEquals(GoalStatus.State.DONE, result.goal("valvet"));
    assertEquals(GoalStatus.State.DONE, result.goal("ohörd"));
    assertEquals(
        GoalStatus.State.DONE, result.goal("rundan"), "the optional goal: round the planet");
    // The planet did the steering: with the engine off, the path turned by more than a right
    // angle. And the guards stood at their posts, as the level places them.
    assertTrue(let[1] > 100, "the ship glided in at " + let[1]);
    assertTrue(turned[0] > Math.toRadians(100), "turned " + Math.toDegrees(turned[0]));
    assertTrue(strayed[0] < post(level), "a guard left its post: " + strayed[0]);
    // The scripted pilot's run: 3 stars (27 s, 2.4 units of fuel, no damage).
    assertEquals(3, result.stars(), result.told());
    assertEquals(3, result.kept());
  }

  @Test
  @Krav({"FX_R09.16", "FX_R10.02.09"})
  void noStraightGlideReachesTheVaultFromAnywhereTheEngineMayBurn() {
    LevelDef level = MissionRun.level(FILE);
    MissionDef mission = MissionRun.mission(FILE);
    MissionDef.Goal unseen = MissionScripts.goal(mission, "ohörd");
    ZoneDef vault = MissionScripts.zone(level, "valvet");
    BodyDef planet = MissionScripts.body(level, "Smygklotet");
    assertTrue(unseen.required(), "seen is lost");
    assertEquals(LevelDef.EDGE_WALL, level.edge(), "nothing passes the edge of the field");
    // Worked out from the level, with the guards anywhere on their posts: where the engine could
    // burn unheard, the guards counted as hearing and seeing that much shorter.
    WorldView view = new MissionRun.Match(MissionRun.shipped(), FILE).view();
    double post = post(level);
    assertTrue(unseen.sight() > 2 * post && unseen.engineSight() > unseen.sight() + 2 * post);
    Point[] targets = new Point[25];
    double[] box = box(vault);
    for (int k = 0; k < 25; k++) {
      int column = k % 5;
      int row = Math.floorDiv(k, 5);
      targets[k] =
          new Point(
              box[0] + (box[2] - box[0]) * column / 4.0, box[1] + (box[3] - box[1]) * row / 4.0);
      // The vault itself: a burning engine is heard there, and a gliding ship is not seen.
      assertTrue(Glide.seen(view, unseen, targets[k].x(), targets[k].y(), true, -post));
      assertFalse(Glide.seen(view, unseen, targets[k].x(), targets[k].y(), false, post));
    }
    int burns = 0;
    double ship = 6;
    for (double x = ship; x <= level.width() - ship; x += 30) {
      for (double y = ship; y <= level.height() - ship; y += 30) {
        if (Sights.inWall(view, x, y)
            || Math.hypot(x - planet.x(), y - planet.y()) < planet.radius()
            || Glide.seen(view, unseen, x, y, true, -post)) {
          continue;
        }
        // Here the engine may burn. Without the planet's pull a ship let go here flies straight:
        // to no place in the vault is the straight way open and out of the guards' sight.
        burns++;
        for (Point target : targets) {
          assertFalse(
              straightGlide(view, unseen, planet, x, y, target, post),
              "a straight glide from " + x + ", " + y + " comes into the vault at " + target);
        }
      }
    }
    assertTrue(burns > 3_000, "places where the engine may burn: " + burns);
    SpawnDef start = level.spawns().get(0);
    assertFalse(Glide.seen(view, unseen, start.x(), start.y(), true, post), "starts unheard");

    // Flown: a glide straight for the vault from the start, let go before the guards hear, ends
    // on the wall; the vault is not reached, and no guard has seen the ship.
    MissionRun.Match straight = new MissionRun.Match(MissionRun.shipped(), FILE);
    Point middle = MissionScripts.middle(level, "valvet");
    double way = Math.atan2(middle.y() - start.y(), middle.x() - start.x());
    straight.fly(
        flight -> {
          if (flight.ship().speed() < 200 && flight.distanceTo(start.x(), start.y()) < 300) {
            flight.push(Math.cos(way) * 200, Math.sin(way) * 200, Flight.EXACT);
          }
        },
        40,
        () -> false);
    assertTrue(straight.view().ship(0).x() < middle.x() - 200, "stopped by the wall");
    assertEquals(GoalStatus.State.PENDING, straight.goal("valvet").state());
    assertEquals(GoalStatus.State.PENDING, straight.goal("ohörd").state());
    assertFalse(straight.mission().over());
  }

  /** Whether the straight way from a place to another is open and out of the guards' sight. */
  private static boolean straightGlide(
      WorldView view,
      MissionDef.Goal unseen,
      BodyDef planet,
      double x,
      double y,
      Point to,
      double post) {
    if (!Sights.open(view, x, y, to.x(), to.y())) {
      return false;
    }
    double far = Math.hypot(to.x() - x, to.y() - y);
    for (double along = 0; along <= far; along += 15) {
      double px = x + (to.x() - x) * along / far;
      double py = y + (to.y() - y) * along / far;
      if (Math.hypot(px - planet.x(), py - planet.y()) < planet.radius()
          || Glide.seen(view, unseen, px, py, false, -post)) {
        return false;
      }
    }
    return true;
  }

  private static double[] box(ZoneDef zone) {
    double[] box = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
    for (Point point : zone.points()) {
      box[0] = Math.min(box[0], point.x());
      box[1] = Math.min(box[1], point.y());
      box[2] = Math.max(box[2], point.x());
      box[3] = Math.max(box[3], point.y());
    }
    return box;
  }

  @Test
  @Krav({"FX_R09.16", "FX_R10.02.09"})
  void anEngineBurntWhereAGuardHearsItLosesTheMissionAtOnce() {
    LevelDef level = MissionRun.level(FILE);
    MissionDef.Goal unseen = MissionScripts.goal(MissionRun.mission(FILE), "ohörd");
    Point middle = MissionScripts.middle(level, "valvet");
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    // With the engine on all the way, toward the gap north of the wall.
    double way = Math.atan2(level.height() - 900 - 1000, middle.x() - 500);
    assertTrue(
        match.fly(
            flight -> {
              if (flight.turnTo(way) < Flight.ROUGH) {
                flight.thrust();
              }
            },
            60,
            () -> match.mission().over()));
    assertFalse(match.mission().won());
    assertEquals(GoalStatus.State.FAILED, match.goal("ohörd").state());
    ShipState ship = match.view().ship(0);
    assertTrue(
        Glide.seen(match.view(), unseen, ship.x(), ship.y(), true, 5),
        "lost where the first guard hears the engine");
    assertFalse(
        Glide.seen(match.view(), unseen, ship.x(), ship.y(), true, -40),
        "and no sooner: at the edge of its hearing");
  }

  @Test
  @Krav("FX_R09.16")
  void aGlideThatMissesIsNoLockAndTheGuardsFlyTheSameEveryTime() {
    MissionDef mission = MissionRun.mission(FILE);
    assertTrue(mission.timeLimit() > 0, "the mission has a clock");
    // A player who does nothing loses when the time is up: the mission never hangs.
    MissionRun.Match idle = new MissionRun.Match(MissionRun.shipped(), FILE);
    assertTrue(idle.fly(flight -> {}, mission.timeLimit() + 5, () -> idle.mission().over()));
    assertFalse(idle.mission().won());

    // A glide let go too early misses and drifts; the script takes the next try from where the
    // ship is, and wins. Flown twice, the two runs are one and the same.
    long[] sums = new long[2];
    for (int run = 0; run < 2; run++) {
      MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
      match.fly(
          flight -> {
            if (flight.ship().speed() < 120) {
              flight.push(100, 100, Flight.ROUGH);
            }
          },
          4,
          () -> false);
      assertEquals(GoalStatus.State.PENDING, match.goal("valvet").state());
      assertTrue(match.fly(MissionRun.script(FILE), 120, () -> match.mission().over()));
      assertTrue(match.mission().won(), "won on the next try");
      sums[run] = match.simulation.stateHash() * 31 + match.simulation.tick();
    }
    assertEquals(sums[0], sums[1], "the same run both times");
  }

  /** The guard of a name, while it is in play; null once it is gone. */
  private static ShipState guard(WorldView view, LevelDef level, String id) {
    for (int g = 0; g < level.enemies().size(); g++) {
      if (level.enemies().get(g).id().equals(id) && !view.status(g + 1).destroyed()) {
        return view.ship(g + 1);
      }
    }
    return null;
  }

  @Test
  @Krav({"FX_R09.16", "FX_R10.02.09"})
  void theGuardsAreNotShotFromWhereTheyNeitherSeeNorHearSoThatTheEngineCouldBeUsedFreely() {
    LevelDef level = MissionRun.level(FILE);
    WeaponDef cannon = MissionRun.weapon("cannon");
    Point vault = MissionScripts.middle(level, "valvet");
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    // The mission review's shortcut H2 (docs/adr/0077): a guard that is gone sees nothing, and
    // nothing answered fire from outside a guard's post. A run-up along the north edge, the
    // engine let go before the western guard hears it, and then a glide with the fire key held:
    // the western guard and the northern one stand in line. The same from the north-east,
    // southward, for the third. And then into the vault with the engine.
    double[][] runs = {{250, 3078, 0, 150}, {4150, 2950, -Math.PI / 2, 150}};
    String[][] targets = {{"vakt-väst", "vakt-norr"}, {"vakt-syd"}};
    int[] leg = {0};
    int[] phase = {0};
    match.fly(
        flight -> {
          if (!flight.flying()) {
            return;
          }
          ShipState ship = flight.ship();
          if (leg[0] >= runs.length) {
            flight.flyTo(vault.x(), vault.y(), 300, 0);
            return;
          }
          double[] run = runs[leg[0]];
          ShipState target = null;
          for (String id : targets[leg[0]]) {
            target = target == null ? guard(flight.view(), level, id) : target;
          }
          if (target == null) {
            leg[0]++;
            phase[0] = 0;
          } else if (phase[0] == 0) {
            flight.flyTo(run[0], run[1], 300, 0);
            phase[0] = flight.distanceTo(run[0], run[1]) < 25 && ship.speed() < 8 ? 1 : 0;
          } else if (phase[0] == 1) {
            if (flight.turnTo(run[2]) < Math.toRadians(1)) {
              flight.thrust();
            }
            phase[0] = flight.distanceTo(run[0], run[1]) >= run[3] ? 2 : 1;
          } else if (flight.aim(target.x(), target.y(), cannon) < 15) {
            flight.fire();
          }
        },
        MissionRun.mission(FILE).timeLimit() + 5,
        () -> match.mission().over());
    int left = 0;
    for (EnemyDef guard : level.enemies()) {
      left += guard(match.view(), level, guard.id()) != null ? 1 : 0;
    }
    ShipState ship = match.view().ship(0);
    String told =
        (match.mission().won() ? "won" : "lost")
            + " at "
            + match.mission().seconds()
            + " s with "
            + match.mission().stars()
            + " stars, "
            + (level.enemies().size() - left)
            + " guards shot, "
            + match.told(SimEvent.Fired.class).size()
            + " shots, the goal not to be heard "
            + match.goal("ohörd").state()
            + ", the ship at "
            + Math.round(ship.x())
            + ", "
            + Math.round(ship.y())
            + " on leg "
            + leg[0];
    assertFalse(
        match.mission().won(), "the engine used freely after the guards were shot: " + told);
    assertEquals(level.enemies().size(), left, "every guard still stands: " + told);
    assertEquals(0, match.told(SimEvent.Fired.class).size(), "no weapon fires here: " + told);
    // The glide with the fire key held went on into the first guard's sight, which is the end.
    assertTrue(match.mission().over());
    assertEquals(GoalStatus.State.FAILED, match.goal("ohörd").state());
  }
}
