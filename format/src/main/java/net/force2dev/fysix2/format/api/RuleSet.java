package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * The rules of a match, saved under a name (FX_R09.10). The simulation uses the rules of play; the
 * client uses those of the view, such as the predicted path and the automatic zoom.
 *
 * @param formatVersion version of the file format, see {@link FormatVersion}
 * @param id name of the file, without extension
 * @param name name shown to the player
 * @param standardFor the game modes this is the standard rule set of, such as {@code "duel"}
 * @param lives lives each player starts with
 * @param timeLimit length of a match in seconds; 0 for no limit
 * @param weapons true when weapons can be fired
 * @param damageFactor everything that hurts a ship hurts it by this much, 0 to 10
 * @param gravityFactor all gravity is this strong, 0 to 2
 * @param fuel true when the fuel is used up
 * @param deadlyWalls true when any contact with a wall destroys a ship, on every level
 * @param slingBonus true when bodies give the slingshot bonus the level sets
 * @param softCap true when the engine cannot push the speed above the soft cap
 * @param predictedPath true when the flight aid may show the predicted path
 * @param autoZoom true when the camera zooms by itself; otherwise the scale is fixed
 * @param gameSpeed how fast the game runs, 0.5 to 1.5 of real time (FX_R09.15)
 * @param selfHit true when a ship's own shots can hit it
 * @param friendlyFire true when shots hurt ships of the same team
 * @param onlyWeapon the id of the one weapon every player's ship carries, in place of its class's,
 *     in rule format 2; null for the class's own weapons (FX_R06.12, docs/adr/0113)
 * @param oneHit true when one hit by a shot destroys a ship, whatever its shield and hull, in rule
 *     format 2 (FX_R06.12, docs/adr/0113)
 * @param shieldsInDirections true when every ship's shield lies in four parts, to the front, the
 *     left, the back and the right, each holding the class's shield and each knocked out on its
 *     own, in rule format 2 (FX_R06.11, docs/adr/0114)
 */
public record RuleSet(
    int formatVersion,
    String id,
    String name,
    List<String> standardFor,
    int lives,
    double timeLimit,
    boolean weapons,
    double damageFactor,
    double gravityFactor,
    boolean fuel,
    boolean deadlyWalls,
    boolean slingBonus,
    boolean softCap,
    boolean predictedPath,
    boolean autoZoom,
    double gameSpeed,
    boolean selfHit,
    boolean friendlyFire,
    String onlyWeapon,
    boolean oneHit,
    boolean shieldsInDirections) {

  /** Copies the list. */
  public RuleSet {
    standardFor = List.copyOf(standardFor);
  }

  /**
   * A rule set as rule format 1 had it: the classes' own weapons, and shots that hurt by their
   * damage.
   *
   * @param formatVersion version of the file format, see {@link FormatVersion}
   * @param id name of the file, without extension
   * @param name name shown to the player
   * @param standardFor the game modes this is the standard rule set of, such as {@code "duel"}
   * @param lives lives each player starts with
   * @param timeLimit length of a match in seconds; 0 for no limit
   * @param weapons true when weapons can be fired
   * @param damageFactor everything that hurts a ship hurts it by this much, 0 to 10
   * @param gravityFactor all gravity is this strong, 0 to 2
   * @param fuel true when the fuel is used up
   * @param deadlyWalls true when any contact with a wall destroys a ship, on every level
   * @param slingBonus true when bodies give the slingshot bonus the level sets
   * @param softCap true when the engine cannot push the speed above the soft cap
   * @param predictedPath true when the flight aid may show the predicted path
   * @param autoZoom true when the camera zooms by itself; otherwise the scale is fixed
   * @param gameSpeed how fast the game runs, 0.5 to 1.5 of real time (FX_R09.15)
   * @param selfHit true when a ship's own shots can hit it
   * @param friendlyFire true when shots hurt ships of the same team
   */
  public RuleSet(
      int formatVersion,
      String id,
      String name,
      List<String> standardFor,
      int lives,
      double timeLimit,
      boolean weapons,
      double damageFactor,
      double gravityFactor,
      boolean fuel,
      boolean deadlyWalls,
      boolean slingBonus,
      boolean softCap,
      boolean predictedPath,
      boolean autoZoom,
      double gameSpeed,
      boolean selfHit,
      boolean friendlyFire) {
    this(
        formatVersion,
        id,
        name,
        standardFor,
        lives,
        timeLimit,
        weapons,
        damageFactor,
        gravityFactor,
        fuel,
        deadlyWalls,
        slingBonus,
        softCap,
        predictedPath,
        autoZoom,
        gameSpeed,
        selfHit,
        friendlyFire,
        null,
        false,
        false);
  }

  /**
   * A rule set as rule format 2 had it before docs/adr/0114: every shield one whole.
   *
   * @param formatVersion version of the file format, see {@link FormatVersion}
   * @param id name of the file, without extension
   * @param name name shown to the player
   * @param standardFor the game modes this is the standard rule set of, such as {@code "duel"}
   * @param lives lives each player starts with
   * @param timeLimit length of a match in seconds; 0 for no limit
   * @param weapons true when weapons can be fired
   * @param damageFactor everything that hurts a ship hurts it by this much, 0 to 10
   * @param gravityFactor all gravity is this strong, 0 to 2
   * @param fuel true when the fuel is used up
   * @param deadlyWalls true when any contact with a wall destroys a ship, on every level
   * @param slingBonus true when bodies give the slingshot bonus the level sets
   * @param softCap true when the engine cannot push the speed above the soft cap
   * @param predictedPath true when the flight aid may show the predicted path
   * @param autoZoom true when the camera zooms by itself; otherwise the scale is fixed
   * @param gameSpeed how fast the game runs, 0.5 to 1.5 of real time (FX_R09.15)
   * @param selfHit true when a ship's own shots can hit it
   * @param friendlyFire true when shots hurt ships of the same team
   * @param onlyWeapon the id of the one weapon every player's ship carries; null for its own
   * @param oneHit true when one hit by a shot destroys a ship
   */
  public RuleSet(
      int formatVersion,
      String id,
      String name,
      List<String> standardFor,
      int lives,
      double timeLimit,
      boolean weapons,
      double damageFactor,
      double gravityFactor,
      boolean fuel,
      boolean deadlyWalls,
      boolean slingBonus,
      boolean softCap,
      boolean predictedPath,
      boolean autoZoom,
      double gameSpeed,
      boolean selfHit,
      boolean friendlyFire,
      String onlyWeapon,
      boolean oneHit) {
    this(
        formatVersion,
        id,
        name,
        standardFor,
        lives,
        timeLimit,
        weapons,
        damageFactor,
        gravityFactor,
        fuel,
        deadlyWalls,
        slingBonus,
        softCap,
        predictedPath,
        autoZoom,
        gameSpeed,
        selfHit,
        friendlyFire,
        onlyWeapon,
        oneHit,
        false);
  }

  /**
   * This rule set with another time limit, and all else as it is: as a team mode is played
   * (FX_R09.03). A field the rule set gains is to be carried here.
   *
   * @param seconds the length of a match in seconds; 0 for no limit
   * @return the rule set so timed
   */
  public RuleSet withTimeLimit(double seconds) {
    return new RuleSet(
        formatVersion,
        id,
        name,
        standardFor,
        lives,
        seconds,
        weapons,
        damageFactor,
        gravityFactor,
        fuel,
        deadlyWalls,
        slingBonus,
        softCap,
        predictedPath,
        autoZoom,
        gameSpeed,
        selfHit,
        friendlyFire,
        onlyWeapon,
        oneHit,
        shieldsInDirections);
  }
}
