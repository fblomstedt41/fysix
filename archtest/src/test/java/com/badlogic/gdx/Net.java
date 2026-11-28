package com.badlogic.gdx;

/**
 * Fixture: stands in for the window library's network type of the same name, so that a planted
 * violation can use it.
 */
public interface Net {

  /** Stands in for opening a page. */
  boolean openURI(String uri);
}
