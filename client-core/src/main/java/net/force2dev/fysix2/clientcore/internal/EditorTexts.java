package net.force2dev.fysix2.clientcore.internal;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.force2dev.fysix2.editorcore.api.Unit;

/**
 * The keys of the texts the editor shows for the fields of the level format: a label and a help
 * line per field, and a word per choice (FX_R11.06, FX_R16.09). Every key is written out whole, so
 * that the source shows each key the editor can ask for. A field of the schema without a key here
 * has no label, which the editor's tests find.
 */
final class EditorTexts {

  /** The label of each field, by record and field, such as {@code "LevelDef.name"}. */
  static final Map<String, String> LABELS;

  /** The help line of each field. */
  static final Map<String, String> HELP;

  /** The word for each choice of a field, by field, an equals sign and the choice. */
  static final Map<String, String> CHOICES;

  /**
   * The heading of each entry of a list of records the panel shows, by the list, such as {@code
   * "Våg {0}"} for the level's waves: the entry's number fills it.
   */
  static final Map<String, String> ENTRIES =
      Collections.singletonMap("LevelDef.waves", "editor.wave");

  static {
    Map<String, String> labels = new LinkedHashMap<>();
    Map<String, String> help = new LinkedHashMap<>();
    field(labels, help, "LevelDef.name", "field.levelDef.name", "fieldHelp.levelDef.name");
    field(labels, help, "LevelDef.width", "field.levelDef.width", "fieldHelp.levelDef.width");
    field(labels, help, "LevelDef.height", "field.levelDef.height", "fieldHelp.levelDef.height");
    field(
        labels,
        help,
        "LevelDef.uniformGravity",
        "field.levelDef.uniformGravity",
        "fieldHelp.levelDef.uniformGravity");
    field(
        labels,
        help,
        "LevelDef.deadlyWalls",
        "field.levelDef.deadlyWalls",
        "fieldHelp.levelDef.deadlyWalls");
    field(
        labels,
        help,
        "LevelDef.description",
        "field.levelDef.description",
        "fieldHelp.levelDef.description");
    field(labels, help, "LevelDef.builder", "field.levelDef.builder", "fieldHelp.levelDef.builder");
    field(labels, help, "LevelDef.edge", "field.levelDef.edge", "fieldHelp.levelDef.edge");
    field(labels, help, "LevelDef.drag", "field.levelDef.drag", "fieldHelp.levelDef.drag");
    field(labels, help, "LevelDef.fuel", "field.levelDef.fuel", "fieldHelp.levelDef.fuel");
    field(labels, help, "LevelDef.modes", "field.levelDef.modes", "fieldHelp.levelDef.modes");
    field(
        labels,
        help,
        "LevelDef.gravityRole",
        "field.levelDef.gravityRole",
        "fieldHelp.levelDef.gravityRole");
    field(labels, help, "LevelDef.music", "field.levelDef.music", "fieldHelp.levelDef.music");
    field(labels, help, "LevelDef.dust", "field.levelDef.dust", "fieldHelp.levelDef.dust");
    field(labels, help, "LevelDef.minView", "field.levelDef.minView", "fieldHelp.levelDef.minView");
    field(labels, help, "LevelDef.waves", "field.levelDef.waves", "fieldHelp.levelDef.waves");
    field(labels, help, "LevelDef.maxView", "field.levelDef.maxView", "fieldHelp.levelDef.maxView");
    field(labels, help, "WallDef.id", "field.wallDef.id", "fieldHelp.wallDef.id");
    field(labels, help, "WallDef.points", "field.wallDef.points", "fieldHelp.wallDef.points");
    field(labels, help, "Material.bounce", "field.material.bounce", "fieldHelp.material.bounce");
    field(
        labels,
        help,
        "Material.friction",
        "field.material.friction",
        "fieldHelp.material.friction");
    field(labels, help, "Material.damage", "field.material.damage", "fieldHelp.material.damage");
    field(
        labels,
        help,
        "Material.toughness",
        "field.material.toughness",
        "fieldHelp.material.toughness");
    field(labels, help, "BodyDef.id", "field.bodyDef.id", "fieldHelp.bodyDef.id");
    field(labels, help, "BodyDef.x", "field.bodyDef.x", "fieldHelp.bodyDef.x");
    field(labels, help, "BodyDef.y", "field.bodyDef.y", "fieldHelp.bodyDef.y");
    field(labels, help, "BodyDef.radius", "field.bodyDef.radius", "fieldHelp.bodyDef.radius");
    field(
        labels,
        help,
        "BodyDef.surfaceGravity",
        "field.bodyDef.surfaceGravity",
        "fieldHelp.bodyDef.surfaceGravity");
    field(labels, help, "BodyDef.falloff", "field.bodyDef.falloff", "fieldHelp.bodyDef.falloff");
    field(labels, help, "BodyDef.range", "field.bodyDef.range", "fieldHelp.bodyDef.range");
    field(labels, help, "BodyDef.orbit", "field.bodyDef.orbit", "fieldHelp.bodyDef.orbit");
    field(
        labels,
        help,
        "BodyDef.slingBonus",
        "field.bodyDef.slingBonus",
        "fieldHelp.bodyDef.slingBonus");
    field(labels, help, "OrbitDef.around", "field.orbitDef.around", "fieldHelp.orbitDef.around");
    field(labels, help, "OrbitDef.centerX", "field.orbitDef.centerX", "fieldHelp.orbitDef.centerX");
    field(labels, help, "OrbitDef.centerY", "field.orbitDef.centerY", "fieldHelp.orbitDef.centerY");
    field(labels, help, "OrbitDef.radius", "field.orbitDef.radius", "fieldHelp.orbitDef.radius");
    field(
        labels,
        help,
        "OrbitDef.periodSeconds",
        "field.orbitDef.periodSeconds",
        "fieldHelp.orbitDef.periodSeconds");
    field(
        labels,
        help,
        "OrbitDef.phaseDegrees",
        "field.orbitDef.phaseDegrees",
        "fieldHelp.orbitDef.phaseDegrees");
    field(labels, help, "FreeBodyDef.id", "field.freeBodyDef.id", "fieldHelp.freeBodyDef.id");
    field(labels, help, "FreeBodyDef.x", "field.freeBodyDef.x", "fieldHelp.freeBodyDef.x");
    field(labels, help, "FreeBodyDef.y", "field.freeBodyDef.y", "fieldHelp.freeBodyDef.y");
    field(
        labels,
        help,
        "FreeBodyDef.velocityX",
        "field.freeBodyDef.velocityX",
        "fieldHelp.freeBodyDef.velocityX");
    field(
        labels,
        help,
        "FreeBodyDef.velocityY",
        "field.freeBodyDef.velocityY",
        "fieldHelp.freeBodyDef.velocityY");
    field(
        labels,
        help,
        "FreeBodyDef.radius",
        "field.freeBodyDef.radius",
        "fieldHelp.freeBodyDef.radius");
    field(labels, help, "FreeBodyDef.mass", "field.freeBodyDef.mass", "fieldHelp.freeBodyDef.mass");
    field(labels, help, "FreeBodyDef.hull", "field.freeBodyDef.hull", "fieldHelp.freeBodyDef.hull");
    field(
        labels,
        help,
        "FreeBodyDef.shape",
        "field.freeBodyDef.shape",
        "fieldHelp.freeBodyDef.shape");
    field(
        labels,
        help,
        "FreeBodyDef.anchored",
        "field.freeBodyDef.anchored",
        "fieldHelp.freeBodyDef.anchored");
    field(
        labels,
        help,
        "FreeBodyDef.resets",
        "field.freeBodyDef.resets",
        "fieldHelp.freeBodyDef.resets");
    field(labels, help, "SpawnDef.x", "field.spawnDef.x", "fieldHelp.spawnDef.x");
    field(labels, help, "SpawnDef.y", "field.spawnDef.y", "fieldHelp.spawnDef.y");
    field(
        labels,
        help,
        "SpawnDef.headingDegrees",
        "field.spawnDef.headingDegrees",
        "fieldHelp.spawnDef.headingDegrees");
    field(
        labels,
        help,
        "GravityPointDef.id",
        "field.gravityPointDef.id",
        "fieldHelp.gravityPointDef.id");
    field(
        labels,
        help,
        "GravityPointDef.x",
        "field.gravityPointDef.x",
        "fieldHelp.gravityPointDef.x");
    field(
        labels,
        help,
        "GravityPointDef.y",
        "field.gravityPointDef.y",
        "fieldHelp.gravityPointDef.y");
    field(
        labels,
        help,
        "GravityPointDef.coreRadius",
        "field.gravityPointDef.coreRadius",
        "fieldHelp.gravityPointDef.coreRadius");
    field(
        labels,
        help,
        "GravityPointDef.strength",
        "field.gravityPointDef.strength",
        "fieldHelp.gravityPointDef.strength");
    field(
        labels,
        help,
        "GravityPointDef.range",
        "field.gravityPointDef.range",
        "fieldHelp.gravityPointDef.range");
    field(labels, help, "PadDef.id", "field.padDef.id", "fieldHelp.padDef.id");
    field(labels, help, "PadDef.x", "field.padDef.x", "fieldHelp.padDef.x");
    field(labels, help, "PadDef.y", "field.padDef.y", "fieldHelp.padDef.y");
    field(labels, help, "PadDef.width", "field.padDef.width", "fieldHelp.padDef.width");
    field(labels, help, "PadDef.team", "field.padDef.team", "fieldHelp.padDef.team");
    field(labels, help, "PadDef.services", "field.padDef.services", "fieldHelp.padDef.services");
    field(labels, help, "ZoneDef.id", "field.zoneDef.id", "fieldHelp.zoneDef.id");
    field(labels, help, "ZoneDef.points", "field.zoneDef.points", "fieldHelp.zoneDef.points");
    field(labels, help, "ZoneDef.gravity", "field.zoneDef.gravity", "fieldHelp.zoneDef.gravity");
    field(labels, help, "ZoneDef.drag", "field.zoneDef.drag", "fieldHelp.zoneDef.drag");
    field(labels, help, "ZoneDef.current", "field.zoneDef.current", "fieldHelp.zoneDef.current");
    field(labels, help, "ZoneDef.damage", "field.zoneDef.damage", "fieldHelp.zoneDef.damage");
    field(labels, help, "ZoneDef.noFire", "field.zoneDef.noFire", "fieldHelp.zoneDef.noFire");
    field(labels, help, "GateDef.id", "field.gateDef.id", "fieldHelp.gateDef.id");
    field(labels, help, "GateDef.number", "field.gateDef.number", "fieldHelp.gateDef.number");
    field(labels, help, "GateDef.x", "field.gateDef.x", "fieldHelp.gateDef.x");
    field(labels, help, "GateDef.y", "field.gateDef.y", "fieldHelp.gateDef.y");
    field(
        labels,
        help,
        "GateDef.directionDegrees",
        "field.gateDef.directionDegrees",
        "fieldHelp.gateDef.directionDegrees");
    field(labels, help, "GateDef.width", "field.gateDef.width", "fieldHelp.gateDef.width");
    field(labels, help, "BodyDef.star", "field.bodyDef.star", "fieldHelp.bodyDef.star");
    field(labels, help, "StarDef.heat", "field.starDef.heat", "fieldHelp.starDef.heat");
    field(labels, help, "StarDef.reach", "field.starDef.reach", "fieldHelp.starDef.reach");
    field(
        labels,
        help,
        "BodyDef.atmosphere",
        "field.bodyDef.atmosphere",
        "fieldHelp.bodyDef.atmosphere");
    field(
        labels,
        help,
        "AtmosphereDef.height",
        "field.atmosphereDef.height",
        "fieldHelp.atmosphereDef.height");
    field(
        labels,
        help,
        "AtmosphereDef.drag",
        "field.atmosphereDef.drag",
        "fieldHelp.atmosphereDef.drag");
    field(labels, help, "TurretDef.id", "field.turretDef.id", "fieldHelp.turretDef.id");
    field(labels, help, "TurretDef.x", "field.turretDef.x", "fieldHelp.turretDef.x");
    field(labels, help, "TurretDef.y", "field.turretDef.y", "fieldHelp.turretDef.y");
    field(labels, help, "TurretDef.team", "field.turretDef.team", "fieldHelp.turretDef.team");
    field(labels, help, "TurretDef.weapon", "field.turretDef.weapon", "fieldHelp.turretDef.weapon");
    field(
        labels,
        help,
        "TurretDef.directionDegrees",
        "field.turretDef.directionDegrees",
        "fieldHelp.turretDef.directionDegrees");
    field(
        labels,
        help,
        "TurretDef.fieldOfViewDegrees",
        "field.turretDef.fieldOfViewDegrees",
        "fieldHelp.turretDef.fieldOfViewDegrees");
    field(
        labels,
        help,
        "TurretDef.turnRate",
        "field.turretDef.turnRate",
        "fieldHelp.turretDef.turnRate");
    field(labels, help, "TurretDef.hull", "field.turretDef.hull", "fieldHelp.turretDef.hull");
    field(labels, help, "PickupDef.id", "field.pickupDef.id", "fieldHelp.pickupDef.id");
    field(labels, help, "PickupDef.x", "field.pickupDef.x", "fieldHelp.pickupDef.x");
    field(labels, help, "PickupDef.y", "field.pickupDef.y", "fieldHelp.pickupDef.y");
    field(labels, help, "PickupDef.fuel", "field.pickupDef.fuel", "fieldHelp.pickupDef.fuel");
    field(labels, help, "PickupDef.energy", "field.pickupDef.energy", "fieldHelp.pickupDef.energy");
    field(labels, help, "PickupDef.weapon", "field.pickupDef.weapon", "fieldHelp.pickupDef.weapon");
    field(labels, help, "PickupDef.rounds", "field.pickupDef.rounds", "fieldHelp.pickupDef.rounds");
    field(labels, help, "PickupDef.mass", "field.pickupDef.mass", "fieldHelp.pickupDef.mass");
    field(labels, help, "PickupDef.size", "field.pickupDef.size", "fieldHelp.pickupDef.size");
    field(labels, help, "ContainerDef.id", "field.containerDef.id", "fieldHelp.containerDef.id");
    field(labels, help, "ContainerDef.x", "field.containerDef.x", "fieldHelp.containerDef.x");
    field(labels, help, "ContainerDef.y", "field.containerDef.y", "fieldHelp.containerDef.y");
    field(
        labels,
        help,
        "ContainerDef.radius",
        "field.containerDef.radius",
        "fieldHelp.containerDef.radius");
    field(
        labels,
        help,
        "ContainerDef.mass",
        "field.containerDef.mass",
        "fieldHelp.containerDef.mass");
    field(
        labels,
        help,
        "ContainerDef.hull",
        "field.containerDef.hull",
        "fieldHelp.containerDef.hull");
    field(
        labels,
        help,
        "ContainerDef.strength",
        "field.containerDef.strength",
        "fieldHelp.containerDef.strength");
    field(
        labels,
        help,
        "ContainerDef.anchored",
        "field.containerDef.anchored",
        "fieldHelp.containerDef.anchored");
    field(
        labels,
        help,
        "ContainerDef.resets",
        "field.containerDef.resets",
        "fieldHelp.containerDef.resets");
    field(labels, help, "MineDef.id", "field.mineDef.id", "fieldHelp.mineDef.id");
    field(labels, help, "MineDef.x", "field.mineDef.x", "fieldHelp.mineDef.x");
    field(labels, help, "MineDef.y", "field.mineDef.y", "fieldHelp.mineDef.y");
    field(labels, help, "MineDef.anchored", "field.mineDef.anchored", "fieldHelp.mineDef.anchored");
    field(labels, help, "MineDef.team", "field.mineDef.team", "fieldHelp.mineDef.team");
    field(labels, help, "MineDef.trigger", "field.mineDef.trigger", "fieldHelp.mineDef.trigger");
    field(labels, help, "MineDef.strength", "field.mineDef.strength", "fieldHelp.mineDef.strength");
    field(labels, help, "EnemyDef.id", "field.enemyDef.id", "fieldHelp.enemyDef.id");
    field(labels, help, "EnemyDef.ship", "field.enemyDef.ship", "fieldHelp.enemyDef.ship");
    field(labels, help, "EnemyDef.x", "field.enemyDef.x", "fieldHelp.enemyDef.x");
    field(labels, help, "EnemyDef.y", "field.enemyDef.y", "fieldHelp.enemyDef.y");
    field(
        labels,
        help,
        "EnemyDef.headingDegrees",
        "field.enemyDef.headingDegrees",
        "fieldHelp.enemyDef.headingDegrees");
    field(labels, help, "EnemyDef.team", "field.enemyDef.team", "fieldHelp.enemyDef.team");
    field(
        labels,
        help,
        "EnemyDef.behaviour",
        "field.enemyDef.behaviour",
        "fieldHelp.enemyDef.behaviour");
    field(labels, help, "EnemyDef.path", "field.enemyDef.path", "fieldHelp.enemyDef.path");
    field(labels, help, "EnemyDef.zone", "field.enemyDef.zone", "fieldHelp.enemyDef.zone");
    field(labels, help, "EnemyDef.escort", "field.enemyDef.escort", "fieldHelp.enemyDef.escort");
    field(labels, help, "EnemyDef.group", "field.enemyDef.group", "fieldHelp.enemyDef.group");
    field(labels, help, "PathDef.id", "field.pathDef.id", "fieldHelp.pathDef.id");
    field(labels, help, "PathDef.points", "field.pathDef.points", "fieldHelp.pathDef.points");
    field(labels, help, "PathDef.loop", "field.pathDef.loop", "fieldHelp.pathDef.loop");
    field(labels, help, "WormholeDef.id", "field.wormholeDef.id", "fieldHelp.wormholeDef.id");
    field(labels, help, "WormholeDef.x", "field.wormholeDef.x", "fieldHelp.wormholeDef.x");
    field(labels, help, "WormholeDef.y", "field.wormholeDef.y", "fieldHelp.wormholeDef.y");
    field(
        labels,
        help,
        "WormholeDef.radius",
        "field.wormholeDef.radius",
        "fieldHelp.wormholeDef.radius");
    field(labels, help, "WormholeDef.pair", "field.wormholeDef.pair", "fieldHelp.wormholeDef.pair");
    field(labels, help, "DecorDef.id", "field.decorDef.id", "fieldHelp.decorDef.id");
    field(labels, help, "DecorDef.layer", "field.decorDef.layer", "fieldHelp.decorDef.layer");
    field(
        labels,
        help,
        "DecorDef.parallax",
        "field.decorDef.parallax",
        "fieldHelp.decorDef.parallax");
    field(labels, help, "DecorDef.points", "field.decorDef.points", "fieldHelp.decorDef.points");
    field(labels, help, "DecorDef.closed", "field.decorDef.closed", "fieldHelp.decorDef.closed");
    field(labels, help, "DecorDef.colour", "field.decorDef.colour", "fieldHelp.decorDef.colour");
    field(
        labels,
        help,
        "DecorDef.strength",
        "field.decorDef.strength",
        "fieldHelp.decorDef.strength");
    field(labels, help, "WaveDef.groups", "field.waveDef.groups", "fieldHelp.waveDef.groups");
    field(labels, help, "WaveDef.pause", "field.waveDef.pause", "fieldHelp.waveDef.pause");
    field(labels, help, "DoorDef.id", "field.doorDef.id", "fieldHelp.doorDef.id");
    field(labels, help, "DoorDef.x", "field.doorDef.x", "fieldHelp.doorDef.x");
    field(labels, help, "DoorDef.y", "field.doorDef.y", "fieldHelp.doorDef.y");
    field(labels, help, "DoorDef.toX", "field.doorDef.toX", "fieldHelp.doorDef.toX");
    field(labels, help, "DoorDef.toY", "field.doorDef.toY", "fieldHelp.doorDef.toY");
    field(labels, help, "DoorDef.width", "field.doorDef.width", "fieldHelp.doorDef.width");
    field(labels, help, "DoorDef.open", "field.doorDef.open", "fieldHelp.doorDef.open");
    field(labels, help, "DoorDef.speed", "field.doorDef.speed", "fieldHelp.doorDef.speed");
    field(labels, help, "CargoDef.id", "field.cargoDef.id", "fieldHelp.cargoDef.id");
    field(labels, help, "CargoDef.x", "field.cargoDef.x", "fieldHelp.cargoDef.x");
    field(labels, help, "CargoDef.y", "field.cargoDef.y", "fieldHelp.cargoDef.y");
    field(labels, help, "CargoDef.radius", "field.cargoDef.radius", "fieldHelp.cargoDef.radius");
    field(labels, help, "CargoDef.mass", "field.cargoDef.mass", "fieldHelp.cargoDef.mass");
    field(
        labels,
        help,
        "CargoDef.fragility",
        "field.cargoDef.fragility",
        "fieldHelp.cargoDef.fragility");
    field(labels, help, "SpawnDef.team", "field.spawnDef.team", "fieldHelp.spawnDef.team");
    field(labels, help, "FlagDef.id", "field.flagDef.id", "fieldHelp.flagDef.id");
    field(labels, help, "FlagDef.x", "field.flagDef.x", "fieldHelp.flagDef.x");
    field(labels, help, "FlagDef.y", "field.flagDef.y", "fieldHelp.flagDef.y");
    field(labels, help, "FlagDef.radius", "field.flagDef.radius", "fieldHelp.flagDef.radius");
    field(labels, help, "FlagDef.mass", "field.flagDef.mass", "fieldHelp.flagDef.mass");
    field(labels, help, "FlagDef.team", "field.flagDef.team", "fieldHelp.flagDef.team");
    field(labels, help, "BallDef.id", "field.ballDef.id", "fieldHelp.ballDef.id");
    field(labels, help, "BallDef.x", "field.ballDef.x", "fieldHelp.ballDef.x");
    field(labels, help, "BallDef.y", "field.ballDef.y", "fieldHelp.ballDef.y");
    field(labels, help, "BallDef.radius", "field.ballDef.radius", "fieldHelp.ballDef.radius");
    field(labels, help, "BallDef.mass", "field.ballDef.mass", "fieldHelp.ballDef.mass");
    field(labels, help, "CrystalDef.id", "field.crystalDef.id", "fieldHelp.crystalDef.id");
    field(labels, help, "CrystalDef.x", "field.crystalDef.x", "fieldHelp.crystalDef.x");
    field(labels, help, "CrystalDef.y", "field.crystalDef.y", "fieldHelp.crystalDef.y");
    field(
        labels,
        help,
        "CrystalDef.radius",
        "field.crystalDef.radius",
        "fieldHelp.crystalDef.radius");
    field(labels, help, "CrystalDef.mass", "field.crystalDef.mass", "fieldHelp.crystalDef.mass");
    field(labels, help, "BaseDef.id", "field.baseDef.id", "fieldHelp.baseDef.id");
    field(labels, help, "BaseDef.x", "field.baseDef.x", "fieldHelp.baseDef.x");
    field(labels, help, "BaseDef.y", "field.baseDef.y", "fieldHelp.baseDef.y");
    field(labels, help, "BaseDef.radius", "field.baseDef.radius", "fieldHelp.baseDef.radius");
    field(labels, help, "BaseDef.team", "field.baseDef.team", "fieldHelp.baseDef.team");
    field(labels, help, "HoldZoneDef.id", "field.holdZoneDef.id", "fieldHelp.holdZoneDef.id");
    field(labels, help, "HoldZoneDef.x", "field.holdZoneDef.x", "fieldHelp.holdZoneDef.x");
    field(labels, help, "HoldZoneDef.y", "field.holdZoneDef.y", "fieldHelp.holdZoneDef.y");
    field(labels, help, "HoldZoneDef.body", "field.holdZoneDef.body", "fieldHelp.holdZoneDef.body");
    field(
        labels,
        help,
        "HoldZoneDef.inner",
        "field.holdZoneDef.inner",
        "fieldHelp.holdZoneDef.inner");
    field(
        labels,
        help,
        "HoldZoneDef.outer",
        "field.holdZoneDef.outer",
        "fieldHelp.holdZoneDef.outer");
    field(labels, help, "MotherShipDef.id", "field.motherShipDef.id", "fieldHelp.motherShipDef.id");
    field(
        labels,
        help,
        "MotherShipDef.ship",
        "field.motherShipDef.ship",
        "fieldHelp.motherShipDef.ship");
    field(labels, help, "MotherShipDef.x", "field.motherShipDef.x", "fieldHelp.motherShipDef.x");
    field(labels, help, "MotherShipDef.y", "field.motherShipDef.y", "fieldHelp.motherShipDef.y");
    field(
        labels,
        help,
        "MotherShipDef.headingDegrees",
        "field.motherShipDef.headingDegrees",
        "fieldHelp.motherShipDef.headingDegrees");
    field(
        labels,
        help,
        "MotherShipDef.team",
        "field.motherShipDef.team",
        "fieldHelp.motherShipDef.team");
    field(
        labels,
        help,
        "MotherShipDef.behaviour",
        "field.motherShipDef.behaviour",
        "fieldHelp.motherShipDef.behaviour");
    field(
        labels,
        help,
        "MotherShipDef.path",
        "field.motherShipDef.path",
        "fieldHelp.motherShipDef.path");
    LABELS = Collections.unmodifiableMap(labels);
    HELP = Collections.unmodifiableMap(help);

    Map<String, String> choices = new LinkedHashMap<>();
    choices.put("LevelDef.edge=wall", "choice.edge.wall");
    choices.put("LevelDef.edge=wrap", "choice.edge.wrap");
    choices.put("LevelDef.edge=soft", "choice.edge.soft");
    choices.put("LevelDef.fuel=unlimited", "choice.fuel.unlimited");
    choices.put("LevelDef.fuel=plenty", "choice.fuel.plenty");
    choices.put("LevelDef.fuel=scarce", "choice.fuel.scarce");
    choices.put("LevelDef.modes=duel", "choice.mode.duel");
    choices.put("LevelDef.modes=race", "choice.mode.race");
    choices.put("LevelDef.modes=waves", "choice.mode.waves");
    choices.put("LevelDef.modes=mission", "choice.mode.mission");
    choices.put("LevelDef.modes=battle", "choice.mode.battle");
    choices.put("LevelDef.modes=flag", "choice.mode.flag");
    choices.put("LevelDef.modes=collect", "choice.mode.collect");
    choices.put("LevelDef.modes=ball", "choice.mode.ball");
    choices.put("LevelDef.modes=hold", "choice.mode.hold");
    choices.put("LevelDef.gravityRole=sling", "choice.role.sling");
    choices.put("LevelDef.gravityRole=shelter", "choice.role.shelter");
    choices.put("LevelDef.gravityRole=obstacle", "choice.role.obstacle");
    choices.put("LevelDef.gravityRole=resource", "choice.role.resource");
    choices.put("LevelDef.gravityRole=none", "choice.role.none");
    choices.put("LevelDef.music=none", "choice.music.none");
    choices.put("LevelDef.music=drift", "choice.music.drift");
    choices.put("LevelDef.music=orbit", "choice.music.orbit");
    choices.put("LevelDef.music=pursuit", "choice.music.pursuit");
    choices.put("DecorDef.layer=back", "choice.decorLayer.back");
    choices.put("DecorDef.layer=front", "choice.decorLayer.front");
    choices.put("DecorDef.colour=white", "choice.decorColour.white");
    choices.put("DecorDef.colour=solid", "choice.decorColour.solid");
    choices.put("PadDef.services=fuel", "choice.service.fuel");
    choices.put("PadDef.services=repair", "choice.service.repair");
    choices.put("PadDef.services=equipment", "choice.service.equipment");
    choices.put("PadDef.services=checkpoint", "choice.service.checkpoint");
    choices.put("EnemyDef.behaviour=path", "choice.behaviour.path");
    choices.put("EnemyDef.behaviour=guard", "choice.behaviour.guard");
    choices.put("EnemyDef.behaviour=escort", "choice.behaviour.escort");
    choices.put("EnemyDef.behaviour=hunt", "choice.behaviour.hunt");
    choices.put("EnemyDef.behaviour=flee", "choice.behaviour.flee");
    choices.put("MotherShipDef.behaviour=guard", "choice.motherBehaviour.guard");
    choices.put("MotherShipDef.behaviour=path", "choice.behaviour.path");
    choices.put("MotherShipDef.behaviour=hunt", "choice.behaviour.hunt");
    CHOICES = Collections.unmodifiableMap(choices);
  }

  private EditorTexts() {}

  private static void field(
      Map<String, String> labels,
      Map<String, String> help,
      String field,
      String labelKey,
      String helpKey) {
    labels.put(field, labelKey);
    help.put(field, helpKey);
  }

  /**
   * How a unit is written after a value, in the language in force: a sign, or a word for the units
   * that are words.
   *
   * @param unit the unit
   * @param texts the language's words
   * @return the unit as written
   */
  static String unit(Unit unit, Texts texts) {
    return switch (unit) {
      case DEGREES -> texts.get("unit.degrees");
      case FACTOR -> texts.get("unit.factor");
      case MASS -> texts.get("unit.mass");
      case POINTS -> texts.get("unit.points");
      case POINTS_PER_SECOND -> texts.get("unit.pointsPerSecond");
      default -> unit.symbol();
    };
  }
}
