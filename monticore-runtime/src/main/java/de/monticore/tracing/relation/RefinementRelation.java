/* (c) https://github.com/MontiCore/monticore */
package de.monticore.tracing.relation;

import de.monticore.symboltable.ISymbol;

/**
 * The traced symbol refines the target symbol,
 * i.e., it is a more detailed version of the target
 * in a later development step,
 * e.g., a component type refining a more abstract component type.
 */
public class RefinementRelation extends SymbolRelation {

  public static final String KIND = "de.monticore.tracing.relation.RefinementRelation";

  public RefinementRelation(ISymbol target) {
    super(KIND, target);
  }
}
