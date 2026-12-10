package net.force2dev.fysix2.desktop;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import java.lang.System.Logger;
import java.util.function.Consumer;
import net.force2dev.fysix2.client.gdx.render.DrawListPainter;
import net.force2dev.fysix2.client.gdx.render.LabInterface;
import net.force2dev.fysix2.client.gdx.render.RenderPipeline;
import net.force2dev.fysix2.client.gdx.render.TextPainter;
import net.force2dev.fysix2.clientcore.api.ColourVision;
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

  private final DrawListPainter painter = new DrawListPainter();
  private final FrameTimer drawTimer = new FrameTimer(System::nanoTime);
  private final TextPainter text;
  private final LabSession lab;
  private RenderPipeline pipeline;

  /** The colours for the player's colour vision (FX_R16.10). */
  private final ColourVision colours;

  private int width;
  private int height;

  LabMode(
      TextPainter text,
      Consumer<LabSession.Flight> flights,
      String language,
      ColourVision colours) {
    this.text = text;
    this.colours = colours;
    this.lab =
        LabSession.open(
            LabMode::read,
            new LabSession.Environment(
                Version.current(), System::nanoTime, LOG, flights, language));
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
    drawTimed(
        lab,
        drawTimer,
        Gdx.graphics.getFramesPerSecond(),
        () -> {
          painter.show(lab.scene(width, height));
          FrameContext frame = lab.frame(width, height);
          // The lab is drawn in the colours for the player's colour vision too (FX_R16.10).
          pipeline.render(
              new FrameContext(
                  width, height, frame.rings(), frame.lights(), frame.glow(), colours));
          pipeline.present(width, height, this::drawInterface);
        });
    return true;
  }

  /**
   * Draws a frame and tells the lab how long drawing takes, so that it shows and logs it with the
   * frame rate (FX_R18.16).
   *
   * @param lab the lab
   * @param timer measures the drawing
   * @param framesPerSecond the frame rate the window reports
   * @param draw draws the frame
   */
  static void drawTimed(LabSession lab, FrameTimer timer, double framesPerSecond, Runnable draw) {
    timer.begin();
    draw.run();
    timer.end();
    lab.measured(framesPerSecond, timer.meanMillis());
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
          lab.panelHelp(),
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
