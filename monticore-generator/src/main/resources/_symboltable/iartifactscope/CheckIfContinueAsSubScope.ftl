<#-- (c) https://github.com/MontiCore/monticore -->
  if (this.isExportingSymbols()) {
    final String packageName = getPackageName();
    if (packageName.isEmpty()) {
      // symbol qualifier always contains default package (i.e., empty string)
      return true;
    }
    // Whether the package parts are the first parts of the symbol qualifier.
    // The global scope checks this for each artifact scope,
    // therefore it compares the strings instead of splitting them.
    final String symbolQualifier = de.se_rwth.commons.Names.getQualifier(symbolName);
    if (!symbolQualifier.startsWith(packageName)) {
      return false;
    }
    final int packageNameLength = packageName.length();
    if (symbolQualifier.length() == packageNameLength) {
      return true;
    }
    return symbolQualifier.charAt(packageNameLength) == '.';
  }
  return false;
