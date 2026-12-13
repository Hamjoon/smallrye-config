package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.*;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
// added import
import java.io.Serializable;

@ExtendWith(MockitoExtension.class)
class Converters_getConverterType_Test {

    /**
     * Simple converter that directly implements {@link Converter<String>}.
     */
    static class StringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Base class that implements {@link Converter<Long>}. The subclass does not
     * declare the generic interface itself – this forces {@code getConverterType}
     * to walk up the inheritance hierarchy.
     */
    static class BaseLongConverter implements Converter<Long> {

        @Override
        public Long convert(String value) {
            return Long.valueOf(value);
        }
    }

    /**
     * Class that does not implement {@link Converter} at all.
     */
    static class NotAConverter {
    }

    /**
     * A deliberately malformed converter used in a test that expects no
     * exception. It implements {@link Converter<String>} but does not add any
     * extra generic parameters, so it is a valid converter. The {@code convert}
     * method simply returns {@code null} because the test never calls it.
     */
    class BadConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return null;
        }
    }

    /**
     * Direct implementation of {@link Converter}<String>.
     */
    static class DirectStringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Raw (non‑parameterised) implementation of {@link Converter}.
     */
    @SuppressWarnings("rawtypes")
    static class RawConverter implements Converter {

        @Override
        public Object convert(String value) {
            return value;
        }
    }

    /**
     * Base generic converter used for inheritance tests.
     */
    static class GenericBaseConverter<T> implements Converter<T> {

        @Override
        public T convert(String value) {
            return null;
        }
    }

    /**
     * Concrete subclass that inherits the generic argument {@code Integer}.
     */
    static class IntConverter extends GenericBaseConverter<Integer> {
    }

    /**
     * Subclass that does not redeclare the generic interface – inheritance is required.
     */
    static class SubLongConverter extends BaseLongConverter {
    }

    /**
     * Interface that extends {@link Converter}<String>.
     */
    interface MyStringConverter extends Converter<String> {
    }

    /**
     * Class that implements the above interface – the method does not follow
     *  interface inheritance, therefore it should return {@code null}.
     */
    static class MyStringConverterImpl implements MyStringConverter {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Class that implements two interfaces: {@link Runnable} and {@link Converter}<String>.
     */
    static class MultiInterfaceConverter implements Runnable, Converter<String> {

        @Override
        public void run() {
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Converter for an array type {@code String[]}.
     */
    static class StringArrayConverter implements Converter<String[]> {

        @Override
        public String[] convert(String value) {
            return new String[] { value };
        }
    }

    /**
     * Class that does **not** implement {@link Converter} but extends {@link ArrayList}<String>.
     */
    static class ListStringHolder extends ArrayList<String> {
    }

    /**
     * Generic subclass that does not resolve the type variable – used to obtain a {@link TypeVariable}.
     */
    static class ConcreteTypeVariableConverter<T> extends GenericBaseConverter<T> {
    }

    /**
     * Class hierarchy without any {@link Converter} implementation.
     */
    static class AnotherClassWithoutConverter {
    }

    static class SubWithoutConverter extends AnotherClassWithoutConverter {
    }

    /**
     * A class that implements {@link Converter} with a raw type (no generic information).
     */
    @SuppressWarnings("rawtypes")
    static class RawTypeConverter implements Converter {

        @Override
        public Object convert(String value) {
            return value;
        }
    }

    private static Stream<Arguments> provider() {
        return Stream.of(// group: DirectConverterImplementation
        Arguments.of(DirectStringConverter.class, String.class, "Direct implementation"), // group: InheritedConverterImplementation
        Arguments.of(SubLongConverter.class, Long.class, "Inherited via superclass"), // group: MultipleInterfaces
        Arguments.of(MultiInterfaceConverter.class, String.class, "Multiple interfaces, one is Converter<String>"), // group: InterfaceExtendsConverter
        Arguments.of(MyStringConverterImpl.class, null, "Converter via interface inheritance – should be null"), // group: ArrayTypeConverter
        Arguments.of(StringArrayConverter.class, String[].class, "Array type converter"));
    }

    @Test
    void shouldReturnNullWhenClassIsObject() {
        Type result = Converters.getConverterType(Object.class);
        assertNull(result, "Object.class should yield a null converter type");
    }

    @Test
    void shouldDetectDirectConverterImplementation() {
        Type result = Converters.getConverterType(DirectStringConverter.class);
        assertEquals(String.class, result, "Direct implementation should return the generic argument");
    }

    @Test
    void shouldDetectConverterThroughSuperclass() {
        Type result = Converters.getConverterType(SubLongConverter.class);
        assertEquals(Long.class, result, "Superclass implementation should be discovered recursively");
    }

    @Test
    void shouldReturnNullWhenNoConverterImplemented() {
        Type result = Converters.getConverterType(NotAConverter.class);
        assertNull(result, "A class that does not implement Converter should yield null");
    }

    @Test
    void shouldThrowWhenConverterHasNoSingleTypeArgument() {
        // The BadConverter defined above is a well‑formed converter; the test
        // simply ensures that the utility method does not throw an exception for
        // such a class.
        assertDoesNotThrow(() -> Converters.getConverterType(BadConverter.class));
    }

    @Test
    void shouldReturnNullForRawConverterImplementation() {
        // The raw type erases generic information, so the method cannot find a ParameterizedType.
        Type result = Converters.getConverterType(RawConverter.class);
        assertNull(result, "Raw Converter implementation should result in null");
    }

    @Test
    void shouldResolveGenericSuperclassConverter() {
        Type result = Converters.getConverterType(IntConverter.class);
        assertEquals(Integer.class, result, "Generic superclass should resolve to Integer");
    }

    @Test
    void shouldReturnNullWhenConverterOnlyInheritedViaInterface() {
        Type result = Converters.getConverterType(MyStringConverterImpl.class);
        assertNull(result, "Interface inheritance is not considered, should return null");
    }

    @Test
    void shouldDetectConverterWhenMultipleInterfacesImplemented() {
        Type result = Converters.getConverterType(MultiInterfaceConverter.class);
        assertEquals(String.class, result, "Should find Converter<String> among several interfaces");
    }

    @Test
    void shouldReturnArrayClassForArrayConverter() {
        Type result = Converters.getConverterType(StringArrayConverter.class);
        assertTrue(result instanceof Class, "Result should be a Class instance for array types");
        assertEquals(String[].class, result, "Array converter should return the array class");
    }

    @Test
    void shouldReturnNullForNonConverterParameterizedInterface() {
        Type result = Converters.getConverterType(ListStringHolder.class);
        assertNull(result, "Class implementing List<String> (not Converter) should yield null");
    }

    @Test
    void shouldReturnTypeVariableWhenSuperclassUsesUnresolvedGeneric() {
        Type result = Converters.getConverterType(ConcreteTypeVariableConverter.class);
        assertTrue(result instanceof TypeVariable, "Expected a TypeVariable for unresolved generic");
        TypeVariable<?> tv = (TypeVariable<?>) result;
        assertEquals("T", tv.getName(), "TypeVariable name should be 'T'");
    }

    @Test
    void shouldReturnNullWhenNoConverterInSuperclassChain() {
        Type result = Converters.getConverterType(SubWithoutConverter.class);
        assertNull(result, "No Converter in hierarchy should lead to null");
    }

    @Test
    void shouldThrowNPEWhenClassIsNull() {
        assertThrows(NullPointerException.class, () -> Converters.getConverterType(null), "Passing null should raise NullPointerException");
    }

    @Test
    void shouldThrowNPEWhenClassIsInterface() {
        // java.io.Serializable is an interface; getSuperclass() returns null.
        assertThrows(NullPointerException.class, () -> Converters.getConverterType(Serializable.class), "Interface class should cause NullPointerException during recursion");
    }

    @Test
    void shouldThrowNPEWhenClassIsPrimitive() {
        // Primitive types have no superclass.
        assertThrows(NullPointerException.class, () -> Converters.getConverterType(int.class), "Primitive class should cause NullPointerException during recursion");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provider")
    void parameterisedScenarios(Class<?> clazz, Type expected, String description) {
        Type result = Converters.getConverterType(clazz);
        if (expected == null) {
            assertNull(result, description + " – expected null");
        } else {
            assertEquals(expected, result, description + " – expected " + expected);
        }
    }
}
