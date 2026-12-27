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

| Artifact                              | Description | Download |
| ------------------------------------- | ----------- | :----------: |
| MontiCore Language Workbench          | Meta-tool for processing grammars and producing tool code: model-loading, model-management, AST, AST-building, AST-traversal, context condition check, type check, symbol management, scope management, generator workflows, template engine, etc. (see also: [Getting Started][mc-gs], [MC Handbook][mc-handbook], [MC Tutorial][mc-tutorial]) | [Download JAR][mc-jar] |
| MontiCore Grammar                     | MontiCore's grammars library as a runtime library. (see also: [Grammar Basic Library][mc-grammars], [MC Handbook][mc-handbook], [MC Languages][mc-languages]) | [Download JAR][mc-rt-jar] |
| Automaton Example Project in Gradle   | Example language definition project that can be used with MontiCore's Gradle integration. (see also: [Getting Started][mc-gs-install], [Tutorial][mc-tutorial]) | [See Project][aut-project] |
| Automaton Example Project (make only) | Example language definition project that can be used with MontiCore. (see also: [Getting Started: CLI][mc-gs-cli]) | [View Example][aut-tgz] |
| CD Tool                               | Parser, well-formedness checker, pretty printer, semantic and syntactic differencing, merging for the [MontiCore Class Diagrams][cd-readme]. (see also: [CD Tool Documentation][cd-tool], [CD Differencing][cd-diff], [CD Merging][cd-merge]) | [Download JAR][cd-jar] |
| STD Tool                              | Parser, well-formedness checker, pretty printer for the [SymTabDefinition][std-lang] language, for defining basic and object-oriented symbols based symbol tables. | [Download JAR][std-jar] |
| Symbol Library                        | Symbols for Streams-Types, first and foremost to be used in conjunction with [StreamExpressions][grammars-md]. | [Download JAR][stream-jar] |
| FACT Tool                             | Finds valid configurations for [MontiCore Feature Diagrams][fd-readme], completes incomplete feature configurations and checks validity of complete feature configurations. (see also: [Feature Diagram Language][fd-lang], [Variability][se-variability]) | [Download JAR][fd-jar] |
| MLC Tool                              | Modelling and maintaining architectural drift in language components (especially usable in MontiCore language definitions). | [Download JAR][mlc-jar] |
| OCL Tool                              | Parser, well-formedness checker, pretty printer for the [MontiCore Object Constraint Language][ocl-readme]. (see also: [OCL Language][ocl-lang]) | [Download JAR][ocl-jar] |
| MontiFun Tool                         | Parser, well-formedness checker, pretty printer, Java generator, and REPL for the [MontiFun Language][mf-readme]. (see also: [MontiFun Language][mf-lang]) | [Download JAR][mf-jar] |
| OD4Development Tool                   | Parser, well-formedness checker, pretty printer for the [MontiCore Object Diagram language][od-readme]. (see also: [OD4Development Language][od4dev-lang]) | [Download JAR][od4dev-jar] |
| OD4Report Tool                        | Parser, well-formedness checker, pretty printer for the extended [MontiCore Object Diagram language][od-readme], in the version which focuses on generated reports and artifact-based analyses. | [Download JAR][od4report-jar] |
| SD4Development Tool                   | Parser, well-formedness checker, pretty printer, semantic differencing for the [MontiCore Sequence Diagram language][sd-readme]. (see also: [SD4Development Language][sd-lang]) | [Download JAR][sd-jar] |
| Statecharts Tool                      | Parser, well-formedness checker, pretty printer for [MontiCore Statechart Models][sc-readme], which are a rich variant of automata. (see also: [Statecharts Language][sc-lang]) | [Download JAR][sc-jar] |
| SysML v2 Tool                         | Parser and well-formedness checker for SysML v2 models. (see also: [SysML v2 Documentation][sysml-docs], [SysML Getting Started for Users][sysml-users], [SysML Tool Download and Use][sysml-tool]) | [Download JAR][sysml-jar] |
| JSON Tool                             | Parser, well-formedness checker, pretty printer, object diagram exporter for the [MontiCore JSON language][json-readme] using the [command line][json-lang]. (see also: [JSON Tool Functionality][json-func]) | [Download JAR][json-jar] |
| XML Tool                              | Parser and pretty printer for the [MontiCore XML language][xml-readme]. (see also: [XML Language][xml-lang]) | [Download JAR][xml-jar] |

<!-- link targets used in the table above -->
[mc-gs]:          https://monticore.github.io/monticore/docs/GettingStarted/
[mc-handbook]:    https://www.monticore.de/handbook.pdf
[mc-tutorial]:    https://github.com/MontiCore/tutorial
[mc-jar]:         https://www.monticore.de/download/monticore.jar
[mc-grammars]:    https://monticore.github.io/monticore/monticore-grammar/src/main/grammars/de/monticore/Grammars/
[mc-languages]:   https://monticore.github.io/monticore/docs/Languages/
[mc-rt-jar]:      https://www.monticore.de/download/monticore-rt.jar
[mc-gs-install]:  https://monticore.github.io/monticore/docs/GettingStarted/#installation
[aut-project]:    https://github.com/MontiCore/automaton
[mc-gs-cli]:      https://monticore.github.io/monticore/docs/GettingStarted/#use-the-monticore-command-line-interface
[aut-tgz]:        https://www.monticore.de/download/aut.tar.gz
[cd-readme]:      https://github.com/MontiCore/cd4analysis/blob/develop/README.md
[cd-tool]:        https://github.com/MontiCore/cd4analysis/blob/dev/README.md#command-line-interface-tool
[cd-diff]:        https://github.com/MontiCore/cd4analysis/blob/dev/cddiff/index.md
[cd-merge]:       https://github.com/MontiCore/cd4analysis/blob/dev/cdmerge/index.md
[cd-jar]:         https://www.monticore.de/download/MCCD.jar
[std-lang]:       https://github.com/MontiCore/cd4analysis/blob/dev/cdlang/src/main/grammars/de/monticore/SymTabDefinition.md
[std-jar]:        https://www.monticore.de/download/MCSTD.jar
[grammars-md]:    https://github.com/MontiCore/monticore/blob/dev/monticore-grammar/src/main/grammars/de/monticore/Grammars.md
[stream-jar]:     https://www.monticore.de/download/stream-symbols.jar
[fd-readme]:      https://github.com/MontiCore/feature-diagram/blob/develop/README.md
[fd-lang]:        https://github.com/MontiCore/feature-diagram/blob/dev/fd-lang/src/main/grammars/de/monticore/FeatureDiagram.md
[se-variability]: https://www.se-rwth.de/research/Variability/
[fd-jar]:         https://www.monticore.de/download/MCFeatureDiagram.jar
[mlc-jar]:        https://www.monticore.de/download/MCMLC.jar
[ocl-readme]:     https://github.com/MontiCore/ocl/blob/develop/README.md
[ocl-lang]:       https://github.com/MontiCore/ocl/blob/dev/src/main/grammars/de/monticore/ocl/OCL.md
[ocl-jar]:        https://www.monticore.de/download/MCOCL.jar
[mf-readme]:      https://github.com/MontiCore/montifun/blob/dev/README.md
[mf-lang]:        https://github.com/MontiCore/montifun/blob/dev/src/main/grammars/de/monticore/mf/MontiFun.md
[mf-jar]:         https://www.monticore.de/download/MCMontiFun.jar
[od-readme]:      https://github.com/MontiCore/object-diagram/blob/dev/README.md
[od4dev-lang]:    https://github.com/MontiCore/object-diagram/blob/dev/src/main/grammars/de/monticore/OD4Development.md
[od4dev-jar]:     https://www.monticore.de/download/MCOD4Development.jar
[od4report-jar]:  https://www.monticore.de/download/MCOD4Report.jar
[sd-readme]:      https://github.com/MontiCore/sequence-diagram/blob/dev/README.md
[sd-lang]:        https://github.com/MontiCore/sequence-diagram/blob/dev/src/main/grammars/de/monticore/lang/sd4development.md
[sd-jar]:         https://www.monticore.de/download/MCSD4Development.jar
[sc-readme]:      https://github.com/MontiCore/statecharts/blob/dev/README.md
[sc-lang]:        https://github.com/MontiCore/statecharts/blob/dev/src/main/grammars/de/monticore/Statecharts.md
[sc-jar]:         https://www.monticore.de/download/MCStatecharts.jar
[sysml-docs]:     https://monticore.github.io/sysmlv2/
[sysml-users]:    https://monticore.github.io/sysmlv2/GettingStarted/Users/
[sysml-tool]:     https://github.com/MontiCore/sysmlv2#tool-download-and-use
[sysml-jar]:      https://www.monticore.de/download/MCSysMLv2.jar
[json-readme]:    https://github.com/MontiCore/json/blob/develop/README.md
[json-lang]:      https://github.com/MontiCore/json/blob/develop/src/main/grammars/de/monticore/lang/json.md
[json-func]:      https://github.com/MontiCore/json/blob/dev/README.md#functionality
[json-jar]:       https://www.monticore.de/download/MCJSON.jar
[xml-readme]:     https://github.com/MontiCore/xml/blob/develop/README.md
[xml-lang]:       https://github.com/MontiCore/xml/blob/dev/src/main/grammars/de/monticore/lang/xml.md
[xml-jar]:        https://www.monticore.de/download/MCXML.jar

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
