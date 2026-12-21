package net.force2dev.fysix2.editorcore.api;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import net.force2dev.fysix2.editorcore.internal.RecordFields;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;

/**
 * A ship class being built in the ship editor (FX_R11.20, docs/adr/0118): its name, its outline
 * corner by corner, and the values it flies by. Every change is a step that can be undone and done
 * again, as many as a level's ({@link #UNDO_STEPS}); a change that leaves the class as it was is no
 * step, and one that is refused changes nothing. The document reads and writes the class's file as
 * bytes, through the format, which judges the outline ({@link #problems}); where the file lies is
 * the program's business.
 *
 * <p>A class is made from another, whose weapons, equipment and magazines it keeps. A mother ship
 * is no class to build so: it is drawn and flown by its parts.
 *
 * <p>A document is used from one thread.
 */
public final class ShipDocument {

  /** How many changes can be undone: as many as of a level. */
  public static final int UNDO_STEPS = LevelDocument.UNDO_STEPS;

  /** The values of a class the editor sets, by the format's names, in the order shown. */
  public static final List<String> VALUES =
      List.of(
          "radius",
          "mass",
          "engineForce",
          "turnRate",
          "hull",
          "shield",
          "shieldDelay",
          "shieldRate",
          "energy",
          "energyRate",
          "fuel",
          "fuelMass");

  /** The fewest corners an outline has: the format's least. */
  public static final int FEWEST_CORNERS = 3;

  private final Deque<ShipDef> undo = new ArrayDeque<>();
  private final Deque<ShipDef> redo = new ArrayDeque<>();
  private ShipDef state;
  private ShipDef saved;
  private String fileName;

  private ShipDocument(ShipDef ship, String fileName) {
    this.state = ship;
    this.saved = ship;
    this.fileName = fileName;
  }

  /**
   * A new class, not yet saved, made from another: its outline and its values, under a name of its
   * own, in the current version of the format.
   *
   * @param from the class it starts as
   * @param id the name it starts with
   * @return the document
   * @throws IllegalArgumentException when the class is a mother ship, or the name is null
   */
  public static ShipDocument create(ShipDef from, String id) {
    if (from.mother() != null) {
      throw new IllegalArgumentException(
          "'" + from.id() + "' is a mother ship: it is drawn and flown by its parts");
    }
    if (id == null) {
      throw new IllegalArgumentException("a class needs a name");
    }
    ShipDef made =
        RecordFields.with(RecordFields.with(from, "formatVersion", FormatVersion.SHIP), "id", id);
    return new ShipDocument(made, null);
  }

  /**
   * Opens a class's file, read by the format's reader.
   *
   * @param file the bytes of the file
   * @param fileName the file's name, used in error messages
   * @return the document
   * @throws FormatException naming the file and the field when the file cannot be read
   * @throws IllegalArgumentException when the class is a mother ship
   */
  public static ShipDocument open(byte[] file, String fileName) {
    ShipDef ship = Formats.readShip(new ByteArrayInputStream(file), fileName);
    if (ship.mother() != null) {
      throw new IllegalArgumentException(
          fileName + ": '" + ship.id() + "' is a mother ship: it is drawn and flown by its parts");
    }
    return new ShipDocument(ship, fileName);
  }

  /**
   * The class as it is now.
   *
   * @return the class, which may be one the format refuses
   */
  public ShipDef ship() {
    return state;
  }

  /**
   * Names the class: the name the game offers it by, and its file's.
   *
   * @param id the name; an empty one is for the check to list
   * @throws IllegalArgumentException when it is null
   */
  public void setId(String id) {
    if (id == null) {
      throw new IllegalArgumentException("a class needs a name");
    }
    step(RecordFields.with(state, "id", id));
  }

  /**
   * Sets one of the class's values ({@link #VALUES}). One the format refuses, such as a mass of 0,
   * is for the check to list.
   *
   * @param field the value's name, as the format names it
   * @param value the value
   * @throws IllegalArgumentException when the class has no such value, or it is not a number
   */
  public void setValue(String field, double value) {
    if (!VALUES.contains(field)) {
      throw new IllegalArgumentException("a class has no value '" + field + "'; it has " + VALUES);
    }
    if (!Double.isFinite(value)) {
      throw new IllegalArgumentException(field + ": " + value + " is no number");
    }
    step(RecordFields.with(state, field, value));
  }

  /**
   * Moves a corner of the outline, in e from the centre of mass, the nose along x.
   *
   * @param corner the corner's place, from 0
   * @param x where it goes along the nose
   * @param y where it goes across it, to the left
   * @throws IllegalArgumentException when there is no such corner, or a place is not a number
   */
  public void moveCorner(int corner, double x, double y) {
    corner(corner);
    if (!Double.isFinite(x) || !Double.isFinite(y)) {
      throw new IllegalArgumentException("shape[" + corner + "]: a corner must be a number");
    }
    List<Point> shape = new ArrayList<>(state.shape());
    shape.set(corner, new Point(x, y));
    step(RecordFields.with(state, "shape", List.copyOf(shape)));
  }

  /**
   * Adds a corner halfway along the side from a corner to the next, which the builder then moves.
   *
   * @param corner the corner the side starts at, from 0
   * @throws IllegalArgumentException when there is no such corner
   */
  public void addCorner(int corner) {
    corner(corner);
    List<Point> shape = new ArrayList<>(state.shape());
    Point a = shape.get(corner);
    Point b = shape.get((corner + 1) % shape.size());
    shape.add(corner + 1, new Point((a.x() + b.x()) / 2, (a.y() + b.y()) / 2));
    step(RecordFields.with(state, "shape", List.copyOf(shape)));
  }

  /**
   * Removes a corner of the outline.
   *
   * @param corner the corner's place, from 0
   * @throws IllegalArgumentException when there is no such corner, or the outline has no more than
   *     {@link #FEWEST_CORNERS}; the class is then unchanged
   */
  public void removeCorner(int corner) {
    corner(corner);
    if (state.shape().size() <= FEWEST_CORNERS) {
      throw new IllegalArgumentException(
          "shape: an outline keeps at least " + FEWEST_CORNERS + " corners");
    }
    List<Point> shape = new ArrayList<>(state.shape());
    shape.remove(corner);
    step(RecordFields.with(state, "shape", List.copyOf(shape)));
  }

  private void corner(int corner) {
    if (corner < 0 || corner >= state.shape().size()) {
      throw new IllegalArgumentException(
          "shape: no corner " + corner + " of " + state.shape().size());
    }
  }

  /** Makes a change a step to undo; a change that leaves the class as it was makes none. */
  private void step(ShipDef next) {
    if (next.equals(state)) {
      return;
    }
    undo.push(state);
    if (undo.size() > UNDO_STEPS) {
      undo.removeLast();
    }
    redo.clear();
    state = next;
  }

  /**
   * Whether there is a change to undo.
   *
   * @return true when {@link #undo()} would change something
   */
  public boolean canUndo() {
    return !undo.isEmpty();
  }

  /**
   * Whether there is an undone change to do again.
   *
   * @return true when {@link #redo()} would change something
   */
  public boolean canRedo() {
    return !redo.isEmpty();
  }

  /**
   * Undoes the latest change that is not undone.
   *
   * @throws IllegalStateException when there is none
   */
  public void undo() {
    if (undo.isEmpty()) {
      throw new IllegalStateException("nothing to undo");
    }
    redo.push(state);
    state = undo.pop();
  }

  /**
   * Does the latest undone change again.
   *
   * @throws IllegalStateException when there is none, or a change has been made since the undo
   */
  public void redo() {
    if (redo.isEmpty()) {
      throw new IllegalStateException("nothing to do again");
    }
    undo.push(state);
    state = redo.pop();
  }

  /**
   * The first thing the format refuses in the class as it is now, its outline or a value, by name:
   * the format stops at the first fault, so the list holds at most one.
   *
   * @return the format's words, or an empty list when the class can be saved
   */
  public List<String> problems() {
    try {
      Formats.writeShip(state, new ByteArrayOutputStream());
      return List.of();
    } catch (FormatException e) {
      return failed(e);
    }
  }

  /** What the format refused, in its words, without the name of the file it gave the class. */
  private List<String> failed(FormatException e) {
    // The writer names the class's file by its name; the problem is what follows.
    String prefix = state.id() + ".json: ";
    String message = e.getMessage();
    return List.of(message.startsWith(prefix) ? message.substring(prefix.length()) : message);
  }

  /**
   * The name of the file the class was opened from or last saved as.
   *
   * @return the name, or null for a new class not yet saved
   */
  public String fileName() {
    return fileName;
  }

  /**
   * Whether the class differs from what was made, opened or last saved.
   *
   * @return true when there is something to save
   */
  public boolean modified() {
    return !state.equals(saved);
  }

  /**
   * The class as a file, the first half of saving it: written by the format's writer, after the
   * format's check, so that the file reads back equal. The program writes the bytes and calls
   * {@link #saved} once they are written.
   *
   * @param name the file's name, for the error message
   * @return the bytes of the file
   * @throws FormatException naming the field when the format refuses the class
   */
  public byte[] file(String name) {
    List<String> problems = problems();
    if (!problems.isEmpty()) {
      throw new FormatException(name, problems.get(0));
    }
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeShip(state, out);
    return out.toByteArray();
  }

  /**
   * Marks the class as it is now saved under a name, which it keeps: the second half of saving it,
   * once the bytes from {@link #file} are written.
   *
   * @param name the file's name
   */
  public void saved(String name) {
    fileName = name;
    saved = state;
  }
}
