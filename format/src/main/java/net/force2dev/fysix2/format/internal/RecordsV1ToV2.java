package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Records format 1 to 2. Version 2 keeps the ghost of each profile's best lap beside the best times
 * (FX_R09.06, docs/adr/0106, 0107); a file of version 1 has none. A version 1 file that names the
 * ghosts is refused.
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
    if (document instanceof ObjectNode file) {
      if (file.has("ghosts")) {
        // Version 1 had no such field, and an unknown field is an error in any version.
        throw new IllegalArgumentException("unknown field 'ghosts' in version 1");
      }
      file.putArray("ghosts");
    }
    return document;
  }
}
