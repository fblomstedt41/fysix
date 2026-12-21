package net.force2dev.fysix2.sim.api;

import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.sim.internal.LevelRules;
import net.force2dev.fysix2.sim.internal.Tuning;
import net.force2dev.fysix2.sim.internal.World;

/** Creates simulations and checks that a level can be played. */
public final class Simulations {

  private Simulations() {}

  /**
   * Lists what makes a level unplayable under the given tuning. It never throws, whatever the level
   * or the tuning set holds: a value of {@link #tuningNames()} that the set lacks, or holds no
   * number for, is named first and alone ({@code tuning: missing value '…'}), and a level the
   * format would refuse ({@link net.force2dev.fysix2.format.api.LevelChecks#structure}) gives the
   * format's message as its one problem. Otherwise it lists:
   *
   * <ul>
   *   <li>a start point inside a wall or a body, in the path of a moving body, outside the field,
   *       or where gravity is stronger than the ship's engine (FX_R07.09);
   *   <li>a loose object, container, mine or turret that starts inside a wall or a body, or a
   *       pickup whose middle does; a turret or an anchored mine in the path of a moving body; a
   *       mine whose trigger is shorter than a ship's reach to touch it; and more loose objects,
   *       containers, mines and turrets than level A holds with the ships;
   *   <li>on a level for races, a gate whose centre, where a racer comes back, is inside a wall or
   *       a body or outside the field (FX_R09.05);
   *   <li>where the edge wraps, a place along a seam that is open on one side and walled on the
   *       other, for a ship or a loose object, which would come in inside the wall (FX_R04.19);
   *   <li>for a computer ship (FX_R12.07): a path, zone or ship to escort named that the level
   *       lacks, or named in the field its behaviour does not use ({@link
   *       net.force2dev.fysix2.format.api.EnemyDef#uses}); a group no wave sends in; and a wave's
   *       group that no ship is of;
   *   <li>a point of a path that lies outside the field;
   *   <li>since W7 (docs/adr/0068): a door whose end lies outside the field; anything placed where
   *       a door can come, every door counted as a wall closed; a cargo inside or touching a wall,
   *       a body or a door; an anchored loose object that starts moving, or an anchored loose
   *       object or container in the path of a moving body; and cargo counted in level A;
   *   <li>since W9b (docs/adr/0115): a wormhole's mouth whose pair is no other mouth, or one that
   *       does not lead back to it; and a mouth without room for the largest ship round its rim,
   *       clear of the walls, the bodies and the paths of moving bodies, and inside the field; in a
   *       wrapping field by one step more, the longest a shot takes; and walls that wear
   *       (docs/adr/0116) whose bounding boxes together cover more than 16 384 squares of 16 e, the
   *       squares their pieces are cut on.
   * </ul>
   *
   * <p>A wall here is every wall a ship meets in play: the level's own, the slab under each pad,
   * every door as it stands closed, and the wall round a field whose edge is a wall (FX_R07.05,
   * FX_R07.03.08, FX_R07.03.06).
   *
   * @param level the level
   * @param tuning the tuning values the level is to be played with
   * @param players the number of player slots wanted
   * @return the problems, each naming the offending entry; empty when the level can be played
   */
  public static List<String> check(LevelDef level, TuningSet tuning, int players) {
    return LevelRules.problems(level, tuning, players);
  }

  /**
   * Lists what makes a match unplayable: what {@link #check(LevelDef, TuningSet, int)} finds for
   * any of its ship classes, a level not made for the match's mode, a race on a level without a
   * gate, a ship class or a turret that carries a weapon the match does not have, and a turret
   * given a weapon that lays mines, since a turret fires shots. Every start point must fit the
   * largest ship and let the weakest engine lift off, since a ship may come back at any of them;
   * the engine is weighed down by the equipment and the rounds each pilot starts with (FX_R03.06).
   * In the mode Waves the players must share the first player's team (FX_R09.01.04). A computer
   * ship's class must be among the match's {@link MatchSetup#ships()}, carry only weapons the match
   * has, and its place must fit it and let its engine lift off, as a start point's (FX_R12.06). Its
   * place must also leave room, clear of walls and bodies, for a ship it pushes aside when it comes
   * in: its own radius and twice the largest ship's, a player's or the computer's, as a race's gate
   * does. The walls are those of play, the pads' slabs and the wall round the field among them, as
   * for the other check. The level's loose objects, containers, mines and turrets, the players'
   * ships and the computer's slots must together fit level A (FX_R05.01.01): one slot for each
   * computer ship in play from the start and, in the mode Waves, as many as the largest wave sends
   * in, and each mother ship's parts and its fighters' slots. A mother ship must be of a class of
   * the match with parts, its turrets of weapons the match has that fire shots, its fighters of a
   * class of the match of one piece, its path one of the level's for the behaviour that follows
   * one, and every part must start in the field clear of the walls, the bodies and a moving body's
   * path; no part may have another object's name, and a mission may name only parts its class has
   * (docs/adr/0084). A match of a team mode (docs/adr/0081) needs a time limit (FX_R09.03), two to
   * sixteen players, or two to eight in Samlarkamp and Håll zonen, and in Erövra flaggan and Boll
   * the two teams 0 and 1; when it is played by teams 0 and 1 alone, each team needs enough start
   * points of its own and of every team for its ships (FX_R07.03.16); and in Samlarkamp each
   * player's team needs a base of its own or of every team. A limit of points belongs to a team
   * mode only. A weapon of the match, or a ship class of {@link MatchSetup#ships()}, without a name
   * is reported alone, since ships and turrets name their weapons and computer ships their classes,
   * and nothing else can be judged without it; so is a value the match's tuning set lacks, first.
   * Rules that name one weapon the match does not have are reported (docs/adr/0113). Each crew of
   * {@link MatchSetup#crews()} is reported by its index when it names a mother ship the level does
   * not have or one another crew has, has no one aboard, has one player at both posts, names a slot
   * that is no player's, or a player aboard another mother ship or not of the mother ship's team
   * (docs/adr/0117). In the mode Mission the mission is judged first: a mission given, a level of
   * difficulty the game has, one to four players on one team, each flying what the mission starts
   * the players with, and a start point for each (FX_R09.12, docs/adr/0086), every name the mission
   * uses found in the level or the mission, and checkpoints a ship can come back at; a mission that
   * fails these is listed and not played (FX_R10.12, docs/adr/0067). Like the other check it never
   * throws, whatever a level, a class or a mission made in memory holds.
   *
   * @param setup the match
   * @return the problems; empty when the match can be played
   */
  public static List<String> check(MatchSetup setup) {
    return LevelRules.problems(setup);
  }

  /**
   * Creates a match at tick 0: one ship per pilot, of the pilot's class as the setup's rules arm it
   * ({@link Pilot#armedBy}), at the level's start points, under the setup's rules. The slots after
   * the pilots' are the computer's (FX_R12.07): first the level's computer ships in play from the
   * start, in the level's order; then, in the mode Waves, as many as the largest wave sends in, a
   * ship of a group coming into play with the first wave that sends the group in; then, in a
   * mission, one for each ship of each group the mission's {@code send} actions send in, the groups
   * in the order a {@code send} action first names them (the events, and each event's actions, in
   * the mission's order) and each group's ships in the level's order (docs/adr/0067); and last, for
   * each of the level's mother ships in the level's order, as many as it has fighters in play at
   * once, which its hangar launches (docs/adr/0084).
   *
   * @param setup the match
   * @return the simulation
   * @throws IllegalArgumentException listing every problem when {@link #check(MatchSetup)} finds
   *     any
   */
  public static Simulation create(MatchSetup setup) {
    List<String> problems = check(setup);
    if (!problems.isEmpty()) {
      throw new IllegalArgumentException(
          "the match on '"
              + setup.level().name()
              + "' cannot be played: "
              + String.join("; ", problems));
    }
    return new World(setup);
  }

  /**
   * The names of the tuning values the simulation uses. A value with any other name is refused.
   *
   * @return the names, in a fixed order
   */
  public static List<String> tuningNames() {
    return Tuning.names();
  }

  /**
   * Says what is wrong with giving a tuning value to the simulation, so that a program can ask
   * before it sends the command.
   *
   * @param name the name of the value
   * @param value the value
   * @return the problem in words, or an empty text when the simulation would take the value
   */
  public static String tuningProblem(String name, double value) {
    String problem = Tuning.problem(name, value);
    return problem == null ? "" : problem;
  }

  /**
   * Creates a simulation at tick 0 with the seed 0. See {@link #create(LevelDef, TuningSet, int,
   * long)}.
   *
   * @param level the level
   * @param tuning the tuning values
   * @param players the number of player slots, at least 1
   * @return the simulation
   * @throws IllegalArgumentException listing every problem when {@link #check} finds any
   */
  public static Simulation create(LevelDef level, TuningSet tuning, int players) {
    return create(level, tuning, players, 0L);
  }

  /**
   * Creates a simulation at tick 0, with one ship per player slot at the level's start points.
   *
   * @param level the level
   * @param tuning the tuning values
   * @param players the number of player slots, at least 1
   * @param seed the seed of everything random in the match; the same level, tuning values, seed and
   *     input always give the same course (FX_R18.09). Nothing in the simulation is random yet, but
   *     the seed is part of its state from the start so that recordings carry it.
   * @return the simulation
   * @throws IllegalArgumentException listing every problem when {@link #check} finds any, so that
   *     an unplayable level never starts
   */
  public static Simulation create(LevelDef level, TuningSet tuning, int players, long seed) {
    List<String> problems = check(level, tuning, players);
    if (!problems.isEmpty()) {
      throw new IllegalArgumentException(
          "level '" + level.name() + "' cannot be played: " + String.join("; ", problems));
    }
    return new World(level, tuning, players, seed);
  }
}
