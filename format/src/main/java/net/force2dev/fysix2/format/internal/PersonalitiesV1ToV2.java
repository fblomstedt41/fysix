package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * The named opponents' format 1 to 2. Version 2 holds the order in which a team mode's free places
 * take the opponents' names, which the game took from the order of the opponents before (docs/adr/
 * 0096). A file of version 1 gets that order, so that it seats its bots as the game seated them.
 */
public final class PersonalitiesV1ToV2 implements Migration {

  private static final String FIELD = "teamOrder";

  /** Creates the migration. */
  public PersonalitiesV1ToV2() {}

  @Override
  public int from() {
    return 1;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document instanceof ObjectNode file) {
      if (file.has(FIELD)) {
        // Version 1 had no such field, and an unknown field is an error in any version.
        throw new IllegalArgumentException("unknown field '" + FIELD + "' in version 1");
      }
      ArrayNode order = file.putArray(FIELD);
      if (file.get("bots") instanceof ArrayNode bots) {
        for (JsonNode bot : bots) {
          JsonNode name = bot.get("name");
          // A bot without a name is left for the check to refuse, by its own field.
          if (name != null && name.isTextual()) {
            order.add(name.asText());
          }
        }
      }
    }
    return document;
  }
}
