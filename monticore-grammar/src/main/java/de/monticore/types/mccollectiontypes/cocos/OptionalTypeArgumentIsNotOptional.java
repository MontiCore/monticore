/* (c) https://github.com/MontiCore/monticore */
package de.monticore.types.mccollectiontypes.cocos;

import com.google.common.base.Preconditions;
import de.monticore.types.check.SymTypeExpression;
import de.monticore.types.mcbasictypes._ast.ASTMCType;
import de.monticore.types.mcbasictypes._cocos.MCBasicTypesASTMCTypeCoCo;
import de.monticore.types.mccollectiontypes.types3.MCCollectionSymTypeRelations;
import de.monticore.types3.TypeCheck3;
import de.se_rwth.commons.logging.Log;

/**
 * Disallows nested optionals, e.g., {@code Optional<Optional<T>>}.
 * Nested optionals distinguish an empty Optional
 * from a present Optional containing an empty Optional,
 * which is rarely intended and hard to understand;
 * a single Optional suffices.
 * <p>
 * The check is based on the type of the MCType,
 * thus, it applies independent of how the optionals are written
 * (e.g., {@code Optional<T?>} or {@code T??}
 * with MCShortCollectionTypes).
 * <p>
 * Requires {@link TypeCheck3} and {@link MCCollectionSymTypeRelations}
 * to be initialized.
 */
public class OptionalTypeArgumentIsNotOptional
    implements MCBasicTypesASTMCTypeCoCo {

  public static final String ERROR_CODE = "0xFD1CA";

  public static final String ERROR_MSG_FORMAT =
      "The type argument of an Optional must not be an Optional, but is %s."
          + " Nested optionals distinguish an empty Optional"
          + " from a present Optional containing an empty Optional,"
          + " which is rarely intended; use a single Optional instead.";

  @Override
  public void check(ASTMCType node) {
    Preconditions.checkNotNull(node);
    SymTypeExpression type = TypeCheck3.symTypeFromAST(node);
    if (!MCCollectionSymTypeRelations.isOptional(type)) {
      return;
    }
    SymTypeExpression argType =
        MCCollectionSymTypeRelations.getCollectionElementType(type);
    if (!argType.isObscureType()
        && MCCollectionSymTypeRelations.isOptionalOrSubType(argType)) {
      Log.error(ERROR_CODE + " "
              + String.format(ERROR_MSG_FORMAT, argType.printFullName()),
          node.get_SourcePositionStart(), node.get_SourcePositionEnd()
      );
    }
  }

}
