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

  private final List<String> levelNames;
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
    this.levelNames = List.copyOf(levelNames);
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

  /** Tells whether a duel can start: it takes at least two (FX_R01.04). */
  boolean ready() {
    return players().size() >= 2;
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
    rows.add(new MenuRow("Läge", "Duell", true));
    rows.add(new MenuRow("Bana", levelNames.get(level), true));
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
    rows.add(new MenuRow("Starta", ready() ? "" : "minst två spelare", ready()));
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
      case 0 -> {}
      case 1 -> level = Math.floorMod(level + direction, levelNames.size());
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
