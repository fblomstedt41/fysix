package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import net.force2dev.fysix2.clientcore.api.CameraState;
import net.force2dev.fysix2.clientcore.api.ClientTuning;
import net.force2dev.fysix2.clientcore.api.Control;
import net.force2dev.fysix2.clientcore.api.Controls;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.LabHud;
import net.force2dev.fysix2.clientcore.api.Particles;
import net.force2dev.fysix2.clientcore.api.Starfield;
import net.force2dev.fysix2.clientcore.api.TuningPanel;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

class ControlsAndPanelTest {

  @Test
  @Krav("FX_R02.14")
  void aOneOffControlActsOncePerPressHoweverLongItIsHeld() {
    Controls controls = new Controls();
    controls.set(Control.PANEL_TOGGLE, true);
    assertTrue(controls.takePress(Control.PANEL_TOGGLE));
    for (int frame = 0; frame < 100; frame++) {
      controls.set(Control.PANEL_TOGGLE, true);
      assertFalse(controls.takePress(Control.PANEL_TOGGLE), "still held: not a new press");
    }
    controls.set(Control.PANEL_TOGGLE, false);
    controls.set(Control.PANEL_TOGGLE, true);
    assertTrue(controls.takePress(Control.PANEL_TOGGLE), "released and pressed again");
  }

  @Test
  void flyingControlsActForAsLongAsTheyAreHeld() {
    Controls controls = new Controls();
    assertEquals(PlayerInput.NONE, controls.inputFor(0, null));
    controls.set(Control.TURN_RIGHT, true);
    controls.set(Control.THRUST, true);
    assertEquals(new PlayerInput(1f, 1f, 0, Float.NaN), controls.inputFor(1, null));
    assertEquals(new PlayerInput(1f, 1f, 0, Float.NaN), controls.inputFor(2, null));
    controls.set(Control.TURN_LEFT, true);
    assertEquals(0f, controls.inputFor(3, null).turn(), "left and right together cancel out");
    controls.set(Control.TURN_RIGHT, false);
    controls.set(Control.THRUST, false);
    assertEquals(new PlayerInput(-1f, 0f, 0, Float.NaN), controls.inputFor(4, null));
  }

  @Test
  @Krav("FX_R16.11")
  void thePanelListsEveryTuningValueAndChangesTheSelectedOne() {
    TuningPanel panel = new TuningPanel(ClientFixtures.tuning());
    assertEquals(20, panel.size());
    assertEquals("ship.radius", panel.name(0));
    panel.down();
    assertEquals("ship.thrustAccel", panel.name(panel.selected()));
    assertEquals(new TuningPanel.Change("ship.thrustAccel", 210.0), panel.adjust(1));
    assertEquals(210.0, panel.value(1));
    assertEquals(new TuningPanel.Change("ship.thrustAccel", 199.5), panel.adjust(-1));
    panel.up();
    panel.up();
    assertEquals(19, panel.selected(), "the selection wraps around");
    panel.down();
    assertEquals(0, panel.selected());
  }

  @Test
  @Krav("FX_R16.11")
  void aValueNearZeroStillMovesByAUsefulNotch() {
    TuningPanel panel = new TuningPanel(ClientFixtures.tuning().with("ship.radius", 0.0));
    assertEquals(0.05, panel.adjust(1).value(), 1e-12);
    assertEquals(0.1, panel.adjust(1).value(), 1e-12);
  }

  @Test
  @Krav({"FX_R16.11", "FX_R18.16"})
  void theReadoutShowsFrameRateStepTimeAndObjectCounts() {
    Simulation sim = ClientFixtures.simulation();
    List<String> lines =
        LabHud.status(sim.view(), new Particles(10, 1), new LabHud.Timing(59.6, 0.0123, 1.5));
    String all = String.join("\n", lines);
    assertTrue(all.contains(" 60 bilder/s"), all);
    assertTrue(all.contains("steg 0.012 ms"), all);
    assertTrue(all.contains("ritning 1.50 ms"), all);
    assertTrue(all.contains("skepp 1   fria föremål 1   kroppar 1   partiklar 0"), all);
    assertTrue(all.contains("gravitation    7.2 e/s²"), all);
    TuningPanel tuningPanel = new TuningPanel(ClientFixtures.tuning());
    assertEquals("> ship.radius", LabHud.panel(tuningPanel).get(0));
    assertEquals("   ship.thrustAccel", LabHud.panel(tuningPanel).get(1));
    assertEquals("200.000", LabHud.panelValues(tuningPanel).get(1));
    assertEquals(tuningPanel.size(), LabHud.panelValues(tuningPanel).size());
  }

  /** A logger that keeps what it is given. */
  private static final class Kept implements System.Logger {
    final List<String> lines = new ArrayList<>();

    @Override
    public String getName() {
      return "kept";
    }

    @Override
    public boolean isLoggable(Level level) {
      return true;
    }

    @Override
    public void log(Level level, ResourceBundle bundle, String message, Throwable thrown) {
      lines.add(level + " " + message);
    }

    @Override
    public void log(Level level, ResourceBundle bundle, String format, Object... params) {
      lines.add(level + " " + format);
    }
  }

  @Test
  @Krav("FX_R18.16")
  void theMeasurementsCanBeWrittenToTheLogAsOneLine() {
    Simulation sim = ClientFixtures.simulation();
    Kept log = new Kept();
    LabHud.log(log, sim.view(), new Particles(10, 1), new LabHud.Timing(59.6, 0.0123, 1.5));
    assertEquals(
        List.of(
            "INFO 60 bilder/s   steg 0.012 ms   ritning 1.50 ms"
                + "   skepp 1   fria föremål 1   kroppar 1   partiklar 0"),
        log.lines);
  }

  @Test
  @Krav("FX_R01.07")
  void clientValuesAreChangedByNameAndOthersAreLeftForTheSimulation() {
    ClientTuning tuning = ClientFixtures.clientTuning();
    assertTrue(tuning.set("camera.zoom", 2.5));
    assertEquals(2.5, tuning.cameraZoom());
    assertFalse(tuning.set("ship.thrustAccel", 300), "not the client's value");
  }

  @Test
  @Krav("FX_R14.09")
  void starsMoveAgainstTheCameraSlowerTheFartherAwayAndAreAlwaysTheSame() {
    DrawList here = new DrawList();
    DrawList there = new DrawList();
    DrawList again = new DrawList();
    Starfield.draw(new CameraState(50_000, 50_000, 1), 1280, 720, here);
    Starfield.draw(new CameraState(50_100, 50_000, 1), 1280, 720, there);
    Starfield.draw(new CameraState(50_000, 50_000, 1), 1280, 720, again);
    assertTrue(here.shapes().size() > 60, "the screen should be sprinkled with stars");
    assertEquals(here.shapes(), again.shapes(), "the same place shows the same stars");
    // Moving the camera 100 e right shifts each layer left by 8, 20 and 45 pixels: every star
    // seen from the first place and still on screen is found again that much to the left.
    int matched = 0;
    for (DrawList.Shape shape : here.shapes()) {
      DrawList.Dot star = (DrawList.Dot) shape;
      float shift = star.size() == 1f ? 8f : star.size() == 1.5f ? 20f : 45f;
      for (DrawList.Shape other : there.shapes()) {
        DrawList.Dot moved = (DrawList.Dot) other;
        if (moved.size() == star.size()
            && Math.abs(moved.x() - (star.x() - shift)) < 0.01
            && Math.abs(moved.y() - star.y()) < 0.01) {
          matched++;
          break;
        }
      }
    }
    assertTrue(matched > here.shapes().size() * 0.8, matched + " of " + here.shapes().size());
  }
}
