package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.InputMapper;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The look of part C2 that the customer is asked to judge is in the tuning file, not in code
 * (docs/adr/0105, addendum): how strongly the grid is drawn, how the dust is drawn, and how many
 * speed lines there are, how strong and how long. Changing the value changes the picture.
 */
class LookValuesTest {

  private static final Path ASSETS = Path.of(System.getProperty("fysix.assets"));

  private static byte[] asset(String path) {
    try {
      return Files.readAllBytes(ASSETS.resolve(path));
    } catch (IOException e) {
      return null;
    }
  }

  private static final GameData DATA = GameData.read(LookValuesTest::asset);

  /** The view of a duel on the first duel level, one person and a bot. */
  private static WorldView world() {
    DuelSetup setup =
        new DuelSetup(
            DATA.levelNames("duel"), DATA.levelNames("race"), DATA.ruleNames(), DATA.ruleLives());
    setup.carry(DATA.classes);
    setup.tournamentMatch(
        0,
        0,
        new DuelSetup.Seat[] {DuelSetup.Seat.PERSON, DuelSetup.Seat.BOT},
        new int[] {-1, -1},
        new String[] {null, "Ada"},
        1);
    GameMatch match =
        new GameMatch(
            DATA,
            setup,
            new InputMapper(DATA.shippedSettings),
            DATA.shippedSettings,
            "test",
            Texts.read(LookValuesTest::asset).get(Texts.DEFAULT),
            Collections.nCopies(4, null));
    return match.match.view();
  }

  private static ClientTuning tuning() {
    return new ClientTuning(DATA.tuning);
  }

  @Test
  @Krav("FX_R14.10")
  void theGridIsDrawnAsStronglyAsTheTuningSays() {
    WorldView view = world();
    ClientTuning tuning = tuning();
    assertTrue(tuning.set("grid.strength", 0.3), "a client value");
    DrawList out = new DrawList();
    CameraState camera = new CameraState(view.ship(0).x(), view.ship(0).y(), 0.5);
    BendingGrid.add(view, camera, 1280, 720, 1, tuning, false, out);
    assertTrue(out.shapes().size() > 10);
    for (DrawList.Shape line : out.shapes()) {
      assertEquals(0.3f, line.strength(), 1e-6f);
      assertEquals(Palette.SOLID, line.colour());
    }
  }

  @Test
  @Krav("FX_R14.08")
  void theDustIsDrawnAsTheTuningSays() {
    WorldView view = world();
    ClientTuning tuning = tuning();
    assertTrue(tuning.set("dust.strength", 0.2));
    assertTrue(tuning.set("dust.size", 3));
    assertTrue(tuning.set("dust.streak", 0.5));
    assertTrue(tuning.set("dust.longestStreak", 20));
    Dust dust = new Dust(1);
    dust.fill(view, 1, 1, tuning);
    assertTrue(dust.count() >= 2);
    for (int i = 0; i < dust.count(); i++) {
      dust.put(i, -100_000, -100_000, 0, 0);
    }
    dust.put(0, 0, 0, 0, 0);
    dust.put(1, 0, 100, 20, 0);
    CameraState camera = new CameraState(0, 50, 1);
    DrawList out = new DrawList();
    SceneBuilder.addDust(dust, camera, 1280, 720, 1, tuning, out);
    assertEquals(2, out.shapes().size());
    DrawList.Dot still = (DrawList.Dot) out.shapes().get(0);
    assertEquals(3f, still.size(), 1e-6f, "dust.size");
    assertEquals(0.2f, still.strength(), 1e-6f, "dust.strength");
    DrawList.Polyline moving = (DrawList.Polyline) out.shapes().get(1);
    assertEquals(10f, moving.x(0) - moving.x(1), 1e-4f, "20 e/s for dust.streak 0.5 s");
    dust.put(1, 0, 100, 200, 0);
    DrawList fast = new DrawList();
    SceneBuilder.addDust(dust, camera, 1280, 720, 1, tuning, fast);
    DrawList.Polyline capped = (DrawList.Polyline) fast.shapes().get(1);
    assertEquals(20f, capped.x(0) - capped.x(1), 1e-4f, "at most dust.longestStreak");
  }

  @Test
  @Krav("FX_R14.15")
  void theSpeedLinesAreAsManyAsStrongAndAsLongAsTheTuningSays() {
    ClientTuning tuning = tuning();
    assertTrue(tuning.set("speedLines.count", 4));
    assertTrue(tuning.set("speedLines.strength", 0.3));
    assertTrue(tuning.set("speedLines.length", 30));
    SpeedLines lines = new SpeedLines(1);
    DrawList out = new DrawList();
    lines.add(new ShipState(0, 0, 500, 0, 0, 0, 0, 6, false), 1, 640, 360, 12, 1, tuning, out);
    List<DrawList.Polyline> found = new ArrayList<>();
    for (DrawList.Shape shape : out.shapes()) {
      found.add((DrawList.Polyline) shape);
    }
    assertEquals(4, found.size(), "speedLines.count at full");
    for (DrawList.Polyline line : found) {
      assertEquals(0.3f, line.strength(), 1e-6f, "speedLines.strength");
      assertEquals(30f, line.x(0) - line.x(1), 1e-4f, "speedLines.length at full");
    }
  }
}
