/* (c) https://github.com/MontiCore/monticore */
package de.monticore.tracing;

import com.google.common.base.Preconditions;
import de.monticore.ast.ASTNode;
import de.monticore.symboltable.IScope;
import de.monticore.symboltable.ISymbol;
import de.monticore.symboltable.modifiers.AccessModifier;
import de.monticore.symboltable.stereotypes.IStereotypeReference;
import de.monticore.values.MCValue;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Stands for a symbol read from a trace file.
 * It records what a trace file stores of the symbol:
 * its kind, name, full name, and package name.
 * Thus, traces can be read without the symbol's language.
 * <p>
 * It implements {@link ISymbol},
 * so that traces read from a file and traces of a language's symbols
 * are handled alike, e.g., when merging them, or by generators reading traces.
 * It supports the name queries of a symbol only:
 * it has no AST node, no enclosing scope, and no stereotypes,
 * and its access modifier is always the default one.
 * Hence, it cannot be used, e.g., for resolving.
 */
public final class TraceSymbol implements ISymbol {

  protected final String kind;
  protected final String name;
  protected final String fullName;
  protected final String packageName;

  /**
   * @param kind        the kind of the symbol,
   *                    as its language serializes it in symbol tables, e.g.,
   *                    {@code de.monticore.symbols.compsymbols._symboltable.ComponentTypeSymbol}
   * @param name        the simple name
   * @param fullName    the full name.
   *                    It is stored, as it is not always the package name followed by the name,
   *                    e.g., the full name of a use case {@code UC} in component {@code a.B}
   *                    is {@code a.B.UC}, while its package name is {@code a}.
   * @param packageName the package name, empty for the default package
   */
  public TraceSymbol(String kind, String name, String fullName, String packageName) {
    this.kind = Preconditions.checkNotNull(kind);
    this.name = Preconditions.checkNotNull(name);
    this.fullName = Preconditions.checkNotNull(fullName);
    this.packageName = Preconditions.checkNotNull(packageName);
  }

  /**
   * @return the kind of the symbol, as its language serializes it in symbol tables
   */
  public String getKind() {
    return kind;
  }

  @Override
  public String getName() {
    return name;
  }

  @Override
  public String getFullName() {
    return fullName;
  }

  @Override
  public String getPackageName() {
    return packageName;
  }

  @Override
  public IScope getEnclosingScope() {
    return null;
  }

  /**
   * Does nothing: the access modifier of a trace symbol is always the default one.
   */
  @Override
  public void setAccessModifier(AccessModifier accessModifier) {
    // a trace file does not store access modifiers
  }

  @Override
  public Map<IStereotypeReference, Optional<MCValue>> getStereoinfo() {
    return Collections.emptyMap();
  }

  @Override
  public boolean isPresentAstNode() {
    return false;
  }

  @Override
  public ASTNode getAstNode() {
    throw new IllegalStateException(
      "Trace symbol '" + fullName + "' has no AST node.");
  }

  /**
   * Two trace symbols are equal if they have the same kind and full name,
   * as they then stand for the same symbol.
   * Hence, the same symbol read from different trace files
   * results in equal trace symbols.
   */
  @Override
  public boolean equals(Object other) {
    return other instanceof TraceSymbol symbol
      && kind.equals(symbol.kind)
      && fullName.equals(symbol.fullName);
  }

  @Override
  public int hashCode() {
    return Objects.hash(kind, fullName);
  }

  @Override
  public String toString() {
    return fullName + " : " + kind;
  }
}
