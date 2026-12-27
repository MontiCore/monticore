<!-- (c) https://github.com/MontiCore/monticore -->

The following tools for MontiCore can be used from the command line and 
thus e.g. well be embedded in scripting. Their languages as well as 
related tooling are currently available for download:

<!-- Optimize table display -->
<style>
.md-typeset table:not([class]) {
  font-size:.75rem;
  box-sizing:content-box;
}
.md-typeset table:not([class]) th {
  padding:.3em .7em;
}
.md-typeset table:not([class]) td {
  padding:.3em .7em;
}
/*Hide sidebar/navigation to gain even more space*/
.md-sidebar--primary {
  display: none;
}
</style>

| Artifact                            | Description                     | Links            | Download     |
| ----------------------------------- | --------------------------------| :--------------: | :----------: |
| MontiCore Language Workbench        | Meta-tool for processing grammars and producing tool code: model-loading, model-management, AST, AST-building, AST-traversal, ccontext condition check, type check, symbol management, scope management, generator workflows, template engine, etc.  | [Getting Started](https://monticore.github.io/monticore/docs/GettingStarted/) | [Download JAR](https://www.monticore.de/download/monticore.jar) |
| MontiCore Grammar                   | MontiCore's grammars library as a runtime library.                                                                                                                                                                                                                                              |                  | [Download JAR](https://www.monticore.de/download/monticore-rt.jar)                  |
| Automaton Example Project in Gradle | Example language definition project that can be used with MontiCore's Gradle integration.                                                                                                                                                                                                                             |                  | [See Project](https://github.com/MontiCore/automaton)                     |
| Automaton Example Project (make only)| Example language definition project that can be used with MontiCore.                                                                                                                                                                                                             |                  | [View Example](https://www.monticore.de/download/aut.tar.gz)                        |
| CD Tool                             | Parser, well-formedness checker, pretty printer, semantic and syntactic differencing, merging for the [MontiCore Class Diagrams](https://github.com/MontiCore/cd4analysis/blob/develop/README.md).                                                               |                  | [Download JAR](https://www.monticore.de/download/MCCD.jar)                          |
| STD Tool                            | Parser, well-formedness checker, pretty printer for the [SymTabDefinition](https://github.com/MontiCore/cd4analysis/blob/dev/cdlang/src/main/grammars/de/monticore/SymTabDefinition.md) language, for defining basic and object-oriented symbols based symbol tables.                                                                                                                        |                  | [Download JAR](https://www.monticore.de/download/MCSTD.jar)                          |
| Symbol Library                      | Symbols for Streams-Types, first and formost to be used in conjunction with [StreamExpressions](https://github.com/MontiCore/monticore/blob/dev/monticore-grammar/src/main/grammars/de/monticore/Grammars.md).                                                                             |                  | [Download JAR](https://www.monticore.de/download/stream-symbols.jar)                 |
| FACT Tool                           | Finds valid configurations for [MontiCore Feature Diagrams](https://github.com/MontiCore/feature-diagram/blob/develop/README.md), completes incomplete feature configurations and checks validity of complete feature configurations.                                                                                                          |                  | [Download JAR](https://www.monticore.de/download/MCFeatureDiagram.jar)                        |
| MLC Tool                            | Modelling and maintaining architectural drift in language components (especially usable in MontiCore language definitions).                                                                                                                                                                                                                          |                  | [Download JAR](https://www.monticore.de/download/MCMLC.jar)                         |
| OCL Tool                            | Parser, well-formedness checker, pretty printer for the [MontiCore Object Constraint Language](https://github.com/MontiCore/ocl/blob/develop/README.md).                                                                                                                  |                  | [Download JAR](https://www.monticore.de/download/MCOCL.jar)                         |
| MontiFun Tool                       | Parser, well-formedness checker, pretty printer, Java generator, and REPL for the [MontiFun Language](https://github.com/MontiCore/montifun/blob/dev/README.md).                                                                                                                  |                  | [Download JAR](https://www.monticore.de/download/MCMontiFun.jar)                         |
| OD4Development Tool                 | Parser, well-formedness checker, pretty printer for the [MontiCore Object Diagram language](https://github.com/MontiCore/object-diagram/blob/dev/README.md).                                                                                                          |                  | [Download JAR](https://www.monticore.de/download/MCOD4Development.jar)                     |
| OD4Report Tool                      | Parser, well-formedness checker, pretty printer for the extended [MontiCore Object Diagram language](https://github.com/MontiCore/object-diagram/blob/dev/README.md), in the version which focuses on generated reports and artifact-based analyses.                                |                  | [Download JAR](https://www.monticore.de/download/MCOD4Report.jar)                   |
| SD4Development Tool                 | Parser, well-formedness checker, pretty printer, semantic differencing for the [MontiCore Sequence Diagram language](https://github.com/MontiCore/sequence-diagram/blob/dev/README.md).                                                                               |                  | [Download JAR](https://www.monticore.de/download/MCSD4Development.jar)              |
| Statecharts Tool                    | Parser, well-formedness checker, pretty printer for [MontiCore Statechart Models](https://github.com/MontiCore/statecharts/blob/dev/README.md), which are a rich variant of automata.                                                                                                                       |                  | [Download JAR](https://www.monticore.de/download/MCStatecharts.jar)                 |
| SysML v2 Tool                    | Parser and well-formedness checker for SysML v2 models. |                  | [Download JAR](https://www.monticore.de/download/MCSysMLv2.jar)                 |
| JSON Tool                           | Parser, well-formedness checker, pretty printer, object diagram exporter for the [MontiCore JSON language](https://github.com/MontiCore/json/blob/develop/README.md) using the <a href="https://github.com/MontiCore/json/blob/develop/src/main/grammars/de/monticore/lang/json.md">command line</a>. |                  | [Download JAR](https://www.monticore.de/download/MCJSON.jar)                        |
| XML Tool                            | Parser and pretty printer for the [MontiCore XML language](https://github.com/MontiCore/xml/blob/develop/README.md).                                                                                                                                                                                           |                  | [Download JAR](https://www.monticore.de/download/MCXML.jar)                         |

Please note the [MontiCore 3-Level License](../00.org/Licenses/LICENSE-MONTICORE-3-LEVEL.md) of these tools.

## Further Information

* see also [**MontiCore handbook**](https://www.monticore.de/handbook.pdf)
* [MontiCore Reference Languages](https://monticore.github.io/monticore/docs/DevelopedLanguages/) - Languages Built Using MontiCore
* [Build MontiCore](https://monticore.github.io/monticore/docs/BuildMontiCore/) - How to Build MontiCore
* [Getting Started](https://monticore.github.io/monticore/docs/GettingStarted/) - How to start using MontiCore
* [Changelog](../00.org/Explanations/CHANGELOG.md) - Release Notes
* [FAQ](../00.org/Explanations/FAQ.md) - FAQ 
* [Licenses](../00.org/Licenses/LICENSE-MONTICORE-3-LEVEL.md) - MontiCore 3-Level License
* [Project root: MontiCore @github](https://github.com/MontiCore/monticore)
* [**List of languages**](https://monticore.github.io/monticore/docs/Languages/)
* [**MontiCore Core Grammar Library**](https://github.com/MontiCore/monticore/blob/dev/monticore-grammar/src/main/grammars/de/monticore/Grammars.md)
* [Best Practices](https://monticore.github.io/monticore/docs/BestPractices/)
* [Publications about MBSE and MontiCore](https://www.se-rwth.de/publications/)
