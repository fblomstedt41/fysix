package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * The bots' data (FX_R12.02, FX_R12.03, FX_R12.04): the values every bot flies by, and the
 * difficulty levels, which differ in reaction time, aim error, eagerness to attack and whether the
 * aim allows for gravity. Read from {@code data/bots.json} (docs/adr/0063); version 2 adds what the
 * ships the computer flies need (FX_R12.06, FX_R12.07, docs/adr/0065); version 5 how a duel bot
 * slings itself round a body and bends its shots round one, and which levels do (FX_R12.05,
 * docs/adr/0119).
 *
 * @param formatVersion version of the file format, see {@link FormatVersion}
 * @param behaviour the values every bot flies by, whatever its level
 * @param levels the difficulty levels, easiest first
 */
public record BotsDef(int formatVersion, Behaviour behaviour, List<Level> levels) {

  /** The aim does not allow for gravity: the shot and the target are taken to fly straight. */
  public static final String AIM_STRAIGHT = "straight";

  /**
   * The aim allows for gravity as it is now: the pull on the target where it is, none when it has
   * landed, and the pull on the shot halfway to it, as if each were the same all the way. Right in
   * a cave, rough near a planet.
   */
  public static final String AIM_LOCAL = "local";

  /** The aim follows the shot's and the target's predicted paths through the field (FX_R04.21). */
  public static final String AIM_PATH = "path";

  /**
   * The aim follows the paths as {@link #AIM_PATH} does, and when a body stands in that shot's way
   * it searches the headings round the straight line for a shot that gravity bends round the body
   * onto the target (FX_R12.05, docs/adr/0119); it does not fire at a target no such shot finds.
   */
  public static final String AIM_CURVED = "curved";

  /** How a level's aim may allow for gravity. */
  public static final List<String> AIMS = List.of(AIM_STRAIGHT, AIM_LOCAL, AIM_PATH, AIM_CURVED);

  /**
   * The numbers of {@link Behaviour} that are whole: {@code defendEvery}, a count of ships, and the
   * curved aim's counts of headings, {@code curveHeadings} and {@code curveNarrow}, which bound
   * what a decision costs (docs/adr/0119). A factor would make a fraction of them, or pass their
   * bounds, so no personality's trait may change them (docs/adr/0092, addendum of 2026-12-10).
   */
  public static final List<String> WHOLE_VALUES =
      List.of("defendEvery", "curveHeadings", "curveNarrow");

  /** Copies the list; a file without one is wrong. */
  public BotsDef {
    if (levels == null) {
      throw new IllegalArgumentException("levels: must be a list");
    }
    levels = List.copyOf(levels);
  }

  /**
   * A difficulty level by its id.
   *
   * @param id the level's id
   * @return the level
   * @throws IllegalArgumentException when there is no level with that id
   */
  public Level level(String id) {
    for (Level level : levels) {
      if (level.id().equals(id)) {
        return level;
      }
    }
    throw new IllegalArgumentException("no bot level '" + id + "'");
  }

  /**
   * The values every bot flies by. Distances are in e, times in seconds, angles in radians, shares
   * from 0 to 1.
   *
   * @param lookAhead how far ahead, in seconds of coasting beyond its reaction time, the bot looks
   *     for a body, a wall or the edge of the field in its way (FX_R12.03)
   * @param pathStep the time between two points of that path that it checks
   * @param margin how near a wall or the edge, beyond its own radius, counts as danger
   * @param contactGap ships whose hulls are nearer than this count as touching, and the bot pulls
   *     away from the other ship
   * @param dodgeTime a shot of another team that will pass within reach within this time is fire to
   *     dodge
   * @param dodgeMargin how near beyond the two radii a shot's passing counts as a hit
   * @param dodgeBelow it dodges only when its shield is below this share of a full one; above, it
   *     lets the shield take the shot and keeps fighting
   * @param refuelBelow below this share of a full tank the bot goes to a pad that gives fuel, when
   *     the level has one for its team
   * @param repairBelow below this share of a whole hull it goes to a pad that mends
   * @param serviceUntil it stays landed on the pad until it has this share of what it came for
   * @param serviceGiveUp a trip to a pad that has not ended on the pad after this many seconds is
   *     given up, and it tries no more in that life
   * @param padApproach how high above the pad it starts its descent
   * @param descentSpeed how fast it sinks onto the pad, and the most it moves sideways meanwhile
   * @param landingTilt the most its nose leans from straight up as it sinks, so that it lands
   * @param cruiseSpeed the speed it keeps toward a pad or the place it holds
   * @param steerGain how hard it corrects its velocity: the inverse of the time it gives itself to
   *     make up a difference
   * @param placeGain how fast it closes on a place it heads for, in e/s for each e away; well below
   *     the steer gain, so that it comes to rest there instead of swinging past
   * @param aligned it gives gas only when its nose is this close to where it wants to push
   * @param closeIn the share of its firing range within which it stops closing in on its target
   * @param approachSpeed the fastest it closes in on its target, before its eagerness
   * @param standoff how high above a landed target it climbs to fire down at it; where nothing
   *     pulls, nearer than this to a landed target it backs away to get room to aim
   * @param firingRange the farthest it fires at a target, before its eagerness
   * @param aimed it fires when its nose is this close to the aim
   * @param orbitPull with no one to fight, it holds an orbit round a body that pulls harder than
   *     this at its place, in e/s², and otherwise hovers where it is
   * @param detourOffsets the sideways offsets from the middle of the line to a target behind a
   *     wall, tried in this order, for a place from which the target can be seen
   * @param detourSteps the distances up, down and to the sides of the bot and the target, tried in
   *     this order, for such a place
   * @param notice a computer ship that follows a path, guards a zone or escorts takes on a ship of
   *     another team within this distance (of itself, or of the ship it escorts), and one that
   *     flees keeps this far from such a ship
   * @param waypoint how near a point of its path a computer ship must come for it to count as
   *     reached
   * @param escortDistance how far behind the ship it escorts a computer ship keeps
   * @param mineSpacing how far a computer ship that lays mines flies from its last mine before it
   *     lays the next
   * @param bombMiss a computer ship that carries bombs lets one go when the bomb's predicted path
   *     passes this near the target's
   * @param defendEvery in a team mode, of a team of this many ships or more every so many, the last
   *     of each so many by slot, defends instead of going for the other team's flag; in Håll zonen
   *     and Samlarkamp, of a team of n ships, the first {@code ceil(n / defendEvery)} keep to their
   *     task, holding the zone nearest them or collecting, and the others contest, going to a zone
   *     another team holds alone or after its crystals; first are the ships whose bots' personality
   *     is not known, as a person's, by slot, then the least cautious bots, of the same caution the
   *     more aggressive, then by slot (docs/adr/0109); a whole number, 2 or more (docs/adr/0081,
   *     0088, 0096)
   * @param ballWait in Boll, how far from the ball the ship of its team nearest it waits to hook
   *     it, as a share of the tether's length
   * @param ballGuard in Boll, how far from its own goal toward the ball a defender waits, as a
   *     share of the way
   * @param hookReach in Boll, how near the ball, as a share of the tether's length, it presses to
   *     hook it
   * @param burstAbove a duel bot lights its afterburner only while its tank holds more than this
   *     share of the most fuel it has had: a burst burns twenty times the engine's fuel a second
   *     (docs/adr/0092)
   * @param slingPass a duel bot of a level that slings (FX_R12.05, docs/adr/0119), whose target
   *     lies beyond a body whose near zone, three of its radii, the straight line to the target
   *     crosses, flies round that body instead of at it: it heads past the body on the side the
   *     line passes it, for a pass no farther from the body's centre than this many of its radii,
   *     and no nearer than its own radius and its margin from the surface; more than 1 and less
   *     than 3, so that the pass lies in the near zone
   * @param slingEntry the speed it comes at the body with, as a share of the escape speed from the
   *     body's surface: the sling bonus wants half of it (FX_R04.14)
   * @param slingLook how far ahead, in seconds, it follows its coasting path to see whether the
   *     pass it heads for will come; while it will, it coasts with its nose on its aim
   * @param slingGiveUp a sling that has not taken it into the near zone and out again within this
   *     many seconds is given up
   * @param slingRest after a sling it flies none for this many seconds
   * @param curveSpan a level that aims curved searches the headings this far either side of the
   *     straight line to the target, in radians
   * @param curveHeadings how many headings, evenly spread over that span, it tries first; a whole
   *     number, 2 or more
   * @param curveNarrow how many times it then halves the spacing round the best heading found and
   *     tries the heading either side; a whole number. A search follows {@code curveHeadings + 2 ×
   *     curveNarrow} shots' paths and the target's, and no more
   * @param curveMiss a heading whose shot's path passes the target's this near or nearer is a shot
   *     to fire
   * @param curveAimed it fires such a shot only when its nose is this close to the heading, in
   *     radians: the window round a body is narrow
   */
  public record Behaviour(
      double lookAhead,
      double pathStep,
      double margin,
      double contactGap,
      double dodgeTime,
      double dodgeMargin,
      double dodgeBelow,
      double refuelBelow,
      double repairBelow,
      double serviceUntil,
      double serviceGiveUp,
      double padApproach,
      double descentSpeed,
      double landingTilt,
      double cruiseSpeed,
      double steerGain,
      double placeGain,
      double aligned,
      double closeIn,
      double approachSpeed,
      double standoff,
      double firingRange,
      double aimed,
      double orbitPull,
      List<Double> detourOffsets,
      List<Double> detourSteps,
      double notice,
      double waypoint,
      double escortDistance,
      double mineSpacing,
      double bombMiss,
      double defendEvery,
      double ballWait,
      double ballGuard,
      double hookReach,
      double burstAbove,
      double slingPass,
      double slingEntry,
      double slingLook,
      double slingGiveUp,
      double slingRest,
      double curveSpan,
      double curveHeadings,
      double curveNarrow,
      double curveMiss,
      double curveAimed) {

    /** Copies the lists; a file without them is wrong. */
    public Behaviour {
      if (detourOffsets == null || detourSteps == null) {
        throw new IllegalArgumentException("detourOffsets, detourSteps: must be lists");
      }
      detourOffsets = List.copyOf(detourOffsets);
      detourSteps = List.copyOf(detourSteps);
    }

    /**
     * The values as format 4 had them, with the values of slinging and of the curved aim the game
     * shipped when format 5 came (docs/adr/0119); only a level that slings or aims curved uses
     * them.
     *
     * @param lookAhead see the record
     * @param pathStep see the record
     * @param margin see the record
     * @param contactGap see the record
     * @param dodgeTime see the record
     * @param dodgeMargin see the record
     * @param dodgeBelow see the record
     * @param refuelBelow see the record
     * @param repairBelow see the record
     * @param serviceUntil see the record
     * @param serviceGiveUp see the record
     * @param padApproach see the record
     * @param descentSpeed see the record
     * @param landingTilt see the record
     * @param cruiseSpeed see the record
     * @param steerGain see the record
     * @param placeGain see the record
     * @param aligned see the record
     * @param closeIn see the record
     * @param approachSpeed see the record
     * @param standoff see the record
     * @param firingRange see the record
     * @param aimed see the record
     * @param orbitPull see the record
     * @param detourOffsets see the record
     * @param detourSteps see the record
     * @param notice see the record
     * @param waypoint see the record
     * @param escortDistance see the record
     * @param mineSpacing see the record
     * @param bombMiss see the record
     * @param defendEvery see the record
     * @param ballWait see the record
     * @param ballGuard see the record
     * @param hookReach see the record
     * @param burstAbove see the record
     */
    public Behaviour(
        double lookAhead,
        double pathStep,
        double margin,
        double contactGap,
        double dodgeTime,
        double dodgeMargin,
        double dodgeBelow,
        double refuelBelow,
        double repairBelow,
        double serviceUntil,
        double serviceGiveUp,
        double padApproach,
        double descentSpeed,
        double landingTilt,
        double cruiseSpeed,
        double steerGain,
        double placeGain,
        double aligned,
        double closeIn,
        double approachSpeed,
        double standoff,
        double firingRange,
        double aimed,
        double orbitPull,
        List<Double> detourOffsets,
        List<Double> detourSteps,
        double notice,
        double waypoint,
        double escortDistance,
        double mineSpacing,
        double bombMiss,
        double defendEvery,
        double ballWait,
        double ballGuard,
        double hookReach,
        double burstAbove) {
      this(
          lookAhead,
          pathStep,
          margin,
          contactGap,
          dodgeTime,
          dodgeMargin,
          dodgeBelow,
          refuelBelow,
          repairBelow,
          serviceUntil,
          serviceGiveUp,
          padApproach,
          descentSpeed,
          landingTilt,
          cruiseSpeed,
          steerGain,
          placeGain,
          aligned,
          closeIn,
          approachSpeed,
          standoff,
          firingRange,
          aimed,
          orbitPull,
          detourOffsets,
          detourSteps,
          notice,
          waypoint,
          escortDistance,
          mineSpacing,
          bombMiss,
          defendEvery,
          ballWait,
          ballGuard,
          hookReach,
          burstAbove,
          2.0,
          0.6,
          4,
          15,
          10,
          1.3,
          24,
          6,
          4,
          0.02);
    }

    /**
     * The values as format 3 had them, with the afterburner's share the game shipped when format 4
     * came (docs/adr/0092): a duel bot lights its afterburner only while its tank holds more than
     * 0.8 of the most it has had.
     *
     * @param lookAhead see the record
     * @param pathStep see the record
     * @param margin see the record
     * @param contactGap see the record
     * @param dodgeTime see the record
     * @param dodgeMargin see the record
     * @param dodgeBelow see the record
     * @param refuelBelow see the record
     * @param repairBelow see the record
     * @param serviceUntil see the record
     * @param serviceGiveUp see the record
     * @param padApproach see the record
     * @param descentSpeed see the record
     * @param landingTilt see the record
     * @param cruiseSpeed see the record
     * @param steerGain see the record
     * @param placeGain see the record
     * @param aligned see the record
     * @param closeIn see the record
     * @param approachSpeed see the record
     * @param standoff see the record
     * @param firingRange see the record
     * @param aimed see the record
     * @param orbitPull see the record
     * @param detourOffsets see the record
     * @param detourSteps see the record
     * @param notice see the record
     * @param waypoint see the record
     * @param escortDistance see the record
     * @param mineSpacing see the record
     * @param bombMiss see the record
     * @param defendEvery see the record
     * @param ballWait see the record
     * @param ballGuard see the record
     * @param hookReach see the record
     */
    public Behaviour(
        double lookAhead,
        double pathStep,
        double margin,
        double contactGap,
        double dodgeTime,
        double dodgeMargin,
        double dodgeBelow,
        double refuelBelow,
        double repairBelow,
        double serviceUntil,
        double serviceGiveUp,
        double padApproach,
        double descentSpeed,
        double landingTilt,
        double cruiseSpeed,
        double steerGain,
        double placeGain,
        double aligned,
        double closeIn,
        double approachSpeed,
        double standoff,
        double firingRange,
        double aimed,
        double orbitPull,
        List<Double> detourOffsets,
        List<Double> detourSteps,
        double notice,
        double waypoint,
        double escortDistance,
        double mineSpacing,
        double bombMiss,
        double defendEvery,
        double ballWait,
        double ballGuard,
        double hookReach) {
      this(
          lookAhead,
          pathStep,
          margin,
          contactGap,
          dodgeTime,
          dodgeMargin,
          dodgeBelow,
          refuelBelow,
          repairBelow,
          serviceUntil,
          serviceGiveUp,
          padApproach,
          descentSpeed,
          landingTilt,
          cruiseSpeed,
          steerGain,
          placeGain,
          aligned,
          closeIn,
          approachSpeed,
          standoff,
          firingRange,
          aimed,
          orbitPull,
          detourOffsets,
          detourSteps,
          notice,
          waypoint,
          escortDistance,
          mineSpacing,
          bombMiss,
          defendEvery,
          ballWait,
          ballGuard,
          hookReach,
          0.8);
    }

    /**
     * The values as format 2 had them, with the team modes' values the game shipped when format 3
     * came (docs/adr/0088): every third ship of a team of three or more defends; in Boll a ship
     * waits 0.7 of the tether's length from the ball, a defender 0.3 of the way from its goal, and
     * it hooks within 0.97 of the tether's length.
     *
     * @param lookAhead see the record
     * @param pathStep see the record
     * @param margin see the record
     * @param contactGap see the record
     * @param dodgeTime see the record
     * @param dodgeMargin see the record
     * @param dodgeBelow see the record
     * @param refuelBelow see the record
     * @param repairBelow see the record
     * @param serviceUntil see the record
     * @param serviceGiveUp see the record
     * @param padApproach see the record
     * @param descentSpeed see the record
     * @param landingTilt see the record
     * @param cruiseSpeed see the record
     * @param steerGain see the record
     * @param placeGain see the record
     * @param aligned see the record
     * @param closeIn see the record
     * @param approachSpeed see the record
     * @param standoff see the record
     * @param firingRange see the record
     * @param aimed see the record
     * @param orbitPull see the record
     * @param detourOffsets see the record
     * @param detourSteps see the record
     * @param notice see the record
     * @param waypoint see the record
     * @param escortDistance see the record
     * @param mineSpacing see the record
     * @param bombMiss see the record
     */
    public Behaviour(
        double lookAhead,
        double pathStep,
        double margin,
        double contactGap,
        double dodgeTime,
        double dodgeMargin,
        double dodgeBelow,
        double refuelBelow,
        double repairBelow,
        double serviceUntil,
        double serviceGiveUp,
        double padApproach,
        double descentSpeed,
        double landingTilt,
        double cruiseSpeed,
        double steerGain,
        double placeGain,
        double aligned,
        double closeIn,
        double approachSpeed,
        double standoff,
        double firingRange,
        double aimed,
        double orbitPull,
        List<Double> detourOffsets,
        List<Double> detourSteps,
        double notice,
        double waypoint,
        double escortDistance,
        double mineSpacing,
        double bombMiss) {
      this(
          lookAhead,
          pathStep,
          margin,
          contactGap,
          dodgeTime,
          dodgeMargin,
          dodgeBelow,
          refuelBelow,
          repairBelow,
          serviceUntil,
          serviceGiveUp,
          padApproach,
          descentSpeed,
          landingTilt,
          cruiseSpeed,
          steerGain,
          placeGain,
          aligned,
          closeIn,
          approachSpeed,
          standoff,
          firingRange,
          aimed,
          orbitPull,
          detourOffsets,
          detourSteps,
          notice,
          waypoint,
          escortDistance,
          mineSpacing,
          bombMiss,
          3,
          0.7,
          0.3,
          0.97);
    }
  }

  /**
   * A difficulty level (FX_R12.04).
   *
   * @param id the level's name in the program, such as {@code easy}
   * @param reactionTime how often the bot thinks again, in seconds; between times it keeps to its
   *     plan
   * @param aimError the most its aim is off, in radians, drawn anew each time it thinks
   * @param eagerness from 0 to 1: the share of the firing range it fires within, and of the speed
   *     it closes in at
   * @param aim whether and how the aim allows for gravity: one of {@link #AIMS}
   * @param slings whether a duel bot of the level slings itself round a body that stands between it
   *     and its target (FX_R12.05, docs/adr/0119); a ship the computer flies in a wave or a mission
   *     never does
   */
  public record Level(
      String id,
      double reactionTime,
      double aimError,
      double eagerness,
      String aim,
      boolean slings) {

    /**
     * A level as format 4 had it: it does not sling.
     *
     * @param id see the record
     * @param reactionTime see the record
     * @param aimError see the record
     * @param eagerness see the record
     * @param aim see the record
     */
    public Level(String id, double reactionTime, double aimError, double eagerness, String aim) {
      this(id, reactionTime, aimError, eagerness, aim, false);
    }
  }
}
