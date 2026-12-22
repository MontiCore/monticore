/* (c) https://github.com/MontiCore/monticore */
package de.monticore.tf.runtime.inc;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import de.monticore.ast.ASTCNode;
import de.monticore.ast.ASTNode;
import de.monticore.visitor.ITraverser;
import de.monticore.visitor.IVisitor;
import de.se_rwth.commons.logging.Log;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.*;
import java.util.function.Supplier;

/**
 * Index for AST nodes that can be used as candidates for later processing.
 *
 * <p>The index stores AST nodes grouped by their concrete runtime class.
 * Additionally, it stores subtype relationships between AST-related classes
 * to allow lookup of candidates by supertype.</p>
 */
public class CandidateIndex implements IModelIndex {
  
  /**
   * Stores candidate AST nodes grouped by their concrete class.
   *
   * <p>For example, all nodes of type {@code ASTFoo} are stored under the key
   * {@code ASTFoo.class}.</p>
   */
  protected Multimap<Class<? extends ASTNode>, ASTNode> candidates;
  
  /**
   * Stores known subtype relationships.
   *
   * <p>The key is a superclass or interface, and the values are known subtypes
   * of that class or interface.</p>
   */
  protected Multimap<Class<?>, Class<?>> subTypes;

  /**
   * Stores detached subtree roots in insertion order for later processing.
   */
  protected LinkedHashSet<ASTNode> danglingSubtrees;
  
  protected ITraverser detachTraverser;
  
  /**
   * Creates an empty candidate index.
   *
   * @param traverser supplier for the traverser used to visit nodes during detachment
   */
  public CandidateIndex(Supplier<ITraverser> traverser) {
    // LinkedHashMultimap preserves insertion order and avoids duplicate key-value pairs.
    this.candidates = LinkedHashMultimap.create();
    this.subTypes = LinkedHashMultimap.create();
    this.detachTraverser = traverser.get();
    this.danglingSubtrees = new LinkedHashSet<>();
    
    initDetachTraverser();
  }
  
  /**
   * Recursively determines all superclasses and interfaces of the given class
   * and stores the corresponding subtype relationships.
   *
   * @param clazz class whose supertypes should be checked
   */
  protected void checkSuperTypes(Class<?> clazz) {
    Class<?> superClass = clazz.getSuperclass();
    
    // If the class has a superclass, store the relationship:
    // superclass -> current class.
    if (superClass != null) {
      this.subTypes.put(superClass, clazz);
      
      // ASTCNode is treated as the upper boundary of the relevant AST hierarchy.
      if (superClass != ASTCNode.class) {
        checkSuperTypes(superClass);
      }
    }
    
    // Also consider all interfaces implemented by the class.
    for (Class<?> i : clazz.getInterfaces()) {
      this.subTypes.put(i, clazz);
      checkSuperTypes(i);
    }
  }
  
  /**
   * Returns all candidate nodes that have exactly the given class.
   *
   * @param clazz AST node class to look up
   * @return collection of stored AST nodes of the given class
   */
  public Collection<ASTNode> getCandidateNodes(Class<? extends ASTNode> clazz) {
    return this.candidates.get(clazz);
  }
  
  /**
   * Checks whether the index contains candidate nodes for the given class.
   *
   * @param clazz AST node class to check
   * @return {@code true} if candidates exist for the class, otherwise {@code false}
   */
  public boolean hasCandidateNodes(Class<? extends ASTNode> clazz) {
    return this.candidates.containsKey(clazz);
  }
  
  /**
   * Checks whether the index contains the given node.
   *
   * @param node AST node to check
   * @return {@code true} if the node is stored in this index, otherwise {@code false}
   */
  public boolean contains(@Nonnull ASTNode node) {
    return this.candidates.containsEntry(node.getClass(), node);
  }
  
  /**
   * Returns all known subtypes of the given class or interface.
   *
   * <p>The method performs an iterative depth-first search over the stored
   * subtype relationships.</p>
   *
   * @param clazz class or interface whose subtypes should be returned
   * @return unmodifiable set of all known subtypes
   */
  protected Collection<Class<?>> getSubTypes(Class<?> clazz) {
    Set<Class<?>> result  = new HashSet<>();
    Set<Class<?>> visited = new HashSet<>();
    
    // Get the directly known subtypes of the given class.
    Collection<Class<?>> direct = this.subTypes.get(clazz);
    
    // Stack used for iterative depth-first traversal.
    Deque<Class<?>> stack = new ArrayDeque<>(direct);
    
    while (!stack.isEmpty()) {
      Class<?> cur = stack.pop();
      
      // Skip classes that have already been visited.
      // This prevents repeated processing and protects against cycles.
      if (!visited.add(cur)) {
        continue;
      }
      
      result.add(cur);
      
      // Add further subtypes of the current class to the traversal stack.
      Collection<Class<?>> further = this.subTypes.get(cur);
      for (Class<?> child : further) {
        if (!visited.contains(child)) {
          stack.push(child);
        }
      }
    }
    // Return an unmodifiable view so callers cannot change the result set.
    return Collections.unmodifiableSet(result);
  }
  
  /**
   * Returns all candidate nodes whose class is a subtype of the given class.
   *
   * @param clazz superclass or interface whose subtype candidates should be returned
   * @return collection of AST nodes whose classes are known subtypes of {@code clazz}
   */
  public Collection<ASTNode> getSubTypeCandidateNodes(Class<?> clazz) {
    return getSubTypes(clazz).stream()
        // Only consider subtypes for which candidate nodes are stored.
        .filter(x -> this.candidates.containsKey(x))
        // Retrieve the candidate nodes for each subtype.
        // The cast is safe here because only classes contained in the candidates map are used.
        .map(x -> this.candidates.get((Class<? extends ASTNode>) x))
        // Flatten the collections of candidates into a single stream.
        .flatMap(Collection::stream)
        // Collect the result into a list.
        .toList();
  }
  
  /**
   * Returns all AST nodes stored in this index.
   *
   * @return collection of all candidate nodes, independent of their class
   */
  public Collection<ASTNode> getAllNodes() {
    return this.candidates.values();
  }
  
  /**
   * Called when an AST node is created.
   *
   * <p>The created node is added to the candidate index. If it is the first
   * candidate of its class, the subtype relationships of the class are stored
   * as well. Thus, types that are first introduced by a transformation can also
   * be looked up by their supertypes.</p>
   *
   * @param node the newly created AST node
   */
  @Override
  public void onASTNodeCreation(@Nonnull ASTNode node) {
    if (!this.candidates.containsKey(node.getClass())) {
      checkSuperTypes(node.getClass());
    }
    this.candidates.put(node.getClass(), node);
    Log.debug(() -> "Added node with type %s!".formatted(node.getClass()), "CandidateIndex");
  }
  
  /**
   * Called when an AST node is detached from a parent node.
   *
   * <p>The detached node is marked as dangling and removed lazily at
   * transformation end unless it gets re-attached before that.</p>
   *
   * @param node detached AST node
   * @param parent former parent node
   */
  @Override
  public void onASTNodeDetach(@Nonnull ASTNode node, @Nonnull ASTNode parent) {
    this.danglingSubtrees.add(node);
  }

  /**
   * Called when an AST node is attached to a parent node.
   *
   * <p>If the node was previously marked as dangling, it is unmarked so it is
   * not removed at transformation end.</p>
   *
   * @param node attached AST node
   * @param parent parent node, or {@code null} if the node is a root node
   */
  @Override
  public void onASTNodeAttach(@Nonnull ASTNode node, @Nullable ASTNode parent) {
    this.danglingSubtrees.remove(node);
  }

  /**
   * Called when a transformation ends.
   *
   * <p>All still-dangling subtrees are traversed and removed from the index,
   * then the dangling set is cleared.</p>
   *
   * @param transformationName the name of the transformation
   */
  @Override
  public void onTransformationEnd(@Nonnull String transformationName) {
    this.danglingSubtrees.forEach(x -> x.accept(this.detachTraverser));
    this.danglingSubtrees.clear();
  }

  /**
   * Initializes the traverser used for deferred subtree removal.
   *
   * <p>During post-order traversal, each visited node is removed from the
   * candidate map.</p>
   */
  protected void initDetachTraverser() {
    this.detachTraverser.add4IVisitor(new IVisitor() {
      
      @Override
      public void endVisit(ASTNode node) {
        candidates.remove(node.getClass(), node);
        Log.debug(() -> "Deleted node with type %s!".formatted(node.getClass()), "CandidateIndex");
      }
    });
  }
}
