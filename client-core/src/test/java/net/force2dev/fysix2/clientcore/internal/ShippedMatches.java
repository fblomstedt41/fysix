package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.ai.api.Bot;
import net.force2dev.fysix2.ai.api.Bots;
import net.force2dev.fysix2.editorcore.api.EditorDefaults;
import net.force2dev.fysix2.editorcore.api.PlayData;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;

/**
 * The matches the game makes of its shipped missions, for the tests that play them without the
 * menu: the chaos run sends commands a player cannot (docs/adr/0073).
 */
public final class ShippedMatches {

  private ShippedMatches() {}

  /** The files of the game's missions, in the order the menu offers them. */
  public static List<String> files(GameData data) {
    return List.copyOf(data.missionPaths);
  }

  /** A shipped mission by its file. */
  public static MissionDef mission(GameData data, String file) {
    return data.missions.get(index(data, file));
  }

  /** The level a shipped mission is played on. */
  public static LevelDef level(GameData data, String file) {
    return data.missionLevels.get(index(data, file));
  }

  /** The tuning values the game plays with. */
  public static TuningSet tuning(GameData data) {
    return data.tuning;
  }

  /** The class a mission's ship is of. */
  public static ShipDef fighter(GameData data) {
    return data.fighter;
  }

  /**
   * The match of a shipped mission as the game starts it from the setup as it stands: under the
   * first rule set, at the middle level of difficulty, with what the mission gives the player.
   */
  public static MatchSetup setup(GameData data, String file) {
    MissionDef mission = mission(data, file);
    return MatchSetup.mission(
        level(data, file),
        data.tuning,
        data.rules.get(0),
        data.weapons(),
        Pilot.forMission(mission, data.fighter, 0),
        0L,
        data.enemyShips,
        mission,
        MissionDef.DIFFICULTIES.get(1));
  }

  /**
   * The computer's pilots of a shipped mission, as the game seats them: one for each slot after the
   * player's, flying at the middle level of difficulty.
   */
  public static List<Bot> computers(GameData data, String file, int slots) {
    List<Bot> bots = new ArrayList<>();
    for (int slot = 1; slot < slots; slot++) {
      bots.add(
          Bots.computer(
              data.bots,
              MissionDef.DIFFICULTIES.get(1),
              level(data, file),
              data.enemyShips,
              data.weapons(),
              slot));
    }
    return bots;
  }

  /** What the editor checks a level with: what the game plays it with. */
  public static PlayData play(GameData data) {
    return data.play();
  }

  /** What the editor's new levels, objects and missions start as. */
  public static EditorDefaults editorDefaults(GameData data) {
    return data.editorDefaults;
  }

  private static int index(GameData data, String file) {
    int index = data.missionPaths.indexOf(file);
    if (index < 0) {
      throw new AssertionError("the game has no mission " + file);
    }
    return index;
  }

  /** A level the game ships with, by its path among {@link GameData#LEVELS}. */
  public static LevelDef shippedLevel(GameData data, String path) {
    return data.levels.get(data.levelPaths.indexOf(path));
  }

  /** A file of the game's, as it reads it. */
  public static byte[] file(GameData data, String path) {
    return data.file(path);
  }

  /** The classes of the computer's ships the game gives a match, the mother ships' among them. */
  public static List<ShipDef> enemyShips(GameData data) {
    return data.enemyShips;
  }

  /** The game's weapons. */
  public static List<net.force2dev.fysix2.format.api.WeaponDef> weapons(GameData data) {
    return data.weapons();
  }

  /**
   * A fighting bot as the game seats one that names no opponent: a fighter at the middle level,
   * with neutral traits, seeded by its slot.
   */
  public static net.force2dev.fysix2.ai.api.Rival bot(GameData data, int slot) {
    return Bots.rival(
        data.bots,
        "medium",
        data.fighter,
        data.weapons(),
        slot,
        data.personalities,
        net.force2dev.fysix2.format.api.PersonalitiesDef.NEUTRAL);
  }

  /** The game's first rule set with a time limit, as the setup plays a team mode. */
  public static net.force2dev.fysix2.format.api.RuleSet timed(GameData data, double seconds) {
    return GameMatch.timed(data.rules.get(0), seconds);
  }
}
