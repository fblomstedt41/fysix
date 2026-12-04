package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.force2dev.fysix2.clientcore.api.Action;
import net.force2dev.fysix2.clientcore.internal.ShippedMatches;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TurretDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The shipped mission Krökta skott (docs/adr/0076, the idea table of chapter 9): a turret and its
 * radar mast behind a planet, which no straight shot reaches from where the cannon can be fired,
 * knocked out by shots that gravity bends round the planet.
 */
class KroktaSkottTest {

  static final String FILE = "missions/krokta-skott.json";

  /** The planet the shots are bent round. */
  static final String PLANET = "Svartklotet";

  /** Whether the ship's weapons are jammed at a place: it lies in a zone that forbids fire. */
  private static boolean jammed(LevelDef level, double x, double y) {
    for (ZoneDef zone : level.zones()) {
      if (zone.noFire() && MissionScripts.within(zone, x, y)) {
        return true;
      }
    }
    return false;
  }

  /** Where the mission's two targets stand: the turret and its radar mast. */
  private static List<Point> targets(LevelDef level) {
    assertEquals(1, level.turrets().size());
    assertEquals("tornet", level.turrets().get(0).id());
    assertEquals(1, level.freeBodies().size());
    assertEquals("radarmasten", level.freeBodies().get(0).id());
    return List.of(
        new Point(level.turrets().get(0).x(), level.turrets().get(0).y()),
        new Point(level.freeBodies().get(0).x(), level.freeBodies().get(0).y()));
  }

  /** How near the middle of a body the straight way between two points passes. */
  private static double nearest(BodyDef body, double ax, double ay, double bx, double by) {
    double dx = bx - ax;
    double dy = by - ay;
    double along =
        Math.max(
            0, Math.min(1, ((body.x() - ax) * dx + (body.y() - ay) * dy) / (dx * dx + dy * dy)));
    return Math.hypot(ax + dx * along - body.x(), ay + dy * along - body.y());
  }

  @Test
  @Krav({"FX_R09.16", "FX_R05.11"})
  void kroktaSkottIsWonFromTheMenuByShotsBentRoundThePlanet() {
    LevelDef level = MissionRun.level(FILE);
    BodyDef planet = MissionScripts.body(level, PLANET);
    int[] fired = {0};
    MissionPilot script = MissionRun.script(FILE);
    MissionRun.Result result =
        MissionRun.fromMenu(
            FILE,
            flight -> {
              script.fly(flight);
              if (flight.keys().contains(Action.FIRE)) {
                // Every shot is fired from where the straight way to both targets is cut by the
                // planet: what hits has been bent.
                fired[0]++;
                ShipState ship = flight.ship();
                for (Point target : targets(level)) {
                  assertTrue(
                      nearest(planet, ship.x(), ship.y(), target.x(), target.y()) < planet.radius(),
                      "fired with a free line to the target at " + target);
                }
              }
            },
            180,
            session -> {});
    assertTrue(result.won(), result.told());
    assertEquals("Krökta skott: uppdraget klart", result.title());
    assertTrue(fired[0] > 0, "the pilot fired");
    assertEquals(GoalStatus.State.DONE, result.goal("tornet"));
    assertEquals(GoalStatus.State.DONE, result.goal("masten"), "the optional goal: the radar mast");
    // The scripted pilot's run: 3 stars (32 s, 5.1 units of fuel, no damage).
    assertEquals(3, result.stars(), result.told());
    assertEquals(3, result.kept());
  }

  @Test
  @Krav({"FX_R09.16", "FX_R05.11"})
  void noStraightShotReachesTheTurretFromAnywhereTheCannonCanBeFired() {
    LevelDef level = MissionRun.level(FILE);
    BodyDef planet = MissionScripts.body(level, PLANET);
    WeaponDef cannon = MissionRun.weapon("cannon");
    // Worked out from the level: the ship cannot leave the field, and at every place in it where
    // its weapons are not jammed, the straight way to the turret and to its mast goes through the
    // planet, with more than a shot's width to spare.
    assertEquals(LevelDef.EDGE_WALL, level.edge(), "nothing passes the edge of the field");
    double ship = ShippedMatches.fighter(MissionRun.shipped()).radius();
    int open = 0;
    for (double x = ship; x <= level.width() - ship; x += 10) {
      for (double y = ship; y <= level.height() - ship; y += 10) {
        if (jammed(level, x, y) || Math.hypot(x - planet.x(), y - planet.y()) < planet.radius()) {
          continue;
        }
        open++;
        for (Point target : targets(level)) {
          double clear = nearest(planet, x, y, target.x(), target.y());
          assertTrue(
              clear < planet.radius() - 2 * cannon.shotRadius(),
              "a straight shot from "
                  + x
                  + ", "
                  + y
                  + " passes the planet's middle at "
                  + clear
                  + " and reaches the target at "
                  + target);
        }
      }
    }
    // The pocket where the cannon fires is there, and the mission starts the ship in it.
    assertTrue(open > 5_000, "places where the cannon fires: " + open);
    SpawnDef start = level.spawns().get(0);
    assertFalse(jammed(level, start.x(), start.y()), "the ship starts where its cannon fires");
    // And the bend asked for is real: from the start, the heading that hits lies well off the
    // straight line, and the straight line's own shot ends on the planet.
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    TurretDef main = level.turrets().get(0);
    double[] hull = {hull(match, "tornet"), hull(match, "radarmasten")};
    double straight = Math.atan2(main.y() - start.y(), main.x() - start.x());
    match.fly(
        flight -> {
          if (flight.turnTo(straight) < Math.toRadians(0.5)) {
            flight.fire();
          }
        },
        8,
        () -> false);
    assertTrue(match.told(SimEvent.Fired.class).size() > 20, "the cannon fired straight at it");
    assertEquals(hull[0], hull(match, "tornet"), "no straight shot hurt the turret");
    assertEquals(hull[1], hull(match, "radarmasten"), "nor its mast");
    assertEquals(GoalStatus.State.PENDING, match.goal("tornet").state());
  }

  @Test
  @Krav("FX_R09.16")
  void whereTheTurretSeesTheShipItCannotFireAndTheTurretDoes() {
    LevelDef level = MissionRun.level(FILE);
    BodyDef planet = MissionScripts.body(level, PLANET);
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    // Round to the far side, with the fire key held all the way: north of the planet and then
    // east of the turret, in full view of it.
    double[][] way = {
      {planet.x(), planet.y() + 700}, {planet.x() + 900, planet.y() + 300},
    };
    int[] leg = {0};
    boolean[] seen = {false};
    match.fly(
        flight -> {
          ShipState ship = flight.ship();
          if (leg[0] == 0 && flight.distanceTo(way[0][0], way[0][1]) < 80) {
            leg[0] = 1;
          }
          flight.flyTo(way[leg[0]][0], way[leg[0]][1], 300, 0);
          flight.fire();
          boolean free = flight.flying();
          for (Point target : targets(level)) {
            free &= nearest(planet, ship.x(), ship.y(), target.x(), target.y()) > planet.radius();
          }
          seen[0] |= free;
        },
        25,
        () -> false);
    assertTrue(seen[0], "the ship came to where it has a free line to both targets");
    List<SimEvent.Fired> fired = match.told(SimEvent.Fired.class);
    assertFalse(fired.isEmpty(), "the cannon fired on the way, in the shadow");
    for (SimEvent.Fired shot : fired) {
      assertFalse(
          jammed(level, shot.x(), shot.y()),
          "a shot was fired in a jammed zone, at " + shot.x() + ", " + shot.y());
      for (Point target : targets(level)) {
        assertTrue(
            nearest(planet, shot.x(), shot.y(), target.x(), target.y()) < planet.radius(),
            "a shot was fired with a free line to the target at " + target);
      }
    }
    assertFalse(match.told(SimEvent.TurretFired.class).isEmpty(), "the turret fired at the ship");
    assertTrue(match.mission().damage() > 0, "and hit it");
    assertNotNull(MissionScripts.object(match.view(), "tornet"));
    assertNotNull(MissionScripts.object(match.view(), "radarmasten"));
  }

  @Test
  @Krav("FX_R09.16")
  void theMissionEndsWhenItsTimeIsUpAndAShipLostComesBackInTheShadow() {
    MissionDef mission = MissionRun.mission(FILE);
    LevelDef level = MissionRun.level(FILE);
    assertTrue(mission.timeLimit() > 0, "the mission has a clock");
    // A player who does nothing loses when the time is up: the mission never hangs.
    MissionRun.Match idle = new MissionRun.Match(MissionRun.shipped(), FILE);
    assertTrue(idle.fly(flight -> {}, mission.timeLimit() + 5, () -> idle.mission().over()));
    assertFalse(idle.mission().won());

    // A ship flown into the planet is lost, comes back where its cannon fires, and the script
    // wins from there.
    BodyDef planet = MissionScripts.body(level, PLANET);
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    assertTrue(
        match.fly(
            flight -> flight.flyTo(planet.x(), planet.y(), 400, 400),
            30,
            () -> match.view().status(0).destroyed()),
        "the ship was lost on the planet");
    assertTrue(match.fly(MissionRun.script(FILE), 150, () -> match.mission().over()));
    assertTrue(match.mission().won(), "won with the second ship");
    assertNull(MissionScripts.object(match.view(), "tornet"));
  }

  @Test
  @Krav("FX_R09.16")
  void theTurretIsNotRammedAShipFlownAtItIsLostBeforeItComesThere() {
    LevelDef level = MissionRun.level(FILE);
    BodyDef planet = MissionScripts.body(level, PLANET);
    TurretDef turret = level.turrets().get(0);
    // The mission review's shortcut H4 (docs/adr/0077): the turret is a thing in the world with
    // a hull, and a ship that strikes it at speed hurts it more than the hull holds. Over the
    // planet's rim, above it or below, and then straight at the turret, at the engine's top
    // speed or all it will give; every life of the mission's three. Since the physics review's
    // N15 (docs/adr/0077, addendum) also its lines: rims up to 300 e out, and the engine let go
    // past the rim.
    List<String> won = new ArrayList<>();
    int runs = 0;
    int lost = 0;
    int byZone = 0;
    double least = turret.hull();
    for (double over = 165; over <= 300; over += 27) {
      for (int side = -1; side <= 1; side += 2) {
        for (double speed : new double[] {450, 650}) {
          for (boolean coast : new boolean[] {false, true}) {
            runs++;
            MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
            double[] rim = {planet.x(), planet.y() + side * over};
            boolean[] past = {false};
            boolean[] alive = {true};
            match.fly(
                flight -> {
                  if (!flight.flying()) {
                    past[0] = false;
                    alive[0] = false;
                    return;
                  }
                  ShipState ship = flight.ship();
                  if (!alive[0]) {
                    alive[0] = true;
                  }
                  past[0] |= ship.x() > rim[0] - 40;
                  if (past[0] && coast) {
                    return;
                  }
                  double tx = past[0] ? turret.x() : rim[0];
                  double ty = past[0] ? turret.y() : rim[1];
                  double far = Math.max(1, flight.distanceTo(tx, ty));
                  flight.steer(
                      (tx - ship.x()) / far * speed, (ty - ship.y()) / far * speed, 0.4, false);
                },
                60,
                () -> match.mission().over() || match.view().status(0).lives() <= 0);
            lost += match.told(SimEvent.Destroyed.class).size();
            for (SimEvent.Damaged damage : match.told(SimEvent.Damaged.class)) {
              byZone += damage.cause() == SimEvent.DamageCause.ZONE ? 1 : 0;
            }
            least =
                Math.min(
                    least,
                    MissionScripts.object(match.view(), "tornet") == null
                        ? 0
                        : hull(match, "tornet"));
            assertEquals(0, match.told(SimEvent.Fired.class).size(), "the ship fired no shot");
            if (match.mission().won()) {
              won.add(
                  String.format(
                      Locale.ROOT,
                      "%.0f e %s the planet's middle at %.0f e/s%s: won at %.1f s with %d lives left",
                      over,
                      side > 0 ? "over" : "under",
                      speed,
                      coast ? ", coasting" : "",
                      match.mission().seconds(),
                      match.view().status(0).lives()));
            }
          }
        }
      }
    }
    assertEquals(List.of(), won, "won without a shot, by flying into the turret");
    // What reaches the turret is a wreck's shrapnel, thrown on from where the ship was lost. Three
    // wrecks leave more than half the turret's hull: in these runs they took at most 18 of 90,
    // and 22 on the worst of a wider search; the physics review counted 8.6 to 10 a wreck on its
    // own lines, which would be 26 to 30 in three.
    assertTrue(
        least > turret.hull() / 2,
        "the turret's hull after three wrecks, at the least " + least + " of " + turret.hull());
    assertTrue(byZone > 0, "the turret's close defence took the ships");
    assertTrue(lost >= runs * 3 - runs / 4, "the ships were lost on the way in: " + lost);
  }

  @Test
  @Krav("FX_R09.16")
  void aShipThatComesToRestOnThePlanetIsLostAndComesBackAndDoesNotStandThereToTheClock() {
    LevelDef level = MissionRun.level(FILE);
    MissionDef mission = MissionRun.mission(FILE);
    BodyDef planet = MissionScripts.body(level, PLANET);
    double engine =
        new MissionRun.Match(MissionRun.shipped(), FILE).view().status(0).acceleration();
    assertTrue(
        planet.surfaceGravity() > 2 * engine,
        "nothing lifts from the planet, the afterburner's double push neither");
    // The mission review's defect B1 (docs/adr/0077): let go at rest a little above the planet's
    // west face, a ship fell, lived through the knock, and stood on the ground, where it can
    // neither lift nor fire, until the clock ran out. From three heights.
    for (double west : new double[] {315, 400, 500}) {
      MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
      double x = planet.x() - west;
      match.fly(
          flight -> flight.flyTo(x, planet.y(), 300, 0),
          30,
          () -> Math.abs(match.view().ship(0).x() - x) < 12 && match.view().ship(0).speed() < 6);
      double let = match.mission().seconds();
      boolean lost = match.fly(flight -> {}, 20, () -> match.view().status(0).destroyed());
      ShipState ship = match.view().ship(0);
      assertTrue(
          lost,
          "let go "
              + west
              + " e west of the planet's middle at "
              + let
              + " s, the ship still stands at "
              + Math.round(ship.x())
              + ", "
              + Math.round(ship.y())
              + ", landed "
              + ship.landed()
              + ", at "
              + match.mission().seconds()
              + " s of "
              + mission.timeLimit());
      assertEquals(mission.start().lives() - 1, match.view().status(0).lives());
      assertFalse(match.mission().over(), "a life lost, and the mission goes on");
    }
  }

  @Test
  @Krav("FX_R09.16")
  void theTurretsOwnFireIsNotDrawnThroughItsMastByAShipThatStandsBehindIt() {
    LevelDef level = MissionRun.level(FILE);
    BodyDef planet = MissionScripts.body(level, PLANET);
    TurretDef turret = level.turrets().get(0);
    FreeBodyDef mast = level.freeBodies().get(0);
    WeaponDef cannon = MissionRun.weapon("cannon");
    // Found with the mission review's family of shortcuts (docs/adr/0077): a turret's shots hurt
    // what stands in their way, its own mast too, so a ship that stood beyond the mast as the
    // turret sees it had the mast shot down for it. Worked out from the level: every line from
    // the turret that a shot can touch the mast along ends on the planet, so no ship stands
    // beyond the mast.
    double far = Math.hypot(mast.x() - turret.x(), mast.y() - turret.y());
    double bearing = Math.atan2(mast.y() - turret.y(), mast.x() - turret.x());
    double half = Math.asin((mast.radius() + cannon.shotRadius()) / far);
    for (int k = -10; k <= 10; k++) {
      double way = bearing + half * k / 10;
      double clear =
          nearest(
              planet,
              turret.x(),
              turret.y(),
              turret.x() + Math.cos(way) * 2 * level.width(),
              turret.y() + Math.sin(way) * 2 * level.width());
      assertTrue(
          clear < planet.radius() - 10,
          "a shot from the turret past the mast, "
              + Math.toDegrees(way)
              + "° from the x axis, misses the planet's middle by "
              + clear
              + " and flies on to a ship beyond");
    }
    // Flown: at three places round the turret, in its sight and outside its close defence, the
    // ship is fired at, and the mast is not hurt.
    for (double degrees : new double[] {-85, -30, 70}) {
      MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
      double x = turret.x() + Math.cos(Math.toRadians(degrees)) * 420;
      double y = turret.y() + Math.sin(Math.toRadians(degrees)) * 420;
      match.fly(
          flight -> {
            if (flight.flying()) {
              flight.flyTo(x, y, 300, 0);
            }
          },
          25,
          () -> match.mission().over());
      assertTrue(
          match.told(SimEvent.TurretFired.class).size() > 5,
          "the turret fired at the ship " + degrees + "° round it");
      assertEquals(mast.hull(), hull(match, "radarmasten"), "the mast, the ship " + degrees + "°");
      assertEquals(GoalStatus.State.PENDING, match.goal("masten").state());
    }
  }

  /** A mission text by its name; a word that says it is missing when the mission has none. */
  private static String text(String id) {
    for (MissionDef.Text text : MissionRun.mission(FILE).texts()) {
      if (text.id().equals(id)) {
        return text.text();
      }
    }
    return "(the mission has no text " + id + ")";
  }

  /**
   * Plays the mission from the menu with a pilot that loses its ships one way, and asserts that
   * after each loss the board told that cause's text, from the loss until three seconds had passed
   * or the next ship was in play.
   */
  private static void toldOnTheBoard(String cause, String id, MissionPilot pilot) {
    List<MissionRun.Loss> losses = MissionRun.lossesOnTheBoard(FILE, pilot, 130);
    String text = text(id);
    List<MissionRun.Loss> whole = losses.stream().filter(MissionRun.Loss::whole).toList();
    assertFalse(whole.isEmpty(), cause + ": a ship was lost, and the mission went on");
    for (MissionRun.Loss loss : whole) {
      assertTrue(
          loss.stood(text),
          cause
              + ": after the loss the board showed "
              + loss.frames().getLast()
              + ", where it should say "
              + text);
    }
  }

  @Test
  @Krav("FX_R09.16")
  void eachWayOfLosingAShipIsToldOnTheBoardByItsOwnTextUntilTheNextShipComes() {
    LevelDef level = MissionRun.level(FILE);
    BodyDef planet = MissionScripts.body(level, PLANET);
    TurretDef turret = level.turrets().get(0);
    // The second mission review's defect D2 (docs/adr/0077, addendum): the close defence's text
    // stood for 0.04 s, and a ship lost on the planet's ground was told that the turret saw it.
    // Each cause is flown with every ship of the mission, and the board read from the display.
    // The close defence: over the planet's rim and straight at the turret.
    boolean[] past = {false};
    toldOnTheBoard(
        "the close defence",
        "bränd",
        flight -> {
          if (!flight.flying()) {
            past[0] = false;
            return;
          }
          ShipState ship = flight.ship();
          past[0] |= ship.x() > planet.x() - 40;
          double tx = past[0] ? turret.x() : planet.x();
          double ty = past[0] ? turret.y() : planet.y() + 192;
          double far = Math.max(1, flight.distanceTo(tx, ty));
          flight.steer((tx - ship.x()) / far * 450, (ty - ship.y()) / far * 450, 0.4, false);
        });
    // The ground: at rest west of the planet, and then no key; the ship falls in its shadow.
    boolean[] let = {false};
    double x = planet.x() - 400;
    toldOnTheBoard(
        "the planet's ground",
        "nedfallen",
        flight -> {
          if (!flight.flying()) {
            let[0] = false;
            return;
          }
          let[0] |= flight.distanceTo(x, planet.y()) < 12 && flight.ship().speed() < 6;
          if (!let[0]) {
            flight.flyTo(x, planet.y(), 300, 0);
          }
        });
    // The turret's fire: to a stand in its sight, outside its close defence, and kept there.
    double sx = turret.x() + Math.cos(Math.toRadians(-30)) * 420;
    double sy = turret.y() + Math.sin(Math.toRadians(-30)) * 420;
    toldOnTheBoard(
        "the turret's fire",
        "igen",
        flight -> {
          if (flight.flying()) {
            flight.flyTo(sx, sy, 300, 0);
          }
        });
  }

  @Test
  @Krav("FX_R09.16")
  void aShipLostInTheCloseDefenceLeavesNoMarkOnHowTheNextIsToldLost() {
    LevelDef level = MissionRun.level(FILE);
    BodyDef planet = MissionScripts.body(level, PLANET);
    TurretDef turret = level.turrets().get(0);
    int lives = MissionRun.mission(FILE).start().lives();
    // The flags that tell the causes apart are cleared when the ship leaves the zone, which a
    // ship lost there does in the step it is lost. The first ship into the close defence; the
    // others to a stand in the turret's sight, outside it.
    double sx = turret.x() + Math.cos(Math.toRadians(-30)) * 420;
    double sy = turret.y() + Math.sin(Math.toRadians(-30)) * 420;
    boolean[] past = {false};
    List<MissionRun.Loss> losses =
        MissionRun.lossesOnTheBoard(
            FILE,
            flight -> {
              if (!flight.flying()) {
                past[0] = false;
                return;
              }
              if (flight.view().status(0).lives() < lives) {
                flight.flyTo(sx, sy, 300, 0);
                return;
              }
              ShipState ship = flight.ship();
              past[0] |= ship.x() > planet.x() - 40;
              double tx = past[0] ? turret.x() : planet.x();
              double ty = past[0] ? turret.y() : planet.y() + 192;
              double far = Math.max(1, flight.distanceTo(tx, ty));
              flight.steer((tx - ship.x()) / far * 450, (ty - ship.y()) / far * 450, 0.4, false);
            },
            130);
    assertTrue(losses.size() >= 2 && losses.get(1).whole(), "two ships lost: " + losses);
    assertTrue(
        losses.get(0).stood(text("bränd")), "the first: " + losses.get(0).frames().getLast());
    assertTrue(
        losses.get(1).stood(text("igen")), "the second: " + losses.get(1).frames().getLast());
  }

  /**
   * Flies from the start to a stand in the turret's sight, leaving the start at a time, and back to
   * the start once a ship is lost; until a time.
   *
   * @return the match, flown
   */
  private static MissionRun.Match lostAt(double leave, double until) {
    LevelDef level = MissionRun.level(FILE);
    TurretDef turret = level.turrets().get(0);
    SpawnDef start = level.spawns().get(0);
    int lives = MissionRun.mission(FILE).start().lives();
    double sx = turret.x() + Math.cos(Math.toRadians(-30)) * 420;
    double sy = turret.y() + Math.sin(Math.toRadians(-30)) * 420;
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    match.fly(
        flight -> {
          if (!flight.flying()) {
            return;
          }
          boolean go =
              flight.view().status(0).lives() == lives
                  && flight.view().mission().seconds() >= leave;
          flight.flyTo(go ? sx : start.x(), go ? sy : start.y(), 300, 0);
        },
        until,
        () -> match.mission().over());
    return match;
  }

  /** The mission's time of the first loss of the player's ship; -1 for none. */
  private static double firstLoss(MissionRun.Match match) {
    return match.told(SimEvent.Destroyed.class).stream()
        .filter(lost -> lost.slot() == 0)
        .mapToDouble(lost -> lost.tick() / 120.0)
        .findFirst()
        .orElse(-1);
  }

  @Test
  @Krav("FX_R09.16")
  void theHintAtFortySecondsWaitsUntilALossTextHasStoodLongEnoughToBeRead() {
    // The third mission review's M18 (docs/adr/0077, third addendum): the hint came at a fixed
    // 40 s, and a ship lost just before then had its loss text replaced after about two seconds.
    // A ship is flown into the turret's sight so that it is lost a few seconds before 40 s, and
    // then kept at the start.
    double flight = firstLoss(lostAt(0, 30));
    assertTrue(flight > 0, "the turret takes a ship flown to its sight");
    MissionRun.Match match = lostAt(38.5 - flight, 60);
    double lost = firstLoss(match);
    assertTrue(lost >= 35 && lost < 40, "the ship was lost at " + lost + " s");
    List<SimEvent.MissionText> hints =
        match.told(SimEvent.MissionText.class).stream()
            .filter(text -> text.id().equals("tips"))
            .toList();
    assertEquals(1, hints.size(), "the hint is told once by 60 s");
    double hinted = hints.getFirst().tick() / 120.0;
    assertTrue(
        hinted - lost >= 5 && hinted - lost < 7,
        String.format(
            Locale.ROOT, "the ship was lost at %.2f s and the hint told at %.2f s", lost, hinted));
    // With no ship lost, it comes at 40 s, as before.
    MissionRun.Match calm = lostAt(1000, 45);
    assertEquals(
        List.of(40.0),
        calm.told(SimEvent.MissionText.class).stream()
            .filter(text -> text.id().equals("tips"))
            .map(text -> Math.rint(text.tick() / 12.0) / 10)
            .toList(),
        "the hint with no ship lost");
  }

  @Test
  @Krav("FX_R09.16")
  void theSummaryOfALostMissionNamesEveryWayItIsLost() {
    // The third mission review's M18: the third ship lost ends the mission at once, so the
    // results' summary is what the player reads after it, and it named no cause. It is one text
    // for every loss and cannot know which took the last ship, so it names each: the clock, and
    // each cause the board names when a ship is lost.
    String summary = MissionRun.mission(FILE).summaryLost();
    for (String cause : List.of("tiden", "närförsvaret", "Svartklotets yta", "tornets eld")) {
      assertTrue(summary.contains(cause), "the summary names " + cause + ": " + summary);
    }
    // From the menu, three ships lost on the planet's ground, and the results with the summary
    // typed out stand inside the window (MissionRun.fromMenu).
    LevelDef level = MissionRun.level(FILE);
    BodyDef planet = MissionScripts.body(level, PLANET);
    double x = planet.x() - 400;
    boolean[] let = {false};
    MissionRun.Result result =
        MissionRun.fromMenu(
            FILE,
            flight -> {
              if (!flight.flying()) {
                let[0] = false;
                return;
              }
              let[0] |= flight.distanceTo(x, planet.y()) < 12 && flight.ship().speed() < 6;
              if (!let[0]) {
                flight.flyTo(x, planet.y(), 300, 0);
              }
            },
            130,
            session -> {});
    assertFalse(result.won(), result.told());
    assertTrue(result.seconds() < MissionRun.mission(FILE).timeLimit(), result.told());
  }

  private static double hull(MissionRun.Match match, String name) {
    FreeBodyState turret = MissionScripts.object(match.view(), name);
    assertNotNull(turret, name + " stands");
    return turret.hull();
  }
}
