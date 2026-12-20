package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.InterfaceDrawing;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The radar and the map view in the cockpit look the customer chose on 2026-12-20 (docs/adr/0123,
 * docs/adr/0127): the radar a round screen with rings of range and a turning sweep, the whole level
 * inside it; the map framed, with its name and what its marks mean under it.
 */
class RadarAndMapLookTest {

  private static final int WIDTH = 1280;
  private static final int HEIGHT = 720;

  private static GameSessionTest.Game duel() {
    GameSessionTest.Game game = new GameSessionTest.Game();
    game.press("Enter");
    game.select("Starta");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    return game;
  }

  private static <T extends DrawList.Shape> List<T> of(DrawList list, Class<T> kind) {
    List<T> found = new ArrayList<>();
    for (DrawList.Shape shape : list.shapes()) {
      if (kind.isInstance(shape)) {
        found.add(kind.cast(shape));
      }
    }
    return found;
  }

  /** The radar's plate: the filled disc of the ground's colour. */
  private static DrawList.Disc plate(GamePane pane) {
    return of(pane.overlay(), DrawList.Disc.class).stream()
        .filter(disc -> disc.filled() && disc.colour() == Palette.BACKGROUND)
        .findFirst()
        .orElseThrow();
  }

  /** The sweep's bright line: the strongest line in the sweep's colour, out from the middle. */
  private static DrawList.Polyline sweep(GamePane pane) {
    DrawList.Polyline sweep = null;
    for (DrawList.Polyline line : of(pane.overlay(), DrawList.Polyline.class)) {
      if (line.colour() == Palette.MINT
          && line.size() == 2
          && (sweep == null || line.strength() > sweep.strength())) {
        sweep = line;
      }
    }
    assertNotNull(sweep, "a sweep");
    return sweep;
  }

  @Test
  @Krav({"FX_R16.16", "FX_R08.14"})
  void theRadarIsARoundScreenWithItsRimRingsOfRangeAndASweepThatTurns() {
    GameSessionTest.Game game = duel();
    GamePane pane = game.session.panes(WIDTH, HEIGHT).get(0);
    DrawList.Disc plate = plate(pane);
    List<DrawList.Disc> rings =
        of(pane.overlay(), DrawList.Disc.class).stream()
            .filter(
                disc ->
                    !disc.filled() && Math.hypot(disc.x() - plate.x(), disc.y() - plate.y()) < 1)
            .toList();
    assertTrue(
        rings.stream()
            .anyMatch(
                ring ->
                    ring.colour() == Palette.SOLID
                        && Math.abs(ring.radius() - plate.radius()) < 1e-3),
        "the rim round the plate");
    assertEquals(
        2,
        rings.stream().filter(ring -> ring.radius() < plate.radius() - 1).count(),
        "two rings of range inside it");
    DrawList.Polyline before = sweep(pane);
    assertEquals(plate.x(), before.x(0), 1e-3, "the sweep from the middle");
    assertEquals(
        plate.radius(), Math.hypot(before.x(1) - plate.x(), before.y(1) - plate.y()), 1e-2);
    for (int f = 0; f < 60; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    DrawList.Polyline after = sweep(game.session.panes(WIDTH, HEIGHT).get(0));
    double turned =
        Math.toDegrees(
            Math.atan2(before.y(1) - plate.y(), before.x(1) - plate.x())
                - Math.atan2(after.y(1) - plate.y(), after.x(1) - plate.x()));
    turned = (turned + 360) % 360;
    // A second of the match turns the sweep a quarter, clockwise.
    assertEquals(90, turned, 3, "turned in a second");
  }

  @Test
  @Krav({"FX_R16.16", "FX_R08.14"})
  void theWholeLevelStandsInsideTheRoundScreen() {
    GamePane pane = duel().session.panes(WIDTH, HEIGHT).get(0);
    DrawList.Disc plate = plate(pane);
    DrawList.Polyline field =
        of(pane.overlay(), DrawList.Polyline.class).stream()
            .filter(line -> line.closed() && line.size() == 4 && line.colour() == Palette.WHITE)
            .findFirst()
            .orElseThrow();
    for (int i = 0; i < 4; i++) {
      assertTrue(
          Math.hypot(field.x(i) - plate.x(), field.y(i) - plate.y()) <= plate.radius(),
          "the field's corner " + i + " inside the rim");
    }
  }

  @Test
  @Krav({"FX_R16.16", "FX_R16.08"})
  void theMapIsFramedWithItsNameAndWhatItsMarksMeanUnderIt() {
    GameSessionTest.Game game = duel();
    game.session.input().keyDown("N");
    game.session.frame(GameSessionTest.FRAME);
    GamePane map = game.session.panes(WIDTH, HEIGHT).get(0);
    game.session.input().keyUp("N");
    InterfaceDrawing display = map.display();
    List<String> texts = display.texts().stream().map(InterfaceDrawing.Text::text).toList();
    for (String word : List.of("KARTA", "Kropp", "Vägg", "Mål", "Du")) {
      assertTrue(texts.contains(word), word + " in " + texts);
    }
    // The field's outline in the scene, and the frame round it in the display.
    DrawList.Polyline field =
        of(map.scene(), DrawList.Polyline.class).stream()
            .filter(line -> line.closed() && line.size() == 4 && line.colour() == Palette.WHITE)
            .findFirst()
            .orElseThrow();
    float fieldBottom = Math.min(field.y(0), field.y(2));
    float fieldLeft = Math.min(field.x(0), field.x(2));
    boolean framed = false;
    for (DrawList list : display.shapes()) {
      for (DrawList.Polyline line : of(list, DrawList.Polyline.class)) {
        if (line.closed() && line.colour() == Palette.SOLID && line.size() > 4) {
          float left = Float.MAX_VALUE;
          float bottom = Float.MAX_VALUE;
          for (int i = 0; i < line.size(); i++) {
            left = Math.min(left, line.x(i));
            bottom = Math.min(bottom, line.y(i));
          }
          framed |= left < fieldLeft && bottom < fieldBottom;
        }
      }
    }
    assertTrue(framed, "a rounded frame round the field");
    for (InterfaceDrawing.Text text : display.texts()) {
      if (List.of("KARTA", "Kropp", "Vägg", "Mål", "Du").contains(text.text())) {
        assertTrue(text.top() < fieldBottom, text.text() + " under the field");
      }
    }
  }

  @Test
  @Krav({"FX_R16.08", "FX_R16.20"})
  void theMapsFrameLiesUnderTheDisplaysGroundsSoNoLineOfItCrossesTheirText() {
    GameSessionTest.Game game = duel();
    game.session.input().keyDown("N");
    game.session.frame(GameSessionTest.FRAME);
    GamePane map = game.session.panes(WIDTH, HEIGHT).get(0);
    game.session.input().keyUp("N");
    // The shapes in the order they are drawn: the frame, then each display's ground over it.
    int at = 0;
    int frame = -1;
    int firstGround = -1;
    for (DrawList list : map.display().shapes()) {
      for (DrawList.Shape shape : list.shapes()) {
        if (frame < 0
            && shape instanceof DrawList.Polyline line
            && line.closed()
            && line.colour() == Palette.SOLID
            && line.size() > 4) {
          frame = at;
        }
        if (firstGround < 0 && shape instanceof DrawList.Panel) {
          firstGround = at;
        }
        at++;
      }
    }
    assertTrue(frame >= 0 && firstGround >= 0, "a frame and a display's ground");
    assertTrue(
        frame < firstGround,
        "the frame, shape " + frame + ", drawn before the first ground, shape " + firstGround);
  }
}
