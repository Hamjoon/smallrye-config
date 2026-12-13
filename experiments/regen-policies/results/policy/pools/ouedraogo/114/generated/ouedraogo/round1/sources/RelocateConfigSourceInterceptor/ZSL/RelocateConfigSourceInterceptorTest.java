package io.smallrye.config;

import io.smallrye.config.RelocateConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.Iterator;

/**
 * Unit tests for {@link RelocateConfigSourceInterceptor}.
 *
 * The tests cover all logical branches of {@link RelocateConfigSourceInterceptor#getValue}
 * using a concrete {@link ConfigSourceInterceptorContext} implementation that returns
 * pre‑configured {@link ConfigValue} instances.
 */
public class RelocateConfigSourceInterceptorTest {

    /**
     * Simple {@link ConfigSourceInterceptorContext} implementation used in the tests.
     * It stores a map from property name to {@link ConfigValue} and returns the
     * corresponding value from {@link #proceed(String)}.
     */
    private static class TestContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;

        TestContext(Map<String, ConfigValue> values) {
            this.values = values;
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used in the current tests – delegate to proceed.
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Helper to create a ConfigValue with the given name and source ordinal. */
    private static ConfigValue makeConfigValue(String name, int sourceOrdinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue("value-of-" + name)
                .withConfigSourceName("test-source")
                .withConfigSourceOrdinal(sourceOrdinal)
                .build();
    }

    @Test
    public void testIdentityMappingReturnsOriginalValue() {
        // Mapping that returns the same name (no relocation)
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(Function.identity());

        ConfigValue original = makeConfigValue("my.prop", 200);
        Map<String, ConfigValue> store = new HashMap<>();
        store.put("my.prop", original);
        ConfigSourceInterceptorContext ctx = new TestContext(store);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        // Should return exactly the value produced by the context for the original name
        assertSame("When mapping is identity, the returned ConfigValue must be the same instance",
                original, result);
    }

    @Test
    public void testRelocatedValueHasHigherOrdinalIsReturnedUnchanged() {
        // Mapping: original -> relocated
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(name -> {
            if ("original".equals(name)) {
                return "relocated";
            }
            return name;
        });

        ConfigValue relocated = makeConfigValue("relocated", 300); // higher ordinal
        ConfigValue original = makeConfigValue("original", 100);   // lower ordinal

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("relocated", relocated);
        store.put("original", original);
        ConfigSourceInterceptorContext ctx = new TestContext(store);

        ConfigValue result = interceptor.getValue(ctx, "original");

        // Since relocated value has higher source ordinal, it must be returned as‑is
        assertSame("Higher‑ordinal relocated value must be returned unchanged", relocated, result);
        assertEquals("Name of the returned value must be the relocated name", "relocated", result.getName());
    }

    @Test
    public void testOriginalValueHasHigherOrdinalIsReturnedWithRelocatedName() {
        // Mapping: original -> relocated
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(name -> {
            if ("original".equals(name)) {
                return "relocated";
            }
            return name;
        });

        ConfigValue relocated = makeConfigValue("relocated", 100); // lower ordinal
        ConfigValue original = makeConfigValue("original", 300);   // higher ordinal

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("relocated", relocated);
        store.put("original", original);
        ConfigSourceInterceptorContext ctx = new TestContext(store);

        ConfigValue result = interceptor.getValue(ctx, "original");

        // The original value wins, but its name must be changed to the relocated name
        assertNotSame("Result should be a new ConfigValue (original with renamed key)", original, result);
        assertEquals("Resulting ConfigValue must carry the original's data",
                original.getValue(), result.getValue());
        assertEquals("Resulting ConfigValue must have the relocated name",
                "relocated", result.getName());
        // Source ordinal must stay the same as the original's
        assertEquals("Source ordinal must be preserved from the winning ConfigValue",
                original.getConfigSourceOrdinal(), result.getConfigSourceOrdinal());
    }

    @Test
    public void testOnlyRelocatedValueExistsIsReturned() {
        // Mapping: foo -> bar
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(name -> {
            if ("foo".equals(name)) {
                return "bar";
            }
            return name;
        });

        ConfigValue relocated = makeConfigValue("bar", 150); // only this exists

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("bar", relocated);
        // No entry for "foo"
        ConfigSourceInterceptorContext ctx = new TestContext(store);

        ConfigValue result = interceptor.getValue(ctx, "foo");

        // Since only the relocated value exists, it must be returned unchanged
        assertSame("When only the relocated value exists, it must be returned", relocated, result);
    }

    @Test
    public void testOnlyOriginalValueExistsIsReturnedWithRelocatedName() {
        // Mapping: foo -> bar
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(name -> {
            if ("foo".equals(name)) {
                return "bar";
            }
            return name;
        });

        ConfigValue original = makeConfigValue("foo", 180); // only this exists

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("foo", original);
        // No entry for "bar"
        ConfigSourceInterceptorContext ctx = new TestContext(store);

        ConfigValue result = interceptor.getValue(ctx, "foo");

        // The original value wins, but its name must be rewritten to the mapped name
        assertNotSame("Result should be a new ConfigValue with renamed key", original, result);
        assertEquals("Value must be preserved from the original ConfigValue", original.getValue(), result.getValue());
        assertEquals("Name must be the mapped (relocated) name", "bar", result.getName());
    }

    @Test
    public void testBothValuesAbsentReturnsNull() {
        // Mapping: any -> any (identity)
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(Function.identity());

        Map<String, ConfigValue> store = new HashMap<>(); // empty store
        ConfigSourceInterceptorContext ctx = new TestContext(store);

        ConfigValue result = interceptor.getValue(ctx, "non.existent");

        assertNull("When neither the original nor the relocated value exists, result must be null", result);
    }

    @Test
    public void testConstructorWithMapCreatesCorrectMapping() {
        // Provide a static map for the mapping constructor
        Map<String, String> map = new HashMap<>();
        map.put("alpha", "beta");
        map.put("gamma", "delta");

        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(map);

        // Verify that the internal mapping works as expected
        assertEquals("beta", interceptor.getMapping().apply("alpha"));
        assertEquals("delta", interceptor.getMapping().apply("gamma"));
        // Unmapped key should map to itself (default behaviour of the abstract class)
        assertEquals("unmapped", interceptor.getMapping().apply("unmapped"));
    }
}
