/* (c) https://github.com/MontiCore/monticore */
package de.monticore.tracing.relation;

import de.monticore.symboltable.ISymbol;

import java.util.Collection;

/**
 * The traced symbol refines the target symbols.
 */
public class RefinementRelation extends SymbolRelation {

  public static final String KIND = "de.monticore.tracing.relation.RefinementRelation";

  public RefinementRelation(Collection<? extends ISymbol> targets) {
    super(KIND, targets);
  }
}
