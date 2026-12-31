/* (c) https://github.com/MontiCore/monticore */

package mc.feature.comments;

import de.monticore.runtime.junit.TestWithMCLanguage;
import mc.feature.comments.commenttest.CommentTestMill;
import mc.feature.comments.commenttest._ast.ASTD;
import mc.feature.comments.commenttest._ast.ASTStart;
import mc.feature.comments.commenttest._parser.CommentTestParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@TestWithMCLanguage(CommentTestMill.class)
public class CommentsTest {

  /**
   * This Test tests if the comments are assigned correctly. 
   * 
   * @throws IOException 
   */
  @Test
  public void testComment() throws IOException {
    CommentTestParser p = CommentTestMill.parser();
    java.util.Optional<ASTStart> optAst =  p.parse_StringStart("start /* comment 1 */ test a // comment 2 \n test b");
    assertTrue(optAst.isPresent());
    ASTStart ast = optAst.get();
    assertFalse(p.hasErrors());
    assertEquals(1, ast.getAList().size());
    assertEquals(1, ast.getBList().size());
    assertEquals(1, ast.getAList().getFirst().get_PreCommentList().size());
    assertEquals(1, ast.getAList().getFirst().get_PostCommentList().size());
    assertEquals(0, ast.getBList().getFirst().get_PreCommentList().size());
  }

  /**
   * D extends A and is thus visited before the Bs, although it is behind them
   */
  @Test
  public void testCommentOfExtendingProduction() throws IOException {
    CommentTestParser p = CommentTestMill.parser();
    Optional<ASTStart> ast = p.parse_StringStart("""
        start
        test b
        /* of b */ test b
        /* of d */ test d
        """);
    assertTrue(ast.isPresent());
    assertFalse(p.hasErrors());
    assertInstanceOf(ASTD.class, ast.get().getA(0));

    assertEquals(1, ast.get().getB(1).get_PreCommentList().size());
    assertEquals("/* of b */", ast.get().getB(1).get_PreComment(0).getText());
    assertEquals(1, ast.get().getA(0).get_PreCommentList().size());
    assertEquals("/* of d */", ast.get().getA(0).get_PreComment(0).getText());
  }
}
