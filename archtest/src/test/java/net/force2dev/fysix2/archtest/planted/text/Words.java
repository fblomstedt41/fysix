package net.force2dev.fysix2.archtest.planted.text;

/**
 * Fixture: writes interface words in Swedish in the code on purpose, beside literals that are no
 * interface text. Never used by the game; {@code ArchitectureTest} requires the rule on Swedish
 * literals to report exactly the planted words.
 */
public final class Words {

  private static final System.Logger LOG = System.getLogger(Words.class.getName());

  private Words() {}

  // "Avsluta" in a comment is not code.
  static String quitRow() {
    return "Avsluta";
  }

  static String shieldLine(int shield) {
    return "Sköld " + shield;
  }

  // A slash does not make words a file name.
  static String panelKeys() {
    return "W/S väljer, A/D ändrar";
  }

  static String logged(String file) {
    LOG.log(System.Logger.Level.WARNING, "Rekorden gick inte att läsa: " + file);
    return "levels/grottan.json";
  }

  static String english() {
    return "Quit";
  }
}
