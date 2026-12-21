package net.force2dev.fysix2.clientcore.internal;

import java.io.ByteArrayInputStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.TextsDef;

/**
 * The interface's words in one language (FX_R16.09). Every text the player reads comes from a file
 * per language, {@code text/sv.json} and {@code text/en.json}, by its key. An unknown key is an
 * error, not a silent fallback, and so is a value too many or too few for a text's placeholders.
 */
public final class Texts {

  /** The languages the game has, the default first, in the order the settings offer them. */
  public static final List<String> LANGUAGES = List.of("sv", "en");

  /** The language used when the settings name one the game does not have. */
  public static final String DEFAULT = "sv";

  /**
   * The words of the screen that says the text files themselves cannot be read, the only screen
   * that cannot take its words from them. They are the Swedish file's words for the same keys, and
   * a test holds them to it.
   */
  static final Map<String, String> BUILT_IN =
      orderedMap(
          "failed.title", "Spelet kan inte startas",
          "menu.quit", "Avsluta",
          "help.failed", "Enter: avsluta",
          "help.failed.pad", "A: avsluta",
          "lab.cannotStart", "Flyglabbet kan inte startas:",
          "lab.quitHelp", "Esc avslutar.");

  /** The file the texts came from, for errors. */
  private final String source;

  private final Map<String, String> texts;

  /** The names of the shipped levels and rule sets in this language, by their keys. */
  private final Map<String, String> names;

  /** The keys of the shipped levels' and rule sets' names, by the names their files give. */
  private final Map<String, String> nameKeys;

  private Texts(
      String source,
      Map<String, String> texts,
      Map<String, String> names,
      Map<String, String> nameKeys) {
    this.source = source;
    this.texts = texts;
    this.names = names;
    this.nameKeys = nameKeys;
  }

  /**
   * These texts, knowing the keys of the shipped levels' and rule sets' names (docs/adr/0103).
   *
   * @param keys the key of each name, such as {@code "levels.tvillingarna"}, by the name the file
   *     gives, such as {@code "Tvillingarna"}
   * @return the texts
   */
  public Texts naming(Map<String, String> keys) {
    return new Texts(source, texts, names, Map.copyOf(keys));
  }

  private static Map<String, String> orderedMap(String... keysAndTexts) {
    Map<String, String> map = new LinkedHashMap<>();
    for (int i = 0; i < keysAndTexts.length; i += 2) {
      map.put(keysAndTexts[i], keysAndTexts[i + 1]);
    }
    return java.util.Collections.unmodifiableMap(map);
  }

  /**
   * The file of a language's texts.
   *
   * @param language the language, such as {@code "sv"}
   * @return its path relative to the assets
   */
  public static String file(String language) {
    return "text/" + language + ".json";
  }

  /**
   * The file of a language's names of the shipped levels and rule sets (docs/adr/0103): a text file
   * keyed {@code levels.} and the level file's name, its dashes taken out by a capital, or {@code
   * rules.} and the rule set's id. The default language has none; the files' own names are its.
   *
   * @param language the language, such as {@code "en"}
   * @return its path relative to the assets
   */
  public static String namesFile(String language) {
    return "text/names/" + language + ".json";
  }

  /**
   * Reads the texts of every language and checks that the files agree: the same keys, and the same
   * placeholders for each key.
   *
   * @param read reads a file by its path, null when there is none
   * @return the texts by language, in the order of {@link #LANGUAGES}
   * @throws FormatException naming the file and the key when a file is missing, wrong, or does not
   *     agree with the default language's
   */
  public static Map<String, Texts> read(Function<String, byte[]> read) {
    Map<String, Texts> all = new LinkedHashMap<>();
    for (String language : LANGUAGES) {
      String path = file(language);
      byte[] content = read.apply(path);
      if (content == null) {
        throw new FormatException(path, "the file is missing");
      }
      TextsDef def = Formats.readTexts(new ByteArrayInputStream(content), path);
      // The default language names the levels and rule sets as their files do.
      byte[] names = language.equals(DEFAULT) ? null : read.apply(namesFile(language));
      all.put(
          language,
          new Texts(
              path,
              def.texts(),
              names == null
                  ? Map.of()
                  : Formats.readTexts(new ByteArrayInputStream(names), namesFile(language)).texts(),
              Map.of()));
    }
    Texts first = all.get(DEFAULT);
    for (Texts other : all.values()) {
      if (other != first) {
        agree(first, other);
        agree(other, first);
      }
    }
    return all;
  }

  /** Each key of one file must be in the other, with as many placeholders. */
  private static void agree(Texts from, Texts to) {
    for (Map.Entry<String, String> entry : from.texts.entrySet()) {
      String key = entry.getKey();
      String there = to.texts.get(key);
      if (there == null) {
        throw new FormatException(
            to.source, "texts." + key + ": missing; " + from.source + " has it");
      }
      int here = TextsDef.placeholders(entry.getValue());
      int count = TextsDef.placeholders(there);
      if (here != count) {
        throw new FormatException(
            to.source,
            "texts."
                + key
                + ": "
                + placeholders(count)
                + ", but "
                + from.source
                + " has "
                + placeholders(here));
      }
    }
  }

  private static String placeholders(int count) {
    return switch (count) {
      case 0 -> "no placeholder";
      case 1 -> "placeholder {0}";
      default -> "placeholders {0} to {" + (count - 1) + "}";
    };
  }

  /**
   * The words of the failure screen, for when the text files cannot be read.
   *
   * @return texts that hold only the failure screen's keys
   */
  public static Texts builtIn() {
    return new Texts("the game's own words", BUILT_IN, Map.of(), Map.of());
  }

  /**
   * The name of a shipped level or rule set in this language (FX_R16.09, docs/adr/0103).
   *
   * @param name the name its file gives it
   * @return the name in this language; a name the language has none for, such as of a level of the
   *     player's own, as it is
   */
  public String name(String name) {
    String key = nameKeys.get(name);
    return key != null && names.containsKey(key) ? names.get(key) : name;
  }

  /**
   * A shipped mission's, campaign's or level's word in this language (FX_R16.09, docs/adr/0103):
   * the file of names' text under its key, see {@link MissionWords}.
   *
   * @param key the word's key, such as {@code missions.ovningen.briefing}
   * @param own the file's own word, shown when this language has none for the key
   * @return the word in this language
   */
  public String named(String key, String own) {
    String name = names.get(key);
    return name != null ? name : own;
  }

  /**
   * A text without placeholders.
   *
   * @param key the text's key
   * @return the text
   * @throws IllegalArgumentException when there is no such key, or the text takes values
   */
  public String get(String key) {
    return format(key);
  }

  /**
   * A text with its placeholders filled in: {@code {0}} by the first value, {@code {1}} by the
   * second, and so on. Nothing else in the text is changed.
   *
   * @param key the text's key
   * @param values one per placeholder, each written as {@link String#valueOf(Object)} writes it
   * @return the text
   * @throws IllegalArgumentException when there is no such key, or the values are not one per
   *     placeholder
   */
  public String format(String key, Object... values) {
    String text = texts.get(key);
    if (text == null) {
      throw new IllegalArgumentException("no text '" + key + "' in " + source);
    }
    int count = TextsDef.placeholders(text);
    if (values.length != count) {
      throw new IllegalArgumentException(
          "the text '"
              + key
              + "' in "
              + source
              + " takes "
              + count
              + " values, not "
              + values.length);
    }
    StringBuilder out = new StringBuilder(text.length());
    for (int i = 0; i < text.length(); i++) {
      char c = text.charAt(i);
      if (c == '{') {
        int close = text.indexOf('}', i);
        out.append(values[Integer.parseInt(text.substring(i + 1, close))]);
        i = close;
      } else {
        out.append(c);
      }
    }
    return out.toString();
  }

  /**
   * A number with a fixed number of decimals, written the same way in every language: with a point,
   * as the interface has always shown it.
   *
   * @param value the number
   * @param decimals how many decimals
   * @return the number as text
   */
  public static String number(double value, int decimals) {
    return String.format(Locale.ROOT, "%." + decimals + "f", value);
  }
}
