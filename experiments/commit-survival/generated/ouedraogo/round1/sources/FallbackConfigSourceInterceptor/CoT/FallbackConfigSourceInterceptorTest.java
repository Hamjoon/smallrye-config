package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Unit tests for {@link FallbackConfigSourceInterceptor}.
 *
 * The tests use simple in‑memory implementations of {@link ConfigSourceInterceptorContext}
 * and {@link ConfigValue} (via the provided builder) so that no external mocking framework
 * is required – complying with the requirement to construct real objects only from the
 * visible API.
 */
public class FallbackConfigSourceInterceptorTest {

    /**
     * Simple {@link ConfigSourceInterceptorContext} implementation that returns a
     * {@link ConfigValue} from a supplied map. If a name is not present the context
     * returns {@code null}.
     */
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
            // Not needed for these tests
            throw new UnsupportedOperationException("restart not used in tests");
        }

        @Override
        public java.util.Iterator<String> iterateNames() {
            // Not needed for these tests
            throw new UnsupportedOperationException("iterateNames not used in tests");
        }
    }

    /**
     * Helper to create a {@link ConfigValue} with the given name, value and source ordinal.
     */
    private static ConfigValue cv(String name, String value, int sourceOrdinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceName("test-source")
                .withConfigSourceOrdinal(sourceOrdinal)
                .build();
    }

    /* --------------------------------------------------------------
     *  Public method list (extracted from the class under test)
     * --------------------------------------------------------------
     *
     * 1. public FallbackConfigSourceInterceptor(Function<String,String> mapping)
     * 2. public FallbackConfigSourceInterceptor(Map<String,String> mappings)
     * 3. public ConfigValue getValue(ConfigSourceInterceptorContext context, String name)
     *
     * --------------------------------------------------------------
     */

    /*** BASIC FUNCTIONALITY TESTS ***/

    @Test
    public void testIdentityMappingReturnsPrimaryValue() {
        // Mapping returns the same name – fallback must be ignored.
        Function<String, String> identity = Function.identity();
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(identity);

        ConfigValue primary = cv("my.prop", "primary", 100);
        Map<String, ConfigValue> store = new HashMap<>();
        store.put("my.prop", primary);
        ConfigSourceInterceptorContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame("When mapping is identity, the primary value should be returned", primary, result);
    }

    @Test
    public void testMappingToDifferentNameUsesFallbackWhenPrimaryHigherOrdinal() {
        // Mapping changes the name; primary has higher ordinal than fallback.
        Function<String, String> mapper = name -> "fallback.prop";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapper);

        ConfigValue primary = cv("my.prop", "primary", 200);   // higher ordinal
        ConfigValue fallback = cv("fallback.prop", "fallback", 100);
        Map<String, ConfigValue> store = new HashMap<>();
        store.put("my.prop", primary);
        store.put("fallback.prop", fallback);
        ConfigSourceInterceptorContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame("Primary with higher ordinal should win", primary, result);
    }

    @Test
    public void testMappingToDifferentNameUsesFallbackWhenFallbackHigherOrdinal() {
        // Mapping changes the name; fallback has higher ordinal than primary.
        Function<String, String> mapper = name -> "fallback.prop";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapper);

        ConfigValue primary = cv("my.prop", "primary", 100);
        ConfigValue fallback = cv("fallback.prop", "fallback", 300); // higher ordinal
        Map<String, ConfigValue> store = new HashMap<>();
        store.put("my.prop", primary);
        store.put("fallback.prop", fallback);
        ConfigSourceInterceptorContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame("Fallback with higher ordinal should be returned", fallback, result);
    }

    @Test
    public void testPrimaryNullFallbackPresent() {
        // Primary value is null, fallback is present – fallback must be returned.
        Function<String, String> mapper = name -> "fallback";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapper);

        ConfigValue fallback = cv("fallback", "fallback-value", 50);
        Map<String, ConfigValue> store = new HashMap<>();
        store.put("fallback", fallback);
        ConfigSourceInterceptorContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "missing");
        assertSame("When primary is null, fallback should be returned", fallback, result);
    }

    @Test
    public void testBothPrimaryAndFallbackNull() {
        // Neither primary nor fallback exist – result should be null.
        Function<String, String> mapper = name -> "another.missing";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapper);

        ConfigSourceInterceptorContext ctx = new SimpleContext(new HashMap<>());

        ConfigValue result = interceptor.getValue(ctx, "missing");
        assertNull("When both values are null, result must be null", result);
    }

    /*** EDGE‑CASE & EXCEPTION TESTS ***/

    @Test
    public void testConstructorWithMapCreatesEquivalentMapping() {
        // Provide a map mapping and verify that it behaves like the Function constructor.
        Map<String, String> map = new HashMap<>();
        map.put("original", "mapped");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigValue primary = cv("original", "p", 10);
        ConfigValue fallback = cv("mapped", "f", 20);
        Map<String, ConfigValue> store = new HashMap<>();
        store.put("original", primary);
        store.put("mapped", fallback);
        ConfigSourceInterceptorContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "original");
        // fallback has higher ordinal, so it should be returned
        assertSame(fallback, result);
    }

    @Test(expected = NullPointerException.class)
    public void testMappingFunctionReturnsNullCausesNPE() {
        // According to the implementation, a null mapping leads to a NPE when
        // context.proceed(null) is called.
        Function<String, String> badMapper = name -> null;
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(badMapper);

        ConfigValue primary = cv("any", "value", 10);
        Map<String, ConfigValue> store = new HashMap<>();
        store.put("any", primary);
        ConfigSourceInterceptorContext ctx = new SimpleContext(store);

        // This call must throw NPE because the interceptor will invoke
        // context.proceed(null).
        interceptor.getValue(ctx, "any");
    }

    @Test
    public void testComparatorTieBreaksInFavorOfOriginalWhenOrdinalsEqual() {
        // When both values have the same ordinal, the comparator should consider
        // source position (which we cannot set directly). The contract of the
        // library returns the original value in case of equality.
        Function<String, String> mapper = name -> "fallback";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapper);

        ConfigValue primary = cv("original", "p", 100);
        ConfigValue fallback = cv("fallback", "f", 100);
        Map<String, ConfigValue> store = new HashMap<>();
        store.put("original", primary);
        store.put("fallback", fallback);
        ConfigSourceInterceptorContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "original");
        // According to the source code, when comparator returns 0,
        // the primary value is chosen.
        assertSame("When ordinals are equal, primary should be returned", primary, result);
    }

    /*** CONSTRUCTOR SIGNATURE VERIFICATION ***/
    @Test
    public void testFunctionConstructorCreatesInterceptor() {
        Function<String, String> mapper = name -> "other";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapper);
        assertNotNull("Interceptor should be created with Function constructor", interceptor);
    }

    @Test
    public void testMapConstructorCreatesInterceptor() {
        Map<String, String> map = new HashMap<>();
        map.put("a", "b");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);
        assertNotNull("Interceptor should be created with Map constructor", interceptor);
    }
}
