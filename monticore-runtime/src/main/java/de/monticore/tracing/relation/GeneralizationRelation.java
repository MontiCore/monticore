/* (c) https://github.com/MontiCore/monticore */
package de.monticore.tracing.relation;

import de.monticore.symboltable.ISymbol;

/**
 * The traced symbol specializes the target symbol,
 * i.e., the target is the more general symbol.
 * As a generalization in UML,
 * the relation points from the specific symbol to the general one.
 * The specific symbol has the properties of the general one
 * and may be used wherever the general one is expected,
 * e.g., a use case specializing another use case.
 * <p>
 * Unlike a {@link RefinementRelation},
 * which relates a symbol to a more abstract version of it
 * from an earlier development step,
 * a generalization relates symbols of the same development step.
 */
public class GeneralizationRelation extends SymbolRelation {

  public static final String KIND = "de.monticore.tracing.relation.GeneralizationRelation";

  public GeneralizationRelation(ISymbol target) {
    super(KIND, target);
  }
}
