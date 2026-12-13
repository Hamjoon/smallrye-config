package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Collections;
import java.util.function.Function;

import org.junit.Test;

/**
 * Unit tests for {@link FallbackConfigSourceInterceptor}.
 *
 * The tests verify the behaviour of {@code getValue} under the following scenarios:
 *
 * <ul>
 *   <li>Mapping returns the same name – the original {@link ConfigValue} is returned.</li>
 *   <li>Mapping returns a different name and both the original and the fallback are present – the value
 *       coming from the higher‑ordinal source wins.</li>
 *   <li>Mapping returns a different name and only one of the two values is present – the present value is returned.</li>
 * </ul>
 *
 * A tiny in‑memory implementation of {@link ConfigSourceInterceptorContext} is used instead of mocks,
 * because the exercise forbids mocking or subclassing library abstractions.
 */
public class FallbackConfigSourceInterceptorTest {

    /** Simple {@link ConfigSourceInterceptorContext} that looks up values in a supplied map. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;
        private final StringBuilder callLog = new StringBuilder();

        SimpleContext(Map<String, ConfigValue> values) {
            this.values = values != null ? values : Collections.emptyMap();
        }

        @Override
        public ConfigValue proceed(String name) {
            // record the call order – useful for assertions in the identity‑mapping test
            callLog.append(name).append(';');
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // not used in these tests
            throw new UnsupportedOperationException("restart not implemented in SimpleContext");
        }

        @Override
        public Iterator<String> iterateNames() {
            // not needed for the current test suite
            return Collections.emptyIterator();
        }

        /** Returns the raw log of names passed to {@code proceed}. */
        String getCallLog() {
            return callLog.toString();
        }
    }

    /** Helper to create a {@link ConfigValue} with the given name, value and source ordinal. */
    private static ConfigValue cv(String name, String value, int ordinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(ordinal)
                .build();
    }

    @Test
    public void testIdentityMappingReturnsOriginalValue() {
        // mapping that returns the same name (identity)
        Function<String, String> identity = Function.identity();

        // original value for "my.prop"
        ConfigValue original = cv("my.prop", "original", 200);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("my.prop", original);

        SimpleContext ctx = new SimpleContext(map);
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(identity);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        assertSame("When mapping returns the same name the original ConfigValue must be returned", original, result);
        // only one call to proceed() should have been made (the original name)
        assertThat(ctx.getCallLog(), is("my.prop;"));
    }

    @Test
    public void testFallbackHigherOrdinalWins() {
        // mapping that changes "primary" -> "fallback"
        Function<String, String> mapping = name -> "fallback";

        ConfigValue primary = cv("primary", "low", 100);   // lower ordinal
        ConfigValue fallback = cv("fallback", "high", 300); // higher ordinal

        Map<String, ConfigValue> values = new HashMap<>();
        values.put("primary", primary);
        values.put("fallback", fallback);

        SimpleContext ctx = new SimpleContext(values);
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue result = interceptor.getValue(ctx, "primary");

        // fallback has higher ordinal, therefore it should be chosen
        assertSame("Fallback with higher ordinal must win", fallback, result);
    }

    @Test
    public void testPrimaryHigherOrdinalWins() {
        // mapping that changes "primary" -> "fallback"
        Function<String, String> mapping = name -> "fallback";

        ConfigValue primary = cv("primary", "high", 500);   // higher ordinal
        ConfigValue fallback = cv("fallback", "low", 100);   // lower ordinal

        Map<String, ConfigValue> values = new HashMap<>();
        values.put("primary", primary);
        values.put("fallback", fallback);

        SimpleContext ctx = new SimpleContext(values);
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue result = interceptor.getValue(ctx, "primary");

        // primary has higher ordinal, therefore it should be chosen
        assertSame("Primary with higher ordinal must win", primary, result);
    }

    @Test
    public void testOnlyPrimaryPresent() {
        // mapping that changes "onlyPrimary" -> "missingFallback"
        Function<String, String> mapping = name -> "missingFallback";

        ConfigValue primary = cv("onlyPrimary", "present", 250);

        Map<String, ConfigValue> values = new HashMap<>();
        values.put("onlyPrimary", primary);
        // note: no entry for "missingFallback"

        SimpleContext ctx = new SimpleContext(values);
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue result = interceptor.getValue(ctx, "onlyPrimary");

        // only the primary value exists – it must be returned
        assertSame("When only the primary value exists it must be returned", primary, result);
    }

    @Test
    public void testOnlyFallbackPresent() {
        // mapping that changes "missingPrimary" -> "fallbackOnly"
        Function<String, String> mapping = name -> "fallbackOnly";

        ConfigValue fallback = cv("fallbackOnly", "onlyFallback", 400);

        Map<String, ConfigValue> values = new HashMap<>();
        // note: no entry for "missingPrimary"
        values.put("fallbackOnly", fallback);

        SimpleContext ctx = new SimpleContext(values);
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue result = interceptor.getValue(ctx, "missingPrimary");

        // only the fallback value exists – it must be returned
        assertSame("When only the fallback value exists it must be returned", fallback, result);
    }

    @Test
    public void testBothValuesNullReturnsNull() {
        // mapping that changes "none" -> "alsoNone"
        Function<String, String> mapping = name -> "alsoNone";

        // No entries at all – both proceed() calls will return null
        SimpleContext ctx = new SimpleContext(Collections.emptyMap());
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue result = interceptor.getValue(ctx, "none");

        assertNull("When both primary and fallback are null the result must be null", result);
    }

    @Test
    public void testConstructorWithMapWorks() {
        // Build a mapping map: "a" -> "b", "b" -> "b" (identity for "b")
        Map<String, String> map = new HashMap<>();
        map.put("a", "b");
        map.put("b", "b");

        // Use the map‑based constructor
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        // Prepare values for both keys
        ConfigValue aVal = cv("a", "valA", 100);
        ConfigValue bVal = cv("b", "valB", 200);

        Map<String, ConfigValue> values = new HashMap<>();
        values.put("a", aVal);
        values.put("b", bVal);

        SimpleContext ctx = new SimpleContext(values);

        // "a" maps to "b" – b has higher ordinal, so b should be returned
        ConfigValue result = interceptor.getValue(ctx, "a");
        assertSame(bVal, result);

        // "b" maps to itself – original value must be returned
        ConfigValue resultB = interceptor.getValue(ctx, "b");
        assertSame(bVal, resultB);
    }
}
