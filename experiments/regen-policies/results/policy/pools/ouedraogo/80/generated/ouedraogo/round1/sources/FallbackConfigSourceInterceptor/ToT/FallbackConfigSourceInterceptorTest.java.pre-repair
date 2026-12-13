package io.smallrye.config;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Function;

import org.junit.Test;

/**
 * Comprehensive tests for {@link FallbackConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 *
 * The tests cover:
 * <ul>
 *   <li>Identity mapping (no fallback should be consulted)</li>
 *   <li>Both primary and fallback values present – the one with the higher source ordinal wins</li>
 *   <li>Primary value is {@code null} and fallback is present</li>
 *   <li>Both primary and fallback are {@code null}</li>
 *   <li>Construction via {@code Function<String,String>} and via {@code Map<String,String>}</li>
 * </ul>
 *
 * No mocking of SmallRye Config interfaces is performed – a lightweight concrete implementation of
 * {@link ConfigSourceInterceptorContext} is provided inside the test class.
 */
public class FallbackConfigSourceInterceptorTest {

    /** Simple {@link ConfigSourceInterceptorContext} implementation that returns predefined values. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;
        private int proceedCalls = 0;

        SimpleContext(Map<String, ConfigValue> values) {
            this.values = new HashMap<>(values);
        }

        @Override
        public ConfigValue proceed(String name) {
            proceedCalls++;
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not needed for these tests
            throw new UnsupportedOperationException();
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }

        int getProceedCalls() {
            return proceedCalls;
        }
    }

    /** Helper to build a {@link ConfigValue} with the given name and source ordinal. */
    private static ConfigValue cfg(String name, String value, int sourceOrdinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceName("source-" + sourceOrdinal)
                .withConfigSourceOrdinal(sourceOrdinal)
                .build();
    }

    @Test
    public void identityMappingReturnsPrimaryWithoutCallingFallback() {
        // Mapping returns the same name – fallback must not be consulted.
        Function<String, String> identity = Function.identity();
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(identity);

        ConfigValue primary = cfg("my.prop", "primary", 100);
        Map<String, ConfigValue> store = Collections.singletonMap("my.prop", primary);
        SimpleContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        assertThat(result, is(sameInstance(primary)));
        assertThat("Only one proceed call (the primary) should have been made", ctx.getProceedCalls(), is(1));
    }

    @Test
    public void fallbackWithHigherOrdinalOverridesPrimary() {
        // Mapping changes the name, both values exist, fallback has higher ordinal.
        Function<String, String> mapping = name -> name + ".fallback";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue primary = cfg("my.prop", "primary", 100);
        ConfigValue fallback = cfg("my.prop.fallback", "fallback", 200); // higher ordinal

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("my.prop", primary);
        store.put("my.prop.fallback", fallback);
        SimpleContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        // Expect fallback value, but with the original name
        ConfigValue expected = fallback.withName("my.prop");
        assertThat(result, is(equalTo(expected)));
        // Two calls: primary then fallback
        assertThat(ctx.getProceedCalls(), is(2));
    }

    @Test
    public void primaryHigherOrdinalWinsAndNameIsUnchanged() {
        // Mapping changes the name, both values exist, primary has higher ordinal.
        Function<String, String> mapping = name -> "fallback." + name;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue primary = cfg("my.prop", "primary", 300); // higher ordinal
        ConfigValue fallback = cfg("fallback.my.prop", "fallback", 100);

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("my.prop", primary);
        store.put("fallback.my.prop", fallback);
        SimpleContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        // Expect the primary value unchanged
        assertThat(result, is(sameInstance(primary)));
        assertThat(ctx.getProceedCalls(), is(2));
    }

    @Test
    public void primaryNullFallbackPresentReturnsFallbackWithOriginalName() {
        // Mapping changes the name, primary is null, fallback is present.
        Function<String, String> mapping = name -> "alt." + name;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue fallback = cfg("alt.my.prop", "fallback", 150);

        Map<String, ConfigValue> store = Collections.singletonMap("alt.my.prop", fallback);
        SimpleContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        ConfigValue expected = fallback.withName("my.prop");
        assertThat(result, is(equalTo(expected)));
        assertThat(ctx.getProceedCalls(), is(2));
    }

    @Test
    public void bothPrimaryAndFallbackNullReturnsNull() {
        // Mapping changes the name, but neither primary nor fallback exist.
        Function<String, String> mapping = name -> "does.not.exist";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "missing.prop");

        assertNull(result);
        assertThat(ctx.getProceedCalls(), is(2));
    }

    @Test
    public void mapConstructorWorksSameAsFunctionConstructor() {
        // Build the interceptor with a Map instead of a Function.
        Map<String, String> map = Collections.singletonMap("my.prop", "my.prop.fallback");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue primary = cfg("my.prop", "primary", 50);
        ConfigValue fallback = cfg("my.prop.fallback", "fallback", 75);

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("my.prop", primary);
        store.put("my.prop.fallback", fallback);
        SimpleContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        // Fallback has higher ordinal, should be returned with original name
        ConfigValue expected = fallback.withName("my.prop");
        assertThat(result, is(equalTo(expected)));
    }
}
