package net.force2dev.fysix2.format.api;

/**
 * A planet, moon or star: a gravity source with a solid surface (FX_R04.05). A star's surface
 * destroys, and its heat hurts (FX_R07.03.02).
 *
 * <p>The pull at distance {@code r} from the centre is {@code surfaceGravity * (radius / r) ^
 * falloff}, faded to zero over the last fifth of {@code range}. It never exceeds {@code
 * surfaceGravity}, and it is the same for every object regardless of mass.
 *
 * @param id name of the body, unique within the level
 * @param x x of the centre at time zero; ignored when the body has an orbit
 * @param y y of the centre at time zero; ignored when the body has an orbit
 * @param radius where the solid surface is
 * @param surfaceGravity pull at the surface, in e/s²
 * @param falloff how fast the pull weakens with distance, 0 to 3; 2 is Newton
 * @param range distance from the centre beyond which there is no pull
 * @param orbit the path the body follows, or null for a body that stands still
 * @param slingBonus the share of its speed a ship gains when it has swung half way around the body
 *     and leaves it, 0 to 0.5; 0 for none (FX_R04.14). New in level format 2.
 * @param star what makes the body a star: a surface that destroys and a heat that hurts; null for a
 *     planet or moon (FX_R07.03.02). New in level format 6.
 * @param atmosphere the body's shell of air, which slows what moves through it; null for a body
 *     without (FX_R04.30, docs/adr/0086). New in level format 8.
 */
public record BodyDef(
    String id,
    double x,
    double y,
    double radius,
    double surfaceGravity,
    double falloff,
    double range,
    OrbitDef orbit,
    double slingBonus,
    StarDef star,
    AtmosphereDef atmosphere) {

  /**
   * A body as format 7 had it: without an atmosphere.
   *
   * @param id name of the body, unique within the level
   * @param x x of the centre at time zero
   * @param y y of the centre at time zero
   * @param radius where the solid surface is
   * @param surfaceGravity pull at the surface, in e/s²
   * @param falloff how fast the pull weakens with distance, 0 to 3
   * @param range distance from the centre beyond which there is no pull
   * @param orbit the path the body follows, or null for a body that stands still
   * @param slingBonus the share of its speed a ship gains when it has swung half way around
   * @param star what makes the body a star, or null for a planet or moon
   */
  public BodyDef(
      String id,
      double x,
      double y,
      double radius,
      double surfaceGravity,
      double falloff,
      double range,
      OrbitDef orbit,
      double slingBonus,
      StarDef star) {
    this(id, x, y, radius, surfaceGravity, falloff, range, orbit, slingBonus, star, null);
  }

  /**
   * A planet or moon, as format 5 had it: not a star.
   *
   * @param id name of the body, unique within the level
   * @param x x of the centre at time zero
   * @param y y of the centre at time zero
   * @param radius where the solid surface is
   * @param surfaceGravity pull at the surface, in e/s²
   * @param falloff how fast the pull weakens with distance, 0 to 3
   * @param range distance from the centre beyond which there is no pull
   * @param orbit the path the body follows, or null for a body that stands still
   * @param slingBonus the share of its speed a ship gains when it has swung half way around
   */
  public BodyDef(
      String id,
      double x,
      double y,
      double radius,
      double surfaceGravity,
      double falloff,
      double range,
      OrbitDef orbit,
      double slingBonus) {
    this(id, x, y, radius, surfaceGravity, falloff, range, orbit, slingBonus, null, null);
  }
}
