package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.function.Function;

/**
 * Unit tests for {@link FallbackConfigSourceInterceptor}.
 * The tests cover all branches of {@link FallbackConfigSourceInterceptor#getValue}
 * including identity mapping, fallback handling, ordinal comparison and null cases.
 */
public class FallbackConfigSourceInterceptorTest {

    /**
     * Simple {@link ConfigSourceInterceptorContext} implementation that returns
     * pre‑configured {@link ConfigValue} instances from a map.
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
            // Not used by the interceptor under test.
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Helper to create a ConfigValue with the given name, value and source ordinal. */
    private static ConfigValue cv(String name, String value, int ordinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(ordinal)
                .build();
    }

    @Test
    public void testIdentityMappingReturnsOriginalValue() {
        // mapping returns the same name (identity)
        Function<String, String> identity = Function.identity();
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(identity);

        ConfigValue original = cv("my.key", "original", 100);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("my.key", original));

        ConfigValue result = interceptor.getValue(ctx, "my.key");
        assertSame("When mapping is identity the original ConfigValue must be returned",
                original, result);
    }

    @Test
    public void testIdentityMappingWhenOriginalIsNullReturnsNull() {
        Function<String, String> identity = Function.identity();
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(identity);

        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "missing.key");
        assertNull("Identity mapping with missing original value should yield null", result);
    }

    @Test
    public void testHigherOrdinalOriginalWins() {
        // mapping changes the name to a fallback key
        Function<String, String> map = s -> "fallback." + s;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue original = cv("my.key", "orig", 200); // higher ordinal
        ConfigValue fallback = cv("fallback.my.key", "fallback", 100);

        Map<String, ConfigValue> mapValues = new HashMap<>();
        mapValues.put("my.key", original);
        mapValues.put("fallback.my.key", fallback);
        SimpleContext ctx = new SimpleContext(mapValues);

        ConfigValue result = interceptor.getValue(ctx, "my.key");
        assertSame("Original value has higher ordinal and must be returned unchanged", original, result);
    }

    @Test
    public void testHigherOrdinalFallbackWinsAndNameIsReplaced() {
        Function<String, String> map = s -> "fallback." + s;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue original = cv("my.key", "orig", 100); // lower ordinal
        ConfigValue fallback = cv("fallback.my.key", "fallback", 300); // higher ordinal

        Map<String, ConfigValue> mapValues = new HashMap<>();
        mapValues.put("my.key", original);
        mapValues.put("fallback.my.key", fallback);
        SimpleContext ctx = new SimpleContext(mapValues);

        ConfigValue result = interceptor.getValue(ctx, "my.key");

        // The result must be the fallback value but with the original name
        assertEquals("Result must carry the original requested name", "my.key", result.getName());
        assertEquals("Result must carry the fallback's value", "fallback", result.getValue());
        assertEquals("Result must carry the fallback's source ordinal", 300, result.getSourceOrdinal());
        // Ensure other fields (e.g., config source name) are also taken from the fallback
        assertEquals("Config source name must be the same as fallback's", fallback.getConfigSourceName(),
                result.getConfigSourceName());
    }

    @Test
    public void testOriginalPresentFallbackMissing() {
        Function<String, String> map = s -> "fallback." + s;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue original = cv("my.key", "orig", 150);
        // No fallback entry in the context
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("my.key", original));

        ConfigValue result = interceptor.getValue(ctx, "my.key");
        assertSame("When fallback is missing, original value must be returned", original, result);
    }

    @Test
    public void testOriginalMissingFallbackPresent() {
        Function<String, String> map = s -> "fallback." + s;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue fallback = cv("fallback.my.key", "fallback", 250);
        Map<String, ConfigValue> values = new HashMap<>();
        values.put("fallback.my.key", fallback);
        SimpleContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "my.key");

        // Result should be fallback with name rewritten to the original request
        assertEquals("Result name must be rewritten to the original request", "my.key", result.getName());
        assertEquals("Result value must be the fallback's value", "fallback", result.getValue());
        assertEquals("Result ordinal must be the fallback's ordinal", 250, result.getSourceOrdinal());
    }

    @Test
    public void testBothOriginalAndFallbackMissingReturnsNull() {
        Function<String, String> map = s -> "fallback." + s;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "non.existent");
        assertNull("When both original and fallback are missing, result must be null", result);
    }

    @Test
    public void testMapProvidedViaMapConstructor() {
        // Use the Map‑based constructor of the interceptor
        Map<String, String> mappings = new HashMap<>();
        mappings.put("alpha", "beta"); // alpha -> beta
        mappings.put("beta", "beta");  // identity for beta

        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mappings);

        ConfigValue alphaVal = cv("alpha", "A", 100);
        ConfigValue betaVal = cv("beta", "B", 200);

        Map<String, ConfigValue> values = new HashMap<>();
        values.put("alpha", alphaVal);
        values.put("beta", betaVal);
        SimpleContext ctx = new SimpleContext(values);

        // Request for "alpha" should compare alpha (100) vs beta (200) and pick beta with name rewritten
        ConfigValue resultAlpha = interceptor.getValue(ctx, "alpha");
        assertEquals("beta value should win for 'alpha' request", "beta", resultAlpha.getName());
        assertEquals("beta's value must be used", "B", resultAlpha.getValue());

        // Request for "beta" is identity mapping, should return beta unchanged
        ConfigValue resultBeta = interceptor.getValue(ctx, "beta");
        assertSame("Identity mapping for 'beta' must return original beta ConfigValue", betaVal, resultBeta);
    }
}
