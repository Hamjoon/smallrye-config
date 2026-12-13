package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withName_16_STest {

    @Test
    public void testWithName() {
        // Create an original ConfigValue instance using the builder API
        ConfigValue original = ConfigValue.builder()
                .withName("original.name")
                .withValue("originalValue")
                .withSourceOrdinal(100)
                .withSourceName("originalSource")
                .build();

        // Invoke withName to obtain a new instance with a different name
        ConfigValue renamed = original.withName("new.name");

        // Verify that the new instance has the new name
        assertEquals("new.name", renamed.getName());

        // Verify that all other properties are unchanged
        assertEquals(original.getValue(), renamed.getValue());
        assertEquals(original.getSourceName(), renamed.getSourceName());
        assertEquals(original.getSourceOrdinal(), renamed.getSourceOrdinal());

        // Verify that the original instance is still unchanged
        assertEquals("original.name", original.getName());
    }
}
