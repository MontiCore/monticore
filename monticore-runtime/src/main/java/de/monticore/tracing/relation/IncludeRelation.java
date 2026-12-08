/* (c) https://github.com/MontiCore/monticore */
package de.monticore.tracing.relation;

import de.monticore.symboltable.ISymbol;

import java.util.Collection;

/**
 * The traced symbol includes the target symbols.
 */
public class IncludeRelation extends SymbolRelation {

  public static final String KIND = "de.monticore.tracing.relation.IncludeRelation";

  public IncludeRelation(Collection<? extends ISymbol> targets) {
    super(KIND, targets);
  }
}
