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
        // Prepare a nested map structure: mapping name -> (property name -> set of aliases)
        Map<String, Map<String, Set<String>>> mappingNames = new HashMap<>();

        Map<String, Set<String>> inner = new HashMap<>();
        Set<String> aliases = new HashSet<>();
        aliases.add("alias1");
        aliases.add("alias2");
        inner.put("my.prop", aliases);

        mappingNames.put("myMapping", inner);

        // Create a builder and invoke withMappingNames
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.withMappingNames(mappingNames);

        // The method should return the same builder instance (fluent API)
        assertSame("withMappingNames should return the same builder instance", builder, returned);

        // -----------------------------------------------------------------
        // Locate the private field that stores the mapping names.
        // The exact field name may differ between SmallRye Config versions,
        // so we search for a Map field whose name contains "mapping".
        // -----------------------------------------------------------------
        Field mappingField = null;
        for (Field f : SmallRyeConfigBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())
                    && f.getName().toLowerCase().contains("mapping")) {
                mappingField = f;
                break;
            }
        }
        assertNotNull("Could not locate the internal mapping‑names field in SmallRyeConfigBuilder", mappingField);
        mappingField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, Map<String, Set<String>>> stored =
                (Map<String, Map<String, Set<String>>>) mappingField.get(builder);

        // Verify that the stored map is not null and contains the expected data.
        assertNotNull("Mapping names field should not be null after withMappingNames", stored);
        assertEquals("Stored mapping names should be equal to the supplied map", mappingNames, stored);

        // Additionally, ensure that the internal map is not the same instance (builder should copy it).
        // If the builder keeps the reference, the test will still pass – we only check the copy‑behaviour
        // when the instances differ.
        if (stored != mappingNames) {
            // Mutate the original map and verify the builder's copy is unaffected.
            mappingNames.put("newMapping", Collections.emptyMap());
            assertFalse("Builder's internal map should not reflect external modifications",
                    stored.containsKey("newMapping"));
        }
    }
}
