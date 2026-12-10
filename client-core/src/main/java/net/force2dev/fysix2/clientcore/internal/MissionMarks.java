package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.GateDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.PadDef;
import net.force2dev.fysix2.format.api.PickupDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * Where a mission's goals are in the world (FX_R10.08): the places to reach, hold or bring home to,
 * the objects to destroy or protect and the ships in play of a group to destroy, the pickups to
 * collect and the bodies of an aerobatics goal, for the goals that are shown and still pending. The
 * world and the radar mark them.
 */
final class MissionMarks {

  /** How large a goal's ring is drawn round its place, in e. */
  private static final double RING = 40;

  private MissionMarks() {}

  /**
   * The places of the goals the player is shown and has still to reach.
   *
   * @param mission the mission, or null for a match that is no mission
   * @param level its level
   * @param view the world
   * @return the places, x and y each
   */
  static List<double[]> of(MissionDef mission, LevelDef level, WorldView view) {
    List<double[]> marks = new ArrayList<>();
    if (mission == null) {
      return marks;
    }
    List<GoalStatus> goals = view.mission().goals();
    for (int g = 0; g < goals.size() && g < mission.goals().size(); g++) {
      GoalStatus status = goals.get(g);
      if (!status.shown() || status.state() != GoalStatus.State.PENDING) {
        continue;
      }
      MissionDef.Goal goal = mission.goals().get(g);
      switch (goal.type()) {
        case MissionDef.Goal.REACH, MissionDef.Goal.HOLD -> place(goal.place(), level, marks);
        case MissionDef.Goal.COLLECT -> {
          for (PickupDef pickup : view.pickups()) {
            marks.add(new double[] {pickup.x(), pickup.y()});
          }
          place(goal.place(), level, marks);
        }
        case MissionDef.Goal.DESTROY, MissionDef.Goal.PROTECT -> {
          for (String name : goal.objects()) {
            object(name, view, marks);
          }
          group(goal.group(), view, marks);
        }
        case MissionDef.Goal.AEROBATICS -> {
          body(goal.body(), view, marks);
          body(goal.sling(), view, marks);
        }
        case MissionDef.Goal.DELIVER -> {
          // The cargo to carry, and the zone to leave it in (FX_R10.02.04).
          for (String name : goal.objects()) {
            object(name, view, marks);
          }
          place(goal.place(), level, marks);
        }
        default -> {
          // Survive and Unseen have no place.
        }
      }
    }
    return marks;
  }

  /** The middle of a zone, a gate or a pad of the level. */
  private static void place(String name, LevelDef level, List<double[]> marks) {
    for (ZoneDef zone : level.zones()) {
      if (zone.id().equals(name)) {
        double x = 0;
        double y = 0;
        for (Point corner : zone.points()) {
          x += corner.x();
          y += corner.y();
        }
        marks.add(new double[] {x / zone.points().size(), y / zone.points().size()});
      }
    }
    for (GateDef gate : level.gates()) {
      if (gate.id().equals(name)) {
        marks.add(new double[] {gate.x(), gate.y()});
      }
    }
    for (PadDef pad : level.pads()) {
      if (pad.id().equals(name)) {
        marks.add(new double[] {pad.x(), pad.y()});
      }
    }
  }

  /** Where a loose object, a turret or a computer ship of a name is now, if it is there. */
  private static void object(String name, WorldView view, List<double[]> marks) {
    for (int f = 0; f < view.freeBodyCount(); f++) {
      FreeBodyState object = view.freeBody(f);
      if (object.id().equals(name)) {
        marks.add(new double[] {object.x(), object.y()});
        return;
      }
    }
    for (int s = 0; s < view.shipCount(); s++) {
      if (view.enemy(s) != null && view.enemy(s).id().equals(name) && !view.status(s).destroyed()) {
        marks.add(new double[] {view.ship(s).x(), view.ship(s).y()});
        return;
      }
    }
  }

  /**
   * Where each ship in play of a group is now: the ships a goal to destroy a group asks for
   * (FX_R10.02.02). Empty for a goal that names no group.
   */
  private static void group(String name, WorldView view, List<double[]> marks) {
    for (int s = 0; s < view.shipCount() && !name.isEmpty(); s++) {
      if (view.enemy(s) != null
          && view.enemy(s).group().equals(name)
          && !view.status(s).destroyed()) {
        marks.add(new double[] {view.ship(s).x(), view.ship(s).y()});
      }
    }
  }

  private static void body(String name, WorldView view, List<double[]> marks) {
    for (int b = 0; b < view.bodyCount(); b++) {
      BodyState body = view.body(b);
      if (body.id().equals(name)) {
        marks.add(new double[] {body.x(), body.y()});
      }
    }
  }

  /**
   * Draws a ring round each goal's place.
   *
   * @param marks the places
   * @param camera where the camera looks
   * @param width width of the pane in pixels
   * @param height height of the pane in pixels
   * @param out where the rings are drawn
   */
  static void draw(List<double[]> marks, CameraState camera, int width, int height, DrawList out) {
    for (double[] mark : marks) {
      out.add(
          new DrawList.Disc(
              camera.screenX(mark[0], width),
              camera.screenY(mark[1], height),
              (float) (RING * camera.zoom()),
              false,
              Palette.YELLOW,
              0.8f));
    }
  }
}
