package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.force2dev.fysix2.clientcore.internal.Texts;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.MissionStatus;
import net.force2dev.fysix2.sim.api.PredictedPath;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimConstants;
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

  /**
   * A try flown as a person's likely mistake (the third mission review's N1): the script's own push
   * south, then the rest of what the goal allows burnt along the flight from a fixed time instead
   * of at the nearest point. With {@code brake}, the brake held in front of the lane, outside the
   * giant's pull, until what the goal allows is spent.
   *
   * @param match the match, flown to its end
   * @param out the ship's speed when it first came out of the giant's pull; -1 if it never did
   * @param promised the ship's speed in each frame just after the text "runt" was told
   * @param lane the ship's speed when it came into the lane; -1 if it never did
   * @param fastest the ship's highest speed out of the giant's pull; -1 if it never came out
   */
  private record Try(
      MissionRun.Match match, double out, List<Double> promised, double lane, double fastest) {}

  private static Try burnFrom(double from, boolean brake) {
    return burnFrom(from, brake, 0.1, false);
  }

  /**
   * A try as {@link #burnFrom(double, boolean)} flies it, with some of what the goal allows kept
   * back from the burn, and that rest burnt along the flight once out of the giant's pull, up to
   * the lane's speed, when the pilot tops up.
   *
   * @param keep how much of what the goal allows is kept back from the burn
   * @param topUp whether the rest is burnt out of the pull
   */
  private static Try burnFrom(double from, boolean brake, double keep, boolean topUp) {
    MissionDef mission = MissionRun.mission(FILE);
    double budget = MissionScripts.goal(mission, "leden").fuelLimit();
    LevelDef level = MissionRun.level(FILE);
    ZoneDef lane = MissionScripts.zone(level, "fyrleden");
    double range = level.bodies().get(0).range();
    double front = lane.points().get(0).y();
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    int[] frame = {0};
    double[] nearest = {Double.MAX_VALUE};
    boolean[] pushed = {false};
    double[] out = {-1};
    double[] into = {-1};
    double[] fastest = {-1};
    double asked = MissionScripts.goal(mission, "leden").minSpeed();
    List<Double> promised = new ArrayList<>();
    int[] heard = {0};
    match.fly(
        flight -> {
          if (!flight.flying()) {
            return;
          }
          ShipState ship = flight.ship();
          BodyState giant = flight.body("Jätten");
          double rx = ship.x() - giant.x();
          double ry = ship.y() - giant.y();
          double r = Math.hypot(rx, ry);
          if (out[0] < 0 && r > range) {
            out[0] = ship.speed();
          }
          if (r > range) {
            fastest[0] = Math.max(fastest[0], ship.speed());
          }
          if (into[0] < 0 && MissionScripts.inside(lane, ship.x(), ship.y())) {
            into[0] = ship.speed();
          }
          // The speed in the frame after the text "runt" was told.
          for (SimEvent event : match.events.subList(heard[0], match.events.size())) {
            if (event instanceof SimEvent.MissionText text && text.id().equals("runt")) {
              promised.add(ship.speed());
            }
          }
          heard[0] = match.events.size();
          double burnt = flight.view().mission().fuel();
          if (topUp && r > range) {
            // Out of the pull below the lane's speed, the rest along the flight, up to it.
            if (pushed[0] && burnt < budget - 0.03 && ship.speed() < asked + 1) {
              if (flight.turnTo(Math.atan2(ship.velocityY(), ship.velocityX())) < Flight.EXACT) {
                flight.push(ship.velocityX(), ship.velocityY(), Flight.EXACT);
              }
            }
            return;
          }
          if (!pushed[0] && frame[0]++ % 6 == 0) {
            // Where the path ahead comes nearest the giant, with the engine off, as the script's
            // push looks.
            PredictedPath path =
                flight
                    .view()
                    .predictPath(ship.x(), ship.y(), ship.velocityX(), ship.velocityY(), 45, 450);
            nearest[0] = path.endsOn().isEmpty() ? r : 0;
            for (int p = 0; p < path.points().size() && path.endsOn().isEmpty(); p++) {
              Vec2 point = path.points().get(p);
              nearest[0] =
                  Math.min(nearest[0], Math.hypot(point.x() - giant.x(), point.y() - giant.y()));
            }
          }
          boolean falling = rx * ship.velocityX() + ry * ship.velocityY() <= 0;
          if (!pushed[0] && falling && nearest[0] < giant.radius() * 1.3 && burnt < budget * 0.45) {
            double way = rx * ship.velocityY() - ry * ship.velocityX() < -r ? -1 : 1;
            flight.push(
                way * -ry / r * flight.engine(), way * rx / r * flight.engine(), Flight.EXACT);
            return;
          }
          pushed[0] |= burnt > 0.05;
          if (flight.view().mission().seconds() >= from && burnt < budget - keep) {
            if (flight.turnTo(Math.atan2(ship.velocityY(), ship.velocityX())) < Flight.EXACT) {
              flight.push(ship.velocityX(), ship.velocityY(), Flight.EXACT);
            }
          } else if (brake
              && r > range
              && ship.y() > front - 100
              && ship.y() < front
              && burnt < budget - 0.04) {
            flight.brake();
          }
        },
        mission.timeLimit() + 5,
        () -> match.mission().over());
    return new Try(match, out[0], promised, into[0], fastest[0]);
  }

  /** How a try ended, in a line; and what is wrong with how it ended, if anything. */
  private static String ended(Try flown, String at, List<String> wrong) {
    MissionDef mission = MissionRun.mission(FILE);
    double asked = MissionScripts.goal(mission, "leden").minSpeed();
    // The texts that tell why a try is over: out of the giant's pull too slow, back toward it,
    // and into the lane too slow.
    List<String> endings = List.of("sakta", "tillbaka", "leden");
    MissionStatus end = flown.match().mission();
    SimEvent.MissionText last = flown.match().told(SimEvent.MissionText.class).getLast();
    boolean struck =
        flown.match().told(SimEvent.Destroyed.class).stream().anyMatch(lost -> lost.slot() == 0);
    double standing = end.seconds() - last.tick() * SimConstants.TICK_SECONDS;
    if (!end.won() && end.seconds() >= mission.timeLimit()) {
      wrong.add(at + ": on the clock");
    } else if (!end.won() && !struck && !endings.contains(last.id())) {
      wrong.add(at + ": ended with the text " + last.id());
    } else if (!end.won() && !struck && standing < 5) {
      wrong.add(at + ": the text stood " + round(standing) + " s before the end");
    }
    for (double speed : flown.promised()) {
      if (speed < asked) {
        wrong.add(at + ": runt told at " + round(speed));
      }
    }
    String how =
        end.won() ? "won" : struck ? "struck the giant" : "told " + last.id() + ", and lost";
    return String.format(
        Locale.ROOT,
        "%s: %s at %.1f s, out of the pull at %.0f",
        at,
        how,
        end.seconds(),
        flown.out());
  }

  @Test
  @Krav("FX_R09.16")
  void aBurnMadeTooEarlyOrTooLateEndsTheTryBeforeTheClockAndTheBoardSaysWhy() {
    // The third mission review's D6 (docs/adr/0077, third addendum): of 33 tries flown as a
    // person's likely mistake, the rest of what the goal allows burnt from a fixed time between
    // 8 and 40 s instead of at the nearest point, 12 ran silently to the clock, and the text
    // "runt" promised the lane to ships that never reached it at its speed. Now each try is won,
    // or ends before the clock: the ship strikes the giant (one life, and the summary names it),
    // or the board tells why the try is over, and that text stands long enough to be read before
    // the mission ends. "runt" is told only to a ship out of the giant's pull at the lane's speed.
    List<String> table = new ArrayList<>();
    List<String> wrong = new ArrayList<>();
    for (int at = 8; at <= 40; at++) {
      table.add(ended(burnFrom(at, false), at + " s", wrong));
    }
    assertEquals(List.of(), wrong, String.join("; ", table));
    MissionDef mission = MissionRun.mission(FILE);
    // A ship that strikes the giant ends the mission at once, so the results' summary is what
    // the player reads: it names the giant, the speed and the meter.
    assertTrue(
        mission.summaryLost().contains("inte på den")
            && mission.summaryLost().contains("450")
            && mission.summaryLost().contains("98"),
        mission.summaryLost());
    // Where the allowance matters, at the burn, the board says that the meter's 98 is the limit:
    // the tank starts full, the display writes it in whole numbers, and what the goal allows
    // leaves it at 97.5, which shows as 98, while anything less shows as 97.
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    double full = match.view().status(0).fuel();
    double limit = full - MissionScripts.goal(mission, "leden").fuelLimit();
    assertEquals("98", Texts.number(limit, 0));
    assertEquals("97", Texts.number(Math.nextDown(limit), 0));
    String deep =
        mission.texts().stream()
            .filter(text -> text.id().equals("djupet"))
            .findFirst()
            .orElseThrow()
            .text();
    assertTrue(deep.contains("Mätaren får visa 98, inte 97"), deep);
  }

  @Test
  @Krav("FX_R09.16")
  void aShipThatComesIntoTheLaneTooSlowIsToldSoAndTheTryEnds() {
    // Out of the giant's pull at the lane's speed, the speed cannot fall below it by itself; the
    // brake can. A try that came out barely fast enough (the burn from 16 s), and then the brake
    // held in front of the lane until what the goal allows was spent.
    Try braked = burnFrom(16, true);
    List<String> wrong = new ArrayList<>();
    String how = ended(braked, "16 s, braked", wrong);
    assertEquals(List.of(), wrong, how);
    MissionDef mission = MissionRun.mission(FILE);
    double asked = MissionScripts.goal(mission, "leden").minSpeed();
    assertTrue(braked.out() >= asked, how);
    assertTrue(
        braked.lane() > 0 && braked.lane() < asked, how + ", into the lane at " + braked.lane());
    assertEquals("leden", braked.match().told(SimEvent.MissionText.class).getLast().id(), how);
    assertTrue(
        braked.match().mission().fuel() <= MissionScripts.goal(mission, "leden").fuelLimit());
  }

  @Test
  @Krav("FX_R09.16")
  void aTryOutOfThePullJustUnderTheLanesSpeedThatTopsUpToItIsNotEndedForBeingSlow() {
    // The W8 gate's mission review, D6 (docs/adr/0091): out of the giant's pull, the engine brings
    // a ship to the lane's 450 and no further, and the lane takes 450. Its flight M4: the burn from
    // 14.5 to 35.5 s with some of the allowance kept back, and that rest burnt along the flight
    // once out of the pull. Eleven of twelve came out at 401 to 449.8 and were told at once that
    // the try was over; nine then reached 450 within the allowance, were told "runt", and were
    // ended six seconds after the first text all the same. Now a try that reaches the lane's
    // speed out of the pull goes on, and every try still ends before the clock with its reason
    // on the board.
    MissionDef mission = MissionRun.mission(FILE);
    double asked = MissionScripts.goal(mission, "leden").minSpeed();
    double budget = MissionScripts.goal(mission, "leden").fuelLimit();
    List<String> table = new ArrayList<>();
    List<String> wrong = new ArrayList<>();
    int slowThenFast = 0;
    for (double from : new double[] {14.5, 15.0, 15.5, 34.0, 34.5, 35.5}) {
      for (double keep : new double[] {0.1, 0.3}) {
        String at = from + " s, " + keep + " kept";
        Try flown = burnFrom(from, false, keep, true);
        String how = ended(flown, at, wrong);
        List<String> texts =
            flown.match().told(SimEvent.MissionText.class).stream().map(t -> t.id()).toList();
        boolean fast = flown.fastest() >= asked && flown.match().mission().fuel() <= budget;
        slowThenFast += fast && texts.contains("sakta") ? 1 : 0;
        if (fast && !flown.match().mission().won() && texts.getLast().equals("sakta")) {
          wrong.add(at + ": reached " + round(flown.fastest()) + " out of the pull, and was ended");
        }
        table.add(how + ", fastest out of the pull " + round(flown.fastest()) + ", texts " + texts);
      }
    }
    assertEquals(List.of(), wrong, String.join("; ", table));
    assertTrue(slowThenFast > 0, "some came out slow and topped up: " + String.join("; ", table));
    // The text told when a ship comes out slow says what the lane takes and what the engine can
    // still give, not that the try is over.
    String slow =
        mission.texts().stream()
            .filter(text -> text.id().equals("sakta"))
            .findFirst()
            .orElseThrow()
            .text();
    assertFalse(slow.contains("Försöket är över"), slow);
    assertTrue(slow.contains("når motorn 450"), slow);
  }

  @Test
  @Krav("FX_R09.16")
  void theZonesOfOpenSpaceLieWhereTheGiantDoesNotPullAndCoverTheFieldBeyondItsPull() {
    // The rule "out of the pull below 450" rests on this: where the two zones are, nothing pulls,
    // so a ship's speed there only falls back to the soft cap and the engine does not raise it
    // above it (FX_R04.15). Every side of each zone lies outside the giant's range, and every
    // place of the field beyond the range, but for a strip of 50 e along it, lies in one of them.
    LevelDef level = MissionRun.level(FILE);
    BodyDef giant = level.bodies().get(0);
    List<ZoneDef> open =
        List.of(
            MissionScripts.zone(level, "utanför draget i norr"),
            MissionScripts.zone(level, "utanför draget i söder"));
    List<String> wrong = new ArrayList<>();
    for (ZoneDef zone : open) {
      List<Point> corners = zone.points();
      for (int k = 0; k < corners.size(); k++) {
        Point a = corners.get(k);
        Point b = corners.get((k + 1) % corners.size());
        double dx = b.x() - a.x();
        double dy = b.y() - a.y();
        double t =
            Math.max(
                0,
                Math.min(
                    1,
                    ((giant.x() - a.x()) * dx + (giant.y() - a.y()) * dy) / (dx * dx + dy * dy)));
        double near = Math.hypot(a.x() + t * dx - giant.x(), a.y() + t * dy - giant.y());
        if (near < giant.range()) {
          wrong.add(zone.id() + ": a side " + Math.round(near) + " e from the giant's middle");
        }
      }
    }
    for (double x = 50; x < level.width(); x += 100) {
      for (double y = 50; y < level.height(); y += 100) {
        double far = Math.hypot(x - giant.x(), y - giant.y());
        double px = x;
        double py = y;
        if (far > giant.range() + 50 && open.stream().noneMatch(zone -> within(zone, px, py))) {
          wrong.add("(" + x + ", " + y + ") lies in neither zone");
        }
      }
    }
    assertEquals(List.of(), wrong);
  }

  /** Tells whether a point lies inside a zone's outline, of any shape. */
  private static boolean within(ZoneDef zone, double x, double y) {
    boolean in = false;
    List<Point> corners = zone.points();
    for (int i = 0, j = corners.size() - 1; i < corners.size(); j = i++) {
      Point a = corners.get(i);
      Point b = corners.get(j);
      if ((a.y() > y) != (b.y() > y)
          && x < (b.x() - a.x()) * (y - a.y()) / (b.y() - a.y()) + a.x()) {
        in = !in;
      }
    }
    return in;
  }

  private static String round(double value) {
    return String.format(Locale.ROOT, "%.1f", value);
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
