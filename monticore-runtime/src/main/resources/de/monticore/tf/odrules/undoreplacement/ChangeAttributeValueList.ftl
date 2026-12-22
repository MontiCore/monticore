<#-- (c) https://github.com/MontiCore/monticore -->
  // a composition is changed

<#if ast.attributeIterated && !ast.isPresentValue()>
  // in a list is changed
  // attribute is a list
  // no value is given -> undo deletion
    <#if ast.oldValueWithinOpt>
  for (int i = ${ast.getOldValueGetter()}.size() - 1; i >= 0; i--) {
    Optional<${ast.getType()}> d = ${ast.getOldValueGetter()}.get(i);
    if (d.isPresent()) {
      ${ast.getObjectGetter()}.get(${ast.getOldValueGetter()}.indexOf(d)).${ast.getGetter()}().add(m.${ast.getObjectName()}_${ast.getOldValue()}_before.get(d.get()), d.get());

      notifyCreationIfUnknown(d.get());
      this.modelAccessor.notifyListModification(${ast.getObjectGetter()}.get(${ast.getOldValueGetter()}.indexOf(d)), "${ast.getAttributeName()}", m.${ast.getObjectName()}_${ast.getOldValue()}_before.get(d.get()), ModificationOp.SET, null, d.get());
      this.modelAccessor.notifyNodeAttach(d.get(), ${ast.getObjectGetter()}.get(${ast.getOldValueGetter()}.indexOf(d)));
    }
  }
    <#else>
  for (int i = ${ast.getOldValueGetter()}.size() - 1; i >= 0; i--) {
    ${ast.getType()} d = ${ast.getOldValueGetter()}.get(i);
    ${ast.getObjectGetter()}.get(${ast.getOldValueGetter()}.indexOf(d)).${ast.getGetter()}().add(m.${ast.getObjectName()}_${ast.getOldValue()}_before.get(d), d);

    notifyCreationIfUnknown(d);
    this.modelAccessor.notifyListModification(${ast.getObjectGetter()}.get(${ast.getOldValueGetter()}.indexOf(d)), "${ast.getAttributeName()}", m.${ast.getObjectName()}_${ast.getOldValue()}_before.get(d), ModificationOp.SET, null, d);
    this.modelAccessor.notifyNodeAttach(d, ${ast.getObjectGetter()}.get(${ast.getOldValueGetter()}.indexOf(d)));
  }
    </#if>
<#elseif ast.attributeIterated && !ast.isValueWithinList() >
  // in a list is changed
  // attribute is a list
  // Left side in a List but right side is not
  // every object got its own copy: remove the copies, which the object contains
  for(int i = 0; i < ${ast.getObjectGetter()}.size(); i++){
    for (${ast.getType()} d_copy : m.${ast.getObjectName()}_${ast.getValue()}_before.keySet()) {
      int valIdx = ${ast.getObjectGetter()}.get(i).${ast.getGetter()}().indexOf(d_copy);
      if (valIdx < 0) {
        continue;
      }
      ${ast.getObjectGetter()}.get(i).${ast.getUnsetter()}(d_copy);

      this.modelAccessor.notifyListModification(${ast.getObjectGetter()}.get(i), "${ast.getAttributeName()}", valIdx, ModificationOp.UNSET, d_copy, null);
      this.modelAccessor.notifyNodeDetach(d_copy, ${ast.getObjectGetter()}.get(i));
    }
  }
<#elseif ast.attributeIterated && !ast.copy>
  // in a list is changed
  // attribute is a list
  // a value was given -> undo change
  for (${ast.getType()} d : m.${ast.getObjectName()}_${ast.getValue()}_before.keySet()) {
    int baseValIdx = ${ast.getValueGetter()}.indexOf(d);
    int valIdx = ${ast.getObjectGetter()}.get(baseValIdx).${ast.getGetter()}().indexOf(d);
    ${ast.getObjectGetter()}.get(baseValIdx).${ast.getUnsetter()}(d);

    this.modelAccessor.notifyListModification(${ast.getObjectGetter()}.get(baseValIdx), "${ast.getAttributeName()}", valIdx, ModificationOp.UNSET, d, null);
    this.modelAccessor.notifyNodeDetach(d, ${ast.getObjectGetter()}.get(baseValIdx));
  }
<#elseif ast.attributeIterated && ast.copy>
  // in a list is changed
  // attribute is a list
  // delete copied items
  // remove each copy from the object it was added to (the index is determined before the removal)
  for (${ast.getType()} d : ${ast.getValueGetter()}) {
    ${ast.getObjectType()} ${ast.getObjectName()} = ${ast.getObjectGetter()}.get(${ast.getValueGetter()}.indexOf(d));
    for (${ast.getType()} d_copy : m.${ast.getObjectName()}_${ast.getValue()}_before.keySet()) {
      int valIdx = ${ast.getObjectName()}.${ast.getGetter()}().indexOf(d_copy);
      if (valIdx < 0) {
        continue;
      }
      ${ast.getObjectName()}.${ast.getUnsetter()}(d_copy);

      this.modelAccessor.notifyListModification(${ast.getObjectName()}, "${ast.getAttributeName()}", valIdx, ModificationOp.UNSET, d_copy, null);
      this.modelAccessor.notifyNodeDetach(d_copy, ${ast.getObjectName()});
    }
  }


<#elseif !ast.attributeIterated && !ast.isPresentValue()>
  // single attribute (no list)
  // no value was given -> undo deletion
  for (${ast.getObjectType()} d : m.${ast.getObjectName()}_${ast.getOldValue()}_before.keySet()) {
    d.${ast.getSetter()}(m.${ast.getObjectName()}_${ast.getOldValue()}_before.get(d));

    notifyCreationIfUnknown(d.${ast.getGetter()}());
    this.modelAccessor.notifyModification(d, "${ast.getAttributeName()}", ModificationOp.SET, null, d.${ast.getGetter()}());
    this.modelAccessor.notifyNodeAttach(d.${ast.getGetter()}(), d);
  }
<#elseif !ast.attributeIterated && !ast.isValueWithinList()>
  // single attribute (not in a list)
  // Not possible, the right side has to be in a list when the left side is
  for (${ast.getObjectType()} d : m.${ast.getObjectName()}_${ast.getValue()}_before.keySet()) {
    ${ast.getValueType()} oldVal = d.${ast.getGetter()}();
    d.${ast.getSetter()}(m.${ast.getObjectName()}_${ast.getValue()}_before.get(d));

    this.modelAccessor.notifyModification(d, "${ast.getAttributeName()}", ModificationOp.REPLACE, oldVal, d.${ast.getGetter()}());
    this.modelAccessor.notifyNodeAttach(m.${ast.getObjectName()}_${ast.getValue()}_before.get(d), d);
  }
<#elseif !ast.attributeIterated && !ast.copy>
  // single attribute (not in a list)
  // a value is given -> undo change
  List<${ast.getType()}> ${ast.getObjectName()}_${ast.getValue()}_values = ${ast.getValueGetter()};
  List<${ast.getObjectType()}> ${ast.getObjectName()}_${ast.getValue()}_objects = ${ast.getObjectGetter()};
  // in reverse order, as a value may have been moved from an object changed before
  for (int i = Math.min(${ast.getObjectName()}_${ast.getValue()}_values.size(), ${ast.getObjectName()}_${ast.getValue()}_objects.size()) - 1; i >= 0; i--) {
    ${ast.getType()} d = ${ast.getObjectName()}_${ast.getValue()}_values.get(i);
    ${ast.getObjectType()} ${ast.getObjectName()} = ${ast.getObjectName()}_${ast.getValue()}_objects.get(i);
    // as for lists: modification, detachment of the removed value, attachment of the restored value
    if (m.${ast.getObjectName()}_${ast.getValue()}_before.containsKey(${ast.getObjectName()})) {
      ${ast.getObjectName()}.${ast.getSetter()}(m.${ast.getObjectName()}_${ast.getValue()}_before.get(${ast.getObjectName()}));
      // the restored value was removed from the indices at the end of the replacement
      notifyCreationIfUnknown(${ast.getObjectName()}.${ast.getGetter()}());
      this.modelAccessor.notifyModification(${ast.getObjectName()}, "${ast.getAttributeName()}", ModificationOp.REPLACE, d, ${ast.getObjectName()}.${ast.getGetter()}());
      this.modelAccessor.notifyNodeDetach(d, ${ast.getObjectName()});
      this.modelAccessor.notifyNodeAttach(${ast.getObjectName()}.${ast.getGetter()}(), ${ast.getObjectName()});
    } else {
      ${ast.getObjectName()}.${ast.getSetter()}Absent();
      this.modelAccessor.notifyModification(${ast.getObjectName()}, "${ast.getAttributeName()}", ModificationOp.UNSET, d, null);
      this.modelAccessor.notifyNodeDetach(d, ${ast.getObjectName()});
    }
  }
<#elseif !ast.attributeIterated && ast.copy>
  // single attribute (not in a list)
  // undo copy
  List<${ast.getType()}> ${ast.getObjectName()}_${ast.getValue()}_values = ${ast.getValueGetter()};
  List<${ast.getObjectType()}> ${ast.getObjectName()}_${ast.getValue()}_objects = ${ast.getObjectGetter()};
  // in reverse order, as a value may have been moved from an object changed before
  for (int i = Math.min(${ast.getObjectName()}_${ast.getValue()}_values.size(), ${ast.getObjectName()}_${ast.getValue()}_objects.size()) - 1; i >= 0; i--) {
    ${ast.getType()} d = ${ast.getObjectName()}_${ast.getValue()}_values.get(i);
    ${ast.getObjectType()} ${ast.getObjectName()} = ${ast.getObjectName()}_${ast.getValue()}_objects.get(i);
    if (m.${ast.getObjectName()}_${ast.getValue()}_before.containsKey(${ast.getObjectName()})) {
      var d_copy = ${ast.getObjectName()}.${ast.getGetter()}();
      ${ast.getObjectName()}.${ast.getSetter()}(m.${ast.getObjectName()}_${ast.getValue()}_before.get(${ast.getObjectName()}));

      // the restored value was removed from the indices at the end of the replacement
      notifyCreationIfUnknown(${ast.getObjectName()}.${ast.getGetter()}());
      // as for lists: modification, detachment of the copy, attachment of the restored value
      this.modelAccessor.notifyModification(${ast.getObjectName()}, "${ast.getAttributeName()}", ModificationOp.REPLACE, d_copy, ${ast.getObjectName()}.${ast.getGetter()}());
      this.modelAccessor.notifyNodeDetach(d_copy, ${ast.getObjectName()});
      this.modelAccessor.notifyNodeAttach(${ast.getObjectName()}.${ast.getGetter()}(), ${ast.getObjectName()});
    } else {
      if(${ast.getObjectName()}.${ast.getGetIsPresent()}) {
        var d_copy = ${ast.getObjectName()}.${ast.getGetter()}();
        ${ast.getObjectName()}.${ast.getSetter()}Absent();
        this.modelAccessor.notifyModification(${ast.getObjectName()}, "${ast.getAttributeName()}", ModificationOp.UNSET, d_copy, null);
        this.modelAccessor.notifyNodeDetach(d_copy, ${ast.getObjectName()});
      }
    }
  }
</#if>
