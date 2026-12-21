package net.force2dev.fysix2.archtest.planted.visonlyeditor;

import com.kotcrab.vis.ui.widget.VisLabel;

/** Fixture: an editor whose interface uses VisUI but not scene2d, whose stage holds the widgets. */
public final class VisOnlyEditor {

  private VisOnlyEditor() {}

  static VisLabel makesAVisLabelWithoutAStage() {
    return new VisLabel("planted");
  }
}
