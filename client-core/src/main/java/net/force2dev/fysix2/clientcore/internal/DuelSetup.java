package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.MenuRow;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.MatchSetup;

/**
 * The choices before a match (FX_R16.04): the mode, level, rule set, series, and for each of four
 * players whether a person, a bot of a difficulty level (FX_R12.04) or no one plays, with lives as
 * a handicap (FX_R09.04), the equipment and the bombs carried (FX_R03.07).
 */
public final class DuelSetup {

  /** Who plays a slot. */
  public enum Seat {
    /** A person at the keyboard or a gamepad. */
    PERSON("setup.person"),
    /**
     * A bot: in a duel at the difficulty level chosen for the seat (FX_R12.04), in a race the
     * racing bot.
     */
    BOT("setup.bot"),
    /** No one. */
    NONE("setup.nobody");

    /** The key of the seat's name in the interface's texts. */
    final String key;

    Seat(String key) {
      this.key = key;
    }
  }

  private static final int[] SERIES = {1, 2, 3, 5};
  private static final int MAX_LIVES = 9;

  /** The levels of each mode, duel first, then race (FX_R09.02). */
  private List<List<String>> levelNames;

  /**
   * The mode chosen: 0 for the duel, 1 for the race on time, 2 for the race first to the finish
   * (FX_R09.01.02).
   */
  int mode;

  /** The modes in the order the menu offers them, as the simulation names them. */
  private static final List<String> MODES =
      List.of(MatchSetup.DUEL, MatchSetup.RACE, MatchSetup.RACE_FIRST);

  /** The equipment the ship class carries, and none, in the order the menu offers them. */
  private List<Ability> equipment = List.of(Ability.AFTERBURNER, Ability.BRAKE, Ability.NONE);

  /** The most bombs the ship class carries (FX_R03.06). */
  private int magazine;

  /** Where the player's own levels begin in the duel's list and in the race's. */
  private final int[] ownFrom = {Integer.MAX_VALUE, Integer.MAX_VALUE};

  /**
   * Says where the player's own levels begin in each mode's list; they are marked as the player's.
   *
   * @param duel the first own level among the duel's
   * @param race the first own level among the race's
   */
  void ownFrom(int duel, int race) {
    ownFrom[0] = duel;
    ownFrom[1] = race;
  }

  /** The profiles' names, in order, that a person's seat can choose (FX_R13.09). */
  private List<String> profileNames = List.of();

  /** Each player's profile, or -1 for none: a guest, a bot or no one. */
  private final int[] profile = {-1, -1, -1, -1};

  /**
   * The difficulty levels a bot's seat offers in a duel, easiest first, by their names in the bots'
   * data (FX_R12.04, docs/adr/0063).
   */
  static final List<String> BOT_LEVELS = List.of("easy", "medium", "hard");

  /** Each player's bot level, an index into {@link #BOT_LEVELS}, kept while the seat is a bot. */
  private final int[] botLevel = {0, 0, 0, 0};

  /**
   * The level of the bot that flies a player's seat in a duel.
   *
   * @return the level's name, or null when a person or no one plays the seat, or the bot races
   */
  String botLevelOf(int player) {
    return seats[player] == Seat.BOT && mode == 0 ? BOT_LEVELS.get(botLevel[player]) : null;
  }

  /** The name of the level a bot's seat shows in a duel. */
  private static String botKey(int level) {
    return switch (level) {
      case 0 -> "setup.botEasy";
      case 1 -> "setup.botMedium";
      default -> "setup.botHard";
    };
  }

  /**
   * Offers the profiles a person can play as; a choice no longer offered falls back to a guest.
   *
   * @param names the profiles' names, in order
   */
  void offer(List<String> names) {
    profileNames = List.copyOf(names);
    for (int p = 0; p < profile.length; p++) {
      if (profile[p] >= profileNames.size()) {
        profile[p] = -1;
      }
    }
  }

  /** A player's profile, or -1 for none. */
  int profileOf(int player) {
    return seats[player] == Seat.PERSON ? profile[player] : -1;
  }

  /**
   * The next choice of a seat: a guest, each profile no other seat has, a bot at each level (in a
   * race the one racing bot), no one, and round.
   */
  private void nextSeat(int player, int direction) {
    List<int[]> choices = new ArrayList<>();
    choices.add(new int[] {0, -1});
    for (int i = 0; i < profileNames.size(); i++) {
      boolean free = true;
      for (int other = 0; other < profile.length; other++) {
        free &= other == player || profileOf(other) != i;
      }
      if (free) {
        choices.add(new int[] {0, i});
      }
    }
    if (mode == 0) {
      for (int level = 0; level < BOT_LEVELS.size(); level++) {
        choices.add(new int[] {1, level});
      }
    } else {
      choices.add(new int[] {1, -1});
    }
    choices.add(new int[] {2, -1});
    int kind = seats[player] == Seat.PERSON ? 0 : seats[player] == Seat.BOT ? 1 : 2;
    int which = kind == 0 ? profile[player] : kind == 1 && mode == 0 ? botLevel[player] : -1;
    int at = 0;
    for (int c = 0; c < choices.size(); c++) {
      if (choices.get(c)[0] == kind && choices.get(c)[1] == which) {
        at = c;
      }
    }
    int[] chosen = choices.get(Math.floorMod(at + direction, choices.size()));
    seats[player] = chosen[0] == 0 ? Seat.PERSON : chosen[0] == 1 ? Seat.BOT : Seat.NONE;
    profile[player] = chosen[0] == 0 ? chosen[1] : -1;
    if (chosen[0] == 1 && chosen[1] >= 0) {
      botLevel[player] = chosen[1];
    }
  }

  /** The bombs each player chooses to carry, 0 to the magazine (FX_R03.07). */
  final int[] bombs = new int[4];

  private final List<String> ruleNames;
  private final List<Integer> ruleLives;
  int level;
  int rules;
  private int series;
  final Seat[] seats = {Seat.PERSON, Seat.PERSON, Seat.NONE, Seat.NONE};
  final int[] lives = {3, 3, 3, 3};
  final Ability[] abilities = {
    Ability.AFTERBURNER, Ability.AFTERBURNER, Ability.AFTERBURNER, Ability.AFTERBURNER
  };

  /**
   * Starts with the first level and the first rule set, two people, three lives each.
   *
   * @param levelNames the names of the levels to choose from
   * @param ruleNames the names of the rule sets to choose from, the standard for duel first
   * @param ruleLives the lives each rule set starts every player with, in the same order
   */
  public DuelSetup(List<String> levelNames, List<String> ruleNames, List<Integer> ruleLives) {
    this(levelNames, List.of(), ruleNames, ruleLives);
  }

  /**
   * Starts with the duel on its first level and the first rule set, two people, three lives each.
   *
   * @param duelLevels the names of the levels for a duel
   * @param raceLevels the names of the levels for a race; empty when the game has none
   * @param ruleNames the names of the rule sets to choose from, the standard for duel first
   * @param ruleLives the lives each rule set starts every player with, in the same order
   */
  public DuelSetup(
      List<String> duelLevels,
      List<String> raceLevels,
      List<String> ruleNames,
      List<Integer> ruleLives) {
    this.levelNames = List.of(List.copyOf(duelLevels), List.copyOf(raceLevels));
    this.ruleNames = List.copyOf(ruleNames);
    this.ruleLives = List.copyOf(ruleLives);
    java.util.Arrays.fill(lives, ruleLives.get(0));
  }

  /** The number of wins that takes the series; 1 for a single match. */
  int winsNeeded() {
    return SERIES[series];
  }

  /** The slots that play, in order. */
  List<Integer> players() {
    List<Integer> players = new ArrayList<>();
    for (int i = 0; i < seats.length; i++) {
      if (seats[i] != Seat.NONE) {
        players.add(i);
      }
    }
    return players;
  }

  /** The mode chosen, as the simulation names it. */
  String modeName() {
    return MODES.get(mode);
  }

  /**
   * Offers new lists of levels, as when the player has saved a level of their own, and keeps the
   * other choices; the level chosen stays chosen where it still is.
   *
   * @param duelLevels the names of the levels for a duel
   * @param raceLevels the names of the levels for a race
   */
  void relist(List<String> duelLevels, List<String> raceLevels) {
    String chosen = levels().get(level);
    levelNames = List.of(List.copyOf(duelLevels), List.copyOf(raceLevels));
    int at = levels().indexOf(chosen);
    level = at >= 0 ? at : Math.min(level, levels().size() - 1);
  }

  /** The levels of the mode chosen: those of the duel, or those made for races. */
  private List<String> levels() {
    return levelNames.get(mode == 0 ? 0 : 1);
  }

  /**
   * Offers what a ship class can carry: its pieces of equipment and none, and from none to its
   * magazine of bombs; every player starts with a full magazine (FX_R03.06, FX_R03.07).
   *
   * @param ship the class every player flies
   */
  void carry(ShipDef ship) {
    List<Ability> carried = new ArrayList<>();
    for (Ability ability : Ability.values()) {
      if (ability != Ability.NONE && ship.equipment().containsKey(ability.item())) {
        carried.add(ability);
      }
    }
    carried.add(Ability.NONE);
    equipment = List.copyOf(carried);
    magazine = ship.magazine("bomb");
    java.util.Arrays.fill(bombs, magazine);
    for (int i = 0; i < abilities.length; i++) {
      if (!equipment.contains(abilities[i])) {
        abilities[i] = equipment.get(0);
      }
    }
  }

  /** Tells whether the match can start: a duel takes at least two (FX_R01.04), a race one. */
  boolean ready() {
    return players().size() >= (mode == 0 ? 2 : 1);
  }

  /** How far the rows of a player's lives and ship stand in under the player's row. */
  private static final String INDENT = "   ";

  /**
   * The rows of the menu, in the language in force; the last starts the duel.
   *
   * @param texts the interface's texts
   * @return the rows
   */
  public List<MenuRow> rows(Texts texts) {
    List<MenuRow> rows = new ArrayList<>();
    rows.add(
        new MenuRow(
            texts.get("setup.mode"),
            texts.get(
                switch (mode) {
                  case 0 -> "setup.duel";
                  case 1 -> "setup.race";
                  default -> "setup.raceFirst";
                }),
            !levelNames.get(1).isEmpty()));
    String levelName = levels().get(level);
    rows.add(
        new MenuRow(
            texts.get("setup.level"),
            level >= ownFrom[mode == 0 ? 0 : 1]
                ? texts.format("setup.ownLevel", levelName)
                : levelName,
            true));
    rows.add(new MenuRow(texts.get("setup.rules"), ruleNames.get(rules), true));
    rows.add(
        new MenuRow(
            texts.get("setup.series"),
            winsNeeded() == 1
                ? texts.get("setup.oneMatch")
                : texts.format("setup.firstTo", winsNeeded()),
            true));
    for (int i = 0; i < seats.length; i++) {
      rows.add(
          new MenuRow(
              texts.format("player.name", i + 1),
              profileOf(i) >= 0
                  ? profileNames.get(profileOf(i))
                  : botLevelOf(i) != null
                      ? texts.get(botKey(botLevel[i]))
                      : texts.get(seats[i].key),
              true));
      boolean plays = seats[i] != Seat.NONE;
      rows.add(
          new MenuRow(
              INDENT + texts.get("setup.lives"), plays ? Integer.toString(lives[i]) : "", plays));
      String ship =
          texts.get(
              switch (abilities[i]) {
                case AFTERBURNER -> "setup.afterburner";
                case BRAKE -> "setup.brake";
                case NONE -> "setup.noEquipment";
              });
      rows.add(new MenuRow(INDENT + texts.get("setup.ship"), plays ? ship : "", plays));
      boolean armed = plays && magazine > 0;
      rows.add(
          new MenuRow(
              INDENT + texts.get("setup.bombs"), armed ? Integer.toString(bombs[i]) : "", armed));
    }
    String missing = mode == 0 ? texts.get("setup.needTwo") : texts.get("setup.needOne");
    rows.add(new MenuRow(texts.get("setup.start"), ready() ? "" : missing, ready()));
    return rows;
  }

  /** The rows each player has: who plays, lives, equipment, bombs. */
  private static final int PER_PLAYER = 4;

  /** The index of the row that starts the duel. */
  int startRow() {
    return 4 + seats.length * PER_PLAYER;
  }

  /**
   * Changes the choice on a row.
   *
   * @param row the row
   * @param direction +1 for the next choice, -1 for the previous
   */
  public void change(int row, int direction) {
    switch (row) {
      case 0 -> {
        // The race is offered only when a level is made for it (FX_R09.02).
        if (!levelNames.get(1).isEmpty()) {
          int before = mode;
          mode = Math.floorMod(mode + direction, MODES.size());
          if ((before == 0) != (mode == 0)) {
            level = 0;
          }
        }
      }
      case 1 -> level = Math.floorMod(level + direction, levels().size());
      case 2 -> {
        // A new rule set gives every player its lives; a handicap is set after it (FX_R09.10).
        rules = Math.floorMod(rules + direction, ruleNames.size());
        java.util.Arrays.fill(lives, ruleLives.get(rules));
      }
      case 3 -> series = Math.floorMod(series + direction, SERIES.length);
      default -> {
        int player = (row - 4) / PER_PLAYER;
        if (player >= seats.length) {
          return;
        }
        switch ((row - 4) % PER_PLAYER) {
          case 0 -> nextSeat(player, direction);
          case 1 -> lives[player] = Math.floorMod(lives[player] - 1 + direction, MAX_LIVES) + 1;
          case 2 ->
              abilities[player] =
                  equipment.get(
                      Math.floorMod(
                          equipment.indexOf(abilities[player]) + direction, equipment.size()));
          default -> bombs[player] = Math.floorMod(bombs[player] + direction, magazine + 1);
        }
      }
    }
  }
}
