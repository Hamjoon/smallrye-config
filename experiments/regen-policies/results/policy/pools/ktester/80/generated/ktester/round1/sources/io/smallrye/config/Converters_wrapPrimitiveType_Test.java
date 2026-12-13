package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;
import org.junit.jupiter.api.*;

@ExtendWith(MockitoExtension.class)
class Converters_wrapPrimitiveType_Test {

    /**
     * Detects whether JVM assertions are enabled.
     * The idiom {@code assert flag = true;} will assign {@code true} only when
     * assertions are active.
     */
//     private static final boolean ASSERTIONS_ENABLED;

    /**
     * Provides primitive types together with the expected wrapper class.
     */
    private static Stream<Arguments> primitiveToWrapperProvider() {
        return Stream.of(Arguments.of(boolean.class, Boolean.class), Arguments.of(byte.class, Byte.class), Arguments.of(short.class, Short.class), Arguments.of(int.class, Integer.class), Arguments.of(long.class, Long.class), Arguments.of(float.class, Float.class), Arguments.of(double.class, Double.class), Arguments.of(char.class, Character.class), // {@code void} is a primitive; the map may contain a mapping to {@code Void.class}
        Arguments.of(void.class, Void.class));
    }

    private static Stream<Arguments> nonPrimitiveProvider() {
        return Stream.of(Arguments.of(String.class), Arguments.of(Object.class), // void is not considered a primitive for this map
        Arguments.of(void.class));
    }

    /**
     * Primitive array classes – not primitive, should trigger the assert.
     */
    private static Stream<Arguments> primitiveArrayProvider() {
        return Stream.of(Arguments.of(int[].class), Arguments.of(double[].class));
    }

    @ParameterizedTest
    @MethodSource("primitiveToWrapperProvider")
    void wrapPrimitiveType_returnsCorrespondingWrapper(Class<?> primitive, Class<?> expectedWrapper) {
        // Act
        Class<?> actualWrapper = Converters.wrapPrimitiveType(primitive);
        // Assert
        assertEquals(expectedWrapper, actualWrapper, () -> "Primitive " + primitive.getName() + " should be wrapped to " + expectedWrapper.getName());
    }

    /**
     * Verify that a non‑primitive class does not cause a mapping and returns {@code null}.
     * The method contains an {@code assert primitiveType.isPrimitive()} which is only
     * evaluated when assertions are enabled. In a typical test run (assertions disabled)
     * the method will simply return {@code null} for non‑primitive arguments.
     */
    @ParameterizedTest
    @MethodSource("nonPrimitiveProvider")
    void wrapPrimitiveType_nonPrimitive_returnsNull(Class<?> nonPrimitive) {
        // Act
        Class<?> result = Converters.wrapPrimitiveType(nonPrimitive);
        // Assert
        assertNull(result, () -> "Non‑primitive type " + nonPrimitive.getName() + " should return null");
    }

    /**
     * Returns the private static {@code PRIMITIVE_TYPES} map via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Class<?>> getPrimitiveTypesMap() throws Exception {
        Field field = Converters.class.getDeclaredField("PRIMITIVE_TYPES");
        field.setAccessible(true);
        return (Map<Class<?>, Class<?>>) field.get(null);
    }

    @ParameterizedTest
    @MethodSource("nonPrimitiveProvider")
    void wrapPrimitiveType_nonPrimitive_behavior(Class<?> nonPrimitive) {
        if (ASSERTIONS_ENABLED) {
            // With assertions on the method should fail the internal assert.
            AssertionError error = assertThrows(AssertionError.class, () -> Converters.wrapPrimitiveType(nonPrimitive), () -> "Expected AssertionError for non‑primitive " + nonPrimitive.getName());
            // Optional: verify that the message mentions the class name (implementation‑specific)
            assertTrue(error.getMessage().contains(nonPrimitive.getName()), "AssertionError message should contain the offending class name");
        } else {
            // When assertions are disabled the method simply returns null.
            assertNull(Converters.wrapPrimitiveType(nonPrimitive), () -> "With assertions disabled, non‑primitive " + nonPrimitive.getName() + " should return null");
        }
    }

    @Test
    void wrapPrimitiveType_nullInput_throwsNullPointerException() {
        // The call to {@code primitiveType.isPrimitive()} dereferences the argument.
        assertThrows(NullPointerException.class, () -> Converters.wrapPrimitiveType(null), "Calling wrapPrimitiveType(null) should throw NullPointerException");
    }

    @ParameterizedTest
    @MethodSource("primitiveArrayProvider")
    void wrapPrimitiveType_primitiveArrayInput(Class<?> arrayClass) {
        if (ASSERTIONS_ENABLED) {
            assertThrows(AssertionError.class, () -> Converters.wrapPrimitiveType(arrayClass), () -> "Array class " + arrayClass.getName() + " is not primitive and should trigger AssertionError");
        } else {
            // Assertions disabled → map lookup returns null.
            assertNull(Converters.wrapPrimitiveType(arrayClass), () -> "With assertions disabled, array class should return null");
        }
    }

    @Test
    void wrapPrimitiveType_missingIntEntry_returnsNull() throws Exception {
        // Remove the mapping for {@code int.class} and verify the method returns {@code null}.
        Map<Class<?>, Class<?>> map = getPrimitiveTypesMap();
        Class<?> removed = map.remove(int.class);
        try {
            assertNull(Converters.wrapPrimitiveType(int.class), "After removing int mapping, wrapPrimitiveType should return null");
        } finally {
            // Restore the original entry to keep other tests unaffected.
            if (removed != null) {
                map.put(int.class, removed);
            }
        }
    }

    @Test
    void wrapPrimitiveType_missingBooleanEntry_returnsNull() throws Exception {
        // Remove the mapping for {@code boolean.class} and verify the method returns {@code null}.
        Map<Class<?>, Class<?>> map = getPrimitiveTypesMap();
        Class<?> removed = map.remove(boolean.class);
        try {
            assertNull(Converters.wrapPrimitiveType(boolean.class), "After removing boolean mapping, wrapPrimitiveType should return null");
        } finally {
            if (removed != null) {
                map.put(boolean.class, removed);
            }
        }
    }

    @Test
    void wrapPrimitiveType_distinctWrapperInstances() {
        Class<?> byteWrapper = Converters.wrapPrimitiveType(byte.class);
        Class<?> shortWrapper = Converters.wrapPrimitiveType(short.class);
        assertAll(() -> assertEquals(Byte.class, byteWrapper, "byte.class should map to java.lang.Byte"), () -> assertEquals(Short.class, shortWrapper, "short.class should map to java.lang.Short"), () -> assertNotSame(byteWrapper, shortWrapper, "Wrapper classes for different primitives must be distinct instances"));
    }
}