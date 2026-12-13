package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;
import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#withMappingKeys(java.util.Set)}.
 */
public class SmallRyeConfigBuilder_withMappingKeys_37_STest {

    @Test
    public void testWithMappingKeys() throws Exception {
        // Prepare a set of mapping keys
        Set<String> keys = new HashSet<>(Arrays.asList("my.key.one", "my.key.two"));

        // Create a new builder and invoke the method under test
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.withMappingKeys(keys);

        // Verify fluent API – the same builder instance should be returned
        assertSame("withMappingKeys should return the same builder instance", builder, returned);

        // Use reflection to inspect the private field that stores the mapping keys
        Field mappingKeysField = SmallRyeConfigBuilder.class.getDeclaredField("mappingKeys");
        mappingKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> actualKeys = (Set<String>) mappingKeysField.get(builder);

        // The internal set should be equal to the one we supplied (order does not matter)
        assertEquals("The mapping keys stored in the builder must match the supplied set", keys, actualKeys);
    }
}
