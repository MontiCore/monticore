// (c) https://github.com/MontiCore/monticore
package de.monticore.tests.expressionsandstatements.rte;

/**
 * common supertype of {@link Car} and {@link Ship},
 * used to test members of union types
 */
public abstract class Vehicle {

  public int wheels;

  protected Vehicle(int wheels) {
    this.wheels = wheels;
  }

  public String vehicleMethod() {
    return "vehicle";
  }

  public abstract String getKind();

}
