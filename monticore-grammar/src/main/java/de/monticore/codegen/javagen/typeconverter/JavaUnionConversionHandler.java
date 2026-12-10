/* (c) https://github.com/MontiCore/monticore */
package de.monticore.codegen.javagen.typeconverter;

import de.monticore.codegen.CodeGenPrintAction;
import de.monticore.prettyprint.IndentPrinter;
import de.monticore.types.check.SymTypeExpression;

import java.util.List;

import static de.monticore.codegen.CodeGenSymTypeExpressionConverter.printConverted;
import static de.monticore.types3.SymTypeRelations.box;
import static de.monticore.types3.SymTypeRelations.isSubTypeOf;

/**
 * Conversions to and from union types.
 * Union types are represented as {@link Object} in Java.
 * While a more specific Type can often be chosen,
 * it is not needed.
 * <p>
 * One of the last Type converters in order of priority.
 */
public class JavaUnionConversionHandler
    extends AbstractJavaTypeConverter {

  @Override
  public boolean tryPrintConverted(
      IndentPrinter printer,
      SymTypeExpression modelTargetType,
      SymTypeExpression modelSourceType,
      CodeGenPrintAction sourceExprPrintAction
  ) {
    if (modelTargetType.isUnionType() && modelSourceType.isUnionType()) {
      // both are represented as Object
      sourceExprPrintAction.print(printer);
      return true;
    }
    else if (modelTargetType.isUnionType()) {
      printJavaCasted(printer, modelTargetType,
          p -> printConvertedToUnionMember(
              p, modelTargetType, modelSourceType, sourceExprPrintAction
          )
      );
      return true;
    }
    else if (modelSourceType.isUnionType()) {
      // downcast, e.g., (int | String) -> int
      CodeGenPrintAction printBoxedAction =
          p -> printJavaCasted(p, box(modelTargetType), sourceExprPrintAction);
      if (modelTargetType.isPrimitive()) {
        printJavaCasted(printer, modelTargetType, printBoxedAction);
      }
      else {
        printBoxedAction.print(printer);
      }
      return true;
    }
    return false;
  }

  /**
   * If the source type is not part of the union,
   * but a subtype of exactly one of its types,
   * converts to that type, e.g., int -> (long | String) converts to long.
   * This keeps the value's representation consistent with the union.
   */
  protected void printConvertedToUnionMember(
      IndentPrinter printer,
      SymTypeExpression modelUnionType,
      SymTypeExpression modelSourceType,
      CodeGenPrintAction sourceExprPrintAction
  ) {
    boolean isMember = modelUnionType.asUnionType().getUnionizedTypeSet()
        .stream().anyMatch(modelSourceType::deepEquals);
    List<SymTypeExpression> superTypeMembers = modelUnionType.asUnionType()
        .getUnionizedTypeSet().stream()
        .filter(member -> isSubTypeOf(modelSourceType, member))
        .toList();
    if (!isMember && superTypeMembers.size() == 1) {
      printConverted(printer, superTypeMembers.getFirst(),
          modelSourceType, sourceExprPrintAction
      );
    }
    else {
      sourceExprPrintAction.print(printer);
    }
  }

}
