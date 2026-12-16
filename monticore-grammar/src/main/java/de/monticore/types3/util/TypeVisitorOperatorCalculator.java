// (c) https://github.com/MontiCore/monticore
package de.monticore.types3.util;

import com.google.common.base.Preconditions;
import de.monticore.symbols.basicsymbols.BasicSymbolsMill;
import de.monticore.types.check.SymTypeExpression;
import de.monticore.types.check.SymTypeExpressionFactory;
import de.monticore.types.check.SymTypeOfSIUnit;
import de.monticore.types3.SymTypeRelations;
import de.monticore.types3.temporal.TemporalSymTypeFactory;
import de.monticore.types3.temporal.TemporalSymTypeRelations;
import de.se_rwth.commons.logging.Log;

import java.util.Arrays;
import java.util.Optional;

import static de.monticore.types.check.SymTypeExpressionFactory.createObscureType;
import static de.monticore.types.check.SymTypeExpressionFactory.createStringType;
import static de.monticore.types.check.SymTypeExpressionFactory.createTypeRegEx;
import static de.monticore.types3.SymTypeRelations.isNumericType;
import static de.monticore.types3.SymTypeRelations.isString;
import static de.monticore.types3.SymTypeRelations.isStringOrSubType;
import static de.monticore.types3.temporal.TemporalSymTypeRelations.isDayTime;
import static de.monticore.types3.temporal.TemporalSymTypeRelations.isDuration;
import static de.monticore.types3.temporal.TemporalSymTypeRelations.isPeriod;
import static de.monticore.types3.temporal.TemporalSymTypeRelations.isTimePoint;

/**
 * Implementation of common operators for type visitors,
 * e.g., multiply, add, etc.
 * Implemented here, as some logic is reusable across multiple TypeVisitors,
 * e.g. CommonExpressions, OptionalOperators, AssignmentExpressions, ...
 * Additionally, common logic is shared between the Operators.
 * <p>
 * Return values are empty if the operation is not applicable to the types,
 * no error message will be logged.
 * Return values are not SymTypeOfObscure to make sure
 * that this case is not ignored.
 */
public class TypeVisitorOperatorCalculator {

  protected static final String REGEX_STRING = ".*";

  // static delegate

  protected static TypeVisitorOperatorCalculator delegate;

  // arithmetic: +, -, *, /, %

  public static Optional<SymTypeExpression> plus(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    return getDelegate()._plus(left, right);
  }

  protected Optional<SymTypeExpression> _plus(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result =
        TypeVisitorLifting.liftDefault(this::calculatePlus)
            .apply(left, right);
    return obscure2Empty(result);
  }

  protected SymTypeExpression calculatePlus(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result;
    if (involvesTemporalType(left, right)) {
      result = calculatePlusTemporal(left, right);
    }
    // if one part of the expression is a String (subtype)
    // then the whole expression is a String (subtype)
    else if (isStringOrSubType(left) ||
        isStringOrSubType(right)
    ) {
      result = calculatePlusString(left, right);
    }
    // no String in the expression
    // -> use the normal calculation for the basic arithmetic operators
    else {
      result = calculatePlusMinusModulo(left, right);
    }
    return result;
  }

  protected SymTypeExpression calculatePlusTemporal(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result;
    if (isTimePoint(left) && isPeriodOrDuration(right)) {
      result = left.deepClone();
    }
    else if (isPeriodOrDuration(left) && isTimePoint(right)) {
      result = right.deepClone();
    }
    else if (isDayTime(left) && isDuration(right)) {
      result = left.deepClone();
    }
    else if (isDuration(left) && isDayTime(right)) {
      result = right.deepClone();
    }
    else if (isPeriodOrDuration(left)
        && isPeriodOrDuration(right)
        && (isPeriod(left) || isPeriod(right))
    ) {
      result = TemporalSymTypeFactory.createPeriod();
    }
    else {
      result = createObscureType();
    }
    return result;
  }

  public static Optional<SymTypeExpression> minus(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    return getDelegate()._minus(left, right);
  }

  protected Optional<SymTypeExpression> _minus(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result =
        TypeVisitorLifting.liftDefault(this::calculateMinus)
            .apply(left, right);
    return obscure2Empty(result);
  }

  protected SymTypeExpression calculateMinus(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result;
    if (involvesTemporalType(left, right)) {
      result = calculateMinusTemporal(left, right);
    }
    else {
      result = calculatePlusMinusModulo(left, right);
    }
    return result;
  }

  protected SymTypeExpression calculateMinusTemporal(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result;
    if (isTimePoint(left) && isPeriodOrDuration(right)) {
      result = left.deepClone();
    }
    else if (isDayTime(left) && isDuration(right)) {
      result = left.deepClone();
    }
    else if ((isTimePoint(left) && isTimePoint(right))
        || (isDayTime(left) && isDayTime(right))) {
      result = calculateDurationBetweenInstants(left, right);
    }
    else if (isPeriodOrDuration(left) && isPeriodOrDuration(right)
        && (isPeriod(left) || isPeriod(right))) {
      result = TemporalSymTypeFactory.createPeriod();
    }
    else {
      result = createObscureType();
    }
    return result;
  }

  /**
   * The Duration between two instants, e.g., {@code t - u}.
   * The numeric type is not specified by the temporal type system;
   * As instants are precise to the nanosecond, double is used.
   */
  protected SymTypeExpression calculateDurationBetweenInstants(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    return TemporalSymTypeFactory.createDuration(
        SymTypeExpressionFactory.createPrimitive(BasicSymbolsMill.DOUBLE)
    );
  }

  public static Optional<SymTypeExpression> modulo(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    return getDelegate()._modulo(left, right);
  }

  protected Optional<SymTypeExpression> _modulo(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result =
        TypeVisitorLifting.liftDefault(this::calculatePlusMinusModulo)
            .apply(left, right);
    return obscure2Empty(result);
  }

  /**
   * calculates +,-,%
   * without support for String or temporal types
   */
  protected SymTypeExpression calculatePlusMinusModulo(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result;
    Optional<SymTypeOfSIUnit> resultSI = Optional.empty();
    Optional<SymTypeExpression> resultV = Optional.empty();

    Optional<SymTypeOfSIUnit> leftSI = getSIUnit(left);
    Optional<SymTypeOfSIUnit> rightSI = getSIUnit(right);
    Optional<SymTypeExpression> leftV = getValueType(left);
    Optional<SymTypeExpression> rightV = getValueType(right);

    // check if SIUnits are compatible
    if (leftSI.isPresent() && rightSI.isPresent()) {
      if (SymTypeRelations.isCompatible(leftSI.get(), rightSI.get())
          || SymTypeRelations.isCompatible(rightSI.get(), leftSI.get())) {
        resultSI = Optional.of(leftSI.get().deepClone());
      }
    }

    // check if value types fit the operators
    if (leftV.isPresent() && rightV.isPresent()) {
      resultV = obscure2Empty(
          calculateArithmeticExpressionNumeric(leftV.get(), rightV.get())
      );
    }

    if (hasSIUnit(left, right) && resultSI.isEmpty()) {
      result = SymTypeExpressionFactory.createObscureType();
    }
    else {
      result = fuseSIUnitWithValueType(resultSI, resultV);
    }

    return result;
  }

  protected SymTypeExpression calculatePlusString(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result;
    SymTypeExpression leftStr = calculateToString(left);
    SymTypeExpression rightStr = calculateToString(right);

    if (leftStr.isObscureType() || rightStr.isObscureType()) {
      result = createObscureType();
    }
    else if (isString(leftStr) && isString(rightStr)) {
      result = leftStr.deepClone();
    }
    else {
      // convert String to RegEx
      if (isString(leftStr)) {
        leftStr = createTypeRegEx(REGEX_STRING);
      }
      if (isString(rightStr)) {
        rightStr = createTypeRegEx(REGEX_STRING);
      }
      if (!leftStr.isRegExType() || !rightStr.isRegExType()) {
        Log.error("0xFD572 internal error: expected String (sub-)types"
            + ", but got " + leftStr.printFullName()
            + " and " + rightStr.printFullName()
        );
        return createObscureType();
      }
      // concat the two RegEx
      // todo should be done better, but that requires extended regex support,
      // currently, this may break groups, does not filter ^, $,
      // and may have further issues
      result = createTypeRegEx(
          "(" + leftStr.asRegExType().getRegExString() + ")"
              + "(" + rightStr.asRegExType().getRegExString() + ")"
      );
    }
    return result;
  }

  /**
   * Assume that toString (or the conceptual equivalent operation)
   * is used on the set of possible values of the given type.
   * This returns the type after the operation, e.g.,
   * for an int, one could return the type R"-?\d+".
   * However, one could use R"-?[0-9]{1,10}",
   * or be even more precise.
   * Alternatively, one could print a 3000 as "3*10^3",
   * which does not fit the regexes above.
   * As such, here we try to be as general as possible,
   * and expect specific languages to override this method,
   * if the need for more restrictive types is required.
   * <p>
   * Interestingly, this COULD (but should not!) be generalized;
   * A function (STE target, STE source) -&gt; STE converted,
   * where source is compatible to target,
   * and converted is the result of the conversion to the target type,
   * which is a subType of the target type.
   * E.g., in this case, a regEx is a strict subtype of String,
   * because the additional info is requried.
   * Let's imagine this for further cases, e.g.,
   * This additonal info is not needed for assignements (I think),
   * but, e.g.,  for operations like +.
   * However, this becomes rather unintuitive real quick:
   * Assume that this conversion is allowed:
   * (int, int, int) i3 = (1, (2, 3));
   * Now we could just use this for the +-operator:
   * (1, 2, 3) + (4, (5, 6)) == (5, 7, 9),
   * but this gets wierd with
   * ((1, 2), 3) + (4, (5, 6))
   * -&gt; need to find (int, int, int) first, as it is not on either side.
   * Other example: int and tuples can be converted to String,
   * in this case, the following could be allowed:
   * 1 + (2, 3) // "1(2, 3)"
   * which is severely unintuitiv.
   * As such, currently we avoid generalizing this method,
   * as we don't have another (reasonable!) use case.
   * Somewhat simmilar cases would be numeric promotion, autoboxing.
   *
   * @return either a SymTypeOfRegEx or a SymTypeOfString iff compatible,
   *     SymTypeObscure otherwise
   */
  protected SymTypeExpression calculateToString(SymTypeExpression type) {
    SymTypeExpression strType;
    if (type.isRegExType()) {
      strType = type.deepClone();
    }
    else if (isString(type) ||
        isNumericType(type)
    ) {
      strType = createStringType();
    }
    // not compatible
    else {
      strType = createObscureType();
    }
    return strType;
  }

  public static Optional<SymTypeExpression> multiply(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    return getDelegate()._multiply(left, right);
  }

  protected Optional<SymTypeExpression> _multiply(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result =
        TypeVisitorLifting.liftDefault(this::calculateMultiply)
            .apply(left, right);
    return obscure2Empty(result);
  }

  protected SymTypeExpression calculateMultiply(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    if (involvesTemporalType(left, right)) {
      return calculateMultiplyTemporal(left, right);
    }
    SymTypeExpression result;
    Optional<SymTypeOfSIUnit> resultSI;
    Optional<SymTypeExpression> resultV;

    Optional<SymTypeOfSIUnit> leftSI = getSIUnit(left);
    Optional<SymTypeOfSIUnit> rightSI = getSIUnit(right);
    Optional<SymTypeExpression> leftV = getValueType(left);
    Optional<SymTypeExpression> rightV = getValueType(right);

    // multiply SIUnits
    if (leftSI.isPresent() && rightSI.isPresent()) {
      resultSI = Optional.of(
          SIUnitTypeRelations.multiply(leftSI.get(), rightSI.get())
      );
    }
    else if (leftSI.isPresent()) {
      resultSI = leftSI;
    }
    else if (rightSI.isPresent()) {
      resultSI = rightSI;
    }
    else {
      resultSI = Optional.empty();
    }

    // check if value types fit the operators
    if (leftV.isPresent() && rightV.isPresent()) {
      resultV = obscure2Empty(
          calculateArithmeticExpressionNumeric(leftV.get(), rightV.get())
      );
    }
    else {
      resultV = Optional.empty();
    }

    result = fuseSIUnitWithValueType(resultSI, resultV);

    return result;
  }

  protected SymTypeExpression calculateMultiplyTemporal(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result;
    if (isPeriod(left) && isNumericType(right)) {
      result = left.deepClone();
    }
    else if (isNumericType(left) && isPeriod(right)) {
      result = right.deepClone();
    }
    else {
      result = createObscureType();
    }
    return result;
  }

  public static Optional<SymTypeExpression> divide(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    return getDelegate()._divide(left, right);
  }

  protected Optional<SymTypeExpression> _divide(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result =
        TypeVisitorLifting.liftDefault(this::calculateDivide)
            .apply(left, right);
    return obscure2Empty(result);
  }

  protected SymTypeExpression calculateDivide(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    if (involvesTemporalType(left, right)) {
      return calculateDivideTemporal(left, right);
    }
    SymTypeExpression result;
    Optional<SymTypeOfSIUnit> resultSI;
    Optional<SymTypeExpression> resultV;

    Optional<SymTypeOfSIUnit> leftSI = getSIUnit(left);
    Optional<SymTypeOfSIUnit> rightSI = getSIUnit(right);
    Optional<SymTypeExpression> leftV = getValueType(left);
    Optional<SymTypeExpression> rightV = getValueType(right);

    // divide SIUnits
    if (leftSI.isPresent() && rightSI.isPresent()) {
      resultSI = Optional.of(
          SIUnitTypeRelations.multiply(leftSI.get(),
              SIUnitTypeRelations.invert(rightSI.get()))
      );
    }
    else if (leftSI.isPresent()) {
      resultSI = leftSI;
    }
    else if (rightSI.isPresent()) {
      resultSI = Optional.of(SIUnitTypeRelations.invert(rightSI.get()));
    }
    else {
      resultSI = Optional.empty();
    }

    // check if value types fit the operators
    if (leftV.isPresent() && rightV.isPresent()) {
      resultV = obscure2Empty(
          calculateArithmeticExpressionNumeric(leftV.get(), rightV.get())
      );
    }
    else {
      resultV = Optional.empty();
    }

    result = fuseSIUnitWithValueType(resultSI, resultV);

    return result;
  }

  protected SymTypeExpression calculateDivideTemporal(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result;
    if (isPeriod(left) && isNumericType(right)) {
      result = left.deepClone();
    }
    else {
      result = createObscureType();
    }
    return result;
  }

  /**
   * calculates +,-,*,/,%
   * without support for String and SIUnits
   */
  protected SymTypeExpression calculateArithmeticExpressionNumeric(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    if (SymTypeRelations.isNumericType(left) &&
        SymTypeRelations.isNumericType(right)) {
      return SymTypeRelations.numericPromotion(left, right);
    }
    else {
      return SymTypeExpressionFactory.createObscureType();
    }
  }

  // numeric prefixes: +, -

  public static Optional<SymTypeExpression> plusPrefix(SymTypeExpression inner) {
    return getDelegate()._plusPrefix(inner);
  }

  protected Optional<SymTypeExpression> _plusPrefix(SymTypeExpression inner) {
    SymTypeExpression result =
        TypeVisitorLifting.liftDefault(this::calculatePlusMinusPrefix)
            .apply(inner);
    return obscure2Empty(result);
  }

  public static Optional<SymTypeExpression> minusPrefix(SymTypeExpression inner) {
    return getDelegate()._minusPrefix(inner);
  }

  protected Optional<SymTypeExpression> _minusPrefix(SymTypeExpression inner) {
    SymTypeExpression result =
        TypeVisitorLifting.liftDefault(this::calculateMinusPrefix)
            .apply(inner);
    return obscure2Empty(result);
  }

  protected SymTypeExpression calculateMinusPrefix(SymTypeExpression inner) {
    SymTypeExpression result;
    if (involvesTemporalType(inner)) {
      result = calculateMinusPrefixTemporal(inner);
    }
    else {
      result = calculatePlusMinusPrefix(inner);
    }
    return result;
  }

  protected SymTypeExpression calculateMinusPrefixTemporal(
      SymTypeExpression inner
  ) {
    SymTypeExpression result;
    if (isPeriod(inner)) {
      result = inner.deepClone();
    }
    else {
      result = createObscureType();
    }
    return result;
  }

  /**
   * calculates unary +,-
   */
  protected SymTypeExpression calculatePlusMinusPrefix(SymTypeExpression inner) {
    SymTypeExpression result;
    Optional<SymTypeExpression> resultV;

    if (hasValueType(inner)) {
      if (!SymTypeRelations.isNumericType(getValueType(inner).get())) {
        resultV = Optional.of(SymTypeExpressionFactory.createObscureType());
      }
      else {
        // in Java, an evaluation of the actual value
        // would take place (if possible)
        resultV = getValueType(inner).map(SymTypeRelations::numericPromotion);
      }
    }
    else {
      resultV = Optional.empty();
    }

    result = fuseSIUnitWithValueType(getSIUnit(inner), resultV);
    return result;
  }

  // equality: ==, !=

  public static Optional<SymTypeExpression> equality(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    return getDelegate()._equality(left, right);
  }

  protected Optional<SymTypeExpression> _equality(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result =
        TypeVisitorLifting.liftDefault(this::calculateEqualityInequality)
            .apply(left, right);
    return obscure2Empty(result);
  }

  public static Optional<SymTypeExpression> inequality(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    return getDelegate()._inequality(left, right);
  }

  protected Optional<SymTypeExpression> _inequality(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result =
        TypeVisitorLifting.liftDefault(this::calculateEqualityInequality)
            .apply(left, right);
    return obscure2Empty(result);
  }

  /**
   * calculates ==, !=
   */
  protected SymTypeExpression calculateEqualityInequality(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    boolean compatibleForComparison = true;

    Optional<SymTypeOfSIUnit> leftSI = getSIUnit(left);
    Optional<SymTypeOfSIUnit> rightSI = getSIUnit(right);
    Optional<SymTypeExpression> leftV = getValueType(left);
    Optional<SymTypeExpression> rightV = getValueType(right);

    // check SIUnits
    if (leftSI.isPresent() && rightSI.isPresent()) {
      if (!SymTypeRelations.isCompatible(leftSI.get(), rightSI.get())
          && !SymTypeRelations.isCompatible(rightSI.get(), leftSI.get())) {
        compatibleForComparison = false;
      }
    }
    else if (leftSI.isPresent() || rightSI.isPresent()) {
      // SIUnits of Dimension 1 do not exist here, wherefore:
      compatibleForComparison = false;
    }

    // check value types
    boolean needToCheckValueTypes = true;
    if (leftV.isPresent() && rightV.isPresent()) {
      // skip unboxing + numeric promotion if applicable
      if (leftV.get().isPrimitive() && rightV.get().isPrimitive()) {
        if (SymTypeRelations.isNumericType(leftV.get()) &&
            SymTypeRelations.isNumericType(rightV.get())
        ) {
          // deliberate no-op
          needToCheckValueTypes = false;
        }
        else {
          leftV = leftV.map(SymTypeRelations::unbox);
          rightV = rightV.map(SymTypeRelations::unbox);
        }
      }
    }
    if (needToCheckValueTypes) {
      compatibleForComparison =
          SymTypeRelations.isCompatible(leftV.get(), rightV.get()) ||
              SymTypeRelations.isCompatible(rightV.get(), leftV.get());
    }

    if (compatibleForComparison) {
      return SymTypeExpressionFactory.createPrimitive(BasicSymbolsMill.BOOLEAN);
    }
    else {
      return SymTypeExpressionFactory.createObscureType();
    }
  }

  // numeric comparison: <, <=, >, >=

  public static Optional<SymTypeExpression> lessThan(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    return getDelegate()._lessThan(left, right);
  }

  protected Optional<SymTypeExpression> _lessThan(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result =
        TypeVisitorLifting.liftDefault(this::calculateNumericComparison)
            .apply(left, right);
    return obscure2Empty(result);
  }

  public static Optional<SymTypeExpression> lessEqual(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    return getDelegate()._lessEqual(left, right);
  }

  protected Optional<SymTypeExpression> _lessEqual(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result =
        TypeVisitorLifting.liftDefault(this::calculateNumericComparison)
            .apply(left, right);
    return obscure2Empty(result);
  }

  public static Optional<SymTypeExpression> greaterThan(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    return getDelegate()._greaterThan(left, right);
  }

  protected Optional<SymTypeExpression> _greaterThan(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result =
        TypeVisitorLifting.liftDefault(this::calculateNumericComparison)
            .apply(left, right);
    return obscure2Empty(result);
  }

  public static Optional<SymTypeExpression> greaterEqual(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    return getDelegate()._greaterEqual(left, right);
  }

  protected Optional<SymTypeExpression> _greaterEqual(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result =
        TypeVisitorLifting.liftDefault(this::calculateNumericComparison)
            .apply(left, right);
    return obscure2Empty(result);
  }

  /**
   * calculates {@code <, <=, >, =>}
   */
  protected SymTypeExpression calculateNumericComparison(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    if (involvesTemporalType(left, right)) {
      return calculateComparisonTemporal(left, right);
    }
    boolean compatibleForComparison = true;

    Optional<SymTypeOfSIUnit> leftSI = getSIUnit(left);
    Optional<SymTypeOfSIUnit> rightSI = getSIUnit(right);
    Optional<SymTypeExpression> leftV = getValueType(left);
    Optional<SymTypeExpression> rightV = getValueType(right);

    // check SIUnits
    if (leftSI.isPresent() && rightSI.isPresent()) {
      if (!SymTypeRelations.isCompatible(leftSI.get(), rightSI.get())
          && !SymTypeRelations.isCompatible(rightSI.get(), leftSI.get())) {
        compatibleForComparison = false;
      }
    }
    else if (leftSI.isPresent() || rightSI.isPresent()) {
      // SIUnits of Dimension 1 do not exist here, wherefore:
      compatibleForComparison = false;
    }

    // check if value types fit the operators
    if (leftV.isPresent() && rightV.isPresent()) {
      if (!SymTypeRelations.isNumericType(leftV.get())
          || !SymTypeRelations.isNumericType(rightV.get()))
        compatibleForComparison = false;
    }

    if (compatibleForComparison) {
      return SymTypeExpressionFactory.createPrimitive(BasicSymbolsMill.BOOLEAN);
    }
    else {
      return SymTypeExpressionFactory.createObscureType();
    }
  }

  protected SymTypeExpression calculateComparisonTemporal(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result;
    if ((isTimePoint(left) && isTimePoint(right))
        || (isDayTime(left) && isDayTime(right))
        || (isPeriod(left) && isPeriod(right))) {
      result = SymTypeExpressionFactory
          .createPrimitive(BasicSymbolsMill.BOOLEAN);
    }
    else {
      result = createObscureType();
    }
    return result;
  }

  // boolean operators: &&, ||, !

  public static Optional<SymTypeExpression> booleanAnd(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    return getDelegate()._booleanAnd(left, right);
  }

  protected Optional<SymTypeExpression> _booleanAnd(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result =
        TypeVisitorLifting.liftDefault(this::calculateConditionalBooleanOp)
            .apply(left, right);
    return obscure2Empty(result);
  }

  public static Optional<SymTypeExpression> booleanOr(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    return getDelegate()._booleanOr(left, right);
  }

  protected Optional<SymTypeExpression> _booleanOr(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result =
        TypeVisitorLifting.liftDefault(this::calculateConditionalBooleanOp)
            .apply(left, right);
    return obscure2Empty(result);
  }

  /**
   * calculates {@code &&, ||}
   */
  protected SymTypeExpression calculateConditionalBooleanOp(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    if (SymTypeRelations.isBoolean(left) && SymTypeRelations.isBoolean(right)) {
      return SymTypeExpressionFactory.createPrimitive(BasicSymbolsMill.BOOLEAN);
    }
    else {
      return SymTypeExpressionFactory.createObscureType();
    }
  }

  public static Optional<SymTypeExpression> logicalNot(SymTypeExpression inner) {
    return getDelegate()._logicalNot(inner);
  }

  protected Optional<SymTypeExpression> _logicalNot(SymTypeExpression inner) {
    SymTypeExpression result =
        TypeVisitorLifting.liftDefault(this::calculateLogicalNot)
            .apply(inner);
    return obscure2Empty(result);
  }

  protected SymTypeExpression calculateLogicalNot(SymTypeExpression inner) {
    if (SymTypeRelations.isBoolean(inner)) {
      return SymTypeExpressionFactory.createPrimitive(BasicSymbolsMill.BOOLEAN);
    }
    else {
      return SymTypeExpressionFactory.createObscureType();
    }
  }

  // bitwise / binary: &, |, ^, ~

  public static Optional<SymTypeExpression> binaryAnd(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    return getDelegate()._binaryAnd(left, right);
  }

  protected Optional<SymTypeExpression> _binaryAnd(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result =
        TypeVisitorLifting.liftDefault(this::calculateBinaryInfixOp)
            .apply(left, right);
    return obscure2Empty(result);
  }

  public static Optional<SymTypeExpression> binaryOr(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    return getDelegate()._binaryOr(left, right);
  }

  protected Optional<SymTypeExpression> _binaryOr(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result =
        TypeVisitorLifting.liftDefault(this::calculateBinaryInfixOp)
            .apply(left, right);
    return obscure2Empty(result);
  }

  public static Optional<SymTypeExpression> binaryXor(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    return getDelegate()._binaryXor(left, right);
  }

  protected Optional<SymTypeExpression> _binaryXor(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result =
        TypeVisitorLifting.liftDefault(this::calculateBinaryInfixOp)
            .apply(left, right);
    return obscure2Empty(result);
  }

  /**
   * calculates {@code &, |, ^}
   */
  protected SymTypeExpression calculateBinaryInfixOp(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result;
    //only defined on boolean - boolean and integral type - integral type
    if (SymTypeRelations.isBoolean(left) && SymTypeRelations.isBoolean(right)) {
      result = SymTypeExpressionFactory.createPrimitive(BasicSymbolsMill.BOOLEAN);
    }
    else if (SymTypeRelations.isIntegralType(left)
        && SymTypeRelations.isIntegralType(right)) {
      result = SymTypeRelations.numericPromotion(left, right);
    }
    else {
      result = SymTypeExpressionFactory.createObscureType();
    }
    return result;
  }

  public static Optional<SymTypeExpression> bitwiseComplement(SymTypeExpression inner) {
    return getDelegate()._bitwiseComplement(inner);
  }

  protected Optional<SymTypeExpression> _bitwiseComplement(SymTypeExpression inner) {
    SymTypeExpression result =
        TypeVisitorLifting.liftDefault(this::calculateBitwiseComplement)
            .apply(inner);
    return obscure2Empty(result);
  }

  /**
   * calculates ~
   */
  protected SymTypeExpression calculateBitwiseComplement(SymTypeExpression inner) {
    // JLS 20, 15.15.5
    if (SymTypeRelations.isIntegralType(inner)) {
      return SymTypeRelations.numericPromotion(inner);
    }
    else {
      return SymTypeExpressionFactory.createObscureType();
    }
  }

  // shifts: <<, >>, >>>

  public static Optional<SymTypeExpression> leftShift(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    return getDelegate()._leftShift(left, right);
  }

  protected Optional<SymTypeExpression> _leftShift(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result =
        TypeVisitorLifting.liftDefault(this::calculateShift)
            .apply(left, right);
    return obscure2Empty(result);
  }

  public static Optional<SymTypeExpression> signedRightShift(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    return getDelegate()._signedRightShift(left, right);
  }

  protected Optional<SymTypeExpression> _signedRightShift(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result =
        TypeVisitorLifting.liftDefault(this::calculateShift)
            .apply(left, right);
    return obscure2Empty(result);
  }

  public static Optional<SymTypeExpression> unsignedRightShift(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    return getDelegate()._unsignedRightShift(left, right);
  }

  protected Optional<SymTypeExpression> _unsignedRightShift(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result =
        TypeVisitorLifting.liftDefault(this::calculateShift)
            .apply(left, right);
    return obscure2Empty(result);
  }

  protected SymTypeExpression calculateShift(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    // JLS 20, 15.19
    if (SymTypeRelations.isIntegralType(left) &&
        SymTypeRelations.isIntegralType(right)
    ) {
      return SymTypeRelations.numericPromotion(left);
    }
    else {
      return SymTypeExpressionFactory.createObscureType();
    }
  }

  // assignment: =

  public static Optional<SymTypeExpression> assignment(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    return getDelegate()._assignment(left, right);
  }

  protected Optional<SymTypeExpression> _assignment(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result =
        TypeVisitorLifting.liftForNonNormalized(
            TypeVisitorLifting.liftForObscure(this::calculateAssignment)
        ).apply(left, right);
    return obscure2Empty(result);
  }

  protected SymTypeExpression calculateAssignment(
      SymTypeExpression left,
      SymTypeExpression right
  ) {
    SymTypeExpression result;
    if (SymTypeRelations.isCompatible(left, right)) {
      result = left.deepClone();
    }
    else {
      result = SymTypeExpressionFactory.createObscureType();
    }
    return result;
  }

  // cast: (.).
  // not an operator, but casting is used for some operators' calculation

  public static Optional<SymTypeExpression> cast(
      SymTypeExpression target,
      SymTypeExpression source
  ) {
    return getDelegate()._cast(target, source);
  }

  protected Optional<SymTypeExpression> _cast(
      SymTypeExpression target,
      SymTypeExpression source
  ) {
    SymTypeExpression result =
        TypeVisitorLifting.liftDefault(this::calculateCast)
            .apply(target, source);
    return obscure2Empty(result);
  }

  protected SymTypeExpression calculateCast(
      SymTypeExpression target,
      SymTypeExpression source
  ) {
    SymTypeExpression result;
    // allow to cast numbers down, e.g., (int) 5.0 or (byte) 5
    if (SymTypeRelations.isNumericType(target) && SymTypeRelations.isNumericType(source)) {
      result = target;
    }
    // explicitly allow casts for String <-> java.lang.String as well
    // note: may need to be extended for further boxed types/
    // add a more general boxing test here,
    // currently not needed/requirements unknown.
    else if (isString(target) && isString(source)) {
      result = target;
    }
    // check typecast is possible
    else if (
        SymTypeRelations.isSubTypeOf(target, source) || // downcast
            SymTypeRelations.isSubTypeOf(source, target) // upcast
    ) {
      result = target;
    }
    else {
      result = SymTypeExpressionFactory.createObscureType();
    }
    return result;
  }

  // Helper

  /**
   * @return whether any of the types is a temporal type,
   *     in which case the operators are calculated by
   *     the calculate*Temporal methods
   */
  protected boolean involvesTemporalType(SymTypeExpression... types) {
    return Arrays.stream(types)
        .anyMatch(TemporalSymTypeRelations::isTemporalType);
  }

  /**
   * @return whether the type is a Period or a Duration
   */
  protected boolean isPeriodOrDuration(SymTypeExpression type) {
    return isPeriod(type) || isDuration(type);
  }

  protected boolean hasSIUnit(SymTypeExpression... types) {
    return Arrays.stream(types)
        .anyMatch(t -> t.isSIUnitType() || t.isNumericWithSIUnitType());
  }

  protected Optional<SymTypeOfSIUnit> getSIUnit(SymTypeExpression type) {
    if (type.isSIUnitType()) {
      return Optional.of(type.asSIUnitType());
    }
    else if (type.isNumericWithSIUnitType()) {
      return Optional.of(type.asNumericWithSIUnitType().getSIUnitType());
    }
    else {
      return Optional.empty();
    }
  }

  protected boolean hasValueType(SymTypeExpression... types) {
    return Arrays.stream(types).anyMatch(t -> !t.isSIUnitType());
  }

  protected Optional<SymTypeExpression> getValueType(SymTypeExpression type) {
    if (type.isSIUnitType()) {
      return Optional.empty();
    }
    else if (type.isNumericWithSIUnitType()) {
      return Optional.of(type.asNumericWithSIUnitType().getNumericType());
    }
    else {
      return Optional.of(type);
    }
  }

  protected Optional<SymTypeExpression> obscure2Empty(SymTypeExpression type) {
    if (type.isObscureType()) {
      return Optional.empty();
    }
    else {
      return Optional.of(type);
    }
  }

  protected SymTypeExpression fuseSIUnitWithValueType(
      Optional<SymTypeOfSIUnit> siUnitType,
      Optional<SymTypeExpression> valueType
  ) {
    if (valueType.isPresent() && valueType.get().isObscureType()) {
      return SymTypeExpressionFactory.createObscureType();
    }
    else if (siUnitType.isPresent() && valueType.isPresent()) {
      return SymTypeExpressionFactory
          .createNumericWithSIUnit(siUnitType.get(), valueType.get());
    }
    else if (siUnitType.isPresent()) {
      return siUnitType.get();
    }
    else {
      return valueType.orElseGet(SymTypeExpressionFactory::createObscureType);
    }
  }

  // static delegate

  public static void init() {
    Log.trace("init default TypeVisitorOperatorCalculator", "TypeCheck setup");
    setDelegate(new TypeVisitorOperatorCalculator());
  }

  public static void reset() {
    TypeVisitorOperatorCalculator.delegate = null;
  }

  protected static void setDelegate(TypeVisitorOperatorCalculator newDelegate) {
    TypeVisitorOperatorCalculator.delegate = Preconditions.checkNotNull(newDelegate);
  }

  protected static TypeVisitorOperatorCalculator getDelegate() {
    if (TypeVisitorOperatorCalculator.delegate == null) {
      init();
    }
    return TypeVisitorOperatorCalculator.delegate;
  }

}
