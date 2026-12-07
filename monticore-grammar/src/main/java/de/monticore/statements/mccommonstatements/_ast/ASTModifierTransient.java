/*(c) https://github.com/MontiCore/monticore*/
package de.monticore.statements.mccommonstatements._ast;

public class ASTModifierTransient extends ASTModifierTransientTOP {

  @Deprecated
  @Override
  public int getModifier() {
    return ASTConstantsMCCommonStatements.TRANSIENT;
  }
}
