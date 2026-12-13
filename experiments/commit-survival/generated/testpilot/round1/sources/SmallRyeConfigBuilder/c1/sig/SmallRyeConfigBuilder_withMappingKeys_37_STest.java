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
        Set<String> keys = new HashSet<>(Arrays.asList("my.key", "other.key"));

        // Create a new builder and invoke the method under test
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.withMappingKeys(keys);

        // The method must be fluent – it should return the same builder instance
        assertSame("withMappingKeys should return the same builder instance", builder, returned);

        // Verify that the internal state of the builder now contains the supplied keys.
        // The field is private, so we use reflection to inspect it.
        Field mappingKeysField = SmallRyeConfigBuilder.class.getDeclaredField("mappingKeys");
        mappingKeysField.setAccessible(true);
        Object fieldValue = mappingKeysField.get(builder);

        assertTrue("The internal mappingKeys field should be a Set", fieldValue instanceof Set);
        @SuppressWarnings("unchecked")
        Set<String> storedKeys = (Set<String>) fieldValue;

        // The stored set must be equal to the one we supplied (order is irrelevant)
        assertEquals("The builder must store the exact set of mapping keys supplied", keys, storedKeys);
    }
}
