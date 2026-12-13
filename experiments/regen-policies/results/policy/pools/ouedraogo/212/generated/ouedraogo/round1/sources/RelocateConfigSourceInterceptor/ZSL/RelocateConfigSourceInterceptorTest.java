package io.smallrye.config;

import io.smallrye.config.RelocateConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue.ConfigValueBuilder;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Function;

import static org.junit.Assert.*;

public class RelocateConfigSourceInterceptorTest {

    /** Simple concrete implementation of {@link ConfigSourceInterceptorContext} used only for the tests. */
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
            // Not used by RelocateConfigSourceInterceptor – delegate to proceed
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Helper to create a {@link ConfigValue} with the given name, value and source ordinal. */
    private static ConfigValue cv(String name, String value, int sourceOrdinal) {
        ConfigValueBuilder builder = ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(sourceOrdinal);
        return builder.build();
    }

    @Test
    public void testGetValue_NoRelocation_ReturnsOriginal() {
        // mapping that leaves the name unchanged
        Function<String, String> identity = Function.identity();
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(identity);

        ConfigValue original = cv("my.prop", "original", 100);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("my.prop", original));

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame("When no relocation occurs the original ConfigValue must be returned", original, result);
    }

    @Test
    public void testGetValue_RelocationHigherOrdinal_ReturnsRelocated() {
        // map "a" -> "b"
        Map<String, String> map = Collections.singletonMap("a", "b");
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(map);

        ConfigValue relocated = cv("b", "relocated", 300); // higher ordinal
        ConfigValue original   = cv("a", "original",   100);
        SimpleContext ctx = new SimpleContext(Map.of(
                "b", relocated,
                "a", original));

        ConfigValue result = interceptor.getValue(ctx, "a");
        // relocated has higher ordinal, should be returned unchanged
        assertSame(relocated, result);
    }

    @Test
    public void testGetValue_RelocationLowerOrdinal_ReturnsOriginalWithMappedName() {
        // map "a" -> "b"
        Function<String, String> fn = name -> "a".equals(name) ? "b" : name;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(fn);

        ConfigValue relocated = cv("b", "relocated", 50);  // lower ordinal
        ConfigValue original   = cv("a", "original",   200); // higher ordinal
        SimpleContext ctx = new SimpleContext(Map.of(
                "b", relocated,
                "a", original));

        ConfigValue result = interceptor.getValue(ctx, "a");
        // original wins, but its name must be changed to the mapped name ("b")
        ConfigValue expected = original.withName("b");
        assertEquals("When original wins its name must be changed to the mapped name", expected, result);
    }

    @Test
    public void testGetValue_RelocatedNull_OriginalPresent_ReturnsOriginalWithMappedName() {
        // map "x" -> "y"
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(name -> "x".equals(name) ? "y" : name);

        ConfigValue original = cv("x", "orig", 150);
        // No entry for "y" → relocated value is null
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("x", original));

        ConfigValue result = interceptor.getValue(ctx, "x");
        ConfigValue expected = original.withName("y");
        assertEquals("When relocated value is null the original (renamed) must be returned", expected, result);
    }

    @Test
    public void testGetValue_OriginalNull_RelocatedPresent_ReturnsRelocated() {
        // map "p" -> "q"
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(name -> "p".equals(name) ? "q" : name);

        ConfigValue relocated = cv("q", "relocated", 400);
        // No entry for "p" → original value is null
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("q", relocated));

        ConfigValue result = interceptor.getValue(ctx, "p");
        assertSame("When original value is null the relocated value must be returned", relocated, result);
    }

    @Test
    public void testGetValue_BothNull_ReturnsNull() {
        // map "foo" -> "bar"
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(name -> "foo".equals(name) ? "bar" : name);

        // No values at all in the context
        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "foo");
        assertNull("When both values are null the result must be null", result);
    }

    @Test
    public void testConstructor_WithFunctionAndMapBehaveIdentically() {
        // Function version
        Function<String, String> fn = s -> s.equals("k1") ? "k2" : s;
        RelocateConfigSourceInterceptor byFn = new RelocateConfigSourceInterceptor(fn);

        // Map version
        Map<String, String> map = Collections.singletonMap("k1", "k2");
        RelocateConfigSourceInterceptor byMap = new RelocateConfigSourceInterceptor(map);

        ConfigValue v1 = cv("k2", "v1", 10);
        ConfigValue v2 = cv("k1", "v2", 20);
        SimpleContext ctx = new SimpleContext(Map.of(
                "k2", v1,
                "k1", v2));

        ConfigValue resultFn = byFn.getValue(ctx, "k1");
        ConfigValue resultMap = byMap.getValue(ctx, "k1");

        // Both should resolve to the same ConfigValue according to the same mapping logic
        assertEquals("Both constructors must produce equivalent behaviour", resultFn, resultMap);
    }
}
