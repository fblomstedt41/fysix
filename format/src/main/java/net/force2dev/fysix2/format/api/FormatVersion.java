package net.force2dev.fysix2.format.api;

/**
 * Version of the on-disk formats (levels, rule sets, ship and weapon data).
 *
 * <p>Every file written by the game carries this number. A reader that meets an older number runs
 * the registered migrations; a newer number is rejected with a clear error (FX_R11.14). The level
 * format itself arrives in wave W1; this constant exists from the start so that the first file ever
 * written is already versioned.
 */
public final class FormatVersion {

  /** The version this build writes. Bump together with a migration and a fixture file. */
  public static final int CURRENT = 1;

  private FormatVersion() {}

  /**
   * Tells whether a file with the given version can be read by this build, possibly after
   * migration.
   *
   * @param version the version number found in a file
   * @return true when the version is between 1 and {@link #CURRENT}
   */
  public static boolean isReadable(int version) {
    return version >= 1 && version <= CURRENT;
  }
}
