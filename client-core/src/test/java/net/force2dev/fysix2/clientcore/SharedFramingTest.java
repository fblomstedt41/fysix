package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.ai.api.Rival;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.InputMapper;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;
import net.force2dev.fysix2.clientcore.internal.CameraState;
import net.force2dev.fysix2.clientcore.internal.GameData;
import net.force2dev.fysix2.clientcore.internal.GameView;
import net.force2dev.fysix2.clientcore.internal.ShippedMatches;
import net.force2dev.fysix2.format.api.BaseDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.sim.api.FlagStatus;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.sim.api.ZoneStatus;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * What the shared camera frames lies clear of the interface (docs/adr/0089, the W8 image review's
 * D1): where the camera comes to rest, the ships of the seats, and in a team mode its flags, ball,
 * crystals, bases and zones, are never under a player's display, and under the radar only while the
 * radar fades over them, in the window the game opens with and in the smallest the interface is
 * laid out for. Matches flown by bots, every slot of them, with the first two seats' views.
 */
class SharedFramingTest {

  private static final int[][] WINDOWS = {
    {ScreenLayout.REFERENCE_WIDTH, ScreenLayout.REFERENCE_HEIGHT},
    {ScreenLayout.SMALLEST_WIDTH, ScreenLayout.SMALLEST_HEIGHT}
  };

  private static final double FRAME = 1.0 / 60;

  /** How long each match is played, and how often the picture is looked at, in frames. */
  private static final int FRAMES = 60 * 16;

  private static final int LOOK = 60 * 2;

  /** Frames enough for the shared view to come to rest on a world that stands still. */
  private static final int REST = 60 * 4;

  /** How often the panes are laid out while the view comes to rest, in frames. */
  private static final int LAID_OUT = 20;

  /** How strong the radar's backdrop is drawn while nothing is under it. */
  private static final float RADAR_BACKDROP = 0.8f;

  /** The radius of the ring a small ship is drawn in, in reference pixels (FX_R08.10). */
  private static final double SHIP_RING = 10;

  /** The fewest pixels a team mode's object is drawn across, at the reference height. */
  private static final double SMALLEST_OBJECT = 4;

  @Test
  @Krav("FX_R08.12")
  void whatTheSharedCameraFramesIsNeverUnderADisplayNorUnderTheRadarUnlessItFades() {
    GameData data = GameSessionTest.data(Map.of());
    List<String> faults = new ArrayList<>();
    // Each team mode on the level the gate's images show it on.
    for (String[] match :
        new String[][] {
          {"fyrklovern", MatchSetup.BATTLE},
          {"dubbelstjarnan", MatchSetup.FLAG},
          {"mankarusellen", MatchSetup.COLLECT},
          {"brunnarna", MatchSetup.BALL},
          {"vagskalen", MatchSetup.HOLD}
        }) {
      LevelDef level = ShippedMatches.shippedLevel(data, "levels/" + match[0] + ".json");
      play(data, level, match[1], 4, faults);
    }
    // A duel of two people in the cave, and of four on the bastions, in one view each.
    play(
        data, ShippedMatches.shippedLevel(data, "levels/grottan.json"), MatchSetup.DUEL, 2, faults);
    play(
        data,
        ShippedMatches.shippedLevel(data, "levels/bastionerna.json"),
        MatchSetup.DUEL,
        4,
        faults);
    assertEquals(List.of(), faults);
  }

  @Test
  @Tag("slow")
  @Krav("FX_R08.12")
  void onEveryShippedTeamLevelWhatTheSharedCameraFramesIsClearOfTheInterface() {
    GameData data = GameSessionTest.data(Map.of());
    List<String> faults = new ArrayList<>();
    for (String path : GameData.LEVELS) {
      LevelDef level = ShippedMatches.shippedLevel(data, path);
      for (String mode : level.modes()) {
        if (LevelDef.TEAM_MODES.contains(mode)) {
          play(data, level, mode, 4, faults);
        }
      }
    }
    assertEquals(List.of(), faults);
  }

  /**
   * Plays a match flown by bots, the first two slots as people's seats in a team mode and every
   * slot in a duel, and looks at the shared view every two seconds, once it has come to rest.
   */
  private static void play(
      GameData data, LevelDef level, String mode, int ships, List<String> faults) {
    boolean team = LevelDef.TEAM_MODES.contains(mode);
    RuleSet rules = ShippedMatches.timed(data, 300);
    List<Pilot> pilots = new ArrayList<>();
    List<Rival> bots = new ArrayList<>();
    for (int slot = 0; slot < ships; slot++) {
      pilots.add(new Pilot(ShippedMatches.fighter(data), team ? slot % 2 : slot, 3));
      bots.add(ShippedMatches.bot(data, slot));
    }
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                ShippedMatches.tuning(data),
                rules,
                ShippedMatches.weapons(data),
                pilots,
                0L,
                mode,
                ShippedMatches.enemyShips(data),
                null,
                "medium",
                team ? 3 : 0));
    int seats = team ? 2 : ships;
    // Without effects, which do not move the camera: the test runs faster.
    SettingsDef shipped = InputMapperTest.shipped();
    SettingsDef settings =
        new SettingsDef(
            shipped.formatVersion(),
            shipped.players(),
            shipped.volumeAll(),
            shipped.volumeEffects(),
            shipped.volumeMusic(),
            shipped.volumeInterface(),
            shipped.fullscreen(),
            shipped.vsync(),
            0,
            0,
            0,
            0,
            shipped.predictedPath(),
            shipped.autoZoom(),
            shipped.zoom(),
            false,
            shipped.language(),
            shipped.textScale(),
            shipped.colourVision(),
            shipped.fewerFlashes());
    InputMapper input = new InputMapper(settings);
    List<GameView> views = new ArrayList<>();
    for (int w = 0; w < WINDOWS.length; w++) {
      views.add(
          new GameView(
              level,
              ShippedMatches.tuning(data),
              ShippedMatches.fighter(data),
              ShippedMatches.weapons(data),
              rules,
              settings,
              java.util.stream.IntStream.range(0, seats).boxed().toList(),
              java.util.Collections.nCopies(seats, false),
              ClientFixtures.texts("sv")));
    }
    for (int frame = 1; frame <= FRAMES; frame++) {
      List<SimEvent> events = new ArrayList<>();
      for (int step = 0; step < 2; step++) {
        List<PlayerInput> controls = new ArrayList<>();
        for (int slot = 0; slot < sim.view().shipCount(); slot++) {
          controls.add(
              slot < bots.size() ? bots.get(slot).decide(sim.view(), slot) : PlayerInput.NONE);
        }
        List<SimEvent> stepped = new ArrayList<>();
        sim.step(new TickInput(sim.tick(), controls, List.of()), stepped::add);
        for (SimEvent event : stepped) {
          for (Rival bot : bots) {
            bot.accept(event);
          }
        }
        events.addAll(stepped);
      }
      for (int w = 0; w < WINDOWS.length; w++) {
        GameView view = views.get(w);
        view.update(sim.view(), input, events, FRAME);
        view.panes(sim.view(), 0, WINDOWS[w][0], WINDOWS[w][1]);
        if (frame % LOOK == 0 && !view.split()) {
          // The world stands still while the view comes to rest; the interface it frames round
          // changes only with the world, so it is laid out now and then.
          for (int f = 1; f <= REST; f++) {
            view.update(sim.view(), input, List.of(), FRAME);
            if (f % LAID_OUT == 0) {
              view.panes(sim.view(), 0, WINDOWS[w][0], WINDOWS[w][1]);
            }
          }
          String where =
              level.name()
                  + " "
                  + mode
                  + " at "
                  + frame / 60
                  + " s in "
                  + WINDOWS[w][0]
                  + " by "
                  + WINDOWS[w][1];
          look(sim.view(), view, seats, WINDOWS[w][0], WINDOWS[w][1], where, faults);
        }
      }
    }
  }

  /** Notes each thing the shared camera frames that lies under a display or the radar. */
  private static void look(
      WorldView world,
      GameView view,
      int seats,
      int width,
      int height,
      String where,
      List<String> faults) {
    GamePane pane = view.panes(world, 0, width, height).get(0);
    CameraState camera = view.sharedCamera(world, 0, width, height);
    List<float[]> covered = covered(pane);
    double scale = height / (double) ScreenLayout.REFERENCE_HEIGHT;
    for (int slot = 0; slot < seats; slot++) {
      if (!world.status(slot).destroyed()) {
        ShipState ship = world.ship(slot);
        check(
            camera,
            ship.x(),
            ship.y(),
            SHIP_RING * scale,
            width,
            height,
            covered,
            where + ": the ship of seat " + slot,
            faults);
      }
    }
    if (!world.teams().on()) {
      return;
    }
    for (int i = 0; i < world.freeBodyCount(); i++) {
      FreeBodyState object = world.freeBody(i);
      if (object.kind() == FreeBodyState.Kind.FLAG
          || object.kind() == FreeBodyState.Kind.BALL
          || object.kind() == FreeBodyState.Kind.CRYSTAL) {
        check(
            camera,
            object.x(),
            object.y(),
            Math.max(SMALLEST_OBJECT * scale, object.radius() * camera.zoom()),
            width,
            height,
            covered,
            where + ": " + object.kind() + " " + object.id(),
            faults);
      }
    }
    for (FlagStatus flag : world.teams().flags()) {
      if (flag.carrier() >= 0) {
        ShipState carrier = world.ship(flag.carrier());
        check(
            camera,
            carrier.x(),
            carrier.y(),
            SMALLEST_OBJECT * scale,
            width,
            height,
            covered,
            where + ": the carried flag " + flag.id(),
            faults);
      }
    }
    // A base or a zone may be wider than the room between the displays: its middle is framed.
    for (BaseDef base : world.bases()) {
      check(
          camera,
          base.x(),
          base.y(),
          0,
          width,
          height,
          covered,
          where + ": the middle of the base " + base.id(),
          faults);
    }
    for (ZoneStatus zone : world.teams().zones()) {
      check(
          camera,
          zone.x(),
          zone.y(),
          0,
          width,
          height,
          covered,
          where + ": the middle of the zone " + zone.id(),
          faults);
    }
  }

  /**
   * The rectangles the interface covers, left, bottom, right and top in pixels from the bottom
   * left: each display's ground, unless it is the goal box's and fades; and the radar's square,
   * under its backdrop, unless the radar fades.
   */
  private static List<float[]> covered(GamePane pane) {
    List<float[]> covered = new ArrayList<>();
    // The goal box fades as the radar does where something is under it: the customer's answer of
    // 2026-12-20 (docs/adr/0130). Its frame is the one closed outline in the interface's colour.
    float[] goalBox = null;
    float strongest = 0;
    for (DrawList list : pane.display().shapes()) {
      for (DrawList.Shape shape : list.shapes()) {
        if (shape instanceof DrawList.Polyline line
            && line.closed()
            && line.size() > 8
            && line.colour() == Palette.SOLID) {
          goalBox = new float[] {line.x(0), line.y(0), line.x(0), line.y(0)};
          for (int i = 1; i < line.size(); i++) {
            goalBox[0] = Math.min(goalBox[0], line.x(i));
            goalBox[1] = Math.min(goalBox[1], line.y(i));
            goalBox[2] = Math.max(goalBox[2], line.x(i));
            goalBox[3] = Math.max(goalBox[3], line.y(i));
          }
        } else if (shape instanceof DrawList.Panel panel) {
          strongest = Math.max(strongest, panel.strength());
        }
      }
    }
    // Each display's ground, as the composer lays it (docs/adr/0126).
    for (DrawList list : pane.display().shapes()) {
      for (DrawList.Shape shape : list.shapes()) {
        if (shape instanceof DrawList.Panel panel) {
          if (goalBox != null
              && panel.strength() < strongest / 2
              && panel.x() >= goalBox[0] - 1
              && panel.y() >= goalBox[1] - 1
              && panel.x() + panel.width() <= goalBox[2] + 1
              && panel.y() + panel.height() <= goalBox[3] + 1) {
            continue;
          }
          covered.add(
              new float[] {
                panel.x(), panel.y(), panel.x() + panel.width(), panel.y() + panel.height()
              });
        }
      }
    }
    int backdrops = 0;
    for (DrawList.Shape shape : pane.overlay().shapes()) {
      // The radar's round plate (docs/adr/0127), by the square round it.
      if (shape instanceof DrawList.Disc disc
          && disc.filled()
          && disc.colour() == Palette.BACKGROUND) {
        backdrops++;
        float half = disc.radius();
        if (disc.strength() >= RADAR_BACKDROP) {
          covered.add(
              new float[] {disc.x() - half, disc.y() - half, disc.x() + half, disc.y() + half});
        }
      }
    }
    assertEquals(1, backdrops, "the radar");
    return covered;
  }

  /**
   * Notes a thing in the picture, a circle round a place in the world, that the interface covers.
   */
  private static void check(
      CameraState camera,
      double x,
      double y,
      double radius,
      int width,
      int height,
      List<float[]> covered,
      String what,
      List<String> faults) {
    float sx = camera.screenX(x, width);
    float sy = camera.screenY(y, height);
    if (sx < 0 || sx > width || sy < 0 || sy > height) {
      return;
    }
    for (float[] box : covered) {
      if (sx + radius > box[0]
          && sx - radius < box[2]
          && sy + radius > box[1]
          && sy - radius < box[3]) {
        faults.add(
            what + " at " + Math.round(sx) + ", " + Math.round(sy) + " is under the interface");
        return;
      }
    }
  }
}
