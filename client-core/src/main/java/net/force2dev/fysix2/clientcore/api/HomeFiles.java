package net.force2dev.fysix2.clientcore.api;

import java.util.List;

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
   * Writes a file, replacing what it held. A file that cannot be written is left as it was, and the
   * program around the game logs why.
   *
   * @param name the file's name
   * @param content the bytes
   * @return whether the file was written
   */
  boolean write(String name, byte[] content);

  /**
   * The files in a folder of the player's directory, such as the player's own levels (FX_R18.14).
   *
   * @param folder the folder's name, such as "banor"
   * @return the names of its files, without the folder, in alphabetical order; none when it does
   *     not exist
   */
  List<String> list(String folder);

  /**
   * Moves a broken file aside, keeping it, so that the game can go on without it and the player can
   * look at it (FX_R19.10).
   *
   * @param name the file's name
   * @return the name it was given
   */
  String setAside(String name);
}
