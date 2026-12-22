/* (c) https://github.com/MontiCore/monticore */
package de.monticore.tf;

import de.monticore.ast.ASTNode;
import de.monticore.tf.runtime.ODRule;
import de.monticore.tf.runtime.inc.IIncrementalListener;
import de.monticore.tf.runtime.inc.ModelAccessor;
import de.monticore.tf.runtime.inc.ModificationOp;
import de.monticore.visitor.ITraverser;
import de.monticore.visitor.IVisitor;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Listener, which checks that the notifications are consistent with the model: a node is only
 * detached from its current parent and every list modification names the actual position.
 */
public class IndexConsistency implements IIncrementalListener {

  /** The current parent of every node, as it results from the notifications */
  protected final Map<ASTNode, ASTNode> parents;

  protected final List<String> errors = new ArrayList<>();

  /** Children, which were removed from their parent by a modification, but are not detached yet */
  protected final Set<Removal> removals = new HashSet<>();

  protected record Removal(ASTNode parent, ASTNode child) {}

  public IndexConsistency(ASTNode root, Supplier<ITraverser> traverser) {
    this.parents = computeParents(root, traverser);
  }

  @Override
  public void onASTNodeAttach(@Nonnull ASTNode node, @Nullable ASTNode parent) {
    if (parent != null) {
      parents.put(node, parent);
    }
  }

  @Override
  public void onASTNodeDetach(@Nonnull ASTNode node, @Nonnull ASTNode parent) {
    // as for lists, the modification removing the node precedes its detachment
    if (!removals.remove(new Removal(parent, node))) {
      errors.add("detach of " + name(node) + " from " + name(parent) + " without preceding modification");
    }
    if (parents.get(node) != parent) {
      errors.add("detach of " + name(node) + " from " + name(parent) + ", but its parent is "
          + name(parents.get(node)));
    } else {
      parents.remove(node);
    }
  }

  @Override
  public void onASTNodeListModification(@Nonnull ASTNode node, String attributeName, int idx,
      ModificationOp modificationType, @Nullable Object oldValue, @Nullable Object newValue) {
    if (oldValue instanceof ASTNode old) {
      removals.add(new Removal(node, old));
    }
    if (idx < 0) {
      errors.add(modificationType + " of " + attributeName + " in " + name(node) + " with index " + idx);
    } else if (modificationType == ModificationOp.SET) {
      List<?> list = getList(node, attributeName);
      if (idx >= list.size() || list.get(idx) != newValue) {
        errors.add("SET of " + attributeName + " in " + name(node) + " with wrong index " + idx);
      }
    }
  }

  @Override
  public void onASTNodeModification(@Nonnull ASTNode node, @Nonnull String attributeName,
      ModificationOp modificationType, @Nullable Object oldValue, @Nullable Object newValue) {
    if (oldValue instanceof ASTNode old) {
      removals.add(new Removal(node, old));
    }
    if (modificationType == ModificationOp.REPLACE && oldValue == null) {
      errors.add("REPLACE of " + attributeName + " in " + name(node) + " without old value");
    } else if (modificationType == ModificationOp.SET && oldValue != null) {
      errors.add("SET of " + attributeName + " in " + name(node) + " with old value");
    }
  }

  public void assertNoErrors() {
    assertTrue(errors.isEmpty(), String.join("\n", errors));
  }

  /**
   * Checks that the indices match the current model: the candidate index contains exactly the nodes
   * of the model and the parent index knows the actual parent of every node.
   */
  public static void assertIndicesUpToDate(ModelAccessor ma, ASTNode root,
      Supplier<ITraverser> traverser) {
    Map<ASTNode, ASTNode> parents = computeParents(root, traverser);
    Set<ASTNode> nodes = Set.copyOf(parents.keySet());
    assertEquals(nodes, Set.copyOf(ma.getCandidateIndex().getAllNodes()));
    for (ASTNode node : nodes) {
      if (parents.get(node) != null) {
        assertSame(parents.get(node), ma.getParentIndex().getParent(node), "wrong parent of " + name(node));
      }
      Collection<ASTNode> candidates = ma.getCandidateIndex().getCandidateNodes(node.getClass());
      assertTrue(candidates.contains(node), "missing candidate " + name(node));
      assertTrue(nodes.containsAll(candidates), "outdated candidates of " + name(node));
    }
  }

  /**
   * Applies and undoes the rule and checks that the notifications are consistent and that the
   * indices are up to date afterwards.
   */
  public static void assertConsistentNotifications(ASTNode root, Supplier<ITraverser> traverser,
      Function<ModelAccessor, ODRule> rule) throws ReflectiveOperationException {
    assertConsistentNotifications(root, traverser, rule, () -> {});
  }

  /**
   * As above, additionally runs the given checks after the replacement and asserts that the undo
   * restores the structure of the model
   */
  public static void assertConsistentNotifications(ASTNode root, Supplier<ITraverser> traverser,
      Function<ModelAccessor, ODRule> rule, Runnable afterReplacement)
      throws ReflectiveOperationException {
    Map<ASTNode, ASTNode> parentsBefore = computeParents(root, traverser);
    ModelAccessor ma = new ModelAccessor(traverser, root);
    Set<ASTNode> nodesBefore = Set.copyOf(ma.getCandidateIndex().getAllNodes());
    IndexConsistency consistency = new IndexConsistency(root, traverser);
    ma.attachListener(consistency);

    ODRule testee = rule.apply(ma);
    assertTrue(testee.doPatternMatching());
    testee.doReplacement();
    consistency.assertNoErrors();
    assertIndicesUpToDate(ma, root, traverser);
    afterReplacement.run();

    // undoReplacement is generated for each rule, but not declared in ODRule
    testee.getClass().getMethod("undoReplacement").invoke(testee);
    consistency.assertNoErrors();
    assertIndicesUpToDate(ma, root, traverser);
    assertEquals(nodesBefore, Set.copyOf(ma.getCandidateIndex().getAllNodes()));
    assertEquals(parentsBefore, computeParents(root, traverser), "undo did not restore the model");
  }

  /** The parent of every node of the model (null for the root) */
  protected static Map<ASTNode, ASTNode> computeParents(ASTNode root, Supplier<ITraverser> traverser) {
    Map<ASTNode, ASTNode> parents = new IdentityHashMap<>();
    Deque<ASTNode> path = new ArrayDeque<>();
    ITraverser t = traverser.get();
    t.add4IVisitor(new IVisitor() {
      @Override
      public void visit(ASTNode node) {
        parents.put(node, path.peek());
        path.push(node);
      }

      @Override
      public void endVisit(ASTNode node) {
        path.pop();
      }
    });
    root.accept(t);
    return parents;
  }

  protected static List<?> getList(ASTNode node, String attributeName) {
    String name = Character.toUpperCase(attributeName.charAt(0)) + attributeName.substring(1);
    try {
      return (List<?>) node.getClass().getMethod("get" + name + "List").invoke(node);
    } catch (NoSuchMethodException e) {
      // the attribute name of a rule may be the plural form, e.g., states for getStateList
      if (name.endsWith("s")) {
        return getList(node, attributeName.substring(0, attributeName.length() - 1));
      }
      throw new IllegalStateException(e);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException(e);
    }
  }

  protected static String name(ASTNode node) {
    return node == null ? "null" : node.getClass().getSimpleName() + "@" + System.identityHashCode(node);
  }
}
