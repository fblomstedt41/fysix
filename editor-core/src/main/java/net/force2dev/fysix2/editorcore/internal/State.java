package net.force2dev.fysix2.editorcore.internal;

import java.util.List;
import net.force2dev.fysix2.editorcore.api.LevelObject;
import net.force2dev.fysix2.editorcore.api.ObjectId;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;

/**
 * Everything a document holds at one moment. It never changes: an edit makes a new one, and undo
 * goes back to an old one, so that undoing can never get a change wrong (FX_R11.05).
 *
 * @param settings the level's own fields, with its lists of objects empty
 * @param objects the objects in the order of the file: kind by kind, each kind in its own order
 * @param mirrors the groups of objects that are each other's mirror images (FX_R11.10)
 * @param mission the mission edited with the level, or null when there is none (docs/adr/0071)
 */
public record State(
    LevelDef settings, List<LevelObject> objects, List<MirrorGroup> mirrors, MissionDef mission) {

  /** Copies the lists. */
  public State {
    objects = List.copyOf(objects);
    mirrors = List.copyOf(mirrors);
  }

  /**
   * The same state with other mirror groups.
   *
   * @param changed the groups
   * @return the new state
   */
  public State withMirrors(List<MirrorGroup> changed) {
    return new State(settings, objects, changed, mission);
  }

  /**
   * The same state with another mission.
   *
   * @param changed the mission, or null for none
   * @return the new state
   */
  public State withMission(MissionDef changed) {
    return new State(settings, objects, mirrors, changed);
  }

  /**
   * The same state with other objects.
   *
   * @param changed the objects
   * @return the new state
   */
  public State withObjects(List<LevelObject> changed) {
    return new State(settings, changed, mirrors, mission);
  }

  /**
   * The same state with other settings.
   *
   * @param changed the level's own fields
   * @return the new state
   */
  public State withSettings(LevelDef changed) {
    return new State(changed, objects, mirrors, mission);
  }

  /**
   * The object with an id.
   *
   * @param id the id
   * @return the object's record, or null when the state has no such object
   */
  public Record def(ObjectId id) {
    int at = find(id);
    return at < 0 ? null : objects.get(at).def();
  }

  /**
   * The level as the file has it.
   *
   * @return the level
   */
  public LevelDef level() {
    return Levels.assemble(settings, objects);
  }

  /**
   * Finds an object.
   *
   * @param id the object's id
   * @return its place in {@link #objects()}, or -1 when the level has no such object
   */
  public int find(ObjectId id) {
    for (int i = 0; i < objects.size(); i++) {
      if (objects.get(i).id().equals(id)) {
        return i;
      }
    }
    return -1;
  }
}
