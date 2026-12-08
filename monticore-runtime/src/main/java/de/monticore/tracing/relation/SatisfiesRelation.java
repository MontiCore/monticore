/* (c) https://github.com/MontiCore/monticore */
package de.monticore.tracing.relation;

import de.monticore.symboltable.ISymbol;

import java.util.Collection;

/**
 * The traced symbol satisfies the target symbols, e.g., a component satisfies a use case.
 */
public class SatisfiesRelation extends SymbolRelation {

  public static final String KIND = "de.monticore.tracing.relation.SatisfiesRelation";

  public SatisfiesRelation(Collection<? extends ISymbol> targets) {
    super(KIND, targets);
  }
}
