package net.force2dev.fysix2.ai.api;

import net.force2dev.fysix2.ai.internal.DuelBot;
import net.force2dev.fysix2.ai.internal.RacingBot;
import net.force2dev.fysix2.format.api.BotsDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WeaponDef;

/** Creates bots. */
public final class Bots {

  private Bots() {}

  /**
   * A bot that fights, at a difficulty level (FX_R12.02, FX_R12.03, FX_R12.04, docs/adr/0063). Each
   * time it thinks it chooses, in priority order: to keep out of a crash, which it foresees on its
   * predicted path, or away from a ship it touches; to dodge a shot that will hit it; to go to a
   * pad for fuel or repair when it is low and the level has one for its team; to attack the nearest
   * ship of another team; and with no one to fight, to hover or hold an orbit. It fires when its
   * nose lies on its aim, never at a ship that is protected after coming back (FX_R12.10). The
   * level sets how often it thinks, how far off its aim may be, how eager it is to attack, and
   * whether its aim allows for gravity. It keeps to its plan between thoughts, so one bot flies one
   * ship: a new bot for every slot.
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
   * A bot that races: it flies the gates in order and does not fire (FX_R09.01.02).
   *
   * @return the bot
   */
  public static Bot racer() {
    return new RacingBot();
  }
}
