package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.editorcore.api.Edit;
import net.force2dev.fysix2.editorcore.api.ObjectId;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.LevelDef;

/**
 * The group tool (FX_R11.22): the group in hand, composed by clicking the level's computer ships,
 * and its rows of the property panel: which group, its name, its ships by class and count, and the
 * waves that send it in. A group is the ships that carry its name, as the level format has it; a
 * new group has a name and no ships until one is put in it.
 */
final class GroupRows {

  /** The row that chooses the group in hand. */
  static final String GROUP = "group";

  /** The row of the group's name, which renames it. */
  static final String NAME = "groupName";

  /** The row of the group's ships. */
  static final String SHIPS = "groupShips";

  /** The row of the waves that send the group in. */
  static final String WAVES = "groupWaves";

  /** Stands for a new group among the choices of the group in hand. */
  private static final String NEW = "";

  private GroupRows() {}

  /**
   * The rows of the group in hand.
   *
   * @param m the editor
   * @return the rows
   */
  static List<PropertyRows.Row> of(EditorModel m) {
    LevelDef level = m.document.level();
    Texts texts = m.texts;
    List<PropertyRows.Row> rows = new ArrayList<>();
    List<String> words = new ArrayList<>(EditorModel.groups(level));
    if (!words.contains(m.group)) {
      words.add(m.group);
    }
    List<Object> values = new ArrayList<>(words);
    List<Boolean> chosen = new ArrayList<>();
    words.forEach(word -> chosen.add(word.equals(m.group)));
    words.add(texts.get("editor.groupNew"));
    values.add(NEW);
    chosen.add(false);
    rows.add(
        row(
            GROUP,
            texts.get("editor.groupChoose"),
            texts.get("editor.groupChooseHelp"),
            EditorSession.Kind.CHOICE,
            m.group,
            texts.format("editor.preset", texts.get("editor.groupNew")),
            words,
            chosen,
            values));
    rows.add(
        row(
            NAME,
            texts.get("editor.groupName"),
            texts.get("editor.groupNameHelp"),
            EditorSession.Kind.TEXT,
            m.group,
            texts.format("editor.preset", texts.get("editor.groupBase") + "-1"),
            List.of(),
            List.of(),
            List.of()));
    rows.add(
        row(
            SHIPS,
            texts.get("editor.groupShips"),
            texts.get("editor.groupShipsHelp"),
            EditorSession.Kind.INFO,
            ships(level, m.group, texts),
            texts.format("editor.preset", texts.get("editor.groupEmpty")),
            List.of(),
            List.of(),
            List.of()));
    String none = texts.format("editor.preset", texts.get("editor.none"));
    if (level.waves().isEmpty()) {
      rows.add(
          row(
              WAVES,
              texts.get("editor.groupWaves"),
              texts.get("editor.groupWavesHelp"),
              EditorSession.Kind.INFO,
              texts.get("editor.groupNoWaves"),
              none,
              List.of(),
              List.of(),
              List.of()));
    } else {
      List<String> numbers = new ArrayList<>();
      List<Object> waves = new ArrayList<>();
      List<Boolean> sends = new ArrayList<>();
      List<String> sending = new ArrayList<>();
      for (int w = 0; w < level.waves().size(); w++) {
        numbers.add(Integer.toString(w + 1));
        waves.add(w);
        boolean sent = level.waves().get(w).groups().contains(m.group);
        sends.add(sent);
        if (sent) {
          sending.add(Integer.toString(w + 1));
        }
      }
      rows.add(
          row(
              WAVES,
              texts.get("editor.groupWaves"),
              texts.get("editor.groupWavesHelp"),
              EditorSession.Kind.CHOICES,
              String.join(", ", sending),
              none,
              numbers,
              sends,
              waves));
    }
    return rows;
  }

  /** The ships of a group by class and count, such as "2 × enemy-drone, 1 × enemy-fighter". */
  private static String ships(LevelDef level, String group, Texts texts) {
    Map<String, Integer> classes = new LinkedHashMap<>();
    for (EnemyDef enemy : level.enemies()) {
      if (enemy.group().equals(group)) {
        classes.merge(enemy.ship(), 1, Integer::sum);
      }
    }
    if (classes.isEmpty()) {
      return texts.get("editor.groupEmpty");
    }
    List<String> parts = new ArrayList<>();
    classes.forEach((ship, count) -> parts.add(texts.format("editor.groupCount", count, ship)));
    return String.join(", ", parts);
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
      List<Object> values) {
    return new PropertyRows.Row(
        new EditorSession.PropertyRow(path, label, help, kind, value, "", preset, choices, chosen),
        values);
  }

  /**
   * A name typed in the group's panel: the group in hand is renamed, in its ships and the waves
   * that send it; a new group, which nothing names yet, only takes the name.
   *
   * @param m the editor
   * @param path the row
   * @param text what was typed
   */
  static void enter(EditorModel m, String path, String text) {
    if (!path.equals(NAME)) {
      throw new IllegalArgumentException("the row " + path + " is chosen, not typed");
    }
    String name = text.strip();
    if (name.isEmpty()) {
      m.status = m.texts.get("editor.groupNeedsName");
    } else if (EditorModel.groups(m.document.level()).contains(m.group)) {
      if (m.apply(new Edit.RenameGroup(m.group, name))) {
        m.group = name;
      }
    } else {
      m.group = name;
    }
  }

  /**
   * A choice in the group's panel: another group in hand, or a new one; or a wave that is to send
   * the group in, or no longer.
   *
   * @param m the editor
   * @param path the row
   * @param value what the choice stands for
   */
  static void choose(EditorModel m, String path, Object value) {
    if (path.equals(GROUP)) {
      m.group = NEW.equals(value) ? m.newGroup() : (String) value;
      m.status = "";
      return;
    }
    int wave = (Integer) value;
    List<String> sent = new ArrayList<>(m.document.level().waves().get(wave).groups());
    if (sent.contains(m.group)) {
      sent.removeIf(m.group::equals);
    } else {
      sent.add(m.group);
    }
    m.apply(new Edit.SetLevelField("waves." + wave + ".groups", sent));
  }

  /**
   * A click of the group tool on the canvas: a computer ship is put in the group in hand, or taken
   * out of it when it is in it already; another object, or none, is not a ship to put in a group.
   *
   * @param m the editor
   * @param hit the object clicked, or null
   */
  static void click(EditorModel m, ObjectId hit) {
    if (hit == null || !(m.document.object(hit).def() instanceof EnemyDef enemy)) {
      m.status = m.texts.get("editor.groupNeedsShip");
      return;
    }
    boolean in = enemy.group().equals(m.group);
    if (m.apply(new Edit.SetField(hit, "group", in ? "" : m.group))) {
      m.status =
          in
              ? m.texts.format("editor.groupLeft", enemy.id(), m.group)
              : m.texts.format("editor.groupJoined", enemy.id(), m.group);
    }
  }

  /**
   * Whether a computer ship of the level is in the group in hand, for the canvas.
   *
   * @param m the editor
   * @param enemy the ship
   * @return true when it carries the group's name
   */
  static boolean inHand(EditorModel m, EnemyDef enemy) {
    return m.tool == EditorSession.Tool.GROUP && enemy.group().equals(m.group);
  }
}
