package net.force2dev.fysix2.clientcore.api;

import java.util.List;

/**
 * The player's own files, kept in the user's directory and not in the game's, so that they survive
 * an update of the game (FX_R19.09): the settings, the best times, the profiles, the progress in
 * missions (docs/adr/0070), the player's own levels (FX_R18.14), the missions and campaigns built
 * in the editor (docs/adr/0071, 0074), and the ranking list and a tournament under way
 * (docs/adr/0082). The program around the game decides where they lie.
 */
public interface HomeFiles {

  /**
   * Reads a file.
   *
   * @param name the file's name, such as "rekord.json"
   * @return its bytes, or null when there is none. A file that is there but cannot be read is given
   *     as no bytes, which the game treats as a broken file; the program around the game logs why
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
   * @return the name the file has now: the new one, or its own name when the move failed and the
   *     file stayed where it was, so that the caller can tell the two apart; the program around the
   *     game logs why (docs/adr/0136)
   */
  String setAside(String name);

  /**
   * Removes a file that is no longer needed, such as a tournament that has ended (FX_R13.07,
   * docs/adr/0082). A file that is not there is no failure.
   *
   * @param name the file's name
   * @return whether the file is gone. When it cannot be removed, the program around the game logs
   *     why, and it stays as it was
   */
  boolean delete(String name);
}
