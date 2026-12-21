package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.sim.api.DoorState;
import org.junit.jupiter.api.Test;

/**
 * The chevron at a moving door's end (docs/adr/0068): it points the way the end goes, out from the
 * frame while the door closes and back to it while it opens, whichever way the door lies on the
 * screen; and its two arms start on either side of the door's line. The probe image of two upright
 * doors showed it pointing the wrong way; the test of how a door is drawn counted the chevron and
 * did not look where it points.
 *
 * <p>The test cites no requirement: the door's own, FX_R07.03.06, asks for a wall that events open
 * and close, with a state and a speed, and where a mark points shows no clause of that (the second
 * requirements audit of the W7 gate, note 10).
 */
class DoorChevronTest {

  /** A door half out and moving, from the middle of the screen along a direction. */
  private static DrawList.Polyline chevron(double dx, double dy, boolean closing) {
    DrawList out = new DrawList();
    DoorMarks.add(
        new DoorState("dörr", 500, 500, 500 + 200 * dx, 500 + 200 * dy, 20, 0.5, closing, true),
        new CameraState(500, 500, 1.0),
        1000,
        1000,
        1.0,
        out);
    List<DrawList.Polyline> chevrons =
        out.shapes().stream()
            .filter(shape -> shape instanceof DrawList.Polyline)
            .map(shape -> (DrawList.Polyline) shape)
            .filter(line -> line.colour() == Palette.YELLOW && line.size() == 3 && !line.closed())
            .toList();
    assertEquals(1, chevrons.size(), "a moving door has one chevron");
    return chevrons.get(0);
  }

  @Test
  void aMovingDoorsChevronPointsTheWayItsEndGoesWhicheverWayTheDoorLies() {
    double[][] ways = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}, {0.6, 0.8}, {0.8, -0.6}, {-0.6, -0.8}};
    for (double[] way : ways) {
      for (boolean closing : new boolean[] {true, false}) {
        String door =
            "a door along " + way[0] + ", " + way[1] + (closing ? " closing" : " opening");
        DrawList.Polyline chevron = chevron(way[0], way[1], closing);
        // The camera stands on the frame end at one pixel an e, and the screen's y goes up as the
        // world's does: the door's end is a hundred pixels from the screen's middle along it.
        double endX = 500 + 100 * way[0];
        double endY = 500 + 100 * way[1];
        double tipAlong = (chevron.x(1) - endX) * way[0] + (chevron.y(1) - endY) * way[1];
        double tipAcross = (chevron.x(1) - endX) * -way[1] + (chevron.y(1) - endY) * way[0];
        assertEquals(closing ? 9 : -9, tipAlong, 1e-3, door + ": the tip is ahead of the end");
        assertEquals(0, tipAcross, 1e-3, door + ": the tip is on the door's line");
        double firstAlong = (chevron.x(0) - endX) * way[0] + (chevron.y(0) - endY) * way[1];
        double firstAcross = (chevron.x(0) - endX) * -way[1] + (chevron.y(0) - endY) * way[0];
        double lastAlong = (chevron.x(2) - endX) * way[0] + (chevron.y(2) - endY) * way[1];
        double lastAcross = (chevron.x(2) - endX) * -way[1] + (chevron.y(2) - endY) * way[0];
        assertEquals(0, firstAlong, 1e-3, door + ": an arm starts beside the end");
        assertEquals(0, lastAlong, 1e-3, door + ": the other arm starts beside the end");
        assertEquals(9, Math.abs(firstAcross), 1e-3, door + ": an arm starts across the door");
        assertTrue(firstAcross * lastAcross < 0, door + ": the arms start on either side");
      }
    }
  }
}
