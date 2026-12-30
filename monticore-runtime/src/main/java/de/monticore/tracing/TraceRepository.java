/* (c) https://github.com/MontiCore/monticore */
package de.monticore.tracing;

import com.google.common.base.Preconditions;
import de.monticore.symboltable.ISymbol;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Stores the traces of symbols, at most one per symbol.
 * <p>
 * A symbol is identified by its full name.
 * Its kind is not used,
 * because the kind of a language's symbol is only known
 * with the Symbols2Json of the language, see {@link TraceDeSer},
 * and a repository may contain symbols of several languages.
 * As a consequence, symbols of different kinds with the same full name,
 * e.g., a component type and a class named alike,
 * share a trace:
 * the trace has the symbol and the location of the first one,
 * and the relations of both.
 * Likewise, relations of the same type to two such symbols are equal,
 * so that a trace keeps only the first one.
 * Traces of such symbols, and relations to them, must be stored in separate repositories.
 * <p>
 * The repository is not a {@link Map},
 * as it ensures that each trace is stored under the full name of its symbol,
 * which the methods of a map would not.
 */
public class TraceRepository {

  protected final Map<String, SymbolTrace> traces = new LinkedHashMap<>();

  /**
   * Returns the trace of the symbol, creating it if absent,
   * see {@link SymbolTrace#SymbolTrace(ISymbol)}.
   */
  public SymbolTrace getTrace(ISymbol symbol) {
    Preconditions.checkNotNull(symbol);
    return traces.computeIfAbsent(symbol.getFullName(),
      fullName -> new SymbolTrace(symbol));
  }

  /**
   * Adds the trace unless the repository has a trace of a symbol
   * with the same full name.
   *
   * @return the trace stored for the symbol: the given one, or the one present before
   */
  public SymbolTrace addTraceIfAbsent(SymbolTrace trace) {
    Preconditions.checkNotNull(trace);
    return traces.computeIfAbsent(trace.getSymbol().getFullName(), fullName -> trace);
  }

  /**
   * @return the trace of the symbol, if present; a trace is not created
   */
  public Optional<SymbolTrace> findTrace(ISymbol symbol) {
    Preconditions.checkNotNull(symbol);
    return findTrace(symbol.getFullName());
  }

  /**
   * @return the trace of the symbol with the full name, if present
   */
  public Optional<SymbolTrace> findTrace(String fullName) {
    Preconditions.checkNotNull(fullName);
    return Optional.ofNullable(traces.get(fullName));
  }

  /**
   * @return all traces in the order they were added
   */
  public Collection<SymbolTrace> getAllTraces() {
    return Collections.unmodifiableCollection(traces.values());
  }
}
