/* (c) https://github.com/MontiCore/monticore */
package de.monticore.types.mcshortcollectiontypes.types3;

import de.monticore.types.check.SymTypeExpression;
import de.monticore.types.check.SymTypeExpressionFactory;
import de.monticore.types.mccollectiontypes.types3.util.MCCollectionSymTypeFactory;
import de.monticore.types.mcshortcollectiontypes._ast.ASTMCShortListType;
import de.monticore.types.mcshortcollectiontypes._ast.ASTMCShortOptionalType;
import de.monticore.types.mcshortcollectiontypes._visitor.MCShortCollectionTypesVisitor2;
import de.monticore.types3.AbstractTypeVisitor;

/**
 * Calculates the types of {@code T?} and {@code T*},
 * which are the same as the types of {@code Optional<T>}
 * and {@code List<T>} (s. MCCollectionTypesTypeVisitor).
 */
public class MCShortCollectionTypesTypeVisitor extends AbstractTypeVisitor
    implements MCShortCollectionTypesVisitor2 {

  @Override
  public void endVisit(ASTMCShortOptionalType optType) {
    SymTypeExpression type;
    SymTypeExpression innerType =
        getType4Ast().getPartialTypeOfTypeId(optType.getMCType());
    if (innerType.isObscureType()) {
      type = SymTypeExpressionFactory.createObscureType();
    }
    else {
      type = MCCollectionSymTypeFactory.createOptional(innerType);
    }
    getType4Ast().setTypeOfTypeIdentifier(optType, type);
  }

  @Override
  public void endVisit(ASTMCShortListType listType) {
    SymTypeExpression type;
    SymTypeExpression innerType =
        getType4Ast().getPartialTypeOfTypeId(listType.getMCType());
    if (innerType.isObscureType()) {
      type = SymTypeExpressionFactory.createObscureType();
    }
    else {
      type = MCCollectionSymTypeFactory.createList(innerType);
    }
    getType4Ast().setTypeOfTypeIdentifier(listType, type);
  }

}
