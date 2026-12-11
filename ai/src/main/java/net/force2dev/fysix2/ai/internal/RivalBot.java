package net.force2dev.fysix2.ai.internal;

import java.util.List;
import net.force2dev.fysix2.ai.api.Rival;
import net.force2dev.fysix2.format.api.PersonalitiesDef;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * A named opponent (FX_R12.09, docs/adr/0082): a duel bot, flying by the values its personality
 * gave it, with two things around its choices. It remembers the ship that last shot it down, and
 * attacks that one rather than the nearest while it is in play, until it has shot it down in
 * return. And a cautious one, while it attacks, backs off from its target when that one closes in
 * nearer than its caution lets it, a share of the distance it closes in to: to the place at that
 * distance on its own side, as the duel bot flies to a place, below keeping out of a crash and
 * dodging fire, and only where that place is clear; it turns back to attack once it has room
 * (docs/adr/0092).
 */
public final class RivalBot implements Rival {

  private final PersonalitiesDef.Personality who;
  private final DuelBot bot;

  /** The slot it flies, learnt from the first step it is asked for; -1 before. */
  private int slot = -1;

  /** The slot of the ship that last shot it down, or -1. */
  private int shotDownBy = -1;

  /**
   * Creates the opponent.
   *
   * @param who its personality, under its name
   * @param keepAway how near it lets the ship it attacks come, as a share of the distance it closes
   *     in to; 0 for as near as the duel bot does
   * @param bot the duel bot it flies as, with the values of its personality
   */
  public RivalBot(PersonalitiesDef.Personality who, double keepAway, DuelBot bot) {
    this(who, keepAway, bot, List.of());
  }

  /**
   * Creates the opponent, knowing the personality of the bot of each slot of the match, by which
   * the ships of a team share the tasks of Håll zonen and Samlarkamp (docs/adr/0109).
   *
   * @param who its personality, under its name
   * @param keepAway how near it lets the ship it attacks come, as a share of the distance it closes
   *     in to; 0 for as near as the duel bot does
   * @param bot the duel bot it flies as, with the values of its personality
   * @param crew each slot's personality, null where none is known, as for a person's slot; empty
   *     when none is known
   */
  public RivalBot(
      PersonalitiesDef.Personality who,
      double keepAway,
      DuelBot bot,
      List<PersonalitiesDef.Personality> crew) {
    this.who = who;
    this.bot = bot;
    bot.keepAway(keepAway);
    bot.crew(crew);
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
    return bot.decide(view, slot);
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
