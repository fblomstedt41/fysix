package net.force2dev.fysix2.clientcore;

import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.format.api.LevelDef;

/**
 * A player's hand on the editor's canvas: clicks and drags at points of the level, on a canvas of
 * 1280 by 720 pixels showing the whole level, as the editor first shows it.
 */
final class EditorHand {

  static final int WIDTH = 1280;
  static final int HEIGHT = 720;

  private final EditorSession editor;
  private final double zoom;
  private final double centreX;
  private final double centreY;

  /** Shows the canvas once, which fits the level, and remembers the view. */
  EditorHand(EditorSession editor) {
    this.editor = editor;
    editor.canvas(WIDTH, HEIGHT);
    LevelDef level = editor.level();
    zoom = 0.9 * Math.min(WIDTH / level.width(), HEIGHT / level.height());
    centreX = level.width() / 2;
    centreY = level.height() / 2;
  }

  float x(double worldX) {
    return (float) ((worldX - centreX) * zoom + WIDTH / 2.0);
  }

  float y(double worldY) {
    return (float) ((worldY - centreY) * zoom + HEIGHT / 2.0);
  }

  /** A click of the main button at a point of the level. */
  void click(double wx, double wy) {
    editor.pointerMoved(x(wx), y(wy));
    editor.pointerDown(x(wx), y(wy), 0, false);
    editor.pointerUp(x(wx), y(wy), 0);
  }

  /** A click of the other button. */
  void rightClick(double wx, double wy) {
    editor.pointerDown(x(wx), y(wy), 1, false);
    editor.pointerUp(x(wx), y(wy), 1);
  }

  /** A click with Shift held, which adds to the chosen objects. */
  void shiftClick(double wx, double wy) {
    editor.pointerDown(x(wx), y(wy), 0, true);
    editor.pointerUp(x(wx), y(wy), 0);
  }

  /** A drag of the main button from one point of the level to another, in a few steps. */
  void drag(double fromX, double fromY, double toX, double toY) {
    editor.pointerDown(x(fromX), y(fromY), 0, false);
    for (int i = 1; i <= 4; i++) {
      double t = i / 4.0;
      editor.pointerDragged(x(fromX + (toX - fromX) * t), y(fromY + (toY - fromY) * t));
    }
    editor.pointerUp(x(toX), y(toY), 0);
  }

  /** Pixels per e of the fitted view. */
  double zoom() {
    return zoom;
  }

  /** A drag with the other mouse button, which moves the view. */
  void rightDrag(double fromX, double fromY, double toX, double toY) {
    editor.pointerDown(x(fromX), y(fromY), 1, false);
    editor.pointerDragged(x(toX), y(toY));
    editor.pointerUp(x(toX), y(toY), 1);
  }

  /** A key, as the window reports it. */
  void key(String key) {
    editor.key(key, false, false);
  }

  /** A key with Ctrl held. */
  void control(String key) {
    editor.key(key, true, false);
  }
}
