/* (c) https://github.com/MontiCore/monticore */
package de.monticore.tracing.relation;

import de.monticore.symboltable.ISymbol;

import java.util.Collection;

/**
 * The traced symbol specializes the target symbols.
 */
public class SpecializeRelation extends SymbolRelation {

  public static final String KIND = "de.monticore.tracing.relation.SpecializeRelation";

  public SpecializeRelation(Collection<? extends ISymbol> targets) {
    super(KIND, targets);
  }
}
