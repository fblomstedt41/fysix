package net.force2dev.fysix2.client.gdx.editor;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.kotcrab.vis.ui.widget.VisLabel;
import com.kotcrab.vis.ui.widget.VisTable;
import com.kotcrab.vis.ui.widget.VisTextButton;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntPredicate;
import net.force2dev.fysix2.clientcore.api.EditorSession;

/**
 * The editor's window: VisUI widgets over an {@link EditorSession}. It places the title, the
 * buttons, the property panel and the status line, passes clicks, typing and keys to the editor,
 * and shows what the editor returns. It decides nothing about the level.
 */
public final class EditorScreen implements Disposable {

  /** The width of the panels on the right, in pixels. */
  private static final float PANEL_WIDTH = 380;

  private final EditorSession editor;
  private final Stage stage = new Stage(new ScreenViewport());
  private final VisLabel title = new VisLabel();
  private final VisLabel status = new VisLabel();
  private final PropertyPanel properties;
  private final List<VisTextButton> buttons = new ArrayList<>();
  private final IntPredicate held;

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
    VisTable root = new VisTable();
    root.setFillParent(true);
    root.top().left().pad(8);
    root.add(title).left().colspan(2).row();
    VisTable bar = new VisTable();
    for (EditorSession.Button button : editor.buttons()) {
      VisTextButton widget = new VisTextButton(EditorSkin.printable(button.label()));
      widget.addListener(
          new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
              editor.command(button.command());
            }
          });
      buttons.add(widget);
      bar.add(widget).padRight(4);
    }
    root.add(bar).left().colspan(2).padTop(4).row();
    // The canvas will lie left of the panel; the panel holds the properties.
    root.add().grow();
    root.add(properties).width(PANEL_WIDTH).growY().top().padLeft(8).row();
    root.add(status).left().colspan(2).padTop(4);
    stage.addActor(root);
  }

  /**
   * Where the window's input goes: first the widgets, then the editor's keys.
   *
   * @return the input processor of the editor's window
   */
  public InputProcessor input() {
    return new InputMultiplexer(
        stage,
        new InputAdapter() {
          @Override
          public boolean keyDown(int keycode) {
            boolean control =
                held.test(Input.Keys.CONTROL_LEFT)
                    || held.test(Input.Keys.CONTROL_RIGHT)
                    || held.test(Input.Keys.SYM);
            boolean shift = held.test(Input.Keys.SHIFT_LEFT) || held.test(Input.Keys.SHIFT_RIGHT);
            return editor.key(Input.Keys.toString(keycode), control, shift);
          }
        });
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
   * Shows the editor as it is now and draws it.
   *
   * @param seconds the time since the previous frame
   */
  public void render(float seconds) {
    title.setText(EditorSkin.printable(editor.title()));
    status.setText(EditorSkin.printable(editor.status()));
    List<EditorSession.Button> now = editor.buttons();
    for (int i = 0; i < buttons.size(); i++) {
      buttons.get(i).setDisabled(!now.get(i).enabled());
    }
    properties.refresh();
    stage.act(seconds);
    stage.draw();
  }

  @Override
  public void dispose() {
    stage.dispose();
  }
}
