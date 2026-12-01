package net.force2dev.fysix2.clientcore.internal;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.force2dev.fysix2.editorcore.api.Unit;

/**
 * The keys of the texts the editor shows for the fields of the level format: a label and a help
 * line per field, and a word per choice (FX_R11.06, FX_R16.09). Every key is written out whole, so
 * that the source shows each key the editor can ask for. A field of the schema without a key here
 * has no label, which the editor's tests find.
 */
final class EditorTexts {

  /** The label of each field, by record and field, such as {@code "LevelDef.name"}. */
  static final Map<String, String> LABELS;

  /** The help line of each field. */
  static final Map<String, String> HELP;

  /** The word for each choice of a field, by field, an equals sign and the choice. */
  static final Map<String, String> CHOICES;

  static {
    Map<String, String> labels = new LinkedHashMap<>();
    Map<String, String> help = new LinkedHashMap<>();
    field(labels, help, "LevelDef.name", "field.levelDef.name", "fieldHelp.levelDef.name");
    field(labels, help, "LevelDef.width", "field.levelDef.width", "fieldHelp.levelDef.width");
    field(labels, help, "LevelDef.height", "field.levelDef.height", "fieldHelp.levelDef.height");
    field(
        labels,
        help,
        "LevelDef.uniformGravity",
        "field.levelDef.uniformGravity",
        "fieldHelp.levelDef.uniformGravity");
    field(
        labels,
        help,
        "LevelDef.deadlyWalls",
        "field.levelDef.deadlyWalls",
        "fieldHelp.levelDef.deadlyWalls");
    field(
        labels,
        help,
        "LevelDef.description",
        "field.levelDef.description",
        "fieldHelp.levelDef.description");
    field(labels, help, "LevelDef.builder", "field.levelDef.builder", "fieldHelp.levelDef.builder");
    field(labels, help, "LevelDef.edge", "field.levelDef.edge", "fieldHelp.levelDef.edge");
    field(labels, help, "LevelDef.drag", "field.levelDef.drag", "fieldHelp.levelDef.drag");
    field(labels, help, "LevelDef.fuel", "field.levelDef.fuel", "fieldHelp.levelDef.fuel");
    field(labels, help, "LevelDef.modes", "field.levelDef.modes", "fieldHelp.levelDef.modes");
    field(
        labels,
        help,
        "LevelDef.gravityRole",
        "field.levelDef.gravityRole",
        "fieldHelp.levelDef.gravityRole");
    field(labels, help, "LevelDef.minView", "field.levelDef.minView", "fieldHelp.levelDef.minView");
    field(labels, help, "LevelDef.maxView", "field.levelDef.maxView", "fieldHelp.levelDef.maxView");
    LABELS = Collections.unmodifiableMap(labels);
    HELP = Collections.unmodifiableMap(help);

    Map<String, String> choices = new LinkedHashMap<>();
    choices.put("LevelDef.edge=wall", "choice.edge.wall");
    choices.put("LevelDef.edge=wrap", "choice.edge.wrap");
    choices.put("LevelDef.edge=soft", "choice.edge.soft");
    choices.put("LevelDef.fuel=unlimited", "choice.fuel.unlimited");
    choices.put("LevelDef.fuel=plenty", "choice.fuel.plenty");
    choices.put("LevelDef.fuel=scarce", "choice.fuel.scarce");
    choices.put("LevelDef.modes=duel", "choice.mode.duel");
    choices.put("LevelDef.modes=race", "choice.mode.race");
    choices.put("LevelDef.gravityRole=sling", "choice.role.sling");
    choices.put("LevelDef.gravityRole=shelter", "choice.role.shelter");
    choices.put("LevelDef.gravityRole=obstacle", "choice.role.obstacle");
    choices.put("LevelDef.gravityRole=resource", "choice.role.resource");
    choices.put("LevelDef.gravityRole=none", "choice.role.none");
    CHOICES = Collections.unmodifiableMap(choices);
  }

  private EditorTexts() {}

  private static void field(
      Map<String, String> labels,
      Map<String, String> help,
      String field,
      String labelKey,
      String helpKey) {
    labels.put(field, labelKey);
    help.put(field, helpKey);
  }

  /**
   * How a unit is written after a value.
   *
   * @param unit the unit
   * @return the unit's sign
   */
  static String unit(Unit unit) {
    return unit.symbol();
  }
}
