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

  /** The standard look of each kind, which every profile has open (FX_R13.12). */
  public static final String STANDARD = "standard";

  /** A ship's shape: fins out and back from the two stern corners. */
  public static final String FINS = "fins";

  /** A ship's shape: a spine along the middle from near the nose. */
  public static final String SPINE = "spine";

  /** An engine's flame: white-hot where the standard is yellow. */
  public static final String WHITE_FLAME = "white";

  /** An engine's flame: in the player's own colour where the standard is yellow. */
  public static final String OWN_FLAME = "player";

  /** An explosion: its sparks in an even ring, all as fast. */
  public static final String RING = "ring";

  /** An explosion: its sparks hot in the player's own colour. */
  public static final String EMBERS = "embers";

  /**
   * The ships' shapes a profile can choose (FX_R13.12, docs/adr/0106): lines drawn on the class's
   * outline, which keeps its outline and the player's mark: none, fins at the stern, or a spine
   * from the nose.
   */
  public static final List<String> SHAPES = List.of(STANDARD, ProfilesDef.FINS, ProfilesDef.SPINE);

  /**
   * The colours of the engine's flame: the standard yellow, white-hot, or the player's own colour.
   */
  public static final List<String> FLAMES =
      List.of(STANDARD, ProfilesDef.WHITE_FLAME, ProfilesDef.OWN_FLAME);

  /**
   * The styles of the ship's explosion: sparks every way, a ring of sparks, or embers in the
   * player's colour.
   */
  public static final List<String> EXPLOSIONS =
      List.of(STANDARD, ProfilesDef.RING, ProfilesDef.EMBERS);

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
   * @param look the looks the player has chosen (FX_R13.12); since version 2, standard for a
   *     profile of version 1
   */
  public record Profile(
      String name, String colour, SettingsDef.PlayerControlsDef controls, Stats stats, Look look) {

    /**
     * A profile with the standard looks.
     *
     * @param name the player's name
     * @param colour the colour the player flies in
     * @param controls the player's keys
     * @param stats what the player has done
     */
    public Profile(
        String name, String colour, SettingsDef.PlayerControlsDef controls, Stats stats) {
      this(name, colour, controls, stats, Look.STANDARD);
    }
  }

  /**
   * The looks a player has chosen, which change the picture and never the play (FX_R13.12,
   * docs/adr/0106).
   *
   * @param shape one of {@link #SHAPES}
   * @param flame one of {@link #FLAMES}
   * @param explosion one of {@link #EXPLOSIONS}
   */
  public record Look(String shape, String flame, String explosion) {

    /** The standard of each kind. */
    public static final Look STANDARD =
        new Look(ProfilesDef.STANDARD, ProfilesDef.STANDARD, ProfilesDef.STANDARD);
  }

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
   * @param stuntPoints the points of the aerobatics flown (FX_R13.05), which unlock looks
   *     (FX_R13.12); since version 2
   */
  public record Stats(
      int matches,
      int wins,
      int shotsFired,
      int hits,
      int kills,
      int losses,
      int ownCrashes,
      double flightSeconds,
      int stuntPoints) {

    /** Nothing done yet. */
    public static final Stats NONE = new Stats(0, 0, 0, 0, 0, 0, 0, 0, 0);

    /**
     * What a player has done, without points of aerobatics, as version 1 kept it.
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
    public Stats(
        int matches,
        int wins,
        int shotsFired,
        int hits,
        int kills,
        int losses,
        int ownCrashes,
        double flightSeconds) {
      this(matches, wins, shotsFired, hits, kills, losses, ownCrashes, flightSeconds, 0);
    }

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
          flightSeconds + match.flightSeconds,
          stuntPoints + match.stuntPoints);
    }
  }
}
