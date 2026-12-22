/* (c) https://github.com/MontiCore/monticore */
package de.monticore.grammar.grammar_withconcepts;

import de.monticore.grammar.grammar_withconcepts._symboltable.IGrammar_WithConceptsGlobalScope;

/**
 * Backport of GrammarSTCompleteTypes fix (making sure to call it)
 * <a href="https://github.com/MontiCore/monticore/pull/452">...</a>
 *  TODO: Delete after 7.10.0 release
 */
public class Grammar_WithConceptsMillFix extends Grammar_WithConceptsMill {

  public static void initFix() {
    Grammar_WithConceptsMill.init();
    Grammar_WithConceptsMill.mill = new Grammar_WithConceptsMillFix();
  }

  @Override
  protected IGrammar_WithConceptsGlobalScope _globalScope() {
    if(null == grammar_WithConceptsGlobalScope){
      grammar_WithConceptsGlobalScope = new de.monticore.grammar.grammar_withconcepts._symboltable.Grammar_WithConceptsGlobalScopeFix();
    }
    return grammar_WithConceptsGlobalScope;
  }
}
