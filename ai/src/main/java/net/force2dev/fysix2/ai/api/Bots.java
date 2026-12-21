package net.force2dev.fysix2.ai.api;

import java.util.List;
import net.force2dev.fysix2.ai.internal.ComputerBot;
import net.force2dev.fysix2.ai.internal.DuelBot;
import net.force2dev.fysix2.ai.internal.Personalities;
import net.force2dev.fysix2.ai.internal.RacingBot;
import net.force2dev.fysix2.ai.internal.RivalBot;
import net.force2dev.fysix2.format.api.BotsDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.PersonalitiesDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WeaponDef;

/** Creates bots. */
public final class Bots {

  private Bots() {}

  /**
   * A bot that fights, at a difficulty level (FX_R12.02, FX_R12.03, FX_R12.04, docs/adr/0063). Each
   * time it thinks it chooses, in priority order: to keep out of a crash, which it foresees on its
   * predicted path, or away from a ship it touches; to dodge a shot that will hit it; to go to a
   * pad for fuel or repair when it is low and the level has one for its team; when its level slings
   * and it hunts outside the team modes, to sling round a body that stands still between it and a
   * target farther than it closes in to, a body nearer to it than to the target (docs/adr/0119); to
   * attack the nearest ship of another team; and with no one to fight, to hover or hold an orbit.
   * It fires when its nose lies on its aim, never at a ship that is protected after coming back
   * (FX_R12.10). The level sets how often it thinks, how far off its aim may be, how eager it is to
   * attack, whether its aim allows for gravity, and whether it slings. A level that aims {@link
   * BotsDef#AIM_CURVED curved}, when a body is in the way of the shot its path aim would fire,
   * searches the headings round the straight line for one whose shot gravity bends past the body
   * onto the target: it fires along that heading when its nose is within {@link
   * BotsDef.Behaviour#curveAimed} of it, as far as its gun reaches, gives no gas while it turns
   * onto it, and holds its fire at that target when none is found (docs/adr/0119). It keeps to its
   * plan between thoughts, so one bot flies one ship: a new bot for every slot.
   *
   * @param bots the bots' data: how every bot flies, and the levels
   * @param level the id of the level, one of {@code bots.levels()}
   * @param ship the class of the ship the bot flies, for a whole hull and shield; the bot learns
   *     its full tank as the most fuel it has seen, for a level may give less (FX_R03.09)
   * @param weapon the weapon it fires, for the lead
   * @param seed the seed of its aim error; the same seed gives the same bot
   * @return the bot
   * @throws IllegalArgumentException when the data has no such level
   */
  public static Bot duel(BotsDef bots, String level, ShipDef ship, WeaponDef weapon, long seed) {
    return new DuelBot(bots.behaviour(), bots.level(level), ship, weapon, seed);
  }

  /**
   * A bot that fights with all its ship class carries and with its pilot's piece of equipment
   * (docs/adr/0080), at a difficulty level, in the priority order of {@link #duel(BotsDef, String,
   * ShipDef, WeaponDef, long)}, its sling included. Its first mount it fires at its aim as that bot
   * fires its gun, its curved aim included, and no farther than the gun reaches: the cannon, the
   * spreader's short fan, or the laser, which it aims straight at the target and never bends. Its
   * second mount it uses by its kind: a bomb or a rocket it lets go when its predicted path meets
   * the target's, without coming at the target from above, but not when the bot, coasting on its
   * own predicted path, would itself lie within the blast's reach where the bomb meets the target
   * or where the bomb's life ends (docs/adr/0092); a seeking missile it fires when the target lies
   * ahead within the missile's sight; mines it lays when the target follows it. The afterburner it
   * lights while it closes in on a target beyond its range with its nose on it, not while it aims a
   * bent shot, only while it closes slower than its approach speed (the bots' {@link
   * BotsDef.Behaviour#approachSpeed} times its level's eagerness) and its tank holds more than
   * {@link BotsDef.Behaviour#burstAbove} of the most fuel it has had (docs/adr/0092); the brake it
   * holds while it keeps out of a crash at speed; the jump it makes along a dodge or toward a far
   * target its nose is on; the shield pulse it sends when the target is close and its shield is at
   * least the share below which it dodges. Low on fuel, below {@link BotsDef.Behaviour#refuelBelow}
   * of the most it has had, with no pad of its team that gives fuel or after giving up its trip to
   * one, it keeps what is left for keeping out of a crash: it neither dodges fire nor gives gas to
   * close in (docs/adr/0092).
   *
   * @param bots the bots' data
   * @param level the id of the level, one of {@code bots.levels()}
   * @param ship the class of the ship the bot flies
   * @param weapons the match's weapons, among which are the class's
   * @param seed the seed of its aim error; the same seed gives the same bot
   * @return the bot
   * @throws IllegalArgumentException when the data has no such level
   */
  public static Bot duel(
      BotsDef bots, String level, ShipDef ship, List<WeaponDef> weapons, long seed) {
    return new DuelBot(bots.behaviour(), bots.level(level), ship, weapons, seed);
  }

  /**
   * A named computer opponent with a personality (FX_R12.09, docs/adr/0082): the duel bot with all
   * its kit of {@link #duel(BotsDef, String, ShipDef, List, long)}, flying by the bots' data as its
   * traits change it, and preferring the ship that last shot it down until it has shot that one
   * down in return. Each trait multiplies the values its effects name by {@code factor^(2 × trait −
   * 1)}; a cautious one also backs off from the ship it attacks when that one closes in nearer than
   * its caution lets it ({@link PersonalitiesDef#keepAway(PersonalitiesDef.Personality)}), to a
   * clear place at that distance, below keeping out of a crash and dodging fire, and not while it
   * saves its fuel (docs/adr/0092). No trait changes a whole number of the data ({@link
   * BotsDef#WHOLE_VALUES}): a personalities file that names one is refused when read, and an effect
   * on one given otherwise is passed over. A personality whose traits are both ½ flies exactly as
   * that duel bot does, its sling and curved aim included (docs/adr/0119).
   *
   * @param bots the bots' data
   * @param level the id of the difficulty level, one of {@code bots.levels()}
   * @param ship the class of the ship the bot flies
   * @param weapons the match's weapons, among which are the class's
   * @param seed the seed of its aim error; the same seed gives the same bot
   * @param personalities the named opponents' data, whose effects say what each trait changes
   * @param who its name and traits: one of {@code personalities.bots()}, or another
   * @return the bot
   * @throws IllegalArgumentException when the data has no such level
   */
  public static Rival rival(
      BotsDef bots,
      String level,
      ShipDef ship,
      List<WeaponDef> weapons,
      long seed,
      PersonalitiesDef personalities,
      PersonalitiesDef.Personality who) {
    return rival(bots, level, ship, weapons, seed, personalities, who, List.of());
  }

  /**
   * A named computer opponent of {@link #rival(BotsDef, String, ShipDef, List, long,
   * PersonalitiesDef, PersonalitiesDef.Personality)} that knows the personality of the bot of each
   * slot of the match, so that the ships of a team share the tasks of two team modes by how boldly
   * they fly rather than by their slots (docs/adr/0109). Of a team of n ships, ranked with the
   * ships whose personality it does not know (a person's) first by slot, then the least cautious
   * bot first, of the same caution the more aggressive, and then by slot, the first {@code ceil(n /
   * defendEvery)} keep to their own task and the others contest: in Håll zonen they go to contest a
   * zone the other team holds alone (docs/adr/0096); in Samlarkamp, while they carry nothing, they
   * go after the nearest carrier of another team wherever it is, and with none they collect.
   * Knowing no personality, it ranks the ships of a team by slot.
   *
   * @param bots the bots' data
   * @param level the id of the difficulty level, one of {@code bots.levels()}
   * @param ship the class of the ship the bot flies
   * @param weapons the match's weapons, among which are the class's
   * @param seed the seed of its aim error; the same seed gives the same bot
   * @param personalities the named opponents' data, whose effects say what each trait changes
   * @param who its name and traits: one of {@code personalities.bots()}, or another
   * @param crew the personality of the bot of each slot of the match, by slot, with {@code who} at
   *     the bot's own slot; null for a slot whose ship no named opponent flies, as a person's; the
   *     list itself is not null, and is copied. A slot beyond its end counts as a person's
   * @return the bot
   * @throws IllegalArgumentException when the data has no such level
   */
  public static Rival rival(
      BotsDef bots,
      String level,
      ShipDef ship,
      List<WeaponDef> weapons,
      long seed,
      PersonalitiesDef personalities,
      PersonalitiesDef.Personality who,
      List<PersonalitiesDef.Personality> crew) {
    return new RivalBot(
        who,
        personalities.keepAway(who),
        new DuelBot(
            Personalities.behaviour(bots.behaviour(), personalities.effects(), who),
            Personalities.level(bots.level(level), personalities.effects(), who),
            ship,
            weapons,
            seed),
        crew);
  }

  /**
   * The pilot of a slot of the ships the computer flies (FX_R12.06, FX_R12.07, docs/adr/0065). Each
   * time a ship comes into play in its slot it reads which of the level's computer ships it is
   * ({@code WorldView.enemy}) and flies it as the duel bot of the level does, with the priority
   * order of FX_R12.02, its class, and its behaviour as its task: it follows its path, guards its
   * zone, escorts its ship, hunts, or flees, and takes on a ship of another team that comes near
   * where its behaviour says so. What the class carries decides how it fights: a gun in its first
   * mount it fires as the duel bot does; bombs in its second it drops on its target from above; a
   * weapon that lays mines it lays along its way. It never fires or bombs at a ship that is
   * protected (FX_R12.10). A slot of the mode Waves flies the ships of one wave after another. Its
   * ships never sling, and a level that aims {@link BotsDef#AIM_CURVED curved} aims by the path for
   * them, as {@link BotsDef#AIM_PATH} does: only the duel's bots do those tricks (docs/adr/0119).
   *
   * @param bots the bots' data
   * @param level the id of the difficulty level, one of {@code bots.levels()}
   * @param map the level played, whose paths and zones its ships name
   * @param ships the ship classes its ships may fly, as the match has them
   * @param weapons the match's weapons
   * @param seed the seed of its aim errors; the same seed gives the same bot
   * @return the bot
   * @throws IllegalArgumentException when the data has no such level
   * @throws IllegalStateException from {@link Bot#decide}, when it is asked to fly a slot of the
   *     players, or a ship whose class is not among the given ships: a match that {@code
   *     Simulations.check} accepts has neither
   */
  public static Bot computer(
      BotsDef bots,
      String level,
      LevelDef map,
      List<ShipDef> ships,
      List<WeaponDef> weapons,
      long seed) {
    return new ComputerBot(bots, bots.level(level), map, ships, weapons, seed);
  }

  /**
   * A bot that races: it flies the gates in order and does not fire (FX_R09.01.02).
   *
   * @return the bot
   */
  public static Bot racer() {
    return new RacingBot();
  }
}
