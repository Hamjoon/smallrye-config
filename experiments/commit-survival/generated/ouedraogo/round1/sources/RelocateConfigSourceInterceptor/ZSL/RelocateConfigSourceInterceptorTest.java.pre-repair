package io.smallrye.config;

import io.smallrye.config.RelocateConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;

import java.util.*;
import java.util.function.Function;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class RelocateConfigSourceInterceptorTest {

    /** Simple in‑memory implementation of {@link ConfigSourceInterceptorContext}. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;
        private final List<String> proceededNames = new ArrayList<>();

        SimpleContext(Map<String, ConfigValue> values) {
            this.values = new HashMap<>(values);
        }

        @Override
        public ConfigValue proceed(String name) {
            proceededNames.add(name);
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // not used in the tests
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }

        /** Returns the ordered list of names that have been passed to {@link #proceed(String)}. */
        List<String> getProceededNames() {
            return proceededNames;
        }
    }

    private static ConfigValue cv(String name, String value, int sourceOrdinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceName("source-" + sourceOrdinal)
                .withConfigSourceOrdinal(sourceOrdinal)
                .withConfigSourcePosition(0)
                .build();
    }

    @Test
    public void testIdentityMappingReturnsOriginalValue() {
        // mapping that returns the same name (identity)
        Function<String, String> identity = Function.identity();
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(identity);

        ConfigValue original = cv("my.prop", "original", 100);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("my.prop", original));

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        assertSame("Result must be the original ConfigValue", original, result);
        // Only one call to proceed should have been made (the identity branch)
        assertThat(ctx.getProceededNames(), contains("my.prop"));
    }

    @Test
    public void testDifferentMappingHigherOrdinalPreferred() {
        // mapping "my.prop" -> "my.relocated"
        Function<String, String> mapping = name -> "my.relocated";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocate = cv("my.relocated", "relocated", 300); // higher ordinal
        ConfigValue original = cv("my.prop", "original", 100);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("my.relocated", relocate);
        map.put("my.prop", original);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        assertSame("Higher ordinal (relocated) must win", relocate, result);
        // Two calls: one for relocated name, one for original name
        assertThat(ctx.getProceededNames(), contains("my.relocated", "my.prop"));
    }

    @Test
    public void testDifferentMappingLowerOrdinalPreferred() {
        // mapping "my.prop" -> "my.relocated"
        Function<String, String> mapping = name -> "my.relocated";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocate = cv("my.relocated", "relocated", 50); // lower ordinal
        ConfigValue original = cv("my.prop", "original", 200);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("my.relocated", relocate);
        map.put("my.prop", original);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        assertSame("Higher ordinal (original) must win", original, result);
        assertThat(ctx.getProceededNames(), contains("my.relocated", "my.prop"));
    }

    @Test
    public void testNullRelocateValueFallsBackToOriginal() {
        Function<String, String> mapping = name -> "missing.relocated";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue original = cv("my.prop", "original", 150);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("my.prop", original);
        // note: no entry for "missing.relocated"
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        assertSame("When relocate value is null, original must be returned", original, result);
        assertThat(ctx.getProceededNames(), contains("missing.relocated", "my.prop"));
    }

    @Test
    public void testNullOriginalValueFallsBackToRelocated() {
        Function<String, String> mapping = name -> "my.relocated";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocate = cv("my.relocated", "relocated", 120);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("my.relocated", relocate);
        // no entry for "my.prop"
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        assertSame("When original value is null, relocated must be returned", relocate, result);
        assertThat(ctx.getProceededNames(), contains("my.relocated", "my.prop"));
    }

    @Test
    public void testBothValuesNullReturnsNull() {
        Function<String, String> mapping = name -> "non.existent";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        assertNull("Both values null should yield null", result);
        assertThat(ctx.getProceededNames(), contains("non.existent", "my.prop"));
    }

    @Test
    public void testConstructorWithMapCreatesCorrectMapping() {
        Map<String, String> map = new HashMap<>();
        map.put("a", "b");
        map.put("c", "c"); // identity entry
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(map);

        // a -> b (different)
        ConfigValue bVal = cv("b", "valueB", 200);
        ConfigValue aVal = cv("a", "valueA", 100);
        SimpleContext ctx = new SimpleContext(new HashMap<String, ConfigValue>() {{
            put("b", bVal);
            put("a", aVal);
        }});
        ConfigValue resultAB = interceptor.getValue(ctx, "a");
        // b has higher ordinal, should win
        assertSame(bVal, resultAB);
        assertThat(ctx.getProceededNames(), contains("b", "a"));

        // reset context for identity case
        ctx = new SimpleContext(Collections.singletonMap("c", cv("c", "valueC", 300)));
        ConfigValue resultC = interceptor.getValue(ctx, "c");
        assertEquals("valueC", resultC.getValue());
        // only one proceed call because identity mapping short‑circuits
        assertThat(ctx.getProceededNames(), contains("c"));
    }
}
