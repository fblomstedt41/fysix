package net.force2dev.fysix2.clientcore.api;

/**
 * The game's sounds, each its own (FX_R15.02). Each is made from a parameter file and lies as a
 * file under {@code assets/sounds}, named by its id, that can be replaced (FX_R15.10, FX_R15.11).
 * The layers of the music lie there too, made from the parameter file of their piece of music
 * (docs/adr/0101).
 */
public enum Sound {
  /** The engine: one sound for as long as the ship lives, following the throttle (FX_R15.01). */
  ENGINE("engine"),
  /** A shot fired by the cannon, or by a weapon without a shot of its own. */
  SHOT("shot"),
  /** A hit on the shield. */
  SHIELD_HIT("shield-hit"),
  /** A hit on the hull. */
  HULL_HIT("hull-hit"),
  /** A ship hitting a wall or a body. */
  CONTACT("contact"),
  /** Two ships running into each other. */
  BUMP("bump"),
  /** A ship destroyed. */
  EXPLOSION("explosion"),
  /** A ship landing. */
  LANDING("landing"),
  /** A destroyed ship coming back. */
  RESPAWN("respawn"),
  /** The warning for a hull that is nearly gone. */
  LOW_HULL("warning-hull"),
  /** The warning for a tank that is nearly empty. */
  LOW_FUEL("warning-fuel"),
  /** A wave of the mode Waves coming in: heard by all, from no side (FX_R09.01.04). */
  WAVE("wave"),
  /** Moving through a menu. */
  MENU_MOVE("menu-move"),
  /** Choosing in a menu. */
  MENU_CHOOSE("menu-choose"),
  /** Going back in a menu. */
  MENU_BACK("menu-back"),
  /** A character typed on a mission's message board (FX_R10.07). */
  TYPE("type"),
  /**
   * The gravity tone: a low tone, always running in a match, that grows with the pull where the
   * players' ships are (FX_R15.04, docs/adr/0101).
   */
  GRAVITY("gravity"),
  /** A pressure wave passing the camera (FX_R15.05). */
  THUMP("thump"),
  /** A rising tone when a sling has given its bonus (FX_R14.15). */
  SLING("sling"),
  /**
   * A tone, always running in a match, heard and rising as a player's ship goes over the soft limit
   * of speed (FX_R14.15).
   */
  SPEED("speed"),
  /** A ship taking a pickup (docs/adr/0134). */
  PICKUP("pickup"),
  /**
   * A tone heard while a landed ship's tank fills on a pad, from the loudest such ship
   * (docs/adr/0134).
   */
  REFUEL("refuel"),
  /**
   * A homing missile seeking in flight, heard from the loudest one while any flies (docs/adr/0134).
   * A weapon's sound in flight is named {@code flight-<weapon>}.
   */
  MISSILE_FLIGHT("flight-missile"),
  /**
   * The spreader's shot (docs/adr/0134). A weapon's own shot is named {@code shot-<weapon>}; a
   * weapon without one, the cannon among them, is heard as {@link #SHOT}.
   */
  SHOT_SPREADER("shot-spreader"),
  /** The rocket's shot. */
  SHOT_ROCKET("shot-rocket"),
  /** The homing missile's launch. */
  SHOT_MISSILE("shot-missile"),
  /** The laser's beam. */
  SHOT_LASER("shot-laser"),
  /** A bomb dropped. */
  SHOT_BOMB("shot-bomb"),
  /** A mine laid. */
  SHOT_MINE("shot-mine"),
  /**
   * The calm layer of the music Drift (FX_R15.06). Each piece of music is three sounds that loop
   * together, made from {@code music/<piece>.json}; this and the eight below.
   */
  MUSIC_DRIFT_CALM("music-drift-calm"),
  /** The layer of tension of the music Drift. */
  MUSIC_DRIFT_TENSION("music-drift-tension"),
  /** The layer of battle of the music Drift. */
  MUSIC_DRIFT_BATTLE("music-drift-battle"),
  /** The calm layer of the music Orbit. */
  MUSIC_ORBIT_CALM("music-orbit-calm"),
  /** The layer of tension of the music Orbit. */
  MUSIC_ORBIT_TENSION("music-orbit-tension"),
  /** The layer of battle of the music Orbit. */
  MUSIC_ORBIT_BATTLE("music-orbit-battle"),
  /** The calm layer of the music Pursuit. */
  MUSIC_PURSUIT_CALM("music-pursuit-calm"),
  /** The layer of tension of the music Pursuit. */
  MUSIC_PURSUIT_TENSION("music-pursuit-tension"),
  /** The layer of battle of the music Pursuit. */
  MUSIC_PURSUIT_BATTLE("music-pursuit-battle");

  private final String id;

  Sound(String id) {
    this.id = id;
  }

  /**
   * The name of the sound's files: {@code sounds/<id>.wav}, and its parameters in {@code
   * sounds/<id>.json}; a layer of music, {@code music-<piece>-<layer>}, has its parameters in its
   * piece's {@code music/<piece>.json}.
   *
   * @return the id
   */
  public String id() {
    return id;
  }
}
