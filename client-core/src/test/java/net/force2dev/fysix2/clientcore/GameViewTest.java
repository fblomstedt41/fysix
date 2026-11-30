package net.force2dev.fysix2.clientcore;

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
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.InputMapper;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.internal.GameView;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** What a duel looks like: panes, cameras, colours, marks and the heads-up display (W3). */
class GameViewTest {

  private static final double FRAME = 1.0 / 60;

  interface Reader<T> {
    T read(InputStream in, String source);
  }

  static <T> T read(String path, Reader<T> reader) {
    try (InputStream in =
        Files.newInputStream(Path.of(System.getProperty("fysix.assets")).resolve(path))) {
      return reader.read(in, path);
    } catch (IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
  }

  /** A duel between people on a shipped level, its picture, and the keys. */
  static final class Duel {
    final Simulation sim;
    final GameView view;
    final InputMapper input;
    final List<PlayerInput> controls = new ArrayList<>();

    Duel(String level, String rules, int players, SettingsDef settings) {
      TuningSet tuning = read("data/tuning.json", Formats::readTuning);
      ShipDef fighter = read("data/ships/fighter.json", Formats::readShip);
      WeaponDef cannon = read("data/weapons/cannon.json", Formats::readWeapon);
      RuleSet set = read("data/rules/" + rules + ".json", Formats::readRules);
      LevelDef map = read("levels/" + level + ".json", Formats::readLevel);
      List<Pilot> pilots = new ArrayList<>();
      List<Integer> who = new ArrayList<>();
      List<Boolean> bots = new ArrayList<>();
      for (int i = 0; i < players; i++) {
        pilots.add(new Pilot(fighter, i, 3));
        who.add(i);
        bots.add(false);
        controls.add(PlayerInput.NONE);
      }
      sim = Simulations.create(new MatchSetup(map, tuning, set, List.of(cannon), pilots, 0L));
      view = new GameView(tuning, fighter, set, settings, who, bots);
      input = new InputMapper(settings);
    }

    Duel(String level, String rules, int players) {
      this(level, rules, players, InputMapperTest.shipped());
    }

    void frames(int count) {
      for (int f = 0; f < count; f++) {
        List<net.force2dev.fysix2.sim.api.SimEvent> events = new ArrayList<>();
        for (int s = 0; s < 2; s++) {
          sim.step(new TickInput(sim.tick(), controls, List.of()), events::add);
        }
        view.update(sim.view(), input, events, FRAME);
      }
    }

    List<GamePane> panes() {
      return view.panes(sim.view(), 0, 1280, 720);
    }
  }

  @Test
  @Krav("FX_R08.12")
  void oneCameraFramesEveryoneWhileTheyFitAndEachGetsAPaneWhenTheyDoNot() {
    // In the cave the two start points are close enough for one view.
    Duel cave = new Duel("grottan", "modern", 2);
    cave.frames(10);
    assertFalse(cave.view.split());
    assertEquals(1, cave.panes().size());
    GamePane whole = cave.panes().get(0);
    assertEquals(
        List.of(0, 0, 1280, 720), List.of(whole.x(), whole.y(), whole.width(), whole.height()));
    assertEquals(2, whole.hud().size(), "both players' displays in the one pane");
    // The twin planets start the players in opposite corners: too far for one view.
    Duel twins = new Duel("tvillingarna", "modern", 2);
    twins.frames(10);
    assertTrue(twins.view.split());
    List<GamePane> halves = twins.panes();
    assertEquals(2, halves.size());
    assertEquals(List.of(0, 640), List.of(halves.get(0).x(), halves.get(1).x()));
    assertEquals(720, halves.get(0).height());
    // Four players: four quarters.
    Duel four = new Duel("tvillingarna", "modern", 4);
    four.frames(10);
    List<GamePane> quarters = four.panes();
    assertEquals(4, quarters.size());
    assertEquals(List.of(640, 360), List.of(quarters.get(3).width(), quarters.get(3).height()));
    // Split from the start when the settings say so, close or not.
    SettingsDef s = InputMapperTest.shipped();
    SettingsDef splitting =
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
            s.autoZoom(),
            s.zoom(),
            true,
            s.language(),
            s.textScale());
    Duel fixed = new Duel("grottan", "modern", 2, splitting);
    fixed.frames(1);
    assertEquals(2, fixed.panes().size());
  }

  private static long shapesIn(DrawList list, Palette colour) {
    return list.shapes().stream().filter(shape -> shape.colour() == colour).count();
  }

  @Test
  @Krav("FX_R14.19")
  void playersAreToldApartByColourAndByAMarkOnTheShip() {
    Duel cave = new Duel("grottan", "klassisk", 2);
    cave.frames(1);
    DrawList scene = cave.panes().get(0).scene();
    // Player 1 green: the outline alone. Player 2 yellow: the outline and a dot. Small as they are
    // here, both also have a ring and an arrow.
    List<DrawList.Shape> green =
        scene.shapes().stream().filter(shape -> shape.colour() == Palette.SHIP).toList();
    List<DrawList.Shape> yellow =
        scene.shapes().stream()
            .filter(shape -> shape.colour() == Palette.FLAME && !(shape instanceof DrawList.Dot))
            .toList();
    assertEquals(
        1,
        green.stream().filter(shape -> shape instanceof DrawList.Polyline p && p.closed()).count(),
        "one outline");
    assertTrue(yellow.stream().anyMatch(shape -> shape instanceof DrawList.Disc d && d.filled()));
    assertTrue(shapesIn(scene, Palette.SHIP) >= 1 && shapesIn(scene, Palette.FLAME) >= 2);
  }

  @Test
  @Krav("FX_R16.01")
  void theHeadsUpDisplayShowsWhatTheShipHasLeftItsSpeedWeaponLivesAndGoal() {
    Duel cave = new Duel("grottan", "modern", 2);
    cave.frames(1);
    HudBlock hud = cave.panes().get(0).hud().get(0);
    String all = String.join("\n", hud.lines());
    for (String part :
        List.of(
            "Spelare 1",
            "Skrov 100",
            "Sköld 50",
            "Energi",
            "Bränsle 100",
            "Fart",
            "Kanon",
            "Liv 3",
            "Mål")) {
      assertTrue(all.contains(part), part + " in " + all);
    }
    assertEquals(Palette.SHIP, hud.colour());
    assertEquals(Palette.FLAME, cave.panes().get(0).hud().get(1).colour());
  }

  @Test
  @Krav("FX_R08.11")
  void aKeyZoomsAllTheWayOutKeysZoomByHandAndTheAutomaticZoomCanBeOff() {
    Duel twins = new Duel("tvillingarna", "modern", 2);
    twins.frames(30);
    double normal = twins.view.half(0);
    twins.input.keyDown("M");
    twins.frames(1);
    assertEquals(2400.0, twins.view.half(0), "held: the largest view");
    assertTrue(normal < 2400);
    twins.input.keyUp("M");
    twins.input.keyDown("L");
    twins.frames(36);
    assertEquals(2.0, twins.view.factor(0), 0.01, "0.6 s of zooming in doubles the zoom");
    // Without the automatic zoom the scale is fixed.
    Duel classic = new Duel("tvillingarna", "klassisk", 2);
    classic.frames(30);
    assertEquals(600.0, classic.view.half(0));
    SettingsDef s = InputMapperTest.shipped();
    SettingsDef off =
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
    Duel manual = new Duel("tvillingarna", "modern", 2, off);
    manual.frames(30);
    assertEquals(600.0, manual.view.half(0), "the setting has effect");
  }

  @Test
  @Krav("FX_R08.16")
  void whileAPlayerFiresItsZoomChangesAtMostHalfAsFast() {
    // Two copies of the same duel with full thrust: the faster the ship, the more the camera wants
    // to show, so the view keeps changing. At three moments, from the same view, one frame is run
    // with the fire key held in one copy and not in the other.
    for (int moment : new int[] {10, 30, 60}) {
      Duel calm = new Duel("tvillingarna", "modern", 2);
      Duel firing = new Duel("tvillingarna", "modern", 2);
      for (Duel duel : List.of(calm, firing)) {
        duel.controls.set(0, new PlayerInput(0f, 1f, 0, Float.NaN));
        duel.frames(moment);
      }
      double before = calm.view.half(0);
      assertEquals(before, firing.view.half(0), 1e-9);
      firing.input.keyDown(".");
      calm.frames(1);
      firing.frames(1);
      double usual = Math.abs(calm.view.half(0) - before);
      double change = Math.abs(firing.view.half(0) - before);
      assertTrue(usual > 0.01, "the view is changing at frame " + moment + ": " + usual);
      assertEquals(usual / 2, change, 1e-9, "half as fast at frame " + moment);
    }
  }

  @Test
  @Krav({"FX_R09.14", "FX_R16.02"})
  void thePredictedPathIsDrawnUnderModernRulesAndNeverUnderClassic() {
    Duel modern = new Duel("tvillingarna", "modern", 2);
    Duel classic = new Duel("tvillingarna", "klassisk", 2);
    modern.frames(5);
    classic.frames(5);
    assertTrue(paths(modern.panes().get(0).scene()) >= 1);
    assertEquals(0, paths(classic.panes().get(0).scene()));
  }

  private static long paths(DrawList list) {
    return list.shapes().stream()
        .filter(
            shape ->
                shape instanceof DrawList.Polyline line
                    && !line.closed()
                    && shape.strength() == 0.35f)
        .count();
  }

  @Test
  @Krav("FX_R16.06")
  void theEffectsSettingDecidesHowMuchExhaustAndHowManyFrontsAreDrawn() {
    SettingsDef s = InputMapperTest.shipped();
    SettingsDef none =
        new SettingsDef(
            s.formatVersion(),
            s.players(),
            s.volumeAll(),
            s.volumeEffects(),
            s.volumeMusic(),
            s.volumeInterface(),
            s.fullscreen(),
            s.vsync(),
            0.0,
            s.predictedPath(),
            s.autoZoom(),
            s.zoom(),
            s.splitScreen(),
            s.language(),
            s.textScale());
    Duel full = new Duel("grottan", "modern", 2);
    Duel plain = new Duel("grottan", "modern", 2, none);
    for (Duel duel : List.of(full, plain)) {
      duel.controls.set(0, new PlayerInput(0f, 1f, 0, Float.NaN));
      duel.frames(30);
    }
    assertTrue(dots(full.panes().get(0).scene()) > dots(plain.panes().get(0).scene()) + 20);
  }

  private static long dots(DrawList list) {
    return list.shapes().stream().filter(shape -> shape instanceof DrawList.Dot).count();
  }

  @Test
  @Krav("FX_R08.10")
  void aShipTooSmallToReadHasARingAndAnArrowInItsPlayersColour() {
    // The cave shows its whole width, so the ships are a few pixels long.
    Duel cave = new Duel("grottan", "modern", 2);
    cave.frames(1);
    DrawList scene = cave.panes().get(0).scene();
    for (Palette colour : List.of(Palette.SHIP, Palette.FLAME)) {
      assertTrue(
          scene.shapes().stream()
              .anyMatch(s -> s.colour() == colour && s instanceof DrawList.Disc d && !d.filled()),
          "a ring in " + colour);
      assertTrue(
          scene.shapes().stream()
              .anyMatch(
                  s -> s.colour() == colour && s instanceof DrawList.Polyline p && p.size() == 5),
          "an arrow in " + colour);
    }
  }

  @Test
  @Krav("FX_R08.12")
  void whenEveryShipIsDestroyedAtOnceTheSharedViewKeepsItsSize() {
    // Under Klassisk the cave floor is deadly: two ships that do nothing fall onto it and are
    // destroyed in the same step. The shared camera then has no ship to frame.
    Duel cave = new Duel("grottan", "klassisk", 2);
    org.junit.jupiter.api.Assertions.assertTimeoutPreemptively(
        java.time.Duration.ofSeconds(20),
        () -> {
          for (int f = 0; f < 60 * 10; f++) {
            cave.frames(1);
            if (cave.sim.view().status(0).destroyed() && cave.sim.view().status(1).destroyed()) {
              break;
            }
          }
          assertTrue(
              cave.sim.view().status(0).destroyed() && cave.sim.view().status(1).destroyed());
          DrawList scene = cave.panes().get(0).scene();
          assertTrue(
              scene.shapes().size() < 5000, "a picture of ordinary size: " + scene.shapes().size());
        });
  }
}
