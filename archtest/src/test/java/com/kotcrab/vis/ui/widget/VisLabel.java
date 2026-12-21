package com.kotcrab.vis.ui.widget;

/** Fixture: stands in for VisUI's label, so that a planted editor can use VisUI without scene2d. */
public final class VisLabel {

  /** Stands in for the label's text. */
  public final String text;

  /** Stands in for making a label. */
  public VisLabel(String text) {
    this.text = text;
  }
}
