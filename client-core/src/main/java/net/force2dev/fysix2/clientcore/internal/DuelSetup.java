package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.MenuGroup;
import net.force2dev.fysix2.clientcore.api.MenuRow;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.MatchSetup;

/**
 * The choices before a match (FX_R16.04): the mode, level, rule set, series, and for each of four
 * players whether a person, a bot of a difficulty level (FX_R12.04) or no one plays, with lives as
 * a handicap (FX_R09.04), the ship class and its equipment, every class open from the start
 * (FX_R03.04, FX_R13.10), and the rounds of its second weapon carried (FX_R03.07). In the mode
 * Waves (FX_R09.01.04) the players fly together, and the row of the series chooses how hard the
 * computer's ships fly instead: a mode of one match. In the mode Mission (FX_R09.01.03) the seats
 * that play fly one of the game's missions together, as many as the row of players chooses, at most
 * as many as the mission's level has start points and four (FX_R09.12, docs/adr/0086), each with
 * what the mission starts the players with and its own keys; the row of difficulty chooses the
 * level of difficulty (docs/adr/0067); the rule set is the one a mission is flown under, shown and
 * not chosen (docs/adr/0078).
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

  /** The levels of each mode: duel, race and waves (FX_R09.02), and the missions. */
  private List<List<String>> levelNames;

  /**
   * The mode chosen: 0 for the duel, 1 for the race on time, 2 for the race first to the finish
   * (FX_R09.01.02), 3 for the waves (FX_R09.01.04), 4 for a mission (FX_R09.01.03).
   */
  int mode;

  /** The modes in the order the menu offers them, as the simulation names them. */
  private static final List<String> MODES =
      List.of(
          MatchSetup.DUEL,
          MatchSetup.RACE,
          MatchSetup.RACE_FIRST,
          MatchSetup.WAVES,
          MatchSetup.MISSION,
          MatchSetup.BATTLE,
          MatchSetup.FLAG,
          MatchSetup.COLLECT,
          MatchSetup.BALL,
          MatchSetup.HOLD);

  /** A mode's place in the menu, by the simulation's name of it; -1 for none. */
  static int modeIndex(String name) {
    return MODES.indexOf(name);
  }

  /** The first of the team modes of W8 among {@link #MODES} (docs/adr/0081). */
  private static final int FIRST_TEAM = 5;

  /** The seats the menu shows: four players at one computer (FX_R16.04). */
  static final int SEATS = 4;

  /**
   * The places of a match: the four seats, and in a team mode as many places after them as the
   * sixteen of Strid need when the seats are empty, flown by bots (FX_R09.01.05, FX_R09.09).
   */
  static final int PLACES = SEATS + 16;

  /**
   * The limits of points each team mode offers, in the order of the team modes among {@link
   * #MODES}; 0 for none, when the most points win. Each mode's are scaled to how it scores, so that
   * a match of the default length is decided by play and not over seconds after the first arrival
   * (docs/adr/0094): a kill, a capture or a goal is one point and comes seldom; Samlarkamp scores a
   * point a crystal brought home, and Håll zonen a point a second a team holds a zone alone. They
   * are the menu's choices, as {@link #MINUTES} and {@link #SERIES} are.
   */
  private static final int[][] GOALS = {
    {0, 3, 5, 10}, // Strid
    {0, 3, 5, 10}, // Erövra flaggan
    {0, 10, 20, 30}, // Samlarkamp
    {0, 3, 5, 10}, // Boll
    {0, 30, 60, 100} // Håll zonen
  };

  /**
   * Each team mode's limit of points before one is chosen, an index into its {@link #GOALS}: first
   * to 3 in Strid, Erövra flaggan and Boll, to 20 in Samlarkamp and to 60 in Håll zonen.
   */
  private static final int[] DEFAULT_GOAL = {1, 1, 2, 1, 2};

  /** The lengths of a match of a team mode it offers, in minutes (FX_R09.03). */
  private static final int[] MINUTES = {2, 3, 5, 10};

  /** The limit of points chosen in each team mode, an index into its {@link #GOALS}. */
  private final int[] goal = DEFAULT_GOAL.clone();

  /** The length chosen, an index into {@link #MINUTES}. */
  private int minutes = 1;

  /** How many ships a match of a team mode has, the seats' and the bots' (FX_R09.09). */
  private int shipCount = 4;

  /** Whether a mode that may be played alone or in teams is played in two teams. */
  private boolean inTeams = true;

  /** Tells whether the mode chosen is a team mode of W8. */
  boolean teamMode() {
    return mode >= FIRST_TEAM;
  }

  /** The most ships the mode chosen has: eight in Samlarkamp and Håll zonen, else sixteen. */
  private int mostShips() {
    return MatchSetup.COLLECT.equals(modeName()) || MatchSetup.HOLD.equals(modeName()) ? 8 : 16;
  }

  /** Whether the mode chosen is always played in two teams: Erövra flaggan and Boll. */
  private boolean twoTeamsOnly() {
    return MatchSetup.FLAG.equals(modeName()) || MatchSetup.BALL.equals(modeName());
  }

  /** Whether the match is played in two teams. */
  boolean inTeams() {
    return twoTeamsOnly() || inTeams;
  }

  /**
   * The team of a match's place, by its order among {@link #players}: in two teams every other,
   * else each its own.
   */
  int teamOf(int place) {
    return inTeams() ? place % 2 : place;
  }

  /** The limit of points chosen; 0 for none. */
  int scoreLimit() {
    return teamMode() ? GOALS[mode - FIRST_TEAM][goal[mode - FIRST_TEAM]] : 0;
  }

  /** The length of a match of a team mode, in seconds. */
  double seconds() {
    return MINUTES[minutes] * 60.0;
  }

  /** The mode Waves, by its place among {@link #MODES}. */
  private static final int WAVES = 3;

  /** The mode Mission, by its place among {@link #MODES}. */
  private static final int MISSION = 4;

  /** How hard the computer's ships fly in the mode Waves: an index into {@link #BOT_LEVELS}. */
  private int enemyLevel = 1;

  /**
   * The difficulty level the computer's ships fly at (FX_R12.04, FX_R12.06): chosen in the mode
   * Waves, and medium elsewhere, as on a level a player has built.
   *
   * @return the level's name in the bots' data
   */
  String enemyLevel() {
    return BOT_LEVELS.get(mode == WAVES || mode == MISSION ? enemyLevel : 1);
  }

  /**
   * The level of difficulty a mission is played at (FX_R10.04.19): the same choice as how hard the
   * computer's ships fly.
   *
   * @return easy, medium or hard
   */
  String difficulty() {
    return BOT_LEVELS.get(enemyLevel);
  }

  /** Tells whether the mode chosen is a mission. */
  boolean mission() {
    return mode == MISSION;
  }

  /**
   * A choice of the row of the ship: a class, by its place, and a piece of equipment it carries.
   */
  private record Loadout(int ship, Ability ability) {}

  /**
   * What the row of the ship offers, in order: for each class, each piece of equipment it carries
   * and then none (docs/adr/0080).
   */
  private List<Loadout> loadouts =
      List.of(
          new Loadout(0, Ability.AFTERBURNER),
          new Loadout(0, Ability.BRAKE),
          new Loadout(0, Ability.NONE));

  /** The classes a player may fly, in the order the menu offers them; the fighter first. */
  private List<ShipDef> classes = List.of();

  /**
   * Where the player's own levels begin in the duel's list, the race's, the waves' and the
   * missions'.
   */
  private final int[] ownFrom = {
    Integer.MAX_VALUE,
    Integer.MAX_VALUE,
    Integer.MAX_VALUE,
    Integer.MAX_VALUE,
    Integer.MAX_VALUE,
    Integer.MAX_VALUE,
    Integer.MAX_VALUE,
    Integer.MAX_VALUE,
    Integer.MAX_VALUE
  };

  /**
   * Says where the player's own levels begin in each mode's list; they are marked as the player's.
   *
   * @param duel the first own level among the duel's
   * @param race the first own level among the race's
   */
  void ownFrom(int duel, int race) {
    ownFrom(duel, race, Integer.MAX_VALUE);
  }

  /**
   * Says where the player's own levels begin in each mode's list; they are marked as the player's.
   *
   * @param duel the first own level among the duel's
   * @param race the first own level among the race's
   * @param waves the first own level among those of the waves
   */
  void ownFrom(int duel, int race, int waves) {
    ownFrom[0] = duel;
    ownFrom[1] = race;
    ownFrom[2] = waves;
  }

  /** The profiles' names, in order, that a person's seat can choose (FX_R13.09). */
  private List<String> profileNames = List.of();

  /** Each place's profile, or -1 for none: a guest, a bot or no one. */
  private final int[] profile = filled(-1);

  private static int[] filled(int value) {
    int[] all = new int[PLACES];
    java.util.Arrays.fill(all, value);
    return all;
  }

  /**
   * The difficulty levels a bot's seat offers in a duel, easiest first, by their names in the bots'
   * data (FX_R12.04, docs/adr/0063).
   */
  static final List<String> BOT_LEVELS = List.of("easy", "medium", "hard");

  /** Each player's bot level, an index into {@link #BOT_LEVELS}, kept while the seat is a bot. */
  private final int[] botLevel = filled(1);

  /**
   * The level of the bot that flies a player's seat in a duel.
   *
   * @return the level's name, or null when a person or no one plays the seat, or the bot races
   */
  String botLevelOf(int player) {
    return seats[player] == Seat.BOT && fights() ? BOT_LEVELS.get(botLevel[player]) : null;
  }

  /**
   * Tells whether the mode is fought, where a bot's seat has a level: the duel, the waves and the
   * team modes.
   */
  private boolean fights() {
    return mode == 0 || mode == WAVES || teamMode();
  }

  /**
   * The name of the bot of each seat (FX_R12.09, docs/adr/0082): the named opponents in order, seat
   * by seat, unless a tournament's match seats one of its own.
   */
  private final String[] botNames = new String[SEATS];

  /**
   * The named opponents in the order the bots of a team mode's free places take them (docs/adr/
   * 0085, 0096); empty when the bots have no names.
   */
  private List<String> named = List.of();

  /**
   * Names the bot of each seat by the named opponents, in order; the bots of a team mode's free
   * places take the names no seat's bot has, in the team order.
   *
   * @param names the named opponents' names, at least one per seat
   * @param teamOrder the same names in the order a team mode's free places take them: since the
   *     teams alternate by place, the order deals the opponents to the two teams (docs/adr/0096)
   */
  void nameBots(List<String> names, List<String> teamOrder) {
    named = List.copyOf(teamOrder);
    for (int p = 0; p < SEATS; p++) {
      botNames[p] = names.get(p);
    }
  }

  /**
   * The name of the bot that flies a place (FX_R12.09). A seat's is the named opponent of the seat.
   * A team mode's free places take, in order, the named opponents no seat's bot is, in the data's
   * team order (docs/adr/0096); with every name taken they begin the list again, each name with its
   * number, as "Ada 2" (docs/adr/0085).
   *
   * @param player the place
   * @return the name, or null when no bot flies it, or the bots have no names
   */
  String botNameOf(int player) {
    if (seats[player] != Seat.BOT) {
      return null;
    }
    if (player < SEATS) {
      return botNames[player];
    }
    if (named.isEmpty()) {
      return null;
    }
    int k = freeName(player);
    String name = named.get(k % named.size());
    return k < named.size() ? name : name + " " + (k / named.size() + 1);
  }

  /**
   * The named opponent whose personality the bot of a place flies with: the one its name is, a
   * number after it or not (FX_R12.09, docs/adr/0085).
   *
   * @param player the place
   * @return the named opponent's name, or null when no bot flies it, or the bots have no names
   */
  String botPersonalityOf(int player) {
    if (player < SEATS || botNameOf(player) == null) {
      return botNameOf(player);
    }
    return named.get(freeName(player) % named.size());
  }

  /**
   * Which name a free place's bot takes: its place in the team order said over and over, the first
   * time without numbers, skipping the names the seats' bots have.
   */
  private int freeName(int player) {
    List<String> taken = new ArrayList<>();
    for (int p = 0; p < SEATS; p++) {
      if (seats[p] == Seat.BOT && botNames[p] != null) {
        taken.add(botNames[p]);
      }
    }
    int place = SEATS;
    for (int k = 0; ; k++) {
      if (!taken.contains(named.get(k % named.size())) || k >= named.size()) {
        if (place == player) {
          return k;
        }
        place++;
      }
    }
  }

  /** What a bot's seat shows: its name and level in a duel, its name in a race (FX_R12.09). */
  private String botLabel(int player, Texts texts) {
    String level =
        texts.get(
            switch (botLevel[player]) {
              case 0 -> "setup.difficultyEasy";
              case 1 -> "setup.difficultyMedium";
              default -> "setup.difficultyHard";
            });
    return fights()
        ? texts.format("setup.botNamed", botNames[player], level)
        : texts.format("setup.botRacer", botNames[player]);
  }

  /**
   * Sets up one match of a tournament (FX_R13.07, docs/adr/0082): a duel of one match on its level
   * and rule set, between its two entrants in the first two seats, each in the first class with its
   * first piece of equipment and a full magazine, with the rule set's lives; the other seats are
   * empty.
   *
   * @param level the level, by its place among the duel's
   * @param rules the rule set, by its place
   * @param entrants for each of the two seats: a person, or a bot
   * @param profiles for each seat a person flies, the profile's place, or -1 for a guest
   * @param bots for each seat a bot flies, its name
   * @param botLevel the bots' difficulty level, by its place among {@link #BOT_LEVELS}
   */
  void tournamentMatch(
      int level, int rules, Seat[] entrants, int[] profiles, String[] bots, int botLevel) {
    mode = 0;
    this.level = level;
    this.rules = rules;
    series = 0;
    java.util.Arrays.fill(lives, ruleLives.get(rules));
    for (int p = 0; p < SEATS; p++) {
      seats[p] = p < entrants.length ? entrants[p] : Seat.NONE;
      profile[p] = p < entrants.length ? profiles[p] : -1;
      this.botLevel[p] = botLevel;
      if (p < entrants.length && bots[p] != null) {
        botNames[p] = bots[p];
      }
      ships[p] = loadouts.get(0).ship();
      abilities[p] = loadouts.get(0).ability();
      this.bombs[p] = magazine(p);
    }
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
    if (fights()) {
      for (int level = 0; level < BOT_LEVELS.size(); level++) {
        choices.add(new int[] {1, level});
      }
    } else {
      choices.add(new int[] {1, -1});
    }
    choices.add(new int[] {2, -1});
    int kind = seats[player] == Seat.PERSON ? 0 : seats[player] == Seat.BOT ? 1 : 2;
    int which = kind == 0 ? profile[player] : kind == 1 && fights() ? botLevel[player] : -1;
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

  /**
   * The rounds of the second weapon each place chooses to carry, such as the fighter's bombs, 0 to
   * the class's magazine (FX_R03.07).
   */
  final int[] bombs = new int[PLACES];

  /**
   * The class each place flies, by its place among the classes offered (FX_R03.04). The places
   * after the seats, which bots fill in a team mode, keep the first: the fighter (docs/adr/0083).
   */
  final int[] ships = new int[PLACES];

  private final List<String> ruleNames;
  private final List<Integer> ruleLives;
  int level;

  /** The rule set chosen for the modes that have a choice of one: every mode but Mission. */
  private int rules;

  /** The rule set a mission is flown under (docs/adr/0078), by its place among the rule sets. */
  private int missionRules;

  /** How many players fly a mission together, as the row of players chooses (FX_R09.12). */
  private int missionPlayers = 1;

  /** The most players each mission takes, by its place among the missions; one when not told. */
  private List<Integer> missionMost = List.of();

  /**
   * Says how many players each mission takes together: as many as its level has start points, at
   * most four (FX_R09.12, docs/adr/0086).
   *
   * @param most the most players of each mission, in the order of the missions
   */
  void missionPlayers(List<Integer> most) {
    missionMost = List.copyOf(most);
    missionPlayers = Math.min(missionPlayers, mostMissionPlayers());
  }

  /** The most players the mission chosen takes. */
  private int mostMissionPlayers() {
    return mode == MISSION && level < missionMost.size() ? missionMost.get(level) : 1;
  }

  /** How many players the row of players chooses for the mission chosen (FX_R09.12). */
  int missionPlayers() {
    return Math.min(missionPlayers, mostMissionPlayers());
  }

  /**
   * Says which rule set a mission is flown under. A mission is built for one rule set, so the mode
   * Mission has no choice of it: the row shows it and cannot be changed (docs/adr/0078).
   *
   * @param rules the rule set's place among those the setup was given
   */
  void missionRules(int rules) {
    missionRules = rules;
  }

  /**
   * The rule set the match is played under: the one chosen, or in the mode Mission the mission's.
   *
   * @return its place among the rule sets the setup was given
   */
  int ruleSet() {
    return mode == MISSION ? missionRules : rules;
  }

  private int series;

  /** Who plays each place: the four seats the menu shows, and the bots of the places after. */
  final Seat[] seats = seats();

  final int[] lives = filled(3);
  final Ability[] abilities = abilities();

  private static Seat[] seats() {
    Seat[] all = new Seat[PLACES];
    java.util.Arrays.fill(all, Seat.BOT);
    all[0] = Seat.PERSON;
    all[1] = Seat.PERSON;
    all[2] = Seat.NONE;
    all[3] = Seat.NONE;
    return all;
  }

  private static Ability[] abilities() {
    Ability[] all = new Ability[PLACES];
    java.util.Arrays.fill(all, Ability.AFTERBURNER);
    return all;
  }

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
    this(duelLevels, raceLevels, List.of(), ruleNames, ruleLives);
  }

  /**
   * Starts with the duel on its first level and the first rule set, two people, three lives each.
   *
   * @param duelLevels the names of the levels for a duel
   * @param raceLevels the names of the levels for a race; empty when the game has none
   * @param wavesLevels the names of the levels for the waves; empty when the game has none
   * @param ruleNames the names of the rule sets to choose from, the standard for duel first
   * @param ruleLives the lives each rule set starts every player with, in the same order
   */
  public DuelSetup(
      List<String> duelLevels,
      List<String> raceLevels,
      List<String> wavesLevels,
      List<String> ruleNames,
      List<Integer> ruleLives) {
    this(duelLevels, raceLevels, wavesLevels, List.of(), ruleNames, ruleLives);
  }

  /**
   * Starts with the duel on its first level and the first rule set, two people, three lives each.
   *
   * @param duelLevels the names of the levels for a duel
   * @param raceLevels the names of the levels for a race; empty when the game has none
   * @param wavesLevels the names of the levels for the waves; empty when the game has none
   * @param missions the names of the missions; empty when the game has none
   * @param ruleNames the names of the rule sets to choose from, the standard for duel first
   * @param ruleLives the lives each rule set starts every player with, in the same order
   */
  public DuelSetup(
      List<String> duelLevels,
      List<String> raceLevels,
      List<String> wavesLevels,
      List<String> missions,
      List<String> ruleNames,
      List<Integer> ruleLives) {
    this.levelNames =
        List.of(
            List.copyOf(duelLevels),
            List.copyOf(raceLevels),
            List.copyOf(wavesLevels),
            List.copyOf(missions),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of());
    this.ruleNames = List.copyOf(ruleNames);
    this.ruleLives = List.copyOf(ruleLives);
    java.util.Arrays.fill(lives, ruleLives.get(0));
  }

  /**
   * Offers the levels of the team modes (docs/adr/0081), each mode's in order; a mode with none is
   * not offered.
   *
   * @param teamLevels the names of the levels of Strid, Erövra flaggan, Samlarkamp, Boll and Håll
   *     zonen, in that order
   * @param shipped where the player's own levels begin in each of those lists
   */
  void teamLevels(List<List<String>> teamLevels, List<Integer> shipped) {
    List<List<String>> all = new ArrayList<>(levelNames.subList(0, FIRST_TEAM - 1));
    for (List<String> names : teamLevels) {
      all.add(List.copyOf(names));
    }
    levelNames = List.copyOf(all);
    for (int m = 0; m < shipped.size(); m++) {
      ownFrom[FIRST_TEAM - 1 + m] = shipped.get(m);
    }
  }

  /** The number of wins that takes the series; 1 for a single match, as the waves always are. */
  int winsNeeded() {
    return mode == WAVES || mode == MISSION || teamMode() ? 1 : SERIES[series];
  }

  /**
   * The slots that play, in order; in a mission the first seats that play, as many as the row of
   * players chooses.
   */
  List<Integer> players() {
    return players(PLACES);
  }

  /**
   * The places that play, in order: the seats that play, and in a team mode the places after them
   * that bots fly, until the match has as many ships as chosen, at most as many as the level has
   * start points (FX_R09.09). In a mission the first seats that play, as many as the row of players
   * chooses (FX_R09.12).
   *
   * @param most the most ships the level holds
   * @return the places
   */
  List<Integer> players(int most) {
    List<Integer> players = new ArrayList<>();
    for (int i = 0; i < SEATS; i++) {
      if (seats[i] != Seat.NONE && !(mode == MISSION && players.size() >= missionPlayers())) {
        players.add(i);
      }
    }
    if (teamMode()) {
      int count = Math.min(Math.min(shipCount, mostShips()), most);
      for (int i = SEATS; players.size() < count && i < PLACES; i++) {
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
    relist(duelLevels, raceLevels, levelNames.get(2));
  }

  /**
   * Offers new lists of levels, as {@link #relist(List, List)}, with those of the waves.
   *
   * @param duelLevels the names of the levels for a duel
   * @param raceLevels the names of the levels for a race
   * @param wavesLevels the names of the levels for the waves
   */
  void relist(List<String> duelLevels, List<String> raceLevels, List<String> wavesLevels) {
    String chosen = levels().get(level);
    List<List<String>> all = new ArrayList<>(levelNames);
    all.set(0, List.copyOf(duelLevels));
    all.set(1, List.copyOf(raceLevels));
    all.set(2, List.copyOf(wavesLevels));
    levelNames = List.copyOf(all);
    int at = levels().indexOf(chosen);
    level = at >= 0 ? at : Math.min(level, levels().size() - 1);
  }

  /** The levels of the mode chosen: those of the duel, those made for races, or for the waves. */
  private List<String> levels() {
    return levelNames.get(list());
  }

  /**
   * Which list of levels the mode chosen plays: 0 the duel's, 1 the races', 2 the waves', 3 the
   * missions.
   */
  private int list() {
    return listOf(mode);
  }

  private static int listOf(int mode) {
    if (mode >= FIRST_TEAM) {
      return mode - 1;
    }
    return mode == 0 ? 0 : mode == WAVES ? 2 : mode == MISSION ? 3 : 1;
  }

  /** Tells whether the menu offers a mode: one that has levels, or missions, made for it. */
  private boolean offered(int candidate) {
    return !levelNames.get(listOf(candidate)).isEmpty();
  }

  /**
   * Offers the classes a player may fly, every one from the start (FX_R13.10): each with its pieces
   * of equipment and none, and from none to the magazine of its second weapon; every player starts
   * in the first class with its first piece and a full magazine (FX_R03.06, FX_R03.07). Offered
   * again, as when the player's own classes are read again in another order (FX_R11.20), a place
   * keeps the class it had by its name, and flies the first class when it is gone.
   *
   * @param offered the classes, the first offered first
   */
  void carry(List<ShipDef> offered) {
    List<ShipDef> before = classes;
    classes = List.copyOf(offered);
    if (!before.isEmpty()) {
      for (int i = 0; i < ships.length; i++) {
        ships[i] = classIndex(before.get(ships[i]).id());
      }
    }
    List<Loadout> all = new ArrayList<>();
    for (int c = 0; c < classes.size(); c++) {
      for (Ability ability : Ability.values()) {
        if (ability != Ability.NONE && classes.get(c).equipment().containsKey(ability.item())) {
          all.add(new Loadout(c, ability));
        }
      }
      all.add(new Loadout(c, Ability.NONE));
    }
    loadouts = List.copyOf(all);
    for (int i = 0; i < abilities.length; i++) {
      if (!loadouts.contains(new Loadout(ships[i], abilities[i]))) {
        ships[i] = loadouts.get(0).ship();
        abilities[i] = loadouts.get(0).ability();
      }
      bombs[i] = magazine(i);
    }
  }

  /** The place of a class among those offered by its name, or -1. */
  private int classIndex(String id) {
    for (int c = 0; c < classes.size(); c++) {
      if (classes.get(c).id().equals(id)) {
        return c;
      }
    }
    return -1;
  }

  /** The class a player flies; null before the classes are offered. */
  ShipDef shipOf(int player) {
    return classes.isEmpty() ? null : classes.get(ships[player]);
  }

  /**
   * The id of the weapon of a player's second mount whose rounds the menu chooses, such as the
   * fighter's bomb; empty when the class has none that takes rounds.
   */
  String secondWeapon(int player) {
    ShipDef ship = shipOf(player);
    return ship == null || ship.weapons().size() < 2 || ship.magazine(ship.weapons().get(1)) == 0
        ? ""
        : ship.weapons().get(1);
  }

  /** The most rounds of a player's second weapon its class carries (FX_R03.06). */
  private int magazine(int player) {
    String second = secondWeapon(player);
    return second.isEmpty() ? 0 : shipOf(player).magazine(second);
  }

  /**
   * Tells whether the match can start: a duel takes at least two (FX_R01.04), a race and the waves
   * one.
   */
  boolean ready() {
    return players().size() >= (mode == 0 || teamMode() ? 2 : 1);
  }

  /** The rows of a player: the player's own, the lives, the ship and the rounds. */
  private static final int SEAT_ROWS = 4;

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
                  case 2 -> "setup.raceFirst";
                  case WAVES -> "setup.waves";
                  case MISSION -> "setup.mission";
                  case FIRST_TEAM -> "setup.battle";
                  case FIRST_TEAM + 1 -> "setup.flag";
                  case FIRST_TEAM + 2 -> "setup.collect";
                  case FIRST_TEAM + 3 -> "setup.ball";
                  default -> "setup.hold";
                }),
            levelNames.stream().skip(1).anyMatch(names -> !names.isEmpty())));
    // A shipped level is named in the language in force, found by its file; a level of the
    // player's own keeps its name (docs/adr/0103 and its addendum).
    boolean own = level >= ownFrom[list()];
    String levelName = levels().get(level);
    rows.add(
        new MenuRow(
            texts.get(mode == MISSION ? "setup.missionRow" : "setup.level"),
            own ? texts.format("setup.ownLevel", levelName) : texts.name(levelName),
            true));
    // A mission is flown under the rule set it was built for: shown, not chosen (docs/adr/0078).
    rows.add(
        new MenuRow(
            texts.get("setup.rules"), texts.name(ruleNames.get(ruleSet())), mode != MISSION));
    if (mode == MISSION) {
      // A mission is one match: the row chooses its level of difficulty (FX_R10.04.19).
      rows.add(
          new MenuRow(
              texts.get("setup.difficulty"),
              texts.get(
                  switch (enemyLevel) {
                    case 0 -> "setup.difficultyEasy";
                    case 1 -> "setup.difficultyMedium";
                    default -> "setup.difficultyHard";
                  }),
              true));
      // How many of the seats that play fly it together (FX_R09.12, docs/adr/0086).
      rows.add(
          new MenuRow(
              texts.get("setup.players"),
              Integer.toString(missionPlayers()),
              mostMissionPlayers() > 1));
    } else if (mode == WAVES) {
      // The waves are one match: the row chooses how hard the computer's ships fly instead.
      rows.add(
          new MenuRow(
              texts.get("setup.enemies"),
              texts.get(
                  switch (enemyLevel) {
                    case 0 -> "setup.enemiesEasy";
                    case 1 -> "setup.enemiesMedium";
                    default -> "setup.enemiesHard";
                  }),
              true));
    } else if (teamMode()) {
      // A team mode is one match: its limit of points, its length, its ships and its teams
      // (docs/adr/0081).
      rows.add(
          new MenuRow(
              texts.get("setup.goal"),
              scoreLimit() == 0
                  ? texts.get("setup.mostPoints")
                  : texts.format("setup.firstToPoints", scoreLimit()),
              true));
      rows.add(
          new MenuRow(
              texts.get("setup.time"), texts.format("setup.minutes", MINUTES[minutes]), true));
      rows.add(new MenuRow(texts.get("setup.ships"), Integer.toString(shipCount), true));
      rows.add(
          new MenuRow(
              texts.get("setup.teams"),
              texts.get(inTeams() ? "setup.twoTeams" : "setup.alone"),
              !twoTeamsOnly()));
    } else {
      rows.add(
          new MenuRow(
              texts.get("setup.series"),
              winsNeeded() == 1
                  ? texts.get("setup.oneMatch")
                  : texts.format("setup.firstTo", winsNeeded()),
              true));
    }
    for (int i = 0; i < SEATS; i++) {
      if (mode == MISSION) {
        // The first seats that play fly the mission, as many as the row of players chooses, each
        // with what the mission starts the players with (FX_R09.12). While fewer play, a seat that
        // does not may be chosen.
        boolean flies = players().contains(i);
        boolean open = flies || players().size() < missionPlayers();
        rows.add(
            new MenuRow(
                texts.format("player.name", i + 1),
                flies
                    ? (profileOf(i) >= 0 ? profileNames.get(profileOf(i)) : texts.get(seats[i].key))
                    : open && missionPlayers() > 1 ? texts.get(seats[i].key) : "",
                open));
        rows.add(new MenuRow(texts.get("setup.lives"), "", false));
        rows.add(new MenuRow(texts.get("setup.ship"), "", false));
        rows.add(new MenuRow(texts.get("setup.bombs"), "", false));
        continue;
      }
      rows.add(
          new MenuRow(
              texts.format("player.name", i + 1),
              profileOf(i) >= 0
                  ? profileNames.get(profileOf(i))
                  : seats[i] == Seat.BOT && botNames[i] != null
                      ? botLabel(i, texts)
                      : texts.get(seats[i].key),
              true));
      boolean plays = seats[i] != Seat.NONE;
      // A ship of a team mode never runs out of lives (docs/adr/0081).
      boolean counted = plays && !teamMode();
      rows.add(
          new MenuRow(
              texts.get("setup.lives"), counted ? Integer.toString(lives[i]) : "", counted));
      // The class and the piece of equipment, as "jagare, efterbrännare" (docs/adr/0080); in every
      // mode with players' choices, the team modes too (FX_R13.10, docs/adr/0083).
      String ship =
          texts.format(
              "setup.loadout",
              shipOf(i) == null ? "" : className(shipOf(i).id(), texts),
              texts.get(
                  switch (abilities[i]) {
                    case AFTERBURNER -> "setup.afterburner";
                    case BRAKE -> "setup.brake";
                    case JUMP -> "setup.jump";
                    case SHIELD_PULSE -> "setup.shieldPulse";
                    case NONE -> "setup.noEquipment";
                  }));
      rows.add(new MenuRow(texts.get("setup.ship"), plays ? ship : "", plays));
      // The row of the rounds is named by the class's second weapon: bombs, mines or missiles.
      String second = secondWeapon(i);
      boolean armed = plays && !second.isEmpty();
      rows.add(
          new MenuRow(roundsName(second, texts), armed ? Integer.toString(bombs[i]) : "", armed));
    }
    String missing = mode == 0 ? texts.get("setup.needTwo") : texts.get("setup.needOne");
    rows.add(new MenuRow(texts.get("setup.start"), ready() ? "" : missing, ready()));
    // The match's rows stand in its group, each player's in the player's own, and every row but
    // the start is changed with left and right (docs/adr/0125).
    int first = rows.size() - 1 - SEATS * SEAT_ROWS;
    List<MenuRow> grouped = new ArrayList<>();
    for (int r = 0; r < rows.size() - 1; r++) {
      MenuRow row = rows.get(r).as(MenuRow.Kind.SETTING);
      grouped.add(r < first ? row.in(0) : row.in(1 + (r - first) / SEAT_ROWS));
    }
    grouped.add(rows.get(rows.size() - 1));
    return grouped;
  }

  /**
   * The groups of the rows: the match's, and each player's in the player's colour (FX_R14.19).
   *
   * @param texts the interface's texts
   * @return the groups, the match's first
   */
  public List<MenuGroup> groups(Texts texts) {
    List<MenuGroup> groups = new ArrayList<>();
    groups.add(new MenuGroup(texts.get("setup.match"), Palette.SOLID));
    for (int i = 0; i < SEATS; i++) {
      groups.add(new MenuGroup("", PlayerLook.COLOURS.get(i)));
    }
    return groups;
  }

  /**
   * A class's name in the menu; a class the texts do not name, one of the player's own, is shown by
   * its id and that it is the player's (FX_R11.20).
   */
  static String className(String id, Texts texts) {
    return switch (id) {
      case "fighter" -> texts.get("class.fighter");
      case "scout" -> texts.get("class.scout");
      case "bomber" -> texts.get("class.bomber");
      case "defender" -> texts.get("class.defender");
      default -> texts.format("class.own", id);
    };
  }

  /** The name of the row of a second weapon's rounds: bombs, mines or missiles. */
  private static String roundsName(String weapon, Texts texts) {
    return switch (weapon) {
      case "mine" -> texts.get("setup.rounds.mine");
      case "missile" -> texts.get("setup.rounds.missile");
      case "", "bomb" -> texts.get("setup.bombs");
      default -> weapon;
    };
  }

  /** The rows each player has: who plays, lives, class and equipment, rounds. */
  private static final int PER_PLAYER = 4;

  /**
   * The first of the players' rows: after the team modes' three rows more in those modes, and the
   * mission's row of players.
   */
  private int first() {
    return teamMode() ? 7 : mode == MISSION ? 5 : 4;
  }

  /** The index of the row that starts the duel. */
  int startRow() {
    return first() + SEATS * PER_PLAYER;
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
        // A mode is offered only when a level is made for it (FX_R09.02).
        int before = list();
        int next = mode;
        do {
          next = Math.floorMod(next + direction, MODES.size());
        } while (!offered(next) && next != mode);
        mode = next;
        if (before != list()) {
          level = 0;
        }
      }
      case 1 -> level = Math.floorMod(level + direction, levels().size());
      case 2 -> {
        if (mode == MISSION) {
          return;
        }
        // A new rule set gives every player its lives; a handicap is set after it (FX_R09.10).
        rules = Math.floorMod(rules + direction, ruleNames.size());
        java.util.Arrays.fill(lives, ruleLives.get(rules));
      }
      case 3 -> {
        if (mode == WAVES || mode == MISSION) {
          enemyLevel = Math.floorMod(enemyLevel + direction, BOT_LEVELS.size());
        } else if (teamMode()) {
          int t = mode - FIRST_TEAM;
          goal[t] = Math.floorMod(goal[t] + direction, GOALS[t].length);
        } else {
          series = Math.floorMod(series + direction, SERIES.length);
        }
      }
      default -> {
        if (teamMode() && row < first()) {
          changeTeamRow(row, direction);
          return;
        }
        if (mode == MISSION && row < first()) {
          // The row of players: one to the most the mission takes (FX_R09.12).
          missionPlayers =
              Math.floorMod(missionPlayers() - 1 + direction, mostMissionPlayers()) + 1;
          return;
        }
        int player = (row - first()) / PER_PLAYER;
        if (player >= SEATS) {
          return;
        }
        switch ((row - first()) % PER_PLAYER) {
          case 0 -> nextSeat(player, direction);
          case 1 -> {
            if (!teamMode()) {
              lives[player] = Math.floorMod(lives[player] - 1 + direction, MAX_LIVES) + 1;
            }
          }
          case 2 -> {
            int at = loadouts.indexOf(new Loadout(ships[player], abilities[player]));
            Loadout next = loadouts.get(Math.floorMod(at + direction, loadouts.size()));
            boolean newClass = next.ship() != ships[player];
            ships[player] = next.ship();
            abilities[player] = next.ability();
            if (newClass) {
              // Another class starts with its own magazine full.
              bombs[player] = magazine(player);
            }
          }
          default -> bombs[player] = Math.floorMod(bombs[player] + direction, magazine(player) + 1);
        }
      }
    }
  }

  /** The team modes' rows after the limit of points: the length, the ships and the teams. */
  private void changeTeamRow(int row, int direction) {
    switch (row) {
      case 4 -> minutes = Math.floorMod(minutes + direction, MINUTES.length);
      case 5 -> shipCount = Math.floorMod(shipCount - 2 + direction, mostShips() - 1) + 2;
      default -> {
        if (!twoTeamsOnly()) {
          inTeams = !inTeams;
        }
      }
    }
  }
}
