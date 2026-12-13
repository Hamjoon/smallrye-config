package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.junit.Test;
import java.util.*;
import java.util.function.Function;

/**
 * Unit tests for {@link FallbackConfigSourceInterceptor}.
 *
 * The tests cover all logical branches of the {@code getValue} method:
 *
 * <ul>
 *   <li>Identity mapping (name maps to itself)</li>
 *   <li>Both primary and fallback values present – primary wins</li>
 *   <li>Both primary and fallback values present – fallback wins</li>
 *   <li>Only primary value present</li>
 *   <li>Only fallback value present</li>
 *   <li>Neither value present</li>
 * </ul>
 *
 * A tiny in‑memory implementation of {@link ConfigSourceInterceptorContext}
 * is used instead of mocks; it simply stores a map of name → {@link ConfigValue}
 * and returns the corresponding value when {@code proceed} is called.
 */
public class FallbackConfigSourceInterceptorTest {

    /** Simple {@link ConfigSourceInterceptorContext} implementation for tests. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;

        SimpleContext(Map<String, ConfigValue> values) {
            this.values = new HashMap<>(values);
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not needed for these tests
            throw new UnsupportedOperationException("restart not used in tests");
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }
    }

    /** Helper to build a {@link ConfigValue} with a given name and source ordinal. */
    private static ConfigValue cv(String name, String value, int sourceOrdinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(sourceOrdinal)
                .build();
    }

    @Test
    public void identityMappingReturnsPrimaryValueEvenIfFallbackIsHigher() {
        // Mapping that returns the same name (identity)
        Function<String, String> identity = Function.identity();
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(identity);

        ConfigValue primary = cv("my.prop", "primary", 100);
        ConfigValue fallback = cv("my.prop", "fallback", 200); // higher ordinal

        Map<String, ConfigValue> data = new HashMap<>();
        data.put("my.prop", primary);
        // The fallback would be looked up with the same key, but because of identity mapping,
        // the interceptor must return the primary value without consulting fallback.
        SimpleContext ctx = new SimpleContext(data);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame("When mapping is identity, result must be the primary ConfigValue", primary, result);
    }

    @Test
    public void primaryHigherOrdinalWins() {
        // Mapping that changes the key
        Function<String, String> map = name -> name + ".fallback";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue primary = cv("key", "primary", 300);   // higher ordinal
        ConfigValue fallback = cv("key.fallback", "fallback", 100);

        Map<String, ConfigValue> data = new HashMap<>();
        data.put("key", primary);
        data.put("key.fallback", fallback);
        SimpleContext ctx = new SimpleContext(data);

        ConfigValue result = interceptor.getValue(ctx, "key");
        assertSame("Higher‑ordinal primary value should be returned unchanged", primary, result);
    }

    @Test
    public void fallbackHigherOrdinalWinsAndNameIsReplaced() {
        // Mapping that changes the key
        Function<String, String> map = name -> name + ".fallback";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue primary = cv("key", "primary", 100);
        ConfigValue fallback = cv("key.fallback", "fallback", 400); // higher ordinal

        Map<String, ConfigValue> data = new HashMap<>();
        data.put("key", primary);
        data.put("key.fallback", fallback);
        SimpleContext ctx = new SimpleContext(data);

        ConfigValue result = interceptor.getValue(ctx, "key");
        assertNotNull(result);
        // The returned value must be the fallback value but with the original name ("key")
        assertEquals("Returned ConfigValue must have the original name", "key", result.getName());
        assertEquals("Returned ConfigValue must carry the fallback's value", "fallback", result.getValue());
        // Ordinal should stay the fallback's ordinal (the comparator only decides which one to pick)
        assertEquals("Ordinal must be that of the fallback source", 400, result.getConfigSourceOrdinal());
    }

    @Test
    public void onlyPrimaryPresentReturnsPrimary() {
        Function<String, String> map = name -> "unused";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue primary = cv("only.primary", "present", 123);

        Map<String, ConfigValue> data = new HashMap<>();
        data.put("only.primary", primary);
        // No entry for the mapped name
        SimpleContext ctx = new SimpleContext(data);

        ConfigValue result = interceptor.getValue(ctx, "only.primary");
        assertSame(primary, result);
    }

    @Test
    public void onlyFallbackPresentReturnsFallbackWithOriginalName() {
        Function<String, String> map = name -> name + ".fallback";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue fallback = cv("orig.fallback", "fallbackOnly", 777);

        Map<String, ConfigValue> data = new HashMap<>();
        data.put("orig.fallback", fallback);
        SimpleContext ctx = new SimpleContext(data);

        ConfigValue result = interceptor.getValue(ctx, "orig");
        assertNotNull(result);
        assertEquals("Result must be the fallback value with the original name", "orig", result.getName());
        assertEquals("Result must contain the fallback's value", "fallbackOnly", result.getValue());
        assertEquals("Result must retain fallback's source ordinal", 777, result.getConfigSourceOrdinal());
    }

    @Test
    public void bothAbsentReturnsNull() {
        Function<String, String> map = name -> name + ".fallback";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "nonexistent");
        assertNull("When neither primary nor fallback exist, result must be null", result);
    }

    @Test
    public void constructorWithMapProvidesSameBehaviorAsFunction() {
        // Verify that the Map‑based constructor creates an equivalent mapping function.
        Map<String, String> map = new HashMap<>();
        map.put("a", "b");
        map.put("b", "c"); // chain, but interceptor only applies one level

        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue primary = cv("a", "valA", 10);
        ConfigValue fallback = cv("b", "valB", 20);

        Map<String, ConfigValue> data = new HashMap<>();
        data.put("a", primary);
        data.put("b", fallback);
        SimpleContext ctx = new SimpleContext(data);

        ConfigValue result = interceptor.getValue(ctx, "a");
        // fallback ("b") has higher ordinal, so it should win and be renamed to "a"
        assertEquals("a", result.getName());
        assertEquals("valB", result.getValue());
        assertEquals(20, result.getConfigSourceOrdinal());
    }
}
