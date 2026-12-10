package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * The players' profiles, kept in the player's own directory (FX_R13.09): each with a name, a
 * colour, its keys and what it has done. Progress in missions comes with the missions.
 *
 * @param formatVersion version of the file format, see {@link FormatVersion}
 * @param profiles the profiles, in the order they were made
 */
public record ProfilesDef(int formatVersion, List<Profile> profiles) {

  /**
   * The colours a profile can fly in: the four players' colours, by the names they had before the
   * style of W9. Since then they stand for mint, yellow, rose and indigo (docs/adr/0100); the words
   * in the file are kept, so that no profile changes.
   */
  public static final List<String> COLOURS = List.of("green", "yellow", "white", "red");

  /** Copies the list; a file without one is wrong. */
  public ProfilesDef {
    if (profiles == null) {
      throw new IllegalArgumentException("profiles: must be a list, empty when there are none");
    }
    profiles = List.copyOf(profiles);
  }

  /**
   * One player's profile.
   *
   * @param name the player's name, 1 to 16 characters, unique among the profiles
   * @param colour the colour the player flies in: one of {@link #COLOURS}
   * @param controls the player's keys and how a gamepad steers, as in the settings
   * @param stats what the player has done in the matches played with the profile
   */
  public record Profile(
      String name, String colour, SettingsDef.PlayerControlsDef controls, Stats stats) {}

  /**
   * What a player has done, added up over the matches played with the profile.
   *
   * @param matches the matches played to their end
   * @param wins the matches won
   * @param shotsFired the shots fired
   * @param hits the shots that hit a ship
   * @param kills the ships destroyed
   * @param losses the times the player's ship was destroyed
   * @param ownCrashes the times the player crashed into something on its own
   * @param flightSeconds the seconds flown
   */
  public record Stats(
      int matches,
      int wins,
      int shotsFired,
      int hits,
      int kills,
      int losses,
      int ownCrashes,
      double flightSeconds) {

    /** Nothing done yet. */
    public static final Stats NONE = new Stats(0, 0, 0, 0, 0, 0, 0, 0);

    /**
     * These and another match's together.
     *
     * @param match what was done in one match
     * @return the sum
     */
    public Stats plus(Stats match) {
      return new Stats(
          matches + match.matches,
          wins + match.wins,
          shotsFired + match.shotsFired,
          hits + match.hits,
          kills + match.kills,
          losses + match.losses,
          ownCrashes + match.ownCrashes,
          flightSeconds + match.flightSeconds);
    }
  }
}
