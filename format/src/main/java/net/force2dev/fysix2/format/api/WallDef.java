package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * A solid wall: a closed polygon of a material. The last point connects back to the first.
 *
 * @param id name of the wall, unique within the level
 * @param points the corners in order, at least three
 * @param material how the wall bounces, rubs and hurts (FX_R07.06)
 */
public record WallDef(String id, List<Point> points, Material material) {

  /**
   * What a wall is made of, as factors on the tuning's values for walls: 1 for each is the standard
   * wall, as walls were before they had a material.
   *
   * @param bounce times {@code wall.restitution}: how much of the speed toward the wall comes back
   * @param friction times {@code wall.friction}: how much the wall takes of the speed along it
   * @param damage times {@code damage.wallFactor}: how much a hard contact hurts
   * @param toughness how much hull each small piece of the wall has, worn away by shots, blasts and
   *     hard contacts until it is gone (FX_R07.07); 0 for a wall that does not wear
   */
  public record Material(double bounce, double friction, double damage, double toughness) {

    /** The standard wall, which does not wear. */
    public static final Material STANDARD = new Material(1, 1, 1, 0);

    /**
     * A material that does not wear, as every wall was before walls wore (FX_R07.07).
     *
     * @param bounce times {@code wall.restitution}
     * @param friction times {@code wall.friction}
     * @param damage times {@code damage.wallFactor}
     */
    public Material(double bounce, double friction, double damage) {
      this(bounce, friction, damage, 0);
    }

    /**
     * Tells whether the wall wears away.
     *
     * @return whether its toughness is above 0
     */
    public boolean wears() {
      return toughness > 0;
    }
  }

  /** Copies the corner list. */
  public WallDef {
    points = List.copyOf(points);
    if (material == null) {
      throw new IllegalArgumentException("material must be given; use Material.STANDARD");
    }
  }

  /**
   * A wall of the standard material.
   *
   * @param id name of the wall
   * @param points the corners in order
   */
  public WallDef(String id, List<Point> points) {
    this(id, points, Material.STANDARD);
  }
}
