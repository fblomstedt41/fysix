package net.force2dev.fysix2.format.api;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import net.force2dev.fysix2.format.internal.AudioV1ToV2;
import net.force2dev.fysix2.format.internal.BotsV1ToV2;
import net.force2dev.fysix2.format.internal.BotsV2ToV3;
import net.force2dev.fysix2.format.internal.BotsV3ToV4;
import net.force2dev.fysix2.format.internal.BotsV4ToV5;
import net.force2dev.fysix2.format.internal.DataChecks;
import net.force2dev.fysix2.format.internal.JsonCodec;
import net.force2dev.fysix2.format.internal.LevelV1ToV2;
import net.force2dev.fysix2.format.internal.LevelV2ToV3;
import net.force2dev.fysix2.format.internal.LevelV3ToV4;
import net.force2dev.fysix2.format.internal.LevelV4ToV5;
import net.force2dev.fysix2.format.internal.LevelV5ToV6;
import net.force2dev.fysix2.format.internal.LevelV6ToV7;
import net.force2dev.fysix2.format.internal.LevelV7ToV8;
import net.force2dev.fysix2.format.internal.LevelV8ToV9;
import net.force2dev.fysix2.format.internal.LevelV9ToV10;
import net.force2dev.fysix2.format.internal.Migration;
import net.force2dev.fysix2.format.internal.PersonalitiesV1ToV2;
import net.force2dev.fysix2.format.internal.ProfilesV1ToV2;
import net.force2dev.fysix2.format.internal.RecordsV1ToV2;
import net.force2dev.fysix2.format.internal.RulesV1ToV2;
import net.force2dev.fysix2.format.internal.SettingsV1ToV2;
import net.force2dev.fysix2.format.internal.SettingsV2ToV3;
import net.force2dev.fysix2.format.internal.SettingsV3ToV4;
import net.force2dev.fysix2.format.internal.ShipV1ToV2;
import net.force2dev.fysix2.format.internal.ShipV2ToV3;
import net.force2dev.fysix2.format.internal.ShipV3ToV4;
import net.force2dev.fysix2.format.internal.ShipV4ToV5;
import net.force2dev.fysix2.format.internal.ShipV5ToV6;
import net.force2dev.fysix2.format.internal.StandingsChecks;
import net.force2dev.fysix2.format.internal.TuningV1ToV2;
import net.force2dev.fysix2.format.internal.TuningV2ToV3;
import net.force2dev.fysix2.format.internal.TuningV3ToV4;
import net.force2dev.fysix2.format.internal.TuningV4ToV5;
import net.force2dev.fysix2.format.internal.TuningV5ToV6;
import net.force2dev.fysix2.format.internal.TuningV6ToV7;
import net.force2dev.fysix2.format.internal.TuningV7ToV8;
import net.force2dev.fysix2.format.internal.TuningV8ToV9;
import net.force2dev.fysix2.format.internal.TuningV9ToV10;
import net.force2dev.fysix2.format.internal.WeaponV1ToV2;
import net.force2dev.fysix2.format.internal.WeaponV2ToV3;
import net.force2dev.fysix2.format.internal.WeaponV3ToV4;

/**
 * Reads and writes the game's data files.
 *
 * <p>Reading is strict: an unknown field, a missing field, a wrong type or a file from a newer
 * version of the game is an error that names the file and the field (FX_R11.14, FX_R19.05). A file
 * from an older version is migrated on the way in.
 *
 * <p>A value given as {@code null} is refused in every file, naming its field, except in the seven
 * fields that are null by design: a body's {@code orbit} and {@code star} ({@link BodyDef}), an
 * orbit's {@code around} ({@link OrbitDef}) and a weapon's {@code mine}, {@code spread}, {@code
 * homing} and {@code beam} ({@link WeaponDef}). That holds for a list, an entry of a list or of a
 * map, a text and a record alike.
 */
public final class Formats {

  private static final List<Migration> NO_MIGRATIONS = List.of();

  /** Audio format 1 to 2: the engine's sound and how far sound carries (docs/adr/0137). */
  private static final List<Migration> AUDIO_MIGRATIONS = List.of(new AudioV1ToV2());

  /** Tuning format 1 to 2: the values that wave W2 added; 2 to 3: those of wave W3. */
  private static final List<Migration> TUNING_MIGRATIONS =
      List.of(
          new TuningV1ToV2(),
          new TuningV2ToV3(),
          new TuningV3ToV4(),
          new TuningV4ToV5(),
          new TuningV5ToV6(),
          new TuningV6ToV7(),
          new TuningV7ToV8(),
          new TuningV8ToV9(),
          new TuningV9ToV10());

  /**
   * Level format 1 to 2: every body gets the slingshot bonus it did not have, none. 2 to 3: no pull
   * in a fixed direction and ordinary walls. 5 to 6: no stars, turrets, pickups, containers or
   * mines. 6 to 7: no doors or cargo, and nothing anchored or put back. 7 to 8: none of the team
   * modes' objects, and every start point every team's. 8 to 9: the music every older level is
   * played to, no decor (docs/adr/0106), and its star dust (docs/adr/0105). 9 to 10: no wormholes
   * (docs/adr/0115), and every wall's material the toughness 0, so that no wall wears
   * (docs/adr/0116).
   */
  private static final List<Migration> LEVEL_MIGRATIONS =
      List.of(
          new LevelV1ToV2(),
          new LevelV2ToV3(),
          new LevelV3ToV4(),
          new LevelV4ToV5(),
          new LevelV5ToV6(),
          new LevelV6ToV7(),
          new LevelV7ToV8(),
          new LevelV8ToV9(),
          new LevelV9ToV10());

  /**
   * Weapon format 1 to 2: a weapon that does not explode. 2 to 3: one that lays no mines. 3 to 4:
   * one that fires a single shot that flies where it is fired.
   */
  private static final List<Migration> WEAPON_MIGRATIONS =
      List.of(new WeaponV1ToV2(), new WeaponV2ToV3(), new WeaponV3ToV4());

  /**
   * Ship format 1 to 2: the outline gets the class values of the fighter. 2 to 3: weightless
   * equipment and no magazines. 3 to 4: the equipment it had. 4 to 5: no mother ship, a ship of one
   * piece (docs/adr/0084). 5 to 6: no side thrusters (docs/adr/0112).
   */
  private static final List<Migration> SHIP_MIGRATIONS =
      List.of(
          new ShipV1ToV2(), new ShipV2ToV3(), new ShipV3ToV4(), new ShipV4ToV5(), new ShipV5ToV6());

  private Formats() {}

  /**
   * Reads a level.
   *
   * @param in the JSON text
   * @param source name used in error messages, normally the file name
   * @return the level
   * @throws FormatException when the file cannot be used
   */
  public static LevelDef readLevel(InputStream in, String source) {
    return LevelChecks.structure(
        JsonCodec.read(in, source, LevelDef.class, LEVEL_MIGRATIONS, FormatVersion.LEVEL), source);
  }

  /**
   * Writes a level as readable JSON, in the current version of the level format.
   *
   * @param level the level
   * @param out receives the JSON text
   * @throws IllegalArgumentException when the level says it is of another version
   */
  public static void writeLevel(LevelDef level, OutputStream out) {
    if (level.formatVersion() != FormatVersion.LEVEL) {
      throw new IllegalArgumentException(
          "a level is written in version "
              + FormatVersion.LEVEL
              + ", not "
              + level.formatVersion());
    }
    JsonCodec.write(level, out);
  }

  /**
   * Reads a set of tuning values.
   *
   * @param in the JSON text
   * @param source name used in error messages
   * @return the tuning values
   * @throws FormatException when the file cannot be used
   */
  public static TuningSet readTuning(InputStream in, String source) {
    return JsonCodec.read(in, source, TuningSet.class, TUNING_MIGRATIONS, FormatVersion.TUNING);
  }

  /**
   * Reads a ship class.
   *
   * @param in the JSON text
   * @param source name used in error messages
   * @return the ship class
   * @throws FormatException when the file cannot be used
   */
  public static ShipDef readShip(InputStream in, String source) {
    return DataChecks.ship(
        JsonCodec.read(in, source, ShipDef.class, SHIP_MIGRATIONS, FormatVersion.SHIP), source);
  }

  /**
   * Writes a ship class as readable JSON, in the current version of the ship format, after the
   * format's check, so that a class the ship editor saves reads back equal (FX_R11.20,
   * docs/adr/0118).
   *
   * @param ship the class
   * @param out receives the JSON text
   * @throws IllegalArgumentException when the class says it is of another version
   * @throws FormatException naming the field when the format refuses the class
   */
  public static void writeShip(ShipDef ship, OutputStream out) {
    if (ship.formatVersion() != FormatVersion.SHIP) {
      throw new IllegalArgumentException(
          "a ship class is written in version "
              + FormatVersion.SHIP
              + ", not "
              + ship.formatVersion());
    }
    JsonCodec.write(DataChecks.ship(ship, ship.id() + ".json"), out);
  }

  /**
   * Reads a weapon.
   *
   * @param in the JSON text
   * @param source name used in error messages
   * @return the weapon
   * @throws FormatException when the file cannot be used
   */
  public static WeaponDef readWeapon(InputStream in, String source) {
    return DataChecks.weapon(
        JsonCodec.read(in, source, WeaponDef.class, WEAPON_MIGRATIONS, FormatVersion.WEAPON),
        source);
  }

  /**
   * Reads a rule set.
   *
   * @param in the JSON text
   * @param source name used in error messages
   * @return the rule set
   * @throws FormatException when the file cannot be used
   */
  public static RuleSet readRules(InputStream in, String source) {
    return DataChecks.rules(
        JsonCodec.read(in, source, RuleSet.class, List.of(new RulesV1ToV2()), FormatVersion.RULES),
        source);
  }

  /**
   * Reads the player's settings.
   *
   * @param in the JSON text
   * @param source name used in error messages
   * @return the settings
   * @throws FormatException when the file cannot be used
   */
  public static SettingsDef readSettings(InputStream in, String source) {
    return DataChecks.settings(
        JsonCodec.read(
            in,
            source,
            SettingsDef.class,
            List.of(new SettingsV1ToV2(), new SettingsV2ToV3(), new SettingsV3ToV4()),
            FormatVersion.SETTINGS),
        source);
  }

  /**
   * Reads the player's best times (FX_R09.05).
   *
   * @param in the JSON text
   * @param source the file's name, for error messages
   * @return the best times
   * @throws FormatException naming the file and the field when it is wrong
   */
  public static RecordsDef readRecords(InputStream in, String source) {
    RecordsDef records =
        JsonCodec.read(
            in, source, RecordsDef.class, List.of(new RecordsV1ToV2()), FormatVersion.RECORDS);
    for (int i = 0; i < records.records().size(); i++) {
      RecordsDef.Entry entry = records.records().get(i);
      if (!(entry.seconds() > 0) || !Double.isFinite(entry.seconds())) {
        throw new FormatException(source, "records[" + i + "].seconds: must be a positive time");
      }
      if (entry.level() == null || entry.mode() == null || entry.rules() == null) {
        throw new FormatException(source, "records[" + i + "]: level, mode and rules are needed");
      }
    }
    for (int i = 0; i < records.ghosts().size(); i++) {
      RecordsDef.Ghost ghost = records.ghosts().get(i);
      // The lap's moments go forward in time from the race's start (FX_R09.06).
      double before = 0;
      for (int k = 0; k < ghost.lap().size(); k++) {
        RecordsDef.Sample sample = ghost.lap().get(k);
        if (!(sample.t() >= before) || !Double.isFinite(sample.t())) {
          throw new FormatException(
              source,
              "ghosts[" + i + "].lap[" + k + "].t: must not be before the moment before it");
        }
        before = sample.t();
      }
      if (!(ghost.seconds() > 0) || !Double.isFinite(ghost.seconds())) {
        throw new FormatException(source, "ghosts[" + i + "].seconds: must be a positive time");
      }
      if (ghost.profile() == null
          || ghost.level() == null
          || ghost.mode() == null
          || ghost.rules() == null) {
        throw new FormatException(
            source, "ghosts[" + i + "]: profile, level, mode and rules are needed");
      }
    }
    return records;
  }

  /**
   * Reads the interface's texts in one language (FX_R16.09). Besides the file's form, each key must
   * be a dotted name, such as {@code menu.quit}, and each text must use its braces only for
   * placeholders numbered from {@code {0}} without a gap. A key given twice is refused, as in every
   * file.
   *
   * @param in the JSON text
   * @param source the file's name, for error messages
   * @return the texts
   * @throws FormatException naming the file and the key when it is wrong
   */
  public static TextsDef readTexts(InputStream in, String source) {
    return DataChecks.texts(
        JsonCodec.read(in, source, TextsDef.class, NO_MIGRATIONS, FormatVersion.TEXTS), source);
  }

  /**
   * Reads the players' profiles (FX_R13.09).
   *
   * @param in the JSON text
   * @param source the file's name, for error messages
   * @return the profiles
   * @throws FormatException naming the file and the field when it is wrong
   */
  public static ProfilesDef readProfiles(InputStream in, String source) {
    // Version 1 to 2: the standard looks, and no points of aerobatics (docs/adr/0106).
    return DataChecks.profiles(
        JsonCodec.read(
            in, source, ProfilesDef.class, List.of(new ProfilesV1ToV2()), FormatVersion.PROFILES),
        source);
  }

  /**
   * Reads a building block of the editor (FX_R11.13, docs/adr/0106): its name, and objects of a
   * level, which is brought up to the current level format by the level format's migrations. A
   * block whose level is of a newer version, that holds no object, or two objects of one name, is
   * refused, naming the file and the field.
   *
   * @param in the JSON text
   * @param source the file's name, for error messages
   * @return the block
   * @throws FormatException naming the file and the field when it is wrong
   */
  public static BlockDef readBlock(InputStream in, String source) {
    // The level inside follows the level format's migrations, so that a block saved under an older
    // level format reads under this one (docs/adr/0106, addendum).
    return DataChecks.block(
        JsonCodec.read(
            in,
            source,
            BlockDef.class,
            NO_MIGRATIONS,
            FormatVersion.BLOCK,
            "parts",
            LEVEL_MIGRATIONS,
            FormatVersion.LEVEL),
        source);
  }

  /**
   * Writes a building block as readable JSON (docs/adr/0106).
   *
   * @param block the block
   * @param out receives the JSON text
   * @throws IllegalArgumentException when the block or its level says it is of another version
   */
  public static void writeBlock(BlockDef block, OutputStream out) {
    if (block.formatVersion() != FormatVersion.BLOCK
        || block.parts().formatVersion() != FormatVersion.LEVEL) {
      throw new IllegalArgumentException("a block is written in the current versions only");
    }
    // Only a block that reads back is written.
    DataChecks.block(block, "the block " + block.name());
    JsonCodec.write(block, out);
  }

  /**
   * Reads what unlocks the looks a profile can choose, {@code data/looks.json} (FX_R13.12,
   * docs/adr/0106).
   *
   * @param in the JSON text
   * @param source the file's name, for error messages
   * @return the looks
   * @throws FormatException naming the file and the field when it is wrong
   */
  public static LooksDef readLooks(InputStream in, String source) {
    return DataChecks.looks(
        JsonCodec.read(in, source, LooksDef.class, NO_MIGRATIONS, FormatVersion.LOOKS), source);
  }

  /**
   * Writes the players' profiles as readable JSON.
   *
   * @param profiles the profiles
   * @param out receives the JSON text
   */
  public static void writeProfiles(ProfilesDef profiles, OutputStream out) {
    JsonCodec.write(profiles, out);
  }

  /**
   * Writes the player's best times as readable JSON.
   *
   * @param records the best times
   * @param out receives the JSON text
   */
  public static void writeRecords(RecordsDef records, OutputStream out) {
    JsonCodec.write(records, out);
  }

  /**
   * Writes the player's settings as readable JSON, in the current version of the format.
   *
   * @param settings the settings
   * @param out receives the JSON text
   * @throws IllegalArgumentException when the settings say they are of another version
   */
  public static void writeSettings(SettingsDef settings, OutputStream out) {
    if (settings.formatVersion() != FormatVersion.SETTINGS) {
      throw new IllegalArgumentException(
          "settings are written in version "
              + FormatVersion.SETTINGS
              + ", not "
              + settings.formatVersion());
    }
    JsonCodec.write(settings, out);
  }

  /**
   * Reads the bots' data: how every bot flies and the difficulty levels (FX_R12.04).
   *
   * @param in the JSON text
   * @param source the file's name, for error messages
   * @return the bots' data
   * @throws FormatException naming the file and the field when it is wrong
   */
  public static BotsDef readBots(InputStream in, String source) {
    return DataChecks.bots(
        JsonCodec.read(
            in,
            source,
            BotsDef.class,
            List.of(new BotsV1ToV2(), new BotsV2ToV3(), new BotsV3ToV4(), new BotsV4ToV5()),
            FormatVersion.BOTS),
        source);
  }

  /**
   * Reads a mission (FX_R10.01, docs/adr/0067) and checks that it is well formed by itself ({@link
   * MissionChecks#structure}). What it names in its level is checked against the level with {@link
   * MissionChecks#references}.
   *
   * @param in the JSON text
   * @param source the file's name, for error messages
   * @return the mission
   * @throws FormatException naming the file and the field when it is wrong
   */
  public static MissionDef readMission(InputStream in, String source) {
    return MissionChecks.structure(
        JsonCodec.read(in, source, MissionDef.class, NO_MIGRATIONS, FormatVersion.MISSION), source);
  }

  /**
   * Reads a campaign (FX_R10.11, docs/adr/0070) and checks that it names at least one mission, none
   * twice, and opens each only by missions listed before it. Whether the missions are the game's is
   * the game's check.
   *
   * @param in the JSON text
   * @param source the file's name, for error messages
   * @return the campaign
   * @throws FormatException naming the file and the field when it is wrong
   */
  public static CampaignDef readCampaign(InputStream in, String source) {
    return CampaignChecks.structure(
        JsonCodec.read(in, source, CampaignDef.class, NO_MIGRATIONS, FormatVersion.CAMPAIGN),
        source);
  }

  /**
   * Writes a campaign as readable JSON, in the current version of the campaign format (FX_R11.19,
   * docs/adr/0074). A campaign the editor saves is written so, after {@link
   * CampaignChecks#structure}, and reads back equal.
   *
   * @param campaign the campaign
   * @param out receives the JSON text
   * @throws IllegalArgumentException when the campaign says it is of another version
   */
  public static void writeCampaign(CampaignDef campaign, OutputStream out) {
    if (campaign.formatVersion() != FormatVersion.CAMPAIGN) {
      throw new IllegalArgumentException(
          "a campaign is written in version "
              + FormatVersion.CAMPAIGN
              + ", not "
              + campaign.formatVersion());
    }
    JsonCodec.write(campaign, out);
  }

  /**
   * Reads the missions the players have won (FX_R10.11, FX_R13.09, docs/adr/0070).
   *
   * @param in the JSON text
   * @param source the file's name, for error messages
   * @return the progress
   * @throws FormatException naming the file and the field when it is wrong
   */
  public static ProgressDef readProgress(InputStream in, String source) {
    return DataChecks.progress(
        JsonCodec.read(in, source, ProgressDef.class, NO_MIGRATIONS, FormatVersion.PROGRESS),
        source);
  }

  /**
   * Writes the missions the players have won as readable JSON.
   *
   * @param progress the progress
   * @param out receives the JSON text
   */
  public static void writeProgress(ProgressDef progress, OutputStream out) {
    JsonCodec.write(progress, out);
  }

  /**
   * Writes a mission as readable JSON, in the current version of the mission format (FX_R11.11,
   * docs/adr/0071). A mission the editor saves is written so, and reads back equal.
   *
   * @param mission the mission
   * @param out receives the JSON text
   * @throws IllegalArgumentException when the mission says it is of another version
   */
  public static void writeMission(MissionDef mission, OutputStream out) {
    if (mission.formatVersion() != FormatVersion.MISSION) {
      throw new IllegalArgumentException(
          "a mission is written in version "
              + FormatVersion.MISSION
              + ", not "
              + mission.formatVersion());
    }
    JsonCodec.write(mission, out);
  }

  /**
   * Reads the parameters of a sound.
   *
   * @param in the JSON text
   * @param source name used in error messages
   * @return the parameters
   * @throws FormatException when the file cannot be used
   */
  public static SoundDef readSound(InputStream in, String source) {
    return DataChecks.sound(
        JsonCodec.read(in, source, SoundDef.class, NO_MIGRATIONS, FormatVersion.SOUND), source);
  }

  /**
   * Reads the parameters of a piece of music (FX_R15.06, FX_R15.11, docs/adr/0101).
   *
   * @param in the JSON text
   * @param source name used in error messages
   * @return the parameters
   * @throws FormatException when the file cannot be used
   */
  public static MusicDef readMusic(InputStream in, String source) {
    return DataChecks.music(
        JsonCodec.read(in, source, MusicDef.class, NO_MIGRATIONS, FormatVersion.MUSIC), source);
  }

  /**
   * Reads the values that decide how the sound behaves: the gravity tone, a passing wave, the
   * music's layers and the speed tone (docs/adr/0101). They are named numbers as the tuning values
   * are, in a file of their own, {@code data/audio.json}, of the format {@link
   * FormatVersion#AUDIO}.
   *
   * @param in the JSON text
   * @param source name used in error messages
   * @return the values
   * @throws FormatException when the file cannot be used
   */
  public static TuningSet readAudio(InputStream in, String source) {
    return DataChecks.audio(
        JsonCodec.read(in, source, TuningSet.class, AUDIO_MIGRATIONS, FormatVersion.AUDIO), source);
  }

  /**
   * Reads the ranking list between the profiles (FX_R13.11, docs/adr/0082).
   *
   * @param in the JSON text
   * @param source the file's name, for error messages
   * @return the ranking list
   * @throws FormatException naming the file and the field when it is wrong, or of a newer version
   */
  public static RankingDef readRanking(InputStream in, String source) {
    return StandingsChecks.ranking(
        JsonCodec.read(in, source, RankingDef.class, NO_MIGRATIONS, FormatVersion.RANKING), source);
  }

  /**
   * Writes the ranking list as readable JSON.
   *
   * @param ranking the ranking list
   * @param out receives the JSON text
   */
  public static void writeRanking(RankingDef ranking, OutputStream out) {
    JsonCodec.write(ranking, out);
  }

  /**
   * Reads the rules of the ranking and the tournament's table (FX_R13.07, FX_R13.11,
   * docs/adr/0082).
   *
   * @param in the JSON text
   * @param source the file's name, for error messages
   * @return the rules
   * @throws FormatException naming the file and the field when it is wrong
   */
  public static StandingsDef readStandings(InputStream in, String source) {
    return StandingsChecks.standings(
        JsonCodec.read(in, source, StandingsDef.class, NO_MIGRATIONS, FormatVersion.STANDINGS),
        source);
  }

  /**
   * Reads the named computer opponents and what their traits do (FX_R12.09, docs/adr/0082).
   *
   * @param in the JSON text
   * @param source the file's name, for error messages
   * @return the opponents
   * @throws FormatException naming the file and the field when it is wrong
   */
  public static PersonalitiesDef readPersonalities(InputStream in, String source) {
    return StandingsChecks.personalities(
        JsonCodec.read(
            in,
            source,
            PersonalitiesDef.class,
            List.of(new PersonalitiesV1ToV2()),
            FormatVersion.PERSONALITIES),
        source);
  }

  /**
   * Reads a tournament under way (FX_R13.07, docs/adr/0082).
   *
   * @param in the JSON text
   * @param source the file's name, for error messages
   * @return the tournament
   * @throws FormatException naming the file and the field when it is wrong, or of a newer version
   */
  public static TournamentDef readTournament(InputStream in, String source) {
    return StandingsChecks.tournament(
        JsonCodec.read(in, source, TournamentDef.class, NO_MIGRATIONS, FormatVersion.TOURNAMENT),
        source);
  }

  /**
   * Writes a tournament under way as readable JSON.
   *
   * @param tournament the tournament
   * @param out receives the JSON text
   */
  public static void writeTournament(TournamentDef tournament, OutputStream out) {
    JsonCodec.write(tournament, out);
  }
}
