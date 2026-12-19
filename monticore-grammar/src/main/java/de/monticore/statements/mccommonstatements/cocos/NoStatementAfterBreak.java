// (c) https://github.com/MontiCore/monticore
package de.monticore.statements.mccommonstatements.cocos;

import com.google.common.base.Preconditions;
import de.monticore.ast.ASTNode;
import de.monticore.ast.util.ParentNodeTracker;
import de.monticore.statements.mccommonstatements._ast.ASTBreakStatement;
import de.monticore.statements.mccommonstatements._cocos.MCCommonStatementsASTBreakStatementCoCo;
import de.monticore.statements.mcstatementsbasis.MCStatementsBasisMill;
import de.monticore.statements.mcstatementsbasis._ast.ASTMCBlockStatement;
import de.monticore.statements.util.MCStatementsBasisRelations;
import de.se_rwth.commons.logging.Log;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

/**
 * This CoCo checks for unreachable statements after {@code break} statements and
 * logs an error if it finds any. <br>
 * {@code continue} and labelled {@code break} statements are handled by
 * {@link de.monticore.statements.mclowlevelstatements.cocos.NoStatementAfterContinueOrLabelledBreak}.
 */
public class NoStatementAfterBreak implements MCCommonStatementsASTBreakStatementCoCo {
  protected ParentNodeTracker tracker;

  public NoStatementAfterBreak(ParentNodeTracker tracker) {
    this.tracker = Preconditions.checkNotNull(tracker);
  }

  @Override
  public void check(ASTBreakStatement node) {
    Optional<ASTNode> parentNode = tracker.getCurrentParentNode();
    if (parentNode.isEmpty()) {
      Log.error(String.format("Did not expect %s as top-most node",
          MCStatementsBasisMill.prettyPrint(node, false))
      );
    }
    else {
      checkForUnreachableStatements(node, parentNode.get());
    }
  }

  /**
   * Gets the list of statements inside a parent node that appear after this node and
   * logs an error if it finds any.
   * @param thisNode The node of the break statement
   * @param parentNode The parent node of {@code thisNode}
   */
  protected void checkForUnreachableStatements(ASTBreakStatement thisNode, ASTNode parentNode) {
    List<ASTMCBlockStatement> statements = MCStatementsBasisRelations.getStatementList(parentNode);
    List<ASTMCBlockStatement> unreachableStmts = new LinkedList<>();

    for (ASTMCBlockStatement statement : statements.reversed()) {
      if (statement == thisNode) {
        break;
      }
      unreachableStmts.addFirst(statement);
    }
    if (!unreachableStmts.isEmpty()) {
      String plural = unreachableStmts.size() > 1 ? "s" : "";
      Log.error(
          String.format("0xE0003 Unreachable statement%s after %s", plural,
              MCStatementsBasisMill.prettyPrint(thisNode, false)
          ),
          thisNode.get_SourcePositionStart(),
          unreachableStmts.getLast().get_SourcePositionEnd()
      );
    }
  }

}
