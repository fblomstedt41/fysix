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
    PERSON("människa"),
    /** The simple bot (FX_R12.13). */
    BOT("bot"),
    /** No one. */
    NONE("ingen");

    final String label;

    Seat(String label) {
      this.label = label;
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

  /**
   * The rows of the menu; the last starts the duel.
   *
   * @return the rows
   */
  public List<MenuRow> rows() {
    List<MenuRow> rows = new ArrayList<>();
    rows.add(new MenuRow("Läge", mode == 0 ? "Duell" : "Lopp", !levelNames.get(1).isEmpty()));
    rows.add(new MenuRow("Bana", levelNames.get(mode).get(level), true));
    rows.add(new MenuRow("Regler", ruleNames.get(rules), true));
    rows.add(
        new MenuRow("Serie", winsNeeded() == 1 ? "en match" : "först till " + winsNeeded(), true));
    for (int i = 0; i < seats.length; i++) {
      rows.add(new MenuRow("Spelare " + (i + 1), seats[i].label, true));
      boolean plays = seats[i] != Seat.NONE;
      rows.add(new MenuRow("   liv", plays ? Integer.toString(lives[i]) : "", plays));
      rows.add(
          new MenuRow(
              "   skepp och utrustning",
              plays
                  ? "jagare, " + (abilities[i] == Ability.AFTERBURNER ? "efterbrännare" : "broms")
                  : "",
              plays));
    }
    rows.add(
        new MenuRow(
            "Starta",
            ready() ? "" : mode == 0 ? "minst två spelare" : "minst en spelare",
            ready()));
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
