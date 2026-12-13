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
     * Simple {@link ConfigSourceInterceptorContext} implementation for testing.
     * It stores a map of name → {@link ConfigValue} and returns the corresponding value on {@code proceed}.
     */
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
            // For the purpose of these tests restart behaves the same as proceed.
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /**
     * Helper to create a {@link ConfigValue} with the given name, value and source ordinal.
     */
    private static ConfigValue cv(String name, String value, int sourceOrdinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(sourceOrdinal)
                .build();
    }

    @Test
    public void testIdentityMappingReturnsOriginalValue() {
        // Mapping function returns the same name (identity)
        Function<String, String> identity = Function.identity();
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(identity);

        ConfigValue original = cv("key1", "val1", 100);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("key1", original));

        ConfigValue result = interceptor.getValue(ctx, "key1");
        assertSame("When mapping is identity the original ConfigValue must be returned", original, result);
    }

    @Test
    public void testIdentityMappingWhenOriginalIsNullReturnsNull() {
        Function<String, String> identity = Function.identity();
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(identity);

        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "missing");
        assertNull("When original value is null and mapping is identity the result must be null", result);
    }

    @Test
    public void testHigherOrdinalPreferredOverFallback() {
        // mapping "primary" -> "fallback"
        Map<String, String> map = Collections.singletonMap("primary", "fallback");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue primary = cv("primary", "pVal", 200);   // higher ordinal
        ConfigValue fallback = cv("fallback", "fVal", 100);
        Map<String, ConfigValue> store = new HashMap<>();
        store.put("primary", primary);
        store.put("fallback", fallback);
        SimpleContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "primary");
        assertSame("Higher ordinal (primary) should be returned unchanged", primary, result);
    }

    @Test
    public void testFallbackHigherOrdinalIsReturnedWithOriginalName() {
        // mapping "primary" -> "fallback"
        Map<String, String> map = Collections.singletonMap("primary", "fallback");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue primary = cv("primary", "pVal", 100);
        ConfigValue fallback = cv("fallback", "fVal", 200); // higher ordinal
        Map<String, ConfigValue> store = new HashMap<>();
        store.put("primary", primary);
        store.put("fallback", fallback);
        SimpleContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "primary");
        assertNotNull("Result must not be null when fallback has higher ordinal", result);
        assertEquals("Result name must be the original requested name", "primary", result.getName());
        assertEquals("Result value must come from the fallback ConfigValue", "fVal", result.getValue());
        assertEquals("Result source ordinal must be that of the fallback", 200, result.getConfigSourceOrdinal());
    }

    @Test
    public void testOnlyFallbackExistsReturnsFallbackWithOriginalName() {
        // mapping "primary" -> "fallback"
        Map<String, String> map = Collections.singletonMap("primary", "fallback");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue fallback = cv("fallback", "fVal", 150);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("fallback", fallback));

        ConfigValue result = interceptor.getValue(ctx, "primary");
        assertNotNull(result);
        assertEquals("primary", result.getName());
        assertEquals("fVal", result.getValue());
        assertEquals(150, result.getConfigSourceOrdinal());
    }

    @Test
    public void testOnlyPrimaryExistsReturnsPrimaryUnchanged() {
        // mapping "primary" -> "fallback"
        Map<String, String> map = Collections.singletonMap("primary", "fallback");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue primary = cv("primary", "pVal", 120);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("primary", primary));

        ConfigValue result = interceptor.getValue(ctx, "primary");
        assertSame("When only primary exists it must be returned unchanged", primary, result);
    }

    @Test
    public void testNeitherPrimaryNorFallbackExistsReturnsNull() {
        // mapping "primary" -> "fallback"
        Map<String, String> map = Collections.singletonMap("primary", "fallback");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "primary");
        assertNull("When both primary and fallback are missing the result must be null", result);
    }

    @Test
    public void testMappingFunctionCanBeUsedInsteadOfMapConstructor() {
        // mapping function that appends ".fallback" to the name
        Function<String, String> func = name -> name + ".fallback";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(func);

        ConfigValue primary = cv("my.key", "primaryVal", 100);
        ConfigValue fallback = cv("my.key.fallback", "fallbackVal", 200);
        Map<String, ConfigValue> store = new HashMap<>();
        store.put("my.key", primary);
        store.put("my.key.fallback", fallback);
        SimpleContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "my.key");
        // fallback has higher ordinal, should be returned with original name
        assertNotNull(result);
        assertEquals("my.key", result.getName());
        assertEquals("fallbackVal", result.getValue());
        assertEquals(200, result.getConfigSourceOrdinal());
    }
}
