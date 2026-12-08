/* (c) https://github.com/MontiCore/monticore */
package de.monticore.tracing.relation;

import de.monticore.symboltable.ISymbol;

import java.util.Collection;

/**
 * A relation of a kind without a dedicated subclass, e.g., a relation of an
 * unknown kind read from a trace file.
 */
public class GenericRelation extends SymbolRelation {

  /**
   * @param kind    the kind of the relation
   * @param targets the related symbols, not empty
   */
  public GenericRelation(String kind, Collection<? extends ISymbol> targets) {
    super(kind, targets);
  }
}
