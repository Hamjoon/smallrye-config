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
 * <p>Tests cover:
 * <ul>
 *   <li>Construction via both constructors</li>
 *   <li>Basic behaviour of {@code getValue}</li>
 *   <li>All edge‑case branches:
 *       <ul>
 *         <li>identity mapping (no fallback)</li>
 *         <li>fallback present / absent</li>
 *         <li>original value null / fallback value null</li>
 *         <li>ordinal comparison (higher / lower / equal)</li>
 *         <li>mapping that returns {@code null}</li>
 *       </ul>
 *   </li>
 * </ul>
 *
 * <p>Only public API from the supplied sources is used; no mocking of library
 * interfaces is performed – a minimal concrete {@link ConfigSourceInterceptorContext}
 * implementation is provided for the tests.
 */
public class FallbackConfigSourceInterceptorTest {

    /**
     * Simple {@link ConfigSourceInterceptorContext} implementation that returns
     * pre‑configured {@link ConfigValue}s from a map.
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
            // Not required for the tests – delegate to {@code proceed}
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Helper to create a {@link ConfigValue} with the given name, value and ordinal. */
    private static ConfigValue cfg(String name, String value, int ordinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceName("source-" + ordinal)
                .withConfigSourceOrdinal(ordinal)
                .build();
    }

    // ----------------------------------------------------------------------
    // 1. Constructor tests
    // ----------------------------------------------------------------------

    @Test
    public void constructor_withFunction_shouldCreateInstance() {
        Function<String, String> identity = Function.identity();
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(identity);
        assertNotNull(interceptor);
    }

    @Test
    public void constructor_withMap_shouldCreateInstance() {
        Map<String, String> map = Collections.singletonMap("foo", "bar");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);
        assertNotNull(interceptor);
    }

    // ----------------------------------------------------------------------
    // 2. getValue – basic scenarios
    // ----------------------------------------------------------------------

    @Test
    public void getValue_identityMapping_returnsOriginalValue() {
        // mapping returns the same name → no fallback
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(Function.identity());

        ConfigValue original = cfg("my.prop", "original", 100);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("my.prop", original));

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame("When mapping is identity, returned value must be the original one", original, result);
    }

    @Test
    public void getValue_fallbackHigherOrdinal_returnsFallbackWithOriginalName() {
        // mapping redirects "a" → "b"
        Function<String, String> mapping = s -> "b";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue original = cfg("a", "orig", 100);   // lower ordinal
        ConfigValue fallback = cfg("b", "fallback", 200); // higher ordinal
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("a", original);
        map.put("b", fallback);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "a");
        // fallback should win, but its name must be rewritten to the requested name ("a")
        assertEquals("fallback", result.getValue());
        assertEquals("a", result.getName());
    }

    @Test
    public void getValue_originalHigherOrdinal_returnsOriginalValue() {
        // mapping redirects "x" → "y"
        Function<String, String> mapping = s -> "y";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue original = cfg("x", "orig", 300);   // higher ordinal
        ConfigValue fallback = cfg("y", "fallback", 100); // lower ordinal
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("x", original);
        map.put("y", fallback);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "x");
        // original should win unchanged
        assertSame(original, result);
    }

    @Test
    public void getValue_originalNull_fallbackExists_returnsFallbackWithOriginalName() {
        Function<String, String> mapping = s -> "fallbackKey";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue fallback = cfg("fallbackKey", "fallbackValue", 150);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("fallbackKey", fallback));

        ConfigValue result = interceptor.getValue(ctx, "missingKey");
        assertNotNull(result);
        assertEquals("fallbackValue", result.getValue());
        assertEquals("missingKey", result.getName());
    }

    @Test
    public void getValue_fallbackNull_originalExists_returnsOriginal() {
        Function<String, String> mapping = s -> "nonexistent";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue original = cfg("present", "presentValue", 120);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("present", original));

        ConfigValue result = interceptor.getValue(ctx, "present");
        assertSame(original, result);
    }

    @Test
    public void getValue_bothNull_returnsNull() {
        Function<String, String> mapping = s -> "nowhere";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "nothing");
        assertNull(result);
    }

    // ----------------------------------------------------------------------
    // 3. Edge‑case tests
    // ----------------------------------------------------------------------

    @Test
    public void getValue_mappingReturnsNull_originalExists_returnsOriginal() {
        // mapping function returns null → fallback key is null
        Function<String, String> mapping = s -> null;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue original = cfg("key", "value", 100);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("key", original));

        ConfigValue result = interceptor.getValue(ctx, "key");
        // fallback is null, original should be returned unchanged
        assertSame(original, result);
    }

    @Test
    public void getValue_mappingReturnsNull_originalNull_fallbackNull_returnsNull() {
        Function<String, String> mapping = s -> null;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);
        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "any");
        assertNull(result);
    }

    @Test
    public void getValue_equalOrdinals_originalWins() {
        // When both values have the same ordinal, the comparator returns 0;
        // the implementation keeps the original value.
        Function<String, String> mapping = s -> "alt";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue original = cfg("prop", "orig", 200);
        ConfigValue fallback = cfg("alt", "fallback", 200);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("prop", original);
        map.put("alt", fallback);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "prop");
        assertSame("When ordinals are equal, original value must be kept", original, result);
    }

    // ----------------------------------------------------------------------
    // 4. Verification of the public API list (documented for reference)
    // ----------------------------------------------------------------------
    // The following comment documents the public members of the class under test:
    //
    // public FallbackConfigSourceInterceptor(Function<String,String> mapping)
    // public FallbackConfigSourceInterceptor(Map<String,String> mappings)
    // public ConfigValue getValue(ConfigSourceInterceptorContext context, String name)
    //
    // No further public methods are declared in the class itself.

}
