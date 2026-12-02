package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * A ship the computer flies (FX_R12.06, FX_R12.07): of a ship class, at a place, on a team, with a
 * behaviour that is its task. It is in play from the start, or, when it belongs to a group, comes
 * in with its group: in the mode Waves when a wave sends the group in (FX_R09.01.04, FX_R11.22). It
 * has one life.
 *
 * @param id name of the ship, unique within the level; another ship escorts it by this name
 * @param ship the ship class it flies, by id, from the classes of the match
 * @param x x of its centre where it starts or comes in
 * @param y y of its centre where it starts or comes in
 * @param headingDegrees the way its nose points there, counter-clockwise from the x axis
 * @param team its team: it fights the ships of every other team, and they it
 * @param behaviour its task: one of {@link #BEHAVIOURS}
 * @param path the path it follows, by id, for the behaviour {@link #PATH}; empty for any other
 * @param zone the zone it guards, by id, for the behaviour {@link #GUARD}; empty for any other
 * @param escort the computer ship it escorts, by id, for the behaviour {@link #ESCORT}; empty for
 *     any other
 * @param group the group it comes in with; empty for a ship in play from the start
 */
public record EnemyDef(
    String id,
    String ship,
    double x,
    double y,
    double headingDegrees,
    int team,
    String behaviour,
    String path,
    String zone,
    String escort,
    String group) {

  /**
   * It follows its path, and takes on a ship of another team that comes near; then it goes back to
   * the path.
   */
  public static final String PATH = "path";

  /** It keeps to its zone, and takes on a ship of another team inside it. */
  public static final String GUARD = "guard";

  /**
   * It keeps near the ship it escorts, and takes on a ship of another team that comes near either.
   * With the escorted ship gone it hunts.
   */
  public static final String ESCORT = "escort";

  /** It hunts the nearest ship of another team, wherever it is. */
  public static final String HUNT = "hunt";

  /** It keeps away from ships of other teams that come near. */
  public static final String FLEE = "flee";

  /** The behaviours a computer ship can be given (FX_R12.07). */
  public static final List<String> BEHAVIOURS = List.of(PATH, GUARD, ESCORT, HUNT, FLEE);

  /** The fields a computer ship names another object of the level in, each for one behaviour. */
  public static final List<String> NAMING_FIELDS = List.of("path", "zone", "escort");

  /**
   * The field a behaviour names its object in (FX_R12.07): a ship that follows a path names the
   * path, a guard its zone, an escort the ship it escorts; one that hunts or flees names nothing. A
   * ship names an object only in its behaviour's field; the others are empty.
   *
   * @param behaviour one of {@link #BEHAVIOURS}
   * @return one of {@link #NAMING_FIELDS}, or an empty text for a behaviour that names nothing
   */
  public static String uses(String behaviour) {
    if (behaviour == null) {
      return "";
    }
    return switch (behaviour) {
      case PATH -> "path";
      case GUARD -> "zone";
      case ESCORT -> "escort";
      default -> "";
    };
  }
}
