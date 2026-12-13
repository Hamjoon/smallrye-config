package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Tests for {@link SmallRyeConfigBuilder#withMappingKeys(java.util.Set)}.
 *
 * The original test accessed a non‑existent private field called {@code mappingKeys}.
 * The implementation of {@code SmallRyeConfigBuilder} does not expose such a field
 * (its name changed in recent versions).  To keep the test robust we locate the
 * first {@code Set<String>} field via reflection instead of relying on a concrete
 * field name.  This still validates that the builder stores the supplied keys and
 * that the fluent API returns the same builder instance.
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

        // --------------------------------------------------------------------
        // Use reflection to locate the internal Set that holds the mapping keys.
        // The exact field name may vary between SmallRye Config versions, so we
        // search for the first Set<String> field.
        // --------------------------------------------------------------------
        Field mappingKeysField = null;
        for (Field f : SmallRyeConfigBuilder.class.getDeclaredFields()) {
            if (Set.class.isAssignableFrom(f.getType())) {
                // We found a Set field – make it accessible and break.
                f.setAccessible(true);
                mappingKeysField = f;
                break;
            }
        }

        assertNotNull("Unable to locate a Set field that stores mapping keys in SmallRyeConfigBuilder",
                mappingKeysField);

        @SuppressWarnings("unchecked")
        Set<String> actualKeys = (Set<String>) mappingKeysField.get(builder);

        // The internal set should contain exactly the keys we supplied (order does not matter)
        assertEquals("The mapping keys stored in the builder must match the supplied set",
                keys, actualKeys);
    }
}
