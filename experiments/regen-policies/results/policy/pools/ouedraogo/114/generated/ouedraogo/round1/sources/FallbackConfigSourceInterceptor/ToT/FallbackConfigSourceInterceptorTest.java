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
 * JUnit‑4 test suite for {@link FallbackConfigSourceInterceptor}.
 *
 * <p>This file contains one test per public behaviour of the class:
 * <ul>
 *   <li>construction with a {@code Function}</li>
 *   <li>construction with a {@code Map}</li>
 *   <li>the {@code getValue} method covering all logical branches</li>
 * </ul>
 *
 * <p>Only the public API shown in the prompt is used; no external mocking
 * frameworks are employed.  A tiny concrete implementation of
 * {@link ConfigSourceInterceptorContext} is provided inside the test to
 * supply deterministic {@link ConfigValue} objects.</p>
 */
public class FallbackConfigSourceInterceptorTest {

    /**
     * Simple {@link ConfigSourceInterceptorContext} implementation used
     * by the tests.  It stores a map of {@code name → ConfigValue} and
     * returns the corresponding value when {@code proceed(name)} is called.
     * {@code restart(name)} behaves the same way because the interceptor
     * under test never calls it.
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
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }
    }

    /**
     * Helper to create a {@link ConfigValue} with the supplied name,
     * value and source ordinal.  All other fields are left at their
     * defaults – they are irrelevant for the comparison performed by
     * {@link ConfigValue#CONFIG_SOURCE_COMPARATOR}.
     */
    private static ConfigValue cv(String name, String value, int sourceOrdinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(sourceOrdinal)
                .build();
    }

    // -----------------------------------------------------------------
    // Constructor tests
    // -----------------------------------------------------------------

    @Test
    public void constructor_withFunction_shouldStoreMapping() {
        Function<String, String> fn = s -> s + ".mapped";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(fn);
        // The protected getter is accessible because the test class is in the same package
        assertThat(interceptor.getMapping().apply("test"), is("test.mapped"));
    }

    @Test
    public void constructor_withMap_shouldStoreMapping() {
        Map<String, String> map = Collections.singletonMap("key", "fallback");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);
        assertThat(interceptor.getMapping().apply("key"), is("fallback"));
        // non‑present key → returns the original key (default behaviour of the map‑based ctor)
        assertThat(interceptor.getMapping().apply("unknown"), is("unknown"));
    }

    // -----------------------------------------------------------------
    // getValue tests – each logical branch is exercised
    // -----------------------------------------------------------------

    /**
     * When the mapping resolves to the same name, the interceptor must
     * return the value obtained from the original name unchanged.
     */
    @Test
    public void getValue_sameMapping_returnsOriginalValue() {
        Function<String, String> identity = Function.identity();
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(identity);

        ConfigValue original = cv("prop", "original", 100);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("prop", original));

        ConfigValue result = interceptor.getValue(ctx, "prop");
        assertThat(result, sameInstance(original));
    }

    /**
     * Same‑name mapping but the original value is {@code null}.
     * The interceptor must simply propagate {@code null}.
     */
    @Test
    public void getValue_sameMapping_originalNull_returnsNull() {
        Function<String, String> identity = Function.identity();
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(identity);

        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "missing");
        assertNull(result);
    }

    /**
     * Both primary and fallback values are present and the primary has a
     * higher source ordinal → it must win.
     */
    @Test
    public void getValue_bothPresent_primaryHigherOrdinal_winsPrimary() {
        Map<String, String> map = Collections.singletonMap("a", "b");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue primary = cv("a", "primary", 200);
        ConfigValue fallback = cv("b", "fallback", 100);
        SimpleContext ctx = new SimpleContext(Map.of("a", primary, "b", fallback));

        ConfigValue result = interceptor.getValue(ctx, "a");
        assertThat(result, sameInstance(primary));
    }

    /**
     * Both primary and fallback values are present but the fallback has a
     * higher source ordinal → the fallback value must be returned with the
     * original property name.
     */
    @Test
    public void getValue_bothPresent_fallbackHigherOrdinal_winsFallbackWithRenamed() {
        Map<String, String> map = Collections.singletonMap("a", "b");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue primary = cv("a", "primary", 100);
        ConfigValue fallback = cv("b", "fallback", 300);
        SimpleContext ctx = new SimpleContext(Map.of("a", primary, "b", fallback));

        ConfigValue result = interceptor.getValue(ctx, "a");
        // The returned instance must be the fallback but with its name changed to "a"
        ConfigValue expected = fallback.withName("a");
        assertThat(result, is(expected));
        // Ensure the original fallback instance is unchanged
        assertThat(fallback.getName(), is("b"));
    }

    /**
     * Primary value is {@code null} while fallback is present → the
     * fallback (renamed) must be returned.
     */
    @Test
    public void getValue_primaryNull_fallbackPresent_returnsFallbackRenamed() {
        Map<String, String> map = Collections.singletonMap("x", "y");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue fallback = cv("y", "fallback", 150);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("y", fallback));

        ConfigValue result = interceptor.getValue(ctx, "x");
        assertThat(result, is(fallback.withName("x")));
    }

    /**
     * Fallback value is {@code null} while primary is present → the primary
     * must be returned unchanged.
     */
    @Test
    public void getValue_fallbackNull_primaryPresent_returnsPrimary() {
        Map<String, String> map = Collections.singletonMap("p", "q");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue primary = cv("p", "primary", 123);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("p", primary));

        ConfigValue result = interceptor.getValue(ctx, "p");
        assertThat(result, sameInstance(primary));
    }

    /**
     * Both primary and fallback are {@code null} → the interceptor must
     * return {@code null}.
     */
    @Test
    public void getValue_bothNull_returnsNull() {
        Map<String, String> map = Collections.singletonMap("alpha", "beta");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "alpha");
        assertNull(result);
    }
}
