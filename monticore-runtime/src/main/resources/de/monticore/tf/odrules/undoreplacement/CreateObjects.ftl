<#-- (c) https://github.com/MontiCore/monticore -->
<#-- Created objects are removed from the model by undoing the attribute changes. Existing (matched) nodes,
     which were moved into a created object, have to be removed from it, before they are added to their
     old parent again. Otherwise, they would still be part of the subtree of the removed object. -->
<#list ast.getReplacement().getCreateObjectsList() as create>
<#if !hierarchyHelper.isWithinListStructure(create.getName()) && create.getFactoryName() != "__missing">
  <#assign createdObject = "m.${create.getName()}">
  <#if hierarchyHelper.isWithinOptionalStructure(create.getName())>
    <#assign createdObject += ".get()">
  </#if>
  <#list ast.getReplacement().getChangesList() as change>
    <#if change.getObjectName() == create.getName() && change.isPresentValue() && change.isComposite()
        && !change.isPrimitiveType() && !change.isValueStringList() && !change.isCopy()
        && !hierarchyHelper.isCreatedObject(ast.getReplacement(), change.getValue())>
      <#if change.isValueWithinList()>
        <#if hierarchyHelper.isListWithinOptionalStructure(change.getValue())>
          <#-- opt [[ list [[ X ]] ]]: get_X() returns Optional<List<T>> -->
          <#assign movedNodes = "get_${change.getValue()}().orElse(Collections.emptyList())">
        <#elseif change.isValueWithinOpt()>
          <#-- list [[ opt [[ X ]] ]]: get_X() returns List<Optional<T>> -->
          <#assign movedNodes = "get_${change.getValue()}().stream().flatMap(Optional::stream).toList()">
        <#else>
          <#assign movedNodes = "get_${change.getValue()}()">
        </#if>
      <#elseif change.isValueWithinOpt()>
        <#assign movedNodes = "m.${change.getValue()}.stream().toList()">
      <#else>
        <#assign movedNodes = "List.of(m.${change.getValue()})">
      </#if>
  if (!is_${create.getName()}_fix) {
    for (${change.getType()} d : ${movedNodes}) {
      <#if change.isAttributeIterated()>
      int valIdx = ${createdObject}.${change.getGetter()}().indexOf(d);
      ${createdObject}.${change.getGetter()}().remove(d);
      this.modelAccessor.notifyListModification(${createdObject}, "${change.getAttributeName()}", valIdx, ModificationOp.UNSET, d, null);
      <#else>
      ${createdObject}.${change.getSetter()}(null);
      this.modelAccessor.notifyModification(${createdObject}, "${change.getAttributeName()}", ModificationOp.UNSET, d, null);
      </#if>
      this.modelAccessor.notifyNodeDetach(d, ${createdObject});
    }
  }
    </#if>
  </#list>
</#if>
</#list>
