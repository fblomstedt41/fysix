package net.force2dev.fysix2.sim.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WaveDef;
import net.force2dev.fysix2.format.api.WeaponDef;

/**
 * The slots of the ships the computer flies (FX_R12.06, FX_R12.07). They come after the players':
 * first one for each of the level's computer ships in play from the start, then, in the mode Waves,
 * as many as the largest wave sends in, which each wave fills anew. Which of the level's ships a
 * slot flies is what the bots read to know their class and their task; the simulation itself flies
 * nothing.
 */
final class Computers {

  private final LevelDef level;
  private final Ships ships;
  private final Respawns respawns;
  private final List<ShipDef> classes;
  private final List<WeaponDef> weapons;

  /** The first computer's slot: the number of players. */
  final int first;

  /** How many slots the ships in play from the start have; the waves' slots come after them. */
  private final int fixed;

  /** How many slots there are in all. */
  final int count;

  /** The index in the level's computer ships of the ship each slot flies, or -1 for none yet. */
  private final int[] flies;

  Computers(
      LevelDef level,
      Ships ships,
      Respawns respawns,
      int players,
      boolean waves,
      List<ShipDef> classes,
      List<WeaponDef> weapons) {
    this.level = level;
    this.ships = ships;
    this.respawns = respawns;
    this.classes = classes;
    this.weapons = weapons;
    this.first = players;
    this.fixed = fromStart(level);
    this.count = slots(level, waves);
    this.flies = new int[count];
    java.util.Arrays.fill(flies, -1);
  }

  /** How many of the level's computer ships are in play from the start. */
  private static int fromStart(LevelDef level) {
    int n = 0;
    for (EnemyDef enemy : level.enemies()) {
      n += enemy.group().isEmpty() ? 1 : 0;
    }
    return n;
  }

  /**
   * How many slots the computer's ships of a level need: one for each in play from the start, and
   * in the mode Waves as many as the largest wave sends in.
   *
   * @param waves whether the match is of the mode Waves
   */
  static int slots(LevelDef level, boolean waves) {
    int most = 0;
    if (waves) {
      for (WaveDef wave : level.waves()) {
        most = StrictMath.max(most, sentIn(level, wave).size());
      }
    }
    return fromStart(level) + most;
  }

  /**
   * The level's computer ships a wave sends in, group by group, each group in the level's order.
   */
  static List<Integer> sentIn(LevelDef level, WaveDef wave) {
    List<Integer> sent = new ArrayList<>();
    for (String group : wave.groups()) {
      for (int e = 0; e < level.enemies().size(); e++) {
        if (level.enemies().get(e).group().equals(group)) {
          sent.add(e);
        }
      }
    }
    return sent;
  }

  /** The class a computer ship flies, from the match's classes; null when the match lacks it. */
  static ShipDef classOf(EnemyDef enemy, List<ShipDef> classes) {
    for (ShipDef ship : classes) {
      if (ship.id().equals(enemy.ship())) {
        return ship;
      }
    }
    return null;
  }

  /** Puts the level's computer ships that are in play from the start in their slots. */
  void start() {
    int slot = first;
    for (int e = 0; e < level.enemies().size(); e++) {
      if (level.enemies().get(e).group().isEmpty()) {
        bringIn(slot++, e, false);
      }
    }
  }

  /**
   * Sends a wave's ships in, in the waves' slots, each at its place and protected as a ship that
   * comes back is.
   *
   * @return how many came in
   */
  int send(WaveDef wave) {
    List<Integer> sent = sentIn(level, wave);
    for (int k = 0; k < sent.size(); k++) {
      bringIn(first + fixed + k, sent.get(k), true);
    }
    return sent.size();
  }

  /** How many of the waves' slots, of the first {@code used}, have a ship still in the match. */
  int left(int used) {
    int n = 0;
    for (int k = 0; k < used; k++) {
      n += ships.inMatch(first + fixed + k) ? 1 : 0;
    }
    return n;
  }

  private void bringIn(int slot, int enemy, boolean protect) {
    EnemyDef def = level.enemies().get(enemy);
    flies[slot - first] = enemy;
    ships.equip(slot, classOf(def, classes), def.team(), weapons);
    respawns.bringIn(slot, def.x(), def.y(), def.headingDegrees(), protect);
  }

  /** The computer ship a slot flies now or flew last; null for a player's slot or an unused one. */
  EnemyDef flying(int slot) {
    if (slot < first || slot >= first + count || flies[slot - first] < 0) {
      return null;
    }
    return level.enemies().get(flies[slot - first]);
  }

  /** Adds which ship each slot flies to a state sum; nothing when there are no computer slots. */
  long hash(long hash) {
    long h = hash;
    for (int f : flies) {
      h = StateHash.mix(h, f);
    }
    return h;
  }
}
