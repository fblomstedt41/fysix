package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.sim.api.Simulations;

/** The tuning values the client uses. The simulation never sees them. */
public final class ClientTuning {

  private double cameraZoom;
  private double cameraBaseView;
  private double cameraOpenView;
  private double cameraMaxView;
  private double cameraSpeedSeconds;
  private double cameraGravityThreshold;
  private double cameraZoomOutTime;
  private double cameraZoomInTime;
  private double cameraFightDistance;
  private double cameraJoinShare;
  private double ghostSampleSeconds;
  private double ghostStrength;
  private double assistPathSeconds;
  private double sandboxDistance;
  private double sandboxObjectRadius;
  private double sandboxObjectMass;
  private double blastPush;
  private double blastRadius;
  private double exhaustRate;
  private double exhaustSpeed;
  private double exhaustSpread;
  private double exhaustLife;
  private double exhaustGravityFactor;
  private double explosionReferenceImpulse;
  private double explosionSparks;
  private double explosionSparkSpeed;
  private double explosionSparkLife;
  private double explosionSmoke;
  private double explosionSmokeSpeed;
  private double explosionSmokeLife;
  private double explosionFlashRadius;
  private double explosionFlashLife;
  private double shakeAmplitude;
  private double shakeSeconds;
  private double contactSparksPerSpeed;
  private double shieldMarkLife;
  private double wavesBannerSeconds;
  private double boardCharactersPerSecond;
  private double featSlingPoints;
  private double featNearPassPoints;
  private double featLapPoints;
  private double featCurvedShotPoints;
  private double featMovingLandingPoints;
  private double featShownSeconds;
  private double glowTight;
  private double glowWide;
  private double glowThreshold;
  private double lightEngine;
  private double lightEngineReach;
  private double lightExplosion;
  private double lightExplosionReach;
  private double lightStar;
  private double lightStarReach;
  private double lightHaze;
  private double flashCalm;
  private double glowTightSpread;
  private double glowWideSpread;
  private double lightNozzle;
  private double lightExplosionYellow;
  private double flashCalmProtected;
  private double particleBounce;
  private double particleWakeReach;
  private double particleWakePush;
  private double dustMost;
  private double dustGravity;
  private double dustSwirl;
  private double dustDrag;
  private double dustJetReach;
  private double dustJetPush;
  private double dustWavePush;
  private double gridSpacing;
  private double gridBend;
  private double gridRipple;
  private double lensStrength;
  private double speedLinesSeconds;
  private double speedLinesFullOver;
  private double slowdownSize;
  private double slowdownPace;
  private double slowdownSeconds;
  private double gridStrength;
  private double dustStrength;
  private double dustSize;
  private double dustStreak;
  private double dustLongestStreak;
  private double speedLinesCount;
  private double speedLinesStrength;
  private double speedLinesLength;

  /** How much of the ground the backdrop under text over the world lays (FX_R16.20). */
  private double backdropStrength;

  /** How long a ship's display tells that it was brought back for running dry (docs/adr/0090). */
  private double dryNoticeSeconds;

  private double cameraSharedMargin;
  private double cameraZoomKeySeconds;
  private double cameraClassicFactor;
  private double shakeFadeViews;
  private double cameraOwnMargin;
  private double cameraWallViewPerFree;

  /**
   * The names of the values the client uses.
   *
   * @return the names
   */
  public static List<String> names() {
    return List.of(
        "camera.zoom",
        "camera.baseView",
        "camera.openView",
        "camera.maxView",
        "camera.speedSeconds",
        "camera.gravityThreshold",
        "camera.zoomOutTime",
        "camera.zoomInTime",
        "camera.fightDistance",
        "camera.joinShare",
        "ghost.sampleSeconds",
        "ghost.strength",
        "assist.pathSeconds",
        "sandbox.distance",
        "sandbox.objectRadius",
        "sandbox.objectMass",
        "blast.push",
        "blast.radius",
        "exhaust.rate",
        "exhaust.speed",
        "exhaust.spread",
        "exhaust.life",
        "exhaust.gravityFactor",
        "explosion.referenceImpulse",
        "explosion.sparks",
        "explosion.sparkSpeed",
        "explosion.sparkLife",
        "explosion.smoke",
        "explosion.smokeSpeed",
        "explosion.smokeLife",
        "explosion.flashRadius",
        "explosion.flashLife",
        "shake.amplitude",
        "shake.seconds",
        "contact.sparksPerSpeed",
        "shield.markLife",
        "waves.bannerSeconds",
        "board.charsPerSecond",
        "feat.slingPoints",
        "feat.nearPassPoints",
        "feat.lapPoints",
        "feat.curvedShotPoints",
        "feat.movingLandingPoints",
        "feat.shownSeconds",
        "glow.tight",
        "glow.wide",
        "glow.threshold",
        "light.engine",
        "light.engineReach",
        "light.explosion",
        "light.explosionReach",
        "light.star",
        "light.starReach",
        "light.haze",
        "flash.calm",
        "glow.tightSpread",
        "glow.wideSpread",
        "light.nozzle",
        "light.explosionYellow",
        "flash.calmProtected",
        "particle.bounce",
        "particle.wakeReach",
        "particle.wakePush",
        "dust.most",
        "dust.gravity",
        "dust.swirl",
        "dust.drag",
        "dust.jetReach",
        "dust.jetPush",
        "dust.wavePush",
        "grid.spacing",
        "grid.bend",
        "grid.ripple",
        "lens.strength",
        "speedLines.seconds",
        "speedLines.fullOver",
        "slowdown.size",
        "slowdown.pace",
        "slowdown.seconds",
        "grid.strength",
        "dust.strength",
        "dust.size",
        "dust.streak",
        "dust.longestStreak",
        "speedLines.count",
        "speedLines.strength",
        "speedLines.length",
        "backdrop.strength",
        "dry.noticeSeconds",
        "camera.sharedMargin",
        "camera.zoomKeySeconds",
        "camera.classicFactor",
        "shake.fadeViews",
        "camera.ownMargin",
        "camera.wallViewPerFree");
  }

  /** The values that must be greater than zero for the client to have a meaning for them. */
  private static final List<String> POSITIVE =
      List.of(
          "camera.zoom",
          "camera.baseView",
          "camera.openView",
          "camera.maxView",
          "camera.fightDistance",
          "camera.joinShare",
          "ghost.sampleSeconds",
          "ghost.strength",
          "assist.pathSeconds",
          "sandbox.objectRadius",
          "sandbox.objectMass",
          "blast.radius",
          "exhaust.life",
          "explosion.referenceImpulse",
          "explosion.sparkLife",
          "explosion.smokeLife",
          "explosion.flashLife",
          "shake.seconds",
          "shield.markLife",
          "board.charsPerSecond",
          "feat.shownSeconds",
          "light.engineReach",
          "light.explosionReach",
          "light.starReach",
          "particle.wakeReach",
          "dust.size",
          "glow.tightSpread",
          "glow.wideSpread",
          "dry.noticeSeconds",
          "camera.sharedMargin",
          "camera.zoomKeySeconds",
          "camera.classicFactor",
          "shake.fadeViews",
          "camera.ownMargin",
          "camera.wallViewPerFree");

  /** The values that are shares of a whole and so may not be more than 1 (FX_R19.05). */
  private static final List<String> AT_MOST_WHOLE =
      List.of(
          "glow.threshold",
          "light.haze",
          "light.explosionYellow",
          "flash.calm",
          "flash.calmProtected",
          "backdrop.strength");

  /**
   * The values that are shares, at most 1: a bounce that kept more than all of the speed would gain
   * it, a strength above 1 means nothing, and a calm flash or haze above 1 would be brighter than
   * the full one (docs/adr/0105).
   */
  private static final List<String> SHARES =
      List.of(
          "particle.bounce",
          "flash.calm",
          "light.haze",
          "grid.strength",
          "dust.strength",
          "speedLines.strength",
          "slowdown.pace");

  /** The most grains of star dust a level may hold: each is kept in memory and moved each frame. */
  static final double MOST_DUST_GRAINS = 20_000;

  /** The most speed lines round a ship. */
  static final double MOST_SPEED_LINES = 32;

  /**
   * The slowest share of its speed a slowdown may take a match to (FX_R14.18): the match loop's own
   * floor.
   */
  static final double LEAST_SLOWDOWN_PACE = net.force2dev.fysix2.session.api.Match.LEAST_SLOWDOWN;

  /**
   * The largest value a client name may have: 1 for a share, a store's or a count's largest, and no
   * limit for the others (docs/adr/0105).
   *
   * @param name the name of the value
   * @return the ceiling, or infinity for none
   */
  public static double ceiling(String name) {
    if (SHARES.contains(name) || AT_MOST_WHOLE.contains(name)) {
      return 1;
    }
    return switch (name) {
      case "dust.most" -> MOST_DUST_GRAINS;
      case "speedLines.count" -> MOST_SPEED_LINES;
      case "ghost.strength" -> 0.5;
      case "camera.joinShare" -> 1;
      default -> Double.POSITIVE_INFINITY;
    };
  }

  /**
   * The smallest value a client name may have: the match loop's floor for the slowdown's pace, and
   * 0 for the others (docs/adr/0105).
   *
   * @param name the name of the value
   * @return the floor
   */
  public static double floor(String name) {
    return name.equals("slowdown.pace") ? LEAST_SLOWDOWN_PACE : 0;
  }

  /**
   * Says what is wrong with giving a value to one of the client's names.
   *
   * @param name the name of the value
   * @param value the value
   * @return the problem in words, or an empty text when the client can use the value
   */
  public static String problem(String name, double value) {
    if (!Double.isFinite(value) || value < 0) {
      return "must be a number that is not negative: " + value;
    }
    if (value == 0 && POSITIVE.contains(name)) {
      return "must be greater than zero";
    }
    if (value > 1 && AT_MOST_WHOLE.contains(name)) {
      return "is a share and must be at most 1: " + value;
    }
    if (name.equals("ghost.strength") && value > 0.5) {
      // A ghost as strong as a ship would be taken for one (docs/adr/0106).
      return "must be at most 0.5";
    }
    if (name.equals("camera.joinShare") && value >= 1) {
      // The panes join below this share of the largest view and split above the largest: at 1
      // or more there is no room between, and the picture would jump at one threshold.
      return "must be less than 1";
    }
    if (value > ceiling(name)) {
      return "must be at most " + ceiling(name) + ": " + value;
    }
    if (value < floor(name)) {
      return "must be at least " + floor(name) + ": " + value;
    }
    return "";
  }

  /**
   * Checks the values read from a tuning file against those the game uses: no name that no part of
   * the game uses, none missing, and every value one the simulation or the client can use
   * (FX_R19.05).
   *
   * @param tuning the values read from the file
   * @param file the file's name, for the message
   * @throws FormatException naming the file and the value
   */
  public static void check(TuningSet tuning, String file) {
    List<String> known = new ArrayList<>(Simulations.tuningNames());
    known.addAll(names());
    for (String name : tuning.values().keySet()) {
      if (!known.contains(name)) {
        throw new FormatException(file, "values." + name + ": no part of the game uses it");
      }
    }
    for (String name : known) {
      if (!tuning.values().containsKey(name)) {
        throw new FormatException(file, "values." + name + ": the value is missing");
      }
    }
    for (String name : Simulations.tuningNames()) {
      String problem = Simulations.tuningProblem(name, tuning.value(name));
      if (problem != null && !problem.isEmpty()) {
        throw new FormatException(file, "values." + name + ": " + problem);
      }
    }
    for (String name : names()) {
      String problem = problem(name, tuning.value(name));
      if (!problem.isEmpty()) {
        throw new FormatException(file, "values." + name + ": " + problem);
      }
    }
  }

  /**
   * Reads the client's values.
   *
   * @param set the tuning data
   */
  public ClientTuning(TuningSet set) {
    cameraZoom = set.value("camera.zoom");
    cameraBaseView = set.value("camera.baseView");
    cameraOpenView = set.value("camera.openView");
    cameraMaxView = set.value("camera.maxView");
    cameraSpeedSeconds = set.value("camera.speedSeconds");
    cameraGravityThreshold = set.value("camera.gravityThreshold");
    cameraZoomOutTime = set.value("camera.zoomOutTime");
    cameraZoomInTime = set.value("camera.zoomInTime");
    cameraFightDistance = set.value("camera.fightDistance");
    cameraJoinShare = set.value("camera.joinShare");
    ghostSampleSeconds = set.value("ghost.sampleSeconds");
    ghostStrength = set.value("ghost.strength");
    assistPathSeconds = set.value("assist.pathSeconds");
    sandboxDistance = set.value("sandbox.distance");
    sandboxObjectRadius = set.value("sandbox.objectRadius");
    sandboxObjectMass = set.value("sandbox.objectMass");
    blastPush = set.value("blast.push");
    blastRadius = set.value("blast.radius");
    exhaustRate = set.value("exhaust.rate");
    exhaustSpeed = set.value("exhaust.speed");
    exhaustSpread = set.value("exhaust.spread");
    exhaustLife = set.value("exhaust.life");
    exhaustGravityFactor = set.value("exhaust.gravityFactor");
    explosionReferenceImpulse = set.value("explosion.referenceImpulse");
    explosionSparks = set.value("explosion.sparks");
    explosionSparkSpeed = set.value("explosion.sparkSpeed");
    explosionSparkLife = set.value("explosion.sparkLife");
    explosionSmoke = set.value("explosion.smoke");
    explosionSmokeSpeed = set.value("explosion.smokeSpeed");
    explosionSmokeLife = set.value("explosion.smokeLife");
    explosionFlashRadius = set.value("explosion.flashRadius");
    explosionFlashLife = set.value("explosion.flashLife");
    shakeAmplitude = set.value("shake.amplitude");
    shakeSeconds = set.value("shake.seconds");
    contactSparksPerSpeed = set.value("contact.sparksPerSpeed");
    shieldMarkLife = set.value("shield.markLife");
    wavesBannerSeconds = set.value("waves.bannerSeconds");
    boardCharactersPerSecond = set.value("board.charsPerSecond");
    featSlingPoints = set.value("feat.slingPoints");
    featNearPassPoints = set.value("feat.nearPassPoints");
    featLapPoints = set.value("feat.lapPoints");
    featCurvedShotPoints = set.value("feat.curvedShotPoints");
    featMovingLandingPoints = set.value("feat.movingLandingPoints");
    featShownSeconds = set.value("feat.shownSeconds");
    glowTight = set.value("glow.tight");
    glowWide = set.value("glow.wide");
    glowThreshold = set.value("glow.threshold");
    lightEngine = set.value("light.engine");
    lightEngineReach = set.value("light.engineReach");
    lightExplosion = set.value("light.explosion");
    lightExplosionReach = set.value("light.explosionReach");
    lightStar = set.value("light.star");
    lightStarReach = set.value("light.starReach");
    lightHaze = set.value("light.haze");
    flashCalm = set.value("flash.calm");
    glowTightSpread = set.value("glow.tightSpread");
    glowWideSpread = set.value("glow.wideSpread");
    lightNozzle = set.value("light.nozzle");
    lightExplosionYellow = set.value("light.explosionYellow");
    flashCalmProtected = set.value("flash.calmProtected");
    particleBounce = set.value("particle.bounce");
    particleWakeReach = set.value("particle.wakeReach");
    particleWakePush = set.value("particle.wakePush");
    dustMost = set.value("dust.most");
    dustGravity = set.value("dust.gravity");
    dustSwirl = set.value("dust.swirl");
    dustDrag = set.value("dust.drag");
    dustJetReach = set.value("dust.jetReach");
    dustJetPush = set.value("dust.jetPush");
    dustWavePush = set.value("dust.wavePush");
    gridSpacing = set.value("grid.spacing");
    gridBend = set.value("grid.bend");
    gridRipple = set.value("grid.ripple");
    lensStrength = set.value("lens.strength");
    speedLinesSeconds = set.value("speedLines.seconds");
    speedLinesFullOver = set.value("speedLines.fullOver");
    slowdownSize = set.value("slowdown.size");
    slowdownPace = set.value("slowdown.pace");
    slowdownSeconds = set.value("slowdown.seconds");
    gridStrength = set.value("grid.strength");
    dustStrength = set.value("dust.strength");
    dustSize = set.value("dust.size");
    dustStreak = set.value("dust.streak");
    dustLongestStreak = set.value("dust.longestStreak");
    speedLinesCount = set.value("speedLines.count");
    speedLinesStrength = set.value("speedLines.strength");
    speedLinesLength = set.value("speedLines.length");
    backdropStrength = set.value("backdrop.strength");
    dryNoticeSeconds = set.value("dry.noticeSeconds");
    cameraSharedMargin = set.value("camera.sharedMargin");
    cameraZoomKeySeconds = set.value("camera.zoomKeySeconds");
    cameraClassicFactor = set.value("camera.classicFactor");
    shakeFadeViews = set.value("shake.fadeViews");
    cameraOwnMargin = set.value("camera.ownMargin");
    cameraWallViewPerFree = set.value("camera.wallViewPerFree");
  }

  /**
   * Changes a value if the client uses it.
   *
   * @param name the name of the value
   * @param value the new value
   * @return true when the name is one of the client's
   */
  public boolean set(String name, double value) {
    switch (name) {
      case "camera.zoom" -> cameraZoom = value;
      case "camera.baseView" -> cameraBaseView = value;
      case "camera.openView" -> cameraOpenView = value;
      case "camera.maxView" -> cameraMaxView = value;
      case "camera.speedSeconds" -> cameraSpeedSeconds = value;
      case "camera.gravityThreshold" -> cameraGravityThreshold = value;
      case "camera.zoomOutTime" -> cameraZoomOutTime = value;
      case "camera.zoomInTime" -> cameraZoomInTime = value;
      case "camera.fightDistance" -> cameraFightDistance = value;
      case "camera.joinShare" -> cameraJoinShare = value;
      case "ghost.sampleSeconds" -> ghostSampleSeconds = value;
      case "ghost.strength" -> ghostStrength = value;
      case "assist.pathSeconds" -> assistPathSeconds = value;
      case "sandbox.distance" -> sandboxDistance = value;
      case "sandbox.objectRadius" -> sandboxObjectRadius = value;
      case "sandbox.objectMass" -> sandboxObjectMass = value;
      case "blast.push" -> blastPush = value;
      case "blast.radius" -> blastRadius = value;
      case "exhaust.rate" -> exhaustRate = value;
      case "exhaust.speed" -> exhaustSpeed = value;
      case "exhaust.spread" -> exhaustSpread = value;
      case "exhaust.life" -> exhaustLife = value;
      case "exhaust.gravityFactor" -> exhaustGravityFactor = value;
      case "explosion.referenceImpulse" -> explosionReferenceImpulse = value;
      case "explosion.sparks" -> explosionSparks = value;
      case "explosion.sparkSpeed" -> explosionSparkSpeed = value;
      case "explosion.sparkLife" -> explosionSparkLife = value;
      case "explosion.smoke" -> explosionSmoke = value;
      case "explosion.smokeSpeed" -> explosionSmokeSpeed = value;
      case "explosion.smokeLife" -> explosionSmokeLife = value;
      case "explosion.flashRadius" -> explosionFlashRadius = value;
      case "explosion.flashLife" -> explosionFlashLife = value;
      case "shake.amplitude" -> shakeAmplitude = value;
      case "shake.seconds" -> shakeSeconds = value;
      case "contact.sparksPerSpeed" -> contactSparksPerSpeed = value;
      case "shield.markLife" -> shieldMarkLife = value;
      case "waves.bannerSeconds" -> wavesBannerSeconds = value;
      case "board.charsPerSecond" -> boardCharactersPerSecond = value;
      case "feat.slingPoints" -> featSlingPoints = value;
      case "feat.nearPassPoints" -> featNearPassPoints = value;
      case "feat.lapPoints" -> featLapPoints = value;
      case "feat.curvedShotPoints" -> featCurvedShotPoints = value;
      case "feat.movingLandingPoints" -> featMovingLandingPoints = value;
      case "feat.shownSeconds" -> featShownSeconds = value;
      case "glow.tight" -> glowTight = value;
      case "glow.wide" -> glowWide = value;
      case "glow.threshold" -> glowThreshold = value;
      case "light.engine" -> lightEngine = value;
      case "light.engineReach" -> lightEngineReach = value;
      case "light.explosion" -> lightExplosion = value;
      case "light.explosionReach" -> lightExplosionReach = value;
      case "light.star" -> lightStar = value;
      case "light.starReach" -> lightStarReach = value;
      case "light.haze" -> lightHaze = value;
      case "flash.calm" -> flashCalm = value;
      case "glow.tightSpread" -> glowTightSpread = value;
      case "glow.wideSpread" -> glowWideSpread = value;
      case "light.nozzle" -> lightNozzle = value;
      case "light.explosionYellow" -> lightExplosionYellow = value;
      case "flash.calmProtected" -> flashCalmProtected = value;
      case "particle.bounce" -> particleBounce = value;
      case "particle.wakeReach" -> particleWakeReach = value;
      case "particle.wakePush" -> particleWakePush = value;
      case "dust.most" -> dustMost = value;
      case "dust.gravity" -> dustGravity = value;
      case "dust.swirl" -> dustSwirl = value;
      case "dust.drag" -> dustDrag = value;
      case "dust.jetReach" -> dustJetReach = value;
      case "dust.jetPush" -> dustJetPush = value;
      case "dust.wavePush" -> dustWavePush = value;
      case "grid.spacing" -> gridSpacing = value;
      case "grid.bend" -> gridBend = value;
      case "grid.ripple" -> gridRipple = value;
      case "lens.strength" -> lensStrength = value;
      case "speedLines.seconds" -> speedLinesSeconds = value;
      case "speedLines.fullOver" -> speedLinesFullOver = value;
      case "slowdown.size" -> slowdownSize = value;
      case "slowdown.pace" -> slowdownPace = value;
      case "slowdown.seconds" -> slowdownSeconds = value;
      case "grid.strength" -> gridStrength = value;
      case "dust.strength" -> dustStrength = value;
      case "dust.size" -> dustSize = value;
      case "dust.streak" -> dustStreak = value;
      case "dust.longestStreak" -> dustLongestStreak = value;
      case "speedLines.count" -> speedLinesCount = value;
      case "speedLines.strength" -> speedLinesStrength = value;
      case "speedLines.length" -> speedLinesLength = value;
      case "backdrop.strength" -> backdropStrength = value;
      case "dry.noticeSeconds" -> dryNoticeSeconds = value;
      case "camera.sharedMargin" -> cameraSharedMargin = value;
      case "camera.zoomKeySeconds" -> cameraZoomKeySeconds = value;
      case "camera.classicFactor" -> cameraClassicFactor = value;
      case "shake.fadeViews" -> shakeFadeViews = value;
      case "camera.ownMargin" -> cameraOwnMargin = value;
      case "camera.wallViewPerFree" -> cameraWallViewPerFree = value;
      default -> {
        return false;
      }
    }
    return true;
  }

  /**
   * The player's own zoom, on top of what the camera chooses by itself: 1 leaves the camera's
   * choice as it is, 2 shows half as much twice as large.
   *
   * @return the zoom
   */
  public double cameraZoom() {
    return cameraZoom;
  }

  /**
   * How much of the world is shown at the closest: the distance from the middle of the screen to
   * its top edge.
   *
   * @return world units
   */
  public double cameraBaseView() {
    return cameraBaseView;
  }

  /**
   * The same distance in open space, far from walls and bodies.
   *
   * @return world units
   */
  public double cameraOpenView() {
    return cameraOpenView;
  }

  /**
   * How much room the shared camera leaves round the ships: the ships' spread is multiplied by it
   * (FX_R08.12, docs/adr/0137).
   *
   * @return a factor; 1 frames the ships edge to edge
   */
  public double cameraSharedMargin() {
    return cameraSharedMargin;
  }

  /**
   * How fast the zoom keys zoom, in the game and in the lab: a doubling or halving in this many
   * seconds (FX_R08.11, docs/adr/0137).
   *
   * @return seconds
   */
  public double cameraZoomKeySeconds() {
    return cameraZoomKeySeconds;
  }

  /**
   * The fixed view of the rules without the automatic zoom, Classic's, as a multiple of {@link
   * #cameraOpenView()} (docs/adr/0137).
   *
   * @return a factor
   */
  public double cameraClassicFactor() {
    return cameraClassicFactor;
  }

  /**
   * Over how many half widths beyond a camera's view an explosion's shake of it fades to nothing:
   * full within the view (FX_R08.15, docs/adr/0137).
   *
   * @return half widths of the view
   */
  public double shakeFadeViews() {
    return shakeFadeViews;
  }

  /**
   * How much room a player's own automatic zoom leaves round what it must show: the view it asks
   * for is multiplied by it (FX_R08.02, docs/adr/0137).
   *
   * @return a factor
   */
  public double cameraOwnMargin() {
    return cameraOwnMargin;
  }

  /**
   * How much the automatic zoom's view grows for every unit of free space to the nearest wall,
   * between {@link #cameraBaseView()} and {@link #cameraOpenView()} (FX_R08.05, docs/adr/0137).
   *
   * @return e of view per e of free space
   */
  public double cameraWallViewPerFree() {
    return cameraWallViewPerFree;
  }

  /**
   * The same distance at the most zoomed out the camera goes by itself.
   *
   * @return world units
   */
  public double cameraMaxView() {
    return cameraMaxView;
  }

  /**
   * How many seconds of travel at the present speed fit between the ship and the edge of the
   * screen.
   *
   * @return seconds
   */
  public double cameraSpeedSeconds() {
    return cameraSpeedSeconds;
  }

  /**
   * The pull from a body above which the camera makes room for the whole body.
   *
   * @return e/s²
   */
  public double cameraGravityThreshold() {
    return cameraGravityThreshold;
  }

  /**
   * How long a zoom out takes.
   *
   * @return seconds
   */
  public double cameraZoomOutTime() {
    return cameraZoomOutTime;
  }

  /**
   * How long a zoom in takes.
   *
   * @return seconds
   */
  public double cameraZoomInTime() {
    return cameraZoomInTime;
  }

  /**
   * How near a ship must come to a large enemy ship, from the nearest of its parts, for the camera
   * to show the whole of it (FX_R08.04): its fighting distance.
   *
   * @return e
   */
  public double cameraFightDistance() {
    return cameraFightDistance;
  }

  /**
   * Below what share of the largest view the shared view must come for the panes of a split screen
   * to join (FX_R08.17, docs/adr/0106); they split again only beyond the largest view, so that the
   * picture does not jump back and forth at one threshold.
   *
   * @return a share above 0 and below 1
   */
  public double cameraJoinShare() {
    return cameraJoinShare;
  }

  /**
   * How often a racing ship's place is kept for the ghost of its lap (FX_R09.06, docs/adr/0106).
   *
   * @return seconds of the race between two kept moments
   */
  public double ghostSampleSeconds() {
    return ghostSampleSeconds;
  }

  /**
   * How strongly the ghost of the best lap is drawn: faint, so that it is not taken for a ship.
   *
   * @return a share of the player's colour, above 0 and at most 0.5
   */
  public double ghostStrength() {
    return ghostStrength;
  }

  /**
   * How far ahead the predicted path is drawn.
   *
   * @return seconds
   */
  public double assistPathSeconds() {
    return assistPathSeconds;
  }

  /**
   * How far in front of the ship the sandbox puts objects and explosions.
   *
   * @return world units
   */
  public double sandboxDistance() {
    return sandboxDistance;
  }

  /**
   * The radius of an object put out in the sandbox.
   *
   * @return world units
   */
  public double sandboxObjectRadius() {
    return sandboxObjectRadius;
  }

  /**
   * The mass of an object put out in the sandbox.
   *
   * @return mass units
   */
  public double sandboxObjectMass() {
    return sandboxObjectMass;
  }

  /**
   * The change of speed a sandbox explosion gives at its centre.
   *
   * @return e/s
   */
  public double blastPush() {
    return blastPush;
  }

  /**
   * How far a sandbox explosion reaches.
   *
   * @return world units
   */
  public double blastRadius() {
    return blastRadius;
  }

  /**
   * Exhaust particles per second at full throttle.
   *
   * @return particles per second
   */
  public double exhaustRate() {
    return exhaustRate;
  }

  /**
   * Speed of the exhaust out of the nozzle, relative to the ship.
   *
   * @return e/s
   */
  public double exhaustSpeed() {
    return exhaustSpeed;
  }

  /**
   * Half the opening angle of the exhaust.
   *
   * @return degrees
   */
  public double exhaustSpread() {
    return exhaustSpread;
  }

  /**
   * How long an exhaust particle lives.
   *
   * @return seconds
   */
  public double exhaustLife() {
    return exhaustLife;
  }

  /**
   * How strongly gravity pulls on exhaust, relative to other objects.
   *
   * @return the factor
   */
  public double exhaustGravityFactor() {
    return exhaustGravityFactor;
  }

  /**
   * The push at the centre of an explosion that is drawn and heard with the sizes below; a wave
   * four times as strong is twice as large (FX_R14.13).
   *
   * @return mass units times e/s
   */
  public double explosionReferenceImpulse() {
    return explosionReferenceImpulse;
  }

  /**
   * Sparks thrown out by an explosion of the reference size.
   *
   * @return sparks
   */
  public double explosionSparks() {
    return explosionSparks;
  }

  /**
   * Speed of the fastest spark of an explosion of the reference size.
   *
   * @return e/s
   */
  public double explosionSparkSpeed() {
    return explosionSparkSpeed;
  }

  /**
   * How long the longest-lived spark of an explosion lives.
   *
   * @return seconds
   */
  public double explosionSparkLife() {
    return explosionSparkLife;
  }

  /**
   * Puffs of smoke left by an explosion of the reference size.
   *
   * @return puffs
   */
  public double explosionSmoke() {
    return explosionSmoke;
  }

  /**
   * Speed of the fastest puff of smoke of an explosion of the reference size.
   *
   * @return e/s
   */
  public double explosionSmokeSpeed() {
    return explosionSmokeSpeed;
  }

  /**
   * How long the longest-lived puff of smoke lives.
   *
   * @return seconds
   */
  public double explosionSmokeLife() {
    return explosionSmokeLife;
  }

  /**
   * The radius of the flash of an explosion of the reference size.
   *
   * @return world units
   */
  public double explosionFlashRadius() {
    return explosionFlashRadius;
  }

  /**
   * How long the flash of an explosion takes to fade.
   *
   * @return seconds
   */
  public double explosionFlashLife() {
    return explosionFlashLife;
  }

  /**
   * How far an explosion of the reference size in the middle of the picture throws the camera, as a
   * share of the distance from the middle of the pane to its top (FX_R08.15).
   *
   * @return the share
   */
  public double shakeAmplitude() {
    return shakeAmplitude;
  }

  /**
   * The time in which the shake falls to about a third (FX_R08.15).
   *
   * @return seconds
   */
  public double shakeSeconds() {
    return shakeSeconds;
  }

  /**
   * Sparks thrown out by a ship's contact with a wall, a body or a loose object, per e/s of impact
   * speed (FX_R14.14).
   *
   * @return sparks per e/s
   */
  public double contactSparksPerSpeed() {
    return contactSparksPerSpeed;
  }

  /**
   * How long the mark of a hit on the shield takes to fade (FX_R14.14).
   *
   * @return seconds
   */
  public double shieldMarkLife() {
    return shieldMarkLife;
  }

  /**
   * How long the display tells that a wave of the mode Waves has come in (FX_R09.01.04).
   *
   * @return seconds
   */
  public double wavesBannerSeconds() {
    return wavesBannerSeconds;
  }

  /**
   * How fast a mission's message board types its texts out (FX_R10.07).
   *
   * @return characters per second
   */
  public double boardCharactersPerSecond() {
    return boardCharactersPerSecond;
  }

  /**
   * The points a sling is worth (FX_R13.05).
   *
   * @return points
   */
  public double featSlingPoints() {
    return featSlingPoints;
  }

  /**
   * The points a near pass is worth (FX_R13.05).
   *
   * @return points
   */
  public double featNearPassPoints() {
    return featNearPassPoints;
  }

  /**
   * The points a whole lap round a body is worth (FX_R13.05).
   *
   * @return points
   */
  public double featLapPoints() {
    return featLapPoints;
  }

  /**
   * The points a hit with a curved shot is worth (FX_R13.05).
   *
   * @return points
   */
  public double featCurvedShotPoints() {
    return featCurvedShotPoints;
  }

  /**
   * The points a landing on a moving body is worth (FX_R13.05).
   *
   * @return points
   */
  public double featMovingLandingPoints() {
    return featMovingLandingPoints;
  }

  /**
   * How long the display shows a stunt just flown (FX_R13.05).
   *
   * @return seconds
   */
  public double featShownSeconds() {
    return featShownSeconds;
  }

  /**
   * How much of the tight halo the lines glow with (FX_R14.12).
   *
   * @return a share of the picture
   */
  public double glowTight() {
    return glowTight;
  }

  /**
   * How much of the wide, soft halo the lines glow with (FX_R14.12).
   *
   * @return a share of the picture
   */
  public double glowWide() {
    return glowWide;
  }

  /**
   * How bright a part of the picture must be before it glows, so that the ground keeps its colour
   * (FX_R14.12).
   *
   * @return 0 to 1
   */
  public double glowThreshold() {
    return glowThreshold;
  }

  /**
   * How much an engine at full thrust brightens what lies at its nozzle (FX_R14.12).
   *
   * @return 1 doubles it
   */
  public double lightEngine() {
    return lightEngine;
  }

  /**
   * How far an engine's light reaches (FX_R14.12).
   *
   * @return world units
   */
  public double lightEngineReach() {
    return lightEngineReach;
  }

  /**
   * How much an explosion's light brightens what lies at its middle, at its first brightness
   * (FX_R14.12).
   *
   * @return 1 doubles it
   */
  public double lightExplosion() {
    return lightExplosion;
  }

  /**
   * How far an explosion's light reaches, in radii of its flash (FX_R14.12).
   *
   * @return flash radii
   */
  public double lightExplosionReach() {
    return lightExplosionReach;
  }

  /**
   * How much a sun brightens what lies at its rim (FX_R14.12).
   *
   * @return 1 doubles it
   */
  public double lightStar() {
    return lightStar;
  }

  /**
   * How far a sun's light reaches, in radii of the sun (FX_R14.12).
   *
   * @return radii of the sun
   */
  public double lightStarReach() {
    return lightStarReach;
  }

  /**
   * How much of a light shows on the empty ground round it, as a haze (FX_R14.12).
   *
   * @return a share of the light
   */
  public double lightHaze() {
    return lightHaze;
  }

  /**
   * How much of a flash's brightness, and of its light, is kept with fewer flashes (FX_R16.10).
   *
   * @return a share
   */
  public double flashCalm() {
    return flashCalm;
  }

  /**
   * How far apart the samples of the tight step's blur lie, in pixels of its half-size copy
   * (FX_R14.12): the wider, the wider and softer the tight halo.
   *
   * @return pixels of the copy
   */
  public double glowTightSpread() {
    return glowTightSpread;
  }

  /**
   * How far apart the samples of the wide step's blur lie, in pixels of its quarter-size copy
   * (FX_R14.12).
   *
   * @return pixels of the copy
   */
  public double glowWideSpread() {
    return glowWideSpread;
  }

  /**
   * Where an engine's light sits: this many ship radii behind the ship's middle (FX_R14.12).
   *
   * @return ship radii
   */
  public double lightNozzle() {
    return lightNozzle;
  }

  /**
   * For how much of its flash's life an explosion's light is yellow before it turns red
   * (FX_R14.12).
   *
   * @return a share, 0 to 1
   */
  public double lightExplosionYellow() {
    return lightExplosionYellow;
  }

  /**
   * How strongly a protected ship is drawn, steadily instead of blinking, with fewer flashes
   * (FX_R16.10).
   *
   * @return a share of its strength, 0 to 1
   */
  public double flashCalmProtected() {
    return flashCalmProtected;
  }

  /**
   * How much of the ground the backdrop under text over the world lays over it (FX_R16.20,
   * docs/adr/0103, addendum).
   *
   * @return a share of the ground's strength, 0 to 1
   */
  public double backdropStrength() {
    return backdropStrength;
  }

  /**
   * How long the display of a ship of a team match tells that it was brought back to its start for
   * running dry (docs/adr/0090, addendum 2026-12-11; the customer's answer 12 in docs/adr/0107).
   *
   * @return seconds
   */
  public double dryNoticeSeconds() {
    return dryNoticeSeconds;
  }

  /**
   * The share of its speed across a wall that a particle or a grain of dust keeps as it bounces off
   * it (FX_R05.07).
   *
   * @return the value of {@code particle.bounce}
   */
  public double particleBounce() {
    return particleBounce;
  }

  /**
   * How far a passing body pushes the particles and the dust aside, in its radii (FX_R05.07).
   *
   * @return the value of {@code particle.wakeReach}
   */
  public double particleWakeReach() {
    return particleWakeReach;
  }

  /**
   * How hard a passing body pushes the particles and the dust aside, per second (FX_R05.07).
   *
   * @return the value of {@code particle.wakePush}
   */
  public double particleWakePush() {
    return particleWakePush;
  }

  /**
   * The most grains of star dust there may be in a level, whatever its size and density
   * (FX_R14.08).
   *
   * @return the value of {@code dust.most}
   */
  public double dustMost() {
    return dustMost;
  }

  /**
   * How much of the pull of the bodies acts on the star dust (FX_R14.08).
   *
   * @return the value of {@code dust.gravity}
   */
  public double dustGravity() {
    return dustGravity;
  }

  /**
   * How strongly the star dust is driven round the bodies, across their pull, as a share of the
   * pull (FX_R14.08).
   *
   * @return the value of {@code dust.swirl}
   */
  public double dustSwirl() {
    return dustSwirl;
  }

  /**
   * The share of its speed a grain of star dust loses each second, so that it comes to rest
   * (FX_R14.08).
   *
   * @return the value of {@code dust.drag}
   */
  public double dustDrag() {
    return dustDrag;
  }

  /**
   * How far behind its nozzle an engine at full thrust pushes the star dust, in e (FX_R14.08).
   *
   * @return the value of {@code dust.jetReach}
   */
  public double dustJetReach() {
    return dustJetReach;
  }

  /**
   * How hard an engine at full thrust pushes the star dust at its nozzle, in e/s² (FX_R14.08).
   *
   * @return the value of {@code dust.jetPush}
   */
  public double dustJetPush() {
    return dustJetPush;
  }

  /**
   * The speed a pressure wave's front gives the star dust as it passes, at the wave's start, in e/s
   * (FX_R14.08).
   *
   * @return the value of {@code dust.wavePush}
   */
  public double dustWavePush() {
    return dustWavePush;
  }

  /**
   * The side of a square of the background grid on the screen, at least, in pixels at the reference
   * height; 0 draws no grid (FX_R14.10).
   *
   * @return the value of {@code grid.spacing}
   */
  public double gridSpacing() {
    return gridSpacing;
  }

  /**
   * How far the background grid is moved toward the bodies, per e/s² of pull, in e (s²)
   * (FX_R14.10).
   *
   * @return the value of {@code grid.bend}
   */
  public double gridBend() {
    return gridBend;
  }

  /**
   * How far the front of a pressure wave ripples the background grid outward at the wave's start,
   * in e (FX_R14.10).
   *
   * @return the value of {@code grid.ripple}
   */
  public double gridRipple() {
    return gridRipple;
  }

  /**
   * How strongly a body bends the stars' light: its lens as a share of its radius at a surface pull
   * of 100 e/s² (FX_R14.11).
   *
   * @return the value of {@code lens.strength}
   */
  public double lensStrength() {
    return lensStrength;
  }

  /**
   * How long a successful sling's speed lines are shown, fading, in seconds (FX_R14.15).
   *
   * @return the value of {@code speedLines.seconds}
   */
  public double speedLinesSeconds() {
    return speedLinesSeconds;
  }

  /**
   * How far over the soft limit of speed a ship flies before its speed lines are at full, in e/s
   * (FX_R14.15).
   *
   * @return the value of {@code speedLines.fullOver}
   */
  public double speedLinesFullOver() {
    return speedLinesFullOver;
  }

  /**
   * How large an explosion slows a one-player match down, 1 being the reference push (FX_R14.18).
   *
   * @return the value of {@code slowdown.size}
   */
  public double slowdownSize() {
    return slowdownSize;
  }

  /**
   * The share of its speed a one-player match runs at just after a huge explosion (FX_R14.18).
   *
   * @return the value of {@code slowdown.pace}
   */
  public double slowdownPace() {
    return slowdownPace;
  }

  /**
   * How long, in real time, a one-player match takes to come back to full speed after a huge
   * explosion (FX_R14.18).
   *
   * @return the value of {@code slowdown.seconds}
   */
  public double slowdownSeconds() {
    return slowdownSeconds;
  }

  /**
   * How strongly the background grid is drawn, 0 to 1 (FX_R14.10).
   *
   * @return the value of {@code grid.strength}
   */
  public double gridStrength() {
    return gridStrength;
  }

  /**
   * How strongly a grain of star dust is drawn, fully seen, 0 to 1 (FX_R14.08).
   *
   * @return the value of {@code dust.strength}
   */
  public double dustStrength() {
    return dustStrength;
  }

  /**
   * How many pixels across a grain of star dust is drawn, at the reference height (FX_R14.08).
   *
   * @return the value of {@code dust.size}
   */
  public double dustSize() {
    return dustSize;
  }

  /**
   * A moving grain of star dust is drawn as a streak as long as it moves in this many seconds
   * (FX_R14.08).
   *
   * @return the value of {@code dust.streak}
   */
  public double dustStreak() {
    return dustStreak;
  }

  /**
   * The longest streak of a grain of star dust, in pixels at the reference height (FX_R14.08).
   *
   * @return the value of {@code dust.longestStreak}
   */
  public double dustLongestStreak() {
    return dustLongestStreak;
  }

  /**
   * The most speed lines round a ship at once, up to 32, taken to the nearest whole number
   * (FX_R14.15).
   *
   * @return the value of {@code speedLines.count}
   */
  public double speedLinesCount() {
    return speedLinesCount;
  }

  /**
   * How strongly a speed line is drawn at full, 0 to 1 (FX_R14.15).
   *
   * @return the value of {@code speedLines.strength}
   */
  public double speedLinesStrength() {
    return speedLinesStrength;
  }

  /**
   * How long a speed line is at full, in pixels at the reference height; half as long at least
   * (FX_R14.15).
   *
   * @return the value of {@code speedLines.length}
   */
  public double speedLinesLength() {
    return speedLinesLength;
  }
}
