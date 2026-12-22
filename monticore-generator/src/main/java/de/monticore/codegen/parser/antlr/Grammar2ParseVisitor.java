/* (c) https://github.com/MontiCore/monticore */
package de.monticore.codegen.parser.antlr;

import de.monticore.ast.ASTNode;
import de.monticore.cd.facade.*;
import de.monticore.cd.methodtemplates.CD4C;
import de.monticore.cd4code.CD4CodeMill;
import de.monticore.cd4codebasis._ast.ASTCDConstructor;
import de.monticore.cd4codebasis._ast.ASTCDMethod;
import de.monticore.cdbasis.CDBasisMill;
import de.monticore.cdbasis._ast.ASTCDClass;
import de.monticore.codegen.cd2java._ast.ast_class.ASTConstants;
import de.monticore.codegen.mc2cd.TransformationHelper;
import de.monticore.codegen.parser.MCGrammarInfo;
import de.monticore.codegen.parser.ParserGeneratorHelper;
import de.monticore.expressions.expressionsbasis._ast.ASTExpression;
import de.monticore.generating.templateengine.GlobalExtensionManagement;
import de.monticore.generating.templateengine.HookPoint;
import de.monticore.generating.templateengine.StringHookPoint;
import de.monticore.generating.templateengine.TemplateHookPoint;
import de.monticore.grammar.MCGrammarSymbolTableHelper;
import de.monticore.grammar.PredicatePair;
import de.monticore.grammar.grammar.GrammarMill;
import de.monticore.grammar.grammar._ast.*;
import de.monticore.grammar.grammar._symboltable.MCGrammarSymbol;
import de.monticore.grammar.grammar._symboltable.ProdSymbol;
import de.monticore.grammar.grammar._symboltable.RuleComponentSymbol;
import de.monticore.grammar.grammar._visitor.GrammarHandler;
import de.monticore.grammar.grammar._visitor.GrammarTraverser;
import de.monticore.grammar.grammar._visitor.GrammarVisitor2;
import de.monticore.grammar.grammar_withconcepts.Grammar_WithConceptsMill;
import de.monticore.types.MCTypeFacade;
import de.monticore.types.mcbasictypes._ast.ASTMCType;
import de.se_rwth.commons.Joiners;
import de.se_rwth.commons.Names;
import de.se_rwth.commons.StringTransformations;
import de.se_rwth.commons.logging.Log;
import org.antlr.v4.runtime.BufferedTokenStream;
import org.antlr.v4.runtime.tree.ErrorNode;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.RuleNode;
import org.antlr.v4.runtime.tree.TerminalNode;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static de.monticore.cd.codegen.CD2JavaTemplates.EMPTY_BODY;

/**
 * Generates a class, which transforms the ANTLR ParseTree into an AST
 * For moe information, see de.monticore.antlr4.MCBuildVisitor
 * <p>
 * Parser-Preconditions, actions and concepts will still be present in the parser.
 *  (Although without access to the AST-builders)
 */
public class Grammar2ParseVisitor implements GrammarVisitor2, GrammarHandler {

  protected GrammarTraverser grammarTraverser;

  protected final GlobalExtensionManagement glex;
  protected final ParserGeneratorHelper parserGeneratorHelper;
  protected final MCGrammarInfo grammarInfo;

  protected final Stack<ParseVisitorEntry> stack = new Stack<>();
  protected final Map<ASTProd, Map<ASTNode, String>> tmpNameDict;


  protected CDMethodFacade cdMethodFacade = CDMethodFacade.getInstance();
  protected CDConstructorFacade cdConstructorFacade = CDConstructorFacade.getInstance();
  protected CDAttributeFacade cdAttributeFacade = CDAttributeFacade.getInstance();
  protected CDParameterFacade cdParameterFacade = CDParameterFacade.getInstance();
  protected MCTypeFacade mcTypeFacade = MCTypeFacade.getInstance();

  protected ASTCDClass visitorClass;
  protected String antlrParserName;
  protected String millName;

  protected Map<ASTNode, String> tmpNames;

  protected ASTMCType astNodeType = mcTypeFacade.createQualifiedType(ASTNode.class.getName());
  protected ASTMCType objectType = mcTypeFacade.createQualifiedType(Object.class.getName());

  protected Stack<Boolean> ruleIteratedStack = new Stack<>();

  protected final Grammar2AntlrTransformationHelper grammarTransformationMethods;

  public Grammar2ParseVisitor(GlobalExtensionManagement glex, ParserGeneratorHelper parserGeneratorHelper, MCGrammarInfo grammarInfo, Map<ASTProd, Map<ASTNode, String>> tmpNameDict) {
    this.glex = glex;
    this.parserGeneratorHelper = parserGeneratorHelper;
    this.grammarInfo = grammarInfo;

    this.tmpNameDict = tmpNameDict;

    this.grammarTransformationMethods = new Grammar2AntlrTransformationHelper();
  }

  public ASTCDClass getVisitorClass() {
    return visitorClass;
  }

  @Override
  public GrammarTraverser getTraverser() {
    return grammarTraverser;
  }

  @Override
  public void setTraverser(GrammarTraverser traverser) {
    this.grammarTraverser = traverser;
  }

  @Override
  public void visit(ASTMCGrammar node) {
    antlrParserName = StringTransformations.capitalize(node.getName()) + "AntlrParser";
    millName = parserGeneratorHelper.getQualifiedGrammarName().toLowerCase() + "." + StringTransformations.capitalize(node.getName()) + "Mill";
    visitorClass = CDBasisMill.cDClassBuilder()
            .setName(node.getName() + "ASTBuildVisitor")
            .setModifier(CDModifier.PUBLIC.build())
            .build();
    visitorClass.setCDInterfaceUsage(
            CD4CodeMill.cDInterfaceUsageBuilder()
                    .addInterface(
                            mcTypeFacade.createBasicGenericTypeOf(node.getName() + "AntlrParserVisitor", "Object"))
                    .build());
    visitorClass.setCDExtendUsage(CDBasisMill.cDExtendUsageBuilder().addSuperclass(mcTypeFacade.createQualifiedType("de.monticore.antlr4.MCBuildVisitor")).build());


    ASTCDConstructor constructor = cdConstructorFacade.createConstructor(CDModifier.PUBLIC.build(), visitorClass.getName(),
            cdParameterFacade.createParameter(String.class, "filename"),
            cdParameterFacade.createParameter(BufferedTokenStream.class.getName(), "tokenStream")
    );
    visitorClass.addCDMember(constructor);
    glex.replaceTemplate(EMPTY_BODY, constructor, new TemplateHookPoint("_parser.visitor.Constructor"));

    CD4C.getInstance().addImport(visitorClass, "de.monticore.ast.ASTNode");
    CD4C.getInstance().addImport(visitorClass, String.join(".", parserGeneratorHelper.getQualifiedGrammarName().toLowerCase(), "_ast.*"));
    CD4C.getInstance().addImport(visitorClass, millName);
    CD4C.getInstance().addImport(visitorClass, "org.antlr.v4.runtime.tree.*");
    CD4C.getInstance().addImport(visitorClass, "org.antlr.v4.runtime.Token");
    grammarInfo.getGrammarSymbol().getAllSuperGrammars().forEach(superg ->
            CD4C.getInstance().addImport(visitorClass, String.join(".", superg.getFullName().toLowerCase(), "_ast.*")));

    visitorClass.addCDMember(cdAttributeFacade.createAttribute(CDModifier.PUBLIC.build(), mcTypeFacade.createIntType(), "depth"));

    ASTExpression initalValue = null;
    try{
      initalValue = Grammar_WithConceptsMill.parser().parse_StringExpression("false").orElse(null);
    } catch (IOException e){
      Log.error("Error while parsing initial value for continueOnPartialTree", e);
    }
    visitorClass.addCDMember(cdAttributeFacade.createAttribute(CDModifier.PUBLIC.build(), mcTypeFacade.createBooleanType(), "continueOnPartialTree", initalValue));

    // add visit(ParseTree) -> tree.accept
    ASTCDMethod m;
    visitorClass.addCDMember((m = cdMethodFacade.createMethod(CDModifier.PUBLIC.build(), objectType, "visit", cdParameterFacade.createParameter(ParseTree.class, "tree"))));
    glex.replaceTemplate(EMPTY_BODY, m, new TemplateHookPoint("_parser.visitor.VisitTree"));
    // add visitChildren(RuleNode) -> EXC
    visitorClass.addCDMember((m = cdMethodFacade.createMethod(CDModifier.PUBLIC.build(), astNodeType, "visitChildren", cdParameterFacade.createParameter(RuleNode.class, "node"))));
    glex.replaceTemplate(EMPTY_BODY, m, new TemplateHookPoint("_parser.visitor.NotImplemented"));
    // add visitErrorNode
    visitorClass.addCDMember((m = cdMethodFacade.createMethod(CDModifier.PUBLIC.build(), astNodeType, "visitErrorNode", cdParameterFacade.createParameter(ErrorNode.class, "node"))));
    glex.replaceTemplate(EMPTY_BODY, m, new TemplateHookPoint("_parser.visitor.NotImplemented"));
    // add visitTerminal
    visitorClass.addCDMember((m = cdMethodFacade.createMethod(CDModifier.PUBLIC.build(), astNodeType, "visitTerminal", cdParameterFacade.createParameter(TerminalNode.class, "node"))));
    glex.replaceTemplate(EMPTY_BODY, m, new TemplateHookPoint("_parser.visitor.NotImplemented"));

    // splittoken introduces terminals, which require a visit method
    for (String s : grammarInfo.getSplitRules().values()) {

      String ruleNameCap = StringTransformations.capitalize(s);

      ASTCDMethod method = cdMethodFacade.createMethod(CDModifier.PUBLIC.build(),
              astNodeType,
              "visit" + ruleNameCap,
              cdParameterFacade.createParameter(antlrParserName + "." + ruleNameCap + "Context", "ctx"));
      glex.replaceTemplate(EMPTY_BODY, method, new TemplateHookPoint("_parser.visitor.NotImplemented"));

      visitorClass.addCDMember(method);
    }

  }


  @Override
  public void traverse(ASTMCGrammar node) {
    // Modified traversal: We traverse over all class and interface productions of this grammar and its super grammars
    node.getSymbol().getProdsWithInherited().values().forEach(symbol -> symbol.getAstNode().accept(getTraverser()));
  }

  @Override
  public void handle(ASTExternalProd node) {
    // nothing
  }

  @Override
  public void handle(ASTClassProd ast) {
    if (ast.getSymbol().isIsIndirectLeftRecursive()) {
      // No CodeGen
      return;
    }
    String rulename = Grammar2Antlr.getRuleNameForAntlr(ast.getName());
    String rulenameCap = StringTransformations.capitalize(rulename);

    tmpNames = tmpNameDict.get(ast);
    if (tmpNames == null) {
      // No parser generation for this node (it is most likely overriden)
      return;
    }
    // Rules extending, etc.
    List<PredicatePair> subRules = grammarInfo.getSubRulesForParsing(ast.getName());

    ASTCDMethod method = cdMethodFacade.createMethod(CDModifier.PUBLIC.build(),
            astNodeType,
            "visit" + rulenameCap,
            cdParameterFacade.createParameter(antlrParserName + "." + rulenameCap + "Context", "ctx"));

    ParseVisitorEntry root = new ParseVisitorEntry();
    stack.push(root);

    List<ASTAlt> alts = parserGeneratorHelper.getAlternatives(ast);

    if (subRules != null && !subRules.isEmpty()) {
      int i = 0;
      for (PredicatePair ignored : subRules) {
        ParseVisitorEntry subruleAlt = new ParseVisitorEntry();

        root.alternatives.add(subruleAlt);

        ParseVisitorEntry e = new ParseVisitorEntry();
        e.subrule = "subRuleVar" + i++;

        subruleAlt.blockComponents.add(e);
        subruleAlt.condition = "ctx." + e.subrule + " != null";
      }
    }

    alts.forEach(alt -> alt.accept(getTraverser()));

    root.isRoot = true;

    this.glex.replaceTemplate(EMPTY_BODY, method, new TemplateHookPoint("_parser.visitor.VisitClassProd",
            ast.getName(), millName, root,
            ast.isPresentAction() ? Optional.of(GrammarMill.prettyPrint(ast.getAction(), false)) : Optional.empty()));
    visitorClass.addCDMember(method);


    stack.pop();

  }

  @Override
  public void handle(ASTEnumProd ast) {
    String rulename = Grammar2Antlr.getRuleNameForAntlr(ast.getName());
    String rulenameCap = StringTransformations.capitalize(rulename);
    String enumClass = MCGrammarSymbolTableHelper.getQualifiedName(ast, ast.getSymbol(), "AST", "");
    ASTCDMethod method = cdMethodFacade.createMethod(CDModifier.PUBLIC.build(),
            mcTypeFacade.createQualifiedType(enumClass),
            "visit" + rulenameCap,
            cdParameterFacade.createParameter(antlrParserName + "." + rulenameCap + "Context", "ctx"));

    visitorClass.addCDMember(method);

    List<String> enumConstants = ast.getConstantList().stream().map(parserGeneratorHelper::getConstantNameForConstant)
            .map(cn -> enumClass + "." + cn).collect(Collectors.toList());

    glex.replaceTemplate(EMPTY_BODY, method, new TemplateHookPoint("_parser.visitor.VisitEnum", enumConstants));
  }

  @Override
  public void handle(ASTInterfaceProd ast) {
    handleInterfaceOrAbstract(ast, ast.getSymbol(), ast.getName());
  }

  @Override
  public void handle(ASTAbstractProd ast) {
    handleInterfaceOrAbstract(ast, ast.getSymbol(), ast.getName());
  }

  public void handleInterfaceOrAbstract(ASTProd ast, ProdSymbol symbol, String name) {
    String rulename = Grammar2Antlr.getRuleNameForAntlr(name);
    String rulenameCap = StringTransformations.capitalize(rulename);

    tmpNames = tmpNameDict.get(ast);

    // Get all implementing/extending interfaces (ensure each rule is unique)
    Map<PredicatePair, Integer> implementing = new LinkedHashMap<>();
    grammarTransformationMethods.addImplementers(symbol, implementing, grammarInfo);

    // sort the implementing alts
    List<PredicatePair> sortedImplementers = implementing.entrySet().stream().sorted((o1, o2) -> o2.getValue().compareTo(o1.getValue()))
            .map(Map.Entry::getKey).toList();

    // Finally, expand left-recursive rules
    List<InterfaceInliningAlt> alts = new ArrayList<>();
    boolean isLeft = grammarTransformationMethods.inlineSingleAltImplementers(symbol,
        grammarTransformationMethods.expandAlternatives(sortedImplementers, alts, grammarInfo));

    List<AltEntry> altEntries = new ArrayList<>();
    for (InterfaceInliningAlt alt : alts) {

      ParseVisitorEntry e = new ParseVisitorEntry();
      if (alt.getAlternative() instanceof ASTAlt) {
        // Left recursive rule
        stack.push(e);
        alt.getAlternative().accept(getTraverser());
        stack.pop();
        altEntries.add(new AltEntry(alt, e.getAlternatives().getFirst(), false));
      } else if (isLeft && alt.getAlternative() instanceof ASTClassProd && ((ASTClassProd) alt.getAlternative()).getAltList().size() == 1) {
        stack.push(e);
        ((ASTClassProd) alt.getAlternative()).getAlt(0).accept(getTraverser());
        stack.pop();
        if (e.getAlternatives().size() != 1) {
          Log.error("0xA0393 Unexpected count of alternatives. Expected 1, but found " + e.getAlternatives().size(),
                  alt.getAlternative().get_SourcePositionStart());
          return;
        }
        altEntries.add(new AltEntry(alt, e.getAlternatives().getFirst(), false));
      } else {
        // normal rule - like a NonTerminal
        String tmpVar = tmpNames.get(alt.getAlternative());

        e.tmpName = tmpVar;
        e.condition = "ctx." + tmpVar + " != null";
        altEntries.add(new AltEntry(alt, e, true));
      }
    }

    int lastLeftRec = grammarTransformationMethods.countLastLeftRecursive(alts, symbol);
    int splitCount = grammarTransformationMethods.splitCountHeuristic(lastLeftRec, alts.size());
    int nThSplit = 0;

    if (altEntries.isEmpty()) {
      ASTCDMethod method = cdMethodFacade.createMethod(CDModifier.PUBLIC.build(),
              astNodeType,
              "visit" + rulenameCap,
              cdParameterFacade.createParameter(antlrParserName + "." + rulenameCap + "Context", "ctx"));
      glex.replaceTemplate(EMPTY_BODY, method, new TemplateHookPoint("_parser.visitor.VisitInterface", name, millName, Collections.emptyList(), ""));
      visitorClass.addCDMember(method);
      return;
    }

    for (int startIndex = 0; startIndex < altEntries.size(); startIndex += splitCount) {
      int endIndex = startIndex + splitCount;
      List<AltEntry> thisEntries = altEntries.subList(startIndex, Math.min(endIndex, altEntries.size()));

      boolean hasNext = endIndex < altEntries.size(); // does a split rule follow?

      String splitRuleName = nThSplit == 0 ? rulenameCap : (rulenameCap + "__nthsplit_" + nThSplit);

      ASTCDMethod method = cdMethodFacade.createMethod(CDModifier.PUBLIC.build(),
              astNodeType,
              "visit" + splitRuleName,
              cdParameterFacade.createParameter(antlrParserName + "." + splitRuleName + "Context", "ctx"));
      glex.replaceTemplate(EMPTY_BODY, method, new TemplateHookPoint("_parser.visitor.VisitInterface", name, millName, thisEntries,
              hasNext ? (rulenameCap + "__nthsplit_" + (nThSplit + 1)) : ""));
      visitorClass.addCDMember(method);

      nThSplit++;
    }

  }

  public static class AltEntry {
    protected final InterfaceInliningAlt interfaceInliningAlt;

    protected ParseVisitorEntry parseVisitorEntry;


    protected boolean simpleReference;

    public AltEntry(InterfaceInliningAlt alt, ParseVisitorEntry parseVisitorEntry, boolean simpleReference) {
      this.interfaceInliningAlt = alt;
      this.parseVisitorEntry = parseVisitorEntry;
      this.simpleReference = simpleReference;
    }


    public ASTNode getRuleNode() {
      return interfaceInliningAlt.getAlternative();
    }

    public ASTProd getBuilderNode() {
      return interfaceInliningAlt.getBuilderNode();
    }

    public PredicatePair getPair() {
      return interfaceInliningAlt.getPredicatePair();
    }

    public ParseVisitorEntry getParseVisitorEntry() {
      return parseVisitorEntry;
    }

    public void setParseVisitorEntry(ParseVisitorEntry parseVisitorEntry) {
      this.parseVisitorEntry = parseVisitorEntry;
    }

    public void setSimpleReference(boolean simpleReference) {
      this.simpleReference = simpleReference;
    }

    public boolean isSimpleReference() {
      return simpleReference;
    }

    public String getBuilderNodeName() {
      return this.getBuilderNode().getName();
    }
  }

  protected Set<String> convertMethods = new LinkedHashSet<>();

  @Override
  public void handle(ASTLexProd node) {
    if (node.getSymbol().isIsExternal()) return;
    // add convert
    if (convertMethods.contains(node.getName())) return;
    convertMethods.add(node.getName());

    ASTMCType retType = mcTypeFacade.createStringType();
    HookPoint hookPoint = new StringHookPoint("return t.getText();" + "/*" + node.getSymbol().getFullName() + "*/");
    String tokenParamName = "t";
    if (node.isPresentVariable()) {
      if (node.getTypeList() == null || node.getTypeList().isEmpty()) {
        switch (node.getVariable()) {
          case "int":
            retType = mcTypeFacade.createIntType();
            hookPoint = new StringHookPoint("return Integer.parseInt(t.getText());");
            break;
          case "boolean":
            retType = mcTypeFacade.createBooleanType();
            hookPoint = new StringHookPoint("return (t.getText().equals(\"1\")||t.getText().equals(\"start\")||t.getText().equals(\"on\")||t.getText().equals(\"true\"));");
            break;
          case "byte":
            retType = mcTypeFacade.createQualifiedType("byte");
            hookPoint = new StringHookPoint("return Byte.parseByte(t.getText());");
            break;
          case "char":
            retType = mcTypeFacade.createQualifiedType("char");
            hookPoint = new StringHookPoint("return t.getText().charAt(0);");
            break;
          case "float":
            retType = mcTypeFacade.createQualifiedType("float");
            hookPoint = new StringHookPoint("return Float.parseFloat(t.getText());");
            break;
          case "double":
            retType = mcTypeFacade.createQualifiedType("double");
            hookPoint = new StringHookPoint("return Double.parseDouble(t.getText());");
            break;
          case "long":
            retType = mcTypeFacade.createQualifiedType("long");
            hookPoint = new StringHookPoint("return Long.parseLong(t.getText());");
            break;
          case "short":
            retType = mcTypeFacade.createQualifiedType("short");
            hookPoint = new StringHookPoint("return Short.parseShort(t.getText());");
            break;
          case "card":
            retType = mcTypeFacade.createQualifiedType("int");
            hookPoint = new StringHookPoint("return t.getText().equals(\"*\")?-1 : Integer.parseInt(t.getText());");
            break;
          default:
            Log.warn(
                    "0xA1061 No function for " + node.getVariable() + " registered, will treat it as string!");
        }
      } else if (node.isPresentBlock()) { // specific function
        retType = mcTypeFacade.createQualifiedType(Names.constructQualifiedName(node.getTypeList()));
        hookPoint = new StringHookPoint(Grammar_WithConceptsMill.prettyPrint(node.getBlock(), true));
        tokenParamName = node.getVariable();
      }
    }
    ASTCDMethod method = cdMethodFacade.createMethod(CDModifier.PROTECTED.build(),
            retType,
            "convert" + StringTransformations.capitalize(node.getName()),
            cdParameterFacade.createParameter("Token", tokenParamName)
    );
    glex.replaceTemplate(EMPTY_BODY, method, hookPoint);
    visitorClass.addCDMember(method);

    if (node.getName().equals("Name")) {
      addKeywordRuleMethod(StringTransformations.capitalize(node.getName()), ParserGeneratorHelper.WITH_KEYWORDS_RULE_SUFFIX);
      addKeywordRuleMethod(StringTransformations.capitalize(node.getName()), ParserGeneratorHelper.INCL_NO_KEYWORDS_RULE_SUFFIX);
    }

  }

  /**
   * Special rules for (no/plus)keywords
   * @param name the rule-name, such as "Name"
   * @param ruleSuffix the specific suffic
   */
  protected void addKeywordRuleMethod(String name, String ruleSuffix) {
    ASTCDMethod method = cdMethodFacade.createMethod(CDModifier.PUBLIC.build(),
                                                     mcTypeFacade.createStringType(),
                                                     "visit" + name + ruleSuffix,
                                                     cdParameterFacade.createParameter(antlrParserName + "." + name + ruleSuffix + "Context", "ctx")
                                                    );
    glex.replaceTemplate(EMPTY_BODY, method, new TemplateHookPoint("_parser.visitor.VisitKeywordRule", name));
    visitorClass.addCDMember(method);
  }


  @Override
  public void handle(ASTAlt node) {
    ParseVisitorEntry prev = stack.peek();
    ParseVisitorEntry alt = new ParseVisitorEntry();
    prev.alternatives.add(alt);
    stack.push(alt);
    GrammarHandler.super.handle(node);
    stack.pop();

    alt.blockComponents.forEach(c -> alt.allOptConditions.addAll(c.allOptConditions));

    List<ParseVisitorEntry> nonOptEntries = alt.blockComponents.stream().filter(e -> e.condition != null).filter(f -> !f.ruleOptional).toList();
    if (nonOptEntries.isEmpty()) {
      if (alt.allOptConditions.stream().noneMatch(Objects::nonNull))
        alt.condition = null;
      else
        alt.condition = ("/* alt all opt */ (" + String.join("||", alt.allOptConditions) + ")");
    } else {
      alt.condition = "(" + nonOptEntries.stream().map(e -> e.condition).filter(Objects::nonNull).collect(Collectors.joining(" && ")) + ")";
    }

    // remove conditions, as it has been moved upwards
    nonOptEntries.forEach(e -> e.condition = null);

    if (nonOptEntries.isEmpty() && alt.blockComponents.size() == 1)
      alt.blockComponents.forEach(e -> e.condition = null); // remove sub ones only iff one non-default is there


    if (alt.condition != null)
      alt.condition += " /*from alt*/";

    if (alt.blockComponents.isEmpty()) {
      // Add an empty alt for the generation
      prev.alternatives.remove(alt);
    }

  }


  @Override
  public void handle(ASTBlock node) {
    ParseVisitorEntry blockEntry = new ParseVisitorEntry();

    blockEntry.ruleOptional = node.getIteration() == ASTConstantsGrammar.QUESTION || node.getIteration() == ASTConstantsGrammar.STAR;
    ruleIteratedStack.push((!ruleIteratedStack.isEmpty() && ruleIteratedStack.peek()) || node.getIteration() == ASTConstantsGrammar.STAR || node.getIteration() == ASTConstantsGrammar.PLUS);

    ParseVisitorEntry prev = stack.peek();
    prev.blockComponents.add(blockEntry);
    stack.push(blockEntry);

    GrammarHandler.super.handle(node);

    stack.pop();

    ruleIteratedStack.pop();

    blockEntry.alternatives.forEach(c -> blockEntry.allOptConditions.addAll(c.allOptConditions));

    // no else for (A | B)*
    if (node.getIteration() == ASTConstantsGrammar.PLUS || node.getIteration() == ASTConstantsGrammar.STAR) {
      blockEntry.alternatives.forEach(c -> c.setNoAltElseRec(true));
    }

    // A | B => A || B
    List<ParseVisitorEntry> nonOptEntries = blockEntry.alternatives.stream().filter(e -> e.condition != null).filter(f -> !f.ruleOptional).toList();
    if (nonOptEntries.isEmpty()) {
      if (blockEntry.allOptConditions.stream().anyMatch(Objects::nonNull))
        blockEntry.condition = "/* block all opt */ (" + String.join("||", blockEntry.allOptConditions) + ")";
      else
        blockEntry.condition = null;
    } else {
      blockEntry.condition = nonOptEntries.stream().map(e -> e.condition).filter(Objects::nonNull).collect(Collectors.joining("||"));
      blockEntry.condition += " /*from block*/";
    }

    if (blockEntry.alternatives.isEmpty()) {
      prev.blockComponents.remove(blockEntry);
    }

  }

  @Override
  public void handle(ASTNonTerminal node) {
    ParseVisitorEntry e = new ParseVisitorEntry();

    ProdSymbol ps = grammarInfo.getGrammarSymbol().getProdWithInherited(node.getName()).get();

    // Only handle Lexer, Parser, interface, abstract and enum rules, but no external, ... rules
    if (!ps.isIsLexerProd() && !ps.isParserProd()
            &&
            !ps.isIsInterface()
            &&
            !ps.isIsAbstract()
            &&
            !ps.isIsEnum()) {
      // External -> skip
      // external rule called (first+second version)
      return;
    }
    // In case the AST has a list of this rule (*/+), we use += instead of = in the g4 rule
    String usageName = ParserGeneratorHelper.getUsageName(node);
    Optional<Integer> max = node.getEnclosingScope().getLocalAdditionalAttributeSymbols()
            .stream()
            .filter(astrule -> astrule.getName().equals(usageName))
            .map(TransformationHelper::getMax)
            .map(o -> o.orElse(1))
            .findFirst();

    boolean isRuleIterated = (!ruleIteratedStack.isEmpty() && ruleIteratedStack.peek()) || node.getIteration() == ASTConstantsGrammar.STAR || node.getIteration() == ASTConstantsGrammar.PLUS;

    if (max.isPresent() && max.get() == 1)
      isRuleIterated = false; // an astrule forcefully set the cardinality


    e.usageName = ParserGeneratorHelper.getUsageName(node);
    // Use the FQN when casting
    MCGrammarSymbol pdGrammar = ((ASTMCGrammar) ps.getEnclosingScope().getAstNode()).getSymbol();
    e.cast = Joiners.DOT.join(pdGrammar.getFullName().toLowerCase(),
            ASTConstants.AST_PACKAGE) + ".AST" + StringTransformations.capitalize(node.getName());
    if (ps.isIsExternal())
      e.cast += "Ext";
    e.tmpName = tmpNames.get(node) != null ? tmpNames.get(node) : "TMPNAME_IS_NULL";
    e.astList = node.getSymbol().isIsList();
    e.astOptional = node.getSymbol().isIsOptional();
    e.ruleOptional = node.getIteration() == ASTConstantsGrammar.STAR || node.getIteration() == ASTConstantsGrammar.QUESTION;
    e.ruleList = isRuleIterated;
    e.isLexNT = ps.isIsLexerProd();

    if (e.isLexNT) {
      if (node.getName().equals("Name") && node.isPlusKeywords())
        e.convert = "visitName" + ParserGeneratorHelper.WITH_KEYWORDS_RULE_SUFFIX;
      else if (node.getName().equals("Name"))
        e.convert = "visitName" + ParserGeneratorHelper.INCL_NO_KEYWORDS_RULE_SUFFIX;
      else
        e.convert = "convert" + StringTransformations.capitalize(node.getName());
    }

    if (e.ruleList)
      e.condition = "!ctx." + e.tmpName + ".isEmpty()";
    else
      e.condition = "ctx." + e.tmpName + " != null";

    e.allOptConditions.add(e.condition);

    stack.peek().blockComponents.add(e);
  }


  @Override
  public void handle(ASTKeyTerminal node) {
    this.handleTerminal(node, node::getSymbol, node.getIteration());
  }

  @Override
  public void handle(ASTTokenTerminal node) {
    this.handleTerminal(node, node::getSymbol, node.getIteration());
  }

  @Override
  public void handle(ASTTerminal node) {
    this.handleTerminal(node, node::getSymbol, node.getIteration());
  }

  protected String getRuleName(String name) {
    if (name.isEmpty()) {
      return "";
    } else {
      return parserGeneratorHelper.getCachedLexSymbolName(name.intern()).orElse("##no-usagename-for-rulename");
    }
  }

  protected void handleTerminal(ASTITerminal node, Supplier<RuleComponentSymbol> symbolSup, int iteration) {
    String rulename = getRuleName(node.getName());

    ParseVisitorEntry e = new ParseVisitorEntry();
    e.constantLexName = rulename;
    stack.peek().blockComponents.add(e);
    @Nullable String tmpName = tmpNames.get(node);
    Map<String, Collection<String>> replacedKeywords = grammarInfo.getGrammarSymbol().getReplacedKeywordsWithInherited();
    if (tmpName == null) {
      Log.error("0xA0392 Missing tmpname " + visitorClass.getName(), node.get_SourcePositionStart());
      throw new IllegalStateException("Missing tmpname " + node.getEnclosingScope().getName());
    } else if (replacedKeywords.containsKey(node.getName())) {
      int nokeywordindex = 0;
      Map<String, ParseVisitorEntry> entries = new LinkedHashMap<>();

      for (String ignored : replacedKeywords.get(node.getName())) {
        // Make a new alternative out of each possible keyword
        String prodname = tmpName + "_nk" + nokeywordindex++;
        ParseVisitorEntry alte = new ParseVisitorEntry();
        alte.constantLexName = prodname;
        alte.tmpName = prodname;
        alte.condition = "ctx." + prodname + " != null /*renk*/";
        entries.put(prodname, alte);
        // we might be able to combine multiple conditions together here
      }

      e.alternatives.addAll(entries.values());

      // Turn this an alternative
      e.condition = "(" +  entries.values().stream().map(ParseVisitorEntry::getCondition)
              .collect(Collectors.joining("||")) + ")";
    } else if (node instanceof ASTKeyTerminal && ((ASTKeyTerminal) node).getKeyConstant().sizeStrings() == 1) {
      e.condition = "ctx." + tmpName + " != null /*cc*/";
    } else if (node instanceof ASTKeyTerminal) {
      int keyIndex = 0;
      for (String ignored : ((ASTKeyTerminal) node).getKeyConstant().getStringList()) {
        ParseVisitorEntry alte = new ParseVisitorEntry();
        String prodname = tmpName + "_key" + keyIndex++;
        alte.constantLexName = prodname;
        alte.tmpName = prodname;
        alte.condition = "ctx." + prodname + " != null /*key1+*/";
        e.alternatives.add(alte);
      }
      e.condition = "(" + e.alternatives.stream().map(ParseVisitorEntry::getCondition).collect(Collectors.joining("||")) + ") /* key-constant */";
    } else {
      e.condition = "ctx." + tmpName + " != null /*kk*/";
    }
    e.allOptConditions.add(e.condition);
    e.ruleOptional = iteration == ASTConstantsGrammar.STAR || iteration == ASTConstantsGrammar.QUESTION;

    // we can ignore Terminals without a usage name for the 2nd part here
    if (node.isPresentUsageName()) {
      RuleComponentSymbol symbol = symbolSup.get();
      e.astList = symbol.isIsList();
      e.ruleList = symbol.isIsList();

      e.astOptional = symbol.isIsOptional();
      e.usageName = node.getUsageName();
      e.tmpName = tmpName;
      if (symbol.isIsList()) {
        e.astList = true;

        String usageName = node.getUsageName();
        Optional<Integer> max = node.getEnclosingScope().getLocalAdditionalAttributeSymbols()
                .stream()
                .filter(astrule -> astrule.getName().equals(usageName))
                .map(TransformationHelper::getMax)
                .map(o -> o.orElse(1))
                .findFirst();

        if (max.isPresent() && max.get() == 1)
          e.astList = false; // an astrule forcefully set the cardinality
      }

      e.alternatives.forEach(ea -> {
        ea.astList = e.astList;
        ea.ruleList = e.ruleList;
        ea.usageName = e.usageName;
      });
    }

    // Note: If Actions within  epeated blocks should be considered,
    // a separate transformation would be necessary
    // (and at least one (non)terminal within the repetition would require an implicit usage-name)
  }

  @Override
  public void handle(ASTConstantGroup node) {
    boolean iterated = TransformationHelper
            .isConstGroupIterated(node.getSymbol());
    if (!iterated) {
      ASTConstant x = node.getConstantList().getFirst();

      ParseVisitorEntry e = new ParseVisitorEntry();
      stack.peek().blockComponents.add(e);
      String tmpName = tmpNames.get(node);
      e.condition = "ctx." + tmpName + " != null";
      e.usageName = (node.isPresentUsageName()) ? node.getUsageName() : x.getHumanName();
      e.constantValue = "true";
      e.ruleOptional = node.getIteration() == ASTConstantsGrammar.STAR || node.getIteration() == ASTConstantsGrammar.QUESTION;

      e.allOptConditions.add(e.condition);
    } else {
      Optional<MCGrammarSymbol> ruleGrammar = MCGrammarSymbolTableHelper
              .getMCGrammarSymbol(node.getEnclosingScope());
      String constfile = getConstantClassName(ruleGrammar.get());

      ParseVisitorEntry e = new ParseVisitorEntry();
      stack.peek().blockComponents.add(e);
      e.usageName = node.getUsageName();
      e.ruleOptional = node.getIteration() == ASTConstantsGrammar.STAR || node.getIteration() == ASTConstantsGrammar.QUESTION;
      e.ruleList = node.getIteration() == ASTConstantsGrammar.STAR || node.getIteration() == ASTConstantsGrammar.PLUS;

      List<String[]> values = new ArrayList<>();
      for (ASTConstant x : node.getConstantList()) {
        String constantName = parserGeneratorHelper.getConstantNameForConstant(x);
        String tmpName = tmpNames.get(x);
        String ruleName = tmpName == null ? (getRuleName(x) + "()") : tmpName;
        values.add(new String[]{"ctx." + ruleName + " != null", constfile + "." + constantName});
        e.allOptConditions.add("ctx." + ruleName + " != null");

      }
      e.condition = "(" + String.join("||", e.allOptConditions) + ")";
      e.constantValues = values;
    }

  }

  protected String getRuleName(ASTConstant constant) {
    if (constant.isPresentKeyConstant()) {
      if (constant.getKeyConstant().getStringList().size() > 1) {
        Log.error("0xA0394 Unexpected key constant string list: " + constant.getKeyConstant().getStringList(), constant.get_SourcePositionStart());
        return "invalid getruleName";
      }
      return parserGeneratorHelper.getCachedLexSymbolName(constant.getKeyConstant().getString(0)).get();
    } else if (constant.isPresentTokenConstant()) {
      return parserGeneratorHelper.getCachedLexSymbolName(constant.getTokenConstant().getString())
              .orElse("##no-usagename-rulename-tc");
    } else if (!grammarInfo.isKeyword(constant.getName())) {
      return parserGeneratorHelper.getCachedLexSymbolName(constant.getName())
              .orElse("##no-usagename-rulename-k");
    } else if (grammarInfo.getKeywordRules().contains(constant.getName())) {
      return parserGeneratorHelper.getCachedLexSymbolName(constant.getName()).get();
    } else {
      return parserGeneratorHelper.getCachedLexSymbolName(constant.getName())
              .orElse("##no-usagename-rulename");
    }
  }


  protected String getASTPackage(MCGrammarSymbol symbol) {
    return Joiners.DOT.join(symbol.getFullName().toLowerCase(),
            ASTConstants.AST_PACKAGE);
  }

  protected String getConstantClassName(MCGrammarSymbol symbol) {
    return Joiners.DOT.join(getASTPackage(symbol), ASTConstants.AST_CONSTANTS + symbol.getName());
  }
}
