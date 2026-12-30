<#-- (c) https://github.com/MontiCore/monticore -->
// in a list is changed

<#if ast.attributeIterated && !ast.isPresentValue()>
  // attribute is a list
  // no value is given -> deletion
    <#if ast.oldValueWithinOpt>
  for (Optional<${ast.getType()}> d : ${ast.getOldValueGetter()}) {
    if(d.isPresent()) {
      int valIdx = ${ast.getObjectGetter()}.get(${ast.getOldValueGetter()}.indexOf(d)).${ast.getGetter()}().indexOf(d.get());
      m.${ast.getObjectName()}_${ast.getOldValue()}_before.put(d.get(), valIdx);

      ${ast.getObjectGetter()}.get(${ast.getOldValueGetter()}.indexOf(d)).${ast.getGetter()}().remove(d.get());

      this.modelAccessor.notifyListModification(${ast.getObjectGetter()}.get(${ast.getOldValueGetter()}.indexOf(d)), "${ast.getAttributeName()}", valIdx, ModificationOp.UNSET, d.get(), null);
      this.modelAccessor.notifyNodeDetach(d.get(), ${ast.getObjectGetter()}.get(${ast.getOldValueGetter()}.indexOf(d)));
    }
  }
    <#else>
  for (${ast.getType()} d : ${ast.getOldValueGetter()}) {
    int valIdx = ${ast.getObjectGetter()}.get(${ast.getOldValueGetter()}.indexOf(d)).${ast.getGetter()}().indexOf(d);
    m.${ast.getObjectName()}_${ast.getOldValue()}_before.put(d, valIdx);

    ${ast.getObjectGetter()}.get(${ast.getOldValueGetter()}.indexOf(d)).${ast.getGetter()}().remove(d);

    this.modelAccessor.notifyListModification(${ast.getObjectGetter()}.get(${ast.getOldValueGetter()}.indexOf(d)), "${ast.getAttributeName()}", valIdx, ModificationOp.UNSET, d, null);
    this.modelAccessor.notifyNodeDetach(d, ${ast.getObjectGetter()}.get(${ast.getOldValueGetter()}.indexOf(d)));
  }
    </#if>
<#elseif ast.attributeIterated && !ast.isValueWithinList() >
  // in a list is changed
  // attribute is a list
  // Left side in a List but right side is not
  for(int i = 0; i < ${ast.getObjectGetter()}.size(); i++){
    ${ast.getType()} d_copy = ${ast.getValueGetter()}.deepClone();
    ${ast.getObjectGetter()}.get(i).${ast.getSetter()}(d_copy);

    int valIdx = ${ast.getObjectGetter()}.get(i).${ast.getGetter()}().indexOf(d_copy);
    m.${ast.getObjectName()}_${ast.getValue()}_before.put(d_copy, valIdx);

    notifyDeepClone(d_copy);
    this.modelAccessor.notifyListModification(${ast.getObjectGetter()}.get(i), "${ast.getAttributeName()}", valIdx, ModificationOp.SET, null, d_copy);
    this.modelAccessor.notifyNodeAttach(d_copy, ${ast.getObjectGetter()}.get(i));
  }
<#elseif ast.attributeIterated && !ast.copy>
  // attribute is a list
  // a value is given -> change to new objects
  for (${ast.getType()} d : ${ast.getValueGetter()}) {
    ${ast.getObjectGetter()}.get(${ast.getValueGetter()}.indexOf(d)).${ast.getSetter()}(d);

    int valIdx = ${ast.getObjectGetter()}.get(${ast.getValueGetter()}.indexOf(d)).${ast.getGetter()}().indexOf(d);
    m.${ast.getObjectName()}_${ast.getValue()}_before.put(d, valIdx);

    // TODO: REPLACE instead of SET modification??
    this.modelAccessor.notifyListModification(${ast.getObjectGetter()}.get(${ast.getValueGetter()}.indexOf(d)), "${ast.getAttributeName()}", valIdx, ModificationOp.SET, null, d);
    this.modelAccessor.notifyNodeAttach(d, ${ast.getObjectGetter()}.get(${ast.getValueGetter()}.indexOf(d)));
  }
<#elseif ast.attributeIterated && ast.copy>
  // attribute is a list
  // copy attribute
  for (${ast.getType()} d : ${ast.getValueGetter()}) {
    ${ast.getType()} d_copy = d.deepClone();
    ${ast.getObjectGetter()}.get(${ast.getValueGetter()}.indexOf(d)).${ast.getSetter()}(d_copy);

    int valIdx = ${ast.getObjectGetter()}.get(${ast.getValueGetter()}.indexOf(d)).${ast.getGetter()}().indexOf(d_copy);
    m.${ast.getObjectName()}_${ast.getValue()}_before.put(d_copy, valIdx);

    // TODO: REPLACE instead of SET modification??
    notifyDeepClone(d_copy);
    this.modelAccessor.notifyListModification(${ast.getObjectGetter()}.get(${ast.getValueGetter()}.indexOf(d)), "${ast.getAttributeName()}", valIdx, ModificationOp.SET, null, d_copy);
    this.modelAccessor.notifyNodeAttach(d_copy, ${ast.getObjectGetter()}.get(${ast.getValueGetter()}.indexOf(d)));
  }
<#elseif !ast.attributeIterated && !ast.isPresentValue()>
  // single attribute (no list)
  // no value was given -> deletion
  for (${ast.getType()} d : ${ast.getOldValueGetter()}) {
    // the object is the one containing the value: the lists of the objects and the values are not
    // aligned, if the link crosses two lists
    ${ast.getObjectType()} ${ast.getObjectName()} = null;
    for (${ast.getObjectType()} ${ast.getObjectName()}_cand : ${ast.getObjectGetter()}) {
      if (<#if ast.attributeOptional>${ast.getObjectName()}_cand.${ast.getGetIsPresent()} && </#if>${ast.getObjectName()}_cand.${ast.getGetter()}() == d) {
        ${ast.getObjectName()} = ${ast.getObjectName()}_cand;
        break;
      }
    }
    if (${ast.getObjectName()} == null) {
      continue;
    }
    <#if ast.attributeOptional>
    if (${ast.getObjectName()}.${ast.getGetIsPresent()}) {
      m.${ast.getObjectName()}_${ast.getOldValue()}_before.put(${ast.getObjectName()}, ${ast.getObjectName()}.${ast.getGetter()}());
      ${ast.getObjectName()}.${ast.getSetter()}Absent();

      // as for lists: the modification precedes the detachment
      this.modelAccessor.notifyModification(${ast.getObjectName()}, "${ast.getAttributeName()}", ModificationOp.UNSET, d, null);
      this.modelAccessor.notifyNodeDetach(d, ${ast.getObjectName()});
    }
    <#else>
    m.${ast.getObjectName()}_${ast.getOldValue()}_before.put(${ast.getObjectName()}, ${ast.getObjectName()}.${ast.getGetter()}());
    this.modelAccessor.notifyNodeDetach(d, ${ast.getObjectName()});
    </#if>
  }


<#elseif !ast.attributeIterated && !ast.isValueWithinList()>
  // single attribute (not in a list)
  // Not possible, the right side has to be in a list when the left side is
  for(int i = 0; i < ${ast.getObjectGetter()}.size(); i++){
    <#if ast.attributeOptional>if (${ast.getObjectGetter()}.get(i).${ast.getGetIsPresent()})</#if>
      m.${ast.getObjectName()}_${ast.getValue()}_before.put(${ast.getObjectGetter()}.get(i), ${ast.getObjectGetter()}.get(i).${ast.getGetter()}());
    ${ast.getObjectGetter()}.get(i).${ast.getSetter()}(${ast.getValueGetter()});

    this.modelAccessor.notifyModification(${ast.getObjectGetter()}.get(i), "${ast.getAttributeName()}", ModificationOp.REPLACE, m.${ast.getObjectName()}_${ast.getValue()}_before.get(${ast.getObjectGetter()}.get(i)), ${ast.getValueGetter()});
    this.modelAccessor.notifyNodeAttach(${ast.getValueGetter()}, ${ast.getObjectGetter()}.get(i));
  }
<#elseif !ast.attributeIterated && !ast.copy>
  // single attribute (not in a list)
  // a value is given -> change from to new objects
  List<${ast.getType()}> ${ast.getObjectName()}_${ast.getValue()}_values = ${ast.getValueGetter()};
  List<${ast.getObjectType()}> ${ast.getObjectName()}_${ast.getValue()}_objects = ${ast.getObjectGetter()};
  // the lists of the objects and the values may differ in size, if the link crosses two lists
  for (int i = 0; i < Math.min(${ast.getObjectName()}_${ast.getValue()}_values.size(), ${ast.getObjectName()}_${ast.getValue()}_objects.size()); i++) {
    ${ast.getType()} d = ${ast.getObjectName()}_${ast.getValue()}_values.get(i);
    ${ast.getObjectType()} ${ast.getObjectName()} = ${ast.getObjectName()}_${ast.getValue()}_objects.get(i);
    <#if ast.attributeOptional>if (${ast.getObjectName()}.${ast.getGetIsPresent()}) {</#if>
      m.${ast.getObjectName()}_${ast.getValue()}_before.put(${ast.getObjectName()}, ${ast.getObjectName()}.${ast.getGetter()}());
    <#if ast.attributeOptional>}</#if>
    ASTNode replacedValue = m.${ast.getObjectName()}_${ast.getValue()}_before.get(${ast.getObjectName()});
    ${ast.getObjectName()}.${ast.getSetter()}(d);

    this.modelAccessor.notifyModification(${ast.getObjectName()}, "${ast.getAttributeName()}", replacedValue == null ? ModificationOp.SET : ModificationOp.REPLACE, replacedValue, d);
    // as for lists: the replaced value is detached after the modification (and before the new value is attached)
    if (replacedValue != null && replacedValue != d) {
      this.modelAccessor.notifyNodeDetach(replacedValue, ${ast.getObjectName()});
    }
    this.modelAccessor.notifyNodeAttach(d, ${ast.getObjectName()});
  }
<#elseif !ast.attributeIterated && ast.copy>
  // single attribute (not in a list)
  // Make a copy
  List<${ast.getType()}> ${ast.getObjectName()}_${ast.getValue()}_values = ${ast.getValueGetter()};
  List<${ast.getObjectType()}> ${ast.getObjectName()}_${ast.getValue()}_objects = ${ast.getObjectGetter()};
  // the lists of the objects and the values may differ in size, if the link crosses two lists
  for (int i = 0; i < Math.min(${ast.getObjectName()}_${ast.getValue()}_values.size(), ${ast.getObjectName()}_${ast.getValue()}_objects.size()); i++) {
    ${ast.getType()} d = ${ast.getObjectName()}_${ast.getValue()}_values.get(i);
    ${ast.getObjectType()} ${ast.getObjectName()} = ${ast.getObjectName()}_${ast.getValue()}_objects.get(i);
    <#if ast.attributeOptional>if (${ast.getObjectName()}.${ast.getGetIsPresent()}) {</#if>
      m.${ast.getObjectName()}_${ast.getValue()}_before.put(${ast.getObjectName()}, ${ast.getObjectName()}.${ast.getGetter()}());
    <#if ast.attributeOptional>}</#if>

    ASTNode replacedValue = m.${ast.getObjectName()}_${ast.getValue()}_before.get(${ast.getObjectName()});
    ${ast.getType()} d_copy = d.deepClone();
    ${ast.getObjectName()}.${ast.getSetter()}(d_copy);

    notifyDeepClone(d_copy);
    this.modelAccessor.notifyModification(${ast.getObjectName()}, "${ast.getAttributeName()}", replacedValue == null ? ModificationOp.SET : ModificationOp.REPLACE, replacedValue, d_copy);
    // as for lists: the replaced value is detached after the modification (and before the copy is attached)
    if (replacedValue != null) {
      this.modelAccessor.notifyNodeDetach(replacedValue, ${ast.getObjectName()});
    }
    this.modelAccessor.notifyNodeAttach(d_copy, ${ast.getObjectName()});
  }
</#if>
