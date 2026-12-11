package net.force2dev.fysix2.kravtool;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import org.snakeyaml.engine.v2.api.Load;
import org.snakeyaml.engine.v2.api.LoadSettings;

/** The parsed requirement file: the requirements in file order, plus what is wrong with them. */
record Registry(List<Requirement> requirements, List<String> problems) {

  static final Set<String> PRIORITIES = Set.of("Ska", "Bör", "Kan");
  static final Set<String> STATUSES = Set.of("planerad", "pågår", "klar", "struken");
  static final Set<String> ORIGINS =
      Set.of("Önskemål", "FS-2007", "Fysix", "Förebild", "Förslag", "Granskning", "Obekräftat");
  static final List<String> WAVES =
      List.of("W0", "W1", "W2", "W3", "W4", "W5", "W6", "W7", "W8", "W9", "W9b", "W10", "Senare");

  private static final Pattern ID = Pattern.compile("FX_R\\d\\d\\.\\d\\d(\\.\\d\\d)?");

  /**
   * Parses the YAML text and validates every entry.
   *
   * @param yaml content of krav.yaml
   * @return the requirements that could be read and the problems found
   */
  static Registry parse(String yaml) {
    List<Requirement> requirements = new ArrayList<>();
    List<String> problems = new ArrayList<>();
    Object root = new Load(LoadSettings.builder().build()).loadFromString(yaml);
    if (!(root instanceof Map<?, ?> map) || !(map.get("krav") instanceof List<?> entries)) {
      problems.add("krav.yaml: expected a top-level key 'krav' holding a list");
      return new Registry(requirements, problems);
    }
    Set<String> seen = new LinkedHashSet<>();
    for (Object entry : entries) {
      if (!(entry instanceof Map<?, ?> fields)) {
        problems.add("krav.yaml: an entry is not a mapping: " + entry);
        continue;
      }
      Requirement requirement =
          new Requirement(
              text(fields, "id"),
              text(fields, "text"),
              text(fields, "prio"),
              text(fields, "vag"),
              text(fields, "ursprung"),
              text(fields, "status"),
              text(fields, "manuell"));
      if (validate(requirement, seen, problems)) {
        requirements.add(requirement);
      }
    }
    for (Requirement requirement : requirements) {
      String parent = requirement.parentId();
      if (!parent.isEmpty() && !seen.contains(parent)) {
        problems.add(requirement.id() + ": parent requirement " + parent + " does not exist");
      }
    }
    return new Registry(List.copyOf(requirements), List.copyOf(problems));
  }

  private static boolean validate(Requirement r, Set<String> seen, List<String> problems) {
    if (!ID.matcher(r.id()).matches()) {
      problems.add("invalid requirement id '" + r.id() + "'");
      return false;
    }
    if (!seen.add(r.id())) {
      problems.add(r.id() + ": duplicate id");
      return false;
    }
    int before = problems.size();
    if (r.text().isBlank()) {
      problems.add(r.id() + ": text is empty");
    }
    if (!PRIORITIES.contains(r.priority())) {
      problems.add(r.id() + ": prio must be one of " + List.of("Ska", "Bör", "Kan"));
    }
    if (!WAVES.contains(r.wave())) {
      problems.add(r.id() + ": vag must be one of " + WAVES);
    }
    if (!ORIGINS.contains(r.origin())) {
      problems.add(r.id() + ": unknown ursprung '" + r.origin() + "'");
    }
    if (!STATUSES.contains(r.status())) {
      problems.add(r.id() + ": unknown status '" + r.status() + "'");
    }
    return problems.size() == before;
  }

  private static String text(Map<?, ?> fields, String key) {
    Object value = fields.get(key);
    return value == null ? "" : value.toString().strip();
  }

  /** Looks up a requirement by ID, or returns null. */
  Requirement find(String id) {
    for (Requirement requirement : requirements) {
      if (requirement.id().equals(id)) {
        return requirement;
      }
    }
    return null;
  }
}
