package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.EditorSession.Kind;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.editorcore.api.ShipDocument;
import net.force2dev.fysix2.editorcore.api.Unit;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;

/**
 * The ship tool (FX_R11.20, docs/adr/0118): the ship class's page in the property panel, where a
 * class is started from one of the game's player classes or opened from the player's own, named,
 * given the values it flies by, its outline moved corner by corner, a corner added after another or
 * removed, and saved among the player's own files; and the class drawn large on the canvas. The
 * class is a document of its own beside the level ({@link ShipDocument}); every change is a step of
 * it, undone and done again while the tool is in hand. What is wrong with the class is the format's
 * to say ({@link ShipDocument#problems()}).
 */
final class ShipTool {

  /** The row that starts the class from another, or opens one of the player's own. */
  private static final String FROM = "shipPage.from";

  /** The row that shows the class's file. */
  private static final String FILE = "shipPage.file";

  /** The button that saves the class. */
  private static final String SAVE = "shipPage.save";

  /** The button that starts a new class from the fighter. */
  private static final String NEW = "shipPage.new";

  /** The row of the class's name, by the format's name. */
  private static final String ID = "id";

  /** A corner's rows, by its place: where it is, and its buttons. */
  private static final String X = "x";

  private static final String Y = "y";
  private static final String ADD = "add";
  private static final String REMOVE = "remove";

  private static final Pattern CORNER =
      Pattern.compile("shape\\.(\\d+)\\.(" + X + "|" + Y + "|" + ADD + "|" + REMOVE + ")");

  /** The share of the canvas's smaller side that the reach of the class's corners spans. */
  private static final double REACH_SHARE = 0.8;

  /** The size of a corner's mark and the arms of the centre's cross, in reference pixels. */
  private static final double MARK = 4;

  private static final double CROSS = 10;

  /** How far past the reach the nose's arrow points, and its head, in reference pixels. */
  private static final double NOSE = 30;

  private static final double HEAD = 9;

  private final EditorModel m;

  /** The class in hand; null until the tool is first taken. */
  private ShipDocument document;

  /** What the class was started from or opened as, as the page names it. */
  private String from = "";

  /**
   * The same as the list of the page holds it: the place of a class of the game's, or the path of
   * one of the player's own; empty for none of them.
   */
  private Object fromChoice = "";

  ShipTool(EditorModel model) {
    this.m = model;
  }

  // ---- The files

  /** The player's own classes, as paths among the player's files. */
  private List<String> ownShips() {
    List<String> paths = new ArrayList<>();
    for (String name : m.home.list(GameFlow.OWN_SHIPS)) {
      if (name.endsWith(".json")) {
        paths.add(GameFlow.OWN_SHIPS + "/" + name);
      }
    }
    return paths;
  }

  /** The game's classes a player may fly, which a class can start from. */
  private List<ShipDef> shipped() {
    return m.data.classes.subList(0, GameData.CLASSES.size());
  }

  /** Takes the tool in hand: the first time, a class is started from the fighter. */
  void taken() {
    if (document == null) {
      start(m.data.fighter);
    }
  }

  /** Starts a new class from another, under the new class's name. */
  private void start(ShipDef ship) {
    document = ShipDocument.create(ship, m.texts.get("editor.shipNewId"));
    from = DuelSetup.className(ship.id(), m.texts);
    int shippedClass = shipped().indexOf(ship);
    fromChoice = shippedClass < 0 ? "" : shippedClass;
    m.shipChanged();
  }

  /** Opens one of the player's own classes; one that cannot be opened is named with why. */
  private void open(String path) {
    try {
      byte[] bytes = m.home.read(path);
      document = ShipDocument.open(bytes == null ? new byte[0] : bytes, path);
      from = path;
      fromChoice = path;
      m.shipChanged();
      m.status = m.texts.format("editor.opened", path);
    } catch (FormatException | IllegalArgumentException e) {
      m.status = m.failed("editor.shipCannotOpen", e);
    } catch (RuntimeException e) {
      m.logger.log(
          System.Logger.Level.WARNING,
          "a ship class could not be opened in the editor: " + path,
          e);
      m.status = m.texts.format("editor.shipCannotOpen", path + ": " + e.getMessage());
    }
  }

  /**
   * Saves the class among the player's own files, under the file its name makes, through the
   * format. A class the format refuses is not written, and the status says why; nor is one named as
   * a class of the game's, or one that one of the game's levels cannot be played with, neither of
   * which the game would offer, or one whose file another class has.
   */
  private void save() {
    List<String> problems = document.problems();
    if (!problems.isEmpty()) {
      m.status = m.texts.format("editor.shipCannotSave", String.join("; ", problems));
      return;
    }
    String id = document.ship().id();
    String file = EditorModel.ownFile(id);
    if (file == null) {
      m.status = m.texts.get("editor.shipBadName");
      return;
    }
    if (m.data.isGameClass(id)) {
      m.status = m.texts.format("editor.shipIdTaken", id);
      return;
    }
    String path = GameFlow.OWN_SHIPS + "/" + file + ".json";
    if (!path.equals(document.fileName()) && ownShips().contains(path)) {
      m.status = m.texts.format("editor.shipFileTaken", path);
      return;
    }
    try {
      // A class one of the game's levels cannot be played with is not offered: not saved either.
      m.data.checkOwnClassPlays(document.ship(), path);
      byte[] bytes = document.file(path);
      if (!m.home.write(path, bytes)) {
        m.status = m.texts.format("editor.shipCannotWrite", path);
        return;
      }
      document.saved(path);
      m.shipChanged();
      m.shipSaved();
      m.status = m.texts.format("editor.shipSaved", path);
    } catch (FormatException e) {
      m.status = m.failed("editor.shipCannotSave", e);
    }
  }

  /**
   * Whether the class has changes that are not saved.
   *
   * @return true when letting it go would lose something
   */
  boolean modified() {
    return document != null && document.modified();
  }

  // ---- Undo and the check

  boolean canUndo() {
    return document != null && document.canUndo();
  }

  boolean canRedo() {
    return document != null && document.canRedo();
  }

  /** Undoes the class's latest change; with none, the status says so. */
  void undo() {
    if (canUndo()) {
      document.undo();
      m.shipChanged();
    } else {
      m.status = m.texts.get("editor.nothingToUndo");
    }
  }

  /** Does the class's latest undone change again; with none, the status says so. */
  void redo() {
    if (canRedo()) {
      document.redo();
      m.shipChanged();
    } else {
      m.status = m.texts.get("editor.nothingToRedo");
    }
  }

  /**
   * What the format refuses in the class in hand, in its own words.
   *
   * @return the problems; none without a class
   */
  List<String> problems() {
    return document == null ? List.of() : document.problems();
  }

  /**
   * The class in hand, as a test play flies it.
   *
   * @return the class
   */
  ShipDef ship() {
    taken();
    return document.ship();
  }

  // ---- The page

  /** Tells whether a class is in hand. */
  boolean inHand() {
    return document != null;
  }

  /** The class's file, or that it has none yet. */
  private String fileWord() {
    return document.fileName() == null ? m.texts.get("editor.shipNotSaved") : document.fileName();
  }

  /** The window's title while the class is what is being built. */
  String windowTitle() {
    return m.texts.format(
        document.modified() ? "editor.titleShipModified" : "editor.titleShip",
        document.ship().id(),
        fileWord());
  }

  /**
   * The heading of the class's page.
   *
   * @return the class's name
   */
  String title() {
    taken();
    return m.texts.format("editor.shipTitle", document.ship().id());
  }

  /**
   * The rows of the class's page.
   *
   * @return the rows
   */
  List<PropertyRows.Row> rows() {
    taken();
    Texts texts = m.texts;
    ShipDef ship = document.ship();
    List<PropertyRows.Row> rows = new ArrayList<>();
    String file = fileWord();
    rows.add(
        row(
            FILE,
            texts.get("editor.shipFile"),
            texts.get("editor.shipFileHelp"),
            Kind.INFO,
            document.modified() ? texts.format("editor.shipModified", file) : file,
            "",
            List.of(),
            List.of()));
    // A class starts from one of the game's, or opens one of the player's own.
    List<String> words = new ArrayList<>(List.of(texts.get("editor.shipFromNone")));
    List<Object> values = new ArrayList<>(List.of(""));
    for (int c = 0; c < shipped().size(); c++) {
      words.add(DuelSetup.className(shipped().get(c).id(), texts));
      values.add(c);
    }
    for (String path : ownShips()) {
      words.add(texts.format("editor.shipFromOwn", path));
      values.add(path);
    }
    // The list shows what the class was started from or opened as.
    List<Boolean> chosen = new ArrayList<>();
    values.forEach(value -> chosen.add(false));
    chosen.set(Math.max(0, values.indexOf(fromChoice)), true);
    rows.add(
        row(
            FROM,
            texts.get("editor.shipFrom"),
            texts.get("editor.shipFromHelp"),
            Kind.CHOICE,
            from,
            "",
            words,
            chosen,
            values));
    rows.add(
        row(
            ID,
            texts.get("editor.shipId"),
            texts.get("editor.shipIdHelp"),
            Kind.TEXT,
            ship.id(),
            "",
            List.of(),
            List.of()));
    for (String field : ShipDocument.VALUES) {
      rows.add(
          row(
              field,
              texts.get(label(field)),
              texts.get(help(field)),
              Kind.NUMBER,
              PropertyRows.format(value(ship, field)),
              unit(field),
              List.of(),
              List.of()));
    }
    for (int c = 0; c < ship.shape().size(); c++) {
      cornerRows(ship.shape().get(c), c, rows);
    }
    rows.add(MissionRows.button(SAVE, texts, "editor.shipSave", "editor.shipSaveHelp", ""));
    rows.add(MissionRows.button(NEW, texts, "editor.shipNew", "editor.shipNewHelp", ""));
    return rows;
  }

  /** The rows of one corner: where it is, and its buttons. */
  private void cornerRows(Point corner, int at, List<PropertyRows.Row> rows) {
    Texts texts = m.texts;
    String heading = texts.format("editor.shipCorner", at + 1);
    String path = "shape." + at + ".";
    String e = EditorTexts.unit(Unit.E, texts);
    rows.add(
        row(
            path + X,
            heading + texts.get("editor.shipCornerX"),
            texts.get("editor.shipCornerXHelp"),
            Kind.NUMBER,
            PropertyRows.format(corner.x()),
            e,
            List.of(),
            List.of()));
    rows.add(
        row(
            path + Y,
            heading + texts.get("editor.shipCornerY"),
            texts.get("editor.shipCornerYHelp"),
            Kind.NUMBER,
            PropertyRows.format(corner.y()),
            e,
            List.of(),
            List.of()));
    rows.add(
        MissionRows.button(
            path + ADD, texts, "editor.shipAddCorner", "editor.shipAddCornerHelp", heading));
    rows.add(
        MissionRows.button(
            path + REMOVE,
            texts,
            "editor.shipRemoveCorner",
            "editor.shipRemoveCornerHelp",
            heading));
  }

  /** A row of the page; a choice's values are what each choice does. */
  private PropertyRows.Row row(
      String path,
      String label,
      String help,
      Kind kind,
      String value,
      String unit,
      List<String> choices,
      List<Boolean> chosen,
      List<Object> values) {
    return new PropertyRows.Row(
        new EditorSession.PropertyRow(
            path, label, help, kind, value, unit, MissionRows.none(m.texts), choices, chosen),
        values);
  }

  private PropertyRows.Row row(
      String path,
      String label,
      String help,
      Kind kind,
      String value,
      String unit,
      List<String> choices,
      List<Boolean> chosen) {
    return row(path, label, help, kind, value, unit, choices, chosen, List.of());
  }

  /** A value of the class by the format's name. */
  private static double value(ShipDef ship, String field) {
    return (double) PropertyRows.read(ship, field);
  }

  /** The label of a value's row. */
  private static String label(String field) {
    return switch (field) {
      case "radius" -> "editor.shipRadius";
      case "mass" -> "editor.shipMass";
      case "engineForce" -> "editor.shipEngineForce";
      case "turnRate" -> "editor.shipTurnRate";
      case "hull" -> "editor.shipHull";
      case "shield" -> "editor.shipShield";
      case "shieldDelay" -> "editor.shipShieldDelay";
      case "shieldRate" -> "editor.shipShieldRate";
      case "energy" -> "editor.shipEnergy";
      case "energyRate" -> "editor.shipEnergyRate";
      case "fuel" -> "editor.shipFuel";
      case "fuelMass" -> "editor.shipFuelMass";
      default -> throw new IllegalArgumentException("a class has no value " + field);
    };
  }

  /** What a value's row does. */
  private static String help(String field) {
    return switch (field) {
      case "radius" -> "editor.shipRadiusHelp";
      case "mass" -> "editor.shipMassHelp";
      case "engineForce" -> "editor.shipEngineForceHelp";
      case "turnRate" -> "editor.shipTurnRateHelp";
      case "hull" -> "editor.shipHullHelp";
      case "shield" -> "editor.shipShieldHelp";
      case "shieldDelay" -> "editor.shipShieldDelayHelp";
      case "shieldRate" -> "editor.shipShieldRateHelp";
      case "energy" -> "editor.shipEnergyHelp";
      case "energyRate" -> "editor.shipEnergyRateHelp";
      case "fuel" -> "editor.shipFuelHelp";
      case "fuelMass" -> "editor.shipFuelMassHelp";
      default -> throw new IllegalArgumentException("a class has no value " + field);
    };
  }

  /** The unit after a value, as the level's rows write theirs. */
  private String unit(String field) {
    Texts texts = m.texts;
    return switch (field) {
      case "radius" -> EditorTexts.unit(Unit.E, texts);
      case "mass", "fuelMass" -> EditorTexts.unit(Unit.MASS, texts);
      // A force divided by a mass is an acceleration in e/s² (ShipDef).
      case "engineForce" -> texts.get("unit.force");
      case "turnRate" -> EditorTexts.unit(Unit.DEGREES_PER_SECOND, texts);
      case "hull", "shield", "energy" -> EditorTexts.unit(Unit.POINTS, texts);
      case "shieldDelay" -> EditorTexts.unit(Unit.SECONDS, texts);
      case "shieldRate", "energyRate" -> EditorTexts.unit(Unit.POINTS_PER_SECOND, texts);
      default -> "";
    };
  }

  // ---- What the rows do

  /**
   * A text typed in a row of the page: the class's name, a value or a corner's place.
   *
   * @param row the row
   * @param text what was typed
   */
  void enter(PropertyRows.Row row, String text) {
    String path = row.shown().path();
    if (path.equals(ID)) {
      change(() -> document.setId(text.strip()));
      return;
    }
    Double number = PropertyRows.parse(text);
    if (row.shown().kind() != Kind.NUMBER) {
      throw new IllegalArgumentException("the row " + path + " is chosen, not typed");
    }
    if (number == null) {
      m.status = m.texts.format("editor.notANumber", row.shown().label(), text);
      return;
    }
    if (ShipDocument.VALUES.contains(path)) {
      change(() -> document.setValue(path, number));
      return;
    }
    Matcher corner = CORNER.matcher(path);
    if (!corner.matches()) {
      throw new IllegalArgumentException("the page has no row " + path);
    }
    int at = Integer.parseInt(corner.group(1));
    Point was = document.ship().shape().get(at);
    change(
        () ->
            document.moveCorner(
                at,
                corner.group(2).equals(X) ? number : was.x(),
                corner.group(2).equals(Y) ? number : was.y()));
  }

  /**
   * A choice in a row of the page: a button pressed, or the class to start from chosen.
   *
   * @param row the row
   * @param index the choice
   */
  void choose(PropertyRows.Row row, int index) {
    String path = row.shown().path();
    if (path.equals(SAVE)) {
      save();
      return;
    }
    if (path.equals(NEW)) {
      if (m.mayDiscard(false, false, true)) {
        start(m.data.fighter);
      }
      return;
    }
    if (path.equals(FROM)) {
      Object value = row.values().get(index);
      if (value instanceof Integer shippedClass) {
        if (m.mayDiscard(false, false, true)) {
          start(shipped().get(shippedClass));
        }
      } else if (!((String) value).isEmpty() && m.mayDiscard(false, false, true)) {
        open((String) value);
      }
      return;
    }
    Matcher corner = CORNER.matcher(path);
    if (!corner.matches()) {
      throw new IllegalArgumentException("the row " + path + " is not chosen");
    }
    int at = Integer.parseInt(corner.group(1));
    switch (corner.group(2)) {
      case ADD -> change(() -> document.addCorner(at));
      case REMOVE -> change(() -> document.removeCorner(at));
      default -> throw new IllegalArgumentException("the row " + path + " is typed, not chosen");
    }
  }

  /** Makes a change of the class; one the document refuses is told in the status line. */
  private void change(Runnable change) {
    try {
      change.run();
      m.shipChanged();
    } catch (IllegalArgumentException e) {
      m.status = m.failed("editor.refused", e);
    }
  }

  // ---- The picture

  /**
   * The class drawn large in the middle of the canvas (FX_R11.20): its outline with each corner
   * marked, the first in yellow and any beyond the reach in red; the circle it collides with; the
   * circle of the reach its corners may have; a cross at its centre of mass; and an arrow along its
   * nose.
   *
   * @param width the canvas's width in pixels
   * @param height its height
   * @return what to draw
   */
  DrawList draw(int width, int height) {
    DrawList out = new DrawList();
    ShipDef ship = document.ship();
    double reach = ShipDef.MOST_REACH * ship.radius();
    double far = reach;
    for (Point p : ship.shape()) {
      far = Math.max(far, Math.hypot(p.x(), p.y()));
    }
    double scale = Camera.screenScale(height);
    double perE = far > 0 ? REACH_SHARE * Math.min(width, height) / 2 / far : 1;
    float cx = width / 2f;
    float cy = height / 2f;
    out.add(new DrawList.Disc(cx, cy, (float) (reach * perE), false, Palette.YELLOW, 0.45f));
    out.add(new DrawList.Disc(cx, cy, (float) (ship.radius() * perE), false, Palette.WHITE, 0.6f));
    float arm = (float) (CROSS * scale);
    out.add(
        new DrawList.Polyline(new float[] {cx - arm, cy, cx + arm, cy}, false, Palette.WHITE, 1f));
    out.add(
        new DrawList.Polyline(new float[] {cx, cy - arm, cx, cy + arm}, false, Palette.WHITE, 1f));
    // The nose: along +x, past the reach.
    float tip = (float) (cx + reach * perE + NOSE * scale);
    float head = (float) (HEAD * scale);
    out.add(new DrawList.Polyline(new float[] {cx, cy, tip, cy}, false, Palette.WHITE, 0.7f));
    out.add(
        new DrawList.Polyline(
            new float[] {tip - head, cy + head, tip, cy, tip - head, cy - head},
            false,
            Palette.WHITE,
            0.7f));
    float[] xy = new float[ship.shape().size() * 2];
    for (int c = 0; c < ship.shape().size(); c++) {
      xy[c * 2] = (float) (cx + ship.shape().get(c).x() * perE);
      xy[c * 2 + 1] = (float) (cy + ship.shape().get(c).y() * perE);
    }
    out.add(new DrawList.Polyline(xy, true, Palette.MINT, 1f));
    float mark = (float) (MARK * scale);
    for (int c = 0; c < ship.shape().size(); c++) {
      Point p = ship.shape().get(c);
      Palette colour =
          Math.hypot(p.x(), p.y()) > reach ? Palette.RED : c == 0 ? Palette.YELLOW : Palette.MINT;
      out.add(new DrawList.Disc(xy[c * 2], xy[c * 2 + 1], mark, true, colour, 1f));
    }
    return out;
  }
}
