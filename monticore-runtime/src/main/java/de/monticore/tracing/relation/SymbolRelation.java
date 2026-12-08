/* (c) https://github.com/MontiCore/monticore */
package de.monticore.tracing.relation;

import com.google.common.base.Preconditions;
import de.monticore.symboltable.ISymbol;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Relates the traced symbol to other symbols, its targets. The kind
 * identifies the relation in trace files, e.g.,
 * {@link RefinementRelation#KIND}.
 * <p>
 * Relations are immutable. Two relations are equal if they are of the same
 * kind and have targets with the same full names. Symbols are compared by
 * full name, as, e.g., a symbol and its surrogate are different objects.
 * Relations of kinds without a dedicated subclass, e.g., relations of an
 * unknown kind read from a trace file, are {@link GenericRelation}s.
 */
public abstract class SymbolRelation {

  protected final String kind;

  protected final List<ISymbol> targets;

  /**
   * @param kind    the kind of the relation
   * @param targets the related symbols, not empty; symbols with the full name
   *                of a previous target are ignored
   */
  public SymbolRelation(String kind, Collection<? extends ISymbol> targets) {
    Preconditions.checkNotNull(kind);
    Preconditions.checkArgument(!kind.isBlank(), "Relation kind must not be blank.");
    Preconditions.checkNotNull(targets);
    Preconditions.checkArgument(!targets.isEmpty(),
      "A relation must have at least one target.");
    Set<String> fullNames = new LinkedHashSet<>();
    List<ISymbol> distinct = new ArrayList<>();
    for (ISymbol target : targets) {
      Preconditions.checkNotNull(target);
      if (fullNames.add(target.getFullName())) {
        distinct.add(target);
      }
    }
    this.kind = kind;
    this.targets = Collections.unmodifiableList(distinct);
  }

  public String getKind() {
    return kind;
  }

  /**
   * @return the related symbols in insertion order, never empty
   */
  public List<ISymbol> getTargets() {
    return targets;
  }

  protected Set<String> getTargetFullNames() {
    return targets.stream()
      .map(ISymbol::getFullName)
      .collect(Collectors.toCollection(LinkedHashSet::new));
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof SymbolRelation relation
      && kind.equals(relation.kind)
      && getTargetFullNames().equals(relation.getTargetFullNames());
  }

  @Override
  public int hashCode() {
    return 31 * kind.hashCode() + getTargetFullNames().hashCode();
  }

  @Override
  public String toString() {
    return kind + getTargetFullNames();
  }
}
