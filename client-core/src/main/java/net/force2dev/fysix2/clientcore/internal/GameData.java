package net.force2dev.fysix2.clientcore.internal;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.force2dev.fysix2.clientcore.api.InputMapper;
import net.force2dev.fysix2.clientcore.api.Sound;
import net.force2dev.fysix2.editorcore.api.EditorDefaults;
import net.force2dev.fysix2.editorcore.api.PlayData;
import net.force2dev.fysix2.format.api.BotsDef;
import net.force2dev.fysix2.format.api.CampaignDef;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionChecks;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.MusicDef;
import net.force2dev.fysix2.format.api.PersonalitiesDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SoundDef;
import net.force2dev.fysix2.format.api.StandingsDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.Simulations;

/** The game's data files, read and checked once at start. */
public final class GameData {

  /**
   * The levels that ship with the game, in the order the menu offers them: five for the duel, two
   * of them caves, five for the race (FX_R09.11), one for the waves (FX_R09.01.04), and five for
   * the team modes, three for each (FX_R09.17, docs/adr/0081).
   */
  public static final List<String> LEVELS =
      List.of(
          "levels/tvillingarna.json",
          "levels/grottan.json",
          "levels/manringen.json",
          "levels/gruvan.json",
          "levels/bastionerna.json",
          "levels/runt-planeten.json",
          "levels/snalskjutsen.json",
          "levels/kanalen.json",
          "levels/brunnen.json",
          "levels/solvinden.json",
          "levels/vagbrytaren.json",
          "levels/dubbelstjarnan.json",
          "levels/mankarusellen.json",
          "levels/brunnarna.json",
          "levels/vagskalen.json",
          "levels/fyrklovern.json",
          "levels/moderskeppen.json");

  /** The modes the game offers, in the order the menu offers them (FX_R09.02). */
  static final List<String> MODES =
      List.of("duel", "race", "waves", "battle", "flag", "collect", "ball", "hold");

  /**
   * The shipped missions, in the order the menu offers them (FX_R09.01.03, docs/adr/0067): the
   * missions the game's campaigns list, in the campaigns' order (docs/adr/0073). Each names its
   * level, which is made for missions only.
   */
  final List<MissionDef> missions = new ArrayList<>();

  /** The file of each mission in {@link #missions}. */
  final List<String> missionPaths = new ArrayList<>();

  /**
   * The campaigns that ship with the game (FX_R10.11, docs/adr/0070): the tutorial and the missions
   * after it, each opened by the one before (FX_R09.16). A mission ships by being listed in one of
   * them.
   */
  public static final List<String> CAMPAIGNS = List.of("campaigns/stjarnvagen.json");

  /** The shipped campaigns, in the order of {@link #CAMPAIGNS}. */
  final List<CampaignDef> campaigns = new ArrayList<>();

  /** The level of each mission in {@link #missions}. */
  final List<LevelDef> missionLevels = new ArrayList<>();

  /**
   * The ship classes of the enemy types, which the computer flies (FX_R12.06), and last the mother
   * ship, which the simulation moves (docs/adr/0084).
   */
  static final List<String> ENEMY_SHIPS =
      List.of(
          "data/ships/enemy-drone.json",
          "data/ships/enemy-fighter.json",
          "data/ships/enemy-bomber.json",
          "data/ships/enemy-minelayer.json",
          "data/ships/enemy-carrier.json");

  /**
   * The ship classes a player may fly, every one open from the start (FX_R03.04, FX_R13.10,
   * docs/adr/0080): the fighter first, as the setup offers it first.
   */
  public static final List<String> CLASSES =
      List.of(
          "data/ships/fighter.json",
          "data/ships/scout.json",
          "data/ships/bomber.json",
          "data/ships/defender.json");

  /** The weapons of W8, which the classes besides the fighter carry (docs/adr/0080). */
  static final List<String> NEW_WEAPONS =
      List.of(
          "data/weapons/spreader.json",
          "data/weapons/rocket.json",
          "data/weapons/missile.json",
          "data/weapons/laser.json");

  /**
   * The rule sets that ship with the game; the standard for duel is offered first. Since W9b also
   * the laser alone, where one hit destroys (FX_R06.12, docs/adr/0113), and Riktad sköld, where
   * every shield lies in four parts (FX_R06.11, docs/adr/0114).
   */
  public static final List<String> RULE_SETS =
      List.of(
          "data/rules/modern.json",
          "data/rules/klassisk.json",
          "data/rules/bara-laser.json",
          "data/rules/riktad-skold.json");

  final TuningSet tuning;
  final ShipDef fighter;

  /**
   * The classes a player may fly, in the order of {@link #CLASSES}, the fighter first; then the
   * player's own, which the ship editor builds (FX_R11.20), so that the game's keep their places.
   */
  final List<ShipDef> classes = new ArrayList<>();

  /** The spreader, the rocket, the missile and the laser, in the order of {@link #NEW_WEAPONS}. */
  private final List<WeaponDef> newWeapons = new ArrayList<>();

  final WeaponDef cannon;

  /** What a destroyed ship throws out (FX_R05.09). */
  final WeaponDef shrapnel;

  /** The fighter's second weapon (FX_R06.04.07). */
  final WeaponDef bomb;

  /** The minelayer's weapon, which lays mines (FX_R06.04.06). */
  final WeaponDef mine;

  /**
   * The classes the level's computer ships fly (FX_R12.06), in the order of {@link #ENEMY_SHIPS}.
   */
  final List<ShipDef> enemyShips = new ArrayList<>();

  final List<RuleSet> rules = new ArrayList<>();

  /** How the bots fly, and their difficulty levels (FX_R12.04). */
  final BotsDef bots;

  /** The named computer opponents and what their traits do (FX_R12.09, docs/adr/0082). */
  final PersonalitiesDef personalities;

  /** The rules of the ranking list and the tournament's table (FX_R13.07, FX_R13.11). */
  final StandingsDef standings;

  /** The shipped levels, in the order of {@link #LEVELS}. */
  final List<LevelDef> levels = new ArrayList<>();

  /** The file of each level in {@link #levels}. */
  final List<String> levelPaths = new ArrayList<>();

  final Map<Sound, SoundDef> sounds = new EnumMap<>(Sound.class);

  /** The values that decide how the sound behaves (docs/adr/0101). */
  final AudioValues audio;

  /** What unlocks the looks a profile can choose (FX_R13.12, docs/adr/0106). */
  final Looks looks;

  /** The settings the game ships with, whose keys an older settings file may lack. */
  final SettingsDef shippedSettings;

  /** What each file read held, for the checksums of a recording (FX_R18.23). */
  private final Map<String, byte[]> files = new LinkedHashMap<>();

  /** What a new level and a placed object start as in the editor (docs/adr/0058). */
  final EditorDefaults editorDefaults;

  /** Reads the game's files, for the levels the editor opens. */
  final Function<String, byte[]> read;

  private GameData(Function<String, byte[]> read) {
    this.read = read;
    tuning = Formats.readTuning(bytes(read, "data/tuning.json"), "data/tuning.json");
    // The client's values too, so that a wrong one is found here and not when a duel starts.
    ClientTuning.check(tuning, "data/tuning.json");
    for (String path : CLASSES) {
      classes.add(Formats.readShip(bytes(read, path), path));
    }
    fighter = classes.get(0);
    for (String path : NEW_WEAPONS) {
      newWeapons.add(Formats.readWeapon(bytes(read, path), path));
    }
    cannon =
        Formats.readWeapon(bytes(read, "data/weapons/cannon.json"), "data/weapons/cannon.json");
    shrapnel =
        Formats.readWeapon(bytes(read, "data/weapons/shrapnel.json"), "data/weapons/shrapnel.json");
    bomb = Formats.readWeapon(bytes(read, "data/weapons/bomb.json"), "data/weapons/bomb.json");
    mine = Formats.readWeapon(bytes(read, "data/weapons/mine.json"), "data/weapons/mine.json");
    for (String path : ENEMY_SHIPS) {
      enemyShips.add(Formats.readShip(bytes(read, path), path));
    }
    for (String path : RULE_SETS) {
      rules.add(Formats.readRules(bytes(read, path), path));
    }
    for (String path : LEVELS) {
      levels.add(Formats.readLevel(bytes(read, path), path));
      levelPaths.add(path);
    }
    // Every level must be playable by four ships of each class under every rule set, with the
    // weapons the game has: a ship class with a weapon that is not there, or a start point a class
    // does not fit, is found here and not when a duel starts.
    for (int l = 0; l < levels.size(); l++) {
      checkPlayable(levels.get(l), levelPaths.get(l), classes.size());
    }
    shipped = levels.size();
    // The sounds before the missions, whose sounds are checked against them.
    Map<String, MusicDef> pieces = new LinkedHashMap<>();
    for (Sound sound : Sound.values()) {
      if (MusicSynth.isMusic(sound)) {
        // A layer of music is played by its piece's parameters (docs/adr/0101).
        String path = "music/" + MusicSynth.piece(sound) + ".json";
        MusicDef piece = pieces.computeIfAbsent(path, p -> Formats.readMusic(bytes(read, p), p));
        sounds.put(sound, MusicSynth.def(piece, sound));
      } else {
        String path = "sounds/" + sound.id() + ".json";
        sounds.put(sound, Formats.readSound(bytes(read, path), path));
      }
    }
    for (String path : CAMPAIGNS) {
      readCampaign(read, path);
    }
    bots = Formats.readBots(bytes(read, "data/bots.json"), "data/bots.json");
    for (String level : DuelSetup.BOT_LEVELS) {
      // The setup names each level it offers; one the file lacks is found here, not in a match.
      if (bots.levels().stream().noneMatch(l -> l.id().equals(level))) {
        throw new FormatException(
            "data/bots.json",
            "levels: the game offers the level '" + level + "', which is missing");
      }
    }
    personalities =
        Formats.readPersonalities(
            bytes(read, "data/personalities.json"), "data/personalities.json");
    if (personalities.bots().size() < DuelSetup.SEATS) {
      // Each of the setup's seats names its bot by its place (FX_R12.09, docs/adr/0082).
      throw new FormatException(
          "data/personalities.json",
          "bots: the setup names a bot for each of its " + DuelSetup.SEATS + " seats");
    }
    standings = Formats.readStandings(bytes(read, "data/standings.json"), "data/standings.json");
    shippedSettings = Formats.readSettings(bytes(read, "data/settings.json"), "data/settings.json");
    EditorDefaults levelDefaults;
    try {
      levelDefaults =
          EditorDefaults.of(
              Formats.readLevel(bytes(read, EditorDefaults.FILE), EditorDefaults.FILE));
    } catch (IllegalArgumentException e) {
      throw new FormatException(EditorDefaults.FILE, e.getMessage());
    }
    try {
      // What a new mission and its parts start as in the editor (docs/adr/0071).
      editorDefaults =
          levelDefaults.withMission(
              Formats.readMission(
                  bytes(read, EditorDefaults.MISSION_FILE), EditorDefaults.MISSION_FILE));
    } catch (IllegalArgumentException e) {
      throw new FormatException(EditorDefaults.MISSION_FILE, e.getMessage());
    }
    audio =
        AudioValues.of(
            Formats.readAudio(bytes(read, AudioValues.FILE), AudioValues.FILE), AudioValues.FILE);
    looks = new Looks(Formats.readLooks(bytes(read, Looks.FILE), Looks.FILE));
  }

  private ByteArrayInputStream bytes(Function<String, byte[]> read, String path) {
    byte[] content = read.apply(path);
    if (content == null) {
      throw new FormatException(path, "the file is missing");
    }
    files.put(path, content);
    return new ByteArrayInputStream(content);
  }

  /**
   * Reads a mission and its level, and throws, naming the mission's file, when what it names is not
   * in the level (FX_R10.12) or the fighter cannot play it under every rule set.
   */
  private void readMission(Function<String, byte[]> read, String path) {
    MissionDef mission = Formats.readMission(bytes(read, path), path);
    LevelDef level = Formats.readLevel(bytes(read, mission.level()), mission.level());
    List<String> named = MissionChecks.references(mission, level);
    if (!named.isEmpty()) {
      throw new FormatException(path, named.get(0));
    }
    // A sound or a piece of music the game does not have would be silent (FX_R10.04.32).
    for (MissionDef.Event event : mission.events()) {
      for (int a = 0; a < event.actions().size(); a++) {
        MissionDef.Action action = event.actions().get(a);
        if (!MissionDef.Action.SOUND.equals(action.type())) {
          continue;
        }
        String where = "events[" + event.id() + "].actions[" + a + "].name: ";
        if ("music".equals(action.option())) {
          if (!LevelDef.MUSIC.contains(action.name())) {
            throw new FormatException(
                path,
                where + "the game has no music named '" + action.name() + "'; " + LevelDef.MUSIC);
          }
        } else if (AudioDirector.missionSound(action.name(), sounds) == null) {
          throw new FormatException(
              path,
              where
                  + "the game has no sound named '"
                  + action.name()
                  + "' that a mission can play");
        }
      }
    }
    Pilot pilot;
    try {
      pilot = Pilot.forMission(mission, fighter, 0);
    } catch (IllegalArgumentException e) {
      throw new FormatException(path, "start: " + e.getMessage());
    }
    for (RuleSet set : rules) {
      for (String difficulty : MissionDef.DIFFICULTIES) {
        List<String> problems =
            Simulations.check(
                MatchSetup.mission(
                    level, tuning, set, weapons(), pilot, 0L, enemyShips, mission, difficulty));
        if (!problems.isEmpty()) {
          throw new FormatException(
              path + " (with " + mission.level() + ")",
              "cannot be played under " + set.name() + ": " + problems);
        }
      }
    }
    missions.add(mission);
    missionLevels.add(level);
    missionPaths.add(path);
  }

  /**
   * Reads a campaign and the missions it lists that are not read yet, and throws, naming its file,
   * when it names a mission the game does not have (FX_R10.11).
   */
  private void readCampaign(Function<String, byte[]> read, String path) {
    CampaignDef campaign = Formats.readCampaign(bytes(read, path), path);
    for (int m = 0; m < campaign.missions().size(); m++) {
      String mission = campaign.missions().get(m).mission();
      if (missionPaths.contains(mission)) {
        continue;
      }
      byte[] file = read.apply(mission);
      if (file == null || file.length == 0) {
        throw new FormatException(
            path, "missions[" + m + "].mission: the game has no mission '" + mission + "'");
      }
      readMission(read, mission);
    }
    campaigns.add(campaign);
  }

  /**
   * The campaign a mission belongs to: the first that lists it. Every mission the game has is
   * listed in one, since a mission ships by being listed (docs/adr/0073).
   *
   * @param mission the mission's file
   * @return the campaign
   * @throws IllegalArgumentException for a file that is no mission of the game's
   */
  CampaignDef campaignOf(String mission) {
    for (CampaignDef campaign : campaigns) {
      for (CampaignDef.Entry entry : campaign.missions()) {
        if (entry.mission().equals(mission)) {
          return campaign;
        }
      }
    }
    throw new IllegalArgumentException("not a mission of one of the game's campaigns: " + mission);
  }

  /** The names of the shipped missions, in order. */
  List<String> missionNames() {
    List<String> names = new ArrayList<>();
    for (MissionDef mission : missions) {
      names.add(mission.name());
    }
    return names;
  }

  /** The time limit a team mode's level is checked with: any will do (docs/adr/0081). */
  private static final double CHECKED_SECONDS = 120;

  /**
   * Throws, naming the level, when four ships of a class cannot play it under every rule set. A
   * shipped level is judged with every class a player may fly (FX_R13.10); a player's own level,
   * which the editor judges with the fighter, with the fighter alone, so that a level that played
   * before W8 still does (docs/adr/0080). A level made for missions is judged with each mission
   * that names it, not here.
   *
   * @param judged how many of the classes, from the first, to judge it with
   */
  private void checkPlayable(LevelDef level, String path, int judged) {
    for (int c = 0; c < judged; c++) {
      checkPlayable(level, path, classes.get(c), CLASSES.get(c));
    }
  }

  /**
   * Throws, naming the level and the class, when four ships of the class cannot play the level
   * under every rule set.
   */
  private void checkPlayable(LevelDef level, String path, ShipDef ship, String shipPath) {
    String problem = unplayable(level, ship);
    if (problem != null) {
      // The level, the tuning and the ship class are only wrong together: all are named.
      throw new FormatException(
          path + " (with data/tuning.json and " + shipPath + ")", "cannot be played " + problem);
    }
  }

  /**
   * What keeps four ships of a class from playing a level under every rule set, in the game's
   * words: the rule set, as "under Modern", and what the simulation finds wrong.
   *
   * @return the rule set and the problems, or null when the class plays the level
   */
  private String unplayable(LevelDef level, ShipDef ship) {
    for (RuleSet set : rules) {
      for (String mode : level.modes()) {
        if (MatchSetup.MISSION.equals(mode)) {
          continue;
        }
        boolean team = LevelDef.TEAM_MODES.contains(mode);
        List<Pilot> pilots = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
          // In the mode Waves the players fly together (FX_R09.01.04); in a team mode in two
          // teams, as the setup offers first (docs/adr/0081).
          pilots.add(
              new Pilot(ship, MatchSetup.WAVES.equals(mode) ? 0 : team ? i % 2 : i, set.lives()));
        }
        // A team mode is played with a time limit, the shortest the setup offers will do.
        RuleSet played = team ? GameMatch.timed(set, CHECKED_SECONDS) : set;
        List<String> problems =
            Simulations.check(
                new MatchSetup(level, tuning, played, weapons(), pilots, 0L, mode, enemyShips));
        if (!problems.isEmpty()) {
          return "under " + set.name() + ": " + problems;
        }
      }
    }
    return null;
  }

  /** How many of the levels ship with the game; the player's own come after them. */
  private final int shipped;

  /**
   * Adds one of the player's own levels, read and checked as a shipped one is (FX_R18.14).
   *
   * @param path the level's name in the player's directory, such as "banor/min.json"
   * @param content the file
   * @throws FormatException naming the file and what is wrong with it
   */
  void addOwnLevel(String path, byte[] content) {
    LevelDef level = Formats.readLevel(new ByteArrayInputStream(content), path);
    checkPlayable(level, path, 1);
    files.put(path, content);
    levels.add(level);
    levelPaths.add(path);
  }

  /** Lets go of the player's own levels, so that they can be read again. */
  void dropOwnLevels() {
    while (levels.size() > shipped) {
      levels.remove(levels.size() - 1);
      levelPaths.remove(levelPaths.size() - 1);
    }
  }

  /**
   * Adds one of the player's own ship classes, which the ship editor builds (FX_R11.20), after the
   * game's and any own added before: read as a shipped one is, and played on every shipped level
   * under every rule set, as the game's classes are. It is refused when it is a mother ship, or is
   * named as a class of the game's or an own class added before, since a recording names the class
   * it flew by its name.
   *
   * @param path the class's name in the player's directory, such as "skepp/pil.json"
   * @param content the file
   * @throws FormatException naming the file and what is wrong with it
   */
  void addOwnClass(String path, byte[] content) {
    ShipDef ship = Formats.readShip(new ByteArrayInputStream(content), path);
    if (ship.mother() != null) {
      throw new FormatException(path, "mother: a mother ship is not flown by a player");
    }
    if (isGameClass(ship.id())) {
      throw new FormatException(
          path, "id: '" + ship.id() + "' is the name of a class of the game's");
    }
    for (ShipDef other : classes) {
      if (other.id().equals(ship.id())) {
        throw new FormatException(
            path, "id: '" + ship.id() + "' is the name of another class of your own");
      }
    }
    checkOwnClassPlays(ship, path);
    classes.add(ship);
  }

  /**
   * Throws, naming the class's file first and then the level, when one of the game's levels cannot
   * be played with four ships of one of the player's own classes under every rule set, as the
   * game's classes are judged: the game does not offer such a class (FX_R11.20, docs/adr/0118).
   *
   * @param ship the class
   * @param path its file among the player's, such as "skepp/pil.json"
   * @throws FormatException naming the file, the class, the level and what is wrong
   */
  void checkOwnClassPlays(ShipDef ship, String path) {
    for (int l = 0; l < shipped; l++) {
      String problem = unplayable(levels.get(l), ship);
      if (problem != null) {
        throw new FormatException(
            path,
            "the class '"
                + ship.id()
                + "' cannot be played on "
                + levelPaths.get(l)
                + " "
                + problem);
      }
    }
  }

  /** Lets go of the player's own classes, so that they can be read again. */
  void dropOwnClasses() {
    while (classes.size() > CLASSES.size()) {
      classes.remove(classes.size() - 1);
    }
  }

  /**
   * Tells whether a name is that of a class of the game's: one a player may fly, or one the
   * computer's ships fly. A class of the player's own may not have it.
   *
   * @param id the name
   * @return true when the game has a class of that name
   */
  boolean isGameClass(String id) {
    for (int c = 0; c < CLASSES.size(); c++) {
      if (classes.get(c).id().equals(id)) {
        return true;
      }
    }
    for (ShipDef enemy : enemyShips) {
      if (enemy.id().equals(id)) {
        return true;
      }
    }
    return false;
  }

  /** Tells whether a level is one of the player's own. */
  boolean own(int level) {
    return level >= shipped;
  }

  /**
   * What a file read at start held.
   *
   * @param path the file's path
   * @return its bytes
   * @throws IllegalArgumentException when the file was not read
   */
  byte[] file(String path) {
    byte[] content = files.get(path);
    if (content == null) {
      throw new IllegalArgumentException("not one of the game's files: " + path);
    }
    return content;
  }

  /**
   * Reads every file the game needs.
   *
   * @param read reads a file by its path, null when there is none
   * @return the data
   * @throws FormatException naming the file and the field when a file is missing or wrong
   */
  public static GameData read(Function<String, byte[]> read) {
    return new GameData(read);
  }

  /** What the editor's check judges a level with: what the game plays it with, four seats. */
  PlayData play() {
    return new PlayData(tuning, fighter, rules, weapons(), InputMapper.PLAYERS, enemyShips);
  }

  /**
   * The weapons every match has: the cannon, the bomb, the minelayer's mine, the shrapnel of
   * explosions, and since W8 the spreader, the rocket, the missile and the laser.
   */
  List<WeaponDef> weapons() {
    List<WeaponDef> all = new ArrayList<>(List.of(cannon, bomb, mine, shrapnel));
    all.addAll(newWeapons);
    return List.copyOf(all);
  }

  /** The indices of the levels that can be played in a mode (FX_R09.02). */
  List<Integer> levelsFor(String mode) {
    List<Integer> found = new ArrayList<>();
    for (int l = 0; l < levels.size(); l++) {
      if (levels.get(l).modes().contains(mode)) {
        found.add(l);
      }
    }
    return found;
  }

  /** The names of the levels of a mode, in order. */
  List<String> levelNames(String mode) {
    List<String> names = new ArrayList<>();
    for (int l : levelsFor(mode)) {
      names.add(levels.get(l).name());
    }
    return names;
  }

  /**
   * The rule set a mode is played under when the player has no choice of one: the first that is the
   * standard for the mode (FX_R09.10), or, when none is, the game's first rule set. A mission is
   * flown under it (docs/adr/0078), from the setup and in the editor's test play alike, and so is
   * every other test play.
   *
   * @param mode the mode, as the simulation names it
   * @return the rule set's place among {@link #rules}
   */
  int standardRules(String mode) {
    for (int r = 0; r < rules.size(); r++) {
      if (rules.get(r).standardFor().contains(mode)) {
        return r;
      }
    }
    return 0;
  }

  List<Integer> ruleLives() {
    List<Integer> lives = new ArrayList<>();
    for (RuleSet set : rules) {
      lives.add(set.lives());
    }
    return lives;
  }

  /**
   * The keys of the shipped levels' and rule sets' names in the files of names (docs/adr/0103), by
   * the names their files give: {@code levels.} and the level file's name with its dashes taken out
   * by a capital, and {@code rules.} and the rule set's id.
   *
   * @return the keys by name
   */
  Map<String, String> nameKeys() {
    Map<String, String> keys = new LinkedHashMap<>();
    for (int l = 0; l < LEVELS.size(); l++) {
      String file = LEVELS.get(l).substring(LEVELS.get(l).lastIndexOf('/') + 1);
      keys.put(levels.get(l).name(), "levels." + camel(file.substring(0, file.length() - 5)));
    }
    for (RuleSet set : rules) {
      keys.put(set.name(), "rules." + camel(set.id()));
    }
    return keys;
  }

  /** A file's name as a part of a key: "runt-planeten" as "runtPlaneten". */
  static String camel(String name) {
    StringBuilder out = new StringBuilder();
    boolean up = false;
    for (int i = 0; i < name.length(); i++) {
      char c = name.charAt(i);
      if (c == '-') {
        up = true;
      } else {
        out.append(up ? Character.toUpperCase(c) : c);
        up = false;
      }
    }
    return out.toString();
  }

  List<String> ruleNames() {
    List<String> names = new ArrayList<>();
    for (RuleSet set : rules) {
      names.add(set.name());
    }
    return names;
  }
}
