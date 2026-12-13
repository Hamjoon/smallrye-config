package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Tests for {@link FallbackConfigSourceInterceptor}.
 */
public class FallbackConfigSourceInterceptorTest {

    /**
     * Simple {@link ConfigSourceInterceptorContext} implementation that returns
     * predefined {@link ConfigValue}s from a map.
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
            // Not used in these tests – delegate to proceed
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /**
     * Helper to build a {@link ConfigValue} with the given properties.
     */
    private static ConfigValue buildConfigValue(String name, String value, int ordinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceName("source-" + ordinal)
                .withConfigSourceOrdinal(ordinal)
                .build();
    }

    @Test
    public void testIdentityMappingReturnsOriginalValue() {
        // mapping returns the same name
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(n -> n);

        ConfigValue original = buildConfigValue("key", "original", 100);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("key", original));

        ConfigValue result = interceptor.getValue(ctx, "key");
        // should be the exact same object (no fallback processing)
        assertSame("When mapping is identity the original ConfigValue must be returned", original, result);
    }

    @Test
    public void testHigherOrdinalConfigValueWinsOverFallback() {
        // mapping redirects "key" → "fallback"
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(n -> "fallback");

        ConfigValue config = buildConfigValue("key", "high", 200);      // higher ordinal
        ConfigValue fallback = buildConfigValue("fallback", "low", 100); // lower ordinal
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("key", config);
        map.put("fallback", fallback);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "key");
        // config has higher ordinal, should be returned unchanged
        assertSame("ConfigValue with higher ordinal must win", config, result);
    }

    @Test
    public void testHigherOrdinalFallbackWinsAndNameIsReplaced() {
        // mapping redirects "key" → "fallback"
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(n -> "fallback");

        ConfigValue config = buildConfigValue("key", "low", 100);          // lower ordinal
        ConfigValue fallback = buildConfigValue("fallback", "high", 300); // higher ordinal
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("key", config);
        map.put("fallback", fallback);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "key");
        // fallback should win, but its name must be replaced with the original name
        assertNotSame("Result should be a new ConfigValue instance (withName creates a copy)", fallback, result);
        assertEquals("Result name must be the original requested name", "key", result.getName());
        assertEquals("Result must retain fallback's source ordinal", 300, result.getConfigSourceOrdinal());
        assertEquals("Result value must be fallback's value", "high", result.getValue());
    }

    @Test
    public void testNullPrimaryValueFallsBackToMappedValue() {
        // mapping redirects "key" → "fallback"
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(n -> "fallback");

        ConfigValue fallback = buildConfigValue("fallback", "fallbackValue", 150);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("fallback", fallback);
        SimpleContext ctx = new SimpleContext(map); // no entry for "key"

        ConfigValue result = interceptor.getValue(ctx, "key");
        // primary value is null, fallback should be returned with original name
        assertNotSame("Result should be a new instance produced by withName", fallback, result);
        assertEquals("Result name must be the original requested name", "key", result.getName());
        assertEquals("Result value must be fallback's value", "fallbackValue", result.getValue());
        assertEquals("Result ordinal must be fallback's ordinal", 150, result.getConfigSourceOrdinal());
    }

    @Test
    public void testFallbackNullReturnsPrimaryValue() {
        // mapping redirects "key" → "fallback"
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(n -> "fallback");

        ConfigValue config = buildConfigValue("key", "primaryValue", 120);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("key", config);
        // No entry for "fallback"
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "key");
        // fallback is null, primary value must be returned unchanged
        assertSame("When fallback is null the primary ConfigValue must be returned", config, result);
    }

    @Test
    public void testBothValuesNullReturnsNull() {
        // mapping redirects "key" → "fallback"
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(n -> "fallback");

        // Empty context – nothing is present
        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "key");
        assertNull("When both primary and fallback are null, result must be null", result);
    }

    @Test
    public void testMapBasedConstructorProvidesCorrectMapping() {
        // Use the Map‑based constructor
        Map<String, String> mapping = new HashMap<>();
        mapping.put("original", "mapped");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue original = buildConfigValue("original", "val1", 100);
        ConfigValue mapped = buildConfigValue("mapped", "val2", 200);
        Map<String, ConfigValue> values = new HashMap<>();
        values.put("original", original);
        values.put("mapped", mapped);
        SimpleContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "original");
        // mapped has higher ordinal, so it should win but its name must be replaced
        assertNotSame("Result should be a new ConfigValue (withName)", mapped, result);
        assertEquals("Result name must be the original request name", "original", result.getName());
        assertEquals("Result value must be taken from the mapped ConfigValue", "val2", result.getValue());
        assertEquals("Result ordinal must be that of the mapped ConfigValue", 200, result.getConfigSourceOrdinal());
    }
}
