/* (c) https://github.com/MontiCore/monticore */
package de.monticore.types.mcshortcollectiontypes.cocos;

import com.google.common.base.Preconditions;
import de.monticore.types.check.SymTypeExpression;
import de.monticore.types.mccollectiontypes.cocos.OptionalTypeArgumentIsNotOptional;
import de.monticore.types.mccollectiontypes.types3.MCCollectionSymTypeRelations;
import de.monticore.types.mcshortcollectiontypes._ast.ASTMCShortOptionalType;
import de.monticore.types.mcshortcollectiontypes._cocos.MCShortCollectionTypesASTMCShortOptionalTypeCoCo;
import de.monticore.types3.TypeCheck3;
import de.se_rwth.commons.logging.Log;

/**
 * Disallows nested optionals in the short notation,
 * e.g., {@code T??} or {@code Optional<T>?}.
 * Counterpart of {@link OptionalTypeArgumentIsNotOptional}
 * (which checks {@code Optional<T>}) for {@code T?};
 * use both to cover all notations.
 * <p>
 * Requires {@link TypeCheck3} and {@link MCCollectionSymTypeRelations}
 * to be initialized.
 */
public class ShortOptionalTypeArgumentIsNotOptional
    implements MCShortCollectionTypesASTMCShortOptionalTypeCoCo {

  @Override
  public void check(ASTMCShortOptionalType node) {
    Preconditions.checkNotNull(node);
    SymTypeExpression innerType = TypeCheck3.symTypeFromAST(node.getMCType());
    if (!innerType.isObscureType()
        && MCCollectionSymTypeRelations.isOptionalOrSubType(innerType)) {
      Log.error(OptionalTypeArgumentIsNotOptional.ERROR_CODE + " "
              + String.format(OptionalTypeArgumentIsNotOptional.ERROR_MSG_FORMAT,
              innerType.printFullName()),
          node.get_SourcePositionStart(), node.get_SourcePositionEnd()
      );
    }
  }

}
