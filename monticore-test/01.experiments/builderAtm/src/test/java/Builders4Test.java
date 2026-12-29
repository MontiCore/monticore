/* (c) https://github.com/MontiCore/monticore */

import java.io.IOException;

import de.monticore.runtime.junit.MCAssertions;
import de.monticore.runtime.junit.TestWithMCLanguage;
import g1.G1Mill;
import g3.G3Mill;
import org.antlr.v4.runtime.RecognitionException;

import de.se_rwth.commons.logging.Log;
import de.se_rwth.commons.logging.LogStub;
import g1._ast.ASTT;
import g2.G2Mill;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Builders4Test {
  
  ASTT t7,t8,t9,t10;

  @BeforeEach
  public void setUp() throws RecognitionException, IOException {
    LogStub.init();
    Log.enableFailQuick(false);
    Log.getFindings().clear();
    G2Mill.init();
    t7 =  G2Mill.tBuilder().build();
    t8 =  G2Mill.tBuilder().build();
    t9 =  G2Mill.tBuilder().build();
    t10 =  G2Mill.tBuilder().build();
	// MB: TODO: Die beiden naechsten Zeilen koennen erst nach dem naechsten
	// Release aus. Das reset der SuperGrammar funktioniert erst dann.
    G1Mill.reset();
    G2Mill.reset();
    G3Mill.reset();
  }
  
  // tests whether generated build-setters work
  // (here: Overwriting T)
  @Test
  public void testG1MillS() throws IOException {
    G1Mill.init();
    g1._ast.ASTS s =  G1Mill.sBuilder()
    		.setA(t7)
    		.setA(t8)
		.build();
    assertSame(t8, s.getA());
    assertNotSame(t7, s.getA());
    assertEquals(g1._ast.ASTS.class, s.getClass());
    MCAssertions.assertNoFindings();
  }
  
  // tests whether generated build-setters work in G2
  @Test
  public void testG2MillS() throws IOException {
    G2Mill.init();
    g2._ast.ASTS s =  G2Mill.sBuilder()
                .setA(t7)
                .setB(t8)
                .addC(t9)
                .addC(t10)
                .build();
    assertSame(t7, s.getA());
    assertSame(t8, s.getB());
    assertEquals(5, s.sizeC());  // 3 are predefined in the hc builder
    assertSame(t10, s.getC(4));
    assertEquals(g2._ast.ASTS.class, s.getClass());
    MCAssertions.assertNoFindings();
  }

  // tests: Builder from G2 derived through G1
  @Test
  public void testG2MillSthroughG1() throws IOException {
    G2Mill.init();
    g1._ast.ASTS s =  G1Mill.sBuilder()
                .setA(t7)
                .build();
    assertEquals(g2._ast.ASTS.class, s.getClass());
    // 3 are predefined in the hc builder
    assertEquals(3, ((g2._ast.ASTS)s).sizeC());
    MCAssertions.assertNoFindings();
  }

  // tests: Builder from G3 derived through G1
  @Test
  public void testG3MillSthroughG1G2() throws IOException {
    G3Mill.init();
    g2._ast.ASTS s2 =  G2Mill.sBuilder()
                .setA(t7)
                .build();
    // the hwc Mill from G2 doesn't operate anymore, because S is
    // overwritten (so the result is 0) 
    assertEquals(0, s2.sizeC());
    assertEquals(g3._ast.ASTS.class, s2.getClass());
    MCAssertions.assertNoFindings();
  }

  // tests: Builder from G3 derived through G1
  @Test
  public void testG3MillSthroughG1G2G3() throws IOException {
    G3Mill.init();
    g3._ast.ASTS s3 =  G3Mill.sBuilder()
                .setA(t7)
                .build();
    // the hwc Mill from G2 doesn't operate anymore, because S is 
    // overwritten (so the result is 0)
    assertEquals(0, s3.sizeC());
    assertEquals(g3._ast.ASTS.class, s3.getClass());
    MCAssertions.assertNoFindings();
  }

}
