package net.force2dev.fysix2.client.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.client.gdx.render.FrameContext;
import net.force2dev.fysix2.client.gdx.render.Ring;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

class FrameContextTest {

  private static Ring ring() {
    return new Ring(10f, 10f, 5f, 2f, 1f);
  }

  @Test
  @Krav("FX_R14.04")
  void acceptsUpToEightShockwaveFronts() {
    List<Ring> rings = new ArrayList<>();
    for (int i = 0; i < 8; i++) {
      rings.add(ring());
    }
    assertEquals(8, new FrameContext(640, 360, rings).rings().size());
    rings.add(ring());
    assertThrows(IllegalArgumentException.class, () -> new FrameContext(640, 360, rings));
  }

  @Test
  void copiesTheRingListAndRejectsBadSizes() {
    List<Ring> rings = new ArrayList<>(List.of(ring()));
    FrameContext context = new FrameContext(640, 360, rings);
    rings.clear();
    assertEquals(1, context.rings().size());
    assertThrows(IllegalArgumentException.class, () -> new FrameContext(0, 360, List.of()));
    assertThrows(IllegalArgumentException.class, () -> new FrameContext(640, -1, List.of()));
  }

  @Test
  void rejectsRingsTheShaderCannotDraw() {
    assertThrows(IllegalArgumentException.class, () -> new Ring(0f, 0f, 5f, 0f, 1f));
    assertThrows(IllegalArgumentException.class, () -> new Ring(0f, 0f, -1f, 2f, 1f));
    assertThrows(IllegalArgumentException.class, () -> new Ring(0f, 0f, 5f, Float.NaN, 1f));
  }
}
