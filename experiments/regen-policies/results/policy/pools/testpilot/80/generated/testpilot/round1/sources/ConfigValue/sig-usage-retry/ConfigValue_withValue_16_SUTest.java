package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withValue_16_SUTest {

    @Test
    public void testWithValue() {
        // Arrange: create a ConfigValue instance with known properties using the builder
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("original")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .build();

        // Act: create a new ConfigValue with a different value
        ConfigValue modified = original.withValue("newValue");

        // Assert: a new instance is returned
        assertNotSame("withValue should return a new ConfigValue instance", original, modified);

        // Assert: the new instance keeps all original metadata
        assertEquals("my.prop", modified.getName());
        assertEquals("mySource", modified.getSourceName());
        assertEquals(100, modified.getSourceOrdinal());

        // Assert: the value is replaced
        assertEquals("newValue", modified.getValue());

        // Assert: the original instance is unchanged
        assertEquals("original", original.getValue());
    }
}
