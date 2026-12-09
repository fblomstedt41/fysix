package net.force2dev.fysix2.ai.internal;

import net.force2dev.fysix2.ai.api.Rival;
import net.force2dev.fysix2.format.api.PersonalitiesDef;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * A named opponent (FX_R12.09, docs/adr/0082): a duel bot, flying by the values its personality
 * gave it, with two things around its choices. It remembers the ship that last shot it down, and
 * attacks that one rather than the nearest while it is in play, until it has shot it down in
 * return. And a cautious one, while it attacks, turns away and flies off from its target when that
 * one comes nearer than its caution lets it, a share of its own firing range, without firing; it
 * turns back to attack once it has room, at its next thought.
 */
public final class RivalBot implements Rival {

  private final PersonalitiesDef.Personality who;
  private final double keepAway;
  private final DuelBot bot;

  /** The slot it flies, learnt from the first step it is asked for; -1 before. */
  private int slot = -1;

  /** The slot of the ship that last shot it down, or -1. */
  private int shotDownBy = -1;

  /**
   * Creates the opponent.
   *
   * @param who its personality, under its name
   * @param keepAway how near it lets the ship it attacks come, as a share of its firing range; 0
   *     for as near as the duel bot does
   * @param bot the duel bot it flies as, with the values of its personality
   */
  public RivalBot(PersonalitiesDef.Personality who, double keepAway, DuelBot bot) {
    this.who = who;
    this.keepAway = keepAway;
    this.bot = bot;
  }

  @Override
  public String name() {
    return who.name();
  }

  @Override
  public PersonalitiesDef.Personality personality() {
    return who;
  }

  @Override
  public int shotDownBy() {
    return shotDownBy;
  }

  @Override
  public PlayerInput decide(WorldView view, int slot) {
    this.slot = slot;
    PlayerInput input = bot.decide(view, slot);
    int target = bot.target();
    if (keepAway <= 0
        || bot.doing() != DuelBot.Doing.ATTACK
        || target < 0
        || view.status(slot).destroyed()
        || view.status(target).destroyed()) {
      return input;
    }
    ShipState me = view.ship(slot);
    ShipState other = view.ship(target);
    double dx = me.x() - other.x();
    double dy = me.y() - other.y();
    double near = keepAway * bot.range();
    if (dx * dx + dy * dy >= near * near) {
      return input;
    }
    // Too near for its caution: away from the target at full thrust, its nose off it, so no shot.
    return new PlayerInput(
        0f, 1f, input.buttons() & ~PlayerInput.BUTTON_FIRE, (float) StrictMath.atan2(dy, dx));
  }

  @Override
  public void accept(SimEvent event) {
    if (!(event instanceof SimEvent.Destroyed destroyed) || slot < 0) {
      return;
    }
    if (destroyed.slot() == slot && destroyed.by() >= 0 && destroyed.by() != slot) {
      shotDownBy = destroyed.by();
      bot.grudge(shotDownBy);
    } else if (destroyed.by() == slot && destroyed.slot() == bot.grudge()) {
      // Avenged: the nearest ship is its target again, and it still remembers who shot it down.
      bot.grudge(-1);
    }
  }
}
