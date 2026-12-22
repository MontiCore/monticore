<#-- (c) https://github.com/MontiCore/monticore -->
// get all required LHS values
<#list ast.getReplacement().getRequirementsList() as requirement>
  ${requirement.type} _${requirement.getObject()}_${requirement.attribute} = m.${requirement.getObject()}.${requirement.getGetter()}();
</#list>

<#-- Already existing (matched) nodes may be moved into a newly created object. They are only detached
     from their old parent when the attributes are changed, i.e. after the creation of the objects.
     As the removal from the old parent has to be notified before the addition to the new parent (otherwise,
     the node is considered to be dangling), the notifications of created objects containing moved nodes
     are sent after the attribute changes, s. DoReplacement. All notifications of such an object are
     postponed together to keep the order of its list modifications. -->
List<Runnable> movedNodeNotifications = new ArrayList<>();

<#list ast.getReplacement().getCreateObjectsList() as create>
<#assign isWithinOpt = hierarchyHelper.isWithinOptionalStructure(create.getName())>
<#assign isWithinList = hierarchyHelper.isWithinListStructure(create.getName())>
<#assign containsMovedNodes = false>
<#list ast.getReplacement().getChangesList() as change>
  <#if change.getObjectName() == create.getName() && change.isPresentValue() && change.isComposite()
      && !change.isPrimitiveType() && !change.isValueStringList() && !change.isCopy()
      && !hierarchyHelper.isCreatedObject(ast.getReplacement(), change.getValue())>
    <#assign containsMovedNodes = true>
  </#if>
</#list>
<#-- An object, which is only used as template for copies, is never part of the model. Thus, it is not
     notified (otherwise, it would remain in the indices, as it is never attached and detached).
     Besides explicit copies, the copy of a value outside a list into each object of a list is
     always a copy (s. ChangeAttributeValueList). -->
<#assign usages = 0>
<#assign copies = 0>
<#list ast.getReplacement().getChangesList() as change>
  <#if change.isPresentValue() && change.getValue() == create.getName()>
    <#assign usages = usages + 1>
    <#if change.isCopy() || (change.isComposite() && change.isObjectWithinList() && change.isAttributeIterated()
        && !change.isValueWithinList() && !hierarchyHelper.isCreatedObject(ast.getReplacement(), change.getObjectName()))>
      <#assign copies = copies + 1>
    </#if>
  </#if>
</#list>
<#assign isOnlyCopied = usages gt 0 && usages == copies>

  <#if !isWithinList>
  if (!is_${create.getName()}_fix) {
    <#if create.getFactoryName() != "__missing">
      List<Consumer<ASTNode>> delayedAttachmentNotifications = new ArrayList<>();
      ${create.getType()}Builder builder = ${create.getFactoryName()}.${create.getSimpleType()?keep_after("AST")?uncap_first}Builder();
      <#list ast.getReplacement().getChangesList() as change>
        <#if change.getObjectName() == create.getName()>
          <#if change.isPresentValue()>
            <#assign isOptionalValue = false>
            <#if change.isPrimitiveType()>
              <#assign changeGetValue = change.getValue()>
            <#elseif change.isValueStringList()>
              <#assign changeGetValue = change.getValue()>
            <#elseif change.isValueWithinList()>
              <#-- the value is a list child: add all matched elements in match order -->
              <#assign listParent = hierarchyHelper.getListParent(change.getValue())>
              <#if listParent?? && hierarchyHelper.isWithinOptionalStructure(listParent)>
                <#-- opt [[ list [[ X ]] ]]: get_X() returns Optional<List<T>> -->
                <#assign listExpr = "get_${change.getValue()}().orElse(Collections.emptyList())">
              <#elseif change.isValueWithinOpt()>
                <#-- list [[ opt [[ X ]] ]]: get_X() returns List<Optional<T>> -->
                <#assign listExpr = "get_${change.getValue()}().stream().flatMap(Optional::stream).toList()">
              <#else>
                <#-- list [[ X ]]: get_X() returns List<T> -->
                <#assign listExpr = "get_${change.getValue()}()">
              </#if>
            <#else>
              <#assign changeGetValue = "m.${change.getValue()}">
              <#if hierarchyHelper.isWithinOptionalStructure(change.getObjectName()) || change.valueWithinOpt>
                <#-- the value (and all notifications about it) is only added if it is present -->
                <#assign isOptionalValue = true>
                <#assign optionalValue = changeGetValue>
                <#assign changeGetValue += ".get()">
              </#if>
            </#if>
      <#-- In case we attach an AST node to a newly created object, the ModelAccessor must be notified
           However this can only happen, after the new parent node is fully constructed by calling
           the build method.
           To circumvent this, we delay the notifications by storing them in an intermediate supplier
           that is applied after the object is fully constructed. -->
            <#if !change.isPrimitiveType() && !change.isValueStringList() && change.isValueWithinList()>
      for (${change.getType()} d : ${listExpr}) {
              <#if change.isCopy()>
        ${change.getType()} newValue = d.deepClone();
        delayedAttachmentNotifications.add(p -> notifyDeepClone(newValue));
              <#else>
        ${change.getType()} newValue = d;
              </#if>
        builder.${change.getSetter()}(newValue);
              <#if change.isAttributeIterated()>
        <#-- determine the index per element, as the list is already complete when the notification is sent -->
        int valIdx = builder.${change.getGetter()}().size() - 1;
        delayedAttachmentNotifications.add(p -> this.modelAccessor.notifyListModification(p, "${change.getAttributeName()}", valIdx, ModificationOp.SET, null, newValue));
              <#else>
        delayedAttachmentNotifications.add(p -> this.modelAccessor.notifyModification(p, "${change.getAttributeName()}", ModificationOp.SET, null, newValue));
              </#if>
        delayedAttachmentNotifications.add(p -> this.modelAccessor.notifyNodeAttach(newValue, p));
      }
            <#else>
      <#-- each change gets its own block, so the local variables of several changes do not clash -->
      {
              <#if isOptionalValue>
      if (${optionalValue}.isPresent()) {
              </#if>
              <#if change.isCopy()>
        ${change.getValueType()} newValue = ${changeGetValue}.deepClone();
        delayedAttachmentNotifications.add(p -> notifyDeepClone(newValue));
              <#else>
        var newValue = ${changeGetValue};
              </#if>
        builder.${change.getSetter()}(newValue);
              <#if change.isAttributeIterated()>
        <#-- determine the index now, as the list is already complete when the notification is sent -->
        int valIdx = builder.${change.getGetter()}().size() - 1;
        delayedAttachmentNotifications.add(p -> this.modelAccessor.notifyListModification(p, "${change.getAttributeName()}", valIdx, ModificationOp.SET, null, newValue));
              <#else>
        delayedAttachmentNotifications.add(p -> this.modelAccessor.notifyModification(p, "${change.getAttributeName()}", ModificationOp.SET, null, newValue));
              </#if>
              <#if change.isCopy() || hierarchyHelper.isCreatedObject(ast.getReplacement(), change.getValue())
                  || (change.isComposite() && !change.isPrimitiveType() && !change.isValueStringList())>
        delayedAttachmentNotifications.add(p -> this.modelAccessor.notifyNodeAttach(newValue, p));
              </#if>
              <#if isOptionalValue>
      }
              </#if>
      }
            </#if>
          <#else>
      builder.${change.getSetter()}();
          </#if>
        </#if>
      </#list>
      m.${create.getName()} = <#if isWithinOpt>Optional.of(</#if>builder.build()<#if isWithinOpt>)</#if>;
      <#if isOnlyCopied>
      // ${create.getName()} is only a template for copies and is not part of the model
      <#else>
      this.modelAccessor.notifyNodeCreation(m.${create.getName()}<#if isWithinOpt>.get()</#if>);
      </#if>
      <#if isOnlyCopied>
      <#elseif containsMovedNodes>
      movedNodeNotifications.add(() -> delayedAttachmentNotifications.forEach(n -> n.accept(m.${create.getName()}<#if isWithinOpt>.get()</#if>)));
      <#else>
      delayedAttachmentNotifications.forEach(n -> n.accept(m.${create.getName()}<#if isWithinOpt>.get()</#if>));
      </#if>
  <#else>
    // TODO: There exists no builder for ${create.getType()}s - check if this is set from external
  </#if>
  } else {
    // the object was set from external
    notifyCreationIfUnknown((ASTNode) ${create.getName()}_candidates.get(0));
    m.${create.getName()} = <#if isWithinOpt>Optional.of(</#if>(${create.getType()}) ${create.getName()}_candidates.get(0)<#if isWithinOpt>)</#if>;
  }
  <#else>
  <#assign listParent = hierarchyHelper.getListParent(create.getName())>
  if (!is_${create.getName()}_fix) {
    for (Match${listParent} list : get_${listParent}()) {
      list.${create.getName()} = <#if isWithinOpt>Optional.of(</#if>${create.getFactoryName()}.create${create.getSimpleType()}()<#if isWithinOpt>)</#if>;
    }
  } else {
    // the objects were set from external
    for (Match${listParent} list : get_${listParent}()) {
      notifyCreationIfUnknown((ASTNode) ${create.getName()}_candidates.get(get_${listParent}().indexOf(list)));
      list.${create.getName()} = <#if isWithinOpt>Optional.of(</#if>(${create.getType()}) ${create.getName()}_candidates.get(get_${listParent}().indexOf(list))<#if isWithinOpt>)</#if>;
    }
  }
  </#if>
  </#list>
