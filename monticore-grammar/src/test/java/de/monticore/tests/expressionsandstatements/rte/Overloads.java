// (c) https://github.com/MontiCore/monticore
package de.monticore.tests.expressionsandstatements.rte;

/**
 * overloaded methods to test which one is selected,
 * e.g., if the argument is of a union type
 */
public class Overloads {

  public static String describe(Object o) {
    return "Object";
  }

  public static String describe(Vehicle v) {
    return "Vehicle";
  }

  public static String describe(Car c) {
    return "Car";
  }

  public static String describe(Ship s) {
    return "Ship";
  }

  public static String number(long l) {
    return "long";
  }

  public static String number(double d) {
    return "double";
  }

  public static String number(Object o) {
    return "Object";
  }

}
