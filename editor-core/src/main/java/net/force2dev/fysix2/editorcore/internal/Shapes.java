package net.force2dev.fysix2.editorcore.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.Point;

/** Where an object of a level lies, as the editor shows and places it. */
public final class Shapes {

  private Shapes() {}

  /**
   * The middle of an object: the middle of the box round a wall's or zone's corners, otherwise the
   * place the object gives. A body in orbit gives its own x and y, which its orbit decides over.
   *
   * @param def the object, a record of the level format
   * @return its middle
   */
  public static Point middle(Record def) {
    double[] box = box(def);
    return new Point((box[0] + box[2]) / 2, (box[1] + box[3]) / 2);
  }

  /**
   * The box round an object's corners, or round its place when it has none.
   *
   * @param def the object
   * @return the least x, least y, greatest x and greatest y
   */
  public static double[] box(Record def) {
    double[] box = {
      Double.POSITIVE_INFINITY,
      Double.POSITIVE_INFINITY,
      Double.NEGATIVE_INFINITY,
      Double.NEGATIVE_INFINITY
    };
    List<String> fields = RecordFields.names(def.getClass());
    if (fields.contains("points")) {
      for (Object corner : (List<?>) RecordFields.get(def, "points")) {
        Point p = (Point) corner;
        box[0] = StrictMath.min(box[0], p.x());
        box[1] = StrictMath.min(box[1], p.y());
        box[2] = StrictMath.max(box[2], p.x());
        box[3] = StrictMath.max(box[3], p.y());
      }
    }
    if (fields.contains("x") && fields.contains("y")) {
      double x = (double) RecordFields.get(def, "x");
      double y = (double) RecordFields.get(def, "y");
      box[0] = StrictMath.min(box[0], x);
      box[1] = StrictMath.min(box[1], y);
      box[2] = StrictMath.max(box[2], x);
      box[3] = StrictMath.max(box[3], y);
    }
    if (fields.contains("toX") && fields.contains("toY")) {
      // A door's far end.
      double x = (double) RecordFields.get(def, "toX");
      double y = (double) RecordFields.get(def, "toY");
      box[0] = StrictMath.min(box[0], x);
      box[1] = StrictMath.min(box[1], y);
      box[2] = StrictMath.max(box[2], x);
      box[3] = StrictMath.max(box[3], y);
    }
    if (box[0] > box[2]) {
      return new double[] {0, 0, 0, 0};
    }
    return box;
  }
}
