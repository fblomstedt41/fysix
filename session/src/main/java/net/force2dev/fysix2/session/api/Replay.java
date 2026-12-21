package net.force2dev.fysix2.session.api;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.TickInput;

/**
 * A recorded match: the header, the input of every step, and the state checksum at the end.
 *
 * <p>Stored as text, one step per line, with every number written so that it reads back to exactly
 * the same value. Played back against the same program, level and data, it reproduces the match
 * exactly (FX_R18.09).
 *
 * @param header what the match was played with
 * @param steps the input of every step, in order from tick 0
 * @param endHash the simulation's state checksum after the last step
 */
public record Replay(ReplayHeader header, List<TickInput> steps, long endHash) {

  private static final String MAGIC = "fysix2-replay 2";

  /** The first version, from before a recording said how its match was set up; still read. */
  private static final String MAGIC_1 = "fysix2-replay 1";

  /**
   * Copies the step list and checks that the recording can be written and read back: steps numbered
   * from 0 without gaps, and no name that would break the text form.
   *
   * @throws IllegalArgumentException when it cannot
   */
  public Replay {
    steps = List.copyOf(steps);
    for (int i = 0; i < steps.size(); i++) {
      TickInput step = steps.get(i);
      if (step.tick() != i) {
        throw new IllegalArgumentException("step " + i + " is numbered " + step.tick());
      }
      if (step.players().size() != header.players()) {
        throw new IllegalArgumentException("step " + i + " has the wrong number of player slots");
      }
      for (Command command : step.commands()) {
        if (command instanceof Command.SetTuning set) {
          requireWord(set.name(), "tuning name");
        }
        if (command instanceof Command.SetOffEvent) {
          // Only the editor's test play sets an event off by hand, and a test play is not
          // recorded (docs/adr/0071); a mission played in the game is, and sends none.
          throw new IllegalArgumentException(
              "step " + i + ": an event set off by hand, in a test play, is not recorded");
        }
      }
    }
  }

  private static void requireWord(String value, String what) {
    if (value.isEmpty() || value.chars().anyMatch(c -> Character.isWhitespace(c) || c < 0x20)) {
      throw new IllegalArgumentException(
          what + " must be one word without spaces: '" + value + "'");
    }
  }

  /**
   * Checksum of a file's content, for the header.
   *
   * @param content the bytes of the file
   * @return the SHA-256 sum in hexadecimal
   */
  public static String checksum(byte[] content) {
    try {
      return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("SHA-256 is required of every Java platform", e);
    }
  }

  /**
   * Refuses a recording that was made with something else than what is at hand. The seed is not
   * compared: it belongs to the recording, and the simulation it is played back in is created with
   * it.
   *
   * @param current the program, level and data now in use
   * @throws ReplayException naming what differs
   */
  public void requireMatches(ReplayHeader current) {
    if (!header.build().equals(current.build())) {
      throw new ReplayException(
          "the recording was made with program version '"
              + header.build()
              + "', this is '"
              + current.build()
              + "'");
    }
    if (!header.levelChecksum().equals(current.levelChecksum())) {
      throw new ReplayException("the recording was made with another version of the level");
    }
    if (!header.dataChecksum().equals(current.dataChecksum())) {
      throw new ReplayException("the recording was made with other tuning data");
    }
    if (header.players() != current.players()) {
      throw new ReplayException("the recording has " + header.players() + " player slots");
    }
  }

  /**
   * Writes the recording as text.
   *
   * @return the text
   */
  public String write() {
    StringBuilder out = new StringBuilder();
    out.append(MAGIC).append('\n');
    out.append("build ").append(header.build()).append('\n');
    out.append("level ").append(header.levelChecksum()).append('\n');
    out.append("data ").append(header.dataChecksum()).append('\n');
    out.append("players ").append(header.players()).append('\n');
    out.append("seed ").append(header.seed()).append('\n');
    out.append("setup ").append(header.setup()).append('\n');
    for (TickInput step : steps) {
      out.append("t ").append(step.tick());
      for (PlayerInput input : step.players()) {
        out.append(" | ")
            .append(Float.toHexString(input.turn()))
            .append(' ')
            .append(Float.toHexString(input.thrust()))
            .append(' ')
            .append(input.buttons())
            .append(' ')
            .append(input.hasAim() ? Float.toHexString(input.aimAngle()) : "-");
      }
      out.append('\n');
      for (Command command : step.commands()) {
        switch (command) {
          case Command.SetTuning set ->
              out.append("c tuning ")
                  .append(set.name())
                  .append(' ')
                  .append(Double.toHexString(set.value()))
                  .append('\n');
          case Command.SpawnFreeBody spawn ->
              out.append("c spawn ")
                  .append(hex(spawn.x(), spawn.y(), spawn.velocityX(), spawn.velocityY()))
                  .append(' ')
                  .append(hex(spawn.radius(), spawn.mass()))
                  .append('\n');
          case Command.Explode blast ->
              out.append("c explode ")
                  .append(hex(blast.x(), blast.y(), blast.push(), blast.radius()))
                  .append('\n');
          case Command.SetOffEvent set ->
              throw new IllegalStateException("a recording holds no event set off by hand: " + set);
        }
      }
    }
    out.append("end ").append(Long.toHexString(endHash)).append('\n');
    return out.toString();
  }

  /**
   * Reads a recording from text.
   *
   * @param text the text written by {@link #write()}
   * @return the recording
   * @throws ReplayException when the text is not a complete recording
   */
  public static Replay read(String text) {
    List<String> lines = text.lines().toList();
    try {
      boolean first = !lines.isEmpty() && lines.get(0).equals(MAGIC_1);
      int body = first ? 6 : 7;
      if (lines.size() < body + 1 || !(first || lines.get(0).equals(MAGIC))) {
        throw new ReplayException("not a recording of this format");
      }
      ReplayHeader header =
          new ReplayHeader(
              field(lines.get(1), "build"),
              field(lines.get(2), "level"),
              field(lines.get(3), "data"),
              Integer.parseInt(field(lines.get(4), "players")),
              Long.parseLong(field(lines.get(5), "seed")),
              // Version 1 recordings are the flight lab's, which needs nothing more.
              first ? ReplayHeader.NO_SETUP : field(lines.get(6), "setup"));
      List<TickInput> steps = new ArrayList<>();
      List<Command> commands = new ArrayList<>();
      long tick = -1;
      List<PlayerInput> players = null;
      Long endHash = null;
      for (String line : lines.subList(body, lines.size())) {
        if (line.startsWith("t ")) {
          if (players != null) {
            steps.add(new TickInput(tick, players, commands));
            commands = new ArrayList<>();
          }
          String[] parts = line.substring(2).split(" \\| ", -1);
          tick = Long.parseLong(parts[0].strip());
          players = new ArrayList<>();
          for (int i = 1; i < parts.length; i++) {
            String[] f = parts[i].strip().split(" ", -1);
            players.add(
                new PlayerInput(
                    Float.parseFloat(f[0]),
                    Float.parseFloat(f[1]),
                    Integer.parseInt(f[2]),
                    f[3].equals("-") ? Float.NaN : Float.parseFloat(f[3])));
          }
          if (players.size() != header.players()) {
            throw new ReplayException("step " + tick + " has the wrong number of player slots");
          }
        } else if (line.startsWith("c tuning ")) {
          String[] f = line.substring(9).split(" ", -1);
          commands.add(new Command.SetTuning(f[0], Double.parseDouble(f[1])));
        } else if (line.startsWith("c spawn ")) {
          double[] v = numbers(line.substring(8), 6);
          commands.add(new Command.SpawnFreeBody(v[0], v[1], v[2], v[3], v[4], v[5]));
        } else if (line.startsWith("c explode ")) {
          double[] v = numbers(line.substring(10), 4);
          commands.add(new Command.Explode(v[0], v[1], v[2], v[3]));
        } else if (line.startsWith("end ")) {
          endHash = Long.parseUnsignedLong(line.substring(4).toLowerCase(Locale.ROOT), 16);
        } else if (!line.isBlank()) {
          throw new ReplayException("unexpected line: " + line);
        }
      }
      if (players != null) {
        steps.add(new TickInput(tick, players, commands));
      }
      if (endHash == null) {
        throw new ReplayException("the recording has no end; it was cut short");
      }
      return new Replay(header, steps, endHash);
    } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
      // Malformed numbers, values out of range, steps out of order: all are a damaged file.
      throw new ReplayException("the recording is damaged: " + e.getMessage());
    }
  }

  /** Numbers written so that every bit comes back. */
  private static String hex(double... values) {
    StringBuilder out = new StringBuilder();
    for (double value : values) {
      if (out.length() > 0) {
        out.append(' ');
      }
      out.append(Double.toHexString(value));
    }
    return out.toString();
  }

  private static double[] numbers(String text, int count) {
    String[] parts = text.split(" ", -1);
    if (parts.length != count) {
      throw new ReplayException("expected " + count + " numbers, found: " + text);
    }
    double[] values = new double[count];
    for (int i = 0; i < count; i++) {
      values[i] = Double.parseDouble(parts[i]);
    }
    return values;
  }

  private static String field(String line, String name) {
    if (!line.startsWith(name + " ")) {
      throw new ReplayException("expected '" + name + "', found: " + line);
    }
    return line.substring(name.length() + 1);
  }
}
