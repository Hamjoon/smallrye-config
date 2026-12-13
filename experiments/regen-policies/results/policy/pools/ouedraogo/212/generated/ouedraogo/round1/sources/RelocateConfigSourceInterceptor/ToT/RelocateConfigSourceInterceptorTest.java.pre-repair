package io.smallrye.config;

import io.smallrye.config.RelocateConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Function;

import static org.junit.Assert.*;

public class RelocateConfigSourceInterceptorTest {

    /**
     * Simple {@link ConfigSourceInterceptorContext} implementation used only for the tests.
     * It returns a {@link ConfigValue} from an internal map when {@code proceed} is called.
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
            // For the purpose of these tests restart behaves the same as proceed
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }
    }

    /** Helper to build a ConfigValue with the supplied name and source ordinal. */
    private static ConfigValue cv(String name, String value, int sourceOrdinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceName("source-" + name)
                .withConfigSourceOrdinal(sourceOrdinal)
                .build();
    }

    @Test
    public void testIdentityMappingReturnsRelocatedValueDirectly() {
        // mapping that returns the same name (identity)
        Function<String, String> identity = Function.identity();
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(identity);

        ConfigValue original = cv("prop", "v1", 100);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("prop", original);
        ConfigSourceInterceptorContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "prop");

        // because name == map, the method must return the value obtained from the relocated name
        assertSame("Result should be the same instance as the relocated value", original, result);
    }

    @Test
    public void testRenamedMappingRelocateHigherOrdinalWins() {
        // rename "old" -> "new"
        Function<String, String> rename = name -> "old".equals(name) ? "new" : name;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(rename);

        ConfigValue relocate = cv("new", "newVal", 200); // higher ordinal
        ConfigValue original = cv("old", "oldVal", 100);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("new", relocate);
        map.put("old", original);
        ConfigSourceInterceptorContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "old");

        // relocateValue has the higher ordinal, so it should be returned unchanged
        assertSame("Higher‑ordinal relocated value must be returned", relocate, result);
        assertEquals("Name must stay as the relocated name", "new", result.getName());
    }

    @Test
    public void testRenamedMappingOriginalHigherOrdinalWinsAndIsRenamed() {
        // rename "old" -> "new"
        Function<String, String> rename = name -> "old".equals(name) ? "new" : name;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(rename);

        ConfigValue relocate = cv("new", "newVal", 100); // lower ordinal
        ConfigValue original = cv("old", "oldVal", 200); // higher ordinal
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("new", relocate);
        map.put("old", original);
        ConfigSourceInterceptorContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "old");

        // original has higher ordinal; it should be returned with its name changed to the mapped name
        assertNotSame("Result must be a new instance (withName creates a copy)", original, result);
        assertEquals("Result name must be the mapped name", "new", result.getName());
        assertEquals("Source ordinal must stay from the original value", 200, result.getConfigSourceOrdinal());
    }

    @Test
    public void testRelocatedNullOriginalPresent() {
        // rename "old" -> "new"
        Function<String, String> rename = name -> "old".equals(name) ? "new" : name;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(rename);

        ConfigValue original = cv("old", "oldVal", 150);
        Map<String, ConfigValue> map = new HashMap<>();
        // No entry for "new" → relocateValue will be null
        map.put("old", original);
        ConfigSourceInterceptorContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "old");

        // relocateValue is null, so we should get the original value renamed to the mapped name
        assertNotSame("Result must be a new instance (withName creates a copy)", original, result);
        assertEquals("Result name must be the mapped name", "new", result.getName());
        assertEquals("Result ordinal must come from the original", 150, result.getConfigSourceOrdinal());
    }

    @Test
    public void testOriginalNullRelocatedPresent() {
        // rename "old" -> "new"
        Function<String, String> rename = name -> "old".equals(name) ? "new" : name;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(rename);

        ConfigValue relocate = cv("new", "newVal", 120);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("new", relocate);
        // No entry for "old"
        ConfigSourceInterceptorContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "old");

        // original is null, so the relocated value should be returned unchanged
        assertSame("When original is missing, relocated value must be returned", relocate, result);
    }

    @Test
    public void testBothValuesMissingReturnsNull() {
        Function<String, String> rename = name -> "old".equals(name) ? "new" : name;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(rename);

        // Empty context – both proceed calls return null
        ConfigSourceInterceptorContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "old");

        assertNull("When neither value exists, method must return null", result);
    }
}
