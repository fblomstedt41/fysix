package net.force2dev.fysix2.archtest;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Finds catch blocks that swallow an error (FX_R18.10). A catch block must pass the error on:
 * throw, log it, or hand it to a method named {@code fail} or {@code failed}, which log it. The
 * rule reads the source, since a compiled class no longer shows where a catch block ends.
 */
final class CatchBlocks {

  private static final Pattern CATCH = Pattern.compile("catch \\(([^)]*)\\)\\s*\\{");

  /** Thrown on, logged at WARNING or ERROR, or handed to a method that logs it. */
  private static final Pattern PASSED_ON =
      Pattern.compile("\\bthrow\\b|\\.log\\([^;]*\\b(WARNING|ERROR)\\b|\\bfail\\(|\\bfailed\\(");

  /** A comment, which says nothing about what the code does. */
  private static final Pattern COMMENT = Pattern.compile("//[^\\n]*|/\\*.*?\\*/", Pattern.DOTALL);

  private CatchBlocks() {}

  /**
   * The catch blocks under a source directory that do not pass their error on.
   *
   * @param root a source directory
   * @return each as file name and line
   */
  static List<String> swallowing(Path root) {
    List<String> found = new ArrayList<>();
    try (Stream<Path> files = Files.walk(root)) {
      for (Path file : files.filter(p -> p.toString().endsWith(".java")).sorted().toList()) {
        String source = Files.readString(file);
        Matcher matcher = CATCH.matcher(source);
        while (matcher.find()) {
          String body = source.substring(matcher.end(), closing(source, matcher.end()));
          String code = COMMENT.matcher(body).replaceAll(" ");
          if (!PASSED_ON.matcher(code).find()) {
            int line =
                1
                    + (int)
                        source.substring(0, matcher.start()).chars().filter(c -> c == '\n').count();
            found.add(file.getFileName() + ":" + line);
          }
        }
      }
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    return found;
  }

  /** The index of the brace that closes the block opened just before {@code start}. */
  private static int closing(String source, int start) {
    int depth = 1;
    int i = start;
    while (depth > 0) {
      char c = source.charAt(i++);
      if (c == '{') {
        depth++;
      } else if (c == '}') {
        depth--;
      }
    }
    return i - 1;
  }
}
