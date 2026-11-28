package net.force2dev.fysix2.format;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

class FormatVersionTest {

  @Test
  @Krav("FX_R11.14")
  void currentAndOlderVersionsAreReadable() {
    for (int v = 1; v <= FormatVersion.CURRENT; v++) {
      assertTrue(FormatVersion.isReadable(v), "version " + v);
    }
  }

  @Test
  @Krav("FX_R11.14")
  void newerAndInvalidVersionsAreRejected() {
    assertFalse(FormatVersion.isReadable(FormatVersion.CURRENT + 1));
    assertFalse(FormatVersion.isReadable(0));
    assertFalse(FormatVersion.isReadable(-1));
  }
}
