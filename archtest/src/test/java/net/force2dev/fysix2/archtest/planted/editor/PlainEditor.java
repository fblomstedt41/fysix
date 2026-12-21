package net.force2dev.fysix2.archtest.planted.editor;

import com.badlogic.gdx.scenes.scene2d.ui.Label;

/** Fixture: an editor whose interface is made of scene2d.ui's own widgets, without VisUI. */
public final class PlainEditor {

  private PlainEditor() {}

  static Label makesAPlainLabel() {
    return new Label("planted");
  }
}
