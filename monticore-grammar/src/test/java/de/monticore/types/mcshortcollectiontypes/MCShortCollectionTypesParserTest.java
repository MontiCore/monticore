/* (c) https://github.com/MontiCore/monticore */
package de.monticore.types.mcshortcollectiontypes;

import de.monticore.expressions.commonexpressions._ast.ASTBracketExpression;
import de.monticore.expressions.commonexpressions._ast.ASTConditionalExpression;
import de.monticore.expressions.expressionsbasis._ast.ASTExpression;
import de.monticore.expressions.uglyexpressions._ast.ASTInstanceofExpression;
import de.monticore.expressions.uglyexpressions._ast.ASTTypeCastExpression;
import de.monticore.ocl.optionaloperators._ast.ASTOptionalExpressionPrefix;
import de.monticore.runtime.junit.MCAssertions;
import de.monticore.runtime.junit.TestWithMCLanguage;
import de.monticore.statements.mccommonstatements._ast.ASTExpressionStatement;
import de.monticore.statements.mcvardeclarationstatements._ast.ASTLocalVariableDeclarationStatement;
import de.monticore.statements.mcvardeclarationstatements._ast.ASTSimpleInit;
import de.monticore.statements.mcvardeclarationstatements._ast.ASTVariableDeclarator;
import de.monticore.tests.expressionsandstatements.ExpressionsAndStatementsMill;
import de.monticore.tests.expressionsandstatements._ast.ASTBehaviorInput;
import de.monticore.tests.expressionsandstatements._parser.ExpressionsAndStatementsParser;
import de.monticore.types.mcshortcollectiontypes._ast.ASTMCShortOptionalType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests that T? can be combined with other uses of "?",
 * e.g., the conditional expression c ? a : b,
 * the Elvis operator, casts, and instanceof.
 */
@TestWithMCLanguage(ExpressionsAndStatementsMill.class)
public class MCShortCollectionTypesParserTest {

  @Test
  public void testDeclarationWithConditionalInit() throws IOException {
    // a? b = (c ? d : e);
    ASTLocalVariableDeclarationStatement decl = assertInstanceOf(
        ASTLocalVariableDeclarationStatement.class,
        parse("a? b = c ? d : e;")
    );
    assertInstanceOf(ASTMCShortOptionalType.class,
        decl.getLocalVariableDeclaration().getMCType());
    ASTVariableDeclarator declarator =
        decl.getLocalVariableDeclaration().getVariableDeclarator(0);
    assertEquals("b", declarator.getDeclarator().getName());
    ASTSimpleInit init =
        assertInstanceOf(ASTSimpleInit.class, declarator.getVariableInit());
    assertInstanceOf(ASTConditionalExpression.class, init.getExpression());
  }

  @Test
  public void testConditionalExpressionStatement() throws IOException {
    ASTExpressionStatement stmt = assertInstanceOf(
        ASTExpressionStatement.class,
        parse("a ? b : c;")
    );
    assertInstanceOf(ASTConditionalExpression.class, stmt.getExpression());
  }

  @Test
  public void testCastToShortOptional() throws IOException {
    ASTTypeCastExpression cast = assertInstanceOf(
        ASTTypeCastExpression.class, parseExpr("(a?) b"));
    assertInstanceOf(ASTMCShortOptionalType.class, cast.getMCType());
  }

  @Test
  public void testBracketedConditionalIsNoCast() throws IOException {
    ASTBracketExpression bracket = assertInstanceOf(
        ASTBracketExpression.class, parseExpr("(a ? b : c)"));
    assertInstanceOf(ASTConditionalExpression.class, bracket.getExpression());
  }

  @Test
  public void testConditionalOnBracketIsNoCast() throws IOException {
    ASTConditionalExpression cond = assertInstanceOf(
        ASTConditionalExpression.class, parseExpr("(a) ? b : c"));
    assertInstanceOf(ASTBracketExpression.class, cond.getCondition());
  }

  @Test
  public void testCastWithinConditional() throws IOException {
    // ((a?) b) ? c : d
    ASTConditionalExpression cond = assertInstanceOf(
        ASTConditionalExpression.class, parseExpr("(a?) b ? c : d"));
    ASTTypeCastExpression cast =
        assertInstanceOf(ASTTypeCastExpression.class, cond.getCondition());
    assertInstanceOf(ASTMCShortOptionalType.class, cast.getMCType());
  }

  @Test
  public void testElvisIsNoShortOptional() throws IOException {
    ASTBracketExpression bracket = assertInstanceOf(
        ASTBracketExpression.class, parseExpr("(a ?: b)"));
    assertInstanceOf(ASTOptionalExpressionPrefix.class, bracket.getExpression());
  }

  @Test
  public void testInstanceofWithinConditional() throws IOException {
    // (x instanceof a) ? b : c
    ASTConditionalExpression cond = assertInstanceOf(
        ASTConditionalExpression.class, parseExpr("x instanceof a ? b : c"));
    ASTInstanceofExpression instOf =
        assertInstanceOf(ASTInstanceofExpression.class, cond.getCondition());
    assertFalse(instOf.getMCType() instanceof ASTMCShortOptionalType);
  }

  @Test
  public void testInstanceofShortOptionalWithinConditional()
      throws IOException {
    // (x instanceof a?) ? b : c
    ASTConditionalExpression cond = assertInstanceOf(
        ASTConditionalExpression.class, parseExpr("x instanceof a? ? b : c"));
    ASTInstanceofExpression instOf =
        assertInstanceOf(ASTInstanceofExpression.class, cond.getCondition());
    assertInstanceOf(ASTMCShortOptionalType.class, instOf.getMCType());
  }

  @ParameterizedTest
  @ValueSource(strings = {"(a) b;", "(a?) b;"})
  public void testBracketTypeStatementIsDeclaration(String model)
      throws IOException {
    // as a statement, "(T) b;" declares b with the bracketed type (T)
    // (MCStructuralTypes); this is independent of T?
    assertInstanceOf(ASTLocalVariableDeclarationStatement.class, parse(model));
  }

  protected ASTExpression parseExpr(String model) throws IOException {
    ExpressionsAndStatementsParser parser = ExpressionsAndStatementsMill.parser();
    Optional<ASTExpression> ast = parser.parse_StringExpression(model);
    MCAssertions.assertNoFindings();
    assertFalse(parser.hasErrors());
    assertTrue(ast.isPresent());
    return ast.get();
  }

  protected Object parse(String model) throws IOException {
    ExpressionsAndStatementsParser parser = ExpressionsAndStatementsMill.parser();
    Optional<ASTBehaviorInput> ast = parser.parse_String(model);
    MCAssertions.assertNoFindings();
    assertFalse(parser.hasErrors());
    assertTrue(ast.isPresent());
    assertEquals(1, ast.get().sizeMCBlockStatements());
    return ast.get().getMCBlockStatement(0);
  }

}
