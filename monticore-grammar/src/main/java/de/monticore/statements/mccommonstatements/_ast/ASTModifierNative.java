/*(c) https://github.com/MontiCore/monticore*/
package de.monticore.statements.mccommonstatements._ast;

public class ASTModifierNative extends ASTModifierNativeTOP {

  @Deprecated
  @Override
  public int getModifier() {
    return ASTConstantsMCCommonStatements.NATIVE;
  }
}
