package net.force2dev.fysix2.desktop;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicLong;
import net.force2dev.fysix2.clientcore.api.FrameTimer;
import net.force2dev.fysix2.clientcore.api.LabSession;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** What the window program measures in the flight lab. */
class LabModeTest {

  @Test
  @Krav("FX_R18.16")
  void theTimeDrawingAFrameTakesIsMeasuredAndShown() {
    Path assets = Path.of(System.getProperty("user.dir")).getParent().resolve("assets");
    LabSession lab =
        LabSession.open(
            path -> {
              try {
                return Files.readAllBytes(assets.resolve(path));
              } catch (IOException e) {
                return null;
              }
            },
            new LabSession.Environment(
                "test", System::nanoTime, System.getLogger("t"), f -> {}, "sv"));
    // The clock moves 4 ms while each frame is drawn, and not otherwise.
    AtomicLong clock = new AtomicLong();
    FrameTimer timer = new FrameTimer(clock::get);
    for (int f = 0; f < 30; f++) {
      lab.frame(1.0 / 60);
      LabMode.drawTimed(lab, timer, 60, () -> clock.addAndGet(4_000_000));
    }
    String status = String.join("\n", lab.statusLines());
    assertTrue(status.contains("60 bilder/s"), status);
    assertTrue(status.contains("ritning 4.00 ms"), status);
    lab.close();
  }
}
