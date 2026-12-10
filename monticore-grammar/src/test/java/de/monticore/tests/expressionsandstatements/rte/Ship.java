// (c) https://github.com/MontiCore/monticore
package de.monticore.tests.expressionsandstatements.rte;

/**
 * simple class to test union types, s.a. {@link Vehicle}
 */
public class Ship extends Vehicle {

  public Ship() {
    super(0);
  }

  @Override
  public String getKind() {
    return "ship";
  }

}
