package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.MissionDef;

/**
 * The words of the shipped missions, campaigns and levels in the language in force (FX_R16.09,
 * docs/adr/0103): the file of names per language holds them by keys made of the file's name, and a
 * language without a file of names, Swedish, shows the files' own words. A mission, campaign or
 * level of the player's own has no key and shows its own words in either language.
 *
 * <p>The keys: {@code missions.<file>.name}, {@code .briefing}, {@code .summaryWon}, {@code
 * .summaryLost}, {@code .texts.<id>} and {@code .goals.<id>}; {@code campaigns.<file>.name} and
 * {@code .description}; {@code levels.<file>.description}. A file's name loses its dashes to a
 * capital ({@link GameData#camel}); an id is made a part of a key by {@link #part}.
 */
final class MissionWords {

  private MissionWords() {}

  /**
   * The key of a shipped file's words, such as {@code missions.kroktaSkott} for {@code
   * missions/krokta-skott.json}.
   *
   * @param kind the first part of the key, such as {@code missions}
   * @param path the file, or empty for none
   * @return the key, or null for no file
   */
  static String key(String kind, String path) {
    if (path == null || path.isEmpty()) {
      return null;
    }
    String file = path.substring(path.lastIndexOf('/') + 1);
    if (file.endsWith(".json")) {
      file = file.substring(0, file.length() - 5);
    }
    return kind + "." + GameData.camel(file);
  }

  /**
   * An id of a mission's text or goal as a part of a key: å and ä as a, ö as o, and each word after
   * the first starting with a capital, such as {@code iStorzonNord} for {@code "i störzon nord"}.
   *
   * @param id the id
   * @return the part, starting with a small letter
   */
  static String part(String id) {
    String plain =
        id.replace('å', 'a')
            .replace('ä', 'a')
            .replace('ö', 'o')
            .replace('Å', 'A')
            .replace('Ä', 'A')
            .replace('Ö', 'O')
            .replace('é', 'e');
    StringBuilder out = new StringBuilder();
    for (String word : plain.split("[^A-Za-z0-9]+", -1)) {
      if (word.isEmpty()) {
        continue;
      }
      out.append(
          out.isEmpty()
              ? Character.toLowerCase(word.charAt(0))
              : Character.toUpperCase(word.charAt(0)));
      out.append(word, 1, word.length());
    }
    if (out.isEmpty() || !Character.isLetter(out.charAt(0))) {
      out.insert(0, 'n');
    }
    return out.toString();
  }

  /**
   * Every key of a mission's words, with the mission's own word for each, in the order they stand
   * in the file.
   *
   * @param mission the mission
   * @param key the mission's key, see {@link #key}
   * @return the keys and words
   */
  static java.util.Map<String, String> keys(MissionDef mission, String key) {
    java.util.Map<String, String> keys = new java.util.LinkedHashMap<>();
    keys.put(key + ".name", mission.name());
    keys.put(key + ".briefing", mission.briefing());
    for (MissionDef.Text text : mission.texts()) {
      keys.put(key + ".texts." + part(text.id()), text.text());
    }
    for (MissionDef.Goal goal : mission.goals()) {
      keys.put(key + ".goals." + part(goal.id()), goal.text());
    }
    keys.put(key + ".summaryWon", mission.summaryWon());
    keys.put(key + ".summaryLost", mission.summaryLost());
    return keys;
  }

  /**
   * A mission with its words in the language of the texts: each word the file of names has under
   * the mission's key, the mission's own where it has none. Everything else is the same.
   *
   * @param mission the mission, or null
   * @param key the mission's key, see {@link #key}; null for a mission of the player's own
   * @param texts the interface's texts in the language in force
   * @return the mission in that language; the same mission when it has no key or is null
   */
  static MissionDef in(MissionDef mission, String key, Texts texts) {
    if (mission == null || key == null) {
      return mission;
    }
    List<MissionDef.Text> words = new ArrayList<>();
    for (MissionDef.Text text : mission.texts()) {
      words.add(
          new MissionDef.Text(
              text.id(), texts.named(key + ".texts." + part(text.id()), text.text())));
    }
    List<MissionDef.Goal> goals = new ArrayList<>();
    for (MissionDef.Goal g : mission.goals()) {
      goals.add(
          new MissionDef.Goal(
              g.id(),
              g.type(),
              texts.named(key + ".goals." + part(g.id()), g.text()),
              g.required(),
              g.hidden(),
              g.timeLimit(),
              g.fuelLimit(),
              g.place(),
              g.objects(),
              g.group(),
              g.count(),
              g.minSpeed(),
              g.maxSpeed(),
              g.land(),
              g.minHull(),
              g.seconds(),
              g.body(),
              g.sling(),
              g.sight(),
              g.engineSight(),
              g.maxDamage()));
    }
    return new MissionDef(
        mission.formatVersion(),
        texts.named(key + ".name", mission.name()),
        mission.level(),
        texts.named(key + ".briefing", mission.briefing()),
        mission.start(),
        mission.timeLimit(),
        mission.counters(),
        mission.flags(),
        mission.timers(),
        words,
        goals,
        mission.events(),
        mission.stars(),
        texts.named(key + ".summaryWon", mission.summaryWon()),
        texts.named(key + ".summaryLost", mission.summaryLost()));
  }
}
