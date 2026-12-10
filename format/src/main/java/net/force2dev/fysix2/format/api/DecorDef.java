package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * Decor: lines drawn behind or in front of the play field, without physics (FX_R07.03.18,
 * FX_R07.11, docs/adr/0106). Nothing touches decor, nothing is pulled by it, and the simulation
 * never sees it; it is the level's picture, as a nebula far behind or a girder close in front.
 * Level format 9.
 *
 * <p>A layer moves against the camera at a speed of its own, {@link #speed()}: behind the field
 * slower than the field, in front of it faster, so that the far and the near seem far and near. The
 * points are where the decor stands when the camera looks at the middle of the field; the editor
 * shows it there.
 *
 * @param id name of the decor, unique among the level's objects
 * @param layer {@link #BACK} behind the play field, or {@link #FRONT} in front of it
 * @param parallax how much slower, behind, or faster, in front, than the play field the decor moves
 *     against the camera, as a share of the field's speed: 0 moves with the field, 0.5 behind moves
 *     at half its speed and in front at one and a half; at least 0 and less than 1
 * @param points the line's points in e, at least two
 * @param closed true when the line goes on from the last point to the first; a closed line is an
 *     outline, never filled
 * @param colour the colour it is drawn in: one of {@link #COLOURS}
 * @param strength how strongly it is drawn, above 0 and at most {@link #MOST_STRENGTH}
 */
public record DecorDef(
    String id,
    String layer,
    double parallax,
    List<Point> points,
    boolean closed,
    String colour,
    double strength) {

  /** The layer behind the play field. */
  public static final String BACK = "back";

  /** The layer in front of the play field. */
  public static final String FRONT = "front";

  /** The layers decor can lie in. */
  public static final List<String> LAYERS = List.of(BACK, FRONT);

  /** The white of the stars and of what is shared, as style B has it (docs/adr/0100). */
  public static final String WHITE = "white";

  /**
   * The colour of what is solid, as style B has it (docs/adr/0100); as decor never as strong as a
   * wall or a planet is drawn.
   */
  public static final String SOLID = "solid";

  /**
   * The colours decor can have: none of a player, of the computer or of danger, so that decor is
   * never taken for a ship or a warning (FX_R14.19).
   */
  public static final List<String> COLOURS = List.of(WHITE, SOLID);

  /**
   * The strongest decor is drawn: well under half of a wall's line, so that decor is never taken
   * for something solid (FX_R14.19, docs/adr/0106).
   */
  public static final double MOST_STRENGTH = 0.4;

  /** Copies the list. */
  public DecorDef {
    points = List.copyOf(points);
  }

  /**
   * How fast the decor moves against the camera, as a share of the play field's speed: below 1
   * behind the field, above 1 in front of it.
   *
   * @return {@code 1 - parallax} behind, {@code 1 + parallax} in front
   */
  public double speed() {
    return FRONT.equals(layer) ? 1 + parallax : 1 - parallax;
  }
}
