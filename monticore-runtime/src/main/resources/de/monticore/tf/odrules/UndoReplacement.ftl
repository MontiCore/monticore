<#-- (c) https://github.com/MontiCore/monticore -->

public void undoReplacement() {

  if(!doReplacementExecuted) {
    Log.warn("undoReplacement was called before doReplacement was executed. This may lead to unspecified behaviour.");
  }

  this.modelAccessor.notifyTransformationStart(getClass().getCanonicalName());

  for(Match m:allMatches){

    // assign values
<#list ast.getAssignmentsList() as assignment>
    ${assignment}
</#list>

    // remove existing nodes, which were moved into created objects
${tc.include("de.monticore.tf.odrules.undoreplacement.CreateObjects")}

    // undo update attributes
${tc.include("de.monticore.tf.odrules.undoreplacement.ChangeAttributeValues")}

    // execute do statements
${ast.getUndoStatement()}

    doReplacementExecuted = false;

    //undo only for the first match
    break;
  }

  this.modelAccessor.notifyTransformationEnd(getClass().getCanonicalName());
}
