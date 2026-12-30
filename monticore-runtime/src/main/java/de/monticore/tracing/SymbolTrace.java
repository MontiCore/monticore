/* (c) https://github.com/MontiCore/monticore */
package de.monticore.tracing;

import com.google.common.base.Preconditions;
import de.monticore.ast.Comment;
import de.monticore.symboltable.ISymbol;
import de.monticore.tracing.relation.SymbolRelation;
import de.se_rwth.commons.SourcePosition;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * The trace of a single symbol:
 * where the symbol is defined,
 * its documentation,
 * and how it relates to other symbols.
 * <p>
 * The location and the documentation are fixed when the trace is created.
 * Relations are added while tracing.
 * See {@code Tracing.md} for an overview.
 */
public class SymbolTrace {

  protected final ISymbol symbol;

  /**
   * The position of the symbol's definition.
   * The trace keeps it, instead of asking the symbol,
   * because symbols read from trace files have no position,
   * see {@link TraceSymbol}.
   * A position without a file name stands for an unknown location.
   */
  protected final SourcePosition position;

  /**
   * The position where the symbol's definition ends,
   * or null if it is unknown.
   */
  protected final SourcePosition endPosition;

  /**
   * The documentation, or null if there is none.
   */
  protected final String documentation;

  protected final Set<SymbolRelation> relations = new LinkedHashSet<>();

  /**
   * Creates the trace of a symbol of a language,
   * located at the symbol's source position.
   * The definition ends where the symbol's AST node ends, if it has one.
   * Its documentation is the text of the comments before the symbol's AST node,
   * see {@link #documentationOf(ISymbol)}.
   *
   * @param symbol the traced symbol
   */
  public SymbolTrace(ISymbol symbol) {
    this(symbol, Preconditions.checkNotNull(symbol).getSourcePosition(),
      endPositionOf(symbol), documentationOf(symbol));
  }

  /**
   * @param symbol        the traced symbol
   * @param position      the position where the symbol's definition starts;
   *                      a position without a file name stands for an unknown location
   * @param endPosition   the position where the symbol's definition ends, if known
   * @param documentation the documentation of the symbol;
   *                      blank documentation stands for none
   */
  public SymbolTrace(ISymbol symbol, SourcePosition position,
                     Optional<SourcePosition> endPosition, String documentation) {
    this.symbol = Preconditions.checkNotNull(symbol);
    this.position = Preconditions.checkNotNull(position);
    this.endPosition = Preconditions.checkNotNull(endPosition).orElse(null);
    Preconditions.checkNotNull(documentation);
    this.documentation = documentation.isBlank() ? null : documentation;
  }

  /**
   * @return the end position of the symbol's AST node;
   * empty if the symbol has no AST node, or the node has no end position
   */
  public static Optional<SourcePosition> endPositionOf(ISymbol symbol) {
    Preconditions.checkNotNull(symbol);
    return symbol.isPresentAstNode() && symbol.getAstNode().isPresent_SourcePositionEnd()
      ? Optional.of(symbol.getAstNode().get_SourcePositionEnd())
      : Optional.empty();
  }

  /**
   * @return the documentation of the symbol:
   * the text of the comments before its AST node, including their delimiters,
   * e.g., {@code //}, separated by line breaks.
   * It is empty if the symbol has no AST node or no comments before it.
   */
  public static String documentationOf(ISymbol symbol) {
    Preconditions.checkNotNull(symbol);
    if (!symbol.isPresentAstNode()) {
      return "";
    }
    return symbol.getAstNode().get_PreCommentList().stream()
      .map(Comment::getText)
      .collect(Collectors.joining("\n"));
  }

  public ISymbol getSymbol() {
    return symbol;
  }

  /**
   * @return the position where the symbol's definition starts;
   * a position without a file name stands for an unknown location
   */
  public SourcePosition getPosition() {
    return position;
  }

  /**
   * @return the position where the symbol's definition ends, if known
   */
  public Optional<SourcePosition> getEndPosition() {
    return Optional.ofNullable(endPosition);
  }

  /**
   * @return the start of the symbol's definition as {@code file:line:column},
   * if known
   */
  public Optional<String> getArtifactPath() {
    return position.getFileName().map(file ->
      file + ":" + position.getLine() + ":" + position.getColumn());
  }

  /**
   * @return the documentation of the symbol, if any
   */
  public Optional<String> getDocumentation() {
    return Optional.ofNullable(documentation);
  }

  /**
   * Adds the relation unless an equal relation is present already,
   * see {@link SymbolRelation#equals(Object)}.
   *
   * @return whether the relation was added
   */
  public boolean addRelation(SymbolRelation relation) {
    return relations.add(Preconditions.checkNotNull(relation));
  }

  /**
   * @return the relations in the order they were added
   */
  public Set<SymbolRelation> getRelations() {
    return Collections.unmodifiableSet(relations);
  }

  /**
   * @param kind identifies the type of relation, e.g., {@code RefinementRelation.KIND}
   * @return the relations of the given kind in the order they were added
   */
  public Set<SymbolRelation> getRelations(String kind) {
    Preconditions.checkNotNull(kind);
    return relations.stream()
      .filter(relation -> relation.getKind().equals(kind))
      .collect(Collectors.toCollection(LinkedHashSet::new));
  }
}
