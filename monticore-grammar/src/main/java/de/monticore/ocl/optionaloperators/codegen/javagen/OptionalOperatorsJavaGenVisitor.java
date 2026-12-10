// (c) https://github.com/MontiCore/monticore
package de.monticore.ocl.optionaloperators.codegen.javagen;

import com.google.common.base.Preconditions;
import de.monticore.ast.ASTNode;
import de.monticore.codegen.CodeGenOperationPrinter;
import de.monticore.codegen.CodeGenPrintAction;
import de.monticore.codegen.javagen.JavaGenVisitorState;
import de.monticore.codegen.util.Node2Name;
import de.monticore.expressions.expressionsbasis._ast.ASTExpression;
import de.monticore.ocl.optionaloperators._ast.ASTOptionalEmptyExpression;
import de.monticore.ocl.optionaloperators._ast.ASTOptionalEqualsExpression;
import de.monticore.ocl.optionaloperators._ast.ASTOptionalExpressionPrefix;
import de.monticore.ocl.optionaloperators._ast.ASTOptionalGreaterEqualExpression;
import de.monticore.ocl.optionaloperators._ast.ASTOptionalGreaterThanExpression;
import de.monticore.ocl.optionaloperators._ast.ASTOptionalLessEqualExpression;
import de.monticore.ocl.optionaloperators._ast.ASTOptionalLessThanExpression;
import de.monticore.ocl.optionaloperators._ast.ASTOptionalNotEqualsExpression;
import de.monticore.ocl.optionaloperators._ast.ASTOptionalNotSimilarExpression;
import de.monticore.ocl.optionaloperators._ast.ASTOptionalSimilarExpression;
import de.monticore.ocl.optionaloperators._visitor.OptionalOperatorsInheritanceHandler;
import de.monticore.prettyprint.IndentPrinter;
import de.monticore.types.check.SymTypeExpression;

import static de.monticore.codegen.CodeGenSymTypeExpressionConverter.printConverted;
import static de.monticore.codegen.javagen.SymTypeExpression2JavaConverter.getBoxedJavaTypePrint;
import static de.monticore.codegen.javagen.SymTypeExpression2JavaConverter.getJavaTypePrint;
import static de.monticore.types.mccollectiontypes.types3.MCCollectionSymTypeRelations.getCollectionElementType;
import static de.monticore.types.mccollectiontypes.types3.MCCollectionSymTypeRelations.isOptional;
import static de.monticore.types3.SymTypeRelations.box;
import static de.monticore.types3.SymTypeRelations.normalize;
import static de.monticore.types3.TypeCheck3.typeOf;

/**
 * Provides Java code generations for OptionalOperators.
 * <p>
 * The Optional is bound to a pattern variable, e.g.,
 * {@code opt ?< 3} is printed as
 * {@code ((opt) instanceof Optional<Integer> o && o.isPresent() && (o.get() < 3))}.
 * Thus, the Optional is evaluated exactly once,
 * the right operand is only evaluated if required,
 * and no lambda (requiring effectively final variables) is used.
 */
public class OptionalOperatorsJavaGenVisitor
    extends OptionalOperatorsInheritanceHandler {

  protected JavaGenVisitorState state;

  public IndentPrinter getPrinter() {
    return state.getPrinter();
  }

  public OptionalOperatorsJavaGenVisitor(JavaGenVisitorState state) {
    this.state = Preconditions.checkNotNull(state);
  }

  @Override
  public void traverse(ASTOptionalEmptyExpression node) {
    SymTypeExpression optType = normalize(typeOf(node));
    getPrinter().print("java.util.Optional.<");
    getPrinter().print(getBoxedJavaTypePrint(getCollectionElementType(optType)));
    getPrinter().print(">empty()");
  }

  @Override
  public void traverse(ASTOptionalExpressionPrefix node) {
    SymTypeExpression exprType = normalize(typeOf(node));
    SymTypeExpression optType = normalize(typeOf(node.getLeft()));
    SymTypeExpression rightType = normalize(typeOf(node.getRight()));
    String optVarName = getOptionalVarName(node);

    // (opt instanceof Optional<T> o && o.isPresent() ? (o.get()) : (right))
    state.startParentheses();
    printIsPresent(node.getLeft(), optType, optVarName);
    getPrinter().print(" ? ");
    state.startParentheses();
    printConverted(
        getPrinter(),
        exprType,
        getCollectionElementType(optType),
        p -> printOptionalValue(p, optType, optVarName)
    );
    state.endParentheses();
    getPrinter().print(" : ");
    state.startParentheses();
    printConverted(
        getPrinter(),
        exprType,
        rightType,
        p -> node.getRight().accept(getTraverser())
    );
    state.endParentheses();
    state.endParentheses();
  }

  @Override
  public void traverse(ASTOptionalLessEqualExpression node) {
    printOptionalOperation(node, node.getLeft(), node.getRight(),
        CodeGenOperationPrinter::printLessEqual
    );
  }

  @Override
  public void traverse(ASTOptionalGreaterEqualExpression node) {
    printOptionalOperation(node, node.getLeft(), node.getRight(),
        CodeGenOperationPrinter::printGreaterEqual
    );
  }

  @Override
  public void traverse(ASTOptionalLessThanExpression node) {
    printOptionalOperation(node, node.getLeft(), node.getRight(),
        CodeGenOperationPrinter::printLessThan
    );
  }

  @Override
  public void traverse(ASTOptionalGreaterThanExpression node) {
    printOptionalOperation(node, node.getLeft(), node.getRight(),
        CodeGenOperationPrinter::printGreaterThan
    );
  }

  @Override
  public void traverse(ASTOptionalEqualsExpression node) {
    printOptionalOperation(node, node.getLeft(), node.getRight(),
        CodeGenOperationPrinter::printEquals
    );
  }

  @Override
  public void traverse(ASTOptionalNotEqualsExpression node) {
    printOptionalOperation(node, node.getLeft(), node.getRight(),
        CodeGenOperationPrinter::printNotEquals
    );
  }

  @Override
  public void traverse(ASTOptionalSimilarExpression node) {
    printOptionalSimilarity(node, node.getLeft(), node.getRight(), false);
  }

  @Override
  public void traverse(ASTOptionalNotSimilarExpression node) {
    printOptionalSimilarity(node, node.getLeft(), node.getRight(), true);
  }

  /**
   * prints {@code opt OP right} as
   * {@code (opt instanceof Optional<T> o && o.isPresent() && (o.get() OP right))}
   */
  protected void printOptionalOperation(
      ASTExpression node,
      ASTExpression optExpr,
      ASTExpression rightExpr,
      BinaryOperationPrinter operationPrinter
  ) {
    SymTypeExpression exprType = normalize(typeOf(node));
    SymTypeExpression optType = normalize(typeOf(optExpr));
    SymTypeExpression rightType = normalize(typeOf(rightExpr));
    String optVarName = getOptionalVarName(node);

    state.startParentheses();
    printIsPresent(optExpr, optType, optVarName);
    getPrinter().print(" && ");
    state.startParentheses();
    operationPrinter.print(
        getPrinter(),
        exprType,
        getCollectionElementType(optType),
        rightType,
        p -> printOptionalValue(p, optType, optVarName),
        p -> rightExpr.accept(getTraverser())
    );
    state.endParentheses();
    state.endParentheses();
  }

  /**
   * prints {@code opt ?~~ right} as
   * {@code (opt instanceof Optional<T> o && o.isPresent() && Objects.equals(o.get(), right))}.
   * As the values are boxed, they are only equal if they have the same type.
   */
  protected void printOptionalSimilarity(
      ASTExpression node,
      ASTExpression optExpr,
      ASTExpression rightExpr,
      boolean negated
  ) {
    SymTypeExpression optType = normalize(typeOf(optExpr));
    String optVarName = getOptionalVarName(node);

    state.startParentheses();
    printIsPresent(optExpr, optType, optVarName);
    getPrinter().print(" && ");
    if (negated) {
      getPrinter().print("!");
    }
    getPrinter().print("java.util.Objects.equals(");
    getPrinter().print(optVarName);
    getPrinter().print(".get(), ");
    rightExpr.accept(getTraverser());
    getPrinter().print(")");
    state.endParentheses();
  }

  // Helper

  /**
   * prints {@code (opt) instanceof Optional<T> o && o.isPresent()},
   * binding the Optional to a (pattern) variable.
   */
  protected void printIsPresent(
      ASTExpression optExpr,
      SymTypeExpression optType,
      String optVarName
  ) {
    Preconditions.checkState(isOptional(optType));
    state.startParentheses();
    optExpr.accept(getTraverser());
    state.endParentheses();
    getPrinter().print(" instanceof ");
    getPrinter().print(getJavaTypePrint(optType));
    getPrinter().print(" ");
    getPrinter().print(optVarName);
    getPrinter().print(" && ");
    getPrinter().print(optVarName);
    getPrinter().print(".isPresent()");
  }

  /**
   * prints the value of the Optional bound by {@link #printIsPresent},
   * as an expression of the Optional's element type (e.g., unboxed).
   */
  protected void printOptionalValue(
      IndentPrinter printer,
      SymTypeExpression optType,
      String optVarName
  ) {
    SymTypeExpression elemType = getCollectionElementType(optType);
    CodeGenPrintAction printGet = p -> p.print(optVarName + ".get()");
    if (elemType.isPrimitive()) {
      printConverted(printer, elemType, box(elemType), printGet);
    }
    else {
      printGet.print(printer);
    }
  }

  /**
   * @return the name of the (pattern) variable the Optional is bound to
   */
  protected String getOptionalVarName(ASTNode node) {
    return "var_" + Node2Name.getName(node);
  }

  /**
   * a binary operation printer of {@link CodeGenOperationPrinter},
   * e.g., {@link CodeGenOperationPrinter#printLessThan}
   */
  @FunctionalInterface
  protected interface BinaryOperationPrinter {
    void print(
        IndentPrinter printer, SymTypeExpression resultType,
        SymTypeExpression leftType, SymTypeExpression rightType,
        CodeGenPrintAction leftExprPrintAction,
        CodeGenPrintAction rightExprPrintAction
    );
  }

}
