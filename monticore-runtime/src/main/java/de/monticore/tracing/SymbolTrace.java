/* (c) https://github.com/MontiCore/monticore */
package de.monticore.tracing;

import com.google.common.base.Preconditions;
import de.monticore.ast.ASTNode;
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
 * The trace of a single symbol: where the symbol is defined and how it
 * relates to other symbols.
 */
public class SymbolTrace {

  public static final String KIND = "de.monticore.tracing.SymbolTrace";

  protected final ISymbol symbol;

  protected SourcePosition artifactPosition;

  protected String documentation;

  protected final Set<SymbolRelation> relations = new LinkedHashSet<>();

  /**
   * The artifact path is set to the symbol's source position, see
   * {@link #setArtifactPath(SourcePosition)}, and the documentation to the
   * comments before the symbol's AST node, if any, see
   * {@link #setDocumentation(ASTNode)}.
   *
   * @param symbol the traced symbol
   */
  public SymbolTrace(ISymbol symbol) {
    this.symbol = Preconditions.checkNotNull(symbol);
    setArtifactPath(symbol.getSourcePosition());
    if (symbol.isPresentAstNode()) {
      setDocumentation(symbol.getAstNode());
    }
  }

  public ISymbol getSymbol() {
    return symbol;
  }

  /**
   * @return the location of the symbol's definition as
   * {@code file:line:column}, if known
   */
  public Optional<String> getArtifactPath() {
    return Optional.ofNullable(artifactPosition).map(position ->
      position.getFileName().orElseThrow()
        + ":" + position.getLine()
        + ":" + position.getColumn());
  }

  /**
   * Sets the location of the symbol's definition. A position without a file
   * name does not locate an artifact, so the artifact path becomes unknown.
   *
   * @param position the source position of the symbol's definition
   */
  public void setArtifactPath(SourcePosition position) {
    Preconditions.checkNotNull(position);
    this.artifactPosition = position.getFileName().isPresent() ? position : null;
  }

  /**
   * @return the documentation of the symbol, i.e., the text of the comments
   * before its definition, if any
   */
  public Optional<String> getDocumentation() {
    return Optional.ofNullable(documentation);
  }

  /**
   * Sets the documentation of the symbol. Blank documentation is no
   * documentation.
   */
  public void setDocumentation(String documentation) {
    Preconditions.checkNotNull(documentation);
    this.documentation = documentation.isBlank() ? null : documentation;
  }

  /**
   * Sets the documentation of the symbol to the text of the comments before
   * the AST node, without comment delimiters such as {@code /**},
   * {@code *}, and {@code //}. Several comments are separated by line breaks.
   *
   * @param node the AST node defining the symbol
   */
  public void setDocumentation(ASTNode node) {
    Preconditions.checkNotNull(node);
    setDocumentation(node.get_PreCommentList().stream()
      .map(Comment::getTextWithoutDelimiters)
      .filter(text -> !text.isBlank())
      .collect(Collectors.joining("\n")));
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
