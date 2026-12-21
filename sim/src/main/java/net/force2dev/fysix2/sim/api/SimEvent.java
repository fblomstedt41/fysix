package net.force2dev.fysix2.sim.api;

/**
 * Something that happened during a simulation step and that the outside may care about.
 *
 * <p>Events are the only way information leaves the simulation besides the read-only {@link
 * WorldView}. Sound, effects, statistics, quest messages, replays and the network all listen here
 * (FX_R18.19). The set of events is closed: every event is one of the records below. New records
 * may be added; existing ones do not change meaning.
 */
public sealed interface SimEvent
    permits SimEvent.Collided,
        SimEvent.Landed,
        SimEvent.Crushed,
        SimEvent.Exploded,
        SimEvent.SlingBonus,
        SimEvent.Fired,
        SimEvent.Damaged,
        SimEvent.Destroyed,
        SimEvent.ObjectDestroyed,
        SimEvent.ShipsCollided,
        SimEvent.Respawned,
        SimEvent.MatchOver,
        SimEvent.GatePassed,
        SimEvent.EquipmentChanged,
        SimEvent.TurretFired,
        SimEvent.PickedUp,
        SimEvent.WaveBegan,
        SimEvent.EventFired,
        SimEvent.MissionText,
        SimEvent.GoalChanged,
        SimEvent.CameraMoved,
        SimEvent.MissionSound,
        SimEvent.CheckpointSaved,
        SimEvent.ObjectReset,
        SimEvent.TetherReleased,
        SimEvent.Aerobatics,
        SimEvent.Beamed,
        SimEvent.Jumped,
        SimEvent.WentThrough,
        SimEvent.BrokeOff,
        SimEvent.ShieldPulsed,
        SimEvent.ObjectTaken,
        SimEvent.ObjectDropped,
        SimEvent.FlagReturned,
        SimEvent.Scored {

  /**
   * The step in which the event happened.
   *
   * @return the tick number
   */
  long tick();

  /** What moved into something. */
  enum Mover {
    /** A ship. */
    SHIP,
    /** A loose object. */
    FREE_BODY
  }

  /** What was hit. */
  enum Surface {
    /** A wall. */
    WALL,
    /** A planet or moon. */
    BODY,
    /** A loose object, such as a stone or an asteroid (FX_R01.03). */
    OBJECT
  }

  /**
   * A ship or loose object hit a wall, a body or a loose object.
   *
   * @param tick the step in which it happened
   * @param mover what kind of object moved
   * @param moverIndex the ship's slot or the free body's index
   * @param surface what kind of thing was hit
   * @param surfaceId the id of the wall, body or loose object
   * @param x x of the mover's centre at contact
   * @param y y of the mover's centre at contact
   * @param impactSpeed speed toward the surface just before contact, measured against the surface's
   *     own motion, in e/s
   */
  record Collided(
      long tick,
      Mover mover,
      int moverIndex,
      Surface surface,
      String surfaceId,
      double x,
      double y,
      double impactSpeed)
      implements SimEvent {}

  /**
   * A ship came down softly and upright enough to stay where it touched (FX_R02.11). It then sits
   * on the surface and follows it until the engine is used.
   *
   * @param tick the step in which it happened
   * @param slot the ship's slot
   * @param surface what kind of thing it landed on
   * @param surfaceId the id of the wall or body
   * @param speed speed toward the surface at touchdown, measured against the surface's own motion,
   *     in e/s
   */
  record Landed(long tick, int slot, Surface surface, String surfaceId, double speed)
      implements SimEvent {}

  /**
   * A ship or loose object was caught between a moving body and a wall with no room to get out of
   * the way, and is now inside the body (FX_R04.28). Reported once, in the step where it begins.
   *
   * @param tick the step in which it happened
   * @param mover what kind of object was caught
   * @param moverIndex the ship's slot or the free body's index
   * @param bodyId the id of the body that ran over it
   */
  record Crushed(long tick, Mover mover, int moverIndex, String bodyId) implements SimEvent {}

  /**
   * An explosion went off, and its shockwave starts from the centre (FX_R14.01). The wave is in
   * {@link WorldView#wave(int)} until its front has passed its reach.
   *
   * @param tick the step in which it happened
   * @param x x of its centre
   * @param y y of its centre
   * @param impulse the push the wave gives at its centre, in mass units times e/s; an object's
   *     change of speed is this, falling evenly to nothing at the reach, over its mass
   * @param frontSpeed how fast the front travels, in e/s
   * @param frontWidth how thick the front is, in e
   * @param reach how far the front travels
   */
  record Exploded(
      long tick,
      double x,
      double y,
      double impulse,
      double frontSpeed,
      double frontWidth,
      double reach)
      implements SimEvent {}

  /**
   * A ship left a body it had swung around and was given the body's slingshot bonus (FX_R04.14).
   *
   * @param tick the step in which it happened
   * @param slot the ship's slot
   * @param bodyId the id of the body
   * @param gain the speed added in the ship's direction of travel, in e/s
   * @param sweptDegrees how far around the body the ship went while close to it, at most 180
   */
  record SlingBonus(long tick, int slot, String bodyId, double gain, double sweptDegrees)
      implements SimEvent {}

  /** What hurt a ship. */
  enum DamageCause {
    /** A shot. */
    SHOT,
    /** Hitting a wall, or touching a deadly one. */
    WALL,
    /** Hitting a planet or moon. */
    BODY,
    /** Hitting another ship. */
    SHIP,
    /** Close to the centre of a shockwave (FX_R14.02). */
    WAVE,
    /** Hitting a loose object, or being hit by one (FX_R05.13). */
    OBJECT,
    /** Being inside a zone that hurts (FX_R07.03.09). */
    ZONE,
    /** A star's heat, or touching its surface (FX_R07.03.02). */
    STAR
  }

  /**
   * A loose object exploded and is gone from the world: an asteroid, a container, a mine or a
   * turret's body whose hull ran out (FX_R07.03.04), or a container or mine set off by a strong
   * enough shockwave or, for a mine, by a ship that came near (FX_R05.10, FX_R06.04.06).
   *
   * @param tick the step in which it happened
   * @param id the object's name
   * @param x x of where it was
   * @param y y of where it was
   * @param by the slot of the player whose shot destroyed it, or of the ship it hit or was hit by
   *     when an impact did (FX_R05.13); -1 when no ship did. A shot of a crewed mother ship's
   *     turret, and what it sets off, is its gunner's (FX_R03.13, docs/adr/0117)
   */
  record ObjectDestroyed(long tick, String id, double x, double y, int by) implements SimEvent {}

  /**
   * A ship fired a shot (FX_R06.09).
   *
   * @param tick the step in which it happened
   * @param slot the ship's slot
   * @param weaponId the weapon
   * @param x x of the shot when it left
   * @param y y of the shot when it left
   */
  record Fired(long tick, int slot, String weaponId, double x, double y) implements SimEvent {}

  /**
   * A ship was hurt. The shield takes the damage first and the hull what is left (FX_R06.05).
   *
   * @param tick the step in which it happened
   * @param slot the slot of the ship that was hurt
   * @param by the slot of the ship that caused it, or -1 when no ship did. A shot of a crewed
   *     mother ship's turret, and what it sets off, is its gunner's (FX_R03.13, docs/adr/0117)
   * @param cause what hurt it
   * @param shieldLoss what the shield lost
   * @param hullLoss what the hull lost
   * @param x x of the point where it was hurt
   * @param y y of the point where it was hurt
   */
  record Damaged(
      long tick,
      int slot,
      int by,
      DamageCause cause,
      double shieldLoss,
      double hullLoss,
      double x,
      double y)
      implements SimEvent {}

  /**
   * A ship's hull ran out and it was destroyed (FX_R06.09). Since W9b it also tells of a player
   * aboard a mother ship that broke up (FX_R03.13, docs/adr/0117): the player's own ship was out of
   * play, and is told of as destroyed where the mother ship was, by the one who destroyed its core,
   * by its wave; in Strid it scores as a ship destroyed.
   *
   * @param tick the step in which it happened
   * @param slot the slot of the ship that was destroyed
   * @param by the slot of the ship that caused it, or -1 when no ship did; its own slot when it
   *     destroyed itself. A shot of a crewed mother ship's turret, and what it sets off, is its
   *     gunner's (FX_R03.13, docs/adr/0117)
   * @param cause what destroyed it
   * @param x x of the ship
   * @param y y of the ship
   */
  record Destroyed(long tick, int slot, int by, DamageCause cause, double x, double y)
      implements SimEvent {}

  /**
   * Two ships ran into each other and bounced apart according to their masses (FX_R05.12).
   *
   * @param tick the step in which it happened
   * @param first the slot of one ship
   * @param second the slot of the other, greater than {@code first}
   * @param x x of the point where they touched
   * @param y y of the point where they touched
   * @param impactSpeed the speed with which they closed on each other, in e/s
   */
  record ShipsCollided(long tick, int first, int second, double x, double y, double impactSpeed)
      implements SimEvent {}

  /**
   * A ship came back, at rest, with everything full and protected for a while: after it was
   * destroyed (FX_R02.10), or, without being destroyed, when it was brought back for running dry on
   * an empty tank (docs/adr/0090): a racer that stays landed dry, a player stranded dry in the
   * Waves, or a ship of a team match landed dry or flying dry too long. A reader that must tell the
   * two apart looks for the ship's {@link Destroyed} before it; a dry return has none.
   *
   * @param tick the step in which it happened
   * @param slot the ship's slot
   * @param spawn the index of the start point it came back at, or -1 when it came back on the
   *     checkpoint pad it last landed on (FX_R07.03.08)
   * @param x x of where it came back
   * @param y y of where it came back
   */
  record Respawned(long tick, int slot, int spawn, double x, double y) implements SimEvent {}

  /**
   * The match is over (FX_R09.01.01): one team is left with ships in the match, none is, or the
   * time is up. A race (FX_R09.01.02) is over when every racer has finished, when the first has in
   * {@link MatchSetup#RACE_FIRST}, or when the time is up; the winner is the team of the fastest
   * finished time, penalties included, and -1 when no racer finished. In the mode Waves
   * (FX_R09.01.04) the players' team wins when the last wave is beaten, or when the time runs out
   * with one of them in play, and loses when none is left.
   *
   * @param tick the step in which it happened
   * @param winner the winning team; -1 for a draw in a duel, for a race no racer finished, and in
   *     the mode Waves for the players' loss, since the computer's ships are no team that wins
   */
  record MatchOver(long tick, int winner) implements SimEvent {}

  /**
   * A ship landed on an equipment pad changed its piece of equipment (FX_R03.07).
   *
   * @param tick the step in which it happened
   * @param slot the ship's slot
   * @param ability the equipment it carries now
   */
  record EquipmentChanged(long tick, int slot, Ability ability) implements SimEvent {}

  /**
   * A ship passed the next gate of a race the right way (FX_R07.03.10, FX_R09.05).
   *
   * @param tick the step in which it happened
   * @param slot the ship's slot
   * @param gate the gate's number
   * @param last true when it was the last gate: the ship has finished
   * @param seconds the ship's race time when it passed, with its penalties
   */
  record GatePassed(long tick, int slot, int gate, boolean last, double seconds)
      implements SimEvent {}

  /**
   * A cannon turret of the level fired a shot (FX_R07.03.07). Its shots are no ship's: what they
   * hit is booked on no one; but a crewed mother ship's turret's are its gunner's (FX_R03.13,
   * docs/adr/0117), and the turret is then named as the mother ship's part.
   *
   * @param tick the step in which it happened
   * @param turret the turret's name in the level
   * @param weaponId the weapon
   * @param x x of the shot when it left
   * @param y y of the shot when it left
   */
  record TurretFired(long tick, String turret, String weaponId, double x, double y)
      implements SimEvent {}

  /**
   * A ship took a pickup, and got what it held (FX_R07.03.11). The pickup is gone.
   *
   * @param tick the step in which it happened
   * @param slot the ship's slot
   * @param pickup the pickup's name in the level
   */
  record PickedUp(long tick, int slot, String pickup) implements SimEvent {}

  /**
   * A wave of the mode Waves came: its computer ships are in play (FX_R09.01.04).
   *
   * @param tick the step in which it happened
   * @param wave the wave's number, from 1
   * @param ships how many computer ships it sent in
   */
  record WaveBegan(long tick, int wave, int ships) implements SimEvent {}

  /**
   * An event of the mission happened: its trigger came and its conditions held (FX_R10.04). Its
   * actions are carried out now, or after its delay.
   *
   * @param tick the step in which it happened
   * @param event the event's name in the mission
   */
  record EventFired(long tick, String event) implements SimEvent {}

  /**
   * The mission shows the player a text (FX_R10.04.20).
   *
   * @param tick the step in which it happened
   * @param id the text's name in the mission
   * @param text the words
   */
  record MissionText(long tick, String id, String text) implements SimEvent {}

  /**
   * A goal of the mission was shown, hidden, reached or failed (FX_R10.04.21, FX_R10.04.22,
   * FX_R10.08).
   *
   * @param tick the step in which it happened
   * @param goal the goal's name in the mission
   * @param state where it stands now
   * @param shown whether the player is shown it now
   */
  record GoalChanged(long tick, String goal, GoalStatus.State state, boolean shown)
      implements SimEvent {}

  /**
   * The mission moves the camera to a place for a while, after which the camera goes back to
   * following the player (FX_R10.04.31, FX_R08.13).
   *
   * @param tick the step in which it happened
   * @param x x of the place
   * @param y y of the place
   * @param seconds how long the camera stays there
   */
  record CameraMoved(long tick, double x, double y, double seconds) implements SimEvent {}

  /**
   * The mission plays a sound or changes the music (FX_R10.04.32).
   *
   * @param tick the step in which it happened
   * @param name the sound's or the piece of music's name
   * @param music true for music, false for a sound
   */
  record MissionSound(long tick, String name, boolean music) implements SimEvent {}

  /**
   * The mission saved a checkpoint: its state as it is now, and the place a destroyed player's ship
   * comes back at (FX_R10.04.33, FX_R10.09).
   *
   * @param tick the step in which it happened
   * @param x x of where the ship comes back
   * @param y y of where the ship comes back
   */
  record CheckpointSaved(long tick, double x, double y) implements SimEvent {}

  /**
   * An object that is put back was lost, and is back where it started, at rest and whole
   * (FX_R07.13, FX_R07.15): it had been destroyed, caught inside a body, or gone beyond a soft
   * edge.
   *
   * @param tick the step in which it came back
   * @param id the object's name
   * @param x x of where it is back
   * @param y y of where it is back
   */
  record ObjectReset(long tick, String id, double x, double y) implements SimEvent {}

  /**
   * A ship's tether let go of what it held (FX_R04.24, FX_R06.04.08): the player let go of it with
   * the tether's button, or it broke. A tether whose ship or towed ship is destroyed, or brought
   * back on an empty tank, or whose cargo breaks or is lost, is gone without this event; the
   * destruction, the {@link Respawned} or the loss tells of it.
   *
   * @param tick the step in which it happened
   * @param slot the slot of the ship whose tether it was
   * @param cargo the name of the cargo it held; empty when it towed a ship
   * @param towed the slot of the ship it towed; -1 when it held a cargo
   * @param x x of the centre of what it held, where it was let go
   * @param y y of the same
   * @param broke true when it broke, pulled beyond its limit; false when it was let go
   */
  record TetherReleased(
      long tick, int slot, String cargo, int towed, double x, double y, boolean broke)
      implements SimEvent {}

  /** A piece of aerobatics the simulation recognises (FX_R13.05). */
  enum Stunt {
    /**
     * A sling: the ship went at least a quarter of a turn round a body within three of its radii,
     * its near zone (FX_R04.14), without touching it; told as it leaves the zone.
     */
    SLING,
    /**
     * A near pass: the ship's hull came within a share of a body's radius of its surface ({@code
     * feat.nearPass}) without touching it; told as it leaves the near zone.
     */
    NEAR_PASS,
    /**
     * A whole lap round a body, flown within the body's range without landing or leaving it; told
     * once for each lap.
     */
    LAP,
    /**
     * A hit on another ship with a shot that gravity has turned by at least {@code
     * feat.curveDegrees} since it was fired; told for the ship that fired it.
     */
    CURVED_SHOT,
    /** A landing on a body that moves. */
    MOVING_LANDING
  }

  /**
   * A ship flew a piece of aerobatics (FX_R13.05). The game gives points for it and shows it.
   *
   * @param tick the step in which it happened
   * @param slot the ship's slot
   * @param stunt what it flew
   * @param body the body it flew round, past or onto; empty for a curved shot
   */
  record Aerobatics(long tick, int slot, Stunt stunt, String body) implements SimEvent {}

  /**
   * A ship fired a beam, which hit at once along a straight line from its centre (FX_R06.04.05).
   * Its {@link Fired} event comes first.
   *
   * @param tick the step in which it happened
   * @param slot the slot of the ship that fired it
   * @param weaponId the weapon
   * @param fromX x where the beam began
   * @param fromY y where the beam began
   * @param toX x where it ended: on what it hit, or at its range
   * @param toY y where it ended
   * @param hit the slot of the ship it hit, or -1 when it hit no ship
   */
  record Beamed(
      long tick,
      int slot,
      String weaponId,
      double fromX,
      double fromY,
      double toX,
      double toY,
      int hit)
      implements SimEvent {}

  /**
   * A ship jumped along its nose (FX_R06.04.11).
   *
   * @param tick the step in which it happened
   * @param slot the ship's slot
   * @param fromX x where it was
   * @param fromY y where it was
   * @param toX x where it is now
   * @param toY y where it is now
   */
  record Jumped(long tick, int slot, double fromX, double fromY, double toX, double toY)
      implements SimEvent {}

  /**
   * A ship or loose object went in at a wormhole's mouth and came out at its pair (FX_R07.03.15,
   * docs/adr/0115). A shot passes with no event.
   *
   * @param tick the step in which it happened
   * @param mover what kind of object went through
   * @param moverIndex the ship's slot or the free body's index, in the step it went through
   * @param radius its radius, for what is drawn where it went in and came out
   * @param mouth the id of the mouth it went in at
   * @param pair the id of the mouth it came out at
   * @param fromX x where it was at the step's end, before it went through
   * @param fromY y where it was at the step's end, before it went through
   * @param toX x where it is now
   * @param toY y where it is now
   */
  record WentThrough(
      long tick,
      Mover mover,
      int moverIndex,
      double radius,
      String mouth,
      String pair,
      double fromX,
      double fromY,
      double toX,
      double toY)
      implements SimEvent {}

  /**
   * A piece of a wall that wears was worn away by shots, blasts or hard contacts, and is gone
   * (FX_R07.07, docs/adr/0116). What was behind it is open.
   *
   * @param tick the step in which it happened
   * @param wall the id of the wall it was part of
   * @param x x of the middle of the piece's square
   * @param y y of the middle of the piece's square
   * @param size the side of the piece's square, in e
   */
  record BrokeOff(long tick, String wall, double x, double y, double size) implements SimEvent {}

  /**
   * A ship emptied its shield in a shockwave round it (FX_R06.04.12). The wave's {@link Exploded}
   * event comes with it.
   *
   * @param tick the step in which it happened
   * @param slot the ship's slot
   * @param x x of the ship, the wave's centre
   * @param y y of the ship
   * @param impulse the wave's impulse at its centre
   */
  record ShieldPulsed(long tick, int slot, double x, double y, double impulse)
      implements SimEvent {}

  /**
   * A ship took a flag or a crystal of a team mode by touching it (FX_R09.07, FX_R09.01.07): it
   * carries it from now on, and is heavier by its mass (FX_R09.08).
   *
   * @param tick the step
   * @param slot the slot of the ship that took it
   * @param id the flag's or the crystal's name
   */
  record ObjectTaken(long tick, int slot, String id) implements SimEvent {}

  /**
   * A destroyed ship dropped what it carried: the object lies in the world where the ship was, with
   * the velocity it had, falls in gravity and can be pushed (FX_R09.07, FX_R09.08).
   *
   * @param tick the step
   * @param slot the slot of the ship that carried it
   * @param id the flag's or the crystal's name
   * @param x x of where it was dropped
   * @param y y of where it was dropped
   */
  record ObjectDropped(long tick, int slot, String id, double x, double y) implements SimEvent {}

  /**
   * A ship of a flag's own team touched the flag where it lay dropped, and so returned it: it is
   * put back at home (FX_R09.07).
   *
   * @param tick the step
   * @param slot the slot of the ship that returned it
   * @param id the flag's name
   */
  record FlagReturned(long tick, int slot, String id) implements SimEvent {}

  /** How a team scored in a team mode (docs/adr/0081). */
  enum Score {
    /** Strid: its ship destroyed a ship of another team (FX_R09.01.05). */
    KILL,
    /** Erövra flaggan: the other team's flag brought home while its own stood there (FX_R09.07). */
    CAPTURE,
    /** Samlarkamp: crystals brought into a base (FX_R09.01.07). */
    CRYSTAL,
    /** Boll: the ball came into another team's goal (FX_R09.01.08). */
    GOAL,
    /** Håll zonen: a second alone in a zone (FX_R09.01.09). */
    HOLD
  }

  /**
   * A team scored in a team mode (docs/adr/0081).
   *
   * @param tick the step
   * @param team the team that scored
   * @param slot the slot of the ship that scored: the one that destroyed, brought home or pulled
   *     the ball; -1 when no single ship did, as when a zone is held or a ball comes into a goal on
   *     its own
   * @param points how many points
   * @param how what scored
   */
  record Scored(long tick, int team, int slot, int points, Score how) implements SimEvent {}
}
