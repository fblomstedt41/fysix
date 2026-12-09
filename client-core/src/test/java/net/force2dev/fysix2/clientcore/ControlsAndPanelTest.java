package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.Control;
import net.force2dev.fysix2.clientcore.api.Controls;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.internal.CameraState;
import net.force2dev.fysix2.clientcore.internal.ClientTuning;
import net.force2dev.fysix2.clientcore.internal.LabHud;
import net.force2dev.fysix2.clientcore.internal.Particles;
import net.force2dev.fysix2.clientcore.internal.Starfield;
import net.force2dev.fysix2.clientcore.internal.TuningPanel;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

class ControlsAndPanelTest {

  /** The lab's screen in the game's first language. */
  private static final net.force2dev.fysix2.clientcore.internal.Texts SWEDISH =
      ClientFixtures.texts("sv");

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
    assertEquals(ClientFixtures.tuning().values().size(), panel.size());
    assertEquals("ship.radius", panel.name(0));
    panel.down();
    assertEquals("ship.thrustAccel", panel.name(panel.selected()));
    assertEquals(new TuningPanel.Change("ship.thrustAccel", 210.0), panel.adjust(1));
    assertEquals(210.0, panel.value(1));
    assertEquals(new TuningPanel.Change("ship.thrustAccel", 200.0), panel.adjust(-1));
    panel.up();
    panel.up();
    assertEquals(panel.size() - 1, panel.selected(), "the selection wraps around");
    panel.down();
    assertEquals(0, panel.selected());
  }

  @Test
  @Krav("FX_R16.11")
  void aNotchIsFivePercentSoASmallValueCanBeTunedAndNeverReachesZero() {
    TuningPanel panel = new TuningPanel(ClientFixtures.tuning().with("ship.radius", 0.05));
    assertEquals(0.0525, panel.adjust(1).value(), 1e-12);
    assertEquals(0.05, panel.adjust(-1).value(), 1e-12);
    double value = 0.05;
    for (int i = 0; i < 400; i++) {
      double next = panel.adjust(-1).value();
      assertTrue(next > 0 && next < value, "from " + value + " to " + next);
      value = next;
    }
  }

  @Test
  @Krav("FX_R16.11")
  void aValueTakenOnlyAsAWholeNumberMovesByOneANotch() {
    // The most crystals a ship carries is whole (docs/adr/0088): five percent of three is no step.
    TuningPanel panel = new TuningPanel(ClientFixtures.tuning(), "collect.carry"::equals);
    for (int i = 0;
        i < panel.size() && !panel.name(panel.selected()).equals("collect.carry");
        i++) {
      panel.down();
    }
    assertEquals(new TuningPanel.Change("collect.carry", 4.0), panel.adjust(1));
    assertEquals(new TuningPanel.Change("collect.carry", 3.0), panel.adjust(-1));
    assertEquals(new TuningPanel.Change("collect.carry", 2.0), panel.adjust(-1));
    // It stops at one, and as many notches up as down give it back.
    for (int i = 0; i < 5; i++) {
      assertEquals(1.0, panel.adjust(-1).value());
    }
    for (int i = 0; i < 6; i++) {
      panel.adjust(1);
    }
    assertEquals(3.0, panel.value(panel.selected()));
  }

  @Test
  @Krav("FX_R16.11")
  void aValueThatIsZeroCanBeRaisedAndPutBack() {
    TuningPanel panel = new TuningPanel(ClientFixtures.tuning().with("ship.radius", 0.0));
    assertEquals(0.0, panel.adjust(-1).value(), 0.0, "zero is the floor");
    assertEquals(0.01, panel.adjust(1).value(), 0.0);
    assertEquals(0.0105, panel.adjust(1).value(), 1e-12);
    panel.adjust(-1);
    assertEquals(0.0, panel.adjust(-1).value(), 0.0);
  }

  @Test
  @Krav({"FX_R16.11", "FX_R18.16"})
  void theReadoutShowsFrameRateStepTimeAndObjectCounts() {
    Simulation sim = ClientFixtures.simulation();
    List<String> lines =
        LabHud.status(
            sim.view(), new Particles(10, 1), new LabHud.Timing(59.6, 0.0123, 1.5), SWEDISH);
    String all = String.join("\n", lines);
    assertTrue(all.contains(" 60 bilder/s"), all);
    assertTrue(all.contains("steg 0.012 ms"), all);
    assertTrue(all.contains("ritning 1.50 ms"), all);
    assertTrue(all.contains("skepp 1   fria föremål 1   kroppar 1   partiklar 0"), all);
    assertTrue(all.contains("gravitation    7.2 e/s²"), all);
    TuningPanel tuningPanel = new TuningPanel(ClientFixtures.tuning());
    // The panel shows a window of rows: a line for what is above, 24 values, a line for what is
    // below.
    List<String> names = LabHud.panel(tuningPanel, SWEDISH);
    List<String> values = LabHud.panelValues(tuningPanel);
    assertEquals(LabHud.PANEL_ROWS + 2, names.size());
    assertEquals(names.size(), values.size());
    assertEquals("", names.get(0), "nothing above the first row");
    assertEquals("> ship.radius", names.get(1));
    assertEquals("   ship.thrustAccel", names.get(2));
    assertEquals("200.000", values.get(2));
    // Every value: 24 in the window and the rest below it.
    int below = tuningPanel.size() - LabHud.PANEL_ROWS;
    assertEquals(ClientFixtures.tuning().values().size(), tuningPanel.size());
    assertEquals("   (" + below + " till nedanför)", names.get(names.size() - 1));
    // Moving the selection down scrolls the window so that the selected row stays in it.
    int last = tuningPanel.size() - 1;
    for (int i = 0; i < last; i++) {
      tuningPanel.down();
    }
    names = LabHud.panel(tuningPanel, SWEDISH);
    assertEquals(LabHud.PANEL_ROWS + 2, names.size());
    assertEquals(
        "> " + tuningPanel.name(last),
        names.get(LabHud.PANEL_ROWS),
        "the window ends at the last row");
    assertEquals("   (" + below + " till ovanför)", names.get(0));
    assertEquals("", names.get(names.size() - 1));
    int marked = 0;
    for (String line : names) {
      marked += line.startsWith("> ") ? 1 : 0;
    }
    assertEquals(1, marked);
  }

  @Test
  @Krav("FX_R18.16")
  void theMeasurementsCanBeWrittenToTheLogAsOneLine() {
    Simulation sim = ClientFixtures.simulation();
    ClientFixtures.Kept log = new ClientFixtures.Kept();
    LabHud.log(
        log, sim.view(), new Particles(10, 1), new LabHud.Timing(59.6, 0.0123, 1.5), SWEDISH);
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
    assertTrue(
        found(here, there, -1, 0) > here.shapes().size() * 0.8,
        found(here, there, -1, 0) + " of " + here.shapes().size());
    // And moving it 100 e up shifts them as much downward.
    DrawList above = new DrawList();
    Starfield.draw(new CameraState(50_000, 50_100, 1), 1280, 720, above);
    assertTrue(
        found(here, above, 0, -1) > here.shapes().size() * 0.8,
        found(here, above, 0, -1) + " of " + here.shapes().size());
    assertTrue(found(here, above, -1, 0) < here.shapes().size() * 0.2, "not sideways this time");
  }

  /** How many stars of one view are found again in another, shifted by their layer's parallax. */
  private static int found(DrawList from, DrawList to, int directionX, int directionY) {
    int matched = 0;
    for (DrawList.Shape shape : from.shapes()) {
      DrawList.Dot star = (DrawList.Dot) shape;
      float shift = star.size() == 1f ? 8f : star.size() == 1.5f ? 20f : 45f;
      for (DrawList.Shape other : to.shapes()) {
        DrawList.Dot moved = (DrawList.Dot) other;
        if (moved.size() == star.size()
            && Math.abs(moved.x() - (star.x() + directionX * shift)) < 0.01
            && Math.abs(moved.y() - (star.y() + directionY * shift)) < 0.01) {
          matched++;
          break;
        }
      }
    }
    return matched;
  }

  @Test
  @Krav("FX_R02.15")
  void theRetroControlPointsTheShipAgainstItsDirectionOfTravel() {
    Simulation sim = ClientFixtures.simulation();
    // Get the ship moving right, then hold the retro control with the engine off.
    ClientFixtures.step(sim, 120, new PlayerInput(0f, 1f, 0, Float.NaN));
    Controls controls = new Controls();
    controls.set(Control.RETRO, true);
    PlayerInput input = controls.inputFor(sim.tick(), sim.view());
    double against = Math.atan2(-sim.view().ship(0).velocityY(), -sim.view().ship(0).velocityX());
    assertEquals((float) against, input.aimAngle(), 0f);
    assertEquals(0f, input.thrust(), 0f);
    // Carried out by the simulation, the nose ends up pointing backward along the motion.
    for (int i = 0; i < 120; i++) {
      ClientFixtures.step(sim, 1, controls.inputFor(sim.tick(), sim.view()));
    }
    double heading = sim.view().ship(0).heading();
    double backward = Math.atan2(-sim.view().ship(0).velocityY(), -sim.view().ship(0).velocityX());
    assertEquals(0.0, Math.IEEEremainder(heading - backward, 2 * Math.PI), 0.02);
    // A turn key overrides it, and a ship that is not moving has nothing to turn against.
    controls.set(Control.TURN_LEFT, true);
    assertFalse(controls.inputFor(sim.tick(), sim.view()).hasAim());
    controls.set(Control.TURN_LEFT, false);
    Simulation still = ClientFixtures.simulation();
    assertFalse(new Controls().inputFor(0, still.view()).hasAim());
  }
}
