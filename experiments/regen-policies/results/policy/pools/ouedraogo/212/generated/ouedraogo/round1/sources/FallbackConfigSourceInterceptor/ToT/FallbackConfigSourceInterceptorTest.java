package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.function.Function;

/**
 * JUnit4 test suite for {@link FallbackConfigSourceInterceptor}.
 *
 * The tests cover the following scenarios for {@link FallbackConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}:
 *
 * <ul>
 *   <li>Identity mapping (no fallback).</li>
 *   <li>Both original and fallback values present – higher ordinal wins.</li>
 *   <li>Original value has higher ordinal – original is returned.</li>
 *   <li>Original value is {@code null} and fallback is present – fallback is returned with the original name.</li>
 *   <li>Both original and fallback are {@code null} – {@code null} is returned.</li>
 *   <li>Identity mapping where the original value is {@code null} – {@code null} is returned.</li>
 * </ul>
 *
 * A lightweight {@code SimpleContext} implementation of {@link ConfigSourceInterceptorContext}
 * is used to avoid mocking frameworks and to stay within the allowed API surface.
 */
public class FallbackConfigSourceInterceptorTest {

    /** Simple in‑memory {@link ConfigSourceInterceptorContext} implementation. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;

        SimpleContext(Map<String, ConfigValue> values) {
            this.values = values != null ? values : Collections.emptyMap();
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not needed for these tests.
            throw new UnsupportedOperationException("restart not used in tests");
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Helper to build a {@link ConfigValue} with the given properties. */
    private static ConfigValue cv(String name, String value, int sourceOrdinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(sourceOrdinal)
                .build();
    }

    @Test
    public void identityMappingReturnsOriginalValue() {
        // Mapping that returns the same name.
        Function<String, String> identity = Function.identity();
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(identity);

        ConfigValue original = cv("my.prop", "original", 200);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("my.prop", original));

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame("When mapping is identity, the original ConfigValue must be returned unchanged", original, result);
    }

    @Test
    public void identityMappingWithNullOriginalReturnsNull() {
        Function<String, String> identity = Function.identity();
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(identity);

        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "missing.prop");
        assertNull("Identity mapping with no original value should return null", result);
    }

    @Test
    public void fallbackHigherOrdinalWinsAndNameIsRewritten() {
        // Mapping "original.prop" -> "fallback.prop"
        Map<String, String> map = new HashMap<>();
        map.put("original.prop", "fallback.prop");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue original = cv("original.prop", "origVal", 100);   // lower ordinal
        ConfigValue fallback = cv("fallback.prop", "fallbackVal", 300); // higher ordinal

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("original.prop", original);
        store.put("fallback.prop", fallback);
        SimpleContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "original.prop");

        assertNotNull("Result must not be null when fallback is present", result);
        assertEquals("Result must have the original request name", "original.prop", result.getName());
        assertEquals("Result must contain the fallback value", "fallbackVal", result.getValue());
        assertEquals("Result must keep the fallback source ordinal", 300, result.getSourceOrdinal());
    }

    @Test
    public void originalHigherOrdinalWinsAndIsReturnedUnchanged() {
        // Mapping "key" -> "alt"
        Map<String, String> map = Collections.singletonMap("key", "alt");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue original = cv("key", "orig", 500); // higher ordinal
        ConfigValue fallback = cv("alt", "alt", 100); // lower ordinal

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("key", original);
        store.put("alt", fallback);
        SimpleContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "key");

        assertSame("When original has higher ordinal, it must be returned unchanged", original, result);
    }

    @Test
    public void originalNullFallbackPresentReturnsFallbackWithOriginalName() {
        // Mapping "a" -> "b"
        Map<String, String> map = Collections.singletonMap("a", "b");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue fallback = cv("b", "fallbackVal", 250);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("b", fallback));

        ConfigValue result = interceptor.getValue(ctx, "a");

        assertNotNull("Result must not be null when fallback exists", result);
        assertEquals("Result name must be rewritten to the original request name", "a", result.getName());
        assertEquals("Result value must be the fallback's value", "fallbackVal", result.getValue());
        assertEquals("Result source ordinal must be preserved from fallback", 250, result.getSourceOrdinal());
    }

    @Test
    public void bothOriginalAndFallbackNullReturnNull() {
        // Mapping "x" -> "y"
        Map<String, String> map = Collections.singletonMap("x", "y");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "x");
        assertNull("When both original and fallback are missing, result must be null", result);
    }
}
