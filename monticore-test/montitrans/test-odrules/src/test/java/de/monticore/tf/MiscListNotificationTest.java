/* (c) https://github.com/MontiCore/monticore */
package de.monticore.tf;

import de.monticore.runtime.junit.TestWithMCLanguage;
import mc.testcases.misc.MiscMill;
import mc.testcases.misc._ast.ASTDef;
import mc.testcases.misc._ast.ASTSub;
import org.junit.jupiter.api.Test;

import static de.monticore.tf.IndexConsistency.assertConsistentNotifications;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the notifications of rules changing single attributes of objects within a list, both when
 * applying and when undoing the replacement.
 */
@TestWithMCLanguage(MiscMill.class)
public class MiscListNotificationTest {

  /** Copies a single value into list objects, which have none */
  @Test
  public void testCopySingleValue() throws Exception {
    ASTDef root = MiscMill.defBuilder().uncheckedBuild();
    ASTDef def1 = MiscMill.defBuilder().uncheckedBuild();
    ASTDef def2 = MiscMill.defBuilder().uncheckedBuild();
    root.addDef(def1);
    root.addDef(def2);
    def1.setSub(MiscMill.subBuilder().uncheckedBuild());
    def1.setName("a");
    def2.setName("b");
    assertConsistentNotifications(root, MiscMill::inheritanceTraverser, CopySubList::new);
  }

  /** Copies a single value into list objects */
  @Test
  public void testCopySingleValueDefInList() throws Exception {
    assertConsistentNotifications(createDefsWithSubs(), MiscMill::inheritanceTraverser,
        CopySubListDefInList::new);
  }

  /** Moves single values into list objects */
  @Test
  public void testMoveSingleValue() throws Exception {
    assertConsistentNotifications(createDefsWithSubs(), MiscMill::inheritanceTraverser,
        MoveSubListDefInList::new);
  }

  /**
   * The subs are matched independently of the defs named "a" (the link crosses two lists), hence
   * the sub of a def named "b" is matched, too. It has no def named "a" as parent and no def named
   * "b" as partner, so it must neither unset the sub of a def named "a" nor crash.
   */
  @Test
  public void testMoveSingleValueTargetHasValue() throws Exception {
    ASTDef root = createDefsWithSubs();
    ASTSub subA1 = root.getSub(), subA2 = root.getDef(0).getSub();
    root.getDef(1).setSub(MiscMill.subBuilder().uncheckedBuild());
    assertConsistentNotifications(root, MiscMill::inheritanceTraverser,
        MoveSubListDefInList::new, () -> {
          assertFalse(root.isPresentSub());
          assertFalse(root.getDef(0).isPresentSub());
          assertSame(subA1, root.getDef(1).getSub());
          assertSame(subA2, root.getDef(2).getSub());
        });
  }

  /** More subs than defs named "b": the surplus sub has no partner */
  @Test
  public void testMoveSingleValueFewerTargets() throws Exception {
    ASTDef root = createDefsWithSubs();
    ASTSub subA1 = root.getSub();
    root.removeDef(2);
    assertConsistentNotifications(root, MiscMill::inheritanceTraverser,
        MoveSubListDefInList::new, () -> {
          assertFalse(root.isPresentSub());
          assertFalse(root.getDef(0).isPresentSub());
          assertSame(subA1, root.getDef(1).getSub());
        });
  }

  /** The sub of a def named "b" is matched before the subs of the defs named "a" */
  @Test
  public void testMoveSingleValueTargetValueFirst() throws Exception {
    ASTDef root = createDefsWithSubs();
    ASTDef defB = root.getDef(1);
    root.removeDef(1);
    root.addDef(0, defB);
    defB.setSub(MiscMill.subBuilder().uncheckedBuild());
    ASTSub subA1 = root.getSub(), subB = defB.getSub();
    assertConsistentNotifications(root, MiscMill::inheritanceTraverser,
        MoveSubListDefInList::new, () -> {
          assertFalse(root.isPresentSub());
          assertFalse(root.getDef(1).isPresentSub());
          // the values are paired with the defs named "b" by their position: the sub of the first
          // def named "b" is moved to the second one, the sub of the second def named "a" is lost
          assertSame(subA1, root.getDef(0).getSub());
          assertSame(subB, root.getDef(2).getSub());
        });
  }

  /** More subs than defs named "b": the surplus sub is not copied */
  @Test
  public void testCopySingleValueFewerTargets() throws Exception {
    ASTDef root = createDefsWithSubs();
    root.removeDef(2);
    assertConsistentNotifications(root, MiscMill::inheritanceTraverser,
        CopySubListDefInList::new, () -> {
          assertTrue(root.isPresentSub());
          assertTrue(root.getDef(0).isPresentSub());
          assertTrue(root.getDef(1).isPresentSub());
        });
  }

  /** Copies a single value into list objects, replacing the value of one of them */
  @Test
  public void testCopyReplacingSingleValue() throws Exception {
    ASTDef root = createDefsWithSubs();
    root.getDef(1).setSub(MiscMill.subBuilder().uncheckedBuild());
    ASTDef def5 = MiscMill.defBuilder().uncheckedBuild();
    def5.setName("b");
    root.addDef(def5);
    assertConsistentNotifications(root, MiscMill::inheritanceTraverser, CopySubListDefInList::new);
  }

  /** The model of the existing tests of CopySubListDefInList and MoveSubListDefInList */
  protected ASTDef createDefsWithSubs() {
    ASTDef def = MiscMill.defBuilder().uncheckedBuild();
    ASTDef def2 = MiscMill.defBuilder().uncheckedBuild();
    ASTDef def3 = MiscMill.defBuilder().uncheckedBuild();
    ASTDef def4 = MiscMill.defBuilder().uncheckedBuild();
    def.setName("a");
    def.setSub(MiscMill.subBuilder().uncheckedBuild());
    def.addDef(def2);
    def.addDef(def3);
    def.addDef(def4);
    def2.setName("a");
    def2.setSub(MiscMill.subBuilder().uncheckedBuild());
    def3.setName("b");
    def4.setName("b");
    return def;
  }
}
