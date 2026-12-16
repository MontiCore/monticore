<#-- (c) https://github.com/MontiCore/monticore -->
${tc.signature("s2jAttr", "millName")}
  if(null == ${s2jAttr}) {
    //initialize on demand to avoid cyclic constructor calls
    ${s2jAttr} = ${millName}.symbols2Json();
  }
 return ${s2jAttr};