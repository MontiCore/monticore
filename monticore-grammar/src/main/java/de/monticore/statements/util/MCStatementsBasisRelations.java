// (c) https://github.com/MontiCore/monticore
package de.monticore.statements.util;

import com.google.common.base.Preconditions;
import de.monticore.ast.ASTNode;
import de.monticore.statements.mcstatementsbasis.MCStatementsBasisMill;
import de.monticore.statements.mcstatementsbasis._ast.ASTMCBlockStatement;
import de.monticore.statements.mcstatementsbasis._visitor.MCStatementsBasisTraverser;
import de.monticore.statements.mcstatementsbasis._visitor.MCStatementsBasisVisitor2;
import de.se_rwth.commons.logging.Log;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Utilities for working with MCStatements.
 */
public class MCStatementsBasisRelations {
  protected static MCStatementsBasisRelations delegate;

  /**
   * Gets the list of MCBlockStatements that are direct children of a node
   * using an inheritance traverser.
   *
   * @param parentNode The parent node to traverse for MCBlockStatements
   * @return the list of MCBlockStatements that are direct children of the parent node
   */
  public static List<ASTMCBlockStatement> getStatementList(ASTNode parentNode) {
    return getDelegate()._getStatementList(parentNode);
  }

  protected List<ASTMCBlockStatement> _getStatementList(ASTNode parentNode) {
    MCStatementsBasisTraverser traverser = MCStatementsBasisMill.inheritanceTraverser();
    DirectChildMCBlockStatementVisitor visitor = new DirectChildMCBlockStatementVisitor(parentNode);
    traverser.add4MCStatementsBasis(visitor);
    parentNode.accept(traverser);

    return visitor.getBlockStatementList();
  }

  /**
   * This helper class collects the list of all MCBlockStatements that are
   * direct children of a parent node.
   */
  protected static class DirectChildMCBlockStatementVisitor implements MCStatementsBasisVisitor2 {
    /** The list of direct children of the parent node */
    protected List<ASTMCBlockStatement> blockStatements = new ArrayList<>();
    /**
     * The node that is being checked and will be added to the list
     * (to distinguish direct and indirect children)
     */
    protected Optional<ASTMCBlockStatement> checkingNode = Optional.empty();
    protected ASTNode parentNode;

    public DirectChildMCBlockStatementVisitor(ASTNode parentNode) {
      this.parentNode = parentNode;
    }

    public List<ASTMCBlockStatement> getBlockStatementList() {
      return blockStatements;
    }

    @Override
    public void visit(ASTMCBlockStatement node) {
      if (checkingNode.isEmpty() && node != parentNode) {
        checkingNode = Optional.of(node);
      }
    }

    @Override
    public void endVisit(ASTMCBlockStatement node) {
      if (checkingNode.isPresent() && node == checkingNode.get()) {
        blockStatements.add(node);
        checkingNode = Optional.empty();
      }
    }

  }

  // static delegate

  public static void init() {
    Log.trace("init default " + MCStatementsBasisRelations.class.getSimpleName(),
        "setup"
    );
    setDelegate(new MCStatementsBasisRelations());
  }

  public static void reset() {
    MCStatementsBasisRelations.delegate = null;
  }

  protected static void setDelegate(MCStatementsBasisRelations newDelegate) {
    MCStatementsBasisRelations.delegate = Preconditions.checkNotNull(newDelegate);
  }

  protected static MCStatementsBasisRelations getDelegate() {
    if (MCStatementsBasisRelations.delegate == null) {
      init();
    }
    return MCStatementsBasisRelations.delegate;
  }

}
