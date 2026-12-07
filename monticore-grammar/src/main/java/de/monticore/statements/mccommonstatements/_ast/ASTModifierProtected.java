/*(c) https://github.com/MontiCore/monticore*/
package de.monticore.statements.mccommonstatements._ast;

public class ASTModifierProtected extends ASTModifierProtectedTOP {

  @Deprecated
  @Override
  public int getModifier() {
    return ASTConstantsMCCommonStatements.PROTECTED;
  }
}
