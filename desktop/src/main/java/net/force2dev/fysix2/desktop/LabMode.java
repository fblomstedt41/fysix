package net.force2dev.fysix2.desktop;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import java.lang.System.Logger;
import java.util.function.Consumer;
import net.force2dev.fysix2.client.gdx.render.DrawListPainter;
import net.force2dev.fysix2.client.gdx.render.LabInterface;
import net.force2dev.fysix2.client.gdx.render.RenderPipeline;
import net.force2dev.fysix2.client.gdx.render.TextPainter;
import net.force2dev.fysix2.clientcore.api.Control;
import net.force2dev.fysix2.clientcore.api.Controls;
import net.force2dev.fysix2.clientcore.api.FrameContext;
import net.force2dev.fysix2.clientcore.api.FrameTimer;
import net.force2dev.fysix2.clientcore.api.LabSession;

/**
 * The flight lab inside the game's window, reached from the main menu. Only wiring lives here: keys
 * are read into the lab's controls, the lab is carried forward by the time of each frame, and what
 * it returns is drawn. Everything the lab decides is in {@link LabSession}.
 */
final class LabMode {

  private static final Logger LOG = System.getLogger(LabMode.class.getName());

  /** Written into recordings; replaced by the package version in wave W9. */
  static final String BUILD = "w3-dev";

  private final DrawListPainter painter = new DrawListPainter();
  private final FrameTimer drawTimer = new FrameTimer(System::nanoTime);
  private final TextPainter text;
  private final LabSession lab;
  private RenderPipeline pipeline;
  private int width;
  private int height;

  LabMode(TextPainter text, Consumer<LabSession.Flight> flights) {
    this.text = text;
    this.lab =
        LabSession.open(
            LabMode::read, new LabSession.Environment(BUILD, System::nanoTime, LOG, flights));
  }

  @SuppressWarnings("ReturnsNullCollection") // LabSession.Assets: null means no such file.
  static byte[] read(String path) {
    FileHandle file = Gdx.files.internal(path);
    return file.exists() ? file.readBytes() : null;
  }

  void resize(int newWidth, int newHeight) {
    if (newWidth <= 0 || newHeight <= 0) {
      return;
    }
    if (pipeline != null) {
      pipeline.dispose();
    }
    width = newWidth;
    height = newHeight;
    pipeline = RenderPipeline.standard(width, height, painter);
  }

  /**
   * Runs one frame of the lab.
   *
   * @return false when the player left the lab
   */
  boolean render() {
    Controls controls = lab.controls();
    Keys.read(controls);
    if (controls.takePress(Control.QUIT)) {
      return false;
    }
    if (controls.takePress(Control.FULLSCREEN)) {
      Window.toggleFullscreen();
    }
    if (pipeline == null) {
      return true;
    }
    lab.frame(Gdx.graphics.getDeltaTime());
    drawTimer.begin();
    painter.show(lab.scene(width, height));
    pipeline.render(new FrameContext(width, height, lab.rings(width, height)));
    pipeline.present(width, height, this::drawInterface);
    drawTimer.end();
    lab.measured(Gdx.graphics.getFramesPerSecond(), drawTimer.meanMillis());
    return true;
  }

  private void drawInterface(int targetWidth, int targetHeight) {
    if (lab.stopped()) {
      LabInterface.paintFailure(text, targetWidth, targetHeight, lab.failureLines());
    } else {
      LabInterface.paint(
          text,
          targetWidth,
          targetHeight,
          lab.statusLines(),
          lab.panelNames(),
          lab.panelValues(),
          lab.help());
    }
  }

  /** Ends the flight in progress and frees the pipeline. */
  void dispose() {
    lab.close();
    if (pipeline != null) {
      pipeline.dispose();
    }
  }
}
