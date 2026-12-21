package net.force2dev.fysix2.ai.api;

import net.force2dev.fysix2.format.api.PersonalitiesDef;
import net.force2dev.fysix2.sim.api.EventSink;

/**
 * A named computer opponent of the multiplayer modes, with a personality, that remembers who last
 * shot it down (FX_R12.09, docs/adr/0082). It flies as the duel bot with all its kit, with the
 * values its personality changes. It learns what happens from the match's events, so it must be
 * given every event of every step, as {@code Match.addEventListener} gives them, after the step its
 * controls were for.
 */
public interface Rival extends Bot, EventSink {

  /**
   * Its name, as the named opponents' data has it.
   *
   * @return the name; empty for one with no name
   */
  String name();

  /**
   * The personality it flies with: the traits it was made with, under its own name, which a free
   * place's second of a named bot shares with that bot (docs/adr/0085, 0088).
   *
   * @return its personality
   */
  PersonalitiesDef.Personality personality();

  /**
   * The ship that last shot it down: until it has shot that one down in return, it attacks it
   * rather than a nearer ship, whenever that one is in play.
   *
   * @return the slot of that ship, or -1 when no other ship has shot it down
   */
  int shotDownBy();
}
