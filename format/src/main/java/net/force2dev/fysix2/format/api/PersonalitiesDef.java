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
 * @param formatVersion version of the file format, see {@link FormatVersion}
 * @param keepAway how near a bot of caution 1 lets the ship it attacks come before it backs off
 *     from it, as a share of the distance it closes in to: from 0 to 1
 * @param effects what each trait changes
 * @param bots the named opponents, in the order the game offers them
 */
public record PersonalitiesDef(
    int formatVersion, double keepAway, List<Effect> effects, List<Personality> bots) {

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
   *     {@link BotsDef.Level}, such as {@code closeIn} or {@code eagerness}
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
