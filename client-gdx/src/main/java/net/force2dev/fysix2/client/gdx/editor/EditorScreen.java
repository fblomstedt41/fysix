package net.force2dev.fysix2.client.gdx.editor;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.glutils.HdpiUtils;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.kotcrab.vis.ui.widget.VisLabel;
import com.kotcrab.vis.ui.widget.VisList;
import com.kotcrab.vis.ui.widget.VisScrollPane;
import com.kotcrab.vis.ui.widget.VisSelectBox;
import com.kotcrab.vis.ui.widget.VisSlider;
import com.kotcrab.vis.ui.widget.VisTable;
import com.kotcrab.vis.ui.widget.VisTextButton;
import com.kotcrab.vis.ui.widget.VisTextField;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import net.force2dev.fysix2.client.gdx.render.DrawListPainter;
import net.force2dev.fysix2.clientcore.api.ColourVision;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.EditorSession.Heading;
import net.force2dev.fysix2.clientcore.api.FrameContext;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;

/**
 * The editor's window: VisUI widgets and the canvas over an {@link EditorSession}. It places the
 * title, the buttons, the canvas with its overview map, and the panels; passes clicks, drags,
 * typing and keys to the editor; and shows what the editor returns. It decides nothing about the
 * level: an {@code if} about levels or editing belongs in the session.
 */
public final class EditorScreen implements Disposable {

  /** The width of the panels on the right, in pixels. */
  private static final float PANEL_WIDTH = ScreenLayout.EDITOR_PANEL_WIDTH;

  /** The size of the overview map in the canvas's lower left corner, in pixels. */
  private static final int MAP_WIDTH = 200;

  private static final int MAP_HEIGHT = 130;

  private final EditorSession editor;
  private final IntPredicate held;
  private final Stage stage = new Stage(new ScreenViewport());
  private final ShapeRenderer shapes = new ShapeRenderer();
  private final DrawListPainter painter = new DrawListPainter();
  private final VisLabel title = new VisLabel();
  private final VisLabel status = new VisLabel();
  private final VisLabel help = new VisLabel();
  private final VisLabel reading = new VisLabel();
  private final PropertyPanel properties;
  private final List<VisTextButton> commands = new ArrayList<>();
  private final List<VisTextButton> tools = new ArrayList<>();
  private final VisList<String> objects = new VisList<>();
  private final VisList<String> problems = new VisList<>();
  private final VisSelectBox<String> levels = new VisSelectBox<>();
  private final VisSlider time = new VisSlider(0, 1, 0.1f, false);
  private final VisTextField passSpeed = new VisTextField();
  private final VisTextField search = new VisTextField();
  private final VisTextField name = new VisTextField();

  /** The window's layout. */
  private final VisTable root = new VisTable();

  /** The tools' buttons, in as many rows as the window's width needs. */
  private final VisTable toolBar = new VisTable();

  /** The width and words the tool bar was last laid out for. */
  private String toolsLaid = "";

  /** Where the canvas lies on the screen: filled in by the layout. */
  private final Actor canvas = new Actor();

  /** Set while the widgets are given the editor's values, which must not be sent back. */
  private boolean updating;

  /** Whether the canvas took the press going on, so that its drags and release are the canvas's. */
  private boolean pressing;

  /** The file the list of files last showed as asked for, so that it follows the editor once. */
  private String shownOpened = "";

  /**
   * Makes the screen. VisUI must be loaded ({@link EditorSkin#load()}).
   *
   * @param editor the editor
   * @param held tells whether a key, by its libGDX code, is held, for Ctrl and Shift
   */
  public EditorScreen(EditorSession editor, IntPredicate held) {
    this.editor = editor;
    this.held = held;
    this.properties = new PropertyPanel(editor);
    root.setFillParent(true);
    root.top().left().pad(6);
    root.add(title).left().colspan(2).row();
    VisTable commandBar = new VisTable();
    List<EditorSession.Command> all = List.of(EditorSession.Command.values());
    for (int i = 0; i < all.size(); i++) {
      EditorSession.Command command = all.get(i);
      commands.add(button(commandBar, () -> editor.command(command)));
    }
    root.add(commandBar).left().colspan(2).padTop(4).row();
    for (EditorSession.Tool tool : EditorSession.Tool.values()) {
      VisTextButton widget = new VisTextButton("");
      widget.addListener(changed(() -> editor.tool(tool)));
      tools.add(widget);
    }
    root.add(toolBar).left().colspan(2).padTop(2).row();
    root.add(canvas).grow();
    root.add(side()).width(PANEL_WIDTH).growY().top().padLeft(6).row();
    root.add(status).left().colspan(2).padTop(4).row();
    root.add(help).left().colspan(2).growX();
    help.setWrap(true);
    stage.addActor(root);
  }

  private VisTextButton button(VisTable bar, Runnable action) {
    VisTextButton widget = new VisTextButton("");
    widget.addListener(changed(action));
    bar.add(widget).padRight(3);
    return widget;
  }

  /** The panels on the right: files, properties, objects, problems, readings, time. */
  private VisScrollPane side() {
    VisTable side = new VisTable();
    side.top().left();
    // The files first, so that opening and saving are in sight at once (bildgranskare W5, N14).
    VisTable opening = new VisTable();
    opening.add(levels).growX().padRight(4);
    VisTextButton open = new VisTextButton(EditorSkin.printable(editor.heading(Heading.OPEN)));
    open.addListener(changed(() -> editor.open(levels.getSelectedIndex())));
    opening.add(open);
    side.add(opening).growX().row();
    VisTable saving = new VisTable();
    saving.add(name).growX().padRight(4);
    VisTextButton save =
        new VisTextButton(EditorSkin.printable(editor.heading(Heading.SAVE_AS_OWN)));
    save.addListener(changed(() -> editor.saveAsOwn(name.getText())));
    saving.add(save);
    side.add(saving).growX().padTop(4).row();
    side.add(properties).growX().top().padTop(8).row();
    side.add(new VisLabel(EditorSkin.printable(editor.heading(Heading.OBJECTS))))
        .left()
        .padTop(8)
        .row();
    VisTable searching = new VisTable();
    searching.add(new VisLabel(EditorSkin.printable(editor.heading(Heading.SEARCH)))).padRight(4);
    searching.add(search).growX();
    search.setTextFieldListener((field, c) -> editor.search(field.getText()));
    side.add(searching).growX().row();
    objects.addListener(listChosen(objects, editor::goTo));
    side.add(list(objects)).growX().height(110).row();
    side.add(new VisLabel(EditorSkin.printable(editor.heading(Heading.PROBLEMS))))
        .left()
        .padTop(8)
        .row();
    problems.addListener(listChosen(problems, editor::showProblem));
    side.add(list(problems)).growX().height(90).row();
    side.add(new VisLabel(EditorSkin.printable(editor.heading(Heading.READING))))
        .left()
        .padTop(8)
        .row();
    side.add(reading).left().row();
    VisTable speed = new VisTable();
    speed.add(new VisLabel(EditorSkin.printable(editor.heading(Heading.PASS_SPEED)))).padRight(4);
    speed.add(passSpeed).width(80);
    passSpeed.setTextFieldListener(
        (field, c) -> {
          if (c == '\r' || c == '\n') {
            editor.passSpeed(field.getText());
          }
        });
    side.add(speed).left().row();
    VisTable slider = new VisTable();
    slider.add(new VisLabel(EditorSkin.printable(editor.heading(Heading.TIME)))).padRight(4);
    slider.add(time).growX();
    time.addListener(changed(() -> editor.time(time.getValue())));
    side.add(slider).growX().padTop(4).row();
    VisScrollPane scroll = new VisScrollPane(side);
    scroll.setFadeScrollBars(false);
    scroll.setScrollingDisabled(true, false);
    // The scroll bar keeps its place when the panels are short, so that the property panel, which
    // lays its rows out by its width, has one width and not two to go between.
    scroll.setForceScroll(false, true);
    return scroll;
  }

  private static VisScrollPane list(VisList<String> list) {
    VisScrollPane scroll = new VisScrollPane(list);
    scroll.setFadeScrollBars(false);
    return scroll;
  }

  private ChangeListener listChosen(VisList<String> list, IntConsumer chosen) {
    return changed(
        () -> {
          if (list.getSelectedIndex() >= 0) {
            chosen.accept(list.getSelectedIndex());
          }
        });
  }

  /**
   * Where the window's input goes: first the widgets, then the canvas and the editor's keys.
   *
   * @return the input processor of the editor's window
   */
  public InputProcessor input() {
    return new InputMultiplexer(
        stage,
        new InputAdapter() {
          @Override
          public boolean keyDown(int keycode) {
            if (stage.getKeyboardFocus() != null) {
              // Typing in a field: only Escape, which lets go of the field.
              if (keycode == Input.Keys.ESCAPE) {
                stage.setKeyboardFocus(null);
                return true;
              }
              return false;
            }
            return editor.key(Input.Keys.toString(keycode), control(), shift());
          }

          @Override
          public boolean touchDown(int x, int y, int pointer, int button) {
            stage.setKeyboardFocus(null);
            float[] at = local(x, y);
            if (at[0] < MAP_WIDTH && at[1] < MAP_HEIGHT && at[0] >= 0 && at[1] >= 0) {
              editor.overviewClicked(at[0], at[1], MAP_WIDTH, MAP_HEIGHT);
              return true;
            }
            if (!onCanvas(at)) {
              return false;
            }
            pressing = true;
            editor.pointerDown(at[0], at[1], button, shift());
            return true;
          }

          @Override
          public boolean touchDragged(int x, int y, int pointer) {
            if (!pressing) {
              return false;
            }
            float[] at = local(x, y);
            editor.pointerDragged(at[0], at[1]);
            return true;
          }

          @Override
          public boolean touchUp(int x, int y, int pointer, int button) {
            if (!pressing) {
              return false;
            }
            pressing = false;
            float[] at = local(x, y);
            editor.pointerUp(at[0], at[1], button);
            return true;
          }

          @Override
          public boolean mouseMoved(int x, int y) {
            float[] at = local(x, y);
            if (onCanvas(at)) {
              editor.pointerMoved(at[0], at[1]);
            }
            return false;
          }

          @Override
          public boolean scrolled(float amountX, float amountY) {
            editor.scrolled(amountY);
            return true;
          }
        });
  }

  private boolean control() {
    return held.test(Input.Keys.CONTROL_LEFT)
        || held.test(Input.Keys.CONTROL_RIGHT)
        || held.test(Input.Keys.SYM);
  }

  private boolean shift() {
    return held.test(Input.Keys.SHIFT_LEFT) || held.test(Input.Keys.SHIFT_RIGHT);
  }

  /** A point of the window, y down, as pixels of the canvas, from its lower left corner. */
  private float[] local(int x, int y) {
    Vector2 point = stage.screenToStageCoordinates(new Vector2(x, y));
    Vector2 corner = canvas.localToStageCoordinates(new Vector2(0, 0));
    return new float[] {point.x - corner.x, point.y - corner.y};
  }

  private boolean onCanvas(float[] at) {
    return at[0] >= 0 && at[1] >= 0 && at[0] < canvas.getWidth() && at[1] < canvas.getHeight();
  }

  /**
   * Fits the screen to the window.
   *
   * @param width the window's width in pixels
   * @param height the window's height in pixels
   */
  public void resize(int width, int height) {
    stage.getViewport().update(width, height, true);
  }

  /**
   * What of the window is cut at an edge as it is laid out now, for the tests that measure it
   * (docs/adr/0074, addendum 2026-12-03): a widget of the property panel that passes the panel's
   * right edge, and a button, the title, the status line or the help that passes the window's. Call
   * after {@link #render}.
   *
   * @return a line for each such widget; empty when everything is inside
   */
  public List<String> cut() {
    List<String> cut = new ArrayList<>(properties.cut());
    float width = stage.getViewport().getWorldWidth();
    List<Actor> framed = new ArrayList<>(commands);
    framed.addAll(tools);
    framed.addAll(List.of(title, status, help));
    for (Actor widget : framed) {
      float right = widget.localToStageCoordinates(new Vector2(widget.getWidth(), 0)).x;
      float bottom = widget.localToStageCoordinates(new Vector2(0, 0)).y;
      if (right > width + 0.5f || bottom < -0.5f) {
        cut.add("outside the window, to " + right + " of " + width + ": " + widget);
      }
    }
    return cut;
  }

  /**
   * Shows the editor as it is now and draws it.
   *
   * @param seconds the time since the previous frame
   */
  public void render(float seconds) {
    refresh();
    layoutTools();
    stage.act(seconds);
    root.validate();
    int width = (int) canvas.getWidth();
    int height = (int) canvas.getHeight();
    if (width > 0 && height > 0) {
      Vector2 corner = canvas.localToStageCoordinates(new Vector2(0, 0));
      // The map first, so that a level opened now is fitted clear of it.
      var map = editor.overview(MAP_WIDTH, MAP_HEIGHT);
      paint(editor.canvas(width, height), (int) corner.x, (int) corner.y, width, height);
      paint(map, (int) corner.x, (int) corner.y, MAP_WIDTH, MAP_HEIGHT);
    }
    stage.getViewport().apply();
    stage.draw();
  }

  /** The colours the canvas is drawn in, for the player's colour vision (FX_R16.10). */
  private ColourVision colours = ColourVision.NORMAL;

  /**
   * Sets the colours the canvas is drawn in, for the player's colour vision (FX_R16.10).
   *
   * @param colours the colours
   */
  public void colours(ColourVision colours) {
    this.colours = colours;
  }

  /** Draws a list of shapes in a part of the window. */
  private void paint(DrawList list, int x, int y, int width, int height) {
    HdpiUtils.glViewport(x, y, width, height);
    shapes.getProjectionMatrix().setToOrtho2D(0, 0, width, height);
    shapes.updateMatrices();
    painter.show(list);
    painter.paint(shapes, FrameContext.plain(width, height, colours));
    Gdx.gl.glFlush();
  }

  /** Gives the widgets what the editor shows now. */
  private void refresh() {
    updating = true;
    try {
      title.setText(EditorSkin.printable(editor.title()));
      status.setText(EditorSkin.printable(editor.status()));
      help.setText(keptTogether(EditorSkin.printable(editor.help())));
      show(commands, editor.buttons());
      show(tools, editor.tools());
      properties.refresh();
      items(objects, editor.objects());
      items(problems, editor.problems());
      reading.setText(EditorSkin.printable(String.join("\n", editor.reading())));
      if (!passSpeed.hasKeyboardFocus()) {
        passSpeed.setText(editor.passSpeed());
      }
      time.setRange(0, (float) editor.timeSpan());
      time.setValue((float) editor.time());
      List<String> files = new ArrayList<>();
      editor.levels().forEach(level -> files.add(EditorSkin.printable(level)));
      if (!files.equals(listOf(levels))) {
        levels.setItems(files.toArray(new String[0]));
      }
      // The list shows the file last asked for, whoever asked; after that it is the player's to
      // choose in again.
      String opened = EditorSkin.printable(editor.opened());
      if (!opened.equals(shownOpened)) {
        shownOpened = opened;
        if (files.contains(opened)) {
          levels.setSelectedIndex(files.indexOf(opened));
        }
      }
    } finally {
      updating = false;
    }
  }

  /**
   * Lays the tool buttons out in rows no wider than the window, so that the window is not widened
   * past its edge when there are more tools than fit in one row.
   */
  private void layoutTools() {
    float width = stage.getViewport().getWorldWidth() - 12;
    StringBuilder laid = new StringBuilder(Float.toString(width));
    tools.forEach(widget -> laid.append('|').append(widget.getText()));
    if (laid.toString().equals(toolsLaid)) {
      return;
    }
    toolsLaid = laid.toString();
    toolBar.clearChildren();
    // Each row a table of its own, so that a button's width in one row widens nothing in another.
    VisTable row = new VisTable();
    float used = 0;
    for (VisTextButton widget : tools) {
      float wide = widget.getPrefWidth() + 3;
      if (used > 0 && used + wide > width) {
        toolBar.add(row).left().row();
        row = new VisTable();
        used = 0;
      }
      row.add(widget).padRight(3);
      used += wide;
    }
    toolBar.add(row).left().padTop(toolBar.getChildren().isEmpty() ? 0 : 2);
  }

  /**
   * The help line with each key kept on the line of what it does: the one space between them is
   * made one the line is not broken at; the help's parts stand two spaces apart, where it is.
   */
  private static String keptTogether(String help) {
    return help.replaceAll("(?<! ) (?! )", "\u00a0");
  }

  private static List<String> listOf(VisSelectBox<String> box) {
    List<String> items = new ArrayList<>();
    box.getItems().forEach(items::add);
    return items;
  }

  private static void show(List<VisTextButton> widgets, List<EditorSession.Button> buttons) {
    for (int i = 0; i < widgets.size(); i++) {
      EditorSession.Button button = buttons.get(i);
      String label = EditorSkin.printable(button.label());
      String text = button.active() ? "[" + label + "]" : label;
      if (!widgets.get(i).getText().toString().equals(text)) {
        widgets.get(i).setText(text);
      }
      widgets.get(i).setDisabled(!button.enabled());
    }
  }

  private static void items(VisList<String> list, List<EditorSession.ListRow> rows) {
    List<String> texts = new ArrayList<>();
    int chosen = -1;
    for (int i = 0; i < rows.size(); i++) {
      texts.add(EditorSkin.printable(rows.get(i).text()));
      if (rows.get(i).selected() && chosen < 0) {
        chosen = i;
      }
    }
    List<String> now = new ArrayList<>();
    list.getItems().forEach(now::add);
    if (!texts.equals(now)) {
      list.setItems(texts.toArray(new String[0]));
    }
    if (list.getSelectedIndex() != chosen) {
      list.setSelectedIndex(chosen);
    }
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

  @Override
  public void dispose() {
    stage.dispose();
    shapes.dispose();
  }
}
