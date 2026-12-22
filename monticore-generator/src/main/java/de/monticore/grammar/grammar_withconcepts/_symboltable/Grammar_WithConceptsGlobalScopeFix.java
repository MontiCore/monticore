/* (c) https://github.com/MontiCore/monticore */
package de.monticore.grammar.grammar_withconcepts._symboltable;

import de.monticore.grammar.grammar._ast.ASTMCGrammar;
import de.se_rwth.commons.Names;

import java.net.URL;
import java.nio.file.Paths;
import java.util.Optional;

/**
 * Backport of GrammarSTCompleteTypes fix (making sure to call it)
 * <a href="https://github.com/MontiCore/monticore/pull/452">...</a>
 *  TODO: Delete after 7.10.0 release
 */
public class Grammar_WithConceptsGlobalScopeFix extends Grammar_WithConceptsGlobalScope {

  // Use Grammar_WithConceptsPhasedSTCFix in the body of this method
  @Override
  public  void loadFileForModelName (String modelName)  {
    // 1. call super implementation to start with employing the DeSer
    // super.loadFileForModelName(modelName);

    if(autoLoadGrammars) {

      String filePath = Paths
              .get(Names.getPathFromPackage(modelName) + ".mc4").toString();


      if (!isFileLoaded(filePath)) {

        // 2. calculate potential location of model file and try to find it in model path
        Optional<URL> url = getSymbolPath().find(Names.getPathFromPackage(modelName) + ".mc4");

        // 3. if the file was found, parse the model and create its symtab
        if (url.isPresent()) {
          ASTMCGrammar ast = parse(url.get());
          IGrammar_WithConceptsArtifactScope artScope = new Grammar_WithConceptsPhasedSTCFix().createFromAST(ast);
          addSubScope(artScope);
          addLoadedFile(filePath);
        }
      }
    }
  }
}
