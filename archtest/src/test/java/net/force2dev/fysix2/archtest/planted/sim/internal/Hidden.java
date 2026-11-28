package net.force2dev.fysix2.archtest.planted.sim.internal;

/** Fixture: an internal class that code outside its module must not use. */
public final class Hidden {

  private Hidden() {}

  /** Something to call. */
  public static int value() {
    return 1;
  }
}
