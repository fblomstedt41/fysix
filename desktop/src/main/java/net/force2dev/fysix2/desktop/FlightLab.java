package net.force2dev.fysix2.desktop;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import java.lang.System.Logger;
import java.util.List;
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
 * The window of the flight lab. Only wiring lives here: keys are read into the lab's controls, the
 * lab is carried forward by the time of each frame, and what it returns is drawn. Everything the
 * lab decides is in {@link LabSession}.
 */
final class FlightLab extends ApplicationAdapter {

  private static final Logger LOG = System.getLogger(FlightLab.class.getName());

  /** Written into recordings; replaced by the package version in wave W9. */
  private static final String BUILD = "w1-dev";

  private final DrawListPainter painter = new DrawListPainter();
  private final Consumer<LabSession.Flight> flights;
  private final FrameTimer drawTimer = new FrameTimer(System::nanoTime);

  private LabSession lab;
  private RenderPipeline pipeline;
  private TextPainter text;
  private int width;
  private int height;
  private int windowedWidth = 1280;
  private int windowedHeight = 720;

  FlightLab(Consumer<LabSession.Flight> flights) {
    this.flights = flights;
  }

  @Override
  public void create() {
    text = new TextPainter();
    lab =
        LabSession.open(
            FlightLab::read, new LabSession.Environment(BUILD, System::nanoTime, LOG, flights));
  }

  @SuppressWarnings("ReturnsNullCollection") // LabSession.Assets: null means no such file.
  private static byte[] read(String path) {
    FileHandle file = Gdx.files.internal(path);
    return file.exists() ? file.readBytes() : null;
  }

  @Override
  public void resize(int newWidth, int newHeight) {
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

  @Override
  public void render() {
    Controls controls = lab.controls();
    Keys.read(controls);
    if (controls.takePress(Control.QUIT)) {
      Gdx.app.exit();
      return;
    }
    if (controls.takePress(Control.FULLSCREEN)) {
      toggleFullscreen();
    }
    if (pipeline == null) {
      return;
    }
    lab.frame(Gdx.graphics.getDeltaTime());
    drawTimer.begin();
    painter.show(lab.scene(width, height));
    pipeline.render(new FrameContext(width, height, List.of()));
    pipeline.present(width, height, this::drawInterface);
    drawTimer.end();
    lab.measured(Gdx.graphics.getFramesPerSecond(), drawTimer.meanMillis());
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

  private void toggleFullscreen() {
    if (Gdx.graphics.isFullscreen()) {
      Gdx.graphics.setWindowedMode(windowedWidth, windowedHeight);
    } else {
      windowedWidth = Gdx.graphics.getWidth();
      windowedHeight = Gdx.graphics.getHeight();
      // The display's current mode: full screen without changing the resolution (FX_R16.07).
      Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
    }
  }

  @Override
  public void dispose() {
    lab.close();
    if (pipeline != null) {
      pipeline.dispose();
    }
    text.dispose();
  }
}
