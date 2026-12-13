/* (c) https://github.com/MontiCore/monticore */
package de.monticore.grammar.symboltable;

import de.monticore.leftrecursivemarkerinterface.LeftRecursiveMarkerInterfaceMill;
import de.monticore.leftrecursivemarkerinterface._ast.ASTNameExpression;
import de.monticore.leftrecursivemarkerinterface._ast.ASTPlus;
import de.monticore.leftrecursivemarkerinterface._ast.ASTXRule;
import de.monticore.runtime.junit.TestWithMCLanguage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;


/**
 * Test the correct parsing of the LeftRecursiveMarkerInterface grammar of the
 * {@link LeftRecursionTest}.
 */
@TestWithMCLanguage(LeftRecursiveMarkerInterfaceMill.class)
public class LeftRecursionParseTest {

  @Test
  public void toTestParseName() throws Exception {
    Assertions.assertInstanceOf(ASTNameExpression.class, LeftRecursiveMarkerInterfaceMill.parser().parse_StringExpression("x").orElseThrow());
  }

  @Test
  public void toTestParsePlus() throws Exception {
    Assertions.assertInstanceOf(ASTPlus.class, LeftRecursiveMarkerInterfaceMill.parser().parse_StringExpression("x+y").orElseThrow());
    Assertions.assertInstanceOf(ASTPlus.class, LeftRecursiveMarkerInterfaceMill.parser().parse_StringSubPart("x+y").orElseThrow());
    Assertions.assertInstanceOf(ASTPlus.class, LeftRecursiveMarkerInterfaceMill.parser().parse_StringPart("x+y").orElseThrow());
    Assertions.assertInstanceOf(ASTXRule.class, LeftRecursiveMarkerInterfaceMill.parser().parse_String("x+y").orElseThrow());
    Assertions.assertInstanceOf(ASTPlus.class, LeftRecursiveMarkerInterfaceMill.parser().parse_String("x+y").orElseThrow().getPart(0));
  }

}
