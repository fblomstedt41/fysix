package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.format.api.LooksDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** Every look of every kind has a name of its own on the profile's page, in both languages. */
class LookWordsTest {

  private static final Map<String, Texts> LANGUAGES =
      Texts.read(
          path -> {
            try {
              return java.nio.file.Files.readAllBytes(
                  java.nio.file.Path.of(System.getProperty("fysix.assets")).resolve(path));
            } catch (java.io.IOException e) {
              throw new java.io.UncheckedIOException(e);
            }
          });

  @Test
  @Krav("FX_R13.12")
  void everyLookOfEveryKindHasANameOfItsOwn() {
    for (String language : List.of("sv", "en")) {
      Texts texts = LANGUAGES.get(language);
      for (String kind : LooksDef.KINDS) {
        List<String> words = new ArrayList<>();
        for (String id : LooksDef.ids(kind)) {
          words.add(GameFlow.lookWord(texts, kind, id));
        }
        assertEquals(
            words.size(), words.stream().distinct().count(), language + " " + kind + ": " + words);
      }
    }
  }
}
