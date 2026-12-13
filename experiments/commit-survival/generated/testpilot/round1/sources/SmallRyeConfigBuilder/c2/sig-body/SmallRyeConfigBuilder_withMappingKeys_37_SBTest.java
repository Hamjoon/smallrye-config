package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import java.util.HashSet;
import java.util.Set;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMappingKeys_37_SBTest {

    @Test
    public void testWithMappingKeys() throws Exception {
        // Prepare a set of mapping keys
        Set<String> keys = new HashSet<>();
        keys.add("my.key");
        keys.add("other.key");

        // Create the builder and invoke the method under test
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.withMappingKeys(keys);

        // The method should be fluent – it must return the same builder instance
        assertSame("withMappingKeys should return the same builder instance", builder, returned);

        // --------------------------------------------------------------------
        // Verify that the supplied keys are stored inside the builder.
        // The builder keeps a private field named "mappingsBuilder" which in turn
        // holds a private field named "keys".  Both fields are accessed via
        // reflection because they are not part of the public API.
        // --------------------------------------------------------------------
        java.lang.reflect.Field mappingsBuilderField = SmallRyeConfigBuilder.class
                .getDeclaredField("mappingsBuilder");
        mappingsBuilderField.setAccessible(true);
        Object mappingsBuilder = mappingsBuilderField.get(builder);
        assertNotNull("The internal mappingsBuilder should not be null", mappingsBuilder);

        java.lang.reflect.Field keysField = mappingsBuilder.getClass()
                .getDeclaredField("keys");
        keysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> storedKeys = (Set<String>) keysField.get(mappingsBuilder);

        assertEquals("The stored mapping keys must match the supplied set", keys, storedKeys);
    }
}
