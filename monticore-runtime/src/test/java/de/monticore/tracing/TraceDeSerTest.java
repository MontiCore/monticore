/* (c) https://github.com/MontiCore/monticore */
package de.monticore.tracing;

import de.monticore.ast.ASTCNodeMock;
import de.monticore.ast.ASTNode;
import de.monticore.ast.Comment;
import de.monticore.symboltable.IScope;
import de.monticore.symboltable.ISymbol;
import de.monticore.symboltable.modifiers.AccessModifier;
import de.monticore.symboltable.serialization.JsonDeSers;
import de.monticore.symboltable.serialization.JsonPrinter;
import de.monticore.symboltable.stereotypes.IStereotypeReference;
import de.monticore.tracing.relation.GeneralizationRelation;
import de.monticore.tracing.relation.RefinementRelation;
import de.monticore.tracing.relation.SatisfiesRelation;
import de.monticore.tracing.relation.SymbolRelation;
import de.monticore.tracing.relation.UnknownRelation;
import de.monticore.tracing.relation.UsageRelation;
import de.monticore.tracing.relation.VerifyRelation;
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
   * @return a DeSer whose "Symbols2Json" serializes test symbols
   * with the kind {@link #KIND},
   * as a language's Symbols2Json would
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
    original.getTrace(b).addRelation(new RefinementRelation(a));
    original.getTrace(c).addRelation(new SatisfiesRelation(a));
    original.getTrace(c).addRelation(new SatisfiesRelation(b));
    original.getTrace(c).addRelation(new GeneralizationRelation(b));
    original.getTrace(a).addRelation(new UsageRelation(b));
    original.getTrace(a).addRelation(new UsageRelation(c));
    original.getTrace(a).addRelation(new VerifyRelation(b));

    TraceDeSer deSer = deSer();
    TraceRepository loaded = deSer.deserialize(deSer.serialize(original));

    assertEquals(describe(original), describe(loaded));
    SymbolTrace loadedB = loaded.findTrace("a.B").orElseThrow();
    assertEquals(Optional.of("B.m:2:3"), loadedB.getArtifactPath());
    TraceSymbol symbolB = assertInstanceOf(TraceSymbol.class, loadedB.getSymbol());
    assertEquals(KIND, symbolB.getKind());
    assertEquals("B", symbolB.getName());
    assertEquals("a.B", symbolB.getFullName());
    assertEquals("a", symbolB.getPackageName());
    assertEquals(2, loaded.findTrace(c).orElseThrow()
      .getRelations(SatisfiesRelation.KIND).size());
    assertTrue(loaded.findTrace(c).orElseThrow().getRelations().stream()
      .anyMatch(relation -> relation instanceof SatisfiesRelation));
    assertTrue(loaded.findTrace(a).orElseThrow().getRelations(UsageRelation.KIND).stream()
      .allMatch(relation -> relation instanceof UsageRelation));
    assertEquals(1, loaded.findTrace(a).orElseThrow().getRelations(VerifyRelation.KIND).size());
    assertTrue(loaded.findTrace(a).orElseThrow().getRelations(VerifyRelation.KIND).stream()
      .allMatch(relation -> relation instanceof VerifyRelation));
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
    original.getTrace(a).addRelation(new UnknownRelation("foo.Bar", a));

    String json = deSer().serialize(original);
    TraceRepository loaded = new TraceDeSer().deserialize(json);

    assertEquals(json, new TraceDeSer().serialize(loaded));
    SymbolRelation relation = loaded.findTrace(a).orElseThrow()
      .getRelations().iterator().next();
    assertEquals(new UnknownRelation("foo.Bar", a), relation);
    assertTrue(relation instanceof UnknownRelation);
  }

  @Test
  public void testRegisteredRelationKind() {
    TestSymbol a = new TestSymbol("a", "A", "A.m:1:1");
    TraceRepository original = new TraceRepository();
    original.getTrace(a).addRelation(new CustomRelation(a));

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
    repository.getTrace(new TraceSymbol(KIND, "B", "a.B", "a"));

    TraceRepository loaded = new TraceDeSer()
      .deserialize(new TraceDeSer().serialize(repository));

    assertErrorCodes("0xA7507");
    assertTrue(loaded.findTrace("a.A").isEmpty(), "the live symbol is left out");
    assertTrue(loaded.findTrace("a.B").isPresent());
  }

  @Test
  public void testSymbolOfOtherLanguageFails() {
    TraceRepository repository = new TraceRepository();
    repository.getTrace(new TraceSymbol(KIND, "A", "a.A", "a"))
      .addRelation(new RefinementRelation(new OtherSymbol()));

    TraceRepository loaded = new TraceDeSer().deserialize(deSer().serialize(repository));

    assertErrorCodes("0xA7508");
    assertTrue(loaded.findTrace("a.A").orElseThrow().getRelations().isEmpty(),
      "the relation to a symbol without kind is left out");
  }

  @Test
  public void testTracesAreIdentifiedByFullName() {
    TraceRepository repository = new TraceRepository();
    SymbolTrace trace = repository.getTrace(new TestSymbol("a", "A", "A.m:1:1"));

    assertSame(trace, repository.getTrace(new TestSymbol("a", "A", "X.m:9:9")));
    assertEquals(Optional.of("A.m:1:1"), trace.getArtifactPath());
  }

  @Test
  public void testRelationsAreComparedByKindAndTargetNames() {
    TestSymbol a = new TestSymbol("a", "A", "A.m:1:1");
    TestSymbol sameAsA = new TestSymbol("a", "A", "X.m:1:1");
    SymbolTrace trace = new SymbolTrace(new TestSymbol("a", "B", "B.m:1:1"));

    assertTrue(trace.addRelation(new RefinementRelation(a)));
    assertFalse(trace.addRelation(new RefinementRelation(sameAsA)));
    assertTrue(trace.addRelation(new SatisfiesRelation(a)));
    assertEquals(2, trace.getRelations().size());
    assertEquals(new UnknownRelation(RefinementRelation.KIND, a), new RefinementRelation(sameAsA));
    assertThrows(IllegalArgumentException.class, () -> new UnknownRelation(" ", a));
  }

  @Test
  public void testWronglyTypedElementsAreIgnored() {
    String json = "{\"kind\":\"de.monticore.tracing.TraceRepository\",\"traces\":[{"
      + "\"kind\":\"de.monticore.tracing.SymbolTrace\","
      + "\"symbol\":{\"kind\":\"k\",\"fullName\":\"a.A\"},\"artifactPath\":\"A.m:1:1\","
      + "\"relations\":\"oops\"}]}";

    TraceRepository loaded = new TraceDeSer().deserialize(json);

    assertErrorCodes();
    assertTrue(loaded.findTrace("a.A").orElseThrow().getRelations().isEmpty());
  }

  @Test
  public void testMissingFullNameFails() {
    String json = "{\"kind\":\"de.monticore.tracing.TraceRepository\",\"traces\":[{"
      + "\"kind\":\"de.monticore.tracing.SymbolTrace\","
      + "\"symbol\":{\"kind\":\"k\"},\"artifactPath\":\"A.m:1:1\"},{"
      + "\"kind\":\"de.monticore.tracing.SymbolTrace\","
      + "\"symbol\":{\"kind\":\"k\",\"fullName\":\"a.B\"}}]}";

    TraceRepository loaded = new TraceDeSer().deserialize(json);

    assertErrorCodes("0xA0572");
    assertEquals(List.of("a.B"), loaded.getAllTraces().stream()
      .map(trace -> trace.getSymbol().getFullName()).collect(Collectors.toList()),
      "only the malformed trace is skipped");
  }

  @Test
  public void testArtifactPathWithoutFileName() {
    TraceRepository repository = new TraceRepository();
    SymbolTrace trace = repository.getTrace(new TestSymbol("a", "A", null));
    assertEquals(Optional.empty(), trace.getArtifactPath());

    TraceDeSer deSer = deSer();
    String json = deSer.serialize(repository);
    assertFalse(json.contains(TraceDeSer.ARTIFACT_PATH));
    assertEquals(Optional.empty(),
      deSer.deserialize(json).findTrace("a.A").orElseThrow().getArtifactPath());

    TraceRepository withDrive = new TraceRepository();
    SymbolTrace traceWithDrive = withDrive.addTraceIfAbsent(new SymbolTrace(
      new TestSymbol("a", "A", null), new SourcePosition(3, 5, "C:\\models\\A.m"),
      Optional.of(new SourcePosition(7, 1, "C:\\models\\A.m")), ""));
    assertEquals(Optional.of("C:\\models\\A.m:3:5"), traceWithDrive.getArtifactPath());
    SymbolTrace loadedWithDrive = deSer.deserialize(deSer.serialize(withDrive))
      .findTrace("a.A").orElseThrow();
    assertEquals(traceWithDrive.getArtifactPath(), loadedWithDrive.getArtifactPath());
    assertEquals(traceWithDrive.getEndPosition(), loadedWithDrive.getEndPosition());
  }

  @Test
  public void testEndPositionFromAstNode() {
    ASTNode node = new ASTCNodeMock();
    node.set_SourcePositionEnd(new SourcePosition(9, 2, "A.m"));
    TraceRepository repository = new TraceRepository();
    SymbolTrace trace = repository.getTrace(
      new TestSymbol("a", "A", "A.m:1:1").withAstNode(node));
    repository.getTrace(new TestSymbol("a", "B", "B.m:1:1").withAstNode(new ASTCNodeMock()));
    repository.getTrace(new TestSymbol("a", "C", "C.m:1:1"));
    assertEquals(Optional.of(new SourcePosition(9, 2, "A.m")), trace.getEndPosition());

    TraceDeSer deSer = deSer();
    TraceRepository loaded = deSer.deserialize(deSer.serialize(repository));

    assertEquals(trace.getEndPosition(),
      loaded.findTrace("a.A").orElseThrow().getEndPosition());
    assertTrue(loaded.findTrace("a.B").orElseThrow().getEndPosition().isEmpty());
    assertTrue(loaded.findTrace("a.C").orElseThrow().getEndPosition().isEmpty());
    assertTrue(Log.getFindings().isEmpty());
  }

  @Test
  public void testMalformedEndPositionFails() {
    for (String end : List.of("9", "9:x", "9:2:1", "")) {
      Log.clearFindings();
      String json = "{\"kind\":\"de.monticore.tracing.TraceRepository\",\"traces\":[{"
        + "\"kind\":\"de.monticore.tracing.SymbolTrace\","
        + "\"symbol\":{\"kind\":\"k\",\"fullName\":\"a.A\"},"
        + "\"artifactPath\":\"A.m:1:1\",\"endPosition\":\"" + end + "\"}]}";

      SymbolTrace trace = new TraceDeSer().deserialize(json).findTrace("a.A").orElseThrow();

      assertErrorCodes("0xA7505");
      assertEquals(Optional.of("A.m:1:1"), trace.getArtifactPath());
      assertTrue(trace.getEndPosition().isEmpty(), "only the end is unknown");
    }
  }

  @Test
  public void testMergedTracesKeepTheFirstLocation() {
    TraceDeSer deSer = deSer();
    TestSymbol b = new TestSymbol("a", "B", "B.m:1:1");
    TestSymbol c = new TestSymbol("a", "C", "C.m:1:1");
    TraceRepository first = new TraceRepository();
    first.getTrace(new TestSymbol("a", "A", "A.m:1:1")).addRelation(new UsageRelation(b));
    TraceRepository second = new TraceRepository();
    second.getTrace(new TestSymbol("a", "A", "X.m:9:9")).addRelation(new UsageRelation(c));

    TraceRepository merged = new TraceRepository();
    deSer.deserialize(deSer.serialize(first), merged);
    deSer.deserialize(deSer.serialize(second), merged);

    SymbolTrace trace = merged.findTrace("a.A").orElseThrow();
    assertEquals(Optional.of("A.m:1:1"), trace.getArtifactPath());
    assertEquals(List.of("a.B", "a.C"), trace.getRelations().stream()
      .map(relation -> relation.getTarget().getFullName()).collect(Collectors.toList()));
    assertTrue(Log.getFindings().isEmpty());
  }

  @Test
  public void testRelationWithoutSymbolFails() {
    String json = "{\"kind\":\"de.monticore.tracing.TraceRepository\",\"traces\":[{"
      + "\"kind\":\"de.monticore.tracing.SymbolTrace\","
      + "\"symbol\":{\"kind\":\"k\",\"fullName\":\"a.A\"},"
      + "\"relations\":[{\"kind\":\"r\"},"
      + "{\"kind\":\"r\",\"symbol\":{\"kind\":\"k\",\"fullName\":\"a.B\"}}]}]}";

    TraceRepository loaded = new TraceDeSer().deserialize(json);

    assertErrorCodes("0xA7502");
    assertEquals(List.of("r a.B"), loaded.findTrace("a.A").orElseThrow().getRelations()
      .stream().map(SymbolRelation::toString).collect(Collectors.toList()),
      "only the relation without symbol is skipped");
  }

  @Test
  public void testDocumentationFromComments() {
    ASTNode node = new ASTCNodeMock();
    node.add_PreComment(new Comment("/**\n   * A door.\n   * It opens.\n   */"));
    node.add_PreComment(new Comment("// Second comment"));
    node.add_PreComment(new Comment("/* */"));
    TraceRepository repository = new TraceRepository();
    SymbolTrace trace = repository.getTrace(
      new TestSymbol("a", "A", "A.m:1:1").withAstNode(node));
    repository.getTrace(new TestSymbol("a", "B", "B.m:1:1").withAstNode(new ASTCNodeMock()));

    assertEquals(Optional.of("/**\n   * A door.\n   * It opens.\n   */\n// Second comment\n/* */"),
      trace.getDocumentation());

    TraceDeSer deSer = deSer();
    TraceRepository loaded = deSer.deserialize(deSer.serialize(repository));
    assertEquals(trace.getDocumentation(),
      loaded.findTrace("a.A").orElseThrow().getDocumentation());
    assertEquals(Optional.empty(),
      loaded.findTrace("a.B").orElseThrow().getDocumentation());
    assertTrue(Log.getFindings().isEmpty());
  }

  @Test
  public void testMalformedArtifactPathFails() {
    String json = "{\"kind\":\"de.monticore.tracing.TraceRepository\",\"traces\":[{"
      + "\"kind\":\"de.monticore.tracing.SymbolTrace\","
      + "\"symbol\":{\"kind\":\"k\",\"fullName\":\"a.A\"},\"artifactPath\":\"A.m:x:1\"}]}";

    TraceRepository loaded = new TraceDeSer().deserialize(json);

    assertErrorCodes("0xA7509");
    assertEquals(Optional.empty(),
      loaded.findTrace("a.A").orElseThrow().getArtifactPath());
  }

  protected static String describe(TraceRepository repository) {
    return repository.getAllTraces().stream()
      .map(t -> t.getSymbol().getFullName() + "@" + t.getArtifactPath() + t.getRelations())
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

    public CustomRelation(ISymbol target) {
      super(KIND, target);
    }
  }

  /**
   * A minimal symbol without AST and enclosing scope.
   */
  protected static class TestSymbol implements ISymbol {

    protected final String packageName;
    protected final String name;
    protected final SourcePosition position;
    protected ASTNode astNode;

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
    protected TestSymbol withAstNode(ASTNode astNode) {
      this.astNode = astNode;
      return this;
    }

    @Override public boolean isPresentAstNode() { return astNode != null; }
    @Override public ASTNode getAstNode() {
      if (astNode == null) throw new IllegalStateException();
      return astNode;
    }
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
