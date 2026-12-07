package de.monticore.temporal.temporalbasis.interpreter;

import com.google.common.base.Preconditions;
import de.monticore.interpreter.calculations.MICalculationValue;
import de.monticore.interpreter.util.InterpreterData;
import de.monticore.temporal.temporalbasis._ast.ASTDate;
import de.monticore.temporal.temporalbasis._ast.ASTDateTime;
import de.monticore.temporal.temporalbasis._ast.ASTPeriod;
import de.monticore.temporal.temporalbasis._ast.ASTTime;
import de.monticore.temporal.temporalbasis._visitor.TemporalBasisInheritanceHandler;
import de.monticore.temporal.temporalbasis._visitor.TemporalBasisVisitor2;
import de.monticore.values.MCValueObject;

public class TemporalBasisInterpreter extends TemporalBasisInheritanceHandler
  implements TemporalBasisVisitor2 {
    protected InterpreterData iData;
    protected boolean visitingDateTimeNode;

  public TemporalBasisInterpreter(InterpreterData iData) {
    this.iData = Preconditions.checkNotNull(iData);
  }

  @Override
  public void endVisit(ASTDate node) {
    if (!visitingDateTimeNode) {
      final MCValueObject value = new MCValueObject(node.toTemporal());
      iData.putCalculation((MICalculationValue) frame -> value);
    }
  }

  @Override
  public void endVisit(ASTTime node) {
    if (!visitingDateTimeNode) {
      final MCValueObject value = new MCValueObject(node.toTemporal());
      iData.putCalculation((MICalculationValue) frame -> value);
    }
  }

  @Override
  public void endVisit(ASTDateTime node) {
    visitingDateTimeNode = false;
    final MCValueObject value = new MCValueObject(node.toTemporal());
    iData.putCalculation((MICalculationValue) frame -> value);
  }

  @Override
  public void visit(ASTDateTime node) {
    visitingDateTimeNode = true;
  }

/*
  // ASTPeriod.toTemporal() needs to be implemented first
  @Override
  public void endVisit(ASTPeriod node) {
   final MCValueObject value = new MCValueObject(node.toTemporal());
   iData.putCalculation((MICalculationValue) frame -> value);
  }
*/
}
