package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMappingNames_36_SBTest {

    @Test
    public void testWithMappingNames() throws Exception {
        // Prepare a sample mapping‑names structure
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("group", new HashSet<>(Arrays.asList("prop1", "prop2")));

        Map<String, Map<String, Set<String>>> names = new HashMap<>();
        names.put("myMapping", inner);

        // Create the builder and invoke the method under test
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.withMappingNames(names);

        // 1) The method must be fluent – it should return the same builder instance
        assertSame("withMappingNames should return the same builder instance", builder, returned);

        // 2) The supplied map must be stored inside the builder.
        //    The builder keeps a private field called 'mappingsBuilder' which in turn
        //    holds a field named 'names' where the map is stored.
        Field mappingsBuilderField = SmallRyeConfigBuilder.class.getDeclaredField("mappingsBuilder");
        mappingsBuilderField.setAccessible(true);
        Object mappingsBuilder = mappingsBuilderField.get(builder);
        assertNotNull("mappingsBuilder should have been initialised", mappingsBuilder);

        Field namesField = mappingsBuilder.getClass().getDeclaredField("names");
        namesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Map<String, Set<String>>> storedNames = (Map<String, Map<String, Set<String>>>) namesField.get(mappingsBuilder);

        // The stored map should be equal to the one we passed (deep equality)
        assertEquals("The mapping names stored in the builder must match the supplied map", names, storedNames);
    }
}
