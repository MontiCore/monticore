/* (c) https://github.com/MontiCore/monticore */
package de.monticore.tracing.relation;

import de.monticore.symboltable.ISymbol;

import java.util.Collection;

/**
 * The traced symbol uses the target symbols, e.g., a component uses the
 * component types it instantiates.
 */
public class UsageRelation extends SymbolRelation {

  public static final String KIND = "de.monticore.tracing.relation.UsageRelation";

  public UsageRelation(Collection<? extends ISymbol> targets) {
    super(KIND, targets);
  }
}
