package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.MenuRow;
import net.force2dev.fysix2.sim.api.Ability;

/**
 * The choices before a duel (FX_R16.04): level, rule set, series, and for each of four players
 * whether a person, a bot or no one plays, with lives as a handicap (FX_R09.04) and equipment.
 */
public final class DuelSetup {

  /** Who plays a slot. */
  public enum Seat {
    /** A person at the keyboard or a gamepad. */
    PERSON("setup.person"),
    /** The simple bot (FX_R12.13). */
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
  private final List<List<String>> levelNames;

  /** The mode chosen: 0 for the duel, 1 for the race. */
  int mode;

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
    return GameData.MODES.get(mode);
  }

  /** Tells whether the match can start: a duel takes at least two (FX_R01.04), a race one. */
  boolean ready() {
    return players().size() >= (mode == 0 ? 2 : 1);
  }

  private static final List<Seat> SEATS = List.of(Seat.PERSON, Seat.BOT, Seat.NONE);

  private static Seat next(Seat seat, int direction) {
    return SEATS.get(Math.floorMod(SEATS.indexOf(seat) + direction, SEATS.size()));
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
            mode == 0 ? texts.get("setup.duel") : texts.get("setup.race"),
            !levelNames.get(1).isEmpty()));
    rows.add(new MenuRow(texts.get("setup.level"), levelNames.get(mode).get(level), true));
    rows.add(new MenuRow(texts.get("setup.rules"), ruleNames.get(rules), true));
    rows.add(
        new MenuRow(
            texts.get("setup.series"),
            winsNeeded() == 1
                ? texts.get("setup.oneMatch")
                : texts.format("setup.firstTo", winsNeeded()),
            true));
    for (int i = 0; i < seats.length; i++) {
      rows.add(new MenuRow(texts.format("player.name", i + 1), texts.get(seats[i].key), true));
      boolean plays = seats[i] != Seat.NONE;
      rows.add(
          new MenuRow(
              INDENT + texts.get("setup.lives"), plays ? Integer.toString(lives[i]) : "", plays));
      String ship =
          abilities[i] == Ability.AFTERBURNER
              ? texts.get("setup.afterburner")
              : texts.get("setup.brake");
      rows.add(new MenuRow(INDENT + texts.get("setup.ship"), plays ? ship : "", plays));
    }
    String missing = mode == 0 ? texts.get("setup.needTwo") : texts.get("setup.needOne");
    rows.add(new MenuRow(texts.get("setup.start"), ready() ? "" : missing, ready()));
    return rows;
  }

  /** The index of the row that starts the duel. */
  int startRow() {
    return 4 + seats.length * 3;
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
          mode = 1 - mode;
          level = 0;
        }
      }
      case 1 -> level = Math.floorMod(level + direction, levelNames.get(mode).size());
      case 2 -> {
        // A new rule set gives every player its lives; a handicap is set after it (FX_R09.10).
        rules = Math.floorMod(rules + direction, ruleNames.size());
        java.util.Arrays.fill(lives, ruleLives.get(rules));
      }
      case 3 -> series = Math.floorMod(series + direction, SERIES.length);
      default -> {
        int player = (row - 4) / 3;
        if (player >= seats.length) {
          return;
        }
        switch ((row - 4) % 3) {
          case 0 -> seats[player] = next(seats[player], direction);
          case 1 -> lives[player] = Math.floorMod(lives[player] - 1 + direction, MAX_LIVES) + 1;
          default ->
              abilities[player] =
                  abilities[player] == Ability.AFTERBURNER ? Ability.BRAKE : Ability.AFTERBURNER;
        }
      }
    }
  }
}
