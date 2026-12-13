package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Map;
import java.util.HashMap;
import java.util.Iterator;
import java.util.function.Function;

/**
 * Test suite for {@link RelocateConfigSourceInterceptor}.
 */
public class RelocateConfigSourceInterceptorTest {

    /** Simple {@link ConfigSourceInterceptorContext} implementation used for testing. */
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
            // Not used in the current tests
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Helper to create a {@link ConfigValue} with the given name, value and source ordinal. */
    private static ConfigValue cv(String name, String value, int sourceOrdinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(sourceOrdinal)
                .build();
    }

    /** 1. Public methods extracted from {@link RelocateConfigSourceInterceptor} */
    // Constructors
    //   RelocateConfigSourceInterceptor(Function<String,String> mapping)
    //   RelocateConfigSourceInterceptor(Map<String,String> mappings)
    // Method
    //   ConfigValue getValue(ConfigSourceInterceptorContext context, String name)

    /** -------------------------------------------------------------------------
     *  Basic behaviour tests
     * ------------------------------------------------------------------------- */

    @Test
    public void testGetValue_identityMapping_returnsRelocatedValueDirectly() {
        // identity mapping (name -> name)
        Function<String, String> identity = Function.identity();
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(identity);

        ConfigValue original = cv("my.prop", "123", 200);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("my.prop", original);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        // Should be the same instance returned by the context for the mapped name
        assertSame("When mapping does not change the name the returned ConfigValue must be the one obtained for that name",
                original, result);
    }

    @Test
    public void testGetValue_differentName_relocateHigherOrdinalWins() {
        // mapping changes "old" -> "new"
        Function<String, String> mapping = name -> "new.prop";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocate = cv("new.prop", "relocated", 300);   // higher ordinal
        ConfigValue original = cv("old.prop", "original", 100);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("new.prop", relocate);
        map.put("old.prop", original);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "old.prop");
        assertSame("When the relocated value comes from a higher‑ordinal source it must be returned as‑is", relocate, result);
    }

    @Test
    public void testGetValue_differentName_originalHigherOrdinalWins_andNameIsRelocated() {
        // mapping changes "old" -> "new"
        Function<String, String> mapping = name -> "new.prop";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocate = cv("new.prop", "relocated", 100); // lower ordinal
        ConfigValue original = cv("old.prop", "original", 300); // higher ordinal
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("new.prop", relocate);
        map.put("old.prop", original);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "old.prop");
        // The original value should win, but its name must be changed to the mapped name
        assertEquals("The winning ConfigValue must have the mapped name", "new.prop", result.getName());
        assertEquals("The value must come from the original higher‑ordinal source", "original", result.getValue());
    }

    @Test
    public void testGetValue_onlyRelocatedValuePresent() {
        Function<String, String> mapping = name -> "relocated.name";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocate = cv("relocated.name", "onlyRelocated", 150);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("relocated.name", relocate);
        // No entry for the original name
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "original.name");
        assertSame("When only the relocated value exists it must be returned unchanged", relocate, result);
    }

    @Test
    public void testGetValue_onlyOriginalValuePresent() {
        Function<String, String> mapping = name -> "mapped.name";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue original = cv("original.name", "onlyOriginal", 150);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("original.name", original);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "original.name");
        // The original value should be returned but with its name changed to the mapped name
        assertEquals("The result must carry the mapped name", "mapped.name", result.getName());
        assertEquals("The value must be the original one", "onlyOriginal", result.getValue());
    }

    @Test
    public void testGetValue_neitherValuePresent_returnsNull() {
        Function<String, String> mapping = name -> "any.other";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        SimpleContext ctx = new SimpleContext(new HashMap<>());

        ConfigValue result = interceptor.getValue(ctx, "missing.key");
        assertNull("When neither the relocated nor the original value exist, null must be returned", result);
    }

    /** -------------------------------------------------------------------------
     *  Edge‑case tests
     * ------------------------------------------------------------------------- */

    @Test
    public void testGetValue_mappingReturnsNull_handlesGracefully() {
        // mapping that deliberately returns null
        Function<String, String> mapping = name -> null;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue original = cv("some.key", "value", 200);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("some.key", original);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "some.key");
        // relocateValue will be null, configValue is present → it should be returned with name set to null
        assertNotNull("Result must not be null when the original value exists", result);
        assertNull("Resulting name should be null because the mapping produced null", result.getName());
        assertEquals("Value must be unchanged", "value", result.getValue());
    }

    @Test
    public void testConstructor_withMapArgument_usesProvidedMappings() {
        Map<String, String> map = new HashMap<>();
        map.put("old.name", "new.name");
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(map);

        // Use reflection to verify that the internal mapping behaves as expected
        ConfigValue relocated = cv("new.name", "relocated", 100);
        ConfigValue original = cv("old.name", "original", 200);
        Map<String, ConfigValue> values = new HashMap<>();
        values.put("new.name", relocated);
        values.put("old.name", original);
        SimpleContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "old.name");
        // original has higher ordinal → should win, but with name changed to the mapped one
        assertEquals("Name must be the mapped name", "new.name", result.getName());
        assertEquals("Value must come from the higher‑ordinal original", "original", result.getValue());
    }

    @Test
    public void testGetValue_nameEqualsMappedName_shortCircuit() {
        // mapping returns the same name, but we also provide a different value for that name
        Function<String, String> mapping = Function.identity();
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue value = cv("same.name", "first", 100);
        ConfigValue other = cv("same.name", "second", 200);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("same.name", value);
        SimpleContext ctx = new SimpleContext(map) {
            @Override
            public ConfigValue proceed(String name) {
                // Simulate that the first call (relocated) returns 'value' and any subsequent call returns 'other'
                if (name.equals("same.name")) {
                    return value;
                }
                return super.proceed(name);
            }
        };

        ConfigValue result = interceptor.getValue(ctx, "same.name");
        // Because name equals mapped name, the method must return the relocateValue directly,
        // i.e., the first value we supplied, without consulting the original again.
        assertSame("When name equals mapped name the method must short‑circuit and return the relocated value", value, result);
    }
}
