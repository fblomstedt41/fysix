package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Records format 1 to 2. Version 2 keeps with each best time the ghost of its lap (FX_R09.06,
 * docs/adr/0106); a best time of version 1 has none. A version 1 file that names a ghost is
 * refused.
 */
public final class RecordsV1ToV2 implements Migration {

  /** Creates the migration. */
  public RecordsV1ToV2() {}

  @Override
  public int from() {
    return 1;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document.get("records") != null && document.get("records").isArray()) {
      for (JsonNode entry : document.get("records")) {
        if (entry instanceof ObjectNode record) {
          if (record.has("ghost")) {
            // Version 1 had no such field, and an unknown field is an error in any version.
            throw new IllegalArgumentException("unknown field 'ghost' in version 1");
          }
          record.putArray("ghost");
        }
      }
    }
    return document;
  }
}
