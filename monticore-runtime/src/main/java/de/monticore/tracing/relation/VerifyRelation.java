/* (c) https://github.com/MontiCore/monticore */
package de.monticore.tracing.relation;

import de.monticore.symboltable.ISymbol;

/**
 * The traced symbol verifies the target symbol,
 * e.g., a test verifies a requirement or a use case.
 */
public class VerifyRelation extends SymbolRelation {

  public static final String KIND = "de.monticore.tracing.relation.VerifyRelation";

  public VerifyRelation(ISymbol target) {
    super(KIND, target);
  }
}
