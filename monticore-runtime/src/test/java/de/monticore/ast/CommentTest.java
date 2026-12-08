/* (c) https://github.com/MontiCore/monticore */
package de.monticore.ast;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CommentTest {

  @Test
  public void testTextWithoutDelimiters() {
    assertEquals("A door.\nIt opens.",
      new Comment("/**\n   * A door.\n   * It opens.\n   */").getTextWithoutDelimiters());
    assertEquals("A door.", new Comment("/* A door. */").getTextWithoutDelimiters());
    assertEquals("A door.", new Comment("// A door.").getTextWithoutDelimiters());
    assertEquals("A door.\nIt opens.",
      new Comment("/*\n A door.\n It opens.\n*/").getTextWithoutDelimiters());
    assertEquals("", new Comment("/** */").getTextWithoutDelimiters());
    assertEquals("", new Comment("//").getTextWithoutDelimiters());
  }
}
