package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** A predicted path is drawn as the ship would fly it, also across a wrapping edge. */
class PathLineTest {

  @Test
  @Krav("FX_R04.21")
  void aPathThatWrapsIsDrawnInPiecesAndNeverStreaksAcrossTheField() {
    // Up through the top of a field 1,000 e high and in again at the bottom, then out at the
    // right and in at the left (flight lab W5, round 2, D4).
    double[] xs = {500, 500, 500, 500, 500, 980, 20, 60};
    double[] ys = {900, 950, 990, 30, 80, 100, 110, 120};
    CameraState camera = new CameraState(500, 500, 1);
    DrawList out = new DrawList(1f);
    SceneBuilder.addLine(xs, ys, 1000, 1000, camera, 1000, 1000, Palette.WHITE, 1f, out);
    List<DrawList.Polyline> lines = new ArrayList<>();
    for (DrawList.Shape shape : out.shapes()) {
      lines.add((DrawList.Polyline) shape);
    }
    assertEquals(3, lines.size(), "a piece on each side of each crossing");
    assertEquals(List.of(3, 3, 2), lines.stream().map(DrawList.Polyline::size).toList());
    for (DrawList.Polyline line : lines) {
      for (int i = 1; i < line.size(); i++) {
        double step = Math.hypot(line.x(i) - line.x(i - 1), line.y(i) - line.y(i - 1));
        assertTrue(step < 500, "no step across the field: " + step);
      }
    }
    // Without a wrap the same points are one line.
    DrawList straight = new DrawList(1f);
    SceneBuilder.addLine(
        new double[] {100, 200, 300},
        new double[] {100, 100, 100},
        1000,
        1000,
        camera,
        1000,
        1000,
        Palette.WHITE,
        1f,
        straight);
    assertEquals(1, straight.shapes().size());
  }
}
