package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.function.Function;

/**
 * Unit tests for {@link RelocateConfigSourceInterceptor}.
 */
public class RelocateConfigSourceInterceptorTest {

    /**
     * Simple {@link ConfigSourceInterceptorContext} implementation that returns
     * predefined {@link ConfigValue}s based on the supplied name.
     */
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
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Helper to create a ConfigValue with the given properties. */
    private static ConfigValue cv(String name, String value, int ordinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(ordinal)
                .build();
    }

    /** 1. Identity mapping – the interceptor should return the value unchanged. */
    @Test
    public void testIdentityMappingReturnsOriginalValue() {
        Function<String, String> identity = s -> s;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(identity);

        ConfigValue original = cv("my.key", "original", 100);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("my.key", original));

        ConfigValue result = interceptor.getValue(ctx, "my.key");
        assertSame("When mapping is identity, the original ConfigValue must be returned", original, result);
    }

    /** 2. Mapping changes name, both values present, relocateValue has higher ordinal. */
    @Test
    public void testRelocatedHigherOrdinalWins() {
        Function<String, String> mapping = s -> "relocated." + s;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocate = cv("relocated.test.key", "relocated", 200); // higher ordinal
        ConfigValue original = cv("test.key", "original", 100);

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("relocated.test.key", relocate);
        map.put("test.key", original);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "test.key");
        assertSame("Higher‑ordinal relocated value must win", relocate, result);
    }

    /** 3. Mapping changes name, both values present, original value has higher ordinal. */
    @Test
    public void testOriginalHigherOrdinalWinsButIsRenamed() {
        Function<String, String> mapping = s -> "relocated." + s;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocate = cv("relocated.test.key", "relocated", 100);
        ConfigValue original = cv("test.key", "original", 200); // higher ordinal

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("relocated.test.key", relocate);
        map.put("test.key", original);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "test.key");
        assertNotNull(result);
        // The returned value must be the original one but with the *relocated* name
        assertEquals("relocated.test.key", result.getName());
        assertEquals("original", result.getValue());
    }

    /** 4. Only relocated value is present (original is null). */
    @Test
    public void testOnlyRelocatedValuePresent() {
        Function<String, String> mapping = s -> "relocated." + s;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocate = cv("relocated.only", "onlyRelocated", 150);
        Map<String, ConfigValue> values = Collections.singletonMap("relocated.only", relocate);
        SimpleContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "only");
        assertSame("When only relocated value exists, it must be returned unchanged", relocate, result);
    }

    /** 5. Only original value is present (relocated is null). */
    @Test
    public void testOnlyOriginalValuePresent() {
        Function<String, String> mapping = s -> "relocated." + s;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue original = cv("only", "onlyOriginal", 120);
        Map<String, ConfigValue> values = Collections.singletonMap("only", original);
        SimpleContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "only");
        assertNotNull(result);
        // The result should be the original value but renamed to the mapped name
        assertEquals("relocated.only", result.getName());
        assertEquals("onlyOriginal", result.getValue());
    }

    /** 6. Neither relocated nor original value exists – should return null. */
    @Test
    public void testBothValuesMissingReturnsNull() {
        Function<String, String> mapping = s -> "relocated." + s;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "nonexistent");
        assertNull("When both values are missing, null must be returned", result);
    }

    /** 7. Mapping function returns null – interceptor must handle it gracefully. */
    @Test
    public void testMappingReturnsNullHandledGracefully() {
        Function<String, String> mapping = s -> null; // deliberately returns null
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue original = cv("some.key", "value", 100);
        Map<String, ConfigValue> values = Collections.singletonMap("some.key", original);
        SimpleContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "some.key");
        // relocateValue will be null (proceed(null) yields null), original is present,
        // so result should be original.withName(null) – name becomes null.
        assertNotNull(result);
        assertNull("When mapping returns null, the resulting ConfigValue name should be null", result.getName());
        assertEquals("value", result.getValue());
    }

    /** 8. Constructor that receives a Map of mappings works as expected. */
    @Test
    public void testMapBasedConstructor() {
        Map<String, String> map = new HashMap<>();
        map.put("alpha", "beta");
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(map);

        ConfigValue betaVal = cv("beta", "betaValue", 110);
        ConfigValue alphaVal = cv("alpha", "alphaValue", 90);
        Map<String, ConfigValue> values = new HashMap<>();
        values.put("beta", betaVal);
        values.put("alpha", alphaVal);
        SimpleContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "alpha");
        // Both values exist, beta has higher ordinal → should be returned unchanged
        assertSame(betaVal, result);
    }

    /** 9. When the mapped name equals the original name, the interceptor must not rename. */
    @Test
    public void testMappedEqualsOriginalNoRenaming() {
        // Mapping that returns the same string for a specific key
        Function<String, String> mapping = s -> "same";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue same = cv("same", "sameValue", 100);
        Map<String, ConfigValue> values = Collections.singletonMap("same", same);
        SimpleContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "same");
        assertSame("When name equals mapped name, value must be returned directly", same, result);
    }
}
