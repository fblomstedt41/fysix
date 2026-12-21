package net.force2dev.fysix2.sim.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.MotherShipDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WaveDef;
import net.force2dev.fysix2.format.api.WeaponDef;

/**
 * The slots of the ships the computer flies (FX_R12.06, FX_R12.07). They come after the players':
 * first one for each of the level's computer ships in play from the start, then, in the mode Waves,
 * as many as the largest wave sends in, which each wave fills anew, and in a mission one for each
 * ship of the groups its events send in (FX_R10.04.23), and last, for each of the level's mother
 * ships in the level's order, as many as it has fighters in play at once (docs/adr/0084). Which of
 * the level's ships a slot flies is what the bots read to know their class and their task; the
 * simulation itself flies nothing. A fighter a mother ship launches is no ship of the level: its
 * slot flies one made for it, that hunts.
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

  /** How many slots the waves have; the mission's groups' slots come after them. */
  private final int waveSlots;

  /** The groups a mission sends in, in the order the mission first names them. */
  private final List<String> groups;

  /** How many slots there are in all. */
  final int count;

  /** The index in the level's computer ships of the ship each slot flies, or -1 for none yet. */
  private final int[] flies;

  /** What a mother ship's launched fighter in each slot is; null for every other slot. */
  private final EnemyDef[] launched;

  /** The first of each mother ship's slots, in the level's order. */
  private final int[] motherFirst;

  Computers(
      LevelDef level,
      Ships ships,
      Respawns respawns,
      int players,
      boolean waves,
      List<String> groups,
      List<ShipDef> classes,
      List<WeaponDef> weapons,
      boolean withMotherShips) {
    this.level = level;
    this.ships = ships;
    this.respawns = respawns;
    this.classes = classes;
    this.weapons = weapons;
    this.groups = List.copyOf(groups);
    this.first = players;
    this.fixed = fromStart(level);
    this.waveSlots = waves ? largestWave(level) : 0;
    List<ShipDef> motherClasses = withMotherShips ? classes : List.of();
    this.count = slots(level, waves, groups, motherClasses);
    this.flies = new int[count];
    java.util.Arrays.fill(flies, -1);
    this.launched = new EnemyDef[count];
    this.motherFirst = new int[level.motherShips().size()];
    int slot = first + slots(level, waves, groups);
    for (int m = 0; m < motherFirst.length; m++) {
      motherFirst[m] = slot;
      slot += launchSlots(level.motherShips().get(m), motherClasses);
    }
  }

  /**
   * How many slots a mother ship's fighters take: as many as it has in play at once; none when the
   * match lacks its class.
   */
  static int launchSlots(MotherShipDef mother, List<ShipDef> classes) {
    for (ShipDef ship : classes) {
      if (ship.id().equals(mother.ship()) && ship.mother() != null) {
        return ship.mother().launchMost();
      }
    }
    return 0;
  }

  /**
   * How many slots the computer's ships of a level need, with the mother ships' fighters: those of
   * {@link #slots(LevelDef, boolean, List)}, then each mother ship's in the level's order.
   *
   * @param classes the match's ship classes, which hold the mother ships'
   */
  static int slots(LevelDef level, boolean waves, List<String> groups, List<ShipDef> classes) {
    int n = slots(level, waves, groups);
    for (MotherShipDef mother : level.motherShips()) {
      n += launchSlots(mother, classes);
    }
    return n;
  }

  /** The match's ship classes, which a mother ship's fighters fly. */
  List<ShipDef> classes() {
    return classes;
  }

  /** The first of a mother ship's slots for its fighters. */
  int motherSlot(int mother) {
    return motherFirst[mother];
  }

  /**
   * Puts a fighter a mother ship launches in a slot of the mother ship (docs/adr/0084),
   * unprotected: it is launched into the fight.
   *
   * @param fighter what it is: its class, team and place, and the behaviour hunt
   */
  void launch(int slot, EnemyDef fighter) {
    flies[slot - first] = -1;
    launched[slot - first] = fighter;
    ships.equip(slot, classOf(fighter, classes), fighter.team(), weapons);
    respawns.bringIn(slot, fighter.x(), fighter.y(), fighter.headingDegrees(), false);
  }

  /** How many of the level's computer ships are in play from the start. */
  private static int fromStart(LevelDef level) {
    int n = 0;
    for (EnemyDef enemy : level.enemies()) {
      n += enemy.group().isEmpty() ? 1 : 0;
    }
    return n;
  }

  private static int largestWave(LevelDef level) {
    int most = 0;
    for (WaveDef wave : level.waves()) {
      most = StrictMath.max(most, sentIn(level, wave).size());
    }
    return most;
  }

  /** How many of the level's computer ships are of a group. */
  private static int ofGroup(LevelDef level, String group) {
    int n = 0;
    for (EnemyDef enemy : level.enemies()) {
      n += enemy.group().equals(group) ? 1 : 0;
    }
    return n;
  }

  /**
   * How many slots the computer's ships of a level need: one for each in play from the start, in
   * the mode Waves as many as the largest wave sends in, and one for each ship of the groups a
   * mission sends in.
   *
   * @param waves whether the match is of the mode Waves
   * @param groups the groups a mission sends in; empty for a match that is no mission
   */
  static int slots(LevelDef level, boolean waves, List<String> groups) {
    int n = fromStart(level) + (waves ? largestWave(level) : 0);
    for (String group : groups) {
      n += ofGroup(level, group);
    }
    return n;
  }

  /**
   * The groups a mission's events send in, each once, in the order the mission first names them
   * (FX_R10.04.23).
   */
  static List<String> groupsOf(MissionDef mission) {
    List<String> groups = new ArrayList<>();
    if (mission == null) {
      return groups;
    }
    for (MissionDef.Event event : mission.events()) {
      for (MissionDef.Action action : event.actions()) {
        if (MissionDef.Action.SEND.equals(action.type()) && !groups.contains(action.name())) {
          groups.add(action.name());
        }
      }
    }
    return groups;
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

  /**
   * Sends a group in for a mission (FX_R10.04.23): each of its ships not in play comes in at its
   * place, protected as a ship that comes back is, in the group's own slots. A ship of the group
   * still in play stays where it is.
   */
  void send(String group) {
    int g = groups.indexOf(group);
    if (g < 0) {
      return;
    }
    int slot = first + fixed + waveSlots;
    for (int k = 0; k < g; k++) {
      slot += ofGroup(level, groups.get(k));
    }
    for (int e = 0; e < level.enemies().size(); e++) {
      if (level.enemies().get(e).group().equals(group)) {
        if (ships.destroyed[slot]) {
          bringIn(slot, e, true);
        }
        slot++;
      }
    }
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
    launched[slot - first] = null;
    ships.equip(slot, classOf(def, classes), def.team(), weapons);
    respawns.bringIn(slot, def.x(), def.y(), def.headingDegrees(), protect);
  }

  /** The computer ship a slot flies now or flew last; null for a player's slot or an unused one. */
  EnemyDef flying(int slot) {
    if (slot < first || slot >= first + count) {
      return null;
    }
    if (launched[slot - first] != null) {
      return launched[slot - first];
    }
    if (flies[slot - first] < 0) {
      return null;
    }
    return level.enemies().get(flies[slot - first]);
  }

  /**
   * The slot that flies, or last flew, one of the level's computer ships.
   *
   * @param enemy the ship's index among the level's computer ships
   * @return the slot, or -1 when no slot has flown it
   */
  int slotOf(int enemy) {
    for (int k = 0; k < count; k++) {
      if (flies[k] == enemy) {
        return first + k;
      }
    }
    return -1;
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
