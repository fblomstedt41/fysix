package net.force2dev.fysix2.clientcore.api;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What is to be drawn for one frame, in drawing order: later shapes cover earlier ones.
 *
 * <p>Coordinates are screen pixels with the origin in the lower left corner. They are computed
 * relative to the camera before being narrowed to single precision, so a shape far out in a large
 * level is placed as exactly as one at the origin (FX_R18.24).
 */
public final class DrawList {

  /** One thing to draw. */
  public sealed interface Shape permits Polyline, Disc, Dot, Panel {

    /**
     * The colour of the shape.
     *
     * @return one of the base colours
     */
    Palette colour();

    /**
     * How strongly the shape is drawn.
     *
     * @return 0 (invisible) to 1 (full)
     */
    float strength();
  }

  /** A chain of line segments. */
  public static final class Polyline implements Shape {

    private final float[] points;
    private final boolean closed;
    private final Palette colour;
    private final float strength;

    /**
     * Creates a chain of line segments.
     *
     * @param points x, y pairs; the array is kept, so the caller must not change it afterwards
     * @param closed whether the last point connects back to the first
     * @param colour the colour
     * @param strength 0 to 1
     */
    public Polyline(float[] points, boolean closed, Palette colour, float strength) {
      this.points = points;
      this.closed = closed;
      this.colour = colour;
      this.strength = strength;
    }

    /**
     * The number of points.
     *
     * @return the count
     */
    public int size() {
      return points.length / 2;
    }

    /**
     * The x of a point.
     *
     * @param index 0 to {@link #size()} - 1
     * @return pixels from the left edge
     */
    public float x(int index) {
      return points[index * 2];
    }

    /**
     * The y of a point.
     *
     * @param index 0 to {@link #size()} - 1
     * @return pixels from the bottom edge
     */
    public float y(int index) {
      return points[index * 2 + 1];
    }

    /**
     * Whether the last point connects back to the first.
     *
     * @return true for a closed outline
     */
    public boolean closed() {
      return closed;
    }

    @Override
    public Palette colour() {
      return colour;
    }

    @Override
    public float strength() {
      return strength;
    }
  }

  /**
   * A circle.
   *
   * @param x x of the centre
   * @param y y of the centre
   * @param radius the radius in pixels
   * @param filled whether the inside is filled
   * @param colour the colour
   * @param strength 0 to 1
   */
  public record Disc(float x, float y, float radius, boolean filled, Palette colour, float strength)
      implements Shape {}

  /**
   * A small square point, for particles and stars.
   *
   * @param x x of the centre
   * @param y y of the centre
   * @param size side in pixels
   * @param colour the colour
   * @param strength 0 to 1
   */
  public record Dot(float x, float y, float size, Palette colour, float strength)
      implements Shape {}

  /**
   * A filled rectangle: the backdrop under text drawn over the world (FX_R16.20, docs/adr/0103).
   *
   * @param x left edge
   * @param y lower edge
   * @param width width in pixels
   * @param height height in pixels
   * @param colour the colour
   * @param strength 0 to 1
   */
  public record Panel(float x, float y, float width, float height, Palette colour, float strength)
      implements Shape {}

  private final List<Shape> shapes = new ArrayList<>();
  private final float lineWidth;

  /** Creates an empty list whose lines are one pixel wide. */
  public DrawList() {
    this(1f);
  }

  /**
   * Creates an empty list.
   *
   * @param lineWidth the width in pixels of every line and outline in the list, at least 1
   */
  public DrawList(float lineWidth) {
    if (!(lineWidth >= 1f)) {
      throw new IllegalArgumentException("line width must be at least 1 pixel: " + lineWidth);
    }
    this.lineWidth = lineWidth;
  }

  /**
   * The width of every line and outline in the list.
   *
   * @return pixels, at least 1
   */
  public float lineWidth() {
    return lineWidth;
  }

  /**
   * Adds a shape on top of those already added.
   *
   * @param shape the shape
   */
  public void add(Shape shape) {
    shapes.add(shape);
  }

  /**
   * The shapes in drawing order.
   *
   * @return an unmodifiable view
   */
  public List<Shape> shapes() {
    return Collections.unmodifiableList(shapes);
  }
}
