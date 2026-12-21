package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * How a wall that wears is drawn (FX_R07.07, docs/adr/0116): by its edges in play, with a grain of
 * one dot to a piece; with a piece shot out, by the outline of what is left.
 */
class WornMarksTest {

  private static <T> T read(String path, java.util.function.BiFunction<InputStream, String, T> f)
      throws IOException {
    try (InputStream in =
        Files.newInputStream(Path.of(System.getProperty("fysix.assets")).resolve(path))) {
      return f.apply(in, path);
    }
  }

  /**
   * A wall 64 e wide and 96 high on the squares of its pieces, its face at x 5200, ahead of player
   * 1 at (5000, 10000).
   */
  private static Simulation match() throws IOException {
    return match(new WallDef.Material(1, 1, 1, 25));
  }

  private static Simulation match(WallDef.Material material) throws IOException {
    WallDef wall =
        new WallDef(
            "klippa",
            List.of(
                new Point(5200, 9952),
                new Point(5264, 9952),
                new Point(5264, 10048),
                new Point(5200, 10048)),
            material);
    LevelDef level =
        new LevelDef(
            FormatVersion.LEVEL,
            "slitage",
            20_000,
            20_000,
            List.of(wall),
            List.of(),
            List.of(),
            List.of(new SpawnDef(5000, 10_000, 0), new SpawnDef(15_000, 10_000, 180)),
            new Point(0, 0),
            false);
    TuningSet tuning = read("data/tuning.json", Formats::readTuning);
    ShipDef fighter = read("data/ships/fighter.json", Formats::readShip);
    WeaponDef cannon = read("data/weapons/cannon.json", Formats::readWeapon);
    WeaponDef bomb = read("data/weapons/bomb.json", Formats::readWeapon);
    RuleSet rules = read("data/rules/modern.json", Formats::readRules);
    return Simulations.create(
        new MatchSetup(
            level,
            tuning,
            rules,
            List.of(cannon, bomb),
            List.of(new Pilot(fighter, 0, 3), new Pilot(fighter, 1, 3)),
            0L));
  }

  /** The wall drawn at zoom 1, its middle in the middle of a screen of 1000. */
  private static DrawList draw(Simulation sim) {
    DrawList out = new DrawList();
    WornMarks.add(sim.view(), new CameraState(5232, 10_000, 1), 1000, 1000, 1, out);
    return out;
  }

  private static double edgeLength(DrawList scene) {
    double length = 0;
    for (DrawList.Shape shape : scene.shapes()) {
      if (shape instanceof DrawList.Polyline line && !line.closed() && line.size() == 2) {
        assertEquals(Palette.SOLID, line.colour());
        length += Math.hypot(line.x(1) - line.x(0), line.y(1) - line.y(0));
      }
    }
    return length;
  }

  /** The pieces of the wall among the walls things bounce off in the picture. */
  private static long pieces(Simulation sim) {
    return WornMarks.standing(sim.view()).stream().filter(w -> w.id().equals("klippa")).count();
  }

  private static long grain(DrawList scene) {
    return scene.shapes().stream()
        .filter(s -> s instanceof DrawList.Dot dot && dot.colour() == Palette.SOLID)
        .count();
  }

  @Test
  @Krav("FX_R07.07")
  void aWallThatWearsIsDrawnByItsEdgesInPlayAndAPieceShotOutLeavesAHole() throws IOException {
    Simulation sim = match();
    DrawList whole = draw(sim);
    assertEquals(2 * 64 + 2 * 96, edgeLength(whole), 1e-3, "its outline, at zoom 1");
    assertEquals(4 * 6, grain(whole), "a grain dot to a piece");
    assertEquals(24, pieces(sim), "what bounces meets its pieces");
    assertTrue(WornMarks.wornAt(sim.view())[0]);
    // Player 1 fires at it until a piece breaks off.
    List<SimEvent> events = new ArrayList<>();
    PlayerInput fire = new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);
    for (int t = 0;
        t < 240 && events.stream().noneMatch(SimEvent.BrokeOff.class::isInstance);
        t++) {
      sim.step(new TickInput(sim.tick(), List.of(fire, PlayerInput.NONE), List.of()), events::add);
    }
    assertTrue(events.stream().anyMatch(SimEvent.BrokeOff.class::isInstance), "a piece broke off");
    DrawList holed = draw(sim);
    // The face loses 16 e and the hole's three sides come in.
    assertEquals(2 * 64 + 2 * 96 + 32, edgeLength(holed), 1e-3, "the hole's edges drawn");
    assertEquals(23, grain(holed));
    assertEquals(23, pieces(sim));
    // Far out, the pieces are too small for a grain: only the edges.
    DrawList far = new DrawList();
    WornMarks.add(sim.view(), new CameraState(5232, 10_000, 0.2), 1000, 1000, 1, far);
    assertEquals(0, grain(far));
    assertFalse(far.shapes().isEmpty());
  }

  @Test
  @Krav("FX_R07.07")
  void aWallThatWearsKeepsItsMaterialsMarksInTheGameAndOneColourOnTheMapAndRadar()
      throws IOException {
    // Springy and hurting: red and dotted along its edges in the game, as any such wall.
    Simulation sim = match(new WallDef.Material(2, 1, 3, 25));
    DrawList game = draw(sim);
    long red = 0;
    long springDots = 0;
    for (DrawList.Shape shape : game.shapes()) {
      if (shape instanceof DrawList.Polyline line) {
        assertEquals(Palette.RED, line.colour());
        red++;
      } else if (shape instanceof DrawList.Dot dot && dot.strength() > 0.5f) {
        springDots++;
      }
    }
    assertTrue(red > 0);
    assertTrue(springDots > 0, "dotted along its edges");
    assertEquals(Palette.RED, WornMarks.colour(sim.view(), "klippa"), "its pieces' sparks");
    // On the map and the radar every wall is drawn in one colour and without dots.
    DrawList map = new DrawList();
    WornMarks.addEdges(sim.view(), x -> x, y -> y, 0.8f, map);
    assertFalse(map.shapes().isEmpty());
    for (DrawList.Shape shape : map.shapes()) {
      assertTrue(shape instanceof DrawList.Polyline line && line.colour() == Palette.SOLID);
    }
    assertEquals(Palette.SOLID, WornMarks.colour(match().view(), "klippa"));
  }
}
