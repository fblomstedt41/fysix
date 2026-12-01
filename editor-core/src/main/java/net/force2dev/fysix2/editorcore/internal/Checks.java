package net.force2dev.fysix2.editorcore.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.force2dev.fysix2.editorcore.api.ObjectKind;
import net.force2dev.fysix2.editorcore.api.Problem;
import net.force2dev.fysix2.editorcore.api.Problem.Severity;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.LevelChecks;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.Simulations;

/** The editor's check of a level (FX_R11.12, FX_R11.27). */
public final class Checks {

  /** The source the format's check is told; its messages begin with it and a colon. */
  private static final String SOURCE = "level";

  /** Where a message of the format or the simulation says the problem is. */
  private static final Pattern WHERE = Pattern.compile("^(\\w+)\\[([^\\]]*)\\]");

  private Checks() {}

  /**
   * Lists a level's problems.
   *
   * @param level the level
   * @param tuning the tuning values it is played with
   * @return errors first, then warnings
   */
  public static List<Problem> problems(LevelDef level, TuningSet tuning) {
    List<Problem> errors = new ArrayList<>();
    List<String> messages = new ArrayList<>();
    modes(level, messages);
    boolean bodiesWhole = references(level, messages);
    zones(level, messages);
    boolean readable = bodiesWhole && readable(level, messages);
    if (readable) {
      // The simulation's own check: start points and loose objects (FX_R07.09).
      messages.addAll(Simulations.check(level, tuning, 1));
    }
    for (String message : messages) {
      errors.add(problem(level, Severity.ERROR, message));
    }
    List<String> warnings = new ArrayList<>();
    paths(level, warnings);
    for (String message : warnings) {
      errors.add(problem(level, Severity.WARNING, message));
    }
    return errors;
  }

  /**
   * The format's check of what would make the file unreadable. It stops at the first problem.
   *
   * @return whether the format accepts the level
   */
  private static boolean readable(LevelDef level, List<String> out) {
    try {
      LevelChecks.structure(level, SOURCE);
      return true;
    } catch (FormatException e) {
      failed(e, out);
      return false;
    }
  }

  /**
   * Passes the format's error on to the list the editor shows the builder (FX_R18.10), unless the
   * editor's own checks already say the same.
   */
  private static void failed(FormatException e, List<String> out) {
    String message = e.getMessage().substring(SOURCE.length() + 2);
    if (!out.contains(message)) {
      out.add(message);
    }
  }

  /** Each mode the level names needs its objects. */
  private static void modes(LevelDef level, List<String> out) {
    if (level.spawns().isEmpty()) {
      out.add("spawns: a level needs at least one start point");
    }
    if (level.modes().contains("duel") && level.spawns().size() == 1) {
      out.add("modes: a duel needs two start points or more; the level has one");
    }
    if (level.modes().contains("race") && level.gates().isEmpty()) {
      out.add("gates: a level for races needs at least one");
    }
  }

  /**
   * An orbit must circle a body the level has, and bodies must not circle each other. The messages
   * are the format's own, so that its check does not say the same again.
   *
   * @return whether every orbit is whole
   */
  private static boolean references(LevelDef level, List<String> out) {
    boolean whole = true;
    Paths paths = new Paths(level.bodies());
    for (int i = 0; i < level.bodies().size(); i++) {
      BodyDef body = level.bodies().get(i);
      if (body.orbit() == null || body.orbit().around() == null) {
        continue;
      }
      String where = "bodies[" + body.id() + "].orbit.around: ";
      if (paths.parent(i) < 0) {
        out.add(where + "no body named '" + body.orbit().around() + "'");
        whole = false;
      } else if (paths.ring(i) == null) {
        out.add(where + "the bodies circle each other");
        whole = false;
      }
    }
    return whole;
  }

  /** A zone wholly inside walls has no effect: nothing can be in it. */
  private static void zones(LevelDef level, List<String> out) {
    for (ZoneDef zone : level.zones()) {
      if (zone.points().size() < 3) {
        continue;
      }
      boolean free = false;
      for (Point p : Polygons.inside(zone.points())) {
        boolean walled = false;
        for (WallDef wall : level.walls()) {
          walled |= wall.points().size() >= 3 && Polygons.contains(wall.points(), p.x(), p.y());
        }
        free |= !walled;
      }
      if (!free && !level.walls().isEmpty()) {
        out.add("zones[" + zone.id() + "]: lies wholly inside walls, so nothing can come into it");
      }
    }
  }

  /** A body's path that crosses a wall or another body's path (FX_R11.27). */
  private static void paths(LevelDef level, List<String> out) {
    Paths paths = new Paths(level.bodies());
    List<BodyDef> bodies = level.bodies();
    for (int i = 0; i < bodies.size(); i++) {
      Paths.Ring ring = paths.still(i) ? null : paths.ring(i);
      if (ring == null) {
        continue;
      }
      String where = "bodies[" + bodies.get(i).id() + "]: ";
      for (WallDef wall : level.walls()) {
        if (wall.points().size() >= 3
            && Polygons.meetsRing(
                wall.points(), ring.cx(), ring.cy(), ring.inner(), ring.outer())) {
          out.add(where + "its path crosses the wall '" + wall.id() + "'");
        }
      }
      for (int j = 0; j < bodies.size(); j++) {
        Paths.Ring other = paths.ring(j);
        if (j == i || other == null || (!paths.still(j) && j < i)) {
          continue;
        }
        String them = "'" + bodies.get(j).id() + "'";
        double touch = bodies.get(i).radius() + bodies.get(j).radius();
        if (paths.parent(i) == j) {
          if (bodies.get(i).orbit().radius() < touch) {
            out.add(where + "it touches the body " + them + " it circles");
          }
        } else if (paths.parent(j) == i) {
          if (bodies.get(j).orbit().radius() < touch) {
            out.add(where + "the body " + them + " that circles it touches it");
          }
        } else if (paths.turnTogether(i, j)) {
          if (paths.apartWhenTurningTogether(i, j) < touch) {
            out.add(where + "it overlaps the body " + them + ", which goes round with it");
          }
        } else if (ring.meets(other)) {
          out.add(
              where
                  + (paths.still(j)
                      ? "its path runs through the body " + them
                      : "its path crosses the path of the body " + them));
        }
      }
    }
  }

  /** A problem, with the object its message begins with. */
  private static Problem problem(LevelDef level, Severity severity, String message) {
    Matcher where = WHERE.matcher(message);
    if (where.find()) {
      for (ObjectKind kind : ObjectKind.values()) {
        if (kind.listName().equals(where.group(1))) {
          int index = index(level, kind, where.group(2));
          if (index >= 0) {
            return new Problem(severity, kind, index, message);
          }
        }
      }
    }
    return new Problem(severity, null, -1, message);
  }

  /** The place of an object in its list, by its name, or by its number for a start point. */
  private static int index(LevelDef level, ObjectKind kind, String name) {
    List<?> list = (List<?>) RecordFields.get(level, kind.listName());
    if (!kind.named()) {
      try {
        int index = Integer.parseInt(name);
        return index < list.size() ? index : -1;
      } catch (NumberFormatException e) {
        throw new IllegalStateException("a start point named by '" + name + "'", e);
      }
    }
    for (int i = 0; i < list.size(); i++) {
      if (name.equals(Levels.name((Record) list.get(i)))) {
        return i;
      }
    }
    return -1;
  }
}
