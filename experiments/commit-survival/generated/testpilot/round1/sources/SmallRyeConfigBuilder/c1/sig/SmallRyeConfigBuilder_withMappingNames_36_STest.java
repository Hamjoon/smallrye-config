package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMappingNames_36_STest {

    @Test
    public void testWithMappingNames() throws Exception {
        // Prepare a nested mapping structure
        Set<String> altNames = new HashSet<>();
        altNames.add("my.prop.alt1");
        altNames.add("my.prop.alt2");

        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("my.prop", altNames);

        Map<String, Map<String, Set<String>>> mappingNames = new HashMap<>();
        mappingNames.put("com.example.Foo", inner);

        // Build the config builder and apply the mapping names
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.withMappingNames(mappingNames);

        // Verify fluent API contract
        assertSame("withMappingNames should return the same builder instance", builder, returned);

        // Locate the private field that stores the mapping names.
        // The field name in the current implementation contains the word "mapping".
        Field mappingField = null;
        for (Field f : SmallRyeConfigBuilder.class.getDeclaredFields()) {
            if (f.getName().toLowerCase().contains("mapping") && Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                Object value = f.get(builder);
                // The field we are interested in must be equal to the map we supplied.
                if (value != null && value.equals(mappingNames)) {
                    mappingField = f;
                    break;
                }
            }
        }

        assertNotNull("The builder should contain a private field holding the supplied mapping names", mappingField);
        // Finally, assert that the stored map is exactly the one we passed.
        @SuppressWarnings("unchecked")
        Map<String, Map<String, Set<String>>> stored = (Map<String, Map<String, Set<String>>>) mappingField.get(builder);
        assertEquals("Stored mapping names must match the supplied map", mappingNames, stored);
    }
}
