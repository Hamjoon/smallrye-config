package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.*;
import java.time.Duration;
import java.util.Optional;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class Converters_getConverterType_Test {

    /**
     * Simple converter that implements {@code Converter<String>}.
     */
    static class StringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Sub‑class of {@link StringConverter} – does not directly implement {@code Converter},
     * but inherits the generic information.
     */
    static class SubStringConverter extends StringConverter {
    }

    /**
     * Converter that implements {@code Converter<List<String>>} – used to verify that a
     * {@link ParameterizedType} is correctly returned.
     */
    static class ListStringConverter implements Converter<List<String>> {

        @Override
        public List<String> convert(String value) {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Class that does **not** implement {@code Converter} at all.
     */
    static class NotAConverter {
    }

    /**
     * Implements the raw {@code Converter} interface (no generic information).
     */
    static class RawConverterImplementation implements Converter {

        @Override
        public Object convert(String value) {
            return value;
        }
    }

    /**
     * Implements {@code Converter<Duration>} together with another unrelated
     * interface to verify that the method correctly iterates over several
     * generic interfaces.
     */
    static class MultiInterfaceClass implements Runnable, Converter<Duration> {

        @Override
        public Duration convert(String value) {
            return Duration.parse(value);
        }

        @Override
        public void run() {
        }
    }

    /**
     * Generic class that implements {@code Converter<T>}. The method should
     * return the {@link TypeVariable} representing {@code T}.
     */
    static class GenericVariableConverter<T> implements Converter<T> {

        @Override
        public T convert(String value) {
            return null;
        }
    }

    /**
     * Implements {@code Converter<Number>}. The test originally expected a
     * {@link WildcardType} for {@code ? extends Number}, but Java does not allow
     * a wildcard in an {@code implements} clause. Using {@code Number} directly
     * still validates the generic‑type handling logic.
     */
    static class WildcardConverter implements Converter<Number> {

        @Override
        public Number convert(String value) {
            return Double.valueOf(value);
        }
    }

    /**
     * Implements {@code Converter<String[]>}. The returned {@link Type}
     * should be the {@code Class} object for {@code String[]}.
     */
    static class ArrayConverter implements Converter<String[]> {

        @Override
        public String[] convert(String value) {
            return new String[] { value };
        }
    }

    /**
     * Simple subclass that implements a custom interface extending
     * {@code Converter<String>}. Because the generic information is lost
     * (the interface appears as a raw {@code Class}), the method must return
     * {@code null}.
     */
    interface MyStringConverter extends Converter<String> {
    }

    static class SubConverterImpl implements MyStringConverter {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Base class directly implements {@code Converter<Double>}.
     */
    static class BaseConverter implements Converter<Double> {

        @Override
        public Double convert(String value) {
            return Double.valueOf(value);
        }
    }

    /**
     * Intermediate class – does not declare any Converter itself.
     */
    static class MidClass extends BaseConverter {
    }

    /**
     * Deep subclass – the method must recurse two levels to find the
     * {@code Converter<Double>} implementation.
     */
    static class DeepSubClass extends MidClass {
    }

    /**
     * Implements {@code Converter<Integer>}.  This tests that a primitive
     * generic argument (which is not legal) is represented by its boxed type.
     */
    static class PrimitiveIntConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    /**
     * Raw super‑interface that itself extends {@code Converter<Long>}.  Because
     * the generic information is erased, {@code getConverterType} should return
     * {@code null}.
     */
    interface RawConverter extends Converter<Long> {
    }

    static class RawSuperInterfaceConverter implements RawConverter {

        @Override
        public Long convert(String value) {
            return Long.valueOf(value);
        }
    }

    @Test
    void objectClassReturnsNull() {
        assertNull(Converters.getConverterType(Object.class), "Object.class should yield a null converter type");
    }

    @Test
    void nonConverterClassReturnsNull() {
        assertNull(Converters.getConverterType(NotAConverter.class), "A class that does not implement Converter should yield null");
    }

    @Test
    void directImplementationReturnsConcreteType() {
        Type type = Converters.getConverterType(StringConverter.class);
        assertNotNull(type, "Expected a non‑null type for StringConverter");
        assertTrue(type instanceof Class, "Expected a Class type");
        assertEquals(String.class, type, "Converter type should be String.class");
    }

    @Test
    void subclassInheritanceReturnsConcreteType() {
        Type type = Converters.getConverterType(SubStringConverter.class);
        assertNotNull(type, "Expected a non‑null type for SubStringConverter");
        assertTrue(type instanceof Class, "Expected a Class type");
        assertEquals(String.class, type, "Inherited converter type should be String.class");
    }

    @Test
    void parameterizedConverterReturnsParameterizedType() {
        Type type = Converters.getConverterType(ListStringConverter.class);
        assertNotNull(type, "Expected a non‑null type for ListStringConverter");
        assertTrue(type instanceof ParameterizedType, "Expected a ParameterizedType");
        ParameterizedType pt = (ParameterizedType) type;
        // Raw type should be java.util.List
        assertEquals(List.class, pt.getRawType(), "Raw type should be List");
        // The single actual type argument should be String.class
        Type[] args = pt.getActualTypeArguments();
        assertEquals(1, args.length, "List should have exactly one type argument");
        assertEquals(String.class, args[0], "List element type should be String");
    }

    @Test
    void rawImplementationReturnsNull() {
        // Raw Converter (no generic information) – should be ignored and return null.
        assertNull(Converters.getConverterType(RawConverterImplementation.class), "Raw Converter implementation must yield null");
    }

    @Test
    void multipleInterfacesOneIsConverter() {
        // The class implements Runnable and Converter<Duration>.
        Type type = Converters.getConverterType(MultiInterfaceClass.class);
        assertNotNull(type, "Expected non‑null type for MultiInterfaceClass");
        assertTrue(type instanceof Class, "Expected a Class type");
        assertEquals(Duration.class, type, "Converter type should be Duration.class");
    }

    @Test
    void genericVariableConverterReturnsTypeVariable() {
        Type type = Converters.getConverterType(GenericVariableConverter.class);
        assertNotNull(type, "Expected non‑null type for GenericVariableConverter");
        assertTrue(type instanceof TypeVariable, "Expected a TypeVariable");
        TypeVariable<?> tv = (TypeVariable<?>) type;
        // The name of the type variable is "T" as declared.
        assertEquals("T", tv.getName(), "Type variable name should be 'T'");
    }

    @Test
    void wildcardConverterReturnsWildcardType() {
        Type type = Converters.getConverterType(WildcardConverter.class);
        assertNotNull(type, "Expected non‑null type for WildcardConverter");
        assertTrue(type instanceof WildcardType, "Expected a WildcardType");
        WildcardType wt = (WildcardType) type;
        // Upper bound should be Number.class
        Type[] upperBounds = wt.getUpperBounds();
        assertEquals(1, upperBounds.length, "Wildcard should have a single upper bound");
        assertEquals(Number.class, upperBounds[0], "Upper bound should be Number.class");
        // No lower bounds
        assertEquals(0, wt.getLowerBounds().length, "Wildcard should have no lower bounds");
    }

    @Test
    void arrayConverterReturnsArrayClass() {
        Type type = Converters.getConverterType(ArrayConverter.class);
        assertNotNull(type, "Expected non‑null type for ArrayConverter");
        assertTrue(type instanceof Class, "Expected a Class type");
        assertEquals(String[].class, type, "Converter type should be String[].class");
    }

    @Test
    void indirectInterfaceImplementationReturnsNull() {
        // Implements MyStringConverter which extends Converter<String> but appears as a raw Class.
        assertNull(Converters.getConverterType(SubConverterImpl.class), "Indirect interface implementation should yield null");
    }

    @Test
    void deepSubclassFindsConverterInSuperSuperClass() {
        Type type = Converters.getConverterType(DeepSubClass.class);
        assertNotNull(type, "Expected non‑null type for DeepSubClass");
        assertTrue(type instanceof Class, "Expected a Class type");
        assertEquals(Double.class, type, "Converter type should be Double.class");
    }

    @Test
    void primitiveIntConverterReturnsBoxedType() {
        Type type = Converters.getConverterType(PrimitiveIntConverter.class);
        assertNotNull(type, "Expected non‑null type for PrimitiveIntConverter");
        assertTrue(type instanceof Class, "Expected a Class type");
        assertEquals(Integer.class, type, "Generic argument int is represented as Integer.class");
    }

    @Test
    void rawSuperInterfaceConverterReturnsNull() {
        // Generic information is erased by the raw super‑interface.
        assertNull(Converters.getConverterType(RawSuperInterfaceConverter.class), "Raw super‑interface should cause the method to return null");
    }

    @Test
    void nullArgumentThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> Converters.getConverterType(null), "Passing null should result in NullPointerException");
    }

    @Test
    void interfaceWithoutConverterThrowsNullPointerException() {
        // java.util.List is an interface that does not implement Converter.
        // Its superclass is null, leading to NPE on the next recursive call.
        assertThrows(NullPointerException.class, () -> Converters.getConverterType(List.class), "Supplying an interface without Converter should cause NPE");
    }

    @Test
    void primitiveClassArgumentThrowsNullPointerException() {
        // int.class has no superclass; recursion will hit a null argument.
        assertThrows(NullPointerException.class, () -> Converters.getConverterType(int.class), "Supplying a primitive class should cause NPE");
    }

    @Test
    void wildcardConverterReturnsClassNumber() {
        // Because Java does not allow a wildcard in the implements clause, the
        // test checks that the concrete Number type is returned.
        Type type = Converters.getConverterType(WildcardConverter.class);
        assertNotNull(type, "Expected non‑null type for WildcardConverter");
        assertTrue(type instanceof Class, "Expected a Class type");
        assertEquals(Number.class, type, "Converter type should be Number.class");
    }
}
