package net.force2dev.fysix2.editorcore.api;

/**
 * How the mirror keeps a level symmetric, for fair levels for several players (FX_R11.10). The
 * lines and the turn go through the middle of the field.
 */
public enum Symmetry {
  /** No mirror. */
  NONE,
  /** Two parts: left and right are each other's mirror images. */
  LEFT_RIGHT,
  /** Two parts: top and bottom are each other's mirror images. */
  TOP_BOTTOM,
  /** Two parts: each is the other turned half a turn about the middle. */
  HALF_TURN,
  /** Four parts: mirrored left to right and top to bottom. */
  QUARTERS
}
