/* (c) https://github.com/MontiCore/monticore */
package de.monticore.tracing.relation;

import de.monticore.symboltable.ISymbol;

/**
 * A relation read from a trace file
 * whose kind is unknown to the reader,
 * i.e., not registered with the {@link de.monticore.tracing.TraceDeSer},
 * e.g., a relation added by a language the reader does not depend on.
 * It keeps the kind it was read with,
 * so that it is written back unchanged.
 */
public class UnknownRelation extends SymbolRelation {

  /**
   * @param kind   identifies the type of the relation, see {@link #getKind()}
   * @param target the related symbol
   */
  public UnknownRelation(String kind, ISymbol target) {
    super(kind, target);
  }
}
