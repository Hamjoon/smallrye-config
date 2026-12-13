package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import org.junit.Test;

/**
 * Tests for {@link RelocateConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 * The tests cover all logical branches:
 * <ul>
 *   <li>identity mapping (name == mapped name)</li>
 *   <li>both relocated and original values present – relocated wins</li>
 *   <li>both relocated and original values present – original wins</li>
 *   <li>only relocated value present</li>
 *   <li>only original value present</li>
 *   <li>neither value present</li>
 * </ul>
 */
public class RelocateConfigSourceInterceptorTest {

    /** Simple {@link ConfigSourceInterceptorContext} implementation that returns
     *  predefined {@link ConfigValue}s for a given name. */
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
            // Not used in these tests
            throw new UnsupportedOperationException("restart not needed");
        }

        @Override
        public java.util.Iterator<String> iterateNames() {
            // Not needed for the current test suite
            return java.util.Collections.emptyIterator();
        }
    }

    /** Helper to build a {@link ConfigValue} with the required fields. */
    private static ConfigValue cv(String name, String value, int sourceOrdinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(sourceOrdinal)
                .build();
    }

    @Test
    public void identityMappingReturnsRelocatedValueDirectly() {
        // Mapping function returns the same name (identity)
        Function<String, String> identity = Function.identity();
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(identity);

        ConfigValue original = cv("foo", "bar", 200);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("foo", original); // proceed("foo") should return this value
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "foo");

        // Because the mapping is identity, the interceptor must return the value from
        // context.proceed(name) without any name transformation.
        assertSame("Result should be the same instance returned by proceed(name)", original, result);
        assertEquals("foo", result.getName());
        assertEquals("bar", result.getValue());
    }

    @Test
    public void relocatedValueHigherOrdinalWins() {
        // Mapping adds a prefix "relocated."
        Function<String, String> mapping = name -> "relocated." + name;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocated = cv("relocated.key", "relocatedValue", 500); // higher ordinal
        ConfigValue original   = cv("key", "originalValue", 100);          // lower ordinal

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("relocated.key", relocated);
        map.put("key", original);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "key");

        // Since relocated value has a higher source ordinal, it should be returned unchanged.
        assertSame("Relocated value with higher ordinal must be returned directly", relocated, result);
        assertEquals("relocated.key", result.getName());
    }

    @Test
    public void originalValueHigherOrdinalWinsAndNameIsRelocated() {
        // Mapping adds a prefix "relocated."
        Function<String, String> mapping = name -> "relocated." + name;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocated = cv("relocated.key", "relocatedValue", 100); // lower ordinal
        ConfigValue original   = cv("key", "originalValue", 500);          // higher ordinal

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("relocated.key", relocated);
        map.put("key", original);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "key");

        // The original value wins the comparator, but the interceptor must rename it
        // to the mapped name before returning.
        assertNotSame("Result must be a new instance (original with renamed key)", original, result);
        assertEquals("Result name must be the relocated name", "relocated.key", result.getName());
        assertEquals("Result value must be the original value", "originalValue", result.getValue());
    }

    @Test
    public void onlyRelocatedValuePresentIsReturned() {
        Function<String, String> mapping = name -> "relocated." + name;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocated = cv("relocated.only", "onlyRelocated", 300);

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("relocated.only", relocated);
        // No entry for the original name
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "only");

        // relocateValue is non‑null, configValue is null → relocated value returned unchanged.
        assertSame(relocated, result);
        assertEquals("relocated.only", result.getName());
    }

    @Test
    public void onlyOriginalValuePresentIsReturnedWithRelocatedName() {
        Function<String, String> mapping = name -> "relocated." + name;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue original = cv("only", "onlyOriginal", 400);

        Map<String, ConfigValue> map = new HashMap<>();
        // No entry for the relocated name
        map.put("only", original);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "only");

        // relocateValue is null, configValue is non‑null → configValue.withName(map) returned.
        assertNotSame(original, result);
        assertEquals("relocated.only", result.getName());
        assertEquals("onlyOriginal", result.getValue());
    }

    @Test
    public void bothValuesAbsentReturnsNull() {
        Function<String, String> mapping = name -> "relocated." + name;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        // Empty context – no values for any name.
        SimpleContext ctx = new SimpleContext(new HashMap<>());

        ConfigValue result = interceptor.getValue(ctx, "missing");

        assertNull("When both relocated and original values are null, the result must be null", result);
    }
}
