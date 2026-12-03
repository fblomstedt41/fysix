package net.force2dev.fysix2.client.gdx.editor;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.FocusListener;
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
 */
final class PropertyPanel extends VisTable {

  private final EditorSession editor;
  private final VisLabel heading = new VisLabel();
  private final VisTable rows = new VisTable();

  /** What the rows are now: their paths, kinds and choices. Others rebuild the panel. */
  private List<String> shape = List.of();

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
    if (!nowShape.equals(shape)) {
      rebuild(now);
      shape = nowShape;
    }
    update(now);
  }

  private void rebuild(List<EditorSession.PropertyRow> now) {
    rows.clearChildren();
    fields.clear();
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
      rows.add(label).left().padRight(8);
      List<Actor> widgets = widgets(row);
      VisTable cell = new VisTable();
      cell.left();
      for (Actor widget : widgets) {
        cell.add(widget).left().padRight(4);
      }
      rows.add(cell).left().growX();
      rows.add(new VisLabel(EditorSkin.printable(row.unit()))).left().padLeft(4);
      rows.row().padTop(2);
      fields.put(row.path(), widgets);
    }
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
