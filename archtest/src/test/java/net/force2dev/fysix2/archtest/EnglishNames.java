package net.force2dev.fysix2.archtest;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaField;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Names in the code are in English (FX_R18.18). A class, field or method name is Swedish when it
 * holds a word of three letters or more that the Swedish text file uses and the English one does
 * not. A name with å, ä or ö does not compile: the build's check UnicodeInCode refuses it. The
 * names of the requirement tracing ({@code Krav}, {@code kravtool}, {@code kravCheck}, {@code
 * kravGenerate}, {@code FX_R}) are proper names and let stand.
 */
final class EnglishNames {

  /** The words of the requirement tracing, proper names that are not translated. */
  static final Set<String> PROPER = Set.of("krav", "kravtool", "fx");

  /**
   * English words that the Swedish texts happen to use and the English ones do not: a port (an
   * audio port, Swedish for a gate) and a loss (of hull or shield, Swedish for loose).
   */
  static final Set<String> ENGLISH_TOO = Set.of("port", "loss");

  /** A word of a name: a capital and small letters, a run of capitals, or small letters. */
  private static final Pattern WORD =
      Pattern.compile("\\p{Lu}\\p{Ll}+|\\p{Lu}+(?!\\p{Ll})|\\p{Ll}+");

  private EnglishNames() {}

  /** The words of a name, in small letters: {@code dryNoticeSeconds} is dry, notice, seconds. */
  static List<String> words(String name) {
    List<String> words = new ArrayList<>();
    Matcher matcher = WORD.matcher(name);
    while (matcher.find()) {
      words.add(matcher.group().toLowerCase(Locale.ROOT));
    }
    return words;
  }

  /** Whether a name holds a word of the Swedish texts. */
  static boolean swedish(String name, Set<String> swedish) {
    for (String word : words(name)) {
      if (word.length() >= 3
          && !PROPER.contains(word)
          && !ENGLISH_TOO.contains(word)
          && swedish.contains(word)) {
        return true;
      }
    }
    return false;
  }

  /**
   * The rule: every class under the roots, and its fields and methods, have English names. Names
   * the compiler makes, such as a lambda's, are not the code's and not read.
   */
  static ArchRule namesAreEnglish(Set<String> swedish, String... roots) {
    String[] packages = new String[roots.length];
    for (int i = 0; i < roots.length; i++) {
      packages[i] = roots[i] + "..";
    }
    ArchCondition<JavaClass> english =
        new ArchCondition<>("have English names (FX_R18.18)") {
          @Override
          public void check(JavaClass type, ConditionEvents events) {
            String simple = type.getSimpleName();
            if (!type.isAnonymousClass() && swedish(simple, swedish)) {
              events.add(SimpleConditionEvent.violated(type, "class " + type.getName()));
            }
            for (JavaField field : type.getFields()) {
              if (!field
                      .getModifiers()
                      .contains(com.tngtech.archunit.core.domain.JavaModifier.SYNTHETIC)
                  && swedish(field.getName(), swedish)) {
                events.add(SimpleConditionEvent.violated(field, "field " + field.getFullName()));
              }
            }
            for (JavaMethod method : type.getMethods()) {
              if (!method
                      .getModifiers()
                      .contains(com.tngtech.archunit.core.domain.JavaModifier.SYNTHETIC)
                  && !method.getName().startsWith("lambda$")
                  && swedish(method.getName(), swedish)) {
                events.add(SimpleConditionEvent.violated(method, "method " + method.getFullName()));
              }
            }
          }
        };
    return classes()
        .that()
        .resideInAnyPackage(packages)
        .should(english)
        .as("names in " + String.join(", ", roots) + " are in English (FX_R18.18)");
  }
}
