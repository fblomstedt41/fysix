package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.force2dev.fysix2.clientcore.internal.AudioDirector;
import net.force2dev.fysix2.clientcore.internal.ClientTuning;
import net.force2dev.fysix2.clientcore.internal.LabTuning;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The camera's last values follow {@code data/tuning.json}, not numbers in the code (FX_R01.07,
 * docs/adr/0137): a copy of the file with a value changed changes what is shown.
 */
class CameraValuesInDataTest {

  private static TuningSet shipped() {
    Path file = Path.of(System.getProperty("fysix.assets")).resolve("data/tuning.json");
    try (InputStream in = Files.newInputStream(file)) {
      return Formats.readTuning(in, "data/tuning.json");
    } catch (IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
  }

  @Test
  @Krav("FX_R01.07")
  void theSharedCameraLeavesAsMuchRoomRoundTheShipsAsTheFileSays() {
    GameViewTest.Duel asShipped =
        new GameViewTest.Duel(
            GameViewTest.stillSpace(), "modern", 2, GameViewTest.split(false), shipped());
    GameViewTest.Duel roomier =
        new GameViewTest.Duel(
            GameViewTest.stillSpace(),
            "modern",
            2,
            GameViewTest.split(false),
            shipped().with("camera.sharedMargin", 2.4));
    // Before the first frame the shared camera asks for the ships' spread with the margin.
    double usual = asShipped.view.sharedHalf(asShipped.sim.view());
    assertEquals(2 * usual, roomier.view.sharedHalf(roomier.sim.view()), 1e-9 * usual);
  }

  @Test
  @Krav("FX_R01.07")
  void theZoomKeysZoomAsFastAsTheFileSaysInTheGameAndInTheLab() {
    GameViewTest.Duel asShipped =
        new GameViewTest.Duel("tvillingarna", "modern", 2, InputMapperTest.shipped(), shipped());
    GameViewTest.Duel slower =
        new GameViewTest.Duel(
            "tvillingarna",
            "modern",
            2,
            InputMapperTest.shipped(),
            shipped().with("camera.zoomKeySeconds", 1.2));
    for (GameViewTest.Duel duel : List.of(asShipped, slower)) {
      duel.input.keyDown("L");
      duel.frames(36);
    }
    assertEquals(2.0, asShipped.view.factor(0), 0.01, "0.6 s of zooming in doubles the zoom");
    assertEquals(Math.sqrt(2), slower.view.factor(0), 0.01, "at 1.2 s, 0.6 s gives a half step");
    LabTuning lab = new LabTuning(shipped(), System.getLogger("t"));
    LabTuning slowerLab =
        new LabTuning(shipped().with("camera.zoomKeySeconds", 1.2), System.getLogger("t"));
    lab.zoom(1, 0.6);
    slowerLab.zoom(1, 0.6);
    assertEquals(2.0, lab.client().cameraZoom(), 1e-9, "the lab's zoom keys as shipped");
    assertEquals(Math.sqrt(2), slowerLab.client().cameraZoom(), 1e-9, "and slower");
  }

  @Test
  @Krav("FX_R01.07")
  void theClassicRulesFixedViewIsTheFilesMultipleOfTheOpenView() {
    GameViewTest.Duel asShipped =
        new GameViewTest.Duel("tvillingarna", "klassisk", 2, InputMapperTest.shipped(), shipped());
    GameViewTest.Duel wider =
        new GameViewTest.Duel(
            "tvillingarna",
            "klassisk",
            2,
            InputMapperTest.shipped(),
            shipped().with("camera.classicFactor", 3));
    asShipped.frames(30);
    wider.frames(30);
    assertEquals(600.0, asShipped.view.half(0), "twice the open view of 300");
    assertEquals(900.0, wider.view.half(0), "three times");
  }

  @Test
  @Krav("FX_R01.07")
  void anExplosionShakesACameraAsFarBeyondItsViewAsTheFileSays() {
    double[] shakes = new double[3];
    TuningSet[] tunings = {shipped(), shipped().with("shake.fadeViews", 4), shipped()};
    for (int k = 0; k < 3; k++) {
      GameViewTest.Duel duel =
          new GameViewTest.Duel(
              GameViewTest.stillSpace(), "modern", 2, GameViewTest.split(false), tunings[k]);
      duel.frames(2);
      AudioDirector.Listener camera = duel.view.listeners(duel.sim.view()).get(0);
      // Three half widths out to the right, or, the last, in the middle of the view.
      double x = k < 2 ? camera.x() + 3 * camera.halfWidth() : camera.x();
      GameViewTest.explode(duel, x, camera.y(), 2000);
      shakes[k] = duel.view.shake(0);
    }
    assertEquals(0, shakes[0], "as shipped, nothing at three half widths");
    assertTrue(shakes[2] > 0, "an explosion in the view shakes it");
    // Fading over four half widths beyond the view, two half widths beyond it is half.
    assertEquals(0.5 * shakes[2], shakes[1], 1e-9 * shakes[2]);
  }

  @Test
  @Krav("FX_R01.07")
  void theCamerasValuesMustBeInTheFileAndGreaterThanZero() {
    for (String name :
        List.of(
            "camera.sharedMargin",
            "camera.zoomKeySeconds",
            "camera.classicFactor",
            "shake.fadeViews",
            "camera.ownMargin",
            "camera.wallViewPerFree")) {
      assertTrue(ClientTuning.names().contains(name), name);
      assertFalse(ClientTuning.problem(name, 0).isEmpty(), name + " at zero");
      java.util.Map<String, Double> values = new java.util.LinkedHashMap<>(shipped().values());
      values.remove(name);
      FormatException error =
          org.junit.jupiter.api.Assertions.assertThrows(
              FormatException.class,
              () -> ClientTuning.check(new TuningSet(10, values), "data/tuning.json"));
      assertTrue(error.getMessage().contains(name + ": the value is missing"), error.getMessage());
    }
  }
}
