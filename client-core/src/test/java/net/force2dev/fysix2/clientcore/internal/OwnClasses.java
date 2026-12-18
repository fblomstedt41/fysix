package net.force2dev.fysix2.clientcore.internal;

/**
 * The player's own ship classes put among the game's data as the game puts them at start
 * (FX_R11.20, docs/adr/0118), for the tests that play a recording back with them.
 */
public final class OwnClasses {

  private OwnClasses() {}

  /**
   * Adds one of the player's own classes to the data, after the game's, as the game does.
   *
   * @param data the game's data
   * @param path the class's file among the player's, such as "skepp/pil.json"
   * @param file the file
   * @return the same data
   */
  public static GameData with(GameData data, String path, byte[] file) {
    data.addOwnClass(path, file);
    return data;
  }
}
