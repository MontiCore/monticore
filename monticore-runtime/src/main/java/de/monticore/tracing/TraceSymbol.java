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
import java.util.Optional;

/**
 * A symbol as read from a trace file. It records the symbol's kind, name,
 * full name, and package, but not the symbol itself, so that traces can be
 * read without the symbol's language. It has no AST and no enclosing scope.
 * <p>
 * Two trace symbols are equal if they have the same kind and full name.
 */
public final class TraceSymbol implements ISymbol {

  protected final String kind;
  protected final String name;
  protected final String fullName;
  protected final String packageName;

  /**
   * @param kind        the symbol kind, e.g.,
   *                    {@code de.monticore.symbols.compsymbols._symboltable.ComponentTypeSymbol}
   * @param name        the simple name
   * @param fullName    the full name
   * @param packageName the package name, empty for the default package
   */
  public TraceSymbol(String kind, String name, String fullName, String packageName) {
    this.kind = Preconditions.checkNotNull(kind);
    this.name = Preconditions.checkNotNull(name);
    this.fullName = Preconditions.checkNotNull(fullName);
    this.packageName = Preconditions.checkNotNull(packageName);
  }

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

  @Override
  public void setAccessModifier(AccessModifier accessModifier) {
    // trace symbols are immutable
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

  @Override
  public boolean equals(Object other) {
    return other instanceof TraceSymbol symbol
      && kind.equals(symbol.kind)
      && fullName.equals(symbol.fullName);
  }

  @Override
  public int hashCode() {
    return 31 * kind.hashCode() + fullName.hashCode();
  }

  @Override
  public String toString() {
    return kind + " " + fullName;
  }
}
