package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Type;
import java.util.Comparator;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import java.lang.reflect.TypeVariable;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class Converters_getConverterType_Test {

    /**
     * Inherits the Converter implementation from {@link StringConverter}.
     */
    static class SubStringConverter extends StringConverter {
    }

    /**
     * Simple {@code Converter<String>} implementation.
     */
    static class StringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Implements {@code Converter<Integer>} and an unrelated interface {@code Comparator<Integer>}.
     */
    static class MultiConverter implements Converter<Integer>, Comparator<Integer> {

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }

        @Override
        public int compare(Integer o1, Integer o2) {
            return o1.compareTo(o2);
        }
    }

    /**
     * Raw (non‑generic) implementation of {@code Converter}.
     */
    @SuppressWarnings("rawtypes")
    static class RawConverter implements Converter {

        @Override
        public Object convert(String value) {
            return value;
        }
    }

    /**
     * Generic superclass that implements {@code Converter<T>}.
     */
    static class GenericConverter<T> implements Converter<T> {

        @Override
        public T convert(String value) {
            // not used in the tests
            return null;
        }
    }

    /**
     * Subclass that does not bind the generic type – the type argument stays unresolved.
     */
    static class SubGenericConverter extends GenericConverter<Object> {
        // No additional implementation; the generic type is inherited as a type variable.
    }

    /**
     * Superclass that implements {@code Converter<String>}.
     */
    static class SuperStringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Subclass that inherits the converter implementation from {@link SuperStringConverter}.
     */
    static class ChildStringConverter extends SuperStringConverter {
    }

    /**
     * Converter for {@code List<String>}.
     */
    static class ListStringConverter implements Converter<List<String>> {

        @Override
        public List<String> convert(String value) {
            return null;
        }
    }

    /**
     * Class that does not implement {@code Converter} at all.
     */
    static class NoConverter {
    }

    // ----------------------------------------------------------------------
    private static java.util.stream.Stream<Arguments> normalCases() {
        return java.util.stream.Stream.of(// Direct implementation
        Arguments.of(StringConverter.class, String.class, "Direct implementation of Converter<String>"), // Inherited implementation
        Arguments.of(SubStringConverter.class, String.class, "Inherited Converter<String> from superclass"), // Multiple interfaces – should still pick the Converter generic argument
        Arguments.of(MultiConverter.class, Integer.class, "Implements Converter<Integer> plus another interface"), // Raw Converter – no generic information, expect null
        Arguments.of(RawConverter.class, null, "Raw Converter (no generic type) should yield null"), // Generic superclass with unresolved type variable
        Arguments.of(SubGenericConverter.class, TypeVariable.class, "Generic superclass leaving type variable unresolved"), // Child inherits Converter<String> from a concrete superclass
        Arguments.of(ChildStringConverter.class, String.class, "Subclass inherits concrete Converter<String>"), // Parameterized type List<String>
        Arguments.of(ListStringConverter.class, java.lang.reflect.ParameterizedType.class, "Converter for List<String> should return a ParameterizedType"), // Class that does not implement Converter
        Arguments.of(NoConverter.class, null, "Non‑converter class must return null"), // java.lang.Integer (standard JDK class, not a Converter)
        Arguments.of(Integer.class, null, "Standard JDK class should return null"), // java.lang.Object – special case in the implementation
        Arguments.of(Object.class, null, "Object.class must return null"));
    }

    // ----------------------------------------------------------------------
    private static java.util.stream.Stream<Arguments> exceptionCases() {
        return java.util.stream.Stream.of(Arguments.of(null, NullPointerException.class, "Passing null should throw NPE"), Arguments.of(int.class, NullPointerException.class, "Primitive type (int) has no superclass – recursion leads to NPE"), Arguments.of(List.class, NullPointerException.class, "Interface (List) has no superclass – recursion leads to NPE"));
    }

    // ----------------------------------------------------------------------
    @Test
    void getConverterType_directImplementation() {
        Type type = Converters.getConverterType(StringConverter.class);
        assertEquals(String.class, type, "Should return the generic type argument of the Converter");
    }

    @Test
    void getConverterType_inheritedImplementation() {
        // SubStringConverter does not declare the interface itself; it inherits it from its superclass.
        Type type = Converters.getConverterType(SubStringConverter.class);
        assertEquals(String.class, type, "Should walk the class hierarchy and find the generic argument");
    }

    @Test
    void getConverterType_multipleInterfaces() {
        // The class implements Converter<Integer> and also Comparator<Integer>.
        // The method should still return the type argument of the Converter interface.
        Type type = Converters.getConverterType(MultiConverter.class);
        assertEquals(Integer.class, type, "Should correctly identify the Converter generic argument even with other interfaces");
    }

    @Test
    void getConverterType_noConverter() {
        // A class that does not implement Converter should yield null.
        Type type = Converters.getConverterType(NoConverter.class);
        assertNull(type, "Non‑converter classes must return null");
    }

    @Test
    void getConverterType_objectClass() {
        // Special‑case for Object.class defined in the implementation.
        Type type = Converters.getConverterType(Object.class);
        assertNull(type, "Object.class must return null");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalCases")
    void getConverterType_various(Class<?> clazz, Class<?> expectedClass, String description) {
        Type result = Converters.getConverterType(clazz);
        if (expectedClass == null) {
            assertNull(result, description);
        } else if (expectedClass == TypeVariable.class) {
            // The method should return a TypeVariable instance for an unresolved generic.
            assertTrue(result instanceof TypeVariable, description);
        } else if (expectedClass == java.lang.reflect.ParameterizedType.class) {
            // For List<String> we only verify that the returned type is a ParameterizedType.
            assertTrue(result instanceof java.lang.reflect.ParameterizedType, description);
            // Additional sanity check: the raw type should be java.util.List
            java.lang.reflect.ParameterizedType pt = (java.lang.reflect.ParameterizedType) result;
            assertEquals(List.class, pt.getRawType(), "Raw type of the ParameterizedType should be List");
        } else {
            // Concrete class expected (e.g., String.class, Integer.class)
            assertEquals(expectedClass, result, description);
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionCases")
    void getConverterType_exceptions(Class<?> clazz, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> Converters.getConverterType(clazz), description);
    }

    // ----------------------------------------------------------------------
    @Test
    void getConverterType_directImplementation_explicit() {
        Type type = Converters.getConverterType(StringConverter.class);
        assertEquals(String.class, type, "Should return the generic type argument of the Converter");
    }

    @Test
    void getConverterType_inheritedImplementation_explicit() {
        Type type = Converters.getConverterType(SubStringConverter.class);
        assertEquals(String.class, type, "Should walk the class hierarchy and find the generic argument");
    }

    @Test
    void getConverterType_multipleInterfaces_explicit() {
        Type type = Converters.getConverterType(MultiConverter.class);
        assertEquals(Integer.class, type, "Should correctly identify the Converter generic argument even with other interfaces");
    }

    @Test
    void getConverterType_noConverter_explicit() {
        Type type = Converters.getConverterType(NoConverter.class);
        assertNull(type, "Non‑converter classes must return null");
    }

    @Test
    void getConverterType_objectClass_explicit() {
        Type type = Converters.getConverterType(Object.class);
        assertNull(type, "Object.class must return null");
    }
}
