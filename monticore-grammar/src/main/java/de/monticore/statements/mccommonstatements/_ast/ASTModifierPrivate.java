/*(c) https://github.com/MontiCore/monticore*/
package de.monticore.statements.mccommonstatements._ast;

public class ASTModifierPrivate extends ASTModifierPrivateTOP {

  @Deprecated
  @Override
  public int getModifier() {
    return ASTConstantsMCCommonStatements.PRIVATE;
  }
}
