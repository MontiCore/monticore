/* (c) https://github.com/MontiCore/monticore */
package de.monticore.grammar.grammar_withconcepts._symboltable;

import de.monticore.grammar.grammar._symboltable.GrammarSTCompleteTypesFix;

/**
 * Backport of GrammarSTCompleteTypes fix (making sure to call it)
 * <a href="https://github.com/MontiCore/monticore/pull/452">...</a>
 *  TODO: Delete after 7.10.0 release
 */
public class Grammar_WithConceptsPhasedSTCFix extends Grammar_WithConceptsPhasedSTC {
  public Grammar_WithConceptsPhasedSTCFix() {
    super();
    // Apply the GrammarSTCompleteTypesFix
    this.priorityList.getFirst().getGrammarVisitorList().clear();
    this.priorityList.getFirst().add4Grammar(new GrammarSTCompleteTypesFix());
  }
}
