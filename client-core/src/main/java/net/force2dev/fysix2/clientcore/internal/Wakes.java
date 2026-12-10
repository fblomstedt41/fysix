package net.force2dev.fysix2.clientcore.internal;

import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * Points that are only seen, the particles and the star dust, swirl aside for what passes through
 * them (FX_R05.07): each ship, loose object and moving body pushes the points it comes toward out
 * of its way and a little along with it, the harder the faster it comes, within a few of its radii.
 * A point the body moves away from, such as its own exhaust, is not pushed.
 *
 * <p>The points are sorted into a grid of cells each frame, so that each body tries only the points
 * near it. Nothing here touches the world (FX_R05.15).
 */
final class Wakes {

  /** The smallest side of a cell, in e. */
  private static final double SMALLEST_CELL = 64;

  /** The most cells the grid has, whatever the size of the level. */
  private static final int MOST_CELLS = 1 << 16;

  /** A body slower than this against a point pushes nothing, in e/s. */
  private static final double STILL = 1;

  /** How much of the push goes along the body's way, against the push aside. */
  private static final double ALONG = 0.5;

  private double cell;
  private double originX;
  private double originY;
  private int columns;
  private int rows;
  private int[] start = new int[1];
  private int[] next = new int[0];
  private int[] order = new int[0];
  private int[] cellOf = new int[0];

  /**
   * Pushes the points aside for every body that passes through them.
   *
   * @param view the world
   * @param x the points' x
   * @param y the points' y
   * @param vx the points' velocity to the right, changed
   * @param vy the points' velocity upward, changed
   * @param count how many points there are
   * @param reach how far a body reaches, in its radii
   * @param push how hard a body pushes, per second of its speed against the point
   * @param seconds time passed
   */
  void push(
      WorldView view,
      double[] x,
      double[] y,
      double[] vx,
      double[] vy,
      int count,
      double reach,
      double push,
      double seconds) {
    if (count == 0 || reach <= 0 || push <= 0 || seconds <= 0) {
      return;
    }
    sort(view, x, y, count);
    for (int slot = 0; slot < view.shipCount(); slot++) {
      if (view.status(slot).destroyed()) {
        continue;
      }
      ShipState ship = view.ship(slot);
      stir(
          ship.x(),
          ship.y(),
          ship.velocityX(),
          ship.velocityY(),
          ship.radius() * reach,
          x,
          y,
          vx,
          vy,
          push,
          seconds);
    }
    for (int i = 0; i < view.freeBodyCount(); i++) {
      FreeBodyState free = view.freeBody(i);
      if (Math.abs(free.velocityX()) + Math.abs(free.velocityY()) < STILL) {
        continue;
      }
      stir(
          free.x(),
          free.y(),
          free.velocityX(),
          free.velocityY(),
          free.radius() * reach,
          x,
          y,
          vx,
          vy,
          push,
          seconds);
    }
    for (int i = 0; i < view.bodyCount(); i++) {
      BodyState body = view.body(i);
      if (Math.abs(body.velocityX()) + Math.abs(body.velocityY()) < STILL) {
        continue;
      }
      stir(
          body.x(),
          body.y(),
          body.velocityX(),
          body.velocityY(),
          body.radius() * reach,
          x,
          y,
          vx,
          vy,
          push,
          seconds);
    }
  }

  /** Sorts the points into the cells of the level, by counting. */
  private void sort(WorldView view, double[] x, double[] y, int count) {
    double width = Math.max(1, view.width());
    double height = Math.max(1, view.height());
    cell = Math.max(SMALLEST_CELL, Math.sqrt(width * height / MOST_CELLS));
    originX = 0;
    originY = 0;
    columns = (int) Math.ceil(width / cell) + 1;
    rows = (int) Math.ceil(height / cell) + 1;
    int cells = columns * rows;
    if (start.length < cells + 1) {
      start = new int[cells + 1];
      next = new int[cells];
    } else {
      java.util.Arrays.fill(start, 0, cells + 1, 0);
    }
    if (order.length < count) {
      order = new int[count];
      cellOf = new int[count];
    }
    for (int i = 0; i < count; i++) {
      int c = row(y[i]) * columns + column(x[i]);
      cellOf[i] = c;
      start[c + 1]++;
    }
    for (int c = 0; c < cells; c++) {
      start[c + 1] += start[c];
    }
    // The places are counted out again as each point is put in its cell.
    System.arraycopy(start, 0, next, 0, cells);
    for (int i = 0; i < count; i++) {
      order[next[cellOf[i]]++] = i;
    }
  }

  private int column(double x) {
    return (int) Math.max(0, Math.min(columns - 1, Math.floor((x - originX) / cell)));
  }

  private int row(double y) {
    return (int) Math.max(0, Math.min(rows - 1, Math.floor((y - originY) / cell)));
  }

  /** One body's push on the points within its reach. */
  private void stir(
      double bx,
      double by,
      double bvx,
      double bvy,
      double reach,
      double[] x,
      double[] y,
      double[] vx,
      double[] vy,
      double push,
      double seconds) {
    int c0 = column(bx - reach);
    int c1 = column(bx + reach);
    int r0 = row(by - reach);
    int r1 = row(by + reach);
    double reach2 = reach * reach;
    for (int r = r0; r <= r1; r++) {
      for (int c = c0; c <= c1; c++) {
        int cellIndex = r * columns + c;
        for (int k = start[cellIndex]; k < start[cellIndex + 1]; k++) {
          int i = order[k];
          double dx = x[i] - bx;
          double dy = y[i] - by;
          double d2 = dx * dx + dy * dy;
          if (d2 >= reach2) {
            continue;
          }
          // The body's velocity against the point's: only a point it comes toward is pushed.
          double ux = bvx - vx[i];
          double uy = bvy - vy[i];
          double speed = Math.sqrt(ux * ux + uy * uy);
          if (speed < STILL || dx * ux + dy * uy <= 0) {
            continue;
          }
          double ax = ux / speed;
          double ay = uy / speed;
          // Aside: the part of the way from the body to the point across the body's way.
          double along = dx * ax + dy * ay;
          double sx = dx - along * ax;
          double sy = dy - along * ay;
          double side = Math.sqrt(sx * sx + sy * sy);
          if (side < 1e-9) {
            // Straight ahead: aside to the left of the way.
            sx = -ay;
            sy = ax;
            side = 1;
          }
          double near = 1 - Math.sqrt(d2) / reach;
          // Never more than the body's own speed against the point, however long the frame.
          double kick = speed * near * Math.min(1, push * seconds);
          vx[i] += (sx / side + ax * ALONG) * kick;
          vy[i] += (sy / side + ay * ALONG) * kick;
        }
      }
    }
  }
}
