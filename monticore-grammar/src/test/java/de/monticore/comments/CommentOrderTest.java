// (c) https://github.com/MontiCore/monticore
package de.monticore.comments;

import de.monticore.ast.ASTNode;
import de.monticore.ast.Comment;
import de.monticore.grammar.grammar._ast.ASTMCGrammar;
import de.monticore.grammar.grammar_withconcepts.Grammar_WithConceptsMill;
import de.monticore.grammar.grammar_withconcepts._parser.Grammar_WithConceptsParser;
import de.monticore.runtime.junit.TestWithMCLanguage;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * A comment belongs to the element directly after it. This must also hold if elements of different
 * kinds alternate, e.g. the productions of a grammar: They are stored in one list per kind, so the
 * order of these lists differs from the order in the model.
 */
@TestWithMCLanguage(Grammar_WithConceptsMill.class)
public class CommentOrderTest {

  @Test
  public void testCommentsOfDifferentElements() throws IOException {
    Grammar_WithConceptsParser parser = Grammar_WithConceptsMill.parser();
    Optional<ASTMCGrammar> ast = parser.parse("target/resources/test/de/monticore/comments/CommentOrder.mc4");
    assertTrue(ast.isPresent());
    assertFalse(parser.hasErrors());

    assertAll(
        () -> assertPreComment("/** about X */", ast.get().getExternalProd(0)),
        () -> assertPreComment("/** about I */", ast.get().getInterfaceProd(0)),
        () -> assertPreComment("/** about C */", ast.get().getClassProd(0)));
  }

  private static void assertPreComment(String expected, ASTNode node) {
    assertEquals(List.of(expected), node.get_PreCommentList().stream().map(Comment::getText).toList(),
        "Comments of " + node.getClass().getSimpleName());
  }
}
