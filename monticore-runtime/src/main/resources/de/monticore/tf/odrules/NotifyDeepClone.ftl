<#-- @ftlvariable name="grammarName" type="java.lang.String" -->
  protected void notifyDeepClone(ASTNode node) {
    ${grammarName}Traverser traverser = ${grammarName}Mill.inheritanceTraverser();
    traverser.add4IVisitor(new de.monticore.visitor.IVisitor() {

      final Stack<ASTNode> stack = new Stack<>();

      @Override
      public void visit(ASTNode node) {
        modelAccessor.notifyNodeCreation(node);
        stack.push(node);
      }

      @Override
      public void endVisit(ASTNode node) {
        stack.pop();
        modelAccessor.notifyNodeAttach(node, stack.isEmpty() ? null : stack.peek());
      }
    });
    node.accept(traverser);
  }

  /**
   * Notifies about the creation of a node (and its subtree), if it is not known to the indices.
   * This is the case for nodes that were set from external instead of being created by the
   * transformation and for deleted nodes that are restored by an undo.
   */
  protected void notifyCreationIfUnknown(ASTNode node) {
    if (!modelAccessor.getCandidateIndex().contains(node)) {
      notifyDeepClone(node);
    }
  }
