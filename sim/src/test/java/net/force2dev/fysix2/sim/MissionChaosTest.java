package net.force2dev.fysix2.sim;

import static net.force2dev.fysix2.sim.MissionKit.counter;
import static net.force2dev.fysix2.sim.MissionKit.goal;
import static net.force2dev.fysix2.sim.MissionKit.mission;
import static net.force2dev.fysix2.sim.MissionKit.on;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.PickupDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.MissionStatus;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import net.force2dev.fysix2.testkit.Props;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * The chaos run of W7's plan: missions without a time limit are played with random controls while
 * explosions push everything about and stones are thrown in, and after every step the mission must
 * not be locked: it must still be able to be won or lost (docs/adr/0067). A failure names the seed
 * that plays it again.
 *
 * <p>Locked means, here: the mission is not over although every required goal is settled, a
 * required goal failed, or the player is out of the match; or a required goal is pending that can
 * no longer be reached: more objects left to destroy than are still there to be destroyed, or more
 * pickups left to collect than lie in the world or are held.
 */
class MissionChaosTest {

  private static final Point NONE = new Point(0, 0);

  /**
   * Where the crystals lie: three just ahead of the computer ships, where chaos may well throw one
   * of them, and two out of their way.
   */
  private static final double[][] CRYSTALS = {
    {2640, 400}, {2740, 2700}, {2540, 2700}, {1500, 1000}, {600, 1200}
  };

  /**
   * A level with what chaos can trip over: walls, a planet with a moon that sweeps against a wall,
   * asteroids and containers to destroy and keep, pickups, two computer ships and a group, zones
   * and a pad.
   */
  private static LevelDef level() {
    TestWorlds.Builder level =
        TestWorlds.level(3000, 3000)
            .modes(LevelDef.MODE_MISSION)
            .box("floor", 0, 0, 3000, 40)
            .box("block", 1400, 600, 1600, 700)
            .box("shelf", 2350, 1450, 2650, 1480)
            .body("planet", 2000, 2000, 120, 60, 900)
            .orbiting("moon", 30, 20, 300, 2000, 2000, 400, 20, 0)
            .spawn(300, 100, 90)
            .pad("pad", 700, 60, 80, -1, "fuel", "repair")
            .zone("base", 200, 40, 500, 300, NONE, 0, NONE, 0, false)
            .zone("ring", 1000, 1000, 1300, 1300, NONE, 0, NONE, 0, false)
            .container("crate", 900, 70, 10, 20, 15, 800)
            .container("cargo", 1100, 1500, 10, 20, 15, 800)
            .enemy(MissionKit.enemy("guard", 2600, 400, ""))
            .enemy(MissionKit.enemy("raider", 2700, 2700, "raid"))
            .enemy(MissionKit.enemy("raider2", 2500, 2700, "raid"));
    for (int a = 0; a < 4; a++) {
      level.free(
          new FreeBodyDef("rock" + a, 1000 + 300 * a, 1800 - 250 * a, 0, 0, 12, 60, 12, List.of()));
    }
    for (int p = 0; p < 5; p++) {
      level.pickup(new PickupDef("crystal" + p, CRYSTALS[p][0], CRYSTALS[p][1], 5, 0, "", 0, 1, 1));
    }
    return level.build();
  }

  /** The missions played: their goals and events cover what chaos can upset. */
  private static List<MissionDef> missions() {
    MissionDef hunt =
        mission()
            .timeLimit(0)
            .lives(99)
            .counters("rocks")
            .goal(
                goal("rocks", MissionDef.Goal.DESTROY).objects("rock0", "rock1", "rock2", "rock3"))
            .goal(goal("crystals", MissionDef.Goal.COLLECT).place("base").count(5))
            .goal(goal("keep", MissionDef.Goal.PROTECT).objects("cargo").optional())
            .event(on("raid", MissionKit.every(20), MissionKit.send("raid")))
            .event(on("count", MissionKit.destroyed("rock0"), counter("rocks", "add", 1)))
            .build();
    MissionDef hold =
        mission()
            .timeLimit(0)
            .lives(99)
            .goal(goal("ring", MissionDef.Goal.HOLD).place("ring").seconds(8))
            .goal(goal("crate", MissionDef.Goal.DESTROY).objects("crate").hidden())
            .goal(goal("fast", MissionDef.Goal.AEROBATICS).speeds(300, 0).optional())
            .event(on("show", MissionKit.enters("", "ring"), MissionKit.showGoal("crate", true)))
            .event(on("moon", MissionKit.every(15), MissionKit.orbit("moon", false)))
            .event(on("moon2", MissionKit.every(25), MissionKit.orbit("moon", true)))
            .event(on("raid", MissionKit.every(30), MissionKit.send("raid")))
            .build();
    MissionDef protect =
        mission()
            .timeLimit(0)
            .lives(99)
            .goal(goal("keep", MissionDef.Goal.PROTECT).objects("cargo", "guard"))
            .goal(goal("live", MissionDef.Goal.SURVIVE).seconds(40))
            .goal(goal("pad", MissionDef.Goal.REACH).place("pad").optional())
            .event(on("dark", MissionKit.lost(""), MissionKit.gravity("planet", 2)))
            .event(on("raid", MissionKit.every(10), MissionKit.send("raid")))
            .build();
    return List.of(hunt, hold, protect);
  }

  @Test
  @Krav("FX_R10.03")
  void missionsPushedAboutAtRandomNeverLock() {
    chaos(4, 2026_12_02L, 45);
  }

  @Test
  @Tag("slow")
  @Krav("FX_R10.03")
  void missionsPushedAboutAtRandomForLongNeverLock() {
    chaos(40, 7_000L, 180);
  }

  private static void chaos(int seeds, long base, int seconds) {
    LevelDef level = level();
    List<MissionDef> missions = missions();
    Props.forAll(
        seeds,
        base,
        random -> {
          for (MissionDef mission : missions) {
            play(level, mission, random.split(), seconds);
          }
        });
  }

  private static void play(
      LevelDef level, MissionDef mission, SplittableRandom random, int seconds) {
    Simulation sim = MissionKit.play(level, mission);
    PlayerInput player = PlayerInput.NONE;
    for (int t = 0; t < seconds * 120 && !sim.view().mission().over(); t++) {
      if (t % 30 == 0) {
        player =
            new PlayerInput(
                (float) random.nextDouble(-1, 1),
                (float) random.nextDouble(),
                random.nextInt(3) == 0 ? PlayerInput.BUTTON_FIRE : 0,
                Float.NaN);
      }
      List<Command> commands = new ArrayList<>();
      if (t % 60 == 30) {
        commands.add(
            new Command.Explode(
                random.nextDouble(3000),
                random.nextDouble(3000),
                random.nextDouble(4000),
                random.nextDouble(100, 900)));
      }
      if (t % 240 == 120) {
        double x = random.nextDouble(100, 2900);
        double y = random.nextDouble(100, 2900);
        if (sim.view().placementProblem(x, y, 8).isEmpty()) {
          commands.add(
              new Command.SpawnFreeBody(
                  x, y, random.nextDouble(-300, 300), random.nextDouble(-300, 300), 8, 40));
        }
      }
      List<PlayerInput> inputs = new ArrayList<>();
      inputs.add(player);
      while (inputs.size() < sim.view().shipCount()) {
        inputs.add(
            new PlayerInput(
                (float) random.nextDouble(-1, 1), (float) random.nextDouble(), 0, Float.NaN));
      }
      sim.step(new TickInput(sim.tick(), inputs, commands), event -> {});
      String lock = lock(mission, sim.view());
      if (lock != null) {
        throw new AssertionError("locked after " + sim.tick() + " steps: " + lock);
      }
    }
  }

  /** What locks the mission now, in words; null when nothing does. */
  static String lock(MissionDef mission, WorldView view) {
    MissionStatus status = view.mission();
    if (status.over()) {
      return null;
    }
    if (!view.status(0).destroyed() || view.status(0).lives() > 0) {
      // in the match
    } else {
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
      boolean holds =
          (goal.type().equals(MissionDef.Goal.PROTECT)
                  || goal.type().equals(MissionDef.Goal.UNSEEN))
              && goal.timeLimit() == 0
              && goalStatus.shown();
      if (goalStatus.state() == GoalStatus.State.DONE) {
        reached = true;
      } else if (!holds) {
        open = true;
        String stuck = unreachable(goal, goalStatus, view);
        if (stuck != null) {
          return "the required goal " + goal.id() + " can no longer be reached: " + stuck;
        }
      }
    }
    if (reached && !open) {
      return "every required goal is reached, and the mission goes on";
    }
    return null;
  }

  private static String unreachable(MissionDef.Goal goal, GoalStatus status, WorldView view) {
    if (goal.type().equals(MissionDef.Goal.DESTROY)) {
      int there = 0;
      for (String name : goal.objects()) {
        there += present(name, view) ? 1 : 0;
      }
      double left = status.needed() - status.amount();
      if (goal.group().isEmpty() && left > there) {
        return (int) left + " to destroy, " + there + " there";
      }
    }
    if (goal.type().equals(MissionDef.Goal.COLLECT)) {
      int held = view.mission().held().size();
      double left = status.needed() - status.amount();
      double carried = goal.place().isEmpty() ? 0 : held - status.amount();
      if (left > view.pickups().size() + carried) {
        return (int) left
            + " to collect, "
            + view.pickups().size()
            + " lying and "
            + (int) carried
            + " carried";
      }
    }
    return null;
  }

  /** Tells whether an object is there to be destroyed: in the world, and not inside a body. */
  private static boolean present(String name, WorldView view) {
    for (int f = 0; f < view.freeBodyCount(); f++) {
      FreeBodyState object = view.freeBody(f);
      if (object.id().equals(name)) {
        for (int b = 0; b < view.bodyCount(); b++) {
          double dx = object.x() - view.body(b).x();
          double dy = object.y() - view.body(b).y();
          if (StrictMath.hypot(dx, dy) < view.body(b).radius()) {
            return false;
          }
        }
        return true;
      }
    }
    for (int s = 0; s < view.shipCount(); s++) {
      if (view.enemy(s) != null && view.enemy(s).id().equals(name) && !view.status(s).destroyed()) {
        return true;
      }
    }
    return false;
  }
}
