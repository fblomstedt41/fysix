package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.internal.CameraState;
import net.force2dev.fysix2.clientcore.internal.DecorMarks;
import net.force2dev.fysix2.format.api.DecorDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Decor behind and in front of the play field (FX_R07.03.18, FX_R07.11, docs/adr/0106): drawn in
 * layers that move at speeds of their own against the camera, faint, in white or the solid blue,
 * and never seen by the simulation.
 */
class DecorTest {

  private static final int W = 1280;
  private static final int H = 720;

  /** A nebula far behind the field, the parallax 0.6: it moves at 0.4 of the field's speed. */
  static final DecorDef NEBULA =
      new DecorDef(
          "nebulosa",
          DecorDef.BACK,
          0.6,
          List.of(new Point(9_900, 9_950), new Point(10_100, 10_050), new Point(10_000, 10_150)),
          true,
          DecorDef.WHITE,
          0.25);

  /** A girder close in front of it, the parallax 0.3: it moves at 1.3 times the field's speed. */
  static final DecorDef GIRDER =
      new DecorDef(
          "balk",
          DecorDef.FRONT,
          0.3,
          List.of(new Point(9_800, 10_100), new Point(10_300, 10_160)),
          false,
          DecorDef.SOLID,
          0.2);

  /** An open field of 20 000 e with a player in the middle, and the given decor. */
  static LevelDef open(List<DecorDef> decor) {
    LevelDef plain =
        new LevelDef(
            net.force2dev.fysix2.format.api.FormatVersion.LEVEL,
            "open",
            20_000,
            20_000,
            List.of(),
            List.of(),
            List.of(),
            List.of(new SpawnDef(10_000, 10_000, 90), new SpawnDef(10_300, 10_000, 90)),
            new Point(0, 0),
            false);
    return ClientFixtures.withDecor(plain, decor);
  }

  private static float[] first(DrawList list, Palette colour, float strength) {
    for (DrawList.Shape shape : list.shapes()) {
      if (shape instanceof DrawList.Polyline line
          && line.colour() == colour
          && line.strength() == strength) {
        return new float[] {line.x(0), line.y(0)};
      }
    }
    throw new AssertionError("no line in " + colour + " at " + strength);
  }

  @Test
  @Krav({"FX_R07.11", "FX_R07.03.18"})
  void eachLayerMovesAgainstTheCameraAtItsOwnSpeedBehindSlowerAndInFrontFaster() {
    double zoom = 0.5;
    CameraState middle = new CameraState(10_000, 10_000, zoom);
    CameraState moved = new CameraState(10_400, 9_800, zoom);
    for (DecorDef decor : List.of(NEBULA, GIRDER)) {
      DrawList atMiddle = new DrawList(1.6f);
      DrawList atMoved = new DrawList(1.6f);
      DecorMarks.add(List.of(decor), decor.layer(), 20_000, 20_000, middle, W, H, atMiddle);
      DecorMarks.add(List.of(decor), decor.layer(), 20_000, 20_000, moved, W, H, atMoved);
      Palette colour = decor.colour().equals(DecorDef.WHITE) ? Palette.WHITE : Palette.SOLID;
      float[] before = first(atMiddle, colour, (float) decor.strength());
      float[] after = first(atMoved, colour, (float) decor.strength());
      // With the camera at the middle of the field the decor stands where its points say.
      assertEquals(middle.screenX(decor.points().get(0).x(), W), before[0], 1e-3);
      assertEquals(middle.screenY(decor.points().get(0).y(), H), before[1], 1e-3);
      // The field moved 400 e left and 200 e up on the screen; the decor by its speed of that.
      double speed = decor.speed();
      assertEquals(-400 * zoom * speed, after[0] - before[0], 1e-3, decor.id());
      assertEquals(200 * zoom * speed, after[1] - before[1], 1e-3, decor.id());
    }
    assertEquals(0.4, NEBULA.speed(), 1e-12);
    assertEquals(1.3, GIRDER.speed(), 1e-12);
  }

  @Test
  @Krav({"FX_R07.11", "FX_R07.03.18"})
  void layersOfTheSameSideAreDrawnFarthestFirst() {
    DecorDef far = rename(NEBULA, "fjärran", 0.9);
    DecorDef near = rename(NEBULA, "nära", 0.1);
    DrawList back = new DrawList(1.6f);
    DecorMarks.add(
        List.of(near, far),
        DecorDef.BACK,
        20_000,
        20_000,
        new CameraState(10_000, 10_000, 1),
        W,
        H,
        back);
    assertEquals(2, back.shapes().size());
    // The far one, which moves slowest, first; the near one over it.
    assertEquals(
        new CameraState(10_000, 10_000, 1).screenX(9_900, W),
        ((DrawList.Polyline) back.shapes().get(0)).x(0),
        1e-3);
    DecorDef girder2 = rename(GIRDER, "nära-balk", 0.8);
    DrawList front = new DrawList(1.6f);
    DecorMarks.add(
        List.of(girder2, GIRDER),
        DecorDef.FRONT,
        20_000,
        20_000,
        new CameraState(10_100, 10_000, 1),
        W,
        H,
        front);
    // In front, the one nearest the field first and the nearest the eye last.
    float firstX = ((DrawList.Polyline) front.shapes().get(0)).x(0);
    float lastX = ((DrawList.Polyline) front.shapes().get(1)).x(0);
    assertTrue(lastX < firstX, "the nearer moved farther: " + firstX + " " + lastX);
    // A layer of the other side is not drawn.
    DrawList none = new DrawList(1.6f);
    DecorMarks.add(
        List.of(GIRDER),
        DecorDef.BACK,
        20_000,
        20_000,
        new CameraState(10_000, 10_000, 1),
        W,
        H,
        none);
    assertTrue(none.shapes().isEmpty());
  }

  private static DecorDef rename(DecorDef decor, String id, double parallax) {
    return new DecorDef(
        id,
        decor.layer(),
        parallax,
        decor.points(),
        decor.closed(),
        decor.colour(),
        decor.strength());
  }

  @Test
  @Krav({"FX_R07.03.18", "FX_R14.19"})
  void inAPaneTheBackLayerLiesUnderTheShipsAndTheFrontLayerOverThemNeverFilledNorFull() {
    GameViewTest.Duel duel =
        new GameViewTest.Duel(
            open(List.of(NEBULA, GIRDER)), "modern", 1, InputMapperTest.shipped());
    duel.frames(2);
    List<DrawList.Shape> shapes = duel.view.panes(duel.sim.view(), 0, W, H).get(0).scene().shapes();
    int back = -1;
    int front = -1;
    int ship = -1;
    for (int i = 0; i < shapes.size(); i++) {
      if (shapes.get(i) instanceof DrawList.Polyline line) {
        if (line.colour() == Palette.WHITE && line.strength() == 0.25f) {
          back = i;
          assertTrue(line.closed(), "the nebula is an outline");
        } else if (line.colour() == Palette.SOLID && line.strength() == 0.2f) {
          front = i;
          assertFalse(line.closed());
        } else if (line.colour() == Palette.MINT && line.strength() == 1f) {
          ship = i;
        }
      }
    }
    assertTrue(back >= 0 && front >= 0 && ship >= 0, back + " " + front + " " + ship);
    assertTrue(back < ship, "behind the ship");
    assertTrue(front > ship, "in front of the ship");
    // No decor line is as strong as a wall's.
    for (DrawList.Shape shape : shapes) {
      if (shape instanceof DrawList.Polyline line
          && line.colour() == Palette.SOLID
          && line.strength() < 1f) {
        assertTrue(line.strength() <= (float) DecorDef.MOST_STRENGTH, "faint: " + line.strength());
      }
    }
  }

  @Test
  @Krav("FX_R07.03.18")
  void theSimulationNeverSeesTheDecorAShipFliesThroughItAsThroughNothing() {
    // The ship starts inside the nebula's outline and flies up through the girder's line.
    Simulation with = Simulations.create(open(List.of(NEBULA, GIRDER)), ClientFixtures.tuning(), 1);
    Simulation without = Simulations.create(open(List.of()), ClientFixtures.tuning(), 1);
    List<PlayerInput> thrust = List.of(new PlayerInput(0f, 1f, 0, Float.NaN));
    for (int tick = 0; tick < 600; tick++) {
      with.step(new TickInput(with.tick(), thrust, List.of()), event -> {});
      without.step(new TickInput(without.tick(), thrust, List.of()), event -> {});
      assertEquals(without.stateHash(), with.stateHash(), "step " + tick);
    }
    assertTrue(
        with.view().ship(0).y() > 10_200, "flew up through both: " + with.view().ship(0).y());
  }

  @Test
  @Krav({"FX_R07.03.18", "FX_R07.11"})
  void inAMatchDecorMovesAgainstTheFieldAsTheCameraMovesBehindSlowerAndInFrontFaster() {
    // Two matches alike but for where the player starts, 300 e apart along x, so that the camera
    // looks at two places of the field. A wall's corner moves across the pane as the field does;
    // the nebula behind it at 0.4 of that, the girder in front at 1.3 times it.
    float[][] here = marksInAMatch(10_000);
    float[][] there = marksInAMatch(10_300);
    float field = there[0][0] - here[0][0];
    assertTrue(field < -100, "the field moves against the camera: " + field);
    assertEquals(0.4 * field, there[1][0] - here[1][0], 0.5, "the nebula behind");
    assertEquals(1.3 * field, there[2][0] - here[2][0], 0.5, "the girder in front");
    for (int mark = 0; mark < 3; mark++) {
      assertEquals(here[mark][1], there[mark][1], 0.5, "the camera moved along x only");
    }
  }

  /** A wall's corner, the nebula's first point and the girder's, in the pane of a match. */
  private static float[][] marksInAMatch(double startX) {
    LevelDef plain = open(List.of());
    WallDef marker =
        new WallDef(
            "märke",
            List.of(new Point(9_900, 9_900), new Point(9_950, 9_900), new Point(9_950, 9_950)));
    LevelDef level =
        ClientFixtures.withDecor(
            new LevelDef(
                plain.formatVersion(),
                plain.name(),
                plain.width(),
                plain.height(),
                List.of(marker),
                List.of(),
                List.of(),
                List.of(new SpawnDef(startX, 10_000, 90)),
                new Point(0, 0),
                false),
            List.of(NEBULA, GIRDER));
    // Without the automatic zoom, so that the two cameras look at the same scale.
    SettingsDef s = InputMapperTest.shipped();
    SettingsDef fixedScale =
        new SettingsDef(
            s.formatVersion(),
            s.players(),
            s.volumeAll(),
            s.volumeEffects(),
            s.volumeMusic(),
            s.volumeInterface(),
            s.fullscreen(),
            s.vsync(),
            s.effects(),
            s.predictedPath(),
            false,
            s.zoom(),
            s.splitScreen(),
            s.language(),
            s.textScale());
    GameViewTest.Duel duel = new GameViewTest.Duel(level, "modern", 1, fixedScale);
    duel.frames(1);
    float[] corner = null;
    float[] nebula = null;
    float[] girder = null;
    for (DrawList.Shape shape : duel.view.panes(duel.sim.view(), 0, W, H).get(0).scene().shapes()) {
      if (shape instanceof DrawList.Polyline line && line.colour() == Palette.SOLID) {
        if (line.size() == 3 && line.strength() == 1f) {
          corner = new float[] {line.x(0), line.y(0)};
        } else if (line.strength() == 0.2f) {
          girder = new float[] {line.x(0), line.y(0)};
        }
      } else if (shape instanceof DrawList.Polyline line && line.strength() == 0.25f) {
        nebula = new float[] {line.x(0), line.y(0)};
      }
    }
    assertTrue(corner != null && nebula != null && girder != null, "all three are drawn");
    return new float[][] {corner, nebula, girder};
  }

  @Test
  @Krav("FX_R07.03.18")
  void withTheCameraAtTheFieldsMiddleDecorStandsInTheGameWhereTheEditorShowsIt() {
    // The player starts at the field's middle; a wall's corner and the nebula's first point are
    // the same place of the field, and the editor draws the nebula there.
    LevelDef plain = open(List.of(NEBULA));
    WallDef marker =
        new WallDef(
            "märke",
            List.of(
                NEBULA.points().get(0),
                new Point(NEBULA.points().get(0).x() + 50, NEBULA.points().get(0).y()),
                new Point(NEBULA.points().get(0).x() + 50, NEBULA.points().get(0).y() + 50)));
    LevelDef level =
        ClientFixtures.withDecor(
            new LevelDef(
                plain.formatVersion(),
                plain.name(),
                plain.width(),
                plain.height(),
                List.of(marker),
                List.of(),
                List.of(),
                List.of(new SpawnDef(10_000, 10_000, 90)),
                new Point(0, 0),
                false),
            List.of(NEBULA));
    GameViewTest.Duel duel = new GameViewTest.Duel(level, "modern", 1, InputMapperTest.shipped());
    duel.frames(1);
    float[] corner = null;
    float[] decor = null;
    for (DrawList.Shape shape : duel.view.panes(duel.sim.view(), 0, W, H).get(0).scene().shapes()) {
      if (shape instanceof DrawList.Polyline line
          && line.size() == 3
          && line.colour() == Palette.SOLID
          && line.strength() == 1f) {
        corner = new float[] {line.x(0), line.y(0)};
      } else if (shape instanceof DrawList.Polyline line && line.strength() == 0.25f) {
        decor = new float[] {line.x(0), line.y(0)};
      }
    }
    assertTrue(corner != null && decor != null);
    assertEquals(corner[0], decor[0], 0.5, "x");
    assertEquals(corner[1], decor[1], 0.5, "y");
  }
}
