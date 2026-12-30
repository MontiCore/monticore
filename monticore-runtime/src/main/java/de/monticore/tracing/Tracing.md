<!-- (c) https://github.com/MontiCore/monticore -->

# Tracing Symbols

Tracing records how the symbols of models relate to each other,
e.g., which component type satisfies which use case,
or which test verifies which requirement.
The relations may cross languages.
Generators read the recorded traces,
e.g., to produce traceability reports.

The infrastructure is language-independent:
a language contributes visitors that record the relations of its symbols,
and the Symbols2Json it already has.

## Concepts

* A **trace** (`SymbolTrace`) belongs to one symbol, the traced symbol.
  It records where the symbol's definition starts and, if known, ends,
  its documentation,
  i.e., the comments before its definition,
  and its relations.
  The location and the documentation are fixed when the trace is created.
* A **relation** (`SymbolRelation`) relates the traced symbol to one other symbol, its target.
  A symbol related to several symbols has one relation per target.
  Each type of relation is a subclass, identified by a string, its kind:

  | Relation                 | The traced symbol …            | Example                                          |
  |--------------------------|--------------------------------|--------------------------------------------------|
  | `RefinementRelation`     | refines the target             | a component type refines a more abstract one     |
  | `SatisfiesRelation`      | satisfies the target           | a component type satisfies a use case            |
  | `VerifyRelation`         | verifies the target            | a test verifies a requirement                    |
  | `UsageRelation`          | uses the target                | a component type uses the types of its subcomponents |
  | `GeneralizationRelation` | specializes the target         | a use case specializes a more general use case   |
  | `UnknownRelation`        | relates to the target in a way the reader does not know | a relation added by another language |

  Languages may add relations,
  see [Adding Relations](#adding-relations).
* A **repository** (`TraceRepository`) stores the traces of all traced symbols,
  at most one per symbol.

## Recording Traces

A language's visitor gets the repository,
creates the traces of the symbols it visits,
and adds their relations:

```java
public void visit(ASTComponentType node) {
  SymbolTrace trace = repository.getTrace(node.getSymbol());
  for (ComponentTypeSymbol refined : refinedTypesOf(node.getSymbol())) {
    trace.addRelation(new RefinementRelation(refined));
  }
}
```

`getTrace` creates the trace on first use.
A new trace is located at the symbol's source position,
and documented by the comments before the symbol's AST node.
A relation equal to one of the trace is not added again:
relations are equal if they have the same kind
and their targets have the same full name.

## Storing and Loading Traces

`TraceDeSer` stores a repository as JSON, and loads it:

```java
MontiArcSymbols2Json s2j = new MontiArcSymbols2Json();
TraceDeSer deSer = new TraceDeSer(s2j.getTraverser(), s2j.getJsonPrinter());
deSer.store(repository, Path.of("model.arcsymtrace"));

TraceRepository loaded = new TraceDeSer().load(List.of(path1, path2));
```

A file stores each symbol by its kind, name, full name, and package name.
The kind of a symbol is the kind its language serializes it with in symbol tables.
The DeSer determines it by serializing the symbol with the language's Symbols2Json,
so it needs no knowledge of the language's symbol classes.
A symbol whose kind cannot be determined is reported as an error and left out.

Loading needs neither the languages nor their Symbols2Json:
symbols are read as `TraceSymbol`s,
which keep what the file stores of them.
Traces read from a file can be stored again with `new TraceDeSer()`.
Loading several files merges the traces of the same symbol:
the trace has the location and documentation of the first one,
and the relations of all.

An example file:

```json
{
  "kind": "de.monticore.tracing.TraceRepository",
  "traces": [
    {
      "kind": "de.monticore.tracing.SymbolTrace",
      "symbol": {
        "kind": "de.monticore.symbols.compsymbols._symboltable.ComponentTypeSymbol",
        "name": "Controller",
        "fullName": "shop.Controller",
        "packageName": "shop"
      },
      "artifactPath": "models/shop/Controller.arc:5:0",
      "endPosition": "12:1",
      "documentation": "/** Controls the checkout. */",
      "relations": [
        {
          "kind": "de.monticore.tracing.relation.SatisfiesRelation",
          "symbol": {
            "kind": "ucd._symboltable.UCDUseCaseSymbol",
            "name": "Pay",
            "fullName": "shop.Controller.Pay",
            "packageName": "shop"
          }
        }
      ]
    }
  ]
}
```

The `kind` of the repository and of a trace says what the JSON object contains,
as the kind of a serialized symbol does,
so that, e.g., a symbol table is not read as a trace file.
The `artifactPath` is the start of the symbol's definition,
`file:line:column`;
the file is the path of the model as the language's tool read it.
The `endPosition` is the end of the definition in the same file,
`line:column`.
It is left out if it is unknown,
e.g., because the symbol was loaded from a symbol table and has no AST node.

Problems in a file are reported via `Log.error`,
and the affected parts are skipped.

## Adding Relations

A language adds a relation by subclassing `SymbolRelation`
with a kind of its own,
by convention the full name of the class:

```java
public class ImplementsRelation extends SymbolRelation {
  public static final String KIND = "my.lang.tracing.ImplementsRelation";

  public ImplementsRelation(ISymbol target) {
    super(KIND, target);
  }
}
```

Readers that register the kind read such relations as instances of the class:

```java
deSer.registerRelationKind(ImplementsRelation.KIND, ImplementsRelation::new);
```

Readers that do not register the kind read them as `UnknownRelation`s,
which keep the kind and are stored again unchanged.

## Limitations

* Symbols are identified by their full name, not by their kind,
  because the kind of a symbol is only known with its language's Symbols2Json.
  Hence, symbols of different kinds with the same full name share a trace
  in a repository.
  Relations of the same type to two such symbols are equal,
  so a trace keeps only the first one.
  Trace such symbols, and relations to them, in separate repositories.
* A `TraceSymbol` only supports the name queries of a symbol.
  It has no AST node and no enclosing scope,
  so it cannot be used, e.g., for resolving.
* The documentation is the text of the comments,
  including their delimiters, e.g., `/**`.
