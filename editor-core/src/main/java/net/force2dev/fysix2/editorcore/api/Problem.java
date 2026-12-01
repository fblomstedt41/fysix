package net.force2dev.fysix2.editorcore.api;

/**
 * Something the check finds wrong with a level (FX_R11.12, FX_R11.27).
 *
 * @param severity whether the level cannot be played as it is, or only may not work as meant
 * @param kind the kind of the object the problem is about, or null when it is about the level as a
 *     whole; {@link LevelDocument#idOf} finds the object
 * @param index the object's place in the level's list of its kind, from 0; -1 when {@code kind} is
 *     null
 * @param message what is wrong, beginning with where, as {@code "spawns[1]: inside the body
 *     'moon'"}
 */
public record Problem(Severity severity, ObjectKind kind, int index, String message) {

  /** Whether a level with the problem can be played. */
  public enum Severity {
    /** The level cannot be played as it is, or a part of it cannot work. */
    ERROR,
    /** The level can be played, but something in it may not work as the builder meant. */
    WARNING
  }
}
