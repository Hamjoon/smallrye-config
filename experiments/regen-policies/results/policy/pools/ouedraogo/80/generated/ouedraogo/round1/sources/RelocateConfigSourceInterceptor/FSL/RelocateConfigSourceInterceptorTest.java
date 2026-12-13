package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Function;

import org.junit.Test;

/**
 * Unit tests for {@link RelocateConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 *
 * The tests cover:
 * <ul>
 *   <li>Identity mapping (name == map)</li>
 *   <li>Relocation where both original and relocated values are present and the comparator decides which one wins</li>
 *   <li>Relocation where only one of the values is present</li>
 *   <li>Both values missing</li>
 *   <li>Both constructor overloads (Function and Map)</li>
 * </ul>
 */
public class RelocateConfigSourceInterceptorTest {

    /**
     * Simple {@link ConfigSourceInterceptorContext} implementation used only for the
     * {@code proceed(String)} method required by the interceptor.
     */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;

        SimpleContext(Map<String, ConfigValue> values) {
            this.values = values != null ? values : new HashMap<>();
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used in these tests
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            // Not used in these tests
            return values.keySet().iterator();
        }
    }

    /**
     * Helper to create a {@link ConfigValue} with the supplied name and source ordinal.
     */
    private static ConfigValue cv(String name, int ordinal) {
        // The concrete builder API is not shown in the source, but the public API
        // declares a static {@code builder()} method and fluent {@code with*} methods.
        // We use the most common pattern.
        return ConfigValue.builder()
                .withName(name)
                .withValue("value-of-" + name)
                .withConfigSourceOrdinal(ordinal)
                .build();
    }

    @Test
    public void testIdentityMappingReturnsRelocatedValue() {
        // mapping that returns the same name (identity)
        Function<String, String> identity = Function.identity();
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(identity);

        ConfigValue expected = cv("my.key", 100);
        Map<String, ConfigValue> store = new HashMap<>();
        store.put("my.key", expected);
        ConfigSourceInterceptorContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "my.key");

        assertSame("When mapping is identity the returned value must be the relocated one",
                expected, result);
    }

    @Test
    public void testIdentityMappingWhenRelocatedValueIsNull() {
        Function<String, String> identity = Function.identity();
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(identity);

        // No value for the key – relocateValue will be null
        ConfigSourceInterceptorContext ctx = new SimpleContext(new HashMap<>());

        ConfigValue result = interceptor.getValue(ctx, "missing.key");

        assertNull("Result must be null when both relocated and original values are null", result);
    }

    @Test
    public void testRelocationHigherOrdinalWinsRelocated() {
        // mapping changes "orig" -> "new"
        Function<String, String> mapping = name -> "new";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocated = cv("new", 200);   // higher ordinal
        ConfigValue original = cv("orig", 100);   // lower ordinal

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("new", relocated);
        store.put("orig", original);
        ConfigSourceInterceptorContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "orig");

        // Because relocated has higher ordinal, it must be returned unchanged
        assertSame(relocated, result);
    }

    @Test
    public void testRelocationHigherOrdinalWinsOriginalButNameIsRelocated() {
        // mapping changes "orig" -> "new"
        Function<String, String> mapping = name -> "new";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocated = cv("new", 100);   // lower ordinal
        ConfigValue original = cv("orig", 200);   // higher ordinal

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("new", relocated);
        store.put("orig", original);
        ConfigSourceInterceptorContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "orig");

        // The original value wins, but its name must be changed to the mapped name ("new")
        assertNotSame(original, result);
        assertEquals("new", result.getName());
        // The rest of the data should be identical to the original value (except the name)
        assertEquals(original.getValue(), result.getValue());
        assertEquals(original.getConfigSourceOrdinal(), result.getConfigSourceOrdinal());
    }

    @Test
    public void testOnlyRelocatedValuePresent() {
        Function<String, String> mapping = name -> "mapped";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocated = cv("mapped", 150);
        // No value for the original name
        Map<String, ConfigValue> store = new HashMap<>();
        store.put("mapped", relocated);
        ConfigSourceInterceptorContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "original");

        // Should return the relocated value unchanged
        assertSame(relocated, result);
    }

    @Test
    public void testOnlyOriginalValuePresent() {
        Function<String, String> mapping = name -> "mapped";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue original = cv("original", 150);
        // No value for the mapped name
        Map<String, ConfigValue> store = new HashMap<>();
        store.put("original", original);
        ConfigSourceInterceptorContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "original");

        // Should return the original value but with the name replaced by the mapped name
        assertNotSame(original, result);
        assertEquals("mapped", result.getName());
        assertEquals(original.getValue(), result.getValue());
        assertEquals(original.getConfigSourceOrdinal(), result.getConfigSourceOrdinal());
    }

    @Test
    public void testBothValuesAbsentReturnsNull() {
        Function<String, String> mapping = name -> "any";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigSourceInterceptorContext ctx = new SimpleContext(new HashMap<>());

        ConfigValue result = interceptor.getValue(ctx, "nothing");

        assertNull(result);
    }

    @Test
    public void testMapBasedConstructorWorksIdentically() {
        // Use the Map‑based constructor instead of a Function
        Map<String, String> map = new HashMap<>();
        map.put("src", "dst");
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(map);

        ConfigValue relocated = cv("dst", 300);
        ConfigValue original = cv("src", 100);

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("dst", relocated);
        store.put("src", original);
        ConfigSourceInterceptorContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "src");

        // Relocated has higher ordinal, should be returned unchanged
        assertSame(relocated, result);
    }

    @Test
    public void testComparatorUsesSourceOrdinalWhenEqualNames() {
        // Mapping that changes the name
        Function<String, String> mapping = name -> "mapped";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        // Same ordinal – comparator should then use source position; we give different positions
        ConfigValue relocated = ConfigValue.builder()
                .withName("mapped")
                .withValue("v1")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue original = ConfigValue.builder()
                .withName("orig")
                .withValue("v2")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(2)
                .build();

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("mapped", relocated);
        store.put("orig", original);
        ConfigSourceInterceptorContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "orig");

        // Since positions are 1 vs 2, the one with the *higher* position (original) should win.
        // The method then returns original.withName("mapped")
        assertNotSame(original, result);
        assertEquals("mapped", result.getName());
        assertEquals(original.getValue(), result.getValue());
        assertEquals(original.getConfigSourceOrdinal(), result.getConfigSourceOrdinal());
        assertEquals(2, result.getConfigSourcePosition());
    }
}
