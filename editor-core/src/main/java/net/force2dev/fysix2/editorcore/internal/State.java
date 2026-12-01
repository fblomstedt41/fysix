package net.force2dev.fysix2.editorcore.internal;

import java.util.List;
import net.force2dev.fysix2.editorcore.api.LevelObject;
import net.force2dev.fysix2.editorcore.api.ObjectId;
import net.force2dev.fysix2.format.api.LevelDef;

/**
 * Everything a document holds at one moment. It never changes: an edit makes a new one, and undo
 * goes back to an old one, so that undoing can never get a change wrong (FX_R11.05).
 *
 * @param settings the level's own fields, with its lists of objects empty
 * @param objects the objects in the order of the file: kind by kind, each kind in its own order
 */
public record State(LevelDef settings, List<LevelObject> objects) {

  /** Copies the list. */
  public State {
    objects = List.copyOf(objects);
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
