package io.smallrye.config;

import io.smallrye.config.FallbackConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;

import java.util.Iterator;
import java.util.Map;
import java.util.HashMap;
import java.util.Collections;

import static org.junit.Assert.*;

public class FallbackConfigSourceInterceptorTest {

    /** Simple {@link ConfigSourceInterceptorContext} implementation that returns
     *  pre‑configured {@link ConfigValue}s from a map. */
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
            throw new UnsupportedOperationException("restart not used in these tests");
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Helper to create a {@link ConfigValue} with the given name, value and source ordinal. */
    private static ConfigValue cv(String name, String value, int sourceOrdinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceName("test-source")
                .withConfigSourceOrdinal(sourceOrdinal)
                .build();
    }

    @Test
    public void testIdentityMappingReturnsOriginalValue() {
        // Mapping function that returns the same name (identity)
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(name -> name);

        ConfigValue original = cv("my.prop", "original", 100);
        Map<String, ConfigValue> map = Collections.singletonMap("my.prop", original);
        ConfigSourceInterceptorContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        // Should be exactly the original instance because mapping is identity
        assertSame("Identity mapping must return the original ConfigValue", original, result);
    }

    @Test
    public void testMappingUsesHigherOrdinalFromOriginal() {
        // Map "my.prop" -> "fallback.prop"
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(name -> {
            if ("my.prop".equals(name)) return "fallback.prop";
            return name;
        });

        ConfigValue original = cv("my.prop", "orig", 200);          // higher ordinal
        ConfigValue fallback = cv("fallback.prop", "fallback", 100);
        Map<String, ConfigValue> values = new HashMap<>();
        values.put("my.prop", original);
        values.put("fallback.prop", fallback);
        ConfigSourceInterceptorContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        // Original has higher ordinal, should be returned unchanged
        assertSame("Higher ordinal original should be returned", original, result);
    }

    @Test
    public void testMappingUsesHigherOrdinalFromFallback() {
        // Map "my.prop" -> "fallback.prop"
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(name -> {
            if ("my.prop".equals(name)) return "fallback.prop";
            return name;
        });

        ConfigValue original = cv("my.prop", "orig", 100);          // lower ordinal
        ConfigValue fallback = cv("fallback.prop", "fallback", 300);
        Map<String, ConfigValue> values = new HashMap<>();
        values.put("my.prop", original);
        values.put("fallback.prop", fallback);
        ConfigSourceInterceptorContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        // Fallback has higher ordinal, should be returned with the original name
        assertNotSame("Result should be a different instance (fallback with renamed)", original, result);
        assertEquals("Result name must be the original property name", "my.prop", result.getName());
        assertEquals("Result value must come from fallback", "fallback", result.getValue());
        assertEquals("Result source ordinal must be that of the fallback", 300, result.getConfigSourceOrdinal());
    }

    @Test
    public void testOriginalMissingFallbackPresent() {
        // Map "my.prop" -> "fallback.prop"
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(name -> {
            if ("my.prop".equals(name)) return "fallback.prop";
            return name;
        });

        ConfigValue fallback = cv("fallback.prop", "fallbackOnly", 150);
        Map<String, ConfigValue> values = Collections.singletonMap("fallback.prop", fallback);
        ConfigSourceInterceptorContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        // Original missing, fallback present -> fallback renamed
        assertNotNull(result);
        assertEquals("my.prop", result.getName());
        assertEquals("fallbackOnly", result.getValue());
        assertEquals(150, result.getConfigSourceOrdinal());
    }

    @Test
    public void testFallbackMissingOriginalPresent() {
        // Map "my.prop" -> "fallback.prop"
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(name -> {
            if ("my.prop".equals(name)) return "fallback.prop";
            return name;
        });

        ConfigValue original = cv("my.prop", "onlyOriginal", 250);
        Map<String, ConfigValue> values = Collections.singletonMap("my.prop", original);
        ConfigSourceInterceptorContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        // Fallback missing, original present -> original returned unchanged
        assertSame(original, result);
    }

    @Test
    public void testBothMissingReturnsNull() {
        // Map "my.prop" -> "fallback.prop"
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(name -> {
            if ("my.prop".equals(name)) return "fallback.prop";
            return name;
        });

        ConfigSourceInterceptorContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertNull("When both original and fallback are missing, result must be null", result);
    }

    @Test
    public void testMapConstructorProvidesMapping() {
        // Use the Map‑based constructor: "key1" maps to "key2"
        Map<String, String> map = Collections.singletonMap("key1", "key2");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue original = cv("key1", "val1", 100);
        ConfigValue fallback = cv("key2", "val2", 300);
        Map<String, ConfigValue> values = new HashMap<>();
        values.put("key1", original);
        values.put("key2", fallback);
        ConfigSourceInterceptorContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "key1");
        // fallback has higher ordinal, should be returned with name "key1"
        assertEquals("key1", result.getName());
        assertEquals("val2", result.getValue());
        assertEquals(300, result.getConfigSourceOrdinal());
    }
}
