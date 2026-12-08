/* (c) https://github.com/MontiCore/monticore */
package de.monticore.tracing.relation;

import de.monticore.symboltable.ISymbol;

import java.util.Collection;

/**
 * The traced symbol extends the target symbols.
 */
public class ExtendRelation extends SymbolRelation {

  public static final String KIND = "de.monticore.tracing.relation.ExtendRelation";

  public ExtendRelation(Collection<? extends ISymbol> targets) {
    super(KIND, targets);
  }
}
