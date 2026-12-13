package io.smallrye.config;

import io.smallrye.config.FallbackConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Function;

import static org.junit.Assert.*;

public class FallbackConfigSourceInterceptorTest {

    /**
     * Simple {@link ConfigSourceInterceptorContext} implementation that returns
     * predefined {@link ConfigValue}s for a given property name and records the
     * names that were asked for via {@link #proceed(String)}.
     */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;
        private final StringBuilder callLog = new StringBuilder();

        SimpleContext(Map<String, ConfigValue> values) {
            this.values = new HashMap<>(values);
        }

        @Override
        public ConfigValue proceed(String name) {
            // Record the call for later verification
            callLog.append(name).append(';');
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used in these tests
            throw new UnsupportedOperationException("restart not implemented");
        }

        @Override
        public Iterator<String> iterateNames() {
            // Not needed for the current tests
            return Collections.emptyIterator();
        }

        /** Returns a semicolon‑separated list of the names that were asked for. */
        String getCallLog() {
            return callLog.toString();
        }
    }

    /**
     * Helper to create a {@link ConfigValue} with the given name, value and source ordinal.
     * The builder API of {@link ConfigValue} provides the needed methods.
     */
    private static ConfigValue cfg(String name, String value, int ordinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(ordinal)
                .build();
    }

    @Test
    public void identityMappingReturnsOriginalValue() {
        // Mapping function returns the same name (identity)
        Function<String, String> identity = Function.identity();

        // Prepare context: primary value present, fallback also present but should NOT be consulted
        ConfigValue primary = cfg("my.prop", "primary", 100);
        ConfigValue fallback = cfg("my.prop", "fallback", 200);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("my.prop", primary);
        map.put("my.prop_fallback", fallback); // different key, not used

        SimpleContext ctx = new SimpleContext(map);

        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(identity);
        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        // Should be the original primary value
        assertEquals(primary, result);
        // Only one call to proceed (for the original name) should have been recorded
        assertEquals("my.prop;", ctx.getCallLog());
    }

    @Test
    public void fallbackWithHigherOrdinalWins() {
        // Mapping maps "primary.key" -> "fallback.key"
        Function<String, String> mapping = name -> "fallback.key";

        ConfigValue primary = cfg("primary.key", "primary", 100);   // lower ordinal
        ConfigValue fallback = cfg("fallback.key", "fallback", 200); // higher ordinal

        Map<String, ConfigValue> values = new HashMap<>();
        values.put("primary.key", primary);
        values.put("fallback.key", fallback);

        SimpleContext ctx = new SimpleContext(values);
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue result = interceptor.getValue(ctx, "primary.key");

        // Since fallback has higher ordinal, it should be returned
        assertEquals(fallback, result);
        // Two calls: first for the original name, second for the mapped name
        assertEquals("primary.key;fallback.key;", ctx.getCallLog());
    }

    @Test
    public void fallbackWithLowerOrdinalIsIgnored() {
        // Mapping maps "primary.key" -> "fallback.key"
        Function<String, String> mapping = name -> "fallback.key";

        ConfigValue primary = cfg("primary.key", "primary", 300);   // higher ordinal
        ConfigValue fallback = cfg("fallback.key", "fallback", 100); // lower ordinal

        Map<String, ConfigValue> values = new HashMap<>();
        values.put("primary.key", primary);
        values.put("fallback.key", fallback);

        SimpleContext ctx = new SimpleContext(values);
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue result = interceptor.getValue(ctx, "primary.key");

        // Primary value should win because it has a higher source ordinal
        assertEquals(primary, result);
        assertEquals("primary.key;fallback.key;", ctx.getCallLog());
    }

    @Test
    public void primaryMissingFallbackReturned() {
        // Mapping maps "missing.key" -> "fallback.key"
        Function<String, String> mapping = name -> "fallback.key";

        ConfigValue fallback = cfg("fallback.key", "fallback", 150);

        Map<String, ConfigValue> values = new HashMap<>();
        // No entry for "missing.key"
        values.put("fallback.key", fallback);

        SimpleContext ctx = new SimpleContext(values);
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue result = interceptor.getValue(ctx, "missing.key");

        // Primary is null, fallback should be returned
        assertEquals(fallback, result);
        assertEquals("missing.key;fallback.key;", ctx.getCallLog());
    }

    @Test
    public void fallbackMissingPrimaryReturned() {
        // Mapping maps "primary.key" -> "missing.fallback"
        Function<String, String> mapping = name -> "missing.fallback";

        ConfigValue primary = cfg("primary.key", "primary", 150);

        Map<String, ConfigValue> values = new HashMap<>();
        values.put("primary.key", primary);
        // No entry for "missing.fallback"

        SimpleContext ctx = new SimpleContext(values);
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue result = interceptor.getValue(ctx, "primary.key");

        // Fallback is null, primary should be returned
        assertEquals(primary, result);
        assertEquals("primary.key;missing.fallback;", ctx.getCallLog());
    }

    @Test
    public void mapConstructorWorksIdentically() {
        // Provide a map based mapping: "a" -> "b"
        Map<String, String> map = Collections.singletonMap("a", "b");

        ConfigValue aValue = cfg("a", "valueA", 100);
        ConfigValue bValue = cfg("b", "valueB", 200);

        Map<String, ConfigValue> values = new HashMap<>();
        values.put("a", aValue);
        values.put("b", bValue);

        SimpleContext ctx = new SimpleContext(values);
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue result = interceptor.getValue(ctx, "a");

        // b has higher ordinal, should win
        assertEquals(bValue, result);
        assertEquals("a;b;", ctx.getCallLog());
    }
}
