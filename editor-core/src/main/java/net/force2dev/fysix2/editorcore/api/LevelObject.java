package net.force2dev.fysix2.editorcore.api;

/**
 * One object of a level being edited: its document id and what the level file says about it.
 *
 * @param id the object's id in the document
 * @param def the object as the level format has it: a {@code WallDef} for a wall, a {@code BodyDef}
 *     for a body, and so on, as {@link ObjectKind#type()} says
 */
public record LevelObject(ObjectId id, Record def) {

  /** Rejects an object whose record is not of its kind. */
  public LevelObject {
    if (id == null || def == null || !id.kind().type().isInstance(def)) {
      throw new IllegalArgumentException(
          "an object needs an id and a record of its kind, not " + id + " and " + def);
    }
  }

  /**
   * The object's kind.
   *
   * @return the kind of its id
   */
  public ObjectKind kind() {
    return id.kind();
  }
}
