package net.force2dev.fysix2.session.api;

import java.nio.charset.StandardCharsets;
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

  private static final String MAGIC = "fysix2-replay 1";

  /** Copies the step list. */
  public Replay {
    steps = List.copyOf(steps);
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
   * Refuses a recording that was made with something else than what is at hand.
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
      if (lines.size() < 6 || !lines.get(0).equals(MAGIC)) {
        throw new ReplayException("not a recording of this format");
      }
      ReplayHeader header =
          new ReplayHeader(
              field(lines.get(1), "build"),
              field(lines.get(2), "level"),
              field(lines.get(3), "data"),
              Integer.parseInt(field(lines.get(4), "players")));
      List<TickInput> steps = new ArrayList<>();
      List<Command> commands = new ArrayList<>();
      long tick = -1;
      List<PlayerInput> players = null;
      Long endHash = null;
      for (String line : lines.subList(5, lines.size())) {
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
    } catch (NumberFormatException | IndexOutOfBoundsException e) {
      throw new ReplayException("the recording is damaged: " + e.getMessage());
    }
  }

  private static String field(String line, String name) {
    if (!line.startsWith(name + " ")) {
      throw new ReplayException("expected '" + name + "', found: " + line);
    }
    return line.substring(name.length() + 1);
  }

  /**
   * The bytes of the text form, for saving to a file.
   *
   * @return the recording as UTF-8
   */
  public byte[] toBytes() {
    return write().getBytes(StandardCharsets.UTF_8);
  }
}
