package com.badlogic.gdx;

/**
 * Fixture: stands in for the window library's type of the same name, which is deliberately not on
 * this module's class path, so that a planted violation can log through it.
 */
public interface Application {

  /** Stands in for the library's logging call. */
  void log(String tag, String message);

  /** Stands in for the library's error logging call. */
  void error(String tag, String message);
}
