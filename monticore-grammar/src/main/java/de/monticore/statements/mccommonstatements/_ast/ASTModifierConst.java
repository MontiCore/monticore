/*(c) https://github.com/MontiCore/monticore*/
package de.monticore.statements.mccommonstatements._ast;

public class ASTModifierConst extends ASTModifierConstTOP {

  @Deprecated
  @Override
  public int getModifier() {
    return ASTConstantsMCCommonStatements.CONST;
  }
}
