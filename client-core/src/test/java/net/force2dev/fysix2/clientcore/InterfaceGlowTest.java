package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.force2dev.fysix2.clientcore.api.Glow;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The interface's layer glows by the world's rule (FX_R16.16, docs/adr/0103, addendum; `0100`,
 * addendum): a halo is added to the layer's own colour in proportion to the room it has below full
 * strength, so that a colour at full strength keeps its own, and where the layer is clear the halo
 * is all that is laid over the picture.
 */
class InterfaceGlowTest {

  private static final float[] HALO = {0.6f, 0.6f, 0.6f};

  @Test
  @Krav("FX_R16.16")
  void yellowTextKeepsItsYellowThroughItsOwnHalo() {
    float[] yellow = {Palette.YELLOW.red(), Palette.YELLOW.green(), Palette.YELLOW.blue(), 1f};
    float[] laid = Glow.layer(yellow, HALO);
    assertArrayEquals(Glow.add(new float[] {yellow[0], yellow[1], yellow[2]}, HALO), rgb(laid));
    assertEquals(1f, laid[3], "the text's cover");
    assertEquals(yellow[2], laid[2], 1e-6f, "the blue of yellow does not rise towards white");
  }

  @Test
  @Krav("FX_R16.16")
  void whereTheLayerIsClearOnlyTheHaloIsLaidAndItCoversNothing() {
    float[] laid = Glow.layer(new float[] {0f, 0f, 0f, 0f}, HALO);
    assertArrayEquals(HALO, rgb(laid), 1e-6f);
    assertEquals(0f, laid[3]);
  }

  @Test
  @Krav("FX_R16.16")
  void aFaintLineGetsMoreOfTheHaloThanABrightOne() {
    float[] faint = Glow.layer(new float[] {0.2f, 0.2f, 0.2f, 0.5f}, HALO);
    float[] bright = Glow.layer(new float[] {0.9f, 0.9f, 0.9f, 1f}, HALO);
    assertTrue(faint[0] - 0.2f > bright[0] - 0.9f, faint[0] + " against " + bright[0]);
  }

  private static float[] rgb(float[] rgba) {
    return new float[] {rgba[0], rgba[1], rgba[2]};
  }
}
