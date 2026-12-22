<#-- (c) https://github.com/MontiCore/monticore -->
${signature("ruleClassName")}


// composition points on an object not in a list
<#if ast.attributeIterated && !ast.isPresentValue()>
    // attribute is a list
    // no value is given -> deletion
    <#if ast.isOldValueWithinOpt()>if(m.${ast.getOldValue()}.isPresent()) {</#if>
    m.${ast.getObjectName()}_${ast.getOldValue()}_before_pos = ${ast.getObjectGetter()}.${ast.getGetter()}().indexOf(${ast.getOldValueGetter()});
    ${ast.getObjectGetter()}.${ast.getUnsetter()}(${ast.getOldValueGetter()});

    this.modelAccessor.notifyListModification(${ast.getObjectGetter()}, "${ast.getAttributeName()}", m.${ast.getObjectName()}_${ast.getOldValue()}_before_pos, ModificationOp.UNSET, ${ast.getOldValueGetter()}, null);
    this.modelAccessor.notifyNodeDetach(${ast.getOldValueGetter()}, ${ast.getObjectGetter()});

    <#if ast.isOldValueWithinOpt()>}</#if>

<#elseif ast.attributeIterated && !ast.copy >
    // attribute is a list
    <#if ast.isValueWithinOpt()>if(m.${ast.getValue()}.isPresent()) {</#if>
    // a value is given -> add new object

    <#if ast.isPresentInsertPosition()>pos = ${ast.getInsertPosition()};</#if>
    ${ast.getObjectGetter()}.${ast.getSetter()}(
        <#if ast.isPresentInsertPosition()>pos,</#if>
        ${ast.getValueGetter()}
    );

    this.modelAccessor.notifyListModification(${ast.getObjectGetter()}, "${ast.getAttributeName()}", <#if ast.isPresentInsertPosition()>pos<#else>${ast.getObjectGetter()}.${ast.getGetter()}().size() - 1</#if>, ModificationOp.SET, null, ${ast.getValueGetter()});
    this.modelAccessor.notifyNodeAttach(${ast.getValueGetter()}, ${ast.getObjectGetter()});

    <#if ast.isValueWithinOpt()>}</#if>

<#elseif ast.attributeIterated && ast.copy >
    // attribute is a list
    // attribute needs to be copied
    <#if ast.isValueWithinOpt()>if(m.${ast.getValue()}.isPresent()) {</#if>

    ${ast.getType()} d = ${ast.getValueGetter()}.deepClone();
    <#if ast.isPresentInsertPosition()>
        pos = ${ast.getInsertPosition()};
        m.${ast.getObjectName()}_${ast.getValue()}_before.put( d, pos);
    <#else>
       m.${ast.getObjectName()}_${ast.getValue()}_before.put( d,  ${ast.getObjectGetter()}.${ast.getGetter()}().size());
    </#if>

    ${ast.getObjectGetter()}.${ast.getSetter()}(
        <#if ast.isPresentInsertPosition()>pos,</#if>
        d
    );

    notifyDeepClone(d);
    this.modelAccessor.notifyListModification(${ast.getObjectGetter()}, "${ast.getAttributeName()}", <#if ast.isPresentInsertPosition()>pos<#else>${ast.getObjectGetter()}.${ast.getGetter()}().size() - 1</#if>, ModificationOp.SET, null, d);
    this.modelAccessor.notifyNodeAttach(d, ${ast.getObjectGetter()});

    <#if ast.isValueWithinOpt()>}</#if>

<#elseif !ast.attributeIterated && !ast.isPresentValue()>
    // single attribute (no list)
    // no value should be set, thus, it is a deletion.
    <#if ast.isOldValueWithinOpt()>if(m.${ast.getOldValue()}.isPresent()) {</#if>

    // deletion of a list or single object
    // setting null here results in an Optional.empty()
    <#if ast.isAttributeOptional()>
        <#assign before = "m.${ast.getObjectName()}_${ast.getOldValue()}_before">
        ${before} = <#if ast.isPresentGetIsPresent()>${ast.getObjectGetter()}.${ast.getGetIsPresent()} ? ${ast.getObjectGetter()}.${ast.getGetter()}() : null<#else>${ast.getObjectGetter()}.${ast.getGetter()}()</#if>;
        ${ast.getObjectGetter()}.${ast.getSetter()}(null);

        // as for lists: the modification precedes the detachment
        this.modelAccessor.notifyModification(${ast.getObjectGetter()}, "${ast.getAttributeName()}", ModificationOp.UNSET, ${before}, null);
        if (${before} != null) {
            this.modelAccessor.notifyNodeDetach(${before}, ${ast.getObjectGetter()});
        }
    </#if>
    <#if ast.isOldValueWithinOpt()>}</#if>

<#elseif !ast.attributeIterated && ast.isPresentValue()>
    // single attribute (no list)
    // a different value was given, thus, change the object
    <#if ast.isValueWithinOpt()>if (m.${ast.getValue()}.isPresent()) {</#if>

    <#assign before = "m.${ast.getObjectName()}_${ast.getValue()}_before">
    // remember the old value (null, if there is none) to restore it when undoing the replacement
    <#if ast.isAttributeOptional()>
    ${before} = ${ast.getObjectGetter()}.${ast.getGetIsPresent()} ? ${ast.getObjectGetter()}.${ast.getGetter()}() : null;
    <#else>
    ${before} = ${ast.getObjectGetter()}.${ast.getGetter()}();
    </#if>

    <#-- an absent optional value is set, an existing one is replaced -->
    <#assign modificationOp = "${before} == null ? ModificationOp.SET : ModificationOp.REPLACE">
    <#if ast.copy>
    {
      <#-- own block, so the clones of several changes do not clash -->
      ${ast.getValueType()} clonedValue = ${ast.getValueGetter()}.deepClone();
      ${ast.getObjectGetter()}.${ast.getSetter()}(clonedValue);

      notifyDeepClone(clonedValue);
      this.modelAccessor.notifyModification(${ast.getObjectGetter()}, "${ast.getAttributeName()}", ${modificationOp}, ${before}, clonedValue);
      // as for lists: the replaced value is detached after the modification (and before the copy is attached)
      if (${before} != null) {
        this.modelAccessor.notifyNodeDetach(${before}, ${ast.getObjectGetter()});
      }
      this.modelAccessor.notifyNodeAttach(clonedValue, ${ast.getObjectGetter()});
    }
    <#else>
    ${ast.getObjectGetter()}.${ast.getSetter()}(${ast.getValueGetter()});
    this.modelAccessor.notifyModification(${ast.getObjectGetter()}, "${ast.getAttributeName()}", ${modificationOp}, ${before}, ${ast.getValueGetter()});
    // as for lists: the replaced value is detached after the modification (and before the new value is attached)
    if (${before} != null && ${before} != ${ast.getValueGetter()}) {
      this.modelAccessor.notifyNodeDetach(${before}, ${ast.getObjectGetter()});
    }
    this.modelAccessor.notifyNodeAttach(${ast.getValueGetter()}, ${ast.getObjectGetter()});
    </#if>

    <#if ast.isValueWithinOpt()>}</#if>

</#if>
