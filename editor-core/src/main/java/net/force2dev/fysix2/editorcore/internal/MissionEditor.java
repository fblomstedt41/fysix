package net.force2dev.fysix2.editorcore.internal;

import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import net.force2dev.fysix2.editorcore.api.Edit;
import net.force2dev.fysix2.editorcore.api.EditorDefaults;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.MissionFields;

/**
 * The edits of the mission a level is edited with (FX_R11.11, FX_R10.12, docs/adr/0071): its fields
 * set by their paths, a part given another type, names renamed where the mission names them, and
 * entries added and removed. Which fields a type uses, and what a field names, are the format's
 * table ({@link MissionFields}); what a new entry starts as is the editor's defaults'.
 */
public final class MissionEditor {

  /** The lists of the mission that are names, each renamed where the mission names it. */
  private static final Map<String, MissionFields.Among> NAME_LISTS;

  /**
   * The lists of the mission whose entries have an id, with what names them; an event's name is
   * named by nothing, and is shown in the test play's log.
   */
  private static final Map<String, MissionFields.Among> ID_LISTS;

  static {
    Map<String, MissionFields.Among> names = new LinkedHashMap<>();
    names.put("counters", MissionFields.Among.COUNTERS);
    names.put("flags", MissionFields.Among.FLAGS);
    names.put("timers", MissionFields.Among.TIMERS);
    NAME_LISTS = Collections.unmodifiableMap(names);
    Map<String, MissionFields.Among> ids = new LinkedHashMap<>();
    ids.put("goals", MissionFields.Among.GOALS);
    ids.put("texts", MissionFields.Among.TEXTS);
    ids.put("events", null);
    ID_LISTS = Collections.unmodifiableMap(ids);
  }

  private final EditorDefaults defaults;

  /**
   * An editor of missions.
   *
   * @param defaults what new missions and their parts start as
   */
  public MissionEditor(EditorDefaults defaults) {
    this.defaults = defaults;
  }

  /**
   * Sets the mission, or takes it away.
   *
   * @param state the state before
   * @param set the edit
   * @return the state after
   */
  public State set(State state, Edit.SetMission set) {
    if (set.mission() != null && set.mission().formatVersion() != FormatVersion.MISSION) {
      throw new IllegalArgumentException(
          "formatVersion: the editor edits a mission of version " + FormatVersion.MISSION);
    }
    return state.withMission(set.mission());
  }

  /**
   * Sets a field of the mission.
   *
   * @param state the state before
   * @param set the edit
   * @return the state after
   * @throws IllegalArgumentException when the level has no mission, the path no field, or the value
   *     does not fit it
   */
  public State setField(State state, Edit.SetMissionField set) {
    MissionDef mission = existing(state);
    String path = set.path();
    String[] parts = path.split("\\.", -1);
    MissionDef changed;
    if (parts.length == 2 && NAME_LISTS.containsKey(parts[0])) {
      changed = renameName(mission, parts[0], parts[1], set.value());
    } else if (parts.length == 3 && parts[2].equals("id") && ID_LISTS.containsKey(parts[0])) {
      changed = renameEntry(mission, parts[0], path, set.value());
    } else if (parts.length > 1 && parts[parts.length - 1].equals("type")) {
      changed = retype(mission, path.substring(0, path.length() - ".type".length()), set.value());
    } else {
      changed = RecordFields.with(mission, path, set.value());
    }
    return state.withMission(changed);
  }

  /**
   * Adds an entry to a list of the mission.
   *
   * @param state the state before
   * @param add the edit
   * @return the state after
   */
  public State add(State state, Edit.AddMissionEntry add) {
    MissionDef mission = existing(state);
    MissionDef template = defaults.missionTemplate();
    String list = add.list();
    Object entry;
    if (list.equals("goals")) {
      MissionDef.Goal goal =
          cleared(defaults.missionPart(MissionDef.Goal.class, MissionDef.Goal.TYPES.get(0)));
      String id = fresh(template.goals().get(0).id(), ids(mission.goals()));
      entry = RecordFields.with(goal, "id", id);
    } else if (list.equals("events")) {
      MissionDef.Event first = template.events().get(0);
      MissionDef.Trigger when =
          cleared(defaults.missionPart(MissionDef.Trigger.class, MissionDef.Trigger.TYPES.get(0)));
      entry =
          new MissionDef.Event(
              fresh(first.id(), ids(mission.events())),
              when,
              List.of(),
              List.of(),
              first.repeat(),
              first.delay());
    } else if (list.matches("events\\.\\d+\\.conditions")) {
      entry =
          cleared(
              defaults.missionPart(MissionDef.Condition.class, MissionDef.Condition.TYPES.get(0)));
    } else if (list.matches("events\\.\\d+\\.actions")) {
      entry =
          cleared(defaults.missionPart(MissionDef.Action.class, MissionDef.Action.TYPES.get(0)));
    } else if (list.equals("texts")) {
      MissionDef.Text first = template.texts().get(0);
      entry = new MissionDef.Text(fresh(first.id(), ids(mission.texts())), first.text());
    } else if (list.equals("stars")) {
      // A star asks no less than the one before it (FX_R10.10): a new one starts as the last, and
      // the first as the defaults' first.
      if (mission.stars().size() >= MissionDef.MOST_STARS) {
        throw new IllegalArgumentException(
            "stars: a mission gives at most " + MissionDef.MOST_STARS + " stars");
      }
      entry =
          mission.stars().isEmpty()
              ? template.stars().get(0)
              : mission.stars().get(mission.stars().size() - 1);
    } else if (NAME_LISTS.containsKey(list)) {
      @SuppressWarnings("unchecked")
      List<String> names = (List<String>) RecordFields.get(mission, list);
      @SuppressWarnings("unchecked")
      List<String> example = (List<String>) RecordFields.get(template, list);
      entry = fresh(example.get(0), names);
    } else {
      throw new IllegalArgumentException("'" + list + "': no list of the mission to add to");
    }
    List<Object> entries = new ArrayList<>((List<?>) RecordFields.get(mission, list));
    entries.add(entry);
    return state.withMission(RecordFields.with(mission, list, entries));
  }

  /**
   * Removes an entry of a list of the mission.
   *
   * @param state the state before
   * @param remove the edit
   * @return the state after
   */
  public State remove(State state, Edit.RemoveMissionEntry remove) {
    MissionDef mission = existing(state);
    String path = remove.path();
    int dot = path.lastIndexOf('.');
    if (dot < 0 || !path.substring(dot + 1).matches("\\d{1,9}")) {
      throw new IllegalArgumentException("'" + path + "': no entry of a list");
    }
    String list = path.substring(0, dot);
    if (!(RecordFields.get(mission, list) instanceof List<?> entries)) {
      throw new IllegalArgumentException("'" + list + "': no list of the mission");
    }
    int at = Integer.parseInt(path.substring(dot + 1));
    if (at >= entries.size()) {
      throw new IllegalArgumentException("'" + path + "': the list has " + entries.size());
    }
    List<Object> left = new ArrayList<>(entries);
    left.remove(at);
    return state.withMission(RecordFields.with(mission, list, left));
  }

  /**
   * The mission with an object of the level renamed in every field that names objects of the level
   * (FX_R10.12). The level's names are unique among all its objects, so a field that holds the old
   * name names that object.
   *
   * @param mission the mission, or null
   * @param from the object's old name
   * @param to its new name
   * @return the mission after, or null
   */
  public static MissionDef renamedObject(MissionDef mission, String from, String to) {
    return renamed(mission, MissionFields.Naming::objects, from, to);
  }

  /**
   * The mission with a group of computer ships renamed where it names it.
   *
   * @param mission the mission, or null
   * @param from the group's old name
   * @param to its new name
   * @return the mission after, or null
   */
  public static MissionDef renamedGroup(MissionDef mission, String from, String to) {
    return renamed(mission, n -> n.among().equals(List.of(MissionFields.Among.GROUPS)), from, to);
  }

  private static MissionDef renamed(
      MissionDef mission, Predicate<MissionFields.Naming> which, String from, String to) {
    if (mission == null || from.equals(to)) {
      return mission;
    }
    return eachPart(mission, part -> renamedIn(part, which, from, to));
  }

  /** A part with a name changed in every field it uses whose naming the test takes. */
  private static Record renamedIn(
      Record part, Predicate<MissionFields.Naming> which, String from, String to) {
    Class<? extends Record> kind = part.getClass();
    String type = (String) RecordFields.get(part, "type");
    Map<String, Object> changes = new LinkedHashMap<>();
    for (String field : MissionFields.used(kind, type)) {
      MissionFields.Naming naming = MissionFields.naming(kind, type, field);
      if (naming == null || !which.test(naming)) {
        continue;
      }
      Object value = RecordFields.get(part, field);
      if (value instanceof String name && name.equals(from)) {
        changes.put(field, to);
      } else if (value instanceof List<?> names && names.contains(from)) {
        List<String> each = new ArrayList<>();
        names.forEach(name -> each.add(from.equals(name) ? to : (String) name));
        changes.put(field, each);
      }
    }
    return changes.isEmpty() ? part : RecordFields.copy(part, changes);
  }

  /** The mission with every goal, trigger, condition and action changed by a function. */
  private static MissionDef eachPart(MissionDef mission, UnaryOperator<Record> change) {
    List<MissionDef.Goal> goals = new ArrayList<>();
    mission.goals().forEach(goal -> goals.add((MissionDef.Goal) change.apply(goal)));
    List<MissionDef.Event> events = new ArrayList<>();
    for (MissionDef.Event event : mission.events()) {
      List<MissionDef.Condition> conditions = new ArrayList<>();
      event.conditions().forEach(c -> conditions.add((MissionDef.Condition) change.apply(c)));
      List<MissionDef.Action> actions = new ArrayList<>();
      event.actions().forEach(a -> actions.add((MissionDef.Action) change.apply(a)));
      events.add(
          new MissionDef.Event(
              event.id(),
              (MissionDef.Trigger) change.apply(event.when()),
              conditions,
              actions,
              event.repeat(),
              event.delay()));
    }
    Map<String, Object> changes = new LinkedHashMap<>();
    changes.put("goals", goals);
    changes.put("events", events);
    return RecordFields.copy(mission, changes);
  }

  /** A counter, flag or timer renamed, in its list and where the mission names it. */
  private static MissionDef renameName(MissionDef mission, String list, String place, Object to) {
    @SuppressWarnings("unchecked")
    List<String> names = new ArrayList<>((List<String>) RecordFields.get(mission, list));
    if (!place.matches("\\d{1,9}") || Integer.parseInt(place) >= names.size()) {
      throw new IllegalArgumentException("'" + list + "." + place + "': no such name");
    }
    int at = Integer.parseInt(place);
    String name = newName(to, names, at, list);
    String from = names.set(at, name);
    MissionDef changed = RecordFields.with(mission, list, names);
    MissionFields.Among among = NAME_LISTS.get(list);
    return renamed(changed, n -> n.among().equals(List.of(among)), from, name);
  }

  /** A goal, text or event renamed, and a goal or text where the mission names it. */
  private static MissionDef renameEntry(MissionDef mission, String list, String path, Object to) {
    List<String> ids = new ArrayList<>();
    for (Object entry : (List<?>) RecordFields.get(mission, list)) {
      ids.add((String) RecordFields.get((Record) entry, "id"));
    }
    String place = path.split("\\.", -1)[1];
    if (!place.matches("\\d{1,9}") || Integer.parseInt(place) >= ids.size()) {
      throw new IllegalArgumentException("'" + path + "': no such entry");
    }
    int at = Integer.parseInt(place);
    String name = newName(to, ids, at, list);
    String from = ids.get(at);
    MissionDef changed = RecordFields.with(mission, path, name);
    MissionFields.Among among = ID_LISTS.get(list);
    return among == null
        ? changed
        : renamed(changed, n -> n.among().equals(List.of(among)), from, name);
  }

  /** A new name for the entry at a place of a list: not empty, and no other entry's. */
  private static String newName(Object value, List<String> names, int at, String list) {
    String name = value instanceof String text ? text.strip() : "";
    if (name.isEmpty()) {
      throw new IllegalArgumentException(list + ": a name is needed");
    }
    for (int i = 0; i < names.size(); i++) {
      if (i != at && names.get(i).equals(name)) {
        throw new IllegalArgumentException(list + ": '" + name + "' is already taken");
      }
    }
    return name;
  }

  /**
   * A part given another type: the settings every type has are kept, and so are the fields both
   * types use alike that are filled in; the other fields the new type uses are the defaults' for
   * it, with no name chosen; and the rest are emptied.
   */
  private MissionDef retype(MissionDef mission, String partPath, Object value) {
    if (!(RecordFields.get(mission, partPath) instanceof Record part)) {
      throw new IllegalArgumentException("'" + partPath + "': no part of the mission");
    }
    Class<? extends Record> kind = part.getClass();
    if (!MissionFields.parts().contains(kind)) {
      throw new IllegalArgumentException("'" + partPath + "': has no type");
    }
    if (!(value instanceof String type) || !MissionFields.types(kind).contains(type)) {
      throw new IllegalArgumentException(
          partPath + ".type: one of " + MissionFields.types(kind) + ", not " + value);
    }
    String was = (String) RecordFields.get(part, "type");
    Record example = cleared(defaults.missionPart(kind, type));
    Record blank = RecordFields.blank(kind);
    List<String> always = MissionFields.always(kind);
    Map<String, Object> changes = new LinkedHashMap<>();
    for (RecordComponent component : kind.getRecordComponents()) {
      String field = component.getName();
      if (always.contains(field)) {
        continue;
      }
      Object now;
      Object held = RecordFields.get(part, field);
      if (!MissionFields.used(kind, type).contains(field)) {
        now = RecordFields.get(blank, field);
      } else if (common(kind, field)
          || (alike(kind, was, type, field) && !held.equals(empty(blank, field)))) {
        // A setting every type has, as a goal's limits, is the builder's; so is a field both
        // types use alike that the builder has filled in.
        now = held;
      } else {
        now = RecordFields.get(example, field);
      }
      changes.put(field, now);
    }
    changes.put("type", type);
    return replaced(mission, partPath, RecordFields.copy(part, changes));
  }

  /** Whether every type of a part uses a field, as every goal's required, hidden and limits. */
  private static boolean common(Class<? extends Record> kind, String field) {
    for (String type : MissionFields.types(kind)) {
      if (!MissionFields.used(kind, type).contains(field)) {
        return false;
      }
    }
    return true;
  }

  /** A field's empty value: no text, no number, no list, false. */
  private static Object empty(Record blank, String field) {
    return RecordFields.get(blank, field);
  }

  /** Whether a field means the same to two types: both use it, to name the same or nothing. */
  private static boolean alike(
      Class<? extends Record> kind, String was, String type, String field) {
    return MissionFields.used(kind, was).contains(field)
        && Objects.equals(
            MissionFields.naming(kind, was, field), MissionFields.naming(kind, type, field))
        && MissionFields.choices(kind, was, field).equals(MissionFields.choices(kind, type, field));
  }

  /** The mission with the part at a path, a field of a record or an entry of a list, replaced. */
  private static MissionDef replaced(MissionDef mission, String path, Record part) {
    int dot = path.lastIndexOf('.');
    String last = path.substring(dot + 1);
    if (last.matches("\\d{1,9}")) {
      String list = path.substring(0, dot);
      List<Object> entries = new ArrayList<>((List<?>) RecordFields.get(mission, list));
      entries.set(Integer.parseInt(last), part);
      return RecordFields.with(mission, list, entries);
    }
    return RecordFields.with(mission, path, part);
  }

  /**
   * A part as an example for a new one: every field that names something of the level or the
   * mission emptied, since the example's names are not the builder's. A sound is the game's, and
   * kept.
   */
  private static <R extends Record> R cleared(R part) {
    Class<? extends Record> kind = part.getClass();
    String type = (String) RecordFields.get(part, "type");
    Map<String, Object> changes = new LinkedHashMap<>();
    for (String field : MissionFields.used(kind, type)) {
      MissionFields.Naming naming = MissionFields.naming(kind, type, field);
      if (naming != null && !naming.among().contains(MissionFields.Among.SOUNDS)) {
        changes.put(field, RecordFields.get(part, field) instanceof List<?> ? List.of() : "");
      }
    }
    return changes.isEmpty() ? part : RecordFields.copy(part, changes);
  }

  private static List<String> ids(List<? extends Record> entries) {
    List<String> ids = new ArrayList<>();
    entries.forEach(entry -> ids.add((String) RecordFields.get(entry, "id")));
    return ids;
  }

  /** The example's name without its number, followed by the first number no name has. */
  private static String fresh(String example, List<String> taken) {
    String base = example.replaceFirst("-\\d+$", "");
    int n = 1;
    while (taken.contains(base + "-" + n)) {
      n++;
    }
    return base + "-" + n;
  }

  private static MissionDef existing(State state) {
    if (state.mission() == null) {
      throw new IllegalArgumentException("the level has no mission");
    }
    return state.mission();
  }
}
