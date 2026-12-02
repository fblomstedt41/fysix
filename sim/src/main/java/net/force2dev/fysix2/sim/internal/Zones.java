package net.force2dev.fysix2.sim.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ZoneDef;

/**
 * The level's zones (FX_R07.03.09): areas with rules of their own. What lies inside a zone feels
 * its pull in a fixed direction, its drag, and its current, which carries objects along through the
 * drag; a ship inside is hurt by the zone's damage and may not fire where the zone forbids it.
 */
final class Zones {

  final ZoneDef[] defs;
  private final double[][] xs;
  private final double[][] ys;

  Zones(List<ZoneDef> zones) {
    defs = zones.toArray(new ZoneDef[0]);
    xs = new double[defs.length][];
    ys = new double[defs.length][];
    for (int z = 0; z < defs.length; z++) {
      List<Point> points = defs[z].points();
      xs[z] = new double[points.size()];
      ys[z] = new double[points.size()];
      for (int k = 0; k < points.size(); k++) {
        xs[z][k] = points.get(k).x();
        ys[z][k] = points.get(k).y();
      }
    }
  }

  boolean any() {
    return defs.length > 0;
  }

  /** Tells whether a place lies inside a zone's polygon, by counting the edges a ray crosses. */
  boolean contains(int z, double x, double y) {
    double[] px = xs[z];
    double[] py = ys[z];
    boolean inside = false;
    for (int i = 0, j = px.length - 1; i < px.length; j = i++) {
      if ((py[i] > y) != (py[j] > y)
          && x < (px[j] - px[i]) * (y - py[i]) / (py[j] - py[i]) + px[i]) {
        inside = !inside;
      }
    }
    return inside;
  }

  /** Tells whether a zone a place lies in pulls, or carries things along by a current. */
  boolean moves(double x, double y) {
    for (int z = 0; z < defs.length; z++) {
      ZoneDef zone = defs[z];
      boolean pulls = zone.gravity().x() != 0 || zone.gravity().y() != 0;
      boolean carries = zone.drag() > 0 && (zone.current().x() != 0 || zone.current().y() != 0);
      if ((pulls || carries) && contains(z, x, y)) {
        return true;
      }
    }
    return false;
  }

  /** Adds the pull of the zones a place lies in to a pull, in e/s². */
  void addGravity(double x, double y, double[] out) {
    for (int z = 0; z < defs.length; z++) {
      if (contains(z, x, y)) {
        out[0] += defs[z].gravity().x();
        out[1] += defs[z].gravity().y();
      }
    }
  }

  /**
   * Drags a velocity at a place toward the current of the zones it lies in, by their drag over a
   * step; the velocity is written back into {@code v}.
   */
  void drag(double x, double y, double[] v, double dt) {
    for (int z = 0; z < defs.length; z++) {
      ZoneDef zone = defs[z];
      if (zone.drag() > 0 && contains(z, x, y)) {
        double keep = StrictMath.exp(-zone.drag() * dt);
        v[0] = zone.current().x() + (v[0] - zone.current().x()) * keep;
        v[1] = zone.current().y() + (v[1] - zone.current().y()) * keep;
      }
    }
  }

  /** The damage per second a ship at a place takes from the zones it lies in. */
  double damageAt(double x, double y) {
    double damage = 0;
    for (int z = 0; z < defs.length; z++) {
      if (defs[z].damage() > 0 && contains(z, x, y)) {
        damage += defs[z].damage();
      }
    }
    return damage;
  }

  /** Tells whether a zone at a place forbids firing. */
  boolean noFire(double x, double y) {
    for (int z = 0; z < defs.length; z++) {
      if (defs[z].noFire() && contains(z, x, y)) {
        return true;
      }
    }
    return false;
  }
}
