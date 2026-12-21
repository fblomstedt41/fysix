package net.force2dev.fysix2.lab;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/** Runs the physics lab and writes its report. Started by the Gradle task {@code labb}. */
public final class LabRunner {

  private LabRunner() {}

  /**
   * Runs every scene and writes the report.
   *
   * @param args the assets directory and the output directory
   * @throws IOException if the report cannot be written
   */
  @SuppressWarnings("SystemOut") // A command line tool: its result goes to the console.
  public static void main(String[] args) throws IOException {
    if (args.length != 2) {
      System.err.println("usage: LabRunner <assets directory> <output directory>");
      System.exit(2);
    }
    List<SceneResult> results = Lab.runAll(Path.of(args[0]));
    Path out = Path.of(args[1]);
    Report.write(results, out);
    System.out.println("labb: rapporten finns i " + out.resolve("rapport.md"));
    for (SceneResult result : results) {
      for (Measurement m : result.measurements()) {
        if (!m.ok()) {
          System.out.println(
              "labb: "
                  + (m.kind() == Measurement.Kind.REQUIREMENT
                      ? "KRAV EJ UPPFYLLT"
                      : "riktvärde avviker")
                  + ": "
                  + result.title()
                  + ": "
                  + m.name()
                  + " = "
                  + Measurement.number(m.value())
                  + " "
                  + m.unit()
                  + "; "
                  + m.expected());
        }
      }
    }
    int failed = Report.failedRequirements(results);
    if (failed > 0) {
      System.err.println("labb: " + failed + " krav håller inte");
      System.exit(1);
    }
  }
}
