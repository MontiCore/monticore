/* (c) https://github.com/MontiCore/monticore */
package de.monticore.grammar.grammar._symboltable;

import com.google.common.collect.Lists;
import de.monticore.grammar.ComponentCollector;
import de.monticore.grammar.DirectLeftRecursionDetector;
import de.monticore.grammar.MCGrammarSymbolTableHelper;
import de.monticore.grammar.grammar._ast.ASTAlt;
import de.monticore.grammar.grammar._ast.ASTClassProd;
import de.monticore.grammar.grammar._ast.ASTNonTerminal;
import de.monticore.grammar.grammar._ast.ASTRuleComponent;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Backport of GrammarSTCompleteTypes fix (indirect left-recursive interfaces)
 * <a href="https://github.com/MontiCore/monticore/pull/452">...</a>
 *  TODO: Delete after 7.10.0 release
 */
public class GrammarSTCompleteTypesFix extends GrammarSTCompleteTypes {
  @Override
  protected void setIfProdIsLeftRecursive(ASTClassProd ast) {
    ProdSymbol prodSymbol = ast.getSymbol();
    Set<ProdSymbol> superProds = MCGrammarSymbolTableHelper.getAllSuperProds(prodSymbol);
    Collection<String> names = Lists.newArrayList();
    superProds.forEach(s -> names.add(s.getName()));
    DirectLeftRecursionDetector detector = new DirectLeftRecursionDetector();
    for (ASTAlt alt : ast.getAltList()) {
      Optional<String> leftmost = getLeftmostNonTerminalName(alt);
      if (leftmost.isPresent() && names.contains(leftmost.get())) {
        prodSymbol.setIsIndirectLeftRecursive(true);
        // Only the interfaces between this production and the leftmost nonterminal are part of
        // the left recursion (e.g., for P implements I, Marker = L "+" L with I extends L: I and L).
        // An interface that is not a subtype of the leftmost nonterminal (e.g., Marker) is not
        // left-recursive, and its parser rule can call its implementing productions.
        superProds.stream()
                .filter(s -> s.isInterface)
                .filter(s -> isSubProdOrSame(s, leftmost.get()))
                .forEach(s -> s.setIsIndirectLeftRecursive(true));
      } else if (detector.isAlternativeLeftRecursive(alt, ast.getName())) {
        prodSymbol.setIsDirectLeftRecursive(true);
      }
    }
  }

  /**
   * @return the name of the nonterminal the alternative starts with, if it starts with one
   * (originally found in DirectLeftRecursionDetector)
   */
  public Optional<String> getLeftmostNonTerminalName(final ASTAlt productionAlternative) {
    final List<ASTRuleComponent> nodes = ComponentCollector.getAllComponents(productionAlternative);
    if (!nodes.isEmpty() && nodes.getFirst() instanceof ASTNonTerminal leftmostNonterminal) {
      return Optional.of(leftmostNonterminal.getName());
    }
    return Optional.empty();
  }

  /**
   * @return whether the production is named superProdName or is a (transitive) subproduction of
   * a production named superProdName
   */
  protected boolean isSubProdOrSame(ProdSymbol prod, String superProdName) {
    return prod.getName().equals(superProdName) || MCGrammarSymbolTableHelper
            .getAllSuperProds(prod).stream().anyMatch(s -> s.getName().equals(superProdName));
  }
}
