package indices;

import de.monticore.ast.ASTNode;
import de.monticore.runtime.junit.TestWithMCLanguage;
import de.monticore.tf.*;
import de.monticore.tf.runtime.inc.ModelAccessor;
import de.monticore.tf.runtime.inc.ModificationOp;
import de.monticore.visitor.ITraverser;
import de.monticore.visitor.IVisitor;
import mc.testcases.statechart.statechart.StatechartMill;
import mc.testcases.statechart.statechart._ast.*;
import mc.testcases.statechart.statechart._parser.StatechartParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@TestWithMCLanguage(StatechartMill.class)
public class IndexIncrementalUpdateTest {

  @Test
  public void testAddition() throws IOException {
    StatechartParser px = StatechartMill.parser();
    Optional<ASTStatechart> sc = px.parse("src/test/resources/trafo/PedestrianLight.sc");

    assertTrue(sc.isPresent());
    assertFalse(px.hasErrors());

    ModelAccessor ma = new ModelAccessor(StatechartMill::inheritanceTraverser, sc.get());

    // Check CandidateIndex initial state
    assertEquals(37, ma.getCandidateIndex().getAllNodes().size());
    assertEquals(1, ma.getCandidateIndex().getCandidateNodes(ASTStatechart.class).size());
    assertEquals(4, ma.getCandidateIndex().getCandidateNodes(ASTState.class).size());
    assertEquals(4, ma.getCandidateIndex().getCandidateNodes(ASTTransition.class).size());

    // Record change notifications
    IncrementalTestListener testListener = new IncrementalTestListener();
    ma.attachListener(testListener);

    testListener.assertNumberOfNotifications(0);

    assertTrue(new AddNewState(ma).set_$newState("DefinitelyANewState").doAll());

    testListener.assertNumberOfNotifications(6);

    testListener.assertTransformationStartCall(0, call -> {
      assertEquals("de.monticore.tf.AddNewState", call.transformationName());
    });

    IncrementalTestListener.ASTNodeCreationCall nodeCreationCall =
        testListener.assertASTNodeCreationCall(1, call -> {
          assertInstanceOf(ASTState.class, call.node());
        });

    IncrementalTestListener.ASTNodeModificationCall nodeModificationCall =
        testListener.assertASTNodeModificationCall(2, call -> {
          assertEquals(nodeCreationCall.node(), call.node());
          assertEquals("name", call.attributeName());
          assertEquals(ModificationOp.SET, call.modificationType());
          assertNull(call.oldValue());
          assertEquals("DefinitelyANewState", call.newValue());
        });

    IncrementalTestListener.ASTNodeListModificationCall listModCall =
        testListener.assertASTNodeListModificationCall(3, call -> {
          assertEquals("state", call.attributeName());
          assertEquals(2, call.idx());
          assertEquals(ModificationOp.SET, call.modificationType());
          assertNull(call.oldValue());
          assertEquals(nodeCreationCall.node(), call.newValue());
        });

    testListener.assertASTNodeAttachCall(4, call -> {
      assertEquals(nodeCreationCall.node(), call.node());
      assertEquals(listModCall.node(), call.parent());
    });

    testListener.assertTransformationEndCall(5, call -> {
      assertEquals("de.monticore.tf.AddNewState", call.transformationName());
    });

    // Check CandidateIndex modification
    // There should be one additional ASTState and therefore one additional total node
    assertEquals(38, ma.getCandidateIndex().getAllNodes().size());
    assertEquals(1, ma.getCandidateIndex().getCandidateNodes(ASTStatechart.class).size());
    assertEquals(5, ma.getCandidateIndex().getCandidateNodes(ASTState.class).size());
    assertEquals(4, ma.getCandidateIndex().getCandidateNodes(ASTTransition.class).size());
  }

  @Test
  public void testRemoval() throws IOException {
    StatechartParser px = StatechartMill.parser();
    Optional<ASTStatechart> sc = px.parse("src/test/resources/trafo/PedestrianLight.sc");

    assertTrue(sc.isPresent());
    assertFalse(px.hasErrors());

    ModelAccessor ma = new ModelAccessor(StatechartMill::inheritanceTraverser, sc.get());

    // Check CandidateIndex initial state
    assertEquals(37, ma.getCandidateIndex().getAllNodes().size());
    assertEquals(1, ma.getCandidateIndex().getCandidateNodes(ASTStatechart.class).size());
    assertEquals(4, ma.getCandidateIndex().getCandidateNodes(ASTState.class).size());
    assertEquals(3, ma.getCandidateIndex().getCandidateNodes(ASTEntryAction.class).size());
    assertEquals(6, ma.getCandidateIndex().getCandidateNodes(ASTBlockStatement.class).size());
    assertEquals(6, ma.getCandidateIndex().getCandidateNodes(ASTExpStatement.class).size());
    assertEquals(6,
        ma.getCandidateIndex().getCandidateNodes(ASTMethodInvocationWithQualifiedName.class)
            .size());
    assertEquals(3, ma.getCandidateIndex().getCandidateNodes(ASTFieldAccess.class).size());
    assertEquals(2, ma.getCandidateIndex().getCandidateNodes(ASTEqualityExpression.class).size());
    assertEquals(2, ma.getCandidateIndex().getCandidateNodes(ASTDoAction.class).size());
    assertEquals(4, ma.getCandidateIndex().getCandidateNodes(ASTTransition.class).size());

    // Record change notifications
    IncrementalTestListener testListener = new IncrementalTestListener();
    ma.attachListener(testListener);

    assertEquals(0, testListener.getNotifications().size());

    assertTrue(new RemoveInnerTransition(ma).set_$from("Red").set_$to("Green").doAll());

    testListener.assertNumberOfNotifications(4);

    testListener.assertTransformationStartCall(0, call -> {
      assertEquals("de.monticore.tf.RemoveInnerTransition", call.transformationName());
    });

    IncrementalTestListener.ASTNodeListModificationCall listModCall =
        testListener.assertASTNodeListModificationCall(1, call -> {
          assertEquals("transition", call.attributeName());
          assertEquals(0, call.idx());
          assertEquals(ModificationOp.UNSET, call.modificationType());
          assertNull(call.newValue());
          assertInstanceOf(ASTTransition.class, call.oldValue());
        });

    testListener.assertASTNodeDetachCall(2, call -> {
      assertEquals(listModCall.oldValue(), call.node());
      assertEquals(listModCall.node(), call.parent());
    });

    testListener.assertTransformationEndCall(3, call -> {
      assertEquals("de.monticore.tf.RemoveInnerTransition", call.transformationName());
    });

    // Check CandidateIndex modification
    // We removed one ASTTransition, together with its
    // children: ASTBlockStatement, ASTExpStatement, ASTMethodInvocationWithQualifiedName
    assertEquals(33, ma.getCandidateIndex().getAllNodes().size());
    assertEquals(1, ma.getCandidateIndex().getCandidateNodes(ASTStatechart.class).size());
    assertEquals(4, ma.getCandidateIndex().getCandidateNodes(ASTState.class).size());
    assertEquals(3, ma.getCandidateIndex().getCandidateNodes(ASTEntryAction.class).size());
    assertEquals(5, ma.getCandidateIndex().getCandidateNodes(ASTBlockStatement.class).size());
    assertEquals(5, ma.getCandidateIndex().getCandidateNodes(ASTExpStatement.class).size());
    assertEquals(5,
        ma.getCandidateIndex().getCandidateNodes(ASTMethodInvocationWithQualifiedName.class)
            .size());
    assertEquals(3, ma.getCandidateIndex().getCandidateNodes(ASTFieldAccess.class).size());
    assertEquals(2, ma.getCandidateIndex().getCandidateNodes(ASTEqualityExpression.class).size());
    assertEquals(2, ma.getCandidateIndex().getCandidateNodes(ASTDoAction.class).size());
    assertEquals(3, ma.getCandidateIndex().getCandidateNodes(ASTTransition.class).size());
    assertDetachesFollowRemovals(testListener);
  }

  @Test
  public void testModification() throws IOException {
    StatechartParser px = StatechartMill.parser();
    Optional<ASTStatechart> sc = px.parse("src/test/resources/trafo/PedestrianLight.sc");

    assertTrue(sc.isPresent());
    assertFalse(px.hasErrors());

    ModelAccessor ma = new ModelAccessor(StatechartMill::inheritanceTraverser, sc.get());

    // Record change notifications
    IncrementalTestListener testListener = new IncrementalTestListener();
    ma.attachListener(testListener);

    testListener.assertNumberOfNotifications(0);

    assertTrue(
        new RenameState(ma).set_$oldName("PedestrianLightOff").set_$newName("PedestrianLightDark")
            .doAll());

    testListener.assertNumberOfNotifications(5);

    testListener.assertTransformationStartCall(0, call -> {
      assertEquals("de.monticore.tf.RenameState", call.transformationName());
    });

    testListener.assertASTNodeModificationCall(1, call -> {
      assertEquals("name", call.attributeName());
      assertEquals(ModificationOp.REPLACE, call.modificationType());
      assertEquals("PedestrianLightOff", call.oldValue());
      assertEquals("PedestrianLightDark", call.newValue());
    });

    testListener.assertASTNodeModificationCall(2, call -> {
      assertEquals("from", call.attributeName());
      assertEquals(ModificationOp.REPLACE, call.modificationType());
      assertEquals("PedestrianLightOff", call.oldValue());
      assertEquals("PedestrianLightDark", call.newValue());
    });

    testListener.assertASTNodeModificationCall(3, call -> {
      assertEquals("to", call.attributeName());
      assertEquals(ModificationOp.REPLACE, call.modificationType());
      assertEquals("PedestrianLightOff", call.oldValue());
      assertEquals("PedestrianLightDark", call.newValue());
    });

    testListener.assertTransformationEndCall(4, call -> {
      assertEquals("de.monticore.tf.RenameState", call.transformationName());
    });
  }

  @Test
  public void testModification2() throws IOException {
    StatechartParser px = StatechartMill.parser();
    Optional<ASTStatechart> sc = px.parse("src/test/resources/trafo/PedestrianLight.sc");

    assertTrue(sc.isPresent());
    assertFalse(px.hasErrors());

    ModelAccessor ma = new ModelAccessor(StatechartMill::inheritanceTraverser, sc.get());

    // Record change notifications
    IncrementalTestListener testListener = new IncrementalTestListener();
    ma.attachListener(testListener);

    testListener.assertNumberOfNotifications(0);

    assertTrue(new CreateInnerStateWithInnerState(ma).set_$outer("PedestrianLightOff")
        .set_$inner("PedestrianLightBroken").set_$inner2("Exploded").doAll());

    testListener.assertNumberOfNotifications(10);


    testListener.assertTransformationStartCall(0, call -> {
      assertEquals("de.monticore.tf.CreateInnerStateWithInnerState", call.transformationName());
    });

    IncrementalTestListener.ASTNodeCreationCall nodeCreationCall1 =
        testListener.assertASTNodeCreationCall(1, call -> {
          assertInstanceOf(ASTState.class, call.node());
        });

    testListener.assertASTNodeModificationCall(2, call -> {
      assertEquals(nodeCreationCall1.node(), call.node());
      assertEquals("name", call.attributeName());
      assertEquals(ModificationOp.SET, call.modificationType());
      assertNull(call.oldValue());
      assertEquals("Exploded", call.newValue());
    });

    IncrementalTestListener.ASTNodeCreationCall nodeCreationCall2 =
        testListener.assertASTNodeCreationCall(3, call -> {
          assertInstanceOf(ASTState.class, call.node());
        });

    testListener.assertASTNodeModificationCall(4, call -> {
      assertEquals(nodeCreationCall2.node(), call.node());
      assertEquals("name", call.attributeName());
      assertEquals(ModificationOp.SET, call.modificationType());
      assertNull(call.oldValue());
      assertEquals("PedestrianLightBroken", call.newValue());
    });

    testListener.assertASTNodeListModificationCall(5, call -> {
      assertEquals(nodeCreationCall2.node(), call.node());
      assertEquals("state", call.attributeName());
      assertEquals(0, call.idx());
      assertEquals(ModificationOp.SET, call.modificationType());
      assertNull(call.oldValue());
      assertEquals(nodeCreationCall1.node(), call.newValue());
    });

    testListener.assertASTNodeAttachCall(6, call -> {
      assertEquals(nodeCreationCall1.node(), call.node());
      assertEquals(nodeCreationCall2.node(), call.parent());
    });

    IncrementalTestListener.ASTNodeListModificationCall nodeListModCall2 =
        testListener.assertASTNodeListModificationCall(7, call -> {
          assertEquals("state", call.attributeName());
          assertEquals(0, call.idx());
          assertEquals(ModificationOp.SET, call.modificationType());
          assertNull(call.oldValue());
          assertEquals(nodeCreationCall2.node(), call.newValue());
        });

    testListener.assertASTNodeAttachCall(8, call -> {
      assertEquals(nodeCreationCall2.node(), call.node());
      assertEquals(nodeListModCall2.node(), call.parent());
    });

    testListener.assertTransformationEndCall(9, call -> {
      assertEquals("de.monticore.tf.CreateInnerStateWithInnerState", call.transformationName());
    });
  }

  /**
   * Tests the notifications emitted for a transition copy into a substate,
   * with a special focus on notifications that should be triggered by deep-copy behavior.
   */
  @Test
  public void testModification3() throws IOException {
    StatechartParser px = StatechartMill.parser();
    Optional<ASTStatechart> sc = px.parse("src/test/resources/trafo/PedestrianLight.sc");

    assertTrue(sc.isPresent());
    assertFalse(px.hasErrors());

    ModelAccessor ma = new ModelAccessor(StatechartMill::inheritanceTraverser, sc.get());

    // Record change notifications
    IncrementalTestListener testListener = new IncrementalTestListener();
    ma.attachListener(testListener);

    testListener.assertNumberOfNotifications(0);

    assertTrue(new CopyTransitionToSubstate(ma)
        .set_$superstate("PedestrianLightOn").set_$substate("Green").doAll());

    testListener.assertNumberOfNotifications(12);

    testListener.assertTransformationStartCall(0, call -> {
      assertEquals("de.monticore.tf.CopyTransitionToSubstate", call.transformationName());
    });

    IncrementalTestListener.ASTNodeCreationCall creationCall1 =
        testListener.assertASTNodeCreationCall(1, call -> {
          assertInstanceOf(ASTTransition.class, call.node());
        });

    IncrementalTestListener.ASTNodeCreationCall creationCall2 =
        testListener.assertASTNodeCreationCall(2, call -> {
          assertInstanceOf(ASTBlockStatement.class, call.node());
        });

    IncrementalTestListener.ASTNodeCreationCall creationCall3 =
        testListener.assertASTNodeCreationCall(3, call -> {
          assertInstanceOf(ASTExpStatement.class, call.node());
        });

    IncrementalTestListener.ASTNodeCreationCall creationCall4 =
        testListener.assertASTNodeCreationCall(4, call -> {
          assertInstanceOf(ASTMethodInvocationWithQualifiedName.class, call.node());
        });

    testListener.assertASTNodeAttachCall(5, call -> {
      assertEquals(creationCall4.node(), call.node());
      assertEquals(creationCall3.node(), call.parent());
    });

    testListener.assertASTNodeAttachCall(6, call -> {
      assertEquals(creationCall3.node(), call.node());
      assertEquals(creationCall2.node(), call.parent());
    });

    testListener.assertASTNodeAttachCall(7, call -> {
      assertEquals(creationCall2.node(), call.node());
      assertEquals(creationCall1.node(), call.parent());
    });

    testListener.assertASTNodeAttachCall(8, call -> {
      assertEquals(creationCall1.node(), call.node());
      // This indicates the finalization of the deep copy
      // The ASTTransition is a detached subtree at this point, indicated by the null parent
      assertNull(call.parent());
    });

    IncrementalTestListener.ASTNodeListModificationCall nodeListModCall =
        testListener.assertASTNodeListModificationCall(9, call -> {
          assertEquals("transition", call.attributeName());
          assertEquals(0, call.idx());
          assertEquals(ModificationOp.SET, call.modificationType());
          assertNull(call.oldValue());
          assertEquals(creationCall1.node(), call.newValue());
        });

    testListener.assertASTNodeAttachCall(10, call -> {
      // here we attach the detached subtree from the deep-copy to the original AST
      assertEquals(creationCall1.node(), call.node());
      assertEquals(nodeListModCall.node(), call.parent());
    });

    testListener.assertTransformationEndCall(11, call -> {
      assertEquals("de.monticore.tf.CopyTransitionToSubstate", call.transformationName());
    });
  }

  /**
   * Moves all (matched) top-level states into a newly created state.
   * The moved states must remain in the CandidateIndex and refer to their new parent.
   */
  @Test
  public void testMoveListIntoCreatedState() throws IOException {
    StatechartParser px = StatechartMill.parser();
    Optional<ASTStatechart> sc = px.parse("src/test/resources/trafo/PedestrianLight.sc");

    assertTrue(sc.isPresent());
    assertFalse(px.hasErrors());

    List<ASTState> movedStates = List.copyOf(sc.get().getStateList());
    assertEquals(2, movedStates.size());

    ModelAccessor ma = new ModelAccessor(StatechartMill::inheritanceTraverser, sc.get());
    IncrementalTestListener testListener = new IncrementalTestListener();
    ma.attachListener(testListener);

    assertTrue(new WrapStatesInNewState(ma).set_$newState("Wrapper").doAll());

    assertEquals(1, sc.get().getStateList().size());
    ASTState wrapper = sc.get().getState(0);
    assertEquals("Wrapper", wrapper.getName());
    assertEquals(movedStates, wrapper.getStateList());

    // Each state is added to the new state at its own index
    List<IncrementalTestListener.ASTNodeListModificationCall> additions =
        listAdditions(testListener, wrapper);
    assertEquals(movedStates, additions.stream().map(c -> c.newValue()).toList());
    assertEquals(List.of(0, 1), additions.stream().map(c -> c.idx()).toList());

    assertMovedInto(movedStates, sc.get(), wrapper, ma, testListener);

    // Subsequent transformations on the same ModelAccessor still find the moved states
    assertTrue(new CreateInnerStateWithInnerState(ma).set_$outer("PedestrianLightOff")
        .set_$inner("PedestrianLightBroken").set_$inner2("Exploded").doAll());
    assertEquals("PedestrianLightBroken",
        movedStates.get(0).getStateList().get(0).getName());
  }

  /**
   * Moves a single (matched) top-level state into a newly created state.
   */
  @Test
  public void testMoveIntoCreatedState() throws IOException {
    StatechartParser px = StatechartMill.parser();
    Optional<ASTStatechart> sc = px.parse("src/test/resources/trafo/PedestrianLight.sc");

    assertTrue(sc.isPresent());
    assertFalse(px.hasErrors());

    ModelAccessor ma = new ModelAccessor(StatechartMill::inheritanceTraverser, sc.get());
    IncrementalTestListener testListener = new IncrementalTestListener();
    ma.attachListener(testListener);

    WrapStateInNewState trafo = new WrapStateInNewState(ma).set_$newState("Wrapper");
    assertTrue(trafo.doPatternMatching());
    trafo.doReplacement();

    ASTState wrapper = sc.get().getStateList().stream()
        .filter(s -> s.getName().equals("Wrapper")).findAny().orElseThrow();
    assertEquals(2, sc.get().getStateList().size());
    assertEquals(1, wrapper.getStateList().size());

    assertEquals(1, listAdditions(testListener, wrapper).size());
    assertMovedInto(wrapper.getStateList(), sc.get(), wrapper, ma, testListener);
  }

  /**
   * The first node of a type is created by a transformation:
   * it must also be found via the interfaces of its type.
   */
  @Test
  public void testFirstNodeOfTypeIsFoundViaInterface() throws IOException {
    StatechartParser px = StatechartMill.parser();
    Optional<ASTStatechart> sc = px.parse_String("statechart Empty { }");

    assertTrue(sc.isPresent());
    assertFalse(px.hasErrors());

    ModelAccessor ma = new ModelAccessor(StatechartMill::inheritanceTraverser, sc.get());
    assertFalse(ma.getCandidateIndex().hasCandidateNodes(ASTState.class));
    assertEquals(Set.of(sc.get()),
        Set.copyOf(ma.getCandidateIndex().getSubTypeCandidateNodes(ASTSCStructure.class)));

    assertTrue(new AddNewState(ma).set_$newState("First").doAll());

    ASTState state = sc.get().getState(0);
    assertTrue(ma.getCandidateIndex().getCandidateNodes(ASTState.class).contains(state));
    assertEquals(Set.of(sc.get(), state),
        Set.copyOf(ma.getCandidateIndex().getSubTypeCandidateNodes(ASTSCStructure.class)));
  }

  /**
   * Instead of creating a new state, the transformation adds an externally provided one.
   * The creation of all nodes of the external subtree has to be notified.
   */
  @Test
  public void testAdditionOfExternalNode() throws IOException {
    StatechartParser px = StatechartMill.parser();
    Optional<ASTStatechart> sc = px.parse_String("statechart S { state A; }");
    Optional<ASTState> external = px.parse_StringState("state External { state Inner; }");

    assertTrue(sc.isPresent());
    assertTrue(external.isPresent());
    assertFalse(px.hasErrors());
    ASTState inner = external.get().getState(0);

    ModelAccessor ma = new ModelAccessor(StatechartMill::inheritanceTraverser, sc.get());
    IncrementalTestListener testListener = new IncrementalTestListener();
    ma.attachListener(testListener);

    assertTrue(new AddNewState(ma).set_state_1(external.get()).doAll());
    assertSame(external.get(), sc.get().getState(1));

    assertEquals(Set.of(sc.get().getState(0), external.get(), inner),
        Set.copyOf(ma.getCandidateIndex().getCandidateNodes(ASTState.class)));
    assertSame(sc.get(), ma.getParentIndex().getParent(external.get()));
    assertSame(external.get(), ma.getParentIndex().getParent(inner));

    // same order as for copied subtrees
    testListener.assertNumberOfNotifications(8);
    testListener.assertASTNodeCreationCall(1, call -> assertSame(external.get(), call.node()));
    testListener.assertASTNodeCreationCall(2, call -> assertSame(inner, call.node()));
    testListener.assertASTNodeAttachCall(3, call -> {
      assertSame(inner, call.node());
      assertSame(external.get(), call.parent());
    });
    testListener.assertASTNodeAttachCall(4, call -> {
      assertSame(external.get(), call.node());
      assertNull(call.parent());
    });
    testListener.assertASTNodeListModificationCall(5, call -> {
      assertSame(sc.get(), call.node());
      assertEquals(1, call.idx());
      assertSame(external.get(), call.newValue());
    });
    testListener.assertASTNodeAttachCall(6, call -> {
      assertSame(external.get(), call.node());
      assertSame(sc.get(), call.parent());
    });

    // Subsequent transformations on the same ModelAccessor find the external nodes
    assertTrue(new CreateInnerStateWithInnerState(ma).set_$outer("Inner")
        .set_$inner("I1").set_$inner2("I2").doAll());
    assertEquals("I1", inner.getState(0).getName());
  }

  /**
   * The provided node is already known to the indices: its creation must not be notified again.
   */
  @Test
  public void testAdditionOfKnownNode() throws IOException {
    StatechartParser px = StatechartMill.parser();
    Optional<ASTStatechart> sc = px.parse_String("statechart S { state A { state B; } }");

    assertTrue(sc.isPresent());
    assertFalse(px.hasErrors());

    ModelAccessor ma = new ModelAccessor(StatechartMill::inheritanceTraverser, sc.get());
    IncrementalTestListener testListener = new IncrementalTestListener();
    ma.attachListener(testListener);

    ASTState known = sc.get().getState(0).getStateList().remove(0);
    assertTrue(new AddNewState(ma).set_state_1(known).doAll());

    testListener.assertNumberOfNotifications(4);
    assertTrue(testListener.getNotifications().stream()
        .noneMatch(IncrementalTestListener.ASTNodeCreationCall.class::isInstance));
    assertEquals(2, ma.getCandidateIndex().getCandidateNodes(ASTState.class).size());
    assertSame(sc.get(), ma.getParentIndex().getParent(known));
  }

  /** Undoing an addition immediately removes the created node from the indices */
  @Test
  public void testUndoAddition() throws IOException {
    StatechartParser px = StatechartMill.parser();
    Optional<ASTStatechart> sc = px.parse("src/test/resources/trafo/PedestrianLight.sc");

    assertTrue(sc.isPresent());
    assertFalse(px.hasErrors());

    ModelAccessor ma = new ModelAccessor(StatechartMill::inheritanceTraverser, sc.get());
    Set<ASTNode> nodesBefore = Set.copyOf(ma.getCandidateIndex().getAllNodes());

    AddNewState trafo = new AddNewState(ma).set_$newState("New");
    assertTrue(trafo.doAll());
    ASTState created = sc.get().getState(2);

    IncrementalTestListener testListener = new IncrementalTestListener();
    ma.attachListener(testListener);
    trafo.undoReplacement();

    assertEquals(2, sc.get().getStateList().size());
    assertEquals(nodesBefore, Set.copyOf(ma.getCandidateIndex().getAllNodes()));

    testListener.assertNumberOfNotifications(4);
    testListener.assertTransformationStartCall(0,
        call -> assertEquals("de.monticore.tf.AddNewState", call.transformationName()));
    testListener.assertASTNodeListModificationCall(1, call -> {
      assertEquals(2, call.idx());
      assertEquals(ModificationOp.UNSET, call.modificationType());
      assertSame(created, call.oldValue());
    });
    testListener.assertASTNodeDetachCall(2, call -> assertSame(created, call.node()));
    testListener.assertTransformationEndCall(3,
        call -> assertEquals("de.monticore.tf.AddNewState", call.transformationName()));
  }

  /** Undoing a removal adds the removed node and its whole subtree to the indices again */
  @Test
  public void testUndoRemoval() throws IOException {
    StatechartParser px = StatechartMill.parser();
    Optional<ASTStatechart> sc = px.parse("src/test/resources/trafo/PedestrianLight.sc");

    assertTrue(sc.isPresent());
    assertFalse(px.hasErrors());

    ModelAccessor ma = new ModelAccessor(StatechartMill::inheritanceTraverser, sc.get());
    Set<ASTNode> nodesBefore = Set.copyOf(ma.getCandidateIndex().getAllNodes());
    ASTState parent = sc.get().getState(1);
    ASTTransition removed = parent.getTransition(0);

    RemoveInnerTransition trafo =
        new RemoveInnerTransition(ma).set_$from("Red").set_$to("Green");
    assertTrue(trafo.doAll());
    assertFalse(ma.getCandidateIndex().contains(removed));

    IncrementalTestListener testListener = new IncrementalTestListener();
    ma.attachListener(testListener);
    trafo.undoReplacement();

    assertSame(removed, parent.getTransition(0));
    assertEquals(nodesBefore, Set.copyOf(ma.getCandidateIndex().getAllNodes()));
    assertSame(parent, ma.getParentIndex().getParent(removed));

    // the value of the modification is the restored node (and not the whole list)
    List<IncrementalTestListener.ASTNodeListModificationCall> additions =
        listAdditions(testListener, parent);
    assertEquals(1, additions.size());
    assertEquals(0, additions.get(0).idx());
    assertSame(removed, additions.get(0).newValue());
    assertDetachesFollowRemovals(testListener);
  }

  /** Undoing the move of a single state into a created state */
  @Test
  public void testUndoMoveIntoCreatedState() throws IOException {
    StatechartParser px = StatechartMill.parser();
    Optional<ASTStatechart> sc = px.parse("src/test/resources/trafo/PedestrianLight.sc");

    assertTrue(sc.isPresent());
    assertFalse(px.hasErrors());

    ModelAccessor ma = new ModelAccessor(StatechartMill::inheritanceTraverser, sc.get());
    Set<ASTNode> nodesBefore = Set.copyOf(ma.getCandidateIndex().getAllNodes());
    List<ASTState> statesBefore = List.copyOf(sc.get().getStateList());

    WrapStateInNewState trafo = new WrapStateInNewState(ma).set_$newState("Wrapper");
    assertTrue(trafo.doAll());
    ASTState wrapper = trafo.get_state_1();
    List<ASTState> movedStates = List.copyOf(wrapper.getStateList());
    assertEquals(1, movedStates.size());

    IncrementalTestListener testListener = new IncrementalTestListener();
    ma.attachListener(testListener);
    trafo.undoReplacement();

    assertEquals(statesBefore, sc.get().getStateList());
    assertEquals(nodesBefore, Set.copyOf(ma.getCandidateIndex().getAllNodes()));
    assertMovedBack(movedStates, wrapper, sc.get(), ma, testListener);
  }

  /** Undoing the move of a list of states into a created state */
  @Test
  public void testUndoMoveListIntoCreatedState() throws IOException {
    StatechartParser px = StatechartMill.parser();
    Optional<ASTStatechart> sc = px.parse("src/test/resources/trafo/PedestrianLight.sc");

    assertTrue(sc.isPresent());
    assertFalse(px.hasErrors());

    ModelAccessor ma = new ModelAccessor(StatechartMill::inheritanceTraverser, sc.get());
    Set<ASTNode> nodesBefore = Set.copyOf(ma.getCandidateIndex().getAllNodes());
    List<ASTState> statesBefore = List.copyOf(sc.get().getStateList());

    WrapStatesInNewState trafo = new WrapStatesInNewState(ma).set_$newState("Wrapper");
    assertTrue(trafo.doAll());
    ASTState wrapper = trafo.get_state_1();
    assertEquals(statesBefore, wrapper.getStateList());

    IncrementalTestListener testListener = new IncrementalTestListener();
    ma.attachListener(testListener);
    trafo.undoReplacement();

    assertEquals(statesBefore, sc.get().getStateList());
    assertEquals(nodesBefore, Set.copyOf(ma.getCandidateIndex().getAllNodes()));
    assertMovedBack(statesBefore, wrapper, sc.get(), ma, testListener);
  }

  /** Several elements added to the same list of a created object are notified with their own position */
  @Test
  public void testListIndicesInCreatedObject() throws Exception {
    StatechartParser px = StatechartMill.parser();
    Optional<ASTStatechart> sc = px.parse("src/test/resources/trafo/SC_withDo.sc");

    assertTrue(sc.isPresent());
    assertFalse(px.hasErrors());

    ModelAccessor ma = new ModelAccessor(StatechartMill::inheritanceTraverser, sc.get());
    IncrementalTestListener testListener = new IncrementalTestListener();
    ma.attachListener(testListener);

    assertTrue(new EliminateDo(ma).doAll());

    // timer.set(self, delay) has two arguments
    assertTrue(testListener.getNotifications().stream()
        .anyMatch(c -> c instanceof IncrementalTestListener.ASTNodeListModificationCall l
            && l.attributeName().equals("argument") && l.idx() == 0));
    assertListIndicesOfCreatedNodes(testListener);
    assertIndicesUpToDate(ma, sc.get());
  }

  /** A copy of a single node, which is added to a created object, is added to the indices */
  @Test
  public void testCopyIntoCreatedState() throws Exception {
    StatechartParser px = StatechartMill.parser();
    Optional<ASTStatechart> sc = px.parse("src/test/resources/trafo/PedestrianLight.sc");

    assertTrue(sc.isPresent());
    assertFalse(px.hasErrors());

    ModelAccessor ma = new ModelAccessor(StatechartMill::inheritanceTraverser, sc.get());
    Set<ASTNode> nodesBefore = Set.copyOf(ma.getCandidateIndex().getAllNodes());
    IncrementalTestListener testListener = new IncrementalTestListener();
    ma.attachListener(testListener);

    CopyEntryIntoNewState trafo = new CopyEntryIntoNewState(ma)
        .set_$S("PedestrianLightOff").set_$newState("Copy");
    assertTrue(trafo.doAll());
    ASTEntryAction original = trafo.get_state_1().getEntryAction();
    ASTEntryAction copy = trafo.get_state_2().getEntryAction();
    assertNotSame(original, copy);
    assertTrue(original.deepEquals(copy));

    assertTrue(testListener.getNotifications()
        .contains(new IncrementalTestListener.ASTNodeCreationCall(copy)));
    assertIndicesUpToDate(ma, sc.get());

    trafo.undoReplacement();
    assertEquals(nodesBefore, Set.copyOf(ma.getCandidateIndex().getAllNodes()));
    assertIndicesUpToDate(ma, sc.get());
    assertDetachesFollowRemovals(testListener);
  }

  /** Copies of several nodes, which are added to the same list of a created object */
  @Test
  public void testCopiesIntoCreatedState() throws Exception {
    StatechartParser px = StatechartMill.parser();
    Optional<ASTStatechart> sc = px.parse("src/test/resources/trafo/PedestrianLight.sc");

    assertTrue(sc.isPresent());
    assertFalse(px.hasErrors());

    ModelAccessor ma = new ModelAccessor(StatechartMill::inheritanceTraverser, sc.get());
    Set<ASTNode> nodesBefore = Set.copyOf(ma.getCandidateIndex().getAllNodes());
    IncrementalTestListener testListener = new IncrementalTestListener();
    ma.attachListener(testListener);

    CopyTransitionsIntoNewState trafo = new CopyTransitionsIntoNewState(ma)
        .set_$S("PedestrianLightOn").set_$newState("Copy");
    assertTrue(trafo.doAll());
    List<ASTTransition> originals = trafo.get_state_1().getTransitionList();
    List<ASTTransition> copies = trafo.get_state_2().getTransitionList();
    assertEquals(2, originals.size());
    assertEquals(2, copies.size());
    for (ASTTransition copy : copies) {
      assertTrue(originals.stream().noneMatch(o -> o == copy));
      assertTrue(testListener.getNotifications()
          .contains(new IncrementalTestListener.ASTNodeCreationCall(copy)));
    }

    assertListIndicesOfCreatedNodes(testListener);
    assertIndicesUpToDate(ma, sc.get());

    trafo.undoReplacement();
    assertEquals(nodesBefore, Set.copyOf(ma.getCandidateIndex().getAllNodes()));
    assertIndicesUpToDate(ma, sc.get());
    assertDetachesFollowRemovals(testListener);
  }

  /** An optional node, which is present, is moved into a created object */
  @Test
  public void testMovePresentOptionalIntoCreatedState() throws Exception {
    StatechartParser px = StatechartMill.parser();
    Optional<ASTStatechart> sc = px.parse("src/test/resources/trafo/PedestrianLight.sc");

    assertTrue(sc.isPresent());
    assertFalse(px.hasErrors());

    ModelAccessor ma = new ModelAccessor(StatechartMill::inheritanceTraverser, sc.get());
    Set<ASTNode> nodesBefore = Set.copyOf(ma.getCandidateIndex().getAllNodes());
    IncrementalTestListener testListener = new IncrementalTestListener();
    ma.attachListener(testListener);

    MoveOptionalEntryIntoNewState trafo = new MoveOptionalEntryIntoNewState(ma)
        .set_$S("PedestrianLightOff").set_$newState("Wrapper");
    ASTState oldParent = sc.get().getState(0);
    ASTEntryAction entry = oldParent.getEntryAction();
    assertTrue(trafo.doAll());
    ASTState newParent = trafo.get_state_2();

    assertFalse(oldParent.isPresentEntryAction());
    assertSame(entry, newParent.getEntryAction());
    int detach = testListener.getNotifications()
        .indexOf(new IncrementalTestListener.ASTNodeDetachCall(entry, oldParent));
    int attach = testListener.getNotifications()
        .indexOf(new IncrementalTestListener.ASTNodeAttachCall(entry, newParent));
    assertTrue(detach >= 0, "missing detach");
    assertTrue(detach < attach, "detach has to precede attach");
    assertIndicesUpToDate(ma, sc.get());

    trafo.undoReplacement();
    assertSame(entry, oldParent.getEntryAction());
    assertEquals(nodesBefore, Set.copyOf(ma.getCandidateIndex().getAllNodes()));
    assertIndicesUpToDate(ma, sc.get());
    assertDetachesFollowRemovals(testListener);
  }

  /** An optional node, which is absent, is "moved" into a created object */
  @Test
  public void testMoveAbsentOptionalIntoCreatedState() throws Exception {
    StatechartParser px = StatechartMill.parser();
    Optional<ASTStatechart> sc = px.parse("src/test/resources/trafo/PedestrianLight.sc");

    assertTrue(sc.isPresent());
    assertFalse(px.hasErrors());

    ModelAccessor ma = new ModelAccessor(StatechartMill::inheritanceTraverser, sc.get());
    Set<ASTNode> nodesBefore = Set.copyOf(ma.getCandidateIndex().getAllNodes());

    MoveOptionalEntryIntoNewState trafo = new MoveOptionalEntryIntoNewState(ma)
        .set_$S("PedestrianLightOn").set_$newState("Wrapper");
    assertTrue(trafo.doAll());
    assertFalse(trafo.get_state_2().isPresentEntryAction());
    assertIndicesUpToDate(ma, sc.get());

    trafo.undoReplacement();
    assertEquals(nodesBefore, Set.copyOf(ma.getCandidateIndex().getAllNodes()));
    assertIndicesUpToDate(ma, sc.get());
  }

  /** A single value that is replaced by another one is detached from its parent */
  @Test
  public void testReplaceSingleValue() throws Exception {
    StatechartParser px = StatechartMill.parser();
    Optional<ASTStatechart> sc = px.parse("src/test/resources/trafo/PedestrianLight.sc");

    assertTrue(sc.isPresent());
    assertFalse(px.hasErrors());

    ModelAccessor ma = new ModelAccessor(StatechartMill::inheritanceTraverser, sc.get());
    Set<ASTNode> nodesBefore = Set.copyOf(ma.getCandidateIndex().getAllNodes());
    IncrementalTestListener testListener = new IncrementalTestListener();
    ma.attachListener(testListener);

    EliminateDo trafo = new EliminateDo(ma).set_$s("Red");
    ASTState red = sc.get().getState(1).getState(0);
    ASTEntryAction oldEntry = red.getEntryAction();
    assertTrue(trafo.doAll());
    ASTEntryAction newEntry = red.getEntryAction();
    assertNotSame(oldEntry, newEntry);

    int detach = testListener.getNotifications()
        .indexOf(new IncrementalTestListener.ASTNodeDetachCall(oldEntry, red));
    int attach = testListener.getNotifications()
        .indexOf(new IncrementalTestListener.ASTNodeAttachCall(newEntry, red));
    assertTrue(detach >= 0, "missing detach of the replaced value");
    assertTrue(detach < attach, "detach has to precede attach");
    assertTrue(testListener.getNotifications().contains(new IncrementalTestListener.ASTNodeModificationCall(
        red, "entryAction", ModificationOp.REPLACE, oldEntry, newEntry)));
    assertIndicesUpToDate(ma, sc.get());

    trafo.undoReplacement();
    assertSame(oldEntry, red.getEntryAction());
    assertEquals(nodesBefore, Set.copyOf(ma.getCandidateIndex().getAllNodes()));
    assertIndicesUpToDate(ma, sc.get());
    assertDetachesFollowRemovals(testListener);
  }

  /** Setting an absent optional single value is a SET (and not a REPLACE) modification */
  @Test
  public void testSetAbsentSingleValue() throws Exception {
    StatechartParser px = StatechartMill.parser();
    Optional<ASTStatechart> sc = px.parse("src/test/resources/trafo/SC_withDo.sc");

    assertTrue(sc.isPresent());
    assertFalse(px.hasErrors());

    ModelAccessor ma = new ModelAccessor(StatechartMill::inheritanceTraverser, sc.get());
    Set<ASTNode> nodesBefore = Set.copyOf(ma.getCandidateIndex().getAllNodes());
    IncrementalTestListener testListener = new IncrementalTestListener();
    ma.attachListener(testListener);

    EliminateDo trafo = new EliminateDo(ma);
    ASTState state = sc.get().getState(0);
    assertFalse(state.isPresentEntryAction());
    assertTrue(trafo.doAll());

    assertTrue(testListener.getNotifications().contains(new IncrementalTestListener.ASTNodeModificationCall(
        state, "entryAction", ModificationOp.SET, null, state.getEntryAction())));
    assertTrue(testListener.getNotifications().stream()
        .noneMatch(c -> c instanceof IncrementalTestListener.ASTNodeModificationCall mod
            && mod.modificationType() == ModificationOp.REPLACE && mod.oldValue() == null));
    assertIndicesUpToDate(ma, sc.get());

    trafo.undoReplacement();
    assertFalse(state.isPresentEntryAction());
    assertEquals(nodesBefore, Set.copyOf(ma.getCandidateIndex().getAllNodes()));
    assertIndicesUpToDate(ma, sc.get());
    assertDetachesFollowRemovals(testListener);
  }

  /** A copy is set as absent single value of an existing object */
  @Test
  public void testCopySingleValue() throws Exception {
    assertCopiedEntry("PedestrianLightOn", ModificationOp.SET);
  }

  /** A copy replaces the single value of an existing object */
  @Test
  public void testCopyReplacesSingleValue() throws Exception {
    assertCopiedEntry("Red", ModificationOp.REPLACE);
  }

  /** Copies the entry action of PedestrianLightOff to the given state and checks the notifications */
  protected void assertCopiedEntry(String target, ModificationOp expectedOp) throws Exception {
    StatechartParser px = StatechartMill.parser();
    Optional<ASTStatechart> sc = px.parse("src/test/resources/trafo/PedestrianLight.sc");

    assertTrue(sc.isPresent());
    assertFalse(px.hasErrors());

    ModelAccessor ma = new ModelAccessor(StatechartMill::inheritanceTraverser, sc.get());
    Set<ASTNode> nodesBefore = Set.copyOf(ma.getCandidateIndex().getAllNodes());
    IncrementalTestListener testListener = new IncrementalTestListener();
    ma.attachListener(testListener);

    ASTState state = findState(sc.get().getStateList(), target);
    ASTEntryAction oldEntry = state.isPresentEntryAction() ? state.getEntryAction() : null;
    assertEquals(expectedOp == ModificationOp.SET, oldEntry == null);

    CopyEntryToState trafo = new CopyEntryToState(ma).set_$A("PedestrianLightOff").set_$B(target);
    assertTrue(trafo.doAll());
    ASTState source = trafo.get_state_1();
    assertSame(state, trafo.get_state_2());
    ASTEntryAction copy = state.getEntryAction();
    assertNotSame(source.getEntryAction(), copy);
    assertTrue(source.getEntryAction().deepEquals(copy));

    assertTrue(testListener.getNotifications()
        .contains(new IncrementalTestListener.ASTNodeCreationCall(copy)));
    assertTrue(testListener.getNotifications().contains(new IncrementalTestListener.ASTNodeModificationCall(
        state, "entryAction", expectedOp, oldEntry, copy)));
    if (oldEntry != null) {
      int detach = testListener.getNotifications()
          .indexOf(new IncrementalTestListener.ASTNodeDetachCall(oldEntry, state));
      int attach = testListener.getNotifications()
          .indexOf(new IncrementalTestListener.ASTNodeAttachCall(copy, state));
      assertTrue(detach >= 0, "missing detach of the replaced value");
      assertTrue(detach < attach, "detach has to precede attach");
    }
    assertIndicesUpToDate(ma, sc.get());

    trafo.undoReplacement();
    if (oldEntry == null) {
      assertFalse(state.isPresentEntryAction());
    } else {
      assertSame(oldEntry, state.getEntryAction());
    }
    assertEquals(nodesBefore, Set.copyOf(ma.getCandidateIndex().getAllNodes()));
    assertIndicesUpToDate(ma, sc.get());
    assertDetachesFollowRemovals(testListener);
  }

  /** The (possibly nested) state with the given name */
  protected ASTState findState(List<ASTState> states, String name) {
    for (ASTState state : states) {
      if (state.getName().equals(name)) {
        return state;
      }
      ASTState inner = findState(state.getStateList(), name);
      if (inner != null) {
        return inner;
      }
    }
    return null;
  }

  /**
   * Checks that the indices match the current model: the candidate index contains exactly the nodes of
   * the model and the parent index knows the actual parent of every node.
   * (A second model accessor cannot be used for the comparison, as the parents are stored in the nodes.)
   */
  protected void assertIndicesUpToDate(ModelAccessor ma, ASTStatechart sc) {
    Map<ASTNode, ASTNode> parents = new IdentityHashMap<>();
    Deque<ASTNode> path = new ArrayDeque<>();
    ITraverser traverser = StatechartMill.inheritanceTraverser();
    traverser.add4IVisitor(new IVisitor() {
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
    sc.accept(traverser);

    Set<ASTNode> nodes = Set.copyOf(parents.keySet());
    assertEquals(nodes, Set.copyOf(ma.getCandidateIndex().getAllNodes()));
    for (ASTNode node : nodes) {
      String name = node.getClass().getSimpleName();
      if (parents.get(node) != null) {
        assertSame(parents.get(node), ma.getParentIndex().getParent(node), "wrong parent of " + name);
      }
      Collection<ASTNode> candidates = ma.getCandidateIndex().getCandidateNodes(node.getClass());
      assertTrue(candidates.contains(node), "missing candidate " + name);
      assertTrue(nodes.containsAll(candidates), "outdated candidates of " + name);
    }
  }

  /** Checks that every element added to a list of a created node was notified with its actual position */
  protected void assertListIndicesOfCreatedNodes(IncrementalTestListener testListener)
      throws ReflectiveOperationException {
    Set<ASTNode> created = testListener.getNotifications().stream()
        .filter(IncrementalTestListener.ASTNodeCreationCall.class::isInstance)
        .map(c -> ((IncrementalTestListener.ASTNodeCreationCall) c).node())
        .collect(Collectors.toSet());
    for (IncrementalTestListener.NotificationRecord call : testListener.getNotifications()) {
      if (call instanceof IncrementalTestListener.ASTNodeListModificationCall c
          && c.modificationType() == ModificationOp.SET && created.contains(c.node())) {
        String attr = c.attributeName();
        List<?> list = (List<?>) c.node().getClass()
            .getMethod("get" + Character.toUpperCase(attr.charAt(0)) + attr.substring(1) + "List")
            .invoke(c.node());
        assertSame(c.newValue(), list.get(c.idx()), "wrong index for " + attr);
      }
    }
  }

  /**
   * Checks that a node is only detached after the modification, which removed it from its parent
   * (as for lists: the modification precedes the detachment)
   */
  protected void assertDetachesFollowRemovals(IncrementalTestListener testListener) {
    List<IncrementalTestListener.NotificationRecord> calls = testListener.getNotifications();
    for (int i = 0; i < calls.size(); i++) {
      if (calls.get(i) instanceof IncrementalTestListener.ASTNodeDetachCall d) {
        boolean removed = false;
        for (int j = i - 1; j >= 0 && !removed; j--) {
          IncrementalTestListener.NotificationRecord c = calls.get(j);
          if (c instanceof IncrementalTestListener.ASTNodeAttachCall a
              && a.node() == d.node() && a.parent() == d.parent()) {
            break;
          }
          removed = c instanceof IncrementalTestListener.ASTNodeModificationCall m
              && m.node() == d.parent() && m.oldValue() == d.node()
              || c instanceof IncrementalTestListener.ASTNodeListModificationCall l
              && l.node() == d.parent() && l.oldValue() == d.node();
        }
        assertTrue(removed, "detach of " + d.node().getClass().getSimpleName()
            + " without preceding modification");
      }
    }
  }

  /** Checks that the states were moved from the created object back to their old parent */
  protected void assertMovedBack(List<ASTState> movedStates, ASTState created,
      ASTStatechart oldParent, ModelAccessor ma, IncrementalTestListener testListener) {
    assertTrue(created.getStateList().isEmpty());
    for (ASTState moved : movedStates) {
      assertSame(oldParent, ma.getParentIndex().getParent(moved));

      int removal = indexOfListModification(testListener, created, moved, null);
      int detach = testListener.getNotifications()
          .indexOf(new IncrementalTestListener.ASTNodeDetachCall(moved, created));
      int addition = indexOfListModification(testListener, oldParent, null, moved);
      int attach = testListener.getNotifications()
          .indexOf(new IncrementalTestListener.ASTNodeAttachCall(moved, oldParent));
      assertTrue(removal >= 0, "missing removal of " + moved.getName());
      assertTrue(removal < detach, "removal has to precede detach of " + moved.getName());
      assertTrue(detach < addition, "detach has to precede addition of " + moved.getName());
      assertTrue(addition < attach, "addition has to precede attach of " + moved.getName());
    }
    assertTrue(testListener.getNotifications().stream()
        .noneMatch(IncrementalTestListener.ASTNodeCreationCall.class::isInstance));
    assertDetachesFollowRemovals(testListener);
  }

  /** The list modifications adding an element to the given node */
  protected List<IncrementalTestListener.ASTNodeListModificationCall> listAdditions(
      IncrementalTestListener testListener, ASTState node) {
    return testListener.getNotifications().stream()
        .filter(IncrementalTestListener.ASTNodeListModificationCall.class::isInstance)
        .map(IncrementalTestListener.ASTNodeListModificationCall.class::cast)
        .filter(c -> c.node() == node && c.modificationType() == ModificationOp.SET)
        .toList();
  }

  /**
   * Checks that the states were moved from the old to the new (newly created) parent:
   * a node is first detached from its old and then attached to its new parent, and only the new
   * parent was added to the indices.
   */
  protected void assertMovedInto(List<ASTState> movedStates, ASTStatechart oldParent,
      ASTState newParent, ModelAccessor ma, IncrementalTestListener testListener) {
    assertEquals(5, ma.getCandidateIndex().getCandidateNodes(ASTState.class).size());
    assertEquals(38, ma.getCandidateIndex().getAllNodes().size());
    assertSame(oldParent, ma.getParentIndex().getParent(newParent));

    for (ASTState moved : movedStates) {
      assertTrue(ma.getCandidateIndex().getCandidateNodes(ASTState.class).contains(moved));
      assertSame(newParent, ma.getParentIndex().getParent(moved));

      int detach = testListener.getNotifications()
          .indexOf(new IncrementalTestListener.ASTNodeDetachCall(moved, oldParent));
      int attach = testListener.getNotifications()
          .indexOf(new IncrementalTestListener.ASTNodeAttachCall(moved, newParent));
      assertTrue(detach >= 0, "missing detach of " + moved.getName());
      assertTrue(attach >= 0, "missing attach of " + moved.getName());
      assertTrue(detach < attach, "detach has to precede attach of " + moved.getName());

      // The list modifications follow the same order: removed from the old, then added to the new
      int removal = indexOfListModification(testListener, oldParent, moved, null);
      int addition = indexOfListModification(testListener, newParent, null, moved);
      assertTrue(removal >= 0, "missing removal of " + moved.getName());
      assertTrue(removal < detach, "removal has to precede detach of " + moved.getName());
      assertTrue(detach < addition, "detach has to precede addition of " + moved.getName());
      assertTrue(addition < attach, "addition has to precede attach of " + moved.getName());
    }
    assertDetachesFollowRemovals(testListener);
  }

  /** The position of the list modification of the node with the given values, -1 if absent */
  protected int indexOfListModification(IncrementalTestListener testListener, ASTNode node,
      ASTNode oldValue, ASTNode newValue) {
    List<IncrementalTestListener.NotificationRecord> calls = testListener.getNotifications();
    for (int i = 0; i < calls.size(); i++) {
      if (calls.get(i) instanceof IncrementalTestListener.ASTNodeListModificationCall c
          && c.node() == node && c.oldValue() == oldValue && c.newValue() == newValue) {
        return i;
      }
    }
    return -1;
  }
}
