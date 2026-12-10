/* (c) https://github.com/MontiCore/monticore */
package de.monticore.types.mccollectiontypes.cocos;

import com.google.common.base.Preconditions;
import de.monticore.types.check.SymTypeExpression;
import de.monticore.types.mccollectiontypes._ast.ASTMCOptionalType;
import de.monticore.types.mccollectiontypes._cocos.MCCollectionTypesASTMCOptionalTypeCoCo;
import de.monticore.types.mccollectiontypes.types3.MCCollectionSymTypeRelations;
import de.monticore.types3.TypeCheck3;
import de.se_rwth.commons.logging.Log;

import java.util.Optional;

/**
 * Disallows nested optionals, e.g., {@code Optional<Optional<T>>}.
 * The check is based on the type of the type argument,
 * thus, it applies independent of how the inner optional is written
 * (e.g., {@code Optional<T?>}).
 * <p>
 * Requires {@link TypeCheck3} and {@link MCCollectionSymTypeRelations}
 * to be initialized.
 */
public class OptionalTypeArgumentIsNotOptional
    implements MCCollectionTypesASTMCOptionalTypeCoCo {

  public static final String ERROR_CODE = "0xFD1CA";

  public static final String ERROR_MSG_FORMAT =
      "The type argument of an Optional must not be an Optional, but is %s.";

  @Override
  public void check(ASTMCOptionalType node) {
    Preconditions.checkNotNull(node);
    // type arguments without a type (e.g., wildcards) are not checked
    Optional<SymTypeExpression> innerType = node.getMCTypeArgument().getMCTypeOpt().map(TypeCheck3::symTypeFromAST);
    if (innerType.isPresent() && !innerType.get().isObscureType()
        && MCCollectionSymTypeRelations.isOptionalOrSubType(innerType.get())) {
      Log.error(ERROR_CODE + " "
              + String.format(ERROR_MSG_FORMAT, innerType.get().printFullName()),
          node.get_SourcePositionStart(), node.get_SourcePositionEnd()
      );
    }
  }

}
