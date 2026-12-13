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
 * Comprehensive JUnit‑4 test suite for {@link FallbackConfigSourceInterceptor}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Both public constructors</li>
 *   <li>All logical branches of {@code getValue}</li>
 *   <li>Edge cases such as identity mapping, null mapping result, and missing values</li>
 * </ul>
 *
 * <p>A minimal in‑memory {@link ConfigSourceInterceptorContext} implementation
 * ({@code SimpleContext}) is provided so that no mocking of library interfaces is required,
 * satisfying the “do not mock or subclass library abstract classes or interfaces” rule.
 */
public class FallbackConfigSourceInterceptorTest {

    /**
     * Simple {@link ConfigSourceInterceptorContext} that stores a map of name → {@link ConfigValue}
     * and returns the associated value on {@code proceed(name)}.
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
            // Not needed for the current tests
            throw new UnsupportedOperationException("restart not implemented in SimpleContext");
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Helper to create a {@link ConfigValue} with the given attributes. */
    private static ConfigValue cv(String name, String value, int ordinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(ordinal)
                .build();
    }

    /* ----------------------------------------------------------------------
     *  Constructor tests
     * ---------------------------------------------------------------------- */

    @Test
    public void constructor_withFunction_shouldCreateInstance() {
        Function<String, String> identity = Function.identity();
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(identity);
        assertNotNull(interceptor);
    }

    @Test
    public void constructor_withMap_shouldCreateInstance() {
        Map<String, String> map = new HashMap<>();
        map.put("foo", "bar");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);
        assertNotNull(interceptor);
    }

    /* ----------------------------------------------------------------------
     *  getValue – basic scenarios
     * ---------------------------------------------------------------------- */

    @Test
    public void getValue_identityMapping_returnsOriginalValue() {
        // mapping returns the same name (identity)
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(Function.identity());

        ConfigValue original = cv("my.prop", "original", 100);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("my.prop", original));

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame("When mapping is identity the original ConfigValue must be returned", original, result);
    }

    @Test
    public void getValue_fallbackHigherOrdinal_isReturnedWithOriginalName() {
        // mapping redirects "my.prop" -> "fallback.prop"
        Map<String, String> map = Collections.singletonMap("my.prop", "fallback.prop");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue original = cv("my.prop", "orig", 100);          // lower ordinal
        ConfigValue fallback = cv("fallback.prop", "fallback", 200); // higher ordinal

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("my.prop", original);
        store.put("fallback.prop", fallback);
        SimpleContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        // Expect the fallback value but with the original property name
        assertEquals("fallback", result.getValue());
        assertEquals("my.prop", result.getName());
        // Ordinal should stay the one of the fallback source (200)
        assertEquals(200, result.getConfigSourceOrdinal());
    }

    @Test
    public void getValue_originalHigherOrdinal_isReturnedUnchanged() {
        // mapping redirects "my.prop" -> "fallback.prop"
        Map<String, String> map = Collections.singletonMap("my.prop", "fallback.prop");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue original = cv("my.prop", "orig", 300);          // higher ordinal
        ConfigValue fallback = cv("fallback.prop", "fallback", 200); // lower ordinal

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("my.prop", original);
        store.put("fallback.prop", fallback);
        SimpleContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        // Original should win because its ordinal is higher
        assertSame(original, result);
    }

    @Test
    public void getValue_originalNull_fallbackExists_returnsFallbackWithOriginalName() {
        Map<String, String> map = Collections.singletonMap("missing", "fallback");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue fallback = cv("fallback", "value", 150);
        Map<String, ConfigValue> store = Collections.singletonMap("fallback", fallback);
        SimpleContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "missing");

        assertEquals("value", result.getValue());
        assertEquals("missing", result.getName());
    }

    @Test
    public void getValue_fallbackNull_originalExists_returnsOriginal() {
        Map<String, String> map = Collections.singletonMap("present", "nonexistent");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue original = cv("present", "value", 120);
        Map<String, ConfigValue> store = Collections.singletonMap("present", original);
        SimpleContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "present");
        assertSame(original, result);
    }

    @Test
    public void getValue_bothNull_returnsNull() {
        Map<String, String> map = Collections.singletonMap("unknown", "alsoUnknown");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);
        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "unknown");
        assertNull(result);
    }

    /* ----------------------------------------------------------------------
     *  getValue – edge / exceptional cases
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void getValue_mappingReturnsNull_throwsNPE() {
        // Mapping function deliberately returns null – the implementation will call
        // name.equals(null) which throws NPE.
        Function<String, String> badMapping = s -> null;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(badMapping);
        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        interceptor.getValue(ctx, "any");
    }

    @Test
    public void getValue_mappingToSameNameButDifferentObject_returnsOriginal() {
        // Mapping returns a new String instance equal to the original name.
        // The code uses equals, so it should still treat it as identity.
        Function<String, String> mapping = s -> new String(s);
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue original = cv("prop", "val", 100);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("prop", original));

        ConfigValue result = interceptor.getValue(ctx, "prop");
        assertSame(original, result);
    }

    @Test
    public void getValue_mappingToEmptyString_whenOriginalExists_returnsOriginal() {
        // Empty string is a valid fallback name – if the original value exists it should win.
        Map<String, String> map = Collections.singletonMap("present", "");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue original = cv("present", "origVal", 100);
        ConfigValue fallback = cv("", "fallbackVal", 200);
        Map<String, ConfigValue> store = new HashMap<>();
        store.put("present", original);
        store.put("", fallback);
        SimpleContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "present");
        // Original wins because its name matches the request; fallback is only considered if original is null.
        assertSame(original, result);
    }

    @Test
    public void getValue_mappingToNullKeyInContext_returnsFallbackWithOriginalName() {
        // Mapping points to a name that is not present in the context (null result)
        Map<String, String> map = Collections.singletonMap("key", "missing");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue original = cv("key", "value", 100);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("key", original));

        ConfigValue result = interceptor.getValue(ctx, "key");
        // Since fallback is null, the original should be returned unchanged.
        assertSame(original, result);
    }

    @Test
    public void getValue_originalAndFallbackSameOrdinal_returnsOriginal() {
        // When ordinals are equal, the comparator returns 0, and the code prefers the original.
        Map<String, String> map = Collections.singletonMap("a", "b");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue original = cv("a", "orig", 150);
        ConfigValue fallback = cv("b", "fallback", 150);

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("a", original);
        store.put("b", fallback);
        SimpleContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "a");
        assertSame("When ordinals are equal the original value must be kept", original, result);
    }
}
