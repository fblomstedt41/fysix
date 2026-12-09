package net.force2dev.fysix2.editorcore.api;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.editorcore.internal.Levels;
import net.force2dev.fysix2.editorcore.internal.RecordFields;
import net.force2dev.fysix2.format.api.AtmosphereDef;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.MissionFields;
import net.force2dev.fysix2.format.api.OrbitDef;
import net.force2dev.fysix2.format.api.StarDef;

/**
 * What a new level and a newly placed object start as. They are read from a level file, {@link
 * #FILE}, so that they are data and can be changed without building the game again, and so that the
 * file can be opened and edited in the editor itself: its own fields and start points are what a
 * new level gets, but for the modes that need objects of their own (those of the team modes other
 * than Strid, which the file names so that it may hold their objects), and its first object of each
 * kind is what a placed object of that kind starts as. The first body without an orbit that is not
 * a star and has no air is the planet; the first with an orbit gives a body the orbit it starts
 * with when it is set going, the first star gives a body what it has of a star when it is made one,
 * and the first body with air gives a body the atmosphere it gets when it is given one
 * (docs/adr/0086).
 *
 * <p>What a new mission and its parts start as are read from a mission file, {@link #MISSION_FILE},
 * in the same way ({@link #withMission}, docs/adr/0071): its own fields are what a new mission
 * gets, its first goal, event, text, counter, flag and timer what a new one of those starts as, its
 * first star what a mission's first star starts as (a later star starts as the one before it), and
 * its first goal, trigger, condition and action of each type what a part given that type takes for
 * the fields the type uses.
 */
public final class EditorDefaults {

  /** The file of the defaults, under the game's data directory. */
  public static final String FILE = "data/editor/defaults.json";

  /** The file of a new mission's defaults, under the game's data directory (docs/adr/0071). */
  public static final String MISSION_FILE = "data/editor/mission.json";

  /** The modes a level cannot be for without objects of theirs (docs/adr/0081). */
  private static final List<String> NEEDS_OBJECTS =
      List.of(LevelDef.MODE_FLAG, LevelDef.MODE_COLLECT, LevelDef.MODE_BALL, LevelDef.MODE_HOLD);

  private final LevelDef newLevel;
  private final Map<ObjectKind, Record> prototypes = new EnumMap<>(ObjectKind.class);
  private final OrbitDef orbit;
  private final StarDef star;
  private final AtmosphereDef atmosphere;

  /** The mission template; null when the defaults have none. */
  private final MissionDef mission;

  private EditorDefaults(EditorDefaults level, MissionDef mission) {
    this.newLevel = level.newLevel;
    this.prototypes.putAll(level.prototypes);
    this.orbit = level.orbit;
    this.star = level.star;
    this.atmosphere = level.atmosphere;
    this.mission = mission;
  }

  private EditorDefaults(LevelDef template) {
    this.mission = null;
    // The modes whose objects a level without objects lacks are named in the template so that
    // its flags, balls, crystals, bases and zones are allowed; a new level is not for them.
    List<String> modes = new ArrayList<>();
    for (String mode : template.modes()) {
      if (!NEEDS_OBJECTS.contains(mode)) {
        modes.add(mode);
      }
    }
    this.newLevel =
        RecordFields.with(
            RecordFields.with(Levels.settings(template), "spawns", template.spawns()),
            "modes",
            List.copyOf(modes));
    OrbitDef firstOrbit = null;
    StarDef firstStar = null;
    AtmosphereDef firstAir = null;
    for (Map.Entry<ObjectKind, Record> object : Levels.objects(template)) {
      Record def = object.getValue();
      if (def instanceof BodyDef body
          && (body.orbit() != null || body.star() != null || body.atmosphere() != null)) {
        if (firstOrbit == null) {
          firstOrbit = body.orbit();
        }
        if (firstStar == null) {
          firstStar = body.star();
        }
        if (firstAir == null) {
          firstAir = body.atmosphere();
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
    if (firstAir == null) {
      throw new IllegalArgumentException(
          FILE + ": needs a body with an atmosphere, for what a body given one gets");
    }
    this.orbit = firstOrbit;
    this.star = firstStar;
    this.atmosphere = firstAir;
  }

  /**
   * Takes the defaults from a level.
   *
   * @param template the level read from {@link #FILE}
   * @return the defaults
   * @throws IllegalArgumentException when the level lacks an object of some kind (for bodies, one
   *     that stands still, is no star and has no air), has no body whose orbit circles a fixed
   *     point, no star, or no body with an atmosphere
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
   * These defaults with what a new mission and its parts start as (docs/adr/0071).
   *
   * @param template the mission read from {@link #MISSION_FILE}
   * @return the defaults with the mission's
   * @throws IllegalArgumentException when the template lacks a goal, trigger, condition or action
   *     of some type, or an event, a text, a counter, a flag, a timer or a star
   */
  public EditorDefaults withMission(MissionDef template) {
    List<String> lacking = new ArrayList<>();
    for (Class<? extends Record> part : MissionFields.parts()) {
      for (String type : MissionFields.types(part)) {
        if (find(template, part, type) == null) {
          lacking.add(part.getSimpleName() + " " + type);
        }
      }
    }
    if (template.events().isEmpty()
        || template.texts().isEmpty()
        || template.counters().isEmpty()
        || template.flags().isEmpty()
        || template.timers().isEmpty()
        || template.stars().isEmpty()) {
      lacking.add("an event, a text, a counter, a flag, a timer and a star");
    }
    if (!lacking.isEmpty()) {
      throw new IllegalArgumentException(
          MISSION_FILE + ": needs an example of each part; there is none of " + lacking);
    }
    return new EditorDefaults(this, template);
  }

  /**
   * The mission "new mission" makes: the template's own fields, naming the level it is for, and no
   * counters, flags, timers, texts, goals, events or stars.
   *
   * @param level the path of its level among the game's files or the player's own
   * @return the new mission
   * @throws IllegalStateException when these defaults have no mission's
   */
  public MissionDef newMission(String level) {
    MissionDef template = missionTemplate();
    return new MissionDef(
        template.formatVersion(),
        template.name(),
        level,
        template.briefing(),
        template.start(),
        template.timeLimit(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        template.summaryWon(),
        template.summaryLost());
  }

  /**
   * The mission the parts of a mission start as: its first goal, event, text, counter, flag, timer
   * and star, and its first part of each type.
   *
   * @return the template, as read from {@link #MISSION_FILE}
   * @throws IllegalStateException when these defaults have no mission's
   */
  public MissionDef missionTemplate() {
    if (mission == null) {
      throw new IllegalStateException("the editor's defaults have no mission's");
    }
    return mission;
  }

  /**
   * What a part of a mission given a type starts as: the template's first goal, trigger, condition
   * or action of that type.
   *
   * @param <R> the part's record
   * @param part one of {@link MissionFields#parts()}
   * @param type one of the part's types
   * @return the part, as the template has it, names and all
   * @throws IllegalStateException when these defaults have no mission's
   * @throws IllegalArgumentException when the type is not one of the part's
   */
  public <R extends Record> R missionPart(Class<R> part, String type) {
    R found = find(missionTemplate(), part, type);
    if (found == null) {
      throw new IllegalArgumentException(part.getSimpleName() + " has no type " + type);
    }
    return found;
  }

  private static <R extends Record> R find(MissionDef template, Class<R> part, String type) {
    List<Record> all = new ArrayList<>(template.goals());
    for (MissionDef.Event event : template.events()) {
      all.add(event.when());
      all.addAll(event.conditions());
      all.addAll(event.actions());
    }
    for (Record each : all) {
      if (part.isInstance(each) && type.equals(RecordFields.get(each, "type"))) {
        return part.cast(each);
      }
    }
    return null;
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

  /**
   * What a body is given when it is given an atmosphere (FX_R04.30, docs/adr/0086).
   *
   * @return the shell's height and drag, as the template's first body with air has them
   */
  public AtmosphereDef atmosphere() {
    return atmosphere;
  }
}
