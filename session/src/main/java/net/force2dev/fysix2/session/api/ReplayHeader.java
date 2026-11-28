package net.force2dev.fysix2.session.api;

/**
 * What a recorded match was played with. A recording is only valid against exactly the same
 * program, level and data (FX_R18.23).
 *
 * @param build identifies the program version
 * @param levelChecksum checksum of the level file
 * @param dataChecksum checksum of the tuning data
 * @param players the number of player slots
 */
public record ReplayHeader(String build, String levelChecksum, String dataChecksum, int players) {}
