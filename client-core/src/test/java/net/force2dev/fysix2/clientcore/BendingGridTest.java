package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.internal.BendingGrid;
import net.force2dev.fysix2.clientcore.internal.ClientTuning;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.sim.api.WaveState;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The background grid bends in toward the bodies in proportion to the pull and ripples with the
 * pressure waves, and can be turned off (FX_R14.10, docs/adr/0105).
 */
class BendingGridTest {

  private static final ClientTuning TUNING = ClientFixtures.clientTuning();

  /** The fixtures' planet: at (99 000, 49 000), radius 300, pulling out to 2000 e. */
  private static final double PLANET_X = 99_000;

  private static final double PLANET_Y = 49_000;

  @Test
  @Krav("FX_R14.10")
  void theGridIsMovedTowardABodyInProportionToThePull() {
    WorldView view = ClientFixtures.simulation().view();
    double[] ratios = new double[3];
    double[] distances = {700, 1000, 1400};
    for (int k = 0; k < distances.length; k++) {
      double x = PLANET_X - distances[k];
      double[] moved = BendingGrid.displacement(view, x, PLANET_Y, TUNING, false);
      Vec2 pull = view.gravityAt(x, PLANET_Y);
      assertTrue(moved[0] > 0, "toward the planet, to the right: " + moved[0]);
      assertEquals(0, moved[1], 1e-9, "straight toward it");
      ratios[k] = moved[0] / Math.hypot(pull.x(), pull.y());
    }
    // The same share of the pull at every distance: in proportion to it.
    assertEquals(1.5, ratios[0], 1e-9, "grid.bend: 1.5 e per e/s²");
    assertEquals(ratios[0], ratios[1], 1e-9);
    assertEquals(ratios[0], ratios[2], 1e-9);
    double[] far = BendingGrid.displacement(view, PLANET_X - 5000, PLANET_Y, TUNING, false);
    assertEquals(0, Math.hypot(far[0], far[1]), 1e-9, "beyond the pull's reach, not moved");
  }

  @Test
  @Krav("FX_R14.10")
  void nearABodyThePointNeverPassesItsMiddle() {
    // At the planet's surface the pull is 80 e/s²: 120 e of bend, less than 0.8 of 300 e.
    WorldView view = ClientFixtures.simulation().view();
    double[] surface = BendingGrid.displacement(view, PLANET_X - 301, PLANET_Y, TUNING, false);
    assertTrue(surface[0] < 0.8 * 301 + 1e-9, "at most 0.8 of the way: " + surface[0]);
    WorldView heavy =
        new AlteredWorld(view).answer("gravityAt", args -> new Vec2(100_000, 0)).view();
    double[] held = BendingGrid.displacement(heavy, PLANET_X - 400, PLANET_Y, TUNING, false);
    assertEquals(0.8 * 400, held[0], 1e-6, "a huge pull moves it 0.8 of its way, no more");
  }

  /** A wave at (30 000, 30 000) whose front is at 500 e, 60 e thick, reaching 2000 e. */
  private static WorldView withWave(Simulation sim) {
    WaveState wave = new WaveState(30_000, 30_000, 500, 60, 2000, 2000, 800);
    return new AlteredWorld(sim.view())
        .answer("waveCount", args -> 1)
        .answer("wave", args -> wave)
        .view();
  }

  @Test
  @Krav("FX_R14.10")
  void theFrontOfAPressureWaveRipplesTheGridOutward() {
    WorldView view = withWave(ClientFixtures.simulation());
    double[] onFront = BendingGrid.displacement(view, 30_500, 30_000, TUNING, false);
    // grid.ripple 40 e, three quarters of the wave left at 500 of 2000 e.
    assertEquals(40 * 0.75, onFront[0], 1e-9, "outward, as far as the wave still is");
    double[] nearFront = BendingGrid.displacement(view, 30_000, 30_000 - 560, TUNING, false);
    assertTrue(nearFront[1] < 0 && nearFront[1] > -30, "less off the front: " + nearFront[1]);
    double[] ahead = BendingGrid.displacement(view, 30_000, 30_000 + 700, TUNING, false);
    double[] behind = BendingGrid.displacement(view, 30_000 - 300, 30_000, TUNING, false);
    assertEquals(0, Math.hypot(ahead[0], ahead[1]), 1e-9, "not before the front comes");
    assertEquals(0, Math.hypot(behind[0], behind[1]), 1e-9, "nor after it has passed");
  }

  @Test
  @Krav({"FX_R14.10", "FX_R16.10"})
  void withFewerFlashesTheRippleIsCalmer() {
    WorldView view = withWave(ClientFixtures.simulation());
    double[] calm = BendingGrid.displacement(view, 30_500, 30_000, TUNING, true);
    assertEquals(40 * 0.75 * 0.3, calm[0], 1e-9, "flash.calm of the ripple");
  }

  /** The grid's lines in a pane: lines of the solid colour, as faint as grid.strength. */
  private static List<DrawList.Polyline> gridLines(GamePane pane) {
    List<DrawList.Polyline> lines = new ArrayList<>();
    for (DrawList.Shape shape : pane.scene().shapes()) {
      if (shape instanceof DrawList.Polyline line
          && line.colour() == Palette.SOLID
          && line.strength() == (float) ClientFixtures.clientTuning().gridStrength()) {
        lines.add(line);
      }
    }
    return lines;
  }

  private static SettingsDef withGrid(boolean grid) {
    SettingsDef s = InputMapperTest.shipped();
    return new SettingsDef(
        s.formatVersion(),
        s.players(),
        s.volumeAll(),
        s.volumeEffects(),
        s.volumeMusic(),
        s.volumeInterface(),
        s.fullscreen(),
        s.vsync(),
        s.distortion(),
        s.shake(),
        s.flashes(),
        s.particles(),
        s.predictedPath(),
        s.autoZoom(),
        s.zoom(),
        s.splitScreen(),
        s.language(),
        s.textScale(),
        s.colourVision(),
        s.fewerFlashes(),
        s.ghost(),
        grid,
        s.toggleThrust(),
        s.toggleAbility());
  }

  @Test
  @Krav("FX_R14.10")
  void aMatchDrawsTheGridBentTowardItsPlanetUnlessTheSettingsTurnItOff() {
    // The flight lab's level: the ship starts on the planet Hemma.
    GameViewTest.Duel on = new GameViewTest.Duel("flyglabb", "modern", 1, withGrid(true));
    on.frames(2);
    List<DrawList.Polyline> lines = gridLines(on.panes().get(0));
    assertTrue(lines.size() > 10, "the grid is drawn: " + lines.size());
    // The lines are not straight where a planet pulls: an upright line's points do not all have
    // one x, nor a line across all one y.
    double most = 0;
    for (DrawList.Polyline line : lines) {
      boolean upright =
          Math.abs(line.y(line.size() - 1) - line.y(0))
              > Math.abs(line.x(line.size() - 1) - line.x(0));
      double low = Double.MAX_VALUE;
      double high = -Double.MAX_VALUE;
      for (int i = 0; i < line.size(); i++) {
        double across = upright ? line.x(i) : line.y(i);
        low = Math.min(low, across);
        high = Math.max(high, across);
      }
      most = Math.max(most, high - low);
    }
    assertTrue(most > 3, "bent by the planet's pull, by up to " + most + " px");
    GameViewTest.Duel off = new GameViewTest.Duel("flyglabb", "modern", 1, withGrid(false));
    off.frames(2);
    assertEquals(0, gridLines(off.panes().get(0)).size(), "no grid when it is turned off");
    assertTrue(InputMapperTest.shipped().grid(), "the game ships with the grid shown");
  }

  @Test
  @Krav({"FX_R14.10", "FX_R16.06"})
  void theGridIsTurnedOnAndOffInTheSettings() {
    GameSessionTest.Game game = new GameSessionTest.Game();
    game.select("Inställningar");
    game.press("Enter");
    game.select("Bakgrundsnät");
    assertEquals("på", game.value("Bakgrundsnät"), "shown at first");
    game.press("Right");
    assertEquals("av", game.value("Bakgrundsnät"));
    game.press("Escape");
    assertTrue(!game.saved.get(game.saved.size() - 1).grid(), "kept");
  }
}
