package net.force2dev.fysix2.editorcore.api;

import net.force2dev.fysix2.format.api.BallDef;
import net.force2dev.fysix2.format.api.BaseDef;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.CargoDef;
import net.force2dev.fysix2.format.api.ContainerDef;
import net.force2dev.fysix2.format.api.CrystalDef;
import net.force2dev.fysix2.format.api.DecorDef;
import net.force2dev.fysix2.format.api.DoorDef;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.FlagDef;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.GateDef;
import net.force2dev.fysix2.format.api.GravityPointDef;
import net.force2dev.fysix2.format.api.HoldZoneDef;
import net.force2dev.fysix2.format.api.MineDef;
import net.force2dev.fysix2.format.api.MotherShipDef;
import net.force2dev.fysix2.format.api.PadDef;
import net.force2dev.fysix2.format.api.PathDef;
import net.force2dev.fysix2.format.api.PickupDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TurretDef;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.format.api.WormholeDef;
import net.force2dev.fysix2.format.api.ZoneDef;

/** The kinds of object a level holds, in the order the level file lists them. */
public enum ObjectKind {
  /** A wall: a polygon of a material. */
  WALL("walls", WallDef.class),
  /** A planet, moon or star. */
  BODY("bodies", BodyDef.class),
  /** A loose object, such as a stone or an asteroid. */
  FREE_BODY("freeBodies", FreeBodyDef.class),
  /** A start point. It has no name of its own in the file. */
  SPAWN("spawns", SpawnDef.class),
  /** A source of gravity without a body. */
  GRAVITY_POINT("gravityPoints", GravityPointDef.class),
  /** A landing pad or station. */
  PAD("pads", PadDef.class),
  /** An area with rules of its own. */
  ZONE("zones", ZoneDef.class),
  /** A gate of a race. */
  GATE("gates", GateDef.class),
  /** A cannon turret. */
  TURRET("turrets", TurretDef.class),
  /** A pickup. */
  PICKUP("pickups", PickupDef.class),
  /** An explosive container. */
  CONTAINER("containers", ContainerDef.class),
  /** A mine. */
  MINE("mines", MineDef.class),
  /** A ship the computer flies, with a behaviour (FX_R12.06, FX_R12.07). */
  ENEMY("enemies", EnemyDef.class),
  /** A path computer ships can follow: points in order, open or a loop (FX_R11.23). */
  PATH("paths", PathDef.class),
  /** A door or lock, which a mission's events open and close (FX_R07.03.06). */
  DOOR("doors", DoorDef.class),
  /** A cargo, which a ship carries on its tether (FX_R07.03.12). */
  CARGO("cargo", CargoDef.class),
  /** A team's flag of Erövra flaggan (FX_R07.03.13, FX_R09.07). */
  FLAG("flags", FlagDef.class),
  /** The ball of Boll (FX_R07.03.13, FX_R09.01.08). */
  BALL("balls", BallDef.class),
  /** A crystal of Samlarkamp (FX_R07.03.13, FX_R09.01.07). */
  CRYSTAL("crystals", CrystalDef.class),
  /** A team's base, or a goal of Boll (FX_R07.03.13). */
  BASE("bases", BaseDef.class),
  /** A zone of Håll zonen (FX_R09.01.09). */
  HOLD_ZONE("holdZones", HoldZoneDef.class),
  /** A mother ship: a large ship in parts that moves by itself (FX_R07.03.17, docs/adr/0084). */
  MOTHER_SHIP("motherShips", MotherShipDef.class),
  /**
   * Decor: lines behind or in front of the play field, without physics (FX_R07.03.18, FX_R11.18,
   * docs/adr/0106).
   */
  DECOR("decor", DecorDef.class),
  /**
   * A wormhole's mouth, which names its pair: what comes in at one comes out at the other
   * (FX_R07.03.15, docs/adr/0115).
   */
  WORMHOLE("wormholes", WormholeDef.class);

  private final String listName;
  private final Class<? extends Record> type;

  ObjectKind(String listName, Class<? extends Record> type) {
    this.listName = listName;
    this.type = type;
  }

  /**
   * The name of the list in the level file that holds objects of this kind.
   *
   * @return the field of {@code LevelDef}, such as {@code "bodies"}
   */
  public String listName() {
    return listName;
  }

  /**
   * The record of the level format that an object of this kind is.
   *
   * @return the type, such as {@code BodyDef.class}
   */
  public Class<? extends Record> type() {
    return type;
  }

  /**
   * Whether objects of this kind have a name in the file, which must be unique within the level.
   *
   * @return false for start points only
   */
  public boolean named() {
    return this != SPAWN;
  }

  /**
   * Whether objects of this kind are polygons whose corners can be edited one by one (FX_R11.03).
   *
   * @return true for walls and zones
   */
  public boolean polygon() {
    return this == WALL || this == ZONE;
  }

  /**
   * Whether objects of this kind are drawn point by point, and their points can be added, moved and
   * removed one by one (FX_R11.03, FX_R11.23): the polygons, the paths, whose points are a line
   * flown in order, and decor, whose points are a line drawn (FX_R11.18).
   *
   * @return true for walls, zones, paths and decor
   */
  public boolean drawn() {
    return polygon() || this == PATH || this == DECOR;
  }

  /**
   * The fewest points an object of this kind that is drawn has in a level file: three corners for a
   * polygon, two points for a path or decor.
   *
   * @return the least number of points; 0 for a kind that is not drawn
   */
  public int fewestPoints() {
    return polygon() ? 3 : this == PATH || this == DECOR ? 2 : 0;
  }
}
