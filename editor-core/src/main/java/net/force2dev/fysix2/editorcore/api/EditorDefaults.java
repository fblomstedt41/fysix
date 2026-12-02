package net.force2dev.fysix2.editorcore.api;

import java.util.EnumMap;
import java.util.Map;
import net.force2dev.fysix2.editorcore.internal.Levels;
import net.force2dev.fysix2.editorcore.internal.RecordFields;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.OrbitDef;
import net.force2dev.fysix2.format.api.StarDef;

/**
 * What a new level and a newly placed object start as. They are read from a level file, {@link
 * #FILE}, so that they are data and can be changed without building the game again, and so that the
 * file can be opened and edited in the editor itself: its own fields and start points are what a
 * new level gets, and its first object of each kind is what a placed object of that kind starts as.
 * The first body without an orbit that is not a star is the planet; the first with an orbit gives a
 * body the orbit it starts with when it is set going, and the first star gives a body what it has
 * of a star when it is made one.
 */
public final class EditorDefaults {

  /** The file of the defaults, under the game's data directory. */
  public static final String FILE = "data/editor/defaults.json";

  private final LevelDef newLevel;
  private final Map<ObjectKind, Record> prototypes = new EnumMap<>(ObjectKind.class);
  private final OrbitDef orbit;
  private final StarDef star;

  private EditorDefaults(LevelDef template) {
    this.newLevel = RecordFields.with(Levels.settings(template), "spawns", template.spawns());
    OrbitDef firstOrbit = null;
    StarDef firstStar = null;
    for (Map.Entry<ObjectKind, Record> object : Levels.objects(template)) {
      Record def = object.getValue();
      if (def instanceof BodyDef body && (body.orbit() != null || body.star() != null)) {
        if (firstOrbit == null) {
          firstOrbit = body.orbit();
        }
        if (firstStar == null) {
          firstStar = body.star();
        }
      } else {
        prototypes.putIfAbsent(object.getKey(), def);
      }
    }
    for (ObjectKind kind : ObjectKind.values()) {
      if (!prototypes.containsKey(kind)) {
        throw new IllegalArgumentException(
            FILE + ": needs an object of each kind; there is none in " + kind.listName());
      }
    }
    if (firstOrbit == null || firstOrbit.around() != null) {
      throw new IllegalArgumentException(
          FILE + ": needs a body with an orbit around a fixed point, for the default orbit");
    }
    if (firstStar == null) {
      throw new IllegalArgumentException(FILE + ": needs a star, for what a body made one gets");
    }
    this.orbit = firstOrbit;
    this.star = firstStar;
  }

  /**
   * Takes the defaults from a level.
   *
   * @param template the level read from {@link #FILE}
   * @return the defaults
   * @throws IllegalArgumentException when the level lacks an object of some kind (for bodies, one
   *     that stands still and is no star), has no body whose orbit circles a fixed point, or no
   *     star
   */
  public static EditorDefaults of(LevelDef template) {
    return new EditorDefaults(template);
  }

  /**
   * The level that "new" makes (FX_R11.02): the template's own fields and start points, and no
   * other objects.
   *
   * @return the new level
   */
  public LevelDef newLevel() {
    return newLevel;
  }

  /**
   * What a placed object of a kind starts as, before it is moved to its place and named.
   *
   * @param kind the kind of object
   * @return the format's record for it
   */
  public Record prototype(ObjectKind kind) {
    return prototypes.get(kind);
  }

  /**
   * The orbit a body is given when it is set going: around a fixed point.
   *
   * @return the orbit, as the template has it
   */
  public OrbitDef orbit() {
    return orbit;
  }

  /**
   * What a body is given when it is made a star (FX_R07.03.02).
   *
   * @return the star's heat and reach, as the template's first star has them
   */
  public StarDef star() {
    return star;
  }
}
