package io.smallrye.config;

import io.smallrye.config.FallbackConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.function.Function;

/**
 * Unit tests for {@link FallbackConfigSourceInterceptor}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction with a {@code Function} mapping.</li>
 *   <li>Construction with a {@code Map} mapping.</li>
 *   <li>Normal behaviour when the mapping returns the same name.</li>
 *   <li>Behaviour when a fallback value exists and has a higher or lower ordinal.</li>
 *   <li>Behaviour when only one of the values (original or fallback) exists.</li>
 *   <li>Behaviour when both values are {@code null}.</li>
 *   <li>Edge‑case when the mapping function returns {@code null}.</li>
 * </ul>
 *
 * A tiny concrete implementation of {@link ConfigSourceInterceptorContext} is used
 * instead of mocking, as required by the instructions.
 */
public class FallbackConfigSourceInterceptorTest {

    /** Simple {@link ConfigSourceInterceptorContext} implementation that resolves values from a supplied map. */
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
            // Not needed for the current tests
            throw new UnsupportedOperationException("restart not implemented");
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Helper to create a {@link ConfigValue} with the required properties for comparison. */
    private static ConfigValue cv(String name, String value, int sourceOrdinal) {
        // The builder API is not fully described; we use the most common fluent methods.
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(sourceOrdinal)
                .build();
    }

    // -------------------------------------------------------------------------
    // 1. Public constructors (extracted signatures)
    // -------------------------------------------------------------------------
    // public FallbackConfigSourceInterceptor(final Function<String, String> mapping)
    // public FallbackConfigSourceInterceptor(final Map<String, String> mappings)

    @Test
    public void constructor_withFunction_shouldCreateInstance() {
        Function<String, String> identity = s -> s;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(identity);
        assertNotNull(interceptor);
    }

    @Test
    public void constructor_withMap_shouldCreateInstance() {
        Map<String, String> map = new HashMap<>();
        map.put("a", "b");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);
        assertNotNull(interceptor);
    }

    // -------------------------------------------------------------------------
    // 2. getValue method – normal and edge cases
    // -------------------------------------------------------------------------
    // public ConfigValue getValue(final ConfigSourceInterceptorContext context, final String name)

    @Test
    public void getValue_whenMappingReturnsSameName_returnsOriginalValue() {
        // mapping is identity → fallback is never consulted
        Function<String, String> identity = s -> s;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(identity);

        ConfigValue original = cv("key", "orig", 100);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("key", original));

        ConfigValue result = interceptor.getValue(ctx, "key");
        assertSame("When mapping returns the same name the original value must be returned", original, result);
    }

    @Test
    public void getValue_whenBothValuesPresent_higherOrdinalWins_originalIsHigher() {
        Function<String, String> mapping = s -> s + ".fallback";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue original = cv("my.prop", "orig", 200); // higher ordinal
        ConfigValue fallback = cv("my.prop.fallback", "fallback", 100);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("my.prop", original);
        map.put("my.prop.fallback", fallback);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        // original has higher ordinal → must be returned unchanged
        assertSame(original, result);
    }

    @Test
    public void getValue_whenBothValuesPresent_higherOrdinalWins_fallbackIsHigher() {
        Function<String, String> mapping = s -> s + ".fb";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue original = cv("prop", "orig", 100);
        ConfigValue fallback = cv("prop.fb", "fallback", 300); // higher ordinal
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("prop", original);
        map.put("prop.fb", fallback);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "prop");
        // fallback has higher ordinal → must be returned, but its name must be rewritten to the original name
        assertNotNull(result);
        assertEquals("prop", result.getName());
        assertEquals("fallback", result.getValue());
    }

    @Test
    public void getValue_whenOnlyOriginalExists_returnsOriginal() {
        Function<String, String> mapping = s -> s + ".missing";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue original = cv("only.orig", "value", 150);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("only.orig", original));

        ConfigValue result = interceptor.getValue(ctx, "only.orig");
        assertSame(original, result);
    }

    @Test
    public void getValue_whenOnlyFallbackExists_returnsFallbackWithOriginalName() {
        Function<String, String> mapping = s -> "fallback." + s;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue fallback = cv("fallback.key", "fbValue", 120);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("fallback.key", fallback));

        ConfigValue result = interceptor.getValue(ctx, "key");
        assertNotNull(result);
        assertEquals("key", result.getName());
        assertEquals("fbValue", result.getValue());
    }

    @Test
    public void getValue_whenBothAreNull_returnsNull() {
        Function<String, String> mapping = s -> "nothing." + s;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "unknown");
        assertNull(result);
    }

    @Test
    public void getValue_whenMappingReturnsNull_fallbackIsSkipped_andOriginalReturned() {
        // mapping function deliberately returns null → fallback lookup should be performed with null
        Function<String, String> mapping = s -> null;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue original = cv("some.key", "original", 80);
        // No entry for null key – proceed(null) will return null
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("some.key", original));

        ConfigValue result = interceptor.getValue(ctx, "some.key");
        // Since fallback is null, the original value must be returned
        assertSame(original, result);
    }

    @Test
    public void getValue_whenMappingMapConstructor_behaviourIsIdenticalToFunction() {
        Map<String, String> map = new HashMap<>();
        map.put("alpha", "beta");
        map.put("beta", "gamma"); // chain, but interceptor only applies one level
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue original = cv("alpha", "valAlpha", 100);
        ConfigValue fallback = cv("beta", "valBeta", 200);
        Map<String, ConfigValue> values = new HashMap<>();
        values.put("alpha", original);
        values.put("beta", fallback);
        SimpleContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "alpha");
        // fallback (beta) has higher ordinal, so result should be fallback with name "alpha"
        assertNotNull(result);
        assertEquals("alpha", result.getName());
        assertEquals("valBeta", result.getValue());
    }
}
