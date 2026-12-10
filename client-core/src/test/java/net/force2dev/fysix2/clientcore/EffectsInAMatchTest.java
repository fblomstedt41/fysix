package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.internal.Dust;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.WaveState;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Part C2's effects as a match shows them, frame by frame through the game's own picture, not only
 * in their own classes (docs/adr/0105, the requirements audit's addendum).
 */
class EffectsInAMatchTest {

  @Test
  @Krav("FX_R14.08")
  void aMatchsDustFallsTowardItsPlanetAndTurnsRoundItCounterclockwise() {
    // The flight lab's level: the planet Hemma, radius 300, at (2500, 4000). Eight grains at rest
    // 800 e from its middle, all round it, far from the ship on its top.
    GameViewTest.Duel duel = new GameViewTest.Duel("flyglabb", "modern", 1);
    duel.frames(1);
    Dust dust = duel.view.dust();
    BodyState hemma = duel.sim.view().body(0);
    double[] before = new double[8];
    for (int k = 0; k < 8; k++) {
      before[k] = Math.PI / 4 * k + 0.3;
      dust.put(
          k, hemma.x() + 800 * Math.cos(before[k]), hemma.y() + 800 * Math.sin(before[k]), 0, 0);
    }
    duel.frames(120);
    double nearer = 0;
    double turned = 0;
    for (int k = 0; k < 8; k++) {
      double dx = dust.x(k) - hemma.x();
      double dy = dust.y(k) - hemma.y();
      nearer += 800 - Math.hypot(dx, dy);
      double angle = Math.atan2(dy, dx) - before[k];
      turned += Math.atan2(Math.sin(angle), Math.cos(angle));
    }
    assertTrue(nearer / 8 > 5, "the grains came nearer the planet, by " + nearer / 8 + " e");
    assertTrue(turned / 8 > 0.005, "and turned counterclockwise round it, by " + turned / 8);
  }

  /** The shipped settings with a share of particles. */
  private static SettingsDef withParticles(double share) {
    SettingsDef s = ColourVisionSettingTest.settings("normal", false);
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
        share,
        s.predictedPath(),
        s.autoZoom(),
        s.zoom(),
        s.splitScreen(),
        s.language(),
        s.textScale(),
        s.colourVision(),
        s.fewerFlashes(),
        s.ghost(),
        s.grid(),
        s.toggleThrust(),
        s.toggleAbility());
  }

  @Test
  @Krav({"FX_R14.08", "FX_R14.16"})
  void theParticlesSettingThinsAMatchsDust() {
    // Grottan, 7000 by 4500 e, with the standard 30 grains a square: 945 at full.
    GameViewTest.Duel full = new GameViewTest.Duel("grottan", "modern", 1, withParticles(1));
    GameViewTest.Duel half = new GameViewTest.Duel("grottan", "modern", 1, withParticles(0.5));
    GameViewTest.Duel none = new GameViewTest.Duel("grottan", "modern", 1, withParticles(0));
    for (GameViewTest.Duel duel : List.of(full, half, none)) {
      duel.frames(1);
    }
    assertEquals(945, full.view.dust().count());
    assertEquals(472, half.view.dust().count(), "half the particles, half the dust");
    assertEquals(0, none.view.dust().count(), "none at 0 % (FX_R14.16)");
  }

  /** The grid's points in a pane, in drawing order. */
  private static List<float[]> gridPoints(GamePane pane, float strength) {
    List<float[]> points = new ArrayList<>();
    for (DrawList.Shape shape : pane.scene().shapes()) {
      if (shape instanceof DrawList.Polyline line
          && line.colour() == Palette.SOLID
          && line.strength() == strength) {
        for (int i = 0; i < line.size(); i++) {
          points.add(new float[] {line.x(i), line.y(i)});
        }
      }
    }
    return points;
  }

  /** How far a wave moves the grid's points in a match's pane, at most. */
  private static double ripple(boolean fewerFlashes) {
    GameViewTest.Duel duel =
        new GameViewTest.Duel(
            "grottan", "modern", 1, ColourVisionSettingTest.settings("normal", fewerFlashes));
    duel.frames(1);
    ShipState ship = duel.sim.view().ship(0);
    WaveState wave = new WaveState(ship.x() + 100, ship.y(), 150, 60, 2000, 2000, 800);
    WorldView waving =
        new AlteredWorld(duel.sim.view())
            .answer("waveCount", args -> 1)
            .answer("wave", args -> wave)
            .view();
    float strength = (float) ClientFixtures.clientTuning().gridStrength();
    List<float[]> still =
        gridPoints(duel.view.panes(duel.sim.view(), 0, 1280, 720).get(0), strength);
    List<float[]> rippled = gridPoints(duel.view.panes(waving, 0, 1280, 720).get(0), strength);
    assertEquals(still.size(), rippled.size(), "the same grid");
    double most = 0;
    for (int i = 0; i < still.size(); i++) {
      most =
          Math.max(
              most,
              Math.hypot(rippled.get(i)[0] - still.get(i)[0], rippled.get(i)[1] - still.get(i)[1]));
    }
    return most;
  }

  @Test
  @Krav({"FX_R14.10", "FX_R16.10"})
  void withFewerFlashesAMatchsGridRipplesLess() {
    double full = ripple(false);
    double calm = ripple(true);
    assertTrue(full > 3, "a wave ripples the match's grid: " + full + " px");
    assertEquals(0.3, calm / full, 0.03, "flash.calm of it with fewer flashes");
  }

  /** The speed lines in a pane: faint white lines of two points, stronger than the dust's. */
  private static int speedLines(GamePane pane) {
    int n = 0;
    for (DrawList.Shape shape : pane.scene().shapes()) {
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

  @Test
  @Krav("FX_R14.15")
  void aMatchShowsSpeedLinesWhileAShipFliesOverTheSoftLimitOfItsRules() {
    // The modern rules have a soft limit of 450 e/s; the classic have none.
    for (String rules : List.of("modern", "klassisk")) {
      GameViewTest.Duel duel = new GameViewTest.Duel("grottan", rules, 1);
      duel.frames(1);
      ShipState ship = duel.sim.view().ship(0);
      ShipState fast = new ShipState(ship.x(), ship.y(), 900, 0, 0, 0, 0, ship.radius(), false);
      WorldView flying = new AlteredWorld(duel.sim.view()).answer("ship", args -> fast).view();
      int lines = speedLines(duel.view.panes(flying, 0, 1280, 720).get(0));
      if (rules.equals("modern")) {
        assertEquals(8, lines, "450 e/s over the limit: all eight");
      } else {
        assertEquals(0, lines, "no soft limit, no speed lines for speed");
      }
      assertEquals(0, speedLines(duel.view.panes(duel.sim.view(), 0, 1280, 720).get(0)));
    }
  }
}
