/* (c) https://github.com/MontiCore/monticore */
package de.monticore.tracing;

import com.google.common.base.Preconditions;
import de.monticore.symboltable.ISymbol;
import de.monticore.tracing.relation.SymbolRelation;
import de.se_rwth.commons.SourcePosition;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * The trace of a single symbol: where the symbol is defined and how it
 * relates to other symbols.
 */
public class SymbolTrace {

  public static final String KIND = "de.monticore.tracing.SymbolTrace";

  protected final ISymbol symbol;

  protected String artefactPath;

  protected final Set<SymbolRelation> relations = new LinkedHashSet<>();

  /**
   * The artefact path is derived from the symbol's source position, if it
   * has a file name.
   *
   * @param symbol the traced symbol
   */
  public SymbolTrace(ISymbol symbol) {
    this.symbol = Preconditions.checkNotNull(symbol);
    this.artefactPath = artefactPathOf(symbol).orElse(null);
  }

  public ISymbol getSymbol() {
    return symbol;
  }

  /**
   * @return the location of the symbol's definition, usually
   * {@code file:line:column}, if known
   */
  public Optional<String> getArtefactPath() {
    return Optional.ofNullable(artefactPath);
  }

  public void setArtefactPath(String artefactPath) {
    this.artefactPath = Preconditions.checkNotNull(artefactPath);
  }

  /**
   * @return the symbol's source position as {@code file:line:column}, if it
   * has a file name
   */
  protected static Optional<String> artefactPathOf(ISymbol symbol) {
    SourcePosition position = symbol.getSourcePosition();
    return position.getFileName().map(fileName ->
      fileName + ":" + position.getLine() + ":" + position.getColumn());
  }

  /**
   * Adds the relation unless an equal relation is present already.
   *
   * @return whether the relation was added
   */
  public boolean addRelation(SymbolRelation relation) {
    return relations.add(Preconditions.checkNotNull(relation));
  }

  /**
   * @return the relations in insertion order
   */
  public Set<SymbolRelation> getRelations() {
    return Collections.unmodifiableSet(relations);
  }

  /**
   * @return the relations of the given kind in insertion order
   */
  public Set<SymbolRelation> getRelations(String kind) {
    Preconditions.checkNotNull(kind);
    return relations.stream()
      .filter(relation -> relation.getKind().equals(kind))
      .collect(Collectors.toCollection(LinkedHashSet::new));
  }
}
