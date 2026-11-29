package net.force2dev.fysix2.session.api;

import net.force2dev.fysix2.ai.api.Bot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * A bot as the input source of a player slot: it gives its controls the same way a person at the
 * keyboard does (FX_R12.01).
 *
 * @param bot the bot
 * @param slot the slot it flies
 */
public record BotInput(Bot bot, int slot) implements InputSource {

  @Override
  public PlayerInput inputFor(long tick, WorldView view) {
    return bot.decide(view, slot);
  }
}
