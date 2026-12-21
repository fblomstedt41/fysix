package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.RecordsDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.sim.api.RaceStatus;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * The ghost of the best lap in a race (FX_R09.06, docs/adr/0106): each ship's lap kept as where it
 * was every so often from the start, and for each player the ghost of their own best lap (docs/adr
 * /0107) drawn where that ship was at the same moment of the race, faint, in the player's colour.
 * Only the picture has it; the simulation never sees a ghost.
 */
public final class Ghost {

  private final List<List<RecordsDef.Sample>> laps = new ArrayList<>();
  private final List<Boolean> done = new ArrayList<>();
  private final List<List<RecordsDef.Sample>> shown = new ArrayList<>();

  /**
   * No lap yet, and no ghost shown.
   *
   * @param slots how many slots are kept
   */
  public Ghost(int slots) {
    for (int slot = 0; slot < slots; slot++) {
      laps.add(new ArrayList<>());
      done.add(false);
      shown.add(List.of());
    }
  }

  /**
   * Keeps where each racing ship is, at most once a spacing, from the race's first step until it
   * finishes, and once more at the step it finishes. A match without gates is no race and keeps
   * nothing.
   *
   * @param view the world
   * @param every the spacing of the kept moments, in seconds of the race
   */
  public void record(WorldView view, double every) {
    double t = view.tick() * SimConstants.TICK_SECONDS;
    for (int slot = 0; slot < laps.size() && slot < view.shipCount(); slot++) {
      RaceStatus race = view.race(slot);
      if (race.gates() == 0 || done.get(slot)) {
        continue;
      }
      List<RecordsDef.Sample> lap = laps.get(slot);
      if (race.finished() || lap.isEmpty() || t >= lap.get(lap.size() - 1).t() + every) {
        ShipState ship = view.ship(slot);
        lap.add(new RecordsDef.Sample(t, ship.x(), ship.y(), ship.heading()));
      }
      done.set(slot, race.finished());
    }
  }

  /**
   * A slot's lap as kept so far.
   *
   * @param slot the slot
   * @return its moments in order of time
   */
  public List<RecordsDef.Sample> lap(int slot) {
    return List.copyOf(laps.get(slot));
  }

  /**
   * Shows a lap as a slot's ghost: its player's best lap, as the records keep it.
   *
   * @param slot the slot whose player races it, in whose colour it is drawn
   * @param lap the lap's moments; empty for no ghost
   */
  public void show(int slot, List<RecordsDef.Sample> lap) {
    shown.set(slot, List.copyOf(lap));
  }

  /**
   * Where a lap's ship was at a moment of the race: between two kept moments in a straight line,
   * turned the shorter way; before the first where it began; after the last nowhere, for it had
   * finished.
   *
   * @param lap the lap's moments
   * @param t seconds of the race
   * @return x, y and heading; null when the lap is empty or over
   */
  public static double[] at(List<RecordsDef.Sample> lap, double t) {
    if (lap.isEmpty() || t > lap.get(lap.size() - 1).t()) {
      return null;
    }
    RecordsDef.Sample first = lap.get(0);
    if (t <= first.t()) {
      return new double[] {first.x(), first.y(), first.heading()};
    }
    int after = 1;
    while (lap.get(after).t() < t) {
      after++;
    }
    RecordsDef.Sample a = lap.get(after - 1);
    RecordsDef.Sample b = lap.get(after);
    double share = b.t() > a.t() ? (t - a.t()) / (b.t() - a.t()) : 1;
    double turn = Math.IEEEremainder(b.heading() - a.heading(), 2 * Math.PI);
    return new double[] {
      a.x() + (b.x() - a.x()) * share, a.y() + (b.y() - a.y()) * share, a.heading() + turn * share
    };
  }

  /**
   * Draws a slot's ghost at a moment of the race: the ship's outline, as large as it is drawn in
   * play, faint and steady, in the player's colour, without the player's mark, so that it is not
   * taken for a ship that is there.
   *
   * @param slot the slot whose ghost it is
   * @param t seconds of the race
   * @param shape the outline of the class the ghost flew
   * @param colour the player's colour
   * @param strength how strongly it is drawn
   * @param camera where the camera looks
   * @param width width of the pane in pixels
   * @param height height of the pane in pixels
   * @param out receives the outline
   */
  void draw(
      int slot,
      double t,
      ShipDef shape,
      Palette colour,
      float strength,
      CameraState camera,
      int width,
      int height,
      DrawList out) {
    double[] where = at(shown.get(slot), t);
    if (where == null) {
      return;
    }
    double cos = Math.cos(where[2]);
    double sin = Math.sin(where[2]);
    // Never drawn smaller than a ship is (SceneBuilder.SMALLEST_SHIP).
    double length = shape.radius() * 2 * camera.zoom();
    double scale = Camera.screenScale(height);
    double enlarge = Math.max(1.0, SceneBuilder.SMALLEST_SHIP * scale / length);
    List<Point> points = shape.shape();
    float[] xy = new float[points.size() * 2];
    for (int i = 0; i < points.size(); i++) {
      double px = points.get(i).x() * enlarge;
      double py = points.get(i).y() * enlarge;
      xy[i * 2] = camera.screenX(where[0] + px * cos - py * sin, width);
      xy[i * 2 + 1] = camera.screenY(where[1] + px * sin + py * cos, height);
    }
    out.add(new DrawList.Polyline(xy, true, colour, strength));
  }
}
