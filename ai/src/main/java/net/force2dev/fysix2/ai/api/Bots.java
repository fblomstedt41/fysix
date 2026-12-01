package net.force2dev.fysix2.ai.api;

import net.force2dev.fysix2.ai.internal.RacingBot;
import net.force2dev.fysix2.ai.internal.SimpleBot;

/** Creates bots. */
public final class Bots {

  private Bots() {}

  /**
   * The simple bot of wave W3 (FX_R12.13): it keeps clear of walls, bodies and the edge of the
   * field, turns toward the nearest ship of another team with a lead for the shot's flight, closes
   * in when far away, and fires when it is aimed and has a free line, never at a ship that is
   * protected after coming back (FX_R12.10). It thinks again 20 times a second and keeps to its
   * plan in between, so one bot flies one ship: a new bot for every slot.
   *
   * @param muzzleSpeed the muzzle speed of the bot's weapon, in e/s, for the lead
   * @return the bot
   */
  public static Bot simple(double muzzleSpeed) {
    return new SimpleBot(muzzleSpeed);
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
