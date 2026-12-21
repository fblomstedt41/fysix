package net.force2dev.fysix2.ai.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.PathDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.format.api.ZoneDef;

/**
 * What a bot is to do besides keeping alive, and with what (FX_R12.06, FX_R12.07): its behaviour
 * with the path, zone or ship it names, and how it uses what its class carries. A class that
 * carries a weapon whose shots explode in its second mount, as the bomber's bomb, drops it on its
 * target; one that carries a weapon that lays mines, as the minelayer's, lays them along its way.
 *
 * @param behaviour one of {@link EnemyDef#BEHAVIOURS}
 * @param path the points of its path, in order; empty for any other behaviour
 * @param loop whether the path goes round; otherwise the bot turns at each end
 * @param zone the corners of the zone it guards; empty for any other behaviour
 * @param escort the id of the computer ship it escorts; empty for any other behaviour
 * @param gun the weapon of its first mount when that fires shots, for the aim; null when it has
 *     none and never fires a gun
 * @param bombMount the mount of a weapon whose shots explode that it drops on its target, or -1
 * @param bomb that weapon, or null
 * @param mineMount the mount of a weapon that lays mines, or -1
 * @param seekerMount the mount of a weapon whose shot seeks its target, as the homing missile, or
 *     -1
 * @param seeker that weapon, or null
 * @param fromAbove whether it comes at its target from above while it has bombs, as a computer ship
 *     does; a duel bot lets its bombs and rockets go wherever it meets the target
 * @param abilities whether it uses the piece of equipment its pilot carries (docs/adr/0080)
 * @param tricks whether it slings and aims curved when its level does (FX_R12.05, docs/adr/0119): a
 *     duel bot does, a ship the computer flies in a wave or a mission never
 */
record Orders(
    String behaviour,
    List<Point> path,
    boolean loop,
    List<Point> zone,
    String escort,
    WeaponDef gun,
    int bombMount,
    WeaponDef bomb,
    int mineMount,
    int seekerMount,
    WeaponDef seeker,
    boolean fromAbove,
    boolean abilities,
    boolean tricks) {

  /** Copies the lists. */
  Orders {
    path = List.copyOf(path);
    zone = List.copyOf(zone);
  }

  /** What a duel bot does: hunt, with the gun it is given, and nothing else. */
  static Orders duel(WeaponDef gun) {
    return new Orders(
        EnemyDef.HUNT,
        List.of(),
        false,
        List.of(),
        "",
        gun,
        -1,
        null,
        -1,
        -1,
        null,
        false,
        false,
        true);
  }

  /**
   * What a duel bot does with all its class carries (docs/adr/0080): hunt, firing its first mount's
   * gun, spreader or laser at its aim; letting its second mount's bomb or rocket go where its path
   * meets the target's; firing a seeking missile when the target is ahead within its sight; laying
   * a mine when the target follows it; and using its pilot's piece of equipment.
   *
   * @param ship the class it flies
   * @param weapons the match's weapons
   */
  static Orders duel(ShipDef ship, List<WeaponDef> weapons) {
    WeaponDef gun = null;
    int bombMount = -1;
    WeaponDef bomb = null;
    int mineMount = -1;
    int seekerMount = -1;
    WeaponDef seeker = null;
    for (int m = 0; m < StrictMath.min(2, ship.weapons().size()); m++) {
      WeaponDef weapon = weapon(ship.weapons().get(m), weapons);
      if (weapon == null) {
        continue;
      }
      if (weapon.laysMines()) {
        mineMount = m;
      } else if (m == 0) {
        gun = weapon;
      } else if (weapon.seeks()) {
        seekerMount = m;
        seeker = weapon;
      } else {
        bombMount = m;
        bomb = weapon;
      }
    }
    return new Orders(
        EnemyDef.HUNT,
        List.of(),
        false,
        List.of(),
        "",
        gun,
        bombMount,
        bomb,
        mineMount,
        seekerMount,
        seeker,
        false,
        true,
        true);
  }

  /**
   * The orders of a computer ship of the level, flying its class with the match's weapons.
   *
   * @param enemy the ship as the level gives it
   * @param level the level, for the path and the zone it names
   * @param ship its class
   * @param weapons the match's weapons
   */
  static Orders of(EnemyDef enemy, LevelDef level, ShipDef ship, List<WeaponDef> weapons) {
    List<Point> path = List.of();
    boolean loop = false;
    for (PathDef p : level.paths()) {
      if (p.id().equals(enemy.path())) {
        path = p.points();
        loop = p.loop();
      }
    }
    List<Point> zone = List.of();
    for (ZoneDef z : level.zones()) {
      if (z.id().equals(enemy.zone())) {
        zone = z.points();
      }
    }
    WeaponDef gun = null;
    int bombMount = -1;
    WeaponDef bomb = null;
    int mineMount = -1;
    for (int m = 0; m < StrictMath.min(2, ship.weapons().size()); m++) {
      WeaponDef weapon = weapon(ship.weapons().get(m), weapons);
      if (weapon == null) {
        continue;
      }
      if (weapon.laysMines()) {
        mineMount = m;
      } else if (m == 0) {
        gun = weapon;
      } else if (weapon.explodes()) {
        bombMount = m;
        bomb = weapon;
      }
    }
    return new Orders(
        enemy.behaviour(),
        path,
        loop,
        zone,
        enemy.escort(),
        gun,
        bombMount,
        bomb,
        mineMount,
        -1,
        null,
        true,
        false,
        false);
  }

  private static WeaponDef weapon(String id, List<WeaponDef> weapons) {
    for (WeaponDef weapon : weapons) {
      if (weapon.id().equals(id)) {
        return weapon;
      }
    }
    return null;
  }

  /** The button that fires a mount: the first with the fire button, the second with its own. */
  static int button(int mount) {
    return mount == 0
        ? net.force2dev.fysix2.sim.api.PlayerInput.BUTTON_FIRE
        : net.force2dev.fysix2.sim.api.PlayerInput.BUTTON_SECONDARY;
  }

  /** Tells whether a point lies inside the guarded zone, by the even-odd rule. */
  boolean inZone(double px, double py) {
    boolean in = false;
    int n = zone.size();
    for (int i = 0, j = n - 1; i < n; j = i++) {
      Point a = zone.get(i);
      Point b = zone.get(j);
      if ((a.y() > py) != (b.y() > py)
          && px < (b.x() - a.x()) * (py - a.y()) / (b.y() - a.y()) + a.x()) {
        in = !in;
      }
    }
    return in;
  }

  /** The middle of the guarded zone: the mean of its corners. */
  Point zoneMiddle() {
    double x = 0;
    double y = 0;
    for (Point p : zone) {
      x += p.x();
      y += p.y();
    }
    return new Point(x / zone.size(), y / zone.size());
  }
}
