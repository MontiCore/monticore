/* (c) https://github.com/MontiCore/monticore */
package de.monticore.tf;

import de.monticore.runtime.junit.TestWithMCLanguage;
import mc.testcases.automaton.AutomatonMill;
import mc.testcases.automaton._ast.ASTAutomaton;
import mc.testcases.automaton._parser.AutomatonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Optional;

import static de.monticore.tf.IndexConsistency.assertConsistentNotifications;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the notifications of rules changing list attributes of objects within a list, both when
 * applying and when undoing the replacement.
 */
@TestWithMCLanguage(AutomatonMill.class)
public class AutomatonListNotificationTest {

  /** Moves elements of a list attribute of list objects */
  @Test
  public void testMoveListElements() throws Exception {
    ASTAutomaton aut = parse("src/main/models/automaton/AutomatonSubstateWithSubstate.aut");
    assertConsistentNotifications(aut, AutomatonMill::inheritanceTraverser, ListPrototype::new);
  }

  /** Copies elements of a list attribute of list objects */
  @Test
  public void testCopyListElements() throws Exception {
    ASTAutomaton aut = parse("src/main/models/automaton/AutomatonSubstateWithSubstate.aut");
    assertConsistentNotifications(aut, AutomatonMill::inheritanceTraverser, ListPrototypeCopy::new);
  }

  /** Copies list elements into another object */
  @Test
  public void testCopyTransitions() throws Exception {
    ASTAutomaton aut = parse("src/main/models/automaton/Testautomat.aut");
    assertConsistentNotifications(aut, AutomatonMill::inheritanceTraverser, CopyTransitions::new);
  }

  protected ASTAutomaton parse(String file) throws IOException {
    AutomatonParser parser = AutomatonMill.parser();
    Optional<ASTAutomaton> aut = parser.parse(file);
    assertTrue(aut.isPresent());
    assertFalse(parser.hasErrors());
    return aut.get();
  }
}
