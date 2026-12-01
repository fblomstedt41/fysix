package net.force2dev.fysix2.clientcore.api;

/**
 * The player's own files, kept in the user's directory and not in the game's, so that they survive
 * an update of the game (FX_R19.09): best times now, profiles and own levels later. The program
 * around the game decides where they lie.
 */
public interface HomeFiles {

  /**
   * Reads a file.
   *
   * @param name the file's name, such as "rekord.json"
   * @return its bytes, or null when there is none
   */
  byte[] read(String name);

  /**
   * Writes a file, replacing what it held.
   *
   * @param name the file's name
   * @param content the bytes
   */
  void write(String name, byte[] content);

  /**
   * Moves a broken file aside, keeping it, so that the game can go on without it and the player can
   * look at it (FX_R19.10).
   *
   * @param name the file's name
   * @return the name it was given
   */
  String setAside(String name);
}
