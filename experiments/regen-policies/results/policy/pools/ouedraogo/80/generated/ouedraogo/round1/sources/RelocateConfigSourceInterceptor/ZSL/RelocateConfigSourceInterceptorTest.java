package io.smallrye.config;

import io.smallrye.config.RelocateConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Collections;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RelocateConfigSourceInterceptorTest {

    /** Simple in‑memory implementation of {@link ConfigSourceInterceptorContext}. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;

        SimpleContext(Map<String, ConfigValue> values) {
            this.values = new HashMap<>(values);
        }

        @Override
        public ConfigValue proceed(String name) {
            // Return the value associated with the given name (or null if absent)
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not needed for these tests – delegate to proceed
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.unmodifiableSet(values.keySet()).iterator();
        }
    }

    /** Helper to build a {@link ConfigValue} with the supplied name and ordinal. */
    private static ConfigValue cv(String name, String value, int ordinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(ordinal)
                .build();
    }

    @Test
    public void identityMappingReturnsRelocatedValueDirectly() {
        // mapping that returns the same name
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(name -> name);

        ConfigValue expected = cv("my.prop", "123", 100);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("my.prop", expected);

        ConfigSourceInterceptorContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        assertSame("When mapping is identity the returned value must be the one from the relocated lookup",
                expected, result);
    }

    @Test
    public void relocateValueHasHigherOrdinalIsReturned() {
        // mapping changes the name
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(name -> "relocated." + name);

        ConfigValue relocate = cv("relocated.my.prop", "relocated", 200); // higher ordinal
        ConfigValue original = cv("my.prop", "original", 100);

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("relocated.my.prop", relocate);
        map.put("my.prop", original);

        ConfigSourceInterceptorContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        // Since relocate has higher ordinal, it should be returned unchanged
        assertSame(relocate, result);
    }

    @Test
    public void originalValueHasHigherOrdinalIsReturnedWithRelocatedName() {
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(name -> "relocated." + name);

        ConfigValue relocate = cv("relocated.my.prop", "relocated", 100); // lower ordinal
        ConfigValue original = cv("my.prop", "original", 200); // higher ordinal

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("relocated.my.prop", relocate);
        map.put("my.prop", original);

        ConfigSourceInterceptorContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        // The original value should win, but its name must be changed to the relocated name
        assertNotNull(result);
        assertEquals("relocated.my.prop", result.getName());
        assertEquals(original.getValue(), result.getValue());
        // The other properties (ordinal, source name, etc.) should stay the same as the original
        assertEquals(original.getConfigSourceOrdinal(), result.getConfigSourceOrdinal());
    }

    @Test
    public void onlyRelocatedValuePresentIsReturned() {
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(name -> "relocated." + name);

        ConfigValue relocate = cv("relocated.only", "only", 150);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("relocated.only", relocate);
        // No entry for the original name

        ConfigSourceInterceptorContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "only");

        assertSame(relocate, result);
    }

    @Test
    public void onlyOriginalValuePresentIsReturnedWithRelocatedName() {
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(name -> "relocated." + name);

        ConfigValue original = cv("only", "only", 150);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("only", original);
        // No entry for the relocated name

        ConfigSourceInterceptorContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "only");

        assertNotNull(result);
        assertEquals("relocated.only", result.getName());
        assertEquals(original.getValue(), result.getValue());
        assertEquals(original.getConfigSourceOrdinal(), result.getConfigSourceOrdinal());
    }

    @Test
    public void bothValuesMissingReturnsNull() {
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(name -> "relocated." + name);

        ConfigSourceInterceptorContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "missing");

        assertNull(result);
    }

    @Test
    public void mappingProvidedViaMapConstructorWorks() {
        Map<String, String> mapping = new HashMap<>();
        mapping.put("abc", "xyz");
        mapping.put("xyz", "abc"); // bidirectional for test

        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue cvXyz = cv("xyz", "valueXyz", 100);
        ConfigValue cvAbc = cv("abc", "valueAbc", 200);

        Map<String, ConfigValue> values = new HashMap<>();
        values.put("xyz", cvXyz);
        values.put("abc", cvAbc);

        ConfigSourceInterceptorContext ctx = new SimpleContext(values);

        // Request "abc" – mapping sends it to "xyz"
        ConfigValue result = interceptor.getValue(ctx, "abc");

        // "abc" has higher ordinal, so it should win but be renamed to "xyz"
        assertNotNull(result);
        assertEquals("xyz", result.getName());
        assertEquals(cvAbc.getValue(), result.getValue());
        assertEquals(cvAbc.getConfigSourceOrdinal(), result.getConfigSourceOrdinal());
    }
}
