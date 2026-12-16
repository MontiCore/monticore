/* (c) https://github.com/MontiCore/monticore */
package de.monticore.interpreter.calculations;

import de.monticore.interpreter.frames.MIFrame;
import de.monticore.values.MCValueBoolean;

import java.util.function.Predicate;

/**
 * Optimized {@link MICalculation} that returns booleans without boxing.
 */
@FunctionalInterface
public interface MICalculationBoolean extends MICalculation, Predicate<MIFrame> {

  boolean calculate(MIFrame currentFrame);

  @Override
  default boolean test(MIFrame currentFrame) {
    return calculate(currentFrame);
  }

  @Override
  default boolean isCalculationBoolean() {
    return true;
  }

  @Override
  default MICalculationBoolean asCalculationBoolean() {
    return this;
  }

  @Override
  default MICalculationValue asCalculationValue() {
    return frame -> new MCValueBoolean(this.calculate(frame));
  }

  @Override
  default MICalculationVoid asCalculationVoid() {
    return this::calculate;
  }

  @Override
  default MICalculationBoolean negate() {
    return (MIFrame frame) -> !calculate(frame);
  }
}
