package net.force2dev.fysix2.kravtool;

/**
 * One requirement from {@code docs/krav/krav.yaml}.
 *
 * @param id identifier such as {@code FX_R04.13} or, for a row of a table, {@code FX_R06.04.01}
 * @param text the requirement text, in Swedish
 * @param priority Ska, Bör or Kan
 * @param wave the wave in which the requirement is first to be met, W0 to W10 (with W9b between W9
 *     and W10, docs/adr/0107), or Senare
 * @param origin where the requirement comes from
 * @param status planerad, pågår, klar or struken
 * @param manual path, relative to the repository root, of the document in which a person signs off
 *     a check that no test can make; empty when none
 */
record Requirement(
    String id,
    String text,
    String priority,
    String wave,
    String origin,
    String status,
    String manual) {

  /** The chapter number encoded in the ID, 1 to 99. */
  int chapter() {
    return Integer.parseInt(id.substring(4, 6));
  }

  /** The ID of the requirement this one is a table row of, or empty for a top-level one. */
  String parentId() {
    return id.length() > 9 ? id.substring(0, 9) : "";
  }

  boolean isDone() {
    return status.equals("klar");
  }

  boolean isDropped() {
    return status.equals("struken");
  }
}
