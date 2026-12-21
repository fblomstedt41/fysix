package net.force2dev.fysix2.format.api;

/**
 * The versions of the on-disk formats.
 *
 * <p>Every file carries the version of its own format. A reader that meets an older number runs the
 * migrations up to the current one; a newer number is rejected with a clear error (FX_R11.14). Each
 * kind of file has its own version, so that a change to levels does not make every ship and tuning
 * file old. The numbers below are those this build writes; `docs/arkitektur/granssnitt.md` lists
 * what each version brought.
 */
public final class FormatVersion {

  /**
   * The level format this build writes. Version 2 added the slingshot bonus of a body
   * (docs/adr/0019), version 3 a pull in a fixed direction and deadly walls (docs/adr/0021),
   * version 4 the hull and outline of a loose object (docs/adr/0043), version 5 how a level's world
   * behaves and the objects of W5 (docs/adr/0052, 0054), version 6 the stars, turrets, pickups,
   * containers and mines of W6 (docs/adr/0062) and its computer ships, paths and waves
   * (docs/adr/0065), frozen at W6's gate (docs/adr/0069), and version 7 the mode Mission
   * (docs/adr/0067), and the doors, cargo and anchored and reset objects of W7 (docs/adr/0068,
   * 0072), and version 8 the team modes' flags, balls, crystals, bases and zones to hold, and the
   * team of a start point (docs/adr/0081), the mother ships (docs/adr/0084) and a body's atmosphere
   * (docs/adr/0086), and version 9 what wave W9 adds, one version for the wave: the music the level
   * is played to (docs/adr/0101), its decor (docs/adr/0106) and how thick its star dust lies
   * (docs/adr/0105), and version 10 what wave W9b adds, one version for the wave: the wormholes
   * (docs/adr/0115) and the toughness of a wall that wears (docs/adr/0116). Raise together with a
   * migration and a file in the old version among the tests.
   */
  public static final int LEVEL = 10;

  /**
   * The tuning format this build writes. Version 2 holds the values added in wave W2
   * (docs/adr/0020), version 3 those of wave W3 (docs/adr/0023), version 4 the shockwave's
   * (docs/adr/0040), version 5 those of wave W5 (docs/adr/0052), version 6 those of wave W6
   * (docs/adr/0062), version 7 the tether's and the cargo's of wave W7 (docs/adr/0068), version 8
   * those of wave W8: the jump's and the shield pulse's (docs/adr/0080), the team modes'
   * (docs/adr/0081), the camera's distance of a fight (docs/adr/0084) and how long a team mode's
   * ship flies on an empty tank (docs/adr/0090), one version (docs/adr/0083); version 9 those of
   * W9's glow and light (docs/adr/0100); version 10 the camera's values that were numbers in the
   * code until release 1.0 (docs/adr/0137).
   */
  public static final int TUNING = 10;

  /**
   * The ship format this build writes. Version 2 holds the whole ship class (docs/adr/0021),
   * version 3 the mass of each piece of equipment and the magazines (docs/adr/0060), version 4 the
   * jump and the shield pulse among the equipment (docs/adr/0080), version 5 the mother ship: its
   * parts, motion and fighters (docs/adr/0084), version 6 what wave W9b adds, one version for the
   * wave: the side thrusters (docs/adr/0112).
   */
  public static final int SHIP = 6;

  /**
   * The weapon format this build writes. Version 2 lets a shot explode where it ends
   * (docs/adr/0044), version 3 lets a weapon lay mines (docs/adr/0065), version 4 lets it fire a
   * fan of shots, a shot that seeks its target, or a beam (docs/adr/0080).
   */
  public static final int WEAPON = 4;

  /**
   * The rule set format this build writes. Version 2, one version for wave W9b, may give every
   * player one weapon only and let one hit destroy a ship (docs/adr/0113), and lay every ship's
   * shield in four parts (docs/adr/0114).
   */
  public static final int RULES = 2;

  /**
   * The settings format this build writes. Version 2 sets each effect on its own (docs/adr/0047);
   * version 3 holds what W9 adds, one version for the wave: the colours for the player's colour
   * vision and fewer flashes (docs/adr/0100), and whether a race shows the ghost of the best lap
   * (docs/adr/0106); version 4 holds what release 1.0 adds: the window's size and each player's own
   * gamepad buttons (docs/adr/0133).
   */
  public static final int SETTINGS = 4;

  /** The sound parameter format this build writes. */
  public static final int SOUND = 1;

  /** The format of a piece of music's parameters, which this build reads (docs/adr/0101). */
  public static final int MUSIC = 1;

  /**
   * The format of the values that decide how the sound behaves, {@code data/audio.json}, which this
   * build reads (docs/adr/0101). Version 2 holds the engine's sound and how far sound carries,
   * which were numbers in the code (docs/adr/0137).
   */
  public static final int AUDIO = 2;

  /**
   * The best times format this build writes. Version 2 keeps the ghost of each best time's lap
   * (docs/adr/0106).
   */
  public static final int RECORDS = 2;

  /**
   * The players' profiles format this build writes. Version 2 keeps their looks (docs/adr/0106).
   */
  public static final int PROFILES = 2;

  /** The format of what unlocks the looks, {@code data/looks.json} (docs/adr/0106). */
  public static final int LOOKS = 1;

  /** The format of a building block of the editor (docs/adr/0106). */
  public static final int BLOCK = 1;

  /** The format of the interface's texts, one file per language, that this build reads. */
  public static final int TEXTS = 1;

  /**
   * The bots' data format this build reads (docs/adr/0063). Version 2 adds what the ships the
   * computer flies need (docs/adr/0065); version 3 how the bots share the team modes' tasks
   * (docs/adr/0088); version 4 how full a tank a duel bot lights its afterburner from
   * (docs/adr/0092); version 5 how a duel bot slings itself round a body and bends its shots round
   * one, and which levels do (docs/adr/0119).
   */
  public static final int BOTS = 5;

  /** The mission format this build reads (docs/adr/0067). */
  public static final int MISSION = 1;

  /** The campaign format this build reads (docs/adr/0070). */
  public static final int CAMPAIGN = 1;

  /** The format of the missions the players have won, which this build writes (docs/adr/0070). */
  public static final int PROGRESS = 1;

  /**
   * The format of the ranking list between the profiles, which this build writes (docs/adr/0082).
   */
  public static final int RANKING = 1;

  /** The format of the ranking's and the tournament's rules, which this build reads (0082). */
  public static final int STANDINGS = 1;

  /**
   * The format of the named computer opponents, which this build reads (docs/adr/0082); 2 since the
   * order of the team modes' free places (docs/adr/0096).
   */
  public static final int PERSONALITIES = 2;

  /** The format of a tournament under way, which this build writes (docs/adr/0082). */
  public static final int TOURNAMENT = 1;

  private FormatVersion() {}
}
