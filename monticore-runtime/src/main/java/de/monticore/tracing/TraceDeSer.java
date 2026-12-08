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
import de.monticore.tracing.relation.GenericRelation;
import de.monticore.tracing.relation.RefinementRelation;
import de.monticore.tracing.relation.SatisfiesRelation;
import de.monticore.tracing.relation.GeneralizationRelation;
import de.monticore.tracing.relation.SymbolRelation;
import de.monticore.tracing.relation.UsageRelation;
import de.monticore.tracing.relation.VerifyRelation;
import de.monticore.visitor.ITraverser;
import de.se_rwth.commons.SourcePosition;
import de.se_rwth.commons.logging.Log;

import java.nio.file.Path;
import java.util.ArrayList;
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
 * Symbols are stored by their kind, name, full name, and package. The kind
 * of a symbol is the kind its language serializes it with in symbol tables.
 * It is determined with the language's Symbols2Json, see
 * {@link #TraceDeSer(ITraverser, JsonPrinter)}. Thus, e.g., surrogates and
 * language-specific subclasses of a symbol class get the kind of that class.
 * <p>
 * Deserialization does not require the symbols' languages: traced symbols
 * are read as {@link TraceSymbol}s. Relations are read as instances of the
 * classes registered for their kind (see {@link #registerRelationKind}), or
 * as {@link GenericRelation}s.
 * <p>
 * Problems are reported via {@link Log#error(String)}; the affected parts are
 * skipped, see {@link #serialize} and {@link #deserialize(String)}.
 */
public class TraceDeSer {

  public static final String TRACES = "traces";
  public static final String SYMBOL = "symbol";
  public static final String ARTIFACT_PATH = "artifactPath";
  public static final String DOCUMENTATION = "documentation";
  public static final String ELEMENTS = "elements";
  public static final String SYMBOLS = JsonDeSers.SYMBOLS;

  /**
   * The traverser of the Symbols2Json of the traced symbols' language, if
   * any, and the printer it prints to.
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
  protected final Map<String, Function<List<ISymbol>, ? extends SymbolRelation>>
    relationFactories = new LinkedHashMap<>();

  /**
   * Creates a DeSer that serializes traces of symbols of the language of the
   * given Symbols2Json, e.g.,
   * {@code new TraceDeSer(s2j.getTraverser(), s2j.getJsonPrinter())} for
   * {@code s2j = new MontiArcSymbols2Json()}. The DeSer serializes a symbol
   * with the Symbols2Json to determine its kind.
   */
  public TraceDeSer(ITraverser symbols2Json, JsonPrinter symbols2JsonPrinter) {
    this(Optional.of(symbols2Json), Optional.of(symbols2JsonPrinter));
  }

  /**
   * Creates a DeSer that deserializes traces and serializes deserialized
   * traces, i.e., traces of {@link TraceSymbol}s, only.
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
   * Registers how to create relations of the given kind from their targets,
   * so that they are deserialized to a dedicated class.
   */
  public void registerRelationKind(
    String kind, Function<List<ISymbol>, ? extends SymbolRelation> factory) {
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
   * Loads the traces of all files into a single repository. If several files
   * contain a trace of the same symbol, the traces are merged and the
   * artifact path and documentation of the first one are kept.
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
   * Serializes the repository. Traces of symbols whose kind cannot be
   * determined are left out, and so are relation targets whose kind cannot
   * be determined; both are reported via {@link Log#error(String)}.
   */
  public String serialize(TraceRepository repository) {
    Preconditions.checkNotNull(repository);
    kinds.clear();
    try {
      JsonPrinter printer = new JsonPrinter();
      printer.beginObject();
      printer.member(JsonDeSers.KIND, TraceRepository.KIND);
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
    printer.member(JsonDeSers.KIND, SymbolTrace.KIND);
    printer.beginObject(SYMBOL);
    serializeSymbolMembers(printer, trace.getSymbol(), kind.get());
    printer.endObject();
    trace.getArtifactPath().ifPresent(path -> printer.member(ARTIFACT_PATH, path));
    trace.getDocumentation().ifPresent(text -> printer.member(DOCUMENTATION, text));
    printer.beginArray(ELEMENTS);
    for (SymbolRelation relation : trace.getRelations()) {
      serializeRelation(printer, relation);
    }
    printer.endArray();
    printer.endObject();
  }

  protected void serializeRelation(JsonPrinter printer, SymbolRelation relation) {
    Map<ISymbol, String> targets = new LinkedHashMap<>();
    for (ISymbol target : relation.getTargets()) {
      kindOf(target).ifPresent(kind -> targets.put(target, kind));
    }
    if (targets.isEmpty()) {
      return;
    }
    printer.beginObject();
    printer.member(JsonDeSers.KIND, relation.getKind());
    printer.beginArray(SYMBOLS);
    targets.forEach((target, kind) -> {
      printer.beginObject();
      serializeSymbolMembers(printer, target, kind);
      printer.endObject();
    });
    printer.endArray();
    printer.endObject();
  }

  protected void serializeSymbolMembers(JsonPrinter printer, ISymbol symbol, String kind) {
    printer.member(JsonDeSers.KIND, kind);
    printer.member(JsonDeSers.NAME, symbol.getName());
    printer.member(JsonDeSers.FULL_NAME, symbol.getFullName());
    printer.member(JsonDeSers.PACKAGE_NAME, symbol.getPackageName());
  }

  /**
   * Determines the kind of the symbol. The kind of a {@link TraceSymbol} is
   * known. Other symbols are serialized with the Symbols2Json of their
   * language, which prints the kind its symbol DeSer serializes them with.
   *
   * @return the kind, or empty if it cannot be determined (reported via
   * {@link Log#error(String)}, once per symbol and serialization)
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
   * Deserializes a repository. Malformed parts are reported via
   * {@link Log#error(String)} and skipped: a malformed trace, relation, or
   * relation target is left out, and a malformed artifact path is not set.
   */
  public TraceRepository deserialize(String json) {
    Preconditions.checkNotNull(json);
    TraceRepository repository = new TraceRepository();
    deserialize(json, repository);
    return repository;
  }

  protected void deserialize(String json, TraceRepository repository) {
    JsonObject object = JsonParser.parseJsonObject(json);
    if (object == null || !hasKind(object, TraceRepository.KIND)) {
      return;
    }
    for (JsonElement trace : object.getArrayMemberOpt(TRACES).orElse(List.of())) {
      Optional.ofNullable(trace.getAsJsonObject())
        .ifPresent(traceJson -> deserializeTrace(traceJson, repository));
    }
  }

  protected void deserializeTrace(JsonObject json, TraceRepository repository) {
    if (!hasKind(json, SymbolTrace.KIND)) {
      return;
    }
    Optional<TraceSymbol> symbol = Optional.ofNullable(json.getObjectMember(SYMBOL))
      .flatMap(this::deserializeSymbol);
    if (symbol.isEmpty()) {
      return;
    }
    SymbolTrace trace = repository.getTrace(symbol.get());
    if (trace.getArtifactPath().isEmpty()) {
      json.getStringMemberOpt(ARTIFACT_PATH)
        .filter(path -> !path.isBlank())
        .flatMap(this::deserializeArtifactPath)
        .ifPresent(trace::setArtifactPath);
    }
    if (trace.getDocumentation().isEmpty()) {
      json.getStringMemberOpt(DOCUMENTATION).ifPresent(trace::setDocumentation);
    }
    for (JsonElement relation : json.getArrayMemberOpt(ELEMENTS).orElse(List.of())) {
      Optional.ofNullable(relation.getAsJsonObject())
        .flatMap(this::deserializeRelation)
        .ifPresent(trace::addRelation);
    }
  }

  /**
   * @param path {@code file:line:column}; the file may contain colons, e.g.,
   *             a drive letter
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

  protected Optional<SymbolRelation> deserializeRelation(JsonObject json) {
    Optional<String> kind = requiredString(json, JsonDeSers.KIND);
    if (kind.isEmpty()) {
      return Optional.empty();
    }
    List<ISymbol> targets = new ArrayList<>();
    for (JsonElement target : json.getArrayMemberOpt(SYMBOLS).orElse(List.of())) {
      Optional.ofNullable(target.getAsJsonObject())
        .flatMap(this::deserializeSymbol)
        .ifPresent(targets::add);
    }
    if (targets.isEmpty()) {
      Log.error("0xA7502 Relation of kind '" + kind.get() + "' has no targets.");
      return Optional.empty();
    }
    Function<List<ISymbol>, ? extends SymbolRelation> factory =
      relationFactories.get(kind.get());
    return Optional.of(factory != null
      ? factory.apply(targets)
      : new GenericRelation(kind.get(), targets));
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
   * @return whether the JSON object has the expected kind; if not, an error
   * is reported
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
   * @return the string member, unless it is missing or blank; both are
   * reported via {@link Log#error(String)}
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
