package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** A ship's mark on the radar follows the ship's size (FX_R03.03). */
class RadarShipMarkTest {

  private static final int HEIGHT = 720;

  private static <T> T read(String path, java.util.function.BiFunction<InputStream, String, T> f)
      throws IOException {
    try (InputStream in =
        Files.newInputStream(Path.of(System.getProperty("fysix.assets")).resolve(path))) {
      return f.apply(in, path);
    }
  }

  /** A duel on an empty level between two ships of the given classes. */
  private static Simulation duel(String first, String second) throws IOException {
    LevelDef level =
        new LevelDef(
            FormatVersion.LEVEL,
            "tomt",
            20_000,
            20_000,
            List.of(),
            List.of(),
            List.of(),
            List.of(new SpawnDef(5000, 10_000, 0), new SpawnDef(15_000, 10_000, 180)),
            new Point(0, 0),
            false);
    TuningSet tuning = read("data/tuning.json", Formats::readTuning);
    List<WeaponDef> weapons = new ArrayList<>();
    for (String weapon : List.of("cannon", "bomb", "rocket", "mine")) {
      weapons.add(read("data/weapons/" + weapon + ".json", Formats::readWeapon));
    }
    ShipDef a = read("data/ships/" + first + ".json", Formats::readShip);
    ShipDef b = read("data/ships/" + second + ".json", Formats::readShip);
    RuleSet rules = read("data/rules/modern.json", Formats::readRules);
    return Simulations.create(
        new MatchSetup(
            level, tuning, rules, weapons, List.of(new Pilot(a, 0, 3), new Pilot(b, 1, 3)), 0L));
  }

  /** The sizes of the two ships' marks: the last two dots of the radar, in slot order. */
  private static float[] marks(Simulation sim) {
    DrawList radar =
        Radar.build(
            sim.view(),
            new CameraState(5000, 10_000, 1),
            1280,
            HEIGHT,
            List.of(0, 1),
            List.of(),
            List.of(),
            List.of(),
            false);
    List<DrawList.Dot> dots = new ArrayList<>();
    for (DrawList.Shape shape : radar.shapes()) {
      if (shape instanceof DrawList.Dot dot) {
        dots.add(dot);
      }
    }
    return new float[] {dots.get(dots.size() - 2).size(), dots.get(dots.size() - 1).size()};
  }

  @Test
  @Krav("FX_R03.03")
  void aLargerShipHasALargerMarkOnTheRadarThanASmallerOne() throws IOException {
    double scale = Camera.screenScale(HEIGHT);
    float[] same = marks(duel("fighter", "fighter"));
    assertEquals(Radar.SHIP * scale, same[0], 1e-4, "the smallest ship's mark");
    assertEquals(same[0], same[1], 1e-6, "two ships of one size have marks of one size");
    // A fighter (radius 6) and a bomber (radius 8): the bomber's mark is larger by the root.
    float[] mixed = marks(duel("fighter", "bomber"));
    assertEquals(Radar.SHIP * scale, mixed[0], 1e-4, "the fighter, the smallest in play");
    assertEquals(mixed[0] * Math.sqrt(8.0 / 6.0), mixed[1], 1e-4, "the bomber's larger mark");
    // A ship many times the smallest's size is marked at most twice as large.
    assertEquals(Radar.LARGEST, Radar.shipSize(180, 4), 1e-9, "a carrier against a drone");
  }
}
