package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * A level as stored on disk, format version 9.
 *
 * @param formatVersion version of the file format, see {@link FormatVersion}
 * @param name name shown to the player
 * @param width width of the playing field in e; the field spans x from 0 to {@code width}
 * @param height height of the playing field in e; the field spans y from 0 to {@code height}
 * @param walls solid walls
 * @param bodies planets and moons
 * @param freeBodies loose objects
 * @param spawns start points, at least one
 * @param uniformGravity a pull in a fixed direction over the whole field, in e/s², for cave levels
 *     (FX_R04.10); zero for none. It is added to the pull of the bodies
 * @param deadlyWalls true when any contact with a wall destroys a ship (FX_R02.09)
 * @param description what the level is about, shown to the player; it says what gravity is for here
 *     (FX_R01.08)
 * @param builder who built the level (FX_R11.02)
 * @param edge what the edge of the field does: one of {@link #EDGES} (FX_R07.05)
 * @param drag the share of its speed an object loses per second, 0 for none (FX_R04.16)
 * @param fuel how much fuel the ships have: one of {@link #FUELS} (FX_R03.09)
 * @param modes the modes the level can be played in, from {@link #MODES} (FX_R09.02)
 * @param gravityRole what gravity is for in the level: one of {@link #ROLES} (FX_R01.08)
 * @param minView the closest the camera comes: the distance from the middle of the picture to its
 *     top, in e (FX_R08.07)
 * @param maxView the farthest the camera goes by itself, in the same measure (FX_R08.07)
 * @param gravityPoints sources of gravity without a body (FX_R07.03.03)
 * @param pads landing pads and stations (FX_R07.03.08)
 * @param zones areas with rules of their own (FX_R07.03.09)
 * @param gates gates that count when passed (FX_R07.03.10)
 * @param turrets cannon turrets (FX_R07.03.07)
 * @param pickups pickups (FX_R07.03.11)
 * @param containers explosive containers (FX_R07.03.14)
 * @param mines mines laid out (FX_R06.04.06)
 * @param enemies ships the computer flies, in play from the start or coming in with their group
 *     (FX_R12.06, FX_R12.07)
 * @param paths paths computer ships can follow (FX_R11.23)
 * @param waves the attacks of the mode Waves, in order (FX_R09.01.04); none for a level not made
 *     for that mode
 * @param doors doors and locks, which a mission's events open and close (FX_R07.03.06); level
 *     format 7, none for a level of an older version
 * @param cargo cargo a ship carries on its tether (FX_R07.03.12); level format 7, none for a level
 *     of an older version
 * @param flags the teams' flags of Erövra flaggan (FX_R07.03.13, FX_R09.07); level format 8, none
 *     for a level of an older version
 * @param balls the ball of Boll (FX_R07.03.13, FX_R09.01.08); level format 8, none for a level of
 *     an older version
 * @param crystals the crystals of Samlarkamp (FX_R07.03.13, FX_R09.01.07); level format 8, none for
 *     a level of an older version
 * @param bases the teams' bases and goals of the team modes (FX_R07.03.13); level format 8, none
 *     for a level of an older version
 * @param holdZones the zones of Håll zonen (FX_R09.01.09); level format 8, none for a level of an
 *     older version
 * @param motherShips the mother ships, large ships in parts that the simulation moves
 *     (FX_R07.03.17, docs/adr/0084); level format 8, none for a level of an older version
 * @param music the music the level is played to: one of {@link #MUSIC}, {@link #MUSIC_NONE} for
 *     none (FX_R15.06, docs/adr/0101); level format 9, {@link #MUSIC_DEFAULT} for a level of an
 *     older version
 * @param decor lines drawn behind and in front of the play field, without physics, each layer
 *     moving at a speed of its own against the camera (FX_R07.03.18, FX_R07.11, docs/adr/0106);
 *     level format 9, none for a level of an older version
 * @param dust how thick the star dust lies in the level: grains per square of 1000 e by 1000 e, 0
 *     for none, at most {@link #MOST_DUST} (FX_R14.08, docs/adr/0105); level format 9, {@link
 *     #DUST_DEFAULT} for a level of an older version
 * @param wormholes the mouths of the wormholes, in pairs, each moving what comes into it to its
 *     pair's (FX_R07.03.15, docs/adr/0115); level format 10, none for a level of an older version
 */
public record LevelDef(
    int formatVersion,
    String name,
    double width,
    double height,
    List<WallDef> walls,
    List<BodyDef> bodies,
    List<FreeBodyDef> freeBodies,
    List<SpawnDef> spawns,
    Point uniformGravity,
    boolean deadlyWalls,
    String description,
    String builder,
    String edge,
    double drag,
    String fuel,
    List<String> modes,
    String gravityRole,
    double minView,
    double maxView,
    List<GravityPointDef> gravityPoints,
    List<PadDef> pads,
    List<ZoneDef> zones,
    List<GateDef> gates,
    List<TurretDef> turrets,
    List<PickupDef> pickups,
    List<ContainerDef> containers,
    List<MineDef> mines,
    List<EnemyDef> enemies,
    List<PathDef> paths,
    List<WaveDef> waves,
    List<DoorDef> doors,
    List<CargoDef> cargo,
    List<FlagDef> flags,
    List<BallDef> balls,
    List<CrystalDef> crystals,
    List<BaseDef> bases,
    List<HoldZoneDef> holdZones,
    List<MotherShipDef> motherShips,
    String music,
    List<DecorDef> decor,
    double dust,
    List<WormholeDef> wormholes) {

  /**
   * How thick the star dust lies in a level of a version before 9, and in a new level: grains per
   * square of 1000 e by 1000 e (docs/adr/0105).
   */
  public static final double DUST_DEFAULT = 30;

  /** The thickest star dust a level may ask for, in grains per square of 1000 e by 1000 e. */
  public static final double MOST_DUST = 500;

  /** No music: the level is played to its sounds alone. */
  public static final String MUSIC_NONE = "none";

  /** The music of a level of a version before 9, and of a new level (docs/adr/0101). */
  public static final String MUSIC_DEFAULT = "orbit";

  /**
   * The music a level can choose (FX_R15.06): the pieces the game has, each in three layers, calm,
   * tension and battle, and {@link #MUSIC_NONE}. The game makes each piece from its parameter file
   * {@code music/<name>.json} (FX_R15.11).
   */
  public static final List<String> MUSIC = List.of(MUSIC_NONE, "drift", MUSIC_DEFAULT, "pursuit");

  /** The edge is a wall that nothing passes. */
  public static final String EDGE_WALL = "wall";

  /** What leaves on one side comes in on the other. */
  public static final String EDGE_WRAP = "wrap";

  /** Beyond the edge a growing force pushes back, and the ship is warned. */
  public static final String EDGE_SOFT = "soft";

  /** The edges a level can have. */
  public static final List<String> EDGES = List.of(EDGE_WALL, EDGE_WRAP, EDGE_SOFT);

  /** The fuel never runs out. */
  public static final String FUEL_UNLIMITED = "unlimited";

  /** A full tank, as the ship class has it. */
  public static final String FUEL_PLENTY = "plenty";

  /** A share of the full tank, so that the sling is the cheapest way to gain speed. */
  public static final String FUEL_SCARCE = "scarce";

  /** The fuel settings a level can have. */
  public static final List<String> FUELS = List.of(FUEL_UNLIMITED, FUEL_PLENTY, FUEL_SCARCE);

  /** The mode Waves: players together against harder and harder attacks (FX_R09.01.04). */
  public static final String MODE_WAVES = "waves";

  /**
   * The mode Mission: the level is played with a mission that names it (FX_R09.01.03,
   * docs/adr/0067). New in level format 7; a file of version 6 cannot name it (docs/adr/0072).
   */
  public static final String MODE_MISSION = "mission";

  /**
   * The mode Strid: points for ships of other teams destroyed, alone or in teams (FX_R09.01.05).
   * New in level format 8, as are the four modes after it (docs/adr/0081).
   */
  public static final String MODE_BATTLE = "battle";

  /** The mode Erövra flaggan: two teams fetch each other's flag (FX_R09.01.06, FX_R09.07). */
  public static final String MODE_FLAG = "flag";

  /** The mode Samlarkamp: crystals brought home to a base, alone or in teams (FX_R09.01.07). */
  public static final String MODE_COLLECT = "collect";

  /**
   * The mode Boll: two teams pull a heavy ball on the tether into the other's goal (FX_R09.01.08).
   */
  public static final String MODE_BALL = "ball";

  /** The mode Håll zonen: a point for each second a team alone holds a zone (FX_R09.01.09). */
  public static final String MODE_HOLD = "hold";

  /** The modes of W8, played alone or in teams with points (docs/adr/0081). */
  public static final List<String> TEAM_MODES =
      List.of(MODE_BATTLE, MODE_FLAG, MODE_COLLECT, MODE_BALL, MODE_HOLD);

  /** The modes a level can name; more come with later waves. */
  public static final List<String> MODES =
      List.of(
          "duel",
          "race",
          MODE_WAVES,
          MODE_MISSION,
          MODE_BATTLE,
          MODE_FLAG,
          MODE_COLLECT,
          MODE_BALL,
          MODE_HOLD);

  /** What gravity can be for in a level (FX_R01.08). */
  public static final List<String> ROLES =
      List.of("sling", "shelter", "obstacle", "resource", "none");

  /** Copies the lists. */
  public LevelDef {
    walls = List.copyOf(walls);
    bodies = List.copyOf(bodies);
    freeBodies = List.copyOf(freeBodies);
    spawns = List.copyOf(spawns);
    modes = List.copyOf(modes);
    gravityPoints = List.copyOf(gravityPoints);
    pads = List.copyOf(pads);
    zones = List.copyOf(zones);
    gates = List.copyOf(gates);
    turrets = List.copyOf(turrets);
    pickups = List.copyOf(pickups);
    containers = List.copyOf(containers);
    mines = List.copyOf(mines);
    enemies = List.copyOf(enemies);
    paths = List.copyOf(paths);
    waves = List.copyOf(waves);
    doors = List.copyOf(doors);
    cargo = List.copyOf(cargo);
    flags = List.copyOf(flags);
    balls = List.copyOf(balls);
    crystals = List.copyOf(crystals);
    bases = List.copyOf(bases);
    holdZones = List.copyOf(holdZones);
    motherShips = List.copyOf(motherShips);
    decor = List.copyOf(decor);
    wormholes = List.copyOf(wormholes);
    if (uniformGravity == null) {
      throw new IllegalArgumentException("uniformGravity must be given; use (0, 0) for none");
    }
  }

  /**
   * A duel level with everything a level of format 4 had, and the rest as the migration from
   * version 4 sets it: no description, a wall at the edge, no drag, a full tank, gravity with no
   * stated role, and the camera's own limits.
   *
   * @param formatVersion version of the file format
   * @param name name shown to the player
   * @param width width of the playing field in e
   * @param height height of the playing field in e
   * @param walls solid walls
   * @param bodies planets and moons
   * @param freeBodies loose objects
   * @param spawns start points
   * @param uniformGravity a pull in a fixed direction over the whole field
   * @param deadlyWalls true when any contact with a wall destroys a ship
   */
  public LevelDef(
      int formatVersion,
      String name,
      double width,
      double height,
      List<WallDef> walls,
      List<BodyDef> bodies,
      List<FreeBodyDef> freeBodies,
      List<SpawnDef> spawns,
      Point uniformGravity,
      boolean deadlyWalls) {
    this(
        formatVersion,
        name,
        width,
        height,
        walls,
        bodies,
        freeBodies,
        spawns,
        uniformGravity,
        deadlyWalls,
        "",
        "",
        EDGE_WALL,
        0,
        FUEL_PLENTY,
        List.of("duel"),
        "none",
        DEFAULT_MIN_VIEW,
        DEFAULT_MAX_VIEW,
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of());
  }

  /**
   * A level with everything a level of format 5 had, and none of the objects format 6 added.
   *
   * @param formatVersion version of the file format
   * @param name name shown to the player
   * @param width width of the playing field in e
   * @param height height of the playing field in e
   * @param walls solid walls
   * @param bodies planets and moons
   * @param freeBodies loose objects
   * @param spawns start points
   * @param uniformGravity a pull in a fixed direction over the whole field
   * @param deadlyWalls true when any contact with a wall destroys a ship
   * @param description what the level is about
   * @param builder who built the level
   * @param edge what the edge of the field does
   * @param drag the share of its speed an object loses per second
   * @param fuel how much fuel the ships have
   * @param modes the modes the level can be played in
   * @param gravityRole what gravity is for in the level
   * @param minView the closest the camera comes
   * @param maxView the farthest the camera goes by itself
   * @param gravityPoints sources of gravity without a body
   * @param pads landing pads and stations
   * @param zones areas with rules of their own
   * @param gates gates that count when passed
   */
  public LevelDef(
      int formatVersion,
      String name,
      double width,
      double height,
      List<WallDef> walls,
      List<BodyDef> bodies,
      List<FreeBodyDef> freeBodies,
      List<SpawnDef> spawns,
      Point uniformGravity,
      boolean deadlyWalls,
      String description,
      String builder,
      String edge,
      double drag,
      String fuel,
      List<String> modes,
      String gravityRole,
      double minView,
      double maxView,
      List<GravityPointDef> gravityPoints,
      List<PadDef> pads,
      List<ZoneDef> zones,
      List<GateDef> gates) {
    this(
        formatVersion,
        name,
        width,
        height,
        walls,
        bodies,
        freeBodies,
        spawns,
        uniformGravity,
        deadlyWalls,
        description,
        builder,
        edge,
        drag,
        fuel,
        modes,
        gravityRole,
        minView,
        maxView,
        gravityPoints,
        pads,
        zones,
        gates,
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of());
  }

  /**
   * A level with everything a level of format 9 had: no wormholes.
   *
   * @param formatVersion the field of the same name
   * @param name the field of the same name
   * @param width the field of the same name
   * @param height the field of the same name
   * @param walls the field of the same name
   * @param bodies the field of the same name
   * @param freeBodies the field of the same name
   * @param spawns the field of the same name
   * @param uniformGravity the field of the same name
   * @param deadlyWalls the field of the same name
   * @param description the field of the same name
   * @param builder the field of the same name
   * @param edge the field of the same name
   * @param drag the field of the same name
   * @param fuel the field of the same name
   * @param modes the field of the same name
   * @param gravityRole the field of the same name
   * @param minView the field of the same name
   * @param maxView the field of the same name
   * @param gravityPoints the field of the same name
   * @param pads the field of the same name
   * @param zones the field of the same name
   * @param gates the field of the same name
   * @param turrets the field of the same name
   * @param pickups the field of the same name
   * @param containers the field of the same name
   * @param mines the field of the same name
   * @param enemies the field of the same name
   * @param paths the field of the same name
   * @param waves the field of the same name
   * @param doors the field of the same name
   * @param cargo the field of the same name
   * @param flags the field of the same name
   * @param balls the field of the same name
   * @param crystals the field of the same name
   * @param bases the field of the same name
   * @param holdZones the field of the same name
   * @param motherShips the field of the same name
   * @param music the field of the same name
   * @param decor the field of the same name
   * @param dust the field of the same name
   */
  public LevelDef(
      int formatVersion,
      String name,
      double width,
      double height,
      List<WallDef> walls,
      List<BodyDef> bodies,
      List<FreeBodyDef> freeBodies,
      List<SpawnDef> spawns,
      Point uniformGravity,
      boolean deadlyWalls,
      String description,
      String builder,
      String edge,
      double drag,
      String fuel,
      List<String> modes,
      String gravityRole,
      double minView,
      double maxView,
      List<GravityPointDef> gravityPoints,
      List<PadDef> pads,
      List<ZoneDef> zones,
      List<GateDef> gates,
      List<TurretDef> turrets,
      List<PickupDef> pickups,
      List<ContainerDef> containers,
      List<MineDef> mines,
      List<EnemyDef> enemies,
      List<PathDef> paths,
      List<WaveDef> waves,
      List<DoorDef> doors,
      List<CargoDef> cargo,
      List<FlagDef> flags,
      List<BallDef> balls,
      List<CrystalDef> crystals,
      List<BaseDef> bases,
      List<HoldZoneDef> holdZones,
      List<MotherShipDef> motherShips,
      String music,
      List<DecorDef> decor,
      double dust) {
    this(
        formatVersion,
        name,
        width,
        height,
        walls,
        bodies,
        freeBodies,
        spawns,
        uniformGravity,
        deadlyWalls,
        description,
        builder,
        edge,
        drag,
        fuel,
        modes,
        gravityRole,
        minView,
        maxView,
        gravityPoints,
        pads,
        zones,
        gates,
        turrets,
        pickups,
        containers,
        mines,
        enemies,
        paths,
        waves,
        doors,
        cargo,
        flags,
        balls,
        crystals,
        bases,
        holdZones,
        motherShips,
        music,
        decor,
        dust,
        List.of());
  }

  /**
   * A level with everything a level of format 8 had: the music of an older level, {@link
   * #MUSIC_DEFAULT}, no decor, and its star dust, {@link #DUST_DEFAULT}.
   *
   * @param formatVersion the field of the same name
   * @param name the field of the same name
   * @param width the field of the same name
   * @param height the field of the same name
   * @param walls the field of the same name
   * @param bodies the field of the same name
   * @param freeBodies the field of the same name
   * @param spawns the field of the same name
   * @param uniformGravity the field of the same name
   * @param deadlyWalls the field of the same name
   * @param description the field of the same name
   * @param builder the field of the same name
   * @param edge the field of the same name
   * @param drag the field of the same name
   * @param fuel the field of the same name
   * @param modes the field of the same name
   * @param gravityRole the field of the same name
   * @param minView the field of the same name
   * @param maxView the field of the same name
   * @param gravityPoints the field of the same name
   * @param pads the field of the same name
   * @param zones the field of the same name
   * @param gates the field of the same name
   * @param turrets the field of the same name
   * @param pickups the field of the same name
   * @param containers the field of the same name
   * @param mines the field of the same name
   * @param enemies the field of the same name
   * @param paths the field of the same name
   * @param waves the field of the same name
   * @param doors the field of the same name
   * @param cargo the field of the same name
   * @param flags the field of the same name
   * @param balls the field of the same name
   * @param crystals the field of the same name
   * @param bases the field of the same name
   * @param holdZones the field of the same name
   * @param motherShips the field of the same name
   */
  public LevelDef(
      int formatVersion,
      String name,
      double width,
      double height,
      List<WallDef> walls,
      List<BodyDef> bodies,
      List<FreeBodyDef> freeBodies,
      List<SpawnDef> spawns,
      Point uniformGravity,
      boolean deadlyWalls,
      String description,
      String builder,
      String edge,
      double drag,
      String fuel,
      List<String> modes,
      String gravityRole,
      double minView,
      double maxView,
      List<GravityPointDef> gravityPoints,
      List<PadDef> pads,
      List<ZoneDef> zones,
      List<GateDef> gates,
      List<TurretDef> turrets,
      List<PickupDef> pickups,
      List<ContainerDef> containers,
      List<MineDef> mines,
      List<EnemyDef> enemies,
      List<PathDef> paths,
      List<WaveDef> waves,
      List<DoorDef> doors,
      List<CargoDef> cargo,
      List<FlagDef> flags,
      List<BallDef> balls,
      List<CrystalDef> crystals,
      List<BaseDef> bases,
      List<HoldZoneDef> holdZones,
      List<MotherShipDef> motherShips) {
    this(
        formatVersion,
        name,
        width,
        height,
        walls,
        bodies,
        freeBodies,
        spawns,
        uniformGravity,
        deadlyWalls,
        description,
        builder,
        edge,
        drag,
        fuel,
        modes,
        gravityRole,
        minView,
        maxView,
        gravityPoints,
        pads,
        zones,
        gates,
        turrets,
        pickups,
        containers,
        mines,
        enemies,
        paths,
        waves,
        doors,
        cargo,
        flags,
        balls,
        crystals,
        bases,
        holdZones,
        motherShips,
        MUSIC_DEFAULT,
        List.of(),
        DUST_DEFAULT);
  }

  /**
   * A level with everything a level of format 8 had before its mother ships: none of them.
   *
   * @param formatVersion the field of the same name
   * @param name the field of the same name
   * @param width the field of the same name
   * @param height the field of the same name
   * @param walls the field of the same name
   * @param bodies the field of the same name
   * @param freeBodies the field of the same name
   * @param spawns the field of the same name
   * @param uniformGravity the field of the same name
   * @param deadlyWalls the field of the same name
   * @param description the field of the same name
   * @param builder the field of the same name
   * @param edge the field of the same name
   * @param drag the field of the same name
   * @param fuel the field of the same name
   * @param modes the field of the same name
   * @param gravityRole the field of the same name
   * @param minView the field of the same name
   * @param maxView the field of the same name
   * @param gravityPoints the field of the same name
   * @param pads the field of the same name
   * @param zones the field of the same name
   * @param gates the field of the same name
   * @param turrets the field of the same name
   * @param pickups the field of the same name
   * @param containers the field of the same name
   * @param mines the field of the same name
   * @param enemies the field of the same name
   * @param paths the field of the same name
   * @param waves the field of the same name
   * @param doors the field of the same name
   * @param cargo the field of the same name
   * @param flags the field of the same name
   * @param balls the field of the same name
   * @param crystals the field of the same name
   * @param bases the field of the same name
   * @param holdZones the field of the same name
   */
  public LevelDef(
      int formatVersion,
      String name,
      double width,
      double height,
      List<WallDef> walls,
      List<BodyDef> bodies,
      List<FreeBodyDef> freeBodies,
      List<SpawnDef> spawns,
      Point uniformGravity,
      boolean deadlyWalls,
      String description,
      String builder,
      String edge,
      double drag,
      String fuel,
      List<String> modes,
      String gravityRole,
      double minView,
      double maxView,
      List<GravityPointDef> gravityPoints,
      List<PadDef> pads,
      List<ZoneDef> zones,
      List<GateDef> gates,
      List<TurretDef> turrets,
      List<PickupDef> pickups,
      List<ContainerDef> containers,
      List<MineDef> mines,
      List<EnemyDef> enemies,
      List<PathDef> paths,
      List<WaveDef> waves,
      List<DoorDef> doors,
      List<CargoDef> cargo,
      List<FlagDef> flags,
      List<BallDef> balls,
      List<CrystalDef> crystals,
      List<BaseDef> bases,
      List<HoldZoneDef> holdZones) {
    this(
        formatVersion,
        name,
        width,
        height,
        walls,
        bodies,
        freeBodies,
        spawns,
        uniformGravity,
        deadlyWalls,
        description,
        builder,
        edge,
        drag,
        fuel,
        modes,
        gravityRole,
        minView,
        maxView,
        gravityPoints,
        pads,
        zones,
        gates,
        turrets,
        pickups,
        containers,
        mines,
        enemies,
        paths,
        waves,
        doors,
        cargo,
        flags,
        balls,
        crystals,
        bases,
        holdZones,
        List.of());
  }

  /**
   * A level with everything a level of format 6 had before its computer ships, paths and waves:
   * none of them.
   *
   * @param formatVersion version of the file format
   * @param name name shown to the player
   * @param width width of the playing field in e
   * @param height height of the playing field in e
   * @param walls solid walls
   * @param bodies planets and moons
   * @param freeBodies loose objects
   * @param spawns start points
   * @param uniformGravity a pull in a fixed direction over the whole field
   * @param deadlyWalls true when any contact with a wall destroys a ship
   * @param description what the level is about
   * @param builder who built the level
   * @param edge what the edge of the field does
   * @param drag the share of its speed an object loses per second
   * @param fuel how much fuel the ships have
   * @param modes the modes the level can be played in
   * @param gravityRole what gravity is for in the level
   * @param minView the closest the camera comes
   * @param maxView the farthest the camera goes by itself
   * @param gravityPoints sources of gravity without a body
   * @param pads landing pads and stations
   * @param zones areas with rules of their own
   * @param gates gates that count when passed
   * @param turrets cannon turrets
   * @param pickups pickups
   * @param containers explosive containers
   * @param mines mines laid out
   */
  public LevelDef(
      int formatVersion,
      String name,
      double width,
      double height,
      List<WallDef> walls,
      List<BodyDef> bodies,
      List<FreeBodyDef> freeBodies,
      List<SpawnDef> spawns,
      Point uniformGravity,
      boolean deadlyWalls,
      String description,
      String builder,
      String edge,
      double drag,
      String fuel,
      List<String> modes,
      String gravityRole,
      double minView,
      double maxView,
      List<GravityPointDef> gravityPoints,
      List<PadDef> pads,
      List<ZoneDef> zones,
      List<GateDef> gates,
      List<TurretDef> turrets,
      List<PickupDef> pickups,
      List<ContainerDef> containers,
      List<MineDef> mines) {
    this(
        formatVersion,
        name,
        width,
        height,
        walls,
        bodies,
        freeBodies,
        spawns,
        uniformGravity,
        deadlyWalls,
        description,
        builder,
        edge,
        drag,
        fuel,
        modes,
        gravityRole,
        minView,
        maxView,
        gravityPoints,
        pads,
        zones,
        gates,
        turrets,
        pickups,
        containers,
        mines,
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of());
  }

  /**
   * A level with everything a level of format 6 had at W6's gate: no doors and no cargo.
   *
   * @param formatVersion version of the file format
   * @param name name shown to the player
   * @param width width of the playing field in e
   * @param height height of the playing field in e
   * @param walls solid walls
   * @param bodies planets and moons
   * @param freeBodies loose objects
   * @param spawns start points
   * @param uniformGravity a pull in a fixed direction over the whole field
   * @param deadlyWalls true when any contact with a wall destroys a ship
   * @param description what the level is about
   * @param builder who built the level
   * @param edge what the edge of the field does
   * @param drag the share of its speed an object loses per second
   * @param fuel how much fuel the ships have
   * @param modes the modes the level can be played in
   * @param gravityRole what gravity is for in the level
   * @param minView the closest the camera comes
   * @param maxView the farthest the camera goes by itself
   * @param gravityPoints sources of gravity without a body
   * @param pads landing pads and stations
   * @param zones areas with rules of their own
   * @param gates gates that count when passed
   * @param turrets cannon turrets
   * @param pickups pickups
   * @param containers explosive containers
   * @param mines mines laid out
   * @param enemies ships the computer flies
   * @param paths paths computer ships can follow
   * @param waves the attacks of the mode Waves
   */
  public LevelDef(
      int formatVersion,
      String name,
      double width,
      double height,
      List<WallDef> walls,
      List<BodyDef> bodies,
      List<FreeBodyDef> freeBodies,
      List<SpawnDef> spawns,
      Point uniformGravity,
      boolean deadlyWalls,
      String description,
      String builder,
      String edge,
      double drag,
      String fuel,
      List<String> modes,
      String gravityRole,
      double minView,
      double maxView,
      List<GravityPointDef> gravityPoints,
      List<PadDef> pads,
      List<ZoneDef> zones,
      List<GateDef> gates,
      List<TurretDef> turrets,
      List<PickupDef> pickups,
      List<ContainerDef> containers,
      List<MineDef> mines,
      List<EnemyDef> enemies,
      List<PathDef> paths,
      List<WaveDef> waves) {
    this(
        formatVersion,
        name,
        width,
        height,
        walls,
        bodies,
        freeBodies,
        spawns,
        uniformGravity,
        deadlyWalls,
        description,
        builder,
        edge,
        drag,
        fuel,
        modes,
        gravityRole,
        minView,
        maxView,
        gravityPoints,
        pads,
        zones,
        gates,
        turrets,
        pickups,
        containers,
        mines,
        enemies,
        paths,
        waves,
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of());
  }

  /**
   * A level with everything a level of format 7 had: none of the objects of the team modes.
   *
   * @param formatVersion version of the file format
   * @param name name shown to the player
   * @param width width of the playing field in e
   * @param height height of the playing field in e
   * @param walls solid walls
   * @param bodies planets and moons
   * @param freeBodies loose objects
   * @param spawns start points
   * @param uniformGravity a pull in a fixed direction over the whole field
   * @param deadlyWalls true when any contact with a wall destroys a ship
   * @param description what the level is about
   * @param builder who built the level
   * @param edge what the edge of the field does
   * @param drag the share of its speed an object loses per second
   * @param fuel how much fuel the ships have
   * @param modes the modes the level can be played in
   * @param gravityRole what gravity is for in the level
   * @param minView the closest the camera comes
   * @param maxView the farthest the camera goes by itself
   * @param gravityPoints sources of gravity without a body
   * @param pads landing pads and stations
   * @param zones areas with rules of their own
   * @param gates gates that count when passed
   * @param turrets cannon turrets
   * @param pickups pickups
   * @param containers explosive containers
   * @param mines mines laid out
   * @param enemies ships the computer flies
   * @param paths paths computer ships can follow
   * @param waves the attacks of the mode Waves
   * @param doors doors and locks
   * @param cargo cargo a ship carries on its tether
   */
  public LevelDef(
      int formatVersion,
      String name,
      double width,
      double height,
      List<WallDef> walls,
      List<BodyDef> bodies,
      List<FreeBodyDef> freeBodies,
      List<SpawnDef> spawns,
      Point uniformGravity,
      boolean deadlyWalls,
      String description,
      String builder,
      String edge,
      double drag,
      String fuel,
      List<String> modes,
      String gravityRole,
      double minView,
      double maxView,
      List<GravityPointDef> gravityPoints,
      List<PadDef> pads,
      List<ZoneDef> zones,
      List<GateDef> gates,
      List<TurretDef> turrets,
      List<PickupDef> pickups,
      List<ContainerDef> containers,
      List<MineDef> mines,
      List<EnemyDef> enemies,
      List<PathDef> paths,
      List<WaveDef> waves,
      List<DoorDef> doors,
      List<CargoDef> cargo) {
    this(
        formatVersion,
        name,
        width,
        height,
        walls,
        bodies,
        freeBodies,
        spawns,
        uniformGravity,
        deadlyWalls,
        description,
        builder,
        edge,
        drag,
        fuel,
        modes,
        gravityRole,
        minView,
        maxView,
        gravityPoints,
        pads,
        zones,
        gates,
        turrets,
        pickups,
        containers,
        mines,
        enemies,
        paths,
        waves,
        doors,
        cargo,
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of());
  }

  /** The closest view a level of format 4 is given: the camera's closest view of W2. */
  public static final double DEFAULT_MIN_VIEW = 160;

  /** The farthest view a level of format 4 is given: the camera's farthest view of W2. */
  public static final double DEFAULT_MAX_VIEW = 2400;
}
