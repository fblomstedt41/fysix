package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.force2dev.fysix2.clientcore.internal.ShippedMatches;
import net.force2dev.fysix2.format.api.ContainerDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The shipped mission Rivningen (docs/adr/0076, the idea table of chapter 9): a closed bunker that
 * neither the cannon nor a bomb reaches into, blown up by a chain of explosions that a bomb on its
 * wall sets going, each blast's pressure wave setting off the next.
 */
class RivningenTest {

  static final String FILE = "missions/rivningen.json";

  /** The chain, in the order it goes off. */
  private static final List<String> CHAIN = List.of("tunna-1", "tunna-2", "reaktorn", "förrådet");

  private static ContainerDef container(LevelDef level, String name) {
    for (ContainerDef container : level.containers()) {
      if (container.id().equals(name)) {
        return container;
      }
    }
    throw new AssertionError("the level has no container " + name);
  }

  /** How far from its middle a blast sets an explosive off: where its wave has the impulse. */
  private static double sets(double impulse, double reach, TuningSet tuning) {
    return reach * (1 - tuning.value("explosive.waveTrigger") / impulse);
  }

  @Test
  @Krav({"FX_R09.16", "FX_R05.10"})
  void rivningenIsWonFromTheMenuByOneBombAndAChainOfExplosions() {
    double[] fastest = {0};
    int[] bombs = {0};
    MissionPilot script = MissionRun.script(FILE);
    MissionRun.Result result =
        MissionRun.fromMenu(
            FILE,
            flight -> {
              script.fly(flight);
              bombs[0] = flight.rounds(1);
            },
            150,
            session -> {
              WorldView view = session.view();
              if (MissionScripts.object(view, "reaktorn") == null) {
                // From the reactor's blast on: how fast the ship is thrown.
                fastest[0] = Math.max(fastest[0], view.ship(0).speed());
              }
            });
    assertTrue(result.won(), result.told());
    assertEquals("Rivningen: uppdraget klart", result.title());
    assertEquals(GoalStatus.State.DONE, result.goal("depån"));
    assertEquals(GoalStatus.State.DONE, result.goal("vågen"));
    assertEquals(
        GoalStatus.State.DONE, result.goal("tornet"), "the optional goal: the guard turret");
    assertEquals(2, bombs[0], "one bomb of the three did it");
    // The reactor's wave caught up with the ship and threw it on, faster than its engine flies.
    double softCap = ShippedMatches.tuning(MissionRun.shipped()).value("speed.softCap");
    assertTrue(fastest[0] > softCap + 100, "thrown at " + fastest[0]);
    assertEquals(0, result.damage(), "and it was too far off by then to be hurt");
    // The scripted pilot's run: 3 stars (32 s, 10.7 units of fuel, no damage).
    assertEquals(3, result.stars(), result.told());
    assertEquals(3, result.kept());
  }

  @Test
  @Krav({"FX_R09.16", "FX_R05.10"})
  void noShotAndNoBombReachesTheReactorFromOutsideAndTheChainDoes() {
    LevelDef level = MissionRun.level(FILE);
    MissionDef mission = MissionRun.mission(FILE);
    TuningSet tuning = ShippedMatches.tuning(MissionRun.shipped());
    WeaponDef bomb = MissionRun.weapon("bomb");
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    WorldView view = match.view();
    double ship = ShippedMatches.fighter(MissionRun.shipped()).radius();
    double bombSets = sets(bomb.blastImpulse(), bomb.blastReach(), tuning);
    assertEquals(List.of(0, 3), mission.start().rounds(), "three bombs, and nowhere to get more");
    assertTrue(level.pads().isEmpty() && level.pickups().isEmpty());

    // Worked out from the level: everywhere the ship can come, from where it starts. A place is
    // free when the ship's circle there touches no wall.
    double step = 20;
    int columns = (int) (level.width() / step);
    int rows = (int) (level.height() / step);
    boolean[][] reached = new boolean[columns][rows];
    ArrayDeque<int[]> open = new ArrayDeque<>();
    SpawnDef start = level.spawns().get(0);
    open.add(new int[] {(int) (start.x() / step), (int) (start.y() / step)});
    reached[open.peek()[0]][open.peek()[1]] = true;
    int count = 0;
    double nearestFuse = Double.MAX_VALUE;
    ContainerDef fuse = container(level, CHAIN.get(0));
    while (!open.isEmpty()) {
      int[] cell = open.poll();
      double x = cell[0] * step;
      double y = cell[1] * step;
      count++;
      nearestFuse = Math.min(nearestFuse, Math.hypot(x - fuse.x(), y - fuse.y()));
      for (String name : CHAIN.subList(1, CHAIN.size())) {
        ContainerDef inside = container(level, name);
        // No straight shot: a wall stands between. No bomb: wherever it bursts, on a wall the ship
        // can come to or in the open, its blast is too weak there to set the explosive off.
        assertFalse(
            Sights.open(view, x, y, inside.x(), inside.y()),
            "a straight shot from " + x + ", " + y + " reaches " + name);
        double far = Math.hypot(x - inside.x(), y - inside.y());
        assertTrue(
            far > bombSets + ship + 2 * step,
            "a bomb bursting by " + x + ", " + y + " sets off " + name + ", " + far + " away");
      }
      assertFalse(
          Sights.open(view, x, y, fuse.x(), fuse.y()), "a straight shot reaches the first barrel");
      for (int[] way : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
        int c = cell[0] + way[0];
        int r = cell[1] + way[1];
        if (c < 0 || r < 0 || c >= columns || r >= rows || reached[c][r]) {
          continue;
        }
        boolean free = true;
        for (int k = 0; k < 8 && free; k++) {
          free =
              !Sights.inWall(
                  view,
                  c * step + Math.cos(k * Math.PI / 4) * ship,
                  r * step + Math.sin(k * Math.PI / 4) * ship);
        }
        if (free) {
          reached[c][r] = true;
          open.add(new int[] {c, r});
        }
      }
    }
    assertTrue(count > 40_000, "the ship has the field outside the bunker: " + count);
    // The first barrel is the one a bomb reaches: a bomb that bursts on the wall beside it.
    assertTrue(
        nearestFuse + ship + step < bombSets,
        "the first barrel is "
            + nearestFuse
            + " from where the ship can come; a bomb sets it off"
            + " within "
            + bombSets);
    // And each link of the chain sets off the next, and none the one after: every barrel counts.
    for (int k = 0; k + 1 < CHAIN.size(); k++) {
      ContainerDef from = container(level, CHAIN.get(k));
      double sets =
          sets(
              from.strength(), from.strength() * tuning.value("explosive.reachPerImpulse"), tuning);
      ContainerDef next = container(level, CHAIN.get(k + 1));
      assertTrue(
          Math.hypot(next.x() - from.x(), next.y() - from.y()) < sets,
          from.id() + " sets off " + next.id());
      if (k + 2 < CHAIN.size() && k < 1) {
        ContainerDef after = container(level, CHAIN.get(k + 2));
        assertTrue(
            Math.hypot(after.x() - from.x(), after.y() - from.y()) > sets,
            from.id() + " does not set off " + after.id() + " by itself");
      }
    }
    assertEquals(CHAIN.size(), level.containers().size(), "the chain is every explosive there is");
  }

  @Test
  @Krav({"FX_R09.16", "FX_R05.10"})
  void aBombOnTheWallSetsTheBarrelsOffOneAfterTheOtherAsEachWaveArrives() {
    LevelDef level = MissionRun.level(FILE);
    double front = ShippedMatches.tuning(MissionRun.shipped()).value("wave.frontSpeed");
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    assertTrue(match.fly(MissionRun.script(FILE), 150, () -> match.mission().over()));
    assertTrue(match.mission().won());
    List<SimEvent.ObjectDestroyed> gone = new ArrayList<>();
    for (SimEvent.ObjectDestroyed event : match.told(SimEvent.ObjectDestroyed.class)) {
      if (CHAIN.contains(event.id())) {
        gone.add(event);
      }
    }
    assertEquals(CHAIN, gone.stream().map(SimEvent.ObjectDestroyed::id).toList(), "in this order");
    for (int k = 0; k + 1 < gone.size(); k++) {
      ContainerDef from = container(level, CHAIN.get(k));
      ContainerDef next = container(level, CHAIN.get(k + 1));
      double seconds = (gone.get(k + 1).tick() - gone.get(k).tick()) / 120.0;
      double wave = Math.hypot(next.x() - from.x(), next.y() - from.y()) / front;
      // The wave's front is as wide as it is: the next goes off when the front first reaches it.
      assertTrue(
          seconds > 0 && Math.abs(seconds - wave) < 0.1,
          next.id()
              + " went off "
              + seconds
              + " s after "
              + from.id()
              + "; the wave takes "
              + wave);
    }
    // One bomb was let go, and its burst came before everything else.
    List<SimEvent.Fired> bombs =
        match.told(SimEvent.Fired.class).stream().filter(f -> f.weaponId().equals("bomb")).toList();
    assertEquals(1, bombs.size());
    assertTrue(bombs.get(0).tick() < gone.get(0).tick());
    // The script was never fired at: it came from where the guard turret does not see.
    assertTrue(match.told(SimEvent.TurretFired.class).isEmpty(), "the turret fired");
    assertEquals(0, match.mission().damage());
  }

  @Test
  @Krav("FX_R09.16")
  void cannonAndBombsStraightAtTheBunkerLeaveItStandingAndTheClockEndsTheMission() {
    LevelDef level = MissionRun.level(FILE);
    MissionDef mission = MissionRun.mission(FILE);
    ContainerDef reactor = container(level, "reaktorn");
    assertTrue(mission.timeLimit() > 0, "the mission has a clock");
    // Straight at the bunker from the start, where the guard turret sees the ship: it fires.
    MissionRun.Match straight = new MissionRun.Match(MissionRun.shipped(), FILE);
    straight.fly(flight -> flight.flyTo(reactor.x(), reactor.y(), 300, 0), 12, () -> false);
    assertFalse(
        straight.told(SimEvent.TurretFired.class).isEmpty(), "the turret fired at the ship");
    assertTrue(straight.mission().damage() > 0, "and hit it");
    // To the wall nearest the reactor, round the turret's fire to the north side, and everything
    // fired at the wall from there: the cannon for as long as the ship is by it, and every bomb.
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    WeaponDef cannon = MissionRun.weapon("cannon");
    double wall = 0;
    for (var w : level.walls()) {
      for (var point : w.points()) {
        wall = Math.max(wall, point.y());
      }
    }
    double over = wall + 120;
    match.fly(
        flight -> {
          if (!flight.flying()) {
            return;
          }
          if (flight.distanceTo(reactor.x(), over) > 40 || flight.ship().speed() > 20) {
            Point next = Sights.wayTo(flight, level, cannon, reactor.x(), over);
            flight.flyTo(next.x(), next.y(), 300, next.x() == reactor.x() ? 0 : 200);
          } else if (flight.turnTo(-Math.PI / 2) < Math.toRadians(3)) {
            flight.fire();
            flight.fireSecond();
          }
        },
        70,
        () -> false);
    assertTrue(match.told(SimEvent.TurretFired.class).isEmpty(), "out of the turret's sight");
    assertEquals(0, match.view().status(0).rounds().get(1), "every bomb is spent");
    assertTrue(
        match.told(SimEvent.Fired.class).stream().filter(f -> f.weaponId().equals("cannon")).count()
            > 50,
        "the cannon fired at the wall");
    for (String name : CHAIN) {
      assertNotNull(MissionScripts.object(match.view(), name), name + " stands");
    }
    assertEquals(GoalStatus.State.PENDING, match.goal("depån").state());
    assertFalse(match.mission().over());
    // With no bomb left the bunker cannot be lit; the clock ends the mission, lost.
    assertTrue(match.fly(flight -> {}, mission.timeLimit(), () -> match.mission().over()));
    assertFalse(match.mission().won());
  }

  @Test
  @Krav("FX_R09.16")
  void aShipThatStaysByTheWallIsTakenByTheReactorsWaveAndThatLosesTheMission() {
    LevelDef level = MissionRun.level(FILE);
    ContainerDef reactor = container(level, "reaktorn");
    double wall = Double.MAX_VALUE;
    for (var w : level.walls()) {
      for (var point : w.points()) {
        wall = Math.min(wall, point.x());
      }
    }
    // The mission review's defect B3 (docs/adr/0077): the goal to get clear of the reactor's
    // wave asked nothing: a ship that stood by the wall was hurt, thrown and still won, and one
    // destroyed with a life left counted as still in the match. The script as far as its bomb,
    // and then toward the wall instead of away: 160 e west of it, and, a second time, where the
    // bomb was let go.
    List<String> won = new ArrayList<>();
    for (double fromWall : new double[] {160, Double.NaN}) {
      MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
      MissionPilot script = MissionRun.script(FILE);
      double[] stay = {wall - fromWall, reactor.y()};
      boolean[] bombed = {false};
      match.fly(
          flight -> {
            if (!bombed[0]) {
              script.fly(flight);
              bombed[0] = flight.flying() && flight.rounds(1) < 3;
              if (bombed[0] && Double.isNaN(fromWall)) {
                stay[0] = flight.ship().x();
                stay[1] = flight.ship().y();
              }
            } else if (flight.flying()) {
              flight.flyTo(stay[0], stay[1], 300, 0);
            }
          },
          120,
          () -> match.mission().over());
      String told =
          String.format(
              Locale.ROOT,
              "staying %.0f e from the reactor: %s at %.1f s with %d stars, damage %.0f, %d ships"
                  + " lost, the goal to get clear %s",
              Math.hypot(stay[0] - reactor.x(), stay[1] - reactor.y()),
              match.mission().won() ? "won" : "lost",
              match.mission().seconds(),
              match.mission().stars(),
              match.mission().damage(),
              match.told(SimEvent.Destroyed.class).size(),
              match.goal("vågen").state());
      assertTrue(bombed[0], "the bomb was let go: " + told);
      assertTrue(
          MissionScripts.object(match.view(), "reaktorn") == null, "the chain went: " + told);
      if (match.mission().won()) {
        won.add(told);
      } else {
        assertEquals(1, match.told(SimEvent.Destroyed.class).size(), "the wave took it: " + told);
        assertTrue(match.view().status(0).lives() > 0, "with a life left: " + told);
      }
    }
    assertEquals(List.of(), won, "won by a ship that did not get clear of the wave");
  }

  @Test
  @Krav("FX_R09.16")
  void theReactorsWaveDoesNotWinTheOptionalGoalForAPilotWhoLeftTheGuardTurretStanding() {
    LevelDef level = MissionRun.level(FILE);
    WeaponDef bomb = MissionRun.weapon("bomb");
    TuningSet tuning = ShippedMatches.tuning(MissionRun.shipped());
    assertTrue(185 < sets(bomb.blastImpulse(), bomb.blastReach(), tuning), "within a bomb's reach");
    SpawnDef start = level.spawns().get(0);
    // Found with the mission review's family of shortcuts (docs/adr/0077): a wave hurts a turret
    // as it hurts a ship, so the reactor's blast took the guard turret, and the optional goal
    // with it. To a bombing place south-west of the wall's middle, just beside what the turret
    // sees, by way of the field's south side, out of its reach; the bomb at the first barrel; and
    // back the same way.
    ContainerDef barrel = container(level, "tunna-1");
    double far = 185 + bomb.muzzleSpeed() * bomb.life() * 0.75;
    Point stand =
        new Point(
            barrel.x() + Math.cos(Math.toRadians(210)) * far,
            barrel.y() + Math.sin(Math.toRadians(210)) * far);
    double[][] way = {{start.x(), 300}, {stand.x(), 300}, {stand.x(), stand.y()}};
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    int[] leg = {0};
    boolean[] bombed = {false};
    match.fly(
        flight -> {
          if (!flight.flying()) {
            return;
          }
          if (bombed[0]) {
            flight.flyTo(stand.x(), 300, flight.softCap(), 0);
            return;
          }
          double[] to = way[leg[0]];
          boolean last = leg[0] == way.length - 1;
          flight.flyTo(to[0], to[1], 300, 0);
          boolean there = flight.distanceTo(to[0], to[1]) < (last ? 8 : 40);
          if (there && !last) {
            leg[0]++;
          } else if (there
              && flight.ship().speed() < 4
              && flight.turnTo(Math.atan2(barrel.y() - stand.y(), barrel.x() - stand.x()))
                  < Math.toRadians(1.5)) {
            flight.fireSecond();
            bombed[0] = true;
          }
        },
        120,
        () -> match.mission().over());
    assertTrue(match.told(SimEvent.TurretFired.class).isEmpty(), "out of the turret's sight");
    String told =
        (match.mission().won() ? "won" : "lost")
            + " at "
            + match.mission().seconds()
            + " s, the goal for the turret "
            + match.goal("tornet").state()
            + ", the turret "
            + (MissionScripts.object(match.view(), "vakttornet") == null ? "gone" : "standing")
            + ", "
            + match.told(SimEvent.Fired.class).size()
            + " shots by the ship";
    assertTrue(MissionScripts.object(match.view(), "reaktorn") == null, "the chain went: " + told);
    assertEquals(1, match.told(SimEvent.Fired.class).size(), "the bomb and no other shot: " + told);
    assertEquals(GoalStatus.State.FAILED, match.goal("tornet").state(), told);
  }
}
