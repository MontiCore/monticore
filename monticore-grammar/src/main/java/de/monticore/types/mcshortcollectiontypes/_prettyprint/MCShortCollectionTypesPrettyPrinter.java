/* (c) https://github.com/MontiCore/monticore */
package de.monticore.types.mcshortcollectiontypes._prettyprint;

import de.monticore.prettyprint.CommentPrettyPrinter;
import de.monticore.prettyprint.IndentPrinter;
import de.monticore.types.mcbasictypes._ast.ASTMCType;
import de.monticore.types.mcshortcollectiontypes._ast.ASTMCShortListType;
import de.monticore.types.mcshortcollectiontypes._ast.ASTMCShortOptionalType;

public class MCShortCollectionTypesPrettyPrinter
    extends MCShortCollectionTypesPrettyPrinterTOP {

  public MCShortCollectionTypesPrettyPrinter(IndentPrinter printer,
                                             boolean printComments) {
    super(printer, printComments);
  }

  /**
   * prints {@code T?} without whitespace between the type and the "?"
   * (the generated pretty printer would print {@code T ?}).
   */
  @Override
  public void handle(ASTMCShortOptionalType node) {
    handleShortType(node, node.getMCType(), "?");
  }

  /**
   * prints {@code T*} without whitespace between the type and the "*"
   * (the generated pretty printer would print {@code T *}).
   */
  @Override
  public void handle(ASTMCShortListType node) {
    handleShortType(node, node.getMCType(), "*");
  }

  /**
   * A trailing space is printed afterward (like the generated printers),
   * s.t., e.g., {@code Person? p} is not printed as {@code Person?p}.
   */
  protected void handleShortType(ASTMCType node, ASTMCType inner,
                                 String suffix) {
    if (this.isPrintComments()) {
      CommentPrettyPrinter.printPreComments(node, getPrinter());
    }

    inner.accept(getTraverser());
    // the inner type may end with a space (e.g., after names)
    getPrinter().stripTrailing();
    getPrinter().print(suffix + " ");

    if (this.isPrintComments()) {
      CommentPrettyPrinter.printPostComments(node, getPrinter());
    }
  }
}
