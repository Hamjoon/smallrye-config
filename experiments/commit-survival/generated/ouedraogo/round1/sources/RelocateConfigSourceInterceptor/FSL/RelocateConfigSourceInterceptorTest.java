package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Iterator;
import java.util.function.Function;

import org.junit.Test;

/**
 * Unit tests for {@link RelocateConfigSourceInterceptor}.
 *
 * The tests exercise all logical branches of {@link RelocateConfigSourceInterceptor#getValue}
 * without using any external mocking frameworks – a simple in‑memory {@link ConfigSourceInterceptorContext}
 * implementation is provided.
 */
public class RelocateConfigSourceInterceptorTest {

    /** Simple {@link ConfigSourceInterceptorContext} that resolves a name to a {@link ConfigValue}
     *  using a supplied map. */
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
            // not used in these tests
            throw new UnsupportedOperationException();
        }

        @Override
        public Iterator<String> iterateNames() {
            // not used in these tests
            throw new UnsupportedOperationException();
        }
    }

    /** Helper to create a {@link ConfigValue} with the required fields for comparison. */
    private static ConfigValue cv(String name, String value, int sourceOrdinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(sourceOrdinal)
                .build();
    }

    @Test
    public void testIdentityMappingReturnsRelocatedValueOnly() {
        // mapping returns the same name – the interceptor must return the value obtained
        // from the relocated lookup and must not look up the original name.
        Function<String, String> identity = Function.identity();
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(identity);

        ConfigValue original = cv("my.key", "original", 100);
        ConfigValue relocated = cv("my.key", "relocated", 200);
        Map<String, ConfigValue> store = new HashMap<>();
        store.put("my.key", relocated); // the only entry the context knows about

        ConfigSourceInterceptorContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "my.key");
        assertSame("When mapping is identity the returned value must be the relocated one", relocated, result);
    }

    @Test
    public void testMappingChangesBothValuesPresent_HigherOrdinalRelocatedWins() {
        // mapping changes the name; both the relocated and original values exist.
        // Relocated value has a higher source ordinal → it should win.
        Function<String, String> mapping = s -> s.equals("old.name") ? "new.name" : s;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocated = cv("new.name", "relocated", 300); // higher ordinal
        ConfigValue original = cv("old.name", "original", 100);
        Map<String, ConfigValue> store = new HashMap<>();
        store.put("new.name", relocated);
        store.put("old.name", original);

        ConfigSourceInterceptorContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "old.name");
        assertSame("Higher ordinal (relocated) should be returned", relocated, result);
    }

    @Test
    public void testMappingChangesBothValuesPresent_HigherOrdinalOriginalWins() {
        // mapping changes the name; both values exist.
        // Original value has a higher source ordinal → it should win.
        Function<String, String> mapping = s -> s.equals("old.key") ? "new.key" : s;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocated = cv("new.key", "relocated", 150);
        ConfigValue original = cv("old.key", "original", 250); // higher ordinal
        Map<String, ConfigValue> store = new HashMap<>();
        store.put("new.key", relocated);
        store.put("old.key", original);

        ConfigSourceInterceptorContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "old.key");
        assertSame("Higher ordinal (original) should be returned", original, result);
    }

    @Test
    public void testMappingChangesOnlyRelocatedExists() {
        // mapping changes the name; only the relocated value is present.
        Function<String, String> mapping = s -> "mapped." + s;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocated = cv("mapped.foo", "onlyRelocated", 400);
        Map<String, ConfigValue> store = new HashMap<>();
        store.put("mapped.foo", relocated);

        ConfigSourceInterceptorContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "foo");
        assertSame("When only relocated value exists it must be returned", relocated, result);
    }

    @Test
    public void testMappingChangesOnlyOriginalExists() {
        // mapping changes the name; only the original (non‑relocated) value is present.
        Function<String, String> mapping = s -> "prefix." + s;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue original = cv("bar", "onlyOriginal", 500);
        Map<String, ConfigValue> store = new HashMap<>();
        store.put("bar", original);

        ConfigSourceInterceptorContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "bar");
        assertSame("When only original value exists it must be returned", original, result);
    }

    @Test
    public void testMappingChangesBothAbsentReturnsNull() {
        // Neither the relocated nor the original name resolves to a ConfigValue → null.
        Function<String, String> mapping = s -> "does.not.exist." + s;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigSourceInterceptorContext ctx = new SimpleContext(new HashMap<>());

        ConfigValue result = interceptor.getValue(ctx, "missing");
        assertNull("When both lookups are null the result must be null", result);
    }

    @Test
    public void testConstructorWithMapUsesProvidedMappings() {
        // Verify that the Map‑based constructor works the same as the Function‑based one.
        Map<String, String> map = new HashMap<>();
        map.put("alpha", "beta");
        map.put("gamma", "gamma"); // identity entry

        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(map);

        ConfigValue betaValue = cv("beta", "valueBeta", 100);
        ConfigValue alphaValue = cv("alpha", "valueAlpha", 200);
        ConfigValue gammaValue = cv("gamma", "valueGamma", 300);
        Map<String, ConfigValue> store = new HashMap<>();
        store.put("beta", betaValue);
        store.put("alpha", alphaValue);
        store.put("gamma", gammaValue);

        ConfigSourceInterceptorContext ctx = new SimpleContext(store);

        // “alpha” is mapped to “beta”; both values exist → higher ordinal wins (alphaValue)
        ConfigValue resultAlpha = interceptor.getValue(ctx, "alpha");
        assertSame("Higher ordinal between relocated and original should be returned", alphaValue, resultAlpha);

        // “gamma” maps to itself → should return the relocated (which is the same as original)
        ConfigValue resultGamma = interceptor.getValue(ctx, "gamma");
        assertSame("Identity mapping must return the value from the relocated lookup", gammaValue, resultGamma);
    }

    @Test
    public void testComparatorLogicIsConsistentWithSourceOrdinal() {
        // The comparator used by the interceptor orders by source ordinal (higher wins).
        ConfigValue low = cv("key", "low", 10);
        ConfigValue high = cv("key", "high", 20);

        int cmp = ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(high, low);
        assertTrue("Comparator must consider higher ordinal as greater", cmp >= 0);
        assertTrue("Comparator must consider lower ordinal as less", ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(low, high) <= 0);
    }
}
