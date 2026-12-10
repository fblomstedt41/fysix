package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.ContainerDef;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MineDef;
import net.force2dev.fysix2.format.api.PickupDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.StarDef;
import net.force2dev.fysix2.format.api.TurretDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The objects of W6 drawn so that what they do can be seen, each by a shape of its own and not by
 * colour alone, and under the ships (FX_R07.03.02, FX_R07.03.07, FX_R07.03.11, FX_R07.03.14,
 * FX_R06.04.06, FX_R03.10).
 */
class ObjectMarksTest {

  private static SettingsDef shared() {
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
        s.effects(),
        s.predictedPath(),
        s.autoZoom(),
        s.zoom(),
        false,
        s.language(),
        s.textScale());
  }

  private static LevelDef level(List<PickupDef> pickups, List<SpawnDef> spawns) {
    return new LevelDef(
        FormatVersion.LEVEL,
        "föremål",
        4_000,
        4_000,
        List.of(),
        List.of(new BodyDef("sol", 1_200, 1_400, 30, 20, 2, 300, null, 0, new StarDef(10, 100))),
        List.of(),
        spawns,
        new Point(0, 0),
        false,
        "",
        "",
        LevelDef.EDGE_WALL,
        0,
        LevelDef.FUEL_UNLIMITED,
        List.of("duel"),
        "none",
        160,
        2_400,
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(
            new TurretDef("eget", 1_200, 800, 0, "cannon", 90, 120, 90, 0),
            new TurretDef("fiende", 1_300, 1_200, -1, "cannon", 0, 360, 90, 0)),
        pickups,
        List.of(new ContainerDef("fat", 900, 1_100, 8, 20, 10, 1500)),
        List.of(
            new MineDef("ankrad", 1_500, 1_100, true, -1, 30, 800),
            new MineDef("fri", 1_100, 850, false, -1, 30, 800)));
  }

  private static List<DrawList.Shape> scene(LevelDef level) {
    GameViewTest.Duel duel = new GameViewTest.Duel(level, "modern", 2, shared());
    duel.frames(1);
    return duel.panes().get(0).scene().shapes();
  }

  private static long lines(
      List<DrawList.Shape> scene, Palette colour, int points, boolean closed, float strength) {
    return scene.stream()
        .filter(
            s ->
                s instanceof DrawList.Polyline l
                    && l.colour() == colour
                    && l.size() == points
                    && l.closed() == closed
                    && l.strength() == strength)
        .count();
  }

  private static long lines(
      List<DrawList.Shape> scene, Palette colour, int points, boolean closed) {
    return scene.stream()
        .filter(
            s ->
                s instanceof DrawList.Polyline l
                    && l.colour() == colour
                    && l.size() == points
                    && l.closed() == closed)
        .count();
  }

  private static int firstShip(List<DrawList.Shape> scene) {
    for (int i = 0; i < scene.size(); i++) {
      if (scene.get(i) instanceof DrawList.Polyline l
          && l.closed()
          && l.colour() == Palette.MINT
          && l.size() == 4
          && l.strength() > 0.5f
          && i > 0) {
        return i;
      }
    }
    return -1;
  }

  @Test
  @Krav({"FX_R07.03.02", "FX_R07.03.07", "FX_R07.03.11", "FX_R07.03.14", "FX_R06.04.06"})
  void eachObjectIsDrawnByAShapeOfItsOwnUnderTheShips() {
    List<DrawList.Shape> all =
        scene(
            level(
                List.of(new PickupDef("plock", 1_200, 1_000, 20, 20, "bomb", 2, 2, 1.5)),
                List.of(new SpawnDef(1_000, 1_000, 0), new SpawnDef(1_400, 1_000, 180))));
    // Everything counted here is drawn before the first ship: under the ships.
    int ship = firstShip(all);
    assertTrue(ship > 0, "a ship is drawn");
    List<DrawList.Shape> scene = all.subList(0, ship);
    // The star: filled bright, with twelve rays, and a faint ring where its heat ends.
    assertTrue(
        scene.stream()
            .anyMatch(
                s -> s instanceof DrawList.Disc d && d.filled() && d.colour() == Palette.YELLOW),
        "a star is filled bright");
    // The container: a yellow square with a cross.
    assertEquals(1, lines(scene, Palette.YELLOW, 4, true), "a crate");
    assertEquals(
        12 + 2, lines(scene, Palette.YELLOW, 2, false), "the star's rays, the crate's cross");
    // The mines: red rings with six spikes each, besides the red turret's barrel and the
    // pickup's tick for its rounds; the anchored one on a foot.
    assertEquals(6 + 6 + 1 + 1, lines(scene, Palette.RED, 2, false), "spikes, a barrel and a tick");
    assertEquals(1, lines(scene, Palette.RED, 4, false), "one foot: the anchored mine's");
    // The turrets: one of player 1's team in its colour, one for all in red, each with a barrel;
    // the first's view has edges.
    assertTrue(
        scene.stream()
            .anyMatch(
                s -> s instanceof DrawList.Disc d && !d.filled() && d.colour() == Palette.MINT),
        "player 1's turret");
    assertEquals(1 + 2, lines(scene, Palette.MINT, 2, false), "its barrel and two view edges");
    // The pickup: a white diamond with a mark per thing it holds.
    // The diamond is white and the square of a change of size white drawn faint, as grey is.
    assertEquals(1, lines(scene, Palette.WHITE, 4, true, 1f), "a diamond");
    assertTrue(
        scene.stream().anyMatch(s -> s instanceof DrawList.Dot d && d.colour() == Palette.YELLOW));
    assertEquals(
        1, lines(scene, Palette.WHITE, 4, true, Palette.GREY), "the square of a change of size");
    assertEquals(1, lines(scene, Palette.WHITE, 5, false), "the arrow of a change of mass");
  }

  @Test
  @Krav({"FX_R03.10", "FX_R07.03.11"})
  void aShipThatTookAChangeOfMassAndSizeIsDrawnLargerAndWithASecondOutline() {
    // Player 1 starts on a pickup that doubles its mass and makes it half again as large.
    List<DrawList.Shape> scene =
        scene(
            level(
                List.of(new PickupDef("tung", 2_000, 2_000, 0, 0, "", 0, 2, 1.5)),
                List.of(new SpawnDef(2_000, 2_000, 0), new SpawnDef(2_100, 2_000, 180))));
    List<DrawList.Polyline> outlines =
        scene.stream()
            .filter(
                s ->
                    s instanceof DrawList.Polyline l
                        && l.closed()
                        && l.colour() == Palette.MINT
                        && l.size() == 4)
            .map(DrawList.Polyline.class::cast)
            .toList();
    assertEquals(2, outlines.size(), "the outline and, inside it, a second one: heavier");
    double outer = width(outlines.get(0));
    double inner = width(outlines.get(1));
    assertEquals(0.6, inner / outer, 1e-3);
    // Player 2's ship, unchanged, beside it.
    DrawList.Polyline other =
        scene.stream()
            .filter(
                s ->
                    s instanceof DrawList.Polyline l
                        && l.closed()
                        && l.colour() != Palette.MINT
                        && l.size() == 4
                        && l.strength() > 0.5f
                        && Math.abs(width(l) - outer / 1.5) < outer * 0.05)
            .map(DrawList.Polyline.class::cast)
            .findFirst()
            .orElseThrow(() -> new AssertionError("the other ship, two thirds as long"));
    assertTrue(width(other) < outer);
  }

  @Test
  @Krav({"FX_R03.10", "FX_R07.03.11"})
  void aShipMadeLighterAndSmallerIsDrawnSmallerWithAFaintHaloOutside() {
    // Player 1 starts on a pickup that halves its mass and makes it three quarters as large.
    List<DrawList.Shape> scene =
        scene(
            level(
                List.of(new PickupDef("lätt", 2_000, 2_000, 0, 0, "", 0, 0.5, 0.75)),
                List.of(new SpawnDef(2_000, 2_000, 0), new SpawnDef(2_100, 2_000, 180))));
    List<DrawList.Polyline> outlines =
        scene.stream()
            .filter(
                s ->
                    s instanceof DrawList.Polyline l
                        && l.closed()
                        && l.colour() == Palette.MINT
                        && l.size() == 4)
            .map(DrawList.Polyline.class::cast)
            .toList();
    assertEquals(2, outlines.size(), "the outline and, outside it, a halo: lighter");
    DrawList.Polyline ship = outlines.get(0);
    DrawList.Polyline halo = outlines.get(1);
    assertEquals(1.4, width(halo) / width(ship), 1e-3);
    assertTrue(halo.strength() < ship.strength(), "the halo is faint");
    // Player 2's ship is drawn after player 1's, in its own colour.
    DrawList.Polyline other =
        scene.subList(scene.indexOf(ship), scene.size()).stream()
            .filter(
                s ->
                    s instanceof DrawList.Polyline l
                        && l.closed()
                        && l.colour() == Palette.YELLOW
                        && l.size() == 4)
            .map(DrawList.Polyline.class::cast)
            .findFirst()
            .orElseThrow();
    assertEquals(0.75, width(ship) / width(other), 1e-3, "three quarters as long as the other");
  }

  private static double width(DrawList.Polyline l) {
    double least = Double.POSITIVE_INFINITY;
    double most = Double.NEGATIVE_INFINITY;
    for (int i = 0; i < l.size(); i++) {
      least = Math.min(least, l.x(i));
      most = Math.max(most, l.x(i));
    }
    return most - least;
  }
}
