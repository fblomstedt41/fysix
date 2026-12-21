package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.testkit.JavaLiterals;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The keys the code asks the texts for and the keys the text files hold are the same (FX_R16.09).
 * The code names every key whole, as a string literal, never put together from parts, so the source
 * shows every key it can ask for. A literal is read as a key when it has the form of one and starts
 * as a key of the files does, such as {@code "hud."}; a file name, such as {@code "settings.json"},
 * is not a key.
 */
class TextKeysTest {

  private static final Path MAIN = Path.of("src/main/java");

  private static final Pattern KEY = Pattern.compile("[a-z][A-Za-z0-9]*(\\.[a-z][A-Za-z0-9]*)+");

  private static Map<String, String> fileKeys() {
    Path file = Path.of(System.getProperty("fysix.assets")).resolve("text/sv.json");
    try {
      return Formats.readTexts(new ByteArrayInputStream(Files.readAllBytes(file)), "text/sv.json")
          .texts();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /** The keys named in some source, among the literals that look like keys of these files. */
  static Set<String> keysNamed(List<String> sources, Set<String> fileKeys) {
    Set<String> firsts = new TreeSet<>();
    for (String key : fileKeys) {
      firsts.add(key.substring(0, key.indexOf('.') + 1));
    }
    Set<String> named = new TreeSet<>();
    for (String source : sources) {
      for (JavaLiterals.Literal literal : JavaLiterals.of(source)) {
        String value = literal.value();
        if (KEY.matcher(value).matches()
            && !value.endsWith(".json")
            && firsts.contains(value.substring(0, value.indexOf('.') + 1))) {
          named.add(value);
        }
      }
    }
    return named;
  }

  private static List<String> mainSources() {
    List<String> sources = new ArrayList<>();
    try (Stream<Path> files = Files.walk(MAIN)) {
      for (Path file : files.filter(p -> p.toString().endsWith(".java")).sorted().toList()) {
        sources.add(Files.readString(file));
      }
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    return sources;
  }

  private static Set<String> minus(Set<String> a, Set<String> b) {
    Set<String> left = new TreeSet<>(a);
    left.removeAll(b);
    return left;
  }

  @Test
  @Krav("FX_R16.09")
  void everyKeyTheCodeNamesIsInTheTextFilesAndEveryKeyThereIsNamedByTheCode() {
    Set<String> files = fileKeys().keySet();
    Set<String> named = keysNamed(mainSources(), files);
    assertEquals(Set.of(), minus(named, files), "keys the code names that the text files lack");
    assertEquals(Set.of(), minus(files, named), "keys in the text files that no code names");
  }

  @Test
  @Krav("FX_R16.09")
  void aMisspelledKeyAndAKeyNoCodeNamesAreBothFound() {
    Set<String> files = new TreeSet<>(List.of("menu.quit", "hud.gate", "lab.help"));
    String planted =
        """
        class Planted {
          // texts.get("lab.help") in a comment is not code
          String a(Texts t) { return t.get("menu.quti") + t.get("hud.gate"); }
          String b() { return "settings.json" + "camera.zoom" + "hud"; }
        }
        """;
    Set<String> named = keysNamed(List.of(planted), files);
    assertEquals(Set.of("hud.gate", "menu.quti"), named);
    assertEquals(Set.of("menu.quti"), minus(named, files), "the misspelled key");
    assertEquals(Set.of("lab.help", "menu.quit"), minus(files, named), "the keys no code names");
  }
}
