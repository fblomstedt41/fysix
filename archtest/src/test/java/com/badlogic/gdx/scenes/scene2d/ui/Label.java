package com.badlogic.gdx.scenes.scene2d.ui;

/** Fixture: stands in for scene2d.ui's own label, so that a planted editor can make one. */
public final class Label {

  /** Stands in for the label's text. */
  public final String text;

  /** Stands in for making a label. */
  public Label(String text) {
    this.text = text;
  }
}
