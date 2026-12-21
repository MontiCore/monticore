<#-- (c) https://github.com/MontiCore/monticore -->
${tc.signature("simpleName", "symbolFullName")}
  final List<${symbolFullName}> resolvedSymbols = new ArrayList<>();

  try {
    Optional<${symbolFullName}> resolvedSymbol = filter${simpleName}(name, get${simpleName}Symbols());
    resolvedSymbol.ifPresent(resolvedSymbols::add);
  } catch (de.monticore.symboltable.resolving.ResolvedSeveralEntriesForSymbolException e) {
    resolvedSymbols.addAll(e.getSymbols());
  }

  // add all symbols of sub kinds of the current kind
  resolvedSymbols.addAll(resolve${simpleName}SubKinds(foundSymbols, name, modifier, predicate));

  //try to find adapted one
  final List<${symbolFullName}> adaptedSymbols = resolveAdapted${simpleName}LocallyMany(foundSymbols, name, modifier, predicate);

  // filter out symbols that are not included within the access modifier or do not satisfy the predicate,
  // without streams, as resolving calls this for each scope
  final LinkedHashSet<${symbolFullName}> filteredSymbols = new LinkedHashSet<>();
  for (${symbolFullName} symbol : filterSymbolsByAccessModifier(modifier, resolvedSymbols)) {
    if (predicate.test(symbol)) {
      filteredSymbols.add(symbol);
    }
  }
  for (${symbolFullName} symbol : filterSymbolsByAccessModifier(modifier, adaptedSymbols)) {
    if (predicate.test(symbol)) {
      filteredSymbols.add(symbol);
    }
  }

  return new de.monticore.symboltable.SetAsListAdapter<>(filteredSymbols);
