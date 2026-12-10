package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.internal.ClientTuning;
import net.force2dev.fysix2.clientcore.internal.SpeedLines;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A successful sling and speed over the soft limit are seen as speed lines (FX_R14.15, the visual
 * half; docs/adr/0105).
 */
class SpeedLinesTest {

  private static final ClientTuning TUNING = ClientFixtures.clientTuning();

  /** A ship flying up and to the right at a given speed. */
  private static ShipState flying(double speed) {
    return new ShipState(0, 0, speed * 0.6, speed * 0.8, 0, 0, 0, 6, false);
  }

  private static List<DrawList.Polyline> lines(SpeedLines lines, ShipState ship, double share) {
    DrawList out = new DrawList();
    lines.add(ship, share, 640, 360, 12, 1, TUNING, out);
    List<DrawList.Polyline> found = new ArrayList<>();
    for (DrawList.Shape shape : out.shapes()) {
      found.add((DrawList.Polyline) shape);
    }
    return found;
  }

  @Test
  @Krav("FX_R14.15")
  void aSlingShowsSpeedLinesThatFadeAway() {
    SpeedLines lines = new SpeedLines(2);
    ShipState ship = flying(300);
    double cap = 450;
    assertEquals(0, lines.share(0, ship, cap, TUNING), "under the limit and no sling: none");
    lines.sling(0, TUNING);
    assertEquals(1, lines.share(0, ship, cap, TUNING), 1e-9, "full at the sling");
    assertEquals(0, lines.share(1, ship, cap, TUNING), "only the slinging player's ship");
    lines.update(0.4);
    assertEquals(0.5, lines.share(0, ship, cap, TUNING), 1e-9, "fading over speedLines.seconds");
    lines.update(0.5);
    assertEquals(0, lines.share(0, ship, cap, TUNING), "and gone");
  }

  @Test
  @Krav("FX_R14.15")
  void speedOverTheSoftLimitShowsMoreLinesTheFasterTheShipFlies() {
    SpeedLines lines = new SpeedLines(1);
    double cap = 450;
    assertEquals(0, lines.share(0, flying(440), cap, TUNING), "under the limit");
    assertEquals(0.25, lines.share(0, flying(550), cap, TUNING), 1e-9, "100 of 400 over");
    assertEquals(1, lines.share(0, flying(1000), cap, TUNING), 1e-9, "at most full");
    assertEquals(
        0,
        lines.share(0, flying(1000), Double.POSITIVE_INFINITY, TUNING),
        "rules without a soft limit show none");
    int few = lines(lines, flying(550), 0.25).size();
    int many = lines(lines, flying(1000), 1).size();
    assertEquals(2, few);
    assertEquals(8, many);
    assertEquals(0, lines(lines, flying(300), 0).size());
  }

  @Test
  @Krav("FX_R14.15")
  void theLinesLieAlongTheShipsWayAndStreamPastIt() {
    SpeedLines lines = new SpeedLines(1);
    ShipState ship = flying(800);
    List<DrawList.Polyline> before = lines(lines, ship, 1);
    for (DrawList.Polyline line : before) {
      double dx = line.x(1) - line.x(0);
      double dy = line.y(1) - line.y(0);
      // Along the way, pointing backward: the ship flies toward (0.6, 0.8).
      assertEquals(-1, (dx * 0.6 + dy * 0.8) / Math.hypot(dx, dy), 1e-5);
      assertEquals(Palette.WHITE, line.colour());
    }
    lines.update(0.02);
    List<DrawList.Polyline> after = lines(lines, ship, 1);
    int moved = 0;
    for (int k = 0; k < before.size(); k++) {
      double along =
          (after.get(k).x(0) - before.get(k).x(0)) * 0.6
              + (after.get(k).y(0) - before.get(k).y(0)) * 0.8;
      moved += along < 0 ? 1 : -1;
    }
    assertTrue(moved > 4, "they stream backward past the ship, most of them: " + moved);
  }

  @Test
  @Krav("FX_R14.15")
  void aMatchDrawsTheLinesOfAPlayersSling() {
    GameViewTest.Duel duel = new GameViewTest.Duel("flyglabb", "modern", 1);
    duel.frames(1);
    int plain = speedLines(duel);
    duel.view.update(
        duel.sim.view(),
        duel.input,
        List.of(new SimEvent.SlingBonus(duel.sim.tick(), 0, "hemma", 40, 120)),
        1.0 / 60);
    assertEquals(plain + 8, speedLines(duel), "a sling's lines, all eight at first");
  }

  /** The faint white lines of two points in a pane. */
  private static int speedLines(GameViewTest.Duel duel) {
    int n = 0;
    for (DrawList.Shape shape : duel.panes().get(0).scene().shapes()) {
      if (shape instanceof DrawList.Polyline line
          && line.size() == 2
          && line.colour() == Palette.WHITE
          && line.strength() > 0.5f
          && line.strength() < 0.56f) {
        n++;
      }
    }
    return n;
  }
}
