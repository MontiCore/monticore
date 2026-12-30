/* (c) https://github.com/MontiCore/monticore */
package de.monticore.tracing.relation;

import de.monticore.symboltable.ISymbol;

/**
 * The traced symbol satisfies the target symbol,
 * e.g., a component type satisfies a use case.
 */
public class SatisfiesRelation extends SymbolRelation {

  public static final String KIND = "de.monticore.tracing.relation.SatisfiesRelation";

  public SatisfiesRelation(ISymbol target) {
    super(KIND, target);
  }
}
