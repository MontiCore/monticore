/* (c) https://github.com/MontiCore/monticore */
package de.monticore.tracing;

import de.monticore.ast.ASTNode;
import de.monticore.symboltable.IScope;
import de.monticore.symboltable.ISymbol;
import de.monticore.symboltable.modifiers.AccessModifier;
import de.monticore.symboltable.serialization.JsonDeSers;
import de.monticore.symboltable.serialization.JsonPrinter;
import de.monticore.symboltable.stereotypes.IStereotypeReference;
import de.monticore.tracing.relation.ExtendRelation;
import de.monticore.tracing.relation.IncludeRelation;
import de.monticore.tracing.relation.RefinementRelation;
import de.monticore.tracing.relation.SatisfiesRelation;
import de.monticore.tracing.relation.SymbolRelation;
import de.monticore.tracing.relation.UsageRelation;
import de.monticore.values.MCValue;
import de.monticore.visitor.ITraverser;
import de.se_rwth.commons.SourcePosition;
import de.se_rwth.commons.logging.Finding;
import de.se_rwth.commons.logging.Log;
import de.se_rwth.commons.logging.LogStub;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

public class TraceDeSerTest {

  protected static final String KIND = "test.TestSymbol";

  protected JsonPrinter printer;

  protected int serializations;

  @BeforeEach
  public void setUp() {
    LogStub.init();
    Log.enableFailQuick(false);
    printer = new JsonPrinter();
    serializations = 0;
  }

  /**
   * @return a DeSer whose "Symbols2Json" serializes test symbols with the
   * kind {@link #KIND}, as a language's Symbols2Json would
   */
  protected TraceDeSer deSer() {
    ITraverser symbols2Json = new ITraverser() {
      protected Set<Object> traversedElements = new HashSet<>();

      @Override
      public Set<Object> getTraversedElements() {
        return traversedElements;
      }

      @Override
      public void setTraversedElements(Set<Object> traversedElements) {
        this.traversedElements = traversedElements;
      }

      @Override
      public void handle(ISymbol symbol) {
        // like generated traversers, skip symbols traversed before
        if (!traversedElements.add(symbol)) {
          return;
        }
        if (symbol instanceof TestSymbol && !(symbol instanceof OtherSymbol)) {
          serializations++;
          printer.beginObject();
          printer.member(JsonDeSers.KIND, KIND);
          printer.member(JsonDeSers.NAME, symbol.getName());
          printer.endObject();
        }
      }
    };
    return new TraceDeSer(symbols2Json, printer);
  }

  @Test
  public void testRoundTrip() {
    TestSymbol a = new TestSymbol("a", "A", "A.m:1:1");
    TestSymbol b = new TestSymbol("a", "B", "B.m:2:3");
    TestSymbol c = new TestSymbol("a", "C", "C.m:1:1");

    TraceRepository original = new TraceRepository();
    original.getTrace(b).addRelation(new RefinementRelation(List.of(a)));
    original.getTrace(c).addRelation(new SatisfiesRelation(List.of(a, b)));
    original.getTrace(c).addRelation(new IncludeRelation(List.of(b)));
    original.getTrace(a).addRelation(new UsageRelation(List.of(b, c)));

    TraceDeSer deSer = deSer();
    TraceRepository loaded = deSer.deserialize(deSer.serialize(original));

    assertEquals(describe(original), describe(loaded));
    SymbolTrace loadedB = loaded.findTrace("a.B").orElseThrow();
    assertEquals(Optional.of("B.m:2:3"), loadedB.getArtefactPath());
    assertEquals(new TraceSymbol(KIND, "B", "a.B", "a"), loadedB.getSymbol());
    assertEquals(1, loaded.findTrace(c).orElseThrow()
      .getRelations(SatisfiesRelation.KIND).size());
    assertTrue(loaded.findTrace(c).orElseThrow().getRelations().stream()
      .anyMatch(relation -> relation instanceof SatisfiesRelation));
    assertTrue(loaded.findTrace(a).orElseThrow().getRelations().stream()
      .allMatch(relation -> relation instanceof UsageRelation));
    assertEquals(3, serializations, "the kind of each symbol is determined once");
    assertTrue(Log.getFindings().isEmpty());
  }

  @Test
  public void testSerializeRepeatedly() {
    TestSymbol a = new TestSymbol("a", "A", "A.m:1:1");
    TraceRepository repository = new TraceRepository();
    repository.getTrace(a);

    TraceDeSer deSer = deSer();
    assertEquals(deSer.serialize(repository), deSer.serialize(repository));
    assertTrue(Log.getFindings().isEmpty());
  }

  @Test
  public void testLoadedTracesSerializeWithoutSymbols2Json() {
    TestSymbol a = new TestSymbol("a", "A", "A.m:1:1");
    TraceRepository original = new TraceRepository();
    original.getTrace(a).addRelation(new SymbolRelation("foo.Bar", List.of(a)));

    String json = deSer().serialize(original);
    TraceRepository loaded = new TraceDeSer().deserialize(json);

    assertEquals(json, new TraceDeSer().serialize(loaded));
    SymbolRelation relation = loaded.findTrace(a).orElseThrow()
      .getRelations().iterator().next();
    assertEquals(new SymbolRelation("foo.Bar", List.of(a)), relation);
  }

  @Test
  public void testRegisteredRelationKind() {
    TestSymbol a = new TestSymbol("a", "A", "A.m:1:1");
    TraceRepository original = new TraceRepository();
    original.getTrace(a).addRelation(new CustomRelation(List.of(a)));

    TraceDeSer deSer = deSer();
    deSer.registerRelationKind(CustomRelation.KIND, CustomRelation::new);

    SymbolRelation loaded = deSer.deserialize(deSer.serialize(original))
      .findTrace(a).orElseThrow().getRelations().iterator().next();
    assertTrue(loaded instanceof CustomRelation);
  }

  @Test
  public void testSerializingLiveSymbolsRequiresSymbols2Json() {
    TraceRepository repository = new TraceRepository();
    repository.getTrace(new TestSymbol("a", "A", "A.m:1:1"));

    assertThrows(IllegalArgumentException.class,
      () -> new TraceDeSer().serialize(repository));
    assertErrorCodes("0xA7507");
  }

  @Test
  public void testSymbolOfOtherLanguageFails() {
    TraceRepository repository = new TraceRepository();
    repository.getTrace(new TraceSymbol(KIND, "A", "a.A", "a"))
      .addRelation(new RefinementRelation(List.of(new OtherSymbol())));

    assertThrows(IllegalArgumentException.class, () -> deSer().serialize(repository));
    assertErrorCodes("0xA7508");
  }

  @Test
  public void testTracesAreIdentifiedByFullName() {
    TraceRepository repository = new TraceRepository();
    SymbolTrace trace = repository.getTrace(new TestSymbol("a", "A", "A.m:1:1"));

    assertSame(trace, repository.getTrace(new TestSymbol("a", "A", "X.m:9:9")));
    assertEquals(Optional.of("A.m:1:1"), trace.getArtefactPath());
  }

  @Test
  public void testRelationsAreComparedByKindAndTargetNames() {
    TestSymbol a = new TestSymbol("a", "A", "A.m:1:1");
    TestSymbol sameAsA = new TestSymbol("a", "A", "X.m:1:1");
    SymbolTrace trace = new SymbolTrace(new TestSymbol("a", "B", "B.m:1:1"));

    assertTrue(trace.addRelation(new RefinementRelation(List.of(a))));
    assertFalse(trace.addRelation(new RefinementRelation(List.of(sameAsA))));
    assertTrue(trace.addRelation(new SatisfiesRelation(List.of(a))));
    assertEquals(2, trace.getRelations().size());
    assertEquals(1, new ExtendRelation(List.of(a, sameAsA)).getTargets().size());
    assertThrows(IllegalArgumentException.class, () -> new ExtendRelation(List.of()));
  }

  @Test
  public void testWronglyTypedElementsFail() {
    String json = "{\"kind\":\"de.monticore.tracing.TraceRepository\",\"traces\":[{"
      + "\"kind\":\"de.monticore.tracing.SymbolTrace\","
      + "\"symbol\":{\"kind\":\"k\",\"fullName\":\"a.A\"},\"artefactPath\":\"A.m:1:1\","
      + "\"elements\":\"oops\"}]}";

    assertThrows(IllegalArgumentException.class,
      () -> new TraceDeSer().deserialize(json));
    assertErrorCodes("0xA7505");
  }

  @Test
  public void testMissingFullNameFails() {
    String json = "{\"kind\":\"de.monticore.tracing.TraceRepository\",\"traces\":[{"
      + "\"kind\":\"de.monticore.tracing.SymbolTrace\","
      + "\"symbol\":{\"kind\":\"k\"},\"artefactPath\":\"A.m:1:1\"}]}";

    assertThrows(IllegalArgumentException.class,
      () -> new TraceDeSer().deserialize(json));
    assertErrorCodes("0xA7504");
  }

  @Test
  public void testArtefactPathWithoutFileName() {
    TraceRepository repository = new TraceRepository();
    SymbolTrace trace = repository.getTrace(new TestSymbol("a", "A", null));
    assertEquals(Optional.empty(), trace.getArtefactPath());

    TraceDeSer deSer = deSer();
    String json = deSer.serialize(repository);
    assertFalse(json.contains(TraceDeSer.ARTEFACT_PATH));
    assertEquals(Optional.empty(),
      deSer.deserialize(json).findTrace("a.A").orElseThrow().getArtefactPath());

    trace.setArtefactPath("A.m");
    assertEquals(Optional.of("A.m"),
      deSer.deserialize(deSer.serialize(repository))
        .findTrace("a.A").orElseThrow().getArtefactPath());
  }

  protected static String describe(TraceRepository repository) {
    return repository.getAllTraces().stream()
      .map(t -> t.getSymbol().getFullName() + "@" + t.getArtefactPath() + t.getRelations())
      .collect(Collectors.joining("\n"));
  }

  protected static void assertErrorCodes(String... codes) {
    assertEquals(List.of(codes), Log.getFindings().stream()
      .filter(Finding::isError)
      .map(f -> f.getMsg().substring(0, 7))
      .collect(Collectors.toList()));
  }

  protected static class CustomRelation extends SymbolRelation {

    public static final String KIND = "test.CustomRelation";

    public CustomRelation(List<ISymbol> targets) {
      super(KIND, targets);
    }
  }

  /**
   * A minimal symbol without AST and enclosing scope.
   */
  protected static class TestSymbol implements ISymbol {

    protected final String packageName;
    protected final String name;
    protected final SourcePosition position;

    /**
     * @param position {@code file:line:column}, or null for no file name
     */
    protected TestSymbol(String packageName, String name, String position) {
      this.packageName = packageName;
      this.name = name;
      if (position == null) {
        this.position = SourcePosition.getDefaultSourcePosition();
      } else {
        String[] parts = position.split(":");
        this.position = new SourcePosition(Integer.parseInt(parts[1]),
          Integer.parseInt(parts[2]), parts[0]);
      }
    }

    @Override public String getName() { return name; }
    @Override public String getPackageName() { return packageName; }
    @Override public String getFullName() { return packageName + "." + name; }
    @Override public SourcePosition getSourcePosition() { return position; }
    @Override public IScope getEnclosingScope() { return null; }
    @Override public void setAccessModifier(AccessModifier accessModifier) { }
    @Override public Map<IStereotypeReference, Optional<MCValue>> getStereoinfo() {
      return Collections.emptyMap();
    }
    @Override public boolean isPresentAstNode() { return false; }
    @Override public ASTNode getAstNode() { throw new IllegalStateException(); }
  }

  /**
   * A symbol of a language that the test's Symbols2Json does not serialize.
   */
  protected static class OtherSymbol extends TestSymbol {
    protected OtherSymbol() {
      super("x", "Other", "O.m:1:1");
    }
  }
}
