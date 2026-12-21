package net.force2dev.fysix2.testkit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PropsTest {

  @Test
  void runsEveryCaseWithAReproducibleRandomSource() {
    List<Long> first = new ArrayList<>();
    List<Long> second = new ArrayList<>();
    Props.forAll(25, 1000L, random -> first.add(random.nextLong()));
    Props.forAll(25, 1000L, random -> second.add(random.nextLong()));
    assertEquals(25, first.size());
    assertEquals(first, second);
  }

  @Test
  void reportsTheSeedOfTheFailingCase() {
    int[] calls = {0};
    AssertionError error =
        assertThrows(
            AssertionError.class,
            () ->
                Props.forAll(
                    10,
                    500L,
                    random -> {
                      if (++calls[0] == 4) {
                        throw new IllegalStateException("boom");
                      }
                    }));
    assertTrue(error.getMessage().contains("seed 503"), error.getMessage());
    assertEquals("boom", error.getCause().getMessage());
  }

  @Test
  void rejectsANonPositiveNumberOfCases() {
    assertThrows(IllegalArgumentException.class, () -> Props.forAll(0, 1L, random -> {}));
  }
}
