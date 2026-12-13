package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Function;

import org.junit.Test;

/**
 * JUnit‑4 test suite for {@link FallbackConfigSourceInterceptor}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction via {@code Function<String,String>} and {@code Map<String,String>}</li>
 *   <li>Basic behaviour of {@code getValue}</li>
 *   <li>Edge cases such as null/absent values and ordinal comparison</li>
 * </ul>
 */
public class FallbackConfigSourceInterceptorTest {

    /* --------------------------------------------------------------------- */
    /* Helper implementation of ConfigSourceInterceptorContext for testing. */
    /* --------------------------------------------------------------------- */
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
            // For the purposes of these tests restart behaves the same as proceed.
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /* --------------------------------------------------------------------- */
    /* Utility to create ConfigValue instances with the required fields.   */
    /* --------------------------------------------------------------------- */
    private ConfigValue configValue(String name, String value, int sourceOrdinal) {
        // The builder API is not fully described, but the public methods listed
        // allow us to set name, value and source ordinal.  The builder returns a
        // ConfigValue instance via build().
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(sourceOrdinal)
                .build();
    }

    /* --------------------------------------------------------------------- */
    /* 1. Constructor tests */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructorWithFunction_shouldStoreMapping() {
        Function<String, String> identity = Function.identity();
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(identity);
        assertEquals("myKey", interceptor.getMapping().apply("myKey"));
    }

    @Test
    public void constructorWithMap_shouldStoreMapping() {
        Map<String, String> map = new HashMap<>();
        map.put("foo", "bar");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);
        assertEquals("bar", interceptor.getMapping().apply("foo"));
        // unmapped key should return null (default Map behaviour)
        assertNull(interceptor.getMapping().apply("unknown"));
    }

    /* --------------------------------------------------------------------- */
    /* 2. Basic getValue behaviour */
    /* --------------------------------------------------------------------- */

    @Test
    public void getValue_whenMappingIsIdentity_returnsOriginalValue() {
        // identity mapping – name == map
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(Function.identity());

        ConfigValue original = configValue("my.prop", "original", 100);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("my.prop", original));

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame("When mapping returns the same name the original value must be returned", original, result);
    }

    @Test
    public void getValue_whenOriginalHigherOrdinal_returnsOriginal() {
        // mapping points to a fallback with a *lower* ordinal
        Function<String, String> mapping = name -> "fallback.prop";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue original = configValue("main.prop", "high", 300);
        ConfigValue fallback = configValue("fallback.prop", "low", 100);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("main.prop", original);
        map.put("fallback.prop", fallback);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "main.prop");
        assertSame("Higher ordinal (original) must win", original, result);
    }

    @Test
    public void getValue_whenFallbackHigherOrdinal_returnsFallback() {
        // mapping points to a fallback with a *higher* ordinal
        Function<String, String> mapping = name -> "fallback.prop";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue original = configValue("main.prop", "low", 100);
        ConfigValue fallback = configValue("fallback.prop", "high", 300);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("main.prop", original);
        map.put("fallback.prop", fallback);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "main.prop");
        assertSame("Higher ordinal (fallback) must win", fallback, result);
    }

    @Test
    public void getValue_whenOriginalIsNull_returnsFallback() {
        // original value missing, fallback present
        Function<String, String> mapping = name -> "fallback.prop";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue fallback = configValue("fallback.prop", "only", 200);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("fallback.prop", fallback));

        ConfigValue result = interceptor.getValue(ctx, "missing.prop");
        assertSame("When original is null, fallback should be returned", fallback, result);
    }

    @Test
    public void getValue_whenFallbackIsNull_returnsOriginal() {
        // fallback missing, original present
        Function<String, String> mapping = name -> "nonexistent.prop";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue original = configValue("present.prop", "only", 150);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("present.prop", original));

        ConfigValue result = interceptor.getValue(ctx, "present.prop");
        assertSame("When fallback is null, original should be returned", original, result);
    }

    @Test
    public void getValue_whenBothAreNull_returnsNull() {
        // neither original nor fallback exist
        Function<String, String> mapping = name -> "nowhere.prop";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "nothing.prop");
        assertNull("Both values null → result must be null", result);
    }

    /* --------------------------------------------------------------------- */
    /* 3. Edge‑case tests */
    /* --------------------------------------------------------------------- */

    @Test
    public void getValue_whenMappingReturnsNull_proceedsWithNullName() {
        // Mapping returns null; context.proceed(null) should simply return null
        // (our SimpleContext treats null as a normal key – it will return null)
        Function<String, String> mapping = name -> null;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue original = configValue("some.prop", "value", 100);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("some.prop", original));

        ConfigValue result = interceptor.getValue(ctx, "some.prop");
        // original is present, fallback (null) is absent → original must be returned
        assertSame("Null mapping should not affect original value", original, result);
    }

    @Test
    public void getValue_whenMappingIsIdentity_andOriginalIsNull_returnsNull() {
        // Identity mapping but the original value does not exist
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(Function.identity());

        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "missing.prop");
        assertNull("Identity mapping with missing original must return null", result);
    }
}
