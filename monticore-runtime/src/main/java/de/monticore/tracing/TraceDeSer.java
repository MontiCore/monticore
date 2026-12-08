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
import de.monticore.tracing.relation.ExtendRelation;
import de.monticore.tracing.relation.IncludeRelation;
import de.monticore.tracing.relation.RefinementRelation;
import de.monticore.tracing.relation.SatisfiesRelation;
import de.monticore.tracing.relation.SpecializeRelation;
import de.monticore.tracing.relation.SymbolRelation;
import de.monticore.tracing.relation.UsageRelation;
import de.monticore.visitor.ITraverser;
import de.se_rwth.commons.logging.Log;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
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
 * as plain {@link SymbolRelation}s.
 * <p>
 * Malformed input is reported via {@link Log#error(String)} and aborts
 * (de-)serialization with an {@link IllegalArgumentException}.
 */
public class TraceDeSer {

  public static final String TRACES = "traces";
  public static final String SYMBOL = "symbol";
  public static final String ARTEFACT_PATH = "artefactPath";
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
  protected final Map<ISymbol, String> kinds = new IdentityHashMap<>();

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
    registerRelationKind(IncludeRelation.KIND, IncludeRelation::new);
    registerRelationKind(SpecializeRelation.KIND, SpecializeRelation::new);
    registerRelationKind(ExtendRelation.KIND, ExtendRelation::new);
    registerRelationKind(UsageRelation.KIND, UsageRelation::new);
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
   * artefact path of the first one is kept.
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
    printer.beginObject();
    printer.member(JsonDeSers.KIND, SymbolTrace.KIND);
    printer.beginObject(SYMBOL);
    serializeSymbolMembers(printer, trace.getSymbol());
    printer.endObject();
    trace.getArtefactPath().ifPresent(path -> printer.member(ARTEFACT_PATH, path));
    printer.beginArray(ELEMENTS);
    for (SymbolRelation relation : trace.getRelations()) {
      serializeRelation(printer, relation);
    }
    printer.endArray();
    printer.endObject();
  }

  protected void serializeRelation(JsonPrinter printer, SymbolRelation relation) {
    printer.beginObject();
    printer.member(JsonDeSers.KIND, relation.getKind());
    printer.beginArray(SYMBOLS);
    for (ISymbol target : relation.getTargets()) {
      printer.beginObject();
      serializeSymbolMembers(printer, target);
      printer.endObject();
    }
    printer.endArray();
    printer.endObject();
  }

  protected void serializeSymbolMembers(JsonPrinter printer, ISymbol symbol) {
    printer.member(JsonDeSers.KIND, kindOf(symbol));
    printer.member(JsonDeSers.NAME, symbol.getName());
    printer.member(JsonDeSers.FULL_NAME, symbol.getFullName());
    printer.member(JsonDeSers.PACKAGE_NAME, symbol.getPackageName());
  }

  /**
   * Determines the kind of the symbol. The kind of a {@link TraceSymbol} is
   * known. Other symbols are serialized with the Symbols2Json of their
   * language, which prints the kind its symbol DeSer serializes them with.
   */
  protected String kindOf(ISymbol symbol) {
    if (symbol instanceof TraceSymbol traceSymbol) {
      return traceSymbol.getKind();
    }
    return kinds.computeIfAbsent(symbol, this::serializedKindOf);
  }

  protected String serializedKindOf(ISymbol symbol) {
    if (symbols2Json.isEmpty() || symbols2JsonPrinter.isEmpty()) {
      throw error("0xA7507 Cannot determine the kind of symbol '"
        + symbol.getFullName() + "' without the Symbols2Json of its language.");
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
    return kind.orElseThrow(() -> error("0xA7508 Cannot determine the kind of symbol '"
      + symbol.getFullName() + "', the Symbols2Json does not serialize it."));
  }

  ///////////////////////////// DESERIALIZATION /////////////////////////////

  public TraceRepository deserialize(String json) {
    Preconditions.checkNotNull(json);
    TraceRepository repository = new TraceRepository();
    deserialize(json, repository);
    return repository;
  }

  protected void deserialize(String json, TraceRepository repository) {
    JsonObject object = JsonParser.parseJsonObject(json);
    if (object == null) {
      throw error("0xA7500 Trace file does not contain a JSON object.");
    }
    checkKind(object, TraceRepository.KIND);
    for (JsonElement trace : optionalArray(object, TRACES)) {
      deserializeTrace(asObject(trace, TRACES), repository);
    }
  }

  protected void deserializeTrace(JsonObject json, TraceRepository repository) {
    checkKind(json, SymbolTrace.KIND);
    if (!json.hasObjectMember(SYMBOL)) {
      throw error("0xA7501 Missing JSON object member '" + SYMBOL + "'.");
    }
    SymbolTrace trace = repository.getTrace(
      deserializeSymbol(json.getObjectMember(SYMBOL)));
    if (trace.getArtefactPath().isEmpty()) {
      json.getStringMemberOpt(ARTEFACT_PATH)
        .filter(path -> !path.isBlank())
        .ifPresent(trace::setArtefactPath);
    }
    for (JsonElement relation : optionalArray(json, ELEMENTS)) {
      trace.addRelation(deserializeRelation(asObject(relation, ELEMENTS)));
    }
  }

  protected SymbolRelation deserializeRelation(JsonObject json) {
    String kind = requiredString(json, JsonDeSers.KIND);
    List<ISymbol> targets = new ArrayList<>();
    for (JsonElement target : optionalArray(json, SYMBOLS)) {
      targets.add(deserializeSymbol(asObject(target, SYMBOLS)));
    }
    if (targets.isEmpty()) {
      throw error("0xA7502 Relation of kind '" + kind + "' has no targets.");
    }
    Function<List<ISymbol>, ? extends SymbolRelation> factory =
      relationFactories.get(kind);
    return factory != null
      ? factory.apply(targets)
      : new SymbolRelation(kind, targets);
  }

  protected TraceSymbol deserializeSymbol(JsonObject json) {
    String fullName = requiredString(json, JsonDeSers.FULL_NAME);
    return new TraceSymbol(
      requiredString(json, JsonDeSers.KIND),
      json.getStringMemberOpt(JsonDeSers.NAME)
        .orElse(fullName.substring(fullName.lastIndexOf('.') + 1)),
      fullName,
      json.getStringMemberOpt(JsonDeSers.PACKAGE_NAME).orElse(""));
  }

  protected void checkKind(JsonObject json, String expected) {
    String kind = requiredString(json, JsonDeSers.KIND);
    if (!expected.equals(kind)) {
      throw error("0xA7503 Expected JSON object of kind '"
        + expected + "', but found '" + kind + "'.");
    }
  }

  protected String requiredString(JsonObject json, String member) {
    return json.getStringMemberOpt(member)
      .filter(value -> !value.isBlank())
      .orElseThrow(() -> error(
        "0xA7504 Missing or empty JSON string member '" + member + "'."));
  }

  /**
   * Missing arrays are treated as empty, as {@link JsonPrinter} omits empty
   * arrays.
   */
  protected List<JsonElement> optionalArray(JsonObject json, String member) {
    if (!json.hasMember(member)) {
      return Collections.emptyList();
    }
    if (!json.hasArrayMember(member)) {
      throw error("0xA7505 JSON member '" + member + "' must be an array.");
    }
    return json.getArrayMember(member);
  }

  protected JsonObject asObject(JsonElement element, String member) {
    if (!element.isJsonObject()) {
      throw error("0xA7506 Entries of JSON array '" + member
        + "' must be objects.");
    }
    return element.getAsJsonObject();
  }

  protected IllegalArgumentException error(String message) {
    Log.error(message);
    return new IllegalArgumentException(message);
  }
}
