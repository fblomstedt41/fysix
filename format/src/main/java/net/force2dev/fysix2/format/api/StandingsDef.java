package net.force2dev.fysix2.format.api;

/**
 * The rules of the ranking list and the tournament's table (FX_R13.11, FX_R13.07, docs/adr/0082),
 * read from {@code data/standings.json}. The ranking is an Elo rating: a profile starts at {@code
 * startRating}; after a match each pair of profiles on different sides moves by {@code ratingStep}
 * times the difference between what happened (1 for a win, ½ for a draw, 0 for a loss) and what
 * their ratings expected, {@code 1 / (1 + 10^((other − own) / ratingSpread))}.
 *
 * @param formatVersion version of the file format, see {@link FormatVersion}
 * @param startRating the rating a profile has before its first ranked match
 * @param ratingStep the most a rating moves against one other profile in one match: the Elo
 *     K-factor
 * @param ratingSpread how many points apart two ratings must be for the higher to be expected to
 *     win ten times as often as the lower
 * @param winPoints the points a win gives in a tournament's table
 * @param drawPoints the points a draw gives each player in a tournament's table
 */
public record StandingsDef(
    int formatVersion,
    int startRating,
    double ratingStep,
    double ratingSpread,
    int winPoints,
    int drawPoints) {}
