package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMappingNames_36_SBTest {

    @Test
    public void testWithMappingNames() throws Exception {
        // ------------------------------------------------------------
        // Prepare a sample mapping‑names structure
        // ------------------------------------------------------------
        Set<String> values = new HashSet<>();
        values.add("value1");
        values.add("value2");

        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("innerKey", values);

        Map<String, Map<String, Set<String>>> names = new HashMap<>();
        names.put("myMapping", inner);

        // ------------------------------------------------------------
        // Build the config builder and invoke the method under test
        // ------------------------------------------------------------
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withMappingNames(names);

        // ------------------------------------------------------------
        // Use reflection to obtain the private MappingsBuilder instance
        // ------------------------------------------------------------
        Field mappingsBuilderField = SmallRyeConfigBuilder.class.getDeclaredField("mappingsBuilder");
        mappingsBuilderField.setAccessible(true);
        Object mappingsBuilder = mappingsBuilderField.get(builder);
        assertNotNull("MappingsBuilder should have been created", mappingsBuilder);

        // ------------------------------------------------------------
        // Verify that the internal 'names' map now holds the supplied map
        // ------------------------------------------------------------
        Field namesField = mappingsBuilder.getClass().getDeclaredField("names");
        namesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Map<String, Set<String>>> storedNames =
                (Map<String, Map<String, Set<String>>>) namesField.get(mappingsBuilder);

        // The builder should keep a reference to the exact map we passed (or an equal copy)
        // Using assertEquals on the map structure is sufficient for the contract.
        assertEquals("Mapping names should be stored unchanged", names, storedNames);
    }
}
