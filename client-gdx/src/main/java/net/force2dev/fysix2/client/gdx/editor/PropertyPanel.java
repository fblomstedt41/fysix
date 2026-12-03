package net.force2dev.fysix2.client.gdx.editor;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.FocusListener;
import com.badlogic.gdx.scenes.scene2d.utils.Layout;
import com.badlogic.gdx.utils.Align;
import com.kotcrab.vis.ui.widget.Tooltip;
import com.kotcrab.vis.ui.widget.VisCheckBox;
import com.kotcrab.vis.ui.widget.VisLabel;
import com.kotcrab.vis.ui.widget.VisScrollPane;
import com.kotcrab.vis.ui.widget.VisSelectBox;
import com.kotcrab.vis.ui.widget.VisTable;
import com.kotcrab.vis.ui.widget.VisTextButton;
import com.kotcrab.vis.ui.widget.VisTextField;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.EditorSession;

/**
 * The property panel (FX_R11.06): VisUI widgets over the editor's rows. A row is a label with its
 * help as a tooltip, a field to type in, a box to tick, a list to choose from or a button, and the
 * unit. What the rows are, what they hold and what a change does are the editor's; this only shows
 * them and passes every change back, so that every change goes through the level document and can
 * be undone.
 *
 * <p>No row is wider than the panel, whatever it holds (docs/adr/0074, addendum 2026-12-03): the
 * boxes of a row of choices that do not fit beside its label stand under it, on as many lines as
 * the panel's width needs; a text that is only shown is broken onto lines; a list to choose from is
 * no wider than its place, and shows its chosen word cut; and a box whose own word is wider than
 * the panel shows it cut.
 */
final class PropertyPanel extends VisTable {

  private final EditorSession editor;
  private final VisLabel heading = new VisLabel();
  private final VisTable rows = new VisTable();

  /** What the rows are now: their paths, kinds and choices. Others rebuild the panel. */
  private List<String> shape = List.of();

  /** The width the rows were last laid out for; another rebuilds the panel. */
  private float laidWidth;

  /** How far the lines of boxes under a row's label stand in, in pixels. */
  private static final float INDENT = 12;

  /** The room between a row's label and its widgets, between widgets, and before the unit. */
  private static final float LABEL_GAP = 8;

  private static final float WIDGET_GAP = 4;

  /** The widgets of each row, by path. */
  private final Map<String, List<Actor>> fields = new LinkedHashMap<>();

  /** Set while the widgets are given the editor's values, which must not be sent back. */
  private boolean updating;

  /**
   * Makes the panel.
   *
   * @param editor the editor it shows the properties of
   */
  PropertyPanel(EditorSession editor) {
    this.editor = editor;
    top().left();
    add(heading).left().padBottom(6).row();
    rows.top().left();
    VisScrollPane scroll = new VisScrollPane(rows);
    scroll.setFadeScrollBars(false);
    scroll.setScrollingDisabled(true, false);
    add(scroll).grow();
  }

  /** Shows the editor's rows as they are now; call each frame. */
  void refresh() {
    heading.setText(EditorSkin.printable(editor.propertiesTitle()));
    List<EditorSession.PropertyRow> now = editor.properties();
    List<String> nowShape = new ArrayList<>();
    for (EditorSession.PropertyRow row : now) {
      nowShape.add(row.path() + "|" + row.kind() + "|" + row.choices());
    }
    // The panel's width is known once it has been laid out; the first frame is laid out without.
    float width = rows.getWidth();
    if (!nowShape.equals(shape) || width != laidWidth) {
      rebuild(now, width);
      shape = nowShape;
      laidWidth = width;
    }
    update(now);
  }

  /**
   * The widgets of the rows that pass the panel's right edge, for the tests that measure the window
   * as it is laid out: a row wider than the panel is cut there, since the panel does not scroll
   * sideways.
   *
   * @return a line for each such widget, with its row's key; empty when every row fits
   */
  List<String> cut() {
    List<String> cut = new ArrayList<>();
    for (Map.Entry<String, List<Actor>> row : fields.entrySet()) {
      for (Actor widget : row.getValue()) {
        float right = widget.localToAscendantCoordinates(rows, new Vector2(widget.getWidth(), 0)).x;
        if (right > rows.getWidth() + 0.5f) {
          cut.add(row.getKey() + ": a widget ends " + right + " of " + rows.getWidth());
        }
      }
    }
    for (Actor label : labels) {
      float right = label.localToAscendantCoordinates(rows, new Vector2(label.getWidth(), 0)).x;
      if (right > rows.getWidth() + 0.5f) {
        cut.add("a label or unit ends " + right + " of " + rows.getWidth() + ": " + label);
      }
    }
    return cut;
  }

  /** The labels and units of the rows, which {@link #cut} measures beside the rows' widgets. */
  private final List<Actor> labels = new ArrayList<>();

  private void rebuild(List<EditorSession.PropertyRow> now, float width) {
    rows.clearChildren();
    fields.clear();
    labels.clear();
    // The widest label and unit make their columns; what is left is the widgets' room.
    float labelColumn = 0;
    float unitColumn = 0;
    for (EditorSession.PropertyRow row : now) {
      if (row.kind() != EditorSession.Kind.BUTTON) {
        labelColumn =
            Math.max(labelColumn, new VisLabel(EditorSkin.printable(row.label())).getPrefWidth());
        unitColumn =
            Math.max(unitColumn, new VisLabel(EditorSkin.printable(row.unit())).getPrefWidth());
      }
    }
    float beside = width - labelColumn - LABEL_GAP - unitColumn - WIDGET_GAP;
    for (EditorSession.PropertyRow row : now) {
      if (row.kind() == EditorSession.Kind.BUTTON) {
        // A button row is its button, which says what it does in the row's label.
        VisTextButton button = new VisTextButton(EditorSkin.printable(row.label()));
        button.addListener(changed(() -> editor.choose(row.path(), 0)));
        new Tooltip.Builder(EditorSkin.printable(row.help())).target(button).build();
        rows.add(button).left().colspan(3).padTop(2);
        rows.row().padTop(2);
        fields.put(row.path(), List.of(button));
        continue;
      }
      VisLabel label = new VisLabel(EditorSkin.printable(row.label()));
      new Tooltip.Builder(EditorSkin.printable(row.help() + "\n" + row.preset()))
          .target(label)
          .build();
      labels.add(label);
      List<Actor> widgets = widgets(row);
      fields.put(row.path(), widgets);
      if (row.kind() == EditorSession.Kind.CHOICES && width > 0 && wide(widgets) > beside) {
        // More boxes than fit beside the label: under it, on lines no wider than the panel.
        rows.add(label).left().colspan(3);
        rows.row().padTop(2);
        rows.add(lines(widgets, width - INDENT)).left().colspan(3).padLeft(INDENT);
        rows.row().padTop(2);
        continue;
      }
      rows.add(label).left().padRight(LABEL_GAP);
      VisTable cell = new VisTable();
      cell.left();
      for (Actor widget : widgets) {
        switch (row.kind()) {
          // A text shown is broken onto lines in its place, and a list shrinks to it.
          case INFO -> cell.add(widget).left().growX().padRight(WIDGET_GAP);
          case CHOICE -> cell.add(widget).left().minWidth(0).padRight(WIDGET_GAP);
          default -> cell.add(widget).left().padRight(WIDGET_GAP);
        }
      }
      rows.add(cell).left().growX();
      VisLabel unit = new VisLabel(EditorSkin.printable(row.unit()));
      labels.add(unit);
      rows.add(unit).left().padLeft(WIDGET_GAP);
      rows.row().padTop(2);
    }
  }

  /** How wide a row's widgets are side by side, with the room between them. */
  private static float wide(List<Actor> widgets) {
    float wide = 0;
    for (Actor widget : widgets) {
      wide += ((Layout) widget).getPrefWidth() + WIDGET_GAP;
    }
    return wide;
  }

  /**
   * Boxes on as many lines as a width needs, each line a table of its own so that the boxes of one
   * line widen nothing in another. A box wider than the whole width has its word cut.
   */
  private static VisTable lines(List<Actor> boxes, float width) {
    VisTable lines = new VisTable();
    lines.left();
    VisTable line = new VisTable();
    float used = 0;
    for (Actor box : boxes) {
      float wide = ((Layout) box).getPrefWidth() + WIDGET_GAP;
      if (used > 0 && used + wide > width) {
        lines.add(line).left().row();
        line = new VisTable();
        used = 0;
      }
      if (wide > width) {
        // The box itself and the room round it keep their size; the word gets what is left.
        VisCheckBox cut = (VisCheckBox) box;
        float boxOnly = cut.getPrefWidth() - cut.getLabel().getPrefWidth();
        cut.getLabel().setEllipsis(true);
        cut.getLabelCell().width(width - WIDGET_GAP - boxOnly);
        line.add(box).left().width(width - WIDGET_GAP).padRight(WIDGET_GAP);
      } else {
        line.add(box).left().padRight(WIDGET_GAP);
      }
      used += wide;
    }
    lines.add(line).left();
    return lines;
  }

  private List<Actor> widgets(EditorSession.PropertyRow row) {
    String path = row.path();
    return switch (row.kind()) {
      case NUMBER, TEXT -> {
        VisTextField field = new VisTextField(row.value());
        field.setTextFieldListener(
            (typed, c) -> {
              if (c == '\r' || c == '\n') {
                editor.enter(path, typed.getText());
              }
            });
        field.addListener(
            new FocusListener() {
              @Override
              public void keyboardFocusChanged(FocusEvent event, Actor actor, boolean focused) {
                if (!focused && !updating && !field.getText().equals(value(path))) {
                  editor.enter(path, field.getText());
                }
              }
            });
        yield List.of(field);
      }
      case FLAG -> {
        VisCheckBox box = new VisCheckBox("");
        box.addListener(changed(() -> editor.choose(path, box.isChecked() ? 1 : 0)));
        yield List.of(box);
      }
      case CHOICE -> {
        VisSelectBox<String> list = new VisSelectBox<>();
        List<String> words = new ArrayList<>();
        row.choices().forEach(word -> words.add(EditorSkin.printable(word)));
        list.setItems(words.toArray(new String[0]));
        list.addListener(changed(() -> editor.choose(path, list.getSelectedIndex())));
        yield List.of(list);
      }
      case CHOICES -> {
        List<Actor> boxes = new ArrayList<>();
        for (int i = 0; i < row.choices().size(); i++) {
          int index = i;
          VisCheckBox box = new VisCheckBox(EditorSkin.printable(row.choices().get(i)));
          box.addListener(changed(() -> editor.choose(path, index)));
          boxes.add(box);
        }
        yield boxes;
      }
      case INFO -> {
        VisLabel info = new VisLabel(EditorSkin.printable(row.value()));
        info.setAlignment(Align.left);
        info.setWrap(true);
        yield List.of(info);
      }
      case BUTTON -> throw new IllegalStateException("a button row is laid out whole: " + path);
    };
  }

  /** Gives the widgets the editor's values, but not a field the player is typing in. */
  private void update(List<EditorSession.PropertyRow> now) {
    updating = true;
    try {
      for (EditorSession.PropertyRow row : now) {
        List<Actor> widgets = fields.get(row.path());
        switch (row.kind()) {
          case NUMBER, TEXT -> {
            VisTextField field = (VisTextField) widgets.get(0);
            boolean typing = getStage() != null && field.hasKeyboardFocus();
            if (!typing && !field.getText().equals(row.value())) {
              field.setText(row.value());
            }
          }
          case FLAG -> ((VisCheckBox) widgets.get(0)).setChecked(row.chosen().get(1));
          case CHOICE -> {
            @SuppressWarnings("unchecked")
            VisSelectBox<String> list = (VisSelectBox<String>) widgets.get(0);
            int chosen = row.chosen().indexOf(true);
            if (chosen >= 0 && list.getSelectedIndex() != chosen) {
              list.setSelectedIndex(chosen);
            }
          }
          case CHOICES -> {
            for (int i = 0; i < widgets.size(); i++) {
              ((VisCheckBox) widgets.get(i)).setChecked(row.chosen().get(i));
            }
          }
          case INFO -> ((VisLabel) widgets.get(0)).setText(EditorSkin.printable(row.value()));
          case BUTTON -> {
            // A button's word is its row's; it has no value to show.
          }
        }
      }
    } finally {
      updating = false;
    }
  }

  private String value(String path) {
    for (EditorSession.PropertyRow row : editor.properties()) {
      if (row.path().equals(path)) {
        return row.value();
      }
    }
    return "";
  }

  /** A listener that passes a change of a widget on, unless the editor's values are being shown. */
  private ChangeListener changed(Runnable action) {
    return new ChangeListener() {
      @Override
      public void changed(ChangeEvent event, Actor actor) {
        if (!updating) {
          action.run();
        }
      }
    };
  }
}
