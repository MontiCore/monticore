/* (c) https://github.com/MontiCore/monticore */

package de.monticore.codegen.parser.antlr;

import de.monticore.ast.ASTNode;
import de.monticore.generating.templateengine.reporting.Reporting;
import de.monticore.grammar.grammar._ast.ASTProd;
import de.monticore.grammar.grammar._symboltable.MCGrammarSymbol;
import de.monticore.grammar.grammar._symboltable.ProdSymbol;
import de.se_rwth.commons.SourcePosition;
import de.se_rwth.commons.SourcePositionBuilder;
import de.se_rwth.commons.StringTransformations;
import de.se_rwth.commons.logging.Log;
import org.antlr.v4.Tool;
import org.antlr.v4.tool.*;
import org.stringtemplate.v4.ST;
import org.stringtemplate.v4.misc.MultiMap;

import java.io.File;
import java.io.IOException;
import java.io.Writer;
import java.util.*;

/**
 * ANTLR parser generator
 *
 */
public class AntlrTool extends Tool {
  
  protected MCGrammarSymbol grammarSymbol;
  protected Map<ASTProd, ProdInfo> prodInfo;
  protected Map<ASTNode, Set<Integer>> rhsNodeToParserStates = new LinkedHashMap<>();
  protected Set<Integer> nameRulesParserStates = new LinkedHashSet<>();

  public AntlrTool(String[] args, MCGrammarSymbol grammarSymbol, Map<ASTProd, ProdInfo> prodInfo) {
    super(args);
    this.grammarSymbol = grammarSymbol;
    this.prodInfo = prodInfo;
  }

  public Map<ASTNode, Set<Integer>> getRhsNodeToParserStates() {
    return rhsNodeToParserStates;
  }

  /**
   * all parser states of the "Name" rules
   * @return the parser states
   */
  public Set<Integer> getInternalNameParserStates() {
    return nameRulesParserStates;
  }

  @Override
  public void error(ANTLRMessage message) {
    createMessage(message, true);
  }
  
  @Override
  public void warning(ANTLRMessage message) {
    createMessage(message, false);
  }

  /**
   * Prints a message in MC style
   * 
   * @param message
   * @param isError
   */
  protected void createMessage(ANTLRMessage message, boolean isError) {
    // Set default position
    SourcePosition position = SourcePosition.getDefaultSourcePosition();
    
    ST msgST = errMgr.getMessageTemplate(message);
    String origMessage = msgST.render();
    Log.debug(origMessage, "AntlrTool");
    
    // Change arguments corresponding to names in MC grammar
    Object[] args = message.getArgs();
    for (int i = 0; i < args.length; i++) {
      if (args[i] instanceof String) {
        String name = StringTransformations.capitalize((String) args[i]);
        Optional<ProdSymbol> rule = grammarSymbol!=null?grammarSymbol.getProd(name):Optional.empty();
        if (rule.isPresent()) {
          args[i] = name;
          if (i == 0) {
            position = rule.get().getSourcePosition();
          }
        }
      }
    }
    
    // Create message
    ST messageST = message.getMessageTemplate(false);

    // Print message
    if (isError) {
      String output = "0xA1129 " + "Error from Antlr subsystem: "
              + messageST.render() + " (see e.g. www.antlr.org)";
      if (position.equals(SourcePosition.getDefaultSourcePosition())) {
        SourcePosition sourcePosition = new SourcePositionBuilder().
            setFileName(message.fileName).
            setLine(message.line).
            setColumn(message.charPosition).build();
        Log.error(output, sourcePosition);
      }
      else {
        Log.error(output, position);
      }
    }
    else {
      String output = "0xA0129 " + "Warning from Antlr subsystem: "
              + messageST.render() + " (see e.g. www.antlr.org)";
      if (position.equals(SourcePosition.getDefaultSourcePosition())) {
        Log.warn(output);
      }
      else {
        Log.warn(output, position);
      }
    }
  }

  @Override
  public void processNonCombinedGrammar(Grammar g, boolean gencode) {
    super.processNonCombinedGrammar(g, gencode);
    calculateStatesForNonTerminals(g);
  }

  /**
   * Calculates all Antlr parser states for each NonTerminal of the passed grammar.
   * @param g the current Antlr Grammar
   */
  private void calculateStatesForNonTerminals(Grammar g) {
    if(g.isParser() || g.isCombined()){
      nameRulesParserStates.addAll(calculateStateForTmpName(g, "name__mc_incl_nokeywords", "mc__internal__token"));
      nameRulesParserStates.addAll(calculateStateForTmpName(g, "name__mc_plus_keywords", "mc__internal__token"));
      for (Map.Entry<ASTProd, ProdInfo> outer : prodInfo.entrySet()) {
        Map<ASTNode, String> names = outer.getValue().tmpNames;

        if(!names.isEmpty()) {
          for (Map.Entry<ASTNode, String> inner : names.entrySet()) {
            ASTNode key = inner.getKey();
            String ruleName = outer.getKey().getName();
            ruleName = StringTransformations.uncapitalize(ruleName);
            rhsNodeToParserStates.computeIfAbsent(
                    key,
                    k -> new LinkedHashSet<>()
            ).addAll(calculateStateForTmpName(g, ruleName, inner.getValue()));
          }
        }
      }
    }
  }

  /**
   * Calculates all Antlr parser states for the NonTerminal with the passed temporary name, within the current rule and grammar
   * @param g the current Grammar
   * @param ruleName the name of the current Rule
   * @param tmpName the temporary name of the NonTerminal
   * @return all Antlr parser states that correspond to the NonTerminal
   */
  private Set<Integer> calculateStateForTmpName(Grammar g, String ruleName, String tmpName){
    Rule r = g.getRule(ruleName);
    if(r == null){
      r = g.getRule("r__" + ruleName);
      if(r == null) {
        return Collections.emptySet();
      }
    }

    MultiMap<String, LabelElementPair> elementLabelDefs = r.getElementLabelDefs();
    if(!elementLabelDefs.containsKey(tmpName)) { return Collections.emptySet(); }

    Set<Integer> res = new LinkedHashSet<>();

    for (LabelElementPair pair : elementLabelDefs.get(tmpName)) {
      if (pair.type == LabelType.TOKEN_LABEL || pair.type == LabelType.TOKEN_LIST_LABEL) {
        res.add(pair.element.atnState.stateNumber);
      } else if ((pair.type == LabelType.RULE_LABEL || pair.type == LabelType.RULE_LIST_LABEL) && pair.element.token != null && isNoKeywordTokenSubstitute(
              pair.element.token.getText())) {
        // In case the token is actually substituted by a no-keyword rule (__mc_incl_nokeywords/__mc_plus_keywords)
        res.add(pair.element.atnState.stateNumber);
      }
    }

    return res;
  }

  /**
   * We might replace myname=name with myname=name__mc_incl_nokeywords and a rule
   * name__mc_incl_nokeywords: name | "notakeyword" | ...
   * @param ruleName the name of the referenced Rule
   * @return true, if a token-rule-substitution occurred
   */
  protected boolean isNoKeywordTokenSubstitute(String ruleName) {
    // For now, only the Name rule is supported
    return "name__mc_incl_nokeywords".equals(ruleName) || "name__mc_plus_keywords".equals(ruleName);
  }

  /**
   * Unfortunately {@link org.antlr.v4.codegen.Target} retains a static
   * reference to a targets {@link Tool}.
   * In combination with Groovy and
   * <a href="https://bugs.openjdk.org/browse/JDK-8078641">JDK-8078641</a>
   * we have to clean up after static references.
   */
  public void cleanUp() {
    this.grammarSymbol = null;
    this.prodInfo = null;
    this.rhsNodeToParserStates = null;
    this.nameRulesParserStates = null;
  }

  @Override
  public Writer getOutputFileWriter(Grammar g, String fileName) throws IOException {
    // Also report file creation from the antlr tool via our reporting infrastructure
    File outputDir = getOutputDirectory(g.fileName);
    File outputFile = new File(outputDir, fileName);
    Reporting.reportFileCreation(outputFile.toPath().toString());
    return super.getOutputFileWriter(g, fileName);
  }
}
