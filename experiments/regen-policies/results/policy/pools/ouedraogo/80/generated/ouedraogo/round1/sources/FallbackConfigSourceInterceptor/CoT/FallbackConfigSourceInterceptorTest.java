package io.smallrye.config;

import io.smallrye.config.FallbackConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Function;

import static org.junit.Assert.*;

public class FallbackConfigSourceInterceptorTest {

    /*** Helper context that returns pre‑configured ConfigValue objects ***/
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
            // not used in these tests
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /*** Utility to build a ConfigValue with a given name and source ordinal ***/
    private static ConfigValue buildValue(String name, String value, int sourceOrdinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceName("source-" + sourceOrdinal)
                .withConfigSourceOrdinal(sourceOrdinal)
                .build();
    }

    // -------------------------------------------------------------------------
    // Public methods of FallbackConfigSourceInterceptor (extracted)
    // -------------------------------------------------------------------------
    // 1. public FallbackConfigSourceInterceptor(Function<String,String> mapping)
    // 2. public FallbackConfigSourceInterceptor(Map<String,String> mappings)
    // 3. public ConfigValue getValue(ConfigSourceInterceptorContext context, String name)

    // -------------------------------------------------------------------------
    // Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testConstructorWithFunction() {
        Function<String, String> identity = s -> s;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(identity);
        assertNotNull(interceptor);
    }

    @Test
    public void testConstructorWithMap() {
        Map<String, String> map = Collections.singletonMap("a", "b");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);
        assertNotNull(interceptor);
    }

    @Test
    public void testGetValueWhenMappingReturnsSameName() {
        // mapping returns the same name → no fallback should be performed
        Function<String, String> identity = s -> s;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(identity);

        ConfigValue original = buildValue("my.prop", "original", 100);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("my.prop", original));

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame("Result must be the original ConfigValue when mapping is identity", original, result);
    }

    @Test
    public void testGetValueWhenOriginalIsHigherOrdinalThanFallback() {
        Function<String, String> mapping = s -> "fallback.prop";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue original = buildValue("my.prop", "orig", 200);   // higher ordinal
        ConfigValue fallback = buildValue("fallback.prop", "fallback", 100); // lower ordinal

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("my.prop", original);
        map.put("fallback.prop", fallback);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        // Since original has higher ordinal, it should be returned unchanged
        assertSame(original, result);
    }

    @Test
    public void testGetValueWhenFallbackIsHigherOrdinalThanOriginal() {
        Function<String, String> mapping = s -> "fallback.prop";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue original = buildValue("my.prop", "orig", 100);   // lower ordinal
        ConfigValue fallback = buildValue("fallback.prop", "fallback", 200); // higher ordinal

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("my.prop", original);
        map.put("fallback.prop", fallback);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        // Fallback wins, but its name must be changed to the original name
        assertNotNull(result);
        assertEquals("my.prop", result.getName());
        assertEquals("fallback", result.getValue());
    }

    // -------------------------------------------------------------------------
    // Edge‑case and null‑handling tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetValueBothValuesNullReturnsNull() {
        Function<String, String> mapping = s -> "nonexistent";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);
        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertNull("When both original and fallback are null the result must be null", result);
    }

    @Test
    public void testGetValueOriginalNullFallbackPresent() {
        Function<String, String> mapping = s -> "fallback.prop";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue fallback = buildValue("fallback.prop", "fallback", 150);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("fallback.prop", fallback));

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertNotNull(result);
        assertEquals("my.prop", result.getName()); // name must be rewritten
        assertEquals("fallback", result.getValue());
    }

    @Test
    public void testGetValueFallbackNullOriginalPresent() {
        Function<String, String> mapping = s -> "fallback.prop";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigValue original = buildValue("my.prop", "original", 150);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("my.prop", original));

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame("When fallback is null the original ConfigValue must be returned", original, result);
    }

    @Test(expected = NullPointerException.class)
    public void testGetValueMappingReturnsNullThrowsNPE() {
        // Mapping that returns null – the interceptor will call context.proceed(null)
        // which leads to a NPE (the contract of the library does not guard against this)
        Function<String, String> mapping = s -> null;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);
        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        // Expect NPE
        interceptor.getValue(ctx, "any.name");
    }

    // -------------------------------------------------------------------------
    // Additional sanity test for the Map‑based constructor
    // -------------------------------------------------------------------------

    @Test
    public void testMapBasedConstructorUsesProvidedMappings() {
        Map<String, String> map = new HashMap<>();
        map.put("a", "b");          // a → b
        map.put("b", "c");          // b → c (not used directly in this test)
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue aValue = buildValue("a", "valueA", 100);
        ConfigValue bValue = buildValue("b", "valueB", 200);
        Map<String, ConfigValue> values = new HashMap<>();
        values.put("a", aValue);
        values.put("b", bValue);
        SimpleContext ctx = new SimpleContext(values);

        // a maps to b, and b has a higher ordinal, so result should be b's value with name "a"
        ConfigValue result = interceptor.getValue(ctx, "a");
        assertNotNull(result);
        assertEquals("a", result.getName());
        assertEquals("valueB", result.getValue());
    }
}
