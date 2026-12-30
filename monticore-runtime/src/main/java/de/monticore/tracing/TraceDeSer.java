/* (c) https://github.com/MontiCore/monticore */
package de.monticore.tracing;

import com.google.common.base.Preconditions;
import de.monticore.io.FileReaderWriter;
import de.monticore.symboltable.ISymbol;
import de.monticore.symboltable.serialization.JsonDeSers;
import de.monticore.symboltable.serialization.JsonParser;
import de.monticore.symboltable.serialization.JsonPrinter;
import de.monticore.symboltable.serialization.json.JsonElement;
import de.monticore.symboltable.serialization.json.JsonObject;
import de.monticore.tracing.relation.GeneralizationRelation;
import de.monticore.tracing.relation.RefinementRelation;
import de.monticore.tracing.relation.SatisfiesRelation;
import de.monticore.tracing.relation.SymbolRelation;
import de.monticore.tracing.relation.UnknownRelation;
import de.monticore.tracing.relation.UsageRelation;
import de.monticore.tracing.relation.VerifyRelation;
import de.monticore.visitor.ITraverser;
import de.se_rwth.commons.SourcePosition;
import de.se_rwth.commons.logging.Log;

import java.nio.file.Path;
import java.util.Collection;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * Serializes and deserializes a {@link TraceRepository} as JSON.
 * <p>
 * Symbols are stored by their kind, name, full name, and package name.
 * The kind of a symbol is the kind its language serializes it with in symbol tables.
 * It is determined with the language's Symbols2Json,
 * see {@link #TraceDeSer(ITraverser, JsonPrinter)}.
 * Thus, e.g., language-specific subclasses of a symbol class
 * get the kind of that class.
 * <p>
 * Deserialization does not require the symbols' languages:
 * symbols are read as {@link TraceSymbol}s.
 * Relations are read as instances of the classes registered for their kind,
 * see {@link #registerRelationKind},
 * or as {@link UnknownRelation}s.
 * <p>
 * Problems are reported via {@link Log#error(String)},
 * and the affected parts are skipped,
 * see {@link #serialize} and {@link #deserialize(String)}.
 * See {@code Tracing.md} for the file format.
 */
public class TraceDeSer {

  /**
   * The kinds of the JSON objects a repository and a trace are stored as.
   * As the kind of a serialized symbol,
   * the kind of a JSON object says what it contains,
   * so that, e.g., a symbol table is not read as a trace file.
   * The repository and the traces themselves have no kind.
   */
  public static final String REPOSITORY_KIND = "de.monticore.tracing.TraceRepository";
  public static final String TRACE_KIND = "de.monticore.tracing.SymbolTrace";

  public static final String TRACES = "traces";
  public static final String SYMBOL = "symbol";
  public static final String ARTIFACT_PATH = "artifactPath";
  public static final String END_POSITION = "endPosition";
  public static final String DOCUMENTATION = "documentation";
  public static final String RELATIONS = "relations";

  /**
   * The traverser of the Symbols2Json of the traced symbols' language, if any,
   * and the printer it prints to.
   */
  protected final Optional<ITraverser> symbols2Json;
  protected final Optional<JsonPrinter> symbols2JsonPrinter;

  /**
   * Caches the kinds of symbols during serialization.
   */
  protected final Map<ISymbol, Optional<String>> kinds = new IdentityHashMap<>();

  /**
   * Maps relation kinds to functions creating relations from their targets.
   */
  protected final Map<String, Function<ISymbol, ? extends SymbolRelation>>
    relationFactories = new LinkedHashMap<>();

  /**
   * Creates a DeSer that serializes traces of symbols
   * of the language of the given Symbols2Json, e.g.,
   * {@code new TraceDeSer(s2j.getTraverser(), s2j.getJsonPrinter())}
   * for {@code s2j = new MontiArcSymbols2Json()}.
   * The DeSer serializes a symbol with the Symbols2Json to determine its kind.
   */
  public TraceDeSer(ITraverser symbols2Json, JsonPrinter symbols2JsonPrinter) {
    this(Optional.of(symbols2Json), Optional.of(symbols2JsonPrinter));
  }

  /**
   * Creates a DeSer that deserializes traces,
   * and serializes deserialized traces only,
   * i.e., traces of {@link TraceSymbol}s.
   */
  public TraceDeSer() {
    this(Optional.empty(), Optional.empty());
  }

  protected TraceDeSer(Optional<ITraverser> symbols2Json,
                       Optional<JsonPrinter> symbols2JsonPrinter) {
    this.symbols2Json = Preconditions.checkNotNull(symbols2Json);
    this.symbols2JsonPrinter = Preconditions.checkNotNull(symbols2JsonPrinter);
    registerRelationKind(RefinementRelation.KIND, RefinementRelation::new);
    registerRelationKind(SatisfiesRelation.KIND, SatisfiesRelation::new);
    registerRelationKind(GeneralizationRelation.KIND, GeneralizationRelation::new);
    registerRelationKind(UsageRelation.KIND, UsageRelation::new);
    registerRelationKind(VerifyRelation.KIND, VerifyRelation::new);
  }

  /**
   * Registers how to create relations of the given kind from their target,
   * so that they are deserialized as instances of their class,
   * e.g., {@code registerRelationKind(MyRelation.KIND, MyRelation::new)}.
   */
  public void registerRelationKind(
    String kind, Function<ISymbol, ? extends SymbolRelation> factory) {
    Preconditions.checkNotNull(kind);
    Preconditions.checkNotNull(factory);
    relationFactories.put(kind, factory);
  }

  public void store(TraceRepository repository, Path path) {
    Preconditions.checkNotNull(repository);
    Preconditions.checkNotNull(path);
    FileReaderWriter.storeInFile(path, serialize(repository));
  }

  public TraceRepository load(Path path) {
    Preconditions.checkNotNull(path);
    return load(List.of(path));
  }

  /**
   * Loads the traces of all files into a single repository.
   * If several files contain a trace of the same symbol,
   * the traces are merged:
   * the trace has the location and the documentation of the first one,
   * and the relations of all.
   */
  public TraceRepository load(Collection<Path> paths) {
    Preconditions.checkNotNull(paths);
    TraceRepository repository = new TraceRepository();
    for (Path path : paths) {
      Preconditions.checkNotNull(path);
      deserialize(FileReaderWriter.readFromFile(path), repository);
    }
    return repository;
  }

  ////////////////////////////// SERIALIZATION //////////////////////////////

  /**
   * Serializes the repository.
   * Traces of symbols whose kind cannot be determined are left out,
   * and so are relations to such symbols;
   * both are reported via {@link Log#error(String)}.
   */
  public String serialize(TraceRepository repository) {
    Preconditions.checkNotNull(repository);
    kinds.clear();
    try {
      JsonPrinter printer = new JsonPrinter();
      printer.beginObject();
      printer.member(JsonDeSers.KIND, REPOSITORY_KIND);
      printer.beginArray(TRACES);
      for (SymbolTrace trace : repository.getAllTraces()) {
        serializeTrace(printer, trace);
      }
      printer.endArray();
      printer.endObject();
      return printer.toString();
    } finally {
      kinds.clear();
    }
  }

  protected void serializeTrace(JsonPrinter printer, SymbolTrace trace) {
    Optional<String> kind = kindOf(trace.getSymbol());
    if (kind.isEmpty()) {
      return;
    }
    printer.beginObject();
    printer.member(JsonDeSers.KIND, TRACE_KIND);
    printer.beginObject(SYMBOL);
    serializeSymbolMembers(printer, trace.getSymbol(), kind.get());
    printer.endObject();
    trace.getArtifactPath().ifPresent(path -> {
      printer.member(ARTIFACT_PATH, path);
      trace.getEndPosition().ifPresent(end ->
        printer.member(END_POSITION, end.getLine() + ":" + end.getColumn()));
    });
    trace.getDocumentation().ifPresent(text -> printer.member(DOCUMENTATION, text));
    printer.beginArray(RELATIONS);
    for (SymbolRelation relation : trace.getRelations()) {
      serializeRelation(printer, relation);
    }
    printer.endArray();
    printer.endObject();
  }

  protected void serializeRelation(JsonPrinter printer, SymbolRelation relation) {
    Optional<String> targetKind = kindOf(relation.getTarget());
    if (targetKind.isEmpty()) {
      return;
    }
    printer.beginObject();
    printer.member(JsonDeSers.KIND, relation.getKind());
    printer.beginObject(SYMBOL);
    serializeSymbolMembers(printer, relation.getTarget(), targetKind.get());
    printer.endObject();
    printer.endObject();
  }

  protected void serializeSymbolMembers(JsonPrinter printer, ISymbol symbol, String kind) {
    printer.member(JsonDeSers.KIND, kind);
    printer.member(JsonDeSers.NAME, symbol.getName());
    printer.member(JsonDeSers.FULL_NAME, symbol.getFullName());
    printer.member(JsonDeSers.PACKAGE_NAME, symbol.getPackageName());
  }

  /**
   * Determines the kind of the symbol.
   * The kind of a {@link TraceSymbol} is known.
   * Other symbols are serialized with the Symbols2Json of their language,
   * which prints the kind its symbol DeSer serializes them with.
   *
   * @return the kind, or empty if it cannot be determined;
   * this is reported via {@link Log#error(String)}, once per symbol and serialization
   */
  protected Optional<String> kindOf(ISymbol symbol) {
    if (symbol instanceof TraceSymbol traceSymbol) {
      return Optional.of(traceSymbol.getKind());
    }
    return kinds.computeIfAbsent(symbol, this::serializedKindOf);
  }

  protected Optional<String> serializedKindOf(ISymbol symbol) {
    if (symbols2Json.isEmpty() || symbols2JsonPrinter.isEmpty()) {
      Log.error("0xA7507 Cannot determine the kind of symbol '"
        + symbol.getFullName() + "' without the Symbols2Json of its language.");
      return Optional.empty();
    }
    JsonPrinter printer = symbols2JsonPrinter.get();
    printer.clearBuffer();
    // the traverser skips symbols it has traversed before
    symbols2Json.get().setTraversedElements(new HashSet<>());
    symbol.accept(symbols2Json.get());
    String json = printer.getContent();
    printer.clearBuffer();
    Optional<String> kind = json.isBlank()
      ? Optional.empty()
      : Optional.ofNullable(JsonParser.parseJsonObject(json))
        .flatMap(object -> object.getStringMemberOpt(JsonDeSers.KIND));
    if (kind.isEmpty()) {
      Log.error("0xA7508 Cannot determine the kind of symbol '"
        + symbol.getFullName() + "', the Symbols2Json does not serialize it.");
    }
    return kind;
  }

  ///////////////////////////// DESERIALIZATION /////////////////////////////

  /**
   * Deserializes a repository.
   * Malformed parts are reported via {@link Log#error(String)} and skipped:
   * a malformed trace or relation is left out,
   * a malformed artifact path stands for an unknown location,
   * and a malformed end position for an unknown end.
   */
  public TraceRepository deserialize(String json) {
    Preconditions.checkNotNull(json);
    TraceRepository repository = new TraceRepository();
    deserialize(json, repository);
    return repository;
  }

  protected void deserialize(String json, TraceRepository repository) {
    JsonObject object = JsonParser.parseJsonObject(json);
    if (object == null || !hasKind(object, REPOSITORY_KIND)) {
      return;
    }
    for (JsonElement trace : object.getArrayMemberOpt(TRACES).orElse(List.of())) {
      Optional.ofNullable(trace.getAsJsonObject())
        .ifPresent(traceJson -> deserializeTrace(traceJson, repository));
    }
  }

  protected void deserializeTrace(JsonObject json, TraceRepository repository) {
    if (!hasKind(json, TRACE_KIND)) {
      return;
    }
    Optional<TraceSymbol> symbol = deserializeSymbolMember(json);
    if (symbol.isEmpty()) {
      return;
    }
    SourcePosition position = json.getStringMemberOpt(ARTIFACT_PATH)
      .filter(path -> !path.isBlank())
      .flatMap(this::deserializeArtifactPath)
      .orElseGet(SourcePosition::getDefaultSourcePosition);
    Optional<SourcePosition> endPosition = position.getFileName()
      .flatMap(file -> json.getStringMemberOpt(END_POSITION)
        .flatMap(end -> deserializeEndPosition(end, file)));
    SymbolTrace trace = repository.addTraceIfAbsent(new SymbolTrace(symbol.get(),
      position, endPosition, json.getStringMemberOpt(DOCUMENTATION).orElse("")));
    for (JsonElement relation : json.getArrayMemberOpt(RELATIONS).orElse(List.of())) {
      Optional.ofNullable(relation.getAsJsonObject())
        .flatMap(this::deserializeRelation)
        .ifPresent(trace::addRelation);
    }
  }

  /**
   * @param path {@code file:line:column};
   *             the file may contain colons, e.g., a drive letter
   * @return the source position, or empty if the path is malformed
   */
  protected Optional<SourcePosition> deserializeArtifactPath(String path) {
    int columnStart = path.lastIndexOf(':');
    int lineStart = columnStart > 0 ? path.lastIndexOf(':', columnStart - 1) : -1;
    if (lineStart > 0) {
      try {
        return Optional.of(new SourcePosition(
          Integer.parseInt(path.substring(lineStart + 1, columnStart)),
          Integer.parseInt(path.substring(columnStart + 1)),
          path.substring(0, lineStart)));
      } catch (NumberFormatException e) {
        // reported below
      }
    }
    Log.error("0xA7509 Artifact path '" + path
      + "' is not of the form 'file:line:column'.");
    return Optional.empty();
  }

  /**
   * @param end  {@code line:column}
   * @param file the file of the start position, as a definition is in one file
   * @return the source position, or empty if the end position is malformed
   */
  protected Optional<SourcePosition> deserializeEndPosition(String end, String file) {
    String[] parts = end.split(":", -1);
    if (parts.length == 2) {
      try {
        return Optional.of(new SourcePosition(
          Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), file));
      } catch (NumberFormatException e) {
        // reported below
      }
    }
    Log.error("0xA7505 End position '" + end
      + "' is not of the form 'line:column'.");
    return Optional.empty();
  }

  protected Optional<SymbolRelation> deserializeRelation(JsonObject json) {
    Optional<String> kind = requiredString(json, JsonDeSers.KIND);
    if (kind.isEmpty()) {
      return Optional.empty();
    }
    Optional<TraceSymbol> target = deserializeSymbolMember(json);
    if (target.isEmpty()) {
      return Optional.empty();
    }
    Function<ISymbol, ? extends SymbolRelation> factory = relationFactories.get(kind.get());
    return Optional.of(factory != null
      ? factory.apply(target.get())
      : new UnknownRelation(kind.get(), target.get()));
  }

  /**
   * @return the symbol stored in the member {@link #SYMBOL} of the JSON object;
   * empty if it is missing or malformed, which is reported via {@link Log#error(String)}
   */
  protected Optional<TraceSymbol> deserializeSymbolMember(JsonObject json) {
    if (!json.hasObjectMember(SYMBOL)) {
      Log.error("0xA7502 JSON object of kind '"
        + json.getStringMemberOpt(JsonDeSers.KIND).orElse("")
        + "' has no symbol.");
      return Optional.empty();
    }
    return deserializeSymbol(json.getObjectMember(SYMBOL));
  }

  protected Optional<TraceSymbol> deserializeSymbol(JsonObject json) {
    Optional<String> kind = requiredString(json, JsonDeSers.KIND);
    Optional<String> fullName = requiredString(json, JsonDeSers.FULL_NAME);
    if (kind.isEmpty() || fullName.isEmpty()) {
      return Optional.empty();
    }
    String name = json.getStringMemberOpt(JsonDeSers.NAME)
      .orElse(fullName.get().substring(fullName.get().lastIndexOf('.') + 1));
    return Optional.of(new TraceSymbol(kind.get(), name, fullName.get(),
      json.getStringMemberOpt(JsonDeSers.PACKAGE_NAME).orElse("")));
  }

  /**
   * @return whether the JSON object has the expected kind;
   * if not, an error is reported
   */
  protected boolean hasKind(JsonObject json, String expected) {
    Optional<String> kind = requiredString(json, JsonDeSers.KIND);
    if (kind.isPresent() && !expected.equals(kind.get())) {
      Log.error("0xA7503 Expected JSON object of kind '"
        + expected + "', but found '" + kind.get() + "'.");
      return false;
    }
    return kind.isPresent();
  }

  /**
   * @return the string member, unless it is missing or blank;
   * both are reported via {@link Log#error(String)}
   */
  protected Optional<String> requiredString(JsonObject json, String member) {
    Optional<String> value = Optional.ofNullable(json.getStringMember(member));
    if (value.isPresent() && value.get().isBlank()) {
      Log.error("0xA7504 JSON string member '" + member + "' must not be blank.");
      return Optional.empty();
    }
    return value;
  }
}
