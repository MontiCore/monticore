/* (c) https://github.com/MontiCore/monticore */
package de.monticore.grammar.symboltable;

import de.monticore.grammar.GrammarGlobalScopeTestFactory;
import de.monticore.grammar.grammar._symboltable.MCGrammarSymbol;
import de.monticore.grammar.grammar._symboltable.ProdSymbol;
import de.monticore.grammar.grammar_withconcepts.Grammar_WithConceptsMill;
import de.monticore.grammar.grammar_withconcepts._symboltable.Grammar_WithConceptsGlobalScope;
import de.monticore.runtime.junit.TestWithMCLanguage;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Only the interfaces between a left-recursive production and the nonterminal its alternative
 * starts with are marked as left-recursive, not the other interfaces of the production.
 */
@TestWithMCLanguage(Grammar_WithConceptsMill.class)
public class LeftRecursionTest {

  @Test
  public void testMarkerInterfacesAreNotLeftRecursive() {
    // "../monticore-grammar" due to emf-tests
    Path testGrammars = Paths.get("../monticore-grammar/src/test/grammars");
    assertTrue(new File(testGrammars.toFile(), "de/monticore/LeftRecursiveMarkerInterface.mc4").exists(),
               "Failed to find grammar file " +
                       new File(testGrammars.toFile(),
                                "de/monticore/LeftRecursiveMarkerInterface.mc4").getAbsolutePath());
    final Grammar_WithConceptsGlobalScope globalScope = GrammarGlobalScopeTestFactory.create();
    globalScope.getSymbolPath().addEntry(testGrammars);
    final Optional<MCGrammarSymbol> grammar = globalScope
        .resolveMCGrammar("de.monticore.LeftRecursiveMarkerInterface");
    assertTrue(grammar.isPresent(), "Failed to resolve test grammar");

    // the left-recursive productions
    assertTrue(getProd(grammar.get(), "Plus").isIsIndirectLeftRecursive());
    assertTrue(getProd(grammar.get(), "Minus").isIsIndirectLeftRecursive());
    assertFalse(getProd(grammar.get(), "NameExpression").isIsIndirectLeftRecursive());
    assertFalse(getProd(grammar.get(), "PrintStatement").isIsIndirectLeftRecursive());

    // the interfaces on the path from the productions to the leftmost nonterminal
    assertTrue(getProd(grammar.get(), "Expression").isIsIndirectLeftRecursive());
    assertTrue(getProd(grammar.get(), "InfixExpression").isIsIndirectLeftRecursive());

    // the marker interfaces, which no alternative starts with
    assertFalse(getProd(grammar.get(), "Part").isIsIndirectLeftRecursive());
    assertFalse(getProd(grammar.get(), "SubPart").isIsIndirectLeftRecursive());
  }

  protected ProdSymbol getProd(MCGrammarSymbol grammar, String name) {
    Optional<ProdSymbol> prod = grammar.getProd(name);
    assertTrue(prod.isPresent(), name);
    return prod.get();
  }

}
