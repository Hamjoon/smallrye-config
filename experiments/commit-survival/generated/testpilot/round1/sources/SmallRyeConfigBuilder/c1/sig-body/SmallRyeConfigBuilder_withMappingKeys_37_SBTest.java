package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMappingKeys_37_SBTest {

    @Test
    public void testWithMappingKeys() throws Exception {
        // Prepare a set of mapping keys
        Set<String> expectedKeys = new HashSet<>(Arrays.asList("foo", "bar", "baz"));

        // Create the builder and invoke withMappingKeys
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.withMappingKeys(expectedKeys);

        // Verify fluent API – the same instance is returned
        assertSame("withMappingKeys should return the same builder instance", builder, returned);

        // Use reflection to access the private MappingsBuilder and its keys field
        Field mappingsBuilderField = SmallRyeConfigBuilder.class.getDeclaredField("mappingsBuilder");
        mappingsBuilderField.setAccessible(true);
        Object mappingsBuilder = mappingsBuilderField.get(builder);

        // The MappingsBuilder class holds a private Set<String> called 'keys'
        Field keysField = mappingsBuilder.getClass().getDeclaredField("keys");
        keysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> actualKeys = (Set<String>) keysField.get(mappingsBuilder);

        // Verify that the internal keys set matches the one we supplied
        assertEquals("Mapping keys should be stored inside the builder", expectedKeys, actualKeys);
    }
}
