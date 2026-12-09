package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * The local ranking list between the players' profiles, kept in the player's own directory beside
 * the profiles and updated after every match two profiles played against each other (FX_R13.11,
 * docs/adr/0082). How a rating moves is the game's rule; the file keeps where each profile stands.
 *
 * @param formatVersion version of the file format, see {@link FormatVersion}
 * @param players one entry per profile that has played a ranked match, in the order they first did
 */
public record RankingDef(int formatVersion, List<Entry> players) {

  /** Copies the list; a list that is missing or holds a gap is kept for the format's check. */
  public RankingDef {
    players = MissionDef.copy(players);
  }

  /**
   * Where one profile stands.
   *
   * @param name the profile's name, as the profiles have it
   * @param rating its rating: higher is better
   * @param matches the ranked matches it has played: those against at least one other profile
   * @param wins the ranked matches it won
   * @param draws the ranked matches that ended with no winner
   * @param losses the ranked matches it lost; the three add up to the matches
   */
  public record Entry(String name, int rating, int matches, int wins, int draws, int losses) {}
}
