package net.force2dev.fysix2.sim.api;

import java.util.List;
import net.force2dev.fysix2.format.api.BaseDef;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.GateDef;
import net.force2dev.fysix2.format.api.PadDef;
import net.force2dev.fysix2.format.api.PickupDef;
import net.force2dev.fysix2.format.api.WallDef;

/**
 * Read-only view of the simulated world, for rendering, particles, the camera, bots and the editor.
 *
 * <p>Holders of a view can look but never change anything, which is what guarantees that particles
 * and other presentation code cannot affect the outcome of a match (FX_R05.15). Queries are added
 * by the waves that need them; existing queries do not change meaning.
 */
public interface WorldView {

  /**
   * The number of steps the world has taken.
   *
   * @return the tick number of the state this view shows
   */
  long tick();

  /**
   * Width of the playing field.
   *
   * @return the width in e
   */
  double width();

  /**
   * Height of the playing field.
   *
   * @return the height in e
   */
  double height();

  /**
   * Number of ships, one per slot: the players' slots first, then those of the ships the computer
   * flies (docs/adr/0065).
   *
   * @return the number of ships
   */
  int shipCount();

  /**
   * The ship of a slot.
   *
   * @param slot 0 to {@link #shipCount()} - 1
   * @return the ship's current state
   */
  ShipState ship(int slot);

  /**
   * What the ship of a slot has left: hull, shield, energy, fuel, whether it is destroyed, and its
   * team (FX_R03.08).
   *
   * @param slot 0 to {@link #shipCount()} - 1
   * @return the ship's resources
   */
  ShipStatus status(int slot);

  /**
   * How the match stands: whether it is over, who won, and the time left (FX_R09.01.01).
   *
   * @return the match's state; the flight lab's world is never over and has no time limit
   */
  MatchStatus match();

  /**
   * How far a ship has come in a race (FX_R09.05).
   *
   * @param slot the ship's slot
   * @return its progress; in a match that is not a race, no gates and a time of 0
   */
  RaceStatus race(int slot);

  /**
   * The race's gates, as the level gives them (FX_R07.03.10).
   *
   * @return the gates; empty on a level without
   */
  List<GateDef> gates();

  /**
   * The computer ship a slot flies (FX_R12.06, FX_R12.07): its class, team, behaviour and what the
   * behaviour names, as the level gives it. The slots after the players' are the computer's, in the
   * order {@link Simulations#create} gives; a slot of the mode Waves flies the ships of one wave
   * after another, and this is the one it flies now or flew last; a slot of a mission's group has
   * its ship from the moment an event sends the group in; a slot of a mother ship's fighters flies
   * one made for each fighter it launches, of its launch class and its team, that hunts, named
   * after the mother ship and the fighter's number (docs/adr/0084).
   *
   * @param slot 0 to {@link #shipCount()} - 1
   * @return the ship as the level has it, or null for a player's slot, and for a computer's slot
   *     that has not yet had a ship
   */
  EnemyDef enemy(int slot);

  /**
   * How far the mode Waves has come (FX_R09.01.04).
   *
   * @return the wave that is coming or under way, and how many there are; all zero when the match
   *     is not of that mode
   */
  WavesStatus waves();

  /**
   * How the mission stands (FX_R10.02–FX_R10.05, FX_R10.08, FX_R10.09): its goals, counters, flags,
   * timers, the pickups the player holds, and the checkpoint saved last.
   *
   * @return the mission's state; {@link MissionStatus#NONE} when the match is no mission
   */
  MissionStatus mission();

  /**
   * The state of a match of a team mode: points, flags, what the ships carry and who holds each
   * zone (docs/adr/0081).
   *
   * @return the state; {@link TeamStatus#NONE} in a match of any other mode, and in the flight lab
   */
  TeamStatus teams();

  /**
   * The bases and goals of a match of a team mode that has them: Erövra flaggan, Samlarkamp and
   * Boll (FX_R07.03.13); a base of every team only in Samlarkamp, where it is one.
   *
   * @return the bases, in the level's order; empty in any other match
   */
  List<BaseDef> bases();

  /**
   * The level's pads, as the level gives them (FX_R07.03.08): where a landed ship is given fuel, is
   * mended or changes its equipment, so that a bot can find one (FX_R12.02). A pad is also a wall,
   * among {@link #walls()}, named as the pad.
   *
   * @return the pads; empty on a level without
   */
  List<PadDef> pads();

  /**
   * The number of shots in flight.
   *
   * @return 0 to {@link SimConstants#MAX_SHOTS}
   */
  int shotCount();

  /**
   * A shot in flight. The order of the shots may change from one step to the next.
   *
   * @param index 0 to {@link #shotCount()} - 1
   * @return the shot's current state
   */
  ShotState shot(int index);

  /**
   * Number of planets, moons and stars.
   *
   * @return the number of bodies
   */
  int bodyCount();

  /**
   * A planet, moon or star.
   *
   * @param index 0 to {@link #bodyCount()} - 1, in level order
   * @return the body's current state
   */
  BodyState body(int index);

  /**
   * Number of loose objects.
   *
   * @return the number of free bodies
   */
  int freeBodyCount();

  /**
   * A loose object.
   *
   * @param index 0 to {@link #freeBodyCount()} - 1, in level order
   * @return the object's current state
   */
  FreeBodyState freeBody(int index);

  /**
   * The level's pickups that no ship has taken yet (FX_R07.03.11).
   *
   * @return the pickups left, in level order; empty on a level without
   */
  List<PickupDef> pickups();

  /**
   * Number of the level's cannon turrets, destroyed or not (FX_R07.03.07).
   *
   * @return the number of turrets
   */
  int turretCount();

  /**
   * One of the level's cannon turrets.
   *
   * @param index 0 to {@link #turretCount()} - 1, in level order
   * @return the turret's current state
   */
  TurretState turret(int index);

  /**
   * The level's mother ships (FX_R03.12, FX_R07.03.17, docs/adr/0084), destroyed or not, with their
   * parts. A mother ship's turrets are among its parts, not among {@link #turret(int)}; its parts
   * are also loose objects of the kind {@link FreeBodyState.Kind#PART} while they stand.
   *
   * @return one per mother ship of the level, in level order; empty for a level without, and in the
   *     flight lab
   */
  List<MotherShipState> motherShips();

  /**
   * Number of the level's doors (FX_R07.03.06).
   *
   * @return the number of doors
   */
  int doorCount();

  /**
   * One of the level's doors: how far it is out, and which way it goes.
   *
   * @param index 0 to {@link #doorCount()} - 1, in level order
   * @return the door's current state
   */
  DoorState door(int index);

  /**
   * The ships' tethers that hold something: a cargo or another ship (FX_R04.24, FX_R06.04.08).
   *
   * @return one per ship whose tether holds something, in slot order; empty when none does
   */
  List<TetherState> tethers();

  /**
   * Number of shockwaves under way (FX_R14.01).
   *
   * @return the number of waves
   */
  int waveCount();

  /**
   * A shockwave under way.
   *
   * @param index 0 to {@link #waveCount()} - 1, oldest first
   * @return the wave's current state
   */
  WaveState wave(int index);

  /**
   * The walls of the level. They do not move. The doors, which do, are not among them: see {@link
   * #door(int)}.
   *
   * @return the walls, in level order
   */
  List<WallDef> walls();

  /**
   * The walls that wear, as they stand (FX_R07.07, docs/adr/0116): for each wall among {@link
   * #walls()} whose material wears, its pieces left and its edges in play. The same list is given
   * until a piece breaks off, so that a picture of it can be kept until then.
   *
   * @return the walls that wear, in the order of {@link #walls()}; empty on a level without
   */
  List<WornWall> wornWalls();

  /**
   * The acceleration that gravity gives any object at a point right now, before the object's own
   * gravity factor.
   *
   * @param x x of the point
   * @param y y of the point
   * @return the summed pull of every body in range, every gravity point in range (FX_R07.03.03),
   *     the zones the point lies in (FX_R07.03.09) and the level's pull in a fixed direction
   *     (FX_R04.10), scaled by the rule set's gravity factor, in e/s²
   */
  Vec2 gravityAt(double x, double y);

  /**
   * Says why a loose object of a given size cannot be put at a point right now, so that a program
   * can ask before it sends the command.
   *
   * @param x x of the centre
   * @param y y of the centre
   * @param radius the object's radius
   * @return what is in the way, or an empty text when the place is free and there is room for one
   *     more object
   */
  String placementProblem(double x, double y, double radius);

  /**
   * The strength of one body's pull at a point right now, before any gravity factor of the rules; a
   * mission's event may have turned it up, down or off (FX_R10.04.25).
   *
   * @param body 0 to {@link #bodyCount()} - 1
   * @param x x of the point
   * @param y y of the point
   * @return the pull toward that body, in e/s²; zero outside its range
   */
  double pullFrom(int body, double x, double y);

  /**
   * The escape speed at a point right now: the speed an object needs there to leave the pull of
   * every body in range. Zero where no body pulls.
   *
   * @param x x of the point
   * @param y y of the point
   * @return the escape speed, in e/s
   */
  double escapeSpeedAt(double x, double y);

  /**
   * Works out where a ship would go from a given state with the engine off: under gravity, the
   * level's drag, the zones' drag and currents, a soft edge's pull and a wrapping edge, with the
   * bodies moving as they will (FX_R04.21). Walls are not considered. Nothing in the world is
   * changed.
   *
   * @param x x of the start
   * @param y y of the start
   * @param velocityX velocity to the right at the start, in e/s
   * @param velocityY velocity upward at the start, in e/s
   * @param seconds how far ahead to look
   * @param points how many positions to return, at least 1
   * @return the expected path; shorter than asked for when it runs into a body
   */
  PredictedPath predictPath(
      double x, double y, double velocityX, double velocityY, double seconds, int points);
}
