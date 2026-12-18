package net.force2dev.fysix2.client.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * The editor's window as libGDX lays it out (docs/adr/0074, addendum 2026-12-03): the render probe
 * lays each of its editor windows out in the window the game opens with and in the smallest one,
 * asks the window which of its widgets pass the property panel's right edge or the window's, and
 * writes the answer to {@code layout.txt}. Nothing may be cut. It measures the widgets' places; it
 * does not look at the picture, and it covers the pages the probe opens: a body's properties, a
 * goal of the mission tool, the campaign tool on the shipped campaign and on one of forty missions
 * with long file names, and the ship tool's page of a class started from the bomber.
 */
@Tag("render")
class EditorLayoutRenderTest {

  private static List<String> report() {
    String dir = System.getProperty("fysix.renderDir");
    assertTrue(dir != null, "system property fysix.renderDir is not set; run ./gradlew renderTest");
    Path file = Path.of(dir).resolve(RenderProbe.LAYOUT_REPORT);
    assertTrue(Files.exists(file), "the render probe did not write " + file);
    try {
      return Files.readAllLines(file).stream().filter(line -> !line.isBlank()).toList();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  @Test
  @Krav("FX_R11.19")
  void noWidgetOfTheEditorsPagesIsCutAtThePanelsEdgeOrTheWindowsInEitherWindow() {
    List<String> report = report();
    List<String> cut =
        report.stream().filter(line -> !line.endsWith(RenderProbe.NOTHING_CUT)).toList();
    assertEquals(List.of(), cut.subList(0, Math.min(cut.size(), 20)), cut.size() + " cut");
    for (String page :
        List.of(
            "Egenskaper: lillmånen (kropp)",
            "Uppdrag: Övningen",
            "Kampanj: Stjärnvägen",
            "Kampanj: En lång kampanj",
            "Skepp: mitt-skepp")) {
      for (String window : List.of(" in 1280 by 720", " in 1024 by 640")) {
        assertTrue(
            report.contains(page + window + RenderProbe.NOTHING_CUT),
            "measured: " + page + window + " in " + report);
      }
    }
  }
}
