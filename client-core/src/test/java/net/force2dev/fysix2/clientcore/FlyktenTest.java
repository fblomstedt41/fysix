package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.Ring;
import net.force2dev.fysix2.clientcore.internal.ShippedMatches;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.WaveState;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The shipped mission Flykten (docs/adr/0104 and its addendum, the idea table of chapter 9): out
 * over the system's edge before the world wave of the exploding star Novan comes there. The star
 * goes six and a half seconds in, before any ship can be out, and its wave chases every flight.
 * Novan stands between the ship and the edge; only a run past its flank, where its pull and its
 * sling bonus give speed, stays ahead of the wave, and the way round outside its pull is caught.
 */
class FlyktenTest {

  static final String FILE = "missions/flykten.json";

  /**
   * When the star explodes, as the mission's file says: pinned by the tests below. 5.5 s until the
   * customer's answer of 2026-12-11 made the mission a little easier (docs/adr/0104, addendum
   * 2026-12-11).
   */
  private static final double NOVA = 6.5;

  /** When the warning to start comes: before the last moment a held run can start and win. */
  private static final double WARNING = 2;

  /** The wait before a held run that still wins, late: the wave passes it just after the win. */
  private static final double LATE_WIN = 3.2;

  /**
   * The wait before a held run aimed 500 e past the star that wins so late that the wave's front
   * comes to it while the end is shown. Since Novan stops pulling when it explodes (docs/adr/0132)
   * a run is no longer held back after it, and the front no longer comes to a win at {@link
   * #LATE_WIN} within the two seconds; one at 3.5 s is lost.
   */
  private static final double THROWN_WIN = 3.4;

  /** The mission's world wave, as its file sets it off. */
  private static MissionDef.Action blast(MissionDef mission) {
    for (MissionDef.Event event : mission.events()) {
      for (MissionDef.Action action : event.actions()) {
        if (action.type().equals(MissionDef.Action.EXPLODE)) {
          return action;
        }
      }
    }
    throw new AssertionError("Flykten sets off no wave");
  }

  /** When an event of the mission, set off at a time, happens. */
  private static double at(MissionDef mission, String id) {
    for (MissionDef.Event event : mission.events()) {
      if (event.id().equals(id)) {
        assertEquals(MissionDef.Trigger.TIME, event.when().type(), id + " is set off at a time");
        return event.when().value();
      }
    }
    throw new AssertionError("Flykten has no event " + id);
  }

  /**
   * A pilot with the throttle held all the way: after a wait, the nose at one place until the ship
   * is past the star, and then at the middle of the edge. The rough flight a person makes.
   */
  private static MissionPilot held(double wait, Point first) {
    LevelDef level = MissionRun.level(FILE);
    BodyDef star = MissionScripts.body(level, "Novan");
    Point edge = MissionScripts.middle(level, "systemgränsen");
    return flight -> {
      if (!flight.flying() || flight.view().mission().seconds() < wait) {
        return;
      }
      Point to = flight.ship().x() < star.x() ? first : edge;
      flight.turnTo(Math.atan2(to.y() - flight.ship().y(), to.x() - flight.ship().x()));
      flight.thrust();
    };
  }

  /** A flight and what it showed. */
  private record Flown(MissionRun.Match match, double nearest, double ahead, String told) {}

  /**
   * Flies a pilot to the mission's end: how near the star the ship came, and how far ahead of the
   * wave's front it was when it was out (negative when it was not out).
   */
  private static Flown fly(String name, MissionPilot pilot) {
    LevelDef level = MissionRun.level(FILE);
    BodyDef star = MissionScripts.body(level, "Novan");
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    double[] nearest = {Double.MAX_VALUE};
    match.fly(
        flight -> {
          nearest[0] =
              Math.min(
                  nearest[0],
                  Math.hypot(flight.ship().x() - star.x(), flight.ship().y() - star.y()));
          pilot.fly(flight);
        },
        40,
        () -> match.mission().over());
    double ahead = -1;
    if (match.mission().won() && match.view().waveCount() > 0) {
      WaveState wave = match.view().wave(0);
      ahead =
          Math.hypot(match.view().ship(0).x() - wave.x(), match.view().ship(0).y() - wave.y())
              - wave.radius();
    }
    List<SimEvent.MissionText> texts = match.told(SimEvent.MissionText.class);
    String told =
        String.format(
            Locale.ROOT,
            "%s: %s at %.2f s, %s, nearest the star %.0f, ahead of the wave %.0f, last told %s",
            name,
            match.mission().won() ? "won" : "lost",
            match.mission().seconds(),
            match.view().status(0).destroyed() ? "destroyed" : "whole",
            nearest[0],
            ahead,
            texts.isEmpty() ? "" : texts.getLast().id());
    return new Flown(match, nearest[0], ahead, told);
  }

  @Test
  @Krav({"FX_R09.16", "FX_R14.20"})
  void flyktenIsWonFromTheMenuOutAheadOfTheStarsWave() {
    MissionRun.Result result = MissionRun.fromMenu(FILE, 60);
    assertTrue(result.won(), result.told());
    assertEquals("Flykten: uppdraget klart", result.title());
    assertEquals(GoalStatus.State.DONE, result.goal("ut"));
    // The scripted pilot's run: 3 stars (8.4 s, no damage), after the star exploded at 6.5 s.
    assertEquals(3, result.stars(), result.told());
    assertEquals(3, result.kept());
    assertTrue(result.seconds() > NOVA, result.told());
  }

  @Test
  @Krav("FX_R09.16")
  void novanStopsPullingAndBurningWhenItExplodes() {
    // The levels review of W9, N5: after Novan "exploded" it still stood, pulled and burnt
    // (docs/adr/0132). The mission turns its gravity off as it explodes, and its heat goes with it.
    LevelDef level = MissionRun.level(FILE);
    BodyDef star = MissionScripts.body(level, "Novan");
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    int novan = 0;
    while (!match.view().body(novan).id().equals("Novan")) {
      novan++;
    }
    final int index = novan;
    MissionPilot idle = flight -> {};
    match.fly(idle, NOVA, () -> match.mission().seconds() >= NOVA - 0.1);
    assertFalse(match.mission().over());
    assertTrue(match.view().body(index).heat() > 0, "it burns before");
    assertTrue(match.view().gravityAt(star.x() + 600, star.y()).x() < 0, "and pulls");
    match.fly(idle, 1, () -> match.mission().seconds() >= NOVA + 0.1);
    assertTrue(match.mission().seconds() >= NOVA + 0.1, "the mission went on past the nova");
    assertFalse(match.view().body(index).star(), "it burns no more");
    assertEquals(0, match.view().body(index).heat());
    assertEquals(0, match.view().gravityAt(star.x() + 600, star.y()).x(), "nor pulls");
    assertEquals(0, match.view().gravityAt(star.x(), star.y() + 600).y());
  }

  @Test
  @Krav({"FX_R09.16", "FX_R14.20"})
  void theStarExplodesBeforeAnyShipIsOutAndItsWaveIsDeadlyAsFarAsTheEdge() {
    MissionDef mission = MissionRun.mission(FILE);
    LevelDef level = MissionRun.level(FILE);
    TuningSet tuning = ShippedMatches.tuning(MissionRun.shipped());
    ShipDef fighter = ShippedMatches.fighter(MissionRun.shipped());
    BodyDef star = MissionScripts.body(level, "Novan");
    // The requirements audit's N4 (docs/adr/0104, addendum): the times pinned. The warning before
    // the run passes the star, the explosion before any ship is out.
    assertEquals(NOVA, at(mission, "novan"), "the star explodes at 6.5 s");
    assertEquals(WARNING, at(mission, "varning"), "the warning to start at 2 s");
    MissionDef.Action blast = blast(mission);
    assertEquals(MissionDef.Action.WORLD_WAVE, blast.option(), "a world wave");
    assertEquals(star.x(), blast.x());
    assertEquals(star.y(), blast.y(), "from the star's centre");
    // Played: the wave is told as it starts, with the whole level for its reach, while the
    // script's ship is on its way out past the star, not yet out.
    Flown script = fly("the script", MissionRun.script(FILE));
    List<SimEvent.Exploded> waves = script.match().told(SimEvent.Exploded.class);
    assertEquals(1, waves.size(), waves.toString());
    double far =
        Math.hypot(
            Math.max(star.x(), level.width() - star.x()),
            Math.max(star.y(), level.height() - star.y()));
    assertEquals(far, waves.get(0).reach(), 1e-9, "to the farthest corner of the field");
    assertEquals(NOVA * 120, (double) waves.get(0).tick(), 1);
    long warned =
        script.match().told(SimEvent.MissionText.class).stream()
            .filter(t -> t.id().equals("varning"))
            .findFirst()
            .orElseThrow()
            .tick();
    assertTrue(script.match().mission().won(), script.told());
    // The ship was out ahead of the wave's front, which was coming behind it. Whether the front
    // is in the picture is measured against the pane, as a person sees it, in
    // everyWinSeesTheStarExplodeAndItsWaveCrossThePicture.
    assertTrue(script.ahead() > 0, script.told());
    // A ship the wave takes inside the edge, with a full shield and hull, is destroyed: so none
    // is thrown out over the edge by the wave that took it.
    ZoneDef edge = MissionScripts.zone(level, "systemgränsen");
    double nearest = Double.MAX_VALUE;
    for (Point corner : edge.points()) {
      nearest = Math.min(nearest, corner.x() - star.x());
    }
    double within = tuning.value("wave.damageReach") * far;
    double hurt = blast.value() * tuning.value("wave.damagePerImpulse") * (1 - nearest / within);
    assertTrue(
        hurt > fighter.hull() + fighter.shield(),
        "at the edge, " + nearest + " e out, the wave takes " + hurt);
    // And the warning came before the script's run passed the star.
    assertTrue(warned < 3.0 * 120, "warned at tick " + warned);
  }

  @Test
  @Krav({"FX_R09.16", "FX_R14.20"})
  void aShipThatWaitsForTheWaveByTheEdgeIsDestroyedAndOneFarOffLosesWhenTheWaveComesThere() {
    // The shortcut of riding the wave: a ship that waits just inside the edge, for the wave to
    // throw it over. And one that waits far off to the north-west, where the wave does it no
    // harm: the mission is lost when the wave comes to the edge first, and the board says so.
    List<String> runs = new ArrayList<>();
    for (double[] place : new double[][] {{6300, 4500}, {6000, 5000}, {1000, 8500}}) {
      Flown waiting =
          fly(
              "waiting at " + place[0] + ", " + place[1],
              flight -> {
                if (flight.flying()) {
                  flight.flyTo(place[0], place[1], 700, 0);
                }
              });
      runs.add(waiting.told());
      assertFalse(waiting.match().mission().won(), waiting.told() + "; all: " + runs);
      assertEquals(place[0] > 3000, waiting.match().view().status(0).destroyed(), waiting.told());
    }
    Flown far =
        fly(
            "far off",
            flight -> {
              if (flight.flying()) {
                flight.flyTo(1000, 8500, 700, 0);
              }
            });
    assertTrue(far.told().endsWith("last told sent"), far.told());
    double comes = NOVA + (6500 - 3000) / 800.0;
    assertEquals(comes, far.match().mission().seconds(), 0.05, "lost as the wave comes there");
  }

  @Test
  @Krav("FX_R09.16")
  void theWayRoundOutsideTheStarsPullIsCaughtByTheWaveAndOnlyARunPastItsFlankGetsOut() {
    LevelDef level = MissionRun.level(FILE);
    BodyDef star = MissionScripts.body(level, "Novan");
    // The mission review's D1 (docs/adr/0104, addendum): the throttle held all the way, the nose
    // at a place north of the star until past it and then at the edge. Its two ways round, and a
    // sweep of others; every one that keeps 1 000 e or more from the star's centre is lost.
    List<Point> ways = new ArrayList<>();
    ways.add(new Point(2000, 6400));
    ways.add(new Point(2000, 5200));
    for (double x = 1000; x <= 4000; x += 1000) {
      for (double up = 1300; up <= 3400; up += 700) {
        ways.add(new Point(x, star.y() + up));
      }
    }
    List<String> round = new ArrayList<>();
    int wide = 0;
    for (Point way : ways) {
      Flown flown = fly("held at " + way, held(0, way));
      round.add(flown.told());
      if (flown.nearest() >= 1000) {
        wide++;
        assertFalse(flown.match().mission().won(), flown.told() + "; all: " + round);
      }
    }
    assertTrue(wide >= 12, "most of the sweep is a way round: " + round);
    // The same held throttle at the flank, 500 or 600 e out from the star's centre, wins after a
    // wait of up to two seconds: the run a person makes after the briefing.
    for (double wait : new double[] {0, 1, 2}) {
      for (double out : new double[] {500, 600}) {
        Flown flown =
            fly("flank " + out + " after " + wait, held(wait, new Point(3000, 4500 + out)));
        assertTrue(flown.match().mission().won(), flown.told());
        assertFalse(flown.match().told(SimEvent.SlingBonus.class).isEmpty(), flown.told());
      }
    }
  }

  @Test
  @Krav("FX_R09.16")
  void eachLossIsToldByWhatCausedIt() {
    // The mission review's D3 (docs/adr/0104, addendum). Straight at the star: its heat or its
    // surface, before it explodes. The way round: the wave takes the ship. Far off: the wave
    // comes to the edge first.
    Flown dive =
        fly(
            "dive",
            flight -> {
              if (flight.flying()) {
                flight.turnTo(0);
                flight.thrust();
              }
            });
    assertTrue(dive.match().view().status(0).destroyed(), dive.told());
    assertTrue(dive.match().mission().seconds() < NOVA, dive.told());
    assertTrue(dive.told().endsWith("last told stjärnan"), dive.told());
    Flown wide = fly("round", held(0, new Point(2000, 6400)));
    assertTrue(wide.told().endsWith("last told tagen"), wide.told());
    assertTrue(wide.match().view().status(0).destroyed(), wide.told());
    // A pilot who does nothing falls toward the star and is taken by the wave on the way.
    Flown idle = fly("idle", flight -> {});
    assertFalse(idle.match().mission().won(), idle.told());
    // The texts name what the board says, and the summary names every end.
    MissionDef mission = MissionRun.mission(FILE);
    String lost = mission.summaryLost();
    assertTrue(lost.contains("hetta") && lost.contains("tryckvåg") && lost.contains("gränsen"));
    // The script's run, and every win, is out after the star exploded: the win's summary of a
    // wave behind the ship is true.
    Flown script = fly("the script", MissionRun.script(FILE));
    assertTrue(script.match().mission().seconds() > NOVA, script.told());
    assertTrue(mission.summaryWon().contains("tryckvåg"));
    assertEquals(0, script.match().mission().damage(), "clear of the heat: " + script.told());
    assertTrue(script.nearest() > 400 && script.nearest() < 700, script.told());
  }

  @Test
  @Krav({"FX_R09.16", "FX_R14.20"})
  void aShipThatHasWonIsWholeWhileTheEndIsShownThoughTheWavePassesIt() {
    // The W9 gate's levels review, D1 (docs/adr/0104, addendum 2026-12-11): the game shows the
    // world for two seconds after the end, and the wave, still deadly just past the edge, took 12
    // of 28 rough wins in that time; the results then counted a loss and a crash. A late win,
    // played from the menu, through the end and to the results: the front comes to the ship after
    // the win, and throws it (its speed jumps), and the ship is whole.
    LevelDef level = MissionRun.level(FILE);
    BodyDef star = MissionScripts.body(level, "Novan");
    boolean[] passed = {false};
    boolean[] gone = {false};
    double[] speed = {Double.NaN};
    MissionRun.Result result =
        MissionRun.fromMenu(
            FILE,
            held(THROWN_WIN, new Point(star.x(), star.y() + 500)),
            60,
            session -> {
              var view = session.view();
              if (!view.mission().won()) {
                return;
              }
              gone[0] |= view.status(0).destroyed();
              double now = view.ship(0).speed();
              for (int w = 0; w < view.waveCount(); w++) {
                WaveState wave = view.wave(w);
                double away = Math.hypot(view.ship(0).x() - wave.x(), view.ship(0).y() - wave.y());
                passed[0] |= now > speed[0] + 100 && wave.radius() + 200 > away;
              }
              speed[0] = now;
            });
    assertTrue(result.won(), result.told());
    assertFalse(gone[0], "the ship that had won was destroyed while the end was shown");
    assertTrue(
        passed[0], "the front came to the ship and threw it after the win: " + result.told());
    String row =
        result.lines().stream()
            .filter(line -> line.startsWith("Spelare 1"))
            .findFirst()
            .orElseThrow();
    // Spelare 1, then shots, hits, kills, losses and crashes.
    java.util.regex.Matcher counted =
        java.util.regex.Pattern.compile("Spelare 1\\s+\\d+\\s+\\d+\\s+\\d+\\s+(\\d+)\\s+(\\d+)\\s")
            .matcher(row);
    assertTrue(counted.find(), row);
    assertEquals("0", counted.group(1), "no loss: " + row);
    assertEquals("0", counted.group(2), "no crash: " + row);
  }

  /** The shortest time the wave's ring must stand in the picture in a win, in seconds. */
  private static final double SEEN = 1.0;

  /** What a run from the menu showed of the wave, and when the board had typed the warning. */
  private record Seen(MissionRun.Result result, double ringSeconds, double warned) {}

  /**
   * Plays a pilot from the menu, as a person sees it in a window of 1280 × 720: for how long a
   * wave's ring crosses the picture, from the start to the results, and when the board has typed
   * the whole warning, on the mission's clock.
   */
  private static Seen seen(MissionPilot pilot) {
    String warning = text(MissionRun.mission(FILE), "varning");
    double[] ring = {0};
    double[] warned = {Double.NaN};
    MissionRun.Result result =
        MissionRun.fromMenu(
            FILE,
            pilot,
            60,
            session -> {
              if (Double.isNaN(warned[0]) && MissionRun.board(session).equals(warning)) {
                warned[0] = session.view().mission().seconds();
              }
              boolean shown = false;
              for (GamePane pane : session.panes(1280, 720)) {
                for (Ring r : pane.rings()) {
                  shown |= crosses(r, pane.width(), pane.height());
                }
              }
              if (shown) {
                ring[0] += MissionRun.FRAME;
              }
            });
    return new Seen(result, ring[0], warned[0]);
  }

  /** Whether a ring's front passes through a pane of that size: some of it is in the picture. */
  private static boolean crosses(Ring ring, int width, int height) {
    double nearX = Math.max(0, Math.max(-ring.centerX(), ring.centerX() - width));
    double nearY = Math.max(0, Math.max(-ring.centerY(), ring.centerY() - height));
    double farX = Math.max(Math.abs(ring.centerX()), Math.abs(ring.centerX() - width));
    double farY = Math.max(Math.abs(ring.centerY()), Math.abs(ring.centerY() - height));
    return Math.hypot(nearX, nearY) <= ring.radius() && ring.radius() <= Math.hypot(farX, farY);
  }

  /** A text of the mission by its id. */
  private static String text(MissionDef mission, String id) {
    return mission.texts().stream().filter(t -> t.id().equals(id)).findFirst().orElseThrow().text();
  }

  @Test
  @Krav({"FX_R09.16", "FX_R14.20"})
  void everyWinSeesTheStarExplodeAndItsWaveCrossThePicture() {
    // The W9 gate's levels review, round 2, D1 (docs/adr/0104, addendum 2026-12-11, the wave
    // seen): with the star going at 6.5 s, the fastest wins were some 2 200 e ahead of it, and the
    // ring never crossed the 1 280 × 720 pane in the script's run and in held runs started at once
    // aimed 400-800 e out. Played from the menu, as a person sees it: the script, those runs, and
    // later ones. In each win the ring stands in the picture for a second or more.
    LevelDef level = MissionRun.level(FILE);
    BodyDef star = MissionScripts.body(level, "Novan");
    List<String> runs = new ArrayList<>();
    int wins = 0;
    List<double[]> flights = new ArrayList<>();
    flights.add(null);
    for (double out : new double[] {400, 600, 800}) {
      flights.add(new double[] {0, out});
    }
    flights.add(new double[] {2, 600});
    flights.add(new double[] {LATE_WIN, 500});
    for (double[] flight : flights) {
      String name = flight == null ? "the script" : "held " + flight[0] + " s, " + flight[1] + " e";
      Seen seen =
          seen(
              flight == null
                  ? MissionRun.script(FILE)
                  : held(flight[0], new Point(star.x(), star.y() + flight[1])));
      String told =
          String.format(
              Locale.ROOT,
              "%s: %s at %.2f s, the ring in the picture %.2f s",
              name,
              seen.result().won() ? "won" : "lost",
              seen.result().seconds(),
              seen.ringSeconds());
      runs.add(told);
      if (!seen.result().won()) {
        continue;
      }
      wins++;
      assertTrue(seen.ringSeconds() >= SEEN, told + "; all: " + runs);
    }
    assertEquals(flights.size(), wins, "every one of these runs wins: " + runs);
  }

  @Test
  @Krav("FX_R09.16")
  void theWholeWarningIsTypedBeforeTheLastStartThatWins() {
    // The W9 gate's levels review, round 2, N2: "Starta nu!" was on the board by 2.23 s, but the
    // whole warning was typed only at 3.60 s, after the last held start that wins (about 3.2 s
    // turning first, 3.3 s held). Played from the menu: the board has typed it all before that.
    Seen seen = seen(MissionRun.script(FILE));
    assertTrue(seen.warned() < LATE_WIN, "the whole warning typed at " + seen.warned() + " s");
    assertTrue(seen.warned() > WARNING, "after it came: " + seen.warned() + " s");
  }

  @Test
  @Krav("FX_R09.16")
  void aRunStartedOneSecondAfterTheWarningStillWinsAndOneStartedAtFourSecondsDoesNot() {
    // The customer's answer of 2026-12-11 (docs/adr/0104, addendum 2026-12-11): a little easier,
    // the warning before the last chance to start, the sling still the only way out. At the gate
    // the last held run that won started at about 2 s, aimed 450-650 e out, and the warning came
    // at 2.5 s. Now the warning comes at 2 s; a held run started a second after it still wins aimed
    // 500 or 600 e out, and one started at 4 s loses wherever it aims.
    LevelDef level = MissionRun.level(FILE);
    BodyDef star = MissionScripts.body(level, "Novan");
    assertEquals(WARNING, at(MissionRun.mission(FILE), "varning"));
    for (double out : new double[] {500, 600}) {
      Flown late =
          fly(
              "flank " + out + " after " + (WARNING + 1),
              held(WARNING + 1, new Point(3000, 4500 + out)));
      assertTrue(late.match().mission().won(), late.told());
    }
    List<String> tooLate = new ArrayList<>();
    for (double out = 300; out <= 1500; out += 100) {
      Flown flown = fly("flank " + out + " after 4", held(4, new Point(star.x(), star.y() + out)));
      tooLate.add(flown.told());
      assertFalse(flown.match().mission().won(), flown.told() + "; all: " + tooLate);
    }
  }
}
