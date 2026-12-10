package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * What unlocks each look a profile can choose (FX_R13.12, docs/adr/0106): the stars the profile's
 * player has won in missions, and the points of the aerobatics it has flown, both at least as many
 * as the look asks. The looks are the game's own ({@link ProfilesDef#SHAPES}, {@link
 * ProfilesDef#FLAMES}, {@link ProfilesDef#EXPLOSIONS}); this file, {@code data/looks.json}, says
 * only what opens each. A look changes the picture only, never the play.
 *
 * @param formatVersion version of the file format, see {@link FormatVersion}
 * @param looks every look of the game, once, with what unlocks it
 */
public record LooksDef(int formatVersion, List<Look> looks) {

  /** A ship's shape: lines drawn on its outline. */
  public static final String SHAPE = "shape";

  /** The colour of the engine's flame. */
  public static final String FLAME = "flame";

  /** The style of the ship's explosion when it is destroyed. */
  public static final String EXPLOSION = "explosion";

  /** The kinds of look, in the order a profile's page shows them. */
  public static final List<String> KINDS = List.of(SHAPE, FLAME, EXPLOSION);

  /** Copies the list; a missing list is kept for the format's check. */
  public LooksDef {
    looks = MissionDef.copy(looks);
  }

  /**
   * The looks of a kind that the game has, the standard first.
   *
   * @param kind one of {@link #KINDS}
   * @return the looks' names; empty for a kind the game lacks
   */
  public static List<String> ids(String kind) {
    return switch (kind) {
      case SHAPE -> ProfilesDef.SHAPES;
      case FLAME -> ProfilesDef.FLAMES;
      case EXPLOSION -> ProfilesDef.EXPLOSIONS;
      default -> List.of();
    };
  }

  /**
   * A look and what unlocks it.
   *
   * @param kind one of {@link #KINDS}
   * @param id the look's name among the kind's
   * @param stars the fewest stars won in missions that open it
   * @param stunts the fewest points of aerobatics flown that open it
   */
  public record Look(String kind, String id, int stars, int stunts) {}
}
