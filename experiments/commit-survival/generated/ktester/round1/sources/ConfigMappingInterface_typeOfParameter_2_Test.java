package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.*;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_typeOfParameter_2_Test {

    /**
     * Helper interface used only to obtain a {@link ParameterizedType}
     * via reflection. The generic method {@code map()} returns a
     * {@code Map<String, Integer>}, which at runtime is represented by a
     * {@link ParameterizedType}.
     */
    interface DummyGeneric {

        java.util.Map<String, Integer> map();
    }

    /**
     * Used to obtain a {@link ParameterizedType} for {@code Map<String,Integer>}
     */
    interface DummyMap {

        Map<String, Integer> map();
    }

    /**
     * Used to obtain a {@link ParameterizedType} for {@code List<Double>}
     */
    interface DummyListDouble {

        List<Double> list();
    }

    /**
     * Used to obtain a {@link ParameterizedType} for {@code List<String>}
     */
    interface DummyListString {

        List<String> list();
    }

    /**
     * Used to obtain a {@link ParameterizedType} for {@code List<? extends Number>}
     */
    interface DummyWildcardExtends {

        List<? extends Number> list();
    }

    /**
     * Used to obtain a {@link ParameterizedType} for {@code List<? super Integer>}
     */
    interface DummyWildcardSuper {

        List<? super Integer> list();
    }

    /**
     * Used to obtain a {@link ParameterizedType} for {@code Set<List<Double>>}
     */
    interface DummySetOfListDouble {

        Set<List<Double>> set();
    }

    /**
     * Used to obtain a {@link ParameterizedType} for {@code Map<String, List<Integer>>}
     */
    interface DummyMapStringToListInteger {

        Map<String, List<Integer>> map();
    }

    /**
     * Used to obtain a {@link ParameterizedType} for {@code Map<String, Map<Integer, Boolean>>}
     */
    interface DummyMapStringToMapIntegerBoolean {

        Map<String, Map<Integer, Boolean>> map();
    }

    /**
     * Used to obtain a {@link ParameterizedType} for {@code List<String>[]} (a GenericArrayType)
     */
    static class DummyGenericArray {

        List<String>[] array;
    }

    private static Stream<Arguments> provideSuccessfulCases() throws Exception {
        // Helper to fetch ParameterizedType from a method
        Method mapMethod = DummyMap.class.getMethod("map");
        Method listDoubleMethod = DummyListDouble.class.getMethod("list");
        Method listStringMethod = DummyListString.class.getMethod("list");
        Method wildcardExtendsMethod = DummyWildcardExtends.class.getMethod("list");
        Method wildcardSuperMethod = DummyWildcardSuper.class.getMethod("list");
        Method setOfListDoubleMethod = DummySetOfListDouble.class.getMethod("set");
        Method mapStringToListIntegerMethod = DummyMapStringToListInteger.class.getMethod("map");
        Method mapStringToMapIntegerBooleanMethod = DummyMapStringToMapIntegerBoolean.class.getMethod("map");
        // GenericArrayType for List<String>[]
        Field genericArrayField = DummyGenericArray.class.getDeclaredField("array");
        // should be GenericArrayType
        Type genericArrayType = genericArrayField.getGenericType();
        return Stream.of(// ParameterizedType handling
        Arguments.of(mapMethod.getGenericReturnType(), 0, "class java.lang.String"), Arguments.of(mapMethod.getGenericReturnType(), 1, "class java.lang.Integer"), Arguments.of(listDoubleMethod.getGenericReturnType(), 0, "class java.lang.Double"), // Nested ParameterizedType handling
        Arguments.of(mapStringToListIntegerMethod.getGenericReturnType(), 1, "java.util.List<java.lang.Integer>"), Arguments.of(mapStringToMapIntegerBooleanMethod.getGenericReturnType(), 1, "java.util.Map<java.lang.Integer, java.lang.Boolean>"), Arguments.of(setOfListDoubleMethod.getGenericReturnType(), 0, "java.util.List<java.lang.Double>"), // Wildcard type argument handling
        Arguments.of(wildcardExtendsMethod.getGenericReturnType(), 0, "? extends java.lang.Number"), // Generic array type argument handling
        Arguments.of(genericArrayField.getGenericType(), 0, "java.util.List<java.lang.String>[]"), // Non‑ParameterizedType handling
        Arguments.of(Date.class, 0, "class java.util.Date"), Arguments.of(String.class, 5, "class java.lang.String"), Arguments.of(int[].class, 3, "class [I"), Arguments.of(HashMap.class, 0, "class java.util.HashMap"), // WildcardType handling (non‑parameterized) – we obtain it via a method parameter
        Arguments.of(getWildcardSuperParameterType(), 5, "? super java.lang.Integer"), // Null handling
        Arguments.of(null, 0, "null"));
    }

    /**
     * Retrieves the {@link WildcardType} instance from the parameter of
     * {@link DummyWildcardSuper#list()}.
     *
     * @return the {@code ? super Integer} {@link WildcardType}
     */
    private static Type getWildcardSuperParameterType() throws NoSuchMethodException {
        Method m = DummyWildcardSuper.class.getMethod("list");
        // The return type is List<? super Integer>; we need the actual type argument.
        ParameterizedType pt = (ParameterizedType) m.getGenericReturnType();
        // this is the WildcardType
        return pt.getActualTypeArguments()[0];
    }

    private static Stream<Arguments> provideExceptionCases() throws NoSuchMethodException {
        Method listStringMethod = DummyListString.class.getMethod("list");
        Method mapMethod = DummyMap.class.getMethod("map");
        return Stream.of(// Index larger than actual type arguments
        Arguments.of(listStringMethod.getGenericReturnType(), 2, "ParameterizedType List<String> with index 2"), // Negative index
        Arguments.of(listStringMethod.getGenericReturnType(), -1, "ParameterizedType List<String> with index -1"), // Index out of range for Map<String,Integer>
        Arguments.of(mapMethod.getGenericReturnType(), 2, "ParameterizedType Map<String,Integer> with index 2"));
    }

    @Test
    void typeOfParameter_returnsActualTypeArgument_whenParameterizedType() throws NoSuchMethodException {
        // Obtain the generic return type of DummyGeneric.map()
        Method mapMethod = DummyGeneric.class.getMethod("map");
        Type genericReturnType = mapMethod.getGenericReturnType();
        assertTrue(genericReturnType instanceof ParameterizedType, "The return type should be a ParameterizedType");
        // Index 0 -> key type (String)
        Type keyType = ConfigMappingInterface.typeOfParameter(genericReturnType, 0);
        assertEquals(String.class, keyType, "Expected key type to be String");
        // Index 1 -> value type (Integer)
        Type valueType = ConfigMappingInterface.typeOfParameter(genericReturnType, 1);
        assertEquals(Integer.class, valueType, "Expected value type to be Integer");
    }

    @Test
    void typeOfParameter_returnsOriginalType_whenNotParameterized() {
        // Use a non‑parameterized type, e.g., String.class
        Type nonParamType = String.class;
        // The method should simply return the supplied type regardless of index
        Type result = ConfigMappingInterface.typeOfParameter(nonParamType, 0);
        assertEquals(String.class, result, "Expected the original type to be returned unchanged");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideSuccessfulCases")
    void typeOfParameter_successful(Type type, int index, String expectedDescription) {
        Type result = ConfigMappingInterface.typeOfParameter(type, index);
        // Normalise the description for comparison
        String actual = (result == null) ? "null" : result.toString();
        assertEquals(expectedDescription, actual, () -> "Unexpected result for type: " + type + " index: " + index);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideExceptionCases")
    void typeOfParameter_throwsArrayIndexOutOfBounds(Type type, int index, String description) {
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> ConfigMappingInterface.typeOfParameter(type, index), () -> "Expected ArrayIndexOutOfBoundsException for: " + description);
    }
}