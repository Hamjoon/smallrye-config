package io.smallrye.config;

import static io.smallrye.config.ConfigValue.CONFIG_SOURCE_COMPARATOR;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Function;

import org.junit.Test;

/**
 * JUnit‑4 test suite for {@link RelocateConfigSourceInterceptor}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Public constructors</li>
 *   <li>Normal behaviour of {@code getValue}</li>
 *   <li>Edge‑case handling when mappings are identity, when one or both
 *       {@link ConfigValue}s are {@code null}, and when source ordinals differ.</li>
 * </ul>
 *
 * <p>Only the public API supplied in the prompt is used; no external mocking
 * frameworks are employed.  A simple in‑test implementation of
 * {@link ConfigSourceInterceptorContext} supplies deterministic {@link ConfigValue}
 * objects for the interceptor to work with.
 */
public class RelocateConfigSourceInterceptorTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes                                                       */
    /* --------------------------------------------------------------------- */

    /**
     * Minimal {@link ConfigSourceInterceptorContext} implementation that
     * returns pre‑configured {@link ConfigValue}s for a given name.
     */
    private static class StubContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;

        StubContext(Map<String, ConfigValue> values) {
            this.values = values != null ? values : Collections.emptyMap();
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used in these tests.
            throw new UnsupportedOperationException("restart not needed for tests");
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /**
     * Convenience builder for {@link ConfigValue} that sets only the
     * fields required for the comparator (source name / ordinal).
     */
    private static ConfigValue buildConfigValue(String name, String value, int sourceOrdinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(sourceOrdinal)
                .build();
    }

    /* --------------------------------------------------------------------- */
    /* 1. Public methods extracted from RelocateConfigSourceInterceptor      */
    /* --------------------------------------------------------------------- */

    // Constructors
    //   RelocateConfigSourceInterceptor(Function<String,String> mapping)
    //   RelocateConfigSourceInterceptor(Map<String,String> mappings)

    // Overridden method
    //   ConfigValue getValue(ConfigSourceInterceptorContext context, String name)

    /* --------------------------------------------------------------------- */
    /* 2. Basic tests for each public method                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructor_WithFunction() {
        Function<String, String> identity = s -> s;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(identity);
        // No direct observable state; just ensure no exception is thrown.
        assertNotNull(interceptor);
    }

    @Test
    public void testConstructor_WithMap() {
        Map<String, String> map = Collections.singletonMap("old", "new");
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(map);
        assertNotNull(interceptor);
    }

    /* --------------------------------------------------------------------- */
    /* 3. Edge‑case & exception scenarios                                     */
    /* --------------------------------------------------------------------- */

    /**
     * Mapping returns the same name – the interceptor should simply forward
     * the value returned by {@code context.proceed(name)}.
     */
    @Test
    public void testGetValue_IdentityMapping() {
        Function<String, String> identity = s -> s;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(identity);

        ConfigValue expected = buildConfigValue("key", "value", 200);
        StubContext ctx = new StubContext(Collections.singletonMap("key", expected));

        ConfigValue result = interceptor.getValue(ctx, "key");
        assertSame("Identity mapping must return the original ConfigValue", expected, result);
    }

    /**
     * Mapping changes the name and both the relocated and original values
     * are present.  Relocated value has higher source ordinal → it wins.
     */
    @Test
    public void testGetValue_RelocatedHigherOrdinal() {
        Function<String, String> mapping = s -> "newKey";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocated = buildConfigValue("newKey", "relocated", 300); // higher ordinal
        ConfigValue original   = buildConfigValue("oldKey", "original", 100);

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("newKey", relocated);
        store.put("oldKey", original);
        StubContext ctx = new StubContext(store);

        ConfigValue result = interceptor.getValue(ctx, "oldKey");
        // Since relocated has higher ordinal, it should be returned unchanged.
        assertSame(relocated, result);
    }

    /**
     * Mapping changes the name and both values are present but the original
     * has the higher ordinal.  The interceptor must return the original value
     * with its name replaced by the mapped name.
     */
    @Test
    public void testGetValue_OriginalHigherOrdinal() {
        Function<String, String> mapping = s -> "newKey";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocated = buildConfigValue("newKey", "relocated", 100); // lower ordinal
        ConfigValue original   = buildConfigValue("oldKey", "original", 300); // higher ordinal

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("newKey", relocated);
        store.put("oldKey", original);
        StubContext ctx = new StubContext(store);

        ConfigValue result = interceptor.getValue(ctx, "oldKey");

        // Expect the original value, but with its name changed to the mapped name.
        assertNotNull(result);
        assertEquals("newKey", result.getName());
        assertEquals("original", result.getValue());
    }

    /**
     * Only the relocated value exists (original is {@code null}).
     * The interceptor must return the relocated value unchanged.
     */
    @Test
    public void testGetValue_OnlyRelocatedPresent() {
        Function<String, String> mapping = s -> "newKey";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocated = buildConfigValue("newKey", "relocated", 150);
        StubContext ctx = new StubContext(Collections.singletonMap("newKey", relocated));

        ConfigValue result = interceptor.getValue(ctx, "oldKey");
        assertSame(relocated, result);
    }

    /**
     * Only the original value exists (relocated is {@code null}).
     * The interceptor must return the original value with its name changed
     * to the mapped name.
     */
    @Test
    public void testGetValue_OnlyOriginalPresent() {
        Function<String, String> mapping = s -> "newKey";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue original = buildConfigValue("oldKey", "original", 150);
        StubContext ctx = new StubContext(Collections.singletonMap("oldKey", original));

        ConfigValue result = interceptor.getValue(ctx, "oldKey");
        assertNotNull(result);
        assertEquals("newKey", result.getName());
        assertEquals("original", result.getValue());
    }

    /**
     * Neither value is present – the interceptor must return {@code null}.
     */
    @Test
    public void testGetValue_BothAbsent() {
        Function<String, String> mapping = s -> "newKey";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);
        StubContext ctx = new StubContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "oldKey");
        assertNull(result);
    }

    /* --------------------------------------------------------------------- */
    /* 4. Additional sanity test: map‑based constructor with multiple entries  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMapConstructor_MultipleMappings() {
        Map<String, String> map = new HashMap<>();
        map.put("a", "alpha");
        map.put("b", "beta");
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(map);

        // Prepare values for both original and relocated names
        ConfigValue alpha = buildConfigValue("alpha", "valueA", 200);
        ConfigValue aOrig = buildConfigValue("a", "valueAorig", 100);
        ConfigValue beta  = buildConfigValue("beta", "valueB", 300);
        ConfigValue bOrig = buildConfigValue("b", "valueBorig", 150);

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("alpha", alpha);
        store.put("a", aOrig);
        store.put("beta", beta);
        store.put("b", bOrig);
        StubContext ctx = new StubContext(store);

        // a → alpha (original higher ordinal)
        ConfigValue resultA = interceptor.getValue(ctx, "a");
        assertEquals("alpha", resultA.getName());
        assertEquals("valueAorig", resultA.getValue());

        // b → beta (relocated higher ordinal)
        ConfigValue resultB = interceptor.getValue(ctx, "b");
        assertSame(beta, resultB);
    }
}
