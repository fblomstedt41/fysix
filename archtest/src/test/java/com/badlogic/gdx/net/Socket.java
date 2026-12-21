package com.badlogic.gdx.net;

/**
 * Fixture: stands in for the window library's socket, so that a planted violation can use its
 * package.
 */
public interface Socket {

  /** Stands in for asking whether it is connected. */
  boolean isConnected();
}
