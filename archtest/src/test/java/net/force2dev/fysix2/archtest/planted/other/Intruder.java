package net.force2dev.fysix2.archtest.planted.other;

import net.force2dev.fysix2.archtest.planted.sim.internal.Hidden;

/** Fixture: reaches into another module's internal package on purpose. */
public final class Intruder {

  private Intruder() {}

  static int peek() {
    return Hidden.value();
  }
}
