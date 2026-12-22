/* (c) https://github.com/MontiCore/monticore */
package social;

import de.monticore.ast.ASTNode;
import de.monticore.runtime.junit.TestWithMCLanguage;
import de.monticore.tf.OptInList;
import de.monticore.tf.runtime.inc.ModelAccessor;
import indices.IncrementalTestListener;
import mc.testcases.social.socialnetwork.SocialNetworkMill;
import mc.testcases.social.socialnetwork._ast.ASTNetwork;
import mc.testcases.social.socialnetwork._ast.ASTTextEntry;
import mc.testcases.social.socialnetwork._ast.ASTUser;
import mc.testcases.social.socialnetwork._parser.SocialNetworkParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@TestWithMCLanguage(SocialNetworkMill.class)
public class OptInListNotificationTest {

  /** Undoing the addition of a copy to every object of a list removes the copy of each object */
  @Test
  public void testUndoCopiesInListObjects() throws IOException {
    SocialNetworkParser parser = SocialNetworkMill.parser();
    Optional<ASTNetwork> network = parser.parse("src/test/resources/social/Couples.net");
    assertTrue(network.isPresent());
    assertFalse(parser.hasErrors());

    ModelAccessor ma = new ModelAccessor(SocialNetworkMill::inheritanceTraverser, network.get());
    Set<ASTNode> nodesBefore = Set.copyOf(ma.getCandidateIndex().getAllNodes());
    List<List<ASTTextEntry>> entriesBefore = network.get().getUserList().stream()
        .map(u -> List.copyOf(u.getTextEntryList())).toList();

    OptInList trafo = new OptInList(ma);
    assertTrue(trafo.doAll());
    for (ASTUser user : network.get().getUserList()) {
      assertTrue(user.getTextEntryList().stream()
          .anyMatch(e -> e.getName().equals("InSeriousRelationship")));
    }

    IncrementalTestListener testListener = new IncrementalTestListener();
    ma.attachListener(testListener);
    trafo.undoReplacement();

    assertEquals(entriesBefore, network.get().getUserList().stream()
        .map(u -> List.copyOf(u.getTextEntryList())).toList());
    for (IncrementalTestListener.NotificationRecord call : testListener.getNotifications()) {
      if (call instanceof IncrementalTestListener.ASTNodeListModificationCall c) {
        assertTrue(c.idx() >= 0, "negative index for " + c.attributeName());
      }
    }
    assertEquals(nodesBefore, Set.copyOf(ma.getCandidateIndex().getAllNodes()));
  }
}
