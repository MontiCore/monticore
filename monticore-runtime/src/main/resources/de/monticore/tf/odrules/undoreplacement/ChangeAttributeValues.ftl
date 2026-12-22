<#-- (c) https://github.com/MontiCore/monticore -->
<#assign mandatoryChanges = hierarchyHelper.getChangeObjectsWhithoutCreate(ast.getReplacement())>
// apply changes
int pos;
<#-- undo the changes in reverse order: a moved node has to be removed from its new parent (detach),
     before it is added to its old parent again (attach) -->
<#list mandatoryChanges?reverse as change>
  <#if change.isObjectWithinOpt()>
    <#-- opt [[ list [[ X ]] ]]: X is no field of the match, get_X() returns Optional<List<T>> -->
    <#if hierarchyHelper.isListWithinOptionalStructure(change.getObjectName())>if(get_${change.getObjectName()}().isPresent()) {<#else>if(m.${change.getObjectName()}.isPresent()) {</#if>
  </#if>

  <#if change.isPrimitiveType() || change.isValueStringList() >
    ${tc.includeArgs("de.monticore.tf.odrules.undoreplacement.ChangeAttributeValueSinglePrimitive", change, [ast.getClassname()])}
  <#elseif change.composite && change.isObjectWithinList()>
    ${tc.include("de.monticore.tf.odrules.undoreplacement.ChangeAttributeValueList", change)}
  <#elseif change.composite && !change.isOldValueWithinList() && !change.valueWithinList>
    ${tc.includeArgs("de.monticore.tf.odrules.undoreplacement.ChangeAttributeValueSingleCompositeNotInList", change, [ast.getClassname()])}
  <#elseif change.composite>
    ${tc.includeArgs("de.monticore.tf.odrules.undoreplacement.ChangeAttributeValueSingleCompositeInList", change, [ast.getClassname()])}
  </#if>

  <#if change.isObjectWithinOpt()>}</#if>
</#list>



