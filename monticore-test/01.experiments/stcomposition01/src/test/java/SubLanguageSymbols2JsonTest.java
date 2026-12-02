/* (c) https://github.com/MontiCore/monticore */
import automata4.Automata4Mill;
import automata4._ast.ASTAutomaton;
import automata4._symboltable.Automata4Symbols2Json;
import automata4._symboltable.IAutomata4ArtifactScope;
import de.se_rwth.commons.logging.Log;
import de.se_rwth.commons.logging.LogStub;
import hierarchicalautomata2.HierarchicalAutomata2Mill;
import hierarchicalautomata2._symboltable.IHierarchicalAutomata2ArtifactScope;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Code written for a super language (here: Automata4)
 * obtains its Symbols2Json via Automata4Mill.symbols2Json().
 * While the mill of a sub language (here: HierarchicalAutomata2) is initialized,
 * this Symbols2Json handles the symbol tables of the sub language.
 * <p>
 * NOTE: What is missing is the integration
 * of HWC-modifications to DeSer classes.
 * Currently, we simply delegate.
 * Reuse could be improved, but was, as of writing, not necessary yet.
 * -> Future versions may extend this system.
 */
public class SubLanguageSymbols2JsonTest {

  @BeforeEach
  public void init() {
    LogStub.init();
    Log.enableFailQuick(false);
    HierarchicalAutomata2Mill.init();
  }

  @AfterEach
  public void reset() {
    HierarchicalAutomata2Mill.reset();
  }

  @Test
  public void testSuperLanguageSymbols2JsonWithSubLanguageMill() throws IOException {
    ASTAutomaton ast = HierarchicalAutomata2Mill.parser().parse_String(
        "automaton A { state S { state T; } state U; S - x > U; }").get();
    IHierarchicalAutomata2ArtifactScope scope =
        HierarchicalAutomata2Mill.scopesGenitorDelegator().createFromAST(ast);

    // code of the super language, unaware of the sub language
    Automata4Symbols2Json s2j = Automata4Mill.symbols2Json();
    String serialized = s2j.serialize((IAutomata4ArtifactScope) scope);

    // serialized exactly as by the Symbols2Json of the sub language
    assertEquals(HierarchicalAutomata2Mill.symbols2Json().serialize(scope), serialized);

    // deserialized as a scope of the sub language
    IAutomata4ArtifactScope deserialized = Automata4Mill.symbols2Json().deserialize(serialized);
    assertInstanceOf(IHierarchicalAutomata2ArtifactScope.class, deserialized);
    assertTrue(deserialized.resolveAutomaton("A").isPresent());
    assertEquals(serialized, Automata4Mill.symbols2Json().serialize(deserialized));

    assertTrue(Log.getFindings().isEmpty(), Log.getFindings().toString());
  }

}
