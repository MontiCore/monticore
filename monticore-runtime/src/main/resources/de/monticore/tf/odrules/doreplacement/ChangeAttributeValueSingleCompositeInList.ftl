<#-- (c) https://github.com/MontiCore/monticore -->
${signature("ruleClassName")}

// Composition points on an object in a list
<#if ast.attributeIterated && !ast.isPresentValue()>
    // attribute is a list
    // no value is given -> deletion
    <#if ast.isOldValueWithinOpt()>if(${ast.getOldValueGetter()?replace(".get()",".isPresent()")})</#if>
    for (${ast.getType()} d : ${ast.getOldValueGetter()}) {
      int valIdx = ${ast.getObjectGetter()}.${ast.getGetter()}().indexOf(d);
      m.${ast.getObjectName()}_${ast.getOldValue()}_before.put(d, valIdx);

      ${ast.getObjectGetter()}.${ast.getGetter()}().remove(d);

      this.modelAccessor.notifyListModification(${ast.getObjectGetter()}, "${ast.getAttributeName()}", valIdx, ModificationOp.UNSET, d, null);
      this.modelAccessor.notifyNodeDetach(d, ${ast.getObjectGetter()});
    }
<#elseif ast.attributeIterated && !ast.copy>
    // attribute is a list
    // a value is given -> change to new objects
    <#if ast.isValueWithinOpt()>if(${ast.getValueGetter()?replace(".get()",".isPresent()")})</#if>
    for (${ast.getType()} d : ${ast.getValueGetter()}) {
      ${ast.getObjectGetter()}.${ast.getSetter()}(d);

      int valIdx = ${ast.getObjectGetter()}.${ast.getGetter()}().indexOf(d);
      m.${ast.getObjectName()}_${ast.getValue()}_before.put(d, valIdx);

      this.modelAccessor.notifyListModification(${ast.getObjectGetter()}, "${ast.getAttributeName()}", valIdx, ModificationOp.SET, null, d);
      this.modelAccessor.notifyNodeAttach(d, ${ast.getObjectGetter()});
  }
<#elseif ast.attributeIterated && ast.copy>
    // attribute is a list
    // Make a copy
    <#if ast.isValueWithinOpt()>if(${ast.getValueGetter()?replace(".get()",".isPresent()")})</#if>
    for (${ast.getType()} d : ${ast.getValueGetter()}) {
      ${ast.getType()} d_copy = d.deepClone();
      ${ast.getObjectGetter()}.${ast.getSetter()}(d_copy);

      int valIdx = ${ast.getObjectGetter()}.${ast.getGetter()}().indexOf(d_copy);
      m.${ast.getObjectName()}_${ast.getValue()}_before.put(d_copy, valIdx);

      notifyDeepClone(d_copy);
      this.modelAccessor.notifyListModification(${ast.getObjectGetter()}, "${ast.getAttributeName()}", valIdx, ModificationOp.SET, null, d_copy);
      this.modelAccessor.notifyNodeAttach(d_copy, ${ast.getObjectGetter()});
    }
<#elseif !ast.attributeIterated && !ast.isPresentValue()>
    // single attribute (no list)
    // no value is given -> deletion
    <#if ast.isOldValueWithinOpt()>if(${ast.getOldValueGetter()?replace(".get()",".isPresent()")})</#if>
    for (${ast.getType()} d : ${ast.getOldValueGetter()}) {
      m.${ast.getObjectName()}_${ast.getOldValue()}_before = d;
      ${ast.getObjectGetter()}.${ast.getSetter()}Absent();

      this.modelAccessor.notifyModification(${ast.getObjectGetter()}, "${ast.getAttributeName()}", ModificationOp.UNSET, d, null);
      this.modelAccessor.notifyNodeDetach(d, ${ast.getObjectGetter()});
    }
<#elseif !ast.attributeIterated && !ast.copy>
    // single attribute (no list)
    // a different value was given, thus, change the object
    <#if ast.isValueWithinOpt()>if(${ast.getValueGetter()?replace(".get()",".isPresent()")})</#if>
    for (${ast.getType()} d : ${ast.getValueGetter()}) {
      // remember the old value (null, if there is none) to restore it when undoing the replacement
      m.${ast.getObjectName()}_${ast.getValue()}_before = <#if ast.attributeOptional>${ast.getObjectGetter()}.${ast.getGetIsPresent()} ? ${ast.getObjectGetter()}.${ast.getGetter()}() : null<#else>${ast.getObjectGetter()}.${ast.getGetter()}()</#if>;
      ${ast.getObjectGetter()}.${ast.getSetter()}(d);

      this.modelAccessor.notifyModification(${ast.getObjectGetter()}, "${ast.getAttributeName()}", m.${ast.getObjectName()}_${ast.getValue()}_before == null ? ModificationOp.SET : ModificationOp.REPLACE, m.${ast.getObjectName()}_${ast.getValue()}_before, d);
      // as for lists: the replaced value is detached after the modification (and before the new value is attached)
      if (m.${ast.getObjectName()}_${ast.getValue()}_before != null && m.${ast.getObjectName()}_${ast.getValue()}_before != d) {
        this.modelAccessor.notifyNodeDetach(m.${ast.getObjectName()}_${ast.getValue()}_before, ${ast.getObjectGetter()});
      }
      this.modelAccessor.notifyNodeAttach(d, ${ast.getObjectGetter()});
    }
<#elseif !ast.attributeIterated && ast.copy>
    // single attribute (no list)
    // Make a copy
    <#if ast.isValueWithinOpt()>if(${ast.getValueGetter()?replace(".get()",".isPresent()")})</#if>
    for (${ast.getType()} d : ${ast.getValueGetter()}) {
      // remember the old value (null, if there is none) to restore it when undoing the replacement
      m.${ast.getObjectName()}_${ast.getValue()}_before = <#if ast.attributeOptional>${ast.getObjectGetter()}.${ast.getGetIsPresent()} ? ${ast.getObjectGetter()}.${ast.getGetter()}() : null<#else>${ast.getObjectGetter()}.${ast.getGetter()}()</#if>;
      ${ast.getType()} d_copy = d.deepClone();
      ${ast.getObjectGetter()}.${ast.getSetter()}(d_copy);

      notifyDeepClone(d_copy);
      this.modelAccessor.notifyModification(${ast.getObjectGetter()}, "${ast.getAttributeName()}", m.${ast.getObjectName()}_${ast.getValue()}_before == null ? ModificationOp.SET : ModificationOp.REPLACE, m.${ast.getObjectName()}_${ast.getValue()}_before, d_copy);
      // as for lists: the replaced value is detached after the modification (and before the copy is attached)
      if (m.${ast.getObjectName()}_${ast.getValue()}_before != null) {
        this.modelAccessor.notifyNodeDetach(m.${ast.getObjectName()}_${ast.getValue()}_before, ${ast.getObjectGetter()});
      }
      this.modelAccessor.notifyNodeAttach(d_copy, ${ast.getObjectGetter()});
    }
</#if>
