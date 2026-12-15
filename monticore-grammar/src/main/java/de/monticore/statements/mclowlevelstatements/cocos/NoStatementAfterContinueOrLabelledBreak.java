// (c) https://github.com/MontiCore/monticore
package de.monticore.statements.mclowlevelstatements.cocos;

import com.google.common.base.Preconditions;
import de.monticore.ast.ASTNode;
import de.monticore.ast.util.ParentNodeTracker;
import de.monticore.statements.mclowlevelstatements._ast.ASTContinueStatement;
import de.monticore.statements.mclowlevelstatements._ast.ASTLabelledBreakStatement;
import de.monticore.statements.mclowlevelstatements._cocos.MCLowLevelStatementsASTContinueStatementCoCo;
import de.monticore.statements.mclowlevelstatements._cocos.MCLowLevelStatementsASTLabelledBreakStatementCoCo;
import de.monticore.statements.mcstatementsbasis.MCStatementsBasisMill;
import de.monticore.statements.mcstatementsbasis._ast.ASTMCBlockStatement;
import de.monticore.statements.mcstatementsbasis._ast.ASTMCStatement;
import de.monticore.statements.util.MCStatementsBasisRelations;
import de.se_rwth.commons.logging.Log;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

/**
 * This CoCo checks for unreachable statements after {@code continue}
 * and labelled {@code break} statements and logs an error if it finds any. <br>
 * Unlabelled {@code break} statements are handled by
 * {@link de.monticore.statements.mccommonstatements.cocos.NoStatementAfterBreak}.
 */
public class NoStatementAfterContinueOrLabelledBreak implements
    MCLowLevelStatementsASTLabelledBreakStatementCoCo,
    MCLowLevelStatementsASTContinueStatementCoCo {
  protected ParentNodeTracker tracker;

  public NoStatementAfterContinueOrLabelledBreak(ParentNodeTracker tracker) {
    this.tracker = Preconditions.checkNotNull(tracker);
  }

  @Override
  public void check(ASTLabelledBreakStatement node) {
    getParentAndCheck(node);
  }

  @Override
  public void check(ASTContinueStatement node) {
    getParentAndCheck(node);
  }

  protected void getParentAndCheck(ASTMCStatement node) {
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
   * Gets the list of statements inside a parent node that appear after the current node and
   * logs an error if it finds any.
   * @param currentNode The node of the break/continue statement
   * @param parentNode The parent node of {@code currentNode}
   */
  protected void checkForUnreachableStatements(ASTMCStatement currentNode, ASTNode parentNode) {
    List<ASTMCBlockStatement> statements = MCStatementsBasisRelations.getStatementList(parentNode);
    List<ASTMCBlockStatement> unreachableStmts = new LinkedList<>();

    for (ASTMCBlockStatement statement : statements.reversed()) {
      if (statement == currentNode) {
        break;
      }
      unreachableStmts.addFirst(statement);
    }
    if (!unreachableStmts.isEmpty()) {
      String plural = unreachableStmts.size() > 1 ? "s" : "";
      Log.error(
          String.format("0xE0002 Unreachable statement%s after %s", plural,
              MCStatementsBasisMill.prettyPrint(currentNode, false)
          ),
          currentNode.get_SourcePositionStart(),
          unreachableStmts.getLast().get_SourcePositionEnd()
      );
    }
  }

}
