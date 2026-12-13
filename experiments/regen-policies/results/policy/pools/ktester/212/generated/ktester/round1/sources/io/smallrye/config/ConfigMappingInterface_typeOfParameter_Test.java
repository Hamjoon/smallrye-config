package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.AnnotatedParameterizedType;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.Field;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class ConfigMappingInterface_typeOfParameter_Test {

    /**
     * Helper class used only for reflection in the tests.
     */
    private static class Sample {

        // generic field
        List<String> stringList;

        // generic Map
        Map<String, Integer> stringIntegerMap;

        // wildcard generic
        List<? extends Number> wildcardNumberList;

        // raw type (no <>)
        List rawList;

        // non‑generic reference type
        String plainString;

        // primitive field
        int primitiveInt;
    }

    static Stream<Arguments> validParameterizedProvider() throws NoSuchFieldException {
        // List<String>
        Field listField = Sample.class.getDeclaredField("stringList");
        // Map<String,Integer>
        Field mapField = Sample.class.getDeclaredField("stringIntegerMap");
        return Stream.of(Arguments.of(listField.getAnnotatedType(), 0, String.class), Arguments.of(mapField.getAnnotatedType(), 1, Integer.class));
    }

    /**
     * When the supplied {@link AnnotatedType} is an {@link AnnotatedParameterizedType},
     * the method must return the annotated type argument at the given index.
     */
    @Test
    void shouldReturnAnnotatedArgumentWhenParameterized() throws Exception {
        // Arrange: a field with a generic type List<String>
        Field field = Sample.class.getDeclaredField("stringList");
        AnnotatedType annotatedType = field.getAnnotatedType();
        // Sanity check that we really have an AnnotatedParameterizedType
        assertTrue(annotatedType instanceof AnnotatedParameterizedType, "The field's AnnotatedType should be an AnnotatedParameterizedType");
        // Act
        AnnotatedType result = ConfigMappingInterface.typeOfParameter(annotatedType, 0);
        // Assert: the returned type should represent java.lang.String
        assertEquals(String.class, result.getType(), "The returned AnnotatedType should correspond to String.class");
    }

    /**
     * When the supplied {@link AnnotatedType} is *not* an {@link AnnotatedParameterizedType},
     * the method must return the original instance unchanged.
     */
    @Test
    void shouldReturnOriginalWhenNotParameterized() throws Exception {
        // Arrange: a field with a non‑generic type int
        Field field = Sample.class.getDeclaredField("primitiveInt");
        AnnotatedType annotatedType = field.getAnnotatedType();
        // Sanity check that this is NOT an AnnotatedParameterizedType
        assertFalse(annotatedType instanceof AnnotatedParameterizedType, "The field's AnnotatedType should not be an AnnotatedParameterizedType");
        // Act
        AnnotatedType result = ConfigMappingInterface.typeOfParameter(annotatedType, 0);
        // Assert: the same instance should be returned
        assertSame(annotatedType, result, "When the type is not parameterized the original AnnotatedType must be returned");
    }

    /**
     * Parameterized tests for valid indexes on {@link AnnotatedParameterizedType}s.
     * Covers List<String> (index 0) and Map<String,Integer> (index 1).
     */
    @ParameterizedTest(name = "{index} => type={0}, index={1}, expected={2}")
    @MethodSource("validParameterizedProvider")
    void shouldReturnCorrectArgumentForValidIndex(AnnotatedType type, int index, Class<?> expectedClass) {
        // Act
        AnnotatedType result = ConfigMappingInterface.typeOfParameter(type, index);
        // Assert
        assertEquals(expectedClass, result.getType(), () -> String.format("Expected argument type %s at index %d", expectedClass.getName(), index));
    }

    /**
     * Out‑of‑bounds index on a parameterized type must result in
     * {@link ArrayIndexOutOfBoundsException}.
     */
    @Test
    void shouldThrowWhenIndexOutOfBounds() throws Exception {
        // Map<String,Integer>
        Field mapField = Sample.class.getDeclaredField("stringIntegerMap");
        AnnotatedType type = mapField.getAnnotatedType();
        // index 2 is larger than the number of type arguments (2)
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> ConfigMappingInterface.typeOfParameter(type, 2), "Expected ArrayIndexOutOfBoundsException for index 2");
    }

    /**
     * Negative index also triggers {@link ArrayIndexOutOfBoundsException}
     * because the underlying array access uses the raw index.
     */
    @Test
    void shouldThrowWhenNegativeIndex() throws Exception {
        // Map<String,Integer>
        Field mapField = Sample.class.getDeclaredField("stringIntegerMap");
        AnnotatedType type = mapField.getAnnotatedType();
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> ConfigMappingInterface.typeOfParameter(type, -1), "Expected ArrayIndexOutOfBoundsException for negative index");
    }

    /**
     * When the supplied {@link AnnotatedType} is not parameterized (e.g. plain String),
     * the original instance must be returned irrespective of the index.
     */
    @Test
    void shouldReturnOriginalForNonParameterizedTypeEvenWithArbitraryIndex() throws Exception {
        // String
        Field plainString = Sample.class.getDeclaredField("plainString");
        AnnotatedType type = plainString.getAnnotatedType();
        AnnotatedType result = ConfigMappingInterface.typeOfParameter(type, 5);
        assertSame(type, result, "Original AnnotatedType should be returned for non‑parameterized types");
    }

    /**
     * Passing {@code null} as the {@link AnnotatedType} should simply return {@code null}
     * (the instanceof check evaluates to false).
     */
    @Test
    void shouldReturnNullWhenInputIsNull() {
        AnnotatedType result = ConfigMappingInterface.typeOfParameter(null, 0);
        assertNull(result, "Method should return null when the input AnnotatedType is null");
    }

    /**
     * Parameterized type containing a wildcard argument (e.g. List<? extends Number>)
     * should return the {@link AnnotatedType} that represents the wildcard.
     */
    @Test
    void shouldReturnWildcardArgument() throws Exception {
        // List<? extends Number>
        Field wildcardField = Sample.class.getDeclaredField("wildcardNumberList");
        AnnotatedType type = wildcardField.getAnnotatedType();
        // Verify we really have a parameterized type with a wildcard argument
        assertTrue(type instanceof AnnotatedParameterizedType, "The field's AnnotatedType should be an AnnotatedParameterizedType");
        AnnotatedType result = ConfigMappingInterface.typeOfParameter(type, 0);
        assertTrue(result.getType() instanceof java.lang.reflect.WildcardType, "The returned type should be a WildcardType");
    }

    /**
     * Raw type (e.g. {@code List} without generic information) is represented as an
     * {@link AnnotatedParameterizedType} with an empty array of actual type arguments.
     * Accessing any index must therefore throw {@link ArrayIndexOutOfBoundsException}.
     */
    @Test
    void shouldThrowWhenRawParameterizedTypeHasNoArguments() throws Exception {
        // raw List
        Field rawListField = Sample.class.getDeclaredField("rawList");
        AnnotatedType type = rawListField.getAnnotatedType();
        // In practice the raw type may or may not be an AnnotatedParameterizedType.
        // The test asserts the behaviour described in the specification.
        if (type instanceof AnnotatedParameterizedType) {
            assertThrows(ArrayIndexOutOfBoundsException.class, () -> ConfigMappingInterface.typeOfParameter(type, 0), "Expected ArrayIndexOutOfBoundsException for raw parameterized type with empty arguments");
        } else {
            // If the runtime treats it as a non‑parameterized type, the method returns the original.
            AnnotatedType result = ConfigMappingInterface.typeOfParameter(type, 0);
            assertSame(type, result, "Raw type not represented as AnnotatedParameterizedType; original should be returned");
        }
    }
}
