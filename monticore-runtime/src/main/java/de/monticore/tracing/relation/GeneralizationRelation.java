/* (c) https://github.com/MontiCore/monticore */
package de.monticore.tracing.relation;

import de.monticore.symboltable.ISymbol;

import java.util.Collection;

/**
 * The target symbols generalize the traced symbol, i.e., the traced symbol is
 * a kind of each target symbol: it inherits their properties and may be used
 * where they are expected. Both exist side by side, unlike in a
 * {@link RefinementRelation}, where the traced symbol is a more precise
 * version of its targets.
 */
public class GeneralizationRelation extends SymbolRelation {

  public static final String KIND = "de.monticore.tracing.relation.GeneralizationRelation";

  public GeneralizationRelation(Collection<? extends ISymbol> targets) {
    super(KIND, targets);
  }
}
