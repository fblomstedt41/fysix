package net.force2dev.fysix2.ai.internal;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.SplittableRandom;
import net.force2dev.fysix2.ai.api.Bot;
import net.force2dev.fysix2.format.api.BotsDef;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.PadDef;
import net.force2dev.fysix2.format.api.PartDef;
import net.force2dev.fysix2.format.api.PersonalitiesDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.Crew;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.MotherShipState;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.PredictedPath;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.ShipStatus;
import net.force2dev.fysix2.sim.api.ShotState;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.TeamStatus;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * The bot that fights (FX_R12.02, FX_R12.03, FX_R12.04): the duel bot, and the pilot of a ship the
 * computer flies (FX_R12.06, FX_R12.07). Each time it thinks, it chooses what to do in priority
 * order: keep out of a crash, dodge fire, refuel or repair when it needs to and the level has a pad
 * for it, sling itself round a body in the way to its target when its level slings, do its task or
 * attack, and otherwise hover or hold an orbit. The duel bot's task is to hunt; a computer ship's
 * is its behaviour. Its difficulty level sets how often it thinks, how far off its aim may be, how
 * eager it is to attack, whether its aim allows for gravity and bends shots round a body, and
 * whether it slings (FX_R12.05). Whether to fire, drop a bomb or lay a mine is checked every step,
 * and it never fires or bombs at a ship that is protected (FX_R12.10). In a team mode, a hunter
 * also goes after a mother ship of another team that people crew, when it is nearer than any ship
 * to attack (FX_R03.13, docs/adr/0117, addendum of the W9b gate).
 */
public final class DuelBot implements Bot {

  /** What the bot chose to do the last time it thought, highest priority first. */
  public enum Doing {
    /** Its coasting path meets a body, a wall or the edge, or it touches another ship. */
    AVOID_CRASH,
    /** A shot of another team will pass within reach. */
    AVOID_SHOT,
    /** Low on fuel or hull, it goes to a pad that serves it, or sits on it. */
    SERVICE,
    /**
     * It slings itself round a body that stands between it and its target (FX_R12.05): a duel bot
     * whose level slings, hunting outside the team modes.
     */
    SLING,
    /**
     * It does its task (FX_R12.07): follows its path, goes back to the zone it guards, keeps by the
     * ship it escorts, or keeps away from a ship of another team. Of the same rank as attacking.
     */
    TASK,
    /**
     * It attacks a ship of another team: the nearest, or the one in the zone it guards; or, in a
     * team mode, a part of a mother ship of another team that people crew.
     */
    ATTACK,
    /** No one to fight: it hovers where it is or holds an orbit. */
    PATROL
  }

  private final BotsDef.Behaviour values;
  private final BotsDef.Level level;

  /** What it is to do, and with what. */
  private final Orders orders;

  private final double muzzleSpeed;
  private final double shotLife;

  /** Whether its gun fires a beam that hits at once (FX_R06.04.05): it then aims straight on. */
  private final boolean beam;

  /** How far its gun reaches: a shot's speed times its life, or the beam's range. */
  private final double gunReach;

  private final double fullHull;
  private final double fullShield;

  /** How many steps it keeps to a plan: its reaction time. */
  private final int thinkEvery;

  /** Where its aim error comes from: seeded, so that the same match gives the same bot. */
  private final SplittableRandom random;

  private PlayerInput plan = PlayerInput.NONE;
  private Doing doing = Doing.PATROL;
  private long lastThought = Long.MIN_VALUE;

  /** The slot it means to shoot at, or -1. */
  private int target = -1;

  /**
   * The part of a crewed mother ship of another team it means to shoot at instead of a ship, as a
   * ship that moves straight and that gravity does not pull; null for none (gate review W9b, B1).
   * Then {@link #target} is -1.
   */
  private ShipState part;

  /**
   * The mother ship whose part {@link #part} is, as it stood when the bot chose; null with no part.
   * The bot keeps out of its reach (gate review W9b, round 2); its crash check keeps it out of the
   * way of the parts of this and of every other mother ship people crew (round 3).
   */
  private MotherShipState partOf;

  /**
   * How near a cautious bot lets the ship it attacks come, as a share of the distance it closes in
   * to, before it backs off (FX_R12.09, docs/adr/0082, 0092); 0 for as near as it comes.
   */
  private double keepAway;

  /** Where its nose must point for a shot at the target, or NaN when it may not fire. */
  private double attackAim = Double.NaN;

  /**
   * How near its nose must lie to the attack aim for it to fire: the aim's own share, or for a shot
   * its curved aim found round a body, the narrower one that shot needs (FX_R12.05).
   */
  private double aimedWithin;

  /** Whether the attack aim is one its curved aim found round a body. */
  private boolean curved;

  /** The body it slings round (FX_R12.05), or -1 when it flies no sling. */
  private int slingBody = -1;

  /** The sense it goes round that body in: +1 counter-clockwise, -1 clockwise. */
  private double slingSense;

  /** The step its sling began. */
  private long slingSince;

  /** Whether its sling has taken it into the body's near zone. */
  private boolean slingInside;

  /** The step its last sling ended; it flies no other within the sling rest. */
  private long slingEnded = Long.MIN_VALUE / 2;

  /** How many slings it has begun, how many curved aims it searched and how many it found. */
  private int slings;

  private int curveSearches;
  private int curvedAims;

  /**
   * The most fuel it has seen in its tank: a full tank, which it has at the start, and which on a
   * level with scarce fuel is less than its class holds (FX_R03.09).
   */
  private double tank;

  /** The step it set out for the pad it is going to. */
  private long setOut;

  /** Whether it gave up a trip to a pad in this life: then it tries no more until the next. */
  private boolean gaveUp;

  /**
   * Whether it saves its fuel for keeping out of a crash: low on fuel with no pad to fill up at, it
   * neither dodges nor gives gas to close in or back off (docs/adr/0092).
   */
  private boolean saving;

  /** The pad it is going to or sits on, as an index into the level's pads, or -1. */
  private int pad = -1;

  /**
   * A place its task last took it to touch, as a flag or the ball lying on a surface, or NaN for
   * none: within {@link #touchReach} of it, it lets its coming path pass as near a wall, the edge
   * or a body as its contact gap, not its margin (docs/adr/0092).
   */
  private double touchX = Double.NaN;

  private double touchY;
  private double touchReach;

  /** The place it hovers at, or NaN when it is not hovering. */
  private double holdX = Double.NaN;

  private double holdY;

  /** The body it orbits, or -1, with the orbit's radius and sense (+1 counter-clockwise). */
  private int orbiting = -1;

  private double orbitRadius;
  private double orbitSense;

  /** The point of its path it flies to, or -1 before it has chosen one. */
  private int waypoint = -1;

  /** Which way along a path that is no loop it flies: +1 or -1. */
  private int pathStep = 1;

  /** Whether its bomb, let go now, would meet the target. */
  private boolean dropBomb;

  /** Whether its seeking missile, fired now, would find the target ahead (FX_R06.04.04). */
  private boolean fireSeeker;

  /** Whether it presses the ability button in the step it thinks (FX_R06.04.09–.12). */
  private boolean pressAbility;

  /** Whether it holds the brake until it thinks again (FX_R06.04.10). */
  private boolean holdBrake;

  /**
   * The ship it attacks rather than the nearest while that one is in play, or -1: a named
   * opponent's memory of the ship that last shot it down (FX_R12.09, docs/adr/0082).
   */
  private int grudge = -1;

  /**
   * The personality of the bot of each slot of the match, by slot, null where none is known, as for
   * a person's slot; empty when none is known (docs/adr/0109).
   */
  private List<PersonalitiesDef.Personality> crew = List.of();

  /**
   * Creates the bot.
   *
   * @param values how every bot flies
   * @param level its difficulty level
   * @param ship the class it flies, for a whole hull and shield
   * @param weapon the weapon it fires, for the lead and how far a shot lives
   * @param seed the seed of its aim error
   */
  public DuelBot(
      BotsDef.Behaviour values, BotsDef.Level level, ShipDef ship, WeaponDef weapon, long seed) {
    this(values, level, ship, seed, Orders.duel(weapon));
  }

  /**
   * Creates a duel bot that fights with all its class carries and its pilot's equipment.
   *
   * @param values how every bot flies
   * @param level its difficulty level
   * @param ship the class it flies
   * @param weapons the match's weapons
   * @param seed the seed of its aim error
   */
  public DuelBot(
      BotsDef.Behaviour values,
      BotsDef.Level level,
      ShipDef ship,
      List<WeaponDef> weapons,
      long seed) {
    this(values, level, ship, seed, Orders.duel(ship, weapons));
  }

  /**
   * Creates the pilot of a computer ship, with its orders.
   *
   * @param values how every bot flies
   * @param level its difficulty level
   * @param ship the class it flies
   * @param seed the seed of its aim error
   * @param orders its behaviour, and what it carries
   */
  DuelBot(BotsDef.Behaviour values, BotsDef.Level level, ShipDef ship, long seed, Orders orders) {
    this.values = values;
    this.level = level;
    this.orders = orders;
    this.muzzleSpeed = orders.gun() == null ? 0 : orders.gun().muzzleSpeed();
    this.shotLife = orders.gun() == null ? 0 : orders.gun().life();
    this.beam = orders.gun() != null && orders.gun().firesBeam();
    this.gunReach = beam ? orders.gun().beam().range() : muzzleSpeed * shotLife;
    this.fullHull = ship.hull();
    // A shield in directions holds the class's shield in each of its parts (docs/adr/0114).
    this.fullShield = ship.shield();
    this.thinkEvery =
        StrictMath.max(1, (int) StrictMath.round(level.reactionTime() / SimConstants.TICK_SECONDS));
    this.random = new SplittableRandom(seed);
    this.aimedWithin = values.aimed();
  }

  /**
   * How many slings it has begun round a body (FX_R12.05).
   *
   * @return the number, from its creation
   */
  public int slings() {
    return slings;
  }

  /**
   * How many times its curved aim searched for a shot round a body (FX_R12.05).
   *
   * @return the number, from its creation
   */
  public int curveSearches() {
    return curveSearches;
  }

  /**
   * How many of those searches found a shot to fire.
   *
   * @return the number, from its creation
   */
  public int curvedAims() {
    return curvedAims;
  }

  /**
   * Tells whether the aim it fires at is one its curved aim found round a body (FX_R12.05).
   *
   * @return true from the step it found it until it thinks again
   */
  public boolean aimsCurved() {
    return !Double.isNaN(attackAim) && curved;
  }

  /**
   * What it chose to do the last time it thought.
   *
   * @return the behaviour
   */
  public Doing doing() {
    return doing;
  }

  /**
   * The ship it holds a grudge against (FX_R12.09).
   *
   * @return its slot, or -1 for none
   */
  int grudge() {
    return grudge;
  }

  /**
   * The ship it chose to fight the last time it thought.
   *
   * @return its slot, or -1 for none
   */
  int target() {
    return target;
  }

  /**
   * Gives it a ship to attack rather than the nearest while that one is in play and of another team
   * (FX_R12.09, docs/adr/0082); -1 takes the nearest again.
   *
   * @param slot the ship's slot, or -1
   */
  void grudge(int slot) {
    grudge = slot;
  }

  /**
   * Makes it cautious (FX_R12.09, docs/adr/0082, 0092): while it attacks, it backs off from a
   * target that closes in nearer than a share of the distance it closes in to.
   *
   * @param share the share; 0 for none
   */
  void keepAway(double share) {
    keepAway = share;
  }

  /**
   * Tells it the personality of the bot of each slot of the match, by which the ships of a team
   * share the tasks of Håll zonen and Samlarkamp (docs/adr/0109).
   *
   * @param bySlot each slot's personality, null where none is known, as for a person's slot
   */
  void crew(List<PersonalitiesDef.Personality> bySlot) {
    crew = Collections.unmodifiableList(new ArrayList<>(bySlot));
  }

  /**
   * The ship it holds a grudge against when that one is in play and of another team, or else the
   * nearest.
   */
  private int grudged(WorldView view, int slot, int nearest) {
    if (grudge < 0 || grudge == slot || grudge >= view.shipCount()) {
      return nearest;
    }
    ShipStatus other = view.status(grudge);
    return other.destroyed() || other.team() == view.status(slot).team() ? nearest : grudge;
  }

  /**
   * Thinks again when its reaction time has passed, or when the world is not the one it last
   * thought about, and otherwise keeps to its plan.
   */
  @Override
  public PlayerInput decide(WorldView view, int slot) {
    if (view.status(slot).destroyed()) {
      // A new life starts with fresh thoughts.
      lastThought = Long.MIN_VALUE;
      pad = -1;
      touchX = Double.NaN;
      gaveUp = false;
      holdX = Double.NaN;
      orbiting = -1;
      waypoint = -1;
      dropBomb = false;
      fireSeeker = false;
      pressAbility = false;
      holdBrake = false;
      endSling(view.tick());
      return PlayerInput.NONE;
    }
    long tick = view.tick();
    boolean thought = false;
    if (tick < lastThought || tick >= lastThought + thinkEvery) {
      lastThought = tick;
      plan = think(view, slot);
      equipment(view, slot);
      thought = true;
    }
    int buttons = 0;
    if (mayFire(view, slot)) {
      buttons |= PlayerInput.BUTTON_FIRE;
    }
    if (dropBomb && open(view)) {
      buttons |= Orders.button(orders.bombMount());
    }
    if (layMine(view, slot)) {
      buttons |= Orders.button(orders.mineMount());
    }
    if (fireSeeker && open(view)) {
      buttons |= Orders.button(orders.seekerMount());
    }
    // A press is new only in the step it thinks; the brake is held until it thinks again.
    if (holdBrake || (pressAbility && thought)) {
      buttons |= PlayerInput.BUTTON_ABILITY;
    }
    if (TeamTasks.tetherPress(view, slot, values)) {
      buttons |= PlayerInput.BUTTON_TETHER;
    }
    if (buttons != 0) {
      return new PlayerInput(plan.turn(), plan.thrust(), buttons, plan.aimAngle());
    }
    return plan;
  }

  /** Tells whether its target is in play and not protected after coming back (FX_R12.10). */
  private boolean open(WorldView view) {
    if (target < 0) {
      return false;
    }
    ShipStatus other = view.status(target);
    return !other.destroyed() && other.invulnerable() <= 0;
  }

  /**
   * Lays a mine when it carries a weapon that lays them, has rounds left, flies, and the mine would
   * lie no nearer than the spacing to a mine of its team (FX_R06.04.06). A mine is laid behind the
   * ship, so it is the place behind the ship that is measured.
   */
  private boolean layMine(WorldView view, int slot) {
    if (orders.mineMount() < 0) {
      return false;
    }
    ShipState ship = view.ship(slot);
    if (view.status(slot).rounds().get(orders.mineMount()) <= 0 || ship.landed()) {
      return false;
    }
    if (orders.abilities() && !followed(view, ship)) {
      // A duel bot lays its few mines where its target follows it, not as it goes.
      return false;
    }
    double backX = ship.x() - StrictMath.cos(ship.heading()) * 2 * ship.radius();
    double backY = ship.y() - StrictMath.sin(ship.heading()) * 2 * ship.radius();
    int team = view.status(slot).team();
    for (int f = 0; f < view.freeBodyCount(); f++) {
      FreeBodyState mine = view.freeBody(f);
      if (mine.kind() == FreeBodyState.Kind.MINE
          && mine.team() == team
          && StrictMath.hypot(mine.x() - backX, mine.y() - backY) < values.mineSpacing()) {
        return false;
      }
    }
    return true;
  }

  /**
   * Fires when the nose lies on the aim at the target, whatever the bot is doing, as long as the
   * target is in play and not protected after coming back (FX_R12.10).
   */
  private boolean mayFire(WorldView view, int slot) {
    if (orders.gun() == null || Double.isNaN(attackAim)) {
      return false;
    }
    if (target < 0) {
      // A mother ship's part is never protected; with no part either, there is nothing to hit.
      return part != null && (beam ? beamWouldHit(view.ship(slot), part) : onAim(view, slot));
    }
    ShipStatus other = view.status(target);
    if (other.destroyed() || other.invulnerable() > 0) {
      return false;
    }
    if (beam) {
      return beamWouldHit(view.ship(slot), view.ship(target));
    }
    return onAim(view, slot);
  }

  /** Tells whether its nose lies on the attack aim, within the share the aim needs. */
  private boolean onAim(WorldView view, int slot) {
    double off =
        StrictMath.abs(
            StrictMath.IEEEremainder(attackAim - view.ship(slot).heading(), 2 * StrictMath.PI));
    return off < aimedWithin;
  }

  /**
   * Tells whether a beam fired now would hit the target: its straight line along the nose passes
   * within the target's radius of its centre, ahead and within the beam's range. A beam has a long
   * charge, so it is not spent on a near miss.
   */
  private static boolean beamWouldHit(ShipState ship, ShipState other) {
    double dx = other.x() - ship.x();
    double dy = other.y() - ship.y();
    double cos = StrictMath.cos(ship.heading());
    double sin = StrictMath.sin(ship.heading());
    double along = dx * cos + dy * sin;
    double across = StrictMath.abs(-dx * sin + dy * cos);
    return along > 0 && across < other.radius();
  }

  private PlayerInput think(WorldView view, int slot) {
    ShipState ship = view.ship(slot);
    ShipStatus me = view.status(slot);
    tank = StrictMath.max(tank, me.fuel());
    // Drawn every time, so that what it draws does not hang on what it chose to do.
    double error =
        level.aimError() > 0 ? random.nextDouble(-level.aimError(), level.aimError()) : 0;
    target = grudged(view, slot, nearestEnemy(view, slot, ship, null));
    TeamStatus teams = view.teams();
    int first = -1;
    if (teams.on()) {
      // In a team mode a ship that carries what is the team's to keep comes first, before a grudge
      // (docs/adr/0081, 0085).
      first = TeamTasks.priorityTarget(view, slot, ship, teams, values);
      target = first >= 0 ? first : target;
    }
    if (EnemyDef.GUARD.equals(orders.behaviour())) {
      // An intruder in the zone it guards comes before a nearer ship outside it.
      int intruder = nearestEnemy(view, slot, ship, orders);
      target = intruder >= 0 ? intruder : target;
    }
    part = null;
    partOf = null;
    if (teams.on() && first < 0 && EnemyDef.HUNT.equals(orders.behaviour())) {
      // People aboard a mother ship of another team: its part comes before a farther ship
      // (gate review W9b, B1).
      PartTarget crewed = crewedPart(view, me.team(), ship, target >= 0 ? view.ship(target) : null);
      if (crewed != null) {
        part = crewed.part();
        partOf = crewed.mother();
        target = -1;
      }
    }
    double aim = Double.NaN;
    attackAim = Double.NaN;
    aimedWithin = values.aimed();
    curved = false;
    dropBomb = false;
    fireSeeker = false;
    if (target >= 0 || part != null) {
      ShipState other = part != null ? part : view.ship(target);
      // A mother ship's part moves straight, and gravity does not pull it: aimed at as at a ship
      // that has landed, which follows its surface.
      ShipState aimed = part != null ? held(part) : other;
      aim =
          orders.gun() == null
              ? StrictMath.atan2(other.y() - ship.y(), other.x() - ship.x())
              : aimAt(view, ship, aimed) + error;
      double dx = other.x() - ship.x();
      double dy = other.y() - ship.y();
      boolean inSight =
          Walls.clearLine(view.walls(), ship.x(), ship.y(), other.x(), other.y())
              && (part != null || view.status(target).invulnerable() <= 0);
      double apart = StrictMath.sqrt(dx * dx + dy * dy);
      boolean inRange = apart < range() && inSight;
      if (inSight && apart < gunReach && curving()) {
        // A body in the shot's way: a shot bent round it, or none (FX_R12.05). One it has followed
        // onto the target it fires as far as the gun reaches.
        CurvedAim.Result bent =
            CurvedAim.aim(view, values, ship, aimed, muzzleSpeed, shotLife, aim, AIM_STEPS);
        if (bent.searched()) {
          curveSearches++;
          inRange = bent.found();
          if (inRange) {
            curvedAims++;
            aim = bent.heading();
            aimedWithin = values.curveAimed();
            curved = true;
          }
        }
      }
      if (inRange) {
        attackAim = aim;
        dropBomb = part == null && bombWouldHit(view, ship, me, other);
      }
      fireSeeker = part == null && inSight && seekerWouldFind(ship, me, other);
    }
    if (doing != Doing.PATROL) {
      holdX = Double.NaN;
      orbiting = -1;
    }
    double away = awayFromCrash(view, slot, ship);
    if (!Double.isNaN(away)) {
      doing = Doing.AVOID_CRASH;
      return new PlayerInput(0f, 1f, 0, (float) away);
    }
    // A duel bot with all its kit, low on fuel with no pad to fill up at, keeps what is left for
    // keeping out of a crash: a dry ship cannot (docs/adr/0092).
    saving =
        orders.abilities()
            && me.fuel() < values.refuelBelow() * tank
            && (gaveUp || nearestPad(view, ship, me.team(), true, false) < 0);
    double dodge = saving ? Double.NaN : dodge(view, slot, ship);
    if (!Double.isNaN(dodge)) {
      doing = Doing.AVOID_SHOT;
      return new PlayerInput(0f, 1f, 0, (float) dodge);
    }
    PlayerInput service = service(view, ship, me);
    if (service != null) {
      doing = Doing.SERVICE;
      return service;
    }
    touchX = Double.NaN;
    PlayerInput sling = sling(view, ship, me, aim);
    if (sling != null) {
      doing = Doing.SLING;
      return sling;
    }
    PlayerInput task = task(view, slot, ship, me, aim);
    if (task != null) {
      return task;
    }
    doing = Doing.PATROL;
    return patrol(view, ship, me);
  }

  // ---- 3b. Sling, before the task or attack (FX_R12.05) ----

  /**
   * A body's near zone, within which a pass round it counts as a sling, reaches this many of its
   * radii from its centre: the simulation's rule (FX_R04.14), not a value to tune.
   */
  private static final double NEAR_ZONE_RADII = 3;

  /** Tells whether its aim bends shots round a body: a duel bot whose level aims curved. */
  private boolean curving() {
    return orders.tricks()
        && orders.gun() != null
        && !beam
        && BotsDef.AIM_CURVED.equals(level.aim());
  }

  /** Ends its sling, if it flies one, at a step. */
  private void endSling(long tick) {
    if (slingBody >= 0) {
      slingBody = -1;
      slingEnded = tick;
    }
  }

  /**
   * Slings itself round a body that stands between it and its target (FX_R12.05, docs/adr/0119): a
   * duel bot whose level slings, hunting outside the team modes, not while it saves its fuel. It
   * begins when the straight line to a target farther than it closes in to crosses the near zone of
   * a body that stands still, that its engine can climb away from at a pass its margin above the
   * surface, and that is nearer to it than to its target by more than its margin, and it has flown
   * no sling within the sling rest. It goes round on the side the line passes the body, for a pass
   * between its margin from the surface and {@code slingPass} radii from the centre. While its
   * coasting path makes that pass within its sling look, and once it is in the near zone, it coasts
   * with its nose on its aim, firing as it goes; otherwise it pushes toward the point of that pass
   * at the speed it comes in at, or faster. The sling ends once it has been in the near zone and is
   * out again; before it is in, when its target comes within the distance it closes in to; and at
   * the give-up time, counted from the start and again from its coming into the zone. Null when it
   * flies no sling.
   */
  private PlayerInput sling(WorldView view, ShipState ship, ShipStatus me, double aim) {
    if (!orders.tricks()
        || !level.slings()
        || saving
        || target < 0
        || view.teams().on()
        || !EnemyDef.HUNT.equals(orders.behaviour())) {
      endSling(view.tick());
      return null;
    }
    ShipState other = view.ship(target);
    long tick = view.tick();
    boolean far = distance(ship, other) > values.closeIn() * range();
    if (slingBody < 0) {
      if (!far || tick - slingEnded < values.slingRest() * SimConstants.TICKS_PER_SECOND) {
        return null;
      }
      int body = bodyInTheWay(view, ship, other, me.acceleration(), values.margin());
      if (body < 0 || !nearer(view.body(body), ship, other, values.margin())) {
        return null;
      }
      slingBody = body;
      slingSince = tick;
      slingInside = false;
      slingSense = sense(view.body(body), ship, other);
      slings++;
    }
    BodyState body = view.body(slingBody);
    double fromCentre = StrictMath.hypot(ship.x() - body.x(), ship.y() - body.y());
    boolean inside = fromCentre < NEAR_ZONE_RADII * body.radius();
    if (inside && !slingInside) {
      // In the near zone: the give-up time counts anew for the pass itself.
      slingInside = true;
      slingSince = tick;
    }
    if ((slingInside && !inside)
        || (!far && !slingInside)
        || tick - slingSince > values.slingGiveUp() * SimConstants.TICKS_PER_SECOND) {
      endSling(tick);
      return null;
    }
    double lowest = body.radius() + ship.radius() + values.margin();
    double pass = StrictMath.max(values.slingPass() * body.radius(), lowest + values.margin());
    if (slingInside || passes(view, ship, body, lowest, pass)) {
      // In the near zone it coasts through: keeping out of a crash comes first.
      return new PlayerInput(0f, 0f, 0, (float) aim);
    }
    // Toward the point of the pass: on its side, square to the line from the ship to the body.
    double[] in = unit(body.x() - ship.x(), body.y() - ship.y());
    double px = body.x() + slingSense * pass * in[1];
    double py = body.y() - slingSense * pass * in[0];
    double escape = view.escapeSpeedAt(body.x() + body.radius(), body.y());
    double speed = StrictMath.max(values.cruiseSpeed(), values.slingEntry() * escape);
    double[] toward = unit(px - ship.x(), py - ship.y());
    // At least that speed toward the point: faster, as the pull speeds it up, is no harm, and only
    // what takes it off the line, and the pull across the line, is made up.
    double along = ship.velocityX() * toward[0] + ship.velocityY() * toward[1];
    double want = StrictMath.max(speed, along);
    Vec2 pull = view.gravityAt(ship.x(), ship.y());
    double pullAlong = pull.x() * toward[0] + pull.y() * toward[1];
    double acrossX = pull.x() - toward[0] * pullAlong;
    double acrossY = pull.y() - toward[1] * pullAlong;
    double ax = (toward[0] * want - ship.velocityX()) * values.steerGain() - acrossX;
    double ay = (toward[1] * want - ship.velocityY()) * values.steerGain() - acrossY;
    return push(ship, me, ax, ay, StrictMath.atan2(ay, ax));
  }

  /**
   * Tells whether a body is nearer the ship than its target, by more than the margin: a sling round
   * it takes the ship past it toward a target beyond. A target as near the body could as well come
   * round it, and two ships that both slung round it would chase each other round its opposite
   * sides, out of each other's reach.
   */
  private static boolean nearer(BodyState body, ShipState ship, ShipState other, double margin) {
    return StrictMath.hypot(other.x() - body.x(), other.y() - body.y())
        > StrictMath.hypot(ship.x() - body.x(), ship.y() - body.y()) + margin;
  }

  /**
   * The body that stands still whose near zone the straight line to the target crosses first, with
   * the ship outside that zone; -1 for none. A body that pulls harder than the engine pushes, at a
   * pass its margin above the surface, is none: a ship that came too low there could not climb
   * away.
   */
  private static int bodyInTheWay(
      WorldView view, ShipState ship, ShipState other, double engine, double margin) {
    double dx = other.x() - ship.x();
    double dy = other.y() - ship.y();
    double length2 = dx * dx + dy * dy;
    int best = -1;
    double first = Double.MAX_VALUE;
    for (int b = 0; b < view.bodyCount(); b++) {
      BodyState body = view.body(b);
      double zone = NEAR_ZONE_RADII * body.radius();
      double low = body.radius() + ship.radius() + margin;
      if (body.velocityX() != 0
          || body.velocityY() != 0
          || length2 <= 0
          || view.pullFrom(b, body.x() + low, body.y()) > engine
          || StrictMath.hypot(ship.x() - body.x(), ship.y() - body.y()) <= zone) {
        continue;
      }
      double u = ((body.x() - ship.x()) * dx + (body.y() - ship.y()) * dy) / length2;
      double cx = ship.x() + dx * u - body.x();
      double cy = ship.y() + dy * u - body.y();
      if (u > 0 && u < 1 && cx * cx + cy * cy < zone * zone && u < first) {
        first = u;
        best = b;
      }
    }
    return best;
  }

  /**
   * The sense to go round a body in: past it on the side the line to the target passes it, so that
   * the way round is the shorter; with the body right on the line, the sense the ship already goes
   * round it in.
   */
  private static double sense(BodyState body, ShipState ship, ShipState other) {
    double side =
        (other.x() - ship.x()) * (body.y() - ship.y())
            - (other.y() - ship.y()) * (body.x() - ship.x());
    if (side != 0) {
      return StrictMath.signum(side);
    }
    double turning =
        (ship.x() - body.x()) * (ship.velocityY() - body.velocityY())
            - (ship.y() - body.y()) * (ship.velocityX() - body.velocityX());
    return turning < 0 ? -1 : 1;
  }

  /**
   * Tells whether its coasting path makes the pass it heads for within its sling look: it comes
   * nearest the body before the path's end, between the lowest pass and the planned one, in the
   * planned sense, without ending on a body.
   */
  private boolean passes(
      WorldView view, ShipState ship, BodyState body, double lowest, double pass) {
    int points = StrictMath.max(2, (int) StrictMath.ceil(values.slingLook() / values.pathStep()));
    PredictedPath path =
        view.predictPath(
            ship.x(), ship.y(), ship.velocityX(), ship.velocityY(), values.slingLook(), points);
    List<Vec2> along = path.points();
    if (!path.endsOn().isEmpty() || along.size() < 2) {
      return false;
    }
    int nearest = 0;
    double best = Double.MAX_VALUE;
    for (int k = 0; k < along.size(); k++) {
      double d = StrictMath.hypot(along.get(k).x() - body.x(), along.get(k).y() - body.y());
      if (d < best) {
        best = d;
        nearest = k;
      }
    }
    if (nearest == along.size() - 1 || best < lowest || best > pass) {
      return false;
    }
    Vec2 at = along.get(nearest);
    Vec2 next = along.get(nearest + 1);
    double turning =
        (at.x() - body.x()) * (next.y() - at.y()) - (at.y() - body.y()) * (next.x() - at.x());
    return turning * slingSense > 0;
  }

  // ---- 4. Task or attack (FX_R12.02, FX_R12.07) ----

  /**
   * Its task, or an attack, by its behaviour; null when there is neither and it patrols. A ship
   * that hunts attacks its target wherever it is. One on a path attacks a ship of another team
   * within notice, and otherwise flies its path. A guard attacks an intruder in its zone, and
   * otherwise goes back into the zone and patrols there. An escort attacks a ship of another team
   * within notice of itself or of the ship it escorts, and otherwise keeps by that ship; with that
   * ship gone it hunts. One that flees keeps away from a ship of another team within notice.
   */
  private PlayerInput task(WorldView view, int slot, ShipState ship, ShipStatus me, double aim) {
    if (part != null) {
      // Only a hunter in a team mode takes a mother ship's part: its team's task comes first.
      PlayerInput task = TeamTasks.task(flier, view, slot, ship, me, aim, distance(ship, part));
      if (task != null) {
        return task;
      }
      doing = Doing.ATTACK;
      return attackPart(view, ship, me, aim);
    }
    double near = target >= 0 ? distance(ship, view.ship(target)) : Double.MAX_VALUE;
    return switch (orders.behaviour()) {
      case EnemyDef.PATH ->
          near < values.notice()
              ? attacking(view, ship, me, aim)
              : orders.path().isEmpty() ? null : onPath(view, ship, me);
      case EnemyDef.GUARD -> guard(view, ship, me, aim);
      case EnemyDef.ESCORT -> escort(view, slot, ship, me, aim, near);
      case EnemyDef.FLEE -> near < values.notice() ? flee(view, ship, me) : null;
      default ->
          view.teams().on()
              ? TeamTasks.task(flier, view, slot, ship, me, aim, near)
              : target >= 0 ? attacking(view, ship, me, aim) : null;
    };
  }

  private PlayerInput onPath(WorldView view, ShipState ship, ShipStatus me) {
    doing = Doing.TASK;
    return followPath(view, ship, me);
  }

  /** Attacks an intruder in its zone; otherwise goes back into the zone, or patrols in it. */
  private PlayerInput guard(WorldView view, ShipState ship, ShipStatus me, double aim) {
    if (orders.zone().isEmpty()) {
      // No zone chosen yet: it patrols where it is.
      return null;
    }
    if (target >= 0 && orders.inZone(view.ship(target).x(), view.ship(target).y())) {
      return attacking(view, ship, me, aim);
    }
    if (!orders.inZone(ship.x(), ship.y())) {
      doing = Doing.TASK;
      Point middle = orders.zoneMiddle();
      return cruise(view, ship, me, middle.x(), middle.y());
    }
    return null;
  }

  /**
   * Attacks a ship near itself or the ship it escorts; otherwise keeps by that ship. With that ship
   * gone it hunts.
   */
  private PlayerInput escort(
      WorldView view, int slot, ShipState ship, ShipStatus me, double aim, double near) {
    int escorted = escorted(view, slot, ship);
    if (escorted < 0) {
      return target >= 0 ? attacking(view, ship, me, aim) : null;
    }
    ShipState other = view.ship(escorted);
    double nearEscorted = target >= 0 ? distance(other, view.ship(target)) : Double.MAX_VALUE;
    if (near < values.notice() || nearEscorted < values.notice()) {
      return attacking(view, ship, me, aim);
    }
    doing = Doing.TASK;
    return keepBy(view, ship, me, other);
  }

  /** Flies straight away from the ship of another team that came near. */
  private PlayerInput flee(WorldView view, ShipState ship, ShipStatus me) {
    doing = Doing.TASK;
    ShipState threat = view.ship(target);
    double[] away = unit(ship.x() - threat.x(), ship.y() - threat.y());
    if (away[0] == 0 && away[1] == 0) {
      away = new double[] {0, 1};
    }
    return cruise(
        view, ship, me, ship.x() + away[0] * values.notice(), ship.y() + away[1] * values.notice());
  }

  private PlayerInput attacking(WorldView view, ShipState ship, ShipStatus me, double aim) {
    doing = Doing.ATTACK;
    return attack(view, ship, me, view.ship(target), aim);
  }

  private static double distance(ShipState a, ShipState b) {
    return StrictMath.hypot(a.x() - b.x(), a.y() - b.y());
  }

  /**
   * Flies its path: to the point it heads for, and on to the next once it is within reach of it,
   * round again on a loop and back again at each end of one that is not. It starts at the nearest
   * point, and goes round a wall in the way.
   */
  private PlayerInput followPath(WorldView view, ShipState ship, ShipStatus me) {
    List<Point> path = orders.path();
    if (waypoint < 0) {
      double best = Double.MAX_VALUE;
      for (int k = 0; k < path.size(); k++) {
        double d = StrictMath.hypot(path.get(k).x() - ship.x(), path.get(k).y() - ship.y());
        if (d < best) {
          best = d;
          waypoint = k;
        }
      }
    }
    Point at = path.get(waypoint);
    if (StrictMath.hypot(at.x() - ship.x(), at.y() - ship.y()) < values.waypoint()) {
      if (orders.loop()) {
        waypoint = (waypoint + 1) % path.size();
      } else {
        if (waypoint + pathStep < 0 || waypoint + pathStep >= path.size()) {
          pathStep = -pathStep;
        }
        waypoint += pathStep;
      }
      at = path.get(waypoint);
    }
    return cruise(view, ship, me, at.x(), at.y());
  }

  /**
   * Flies toward a place at the cruise speed, making up for gravity, without stopping there; round
   * a wall in the way.
   */
  private PlayerInput cruise(
      WorldView view, ShipState ship, ShipStatus me, double goalX, double goalY) {
    double gx = goalX;
    double gy = goalY;
    if (!Walls.clearLine(view.walls(), ship.x(), ship.y(), gx, gy)) {
      double[] via = detourPoint(view, ship.x(), ship.y(), gx, gy);
      if (via != null) {
        gx = via[0];
        gy = via[1];
      }
    }
    Vec2 pull = view.gravityAt(ship.x(), ship.y());
    double[] toward = unit(gx - ship.x(), gy - ship.y());
    double ax =
        (toward[0] * values.cruiseSpeed() - ship.velocityX()) * values.steerGain() - pull.x();
    double ay =
        (toward[1] * values.cruiseSpeed() - ship.velocityY()) * values.steerGain() - pull.y();
    return push(ship, me, ax, ay, StrictMath.atan2(ay, ax));
  }

  /** The slot of the ship it escorts that is in play, the nearest when several fly it; -1. */
  private int escorted(WorldView view, int slot, ShipState ship) {
    int best = -1;
    double bestDistance = Double.MAX_VALUE;
    for (int i = 0; i < view.shipCount(); i++) {
      EnemyDef other = view.enemy(i);
      if (i == slot
          || other == null
          || !other.id().equals(orders.escort())
          || view.status(i).destroyed()) {
        continue;
      }
      double d = distance(ship, view.ship(i));
      if (d < bestDistance) {
        bestDistance = d;
        best = i;
      }
    }
    return best;
  }

  /**
   * Keeps by the ship it escorts: at the escort distance behind it, or on its own side of it when
   * it stands still, moving with it and closing on that place no faster than the cruise speed.
   */
  private PlayerInput keepBy(WorldView view, ShipState ship, ShipStatus me, ShipState other) {
    double[] behind = unit(-other.velocityX(), -other.velocityY());
    if (StrictMath.hypot(other.velocityX(), other.velocityY()) < 1) {
      behind = unit(ship.x() - other.x(), ship.y() - other.y());
    }
    if (behind[0] == 0 && behind[1] == 0) {
      behind = new double[] {0, 1};
    }
    double px = other.x() + behind[0] * values.escortDistance();
    double py = other.y() + behind[1] * values.escortDistance();
    double cx = (px - ship.x()) * values.placeGain();
    double cy = (py - ship.y()) * values.placeGain();
    double closing = StrictMath.hypot(cx, cy);
    if (closing > values.cruiseSpeed()) {
      cx *= values.cruiseSpeed() / closing;
      cy *= values.cruiseSpeed() / closing;
    }
    Vec2 pull = view.gravityAt(ship.x(), ship.y());
    double ax = (other.velocityX() + cx - ship.velocityX()) * values.steerGain() - pull.x();
    double ay = (other.velocityY() + cy - ship.velocityY()) * values.steerGain() - pull.y();
    return push(ship, me, ax, ay, StrictMath.atan2(ay, ax));
  }

  /**
   * Tells whether a bomb let go now would meet the target: its predicted path passes within the
   * bomb miss of the target's at the same moment, or ends, on a body, that near it. Never for a bot
   * without bombs, or with none left.
   */
  private boolean bombWouldHit(WorldView view, ShipState ship, ShipStatus me, ShipState other) {
    WeaponDef bomb = orders.bomb();
    if (bomb == null || me.rounds().get(orders.bombMount()) < bomb.ammoCost()) {
      return false;
    }
    double life = bomb.life();
    int points =
        StrictMath.max(2, (int) StrictMath.ceil(life / (AIM_STEPS * SimConstants.TICK_SECONDS)));
    List<Vec2> bombPath =
        view.predictPath(
                ship.x(),
                ship.y(),
                ship.velocityX() + bomb.muzzleSpeed() * StrictMath.cos(ship.heading()),
                ship.velocityY() + bomb.muzzleSpeed() * StrictMath.sin(ship.heading()),
                life,
                points)
            .points();
    List<Vec2> targetPath =
        other.landed()
            ? List.of()
            : view.predictPath(
                    other.x(), other.y(), other.velocityX(), other.velocityY(), life, points)
                .points();
    List<Vec2> ownPath =
        orders.abilities()
            ? view.predictPath(ship.x(), ship.y(), ship.velocityX(), ship.velocityY(), life, points)
                .points()
            : List.of();
    for (int k = 0; k < bombPath.size(); k++) {
      Vec2 at = bombPath.get(k);
      double tx = other.landed() || targetPath.isEmpty() ? other.x() : nth(targetPath, k).x();
      double ty = other.landed() || targetPath.isEmpty() ? other.y() : nth(targetPath, k).y();
      if (StrictMath.hypot(at.x() - tx, at.y() - ty) < values.bombMiss()) {
        // A duel bot with all its kit not when it would be within the blast itself where the bomb
        // meets the target, or where the bomb's life ends: the wave would throw it into the scenery
        // as hard as the target (docs/adr/0092).
        Vec2 end = bombPath.get(bombPath.size() - 1);
        return !orders.abilities()
            || (clearOfBlast(ownPath, k, at, bomb)
                && clearOfBlast(ownPath, bombPath.size() - 1, end, bomb));
      }
    }
    return false;
  }

  /**
   * Tells whether the ship, coasting, lies beyond a blast's reach at the k-th point of its path.
   */
  private static boolean clearOfBlast(List<Vec2> ownPath, int k, Vec2 blast, WeaponDef bomb) {
    if (ownPath.isEmpty()) {
      return true;
    }
    Vec2 me = nth(ownPath, k);
    return StrictMath.hypot(me.x() - blast.x(), me.y() - blast.y()) > bomb.blastReach();
  }

  /** The k-th point of a path, or its last when it ended sooner. */
  private static Vec2 nth(List<Vec2> path, int k) {
    return path.get(StrictMath.min(k, path.size() - 1));
  }

  /**
   * How far off it fires: the share of the firing range its eagerness gives, and for a duel bot
   * with all its kit no farther than its gun reaches, as the spreader's short fan (FX_R06.04.02).
   */
  double range() {
    double range = values.firingRange() * level.eagerness();
    return orders.abilities() && orders.gun() != null ? StrictMath.min(range, gunReach) : range;
  }

  /**
   * Tells whether a seeking missile fired now would find the target (FX_R06.04.04): it has one
   * left, and the target lies within the missile's sight and within half its cone of the nose, so
   * that the missile sees it as it leaves.
   */
  private boolean seekerWouldFind(ShipState ship, ShipStatus me, ShipState other) {
    WeaponDef seeker = orders.seeker();
    if (seeker == null || me.rounds().get(orders.seekerMount()) < seeker.ammoCost()) {
      return false;
    }
    double dx = other.x() - ship.x();
    double dy = other.y() - ship.y();
    double off =
        StrictMath.abs(
            StrictMath.IEEEremainder(StrictMath.atan2(dy, dx) - ship.heading(), 2 * StrictMath.PI));
    return StrictMath.hypot(dx, dy) < seeker.homing().seek()
        && off < StrictMath.toRadians(seeker.homing().cone()) / 2;
  }

  /**
   * Tells whether its target follows it: within notice, and behind it, more than a right angle off
   * its nose, where a mine laid behind it lies in the target's way.
   */
  private boolean followed(WorldView view, ShipState ship) {
    if (target < 0) {
      return false;
    }
    ShipState other = view.ship(target);
    double dx = other.x() - ship.x();
    double dy = other.y() - ship.y();
    double off =
        StrictMath.abs(
            StrictMath.IEEEremainder(StrictMath.atan2(dy, dx) - ship.heading(), 2 * StrictMath.PI));
    return StrictMath.hypot(dx, dy) < values.notice() && off > StrictMath.PI / 2;
  }

  /**
   * Chooses what to do with the pilot's piece of equipment, for a duel bot with all its kit
   * (docs/adr/0080): the afterburner when it closes in on a target beyond its range with the nose
   * on it and fuel to spare; the brake while it keeps out of a crash at more than its approach
   * speed; the jump when charged, along a dodge its nose already lies on, or toward a target beyond
   * its range with the nose on it; the shield pulse when the target is in play and within half its
   * standoff and its shield is at least the share below which it dodges.
   */
  private void equipment(WorldView view, int slot) {
    pressAbility = false;
    holdBrake = false;
    if (!orders.abilities()) {
      return;
    }
    ShipState ship = view.ship(slot);
    ShipStatus me = view.status(slot);
    double distance = Double.POSITIVE_INFINITY;
    double off = StrictMath.PI;
    boolean clear = false;
    double closingSpeed = 0;
    if (target >= 0) {
      ShipState other = view.ship(target);
      distance = distance(ship, other);
      closingSpeed = closing(ship, other);
      off =
          StrictMath.abs(
              StrictMath.IEEEremainder(
                  StrictMath.atan2(other.y() - ship.y(), other.x() - ship.x()) - ship.heading(),
                  2 * StrictMath.PI));
      clear = Walls.clearLine(view.walls(), ship.x(), ship.y(), other.x(), other.y());
    }
    // Not while it holds its velocity for a shot bent round a body (FX_R12.05).
    boolean closing = doing == Doing.ATTACK && distance > range() && clear && !curved;
    switch (me.ability()) {
      case AFTERBURNER ->
          // A burst only where the attack gives gas anyway: not on top of an approach already as
          // fast as it closes in, which spends the tank and comes in too fast (docs/adr/0092).
          pressAbility =
              closing
                  && off < values.aligned()
                  && me.fuel() > values.burstAbove() * tank
                  && closingSpeed < values.approachSpeed() * level.eagerness();
      case BRAKE -> holdBrake = doing == Doing.AVOID_CRASH && ship.speed() > values.approachSpeed();
      case JUMP -> {
        double dodgeOff =
            StrictMath.abs(
                StrictMath.IEEEremainder(plan.aimAngle() - ship.heading(), 2 * StrictMath.PI));
        pressAbility =
            me.abilityCharge() <= 0
                && ((doing == Doing.AVOID_SHOT && dodgeOff < values.aligned())
                    || (closing && off < values.aimed()));
      }
      case SHIELD_PULSE ->
          pressAbility =
              open(view)
                  && distance < values.standoff() / 2
                  && shieldLeft(me) >= values.dodgeBelow() * fullShield;
      case NONE -> {}
    }
  }

  /** Tells whether it attacks with bombs from above: it carries bombs, and has one left. */
  private boolean bombing(ShipStatus me) {
    return orders.bomb() != null && me.rounds().get(orders.bombMount()) >= orders.bomb().ammoCost();
  }

  // ---- 1. Keep out of a crash (FX_R12.03) ----

  /**
   * Where to point to get away from a crash ahead, or NaN when the coming path is safe. The path is
   * the one the ship would follow with the engine off, as far ahead as its look-ahead, its reaction
   * time and the time its engine needs to stop it from the speed it has. A body it would fall into,
   * a wall or the edge it would come near, a part of a mother ship people crew that it would come
   * near, a ship it touches and a ship it will hit each push it away; it thrusts along the sum.
   */
  private double awayFromCrash(WorldView view, int slot, ShipState ship) {
    double engine = view.status(slot).acceleration();
    double stopping = engine > 0 ? ship.speed() / engine : 0;
    double seconds = values.lookAhead() + level.reactionTime() + stopping;
    int points = StrictMath.max(1, (int) StrictMath.ceil(seconds / values.pathStep()));
    PredictedPath path =
        view.predictPath(ship.x(), ship.y(), ship.velocityX(), ship.velocityY(), seconds, points);
    double pushX = 0;
    double pushY = 0;
    PadDef landing = landingOn(view, ship);
    // Sinking onto the pad it wants, a path that ends on a body in the column under the pad ends
    // on what the pad stands on: the pad comes first, and is no danger (level review W6, B1).
    List<Vec2> along = path.points();
    boolean underPad =
        landing != null
            && !along.isEmpty()
            && aboveColumn(landing, ship, along.get(along.size() - 1));
    if (!path.endsOn().isEmpty() && !underPad && !touching(ship, along.get(along.size() - 1))) {
      for (int b = 0; b < view.bodyCount(); b++) {
        BodyState body = view.body(b);
        if (body.id().equals(path.endsOn())) {
          double[] unit = unit(ship.x() - body.x(), ship.y() - body.y());
          pushX += unit[0];
          pushY += unit[1];
        }
      }
    }
    String skip = landing == null ? "" : landing.id();
    double margin = ship.radius() + values.margin();
    List<WallDef> walls = view.walls();
    for (Vec2 point : path.points()) {
      if (landing != null && aboveColumn(landing, ship, point)) {
        // Sinking onto the pad it wants: the pad, and what lies under it, is no danger.
        continue;
      }
      // Coming slowly to what it goes to touch, it may come as near the surface that object lies on
      // as its contact gap (docs/adr/0092).
      double reach = touching(ship, point) ? ship.radius() + values.contactGap() : margin;
      double[] nearest = Walls.nearestPoint(walls, point.x(), point.y(), skip);
      boolean inside = Walls.inside(walls, point.x(), point.y(), skip);
      if (nearest != null && (inside || nearest[2] < reach)) {
        // Push the path off the wall where it comes near: along the wall's outward normal there,
        // which brakes a ship heading straight in and lifts one that skims along it.
        double[] unit =
            inside
                ? unit(nearest[0] - point.x(), nearest[1] - point.y())
                : unit(point.x() - nearest[0], point.y() - nearest[1]);
        pushX += unit[0];
        pushY += unit[1];
        break;
      }
      if (point.x() < reach
          || point.y() < reach
          || point.x() > view.width() - reach
          || point.y() > view.height() - reach) {
        double[] unit = unit(view.width() / 2 - ship.x(), view.height() / 2 - ship.y());
        pushX += unit[0];
        pushY += unit[1];
        break;
      }
    }
    for (MotherShipState mother : view.motherShips()) {
      // The parts of every mother ship people crew, its own team's too, where they will be as the
      // ship moves on: it does not fly into its hull, whether it attacks it or not (gate review
      // W9b, rounds 2 and 3). The parts of one no one crews are not seen, as before.
      if (mother.destroyed() || (mother.helm() == Crew.NONE && mother.gunner() == Crew.NONE)) {
        continue;
      }
      double[] off = partAhead(mother, path, margin);
      pushX += off[0];
      pushY += off[1];
    }
    // Another ship: pull away from one it touches, for two ships resting against each other stop
    // fighting (telemetry W4, B1), and get out of the way of one it will hit within the dodge time.
    for (int i = 0; i < view.shipCount(); i++) {
      if (i == slot || view.status(i).destroyed()) {
        continue;
      }
      ShipState other = view.ship(i);
      double dx = ship.x() - other.x();
      double dy = ship.y() - other.y();
      double reachBoth = ship.radius() + other.radius() + values.contactGap();
      double apart = StrictMath.sqrt(dx * dx + dy * dy);
      if (apart < reachBoth) {
        double[] unit = apart > 0 ? unit(dx, dy) : new double[] {0, 1};
        pushX += unit[0];
        pushY += unit[1];
        continue;
      }
      double wx = ship.velocityX() - other.velocityX();
      double wy = ship.velocityY() - other.velocityY();
      double speed2 = wx * wx + wy * wy;
      double t = speed2 > 0 ? -(dx * wx + dy * wy) / speed2 : -1;
      if (t > 0 && t < values.dodgeTime()) {
        double cx = dx + wx * t;
        double cy = dy + wy * t;
        if (StrictMath.sqrt(cx * cx + cy * cy) < reachBoth) {
          double[] unit = cx * cx + cy * cy > 0 ? unit(cx, cy) : unit(-wy, wx);
          pushX += unit[0];
          pushY += unit[1];
        }
      }
    }
    if (pushX == 0 && pushY == 0) {
      return Double.NaN;
    }
    return StrictMath.atan2(pushY, pushX);
  }

  /**
   * The way out from the first standing part of a mother ship that its coming path comes within a
   * reach of, each part where the mother ship will have carried it by then, as a unit; (0, 0) when
   * it comes near none.
   */
  private static double[] partAhead(MotherShipState mother, PredictedPath path, double reach) {
    List<Vec2> points = path.points();
    for (int k = 0; k < points.size(); k++) {
      double t = (k + 1) * path.secondsBetween();
      Vec2 point = points.get(k);
      for (MotherShipState.Part p : mother.parts()) {
        if (p.destroyed()) {
          continue;
        }
        double dx = point.x() - (p.x() + mother.velocityX() * t);
        double dy = point.y() - (p.y() + mother.velocityY() * t);
        double near = p.radius() + reach;
        if (dx * dx + dy * dy < near * near) {
          double[] away = unit(dx, dy);
          return away[0] == 0 && away[1] == 0 ? new double[] {0, 1} : away;
        }
      }
    }
    return new double[] {0, 0};
  }

  /**
   * Tells whether a point of its coming path lies within the reach of the place its task takes it
   * to touch, for a ship that comes no faster than its cruise speed; false when it goes to touch
   * nothing.
   */
  private boolean touching(ShipState ship, Vec2 point) {
    if (Double.isNaN(touchX) || ship.speed() > values.cruiseSpeed()) {
      return false;
    }
    return StrictMath.hypot(point.x() - touchX, point.y() - touchY) < touchReach;
  }

  /**
   * The pad the ship is sinking onto, or null: it is going to it, is above it, and sinks and drifts
   * no faster than twice the descent speed.
   */
  private PadDef landingOn(WorldView view, ShipState ship) {
    if (pad < 0) {
      return null;
    }
    PadDef p = view.pads().get(pad);
    double height = ship.y() - ship.radius() - p.y();
    boolean over = StrictMath.abs(ship.x() - p.x()) <= p.width() / 2;
    boolean slow =
        ship.velocityY() > -2 * values.descentSpeed()
            && StrictMath.abs(ship.velocityX()) < 2 * values.descentSpeed();
    return over && height > -ship.radius() && slow ? p : null;
  }

  /** Tells whether a point of the path lies in the column above the pad, down to its top. */
  private boolean aboveColumn(PadDef landing, ShipState ship, Vec2 point) {
    return StrictMath.abs(point.x() - landing.x()) <= landing.width() / 2 + ship.radius()
        && point.y() < ship.y() + ship.radius();
  }

  // ---- 2. Dodge fire ----

  /**
   * The shield a ship can count on: the whole of it, or for a shield in directions its weakest
   * part, the side a shot may find open (docs/adr/0114).
   */
  private static double shieldLeft(ShipStatus me) {
    double least = me.shield();
    for (double part : me.sectors()) {
      least = StrictMath.min(least, part);
    }
    return least;
  }

  /**
   * Where to point to get out of the way of the shot of another team that will come within reach
   * soonest, or NaN when none will within the dodge time, or its shield is still strong enough to
   * take it and it carries no flag. It thrusts across the shot's line, to the side it already lies
   * on, or, when it lies on the line, to the side its nose is nearer.
   */
  private double dodge(WorldView view, int slot, ShipState ship) {
    ShipStatus me = view.status(slot);
    if (shieldLeft(me) >= values.dodgeBelow() * fullShield && !TeamTasks.carriesFlag(view, slot)) {
      // The shield takes it: trade fire. A flag's carrier does not trade (docs/adr/0092).
      return Double.NaN;
    }
    int team = me.team();
    double soonest = values.dodgeTime();
    double acrossX = 0;
    double acrossY = 0;
    double side = 0;
    for (int i = 0; i < view.shotCount(); i++) {
      ShotState shot = view.shot(i);
      if (shot.owner() >= 0
          && shot.owner() < view.shipCount()
          && view.status(shot.owner()).team() == team) {
        continue;
      }
      double px = ship.x() - shot.x();
      double py = ship.y() - shot.y();
      double vx = shot.velocityX() - ship.velocityX();
      double vy = shot.velocityY() - ship.velocityY();
      double speed2 = vx * vx + vy * vy;
      if (speed2 == 0) {
        continue;
      }
      double t = (px * vx + py * vy) / speed2;
      if (t <= 0 || t >= soonest) {
        continue;
      }
      double cx = px - vx * t;
      double cy = py - vy * t;
      if (StrictMath.sqrt(cx * cx + cy * cy) > ship.radius() + shot.radius() + values.dodgeMargin()
          || !Walls.clearLine(view.walls(), shot.x(), shot.y(), ship.x(), ship.y())) {
        continue;
      }
      soonest = t;
      double speed = StrictMath.sqrt(speed2);
      acrossX = -vy / speed;
      acrossY = vx / speed;
      side = cx * acrossX + cy * acrossY;
    }
    if (acrossX == 0 && acrossY == 0) {
      return Double.NaN;
    }
    double sense;
    if (StrictMath.abs(side) > ship.radius() / 2) {
      sense = StrictMath.signum(side);
    } else {
      double nose =
          StrictMath.cos(ship.heading()) * acrossX + StrictMath.sin(ship.heading()) * acrossY;
      sense = nose >= 0 ? 1 : -1;
    }
    // Never out of the way of a shot and into a wall: the other side, or stay.
    if (!clearSide(view, ship, acrossX * sense, acrossY * sense)) {
      sense = -sense;
      if (!clearSide(view, ship, acrossX * sense, acrossY * sense)) {
        return Double.NaN;
      }
    }
    return StrictMath.atan2(acrossY * sense, acrossX * sense);
  }

  /**
   * Tells whether the ship can thrust a little way to one side: no wall, and not the edge of the
   * field, within twice the margin that way.
   */
  private boolean clearSide(WorldView view, ShipState ship, double dirX, double dirY) {
    double reach = ship.radius() + values.margin();
    double x = ship.x() + dirX * 2 * values.margin();
    double y = ship.y() + dirY * 2 * values.margin();
    double[] nearest = Walls.nearestPoint(view.walls(), x, y);
    if (nearest != null && (nearest[2] < reach || Walls.inside(view.walls(), x, y))) {
      return false;
    }
    return x > reach && y > reach && x < view.width() - reach && y < view.height() - reach;
  }

  // ---- 3. Refuel or repair ----

  /**
   * Low on fuel or hull, it goes to the nearest pad of its team that gives what it lacks, sinks
   * onto it upright and sits there until it has enough. Null when it needs nothing, the level has
   * no such pad, or it gave up a trip that did not reach the pad within the give-up time.
   */
  private PlayerInput service(WorldView view, ShipState ship, ShipStatus me) {
    boolean fuelLow = me.fuel() < values.refuelBelow() * tank;
    boolean hullLow = me.hull() < values.repairBelow() * fullHull;
    if (pad < 0) {
      if ((!fuelLow && !hullLow) || gaveUp) {
        return null;
      }
      pad = nearestPad(view, ship, me.team(), fuelLow, hullLow);
      if (pad < 0) {
        return null;
      }
      setOut = view.tick();
    }
    PadDef p = view.pads().get(pad);
    boolean wantsFuel =
        p.services().contains(PadDef.FUEL) && me.fuel() < values.serviceUntil() * tank;
    boolean wantsHull =
        p.services().contains(PadDef.REPAIR) && me.hull() < values.serviceUntil() * fullHull;
    if (!wantsFuel && !wantsHull) {
      pad = -1;
      return null;
    }
    double height = ship.y() - ship.radius() - p.y();
    boolean over =
        StrictMath.abs(ship.x() - p.x()) <= StrictMath.max(1, p.width() / 2 - ship.radius());
    if (ship.landed() && over && height < ship.radius()) {
      return PlayerInput.NONE;
    }
    if (!(over && height > -ship.radius())
        && view.tick() - setOut > values.serviceGiveUp() * SimConstants.TICKS_PER_SECOND) {
      // A pad it cannot reach, as one under a shield that pushes it away: better to fight on with
      // what it has than to burn its tank trying.
      pad = -1;
      gaveUp = true;
      return null;
    }
    Vec2 pull = view.gravityAt(ship.x(), ship.y());
    if (over
        && height > -ship.radius()
        && StrictMath.abs(ship.velocityX()) < 2 * values.descentSpeed()) {
      // Sink straight down onto it, upright, and coast the last bit with the engine off: a ship
      // lands only when it touches down without thrust.
      double sideways = clamp((p.x() - ship.x()) * values.placeGain(), values.descentSpeed());
      double ax = (sideways - ship.velocityX()) * values.steerGain() - pull.x();
      double ay = (-values.descentSpeed() - ship.velocityY()) * values.steerGain() - pull.y();
      double up = StrictMath.PI / 2;
      double aim = up + clamp(StrictMath.atan2(ay, ax) - up, values.landingTilt());
      double last =
          (values.descentSpeed() + StrictMath.abs(ship.velocityY())) * level.reactionTime()
              + ship.radius() / 2;
      if (ay <= 0 || height < last) {
        return new PlayerInput(0f, 0f, 0, (float) aim);
      }
      return push(ship, me, ax, ay, aim);
    }
    double goalX = p.x();
    double goalY = p.y() + ship.radius() + values.padApproach();
    if (!Walls.clearLine(view.walls(), ship.x(), ship.y(), goalX, goalY)) {
      // The pad lies behind a wall, as on a shelf seen from below: round it first.
      double[] via = detourPoint(view, ship.x(), ship.y(), goalX, goalY);
      if (via != null) {
        return steer(ship, me, via[0], via[1], pull);
      }
    }
    return steer(ship, me, goalX, goalY, pull);
  }

  /** The nearest pad of the team, or for every team, that gives what is lacking; -1 for none. */
  private static int nearestPad(
      WorldView view, ShipState ship, int team, boolean fuel, boolean hull) {
    int best = -1;
    double bestDistance = Double.MAX_VALUE;
    List<PadDef> pads = view.pads();
    for (int i = 0; i < pads.size(); i++) {
      PadDef p = pads.get(i);
      boolean gives =
          (fuel && p.services().contains(PadDef.FUEL))
              || (hull && p.services().contains(PadDef.REPAIR));
      if (!gives || (p.team() >= 0 && p.team() != team)) {
        continue;
      }
      double dx = p.x() - ship.x();
      double dy = p.y() - ship.y();
      double distance = dx * dx + dy * dy;
      if (distance < bestDistance) {
        bestDistance = distance;
        best = i;
      }
    }
    return best;
  }

  // ---- 4. The team modes (FX_R09.01.05–.09, docs/adr/0081): in TeamTasks ----

  /** What the team modes' tasks ask of this bot: its values, its target and how it flies. */
  private final TeamTasks.Flier flier =
      new TeamTasks.Flier() {
        @Override
        public BotsDef.Behaviour values() {
          return values;
        }

        @Override
        public int target() {
          return target;
        }

        @Override
        public List<PersonalitiesDef.Personality> crew() {
          return crew;
        }

        @Override
        public void onTask() {
          doing = Doing.TASK;
        }

        @Override
        public void touch(double x, double y, double reach) {
          touchX = x;
          touchY = y;
          touchReach = reach;
        }

        @Override
        public PlayerInput attacking(WorldView view, ShipState ship, ShipStatus me, double aim) {
          return DuelBot.this.attacking(view, ship, me, aim);
        }

        @Override
        public PlayerInput cruise(
            WorldView view, ShipState ship, ShipStatus me, double goalX, double goalY) {
          return DuelBot.this.cruise(view, ship, me, goalX, goalY);
        }

        @Override
        public PlayerInput steer(
            ShipState ship, ShipStatus me, double goalX, double goalY, Vec2 pull) {
          return DuelBot.this.steer(ship, me, goalX, goalY, pull);
        }

        @Override
        public PlayerInput keepBy(WorldView view, ShipState ship, ShipStatus me, ShipState other) {
          return DuelBot.this.keepBy(view, ship, me, other);
        }

        @Override
        public PlayerInput push(ShipState ship, ShipStatus me, double ax, double ay, double aim) {
          return DuelBot.this.push(ship, me, ax, ay, aim);
        }
      };

  // ---- 4. Attack ----

  /**
   * Hunts the target: around a wall that hides it; over a landed one, from where its shots come
   * down on it; and closer when it is beyond the share of the firing range the bot keeps to.
   */
  private PlayerInput attack(
      WorldView view, ShipState ship, ShipStatus me, ShipState other, double aim) {
    if (!Walls.clearLine(view.walls(), ship.x(), ship.y(), other.x(), other.y())) {
      return detour(view, ship, other);
    }
    double dx = other.x() - ship.x();
    double dy = other.y() - ship.y();
    double distance = StrictMath.sqrt(dx * dx + dy * dy);
    if (other.landed() || (orders.fromAbove() && bombing(me))) {
      // A bomber comes at its target as at a landed one: from above, where its bombs fall on it.
      Vec2 pull = view.gravityAt(other.x(), other.y());
      double g = StrictMath.sqrt(pull.x() * pull.x() + pull.y() * pull.y());
      if (g > 0) {
        // A shot at a landed target falls short unless it comes from above: climb to the
        // standoff height over it, against the pull there, and from there let the nose come down.
        double upX = -pull.x() / g;
        double upY = -pull.y() / g;
        double height = -dx * upX - dy * upY;
        double aside = StrictMath.abs(-dx * upY + dy * upX);
        double overX = other.x() + upX * values.standoff();
        double overY = other.y() + upY * values.standoff();
        // Holding, it falls toward the target in the pull, firing as it comes. Where nothing pulls
        // it, it holds only within its gun's reach, the shot's speed times its life; farther off
        // it comes nearer, or it would hang there for good (level review W6, B2).
        Vec2 pullHere = view.gravityAt(ship.x(), ship.y());
        boolean adrift = pullHere.x() == 0 && pullHere.y() == 0;
        boolean outOfReach = adrift && distance > (beam ? gunReach : muzzleSpeed * shotLife);
        if ((height < values.standoff() / 2 || aside > height || outOfReach)
            && Walls.clearLine(view.walls(), ship.x(), ship.y(), overX, overY)) {
          return steer(ship, me, overX, overY, pullHere);
        }
        return new PlayerInput(0f, 0f, 0, (float) aim);
      }
      if (distance < values.standoff()) {
        // Too close to turn the nose onto it in time: back away first.
        return new PlayerInput(0f, 1f, 0, (float) StrictMath.atan2(-dy, -dx));
      }
    }
    // A cautious bot backs off while the gap closes within the distance it keeps, and whatever the
    // gap does within that distance's own share of it: a bot of the most caution always within its
    // keep distance, a less cautious one only once its target is nearer still (docs/adr/0092).
    double keep = keepAway * values.closeIn() * range();
    if (keepAway > 0
        && !saving
        && distance < keep
        && (closing(ship, other) > 0 || distance < keepAway * keep)) {
      PlayerInput back = backOff(view, ship, me, other);
      if (back != null) {
        return back;
      }
    }
    double closing = closing(ship, other);
    double range = range();
    // A shot bent round a body leaves with the ship's velocity, and its window is narrow: it holds
    // its velocity while it turns its nose onto it (FX_R12.05).
    float thrust =
        !saving
                && !curved
                && distance > values.closeIn() * range
                && closing < values.approachSpeed() * level.eagerness()
            ? 1f
            : 0f;
    return new PlayerInput(0f, thrust, 0, (float) aim);
  }

  /** How fast it closes on another ship: their relative velocity along the line between them. */
  private static double closing(ShipState ship, ShipState other) {
    double dx = other.x() - ship.x();
    double dy = other.y() - ship.y();
    double distance = StrictMath.sqrt(dx * dx + dy * dy);
    return distance > 0
        ? ((ship.velocityX() - other.velocityX()) * dx
                + (ship.velocityY() - other.velocityY()) * dy)
            / distance
        : 0;
  }

  /**
   * A cautious bot backs off from a target too near (FX_R12.09, docs/adr/0082, 0092): to the place
   * on its own side of the target at the distance it keeps, at most at the cruise speed and making
   * up for gravity, as it flies to any place. It does not run: null when that place lies outside
   * the field, in a wall or a body, within its margin of one, or behind a wall, and it stands and
   * fights.
   */
  private PlayerInput backOff(WorldView view, ShipState ship, ShipStatus me, ShipState other) {
    double[] away = unit(ship.x() - other.x(), ship.y() - other.y());
    if (away[0] == 0 && away[1] == 0) {
      return null;
    }
    double keep = keepAway * values.closeIn() * range();
    double gx = other.x() + away[0] * keep;
    double gy = other.y() + away[1] * keep;
    double reach = ship.radius() + values.margin();
    if (gx < reach || gy < reach || gx > view.width() - reach || gy > view.height() - reach) {
      return null;
    }
    double[] wall = Walls.nearestPoint(view.walls(), gx, gy);
    if ((wall != null && wall[2] < reach)
        || Walls.inside(view.walls(), gx, gy)
        || !Walls.clearLine(view.walls(), ship.x(), ship.y(), gx, gy)) {
      return null;
    }
    for (int b = 0; b < view.bodyCount(); b++) {
      BodyState body = view.body(b);
      if (StrictMath.hypot(gx - body.x(), gy - body.y()) < body.radius() + reach) {
        return null;
      }
    }
    return steer(ship, me, gx, gy, view.gravityAt(ship.x(), ship.y()));
  }

  /**
   * The target is behind a wall: head for a point from which it can be seen, or a point on the way
   * to one. When there is none, it hovers and lets the safety rules keep it alive.
   */
  private PlayerInput detour(WorldView view, ShipState ship, ShipState other) {
    double[] goal = detourPoint(view, ship.x(), ship.y(), other.x(), other.y());
    if (goal == null) {
      return PlayerInput.NONE;
    }
    double toX = goal[0] - ship.x();
    double toY = goal[1] - ship.y();
    double distance = StrictMath.sqrt(toX * toX + toY * toY);
    double closing =
        distance > 0 ? (ship.velocityX() * toX + ship.velocityY() * toY) / distance : 0;
    float thrust = closing < values.approachSpeed() ? 1f : 0f;
    return new PlayerInput(0f, thrust, 0, (float) StrictMath.atan2(toY, toX));
  }

  /**
   * A point to head for when a wall stands between two places: one that sees both, or, when there
   * is none, one in sight from which such a point can be seen. Null when none will do.
   */
  private double[] detourPoint(WorldView view, double fromX, double fromY, double toX, double toY) {
    List<double[]> points = waypoints(view, fromX, fromY, toX, toY);
    List<WallDef> walls = view.walls();
    for (double[] point : points) {
      if (Walls.clearLine(walls, fromX, fromY, point[0], point[1])
          && Walls.clearLine(walls, point[0], point[1], toX, toY)) {
        return point;
      }
    }
    for (double[] first : points) {
      if (!Walls.clearLine(walls, fromX, fromY, first[0], first[1])) {
        continue;
      }
      for (double[] second : points) {
        if (Walls.clearLine(walls, first[0], first[1], second[0], second[1])
            && Walls.clearLine(walls, second[0], second[1], toX, toY)) {
          return first;
        }
      }
    }
    return null;
  }

  /** The points a detour may go through, in the order they are tried, inside the field and free. */
  private List<double[]> waypoints(
      WorldView view, double fromX, double fromY, double toX, double toY) {
    List<double[]> points = new ArrayList<>();
    double dx = toX - fromX;
    double dy = toY - fromY;
    double length = StrictMath.sqrt(dx * dx + dy * dy);
    if (length > 0) {
      // Across the line, upward first, so that a bot in a cave climbs over what is in the way.
      double px = -dy / length;
      double py = dx / length;
      if (py < 0) {
        px = -px;
        py = -py;
      }
      double mx = (fromX + toX) / 2;
      double my = (fromY + toY) / 2;
      for (double offset : values.detourOffsets()) {
        add(view, points, mx + px * offset, my + py * offset);
        add(view, points, mx - px * offset, my - py * offset);
      }
    }
    for (double offset : values.detourSteps()) {
      for (double[] from : new double[][] {{fromX, fromY}, {toX, toY}}) {
        add(view, points, from[0], from[1] + offset);
        add(view, points, from[0] + offset, from[1]);
        add(view, points, from[0], from[1] - offset);
        add(view, points, from[0] - offset, from[1]);
      }
    }
    return points;
  }

  private void add(WorldView view, List<double[]> points, double x, double y) {
    double margin = values.margin();
    if (x > margin
        && y > margin
        && x < view.width() - margin
        && y < view.height() - margin
        && !Walls.inside(view.walls(), x, y)) {
      points.add(new double[] {x, y});
    }
  }

  /** A part of a mother ship to shoot at, as a ship that moves with it, and its mother ship. */
  private record PartTarget(ShipState part, MotherShipState mother) {}

  /**
   * The part to shoot at of a mother ship of another team that people crew (gate review W9b, B1),
   * when it is nearer than the ship it would otherwise attack, or there is none: the nearest
   * standing turret of such a mother ship; with no turret left, its nearest standing shield
   * generator, for while one stands the core takes no damage (round 2); with neither, its core.
   * Null for none. A mother ship no one crews is left alone, as before.
   */
  private static PartTarget crewedPart(WorldView view, int team, ShipState ship, ShipState other) {
    double best = other == null ? Double.MAX_VALUE : distance(ship, other);
    PartTarget found = null;
    for (MotherShipState mother : view.motherShips()) {
      if (mother.destroyed()
          || mother.team() == team
          || (mother.helm() == Crew.NONE && mother.gunner() == Crew.NONE)) {
        continue;
      }
      MotherShipState.Part aimed = nearestPart(mother, PartDef.TURRET, ship);
      aimed = aimed != null ? aimed : nearestPart(mother, PartDef.SHIELD, ship);
      aimed = aimed != null ? aimed : nearestPart(mother, PartDef.CORE, ship);
      double nearest =
          aimed == null
              ? Double.MAX_VALUE
              : StrictMath.hypot(aimed.x() - ship.x(), aimed.y() - ship.y());
      if (nearest < best) {
        best = nearest;
        found =
            new PartTarget(
                new ShipState(
                    aimed.x(),
                    aimed.y(),
                    mother.velocityX(),
                    mother.velocityY(),
                    mother.heading(),
                    0,
                    0,
                    aimed.radius(),
                    false),
                mother);
      }
    }
    return found;
  }

  /** The standing part of a kind of a mother ship nearest a ship; null for none. */
  private static MotherShipState.Part nearestPart(
      MotherShipState mother, String kind, ShipState ship) {
    MotherShipState.Part found = null;
    double nearest = Double.MAX_VALUE;
    for (MotherShipState.Part p : mother.parts()) {
      if (!p.destroyed() && kind.equals(p.kind())) {
        double d = StrictMath.hypot(p.x() - ship.x(), p.y() - ship.y());
        if (d < nearest) {
          nearest = d;
          found = p;
        }
      }
    }
    return found;
  }

  /**
   * Attacks a part of a crewed mother ship (gate review W9b, round 2) from outside the mother
   * ship's reach, so that it does not fly into its hull: it comes no nearer the mother ship's
   * centre than the reach of its standing parts, its own radius and its margin, and keeps the room
   * it needs to stop in, at its engine's acceleration after its reaction time, from the speed it
   * closes at. Nearer, it goes back out to the share of its firing range it closes in to, or to
   * twice its margin outside that reach, the farther; out there it closes in as on a ship while the
   * part is beyond that share of its firing range, and otherwise holds and fires.
   */
  private PlayerInput attackPart(WorldView view, ShipState ship, ShipStatus me, double aim) {
    if (!Walls.clearLine(view.walls(), ship.x(), ship.y(), part.x(), part.y())) {
      return detour(view, ship, part);
    }
    MotherShipState mother = partOf;
    double[] out = unit(ship.x() - mother.x(), ship.y() - mother.y());
    if (out[0] == 0 && out[1] == 0) {
      out = new double[] {0, 1};
    }
    double apart = StrictMath.hypot(ship.x() - mother.x(), ship.y() - mother.y());
    double reach = ship.radius() + values.margin();
    for (MotherShipState.Part p : mother.parts()) {
      if (!p.destroyed()) {
        reach =
            StrictMath.max(
                reach,
                StrictMath.hypot(p.x() - mother.x(), p.y() - mother.y())
                    + p.radius()
                    + ship.radius()
                    + values.margin());
      }
    }
    double hold = StrictMath.max(reach + values.margin(), values.closeIn() * range());
    // How fast it closes on the mother ship's centre, and the room it needs to stop.
    double closing =
        -((ship.velocityX() - mother.velocityX()) * out[0]
            + (ship.velocityY() - mother.velocityY()) * out[1]);
    double engine = me.acceleration();
    double stopping =
        closing <= 0
            ? 0
            : engine > 0
                ? closing * level.reactionTime() + closing * closing / (2 * engine)
                : Double.MAX_VALUE;
    if (apart - stopping < reach) {
      return steer(
          ship,
          me,
          mother.x() + out[0] * hold,
          mother.y() + out[1] * hold,
          view.gravityAt(ship.x(), ship.y()));
    }
    float thrust =
        !saving
                && distance(ship, part) > values.closeIn() * range()
                && apart - stopping > hold
                && closing(ship, part) < values.approachSpeed() * level.eagerness()
            ? 1f
            : 0f;
    return new PlayerInput(0f, thrust, 0, (float) aim);
  }

  /** A target as one that has landed: it moves straight, and gravity does not pull it. */
  private static ShipState held(ShipState other) {
    return new ShipState(
        other.x(),
        other.y(),
        other.velocityX(),
        other.velocityY(),
        other.heading(),
        0,
        0,
        other.radius(),
        true);
  }

  /**
   * The nearest ship of another team that is in play, or -1; given a guard's orders, the nearest
   * inside the zone it guards.
   */
  private static int nearestEnemy(WorldView view, int slot, ShipState ship, Orders inZone) {
    int team = view.status(slot).team();
    int best = -1;
    double bestDistance = Double.MAX_VALUE;
    for (int i = 0; i < view.shipCount(); i++) {
      ShipStatus status = view.status(i);
      if (i == slot || status.destroyed() || status.team() == team) {
        continue;
      }
      ShipState other = view.ship(i);
      if (inZone != null && !inZone.inZone(other.x(), other.y())) {
        continue;
      }
      double dx = other.x() - ship.x();
      double dy = other.y() - ship.y();
      double distance = dx * dx + dy * dy;
      if (distance < bestDistance) {
        bestDistance = distance;
        best = i;
      }
    }
    return best;
  }

  // ---- The aim ----

  /**
   * The heading that makes a shot meet the target, as the level aims (FX_R12.04). The shot leaves
   * the ship's centre with the ship's velocity plus the muzzle speed, so the lead is worked out in
   * the bot's own frame. A straight aim leaves gravity out. A local aim adds the difference between
   * the pull on the target, none when it has landed, and the pull on the shot halfway, as if each
   * were the same all the way. An aim by the path starts there and corrects itself twice against
   * the shot's and the target's predicted paths.
   */
  private double aimAt(WorldView view, ShipState ship, ShipState other) {
    double rx = other.x() - ship.x();
    double ry = other.y() - ship.y();
    if (beam) {
      // A beam hits at once and is not bent: straight at the target.
      return StrictMath.atan2(ry, rx);
    }
    double vx = other.velocityX() - ship.velocityX();
    double vy = other.velocityY() - ship.velocityY();
    double t = flightTime(rx, ry, vx, vy);
    if (t <= 0) {
      return StrictMath.atan2(ry, rx);
    }
    double ax = rx + vx * t;
    double ay = ry + vy * t;
    if (BotsDef.AIM_STRAIGHT.equals(level.aim())) {
      return StrictMath.atan2(ay, ax);
    }
    Vec2 onTarget = other.landed() ? new Vec2(0, 0) : view.gravityAt(other.x(), other.y());
    Vec2 onShot = view.gravityAt((ship.x() + other.x()) / 2, (ship.y() + other.y()) / 2);
    ax += 0.5 * (onTarget.x() - onShot.x()) * t * t;
    ay += 0.5 * (onTarget.y() - onShot.y()) * t * t;
    double aim = StrictMath.atan2(ay, ax);
    if (BotsDef.AIM_LOCAL.equals(level.aim())) {
      return aim;
    }
    return byPath(view, ship, other, aim, t);
  }

  /** The time a shot at the muzzle speed takes to meet a target moving straight; -1 for never. */
  private double flightTime(double rx, double ry, double vx, double vy) {
    double a = vx * vx + vy * vy - muzzleSpeed * muzzleSpeed;
    double b = 2 * (rx * vx + ry * vy);
    double c = rx * rx + ry * ry;
    if (StrictMath.abs(a) < 1e-9) {
      return b < 0 ? -c / b : -1;
    }
    double discriminant = b * b - 4 * a * c;
    if (discriminant < 0) {
      return -1;
    }
    double root = StrictMath.sqrt(discriminant);
    double t1 = (-b - root) / (2 * a);
    double t2 = (-b + root) / (2 * a);
    return StrictMath.min(t1, t2) > 0 ? StrictMath.min(t1, t2) : StrictMath.max(t1, t2);
  }

  /** How many steps apart the points of a path the aim is checked against lie. */
  private static final int AIM_STEPS = 2;

  /** How many times the aim by the path corrects itself. */
  private static final int AIM_ROUNDS = 2;

  /**
   * How far the paths are followed: half as long again as a straight shot would fly, and a quarter
   * of a second more, so that a shot bent by gravity still meets the target within them.
   */
  private static final double HORIZON_FACTOR = 1.5;

  private static final double HORIZON_EXTRA = 0.25;

  /**
   * Corrects an aim against the predicted paths (FX_R04.21): where the shot passes nearest the
   * target, the aim turns by the angle, seen from the bot, between the two.
   */
  private double byPath(WorldView view, ShipState ship, ShipState other, double aim, double t) {
    double horizon = StrictMath.min(shotLife, HORIZON_FACTOR * t + HORIZON_EXTRA);
    int points =
        StrictMath.max(2, (int) StrictMath.ceil(horizon / (AIM_STEPS * SimConstants.TICK_SECONDS)));
    List<Vec2> targetPath;
    if (other.landed()) {
      targetPath = new ArrayList<>();
      double step = horizon / points;
      for (int k = 1; k <= points; k++) {
        targetPath.add(
            new Vec2(
                other.x() + other.velocityX() * step * k,
                other.y() + other.velocityY() * step * k));
      }
    } else {
      targetPath =
          view.predictPath(
                  other.x(), other.y(), other.velocityX(), other.velocityY(), horizon, points)
              .points();
    }
    for (int round = 0; round < AIM_ROUNDS; round++) {
      List<Vec2> shotPath =
          view.predictPath(
                  ship.x(),
                  ship.y(),
                  ship.velocityX() + muzzleSpeed * StrictMath.cos(aim),
                  ship.velocityY() + muzzleSpeed * StrictMath.sin(aim),
                  horizon,
                  points)
              .points();
      int n = StrictMath.min(shotPath.size(), targetPath.size());
      if (n < 2) {
        return aim;
      }
      double best = Double.MAX_VALUE;
      double[] shotAt = null;
      double[] targetAt = null;
      for (int k = 0; k + 1 < n; k++) {
        Vec2 s0 = shotPath.get(k);
        Vec2 s1 = shotPath.get(k + 1);
        Vec2 t0 = targetPath.get(k);
        Vec2 t1 = targetPath.get(k + 1);
        double d0x = t0.x() - s0.x();
        double d0y = t0.y() - s0.y();
        double ddx = (t1.x() - s1.x()) - d0x;
        double ddy = (t1.y() - s1.y()) - d0y;
        double dd = ddx * ddx + ddy * ddy;
        double u = dd > 0 ? clampShare(-(d0x * ddx + d0y * ddy) / dd) : 0;
        double mx = d0x + ddx * u;
        double my = d0y + ddy * u;
        double miss = mx * mx + my * my;
        if (miss < best) {
          best = miss;
          shotAt = new double[] {s0.x() + (s1.x() - s0.x()) * u, s0.y() + (s1.y() - s0.y()) * u};
          targetAt = new double[] {t0.x() + (t1.x() - t0.x()) * u, t0.y() + (t1.y() - t0.y()) * u};
        }
      }
      double turn =
          StrictMath.atan2(targetAt[1] - ship.y(), targetAt[0] - ship.x())
              - StrictMath.atan2(shotAt[1] - ship.y(), shotAt[0] - ship.x());
      aim += StrictMath.IEEEremainder(turn, 2 * StrictMath.PI);
    }
    return aim;
  }

  // ---- 5. Patrol (FX_R12.03) ----

  /**
   * With no one to fight: near a body that pulls harder than the orbit pull, it holds an orbit
   * round it at the height it found itself, in the sense it was already going; elsewhere it hovers
   * where it was when it began.
   */
  private PlayerInput patrol(WorldView view, ShipState ship, ShipStatus me) {
    Vec2 pull = view.gravityAt(ship.x(), ship.y());
    int strongest = -1;
    double strongestPull = values.orbitPull();
    for (int b = 0; b < view.bodyCount(); b++) {
      double p = view.pullFrom(b, ship.x(), ship.y());
      if (p > strongestPull) {
        strongestPull = p;
        strongest = b;
      }
    }
    if (strongest < 0) {
      orbiting = -1;
      if (Double.isNaN(holdX)) {
        holdX = ship.x();
        holdY = ship.y();
      }
      return steer(ship, me, holdX, holdY, pull);
    }
    holdX = Double.NaN;
    BodyState body = view.body(strongest);
    double rx = ship.x() - body.x();
    double ry = ship.y() - body.y();
    double r = StrictMath.sqrt(rx * rx + ry * ry);
    double ux = rx / r;
    double uy = ry / r;
    double relVx = ship.velocityX() - body.velocityX();
    double relVy = ship.velocityY() - body.velocityY();
    if (orbiting != strongest) {
      orbiting = strongest;
      orbitRadius = StrictMath.max(r, body.radius() + ship.radius() + 2 * values.margin());
      double turning = rx * relVy - ry * relVx;
      orbitSense = turning < 0 ? -1 : 1;
    }
    double inward = -(pull.x() * ux + pull.y() * uy);
    double circular = StrictMath.sqrt(StrictMath.max(0, inward * r));
    double outward = (orbitRadius - r) * values.placeGain();
    double wantX = body.velocityX() - uy * orbitSense * circular + ux * outward;
    double wantY = body.velocityY() + ux * orbitSense * circular + uy * outward;
    double ax = (wantX - ship.velocityX()) * values.steerGain() - pull.x();
    double ay = (wantY - ship.velocityY()) * values.steerGain() - pull.y();
    return push(ship, me, ax, ay, StrictMath.atan2(ay, ax));
  }

  /** Flies toward a place, at most at the cruise speed, and stops there, making up for gravity. */
  private PlayerInput steer(ShipState ship, ShipStatus me, double goalX, double goalY, Vec2 pull) {
    double dx = goalX - ship.x();
    double dy = goalY - ship.y();
    double distance = StrictMath.sqrt(dx * dx + dy * dy);
    double speed = StrictMath.min(values.cruiseSpeed(), distance * values.placeGain());
    double wantX = distance > 0 ? dx / distance * speed : 0;
    double wantY = distance > 0 ? dy / distance * speed : 0;
    double ax = (wantX - ship.velocityX()) * values.steerGain() - pull.x();
    double ay = (wantY - ship.velocityY()) * values.steerGain() - pull.y();
    return push(ship, me, ax, ay, StrictMath.atan2(ay, ax));
  }

  /**
   * Points the nose where it wants to push, and gives as much gas as that needs once it is there.
   */
  private PlayerInput push(ShipState ship, ShipStatus me, double ax, double ay, double aim) {
    double wanted = StrictMath.sqrt(ax * ax + ay * ay);
    double off = StrictMath.abs(StrictMath.IEEEremainder(aim - ship.heading(), 2 * StrictMath.PI));
    float thrust =
        off < values.aligned() && me.acceleration() > 0
            ? (float) StrictMath.min(1, wanted / me.acceleration())
            : 0f;
    return new PlayerInput(0f, thrust, 0, (float) aim);
  }

  private static double[] unit(double x, double y) {
    double length = StrictMath.sqrt(x * x + y * y);
    return length > 0 ? new double[] {x / length, y / length} : new double[] {0, 0};
  }

  private static double clamp(double value, double most) {
    return StrictMath.max(-most, StrictMath.min(most, value));
  }

  private static double clampShare(double value) {
    return StrictMath.max(0, StrictMath.min(1, value));
  }
}
