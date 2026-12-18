package net.force2dev.fysix2.ai;

import java.util.List;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.GateDef;
import net.force2dev.fysix2.format.api.PadDef;
import net.force2dev.fysix2.format.api.PickupDef;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.MatchStatus;
import net.force2dev.fysix2.sim.api.MissionStatus;
import net.force2dev.fysix2.sim.api.MotherShipState;
import net.force2dev.fysix2.sim.api.PredictedPath;
import net.force2dev.fysix2.sim.api.RaceStatus;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.ShipStatus;
import net.force2dev.fysix2.sim.api.ShotState;
import net.force2dev.fysix2.sim.api.TurretState;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.sim.api.WaveState;
import net.force2dev.fysix2.sim.api.WavesStatus;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * A world as a simulation has it, but for a few things a test sets, so that a bot can be shown a
 * moment where two of its behaviours apply at once: shots added on their way, and one ship's hull
 * and shield. Everything else is the world's own.
 */
final class AlteredView implements WorldView {

  private final WorldView world;
  private final List<ShotState> shots;
  private final int slot;
  private final double hull;
  private final double shield;

  /**
   * The world with shots added and a ship's hull and shield set.
   *
   * @param world the simulation's world
   * @param shots shots on their way besides the world's own
   * @param slot the ship whose hull and shield are set
   * @param hull its hull, or NaN to keep the world's
   * @param shield its shield, or NaN to keep the world's
   */
  AlteredView(WorldView world, List<ShotState> shots, int slot, double hull, double shield) {
    this.world = world;
    this.shots = List.copyOf(shots);
    this.slot = slot;
    this.hull = hull;
    this.shield = shield;
  }

  @Override
  public ShipStatus status(int index) {
    ShipStatus s = world.status(index);
    if (index != slot) {
      return s;
    }
    return new ShipStatus(
        Double.isNaN(hull) ? s.hull() : hull,
        Double.isNaN(shield) ? s.shield() : shield,
        s.energy(),
        s.fuel(),
        s.destroyed(),
        s.team(),
        s.lives(),
        s.respawnIn(),
        s.invulnerable(),
        s.afterburner(),
        s.braking(),
        s.ability(),
        s.rounds(),
        s.mass(),
        s.acceleration(),
        s.massChange(),
        s.sizeChange(),
        s.changeLeft());
  }

  @Override
  public int shotCount() {
    return world.shotCount() + shots.size();
  }

  @Override
  public ShotState shot(int index) {
    return index < world.shotCount() ? world.shot(index) : shots.get(index - world.shotCount());
  }

  @Override
  public long tick() {
    return world.tick();
  }

  @Override
  public double width() {
    return world.width();
  }

  @Override
  public double height() {
    return world.height();
  }

  @Override
  public int shipCount() {
    return world.shipCount();
  }

  @Override
  public ShipState ship(int index) {
    return world.ship(index);
  }

  @Override
  public MatchStatus match() {
    return world.match();
  }

  @Override
  public RaceStatus race(int index) {
    return world.race(index);
  }

  @Override
  public List<GateDef> gates() {
    return world.gates();
  }

  @Override
  public EnemyDef enemy(int index) {
    return world.enemy(index);
  }

  @Override
  public WavesStatus waves() {
    return world.waves();
  }

  @Override
  public MissionStatus mission() {
    return world.mission();
  }

  @Override
  public net.force2dev.fysix2.sim.api.TeamStatus teams() {
    return world.teams();
  }

  @Override
  public List<net.force2dev.fysix2.format.api.BaseDef> bases() {
    return world.bases();
  }

  @Override
  public List<PadDef> pads() {
    return world.pads();
  }

  @Override
  public int bodyCount() {
    return world.bodyCount();
  }

  @Override
  public BodyState body(int index) {
    return world.body(index);
  }

  @Override
  public int freeBodyCount() {
    return world.freeBodyCount();
  }

  @Override
  public FreeBodyState freeBody(int index) {
    return world.freeBody(index);
  }

  @Override
  public List<PickupDef> pickups() {
    return world.pickups();
  }

  @Override
  public List<MotherShipState> motherShips() {
    return world.motherShips();
  }

  @Override
  public int turretCount() {
    return world.turretCount();
  }

  @Override
  public TurretState turret(int index) {
    return world.turret(index);
  }

  @Override
  public List<net.force2dev.fysix2.sim.api.TetherState> tethers() {
    return world.tethers();
  }

  @Override
  public int doorCount() {
    return world.doorCount();
  }

  @Override
  public net.force2dev.fysix2.sim.api.DoorState door(int index) {
    return world.door(index);
  }

  @Override
  public int waveCount() {
    return world.waveCount();
  }

  @Override
  public WaveState wave(int index) {
    return world.wave(index);
  }

  @Override
  public List<WallDef> walls() {
    return world.walls();
  }

  @Override
  public List<net.force2dev.fysix2.sim.api.WornWall> wornWalls() {
    return world.wornWalls();
  }

  @Override
  public Vec2 gravityAt(double x, double y) {
    return world.gravityAt(x, y);
  }

  @Override
  public String placementProblem(double x, double y, double radius) {
    return world.placementProblem(x, y, radius);
  }

  @Override
  public double pullFrom(int body, double x, double y) {
    return world.pullFrom(body, x, y);
  }

  @Override
  public double escapeSpeedAt(double x, double y) {
    return world.escapeSpeedAt(x, y);
  }

  @Override
  public PredictedPath predictPath(
      double x, double y, double velocityX, double velocityY, double seconds, int points) {
    return world.predictPath(x, y, velocityX, velocityY, seconds, points);
  }
}
