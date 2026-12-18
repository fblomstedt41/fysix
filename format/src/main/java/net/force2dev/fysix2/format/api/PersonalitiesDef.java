package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * The named computer opponents and their personalities (FX_R12.09, docs/adr/0082), read from {@code
 * data/personalities.json}. A personality has two traits, aggression and caution, each from 0 to 1,
 * with ½ neutral. The effects say which of the values a bot flies by each trait changes, and how
 * much: a value is multiplied by {@code factor^(2 × trait − 1)} for each effect on it, the factor
 * at a trait of 1, its inverse at 0, so a neutral trait leaves every value exactly as the bots'
 * data has it. Caution also makes a bot that attacks keep its distance: with {@code s = keepAway ×
 * (2 × caution − 1)}, {@code keepAway} at a caution of 1 and none at ½ or below, it backs off from
 * a target that closes in nearer than {@code s} of the distance it closes in to (its {@code
 * closeIn} of its firing range), and from one nearer than {@code s} of that, whatever the target
 * does. A share of where it stops closing in, so that a cautious bot still has room to fire at
 * every level (docs/adr/0092).
 *
 * <p>An effect may name any number of {@link BotsDef.Behaviour} or {@link BotsDef.Level} but a
 * whole one, {@code defendEvery}, which a factor would make a fraction. The scaled values are not
 * held to the bounds the bots' format sets on its file, and a share the effects carry above 1 keeps
 * its meaning (docs/adr/0092, addendum of 2026-12-10):
 *
 * <ul>
 *   <li>{@code dodgeBelow} above 1: the bot dodges fire whatever its shield, and never sends a
 *       shield pulse, which it sends only at a shield of at least that share;
 *   <li>{@code refuelBelow} or {@code repairBelow} above 1: it is always low on fuel, or hull. It
 *       goes to a pad of its team that gives fuel, or mends, whenever the level has one, and back
 *       to one as soon as it has left, until it gives up a trip; with all its kit and no such pad
 *       for fuel, or that trip given up, it always saves its fuel for keeping out of a crash: it
 *       neither dodges nor gives gas to close in or back off;
 *   <li>{@code serviceUntil} above 1: once landed on a pad that gives what it came for, it stays
 *       there;
 *   <li>{@code closeIn} above 1: it stops closing in beyond its firing range, and fires only when
 *       the target or the pull brings it nearer;
 *   <li>{@code burstAbove} above 1: it never lights the afterburner;
 *   <li>{@code ballWait} or {@code hookReach} above 1: in Boll it waits for the ball, or tries to
 *       hook it, from farther than its tether's length; {@code ballGuard} above 1: a defender waits
 *       beyond the ball, on the side away from its own goal;
 *   <li>{@code eagerness} above 1: it fires from farther than the bots' firing range, a bot with
 *       all its kit no farther than its gun reaches, and closes in faster than their approach
 *       speed, by that share.
 * </ul>
 *
 * <p>With the shipped file, Cleo's {@code dodgeBelow} comes to about 1.05, and the hard level's
 * {@code eagerness} to about 1.6 for Frej, 1.46 for Ada and 1.1 for Bruno and Gry.
 *
 * @param formatVersion version of the file format, see {@link FormatVersion}
 * @param keepAway how near a bot of caution 1 lets the ship it attacks come before it backs off
 *     from it, as a share of the distance it closes in to: from 0 to 1
 * @param effects what each trait changes
 * @param bots the named opponents, in the order the game offers them
 * @param teamOrder the order in which a team mode's free places take the named opponents' names:
 *     every name of {@code bots} once. The teams alternate by place, so the order deals the
 *     opponents to the two teams; the shipped order is measured to give a team of one person and
 *     bots an even match (docs/adr/0096). Since format 2; a file of format 1 gets the order of
 *     {@code bots}, as the game seated them before
 */
public record PersonalitiesDef(
    int formatVersion,
    double keepAway,
    List<Effect> effects,
    List<Personality> bots,
    List<String> teamOrder) {

  /** The trait of eagerness to attack. */
  public static final String AGGRESSION = "aggression";

  /** The trait of keeping out of harm's way. */
  public static final String CAUTION = "caution";

  /** The traits a personality has. */
  public static final List<String> TRAITS = List.of(AGGRESSION, CAUTION);

  /** A personality whose traits are both neutral: the bot flies as the bots' data says. */
  public static final Personality NEUTRAL = new Personality("", 0.5, 0.5);

  /** Copies the lists; a list that is missing or holds a gap is kept for the format's check. */
  public PersonalitiesDef {
    effects = MissionDef.copy(effects);
    bots = MissionDef.copy(bots);
    teamOrder = MissionDef.copy(teamOrder);
  }

  /**
   * A named opponent by its name.
   *
   * @param name the name
   * @return the opponent
   * @throws IllegalArgumentException when there is none by that name
   */
  public Personality bot(String name) {
    for (Personality bot : bots) {
      if (bot.name().equals(name)) {
        return bot;
      }
    }
    throw new IllegalArgumentException("no bot named '" + name + "'");
  }

  /**
   * How near a bot of a personality lets the ship it attacks come before it backs off.
   *
   * @param who the personality
   * @return the share {@code s} of the distance it closes in to; 0, never, at a caution of ½ or
   *     below
   */
  public double keepAway(Personality who) {
    return keepAway * StrictMath.max(0, 2 * who.caution() - 1);
  }

  /**
   * What one trait does to one of the values a bot flies by.
   *
   * @param trait {@link #AGGRESSION} or {@link #CAUTION}
   * @param value the name of a number in the bots' data: a field of {@link BotsDef.Behaviour} or of
   *     {@link BotsDef.Level}, such as {@code closeIn} or {@code eagerness}, but not a whole number
   *     of {@link BotsDef#WHOLE_VALUES}: {@code defendEvery}, {@code curveHeadings} or {@code
   *     curveNarrow}
   * @param factor what the trait at 1 multiplies the value by; at 0 the value is divided by it.
   *     Below 1 for a value the trait lowers. From 0.05 to 20
   */
  public record Effect(String trait, String value, double factor) {}

  /**
   * A named opponent.
   *
   * @param name its name, 1 to 16 characters, unique among the opponents
   * @param aggression from 0 to 1: how eager it is to attack; ½ is neutral
   * @param caution from 0 to 1: how careful it is to keep out of harm's way; ½ is neutral
   */
  public record Personality(String name, double aggression, double caution) {

    /**
     * The trait by its name.
     *
     * @param trait {@link #AGGRESSION} or {@link #CAUTION}
     * @return its value, 0 to 1
     * @throws IllegalArgumentException when there is no such trait
     */
    public double trait(String trait) {
      return switch (trait) {
        case AGGRESSION -> aggression;
        case CAUTION -> caution;
        default -> throw new IllegalArgumentException("no trait '" + trait + "'");
      };
    }
  }
}
