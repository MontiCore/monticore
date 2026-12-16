/*(c) https://github.com/MontiCore/monticore*/
package de.monticore.statements.mccommonstatements._ast;

public class ASTModifierTransient extends ASTModifierTransientTOP {

  /**
   * @deprecated use {@code instanceOf} or {@code singleStepTraverser} instead
   */
  @Deprecated
  @Override
  public int getModifier() {
    return ASTConstantsMCCommonStatements.TRANSIENT;
  }
}
