package net.force2dev.fysix2.format.internal;

import java.util.Map;
import java.util.regex.Pattern;
import net.force2dev.fysix2.format.api.BeamDef;
import net.force2dev.fysix2.format.api.BotsDef;
import net.force2dev.fysix2.format.api.CampaignDef;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.HomingDef;
import net.force2dev.fysix2.format.api.LaidMineDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.ProfilesDef;
import net.force2dev.fysix2.format.api.ProgressDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SoundDef;
import net.force2dev.fysix2.format.api.SpreadDef;
import net.force2dev.fysix2.format.api.TextsDef;
import net.force2dev.fysix2.format.api.WeaponDef;

/** Rejects ship classes, weapons and rule sets whose values the game has no meaning for. */
public final class DataChecks {

  private DataChecks() {}

  private static void require(boolean ok, String source, String problem) {
    if (!ok) {
      throw new FormatException(source, problem);
    }
  }

  private static boolean positive(double value) {
    return value > 0 && Double.isFinite(value);
  }

  private static boolean notNegative(double value) {
    return value >= 0 && Double.isFinite(value);
  }

  /**
   * Checks a ship class.
   *
   * @param ship the class
   * @param source name used in the error message
   * @return the same class
   * @throws FormatException naming the first value that is wrong
   */
  public static ShipDef ship(ShipDef ship, String source) {
    require(ship.shape().size() >= 3, source, "shape: a ship outline needs at least three points");
    require(positive(ship.radius()), source, "radius: must be positive");
    require(positive(ship.mass()), source, "mass: must be positive");
    require(notNegative(ship.engineForce()), source, "engineForce: must not be negative");
    require(notNegative(ship.turnRate()), source, "turnRate: must not be negative");
    require(positive(ship.hull()), source, "hull: must be positive");
    require(notNegative(ship.shield()), source, "shield: must not be negative");
    require(notNegative(ship.shieldDelay()), source, "shieldDelay: must not be negative");
    require(notNegative(ship.shieldRate()), source, "shieldRate: must not be negative");
    require(notNegative(ship.energy()), source, "energy: must not be negative");
    require(notNegative(ship.energyRate()), source, "energyRate: must not be negative");
    require(notNegative(ship.fuel()), source, "fuel: must not be negative");
    require(notNegative(ship.fuelMass()), source, "fuelMass: must not be negative");
    for (String weapon : ship.weapons()) {
      require(weapon != null && !weapon.isBlank(), source, "weapons: an empty name");
    }
    for (Map.Entry<String, Double> item : ship.equipment().entrySet()) {
      require(
          ShipDef.EQUIPMENT.contains(item.getKey()),
          source,
          "equipment: '" + item.getKey() + "' is not one of " + ShipDef.EQUIPMENT);
      require(
          item.getValue() != null && notNegative(item.getValue()),
          source,
          "equipment." + item.getKey() + ": the mass must not be negative");
    }
    for (Map.Entry<String, Integer> magazine : ship.magazines().entrySet()) {
      require(
          ship.weapons().contains(magazine.getKey()),
          source,
          "magazines: '" + magazine.getKey() + "' is not one of the ship's weapons");
      require(
          magazine.getValue() != null && magazine.getValue() >= 1 && magazine.getValue() <= 1000,
          source,
          "magazines." + magazine.getKey() + ": 1 to 1000 rounds");
    }
    return ship;
  }

  /**
   * Checks a weapon.
   *
   * @param weapon the weapon
   * @param source name used in the error message
   * @return the same weapon
   * @throws FormatException naming the first value that is wrong
   */
  public static WeaponDef weapon(WeaponDef weapon, String source) {
    // Ships, turrets and pickups name it; without a name nothing could (architecture review W6,
    // N5).
    require(weapon.id() != null && !weapon.id().isBlank(), source, "id: must not be empty");
    require(notNegative(weapon.muzzleSpeed()), source, "muzzleSpeed: must not be negative");
    require(positive(weapon.fireRate()), source, "fireRate: must be positive");
    require(positive(weapon.shotMass()), source, "shotMass: must be positive");
    require(positive(weapon.shotRadius()), source, "shotRadius: must be positive");
    require(notNegative(weapon.damage()), source, "damage: must not be negative");
    require(notNegative(weapon.impactDamage()), source, "impactDamage: must not be negative");
    require(positive(weapon.life()), source, "life: must be positive");
    require(
        weapon.gravityFactor() >= 0 && weapon.gravityFactor() <= 2,
        source,
        "gravityFactor: must be 0 to 2");
    require(notNegative(weapon.energyCost()), source, "energyCost: must not be negative");
    require(
        notNegative(weapon.ammoCost()) && weapon.ammoCost() == StrictMath.rint(weapon.ammoCost()),
        source,
        "ammoCost: whole rounds, 0 for a weapon without ammunition");
    require(weapon.maxLive() >= 1, source, "maxLive: at least one shot");
    require(notNegative(weapon.blastImpulse()), source, "blastImpulse: must not be negative");
    require(
        weapon.blastImpulse() == 0 || positive(weapon.blastReach()),
        source,
        "blastReach: a weapon that explodes must reach somewhere");
    require(notNegative(weapon.blastReach()), source, "blastReach: must not be negative");
    require(
        notNegative(weapon.blastDamagePerImpulse()),
        source,
        "blastDamagePerImpulse: must not be negative");
    LaidMineDef mine = weapon.mine();
    if (mine != null) {
      // A mine hurts by its blast alone (FX_R06.04.06).
      require(positive(weapon.blastImpulse()), source, "blastImpulse: a mine must explode");
      require(
          weapon.damage() == 0 && weapon.impactDamage() == 0,
          source,
          "damage, impactDamage: a mine hurts by its blast alone; 0");
      require(
          positive(mine.trigger()) && mine.trigger() <= MAX_MINE_TRIGGER,
          source,
          "mine.trigger: above 0 and at most " + (long) MAX_MINE_TRIGGER + " e");
      require(
          notNegative(mine.arming()) && mine.arming() <= LONGEST_ARMING,
          source,
          "mine.arming: 0 to " + (long) LONGEST_ARMING + " s");
    }
    kind(weapon, source);
    return weapon;
  }

  /**
   * Checks what kind of weapon it is (docs/adr/0080): a mine, a fan of shots or a beam, at most one
   * of them; a shot that seeks may not be a mine or a beam; and a beam does not explode.
   */
  private static void kind(WeaponDef weapon, String source) {
    int kinds =
        (weapon.mine() != null ? 1 : 0)
            + (weapon.spread() != null ? 1 : 0)
            + (weapon.beam() != null ? 1 : 0);
    require(kinds <= 1, source, "mine, spread, beam: a weapon is at most one of them");
    SpreadDef spread = weapon.spread();
    if (spread != null) {
      require(
          spread.count() >= 2 && spread.count() <= MOST_IN_A_FAN,
          source,
          "spread.count: 2 to " + MOST_IN_A_FAN + " shots");
      require(
          positive(spread.angle()) && spread.angle() <= 180,
          source,
          "spread.angle: above 0 and at most 180 degrees");
    }
    HomingDef homing = weapon.homing();
    if (homing != null) {
      require(
          weapon.mine() == null && weapon.beam() == null,
          source,
          "homing: a mine or a beam does not seek");
      require(
          positive(homing.turnRate()) && homing.turnRate() <= FASTEST_TURN,
          source,
          "homing.turnRate: above 0 and at most " + (long) FASTEST_TURN + " degrees per second");
      require(
          positive(homing.seek()) && homing.seek() <= FARTHEST,
          source,
          "homing.seek: above 0 and at most " + (long) FARTHEST + " e");
      require(
          positive(homing.cone()) && homing.cone() <= 180,
          source,
          "homing.cone: above 0 and at most 180 degrees");
    }
    BeamDef beam = weapon.beam();
    if (beam != null) {
      require(
          positive(beam.range()) && beam.range() <= FARTHEST,
          source,
          "beam.range: above 0 and at most " + (long) FARTHEST + " e");
      require(weapon.blastImpulse() == 0, source, "blastImpulse: a beam does not explode; 0");
    }
  }

  /** The most shots one volley of a fan may fire. */
  private static final int MOST_IN_A_FAN = 16;

  /** The fastest a seeking shot may turn, in degrees per second. */
  private static final double FASTEST_TURN = 1080;

  /** The farthest a seeking shot may see or a beam reach, in e. */
  private static final double FARTHEST = 5000;

  /** The farthest a laid mine may sense a ship, in e, as a level's mine. */
  private static final double MAX_MINE_TRIGGER = 1000;

  /** The longest a laid mine may take to arm, in seconds. */
  private static final double LONGEST_ARMING = 60;

  /**
   * Checks a rule set.
   *
   * @param rules the rule set
   * @param source name used in the error message
   * @return the same rule set
   * @throws FormatException naming the first value that is wrong
   */
  public static RuleSet rules(RuleSet rules, String source) {
    require(!rules.name().isBlank(), source, "name: must not be empty");
    require(rules.lives() >= 1 && rules.lives() <= 99, source, "lives: must be 1 to 99");
    require(notNegative(rules.timeLimit()), source, "timeLimit: must not be negative");
    require(
        rules.damageFactor() >= 0 && rules.damageFactor() <= 10,
        source,
        "damageFactor: must be 0 to 10");
    require(
        rules.gravityFactor() >= 0 && rules.gravityFactor() <= 2,
        source,
        "gravityFactor: must be 0 to 2");
    require(
        rules.gameSpeed() >= 0.5 && rules.gameSpeed() <= 1.5,
        source,
        "gameSpeed: must be 0.5 to 1.5");
    return rules;
  }

  private static boolean share(double value) {
    return value >= 0 && value <= 1;
  }

  /** The fewest difficulty levels the bots' file may hold (FX_R12.04). */
  private static final int LEAST_LEVELS = 3;

  /** The simulation's step, in seconds: no bot can think more often. */
  private static final double ONE_STEP = 1.0 / 120;

  /** The slowest reaction a level may have, in seconds. */
  private static final double SLOWEST_REACTION = 2;

  /** The largest aim error a level may have, in radians: about 29°, beyond which it never hits. */
  private static final double LARGEST_AIM_ERROR = 0.5;

  /**
   * The farthest a bot may look ahead along its path, in seconds: each look works out the path step
   * by step, so a very long one would hold up the game.
   */
  private static final double LONGEST_LOOK = 10;

  /**
   * Checks the bots' data: every value has a meaning, and there are at least three difficulty
   * levels with names of their own.
   *
   * @param bots the bots' data
   * @param source name used in the error message
   * @return the same data
   * @throws FormatException naming the first value that is wrong
   */
  public static BotsDef bots(BotsDef bots, String source) {
    BotsDef.Behaviour b = bots.behaviour();
    require(b != null, source, "behaviour: the field is missing");
    String[] names = {
      "lookAhead",
      "pathStep",
      "margin",
      "contactGap",
      "dodgeTime",
      "dodgeMargin",
      "serviceGiveUp",
      "padApproach",
      "descentSpeed",
      "landingTilt",
      "cruiseSpeed",
      "steerGain",
      "placeGain",
      "aligned",
      "approachSpeed",
      "standoff",
      "firingRange",
      "aimed",
      "orbitPull",
      "notice",
      "waypoint",
      "escortDistance",
      "mineSpacing",
      "bombMiss"
    };
    double[] values = {
      b.lookAhead(),
      b.pathStep(),
      b.margin(),
      b.contactGap(),
      b.dodgeTime(),
      b.dodgeMargin(),
      b.serviceGiveUp(),
      b.padApproach(),
      b.descentSpeed(),
      b.landingTilt(),
      b.cruiseSpeed(),
      b.steerGain(),
      b.placeGain(),
      b.aligned(),
      b.approachSpeed(),
      b.standoff(),
      b.firingRange(),
      b.aimed(),
      b.orbitPull(),
      b.notice(),
      b.waypoint(),
      b.escortDistance(),
      b.mineSpacing(),
      b.bombMiss()
    };
    for (int i = 0; i < names.length; i++) {
      require(positive(values[i]), source, "behaviour." + names[i] + ": must be positive");
    }
    require(b.pathStep() <= b.lookAhead(), source, "behaviour.pathStep: at most lookAhead");
    require(
        b.lookAhead() <= LONGEST_LOOK,
        source,
        "behaviour.lookAhead: at most " + LONGEST_LOOK + " s");
    require(
        b.aligned() < StrictMath.PI && b.aimed() < StrictMath.PI && b.landingTilt() < StrictMath.PI,
        source,
        "behaviour.aligned, behaviour.aimed, behaviour.landingTilt: less than half a turn");
    String[] shareNames = {"dodgeBelow", "refuelBelow", "repairBelow", "serviceUntil", "closeIn"};
    double[] shares = {
      b.dodgeBelow(), b.refuelBelow(), b.repairBelow(), b.serviceUntil(), b.closeIn()
    };
    for (int i = 0; i < shares.length; i++) {
      require(share(shares[i]), source, "behaviour." + shareNames[i] + ": must be 0 to 1");
    }
    require(
        b.serviceUntil() > b.refuelBelow() && b.serviceUntil() > b.repairBelow(),
        source,
        "behaviour.serviceUntil: must be above refuelBelow and repairBelow");
    for (Double offset : b.detourOffsets()) {
      require(
          offset != null && positive(offset), source, "behaviour.detourOffsets: positive lengths");
    }
    for (Double step : b.detourSteps()) {
      require(step != null && positive(step), source, "behaviour.detourSteps: positive lengths");
    }
    require(
        bots.levels().size() >= LEAST_LEVELS,
        source,
        "levels: at least " + LEAST_LEVELS + " difficulty levels");
    java.util.List<String> ids = new java.util.ArrayList<>();
    for (int i = 0; i < bots.levels().size(); i++) {
      BotsDef.Level level = bots.levels().get(i);
      String where = "levels[" + i + "].";
      require(level != null, source, "levels[" + i + "]: an empty entry");
      require(
          level.id() != null && level.id().matches("[a-z]+"),
          source,
          where + "id: lower-case letters");
      require(!ids.contains(level.id()), source, where + "id: '" + level.id() + "' is given twice");
      ids.add(level.id());
      require(
          level.reactionTime() >= ONE_STEP && level.reactionTime() <= SLOWEST_REACTION,
          source,
          where + "reactionTime: one step to " + SLOWEST_REACTION + " s");
      require(
          level.aimError() >= 0 && level.aimError() <= LARGEST_AIM_ERROR,
          source,
          where + "aimError: 0 to " + LARGEST_AIM_ERROR + " radians");
      require(
          level.eagerness() > 0 && level.eagerness() <= 1,
          source,
          where + "eagerness: above 0, at most 1");
      require(
          level.aim() != null && BotsDef.AIMS.contains(level.aim()),
          source,
          where + "aim: one of " + BotsDef.AIMS);
    }
    return bots;
  }

  /**
   * Checks the player's settings.
   *
   * @param settings the settings
   * @param source name used in the error message
   * @return the same settings
   * @throws FormatException naming the first value that is wrong
   */
  public static SettingsDef settings(SettingsDef settings, String source) {
    require(settings.players().size() == 4, source, "players: one entry for each of four players");
    for (int i = 0; i < settings.players().size(); i++) {
      SettingsDef.PlayerControlsDef player = settings.players().get(i);
      String where = "players[" + i + "].";
      require(
          player.device().equals("keyboard") || player.device().matches("gamepad[1-4]"),
          source,
          where + "device: keyboard or gamepad1 to gamepad4");
      require(
          player.steering().equals("turn") || player.steering().equals("point"),
          source,
          where + "steering: turn or point");
    }
    require(share(settings.volumeAll()), source, "volumeAll: must be 0 to 1");
    require(share(settings.volumeEffects()), source, "volumeEffects: must be 0 to 1");
    require(share(settings.volumeMusic()), source, "volumeMusic: must be 0 to 1");
    require(share(settings.volumeInterface()), source, "volumeInterface: must be 0 to 1");
    require(share(settings.distortion()), source, "distortion: must be 0 to 1");
    require(share(settings.shake()), source, "shake: must be 0 to 1");
    require(share(settings.flashes()), source, "flashes: must be 0 to 1");
    require(share(settings.particles()), source, "particles: must be 0 to 1");
    require(settings.zoom() >= 0.25 && settings.zoom() <= 8, source, "zoom: must be 0.25 to 8");
    require(
        settings.textScale() >= 0.75 && settings.textScale() <= 2,
        source,
        "textScale: must be 0.75 to 2");
    require(!settings.language().isBlank(), source, "language: must not be empty");
    return settings;
  }

  /**
   * Rejects a campaign that names no mission, names one twice, or opens a mission by one that is
   * not listed before it, which would wait for ever (FX_R10.11).
   *
   * @param campaign the campaign as read
   * @param source the file's name, for the message
   * @return the same campaign
   * @throws FormatException naming the file and the first field that is wrong
   */
  public static CampaignDef campaign(CampaignDef campaign, String source) {
    require(campaign.name() != null && !campaign.name().isBlank(), source, "name: must be given");
    require(campaign.description() != null, source, "description: must be given, maybe empty");
    require(
        whole(campaign.missions()) && !campaign.missions().isEmpty(),
        source,
        "missions: a list of at least one mission");
    java.util.List<String> listed = new java.util.ArrayList<>();
    for (int m = 0; m < campaign.missions().size(); m++) {
      CampaignDef.Entry entry = campaign.missions().get(m);
      String where = "missions[" + m + "]";
      require(
          entry.mission() != null && !entry.mission().isBlank(),
          source,
          where + ".mission: the mission's file");
      require(
          !listed.contains(entry.mission()),
          source,
          where + ".mission: '" + entry.mission() + "' is listed more than once");
      require(whole(entry.after()), source, where + ".after: a list, empty for none");
      java.util.List<String> named = new java.util.ArrayList<>();
      for (String before : entry.after()) {
        require(
            listed.contains(before),
            source,
            where
                + ".after: '"
                + before
                + "' is not a mission listed before it, so it could never be opened");
        require(
            !named.contains(before),
            source,
            where + ".after: '" + before + "' is named more than once");
        named.add(before);
      }
      listed.add(entry.mission());
    }
    return campaign;
  }

  /**
   * Rejects progress of no meaning: a mission without a name, stars outside 0 to 3, or one player's
   * win of a mission given twice, whatever the case of the name (FX_R10.11).
   *
   * @param progress the progress as read
   * @param source the file's name, for the message
   * @return the same progress
   * @throws FormatException naming the file and the first field that is wrong
   */
  public static ProgressDef progress(ProgressDef progress, String source) {
    require(whole(progress.won()), source, "won: a list, empty when nothing is won");
    java.util.List<String> seen = new java.util.ArrayList<>();
    for (int i = 0; i < progress.won().size(); i++) {
      ProgressDef.Entry entry = progress.won().get(i);
      String where = "won[" + i + "]";
      require(entry.player() != null, source, where + ".player: a profile's name, or empty");
      require(
          entry.mission() != null && !entry.mission().isBlank(),
          source,
          where + ".mission: the mission's file");
      require(
          entry.stars() >= 0 && entry.stars() <= MissionDef.MOST_STARS,
          source,
          where + ".stars: 0 to " + MissionDef.MOST_STARS);
      String key = entry.player().toLowerCase(java.util.Locale.ROOT) + "\n" + entry.mission();
      require(
          !seen.contains(key),
          source,
          where + ": '" + entry.player() + "' has won '" + entry.mission() + "' once already");
      seen.add(key);
    }
    return progress;
  }

  /** A list that is there and holds no gap. */
  private static boolean whole(java.util.List<?> list) {
    if (list == null) {
      return false;
    }
    for (Object item : list) {
      if (item == null) {
        return false;
      }
    }
    return true;
  }

  /**
   * Checks the players' profiles.
   *
   * @param profiles the profiles
   * @param source name used in the error message
   * @return the same profiles
   * @throws FormatException naming the first value that is wrong
   */
  public static ProfilesDef profiles(ProfilesDef profiles, String source) {
    java.util.List<String> names = new java.util.ArrayList<>();
    for (int i = 0; i < profiles.profiles().size(); i++) {
      ProfilesDef.Profile p = profiles.profiles().get(i);
      String where = "profiles[" + i + "].";
      require(p != null, source, where + ": a profile");
      require(
          p.name() != null && !p.name().isBlank() && p.name().length() <= 16,
          source,
          where + "name: 1 to 16 characters");
      require(
          !names.contains(p.name().toLowerCase(java.util.Locale.ROOT)),
          source,
          where + "name: '" + p.name() + "' is taken by another profile");
      names.add(p.name().toLowerCase(java.util.Locale.ROOT));
      require(
          ProfilesDef.COLOURS.contains(p.colour()),
          source,
          where + "colour: one of " + ProfilesDef.COLOURS);
      require(p.controls() != null && p.stats() != null, source, where + ": controls and stats");
      require(
          p.controls().device().equals("keyboard") || p.controls().device().matches("gamepad[1-4]"),
          source,
          where + "controls.device: keyboard or gamepad1 to gamepad4");
      require(
          p.controls().steering().equals("turn") || p.controls().steering().equals("point"),
          source,
          where + "controls.steering: turn or point");
      ProfilesDef.Stats s = p.stats();
      require(
          s.matches() >= 0
              && s.wins() >= 0
              && s.wins() <= s.matches()
              && s.shotsFired() >= 0
              && s.hits() >= 0
              && s.kills() >= 0
              && s.losses() >= 0
              && s.ownCrashes() >= 0
              && notNegative(s.flightSeconds()),
          source,
          where + "stats: counts not negative, and no more wins than matches");
    }
    return profiles;
  }

  /**
   * Checks the parameters of a sound.
   *
   * @param sound the parameters
   * @param source name used in the error message
   * @return the same parameters
   * @throws FormatException naming the first value that is wrong
   */
  public static SoundDef sound(SoundDef sound, String source) {
    require(
        java.util.List.of("effect", "interface", "music").contains(sound.category()),
        source,
        "category: effect, interface or music");
    require(sound.priority() >= 1 && sound.priority() <= 10, source, "priority: 1 to 10");
    require(
        java.util.List.of("sine", "square", "saw", "noise").contains(sound.wave()),
        source,
        "wave: sine, square, saw or noise");
    require(
        sound.frequency() > 0 && sound.frequency() <= 20_000, source, "frequency: 0 to 20000 Hz");
    require(
        sound.frequencyEnd() > 0 && sound.frequencyEnd() <= 20_000,
        source,
        "frequencyEnd: 0 to 20000 Hz");
    require(share(sound.noise()), source, "noise: must be 0 to 1");
    require(notNegative(sound.attack()), source, "attack: must not be negative");
    require(notNegative(sound.decay()), source, "decay: must not be negative");
    require(share(sound.sustain()), source, "sustain: must be 0 to 1");
    require(notNegative(sound.release()), source, "release: must not be negative");
    require(
        sound.duration() > 0 && sound.duration() <= 10,
        source,
        "duration: more than 0, at most 10 s");
    require(
        sound.attack() + sound.decay() + sound.release() <= sound.duration() + 1e-9,
        source,
        "attack, decay and release must fit in the duration");
    require(share(sound.volume()), source, "volume: must be 0 to 1");
    return sound;
  }

  /** A key of the texts: dotted names, each starting with a small letter, such as menu.quit. */
  private static final Pattern TEXT_KEY =
      Pattern.compile("[a-z][A-Za-z0-9]*(\\.[a-z][A-Za-z0-9]*)*");

  /**
   * Checks the interface's texts in one language (FX_R16.09).
   *
   * @param texts the texts
   * @param source name used in the error message
   * @return the same texts
   * @throws FormatException naming the first key that is wrong
   */
  public static TextsDef texts(TextsDef texts, String source) {
    for (Map.Entry<String, String> entry : texts.texts().entrySet()) {
      String key = entry.getKey();
      require(
          TEXT_KEY.matcher(key).matches(),
          source,
          "texts." + key + ": a key is a dotted name, such as menu.quit");
      require(entry.getValue() != null, source, "texts." + key + ": the text is missing");
      try {
        TextsDef.placeholders(entry.getValue());
      } catch (IllegalArgumentException e) {
        throw new FormatException(source, "texts." + key + ": " + e.getMessage());
      }
    }
    return texts;
  }
}
