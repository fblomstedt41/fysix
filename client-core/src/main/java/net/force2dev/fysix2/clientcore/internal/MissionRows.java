package net.force2dev.fysix2.clientcore.internal;

import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.Sound;
import net.force2dev.fysix2.editorcore.api.Edit;
import net.force2dev.fysix2.editorcore.api.ListedObject;
import net.force2dev.fysix2.editorcore.api.ObjectId;
import net.force2dev.fysix2.editorcore.api.ObjectList;
import net.force2dev.fysix2.editorcore.api.Unit;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.MissionFields;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.sim.api.SimConstants;

/**
 * The mission tool (FX_R11.11, docs/adr/0071): the mission's forms in the property panel, and a
 * click on the level that chooses an object for the field in hand. The panel shows one part of the
 * mission at a time, chosen in its first row: the mission itself, a goal, an event with its
 * trigger, conditions and actions, or the texts and names. Which fields a part's type has, the
 * words of its choices, and what a field that names something chooses among are the format's table
 * ({@link MissionFields}); every change goes through the document's edits, so that it can be
 * undone.
 */
final class MissionRows {

  /** The button that gives the level a mission. */
  static final String NEW = "mission.new";

  /** The row that chooses the part in hand. */
  static final String PART = "mission.part";

  /** The button that adds a goal. */
  static final String ADD_GOAL = "mission.addGoal";

  /** The button that adds an event. */
  static final String ADD_EVENT = "mission.addEvent";

  /** The button that adds a condition to the event in hand. */
  static final String ADD_CONDITION = "mission.addCondition";

  /** The button that adds an action to the event in hand. */
  static final String ADD_ACTION = "mission.addAction";

  /** The buttons that add a text, a counter, a flag and a timer. */
  static final String ADD = "mission.add.";

  /** The buttons that remove an entry, followed by the entry's path, as {@code goals.1}. */
  static final String REMOVE = "mission.remove.";

  /** The button that takes the mission away. */
  static final String REMOVE_MISSION = "mission.removeMission";

  /** The row that chooses the field a click on the level fills in. */
  static final String PICK = "mission.pick";

  /** The row that chooses the level of difficulty of a test play. */
  static final String DIFFICULTY = "mission.difficulty";

  /** The button that starts a test play from the latest checkpoint (FX_R11.28). */
  static final String FROM_CHECKPOINT = "mission.fromCheckpoint";

  /** The part in hand that is the texts and the names of the counters, flags and timers. */
  static final String NAMES = "names";

  /** The end of a pick target that is a place, the part's x and y; no field has the name. */
  private static final String PLACE = ".at";

  /** The lists of names on the page of names, each with its button and its entries' heading. */
  private static final List<String> NAME_LISTS = List.of("counters", "flags", "timers");

  private MissionRows() {}

  // ---- The rows

  /**
   * The rows of the mission tool.
   *
   * @param m the editor
   * @return the rows
   */
  static List<PropertyRows.Row> of(EditorModel m) {
    Texts texts = m.texts;
    MissionDef mission = m.document.mission();
    List<PropertyRows.Row> rows = new ArrayList<>();
    if (mission == null) {
      rows.add(
          row(
              PART,
              texts.get("editor.missionNone"),
              texts.get("editor.missionNoneHelp"),
              EditorSession.Kind.INFO,
              "",
              none(texts),
              List.of(),
              List.of(),
              List.of()));
      rows.add(button(NEW, texts, "editor.missionNew", "editor.missionNewHelp", ""));
      return rows;
    }
    String part = part(m);
    rows.add(partRow(m, mission, part));
    rows.add(button(ADD_GOAL, texts, "editor.missionAddGoal", "editor.missionAddGoalHelp", ""));
    rows.add(button(ADD_EVENT, texts, "editor.missionAddEvent", "editor.missionAddEventHelp", ""));
    if (part.isEmpty()) {
      missionRows(m, mission, rows);
    } else if (part.equals(NAMES)) {
      nameRows(m, mission, rows);
    } else if (part.startsWith("goals.")) {
      MissionDef.Goal goal = mission.goals().get(index(part));
      partRows(m, mission, goal, part, "", rows);
      rows.add(
          button(REMOVE + part, texts, "editor.missionRemove", "editor.missionRemoveHelp", ""));
    } else {
      eventRows(m, mission, part, rows);
    }
    List<String> targets = targets(mission, part);
    if (!targets.isEmpty()) {
      List<String> words = new ArrayList<>();
      List<Boolean> chosen = new ArrayList<>();
      String target = target(m, targets);
      for (String each : targets) {
        words.add(targetWord(m, mission, each));
        chosen.add(each.equals(target));
      }
      rows.add(
          row(
              PICK,
              texts.get("editor.missionPick"),
              texts.get("editor.missionPickHelp"),
              EditorSession.Kind.CHOICE,
              targetWord(m, mission, target),
              texts.format("editor.preset", words.get(0)),
              words,
              chosen,
              new ArrayList<>(targets)));
    }
    return rows;
  }

  /** The part in hand, or the mission itself when the part in hand is gone. */
  static String part(EditorModel m) {
    MissionDef mission = m.document.mission();
    String part = m.missionPart;
    if (mission == null || part.isEmpty() || part.equals(NAMES)) {
      return part;
    }
    int at = index(part);
    int size = part.startsWith("goals.") ? mission.goals().size() : mission.events().size();
    return at < size ? part : "";
  }

  private static PropertyRows.Row partRow(EditorModel m, MissionDef mission, String part) {
    Texts texts = m.texts;
    List<String> words = new ArrayList<>(List.of(texts.get("editor.missionItself")));
    List<Object> values = new ArrayList<>(List.of(""));
    for (int g = 0; g < mission.goals().size(); g++) {
      words.add(texts.format("editor.missionGoalPart", mission.goals().get(g).id()));
      values.add("goals." + g);
    }
    for (int e = 0; e < mission.events().size(); e++) {
      words.add(texts.format("editor.missionEventPart", mission.events().get(e).id()));
      values.add("events." + e);
    }
    words.add(texts.get("editor.missionNamesPart"));
    values.add(NAMES);
    List<Boolean> chosen = new ArrayList<>();
    values.forEach(value -> chosen.add(value.equals(part)));
    return row(
        PART,
        texts.get("editor.missionPart"),
        texts.get("editor.missionPartHelp"),
        EditorSession.Kind.CHOICE,
        words.get(values.indexOf(part)),
        texts.format("editor.preset", words.get(0)),
        words,
        chosen,
        values);
  }

  /**
   * The mission's own fields, by reflection over the format's record, so that a field added to the
   * mission is shown once it has words: a text, a number, yes or no, or a record's fields. The
   * lists of its parts and names have pages of their own.
   */
  private static void missionRows(EditorModel m, MissionDef mission, List<PropertyRows.Row> rows) {
    for (RecordComponent component : MissionDef.class.getRecordComponents()) {
      String field = component.getName();
      if (field.equals("formatVersion") || component.getType() == List.class) {
        continue;
      }
      Object value = read(mission, field);
      if (value instanceof MissionDef.Start start) {
        for (RecordComponent inner : MissionDef.Start.class.getRecordComponents()) {
          String name = inner.getName();
          rows.add(startRow(m, start, name));
        }
      } else if (field.equals("level")) {
        rows.add(
            plain(
                m,
                field,
                "Mission",
                field,
                "",
                "",
                EditorSession.Kind.INFO,
                (String) value,
                Unit.NONE));
      } else {
        Unit unit = field.equals("timeLimit") ? Unit.SECONDS : Unit.NONE;
        rows.add(valueRow(m, field, "Mission", field, "", "", value, unit));
      }
    }
    starRows(m, mission, rows);
    // How a test play of it is played: not part of the mission, but chosen beside it.
    List<String> words = new ArrayList<>();
    for (String level : MissionDef.DIFFICULTIES) {
      words.add(choiceWord(m.texts, "Condition", "name", level));
    }
    List<Boolean> chosen = new ArrayList<>();
    MissionDef.DIFFICULTIES.forEach(level -> chosen.add(level.equals(m.testDifficulty)));
    rows.add(
        row(
            DIFFICULTY,
            m.texts.get("editor.missionDifficulty"),
            m.texts.get("editor.missionDifficultyHelp"),
            EditorSession.Kind.CHOICE,
            words.get(MissionDef.DIFFICULTIES.indexOf(m.testDifficulty)),
            m.texts.format("editor.preset", words.get(1)),
            words,
            chosen,
            new ArrayList<>(MissionDef.DIFFICULTIES)));
    if (m.checkpoint == null) {
      rows.add(
          row(
              FROM_CHECKPOINT,
              m.texts.get("editor.missionFromCheckpoint"),
              m.texts.get("editor.missionFromCheckpointHelp"),
              EditorSession.Kind.INFO,
              m.texts.get("editor.missionNoCheckpoint"),
              none(m.texts),
              List.of(),
              List.of(),
              List.of()));
    } else {
      // The button itself says how far in the checkpoint was saved: the window draws a button
      // row as its label and nothing else (docs/adr/0071, addendum on the playtest's P11).
      String seconds = Texts.number(m.checkpoint.tick() * SimConstants.TICK_SECONDS, 1);
      String label = m.texts.format("editor.missionFromCheckpointAt", seconds);
      rows.add(
          row(
              FROM_CHECKPOINT,
              label,
              m.texts.get("editor.missionFromCheckpointHelp"),
              EditorSession.Kind.BUTTON,
              m.texts.format("editor.missionCheckpointAt", seconds),
              none(m.texts),
              List.of(label),
              List.of(false),
              List.of(true)));
    }
    rows.add(
        button(
            REMOVE_MISSION,
            m.texts,
            "editor.missionRemoveMission",
            "editor.missionRemoveMissionHelp",
            ""));
  }

  /**
   * The limits of each star (FX_R10.10, docs/adr/0070), first star first, each removed by its
   * button, and a button for another while the mission gives fewer than {@link
   * MissionDef#MOST_STARS}.
   */
  private static void starRows(EditorModel m, MissionDef mission, List<PropertyRows.Row> rows) {
    Texts texts = m.texts;
    for (int s = 0; s < mission.stars().size(); s++) {
      MissionDef.Star star = mission.stars().get(s);
      String heading = texts.format("editor.missionStarEntry", s + 1);
      for (RecordComponent component : MissionDef.Star.class.getRecordComponents()) {
        String field = component.getName();
        Unit unit = field.equals("seconds") ? Unit.SECONDS : Unit.NONE;
        rows.add(
            valueRow(
                m,
                "stars." + s + "." + field,
                "Star",
                field,
                "",
                heading,
                read(star, field),
                unit));
      }
      rows.add(
          button(
              REMOVE + "stars." + s,
              texts,
              "editor.missionRemove",
              "editor.missionRemoveHelp",
              heading));
    }
    if (mission.stars().size() < MissionDef.MOST_STARS) {
      rows.add(
          button(ADD + "stars", texts, "editor.missionAddStar", "editor.missionAddStarHelp", ""));
    }
  }

  /** A row of what the player starts with: its ship and equipment chosen, its rounds typed. */
  private static PropertyRows.Row startRow(EditorModel m, MissionDef.Start start, String field) {
    Texts texts = m.texts;
    String path = "start." + field;
    Object value = read(start, field);
    if (field.equals("ship")) {
      List<String> ships = new ArrayList<>(List.of(m.data.fighter.id()));
      if (!ships.contains(start.ship())) {
        ships.add(start.ship());
      }
      return choice(m, path, "Start", field, "", start.ship(), ships, ships);
    }
    if (field.equals("ability")) {
      List<Object> values = new ArrayList<>(List.of(""));
      values.addAll(ShipDef.EQUIPMENT);
      List<String> words = new ArrayList<>();
      for (Object each : values) {
        words.add(
            texts.get(
                each.equals(ShipDef.AFTERBURNER)
                    ? "hud.afterburner"
                    : each.equals(ShipDef.BRAKE) ? "hud.brake" : "hud.noEquipment"));
      }
      return choice(m, path, "Start", field, "", start.ability(), words, values);
    }
    if (field.equals("rounds")) {
      List<String> each = new ArrayList<>();
      start.rounds().forEach(r -> each.add(Integer.toString(r)));
      return plain(
          m,
          path,
          "Start",
          field,
          "",
          "",
          EditorSession.Kind.TEXT,
          String.join(", ", each),
          Unit.NONE);
    }
    return valueRow(m, path, "Start", field, "", "", value, Unit.NONE);
  }

  /** An event's own fields, its trigger, its conditions and its actions, each with its buttons. */
  private static void eventRows(
      EditorModel m, MissionDef mission, String part, List<PropertyRows.Row> rows) {
    Texts texts = m.texts;
    MissionDef.Event event = mission.events().get(index(part));
    for (RecordComponent component : MissionDef.Event.class.getRecordComponents()) {
      String field = component.getName();
      Object value = read(event, field);
      if (value instanceof Record || value instanceof List<?>) {
        continue;
      }
      Unit unit = field.equals("delay") ? Unit.SECONDS : Unit.NONE;
      rows.add(valueRow(m, part + "." + field, "Event", field, "", "", value, unit));
    }
    partRows(m, mission, event.when(), part + ".when", texts.get("editor.missionWhen"), rows);
    for (int c = 0; c < event.conditions().size(); c++) {
      String path = part + ".conditions." + c;
      String heading = texts.format("editor.missionIf", c + 1);
      partRows(m, mission, event.conditions().get(c), path, heading, rows);
      rows.add(
          button(
              REMOVE + path, texts, "editor.missionRemove", "editor.missionRemoveHelp", heading));
    }
    rows.add(
        button(
            ADD_CONDITION,
            texts,
            "editor.missionAddCondition",
            "editor.missionAddConditionHelp",
            ""));
    for (int a = 0; a < event.actions().size(); a++) {
      String path = part + ".actions." + a;
      String heading = texts.format("editor.missionDo", a + 1);
      partRows(m, mission, event.actions().get(a), path, heading, rows);
      rows.add(
          button(
              REMOVE + path, texts, "editor.missionRemove", "editor.missionRemoveHelp", heading));
    }
    rows.add(
        button(ADD_ACTION, texts, "editor.missionAddAction", "editor.missionAddActionHelp", ""));
    rows.add(button(REMOVE + part, texts, "editor.missionRemove", "editor.missionRemoveHelp", ""));
  }

  /** The texts, and the names of the counters, flags and timers, each with its buttons. */
  private static void nameRows(EditorModel m, MissionDef mission, List<PropertyRows.Row> rows) {
    Texts texts = m.texts;
    for (int t = 0; t < mission.texts().size(); t++) {
      MissionDef.Text text = mission.texts().get(t);
      String heading = texts.format("editor.missionTextEntry", t + 1);
      for (RecordComponent component : MissionDef.Text.class.getRecordComponents()) {
        String field = component.getName();
        rows.add(
            valueRow(
                m,
                "texts." + t + "." + field,
                "Text",
                field,
                "",
                heading,
                read(text, field),
                Unit.NONE));
      }
      rows.add(
          button(
              REMOVE + "texts." + t,
              texts,
              "editor.missionRemove",
              "editor.missionRemoveHelp",
              heading));
    }
    rows.add(button(ADD + "texts", texts, "editor.missionAddText", "editor.missionAddHelp", ""));
    for (String list : NAME_LISTS) {
      @SuppressWarnings("unchecked")
      List<String> names = (List<String>) read(mission, list);
      for (int n = 0; n < names.size(); n++) {
        String heading =
            switch (list) {
              case "counters" -> texts.format("editor.missionCounterEntry", n + 1);
              case "flags" -> texts.format("editor.missionFlagEntry", n + 1);
              default -> texts.format("editor.missionTimerEntry", n + 1);
            };
        String key = "Mission." + list;
        rows.add(
            row(
                list + "." + n,
                heading,
                texts.get(MissionTexts.HELP.get(key)),
                EditorSession.Kind.TEXT,
                names.get(n),
                none(texts),
                List.of(),
                List.of(),
                List.of()));
        rows.add(
            button(
                REMOVE + list + "." + n,
                texts,
                "editor.missionRemove",
                "editor.missionRemoveHelp",
                heading + ": "));
      }
      String add =
          switch (list) {
            case "counters" -> "editor.missionAddCounter";
            case "flags" -> "editor.missionAddFlag";
            default -> "editor.missionAddTimer";
          };
      rows.add(button(ADD + list, texts, add, "editor.missionAddHelp", ""));
    }
  }

  /**
   * The rows of a goal, trigger, condition or action: the fields every type has, then those its
   * type uses, each as the format's table says it is chosen.
   */
  private static void partRows(
      EditorModel m,
      MissionDef mission,
      Record part,
      String path,
      String heading,
      List<PropertyRows.Row> rows) {
    Class<? extends Record> kind = part.getClass();
    String name = kind.getSimpleName();
    String type = (String) read(part, "type");
    List<String> fields = new ArrayList<>(MissionFields.always(kind));
    fields.addAll(MissionFields.used(kind, type));
    for (String field : fields) {
      String at = path + "." + field;
      Object value = read(part, field);
      List<String> choices = MissionFields.choices(kind, type, field);
      MissionFields.Naming naming = MissionFields.naming(kind, type, field);
      if (!choices.isEmpty()) {
        List<String> words = new ArrayList<>();
        for (String each : choices) {
          words.add(choiceWord(m.texts, name, field, each));
        }
        rows.add(choice(m, at, name, field, heading, type, (String) value, words, choices));
      } else if (naming != null) {
        List<String> among = names(m, mission, naming);
        rows.add(named(m, at, name, field, heading, type, value, among));
      } else {
        rows.add(valueRow(m, at, name, field, type, heading, value, unit(name, field, type)));
      }
    }
  }

  /** The word of a choice: a type, an option, a level of difficulty, or a comparison as it is. */
  private static String choiceWord(Texts texts, String part, String field, String choice) {
    if (field.equals("type")) {
      return texts.get(MissionTexts.TYPES.get(part + "=" + choice));
    }
    if (field.equals("option")) {
      return texts.get(MissionTexts.OPTIONS.get(choice));
    }
    return switch (choice) {
      case MissionDef.EASY -> texts.get("setup.difficultyEasy");
      case MissionDef.MEDIUM -> texts.get("setup.difficultyMedium");
      case MissionDef.HARD -> texts.get("setup.difficultyHard");
      default -> choice;
    };
  }

  /**
   * The names a field that names something chooses among: the format's, and the game's sounds and
   * music.
   */
  private static List<String> names(
      EditorModel m, MissionDef mission, MissionFields.Naming naming) {
    List<String> names = new ArrayList<>();
    for (MissionFields.Among among : naming.among()) {
      List<String> each = new ArrayList<>();
      if (among == MissionFields.Among.SOUNDS) {
        // The sounds a mission plays once, and then the music it can change to (FX_R10.04.32).
        for (Sound sound : Sound.values()) {
          if (AudioDirector.missionSound(sound.id(), m.data.sounds) != null) {
            each.add(sound.id());
          }
        }
        each.addAll(net.force2dev.fysix2.format.api.LevelDef.MUSIC);
      } else {
        each.addAll(among.names(mission, m.document.level()));
      }
      for (String name : each) {
        if (!names.contains(name)) {
          names.add(name);
        }
      }
    }
    return names;
  }

  /** The unit of a number of a part, which can be the type's own. */
  private static Unit unit(String part, String field, String type) {
    return switch (part + "." + field) {
      case "Goal.timeLimit", "Goal.seconds" -> Unit.SECONDS;
      case "Goal.minSpeed", "Goal.maxSpeed" -> Unit.E_PER_SECOND;
      case "Goal.minHull", "Goal.maxDamage" -> Unit.POINTS;
      case "Goal.sight", "Goal.engineSight", "Action.x", "Action.y", "Action.reach" -> Unit.E;
      case "Trigger.value" ->
          switch (type) {
            case MissionDef.Trigger.TIME -> Unit.SECONDS;
            case MissionDef.Trigger.HULL -> Unit.POINTS;
            case MissionDef.Trigger.SPEED -> Unit.E_PER_SECOND;
            default -> Unit.NONE;
          };
      case "Condition.value" -> type.equals(MissionDef.Condition.TIME) ? Unit.SECONDS : Unit.NONE;
      case "Action.value" ->
          switch (type) {
            case MissionDef.Action.GRAVITY -> Unit.FACTOR;
            case MissionDef.Action.EXPLODE -> Unit.IMPULSE;
            case MissionDef.Action.TIMER, MissionDef.Action.CAMERA -> Unit.SECONDS;
            case MissionDef.Action.CHECKPOINT -> Unit.DEGREES;
            default -> Unit.NONE;
          };
      default -> Unit.NONE;
    };
  }

  // ---- What the rows are made of

  private static String label(Texts texts, String part, String field, String type) {
    String key = MissionTexts.LABELS.get(part + "." + field + "=" + type);
    if (key == null) {
      key = MissionTexts.LABELS.get(part + "." + field);
    }
    if (key == null) {
      throw new IllegalStateException("no words for the mission's field " + part + "." + field);
    }
    return texts.get(key);
  }

  private static String help(Texts texts, String part, String field, String type) {
    String key = MissionTexts.HELP.get(part + "." + field + "=" + type);
    if (key == null) {
      key = MissionTexts.HELP.get(part + "." + field);
    }
    return texts.get(key);
  }

  static String none(Texts texts) {
    return texts.format("editor.preset", texts.get("editor.none"));
  }

  /** A number, text or yes-or-no field. */
  private static PropertyRows.Row valueRow(
      EditorModel m,
      String path,
      String part,
      String field,
      String type,
      String heading,
      Object value,
      Unit unit) {
    EditorSession.Kind kind =
        value instanceof Boolean
            ? EditorSession.Kind.FLAG
            : value instanceof Number ? EditorSession.Kind.NUMBER : EditorSession.Kind.TEXT;
    if (kind == EditorSession.Kind.FLAG) {
      Texts texts = m.texts;
      boolean on = (Boolean) value;
      return row(
          path,
          heading + label(texts, part, field, type),
          help(texts, part, field, type),
          kind,
          texts.get(on ? "editor.yes" : "editor.no"),
          none(texts),
          List.of(texts.get("editor.no"), texts.get("editor.yes")),
          List.of(!on, on),
          List.of(false, true));
    }
    String shown =
        value instanceof Number number ? PropertyRows.format(number) : String.valueOf(value);
    return plain(m, path, part, field, type, heading, kind, shown, unit);
  }

  private static PropertyRows.Row plain(
      EditorModel m,
      String path,
      String part,
      String field,
      String type,
      String heading,
      EditorSession.Kind kind,
      String value,
      Unit unit) {
    Texts texts = m.texts;
    return row(
        path,
        heading + label(texts, part, field, type),
        help(texts, part, field, type),
        kind,
        value,
        none(texts),
        List.of(),
        List.of(),
        List.of(),
        EditorTexts.unit(unit, texts));
  }

  /** One of fixed choices, as the format lists them. */
  private static PropertyRows.Row choice(
      EditorModel m,
      String path,
      String part,
      String field,
      String heading,
      String current,
      List<String> words,
      List<?> values) {
    return choice(m, path, part, field, heading, "", current, words, values);
  }

  private static PropertyRows.Row choice(
      EditorModel m,
      String path,
      String part,
      String field,
      String heading,
      String type,
      String current,
      List<String> words,
      List<?> values) {
    Texts texts = m.texts;
    List<Boolean> chosen = new ArrayList<>();
    String shown = current;
    for (int i = 0; i < values.size(); i++) {
      chosen.add(values.get(i).equals(current));
      if (values.get(i).equals(current)) {
        shown = words.get(i);
      }
    }
    return row(
        path,
        heading + label(texts, part, field, type),
        help(texts, part, field, type),
        EditorSession.Kind.CHOICE,
        shown,
        texts.format("editor.preset", words.get(0)),
        words,
        chosen,
        new ArrayList<>(values));
  }

  /**
   * A field that names something: one name chosen among those there are, none first; or, for a
   * list, each turned on or off. A name the field holds that is not among them is offered too, so
   * that it shows and can be changed.
   */
  private static PropertyRows.Row named(
      EditorModel m,
      String path,
      String part,
      String field,
      String heading,
      String type,
      Object value,
      List<String> among) {
    Texts texts = m.texts;
    List<String> offered = new ArrayList<>(among);
    if (value instanceof List<?> list) {
      for (Object name : list) {
        if (!offered.contains((String) name)) {
          offered.add((String) name);
        }
      }
      List<Boolean> chosen = new ArrayList<>();
      offered.forEach(name -> chosen.add(list.contains(name)));
      List<String> held = new ArrayList<>();
      list.forEach(name -> held.add((String) name));
      return row(
          path,
          heading + label(texts, part, field, type),
          help(texts, part, field, type),
          EditorSession.Kind.CHOICES,
          String.join(", ", held),
          none(texts),
          offered,
          chosen,
          new ArrayList<>(offered));
    }
    String current = (String) value;
    if (!current.isEmpty() && !offered.contains(current)) {
      offered.add(current);
    }
    List<String> words = new ArrayList<>(List.of(texts.get("editor.none")));
    words.addAll(offered);
    List<Object> values = new ArrayList<>(List.of(""));
    values.addAll(offered);
    return choice(m, path, part, field, heading, type, current, words, values);
  }

  static PropertyRows.Row button(
      String path, Texts texts, String word, String help, String heading) {
    String label = texts.get(word);
    return row(
        path,
        heading + label,
        texts.get(help),
        EditorSession.Kind.BUTTON,
        "",
        none(texts),
        List.of(label),
        List.of(false),
        List.of(true));
  }

  static PropertyRows.Row row(
      String path,
      String label,
      String help,
      EditorSession.Kind kind,
      String value,
      String preset,
      List<String> choices,
      List<Boolean> chosen,
      List<Object> values) {
    return row(path, label, help, kind, value, preset, choices, chosen, values, "");
  }

  private static PropertyRows.Row row(
      String path,
      String label,
      String help,
      EditorSession.Kind kind,
      String value,
      String preset,
      List<String> choices,
      List<Boolean> chosen,
      List<Object> values,
      String unit) {
    return new PropertyRows.Row(
        new EditorSession.PropertyRow(
            path, label, help, kind, value, unit, preset, choices, chosen),
        values);
  }

  // ---- What the rows do

  /**
   * A number or a text typed in a row of the mission.
   *
   * @param m the editor
   * @param row the row
   * @param text what was typed
   */
  static void enter(EditorModel m, PropertyRows.Row row, String text) {
    String path = row.shown().path();
    if (row.shown().kind() == EditorSession.Kind.NUMBER) {
      Double number = PropertyRows.parse(text);
      if (number == null) {
        m.status = m.texts.format("editor.notANumber", row.shown().label(), text);
        return;
      }
      m.apply(new Edit.SetMissionField(path, number));
    } else if (path.equals("start.rounds")) {
      List<Integer> rounds = new ArrayList<>();
      for (String each : text.split(",", -1)) {
        Double number = PropertyRows.parse(each);
        if (each.isBlank() && text.isBlank()) {
          continue;
        }
        if (number == null || number != Math.rint(number)) {
          m.status = m.texts.format("editor.notANumber", row.shown().label(), text);
          return;
        }
        rounds.add(number.intValue());
      }
      m.apply(new Edit.SetMissionField(path, rounds));
    } else if (row.shown().kind() == EditorSession.Kind.TEXT) {
      m.apply(new Edit.SetMissionField(path, text));
    } else {
      throw new IllegalArgumentException("the row " + path + " is chosen, not typed");
    }
  }

  /**
   * A choice in a row of the mission: a button pressed, the part in hand, the field a click fills,
   * a choice of a field, a name turned on or off.
   *
   * @param m the editor
   * @param row the row
   * @param index the choice
   */
  static void choose(EditorModel m, PropertyRows.Row row, int index) {
    String path = row.shown().path();
    Object value = row.values().get(index);
    MissionDef mission = m.document.mission();
    if (path.equals(NEW)) {
      List<String> modes = new ArrayList<>(m.document.level().modes());
      if (!modes.contains(LevelDef.MODE_MISSION)) {
        modes.add(LevelDef.MODE_MISSION);
      }
      // The mission names its level's file: until the level is saved, the own file its name makes,
      // which saving makes right.
      String named = EditorModel.ownPath(m.document.level().name());
      String level =
          m.document.fileName() != null
              ? m.document.fileName()
              : named != null ? named : m.data.editorDefaults.missionTemplate().level();
      if (m.apply(
          List.of(
              new Edit.SetMission(m.data.editorDefaults.newMission(level)),
              new Edit.SetLevelField("modes", modes)))) {
        m.missionPart = "";
        // A checkpoint kept is of a mission that was here before and has been taken away.
        m.forgetCheckpoint();
      }
    } else if (path.equals(PART)) {
      m.missionPart = (String) value;
      m.missionPick = "";
    } else if (path.equals(PICK)) {
      m.missionPick = (String) value;
    } else if (path.equals(DIFFICULTY)) {
      m.testDifficulty = (String) value;
    } else if (path.equals(FROM_CHECKPOINT)) {
      m.testFromCheckpoint();
    } else if (path.equals(ADD_GOAL)) {
      if (m.apply(new Edit.AddMissionEntry("goals"))) {
        m.missionPart = "goals." + mission.goals().size();
      }
    } else if (path.equals(ADD_EVENT)) {
      if (m.apply(new Edit.AddMissionEntry("events"))) {
        m.missionPart = "events." + mission.events().size();
      }
    } else if (path.equals(ADD_CONDITION)) {
      m.apply(new Edit.AddMissionEntry(part(m) + ".conditions"));
    } else if (path.equals(ADD_ACTION)) {
      m.apply(new Edit.AddMissionEntry(part(m) + ".actions"));
    } else if (path.startsWith(ADD)) {
      m.apply(new Edit.AddMissionEntry(path.substring(ADD.length())));
    } else if (path.startsWith(REMOVE)) {
      String entry = path.substring(REMOVE.length());
      if (m.apply(new Edit.RemoveMissionEntry(entry)) && entry.equals(part(m))) {
        m.missionPart = "";
      }
    } else if (path.equals(REMOVE_MISSION)) {
      m.apply(new Edit.SetMission(null));
    } else if (row.shown().kind() == EditorSession.Kind.CHOICES) {
      List<Object> held = new ArrayList<>();
      for (int i = 0; i < row.values().size(); i++) {
        boolean on = row.shown().chosen().get(i);
        if (i == index ? !on : on) {
          held.add(row.values().get(i));
        }
      }
      m.apply(new Edit.SetMissionField(path, held));
    } else {
      m.apply(new Edit.SetMissionField(path, value));
    }
  }

  // ---- The click on the level

  /** The fields of the part in hand that a click on the level fills in, by their paths. */
  private static List<String> targets(MissionDef mission, String part) {
    List<String> targets = new ArrayList<>();
    if (part.startsWith("goals.")) {
      targetsOf(mission.goals().get(index(part)), part, targets);
    } else if (part.startsWith("events.")) {
      MissionDef.Event event = mission.events().get(index(part));
      targetsOf(event.when(), part + ".when", targets);
      for (int c = 0; c < event.conditions().size(); c++) {
        targetsOf(event.conditions().get(c), part + ".conditions." + c, targets);
      }
      for (int a = 0; a < event.actions().size(); a++) {
        targetsOf(event.actions().get(a), part + ".actions." + a, targets);
      }
    }
    return targets;
  }

  private static void targetsOf(Record part, String path, List<String> targets) {
    Class<? extends Record> kind = part.getClass();
    String type = (String) read(part, "type");
    List<String> used = MissionFields.used(kind, type);
    for (String field : used) {
      MissionFields.Naming naming = MissionFields.naming(kind, type, field);
      if (naming != null && (naming.objects() || groups(naming))) {
        targets.add(path + "." + field);
      }
    }
    if (used.contains("x") && used.contains("y")) {
      targets.add(path + PLACE);
    }
  }

  private static boolean groups(MissionFields.Naming naming) {
    return naming.among().equals(List.of(MissionFields.Among.GROUPS));
  }

  /** The field a click fills in: the one chosen, or the first. */
  private static String target(EditorModel m, List<String> targets) {
    return targets.contains(m.missionPick) ? m.missionPick : targets.get(0);
  }

  /** A target's words: its row's label. */
  private static String targetWord(EditorModel m, MissionDef mission, String target) {
    Texts texts = m.texts;
    String partPath = target.substring(0, target.lastIndexOf('.'));
    String field = target.substring(target.lastIndexOf('.') + 1);
    Record part = (Record) get(mission, partPath);
    String heading = heading(texts, partPath);
    if (target.endsWith(PLACE)) {
      return heading + texts.get("editor.missionPlace");
    }
    return heading
        + label(texts, part.getClass().getSimpleName(), field, (String) read(part, "type"));
  }

  /** The heading of a part's rows, by its path. */
  private static String heading(Texts texts, String partPath) {
    String[] steps = partPath.split("\\.", -1);
    if (steps.length == 3 && steps[2].equals("when")) {
      return texts.get("editor.missionWhen");
    }
    if (steps.length == 4) {
      int number = Integer.parseInt(steps[3]) + 1;
      return steps[2].equals("conditions")
          ? texts.format("editor.missionIf", number)
          : texts.format("editor.missionDo", number);
    }
    return "";
  }

  /**
   * A click of the mission tool on the level (FX_R11.11): the object clicked is chosen for the
   * field in hand, or taken out of a list it is in; a computer ship's group for a field that names
   * a group; and the point clicked for a place.
   *
   * @param m the editor
   * @param hit the object clicked, or null
   * @param at the point of the level clicked, fastened to the grid when fastening is on
   */
  static void click(EditorModel m, ObjectId hit, Point at) {
    MissionDef mission = m.document.mission();
    Texts texts = m.texts;
    if (mission == null) {
      m.status = texts.get("editor.missionNeeded");
      return;
    }
    List<String> targets = targets(mission, part(m));
    if (targets.isEmpty()) {
      m.status = texts.get("editor.missionNoPick");
      return;
    }
    String target = target(m, targets);
    String word = targetWord(m, mission, target);
    String partPath = target.substring(0, target.lastIndexOf('.'));
    if (target.endsWith(PLACE)) {
      if (m.apply(
          List.of(
              new Edit.SetMissionField(partPath + ".x", at.x()),
              new Edit.SetMissionField(partPath + ".y", at.y())))) {
        m.status =
            texts.format(
                "editor.missionPicked",
                word,
                Texts.number(at.x(), 0) + ", " + Texts.number(at.y(), 0));
      }
      return;
    }
    if (hit == null) {
      m.status = texts.format("editor.missionPickNothing", word);
      return;
    }
    Record part = (Record) get(mission, partPath);
    Class<? extends Record> kind = part.getClass();
    String type = (String) read(part, "type");
    String field = target.substring(target.lastIndexOf('.') + 1);
    MissionFields.Naming naming = MissionFields.naming(kind, type, field);
    ListedObject listed = ObjectList.locate(m.document, hit);
    String name = listed.name();
    if (groups(naming)) {
      Record def = m.document.object(hit).def();
      name = def instanceof EnemyDef enemy && !enemy.group().isEmpty() ? enemy.group() : name;
    }
    if (name == null || !names(m, mission, naming).contains(name)) {
      m.status =
          texts.format(
              "editor.missionCannotPick", name == null ? m.kindWord(hit.kind()) : name, word);
      return;
    }
    Object value = read(part, field);
    if (value instanceof List<?> list) {
      List<Object> held = new ArrayList<>(list);
      boolean out = held.remove(name);
      if (!out) {
        held.add(name);
      }
      if (m.apply(new Edit.SetMissionField(target, held))) {
        m.status =
            out
                ? texts.format("editor.missionPickedOut", word, name)
                : texts.format("editor.missionPicked", word, name);
      }
    } else if (m.apply(new Edit.SetMissionField(target, name))) {
      m.status = texts.format("editor.missionPicked", word, name);
    }
  }

  /**
   * What the canvas rings for the mission tool: the names the field in hand holds, so that what is
   * chosen can be seen in the level.
   *
   * @param m the editor
   * @return the names; empty when the field in hand is a place or none
   */
  static List<String> ringed(EditorModel m) {
    MissionDef mission = m.document.mission();
    if (m.tool != EditorSession.Tool.MISSION || mission == null) {
      return List.of();
    }
    List<String> targets = targets(mission, part(m));
    if (targets.isEmpty() || target(m, targets).endsWith(PLACE)) {
      return List.of();
    }
    Object value = get(mission, target(m, targets));
    List<String> names = new ArrayList<>();
    if (value instanceof List<?> list) {
      list.forEach(name -> names.add((String) name));
    } else if (value instanceof String name && !name.isEmpty()) {
      names.add(name);
    }
    return names;
  }

  /**
   * The place the field in hand holds, for the canvas to mark, or null when it is no place.
   *
   * @param m the editor
   * @return the place
   */
  static Point place(EditorModel m) {
    MissionDef mission = m.document.mission();
    if (m.tool != EditorSession.Tool.MISSION || mission == null) {
      return null;
    }
    List<String> targets = targets(mission, part(m));
    if (targets.isEmpty() || !target(m, targets).endsWith(PLACE)) {
      return null;
    }
    String target = target(m, targets);
    Record part = (Record) get(mission, target.substring(0, target.lastIndexOf('.')));
    return new Point((double) read(part, "x"), (double) read(part, "y"));
  }

  // ---- Reading the mission

  /**
   * Every name the mission holds in a field that names objects of the level, each once.
   *
   * @param mission the mission
   * @return the names
   */
  static List<String> names(MissionDef mission) {
    List<Record> parts = new ArrayList<>(mission.goals());
    for (MissionDef.Event event : mission.events()) {
      parts.add(event.when());
      parts.addAll(event.conditions());
      parts.addAll(event.actions());
    }
    List<String> names = new ArrayList<>();
    for (Record part : parts) {
      Class<? extends Record> kind = part.getClass();
      String type = (String) read(part, "type");
      for (String field : MissionFields.used(kind, type)) {
        MissionFields.Naming naming = MissionFields.naming(kind, type, field);
        if (naming == null || !naming.objects()) {
          continue;
        }
        Object value = read(part, field);
        List<?> held = value instanceof List<?> list ? list : List.of(value);
        for (Object name : held) {
          if (!((String) name).isEmpty() && !names.contains((String) name)) {
            names.add((String) name);
          }
        }
      }
    }
    return names;
  }

  /** Where a message of the check says a problem of the mission is: a goal or an event. */
  private static final Pattern WHERE = Pattern.compile("^mission: (goals|events)\\[([^\\]]*)\\]");

  /**
   * The part of the mission a problem of the check is about.
   *
   * @param mission the mission, or null
   * @param message the problem's message
   * @return the part, as the mission tool names it: a goal, an event, or empty for the mission
   *     itself; null when the problem is not the mission's
   */
  static String partOf(MissionDef mission, String message) {
    if (mission == null || !message.startsWith("mission: ")) {
      return null;
    }
    Matcher where = WHERE.matcher(message);
    if (where.find()) {
      List<? extends Record> list =
          where.group(1).equals("goals") ? mission.goals() : mission.events();
      for (int i = 0; i < list.size(); i++) {
        if (read(list.get(i), "id").equals(where.group(2))) {
          return where.group(1) + "." + i;
        }
      }
    }
    return "";
  }

  private static int index(String part) {
    return Integer.parseInt(part.substring(part.indexOf('.') + 1));
  }

  /** The value at a path of the mission: fields of records and places in lists. */
  static Object get(Record root, String path) {
    Object at = root;
    for (String step : path.split("\\.", -1)) {
      at = at instanceof List<?> list ? list.get(Integer.parseInt(step)) : read((Record) at, step);
    }
    return at;
  }

  private static Object read(Record record, String name) {
    return PropertyRows.read(record, name);
  }
}
