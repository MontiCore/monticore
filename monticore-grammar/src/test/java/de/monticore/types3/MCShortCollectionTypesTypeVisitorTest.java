/* (c) https://github.com/MontiCore/monticore */
package de.monticore.types3;

import de.monticore.expressions.combineexpressionswithliterals.CombineExpressionsWithLiteralsMill;
import de.monticore.types.mcbasictypes._ast.ASTMCType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MCShortCollectionTypesTypeVisitorTest
    extends AbstractTypeVisitorTest {

  /**
   * T? has the same type as Optional<T>
   */
  @ParameterizedTest
  @CsvSource(delimiter = ';', value = {
      "Person?;            Optional<Person>",
      "int?;               Optional<int>",
      "List<Person>?;      Optional<List<Person>>",
      "Person??;           Optional<Optional<Person>>",
      "Optional<Person>?;  Optional<Optional<Person>>",
      "Optional<Person?>;  Optional<Optional<Person>>",
      "Person?[];          Optional<Person>[]",
      "Person[]?;          Optional<Person[]>",
      "Person | Student?;  Person | Optional<Student>",
      "(Person | Student)?; Optional<Person | Student>",
  })
  public void symTypeFromAST_TestSameAsLongNotation(
      String shortType, String longType) {
    checkType(shortType, getTypeOfMCType(longType).printFullName());
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "Person?",
      "Person??",
      "List<Person>?",
      "Person?[]",
      "Person[]?",
      "Person|Student?",
      "(Person|Student)?",
  })
  public void testPrettyPrintRoundTrip(String typeStr) {
    ASTMCType ast = parseMCType(typeStr);
    String printed = CombineExpressionsWithLiteralsMill.prettyPrint(ast, false).trim();
    assertEquals(typeStr, printed);
    assertTrue(ast.deepEquals(parseMCType(printed)));
  }

  @Test
  public void symTypeFromAST_TestUnknownInnerType() {
    checkErrorMCType("DoesNotExist?", "0xA0324");
  }

}
