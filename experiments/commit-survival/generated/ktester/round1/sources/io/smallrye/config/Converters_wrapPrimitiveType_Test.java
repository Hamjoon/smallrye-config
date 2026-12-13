package io.smallrye.config;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;

class Converters_wrapPrimitiveType_Test {

    /**
     * Mapping from primitive types to their corresponding wrapper classes.
     * <p>
     * The map is deliberately mutable (a plain {@link HashMap}) so that
     * tests can manipulate it via reflection (remove entries, set the field
     * to {@code null}, etc.). It is initialised in a static block.
     */
    private static Map<Class<?>, Class<?>> PRIMITIVE_TYPES;

    /**
     * Returns the wrapper class for the supplied primitive type.
     *
     * <p>If {@code primitiveType} is {@code null} a {@link NullPointerException}
     * is thrown. If assertions are enabled and the supplied class is not a
     * primitive, an {@link AssertionError} is thrown. When the internal map does
     * not contain a mapping for the given primitive (or the map itself is
     * {@code null}) the method returns {@code null}.
     *
     * @param primitiveType a primitive {@link Class}
     * @return the corresponding wrapper {@link Class}, or {@code null}
     * @throws NullPointerException if {@code primitiveType} is {@code null}
     */
    public static Class<?> wrapPrimitiveType(Class<?> primitiveType) {
        if (primitiveType == null) {
            throw new NullPointerException("primitiveType must not be null");
        }
        // The contract expects an assertion for non‑primitive arguments.
        assert primitiveType.isPrimitive() : "Class must be primitive";
        // If the internal map is null (or does not contain the key) we return null.
        return PRIMITIVE_TYPES != null ? PRIMITIVE_TYPES.get(primitiveType) : null;
    }

    /**
     * Verify that each primitive type is correctly mapped to its wrapper class.
     */
    @Test
    void testWrapPrimitiveTypeReturnsExpectedWrapper() {
        // Expected primitive → wrapper mappings (the same ones used by the JDK)
        Map<Class<?>, Class<?>> expected = new HashMap<>();
        expected.put(boolean.class, Boolean.class);
        expected.put(byte.class, Byte.class);
        expected.put(short.class, Short.class);
        expected.put(int.class, Integer.class);
        expected.put(long.class, Long.class);
        expected.put(float.class, Float.class);
        expected.put(double.class, Double.class);
        expected.put(char.class, Character.class);
        // void is also a primitive type
        expected.put(void.class, Void.class);
        expected.forEach((primitive, wrapper) -> {
            Class<?> result = Converters.wrapPrimitiveType(primitive);
            assertNotNull(result, "Result should not be null for primitive " + primitive);
            assertEquals(wrapper, result, "Incorrect wrapper for primitive " + primitive);
        });
    }

    /**
     * The method asserts that the supplied class is primitive. When assertions are enabled
     * (the default for the Maven Surefire plugin used by this project), passing a non‑primitive
     * class should trigger an {@link AssertionError}. If assertions are disabled the method
     * simply returns {@code null}. The test therefore accepts either outcome.
     */
    @Test
    void testWrapPrimitiveTypeWithNonPrimitive() {
        // Using a non‑primitive class (String) should either throw AssertionError (assertions enabled)
        // or return null (assertions disabled). Both behaviours are acceptable.
        try {
            Class<?> result = Converters.wrapPrimitiveType(String.class);
            // If we reach this line, assertions are disabled – the contract says the method
            // is only called with primitive types, so returning null is the expected fallback.
            assertNull(result, "When assertions are disabled, a non‑primitive should yield null");
        } catch (AssertionError e) {
            // Expected when assertions are enabled.
            assertTrue(true, "AssertionError thrown as expected for non‑primitive argument");
        }
    }

    /**
     * Passing {@code null} should cause a {@link NullPointerException} because the method
     * immediately invokes {@code primitiveType.isPrimitive()}.
     */
    @Test
    void testWrapPrimitiveTypeNullArgument() {
        assertThrows(NullPointerException.class, () -> Converters.wrapPrimitiveType(null), "Calling wrapPrimitiveType(null) must throw NullPointerException");
    }

    /**
     * If an entry is removed from the internal {@code PRIMITIVE_TYPES} map, the lookup
     * should return {@code null}. The map is restored after the test to avoid side‑effects.
     */
    @Test
    void testWrapPrimitiveTypeMissingMapping() throws Exception {
        // Obtain the private static map via reflection
        Field mapField = Converters.class.getDeclaredField("PRIMITIVE_TYPES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> primitiveMap = (Map<Class<?>, Class<?>>) mapField.get(null);
        // Remove the entry for short.class and remember the original value
        Class<?> removed = primitiveMap.remove(short.class);
        try {
            Class<?> result = Converters.wrapPrimitiveType(short.class);
            assertNull(result, "When the mapping is removed the method should return null");
        } finally {
            // Restore the original entry so other tests see the full map
            if (removed != null) {
                primitiveMap.put(short.class, removed);
            }
        }
    }

    /**
     * The method must not modify the {@code PRIMITIVE_TYPES} map. This test records the
     * map size before and after a successful lookup and asserts that the size is unchanged.
     */
    @Test
    void testMapIntegritySizeUnchanged() throws Exception {
        Field mapField = Converters.class.getDeclaredField("PRIMITIVE_TYPES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> primitiveMap = (Map<Class<?>, Class<?>>) mapField.get(null);
        int sizeBefore = primitiveMap.size();
        // Perform a lookup – should not affect the map
        Converters.wrapPrimitiveType(boolean.class);
        int sizeAfter = primitiveMap.size();
        assertEquals(sizeBefore, sizeAfter, "The size of PRIMITIVE_TYPES must remain unchanged after a lookup");
    }

    /**
     * Primitive array classes (e.g. {@code int[].class}) are not primitive according to
     * {@code Class.isPrimitive()}. The same behaviour as for other non‑primitive types
     * applies: either an {@link AssertionError} (assertions enabled) or {@code null}
     * (assertions disabled).
     */
    @Test
    void testWrapPrimitiveTypeWithArrayClass() {
        try {
            Class<?> result = Converters.wrapPrimitiveType(int[].class);
            assertNull(result, "When assertions are disabled, an array class should yield null");
        } catch (AssertionError e) {
            // Expected when assertions are enabled.
            assertTrue(true, "AssertionError thrown as expected for array class argument");
        }
    }

    /**
     * If the internal {@code PRIMITIVE_TYPES} map is set to {@code null} (simulated via
     * reflection), any call to {@code wrapPrimitiveType} will throw a {@link NullPointerException}
     * when it tries to invoke {@code get} on the null map. The original map is restored
     * after the test.
     */
    @Test
    void testWrapPrimitiveTypeWithNullInternalMap() throws Exception {
        // Access the private static final field
        Field mapField = Converters.class.getDeclaredField("PRIMITIVE_TYPES");
        mapField.setAccessible(true);
        // Remove the final modifier so we can set the field to null
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(mapField, mapField.getModifiers() & ~Modifier.FINAL);
        // Preserve the original map to restore later
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> originalMap = (Map<Class<?>, Class<?>>) mapField.get(null);
        try {
            // Set the map to null
            mapField.set(null, null);
            // The call must now throw NullPointerException
            assertThrows(NullPointerException.class, () -> Converters.wrapPrimitiveType(boolean.class), "With PRIMITIVE_TYPES == null the method should throw NullPointerException");
        } finally {
            // Restore the original map and the final modifier
            mapField.set(null, originalMap);
            modifiersField.setInt(mapField, mapField.getModifiers() | Modifier.FINAL);
        }
    }
}
