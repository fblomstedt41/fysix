package net.force2dev.fysix2.editorcore.api;

import java.util.List;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.MissionFields;
import net.force2dev.fysix2.format.api.Point;

/**
 * A change to a level. Every change a document takes is one of these, and every one can be undone
 * (FX_R11.05). An edit that cannot be carried out, because it names an object the level does not
 * have or gives a field a value of the wrong type, is refused and changes nothing. An edit that
 * makes the level unplayable, such as a body moved onto a start point, is carried out; the check
 * lists what is wrong ({@link LevelCheck}). An object linked to mirror images by {@link
 * LevelDocument#setSymmetry} carries them along in every edit that changes it.
 *
 * <p>Fields are named by their path in the level format, such as {@code "name"}, {@code
 * "uniformGravity"} or {@code "orbit.periodSeconds"}; the {@link Schema} lists them.
 */
public sealed interface Edit {

  /**
   * Sets a field of the level itself: its name, builder, description, modes and settings
   * (FX_R11.02), and its waves (FX_R09.01.04, FX_R11.22). The lists of objects are changed with the
   * other edits, and the format version is the editor's. A list of records is set whole, or one of
   * its records' fields by its place in the list, from 0.
   *
   * @param path the field, such as {@code "edge"}, {@code "uniformGravity.y"}, {@code "waves"} or
   *     {@code "waves.2.pause"}
   * @param value the new value, of the field's type; a whole number may be given for a decimal one
   */
  record SetLevelField(String path, Object value) implements Edit {}

  /**
   * Sets a field of an object (FX_R11.06). Renaming an object renames it where other objects name
   * it: a body in the orbits of the bodies that circle it, a path, zone or computer ship in the
   * computer ships that follow, guard or escort it (FX_R12.07), and the mission's goals and events
   * where they name it (FX_R10.12). A name that is empty or already taken is refused. A computer
   * ship given a behaviour lets go, in the same step, of what it named for another: it names an
   * object only in the field of its behaviour ({@code EnemyDef.uses}).
   *
   * @param target the object
   * @param path the field, such as {@code "radius"}, {@code "material"} or {@code "orbit.radius"}
   * @param value the new value, of the field's type; null only where the schema says the field may
   *     be left out
   */
  record SetField(ObjectId target, String path, Object value) implements Edit {}

  /**
   * Places a new object of a kind, as the editor's defaults have it, with its middle at a point
   * (FX_R11.04). It gets a name of its own, and a gate the number after the highest. With a mirror
   * on, its images are placed too (FX_R11.10).
   *
   * @param kind the kind of object
   * @param x x of the middle
   * @param y y of the middle
   */
  record Place(ObjectKind kind, double x, double y) implements Edit {}

  /**
   * Draws a new wall or zone with the given corners (FX_R11.03); its other fields are the editor's
   * defaults. With a mirror on, its images are drawn too (FX_R11.10).
   *
   * @param kind {@link ObjectKind#WALL} or {@link ObjectKind#ZONE}
   * @param points the corners in order
   */
  record AddPolygon(ObjectKind kind, List<Point> points) implements Edit {

    /** Copies the list. */
    public AddPolygon {
      points = List.copyOf(points);
    }
  }

  /**
   * Draws a new path through the given points (FX_R11.23); its name is the editor's defaults'. With
   * a mirror on, its images are drawn too (FX_R11.10).
   *
   * @param points the points in the order a ship flies them
   * @param loop true when a ship flies on from the last point to the first; false when it turns at
   *     each end
   */
  record AddPath(List<Point> points, boolean loop) implements Edit {

    /** Copies the list. */
    public AddPath {
      points = List.copyOf(points);
    }
  }

  /**
   * Draws new decor through the given points, behind or in front of the play field (FX_R11.18,
   * docs/adr/0106); its name, depth, colour and strength are the editor's defaults'. With a mirror
   * on, its images are drawn too (FX_R11.10). A layer the format does not name is refused; with
   * fewer than two points, as a path, it is drawn and the level cannot be saved until it has them.
   *
   * @param layer {@link net.force2dev.fysix2.format.api.DecorDef#BACK} or {@link
   *     net.force2dev.fysix2.format.api.DecorDef#FRONT}
   * @param points the line's points in order
   * @param closed true when the line goes on from the last point to the first
   */
  record AddDecor(String layer, List<Point> points, boolean closed) implements Edit {

    /** Copies the list. */
    public AddDecor {
      points = List.copyOf(points);
    }
  }

  /**
   * Puts a building block in the level (FX_R11.13, docs/adr/0106): each of its objects as it is,
   * moved together so that the middle of the block's box is at the place given, each with a name no
   * other object of the level has, as a copy has; what its objects name among themselves, as a moon
   * its body or a computer ship its path, names their new names. One step of undo.
   *
   * @param block the block
   * @param x where the middle of the block's box goes
   * @param y where the middle of the block's box goes
   */
  record PlaceBlock(net.force2dev.fysix2.format.api.BlockDef block, double x, double y)
      implements Edit {}

  /**
   * Renames a group of computer ships (FX_R11.22): every ship of the group, every wave that sends
   * the group in, and the mission's goals and events that name it take the new name. A name that is
   * empty, or that another group has, is refused, and so is a group no ship and no wave has.
   *
   * @param from the group's name
   * @param to its new name
   */
  record RenameGroup(String from, String to) implements Edit {}

  /**
   * Moves objects (FX_R11.04). A body in orbit around a fixed point moves its whole orbit; a moon
   * whose body is not moved along keeps circling it, from where it is moved to.
   *
   * @param targets the objects, one or more
   * @param dx distance to the right, in e
   * @param dy distance upward, in e
   */
  record Move(List<ObjectId> targets, double dx, double dy) implements Edit {

    /** Copies the list. */
    public Move {
      targets = List.copyOf(targets);
    }
  }

  /**
   * Turns objects about a point (FX_R11.04): their places, and the directions they have, such as a
   * start point's heading or a gate's direction.
   *
   * @param targets the objects, one or more
   * @param centerX x of the point turned about
   * @param centerY y of the point turned about
   * @param radians the angle, counter-clockwise
   */
  record Rotate(List<ObjectId> targets, double centerX, double centerY, double radians)
      implements Edit {

    /** Copies the list. */
    public Rotate {
      targets = List.copyOf(targets);
    }
  }

  /**
   * Scales objects about a point (FX_R11.04): their places from the point, and their sizes, such as
   * a body's radius and range or a wall's corners. Strengths and masses are kept.
   *
   * @param targets the objects, one or more
   * @param centerX x of the point scaled about
   * @param centerY y of the point scaled about
   * @param factor the scale, greater than zero
   */
  record Scale(List<ObjectId> targets, double centerX, double centerY, double factor)
      implements Edit {

    /** Copies the list. */
    public Scale {
      targets = List.copyOf(targets);
    }
  }

  /**
   * Copies objects, the copies moved by a distance (FX_R11.04). Each copy gets a name of its own,
   * and a gate the number after the highest; a copy names the copies of what its original names
   * among the objects copied with it: a moon copied with its body circles the copy, and a computer
   * ship copied with its path, zone or escorted ship follows, guards or escorts the copy.
   *
   * @param targets the objects, one or more
   * @param dx distance to the right of the copies from the originals, in e
   * @param dy distance upward, in e
   */
  record Copy(List<ObjectId> targets, double dx, double dy) implements Edit {

    /** Copies the list. */
    public Copy {
      targets = List.copyOf(targets);
    }
  }

  /**
   * Removes objects (FX_R11.04), and the mirror images linked to them (FX_R11.10). A moon whose
   * body is removed, or a computer ship whose path, zone or escorted ship is, is left pointing at
   * one that is missing, which the check reports.
   *
   * @param targets the objects, one or more
   */
  record Delete(List<ObjectId> targets) implements Edit {

    /** Copies the list. */
    public Delete {
      targets = List.copyOf(targets);
    }
  }

  /**
   * Adds a corner to a wall or zone, or a point to a path (FX_R11.03, FX_R11.23).
   *
   * @param target the wall, zone or path
   * @param index where the new corner goes, 0 to the number of corners
   * @param point the corner
   */
  record AddPoint(ObjectId target, int index, Point point) implements Edit {}

  /**
   * Moves a corner of a wall or zone, or a point of a path (FX_R11.03, FX_R11.23).
   *
   * @param target the wall, zone or path
   * @param index the corner, from 0
   * @param point where it goes
   */
  record MovePoint(ObjectId target, int index, Point point) implements Edit {}

  /**
   * Removes a corner of a wall or zone, or a point of a path (FX_R11.03, FX_R11.23). One left with
   * fewer than {@link ObjectKind#fewestPoints()} is the check's to report.
   *
   * @param target the wall, zone or path
   * @param index the corner, from 0
   */
  record RemovePoint(ObjectId target, int index) implements Edit {}

  /**
   * Gives the level a mission to edit with it, or takes it away (FX_R11.11, docs/adr/0071). A new
   * mission is {@link EditorDefaults#newMission}.
   *
   * @param mission the mission, or null for none
   */
  record SetMission(MissionDef mission) implements Edit {}

  /**
   * Sets a field of the mission (FX_R11.11), by its path in the mission format: {@code "name"},
   * {@code "start.lives"}, {@code "goals.2.place"}, {@code "events.0.when.zone"}, {@code
   * "events.0.conditions.1.value"} or {@code "events.0.actions.2.option"}; a name of the mission's
   * lists of names by its place, as {@code "counters.1"}.
   *
   * <p>A part given another type keeps the settings every type has, as a goal's limits, and the
   * fields both types use alike that are filled in (a field that names something only when it names
   * the same); takes for each other field the type uses what the editor's defaults give that type,
   * with no name chosen; and empties the fields the type does not use, since the format refuses
   * them ({@link MissionFields#used}). A goal, text, counter, flag or timer renamed is renamed in
   * every field of the mission that names it; an empty name, or one another of its list has, is
   * refused.
   *
   * @param path the field
   * @param value the new value, of the field's type; a whole number may be given for a decimal one
   */
  record SetMissionField(String path, Object value) implements Edit {}

  /**
   * Adds a new entry at the end of a list of the mission, as the editor's defaults have it, with a
   * name of its own and no name of the level chosen: a goal, an event, a condition or an action of
   * an event, a text, a counter, a flag or a timer (FX_R11.11); or a star, which starts as the star
   * before it, the first as the defaults' first, up to {@link
   * net.force2dev.fysix2.format.api.MissionDef#MOST_STARS} (FX_R10.10).
   *
   * @param list the list: {@code "goals"}, {@code "events"}, {@code "events.0.conditions"}, {@code
   *     "events.0.actions"}, {@code "texts"}, {@code "counters"}, {@code "flags"}, {@code "timers"}
   *     or {@code "stars"}
   */
  record AddMissionEntry(String list) implements Edit {}

  /**
   * Removes an entry of a list of the mission. What names it is left naming one that is missing,
   * which the check reports.
   *
   * @param path the entry, such as {@code "goals.2"} or {@code "events.0.actions.1"}
   */
  record RemoveMissionEntry(String path) implements Edit {}
}
