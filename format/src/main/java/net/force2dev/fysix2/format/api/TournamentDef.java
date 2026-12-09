package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * A tournament under way, kept in the player's own directory so that one interrupted, whether the
 * players left its table or the game was closed, is resumed where it stood (FX_R13.07,
 * docs/adr/0082). Up to eight entrants play each other once; the order of the matches follows from
 * the number of entrants, so the file keeps who plays and the matches played.
 *
 * @param formatVersion version of the file format, see {@link FormatVersion}
 * @param level the level every match is played on, by its path among the game's or the player's
 *     files
 * @param rules the rule set every match is played under, by its path
 * @param botLevel the difficulty level the entrants that are bots fly at, by its id in the bots'
 *     data
 * @param entrants who plays, 2 to {@link #MOST_ENTRANTS}, in the order they were entered
 * @param played the matches played, in the order they were played
 */
public record TournamentDef(
    int formatVersion,
    String level,
    String rules,
    String botLevel,
    List<Entrant> entrants,
    List<Result> played) {

  /** The most entrants a tournament has (FX_R13.07). */
  public static final int MOST_ENTRANTS = 8;

  /** An entrant that is a player's profile. */
  public static final String PROFILE = "profile";

  /** An entrant that is a person without a profile. */
  public static final String GUEST = "guest";

  /** An entrant that is a named computer opponent (FX_R12.09). */
  public static final String BOT = "bot";

  /** The kinds of entrant. */
  public static final List<String> KINDS = List.of(PROFILE, GUEST, BOT);

  /** Copies the lists; a list that is missing or holds a gap is kept for the format's check. */
  public TournamentDef {
    entrants = MissionDef.copy(entrants);
    played = MissionDef.copy(played);
  }

  /**
   * One who plays.
   *
   * @param kind {@link #PROFILE}, {@link #GUEST} or {@link #BOT}
   * @param name the profile's name, or the bot's; empty for a guest, whom the game names by its
   *     place among the entrants
   */
  public record Entrant(String kind, String name) {}

  /**
   * A match played.
   *
   * @param first the entrant who flew the first seat, by its place among the entrants
   * @param second the entrant who flew the second seat
   * @param winner the entrant who won, {@code first} or {@code second}; {@link #DRAW} when neither
   *     did
   */
  public record Result(int first, int second, int winner) {

    /** The winner of a match that ended with no winner. */
    public static final int DRAW = -1;
  }
}
