package net.force2dev.fysix2.lab;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;

/** The level that ships with the flight lab: is it playable, and what does it ask of the pilot? */
final class ShippedLevelScene implements Scene {

  @Override
  public SceneResult run(TuningSet tuning, Path assets) {
    LevelDef level = DeterminismScene.shippedLevel(assets);
    List<String> problems = Simulations.check(level, tuning, 1);
    double thrust = tuning.value("ship.thrustAccel");
    List<Measurement> measurements = new ArrayList<>();
    measurements.add(
        new Measurement(
            "Hinder för att spela banan",
            problems.size(),
            "st",
            problems.isEmpty()
                ? "0 (FX_R07.09)"
                : "0 (FX_R07.09); fann: " + String.join("; ", problems),
            Measurement.Kind.REQUIREMENT,
            problems.isEmpty()));
    for (BodyDef body : level.bodies()) {
      measurements.add(
          Measurement.info(
              "Kroppen " + body.id() + ": ytgravitation mot motorns kraft",
              body.surfaceGravity() / thrust,
              "",
              "under 1 går att lyfta från"));
      if (body.orbit() != null) {
        measurements.add(
            Measurement.info(
                "Kroppen " + body.id() + ": banfart",
                2 * Math.PI * body.orbit().radius() / Math.abs(body.orbit().periodSeconds()),
                "e/s",
                "kap. 21: 120 för slungmånen"));
      }
    }
    Simulation sim = Simulations.create(level, tuning, 1);
    SpawnDef spawn = level.spawns().get(0);
    measurements.add(
        Measurement.info(
            "Dragning vid startpunkten",
            sim.view().gravityAt(spawn.x(), spawn.y()).length(),
            "e/s²",
            "motorn ger " + Measurement.number(thrust)));
    int[] collisions = {0};
    for (int tick = 0; tick < 60 * 120; tick++) {
      sim.step(
          new TickInput(tick, List.of(PlayerInput.NONE), List.of()),
          event -> collisions[0] += event instanceof SimEvent.Collided ? 1 : 0);
    }
    ShipState ship = sim.view().ship(0);
    measurements.add(
        Measurement.info(
            "Skeppet orört i en minut: förflyttning från startpunkten",
            Math.hypot(ship.x() - spawn.x(), ship.y() - spawn.y()),
            "e"));
    measurements.add(Measurement.info("Skeppet orört i en minut: krockar", collisions[0], "st"));
    return new SceneResult(
        "banan",
        "Den medföljande banan",
        "Banan \""
            + level.name()
            + "\" kontrolleras mot spelbarhetsreglerna, och skeppet lämnas orört"
            + " i en minut för att visa vad som händer med en spelare som inte gör något.",
        measurements,
        List.of());
  }
}
