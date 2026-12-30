/* (c) https://github.com/MontiCore/monticore */
package de.monticore.tracing.relation;

import de.monticore.symboltable.ISymbol;

/**
 * The traced symbol uses the target symbol,
 * e.g., a component type uses the type of each of its subcomponents,
 * and a use case uses the use cases it includes.
 */
public class UsageRelation extends SymbolRelation {

  public static final String KIND = "de.monticore.tracing.relation.UsageRelation";

  public UsageRelation(ISymbol target) {
    super(KIND, target);
  }
}
