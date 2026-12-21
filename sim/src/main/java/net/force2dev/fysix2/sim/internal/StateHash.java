package net.force2dev.fysix2.sim.internal;

/** The mixing function of the simulation's state sum: FNV-1a over the eight bytes of a value. */
final class StateHash {

  /** Where every state sum starts. */
  static final long START = 0xcbf29ce484222325L;

  private StateHash() {}

  static long mix(long hash, long value) {
    long h = hash;
    for (int shift = 0; shift < 64; shift += 8) {
      h ^= (value >>> shift) & 0xFF;
      h *= 0x100000001b3L;
    }
    return h;
  }
}
