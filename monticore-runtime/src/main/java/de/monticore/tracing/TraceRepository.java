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
 * Stores the {@link SymbolTrace}s of symbols, at most one per symbol.
 * <p>
 * Symbols are identified by their full name, so that, e.g., a symbol and its
 * surrogate share a trace. Hence, symbols of different kinds with the same
 * full name share a trace as well.
 */
public class TraceRepository {

  public static final String KIND = "de.monticore.tracing.TraceRepository";

  protected final Map<String, SymbolTrace> traces = new LinkedHashMap<>();

  /**
   * Returns the trace of the symbol, creating it if absent. A new trace's
   * artefact path is derived from the symbol's source position, see
   * {@link SymbolTrace#SymbolTrace(ISymbol)}.
   */
  public SymbolTrace getTrace(ISymbol symbol) {
    Preconditions.checkNotNull(symbol);
    return traces.computeIfAbsent(symbol.getFullName(),
      fullName -> new SymbolTrace(symbol));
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
   * @return all traces in insertion order
   */
  public Collection<SymbolTrace> getAllTraces() {
    return Collections.unmodifiableCollection(traces.values());
  }
}
