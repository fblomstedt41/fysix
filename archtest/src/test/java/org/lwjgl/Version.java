package org.lwjgl;

/** Fixture: stands in for LWJGL's version, so that a planted violation can use LWJGL. */
public final class Version {

  private Version() {}

  /** Stands in for the version text. */
  public static String getVersion() {
    return "planted";
  }
}
