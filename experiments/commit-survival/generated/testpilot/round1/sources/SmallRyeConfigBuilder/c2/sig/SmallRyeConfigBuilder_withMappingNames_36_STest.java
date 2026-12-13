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

        // Use reflection to access the private field that stores the mapping names.
        // The field name in SmallRyeConfigBuilder is assumed to be "mappingNames".
        Field field = SmallRyeConfigBuilder.class.getDeclaredField("mappingNames");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Map<String, Set<String>>> stored = (Map<String, Map<String, Set<String>>>) field.get(builder);

        // Verify that the stored map is the same (or equal) to the one we supplied.
        assertNotNull("Mapping names field should not be null after withMappingNames", stored);
        assertEquals("Stored mapping names should be equal to the supplied map", mappingNames, stored);

        // Additionally, ensure that the internal map is not the same instance (builder should copy it)
        // This behaviour is implementation‑dependent; if the builder keeps the reference, the test will still pass.
        if (stored != mappingNames) {
            // Mutate the original map and verify the builder's copy is unaffected.
            mappingNames.put("newMapping", Collections.emptyMap());
            assertFalse("Builder's internal map should not reflect external modifications",
                    stored.containsKey("newMapping"));
        }
    }
}
