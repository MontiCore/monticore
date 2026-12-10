/* (c) https://github.com/MontiCore/monticore */
package de.monticore.types.mccollectiontypes.types3;

import de.monticore.types.check.SymTypeExpression;
import de.monticore.types.check.SymTypeExpressionFactory;
import de.monticore.types.mccollectiontypes._ast.ASTMCBasicTypeArgument;
import de.monticore.types.mccollectiontypes._ast.ASTMCListType;
import de.monticore.types.mccollectiontypes._ast.ASTMCMapType;
import de.monticore.types.mccollectiontypes._ast.ASTMCOptionalType;
import de.monticore.types.mccollectiontypes._ast.ASTMCPrimitiveTypeArgument;
import de.monticore.types.mccollectiontypes._ast.ASTMCSetType;
import de.monticore.types.mccollectiontypes._visitor.MCCollectionTypesVisitor2;
import de.monticore.types.mccollectiontypes.types3.util.MCCollectionSymTypeFactory;
import de.monticore.types3.AbstractTypeVisitor;

public class MCCollectionTypesTypeVisitor extends AbstractTypeVisitor
    implements MCCollectionTypesVisitor2 {

  @Override
  public void endVisit(ASTMCListType t) {
    SymTypeExpression type;
    SymTypeExpression innerType =
        getType4Ast().getPartialTypeOfTypeId(t.getMCTypeArgument());
    if (innerType.isObscureType()) {
      type = SymTypeExpressionFactory.createObscureType();
    }
    else {
      type = MCCollectionSymTypeFactory.createList(innerType);
    }
    getType4Ast().setTypeOfTypeIdentifier(t, type);
  }

  @Override
  public void endVisit(ASTMCSetType t) {
    SymTypeExpression type;
    SymTypeExpression innerType =
        getType4Ast().getPartialTypeOfTypeId(t.getMCTypeArgument());
    if (innerType.isObscureType()) {
      type = SymTypeExpressionFactory.createObscureType();
    }
    else {
      type = MCCollectionSymTypeFactory.createSet(innerType);
    }
    getType4Ast().setTypeOfTypeIdentifier(t, type);
  }

  @Override
  public void endVisit(ASTMCOptionalType t) {
    SymTypeExpression type;
    SymTypeExpression innerType =
        getType4Ast().getPartialTypeOfTypeId(t.getMCTypeArgument());
    if (innerType.isObscureType()) {
      type = SymTypeExpressionFactory.createObscureType();
    }
    else {
      type = MCCollectionSymTypeFactory.createOptional(innerType);
    }
    getType4Ast().setTypeOfTypeIdentifier(t, type);
  }

  @Override
  public void endVisit(ASTMCMapType t) {
    SymTypeExpression type;
    SymTypeExpression keyType =
        getType4Ast().getPartialTypeOfTypeId(t.getKey());
    SymTypeExpression valueType =
        getType4Ast().getPartialTypeOfTypeId(t.getValue());
    if (keyType.isObscureType() || valueType.isObscureType()) {
      type = SymTypeExpressionFactory.createObscureType();
    }
    else {
      type = MCCollectionSymTypeFactory.createMap(keyType, valueType);
    }
    getType4Ast().setTypeOfTypeIdentifier(t, type);
  }

  @Override
  public void endVisit(ASTMCBasicTypeArgument basicArg) {
    getType4Ast().setTypeOfTypeIdentifier(
        basicArg,
        getType4Ast().getPartialTypeOfTypeId(basicArg.getMCQualifiedType())
    );
  }

  @Override
  public void endVisit(ASTMCPrimitiveTypeArgument primitiveArg) {
    getType4Ast().setTypeOfTypeIdentifier(
        primitiveArg,
        getType4Ast().getPartialTypeOfTypeId(primitiveArg.getMCPrimitiveType())
    );
  }

}
