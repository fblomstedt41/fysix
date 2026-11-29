package net.force2dev.fysix2.format.api;

/**
 * A planet or moon: a gravity source with a solid surface (FX_R04.05).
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
    double slingBonus) {}
