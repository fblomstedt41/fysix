package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.DecorDef;
import net.force2dev.fysix2.format.api.Point;

/**
 * Draws a level's decor (FX_R07.03.18, FX_R07.11, docs/adr/0106): lines behind or in front of the
 * play field that move against the camera at a speed of their own. Decor is the level's picture
 * only; the simulation never sees it, and nothing here asks the world anything.
 *
 * <p>A point of decor stands where the level puts it when the camera looks at the middle of the
 * field. With the camera moved from there, the decor is moved along with it by the share of the
 * move it does not make: a layer at speed 0.4 is carried 0.6 of the camera's move and so seems to
 * move at 0.4 of the field's speed; one at 1.3 is carried back 0.3 and seems to move faster. The
 * zoom is the field's for every layer.
 *
 * <p>Decor is drawn as lines in its colour at its own strength, which the format keeps at {@link
 * DecorDef#MOST_STRENGTH} or less: never filled and never as strong as a wall, so that it is not
 * taken for something solid (FX_R14.19).
 */
public final class DecorMarks {

  private DecorMarks() {}

  /**
   * Adds the decor of one side of the play field: of each side the layer that moves slowest first,
   * so that behind the field the farthest is under the nearer, and in front of it the nearest to
   * the eye is drawn last.
   *
   * @param decor the level's decor
   * @param layer {@link DecorDef#BACK} or {@link DecorDef#FRONT}: only that side's decor is drawn
   * @param fieldWidth the field's width in e
   * @param fieldHeight the field's height in e
   * @param camera where the camera looks
   * @param width width of the pane in pixels
   * @param height height of the pane in pixels
   * @param out receives the lines
   */
  public static void add(
      List<DecorDef> decor,
      String layer,
      double fieldWidth,
      double fieldHeight,
      CameraState camera,
      int width,
      int height,
      DrawList out) {
    lines(
        decor,
        layer,
        camera.x() - fieldWidth / 2,
        camera.y() - fieldHeight / 2,
        camera,
        width,
        height,
        out);
  }

  /**
   * Adds the decor of one side where it stands when the camera looks at the middle of the field, as
   * the editor shows it (FX_R11.18): the camera's place does not move it.
   *
   * @param decor the level's decor
   * @param layer {@link DecorDef#BACK} or {@link DecorDef#FRONT}
   * @param camera where the camera looks
   * @param width width of the canvas in pixels
   * @param height height of the canvas in pixels
   * @param out receives the lines
   */
  public static void addPlaced(
      List<DecorDef> decor, String layer, CameraState camera, int width, int height, DrawList out) {
    lines(decor, layer, 0, 0, camera, width, height, out);
  }

  /** The decor of one side, with the camera this far from the field's middle. */
  private static void lines(
      List<DecorDef> decor,
      String layer,
      double awayX,
      double awayY,
      CameraState camera,
      int width,
      int height,
      DrawList out) {
    List<DecorDef> side = new ArrayList<>();
    for (DecorDef d : decor) {
      if (d.layer().equals(layer)) {
        side.add(d);
      }
    }
    side.sort(Comparator.comparingDouble(DecorDef::speed));
    for (DecorDef d : side) {
      double carried = 1 - d.speed();
      List<Point> points = d.points();
      float[] xy = new float[points.size() * 2];
      for (int i = 0; i < points.size(); i++) {
        xy[i * 2] = camera.screenX(points.get(i).x() + awayX * carried, width);
        xy[i * 2 + 1] = camera.screenY(points.get(i).y() + awayY * carried, height);
      }
      out.add(new DrawList.Polyline(xy, d.closed(), colour(d), (float) d.strength()));
    }
  }

  /**
   * The colour of decor: the white of what is shared, or the blue of what is solid.
   *
   * @param decor the decor
   * @return its colour
   */
  public static Palette colour(DecorDef decor) {
    return DecorDef.SOLID.equals(decor.colour()) ? Palette.SOLID : Palette.WHITE;
  }
}
