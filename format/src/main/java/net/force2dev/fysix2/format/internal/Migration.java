package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * Rewrites a file of one format version into the next. Migrations work on the JSON tree, before it
 * is bound to records, so the records only ever describe the current version (FX_R11.14).
 */
public interface Migration {

  /**
   * The version this migration reads; it produces {@code from() + 1}.
   *
   * @return the format version of the input
   */
  int from();

  /**
   * Rewrites a document.
   *
   * @param document a document of version {@link #from()}
   * @return the same content as version {@code from() + 1}
   */
  JsonNode apply(JsonNode document);
}
