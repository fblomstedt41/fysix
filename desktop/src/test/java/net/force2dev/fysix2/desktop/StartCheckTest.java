package net.force2dev.fysix2.desktop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.logging.Level;
import org.junit.jupiter.api.Test;

/**
 * The start check that the build runs on the packaged game: it passes when the main menu is drawn
 * within FX_R19.04's 5 s of the program's start and nothing is logged as an error.
 */
class StartCheckTest {

  private static final double FRAME = 1.0 / 60;

  /** Frames with the menu drawn until the check is done; at most a few seconds' worth. */
  private static int framesUntilDone(StartCheck check, double started) {
    double since = started;
    for (int frame = 1; frame < 1000; frame++) {
      since += FRAME;
      if (check.frame(true, since, FRAME)) {
        return frame;
      }
    }
    return -1;
  }

  @Test
  void theCheckIsAskedForByItsArgumentWithTheReportFile() {
    assertEquals(
        Path.of("out/report.md"),
        StartCheck.reportFile(new String[] {"--start-check", "out/report.md"}));
    assertNull(StartCheck.reportFile(new String[] {}));
    assertNull(StartCheck.reportFile(new String[] {"--start-check"}));
  }

  @Test
  void aMenuDrawnWithinFiveSecondsWithNothingLoggedAsAnErrorPasses() {
    StartCheck check = new StartCheck();
    check.logged(Level.WARNING, "a warning is reported but does not fail the check");
    for (double since = 0.5; since < 2.0; since += FRAME) {
      assertFalse(check.frame(false, since, FRAME));
    }
    int frames = framesUntilDone(check, 2.0);
    // The menu stays on the screen for a second before the check ends the program.
    assertTrue(frames >= 60 && frames <= 62, "frames with the menu: " + frames);
    assertTrue(check.passed(), check.report());
    assertTrue(check.report().contains("2.02 s"), check.report());
    assertTrue(check.report().contains("a warning is reported"), check.report());
  }

  @Test
  void aMenuDrawnLaterThanFiveSecondsFails() {
    StartCheck check = new StartCheck();
    framesUntilDone(check, 5.5);
    assertFalse(check.passed(), check.report());
  }

  @Test
  void anErrorLoggedFailsTheCheck() {
    StartCheck check = new StartCheck();
    check.logged(Level.SEVERE, "the sounds could not be read");
    framesUntilDone(check, 1.0);
    assertFalse(check.passed(), check.report());
    assertTrue(check.report().contains("the sounds could not be read"), check.report());
  }

  @Test
  void aMenuNeverDrawnEndsTheCheckAndFailsIt() {
    StartCheck check = new StartCheck();
    double since = 0;
    boolean done = false;
    while (!done && since < 120) {
      since += FRAME;
      done = check.frame(false, since, FRAME);
    }
    assertTrue(done, "the check gave up");
    assertTrue(since <= StartCheck.GIVE_UP_SECONDS + 1, "gave up after " + since + " s");
    assertFalse(check.passed(), check.report());
    assertTrue(check.report().contains("never drawn"), check.report());
  }
}
