package net.force2dev.fysix2.clientcore.internal;

/**
 * A message board (FX_R10.07): a text typed out character by character at a rate, from the client's
 * tuning ({@code board.charsPerSecond}). The one who shows it is told how many characters were
 * typed, to sound each; a space is typed without a sound.
 */
final class MessageBoard {

  private final double rate;
  private String text = "";

  /** How many characters are shown, with the part of the next one under way. */
  private double shown;

  /**
   * A board.
   *
   * @param charactersPerSecond how fast it types
   */
  MessageBoard(double charactersPerSecond) {
    this.rate = charactersPerSecond;
  }

  /** Starts typing a new text, from its first character. */
  void show(String words) {
    text = words;
    shown = 0;
  }

  /**
   * Types on for a while.
   *
   * @param seconds the time since the board last typed
   * @return how many characters other than spaces became visible
   */
  int type(double seconds) {
    int before = (int) shown;
    shown = Math.min(text.length(), shown + seconds * rate);
    int typed = 0;
    for (int c = before; c < (int) shown; c++) {
      typed += Character.isWhitespace(text.charAt(c)) ? 0 : 1;
    }
    return typed;
  }

  /** Shows the whole text at once. */
  void finish() {
    shown = text.length();
  }

  /** Tells whether the whole text is shown. */
  boolean done() {
    return (int) shown >= text.length();
  }

  /** The part of the text typed so far. */
  String visible() {
    return text.substring(0, (int) shown);
  }
}
