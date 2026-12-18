package net.force2dev.fysix2.ai.internal;

import java.lang.reflect.RecordComponent;
import java.util.List;
import net.force2dev.fysix2.format.api.BotsDef;
import net.force2dev.fysix2.format.api.PersonalitiesDef;

/**
 * What a personality makes of the values a bot flies by (FX_R12.09, docs/adr/0082). Each effect of
 * a trait multiplies one number of the bots' data, every bot's or the level's, by {@code factor^(2
 * × trait − 1)}; a number no effect names, and every number of a personality whose traits are both
 * ½, is left exactly as it was. The duel bot's own choices are not touched: it is given other
 * values to choose by.
 */
public final class Personalities {

  private Personalities() {}

  /**
   * The values every bot flies by, as a personality changes them.
   *
   * @param values the values of the bots' data
   * @param effects what each trait changes
   * @param who the personality
   * @return the values it flies by
   */
  public static BotsDef.Behaviour behaviour(
      BotsDef.Behaviour values,
      List<PersonalitiesDef.Effect> effects,
      PersonalitiesDef.Personality who) {
    return scaled(values, BotsDef.Behaviour.class, effects, who);
  }

  /**
   * A difficulty level, as a personality changes it.
   *
   * @param level the level of the bots' data
   * @param effects what each trait changes
   * @param who the personality
   * @return the level it flies at
   */
  public static BotsDef.Level level(
      BotsDef.Level level,
      List<PersonalitiesDef.Effect> effects,
      PersonalitiesDef.Personality who) {
    return scaled(level, BotsDef.Level.class, effects, who);
  }

  /** What the effects on one value multiply it by, in the order the effects are listed. */
  private static double factor(
      String value, List<PersonalitiesDef.Effect> effects, PersonalitiesDef.Personality who) {
    double factor = 1;
    for (PersonalitiesDef.Effect effect : effects) {
      if (effect.value().equals(value)) {
        // A neutral trait gives the power 0, and so exactly 1.
        factor *= StrictMath.pow(effect.factor(), 2 * who.trait(effect.trait()) - 1);
      }
    }
    return factor;
  }

  /**
   * A copy of a record of the bots' data with each of its numbers multiplied by its factor, but for
   * a whole number ({@link BotsDef#WHOLE_VALUES}), which it keeps as it is: a factor would make a
   * fraction of it, or pass its bound, whatever effects are given (docs/adr/0119).
   */
  private static <T extends Record> T scaled(
      T record,
      Class<T> type,
      List<PersonalitiesDef.Effect> effects,
      PersonalitiesDef.Personality who) {
    RecordComponent[] components = type.getRecordComponents();
    Object[] values = new Object[components.length];
    Class<?>[] types = new Class<?>[components.length];
    try {
      for (int i = 0; i < components.length; i++) {
        types[i] = components[i].getType();
        Object value = components[i].getAccessor().invoke(record);
        values[i] =
            types[i] == double.class && !BotsDef.WHOLE_VALUES.contains(components[i].getName())
                ? (Double) value * factor(components[i].getName(), effects, who)
                : value;
      }
      return type.getDeclaredConstructor(types).newInstance(values);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException("the bots' data cannot be copied: " + type.getName(), e);
    }
  }
}
