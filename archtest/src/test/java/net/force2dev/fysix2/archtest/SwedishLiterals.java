package net.force2dev.fysix2.archtest;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import net.force2dev.fysix2.testkit.JavaLiterals;

/**
 * Finds Swedish words written in the code instead of taken from the interface's text files
 * (FX_R16.09). A string literal is Swedish when it holds å, ä or ö, or a word of three letters or
 * more that the Swedish text file uses and the English one does not. The rule reads the source,
 * since a compiled class does not show which call a literal is given to.
 *
 * <p>Not interface text, and so not reported: what is logged (the literals inside a {@code .log(}
 * call; the log may stay Swedish), a file name or path (a literal without spaces, with a {@code /}
 * or ending in an extension such as {@code .json}), and the few literals named in {@link #EXEMPT},
 * each with its reason.
 */
final class SwedishLiterals {

  /**
   * A literal the rule lets stand, with the reason.
   *
   * @param file the source file's name
   * @param literal the literal's content
   * @param reason why it is not interface text taken from the files
   */
  record Exemption(String file, String literal, String reason) {}

  /** The literals that stand in the game's code, each with its reason. */
  static final List<Exemption> EXEMPT =
      List.of(
          new Exemption(
              "FlightFiles.java", "duell-", "the start of a saved duel's file name, not shown"),
          new Exemption(
              "FlightFiles.java", "lopp-", "the start of a saved race's file name, not shown"),
          new Exemption(
              "FlightFiles.java",
              "uppdrag-",
              "the start of a saved mission's file name, not shown"),
          new Exemption(
              "FlightFiles.java",
              "strid-",
              "the start of a saved battle's file name, not shown (docs/adr/0134)"),
          new Exemption(
              "FlightFiles.java",
              "flagga-",
              "the start of a saved flag match's file name, not shown"),
          new Exemption(
              "FlightFiles.java",
              "samlarkamp-",
              "the start of a saved collecting match's file name, not shown"),
          new Exemption(
              "FlightFiles.java",
              "boll-",
              "the start of a saved ball match's file name, not shown"),
          new Exemption(
              "FlightFiles.java", "zon-", "the start of a saved zone match's file name, not shown"),
          new Exemption(
              "GameFlow.java",
              "uppdrag",
              "the folder of the player's own missions among the player's files, as banor is of"
                  + " the own levels (docs/adr/0078); a folder's name, the same in every language"),
          new Exemption(
              "GameFlow.java",
              "skepp",
              "the folder of the player's own ship classes among the player's files, as banor is"
                  + " of the own levels (docs/adr/0118); a folder's name, the same in every"
                  + " language"),
          new Exemption(
              "BlockRows.java",
              "byggblock",
              "the folder of the player's building blocks among the player's files, as banor is of"
                  + " the own levels (docs/adr/0106); a folder's name, the same in every language"),
          new Exemption(
              "LabTuning.java",
              "   (startvärde %s)",
              "written into the values file saved beside a flight, for the developer; not shown"),
          new Exemption(
              "Texts.java",
              "Spelet kan inte startas",
              "the failure screen when the text files cannot be read; TextsTest holds these"
                  + " words to the Swedish file's"),
          new Exemption("Texts.java", "Avsluta", "as above"),
          new Exemption("Texts.java", "Enter: avsluta", "as above"),
          new Exemption("Texts.java", "A: avsluta", "as above"),
          new Exemption("Texts.java", "Flyglabbet kan inte startas:", "as above"),
          new Exemption("Texts.java", "Esc avslutar.", "as above"),
          new Exemption(
              "Edges.java",
              "nere",
              "the id of a wall round the field, made by the simulation; never shown"),
          new Exemption("Edges.java", "vänster", "as above"),
          new Exemption("Edges.java", "höger", "as above"));

  private static final Pattern WORD = Pattern.compile("\\p{L}+");

  private static final Pattern SWEDISH_LETTER = Pattern.compile("[åäöÅÄÖ]");

  /** A file name or path: no space, and a slash or an extension at the end. */
  private static final Pattern PATH = Pattern.compile("\\S*/\\S*|\\S*\\.[a-z0-9]+");

  private static final Pattern LOG_CALL = Pattern.compile("\\.log\\(");

  private SwedishLiterals() {}

  /** The words of three letters or more in some texts, in small letters. */
  static Set<String> words(Collection<String> texts) {
    Set<String> words = new TreeSet<>();
    for (String text : texts) {
      Matcher matcher = WORD.matcher(text);
      while (matcher.find()) {
        if (matcher.group().length() >= 3) {
          words.add(matcher.group().toLowerCase(java.util.Locale.ROOT));
        }
      }
    }
    return words;
  }

  /**
   * The Swedish literals under a source directory.
   *
   * @param root a source directory
   * @param swedish the words that mark a literal as Swedish
   * @param exempt the literals let stand
   * @return each as file name, line and literal
   */
  static List<String> found(Path root, Set<String> swedish, List<Exemption> exempt) {
    List<String> found = new ArrayList<>();
    try (Stream<Path> files = Files.walk(root)) {
      for (Path file : files.filter(p -> p.toString().endsWith(".java")).sorted().toList()) {
        String source = Files.readString(file);
        String name = file.getFileName().toString();
        List<JavaLiterals.Literal> literals = JavaLiterals.of(source);
        List<int[]> logged = logCalls(JavaLiterals.withoutComments(source), literals);
        for (JavaLiterals.Literal literal : literals) {
          if (inside(logged, literal.start())
              || PATH.matcher(literal.value()).matches()
              || exemption(name, literal.value(), exempt) != null
              || !swedish(literal.value(), swedish)) {
            continue;
          }
          found.add(name + ":" + literal.line() + ": \"" + literal.value() + "\"");
        }
      }
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    return found;
  }

  private static Exemption exemption(String file, String value, List<Exemption> exempt) {
    for (Exemption exemption : exempt) {
      if (exemption.file().equals(file) && exemption.literal().equals(value)) {
        return exemption;
      }
    }
    return null;
  }

  private static boolean swedish(String literal, Set<String> swedish) {
    if (SWEDISH_LETTER.matcher(literal).find()) {
      return true;
    }
    for (String word : words(List.of(literal))) {
      if (swedish.contains(word)) {
        return true;
      }
    }
    return false;
  }

  /** The spans of the logging calls: from {@code .log(} to its closing parenthesis. */
  private static List<int[]> logCalls(String code, List<JavaLiterals.Literal> literals) {
    List<int[]> spans = new ArrayList<>();
    Matcher matcher = LOG_CALL.matcher(code);
    while (matcher.find()) {
      int depth = 1;
      int i = matcher.end();
      while (depth > 0) {
        JavaLiterals.Literal literal = at(literals, i);
        if (literal != null) {
          i = literal.end();
          continue;
        }
        char c = code.charAt(i++);
        depth += c == '(' ? 1 : c == ')' ? -1 : 0;
      }
      spans.add(new int[] {matcher.start(), i});
    }
    return spans;
  }

  private static JavaLiterals.Literal at(List<JavaLiterals.Literal> literals, int index) {
    for (JavaLiterals.Literal literal : literals) {
      if (literal.start() == index) {
        return literal;
      }
    }
    return null;
  }

  private static boolean inside(List<int[]> spans, int index) {
    for (int[] span : spans) {
      if (index > span[0] && index < span[1]) {
        return true;
      }
    }
    return false;
  }
}
