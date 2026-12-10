package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.ColourVision;
import net.force2dev.fysix2.clientcore.api.Control;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.FlightFiles;
import net.force2dev.fysix2.clientcore.api.FrameContext;
import net.force2dev.fysix2.clientcore.api.FrameTimer;
import net.force2dev.fysix2.clientcore.api.LabSession;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.api.Ring;
import net.force2dev.fysix2.clientcore.internal.ClientTuning;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.session.api.Playback;
import net.force2dev.fysix2.session.api.Replay;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The flight lab as the program runs it, with the files that ship with the game. */
class LabSessionTest {

  private static final double FRAME = 1.0 / 60;

  /** The shipped files, with single files replaced or removed for a test. */
  private static final class Files2 implements LabSession.Assets {
    private final Map<String, byte[]> replaced = new LinkedHashMap<>();

    Files2 with(String path, String content) {
      replaced.put(path, content == null ? null : content.getBytes(StandardCharsets.UTF_8));
      return this;
    }

    static String shipped(String path) {
      try {
        return Files.readString(Path.of(System.getProperty("fysix.assets")).resolve(path));
      } catch (IOException e) {
        throw new UncheckedIOException(e);
      }
    }

    @Override
    @SuppressWarnings("ReturnsNullCollection")
    public byte[] read(String path) {
      if (replaced.containsKey(path)) {
        return replaced.get(path);
      }
      return shipped(path).getBytes(StandardCharsets.UTF_8);
    }
  }

  /** A lab with a logger and a flight receiver that keep what they get, and a clock to steer. */
  private static final class Rig {
    final ClientFixtures.Kept log = new ClientFixtures.Kept();
    final List<LabSession.Flight> flights = new ArrayList<>();
    long nanosPerReading = 20_000;
    int clockFailsAtReading = Integer.MAX_VALUE;
    private long nanos;
    private int readings;
    final LabSession lab;

    Rig(LabSession.Assets assets) {
      lab =
          LabSession.open(
              assets,
              new LabSession.Environment("test-build", this::clock, log, flights::add, "sv"));
    }

    private long clock() {
      if (++readings >= clockFailsAtReading) {
        clockFailsAtReading = Integer.MAX_VALUE;
        throw new IllegalStateException("the clock broke");
      }
      nanos += nanosPerReading;
      return nanos;
    }

    void frames(int count) {
      for (int i = 0; i < count; i++) {
        lab.frame(FRAME);
      }
    }

    void press(Control control) {
      lab.controls().set(control, true);
      lab.frame(FRAME);
      lab.controls().set(control, false);
      lab.frame(FRAME);
    }

    /** The name on the selected row of the open panel. */
    String selectedName() {
      for (String line : lab.panelNames()) {
        if (line.startsWith("> ")) {
          return line.substring(2).strip();
        }
      }
      throw new AssertionError("no row is selected in " + lab.panelNames());
    }

    /** The value on the selected row of the open panel, as it is written. */
    String selectedValue() {
      List<String> names = lab.panelNames();
      for (int i = 0; i < names.size(); i++) {
        if (names.get(i).startsWith("> ")) {
          return lab.panelValues().get(i);
        }
      }
      throw new AssertionError("no row is selected in " + names);
    }

    /** Moves the selection down to a name, wrapping around; the panel must be open. */
    void select(String name) {
      for (int i = 0; i < 80 && !selectedName().equals(name); i++) {
        press(Control.PANEL_DOWN);
      }
      assertEquals(name, selectedName());
    }

    /** The value shown in the panel for a name; the panel must be open. Selects that row. */
    double shown(String name) {
      select(name);
      return Double.parseDouble(selectedValue());
    }
  }

  private static Rig shipped() {
    return new Rig(new Files2());
  }

  @Test
  @Krav({"FX_R16.11", "FX_R01.07", "FX_R18.20"})
  void everyRowOfThePanelCanBeChangedBothWaysWhileFlying() {
    Rig rig = shipped();
    assertFalse(rig.lab.stopped(), String.join(" ", rig.lab.failureLines()));
    rig.lab.controls().set(Control.THRUST, true);
    rig.press(Control.PANEL_TOGGLE);
    int rows = Simulations.tuningNames().size() + ClientTuning.names().size();
    java.util.Set<String> seen = new java.util.LinkedHashSet<>();
    for (int row = 0; row < rows; row++) {
      String name = rig.selectedName();
      seen.add(name);
      String before = rig.selectedValue();
      rig.press(Control.PANEL_MORE);
      // The gravity factors start at 1 and may go to 2; every value moves on the first notch.
      assertNotEquals(before, rig.selectedValue(), name);
      rig.press(Control.PANEL_LESS);
      rig.press(Control.PANEL_LESS);
      rig.frames(30);
      assertFalse(
          rig.lab.stopped(),
          name + " stopped the lab: " + String.join(" ", rig.lab.failureLines()));
      rig.press(Control.PANEL_DOWN);
    }
    assertEquals(
        rows, seen.size(), "the seventeen values of the simulation and the twenty of the client");
    assertEquals("ship.radius", rig.selectedName(), "the selection has come all the way around");
    assertTrue(rig.lab.view().tick() > rows * 30L, "the flight went on all the while");
    assertEquals(rows * 3, rig.log.count("INFO reglage: "), "every change is logged");
  }

  @Test
  @Krav({"FX_R01.07", "FX_R18.20"})
  void aChangeInThePanelReachesTheSimulationAndTheDrawing() {
    Rig tuned = shipped();
    Rig plain = shipped();
    tuned.press(Control.PANEL_TOGGLE);
    plain.frames(2);
    tuned.select("ship.thrustAccel");
    plain.frames(2);
    tuned.press(Control.PANEL_MORE);
    plain.frames(2);
    tuned.lab.controls().set(Control.THRUST, true);
    plain.lab.controls().set(Control.THRUST, true);
    tuned.frames(60);
    plain.frames(60);
    double ratio = tuned.lab.view().ship(0).speed() / plain.lab.view().ship(0).speed();
    // Lifting straight up from the home planet: (210 - 80) against (200 - 80).
    assertEquals(130.0 / 120.0, ratio, 0.01, "five percent more thrust");
  }

  @Test
  void keysPressedWhileThePanelIsClosedAreForgotten() {
    Rig rig = shipped();
    rig.press(Control.PANEL_MORE);
    rig.press(Control.PANEL_DOWN);
    rig.press(Control.PANEL_TOGGLE);
    assertEquals("ship.radius", rig.selectedName(), "the first row is still selected");
    assertEquals(6.0, rig.shown("ship.radius"), 0.0, "and its value is untouched");
    rig.press(Control.PANEL_TOGGLE);
    assertEquals(List.of(), rig.lab.panelNames(), "a closed panel shows nothing");
  }

  @Test
  void theZoomKeysChangeTheZoomSmoothlyAndThePanelShowsIt() {
    Rig rig = shipped();
    rig.press(Control.PANEL_TOGGLE);
    double start = rig.shown("camera.zoom");
    DrawList before = rig.lab.scene(1280, 720);
    rig.lab.controls().set(Control.ZOOM_OUT, true);
    rig.frames(36);
    rig.lab.controls().set(Control.ZOOM_OUT, false);
    assertEquals(start / 2, rig.shown("camera.zoom"), 0.002, "0.6 seconds halve the zoom");
    rig.lab.controls().set(Control.ZOOM_IN, true);
    rig.frames(72);
    rig.lab.controls().set(Control.ZOOM_IN, false);
    assertEquals(start * 2, rig.shown("camera.zoom"), 0.005);
    DrawList after = rig.lab.scene(1280, 720);
    assertTrue(shipLength(after) > shipLength(before) * 1.9, "the ship is drawn twice as large");
    // Held for a long time the zoom stops at its limits instead of running away.
    rig.frames(1);
    rig.lab.controls().set(Control.ZOOM_OUT, true);
    rig.frames(60 * 30);
    assertEquals(0.25, rig.shown("camera.zoom"), 1e-9);
  }

  private static double shipLength(DrawList list) {
    DrawList.Polyline ship = (DrawList.Polyline) list.shapes().get(list.shapes().size() - 1);
    assertEquals(Palette.MINT, ship.colour());
    double longest = 0;
    for (int i = 0; i < ship.size(); i++) {
      for (int k = 0; k < ship.size(); k++) {
        longest = Math.max(longest, Math.hypot(ship.x(i) - ship.x(k), ship.y(i) - ship.y(k)));
      }
    }
    return longest;
  }

  @Test
  @Krav({"FX_R07.10", "FX_R19.05"})
  void aMissingOrBrokenFileStopsTheLabWithItsNameAndNoStandInLevel() {
    Rig missing = new Rig(new Files2().with(LabSession.LEVEL_FILE, null));
    assertTrue(missing.lab.stopped());
    assertEquals("Flyglabbet kan inte startas:", missing.lab.failureLines().get(0));
    assertEquals("levels/flyglabb.json: the file is missing", missing.lab.failureLines().get(1));
    assertEquals(List.of(), missing.lab.scene(1280, 720).shapes(), "nothing is drawn in its place");
    assertEquals(List.of(), missing.lab.statusLines());

    String level = Files2.shipped(LabSession.LEVEL_FILE);
    Rig broken =
        new Rig(new Files2().with(LabSession.LEVEL_FILE, level.replace("\"walls\"", "\"wals\"")));
    assertTrue(broken.lab.stopped());
    String problem = broken.lab.failureLines().get(1);
    assertEquals("levels/flyglabb.json: walls: the field is missing", problem);

    // A start point inside the home planet: the level reads but cannot be played.
    Rig unplayable =
        new Rig(
            new Files2()
                .with(
                    LabSession.LEVEL_FILE,
                    level.replace("\"x\" : 2500, \"y\" : 4306", "\"x\" : 2500, \"y\" : 4000")));
    assertTrue(unplayable.lab.stopped());
    assertTrue(unplayable.lab.failureLines().get(1).contains("spawns[0]"));
  }

  @Test
  @Krav({"FX_R19.05", "FX_R01.07"})
  void aTuningFileWithAnUnusedOrMissingValueIsAnErrorThatNamesFileAndValue() {
    String tuning = Files2.shipped(LabSession.TUNING_FILE);
    Rig unused =
        new Rig(
            new Files2()
                .with(
                    LabSession.TUNING_FILE,
                    tuning.replace(
                        "\"ship.radius\"", "\"ship.mass\" : 100,\n    \"ship.radius\"")));
    assertTrue(unused.lab.stopped());
    assertEquals(
        "data/tuning.json: values.ship.mass: no part of the game uses it",
        unused.lab.failureLines().get(1));
    Rig missing =
        new Rig(
            new Files2()
                .with(LabSession.TUNING_FILE, tuning.replace("\"exhaust.life\" : 0.6,", "")));
    assertTrue(missing.lab.stopped());
    assertEquals(
        "data/tuning.json: values.exhaust.life: the value is missing",
        missing.lab.failureLines().get(1));
  }

  @Test
  @Krav("FX_R19.06")
  void aLabThatCouldNotStartLogsItOnceAndIsNotTriedAgain() {
    Rig rig = new Rig(new Files2().with(LabSession.SHIP_FILE, "not json"));
    assertTrue(rig.lab.stopped());
    rig.lab.controls().set(Control.RESTART, true);
    rig.lab.controls().set(Control.THRUST, true);
    rig.frames(600);
    rig.lab.close();
    assertTrue(rig.lab.stopped(), "starting over cannot help when the files are wrong");
    assertEquals(1, rig.log.count("ERROR "), rig.log.lines.toString());
    assertEquals("Esc avslutar.", rig.lab.failureLines().get(3));
    assertEquals(List.of(), rig.flights);
  }

  @Test
  @Krav("FX_R19.06")
  void anErrorWhileFlyingIsLoggedOnceShownAndNotRepeatedEveryFrame() {
    Rig rig = shipped();
    rig.lab.controls().set(Control.THRUST, true);
    rig.frames(120);
    rig.clockFailsAtReading = 0;
    rig.frames(1);
    assertTrue(rig.lab.stopped());
    assertEquals("Flyglabbet stannade:", rig.lab.failureLines().get(0));
    assertEquals("the clock broke", rig.lab.failureLines().get(1));
    long tick = rig.flights.get(0).replay().steps().size();
    rig.frames(600);
    assertEquals(1, rig.log.count("ERROR "), "logged once, not six hundred times");
    assertEquals(1, rig.flights.size(), "the flight up to the error is handed over");
    assertEquals(tick, rig.flights.get(0).replay().steps().size());
    assertEquals(List.of(), rig.lab.scene(1280, 720).shapes());

    // R starts over, with the values of the file.
    rig.lab.controls().set(Control.THRUST, false);
    rig.press(Control.RESTART);
    assertFalse(rig.lab.stopped());
    assertEquals(List.of(), rig.lab.failureLines());
    assertTrue(rig.lab.view().tick() <= 4, "a new flight from the start point");
  }

  @Test
  @Krav({"FX_R18.09", "FX_R18.20", "FX_R18.23"})
  void everyFlightIsRecordedAndPlaysBackToTheSameEndIncludingTunedValues() throws IOException {
    Rig rig = shipped();
    rig.lab.controls().set(Control.THRUST, true);
    rig.frames(90);
    rig.press(Control.PANEL_TOGGLE);
    rig.press(Control.PANEL_DOWN);
    rig.press(Control.PANEL_MORE);
    rig.lab.controls().set(Control.TURN_LEFT, true);
    rig.frames(200);
    // Starting over ends the first flight; the tuned value stays for the second.
    rig.press(Control.RESTART);
    rig.frames(150);
    rig.lab.close();
    assertEquals(2, rig.flights.size());
    for (LabSession.Flight flight : rig.flights) {
      Replay read = Replay.read(flight.replay().write());
      assertEquals("test-build", read.header().build());
      Simulation fresh =
          Simulations.create(
              Formats.readLevel(
                  new ByteArrayInputStream(new Files2().read(LabSession.LEVEL_FILE)), "level"),
              Formats.readTuning(
                  new ByteArrayInputStream(new Files2().read(LabSession.TUNING_FILE)), "tuning"),
              1,
              read.header().seed());
      Playback.run(read, read.header(), fresh, event -> {});
    }
    assertTrue(rig.flights.get(0).replay().steps().size() > 300);
    assertFalse(
        rig.flights.get(1).replay().steps().get(0).commands().isEmpty(),
        "the second flight begins by setting the value that was tuned in the first");
    List<String> values = rig.flights.get(1).tuning();
    assertEquals(Simulations.tuningNames().size() + ClientTuning.names().size(), values.size());
    assertTrue(values.contains("ship.thrustAccel = 210.0   (startvärde 200.0)"), values.toString());
    assertTrue(values.contains("ship.radius = 6.0"), values.toString());
  }

  @Test
  @Krav("FX_R18.16")
  void stepTimeIsMeasuredAndTheMeasurementsAreLoggedEveryTenSeconds() {
    Rig rig = shipped();
    rig.lab.measured(59.6, 1.5);
    rig.frames(60 * 25);
    assertEquals(2, rig.log.count("INFO  60 bilder/s") + rig.log.count("INFO 60 bilder/s"));
    String status = String.join("\n", rig.lab.statusLines());
    // The clock of the rig says a frame's two steps take 0.02 ms together.
    assertTrue(status.contains("steg 0.010 ms"), status);
    assertTrue(status.contains("ritning 1.50 ms"), status);
    assertTrue(status.contains("skepp 1   fria föremål 1   kroppar 3"), status);
  }

  @Test
  @Krav("FX_R19.03")
  void aControlHeldWhenAFrameBeginsActsInThatFramesFirstStep() {
    Rig rig = shipped();
    rig.lab.frame(FRAME);
    double before = rig.lab.view().ship(0).velocityY();
    rig.lab.controls().set(Control.THRUST, true);
    rig.lab.frame(1.0 / 120 + 1e-9);
    // The ship stands nose up on the home planet: one step of thrust less one step of gravity.
    assertEquals((200.0 - 80.0) / 120, rig.lab.view().ship(0).velocityY() - before, 0.05);
  }

  @Test
  @Krav({"FX_R16.11", "FX_R01.07"})
  void noAmountOfPressingInThePanelStopsTheLabAndStepsBackAreExact() {
    Rig rig = shipped();
    rig.press(Control.PANEL_TOGGLE);
    int rows = Simulations.tuningNames().size() + ClientTuning.names().size();
    int capped = 0;
    for (int row = 0; row < rows; row++) {
      String name = rig.selectedName();
      // A client value that is a share stops at the last notch below 1, as the gravity factors
      // stop below 2 (docs/adr/0100, addendum 2026-12-10), and so does not come back exactly.
      boolean share =
          ClientTuning.names().contains(name) && !ClientTuning.problem(name, 1e6).isEmpty();
      capped += share ? 1 : 0;
      String start = rig.selectedValue();
      for (int i = 0; i < 60; i++) {
        rig.press(Control.PANEL_MORE);
      }
      assertFalse(rig.lab.stopped(), name + " up: " + String.join(" ", rig.lab.failureLines()));
      if (name.startsWith("gravity.")) {
        // The simulation takes gravity factors up to 2: the panel stops at the last notch below.
        assertEquals("1.980", rig.selectedValue(), name);
      }
      for (int i = 0; i < 120; i++) {
        rig.press(Control.PANEL_LESS);
      }
      assertFalse(rig.lab.stopped(), name + " down: " + String.join(" ", rig.lab.failureLines()));
      assertTrue(Double.parseDouble(rig.selectedValue()) >= 0, name);
      for (int i = 0; i < 60; i++) {
        rig.press(Control.PANEL_MORE);
      }
      // The simulation also takes a share of W9's part C1 only up to 1 (docs/adr/0104).
      if (share) {
        // A client value stays within its ceiling: 1 for a share (docs/adr/0105, merge).
        assertTrue(
            Double.parseDouble(rig.selectedValue()) <= ClientTuning.ceiling(name),
            name + " stays within its ceiling");
      } else if (SHARES.contains(name)) {
        assertTrue(Double.parseDouble(rig.selectedValue()) <= 1, name + " stays a share");
      } else if (!name.startsWith("gravity.")) {
        assertEquals(start, rig.selectedValue(), name + " is back where it started");
      }
      rig.press(Control.PANEL_DOWN);
    }
    rig.lab.close();
    List<String> values = rig.flights.get(0).tuning();
    int marked = 0;
    for (String line : values) {
      marked += line.contains("(startvärde") ? 1 : 0;
    }
    // Five shares, and part E's two values with a ceiling below 1: the share at which split panes
    // join and the ghost's strength (docs/adr/0106); part C2's seven with a ceiling: five shares,
    // the most grains of dust and the most speed lines (docs/adr/0105); and part B's share of the
    // ground the backdrop lays (docs/adr/0103).
    assertEquals(15, capped, "the client's values with a ceiling");
    assertEquals(
        2 + capped + SHARES.size(),
        marked,
        "only the two gravity factors and the values with a ceiling ended away from their start: "
            + values);
  }

  /** The simulation's values that are shares, from 0 to 1 (docs/adr/0104). */
  private static final List<String> SHARES = List.of("wave.shadowShare", "object.friction");

  @Test
  @Krav("FX_R04.01")
  void betweenStepsTheLabDrawsTheShipFurtherAlong() {
    Rig steady = shipped();
    Rig halfway = shipped();
    for (Rig rig : List.of(steady, halfway)) {
      rig.lab.controls().set(Control.THRUST, true);
      for (int i = 0; i < 240; i++) {
        rig.lab.frame(1.0 / 120);
      }
      rig.lab.controls().set(Control.THRUST, false);
    }
    // Half a step more of real time: no new step is taken, but the drawing moves on.
    halfway.lab.frame(0.5 / 120);
    steady.lab.frame(0);
    assertEquals(steady.lab.view().tick(), halfway.lab.view().tick());
    // The camera follows the ship, so it is the planet that is seen to move: the disc that covers
    // the stars is the first shape that is not a star.
    assertNotEquals(firstDisc(steady.lab).y(), firstDisc(halfway.lab).y());
  }

  private static DrawList.Disc firstDisc(LabSession lab) {
    for (DrawList.Shape shape : lab.scene(1280, 720).shapes()) {
      if (shape instanceof DrawList.Disc disc) {
        return disc;
      }
    }
    throw new AssertionError("no disc in the scene");
  }

  @Test
  @Krav("FX_R18.23")
  void theRecordingCarriesTheChecksumsOfTheFilesTheLabRead() {
    Rig rig = shipped();
    rig.frames(10);
    rig.lab.close();
    Files2 files = new Files2();
    byte[] tuning = files.read(LabSession.TUNING_FILE);
    byte[] ship = files.read(LabSession.SHIP_FILE);
    byte[] data = new byte[tuning.length + ship.length];
    System.arraycopy(tuning, 0, data, 0, tuning.length);
    System.arraycopy(ship, 0, data, tuning.length, ship.length);
    assertEquals(
        Replay.checksum(files.read(LabSession.LEVEL_FILE)),
        rig.flights.get(0).replay().header().levelChecksum());
    assertEquals(Replay.checksum(data), rig.flights.get(0).replay().header().dataChecksum());
    assertNotEquals(
        Replay.checksum(new byte[0]), rig.flights.get(0).replay().header().levelChecksum());
  }

  private static List<DrawList.Shape> shipColoured(DrawList list) {
    List<DrawList.Shape> found = new ArrayList<>();
    for (DrawList.Shape shape : list.shapes()) {
      if (shape.colour() == Palette.MINT) {
        found.add(shape);
      }
    }
    return found;
  }

  @Test
  @Krav("FX_R08.10")
  void aShipTooSmallToReadGetsARingWithADirectionArrowAndIsNeverDrawnTiny() {
    Rig rig = shipped();
    // Standing on the home planet the camera shows the whole planet: the ship is about six pixels.
    rig.frames(120);
    List<DrawList.Shape> small = shipColoured(rig.lab.scene(1280, 720));
    assertEquals(3, small.size(), "a ring, an arrow and the ship: " + small);
    DrawList.Disc ring = (DrawList.Disc) small.get(0);
    assertEquals(10f, ring.radius(), 0f);
    assertFalse(ring.filled());
    DrawList.Polyline arrow = (DrawList.Polyline) small.get(1);
    // The ship stands nose up: the arrow starts on the ring straight above the ship and points up.
    assertEquals(ring.x(), arrow.x(0), 1e-3);
    assertEquals(ring.y() + 10, arrow.y(0), 1e-3);
    assertEquals(ring.y() + 19, arrow.y(1), 1e-3);
    assertTrue(shipLength(rig.lab.scene(1280, 720)) >= 6.0 - 1e-3, "never shorter than six pixels");
    // Zoomed in by the player until the ship is large enough: no ring.
    rig.lab.controls().set(Control.ZOOM_IN, true);
    rig.frames(120);
    rig.lab.controls().set(Control.ZOOM_IN, false);
    List<DrawList.Shape> large = shipColoured(rig.lab.scene(1280, 720));
    assertEquals(1, large.size(), "only the ship: " + large);
    assertTrue(shipLength(rig.lab.scene(1280, 720)) >= 12.0);
    // On a screen twice as dense the limits are twice as many pixels.
    rig.lab.controls().set(Control.ZOOM_OUT, true);
    rig.frames(120);
    rig.lab.controls().set(Control.ZOOM_OUT, false);
    DrawList.Disc dense = (DrawList.Disc) shipColoured(rig.lab.scene(2560, 1440)).get(0);
    assertEquals(20f, dense.radius(), 0f);
  }

  @Test
  @Krav({"FX_R16.02", "FX_R16.03", "FX_R02.15"})
  void theFlightAidShowsThePathAheadAndArrowsForSpeedAndGravityAndCanBeTurnedOff() {
    Rig rig = shipped();
    // Lift off and coast: now there is a speed, a pull and a path.
    // A short hop: a third of a second of thrust, so that the ship falls back within the six
    // seconds the path looks ahead.
    rig.lab.controls().set(Control.THRUST, true);
    rig.frames(20);
    rig.lab.controls().set(Control.THRUST, false);
    rig.frames(10);
    DrawList with = rig.lab.scene(1280, 720);
    DrawList.Polyline path = null;
    int arrows = 0;
    for (DrawList.Shape shape : with.shapes()) {
      if (shape instanceof DrawList.Polyline line && !line.closed()) {
        if (line.size() > 10 && line.colour() == Palette.WHITE) {
          path = line;
        } else if (line.size() == 5
            && (line.colour() == Palette.WHITE || line.colour() == Palette.SOLID)) {
          arrows++;
        }
      }
    }
    assertTrue(path != null, "a predicted path");
    assertEquals(2, arrows, "one arrow for speed and one for gravity");
    // The path starts at the ship, in the middle of the screen, and comes back down: the ship
    // was thrown straight up and will fall on the planet again.
    assertEquals(640f, path.x(0), 1e-3);
    assertEquals(360f, path.y(0), 1e-3);
    assertTrue(path.size() < 61, "it ends early, where it meets the planet: " + path.size());
    assertTrue(path.y(path.size() - 1) < 360f, "the path ends below the ship");
    boolean marked = false;
    for (DrawList.Shape shape : with.shapes()) {
      if (shape instanceof DrawList.Disc disc && disc.colour() == Palette.RED) {
        assertEquals(path.x(path.size() - 1), disc.x(), 1e-3);
        assertEquals(path.y(path.size() - 1), disc.y(), 1e-3);
        marked = true;
      }
    }
    assertTrue(marked, "the end of a path that runs into a body is marked");
    // The arrows: speed points up for a rising ship, gravity down.
    for (DrawList.Shape shape : with.shapes()) {
      if (shape instanceof DrawList.Polyline line && !line.closed() && line.size() == 5) {
        if (line.colour() == Palette.WHITE) {
          assertTrue(line.y(1) > line.y(0), "the speed arrow points up");
        } else if (line.colour() == Palette.SOLID) {
          assertTrue(line.y(1) < line.y(0), "the gravity arrow points down");
        }
      }
    }
    // Turned off with its key, neither is drawn.
    rig.press(Control.AID_TOGGLE);
    for (DrawList.Shape shape : rig.lab.scene(1280, 720).shapes()) {
      // The ring's own direction arrow, in the ship's colour, is not part of the flight aid.
      assertFalse(
          shape instanceof DrawList.Polyline line
              && !line.closed()
              && line.size() >= 5
              && line.colour() != Palette.MINT,
          "no path and no arrows: " + shape);
    }
    rig.press(Control.AID_TOGGLE);
    assertTrue(rig.lab.scene(1280, 720).shapes().size() > with.shapes().size() - 80);
  }

  @Test
  @Krav({"FX_R08.02", "FX_R08.03"})
  void theCameraShowsTheWholePlanetWhileTheShipIsNearItAndLessOnceItHasLeft() {
    Rig rig = shipped();
    rig.frames(60);
    // On the surface: the planet's far side, 606 e below the ship, is within the screen.
    DrawList.Disc planet = firstDisc(rig.lab);
    assertEquals(300.0 * planet.radius() / 300.0, planet.radius(), 0.0);
    assertTrue(planet.y() - planet.radius() >= 0, "the whole planet is on screen: " + planet);
    double near = planet.radius();
    // Fly straight up and away for eight seconds: beyond three radii the planet no longer counts
    // and the view closes in, so things are drawn larger.
    rig.lab.controls().set(Control.THRUST, true);
    rig.frames(60 * 2);
    rig.lab.controls().set(Control.THRUST, false);
    rig.frames(60 * 8);
    assertTrue(
        rig.lab.view().ship(0).y() > 4306 + 1300, "the ship has left: " + rig.lab.view().ship(0));
    DrawList.Disc after = firstDisc(rig.lab);
    assertTrue(after.radius() > near * 1.1, "drawn larger: " + near + " then " + after.radius());
  }

  @Test
  void flightsAreSavedAsARecordingAndAListOfValues(@TempDir Path directory) throws IOException {
    ClientFixtures.Kept log = new ClientFixtures.Kept();
    FlightFiles files = new FlightFiles(directory.resolve("flygningar"), () -> "20261128", log);
    LabSession lab =
        LabSession.open(
            new Files2(),
            new LabSession.Environment("test-build", () -> 0L, log, files::save, "sv"));
    lab.controls().set(Control.THRUST, true);
    for (int i = 0; i < 120; i++) {
      lab.frame(FRAME);
    }
    lab.controls().set(Control.RESTART, true);
    lab.frame(FRAME);
    lab.controls().set(Control.RESTART, false);
    lab.frame(FRAME);
    lab.close();
    Path first = directory.resolve("flygningar/flygning-20261128-1.replay");
    Path second = directory.resolve("flygningar/flygning-20261128-2.replay");
    assertTrue(Files.exists(first) && Files.exists(second));
    assertEquals(240, Replay.read(Files.readString(first)).steps().size());
    List<String> values =
        Files.readAllLines(directory.resolve("flygningar/flygning-20261128-1-varden.txt"));
    assertEquals(Simulations.tuningNames().size() + ClientTuning.names().size(), values.size());
    assertEquals("ship.radius = 6.0", values.get(0));
    assertEquals(2, log.count("INFO Flygningen sparad i "));
  }

  @Test
  void aFlightThatCannotBeSavedIsReportedAndFlyingGoesOn(@TempDir Path directory)
      throws IOException {
    ClientFixtures.Kept log = new ClientFixtures.Kept();
    // A file where the directory should be.
    Path blocked = directory.resolve("flygningar");
    Files.writeString(blocked, "in the way");
    FlightFiles files = new FlightFiles(blocked, () -> "x", log);
    LabSession lab =
        LabSession.open(
            new Files2(),
            new LabSession.Environment("test-build", () -> 0L, log, files::save, "sv"));
    lab.frame(FRAME);
    lab.close();
    assertEquals(1, log.count("WARNING Flygningen kunde inte sparas i "));
    assertFalse(lab.stopped());
  }

  @Test
  @Krav("FX_R18.16")
  void aFrameTimerGivesTheSmoothedMeanOfWhatItMeasured() {
    long[] now = {0};
    FrameTimer timer = new FrameTimer(() -> now[0]);
    assertEquals(0.0, timer.meanMillis(), 0.0);
    timer.begin();
    now[0] += 2_000_000;
    timer.end();
    assertEquals(2.0, timer.meanMillis(), 1e-12, "the first measurement is the mean");
    now[0] += 50_000_000;
    timer.begin();
    now[0] += 4_000_000;
    timer.end();
    assertEquals(2.1, timer.meanMillis(), 1e-12, "a twentieth of the way toward the new one");
    org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class, timer::end);
  }

  @Test
  @Krav({"FX_R09.13", "FX_R18.20"})
  void inTheSandboxAnObjectCanBePutOutAndAnExplosionSetOffWhileFlying() {
    Rig rig = shipped();
    // Lift off first, so that there is free space in front of the nose.
    rig.lab.controls().set(Control.THRUST, true);
    rig.frames(60);
    rig.lab.controls().set(Control.THRUST, false);
    assertEquals(1, rig.lab.view().freeBodyCount(), "the stone that ships with the level");
    rig.press(Control.SANDBOX_OBJECT);
    assertEquals(2, rig.lab.view().freeBodyCount());
    var put = rig.lab.view().freeBody(1);
    var ship = rig.lab.view().ship(0);
    // 150 e in front of the nose, which points up, moving as the ship does.
    assertEquals(ship.x(), put.x(), 1.0);
    assertEquals(150.0, put.y() - ship.y(), 8.0);
    assertEquals(ship.velocityY(), put.velocityY(), 5.0);
    assertEquals(14.0, put.radius(), 0.0);
    // An explosion at the same place throws the ship back down; nothing is drawn of it until it
    // has happened.
    assertEquals(List.of(), rig.lab.rings(1280, 720));
    double before = rig.lab.view().ship(0).velocityY();
    rig.lab.controls().set(Control.SANDBOX_BLAST, true);
    rig.lab.frame(FRAME);
    rig.lab.controls().set(Control.SANDBOX_BLAST, false);
    // Its front is drawn as a ring that grows and weakens, and is gone when it has reached as far
    // as the explosion did: 1000 e at 800 e/s.
    List<Ring> early = rig.lab.rings(1280, 720);
    assertEquals(1, early.size());
    // The front reaches the ship 150 e away in under a fifth of a second (0040).
    rig.frames(15);
    assertTrue(
        rig.lab.view().ship(0).velocityY() < before - 200,
        "pushed away from the explosion: "
            + before
            + " then "
            + rig.lab.view().ship(0).velocityY());
    rig.frames(15);
    List<Ring> later = rig.lab.rings(1280, 720);
    assertEquals(1, later.size());
    assertTrue(later.get(0).radius() > early.get(0).radius() + 100, "the front has travelled");
    assertTrue(later.get(0).strength() < early.get(0).strength(), "and weakened");
    rig.frames(60);
    assertEquals(List.of(), rig.lab.rings(1280, 720), "gone after a second and a quarter");
    // Every flight with sandbox actions plays back to the same end.
    rig.lab.close();
    Replay replay = rig.flights.get(0).replay();
    Simulation fresh =
        Simulations.create(
            Formats.readLevel(
                new ByteArrayInputStream(new Files2().read(LabSession.LEVEL_FILE)), "level"),
            Formats.readTuning(
                new ByteArrayInputStream(new Files2().read(LabSession.TUNING_FILE)), "tuning"),
            1,
            replay.header().seed());
    Playback.run(Replay.read(replay.write()), replay.header(), fresh, event -> {});
    assertEquals(2, fresh.view().freeBodyCount());
  }

  @Test
  @Krav("FX_R09.13")
  void anObjectThatCannotBePutOutIsSkippedAndTheLabGoesOn() {
    Rig rig = shipped();
    // Standing on the planet with the nose turned straight down: 150 e in front is inside it.
    rig.lab.controls().set(Control.TURN_LEFT, true);
    rig.frames(36);
    rig.lab.controls().set(Control.TURN_LEFT, false);
    rig.frames(10);
    double heading = rig.lab.view().ship(0).heading();
    assertTrue(Math.sin(heading) < -0.9, "the nose points down: " + heading);
    rig.press(Control.SANDBOX_OBJECT);
    assertEquals(1, rig.lab.view().freeBodyCount(), "nothing was put out");
    assertFalse(rig.lab.stopped());
    assertEquals(1, rig.log.count("INFO sandlåda: inget föremål: inside the body 'hemma'"));
  }

  @Test
  @Krav("FX_R09.13")
  void manyExplosionsAtOnceNeverGiveMoreFrontsThanTheImageChainCanShow() {
    Rig rig = shipped();
    for (int i = 0; i < 12; i++) {
      rig.lab.controls().set(Control.SANDBOX_BLAST, true);
      rig.lab.frame(FRAME);
      rig.lab.controls().set(Control.SANDBOX_BLAST, false);
      rig.lab.frame(FRAME);
    }
    assertEquals(FrameContext.MAX_RINGS, rig.lab.rings(1280, 720).size());
    assertFalse(rig.lab.stopped());
  }

  @Test
  @Krav("FX_R16.10")
  void theLabsFrameIsDrawnInTheColoursForThePlayersColourVision() {
    Rig rig = shipped();
    rig.lab.controls().set(Control.THRUST, true);
    rig.lab.frame(FRAME);
    for (ColourVision vision : ColourVision.values()) {
      FrameContext frame = rig.lab.frame(1280, 720, vision);
      assertEquals(vision, frame.colours(), "the frame carries the colours it was given");
      assertFalse(frame.lights().isEmpty(), "and the engine's light");
    }
    rig.lab.close();
    assertEquals(
        ColourVision.RED_GREEN, rig.lab.frame(1280, 720, ColourVision.RED_GREEN).colours());
  }

  @Test
  @Krav({"FX_R18.07", "FX_R01.07"})
  void aTuningFileFromTheEndOfWaveOneStillStartsTheLab() throws IOException {
    String old;
    try (var in = LabSessionTest.class.getResourceAsStream("/tuning-v1.json")) {
      old = new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
    assertTrue(old.contains("\"formatVersion\" : 1") && !old.contains("softCap"));
    Rig rig = new Rig(new Files2().with(LabSession.TUNING_FILE, old));
    assertFalse(rig.lab.stopped(), String.join(" ", rig.lab.failureLines()));
    rig.frames(30);
    rig.press(Control.PANEL_TOGGLE);
    assertEquals(450.0, rig.shown("speed.softCap"), 0.0, "the value the migration gives");
  }

  @Test
  @Krav("FX_R19.05")
  void aClientValueTheGameHasNoMeaningForIsAnErrorThatNamesFileAndValue() {
    String tuning = Files2.shipped(LabSession.TUNING_FILE);
    String[][] bad = {
      {"\"assist.pathSeconds\" : 6", "\"assist.pathSeconds\" : 0", "assist.pathSeconds"},
      {"\"camera.maxView\" : 2400", "\"camera.maxView\" : 0", "camera.maxView"},
      {"\"blast.push\" : 300", "\"blast.push\" : -5", "blast.push"},
      {"\"exhaust.rate\" : 240", "\"exhaust.rate\" : -1", "exhaust.rate"},
    };
    for (String[] change : bad) {
      assertTrue(tuning.contains(change[0]), change[0]);
      Rig rig =
          new Rig(new Files2().with(LabSession.TUNING_FILE, tuning.replace(change[0], change[1])));
      assertTrue(rig.lab.stopped(), change[2]);
      String problem = rig.lab.failureLines().get(1);
      assertTrue(problem.startsWith("data/tuning.json: values." + change[2] + ": "), problem);
      rig.frames(10);
      assertEquals(List.of(), rig.lab.scene(1280, 720).shapes());
    }
  }

  @Test
  void theReadoutSaysWhenTheShipHasLanded() {
    Rig rig = shipped();
    rig.frames(30);
    assertTrue(rig.lab.statusLines().get(0).endsWith("LANDAT"), rig.lab.statusLines().get(0));
    rig.lab.controls().set(Control.THRUST, true);
    rig.frames(30);
    assertFalse(rig.lab.statusLines().get(0).contains("LANDAT"), rig.lab.statusLines().get(0));
  }

  /** A level with a bonus-giving giant, the ship 6000 e to its left and 1100 e above its line. */
  private static String slingLevel() {
    return "{ \"formatVersion\" : 2, \"name\" : \"Slunga\", \"width\" : 40000, \"height\" : 40000,"
        + " \"walls\" : [],"
        + " \"bodies\" : [ { \"id\" : \"jätten\", \"x\" : 20000, \"y\" : 20000, \"radius\" : 500,"
        + " \"surfaceGravity\" : 250, \"falloff\" : 2, \"range\" : 4000, \"orbit\" : null,"
        + " \"slingBonus\" : 0.15 } ],"
        + " \"freeBodies\" : [],"
        + " \"spawns\" : [ { \"x\" : 14000, \"y\" : 21100, \"headingDegrees\" : 0 } ] }";
  }

  @Test
  void aSlingshotBonusIsSaidInWordsOnTheScreenForAFewSeconds() {
    Rig rig = new Rig(new Files2().with(LabSession.LEVEL_FILE, slingLevel()));
    assertFalse(rig.lab.stopped(), String.join(" ", rig.lab.failureLines()));
    assertEquals("", rig.lab.statusLines().get(4), "nothing to tell at the start");
    // 1.25 s of thrust, then coast around the giant.
    rig.lab.controls().set(Control.THRUST, true);
    rig.frames(75);
    rig.lab.controls().set(Control.THRUST, false);
    String told = "";
    int framesShown = 0;
    for (int frame = 0; frame < 60 * 60; frame++) {
      rig.lab.frame(FRAME);
      String notice = rig.lab.statusLines().get(4);
      if (!notice.isEmpty()) {
        told = notice;
        framesShown++;
      }
    }
    assertTrue(told.matches("SLUNGA  \\+\\d+ e/s  \\(jätten\\)"), "the notice: '" + told + "'");
    assertTrue(framesShown > 200 && framesShown < 260, "shown for four seconds: " + framesShown);
  }

  @Test
  @Krav("FX_R08.10")
  void theRingComesBelowTwelvePixelsAndTheShipIsNeverDrawnShorterThanSix() {
    // The ship is 12 e long. The player's own zoom is the only thing changed between the cases;
    // out in open space, 2000 e straight up from the planet, the camera's own view is the open
    // one of the shipped values: 300 e and its margin, 345 e from the middle to the edge.
    Rig rig = shipped();
    // The row is chosen first, on the ground, so that how long it takes to reach it in the panel
    // does not change where the ship is when the notches begin.
    rig.press(Control.PANEL_TOGGLE);
    rig.select("camera.zoom");
    rig.lab.controls().set(Control.THRUST, true);
    rig.frames(120);
    rig.lab.controls().set(Control.THRUST, false);
    for (int i = 0; i < 40 && rig.lab.view().ship(0).y() < 4306 + 2200; i++) {
      rig.frames(30);
    }
    assertTrue(rig.lab.view().ship(0).y() >= 4306 + 2200, "out in open space");
    // Begin zoomed well in, where the ship is large, and go out notch by notch.
    for (int notch = 0; notch < 25; notch++) {
      rig.press(Control.PANEL_MORE);
    }
    double previous = Double.NaN;
    boolean sawRing = false;
    boolean sawNoRing = false;
    for (int notch = 0; notch < 60; notch++) {
      DrawList list = rig.lab.scene(1280, 720);
      double length = shipLength(list);
      boolean ring = shipColoured(list).size() == 3;
      // The longest distance between two points of the outline is a little more than its length
      // along the nose; what matters is where the ring comes and goes.
      assertTrue(length >= 6.0 - 1e-3, "never shorter than six pixels: " + length);
      double trueLength = 12 * pixelsPerUnit(list);
      assertEquals(trueLength < 12.0, ring, "ring at " + trueLength + " pixels");
      sawRing |= ring;
      sawNoRing |= !ring;
      if (!Double.isNaN(previous)) {
        // At the floor of six pixels the size is fixed and only rounding varies.
        assertTrue(
            length <= previous + 1e-3,
            "smaller with each notch out: " + previous + " -> " + length);
      }
      previous = length;
      rig.press(Control.PANEL_LESS);
    }
    assertTrue(sawRing && sawNoRing, "both sides of the limit were seen");
  }

  /** How many pixels a world unit is drawn as, read from the stone's circle of radius 14. */
  private static double pixelsPerUnit(DrawList list) {
    for (DrawList.Shape shape : list.shapes()) {
      if (shape instanceof DrawList.Disc disc && disc.colour() == Palette.WHITE) {
        return disc.radius() / 14.0;
      }
    }
    throw new AssertionError("the stone is not in the scene");
  }

  @Test
  @Krav("FX_R16.02")
  void theArrowsAreAsLongAsTheSpeedAndThePullAreLarge() {
    Rig rig = shipped();
    rig.lab.controls().set(Control.THRUST, true);
    rig.frames(20);
    rig.lab.controls().set(Control.THRUST, false);
    rig.frames(5);
    var ship = rig.lab.view().ship(0);
    double pull = rig.lab.view().gravityAt(ship.x(), ship.y()).length();
    double speedArrow = Double.NaN;
    double pullArrow = Double.NaN;
    for (DrawList.Shape shape : rig.lab.scene(1280, 720).shapes()) {
      if (shape instanceof DrawList.Polyline line && !line.closed() && line.size() == 5) {
        double length = Math.hypot(line.x(1) - line.x(0), line.y(1) - line.y(0));
        if (line.colour() == Palette.WHITE) {
          speedArrow = length;
        } else if (line.colour() == Palette.SOLID) {
          pullArrow = length;
        }
      }
    }
    // 0.2 pixels per e/s and 0.6 per e/s², on the reference screen.
    assertEquals(0.2 * ship.speed(), speedArrow, 0.05, "speed " + ship.speed());
    assertEquals(0.6 * pull, pullArrow, 0.05, "pull " + pull);
    // On a screen twice as dense both are twice as many pixels.
    for (DrawList.Shape shape : rig.lab.scene(2560, 1440).shapes()) {
      if (shape instanceof DrawList.Polyline line
          && !line.closed()
          && line.size() == 5
          && line.colour() == Palette.SOLID) {
        assertEquals(2 * 0.6 * pull, Math.hypot(line.x(1) - line.x(0), line.y(1) - line.y(0)), 0.1);
      }
    }
  }

  @Test
  @Krav("FX_R08.06")
  void withTheShippedValuesTheCameraShowsMoreAtFlyingSpeedsThanWhenSlow() {
    // One flight: straight up and away from the planet at about 400 e/s, then braked to a crawl
    // out in open space. The stone's circle shows how large things are drawn.
    Rig rig = shipped();
    rig.lab.controls().set(Control.THRUST, true);
    rig.frames(130);
    rig.lab.controls().set(Control.THRUST, false);
    for (int i = 0; i < 600 && rig.lab.view().ship(0).y() < 4306 + 1800; i++) {
      rig.frames(1);
    }
    assertTrue(rig.lab.view().ship(0).y() >= 4306 + 1800, "out of the planet's reach");
    rig.frames(30);
    double fastSpeed = rig.lab.view().ship(0).speed();
    double fast = pixelsPerUnit(rig.lab.scene(1280, 720));
    assertTrue(fastSpeed > 300, "flying fast: " + fastSpeed);
    // Brake: nose against the motion, engine on, until slow.
    rig.lab.controls().set(Control.RETRO, true);
    rig.frames(40);
    rig.lab.controls().set(Control.THRUST, true);
    for (int i = 0; i < 600 && rig.lab.view().ship(0).speed() > 40; i++) {
      rig.frames(1);
    }
    rig.lab.controls().set(Control.THRUST, false);
    rig.lab.controls().set(Control.RETRO, false);
    double slowSpeed = rig.lab.view().ship(0).speed();
    assertTrue(slowSpeed <= 45, "braked: " + slowSpeed);
    // A zoom in takes two seconds.
    rig.frames(180);
    double slow = pixelsPerUnit(rig.lab.scene(1280, 720));
    assertTrue(fast < slow * 0.8, "more is shown at speed: " + slow + " slow, " + fast + " fast");
  }
}
