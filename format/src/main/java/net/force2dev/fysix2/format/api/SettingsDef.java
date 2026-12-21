package net.force2dev.fysix2.format.api;

import java.util.List;
import java.util.Map;

/**
 * The player's settings, kept between runs: controls per player, sound, picture, flight aid, text
 * and, since version 3, the colours for the player's colour vision and fewer flashes (FX_R16.06,
 * FX_R02.05, FX_R16.10), whether a race shows the ghost of the best lap (FX_R09.06), whether the
 * background grid is shown (FX_R14.10), and whether thrust and the ability are held or toggled
 * (FX_R16.10). Written by the game; read strictly, like every other file.
 *
 * @param formatVersion version of the file format, see {@link FormatVersion}
 * @param players the controls of player 1 to 4, in order
 * @param volumeAll the volume of everything, 0 to 1 (FX_R15.07)
 * @param volumeEffects the volume of the sound effects, 0 to 1
 * @param volumeMusic the volume of the music, 0 to 1
 * @param volumeInterface the volume of the interface sounds, 0 to 1
 * @param fullscreen true for full screen at the display's own resolution (FX_R16.07)
 * @param vsync true to wait for the display between frames
 * @param distortion how much the shockwaves bend the picture, 0 to 1 (FX_R14.16)
 * @param shake how much the picture shakes at an explosion, 0 to 1 (FX_R08.15)
 * @param flashes how bright the flashes of explosions are, 0 to 1
 * @param particles how much exhaust, sparks and smoke are drawn, 0 to 1
 * @param predictedPath true to show the predicted path where the rule set allows it
 * @param autoZoom true for the automatic zoom where the rule set allows it (FX_R08.11)
 * @param zoom the player's own zoom factor on top of the camera's, 0.25 to 8
 * @param splitScreen true to split the screen from the start in local play (FX_R08.12)
 * @param language the language of the interface, such as {@code "sv"}
 * @param textScale the size of the interface text, 0.75 to 2 (FX_R16.15)
 * @param colourVision the colours for the player's colour vision: one of {@link #COLOUR_VISIONS}
 *     (FX_R16.10, docs/adr/0100)
 * @param fewerFlashes true for fewer and softer flashes: no shake, explosions' flashes and their
 *     light dimmed, and a protected ship not blinking (FX_R16.10, docs/adr/0100)
 * @param ghost true to show the ghost of the best lap in a race (FX_R09.06, docs/adr/0106); in
 *     version 3, and true for a file of an older version
 * @param grid true to show the background grid that bends toward the bodies (FX_R14.10,
 *     docs/adr/0105)
 * @param toggleThrust true when a press of the thrust key or a pull of the throttle turns the
 *     engine on and the next turns it off; false when the engine runs while held (FX_R16.10,
 *     docs/adr/0103)
 * @param toggleAbility true when a press of the ability's button turns an ability that acts while
 *     held, the brake, on and the next turns it off; false when it acts while held (FX_R16.10,
 *     docs/adr/0103)
 * @param windowSize the window's size when not full screen: one of {@link #WINDOW_SIZES}, in
 *     version 4, and {@link #DEFAULT_WINDOW} for a file of an older version (FX_R16.06,
 *     docs/adr/0133)
 * @param padButtons for each of the four players, the gamepad button the player chose for an
 *     action, by the action's name and the button's; an action not named keeps the gamepad's
 *     default buttons, so an empty map is the default layout (FX_R02.05, docs/adr/0133); in version
 *     4
 */
public record SettingsDef(
    int formatVersion,
    List<PlayerControlsDef> players,
    double volumeAll,
    double volumeEffects,
    double volumeMusic,
    double volumeInterface,
    boolean fullscreen,
    boolean vsync,
    double distortion,
    double shake,
    double flashes,
    double particles,
    boolean predictedPath,
    boolean autoZoom,
    double zoom,
    boolean splitScreen,
    String language,
    double textScale,
    String colourVision,
    boolean fewerFlashes,
    boolean ghost,
    boolean grid,
    boolean toggleThrust,
    boolean toggleAbility,
    String windowSize,
    List<Map<String, String>> padButtons) {

  /** The players at one computer, each with their own controls. */
  public static final int PLAYERS = 4;

  /** The window the game opens with, as it always did (docs/adr/0070). */
  public static final String DEFAULT_WINDOW = "1280x720";

  /** The word for a window as large as the screen it is on (docs/adr/0133). */
  public static final String SCREEN_WINDOW = "screen";

  /**
   * The window sizes a player can choose, width by height in the screen's points, smallest first,
   * and last a window as large as the screen (FX_R16.06, docs/adr/0133).
   */
  public static final List<String> WINDOW_SIZES =
      List.of(DEFAULT_WINDOW, "1600x900", "1920x1080", SCREEN_WINDOW);

  /** No player's own gamepad buttons: the default layout for all four. */
  public static final List<Map<String, String>> DEFAULT_PAD_BUTTONS =
      List.of(
          java.util.Collections.emptyMap(),
          java.util.Collections.emptyMap(),
          java.util.Collections.emptyMap(),
          java.util.Collections.emptyMap());

  /**
   * The word for style B's own colours, which a player has until they choose others (docs/adr/0100,
   * addendum 2026-12-10: the one place it is written).
   */
  public static final String NORMAL_COLOURS = "normal";

  /**
   * The colours a player can choose for their colour vision: style B's own, those for red-green and
   * those for blue-yellow colour blindness (docs/adr/0100).
   */
  public static final List<String> COLOUR_VISIONS =
      List.of(NORMAL_COLOURS, "redGreen", "blueYellow");

  /** Copies the lists, keeping the order of each player's buttons. */
  public SettingsDef {
    players = List.copyOf(players);
    List<Map<String, String>> buttons = new java.util.ArrayList<>();
    for (Map<String, String> player : padButtons) {
      buttons.add(java.util.Collections.unmodifiableMap(new java.util.LinkedHashMap<>(player)));
    }
    padButtons = java.util.Collections.unmodifiableList(buttons);
  }

  /**
   * Settings without release 1.0's fields, each at its default: the window the game always opened
   * and the gamepad's default buttons for every player (docs/adr/0133).
   *
   * @param formatVersion the field of the same name
   * @param players the field of the same name
   * @param volumeAll the field of the same name
   * @param volumeEffects the field of the same name
   * @param volumeMusic the field of the same name
   * @param volumeInterface the field of the same name
   * @param fullscreen the field of the same name
   * @param vsync the field of the same name
   * @param distortion the field of the same name
   * @param shake the field of the same name
   * @param flashes the field of the same name
   * @param particles the field of the same name
   * @param predictedPath the field of the same name
   * @param autoZoom the field of the same name
   * @param zoom the field of the same name
   * @param splitScreen the field of the same name
   * @param language the field of the same name
   * @param textScale the field of the same name
   * @param colourVision the field of the same name
   * @param fewerFlashes the field of the same name
   * @param ghost the field of the same name
   * @param grid the field of the same name
   * @param toggleThrust the field of the same name
   * @param toggleAbility the field of the same name
   */
  public SettingsDef(
      int formatVersion,
      List<PlayerControlsDef> players,
      double volumeAll,
      double volumeEffects,
      double volumeMusic,
      double volumeInterface,
      boolean fullscreen,
      boolean vsync,
      double distortion,
      double shake,
      double flashes,
      double particles,
      boolean predictedPath,
      boolean autoZoom,
      double zoom,
      boolean splitScreen,
      String language,
      double textScale,
      String colourVision,
      boolean fewerFlashes,
      boolean ghost,
      boolean grid,
      boolean toggleThrust,
      boolean toggleAbility) {
    this(
        formatVersion,
        players,
        volumeAll,
        volumeEffects,
        volumeMusic,
        volumeInterface,
        fullscreen,
        vsync,
        distortion,
        shake,
        flashes,
        particles,
        predictedPath,
        autoZoom,
        zoom,
        splitScreen,
        language,
        textScale,
        colourVision,
        fewerFlashes,
        ghost,
        grid,
        toggleThrust,
        toggleAbility,
        DEFAULT_WINDOW,
        DEFAULT_PAD_BUTTONS);
  }

  /**
   * These settings with another window size (docs/adr/0133).
   *
   * @param size one of {@link #WINDOW_SIZES}
   * @return the settings with that size
   */
  public SettingsDef withWindowSize(String size) {
    return new SettingsDef(
        formatVersion,
        players,
        volumeAll,
        volumeEffects,
        volumeMusic,
        volumeInterface,
        fullscreen,
        vsync,
        distortion,
        shake,
        flashes,
        particles,
        predictedPath,
        autoZoom,
        zoom,
        splitScreen,
        language,
        textScale,
        colourVision,
        fewerFlashes,
        ghost,
        grid,
        toggleThrust,
        toggleAbility,
        size,
        padButtons);
  }

  /**
   * These settings with other gamepad buttons for the players (docs/adr/0133).
   *
   * @param buttons for each of the four players, the buttons they chose
   * @return the settings with those buttons
   */
  public SettingsDef withPadButtons(List<Map<String, String>> buttons) {
    return new SettingsDef(
        formatVersion,
        players,
        volumeAll,
        volumeEffects,
        volumeMusic,
        volumeInterface,
        fullscreen,
        vsync,
        distortion,
        shake,
        flashes,
        particles,
        predictedPath,
        autoZoom,
        zoom,
        splitScreen,
        language,
        textScale,
        colourVision,
        fewerFlashes,
        ghost,
        grid,
        toggleThrust,
        toggleAbility,
        windowSize,
        buttons);
  }

  /**
   * Settings without W9's later fields, each at its default: the ghost of the best lap shown in a
   * race (docs/adr/0106), the background grid shown (docs/adr/0105), and thrust and the ability
   * held, as the game had them before the choice (docs/adr/0103). Parts of W9 that add a field give
   * it its default here.
   *
   * @param formatVersion the field of the same name
   * @param players the field of the same name
   * @param volumeAll the field of the same name
   * @param volumeEffects the field of the same name
   * @param volumeMusic the field of the same name
   * @param volumeInterface the field of the same name
   * @param fullscreen the field of the same name
   * @param vsync the field of the same name
   * @param distortion the field of the same name
   * @param shake the field of the same name
   * @param flashes the field of the same name
   * @param particles the field of the same name
   * @param predictedPath the field of the same name
   * @param autoZoom the field of the same name
   * @param zoom the field of the same name
   * @param splitScreen the field of the same name
   * @param language the field of the same name
   * @param textScale the field of the same name
   * @param colourVision the field of the same name
   * @param fewerFlashes the field of the same name
   */
  public SettingsDef(
      int formatVersion,
      List<PlayerControlsDef> players,
      double volumeAll,
      double volumeEffects,
      double volumeMusic,
      double volumeInterface,
      boolean fullscreen,
      boolean vsync,
      double distortion,
      double shake,
      double flashes,
      double particles,
      boolean predictedPath,
      boolean autoZoom,
      double zoom,
      boolean splitScreen,
      String language,
      double textScale,
      String colourVision,
      boolean fewerFlashes) {
    this(
        formatVersion,
        players,
        volumeAll,
        volumeEffects,
        volumeMusic,
        volumeInterface,
        fullscreen,
        vsync,
        distortion,
        shake,
        flashes,
        particles,
        predictedPath,
        autoZoom,
        zoom,
        splitScreen,
        language,
        textScale,
        colourVision,
        fewerFlashes,
        true,
        true,
        false,
        false);
  }

  /**
   * Settings with one share for all the effects, as version 1 had, style B's own colours ({@link
   * #NORMAL_COLOURS}) and every flash (no fewer flashes).
   *
   * @param formatVersion version of the file format
   * @param players the controls of player 1 to 4
   * @param volumeAll the volume of everything
   * @param volumeEffects the volume of the sound effects
   * @param volumeMusic the volume of the music
   * @param volumeInterface the volume of the interface sounds
   * @param fullscreen true for full screen
   * @param vsync true to wait for the display between frames
   * @param effects the share of every effect, 0 to 1
   * @param predictedPath true to show the predicted path
   * @param autoZoom true for the automatic zoom
   * @param zoom the player's own zoom factor
   * @param splitScreen true to split the screen from the start
   * @param language the language of the interface
   * @param textScale the size of the interface text
   */
  public SettingsDef(
      int formatVersion,
      List<PlayerControlsDef> players,
      double volumeAll,
      double volumeEffects,
      double volumeMusic,
      double volumeInterface,
      boolean fullscreen,
      boolean vsync,
      double effects,
      boolean predictedPath,
      boolean autoZoom,
      double zoom,
      boolean splitScreen,
      String language,
      double textScale) {
    this(
        formatVersion,
        players,
        volumeAll,
        volumeEffects,
        volumeMusic,
        volumeInterface,
        fullscreen,
        vsync,
        effects,
        effects,
        effects,
        effects,
        predictedPath,
        autoZoom,
        zoom,
        splitScreen,
        language,
        textScale,
        NORMAL_COLOURS,
        false,
        true,
        true,
        false,
        false);
  }

  /**
   * The largest of the four effect shares, for code that sets them all at once.
   *
   * @return 0 to 1
   */
  public double effects() {
    return StrictMath.max(StrictMath.max(distortion, shake), StrictMath.max(flashes, particles));
  }

  /**
   * The controls of one player.
   *
   * @param device {@code "keyboard"}, or {@code "gamepad1"} to {@code "gamepad4"}
   * @param steering how a gamepad steers: {@code "turn"} with left and right, or {@code "point"},
   *     where the ship turns toward the stick (FX_R02.04)
   * @param keys the key for each action, by the action's name; a missing action has no key
   */
  public record PlayerControlsDef(String device, String steering, Map<String, String> keys) {

    /** Copies the map, keeping its order. */
    public PlayerControlsDef {
      keys = java.util.Collections.unmodifiableMap(new java.util.LinkedHashMap<>(keys));
    }
  }
}
