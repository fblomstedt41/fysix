package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import net.force2dev.fysix2.clientcore.internal.GameData;
import net.force2dev.fysix2.format.api.CargoDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.MissionStatus;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import net.force2dev.fysix2.testkit.Props;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * The chaos run of W7's plan over every shipped mission (docs/adr/0073; the mission system's own
 * chaos run is {@code MissionChaosTest} in the simulation): each mission is played with random
 * controls for a while, the tether's key among them, while explosions near the ship push everything
 * about and stones are thrown in; and then the mission's own scripted pilot takes over from
 * wherever that left things. A mission is locked when it can then be neither won nor lost: it must
 * come to its end within its own time, or, for a mission without a clock, be won by the script. A
 * failure names the mission and the seed that plays it again.
 *
 * <p>After every frame the mission must not stand still either: not go on with a required goal
 * failed, with every required goal reached, or with the player out of lives; and a cargo it needs
 * must not be gone for longer than any wait for its place could last.
 */
class ShippedMissionChaosTest {

  /** The longest a cargo may be gone before it is back where it started, in frames. */
  private static final int LONGEST_GONE = 30 * 60;

  /** The longest a script may take to win a mission that has no clock, in seconds. */
  private static final int LONGEST_SCRIPT = 600;

  @Test
  @Krav({"FX_R10.03", "FX_R09.16"})
  void everyShippedMissionPushedAboutAtRandomCanStillBeFinished() {
    chaos(3, 2026_12_03L, 20);
  }

  @Test
  @Tag("slow")
  @Krav({"FX_R10.03", "FX_R09.16"})
  void everyShippedMissionPushedAboutAtRandomForLongCanStillBeFinished() {
    chaos(100, 9_000L, 60);
  }

  private static void chaos(int seeds, long base, int seconds) {
    GameData data = MissionRun.shipped();
    Map<String, Integer> won = new LinkedHashMap<>();
    long[] pushed = new long[1];
    for (String file : MissionRun.missionFiles()) {
      won.put(file, 0);
      MissionDef mission = MissionRun.mission(file);
      LevelDef level = MissionRun.level(file);
      try {
        Props.forAll(
            seeds,
            base,
            random -> {
              if (play(data, file, mission, level, random, seconds, pushed)) {
                won.merge(file, 1, Integer::sum);
              }
            });
      } catch (AssertionError e) {
        String why = e.getCause() == null ? "" : ": " + e.getCause().getMessage();
        throw new AssertionError(file + ": " + e.getMessage() + why, e);
      }
    }
    assertTrue(pushed[0] > 0, "the explosions never moved or hurt the ship");
    for (Map.Entry<String, Integer> entry : won.entrySet()) {
      // The script does take over: after the chaos, it wins at least once in each mission. A
      // mission that limits the fuel is the exception: random thrust burns what it allows, and
      // the mission is then lost by its own rule, which is an end and no lock.
      boolean limited =
          MissionRun.mission(entry.getKey()).goals().stream()
              .anyMatch(goal -> goal.required() && goal.fuelLimit() > 0);
      assertTrue(
          limited || entry.getValue() > 0,
          entry.getKey() + " was never won after the chaos, in " + seeds + " seeds: " + won);
    }
  }

  /** Plays one mission with one seed; returns whether it was won. */
  private static boolean play(
      GameData data,
      String file,
      MissionDef mission,
      LevelDef level,
      SplittableRandom random,
      int seconds,
      long[] pushed) {
    MissionRun.Match match = new MissionRun.Match(data, file);
    int[] gone = new int[level.cargo().size()];
    PlayerInput player = PlayerInput.NONE;
    for (int f = 0; f < seconds * 60 && !match.mission().over(); f++) {
      WorldView view = match.view();
      ShipState ship = view.ship(0);
      if (f % 15 == 0) {
        player =
            new PlayerInput(
                (float) random.nextDouble(-1, 1),
                random.nextInt(3) == 0 ? 1f : 0f,
                (random.nextInt(3) == 0 ? PlayerInput.BUTTON_FIRE : 0)
                    | (random.nextInt(4) == 0 ? PlayerInput.BUTTON_TETHER : 0)
                    | (random.nextInt(6) == 0 ? PlayerInput.BUTTON_ABILITY : 0),
                Float.NaN);
      }
      List<Command> commands = new ArrayList<>();
      if (f % 120 == 60) {
        // An explosion somewhere near the ship: it pushes, and close by it hurts.
        commands.add(
            new Command.Explode(
                clamp(ship.x() + random.nextDouble(-700, 700), level.width()),
                clamp(ship.y() + random.nextDouble(-700, 700), level.height()),
                random.nextDouble(300, 2500),
                random.nextDouble(200, 900)));
      }
      if (f % 240 == 180) {
        // A stone thrown past the ship.
        double x = clamp(ship.x() + random.nextDouble(-500, 500), level.width());
        double y = clamp(ship.y() + random.nextDouble(-500, 500), level.height());
        if (view.placementProblem(x, y, 8).isEmpty()) {
          commands.add(
              new Command.SpawnFreeBody(
                  x, y, random.nextDouble(-200, 200), random.nextDouble(-200, 200), 8, 40));
        }
      }
      double before = match.mission().damage();
      match.frame(player, commands);
      pushed[0] += match.mission().damage() > before ? 1 : 0;
      check(match, mission, level, gone);
    }
    // The script takes over, from wherever the chaos left things.
    MissionPilot script = MissionRun.script(file);
    int most = mission.timeLimit() > 0 ? (int) mission.timeLimit() + 5 : LONGEST_SCRIPT;
    for (int f = 0; f < most * 60 && !match.mission().over(); f++) {
      match.frame(script, List.of());
      check(match, mission, level, gone);
    }
    MissionStatus end = match.mission();
    if (!end.over()) {
      throw new AssertionError(
          "locked: not over "
              + most
              + " s after the chaos, with the script flying; its goals: "
              + end.goals()
              + ", the ship: "
              + match.view().ship(0)
              + ", lives "
              + match.view().status(0).lives());
    }
    // A mission with no clock and lives enough cannot be lost: it must be won.
    if (mission.timeLimit() == 0 && !end.won() && match.view().status(0).lives() > 0) {
      throw new AssertionError("lost without a clock and with lives left: " + end.goals());
    }
    return end.won();
  }

  private static double clamp(double at, double size) {
    return Math.max(50, Math.min(size - 50, at));
  }

  /** Fails when the mission stands still after a frame. */
  private static void check(
      MissionRun.Match match, MissionDef mission, LevelDef level, int[] gone) {
    String lock = lock(mission, match.view());
    if (lock != null) {
      throw new AssertionError("locked after " + match.simulation.tick() + " steps: " + lock);
    }
    for (int c = 0; c < gone.length; c++) {
      CargoDef cargo = level.cargo().get(c);
      gone[c] = MissionScripts.object(match.view(), cargo.id()) != null ? 0 : gone[c] + 1;
      if (gone[c] > LONGEST_GONE) {
        throw new AssertionError(
            "locked after "
                + match.simulation.tick()
                + " steps: the cargo "
                + cargo.id()
                + " never came back");
      }
    }
  }

  /**
   * What locks the mission now, in words; null when nothing does. The rules are those of the
   * mission system's own chaos run.
   */
  private static String lock(MissionDef mission, WorldView view) {
    MissionStatus status = view.mission();
    if (status.over()) {
      return null;
    }
    if (view.status(0).destroyed() && view.status(0).lives() <= 0) {
      return "the player is out of the match, and the mission goes on";
    }
    boolean reached = false;
    boolean open = false;
    for (int g = 0; g < mission.goals().size(); g++) {
      MissionDef.Goal goal = mission.goals().get(g);
      GoalStatus goalStatus = status.goals().get(g);
      if (!goal.required()) {
        continue;
      }
      if (goalStatus.state() == GoalStatus.State.FAILED) {
        return "the required goal " + goal.id() + " failed, and the mission goes on";
      }
      if (goalStatus.state() == GoalStatus.State.DONE) {
        reached = true;
      } else {
        open = true;
        if (goal.type().equals(MissionDef.Goal.DESTROY) && goal.group().isEmpty()) {
          int there = 0;
          for (String name : goal.objects()) {
            there += MissionScripts.object(view, name) != null ? 1 : 0;
          }
          if (goalStatus.needed() - goalStatus.amount() > there) {
            return "the required goal " + goal.id() + " has more to destroy than is there";
          }
        }
      }
    }
    return reached && !open ? "every required goal is reached, and the mission goes on" : null;
  }
}
