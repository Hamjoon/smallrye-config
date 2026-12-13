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
 * Tests for {@link FallbackConfigSourceInterceptor}.
 *
 * The tests use a tiny in‑memory {@link ConfigSourceInterceptorContext}
 * implementation that simply returns a {@link ConfigValue} from a map.
 */
public class FallbackConfigSourceInterceptorTest {

    /** Simple {@link ConfigSourceInterceptorContext} used only for the tests. */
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
            // Not needed for these tests – behave like {@code proceed}
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Helper to create a {@link ConfigValue} with the supplied properties. */
    private static ConfigValue config(String name, String value, int sourceOrdinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceName("test-source")
                .withConfigSourceOrdinal(sourceOrdinal)
                .build();
    }

    @Test
    public void identityMappingReturnsOriginalValue() {
        // mapping that returns the same name (identity)
        Function<String, String> identity = Function.identity();
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(identity);

        ConfigValue original = config("my.key", "orig", 100);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("my.key", original);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "my.key");
        // should be exactly the original instance – no fallback logic executed
        assertSame("Result should be the original ConfigValue", original, result);
    }

    @Test
    public void identityMappingWhenOriginalIsNullReturnsNull() {
        Function<String, String> identity = Function.identity();
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(identity);

        SimpleContext ctx = new SimpleContext(new HashMap<>());

        ConfigValue result = interceptor.getValue(ctx, "missing.key");
        assertNull("Result should be null when original value is missing", result);
    }

    @Test
    public void fallbackHigherOrdinalIsChosenAndNameIsReplaced() {
        // map "primary" -> "fallback"
        Function<String, String> mapFn = name -> "fallback";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapFn);

        ConfigValue primary = config("primary", "primaryVal", 100);   // lower ordinal
        ConfigValue fallback = config("fallback", "fallbackVal", 200); // higher ordinal

        Map<String, ConfigValue> values = new HashMap<>();
        values.put("primary", primary);
        values.put("fallback", fallback);
        SimpleContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "primary");

        // The returned value must be the fallback one, but with the original name ("primary")
        assertNotSame("Result must not be the original ConfigValue", primary, result);
        assertEquals("Result name should be the original name", "primary", result.getName());
        assertEquals("Result value should be the fallback's value", "fallbackVal", result.getValue());
        // source ordinal must stay that of the fallback (200)
        assertEquals(200, result.getConfigSourceOrdinal());
    }

    @Test
    public void originalHigherOrdinalIsChosen() {
        // map "key" -> "fallback"
        Function<String, String> mapFn = name -> "fallback";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapFn);

        ConfigValue primary = config("key", "primaryVal", 300);   // higher ordinal
        ConfigValue fallback = config("fallback", "fallbackVal", 200); // lower ordinal

        Map<String, ConfigValue> values = new HashMap<>();
        values.put("key", primary);
        values.put("fallback", fallback);
        SimpleContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "key");

        // Should return the original (higher ordinal) unchanged
        assertSame("Result should be the original higher‑ordinal ConfigValue", primary, result);
    }

    @Test
    public void onlyOriginalPresentIsReturned() {
        Function<String, String> mapFn = name -> "fallback";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapFn);

        ConfigValue primary = config("only.original", "onlyOrig", 150);
        Map<String, ConfigValue> values = new HashMap<>();
        values.put("only.original", primary);
        SimpleContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "only.original");
        assertSame("Result must be the only original ConfigValue", primary, result);
    }

    @Test
    public void onlyFallbackPresentIsReturnedWithRenamedKey() {
        Function<String, String> mapFn = name -> "fallbackOnly";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapFn);

        ConfigValue fallback = config("fallbackOnly", "fallbackOnlyVal", 120);
        Map<String, ConfigValue> values = new HashMap<>();
        values.put("fallbackOnly", fallback);
        SimpleContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "originalKey");

        // Should be fallback value but with name replaced by the original key
        assertNotSame("Result must not be the original (null) value", fallback, result);
        assertEquals("Result name must be the original key", "originalKey", result.getName());
        assertEquals("Result value must be the fallback's value", "fallbackOnlyVal", result.getValue());
        assertEquals(120, result.getConfigSourceOrdinal());
    }

    @Test
    public void bothValuesNullReturnsNull() {
        Function<String, String> mapFn = name -> "anyFallback";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapFn);

        SimpleContext ctx = new SimpleContext(new HashMap<>());

        ConfigValue result = interceptor.getValue(ctx, "nonexistent");
        assertNull("When both original and fallback are null the result must be null", result);
    }

    @Test
    public void mappingReturnsNullIsHandledGracefully() {
        // mapping that returns null – fallback lookup will be with null key
        Function<String, String> mapFn = name -> null;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapFn);

        ConfigValue original = config("some.key", "value", 100);
        Map<String, ConfigValue> values = new HashMap<>();
        values.put("some.key", original);
        SimpleContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "some.key");
        // Since map is null, fallbackValue will be null; original should be returned unchanged
        assertSame("Result should be the original ConfigValue when mapping returns null", original, result);
    }

    @Test
    public void constructorUsingMapWorksAsExpected() {
        // Build a mapping map: "a" -> "b", everything else maps to itself
        Map<String, String> map = new HashMap<>();
        map.put("a", "b");
        map.put("b", "b"); // identity for b

        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        // Prepare values for "a" and "b"
        ConfigValue aVal = config("a", "valA", 100);
        ConfigValue bVal = config("b", "valB", 200);
        Map<String, ConfigValue> values = new HashMap<>();
        values.put("a", aVal);
        values.put("b", bVal);
        SimpleContext ctx = new SimpleContext(values);

        // "a" maps to "b" whose ordinal is higher, so result should be bVal with name "a"
        ConfigValue result = interceptor.getValue(ctx, "a");
        assertEquals("Result name must be the original name 'a'", "a", result.getName());
        assertEquals("Result value must be the fallback's value", "valB", result.getValue());
        assertEquals(200, result.getConfigSourceOrdinal());
    }
}
