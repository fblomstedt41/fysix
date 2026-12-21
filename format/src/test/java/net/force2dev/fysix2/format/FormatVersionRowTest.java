package net.force2dev.fysix2.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.force2dev.fysix2.format.api.FormatVersion;
import org.junit.jupiter.api.Test;

/**
 * The row of {@link FormatVersion} in {@code docs/arkitektur/granssnitt.md} states each format's
 * version once, and as this build has it. The row drifted in four review rounds of the W8 gate
 * (docs/adr/0096, addendum of 2026-12-10); this test is the rule that keeps it in step.
 */
class FormatVersionRowTest {

  private static final Path INTERFACES = Path.of("..", "docs", "arkitektur", "granssnitt.md");

  /** The row's name for each kind of file, and the constant that holds its version. */
  private static final Map<String, String> CONSTANT_OF = new LinkedHashMap<>();

  static {
    CONSTANT_OF.put("bana", "LEVEL");
    CONSTANT_OF.put("avstämning", "TUNING");
    CONSTANT_OF.put("skepp", "SHIP");
    CONSTANT_OF.put("vapen", "WEAPON");
    CONSTANT_OF.put("regler", "RULES");
    CONSTANT_OF.put("inställningar", "SETTINGS");
    CONSTANT_OF.put("ljud", "SOUND");
    CONSTANT_OF.put("rekord", "RECORDS");
    CONSTANT_OF.put("texter", "TEXTS");
    CONSTANT_OF.put("profiler", "PROFILES");
    CONSTANT_OF.put("botar", "BOTS");
    CONSTANT_OF.put("uppdrag", "MISSION");
    CONSTANT_OF.put("kampanj", "CAMPAIGN");
    CONSTANT_OF.put("framsteg", "PROGRESS");
    CONSTANT_OF.put("utseenden", "LOOKS");
    CONSTANT_OF.put("byggblock", "BLOCK");
    CONSTANT_OF.put("ranglista", "RANKING");
    CONSTANT_OF.put("ställningsregler", "STANDINGS");
    CONSTANT_OF.put("personligheter", "PERSONALITIES");
    CONSTANT_OF.put("turnering", "TOURNAMENT");
    CONSTANT_OF.put("musik", "MUSIC");
    CONSTANT_OF.put("ljudvärden", "AUDIO");
  }

  /** A name followed by a version, such as {@code skepp 5}. */
  private static final Pattern STATED = Pattern.compile("(\\p{L}+) (\\d+)\\b");

  /** A parenthesis with no parenthesis inside it: what the row says a version brought. */
  private static final Pattern ASIDE = Pattern.compile("\\([^()]*\\)");

  private static String versionCell() throws IOException {
    List<String> rows = new ArrayList<>();
    for (String line : Files.readAllLines(INTERFACES, StandardCharsets.UTF_8)) {
      if (line.startsWith("| `FormatVersion` |")) {
        rows.add(line);
      }
    }
    assertEquals(1, rows.size(), INTERFACES + " should have one row for FormatVersion: " + rows);
    String[] cells = rows.get(0).split("\\|", -1);
    String cell = cells[4];
    int colon = cell.indexOf(':');
    assertTrue(colon >= 0, "the FormatVersion row's last cell should list after a colon: " + cell);
    String list = cell.substring(colon + 1);
    String shorter = ASIDE.matcher(list).replaceAll("");
    while (!shorter.equals(list)) {
      list = shorter;
      shorter = ASIDE.matcher(list).replaceAll("");
    }
    return list;
  }

  private static int constant(String name) throws ReflectiveOperationException {
    return FormatVersion.class.getField(name).getInt(null);
  }

  @Test
  void theFormatVersionRowStatesEachFormatsVersionOnceAsThisBuildHasIt() throws Exception {
    String list = versionCell();
    Map<String, Integer> stated = new LinkedHashMap<>();
    Matcher matcher = STATED.matcher(list);
    while (matcher.find()) {
      String name = matcher.group(1);
      int version = Integer.parseInt(matcher.group(2));
      if (!CONSTANT_OF.containsKey(name)) {
        fail(
            INTERFACES
                + ": the FormatVersion row states '"
                + matcher.group()
                + "', and no format of that name is known to this test");
      }
      if (stated.put(name, version) != null) {
        fail(INTERFACES + ": the FormatVersion row states the version of '" + name + "' twice");
      }
    }
    for (Map.Entry<String, String> kind : CONSTANT_OF.entrySet()) {
      Integer version = stated.get(kind.getKey());
      assertTrue(
          version != null,
          INTERFACES + ": the FormatVersion row does not state '" + kind.getKey() + " N'");
      assertEquals(
          constant(kind.getValue()),
          version,
          INTERFACES
              + ": the FormatVersion row says '"
              + kind.getKey()
              + " "
              + version
              + "', and FormatVersion."
              + kind.getValue()
              + " is "
              + constant(kind.getValue()));
    }
  }

  @Test
  void everyFormatVersionConstantHasItsNameInTheRow() {
    for (Field field : FormatVersion.class.getFields()) {
      int modifiers = field.getModifiers();
      if (Modifier.isStatic(modifiers) && field.getType() == int.class) {
        assertTrue(
            CONSTANT_OF.containsValue(field.getName()),
            "FormatVersion."
                + field.getName()
                + " has no name in "
                + INTERFACES
                + "'s row, nor in this test's table");
      }
    }
  }
}
