/* (c) https://github.com/MontiCore/monticore */
package de.monticore.tracing.relation;

import com.google.common.base.Preconditions;
import de.monticore.symboltable.ISymbol;

import java.util.Objects;

/**
 * Relates the traced symbol to another symbol, the target.
 * A symbol related to several symbols has one relation per target.
 * <p>
 * Each type of relation, e.g., refinement, has a subclass,
 * and a string identifying it, its kind, e.g., {@link RefinementRelation#KIND}.
 * Relations are immutable.
 */
public abstract class SymbolRelation {

  /**
   * Identifies the type of the relation.
   * Trace files store the kind,
   * so that a relation is read as an instance of the class it was written from,
   * see {@link de.monticore.tracing.TraceDeSer#registerRelationKind}.
   * Hence, the kind must be unique:
   * by convention, it is the full name of the relation's class.
   */
  protected final String kind;

  protected final ISymbol target;

  /**
   * @param kind   identifies the type of the relation, see {@link #getKind()}
   * @param target the related symbol
   */
  public SymbolRelation(String kind, ISymbol target) {
    Preconditions.checkNotNull(kind);
    Preconditions.checkArgument(!kind.isBlank(), "Relation kind must not be blank.");
    this.kind = kind;
    this.target = Preconditions.checkNotNull(target);
  }

  /**
   * @return the string identifying the type of the relation,
   * e.g., {@link RefinementRelation#KIND}
   */
  public String getKind() {
    return kind;
  }

  /**
   * @return the related symbol
   */
  public ISymbol getTarget() {
    return target;
  }

  /**
   * Two relations are equal if they have the same kind
   * and their targets have the same full name.
   * Targets are compared by full name, not as objects,
   * so that a relation read from a trace file
   * equals the relation it was written from.
   * As a consequence, relations of the same kind
   * to symbols of different kinds with the same full name are equal.
   */
  @Override
  public boolean equals(Object other) {
    return other instanceof SymbolRelation relation
      && kind.equals(relation.kind)
      && target.getFullName().equals(relation.target.getFullName());
  }

  @Override
  public int hashCode() {
    return Objects.hash(kind, target.getFullName());
  }

  @Override
  public String toString() {
    return kind + " " + target.getFullName();
  }
}
