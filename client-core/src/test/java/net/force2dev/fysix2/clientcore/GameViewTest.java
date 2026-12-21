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
import java.util.Locale;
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
import net.force2dev.fysix2.sim.api.Ability;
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

  /** The display in the game's first language. */
  private static final net.force2dev.fysix2.clientcore.internal.Texts SWEDISH =
      ClientFixtures.texts("sv");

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
      this(read("levels/" + level + ".json", Formats::readLevel), rules, players, settings);
    }

    Duel(LevelDef map, String rules, int players, SettingsDef settings) {
      this(map, rules, java.util.stream.IntStream.range(0, players).boxed().toList(), settings);
    }

    /** A duel where slot i is flown by player {@code who.get(i)}. */
    Duel(LevelDef map, String rules, List<Integer> who, SettingsDef settings) {
      this(map, rules, who, settings, Ability.AFTERBURNER);
    }

    /** A duel whose ships carry an ability. */
    Duel(String level, String rules, int players, SettingsDef settings, Ability ability) {
      this(
          read("levels/" + level + ".json", Formats::readLevel),
          rules,
          java.util.stream.IntStream.range(0, players).boxed().toList(),
          settings,
          ability);
    }

    private Duel(
        LevelDef map, String rules, List<Integer> who, SettingsDef settings, Ability ability) {
      this(map, rules, who, settings, ability, read("data/tuning.json", Formats::readTuning));
    }

    /** A duel of people on a shipped level with tuning values of its own. */
    Duel(String level, String rules, int players, SettingsDef settings, TuningSet tuning) {
      this(
          read("levels/" + level + ".json", Formats::readLevel),
          rules,
          java.util.stream.IntStream.range(0, players).boxed().toList(),
          settings,
          Ability.AFTERBURNER,
          tuning);
    }

    /** The same on any level. */
    Duel(LevelDef map, String rules, int players, SettingsDef settings, TuningSet tuning) {
      this(
          map,
          rules,
          java.util.stream.IntStream.range(0, players).boxed().toList(),
          settings,
          Ability.AFTERBURNER,
          tuning);
    }

    private Duel(
        LevelDef map,
        String rules,
        List<Integer> who,
        SettingsDef settings,
        Ability ability,
        TuningSet tuning) {
      int players = who.size();
      ShipDef fighter = read("data/ships/fighter.json", Formats::readShip);
      WeaponDef cannon = read("data/weapons/cannon.json", Formats::readWeapon);
      RuleSet set = read("data/rules/" + rules + ".json", Formats::readRules);
      List<Pilot> pilots = new ArrayList<>();
      List<Boolean> bots = new ArrayList<>();
      for (int i = 0; i < players; i++) {
        pilots.add(new Pilot(fighter, i, 3, ability));
        bots.add(false);
        controls.add(PlayerInput.NONE);
      }
      List<WeaponDef> weapons =
          List.of(
              cannon,
              read("data/weapons/bomb.json", Formats::readWeapon),
              read("data/weapons/shrapnel.json", Formats::readWeapon));
      sim = Simulations.create(new MatchSetup(map, tuning, set, weapons, pilots, 0L));
      view = new GameView(map, tuning, fighter, weapons, set, settings, who, bots, SWEDISH);
      input = new InputMapper(settings);
    }

    Duel(String level, String rules, int players) {
      this(level, rules, players, InputMapperTest.shipped());
    }

    /** A match of any setup, such as a mission, flown by player 1 in slot 0. */
    Duel(MatchSetup setup) {
      sim = Simulations.create(setup);
      // An input for every slot, the computer's ships' among them, such as a mother ship's.
      for (int i = 0; i < sim.view().shipCount(); i++) {
        controls.add(PlayerInput.NONE);
      }
      SettingsDef settings = InputMapperTest.shipped();
      view =
          new GameView(
              setup.level(),
              setup.tuning(),
              setup.pilots().get(0).ship(),
              setup.weapons(),
              setup.rules(),
              settings,
              List.of(0),
              List.of(false),
              SWEDISH);
      input = new InputMapper(settings);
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
        scene.shapes().stream().filter(shape -> shape.colour() == Palette.MINT).toList();
    List<DrawList.Shape> yellow =
        scene.shapes().stream()
            .filter(shape -> shape.colour() == Palette.YELLOW && !(shape instanceof DrawList.Dot))
            .toList();
    assertEquals(
        1,
        green.stream().filter(shape -> shape instanceof DrawList.Polyline p && p.closed()).count(),
        "one outline");
    assertTrue(yellow.stream().anyMatch(shape -> shape instanceof DrawList.Disc d && d.filled()));
    assertTrue(shapesIn(scene, Palette.MINT) >= 1 && shapesIn(scene, Palette.YELLOW) >= 2);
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
    assertEquals(Palette.MINT, hud.colour());
    assertEquals(Palette.YELLOW, cave.panes().get(0).hud().get(1).colour());
  }

  @Test
  @Krav({"FX_R08.11", "FX_R09.14"})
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
  @Krav({"FX_R09.14", "FX_R16.03"})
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
    for (Palette colour : List.of(Palette.MINT, Palette.YELLOW)) {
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
  @org.junit.jupiter.api.Tag("timed")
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

  /** Every closed outline of a colour lies inside a pane of the given size. */
  private static boolean outlineInside(DrawList scene, Palette colour, int width, int height) {
    boolean found = false;
    for (DrawList.Shape shape : scene.shapes()) {
      if (shape.colour() == colour && shape instanceof DrawList.Polyline line && line.closed()) {
        found = true;
        for (int i = 0; i < line.size(); i++) {
          if (line.x(i) < 0 || line.x(i) > width || line.y(i) < 0 || line.y(i) > height) {
            return false;
          }
        }
      }
    }
    return found;
  }

  @Test
  @Krav("FX_R08.12")
  void theSharedCameraFramesEveryShipNotJustTheFirst() {
    // On the twin planets the players start in opposite corners, facing each other, too far apart
    // for one view. Flying toward each other they come close enough for the shared camera, which
    // must then show both, also where the level is larger than the view.
    Duel twins = new Duel("tvillingarna", "modern", 2);
    twins.controls.set(0, new PlayerInput(0f, 1f, 0, (float) Math.toRadians(-30)));
    twins.controls.set(1, new PlayerInput(0f, 1f, 0, (float) Math.toRadians(150)));
    twins.frames(1);
    assertTrue(twins.view.split(), "too far apart at the start");
    for (int f = 0; f < 60 * 20 && twins.view.split(); f++) {
      twins.frames(1);
    }
    assertFalse(twins.view.split(), "they came close enough to share a view");
    double apart =
        Math.hypot(
            twins.sim.view().ship(0).x() - twins.sim.view().ship(1).x(),
            twins.sim.view().ship(0).y() - twins.sim.view().ship(1).y());
    assertTrue(apart > 1000, "still far apart: " + apart);
    DrawList scene = twins.panes().get(0).scene();
    assertTrue(outlineInside(scene, Palette.MINT, 1280, 720), "player 1 in the picture");
    assertTrue(outlineInside(scene, Palette.YELLOW, 1280, 720), "player 2 in the picture");
  }

  @Test
  @Krav("FX_R16.01")
  void theDisplayShowsWhatTheShipHasLeftAsItChanges() {
    // Two fighters 300 e apart in open space; player 2 fires at player 1.
    LevelDef open =
        new LevelDef(
            net.force2dev.fysix2.format.api.FormatVersion.LEVEL,
            "open",
            20_000,
            20_000,
            List.of(),
            List.of(),
            List.of(),
            List.of(
                new net.force2dev.fysix2.format.api.SpawnDef(10_000, 10_000, 0),
                new net.force2dev.fysix2.format.api.SpawnDef(10_300, 10_000, 180)),
            new net.force2dev.fysix2.format.api.Point(0, 0),
            false);
    Duel duel = new Duel(open, "modern", 2, InputMapperTest.shipped());
    duel.controls.set(1, new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN));
    for (int f = 0; f < 60 * 2 && duel.sim.view().status(0).hull() >= 100; f++) {
      duel.frames(1);
    }
    net.force2dev.fysix2.sim.api.ShipStatus status = duel.sim.view().status(0);
    assertTrue(status.shield() < 1 && status.hull() < 100, status.toString());
    String all = String.join("\n", duel.panes().get(0).hud().get(0).lines());
    assertTrue(
        all.contains(
            String.format(
                java.util.Locale.ROOT, "Skrov %.0f   Sköld %.0f", status.hull(), status.shield())),
        all);
    assertTrue(
        all.contains(String.format(java.util.Locale.ROOT, "Energi %.0f", status.energy())), all);
    assertTrue(all.contains("Kanon (energi)"), "the weapon, from its file: " + all);
  }

  @Test
  @Krav("FX_R16.01")
  void theDisplayShowsTheFuelBurntAndTheLivesLost() {
    // The requirements auditor's P18b and P18c: player 1 burns fuel in its afterburner for a
    // second toward player 2, which then shoots it down. The display follows both, not what the
    // ship started with.
    LevelDef open =
        new LevelDef(
            net.force2dev.fysix2.format.api.FormatVersion.LEVEL,
            "open",
            20_000,
            20_000,
            List.of(),
            List.of(),
            List.of(),
            List.of(
                new net.force2dev.fysix2.format.api.SpawnDef(10_000, 10_000, 180),
                new net.force2dev.fysix2.format.api.SpawnDef(8_500, 10_000, 0)),
            new net.force2dev.fysix2.format.api.Point(0, 0),
            false);
    Duel duel = new Duel(open, "modern", 2, InputMapperTest.shipped());
    duel.controls.set(0, new PlayerInput(0f, 1f, PlayerInput.BUTTON_ABILITY, Float.NaN));
    duel.frames(60);
    double fuel = duel.sim.view().status(0).fuel();
    assertTrue(fuel < 99, "fuel burnt: " + fuel);
    String all = String.join("\n", duel.panes().get(0).hud().get(0).lines());
    assertTrue(all.contains(String.format(java.util.Locale.ROOT, "Bränsle %.0f", fuel)), all);
    // The lives the player reads: small ships after the name (docs/adr/0130).
    assertEquals(3, duel.sim.view().status(0).lives());
    assertEquals(3, DrawnDisplay.lives(duel.panes().get(0), "SPELARE 1"), "three ships drawn");
    duel.controls.set(0, PlayerInput.NONE);
    duel.controls.set(1, new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN));
    for (int f = 0; f < 60 * 30 && !duel.sim.view().status(0).destroyed(); f++) {
      duel.frames(1);
    }
    net.force2dev.fysix2.sim.api.ShipStatus status = duel.sim.view().status(0);
    assertTrue(status.destroyed() && status.lives() == 2, status.toString());
    all = String.join("\n", duel.panes().get(0).hud().get(0).lines());
    assertTrue(all.contains("Liv 2"), all);
    assertEquals(2, DrawnDisplay.lives(duel.panes().get(0), "SPELARE 1"), "a ship fewer drawn");
  }

  @Test
  @Krav({"FX_R16.01", "FX_R03.05"})
  void theDrawnDisplayReadsTheShipsHullShieldEnergyFuelSpeedMassAndAcceleration() {
    // The requirements auditor's round 4, B1: since the dials (docs/adr/0126) the player reads
    // the drawn display, not the lines. Player 1 burns fuel in its afterburner toward player 2,
    // which then shoots until player 1's hull is hurt. Each drawn number is then the ship's own.
    LevelDef open =
        new LevelDef(
            net.force2dev.fysix2.format.api.FormatVersion.LEVEL,
            "open",
            20_000,
            20_000,
            List.of(),
            List.of(),
            List.of(),
            List.of(
                new net.force2dev.fysix2.format.api.SpawnDef(10_000, 10_000, 180),
                new net.force2dev.fysix2.format.api.SpawnDef(8_500, 10_000, 0)),
            new net.force2dev.fysix2.format.api.Point(0, 0),
            false);
    Duel duel = new Duel(open, "modern", 2, InputMapperTest.shipped());
    duel.controls.set(0, new PlayerInput(0f, 1f, PlayerInput.BUTTON_ABILITY, Float.NaN));
    duel.frames(60);
    // Both fire, so that player 1 spends energy too.
    duel.controls.set(0, new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN));
    duel.controls.set(1, new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN));
    for (int f = 0; f < 60 * 30 && duel.sim.view().status(0).hull() >= 100; f++) {
      duel.frames(1);
    }
    net.force2dev.fysix2.sim.api.ShipStatus status = duel.sim.view().status(0);
    assertTrue(
        !status.destroyed()
            && status.hull() < 100
            && status.energy() < 99
            && status.fuel() < 99
            && status.mass() > 0,
        status.toString());
    List<net.force2dev.fysix2.clientcore.api.InterfaceDrawing.Text> drawn = new ArrayList<>();
    for (var text : duel.panes().get(0).display().texts()) {
      if (text.left() < 600) {
        drawn.add(text);
      }
    }
    // The dials' numbers, the four highest whole numbers, dial by dial from the left, the dial's
    // own above its inner ring's; the strip's numbers stand under the panel (docs/adr/0130).
    List<net.force2dev.fysix2.clientcore.api.InterfaceDrawing.Text> numbers =
        new ArrayList<>(
            drawn.stream()
                .filter(
                    t -> t.face() == net.force2dev.fysix2.clientcore.api.TextMetrics.Face.HEADING)
                .filter(t -> t.text().matches("\\d+"))
                .sorted(java.util.Comparator.comparingDouble(t -> -t.top()))
                .limit(4)
                .toList());
    numbers.sort(
        java.util.Comparator.comparingInt(
                (net.force2dev.fysix2.clientcore.api.InterfaceDrawing.Text t) ->
                    Math.round(t.left() + t.width() / 2))
            .thenComparingDouble(t -> -t.top()));
    assertEquals(
        List.of(
            whole(status.hull()),
            whole(status.shield()),
            whole(status.energy()),
            whole(status.fuel())),
        numbers.stream()
            .map(net.force2dev.fysix2.clientcore.api.InterfaceDrawing.Text::text)
            .toList(),
        "hull, shield, energy and fuel, as the ship has them: " + status);
    List<String> words =
        drawn.stream()
            .map(net.force2dev.fysix2.clientcore.api.InterfaceDrawing.Text::text)
            .toList();
    double speed = duel.sim.view().ship(0).speed();
    assertTrue(speed >= 1, "player 1 still moves: " + speed);
    assertTrue(words.contains("FART " + whole(speed)), "the speed: " + words);
    // In the strip, under the dials (docs/adr/0130): the round 5's N2.
    float dialsFoot = (float) numbers.stream().mapToDouble(t -> t.bottom()).min().orElseThrow();
    List<String> strip =
        drawn.stream().filter(t -> t.top() < dialsFoot).map(t -> t.text()).toList();
    assertTrue(
        strip.contains(String.format(Locale.ROOT, "%.1f", status.mass())), "the mass: " + strip);
    assertTrue(
        strip.contains(String.format(Locale.ROOT, "%.0f", status.acceleration())),
        "the acceleration: " + strip);
    assertTrue(strip.contains("KANON"), "the weapon, from its file: " + strip);
    // The goal once, in the box at the top. The lives drawn as ships are read in
    // theDisplayShowsTheFuelBurntAndTheLivesLost.
    assertEquals(
        1,
        duel.panes().get(0).display().texts().stream()
            .filter(t -> t.text().equals("Sista skepp kvar"))
            .count(),
        "the duel's goal");
  }

  private static String whole(double value) {
    return String.format(Locale.ROOT, "%.0f", value);
  }

  /** The span of the first player's ship as drawn in its own pane, in pixels. */
  private static double shipSpan(DrawList scene) {
    for (DrawList.Shape shape : scene.shapes()) {
      if (shape.colour() == Palette.MINT
          && shape instanceof DrawList.Polyline line
          && line.closed()) {
        double minX = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;
        for (int i = 0; i < line.size(); i++) {
          minX = Math.min(minX, line.x(i));
          maxX = Math.max(maxX, line.x(i));
          minY = Math.min(minY, line.y(i));
          maxY = Math.max(maxY, line.y(i));
        }
        return Math.hypot(maxX - minX, maxY - minY);
      }
    }
    throw new AssertionError("no ship in " + scene.shapes().size() + " shapes");
  }

  @Test
  @Krav("FX_R08.11")
  void zoomingByHandChangesThePictureInAPlayersOwnPane() {
    SettingsDef s = InputMapperTest.shipped();
    SettingsDef split =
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
    Duel twins = new Duel("tvillingarna", "modern", 2, split);
    twins.input.keyDown("L");
    twins.frames(36);
    double factor = twins.view.factor(0);
    double half = twins.view.half(0);
    double span = shipSpan(twins.panes().get(0).scene());
    twins.frames(36);
    twins.input.keyUp("L");
    // The picture's scale is the zoom over the view the automatic zoom asks for.
    double expected = span * (twins.view.factor(0) / factor) * (half / twins.view.half(0));
    assertTrue(twins.view.factor(0) > factor * 1.5, "zoomed in further: " + twins.view.factor(0));
    assertEquals(expected, shipSpan(twins.panes().get(0).scene()), expected * 0.02);
    // Held, the full-zoom key shows the largest view, however far the player has zoomed in.
    twins.input.keyDown("M");
    twins.frames(1);
    assertEquals(2400.0, twins.view.half(0) / twins.view.factor(0), 1e-9, "all the way out");
  }

  /** Two people far apart in empty space, each in a pane of its own. */
  static Duel duelInStillSpace() {
    return new Duel(stillSpace(), "modern", 2, split(false));
  }

  /** The same, with settings of the test's own. */
  static Duel duelInStillSpace(SettingsDef settings) {
    return new Duel(stillSpace(), "modern", 2, settings);
  }

  /** An explosion set off in a duel, and the picture carried forward by its frame. */
  static void explodeAt(Duel duel, double x, double y, double impulse) {
    explode(duel, x, y, impulse);
  }

  /** An empty level where two ships stand still, far apart, facing each other. */
  static LevelDef stillSpace() {
    return new LevelDef(
        net.force2dev.fysix2.format.api.FormatVersion.LEVEL,
        "still",
        20_000,
        20_000,
        List.of(),
        List.of(),
        List.of(),
        List.of(
            new net.force2dev.fysix2.format.api.SpawnDef(5000, 10_000, 0),
            new net.force2dev.fysix2.format.api.SpawnDef(15_000, 10_000, 180)),
        new net.force2dev.fysix2.format.api.Point(0, 0),
        false);
  }

  /** The first dot of a colour in a scene. */
  private static DrawList.Dot dot(DrawList list, Palette colour) {
    for (DrawList.Shape shape : list.shapes()) {
      if (shape instanceof DrawList.Dot dot && dot.colour() == colour) {
        return dot;
      }
    }
    throw new AssertionError("no " + colour + " dot");
  }

  @Test
  @Krav("FX_R04.01")
  void betweenStepsAShotIsDrawnFurtherAlongItsWay() {
    Duel duel = new Duel(stillSpace(), "modern", 2, InputMapperTest.shipped());
    duel.controls.set(0, new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN));
    duel.frames(1);
    duel.controls.set(0, PlayerInput.NONE);
    duel.frames(2);
    // The ships stand still, so the camera does too: only the shot moves between steps.
    float atStep =
        dot(duel.view.panes(duel.sim.view(), 0, 1280, 720).get(0).scene(), Palette.MINT).x();
    float halfway =
        dot(duel.view.panes(duel.sim.view(), 0.5, 1280, 720).get(0).scene(), Palette.MINT).x();
    duel.sim.step(new TickInput(duel.sim.tick(), duel.controls, List.of()), e -> {});
    float nextStep =
        dot(duel.view.panes(duel.sim.view(), 0, 1280, 720).get(0).scene(), Palette.MINT).x();
    assertTrue(nextStep - atStep > 1, "the shot moves on screen: " + (nextStep - atStep));
    assertEquals((nextStep - atStep) / 2, halfway - atStep, 1e-3, "half a step, half the way");
  }

  @Test
  @Krav("FX_R14.07")
  void theExhaustInADuelTurnsFromYellowOverRedToGreyAndFades() {
    Duel duel = new Duel(stillSpace(), "modern", 2, InputMapperTest.shipped());
    duel.controls.set(0, new PlayerInput(0f, 0.3f, 0, Float.NaN));
    duel.frames(60);
    DrawList scene = duel.view.panes(duel.sim.view(), 0, 1280, 720).get(0).scene();
    int young = 0;
    int old = 0;
    double youngStrength = 0;
    double oldStrength = 0;
    for (DrawList.Shape shape : scene.shapes()) {
      if (shape instanceof DrawList.Dot dot && dot.colour() == Palette.YELLOW) {
        young++;
        youngStrength += dot.strength();
      } else if (shape instanceof DrawList.Dot dot
          && (dot.colour() == Palette.RED || dot.colour() == Palette.WHITE)) {
        old++;
        oldStrength += dot.strength();
      }
    }
    assertTrue(young > 0 && old > 0, young + " young and " + old + " old particles");
    youngStrength /= young;
    oldStrength /= old;
    assertTrue(
        oldStrength < youngStrength, "older is fainter: " + oldStrength + " " + youngStrength);
  }

  @Test
  @Krav("FX_R08.16")
  void whileAPlayerFiresTheSharedViewChangesAtMostHalfAsFast() {
    // Two ships 2000 e apart flying at each other: the shared camera frames them both, and its view
    // shrinks as they close in.
    LevelDef near =
        new LevelDef(
            net.force2dev.fysix2.format.api.FormatVersion.LEVEL,
            "near",
            20_000,
            20_000,
            List.of(),
            List.of(),
            List.of(),
            List.of(
                new net.force2dev.fysix2.format.api.SpawnDef(9000, 10_000, 0),
                new net.force2dev.fysix2.format.api.SpawnDef(11_000, 10_000, 180)),
            new net.force2dev.fysix2.format.api.Point(0, 0),
            false);
    for (int moment : new int[] {20, 40}) {
      Duel calm = new Duel(near, "modern", 2, InputMapperTest.shipped());
      Duel firing = new Duel(near, "modern", 2, InputMapperTest.shipped());
      for (Duel duel : List.of(calm, firing)) {
        duel.controls.set(0, new PlayerInput(0f, 1f, 0, Float.NaN));
        duel.controls.set(1, new PlayerInput(0f, 1f, 0, Float.NaN));
        duel.frames(moment);
        assertEquals(1, duel.panes().size(), "one shared pane");
      }
      double before = calm.view.sharedHalf(calm.sim.view());
      assertEquals(before, firing.view.sharedHalf(firing.sim.view()), 1e-9);
      firing.input.keyDown(".");
      calm.frames(1);
      firing.frames(1);
      double usual = Math.abs(calm.view.sharedHalf(calm.sim.view()) - before);
      double change = Math.abs(firing.view.sharedHalf(firing.sim.view()) - before);
      assertTrue(usual > 0.01, "the shared view is changing at frame " + moment + ": " + usual);
      assertEquals(usual / 2, change, 1e-9, "half as fast at frame " + moment);
    }
  }

  /** The x of the first closed outline of a colour, the ship's nose. */
  private static float noseX(DrawList scene, Palette colour) {
    for (DrawList.Shape shape : scene.shapes()) {
      if (shape.colour() == colour && shape instanceof DrawList.Polyline line && line.closed()) {
        return line.x(0);
      }
    }
    throw new AssertionError("no " + colour + " outline");
  }

  @Test
  @Krav("FX_R04.01")
  void betweenStepsTheSharedCameraMovesOnWithTheShipsItFrames() {
    // Two ships side by side flying the same way: in the shared pane they stand still.
    LevelDef together =
        new LevelDef(
            net.force2dev.fysix2.format.api.FormatVersion.LEVEL,
            "together",
            40_000,
            20_000,
            List.of(),
            List.of(),
            List.of(),
            List.of(
                new net.force2dev.fysix2.format.api.SpawnDef(9000, 10_000, 0),
                new net.force2dev.fysix2.format.api.SpawnDef(9000, 10_400, 0)),
            new net.force2dev.fysix2.format.api.Point(0, 0),
            false);
    Duel duel = new Duel(together, "modern", 2, InputMapperTest.shipped());
    duel.controls.set(0, new PlayerInput(0f, 1f, 0, Float.NaN));
    duel.controls.set(1, new PlayerInput(0f, 1f, 0, Float.NaN));
    duel.frames(60);
    assertEquals(1, duel.panes().size(), "one shared pane");
    assertTrue(duel.sim.view().ship(0).velocityX() > 100, "the ships are moving");
    float atStep =
        noseX(duel.view.panes(duel.sim.view(), 0, 1280, 720).get(0).scene(), Palette.MINT);
    float halfway =
        noseX(duel.view.panes(duel.sim.view(), 0.5, 1280, 720).get(0).scene(), Palette.MINT);
    assertEquals(atStep, halfway, 1e-3, "the camera moved on with the ships");
  }

  /** An empty field of 20,000 with the two ships at these places and headings. */
  private static LevelDef space(double x0, double y0, double h0, double x1, double y1, double h1) {
    return new LevelDef(
        net.force2dev.fysix2.format.api.FormatVersion.LEVEL,
        "space",
        20_000,
        20_000,
        List.of(),
        List.of(),
        List.of(),
        List.of(
            new net.force2dev.fysix2.format.api.SpawnDef(x0, y0, h0),
            new net.force2dev.fysix2.format.api.SpawnDef(x1, y1, h1)),
        new net.force2dev.fysix2.format.api.Point(0, 0),
        false);
  }

  /** The y of the first closed outline of a colour, the ship's nose. */
  private static float noseY(DrawList scene, Palette colour) {
    for (DrawList.Shape shape : scene.shapes()) {
      if (shape.colour() == colour && shape instanceof DrawList.Polyline line && line.closed()) {
        return line.y(0);
      }
    }
    throw new AssertionError("no " + colour + " outline");
  }

  @Test
  @Krav("FX_R04.01")
  void betweenStepsTheSharedCameraMovesUpWithTheShipsItFrames() {
    // Two ships side by side flying up together: in the shared pane they stand still.
    Duel duel = new Duel(space(9_000, 5_000, 90, 9_400, 5_000, 90), "modern", 2, split(false));
    duel.controls.set(0, new PlayerInput(0f, 1f, 0, Float.NaN));
    duel.controls.set(1, new PlayerInput(0f, 1f, 0, Float.NaN));
    duel.frames(60);
    assertEquals(1, duel.panes().size(), "one shared pane");
    assertTrue(duel.sim.view().ship(0).velocityY() > 100, "the ships are moving up");
    float atStep =
        noseY(duel.view.panes(duel.sim.view(), 0, 1280, 720).get(0).scene(), Palette.MINT);
    float halfway =
        noseY(duel.view.panes(duel.sim.view(), 0.5, 1280, 720).get(0).scene(), Palette.MINT);
    assertEquals(atStep, halfway, 1e-3, "the camera moved up with the ships");
  }

  @Test
  @Krav("FX_R04.01")
  void betweenStepsAShipFlyingUpIsDrawnFurtherUp() {
    // Under Classic the scale is fixed; one ship flies up and one down as fast, so the shared
    // camera, between them, stands still: a ship can only move on screen by being drawn ahead.
    Duel duel =
        new Duel(space(10_000, 10_300, 90, 10_000, 9_700, 270), "klassisk", 2, split(false));
    duel.controls.set(0, new PlayerInput(0f, 1f, 0, Float.NaN));
    duel.controls.set(1, new PlayerInput(0f, 1f, 0, Float.NaN));
    duel.frames(90);
    assertEquals(1, duel.panes().size(), "one shared pane");
    float atStep =
        noseY(duel.view.panes(duel.sim.view(), 0, 1280, 720).get(0).scene(), Palette.MINT);
    float halfway =
        noseY(duel.view.panes(duel.sim.view(), 0.5, 1280, 720).get(0).scene(), Palette.MINT);
    duel.sim.step(new TickInput(duel.sim.tick(), duel.controls, List.of()), e -> {});
    float nextStep =
        noseY(duel.view.panes(duel.sim.view(), 0, 1280, 720).get(0).scene(), Palette.MINT);
    assertTrue(nextStep - atStep > 0.5, "the ship moves up on screen: " + (nextStep - atStep));
    assertEquals(
        0.5, (halfway - atStep) / (nextStep - atStep), 0.02, "half a step, about half the way");
  }

  @Test
  @Krav("FX_R04.01")
  void betweenStepsAShotFlyingUpIsDrawnFurtherUp() {
    Duel duel =
        new Duel(
            space(5_000, 10_000, 90, 15_000, 10_000, 270), "modern", 2, InputMapperTest.shipped());
    duel.controls.set(0, new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN));
    duel.frames(1);
    duel.controls.set(0, PlayerInput.NONE);
    duel.frames(2);
    // The ships stand still, so the camera does too: only the shot moves between steps.
    float atStep =
        dot(duel.view.panes(duel.sim.view(), 0, 1280, 720).get(0).scene(), Palette.MINT).y();
    float halfway =
        dot(duel.view.panes(duel.sim.view(), 0.5, 1280, 720).get(0).scene(), Palette.MINT).y();
    duel.sim.step(new TickInput(duel.sim.tick(), duel.controls, List.of()), e -> {});
    float nextStep =
        dot(duel.view.panes(duel.sim.view(), 0, 1280, 720).get(0).scene(), Palette.MINT).y();
    assertTrue(nextStep - atStep > 1, "the shot moves up on screen: " + (nextStep - atStep));
    assertEquals((nextStep - atStep) / 2, halfway - atStep, 1e-3, "half a step, half the way");
  }

  @Test
  @Krav("FX_R08.10")
  void theRingsArrowPointsUpAtAShipPointingUp() {
    Duel duel = new Duel(space(5_000, 10_000, 90, 15_000, 10_000, 270), "modern", 2, split(true));
    // The smallest hand zoom makes the ships too small to read.
    duel.input.keyDown("K");
    duel.frames(120);
    DrawList scene = duel.view.panes(duel.sim.view(), 0, 1280, 720).get(0).scene();
    DrawList.Disc ring =
        scene.shapes().stream()
            .filter(s -> s.colour() == Palette.MINT && s instanceof DrawList.Disc d && !d.filled())
            .map(DrawList.Disc.class::cast)
            .findFirst()
            .orElseThrow();
    DrawList.Polyline arrow =
        scene.shapes().stream()
            .filter(
                s ->
                    s.colour() == Palette.MINT && s instanceof DrawList.Polyline p && p.size() == 5)
            .map(DrawList.Polyline.class::cast)
            .findFirst()
            .orElseThrow();
    assertEquals(ring.x(), arrow.x(0), 1e-3, "straight above the ring's centre");
    assertEquals(ring.y() + ring.radius(), arrow.y(0), 1e-3, "from the ring's top");
    assertTrue(arrow.y(1) > arrow.y(0) && arrow.x(1) == arrow.x(0), "up");
  }

  /** The shipped settings with the screen split from the start, or not. */
  static SettingsDef split(boolean on) {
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
        on,
        s.language(),
        s.textScale());
  }

  @Test
  @Krav({"FX_R08.11", "FX_R08.16"})
  void theZoomAndFireKeysActOnTheSlotTheirPlayerFlies() {
    // Player 2 flies the first slot and player 1 the second: player 1's keys act on slot 2.
    Duel duel = new Duel(stillSpace(), "modern", List.of(1, 0), split(true));
    duel.input.keyDown("L");
    duel.frames(36);
    duel.input.keyUp("L");
    assertEquals(2.0, duel.view.factor(1), 0.01, "player 1 zoomed in the second slot");
    assertEquals(1.0, duel.view.factor(0), 1e-9, "the first slot is untouched");
    // Player 1's fire key halves the pace of the second slot's zoom, not the first's.
    for (int moment : new int[] {20, 40}) {
      Duel calm = new Duel(stillSpace(), "modern", List.of(1, 0), split(true));
      Duel firing = new Duel(stillSpace(), "modern", List.of(1, 0), split(true));
      for (Duel d : List.of(calm, firing)) {
        d.controls.set(1, new PlayerInput(0f, 1f, 0, Float.NaN));
        d.frames(moment);
      }
      double before = calm.view.half(1);
      firing.input.keyDown(".");
      calm.frames(1);
      firing.frames(1);
      double usual = Math.abs(calm.view.half(1) - before);
      assertTrue(usual > 0.01, "the view is changing: " + usual);
      assertEquals(usual / 2, Math.abs(firing.view.half(1) - before), 1e-9, "frame " + moment);
    }
  }

  @Test
  @Krav("FX_R08.11")
  void zoomingOutByHandWidensTheSharedCameraToo() {
    LevelDef near =
        new LevelDef(
            net.force2dev.fysix2.format.api.FormatVersion.LEVEL,
            "near",
            20_000,
            20_000,
            List.of(),
            List.of(),
            List.of(),
            List.of(
                new net.force2dev.fysix2.format.api.SpawnDef(9900, 10_000, 0),
                new net.force2dev.fysix2.format.api.SpawnDef(10_100, 10_000, 180)),
            new net.force2dev.fysix2.format.api.Point(0, 0),
            false);
    Duel calm = new Duel(near, "modern", 2, split(false));
    Duel zooming = new Duel(near, "modern", 2, split(false));
    zooming.input.keyDown("K");
    calm.frames(36);
    zooming.frames(36);
    zooming.input.keyUp("K");
    // The shared view eases toward what it wants; a second and a half is more than enough.
    calm.frames(90);
    zooming.frames(90);
    assertEquals(1, zooming.panes().size(), "one shared pane");
    assertEquals(0.5, zooming.view.factor(0), 0.01, "player 1 zoomed out");
    assertEquals(
        2 * calm.view.sharedHalf(calm.sim.view()),
        zooming.view.sharedHalf(zooming.sim.view()),
        calm.view.sharedHalf(calm.sim.view()) * 0.05,
        "the shared camera shows what player 1 asked to see");
  }

  /** The heading of the first closed outline of a colour: from its third point to its nose. */
  private static double headingOf(DrawList scene, Palette colour) {
    for (DrawList.Shape shape : scene.shapes()) {
      if (shape.colour() == colour && shape instanceof DrawList.Polyline line && line.closed()) {
        // The draw list's y grows upward, as the world's does.
        return Math.atan2(line.y(0) - line.y(2), line.x(0) - line.x(2));
      }
    }
    throw new AssertionError("no " + colour + " outline");
  }

  @Test
  @Krav("FX_R04.01")
  void betweenStepsATurningShipIsDrawnTurnedFurther() {
    Duel duel = new Duel(stillSpace(), "modern", 2, split(false));
    duel.controls.set(0, new PlayerInput(1f, 0f, 0, Float.NaN));
    duel.frames(30);
    double rate = duel.sim.view().ship(0).turnRate();
    assertTrue(Math.abs(rate) > 1, "turning: " + rate);
    double atStep =
        headingOf(duel.view.panes(duel.sim.view(), 0, 1280, 720).get(0).scene(), Palette.MINT);
    double halfway =
        headingOf(duel.view.panes(duel.sim.view(), 0.5, 1280, 720).get(0).scene(), Palette.MINT);
    assertEquals(
        rate / 240, Math.IEEEremainder(halfway - atStep, 2 * Math.PI), 1e-4, "half a step's turn");
  }

  @Test
  @Krav("FX_R08.10")
  void inADuelARingShowsBelowTwelvePixelsAndTheShipIsNeverDrawnBelowSix() {
    Duel duel = new Duel(stillSpace(), "modern", 2, split(true));
    double scale = net.force2dev.fysix2.clientcore.internal.Camera.screenScale(720);
    boolean sawRing = false;
    boolean sawNone = false;
    // From the smallest hand zoom to the largest.
    duel.input.keyDown("K");
    duel.frames(120);
    duel.input.keyUp("K");
    duel.input.keyDown("L");
    for (int frame = 0; frame < 240; frame++) {
      duel.frames(1);
      DrawList scene = duel.view.panes(duel.sim.view(), 0, 1280, 720).get(0).scene();
      double span = 0;
      boolean ring = false;
      for (DrawList.Shape shape : scene.shapes()) {
        if (shape.colour() == Palette.MINT
            && shape instanceof DrawList.Polyline line
            && line.closed()) {
          float min = Float.MAX_VALUE;
          float max = -Float.MAX_VALUE;
          for (int i = 0; i < line.size(); i++) {
            min = Math.min(min, line.x(i));
            max = Math.max(max, line.x(i));
          }
          span = Math.max(span, max - min);
        }
        ring |= shape.colour() == Palette.MINT && shape instanceof DrawList.Disc d && !d.filled();
      }
      assertTrue(span >= 6 * scale - 1e-3, "never shorter than six pixels: " + span);
      if (span < 12 * scale - 0.5) {
        assertTrue(ring, "a ring at " + span + " px");
        sawRing = true;
      } else if (span > 12 * scale + 0.5) {
        assertFalse(ring, "no ring at " + span + " px");
        sawNone = true;
      }
    }
    assertTrue(sawRing && sawNone, "both sides of twelve pixels were seen");
  }

  @Test
  @Krav("FX_R18.24")
  void farFromTheOriginADuelIsDrawnExactlyAsNearIt() {
    // The same duel near the origin and 90 000 e out: relative to the camera every shape is the
    // same, ships, shots and exhaust alike. Stars depend on where the camera is and are left out.
    List<List<float[]>> pictures = new ArrayList<>();
    for (double offset : new double[] {0, 90_000}) {
      LevelDef level =
          new LevelDef(
              net.force2dev.fysix2.format.api.FormatVersion.LEVEL,
              "far",
              200_000,
              200_000,
              List.of(),
              List.of(),
              List.of(),
              List.of(
                  new net.force2dev.fysix2.format.api.SpawnDef(offset + 9000.123, 10_000.456, 0),
                  new net.force2dev.fysix2.format.api.SpawnDef(offset + 9400.789, 10_000.456, 180)),
              new net.force2dev.fysix2.format.api.Point(0, 0),
              false,
              "",
              "",
              // Without walls round the field: they stay where the field is and do not move with
              // the test.
              net.force2dev.fysix2.format.api.LevelDef.EDGE_SOFT,
              0,
              net.force2dev.fysix2.format.api.LevelDef.FUEL_PLENTY,
              java.util.List.of("duel"),
              "none",
              net.force2dev.fysix2.format.api.LevelDef.DEFAULT_MIN_VIEW,
              net.force2dev.fysix2.format.api.LevelDef.DEFAULT_MAX_VIEW,
              java.util.List.of(),
              java.util.List.of(),
              java.util.List.of(),
              java.util.List.of());
      Duel duel = new Duel(level, "modern", 2, split(false));
      duel.controls.set(0, new PlayerInput(0.3f, 1f, PlayerInput.BUTTON_FIRE, Float.NaN));
      duel.frames(20);
      List<float[]> shapes = new ArrayList<>();
      for (DrawList.Shape shape :
          duel.view.panes(duel.sim.view(), 0.5, 1280, 720).get(0).scene().shapes()) {
        if (shape instanceof DrawList.Dot dot && dot.colour() != Palette.WHITE) {
          shapes.add(new float[] {dot.x(), dot.y()});
        } else if (shape instanceof DrawList.Polyline line
            && !(line.colour() == Palette.SOLID
                && line.strength()
                    == (float)
                        read("data/tuning.json", Formats::readTuning).value("grid.strength"))) {
          // The background grid is left out: its squares lie fixed in the world, so a level moved
          // by an offset that is no whole number of squares shows them elsewhere (docs/adr/0105).
          for (int i = 0; i < line.size(); i++) {
            shapes.add(new float[] {line.x(i), line.y(i)});
          }
        }
      }
      pictures.add(shapes);
    }
    assertEquals(pictures.get(0).size(), pictures.get(1).size(), "the same shapes");
    assertTrue(pictures.get(0).size() > 20, "ships, shots and exhaust: " + pictures.get(0).size());
    for (int i = 0; i < pictures.get(0).size(); i++) {
      assertEquals(pictures.get(0).get(i)[0], pictures.get(1).get(i)[0], 1e-3f, "x of point " + i);
      assertEquals(pictures.get(0).get(i)[1], pictures.get(1).get(i)[1], 1e-3f, "y of point " + i);
    }
  }

  /** The shipped settings with the automatic zoom off and the screen split from the start. */
  private static SettingsDef manualSplit() {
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
        false,
        s.zoom(),
        true,
        s.language(),
        s.textScale());
  }

  @Test
  @Krav("FX_R08.11")
  void theZoomByHandWorksWithTheAutomaticZoomOff() {
    Duel duel = new Duel(stillSpace(), "modern", 2, manualSplit());
    duel.frames(10);
    duel.input.keyDown("L");
    duel.frames(36);
    assertEquals(2.0, duel.view.factor(0), 0.01, "zoomed in by hand without the automatic zoom");
  }

  @Test
  @Krav("FX_R15.03")
  void withASplitScreenEachPaneHearsFromItsOwnShip() {
    Duel duel = new Duel(stillSpace(), "modern", 2, split(true));
    duel.frames(2);
    List<net.force2dev.fysix2.clientcore.internal.AudioDirector.Listener> listeners =
        duel.view.listeners(duel.sim.view());
    assertEquals(2, listeners.size());
    for (int slot = 0; slot < 2; slot++) {
      assertEquals(duel.sim.view().ship(slot).x(), listeners.get(slot).x(), 1e-9, "slot " + slot);
      assertEquals(duel.sim.view().ship(slot).y(), listeners.get(slot).y(), 1e-9, "slot " + slot);
    }
  }

  @Test
  @Krav("FX_R08.10")
  void inADuelTheRingsArrowPointsTheWayTheShipPoints() {
    // Zoomed all the way out the ship is too small to read: the ring's arrow shows its nose.
    Duel duel = new Duel(stillSpace(), "modern", 2, split(true));
    duel.input.keyDown("K");
    duel.frames(120);
    DrawList scene = duel.panes().get(0).scene();
    DrawList.Disc ring = null;
    DrawList.Polyline arrow = null;
    for (DrawList.Shape shape : scene.shapes()) {
      if (shape.colour() == Palette.MINT && shape instanceof DrawList.Disc d && !d.filled()) {
        ring = d;
      } else if (ring != null
          && arrow == null
          && shape.colour() == Palette.MINT
          && shape instanceof DrawList.Polyline line
          && !line.closed()) {
        arrow = line;
      }
    }
    assertTrue(ring != null && arrow != null, "a ring and its arrow");
    // The first ship points right (heading 0): the arrow starts at the ring and goes further right.
    assertTrue(arrow.x(0) > ring.x() && arrow.x(1) > arrow.x(0), "pointing right");
  }

  @Test
  @Krav("FX_R18.24")
  void farFromTheOriginAnExplosionsFrontIsPlacedExactlyAsNearIt() {
    List<float[]> rings = new ArrayList<>();
    for (double offset : new double[] {0, 90_000}) {
      LevelDef level =
          new LevelDef(
              net.force2dev.fysix2.format.api.FormatVersion.LEVEL,
              "far",
              200_000,
              200_000,
              List.of(),
              List.of(),
              List.of(),
              List.of(
                  new net.force2dev.fysix2.format.api.SpawnDef(offset + 9000.123, 10_000.456, 0),
                  new net.force2dev.fysix2.format.api.SpawnDef(offset + 9400.789, 10_000.456, 180)),
              new net.force2dev.fysix2.format.api.Point(0, 0),
              false);
      Duel duel = new Duel(level, "modern", 2, split(false));
      duel.frames(2);
      // A wave set off between the ships, as the sandbox would.
      duel.sim.step(
          new TickInput(
              duel.sim.tick(),
              duel.controls,
              List.of(
                  new net.force2dev.fysix2.sim.api.Command.Explode(
                      offset + 9200.0071, 10_050.0033, 600, 300))),
          e -> {});
      duel.frames(1);
      net.force2dev.fysix2.clientcore.api.Ring ring = duel.panes().get(0).rings().get(0);
      rings.add(new float[] {ring.centerX(), ring.centerY()});
    }
    assertEquals(rings.get(0)[0], rings.get(1)[0], 1e-3f, "x of the front's centre");
    assertEquals(rings.get(0)[1], rings.get(1)[1], 1e-3f, "y of the front's centre");
  }

  /** Sets off an explosion in a duel, as the sandbox would, and carries the picture a frame on. */
  static void explode(Duel duel, double x, double y, double impulse) {
    List<net.force2dev.fysix2.sim.api.SimEvent> events = new ArrayList<>();
    duel.sim.step(
        new TickInput(
            duel.sim.tick(),
            duel.controls,
            List.of(new net.force2dev.fysix2.sim.api.Command.Explode(x, y, impulse, 100))),
        events::add);
    duel.view.update(duel.sim.view(), duel.input, events, FRAME);
  }

  /** The settings with the four effect shares given. */
  private static SettingsDef effects(
      SettingsDef s, double distortion, double shake, double flashes, double particles) {
    return new SettingsDef(
        s.formatVersion(),
        s.players(),
        s.volumeAll(),
        s.volumeEffects(),
        s.volumeMusic(),
        s.volumeInterface(),
        s.fullscreen(),
        s.vsync(),
        distortion,
        shake,
        flashes,
        particles,
        s.predictedPath(),
        s.autoZoom(),
        s.zoom(),
        s.splitScreen(),
        s.language(),
        s.textScale(),
        s.colourVision(),
        s.fewerFlashes());
  }

  private static double flashRadius(DrawList scene) {
    double largest = 0;
    for (DrawList.Shape shape : scene.shapes()) {
      if (shape instanceof DrawList.Disc disc && disc.filled() && disc.colour() == Palette.WHITE) {
        largest = Math.max(largest, disc.radius());
      }
    }
    return largest;
  }

  /** A wormhole's unfilled white rings in a scene, largest first. */
  private static List<DrawList.Disc> mouthRings(DrawList scene) {
    return scene.shapes().stream()
        .filter(
            shape ->
                shape instanceof DrawList.Disc disc
                    && !disc.filled()
                    && disc.colour() == Palette.WHITE)
        .map(DrawList.Disc.class::cast)
        .sorted((a, b) -> Float.compare(b.radius(), a.radius()))
        .toList();
  }

  @Test
  @Krav("FX_R07.03.15")
  void aWormholesMouthsAreDrawnAsRingsAndAShipGoingThroughFlashesAtBoth() {
    LevelDef level =
        ClientFixtures.withWormholes(
            stillSpace(),
            List.of(
                new net.force2dev.fysix2.format.api.WormholeDef("in", 5_150, 10_000, 30, "ut"),
                new net.force2dev.fysix2.format.api.WormholeDef("ut", 5_000, 10_300, 45, "in")));
    Duel duel = new Duel(level, "modern", 2, split(false));
    duel.frames(1);
    DrawList scene = duel.panes().get(0).scene();
    List<DrawList.Disc> rings = mouthRings(scene);
    assertEquals(6, rings.size(), "three rings at each mouth: " + rings);
    // Each mouth's rings round its own centre: "in" to the right of "ut" and below it.
    List<DrawList.Disc> in =
        round(rings, rings.stream().max((a, b) -> Float.compare(a.x(), b.x())));
    List<DrawList.Disc> out =
        round(rings, rings.stream().min((a, b) -> Float.compare(a.x(), b.x())));
    assertTrue(in.get(0).y() < out.get(0).y(), "the pair higher up: screen y is up");
    for (List<DrawList.Disc> one : List.of(in, out)) {
      // The outer ring at the edge and two inside it, fainter inward.
      assertEquals(3, one.size(), one.toString());
      assertEquals(one.get(0).radius() * 2 / 3, one.get(1).radius(), 1e-3);
      assertEquals(one.get(0).radius() / 3, one.get(2).radius(), 1e-3);
      assertTrue(one.get(0).strength() > one.get(1).strength());
      assertTrue(one.get(1).strength() > one.get(2).strength());
    }
    // At its size: the pair is half as wide again, and 300 e apart is 300 e at the same zoom.
    assertEquals(1.5, out.get(0).radius() / in.get(0).radius(), 1e-3);
    double zoom = in.get(0).radius() / 30;
    assertEquals(300 * zoom, out.get(0).y() - in.get(0).y(), 0.5, "300 e above");
    assertEquals(0, flashRadius(scene), "no flash before");
    // Flown east into the first mouth, the ship comes out at the second: a flash at each rim.
    duel.controls.set(0, new PlayerInput(0f, 1f, 0, Float.NaN));
    boolean flashed = false;
    for (int f = 0; f < 120 && !flashed; f++) {
      duel.frames(1);
      flashed = flashRadius(duel.panes().get(0).scene()) > 0;
    }
    assertTrue(flashed, "a flash when it went through");
    assertTrue(duel.sim.view().ship(0).y() > 10_250, "out at the second mouth");
    DrawList after = duel.panes().get(0).scene();
    List<DrawList.Disc> afterRings = mouthRings(after);
    List<DrawList.Disc> flashes =
        after.shapes().stream()
            .filter(s -> s instanceof DrawList.Disc d && d.filled() && d.colour() == Palette.WHITE)
            .map(DrawList.Disc.class::cast)
            .toList();
    assertEquals(2, flashes.size(), "one where it went in, one where it came out");
    for (List<DrawList.Disc> mouth :
        List.of(
            round(afterRings, afterRings.stream().max((a, b) -> Float.compare(a.x(), b.x()))),
            round(afterRings, afterRings.stream().min((a, b) -> Float.compare(a.x(), b.x()))))) {
      DrawList.Disc edge = mouth.get(0);
      assertEquals(
          1,
          flashes.stream()
              .filter(
                  f -> Math.hypot(f.x() - edge.x(), f.y() - edge.y()) <= edge.radius() * 1.2 + 1)
              .count(),
          "a flash at the rim of each mouth: " + flashes + " " + edge);
    }
    // Each flash two and a half times the ship's radius, as a jump's.
    double zoomAfter =
        round(afterRings, afterRings.stream().max((a, b) -> Float.compare(a.x(), b.x())))
                .get(0)
                .radius()
            / 30;
    double flash = 2.5 * duel.sim.view().ship(0).radius() * zoomAfter;
    for (DrawList.Disc one : flashes) {
      assertEquals(flash, one.radius(), flash * 1e-3, "as large as a jump's flash");
    }
  }

  @Test
  @Krav("FX_R07.03.15")
  void aSmallWormholesRingsKeepTheirLeastSizeApart() {
    // Mouths of one e: the outer ring never smaller than six pixels in radius at the reference
    // height, the others two thirds and one third of it, so the three do not run together.
    LevelDef level =
        ClientFixtures.withWormholes(
            stillSpace(),
            List.of(
                new net.force2dev.fysix2.format.api.WormholeDef("in", 5_150, 10_000, 1, "ut"),
                new net.force2dev.fysix2.format.api.WormholeDef("ut", 5_000, 10_300, 1, "in")));
    Duel duel = new Duel(level, "modern", 2, split(false));
    duel.frames(1);
    double scale = net.force2dev.fysix2.clientcore.internal.Camera.screenScale(720);
    List<DrawList.Disc> rings = mouthRings(duel.panes().get(0).scene());
    assertEquals(6, rings.size(), rings.toString());
    for (DrawList.Disc ring : rings) {
      double r = ring.radius() / scale;
      assertTrue(
          Math.abs(r - 6) < 1e-3 || Math.abs(r - 4) < 1e-3 || Math.abs(r - 2) < 1e-3,
          "six, four and two pixels: " + r);
    }
  }

  /** The still space with a wall of a material ahead of player 1, its face at x 5200. */
  private static LevelDef wallAhead(net.force2dev.fysix2.format.api.WallDef.Material material) {
    LevelDef still = stillSpace();
    return new LevelDef(
        still.formatVersion(),
        still.name(),
        still.width(),
        still.height(),
        List.of(
            new net.force2dev.fysix2.format.api.WallDef(
                "klippa",
                List.of(
                    new net.force2dev.fysix2.format.api.Point(5200, 9952),
                    new net.force2dev.fysix2.format.api.Point(5264, 9952),
                    new net.force2dev.fysix2.format.api.Point(5264, 10048),
                    new net.force2dev.fysix2.format.api.Point(5200, 10048)),
                material)),
        still.bodies(),
        still.freeBodies(),
        still.spawns(),
        still.uniformGravity(),
        still.deadlyWalls());
  }

  private static long solidSparks(Duel duel) {
    return sparksIn(duel, Palette.SOLID);
  }

  private static long sparksIn(Duel duel, Palette colour) {
    var flying = duel.view.particles();
    long count = 0;
    for (int i = 0; i < flying.count(); i++) {
      count += flying.colour(i) == colour ? 1 : 0;
    }
    return count;
  }

  private static long openSolid(DrawList scene) {
    return scene.shapes().stream()
        .filter(s -> s instanceof DrawList.Polyline line && !line.closed() && line.size() == 2)
        .filter(s -> s.colour() == Palette.SOLID)
        .count();
  }

  private static long closedSolid(DrawList scene) {
    return scene.shapes().stream()
        .filter(s -> s instanceof DrawList.Polyline line && line.closed())
        .filter(s -> s.colour() == Palette.SOLID)
        .count();
  }

  @Test
  @Krav("FX_R07.07")
  void aWallThatWearsIsDrawnAsItStandsAndAPieceThatBreaksOffFallsToDust() {
    Duel rock =
        new Duel(
            wallAhead(net.force2dev.fysix2.format.api.WallDef.Material.STANDARD),
            "modern",
            2,
            split(false));
    rock.frames(1);
    Duel worn =
        new Duel(
            wallAhead(new net.force2dev.fysix2.format.api.WallDef.Material(1, 1, 1, 25)),
            "modern",
            2,
            split(false));
    worn.frames(1);
    // Not as its whole outline, as rock is: by its edges in play (WornMarksTest).
    assertEquals(
        closedSolid(rock.panes().get(0).scene()) - 1, closedSolid(worn.panes().get(0).scene()));
    assertEquals(
        openSolid(rock.panes().get(0).scene())
            + worn.sim.view().wornWalls().get(0).edges().size() / 2,
        openSolid(worn.panes().get(0).scene()),
        "a line for each edge in play");
    // Both fire until a piece of the wall that wears breaks off: the sparks of the rock's shots
    // and of the worn wall's are the same but for the piece's dust.
    PlayerInput fire = new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);
    worn.controls.set(0, fire);
    rock.controls.set(0, fire);
    for (int f = 0; f < 120 && worn.sim.view().wornWalls().get(0).pieces().size() == 24; f++) {
      worn.frames(1);
      rock.frames(1);
    }
    assertEquals(23, worn.sim.view().wornWalls().get(0).pieces().size(), "a piece broke off");
    long dust = particles(worn, false) - particles(rock, false);
    assertTrue(dust > 5, dust + " sparks of dust");
    // White hot at first, as every spark; a fifth of a second on, in the wall's colour.
    worn.controls.set(0, PlayerInput.NONE);
    rock.controls.set(0, PlayerInput.NONE);
    worn.frames(12);
    rock.frames(12);
    assertEquals(0, solidSparks(rock));
    assertTrue(solidSparks(worn) > 5, solidSparks(worn) + " in the wall's colour");
  }

  @Test
  @Krav("FX_R07.07")
  void aPieceOfAWallThatHurtsFallsToRedDust() {
    Duel rock =
        new Duel(
            wallAhead(new net.force2dev.fysix2.format.api.WallDef.Material(1, 1, 3, 0)),
            "modern",
            2,
            split(false));
    Duel worn =
        new Duel(
            wallAhead(new net.force2dev.fysix2.format.api.WallDef.Material(1, 1, 3, 25)),
            "modern",
            2,
            split(false));
    PlayerInput fire = new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);
    worn.controls.set(0, fire);
    rock.controls.set(0, fire);
    for (int f = 0; f < 120 && worn.sim.view().wornWalls().get(0).pieces().size() == 24; f++) {
      worn.frames(1);
      rock.frames(1);
    }
    assertEquals(23, worn.sim.view().wornWalls().get(0).pieces().size(), "a piece broke off");
    worn.controls.set(0, PlayerInput.NONE);
    rock.controls.set(0, PlayerInput.NONE);
    worn.frames(12);
    rock.frames(12);
    // A fifth of a second on, the piece's dust is in the red of a wall that hurts, not the blue.
    assertEquals(0, solidSparks(worn));
    long red = sparksIn(worn, Palette.RED) - sparksIn(rock, Palette.RED);
    assertTrue(red > 5, red + " sparks of red dust");
  }

  /** The rings round the same centre as a ring, largest first. */
  private static List<DrawList.Disc> round(
      List<DrawList.Disc> rings, java.util.Optional<DrawList.Disc> one) {
    DrawList.Disc centre = one.orElseThrow();
    return rings.stream()
        .filter(r -> Math.abs(r.x() - centre.x()) < 1e-3 && Math.abs(r.y() - centre.y()) < 1e-3)
        .sorted((a, b) -> Float.compare(b.radius(), a.radius()))
        .toList();
  }

  /** How many of a duel's particles in flight are smoke, or are not. */
  private static long particles(Duel duel, boolean smoke) {
    var particles = duel.view.particles();
    long count = 0;
    for (int i = 0; i < particles.count(); i++) {
      count += particles.smoke(i) == smoke ? 1 : 0;
    }
    return count;
  }

  private static long dotsIn(DrawList scene, Palette colour) {
    return scene.shapes().stream()
        .filter(shape -> shape instanceof DrawList.Dot && shape.colour() == colour)
        .count();
  }

  @Test
  @Krav({"FX_R14.13", "FX_R08.15"})
  void aLargerExplosionHasALargerFlashMoreSparksAndSmokeAndShakesTheCameraMore() {
    TuningSet tuning = read("data/tuning.json", Formats::readTuning);
    // The three sizes of wave that a destroyed object sets off by its mass (FX_R14.05).
    double[] impulses = {
      tuning.value("wave.smallImpulse"),
      tuning.value("wave.mediumImpulse"),
      tuning.value("wave.largeImpulse")
    };
    double[] flash = new double[3];
    long[] sparks = new long[3];
    long[] smoke = new long[3];
    double[] shake = new double[3];
    for (int k = 0; k < 3; k++) {
      Duel duel = new Duel(stillSpace(), "modern", 2, split(false));
      duel.frames(2);
      assertEquals(0, flashRadius(duel.panes().get(0).scene()), "no flash before");
      // In the first ship's view, too far for the wave to reach it.
      explode(duel, 5000, 10_150, impulses[k]);
      DrawList scene = duel.panes().get(0).scene();
      flash[k] = flashRadius(scene);
      // Young sparks are white and smoke is faint white, as stars are (docs/adr/0100): both are
      // counted in the store, and drawn as every particle is (CameraAndSceneTest).
      sparks[k] = particles(duel, false);
      smoke[k] = particles(duel, true);
      shake[k] = duel.view.shake(0);
    }
    for (int k = 1; k < 3; k++) {
      assertTrue(flash[k] > flash[k - 1], "flash " + java.util.Arrays.toString(flash));
      assertTrue(sparks[k] > sparks[k - 1], "sparks " + java.util.Arrays.toString(sparks));
      assertTrue(smoke[k] > smoke[k - 1], "smoke " + java.util.Arrays.toString(smoke));
      assertTrue(shake[k] > shake[k - 1], "shake " + java.util.Arrays.toString(shake));
    }
    // Each grows as the square root of the push: sixteen times the push, four times as large.
    double size = Math.sqrt(impulses[2] / impulses[0]);
    assertEquals(size, flash[2] / flash[0], 1e-3);
    assertEquals(size, (double) sparks[2] / sparks[0], 0.05);
    assertEquals(size, (double) smoke[2] / smoke[0], 0.05);
    assertEquals(size, shake[2] / shake[0], 1e-9);
  }

  @Test
  @Krav("FX_R08.15")
  void theShakeThrowsTheCameraAboutDiesAwayAndIsScaledByTheSetting() {
    SettingsDef s = split(false);
    double[] shares = {1, 0.5, 0};
    double[] shake = new double[3];
    float[] shipX = new float[3];
    float[] shipY = new float[3];
    List<List<Float>> frames = new ArrayList<>();
    Duel full = null;
    for (int k = 0; k < 3; k++) {
      Duel duel = new Duel(stillSpace(), "modern", 2, effects(s, 1, shares[k], 1, 1));
      duel.frames(2);
      explode(duel, 5000, 10_150, 2000);
      shake[k] = duel.view.shake(0);
      DrawList.Polyline outline = outline(duel.panes().get(0).scene(), Palette.MINT);
      shipX[k] = outline.x(0);
      shipY[k] = outline.y(0);
      frames.add(radarFrame(duel.panes().get(0)));
      if (k == 0) {
        full = duel;
      }
    }
    assertTrue(shake[0] > 0, "the camera shakes");
    assertEquals(shake[0] / 2, shake[1], 1e-12, "half the setting, half the shake");
    assertEquals(0, shake[2], "none at 0 %");
    // The ships stand still in all three: only the camera has moved, by about the shake's share of
    // the pane's half height.
    double moved = Math.hypot(shipX[0] - shipX[2], shipY[0] - shipY[2]);
    assertEquals(shake[0] * 360, moved, 0.5, "the picture is thrown about");
    // The interface does not shake: the radar is where it is without a shake.
    assertEquals(frames.get(2), frames.get(0), "the radar's frame of the picture stays still");
    // It dies away in time and stops.
    double before = full.view.shake(0);
    full.frames(1);
    assertTrue(full.view.shake(0) < before, "less a frame later");
    full.frames(180);
    assertEquals(0, full.view.shake(0), "still after three seconds");
  }

  private static List<Float> radarFrame(GamePane pane) {
    for (DrawList.Shape shape : pane.overlay().shapes()) {
      if (shape instanceof DrawList.Polyline line
          && line.size() == 4
          && line.colour() == Palette.WHITE
          && line.strength() == 0.6f) {
        List<Float> corners = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
          corners.add(line.x(i));
          corners.add(line.y(i));
        }
        return corners;
      }
    }
    throw new AssertionError("no frame on the radar");
  }

  private static long outlines(DrawList scene, Palette colour) {
    return scene.shapes().stream()
        .filter(s -> s instanceof DrawList.Polyline line && line.closed() && s.colour() == colour)
        .count();
  }

  private static DrawList.Polyline outline(DrawList scene, Palette colour) {
    for (DrawList.Shape shape : scene.shapes()) {
      if (shape instanceof DrawList.Polyline line && line.closed() && line.colour() == colour) {
        return line;
      }
    }
    throw new AssertionError("no outline in " + colour);
  }

  @Test
  @Krav("FX_R14.16")
  void eachEffectAtHalfIsDrawnAtHalf() {
    SettingsDef s = split(false);
    Duel full = new Duel(stillSpace(), "modern", 2, effects(s, 1, 1, 1, 1));
    Duel half = new Duel(stillSpace(), "modern", 2, effects(s, 0.5, 0.5, 0.5, 0.5));
    for (Duel duel : List.of(full, half)) {
      duel.controls.set(0, new PlayerInput(0f, 1f, 0, Float.NaN));
      duel.frames(30);
      explode(duel, 5000, 10_150, 8000);
    }
    GamePane a = full.panes().get(0);
    GamePane b = half.panes().get(0);
    // The distortion: each ring bends the picture half as much.
    assertEquals(a.rings().size(), b.rings().size());
    assertTrue(a.rings().size() > 0, "a ring to bend the picture");
    assertEquals(a.rings().get(0).strength() / 2, b.rings().get(0).strength(), 1e-4);
    // The flash: half as bright.
    assertEquals(flashStrength(a.scene()) / 2, flashStrength(b.scene()), 1e-4);
    // The particles: about half as many sparks, smoke and exhaust.
    long many = dots(a.scene()) - dotsIn(a.scene(), Palette.WHITE);
    long fewer = dots(b.scene()) - dotsIn(b.scene(), Palette.WHITE);
    assertEquals(many / 2.0, (double) fewer, many * 0.05, "particles");
    // The shake: half as far.
    assertEquals(full.view.shake(0) / 2, half.view.shake(0), 1e-12);
  }

  @Test
  @Krav("FX_R14.16")
  void eachEffectFollowsItsOwnSettingAndNoOther() {
    // Four different shares, so that an effect reading another's setting shows.
    SettingsDef s = split(false);
    Duel full = new Duel(stillSpace(), "modern", 2, effects(s, 1, 1, 1, 1));
    Duel mixed = new Duel(stillSpace(), "modern", 2, effects(s, 0.8, 0.6, 0.4, 0.2));
    for (Duel duel : List.of(full, mixed)) {
      duel.controls.set(0, new PlayerInput(0f, 1f, 0, Float.NaN));
      duel.frames(30);
      explode(duel, 5000, 10_150, 8000);
    }
    GamePane a = full.panes().get(0);
    GamePane b = mixed.panes().get(0);
    assertTrue(a.rings().size() > 0, "a ring to bend the picture");
    assertEquals(
        a.rings().get(0).strength() * 0.8, b.rings().get(0).strength(), 1e-4, "distortion");
    assertEquals(full.view.shake(0) * 0.6, mixed.view.shake(0), 1e-12, "shake");
    assertEquals(flashStrength(a.scene()) * 0.4, flashStrength(b.scene()), 1e-4, "flashes");
    long many = dots(a.scene()) - dotsIn(a.scene(), Palette.WHITE);
    long fewer = dots(b.scene()) - dotsIn(b.scene(), Palette.WHITE);
    assertEquals(many * 0.2, (double) fewer, many * 0.05, "particles");
  }

  private static double flashStrength(DrawList scene) {
    double strongest = 0;
    for (DrawList.Shape shape : scene.shapes()) {
      if (shape instanceof DrawList.Disc disc && disc.filled() && disc.colour() == Palette.WHITE) {
        strongest = Math.max(strongest, disc.strength());
      }
    }
    return strongest;
  }

  @Test
  @Krav("FX_R14.16")
  void withEveryEffectAtNothingTheGameIsDrawnWhole() {
    Duel plain = new Duel(stillSpace(), "modern", 2, effects(split(false), 0, 0, 0, 0));
    Duel full = new Duel(stillSpace(), "modern", 2, split(false));
    for (Duel duel : List.of(plain, full)) {
      duel.controls.set(0, new PlayerInput(0f, 1f, PlayerInput.BUTTON_FIRE, Float.NaN));
      duel.frames(5);
      explode(duel, 5000, 10_150, 2000);
    }
    DrawList without = plain.panes().get(0).scene();
    DrawList with = full.panes().get(0).scene();
    // No flash, spark, smoke, exhaust, ring or shake...
    assertEquals(0, flashRadius(without));
    assertEquals(0, plain.view.particles().count(), "no spark, smoke or exhaust");
    assertEquals(0, dotsIn(without, Palette.RED));
    assertEquals(List.of(), plain.panes().get(0).rings());
    assertEquals(0, plain.view.shake(0));
    assertTrue(flashRadius(with) > 0 && full.view.particles().count() > 0, "the full one has them");
    // ...but both ships, every shot and both displays are there, as with every effect on.
    List<GamePane> panes = plain.panes();
    for (int p = 0; p < panes.size(); p++) {
      for (Palette colour : List.of(Palette.MINT, Palette.YELLOW)) {
        assertEquals(
            outlines(full.panes().get(p).scene(), colour),
            outlines(panes.get(p).scene(), colour),
            "outlines in " + colour);
      }
    }
    assertEquals(1, outlines(without, Palette.MINT), "the first ship in its pane");
    assertTrue(plain.sim.view().shotCount() > 0, "the first ship has fired");
    assertEquals(plain.sim.view().shotCount(), dotsIn(without, Palette.MINT), "every shot drawn");
    assertEquals(2, panes.stream().mapToInt(pane -> pane.hud().size()).sum(), "both displays");
  }

  /** The arrows of a pane's interface: closed three-point outlines. */
  private static List<DrawList.Polyline> arrows(GamePane pane) {
    List<DrawList.Polyline> found = new ArrayList<>();
    for (DrawList.Shape shape : pane.overlay().shapes()) {
      if (shape instanceof DrawList.Polyline line && line.closed() && line.size() == 3) {
        found.add(line);
      }
    }
    return found;
  }

  @Test
  @Krav("FX_R08.14")
  void theRadarShowsTheWholeLevelWithItsBodiesWallsShipsAndThePartThePaneShows() {
    Duel twins = new Duel("tvillingarna", "modern", 2);
    twins.frames(10);
    assertTrue(twins.view.split());
    var world = twins.sim.view();
    for (int p = 0; p < 2; p++) {
      GamePane pane = twins.panes().get(p);
      DrawList overlay = pane.overlay();
      long bodies =
          overlay.shapes().stream()
              .filter(
                  s -> s instanceof DrawList.Disc d && d.filled() && d.colour() == Palette.SOLID)
              .count();
      assertEquals(world.bodyCount(), bodies, "every body");
      // Every wall of the level; the walls round the field are left to the radar's own frame.
      long levelWalls =
          world.walls().stream()
              .filter(
                  w ->
                      !w.id()
                          .startsWith(net.force2dev.fysix2.format.api.LevelChecks.EDGE_WALL_PREFIX))
              .count();
      assertEquals(4, world.walls().size() - levelWalls, "the four round the field");
      assertEquals(levelWalls, outlines(overlay, Palette.SOLID), "every wall of the level");
      DrawList.Dot first = dot(overlay, Palette.MINT);
      DrawList.Dot second = dot(overlay, Palette.YELLOW);
      // The first ship starts left and above the second, in the world and on the radar.
      assertTrue(first.x() < second.x() && first.y() > second.y(), "ships placed as in the world");
      // The radar sits at the bottom, in the middle, inside the pane.
      assertTrue(first.y() < pane.height() / 3.0 && second.y() > 0, "at the bottom");
      assertTrue(Math.abs((first.x() + second.x()) / 2 - pane.width() / 2.0) < pane.width() / 4.0);
      // The frame of what the pane shows holds its own ship's mark and not the other's.
      DrawList.Polyline frame = null;
      for (DrawList.Shape shape : overlay.shapes()) {
        if (shape instanceof DrawList.Polyline line
            && line.size() == 4
            && line.colour() == Palette.WHITE
            && line.strength() == 0.6f) {
          frame = line;
        }
      }
      assertTrue(frame != null, "a frame round what the pane shows");
      // As wide against its height as the pane: the frame is the picture, made small.
      double frameWidth = Math.abs(frame.x(2) - frame.x(0));
      double frameHeight = Math.abs(frame.y(2) - frame.y(0));
      assertEquals(
          (double) pane.width() / pane.height(), frameWidth / frameHeight, 0.02, "its shape");
      DrawList.Dot own = p == 0 ? first : second;
      DrawList.Dot other = p == 0 ? second : first;
      assertTrue(inside(frame, own.x(), own.y()), "its own ship is in the picture");
      assertFalse(inside(frame, other.x(), other.y()), "the other is not");
    }
    // The radar is interface, not world: none of it is in the scene that is bent.
    DrawList scene = twins.panes().get(0).scene();
    assertFalse(
        scene.shapes().stream().anyMatch(s -> s instanceof DrawList.Dot d && d.size() > 100),
        "no radar background in the world picture");
  }

  private static boolean inside(DrawList.Polyline frame, float x, float y) {
    float left = Math.min(frame.x(0), frame.x(2));
    float right = Math.max(frame.x(0), frame.x(2));
    float low = Math.min(frame.y(0), frame.y(2));
    float high = Math.max(frame.y(0), frame.y(2));
    return x >= left && x <= right && y >= low && y <= high;
  }

  @Test
  @Krav({"FX_R08.14", "FX_R08.02"})
  void anArrowAtTheEdgePointsTowardTheNearestEnemyOutsideThePicture() {
    // Four on the twin planets: the nearest enemy of the first player (900, 5000) is the third
    // (900, 1000), straight below; the others are farther.
    Duel four = new Duel("tvillingarna", "modern", 4);
    four.frames(10);
    GamePane pane = four.panes().get(0);
    List<DrawList.Polyline> arrows = arrows(pane);
    assertEquals(1, arrows.size(), "one arrow, for the one player of the pane");
    DrawList.Polyline arrow = arrows.get(0);
    assertEquals(Palette.ROSE, arrow.colour(), "in the third player's colour, rose");
    float tipX = arrow.x(0);
    float tipY = arrow.y(0);
    assertTrue(tipX > 0 && tipX < pane.width() && tipY > 0 && tipY < pane.height(), "inside");
    assertTrue(tipY < pane.height() * 0.1, "at the lower edge: " + tipY);
    assertEquals(pane.width() / 2.0, tipX, pane.width() * 0.05, "straight below the middle");
    // The tip is the end that points: it is farther from the middle than the base.
    float baseY = (arrow.y(1) + arrow.y(2)) / 2;
    assertTrue(tipY < baseY, "pointing down");
    // Narrow, so that the eye tells the tip from the base: half as wide as it is long.
    double length = Math.hypot(tipX - (arrow.x(1) + arrow.x(2)) / 2, tipY - baseY);
    double base = Math.hypot(arrow.x(1) - arrow.x(2), arrow.y(1) - arrow.y(2));
    assertEquals(0.5, base / length, 1e-3, "width over length");
    // In the cave both ships are in the one picture: no arrow.
    Duel cave = new Duel("grottan", "modern", 2);
    cave.frames(10);
    assertFalse(cave.view.split());
    assertEquals(List.of(), arrows(cave.panes().get(0)));
  }

  @Test
  @Krav("FX_R14.17")
  void shipsShotsMotherShipsTeamRingsAndCarriedFlagsAreDrawnAfterEveryEffect() {
    Duel duel = new Duel(stillSpace(), "modern", 2, split(false));
    duel.controls.set(0, new PlayerInput(0f, 1f, PlayerInput.BUTTON_FIRE, Float.NaN));
    duel.frames(40);
    // An explosion over the first ship's way: a flash, sparks and smoke on top of it.
    explode(duel, duel.sim.view().ship(0).x(), duel.sim.view().ship(0).y() + 150, 8000);
    duel.frames(1);
    assertDrawnAfterEffects(
        duel,
        shape ->
            (shape instanceof DrawList.Dot && shape.colour() == Palette.MINT)
                || (shape instanceof DrawList.Polyline line
                    && line.closed()
                    && (line.colour() == Palette.MINT || line.colour() == Palette.YELLOW)),
        "a ship or a shot");
    // A mother ship is a ship (FX_R12.08): smoke over its bow does not hide its parts, each a
    // ring, a disc, a barrel or a cross in the computer's colour, or the shield's white rings.
    Duel mother = new Duel(motherShipMatch());
    mother.frames(10);
    var carrier = mother.sim.view().motherShips().get(0);
    explode(mother, carrier.x() + 150, carrier.y(), 8000);
    mother.frames(1);
    assertDrawnAfterEffects(
        mother,
        shape ->
            (shape instanceof DrawList.Disc disc
                    && (disc.colour() == Palette.RED
                        || (disc.colour() == Palette.WHITE && !disc.filled())))
                || (shape instanceof DrawList.Polyline line && line.colour() == Palette.RED),
        "a mother ship's part");
    // In a flag match the first ship, of the red team, carries the blue flag: the flag over it,
    // and the ring of each ship's team, are drawn over the smoke as the ships are.
    Duel flag = new Duel(flagMatch());
    flag.frames(2);
    assertEquals(0, flag.sim.view().teams().flags().get(1).carrier(), "the blue flag is carried");
    explode(flag, flag.sim.view().ship(0).x(), flag.sim.view().ship(0).y() + 150, 8000);
    flag.frames(1);
    assertDrawnAfterEffects(
        flag,
        shape ->
            shape instanceof DrawList.Polyline line
                && line.closed()
                && line.size() == 3
                && line.colour() == Palette.SOLID,
        "the carried blue flag's pennant");
    assertDrawnAfterEffects(
        flag,
        shape ->
            (shape instanceof DrawList.Disc disc
                    && !disc.filled()
                    && disc.strength() == 0.6f
                    && disc.colour() == Palette.RED)
                || (shape instanceof DrawList.Polyline line
                    && line.closed()
                    && line.size() == 4
                    && line.strength() == 0.6f
                    && line.colour() == Palette.SOLID),
        "a team's mark");
  }

  @Test
  @Krav("FX_R14.19")
  void theTwoTeamsMarksDifferInShapeAsWellAsColourAndStandClearOfThePlayersRing() {
    // A flag match, zoomed out by hand until each ship is small enough to get its player's ring
    // (FX_R08.10), as at play zoom on a wide level; round it the mark of its team, a circle for
    // red and a square for blue.
    Duel flag = new Duel(flagMatch());
    flag.frames(2);
    flag.input.keyDown("K");
    flag.frames(90);
    flag.input.keyUp("K");
    List<DrawList.Shape> shapes = flag.panes().get(0).scene().shapes();
    List<DrawList.Disc> red = new ArrayList<>();
    List<DrawList.Polyline> blue = new ArrayList<>();
    List<DrawList.Disc> rings = new ArrayList<>();
    for (DrawList.Shape shape : shapes) {
      if (shape instanceof DrawList.Disc disc && !disc.filled() && disc.strength() == 0.6f) {
        rings.add(disc);
        if (disc.colour() == Palette.RED) {
          red.add(disc);
        }
        assertFalse(disc.colour() == Palette.SOLID, "the blue team's mark is not a circle");
      } else if (shape instanceof DrawList.Polyline line
          && line.closed()
          && line.size() == 4
          && line.colour() == Palette.SOLID
          && line.strength() == 0.6f) {
        blue.add(line);
      }
    }
    assertFalse(red.isEmpty(), "the red team's circle");
    assertEquals(1, blue.size(), "the blue team's square");
    DrawList.Polyline square = blue.get(0);
    float cx = 0;
    float cy = 0;
    for (int i = 0; i < 4; i++) {
      cx += square.x(i) / 4;
      cy += square.y(i) / 4;
    }
    float side = (float) Math.hypot(square.x(1) - square.x(0), square.y(1) - square.y(0));
    for (int i = 0; i < 4; i++) {
      int j = (i + 1) % 4;
      float length = (float) Math.hypot(square.x(j) - square.x(i), square.y(j) - square.y(i));
      assertEquals(side, length, 0.01f, "a square's sides are equal");
      assertEquals(
          side / Math.sqrt(2),
          Math.hypot(square.x(i) - cx, square.y(i) - cy),
          0.01f,
          "a square's corners are as far from its middle");
    }
    // Each team's mark stands clear outside the ring of the player under it, so the two read as
    // two marks and not as one thick ring: 4 px at the reference height, as docs/adr/0100 says.
    float halfSide = side / 2;
    boolean playerRingInside = false;
    for (DrawList.Disc ring : rings) {
      if (Math.hypot(ring.x() - cx, ring.y() - cy) < 3) {
        playerRingInside = true;
        assertTrue(
            halfSide - ring.radius() >= 3.99f,
            "the square at " + halfSide + " round " + ring.radius());
      }
    }
    assertTrue(playerRingInside, "the blue ship is small enough to have its player's ring");
    for (DrawList.Disc circle : red) {
      int at = rings.indexOf(circle);
      for (int k = 0; k < rings.size(); k++) {
        DrawList.Disc ring = rings.get(k);
        if (k != at && Math.hypot(ring.x() - circle.x(), ring.y() - circle.y()) < 3) {
          assertTrue(
              Math.abs(circle.radius() - ring.radius()) >= 3.99f,
              "two rings on one ship at " + circle.radius() + " and " + ring.radius());
        }
      }
    }
  }

  @Test
  @Krav("FX_R16.20")
  void aShipUnderAnotherPlayersDisplayShowsThroughItsFadedBackdrop() {
    // Player 2 stands up and to the left of player 1: in player 1's pane it lies under the display
    // in the upper left corner, as in the image review's D1 of W9 (game-mission-together.png).
    Duel duel = new Duel(space(10_000, 10_000, 90, 9_790, 10_270, 90), "modern", 2, split(true));
    duel.frames(10);
    float strength =
        (float) read("data/tuning.json", Formats::readTuning).value("backdrop.strength");
    GamePane first = duel.panes().get(0);
    DrawList.Polyline ship =
        first.scene().shapes().stream()
            .filter(
                s -> s.colour() == Palette.YELLOW && s instanceof DrawList.Polyline p && p.closed())
            .map(DrawList.Polyline.class::cast)
            .findFirst()
            .orElseThrow();
    List<DrawList.Panel> backdrops = backdrops(first);
    DrawList.Panel over =
        backdrops.stream()
            .filter(panel -> covers(panel, ship))
            .findFirst()
            .orElseThrow(
                () ->
                    new AssertionError(
                        "player 2's ship at "
                            + ship.x(0)
                            + ", "
                            + ship.y(0)
                            + " is under none of "
                            + backdrops));
    // The backdrop fades while the ship is under it, as the radar does: most of the ship's light
    // comes through it.
    assertTrue(
        1 - over.strength() >= 0.5f,
        "the ship under the display is hidden: the backdrop lays " + over.strength());
    // Where nothing is under a display, its backdrop keeps its strength and the text reads.
    for (DrawList.Panel panel : backdrops(duel.panes().get(1))) {
      assertEquals(strength, panel.strength(), "player 2's display, with nothing under it");
    }
  }

  /** The grounds of a pane's displays (docs/adr/0126). */
  private static List<DrawList.Panel> backdrops(GamePane pane) {
    return pane.display().shapes().stream()
        .flatMap(list -> list.shapes().stream())
        .filter(DrawList.Panel.class::isInstance)
        .map(DrawList.Panel.class::cast)
        .toList();
  }

  /** Tells whether a panel covers any point of an outline. */
  private static boolean covers(DrawList.Panel panel, DrawList.Polyline line) {
    for (int i = 0; i < line.size(); i++) {
      if (line.x(i) >= panel.x()
          && line.x(i) <= panel.x() + panel.width()
          && line.y(i) >= panel.y()
          && line.y(i) <= panel.y() + panel.height()) {
        return true;
      }
    }
    return false;
  }

  /**
   * Asserts that a pane's scene has a flash, sparks and smoke, and that every shape of a kind comes
   * after the last of them, so that none is drawn over it.
   */
  private static void assertDrawnAfterEffects(
      Duel duel, java.util.function.Predicate<DrawList.Shape> kind, String what) {
    List<DrawList.Shape> shapes = duel.panes().get(0).scene().shapes();
    int lastEffect = -1;
    int first = Integer.MAX_VALUE;
    int effects = 0;
    int flashes = 0;
    for (int i = 0; i < shapes.size(); i++) {
      DrawList.Shape shape = shapes.get(i);
      boolean particle =
          shape instanceof DrawList.Dot
              && List.of(Palette.YELLOW, Palette.RED, Palette.WHITE).contains(shape.colour());
      boolean flash =
          shape instanceof DrawList.Disc disc && disc.filled() && disc.colour() == Palette.WHITE;
      if (particle || flash) {
        lastEffect = i;
        effects++;
        flashes += flash ? 1 : 0;
      } else if (kind.test(shape)) {
        first = Math.min(first, i);
      }
    }
    assertTrue(effects > 100 && flashes > 0, "sparks, smoke and a flash: " + effects);
    assertTrue(first < shapes.size(), what);
    assertTrue(lastEffect < first, what + " at " + first + " is under an effect at " + lastEffect);
  }

  /** The shipped mother ship guarding 1200 e before the first of two fighters in still space. */
  private static MatchSetup motherShipMatch() {
    LevelDef level =
        MotherShipCameraTest.withMother(
            stillSpace(),
            new net.force2dev.fysix2.format.api.MotherShipDef(
                "moder", "enemy-carrier", 6200, 10_000, 180, 1, "guard", ""));
    return new MatchSetup(
        level,
        read("data/tuning.json", Formats::readTuning),
        read("data/rules/modern.json", Formats::readRules),
        List.of(
            read("data/weapons/cannon.json", Formats::readWeapon),
            read("data/weapons/bomb.json", Formats::readWeapon),
            read("data/weapons/spreader.json", Formats::readWeapon)),
        List.of(
            new Pilot(read("data/ships/fighter.json", Formats::readShip), 0, 3),
            new Pilot(read("data/ships/fighter.json", Formats::readShip), 0, 3)),
        0L,
        MatchSetup.DUEL,
        List.of(
            read("data/ships/enemy-carrier.json", Formats::readShip),
            read("data/ships/enemy-drone.json", Formats::readShip)));
  }

  /**
   * Erövra flaggan on Dubbelstjärnan, two ships: the red team's first start point moved to touch
   * the blue flag at home, so that the red ship takes it in the first step.
   */
  private static MatchSetup flagMatch() {
    String file;
    try {
      file =
          Files.readString(
              Path.of(System.getProperty("fysix.assets")).resolve("levels/dubbelstjarnan.json"));
    } catch (IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
    // The blue flag stands at (4600, 1500) with a radius of 7; a fighter's is 6.
    String moved = file.replaceFirst("\"x\": 600,", "\"x\": 4585,");
    moved = moved.replaceFirst("\"y\": 1250,", "\"y\": 1500,");
    LevelDef level =
        Formats.readLevel(
            new java.io.ByteArrayInputStream(
                moved.getBytes(java.nio.charset.StandardCharsets.UTF_8)),
            "dubbelstjarnan");
    ShipDef fighter = read("data/ships/fighter.json", Formats::readShip);
    return new MatchSetup(
        level,
        read("data/tuning.json", Formats::readTuning),
        net.force2dev.fysix2.clientcore.internal.ShippedMatches.timed(
            GameSessionTest.data(java.util.Map.of()), 300),
        List.of(
            read("data/weapons/cannon.json", Formats::readWeapon),
            read("data/weapons/bomb.json", Formats::readWeapon)),
        List.of(new Pilot(fighter, 0, 3), new Pilot(fighter, 1, 3)),
        0L,
        MatchSetup.FLAG,
        List.of(),
        null,
        "medium",
        3);
  }

  @Test
  @Krav("FX_R14.14")
  void aShipsContactThrowsSparksInProportionToHowHardItHit() {
    long[] sparks = new long[2];
    double[] speeds = {100, 400};
    for (int k = 0; k < 2; k++) {
      Duel duel = new Duel(stillSpace(), "modern", 2, split(false));
      duel.frames(2);
      var ship = duel.sim.view().ship(0);
      duel.view.update(
          duel.sim.view(),
          duel.input,
          List.of(
              new net.force2dev.fysix2.sim.api.SimEvent.Collided(
                  1,
                  net.force2dev.fysix2.sim.api.SimEvent.Mover.SHIP,
                  0,
                  net.force2dev.fysix2.sim.api.SimEvent.Surface.WALL,
                  "w",
                  ship.x(),
                  ship.y(),
                  speeds[k])),
          FRAME);
      // Sparks are born white, as the stars are (docs/adr/0100): they are counted in the store.
      sparks[k] = duel.view.particles().count();
    }
    // contact.sparksPerSpeed 0.1: ten sparks at 100 e/s, forty at 400.
    assertEquals(10, sparks[0]);
    assertEquals(40, sparks[1]);
  }

  @Test
  @Krav("FX_R14.14")
  void aHitOnTheShieldShowsTheSideItCameFromAndFades() {
    Duel duel = new Duel(stillSpace(), "modern", 2, split(false));
    duel.frames(2);
    var ship = duel.sim.view().ship(0);
    DrawList.Polyline hull = outline(duel.panes().get(0).scene(), Palette.MINT);
    float shipX = 0;
    float shipY = 0;
    for (int i = 0; i < hull.size(); i++) {
      shipX += hull.x(i) / hull.size();
      shipY += hull.y(i) / hull.size();
    }
    // Hit from below on the hull alone: no mark. Then on the shield from the left.
    // Hit from below on the hull alone: no mark. Then on the shield from the left, and from below.
    for (double[] hit : new double[][] {{0, 5, 0, -40}, {5, 0, -40, 0}, {5, 0, 0, -40}}) {
      duel.view.update(
          duel.sim.view(),
          duel.input,
          List.of(
              new net.force2dev.fysix2.sim.api.SimEvent.Damaged(
                  1,
                  0,
                  1,
                  net.force2dev.fysix2.sim.api.SimEvent.DamageCause.SHOT,
                  hit[0],
                  hit[1],
                  ship.x() + hit[2],
                  ship.y() + hit[3])),
          FRAME);
      List<DrawList.Polyline> marks = shieldMarks(duel.panes().get(0).scene());
      if (hit[0] == 0) {
        assertEquals(List.of(), marks, "a hit on the hull leaves no mark on the shield");
        continue;
      }
      assertEquals(1, marks.size());
      DrawList.Polyline arc = marks.get(0);
      float midX = arc.x(arc.size() / 2);
      float midY = arc.y(arc.size() / 2);
      // The mark's middle lies the way the hit came from; the pane's y grows upward, as the
      // world's does.
      double dx = midX - shipX;
      double dy = midY - shipY;
      double way = Math.atan2(dy, dx);
      double came = Math.atan2(hit[3], hit[2]);
      assertEquals(
          0, Math.IEEEremainder(way - came, 2 * Math.PI), 0.15, "the side it came from: " + way);
    }
    duel.frames(30);
    assertEquals(List.of(), shieldMarks(duel.panes().get(0).scene()), "faded after half a second");
  }

  /**
   * Two defenders under Riktad sköld, 300 e apart in open space, nose to nose: slot 0 points along
   * x and slot 1 back at it.
   */
  private static Duel defenders() {
    LevelDef near =
        new LevelDef(
            net.force2dev.fysix2.format.api.FormatVersion.LEVEL,
            "near",
            20_000,
            20_000,
            List.of(),
            List.of(),
            List.of(),
            List.of(
                new net.force2dev.fysix2.format.api.SpawnDef(5000, 10_000, 0),
                new net.force2dev.fysix2.format.api.SpawnDef(5300, 10_000, 180)),
            new net.force2dev.fysix2.format.api.Point(0, 0),
            false);
    ShipDef defender = read("data/ships/defender.json", Formats::readShip);
    List<WeaponDef> weapons = new ArrayList<>();
    for (String w : List.of("cannon", "bomb", "laser", "shrapnel")) {
      weapons.add(read("data/weapons/" + w + ".json", Formats::readWeapon));
    }
    return new Duel(
        new MatchSetup(
            near,
            read("data/tuning.json", Formats::readTuning),
            read("data/rules/riktad-skold.json", Formats::readRules),
            weapons,
            List.of(new Pilot(defender, 0, 3), new Pilot(defender, 1, 3)),
            0L));
  }

  /**
   * The lit arcs (the display's thick lines) round player 1's hull dial in a pane's drawn display,
   * other than the hull's own: each as its middle point less the dial's middle. The hull's arc is
   * the first lit line of player 1's panel, at the screen's top left; an arc is round the dial when
   * the circle through its first, middle and last points has the dial's middle.
   */
  private static List<float[]> partsRoundTheHull(GamePane pane) {
    List<DrawList.Polyline> lit = new ArrayList<>();
    for (DrawList list : pane.display().shapes()) {
      if (list.lineWidth() > 2) {
        for (DrawList.Shape shape : list.shapes()) {
          if (shape instanceof DrawList.Polyline line && line.x(0) < 600 && line.y(0) > 450) {
            lit.add(line);
          }
        }
      }
    }
    assertFalse(lit.isEmpty(), "no dials in " + pane.display().shapes().size() + " lists");
    double[] middle = circleMiddle(lit.get(0));
    List<float[]> parts = new ArrayList<>();
    for (DrawList.Polyline arc : lit.subList(1, lit.size())) {
      double[] round = circleMiddle(arc);
      if (Math.hypot(round[0] - middle[0], round[1] - middle[1]) < 1) {
        parts.add(
            new float[] {
              (float) (arc.x(arc.size() / 2) - middle[0]),
              (float) (arc.y(arc.size() / 2) - middle[1])
            });
      }
    }
    return parts;
  }

  /** The middle of the circle through a line's first, middle and last points. */
  private static double[] circleMiddle(DrawList.Polyline line) {
    double ax = line.x(0);
    double ay = line.y(0);
    double bx = line.x(line.size() / 2);
    double by = line.y(line.size() / 2);
    double cx = line.x(line.size() - 1);
    double cy = line.y(line.size() - 1);
    double d = 2 * (ax * (by - cy) + bx * (cy - ay) + cx * (ay - by));
    if (Math.abs(d) < 1e-6) {
      return new double[] {Double.NaN, Double.NaN};
    }
    double a2 = ax * ax + ay * ay;
    double b2 = bx * bx + by * by;
    double c2 = cx * cx + cy * cy;
    return new double[] {
      (a2 * (by - cy) + b2 * (cy - ay) + c2 * (ay - by)) / d,
      (a2 * (cx - bx) + b2 * (ax - cx) + c2 * (bx - ax)) / d
    };
  }

  /** The parts of a shield in directions drawn in a colour: open arcs of seven points. */
  private static List<DrawList.Polyline> shieldParts(DrawList scene, Palette colour) {
    List<DrawList.Polyline> found = new ArrayList<>();
    for (DrawList.Shape shape : scene.shapes()) {
      if (shape instanceof DrawList.Polyline line
          && !line.closed()
          && line.size() == 7
          && line.colour() == colour) {
        found.add(line);
      }
    }
    return found;
  }

  @Test
  @Krav("FX_R06.11")
  void aShieldInDirectionsIsShownInFourPartsAndAPartKnockedOutIsNot() {
    ShipDef defender = read("data/ships/defender.json", Formats::readShip);
    String part = String.format(Locale.ROOT, "%.0f", defender.shield());
    Duel duel = defenders();
    duel.frames(2);
    List<String> hud = duel.panes().get(0).hud().get(0).lines();
    assertTrue(
        hud.contains(
            String.format(
                Locale.ROOT,
                "Skrov %.0f   Sköld F %s V %s B %s H %s",
                defender.hull(),
                part,
                part,
                part,
                part)),
        hud.toString());
    DrawList scene = duel.panes().get(0).scene();
    assertEquals(4, shieldParts(scene, Palette.MINT).size(), "four parts, all with shield");
    // The requirements auditor's round 4, N6: the drawn display shows the parts as four arcs
    // round the hull's dial (docs/adr/0126), from the real ship, not as one ring.
    assertEquals(4, partsRoundTheHull(duel.panes().get(0)).size(), "four arcs on the dial");
    // Slot 1 lasers slot 0's front, a shot each second, until the front is out.
    for (int shot = 0; shot < 6 && duel.sim.view().status(0).sectors().get(0) > 0; shot++) {
      duel.controls.set(1, new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN));
      duel.frames(1);
      duel.controls.set(1, PlayerInput.NONE);
      duel.frames(119);
    }
    assertEquals(0, duel.sim.view().status(0).sectors().get(0), 1e-9, "the front is out");
    hud = duel.panes().get(0).hud().get(0).lines();
    String open = "Sköld F 0 V " + part + " B " + part + " H " + part;
    assertTrue(hud.stream().anyMatch(line -> line.contains(open)), hud.toString());
    scene = duel.panes().get(0).scene();
    List<DrawList.Polyline> parts = shieldParts(scene, Palette.MINT);
    assertEquals(3, parts.size(), "the front part is not drawn");
    List<float[]> arcs = partsRoundTheHull(duel.panes().get(0));
    assertEquals(3, arcs.size(), "three arcs on the dial, the front's gone");
    // Each arc's middle, from the dial's middle: the front is up, the left left, the right right.
    assertTrue(arcs.stream().noneMatch(a -> a[1] > 5), "no arc above the dial's middle");
    assertTrue(arcs.stream().anyMatch(a -> a[0] < -5), "the left");
    assertTrue(arcs.stream().anyMatch(a -> a[0] > 5), "the right");
    assertTrue(arcs.stream().anyMatch(a -> a[1] < -5), "the back");
    float shipX = middle(outline(scene, Palette.MINT))[0];
    // The front part's middle would lie a shield's radius, at least 9 pixels, ahead of the ship;
    // the side parts' lie beside it, the back part's behind.
    for (DrawList.Polyline arc : parts) {
      assertTrue(
          arc.x(arc.size() / 2) < shipX + 5,
          "no part ahead of the nose: " + arc.x(3) + " " + shipX);
    }
  }

  @Test
  @Krav("FX_R06.11")
  void theLeftPartIsDrawnAndToldOnTheShipsLeftAndTurnsWithIt() {
    ShipDef defender = read("data/ships/defender.json", Formats::readShip);
    Duel duel = defenders();
    // Slot 0 turns its nose down the screen, so that its left faces slot 1, on its right.
    duel.controls.set(0, new PlayerInput(0f, 0f, 0, (float) (-Math.PI / 2)));
    duel.frames(90);
    duel.controls.set(0, PlayerInput.NONE);
    assertEquals(-Math.PI / 2, duel.sim.view().ship(0).heading(), 0.05, "turned");
    duel.controls.set(1, new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN));
    duel.frames(1);
    duel.controls.set(1, PlayerInput.NONE);
    duel.frames(1);
    List<Double> sectors = duel.sim.view().status(0).sectors();
    assertTrue(sectors.get(1) < defender.shield(), "the left took it: " + sectors);
    String part = String.format(Locale.ROOT, "%.0f", defender.shield());
    String told =
        "Sköld F "
            + part
            + " V "
            + String.format(Locale.ROOT, "%.0f", sectors.get(1))
            + " B "
            + part
            + " H "
            + part;
    List<String> hud = duel.panes().get(0).hud().get(0).lines();
    assertTrue(hud.stream().anyMatch(line -> line.contains(told)), told + " in " + hud);
    DrawList scene = duel.panes().get(0).scene();
    float[] ship = middle(outline(scene, Palette.MINT));
    DrawList.Polyline faintest = null;
    for (DrawList.Polyline arc : shieldParts(scene, Palette.MINT)) {
      if (faintest == null || arc.strength() < faintest.strength()) {
        faintest = arc;
      }
    }
    // Slot 1 lies to the right on the screen: the worn part is drawn on that side of the ship.
    assertTrue(
        faintest.x(faintest.size() / 2) > ship[0] + 5,
        "the worn part toward the shooter: " + faintest.x(3) + " " + ship[0]);
    assertEquals(
        ship[1], faintest.y(faintest.size() / 2), 5, "level with the ship, beside it, not ahead");
    // Turned back to point along x, the worn left lies above the ship: the screen's y is up.
    duel.controls.set(0, new PlayerInput(0f, 0f, 0, 0f));
    duel.frames(90);
    assertEquals(0, duel.sim.view().ship(0).heading(), 0.05, "turned back");
    scene = duel.panes().get(0).scene();
    ship = middle(outline(scene, Palette.MINT));
    faintest = null;
    for (DrawList.Polyline arc : shieldParts(scene, Palette.MINT)) {
      if (faintest == null || arc.strength() < faintest.strength()) {
        faintest = arc;
      }
    }
    assertTrue(
        faintest.y(faintest.size() / 2) > ship[1] + 5,
        "the worn left above the ship: " + faintest.y(3) + " " + ship[1]);
    assertEquals(ship[0], faintest.x(faintest.size() / 2), 5, "over the ship, not ahead");
  }

  /** The middle of an outline's points. */
  private static float[] middle(DrawList.Polyline line) {
    float x = 0;
    float y = 0;
    for (int i = 0; i < line.size(); i++) {
      x += line.x(i) / line.size();
      y += line.y(i) / line.size();
    }
    return new float[] {x, y};
  }

  /** The open seven-point arcs in the shields' colour. */
  private static List<DrawList.Polyline> shieldMarks(DrawList scene) {
    List<DrawList.Polyline> found = new ArrayList<>();
    for (DrawList.Shape shape : scene.shapes()) {
      if (shape instanceof DrawList.Polyline line
          && !line.closed()
          && line.size() == 7
          && line.colour() == Palette.WHITE) {
        found.add(line);
      }
    }
    return found;
  }

  @Test
  @Krav("FX_R08.14")
  void theRadarFadesWhileAShipIsUnderIt() {
    // The first ship stands on the floor of a wide field: its pane stops at the field's bottom
    // edge, so the ship sits low in the middle of the pane, under the radar.
    LevelDef floor =
        new LevelDef(
            net.force2dev.fysix2.format.api.FormatVersion.LEVEL,
            "golv",
            8000,
            8000,
            List.of(),
            List.of(),
            List.of(),
            List.of(
                new net.force2dev.fysix2.format.api.SpawnDef(4000, 40, 90),
                new net.force2dev.fysix2.format.api.SpawnDef(1000, 7000, 0)),
            new net.force2dev.fysix2.format.api.Point(0, 0),
            false);
    Duel duel = new Duel(floor, "modern", 2, split(true));
    duel.frames(5);
    GamePane low = duel.panes().get(0);
    GamePane high = duel.panes().get(1);
    assertEquals(0.8f * 0.25f, radarPlate(low).strength(), 1e-6, "faded over the ship");
    assertEquals(0.8f, radarPlate(high).strength(), 1e-6, "not over the other");
  }

  /** The radar's dark plate: the largest filled disc of the ground's colour in the overlay. */
  private static DrawList.Disc radarPlate(GamePane pane) {
    DrawList.Disc plate = null;
    for (DrawList.Shape shape : pane.overlay().shapes()) {
      if (shape instanceof DrawList.Disc disc
          && disc.filled()
          && disc.colour() == Palette.BACKGROUND
          && (plate == null || disc.radius() > plate.radius())) {
        plate = disc;
      }
    }
    return plate;
  }

  /** A small empty level with the world settings given. */
  private static LevelDef small(String edge, double minView, double maxView) {
    return new LevelDef(
        net.force2dev.fysix2.format.api.FormatVersion.LEVEL,
        "liten",
        2000,
        2000,
        List.of(
            new net.force2dev.fysix2.format.api.WallDef(
                "kloss",
                List.of(
                    new net.force2dev.fysix2.format.api.Point(1000, 1100),
                    new net.force2dev.fysix2.format.api.Point(1100, 1100),
                    new net.force2dev.fysix2.format.api.Point(1100, 1200),
                    new net.force2dev.fysix2.format.api.Point(1000, 1200)))),
        List.of(),
        List.of(),
        List.of(
            new net.force2dev.fysix2.format.api.SpawnDef(1050, 1090, 0),
            new net.force2dev.fysix2.format.api.SpawnDef(300, 300, 180)),
        new net.force2dev.fysix2.format.api.Point(0, 0),
        false,
        "",
        "",
        edge,
        0,
        LevelDef.FUEL_UNLIMITED,
        List.of("duel"),
        "none",
        minView,
        maxView,
        List.of(),
        List.of(),
        List.of(),
        List.of());
  }

  @Test
  @Krav("FX_R08.07")
  void theCameraComesNoCloserAndGoesNoFartherThanTheLevelSays() {
    // The first ship stands right under a block: the camera closes in as far as it may.
    // Close under the block the camera shows its closest view, with its margin: twice the
    // level's closest view gives twice the picture.
    Duel close = new Duel(small(LevelDef.EDGE_WALL, 200, 1500), "modern", 2, split(true));
    Duel near = new Duel(small(LevelDef.EDGE_WALL, 400, 1500), "modern", 2, split(true));
    close.frames(600);
    near.frames(600);
    assertEquals(2.0, near.view.half(0) / close.view.half(0), 1e-6, "the level's closest view");
    // Held, the full-zoom key shows the level's farthest view.
    near.input.keyDown("M");
    near.frames(1);
    assertEquals(1500.0, near.view.half(0) / near.view.factor(0), 1e-9, "the level's farthest");
  }

  @Test
  @Krav("FX_R08.07")
  void aBodyTooLargeForTheFarthestViewIsShownWholeByTheRadar() {
    // A planet of radius 3,000 in a field of 20,000, a ship on either side of it, and a farthest
    // view of 800: the camera cannot show the planet, nor both ships.
    LevelDef level =
        new LevelDef(
            net.force2dev.fysix2.format.api.FormatVersion.LEVEL,
            "jätten",
            20_000,
            20_000,
            List.of(),
            List.of(
                new net.force2dev.fysix2.format.api.BodyDef(
                    "jätte", 10_000, 10_000, 3_000, 0, 2, 6_000, null, 0)),
            List.of(),
            List.of(
                new net.force2dev.fysix2.format.api.SpawnDef(10_000, 13_200, 0),
                new net.force2dev.fysix2.format.api.SpawnDef(10_000, 6_800, 180)),
            new net.force2dev.fysix2.format.api.Point(0, 0),
            false,
            "",
            "",
            LevelDef.EDGE_WALL,
            0,
            LevelDef.FUEL_UNLIMITED,
            List.of("duel"),
            "none",
            160,
            800,
            List.of(),
            List.of(),
            List.of(),
            List.of());
    Duel duel = new Duel(level, "modern", 2, split(false));
    duel.frames(120);
    // The shared camera goes no farther than the level's farthest view, with its margin.
    duel.input.keyDown("M");
    duel.frames(1);
    double farthest = duel.view.half(0);
    duel.input.keyUp("M");
    duel.frames(120);
    assertTrue(duel.view.half(0) <= farthest + 1e-9, duel.view.half(0) + " > " + farthest);
    assertTrue(farthest < 3_000, "the planet does not fit: " + farthest);
    // The radar shows the whole field, and the planet whole within it.
    List<DrawList.Shape> radar = duel.panes().get(0).overlay().shapes();
    DrawList.Disc planet =
        radar.stream()
            .filter(s -> s.colour() == Palette.SOLID && s instanceof DrawList.Disc d && d.filled())
            .map(DrawList.Disc.class::cast)
            .findFirst()
            .orElseThrow();
    DrawList.Polyline field =
        radar.stream()
            .filter(
                s ->
                    s.colour() == Palette.WHITE
                        && s instanceof DrawList.Polyline line
                        && line.closed()
                        && line.size() == 4)
            .map(DrawList.Polyline.class::cast)
            .findFirst()
            .orElseThrow();
    double fieldWidth = 0;
    for (int i = 1; i < 4; i++) {
      fieldWidth = Math.max(fieldWidth, Math.abs(field.x(i) - field.x(0)));
    }
    assertEquals(3_000.0 / 20_000, planet.radius() / fieldWidth, 1e-3, "the planet to scale");
    assertTrue(planet.filled());
  }

  @Test
  @Krav({"FX_R07.03.08", "FX_R07.08", "FX_R07.03.09", "FX_R07.03.03"})
  void padsZonesAndGravityPointsAreDrawnSoThatTheirUseCanBeSeen() {
    var f =
        new Object() {
          net.force2dev.fysix2.format.api.Point p(double x, double y) {
            return new net.force2dev.fysix2.format.api.Point(x, y);
          }

          List<net.force2dev.fysix2.format.api.Point> square(double x0, double y0, double side) {
            return List.of(p(x0, y0), p(x0 + side, y0), p(x0 + side, y0 + side), p(x0, y0 + side));
          }
        };
    LevelDef level =
        new LevelDef(
            net.force2dev.fysix2.format.api.FormatVersion.LEVEL,
            "märken",
            4_000,
            4_000,
            List.of(),
            List.of(),
            List.of(),
            List.of(
                new net.force2dev.fysix2.format.api.SpawnDef(1_000, 1_000, 0),
                new net.force2dev.fysix2.format.api.SpawnDef(1_400, 1_000, 180)),
            f.p(0, 0),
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
            List.of(
                new net.force2dev.fysix2.format.api.GravityPointDef(
                    "drar", 1_100, 1_150, 10, 50, 200),
                new net.force2dev.fysix2.format.api.GravityPointDef(
                    "stöter", 1_300, 950, 10, -50, 200)),
            List.of(
                new net.force2dev.fysix2.format.api.PadDef(
                    "egen", 1_200, 900, 100, 0, List.of("fuel", "repair", "checkpoint")),
                new net.force2dev.fysix2.format.api.PadDef(
                    "allas", 1_200, 1_100, 100, -1, List.of("equipment"))),
            List.of(
                new net.force2dev.fysix2.format.api.ZoneDef(
                    "het", f.square(900, 1_100, 100), f.p(0, 0), 1, f.p(50, 0), 5, false),
                new net.force2dev.fysix2.format.api.ZoneDef(
                    "lugn", f.square(1_300, 1_100, 100), f.p(0, 0), 0, f.p(0, 0), 0, true)),
            List.of());
    Duel duel = new Duel(level, "modern", 2, split(false));
    duel.frames(1);
    List<DrawList.Shape> scene = duel.panes().get(0).scene().shapes();
    // Each pad's top: player 1's colour for the pad of team 0, white for the pad open to all.
    List<DrawList.Polyline> tops =
        scene.stream()
            .filter(s -> s instanceof DrawList.Polyline l && !l.closed() && l.size() == 2)
            .map(DrawList.Polyline.class::cast)
            .filter(l -> l.y(0) == l.y(1))
            .toList();
    DrawList.Polyline own =
        tops.stream().filter(l -> l.colour() == Palette.MINT).findFirst().orElseThrow();
    DrawList.Polyline open =
        tops.stream().filter(l -> l.colour() == Palette.WHITE).findFirst().orElseThrow();
    assertTrue(own.y(0) < open.y(0), "the own pad lies lower on the screen, whose y is up");
    // The marks lie under the ships: drawn before the first ship's outline.
    int firstShip = -1;
    for (int i = 0; i < scene.size() && firstShip < 0; i++) {
      if (scene.get(i) instanceof DrawList.Polyline l
          && l.closed()
          && l.colour() == Palette.MINT
          && l.strength() > 0.5f) {
        firstShip = i;
      }
    }
    assertTrue(firstShip > 0, "a ship is drawn");
    assertTrue(scene.indexOf(own) < firstShip, "the pad under the ship");
    for (DrawList.Shape shape : scene) {
      if (shape instanceof DrawList.Polyline l
          && l.closed()
          && l.size() == 4
          && (l.colour() == Palette.RED || l.colour() == Palette.WHITE)) {
        assertTrue(scene.indexOf(shape) < firstShip, "the zone under the ship");
      }
    }
    // A mark above a pad per service: fuel yellow, repair green, a flag; equipment white.
    for (Palette colour : List.of(Palette.YELLOW, Palette.MINT)) {
      assertTrue(
          scene.stream()
              .anyMatch(
                  s ->
                      s instanceof DrawList.Dot d
                          && d.colour() == colour
                          && above(d.x(), d.y(), own)),
          colour + " above the own pad");
    }
    assertTrue(
        scene.stream()
            .anyMatch(
                s ->
                    s instanceof DrawList.Polyline l
                        && l.size() == 4
                        && !l.closed()
                        && l.colour() == Palette.MINT
                        && above(l.x(2), l.y(2), own)),
        "a flag on the own pad");
    assertTrue(
        scene.stream()
            .anyMatch(
                s ->
                    s instanceof DrawList.Dot d
                        && d.colour() == Palette.WHITE
                        && above(d.x(), d.y(), open)),
        "equipment on the open pad");
    // A zone that hurts in red, with its current; a zone without fire in white, with a cross.
    List<DrawList.Polyline> zones =
        scene.stream()
            .filter(s -> s instanceof DrawList.Polyline l && l.closed() && l.size() == 4)
            .map(DrawList.Polyline.class::cast)
            .filter(l -> l.strength() < 0.5f)
            .toList();
    assertEquals(
        List.of(Palette.RED, Palette.WHITE), zones.stream().map(DrawList.Shape::colour).toList());
    assertTrue(
        scene.stream()
            .anyMatch(
                s ->
                    s instanceof DrawList.Polyline l
                        && l.colour() == Palette.WHITE
                        && l.size() == 5
                        && l.x(1) > l.x(0)
                        && l.y(1) == l.y(0)),
        "the current flows to the right");
    // The gravity points: sand where one pulls, red where one pushes, each with its reach faintly.
    for (Palette colour : List.of(Palette.SOLID, Palette.RED)) {
      assertEquals(
          2,
          scene.stream()
              .filter(s -> s instanceof DrawList.Disc d && !d.filled() && d.colour() == colour)
              .count(),
          colour + ": core and reach");
    }
  }

  @Test
  @Krav("FX_R07.06")
  void aSharpWallIsRedAndASpringyWallIsDottedAlongItsEdges() {
    var f =
        new Object() {
          net.force2dev.fysix2.format.api.WallDef wall(
              String id, double x, double bounce, double damage) {
            return new net.force2dev.fysix2.format.api.WallDef(
                id,
                List.of(
                    new net.force2dev.fysix2.format.api.Point(x, 800),
                    new net.force2dev.fysix2.format.api.Point(x + 100, 800),
                    new net.force2dev.fysix2.format.api.Point(x + 100, 900),
                    new net.force2dev.fysix2.format.api.Point(x, 900)),
                new net.force2dev.fysix2.format.api.WallDef.Material(bounce, 1, damage));
          }
        };
    LevelDef level =
        new LevelDef(
            net.force2dev.fysix2.format.api.FormatVersion.LEVEL,
            "material",
            4_000,
            4_000,
            List.of(
                f.wall("sten", 900, 1, 1),
                f.wall("taggar", 1_150, 1, 2.5),
                f.wall("gummi", 1_400, 2, 0.2)),
            List.of(),
            List.of(),
            List.of(
                new net.force2dev.fysix2.format.api.SpawnDef(1_000, 1_000, 0),
                new net.force2dev.fysix2.format.api.SpawnDef(1_400, 1_000, 180)),
            new net.force2dev.fysix2.format.api.Point(0, 0),
            false);
    Duel duel = new Duel(level, "modern", 2, split(false));
    duel.frames(1);
    List<DrawList.Shape> scene = duel.panes().get(0).scene().shapes();
    List<DrawList.Polyline> walls =
        scene.stream()
            .filter(s -> s instanceof DrawList.Polyline l && l.closed() && l.size() == 4)
            .map(DrawList.Polyline.class::cast)
            .filter(l -> l.colour() == Palette.SOLID || l.colour() == Palette.RED)
            // The three squares; the walls round the field are long strips.
            .filter(l -> Math.abs(Math.abs(l.x(2) - l.x(0)) - Math.abs(l.y(2) - l.y(0))) < 1)
            .sorted(java.util.Comparator.comparingDouble(l -> l.x(0)))
            .toList();
    assertEquals(
        List.of(Palette.SOLID, Palette.RED, Palette.SOLID),
        walls.stream().map(DrawList.Shape::colour).toList(),
        "rock, spikes, rubber from left to right");
    for (int w = 0; w < 3; w++) {
      DrawList.Polyline wall = walls.get(w);
      float left = Math.min(wall.x(0), wall.x(2)) - 1;
      float right = Math.max(wall.x(0), wall.x(2)) + 1;
      float low = Math.min(wall.y(0), wall.y(2)) - 1;
      float high = Math.max(wall.y(0), wall.y(2)) + 1;
      long dots =
          scene.stream()
              .filter(
                  s ->
                      s instanceof DrawList.Dot d
                          && d.colour() == Palette.SOLID
                          && d.x() >= left
                          && d.x() <= right
                          && d.y() >= low
                          && d.y() <= high)
              .count();
      assertEquals(w == 2, dots >= 8, "dots along wall " + w + ": " + dots);
    }
  }

  /** Tells whether a point lies just above a pad's top line, within its width; y is up. */
  private static boolean above(float x, float y, DrawList.Polyline top) {
    return x >= Math.min(top.x(0), top.x(1))
        && x <= Math.max(top.x(0), top.x(1))
        && y > top.y(0)
        && y < top.y(0) + 40;
  }

  @Test
  @Krav({"FX_R08.14", "FX_R07.05"})
  void whereTheEdgeWrapsTheArrowPointsTheShortWayAcrossIt() {
    // Player 2 is 3,400 e above player 1, or 600 e below across the bottom edge.
    for (String edge : List.of(LevelDef.EDGE_WRAP, LevelDef.EDGE_WALL)) {
      LevelDef level =
          new LevelDef(
              net.force2dev.fysix2.format.api.FormatVersion.LEVEL,
              "brunn",
              4_000,
              4_000,
              List.of(),
              List.of(),
              List.of(),
              List.of(
                  new net.force2dev.fysix2.format.api.SpawnDef(2_000, 300, 90),
                  new net.force2dev.fysix2.format.api.SpawnDef(2_000, 3_700, 90)),
              new net.force2dev.fysix2.format.api.Point(0, 0),
              false,
              "",
              "",
              edge,
              0,
              LevelDef.FUEL_UNLIMITED,
              List.of("duel"),
              "none",
              160,
              2_400,
              List.of(),
              List.of(),
              List.of(),
              List.of());
      Duel duel = new Duel(level, "modern", 2, split(true));
      duel.frames(1);
      GamePane pane = duel.panes().get(0);
      DrawList.Polyline arrow =
          pane.overlay().shapes().stream()
              .filter(
                  s ->
                      s.colour() == Palette.YELLOW
                          && s instanceof DrawList.Polyline l
                          && l.closed()
                          && l.size() == 3)
              .map(DrawList.Polyline.class::cast)
              .findFirst()
              .orElseThrow();
      boolean below = arrow.y(0) < pane.height() / 2.0;
      assertEquals(LevelDef.EDGE_WRAP.equals(edge), below, edge + ": the arrow at " + arrow.y(0));
    }
  }

  @Test
  @Krav("FX_R07.05")
  void beyondASoftEdgeThePlayerIsToldToTurnBack() {
    Duel duel = new Duel(small(LevelDef.EDGE_SOFT, 160, 2400), "modern", 2, split(true));
    duel.frames(1);
    assertFalse(
        String.join(" ", duel.panes().get(1).hud().get(0).lines()).contains("Utanför"),
        "inside: no warning");
    // The second ship flies out to the left at full gas.
    duel.controls.set(1, new PlayerInput(0f, 1f, 0, Float.NaN));
    for (int f = 0; f < 120 && duel.sim.view().ship(1).x() >= 0; f++) {
      duel.frames(1);
    }
    assertTrue(duel.sim.view().ship(1).x() < 0, "out of the field");
    assertTrue(
        duel.panes().get(1).hud().get(0).lines().contains("Utanför banan – vänd tillbaka"),
        String.join(" | ", duel.panes().get(1).hud().get(0).lines()));
  }

  /** Nine waves set off one step after another, each 100 e further right, in a duel. */
  private static Duel nineWaves(SettingsDef settings) {
    Duel duel = new Duel(stillSpace(), "modern", 2, settings);
    duel.frames(2);
    for (int k = 0; k < 9; k++) {
      duel.sim.step(
          new TickInput(
              duel.sim.tick(),
              duel.controls,
              List.of(
                  new net.force2dev.fysix2.sim.api.Command.Explode(
                      9000 + k * 100, 10_000, 100, 3000))),
          e -> {});
    }
    duel.frames(1);
    return duel;
  }

  @Test
  @Krav({"FX_R14.01", "FX_R14.03", "FX_R14.04"})
  void theRingsThatBendThePictureAreTheSimulationsWavesAtMostEightNewestFirst() {
    Duel duel = nineWaves(split(false));
    assertEquals(9, duel.sim.view().waveCount());
    List<net.force2dev.fysix2.clientcore.api.Ring> rings = duel.panes().get(0).rings();
    assertEquals(8, rings.size(), "as many as the image chain can show");
    for (int i = 1; i < rings.size(); i++) {
      assertTrue(rings.get(i - 1).centerX() > rings.get(i).centerX(), "newest, rightmost, first");
      assertTrue(rings.get(i - 1).radius() < rings.get(i).radius(), "older, larger");
    }
  }

  @Test
  @Krav({"FX_R14.16", "FX_R14.03"})
  void withTheEffectsAtNothingNoRingBendsThePicture() {
    SettingsDef s = split(false);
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
            0,
            s.predictedPath(),
            s.autoZoom(),
            s.zoom(),
            s.splitScreen(),
            s.language(),
            s.textScale());
    assertEquals(List.of(), nineWaves(none).panes().get(0).rings());
  }
}
