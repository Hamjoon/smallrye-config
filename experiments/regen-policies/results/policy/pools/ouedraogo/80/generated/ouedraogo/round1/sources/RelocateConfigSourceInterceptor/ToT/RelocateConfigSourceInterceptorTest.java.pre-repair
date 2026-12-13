package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Function;

/**
 * Comprehensive JUnit‑4 test suite for {@link RelocateConfigSourceInterceptor}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Identity mapping (no relocation)</li>
 *   <li>Relocation where both the relocated and the original value exist and the relocated one has higher ordinal</li>
 *   <li>Relocation where both exist but the original has higher ordinal (the name must be rewritten)</li>
 *   <li>Only the original value exists (the returned value must be renamed)</li>
 *   <li>Only the relocated value exists (the value is returned unchanged)</li>
 *   <li>Neither value exists (null is returned)</li>
 *   <li>Construction using a {@link Map} of mappings</li>
 * </ul>
 *
 * <p>All test doubles are real implementations of the library interfaces – no mocking frameworks are used.
 */
public class RelocateConfigSourceInterceptorTest {

    /** Simple immutable {@link ConfigSourceInterceptorContext} used by the tests. */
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
            // For these tests restart behaves like proceed.
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Helper to create a {@link ConfigValue} with the given properties. */
    private static ConfigValue cv(String name, String value, String sourceName, int sourceOrdinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceName(sourceName)
                .withConfigSourceOrdinal(sourceOrdinal)
                .build();
    }

    @Test
    public void identityMappingReturnsOriginalValue() {
        Function<String, String> identity = Function.identity();
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(identity);

        ConfigValue original = cv("my.key", "original", "srcA", 100);
        Map<String, ConfigValue> store = new HashMap<>();
        store.put("my.key", original);
        SimpleContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "my.key");

        // The interceptor must return exactly the value produced by the context.
        assertSame("When mapping is identity the returned ConfigValue must be the one from the context",
                original, result);
    }

    @Test
    public void bothValuesPresentRelocatedHasHigherOrdinal() {
        // mapping: oldKey -> newKey
        Function<String, String> mapping = name -> "new.key";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocated = cv("new.key", "relocated", "srcHigh", 200); // higher ordinal
        ConfigValue original   = cv("old.key", "original", "srcLow", 100);

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("new.key", relocated);
        store.put("old.key", original);
        SimpleContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "old.key");

        // Because the relocated value has a higher source ordinal, it must win unchanged.
        assertSame(relocated, result);
    }

    @Test
    public void bothValuesPresentOriginalHasHigherOrdinal() {
        // mapping: oldKey -> newKey
        Function<String, String> mapping = name -> "new.key";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocated = cv("new.key", "relocated", "srcLow", 100);
        ConfigValue original   = cv("old.key", "original", "srcHigh", 200); // higher ordinal

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("new.key", relocated);
        store.put("old.key", original);
        SimpleContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "old.key");

        // The original value wins, but its name must be rewritten to the mapped name.
        assertNotNull(result);
        assertEquals("new.key", result.getName());
        assertEquals(original.getValue(), result.getValue());
        assertEquals(original.getConfigSourceName(), result.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), result.getConfigSourceOrdinal());
    }

    @Test
    public void onlyOriginalValuePresentIsRenamed() {
        // mapping: oldKey -> newKey
        Function<String, String> mapping = name -> "new.key";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue original = cv("old.key", "onlyOriginal", "srcOnly", 150);

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("old.key", original);
        SimpleContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "old.key");

        // The interceptor must return the original value with its name rewritten.
        assertNotNull(result);
        assertEquals("new.key", result.getName());
        assertEquals(original.getValue(), result.getValue());
        assertEquals(original.getConfigSourceName(), result.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), result.getConfigSourceOrdinal());
    }

    @Test
    public void onlyRelocatedValuePresentIsReturnedUnchanged() {
        // mapping: oldKey -> newKey
        Function<String, String> mapping = name -> "new.key";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocated = cv("new.key", "onlyRelocated", "srcOnly", 150);

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("new.key", relocated);
        SimpleContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "old.key");

        // Since only the relocated value exists, it must be returned as‑is.
        assertSame(relocated, result);
    }

    @Test
    public void bothValuesMissingReturnsNull() {
        Function<String, String> mapping = name -> "new.key";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        SimpleContext ctx = new SimpleContext(new HashMap<>());

        ConfigValue result = interceptor.getValue(ctx, "old.key");

        assertNull("When neither the original nor the relocated value exists the result must be null", result);
    }

    @Test
    public void constructorAcceptsMapOfMappings() {
        // Build a map‑based mapping: old -> new
        Map<String, String> map = new HashMap<>();
        map.put("old.prop", "new.prop");
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(map);

        ConfigValue original = cv("old.prop", "value", "src", 100);
        ConfigValue relocated = cv("new.prop", "other", "src", 200);

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("old.prop", original);
        store.put("new.prop", relocated);
        SimpleContext ctx = new SimpleContext(store);

        // The relocated value has the higher ordinal, so it must win unchanged.
        ConfigValue result = interceptor.getValue(ctx, "old.prop");
        assertSame(relocated, result);
    }
}
