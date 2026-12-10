package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.force2dev.fysix2.clientcore.GoalPicture.Place;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.GameSession;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The goals on the screen and the map in missions the game ships with (FX_R10.08, FX_R16.08,
 * docs/adr/0067 and 0070, the third audit), for the kinds the shipped files have and the test
 * missions have not flown: a hold goal and laps round a body in the tutorial, a cargo carried to
 * its place and a body that circles a fixed point in Kometen, and crystals fetched one by one in
 * Samlaren. Each is flown from the menu by its own script, and three times a second the display's
 * list, the rings in the world and the dots on the radar are read whole and compared with the table
 * in {@link GoalPicture}; in the frame after, with the map key held, the map with the table in
 * {@link MapPicture}.
 */
class ShippedGoalsOnScreenTest {

  private static final int WIDTH = 1280;
  private static final int HEIGHT = 720;

  /** What was seen of one goal while the mission was flown. */
  private static final class Seen {
    boolean hidden;
    int pending;
    boolean settled;
    int mostPlaces;
    int fewestPlaces = Integer.MAX_VALUE;
    double moved;
    Place first;
  }

  /** Reads the screen while a mission is flown. */
  private static final class Watch implements Consumer<GameSession> {
    final MissionDef mission;
    final LevelDef level;
    final Map<String, Seen> seen = new LinkedHashMap<>();
    int frame;
    int read;
    boolean mapHeld;

    Watch(String file) {
      mission = MissionRun.mission(file);
      level = MissionRun.level(file);
      for (MissionDef.Goal goal : mission.goals()) {
        seen.put(goal.id(), new Seen());
      }
    }

    @Override
    public void accept(GameSession session) {
      if (session.menu() != null) {
        return;
      }
      frame++;
      WorldView view = session.view();
      String when = "in " + mission.name() + " at " + view.mission().seconds() + " s";
      if (mapHeld) {
        // The frame just made had the map key held: the pane is the map.
        GamePane map = session.panes(WIDTH, HEIGHT).get(0);
        session.input().keyUp("N");
        mapHeld = false;
        MapPicture.assertShows(
            map,
            level,
            view,
            GoalPicture.marks(mission, level, view),
            List.of(0),
            List.of(Palette.MINT),
            when);
        return;
      }
      if (frame % 20 != 0) {
        return;
      }
      read++;
      GamePane pane = session.panes(WIDTH, HEIGHT).get(0);
      List<String> wanted = GoalPicture.displayLines(mission, view.mission().goals());
      List<String> listed = GoalPicture.listed(pane);
      assertEquals(GoalPicture.fitted(wanted, listed), listed, "the display's list " + when);
      List<Place> marks = GoalPicture.marks(mission, level, view);
      GoalPicture.assertRingedInTheWorld(pane, view, marks, when);
      GoalPicture.assertDottedOnTheRadar(pane, view, marks, when);
      for (int g = 0; g < mission.goals().size(); g++) {
        GoalStatus status = view.mission().goals().get(g);
        Seen goal = seen.get(mission.goals().get(g).id());
        goal.hidden |= !status.shown();
        goal.settled |= status.shown() && status.state() != GoalStatus.State.PENDING;
        if (status.shown() && status.state() == GoalStatus.State.PENDING) {
          List<Place> places = GoalPicture.places(mission.goals().get(g), level, view);
          goal.pending++;
          goal.mostPlaces = Math.max(goal.mostPlaces, places.size());
          goal.fewestPlaces = Math.min(goal.fewestPlaces, places.size());
          if (!places.isEmpty()) {
            goal.first = goal.first == null ? places.get(0) : goal.first;
            goal.moved =
                Math.max(
                    goal.moved,
                    Math.hypot(
                        places.get(0).x() - goal.first.x(), places.get(0).y() - goal.first.y()));
          }
        }
      }
      session.input().keyDown("N");
      mapHeld = true;
    }
  }

  /** The mission's first goal of a type; the mission has one. */
  private static MissionDef.Goal goal(MissionDef mission, String type) {
    return mission.goals().stream()
        .filter(goal -> goal.type().equals(type))
        .findFirst()
        .orElseThrow(() -> new AssertionError(mission.name() + " has no goal to " + type));
  }

  /** Flies a shipped mission from the menu with its script, reading the screen as it goes. */
  private static Watch fly(String file, double mostSeconds) {
    Watch watch = new Watch(file);
    MissionRun.Result result =
        MissionRun.fromMenu(file, MissionRun.script(file), mostSeconds, watch);
    assertTrue(result.won(), file + " is won with the screen read: " + result.told());
    assertTrue(watch.read > 20, "the screen was read through the mission: " + watch.read);
    // The results list each goal as it ended, in the mission's order.
    List<String> ended = GoalPicture.resultLines(watch.mission, result.goals());
    List<String> lines = new ArrayList<>(result.lines());
    lines.removeIf(line -> !line.startsWith("[") || line.length() < 4 || line.charAt(2) != ']');
    assertEquals(ended, lines, "the results' goals of " + file + ": " + result.lines());
    for (String line : ended) {
      assertTrue(line.startsWith("[x] ") && line.endsWith(": klart"), line);
    }
    return watch;
  }

  @Test
  @Krav({"FX_R10.08", "FX_R16.08"})
  void inTheTutorialEachStepsGoalIsListedAndMarkedWhenItIsShownTheHoldAndTheLapsAmongThem() {
    Watch watch = fly("missions/ovningen.json", 400);
    // The six steps come one by one: every goal but the first was hidden, then pending and
    // marked, then reached.
    int g = 0;
    for (MissionDef.Goal goal : watch.mission.goals()) {
      Seen seen = watch.seen.get(goal.id());
      assertEquals(g++ > 0, seen.hidden, goal.id() + " hidden at first");
      assertTrue(seen.pending > 0 && seen.settled, goal.id() + " pending and then reached");
      assertEquals(1, seen.mostPlaces, goal.id() + " has one place: " + goal.type());
    }
    goal(watch.mission, MissionDef.Goal.HOLD);
    assertTrue(goal(watch.mission, MissionDef.Goal.AEROBATICS).count() > 0, "the laps");
  }

  @Test
  @Krav({"FX_R10.08", "FX_R16.08"})
  void inKometenTheCargoIsMarkedWhereItIsCarriedAndTheMapHasTheCometsOrbitRoundItsFixedPoint() {
    Watch watch = fly("missions/kometen.json", 400);
    // The level's comet circles a fixed point, which is not the field's corner: every map read
    // above had its circle round that point (MapPicture).
    BodyDef comet =
        watch.level.bodies().stream()
            .filter(b -> b.orbit() != null && b.orbit().around() == null)
            .findFirst()
            .orElseThrow();
    assertTrue(comet.orbit().centerX() > 1000 && comet.orbit().centerY() > 1000, comet.toString());
    // The goal to deliver was hidden, then shown: its cargo is marked where it is, and it moves.
    MissionDef.Goal deliver = goal(watch.mission, MissionDef.Goal.DELIVER);
    Seen seen = watch.seen.get(deliver.id());
    assertTrue(seen.hidden && seen.pending > 0 && seen.settled, "hidden, pending, reached");
    assertEquals(2, seen.mostPlaces, "the cargo and the place to leave it at");
    assertTrue(seen.moved > 500, "the cargo's mark went with it: " + seen.moved);
  }

  @Test
  @Krav({"FX_R10.08", "FX_R16.08"})
  void inSamlarenEachCrystalTakenLosesItsMarkWhileTheGoalWaitsForTheRest() {
    Watch watch = fly("missions/samlaren.json", 400);
    MissionDef.Goal collect = goal(watch.mission, MissionDef.Goal.COLLECT);
    Seen seen = watch.seen.get(collect.id());
    int crystals = watch.level.pickups().size();
    assertTrue(crystals >= collect.count() && collect.count() > 1, "several crystals");
    assertEquals(crystals + 1, seen.mostPlaces, "every crystal and the base, at the start");
    assertTrue(
        seen.fewestPlaces <= crystals + 1 - collect.count() + 1,
        "all but the last crystal's marks went while the goal was pending: " + seen.fewestPlaces);
    assertTrue(seen.settled);
    // The optional laps round the giant: marked at the body while pending.
    Seen laps = watch.seen.get(goal(watch.mission, MissionDef.Goal.AEROBATICS).id());
    assertTrue(laps.pending > 0 && laps.mostPlaces == 1, "the body to fly round is marked");
  }
}
