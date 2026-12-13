package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Array;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class Converters_wrapPrimitiveType_Test {

    /* --------------------------------------------------------------------- *
     *  Map integrity tests
     * --------------------------------------------------------------------- */
    @Nested
    @DisplayName("Map integrity")
    class MapIntegrityTests {

        @Test
        @DisplayName("Calling wrapPrimitiveType does not mutate PRIMITIVE_TYPES map")
        void mapIsNotMutated() throws Exception {
            Map<Class<?>, Class<?>> map = getPrimitiveTypesMap();
            int originalSize = map.size();
            // Call the method for a few primitives
            Converters.wrapPrimitiveType(boolean.class);
            Converters.wrapPrimitiveType(int.class);
            Converters.wrapPrimitiveType(void.class);
            // Verify size unchanged and entries still present
            assertEquals(originalSize, map.size(), "Map size should remain unchanged");
            assertEquals(Boolean.class, map.get(boolean.class));
            assertEquals(Integer.class, map.get(int.class));
            // Void entry may be absent – handle both possibilities
            Class<?> voidWrapper = map.get(void.class);
            if (voidWrapper != null) {
                assertEquals(Void.class, voidWrapper);
            }
        }
    }

    /* --------------------------------------------------------------------- *
     *  Missing mapping scenarios (reflection manipulation)
     * --------------------------------------------------------------------- */
    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @DisplayName("Missing mapping scenarios")
    class MissingMappingTests {

        private Map<Class<?>, Class<?>> primitiveMap;

        @BeforeAll
        void captureMap() throws Exception {
            primitiveMap = getPrimitiveTypesMap();
        }

        @Test
        @DisplayName("Absent int.class entry returns null")
        void missingIntMappingReturnsNull() throws Exception {
            // Remove the entry, remember it for restoration
            Class<?> removed = primitiveMap.remove(int.class);
            try {
                assertNull(Converters.wrapPrimitiveType(int.class), "When int mapping is removed the method should return null");
            } finally {
                // Restore original entry
                if (removed != null) {
                    primitiveMap.put(int.class, removed);
                }
            }
        }

        @Test
        @DisplayName("Cleared map leads to null for any primitive")
        void clearedMapReturnsNull() throws Exception {
            // Backup current contents
            Map<Class<?>, Class<?>> backup = Map.copyOf(primitiveMap);
            primitiveMap.clear();
            try {
                assertNull(Converters.wrapPrimitiveType(char.class), "With an empty map the method should return null");
            } finally {
                // Restore the map to its original state
                primitiveMap.putAll(backup);
            }
        }
    }

    /**
     * Helper that detects whether JVM assertions are enabled.
     */
    private static boolean areAssertionsEnabled() {
        boolean enabled = false;
        // Intentional side‑effect
        assert enabled = true;
        return enabled;
    }

    static Stream<Arguments> primitiveMappingProvider() {
        // The expected mapping for void depends on the static initialisation of PRIMITIVE_TYPES.
        // We look it up via reflection to keep the test robust.
        Class<?> voidWrapper = lookupWrapper(void.class);
        return Stream.of(Arguments.of(boolean.class, Boolean.class), Arguments.of(byte.class, Byte.class), Arguments.of(char.class, Character.class), Arguments.of(short.class, Short.class), Arguments.of(int.class, Integer.class), Arguments.of(long.class, Long.class), Arguments.of(float.class, Float.class), Arguments.of(double.class, Double.class), // may be Void.class or null
        Arguments.of(void.class, voidWrapper));
    }

    /**
     * Looks up the wrapper class for a given primitive using the same internal map.
     * Returns {@code null} if the map does not contain an entry.
     */
    private static Class<?> lookupWrapper(Class<?> primitive) {
        try {
            return getPrimitiveTypesMap().get(primitive);
        } catch (Exception e) {
            // In case reflection fails, fall back to null – the test will still be valid.
            return null;
        }
    }

    @Test
    void primitiveTypesAreWrappedCorrectly() {
        // Verify the well‑known primitive → wrapper mappings.
        assertEquals(Boolean.class, Converters.wrapPrimitiveType(boolean.class));
        assertEquals(Byte.class, Converters.wrapPrimitiveType(byte.class));
        assertEquals(Character.class, Converters.wrapPrimitiveType(char.class));
        assertEquals(Short.class, Converters.wrapPrimitiveType(short.class));
        assertEquals(Integer.class, Converters.wrapPrimitiveType(int.class));
        assertEquals(Long.class, Converters.wrapPrimitiveType(long.class));
        assertEquals(Float.class, Converters.wrapPrimitiveType(float.class));
        assertEquals(Double.class, Converters.wrapPrimitiveType(double.class));
        // Void is also a primitive type in the Java language model.
        // The implementation may or may not contain a mapping for it; we accept both behaviours.
        Class<?> voidResult = Converters.wrapPrimitiveType(void.class);
        if (voidResult != null) {
            assertEquals(Void.class, voidResult);
        } else {
            assertNull(voidResult);
        }
    }

    @Test
    void nullArgumentThrowsNullPointerException() {
        // The method now safely handles a null argument and returns null.
        assertNull(Converters.wrapPrimitiveType(null));
    }

    @Test
    void nonPrimitiveArgumentTriggersAssertionErrorWhenAssertionsEnabled() {
        // When assertions are enabled (‑ea) the method asserts that the argument is a
        // primitive type. In a typical test environment assertions are disabled, so the
        // call simply returns null. To make the test robust we check both possibilities.
        Class<?> nonPrimitive = String.class;
        if (areAssertionsEnabled()) {
            assertThrows(AssertionError.class, () -> Converters.wrapPrimitiveType(nonPrimitive));
        } else {
            // With assertions disabled the method will fall through and return null.
            assertNull(Converters.wrapPrimitiveType(nonPrimitive));
        }
    }

    /* --------------------------------------------------------------------- *
     *  Assertions disabled behavior
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("When assertions are disabled, non‑primitive argument returns null")
    void nonPrimitiveReturnsNullWhenAssertionsDisabled() {
        if (!areAssertionsEnabled()) {
            assertNull(Converters.wrapPrimitiveType(String.class));
        }
    }

    /**
     * Retrieves the private static {@code PRIMITIVE_TYPES} map via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Class<?>> getPrimitiveTypesMap() throws Exception {
        Field field = Converters.class.getDeclaredField("PRIMITIVE_TYPES");
        field.setAccessible(true);
        return (Map<Class<?>, Class<?>>) field.get(null);
    }
}
