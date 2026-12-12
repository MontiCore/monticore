/* (c) https://github.com/MontiCore/monticore */

package de.monticore.grammar;

import de.monticore.grammar.grammar._ast.ASTAlt;
import de.monticore.grammar.grammar._ast.ASTNonTerminal;
import de.monticore.grammar.grammar._ast.ASTRuleComponent;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Checks if a MC production is a left directly left recursive: e.g. of the form {@code A -> A.*}
 *
 */
public class DirectLeftRecursionDetector {
  
  public boolean isAlternativeLeftRecursive(final ASTAlt productionAlternative,
      final ASTNonTerminal actualNonTerminal) {
    final String classProductionName = actualNonTerminal.getName();

    final List<ASTRuleComponent> nodes = ComponentCollector.getAllComponents(productionAlternative);
    
    if (nodes.isEmpty()) {
      return false;
    }
    
    if (nodes.getFirst() instanceof ASTNonTerminal leftmostNonterminal) {
      return (leftmostNonterminal == actualNonTerminal) && leftmostNonterminal.getName()
          .equals(classProductionName);
    }
    
    return false;
  }
  
  public boolean isAlternativeLeftRecursive(final ASTAlt productionAlternative,
      final String classProductionName) {
    final List<ASTRuleComponent> nodes = ComponentCollector.getAllComponents(productionAlternative);
    
    if (nodes.isEmpty()) {
      return false;
    }
    
    if (nodes.getFirst() instanceof ASTNonTerminal leftmostNonterminal) {
      if (leftmostNonterminal.getName().equals(classProductionName)) {
        return true;
      }
    }
    
    return false;
  }
  
  /**
   * @return the name of the nonterminal the alternative starts with, if it starts with one
   */
  public Optional<String> getLeftmostNonTerminalName(final ASTAlt productionAlternative) {
    final List<ASTRuleComponent> nodes = ComponentCollector.getAllComponents(productionAlternative);
    if (!nodes.isEmpty() && nodes.getFirst() instanceof ASTNonTerminal leftmostNonterminal) {
      return Optional.of(leftmostNonterminal.getName());
    }
    return Optional.empty();
  }

  public boolean isAlternativeLeftRecursive(final ASTAlt productionAlternative,
      final Collection<String> names) {
    final List<ASTRuleComponent> nodes = ComponentCollector.getAllComponents(productionAlternative);
    
    if (nodes.isEmpty()) {
      return false;
    }
    
    if (nodes.getFirst() instanceof ASTNonTerminal leftmostNonterminal) {
      return names.contains(leftmostNonterminal.getName());
    }
    
    return false;
  }
  
}
