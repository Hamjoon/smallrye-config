package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Function;

/**
 * JUnit 4 test suite for {@link RelocateConfigSourceInterceptor}.
 */
public class RelocateConfigSourceInterceptorTest {

    /**
     * Simple concrete implementation of {@link ConfigSourceInterceptorContext}
     * that returns predefined {@link ConfigValue} objects for a given name.
     */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;

        SimpleContext(Map<String, ConfigValue> values) {
            this.values = values;
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            throw new UnsupportedOperationException("restart not used in tests");
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Helper to create a ConfigValue with a given name and source ordinal. */
    private static ConfigValue cv(String name, int ordinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue("value-of-" + name)
                .withConfigSourceOrdinal(ordinal)
                .build();
    }

    // -----------------------------------------------------------------------
    // Public methods extracted from RelocateConfigSourceInterceptor
    // -----------------------------------------------------------------------
    // 1. RelocateConfigSourceInterceptor(Function<String,String> mapping)
    // 2. RelocateConfigSourceInterceptor(Map<String,String> mappings)
    // 3. ConfigValue getValue(ConfigSourceInterceptorContext context, String name)

    // -----------------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testConstructorWithFunctionMapping_identityMapping() {
        Function<String, String> identity = Function.identity();
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(identity);

        // Using the interceptor with identity mapping should return the value obtained
        // from the context for the original name.
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("myKey", cv("myKey", 200));
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "myKey");
        assertSame("Result should be the same object as the value from the context", map.get("myKey"), result);
    }

    @Test
    public void testConstructorWithMapMapping() {
        Map<String, String> mappings = new HashMap<>();
        mappings.put("old", "new");
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mappings);

        // The mapping should translate "old" → "new"
        Map<String, ConfigValue> values = new HashMap<>();
        values.put("new", cv("new", 300));
        values.put("old", cv("old", 100));
        SimpleContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "old");
        // Since "new" (ordinal 300) is higher than "old" (ordinal 100), the higher‑ordinal value is returned.
        assertSame("Higher ordinal (relocated) value should be returned", values.get("new"), result);
    }

    @Test
    public void testIdentityMappingReturnsRelocateValueDirectly() {
        // Mapping returns the same name, so the interceptor must return the relocateValue without further checks.
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(Function.identity());

        ConfigValue relocate = cv("sameKey", 150);
        Map<String, ConfigValue> values = new HashMap<>();
        values.put("sameKey", relocate);
        // Even if we put another entry for the same key, it should never be consulted.
        values.put("sameKey_alt", cv("sameKey_alt", 10));
        SimpleContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "sameKey");
        assertSame("When name equals mapped name, relocate value must be returned directly", relocate, result);
    }

    // -----------------------------------------------------------------------
    // Edge / comparison tests
    // -----------------------------------------------------------------------

    @Test
    public void testRelocatedValueHasHigherOrdinal_returnsRelocatedValue() {
        // Mapping changes the name.
        Function<String, String> mapping = s -> "relocated-" + s;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocated = cv("relocated-foo", 500); // higher ordinal
        ConfigValue original = cv("foo", 100);           // lower ordinal

        Map<String, ConfigValue> values = new HashMap<>();
        values.put("relocated-foo", relocated);
        values.put("foo", original);
        SimpleContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "foo");
        assertSame("Higher ordinal (relocated) value should win", relocated, result);
    }

    @Test
    public void testOriginalValueHasHigherOrdinal_returnsOriginalWithMappedName() {
        // Mapping changes the name.
        Function<String, String> mapping = s -> "relocated-" + s;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocated = cv("relocated-bar", 100); // lower ordinal
        ConfigValue original = cv("bar", 400);           // higher ordinal

        Map<String, ConfigValue> values = new HashMap<>();
        values.put("relocated-bar", relocated);
        values.put("bar", original);
        SimpleContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "bar");
        assertNotSame("Original should win because of higher ordinal", relocated, result);
        assertEquals("Returned ConfigValue must have the mapped name", "relocated-bar", result.getName());
        assertEquals("Returned ConfigValue must retain original's other properties", original.getValue(), result.getValue());
        assertEquals("Ordinal should stay the same as the original source", original.getConfigSourceOrdinal(), result.getConfigSourceOrdinal());
    }

    @Test
    public void testRelocatedNull_originalNonNull_returnsOriginalWithMappedName() {
        Function<String, String> mapping = s -> "mapped-" + s;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue original = cv("key", 250);
        Map<String, ConfigValue> values = new HashMap<>();
        // No entry for the relocated name → proceed will return null
        values.put("key", original);
        SimpleContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "key");
        assertNotNull("Result must not be null when original value exists", result);
        assertEquals("Name must be the mapped name", "mapped-key", result.getName());
        assertEquals("Value must be unchanged", original.getValue(), result.getValue());
    }

    @Test
    public void testOriginalNull_relocatedNonNull_returnsRelocatedValue() {
        Function<String, String> mapping = s -> "new-" + s;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocated = cv("new-item", 300);
        Map<String, ConfigValue> values = new HashMap<>();
        values.put("new-item", relocated);
        // No entry for the original name
        SimpleContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "item");
        assertSame("When original is null, relocated value must be returned", relocated, result);
    }

    @Test
    public void testBothValuesNull_returnsNull() {
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(Function.identity());

        SimpleContext ctx = new SimpleContext(new HashMap<>()); // empty map → both proceeds return null

        ConfigValue result = interceptor.getValue(ctx, "nonexistent");
        assertNull("When both relocate and original values are null, result must be null", result);
    }

    @Test
    public void testMappingReturnsNull_handlesGracefully() {
        // Mapping function deliberately returns null.
        Function<String, String> mapping = s -> null;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue original = cv("someKey", 123);
        Map<String, ConfigValue> values = new HashMap<>();
        // No entry for null key
        values.put("someKey", original);
        SimpleContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "someKey");
        // relocateValue will be null, original non‑null → should be returned with name = null
        assertNotNull("Result must not be null when original value exists", result);
        assertNull("Name should be null because mapping returned null", result.getName());
        assertEquals("Value should be the original value", original.getValue(), result.getValue());
    }
}
