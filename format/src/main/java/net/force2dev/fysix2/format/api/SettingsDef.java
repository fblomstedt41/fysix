package net.force2dev.fysix2.format.api;

import java.util.List;
import java.util.Map;

/**
 * The player's settings, kept between runs: controls per player, sound, picture, flight aid and
 * text (FX_R16.06, FX_R02.05). Written by the game; read strictly, like every other file.
 *
 * @param formatVersion version of the file format, see {@link FormatVersion}
 * @param players the controls of player 1 to 4, in order
 * @param volumeAll the volume of everything, 0 to 1 (FX_R15.07)
 * @param volumeEffects the volume of the sound effects, 0 to 1
 * @param volumeMusic the volume of the music, 0 to 1
 * @param volumeInterface the volume of the interface sounds, 0 to 1
 * @param fullscreen true for full screen at the display's own resolution (FX_R16.07)
 * @param vsync true to wait for the display between frames
 * @param effects how much of the effects is drawn, 0 to 1
 * @param predictedPath true to show the predicted path where the rule set allows it
 * @param autoZoom true for the automatic zoom where the rule set allows it (FX_R08.11)
 * @param zoom the player's own zoom factor on top of the camera's, 0.25 to 8
 * @param splitScreen true to split the screen from the start in local play (FX_R08.12)
 * @param language the language of the interface, such as {@code "sv"}
 * @param textScale the size of the interface text, 0.75 to 2 (FX_R16.15)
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
    double effects,
    boolean predictedPath,
    boolean autoZoom,
    double zoom,
    boolean splitScreen,
    String language,
    double textScale) {

  /** Copies the list. */
  public SettingsDef {
    players = List.copyOf(players);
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
