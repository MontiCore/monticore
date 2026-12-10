// (c) https://github.com/MontiCore/monticore
package de.monticore.tests.expressionsandstatements.rte;

/**
 * simple class to test union types, s.a. {@link Vehicle}
 */
public class Car extends Vehicle {

  public Car() {
    super(4);
  }

  @Override
  public String getKind() {
    return "car";
  }

  public String carMethod() {
    return "car only";
  }

}
