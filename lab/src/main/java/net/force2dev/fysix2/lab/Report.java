package net.force2dev.fysix2.lab;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/** Writes what the lab found: a report to read, the diagrams, and the values as a table file. */
final class Report {

  private Report() {}

  static int failedRequirements(List<SceneResult> results) {
    int failed = 0;
    for (SceneResult result : results) {
      for (Measurement m : result.measurements()) {
        failed += m.kind() == Measurement.Kind.REQUIREMENT && !m.ok() ? 1 : 0;
      }
    }
    return failed;
  }

  private static int count(List<SceneResult> results, Measurement.Kind kind, boolean onlyOk) {
    int n = 0;
    for (SceneResult result : results) {
      for (Measurement m : result.measurements()) {
        n += m.kind() == kind && (!onlyOk || m.ok()) ? 1 : 0;
      }
    }
    return n;
  }

  static String markdown(List<SceneResult> results) {
    StringBuilder out = new StringBuilder();
    out.append("# Fysiklabbet\n\n");
    out.append(
        "Skriven av `./gradlew labb`. Scenerna körs mot simuleringens publika gränssnitt med de"
            + " medföljande avstämningsvärdena (`assets/data/tuning.json`).\n\n");
    out.append(
        String.format(
            Locale.ROOT,
            "**Krav:** %d av %d uppfyllda. **Riktvärden:** %d av %d inom tolerans.%n%n",
            count(results, Measurement.Kind.REQUIREMENT, true),
            count(results, Measurement.Kind.REQUIREMENT, false),
            count(results, Measurement.Kind.GUIDE, true),
            count(results, Measurement.Kind.GUIDE, false)));
    out.append(
        "Ett *krav* som inte håller gör att labbet fallerar. Ett *riktvärde* kommer ur kapitel 21,"
            + " som säger att förslagen inte är prövade: en avvikelse är något att ta ställning"
            + " till, inte ett fel i sig.\n");
    for (SceneResult result : results) {
      out.append("\n## ").append(result.title()).append("\n\n");
      out.append(result.about()).append("\n\n");
      out.append("| Mått | Värde | Jämförs med | Slag | Utfall |\n|---|---|---|---|---|\n");
      for (Measurement m : result.measurements()) {
        String outcome =
            switch (m.kind()) {
              case REQUIREMENT -> m.ok() ? "uppfyllt" : "**EJ UPPFYLLT**";
              case GUIDE -> m.ok() ? "inom" : "**avviker**";
              case INFO -> "–";
            };
        out.append(
            String.format(
                Locale.ROOT,
                "| %s | %s%s | %s | %s | %s |%n",
                m.name(),
                Measurement.number(m.value()),
                m.unit().isEmpty() ? "" : " " + m.unit(),
                m.expected(),
                m.kind().label(),
                outcome));
      }
      for (Plot plot : result.plots()) {
        out.append("\n![").append(plot.title()).append("](").append(plot.file()).append(")\n");
      }
    }
    return out.toString();
  }

  static String csv(List<SceneResult> results) {
    StringBuilder out = new StringBuilder("scen;mått;värde;enhet;slag;utfall\n");
    for (SceneResult result : results) {
      for (Measurement m : result.measurements()) {
        out.append(
            String.format(
                Locale.ROOT,
                "%s;%s;%s;%s;%s;%s%n",
                result.id(),
                m.name(),
                Double.toString(m.value()),
                m.unit(),
                m.kind().label(),
                m.ok() ? "ok" : "avviker"));
      }
    }
    return out.toString();
  }

  static void write(List<SceneResult> results, Path directory) throws IOException {
    Files.createDirectories(directory);
    Files.writeString(directory.resolve("rapport.md"), markdown(results), StandardCharsets.UTF_8);
    Files.writeString(directory.resolve("matvarden.csv"), csv(results), StandardCharsets.UTF_8);
    for (SceneResult result : results) {
      for (Plot plot : result.plots()) {
        Files.writeString(directory.resolve(plot.file()), plot.toSvg(), StandardCharsets.UTF_8);
      }
    }
  }
}
