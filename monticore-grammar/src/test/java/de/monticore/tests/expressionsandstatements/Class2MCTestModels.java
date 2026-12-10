// (c) https://github.com/MontiCore/monticore
package de.monticore.tests.expressionsandstatements;

import de.monticore.tests.expressionsandstatements.rte.AClass;
import de.monticore.tests.expressionsandstatements.rte.Person;
import de.monticore.tests.expressionsandstatements.rte.Student;
import org.junit.jupiter.params.provider.Arguments;

import java.util.ArrayList;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * Contains test data for Class2MC test
 * containing behavior and expected results.
 * For, e.g., interpreter/code generator
 */
public class Class2MCTestModels {

  /**
   * To be added to each model.
   * Deliberately kept separately to simplify test naming.
   *
   * @return the prefix
   */
  static public String getModelPrefix() {
    return "import " + AClass.class.getPackageName() + ".*;"
        + System.lineSeparator()
        + "AClass aClass = AClass();" + System.lineSeparator()
        + "Person person = Person(\"Sage\", 23);" + System.lineSeparator()
        + "Student student = Student(\"Quinn\", 19, 8243721);"
        + System.lineSeparator();
  }

  static public Stream<Arguments> getClass2MCCases() {
    return Stream.of(
        getAClassCases(),
        getEnumCases(),
        getNativeJavaCases(),
        getInstanceOfCases(),
        getCreatorExpressionCases(),
        getTypeCastingCases()
    ).flatMap(Function.identity());
  }

  static protected Stream<Arguments> getAClassCases() {
    return Stream.of(
        Arguments.of("aClass.var_boolean", false),
        Arguments.of("aClass.var_byte", (byte) 0),
        Arguments.of("aClass.var_short", (short) 0),
        Arguments.of("aClass.var_char", (char) 0),
        Arguments.of("aClass.var_int", 0),
        Arguments.of("aClass.var_long", 0L),
        Arguments.of("aClass.var_float", 0.0f),
        Arguments.of("aClass.var_double", 0.0d),
        Arguments.of("aClass.var_Boolean", false),
        Arguments.of("aClass.var_Byte", (byte) 0),
        Arguments.of("aClass.var_Short", (short) 0),
        Arguments.of("aClass.var_Character", (char) 0),
        Arguments.of("aClass.var_Integer", 0),
        Arguments.of("aClass.var_Long", 0L),
        Arguments.of("aClass.var_Float", 0.0f),
        Arguments.of("aClass.var_Double", 0.0d),
        Arguments.of("aClass.var_String", ""),

        Arguments.of("AClass.var_s_boolean", false),
        Arguments.of("AClass.var_s_byte", (byte) 0),
        Arguments.of("AClass.var_s_short", (short) 0),
        Arguments.of("AClass.var_s_char", (char) 0),
        Arguments.of("AClass.var_s_int", 0),
        Arguments.of("AClass.var_s_long", 0L),
        Arguments.of("AClass.var_s_float", 0.0f),
        Arguments.of("AClass.var_s_double", 0.0d),
        Arguments.of("AClass.var_s_Boolean", false),
        Arguments.of("AClass.var_s_Byte", (byte) 0),
        Arguments.of("AClass.var_s_Short", (short) 0),
        Arguments.of("AClass.var_s_Character", (char) 0),
        Arguments.of("AClass.var_s_Integer", 0),
        Arguments.of("AClass.var_s_Long", 0L),
        Arguments.of("AClass.var_s_Float", 0.0f),
        Arguments.of("AClass.var_s_Double", 0.0d),
        Arguments.of("AClass.var_s_String", ""),

        Arguments.of("aClass.get_var_boolean()", false),
        Arguments.of("aClass.get_var_byte()", (byte) 0),
        Arguments.of("aClass.get_var_short()", (short) 0),
        Arguments.of("aClass.get_var_char()", (char) 0),
        Arguments.of("aClass.get_var_int()", 0),
        Arguments.of("aClass.get_var_long()", 0L),
        Arguments.of("aClass.get_var_float()", 0.0f),
        Arguments.of("aClass.get_var_double()", 0.0d),
        Arguments.of("aClass.get_var_Boolean()", false),
        Arguments.of("aClass.get_var_Byte()", (byte) 0),
        Arguments.of("aClass.get_var_Short()", (short) 0),
        Arguments.of("aClass.get_var_Character()", (char) 0),
        Arguments.of("aClass.get_var_Integer()", 0),
        Arguments.of("aClass.get_var_Long()", 0L),
        Arguments.of("aClass.get_var_Float()", 0.0f),
        Arguments.of("aClass.get_var_Double()", 0.0d),
        Arguments.of("aClass.get_var_String()", ""),

        Arguments.of("AClass.get_var_s_boolean()", false),
        Arguments.of("AClass.get_var_s_byte()", (byte) 0),
        Arguments.of("AClass.get_var_s_short()", (short) 0),
        Arguments.of("AClass.get_var_s_char()", (char) 0),
        Arguments.of("AClass.get_var_s_int()", 0),
        Arguments.of("AClass.get_var_s_long()", 0L),
        Arguments.of("AClass.get_var_s_float()", 0.0f),
        Arguments.of("AClass.get_var_s_double()", 0.0d),
        Arguments.of("AClass.get_var_s_Boolean()", false),
        Arguments.of("AClass.get_var_s_Byte()", (byte) 0),
        Arguments.of("AClass.get_var_s_Short()", (short) 0),
        Arguments.of("AClass.get_var_s_Character()", (char) 0),
        Arguments.of("AClass.get_var_s_Integer()", 0),
        Arguments.of("AClass.get_var_s_Long()", 0L),
        Arguments.of("AClass.get_var_s_Float()", 0.0f),
        Arguments.of("AClass.get_var_s_Double()", 0.0d),
        Arguments.of("AClass.get_var_s_String()", ""),

        Arguments.of("aClass.set_var_boolean(true); aClass.var_boolean", true),
        Arguments.of("aClass.set_var_byte((byte)1); aClass.var_byte", (byte) 1),
        Arguments.of("aClass.set_var_short((short)2); aClass.var_short", (short) 2),
        Arguments.of("aClass.set_var_char('R'); aClass.var_char", 'R'),
        Arguments.of("aClass.set_var_int(3); aClass.var_int", 3),
        Arguments.of("aClass.set_var_long(4L); aClass.var_long", 4L),
        Arguments.of("aClass.set_var_float(5.0f); aClass.var_float", 5.0f),
        Arguments.of("aClass.set_var_double(6.0); aClass.var_double", 6.0d),
        Arguments.of("aClass.set_var_Boolean(true); aClass.var_Boolean", true),
        Arguments.of("aClass.set_var_Byte((byte)7); aClass.var_Byte", (byte) 7),
        Arguments.of("aClass.set_var_Short((short)8); aClass.var_Short", (short) 8),
        Arguments.of("aClass.set_var_Character('E'); aClass.var_Character", 'E'),
        Arguments.of("aClass.set_var_Integer(9); aClass.var_Integer", 9),
        Arguments.of("aClass.set_var_Long(10L); aClass.var_Long", 10L),
        Arguments.of("aClass.set_var_Float(11.0f); aClass.var_Float", 11.0f),
        Arguments.of("aClass.set_var_Double(12.0); aClass.var_Double", 12.0d),
        Arguments.of("aClass.set_var_String(\"A\"); aClass.var_String", "A"),

        Arguments.of("AClass.set_var_s_boolean(true); AClass.var_s_boolean", true),
        Arguments.of("AClass.set_var_s_byte((byte)13); AClass.var_s_byte", (byte) 13),
        Arguments.of("AClass.set_var_s_short((short)14); AClass.var_s_short", (short) 14),
        Arguments.of("AClass.set_var_s_char('P'); AClass.var_s_char", 'P'),
        Arguments.of("AClass.set_var_s_int(15); AClass.var_s_int", 15),
        Arguments.of("AClass.set_var_s_long(16L); AClass.var_s_long", 16L),
        Arguments.of("AClass.set_var_s_float(17.0f); AClass.var_s_float", 17.0f),
        Arguments.of("AClass.set_var_s_double(18.0); AClass.var_s_double", 18.0d),
        Arguments.of("AClass.set_var_s_Boolean(true); AClass.var_s_Boolean", true),
        Arguments.of("AClass.set_var_s_Byte((byte)19); AClass.var_s_Byte", (byte) 19),
        Arguments.of("AClass.set_var_s_Short((short)20); AClass.var_s_Short", (short) 20),
        Arguments.of("AClass.set_var_s_Character('L'); AClass.var_s_Character", 'L'),
        Arguments.of("AClass.set_var_s_Integer(21); AClass.var_s_Integer", 21),
        Arguments.of("AClass.set_var_s_Long(22L); AClass.var_s_Long", 22L),
        Arguments.of("AClass.set_var_s_Float(23.0f); AClass.var_s_Float", 23.0f),
        Arguments.of("AClass.set_var_s_Double(24.0); AClass.var_s_Double", 24.0d),
        Arguments.of("AClass.set_var_s_String(\"B\"); AClass.var_s_String", "B"),

        Arguments.of("aClass.var_boolean = true; aClass.var_boolean", true),
        Arguments.of("aClass.var_byte = (byte)1; aClass.var_byte", (byte) 1),
        Arguments.of("aClass.var_short = (short)2; aClass.var_short", (short) 2),
        Arguments.of("aClass.var_char = 'R'; aClass.var_char", 'R'),
        Arguments.of("aClass.var_int = 3; aClass.var_int", 3),
        Arguments.of("aClass.var_long = 4L; aClass.var_long", 4L),
        Arguments.of("aClass.var_float = 5.0f; aClass.var_float", 5.0f),
        Arguments.of("aClass.var_double = 6.0; aClass.var_double", 6.0d),
        Arguments.of("aClass.var_Boolean = true; aClass.var_Boolean", true),
        Arguments.of("aClass.var_Byte = (byte)7; aClass.var_Byte", (byte) 7),
        Arguments.of("aClass.var_Short = (short)8; aClass.var_Short", (short) 8),
        Arguments.of("aClass.var_Character = 'E'; aClass.var_Character", 'E'),
        Arguments.of("aClass.var_Integer = 9; aClass.var_Integer", 9),
        Arguments.of("aClass.var_Long = 10L; aClass.var_Long", 10L),
        Arguments.of("aClass.var_Float = 11.0f; aClass.var_Float", 11.0f),
        Arguments.of("aClass.var_Double = 12.0; aClass.var_Double", 12.0d),
        Arguments.of("aClass.var_String = \"C\"; aClass.var_String", "C"),

        Arguments.of("AClass.var_s_boolean = true; AClass.var_s_boolean", true),
        Arguments.of("AClass.var_s_byte = (byte)13; AClass.var_s_byte", (byte) 13),
        Arguments.of("AClass.var_s_short = (short)14; AClass.var_s_short", (short) 14),
        Arguments.of("AClass.var_s_char = 'P'; AClass.var_s_char", 'P'),
        Arguments.of("AClass.var_s_int = 15; AClass.var_s_int", 15),
        Arguments.of("AClass.var_s_long = 16L; AClass.var_s_long", 16L),
        Arguments.of("AClass.var_s_float = 17.0f; AClass.var_s_float", 17.0f),
        Arguments.of("AClass.var_s_double = 18.0; AClass.var_s_double", 18.0d),
        Arguments.of("AClass.var_s_Boolean = true; AClass.var_s_Boolean", true),
        Arguments.of("AClass.var_s_Byte = (byte)19; AClass.var_s_Byte", (byte) 19),
        Arguments.of("AClass.var_s_Short = (short)20; AClass.var_s_Short", (short) 20),
        Arguments.of("AClass.var_s_Character = 'L'; AClass.var_s_Character", 'L'),
        Arguments.of("AClass.var_s_Integer = 21; AClass.var_s_Integer", 21),
        Arguments.of("AClass.var_s_Long = 22L; AClass.var_s_Long", 22L),
        Arguments.of("AClass.var_s_Float = 23.0f; AClass.var_s_Float", 23.0f),
        Arguments.of("AClass.var_s_Double = 24.0; AClass.var_s_Double", 24.0d),
        Arguments.of("AClass.var_s_String = \"D\"; AClass.var_s_String", "D")
    );
  }

  static protected Stream<Arguments> getEnumCases() {
    return Stream.of(
        Arguments.of("Color.GREEN == Color.GREEN", true),
        Arguments.of("Color.GREEN == Color.RED", false),
        Arguments.of("Color.GREEN.equals(Color.GREEN)", true),
        Arguments.of("Color.GREEN.equals(Color.RED)", false)
    );
  }

  static protected Stream<Arguments> getNativeJavaCases() {
    return Stream.of(
        Arguments.of("java.lang.Integer.MAX_VALUE", Integer.MAX_VALUE),
        Arguments.of("java.lang.Math.abs(-2)", 2),
        Arguments.of("((java.lang.Integer) 5) + 2.0", 7.0),
        Arguments.of("((java.lang.Integer) 5) + (java.lang.Double) 2", 7.0),
        Arguments.of("ArrayList()", new ArrayList<>()),
        // test inner calls to void functions
        Arguments.of("(() -> aClass.set_var_int(3))(); aClass.var_int", 3),
        Arguments.of("ArrayList<Integer> l = ArrayList(); (() -> l.clear())(); l.size()", 0)
    );
  }

  static public Stream<Arguments> getInstanceOfCases() {
    return Stream.of(
        Arguments.of("person instanceof Student", false),
        Arguments.of(
            "Person s = student; s instanceof Student",
            true
        ),
        Arguments.of(
            " typeif person instanceof Student then true else false",
            false
        ),
        Arguments.of(
            "Person s = student;"
                + " typeif s instanceof Student then s.getStudentID() else -1",
            8243721
        )
    );
  }

  static public Stream<Arguments> getCreatorExpressionCases() {
    return Stream.of(
        Arguments.of("new Person(\"Rowan\", 33).getAge()", 33),
        Arguments.of(
            "new Person(\"Rowan\", 33)",
            new Person("Rowan", 33)
        ),
        Arguments.of(
            "new Student(\"Quinn\", 21, 42)",
            new Student("Quinn", 21, 42)
        ),
        Arguments.of("(new Person[1])[0]", null),
        Arguments.of("(new Person[1][2][][])[0][0]", null)
    );
  }

  /**
   * Union types are represented as Object in Java,
   * thus, using their members and passing them as arguments
   * requires conversion to the expected Java type.
   */
  static public Stream<Arguments> getUnionCases() {
    return Stream.of(
        getUnionMemberCases(),
        getUnionOverloadCases(),
        getUnionFunctionCases(),
        getUnionAssignabilityCases()
    ).flatMap(Function.identity());
  }

  static protected Stream<Arguments> getUnionMemberCases() {
    return Stream.of(
        // fields of the least upper bound;
        // methods of a union are only resolved if all of its types
        // share the same symbol, which is not the case with Class2MC
        Arguments.of("((Car | Ship) Car()).wheels", 4),
        Arguments.of("(Car | Ship) v = Ship(); v.wheels", 0),
        Arguments.of("(Car | Ship) v = Car(); v.wheels + 1", 5),
        Arguments.of("(true ? Car() : Ship()).wheels", 4),
        Arguments.of("(false ? Car() : Ship()).wheels", 0),
        // members after narrowing
        Arguments.of("((Vehicle) (Car | Ship) Ship()).getKind()", "ship"),
        Arguments.of("((Car) (Car | Ship) Car()).carMethod()", "car only"),
        Arguments.of("(Car | Ship) v = Car(); v instanceof Car", true),
        Arguments.of("(Car | Ship) v = Ship(); v instanceof Car", false),
        Arguments.of(
            "(Car | Ship) v = Car();"
                + " typeif v instanceof Car then v.carMethod() else \"other\"",
            "car only"
        ),
        Arguments.of(
            "(Car | Ship) v = Ship();"
                + " typeif v instanceof Car then v.wheels + 10 else v.wheels",
            0
        )
    );
  }

  static protected Stream<Arguments> getUnionOverloadCases() {
    return Stream.of(
        // the most specific overload for the union is selected
        Arguments.of("Overloads.describe(Car())", "Car"),
        Arguments.of("Overloads.describe((Car | Ship) Car())", "Vehicle"),
        Arguments.of("(Car | Ship) v = Ship(); Overloads.describe(v)", "Vehicle"),
        Arguments.of("Overloads.describe(true ? Car() : Ship())", "Vehicle"),
        Arguments.of("Overloads.describe((Car | String) Car())", "Object"),
        Arguments.of("Overloads.number((int | long) 1)", "long"),
        Arguments.of("Overloads.number((int | double) 1)", "double"),
        Arguments.of("Overloads.number((int | String) 1)", "Object"),
        Arguments.of("(int | long) n = 1; Overloads.number(n)", "long")
    );
  }

  static protected Stream<Arguments> getUnionFunctionCases() {
    return Stream.of(
        // lambda parameters of union type
        Arguments.of("(((Car | Ship) v) -> v.wheels)(Car())", 4),
        Arguments.of(
            "(Car | Ship) -> int f = ((Car | Ship) v) -> v.wheels; f(Ship())",
            0
        ),
        // lambdas returning a union
        Arguments.of("() -> (Car | Ship) f = () -> Car(); f().wheels", 4),
        Arguments.of(
            "boolean -> (Car | Ship) f = (boolean b) -> b ? Car() : Ship();"
                + " f(false).wheels",
            0
        )
    );
  }

  /**
   * A value assigned to a union is converted to the union's type
   * it is a subtype of, or else assignable to,
   * e.g., 1 -> (Long | String) is stored as Long, not as Integer.
   */
  static protected Stream<Arguments> getUnionAssignabilityCases() {
    return Stream.of(
        // subtype of a member
        Arguments.of("(double | String) x = 1; x", 1.0),
        Arguments.of("(long | String) x = 1; x", 1L),
        // only assignable to a member
        Arguments.of("(Integer | String) x = 1; x", 1),
        Arguments.of("(Long | String) x = 1; x", 1L),
        Arguments.of("(Long | String) x = 1; (Long) x", 1L),
        Arguments.of("(Double | String) x = 1; x", 1.0),
        Arguments.of("(int | String) x = Integer.valueOf(1); x", 1),
        Arguments.of("(int | String) x = Integer.valueOf(1); (int) x", 1),
        // normalized to (Double | String), as Long is a subtype of Double
        Arguments.of("(Long | Double | String) x = 1; x", 1.0)
    );
  }

  static protected Stream<Arguments> getTypeCastingCases() {
    return Stream.of(
        // first and foremost for MontiArc doing odd stuff
        Arguments.of("(Object)(Boolean)true", true),
        Arguments.of("(Object)(Float)4", (float) 4),
        Arguments.of("(boolean)(Boolean)(Object)(Boolean)true", true),
        Arguments.of("(float)(Float)(Object)(Float)4", (float) 4),
        Arguments.of("(Comparable<Boolean>)(Boolean)true", true),
        Arguments.of("(Comparable<Integer>)(Integer)4", 4),
        Arguments.of("(Object)\"a\"", "a"),
        Arguments.of("(R\"a\")((Object)\"a\")", "a"),
        Arguments.of("(Comparable<Integer>)(Integer)4", 4),
        Arguments.of("((Integer | Double)Integer.valueOf(4)).equals(4.0)", true)
        // no support yet
        //Arguments.of("((Comparable<Integer> & Number)Integer.valueOf(4)).equals(4)", true)
    );
  }

}
